# Subsystem 04: Tools and Toolsets (`tools/` & Runtime Dispatch)

> **Architectural Scope**: Authoritative line-by-line documentation of `NousResearch/hermes-agent` Subsystem 04 (`tools/`, root shims `toolsets.py` / `model_tools.py`, `toolset_distributions.py`, plus the execution/checkpoint/process counterparts in `agent/tool_executor.py`, `agent/tool_dispatch_helpers.py`, `agent/inline_tool_executors.py`, `agent/checkpoints/manager.py`, and `terminal_backends/process_registry*`), paired with a concrete **100% Serverless Android Kotlin Harness Port Blueprint** grounded in OpenDuet (`SandboxExecutor`, `ToolExecutor`, `BrowserAgent`, `ApprovalEngine`, `ToolLoopDetector`).

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

The `tools/` subsystem (`267` non-test Python files, `82,280` LOC, `249` classes, `2,972` top-level functions) forms the **narrow waist** between the LLM/agent loop (`agent/`) and concrete side-effecting capabilities (files, shell/sandboxes, web/browser, memory, skills, subagents, cron jobs, Python code kernels, MCP servers, and desktop/platform UI surfaces). Rather than coupling `AIAgent` directly to tool implementations, every interaction passes through a five-stage pipeline:

```mermaid
flowchart LR
    A["1. Registration<br/>tools/registry.py<br/>import-time registry.register()"] --> B["2. Toolset &amp; Schema Pipeline<br/>tools/toolsets.py + schemas.py<br/>+ schema_sanitizer.py + deferral.py"]
    B --> C["LLM Function Call"]
    C --> D["3. Batch Planner<br/>agent/tool_dispatch_helpers.py<br/>parallel vs sequential segments"]
    D --> E["4. Dispatch &amp; Middleware<br/>agent/tool_executor.py + tools/calls.py<br/>coerce -&gt; validate -&gt; guard -&gt; inline/registry"]
    E --> F["5. Commit &amp; Turn Budget<br/>tools/results.py + agent/checkpoints/<br/>spillover, untrusted wrap, checkpoint"]
```

### Core Architectural Invariants (`tools/AGENTS.md` L1–L217)
1. **Import-Time Self-Registration + Lazy Discovery**: Every built-in tool module registers itself via `registry.register(...)` at module import time. `tools/registry.py::discover_builtin_tools()` (`L129-L148`) imports the `_TOOL_MODULES` tuple (`L87-L126`, 38 built-in tool modules) once under lock; in `safe_worker_enabled()` mode, discovery shrinks exclusively to `tools.file_tools`, `tools.terminal_tool`, and `tools.process_manage_tool`.
2. **Three-Edit Rule for Core Tools (`tools/AGENTS.md`)**: Adding a universal built-in tool requires updating:
   - `_HERMES_CORE_TOOLS` in `tools/toolsets.py` (`L32-L57`)
   - `TOOLSETS` entries in `tools/toolsets.py` (`L90-L244`)
   - `_TOOL_MODULES` in `tools/registry.py` (`L87-L126`)
3. **Inline vs Registry Split (`INLINE_TOOL_EXECUTORS`)**: Certain tools (`todo_list`, `memory`, `session_search`, `delegate_task`, `clarify`, `message_agent`, GUI/onboarding helpers) still register schemas in `tools/registry.py`, but runtime execution is intercepted by `agent/inline_tool_executors.py::INLINE_TOOL_EXECUTORS` (`L368-L370`) because they mutate live `AIAgent` state, emit UI prompts, or bridge synchronous/async session handles. Calling `registry.dispatch()` directly for `_AGENT_LOOP_TOOLS` (`tools/calls.py` `L43`) returns an instructive loop-requirement error unless mediated by `agent/tool_executor.py`.
4. **Fail-Closed Validation & Credential Isolation**:
   - `check_fn` predicates read secrets exclusively through `agent.secret_scope.get_secret(...)` rather than bare `os.environ` lookups when tenant/hosted isolation matters.
   - `tools/context.py::HOSTED_TOOL_ALLOWLIST` (`L196-L198`) restricts hosted container scopes to `{"terminal", "process_manage", "execute_code", "read_file", "write_file", "patch", "search_files"}`.
   - Any external or web-originating tool output >= 32 chars is wrapped by `agent/tool_dispatch_helpers.py::_maybe_wrap_untrusted` (`L561-L587`) before re-entering the prompt context.
5. **Compatibility Shims (Migrated Surfaces)**:
   - Root `toolsets.py` (`L1-L34`) -> generated forwarding shim to `tools.toolsets`.
   - Root `model_tools.py` (`L1-L20`) -> deprecation shim re-exporting symbols from `tools.arg_coercion`, `tools.calls`, `tools.context`, `tools.results`, `tools.schemas`, and `tools.toolsets` (maintained until `v0.27.0`).
   - `tools/checkpoint_manager.py` (`L1-L34`) -> forwarding shim to `agent/checkpoints/manager.py`.
   - `tools/process_registry.py` (`L1-L34`) -> forwarding shim to `terminal_backends/process_registry.py`.

---

## 2. Complete Module Coverage Table

