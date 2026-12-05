# Subsystem 02: Agent Core Loop, Prompt Assembly, Caching & Context Compression — Line-by-Line Architectural Manual

> **Source Root:** `d:/D drive/bekar/New folder (4)/openduet final/hermes-android/hermes-agent-src/`  
> **Target Harness:** 100% Serverless Android Kotlin Harness (referencing OpenDuet `com.openduet.app.engine` & OpenMinis patterns)  
> **Scope:** `run_agent.py`, `agent/agent_init.py`, `agent/conversation_loop.py`, `agent/turn_*.py`, `agent/system_prompt.py`, `agent/prompt_builder.py`, `agent/prompt_caching.py`, `agent/context_engine.py`, `agent/context_compressor.py`, `agent/context_compressor_window.py`, `agent/micro_compaction.py`, `agent/conversation_compression.py`, `trajectory_compressor.py`, `agent/tool_executor.py`, `agent/inline_tool_executors.py`, `agent/tool_guardrails.py`, `agent/anthropic_adapter.py`, `agent/codex_responses_adapter.py`, `agent/auxiliary_client.py`, `agent/subagents/spawn.py`, `agent/AGENTS.md`, `website/docs/developer-guide/*.md`.

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Hermes Agent separates **what runs the loop** from **where turns originate** (CLI, Telegram/Discord/Slack gateways, ACP editor integration, cron workers, or delegated subagents) through a single orchestration facade: `AIAgent` in `run_agent.py` (`L216-L220`). Rather than embedding business logic inside one monolithic class, `AIAgent` composes 14 thin mixins (`L217-L220`) whose heavy implementations are decomposed into pure-function / phase modules under `agent/`:

- **Narrow-Waist Provider Normalization:** All upstream LLM wire dialects are normalized at the adapter boundary into an OpenAI Chat Completions-like internal message model (`role` in `{system, user, assistant, tool}`, `tool_calls`, and provenance-tagged reasoning sidecars). The three primary API modes resolved in `agent/agent_init.py` (`L271-L325`) are:
  - `chat_completions` (OpenAI-compatible `/chat/completions`, OpenRouter, Nous Portal, Ollama, vLLM, etc.)
  - `codex_responses` (OpenAI Responses API / ChatGPT Codex backend / xAI Responses, auto-upgraded for GPT-5.x on ChatGPT/Codex in `agent/agent_init.py` `L342-L351`)
  - `anthropic_messages` (Anthropic Messages API, Bedrock Anthropic, MiniMax/Kimi/Azure Foundry Anthropic endpoints)
  - Plus external loop-delegating transports checked in `agent/conversation_loop.py` (`_turn_without_loop()` `L1628-L1654`): `codex_app_server` and `acp` (`agent/AGENTS.md`).
- **Synchronous Turn Loop + Cooperative Budgets:** A conversation turn executes synchronously inside a thread-bound `while` loop (`run_conversation()` -> `_run_conversation_turn()` in `agent/conversation_loop.py` `L1657-L1890`) bounded by `(api_call_count < max_iterations and iteration_budget.remaining > 0) or _budget_grace_call` (`L1677-L1679`). `IterationBudget` defaults to `500` iterations on a top-level session (`website/docs/developer-guide/agent-loop.md`) and `250` on delegated child agents (`DEFAULT_MAX_ITERATIONS = 250` in `agent/subagents/spawn.py`).
- **Cache-Stable 3-Tier Prompts & Sidecar Replay:** Prompt caching cost economics dictate two strict invariants:
  1. **System Prompt Freeze:** Built once per session via `build_system_prompt_parts()` (`stable`, `context`, `volatile`) in `agent/system_prompt.py` and persisted to SQLite. Subsequent turns reuse the stored string verbatim as long as `_stored_prompt_matches_runtime()` (`agent/conversation_loop.py` `L987-L1014`) passes; ephemeral additions (memory prefetch, `pre_llm_call` plugin hooks, surface-switch notices, skills index deltas) are injected into the *outgoing user message copy* or `ephemeral_system_prompt`, never mutating the cached system prefix.
  2. **`api_content` Sidecar Replay:** Historical user/assistant turns carry the exact byte-for-byte wire `api_content` string sent live (`agent/turn_context.py` `L1489-L1517`), frozen around a per-turn admission clock `_current_turn_timestamp`.
- **Dual-Layer Compression & Pluggable Context Engines:**
  - `ContextCompressor` (`agent/context_compressor.py` + `agent/context_compressor_window.py`) operates inside `ContextEngine` (`agent/context_engine.py`), executing a 4-phase middle-turn summarization pipeline (`_plan_compaction_window` -> `summary_view` & handoff scan -> `_generate_summary` -> `_commit_window` & `_assemble_compressed`) triggered at `50%` of context length (clamped to `75%` floor on small `<50k` windows, and configurable via `model_thresholds`, `lean`/`legacy` tail modes, and `in_place=True` SQLite soft-archiving).
  - Gateway **hygiene compression** runs in headless pre-agent mode at `85%` (`threshold=0.85`, `preagent_only`) before queuing/forwarding requests (`agent/AGENTS.md`, `website/docs/developer-guide/context-compression-and-caching.md`).
  - Optional `MicroCompactionMixin` (`agent/micro_compaction.py`) performs incremental 1-exchange-per-turn rolling summarization after `finalize_turn` when `compression.micro_compact: true` (`website/docs/developer-guide/micro-compaction.md`).

---

## 2. Complete Module Coverage Table

> Every path below is relative to `hermes-agent-src/` unless prefixed otherwise. Only directly observed symbols and line ranges are listed.

