# Subsystem 10: Gateway, CLI, TUI, Web Dashboard, Electron Desktop & ACP Surfaces

**Repository Root Analyzed:** `d:/D drive/bekar/New folder (4)/openduet final/hermes-android/hermes-agent-src`  
**Target Output Document:** `d:/D drive/bekar/New folder (4)/openduet final/hermes-android/docs/modules/10_gateway_cli_tui_web_acp.md`

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Subsystem 10 implements every human- and machine-facing control plane of **Hermes Agent** while preserving a strict **narrow-waist `AIAgent` execution core** (`run_agent.py`):

- **CLI / Classic Interactive Terminal (`cli.py`, `hermes_cli/*`)** — Single-profile interactive chat (`HermesCLI`), one-shot invocations, subcommand routing (`model`, `config`, `profile`, `gateway`, `acp`, `serve`, `dashboard`, `desktop`, `update`, `backup`, `kanban`). Interactive local CLI now attaches as a thin transport client (`GatewayAgent` in `hermes_cli/gateway_agent.py`) over the local gateway's canonical session protocol rather than instantiating bespoke in-process ownership.
- **Node/Ink TUI (`ui-tui/src/*` + `tui_gateway/*`)** — `hermes --tui` boots an Ink React UI backed by a local Python JSON-RPC bridge (`tui_gateway/entry.py` / `server.py` / `ws.py`) speaking newline-delimited JSON-RPC over stdio or `/api/ws` (`hermes-gateway-v1`), whose request/response/event wire shapes are generated directly from Pydantic schemas (`tui_gateway/contracts/*` → `apps/shared/src/gateway-contract.generated.ts`).
- **Web Dashboard & Headless Server (`hermes_cli/web_server.py`, `web_routers/*`, `web/*`)** — `hermes dashboard` serves a FastAPI REST + WebSocket application whose `/chat` surface embeds the real `hermes --tui` inside a PTY (`hermes_cli/pty_bridge.py` + `/api/pty` + `xterm.js`), whereas `hermes serve` starts a headless backend (`HERMES_SERVE_HEADLESS=1`).
- **Electron Desktop (`apps/desktop`)** — Enforces a strict **three-party split** (Electron main shell, React UI renderer, Python agent backend). Local execution attaches to the one host gateway (`hermes gateway ensure --json` + private one-use tickets over a local control socket), and **Bot Mode** binds a single canonical session row `(profile, title="Bot Chat")` with a database `UNIQUE(title)` index.
- **ACP IDE Server (`acp_adapter/*`)** — `hermes acp` / `hermes-acp` exposes Agent Client Protocol (JSON-RPC over stdio; logs pinned to `stderr`). Crucially, `HermesACPAgent.__new__()` (`acp_adapter/server.py:L285-L289`) delegates by default to `GatewayACPAgent` (`acp_adapter/gateway_server.py`), projecting IDE sessions onto the canonical gateway owner rather than creating an isolated secondary executor.
- **Multi-Platform Messaging Gateway (`gateway/*`, `plugins/platforms/*`, `bots/*`)** — `GatewayRunner` (`gateway/run.py:L3159`) hosts 22 bundled platform directories (`plugins/platforms/*`: `a2a`, `bluebubbles`, `buzz`, `discord`, `email`, `google_chat`, `irc`, `line`, `matrix`, `mattermost`, `ntfy`, `photon`, `raft`, `signal`, `simplex`, `slack`, `sms`, `teams`, `telegram`, `whatsapp`, `whatsapp_cloud`, etc., plus core adapters in `gateway/platforms/*` like `api_server`, `webhook`, `msgraph_webhook`, `relay`).

### Architectural Convergence: Canonical Gateway Owner vs. `AIAgent`

Hermes evolved from isolated per-frontend `AIAgent` runners to a **single host-wide gateway authority** per OS user (optionally multiplexing multiple isolated `HERMES_HOME` profiles via `gateway.multiplex_profiles`). Every interactive surface converges onto `SessionAuthority` (`gateway/session_authority.py`) via `/api/ws` (`hermes-gateway-v1`), while `SessionAuthority`, `TurnRunner` (`gateway/run_turn_runner.py`), and `prompt_turn.py` execute synchronous `AIAgent.run_conversation()` calls on worker threads and stream events back to async transports:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│ USER SURFACES                                                                          │
│  [hermes CLI: GatewayAgent] [Ink ui-tui] [Electron Desktop] [Web Dashboard/PTY] [IDE]  │
│             │                    │                │                 │              │   │
│             └────────────────────┴────────┬───────┴─────────────────┘              │   │
│                                           ▼                                        │   │
│         Same-OS-User Local Control Socket (POSIX gateway.sock 0600 / Win NamedPipe) │   │
│              Verbs: identify | resolve-profile | session-ticket (X-Hermes-...)      │   │
│                                           │                                        │   │
│                                           ▼                                        ▼   │
│    WebSocket /api/ws (subprotocol: hermes-gateway-v1, newline-delimited JSON-RPC)   │   │
└───────────────────────────────────────────┬──────────────────────────────────────────┘
                                            │
┌───────────────────────────────────────────▼──────────────────────────────────────────┐
│ CANONICAL GATEWAY PROCESS (gateway/run.py: GatewayRunner, 19 Mixins)                 │
│                                                                                      │
│  ┌─────────────────────────┐    ┌─────────────────────────┐   ┌───────────────────┐ │
│  │ SessionAuthority        │    │ GatewayInboundMixin     │   │ tui_gateway       │ │
│  │ (session_authority.py)  │    │ & GatewayBusyMixin      │   │ (server.py/ws.py) │ │
│  │ - Admission fencing     │    │ - 5-layer AuthZ         │   │ - Non-session RPC │ │
│  │ - Per-session FIFO      │    │ - 2-level Busy Guard    │   │ - Contracts/Schema│ │
│  │ - Local canonical verbs │    │ - Canonical /slash table│   │ - ComputeHost     │ │
│  └────────────┬────────────┘    └────────────┬────────────┘   └─────────┬─────────┘ │
│               └──────────────────────────────┼──────────────────────────┘           │
│                                              ▼                                      │
│                    ProfileScope + RoutingIdentity (session_identity.py)             │
│                  + SessionStore 3-phase single-flight (gateway/session.py)          │
│                                              │                                      │
│                                              ▼                                      │
│     TurnRunner / _invoke_agent on _UnboundedThreadExecutor / ThreadPoolExecutor     │
│     ══════════════════════ NARROW WAIST: AIAgent (run_agent.py) ══════════════════  │
│                                              │                                      │
│                                              ▼                                      │
│   Async Callbacks via safe_schedule_threadsafe / GatewayStreamConsumer              │
│   └─► DeliveryRouter (gateway/delivery.py) ─► 21+ Platform Plugins & ACP Updates    │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

### Three Load-Bearing Cross-Surface Invariants

1. **Profile Multiplexing (`ProfileScope` & `RoutingIdentity`)**: Single-profile CLI resolves `--profile <name>` before heavyweight imports (`_apply_profile_override()` in `hermes_cli/main.py:L431-L509`) by mutating `os.environ["HERMES_HOME"]`. Conversely, a multiplexed gateway (`gateway.multiplex_profiles`) or multi-profile `serve` process **must never** mutate process-global `os.environ["HERMES_HOME"]` at turn time; instead, ingress locks a wire-invisible `_identity: RoutingIdentity` (`gateway/session_identity.py:L44-L87`), switches execution context via `_profile_runtime_scope` (`HERMES_HOME` override + `agent/secret_scope.py` fail-closed scoping + terminal policy), and persists `SessionEntry.transport_profile` so restarts do not cross-wire bots across profiles.
2. **Command Registry & Slash Parity (`COMMAND_REGISTRY`)**: Every user slash command (`/help`, `/new`, `/reset`, `/model`, `/stop`, `/steer`, `/queue`, `/goal`, `/loop`, `/compress`, `/undo`, `/retry`, etc.) is defined **once** in `COMMAND_REGISTRY` (`hermes_cli/commands.py:L86-L336`). Platform menus, CLI `_SLASH_DISPATCH`, `GatewaySlashCommandsMixin`, `GatewayBusySessionMixin._busy_slash_route`, `gateway/session_commands.py`, `acp_adapter/gateway_commands.py`, and Electron `DESKTOP_COMMAND_SPECS` all project from this single registry—avoiding duplicate multi-branch `if/elif` chains.
3. **Two-Level Message Guard & 4 Streaming Invariants**: Interactive turns never stall silently or corrupt streaming drafts. Busy platforms enforce a two-level guard (`BasePlatformAdapter.handle_message` Level 1 + `GatewayBusySessionMixin._busy_slash_route` Level 2), while `GatewayStreamConsumer` (`gateway/stream_consumer.py`) enforces `draft_stream_is_message = True`, never clearing live text with placeholder chrome on retry/compaction, suppressing internal auxiliary status regexes (`_TELEGRAM_NOISY_STATUS_RE`), and resetting/preserving segments cleanly across `tool_progress`.