| Module Path | Role & Responsibility | Key Classes / Functions / Constants (Verified Line Ranges) |
| :--- | :--- | :--- |
| `toolsets.py` | Root compatibility forwarding shim to `tools.toolsets` | Generated `__getattr__` / wildcard forwarder (`L1-L34`) |
| `model_tools.py` | Root compatibility shim (until `v0.27.0`) | Re-exports from `tools.arg_coercion`, `tools.calls`, `tools.context`, `tools.results`, `tools.schemas`, `tools.toolsets` (`L1-L20`) |
| `toolset_distributions.py` | Benchmark & RL training distribution profiles over toolsets | `DISTRIBUTIONS`, `get_distribution` (`L49`), `list_distributions` (`L54`), `validate_distribution` (`L58`), `_entry_members` (`L62`), `sample_toolsets_from_distribution` (`L67`), `print_distribution_info` (`L96`) |
| `tools/registry.py` | Central singleton registry, discovery, TTL-cached `check_fn` probing, dispatch | `session_tool_scope` (`L30`), `_TOOL_MODULES` (`L87-L126`), `discover_builtin_tools` (`L129-L148`), `ToolEntry` (`L151-L182`), `_PluginOverridePolicy` (`L185-L191`), `_Probe` (`L307-L316`), `CheckFnTimeout` (`L324-L325`), `_call_check_fn` (`L328`), `_check_fn_cached` (`L420`), `ToolRegistry` (`L531-L1143`), `registry` (`L1155`), `tool_error` (`L1162`), `tool_result` (`L1168`) |
| `tools/schemas.py` | End-to-end tool definition resolution, caching, dynamic rewrites, deferral bridge | `discover_builtin_tools` call (`L31`), `discover_plugins` (`L45`), `TOOLSET_REQUIREMENTS` (`L53`), `_last_resolved_tool_names` (`L57`), `get_tool_definitions` (`L102-L145`), `_tool_defs_cache_key` (`L148-L174`), `_DYNAMIC_SCHEMA_REWRITERS` (`L312-L322`), `_apply_dynamic_schemas` (`L325`), `_compute_tool_definitions` (`L339-L382`) |
| `tools/toolsets.py` | Named tool bundles, DAG resolution, platform defaults, posture/MCP merging | `_HERMES_CORE_TOOLS` (`L32-L57`), `_HERMES_WEBHOOK_SAFE_TOOLS` (`L63`), `_CODING_TOOLS` (`L83`), `CLIENT_SURFACE_TOOLSETS` (`L87`), `TOOLSETS` (`L90-L244`), `RETIRED_CORE_BUNDLES` (`L250-L251`), `TOOLSET_SESSION_PLATFORMS` (`L254`), `get_toolset` (`L296`), `resolve_toolset` (`L389-L433`), `agent_tool_surface` (`L508`), `_select_tool_names` (`L614-L635`), `CONFIGURABLE_TOOLSETS` (`L650-L676`), `_DEFAULT_OFF_TOOLSETS` (`L682`), `_get_platform_tools` (`L928-L1006`), `_recover_platform_native_toolsets` (`L1026`), `_merge_mcp_servers` (`L1049`) |
| `tools/arg_coercion.py` | Schema-guided coercion of LLM stringified JSON, booleans, numbers, nulls | `coerce_tool_args` (`L21-L87`), `_schema_accepts_kind` (`L90`), `_normalize_json_strings_for_schema` (`L113-L170`), `_coerce_value` (`L173`), `_schema_allows_null` (`L187`), `_coerce_json` (`L201`), `_coerce_number` (`L217`), `_coerce_boolean` (`L228`), `_SCALAR_COERCERS` (`L234-L240`) |
| `tools/arg_validation.py` | Strict JSON Schema validation (`required` & unknown key checks on closed schemas) | `_OPEN_ROOT_KEYWORDS` (`L23`), `_closed_parameters` (`L26`), `_served_parameters` (`L38`), `_missing_and_unknown` (`L51`), `_closed_schema_refusal` (`L67-L97`), `check_tool_args` (`L100-L122`), `flag_unknown_args` (`L125-L144`), `call_with_arg_checks` (`L147-L153`) |
| `tools/schema_sanitizer.py` | Provider-compatible JSON Schema scrubbing + reactive retry stripping | `_PROP_KEY_RE` (`L20`), `sanitize_property_key` (`L39`), `resolve_local_schema_ref` (`L67-L107`), `unrename_tool_args` (`L110-L130`), `sanitize_tool_schemas` (`L133`), `strip_nullable_unions` (`L205`), `collapse_const_unions` (`L241`), `_normalize_type_array` (`L280`), `_sanitize_node` (`L300`), `strip_pattern_and_format` (`L414`), `strip_slash_enum` (`L430`) |
| `tools/context.py` | Thread-local interrupt/yield, hosted scope, worker async/callback propagation, progress | `acting_for_tid` (`L93`), `set_interrupt` (`L98`), `is_interrupted` (`L118`), `request_yield` (`L135`), `consume_yield` (`L144`), `HOSTED_TOOL_ALLOWLIST` (`L196-L198`), `HOST_FEATURES` (`L201-L224`), `hosted_tool_refusal` (`L246`), `host_feature_enabled` (`L262`), `prompt_callback_accessors` (`L292`), `propagate_context_to_thread` (`L344-L382`), `run_async` (`L411-L461`), `bound_tool_progress` (`L494`), `CallIds` (`L519-L530`) |
| `tools/calls.py` | Single-call execution router (`handle_function_call`), bridge unwrapping, hooks | `suppress_post_tool_call_hook` (`L32`), `_AGENT_LOOP_TOOLS` (`L43`), `_LEGACY_TOOL_ALIASES` (`L48-L51`), `_READ_SEARCH_TOOLS` (`L54`), `_dispatch_bridge_tool` (`L116-L165`), `_apply_request_middleware` (`L168`), `_pre_dispatch_guards` (`L181-L216`), `_approval_observability` (`L220`), `_execute_tool` (`L238-L268`), `_apply_transform_tool_result_hook` (`L271`), `handle_function_call` (`L295-L400`) |
| `tools/deferral.py` | Dynamic tool deferral (`tool_search` / `tool_describe` / `tool_call` bridge) | `validate_deferred_call_args` (`L136-L206`), `normalize_tool_call_entries` (`L209`), `local_batch_error` (`L266`), `ToolSearchConfig` (`L347-L389`), `_DEFAULT_DEFERRED_TOOLS` (`L450`), `classify_tools` (`L480`), `should_activate` (`L507`), `bridge_tool_schemas` (`L574-L631`), `AssemblyResult` (`L635-L644`), `assemble_tool_defs` (`L647-L682`), `dispatch_tool_search` (`L740-L783`), `dispatch_tool_describe` (`L797-L843`), `resolve_underlying_call` (`L880-L917`) |
| `tools/tool_search_catalog.py` | On-the-fly Snowball-stemmed BM25 search catalog for deferred tools | `CatalogEntry` (`L27-L35`), `_stem` (`L43`), `build_catalog` (`L101`), `_bm25_score` (`L118`), `_gate_token` (`L145`), `search_catalog` (`L176-L208`), `CATALOG_SUMMARY_MAX_CHARS` (`L217`) |
| `tools/results.py` | Result sizing, head+tail truncation, disk spillover, turn budgeting, failure classification | `BudgetConfig` (`L91-L119`), `budget_for_context_window` (`L136-L158`), `get_tool_output_limits` (`L184`), `truncate_head_tail` (`L232`), `get_spillover_dir` (`L270`), `cleanup_spillover_cache` (`L344`), `write_pruned_original` (`L551`), `archive_pruned_originals` (`L657`), `_Pageable` (`L759-L769`), `maybe_persist_tool_result` (`L982-L1024`), `enforce_turn_budget` (`L1083-L1115`) |
| `agent/tool_dispatch_helpers.py` | Segment planner (parallel vs sequential, path locks), result wrapping | `_NEVER_PARALLEL_TOOLS` (`L33`), `_PARALLEL_SAFE_TOOLS` (`L36-L47`), `_PATH_SCOPED_READERS`/`_WRITERS` (`L51-L53`), `_DESTRUCTIVE_PATTERNS` (`L56-L68`), `_batch_admission` (`L185-L212`), `_plan_tool_batch_segments` (`L215-L261`), `_should_parallelize_tool_batch` (`L264`), `_extract_parallel_scope_paths` (`L281`), `_paths_overlap` (`L312`), `make_tool_result_message` (`L436-L469`), `_maybe_wrap_untrusted` (`L561-L587`) |
| `agent/tool_executor.py` | Batch runner, start-order & auth gates, middleware, checkpoint trigger, turn commit | `_ConcurrentToolAuthorizationGate` (`L489-L559`), `_dispatch_authorized_once` (`L689-L770`), `_run_agent_tool_execution_middleware` (`L773-L861`), `_run_sequential_tool_execution_middleware` (`L924-L1026`), `_begin_tool_execution` (`L1039-L1076`), `_commit_tool_result` (`L1095-L1209`), `_finalize_tool_batch` (`L1243-L1256`), `_StartOrderGate` (`L1298-L1335`), `_ConcurrentBatch` (`L1353-L1550`), `execute_tool_calls_concurrent` (`L1611-L1655`), `execute_tool_calls_sequential` (`L1899-L1908`), `execute_tool_calls_segmented` (`L1969-L1994`) |
| `agent/inline_tool_executors.py` | Pre-registry agent-loop & interactive UI tool interceptor map | `_RAW_INLINE_TOOL_EXECUTORS` (`L303-L355`, 18 entries), `INLINE_TOOL_EXECUTORS` (`L368-L370`), `resolve_invoke_tool_executor` (`L378-L393`), `pre_registry_route` (`L408-L430`) |
| `tools/checkpoint_manager.py` & `agent/checkpoints/manager.py` | Shim + shadow-git filesystem rollback & turn diffing | `DEFAULT_EXCLUDES` (`L95-L160`), `_GIT_TIMEOUT` (`L163`), `_MAX_FILES` (`L166`), `_git_env` (`L395-L433`), `_init_store` (`L580-L648`), `CheckpointManager` (`L884-L1840`), `format_checkpoint_list` (`L1842`) |
| `tools/process_registry.py` & `terminal_backends/process_registry*.py` + `tools/process_manage_tool.py` | Shim + background shell session lifecycle, PID-safe checkpoints, receipts, & `process_manage` | `ProcessSession` (`L125-L239`), `ProcessRegistry` (`L265+`), `ProcessCheckpointMixin` (`process_registry_checkpoint.py` `L15-L100+`), `save_completed_result` / `load_completed_results` (`process_registry_results.py` `L56-L100+`), `tools/process_manage_tool.py` (`L1-L118`) |
| `tools/file_tools.py`, `file_operations.py`, `file_operations_search.py` | `read_file`, `write_file`, `patch`, `search_files` over any terminal backend | `_get_max_read_chars` (`L58`), `_truncate_to_char_budget` (`L71`), `_rewrite_v4a_patch_paths_for_host` (`L143`), `FileOperations` (`L98-L135`), `_TooLarge` (`L162-L163`), `ShellFileOperations` (`L216-L1732`), `SearchMixin` (`L536-L1490`) |
| `tools/terminal_tool.py` | Shell execution across local/docker/ssh/daytona/modal/singularity + approval & env | `_SessionScope` (`L428-L466`), `_Rejected` (`L1168-L1175`), `_ApprovalVerdict` (`L1179-L1188`), `_ExecPlan` (`L1231-L1245`), `terminal_tool`, `TERMINAL_SCHEMA` (`L1-L1890`) |
| `tools/web_tools.py` | `web_search` and `web_extract` with multi-backend cascade & SSRF protection | Multi-backend `_get_backend`, `_autodetect_backend`, `_keyless_backend`, `_managed_web_search`, `_memoized_search`, `async_is_safe_url` (`L1-L577`) |
| `tools/memory_tool.py` & `memory_tool_store.py` | Persistent cross-session curated notes (`MEMORY.md` / `USER.md`) + consolidation | `MemoryStore` (`MEMORY.md` 2200 chars, `USER.md` 1375 chars), `_pin_matched_entries`, `_gate_or_stage`, `memory_tool`, `MEMORY_SCHEMA` (`L1-L479` / `L1-L200`) |
| `tools/skills_tool.py`, `skill_manager_tool.py`, `skills_guard.py` | Progressive skill reading/listing, atomic mutation with security scan rollback | `skills_list`, `skill_view` (`L1-L852`); `skill_manage` (`L1-L960`); `Finding` (`L48-L55`), `ScanResult` (`L59-L67`) in `skills_guard.py` (`L1-L1084`) |
| `tools/session_search_tool.py` | Long-term conversation recall over SQLite FTS/lineage | `_HIDDEN_SESSION_SOURCES`, `_DEMOTED_SESSION_SOURCES`, `_derived_snippet`, 5 inferred modes (`L1-L1191`) |
| `tools/todo_tool.py` | In-session task checklist store with monotonic revisions & prompt injection | `TodoStore`, `todo_list`, `is_todo_tool_call` (`L1-L348`) |
| `tools/delegate_task_tool.py` | Subagent spawning schema & dynamic concurrency/group rules | `delegate_task`, `_build_dynamic_schema_overrides`, `oneshot_delegate_function`, `session_joins_delegation` (`L1-L287`) |
| `tools/cronjob_tools.py` | Compressed `cronjob_manage` action tool + background job runner/forwarder | `cronjob_manage`, `_try_dispatch_background_run`, `_hand_off_primary_routed_run`, `_forward_relay_fronted_run`, `_run_claimed_job` (`L1-L1300`) |
| `tools/clarify_tool.py` | Bounded multiple-choice user clarification & prose redaction | `clarify`, `_normalize_questions`, `MAX_CHOICES=4`, `MAX_QUESTIONS=5` (`L1-L225`) |
| `tools/code_execution_tool.py`, `code_kernel.py` | Sandboxed programmatic Python execution + UDS/TCP tool RPC bridge + persistent kernels | `execute_code`, `SANDBOX_ALLOWED_TOOLS`, `generate_hermes_tools_module` (`L1-L953`); `CellAuthority` (`L262-L327`), `SessionKernel` (`L368-L418`), `KernelRegistry` (`L421-L445`) |
| *Extended Built-in Tools in `tools/`* (registered via `_TOOL_MODULES` or helper subpackages) | Browser (`browser_cdp_tool.py`, `browser_dialog_tool.py`, `browser_use_cli.py`, `browser_vault_tool.py` `L1-L1381`), Vision/Media (`vision_tools.py` `L1-L1205`, `image_generation_tool.py`, `video_generation_tool.py`, `tts_tool.py`), GUI/Client (`annotate_preview_tool.py`, `close_terminal_tool.py`, `computer_use_tool.py`, `drive_preview_tool.py`, `focus_pane_tool.py`, `preview_tool.py`, `read_terminal_tool.py`, `read_window_tool.py`, `set_theme_tool.py`, `setup_beat_tool.py`, `tip_tool.py`, `tour_tool.py`), Collaboration/Platforms (`connectors/tool.py`, `discord_tool.py`, `kanban_tools.py` `L1-L1339`, `project_tools.py`, `react_to_message_tool.py`), MCP (`tools/mcp/connection.py` `L1-L1525`, `transport.py` `L1-L1513`, `handlers.py` `L1-L1509`, `auth/coordinator.py` `L1-L1302`, `auth/flows.py` `L1-L1164`) | Loaded lazily via `discover_builtin_tools()` or MCP manager; constrained by `TOOLSETS` & `CLIENT_SURFACE_TOOLSETS` |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 Tool Registration (`tools/registry.py` L1–L1183)

