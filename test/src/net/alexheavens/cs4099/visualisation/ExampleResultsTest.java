package net.alexheavens.cs4099.visualisation;

import static org.junit.Assert.assertEquals;

import java.awt.Component;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import net.sf.json.JSONObject;

import org.junit.Test;

import prefuse.Display;
import prefuse.Visualization;
import prefuse.visual.VisualItem;

/** Opens each example results file as the window does. Needs a display. */
public class ExampleResultsTest {

	@Test
	public void testFailuresExampleOpensWithNoMessages() throws Exception {
		assertEquals(List.of(), firstMessageLabels("failures", 0));
	}

	@Test
	public void testSimpleBroadcastExampleLabelsItsUntaggedMessages() throws Exception {
		List<String> broadcastFromRoot = Collections.nCopies(4, " HELLO");

		assertEquals(broadcastFromRoot, firstMessageLabels("simple_broadcast", broadcastFromRoot.size()));
	}

	@Test
	public void testTreeLeaderElectionExampleShortensMessageTags() throws Exception {
		List<String> candidaciesFromLeaves = new ArrayList<String>();
		for (int leafId = 5; leafId <= 20; leafId++)
			candidaciesFromLeaves.add("CAN " + leafId);
		Collections.sort(candidaciesFromLeaves);

		assertEquals(candidaciesFromLeaves,
				firstMessageLabels("tree_leader_election", candidaciesFromLeaves.size()));
	}

	/** The sorted labels of the messages drawn at the first timestep, waiting for the drawing thread. */
	private List<String> firstMessageLabels(String example, int expectedCount)
			throws Exception {
		JSONObject results = JSONObject.fromObject(readExample(example));
		Visualization visualisation = displayOf(new VisualisationPanel(results)).getVisualization();

		long deadline = System.nanoTime() + 10_000_000_000L;
		while (true) {
			List<String> labels = new ArrayList<String>();
			synchronized (visualisation) {
				Iterator<?> messages = visualisation.items(VisualisationPanel.visMessages);
				while (messages.hasNext())
					labels.add(((VisualItem) messages.next()).getString(VisualisationPanel.label));
			}
			boolean drawn = labels.size() == expectedCount && !labels.contains(null);
			if (drawn || System.nanoTime() > deadline) {
				labels.sort(null);
				return labels;
			}
			Thread.sleep(50);
		}
	}

	private String readExample(String example) throws IOException {
		return Files.readString(Path.of("examples/simulation_results", example + ".simresults.json"));
	}

	private Display displayOf(VisualisationPanel panel) {
		for (Component child : panel.getComponents())
			if (child instanceof Display)
				return (Display) child;
		throw new AssertionError("The panel has no network display.");
	}
}
