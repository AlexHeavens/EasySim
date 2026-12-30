import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import net.alexheavens.cs4099.ApplicationController;
import net.alexheavens.cs4099.ApplicationModel;
import net.alexheavens.cs4099.ui.MainView;
import net.alexheavens.cs4099.usercode.ClassLimitation;
import prefuse.Display;
import prefuse.Visualization;
import prefuse.util.display.DisplayLib;

/**
 * Draws the README's picture; scripts/render-screenshot.sh runs both steps.
 * "simulate results.json" runs the tree leader election example (needs Docker).
 * "draw results.json out.png timestep" shows those results in the window (needs a display).
 */
public class Screenshot {

	public static void main(String[] args) throws Exception {
		if (args[0].equals("simulate"))
			simulate(new File(args[1]));
		else
			draw(new File(args[1]), new File(args[2]), Integer.parseInt(args[3]));
		System.exit(0);
	}

	private static void simulate(File output) {
		ApplicationModel model = new ApplicationModel();
		new ApplicationController(model).simulate(
				new File("examples/networks/small_tree.network.json"), 40,
				new File("examples/node_scripts/TreeLeaderNode.java"),
				new ClassLimitation(true, true), output, 1_000_000_000L, false);
		if (model.getSimulationException() != null)
			throw new IllegalStateException(model.getSimulationException());
	}

	private static void draw(File results, File picture, int timestep) throws Exception {
		MainView[] view = new MainView[1];
		SwingUtilities.invokeAndWait(() -> {
			view[0] = new MainView();
			view[0].setVisible(true);
			button(view[0], "Visualisation").doClick();
		});
		SwingUtilities.invokeAndWait(() -> {
			find(view[0], JTextField.class).get(0).setText(results.getAbsolutePath());
			button(view[0], "Visualise").doClick();
			view[0].setSize(1000, 700);
			view[0].validate();
		});
		SwingUtilities.invokeAndWait(() -> {
			// The first slider is the timeline; it moves the clock when the mouse is released.
			JSlider timeline = find(view[0], JSlider.class).get(0);
			timeline.setValue(timestep);
			timeline.dispatchEvent(new MouseEvent(timeline, MouseEvent.MOUSE_RELEASED,
					System.currentTimeMillis(), 0, 0, 0, 1, false));
		});
		Thread.sleep(8000); // the force layout needs a few seconds to settle
		SwingUtilities.invokeAndWait(() -> {
			// The window opens panned for a full screen, so centre the network in the picture.
			Display display = find(view[0], Display.class).get(0);
			DisplayLib.fitViewToBounds(display,
					display.getVisualization().getBounds(Visualization.ALL_ITEMS), 0);
		});
		Thread.sleep(500);
		SwingUtilities.invokeAndWait(() -> {
			Container content = view[0].getContentPane();
			BufferedImage image = new BufferedImage(content.getWidth(), content.getHeight(),
					BufferedImage.TYPE_INT_RGB);
			content.paint(image.getGraphics());
			try {
				ImageIO.write(image, "png", picture);
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
		});
	}

	private static JButton button(Container root, String text) {
		return find(root, JButton.class).stream().filter(b -> text.equals(b.getText()))
				.findFirst().orElseThrow();
	}

	private static <T> List<T> find(Container root, Class<T> type) {
		List<T> found = new ArrayList<>();
		for (Component child : root.getComponents()) {
			if (type.isInstance(child) && child.isShowing())
				found.add(type.cast(child));
			if (child instanceof Container)
				found.addAll(find((Container) child, type));
		}
		return found;
	}
}
