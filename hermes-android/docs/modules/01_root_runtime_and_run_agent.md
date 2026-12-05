# Subsystem 01 — Root Runtime, Bootstrap, Scope, Logging & `run_agent.py` (`AIAgent`)

> **Target Source Root:** `d:/D drive/bekar/New folder (4)/openduet final/hermes-android/hermes-agent-src`  
> **Scope:** `<root>` package (34 non-test Python files, 14,753 LOC), `AGENTS.md`, `SOUL.md`, `hermes`, `pyproject.toml`, `website/docs/developer-guide/{architecture,agent-loop}.md`, and the immediate `agent/` initialization/facade/loop boundary (`agent/agent_init.py`, `agent/agent_init_params.py`, `agent/turn_facade.py`, `agent/conversation_loop.py`, and the 14 `AIAgent` mixins).  
> **Goal:** Exhaustive line-by-line architectural manual and Kotlin/Android serverless port blueprint (aligning with OpenDuet's `AgentEngine`, `SandboxExecutor`, `BrowserAgent`, `OpenDuetDatabase`, `ToolExecutor`, `ToolLoopDetector`, and `hermes-android/android-harness`).

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

The `<root>` package is the **runtime spine and public facade layer** of `hermes-agent`. As defined in [AGENTS.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/AGENTS.md) and [architecture.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/architecture.md), Hermes is governed by two load-bearing architectural invariants:

1. **Per-conversation prompt caching is sacred (`AGENTS.md` L18-21):** Mutating past context, swapping toolsets, reloading memories, or rebuilding the system prompt mid-conversation invalidates the cached prefix and multiplies API cost. The **only** sanctioned mid-conversation context mutation is context compression (`agent/context_compressor.py` / `ContextEngine`). Mid-turn injections must ride on `role: "user"` or `role: "tool"` messages, never by mutating the system prompt.
2. **Narrow-waist core, capability at the edges (`AGENTS.md` L22-24, L58-61):** Every core tool schema is sent on every model API call, so core tools remain minimal and capabilities expand via `CLI + skill → service-gated tool (check_fn) → plugin → MCP server → new core tool`.

Within that narrow-waist architecture, the `<root>` modules provide eight foundational pillars before any surface (`cli.py`, `gateway/run.py`, `acp_adapter/`, `cron/`, `batch_runner.py`, `tui_gateway/`) executes a turn:

1. **Process Boot & Self-Healing (`hermes`, `hermes_bootstrap.py`, `pyproject.toml`, `setup.py`):** Enforces Windows UTF-8 stdio and ANSI VT console mode, stubs `platform._syscmd_ver`, prevents glibc `< 2.41` `setenv`/`getenv` segfaults, hardens `sys.path` against cwd shadowing, recovers torn `hermes update` swaps, activates `pm` virtual environments, installs RFC 8305 Happy Eyeballs TCP racing, and redirects `TMPDIR`/`TMP`/`TEMP` to disk-backed scratch storage (`HERMES_HOME/cache/scratch`).
2. **Profile & Scope Isolation (`hermes_constants.py`, `hermes_scope.py`, `session_keys.py`):** Resolves `HERMES_HOME` per profile via an immutable `ContextVar` stack (`Scope` / `TurnScope` / `Fence` in `ScopeState`) rather than mutating process-wide `os.environ`, enabling one daemon process to multiplex multiple profiles without cross-tenant or cross-profile leakage.
3. **Host Safety & Operational Resilience (`hermes_dir_acl.py`, `hermes_startup_watchdog.py`, `process_identity.py`, `registration_lifecycle.py`):** Prevents elevated Windows processes from stranding unelevated users via protected DACLs (while refusing reparse points/hard links), respawns deadlocked gateway startups via a stdlib-only daemon watchdog (`OOF-298`), qualifies lock/lease PIDs by Linux `/proc/self/ns/pid` inode namespaces, and manages replaceable plugin registration generations via `ReplacementCoordinator`.
4. **Centralized Async Redacting Logging (`hermes_logging.py`):** Routes `agent.log`, `errors.log`, `gateway.log`, and `gui.log` through a single `SimpleQueue` + `QueueListener` thread with `RedactingFormatter`, Windows `concurrent-log-handler` (`portalocker` probe + safe fallback), and per-profile log routing (`_ProfileRoutingFileHandler`).
5. **Deterministic Utilities (`hermes_time.py`, `hermes_yaml.py`):** Provides profile-cached `ZoneInfo` clocks, suspend-aware `deadline_clock()` (`CLOCK_BOOTTIME` / `CLOCK_MONOTONIC`), surrogate-safe `strftime`, and a YAML 1.1 parser/dumper (`ruamel.yaml`) that explicitly breaks loader reference cycles (`_release_loader`) to prevent memory leaks in high-frequency config watchers.
6. **Persistence Door & Session Maintenance (`persistence_assembly.py`, `session_retention.py`, `session_rescue.py`, `lineage_adoption.py`, `sqlite_support.py`, `storage_*.py`, `hermes_state*.py`):** Exposes `open_persistence()` / `open_persistence_reader()` as the single entry point to `persistence/`, handles post-commit session deletion/archive/prune/VACUUM sweeps, JSONL transcript rescue, cross-profile compression lineage adoption, and backward-compatible `hermes_state` shims until v0.27.0.
7. **Core Agent Facade (`run_agent.py`):** Exposes `AIAgent`, composed from **14 mixins** in `agent/`, delegating initialization to `agent.agent_init.init_agent` and turn execution to `agent.turn_facade.TurnFacadeMixin` → `agent.conversation_loop.run_conversation`.
8. **Batch Trajectory Pipeline & Shims (`batch_runner.py`, `toolset_distributions.py`, `trajectory_compressor.py`, `toolsets.py`, `model_tools.py`):** Executes parallel `AIAgent` runs over JSONL prompt datasets with content-based resume, tool/reasoning telemetry, and secret redaction.

### Priority Root Files Summary (`AGENTS.md`, `SOUL.md`, `hermes`, `pyproject.toml`)

- **[AGENTS.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/AGENTS.md) (`L1-170`):** Canonical contributor hub enforcing `HX001`–`HX016` / `PS-P05`–`P06` rules, size ratchets (new functions `CC <= 20`, `<= 300` lines, nesting `<= 6`; files `<= 2,000` lines; Python 3.11 syntax compatibility), no hardcoded `~/.hermes` (`HX001`), no argv substring process matching (`HX003`), explicit profile scope binding outside turns (`HX002`/`HX004`/`HX005`/`HX012`), and the area routing table (`L148-168`).
- **[SOUL.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/SOUL.md) (`L1`):** Single-paragraph identity & communication persona for Hermes Agent ("You are Hermes Agent, built by Nous Research. Be direct... Depth is earned...").
- **[hermes](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes) (`L1-11`):** Executable Python wrapper script invoking `hermes_cli.main.main()` when run as `__main__`.
- **[pyproject.toml](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/pyproject.toml) (`L1-819`):** Declares `requires-python = ">=3.11,<3.15"` (`L15`), exact-pinned core dependencies (`==X.Y.Z`, tightened after the 2026-05-12 supply-chain incident, `L20-33`), OS certificate trust via `truststore==0.10.5` (`L42-49`), Windows-only `tzdata` and `concurrent-log-handler` (`L129, L215`), and explicit **Android/Termux markers** (`L135-139` `psutil` git pin for `sys_platform == 'android'`, `L151-158` omitting `uvloop` from core because `libuv` fails on Bionic/Termux, `L223-230` gating `nemo-relay` off `'android' not in platform_release` and `sys_platform != 'android'`, `L238-240` gating `uvloop`, and `L260-272, L330-335, L368-370` excluding `kittentts`, `piper`, `faster-whisper`, and `av` on `sys_platform == 'android'`).

---

## 2. Complete Module Coverage Table (`<root>` — 34 Files, 14,753 LOC)

All 34 non-test Python modules at repository root are accounted for below. Primary modules in scope are walked through line-by-line in Section 3.

| Module | LOC | Subsystem Role | Key Classes & Functions (with Line Ranges) |
|---|---:|---|---|
| [run_agent.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/run_agent.py) | 1,627 | `AIAgent` facade (14 mixins), session/DB lifecycle, background review spawn, tool guardrail & segmented execution, `close()`/`release_clients()`, standalone CLI `main()` | `_launch_cwd_for_session(L44-55)`, `_gateway_origin_json(L58-89)`, `_quietly(L151-156)`, `_call_engine_hook(L159-166)`, `_positive_int(L169-171)`, `_review_should_defer(L174-177)`, `_review_queue_key(L180-181)`, `_notify_context_engine_session_end(L184-189)`, `_pool_may_recover_from_rate_limit(L192-199)`, `_StreamErrorEvent(L202-213)`, `AIAgent(L216-1459)`, `_print_tool_listing(L1481-1518)`, `_parse_toolset_arg(L1521-1527)`, `_save_sample_trajectory(L1530-1544)`, `main(L1547-1622)` |
| [hermes_constants.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_constants.py) | 1,626 | Stdlib-only shared constants, profile-aware `HERMES_HOME` resolution, tombstones, dir security, scratch env, reasoning/routing config, WSL/container helpers | `set_hermes_home_override(L30-47)`, `reset_hermes_home_override(L50-52)`, `get_hermes_home_override(L55-63)`, `account_default_hermes_home(L97-110)`, `hermes_root_for_environment(L127-155)`, `sudo_invoker_default_home(L158-174)`, `get_hermes_home(L208-215)`, `hermes_home_key(L226-249)`, `get_process_hermes_home(L257-266)`, `pin_process_hermes_home(L273-289)`, `get_default_hermes_root(L316-328)`, `named_profile_home(L359-372)`, `profile_name_for_home(L375-398)`, `mkdir_under_hermes_home(L495-520)`, `find_node_executable(L633-671)`, `get_real_home(L804-824)`, `get_subprocess_home(L843-866)`, `apply_secure_dir_policy(L1031-1072)`, `ensure_private_store(L1075-1095)`, `get_scratch_dir(L1098-1125)`, `apply_scratch_tmp_env(L1171-1195)`, `parse_reasoning_effort(L1212-1236)`, `resolve_reasoning_config(L1324-1347)`, `apply_ipv4_preference(L1420-1443)`, `openrouter_variant_base(L1467-1488)`, `project_venv_dir(L1501-1531)`, `normalize_scope(L1608-1625)` |
| [hermes_bootstrap.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_bootstrap.py) | 627 | First-import process bootstrap: Happy Eyeballs TCP connect, Windows UTF-8/VT, glibc `environ` patch, `sys.path` hardening, torn-update repair, PM activation | `_interleave_addrinfos(L33-45)`, `_happy_eyeballs_create_connection(L55-146)`, `_patch_urllib3_create_connection(L149-163)`, `_Urllib3ConnectionPatcher(L166-190)`, `install_happy_eyeballs_socket_connect(L193-224)`, `apply_windows_utf8_bootstrap(L227-253)`, `enable_windows_vt(L259-294)`, `suppress_platform_ver_console(L297-321)`, `install_never_free_environ(L336-431)`, `harden_import_path(L434-452)`, `export_scratch_tmp_env(L455-467)`, `_settle_interrupted_update(L510-540)`, `_pin_launcher_home(L551-559)`, `RelaunchExit(L575-578)` |
| [hermes_logging.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_logging.py) | 1,077 | Async `QueueListener`-driven rotating/redacting logging with per-profile routing and Windows `portalocker`/CLH safety | `_portalocker_probe(L38-72)`, `_line_buffer_piped_stdout(L116-144)`, `_safe_stderr(L147-163)`, `_RedactingStdio(L166-179)`, `redact_detached_stdio(L182-187)`, `set_session_context(L253-255)`, `_install_session_record_factory(L263-287)`, `DisplayNameFormatter(L311-315)`, `_ComponentFilter(L318-326)`, `setup_logging(L381-459)`, `setup_verbose_logging(L462-480)`, `_ManagedRotatingFileHandler(L491-642)`, `_ProfileRoutingFileHandler(L670-813)`, `_NonFormattingQueueHandler(L833-843)`, `flush_log_queue(L891-903)`, `drain_log_queue(L906-917)`, `release_profile_log_handlers(L920-946)`, `enable_profile_log_routing(L949-996)` |
| [hermes_startup_watchdog.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_startup_watchdog.py) | 513 | Stdlib-only pre-event-loop gateway deadlock watchdog (`OOF-298`) with progress leases, CPU fallback, forensics dump, and hard-exit escort | `get_startup_watchdog_dump_path(L107-110)`, `startup_watchdog_disabled(L113-115)`, `resolve_startup_watchdog_timeout(L118-133)`, `StartupWatchdogHandle(L177-421)`, `arm_startup_watchdog(L424-453)`, `disarm_startup_watchdog(L456-471)`, `kick_startup_watchdog(L485-491)`, `report_startup_progress(L494-503)` |
| [hermes_dir_acl.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_dir_acl.py) | 485 | Elevated-Windows DACL grant & reparse-point-safe directory creation so unelevated runs remain unblocked | `ReparsePointRefused(L57-58)`, `is_reparse_point(L61-71)`, `process_elevation(L77-83)`, `process_elevation_type(L86-90)`, `process_is_elevated(L129-133)`, `_grant_with_pywin32(L142-187)`, `_grant_with_icacls(L200-227)`, `grant_user_access(L290-325)`, `iter_tree_without_reparse_points(L328-353)`, `grant_tree_user_access(L356-378)`, `make_user_dir(L422-452)`, `repair_user_dir(L455-460)`, `unusable_dir_remedy(L480-485)` |
| [hermes_scope.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_scope.py) | 326 | Immutable `ContextVar` stack for tenant/agent/actor/owner/fence runtime scope | `Principal(L38-45)`, `System(L49-56)`, `Group(L60-68)`, `Fence(L85-95)`, `Scope(L99-149)`, `TurnScope(L153-171)`, `ScopeSwitchRefused(L174-181)`, `BoundSecrets(L184-189)`, `ScopeState(L193-203)`, `current_state(L232-234)`, `current_scope(L237-239)`, `StateToken(L242-259)`, `_fold(L262-281)`, `push_state(L284-291)`, `pop_state(L298-326)` |
| [hermes_time.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_time.py) | 170 | Profile-cached IANA `ZoneInfo` clock, suspend-aware `deadline_clock`, surrogate-safe `strftime` | `deadline_clock(L44-52)`, `_repair_surrogates(L55-69)`, `safe_strftime(L72-84)`, `_env_timezone(L87-95)`, `_resolve_timezone_name(L103-127)`, `get_timezone(L150-152)`, `get_timezone_name(L155-158)`, `reset_cache(L161-164)`, `now(L167-170)` |
| [hermes_yaml.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_yaml.py) | 138 | YAML 1.1 `ruamel.yaml` policy with cycle-unlinking `_release_loader` and pure-Python fallback | `_Yaml11Resolver(L16-20)`, `_release_loader(L38-56)`, `_load(L59-65)`, `safe_load(L68-78)`, `safe_dump(L95-118)`, `roundtrip_yaml(L129-138)` |
| [process_identity.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/process_identity.py) | 172 | Linux PID namespace (`pidns=<inode>`) qualification and conservative dead-holder probing for locks/leases | `LocalPidNamespace(L44-54)`, `pid_namespace_id(L88-92)`, `holder_namespace_token(L95-101)`, `holder_pid_checkable(L123-131)`, `persistent_record_pidns_checkable(L134-142)`, `holder_process_is_dead(L145-172)` |
| [registration_lifecycle.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/registration_lifecycle.py) | 95 | Generation-tracked ownership leases for replaceable runtime registrations | `same_registration(L16-20)`, `ReplacementLease(L24-37)`, `ReplacementCoordinator(L40-92)`, `replacement_coordinator(L95)` |
| [lineage_adoption.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/lineage_adoption.py) | 93 | Cross-profile stranded session lineage import + divergence-guarded donor retirement | `_row_count(L18-19)`, `_import_entry(L22-23)`, `_result_dict(L26-32)`, `adopt_session_lineage(L35-71)`, `_retire_donor_segment(L74-93)` |
| [batch_runner.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/batch_runner.py) | 1,028 | Multiprocessing JSONL batch dataset runner with content-based resume, stats aggregation, and ShareGPT export | `_tool_call_succeeded(L106-122)`, `_extract_tool_stats(L125-143)`, `_extract_reasoning_stats(L153-163)`, `_prepare_container_image(L179-232)`, `_process_single_prompt(L235-306)`, `_process_batch_worker(L317-396)`, `BatchRunner(L431-867)`, `main(L875-1024)` |
| [session_keys.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/session_keys.py) | 15 | Extracts profile namespace from `agent:<ns>:...` gateway session keys | `profile_from_session_key(L8-15)` |
| [session_rescue.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/session_rescue.py) | 23 | JSONL fallback rescue when `state.db` is replaced under a live process | `divert_session_transcript_jsonl(L10-23)` |
| [session_retention.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/session_retention.py) | 274 | Post-commit delete/prune/archive hooks, retired spillover/media GC, startup auto-archive & auto-prune/VACUUM | `emit_session_deleted(L28-58)`, `remove_session_files(L61-64)`, `collect_retired_spillover(L67-88)`, `collect_retired_media(L91-100)`, `after_sessions_removed(L103-109)`, `archive_sessions(L112-120)`, `run_auto_archive(L123-153)`, `run_auto_prune_and_vacuum(L164-274)` |
| [toolsets.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/toolsets.py) | 34 | Generated module forwarding shim to `tools.toolsets` (with `hermes_bootstrap` fallback on `__main__`/`-m`) | `_forward(L9-17)` |
| [model_tools.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/model_tools.py) | 20 | Compatibility re-export shim to `tools.{arg_coercion,calls,context,results,schemas,toolsets}` (until v0.27.0) | Re-exports `coerce_tool_args`, `handle_function_call`, `get_tool_definitions`, etc. (`L10-20`) |
| `cli.py` | 1,820 | Interactive terminal UI (`prompt_toolkit`), REPL, slash dispatch, worktree cleanup | `_VoiceInputMessage(L817-831)`, `_SeededQueryMessage(L834-847)`, `_ChatTurn(L862-879)`, `HermesCLI(L886-1541)`, `_run_cleanup(L471-500)` |
| `sqlite_support.py` | 1,073 | Shared SQLite WAL, macOS `synchronous=FULL` / checkpoint barriers, journal mode helpers | `WalUnsupportedError(L198-202)`, `_apply_wal_size_limit(L94-101)`, `resolve_journal_mode(L165-175)` |
| `trajectory_compressor.py` | 868 | Post-hoc trajectory compressor targeting token budgets | `CompressionConfig(L107-150)`, `TrajectoryMetrics(L154-179)`, `AggregateMetrics(L187-244)`, `TrajectoryCompressor(L282-736)` |
| `hermes_state.py` | 655 | Deprecated plugin compatibility facade over `persistence` (removed in v0.27.0) | `_SessionDB(L196-540)`, `_AsyncSessionDB(L556-569)` |
| `hermes_constants_scratch.py` | 548 | Idle subtree detection, process/git-worktree reaping for scratch pruning | `_PruneLogHandler(L40-48)`, `subtree_touch_state(L107-114)`, `lineage_with_start_times(L203-219)` |
| [persistence_assembly.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/persistence_assembly.py) | 377 | Single application entry point to `persistence/` (`Persistence` lazy handle, shared writer cache, reader/admin doors) | `Persistence(L69-114)`, `profile_scope(L117-135)`, `open_persistence(L221-240)`, `open_persistence_reader(L244-276)`, `open_store_admin(L288-305)`, `live_stores(L345-362)` |
| `storage_user_copy.py` | 195 | User-facing copy for unavailable/unwritable session storage diagnostics | `StorageFailure(L21-25)`, `describe_storage_failure(L118-128)`, `format_session_db_unavailable(L163-195)` |
| `hermes_constants_scratch_stuck.py` | 192 | Tracks unremovable scratch entries across prune passes without spamming failures | `load_skips(L121-138)`, `rmtree_collecting_permission_errors(L141-157)`, `record(L172-187)` |
| [storage_errors.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/storage_errors.py) | 187 | Typed + SQLite result-code + text error classification (`locked`, `disk`, `fts_index`, `corrupt`, etc.) | `is_malformed_db_error(L32-37)`, `is_sqlite_lock_error(L52-59)`, `is_lock_contention(L69-76)`, `is_disk_full_error(L88-97)`, `is_fts_scoped_corruption_error(L117-137)`, `classify_persistence_error(L154-187)` |
| `hermes_state_loop_guard.py` | 143 | Debug guard detecting synchronous `SessionDB` calls on an active `asyncio` event loop thread | `LoopSessionDBCall(L34-35)`, `install(L86-107)`, `uninstall(L110-118)`, `install_from_config(L132-143)` |
| [toolset_distributions.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/toolset_distributions.py) | 106 | Probabilistic toolset sampling distributions (`DISTRIBUTIONS`, `"browser+search"` compound rolls) for `batch_runner` | `DISTRIBUTIONS(L18-46)`, `get_distribution(L49-51)`, `sample_toolsets_from_distribution(L67-93)`, `print_distribution_info(L96-106)` |
| [setup.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/setup.py) | 99 | Blocks `bdist_wheel` / `sdist` outside `HERMES_NIX_BUILD=1`; dynamically lists root `.py` modules | `_GuardedSdist(L49-53)`, `_root_py_modules(L87-96)` |
| [hermes_constants_scratch_detach.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_constants_scratch_detach.py) | 69 | Spawns isolated `python -I` detached child to prune `cache/scratch` asynchronously | `spawn_prune(L27-46)`, `_encode_lineage(L49-51)`, `run(L54-69)` |
| [hermes_state_registry.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_state_registry.py) | 37 | Deprecated compatibility wrapper (`acquire`/`release`/`release_or_close`) over `hermes_state` (removed v0.27.0) | `acquire(L14-24)`, `release(L27-32)`, `release_or_close(L35-37)` |
| [storage_limits.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/storage_limits.py) | 24 | Reads `sessions.max_resume_messages` and `sessions.max_export_messages` (default `_MAX_SAFE_MESSAGES = 20_000`) | `_configured_transcript_limit(L6-16)`, `resolved_max_resume_messages(L19-20)`, `resolved_max_export_messages(L23-24)` |
| [hermes_state_common.py](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_state_common.py) | 17 | Downgrade guard SQL marker (`# CREATE TABLE IF NOT EXISTS session_admissions`) + `TITLE_SOURCE_DERIVED` / `TITLE_SOURCE_LLM` | `TITLE_SOURCE_DERIVED = "derived"`, `TITLE_SOURCE_LLM = "llm"` (`L12-13`) |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 `run_agent.py` (1,627 LOC) & Immediate `agent/` Core Wiring

`run_agent.py` is the **public facade** for `AIAgent`. The turn loop itself lives in `agent/conversation_loop.py` (`1,994 LOC`), constructor wiring lives in `agent/agent_init.py` (`2,176 LOC`), and `AIAgent` inherits 14 focused mixin classes from `agent/`.

#### A. Module-Level Bootstrap & Top-Level Helpers (`L9-214`)

- **`L9-25` (Bootstrap & Interrupted-Update Recovery):**
  - `import hermes_bootstrap` runs first (catching `ModuleNotFoundError` *only* when `exc.name` is `hermes_bootstrap` or its prefix, so a broken import *inside* `hermes_bootstrap` still fails loudly rather than silently skipping PM environment activation).
  - If `"hermes_cli.main" not in sys.modules`, imports `hermes_cli._early_recovery` and runs `restore_interrupted_pull()` / `relaunch_after_restore()` so running `python run_agent.py` directly still repairs an interrupted `hermes update`.
- **`L44-55` (`_launch_cwd_for_session(source)`):** Returns `os.getcwd()` only when `source in CLI_FAMILY_SOURCES` and `TERMINAL_ENV` (default `"local"`) is `""` or `"local"`; returns `None` on `OSError` or non-local backends.
- **`L58-89` (`_gateway_origin_json(agent)`):** Serializes `{platform, chat_id, chat_name, chat_type, user_id, user_name, thread_id, [user_id_alt], [profile]}` to JSON if any of `_chat_id`, `_gateway_session_key`, or `_user_id` is set. Resolves `profile` via `hermes_cli.profiles.get_active_profile_name()` if `_profile_name` is unset, normalizing `"default"` to omitted.
- **`L92-102` (Dotenv Load & Timeouts):** Resolves `_hermes_home = get_hermes_home()` (note: read by `agent_init` via `_ra()._hermes_home`, though `_setup_logging` uses live `get_hermes_home()`) and calls `load_hermes_dotenv(hermes_home=_hermes_home, project_env=Path(project_root_str()) / '.env')`.
- **`L144-148` (Module Constants):** `_MAX_TOOL_WORKERS = 8` (`L144`); `_openrouter_prewarm_done = threading.Event()` (`L148`, prevents spawning one OpenRouter metadata thread per `AIAgent` in gateway).
- **`L151-199` (Lifecycle & Guard Helpers):**
  - `_quietly(fn, *args, **kwargs)` (`L151-156`): Executes teardown steps while swallowing `Exception`.
  - `_call_engine_hook(engine, hook, *args, **kwargs)` (`L159-166`): Invokes optional context-engine hooks (`on_session_end`, `on_session_reset`, `on_session_start`, `carry_over_new_session_context`), logging failures at `DEBUG`.
  - `_positive_int(value)` (`L169-171`): Rejects `bool` (`isinstance(True, int)` trap) and values `<= 0`.
  - `_review_should_defer(agent, task_cfg)` (`L174-177`) & `_review_queue_key(agent)` (`L180-181`): Defers background review to `agent.review_idle_queue.QUEUE` when `defer: auto` targets the managed local llama-server.
  - `_notify_context_engine_session_end(agent, messages)` (`L184-189`): Invokes `engine.on_session_end(agent.session_id or "", messages or [])` quietly.
  - `_pool_may_recover_from_rate_limit(pool)` (`L192-199`): Returns `True` only when `pool is not None and pool.has_available() and len(pool.entries()) > 1` (single-credential pools cannot rotate on 429 and fall through to `fallback_model`).
- **`L202-213` (`class _StreamErrorEvent(Exception)`):** Synthesizes an OpenAI-SDK-shaped exception (`.message`, `.code`, `.param`, `.status_code`, `.body = {"error": {...}}`) from a standalone Codex/Responses SSE `type=error` event.

#### B. `AIAgent` Mixin Composition (`run_agent.py` L216-220)

`AIAgent` inherits from **14 mixins** in exact MRO order:

| MRO Position | Mixin Class & Source | LOC | Primary Responsibilities & Key Methods |
|---:|---|---:|---|
| 1 | `ClientLifecycleMixin` (`agent/client_lifecycle.py`) | 1,276 | `_close_task_resources(L178-213)`, OpenAI/Anthropic client locking/retirement/drain (`_retire_shared_openai_client`, `_drain_transports_after_abandonment`), per-request client checkout/abort (`_checkout_request_slot`, `_abort_request_slot_client`), credential refresh (Codex, Nous, env, Vertex, Anthropic OAuth/401, MiniMax), `_swap_credential` |
| 2 | `StreamDeliveryMixin` (`agent/stream_delivery.py`) | 509 | `HandoffStreamHold`, single-writer token fencing (`_claim_stream_writer`, `_stream_writer_is_current`, `_stream_writer_superseded`), `_fire_stream_delta`, `_fire_reasoning_delta`, `_fire_tool_gen_started`, interim/Codex commentary deduplication (`_emit_interim_assistant_message`) |
| 3 | `StatusOutputMixin` (`agent/status_output.py`) | 288 | `_safe_print`, `_vprint`, `_emit_status_kind`, `_emit_warning`, `_emit_startup_warning` / `_replay_startup_warnings`, `_emit_notice` / `_emit_notice_clear`, retry/status buffering (`_buffer_retry_message`, `_flush_status_buffer`) |
| 4 | `ApiRequestHooksMixin` (`agent/api_request_hooks.py`) | 198 | Secret-sanitizing payload serialization (`_hook_jsonable`, `_sanitize_hook_payload`) and `pre_api_request`/`post_api_request`/error hooks (`_invoke_api_request_error_hook`) |
| 5 | `ApiErrorSummaryMixin` (`agent/api_error_summary.py`) | 271 | Entitlement failure detection (`_is_entitlement_failure`, `_decorate_xai_entitlement_error`), `_summarize_api_error`, `_mask_api_key_for_logs`, `_clean_error_message` |
| 6 | `InterruptControlMixin` (`agent/interrupt_control.py`) | 432 | `interrupt()`, `hard_interrupt()`, `clear_interrupt()`, `steer()`, `redirect()`, `_drain_pending_redirect()`, `_drain_pending_steer()`, `withdraw_steer()` |
| 7 | `TurnExplainersMixin` (`agent/turn_explainers.py`) | 276 | File mutation tracking & failure footers (`_record_file_mutation_result`, `_format_file_mutation_failure_footer`), `_format_turn_completion_explanation` |
| 8 | `ActivityTrackingMixin` (`agent/activity_tracking.py`) | 154 | Liveness timestamp & description tracking (`_touch_activity`, `_persist_session_activity_if_due`, `_reset_activity_labels_after_turn`) |
| 9 | `RateLimitCreditsMixin` (`agent/rate_limit_credits.py`) | 262 | Parses `x-ratelimit-*`, `x-nous-credits-*`, and `X-OpenRouter-Cache-Status` headers; latches threshold notices (`_capture_rate_limits`, `_capture_credits`, `_emit_credits_notices`, `_check_openrouter_cache_status`) |
| 10 | `SessionPersistenceMixin` (`agent/session_persistence.py`) | 614 | `_apply_persist_user_message_override`, `_persist_session`, `_drop_trailing_empty_response_scaffolding`, `_flush_messages_to_session_db`, `_save_trajectory` |
| 11 | `CompressionFacadeMixin` (`agent/compression_facade.py`) | 334 | `_compress_context` delegating to built-in `ContextCompressor` or plugin `ContextEngine` with `_CommitFenceRegistration` |
| 12 | `TurnFacadeMixin` (`agent/turn_facade.py`) | 250 | Public `run_conversation()` (`L41-244`) & `chat()` (`L246-248`); acquires durable turn lease (`admit_durable_turn_lease`), `relay_runtime.SESSION_COORDINATOR` conversation/turn scopes, accounting/portal scopes, cancels any active background review, invokes `agent.conversation_loop.run_conversation` |
| 13 | `VisionMessagePrepMixin` (`agent/vision_message_prep.py`) | 329 | Vision support checks (`_model_supports_vision`), data-URL materialization, non-vision image-to-text auxiliary fallback (`_describe_image_for_anthropic_fallback`, `_prepare_messages_for_non_vision_model`), tool-result image stripping |
| 14 | `ReasoningParamsMixin` (`agent/reasoning_params.py`) | 269 | Reasoning extra-body probing (`_supports_reasoning_extra_body`, `_endpoint_reasoning_payload`), assistant message construction (`_build_assistant_message`), Kimi/DeepSeek/MiMo tool-call reasoning preservation & strict sanitization (`_sanitize_tool_calls_for_strict_api`) |

#### C. All `AIAgent.__init__` Constructor Parameters & `init_agent` Pipeline (`run_agent.py` L238-295, `agent/agent_init.py` L2019-2174)

`AIAgent.__init__` (`L238-283`) accepts **76 keyword/positional parameters** (including `self`; `74` forwarded to `agent.agent_init.init_agent` after stripping `self` and deprecated `tool_delay`). If `tool_delay is not None`, it emits a `DeprecationWarning` (`L289-291`). If `session_db is None and persistence is not None and not persistence.read_only`, it sets `init_kwargs["session_db"] = persistence` (`L286-288`). Before calling `init_agent(self, **init_kwargs)`, it executes `require_home_runs_here()` (`L294`) to refuse instantiating an agent locally for a profile managed elsewhere by a plugin.

**Complete Parameter Catalog (`run_agent.py` L239-283 & `agent/agent_init_params.py` L4-33):**

1. **Provider, Transport & Model (`9` params):**
   - `base_url: str | None = None`, `api_key: str | None = None`, `provider: str | None = None`, `api_mode: str | None = None` (`"chat_completions"`, `"codex_responses"`, `"anthropic_messages"`, `"bedrock_converse"`, `"codex_app_server"`, or plugin-registered modes), `acp_command: str | None = None`, `acp_args: list[str] | None = None`, `command: str | None = None` (alias for `acp_command`), `args: list[str] | None = None` (alias for `acp_args`), `model: str = ""`, `requested_provider: str | None = None`.
2. **Loop, Toolsets & Logging (`9` params):**
   - `max_iterations: int = sys.maxsize`, `tool_delay: float | None = None` (deprecated, ignored), `enabled_toolsets: list[str] | None = None`, `disabled_toolsets: list[str] | None = None`, `save_trajectories: bool = False`, `verbose_logging: bool = False`, `quiet_mode: bool = False`, `tool_progress_mode: str = "all"`, `ephemeral_system_prompt: str | None = None`, `log_prefix_chars: int = 100`, `log_prefix: str = ""`.
3. **OpenRouter Routing (`7` params):**
   - `providers_allowed: list[str] | None = None`, `providers_ignored: list[str] | None = None`, `providers_order: list[str] | None = None`, `provider_sort: str | None = None`, `provider_require_parameters: bool = False`, `provider_data_collection: str | None = None`, `openrouter_min_coding_score: Optional[float] = None`.
4. **Callbacks (`23` params — all in `_CALLBACK_PARAMS`):**
   - `tool_progress_callback`, `tool_start_callback`, `tool_complete_callback`, `tool_result_metadata_callback`, `thinking_callback`, `reasoning_callback`, `clarify_callback`, `read_terminal_callback`, `read_preview_callback`, `drive_preview_callback`, `read_window_below_callback`, `connection_callback`, `tour_callback`, `theme_callback`, `setup_beat_callback`, `step_callback`, `stream_delta_callback`, `interim_assistant_callback`, `tool_gen_callback`, `status_callback`, `notice_callback`, `notice_clear_callback`, `event_callback`, `reaction_callback`.
5. **Generation & Request Overrides (`5` params):**
   - `max_tokens: int | None = None`, `reasoning_config: dict[str, Any] | None = None`, `service_tier: str | None = None`, `request_overrides: dict[str, Any] | None = None`, `prefill_messages: list[dict[str, Any]] | None = None`.
6. **Platform & Gateway Identity (`9` params — 8 in `_GATEWAY_IDENTITY_PARAMS` stored as `_<name>`, plus `platform`):**
   - `platform: str | None = None`, `user_id`, `user_id_alt`, `user_name`, `chat_id`, `chat_name`, `chat_type`, `thread_id`, `gateway_session_key`.
7. **Prompt, Memory & Isolation (`6` params):**
   - `skip_context_files: bool = False`, `load_soul_identity: bool = False`, `skip_memory: bool = False`, `skip_background_review: bool = False`, `side_agent: bool = False`, `memory_manager=None`, `memory_agent_context: str | None = None`.
8. **Session, Budgets, Checkpoints & Runtime Capabilities (`13` params):**
   - `session_id: str | None = None`, `session_db=None`, `persistence=None`, `parent_session_id: str | None = None`, `iteration_budget: IterationBudget = None`, `run_budget_seconds: Optional[float] = None`, `fallback_model: dict[str, Any] | None = None`, `credential_pool=None`, `checkpoints_enabled: bool = False`, `checkpoint_max_snapshots: int = 20`, `checkpoint_max_total_size_mb: int = 500`, `checkpoint_max_file_size_mb: int = 10`, `pass_session_id: bool = False`, `capabilities: dict[str, bool] | None = None`, `cwd: str | None = None`.

**`init_agent` Ordered Initialization Sequence (`agent/agent_init.py` L2059-2174):**
1. If `safe_worker_enabled()` is True, forces `skip_context_files = skip_memory = skip_background_review = True`, `load_soul_identity = False`, `prefill_messages = []`, `fallback_model = {}` (`L2061-2065`).
2. `_install_safe_stdio()` (`L2066`), binds `_PASSTHROUGH_PARAMS` verbatim, `_GATEWAY_IDENTITY_PARAMS` as `_<name>`, `session_cwd`, `iteration_budget`, `base_url` (normalizing `is_actual_route`), `provider`, `requested_provider`, `capabilities`, `_credential_pool`, `acp_command`/`acp_args`.
3. `_resolve_api_mode` (`L277-325`): ordered ladder (`is_actual_route` → explicit `_EXPLICIT_API_MODES` / registered transports → `openai-codex`/`xai`/`xai-oauth` → `chatgpt.com/backend-api/codex` → `api.x.ai` → `anthropic` / `api.anthropic.com` / `/anthropic` suffix → `bedrock` / `bedrock-runtime.*.amazonaws.com` → `nous` dual-wire → `host_mandated_api_mode` e.g. `api.meta.ai` → `"chat_completions"`).
4. `_finalize_routing` (`L328-410`): validates `credential_pool`, warms transport cache, starts `nous_auth_keepalive` if `provider == "nous"`, normalizes/pins model, auto-upgrades GPT-5.x / direct OpenAI URLs to `codex_responses` (excluding Azure OpenAI, ACP, external-process providers, and `is_actual_route`), and spawns one-shot `openrouter-prewarm` thread.
5. Binds `_CALLBACK_PARAMS`, `_CONTROL_STATE` (`L420-456` — locks, events, `ToolCallGuardrailController`, `_active_children`), `_setup_logging(agent)` (`L611-623` — calling `setup_logging(hermes_home=get_hermes_home())` with the live active home), `_init_prompt_cache_config(agent)` (`L559-599`), `_init_turn_state(agent, run_budget_seconds)` (`L602-608`), `_STREAM_STATE` (`L532-556`), `_build_client` (`L905-920`), `_init_fallback_chain`, `_load_tools` (`L972-1038`), `_init_session_state` (`L1041-1076`), config load (`load_config_readonly()`), `_apply_display_config`, `_init_memory`, `_apply_agent_section`, `_parse_compression_config`, `_resolve_context_length`, `_build_context_engine`, `_configure_ollama_num_ctx`, `_enforce_minimum_context` (64K minimum floor, `MINIMUM_CONTEXT_LENGTH`), `_warn_nonagentic_hermes_model`, `_inject_context_engine_tools`, `_init_usage_state` (`L1980-2016`), `_clamp_compressor_to_ollama_num_ctx`, `_emit_compression_summary`, and `_snapshot_primary_runtime`.

#### D. `AIAgent` Methods Line-by-Line (`run_agent.py` L228-1459)

- **`L228-236` (`base_url` property/setter):** Updates `self._base_url`, `self._base_url_lower`, and `self._base_url_hostname` (`base_url_hostname(value)`) atomically so URL checks never read stale hostnames.
- **`L297-316` (`_get_session_db_for_recall`):** Returns `None` if `_persist_disabled` or `not host_feature_enabled("session_recall")`; lazily opens `open_persistence(profile_scope(), eager=True)` and sets `_owns_session_db = True` so `close()` releases it.
- **`L318-374` (`_session_row_model_config`, `_ensure_db_session`):** Lazily creates the session DB row on first turn (merging live `/yolo` via `with_session_yolo`), capturing `profile_name` explicitly (even `"default"` — `NULL` rows were invisible to sidebar scope filters, `#99222`), `cwd = _launch_cwd_for_session(source)`, and `origin_json = _gateway_origin_json(self)`. If `_session_db_reserved` is `True`, patches `model_config` onto the reserved child row. Transient errors leave `_session_db_created = False` to retry next turn.
- **`L376-464` (`_transition_context_engine_session`, `reset_session_state`):**
  - `_transition_context_engine_session` drives optional context engine hooks in strict order: `on_session_end(old_session_id, previous_messages)` → `on_session_reset()` → `on_session_start(target_session_id, ...)` → `carry_over_new_session_context(old, new)`.
  - `reset_session_state` acquires `session_totals_lock(self)` (guarding against in-flight prompt-cache keep-alive threads), resets prompt cache state and all 10 token/call counters, increments `_session_reset_epoch`, clears `_usage_anchor`, `_turn_base_usage_anchor`, `_frozen_workspace_snapshot`, `_user_turn_count`, `_compaction_prompt_drift_logged`, `_turn_author`, `_provider_hook_failures`, `_is_user_initiated_turn`, transitions the context engine, and rebinds `bind_session_state` if `target_session_id != engine._session_id`.
- **`L466-549` (LM Studio, Model Switch, Codex Replay, Aux Failure):**
  - `_effective_lmstudio_context_length` (`L467-477`) takes `min(runtime, explicit)` unless load was rejected/unverified (`L480-484`).
  - `_ensure_lmstudio_runtime_loaded` (`L486-499`) skips preload when `lmstudio_load_mode == "jit"`.
  - `_disable_codex_reasoning_replay` (`L503-519`) strips `codex_reasoning_items` from assistant messages on HTTP 400 `invalid_encrypted_content`.
  - `_emit_auxiliary_failure` (`L533-542`) summarizes error (max 220 chars) via `self._emit_warning(...)`.
- **`L554-710` (Timeouts, Codex Hang Hint, Responses Auto-Upgrade, Output Cap):**
  - `_resolved_api_call_timeout` (`L569-573`): `get_provider_request_timeout` > `HERMES_API_TIMEOUT` > `1800.0`s.
  - `_resolved_api_call_stale_timeout_base` (`L575-594`): `get_provider_stale_timeout` > `HERMES_API_CALL_STALE_TIMEOUT` > `get_reasoning_stale_timeout_floor` > `(90.0, True)`.
  - `_compute_non_stream_stale_timeout` (`L596-621`): Scales implicit timeout by context tokens (`> 100_000` → `240.0`, `> 50_000` → `150.0`), Codex high-effort floor, `output_budget_stale_multiplier`, and `cap_to_run_budget`. Explicit timeouts never yield to the run-budget cap (`_stale_timeout_is_explicit`, `L623-627`).
  - `_codex_silent_hang_hint` (`L629-651`): Detects `gpt-5.5` family on `chatgpt.com/backend-api/codex` and emits actionable retirement/model-switch guidance.
  - `_model_requires_responses_api` (`L667-670`) & `_provider_model_requires_responses_api` (`L673-695`): Upgrades `gpt-5*` unless `nous`, `custom`, actual route, external-process ACP, or profile overrides.
  - `_max_tokens_param` (`L697-709`): Returns `max_completion_tokens` for direct OpenAI, Azure OpenAI, declared routes, or `model_forces_max_completion_tokens`, else `max_tokens`.
- **`L728-784` (Reasoning-Only & Ollama GLM Truncation Heuristics):**
  - `_has_content_after_think_block` (`L728-730`), `_has_natural_response_ending` (`L735-742`).
  - `_is_ollama_glm_backend` (`L744-767`) & `_should_treat_stop_as_truncated` (`L769-783`): Rewrites `finish_reason='stop'` to truncated on local Ollama/Zai GLM backends (explicitly excluding `ollama.com` and `:cloud` models) when visible post-think text after a tool turn is `>= 20` chars with whitespace and lacks natural closing punctuation/emoji.
- **`L793-890` (Background Memory/Skill Review & Bounded Requeue):**
  - `_spawn_background_review` (`L793-827`): Gates on `host_feature_enabled("background_review")`, skips automatic forks on subagents (`_delegate_depth > 0`), checks `load_background_review_settings()`, structurally clones `messages_snapshot` via `_clone_background_review_messages`, and either enqueues on `review_idle_queue.QUEUE` (when `_review_should_defer`) or calls `_spawn_background_review_now`.
  - `_spawn_background_review_now` (`L829-867`): Runs `prepare_background_review_run(self)` and launches a daemon `threading.Thread` (`name="bg-review"`) wrapped with `propagate_context_to_thread` so profile scope survives into the worker.
  - `_maybe_requeue_preempted_review` (`L871-890`): Requeues automatic reviews cancelled by a live turn up to `_REVIEW_REQUEUE_MAX_ATTEMPTS = 3` (`L869`).
- **`L895-963` (Activity Snapshot, Memory Shutdown & Turn Sync):**
  - `get_activity_summary` (`L895-909`): Returns snapshot dict with `current_tool`, `api_call_count`, `max_iterations`, `budget_used`, `budget_max`.
  - `shutdown_memory_provider` (`L911-923`): Idempotent via `_memory_provider_shutdown`; calls `_memory_manager.claim_teardown(session_end=True)` → `on_session_end` → `shutdown_all()` → `_notify_context_engine_session_end`.
  - `commit_memory_session` (`L925-930`): Flushes extraction on `/new` or compression rotation without shutting down providers.
  - `_sync_external_memory_for_turn` (`L932-963`): Skips interrupted turns (`#15218`); flattens multimodal parts and invokes `sync_all` + `queue_prefetch_all` (unless `is_trivial_prompt`).
- **`L965-1090` (`release_clients()` vs `close()` Cleanup Lifecycle):**
  - `release_clients()` (`L965-982`): Soft-eviction for gateway session cache — calls `_close_active_children(soft=True)`, cancels prompt cache warming, **retires** (does not hard-close) the shared OpenAI/httpx client (`_retire_shared_openai_client`, preventing cross-thread FD recycling races into SQLite, `#70773`), closes cached per-request clients, closes Codex app-server child (`_close_codex_session`), calls `_memory_manager.release_soft`, and releases prepared compaction (`prepared_compaction.release_for_agent`). Keeps processes, sandbox VM, browser, and computer-use alive.
  - `close()` (`L984-1015`): Full idempotent teardown:
    1. `shutdown_memory_provider(session_messages)`
    2. `cancel_prompt_cache_warming(self, "agent_close")`
    3. `_close_task_resources(session_id)` (`agent/client_lifecycle.py` L178-213: kills non-persisted processes in `process_registry` matching `_process_owner_task_ids`, calls `cleanup_vm(task_id)`, `cleanup_browser(task_id)`, `release_computer_use_session(task_id)`, and `clear_file_ops_cache`)
    4. `_close_active_children(soft=False)` (`L1019-1034`)
    5. `prepared_compaction.release_for_agent(self)`
    6. `_drop_shared_client` with hard `_close_openai_client(..., reason="agent_close", shared=True)` (`L1036-1046`)
    7. `_close_request_clients("agent_close")` (`L1048-1051`)
    8. `_close_codex_session()` (`L1053-1059` — clears `_codex_session` before calling `.close()`)
    9. Frees `_session_messages = []`, `_db_flush_scan_prefix = None`, `_streamed_assistant_text_parts = []`, and calls `forget_message_token_memo(...)` (`L1001-1011`)
    10. `_trim_process_memory()` (`L1062-1066` — `note_agent_closed()` + `trim_memory(force=True, collect=False)`)
    11. `close_context_engine_session_db(self)` (`L1013-1014`)
    12. `_finalize_owned_session_row()` (`L1068-1090` — ends session with `"agent_close"` if `_end_session_on_close`, clears `_owns_session_db` first, closes `session_db` and `persistence`).
- **`L1092-1291` (Todo Hydration, Message Shape & Tool Call Sanitization):**
  - `_hydrate_todo_store` (`L1092-1109`) + `_latest_todo_response` + `_tool_response_matches_todo_call` + `_assistant_has_todo_tool_call` (`L1111-1158`): Walks history backward for a size-bounded (`MAX_TODO_RESULT_CHARS`) JSON `{"todos": [...]}` tool message **strictly paired** with a prior assistant Todo-tool call (`GHSA-5g4g-6jrg-mw3g` defense against forged bare `role: tool` rows), restoring only when `history_revision > current_revision`, then calls `_set_interrupt(False)`.
  - `_is_thinking_only_assistant` (`L1181-1215`) & `_content_has_real_payload` (`L1217-1236`): Detects thinking-only assistant turns (preserving native compaction checkpoints `#82108`) so they are omitted from API payloads while retained in the transcript.
  - `_cap_delegate_task_calls` (`L1240-1258`): Enforces `max_concurrent_children` per turn.
  - `_deduplicate_tool_calls` (`L1260-1277`): Deduplicates `(tool_name, canonical_json_args)` in one turn (first wins).
- **`L1308-1459` (Guardrails, Segmented Tool Execution & Lineage):**
  - `_append_guardrail_observation` (`L1325-1355`): Runs `self._tool_guardrails.after_call(...)` and (if `agent.stall_guards` is enabled) `self._tool_guardrails.observe_call(...)` on the raw result, optionally replacing repeated identical-output plain strings with a short stub (`result_stub`), appending guidance (`warn`/`halt`) or stall notes, and latching `_tool_guardrail_halt_decision`.
  - `_execute_tool_calls` (`L1365-1399`): Sets `_executing_tools = True`, binds `scoped_connection_surface(agent_connection_surface(self))`, runs sequential for `<= 1` call, or uses `_plan_tool_batch_segments(tool_calls, execution_cwd=exec_cwd)` to split parallel-safe batches from sequential barriers (`execute_tool_calls_segmented`). After normal completion, if `_trim_after_tool_batch` was flagged (by a `>= 1 MB` spilled result), resets the flag and calls `trim_memory(reason="large tool result")`.
  - `_dispatch_delegate_task` (`L1401-1416`): Strips hidden task fields and forces `background=not (getattr(self, "_delegate_depth", 0) > 0)` (top-level model delegations run asynchronously; nested orchestrator subagents run synchronously).
  - `_conversation_root_id` (`L1438-1459`): Walks compression lineage (`store.lineage.conversation_root` / `db.get_conversation_root`) starting from `_parent_session_id or sid` for Portal usage attribution.
- **`L1462-1627` (Standalone CLI Runner):** `_BASIC_TOOLSETS` (`L1462`), `_COMPOSITE_TOOLSETS` (`L1463`), `_print_tool_listing` (`L1481-1518`), `_save_sample_trajectory` (`L1530-1544`), `main` (`L1547-1622` — installs OS `truststore` before building `AIAgent`), and `_legacy_cli_main` entry (`L1624-1627`).

---

### 3.2 `hermes_bootstrap.py` (627 LOC) — Process Bootstrap & Invariants

`hermes_bootstrap.py` MUST be stdlib-only above `L546` (`hermes_agent.compat`) because entry points import it *before* `harden_import_path()` or `pm` activation runs.

| Line Range | Component / Function | Exact Behavior & Invariants |
|---|---|---|
| `L27-30` | Module state | `_IS_WINDOWS = sys.platform == "win32"`, `_bootstrap_applied = False`, `_HAPPY_EYEBALLS_DELAY_SECONDS = 0.25`, `_URLLIB3_CONNECTION_MODULE = "urllib3.util.connection"`. |
| `L33-146` | `_interleave_addrinfos`, `_happy_eyeballs_create_connection` | RFC 8305 TCP connect racer: round-robins address families (`AF_INET6`, `AF_INET`, deduplicated), launches staggered non-blocking `connect_ex` sockets every `0.25s` using `selectors.DefaultSelector`, sets `TCP_NODELAY = 1` on the winner, and closes all losing sockets in `finally`. Avoids multi-second serial stalls on blackholed IPv6 `AAAA` records (`#114265`). |
| `L149-224` | `_patch_urllib3_create_connection`, `_Urllib3ConnectionPatcher`, `install_happy_eyeballs_socket_connect` | Replaces `socket.create_connection` with `_socket_racer` (idempotent via `_hermes_happy_eyeballs = True`). Patches `urllib3.util.connection.create_connection` immediately if loaded, or inserts a one-shot `MetaPathFinder`/`Loader` into `sys.meta_path[0]` to avoid paying ~50ms eager `urllib3` import cost on CLI startup. |
| `L227-253` | `apply_windows_utf8_bootstrap` | Windows-only, once per process (`_bootstrap_applied`): `os.environ.setdefault("PYTHONUTF8", "1")` and `PYTHONIOENCODING="utf-8"`, then reconfigures `sys.stdout`, `sys.stderr`, `sys.stdin` to `encoding="utf-8", errors="replace"`. |
| `L256-294` | `enable_windows_vt` | Calls Win32 `GetConsoleMode` / `SetConsoleMode` with `_ENABLE_VIRTUAL_TERMINAL_PROCESSING = 0x0004` via `ctypes.WinDLL("kernel32")` + `msvcrt.get_osfhandle`; falls back to `NO_COLOR="1"` if pre-Win10 refuses VT. |
| `L297-321` | `suppress_platform_ver_console` | Stubs `platform._syscmd_ver` on Windows to return inputs directly, preventing `cmd /c ver` console flashes and OEM decode crashes in windowless/OpenAI-SDK callers (`#69413`). |
| `L324-431` | `_glibc_frees_environ`, `install_never_free_environ` | Detects Linux `glibc < 2.41` via `os.confstr("CS_GNU_LIBC_VERSION")`. Replaces `os.putenv` and `os.unsetenv` using `ctypes` over `libc` `environ` + `getenv`, guarded by `_thread.RLock()` and `os.register_at_fork(before=..., after_in_parent=..., after_in_child=...)`. Caches `b"NAME=value"` buffers in `lines` and never frees old `environ` pointer arrays (`arrays`), eliminating `SIGSEGV` when background threads (`getaddrinfo`, OpenSSL) walk `environ` concurrently with `os.environ` writes. |
| `L434-452` | `harden_import_path` | Strips `""` and `"."` from `sys.path` and relocates Hermes root (`src_root` or module dir) to `sys.path[0]`, preventing a project's local `utils/` or `proxy/` from shadowing Hermes modules. |
| `L455-467` | `export_scratch_tmp_env` | Best-effort delegation to `hermes_constants.export_scratch_tmp_env()`. |
| `L474-548` | Import-time execution order | 1) `apply_windows_utf8_bootstrap()` → 2) `enable_windows_vt()` → 3) `suppress_platform_ver_console()` → 4) `install_never_free_environ()` → 5) `os.getcwd()` check (if deleted, `os.chdir(_root)`) → 6) `harden_import_path(_root)` → 7) `_settle_interrupted_update()` (even if `hermes_cli/` was moved aside to `hermes_cli.hermes-update-old/` during a killed ZIP swap!) → 8) `hermes_agent.compat.install()`. |
| `L551-627` | `_pin_launcher_home`, `_legacy_post_swap_invocation`, `RelaunchExit`, PM activation | Pins `HERMES_HOME` when `sys._hermes_pin_default_home` is set (`L556-559`). Handles `update --post-swap` handoffs (`L564-572`). Skips `prepare_launch` for `pm repair` (`L587`); otherwise calls `prepare_launch(_root, sys.argv[1:])` and relaunches via `call_relaunched` (`RelaunchExit` on Windows) or `os.execv` on POSIX (`L591-604`). Runs `recover_if_needed(_root)` + `activate_dependencies(_root)` (`L617-618`), then installs Happy Eyeballs (`L626`) and scratch temp env (`L627`). |