1. **Module Discovery (`L87-L148`)**:
   - `_TOOL_MODULES` (`L87-L126`) enumerates the **38** built-in tool modules alphabetically:
     `annotate_preview_tool`, `browser_cdp_tool`, `browser_dialog_tool`, `browser_use_cli`, `browser_vault_tool`, `clarify_tool`, `close_terminal_tool`, `code_execution_tool`, `computer_use_tool`, `connectors.tool`, `cronjob_tools`, `delegate_task_tool`, `discord_tool`, `drive_preview_tool`, `file_tools`, `focus_pane_tool`, `image_generation_tool`, `kanban_tools`, `memory_tool`, `preview_tool`, `process_manage_tool`, `project_tools`, `react_to_message_tool`, `read_terminal_tool`, `read_window_tool`, `session_search_tool`, `set_theme_tool`, `setup_beat_tool`, `skill_manager_tool`, `skills_tool`, `terminal_tool`, `tip_tool`, `todo_tool`, `tour_tool`, `tts_tool`, `video_generation_tool`, `vision_tools`, `web_tools`.
   - `discover_builtin_tools()` (`L129-L148`) imports each module idempotently. When `safe_worker_enabled()` returns `True`, only `tools.file_tools`, `tools.terminal_tool`, and `tools.process_manage_tool` are imported.
2. **Thread/Session Scoping (`L30-L49`)**:
   - `session_tool_scope` (`L30`) and `current_session_tool_scope` (`L39`) isolate dynamically registered tools (for example, plugin or client-surface tools bound to a specific task/session slot via `_session_slot_key` `L43`), preventing cross-session schema leakage in multi-session gateways.
   - Error size bounds: `_MAX_TOOL_ERROR_CHARS = 2048` (`L50`) and `_MAX_LOGGED_ERROR_CHARS = 8192` (`L53`), enforced via `_bound_error_text` (`L56`) and `_bound_json_error_result` (`L66`), plus helpers `tool_error` (`L1162`) and `tool_result` (`L1168`).
3. **`ToolEntry` & Plugin Override Policy (`L151-L191`)**:
   - `ToolEntry` (`@dataclass(eq=False, slots=True)`, `L151-L182`) stores `name`, `toolset`, `schema` (OpenAI function-calling schema), `handler`, `check_fn`, `requires_env`, `is_async`, `description`, `emoji`, `max_result_size_chars`, `timeout_seconds`, and metadata flags for ownership/overrides.
   - `_PluginOverridePolicy` (`L185-L191`) protects core tools (`core_tool_names`) from silent clobbering by plugins unless explicitly allowed, while tracking original registrations so `restore_registration` (`L922`) and `deregister` (`L855-L910`) cleanly unwind scoped overrides (`move_to_scope` `L912`).
4. **`check_fn` Availability Cache & Timeout Protection (`L307-L530`)**:
   - Constants:
     - `_CHECK_FN_TTL_SECONDS = 30.0` (cache lifetime for probe results)
     - `_CHECK_FN_FAILURE_GRACE_SECONDS = 60.0` (flake grace period keeping a previously-healthy tool available briefly after a transient probe error)
     - `_CHECK_FN_GRACE_REUSE_SECONDS = 5.0`
     - `_CHECK_FN_CACHE_MAX = 512`
     - `_CHECK_FN_PROBE_TIMEOUT_SECONDS = 10.0`
   - `_Probe` (`L307-L316`) tracks probe timestamps/states; `CheckFnTimeout` (`L324-L325`) is raised if `_call_check_fn` (`L328`) exceeds the 10s probe budget (protecting schema resolution from hanging on stalled Docker/cloud/API checks).
   - `_check_fn_cached` (`L420`) evaluates predicates with TTL memoization and flake-grace fallback.
5. **`ToolRegistry` Singleton (`L531-L1155`)**:
   - `registry = ToolRegistry()` (`L1155`).
   - `register(...)` (`L778-L853`) installs a `ToolEntry` under lock, honors `_PluginOverridePolicy`, updates toolset mappings, and bumps registry generation counter (used by downstream caches in `tools/toolsets.py` & `tools/schemas.py`).
   - `get_definitions(tool_names, ...)` (`L954`) and `definition_for(name)` / `_definition(entry)` (`L971`, `L978`) check `check_fn` and build OpenAI-style `{"type": "function", "function": {...}}` dicts.
   - `dispatch(name, args, **kwargs)` (`L1014-L1048`): checks availability, inspects accepted kwargs via `_kwargs_accepted_by` (`L1173`), bridges `is_async=True` handlers onto `tools/context.py::run_async()`, normalizes return values with `_normalize_handler_result` (`L997`), and bounds uncaught exceptions with `_bound_json_error_result` (`L66`).
   - `get_deadline_floor(name, args)` (`L1060`) lets tools declare a minimum execution timeout floor (e.g., `terminal` extending beyond default batch timeouts when long commands or builds are requested).

---

### 3.2 Toolset Graph, Platforms, and Benchmark Distributions (`tools/toolsets.py` L1–L1095 & `toolset_distributions.py` L1–L106)

1. **Core & Special Lists (`tools/toolsets.py` L32–L89)**:
   - `_HERMES_CORE_TOOLS` (`L32-L57`): Always-core capabilities (terminal, file ops, web, vision, image/video gen, tts, memory, skills, session_search, todo, clarify, delegate_task, execute_code, cronjob, process_manage, etc.). Assigned to `tool_registry.core_tool_names = frozenset(_HERMES_CORE_TOOLS)` (`L60`).
   - `_HERMES_WEBHOOK_SAFE_TOOLS` (`L63`): Restricted safe subset for webhook-triggered contexts.
   - `_CODING_TOOLS` (`L83`) and `CLIENT_SURFACE_TOOLSETS` (`L87`): Client UI surface toolsets that require an active client capable of rendering panes/previews/dialogs.
   - Helper constructors `_ts` (`L66`), `_bundle` (`L71`), and `_core_without` (`L76`) compose toolsets declaratively without duplicating core lists.
2. **Toolset Graph & Platform Bundles (`L90-L259`)**:
   - `TOOLSETS` (`L90-L244`) defines both atomic capability toolsets (such as `terminal`, `file`, `web`, `browser`, `memory`, `skills`, `vision`, `code_execution`, `delegation`, `cronjob`, `kanban`, `coding` with `posture=True`, GUI/session-platform-gated `onboarding` and `catalog`) and composite platform bundles (`hermes-cli`, `hermes-acp`, `hermes-api-server`, `hermes-cron`, `hermes-telegram`, `hermes-discord`, `hermes-gateway`, etc.).
   - `RETIRED_CORE_BUNDLES` (`L250-L251`): `hermes-weixin`, `hermes-qqbot` (migrated out of core).
   - `TOOLSET_SESSION_PLATFORMS` (`L254`): restricts surface-specific toolsets (e.g., `onboarding`, `catalog`) to appropriate session platforms (`tools/AGENTS.md`).
   - `BUILTIN_TOOL_NAMES` (`L258`) and `BUILTIN_TOOLSET_NAMES` (`L259`).
3. **Graph Resolution & Caching (`L262-L635`)**:
   - `_registry()` (`L262`), `_registry_call()` (`L271`), `_registry_generation()` (`L279`).
   - `resolve_toolset(name, visited=...)` (`L389-L433`): Recursively expands `includes` across `TOOLSETS`, guarded by a cycle-detection set and backed by `_resolve_toolset_memo` capped at **256** entries and invalidated whenever `_registry_generation()` advances. `bundle_non_core_tools` (`L340`) isolates extras outside `_HERMES_CORE_TOOLS`.
   - `agent_tool_surface(...)` (`L508`): Computes effective allowed tool names for a session given requested `enabled_toolsets` / `disabled_toolsets`, platform, hosted scope, and posture (`_CODING_TOOLS` / `posture=True`).
   - `_LEGACY_TOOLSET_MAP` (`L570-L579`) maps deprecated names onto current toolsets; `_apply_toolset_selection` (`L582`) and `_select_tool_names` (`L614-L635`) resolve user/CLI/API enable & disable lists into the concrete sorted tool name set.
