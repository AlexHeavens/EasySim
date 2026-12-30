# EasySim

A distributed algorithm is hard to follow from logs: many nodes act at once, and the bug is in the order of their messages. EasySim runs your algorithm on a simulated network and shows it step by step, so you can watch messages travel and nodes change state.

To use it:

1. Describe a network, as JSON or in the window.
2. Write what one node does, as a Java class (see [`TreeLeaderNode`](examples/node_scripts/TreeLeaderNode.java)). Every node runs the same class.
3. Run the simulation, then play, pause or scrub through the results. Load a second results file to compare two runs.

![The EasySim window after a leader election on a 21-node tree: node 20 is red as the elected leader, the others grey](docs/img/visualisation.png)

## What this repo is not

It is a student project from 2012. It is not a library, a packet-level network simulator or a hardened sandbox: node scripts run in a Docker container with no network, a read-only file system and capped resources, but all nodes share one JVM inside it, so a hostile node can harm the others.

## Contents

- `src/`: the application (simulation engine, user-code loader, visualisation, Swing UI).
- `examples/`: example networks and node scripts. `examples/simulation_results/` holds a run of each node script on the 21-node tree, ready to open under Visualisation.
- `test/`: JUnit tests, plus the networks and node scripts they use.
- `build.gradle`, `gradlew`, `gradle/`: the build and its pinned Gradle wrapper.
- `scripts/`, `pins/`, `.githooks/`: secrets scanning, workflow linting, the sandbox image pin and the script that draws the picture above.
- `docs/adr/`: design decisions.
- `USE_CASES.md`: what EasySim must keep doing; `docs/use-cases.md`: what holds across the repo (secrets). Each use case names the check that proves it.

## Setup

Prerequisites: JDK 27 (Gradle downloads the pinned Gradle version itself), and Docker. Docker runs the student nodes and the workflow linter. The first simulation pulls a 430 MB image.

```
scripts/install-gitleaks.sh        # the pre-commit hook needs gitleaks
git config core.hooksPath .githooks
./gradlew jar
java -jar build/libs/EasySim.jar   # opens the window; needs a display
```

## Tests

```
./gradlew build                    # compiles with warnings as errors, runs the tests (needs a display); CI runs the same
scripts/lint-workflows.sh          # actionlint
```

All tests need no display. The child-JVM tests need Docker and the pinned image, which `docker pull` fetches once. `scripts/pull-sandbox-image.sh` pulls it.

`scripts/render-screenshot.sh` redraws the picture from a fresh run of the leader election example. It draws on a virtual display inside a container.

## How it works

Student nodes are the node classes you write.

All student nodes run in one child JVM inside a Docker container, as set out in [ADR 0001](docs/adr/0001-shared-child-jvm-with-continuation-scheduler.md), [ADR 0002](docs/adr/0002-child-jvm-protocol.md) and [ADR 0003](docs/adr/0003-run-the-child-jvm-in-a-container.md). The container has no network, a read-only file system, no capabilities, and limits on memory, CPU and processes. A node that cannot be stopped fails the run and names the node. `-Deasysim.child.heap=<megabytes>` sets the child's heap cap (default 512). A script is compiled in the child from the source folder, or loaded from the classpath if it is a compiled class. The build bundles the Tascalate agent jar that the child needs. `-Djavaflow.agent=<path>` replaces it.

The time limit of a node counts wall-clock time that the node spends between requests. The node CPU times in the results are those of the simulator's bridge threads, not of the student code.
