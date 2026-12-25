---

title: Micropolis MCP Server - Plan
type: feat
date: 2026-12-25
artifact_contract: ce-unified-plan/v1
product_contract_source: ce-plan-bootstrap
execution: code
---------------

# Micropolis MCP Server - Plan

## Goal Capsule

- **Objective:** An AI agent can play a Micropolis city — found it, build, advance time, and read the result — through MCP tools, without a window, screenshots, or shell scripts.
- **Means:** A thin Java MCP server over stdio that forwards tools to the existing headless `Playtest` session (KTD1, KTD2).
- **Authority hierarchy:** This plan; then `AGENTS.md`; then `docs/PLAYTESTING.md` for the wire protocol and `docs/ARCHITECTURE.md` for module placement.
- **Stop conditions:** Stop and re-plan if the MCP SDK's Jackson 3 variant cannot share the classpath with `tools.jackson.databind` 3.3.1, or if a tool needs a `Playtest` command that does not exist.
- **Execution profile:** Test-first per `AGENTS.md` 5.4; one commit per unit.
- **Who finishes:** `ce-work` from this plan; a human only for the final client-config check in a real MCP client.

---

## Product Contract

### Summary

A new `micropolis-presentation-mcp` module exposes the headless playtest protocol as MCP tools, so an agent calls `new_city`, `build`, `step`, and `observe` instead of piping JSON Lines into a JAR.

### Problem Frame

`docs/PLAYTESTING.md` already gives an AI agent a way to play: JSON Lines on stdin, one answer per line, deterministic by seed. But every agent session must re-discover that protocol, build the JAR, and manage a shell pipe by hand. MCP exists precisely to remove that friction: a client (Claude Code, an IDE, another agent harness) discovers tools, schemas, and errors for free. Without a server, "play Micropolis with an AI" stays a bespoke script; with one, it is a config entry.

### Key Decisions

- **Headless only** (session-settled: user-approved — chosen over driving the Compose GUI: the GUI is slow, flaky, and hard for an agent to read). Governs R1, R2.
- **Core loop in v1** (session-settled: user-approved — chosen over disasters, scenarios, and highscores: they are not needed to prove the bridge). Governs R4, R5.

### Requirements

**Bridge**

- R1. The server speaks MCP over stdio and starts as a subprocess of the MCP client, with no network listener in v1.
- R2. All game state lives in one long-lived `Playtest` process; each MCP tool call writes one JSON Lines command and reads one answer line, in order.
- R3. A dead or wedged `Playtest` process is restarted transparently on the next tool call, and a tool call times out rather than hanging the agent forever.

**Playing**

- R4. Tools cover the core loop: found a city (`new`/`terrain`), build with any `ToolCommand` tool, advance simulation (`step`), read status and demand, set funds, tax, and options.
- R5. Every tool returns the `Playtest` answer verbatim as structured JSON plus a short text summary, so the agent sees rejections (`problem`, `skipped`) and findings, not just success.
- R6. A second tool set reads the map without mutating it: tile/region query, map summary, and save/load of a city file.

**Fit with the repo**

- R7. No gameplay, save-format, or simulation change: the engine stays UI-free, deterministic, and byte-identical for the same seed and commands.
- R8. New runtime dependencies are pinned in `gradle/libs.versions.toml` with lock files rewritten, per `AGENTS.md` 5.7 and section 3.

### Actors

- A1. AI agent — calls MCP tools; never touches the shell, the JAR path, or the JSON Lines protocol.
- A2. MCP client — launches the server as a subprocess and owns its lifecycle.
- A3. Player/maintainer — registers the server once in client config; otherwise unchanged.

### Key Flows

- F1. First move
  - **Trigger:** Agent starts a session.
  - **Actors:** A1, A2, A3
  - **Steps:** Client launches server; server starts `Playtest`; agent calls `new_city`; agent calls `build` and `step`; agent calls `observe`.
  - **Outcome:** The agent sees funds, population, demand, and problems after a deterministic number of steps.
  - **Covered by:** R1, R2, R4, R5

### Acceptance Examples

- AE1. Same seed, same tools, same city.
  - **Covers:** R2, R7
  - **Given:** Two fresh server processes.
  - **When:** Both run `new_city(seed=42)`, the same `build` calls, then `step(768)`.
  - **Then:** Both `observe` answers are identical.
- AE2. A rejected build is visible.
  - **Covers:** R5
  - **Given:** A `terrain` city (the only kind `funds` works on, `docs/PLAYTESTING.md`) with `set_funds` set low.
  - **When:** The agent builds a power plant.
  - **Then:** The tool returns the `problem` from the answer, not a generic success.

### Success Criteria