| Module | Role in Subsystem | Key Classes / Constants / Functions (with Observed Line Ranges) |
|---|---|---|
| `agent/AGENTS.md` | Package developer contract | Documents facade mixins, `turn_*.py` flow, `INLINE_TOOL_EXECUTORS`, cache freeze, role alternation, dual compression, `DELEGATED_CHILD_ENV_MARKER` (`L1-L151`) |
| `website/docs/developer-guide/agent-loop.md` | Turn loop architecture spec | Documents `AIAgent`, 3 API modes, `IterationBudget` (`500`/`250`), 8 callback surfaces, retry & fallback (`L1-L243`) |
| `website/docs/developer-guide/prompt-assembly.md` | 3-tier prompt & delta spec | Documents `stable`/`context`/`volatile` tiers, `_stored_prompt_matches_runtime`, project context chain (`L1-L359`) |
| `website/docs/developer-guide/context-compression-and-caching.md` | Compression & cache spec | Documents dual-layer thresholds, usage anchors, cooldowns, `lean`/`legacy` tails, `system_and_3` caching (`L1-L893`) |
| `website/docs/developer-guide/micro-compaction.md` | Micro-compaction spec | Documents post-turn 1-exchange compaction, defrag (`2000` tokens), 3-failure skip (`L1-L412`) |
| `run_agent.py` | Public `AIAgent` facade | `_StreamErrorEvent` (`L202-L214`), `AIAgent` (`L216-L280+`), helper forwarders & review queues (`L151-L200`, `L297-L911`) |
| `agent/agent_init.py` | `AIAgent.__init__` decomposition | `_EXPLICIT_API_MODES` (`L271-L274`), `_resolve_api_mode` (`L277-L325`), `_finalize_routing` (`L328-L410`), state dicts (`L420-L556`, `L1992-L2016`), `_init_prompt_cache_config` (`L559-L599`), `_load_tools` (`L972-L1039`), `_init_memory` (`L1117-L1191`), `_parse_compression_config` (`L1332-L1407`), `_resolve_context_length` (`L1636-L1709`), `_select_context_engine` (`L1712-L1761`), `_build_context_engine` (`L1782-L1865`), `init_agent` (`L2019-L2174`) |
| `agent/conversation_loop.py` | Outer turn loop & helpers | `_midturn_request_pressure_tokens` (`L97-L124`), `_maybe_inject_run_budget_wrapup` (`L138-L170`), `_apply_active_turn_redirect` (`L336-L376`), `_restore_or_build_system_prompt` (`L822-L985`), `_stored_prompt_matches_runtime` (`L987-L1014`), `_CANON_ARGS_CACHE` (`L1035-L1059`), `_LoopState` (`L1471-L1551`), `_LATCHED_VERDICT_FIELDS` (`L1564`), `_run_phase` (`L1567-L1585`), `_run_api_retry_loop` (`L1588-L1617`), `_turn_without_loop` (`L1628-L1654`), `_run_conversation_turn` (`L1657-L1817`), `run_conversation` (`L1820-L1890`), `_close_durable_failed_turn` (`L1937-L1992`) |
| `agent/turn_context.py` | Once-per-turn setup & wire builder | `_preflight_request_tokens` (`L51-L100`), `build_turn_context` (`L1205-L1424`), `_sanitize_model_for` (`L1426-L1443`), `build_api_messages` (`L1445-L1561`) |
| `agent/turn_preflight_gate.py` | Iteration preflight gate | `run_preflight_gate` (`L1-L102`) |
| `agent/turn_preflight.py` | Preflight & post-tool compression | `PreflightGateVerdict`, `run_preflight_compression` (`L58-L227`), `PostToolCompressionVerdict`, `compress_after_tool_results` (`L246-L378`), `_proactive_tool_result_prune` (`L381-L435`) |
| `agent/turn_iteration_prep.py` | Per-iteration prep & retry restarts | `prepare_iteration` (`L144-L258`), `announce_api_call` (`L307-L337`), `begin_iteration` (`L352-L417`), `apply_retry_restarts` (`L437-L566`) |
| `agent/turn_request_assembly.py` | Outgoing payload preparation | `AssembledRequest`, `assemble_api_request` (`L133-L303`) |
| `agent/turn_api_request.py` | Kwargs, headers & middleware | `ApiRequestBuild`, `build_request_payload` (`L115-L183`), `build_api_request` (`L186-L228`) |
| `agent/turn_api_call.py` | API execution, interrupt & rate guard | `_should_stream` (`L46-L69`), `perform_api_call` (`L72-L163`), `handle_api_interrupt` (`L177-L218`), `nous_rate_limit_guard` (`L233-L298`) |
| `agent/turn_api_error.py` | API error routing & backoff | `handle_api_error` (`L54-L240`), `_is_local_validation_error` (`L243-L256`), `settle_unrecovered_error` (`L272-L450`), `recover_with_pool_unless_declined` (`L453-L461`) |
| `agent/turn_response_intake.py` | Response normalization | `normalize_model_response` (`L170-L252`) |
| `agent/turn_response_check.py` | Validation, usage & cache warming | `check_api_response` (`L94-L229`), `retry_invalid_response` (`L247-L364`) |
| `agent/turn_overflow.py` | Context/payload overflow recovery | `_recover_payload_too_large` (`L220-L276`), `_clamp_output_cap` (`L279-L313`), `_adopt_provider_context_limit` (`L316-L357`), `_recover_context_length` (`L360-L453`), `recover_from_overflow` (`L464-L508`) |
| `agent/turn_context_compaction.py` | Turn-start, idle & preflight passes | `_refund_api_call`, `run_turn_start_compaction`, `idle_compaction_admission`, `_idle_compaction`, `_preflight_compression`, `_run_preflight_passes` (`L1-L562`) |
| `agent/turn_truncation.py` | `length` / `incomplete` / filter recovery | `collapse_continuation_trail`, `_continue_text` (max 4), `boosted_output_cap`, `_retry_truncated_tool_call` (max 4), `recover_from_truncation`, `continue_codex_incomplete` (max 3), `handle_content_policy_refusal` (`L1-L784`, `L801-L844`) |
| `agent/turn_tool_round.py` | Tool validation, persist & dispatch | `run_tool_round`, `stage_tool_call_message`, `_HOUSEKEEPING_TOOLS`, `_LINE_IS_REPLY_TOOLS` (`L1-L321`) |
| `agent/turn_final_response.py` | Text reply checks & delivery prep | `_promoted_reasoning_answer`, `_handoff_echo_action`, `finish_text_response` (`L1-L459`) |
| `agent/turn_empty_response.py` | Empty/thinking-only recovery ladder | `EmptyResponseVerdict` (`L67-L83`), `add_empty_response_retry_hint` (`L85-L103`), `_retry_empty` (`L105-L155`), `_machinery_quiet_exit` (`L244-L269`), `recover_empty_response` (`L271-L405`) |
| `agent/turn_stop_gates.py` | Pre-final completion gates | `StopGateVerdict` (`L26-L34`), `_late_lsp_verdicts` (`L95-L118`), `_verify_on_stop_nudge` (`L36-L51`), `_pre_verify_nudge` (`L53-L78`), `_kanban_stop_nudge` (`L80-L93`), `apply_stop_gates` (`L134-L223`) |
| `agent/turn_recovery.py` | Provider-error & backoff handlers | `recover_before_classification`, `recover_after_classification`, `compute_error_backoff`, `interruptible_backoff_sleep`, `ClassifiedErrorVerdict` (`L1645-L1663`), `route_classified_error` (`L1-L1541`, `L1601-L1954`) |
| `agent/turn_finalizer.py` | Turn closure, budget fallback, hooks | `_handle_max_iterations`, `_micro_compact_after_turn`, `_apply_output_hooks`, `settle_held_final`, `fence_result_reply`, `_mirror_turn_to_memory`, `finalize_turn` (`L1-L932`) |
| `agent/system_prompt.py` | 3-tier system prompt orchestrator | `_frozen_plugin_prompt_sections`, `_session_start_like`, `_tool_guidance_block`, `_skills_prompt`, `_coding_parts`, `build_system_prompt_parts`, `build_system_prompt`, `invalidate_system_prompt`, `reconstruct_static_prefix` (`L1-L917`) |
| `agent/prompt_builder.py` | Identity, context files & hints | `_read_text_with_timeout`, `_scan_context_content`, `DEFAULT_AGENT_IDENTITY`, `STEER_MARKER_OPEN`, `CONTEXT_FILE_MAX_CHARS = 20_000`, `_SKILLS_PROMPT_CACHE_MAX = 32`, `load_soul_md`, `build_context_files_prompt` (`L1-L655`, `L802-L1807`) |
| `agent/prompt_caching.py` | Anthropic cache breakpoint planner | `PromptCachePlan`, `AUTO_CACHE_TTL`, `MACHINE_PACED_SOURCES`, `effective_cache_ttl`, `build_prompt_cache_plan`, `apply_anthropic_cache_control` (`L1-L538`) |
| `agent/context_engine.py` | Pluggable context-engine ABC | `ContextEngine` ABC, `sanitize_memory_context`, `CompactionProgressText`, `automatic_compaction_status_message` (`L1-L266`) |
| `agent/context_compressor.py` | Core 4-phase compressor | `_TIMEOUT_COOLDOWN_LADDER = (60, 300, 900)`, `_CONSECUTIVE_OVERLOAD_ABORT_ESCALATION = 3`, `ContextCompressor` (`L2047-L5099`), `update_from_response` (`L2771-L2813`), `_generate_summary` (`L3533-L3607`), `_assemble_compressed` (`L5069-L5099`) |
| `agent/context_compressor_window.py` | Window planning & archival mixin | `summary_view`, `CompactionWindowMixin` (`_protect_head_size`, `_compress_window`, `_plan_compaction_window`, `_commit_window`, `_assemble_with_archive_list`) (`L1-L216`) |
| `agent/micro_compaction.py` | Rolling per-turn micro-compaction | `MicroCompactionMixin` (`_resolve_compact_cursor`, `_find_one_exchange`, `_micro_summarize_one`, `_defrag_rolling_summary`, `_micro_compact`, `_sync_micro_compact_to_db`) (`L1-L575`) |
| `agent/conversation_compression.py` | Compression coordinator, leases & DB sync | `CompressionCommitFence` (`L395-L530+`), `_CompressionLease` (`L2436-L2520`), `compress_context` (`L3921-L4177`) |
| `trajectory_compressor.py` | Offline ShareGPT dataset compressor | `CompressionConfig` (`L106-L150`), `TrajectoryMetrics` (`L153-L180`), `AggregateMetrics` (`L186-L245`), `TrajectoryCompressor` (`L282-L737`) |
| `agent/tool_executor.py` | Tool dispatch & concurrency engine | `_MAX_TOOL_WORKERS = 8`, `_DEFAULT_CONCURRENT_TOOL_TIMEOUT_S = 420.0`, `_ConcurrentToolAuthorizationGate`, `_StartOrderGate`, `execute_tool_calls_concurrent`, `execute_tool_calls_sequential`, `execute_tool_calls_segmented` (`L1-L2000`) |
| `agent/inline_tool_executors.py` | Agent-bound in-thread tools | `InlineToolContext`, `INLINE_TOOL_EXECUTORS` (18 keys), `resolve_invoke_tool_executor`, `pre_registry_route` (`L1-L430`) |
| `agent/tool_guardrails.py` | Repetition, cycle & budget guardrails | `STALL_GUARD_IDENTICAL_CALL_THRESHOLD = 3`, `_STALL_GUARD_MAX_CYCLE_PERIOD = 4`, `_STALL_GUARD_CYCLE_HISTORY = 64`, `ToolCallGuardrailController` (`L1-L777`) |
| `agent/anthropic_adapter.py` | Anthropic Messages SDK & OAuth adapter | `THINKING_BUDGET`, `ADAPTIVE_EFFORT_MAP`, `_auth_style` (`L515-L533`), `build_anthropic_client` (`L535-L573`), `build_anthropic_bedrock_client` (`L575-L600`), `_apply_claude_code_identity` (`L664-L689`), `build_anthropic_kwargs` (`L725-L793`), `_UsageNormalizingStream` (`L836-L863`), `create_anthropic_message` (`L936-L962`) |
| `agent/codex_responses_adapter.py` | OpenAI/Codex/xAI Responses adapter | `ResponsesEndpointQuirks` (`L24-L32`), `strip_unverified_reasoning_items` (`L126-L153`), `_WireCallIds` (`L600-L627`), `_chat_messages_to_responses_input` (`L671-L790`), `classify_responses_route` (`L805-L820`), `apply_developer_instructions_if_needed` (`L1101-L1121`), `_OutputScan` (`L1302-L1361`), `_normalize_codex_response` (`L1372-L1463`) |
| `agent/auxiliary_client.py` | Side-task LLM router & watchdogs | `_CodexStreamGuard` (`L1095-L1200+`), `_resolve_auto_route` (`L4420-L4446`), `resolve_provider_client` (`L5165+`), `call_llm` (`L7776-L7824`), `async_call_llm` (`L8071-L8093`) |
| `agent/subagents/spawn.py` | Parallel subagent delegation | `DEFAULT_MAX_ITERATIONS = 250`, `_apply_child_cache_ttl`, `_apply_child_compression_cap`, `_build_child_agent`, `_run_single_child`, `delegate_task` (`L1-L727`) |
| `android-app/.../engine/` (OpenDuet) | Existing Android Kotlin runtime | `AgentEngine.kt` (`L1-L494`), `LlmClient.kt` (`L1-L140+`), `LlmRetryPolicy.kt` (`L1-L215`), `ToolLoopDetector.kt` (`L1-L116`), `ToolExecutor.kt` (`L1-L160+`), `SandboxExecutor.kt` (`L1-L249`), `BrowserAgent.kt` (`L70-L177`) |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 Initialization, Routing & Config Resolution (`run_agent.py`, `agent/agent_init.py`)

