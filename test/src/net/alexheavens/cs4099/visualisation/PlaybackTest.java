package net.alexheavens.cs4099.visualisation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;

import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

import net.alexheavens.cs4099.simulation.NodeKillEvent;
import net.sf.json.JSONObject;
import net.sf.json.JSONSerializer;

import org.junit.After;
import org.junit.Test;

import prefuse.Visualization;
import prefuse.visual.VisualItem;

/** Drives the playback controls of the visualisation as a user does. Needs a display. */
public class PlaybackTest {

	private static final int NODE_COUNT = 21;
	private static final int UNCOLOURED = 0xffc8c8ff;
	private static final int RED = 0xffff0000;
	private static final int GREY = 0xff808080;
	private static final int DARK_GREY = 0xff404040;

	private static final int FAST_MILLIS_PER_TIMESTEP = 100;

	private VisualisationPanel panel;
	private Visualization visualisation;

	@After
	public void stopTheClock() throws Exception {
		if (panel != null)
			click("Stop");
	}

	@Test
	public void testPlayAdvancesTheRunAndPauseHoldsIt() throws Exception {
		open(example("simple_broadcast"));
		dragSpeedSlider(FAST_MILLIS_PER_TIMESTEP);

		click("Play");
		await("playback to reach timestep 3", () -> shownTimestep() >= 3);
		click("Pause");
		int pausedAt = shownTimestep();
		// Nothing can be awaited here: the assertion is that nothing happens.
		Thread.sleep(5 * FAST_MILLIS_PER_TIMESTEP);

		assertEquals(pausedAt, shownTimestep());
		button("Play");
	}

	@Test
	public void testStopReturnsToTheStart() throws Exception {
		open(example("simple_broadcast"));
		dragSpeedSlider(FAST_MILLIS_PER_TIMESTEP);
		click("Play");
		await("playback to reach timestep 3", () -> shownTimestep() >= 3);

		click("Stop");

		assertEquals(0, shownTimestep());
		button("Play");
	}

	@Test
	public void testPlayAfterTheRunHasEndedStartsItAgain() throws Exception {
		open(example("simple_broadcast"));
		dragTimeSlider(38);
		dragSpeedSlider(FAST_MILLIS_PER_TIMESTEP);
		click("Play");
		await("the run to end", () -> shownTimestep() == 40 && shows("Play"));

		click("Play");

		await("the run to start again", () -> shownTimestep() > 0 && shownTimestep() < 20);
	}

	@Test
	public void testNegativeSpeedPlaysTheRunBackwards() throws Exception {
		open(example("simple_broadcast"));
		dragTimeSlider(5);
		dragSpeedSlider(-FAST_MILLIS_PER_TIMESTEP);

		click("Play");

		await("playback to return to the start", () -> shownTimestep() == 0 && shows("Play"));
	}

	/** At the default speed a timestep has 60 ticks, which once blocked Play on a run of 60 timesteps. */
	@Test
	public void testPlayWorksOnARunOfSixtyTimesteps() throws Exception {
		JSONObject results = example("simple_broadcast");
		results.put("length", 60);
		open(results);

		click("Play");

		await("playback to reach timestep 1", () -> shownTimestep() >= 1);
	}

	@Test
	public void testMovingBackInTimeRestoresEarlierNodeColours() throws Exception {
		open(example("failures"));

		dragTimeSlider(150);
		awaitColours("every node to have failed", Collections.nCopies(NODE_COUNT, RED));

		dragTimeSlider(0);
		awaitColours("every node to be uncoloured", Collections.nCopies(NODE_COUNT, UNCOLOURED));
	}

	@Test
	public void testNodesShowTheColoursTheirScriptSets() throws Exception {
		open(example("tree_leader_election"));

		dragTimeSlider(40);

		List<Integer> oneLeader = new ArrayList<Integer>(Collections.nCopies(NODE_COUNT - 1, GREY));
		oneLeader.add(RED);
		awaitColours("one leader and twenty followers", oneLeader);
	}

	@Test
	public void testAKilledNodeTurnsDarkGrey() throws Exception {
		JSONObject results = example("simple_broadcast");
		results.getJSONArray("events").add(JSONSerializer.toJSON(new NodeKillEvent(5, 3)));
		open(results);

		dragTimeSlider(5);

		await("one dark grey node", () -> Collections.frequency(nodeColours(), DARK_GREY) == 1);
	}

	@Test
	public void testMessagesTravelFromSenderToReceiver() throws Exception {
		open(example("simple_broadcast"));
		dragSpeedSlider(VisualisationClock.MAX_MILLIS_PER_TIMESTEP);
		await("the first messages to sit on their sender", () -> messagesAreAt(0.0, 0.01));

		click("Play");

		await("the messages to be part way to their receivers", () -> messagesAreAt(0.3, 0.9));
	}