---

### 3.3 `hermes_constants.py` (1,626 LOC) & `hermes_scope.py` (326 LOC)

#### `hermes_scope.py` (326 LOC)
Provides the **single immutable `ContextVar`** (`_STATE: ContextVar[_Node | None]`, `L229`) holding `ScopeState(scope, home, secrets, terminal)` (`L193-203`).

- **Value Objects (`L34-189`):**
  - `LOCAL_TENANT = "local"`, `LOCAL_OWNER = Principal("owner")`.
  - `Principal(id)` (`L38-45`), `System(reason)` (`L49-56`), `Group(id)` (`L60-68`): Frozen dataclasses validating non-empty strings. `Actor = Principal | System`; `Owner = Principal | Group`.
  - `Fence(epoch, generation)` (`L85-95`): Positive integers (`_positive_int` rejects `bool` via `type(value) is not int`). Verified by stores on every write so a superseded replica cannot commit late writes.
  - `Scope(tenant, agent, actor, *, owner=..., can_administer=...)` (`L99-149`): Local scopes auto-fill `owner` (`actor` if `Principal`, else `LOCAL_OWNER`) and `can_administer=True`; hosted scopes **require** both explicitly (`L124-125`). `scope.home()` returns `self.agent` for local scopes and `None` for hosted scopes. `scope.for_turn(session, turn, fence)` yields `TurnScope` (`L153-171`).
  - `ScopeSwitchRefused(RuntimeError)` (`L174-181`) and `BoundSecrets(mapping, profile_home)` (`L184-189`).