- An agent with only the MCP tool list (no repo docs) can found a city, build a road, zone, and power plant, advance one year, and report population and funds.
- The full playtest test suite still passes unchanged, and the MCP module's coverage gate is set before the first commit that adds production code.

### Scope Boundaries

- GUI automation, screenshots, and films.
- Scenarios, sweeps, disasters, highscores, and online lists as MCP tools.
- Streamable HTTP transport, multiple concurrent cities, and multi-process scaling.
- Any change to gameplay rules, balancing, or the save format.

#### Deferred to Follow-Up Work

- In-process `PlaytestSession` reuse, once the subprocess bridge proves the tool set.
- Modern (stateless, 2026-07-28) MCP protocol support, once clients adopt it.
- `micropolis-presentation-painter` pictures as MCP resources.

---

## Planning Contract

### High-Level Technical Design

```mermaid
flowchart TB
  A[MCP client / AI agent] -->|JSON-RPC stdio| S[MCP server<br/>micropolis-presentation-mcp]
  S -->|tool call| B[PlaytestBridge]
  B -->|JSON Lines stdin| P[Playtest process<br/>micropolis-presentation-playtest]
  P -->|one answer line stdout| B
  B -->|structured JSON + text| S
  S -->|tool result| A
```

The bridge is the only stateful piece besides `Playtest` itself: it serializes tool calls (one in flight), reads exactly one answer per command line, and restarts the child on EOF or timeout. The server itself is stateless between requests, matching the legacy MCP session model.

### Key Technical Decisions

- KTD1. **Legacy MCP protocol over stdio, not the modern stateless protocol.** The city is stateful and lives in one process; the legacy session model (`initialize`, then a session) fits, and most clients in late 2026 still speak it. The official Java SDK 2.2.0 ships both under `io.modelcontextprotocol` (legacy) and `io.modelcontextprotocol.modern`; choose the legacy server API, and record the modern migration as deferred work. (session-settled: user-approved — chosen over Streamable HTTP: no listener, no auth, no port to manage.)
- KTD2. **Subprocess bridge, not in-process `PlaytestSession`.** `PlaytestSession` is package-private and `PlaytestRunner` writes a final answer on EOF; reusing it in-process means exporting half the playtest module and breaking its 96.8% coverage gate. A subprocess reuses `docs/PLAYTESTING.md` verbatim: one line in, one flushed answer out. Accept the extra process and a restart-on-death policy (R3) as the price of zero engine refactor.
- KTD3. **New module `micropolis-presentation-mcp`, not the playtest module.** The MCP SDK is a runtime dependency only the server needs; keeping it out of `micropolis-presentation-playtest` preserves its coverage gate and the rule that Jackson/picocli serve only that adapter. The module depends on `micropolis-presentation-playtest` (for its `main` class on the classpath) and on nothing else new except the SDK.
- KTD4. **Official Java MCP SDK, Jackson 3 bundle.** Use `io.modelcontextprotocol.sdk:mcp` (bundles `mcp-core` + `mcp-json-jackson3`) so the server shares `tools.jackson.databind` 3.3.1 with the playtest. Hand-rolled JSON-RPC would duplicate schema validation and transport for no benefit (AGENTS.md 5.7).
- KTD5. **Tools map 1:1 onto `Playtest` commands, not onto `City` internals.** `build` forwards to `ToolCommand`, `step` to `StepCommand`, `observe` to `StatusCommand`, and so on. The agent learns the game's own vocabulary (`ROADS`, `RESIDENTIAL`, `UH_OH`), which `docs/PLAYTESTING.md` already defines, instead of a second naming layer.
- KTD6. **Structured content is the answer JSON; text is a one-line summary.** MCP results carry both: the agent can parse `population`/`funds` from structured content and skim the text. Never invent fields the answer does not have.
- KTD7. **Launch by `-cp`, not `java -jar`.** The player JAR's `Main-Class` is hard-coded to `micropolisj.Micropolis` (`build-logic/src/main/kotlin/micropolis.player-jar.gradle.kts`), so the MCP server is started as `java -cp build/libs/micropolis-*.jar micropolisj.presentation.mcp.McpServer`, exactly as `Playtest` is. `PlaytestBridge` inherits `java.class.path` for its child `Playtest` process. No second JAR or manifest override in v1.

### Sequencing

U1 (skeleton) → U2 (bridge) → U3 (core tools) → U4 (read tools) → U5 (distribution + docs). U3 and U4 can land in either order once U2 exists.

---

## Implementation Units

### U1. Module, SDK dependency, and stdio skeleton