---

## 2. Complete Module Coverage Table

*(All LOC counts, line ranges, class/function names, and package inventories reflect direct reads and AST/filesystem inspection of `hermes-agent-src`.)*

### 2.1 Root CLI & `hermes_cli` Package (Selected Core Modules; 943 files in subtree)

| Module Path | LOC | Architectural Role | Key Classes / Functions & Verified Line Ranges |
| :--- | :---: | :--- | :--- |
| `cli.py` | 1820 | Classic interactive CLI harness (`HermesCLI` composed of 18 mixins) | `HermesCLI` (`L886`), `_AsyncHttpxDelNeuter` (`L358-L389`), `_run_cleanup` (`L471-L500`), `_cleanup_worktree` (`L550-L595`), `_detect_light_mode` (`L603-L612`), `_replay_output_history` (`L650-L692`), `_SLASH_DISPATCH` (`L1124-L1141`), `process_command` (`L1165-L1216`), `_process_unregistered_slash` (`L1218-L1247`), `_run_quick_command` (`L1249-L1293`), `_run_skill_slash_command` (`L1337-L1364`), `HermesCLI.run` (`L1434-L1541`), `main` (`L1698-L1820`) |
| `hermes_cli/main.py` | 3316 | Canonical `hermes` entrypoint, pre-import profile & recovery hooks, fast launchers, argparse dispatch | `_argv_is_gateway_run` (`L63`), `_exit_after_oneshot` (`L77`), `_suppress_mouse_residue_early` (`L226-L244`), `_under_gateway_supervisor` (`L370-L398`), `_apply_profile_override` (`L431-L509`), `_BUILTIN_SUBCOMMANDS` (`L2512-L2530`), `_prepare_agent_startup` (`L2624-L2705`), `_try_fast_serve_launch` (`L2799-L2835`), `_try_fast_chat_launch` (`L2838-L2888`), `_try_termux_fast_cli_launch`/`_tui_launch` (`L2891-L2979`), `_build_cli_parser` (`L3042-L3150`), `main` (`L3200-L3299+`) |
| `hermes_cli/commands.py` | 659 | Single source of truth for slash commands across CLI, Gateway, TUI, Desktop, ACP | `CommandDef` (`L45-L81`), `COMMAND_REGISTRY` (`L86-L336`), `RETIRED_COMMANDS` (`L384-L412`), `normalize_command_name`/`resolve_command`/`registered_command_key` (`L415-L443`), `GATEWAY_KNOWN_COMMANDS` (`L522-L524`), `ACTIVE_SESSION_BYPASS_COMMANDS` (`L547-L548`), `is_interrupt_then_dispatch`/`should_bypass_active_session` (`L551-L571`), `FOLDED_PERMISSION_FORMS` (`L602-L604`), `gateway_help_lines` (`L616-L639`) |
| `hermes_cli/config.py` | 3741 | Config loading/caching, atomic comment-preserving YAML writes, `.env` write denylist, install detection | `InvalidUserConfigError` (`L79-L80`), `validate_env_var_name_for_write` (`L147-L160`), `detect_install_method` (`L259-L306`), `require_parseable_user_config` (`L433-L465`), `ensure_hermes_home` (`L564-L578`), `_set_nested` (`L643-L760`), `atomic_config_write` (`L1823-L1834`), `atomic_config_replace` (`L1836-L1842`), `load_config` (`L1844-L1849`), `load_config_readonly` (`L1851-L1855`), `TERMINAL_CONFIG_ENV_MAP` (`L1880-L1893`), `save_config` (`L2234+`) |
| `hermes_cli/config_defaults.py` | 3046 | Default configuration trees and env var declarations | `DEFAULT_CONFIG`, `OPTIONAL_ENV_VARS` |
| `hermes_cli/profiles.py` | 2342 | Isolated multi-instance `HERMES_HOME` profiles (`default` + `profiles/<name>`) | `PROFILE_CREDENTIAL_PATHS` (`L165-L192`), `ProfileInfo` (`L660-L694`), `ProfileIdentitySettlementPending` (`L1680-L1696`), `normalize_profile_name`/`validate_profile_name`/`get_profile_dir` (`L371-L455`), `profile_is_standalone`/`profile_is_parked`/`profiles_to_serve` (`L1028-L1125`), `create_profile` (`L1340-L1430`), `delete_profile` (`L1699-L1801`), `export_profile`/`import_profile` (`L2118-L2190`), `rename_profile` (`L2206-L2309`), `resolve_profile_env` (`L2325-L2342`) |
| `hermes_cli/gateway.py` | 5572 | `hermes gateway` subcommands (`run`, `ensure`, `attach`, `stop`, `install`, `migrate`, `status`) | `GatewayRuntimeSnapshot` (`L88-L101`), `ProfileGatewayProcess` (`L105-L109`), `WindowsGatewayService` (`L113-L123`), `_get_service_pids` (`L126-L215`), `UserSystemdUnavailableError` (`L2259-L2261`), `SystemScopeRequiresRootError` (`L2264-L2269`) |
| `hermes_cli/gateway_agent.py` | 800+ | Client-side adapter backing `HermesCLI` over `SessionAuthority` (`prompt.submit`, `session.interrupt`, `session.steer`) | `_CompressorView` (`L53-L62`), `_Turn` (`L65-L86`), `GatewayAgent` (`L89+`) |
| `hermes_cli/web_server.py` | 400+ | FastAPI dashboard/headless REST+WS server, session token auth, host-header guard, desktop cron ticker | `_start_desktop_cron_ticker` (`L95-L180`), `app` (`L213`), `_has_valid_session_token` (`L302-L313`), `_require_token` (`L333-L358`), `host_header_middleware` (`L391-L400+`) |
| `hermes_cli/web_routers/*` | 42 files | Domain REST routers (`sessions`, `config`, `cron`, `skills`, `profiles`, `oauth`, `pty`, `kanban`, etc.) | Mounted onto FastAPI `app` in `web_server.py`; gated by `_require_token` / `HERMES_SERVE_HEADLESS` |
| `hermes_cli/cli_tui_mixin.py` & `cli_commands_mixin.py` | 2284 / 1901 | `prompt_toolkit` key bindings/overlays & interactive CLI slash handlers | `CLITuiMixin` (`L95-L2284`), `CLICommandsMixin` (`L389-L1901`) |
| `hermes_cli/gateway_windows.py` | 1994 | Windows gateway service via Scheduled Task + Startup-folder fallback | `_launcher_owned_exit_line` (`L79`), `_decode_schtasks_output` (`L116`) |
| `hermes_cli/update_cmd.py` & `update_cmd_fleet.py` | 1978 / 1931 | 6-stage transactional `hermes update` (`plan → snapshot → apply → restart → verify → report`) + fleet restart | `_CheckoutPlan` (`L1305-L1318`), `_UpdateOptions` (`L1492-L1502`), `_GatewayRestartOutcome` (`L1521-L1571`) |
| `hermes_cli/main_desktop.py` | 1967 | Electron Desktop build, stage-and-swap pack, integrity gate, OS signing | `_desktop_dist_exists` (`L33`), `_renderer_bundle_dir` (`L38`), `_packaged_node_pty_missing` (`L89`) |
| `hermes_cli/kanban_db.py` & `kanban_db_dispatch.py` | 4190 / 2731 | Cross-profile SQLite Kanban board & crash/orphan worker dispatcher circuit breaker | `Task` (`L596-L660`), `Run` (`L682-L715`), `Comment` (`L719-L731`), `Event` (`L757-L772`), `DispatchResult` (`L59-L121`), `_CrashSweep` (`L1121-L1131`) |

### 2.2 `gateway` Core, Session Authority, Streaming & Adapters (440+ Python modules)

