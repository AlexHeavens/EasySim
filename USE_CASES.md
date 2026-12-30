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
| I press Play and watch the run advance, Pause holds it, and Stop returns it to the start. | `PlaybackTest` (`testPlayAdvancesTheRunAndPauseHoldsIt`, `testStopReturnsToTheStart`, `testPlayWorksOnARunOfSixtyTimesteps`), in the `build` job. |
| When the run has ended, Play starts it again. | `PlaybackTest.testPlayAfterTheRunHasEndedStartsItAgain`, in the `build` job. |
| I set a negative speed and watch the run backwards. | `PlaybackTest.testNegativeSpeedPlaysTheRunBackwards`, in the `build` job. |
| While the run plays, I watch each message travel from its sender to its receiver. | `PlaybackTest.testMessagesTravelFromSenderToReceiver`, in the `build` job. |
| I drag the time slider to any step and see each node's state there: the colour its script set, red if it failed, dark grey if it was killed. | `PlaybackTest` (`testNodesShowTheColoursTheirScriptSets`, `testMovingBackInTimeRestoresEarlierNodeColours`, `testAKilledNodeTurnsDarkGrey`), in the `build` job. |