`AIAgent.__init__` (`run_agent.py` `L238-L280+`) delegates all construction work to `init_agent(agent, ...)` (`agent/agent_init.py` `L2019-L2174`), which structures internal mutable attributes across five declarative state tables (`L420-L556`, `L1992-L2016`):

- **`_CONTROL_STATE` (`L420-L456`)**: `_interrupted`, `_hard_interrupt_requested` (`threading.Event`), `_pending_redirect` (`Optional[str]`), `_pending_redirect_lock` (`threading.Lock`), `_model_request_active`, `_pending_interrupt_reason`, `_active_stream`, `_active_api_executor`, `_pending_steers`, `_cancel_all_steers`, `_compression_lock_holder`.
- **`_TURN_STATE` (`L459-L486`)**: Per-turn ephemeral flags reset in `_reset_per_turn_agent_state`, including `_empty_content_retries`, `_thinking_prefill_retries`, `_post_tool_empty_retried`, `_empty_response_retry_hint`, `_dropped_toolcall_retries`, `_last_content_with_tools`, `_last_content_tools_all_housekeeping`, `_verification_stop_nudges`, `_pre_verify_nudges`, `_kanban_stop_nudges`, `_lsp_turn_end_notes`, `_hold_stream`, `_response_was_previewed`, `_iteration_budget_warned`, `_run_budget_warned`.
- **`_SESSION_STATE` (`L489-L529`)**: Session-lifetime caches & pins (`_cached_system_prompt`, `_pinned_tools`, `_pinned_plugin_prompt_sections`, `_session_messages`, `_usage_anchor`, `_codex_reasoning_replay_enabled`, `_rejected_anthropic_thinking_signatures`, `session_id`, `parent_session_id`, `_user_turn_count`, `_cache_tier_upgraded`).
- **`_STREAM_STATE` (`L532-L556`)** and **`_USAGE_STATE` (`L1992-L2016`)**: Stream chunk accumulators and token/cost accounting counters.

#### Wire Mode Resolution (`L271-L410`)
1. `_resolve_api_mode` (`L277-L325`) checks explicit overrides (`_EXPLICIT_API_MODES = {"chat_completions", "codex_responses", "anthropic_messages", "codex_app_server", "acp"}`), provider profiles, Anthropic endpoints, or model/URL heuristics (OpenAI Codex backend or xAI Responses endpoints).
2. `_finalize_routing` (`L328-L410`) validates `base_url`/`provider` consistency and automatically upgrades `gpt-5.x` models routed through ChatGPT/Codex onto `codex_responses`.
3. `_init_prompt_cache_config` (`L559-L599`) initializes cache config (`prompt_caching.enabled`, `prompt_caching.cache_ttl`, warmer settings).
4. `_parse_compression_config` (`L1332-L1407`), `_resolve_context_length` (`L1636-L1709`), `_enforce_minimum_context` (`L1868-L1906`), `_select_context_engine` (`L1712-L1761`), and `_build_context_engine` (`L1782-L1865`) resolve the model's context window (including `model_thresholds`, `local` window settings, LMStudio probing), enforce minimum viable window floors, instantiate the configured `ContextEngine` (`context.engine`, defaulting to `ContextCompressor`), and inject engine-provided tools (`_inject_context_engine_tools` `L1928-L1977`).

---

### 3.2 Turn Loop State Machine (`agent/conversation_loop.py` & `agent/turn_*.py`)

```mermaid
flowchart TD
    Entry["run_conversation() / _run_conversation_turn()"] --> TC["build_turn_context() (turn_context.py)"]
    TC --> WithoutLoop{"_turn_without_loop()? (codex_app_server / pre_llm_call veto)"}
    WithoutLoop -- "Yes" --> Fin["finalize_turn() (turn_finalizer.py)"]
    WithoutLoop -- "No" --> BudgetCheck{"api_call_count < max_iterations AND budget.remaining > 0 OR _budget_grace_call"}
    BudgetCheck -- "Exhausted" --> MaxIter["_resolve_budget_fallback() / _handle_max_iterations()"] --> Fin
    BudgetCheck -- "Continue" --> Begin["begin_iteration() (turn_iteration_prep.py)"]
    Begin --> Prep["prepare_iteration() (/steer drain, budget wrapup, sequence repair)"]
    Prep --> ReqAsm["assemble_api_request() (turn_request_assembly.py -> build_api_messages)"]
    ReqAsm --> Preflight["run_preflight_gate() (turn_preflight_gate.py -> turn_preflight.py)"]
    Preflight --> RetryLoop["_run_api_retry_loop(): build_api_request -> perform_api_call -> check_api_response"]
    RetryLoop -- "Error / Overflow" --> ErrH["handle_api_error() (turn_api_error -> turn_overflow / turn_recovery)"]
    ErrH -- "Restart / Compacted" --> Restarts["apply_retry_restarts()"] --> BudgetCheck
    ErrH -- "Unrecovered" --> Fin
    RetryLoop -- "Response OK" --> Intake["normalize_model_response() (turn_response_intake.py)"]
    Intake -- "Tool calls present" --> ToolRound["run_tool_round() (turn_tool_round.py -> tool_executor + guardrails)"]
    ToolRound -- "Halt guardrail?" --> Fin
    ToolRound -- "Next turn" --> BudgetCheck
    Intake -- "No tool calls" --> TextResp["finish_text_response() (turn_final_response.py)"]
    TextResp -- "Empty ladder / Stall / Stop gate nudge" --> BudgetCheck
    TextResp -- "Final accepted" --> Fin
```

#### Outer Entry & Session Boundary (`agent/conversation_loop.py` `L1657-L1992`)
- `run_conversation()` (`L1820-L1890`) acquires `native_turn_images()`, executes `_run_conversation_turn()` inside a `try/finally` that unconditionally runs `end_voice_turn_route` and `end_turn_prompt_cache_warming`, then invokes `fence_result_reply`, `lead_failed_turn_with_primary_auth`, `settle_held_final`, `export_current_turn_boundary`, `turn_tool_tally.export`, and `_close_durable_failed_turn` (`L1937-L1992`).
- `_run_conversation_turn()` (`L1657-L1817`) initializes `_LoopState` (`L1471-L1551`), runs `build_turn_context()`, checks `_turn_without_loop()` (`L1628-L1654`), plays audio prelude if applicable, and enters the `while` loop guarded by `handle_outer_loop_error` (`_MAX_OUTER_LOOP_ERRORS = 8`).
- Phase dispatching uses `_run_phase` (`L1567-L1585`), copying `_CTX_FIELDS` (`L1555-L1559`) and monotonically latching `_LATCHED_VERDICT_FIELDS` (`("_provider_overflow_recovery_pending",)` at `L1564`) so once a provider signals overflow inside `handle_api_error`, no subsequent reset accidentally disarms reactive compaction.

#### Phase 1: Turn Initialization (`agent/turn_context.py` `L1205-L1424`)
`build_turn_context()` enforces strict ordering invariants (`L1219-L1221`):
1. `install_safe_stdio()` & reset `agent._turn_author`, `agent._turn_display_kind` (`L1225-L1240`).
2. `recover_rotated_compression_session(agent)` (`L1233-L1235`) before binding thread/log/turn IDs so all work lands on the post-rotation canonical child session.
3. Restore primary runtime (`agent._restore_primary_runtime()`), surface any deferred fallback notice, refresh MCP tools between turns (`L1253-L1262`).
4. `_bind_turn_identity()` + `_reset_per_turn_agent_state()` (freezes `agent._current_turn_timestamp` used by `canonicalize_replay_history`), copy caller history, stage `user_msg`, `_hydrate_from_history()`, `bind_image_token_cost()`, append `user_msg`, increment `_user_turn_count`, call `maybe_upgrade_cache_tier(agent)` (`L1269-L1314`).
5. **System Prompt BEFORE DB Row:** `refresh_warm_prompt()` and `restore_or_build_system_prompt()` (`L1329-L1331`) run **before** `_ensure_session_row()` (`L1346`) so SQLite never persists `system_prompt=NULL` on turn 1 (which would cause a spurious rebuild + prefix cache miss on turn 2, `L1244-L1248`).
6. Flush carried-forward `_PERSIST_AFTER_ADMISSION_INTERRUPT` rows (`L1351-L1357`) before compaction can archive them.
7. Run `_collect_pre_llm_call_context()` (`L1361-L1367`). If any plugin vetoes (`plugin_block_message`), `run_turn_start_compaction()`, `_memory_turn_start_and_prefetch()`, and `_maybe_title_session_at_turn_start()` are all skipped (`L1368-L1397`), withholding the prompt via `_withhold_blocked_prompt()`.
8. Stamp `api_content` sidecar (`_stamp_api_content_sidecar` for text or `_append_multimodal_context` for list content, skipped under MoA and `codex_app_server` at `L1400-L1413`), then `_persist_turn_start()` (`L1414`).

#### Phase 2 & 3: Iteration Prep (`agent/turn_iteration_prep.py` `L144-L566`)
- **`begin_iteration` (`L352-L417`):**
  1. Drains pending redirect (`_apply_active_turn_redirect()` in `conversation_loop.py` `L336-L376`, stamping `_INTERRUPT_SCAFFOLD_MARKER` if needed) and checks hard interrupt.
  2. Checks review input budget (`_review_input_budget_exhausted`).
  3. Consumes budget: if `iteration_budget.remaining > 0`, decrements via `iteration_budget.consume()` and increments `api_call_count += 1`; if running on `_budget_grace_call`, consumes the grace slot instead.
