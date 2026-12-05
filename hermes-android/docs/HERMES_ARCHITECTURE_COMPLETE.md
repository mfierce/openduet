# Hermes Agent — Complete Line-by-Line Architecture & System Manual

> **Repository:** `NousResearch/hermes-agent` (`main`) — cloned into [hermes-agent-src](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src)  
> **100% Static Coverage:** `3,550` non-test Python files (`1,180,638` LOC, `4,124` classes, `40,855` top-level functions, `0` AST parse errors), `185` `SKILL.md` files, and `6,796` `.ts/.tsx/.js` files extracted into [hermes_dependency_graph.json](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/hermes_dependency_graph.json), [hermes_dependency_graph.dot](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/hermes_dependency_graph.dot), and [COMPLETE_MODULE_INVENTORY.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/COMPLETE_MODULE_INVENTORY.md).  
> *(Coverage note: `codebase-memory-mcp` indexing exited with worker crash `-1073741819` on the 29,274-file checkout, so all architectural claims below are grounded in our 100% Python `ast` dependency graph and direct source line inspections across all 11 subsystem manuals.)*

---

## 1. Index of Exhaustive Subsystem Deep-Dive Manuals

| # | Subsystem | Detailed Line-by-Line Manual | Coverage Highlights |
|---:|---|---|---|
| 01 | Root Runtime & `run_agent.py` | [01_root_runtime_and_run_agent.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/01_root_runtime_and_run_agent.md) | 34 root modules (`14,753` LOC), `AIAgent` (14 mixins, 76 `__init__` args), `hermes_bootstrap.py`, `hermes_scope.py` `ContextVar` stack, `hermes_startup_watchdog.py`, `hermes_logging.py`, `batch_runner.py` |
| 02 | Core Agent Loop & Compression | [02_agent_core_loop_and_compression.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/02_agent_core_loop_and_compression.md) | `agent/conversation_loop.py`, 20+ `turn_*.py` phases, 3-tier system prompt (`stable -> context -> volatile`), `ContextCompressor` + `MicroCompactionMixin`, `tool_guardrails.py`, `anthropic_adapter.py`, `codex_responses_adapter.py`, `subagents/spawn.py` |
| 03 | Providers, Auth & Secret Isolation | [03_providers_and_auth.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/03_providers_and_auth.md) | `ProviderProfile` ABC, atomic hot-reload (`providers/plugin_reload.py`), 9-rung `resolve_runtime_provider`, PKCE OAuth, single-use refresh guard, `CredentialPool`, `agent/secret_scope.py` |
| 04 | Tools & Toolsets Runtime | [04_tools_and_toolsets.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/04_tools_and_toolsets.md) | `tools/registry.py`, `TOOLSETS` DAG, `arg_coercion.py`, `arg_validation.py`, `schema_sanitizer.py`, BM25 `deferral.py`, parallel/sequential segment batch planner, `INLINE_TOOL_EXECUTORS`, shadow-git checkpoints, 38 built-in tool modules |
| 05 | Persistence & SQLite State | [05_persistence_and_sqlite_state.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/05_persistence_and_sqlite_state.md) | `persistence_assembly.py` narrow door, 22 typed repository protocols (`persistence/core/backend.py`), WAL/FTS5/lineage schema, fail-open FTS & JSONL emergency rescue |
| 06 | Approval, Security & Session Rules | [06_approval_security_and_session_rules.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/06_approval_security_and_session_rules.md) | `SECURITY.md` OS-isolation model, `approval/gate.py`, 20+ lexer/detector modules in `approval/detection/`, `threat_patterns.py`, `smart.py` aux guardian, `browser_url_policy.py`, `utils/url_safety.py`, pure `session_rules/` |
| 07 | Skills, Memory & Learning Loop | [07_skills_memory_and_learning_loop.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/07_skills_memory_and_learning_loop.md) | Progressive disclosure (`SKILL.md`), `skills_index_delta.py`, bounded `MEMORY.md` (`2200`) / `USER.md` (`1375`), `MemoryProvider` plugins, cache-parity `background_review.py` fork, `curator.py` consolidation |
| 08 | Cron Scheduler & Background | [08_cron_scheduler_and_background.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/08_cron_scheduler_and_background.md) | `cron/` (69 files), Axis B `CronScheduler`, DST/IANA schedule math, `missed_runs.py`, `lifecycle_guard.py`, `prompt_scan.py`, `executions.db`, `deliveries.db`, `inbox.py` |
| 09 | Plugins, MCP & Boundaries | [09_plugins_mcp_and_boundaries.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/09_plugins_mcp_and_boundaries.md) | `PluginManager` & `PluginContext` (`ctx`), `plugins.isolation: host` RPC sandbox, single-select vs multi-select plugins, `scripts/boundary_lint.py`, full `tools/mcp/` lifecycle |
| 10 | Gateway, CLI, TUI, Web & ACP | [10_gateway_cli_tui_web_acp.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/10_gateway_cli_tui_web_acp.md) | Convergence onto canonical `SessionAuthority`, `GatewayRunner` (19 mixins), `COMMAND_REGISTRY` slash parity, `ui-tui` + `tui_gateway`, `web_server.py`, Electron `apps/desktop`, `acp_adapter/` |
| 11 | Terminal, Browser, Speech, Platform & PM | [11_terminal_browser_speech_platform_pm.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/modules/11_terminal_browser_speech_platform_pm.md) | `BaseEnvironment` (local/Docker/SSH/Modal/Daytona/Vercel), `CDPSupervisor` & Chromium launcher, streaming TTS/STT/voice mode, `hermes_platform`, `pm` toolchain manager, `utils/` SSRF/atomic I/O |