- **Atomic Stack & Folding (`L209-326`):**
  - Every `push_state(**fields)` (`L284-291`) appends a `_Node(state, _Change(fields, owner), parent)` and returns a `StateToken` holding a `weakref.ref(self)` on `_Change`.
  - `_fold(node)` (`L262-281`) collapses adjacent un-resettable (`token() is None`) changes sharing the same `owner`, keeping chain depth proportional to *live* tokens rather than call count.
  - `pop_state(token)` (`L298-326`) removes `token._change`, replays later changes *only* when `state.scope is change.owner` (so state pushed inside a popped scope disappears with that scope), and raises `ScopeSwitchRefused` if an inner reset tries to leave a hosted agent (`_agent(after.scope) != _agent(before.scope)` without being the bind that entered it).

#### `hermes_constants.py` (1,626 LOC)
- **Home & Profile Resolution (`L30-407`):**
  - `set_hermes_home_override` (`L30-47`) delegates to `agent.runtime_scope.legacy_switch` if a scope is already bound, else calls `hermes_scope.push_state(home=...)`.
  - `get_hermes_home_override()` (`L55-63`) reads `sys.modules.get("hermes_scope")` directly without importing so boot paths work even on partial updates.
  - `_platform_default_hermes_home` (`L71-78`): Windows `%LOCALAPPDATA%\hermes{HERMES_DATA_DIR_SUFFIX}` (fallback `~/AppData/Local/hermes`); POSIX `~/.hermes{HERMES_DATA_DIR_SUFFIX}`.
  - `account_default_hermes_home()` (`L97-110`) uses `pwd.getpwuid(os.getuid()).pw_dir` (real OS account) so `HOME=<scratch>` cannot hijack host service units (`systemd`/`LaunchAgent`).
  - `get_hermes_home()` (`L208-215`): context-local override → `HERMES_HOME` env → `_warn_profile_fallback_once()` (warns once if `active_profile` != `"default"`) → `get_process_hermes_home()`.
  - `hermes_home_key()` (`L226-249`): Caches `os.path.normcase(str(resolved))` in `_HOME_KEY_CACHE` only for existing directories (`resolve(strict=True)`).
  - `pin_process_hermes_home()` / `get_routing_process_hermes_home()` (`L270-300`): Lets multi-profile embedders (like WebUI) mirror `os.environ["HERMES_HOME"]` for legacy readers while preserving the true launch home for `serves_routed_profile()` comparisons.
  - `LOCAL_RUNTIME_ROOT_DIRS = frozenset({"models", "runtimes", "node"})` (`L306`), `CONNECTOR_DOWNLOADS_SUBDIR = Path("downloads", "connectors")` (`L309`).
  - Profile directory guards (`L331-534`): `_DELETED_PROFILES_DIR = ".deleted"`, `_HERMES_HOME_MARKERS = ("config.yaml", ".env", "state.db")`, `_PROFILE_IDENTITY_MARKERS = ("config.yaml", ".env", "SOUL.md", "profile.yaml", "auth.json", "state.db")`, `PROFILE_ID_RE = r"^[a-z0-9][a-z0-9_-]{0,63}$"`, `named_profile_has_servable_identity` (ignores empty `.env` left by crashed `profile create`), tombstones (`TOMBSTONE_INCOMPLETE`, `TOMBSTONE_DELETED`), and `mkdir_under_hermes_home` (refuses to materialize missing/deleted named profile homes, creates via `hermes_dir_acl.make_user_dir`).