	private static JSONObject example(String name) throws Exception {
		return JSONObject.fromObject(ExampleResultsTest.readExample(name));
	}

	private void open(JSONObject results) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			try {
				panel = new VisualisationPanel(results);
			} catch (Exception e) {
				throw new AssertionError(e);
			}
		});
		visualisation = ExampleResultsTest.displayOf(panel).getVisualization();
	}

	/** Whether every message is the given fraction of the way along its link. */
	private boolean messagesAreAt(double least, double most) {
		synchronized (visualisation) {
			Iterator<?> messages = visualisation.items(VisualisationPanel.visMessages);
			int count = 0;
			while (messages.hasNext()) {
				VisualItem item = (VisualItem) messages.next();
				VisualisationMessage message = (VisualisationMessage) item.get(VisualisationPanel.messageIndex);
				Point2D sender = position(visualisation.getVisualItem("graph.nodes", message.getSource()));
				Point2D receiver = position(visualisation.getVisualItem("graph.nodes", message.getTarget()));
				double length = sender.distance(receiver);
				double travelled = sender.distance(position(item));
				boolean onTheLink = travelled + receiver.distance(position(item)) < length + 1;
				if (!onTheLink || travelled / length < least || travelled / length > most)
					return false;
				count++;
			}
			return count > 0;
		}
	}

	private static Point2D position(VisualItem item) {
		return new Point2D.Double(item.getX(), item.getY());
	}

	private List<Integer> nodeColours() {
		List<Integer> colours = new ArrayList<Integer>();
		synchronized (visualisation) {
			Iterator<?> nodes = visualisation.items("graph.nodes");
			while (nodes.hasNext())
				colours.add(((VisualItem) nodes.next()).getFillColor());
		}
		Collections.sort(colours);
		return colours;
	}

	private void awaitColours(String awaited, List<Integer> expected) throws Exception {
		List<Integer> sorted = new ArrayList<Integer>(expected);
		Collections.sort(sorted);
		await(awaited, () -> nodeColours().equals(sorted));
	}

	private void await(String awaited, BooleanSupplier condition) throws Exception {
		long deadline = System.nanoTime() + 15_000_000_000L;
		while (!condition.getAsBoolean()) {
			if (System.nanoTime() > deadline)
				fail("Timed out waiting for " + awaited + ". Timestep shown: " + shownTimestep() + ", node colours: "
						+ nodeColours());
			Thread.sleep(20);
		}
	}

	private void click(String buttonText) throws Exception {
		SwingUtilities.invokeAndWait(() -> button(buttonText).doClick());
	}

	private boolean shows(String buttonText) {
		return components(panel).stream()
				.anyMatch(c -> c instanceof AbstractButton && ((AbstractButton) c).getText().equals(buttonText));
	}

	private AbstractButton button(String text) {
		for (Component component : components(panel))
			if (component instanceof AbstractButton && ((AbstractButton) component).getText().equals(text))
				return (AbstractButton) component;
		throw new AssertionError("No button says " + text);
	}

	private int shownTimestep() {
		for (Component component : components(panel))
			if (component instanceof JLabel && ((JLabel) component).getText().startsWith("Timestep: "))
				return Integer.parseInt(((JLabel) component).getText().substring("Timestep: ".length()));
		throw new AssertionError("No timestep label");
	}

	/** Moves the time slider and releases the mouse, which is when the window jumps. */
	private void dragTimeSlider(int timestep) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			JSlider slider = sliders().get(0);
			slider.setValue(timestep);
			slider.dispatchEvent(new MouseEvent(slider, MouseEvent.MOUSE_RELEASED, System.currentTimeMillis(), 0, 1, 1,
					1, false, MouseEvent.BUTTON1));
		});
	}

	private void dragSpeedSlider(int millisPerTimestep) throws Exception {
		SwingUtilities.invokeAndWait(() -> sliders().get(1).setValue(millisPerTimestep));
	}

	/** The time slider, then the speed slider. */
	private List<JSlider> sliders() {
		List<JSlider> sliders = new ArrayList<JSlider>();
		for (Component component : components(panel))
			if (component instanceof JSlider)
				sliders.add((JSlider) component);
		return sliders;
	}

	private static List<Component> components(Container container) {
		List<Component> components = new ArrayList<Component>();
		for (Component child : container.getComponents()) {
			components.add(child);
			if (child instanceof Container)
				components.addAll(components((Container) child));
		}
		return components;
	}
}
