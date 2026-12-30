import java.io.File;

import net.alexheavens.cs4099.ApplicationController;
import net.alexheavens.cs4099.ApplicationModel;
import net.alexheavens.cs4099.usercode.ClassLimitation;

/**
 * Rewrites examples/simulation_results by running the example node scripts. Needs Docker. Run from the repo root:
 * ./gradlew jar && java -cp build/libs/EasySim.jar scripts/GenerateExamples.java
 */
public class GenerateExamples {

	public static void main(String[] args) {
		generate("failures", "FailureNode", 150);
		generate("simple_broadcast", "SimpleBroadcastNode", 40);
		generate("tree_leader_election", "TreeLeaderNode", 40);
		System.exit(0);
	}

	private static void generate(String example, String nodeScript, long timesteps) {
		long nanosecondTimeout = 1_000_000_000L;
		ApplicationModel model = new ApplicationModel();
		new ApplicationController(model).simulate(
				new File("examples/networks/small_tree.network.json"), timesteps,
				new File("examples/node_scripts/" + nodeScript + ".java"),
				new ClassLimitation(true, true),
				new File("examples/simulation_results/" + example + ".simresults.json"),
				nanosecondTimeout, false);
		if (model.getSimulationException() != null)
			throw new IllegalStateException(model.getSimulationException());
	}
}