| Module Path | LOC | Architectural Role | Key Classes / Functions & Verified Line Ranges |
| :--- | :---: | :--- | :--- |
| `gateway/run.py` | 4973 (raw) | Gateway orchestrator (`GatewayRunner` composing 19 mixins) & runtime entry | `_AGENT_CACHE_MAX_SIZE=128` (`L54`), `_TELEGRAM_NOISY_STATUS_RE` (`L79-L100+`), `MultiplexConfigError` (`L1498-L1500`), `HygieneTurnHoldExceeded` (`L1503-L1505`), `_multiplex_profile_homes` (`L1508-L1516`), `_cron_profile_gate` (`L1537-L1555`), `GatewayRunner` (`L3159-L4946`), `start_gateway` (`L4821-L4825`), `main` (`L4841-L4924`), `_exit_after_graceful_shutdown` (`L4927-L4946`) |
| `gateway/run_bootstrap.py` | 1083 (raw) | Startup phases, `STOP_PATH_MODULES` preloader, instance replacement, deferred DB integrity scan | `_start_deferred_state_db_integrity_check` (`L15-L27`), `STOP_PATH_MODULES` (`L41-L55`), `preload_stop_path_modules` (`L58-L65`), `_start_gateway_replace_existing_instance` (`L67-L100+`) |
| `gateway/run_adapters.py` | 1836 | Platform adapter connect/disconnect bounded lifecycle, multiplex connect, systemd readiness | `UNRESOLVED_PROFILE_HOME` (`L54-L65`), `GatewayAdapterLifecycleMixin` (`L68-L1978`) |
| `gateway/run_inbound.py` | 1841 | Inbound pipeline: admission, `/estop`, clarification reply, command resolution, skill rewrite, dispatch | `GatewayInboundMixin` (`L77-L1979`), `_hm_admit_event` (`L151-L256`), `_hm_estop_gate` (`L286-L312`), `_hm_clarify_reply` (`L383-L450+`), `_hm_resolve_command` (`L901-L951`), `_hm_dispatch_canonical_command` (`L1077-L1092`), `_hm_skill_slash_rewrite` (`L1143-L1202`), `_hm_authority_admission` (`L1296-L1323`), `_handle_message` (`L1357-L1481`), `_prepare_inbound_message_text` (`L1785-L1817`) |
| `gateway/run_busy.py` | 1601 | Per-session FIFO overflow queue, busy-session slash routing, slash confirmation tokens | `GatewayBusySessionMixin` (`L105-L1759`), `_busy_slash_route` (`L1152-L1174`), `_busy_stop_command`..`_busy_loop_command` (`L1188-L1434`), `_check_slash_access` (`L1436-L1457`), `_maybe_confirm_destructive_slash`/`_request_slash_confirm` (`L1623-L1750`) |
| `gateway/run_turn.py` | 1965 | Turn orchestration: profile scoping, optional SSE proxy vs local `AIAgent` run, interrupt monitor | `GatewayTurnMixin` (`L150-L2117`), `_handle_message_with_agent` (`L167-L276`), `_profile_scope_for_source` (`L278-L289`), `_run_agent` (`L773-L780`), `_run_agent_display_settings` (`L782-L900`), `_run_agent_build_turn_context` (`L910-L951`), `_run_agent_monitor_for_interrupt` (`L1165-L1193`) |
| `gateway/run_turn_runner.py` | 1530 | Per-turn execution wrapper bridging `AIAgent` callbacks to `GatewayStreamConsumer` and background reviews | `TurnRunner` (`L251-L1614`), `_setup_stream_consumer` (`L308-L435`), `_make_bg_review_callbacks` (`L470-L530`), `_wire_turn_agent_callbacks` (`L546-L636`) |
| `gateway/session.py` | 1568 (raw) | Canonical session records, PII-hashed logging, key formatting, 3-phase single-flight `SessionStore` | `SessionSource` (`L69-L174`), `SessionContext` (`L178-L203`), `build_session_context_prompt` (`L390-L477`), `SessionEntry` (`L496-L642`), `build_session_key` (`L749-L795`), `_SessionFlight` (`L798-L802`), `AsyncSessionStore` (`L844-L858`), `SessionStore` (`L861-L1547`), `get_or_create_session` (`L978-L1154`), `switch_session` (`L1442-L1511`) |
| `gateway/session_identity.py` | 305 | Multiplex routing identity (`RoutingIdentity`), profile binding & legacy key restoration | `IdentityUnresolved` (`L37-L40`), `RoutingIdentity` (`L44-L87`), `receiving_bridge_home` (`L96-L104`), `transport_profile_of` (`L120-L132`), `replace_source` (`L135-L144`), `canonical_identity` (`L152-L169`), `restore_identity` (`L172-L217`), `resolve_identity` (`L220-L300+`) |
| `gateway/session_authority.py` | 1516 | Single authoritative session ownership, admission fencing, lane naming & attachment | `SessionAuthority` (`L159-L1522`), `authorize` (`L225-L261`), `_require_admission_open` (`L263-L272`), `logical_owner`/`physical_target` (`L287-L297`), `register`/`name_lane` (`L299-L338`), `attach` (`L381-L429`) |
| `gateway/delivery.py` | 376 (raw) | Explicit egress routing, cron/subagent delivery targeting, silence-narration loop break, DM topic create | `MAX_PLATFORM_OUTPUT=4000`, `PartialDeliveryError`, `resolve_delivery_transport` (`L66-L83`), `prime_revived_egress` (`L86-L93`), `DeliverySendError` (`L123-L134`), `DeliveryTarget` (`L138-L178`), `DeliveryRouter` (`L204-L376`) |
| `gateway/config.py` | 1015 (raw) | `GatewayConfig` & dynamic `Platform` enum scanning `plugins/platforms/*` via `_missing_` | `Platform` (`L247-L334`), `_add_pseudo_member` (`L304-L310`), `_scan_bundled_plugin_platforms` (`L313-L333`), `platform_value` (`L336-L340`) |
| `gateway/platforms/base.py` | 4641 (raw) | Shared adapter base: message debouncing, formatting, chunking, two-level busy intercept, media send | `SendResult` (`L1560-L1574`), `EphemeralReply` (`L1641-L1656`), `merge_pending_message_event` (`L1659-L1703`), `BasePlatformAdapter` (`L1772-L4641`), `_canonicalize` (`L2311-L2333`), `_enqueue_text_event`/`_flush_text_batch` (`L2428-L2492`), `handle_message` (`L3851-L3890`), `_handle_message_while_active` (`L3914-L4010`), `_deliver_media_attachments` (`L4063-L4100+`) |
| `gateway/platforms/*` | 32 files | Core adapters (`api_server.py` 3699 LOC, `webhook.py` 1026 LOC, `msgraph_webhook.py` 341 LOC) & shared helpers | Includes OpenAI-compatible & response API routes (`api_server_openai_routes.py` 1507 LOC, `api_server_runs.py` 1429 LOC) |
| `gateway/relay/*` | 17 files | Experimental Relay connector (`adapter.py` 2040 LOC, `ws_transport.py` 1022 LOC, `egress.py` 500 LOC) | Bridges remote bot platforms over relay WebSocket link with Discord interaction & media support |
| `gateway/stream_consumer*.py` | 8 files | Buffered live streaming (`stream_consumer.py` 1064 LOC), TTS streaming (`214 LOC`), `<think>` stripping, redaction, ceiling | Enforces `draft_stream_is_message = True` and preserves streamed segments across tool calls |
| `gateway/session_*.py` | ~110 files | Modularized local/hosted session controllers, commands, mutations, controls, approvals, workers | `session_commands.py` (`510`), `session_config.py` (`214`), `session_mutations.py` (`454`), `session_controls.py` (`1005`), `session_local.py` (`590`), `session_hosted_*.py`, `session_managed_worker.py` (`730`) |
| `gateway/slash_commands*.py` | 7 files | Messaging-surface slash command table & implementations (model, goals, login, session, status) | `slash_commands.py` (`1401`), `slash_commands_model.py` (`1060`), `slash_commands_session.py` (`1350`), `slash_commands_status.py` (`743`) |
| `gateway/control_socket.py`, `host_attach.py`, `host_rendezvous.py` | 558 / 348 / 666 | Same-user OS control socket, ticket vending, profile-to-host rendezvous | POSIX `SO_PEERCRED`/`getpeereid` (mode `0600`) & Windows Named Pipe SID verification |
| `plugins/platforms/*` | 22 subdirs | Bundled platform adapter plugins (`a2a`, `bluebubbles`, `buzz`, `discord`, `email`, `google_chat`, `irc`, `line`, `matrix`, `mattermost`, `ntfy`, `photon`, `raft`, `signal`, `simplex`, `slack`, `sms`, `teams`, `telegram`, `whatsapp`, `whatsapp_cloud`, etc.) | Dynamically loaded into `Platform` enum via `Platform._scan_bundled_plugin_platforms` (`gateway/config.py:L313`) |

