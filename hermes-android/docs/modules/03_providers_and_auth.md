# Subsystem 03: Providers, Auth, Credential Pools & Secret Isolation

> **Authoritative Architectural Manual & Serverless Android Port Specification**  
> Source Root: [`hermes-agent-src/`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src)  
> Priority Docs Consulted: [`providers/README.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/README.md), [`website/docs/developer-guide/provider-runtime.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/provider-runtime.md), [`website/docs/developer-guide/model-provider-plugin.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/model-provider-plugin.md), [`plugins/model-providers/README.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/plugins/model-providers/README.md)

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Hermes Agent decouples the core reasoning loop (`AIAgent` and its transport layer) from dozens of heterogeneous LLM vendors, OAuth grant schemes, credential stores, and wire protocols via a **declarative narrow-waist architecture** anchored by [`ProviderProfile`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py#L176-L830).

### Why the Narrow Waist Exists
Without a narrow waist, adding a new model provider or wire variation forces `AIAgent` and `hermes_cli` to accept dozens of ad-hoc boolean flags (`if provider == ...`). Instead, Hermes enforces a strict separation:

1. **Single Declarative Plugin Contract (`ProviderProfile`):** Every built-in and user-installed provider lives under [`plugins/model-providers/`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/plugins/model-providers) (40 provider directories observed) as a [`ProviderProfile`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py#L176-L830) declaration containing metadata, URLs, `api_mode`, wire hooks, credential seams, and catalog hooks.
2. **Process-Wide & Home-Scoped Lazy Registry ([`providers/__init__.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/__init__.py)):** Discovers providers across four priority tiers (entry points $\rightarrow$ bundled plugins $\rightarrow$ legacy `providers/*.py` $\rightarrow$ `$HERMES_HOME` user plugins) with atomic snapshot hot-reload ([`providers/plugin_reload.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/plugin_reload.py)) and per-home isolation (`_HomeLayer`) when a single process multiplexes multiple agent profiles.
3. **Pure Route Hooks & Narrow Transport Seam:** Rather than inspecting provider names in the agent loop, [`agent/provider_route_hooks.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/provider_route_hooks.py) and [`ChatCompletionsTransport::_build_kwargs_from_profile`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/transports/chat_completions.py#L572-L604) ask the active [`ProviderProfile`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py#L176-L830) how to prepare messages, headers, extra body fields, and client kwargs.
4. **Dual-Tier Resolution (`auth.resolve_provider` $\subset$ `runtime_provider.resolve_runtime_provider`):** Resolves *which* provider won, *which* wire (`chat_completions`, `codex_responses`, `anthropic_messages`, `bedrock_converse`, `codex_app_server`) applies, *which* pool/OAuth/env credential backs it, and *what* fallback chain activates on startup or mid-turn failure.
5. **Pooled Credentials + Single-Use OAuth Protection + Secret Isolation:** [`CredentialPool`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool.py) serializes OAuth token rotation across threads and processes without losing single-use refresh grants, while [`agent/secret_scope.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/secret_scope.py) isolates `.env` secrets per active `HERMES_HOME` via Python `ContextVar`s with fail-closed behavior in multiplex mode.

```mermaid
flowchart TD
    Plugins["plugins/model-providers/* + $HERMES_HOME/plugins"] -->|"Atomic snapshot & reload"| Reg["providers/__init__.py (_REGISTRY + _HomeLayer)"]
    Reg -->|"Mirror rows"| AuthReg["hermes_cli/auth_plugin_providers.py (HomeScopedRegistry)"]
    Reg -->|"Pure hooks & kwargs"| Hooks["agent/provider_route_hooks.py + ChatCompletionsTransport"]
    AuthReg --> Auth["hermes_cli/auth.py (auth.json + resolve_provider)"]
    Secret["agent/secret_scope.py (ContextVar secret isolation)"] --> Runtime["hermes_cli/runtime_provider.py (9-rung ladder)"]
    Auth --> Runtime
    Pool["agent/credential_pool.py (Pool selection & OAuth refresh)"] --> Runtime
    Runtime -->|"client kwargs + PoolChoice + api_mode"| Transport["AIAgent / ChatCompletionsTransport"]
    Transport -->|"Error failover"| Fallback["chat_completion_helpers.try_activate_fallback -> route_binding"]
    Fallback -->|"Swap client & rebind snapshot"| Transport
```

---

## 2. Complete Module Coverage Table

| Module | Role | Key Classes / Functions / Constants (Observed Ranges) |
| :--- | :--- | :--- |
| [`providers/base.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py) | Declarative `ProviderProfile` base contract, PKCE types, lazy header resolution | `OMIT_TEMPERATURE` (`L25`), `PKCESession` (`L28-L46`), `PKCEStartResult` (`L49-L59`), `_profile_user_agent` (`L62-L73`), `_RESOLVE_LOCK` (`L76`), `LazyHeaders` (`L79-L172`), `ProviderProfile` (`L176-L830`, `KW_ONLY` at `L311`) |
| [`providers/__init__.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/__init__.py) | Process & per-home registry, 4-tier provider discovery, generation tracking | `_HomeLayer` (`L83-L110`), `_sync_auth_registry` (`L131`), `_safe_worker` (`L156`), `register_provider` (`L161`), `bundled_profile` (`L197`), `provider_source` (`L211`), `_has_named_custom_provider` (`L236-L254`), `get_provider_profile` (`L257-L291`), `_miss_recheck_due` (`L294-L308`), `routed_model_rejects_vision_tool_messages` (`L311-L335`), `registry_generation` (`L341`), `bound_registry_key` (`L346`), `profile_for_host` (`L364-L392`), `list_providers` (`L395-L413`), `unlisted_provider_names` (`L416-L432`), `bound_profile_resolver` (`L435-L448`), `refresh_bound_home` (`L458`), `_refresh_home_layer` (`L482-L545`), `_scan_home_layer` (`L612-L637`), `_plugin_disabled`/`_exec_plugin_module` (`L647-L788`), `plugin_load_error`/`plugin_load_errors` (`L803`/`L808`), `_discover_entry_point_providers` (`L813-L913`), `bundled_profiles` (`L940-L964`), `_discover_providers` (`L967`), `_run_discovery_steps` (`L1015`) |
| [`providers/plugin_reload.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/plugin_reload.py) | Snapshot-isolated atomic import and swap of `$HERMES_HOME` provider plugins | `_owner_gone` (`L58`), `_claim_dead_roots` (`L76`), `_release_root` (`L95`), `_new_root` (`L106`), `_snapshot` (`L144`), `tree_fingerprint` (`L168-L182`), `import_into_layer` (`L185-L224`), `_import_and_publish` (`L237-L275`), `_publish` (`L278-L304`) |
| [`hermes_cli/auth.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth.py) | Central auth store (`auth.json`), file locking, registry, secret validation, auto-detection | `ProviderConfig` (`L151-L162`), `_REGISTRY_ROWS` (`L177-L242`), `PROVIDER_REGISTRY` (`L244`), `BUILTIN_PROVIDER_IDS` (`L247`), `has_usable_secret` (`L305`), `KNOWN_PROVIDER_KEY_PREFIXES` (`L319`), `_resolve_api_key_provider_secret` (`L374`), `format_auth_error` (`L454`), `_file_lock` (`L640`), `_auth_store_lock` (`L701`), `_load_auth_store` (`L720`), `_save_auth_store` (`L776`), `read_credential_pool` (`L927`), `write_credential_pool` (`L1074`), `is_provider_explicitly_configured` (`L1335-L1349`), `resolve_provider` (`L1602`, `L1411-L1694`), `resolve_nous_access_token` (`L1778-L1871`), `get_nous_auth_status` (`L1901-L1915`), `OAUTH_PROVIDER_FLOWS` (`L1951`), `get_auth_status` (`L2106`), `resolve_api_key_provider_credentials` (`L2186`), `resolve_external_process_provider_credentials` (`L2218`), `logout_command` (`L2244-L2390`) |
| [`hermes_cli/auth_plugin_providers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth_plugin_providers.py) | Home-scoped registry view & plugin auth handler/status bridging | `_REGISTRY_PLUGIN_SKIP` (`L30`), `HomeScopedRegistry` (`L43-L126`), `register_plugin_provider` (`L167-L180`), `override_registry_row` (`L243-L258`), `sync_plugin_provider_registry` (`L261-L303`), `dispatch_plugin_auth` (`L363-L383`), `plugin_missing_auth_handler_error` (`L386-L400`), `get_plugin_oauth_auth_status` (`L416-L436`), `disconnect_refusal` (`L439-L455`) |
| [`hermes_cli/auth_oauth_pkce_plugin.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth_oauth_pkce_plugin.py) | Shared OAuth 2.0 Authorization Code + PKCE (S256) loopback & terminal login/refresh | `OAuthLoginCancelled`, `OAuthPKCEConfig`, `validate_config` (`L106-L122`), `_post_token`, `parse_oauth_callback_url`, `_validate_callback_params`, `PKCELoopbackSession`, `pkce_auth_handler`, `pkce_refresh_credential` |
| [`hermes_cli/auth_oauth_grants.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth_oauth_grants.py) | Single-use OAuth refresh grant protection across profiles & snapshots | `SINGLE_USE_REFRESH_POOL_PROVIDERS` (`L27`), `uses_single_use_refresh_grants` (`L30-L40`), `merge_snapshot_auth_preserving_live_single_use_grants` (`L79-L221`), `strip_cloned_single_use_oauth_grants` (`L266-L345`), `oauth_heal_clean.json` (`L363-L420`), `heal_forked_single_use_oauth_grants` (`L550`) |
| [`hermes_cli/providers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/providers.py) | Provider overlays, aliases, aggregator checks, and `determine_api_mode` | `HermesOverlay` (`L16-L26`), `HERMES_OVERLAYS` (`L28-L93`), `ProviderDef` (`L98-L112`), `_ALIAS_GROUPS`/`ALIASES` (`L116-L140`), `TRANSPORT_TO_API_MODE` (`L159-L162`), `normalize_provider`/`normalize_host_provider` (`L214-L232`), `get_provider` (`L294-L325`), `is_aggregator`/`is_routing_aggregator` (`L362-L387`), `determine_api_mode` (`L390-L494`), `resolve_provider_full` (`L648-L697`) |
| [`hermes_cli/runtime_provider.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/runtime_provider.py) | 9-rung runtime credential & `api_mode` resolution + startup fallback | `frozen_runtime_config`/`deferred_token_mint` (`L44-L75`), `_HOST_MANDATED_API_MODES` (`L130-L133`), `_VALID_API_MODES` (`L137`), `_maybe_apply_codex_app_server_runtime` (`L130-L352`), `openai_env_key_authoritative_for` (`L483-L519`), `_POOL_ENTRY_SIMPLE_MODES` (`L640-L645`), `choose_pool_key` (`L761`), `PoolKey`/`PoolChoice` (`L753-L836`), `_EXPLICIT_RESOLVERS` (`L949-L953`), `_OAUTH_RUNTIME_PROVIDERS` (`L989-L998`), `resolve_runtime_provider` (`L1292-L1336`), `_ladder_rungs` (`L1359-L1401`), `resolve_runtime_with_fallback` (`L1408-L1455`) |
| [`hermes_cli/runtime_provider_backends.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/runtime_provider_backends.py) | Complex multi-backend runtime resolvers (Azure Foundry, OpenRouter/custom, Bedrock, External Process) | `_resolve_azure_foundry_runtime` (`L26-L109`), `_resolve_openrouter_runtime` (`L115-L210`), `_resolve_bedrock_runtime` (`L216-L258`), `_is_external_process_provider`/`_resolve_external_process_runtime` (`L264-L293`) |
| [`hermes_cli/runtime_provider_custom.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/runtime_provider_custom.py) | Named `providers:` / legacy `custom_providers:`, `key_cmd`, llama.cpp & direct aliases | `build_command_token_provider`, `main_endpoint_probe_selection`, `builtin_name_user_entry`, `persisted_provider_id`, `canonical_custom_identity`, `session_provider_identity`, `owned_config_url_credential`, `_try_resolve_from_custom_pool`, `_resolve_llamacpp_runtime` (`LocalRuntimeUnavailableError`), `expand_direct_api_alias`, `_resolve_named_custom_runtime` |
| [`hermes_cli/fallback_config.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/fallback_config.py) | Ordered fallback chain assembly, per-entry kwargs & child isolation | `resolve_entry_api_key`, `fallback_entry_runtime_kwargs`, `effective_runtime_provider`, `pre_agent_fallback_notice`, `get_fallback_chain`, `scoped_fallback_chain` |
| [`hermes_cli/models.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/models.py) | Static/live model catalogs, SWR disk cache, fast mode, OpenCode wire mapping, endpoint probing | `partition_nous_models_by_tier`, `pick_silent_default_model` (`L500-L532`), `static_catalog` (`L568-L576`), `list_available_providers` (`L825-L837`), `parse_model_input` (`L840-L868`), `detect_provider_for_model` (`L1107-L1150`), `model_supports_fast_mode`/`resolve_fast_mode_overrides` (`L1225-L1288`), `provider_model_ids` (`L1509-L1752`), `cached_provider_model_ids`/`cached_fetch_api_models` (`L1763-L2645`), `opencode_model_api_mode`/`normalize_opencode_base_url` (`L2178-L2264`), `probe_api_models` (`L2275-L2376`) |
| [`agent/secret_scope.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/secret_scope.py) | Multiplex profile-scoped secret isolation via `ContextVar` and `.env` cache | `_MULTIPLEX_ACTIVE`, `_MULTIPLEX_CONTEXT`, `set_multiplex_active`, `serves_routed_profile`, `override_home_secret`, `UnscopedSecretError`, `set_secret_scope`, `_GLOBAL_ENV_EXACT`/`_GLOBAL_ENV_PREFIXES`, `get_secret`, `load_env_file`, `build_profile_secret_scope`, `refresh_installed_secret_scope` |
| [`agent/provider_route_hooks.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/provider_route_hooks.py) | Sticky session hook query facade + generation-keyed pure hook memoization | `_PURE_HOOKS`, `_PURE_MEMO`, `route_profiles`, `ask_profile`, `ask_on_error_path`, `model_api_mode`, `route_answer`, `model_forces_max_completion_tokens` |
| [`agent/credential_pool.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool.py), [`credential_pool_plugin.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool_plugin.py), [`credential_pool_selection.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool_selection.py) | Multi-credential rotation, cooldown state machine, lock-safe OAuth token refresh | `PooledCredential`, `CredentialPool` (`STATUS_OK`, `STATUS_EXHAUSTED`, `STATUS_DEAD`), `_refresh_locked`, `_post_outside_pool_lock`, `_commit_rotation`, `_recover_failed_refresh`, `_fail_closed_unpersisted_rotation`, `_write_through_provider_state_to_global_root`, `_update_root_pool_rows`, `_borrowed_root_ids`, `load_pool`, `_Seeder`, `external_process_login`, `apply_plugin_refresh_result`, `recover_failed_plugin_refresh` |
| [`agent/model_metadata.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/model_metadata.py) | 10-step context-length resolution, local server probe waterfall, endpoint metadata | `DEFAULT_CONTEXT_LENGTHS` (`L301-L375`), `_URL_TO_PROVIDER` / `profile_for_host` (`L450-L488`), `_ENDPOINT_BLACKHOLE_TTL_SECONDS = 30.0`, `detect_local_server_type` (`L728-L773`), `fetch_model_metadata` (`L906-L951`), `fetch_endpoint_model_metadata` (`L1028-L1085`), `save_context_length`/`get_cached_context_length` (`L1101-L1191`), `get_context_length_from_provider_error` (`L1250-L1255`), `get_model_context_length` (`L2198-L2312`) |
| [`agent/route_binding.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/route_binding.py), [`chat_completion_helpers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/chat_completion_helpers.py), [`transports/chat_completions.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/transports/chat_completions.py) | Live mid-turn fallback switching & transport profile kwargs injection | `bind_route_entry`, `reinstall_primary_runtime`, `reinstall_runtime_snapshot` (`route_binding.py` `L1-L192`); `try_activate_fallback` (`chat_completion_helpers.py` `L1970-L2032`); `_build_kwargs_from_profile` (`chat_completions.py` `L572-L604`) |
| [`plugins/model-providers/`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/plugins/model-providers) | 40 concrete provider plugins + shared helpers | Inspected: `openrouter`, `anthropic`, `openai-codex`, `nous`, `kimi-coding`, `zai`, `qwen-oauth`, `bedrock`, `custom`, `router`, `google` (`__init__.py`, `api_key.py`, `account.py`), `opencode-zen` (incl. `opencode-go`), `meta-ai`, `minimax`, `vertex`, `xai`, `azure-foundry` |
| Sibling `hermes_cli/auth_*.py` helpers | Provider-specific login, constants & declared providers | Inspected signatures: `auth_constants.py`, `auth_declared_providers.py`, `auth_nous.py` (`L1292-L1450`), `auth_codex.py` (`L629-L750`), `auth_xai.py`, `auth_qwen.py`, `auth_minimax.py`, `auth_openrouter.py`, `auth_device_flow.py`, `auth_zai_kimi.py`, `auth_commands.py` |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 `providers/base.py`: The `ProviderProfile` ABC & Extension Seams (830 LOC)

[`providers/base.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py) defines the entire declarative plugin surface. Key top-level constructs before `ProviderProfile`:

- `OMIT_TEMPERATURE = object()` (`L25`): Sentinel telling request builders to strip `temperature` completely (needed by reasoning or strict-parameter models).
- `PKCESession` (`Protocol`, `L28-L46`) and `PKCEStartResult` (`TypedDict`, `L49-L59`): Contract for browser/headless PKCE flows exposed by plugins.
- `_profile_user_agent()` (`L62-L73`): Builds a normalized `User-Agent` string for provider HTTP clients.
- `_RESOLVE_LOCK = threading.RLock()` (`L76`) and `LazyHeaders(dict)` (`L79-L172`): A `dict` subclass whose values can be callables evaluated lazily and safely under `_RESOLVE_LOCK` when headers are materialized.

`ProviderProfile` (`L176-L830`) is a `@dataclass` split into positional/standard metadata fields followed by keyword-only (`KW_ONLY` at `L311`) extension slots and overridable hook methods organized into explicit architectural lanes:

1. **Identity & Routing Metadata (`L176-L310`):**
   - `name`, `api_mode="chat_completions"`, `aliases`, `hidden=False`, `env_vars`, `base_url`, `models_url`, `auth_type="api_key"`.
   - Capability flags: `supports_streaming`, `supports_health_check`, `supports_model_listing`, `supports_vision`, `supports_vision_tool_messages`, `supports_prompt_cache_key`, `prompt_cache_max_ttl`, `prompt_cache_markers_from_catalog`, `native_reasoning_details_type`.
   - Imperative auth/error callbacks: `auth_handler`, `refresh_credential`, `classify_api_error`.
   - External-process provider controls: `process_command`, `process_args`, `process_command_env_vars`, `process_args_env_var`, `login_args`.
2. **Account, PKCE, Device Flow & Proactive Refresh (`KW_ONLY` at `L311`):**
   - L6 UI & account inspection seams: `account_card`, `account_status`, `disconnect_account`, `model_setup_flow`, `setup_reasoning_efforts`.
   - OAuth / device-code seams: `start_device_login`, `poll_device_login`, `save_device_login`, `start_pkce_login`.
   - Refresh controls: `proactive_refresh_margin_seconds`, `single_use_refresh_token`, `secret_env_vars`.
3. **Behavioral, Prompt & Usage Hooks (`L353-L593`):**
   - Account & aux routing: `fetch_account_usage`, `resolve_aux_model`, `get_hostname`, `default_vision_model`.
   - Request construction & reasoning: `prepare_messages`, `build_extra_body`, `default_reasoning_config`, `build_api_kwargs_extras`, `build_client_kwargs_extras`, `get_model_context_length`, `get_usage_cost`, `get_max_tokens`, `supported_reasoning_efforts`.
4. **Lane L1 Wire Hooks, Client Creation & Discovery (`L594-L668`):**
   - Wire customization: `api_mode_for_model`, `client_headers`, `request_headers`, `max_tokens_param`.
   - Lifecycle & model listing: `listed`, `create_client`, `setup_status`, `discover_models`, `fetch_models`.
5. **Lane L4 Catalog Seams (`L675-L688`):**
   - `hostnames`, `metadata_hostnames`, `models_dev_id`, `live_context_length`, `normalize_model_id`. Used by [`agent/model_metadata.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/model_metadata.py) and [`hermes_cli/models.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/models.py) to match arbitrary base URLs to canonical profiles without hardcoded lookup tables.
6. **Lane L2 Credential Seams (`L694-L744`):**
   - `ambient_credentials`, `resolve_api_key_secret`, `runtime_base_url`, `prepare_pool_entry`, `seed_pool_credentials`, `remove_credential_source`, `refresh_runtime_credentials`, `is_stale_credential_error`, `credential_refresh_notice`, `request_rejection_hint`, `external_auth_evidence`, `missing_credentials_hint`.
7. **Lane L3 Responses & Message Carrier Seams (`L750-L775`):**
   - `responses_*`, `message_carrier_*`, `replays_tool_call_signatures`, `reasoning_payload`, `replay_message_carriers`, `replays_function_thought_signature`. Enables provider-specific thought-signature preservation (e.g., Google Gemini / Vertex reasoning carriers) and Responses API field adaptation cleanly through the narrow waist.
8. **I2 Catalog & Auth Overlay Seams (`L781-L830`):**
   - `picker_catalog`, `static_models`, `catalog_credential_files`, `probe_models`, `invalidate_catalog_cache` (`L781-L796`).
   - `picker_after`, `picker_group`, `catalog_aliases`, `aggregator`, `provider_overlay`, `overlay_aliases`, `registry_auth_type`, `base_url_env_var`, `registry_after`, `strict_client`, `implicit_max_output_tokens`, `validate_setup_api_key` (`L799-L830`).

---

### 3.2 `providers/__init__.py` & `providers/plugin_reload.py`: Registry, Multi-Home Layering & Atomic Hot Reload

[`providers/__init__.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/__init__.py) maintains process-wide state (`_REGISTRY`, `_ALIASES`, `_SOURCES`, `_BUNDLED`, `_PROVIDER_LIST_CACHE`, `_REGISTRY_GENERATION`) plus per-home layers (`_HomeLayer` at `L83-L110`, stored in `_HOME_LAYERS` behind `_HOME_LAYERS_LOCK`) so multiplexed gateway workers running separate `HERMES_HOME` profiles never collide on user-installed plugins.

#### Discovery Order & Context Isolation
`ContextVar`s (`_REGISTRATION_TARGET`, `_COLLECT`, `_REGISTRATION_ONLY`, `_BUNDLED_IMPORT` at `L119-L125`) redirect `register_provider(profile)` (`L161-L195`) into the active import batch instead of mutating global tables mid-load. `_discover_providers()` (`L967`) and `_run_discovery_steps()` (`L1015`) execute discovery with `_DISCOVERY_WAIT_S = 30.0` (`L72`), using **last-writer-wins** precedence:

1. **Python entry points (`_discover_entry_point_providers`, `L813-L913`):** Scans `hermes_agent.plugins` entry-point group, filtered by `plugins.enabled` and `plugins.disabled`.
2. **Bundled plugins (`bundled_profiles`, `L940-L964`):** Scans `plugins/model-providers/*` in-tree; records profiles in `_BUNDLED` so `bundled_profile(name)` (`L197-L208`) can always inspect the unmodified stock definition.
3. **Legacy `providers/*.py` modules:** Backwards-compatible drop-in location.
4. **Per-home `$HERMES_HOME` plugins (`_scan_home_layer`, `L612-L637`):** Scans `$HERMES_HOME/plugins/model-providers/` first, then flat `$HERMES_HOME/plugins/` directories whose manifest specifies `kind: model-provider`. Respects `_plugin_disabled()` and `_plugin_recalled()` (`L647-L788`), with failed loads captured cleanly via `plugin_load_error(plugin)` (`L803`) / `plugin_load_errors()` (`L808`).

Key behaviors inside [`providers/__init__.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/__init__.py):
- **Auth registry synchronization:** `_sync_auth_registry()` (`L131-L154`) pushes newly registered profiles into `hermes_cli/auth_plugin_providers.py` via `_safe_worker()` (`L156-L158`).
- **Miss rechecking & custom fallback:** `get_provider_profile(name)` (`L257-L291`) throttles repeated disk rescans on unknown names with `_PLUGIN_DIR_STAMP_TTL_SECONDS = 1.0` (`L76`) via `_miss_recheck_due()` (bounded at `512` entries, `L294-L308`), and falls back to `custom:` or user-named custom configs checked via `_has_named_custom_provider()` (memoized per `config_cache_version`, `L236-L254`).
- **Host matching & vision checks:** `profile_for_host(url, *, metadata=False)` (`L364-L392`) maps URLs via `hostnames` / `metadata_hostnames`. `routed_model_rejects_vision_tool_messages(provider, model)` (`L311-L335`) exposes capability checks across custom/routed targets.
- **Hosted plugins (`plugins.isolation: host`):** `_import_hosted_plugin_dir()` / `_exec_plugin_module()` (`L647-L788`) handle host-isolated plugins, falling back to `_REGISTRATION_ONLY` in-process import when a profile overrides `create_client`.
- **Filesystem mtime coarseness handling:** `_refresh_home_layer()` (`L482-L545`) accounts for coarse filesystem mtime ticks via `_PLUGIN_DIR_MTIME_TICK_NS = 2_000_000_000` (`L79`), callable on demand via `refresh_bound_home()` (`L458`) and `bound_profile_resolver()` (`L435-L448`).

#### Snapshot-Isolated Atomic Hot Reload (`providers/plugin_reload.py`, 304 LOC)
Reloading a modified user plugin cannot safely overwrite `sys.modules` in place while worker threads hold live instances. [`providers/plugin_reload.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/plugin_reload.py) implements copy-on-write snapshot isolation:

1. `tree_fingerprint()` (`L168-L182`) computes a `SHA-1[:12]` digest over relative paths, file sizes, and `mtime_ns` for `.py`, `plugin.yaml`, and `plugin.yml` files (ignoring `_SKIP_DIRS`).
2. `import_into_layer()` (`L185-L224`) deduplicates concurrent reloads using `_in_flight` `threading.Event`s (waiting up to `_IMPORT_WAIT_SECONDS = 10.0`).
3. `_new_root()` (`L106`) and `_snapshot()` (`L144`) materialize an immutable copy of the plugin tree under `<root>/runtime/provider-plugins` (via `PROVIDER_PLUGIN_SNAPSHOT_PARTS`) inside an `owned-<tmp>` directory guarded by `.setup.lock` (`_SETUP_WAIT_SECONDS = 30`) and `owner.lock` (falling back to `unswept-<tmp>` if needed). Dead process snapshots (`_owner_gone` `L58`) are reclaimed atomically by renaming to `.reaping-owned-` in `_claim_dead_roots()` (`L76`) and deleted via `_release_root()` (`L95`).
4. `_import_and_publish()` (`L237-L275`) imports the copied module under synthetic package name `<base>_<sha1_12>`, replays `_completed` registrations, and invokes `_publish()` (`L278-L304`), which swaps the `_HomeLayer` mapping atomically under `_HOME_LAYERS_LOCK` and increments `P._REGISTRY_GENERATION` (`registry_generation()`, `L341`).

---

### 3.3 `hermes_cli/auth.py`, `auth_plugin_providers.py`, `auth_oauth_pkce_plugin.py` & `auth_oauth_grants.py`

#### Home-Scoped Auth Registry & Mirroring (`auth_plugin_providers.py`, 455 LOC)
[`hermes_cli/auth.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth.py) starts with `ProviderConfig` (`L151-L162`), `_REGISTRY_ROWS` (`L177-L242`), `BUILTIN_PROVIDER_IDS` (`L247`), and wraps `PROVIDER_REGISTRY` (`L244`) in `HomeScopedRegistry(dict)` ([`auth_plugin_providers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/auth_plugin_providers.py#L43-L126)). Whenever profiles load for a home, `sync_plugin_provider_registry()` (`L261-L303`) projects plugin `ProviderProfile`s into `ProviderConfig` rows via `register_plugin_provider()` (`L167-L180`) and `override_registry_row()` (`L243-L258`), skipping `_REGISTRY_PLUGIN_SKIP = {"kimi-coding", "kimi-coding-cn", "zai", "openrouter", "custom"}` (`L30`) where bespoke handling applies.

Plugin auth commands dispatch cleanly through `dispatch_plugin_auth()` (`L363-L383`, raising `plugin_missing_auth_handler_error()` at `L386-L400` if absent), `get_plugin_oauth_auth_status()` (`L416-L436`), and `disconnect_refusal()` (`L439-L455`).

#### File-Locked Auth Store (`hermes_cli/auth.py`)
`auth.json` exists both per-profile (`_auth_file_path()`) and globally (`_global_auth_file_path()` / `_load_global_auth_store()`):
- **Atomic & cross-platform locking:** `_file_lock()` (`L640`) uses `fcntl.flock` on POSIX and `msvcrt.locking` on Windows; `_auth_store_lock()` (`L701`) coordinates in-process threads and file descriptors before `_provider_state_transaction` mutates state.
- **Corruption & legacy migration:** `_load_auth_store()` (`L720`) backs up malformed JSON to `.json.corrupt` instead of crashing silently and migrates legacy `"systems"` structures.
- **Permissions:** `_save_private_json()` and `_save_auth_store()` (`L776`) enforce restrictive permissions (`0o600` on files, `0o700` on parent directories).
- **Pool persistence & suppression:** `read_credential_pool()` (`L927`) reads profile-local pool entries with fallback to the global root when configured; `write_credential_pool()` (`L1074`) merges concurrent updates via `_merge_pool_row_generation()` and `_merge_disk_cooldown_state()` so concurrent processes never clobber another worker's token rotation or rate-limit window. `suppress_credential_source()` / `unsuppress_credential_source()` allow disconnecting env/external credentials without editing shell profiles.

#### Secret Validation & `resolve_provider()` 9-Rung Auto-Detection (`L280-L424`, `L1335-L1694`)
- `has_usable_secret()` (`L305`) rejects empty strings, `_PLACEHOLDER_SECRET_VALUES`, and `_PLACEHOLDER_KEY_PREFIXES`.
- `KNOWN_PROVIDER_KEY_PREFIXES = {"openrouter": ("sk-or-",)}` (`L319`) powers `looks_like_openrouter_key()`, preventing an OpenRouter `sk-or-` key exported into `OPENAI_API_KEY` from being misclassified as direct OpenAI (`_usable_declared_secret`, `_resolve_api_key_provider_secret` `L374`).
- `is_provider_explicitly_configured()` (`L1335-L1349`) separates explicit user intent from passive env presence.
- `resolve_provider()` (`L1602`, implemented across `L1411-L1694`) executes a 9-rung detection ladder honoring `_PROVIDER_ALIASES`, `_plugin_aliases()`, and `_NO_AUTO_DETECT_PROVIDERS = {"lmstudio"}` (plus profile `ambient_credentials` exclusions):
  1. Explicit `--api-key` / `--base-url` arguments.
  2. `config.yaml` `model:` configuration.
  3. `OPENROUTER_API_KEY` environment variable or OpenRouter credential pool entry.
  4. Registry `api_key` provider environment variables (skipping `_NO_AUTO_DETECT_PROVIDERS` and `ambient_credentials` exclusions).
  5. `auth.json["active_provider"]` OAuth fallback.
  6. Nous Portal guest/free-tier access (via `resolve_nous_access_token` `L1778-L1871` with 5s cache and `get_nous_auth_status` `L1901-L1915` with 15s cache).
  7. Amazon Bedrock boto3 credential chain.
  8. Plugin status/external-process evidence (`external_auth_evidence`).
  9. Raise formatted `AuthError` (`format_auth_error` `L454-L472`).

#### OAuth PKCE & Single-Use Refresh Grant Protection (`auth_oauth_pkce_plugin.py`, `auth_oauth_grants.py`)
- **`OAUTH_PROVIDER_FLOWS` (`auth.py` `L1951`)** maps interactive OAuth providers (`OAuthProviderFlow`) and defines `_OAUTH_GRANT_DEAD_CODES` (`L1918-L1967`, terminal OAuth error codes such as `invalid_grant` / `refresh_token_reused`).
- **PKCE Engine (`auth_oauth_pkce_plugin.py`, 775 LOC):** `OAuthPKCEConfig.validate_config()` (`L106-L122`) enforces HTTPS (or loopback `localhost`/`127.0.0.1`) endpoints and validates token hosts against an allowlist. `PKCELoopbackSession` generates S256 PKCE verifiers + OIDC nonces, binds a `127.0.0.1` loopback HTTP server alongside `_TerminalPaste` manual paste support (600s default timeout), validates `state` with constant-time `hmac.compare_digest` (`_validate_callback_params`), parses URLs (`parse_oauth_callback_url`), exchanges tokens (`_post_token`), and drives `pkce_auth_handler` and `pkce_refresh_credential`. Crucially, `pkce_refresh_credential` re-reads persisted auth inside the lock before refreshing so if a sibling worker already rotated the refresh token, the caller adopts the fresh token instead of reusing a dead single-use token.
- **Single-Use Grant Guard (`auth_oauth_grants.py`):**
  - `SINGLE_USE_REFRESH_POOL_PROVIDERS = frozenset({"anthropic", "openai-codex", "xai-oauth", "nous"})` (`L27`); `uses_single_use_refresh_grants()` (`L30-L40`) returns `True` for these or any profile setting `single_use_refresh_token=True`.
  - When creating or refreshing agent profiles from templates/snapshots, `strip_cloned_single_use_oauth_grants()` (`L266-L345`) strips single-use OAuth credentials so two profiles never race on the same refresh token; `merge_snapshot_auth_preserving_live_single_use_grants()` (`L79-L221`) preserves live single-use grants during snapshot restoration.
  - `heal_forked_single_use_oauth_grants()` (`L550`) detects previously cloned single-use tokens across homes and records repair completion in `oauth_heal_clean.json` (`L363-L420`).

---

### 3.4 `hermes_cli/providers.py`, `runtime_provider*.py` & `fallback_config.py`: `api_mode` Routing, 9-Rung Runtime Ladder & Custom/Backend Isolation

#### `api_mode` Determination & Host Enforcement (`providers.py` & `runtime_provider.py`)
Valid wire modes are defined in [`runtime_provider.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/runtime_provider.py#L137):
```text
_VALID_API_MODES = {"chat_completions", "codex_responses", "anthropic_messages", "bedrock_converse", "codex_app_server"}
```
(augmented dynamically by plugin-declared `registered_api_modes()`). Meanwhile [`providers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/providers.py#L159-L162) maps legacy transport identifiers via `TRANSPORT_TO_API_MODE`, defines `HERMES_OVERLAYS` (`L28-L93`, `HermesOverlay` at `L16-L26`) and `ProviderDef` (`L98-L112`), normalizes aliases (`_ALIAS_GROUPS`/`ALIASES` `L116-L140`, `normalize_provider` / `normalize_host_provider` `L214-L232`), and distinguishes generic aggregators (`is_aggregator`) from routing-aware aggregators (`is_routing_aggregator`, `L362-L387`).

Wire selection combines exact host validation (defeating lookalike hostname spoofing) with per-provider/per-model rules (`determine_api_mode` `L390-L494`, `_HOST_MANDATED_API_MODES` `L130-L133`, `_detect_api_mode_for_url`, `_parse_api_mode`, `_fallback_api_mode`, `_profile_runtime_api_mode`, `_api_key_provider_api_mode`):

| Host / Provider / Condition | Mandated / Selected `api_mode` | Key Notes |
| :--- | :--- | :--- |
| `api.anthropic.com`, `/anthropic` suffix, `api.kimi.com/coding` | `anthropic_messages` | Host-enforced via `host_mandated_api_mode` / `_HOST_MANDATED_API_MODES` |
| `api.openai.com`, `api.x.ai`, `api.meta.ai`, `api.router.com` | `codex_responses` | Official OpenAI host verified with `is_official_openai_host` |
| `api.actual.inc` | `chat_completions` | Host-enforced |
| `bedrock-runtime.*.amazonaws.com` | `bedrock_converse` | Triple-path handled in `_resolve_bedrock_runtime` |
| `nous` (`anthropic/*` models) | `chat_completions` (default) or `anthropic_messages` | Controlled by `nous_api_mode()` (`nous.anthropic_wire`: `"chat"` \| `"native"` \| `"auto"`) |
| `opencode-zen` / `opencode-go` | Per-model | `opencode_model_api_mode` + symmetric `/v1` stripping in `normalize_opencode_base_url` (`models.py` `L2178-L2264`) |
| `azure-foundry` | Per-model | `azure_foundry_model_api_mode` + `/v1` strip for `anthropic_messages` (`runtime_provider_backends.py` `L26-L109`) |
| `model.openai_runtime: "codex_app_server"` | `codex_app_server` | Applied post-ladder by `_maybe_apply_codex_app_server_runtime` (`runtime_provider.py` `L130-L352`) |

#### The 9-Rung `resolve_runtime_provider()` Ladder (`hermes_cli/runtime_provider.py`, 1,455 LOC)
ContextVars `frozen_runtime_config` and `deferred_token_mint` (`L44-L75`) allow immutable snapshots or deferred credential minting during dry inspection/fallback probing. `resolve_runtime_provider()` (`L1292-L1336`) executes `_ladder_rungs()` (`L1359-L1401`) sequentially:

1. **Disabled provider guard:** Immediately rejects explicitly disabled providers.
2. **Shortcut resolvers:** Handles synthetic targets (`moa`, `anthropic@azure`, `azure-foundry`, `vertex`).
3. **Named custom / local / direct-API alias (`runtime_provider_custom.py`):** Resolves `providers:` dict entries, legacy `custom_providers:` lists, `llamacpp` (`_resolve_llamacpp_runtime` raising `LocalRuntimeUnavailableError`), or `expand_direct_api_alias` (`openai` $\rightarrow$ `custom` + `OPENAI_BASE_URL`). Supports command-based tokens (`key_cmd` via `build_command_token_provider`) and validates credential ownership (`_owning_entry_credential` / `owned_config_url_credential` / `canonical_custom_identity` / `session_provider_identity`).
4. **Local-endpoint bypass:** Bypasses cloud key checks for local loopback endpoints (LM Studio / Ollama / vLLM / llama.cpp).
5. **Explicit CLI/runtime overrides (`_resolve_explicit_runtime` / `_EXPLICIT_RESOLVERS` `L949-L953`):** Resolves caller-passed keys/URLs cleanly without polluting stored pools.
6. **CredentialPool lookup (`_resolve_from_pool` + `choose_pool_key` `L761`):** Selects an active row returning `PoolChoice` (`L793-L835`) with `PoolKey` (`L753-L836`); applies `_POOL_ENTRY_SIMPLE_MODES` (`L640-L645`).
7. **Provider-kind resolvers:** Dispatches across `_OAUTH_RUNTIME_PROVIDERS` (`L989-L998`, `_resolve_oauth_runtime`), `minimax-oauth`, `_resolve_external_process_runtime` (`_is_external_process_provider` `L264-L293`), `_anthropic_env_runtime`, `_resolve_bedrock_runtime` (Mantle `codex_responses`, `AnthropicBedrock` `anthropic_messages`, or `bedrock_converse` at `runtime_provider_backends.py` `L216-L258`), `_resolve_azure_foundry_runtime` (API key + Entra ID `build_token_provider` at `L26-L109`), and `_api_key_provider_runtime` (`L838-L1161`). Host-gating (`_host_derived_api_key`, `openai_env_key_authoritative_for`, `_host_gated_env_key_candidates` `L483-L519`) prevents `OPENAI_API_KEY` or `OPENROUTER_API_KEY` from leaking onto incompatible hosts.
8. **OpenRouter / bare `custom` fallback (`_resolve_openrouter_runtime`, `runtime_provider_backends.py` `L115-L210`):** Enforces strict OpenRouter vs bare `custom` key isolation and `"no-key-required"` sentinel handling for unauthenticated custom endpoints.
9. **Post-ladder `codex_app_server` overlay (`_maybe_apply_codex_app_server_runtime`):** Rewrites `api_mode` when `model.openai_runtime == "codex_app_server"`.

When startup auth fails (`AuthError`), `resolve_runtime_with_fallback()` (`L1408-L1455`) iterates `get_fallback_chain(config)` from [`hermes_cli/fallback_config.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/hermes_cli/fallback_config.py) (which merges `fallback_providers` and legacy `fallback_model`, deduplicating entries, with `scoped_fallback_chain` preventing pinned cron/delegated child runs from inheriting parent fallback chains).

---

### 3.5 `hermes_cli/models.py` & `agent/model_metadata.py`: Catalogs, SWR Cache, Local Detection & Context Lengths

#### Model Catalogs & Stale-While-Revalidate Cache (`hermes_cli/models.py`, 2,645 LOC)
- **Catalog Aggregation:** Combines OpenRouter, Vercel AI Gateway, Nous Portal (`partition_nous_models_by_tier`), static catalogs (`static_catalog` `L568-L576`), plugin `picker_catalog` / `static_models`, and live fetchers (`_PROVIDER_CATALOG_FETCHERS`, `_profile_live_catalog`, `provider_model_ids` `L1509-L1752`).
- **Model Parsing & Auto-Detection:** `parse_model_input()` (`L840-L868`), `detect_provider_for_model()` (`L1107-L1150`), `pick_silent_default_model()` (`L500-L532`), `list_available_providers()` (`L825-L837`), and fast-mode helpers (`model_supports_fast_mode`, `resolve_fast_mode_overrides` `L1225-L1288`).
- **Disk SWR Cache (`L1763-L2645`):** Persists fetched catalogs in `provider_models_cache.json` keyed cleanly by provider + base URL + blake2b `_credential_fingerprint`, with a **1-hour fresh TTL** and **7-day stale-while-revalidate (SWR)** window (`cached_provider_model_ids`, `cached_fetch_api_models`). Endpoint probing (`probe_api_models` `L2275-L2376`) adds a **60-second negative cache** (`_probe_neg_cache`) to avoid hammering offline local servers.

#### 10-Step Context-Length Resolution (`agent/model_metadata.py`)
[`agent/model_metadata.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/model_metadata.py) resolves `get_model_context_length()` (`L2198-L2312`) across 10 ordered sources, backed by `DEFAULT_CONTEXT_LENGTHS` (`L301-L375`), `profile_for_host(..., metadata=True)` (`L450-L488`), OpenRouter `fetch_model_metadata()` (`L906-L951`, 1h cache), live `/v1/models` `fetch_endpoint_model_metadata()` (`L1028-L1085`), `context_length_cache.yaml` (`save_context_length` / `get_cached_context_length` `L1101-L1191`), and error-message parsing (`get_context_length_from_provider_error` `L1250-L1255`). For local runtimes, `detect_local_server_type()` (`L728-L773`) probes endpoints in waterfall order (**LM Studio $\rightarrow$ Ollama $\rightarrow$ llama.cpp $\rightarrow$ vLLM**) and blackholes unreachable hosts for `_ENDPOINT_BLACKHOLE_TTL_SECONDS = 30.0`.

---

### 3.6 `agent/secret_scope.py`, `agent/provider_route_hooks.py`, `agent/credential_pool*.py` & `agent/route_binding.py`

#### Profile-Scoped Secret Isolation (`agent/secret_scope.py`, 583 LOC)
When running multiple bots or gateway profiles inside one Python process, `os.environ` is a toxic global channel. [`agent/secret_scope.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/secret_scope.py) isolates secrets per execution context:

- **Multiplex Gate:** Process-global `_MULTIPLEX_ACTIVE` + context-local `_MULTIPLEX_CONTEXT`, toggled via `set_multiplex_active()` and queried via `serves_routed_profile()`.
- **Fail-Closed `get_secret(name)`:** When multiplexing is active, `get_secret()` reads ONLY from the active `ContextVar` scope (`hermes_scope.push_state` via `set_secret_scope()`), **never** falling back to `os.environ` unless `name` matches `_GLOBAL_ENV_EXACT` or `_GLOBAL_ENV_PREFIXES`. Missing a bound scope in multiplex mode raises `UnscopedSecretError`.
- **Layered Composition (`build_profile_secret_scope` & `refresh_installed_secret_scope`):**
  1. Profile `<home>/.env` parsed through `load_env_file()` (LRU-like `_ENV_FILE_CACHE` max 64 keyed on raw file bytes + `_ENV_FILE_GENERATION` so unchanged `.env` files are zero-copy).
  2. External secret source plugins.
  3. Owner-only bridged `GATEWAY_ALLOW_ALL_USERS`.
  4. Managed `.env` overrides (highest authority).
  5. `${VAR}` expansion via `_expand_dotenv_templates()`.
  - Temporary home overrides use `override_home_secret()` (memoized via `_OVERRIDE_SCOPE_MEMO`).

#### Pure Route Hook Facade (`agent/provider_route_hooks.py`, 173 LOC)
- **Sticky Session Hooks:** `route_profiles()`, `ask_profile()`, and `ask_on_error_path()` degrade gracefully per session if a plugin hook raises, preventing broken user plugins from taking down live turns.
- **Generation-Keyed Pure Cache:** `_PURE_HOOKS` are memoized in `_PURE_MEMO` (bounded at 512 entries, keyed on `providers.registry_generation()`), automatically invalidating cached answers such as `model_api_mode()`, `route_answer()`, and `model_forces_max_completion_tokens()` whenever `plugin_reload.py` swaps a plugin.

#### Pooled Credentials & Single-Use OAuth Refresh Locking (`agent/credential_pool.py`, 2,856 LOC)
[`agent/credential_pool.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool.py), [`credential_pool_selection.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool_selection.py), and [`credential_pool_plugin.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/credential_pool_plugin.py) manage `PooledCredential` rows stored inside `auth.json["credential_pool"]`:

- **States & Rotation Strategies:** Rows carry `STATUS_OK`, `STATUS_EXHAUSTED`, or `STATUS_DEAD`. `CredentialPool` supports `fill_first` (default — preserves KV prompt-cache affinity), `round_robin`, `random`, and `least_used` strategies (`credential_pool_selection.py`).
- **Cooldown Windows & Transient Backoff:** `401` cools down for **5 minutes**, `429`/default for **1 hour**, the **sole non-DEAD credential** cools for **60 seconds** instead of stranding the user completely, plus distinct handling for unverified billing, transient exponential backoff, and per-model cooldowns.
- **Borrowed Global Rows & Root Write-Through:** Named profiles borrow root single-use OAuth rows read-only (`_borrowed_root_ids`); any rotation or status change writes back to the global root (`_write_through_provider_state_to_global_root`, `_update_root_pool_rows`).
- **Deadlock-Free Single-Use Refresh Protocol:**
  1. `_refresh_locked()` enters the pool's in-memory `RLock` + `auth_store_lock`, checks if another thread/process already rotated the credential (via disk re-read + `_merge_pool_row_generation`).
  2. `_post_outside_pool_lock()` **releases the in-memory `RLock` while holding the cross-process file lock** during the network OAuth POST so other threads reading healthy pool rows do not stall.
  3. `_commit_rotation()` persists the new access+refresh token pair atomically; `_fail_closed_unpersisted_rotation()` blocks returning unpersisted single-use tokens that could permanently burn the grant if the process died before disk commit.
  4. `_recover_failed_refresh()` / `recover_failed_plugin_refresh()` re-checks disk state for peer rotations before marking a credential dead.
  5. `_Seeder` inside `load_pool()` initializes pools from singleton credentials, numbered env vars (`VAR_2`, `VAR_3`), and custom pool entries; `credential_pool_plugin.py` dispatches `external_process_login`, `apply_plugin_refresh_result`, and `recover_failed_plugin_refresh`.

#### Mid-Turn Fallback Activation (`agent/route_binding.py` & `agent/chat_completion_helpers.py`)
When a live inference call fails mid-turn, `try_activate_fallback()` ([`chat_completion_helpers.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/chat_completion_helpers.py#L1970-L2032)) iterates the fallback chain and calls `bind_route_entry()` ([`route_binding.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/route_binding.py#L1-L192)) to atomically rebind:
- Active LLM client & `PoolChoice`
- `api_mode`, `base_url`, and extra body / reasoning config
- `context_compressor` context-length budget and prompt model identity (supporting `switch_deferred_by_reset`, `reinstall_primary_runtime()`, and `reinstall_runtime_snapshot()` to restore the original primary provider cleanly at the next turn).

---

### 3.7 Key Plugins Under `plugins/model-providers/`

Representative plugins verified under [`plugins/model-providers/`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/plugins/model-providers):

- **`openrouter`:** `chat_completions` aggregator; enforces `sk-or-` key prefix recognition and custom-URL key isolation in `_resolve_openrouter_runtime`; supplies rich OpenRouter catalog & metadata pricing/context endpoints.
- **`anthropic`:** Native `anthropic_messages` wire (`api.anthropic.com`); single-use OAuth refresh (`SINGLE_USE_REFRESH_POOL_PROVIDERS`) + env fallback (`_anthropic_env_runtime`); prompt-cache markers (`prompt_cache_markers_from_catalog`, `prompt_cache_max_ttl`).
- **`openai-codex`:** OAuth PKCE (`PKCELoopbackSession`) + `codex_responses` / optional `codex_app_server` wire; single-use refresh protection; proactive refresh margin.
- **`nous`:** Nous Portal OAuth (`auth_nous.py` + `resolve_nous_access_token` 5s cache) + guest free-tier fallback; tiered models (`partition_nous_models_by_tier`); `nous_api_mode()` defaulting `anthropic/*` models to `chat_completions` unless `nous.anthropic_wire` specifies `"native"`/`"auto"`.
- **`kimi-coding` (and `kimi-coding-cn`) & `zai`:** Bespoke registry entries excluded from generic sync (`_REGISTRY_PLUGIN_SKIP`); `api.kimi.com/coding` enforces `anthropic_messages`.
- **`qwen-oauth` & `minimax`:** Device-code / OAuth token flows (`start_device_login` / `poll_device_login` / `save_device_login`, `minimax-oauth`).
- **`google` (`__init__.py`, `api_key.py`, `account.py`) & `vertex`:** Multi-mode Gemini API-key and OAuth account flows plus GCP Vertex routing; implements Lane L3 thought-signature replay hooks (`replays_function_thought_signature`, `replay_message_carriers`).
- **`bedrock` & `azure-foundry`:** Cloud IAM/Entra backends (`_resolve_bedrock_runtime` supporting Mantle `codex_responses`, `AnthropicBedrock` `anthropic_messages`, and `bedrock_converse`; `_resolve_azure_foundry_runtime` supporting API key + `build_token_provider` Entra ID token provider + `/v1` stripping for `anthropic_messages`).
- **`opencode-zen` (incl. `opencode-go`):** Dynamic per-model wire selection (`opencode_model_api_mode`) paired with symmetric `/v1` normalization (`normalize_opencode_base_url`).
- **`xai`, `meta-ai`, `router`, `custom`:** Responses/chat profiles (`api.x.ai`, `api.meta.ai`, `api.router.com` $\rightarrow$ `codex_responses`), with `custom` anchoring arbitrary OpenAI/Anthropic-compatible endpoints, `key_cmd`, and local servers (`lmstudio`, `llamacpp`, Ollama, vLLM).

---

## 4. Internal Dependencies & Data Flow

### Credential Refresh & Runtime Fallback Sequence

```mermaid
sequenceDiagram
    participant Caller as AIAgent / CLI
    participant Secret as agent/secret_scope.py
    participant Runtime as runtime_provider.py
    participant Pool as CredentialPool (credential_pool.py)
    participant OAuth as PKCE / OAuth Endpoint
    participant Transport as ChatCompletionsTransport
    participant Binding as route_binding.py

    Caller->>Secret: set_secret_scope(HERMES_HOME)
    Caller->>Runtime: resolve_runtime_with_fallback(config)
    Runtime->>Secret: get_secret(provider env vars)
    Runtime->>Pool: load_pool(provider) & choose_pool_key()
    alt Pooled OAuth token near expiry
        Pool->>Pool: _refresh_locked() + disk re-read
        Note over Pool,OAuth: Release in-memory RLock; hold file lock
        Pool->>OAuth: _post_outside_pool_lock(refresh_token)
        OAuth-->>Pool: New access_token + rotated refresh_token
        Pool->>Pool: _commit_rotation() (+ _update_root_pool_rows if borrowed)
    end
    Runtime-->>Caller: RuntimeCredentials(api_mode, base_url, PoolChoice, client_kwargs)
    Caller->>Transport: _build_kwargs_from_profile(messages, profile)
    Transport->>OAuth: LLM HTTP Request
    alt Mid-turn retryable / quota error
        Transport->>Binding: try_activate_fallback() -> bind_route_entry()
        Binding->>Runtime: Resolve next entry in scoped_fallback_chain()
        Binding-->>Transport: Rebound client, api_mode, context_compressor
    end
```

### Cross-Subsystem Boundary Contracts
- **CLI / Gateway $\rightarrow$ Secret Scope:** Gateway workers MUST invoke `set_multiplex_active(True)` + `set_secret_scope(build_profile_secret_scope(home))` before invoking any `auth` or `runtime_provider` function; otherwise `get_secret()` fails closed with `UnscopedSecretError`.
- **Providers Registry $\rightarrow$ Auth Registry:** `providers/__init__.py` is the single source of truth; `_sync_auth_registry()` updates `HomeScopedRegistry` inside `hermes_cli/auth.py` automatically whenever a home layer loads or atomically reloads.
- **Runtime $\rightarrow$ Agent Loop:** `AIAgent` never interprets raw `auth.json` or `.env` files. It receives only resolved credentials, `api_mode`, `PoolChoice`, and a [`ProviderProfile`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/providers/base.py#L176-L830) queried through [`agent/provider_route_hooks.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/provider_route_hooks.py).

---

## 5. Serverless Android Port Blueprint

Inspecting [`hermes-android/android-harness`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/build.gradle.kts) and OpenDuet's reference engine ([`AgentEngine.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/AgentEngine.kt#L30-L90), [`LlmClient.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/LlmClient.kt#L22-L100), [`LlmRetryPolicy.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/LlmRetryPolicy.kt#L21-L120), [`BrowserAgent.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/BrowserAgent.kt#L70), [`SandboxExecutor.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/SandboxExecutor.kt#L23-L26)) establishes exact constraints for a **100% serverless pure Kotlin + Android** port:

- **`:hermes-core` (Pure Kotlin JVM):** `kotlinx-coroutines-core:1.9.0`, `kotlinx-serialization-json:1.7.3`, `okhttp:4.12.0` — zero Android framework imports, deterministic unit-testable state machines.
- **`:app` (Android Runtime, `compileSdk=36`, `minSdk=26`):** Jetpack Compose BOM `2024.10.01`, `work-runtime-ktx:2.10.2`, `androidx.webkit:webkit:1.12.1`, SQLite/Room (`OpenDuetDatabase` pattern), Android Keystore / `EncryptedSharedPreferences`.

### Component Mapping Table (Hermes Python $\rightarrow$ Kotlin + Android)

| Hermes Python Mechanism | Android Serverless Equivalent | Module Placement |
| :--- | :--- | :--- |
| `ProviderProfile` dataclass + 40 Python plugins (`plugins/model-providers/*`) + `plugin_reload.py` | Immutable `@Serializable ProviderDescriptor` JSON assets + Kotlin `sealed interface ProviderWireAdapter` registry. No dynamic Python `importlib` snapshots needed on Android; custom user providers load from Room/JSON descriptors (or optional JS adapter hooks via `SandboxExecutor`). | `:hermes-core` (`ProviderProfile`, `ProviderRegistry`) |
| `api_mode` routing (`chat_completions`, `codex_responses`, `anthropic_messages`, Gemini SSE) | Unified OkHttp SSE streaming client generalizing OpenDuet [`LlmClient.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/LlmClient.kt#L17-L36) (`/chat/completions`, `/messages`, `:streamGenerateContent?alt=sse`) plus `/responses` (`codex_responses`) and host-mandated exact hostname verification. | `:hermes-core` (`LlmTransportAdapter`) |
| `auth.json` (`0o600` + `fcntl.flock` / `msvcrt.locking`) | Encrypted SQLite/Room (`pool_credentials` table) or `EncryptedSharedPreferences` backed by Android Keystore (`MasterKey`) wrapped in a per-provider `kotlinx.coroutines.sync.Mutex` (single-process mobile sandbox eliminates POSIX/Windows advisory locks). | `:app` (`AndroidAuthVault`) + `:hermes-core` (`CredentialStore` interface) |
| `CredentialPool` + `_refresh_locked` / `_post_outside_pool_lock` | Pure Kotlin `CredentialPoolManager` using two-level synchronization: a short `Mutex` to read/inspect expiry, `withContext(Dispatchers.IO)` network refresh outside the pool selection lock via an explicit per-credential `CompletableDeferred` deduplicating concurrent refreshes, and transactional commit before releasing the access token (preserving single-use refresh grant safety). | `:hermes-core` (`CredentialPoolManager`) |
| `PKCELoopbackSession` (`127.0.0.1` server + terminal paste) | Dual-mode Android PKCE launcher: **(1)** Chrome Custom Tabs with verified `https://` App Link or custom URI scheme callback (preferred OAuth UX), or **(2)** OpenDuet's `BrowserAgent` (`androidx.webkit` WebView + `CookieManager.flush()`) for interactive portal sign-in when external browsers cannot intercept localhost redirects, falling back to an ephemeral `ServerSocket` on `127.0.0.1` for providers whose redirect allowlist requires `http://localhost`. | `:app` (`AndroidOAuthLauncher`, `BrowserAgent`) |
| `proactive_refresh_margin_seconds` background renewal | `WorkManager` (`work-runtime-ktx:2.10.2`) `OneTimeWorkRequest` / `PeriodicWorkRequest` gated on `NetworkType.CONNECTED` refreshing tokens prior to expiry while the app is backgrounded. | `:app` (`TokenRefreshWorker`) |
| `secret_scope.py` (`ContextVar` + `UnscopedSecretError`) | `ProfileSecretScopeElement(val profileId: String, val secrets: Map<String, String>) : AbstractCoroutineContextElement` checked via `coroutineContext[ProfileSecretScopeElement]` — automatically inherited across `withContext` / `SupervisorJob` child tasks (matching OpenDuet [`AgentEngine.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/AgentEngine.kt#L43)) and never touching `System.getenv()`. | `:hermes-core` (`SecretScope`) |
| `try_activate_fallback` + `route_binding` + `LlmRetryPolicy` | Combine OpenDuet's [`LlmRetryPolicy.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/LlmRetryPolicy.kt#L21-L120) (`ErrorKind.RateLimit`, `TransientServer`, `NetworkUnreachable`, `FailoverCandidate`, `NonRetryable`) and `cooldownUntilMs` ([`LlmClient.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/LlmClient.kt#L67-L100)) with Hermes's `scopedFallbackChain()` and `CredentialPool` per-credential cooldowns (5m `401`, 1h `429`, 60s sole non-dead). | `:hermes-core` (`FallbackRouter`, `RetryPolicy`) |
| `detect_local_server_type` + `external_process_login` + `key_cmd` | Replace desktop CLI spawning (`process_command` / `key_cmd`) with Android-safe equivalents: HTTP probing on `127.0.0.1` (for on-device llama.cpp JNI bindings, MediaPipe, or Termux local servers) + blackhole TTL cache (`30s`), and OpenMinis-style JS/HTTP micro-adapters executed inside an isolated [`SandboxExecutor`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/SandboxExecutor.kt#L23-L26) WebView without shell execution privileges. | `:app` (`LocalEndpointProbe`, `SandboxAdapterBridge`) |

### Key Android Design Invariants to Preserve
1. **Single-Use Refresh Token Atomicity:** Never copy `anthropic`, `openai-codex`, `xai-oauth`, or `nous` refresh tokens across user profiles (`singleUseRefreshToken = true`). Store a single encrypted credential row per account ID in `:app` and coalesce concurrent refresh requests via a `ConcurrentHashMap<String, Deferred<RefreshOutcome>>` in `:hermes-core` so two concurrent `AgentEngine` background workers (`SupervisorJob + Dispatchers.IO`) never submit the same single-use refresh token twice.
2. **Exact Hostname Mandates & Key-Prefix Isolation:** Re-implement `hostMandatedApiMode(baseUrl)` using strict URI `host` equality (never substring checks) and verify `sk-or-` prefixes before routing credentials to OpenAI vs OpenRouter.
3. **Fail-Closed Coroutine Secret Scope:** Multi-profile or background `WorkManager` / `SupervisorJob` tasks MUST enter `withContext(SecretScope.forProfile(profileId))` before resolving credentials so background workers cannot accidentally consume another profile's API key.
4. **SWR Model Catalog Persistence:** Port `provider_models_cache.json` to an encrypted/private file or SQLite blob (`provider_id + base_url + sha256_prefix(credential)`) honoring the **1-hour fresh TTL**, **7-day SWR fallback**, and **60-second probe negative cache** so mobile startups on flaky cellular networks stay instantaneous.