- **`prepare_iteration` (`L144-L258`):**
  1. Detects mid-turn Nous wire switch, fires `step_callback`, increments `_iters_since_skill`, adopts refreshed Nous keys.
  2. Drains queued `/steer` messages as **standalone `role="user"` rows** into `messages` (an intentional exception to strict role alternation; `agent/AGENTS.md` & `prompt_builder.py` `STEER_MARKER_OPEN`/`_CLOSE`).
  3. Calls `_maybe_inject_run_budget_wrapup()` (`conversation_loop.py` `L138-L170`), which at **80%** of `run_budget_seconds` appends a wrap-up nudge onto the newest non-persisted `role=="tool"` row.
  4. Sanitizes corrupted tool call arguments (`_sanitize_tool_call_arguments`), neutralizes replay echo ghosts (`_neutralise_replay_echo_ghosts`), repairs broken alternation or orphan tool calls (`repair_message_sequence_with_cursor`), and re-anchors `current_turn_user_idx` via `reanchor_current_turn_user_idx()`.

#### Phase 4: Wire Request Assembly (`agent/turn_request_assembly.py` `L133-L303`, `agent/turn_context.py` `L1445-L1561`)
1. `build_api_messages()` (`turn_context.py` `L1445-L1561`):
   - Splits `messages` at `split = current_turn_user_idx`: runs `canonicalize_replay_history(messages[:split], now=agent._current_turn_timestamp)` on historical turns, leaves `messages[split:]` (live tool turns of the active turn) untouched (`L1475-L1477`).
   - Deep structural clone via `_clone_message_for_send()` (`conversation_loop.py` `L1062-L1070`).
   - Pops `api_content`, `PERSISTENCE_ONLY_MESSAGE_FIELDS`, `finish_reason`, `_length_continuation_fragment`, `_length_continuation_nudge`; transfers stamped reasoning tokens (`REQUEST_REASONING_TOKENS`).
   - For historical `user`/`assistant` rows with non-empty `api_content`, restores `api_msg["content"] = _api_content` verbatim; for current turn user row, uses `api_content` stamp or composes live.
   - Copies route-appropriate reasoning (`_copy_reasoning_content_for_api`), fills empty non-final wire payloads (`fill_empty_non_final_wire_payload`), strips Codex-only fields (`call_id`, `response_item_id`) on strict OpenAI APIs (`_sanitize_tool_calls_for_strict_api`).
   - Replays retained recent images (`replay_for_agent`) and suppresses rejected Anthropic thinking signatures (`apply_rejected_thinking_suppression`).
   - Prepends `[{"role": "system", "content": effective_system}]` (appending `ephemeral_system_prompt` only onto the outgoing system copy).
2. `assemble_api_request()` (`turn_request_assembly.py` `L133-L303`):
   - Applies MoA context + `prefill_messages` clone -> `ContextEngine.select_context` hook -> `apply_rejected_thinking_suppression` -> `_sanitize_api_messages` -> `evict_stale_outbound_tool_images` -> `_drop_thinking_only_and_merge_users` -> whitespace strip & `_canonicalize_api_tool_calls` (LRU/bounded `_CANON_ARGS_CACHE`: max `4096` entries / `32MB` in `conversation_loop.py` `L1035-L1059`) -> `_sanitize_messages_surrogates` -> `add_empty_response_retry_hint` (`turn_empty_response.py` `L85-L103`) -> **`plan_request_cache` LAST** -> measures request pressure (`anchored_context_tokens` else `_midturn_request_pressure_tokens`, floored by `_pressure_with_real_floor`) -> `drop_request_reasoning_tokens`.

#### Phase 5: Preflight Compression Gate (`agent/turn_preflight_gate.py` & `agent/turn_preflight.py`)
`run_preflight_gate()` (`turn_preflight_gate.py` `L1-L102`) executes before sending:
1. Checks Ollama context limit exhaustion (`_ollama_context_limit_error()` `conversation_loop.py` `L419-L446`).
2. Checks if provider overflow preflight compression was armed on a prior error.
3. Fails closed if prior compression made insufficient progress (`_fail_closed_on_insufficient_progress`).
4. Delegates to `run_preflight_compression()` (`turn_preflight.py` `L58-L227`), which invokes `_proactive_tool_result_prune()` (`L381-L435`, pruning old tool outputs past `_PRUNE_MIN_CHARS = 200`) and `_preflight_compression()` / `_run_preflight_passes()` (`turn_context_compaction.py`). When compression rewrites history, the outer iteration restarts to re-assemble `api_messages`.

#### Phase 6: Inner API Retry & Dispatch Loop (`turn_api_request.py`, `turn_api_call.py`, `turn_api_error.py`, `turn_overflow.py`, `turn_recovery.py`, `turn_response_check.py`)
`_run_api_retry_loop()` (`conversation_loop.py` `L1588-L1617`) drives repeated attempts within one logical iteration:
1. `nous_rate_limit_guard()` (`turn_api_call.py` `L233-L298`): honors provider rate-limit reset windows before dispatch.
2. `build_api_request()` (`turn_api_request.py` `L186-L228`) -> `build_request_payload()` (`L115-L183`): cancels background prompt-cache warmer, reapplies reasoning echo & `_redecorate_prompt_cache_for_provider`, strips images if model previously rejected them, builds wire kwargs (`_build_api_kwargs` -> `sanitize_outbound_kwargs` / Codex `_preflight_codex_api_kwargs`), bypasses OpenRouter cache on empty retry, sets user/agent initiator headers (`_apply_user_turn_request_headers`), applies middleware, records telemetry attempt, starts `start_in_flight_prompt_cache_warming`, fires `pre_api_request` hook, optionally dumps payload (`HERMES_DUMP_REQUESTS`).
3. `perform_api_call()` (`turn_api_call.py` `L72-L163`): sets `_model_request_active = True` under `_pending_redirect_lock`, dispatches via `relay_llm.execute` or `_interruptible_streaming_api_call` (when `_should_stream()` `L46-L69` holds), then verifies whether a `/steer` redirect arrived across the response boundary.
4. Response vs Error paths:
   - **Normal Response (`check_api_response` `turn_response_check.py` `L94-L229`):** validates shape (`validate_response_shape` -> `retry_invalid_response` `L247-L364`), intercepts `finish_reason == "content_filter"` (`handle_content_policy_refusal` erases the refused turn cleanly), intercepts `finish_reason == "length"` (`recover_from_truncation`), records usage (`record_response_usage` -> `ContextCompressor.update_from_response`), starts `start_prompt_cache_warming`, completes `relay_llm.complete_logical_call`.
   - **Interrupt (`handle_api_interrupt` `turn_api_call.py` `L177-L218`):** rolls back speculative preflight display tokens, cleanly records/returns partial or interrupt result.
   - **API Error (`handle_api_error` `turn_api_error.py` `L54-L240`):**
     - `recover_before_classification()` (`turn_recovery.py`): handles `UnicodeEncodeError` surrogate/ASCII scrubbing, Anthropic `fast_mode=0` downgrade, image/reasoning-key rejections, `AnthropicBedrock` Converse fallback.
     - Classifies error -> checks overflow (`recover_from_overflow()` in `turn_overflow.py` `L464-L508`): `_recover_payload_too_large` (byte-scored 95% threshold, `L220-L276`), `_clamp_output_cap` (`safe_out = min(available_out, local_available_out) - 64`, `L279-L313`), `_adopt_provider_context_limit` (`L316-L357`), `_recover_context_length` (`L360-L453` with `< 0.5 * window` unexplained-local-rejection guard).
     - `route_classified_error()` + `recover_after_classification()` (`turn_recovery.py`): handles 402 clamp, Codex `reject_all_turns`, Codex stale encrypted reasoning strip/kill-switch on 400/401, Nous paid entitlement refresh, `CredentialPool` rotation, multimodal/thinking downgrades, OAuth `context-1m` beta drop, 401 token refresh, long-context tier cap (`_LONG_CONTEXT_TIER_CAP = 200000`).
     - `settle_unrecovered_error()` (`turn_api_error.py` `L272-L450`): activates fallback chain (`_try_activate_fallback`) or sleeps via `compute_error_backoff()` + `interruptible_backoff_sleep()` (`200ms` slices, `30s` heartbeat). If retry requires rebuilding history/kwargs, sets restart flags resolved in `apply_retry_restarts()` (`turn_iteration_prep.py` `L437-L566`, bounded by `max_retries` on `restart_count`).

#### Phase 7: Response Normalization & Branch Dispatch (`turn_response_intake.py`, `turn_tool_round.py`, `turn_final_response.py`)
`normalize_model_response()` (`turn_response_intake.py` `L170-L252`) normalizes the raw SDK response via `normalize_response_for_agent()`, splices provider projection, fires `post_api_request` hook, relays reasoning via `_relay_thinking`, enforces `has_incomplete_scratchpad` (max 2 retries), and runs `continue_codex_incomplete()` (`turn_truncation.py` max 3 retries; a 3rd reasoning-only incomplete streak activates fallback + grace call).

- **Tool Branch (`run_tool_round` `agent/turn_tool_round.py` `L1-L321`):**
  1. `validate_tool_calls` -> `expand_local_tool_batches` -> `_deduplicate_tool_calls(_cap_delegate_task_calls(...))` -> `normalize_provider_tool_call_ids`.
  2. Tracks `_HOUSEKEEPING_TOOLS` and `_LINE_IS_REPLY_TOOLS` (`_last_content_tools_all_housekeeping`, so an empty model follow-up right after housekeeping tools reuses prior narration cleanly).
  3. **Persist-Before-Execute Invariant:** `stage_tool_call_message()` appends the assistant tool-call message and immediately calls `_flush_messages_to_session_db()` *before* executing any tool, preventing orphan results or lost tool calls if interrupted mid-tool.
  4. Runs `_execute_tool_calls()` (concurrent or sequential via `agent/tool_executor.py`), calls `finish_tool_round`, checks `ToolCallGuardrailController` halt verdict, refunds `execute_code` budget if configured, and triggers post-tool compression via `compress_after_tool_results()` (`turn_preflight.py` `L246-L378`).