### 2.3 `tui_gateway`, `ui-tui`, `acp_adapter`, `bots`, & `apps/desktop`

| Package / Module | LOC | Architectural Role | Key Classes / Functions / Contracts |
| :--- | :---: | :--- | :--- |
| `tui_gateway/server.py` | 1670 (2000+ raw) | Core JSON-RPC dispatcher, 8-worker `_pool` for `_LONG_HANDLERS`, `@_profile_scoped` decorator, split `.register()` modules | `_DropTransport`/`StdioTransport`, `_profile_home`, `ProfileUnavailableError`, `@_profile_scoped` (`L440-L504`), `write_json`/`_emit` (`L557-L588`), `_start_usage_ticker` (`L1856-L1879`), `_PENDING_INPUT_COMMANDS` (`L1916-L1919`), `.register()` wiring (`L1959-L1999`) |
| `tui_gateway/ws.py` | 771 (raw) | Starlette/FastAPI WebSocket adapter (`/api/ws`) reusing `server.dispatch` & heartbeating scale-to-zero | `_note_dashboard_client_activity` (`L50-L70`), `_sanitize_ws_text` (`L73-L82`), `_WS_WRITE_TIMEOUT_S=10.0` (`L87`), `_WS_SEND_DEADLINE_S=30.0` (`L94`), `_WS_DISPATCH_QUEUE_MAX=256` (`L100`) |
| `tui_gateway/prompt_turn.py` | 1200 | Synchronous/executor turn lifecycle inside `tui_gateway` (attachment materialization, out-of-band adoption, `AIAgent` turn invocation) | `_TurnRun` (`L490-L511`), `_adopt_out_of_band_turns` (`L514-L615`), `_prepare_turn_input` (`L676-L752`), `_invoke_agent` (`L755-L838`), `_complete_turn_payload` (`L943-L1000+`) |
| `tui_gateway/compute_host.py`, `compute_host_bridge.py`, `host_supervisor.py` | 559 / 412 / 491 | `dashboard.turn_isolation` child process isolation for turns | Isolates heavy turn execution & restarts cleanly on crashes/config deltas |
| `tui_gateway/contracts/*.py` | 25 files | Pydantic wire schemas & method registry generating `apps/shared/src/gateway-contract.generated.ts` | `CANONICAL_METHODS`, `canonical.py` (`510`), `events.py` (`617`), `sessions.py` (`540`), `tools_mcp_plugins.py` (`706`) |
| `tui_gateway/methods_*.py` | 29 files | RPC method groups (`session`, `prompt`, `tools`, `config`, `connectors`, `profiles`, `groups`, `voice`, `slash`, etc.) | Registered via `register(reg)` table onto `tui_gateway.server` |
| `acp_adapter/entry.py` | 230 (raw) | `hermes-acp` CLI launcher (redirects non-ACP flags to `hermes_cli.main`, keeps `stdout` pure JSON-RPC) | `main()` (`L163-L227`) |
| `acp_adapter/server.py` | 1164 (raw) | ACP `Agent` server + canonical gateway projection switch | `HermesACPAgent.__new__` (`L285-L289`), `_switch_model` (`L349-L407`), `_register_session_mcp_servers` (`L470-L518`), `prompt` (`L869-L934`), `_run_agent_turn` (`L805-L867`), `_wire_turn_callbacks` (`L947-L997`), `_finish_turn` (`L999-L1077`) |
| `acp_adapter/gateway_server.py` | 1159 | Default `GatewayACPAgent` projecting ACP sessions directly onto `hermes-gateway-v1` WS | `connect_gateway`, `session.create`, `session.resume`, `session.mutate`, `prompt.cancel` / `session.interrupt` |
| `acp_adapter/gateway_commands.py` | 295 (raw) | ACP slash routing onto gateway (`ROUTES` table, `_steer`, `_mutate`, `_discard_unknown`, `_forward` → `slash.exec`) | `CommandRefused` (`L17`), `run_command` (`L21-L30`), `_steer` (`L158-L187`), `_mutate` (`L190-L207`), `_UNCHANGED` (`L218-L223`) |
| `acp_adapter/session.py` | 707 (raw) | In-process ACP session state cache & `SessionStore` SQLite persistence | `SessionState` (`L188-L209`), `SessionManager` (`L212-L707`) with `_restore_lock`, `TranscriptView.DISPLAY` |
| `acp_adapter/events.py` & `permissions.py` | 245 / 126 | Thread-to-asyncio ACP `session/update` notifications & approval bridging | `_send_update` (`L55-L67`), `AssistantMessageIdAllocator` (`L185-L217`), `_OPTION_ID_TO_HERMES`, `await_permission`, `make_approval_callback` |
| `bots/*` & `bots/desktop/*` | 19 files | Managed autonomous bots/subagent workspaces: VNC/sandbox desktop (`runtime.py` 793 LOC, `sandbox_host.py` 304 LOC) & DM/relay coordination (`dm_delivery.py` 776 LOC, `relay.py` 559 LOC, `roster_probe.py` 403 LOC) | Powers `session_managed_worker.py` and hosted rooms |
| `ui-tui/src/*` | 70+ runtime files | Node/Ink React TUI frontend (`entry.tsx`, `useMainApp.ts` 1393 LOC, `createGatewayEventHandler.ts` 1562 LOC, `turnController.ts` 1006 LOC, `useSessionLifecycle.ts` 716 LOC) | Launched by `hermes --tui` or embedded inside Web Dashboard `/chat` PTY |
| `apps/desktop` | Electron + React app | Desktop shell (`electron/`), React renderer (`src/`), `desktop-slash-registry.json`, Bot Mode UI | Attaches to local gateway via `hermes gateway ensure --json` + private HTTP ticket (`X-Hermes-Gateway-Ticket`) |

---

## 3. Line-by-Line Deep Walkthrough of Primary Modules

### 3.1 Entrypoints & Classic Interactive Harness (`hermes_cli/main.py` & `cli.py`)

#### Boot Sequence & Pre-Import Constraints (`hermes_cli/main.py`)
`hermes_cli/main.py` acts as a fast-path-preserving router whose top lines intentionally execute **before** heavy imports (`agent/`, `litellm`, `prompt_toolkit`):
1. **Interrupted Update Recovery**: Runs `_early_recovery.restore_interrupted_pull()` immediately so failed package updates rollback cleanly.
2. **Watchdog & Telemetry**: `_argv_is_gateway_run()` (`L63`) checks subcommands cleanly and arms the startup watchdog when entering `gateway run`; `_exit_after_oneshot()` (`L77`) terminates cleanly without awaiting dangling daemon threads; `_suppress_mouse_residue_early()` (`L226-L244`) neutralizes leaked terminal SGR mouse escape sequences.
3. **Profile Binding (`_apply_profile_override`, `L431-L509`)**: Parses `-p` / `--profile <name>` directly from `sys.argv` and exports `os.environ["HERMES_HOME"]` **prior to importing** any module that caches home paths (e.g., `cli.py`, `hermes_cli.config`). If `--profile` targets `hermes gateway run`, `_under_gateway_supervisor()` (`L370-L398`) enforces single-gateway-per-host supervision semantics.
4. **Fast Launches vs. Argparse Dispatch (`L2512-L3299+`)**:
   - `_BUILTIN_SUBCOMMANDS` (`L2512-L2530`) lists top-level CLI subcommands.
   - Zero-bloat fast paths avoid importing full CLI/LLM machinery: `_try_fast_serve_launch()` (`L2799-L2835`), `_try_fast_chat_launch()` (`L2838-L2888`), and `_try_termux_fast_cli_launch()` / `_tui_launch()` (`L2891-L2979` for `hermes --tui` and Termux Android terminal constraints).
   - `_prepare_agent_startup()` (`L2624-L2705`) initializes runtime paths/env and validates configuration before constructing `HermesCLI`.