Visual diagrams for every subsystem live in [HERMES_GRAPH.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/HERMES_GRAPH.md) and the 1:1 Android port table lives in [ANDROID_REBUILD_MAPPING.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/ANDROID_REBUILD_MAPPING.md).

---

## 2. The Two Sacred Architectural Invariants (`AGENTS.md` L18–24)

1. **Per-Conversation Prompt Caching is Sacred**
   - At turn 1, `agent/system_prompt.py::build_system_prompt_parts()` constructs the system prompt in three ordered tiers: **`stable` → `context` → `volatile`**.
   - Within `context`, shared repository files (`.hermes.md`, `AGENTS.md`, `CLAUDE.md`) precede worktree-specific snapshots so multiple sessions in different git worktrees share a single prefix cache hit.
   - `restore_or_build_system_prompt()` (`agent/conversation_loop.py:L822-985`) freezes this string into `state.db` *before* creating the session row (`agent/turn_context.py:L1329-1346`), and historical user/assistant turns replay exact wire bytes via `api_content` sidecars (`L1489-1517`).
   - Mid-conversation additions **never mutate the frozen system prompt**:
     - `/steer` injects a standalone `role="user"` message after tool results (`agent/turn_iteration_prep.py`).
     - Skill changes on disk emit a one-shot note via `agent/skills_index_delta.py::stage_skills_index_note()` behind the cached prefix.
     - Memory updates persist atomically to `MEMORY.md`/`USER.md` on disk via `MemoryStore` (`tools/memory_tool_store.py`) while `_system_prompt_snapshot` stays untouched until the next session or compaction (`--now` is an explicit opt-in rebuild).
   - **The ONLY sanctioned mid-conversation context mutation is Context Compression** (`agent/context_compressor.py` / `ContextEngine`).

2. **The Core is a Narrow Waist; Capability Lives at the Edges**
   - Every frontend (`cli.py`, `ui-tui`, `apps/desktop`, `web_routers/`, `acp_adapter/`, `gateway/run.py`, `cron/scheduler.py`) converges through `SessionAuthority` (`gateway/session_authority.py`) onto one `AIAgent` core (`run_agent.py`).
   - Providers attach through one declarative dataclass ABC (`providers/base.py::ProviderProfile`), storage attaches through one door (`persistence_assembly.py::open_persistence`) exposing 22 typed repositories, and tools register into one deterministic `ToolRegistry` (`tools/registry.py`) enforced by `scripts/boundary_lint.py` ("plugins never touch core").

---

## 3. End-to-End Execution & Resilience Mechanics