4. **Configuration, MCP & Recovery (`L650-L1095`)**:
   - `CONFIGURABLE_TOOLSETS` (`L650-L676`) and `_DEFAULT_OFF_TOOLSETS` (`L682`) control what UI/CLI menus expose and which toolsets stay off unless opted in.
   - `enabled_mcp_server_names` (`L757`), `_merge_mcp_servers` (`L1049`): Dynamically append enabled `mcp_<server>_*` tools onto resolved toolsets.
   - `_get_platform_tools` (`L928-L1006`), `_prune_toolsets_stripped_by_disabled` (`L1009`), and `_recover_platform_native_toolsets` (`L1026`) ensure platform-native tools (e.g., Discord/Telegram react/send) remain cleanly bound to their platform session unless explicitly disabled.
5. **RL / Eval Sampling Distributions (`toolset_distributions.py` L1–L106)**:
   - `DISTRIBUTIONS` defines weighted toolset mixtures for environment sampling: `default`, `image_gen`, `research`, `science`, `development`, `safe`, `balanced`, `minimal`, `terminal_only`, `terminal_web`, `creative`, `reasoning`, `browser_use`, `browser_only`, `browser_tasks` (assigning `"browser+search": 97`), `terminal_tasks`, and `mixed_tasks`.
   - Public helpers: `get_distribution` (`L49`), `list_distributions` (`L54`), `validate_distribution` (`L58`), `_entry_members` (`L62`), `sample_toolsets_from_distribution` (`L67`), `print_distribution_info` (`L96`).

---

### 3.3 Schema Pipeline, Sanitization, Coercion & Validation

#### A. Schema Assembly (`tools/schemas.py` L1–L405)
1. **Import-Time Bootstrapping (`L31-L57`)**:
   - Calls `discover_builtin_tools()` (`L31`) and `discover_plugins()` (`L45`) at module load.
   - Maintains `TOOLSET_REQUIREMENTS` (`L53`) and `_last_resolved_tool_names` (`L57`; diagnostic/telemetry list — must not become an authorization boundary per `tools/AGENTS.md`).
2. **LRU-8 Cache & 12-Tuple Key (`L84-L174`)**:
   - `get_tool_definitions(...)` (`L102-L145`) caches compiled tool definition lists up to `_TOOL_DEFS_CACHE_MAX = 8` (`L84`) keyed by `_tool_defs_cache_key` (`L148-L174`, a **12-tuple** capturing registry generation, enabled/disabled toolsets, platform, API provider/model, patch format posture, delegation depth, hosted scope, deferred search config, etc.).
3. **5-Stage `_compute_tool_definitions` (`L339-L382`)**:
   - Stage 1: `_select_tool_names` (`tools/toolsets.py`) selects candidate tools.
   - Stage 2: `registry.get_definitions(...)` filters by cached `check_fn` and collects schemas.
   - Stage 3: `_apply_dynamic_schemas` (`L325`) invokes `_DYNAMIC_SCHEMA_REWRITERS` (`L312-L322`, 9 tools: `execute_code`, `discord`, `discord_admin`, `browser_cdp`, `browser_exec`, `browser_vault`, `drive_preview`, `delegate_task`, `terminal`) so schemas reflect runtime model/session realities (e.g., `terminal` platform/sandbox caps, `delegate_task` `tasks.maxItems`, `memory` frozen caps, `patch` format toggle for OpenAI models).
   - Stage 4: `schema_sanitizer.sanitize_tool_schemas(...)` normalizes JSON Schema constructs for strict OpenAI/Anthropic/Gemini API compatibility.
   - Stage 5: `deferral.assemble_tool_defs(...)` splits out deferred tools behind the Tool Search bridge (`tool_search`, `tool_describe`, `tool_call`), followed by final filtering against `hosted_tool_refusal` when executing under a hosted scope.

#### B. Schema Sanitizer (`tools/schema_sanitizer.py` L1–L442)
- Property Key Sanitization (`_PROP_KEY_RE` `L20`, `sanitize_property_key` `L39`) rewrites non-conforming property names and records rename mappings so `unrename_tool_args` (`L110-L130`) restores original keys before handler dispatch.
- Local `$ref` Inlining (`resolve_local_schema_ref` `L67-L107`): Resolves RFC 6901 JSON Pointer `#/$defs/...` / `#/definitions/...` references because many provider endpoints reject `$ref`.
- Union Flattening: `strip_nullable_unions` (`L205`), `collapse_const_unions` (`L241`), `_normalize_type_array` (`L280`), `_sanitize_node` (`L300`) simplify `anyOf`/`oneOf`/multi-type arrays while preserving descriptions.
- Reactive Fallback Strippers: `strip_pattern_and_format` (`L414`) and `strip_slash_enum` (`L430`) strip regex `pattern`, `format`, or slash-containing `enum` constraints when an upstream LLM provider rejects strict schema validation on retry.

#### C. Argument Coercion (`tools/arg_coercion.py` L1–L240)
- `coerce_tool_args(args, schema)` (`L21-L87`) repairs common LLM JSON emission quirks *before* validation:
  - Walks schema properties and recurses via `_normalize_json_strings_for_schema` (`L113-L170`) and `_coerce_value` (`L173`).
  - `_schema_accepts_kind` (`L90`) and `_schema_allows_null` (`L187`) inspect target JSON types (`string`, `integer`, `number`, `boolean`, `array`, `object`, `null`).
  - `_SCALAR_COERCERS` (`L234-L240`) maps JSON schema types to `_coerce_json` (`L201`, parses double-encoded JSON strings into `dict`/`list`), `_coerce_number` (`L217`, converts numeric strings to `int`/`float`), and `_coerce_boolean` (`L228`, converts `"true"`/`"false"` strings to `bool`).

#### D. Strict Argument Validation (`tools/arg_validation.py` L1–L153)
- Checks closed schemas (`_closed_parameters` `L26` identifies object schemas with `additionalProperties: False` and excludes `_OPEN_ROOT_KEYWORDS` `L23`).
- `_served_parameters` (`L38`) resolves schema parameters currently visible to the model; `_missing_and_unknown` (`L51`) computes missing `required` keys and unknown extraneous keys.
- `_closed_schema_refusal` (`L67-L97`) constructs clear corrective error strings naming expected vs unexpected fields.
- `check_tool_args` (`L100-L122`), `flag_unknown_args` (`L125-L144`), and `call_with_arg_checks` (`L147-L153`) provide uniform validation wrappers used by both `tools/calls.py` and `agent/inline_tool_executors.py`.

---

### 3.4 Execution Context & Single-Call Router (`tools/context.py` L1–L530 & `tools/calls.py` L1–L400)

#### `tools/context.py`
1. **Per-Thread Interrupts & Yielding (`L93-L144`)**:
   - `acting_for_tid` (`L93`) binds execution attribution to a thread/task id.
   - `set_interrupt` (`L98`) and `is_interrupted` (`L118`) enable cooperative cancellation (e.g., `/steer` or Ctrl+C interrupts).
   - `request_yield` (`L135`) and `consume_yield` (`L144`) allow interactive foreground tools (like `terminal`) to yield seamlessly to background execution when triggered mid-run.
2. **Hosted Scope & Feature Gates (`L196-L262`)**:
   - `HOSTED_TOOL_ALLOWLIST` (`L196-L198`): `{"terminal", "process_manage", "execute_code", "read_file", "write_file", "patch", "search_files"}` (7 tools).
   - `HOST_FEATURES` (`L201-L224`): explicit toggle map for host capabilities; `hosted_tool_refusal` (`L246`) returns deterministic errors for out-of-scope tools; `host_feature_enabled` (`L262`) gates host-side integrations.
3. **Worker Context Propagation & Async-to-Sync Bridging (`L292-L461`)**:
   - `prompt_callback_accessors` (`L292`) and `propagate_context_to_thread` (`L344-L382`) capture thread-locals/contextvars (interrupt flag, progress callbacks, session scope, call IDs) from the parent thread into threadpool workers (`_ConcurrentBatch`).
   - `_get_tool_loop` (`L392`), `_get_worker_loop` (`L401`), and `run_async` (`L411-L461`): Runs async coroutines synchronously from tool handlers cleanly whether or not an asyncio loop is already active on the calling thread, using a dedicated background loop with a **300s future timeout** inside already-running loops.
4. **Throttled Progress Events & Trace IDs (`L494-L530`)**:
   - `TOOL_PROGRESS_EVENT = "tool.progress"`, `_MIN_INTERVAL_S = 0.5`, and `bound_tool_progress` (`L494`) rate-limit streaming progress callbacks to at most 2 Hz per tool invocation.
   - `CallIds` (`L519-L530`) carries structured trace/tool-call IDs through nested delegations.

#### `tools/calls.py`
1. **Constants & Classification (`L32-L54`)**:
   - `suppress_post_tool_call_hook` (`L32`): Context manager preventing duplicate hook firing on nested/bridged dispatches.
   - `_AGENT_LOOP_TOOLS` (`L43`): `{"todo_list", "memory", "session_search", "delegate_task"}`.
   - `_LEGACY_TOOL_ALIASES` (`L48-L51`) rewrites historical aliases before dispatch.
   - `_READ_SEARCH_TOOLS` (`L54`) tags read/search-only tools for telemetry & guard classification.