#### `HermesCLI` Composition & Event Handling (`cli.py`)
- **HTTP Client Shutdown Hygiene**: `_AsyncHttpxDelNeuter` (`L358-L389`) patches `httpx.AsyncClient.__del__` so shutdown garbage collection doesn't throw closed-event-loop exceptions.
- **Process/Worktree Cleanup**: `_run_cleanup()` (`L471-L500`) and `_cleanup_worktree()` (`L550-L595`) dismantle transient git worktrees and background processes; `_detect_light_mode()` (`L603-L612`) probes `COLORFGBG` / theme flags; `_replay_output_history()` (`L650-L692`) replays persisted history on `--resume`.
- **18-Mixin Class Composition (`L886`)**:
  ```python
  class HermesCLI(
      CLIBacktrackMixin, CLIInitMixin, CLITuiRuntimeMixin, CLIProcessNotificationsMixin,
      CLIAgentSetupMixin, CLICommandsMixin, CLIBillingMixin, CLITuiMixin,
      CLIStatusBarMixin, CLIVoiceMixin, CLIModelSwitchMixin, CLISessionMixin,
      CLIStreamMixin, CLIModalMixin, CLITerminalMixin, CLIInfoMixin,
      CLILoopsMixin, CLIChatTurnMixin
  ):
  ```
- **Transport Detachment (`hermes_cli/gateway_agent.py`)**: Interactive `HermesCLI` delegates live turn execution, compression (`_CompressorView`, `L53-L62`), interrupts, and steering to `GatewayAgent` (`L89+`), which talks JSON-RPC (`prompt.submit`, `session.interrupt`, `session.steer`, `session.mutate`, `image.attach_bytes`) to the gateway's `SessionAuthority` over `/api/ws`.
- **Command Routing (`L1124-L1398`)**:
  - `_SLASH_DISPATCH` (`L1124-L1141`) is a flat dispatch dictionary mapping command keys to `CLICommandsMixin` handlers.
  - `process_command()` (`L1165-L1216`) resolves aliases via `resolve_command()`, guards retired commands, dispatches registered keys, or falls through to `_process_unregistered_slash()` (`L1218-L1247`) which expands skill invocations (`_run_skill_slash_command`, `L1337-L1364`; `_expand_slash_prefix`, `L1366-L1398`).
  - `HermesCLI.run()` (`L1434-L1541`) runs the interactive prompt-toolkit event loop; `main()` (`L1698-L1820`) builds via `_build_cli_from_args()` (`L1544-L1625`) or falls back to `_run_legacy_gateway()` (`L1628-L1638`).

---

### 3.2 Slash Command Governance & Cross-Surface Parity (`hermes_cli/commands.py`)

Every Hermes surface derives its command set from `hermes_cli/commands.py`:
- **`CommandDef` (`L45-L81`)**: Dataclass defining canonical `name`, `aliases`, `description`, `usage`, `category`, `surfaces` (e.g., `cli`, `tui`, `gateway`, `desktop`, `telegram`), permission/gateway exposure flags, and interruption hints.
- **`COMMAND_REGISTRY` (`L86-L336`)**: Authoritative collection of `CommandDef` entries generating:
  - `GATEWAY_KNOWN_COMMANDS` (`L522-L524`) — exact command set exposed/recognized by messaging platforms.
  - `ACTIVE_SESSION_BYPASS_COMMANDS` (`L547-L548`) — commands permitted to bypass the busy-turn lock (`should_bypass_active_session()`, `is_interrupt_then_dispatch()`, `L551-L571`).
  - `FOLDED_PERMISSION_FORMS` (`L602-L604`) — normalizes permission command variations across TUI/gateway/ACP.
  - `gateway_help_lines()` (`L616-L639`) — dynamically builds `/help` output directly from registry metadata.
- **`RETIRED_COMMANDS` (`L384-L412`)**: Maps legacy/removed commands to explicit user-facing migration explanations when resolved via `normalize_command_name()` / `resolve_command()` / `registered_command_key()` (`L415-L443`).

---

### 3.3 Configuration Architecture & Atomic Persistence (`hermes_cli/config.py`)

Hermes enforces a **three-loader separation** across `config.py`, `cli_config_load.py`, and `config_effective.py`:
1. `load_cli_config()`: `load_config()` overlaid with CLI-specific defaults (`_CLI_DEFAULTS`).
2. `load_config()` (`hermes_cli/config.py:L1844-L1849`) & `load_config_readonly()` (`L1851-L1855`): Merges `DEFAULT_CONFIG` (`config_defaults.py`), user `config.yaml`, and managed scope overlay, with `${ENV_VAR}` expansion. Results are cached under `_CONFIG_LOCK` (`threading.RLock`, `L170-L187`) keyed on file stat signatures (`_LOAD_CONFIG_CACHE` / `_RAW_CONFIG_CACHE`). Note: `load_config()` returns a defensive `deepcopy`, while `load_config_readonly()` skips the deepcopy for read-only hot paths (~half the ~265 us cache-hit cost; mutating its return corrupts the process-wide cache).
3. `load_user_config_effective()`: Loads user YAML + managed overlay + env expansion **with no defaults injected**, used by `gateway`, `cron`, and `tui_gateway` so unset fields accurately reflect user absence rather than default masking.

#### Write Safety & Credential Boundaries (`hermes_cli/config.py`)
- **One Writer Seam (`L1823-L1842`)**: All config mutations flow through `atomic_config_write()` (`allow_omissions=False`, preserving every existing key and `ruamel.yaml` comments) or `atomic_config_replace()` (`allow_omissions=True` for intentional deletions). Both enforce `require_parseable_user_config()` (`L433-L465`) so a corrupted YAML file on disk is never silently overwritten with `{}`.
- **Dotted-Path Ambiguity Protection (`L643-L760`)**: `_split_key_path()`, `_greedy_literal_match()`, `_phantom_sibling()`, and `_set_nested()` safely address dotted keys (such as literal platform or model keys containing `.`) without clobbering siblings.
- **`.env` Injection Guard (`L100-L160`)**: `_ENV_VAR_NAME_DENY_PREFIXES` and `_ENV_VAR_NAME_DENYLIST` block dangerous OS/runtime variables from being persisted via `validate_env_var_name_for_write()` (`L147-L160`) (preventing arbitrary runtime loader/path overrides via Web/RPC config writes).
- **Terminal Environment Projection (`L1880-L1893`)**: `TERMINAL_CONFIG_ENV_MAP` translates `terminal.*` YAML keys cleanly to `TERMINAL_ENV` / `TERMINAL_<KEY>` env vars read by `tools.terminal_tool`.

---

### 3.4 Multi-Instance Profiles & Multiplex Routing (`hermes_cli/profiles.py`, `gateway/session_identity.py`)

- **Isolation Layout**: `default` lives directly under `~/.hermes` (`_get_profiles_root`, `L292-L295`), while named profiles reside at `~/.hermes/profiles/<name>/` (`normalize_profile_name`, `validate_profile_name`, `get_profile_dir`, `L371-L455`). Each directory encapsulates its own `.env`, `config.yaml`, `state.db`, `sessions/`, `skills/`, and `cron/`.
- **Credential Hygiene (`L165-L218`)**: `PROFILE_CREDENTIAL_PATHS` (`L165-L192`) and `profile_path_is_private()` / `profile_path_contains_private_store()` segregate non-exportable secrets so `export_profile()` / `import_profile()` (`L2118-L2190`) and `create_profile(clone_from=...)` (`L1340-L1430`) exclude private auth/bot tokens unless explicitly configured.
- **Lifecycle Operations**: `ProfileInfo` (`L660-L694`), `profile_is_standalone()` / `profile_is_parked()` / `profiles_to_serve()` (`L1028-L1125`) determine which profiles the single multiplexed host gateway owns. `rename_profile()` (`L2206-L2309`) and `delete_profile()` (`L1699-L1801`) coordinate identity settlement locks (`ProfileIdentitySettlementPending`, `L1680-L1696`) so live gateway sessions never write into stale paths.
- **Zero-Mutation Multiplex Identity (`gateway/session_identity.py`)**:
  - `RoutingIdentity` (`L44-L87`) carries profile binding bound once at message ingress (`canonical_identity`, `L152-L169`; `resolve_identity`, `L220-L300+`).
  - Attached to inbound events/sources using `replace_source()` (`L135-L144`) as wire-invisible `_identity`, preventing client spoofing.
  - `restore_identity()` (`L172-L217`) recovers binding from persisted `SessionEntry.transport_profile` on gateway restart or session resume so a resumed Telegram/Discord chat keeps hitting the exact receiving bot profile (`receiving_bridge_home`, `L96-L104`; `transport_profile_of`, `L120-L132`).