- **Final Text Branch (`finish_text_response` `agent/turn_final_response.py` `L1-L459`):**
  1. Attempts `_promoted_reasoning_answer` and checks `_handoff_echo_action`.
  2. If empty/thinking-only: runs `recover_empty_response()` (`agent/turn_empty_response.py` `L271-L405`) strictly in order:
     - `_partial_stream_reply()` (`L230-L241`) -> `"partial_stream_recovery"`
     - `_machinery_quiet_exit()` (`L244-L268`, persists `"[SILENT]"` for `internal_notification`/`process_complete`/`async_delegation_complete` when no tool ran) -> `"notification_no_reply"`
     - `take_housekeeping_reply_line()` (`L213-L227`) -> `"fallback_prior_turn_content"`
     - One post-tool nudge (`_post_tool_empty_retried`, `_EMPTY_TOOL_RESPONSE_NUDGE`)
     - Up to 2 thinking-only completion reminders (`_thinking_prefill_retries < 2`, `_CODEX_INCOMPLETE_NUDGE`)
     - Budgeted retries via `_retry_empty()` (`jittered_backoff(n, base_delay=5.0, max_delay=60.0)`) with deterministic-empty short-circuit
     - Fallback activation (`_try_activate_fallback()`, refunding the failed call via `_refund_api_call`)
     - Terminal `"(empty)"` sentinel row (`_terminal_empty()`, `L157-L200`).
  3. Checks stall/degenerate continuations (`trailing_continue_intent`, `looks_like_degenerate_final`, `_looks_like_codex_intermediate_ack`, sharing `codex_ack_continuations < 2`), length continuation fragment absorption (`_join_truncated_parts` with `_MIN_CONTINUATION_OVERLAP = 32`), runaway repetition guard (`is_runaway_repetition`), and dropped-tool-call recovery (max 3).
  4. Pops transient recovery scaffolding, then executes **`apply_stop_gates()`** (`agent/turn_stop_gates.py` `L134-L223`) in strict order:
     - `_late_lsp_verdicts()` (max `_MAX_LSP_TURN_END_NOTES = 3`, durable user row)
     - `_verify_on_stop_nudge()` (`_verification_stop_synthetic`)
     - `_pre_verify_nudge()` (`pre_verify` plugin hook when `_turn_file_mutation_paths` is non-empty, `_pre_verify_synthetic`)
     - `_kanban_stop_nudge()` (requires `kanban_complete`/`kanban_block`/`kanban_request_review`/`kanban_request_changes`, `_kanban_stop_synthetic`).
     Each gate retains `final_response` as `pending_verification_response` for budget-exhaustion fallback and re-enters the outer loop.
  5. Calls `apply_llm_output_transform()` (`turn_finalizer.py`) **before** appending & flushing the final assistant row.

#### Phase 8: Turn Finalizer (`agent/turn_finalizer.py` `L1-L932`)
- On budget exhaustion, `_resolve_budget_fallback` -> `_handle_max_iterations` performs a toolless summary generation pass (and CAS failure handling for kanban tasks) or uses `pending_verification_response`.
- `_rollback_interrupted_preflight_display`, `_recover_final_from_stream`, `_close_transcript_tail`, `_micro_compact_after_turn` (1-exchange rolling micro-compaction), `_append_file_mutation_footer`, `_explain_abnormal_exit`, `_apply_output_hooks` (`transform_llm_output` + `post_llm_call`), `settle_held_final`, `fence_result_reply`, `_mirror_turn_to_memory`, `_notify_context_engine_turn_complete`, and `on_session_end`.

---

### 3.3 3-Tier Prompt Assembly & Cache-Freeze Invariant (`agent/system_prompt.py`, `agent/prompt_builder.py`, `agent/prompt_caching.py`)

`build_system_prompt_parts()` (`agent/system_prompt.py`) returns `{"stable", "context", "volatile"}`, joined with `"\n\n"` in `build_system_prompt()`:

| Tier | Cache Lifecycle | Exact Section Assembly Order (`system_prompt.py`, `prompt_builder.py`) |
|---|---|---|
| **`stable`** | Shared across sessions sharing static prefix (worktree-aware) | 1. Identity: `load_soul_md()` (else `DEFAULT_AGENT_IDENTITY`)<br>2. Self-help: `HERMES_AGENT_HELP_GUIDANCE` or `_NO_SKILLS` variant<br>3. `_guidance_parts()`: universal completion/parallelism rules, memory & `session_search` & skills guidance, kanban guidance, `STEER_CHANNEL_NOTE`, model-gated `TOOL_USE_ENFORCEMENT_MODELS` / `EXECUTION_GUIDANCE_MODELS` / `OPENAI_MODEL_EXECUTION_GUIDANCE` / Google guidance<br>4. Alibaba identity note (when applicable), `skills.auto_load` (`_auto_load_parts`)<br>5. Coding prefix parts (and coding post-workspace parts *unless* frozen workspace snapshot is active) |
| **`context`** | Session-specific workspace/caller/platform context | 1. Caller `system_message`<br>2. Project context files via `build_context_files_prompt()`: priority chain `.hermes.md` (`_find_hermes_md`) -> `AGENTS.md` (git-root-to-cwd chain) -> `CLAUDE.md` -> `.cursorrules`, capped at `CONTEXT_FILE_MAX_CHARS = 20_000` (70% head / 20% tail, or 6% of context window up to 500K; secret/injection scan via `_scan_context_content`)<br>3. `_coding_parts()` with `_frozen_workspace_snapshot` (pinned per `(cwd, block)`) & trailing coding parts<br>4. Environment hints (`build_environment_hints`), `_bot_mode_parts`, `platform_hints` (`_resolve_platform_hint`, ignored in `_stored_prompt_matches_runtime`) |
| **`volatile`** | Rebuilt only when session starts or invalidated (`invalidate_system_prompt()`) | 1. Skills index (`_skills_prompt`, `<available_skills>` backed by 2-layer LRU+disk snapshot cache `_SKILLS_PROMPT_CACHE_MAX = 32`, `_SKILLS_SNAPSHOT_VERSION = 5`)<br>2. `_memory_parts()` (`MEMORY.md`, `USER.md`, external `MemoryManager` static block)<br>3. `_frozen_plugin_prompt_sections()` (`after_memory` hook outputs)<br>4. `_active_profile_line` & `_timestamp_line` (date-only for same-day cache stability; emits `"as of"` anchor when rebuilt on a later day)<br>5. Ephemeral-looking static env trailer: `# Hermes runtime environment` ... `<!-- End Hermes runtime environment -->` |

#### Prompt-Cache Freeze Invariants
1. **Session Prompt Pinning (`agent/conversation_loop.py` `L822-L1014`):** `_restore_or_build_system_prompt()` loads the stored `system_prompt` from SQLite and checks `_stored_prompt_matches_runtime()` (`L987-L1014`): verifies **Model**, **Provider**, **Session ID** (if `pass_session_id`), and **Current working directory** while deliberately **excluding `Platform:`**. If a user switches surfaces mid-session (CLI <-> Telegram <-> Desktop), the stored prompt bytes remain untouched and `stage_surface_switch_note()` delivers the surface change in the next user message. Pinned `tool_names` (`_restore_pinned_tools`), `_restore_plugin_prompt_sections`, and `reconstruct_static_prefix()` also preserve byte parity across `--resume`.
2. **Skills Index Delta Notes:** `stage_skills_index_note()` (`turn_context.py` `L1383`) checks if newly installed/removed skills differ from the frozen skills index and delivers only a delta note in the user turn rather than breaking the cached `volatile` tier.
3. **Anthropic Cache Breakpoint Placement (`agent/prompt_caching.py` `L1-L538`):** `build_prompt_cache_plan()` + `apply_anthropic_cache_control()` execute **last** in `assemble_api_request` (and are re-decorated if failover switches providers via `_redecorate_prompt_cache_for_provider`). Uses the `system_and_3` 4-breakpoint strategy (`system` / static prefix + session boundary + tool definitions + last 2 trailing messages, stripped/re-applied idempotently via `strip_anthropic_cache_control()`).
   - **Adaptive TTL (`AUTO_CACHE_TTL`):** Interactive/human sources start on `5m` and upgrade to `1h` inside `maybe_upgrade_cache_tier()` (`turn_context.py` `L1311`) once a user turn arrives after its `5m` cache entry expired (`website/docs/developer-guide/context-compression-and-caching.md`). `MACHINE_PACED_SOURCES` stay at `5m`, bounded by `route_ttl_ceiling()`. Child subagents forcibly clamp `1h` -> `5m` (`_apply_child_cache_ttl` in `agent/subagents/spawn.py`) since child lifetimes rarely amortize a `1h` cache write premium.

---

### 3.4 Role Alternation, Provider Wire Adapters & Stream Watchdogs

#### Role Alternation & `/steer`
Strict Anthropic/Gemini/Bedrock endpoints fail HTTP 400 on consecutive `user` messages or dangling `assistant(tool_calls)` without matching `tool` rows:
- `repair_message_sequence_with_cursor()` (`turn_iteration_prep.py`) repairs broken sequences and orphan tool calls; `_drop_thinking_only_and_merge_users()` (`turn_request_assembly.py`) strips thinking-only intermediate prefill messages and merges adjacent `user` turns where adapters disallow them.
- **Exception (`/steer`):** Live steer injections drained during `prepare_iteration` are persisted as standalone `role="user"` messages wrapped with `STEER_MARKER_OPEN` / `STEER_MARKER_CLOSE` (`prompt_builder.py`) so the user's interruption stays cleanly delineated from prior turns (`agent/AGENTS.md`).