- **Node, Home Env, Scratch, Security, Reasoning, Routing & Scope (`L536-1625`):**
  - `find_node_executable()` (`L633-671`) uses `pm.installed_package` for `node`/`npm`/`npx` and never falls back to user `PATH` for managed Node.
  - `get_real_home()` (`L804-824`) & `get_subprocess_home()` / `apply_subprocess_home_env()` (`L843-878`): Resolves `TERMINAL_HOME_MODE` (`auto` / `real` / `profile`, honoring `_bound_terminal_home_mode()`), avoids leaking `{HERMES_HOME}/home` as `HERMES_REAL_HOME`.
  - Scratch temp policy (`L890-1206`): `SCRATCH_TMP_ENV_VARS = ("TMPDIR", "TMP", "TEMP")`, `SCRATCH_DIR_MARKER_ENV = "HERMES_SCRATCH_DIR"`, `SCRATCH_MAX_IDLE_HOURS = 24`, `_SCRATCH_PRUNE_INTERVAL_SECONDS = 3600`, `SOCKET_TMPDIR_MAX_LEN = 50` (`socket_safe_tmpdir()` falls back to `/tmp` on macOS or long Linux paths for `AF_UNIX` 104/108-byte limits). `_prune_scratch_dir_once` spawns detached child via `hermes_constants_scratch_detach.spawn_prune`.
  - `LAUNCH_ONLY_ENV_KEYS = frozenset({"HERMES_MANAGED_DIR", "HERMES_HOME", "GATEWAY_STATUS_REPORT_URL", "HERMES_INSTALL_STATE_DIR"})` (`L933-941`) — blocked from `.env` and secret-source writes.
  - `get_managed_system()` (`L959-979`), `apply_secure_dir_policy()` (`L1031-1072` — `0o700` unless managed, container, or `HERMES_HOME_MODE`), `ensure_private_store()` (`L1075-1095` — returns `0o077` umask or `-1`).
  - `VALID_REASONING_EFFORTS = ("minimal", "low", "medium", "high", "xhigh", "max", "ultra")` (`L1209`), `parse_reasoning_effort` (`L1212-1236`), `_canonical_model_variants` (`L1239-1273`), `resolve_per_model_reasoning_effort` (`L1276-1308`), `resolve_per_model_provider_routing` (`L1311-1321`), `resolve_reasoning_config` (`L1324-1347`).
  - `OPENROUTER_VARIANT_SUFFIXES = frozenset({"nitro", "floor", "exacto", "online"})` (`L1462-1488`) — stripped for catalog lookup while `:free`/`:batch`/`:thinking`/`:extended` stay intact.
  - `FIRST_PARTY_MODULE_ROOTS` (`L1570-1573`), `is_first_party_module` (`L1576-1579`), `partial_update_hint` (`L1582-1595`), `normalize_scope` (`L1608-1625` — preserves `None` on write/slot paths, unlike `hermes_home_key`).

