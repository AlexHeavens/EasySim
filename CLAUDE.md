# EasySim

- Run: `./gradlew jar && java -jar build/libs/EasySim.jar` (needs a display).
- Test: `./gradlew build` (compiler warnings are errors, except the categories excluded in `build.gradle`). Lint workflows: `scripts/lint-workflows.sh`. Check the repo conventions: `python3 scripts/check-conventions.py .` (copied from `AlexHeavens/Claude-Config`; keep it identical).
- Docs: `README.md` for setup, `USE_CASES.md` for what EasySim must keep doing, `docs/use-cases.md` for secrets handling. Source lives in `src/`, tests in `test/`. Design decisions are in `docs/adr/`.
- Tests in `scheduler` and `child` packages need the Tascalate agent and run in the Gradle task `agentTest`, not `test`. `check` depends on it. The `child` tests start the sandbox container, so they need Docker (ADR 0003).
- Before each commit, check the staged diff for secrets. The pre-commit hook needs `git config core.hooksPath .githooks`.