- **Goal:** A `micropolis-presentation-mcp` module whose `main` starts an MCP server over stdio and answers `initialize`/`ping`, with no tools yet.
- **Requirements:** R1, R8
- **Dependencies:** none
- **Files:** `settings.gradle.kts`, `micropolis-presentation-mcp/build.gradle.kts`, `micropolis-presentation-mcp/src/main/java/module-info.java`, `micropolis-presentation-mcp/src/main/java/micropolisj/presentation/mcp/McpServer.java`, `micropolis-presentation-mcp/src/test/java/micropolisj/presentation/mcp/McpServerTest.java`, `micropolis-presentation-playtest/src/main/java/module-info.java`, `gradle/libs.versions.toml`, `micropolis-presentation-mcp/gradle.lockfile`
- **Approach:**
  1. Add the module to `settings.gradle.kts` and the SDK version (2.2.0) to the version catalog; rewrite locks with `./gradlew allDependencies --write-locks`.
  2. Apply the same convention plugins as `micropolis-presentation-playtest` (java-module, testing, coverage, analysis, formatting) and set a coverage gate at first production code.
  3. Wire the SDK's legacy stdio server transport to `System.in`/`System.out`; log to stderr only, since stdout is the protocol.
  4. Export the packages the MCP module reads from `micropolis-presentation-playtest/src/main/java/module-info.java` (`micropolisj.presentation.playtest`, `.answer`, `.command` and their subpackages) — it currently exports only `.picture`.
- **Patterns to follow:** `micropolis-presentation-playtest/build.gradle.kts` and `module-info.java`; `AGENTS.md` 5.2 (no `var`, Lombok only for accessors, JSpecify `@NullMarked`).
- **Test scenarios:**
  - `initialize` over a real SDK client returns the server name and protocol version.
  - `ping` returns success; stdout contains only JSON-RPC lines (no banner, no log line).
- **Verification:** `./gradlew -p micropolis-presentation-mcp build` green, including PMD, SpotBugs, and the coverage gate.

### U2. PlaytestBridge: one subprocess, one line in, one answer out

- **Goal:** A bridge that starts `Playtest`, sends one JSON Lines command, reads one flushed answer, and restarts on death or timeout.
- **Requirements:** R2, R3
- **Dependencies:** U1
- **Files:** `micropolis-presentation-mcp/src/main/java/micropolisj/presentation/mcp/PlaytestBridge.java`, `micropolis-presentation-mcp/src/test/java/micropolisj/presentation/mcp/PlaytestBridgeTest.java`
- **Approach:**
  1. Launch `java -cp <classpath> micropolisj.presentation.playtest.Playtest` with `--max-steps`/`--max-commands` passed through from server options; inherit the server classpath so the same shadow JAR works.
  2. Serialize calls with a lock; write one command line, flush, read one answer line with a configurable timeout.
  3. On EOF, exit, or timeout: destroy the child, start a fresh one, and surface the failure as a tool error carrying the last answer.
- **Patterns to follow:** `PlaytestRunner.playBatch` (one answer per command, `flush` after each) and `docs/PLAYTESTING.md` "Answers and exit codes".
- **Test scenarios:**
  - Sending `{"command":"new","seed":42}` returns an answer with `result` and no `problem`.
  - Two sequential commands return two distinct answers in order.
  - Killing the child between calls makes the next call succeed against a fresh process.
  - A command with a deliberately short timeout reports a timeout error instead of blocking.
- **Verification:** Bridge tests green against the real `Playtest` class on the test classpath, not a mock.

### U3. Core tools: new, build, step, observe, funds, tax, set

- **Goal:** Tools for the core loop, each a thin mapping from MCP arguments to one `Playtest` command.
- **Requirements:** R4, R5
- **Dependencies:** U2
- **Files:** `micropolis-presentation-mcp/src/main/java/micropolisj/presentation/mcp/tools/CoreTools.java`, `micropolis-presentation-mcp/src/test/java/micropolisj/presentation/mcp/tools/CoreToolsTest.java`
- **Approach:**
  1. Register tools: `new_city` (`new`/`terrain`), `build` (`tool`), `step` (`step`), `observe` (`status`/`eval`/`forecast` as named variants), `set_funds`, `set_tax`, `set_option`.
  2. Validate arguments against the `Playtest` command shapes in `micropolis-presentation-playtest/src/main/java/micropolisj/presentation/playtest/command/`; reject unknown tool names and out-of-map coordinates before sending.
  3. Return the answer JSON as structured content and a one-line text summary built from `StatusReport` fields only.
- **Patterns to follow:** `ToolCommand`, `StepCommand`, `StatusCommand`, `FundsCommand`, `TaxCommand`, `SetCommand` in the playtest `command` package; KTD5/KTD6.
- **Test scenarios:**
  - `new_city(seed=42)` then `step(768)` then `observe` returns the same `population`/`funds` as the equivalent JSON Lines script (AE1).
  - `build` with a `ROADS` stroke returns the `result` of the `tool` answer.
  - Building with insufficient funds returns the `problem` text (AE2).
  - An unknown tool name is rejected by the MCP schema before any command is sent.