---

### 3.4 `hermes_logging.py` (1,077 LOC)

- **Windows Multi-Process Rotation (`L38-101`, `L190-228`):** Probes `portalocker.lock(..., LOCK_EX)` on a temp file at import (`_portalocker_probe`, `L38-72`). If valid, aliases `RotatingFileHandler = concurrent_log_handler.ConcurrentRotatingFileHandler`; otherwise sets `_WINDOWS_CLH_FALLBACK = True` and disables rollover (`max_bytes=0, backup_count=0` in `_new_file_handler`, `L650-653`) to avoid `[WinError 32]` traps (`#44873`). Suppresses CLH's `"Cannot acquire lock after 20 attempts"` `RuntimeError` in `handleError` with a one-shot warning (`_warn_windows_lock_timeout_once`, `L208-228`).
- **Stdio & Session Record Injection (`L116-291`):** `_line_buffer_piped_stdout()` (`L116-144`) avoids pipe buffering stalls (`#92281`); `_safe_stderr()` (`L147-163`) wraps non-UTF-8 stderr with `errors="replace"`; `_RedactingStdio` / `redact_detached_stdio()` (`L166-187`) scrubs secrets from detached stdout/stderr; `_install_session_record_factory()` (`L263-291`, runs at import!) injects `record.session_tag` (from thread-local `_session_context`) and `record.hermes_home` (resolved at emit time so the background `QueueListener` thread knows which profile owns the record).
- **Component Routing (`L311-347`):** `DisplayNameFormatter` strips `hermes_agent.` prefix; `COMPONENT_PREFIXES` maps `"gateway"`, `"agent"`, `"tools"`, `"cli"`, `"cron"`, `"gui"`.
- **`setup_logging` & Async Queue (`L381-459`, `L821-1055`):**
  - Creates `<home>/logs` via `mkdir_under_hermes_home`.
  - If another home is already served in this process, `_adopt_secondary_home(home)` (`L366-378`) upgrades handlers to `_ProfileRoutingFileHandler` via `enable_profile_log_routing` (`L949-996`).
  - Registers rotating handlers for `agent.log` (`level`, 5 MiB, 3 backups), `errors.log` (`WARNING`, 2 MiB, 2 backups), `gateway.log` (`INFO`, 5 MiB, 3 backups, `mode="gateway"`), `gui.log` (`INFO`, 10 MiB, 5 backups, `mode="gui"`), all formatted with `RedactingFormatter` and pushed through `_NonFormattingQueueHandler` → `SimpleQueue` → single `QueueListener` thread (`_queue_state_lock`, `atexit(_stop_queue_listener)`).
  - Provides `flush_log_queue()` (full stop+start) and `drain_log_queue(timeout=1.0)` (bounded for hard-exit paths).