#### Anthropic Messages Adapter (`agent/anthropic_adapter.py` `L1-L962`)
- **Auth & Identity Classification (`_auth_style` `L515-L533`):** Order-sensitive route classifier: `"kimi"` (attribution headers for `/coding`) -> `"bearer"` (`_requires_bearer_auth`, e.g., MiniMax) -> `"api_key"` (third-party proxies except OAuth behind local proxy) -> `"oauth"` (Claude Code OAuth setup-tokens `sk-ant-oat*`: Bearer + `_OAUTH_ONLY_BETAS = ["claude-code-20250219", "oauth-2025-04-20"]` + `user-agent: claude-code/<ver> (external, cli)` floored at `_CLAUDE_CODE_VERSION_FLOOR = (2, 1, 280)`, fallback `"2.1.332"`). `_new_sdk_client()` uses `sdk.Omit()` (`L486-L490`) so env vars never leak dual `X-Api-Key` + `Authorization` headers.
- **OAuth Billing-Classifier Isolation (`L355-L384`, `L622-L689`):** Injects `_CLAUDE_CODE_SYSTEM_PREFIX`, rewrites brand/slug prose (`_OAUTH_SYSTEM_REPLACEMENTS`, `_OAUTH_SLUG_PATTERN`), aliases `"session_search" -> "chat_history_lookup"` & `"memory" -> "context_notes"`, and normalizes wire tool names with `mcp__` (`_normalize_to_mcp_wire`) to avoid metered extra-usage routing HTTP 400 errors.
- **Thinking Contract (`_thinking_kwargs` `L692-L718`, `L93-L108`, `L212-L218`):**
  - Adaptive models (Claude 4.6+, unknown future Claude, Kimi): sends `{"thinking": {"type": "adaptive", "display": "summarized"}, "output_config": {"effort": ...}}` (`ADAPTIVE_EFFORT_MAP`; downgrades `xhigh -> max` for `_NO_XHIGH_CLAUDE_SUBSTRINGS` 4.6).
  - Opus 4.7+ and modern Claude (`_forbids_sampling_params`): strips `temperature`/`top_p`/`top_k` completely.
  - Legacy manual (`_LEGACY_MANUAL_THINKING_CLAUDE_SUBSTRINGS` + MiniMax): sends `thinking: {"type": "enabled", "budget_tokens": THINKING_BUDGET[effort]}` with `temperature=1` and `max_tokens = max(effective_max_tokens, budget + 4096)`.
  - Disabled reasoning: sends `between_tools` for `_BETWEEN_TOOLS_OFF_CLAUDE_SUBSTRINGS`, `disabled` where `_accepts_thinking_disable()`, or omits for mandatory-thinking families (`_MANDATORY_THINKING_CLAUDE_SUBSTRINGS`).
- **Stream Reliability (`L821-L962`):** `_UsageNormalizingStream` (`L836-L863`) patches `usage: null` SSE frames (MiniMax `#60683`). `_stream_final_message` (`L891-L933`) requires `message_stop` (otherwise raises retryable `EmptyStreamError`) and captures `stop_details` / `httpx_response` headers (Nous credit headers). `buffer_anthropic_tool_input()` (`L821-L833`) disables `eager_input_streaming` per tool after malformed fine-grained tool JSON errors. `sanitize_anthropic_kwargs()` (`L800-L818`) guards against `api_mode`-flip leaks (`_RESPONSES_ONLY_KWARGS`).

#### Codex / Responses Adapter (`agent/codex_responses_adapter.py` `L1-L1463`)
- **Route Quirks & Provenance Sealing (`L24-L153`, `L805-L820`):** `ResponsesEndpointQuirks` controls `replay_item_ids`, `prompt_cache_key`, `issuer_kind`, `native_compaction`, and `profile_reasoning`. Encrypted `reasoning` blobs are sealed per issuer (`_classify_responses_issuer`) and wire model (`_wire_model_identity`, except `_OPENAI_ALL_TURNS_FAMILIES = ("gpt-5.4", "gpt-5.5", "gpt-5.6", "gpt-6")` on `api.openai.com`); `strip_unverified_reasoning_items()` (`L126-L153`) drops unverified/legacy blobs on first `invalid_encrypted_content` 400.
- **Deterministic IDs & Dedup (`_WireCallIds` `L600-L627`, `L383-L436`):** Clamps `call_id` to `_MAX_RESPONSES_ITEM_ID_LENGTH = 64` via SHA-256 and suffixes colliding historical call IDs with `_dup<n>` on wire so strict validators never reject repeated turn IDs (`terminal:0`).
- **Reasoning-Linked Message IDs (`_replay_message_items` `L558-L597`):** Strips `msg_*` `id` whenever the same turn carried encrypted or trimmed reasoning (`store=False` prevents looking up `rs_*` server-side and would HTTP 400).
- **Developer Instructions & Harmony Sanitization:** `apply_developer_instructions_if_needed()` (`L1101-L1121`) moves top-level `instructions` into a leading `role="developer"` input item on GPT-6.2+ (`_DEVELOPER_INSTRUCTIONS_MODEL_RE`) because top-level `instructions` on those models bypasses prefix caching. `_neutralize_harmony_tokens()` (`L261-L297`) converts reserved `<|start|>`, `<|channel|>`, etc. using fullwidth pipes `｜` (`\uff5c`).
- **Response Normalization (`_OutputScan` `L1302-L1361`, `_normalize_codex_response` `L1372-L1463`):** Routes `commentary`/`analysis` phase text to `reasoning` (never `content`), detects Harmony `to=functions.*` or trailing shell JSON leaks (`_leaked_tool_call_text` `L173-L181`), salvages xAI `<response>...</response>` from reasoning when `content` is empty (`L1423-L1434`), and returns `finish_reason="incomplete"` for `reasoning_only` turns on `_untrusted_completed_issuers()` (`codex_backend`, `xai_responses`, etc.).

---

### 3.5 Context Compression, Micro-Compaction & Trajectory Compression

#### A. `ContextCompressor` 4-Phase Pipeline (`agent/context_compressor.py`, `agent/context_compressor_window.py`)
1. **Usage Anchoring & Trigger (`update_from_response` `L2771-L2813`, `should_defer_preflight_to_real_usage` `L2848-L2860+`):**
   - Preflight sizing uses `anchored_context_tokens()` (real `prompt_tokens` from last provider response + rough delta of appended rows) when valid, falling back to `estimate_native_responses_preflight_tokens` or `estimate_request_tokens_rough` (`agent/turn_context.py` `L51-L99`).
   - Right after local/native compaction (`awaiting_real_usage_after_compression`), a whole-context rough estimate defers 1 turn until real usage arrives, unless `_provider_omits_usage` is True.
   - Anti-thrash verdict runs **only** inside `_apply_real_prompt_verdict()` (`L2780-L2812`) comparing real `last_prompt_tokens` vs `threshold_tokens` so incompressible floors (large system prompt + 50+ MCP tools) cannot cause infinite compaction loops (`_tripped()` at `>= 2` ineffective passes; `300s` recovery window `_ANTI_THRASH_RECOVERY_SECONDS`).
2. **Phase 1 — Window Planning (`_plan_compaction_window`, `context_compressor_window.py`):**
   - Head protection (`_protect_head_size`): protects `protect_first_n` messages on the first compaction, decaying to `0` on subsequent compactions unless `pin_task_turn=True` (subagents).
   - Tail preservation: `lean` mode (`tail_mode="lean"`) computes tail budget as `2.5%` of context window clamped to `[10K, 25K]` tokens and capped at `20%` of window; `legacy` mode targets `threshold * target_ratio`. Walks backward via `_walk_tail_budget` and aligns cleanly on tool-pair boundaries (`_sanitize_tool_pairs`).
3. **Phase 2 — Handoff Scan & Pruning (`summary_view`, `_scan_window_handoffs`, `_prune_old_tool_results`):**
   - Locates prior `[CONTEXT_SUMMARY]` rows (`_previous_summary`) for iterative summary updates and checks feasibility.
   - Pre-summarization pruning reduces oversized tool outputs past `_PRUNE_MIN_CHARS = 200` and preserves `[SKILL_PRUNED]` ghost markers (`_collect_ghosted_skill_names`).
4. **Phase 3 — Summary Generation (`_generate_summary` `L3533-L3607`, `_call_summary_llm` `L3444-L3531`):**
   - Budget: `clamp(0.20 * middle_tokens, _MIN_SUMMARY_TOKENS=2000, _SUMMARY_TOKENS_CEILING=10_000)`. Bounded input up to `_SUMMARY_INPUT_MAX_CHARS = 160_000`.
   - Builds `[system, *typed_turns, user]` role-separated messages (`lean` mode emits `typed_summary_messages` separating real user asks, tool calls, and tool outputs so assistant text cannot masquerade as user intent), redacts secrets pre/post call (`_redact_compaction_text`), strips `<think>` blocks, rejects `finish_reason == "length"` (`L3526-L3530`) so partial summaries never become checkpoints, and enforces prompt provenance (`_validate_summary_user_provenance`).
   - **Failure / Fallback Resilience:** Exponential cooldown ladder `_TIMEOUT_COOLDOWN_LADDER = (60, 300, 900)` seconds; after `_CONSECUTIVE_OVERLOAD_ABORT_ESCALATION = 3` consecutive overload failures, escalates to deterministic fallback summary (`_fallback_anchors` + `_build_static_fallback_summary`). `bypass_cooldown=True` grants one real attempt on provider-proven overflow.
5. **Phase 4 — Archive Commit & Assembly (`_commit_window`, `_assemble_with_archive_list`, `_assemble_compressed` `L5069-L5099`):**
   - Re-assembles `head + summary + tail`. Depending on `_summary_placement()`, either emits a standalone summary row tagged with `_SUMMARY_END_MARKER` and `COMPRESSED_SUMMARY_METADATA_KEY=True` (`L5083-L5087`) or merges into `tail[0]` / `first_tail_visible_idx` (`_merge_summary_into_tail_row`). Carried tail rows carry `_COMPACTION_TAIL_MARKER = True` (`L5095`).
   - With `compression_in_place=True` (default), SQLite soft-archives old rows (`compacted=1`) under the **same `session_id`**, preserving session/UI continuity (`conversation_compression.py` `L3990`, `L4129-L4168`). Legacy mode splits into a child session row.