---

### 3.5 Gateway Runner & Turn Execution Engine (`gateway/run*.py`)

#### Orchestrator & Boot (`gateway/run.py`, `gateway/run_bootstrap.py`, `gateway/run_adapters.py`)
`GatewayRunner` (`gateway/run.py:L3159-L3165`) composes **19 mixins**:
`GatewayAuthorizationMixin`, `GatewayKanbanWatchersMixin`, `GatewaySlashCommandsMixin`, `GatewayVoiceMixin`, `GatewayAdapterLifecycleMixin`, `GatewayTopicThreadsMixin`, `GatewayTurnMixin`, `GatewayShutdownMixin`, `GatewayBusySessionMixin`, `GatewayConfigLoadersMixin`, `GatewayStartupMixin`, `GatewaySessionWatchersMixin`, `GatewayNotificationsMixin`, `GatewayInboundMixin`, `GatewayGoalsMixin`, `GatewayAgentCacheMixin`, `GatewayRuntimeInitMixin`, `GatewayProfileReconcileMixin`, `GatewayPluginRewireMixin`.

Key lifecycle mechanics:
- **In-Place Upgrade Safety (`gateway/run_bootstrap.py:L41-L65`)**: `STOP_PATH_MODULES` preloads 36 modules at startup via `preload_stop_path_modules()` so a graceful shutdown after `hermes update` (which swaps files on disk underneath a running daemon) never imports mismatched new module graphs.
- **Single-Host Ownership & `--replace` (`gateway/run.py:L4584-L4682`, `gateway/run_bootstrap.py:L67-L100+`)**: `_claim_host_gateway_role()` claims the host gateway lock. `_start_gateway_replace_existing_instance()` validates PID ownership (`_replace_target_belongs_to_other_profile`) and flushes disk stamps before exit (`_exit_after_graceful_shutdown`, `gateway/run.py:L4927-L4946`) because `os._exit()` bypasses queued cleanup writers.
- **Deferred SQLite Scan (`gateway/run_bootstrap.py:L15-L27`)**: `_start_deferred_state_db_integrity_check()` runs SQLite `quick_check` on a background context thread (`spawn_context_thread`) rather than blocking the asyncio event loop during local listener boot.
- **Agent Cache Bounds (`gateway/run.py:L54-L55`)**: Per-session `AIAgent` instances are cached up to `_AGENT_CACHE_MAX_SIZE = 128` and `_AGENT_CACHE_IDLE_TTL_SECS = 3600.0` (with config keys in `_CACHE_BUSTING_CONFIG_KEYS`, `L3880-L3896`, triggering invalidation on hot reload).
- **Adapter Connect Timeouts (`gateway/run.py:L56-L66`)**: Default platform connect cap is `_PLATFORM_CONNECT_TIMEOUT_SECS_DEFAULT = 30.0`, while Telegram cold-start gets `_TELEGRAM_INITIAL_CONNECT_TIMEOUT_SECS_DEFAULT = 45.0` before falling back to background reconnect (`_TELEGRAM_CONNECT_TIMEOUT_SECS_DEFAULT = 180.0`) so an unreachable Telegram API cannot stall Slack/Discord/local WS readiness.
- **Multiplex Fault Classification (`gateway/run.py:L1498-L1505`)**: `MultiplexConfigError` propagates to the startup guard instead of being retried as transient adapter noise; `HygieneTurnHoldExceeded` handles mid-stream compaction hold exhaustion cleanly without falsely tripping timeout/failure cooldowns.

#### Inbound Admission, Two-Level Busy Guard & Turn Execution (`run_inbound.py`, `run_busy.py`, `run_turn.py`, `run_turn_runner.py`)
1. **Inbound Pipeline (`gateway/run_inbound.py:L151-L1817`)**:
   `_handle_message()` (`L1357-L1481`) pipelines events strictly in order:
   - `_hm_admit_event()` (`L151-L256`) — validates source, dedupe, mute/bot-loop guard, and 5-layer authorization (`GatewayAuthorizationMixin`).
   - `_hm_estop_gate()` (`L286-L312`) — emergency kill-switch interception.
   - `_hm_clarify_reply()` (`L383-L450+`) — resolves pending clarification tool prompts.
   - `_hm_resolve_command()` (`L901-L951`) & `_hm_dispatch_canonical_command()` (`L1077-L1092`) — dispatches slash commands, or `_hm_skill_slash_rewrite()` (`L1143-L1202`) converts `/<skill>` into skill-prefixed user turns.
   - `_hm_authority_admission()` (`L1296-L1323`) — registers the turn with `SessionAuthority`.
2. **Busy-Session Contention (`gateway/run_busy.py:L105-L1759`)**:
   - `_busy_slash_route()` (`L1152-L1174`) handles Level-2 busy commands directly while a turn runs: `/stop` (`_busy_stop_command`), `/new` (`_busy_new_command`), `/queue` (`_busy_queue_command`), `/steer` (`_busy_steer_command`), `/goal` (`_busy_goal_command`), `/loop` (`_busy_loop_command`, `L1188-L1434`).
   - Destructive slash actions trigger `_maybe_confirm_destructive_slash()` / `_request_slash_confirm()` (`L1623-L1750`).
   - Pending prompts FIFO-queue cleanly (`_enqueue_fifo` / `_promote_queued_event` / `_rescue_orphaned_overflow`).
3. **Turn & Streaming Bridge (`gateway/run_turn.py:L150-L1193`, `gateway/run_turn_runner.py:L251-L636`)**:
   - `_profile_scope_for_source()` (`L278-L289`) enters `_profile_runtime_scope` (enforcing fail-closed `agent/secret_scope.py` when multiplexed).
   - `_handle_message_with_agent()` (`L167-L276`) routes either through an external SSE proxy path (`L650-L771`, capped at `_GATEWAY_PROXY_SSE_BUFFER_MAX_CHARS = 16 * 1024 * 1024`) or local `TurnRunner` (`_run_agent`, `L773-L780`).
   - `TurnRunner` wires `GatewayStreamConsumer` (`_setup_stream_consumer`, `L308-L435`), background-process review hooks (`_make_bg_review_callbacks`, `L470-L530`), and `AIAgent` callbacks (`_wire_turn_agent_callbacks`, `L546-L636`).
   - Status messages matching `_TELEGRAM_NOISY_STATUS_RE` (`gateway/run.py:L79-L100+`) — auxiliary model warnings, compression retries, heartbeat ticks — are filtered out of chat transcripts, while `_run_agent_monitor_for_interrupt()` (`gateway/run_turn.py:L1165-L1193`) propagates `request_hard_interrupt()` into active loops.

---

### 3.6 Session Authority, Persistence & Egress Delivery (`gateway/session*.py`, `delivery.py`, `platforms/base.py`)

#### Single-Flight `SessionStore` & CAS Switching (`gateway/session.py`)
- **PII Protection**: Logs and keys hash user/chat identifiers via `_hash_id()` / `_hash_sender_id()` / `_hash_chat_id()`.
- **Canonical Key Format (`build_session_key`, `L749-L795`)**:
  - Namespace is `main` for default profile, `main~` for a literal profile named `"main"` (collision avoidance), or `<profile_name>` otherwise: `agent:{ns}:{platform}:{chat_type}[:scope_id][:chat_id][:thread_id][:user]`.
- **`SessionEntry` (`L496-L642`) & `SessionContext` (`L178-L203`)**: Tracks `session_id`, `session_key`, `transport_profile`, token counters, active topic/thread metadata, and injects structured prompt metadata via `build_session_context_prompt()` (`L390-L477`).
- **3-Phase Lockless-I/O `get_or_create_session()` (`L978-L1154`)**:
  - Phase 1 (under `_lock`): Return cached `SessionEntry` immediately or enroll a shared `_SessionFlight` (`L798-L802`) if concurrent callers request the same `session_key`.
  - Phase 2 (no lock held): Perform SQLite reads / JSONL transcript bootstrap / session creation I/O, preventing slow disk I/O from stalling unrelated sessions.
  - Phase 3 (under `_lock`): Reconcile flight result, update index, and wake waiting callers via `asyncio` (`AsyncSessionStore`, `L844-L858`).