- **`_ManagedRotatingFileHandler` (`L491-642`) & `_ProfileRoutingFileHandler` (`L670-813`):**
  - `_ManagedRotatingFileHandler` maintains NixOS `0o660` permissions in managed mode, detects external log rotation via `(st_dev, st_ino)` comparison, skips writes cleanly if a deleted profile's `logs/` vanished (`_skip_write_when_dir_missing`), and never reopens after close (`_never_reopen_after_close`).
  - `_ProfileRoutingFileHandler` routes records by `record.hermes_home`, re-checks profile liveness every `_PROFILE_LIVENESS_RECHECK_S = 2.0`s (`_release_if_deleted`), constructs per-home handlers *outside* `_profile_handlers_lock` to avoid lock-order deadlocks with `logging.shutdown` (`T23`), and binds `set_hermes_home_override(str(home))` around `handler.handle(record)` so `RedactingFormatter` uses the owning profile's redaction policy.

---

### 3.5 `hermes_startup_watchdog.py` (513 LOC) & `hermes_dir_acl.py` (485 LOC)

- **`hermes_startup_watchdog.py`:**
  - **Invariants:** Stdlib-only (`faulthandler`, `json`, `threading`, `time`, `os`, `pathlib`); armed before importing `gateway`. Env-only configuration: `HERMES_STARTUP_WATCHDOG` (`0`/`false`/`no`/`off` disables) and `HERMES_STARTUP_WATCHDOG_TIMEOUT_S` (default `300.0`s, min clamp `30.0`s). `SERVICE_RESTART_EXIT_CODE = 75`.
  - **`StartupWatchdogHandle` (`L177-421`):** Guards state transitions (`_ARMED` → `_DISARMED` or `_FIRING`) with `_state_lock` so `disarm()` and `_fire()` are mutually exclusive (`#89750`).
  - **Deadline Extension Priority in `_run()` (`L355-411`):** Polls every `_POLL_SLICE_S = 5.0`s. When expired: (1) checks phase-owned progress lease (`report_startup_progress(expected_s, phase)`, clamped per call to `_MAX_LEASE_S = 900.0`s); (2) falls back to process CPU progress (`window_delta >= _CPU_PROGRESS_MIN_S = 1.0`s, capped at `_MAX_CPU_EXTENSIONS = 3`); (3) transitions to `_FIRING` and calls `_fire()`.
  - **`_fire()` (`L264-324`) & `_exit_escort()` (`L326-335`):** Starts `_exit_escort` daemon thread *first* (sleeps `_FIRE_EXIT_BOUND_S = 10.0`s with zero locks/logging/FS access, then calls `os._exit(75)`), writes JSON metadata + `faulthandler.dump_traceback(all_threads=True)` to `<HERMES_HOME>/logs/gateway-startup-watchdog.log` and stderr, runs `gateway.lifecycle_ledger.mark_exited` on a helper thread joined with `_LEDGER_JOIN_TIMEOUT_S = 5.0`s, then calls `os._exit(75)`.
- **`hermes_dir_acl.py`:**
  - Solves CPython 3.13+ `os.mkdir(path, 0o700)` on Windows creating a protected DACL (`SYSTEM`, `Administrators`, `OWNER RIGHTS`) that locks out the same user once non-elevated (`#139845`).
  - `make_user_dir(path, mode=0o777, *, parents=False, exist_ok=False, elevated=None)` (`L422-452`): No-op wrapper over `Path.mkdir` off Windows or when unelevated (`process_is_elevated()` checks `TokenElevation` via `advapi32`). When elevated, checks every component under `HERMES_HOME` and created/existing directories: **refuses** symlinks, junctions (`FILE_ATTRIBUTE_REPARSE_POINT`), or hard-linked files (`st_nlink > 1`) with `ReparsePointRefused` (`L57-58`) to prevent cross-UAC privilege escalation.
  - `_grant_with_pywin32` (`L142-187`) opens the target handle with `FILE_FLAG_BACKUP_SEMANTICS | FILE_FLAG_OPEN_REPARSE_POINT`, re-verifies `GetFinalPathNameByHandle` against `_expected_final` and `GetFileInformationByHandle`, checks if the user SID already has inheriting `FILE_ALL_ACCESS`, and calls `SetKernelObjectSecurity` (non-propagating, so `repair_children=True` walks the tree via `iter_tree_without_reparse_points`). Falls back to `icacls ... /grant *<SID>:(OI)(CI)F /Q /L` (`L200-227`) if `pywin32` is unavailable, caching granted `(Path, st_dev, st_ino)` in `_granted` (`L411`).

---

### 3.6 `hermes_time.py` (170 LOC), `hermes_yaml.py` (138 LOC), `process_identity.py` (172 LOC), `registration_lifecycle.py` (95 LOC), `lineage_adoption.py` (93 LOC)