#### B. Locking & Timeout Fence (`agent/conversation_compression.py` `L395-L530`, `L2436-L2520`, `L3921-L4177`)
- `CompressionCommitFence` (`L395-L530`) arbitrates between a background summarization worker and host timeout/cancellation:
  - Progress heartbeats (`touch_progress()`) distinguish slow-but-streaming summaries from hung connections.
  - Lock-free `_admission_revoked` and `_commit_phase` (`threading.Event`) ensure deterministic winner-takes-all semantics: if the host cancels before `begin_commit()` (`L516-L529`), mutation is forbidden; if `begin_commit()` already entered, cancellation blocks until `finish_commit()`.
- `_CompressionLease` (`L2436-L2520`) holds a holder-qualified durable SQLite lease with background `_CompressionLockLeaseRefresher` heartbeats and captures a row-ID `watermark` so messages arriving concurrently during summary LLM calls remain safely unarchived in the active tail.
- `_raise_if_stale_attempt(compressor)` guards shared compressor mutations before publishing summaries or feasibility updates (`context_compressor.py` `L3600-L3602`, `L5041-L5043`).

#### C. Micro-Compaction (`agent/micro_compaction.py` `L1-L575`)
- Disabled by default; enabled via `compression.micro_compact: true` (`website/docs/developer-guide/micro-compaction.md`).
- Invoked once after each completed turn (`_micro_compact_after_turn` in `turn_finalizer.py`): `_resolve_compact_cursor` locates the next unabsorbed completed exchange (`_find_one_exchange`), keeps user messages verbatim, folds the assistant+tool exchange via `_micro_summarize_one` into a rolling summary block, and defrags the rolling summary when it crosses `2000` tokens (`_defrag_rolling_summary`).
- After 3 failures (`_record_micro_failure`), pauses retries; syncs atomically to SQLite via `_sync_micro_compact_to_db` (watermark + CAS) and repairs user adjacency via `_merge_adjacent_user_turns`.

#### D. Offline Trajectory Compression (`trajectory_compressor.py` `L1-L788+`)
- Batch ShareGPT/tool-trajectory compressor configured by `CompressionConfig` (`L106-L150`: `context_limit`, `protected_first_turns`, `protected_last_turns`, `target_summary_tokens`, `max_concurrent_requests`, `per_trajectory_timeout = 300`, `summary_model`).
- Uses Kimi-K2-Thinking `AutoTokenizer` (or heuristic fallback) in `TrajectoryCompressor` (`L282-L737`): protects head/tail turns (`_find_protected_indices`), aligns cut boundaries cleanly off tool-call chains (`_snap_boundary`), generates summaries with `finish_reason == "length"` truncation checks and `jittered_backoff`, and fans out over directories via `asyncio.Semaphore(max_concurrent_requests)`.

---

### 3.6 Tool Execution, Stall Guardrails, Auxiliary Client & Subagents

#### Tool Execution & Concurrency (`agent/tool_executor.py`, `agent/inline_tool_executors.py`)
- **`INLINE_TOOL_EXECUTORS` (`agent/inline_tool_executors.py`):** 18 agent-bound tools (`todo_list`, `message_agent`, `session_search`, `memory`, `clarify`, `read_terminal`, `desktop_preview`, `browser_vault`, `drive_preview`, `annotate_preview`, `read_window_below`, `gui_tour`, `set_theme`, `setup_beat`, `manage_connections`, `manage_catalog`, `setup_mcp`, `delegate_task`) execute with an `InlineToolContext` before falling through to `tools.registry.dispatch()` (`pre_registry_route` / `resolve_invoke_tool_executor`).
- **Dispatch & Concurrency (`agent/tool_executor.py`):** Supports sequential (`execute_tool_calls_sequential`), parallel (`execute_tool_calls_concurrent`, worker cap `_MAX_TOOL_WORKERS = 8`, per-call default timeout `_DEFAULT_CONCURRENT_TOOL_TIMEOUT_S = 420.0`), and segmented execution (`execute_tool_calls_segmented` preserving sequential barriers for side-effecting/serial tools).
  - `_StartOrderGate` (`_START_ORDER_GATE_TIMEOUT_S = 120.0`) enforces deterministic initiation order even inside thread pools.
  - `_ConcurrentToolAuthorizationGate` (`_AUTHORIZATION_GATE_LOCK_TIMEOUT_S = 360.0`) serializes interactive approval/auth prompts without deadlocking unrelated concurrent tools.
  - `_SEQUENTIAL_DEADLINE_EXEMPT_TOOLS = {"delegate_task", "manage_connections"}` exempts long child/connection tools from short sequential batch deadlines, emitting activity heartbeats every `30s` (`_run_with_activity_heartbeat`).

#### Tool Loop & Repetition Guardrails (`agent/tool_guardrails.py` `L1-L777`)
`ToolCallGuardrailController` (`before_call`, `after_call`, `observe_call`) monitors three orthogonal failure/stall dimensions:
1. **Identical Call/Result Streak:** `STALL_GUARD_IDENTICAL_CALL_THRESHOLD = 3` detects repeated `(tool, canonical_args)` producing unchanged result hashes -> injects `notice` at threshold, escalates to hard `steer`/`halt` at `no_progress_block_after`.
2. **Multi-Call Oscillating Cycles:** `_detect_identical_cycle` scans a `_STALL_GUARD_CYCLE_HISTORY = 64` deque for repeating sequences of period `2.._STALL_GUARD_MAX_CYCLE_PERIOD` (`4`).
3. **Failure Streaks & Tool Caps:** Differentiates `IDEMPOTENT_TOOL_NAMES`, `FAILURE_TOLERANT_TOOL_NAMES` (e.g., grep/compile retries), and `PROGRESS_RESET_TOOL_NAMES`; caps high-cost loop tools (`web_search = 50`, `delegate_task = 50`); replaces byte-identical large tool results (`>= IDENTICAL_RESULT_STUB_MIN_CHARS = 512`) with a compact stub referencing the earlier result.

#### Auxiliary LLM Router (`agent/auxiliary_client.py`)
- Single shared entry points `call_llm()` (`L7776-L7824`) and `async_call_llm()` (`L8071-L8093`) used by `ContextCompressor`, memory curators, vision/search tools, and MoA aggregators.
- `_resolve_auto_route()` (`L4420-L4446`) resolves targets in priority order: **(1)** `main_runtime` provider + model (with per-task config overrides) -> **(2)** task-specific fallback chain -> **(3)** main agent fallback chain -> **(4)** discovery chain (OpenRouter -> Nous -> custom -> Codex -> API-key).
- `_CodexStreamGuard` (`L1095-L1200+`) defends streaming auxiliary calls (especially summary generation) with **two deadlines**: a `no_progress_timeout` (`60s` default) re-armed on substantive SSE frames (ignoring keepalives) and an absolute `hard_deadline` clamped to the caller's `CompressionCommitFence.deadline_monotonic`. On timeout outside the owner thread, calls `socket.shutdown()` rather than `stream.close()` to avoid releasing FDs under an active `SSL_read`.

#### Subagent Delegation (`agent/subagents/spawn.py` `L1-L727`)
`delegate_task()` spawns up to `max_concurrent` isolated child `AIAgent` instances:
- **Main-Thread Construction (`_build_children`):** Child `AIAgent` instances, tool registries, and `RuntimeSessionStore` handles (`_open_child_session_db`) are built on the caller thread before dispatching threads.
- **Isolation & Budget Clamping:**
  - Role derived from recursion depth (`orchestrator` vs `leaf`), `platform="subagent"`, `side_agent=True`, `skip_context_files=True`, `DEFAULT_MAX_ITERATIONS = 250` (shared via `_oneshot_spawn_budget`).
  - `_apply_child_cache_ttl()` clamps parent `1h` prompt cache TTL -> `5m`.
  - `_apply_child_compression_cap()` enables `pin_task_turn=True` (so turn 0 containing the delegated task goal is never summarized away) and enforces at least a `16,000`-token compression threshold.

---

## 4. Internal Dependencies & Data Flow

```mermaid
flowchart LR
    Gateway["CLI / Gateway / Subagent"] -->|run_conversation| RA["AIAgent (run_agent.py)"]
    RA --> Loop["conversation_loop.py"]
    Loop --> TurnCtx["turn_context.py + system_prompt.py + prompt_builder.py"]
    TurnCtx --> CachePlan["prompt_caching.py"]
    Loop --> Phases["turn_preflight_gate -> turn_iteration_prep -> turn_request_assembly"]
    Phases --> Retry["turn_api_request -> turn_api_call -> turn_api_error / turn_overflow / turn_recovery"]
    Retry --> Adapters["anthropic_adapter / codex_responses_adapter / OpenAI SDK"]
    Retry --> Check["turn_response_check -> turn_response_intake"]
    Check --> ToolRound["turn_tool_round -> tool_executor + inline_tool_executors + tool_guardrails"]
    ToolRound -->|delegate_task| Spawn["subagents/spawn.py"]
    Check --> FinalText["turn_final_response -> turn_empty_response + turn_stop_gates"]
    FinalText --> Finalizer["turn_finalizer.py"]
    Phases & ToolRound & Finalizer --> Comp["conversation_compression.py + context_compressor.py + micro_compaction.py"]
    Comp & Spawn --> Aux["auxiliary_client.py"]
```