- **Compare-and-Swap Switching**: `switch_session()` (`L1442-L1511`) performs atomic CAS replacement of active `session_id` mappings; `rekey_profile_routing()` / `purge_profile_routing()` maintain referential integrity across profile renames/deletions.

#### `SessionAuthority` (`gateway/session_authority.py`)
- Single in-process state machine guarding admission and ownership across local interactive sessions and messaging sessions:
  - `authorize()` (`L225-L261`) + `_require_admission_open()` (`L263-L272`) fence turns against simultaneous compaction, reset, shutdown, or stale `execution_generation`.
  - `logical_owner()` / `physical_target()` (`L287-L297`) decouple logical session identifiers from active worker/lane attachments (`register()` / `name_lane()`, `L299-L338`; `attach()`, `L381-L429`).

#### Platform Adapters (`gateway/platforms/base.py`) & `DeliveryRouter` (`gateway/delivery.py`)
- **Debounce & Two-Level Guard (`gateway/platforms/base.py`)**:
  - `_enqueue_text_event()` / `_flush_text_batch()` (`L2428-L2492`) coalesce split paste bursts (`merge_pending_message_event()`, `L1659-L1703`) before dispatching.
  - `handle_message()` (`L3851-L3890`) tracks `_active_sessions`; if busy, `_handle_message_while_active()` (`L3914-L4010`) checks `should_bypass_active_session()` and `is_interrupt_then_dispatch()` synchronously on the adapter loop **before** queuing on the runner, avoiding head-of-line stalls for `/stop` or `/steer`.
  - `_deliver_media_attachments()` (`L4063-L4100+`) handles image sniffing, auto-TTS, and markdown chunking (`MAX_PLATFORM_OUTPUT = 4000` chars).
- **Explicit Delivery & Anti-Looping (`gateway/delivery.py`)**:
  - `resolve_delivery_transport()` (`L66-L83`) + `prime_revived_egress()` (`L86-L93`) route cron/background deliveries using `DeliveryTarget` (`L138-L178`), surfacing `DeliverySendError` / `PartialDeliveryError` (`L123-L134`).
  - `DeliveryRouter` (`L204-L376`) queries `DeadTargetRegistry` to skip permanently broken chats/tokens, creates/retries Telegram named DM topics on demand, and applies a **silence-narration anti-loop filter** (`L321-L333`) preventing models that narrate *"I won't reply"* from spamming messaging channels.

---

### 3.7 TUI Gateway, Web Dashboard, Electron Desktop & ACP Bridges

#### `tui_gateway` (`server.py`, `ws.py`, `prompt_turn.py`, `contracts/*`)
- **Dispatch & Isolation (`tui_gateway/server.py`)**:
  - `_pool` (8-worker `ThreadPoolExecutor`) isolates `_LONG_HANDLERS` (`prompt.submit`, session/compaction work) from control-plane pings and read RPCs.
  - `@_profile_scoped` (`L440-L504`) binds `_profile_home` safely per RPC and raises `ProfileUnavailableError` if a named profile is parked or absent.
  - Transports share identical newline-delimited JSON-RPC formatting (`write_json` / `_emit`, `L557-L588`) over stdio (`StdioTransport`) or WebSocket (`tui_gateway/ws.py`).
  - Split domain modules (`methods_session.py`, `methods_config.py`, `methods_tools.py`, `methods_connectors.py`, `methods_profiles.py`, etc.) bind via explicit `.register()` hooks (`L1959-L1999`).
  - `dashboard.turn_isolation` optionally isolates turns inside `ComputeHost` (`compute_host.py`) managed by `HostSupervisor` (`host_supervisor.py`).
- **Backpressured WebSocket (`tui_gateway/ws.py`)**:
  - Enforces `_WS_WRITE_TIMEOUT_S = 10.0` (`L87`), `_WS_SEND_DEADLINE_S = 30.0` (`L94`, closing wedged peers under the client's 45s heartbeat deadline so slow consumers don't wedge broadcast locks), and `_WS_DISPATCH_QUEUE_MAX = 256` (`L100`, keeping `gateway.ping` responsive even while handlers block).
  - `_sanitize_ws_text()` (`L73-L82`) replaces lone UTF-16 surrogates with `U+FFFD` to prevent Starlette `UnicodeEncodeError` disconnects.
  - `_note_dashboard_client_activity()` (`L50-L70`) touches the scale-to-zero liveness heartbeat file on a dedicated single-thread executor (`_dashboard_client_touch_pool`) every 5s.
- **Turn Adoption & Execution (`tui_gateway/prompt_turn.py`)**:
  - `_adopt_out_of_band_turns()` (`L514-L615`) reconciles history written concurrently by background subagents or sibling transports before launching `_invoke_agent()` (`L755-L838`) inside `_TurnRun` (`L490-L511`).
  - `_prepare_turn_input()` (`L676-L752`) resolves attached `cache/images/*` into native model inputs and returns structured completion metadata via `_complete_turn_payload()` (`L943-L1000+`).

#### Web Server & PTY Bridge (`hermes_cli/web_server.py`) + Electron Desktop (`apps/desktop`)
- **`web_server.py` Security & Auth (`L95-L400+`)**:
  - Protects FastAPI endpoints via session bearer token (`_has_valid_session_token`, `L302-L313`; `_require_token`, `L333-L358`), private local HTTP ticket (`X-Hermes-Gateway-Ticket` with `native-profile-create` / control-socket minting), and `host_header_middleware` (`L391-L400+`) blocking DNS rebinding.
  - `hermes dashboard` serves the React SPA whose `/chat` route opens `/api/pty?token=...` backed by `hermes_cli/pty_bridge.py` (`\x1b[RESIZE:<cols>;<rows>]` framing into a real `hermes --tui` PTY + `xterm.js`), while `hermes serve` sets `HERMES_SERVE_HEADLESS=1` (`web_server_surface.py`) and skips UI routes.
  - `_start_desktop_cron_ticker()` (`L95-L180`) runs standalone cron ticks when no full messaging gateway owns the host.
- **Desktop Three-Party Split (`apps/desktop/AGENTS.md`)**:
  - Electron main shell spawns/monitors `hermes gateway ensure --json` (returning distinct readiness exit codes `0, 2, 3, 4, 5, 6, 7`), obtains one-use tickets over POSIX `gateway.sock` (`SO_PEERCRED` / `getpeereid`) or Windows named pipe (SID-checked), and passes authenticated WS/HTTP endpoints to the React UI. Bot Mode queries canonical `(profile, title="Bot Chat")` rows protected by a DB `UNIQUE(title)` constraint rather than relying on mutable session pointers.