- **`hermes_time.py` (`L1-170`):**
  - `deadline_clock()` (`L44-52`): Uses `CLOCK_MONOTONIC` on macOS (includes suspend), `CLOCK_BOOTTIME` on Linux (includes suspend), and `time.monotonic()` on Windows (`QueryPerformanceCounter` includes suspend).
  - `_repair_surrogates` (`L55-69`) & `safe_strftime` (`L72-84`): Recovers surrogate-escaped ANSI timezone names on Windows (`#102910`) without breaking prompt-cache byte-stability on valid text.
  - `_tz_cache` (`L29-30`, `_cache_lock`): Keyed by `("environment", tz_env)` or `("config", str(get_config_path()))`. `_env_timezone()` (`L87-95`) ignores `HERMES_TIMEZONE` when `is_multiplex_active()` is True so routed profiles read their own `config.yaml` via `load_user_config_effective`. `now()` (`L167-170`) returns tz-aware `datetime`.
- **`hermes_yaml.py` (`L1-138`):**
  - Enforces YAML 1.1 (`_Yaml11Resolver`, `yaml.version = (1, 1)`) via `ruamel.yaml`.
  - `_release_loader(yaml)` (`L38-56`): Deletes `_LOADER_GRAPH_ATTRS` and `_YAML_LOADER_ATTRS` after every `YAML.load()` to break Ruamel's circular references (`loader._parser = loader._composer = loader`), avoiding gen-2 GC retention under 590/min config-watcher reads (`#159451`).
  - `safe_load()` (`L68-78`) tries C parser (`pure=False`) and retries `pure=True` on `YAMLError`; `safe_dump()` (`L95-118`) uses `pure=True` (C emitter escapes astral Unicode); `roundtrip_yaml()` (`L129-138`) sets `ROUNDTRIP_YAML_WIDTH = 2**31 - 1` to stop line-folding from corrupting Windows backslash paths (`#119844`).
- **`process_identity.py` (`L1-172`):**
  - Resolves Linux PID namespace inode via `os.readlink("/proc/self/ns/pid")` (`_LOCAL_PID_NS` cached once successful or unsupported, never cached on transient failure).
  - `holder_namespace_token()` (`L95-101`) returns `":pidns=<inode>"` (or `""`).
  - `holder_pid_checkable` (`L123-131`, **STRICT** for TTL leases/locks: unstamped or foreign `pidns` returns `False`, deferring to TTL expiry) vs `persistent_record_pidns_checkable` (`L134-142`, **LEGACY** for non-expiring flock records: unstamped returns `True`).
  - `holder_process_is_dead` (`L145-172`): Returns `False` for `pid <= 0`, `pid == os.getpid()`, or uncheckable namespace; probes via `psutil.pid_exists(pid)` (conservative against PID reuse) or POSIX `os.kill(pid, 0)` (explicitly returning `False` on `os.name == "nt"`).
- **`registration_lifecycle.py` (`L1-95`):**
  - `ReplacementCoordinator` (`L40-92`) + singleton `replacement_coordinator` (`L95`): Tracks generation-ordered `ReplacementLease` chains per `slot` under `threading.RLock`. `dispose(lease)` (`L63-92`) marks `lease.active = False`; *only* if `lease` was the latest live generation does it call `lease.restore(...)` with the nearest still-live predecessor's `current` (or last dead generation's `previous`), then always runs `lease.finalize()` and prunes inactive leases.