2. **Dispatch Flow (`handle_function_call` L295–L400)**:
   - Unwraps bridge tools via `_dispatch_bridge_tool` (`L116-L165`) if invoked directly (`tool_search`, `tool_describe`, `tool_call`).
   - Runs `_apply_request_middleware` (`L168`) and `_pre_dispatch_guards` (`L181-L216` — hosted checks, schema unrenaming, arg coercion, arg validation).
   - Records approval decisions via `_approval_observability` (`L220`).
   - Calls `_execute_tool` (`L238-L268`), forwarding to `registry.dispatch(...)` (or rejecting `_AGENT_LOOP_TOOLS` outside `AIAgent`).
   - Passes the raw output through `_apply_transform_tool_result_hook` (`L271`) for plugin/hook post-processing before returning.

---

### 3.5 Dynamic Tool Deferral & BM25 Search Bridge (`tools/deferral.py` L1–L1019 & `tools/tool_search_catalog.py` L1–L250)

When many MCP or secondary tools are enabled, sending every full JSON schema in every LLM request wastes context tokens and degrades tool selection accuracy. Hermes solves this with transparent deferral:

1. **Tool Search Activation & Classification (`tools/deferral.py` L347–L519)**:
   - `ToolSearchConfig` (`L347-L389`) governs activation thresholds, token budgets, and explicit deferred/always-loaded overrides.
   - `_DEFAULT_DEFERRED_TOOLS` (`L450`) and `is_deferrable_tool_name` (`L453`) mark non-essential/MCP tools as deferrable.
   - `should_activate` (`L507`), `listing_token_budget` (`L519`), and `_resolve_active_context_length` (`L974`) compute whether the prompt context benefits from deferring based on schema token overhead vs model context window.
   - `classify_tools` (`L480`) splits active tools into **eager** (full schemas included) and **deferred** (catalog summaries only).
2. **Bridge Schemas & Assembly (`L574-L682`)**:
   - `bridge_tool_schemas` (`L574-L631`) injects three lightweight bridge tools (`TOOL_SEARCH_NAME`, `TOOL_DESCRIBE_NAME`, `TOOL_CALL_NAME` from `tool_search_catalog.py`).
   - `assemble_tool_defs` (`L647-L682`) returns an `AssemblyResult` (`L635-L644`) containing eager schemas + bridge schemas + compact catalog summary lines (`CATALOG_SUMMARY_MAX_CHARS = 80`, `tool_search_catalog.py` `L217`).
3. **Snowball-Stemmed BM25 Search (`tools/tool_search_catalog.py` L27–L217)**:
   - `CatalogEntry` (`L27-L35`) indexes tool name, toolset, tokens, parameter names, and 80-char summary.
   - `_stem` (`L43`) implements an English Snowball-style stemmer in pure Python.
   - `build_catalog` (`L101`), `_bm25_score` (`k1=1.5, b=0.75`, `L118`), and `_gate_token` (`L145`) score queries.
   - `search_catalog` (`L176-L208`) enforces query coverage (`MIN_QUERY_TERM_COVERAGE = 0.5`, `MIN_ANSWERABLE_TERMS_FOR_COVERAGE = 4`) so irrelevant queries don't return noisy hits.
4. **Bridge Dispatch & Unwrapping (`tools/deferral.py` L136–L266, L740–L917)**:
   - `dispatch_tool_search` (`L740-L783`): Up to `_MAX_QUERIES_PER_CALL = 7` queries per call; returns matched entries.
   - `dispatch_tool_describe` (`L797-L843`): Up to `_MAX_DESCRIBE_NAMES_PER_CALL = 10` full schemas hydrated on demand into tool results.
   - `resolve_underlying_call` (`L880-L917`): Extracts target tool name and arguments from a `tool_call` wrapper invocation, validated by `validate_deferred_call_args` (`L136-L206`), normalized by `normalize_tool_call_entries` (`L209`), with malformed call errors returned cleanly via `local_batch_error` (`L266`).

---

### 3.6 Result Sizing, Spillover, Turn Budgeting & Failure Classification (`tools/results.py` L1–L1255)

1. **Dynamic Thresholds (`L91-L232`)**:
   - Constants: `PINNED_THRESHOLDS = {"read_file": inf}`, `DEFAULT_RESULT_SIZE_CHARS = 100_000`, `DEFAULT_TURN_BUDGET_CHARS = 200_000`, `DEFAULT_PREVIEW_SIZE_CHARS = 1_500`, `DEFAULT_MCP_RESULT_SIZE_CHARS = 50_000`, `HEAD_RATIO = 0.4`.
   - `BudgetConfig` (`L91-L119`) and `budget_for_context_window` (`L136-L158`) scale per-result and per-turn character caps dynamically to **15%** (result) and **30%** (turn) of context budget (with **8K / 16K** floors).
   - `get_tool_output_limits` (`L184`) provides base line/byte limits (50KB / 2,000 lines / 2,000 chars per line).
   - `truncate_head_tail` (`L232`) keeps `40%` head and `60%` tail around an explicit omission marker.
2. **Spillover Persistence & Context Pruning Archives (`L270-L657`, `L982-L1115`)**:
   - `get_spillover_dir` (`L270`) and `cleanup_spillover_cache` (`L344`) manage on-disk full outputs when results exceed inline limits.
   - `maybe_persist_tool_result` (`L982-L1024`) spills oversized outputs to disk, attaches `_Pageable` (`L759-L769`) / `_pageable_text` (`L796`) pointers and an inline preview (`DEFAULT_PREVIEW_SIZE_CHARS`), so the agent can `read_file` specific line slices rather than truncating silently.
   - `enforce_turn_budget` (`L1083-L1115`) trims cumulative tool outputs across a single multi-tool batch to fit `DEFAULT_TURN_BUDGET_CHARS` (or window-scaled budget).
   - `write_pruned_original` (`L551`) and `archive_pruned_originals` (`L657`) save old context-compacted tool outputs so history compression remains non-destructive.
3. **Semantic Error & Mutation Classification**:
   - Exports `NO_EFFECT_TOOL_NAMES`, `GUARDRAIL_REFUSAL_KEY`, `is_rate_limited`, `shape_failure_error`, `file_mutation_result_landed`, and `_sanitize_tool_error` so downstream loop-detection, guardrail tracking, and retry logic distinguish real writes from no-op/refused calls.

---

### 3.7 Batch Planning, Concurrency, Inline Routing & Dispatch Middleware

#### A. Batch Segmentation (`agent/tool_dispatch_helpers.py` L33–L587)
- `_NEVER_PARALLEL_TOOLS` (`L33`): `{"clarify", "manage_connections", "manage_catalog", "setup_beat", "set_theme"}`.
- `_PARALLEL_SAFE_TOOLS` (`L36-L47`): Whitelisted tools eligible for concurrent execution.
- `_PATH_SCOPED_READERS` / `_PATH_SCOPED_WRITERS` (`L51-L53`), `_extract_parallel_scope_paths` (`L281`), and `_paths_overlap` (`L312`): Detect file/directory contention across calls in a batch (`read_file` vs `write_file`/`patch` on overlapping paths).
- `_DESTRUCTIVE_PATTERNS` (`L56-L68`): Detects destructive shell mutations for safety/checkpoint tagging.
- `_batch_admission` (`L185-L212`), `_plan_tool_batch_segments` (`L215-L261`), and `_should_parallelize_tool_batch` (`L264`): Partition a single LLM turn's tool-call list into sequential barriers and maximal parallel-safe segments while preserving logical read-after-write ordering.
- `make_tool_result_message` (`L436-L469`) formats OpenAI `role="tool"` messages and invokes `_maybe_wrap_untrusted` (`L561-L587`) on `web_extract`, `web_search`, `browser_*`, and `mcp_*` results `>= 32` chars.

#### B. Inline Agent-Loop Interceptors (`agent/inline_tool_executors.py` L303–L430)
- `_RAW_INLINE_TOOL_EXECUTORS` (`L303-L355`) defines **18** pre-registry handlers: `todo_list`, `message_agent`, `session_search`, `memory`, `clarify`, `read_terminal`, `desktop_preview`, `browser_vault`, `drive_preview`, `annotate_preview`, `read_window_below`, `gui_tour`, `set_theme`, `setup_beat`, `manage_connections`, `manage_catalog`, `setup_mcp`, `delegate_task`.
- `INLINE_TOOL_EXECUTORS` (`L368-L370`) wraps every raw handler in `_coerced`, guaranteeing `hosted_tool_refusal` + `coerce_tool_args` + `call_with_arg_checks` run identically to registry tools.
- `resolve_invoke_tool_executor` (`L378-L393`) and `pre_registry_route` (`L408-L430`) handle interception before `tools/calls.py`.

#### C. Segmented Batch Executor & Middleware (`agent/tool_executor.py` L489–L1994)
- **Concurrency Limits & Gates**:
  - `_MAX_TOOL_WORKERS = 8`
  - `_DEFAULT_IMAGE_PARALLEL_REQUESTS = 4`
  - `_DEFAULT_CONCURRENT_TOOL_TIMEOUT_S = 420.0`
  - `_START_ORDER_GATE_TIMEOUT_S = 120.0` (`_StartOrderGate` `L1298-L1335` enforces deterministic start ordering of interactive prompts/approvals inside parallel worker pools)
  - `_AUTHORIZATION_GATE_LOCK_TIMEOUT_S = 360.0` (`_ConcurrentToolAuthorizationGate` `L489-L559` serializes interactive user approval prompts across parallel tool threads)