#### ACP IDE Server (`acp_adapter/*`)
- **`HermesACPAgent` Dual Mode (`acp_adapter/server.py:L285-L289`)**:
  - Invoked via `hermes acp` or `hermes-acp` (`acp_adapter/entry.py:L163-L227`), `HermesACPAgent.__new__(cls, session_manager=None)` immediately returns `GatewayACPAgent()` (`acp_adapter/gateway_server.py`) unless a bespoke in-process `session_manager` is explicitly supplied.
  - `GatewayACPAgent` translates ACP `initialize`, `session/new`, `session/load`, `session/resume`, `session/fork`, `session/prompt`, `session/cancel` directly to `hermes-gateway-v1` RPCs (`session.create`, `session.resume`, `prompt.submit`, `session.mutate`, `session.interrupt`), routing slash commands through `acp_adapter/gateway_commands.py` (`ROUTES` table + `_steer` + `_mutate` + `_discard_unknown` → `prompt.resolve_unknown` + `_forward` → `slash.exec`).
  - **In-Process Mode (`acp_adapter/session.py`, `events.py`, `permissions.py`)**: Uses `SessionManager` (`_restore_lock` + `TranscriptView.DISPLAY` SQLite history), `events.py` (`AssistantMessageIdAllocator` + FIFO `tool_call_ids` + `safe_schedule_threadsafe`), and `permissions.py` (`_OPTION_ID_TO_HERMES` mapping ACP approval clicks synchronously back into `AIAgent`'s blocking approval callback).

---

## 4. Internal Dependencies & Data Flow

### Concurrency, Locking & Callback Crossing Matrix

| Boundary | Sync / Async Mechanism | Invariant Enforced |
| :--- | :--- | :--- |
| **Control Socket Auth** (`control_socket.py`, `host_attach.py`) | POSIX Unix socket (`0600`, `SO_PEERCRED`/`getpeereid`) or Windows Named Pipe (SID verification) | Same-OS-user callers only; mints short-lived, single-use `X-Hermes-Gateway-Ticket` secrets |
| **Config & `.env` Writes** (`hermes_cli/config.py`) | `_CONFIG_LOCK` (`threading.RLock`) + atomic write-and-replace | Never truncates unparseable YAML; preserves comments; blocks dangerous `.env` names |
| **Session Materialization** (`gateway/session.py`) | `_SessionFlight` single-flight + `_lock` split around lockless SQLite/file I/O | Zero lock contention across concurrent sessions; atomic `switch_session()` CAS |
| **Profile Isolation** (`gateway/session_identity.py`, `agent/secret_scope.py`) | Immutable `_identity: RoutingIdentity` + contextvar `_profile_runtime_scope` | Multiplex process never flips process-global `os.environ["HERMES_HOME"]`; fail-closed secrets |
| **`AIAgent` ↔ Gateway / TUI / ACP** | Worker threads (`_UnboundedThreadExecutor`, 8-worker `_pool`) + `safe_schedule_threadsafe` | Synchronous `AIAgent.run_conversation()` never blocks asyncio event loops or WS heartbeats |
| **WS Frame Streaming** (`tui_gateway/ws.py`) | Per-connection dispatch queue (`_WS_DISPATCH_QUEUE_MAX=256`) + `_WS_SEND_DEADLINE_S=30s` | Heartbeat `gateway.ping` stays responsive during heavy turns; slow dead clients close cleanly |
| **Bot Delivery Reliability** (`gateway/delivery.py`, `dead_targets.py`) | `DeadTargetRegistry` + `prime_revived_egress()` + `_TELEGRAM_NOISY_STATUS_RE` | Bad tokens/deleted chats short-circuit cleanly; silence narrations never bounce into chats |

---

## 5. Serverless Android Port Blueprint (Pure Kotlin / OpenDuet & OpenMinis)

Porting Hermes Subsystem 10 to a **100% serverless Android APK** eliminates multi-process Python daemons, Unix/Windows control sockets, OS service managers (`systemd`/`launchd`/`schtasks`), Electron shells, and Node `ptyprocess` bridges—collapsing the entire stack cleanly onto **in-process Kotlin Coroutines + SQLite + Android WorkManager**, while **preserving every Hermes narrow-waist invariant**.

Existing OpenDuet components (`com.openduet.app.engine` in `android-app/`) already provide the foundational runtime primitives to host this architecture offline on-device:

| Hermes Subsystem 10 Primitive | Serverless Android Kotlin Mapping (OpenDuet / OpenMinis) | Implementation Notes |
| :--- | :--- | :--- |
| **Single Host `GatewayRunner` + `control_socket.py` + `hermes-gateway-v1` WS** | **`LocalOpenDuetServer` (`127.0.0.1:3010`) + Direct In-Process Kotlin `GatewaySessionBus`** | Keep `LocalOpenDuetServer.kt` when serving bundled local React/WebView assets (`assets/www`) over `127.0.0.1` + AG-UI SSE + RFC-6455 WS; for native Jetpack Compose screens, bind directly in-process to `AgentEngine` via Kotlin `SharedFlow`/`Channel` without OS control sockets or PID files. |
| **`GatewayRunner` & `SessionAuthority` Admission + Per-Session FIFO** | **`AgentEngine` (`SupervisorJob` + Per-Session `Mutex` / `Channel<InboundEvent>`)** | Port `SessionAuthority.authorize()` + `execution_generation` counters directly into `AgentEngine`. Two-level busy guard becomes an immediate lock-free Kotlin router: `/stop` cancels the active turn `Job` via `CancellationException`, `/steer` pushes onto an active turn's `Channel<String>` checked between tool steps, and normal prompts enqueue in the session's `Channel` FIFO. |
| **`SessionStore` 3-Phase Single-Flight + CAS `switch_session`** | **`OpenDuetDatabase` (SQLite) + `ConcurrentHashMap<String, Deferred<SessionEntry>>`** | Implement `getOrCreateSession` single-flight directly in Kotlin using `Deferred` futures inside a short mutex, performing SQLite reads/writes on `Dispatchers.IO` outside the map lock. Keep Bot Mode's `UNIQUE(profile, title)` schema constraint and CAS `switch_session`. |
| **`ProfileScope` & `RoutingIdentity` + `hermes_cli/profiles.py`** | **`ProfileContext` (`CoroutineContext.Element`) + Scoped App Sandbox Paths (`context.filesDir/profiles/<id>`)** | Replace `os.environ["HERMES_HOME"]` completely with an explicit `ProfileContext` passed down coroutine scopes + `withContext(...)`. Store per-profile API keys in Android `EncryptedSharedPreferences` / Keystore keyed by `profileId` (matching fail-closed `secret_scope.py`), preventing cross-profile secret leakage. |
| **`COMMAND_REGISTRY` Parity (`hermes_cli/commands.py`)** | **`CommandRegistry` Data/Map Table in Shared `:core` Module** | Port `CommandDef` + `COMMAND_REGISTRY` verbatim as an immutable Kotlin `Map<String, CommandDef>` shared by Compose autocomplete, slash dispatcher (table lookup — zero `if/else` chains), shortcut triggers, and on-device connectors. Preserve `ACTIVE_SESSION_BYPASS_COMMANDS` and `FOLDED_PERMISSION_FORMS`. |
| **Three Config Loaders & Atomic Guarded Writes (`hermes_cli/config.py`)** | **`ConfigRepository` (`Mutex` + Atomic `.tmp` Rename Over JSON/YAML)** | Replicate `loadConfig()` vs `loadUserConfigEffective()` so UI forms distinguish explicit user overrides from defaults, plus an env/key denylist guarding `SandboxExecutor` environment construction. |
| **Tool & Execution Sandboxing (`terminal_tool`, `browser_tool`, `pty_bridge.py`)** | **`SandboxExecutor.kt` + `BrowserAgent.kt` (Headless WebView / OpenMinis `VirtualDisplay` + `ImageReader`)** | Instead of Docker/SSH/PTY bridges, bind tool execution to `SandboxExecutor` (`context.filesDir/workspace` with path-escape checks and JS fallback) and `BrowserAgent` (offscreen `VirtualDisplay` + `Presentation` + `ImageReader` screen capture, matching OpenMinis offscreen rendering without headless Chromium binaries). |
| **Human-in-the-Loop Approvals (`acp_adapter/permissions.py`, `run_turn_runner.py`)** | **`ApprovalEngine.kt` (`CompletableDeferred<ApprovalOutcome>`)** | Replace thread-to-asyncio `safe_schedule_threadsafe` bridges with suspending `CompletableDeferred` checkpoints emitted onto `AgentEngine.onChannelEvent` (driving interactive Compose confirmation sheets or notification actions). |
| **21+ Messaging Adapters, Cron & Background Loops (`gateway/platforms/*`, `cron`, `update_cmd`)** | **`ConnectorManager.kt` + `RoutineWorker.kt` (`WorkManager` / Foreground Service)** | Replace long-lived Python daemon adapters with Android-battery-friendly `WorkManager` periodic tasks (`RoutineWorker` for cron/reminders/goals), push relays or optional foreground service WS listeners (`ConnectorManager`), and `DeadTargetRegistry` persisted in `OpenDuetDatabase` so invalid tokens stop retrying. |
| **Streaming Consumer (`GatewayStreamConsumer` 4 Invariants)** | **`TurnStreamReducer` (`StateFlow<TurnUiState>`)** | Preserve all 4 invariants in Compose/AG-UI SSE: treat live streamed tokens as committed UI state (`draft_stream_is_message = true`), never clear live text with spinner placeholders during compaction/retry, strip auxiliary noise tags (`_TELEGRAM_NOISY_STATUS_RE` + `<think>` handling), and separate tool progress cards cleanly from assistant message bubbles. |
