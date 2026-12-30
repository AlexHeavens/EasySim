# EasySim use cases

*Drafted by Claude Code from the repo on 2026-11-29; Alex to confirm.*

What EasySim must keep doing for its user. A change that drops or breaks one needs the user's say-so.

| Use case | Proved by |
|---|---|
| I describe a network in a JSON file and EasySim loads it, rejecting a bad file. | `NetworkConfigTest` (`testReadSimpleNetwork`, `testReadBadJSON`, `testReadRubbishFile`, the duplicated-link tests), run by the `build` job in `.github/workflows/ci.yml`. |
| I write a node's behaviour as a Java class and EasySim loads and runs it. | `DynamicClassLoaderTest` and `ApplicationControllerTest.testSimulate`, in the `build` job. |
| A node script that throws fails only its node, and the run carries on. | `UserCodeTest`, in the `build` job. |
| A run saves its network and event log to a results file. | `ApplicationControllerTest.testSimulate` and `EventLogTest.testToJSONValid`, in the `build` job. |
| My algorithm decides the same in the sandbox container as in one JVM. | `ChildModeSimulationTest.testTreeLeaderDecidesTheSameInBothModes`, in the `build` job. |
| A hostile node script cannot read or write files, reach the network, see the host environment, or exhaust memory or processes. | `ChildSandboxTest`, in the `build` job. |
| A node that spins or cannot be stopped does not hang the run, and the failure names the node. | `ChildModeSimulationTest` (`testSpinningNodeTimesOutAndTheRunFinishes`, `testNodeThatCannotBeKilledFailsTheRunNamingTheNode`), in the `build` job. |
| The example node scripts build. | `./gradlew build` compiles `examples/node_scripts`, in the `build` job. |
| I open the example results and see their messages without running anything. | `ExampleResultsTest`, in the `build` job. |
| I watch the messages and node states in the desktop window. | `ExampleResultsTest` covers the message labels at the first timestep. Node states and playback are untested: a test that steps the clock would close this. |