- **Execution Entrypoints**:
  - `execute_tool_calls_segmented` (`L1969-L1994`) feeds segments planned by `_plan_tool_batch_segments` into `_ConcurrentBatch` (`L1353-L1550`) / `execute_tool_calls_concurrent` (`L1611-L1655`) or `execute_tool_calls_sequential` (`L1899-L1908`).
- **Per-Call Middleware Stack**:
  1. `_run_agent_tool_execution_middleware` (`L773-L861`) / `_run_sequential_tool_execution_middleware` (`L924-L1026`, exempting `_SEQUENTIAL_DEADLINE_EXEMPT_TOOLS = {"delegate_task", "manage_connections"}` `L886` from fixed wall-clock deadlines).
  2. `_dispatch_authorized_once` (`L689-L770`): Checks hosted scope -> session tool scope -> `pre_tool_call` hooks -> pruned-arg compression-marker refusal -> `_tool_guardrails` -> `_begin_tool_execution` (`L1039-L1076`, which invokes `_checkpoint_mgr.ensure_checkpoint(...)` right before mutating work) -> `INLINE_TOOL_EXECUTORS` / context-engine / memory-provider / `tools.calls.handle_function_call`.
  3. `_commit_tool_result` (`L1095-L1209`): Persists/spills oversized results, appends subdirectory/navigation hints, wraps untrusted outputs, and flushes session DB records.
  4. `_finalize_tool_batch` (`L1243-L1256`): Enforces turn budget (`enforce_turn_budget`) and checks `/steer` interruption queues before the next LLM iteration.

---

### 3.8 Checkpoints & Background Process Lifecycle

#### A. Filesystem Rollback Checkpoints (`tools/checkpoint_manager.py` shim -> `agent/checkpoints/manager.py` L1–L1877)
- **Shared Shadow Git Store**: Keeps a single bare/shadow git store under `~/.hermes/checkpoints/store/` initialized via `_init_store` (`L580-L648`) with isolated `_git_env` (`L395-L433`) so user `.git/` repositories are never polluted.
- **Safety Caps & Exclusions**:
  - `DEFAULT_EXCLUDES` (`L95-L160`) ignores `.git`, `node_modules`, build caches, virtualenvs, and secrets.
  - `_GIT_TIMEOUT` (`L163`) bounds snapshot commands; `_MAX_FILES = 50_000` (`L166`) avoids snapshotting giant monorepos/home dirs blindly.
  - `_stage_with_oversize_preflight` & `_drop_oversize_from_index` prevent binary multi-megabyte blobs from stalling git indexing.
- **`CheckpointManager` (`L884-L1840`) Lifecycle**:
  - `new_turn`: Marks turn boundaries before tool mutations.
  - `ensure_checkpoint`: Lazily captures a clean pre-mutation snapshot on the first mutating tool call (`_begin_tool_execution`).
  - `record_agent_write`: Tracks touched paths cleanly.
  - `list_checkpoints`, `list_all_checkpoints`, `diff`, `session_diff`, `format_checkpoint_list` (`L1842`).
  - `_safe_restore_plan` + `restore`: Reverts files safely back to a chosen turn snapshot without destroying untracked external edits recklessly; `_prune` trims stale history.

#### B. Background Process Registry (`tools/process_registry.py` shim -> `terminal_backends/process_registry*.py` + `tools/process_manage_tool.py`)
1. **Constants & State (`terminal_backends/process_registry.py` L1–L600)**:
   - `MAX_OUTPUT_CHARS = 200_000`, `COMPLETION_OUTPUT_CHARS = 2000`, `FINISHED_TTL_SECONDS = 1800`, `MAX_PROCESSES = 64`.
   - Watcher anti-spam protection: `WATCH_MIN_INTERVAL_SECONDS = 15`, `WATCH_STRIKE_LIMIT = 3`, `WATCH_LIFETIME_MAX_HITS = 8`, `HEARTBEAT_MIN_SECONDS = 60`.
   - `ProcessSession` (`L125-L239`): Thread-safe rolling masked output buffer, PTY/pipe handles, exit metadata, `output_log` pointer, watcher regexes, and `sandbox_key` isolation.
   - `ProcessRegistry` (`L265+`): Tracks `_running` and `_finished` sessions, enforces PID-reuse protection via `host_start_time`, runs watcher rate-limiters + global circuit breaker + heartbeat daemon thread.
2. **Crash-Recovery Checkpoints (`terminal_backends/process_registry_checkpoint.py` L1–L176)**:
   - `ProcessCheckpointMixin._write_checkpoint` (`L22-L70`): Skips persisted writes if `hosted_scope() is not None` (`L29`) or `s.sandbox_key` is set (`L41`); backfills `host_start_time` (`L45-L46`), redacts inline secrets from commands (`redact_sensitive_text(s.command, code_file=True)` `L52`), merges `_foreign_handoffs` (`L72-L84`) from worker interpreters under `_FileLock(path.with_name(path.name + ".lock"))` (`L66`), and writes `~/.hermes/processes.json` atomically (`atomic_json_write` `L68`).
   - `recover_from_checkpoint` (`L86+`): Re-adopts live predecessor processes across gateway restarts (`self._jobs_outlive_host = True` `L97`) via `adoptable_log` and PID start-time verification.
3. **Completed Process Receipts (`terminal_backends/process_registry_results.py` L1–L130)**:
   - `RESULT_RETENTION_SECONDS = 7 * 24 * 60 * 60` (`L21`), `MAX_RETAINED_RESULTS = 64` (`L22`), `_RESULT_FIELDS` (`L23-L27`).
   - `save_completed_result` (`L56-L79`): Ignores `session.sandbox_key` (`L59`), redacts output and command (`force=True`, `L68-L69`), writes `atomic_json_write(directory / f"{session.id}.json", ..., mode=0o600)` (`L75`) inside `~/.hermes/logs/process-results/` (`L70`), and prunes older receipts (`_result_paths` `L36-L53`).
   - `load_completed_results` (`L95+`) restores read-only snapshots constrained by `_owns_result` (`L82-L92`, checking session lineage tip via `open_persistence_reader`).
4. **Management Tool (`tools/process_manage_tool.py` L1–L118)**:
   - Exposes `process_manage` supporting actions: `list`, `poll`, `log`, `wait`, `kill`, `write`, `submit`, `close`, `handoff`.

---

### 3.9 Core Tools: Schemas, Internal Behavior & Edge Cases

#### 1. File Tools (`tools/file_tools.py` L1–L1512, `tools/file_operations.py` L1–L1732, `tools/file_operations_search.py` L1–L1490)
- **Tools Registered**: `read_file`, `write_file`, `patch`, `search_files` (all executed through the `FileOperations` / `ShellFileOperations` + `SearchMixin` abstraction so file access works transparently across local, Docker, SSH, Modal, Daytona, and Singularity terminal backends).
- **Key Guardrails & Limits (`tools/file_tools.py`)**:
  - `_get_max_read_chars` (`L58`, default `_DEFAULT_MAX_READ_CHARS = 100_000`) + `_truncate_to_char_budget` (`L71`) + `_apply_char_budget` (`L101`).
  - `_is_blocked_device` (`L177`) rejects special OS device files (`/dev/zero`, `/dev/urandom`, pipes); `identify_binary_bytes` (`file_operations.py` `L73`) and `describe_binary_file` (`L85`) refuse dumping raw binary garbage, while `_read_extracted_document` delegates rich formats (PDF/Office) to structured extractors.
  - **Duplicate Read Dedup (`_dedup_stub_or_block`)**: Returns compact cached/unchanged stubs on repeated identical `read_file` spans, blocking after 2 stubs or consecutive repeat count >= 4 to break runaway read loops.
  - **Write & Patch Protections**: `file_state.lock_path` acquires deterministic sorted path locks; `_write_precheck_error` enforces read-before-overwrite when modifying existing files; `_whole_file_rewrite_hint` warns on 20KB–400KB rewrites where >= 80% of lines stayed unchanged (nudging toward `patch`).
  - **Dual Patch Modes**: Standard unified/replace mode vs V4A diff format (`_rewrite_v4a_patch_paths_for_host` `L143`), toggled dynamically in `schemas.py` for OpenAI-family main models (`_is_openai_family_main`). `_refuse_introduced_json_constant` (`file_operations.py` `L200`) blocks introducing non-standard `NaN`/`Infinity` into JSON files.
  - **Search (`SearchMixin` `L536-L1490`)**: Uses ripgrep/`grep`/`find` cascades, excludes macOS TCC-protected folders (`_macos_protected_search_exclusions` `L27`), tracks active search roots (`_acquire_filename_search_roots` `L87`), bounds stdout (`_search_stdout_and_limit` `L115`), and signals completion (`_note_search_complete`).

#### 2. Terminal Tool (`tools/terminal_tool.py` L1–L1890)
- **Tool & Schema**: `terminal` (`TERMINAL_SCHEMA` — unified `notify` parameter replaces legacy `notify_on_complete`/`watch_patterns`).
- **Constants & Data Classes**:
  - `FOREGROUND_MAX_TIMEOUT = 600` seconds; `_PRE_EXEC_GUARD_MIN_TIMEOUT_S = 30`.
  - `_SessionScope` (`L428-L466`), `_Rejected` (`L1168-L1175`), `_ApprovalVerdict` (`L1179-L1188`), `_ExecPlan` (`L1231-L1245`).