- **Verification:** End-to-end test through a real SDK client and real `Playtest` process; no test reads source code.

### U4. Read-only map tools: query, map, save, load

- **Goal:** Tools that read the map and persist a city without mutating it.
- **Requirements:** R6
- **Dependencies:** U2
- **Files:** `micropolis-presentation-mcp/src/main/java/micropolisj/presentation/mcp/tools/MapTools.java`, `micropolis-presentation-mcp/src/test/java/micropolisj/presentation/mcp/tools/MapToolsTest.java`
- **Approach:**
  1. Register `query` (`query`), `map_summary` (`map`), `save_city` (`save`), `load_city` (`load`) as `Playtest` command forwards.
  2. Restrict file paths to the server's working directory by default; refuse absolute paths outside it unless a server option allows them (AGENTS.md 8: city files are untrusted input).
- **Patterns to follow:** `QueryCommand`, `MapCommand`, `SaveCommand`, `LoadCommand` — save/load already go through `Playtest`'s `SaveCommand`/`LoadCommand`, so atomicity stays in the engine.
- **Test scenarios:**
  - `query` on a zoned tile returns its zone kind after `build`.
  - `save_city` then `load_city` reproduces the same `observe` answer.
  - A path traversal (`../evil`) is rejected.
- **Verification:** Tests green; a save/load round-trip matches the JSON Lines equivalent.

### U5. Distribution, client config, and docs

- **Goal:** A player can register the server in an MCP client and play, from the shipped JAR.
- **Requirements:** R1, R7, R8
- **Dependencies:** U1, U3, U4
- **Files:** `micropolis-distribution/build.gradle.kts`, `docs/MCP.md`, `docs/PLAYTESTING.md`, `AGENTS.md`, `README.md`
- **Approach:**
  1. Include `micropolis-presentation-mcp` in the shadow JAR; document the `main` class and the `-cp` launch line (KTD7) in `docs/MCP.md` with a client config example.
  2. State in `docs/MCP.md` that the server is a presentation adapter (AGENTS.md 2) and that it changes no gameplay.
  3. Update `docs/PLAYTESTING.md` with one line pointing at `docs/MCP.md`, and `AGENTS.md`'s module list.
- **Patterns to follow:** `micropolis-distribution/build.gradle.kts` (it already pulls in the playtest module); `docs/PLAYTESTING.md` structure.
- **Test scenarios:**
  - The shadow JAR starts the MCP server and answers `ping` over stdio.
  - `Test expectation: none -- docs and packaging only` for the prose parts.
- **Verification:** `./gradlew build` from the root green (all modules), plus a manual smoke check in one real MCP client recorded in the PR.

---

## Verification Contract

|        Check        |                        Command                        |                 Proves                  |
|---------------------|-------------------------------------------------------|-----------------------------------------|
| MCP module          | `./gradlew -p micropolis-presentation-mcp build`      | U1–U4, coverage gate                    |
| Playtest regression | `./gradlew -p micropolis-presentation-playtest build` | R7: engine unchanged                    |
| Whole game          | `./gradlew build`                                     | Distribution wiring, architecture tests |
| Determinism         | `AE1` test in U3                                      | Same seed + tools → same city           |

---

## Definition of Done

- All units green under `./gradlew build` with zero warnings, including architecture tests in `micropolis-distribution`.
- An agent using only the MCP tool list can complete F1 and report population and funds after one year.
- No `micropolisj.gameplay` class changed; no save-format, balancing, or locale change.
- `docs/MCP.md` exists, `AGENTS.md` lists the new module, and lock files are committed.

---

## Appendix

### Sources & Research

- `micropolis-presentation-playtest/src/main/java/micropolisj/presentation/playtest/Playtest.java` — stdin/stdout JSON Lines entry point.
- `micropolis-presentation-playtest/src/main/java/micropolisj/presentation/playtest/PlaytestRunner.java` — one flushed answer per command line; final answer on EOF.
- `micropolis-presentation-playtest/src/main/java/micropolisj/presentation/playtest/answer/StatusReport.java` — the status shape tools summarize.
- `docs/PLAYTESTING.md` — command shapes, answers, exit codes, and the agent instructions this server replaces.
- `docs/PLAYTEST_AGENT.md` — the current shell-pipe agent workflow.
- Official MCP Java SDK 2.2.0 (2026-11-16): legacy server under `io.modelcontextprotocol.server`, modern stateless server under `io.modelcontextprotocol.modern.server`; `mcp` bundle = `mcp-core` + Jackson 3.