### 3.1 `AIAgent` Initialization & Turn Lifecycle (`run_agent.py` + `agent/turn_*.py`)
- `AIAgent.__init__` (`run_agent.py:L238-295`) delegates 74 parameters to `agent/agent_init.py::init_agent` (`L2019-2174`), resolving `api_mode` across `chat_completions`, `codex_responses`, `anthropic_messages`, `codex_app_server`, and `acp`, enforcing a 64K minimum context floor (`_enforce_minimum_context`), and wiring `ContextEngine` (`ContextCompressor` by default).
- Inside `_run_conversation_turn()` (`agent/conversation_loop.py:L1657-1817`):
  1. `build_turn_context()` (`agent/turn_context.py:L1205-1424`) recovers rotated compaction sessions, validates or builds the frozen system prompt, runs `pre_llm_call` hooks, and stamps `api_content` sidecars.
  2. Each iteration checks `IterationBudget` (500 default; 250 for delegated subagents in `agent/subagents/spawn.py`), runs `prepare_iteration()` (draining `/steer` and `/redirect`, injecting 80% run-budget wrap-up nudges, and repairing broken role alternation via `session_rules/turns.py::repair_message_sequence()`).
  3. `assemble_api_request()` (`agent/turn_request_assembly.py:L133-303`) canonicalizes replay history, strips rejected thinking signatures, sanitizes tool calls, applies Anthropic `cache_control` breakpoints (`agent/prompt_caching.py`) **last**, and computes live pressure tokens.
  4. `run_preflight_gate()` (`agent/turn_preflight_gate.py`) prunes oversized old tool outputs (`_proactive_tool_result_prune`) and runs `ContextCompressor` if past threshold (`50%` agent, `85%` gateway hygiene).
  5. `_run_api_retry_loop()` (`agent/conversation_loop.py:L1588-1617`) executes streaming/non-streaming calls via `perform_api_call()`, recovering from `400` context overflows (`turn_overflow.py`), `length`/refusal truncations (`turn_truncation.py`), empty/thinking-only replies (`turn_empty_response.py`), and rotating credentials (`CredentialPool`) or failing over (`try_activate_fallback`) on `429`/`5xx`/auth errors.
  6. `run_tool_round()` (`agent/turn_tool_round.py` -> `agent/tool_executor.py`) plans `Parallel` vs `Sequential` segments (`_plan_tool_batch_segments`), runs `INLINE_TOOL_EXECUTORS` (`todo_list`, `memory`, `session_search`, `delegate_task`, `clarify`) or `tools/calls.py::handle_function_call`, applies `ToolCallGuardrailController` (`3` identical streak warn / cycle detection / stubbing), and commits tool rows in original emission order.
  7. `finalize_turn()` (`agent/turn_finalizer.py`) runs `turn_stop_gates.py`, optional `MicroCompactionMixin`, `sync_all` to memory providers, and spawns a cache-parity background review fork (`agent/background_review.py`) when memory/skill review cadences become due.

### 3.2 Multi-Profile Isolation (`hermes_scope.py` + `agent/secret_scope.py`)
- Under multiplexed daemons (`gateway.multiplex_profiles`) or Android workers, process-wide `os.environ` globals hold launch defaults. Every cross-turn worker (`cron/`, `gateway/`, `persistence/`, `providers/__init__.py`) therefore explicitly binds an immutable `ProfileScope` / `ContextVar` stack (`hermes_scope.py`, `agent/secret_scope.py`, `gateway/session_identity.py::RoutingIdentity`) before resolving `.env` secrets, SQLite DB handles, logs, or plugin layers.

### 3.3 Security & Fail-Closed Design (`SECURITY.md`, `approval/`, `session_rules/`)
- In-process `ApprovalGate` (`approval/gate.py`), lexer-aware shell threat detection (`approval/detection/*` — peeling wrappers, `env -S`, heredocs, `$'...'` ANSI-C escapes, quoted newlines, Windows hardlines), `PromptScanner` (`approval/threat_patterns.py`, `cron/prompt_scan.py`), and `utils/url_safety.py` DNS-pinned SSRF protection guard tool execution while `SECURITY.md` notes that true untrusted containment relies on OS-level isolation boundaries (sandboxes on server; Android app sandbox + explicit workspace jailing on Android).

---

## 4. Serverless On-Device Android Harness Verification Notes

Our Android rebuild in [android-harness](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness) preserves **all core Hermes invariants** completely on-device:
- Immutable `ProfileScope` isolation across profiles ([HermesScope.kt](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/scope/HermesScope.kt))
- Frozen 3-tier `PromptCacheSnapshot` + `SkillsIndexDelta` user-channel notices ([PromptSystem.kt](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/prompt/PromptSystem.kt))
- Direct OkHttp SSE streaming for both OpenAI-compatible and Anthropic Messages APIs (`cache_control: ephemeral` + thinking block replay) with exponential backoff and multi-provider `LlmRouter` fallback ([ProviderAndClients.kt](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/provider/ProviderAndClients.kt))
- Context compression + tool-result micro-pruning + offline extractive fallback ([ContextCompressor.kt](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/compression/ContextCompressor.kt))
- Sandboxed workspace files + checkpoints, Toybox `/system/bin/sh` + embedded WebView V8 JS runner, off-screen `VirtualDisplay` headless `AndroidBrowserAgent`, `AndroidSqliteSessionStore` (WAL + FTS4), `AndroidProfileVault` (Keystore AES-GCM), `HermesCronWorker` (`WorkManager`), and an OpenMinis-inspired high-contrast Material 3 personal assistant UI.