- **`lineage_adoption.py` (`L1-93`):**
  - `adopt_session_lineage(store, donor, session_id, *, retire_donor=True)` (`L35-71`): Exports full lineage from `donor` (`include_inactive=True` so compaction-archived rows aren't lost), detects divergence (`donor_count > local_count` sets `donor_ahead = True`), imports idempotently via `store.maintenance.import_sessions`, and—if fully adopted and not `donor_ahead`—retires each donor segment via `_retire_donor_segment` (`L74-93`, re-checking row counts before calling `reopen`, `end(seg_id, END_REASON_ADOPTED)`, and `set_archived(seg_id, True, notify=False)`).

---

### 3.7 `session_keys.py` (15 LOC), `session_rescue.py` (23 LOC), `session_retention.py` (274 LOC), `persistence_assembly.py` (377 LOC)

- **`session_keys.py` (`L1-15`):** `profile_from_session_key(session_key)` parses `agent:<ns>:...` keys and delegates `parts[1] or "main"` to `persistence.core.keys.profile_from_session_key_namespace`.
- **`session_rescue.py` (`L1-23`):** `divert_session_transcript_jsonl(session_id, messages, *, sessions_dir)` creates `sessions_dir` via `make_user_dir` and appends JSON lines to `<sessions_dir>/<id>.jsonl` when `state.db` was replaced under a live process.
- **`session_retention.py` (`L1-274`):**
  - `after_sessions_removed` (`L103-109`): Runs post-commit cleanup in strict order: (1) `emit_session_deleted` (`L28-58`, rebinding `set_hermes_home_override` to `store_home` before invoking `on_session_delete` plugin hook); (2) `collect_retired_media` (`L91-100`, calling `collect_retired_spillover` `L67-88` first so referenced spillover/pruned files are preserved); (3) `remove_session_files` (`L61-64` via `SessionArtifacts`).
  - `archive_sessions` (`L112-120`): Soft-archives lineages matched through their tips (`lineage_tips_only=True`).
  - `run_auto_archive` (`L123-153`): Throttled by `state_meta["last_auto_archive"]` (`min_interval_hours=24`), claims `report_startup_progress(900.0, "state_db_auto_archive")`, archives idle non-pinned lineages (`idle_days=3`).
  - `run_auto_prune_and_vacuum` (`L164-274`): Throttled by `last_auto_prune`, acquires `admin.try_acquire_auto_maintenance_lock()`, renews watchdog leases per phase (`state_db_auto_prune`, `state_db_auto_open_empty_reap`, `state_db_auto_sweep`, `state_db_auto_vacuum`), deletes expired ended sessions, reaps empty fire-driven open rows (`prune_stale_open_empty_sessions`), closes stale open rows in `AUTO_PRUNE_STALE_OPEN_SOURCES`, and runs `admin.vacuum()` only when rows were freed, `min_vacuum_interval_days=30` elapsed, `admin.vacuum_blockers()` is empty, and `freelist_ratio > AUTO_VACUUM_MIN_FREELIST_RATIO (0.25)`.
- **`persistence_assembly.py` (`L1-377`):**
  - Single door to `persistence/`: `open_persistence(scope, eager=False)` (`L221-240`) returns a lazy ref-counted `Persistence` proxy (`L69-114`, bound on first attribute access, sharing one `SQLiteBackend` per `hermes_home_key` in `_shared`); `open_persistence_reader(target, ...)` (`L244-276`) opens a read-only handle that never creates/migrates/repairs; `open_store_admin` / `open_profile_repair` (`L288-312`); `live_stores()` (`L345-362`); `close_stores_under` / `close_all_stores` (`L365-377`).

---

### 3.8 `batch_runner.py` (1,028 LOC), `toolset_distributions.py` (106 LOC), `toolsets.py` (34 LOC), `model_tools.py` (20 LOC)

- **`batch_runner.py` (`L1-1028`):**
  - Imports `hermes_bootstrap` first (`L10-15`), then binds `ALL_POSSIBLE_TOOLS = set(get_all_tool_names())` (`L47`) so merged datasets keep a uniform Parquet/Arrow schema.
  - `_tool_call_succeeded(content)` (`L106-122`): Parses JSON checking `error is not None` (including nested `content.error`) or `success is False`; non-JSON fails only when empty or starting with `"error:"` (case-insensitive). Non-zero exit codes are *not* treated as tool failures.
  - `_prepare_container_image` (`L179-232`): Pulls missing Docker images when `TERMINAL_ENV == "docker"` and calls `register_task_env_overrides(task_id, ...)`.
  - `_process_single_prompt` (`L235-306`): Samples toolsets via `sample_toolsets_from_distribution(config["distribution"])`, instantiates `AIAgent(..., skip_context_files=True, skip_memory=not checkpoint_required_from_config(), memory_agent_context="subagent", platform=config.get("platform") or "batch")`, runs `agent.run_conversation(prompt, task_id=task_id)`, closes `agent.close()` in `finally` (`#50197` leak guard), and converts to ShareGPT trajectory format.
  - `_process_batch_worker` (`L317-396`): Skips already-completed prompt indices, discards samples with zero reasoning turns by writing a `"discarded": "no_reasoning"` tombstone (`L342-355`, `#93527`), redacts leaves via `redact_trajectory_value`, and fsyncs each line to `batch_<N>.jsonl` (`_append_jsonl`, `L309-314`).
  - `BatchRunner` (`L431-867`): Loads JSONL dataset (`_load_dataset`), applies `--max_samples`, chunks into `self.batches`, handles content-based resume (`_scan_completed_prompts_by_content` + `_filter_dataset_by_completed` matching raw and redacted prompts), strips unpicklable callable `api_key` in `_worker_config()` (`L629-651`), runs `multiprocessing.Pool` with Rich progress bar and incremental `atomic_json_write` checkpoints (`_run_pool`, `L653-715`), filters tombstones & hallucinated tools while merging `trajectories.jsonl` (`_combine_batch_files`, `L717-765`), and writes `statistics.json`.
  - `main()` (`L875-1024`) exposed via `fire.Fire(main)`.
- **`toolset_distributions.py` (`L1-106`):** Defines 17 named `DISTRIBUTIONS` (`L18-46`) with `%` probabilities and `"+"`-coupled keys (e.g., `"browser+search": 97`), sampled by `sample_toolsets_from_distribution` (`L67-93`).
- **`toolsets.py` (`L1-34`) & `model_tools.py` (`L1-20`):** Legacy compatibility shims forwarding imports (and `__main__` execution for `toolsets.py`) to `tools/toolsets.py`, `tools/schemas.py`, `tools/calls.py`, `tools/arg_coercion.py`, `tools/context.py`, and `tools/results.py`.

---

## 4. Internal Dependencies & Data Flow

### 4.1 Boot-to-Turn Dependency Graph

```text
  hermes (L10) / cli.py / batch_runner.py / run_agent.py
         │
         ▼  [1st import — stdlib-only phase]
  hermes_bootstrap.py
    ├─► apply_windows_utf8_bootstrap() / enable_windows_vt() / suppress_platform_ver_console()
    ├─► install_never_free_environ()  (glibc < 2.41 RLock + at_fork)
    ├─► harden_import_path() → _settle_interrupted_update() → hermes_agent.compat.install()
    ├─► pm.environments.activate_dependencies() / venv_sync.prepare_launch()
    └─► install_happy_eyeballs_socket_connect() + export_scratch_tmp_env()
         │
         ▼
  hermes_scope.py (Scope / TurnScope / Fence in ContextVar _STATE)
    ▲
    │ (sys.modules lookup / push_state)
  hermes_constants.py (get_hermes_home, hermes_home_key, mkdir_under_hermes_home)
    ├─► hermes_dir_acl.py (Windows UAC ACL grants, reparse-point refusal)
    ├─► hermes_time.py (profile-keyed ZoneInfo cache, deadline_clock)
    ├─► hermes_logging.py (SimpleQueue + QueueListener + _ProfileRoutingFileHandler)
    └─► persistence_assembly.py (open_persistence → SQLiteBackend / StoreHolder)
         │
         ▼
  run_agent.py (AIAgent facade + 14 mixins)
    ├─► __init__ → hermes_cli.profiles_run_elsewhere.require_home_runs_here()
    │           → agent.agent_init.init_agent()
    ├─► run_conversation() → agent.turn_facade.TurnFacadeMixin.run_conversation()
    │     ├─► cancel_background_review_for_live_turn(self)
    │     ├─► admit_durable_turn_lease() (process_identity pidns + Lease)
    │     ├─► relay_runtime.SESSION_COORDINATOR.{acquire_conversation, begin_turn}
    │     └─► agent.conversation_loop.run_conversation()
    │           ├─► agent.prompt_builder / agent.turn_preflight_gate
    │           ├─► agent.turn_api_request → agent.turn_api_call (_interruptible_*_api_call)
    │           ├─► agent.turn_tool_round → AIAgent._execute_tool_calls()
    │           │     ├─► agent.tool_executor / agent.inline_tool_executors
    │           │     └─► tools.calls.handle_function_call()
    │           └─► agent.turn_finalizer → _persist_session() + _spawn_background_review()
    └─► release_clients() [soft cache evict] / close() [12-phase full teardown]
```

### 4.2 Callback & Event Boundaries

`AIAgent` stays platform-agnostic (`cli`, `gateway`, `acp`, `batch`, `tui_gateway`) by communicating exclusively through injected callbacks (`_CALLBACK_PARAMS` in `agent/agent_init_params.py` L23-33):

- **Streaming & Output:** `stream_delta_callback`, `interim_assistant_callback`, `thinking_callback`, `reasoning_callback`, `tool_gen_callback` (fenced by `StreamDeliveryMixin` monotonic `_stream_writer_token` so retried/superseded streams never interleave).
- **Tool & Turn Lifecycle:** `tool_start_callback`, `tool_progress_callback`, `tool_complete_callback`, `tool_result_metadata_callback`, `step_callback`, `status_callback`, `event_callback`, `reaction_callback`.
- **Interactive / UI Surfaces:** `clarify_callback`, `notice_callback`, `notice_clear_callback`, `read_terminal_callback`, `read_preview_callback`, `drive_preview_callback`, `read_window_below_callback`, `connection_callback`, `tour_callback`, `theme_callback`, `setup_beat_callback`.
- **Plugin Lifecycle Hooks:** `pre_api_request` / `post_api_request` (`ApiRequestHooksMixin`), `on_session_delete` (`session_retention.emit_session_deleted`), and `ContextEngine` hooks (`on_session_start`, `on_session_end`, `on_session_reset`, `carry_over_new_session_context` via `run_agent._call_engine_hook`).

---

## 5. Serverless Android Port Blueprint (Pure Kotlin + Android)

The Android port targets a **100% serverless, single-user on-device Kotlin runtime** inside `hermes-android/android-harness` (`hermes-core` JVM/Kotlin module + Android `app` module), aligning with OpenDuet's existing serverless Kotlin engine (`com.openduet.app.engine`: `AgentEngine`, `SandboxExecutor`, `BrowserAgent`, `OpenDuetDatabase`, `ToolExecutor`, `ToolLoopDetector`, `LlmClient`, `LlmRetryPolicy`, `ApprovalEngine`).

### 5.1 What Collapses or Becomes No-Op on Android

| Python `<root>` Mechanism | Why It Exists in Python | Android Kotlin Disposition |
|---|---|---|
| `hermes_bootstrap.py` (Windows UTF-8/VT, `suppress_platform_ver_console`, glibc `< 2.41` `environ`, `pm` venv activation, `_settle_interrupted_update`) | Cross-OS desktop CLI packaging, Windows conhost, glibc `setenv` races, self-updating git/ZIP trees | **Drop.** APK/AAB deploys immutable bytecode; Android ART handles UTF-8 natively and has no `pm` venvs or self-modifying code. Keep only IPv4/IPv6 dual-stack resilience via `OkHttpClient` (`Dns.SYSTEM` / `HappyEyeballsSocketFactory` if needed). |
| `hermes_dir_acl.py` (`make_user_dir`, `grant_user_access`, `icacls`) | Windows UAC elevated vs unelevated DACL mismatch | **Drop.** Android app sandbox (`context.filesDir`, `0700` per UID) isolates data by Linux UID; no UAC elevation exists. |
| `process_identity.py` (`/proc/self/ns/pid`, `psutil`) | Cross-process container PID namespaces on Linux servers | **Simplify / Drop.** Serverless Android runs inside one app process (or single `WorkManager` process); replace file/PID lease probing with in-process `Mutex` / `CoroutineScope` job ownership + SQLite transaction locks. |
| `hermes_startup_watchdog.py` (`faulthandler`, `os._exit(75)`) | Respawning wedged headless systemd/s6 gateway daemons | **Replace.** Interactive Android apps cannot `os._exit(75)` to respawn; replace with `withTimeoutOrNull` on startup initialization + `Crashlytics`/local file breadcrumb log. |
| `hermes_constants_scratch_detach.py` (`python -I` detached child) | Subprocess surviving short CLI exit | **Replace.** Run idle cache/scratch pruning in `WorkManager` (`PeriodicWorkRequest`, 24h idle threshold) on `Dispatchers.IO`. |
| `batch_runner.py` (`multiprocessing.Pool`) | Server-side RL dataset generation | **Defer / Exclude from mobile runtime** (desktop/eval tooling only). If needed on-device for evals, run via Kotlin `Channel` + bounded coroutine worker pool (`Dispatchers.IO.limitedParallelism(N)`). |
| `toolsets.py`, `model_tools.py`, `hermes_state*.py` | Python v0.27.0 backward-compat shims | **Drop.** Clean greenfield Kotlin package boundaries in `com.hermes.core.*`. |

### 5.2 Component-by-Component Kotlin Mapping (`hermes-core` + Android `app`)

1. **`hermes_scope.py` + `hermes_constants.py` → `HermesScopeContext` (`CoroutineContext.Element`) & `HermesPaths`:**
   - Replace `ContextVar<ScopeState>` with a Kotlin `AbstractCoroutineContextElement` (`HermesScopeContext(val scope: Scope, val homeDir: File, val secrets: BoundSecrets)`) propagated automatically across structured concurrency (`withContext(HermesScopeContext(...)) { ... }`), including child tasks and background workers.
   - Replace `get_hermes_home()` / `get_scratch_dir()` with `HermesPaths(appContext.filesDir, appContext.cacheDir)` pointing to `filesDir/hermes/profiles/<profileId>/` and `cacheDir/hermes_scratch/` (respecting Android's cache eviction for scratch while keeping `state.db`, `config.yaml`, `MEMORY.md`, `SOUL.md` in `filesDir`).
   - Port `LAUNCH_ONLY_ENV_KEYS` and `Scope.canAdminister` checks into `HermesConfigStore` so skill/tool outputs cannot mutate root path or provider policy bindings.

2. **`run_agent.py` (`AIAgent`) + `agent_init.py` + `turn_facade.py` → `HermesAgent` + `AgentConfig` + `TurnCoordinator`:**
   - **Replace the 14-mixin Python inheritance hierarchy with explicit Kotlin composition** (matching `AGENTS.md`'s own rule *"collaborators are objects, not mixins"* and OpenDuet's `AgentEngine(db, llmClient, toolExecutor, browserAgent, approvalEngine)`):
     - `AgentConfig` (`@Serializable data class` replacing the 74 `AIAgent.__init__` kwargs, grouped into `ProviderRouteConfig`, `LoopBudgetConfig`, `PromptAndMemoryConfig`, `CheckpointConfig`, `GuardrailConfig`).
     - `AgentCallbacks` (Kotlin interface / `SharedFlow<AgentEvent>` replacing the 23 `_CALLBACK_PARAMS`, mapping cleanly to OpenDuet's AG-UI SSE events `RUN_STARTED`, `TEXT_MESSAGE_START/CONTENT/END`, `TOOL_CALL_START/ARGS/END`, or Jetpack Compose state flows directly without an embedded HTTP server).
     - `ClientLifecycleManager` (manages shared `OkHttpClient` connection pool, per-request `Call` cancellation on `interrupt()`/`hardInterrupt()`, credential refreshers, and `releaseClients()` vs `close()`).
     - `StreamDeliveryFence` (Kotlin `AtomicLong` monotonic writer token replacing `_stream_writer_token`, plus `StreamingThinkScrubber` / `StreamingContextScrubber`).
     - `TurnCoordinator` (mirrors `TurnFacadeMixin`: cancels active background review `Job`, acquires per-session `Mutex` + fence token, delegates to `ConversationLoop.runConversation()`, guarantees `finally` cleanup of `Job`s and scopes).
     - `ToolLoopGuardrailController` (port Hermes's `after_call` / `observe_call` / identical-call result stubbing directly onto OpenDuet's `ToolLoopDetector`, preserving `ToolLoopDetector`'s SHA-256 `(toolName, argsJson)` + `outcome` history and ping-pong detection).
     - `close()` implements `Closeable`: cancels `SupervisorJob`, closes child agent jobs, closes/releases active `SandboxExecutor` / `BrowserAgent` tab handles bound to `taskId`, clears in-memory transcript buffers, and finalizes the session row in SQLite.

3. **`_execute_tool_calls` + Terminal/Browser Backends → `SandboxExecutor` & `BrowserAgent`:**
   - Port `_plan_tool_batch_segments` in Kotlin: execute consecutive read-only / non-overlapping tool calls concurrently with `coroutineScope { map { async { ... } }.awaitAll() }`, while serializing mutating/interactive calls (`clarify`, overlapping file writes) in emission order.
   - Replace Hermes's desktop terminal backends (`local`, `docker`, `ssh`, `modal`, `daytona`) with OpenDuet's `SandboxExecutor` (`filesDir/workspace` canonical path containment, bounded head+tail command output, timeout enforcement, Toybox/shell + WebView JS evaluation).
   - Replace Hermes's `browser/` CDP + Chromium supervisor with OpenDuet's `BrowserAgent` (`WebView` + OpenMinis `HeadlessRenderHost` `VirtualDisplay` + `ImageReader` + `Presentation` + `BRIDGE_DOM_HELPERS` shadow-DOM deep walk + `CookieManager.flush()`).

4. **`hermes_logging.py` + `hermes_time.py` + `hermes_yaml.py` → Android Engine Infrastructure:**
   - **`HermesLogger`:** Single `Channel<LogRecord>(capacity = UNLIMITED)` consumed by a dedicated `CoroutineScope(Dispatchers.IO)` writer into rotating `agent.log` / `errors.log` files under `filesDir/logs/`, applying `RedactingFormatter` regexes before writing to disk and forwarding `WARNING+` to Android `Log.w`/`Log.e`. (No `concurrent-log-handler` / `portalocker` needed inside a single-process app.)
   - **`HermesClock`:** `java.time.ZoneId` + `ZonedDateTime.now(zoneId)` cached by `(profileId, configMtime)`, using `android.os.SystemClock.elapsedRealtime()` for suspend-aware `deadlineClock()` (matching Linux `CLOCK_BOOTTIME`).
   - **`HermesYaml`:** Replace `ruamel.yaml` with `snakeyaml-engine` or `kaml` (`kotlinx.serialization`) with explicit YAML 1.1 boolean normalization (`on`/`off`/`yes`/`no`) for backward-compatible `config.yaml` and `SKILL.md` frontmatter parsing.

5. **`persistence_assembly.py` + `session_retention.py` + `session_rescue.py` + `lineage_adoption.py` → `OpenDuetDatabase` / `HermesPersistence`:**
   - Extend OpenDuet's `OpenDuetDatabase` (`SQLiteOpenHelper` with `enableWriteAheadLogging()`) with Hermes's `sessions` lineage columns (`parent_session_id`, `end_reason`, `archived`, `model_config_json`, `origin_json`), `FTS5` message search, and `SessionRetentionWorker` (`WorkManager` periodic job running `runAutoArchive` and `runAutoPruneAndVacuum` + `PRAGMA incremental_vacuum` / `VACUUM` when freelist ratio `> 0.25`).
   - Keep `SessionRescue.divertTranscriptJsonl(sessionId, messages)` writing to `filesDir/sessions/<id>.jsonl` as an atomic fallback if SQLite throws `SQLITE_FULL` or corruption errors (`storage_errors.py` mapping).
   - Port `_hydrate_todo_store` strictly with the `GHSA-5g4g-6jrg-mw3g` invariant: only hydrate `TodoStore` from a `role == "tool"` message whose `tool_call_id` pairs with a preceding `assistant` Todo tool call without crossing a `user`/`system` boundary.