- **Execution Pipeline**:
  1. `_resolve_container_task_id` (4-tier precedence + hosted tenant override) and `_workspace_container_key` bind each agent session to an isolated shell/container env (`_get_env_config`, `_acquire_env`, cleaned via `_atexit_cleanup`).
  2. `_run_approval_guards` runs `DANGEROUS_PATTERNS` checks behind `run_bounded_sync` (`_pre_exec_block`) and invokes `_get_approval_callback` / `_get_sudo_password_callback` (`L87-L100`) if elevated or risky commands are detected.
  3. `_plan_execution` checks command suffixes (`&` auto-backgrounding) and timeout caps (commands exceeding `FOREGROUND_MAX_TIMEOUT` automatically promote to background `ProcessRegistry` sessions).
  4. `_run_foreground` runs synchronous commands with up to **3** transient retries using exponential backoff, supports mid-execution `yield_to_background_handler` when the user interrupts/yields or timeout approaches, redacts credentials via `_redact_terminal_error_text` (`L34`), and sets `_terminal_deadline_floor` for batch executors.

#### 3. Web Tools (`tools/web_tools.py` L1–L577)
- **Tools**: `web_search` and `web_extract`.
- **Backend Cascade**: `_get_backend` -> `_autodetect_backend` / `_managed_web_search` / `_keyless_backend` (falls back cleanly when API keys like Tavily/Firecrawl/Perplexity/Parallel/Exa are absent).
- **Safety & Reliability**: SSRF validation via `async_is_safe_url` prior to extraction; `_memoized_search` short-circuits duplicate queries within a session and falls back on transient failures; large extracted pages undergo head+tail truncation and HTML-to-Markdown/base64 normalization before returning (and are wrapped as untrusted content in `tool_dispatch_helpers.py`).

#### 4. Memory Tool (`tools/memory_tool.py` L1–L479 & `tools/memory_tool_store.py` L1–L200)
- **Tool & Schema**: `memory` (`MEMORY_SCHEMA` accepts batched `operations` array plus legacy flat args).
- **Curated Store (`MemoryStore`)**: Manages bounded `MEMORY.md` (**2,200** chars) and `USER.md` (**1,375** chars) delimited by `ENTRY_DELIMITER = "\n§\n"`, frozen into `_system_prompt_snapshot` per session so mid-session memory edits never bust LLM prompt prefix caches (reflected back immediately in tool output instead).
- **Consolidation & Safety**: `_pin_matched_entries` protects targeted entries during edits; `_gate_or_stage` & `_background_delete_gate` stage risky deletions; `MemoryStore._MAX_CONSOLIDATION_FAILURES_PER_TURN = 3` caps retry loops; `_build_memory_schema_overrides` dynamically injects live character utilization into tool descriptions.

#### 5. Skills Read & Write (`tools/skills_tool.py` L1–L852, `tools/skill_manager_tool.py` L1–L960, `tools/skills_guard.py` L1–L1084)
- **Discovery & Viewing (`skills_tool.py`)**: `skills_list` and `skill_view`. Uses `_SKILLS_CACHE` with a **30s TTL**, directory tree checksums (`_dir_tree_signature`, `root_signature_memo`), cross-tier lookup precedence (`project > local > create_dir > external`) via `locate_skill` (enforcing quarantine gates), dependency/credential readiness checks (`_skill_readiness`, `pm.ensure(dep)`), and deduplicated usage tracking (`_skill_view_with_bump`).
- **Mutation & Guard (`skill_manager_tool.py` & `skills_guard.py`)**: `skill_manage` exposes strict per-action `anyOf` schema variants with `additionalProperties: false` (`create`, `patch` targeted or full rewrite, `write_file`, `remove_file`, `delete`). Serialized by per-skill lockfiles (`_skill_mutation_lock` under `<skills>/.locks/<sha256>.lock`), enforces read-before-write (`_guarded_write`), stages via `_run_write_gate`, and immediately runs `skills_guard.py` (`Finding` `L48-L55`, `ScanResult` `L59-L67`) — **rolling back atomically** if dangerous prompt-injection, shell-write, or hidden-Unicode patterns are introduced (`skill_ledger` / `skill_usage`).

#### 6. Session Search (`tools/session_search_tool.py` L1–L1191)
- **Tool**: `session_search` — infers 1 of **5 modes** directly from supplied parameters: *discover* (recent session index), *scroll* (browse messages sequentially), *search-in-session*, *read* (inspect a session window), and *browse*.
- **Filtering & Privacy**: Hides noise sources `_HIDDEN_SESSION_SOURCES = ("kanban", "subagent", "tool")` and demotes `_DEMOTED_SESSION_SOURCES = ("cron",)` during discovery (`_DISCOVER_SCAN_LIMIT = 300`); isolates profile reads (`_cross_profile_reads_confined`); walks conversation branch lineage and snaps offsets; redacts secrets strictly inside `_derived_snippet`; filters self-referential query hits (`_is_search_echo`); enforces caps (`_READ_MAX_CONTENT = 2000`, `_SCROLL_TOOL_ROW_MAX = 1500`, `_SCROLL_TEXT_MAX = 8000`).

#### 7. Todo Checklist (`tools/todo_tool.py` L1–L348)
- **Tool & Store**: `todo_list` backed by `TodoStore` (`MAX_TODO_ITEMS = 256`, `MAX_TODO_CONTENT_CHARS = 4000`).
- **Invariants**: Monotonic `_revision` counter prevents stale overwrites; `_sanitize_parents` & `_normalize_order` keep parent/subtask trees acyclic; `format_for_injection` formats concise live state for agent system/turn injection; `is_todo_tool_call` detects todo usage cleanly in the agent loop.

#### 8. Task Delegation (`tools/delegate_task_tool.py` L1–L287)
- **Tool**: `delegate_task` spawns isolated child subagents (single `goal` or parallel `tasks` array up to `_get_max_concurrent_children()`, enforced by `_build_dynamic_schema_overrides`, with `independent_completions` requiring a shared `group` identifier).
- **Lifecycle Helpers**: `oneshot_delegate_function`, `session_joins_delegation`, and `_model_background_value` coordinate shared session joins, context forwarding, and non-blocking background delegation.

#### 9. Cron Management (`tools/cronjob_tools.py` L1–L1300)
- **Tool**: Single action-compressed `cronjob_manage` (`create`, `list`, `update`, `pause`, `resume`, `remove`, `run`/`run_now`/`trigger`, `cancel`) to prevent schema bloat from multiple single-purpose cron tools.
- **Execution Paths**: `_try_dispatch_background_run` executes local runs via async delegation; `_hand_off_primary_routed_run` and `_forward_relay_fronted_run` forward delivery-targeted runs across primary/relay gateway instances; `_run_claimed_job` maintains a **10-second** lease heartbeat up to a **6-hour** ceiling; `check_cronjob_requirements` gates tool availability.

#### 10. User Clarification (`tools/clarify_tool.py` L1–L225)
- **Tool**: `clarify` — collects structured user choices without letting the model hallucinate answers.
- **Bounds & Sanitization**: `MAX_CHOICES = 4`, `MAX_QUESTIONS = 5`, `MAX_CHOICE_CHARS = 8000`, `RECOMMENDED_LABEL = "(Recommended)"`. `_normalize_questions` normalizes options, strips prose redactions / maps choices cleanly on round-trip, and forces sequential execution (`_NEVER_PARALLEL_TOOLS`).

#### 11. Sandboxed Python Code Execution (`tools/code_execution_tool.py` L1–L953 & `tools/code_kernel.py` L1–L1084)
- **Tool & Security Sandbox**: `execute_code` runs Python snippets that call back into a curated **7-tool RPC surface** (`SANDBOX_ALLOWED_TOOLS`) via dynamically generated `hermes_tools.py` stubs (`generate_hermes_tools_module`) over Unix Domain Sockets, loopback TCP, or file-RPC on remote backends.
- **Resource & Output Limits**: `DEFAULT_TIMEOUT = 300`, `DEFAULT_MAX_TOOL_CALLS = 50`, `MAX_STDOUT_BYTES = 50_000`, `MAX_STDERR_BYTES = 10_000`, `MAX_SPILLED_STDOUT_BYTES = 5_000_000`.
- **Persistent Kernels (`tools/code_kernel.py`)**: `KernelRegistry` (`L421-L445`) maintains persistent `SessionKernel` (`L368-L418`) child processes keyed by `(owner, mode, interpreter, cwd, ...)`, guarded by `CellAuthority` (`L262-L327`), `_BoundedBuffer` (`L330-L345`), and process-group teardown (`_kill_process_group` `L348`, `shutdown_all_kernels` `L504`, `session_close_owner` `L509`, `shutdown_kernels_for_owner` `L521`). Remote sandboxes swap to `tools/code_kernel_remote.py::RemoteKernel` or `_run_remote_per_call`, gated by `check_execute_code_guard` and `_is_supervised_gateway_process`.

---

## 4. Internal Dependencies & Data Flow

```mermaid
sequenceDiagram
    participant Agent as AIAgent Loop
    participant Schemas as tools/schemas.py<br/>+ toolsets + sanitizer + deferral
    participant Reg as tools/registry.py
    participant Exec as agent/tool_executor.py<br/>+ tool_dispatch_helpers
    participant Inline as agent/inline_tool_executors.py
    participant Calls as tools/calls.py<br/>+ coerce/validate
    participant Ckpt as agent/checkpoints/manager.py
    participant Res as tools/results.py

    Agent->>Schemas: get_tool_definitions(toolsets, platform, context_len)
    Schemas->>Reg: get_definitions(tool_names) [TTL-cached check_fn]
    Schemas-->>Agent: sanitized + deferred/bridge schemas

    Note over Agent,Exec: Model returns N tool calls
    Agent->>Exec: execute_tool_calls_segmented(calls)
    Exec->>Exec: _plan_tool_batch_segments() [readers/writers/never-parallel]
    loop Per Segment (Sequential or Concurrent <= 8 workers)
        Exec->>Exec: _StartOrderGate + _ConcurrentToolAuthorizationGate
        Exec->>Ckpt: _begin_tool_execution -> ensure_checkpoint()
        alt In INLINE_TOOL_EXECUTORS
            Exec->>Inline: coerce -> validate -> inline handler
        else Registry Tool
            Exec->>Calls: handle_function_call()
            Calls->>Calls: unrename + coerce_tool_args + check_tool_args
            Calls->>Reg: registry.dispatch() [run_async if async]
        end
        Exec->>Res: _commit_tool_result -> maybe_persist_tool_result + _maybe_wrap_untrusted
    end
    Exec->>Res: _finalize_tool_batch -> enforce_turn_budget()
    Res-->>Agent: bounded tool role messages
```