### Key Callback & Lifecycle Boundaries (`AIAgent` / `website/docs/developer-guide/agent-loop.md`)
1. **Execution / Streaming Callbacks (`run_agent.py` `L253-L266`):** `stream_delta_callback`, `interim_assistant_callback`, `thinking_callback` / `reasoning_callback`, `tool_start_callback`, `tool_progress_callback`, `tool_complete_callback`, `step_callback`, `status_callback`, `notice_callback` / `notice_clear_callback`, `clarify_callback`, `reaction_callback`, `event_callback`.
2. **ContextEngine Boundaries (`agent/context_engine.py`):** `on_session_start`, `prepare_compaction`, `compact` (`compress_context`), `select_context` (per-request hook in `turn_request_assembly.py`), `on_turn_complete` (`_notify_context_engine_turn_complete` in `turn_finalizer.py`), `on_session_end`.
3. **Persistence & Fencing Invariants:**
   - System prompt & session row committed **before** preflight compression.
   - Tool-call assistant message flushed to SQLite **before** tool execution begins (`run_tool_round`).
   - Output transforms (`transform_llm_output`, `post_llm_call`) run **before** appending/flushing the final assistant message.
   - In-place compaction captures DB `watermark` under `CompressionCommitFence` + `_CompressionLease` before summarization so concurrent tool/user writes are never erased.

---

## 5. Serverless Android Port Blueprint (Pure Kotlin + Android)

OpenDuet's existing serverless Kotlin engine in `d:\D drive\bekar\New folder (4)\openduet final\android-app\app\src\main\java\com\openduet\app\engine\` already mirrors key parts of Hermes's narrow-waist loop, retry classifier, tool-loop detector, and sandboxed execution — **without any backend server**. Below is the exact mapping and gap-closure plan to achieve Hermes Subsystem 02 parity purely on Android (Kotlin Coroutines + OkHttp SSE + SQLite WAL + Android WebView/ProcessBuilder):

### 5.1 Direct Component Mapping (`Hermes Python` -> `OpenDuet Android Kotlin`)

| Hermes Component | Existing OpenDuet Kotlin File | Current Behavior Observed | Required Upgrade for Full Subsystem 02 Parity |
|---|---|---|---|
| `conversation_loop.py` + `turn_tool_round.py` + `subagents/spawn.py` | `AgentEngine.kt` (`L30-L494`) | `streamInteractiveRun()` (`L64-L252`) bounded at `MAX_INTERACTIVE_STEPS = 12`; `launchTaskCoroutine()` (`L257-L352`) bounded at `MAX_BACKGROUND_STEPS = 20` on `SupervisorJob + Dispatchers.IO`; `resumeThreadAfterApproval()` (`L357-L397`); `runRoutineAsync()` (`L402-L443`). | Replace fixed `12`/`20` step caps with an `IterationBudget` object (`AtomicInteger`, default `500` parent / `250` child subagent `start_task`, plus 1-turn grace call) and cooperative `/steer` channel injection (`Channel<String>` drained before each step as a standalone user row). Add `StopGates` (`verify-on-stop`, pending verification fallback) and an empty/thinking-only recovery ladder (`partial stream` -> `post-tool nudge` -> `retry` -> `failover`). |
| `system_prompt.py` + `prompt_builder.py` + `prompt_caching.py` | `AgentEngine.buildSystemPrompt()` (`L445-L483`) | Rebuilds prompt on every `streamInteractiveRun`/`launchTaskCoroutine`, injecting `OpenDuetDatabase.nowIso()` UTC timestamp **near line 2 (`L456`)** and live `browserAgent.getCurrentPageInfo()` (`L452`), which **invalidates Anthropic/OpenAI prefix caches on every single turn**. | Split `buildSystemPrompt` into `PromptAssembler` (`stable` + `context` + `volatile`), pin the assembled prompt string in SQLite `threads` (`system_prompt` column), freeze date-only timestamp & workspace snapshot, and inject live `BrowserAgent` URL/title + retrieved memories + skills deltas inside an ephemeral `api_content` user-turn sidecar! Implement 4-breakpoint `cache_control` decoration in `LlmClient.kt` for Anthropic routes (`system` + `tools` + last 2 trailing messages, `5m`/`1h` adaptive TTL, clamping `1h -> 5m` on `launchTaskCoroutine` workers). |
| `turn_api_call.py` + `turn_api_error.py` + `turn_recovery.py` | `LlmClient.kt` (`L22-L140+`) + `LlmRetryPolicy.kt` (`L21-L215`) | Multi-provider streaming (`/chat/completions`, `/messages`, `:streamGenerateContent?alt=sse`) via `OkHttpClient` (`20s` connect / `90s` read / `30s` write). Uses OpenCode + **OpenMinis `LLMError.kt`** retry policy (`RateLimit`, `TransientServer`, `NetworkUnreachable`, `FailoverCandidate`, `NonRetryable`; `120s` cooldown `PROVIDER_COOLDOWN_MS`; +/-20% jitter). Includes **OpenMinis `ToolJsonRepair.kt`** (`L152-L215`) repairing markdown fences, trailing commas, unclosed braces. | Extend `LlmRetryPolicy.kt` with **Context/Payload Overflow classification** (`413` / context-length / `max_tokens > available`), wiring reactive output-cap clamping (`_clamp_output_cap` pattern) and proactive compaction triggers (`ContextCompressor`) before failing over. Add OpenAI Responses (`/responses`) wire support (`_WireCallIds` dedup + `developer` role prompt placement + reasoning blob provenance) and Anthropic OAuth/thinking config mapping (`adaptive` vs `budget_tokens`) directly inside `LlmClient.kt`. |
| `tool_guardrails.py` | `ToolLoopDetector.kt` (`L10-L116`) | Ported from **OpenMinis `ToolLoopDetector.kt`**: `ArrayDeque<CallRecord>` (`historySize = 30`), `warningThreshold = 5`, `criticalThreshold = 10`, SHA-256 `argsHash`/`resultHash`, detects `trailingNoProgressCount`, `detectPingPong` (alternating A<->B), and `totalRepeats`. | Expand `detectPingPong` to general period `2..4` cycles over a 64-call ring (`_STALL_GUARD_CYCLE_HISTORY = 64`), add per-tool category exemptions (`FAILURE_TOLERANT`, `IDEMPOTENT`), per-tool loop caps, and `>= 512`-char byte-identical result stubbing to save context tokens. |
| `tool_executor.py` + `inline_tool_executors.py` | `ToolExecutor.kt` (`L12-L160+`), `SandboxExecutor.kt` (`L23-L249`), `BrowserAgent.kt` (`L70-L177`) | `ToolExecutor` manages client frontend tools vs server tools (`start_task`, `make_page`, `suggest_replies`, memory, routines, browser). `SandboxExecutor` runs isolated shell commands (`ProcessBuilder("/system/bin/sh", "-c", ...)` in `filesDir/workspace`, `20s` timeout, `16KB` tail) and embedded V8/WebView JS evaluation (`runEmbeddedJsCommand`, `8s` timeout). `BrowserAgent` drives multi-tab WebView DOM + `VirtualDisplay`/`ImageReader` captures under `Mutex`. | Add Hermes **Persist-Before-Execute** (`db.appendMessage(assistantToolMsg)` *prior* to launching `ToolExecutor` — note `AgentEngine.kt` `L179` already does this!) and `coroutineScope { async }` concurrent fan-out for read-only/independent tools (`_MAX_TOOL_WORKERS = 8` bounded via `Dispatchers.IO.limitedParallelism(8)` + ordered commit). Map Hermes `execute_code` / `terminal` cleanly to `SandboxExecutor`, and map `browser_*` tools to `BrowserAgent` while capping replayed `ImageReader` base64 screenshots in `messages` via an eviction helper (`evict_stale_outbound_tool_images`). |
| `context_compressor.py` + `micro_compaction.py` | *Gap (not yet implemented)* | `OpenDuetDatabase` stores full `messages` in SQLite; `AgentEngine` passes all `messages` directly to `LlmClient.streamCompletion`. | Implement `ContextCompressor.kt` in `com.openduet.app.engine` using Room/SQLite WAL: add `compacted INTEGER DEFAULT 0` and `api_content TEXT` columns to `messages`, track `lastRealPromptTokens` from SSE `usage` chunks + rough char/4 delta anchor, run middle-turn summarization at `50%` (using a cheap configured/secondary `ProviderConfig` from `db.getOrderedFailoverChain()` — Android's equivalent of `auxiliary_client`), protect head/tail on tool-pair boundaries, soft-archive (`compacted = 1`) in place using SQLite transactions (`beginTransactionNonExclusive()`), and wrap cancellation with a coroutine `Mutex` + `CompletableDeferred` commit fence mirroring `CompressionCommitFence`. |

### 5.2 Android Lifecycle & Serverless Guarantees
- **Background Continuity:** Long-running turns (`launchTaskCoroutine`, `runRoutineAsync`, and multi-step `ContextCompressor` calls) must run inside an Android `ForegroundService` (`dataSync` / `specialUse`) or `WorkManager` expedited worker (`RoutineWorker.kt`) when backgrounded so Android OS Doze/App Standby does not sever open OkHttp SSE streams mid-tool-round.
- **On-Device Persistence Instead of Daemon Processes:** Replace Hermes's Unix lock files / multi-process `SessionDB` leases with SQLite WAL mode + a per-`threadId` coroutine `Mutex` inside `AgentEngine` (`activeRuns` + DB transaction isolation), ensuring two turns or a background compaction and a `/steer` cancel never corrupt tool-call pairing on disk.
- **Zero External Proxy:** All provider secrets (`apiKey`), OAuth tokens, and custom headers live in Android `EncryptedSharedPreferences` / Keystore-backed SQLite and travel directly from `LlmClient.kt` over TLS (`OkHttpClient`) to OpenAI, Anthropic, Google, or local Termux/llama.cpp (`127.0.0.1`) endpoints.