### Upstream & Downstream Integration Boundaries
1. **Upstream Callers**: `agent/prompt_builder.py` (reads active tool hints/todo/memory blocks), `run_agent.py` / `AIAgent` (`get_tool_definitions`, `execute_tool_calls_segmented`), `gateway/` & `hermes_cli/` (pass `platform`, `enabled_toolsets`, callbacks, and cleanup hooks).
2. **Downstream Dependencies**:
   - `terminal_backends/` (`ProcessRegistry`, `ShellFileOperations`, sandbox containers).
   - `agent/redact.py` (`redact_sensitive_text`, `redact_terminal_output`) & `agent/secret_scope.py` (`get_secret`).
   - `agent/checkpoints/` (`CheckpointManager`).
   - `plugins/` & `tools/mcp/` (`MCPServerTask`, `MCPOAuthManager`).
   - `persistence` / SQLite session store (`session_search`, `process_registry_results`, `skill_ledger`).

---

## 5. Serverless Android Port Blueprint (Pure Kotlin + OpenDuet + OpenMinis)

Building a **100% serverless Android harness** in Kotlin requires mapping Hermes's narrow-waist guarantees onto Android's app sandbox, Bionic/Toybox userland, WebView/VirtualDisplay UI layer, and Room/SQLite persistence—without a Python interpreter or external daemon. OpenDuet already has five core building blocks (`android-app/app/src/main/java/com/openduet/app/engine/`):
- `SandboxExecutor.kt` (`L1-L249`): Scoped workspace under `context.filesDir/workspace`, canonical path-traversal confinement (`File.canonicalPath`), local shell execution via `/system/bin/sh -c` with timeout enforcement, and JavaScript evaluation inside WebView/V8.
- `ToolExecutor.kt` (`L1-L384`): Tool dispatch router connecting agent tool calls to `SandboxExecutor`, `BrowserAgent`, `ApprovalEngine`, and `ToolLoopDetector`.
- `BrowserAgent.kt` (`L1-L80+`): Off-screen `VirtualDisplay` + `ImageReader` + `Presentation` + headless `WebView` + `CookieManager` (adapted from OpenMinis's `HeadlessRenderHost.kt`).
- `ApprovalEngine.kt` (`L1-L80+`): Interactive command/action user-approval gate backed by Kotlin `CompletableDeferred` / `StateFlow`.
- `ToolLoopDetector.kt` (`L1-L116`): Hash-based repetition detector blocking runaway identical tool call cycles (adapted from OpenMinis).

### Concrete Kotlin Architecture & Parity Mapping

| Hermes Component | Android / OpenDuet Status | Kotlin Target Design (100% On-Device) |
| :--- | :--- | :--- |
| **`ToolRegistry` & `ToolEntry`** (`tools/registry.py`) | Partially hardcoded in `ToolExecutor.kt` | Introduce a `@Serializable` `ToolEntry` registry with `suspend fun checkAvailable(): Boolean` backed by Android `LruCache`/TTL-30s + `withTimeout(10_000)` + 60s flake grace, plus `CoroutineContext.Element` (`SessionToolScope`) for per-tab/per-subagent tool isolation. |
| **`ToolsetGraph` & Posture** (`tools/toolsets.py`) | Missing | Define declarative `enum class ToolsetId` + `ToolsetNode(includes, tools, posture)` resolved via BFS with cycle check and memoized by `registryGeneration`. Bind Android-specific platforms (`ANDROID_UI`, `ANDROID_BACKGROUND_WORKER`, `SAFE_SUBAGENT`) and posture (`CODING`). |
| **`SchemaSanitizer` + `ArgCoercion` + `ArgValidation`** | Missing (raw JSON parsed directly) | Implement `kotlinx.serialization.json.JsonObject` pipeline: (1) inline `#/$defs/` pointers, flatten `anyOf` nullable unions; (2) coerce stringified JSON/numbers/booleans when schema expects primitives/objects; (3) reject missing `required` or unknown keys when `additionalProperties == false` before touching `SandboxExecutor`. |
| **Deferral & BM25 `ToolSearchCatalog`** | Missing | Pure Kotlin `ToolSearchCatalog` (Porter/Snowball stemmer + `k1=1.5, b=0.75` BM25 scoring over `ToolEntry` metadata) injecting `tool_search` / `tool_describe` / `tool_call` bridge schemas automatically once active schema token count exceeds model context budget. |
| **Segmented Batch Planner & Gates** (`tool_dispatch_helpers.py` & `tool_executor.py`) | Sequential loop in `ToolExecutor.kt` | Partition incoming tool calls into `BatchSegment.Sequential` vs `BatchSegment.Parallel(maxWorkers = 4..8)` using path-canonical overlap (`canonicalPath` startsWith) and `_NEVER_PARALLEL_TOOLS` (`clarify`, `browser_*`). Use two `kotlinx.coroutines.sync.Mutex`/ticket gates matching `_StartOrderGate` and `ApprovalEngine` so parallel tools never pop concurrent Android Material approval bottom-sheets simultaneously. |
| **Result Budgeting & Spillover** (`results.py`) | Basic string truncation | Port `BudgetConfig` (15% single / 30% turn window cap, min `8K`/`16K` chars), 40/60 `truncateHeadTail`, spillover files inside `context.cacheDir/tool_spillover/<turnId>.txt` cleaned on LRU TTL, and `<untrusted_tool_output>` prompt wrappers for `web_*` / `browser_*` / MCP outputs >= 32 chars. |
| **`FileTools` + Read-Dedup** (`file_tools.py`) | `SandboxExecutor` read/write | Add per-path `Mutex` sorted lock acquisition, binary byte sniffer (`\u0000` check), identical-span `read_file` dedup cache (stub after 1, block after 3 repeats), `read-before-write` tracker, and unified/V4A `patch` applier inside `filesDir/workspace`. |
| **`TerminalTool` & `ProcessRegistry`** | `/system/bin/sh -c` single-shot in `SandboxExecutor.kt` | Upgrade to `ProcessBuilder` streaming stdout/stderr into bounded 200K circular buffers, explicit `Process.destroyForcibly()` / PGID kill where Bionic permits, Room-persisted `ProcessReceiptEntity` (7-day retention, 64 max, regex secret redaction), plus `process_manage` (`list`, `poll`, `wait`, `kill`, `write`). For long-lived tasks across Android process death, bridge background jobs through `WorkManager` / `ForegroundService`. |
| **`CheckpointManager`** (`agent/checkpoints/manager.py`) | **Critical Gap** (Android has no `git` CLI) | **Do not shell out to `git`**. Implement `RoomCheckpointManager`: content-addressed SHA-256 blob store in `filesDir/checkpoints/blobs/<sha256>` + Room `CheckpointTurn` & `CheckpointFileEntry(path, blobHash, mode)` tables. Capture pre-mutation snapshots lazily inside `beginToolExecution()`, ignoring `node_modules`/caches and >10MB blobs, supporting instant on-device `diff` and `restore`. |
| **Inline Stores (`Todo`, `Memory`, `SessionSearch`)** | Scattered or absent | Back `TodoStore` (`StateFlow<List<TodoItem>>`, monotonic revision), `MemoryStore` (Room/files capped at `2200`/`1375` chars, frozen session snapshot), and `SessionSearch` (Room **SQLite FTS5** virtual table over chat messages with regex redaction and source filtering) as in-process Kotlin `InlineToolExecutor`s. |
| **`execute_code` (Python Kernel)** | **Incompatible** (no CPython child server) | Replace Python kernel IPC on Android with one of two serverless options: (a) **QuickJS / WebView V8 Isolate (`run_js`)** running inside `SandboxExecutor` exposing `hermesTools.*` via `@JavascriptInterface` / async message bridge (bounded 50 tool calls, stdout/stderr capture), or (b) embedded `Chaquopy` / `BeeWare` CPython JNI only if Python stdlib is strictly required. |
| **Browser & Vault** (`browser_*`) | `BrowserAgent.kt` (`VirtualDisplay` + `WebView`) | Keep `BrowserAgent`'s `HeadlessRenderHost` (`VirtualDisplay` + `ImageReader`) for live DOM extraction, screenshots, click/scroll synthesis, and bind Android `EncryptedSharedPreferences` / Android `Keystore` for model-blind `browser_vault` autofill injected directly into `WebView.evaluateJavascript` without ever returning secret plaintext to the LLM context. |
| **Subagent Delegation (`delegate_task`)** | **Reuse OpenDuet Loop** | Spawn child `AgentSession` coroutines under `SupervisorJob` sharing `ToolRegistry` + `ToolLoopDetector`, constrained to a safe `TOOLSET_SUBAGENT` subset (`file`, `search`, read-only memory/session), propagating cancellation and `CallIds` via `CoroutineContext`. |
