# Hermes Agent Complete Module Inventory (100% Non-Test Python Coverage)

- **Repository:** `NousResearch/hermes-agent` (`main`)
- **Total Non-Test Python Files:** `3550`
- **Total Python LOC:** `1,180,638`
- **Total Classes:** `4,124`
- **Total Top-Level Functions:** `40,855`
- **Total `SKILL.md` Files:** `185`
- **Total `.ts/.tsx/.js` Files (UI/TUI/Website/Tests-exempt):** `6796`
- **AST Parse Errors:** `0`

## Package Summary

| Package | Python Files | Total LOC | Classes | Top-Level Functions |
|---|---:|---:|---:|---:|
| `hermes_cli` | 943 | 349,881 | 788 | 13769 |
| `agent` | 524 | 179,778 | 517 | 6479 |
| `gateway` | 440 | 150,660 | 339 | 4247 |
| `plugins` | 306 | 82,727 | 242 | 2062 |
| `tools` | 267 | 82,280 | 249 | 2972 |
| `scripts` | 209 | 60,730 | 125 | 2105 |
| `persistence` | 170 | 54,682 | 454 | 1508 |
| `tui_gateway` | 131 | 52,500 | 1014 | 1834 |
| `optional-skills` | 95 | 27,049 | 19 | 864 |
| `cron` | 69 | 23,301 | 42 | 840 |
| `pm` | 60 | 19,584 | 79 | 724 |
| `terminal_backends` | 49 | 17,960 | 46 | 527 |
| `<root>` | 34 | 14,753 | 46 | 458 |
| `approval` | 42 | 10,622 | 18 | 414 |
| `speech` | 33 | 10,068 | 30 | 378 |
| `skills` | 47 | 9,778 | 2 | 292 |
| `acp_adapter` | 22 | 6,899 | 13 | 200 |
| `bots` | 20 | 5,439 | 16 | 261 |
| `browser` | 16 | 5,277 | 13 | 256 |
| `session_rules` | 18 | 5,117 | 27 | 245 |
| `website` | 7 | 2,769 | 0 | 80 |
| `hermes_platform` | 19 | 2,650 | 30 | 144 |
| `providers` | 3 | 2,192 | 5 | 57 |
| `utils` | 9 | 1,986 | 4 | 102 |
| `hermes_agent` | 7 | 700 | 4 | 10 |
| `apps` | 5 | 636 | 1 | 15 |
| `ui-tui` | 4 | 589 | 1 | 11 |
| `docker` | 1 | 31 | 0 | 1 |

## Top Cross-Package Dependencies

| Source Package | Target Package | Import Edges |
|---|---|---:|
| `hermes_cli` | `agent` | 668 |
| `gateway` | `hermes_cli` | 489 |
| `hermes_cli` | `<root>` | 467 |
| `agent` | `hermes_cli` | 450 |
| `gateway` | `agent` | 417 |
| `hermes_cli` | `gateway` | 287 |
| `plugins` | `gateway` | 248 |
| `gateway` | `persistence` | 234 |
| `tui_gateway` | `hermes_cli` | 218 |
| `gateway` | `<root>` | 214 |
| `hermes_cli` | `tools` | 194 |
| `plugins` | `hermes_cli` | 186 |
| `tui_gateway` | `agent` | 180 |
| `hermes_cli` | `pm` | 177 |
| `tools` | `agent` | 172 |
| `agent` | `tools` | 169 |
| `agent` | `<root>` | 163 |
| `tools` | `hermes_cli` | 148 |
| `tools` | `<root>` | 142 |
| `plugins` | `agent` | 139 |
| `hermes_cli` | `utils` | 135 |
| `<root>` | `hermes_cli` | 91 |
| `gateway` | `tools` | 80 |
| `plugins` | `providers` | 77 |
| `scripts` | `pm` | 73 |
| `tools` | `terminal_backends` | 72 |
| `tui_gateway` | `<root>` | 72 |
| `agent` | `utils` | 69 |
| `tools` | `hermes_agent` | 67 |
| `tui_gateway` | `gateway` | 67 |
| `scripts` | `hermes_cli` | 64 |
| `cron` | `hermes_cli` | 63 |
| `gateway` | `tui_gateway` | 63 |
| `hermes_cli` | `persistence` | 62 |
| `agent` | `gateway` | 61 |
| `<root>` | `agent` | 60 |
| `gateway` | `approval` | 57 |
| `persistence` | `session_rules` | 57 |
| `agent` | `session_rules` | 55 |
| `hermes_cli` | `hermes_platform` | 55 |
| `gateway` | `terminal_backends` | 54 |
| `hermes_cli` | `terminal_backends` | 52 |
| `tools` | `utils` | 51 |
| `cron` | `<root>` | 47 |
| `cron` | `gateway` | 46 |

## Package: `hermes_cli` (943 files, 349,881 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `hermes_cli/__init__.py` | 76 | — | __getattr__(L10), _ensure_utf8(L42) | 2 |
| `hermes_cli/_early_recovery.py` | 1480 | _Holder(L544-545) | restore_quarantined_shims(L19), _should_skip_external_secret_sources(L70), _project_root(L84), _read_marker_attempts(L88), _process_state(L114), _pid_is_running(L149) (+58) | 10 |
| `hermes_cli/_early_recovery_zip.py` | 289 | ZipSwapLock(L28-40) | zip_swap_owner_lock(L44), write_zip_swap_journal(L86), zip_entry_identity(L96), _drop_path(L114), _parse_zip_swap_journal(L143), _discard_unless_owned(L167) (+3) | 1 |
| `hermes_cli/_install_repair.py` | 351 | — | _sync_windows_cli_launchers(L11), _is_windows(L16), _normalize_windows_path(L27), _windows_user_path_entries(L39), ensure_windows_bin_launchers(L56), _read_user_path_raw(L216) (+2) | 3 |
| `hermes_cli/_launchers.py` | 1202 | — | _inline_string_literal(L31), runtime_command(L39), print_runtime_command(L75), installation_command(L87), sealed_service_launcher(L104), publishes_service_launcher(L120) (+34) | 6 |
| `hermes_cli/_old_updater.py` | 279 | RetiredUpdaterHook(L247-248) | _is_historical_update_frame(L32), in_historical_update(L51), _historical_context(L71), _run_child(L124), _run_in_custody(L165), _checkout_custody(L195) (+3) | 0 |
| `hermes_cli/_parser.py` | 526 | HermesArgumentParser(L356-382) | _cfg_path(L30), top_level_value_flag_sets(L44), command_argv(L69), _inherited_flag(L84), _add_top_level_flags(L146), _build_chat_parser(L224) (+10) | 6 |
| `hermes_cli/_scan_venv_blockers.py` | 48 | — | _is_pausable_gateway(L14), main(L27) | 1 |
| `hermes_cli/_secrets_common.py` | 209 | — | console_safe(L30), yn(L40), section_cfg(L44), cfg_str(L49), arg(L54), flag(L59) (+10) | 4 |
| `hermes_cli/_startup_fast.py` | 270 | — | _read_text(L46), project_root_str(L55), normalize_hermes_home_env(L68), _realpath_or_self(L87), ensure_project_root_on_path(L101), is_global_fast_version_argv(L110) (+10) | 6 |
| `hermes_cli/_subprocess_compat.py` | 1030 | — | run(L62), harden_git_argv(L69), split_command_line(L98), restore_ambient_pythonpath(L127), resolve_node_command(L150), windows_detach_flags(L181) (+29) | 9 |
| `hermes_cli/_update_takeover.py` | 230 | — | prepare(L15), _arm_fleet_obligation(L68), _head_sha(L83), _publish_gateway_exit_code(L113), _record_failure(L124), main(L134) (+2) | 15 |
| `hermes_cli/active_sessions.py` | 877 | ActiveSessionRegistryError(L31-32), ActiveSessionRefusal(L123-136), _FileLock(L218-240), ActiveSessionLease(L487-504) | coerce_max_concurrent_sessions(L35), resolve_max_concurrent_sessions(L51), format_age(L68), summarize_holders(L76), active_session_limit_message(L91), format_refusal_stderr(L139) (+38) | 4 |
| `hermes_cli/agent_plugins.py` | 548 | AgentPluginServerDeclaration(L42-44), AgentPluginError(L60-61), AgentPluginDiagnostic(L65-67), AgentPluginSkill(L71-76), AgentPluginPackage(L80-90) | liveness_for(L22), _set_liveness(L28), _clear_liveness(L37), _server_declarations(L98), _server_trust(L146), _server_timeouts(L167) (+23) | 4 |
| `hermes_cli/anon_auth.py` | 1176 | AnonCredentialDead(L68-72), MintFailure(L545-564) | _anon_err(L75), friendly_wait(L133), anon_failure_copy(L150), guest_allowed(L156), is_guest_state(L169), is_anonymous_request(L173) (+52) | 14 |
| `hermes_cli/anon_challenge.py` | 494 | BrowserChallenge(L73-83), AnonChallengeRequired(L86-96), _ProfileChallenge(L205-212) | signin_required_error(L99), server_message(L106), client_surface(L119), client_info(L133), user_agent(L141), _same_origin(L150) (+22) | 7 |
| `hermes_cli/anon_sign_in.py` | 386 | SignInState(L58-74), Code(L78-95), Waiting(L99-105), Completed(L109-134), Cancelled(L138-145), TimedOut(L149-156) (+2) | format_wait_line(L43), _failed_from_exception(L205), _default_persist_guard(L219), _account_email(L227), _handoff_lines(L234), _handoff_status(L239) (+2) | 7 |
| `hermes_cli/anon_sign_in_cli.py` | 84 | — | render_sign_in_cli_code(L11), drain_sign_in_copy(L20), render_sign_in_cli(L36), upgrade_guest(L71) | 4 |
| `hermes_cli/approval_mode.py` | 66 | ApprovalModeResult(L20-24) | _effective_mode(L27), run_approval_mode_command(L33) | 2 |
| `hermes_cli/approval_transport.py` | 185 | ApprovalDecision(L32-37), ApprovalRequest(L41-78), ApprovalTransportResult(L82-86), RegisteredApprovalTransport(L90-96) | _deny(L99), invoke_approval_transport(L103), _validate_decision(L167) | 0 |
| `hermes_cli/approvals_suggest.py` | 401 | Proposal(L71-85) | _store_target(L92), _shown_store(L103), _json_or_none(L113), _iter_terminal_calls(L120), _blocked_tool_call_ids(L136), scan_approval_history(L145) (+11) | 7 |
| `hermes_cli/approvals_test.py` | 167 | — | evaluate_command(L29), _render_text(L139), approvals_test_command(L152) | 2 |
| `hermes_cli/archive_safe.py` | 210 | — | _fsync_parent(L16), normalize_archive_parts(L35), make_targz(L52), _create_archive_symlinks(L89), _symlink(L137), safe_extract_targz(L148) (+2) | 0 |
| `hermes_cli/auth.py` | 2390 | ProviderConfig(L151-162), OAuthProviderFlow(L1919-1941) | is_actual_local_base_url(L122), normalize_actual_base_url(L131), _api_key_provider(L165), get_anthropic_key(L265), _is_placeholder_shape(L291), has_usable_secret(L305) (+109) | 39 |
| `hermes_cli/auth_codex.py` | 1311 | — | _codex_relogin_command(L42), _parse_retry_after_seconds(L48), _stripped(L55), _clear_pool_entry_status(L59), _codex_access_token_is_expiring(L66), _codex_base_url(L71) (+46) | 15 |
| `hermes_cli/auth_codex_browser.py` | 169 | — | _codex_login_flow(L48), codex_oauth_login(L62), _codex_browser_authorize_url(L81), _codex_browser_exchange_code(L88), _codex_browser_login(L110) | 6 |
| `hermes_cli/auth_commands.py` | 1088 | _OAuthAddSpec(L294-306) | _get_custom_provider_entries(L39), _configured_provider_entry(L57), _resolve_custom_provider_input(L65), _builtin_provider_id(L88), _normalize_provider(L94), _typed_provider(L102) (+47) | 21 |
| `hermes_cli/auth_constants.py` | 168 | AuthError(L124-139) | _provider_error_factory(L142), _decode_jwt_claims(L158) | 0 |
| `hermes_cli/auth_declared_providers.py` | 149 | — | default_api_key_base_url(L20), resolve_provider_base_url(L24), provider_env_base_url(L39), resolve_declared_api_key_provider(L58), relay_probe_api_key(L110), custom_catalog_probe_api_key(L126) | 11 |
| `hermes_cli/auth_device_flow.py` | 482 | DeviceFlowCancelled(L329-330) | _is_remote_session(L52), _names_console_browser(L66), _can_open_graphical_browser(L71), _ssh_user_at_host(L94), _pkce_code_verifier(L105), _pkce_code_challenge(L109) (+15) | 8 |
| `hermes_cli/auth_error_copy.py` | 163 | DeviceCodeExpired(L33-36), SignInCopyError(L43-48) | is_network_error(L51), is_device_code_expired(L59), is_cancelled(L65), device_flow_error(L70), _details_line(L84), _classify(L92) (+3) | 3 |
| `hermes_cli/auth_external_process.py` | 57 | — | external_process_command(L13), resolve_external_process_command(L20), external_process_launch_env_names(L42), env_writer_launch_denylist(L52) | 5 |
| `hermes_cli/auth_minimax.py` | 363 | — | _minimax_response_error_text(L29), _minimax_post_form(L53), _minimax_pkce_pair(L61), _minimax_request_user_code(L69), _minimax_expired_in_looks_like_unix_ms(L93), _minimax_resolve_token_expiry_unix(L98) (+10) | 3 |
| `hermes_cli/auth_model_picker.py` | 404 | _ModelPickerRows(L54-205) | _confirm_selection_guards(L21), _picker_order(L208), _print_numbered_rows(L231), _prompt_model_selection(L250), model_choice_save_count(L382), _save_model_choice(L386) | 10 |
| `hermes_cli/auth_nous.py` | 1938 | _NousRuntimeResolve(L1147-1289) | _unusable_invoke_jwt_error(L40), _token_fingerprint(L54), _oauth_trace(L60), _iso_after(L70), _apply_nous_grant_expiry(L95), nous_grant_expiring(L116) (+71) | 18 |
| `hermes_cli/auth_oauth_grants.py` | 879 | _HealPass(L650-787) | uses_single_use_refresh_grants(L30), _block_tokens(L52), _is_forkable_pool_row(L58), _is_oauth_pool_payload(L68), merge_snapshot_auth_preserving_live_single_use_grants(L79), _is_pkce_row(L223) (+23) | 8 |
| `hermes_cli/auth_oauth_pkce_plugin.py` | 775 | OAuthLoginCancelled(L50-51), OAuthPKCEConfig(L55-85), _TerminalPaste(L318-381), PKCELoopbackSession(L446-615) | _err(L88), _host_allowed(L92), _endpoint_host(L96), validate_config(L106), _post_token(L124), _token_fields(L146) (+15) | 6 |
| `hermes_cli/auth_openrouter.py` | 132 | — | _openrouter_exchange_code(L27), _openrouter_headless_code(L58), _openrouter_loopback_code(L70), _openrouter_pkce_login(L101), _openrouter_pconfig(L113), get_openrouter_auth_status(L120) (+1) | 4 |
| `hermes_cli/auth_plugin_providers.py` | 455 | HomeScopedRegistry(L43-126) | _resolver(L129), _builtin_ids(L134), _home_row(L144), _api_key_env_fields(L160), register_plugin_provider(L167), _profile_row(L183) (+19) | 4 |
| `hermes_cli/auth_qwen.py` | 160 | — | _qwen_cli_auth_path(L29), _read_qwen_cli_tokens(L33), _save_qwen_cli_tokens(L49), _qwen_access_token_is_expiring(L56), _refresh_qwen_cli_tokens(L64), _mark_qwen_oauth_active(L112) (+3) | 2 |
| `hermes_cli/auth_store_paths.py` | 39 | — | _resolved_key(L9), store_lock_path(L17), open_lock_file(L30) | 0 |
| `hermes_cli/auth_store_read.py` | 26 | — | read_store_text(L16) | 1 |
| `hermes_cli/auth_xai.py` | 735 | — | _clean(L32), _token_pair(L36), _xai_oauth_state_from_store(L43), _xai_oauth_state_has_usable_tokens(L74), _read_xai_oauth_tokens(L78), _write_through_xai_oauth_to_global_root(L105) (+26) | 9 |
| `hermes_cli/auth_zai_kimi.py` | 206 | — | _zai_error_code(L47), _zai_probe_is_transient(L58), _probe_single_zai_endpoint(L66), detect_zai_endpoint(L90), _zai_cached_endpoint(L124), detect_cached_zai_base_url(L147) (+1) | 3 |
| `hermes_cli/azure_detect.py` | 270 | DetectionResult(L39-53) | _resolve_credential(L56), _authed_request(L76), _read_limited_response_body(L91), _http_get_json(L98), _strip_trailing_v1(L121), _looks_like_anthropic_path(L126) (+5) | 2 |
| `hermes_cli/backend_migration_marker.py` | 40 | — | backend_retired_by_migration(L23) | 1 |
| `hermes_cli/backend_retirement.py` | 103 | RetirementFence(L14-100) | — | 1 |
| `hermes_cli/backup.py` | 1974 | BackupInProgressError(L189-190), _SQLiteSnapshotError(L193-194) | _foreign_db_holder_pids(L59), _snapshot_recovery_hint(L74), _in_excluded_root_dir(L123), _backup_operation_lock(L198), _collect_memory_provider_external_paths(L236), _iter_external_files(L268) (+50) | 22 |
| `hermes_cli/backup_atomic.py` | 117 | — | _fsync_file(L16), _fsync_staged_dir(L25), _sync_tree(L45), _normalize_private_modes(L55), publish_private_tree(L71), _atomic_output_path(L93) | 2 |
| `hermes_cli/backup_cron_prompts.py` | 233 | — | _load_cron_jobs_doc(L20), _cron_jobs_list(L41), _prompt_degraded(L51), _snapshot_prompts_by_id(L62), _restore_degraded_prompts(L74), _restore_under_cron_lock(L93) (+2) | 3 |
| `hermes_cli/backup_integrity.py` | 95 | — | _query_ro_sqlite(L19), verify_sqlite_integrity(L43) | 6 |
| `hermes_cli/backup_keep_host.py` | 755 | KeepHostRefused(L124-125), KeepHostImport(L358-617) | host_env_key(L128), _env_name(L132), _host_lines(L139), merge_env(L144), merge_config(L162), merge_auth(L172) (+23) | 17 |
| `hermes_cli/backup_restore.py` | 797 | — | _is_store_file(L47), _foreign_db_holder_pids(L52), _auth_restore_target(L98), _restore_auth_json(L122), before_store_publish(L184), _safe_restore_db(L194) (+15) | 12 |
| `hermes_cli/backup_sqlite.py` | 291 | _SQLiteBackupTimeout(L22-23), _SQLiteBackupRestarted(L32-33), _CopyRate(L56-63), _OffThreadCopy(L130-155) | _close_quietly(L26), _uses_wal(L49), _stepped_attempt(L66), _stepped_rollback_journal_copy(L96), _wal_copy_until_deadline(L114), _safe_copy_db(L158) (+3) | 0 |
| `hermes_cli/backup_staging.py` | 208 | — | _plain_path(L37), _marker(L48), is_backup_staging(L52), _lock(L68), _stage_entries(L80), _remove_payload(L87) (+6) | 1 |
| `hermes_cli/bang_shell.py` | 141 | — | is_bang_command(L23), parse_bang_command(L32), bang_shell_enabled(L41), resolve_bang_cwd(L58), check_bang_approval(L71), _bang_env(L89) (+1) | 4 |
| `hermes_cli/banner.py` | 772 | — | _check_via_pypi(L30), check_via_pypi(L35), _quiet(L40), cprint(L48), _active_skin(L58), _skin_color(L64) (+38) | 18 |
| `hermes_cli/blueprint_cmd.py` | 254 | BlueprintCommandResult(L15-24) | _resolve_origin(L27), _parse_kv(L45), _pick(L58), match_blueprint(L67), _humanize_schedule(L101), build_blueprint_seed(L109) (+5) | 5 |
| `hermes_cli/boot_bootstrap.py` | 372 | _RecordLock(L180-241) | read_git_head(L38), _git_binary(L69), current_install_identity(L96), _argv_ignores_config(L118), record_path(L128), read_last_known(L136) (+9) | 9 |
| `hermes_cli/browser_connect.py` | 1168 | _Browser(L40-53), LaunchAttempt(L1086-1091), ChromeDebugLaunch(L1095-1117) | real_profile_data_dir(L181), _first_present(L206), chromium_executable(L210), _classify_default(L229), _windows_shell_progid(L240), _windows_registry_progid(L260) (+44) | 5 |
| `hermes_cli/browser_credential.py` | 77 | — | current(L32), generation_of(L38), generation(L43), is_current(L48), current_if(L53), on_rotate(L63) (+1) | 1 |
| `hermes_cli/browser_preview_signins.py` | 74 | — | _read_cookies(L22), _portable(L38), export_signins(L46), run_export_signins(L65) | 2 |
| `hermes_cli/browser_runtime.py` | 91 | — | _configured_executable(L24), _pm_executable(L33), _baked_executable(L38), _pm_has_no_chromium(L46), _system_executable(L51), chromium_executable(L61) (+1) | 4 |
| `hermes_cli/build_info.py` | 6 | — | get_code_identity(L4) | 0 |
| `hermes_cli/bundled_app.py` | 179 | NotBundledApp(L44-45), BundleLayout(L49-60) | resolve_bundle_layout(L63), _resolve_launcher(L109), _files(L144), _only(L152), launch_detached(L156) | 1 |
| `hermes_cli/bundles.py` | 179 | — | _console(L18), _fail(L22), _cmd_list(L27), _cmd_show(L53), _cmd_create(L69), _cmd_delete(L106) (+3) | 2 |
| `hermes_cli/callbacks.py` | 100 | — | _invalidate(L12), _clear_secret_input(L19), _skipped(L30), _secret_result(L36), prompt_for_secret(L53) | 4 |
| `hermes_cli/catalog_platform_listing.py` | 204 | CatalogPlatform(L36-50) | badge_for(L53), refresh_platform_plugins(L61), _mtime_ns(L72), platform_list_signature(L79), installed_catalog_names(L91), provided_platforms(L112) (+5) | 13 |
| `hermes_cli/catalog_platforms.py` | 166 | — | _configured(L30), _served_env(L38), _catalog_entries(L58), _left_core_env(L68), pending_entries(L77), recover_in(L100) (+1) | 9 |
| `hermes_cli/chat_catalog.py` | 136 | — | note_generation_model(L46), model_id_is_generation(L52), _tag_list_is_generation(L57), _output_modalities_are_generation(L63), catalog_item_is_generation(L70), note_catalog_item(L97) (+3) | 0 |
| `hermes_cli/chat_launch.py` | 101 | — | hermes_command(L12), _short_resume_id(L34), _branch_lineage(L47), print_exit_summary(L62) | 7 |
| `hermes_cli/checkpoints.py` | 220 | — | _fmt_age(L15), cmd_status(L28), _print_archives(L60), cmd_prune(L65), _confirm(L120), _confirmed(L128) (+3) | 3 |
| `hermes_cli/cli_abandoned_turn.py` | 119 | AbandonedTurn(L20-26) | adopt_turn_state(L29), stamp_settled_session(L44), wait_for_abandoned_turn(L51), deliver_leftover_steer(L98), defer_message(L110) | 4 |
| `hermes_cli/cli_agent_setup_mixin.py` | 932 | CLIAgentSetupMixin(L257-932) | _single_query_clarify_callback(L15), _current_runtime(L28), _route_signature(L43), _cooldown_cause(L50), _credential_pool_notice(L61), _resume_counts(L88) (+9) | 32 |
| `hermes_cli/cli_auto_maintenance.py` | 73 | — | _run_state_db_auto_maintenance(L16) | 2 |
| `hermes_cli/cli_backtrack.py` | 385 | BacktrackResend(L26-37), CLIBacktrackMixin(L40-385) | — | 8 |
| `hermes_cli/cli_backtrack_browse.py` | 128 | — | transcript_turns(L23), _block(L47), transcript_rows(L57), pager_geometry(L74), scroll_into_view(L83), fit_browse_hint(L93) (+1) | 4 |
| `hermes_cli/cli_backup_command.py` | 23 | — | run_backup_command(L15) | 1 |
| `hermes_cli/cli_billing_mixin.py` | 1165 | CLIBillingMixin(L123-1165) | _cancel_row(L48), _portal_row(L53), _allow_remote_spending_choices(L57), _topup_menu_choices(L63), _add_card_choices(L72), _auto_reload_top_choices(L79) (+7) | 9 |
| `hermes_cli/cli_browser_gateway.py` | 74 | — | _gateway_is_remote(L12), gateway_browser(L22), _normalize_cdp_url(L56) | 3 |
| `hermes_cli/cli_chat_error_copy.py` | 96 | — | _short(L31), refusal_text(L36), chat_error_response(L57), agent_init_failure_message(L87) | 4 |
| `hermes_cli/cli_chat_turn_mixin.py` | 979 | CLIChatTurnMixin(L49-948) | _program_outcome(L32), print_reply_box(L951) | 34 |
| `hermes_cli/cli_commands_handoff.py` | 193 | CLIHandoffMixin(L28-193) | _db_unavailable_line(L15), _local_handoff_store(L20) | 7 |
| `hermes_cli/cli_commands_mixin.py` | 1901 | CLICommandsMixin(L389-1901) | _attempt(L53), _take_flag(L62), _summarize_paths(L73), _ellipsize(L79), _persist_display_choice(L137), _split_scope_flags(L145) (+12) | 67 |
| `hermes_cli/cli_commands_session_tools.py` | 414 | CLICommandsSessionToolsMixin(L103-315), _TTYBuf(L391-394) | _cp(L22), _pr(L29), _save(L35), _dim(L41), _dim_line(L47), _accent(L52) (+13) | 17 |
| `hermes_cli/cli_commands_worktree.py` | 36 | — | enter_new_worktree(L9) | 7 |
| `hermes_cli/cli_config_load.py` | 246 | — | _cli(L20), _load_prefill_messages(L27), _resolve_prefill_messages_file(L52), _parse_reasoning_config(L63), _parse_service_tier_config(L72), _mirror_config_to_env(L141) (+3) | 7 |
| `hermes_cli/cli_cron_lines.py` | 224 | — | _cron(L14), cron_overview_lines(L20), cron_list_lines(L45), _normalize_skills(L83), _parse_cron_flags(L93), _add_lines(L124) (+3) | 4 |
| `hermes_cli/cli_enter_burst.py` | 77 | — | note_text_change(L27), handle_burst_enter(L41) | 0 |
| `hermes_cli/cli_footer_split.py` | 39 | FooterSplit(L19-39) | — | 0 |
| `hermes_cli/cli_info_lines.py` | 68 | — | platforms_verb_notice(L13), _box(L20), toolsets_lines(L26), platforms_lines(L39) | 4 |
| `hermes_cli/cli_info_mixin.py` | 1184 | BannerPlan(L96-102), CLIInfoMixin(L123-1184) | _tool_progress_label(L39), _reload_mcp_choices(L47), _help_section_title(L68), _ascii_box(L73), _toolset_map(L81), _skill_line(L90) (+1) | 46 |
| `hermes_cli/cli_init_mixin.py` | 629 | CLIInitMixin(L124-629) | _adopt_gateway_toolsets(L29), _gateway_launch(L42), _explicit_launch_skills(L72), _record_shell_hook_consent(L84), lease_handed_over(L103) | 30 |
| `hermes_cli/cli_inline_images.py` | 95 | — | _zero_width(L42), _passthrough(L46), image_rows(L51), vscode_images_hint(L69), print_inline_images(L80) | 3 |
| `hermes_cli/cli_loops_mixin.py` | 901 | CLILoopsMixin(L80-901) | _fresh_start(L15), _preview(L20), _queue_usage(L24), _parse_queue_index(L28), _print_decision_message(L62), _goal_blocks_loop_tick(L71) | 23 |
| `hermes_cli/cli_modal_mixin.py` | 1387 | ClarifyLine(L51-97), CLIModalMixin(L145-1387) | _raise_if_unanswered(L24), _approval_outcome_label(L46), _approval_gate_on(L100), _gated_confirm(L113) | 11 |
| `hermes_cli/cli_model_switch_mixin.py` | 1173 | CLIModelSwitchMixin(L458-1173) | _rollback_model_switch(L38), _runtime_fields(L54), _resolve_cli_reasoning(L58), stored_session_route(L72), _main_slot_serves(L117), _heal_bare_custom_provider(L124) (+12) | 33 |
| `hermes_cli/cli_modern_layout.py` | 393 | — | is_modern(L26), layout_from_config(L30), busy_input_mode_from_config(L35), _skin_hex(L40), _fg(L45), _brand_glyph(L53) (+28) | 6 |
| `hermes_cli/cli_output.py` | 86 | — | print_info(L10), print_success(L14), print_warning(L18), print_error(L22), print_header(L26), print_truncated(L30) (+3) | 3 |
| `hermes_cli/cli_panel.py` | 28 | _Panel(L6-28) | — | 1 |
| `hermes_cli/cli_process_dock.py` | 112 | — | _last_output_line(L22), process_status(L30), process_rows(L39), process_activity(L81), process_glyph(L92), process_tail(L96) (+1) | 2 |
| `hermes_cli/cli_process_notifications.py` | 97 | CLIProcessNotificationsMixin(L4-96) | — | 6 |
| `hermes_cli/cli_reload_command.py` | 26 | — | run_reload_command(L14) | 2 |
| `hermes_cli/cli_render.py` | 1050 | _SkinAwareAnsi(L313-343), _PaintedLine(L490-493), ChatConsole(L896-916) | _cli(L26), _strip_reasoning_tags(L39), _assistant_content_as_text(L71), _assistant_copy_text(L82), _hex_to_ansi(L102), _luminance_from_hex(L122) (+48) | 8 |
| `hermes_cli/cli_session_dock.py` | 101 | — | sync_automation(L17), goal_line(L29), countdown(L41), loop_row(L55), _prompt_text(L79), queued_prompts(L87) | 2 |
| `hermes_cli/cli_session_mixin.py` | 1242 | CLISessionMixin(L212-1242) | _user_turn_indices(L24), _timestamp_or(L34), _squash(L46), _dim_notice(L52), _reset_model_to_config_default(L61), _apply_new_session_title(L113) (+4) | 32 |
| `hermes_cli/cli_session_switch.py` | 43 | — | _end_current_session(L11), _sync_agent_to_session(L22) | 1 |
| `hermes_cli/cli_shutdown.py` | 399 | — | _cli(L20), _sync_process_session_id(L27), _flush_logging_and_stdio(L34), _float_env(L43), _exit_watchdog_timeout(L51), _arm_exit_watchdog(L57) (+16) | 12 |
| `hermes_cli/cli_single_query.py` | 594 | — | _int_or(L28), _interrupt_agent_for_signal(L36), _run_kanban_goal_loop_q(L53), _run_kanban_goal_loop_chat(L113), _sync_cli_session_id_from_agent(L126), _single_query_exit_code(L148) (+6) | 16 |
| `hermes_cli/cli_snapshot.py` | 171 | — | restore_snapshot_command(L15), _pause_owner(L63), _restore_gateway_snapshot(L96), _rejoin_cli(L149) | 15 |
| `hermes_cli/cli_status_bar_mixin.py` | 1303 | CLIStatusBarMixin(L43-1303) | _threshold_style(L30), _finite(L38) | 20 |
| `hermes_cli/cli_stream_mixin.py` | 889 | CLIStreamMixin(L52-889) | _thinking_prefix(L40), _terminal_columns(L45) | 13 |
| `hermes_cli/cli_subagent_monitor.py` | 540 | SubagentMonitor(L32-276) | _clip(L19), read_tail(L279), subagent_tail(L292), modal_prompt_active(L299), build_monitor_application(L307), open_monitor(L489) (+2) | 5 |
| `hermes_cli/cli_terminal_input.py` | 602 | — | _cli(L26), _termux_example_image_path(L39), _split_path_input(L54), _resolve_attachment_path(L86), _file_drop_result(L140), _detect_file_drop(L145) (+20) | 2 |
| `hermes_cli/cli_terminal_mixin.py` | 678 | CLITerminalMixin(L79-678) | _is_eio(L40), _run_on_app_loop(L44), _tmux_passthrough(L59), _write_terminal_sequence(L65) | 6 |
| `hermes_cli/cli_tui/__init__.py` | 9 | — | — | 1 |
| `hermes_cli/cli_tui/inline_commands.py` | 52 | — | _run_model(L18), _run_now(L25), _run_beside_turn(L29), enter_inline_command(L43) | 0 |
| `hermes_cli/cli_tui_mixin.py` | 2284 | CLITuiMixin(L95-2284) | _approval_choice_label(L65), _agent_name(L71), _tn(L79), _num_prefix(L84), _term_rows(L89) | 27 |
| `hermes_cli/cli_tui_runtime_mixin.py` | 627 | CLITuiRuntimeMixin(L28-627) | — | 23 |
| `hermes_cli/cli_tui_wrap.py` | 20 | — | _wrap_rows(L4), _prefix_wrapped_rows(L9) | 0 |
| `hermes_cli/cli_undo_hint.py` | 38 | — | _undone_span(L13), print_undo_rollback_hint(L23) | 3 |
| `hermes_cli/cli_unknown_command.py` | 28 | — | unknown_command_lines(L11), messaging_only_line(L24) | 1 |
| `hermes_cli/cli_voice_mixin.py` | 843 | CLIVoiceMixin(L54-843) | _config_section(L22), _numeric_or(L37), _unlink_quietly(L46) | 12 |
| `hermes_cli/clipboard.py` | 414 | — | _nonempty(L25), _probe(L29), _pipe_to_file(L42), _linux_backends(L49), save_clipboard_image(L58), clipboard_image_tools(L67) (+24) | 1 |
| `hermes_cli/clipboard_cmd.py` | 80 | — | _mime(L26), extract_clipboard_image(L34), cmd_clipboard(L71) | 2 |
| `hermes_cli/cloud_agents.py` | 78 | CloudAgentsError(L27-31) | _org(L34), _agent(L42), discover(L49) | 2 |
| `hermes_cli/codex_models.py` | 218 | — | _dedupe(L37), _add_forward_compat_models(L42), _add_context_variants(L54), _finalize_codex_models(L75), codex_model_requires_account_discovery(L80), codex_catalog_credential_identity(L88) (+5) | 10 |
| `hermes_cli/codex_runtime_plugin_migration.py` | 517 | MigrationReport(L26-66) | _str_map(L84), _translate_one_server(L89), _escape_toml_string(L143), _format_toml_value(L149), _quote_key(L166), render_codex_toml_section(L173) (+10) | 4 |
| `hermes_cli/codex_runtime_switch.py` | 215 | CodexRuntimeStatus(L31-38) | runtime_flag_args(L44), parse_args(L53), get_current_runtime(L67), get_configured_codex_binary(L78), set_runtime(L89), check_codex_binary_ok(L100) (+2) | 2 |
| `hermes_cli/colors.py` | 30 | Colors(L14-23) | should_use_color(L7), color(L26) | 0 |
| `hermes_cli/commands.py` | 659 | CommandDef(L45-80) | _localized(L23), category_label(L38), infer_argument_mode(L343), command_desktop_meta(L354), desktop_surface_registry(L362), normalize_command_name(L415) (+18) | 5 |
| `hermes_cli/commands_completion.py` | 533 | SlashCommandCompleter(L258-475), SlashCommandAutoSuggest(L478-523) | _personalities_from_cli_config(L28), _file_size_label(L47), _completion(L60), _prefix_completions(L65), _split_args(L74), _quiet(L83) (+9) | 11 |
| `hermes_cli/commands_platforms.py` | 475 | — | _gateway_available_commands(L25), _requires_argument(L31), _sanitize_telegram_name(L36), _normalize_telegram_desc(L51), _truncate_desc(L57), _clamp_command_names(L62) (+14) | 8 |
| `hermes_cli/completion.py` | 249 | — | _walk(L10), _clean(L28), _sorted_subcommands(L37), generate_bash(L41), _zsh_describe_lines(L112), generate_zsh(L118) (+1) | 0 |
| `hermes_cli/config.py` | 3741 | InvalidUserConfigError(L79-80) | is_uv_tool_install(L64), is_unsupported_install_method(L69), format_unsupported_install_warning(L74), _env_var_policy_name(L140), validate_env_var_name_for_write(L147), is_managed(L227) (+170) | 53 |
| `hermes_cli/config_backend.py` | 662 | UserLayer(L39-44), Changes(L48-58), ConfigBackend(L62-141), ConfigBackendUnavailable(L144-147), ConfigWriteError(L150-156), ConfigLockedError(L159-165) (+4) | user_config_ignored(L175), refuse_ignored_write(L188), drop_other_access(L193), _bootstrap_names(L330), _ensure_bootstrap_env(L339), bootstrap_deployment(L348) (+30) | 5 |
| `hermes_cli/config_backups.py` | 121 | — | backups_dir(L30), list_config_backups(L34), backup_config(L44), load_newest_good_backup(L88), _sweep_legacy_siblings(L111) | 3 |
| `hermes_cli/config_check_diagnostics.py` | 39 | — | config_check_diagnostics(L9) | 4 |
| `hermes_cli/config_credential_values.py` | 278 | — | _is_marker_word(L34), _is_bare_mask(L40), _mask_candidate(L46), is_redacted_credential_value(L58), _is_masked_token(L71), _is_password_name(L85) (+14) | 5 |
| `hermes_cli/config_defaults.py` | 3046 | — | — | 3 |
| `hermes_cli/config_defaults_auxiliary.py` | 14 | — | _aux(L4) | 0 |
| `hermes_cli/config_defaults_env.py` | 117 | OptionalEnvVars(L9-77) | _env(L80), _category(L88), _base_url(L114) | 0 |
| `hermes_cli/config_defaults_voice.py` | 38 | — | — | 0 |
| `hermes_cli/config_effective.py` | 177 | RootConfigUnavailable(L151-152) | _effective(L42), _recover_user_raw(L48), load_user_config_effective(L62), load_root_config(L155) | 8 |
| `hermes_cli/config_env_refs.py` | 47 | — | _env_ref_lookup(L19), one_override_scope_per_read(L37) | 0 |
| `hermes_cli/config_env_routing.py` | 110 | — | note_loaded_plugin_env(L36), loaded_plugin_env(L45), is_registered_env_name(L50), is_env_setting_key(L59), _drop_config_yaml_copies(L67), save_env_setting(L82) (+2) | 3 |
| `hermes_cli/config_home.py` | 93 | HomeInitializationError(L8-9) | _directory_links(L12), _operator_owned_links(L16), _ensure_directory(L28), initialize_home(L58), config_load_issue(L85) | 3 |
| `hermes_cli/config_issues.py` | 18 | ConfigIssue(L10-14) | _issue(L17) | 0 |
| `hermes_cli/config_key_notices.py` | 17 | — | unknown_subkey_refusal(L10) | 1 |
| `hermes_cli/config_language.py` | 41 | — | resolve_display_language(L16), display_language_error(L28) | 2 |
| `hermes_cli/config_migrations.py` | 1120 | — | _local_files_allowed(L38), support_floor_message(L43), _cfg(L55), read_raw_config(L62), _persist_migration(L66), _dict_at(L70) (+30) | 16 |
| `hermes_cli/config_migrations_browser.py` | 201 | — | _agent_browser_env(L22), _inside_pm_store(L38), _browser_value_from_env(L53), _config_decided(L70), _backend_removed_note(L93), move_agent_browser_env(L101) (+3) | 6 |
| `hermes_cli/config_model_section.py` | 103 | — | _normalize_root_model_keys(L12) | 1 |
| `hermes_cli/config_provider_env.py` | 85 | — | arm(L16), _entries_for(L26), _provider_entries(L48), sync_registered_providers(L64), core_declared_env_names(L80) | 2 |
| `hermes_cli/config_providers.py` | 638 | — | _warn_once_per_provider(L27), _canonical_api_mode(L60), coerce_provider_id(L66), stringify_provider_map(L73), find_provider_entry(L85), _pick_provider_base_url(L130) (+20) | 3 |
| `hermes_cli/config_read_errors.py` | 166 | FailedConfigRead(L125-134) | _yaml_error_location(L42), _yaml_error_details(L49), format_config_parse_failure(L56), _warn_config_parse_failure(L68), _failure_version(L101), get_active_config_parse_failure(L113) (+4) | 5 |
| `hermes_cli/config_route_guard.py` | 142 | — | _route_of(L20), clear_aux_credentials_on_route_change(L25), _url(L43), drop_carried_route_state(L47), _safe(L83), stale_route_notice(L89) | 5 |
| `hermes_cli/config_runtime_keys.py` | 120 | — | _covered(L38), _in_default_config(L42), _selected_memory_provider_manifest(L53), _active_manifests(L72), plugin_declared_config_keys(L94), is_runtime_read_key(L106) | 6 |
| `hermes_cli/config_secret_display.py` | 38 | — | _maskable_secret_text(L9), redact_config_value(L20) | 2 |
| `hermes_cli/config_secret_refs.py` | 345 | — | _env_slug(L38), model_api_key_env(L42), aux_api_key_env(L46), _digest(L62), _canonical_endpoint(L66), endpoint_identity(L75) (+24) | 4 |
| `hermes_cli/config_section_guard.py` | 61 | — | _guard_section_overwrite(L12) | 1 |
| `hermes_cli/config_set_scalars.py` | 43 | — | _coerce_int(L7), _coerce_float(L15), _quoted_bool(L35) | 0 |
| `hermes_cli/config_show.py` | 213 | — | _section(L14), _show_managed_banner(L19), _show_model_section(L48), _show_display_section(L64), _show_terminal_section(L83), _show_compression_section(L111) (+3) | 7 |
| `hermes_cli/config_turn_limit.py` | 8 | — | turn_limit_label(L6) | 1 |
| `hermes_cli/config_value_checks.py` | 105 | — | _validate_voice(L9), _validate_timezone(L28), _container_slots(L61), _validate_quoted_containers(L81) | 3 |
| `hermes_cli/config_version_stamp.py` | 121 | — | _coerce_config_version(L15), read_config_version_stamp(L26), newer_stamp_message(L66), check_config_version(L74), note_first_stamp(L86), stamp_missing_config(L105) | 6 |
| `hermes_cli/config_worker_save.py` | 119 | — | merge_partial_save(L17), rebase_for_save(L33), _frozen_for_deletion(L44), _schema_default_branch(L61), _three_way(L85) | 4 |
| `hermes_cli/connectors_cmd.py` | 250 | _CommandError(L15-16) | _fail(L19), _valid_alias(L23), _account_name(L32), _display_name(L36), _app_accounts(L40), _names_hint(L46) (+10) | 7 |
| `hermes_cli/console_engine.py` | 890 | ConsoleCommandError(L24-25), ConsoleResult(L29-33), ConsoleCommand(L37-43), _ArgumentParser(L46-48), _CliSurface(L191-224), HermesConsoleEngine(L377-489) | _capture_output(L51), _is_status_footer_rule(L79), _drop_trailing_blank(L84), _strip_console_status_footer(L89), _table_summary(L104), _split_line(L109) (+38) | 13 |
| `hermes_cli/container_boot.py` | 472 | ReconcileAction(L50-60) | _slot_action(L63), _named_profile_dirs(L71), reconcile_profile_gateways(L89), boot_notice(L164), _maybe_migrate_legacy_gateway_run_state(L175), _cmdline_argv(L198) (+15) | 7 |
| `hermes_cli/context_switch_guard.py` | 164 | — | _append_warning(L11), _threshold_tokens(L18), _estimate_tokens(L27), merge_preflight_compression_warning(L53), enrich_model_switch_warnings_for_gateway(L118) | 2 |
| `hermes_cli/cpu_profile.py` | 76 | — | resolve_profile_path(L25), enable_cpu_profile(L35), enable_cpu_profile_from_args(L53), write_cpu_profile(L60) | 1 |
| `hermes_cli/credential_lifecycle.py` | 224 | — | _providers_for_env_var(L21), _for_each_provider(L38), _prune_env_pool_entries(L51), _scrub_config_yaml_mirrors(L83), purge_env_credential_references(L145), save_provider_env_credential(L166) (+1) | 4 |
| `hermes_cli/credential_presence.py` | 47 | — | pool_provider_for_env(L21), _entry_has_secret(L31), pool_holds_credential_for(L37) | 2 |
| `hermes_cli/cron.py` | 1049 | — | _normalize_skills(L20), _cron_api(L32), _active_cron_provider_name(L37), _builtin_gateway_liveness(L46), _warn_if_gateway_not_running(L79), _format_lateness(L93) (+38) | 18 |
| `hermes_cli/curator.py` | 769 | — | _parse_ts(L12), _fmt_ts(L21), _confirm(L34), _print_skill_rows(L45), _print_unmanaged_summary(L57), _print_curator_config(L76) (+29) | 4 |
| `hermes_cli/curses_ui.py` | 926 | MenuNavigationStart(L18-26), MenuNavigationEvent(L29-33), _NumberedNavigation(L59-61), _SearchState(L264-267) | set_menu_navigation_handler(L43), reset_menu_navigation_handler(L48), _notify_scoped_navigation(L53), _read_numbered_choice(L67), _read_numbered_input(L84), radio_item_plain(L111) (+41) | 2 |
| `hermes_cli/dashboard_auth/__init__.py` | 34 | — | — | 2 |
| `hermes_cli/dashboard_auth/audit.py` | 116 | AuditEvent(L36-57) | _resolve_log_path(L60), _bounded_value(L66), _rotate_if_needed(L79), audit_log(L98) | 1 |
| `hermes_cli/dashboard_auth/base.py` | 199 | Session(L10-21), TokenPrincipal(L25-31), LoginStart(L35-40), ProviderError(L43-44), InvalidCodeError(L47-49), InvalidCredentialsError(L52-53) (+2) | classify_jwks_lookup_error(L66), assert_protocol_compliance(L187) | 0 |
| `hermes_cli/dashboard_auth/body_limit.py` | 66 | _AuthBodyTooLarge(L15-17), AuthBodyLimitMiddleware(L20-66) | — | 1 |
| `hermes_cli/dashboard_auth/completed_callbacks.py` | 61 | CompletedSignIn(L28-32) | _digest(L40), record(L44), completed(L54) | 0 |
| `hermes_cli/dashboard_auth/cookies.py` | 258 | — | _resolved_name(L58), gateway_cookie_name(L65), _cookie_path(L70), _common_attrs(L75), _pkce_attrs(L82), _set(L91) (+18) | 1 |
| `hermes_cli/dashboard_auth/listener_client.py` | 49 | — | current(L18), offer(L23), use(L30) | 0 |
| `hermes_cli/dashboard_auth/login_page.py` | 609 | — | _render_notice_html(L348), render_private_launch_html(L402), render_native_sign_in_done_html(L420), render_login_html(L482), _apply_proxy_prefix(L535), render_native_provider_choice_html(L549) (+1) | 1 |
| `hermes_cli/dashboard_auth/middleware.py` | 385 | — | _path_is_public(L58), _safe_next_target(L66), _own_origin_writes(L97), _browser_says_other_page(L102), _unauth_response(L110), _auto_sso_response(L128) (+9) | 11 |
| `hermes_cli/dashboard_auth/native_flow.py` | 165 | _Pending(L39-45), _IssuedCode(L49-53), NativeFlowError(L60-61), PendingNotFound(L64-65), CodeInvalid(L68-69) | _s256(L72), _gc_locked(L78), _capacity_ok_locked(L85), _now(L89), _pop_pending_locked(L93), register_pending(L101) (+4) | 1 |
| `hermes_cli/dashboard_auth/native_http.py` | 312 | — | native_profile_scope(L18), grant_home_scope(L32), _own_profile(L46), _check_profile_scope(L62), profile_collection_route(L124), _registry_target(L132) (+8) | 6 |
| `hermes_cli/dashboard_auth/peer_pass.py` | 80 | — | is_peer_path(L35), peer_access_contract(L39), _verify(L45), peer_pass_middleware(L61) | 4 |
| `hermes_cli/dashboard_auth/plugin_activation.py` | 20 | — | has_plugin_activation_token(L10) | 1 |
| `hermes_cli/dashboard_auth/prefix.py` | 137 | — | _warn_once(L31), _warn_if_malformed(L38), _warn_if_malformed_prefix(L52), normalise_prefix(L61), prefix_from_request(L79), _normalise_public_url(L86) (+2) | 1 |
| `hermes_cli/dashboard_auth/public_paths.py` | 27 | — | — | 0 |
| `hermes_cli/dashboard_auth/refresh_singleflight.py` | 136 | _Flight(L35-39) | _digest(L48), forget(L52), _prune(L74), _refresh_provider(L82), refresh_session_coalesced(L115) | 2 |
| `hermes_cli/dashboard_auth/registry.py` | 114 | — | _merged(L32), _log_registered(L39), register_provider(L43), get_provider(L56), list_providers(L62), list_token_providers(L68) (+4) | 3 |
| `hermes_cli/dashboard_auth/request_utils.py` | 169 | — | client_ip(L20), extract_bearer(L30), _http_origin(L38), cookie_origin_is_allowed(L55), is_same_origin_path(L97), is_safe_next_path(L105) (+3) | 4 |
| `hermes_cli/dashboard_auth/routes.py` | 766 | _PasswordLoginBody(L560-565), _NativeTokenBody(L703-705), _NativeRefreshBody(L724-726) | _has_active_native_broker(L66), _refuse_private_launch_browser_login(L79), _http(L93), _prefix(L97), _audit(L102), _redirect_uri(L106) (+32) | 11 |
| `hermes_cli/dashboard_auth/single_owner.py` | 27 | — | multi_account_providers(L16), multi_account_warning(L21) | 1 |
| `hermes_cli/dashboard_auth/token_auth.py` | 96 | — | register_token_route(L31), is_token_route(L37), clear_token_routes(L43), authenticate_token(L49), token_auth_middleware(L75) | 4 |
| `hermes_cli/dashboard_auth/ws_tickets.py` | 102 | TicketInvalid(L32-33) | mint_ticket(L36), consume_ticket(L52), _gc_expired_locked(L67), internal_ws_credential(L74), consume_internal_credential(L84), _reset_for_tests(L97) | 0 |
| `hermes_cli/dashboard_password.py` | 426 | DashboardPasswordError(L38-39) | store_basic_auth(L42), _refuse(L76), _read_password_stdin(L81), _read_password(L97), _current_username(L118), _shadow_refusal(L129) (+12) | 11 |
| `hermes_cli/dashboard_procs.py` | 1096 | — | _empty_result(L18), _append_row(L22), _iter_process_table(L29), _scan_dashboard_processes(L69), _ledger_serve_binds(L109), _pid_environ(L126) (+41) | 10 |
| `hermes_cli/dashboard_register.py` | 227 | — | _generate_dashboard_name(L40), _resolve_portal_base_url(L44), _register_self_hosted_client(L58), _print_post_register_hint(L99), _env_value(L132), _save_env_quietly(L141) (+2) | 2 |
| `hermes_cli/data_cleanup.py` | 228 | DataRemovalPlan(L13-16) | _is_hermes_config(L29), _is_hermes_auth_store(L47), _is_hermes_state_db(L57), _hermes_marker(L81), _refuse_foreign_location(L90), guard_data_removal_home(L102) (+3) | 10 |
| `hermes_cli/data_cleanup_holders.py` | 168 | — | manual_gateway_identity(L18), pause_acked(L41), _drain_manual_gateway(L47), _refuse_backend_writers(L72), _refuse_cron_writers(L92), _refuse_multiplexer(L123) (+1) | 8 |
| `hermes_cli/debug.py` | 705 | LogSnapshot(L241-245), DebugShareResult(L459-466) | _pending_file(L42), _load_pending(L46), _save_pending(L56), _pending_lock(L64), _sweep_expired_pastes(L73), _keep_after_sweep(L107) (+28) | 10 |
| `hermes_cli/debug_redaction.py` | 219 | — | _decoded_compact_name(L133), _redact_url_params(L137), _redact_headers_and_argv(L160), redact_debug_support_text(L202) | 2 |
| `hermes_cli/debug_summary.py` | 270 | — | _guarded(L54), _hermes_version(L63), _install_kind(L68), _platform_names(L73), _toolset_names(L85), _config_shape(L98) (+10) | 8 |
| `hermes_cli/default_plugins.py` | 754 | — | _is_remote_config_backend(L55), _live_catalog_unreachable(L61), _runs_here(L67), _core_still_ships(L77), start_waits_for(L87), _filter_defaults(L96) (+42) | 26 |
| `hermes_cli/default_plugins_ensure.py` | 570 | _StartReady(L100-117), _LogTail(L485-511) | _launch_ensure_child(L32), _result_path(L43), _cleanup_stale_results(L50), _write_child_result(L66), _read_child_result(L83), _install_subset_and_record(L120) (+11) | 5 |
| `hermes_cli/default_soul.py` | 72 | — | _normalize_soul(L57), is_legacy_template_soul(L62) | 0 |
| `hermes_cli/desktop_build_lock.py` | 156 | DesktopBuildLock(L11-156) | — | 3 |
| `hermes_cli/desktop_build_reuse.py` | 72 | — | _stamp_drift(L24), packaged_desktop_reusable(L44) | 2 |
| `hermes_cli/desktop_console.py` | 70 | — | desktop_launch_notice(L13), desktop_console_output(L22) | 0 |
| `hermes_cli/desktop_plugin_halves.py` | 336 | — | _is_link(L48), _list_dirs(L54), _package_origin(L71), mtime_ms(L87), read_package_marker(L95), _write_marker(L110) (+11) | 2 |
| `hermes_cli/desktop_plugin_install.py` | 209 | — | desktop_plugins_root(L33), _pc(L42), _failure(L48), _checked_name(L52), _resolve_source(L68), install_desktop_plugin(L91) (+3) | 5 |
| `hermes_cli/desktop_release_holders.py` | 239 | ReleaseHolder(L42-54), HolderConsent(L58-67) | _norm(L73), _inside(L77), _release_root(L81), _exe_or_empty(L88), find_release_cwd_holders(L96), take_consent(L129) (+5) | 0 |
| `hermes_cli/desktop_update_verify.py` | 119 | — | _verify_packaged_entry(L17), checkout_root(L73), _root_to_verify(L78), verify_windows_desktop_update(L96) | 2 |
| `hermes_cli/diagnostics_upload.py` | 62 | — | _urlopen_checked(L19), request_upload_url(L30), put_bundle(L51), share_to_nous(L58) | 1 |
| `hermes_cli/doctor.py` | 199 | — | _check_auth_providers(L70), _login_row(L86), _check_api_connectivity(L95), _ack_advisory(L135), _print_summary(L151), run_doctor(L175) | 14 |
| `hermes_cli/doctor_config.py` | 863 | — | collect_deprecated_config_keys(L34), collect_deprecated_env_vars(L42), collect_relay_plugin_cutover_findings(L51), report_deprecated_config_and_env(L75), _check_relay_plugins(L94), _relay_info_lines(L125) (+32) | 28 |
| `hermes_cli/doctor_connectivity.py` | 517 | ProbeResult(L26-29) | _row(L35), _skip(L41), _has_healthy_oauth_fallback_for_apikey_provider(L45), _build_apikey_providers_list(L58), _probe_openrouter(L136), _anthropic_probe_base(L153) (+17) | 22 |
| `hermes_cli/doctor_live.py` | 193 | ProbeResult(L35-40) | _http_get(L45), _browser_available(L55), _launch_browser_probe(L60), _probe_mcp_server(L75), _classify_http(L83), _keyed_probe(L90) (+6) | 7 |
| `hermes_cli/doctor_platform.py` | 1045 | — | _python_repair_hint(L26), _system_package_install_cmd(L39), _sqlite_upgrade_hint(L43), _hermes_database_paths(L54), _unreadable_reason(L66), _read_journal_mode(L79) (+41) | 24 |
| `hermes_cli/doctor_report.py` | 97 | Finding(L55-65) | _mark(L12), check_info(L19), check_bool(L23), _section(L31), _fail_and_issue(L37), warn_on_error(L44) (+2) | 1 |
| `hermes_cli/doctor_state.py` | 710 | — | _doctor_memory_config(L18), _bits(L37), host_gateway_note(L42), _render_state_db_stats(L55), _memory_store_flags(L110), check_legacy_desktop_checkout(L115) (+24) | 29 |
| `hermes_cli/doctor_tools.py` | 533 | — | _safe_which(L20), _pm_tool_path(L28), _pm_package_for_command(L42), _pm_staged_command(L63), _doctor_tool(L73), _run_ok(L85) (+24) | 21 |
| `hermes_cli/dump.py` | 337 | — | _dotenv_key_names(L19), _git_output(L46), _get_git_commit(L58), _get_git_commit_date(L79), _redact(L100), _gateway_status(L106) (+10) | 11 |
| `hermes_cli/env_loader.py` | 1576 | DotenvNotUtf8(L903-905) | _env_keys_defined_in_dotenv(L114), _clear_known_keys_missing_from_dotenv(L122), get_secret_source(L137), _record_supplied_names(L143), secret_source_names(L153), source_supplied_names(L161) (+64) | 15 |
| `hermes_cli/fallback_check.py` | 333 | EntryCheck(L45-70) | _redacted(L73), _secret_values(L83), _reported_model_is_evidence(L87), _canonical_model_id(L108), answered_by_requested_model(L112), _without_sdk_retries(L132) (+7) | 20 |
| `hermes_cli/fallback_cmd.py` | 255 | — | _identity(L21), _write_chain(L27), _format_entry(L33), _extract_fallback_from_model_cfg(L39), _snapshot_auth_active_provider(L52), _restore_auth_active_provider(L61) (+11) | 7 |
| `hermes_cli/fallback_config.py` | 180 | — | _normalized_base_url(L11), _normalize_provider_id(L15), resolve_entry_api_key(L38), fallback_entry_runtime_kwargs(L57), effective_runtime_provider(L70), pre_agent_fallback_notice(L101) (+4) | 2 |
| `hermes_cli/focus_view.py` | 82 | — | normalize_tool_progress_mode(L26), resolve_focus_arg(L37), would_display_tool_line(L46), format_hidden_line(L56), focus_statusbar_segment(L65), format_focus_status(L70) (+1) | 0 |
| `hermes_cli/foreign_sessions.py` | 338 | ForeignSession(L32-46) | _read_json_lines(L49), _block_text(L67), _flatten_blocks(L81), _merge_turns(L90), _message_turn(L109), _first_user_line(L118) (+11) | 3 |
| `hermes_cli/foreign_sessions_browser.py` | 97 | — | _display_title(L14), _candidates(L23), _parse(L33), resolve_foreign_session(L43), list_foreign_sessions(L52), foreign_origin(L75) (+2) | 2 |
| `hermes_cli/free_tier_bootstrap.py` | 294 | SetupRecord(L30-59) | current_record(L74), wait_for_record(L79), reconcile_record(L91), reset_for_tests(L121), _config_stamp(L131), _inventory_other_providers(L149) (+9) | 10 |
| `hermes_cli/free_tier_offer.py` | 136 | — | _path(L39), _read(L44), _transaction(L53), _eligible(L61), _due_at(L72), _due_in(L85) (+5) | 4 |
| `hermes_cli/fs_utils.py` | 23 | — | rmtree_force(L9) | 0 |
| `hermes_cli/gateway.py` | 5572 | GatewayRuntimeSnapshot(L88-101), ProfileGatewayProcess(L105-109), WindowsGatewayService(L113-123), UserSystemdUnavailableError(L2259-2261), SystemScopeRequiresRootError(L2264-2269) | _get_service_pids(L126), _get_parent_pid(L218), _is_pid_ancestor_of_current_process(L246), _request_gateway_self_restart(L261), _graceful_restart_via_sigusr1(L272), _wait_for_pid_exit(L292) (+238) | 49 |
| `hermes_cli/gateway_agent.py` | 1565 | _CompressorView(L53-62), _Turn(L65-86), GatewayAgent(L89-1456) | _effort_word(L1459), _rate_limit_state(L1469), review_summary_line(L1481), _moa_handler(L1489), clarify_reply(L1504), _vault_panel(L1524) | 24 |
| `hermes_cli/gateway_automation.py` | 278 | _Remote(L35-73), GatewayGoalManager(L76-172), GatewayLoopManager(L175-217), GatewayHeartbeatManager(L220-255) | _decode(L22), dispatch_goal_command(L258), gateway_connection(L271) | 7 |
| `hermes_cli/gateway_bundled_env.py` | 75 | — | bundled_resource_env_pairs(L27), systemd_env_line(L43), systemd_bundled_env_block(L50), _prior_launchd_env(L58), launchd_bundled_env_xml(L70) | 1 |
| `hermes_cli/gateway_chat.py` | 429 | — | env_launch_flags(L49), shell_client_env(L54), program_resume_enabled(L66), client_env_policy(L86), bypass_launch(L92), continue_title(L99) (+15) | 20 |
| `hermes_cli/gateway_chat_commands.py` | 236 | — | refusal(L38), _user_turns(L42), _rewind_to(L52), _mutate(L70), _rewind(L76), _title(L97) (+8) | 7 |
| `hermes_cli/gateway_chat_listing.py` | 54 | — | _selection(L8), print_tool_listing(L21) | 4 |
| `hermes_cli/gateway_chat_startup.py` | 48 | — | ensure_launch_provider(L7), launch_gateway_chat(L33) | 4 |
| `hermes_cli/gateway_chat_view.py` | 739 | GatewayChatView(L92-704) | _pending_preview(L17), _quoted(L30), pending_lines(L47), lost_admission(L82), _quit_on_ctrl_d(L707), _oneshot_admission(L724) (+1) | 16 |
| `hermes_cli/gateway_cli_commands.py` | 91 | — | _diff(L20), _reload(L33), _handoff(L48), run(L75) | 6 |
| `hermes_cli/gateway_client.py` | 399 | GatewayClientError(L52-53), GatewayRPCError(L62-77), GatewayUnavailableError(L119-125), EventQueue(L128-156), GatewayClient(L167-257) | gateway_ws_target(L43), _bounded_reason(L80), _bounded_error_data(L88), rpc_error(L107), put_behind(L159), private_control_query(L260) (+3) | 5 |
| `hermes_cli/gateway_command_errors.py` | 51 | SystemctlUnavailableError(L13-17) | _verb_for(L34), explain_service_failure(L42) | 0 |
| `hermes_cli/gateway_connection.py` | 599 | CallStopped(L38-39), SessionState(L104-230), GatewayConnection(L233-599) | hold_wait(L45), release_wait(L53), stop_newest_wait(L58), _resume_plain(L71), lost_before(L84), usage_warm_until(L95) | 3 |
| `hermes_cli/gateway_connections.py` | 410 | — | _root(L85), store_path(L89), tokens_path(L93), _read_doc(L97), _revision(L113), _locked(L119) (+27) | 3 |
| `hermes_cli/gateway_connections_normalize.py` | 535 | ConnectionStoreError(L28-29), ConnectionStoreBusy(L32-33), NoSuchConnection(L36-40), DuplicateConnection(L43-48), _Normalizer(L289-344) | js_string(L51), js_falsy(L66), js_str(L71), label_key(L76), unique_label(L80), label_slug(L91) (+33) | 1 |
| `hermes_cli/gateway_connections_oauth.py` | 384 | OAuthSignInError(L44-45), NotSignedIn(L48-49), _Flight(L53-59), Grant(L306-311) | _b64url(L71), generate_pkce_pair(L75), _endpoint(L81), build_authorize_url(L86), status_supports_native_flow(L95), parse_token_response(L100) (+22) | 1 |
| `hermes_cli/gateway_connections_probe.py` | 74 | — | _credential_headers(L23), _probe(L41), probe_connection(L62) | 2 |
| `hermes_cli/gateway_connections_reach.py` | 125 | — | _entry(L33), _remote_target(L40), _ssh_target(L56), resolve_target(L66), _post_ticket(L82), mint_ws_ticket(L87) (+2) | 1 |
| `hermes_cli/gateway_connections_ssh.py` | 248 | SshTarget(L50-57), _Tunnel(L61-66) | _connection_lock(L74), store_root(L79), ownership_id(L89), _http_get(L93), _health_ok(L100), _wait_for_health(L110) (+12) | 3 |
| `hermes_cli/gateway_connections_ssh_programs.py` | 172 | — | — | 0 |
| `hermes_cli/gateway_connections_ssh_remote.py` | 911 | LockfileSkew(L252-258), SpawnPlan(L516-524), Spawned(L628-633), ConnectDeps(L725-737), Connected(L741-752), _Remote(L780-785) | _err(L45), backend_profile_arg(L54), mint_token(L66), fingerprint_token(L70), validate_ownership_id(L75), validate_spawn_nonce(L81) (+49) | 3 |
| `hermes_cli/gateway_connections_ssh_transport.py` | 516 | SshReachError(L45-50), SshEndpoint(L171-180), SshResult(L299-307), _SshTimeout(L310-314), SshConnection(L333-497) | redact_secrets(L67), _reject(L74), _validate_host(L78), validate_ssh_target(L98), validate_key_path(L110), short_control_dir(L124) (+17) | 2 |
| `hermes_cli/gateway_connections_watch.py` | 112 | StoreWatch(L62-86) | fingerprints(L30), _stamp(L35), _teardown(L43), _poll(L89), watch_store(L102) | 2 |
| `hermes_cli/gateway_enroll.py` | 246 | — | _default_gateway_id(L20), _resolve_connector_url(L30), _post_enroll(L51), _fail(L102), cmd_gateway_enroll(L108), _warn_if_secondary_multiplex_profile(L213) | 6 |
| `hermes_cli/gateway_host_record.py` | 32 | — | _discard_dead_host_record(L9), _forget_host_gateway_probe(L20) | 2 |
| `hermes_cli/gateway_launchd.py` | 1077 | — | _gw(L26), get_launchd_label(L31), _probe_launchd_domain_for_label(L37), _launchd_domain(L63), _launchd_error_indicates_unloaded(L90), _launchctl_domain_unsupported(L95) (+38) | 13 |
| `hermes_cli/gateway_launchd_runtime.py` | 128 | GatewayJob(L45-88) | _budget(L30), _launchctl(L35), _remove_finished_jobs(L91), start_gateway_job(L100) | 1 |
| `hermes_cli/gateway_launcher_viability.py` | 99 | — | service_launcher_scope(L20), launcher_activation_failure(L37), definition_launcher_failure(L70), refuse_unbootable_launcher_write(L87) | 4 |
| `hermes_cli/gateway_lifecycle_guards.py` | 129 | — | _live_work_from_state(L28), live_work(L40), _candidate_homes(L52), refusal_lines(L71), _work_lines(L81), refuse_while_sessions_live(L97) | 6 |
| `hermes_cli/gateway_migrate.py` | 1373 | ProfileGateway(L49-88), MigrationPlan(L111-200), _ExclusiveClaims(L504-524) | _service_label(L91), _remove_verb(L100), _service_dict(L106), _home_env(L207), _default_home(L242), _profile_homes(L247) (+56) | 26 |
| `hermes_cli/gateway_migrate_backends.py` | 446 | BackendItem(L69-81) | _systemctl_query(L87), _unit_properties(L98), _env_home(L112), _nix_managed(L121), _installed_units(L132), _on_macos(L144) (+14) | 11 |
| `hermes_cli/gateway_migrate_backends_apply.py` | 1955 | StepFailed(L75-76), Run(L132-162), ChangedDuringRun(L335-340) | rec_enabled(L55), env_writes(L59), manifest_path(L82), read_manifest(L86), unreadable_manifest(L97), _refuse_unreadable(L113) (+105) | 15 |
| `hermes_cli/gateway_migrate_backends_browser.py` | 62 | — | launch_link_only(L19), _way_in(L29), after_move_lines(L41) | 1 |
| `hermes_cli/gateway_migrate_backends_detach.py` | 131 | — | log_path(L28), detached_flags(L32), detach(L47), _refused_path(L87), record_refusal(L91), clear_refusal(L103) (+2) | 4 |
| `hermes_cli/gateway_migrate_backends_host.py` | 1353 | _NoRedirect(L44-46), FileChangedSinceBackup(L305-306), SystemHost(L350-1353) | _systemctl(L49), _gateway_verb_timeout(L56), _launchctl(L73), plist_environment(L78), unit_text_environment(L91), _future_gateway_environment(L111) (+12) | 26 |
| `hermes_cli/gateway_migrate_backends_lock.py` | 156 | — | _dir(L38), lock_path(L44), holder_pid(L48), acquire(L56), release(L78), status_command(L89) (+7) | 3 |
| `hermes_cli/gateway_migrate_backends_plan.py` | 1361 | BackendPlan(L73-176) | probe_host(L179), format_address(L189), parse_address(L193), _canonical(L202), backend_address(L209), _address_of(L218) (+61) | 13 |
| `hermes_cli/gateway_migrate_backends_timeouts.py` | 19 | — | — | 0 |
| `hermes_cli/gateway_migrate_backends_windows.py` | 311 | — | wmic_missing(L32), process_rows(L39), _ppid(L51), drop_launchers(L58), argv_of(L65), _ancestors(L72) (+15) | 3 |
| `hermes_cli/gateway_migrate_guards.py` | 203 | — | _pid_uid(L25), pid_is_other_users(L40), _system_unit_uid(L53), gateway_identity(L65), _service_label(L102), _guard_service_domain(L106) (+5) | 5 |
| `hermes_cli/gateway_multiplex_mode.py` | 395 | MultiplexDecision(L123-128) | explicit_multiplex_flag(L58), settled_explicit_flag(L85), host_serves_named_profile(L91), default_gateway_multiplexes(L102), _standalone_launcher(L131), standalone_launcher_decision(L139) (+14) | 8 |
| `hermes_cli/gateway_multiplex_s6.py` | 151 | FoldDecision(L27-31) | fold_named_slot_intent(L34), named_slot_name(L48), running_named_slots(L53), slot_is_up(L72), park_named_slot(L76), _set_down_marker(L87) (+3) | 1 |
| `hermes_cli/gateway_multiplex_served.py` | 126 | — | live_default_gateway_pid(L19), recorded_served_profiles(L33), multiplexer_served_secondaries(L46), served_profile_unserved_platforms(L51), served_profile_ingress_urls(L72), format_ingress_url_lines(L104) (+1) | 3 |
| `hermes_cli/gateway_mutations.py` | 149 | PreparedMutations(L7-80) | _key(L86), model_refusal_text(L90), confirmation_title(L97), confirm_choice(L103), compress_payload(L115), slash_mutation(L136) | 4 |
| `hermes_cli/gateway_owner_restart.py` | 178 | SuccessorWaitStopped(L56-57) | owner_restarting(L26), restartable(L34), _transport_lost(L43), restart_wait_budget(L60), wait_for_successor(L67), _fresh_connection(L105) (+3) | 7 |
| `hermes_cli/gateway_platform_live.py` | 113 | — | reconcile_running_gateway_platforms(L14), set_config_value_live(L24), config_set_live_note(L33), _unserved_note(L60), _can_change_a_platform(L74), _pending_note(L88) (+1) | 7 |
| `hermes_cli/gateway_plugin_commands.py` | 465 | CatalogUnavailable(L34-35) | _boundary(L38), _read(L42), _catalog(L77), invalidate(L91), _hung_up(L97), _cached(L103) (+18) | 11 |
| `hermes_cli/gateway_profile_lifecycle.py` | 290 | — | ack_confirmed(L15), ack_failure(L19), _settle_pending(L29), serve_profile_hot(L51), unserve_profile(L58), mark_planned_stop(L65) (+9) | 11 |
| `hermes_cli/gateway_queue.py` | 235 | QueueOutcomeUnknown(L28-35), OwnQueueHold(L137-202) | _state(L24), submit_queued(L38), queued_rows(L71), published_queue(L99), _own_head(L120), cancel(L208) (+1) | 4 |
| `hermes_cli/gateway_replay_gap.py` | 32 | — | pending_status(L13), settled(L18), owed_reply(L25) | 0 |
| `hermes_cli/gateway_restart_env.py` | 97 | — | _host_gateway_watcher_env(L16), _argv_profile_home(L24), _launch_bot_token_names(L38), profile_gateway_restart_env(L58), restart_watcher_env(L86) | 8 |
| `hermes_cli/gateway_restart_watcher.py` | 113 | — | watcher_source(L104) | 1 |
| `hermes_cli/gateway_rollback.py` | 82 | — | _t(L16), _checkpoint_rows(L20), rollback(L26), _diff(L53), _restored(L68) | 4 |
| `hermes_cli/gateway_runtime.py` | 558 | GatewayEndpoint(L24-38), GatewayDiscovery(L42-50), OverlayOutsideScope(L77-78) | attachable(L53), _canonical_home(L65), gateway_profile_home(L69), _overlay_owner_home(L81), _endpoint(L107), control_home_for(L164) (+15) | 16 |
| `hermes_cli/gateway_runtime_attach.py` | 134 | TicketUnavailable(L62-68), GatewayAttach(L72-75) | windows_service_session(L40), scrub_client_launch_env(L54), failure_message(L78), attach_gateway(L92), mint_ticket(L117) | 5 |
| `hermes_cli/gateway_runtime_cli.py` | 89 | — | ensure_exit_code(L11), _verdict_payload(L20), _emit(L32), cmd_gateway_ensure(L37), cmd_gateway_attach(L51) | 5 |
| `hermes_cli/gateway_runtime_discovery.py` | 261 | DiscoveryError(L18-34) | _may_have_access_acl(L37), home_mode_unsafe(L50), _private_node(L77), _open_mode(L101), socket_peer_uid(L106), connect_private(L124) (+6) | 4 |
| `hermes_cli/gateway_runtime_multiplex.py` | 63 | — | multiplexer_root_for(L18), implied_host_root(L27), multiplexer_serves_home(L41) | 4 |
| `hermes_cli/gateway_runtime_progress.py` | 93 | StartRunway(L59-93) | _starting_owner_pid(L37), _cpu_seconds(L49) | 1 |
| `hermes_cli/gateway_runtime_replace.py` | 141 | — | _install_root(L38), _identify(L43), _same(L58), _within_install(L65), _verified_owner(L70), _write_planned_stop(L90) (+2) | 4 |
| `hermes_cli/gateway_runtime_service.py` | 352 | RuntimeStartError(L25-35), ExistingService(L70-73) | remaining(L38), service_suffix(L45), _run(L76), _verify_binding(L84), _unverified_detail(L94), _child_failure(L98) (+10) | 13 |
| `hermes_cli/gateway_runtime_service_identity.py` | 536 | Unverified(L27-32), ForeignRoot(L45-50), LogonOnlyTask(L463-466) | _unverified(L35), _absolute(L39), _install_root(L53), verify_home(L61), _own_store_launcher(L74), _launch_module(L86) (+19) | 7 |
| `hermes_cli/gateway_runtime_start.py` | 235 | — | strip_supervisor_markers(L50), _daemon_python(L71), spawn_unmanaged_gateway(L98), os_refusal(L166), start_detached_replacement(L175), stdio_log_path(L193) (+2) | 13 |
| `hermes_cli/gateway_runtime_tickets.py` | 166 | — | _write(L32), _request_lines(L37), _profile_home(L48), _gateway_lacks(L57), _reply(L77), cmd_gateway_tickets(L122) | 7 |
| `hermes_cli/gateway_service_owner.py` | 211 | — | pinned_home(L26), _resolve(L41), service_home_for_unit(L48), definition_belongs_to_home(L73), unit_belongs_to_caller(L90), foreign_systemd_unit_home(L104) (+7) | 3 |
| `hermes_cli/gateway_session_store.py` | 737 | GatewaySessionStore(L61-448), SurfaceLabelReader(L457-619) | _noop(L53), _zero(L57), _window(L451), _transcript_view(L622), session_label(L633), _creation_policy(L640) (+6) | 13 |
| `hermes_cli/gateway_setting_commands.py` | 91 | — | _mirror_busy(L23), _watch_reviewer(L28), _unbounded(L43), _call(L55), run(L65) | 6 |
| `hermes_cli/gateway_setup_service.py` | 198 | — | record_service_choice(L14), wants_service_install(L27), ensure_gateway_service(L44), _recorded_choice(L112), _requests_install_options(L117), _messaging_configured(L123) (+2) | 6 |
| `hermes_cli/gateway_setup_wizard.py` | 611 | — | _gw(L14), _all_platforms(L57), _registry_row(L91), _catalog_status(L99), _platform_status(L104), _set_platform_unauthorized_dm_behavior(L128) (+20) | 7 |
| `hermes_cli/gateway_side.py` | 54 | — | connection_for(L18), start(L28) | 2 |
| `hermes_cli/gateway_status_notes.py` | 57 | — | _incompatible_owner_verdict(L9), report_incompatible_owner(L22), print_standalone_by_config(L36), print_scrubbed_output(L49) | 4 |
| `hermes_cli/gateway_supervised_restart.py` | 154 | — | gateway_declares_external_supervisor(L23), _wait_for_supervised_gateway_replacement(L52), restart_externally_supervised_gateway(L74), refuse_restart_of_service_managed_gateway(L110), start_restart_replacement(L143) | 7 |
| `hermes_cli/gateway_tools.py` | 335 | _Proc(L31-42), GatewayProcessView(L45-205), LocalSubagents(L208-236), _OpenedSession(L239-248) | bind(L251), bind_session(L258), mark_dirty(L264), process_view(L269), process_registry(L276), background_counts(L285) (+3) | 7 |
| `hermes_cli/gateway_tools_notify.py` | 338 | ViewerTurnEvent(L221-231), _ViewerTurn(L235-245) | gateway_store(L29), _card(L36), queue_admitted_turn(L46), _adopt(L107), _adoption_waiting(L114), recover_queued(L132) (+11) | 9 |
| `hermes_cli/gateway_windows.py` | 1994 | — | _launcher_owned_exit_line(L79), _schtasks_encoding(L88), _windows_console_encodings(L98), _decode_schtasks_output(L116), _assert_windows(L136), _hermes_home(L141) (+110) | 16 |
| `hermes_cli/gateway_windows_legacy.py` | 95 | — | _w(L17), _targets_this_home(L23), legacy_launcher_artifacts(L33), warn_legacy_launchers(L65), remove_legacy_launchers(L76) | 1 |
| `hermes_cli/gateway_windows_store.py` | 245 | AliasUnavailable(L38-39), LogonProgram(L82-97) | _w(L42), _python(L48), is_packaged_program(L54), _alias_name(L59), own_alias(L67), alias_unavailable_message(L74) (+10) | 5 |
| `hermes_cli/git_commit_graph.py` | 285 | _LogDirOnFailureHandler(L227-242) | _locked_slot(L55), claim_maintenance_slot(L83), release_maintenance_slot(L102), run_bounded_git(L110), commit_graph_stale(L155), claim_commit_graph_refresh(L167) (+6) | 7 |
| `hermes_cli/git_credentials.py` | 294 | _RepositoryScopedAuth(L99-101) | _https_origin(L51), _env_github_token(L67), _gh_cli_token(L73), _github_token(L95), _extraheader_urls(L104), _credential_lookup_url(L114) (+8) | 3 |
| `hermes_cli/git_pack_tidy.py` | 386 | TidyResult(L64-69), _Index(L72-102) | _git_env(L105), _promisor_packs(L109), _pinned(L114), _unlink(L128), _drop_midx(L134), _remove_pack(L150) (+9) | 4 |
| `hermes_cli/github_api.py` | 108 | — | github_token_from_env(L33), _gh_cli_token(L42), github_token(L62), describe_github_failure(L67), _header_int(L104) | 1 |
| `hermes_cli/gitlock.py` | 938 | _ShallowLock(L550-583) | _git_proc_running(L59), _psutil_git_running(L91), _sweep_stale(L107), _sweep_locks(L138), clear_stale_git_locks(L147), clear_stale_object_store_locks(L163) (+28) | 4 |
| `hermes_cli/goal_command.py` | 265 | GoalCommandResult(L18-23) | _english(L26), _status(L30), _show(L34), _pause(L38), _resume(L47), _clear(L55) (+14) | 1 |
| `hermes_cli/goals.py` | 1768 | GoalContract(L287-309), GoalGate(L344-371), GoalState(L420-496), GoalManager(L1077-1577) | parse_contract(L312), _render_extra_criteria(L337), _gate_workspace(L374), run_gate(L396), _meta_key(L501), _bootstrap_session_db(L522) (+27) | 13 |
| `hermes_cli/guest_handoff.py` | 393 | — | _now(L61), _iso(L65), _token_key(L69), _home_key(L73), _records_path(L78), _load(L83) (+22) | 9 |
| `hermes_cli/gui_uninstall.py` | 174 | — | _logger(L14), _env_dir(L22), desktop_userdata_dir(L27), source_built_gui_artifacts(L37), desktop_install_record(L47), packaged_gui_app_paths(L55) (+5) | 4 |
| `hermes_cli/heartbeat.py` | 296 | HeartbeatState(L71-95), HeartbeatManager(L156-262) | parse_interval(L46), interval_seconds(L57), format_interval(L63), _get_session_db(L98), load_heartbeat(L112), store_has_active_heartbeat(L129) (+2) | 1 |
| `hermes_cli/home_data_layout.py` | 73 | — | provider_plugin_snapshot_dir(L19), profile_root_entry(L69) | 0 |
| `hermes_cli/hooks.py` | 360 | — | hooks_command(L10), _cmd_list(L28), _matcher_part(L79), _mtime_drift(L83), _cmd_test(L189), _print_run_result(L232) (+4) | 3 |
| `hermes_cli/image_provenance.py` | 86 | ImageProvenance(L21-35) | _invalid(L38), _optional_string(L42), read_image_provenance(L49) | 0 |
| `hermes_cli/init_command.py` | 140 | — | build_init_prompt(L30), _resolve_session_cwd(L82), build_init_prompt_for_cwd(L115) | 5 |
| `hermes_cli/input_sanitize.py` | 54 | — | strip_leaked_bracketed_paste_wrappers(L19), collapse_repeated_input_artifacts(L31), sanitize_user_prompt_text(L50) | 0 |
| `hermes_cli/install_identity.py` | 110 | — | _install_id_file_lock(L23), _read_existing(L50), read_or_create_install_id(L61), get_install_id(L88) | 2 |
| `hermes_cli/install_state.py` | 489 | Evidence(L31-41), Finding(L45-47), InstallState(L51-60), Places(L67-82), _Root(L339-360) | machine_places(L85), probe(L91), existing_install(L104), mark_machine_used(L108), claim_lock(L121), reserve_trial(L137) (+29) | 13 |
| `hermes_cli/inventory.py` | 1151 | ConfigContext(L18-38) | load_picker_context(L41), _slug(L65), _without_slug(L69), build_models_payload(L76), _strip_aggregator_overlaps(L157), build_model_options_payload(L211) (+31) | 22 |
| `hermes_cli/isolated_scope.py` | 47 | — | record_launch_scope(L26), isolated_launch_profile(L39), scope_to_launch_profile(L44) | 1 |
| `hermes_cli/journey.py` | 380 | — | _build_payload(L16), _primary_hex(L23), _palette(L35), _fade(L41), _resolve(L51), _relative_luminance(L56) (+16) | 5 |
| `hermes_cli/kanban.py` | 1457 | — | _none_profile(L40), _parse_metadata_flag(L45), _run_state_kwargs(L58), _parse_workspace_flag(L67), _parse_branch_flag(L86), _check_dispatcher_presence(L100) (+59) | 14 |
| `hermes_cli/kanban_boards.py` | 219 | — | _dispatch_boards(L16), _board_task_counts(L25), _board_slug_arg(L37), _cmd_boards_list(L51), _cmd_boards_create(L74), _cmd_boards_rm(L94) (+6) | 3 |
| `hermes_cli/kanban_db.py` | 4190 | Task(L596-660), Run(L682-715), Comment(L719-731), Attachment(L735-753), Event(L757-772), AttachmentTooLarge(L1677-1679) (+4) | _lossy_text(L42), _row_get(L56), _json_or(L63), _json_dict(L73), _env_int(L79), _git_out(L92) (+156) | 19 |
| `hermes_cli/kanban_db_boards.py` | 200 | — | _dir_holds_board(L19), board_metadata_path(L28), _default_board_display_name(L33), read_board_metadata(L38), write_board_metadata(L69), create_board(L103) (+2) | 1 |
| `hermes_cli/kanban_db_connect.py` | 1323 | KanbanDbCorruptError(L297-309), RepairResult(L557-568) | _resolve_busy_timeout_ms(L53), _sqlite_connect(L61), _try_lock_nb(L88), _unlock(L106), _cross_process_init_lock(L120), _dispatch_tick_lock(L163) (+34) | 6 |
| `hermes_cli/kanban_db_context.py` | 239 | — | _relative_age(L30), _ctx_cap(L50), _ctx_stamp(L60), _ctx_metadata_line(L67), _ctx_tail(L76), _ctx_header(L87) (+5) | 1 |
| `hermes_cli/kanban_db_default_assignee.py` | 78 | — | apply_default_assignee(L20), fill_default_assignee(L55) | 2 |
| `hermes_cli/kanban_db_dispatch.py` | 2731 | DispatchResult(L59-121), _DeadWorker(L1009-1027), _CrashSweep(L1121-1131) | describe_suppression(L124), _wait_status_from_returncode(L171), _record_worker_exit(L176), _classify_worker_exit(L193), _exit_code_kind(L216), _worker_log_exit_code(L232) (+71) | 27 |
| `hermes_cli/kanban_db_graph.py` | 214 | — | inherit_creator_origin(L8), initial_task_state(L25), _validate_children_graph(L54), decompose_triage_task(L90), _insert_decomposed_child(L169) | 1 |
| `hermes_cli/kanban_db_notify.py` | 465 | — | _sub_key(L35), _encode_notify_delivery_metadata(L39), _decode_notify_delivery_metadata(L53), add_notify_sub(L67), _notify_profile_filter(L148), list_notify_subs(L170) (+11) | 2 |
| `hermes_cli/kanban_db_project_link.py` | 74 | — | same_dir_workspace(L16), _canonical(L27), _slug_or_none(L31), project_from_source_task(L37) | 0 |
| `hermes_cli/kanban_db_respawn_guard.py` | 218 | — | check_respawn_guard(L48), _blocker_evidence(L172), _rows_since(L187), _is_handoff_event(L202) | 1 |
| `hermes_cli/kanban_db_workspace.py` | 836 | — | _path_key(L30), _git(L56), _has_active_children(L69), _is_terminal_task(L78), _conn_uses_path(L96), _sibling_board_db_files(L116) (+31) | 6 |
| `hermes_cli/kanban_decompose.py` | 343 | DecomposeOutcome(L113-121), _Routing(L194-201) | _profile_author(L124), _resolve_profile_from_cfg(L129), _build_roster(L156), _format_roster(L175), _normalize_assignee_choice(L184), _load_routing(L204) (+5) | 4 |
| `hermes_cli/kanban_diagnostics.py` | 910 | DiagnosticAction(L33-45), Diagnostic(L49-64) | severity_at_or_above(L23), _task_field(L69), _parse_payload(L83), _event_kind(L96), _event_ts(L100), _first_field(L104) (+30) | 2 |
| `hermes_cli/kanban_notify_thread.py` | 66 | — | _session_thread_for(L14), _chat_threads(L23), resolve_unsubscribe_thread(L30), resolve_subscribe_thread(L46) | 2 |
| `hermes_cli/kanban_ops.py` | 410 | — | _kanban_config(L22), _poll_loop(L32), _cmd_tail(L43), _cmd_dispatch(L60), _cmd_daemon(L172), _cmd_watch(L269) (+2) | 3 |
| `hermes_cli/kanban_output.py` | 86 | — | _fmt_ts(L34), _print_json(L38), _json_out(L42), _fmt_counts(L50), _err(L54), _bulk_apply(L59) (+3) | 1 |
| `hermes_cli/kanban_owner_recovery.py` | 300 | — | _owner_receipt(L8), _admission_row(L27), owner_reclaim_paused(L48), _latest_run_event(L67), _host_local_lock(L84), bound_interpreter_gone(L90) (+9) | 5 |
| `hermes_cli/kanban_parser.py` | 477 | — | _arg(L18), _cmd(L22), _add_commands(L27), _json_flag(L37), _reason(L41), _nonnegative_int(L45) (+4) | 1 |
| `hermes_cli/kanban_pr_acceptance.py` | 255 | _GateAuthError(L58-61) | validate_contract(L23), _api(L31), _gh_env(L85), _assignee_profile_home(L124), collect_acceptance(L138), _record_unverifiable_status(L228) (+1) | 3 |
| `hermes_cli/kanban_pr_acceptance_store.py` | 48 | — | _snapshot(L8), prepare_acceptance(L13), record_acceptance(L38) | 3 |
| `hermes_cli/kanban_resume_guard.py` | 70 | — | _dispatcher_owned_run(L29), kanban_resume_refusal(L41) | 2 |
| `hermes_cli/kanban_specify.py` | 241 | SpecifyOutcome(L72-78) | _truncate(L81), _extract_json_blob(L91), _nonblank(L108), _title_body(L112), _profile_author(L119), _load_triage_task(L126) (+4) | 5 |
| `hermes_cli/kanban_swarm.py` | 300 | SwarmWorkerSpec(L30-38), SwarmCreated(L42-51) | _require_text(L54), _swarm_context(L61), _activate_root_inline(L70), create_swarm(L106), _create_swarm_uncommitted(L165), post_blackboard_update(L261) (+2) | 1 |
| `hermes_cli/kanban_transfer.py` | 371 | — | _placeholders(L54), _snapshot_db(L62), _scrub_local_state(L70), _write_json(L106), _count_rows(L110), export_board(L114) (+5) | 3 |
| `hermes_cli/kanban_worker_client.py` | 178 | _Claim(L39-46) | admission_answer_budget(L29), run(L49), _discard(L97), _await_receipt(L102), _exit_code(L131), _receipt(L143) (+2) | 7 |
| `hermes_cli/kanban_worker_env.py` | 67 | — | worker_client_env(L56) | 2 |
| `hermes_cli/kanban_worker_log.py` | 98 | — | worker_log_rotation_config(L14), _rotated_log_path(L33), rotate_worker_log(L37), open_worker_log(L71), open_task_worker_log(L90) | 3 |
| `hermes_cli/kanban_worker_preflight.py` | 156 | ProfileConfigUnavailable(L108-109) | task_model(L8), _turn_provider(L46), _route_base_url(L61), _builtin_base_url(L77), _self_hosted(L91), refuse_unresolved_model(L112) (+1) | 16 |
| `hermes_cli/kanban_workflow.py` | 142 | Column(L32-40), Workflow(L44-103) | _frozen_manual(L106) | 0 |
| `hermes_cli/left_core_migration/__init__.py` | 136 | — | — | 9 |
| `hermes_cli/left_core_migration/feature_use.py` | 118 | — | spotify_in_use(L20), langfuse_in_use(L31), google_meet_in_use(L37), teams_pipeline_selected(L44), teams_pipeline_in_use(L57), singularity_in_use(L64) (+2) | 5 |
| `hermes_cli/left_core_migration/hints.py` | 216 | — | _install_sentence(L20), _platform_feature(L26), _install_in_flight(L30), platform_install_hint(L37), platform_install_command(L65), platform_home_env_var(L73) (+13) | 9 |
| `hermes_cli/left_core_migration/homes.py` | 214 | — | _host_isolated(L16), _isolation_remedy(L29), _isolation_notice(L37), _read_config(L48), _layered_config(L57), _merged_platform_block(L68) (+16) | 12 |
| `hermes_cli/left_core_migration/locks.py` | 52 | — | installs_held(L23), gateway_start_lock_budget(L34), startup_lock_wait(L45) | 0 |
| `hermes_cli/left_core_migration/migrate.py` | 748 | — | recover_for_provider(L30), serve_notices_on_stderr(L63), _core_carried(L77), record_core_use(L107), _predates_split(L119), _marked(L139) (+27) | 25 |
| `hermes_cli/left_core_migration/notices.py` | 81 | — | defer_startup_notice(L14), _notice_file(L23), _notices_locked(L28), _queue_notice(L40), _claim_notices(L56), claim_kept_notices(L78) | 2 |
| `hermes_cli/left_core_migration/platform_use.py` | 276 | — | homeassistant_in_use(L17), platform_in_use(L44), _weixin_saved_token(L100), weixin_in_use(L111), _weixin_notice(L131), dingtalk_in_use(L159) (+7) | 5 |
| `hermes_cli/left_core_migration/provider_use.py` | 210 | — | _route_slots(L15), _provider_choices(L55), routes_at_hosts(L63), _at_host(L70), _delegation_backend_routes(L80), providers_selected(L90) (+7) | 10 |
| `hermes_cli/left_core_migration/rows.py` | 330 | LeftCoreFeature(L40-138) | _no_notice(L35), _derive_off_platforms(L308), legacy_bundle_toolsets(L320), feature_in_use(L327) | 4 |
| `hermes_cli/lifecycle.py` | 115 | — | _observe(L11), _plugin_hooks(L24), invoke_hook(L30), ainvoke_hook(L40), has_hook(L49), hook_known_unused(L68) (+2) | 5 |
| `hermes_cli/linux_desktop_entry.py` | 940 | DeferredDesktopEntryInstall(L874-940) | is_supported(L47), _xdg_data_home(L52), desktop_entry_path(L57), icon_path(L61), _running_interpreter(L65), _can_import_hermes_cli(L87) (+38) | 5 |
| `hermes_cli/local_runtime/__init__.py` | 43 | — | __getattr__(L37) | 0 |
| `hermes_cli/local_runtime/binaries.py` | 284 | BinaryResolutionError(L29-30), Engine(L34-37) | runtimes_root(L40), pinned_tag(L47), select_backend(L54), _pinned_cuda_driver_reason(L67), _candidates(L87), unavailable_reason(L107) (+9) | 7 |
| `hermes_cli/local_runtime/bootstrap.py` | 534 | — | _stop_at_exit(L28), _detect_gpu_vendor(L41), models_dir(L57), assets_dir(L65), staged_in(L71), adopt_legacy_models(L93) (+18) | 11 |
| `hermes_cli/local_runtime/capabilities.py` | 91 | — | is_managed_provider(L25), managed_reasoning_efforts(L40), _props_modalities(L52), managed_model_supports_vision(L67) | 4 |
| `hermes_cli/local_runtime/catalog.py` | 422 | AssetFile(L30-46), QuantVariant(L50-74), CatalogEntry(L78-173), VariantChoice(L177-183) | select_variant(L186), _hardware_key(L242), predicted_decode_tok_s(L254), recommended_entry(L267), _asset_from(L321), _load_catalog(L341) (+6) | 4 |
| `hermes_cli/local_runtime/context_policy.py` | 325 | WindowDecision(L52-60), LaunchPlan(L117-121), GrowthDecision(L213-216) | ladder(L40), initial_window(L63), posture_profile(L124), plan_launch(L132), fit_to_free_memory(L184), growth_decision(L219) (+4) | 1 |
| `hermes_cli/local_runtime/detect.py` | 66 | DetectedServer(L20-26) | _get(L29), probe_port(L40), detect_server(L60) | 0 |
| `hermes_cli/local_runtime/devices.py` | 88 | — | probe_devices(L24), _library(L44), _read_devices(L48) | 1 |
| `hermes_cli/local_runtime/endpoint.py` | 157 | — | child_query(L21), _pid_alive(L35), _state_endpoint(L47), managed_root(L68), managed_get_json(L82), resolve_llamacpp_endpoint(L90) (+3) | 7 |
| `hermes_cli/local_runtime/estimator.py` | 245 | LayerKind(L53-56), ModelProfile(L60-108), HardwareBudget(L112-131), PhysicsRefusal(L216-222) | _expand_swa_period(L29), as_loaded(L134), profile_from_gguf(L142), kv_dtype_factor(L192), ctx_bytes(L199), footprint_bytes(L225) (+1) | 1 |
| `hermes_cli/local_runtime/gguf.py` | 361 | GGUFHeader(L75-228) | model_id_from_stem(L39), split_parts(L231), _read_part(L247), read_gguf_header(L318) | 0 |
| `hermes_cli/local_runtime/growth.py` | 144 | — | window_overrides_path(L16), load_window_overrides(L22), _write_overrides(L32), save_window_override(L38), clear_window_override(L44), is_managed_endpoint(L52) (+1) | 8 |
| `hermes_cli/local_runtime/hardware.py` | 591 | — | _stdout(L73), _linux_meminfo_text(L83), _linux_ram_from_meminfo(L91), _windows_memory_status(L126), _ram_bytes(L146), _nvidia_smi_path(L194) (+17) | 8 |
| `hermes_cli/local_runtime/hf_browse.py` | 135 | HFModelHit(L49-54), HFFileGroup(L58-64) | _get_json(L34), search_models(L71), _quant_label(L85), repo_files(L90), rough_fit(L123), priced_repo_files(L134) | 0 |
| `hermes_cli/local_runtime/load_progress.py` | 156 | — | _pct(L30), _composite_percent(L34), _endpoint(L49), _apply_event(L56), _clear_snapshot(L75), _watch(L80) (+3) | 1 |
| `hermes_cli/local_runtime/presets.py` | 429 | PresetEntry(L29-34), _Companions(L61-66) | _args_to_keys(L37), _asset_path(L50), _companions(L69), _runs_mtp(L77), _draft_fits(L82), _engine_build(L107) (+12) | 9 |
| `hermes_cli/local_runtime/processes.py` | 151 | _BasicLimits(L15-26), _IoCounters(L29-33), _ExtendedLimits(L36-44), _WindowsJob(L47-87) | server_child_env(L93), spawn_server(L110) | 1 |
| `hermes_cli/local_runtime/recovery.py` | 197 | — | read_state(L15), is_modern(L25), _valid_pid(L29), _valid_birth(L33), _same_birth(L37), recorded_process(L50) (+4) | 4 |
| `hermes_cli/local_runtime/supervisor.py` | 549 | LlamaServerSupervisor(L149-549) | state_path(L46), _quiet(L52), _free_port(L58), _stable_port(L64), api_key_path(L78), _stable_api_key(L83) (+4) | 7 |
| `hermes_cli/logs.py` | 351 | _LineFilter(L139-154) | log_file_path(L62), _parse_since(L82), _parse_line_timestamp(L91), _extract_level(L101), _extract_logger_name(L106), _line_matches_component(L111) (+9) | 2 |
| `hermes_cli/loops.py` | 805 | LoopState(L188-202), LoopManager(L360-623) | parse_interval_token(L74), parse_loop_args(L91), format_interval(L141), _loops_config(L153), _config_int(L163), min_interval_seconds(L171) (+25) | 4 |
| `hermes_cli/macos_signing.py` | 49 | — | sign_managed_python(L14) | 0 |
| `hermes_cli/macos_tcc_anchor.py` | 368 | _BootGateFailed(L42-43) | _marker_value(L46), is_macos(L51), _is_uv_macos_store(L55), _venv_dir(L62), _present(L67), _interpreter_file(L71) (+15) | 4 |
| `hermes_cli/main.py` | 3316 | — | _argv_is_gateway_run(L63), _exit_after_oneshot(L77), _warn_if_unsupervised_pid1(L103), _set_process_title(L125), _early_interface_config_path(L165), _config_default_interface_early(L173) (+91) | 161 |
| `hermes_cli/main_agent_cmds.py` | 263 | — | _cmd_memory_off(L11), _cmd_memory_reset(L22), cmd_memory(L60), cmd_acp(L80), cmd_tools(L105), cmd_insights(L120) (+4) | 14 |
| `hermes_cli/main_container.py` | 121 | — | _probe_container(L11), container_exec_info(L29), exec_in_container(L46) | 3 |
| `hermes_cli/main_dashboard.py` | 1295 | _UpdateOutputStream(L551-598) | _find_stale_dashboard_pids(L25), _extract_dashboard_bind(L48), _parse_dashboard_runtime(L91), _dashboard_probe_host(L127), _run_probe(L140), _restart_managed_dashboard_service(L146) (+36) | 30 |
| `hermes_cli/main_dep_hints.py` | 44 | — | missing_optional_deps_message(L4), smart_app_control_block_message(L12) | 0 |
| `hermes_cli/main_desktop.py` | 1967 | — | _desktop_dist_exists(L33), _renderer_bundle_dir(L38), _packaged_resources_dir(L48), _renderer_bundle_torn(L64), _packaged_node_pty_missing(L89), _desktop_build_needed(L105) (+65) | 21 |
| `hermes_cli/main_desktop_apparmor.py` | 230 | — | apparmor_restricts_userns(L35), _build_answers_probe(L42), chromium_userns_sandbox_verdict(L61), profile_name(L85), profile_text(L91), profile_path(L107) (+7) | 2 |
| `hermes_cli/main_desktop_tcc.py` | 168 | — | _macos_codesigning_identity_valid(L15), _macos_create_signing_identity(L28), _desktop_macos_setup_tcc_identity(L104) | 3 |
| `hermes_cli/main_ignored_config.py` | 38 | — | _runs_ignoring_config(L26), run_command(L31) | 1 |
| `hermes_cli/main_install_repair.py` | 365 | — | _pyproject_project(L18), _update_marker_path(L43), _lazy_refresh_marker_path(L48), _pytest_owns_live_checkout(L53), _clear_marker_file(L60), _clear_update_incomplete_marker(L70) (+17) | 15 |
| `hermes_cli/main_platform_setup.py` | 335 | — | _err(L16), _yes_no(L20), _whatsapp_choose_mode(L29), _whatsapp_allowed_users(L69), _whatsapp_warn_customer_facing(L97), _whatsapp_bridge_dependencies_current(L118) (+5) | 12 |
| `hermes_cli/main_profile_recovery.py` | 46 | — | _uninstall_keeps_data(L15), is_stale_profile_recovery_command(L37) | 2 |
| `hermes_cli/main_provider_setup.py` | 1000 | — | _is_profile_api_key_provider(L13), _short_url(L31), _clear_stale_openai_base_url(L36), _all_aux_tasks(L79), _format_aux_current(L91), _aux_effort_word(L109) (+31) | 23 |
| `hermes_cli/main_query_file.py` | 36 | — | _read_query_file(L9) | 0 |
| `hermes_cli/main_resume_args.py` | 66 | — | apply_in_dir(L8), import_foreign_resume(L38), recreate_resumed_tui_worktree(L58) | 3 |
| `hermes_cli/main_tui_launch.py` | 601 | — | _bypass_chat_launch(L24), _read_tui_active_session_file(L32), _print_tui_exit_summary(L42), _tui_force_build(L54), _tui_need_rebuild(L58), _find_bundled_tui(L64) (+19) | 17 |
| `hermes_cli/main_web_build.py` | 210 | — | _record_bytecode_fingerprint(L23), _recorded_bytecode_fingerprint(L38), _prune_dropped_directories(L45), _sweep_stale_bytecode_if_checkout_changed(L92), _web_project_root(L126), _web_dist_dir(L131) (+8) | 6 |
| `hermes_cli/managed_scope.py` | 228 | — | _under_pytest(L39), get_managed_dir(L45), _raise_if_managed_dir_unreadable(L62), invalidate_managed_cache(L74), _cached_read(L81), _load_managed_file(L118) (+11) | 5 |
| `hermes_cli/managed_uv.py` | 51 | — | _reload_hermes_constants(L14), ensure_uv(L20), update_managed_uv(L26), resolve_uv(L31), managed_python_env(L36), rebuild_venv(L47) | 1 |
| `hermes_cli/mcp_config.py` | 1619 | — | _credential_header_names(L48), _probe_redaction_res(L54), _mask_header_field_value(L80), _sub_mapping_header(L92), _sub_unquoted_mapping_header(L100), _sub_wire_header(L107) (+60) | 26 |
| `hermes_cli/mcp_picker.py` | 507 | PickerTool(L37-42), PickerServer(L46-60) | sanitize_display_text(L22), format_padded_column(L63), server_actions(L69), _derive_status(L97), _status_display(L127), load_picker_servers(L141) (+12) | 9 |
| `hermes_cli/mcp_security.py` | 379 | — | _token_basename(L87), _entry_argv(L91), _is_env_assignment(L113), _wrapper_option_takes_operand(L147), _option_has_operand(L159), _is_command_word(L166) (+8) | 1 |
| `hermes_cli/mcp_startup.py` | 319 | — | set_mcp_server_filter(L29), get_mcp_server_filter(L50), _has_configured_mcp_servers(L54), _discovery_registered_servers(L69), _any_mcp_connected(L80), _servers_awaiting_connect(L86) (+11) | 5 |
| `hermes_cli/mem_trim.py` | 241 | — | _config_settings(L41), _coerce(L64), _cooldown_seconds(L74), _read_proc_status(L78), collect_memory_snapshot(L88), _should_log_trim(L109) (+4) | 2 |
| `hermes_cli/memory_oauth.py` | 75 | — | _resolve_flow(L13), _scope_to_profile(L26), start_memory_oauth(L52), memory_oauth_status(L66) | 3 |
| `hermes_cli/memory_provider_migration.py` | 556 | _Outcome(L150-157) | _failure_stamp(L63), _failure_count(L68), _note_failure(L77), _failed_recently(L86), _note_success(L96), _plugin_choice(L101) (+24) | 15 |
| `hermes_cli/memory_setup.py` | 480 | — | _curses_select(L16), _print_cancelled_setup(L30), _clear_interactive_transition(L34), _prompt(L42), memory_provider_dependency_inputs(L54), prepare_memory_provider_dependencies(L81) (+14) | 15 |
| `hermes_cli/middleware.py` | 216 | RequestMiddlewareResult(L30-36), _DownstreamExecutionError(L153-159) | observer_payload(L39), middleware_payload(L44), _safe_copy(L50), _apply_request_chain(L63), apply_llm_request_middleware(L88), apply_tool_request_middleware(L102) (+3) | 3 |
| `hermes_cli/migrate.py` | 114 | — | cmd_migrate(L17), cmd_migrate_agent(L35), _fail(L48), cmd_migrate_xai(L53), _resolve_config_path(L111) | 5 |
| `hermes_cli/moa_cmd.py` | 191 | — | _prompt_choice(L12), _model_options(L28), _pick_slot(L49), _format_slot(L66), _provider_mismatch_notice(L72), _print_config(L94) (+6) | 4 |
| `hermes_cli/moa_config.py` | 378 | — | _default_reference_models(L24), _coerce_number(L28), _coerce_reference_timeout(L49), _coerce_fanout(L58), coerce_privacy_filter(L85), _clean_reasoning_effort(L105) (+14) | 2 |
| `hermes_cli/model_assignment.py` | 235 | ModelAssignmentRejected(L21-22) | normalize_main_model_assignment(L25), _same_endpoint(L94), entry_points_elsewhere(L99), is_explicit_custom_endpoint(L105), validated_main_model_selection(L111), apply_main_model_assignment(L164) (+2) | 8 |
| `hermes_cli/model_catalog.py` | 405 | — | _backoff_key(L57), _backing_off(L62), _note_fetch_result(L68), clear_fetch_backoff(L77), _load_catalog_config(L86), _cache_path(L119) (+21) | 8 |
| `hermes_cli/model_cost_guard.py` | 133 | ExpensiveModelWarning(L19-27) | _to_decimal(L30), _format_money(L37), _pricing_from_model_info(L41), _known_models_dev_provider(L48), _can_trust_model_info_pricing(L53), _can_trust_pricing_lookup(L62) (+1) | 2 |
| `hermes_cli/model_data_policy_guard.py` | 76 | DataTrainingWarning(L15-20) | _is_meta_contributor(L26), data_training_warning(L57) | 0 |
| `hermes_cli/model_normalize.py` | 255 | — | _normalize_for_deepseek(L92), _strip_vendor_prefix(L98), _dots_to_hyphens(L103), _normalize_provider_alias(L107), _strip_matching_provider_prefix(L120), detect_vendor(L141) (+4) | 2 |
| `hermes_cli/model_picker_usage.py` | 519 | UsageGauge(L50-75), PickerUsage(L79-178) | clamp_fraction(L181), gauge_style(L185), _filled_cells(L195), render_bar(L205), featured_first(L213), split_recommended(L219) (+27) | 7 |
| `hermes_cli/model_retirement.py` | 104 | ModelRetirement(L20-26), RetiredModelIssue(L30-33) | _codex(L36), model_retirement(L52), find_retired_primary_model(L64), format_retirement_notice(L75), warn_retired_models_at_startup(L86) | 3 |
| `hermes_cli/model_search.py` | 30 | — | model_alias_canonical(L18), model_search_text(L24) | 0 |
| `hermes_cli/model_selection_guards.py` | 180 | SelectionWarning(L16-23), SelectionContext(L27-34) | selection_context_for_agent(L37), _wrap(L56), _cost_guard(L66), _data_policy_guard(L76), _context_cache_threshold(L90), _context_cache_guard(L104) (+3) | 4 |
| `hermes_cli/model_setup.py` | 25 | — | persist_model_selection(L10), note_setup_failure(L20) | 1 |
| `hermes_cli/model_setup_flows.py` | 1059 | — | _env_base_url(L27), _prompt_base_url_override(L35), _report_live_models(L49), _model_flow_openrouter(L54), _model_flow_ai_gateway(L78), _model_flow_moa(L102) (+28) | 27 |
| `hermes_cli/model_setup_flows_azure.py` | 272 | _AzureCurrent(L21-27) | _azure_mode_label(L16), _azure_current(L30), _azure_entra_preflight(L44), _azure_pick_model(L101), _azure_detect_transport(L122), _model_flow_azure_foundry(L151) | 5 |
| `hermes_cli/model_setup_flows_bedrock.py` | 206 | — | bedrock_region_geo_prefix(L24), bedrock_model_routable_from_region(L30), _model_flow_bedrock_api_key(L47), _bedrock_text_model_ids(L116), _model_flow_bedrock(L148) | 6 |
| `hermes_cli/model_setup_flows_common.py` | 331 | — | _note_setup_failure(L21), _say(L28), _ask(L33), _existing_api_key_for_model_flow(L50), _ensure_flow_api_key(L56), _load_config_model_section(L71) (+17) | 12 |
| `hermes_cli/model_setup_flows_custom.py` | 484 | — | _parse_context_length(L21), _report_context_length_detection(L33), _probe_custom_endpoint(L55), _pick_detected_model(L76), _key_for_endpoint(L96), _model_flow_custom(L119) (+4) | 18 |
| `hermes_cli/model_setup_flows_local.py` | 188 | — | local_models_available(L20), _fmt_eta(L31), _rate(L36), _progress_line(L41), _follow_job(L55), _start(L96) (+2) | 4 |
| `hermes_cli/model_switch.py` | 1993 | ModelIdentity(L142-145), DirectAlias(L176-190), StartupModelRoute(L339-344), ModelSwitchResult(L436-457), ModelFlagParseResult(L461-469), ModelSwitchRequest(L571-601) (+2) | _declared_model_ids(L32), _declared_item_id(L55), _entry_models_discovered(L61), _models_config_is_allowlist(L73), _bare_custom_provider_def(L90), format_model_for_display(L121) (+68) | 26 |
| `hermes_cli/model_switch_providers.py` | 1562 | _NativePickerModelList(L87-88), _PickerBuild(L702-819) | _save_discovered_models_to_config(L29), _discovered_catalog_stale(L70), _fetch_picker_live_models(L91), _credential_pool_is_usable(L167), prewarm_picker_cache_async(L185), _prefetch_provider_models_parallel(L214) (+49) | 25 |
| `hermes_cli/models.py` | 2645 | — | _urlopen_model_catalog_request(L73), _get_json(L78), _read_json_cache(L92), _write_json_cache(L102), _merge_unique(L112), _custom_provider_ssl_context(L123) (+128) | 43 |
| `hermes_cli/models_cache_lock.py` | 37 | — | provider_models_cache_lock(L21), write_under_cache_lock(L28) | 1 |
| `hermes_cli/models_catalog_static.py` | 716 | CuratedFallbackModels(L12-14), _CuratedCatalog(L130-174), ProviderEntry(L344-347), _CatalogAliases(L539-586) | _codex_curated_models(L66), _xai_promote_top(L89), _xai_merge_curated_extras(L96), _xai_finalize_catalog(L105), _xai_curated_models(L109), _plugin_provider_enters_picker(L401) (+6) | 4 |
| `hermes_cli/models_detect.py` | 97 | — | current_provider_catalog_match(L24), current_provider_owns_vendor(L47), provider_has_credentials(L74) | 5 |
| `hermes_cli/models_fast_regions.py` | 34 | — | openai_fast_region_allows(L20) | 3 |
| `hermes_cli/models_local.py` | 703 | LMStudioLoadResult(L467-472) | _strip_suffixes(L31), _normalize_openai_base_url(L39), _root_for_ollama_native_api(L49), _configured_ollama_base_url(L59), _ollama_host_from_env(L67), _get_ollama_base_url(L93) (+30) | 10 |
| `hermes_cli/models_pricing.py` | 811 | — | _cached_catalog(L38), _cache_catalog(L52), _pricing_auth_fingerprint(L82), peek_cached_pricing(L94), pricing_fetch_suppressed(L108), _strip_v1(L121) (+39) | 15 |
| `hermes_cli/models_process_fingerprint.py` | 25 | — | process_catalog_identity(L9) | 2 |
| `hermes_cli/models_profile_cache.py` | 32 | — | profile_slot_get(L21), profile_slot_set(L28) | 1 |
| `hermes_cli/models_reasoning_caps.py` | 402 | _CapsSource(L176-207) | _origin(L34), parse_openrouter_reasoning_capabilities(L39), _catalog_item_supports_vision(L63), _reasoning_caps_disk_path(L81), _read_reasoning_caps_disk(L86), _load_reasoning_caps_disk(L91) (+20) | 6 |
| `hermes_cli/models_validate.py` | 817 | _Match(L48-54), _Request(L97-105) | _verdict(L24), _accept(L28), _accept_with_note(L32), _reject(L36), _soft_accept(L40), _match_in_catalog(L57) (+33) | 13 |
| `hermes_cli/nous_account.py` | 793 | NousPortalSubscriptionInfo(L34-41), NousPaidServiceAccessInfo(L45-61), NousUsageWindowInfo(L65-79), NousToolAccessInfo(L83-91), NousPortalAccountInfo(L112-174) | _is_anonymous_tier(L100), _normalize_tier(L104), nous_portal_billing_url(L177), nous_portal_topup_url(L190), format_usage_window_block_guidance(L206), format_nous_portal_entitlement_message(L236) (+33) | 9 |
| `hermes_cli/nous_auth_keepalive.py` | 260 | — | _timeout_seconds(L41), _nous_config(L50), _interval_seconds(L61), _observed_lifetime_seconds(L83), _tick_seconds(L99), _refresh_horizon_seconds(L107) (+6) | 7 |
| `hermes_cli/nous_billing.py` | 438 | BillingError(L28-45), BillingScopeRequired(L48-52), BillingAuthError(L55-56), BillingRemoteSpendingRevoked(L59-63), BillingSessionRevoked(L66-69), BillingTransient(L72-76) (+4) | classify_billing_lookup_failure(L105), resolve_portal_base_url(L133), _absolutize_portal_url(L144), invalidate_cached_token(L164), _billing_not_logged_in(L173), _resolve_token_and_base(L181) (+15) | 5 |
| `hermes_cli/nous_subscription.py` | 727 | _FeatureSpec(L24-39), NousFeatureState(L98-108), NousSubscriptionFeatures(L112-125) | _uses_gateway(L81), _selected_provider(L86), _section(L128), _ensure_section(L134), _select_nous(L142), _norm(L152) (+27) | 15 |
| `hermes_cli/npm_engine.py` | 10 | — | maybe_repair_npm_engine(L8) | 1 |
| `hermes_cli/observability/__init__.py` | 25 | — | observe_lifecycle(L11), handles_hook(L21) | 1 |
| `hermes_cli/observability/relay_shared_metrics.py` | 1675 | _ModelCall(L135-141), _ToolCall(L145-150), _TaskRun(L154-170), _MetricsSession(L174-198), _PeakLineage(L202-212), _Runtime(L231-1334) | _text(L42), _session_pair(L46), _retry_ordinal(L52), _forget(L58), _task_parent_handle(L64), _with_launch_entrypoint(L82) (+32) | 17 |
| `hermes_cli/observability/shared_metrics.py` | 793 | SharedMetricsStore(L206-793) | drain_deferring_stores(L166), _utc_now(L179), _isoformat(L183), _compact_json(L187), _row_resource(L191), _ensure_private(L195) | 5 |
| `hermes_cli/observability/shared_metrics_busy.py` | 302 | _Arrival(L64-75) | wait_bucket(L45), busy_arrival_fields(L52), _tag(L83), stamp_busy_arrival(L88), note_busy_merged(L107), note_busy_outcome(L115) (+15) | 4 |
| `hermes_cli/observability/shared_metrics_catalog.py` | 317 | — | _skill_dir_names(L25), _yaml_stems(L32), slash_command_names(L40), bundled_skill_names(L47), plugin_catalog_names(L56), aux_task_names(L61) (+19) | 16 |
| `hermes_cli/observability/shared_metrics_connectors.py` | 124 | ConnectorSessionState(L62-88) | is_connector_name(L22), _call_entries(L26), is_connector_batch(L36), is_batch_entry(L44), batch_entry_ran(L49), _described_names(L54) (+3) | 3 |
| `hermes_cli/observability/shared_metrics_consent.py` | 191 | — | _section(L47), consent_state(L57), _current_state(L74), set_answer(L80), save_consent(L92), offer_consent(L122) (+2) | 7 |
| `hermes_cli/observability/shared_metrics_contract.py` | 1971 | _CatalogValues(L210-222), _AdapterPlatforms(L341-343) | _bundled_memory_providers(L200), _gateway_adapter_platforms(L332), long_size_bucket(L388), update_duration_bucket(L584), version_age_bucket(L590), _fuzzy_match_strategies(L612) (+65) | 16 |
| `hermes_cli/observability/shared_metrics_desktop.py` | 299 | — | _utc_day(L49), _home(L53), _word(L59), _claim_daily(L63), feature_area(L76), friction_pair(L83) (+21) | 9 |
| `hermes_cli/observability/shared_metrics_desktop_contract.py` | 70 | — | — | 0 |
| `hermes_cli/observability/shared_metrics_desktop_frames.py` | 44 | — | long_frame_rows(L29) | 0 |
| `hermes_cli/observability/shared_metrics_disabled.py` | 300 | — | set_process_surface(L45), current_surface(L52), _bundled_plugin_names(L71), plugin_metric_name(L83), skill_metric_name(L90), default_on_settings(L97) (+14) | 10 |
| `hermes_cli/observability/shared_metrics_drift.py` | 63 | — | counter_dimensions_shape_is_known(L21), conform_counter_dimensions(L31) | 1 |
| `hermes_cli/observability/shared_metrics_efficiency.py` | 363 | TurnCost(L98-115), _SpentTurn(L119-122), ToolUsage(L130-170), SessionEfficiency(L174-224) | tokens_bucket(L51), activity_bucket(L55), output_size_bucket(L59), schema_tokens_bucket(L63), _int(L67), call_tokens(L72) (+15) | 7 |
| `hermes_cli/observability/shared_metrics_engagement.py` | 335 | RouteRun(L271-287), SessionTally(L295-335) | active_minutes_bucket(L62), surfaces_used_bucket(L66), turns_before_switch_bucket(L70), interaction_surface(L76), engaged_turn(L85), turn_route(L90) (+14) | 6 |
| `hermes_cli/observability/shared_metrics_events.py` | 164 | — | _emit(L21), emit_saved(L34), record_setup_completed(L46), record_slash_command(L50), record_tool_search(L54), record_compression(L60) (+7) | 5 |
| `hermes_cli/observability/shared_metrics_fields.py` | 298 | — | _number(L37), provider_identifier(L41), session_fields(L45), install_age_bucket(L60), ttft_bucket(L65), context_fill_bucket(L75) (+14) | 4 |
| `hermes_cli/observability/shared_metrics_gateway.py` | 481 | — | _submit(L31), _guarded(L44), drain(L51), _emit(L58), _platform(L65), _status_code(L87) (+28) | 6 |
| `hermes_cli/observability/shared_metrics_group_chats.py` | 89 | — | _read(L44), group_chat_snapshot_fields(L63) | 3 |
| `hermes_cli/observability/shared_metrics_harness.py` | 472 | _EditProbe(L72-76), _TurnState(L293-298) | _enabled(L30), _record(L39), _background_tool_call(L49), _user_agent(L58), _route(L63), note_edit_match(L84) (+22) | 7 |
| `hermes_cli/observability/shared_metrics_install.py` | 237 | — | _sub(L43), _safe(L47), _version_info(L55), _project_root(L61), client_os_name(L67), detect_client_install_method(L75) (+13) | 13 |
| `hermes_cli/observability/shared_metrics_install_run.py` | 200 | — | pending_installs_dir(L43), purge_pending_installs(L47), _epoch(L51), install_run_fields(L55), _recorded_latch(L82), _mark_recorded(L86) (+5) | 7 |
| `hermes_cli/observability/shared_metrics_loop.py` | 388 | _DelegationRun(L216-221) | _bound_home(L25), _emit(L39), _norm(L50), _parsed(L54), _current_home(L64), memory_op(L88) (+25) | 5 |
| `hermes_cli/observability/shared_metrics_model.py` | 222 | ModelSessionState(L57-111) | model_route(L34), window_bucket(L38), friction_fields(L43), _prompt_tokens(L49), attended(L114), _required_params(L120) (+3) | 5 |
| `hermes_cli/observability/shared_metrics_prepared_compaction.py` | 87 | — | prepare_ahead_state(L39), wait_bucket(L48), _closed(L54), prepared_compaction_fields(L59), record_prepared_compaction(L77) | 3 |
| `hermes_cli/observability/shared_metrics_process.py` | 302 | — | crash_class(L40), markers_dir(L44), _write_marker(L48), stamp_exit(L54), flush_before_hard_exit(L69), _excepthook(L106) (+10) | 10 |
| `hermes_cli/observability/shared_metrics_send_config.py` | 89 | SendConfig(L25-33) | _endpoint_is_safe(L36), resolve_send_config(L47) | 0 |
| `hermes_cli/observability/shared_metrics_sender.py` | 526 | SendOutcome(L77-82), _Response(L86-89), SharedMetricsSender(L206-526) | _parse_stamp(L71), _post(L92), _retry_after_seconds(L121), reconcile_send_consent(L129) | 3 |
| `hermes_cli/observability/shared_metrics_setup.py` | 464 | SetupFlow(L59-63) | markers_dir(L66), _bound(L71), collection_enabled(L86), provider_setup_fields(L97), setup_failure_class(L111), _save_row(L132) (+21) | 13 |
| `hermes_cli/observability/shared_metrics_signals.py` | 149 | — | tool_unavailable_fields(L33), _success(L54), _tool(L58), user_created_skill(L66), features_for(L101), days_since_install_bucket(L106) (+2) | 7 |
| `hermes_cli/observability/shared_metrics_snapshot.py` | 176 | — | _sub(L26), _mcp_server_count(L30), _plugin_count(L37), _cron_job_count(L42), _skill_count(L52), _profile_count(L61) (+7) | 13 |
| `hermes_cli/observability/shared_metrics_startup.py` | 152 | — | latency_bucket(L39), startup_latency_fields(L44), record_startup_latency(L51), process_started_at(L58), mark_in_place_relaunch(L68), _relaunched_in_place(L73) (+8) | 4 |
| `hermes_cli/observability/shared_metrics_subscriber.py` | 190 | SharedMetricsSubscriber(L68-190) | _named(L64) | 8 |
| `hermes_cli/observability/shared_metrics_update.py` | 458 | — | _fleet_bad(L84), _restart_incomplete(L90), _named_stop(L100), update_failure_class(L115), _epoch(L178), _elapsed_ms(L187) (+14) | 6 |
| `hermes_cli/old_updater_deps.py` | 75 | — | _capture_active_lazy_features(L7), _refresh_active_lazy_features(L12), _refresh_active_memory_provider_dependencies(L17), _npm_lockfile_changed(L22), _update_node_dependencies(L27), _rebuild_desktop_after_update(L32) (+9) | 1 |
| `hermes_cli/old_updater_main.py` | 159 | ShimQuarantineError(L19-24) | _desktop_stamp_path(L27), _detect_broken_lazy_refresh_imports(L32), _expected_windows_pe_machines(L39), _hermes_exe_shims(L44), _insert_python_pin(L49), _interpreter_scripts_dir(L54) (+17) | 1 |
| `hermes_cli/onboarding_due.py` | 99 | — | begin_boot(L36), read(L60), invalidate(L76), reset_for_tests(L83), _store(L90) | 0 |
| `hermes_cli/onboarding_run.py` | 103 | — | _root_config(L16), should_run(L20), _explicit_run(L32), latch_first_install(L41), set_run(L54), guide_progress(L82) (+1) | 7 |
| `hermes_cli/onepassword_secrets_cli.py` | 441 | _WhoamiProbe(L394-401) | _op_cfg(L46), _op_cfg_for_write(L50), _references(L54), register_cli(L60), cmd_setup(L88), cmd_status(L169) (+8) | 4 |
| `hermes_cli/oneshot.py` | 142 | — | _auxiliary_usage(L40), _attach_auxiliary_usage(L60), _auxiliary_report(L79), _oneshot_exit_code(L95), _normalize_toolsets(L113), _write_usage_file(L122) | 2 |
| `hermes_cli/pairing.py` | 99 | — | pairing_command(L3), _cmd_list(L22), _cmd_approve(L56), _cmd_revoke(L84), _cmd_clear_pending(L93) | 1 |
| `hermes_cli/partial_compress.py` | 188 | — | parse_partial_compress_args(L21), extract_compress_flags(L50), summarize_compress_preview(L72), _coerce_keep(L117), split_history_for_partial_compress(L126), rejoin_compressed_head_and_tail(L157) | 0 |
| `hermes_cli/personality.py` | 146 | — | _get(L37), prompt_text(L47), render_personality_prompt(L58), describe_personality(L70), normalize_personality_name(L80), available_personalities(L86) (+4) | 2 |
| `hermes_cli/pets.py` | 428 | — | _err(L11), _cmd_list(L15), _cmd_install(L55), _cmd_remove(L76), _cmd_select(L87), _cmd_off(L110) (+16) | 7 |
| `hermes_cli/platform_actions.py` | 223 | PlatformActions(L86-223) | _err(L19), _ok(L26), _turn_message_thread(L30), _telegram_add_reaction(L46), _discord_add_reaction(L52), _telegram_set_thread_title(L69) (+1) | 5 |
| `hermes_cli/platforms.py` | 61 | PlatformInfo(L7-10) | _plugin_label(L32), platform_label(L36), get_all_platforms(L51) | 1 |
| `hermes_cli/plugin_capabilities.py` | 225 | CapabilitySpec(L19-26) | parse_declared_capabilities(L69), _known(L97), capability_set_hash(L102), _plugin_entry(L110), granted_capabilities(L123), _legacy_gate_set(L131) (+6) | 1 |
| `hermes_cli/plugin_cards.py` | 146 | — | _err(L31), _target(L36), _post(L50), _gateway_context(L60), _prepare(L68), apost(L74) (+3) | 3 |
| `hermes_cli/plugin_catalog.py` | 708 | RemovedEntry(L99-103), CatalogCapabilities(L107-111), PluginCatalogEntry(L115-158) | is_allowed_image_url(L65), is_https_url(L72), _default_here(L85), get_catalog_dir(L161), _str_list(L168), entry_from_mapping(L172) (+32) | 7 |
| `hermes_cli/plugin_catalog_presence.py` | 195 | Presence(L29-33) | _raw_manifest_url(L39), _pinned_manifest(L47), _server_presence(L70), presence(L108), _onboarding_catalog(L129), onboarding_names(L140) (+4) | 10 |
| `hermes_cli/plugin_choices.py` | 96 | — | bind_asker(L34), asker_bound(L44), clarify_asker(L48), _options(L58), _running_on_loop(L73), ask_choice(L81) | 0 |
| `hermes_cli/plugin_command_dispatch.py` | 41 | — | invoke_plugin_command(L13) | 1 |
| `hermes_cli/plugin_compat.py` | 22 | — | compat_report(L13), removal_in_effect(L17), summary_lines(L21) | 0 |
| `hermes_cli/plugin_dev.py` | 499 | _DoctorLoadError(L23-24), DoctorFinding(L206-208), DoctorReport(L212-243) | _deny_network(L27), _stage_copy(L31), _doctor_runtime(L60), _is_plugin_module(L167), _load_model_provider(L172), _has_manifest(L249) (+9) | 8 |
| `hermes_cli/plugin_events.py` | 121 | — | plugin_event_name(L55), broadcast_plugin_event(L71), emit_plugin_session_event(L96) | 2 |
| `hermes_cli/plugin_host.py` | 735 | PluginHost(L76-632), _ObjectSlot(L635-658) | _hosted_ambient_credentials(L57), _holds_live_handle(L661), is_hosted_object(L675), _run_on_gateway_loop(L682), _method_proxy(L697), _host_object_base(L714) (+2) | 14 |
| `hermes_cli/plugin_host_child.py` | 650 | RemoteRegistration(L47-62), RemoteFacade(L65-88), RemotePluginContext(L91-136), HostRuntime(L139-444), _CapturingContext(L458-475) | _import_base(L478), _provider_base(L483), _is_provider_object(L498), _on_behalf_of(L504), _import_plugin(L509), _take_protocol_streams(L546) (+6) | 10 |
| `hermes_cli/plugin_host_http_auth.py` | 23 | — | admitted_for_sensitive_route(L5), with_hosted_admission(L17) | 1 |
| `hermes_cli/plugin_host_profiles.py` | 191 | — | load_hosted_profiles(L33), _host_address(L51), is_hosted_profile(L63), _fingerprint(L68), _cached_extraction(L83), _extract(L108) (+3) | 6 |
| `hermes_cli/plugin_host_wire.py` | 436 | PluginHostError(L42-48), PluginHostUnavailable(L51-52), PluginHostUnsupported(L55-56), Record(L92-99), Opaque(L102-116), Channel(L296-436) | error_payload(L66), raise_remote(L78), encode(L119), decode(L157), restore(L174), _restore_container(L205) (+8) | 0 |
| `hermes_cli/plugin_identity.py` | 279 | — | is_skipped_plugin_dir(L40), tree_key(L48), plugin_identity(L53), manifest_identity(L59), plugin_listed(L64), _native_manifest_name(L80) (+11) | 4 |
| `hermes_cli/plugin_install_phase.py` | 12 | InstallPhase(L7-12) | — | 0 |
| `hermes_cli/plugin_isolation.py` | 348 | — | _plugins_config(L92), isolation_mode(L105), host_launcher(L118), _launcher_in(L134), is_launch_home(L151), home_moved_refusal(L160) (+10) | 9 |
| `hermes_cli/plugin_isolation_audit.py` | 237 | IsolationReport(L55-74), _SourceVisitor(L89-183) | _python_files(L77), audit_plugin_dir(L186), _dedupe(L223), _read_manifest(L227) | 3 |
| `hermes_cli/plugin_messages.py` | 195 | PluginMessage(L25-96) | _err(L21), _gateway_loop(L99), _on_gateway_loop(L111), _run_on_gateway_loop(L119), _post_for(L147), apost(L170) (+1) | 4 |
| `hermes_cli/plugin_oauth.py` | 591 | OAuthClient(L39-60) | _parse_url(L70), _url_problems(L82), _hermes_owned_env(L92), _entry_problems(L101), _client(L135), parse_oauth_clients(L145) (+35) | 9 |
| `hermes_cli/plugin_packs.py` | 587 | PackError(L28-29), PackPluginEntry(L33-51), PluginPack(L55-66), ResolvedPackPlugin(L232-238), PackInstallResult(L309-315) | _entry_label(L71), _forbidden_key_reason(L79), _first_forbidden_key(L88), _strip_forbidden_keys(L104), validate_config_seed(L117), parse_pack(L141) (+14) | 7 |
| `hermes_cli/plugin_provider_requests.py` | 200 | ProviderNotSignedIn(L27-28), ProviderResponse(L32-42) | _codex_auth(L45), _plugin_roots(L75), _calling_plugin_dir(L85), _detached(L105), declared_auth_providers(L111), requires_auth_notice(L117) (+2) | 9 |
| `hermes_cli/plugin_rpc.py` | 43 | — | register_rpc(L18), emit_to_session(L28), plugin_rpc_handler(L38) | 4 |
| `hermes_cli/plugin_session.py` | 180 | — | _active_policy(L12), session_key(L17), session_surface(L23), session_client(L33), turn_client(L44), turn_origin(L59) (+9) | 10 |
| `hermes_cli/plugin_validate.py` | 782 | ValidationReport(L43-77) | _requires_hermes_spec_valid(L83), _check_manifest_fields(L103), _check_requires_hermes(L117), _check_config_spec(L133), _check_requires_env(L166), _check_oauth(L190) (+13) | 19 |
| `hermes_cli/plugin_validate_core_override.py` | 622 | _Analysis(L177-332), _Scope(L385-399), _Module(L424-459) | _hermes_top_level(L38), _is_test_file(L48), _python_files(L53), _runtime_files(L61), _local_names(L104), _dotted(L117) (+17) | 2 |
| `hermes_cli/plugin_validate_desktop.py` | 189 | — | _strip_comments(L71), _mask_regex_literals(L92), desktop_surface_findings(L97), desktop_review_findings(L109), _has_root_entry(L125), is_desktop_surface(L129) (+3) | 0 |
| `hermes_cli/plugin_validate_locales.py` | 112 | — | _bundled_locales_dir(L25), reference_keys(L30), _load_document(L49), check_language_packs(L55), _check_locale_file(L84) | 4 |
| `hermes_cli/plugin_validate_private_imports.py` | 402 | ImportSite(L140-146), ImportBranch(L150-155), ImportChoice(L159-162), CoreImports(L166-168), _Block(L178-180), _ImportCollector(L183-212) | _public_api(L29), _hermes_packages(L41), _local_modules(L54), _type_checking_nodes(L64), _imported(L73), _core_module_exists(L86) (+14) | 4 |
| `hermes_cli/plugins.py` | 1584 | PluginToolOverrideError(L81-82), LoadedPlugin(L229-246), PluginManager(L277-796), _PreToolCallDirective(L1271-1275) | get_bundled_plugins_dir(L74), _install_plugin_debug_handler(L93), _resolve_hook_callback_timeout(L249), _plugin_home_key(L828), _clear_plugin_submodules(L839), _known_plugin_managers(L855) (+55) | 32 |
| `hermes_cli/plugins_activation.py` | 396 | — | plugin_activation_summary(L32), activation_summaries(L94), dependency_blocked_summaries(L104), find_activation(L120), _plugin_load_failed(L129), activate_plugin_now(L141) (+11) | 10 |
| `hermes_cli/plugins_activation_live.py` | 137 | — | connect_plugin_mcp(L21), _utility_suffixes(L58), _server_error(L65), plugin_skills(L76), catalog_plugin_skill(L87), live_notice(L104) (+1) | 7 |
| `hermes_cli/plugins_admission.py` | 89 | AdmissionRefused(L8-9), SelectionRaced(L12-14), DependencyConflict(L17-30) | candidate_member_dirs(L33), admit_plugin_set_change(L55) | 5 |
| `hermes_cli/plugins_auto_update.py` | 256 | HeldWithRef(L61-63) | _pc(L25), _holder(L30), plugin_update_lock(L36), held_with_ref(L66), unattended_gate(L74), apply_unattended(L93) (+9) | 13 |
| `hermes_cli/plugins_aux_tasks.py` | 60 | — | build_auxiliary_task_entry(L16) | 1 |
| `hermes_cli/plugins_cadence.py` | 338 | — | _marker_path(L24), _results_path(L33), snapshot_installs(L38), record_check_results(L46), _install_fingerprint(L65), cached_git_updates(L72) (+9) | 10 |
| `hermes_cli/plugins_capability_ctx.py` | 143 | PluginCapabilityCtxMixin(L29-143) | _core_tool_grants(L18) | 8 |
| `hermes_cli/plugins_cmd.py` | 1211 | PluginOperationError(L89-101), PluginSourceMoved(L104-108), PluginScanBlocked(L111-118) | _resolve_git_executable(L63), _console(L121), _table(L127), _is_tty(L136), _fail(L140), _ask_yes(L146) (+66) | 39 |
| `hermes_cli/plugins_cmd_capabilities.py` | 172 | — | _pc(L16), _set_plugin_entry_flag(L22), _declared_capabilities_from_manifest(L32), _declared_capabilities_for_key(L38), _run_capability_consent(L54), cmd_capabilities(L102) (+1) | 4 |
| `hermes_cli/plugins_cmd_catalog.py` | 1017 | RepinResult(L564-568), RepinConsentRequired(L628-635) | looks_like_catalog_name(L35), raise_if_removed(L42), resolve_catalog_name(L56), write_catalog_sidecar_record(L68), write_catalog_sidecar(L84), _install_record(L92) (+41) | 16 |
| `hermes_cli/plugins_cmd_git.py` | 398 | — | _pc(L25), _install_metadata_path(L34), _read_install_metadata(L38), _write_install_metadata(L52), _install_metadata_lock(L63), _update_install_record(L75) (+20) | 8 |
| `hermes_cli/plugins_cmd_inspect.py` | 190 | — | _pc(L33), _read_manifest(L39), _manifest_name(L52), _yaml_ships_agent_payload(L62), detect_components(L73), _desktop_folder_name(L90) (+5) | 4 |
| `hermes_cli/plugins_cmd_install.py` | 1086 | _ConsentRefusal(L120-132) | shared_dependency_answers(L30), shared_clones(L46), _clone_pinned(L68), _ask_yes_no(L100), _pc(L114), _install_plugin_python_deps(L135) (+26) | 27 |
| `hermes_cli/plugins_cmd_listing.py` | 153 | — | _pc(L14), _filter_plugin_entries(L20), _entry_status(L31), cmd_list(L40), cmd_show(L117) | 6 |
| `hermes_cli/plugins_cmd_remove.py` | 175 | — | _pc(L19), _pending_delete_root(L28), sweep_pending_plugin_deletes(L34), _discard_tree(L50), _remove_plugin_core(L74), cmd_remove(L107) (+2) | 6 |
| `hermes_cli/plugins_cmd_toggle.py` | 344 | — | _pc(L17), _discover_memory_providers(L23), _discover_context_engines(L32), _configure_category_spec(L63), _provider_categories(L84), cmd_toggle(L89) (+5) | 8 |
| `hermes_cli/plugins_cmd_update.py` | 418 | — | _pc(L17), _pull_plugin_update(L23), _reclone_plugin_update(L57), update_one(L89), _update_one_locked(L101), cmd_update(L156) (+7) | 10 |
| `hermes_cli/plugins_cmd_update_all.py` | 162 | UpdatePlan(L31-37) | _pc(L25), plan_update_all(L40), _short(L68), _update_one(L73), _print_plan(L101), cmd_update_all(L113) | 7 |
| `hermes_cli/plugins_content.py` | 94 | — | plugin_skill_owners(L22), register_skill(L32), register_automation_blueprint(L69) | 5 |
| `hermes_cli/plugins_context.py` | 947 | PluginContext(L38-942) | _facade(L32) | 38 |
| `hermes_cli/plugins_discovery.py` | 329 | ManifestGate(L245-251) | suppress_plugin_discovery(L43), plugin_discovery_suppressed(L53), _select_entry_point_group(L57), discover_entrypoint_manifests(L66), _classify_entrypoint_value_kind(L97), _get_disabled_plugins(L106) (+7) | 8 |
| `hermes_cli/plugins_dispatch.py` | 763 | PluginSystemPromptSection(L139-146), RenderedPluginSystemPromptSection(L150-156), _EventSubscription(L160-164), _QueuedPluginEvent(L168-178), PluginDispatchMixin(L248-763) | stream_held(L73), held_stream_transforms(L82), _policy_error_block_directive(L89), is_valid_system_prompt_section_id(L109), format_system_prompt_section(L114), format_system_prompt_sections(L121) (+3) | 3 |
| `hermes_cli/plugins_idle_tasks.py` | 394 | IdleTaskRun(L48-55), IdleTaskSpec(L59-73), IdleTaskFence(L90-132), PluginIdleTaskCtxMixin(L374-394) | registered_idle_tasks(L135), build_idle_task_spec(L139), _base_state(L166), load_state(L172), save_state(L186), set_paused(L196) (+9) | 6 |
| `hermes_cli/plugins_injection.py` | 70 | — | inject_plugin_message(L12) | 1 |
| `hermes_cli/plugins_install_scan.py` | 498 | — | _walk(L121), _finding(L132), _is_main_guard(L136), _parse_python_source(L153), _main_guard_body_lines(L161), _declares_non_utf8_source(L183) (+15) | 2 |
| `hermes_cli/plugins_install_scan_context.py` | 800 | — | is_doc_prose(L50), is_ci_workflow(L66), is_agent_facing(L78), prose_cap(L84), _is_trusted_installer_url(L105), is_trusted_installer_pipe(L114) (+32) | 1 |
| `hermes_cli/plugins_ledger.py` | 338 | PluginRegistration(L30-66), PluginLedgerMixin(L69-338) | _hook_source_of(L23) | 6 |
| `hermes_cli/plugins_load_guard.py` | 43 | — | _ignore_after_abandoned_load(L19), ignore_registrars_after_abandoned_load(L34) | 0 |
| `hermes_cli/plugins_loader.py` | 941 | PluginLoadTimeout(L58-59), PluginHomeMoved(L183-187), PluginLoaderMixin(L367-941) | in_plugin_load_worker(L62), _resolve_plugin_load_timeout(L67), _reserve_abandoned_loader_slot(L92), run_with_load_deadline(L106), _evict_modules(L156), _serialized_replacement(L173) (+14) | 20 |
| `hermes_cli/plugins_manifest.py` | 595 | PluginManifest(L362-421) | _plugins_debug(L55), _portable_data_namespace(L60), _portable_slug(L67), portable_mcp_server_name(L72), _display_author(L83), _manifest_field_of_type(L90) (+23) | 8 |
| `hermes_cli/plugins_provenance.py` | 143 | ProvenanceClass(L28-32), Provenance(L36-42) | read_sidecar_rows(L45), _git_origin_url(L58), plugins_provenance(L107) | 1 |
| `hermes_cli/plugins_registrars.py` | 162 | — | _resolve(L100), _register_with_row(L108), register_scoped_provider(L133), scoped_provider_registrar(L140), make_scoped_provider_registrar(L146) | 1 |
| `hermes_cli/plugins_session_env.py` | 93 | — | _env_key(L29), register_session_env(L35), session_env_names(L64), resolve_session_env(L73) | 1 |
| `hermes_cli/plugins_settings/__init__.py` | 12 | — | — | 1 |
| `hermes_cli/plugins_settings/cli.py` | 296 | — | humanize_key(L28), _env_fields(L43), collect_fields(L59), display_value(L71), _row(L85), _print_field_help(L90) (+16) | 10 |
| `hermes_cli/plugins_settings/fields.py` | 153 | — | _manifest_config_schema(L39), _portable_config_schema(L61), secret_env_name(L71), _field_type(L80), plugin_settings_fields(L90), save_plugin_settings(L129) | 4 |
| `hermes_cli/plugins_state.py` | 195 | PluginState(L134-195) | _plugin_relative_segments(L24), _nested_plugin_value(L42), _nested_plugin_mapping(L52), _plugin_settings_entry(L60), save_plugin_setting(L66), _plugin_data_namespace(L93) (+1) | 4 |
| `hermes_cli/plugins_transaction.py` | 224 | — | recover_plugin_publication(L10), publish_plugin(L17), _refresh_declared_dependencies(L52), update_plugin(L95) | 12 |
| `hermes_cli/plugins_updates.py` | 477 | CheckResult(L47-67) | _version_is_newer(L38), _read_manifest_field(L70), _self_cloned_next_step(L88), check_local_provenance(L97), held_for_newer_hermes(L142), check_provenanced(L154) (+8) | 6 |
| `hermes_cli/portal_cli.py` | 201 | — | _feature_state(L23), _heading(L32), _cmd_status(L38), _cmd_open(L91), _cmd_tools(L105), _cmd_login(L135) (+2) | 6 |
| `hermes_cli/post_update.py` | 400 | — | _backup_path(L29), _backup_existing(L40), _restore_backups(L55), step_migrate_config(L65), _drop_unchanged_backups(L134), step_sync_skills(L147) (+6) | 15 |
| `hermes_cli/process_identity.py` | 1163 | SpawnTag(L180-184), LedgerEntry(L238-261) | install_id(L59), process_birth(L72), worker_birth(L95), boot_start(L110), _process_create_time(L125), _live_boot_id(L136) (+46) | 7 |
| `hermes_cli/profile_channels.py` | 580 | ChannelKeyIndex(L327-354) | _plugin_scope(L62), platform_env_prefixes(L76), _registry_entries(L82), _left_core_platforms(L91), _shared_with_tools(L98), platform_ids(L111) (+23) | 11 |
| `hermes_cli/profile_cmd.py` | 638 | — | _die(L15), _confirm(L20), _is_active(L29), _env_file_has_key(L33), _render_distribution_plan(L40), _profile_status(L87) (+22) | 10 |
| `hermes_cli/profile_describer.py` | 201 | DescribeOutcome(L69-75) | _collect_skills(L78), _sample_skills(L98), _extract_json_blob(L107), describe_profile(L112), list_describable_profiles(L195) | 5 |
| `hermes_cli/profile_distribution.py` | 674 | DistributionError(L69-70), EnvRequirement(L80-104), DistributionManifest(L108-154), InstallPlan(L303-311) | _is_installer_owned_path(L54), _str(L75), read_manifest(L157), write_manifest(L169), _parse_semver(L190), check_hermes_requires(L200) (+26) | 12 |
| `hermes_cli/profile_identity.py` | 264 | — | migrate_profile_identity(L29), purge_profile_identity(L55), _purge_profile_identity(L88), _store_error_text(L142), _control_answer_failure(L151), _gateway_accepts_profile_identity_verb(L163) (+3) | 8 |
| `hermes_cli/profile_memory_config.py` | 143 | — | active_memory_provider(L29), clone_memory_provider_config(L44), _load_config_dict(L69), _names_external_provider(L82), notify_memory_provider(L97), cloned_memory_provider(L138) | 10 |
| `hermes_cli/profile_model_seed.py` | 163 | — | _requested_provider(L14), _expand_routing_fields(L25), _routing_view(L31), _resolve(L44), launch_model_seed(L49), _selected_model_seed(L58) (+5) | 3 |
| `hermes_cli/profile_provision.py` | 553 | ProfileCreateRequest(L53-79), ProvisionResult(L83-96), ProfileCreateReceipt(L104-177) | _create_lock(L39), redact_create_text(L187), refusal(L192), message_from(L210), refusal_from(L216), provision_profile(L223) (+13) | 20 |
| `hermes_cli/profile_provision_gateway.py` | 209 | GatewayCreateError(L43-44) | _refusal_key(L39), _wire(L47), _where(L59), _local_profile_dir(L78), _is_profile(L86), _made_here(L93) (+3) | 7 |
| `hermes_cli/profiles.py` | 2342 | ProfileInfo(L660-694), ProfileIdentitySettlementPending(L1680-1696) | _non_exportable_entries(L114), _clone_all_copytree_ignore(L135), _fold(L205), profile_path_is_private(L209), profile_path_contains_private_store(L218), _get_profiles_root(L292) (+95) | 35 |
| `hermes_cli/profiles_cache.py` | 58 | — | _profile_file_signature(L19), _cached_profile_read(L29), yaml_scalar_to_json(L46), json_safe_dumps(L52) | 0 |
| `hermes_cli/profiles_config.py` | 45 | — | _strip_update_installs(L10), _migrate_profile_config_if_outdated(L26) | 3 |
| `hermes_cli/profiles_export_scrub.py` | 83 | — | _should_redact_export_file(L28), _masked_envelopes(L38), _mask_secret_envelopes(L49), scrub_export_secrets(L60) | 1 |
| `hermes_cli/profiles_initialization.py` | 128 | — | clone_staging_dir(L11), publish_staging(L23), discard_unpublished_vault_key(L40), prepare_imported_tree(L48), _seed_file_if_missing(L75), finish_profile_layout(L85) | 7 |
| `hermes_cli/profiles_remove.py` | 128 | — | delete_incomplete_message(L16), delete_failed_error(L27), record_delete_finished(L35), wait_profile_unowned(L55), _lock_unheld_read_only(L75), _rmtree_make_writable(L93) (+1) | 2 |
| `hermes_cli/profiles_run_elsewhere.py` | 565 | RunElsewhere(L89-137), ProfileRunsElsewhere(L140-145), _MarkerFolder(L168-173) | run_elsewhere_dir(L148), _is_profile_id(L156), _log_once(L160), _read_folder(L176), _read_entry(L194), _entry_in(L207) (+21) | 3 |
| `hermes_cli/profiles_service_cleanup.py` | 79 | — | owned_by_profile(L17), remove_system_systemd_unit(L31), remove_windows_task(L58) | 2 |
| `hermes_cli/program_resume.py` | 190 | ProgramResumeReporter(L125-190) | _entrypoint(L29), _profile_args(L44), bypass_flags(L65), _cached_prefix(L79), resume_argv_prefix(L89), resume_argv(L101) (+1) | 6 |
| `hermes_cli/projects_cmd.py` | 241 | — | build_parser(L12), projects_command(L61), _err(L78), _resolve(L83), _db_command(L90), _with_project(L110) (+11) | 1 |
| `hermes_cli/projects_db.py` | 509 | ProjectFolder(L149-156), Project(L160-175) | projects_db_path(L23), _slugify(L84), normalize_slug(L90), _now(L104), _normalize_path(L108), connect(L114) (+30) | 2 |
| `hermes_cli/prompt_size.py` | 240 | — | _bytes(L28), _size(L32), _fmt_kb(L36), _tool_name(L40), _build_inspection_agent(L48), _skill_md_paths_by_name(L69) (+5) | 6 |
| `hermes_cli/prompt_stash.py` | 184 | StashEntry(L34-44), PromptStash(L47-151) | build_preview(L21), resolve_ctrl_s(L162) | 0 |
| `hermes_cli/provider_catalog.py` | 112 | ProviderDescriptor(L27-38) | tab_for_auth_type(L41), _is_url_var(L46), _split_env_vars(L50), _safe_import(L55), provider_catalog(L65), provider_catalog_by_slug(L110) | 2 |
| `hermes_cli/providers.py` | 697 | HermesOverlay(L17-25), ProviderDef(L99-111) | _overlay_profiles(L167), _overlay_profile(L173), _profile_overlay_key(L182), hermes_overlays(L186), _is_static_canonical(L197), normalize_provider(L214) (+25) | 9 |
| `hermes_cli/proxy/__init__.py` | 5 | — | — | 1 |
| `hermes_cli/proxy/adapters/__init__.py` | 22 | — | get_adapter(L13) | 3 |
| `hermes_cli/proxy/adapters/base.py` | 67 | UpstreamCredential(L11-17), UpstreamAdapter(L20-64) | — | 0 |
| `hermes_cli/proxy/adapters/nous_portal.py` | 112 | NousPortalAdapter(L28-109) | — | 3 |
| `hermes_cli/proxy/adapters/xai.py` | 108 | XAIGrokAdapter(L23-105) | — | 3 |
| `hermes_cli/proxy/cli.py` | 115 | — | _err(L18), cmd_proxy_start(L22), cmd_proxy_status(L59), cmd_proxy_list_providers(L78), cmd_proxy(L95) | 3 |
| `hermes_cli/proxy/server.py` | 303 | — | _require_aiohttp(L47), _json_error(L52), _canonical_host(L65), _parse_authority(L75), _is_wildcard(L87), _local_request_error(L94) (+5) | 2 |
| `hermes_cli/proxy/sse_done.py` | 117 | SseDoneTracker(L19-105) | content_type_is_sse(L108) | 0 |
| `hermes_cli/proxy_cli.py` | 652 | — | register_cli(L22), cmd_install(L74), cmd_setup(L87), _setup_install_binary(L123), _setup_ca_cert(L138), _setup_mint_tokens(L149) (+19) | 5 |
| `hermes_cli/prune_advisor.py` | 411 | DiskSnapshot(L47-58), Advice(L62-79) | _home(L82), disk_snapshot(L89), _effective_sessions(L100), _retention_days(L113), undecided(L122), _snooze_path(L130) (+18) | 9 |
| `hermes_cli/psutil_android.py` | 28 | — | prepare_patched_psutil_sdist(L16) | 1 |
| `hermes_cli/pt_input_extras.py` | 363 | — | _lock_variants(L15), _lock_twins(L20), _clear_vt100_prefix_cache(L25), _install(L38), install_keypress_data_normalization(L60), _install_enter_alias(L94) (+8) | 0 |
| `hermes_cli/pty_bridge.py` | 432 | PtyUnavailableError(L59-62), PtyBridge(L104-432) | _clamp_dimension(L48), _helper_shutdown_grace(L73), _process_group_exists(L85), _psutil_alive(L93) | 3 |
| `hermes_cli/pty_session.py` | 634 | RingBuffer(L52-68), PtySession(L101-384), RegistryFull(L387-391), PtySessionRegistry(L417-634) | _close_ws(L71), _process_ancestors(L79), _key_segments(L89), terminal_admission(L395), run_reaper(L407) | 1 |
| `hermes_cli/quiet_single_query.py` | 245 | — | exit_single_query(L33), take_turn_report_path(L52), write_turn_report(L57), read_turn_report(L71), run_reported_turn(L89), bind_quiet_session_key(L159) (+3) | 7 |
| `hermes_cli/relaunch.py` | 150 | — | _build_inherited_flag_table(L15), _extract_inherited_flags(L40), resolve_hermes_bin(L62), build_relaunch_argv(L102), relaunch(L115) | 5 |
| `hermes_cli/relay_plugin_cutover.py` | 42 | — | legacy_relay_plugin_keys(L29), configured_legacy_relay_env_vars(L36) | 0 |
| `hermes_cli/relay_plugin_migrate.py` | 250 | RelayMigrationResult(L28-38) | _truthy(L41), _s(L45), relay_plugin_payload_from_legacy_env(L49), _toml_scalar(L84), _emit_table(L93), dumps_toml(L116) (+7) | 4 |
| `hermes_cli/release_channels.py` | 404 | ChannelError(L22-23), ChannelNotFound(L26-27), ChannelResolution(L249-252), _NoRedirect(L256-258), ChannelReader(L280-346) | _match(L30), validate_name(L36), validate_repository(L43), require_sha256(L47), require_commit(L51), build_prefix(L55) (+14) | 3 |
| `hermes_cli/resource_limits.py` | 187 | — | _runtime_int(L26), configured_nofile_soft_limit(L55), apply_nofile_soft_limit(L61), glibc_malloc(L91), _arena_max_setting(L100), _launch_environ(L110) (+3) | 3 |
| `hermes_cli/route_identity.py` | 174 | — | normalize_route_base_url(L15), provider_owns_route(L53), provider_bound_base_url(L100), drop_stale_model_route(L118), should_clear_context_pin(L138), should_clear_context_pin_async(L153) (+1) | 6 |
| `hermes_cli/runtime_paths.py` | 13 | — | — | 1 |
| `hermes_cli/runtime_provider.py` | 1455 | PoolKey(L754-758), PoolChoice(L793-835), _OAuthRuntimeSpec(L976-984) | frozen_runtime_config(L48), deferred_token_mint(L67), load_config(L81), get_compatible_custom_providers(L86), normalize_extra_headers(L90), _loopback_hostname(L94) (+79) | 26 |
| `hermes_cli/runtime_provider_backends.py` | 293 | — | _rp(L18), _azure_entra_credentials(L26), _azure_foundry_api_key(L45), _resolve_azure_foundry_runtime(L65), _resolve_openrouter_runtime(L115), _resolve_bedrock_runtime(L216) (+2) | 9 |
| `hermes_cli/runtime_provider_custom.py` | 966 | LocalRuntimeUnavailableError(L783-794) | _rp(L24), _normalize_custom_provider_name(L30), _normalize_base_url_for_match(L34), _route_key(L38), _clean(L44), _key_env_secret(L48) (+54) | 13 |
| `hermes_cli/runtime_provider_missing_key.py` | 108 | — | _declared_key_env(L22), _declared_custom_key(L28), where_to_set_key(L49), named_profile_key_hint(L65), raise_if_declared_key_missing(L81) | 4 |
| `hermes_cli/runtime_readiness.py` | 106 | — | missing_credentials_suffix(L13), readiness_failure(L36), runtime_has_credentials(L47), check_runtime_readiness(L59) | 7 |
| `hermes_cli/runtime_state.py` | 331 | — | runtime_lock(L46), install_lock_paths(L61), _recover_plugin_publication(L66), recover_publication(L98), finish_publication(L134), lease_generation(L143) (+8) | 3 |
| `hermes_cli/sandbox_image_switch.py` | 142 | PendingSwitch(L28-31) | pending(L34), _image_pinned(L69), decide(L86), explain_lines(L106), offer_interactive(L118) | 4 |
| `hermes_cli/secret_prompt.py` | 139 | — | _collect_masked_input(L16), masked_secret_prompt(L47), _stream_is_tty(L64), _write(L71), _masked_secret_prompt_windows(L76), _posix_key_reader(L89) (+1) | 0 |
| `hermes_cli/secrets_cli.py` | 556 | — | _load_bw(L42), __getattr__(L48), register_cli(L65), _step(L96), _setup_binary(L101), _missing_noninteractive_flags(L117) (+13) | 6 |
| `hermes_cli/security_advisories.py` | 279 | Advisory(L29-43), AdvisoryHit(L82-87) | _installed_version(L90), detect_compromised(L104), get_acked_ids(L118), ack_advisory(L131), filter_unacked(L156), _term_supports_color(L162) (+8) | 2 |
| `hermes_cli/security_audit.py` | 320 | Component(L33-39), Vulnerability(L43-47), Finding(L51-53) | _discover_venv(L56), _match_pins(L84), _parse_requirements(L89), _parse_pyproject_pins(L97), _discover_plugins(L113), _extract_mcp_component(L142) (+11) | 3 |
| `hermes_cli/security_audit_startup.py` | 173 | — | _is_root(L21), _running_as_root(L30), _iter_sshd_config_lines(L37), _ssh_password_auth_enabled(L54), _in_container(L70), _path_is_mounted(L83) (+4) | 2 |
| `hermes_cli/send_cmd.py` | 310 | — | _fail(L19), _read_message_body(L27), _invalid_whatsapp_mentions(L55), _emit_result(L62), _list_targets(L86), _load_hermes_env(L149) (+2) | 12 |
| `hermes_cli/service_manager.py` | 773 | ServiceManager(L35-54), _HostServiceManager(L112-157), SystemdServiceManager(L160-170), LaunchdServiceManager(L173-181), WindowsServiceManager(L184-210), S6Error(L428-434) (+3) | validate_profile_name(L24), detect_service_manager(L57), _s6_running(L83), get_service_manager(L213), _profile_from_service(L236), _profile_dir_for_gateway_service(L241) (+9) | 4 |
| `hermes_cli/session_export.py` | 376 | — | normalize_export_format(L29), normalize_export_only(L37), render_sessions_export(L46), export_record_count(L83), iter_user_prompt_records(L91), _append_prompt_records(L111) (+20) | 4 |
| `hermes_cli/session_export_html.py` | 807 | — | _escape_html(L648), _format_timestamp(L655), _content_text(L664), _collapsible(L679), _generate_messages_html(L694), _sidebar_item_html(L731) (+4) | 1 |
| `hermes_cli/session_export_md.py` | 238 | — | _iso_timestamp(L25), _frontmatter_line(L33), _json_block(L41), _message_heading(L45), _session_id(L53), _segments(L57) (+12) | 2 |
| `hermes_cli/session_filters.py` | 128 | — | parse_duration_seconds(L24), parse_point_in_time(L34), format_epoch(L55), build_prune_filters(L96), describe_filters(L119) | 1 |
| `hermes_cli/session_listing.py` | 173 | — | show_subagent_sessions(L16), subagent_listing_scope(L33), parse_session_listing_parts(L52), query_session_listing(L76), format_gateway_session_listing(L135) | 5 |
| `hermes_cli/session_recap.py` | 180 | — | _coerce_text(L24), _tool_call_name_and_args(L40), _iter_assistant_tool_calls(L55), _count_visible_turns(L66), _latest_text(L72), _recent_window(L82) (+5) | 1 |
| `hermes_cli/session_recovery.py` | 55 | — | _resolved_output_path(L26), inspect_session_database(L31), recover_session_database(L38), write_recovery_report(L49) | 2 |
| `hermes_cli/session_reset_retirement.py` | 48 | — | retired_reset_policy(L17), reset_plugin_enabled(L36), format_notice(L43) | 1 |
| `hermes_cli/session_worktree.py` | 127 | — | create(L13), _frozen_cwd(L41), restore(L51), _remove_idle_clean_tui_worktree(L71), finish(L103) | 6 |
| `hermes_cli/sessions_adopt.py` | 154 | — | adoptable_sessions(L22), adopt_sessions(L60), _refusal(L90), _unreadable_store(L98), cmd_adopt(L112), add_adopt_parser(L147) | 10 |
| `hermes_cli/sessions_cmd.py` | 1559 | _RecoveryProgress(L269-286), _OptimizeProgress(L1118-1149) | get_hermes_home(L23), _sessions_dir(L28), _size_mb(L32), _size_delta_label(L36), _confirm_prompt(L42), _confirm_or_exit_code(L55) (+52) | 33 |
| `hermes_cli/sessions_cmd_browse.py` | 281 | _CursesBrowser(L69-220) | _session_status_tag(L11), _annotate_session_statuses(L16), _label(L29), _clip(L34), _msgs_str(L38), _match(L43) (+3) | 6 |
| `hermes_cli/sessions_cmd_journal_mode.py` | 44 | — | cmd_set_journal_mode(L15) | 4 |
| `hermes_cli/sessions_cmd_repair_profiles.py` | 112 | — | _group(L31), _print_report(L38), cmd_repair_profiles(L49) | 2 |
| `hermes_cli/sessions_discard.py` | 88 | — | _resume(L14), _confirm(L26), _discard(L36), add_discard_parser(L66), cmd_discard(L79) | 2 |
| `hermes_cli/sessions_owner.py` | 38 | — | live_owner(L16), owner_prune(L24), report_owner_failure(L35) | 3 |
| `hermes_cli/sessions_repair_profiles.py` | 589 | Store(L44-53), Finding(L57-72), _Session(L75-96), _EmptyStore(L99-114), RepairPlan(L165-433), _MoveBatch(L436-506) | _rekey_stale_receipt(L120), enumerate_stores(L131), _gateway_multiplexes(L142), live_gateway_homes(L153), _ledgered_lineages(L509), _parents_first(L533) (+4) | 11 |
| `hermes_cli/setup.py` | 774 | _SetupControlFlow(L127-129), _SetupCancelled(L132-133), _SetupGoBack(L136-141), _SetupNavigationState(L144-157) | print_header(L41), _info(L49), _sub_dict(L55), _current_reasoning_effort(L63), _set_reasoning_effort(L75), is_interactive_stdin(L79) (+30) | 27 |
| `hermes_cli/setup_agent_import.py` | 210 | ImportSource(L23-28) | detect_import_sources(L51), offer_agent_import(L62), _pick_sources(L90), _ensure_plugin(L102), _snapshot(L132), _run_import(L137) (+3) | 7 |
| `hermes_cli/setup_hidden_env.py` | 30 | — | is_setup_hidden_env(L26) | 0 |
| `hermes_cli/setup_migration.py` | 124 | — | _model_section_has_credentials(L14), _model_summary(L57), _cfg_summary(L68), _gateway_summary(L73), _tools_summary(L93), _get_section_config_summary(L108) (+1) | 4 |
| `hermes_cli/setup_platforms.py` | 326 | — | _is_valid_telegram_bot_token(L16), _profile_name_from_hermes_home(L20), _setup_telegram_auto_result(L25), declines_reconfigure(L38), save_prompted(L51), _save_allowlist(L68) (+11) | 6 |
| `hermes_cli/setup_quick.py` | 505 | — | _blank_slate_done(L18), _reload_config_into(L28), _run_nous_flow(L38), _run_portal_one_shot(L57), _imported_model_label(L88), _quick_setup_nous_portal(L105) (+12) | 14 |
| `hermes_cli/setup_summary.py` | 262 | — | _voice_provider_status(L51), _first_available_plugin_provider(L65), _vision_row(L88), _managed_or_provider_row(L98), _web_row(L107), _browser_row(L112) (+10) | 8 |
| `hermes_cli/setup_terminal.py` | 321 | — | _prompt_vercel_sandbox_settings(L17), _read_nearest_vercel_project(L61), _prompt_secret_env(L81), _existing_secret_keeps(L90), _ensure_sdk(L98), _report_binary(L115) (+9) | 10 |
| `hermes_cli/setup_tts.py` | 297 | — | _install_tts_extra(L14), _install_neutts_deps(L36), _install_kittentts_deps(L65), _xai_oauth_logged_in_for_setup(L71), _run_xai_oauth_login_from_setup(L81), _tts_api_key_step(L150) (+6) | 7 |
| `hermes_cli/shared_profile_warning.py` | 24 | — | shared_profile_warning(L10) | 2 |
| `hermes_cli/shared_session_attach.py` | 131 | — | _local_origin(L33), discover_attach_url(L46), configure_tui_attachment(L124) | 2 |
| `hermes_cli/sizefmt.py` | 20 | — | format_bytes(L7) | 0 |
| `hermes_cli/skills_config.py` | 153 | — | _normalize_skill_names(L12), get_disabled_skills(L28), save_disabled_skills(L43), _list_all_skills(L57), _get_categories(L66), _select_platform(L71) (+2) | 6 |
| `hermes_cli/skills_hub.py` | 1812 | — | _display_source(L44), _trust_cell(L49), _row(L55), _truncate(L60), _ident_col(L64), _table(L71) (+84) | 24 |
| `hermes_cli/skin_cmd.py` | 91 | — | _skins_dir(L20), _active_skin(L24), _use(L30), _skin_set(L36), _skin_list(L73), skin_command(L82) | 5 |
| `hermes_cli/skin_engine.py` | 558 | SkinConfig(L14-41) | _branding(L44), _wings(L53), _routed_home_key(L352), _profile_config(L357), _skins_dir(L365), _load_skin_from_yaml(L369) (+12) | 3 |
| `hermes_cli/slack_cli.py` | 148 | — | _build_full_manifest(L13), slack_manifest_command(L79) | 2 |
| `hermes_cli/slash_exec.py` | 204 | CommandContext(L27-32), CommandReply(L36-41) | _exec_version(L45), _exec_profile(L51), _exec_autoprune(L73), _exec_bundles(L79), _skill_commands(L99), _exec_help(L108) (+4) | 9 |
| `hermes_cli/source_build.py` | 381 | ProductBuildError(L191-196) | source_product_current(L11), source_build_env(L30), _npmrc_script_settings(L78), run_in_custody(L89), run_source_script(L102), _install_args(L107) (+12) | 19 |
| `hermes_cli/source_check.py` | 758 | _Checkout(L242-251) | _quiet(L30), source_git_env(L37), _guard_probe_run(L69), _git_run(L84), remote_git_run(L100), _git_stdout(L114) (+33) | 13 |
| `hermes_cli/source_completion.py` | 253 | — | complete_source_checkout(L34), _acquire_waiting(L93), _complete_locked(L113), _bootstrap_command(L183), main(L191) | 8 |
| `hermes_cli/source_releases.py` | 405 | SourceTarget(L43-65), _BuildMetadata(L274-282) | source_repository(L25), _resolve_channel(L68), resolve_source_target(L81), _probe(L99), _commit_is_local(L117), _head_containing(L126) (+12) | 5 |
| `hermes_cli/source_stamp.py` | 110 | — | write_source_stamp(L15), refresh_bootstrap_receipt(L77) | 1 |
| `hermes_cli/sqlite_runtime.py` | 94 | SQLiteRuntimeInfo(L34-46) | _version_tuple(L17), is_sqlite_wal_reset_vulnerable(L23), isolated_interpreter_env(L65), probe_sqlite_runtime(L75) | 0 |
| `hermes_cli/sqlite_safe_read.py` | 302 | UntrackableConnectionError(L38-40), LiveConnectionError(L43-44), _ReleaseOnClose(L95-113), _TrackingMixin(L139-154), TrackedConnection(L157-159) | _key(L47), _canonical_db_path(L55), track_connection(L67), _track_key(L74), untrack_connection(L83), _apply_releases(L89) (+9) | 0 |
| `hermes_cli/sqlite_util.py` | 113 | — | open_db(L18), transaction(L71), add_column_if_missing(L82), write_txn(L99) | 1 |
| `hermes_cli/ssh_workspace_fs.py` | 336 | SshWorkspaceFsError(L19-24), _SshFsConfig(L28-34), SshWorkspaceFs(L58-290) | _lock_for(L48), _endpoint(L53), get_ssh_workspace_fs(L293) | 2 |
| `hermes_cli/staged_uploads.py` | 225 | — | _safe_filename(L40), _prune_stale_uploads(L49), removed_on_failure(L68), resolve_upload_home(L78), ensure_profile_subdir(L98), publish_staged_upload(L127) (+4) | 3 |
| `hermes_cli/stale_modules.py` | 45 | — | drop_stale_root_modules(L32) | 0 |
| `hermes_cli/status.py` | 426 | — | check_mark(L27), _section(L31), _row(L37), _detail(L42), _kv(L47), _kv_flag(L52) (+25) | 23 |
| `hermes_cli/status_auth.py` | 213 | — | _format_iso_timestamp(L17), _qwen_expiry(L31), _oauth_block(L35), _render_api_keys(L92), _render_auth_providers(L105), _render_nous_gateway(L166) (+1) | 11 |
| `hermes_cli/status_bar_git.py` | 65 | — | _resolve_git_dir(L19), current_git_branch(L37) | 0 |
| `hermes_cli/status_report.py` | 128 | — | timestamp_or(L40), session_timestamps(L50), build_status_fields(L60), egress_status_lines(L107), status_lines(L115) | 2 |
| `hermes_cli/stderr_timestamp.py` | 205 | — | timestamp(L29), stamp_line(L34), _write_timestamped_line(L41), _open_log(L46), _copy_stderr_with_timestamps(L51), _copy_stdout_with_timestamps(L57) (+7) | 1 |
| `hermes_cli/stdio.py` | 120 | — | is_windows(L18), _flip_console_code_page_to_utf8(L23), _reconfigure_stream(L36), configure_windows_stdio(L47), _default_windows_editor(L85), _augment_path_with_known_tools(L93) | 0 |
| `hermes_cli/steward.py` | 236 | — | steward_update_message(L160), steward_uninstall_message(L168), read_install_stamp(L179), is_bundled_payload(L195), sealed_steward(L210), classify_install(L226) | 1 |
| `hermes_cli/stream_json.py` | 111 | StreamJsonEmitter(L37-111) | stream_json_requested(L18), _now_ms(L33) | 0 |
| `hermes_cli/subcommands/__init__.py` | 8 | — | — | 0 |
| `hermes_cli/subcommands/_shared.py` | 26 | — | add_accept_hooks_flag(L11), add_yes_flag(L19), add_json_flag(L24) | 0 |
| `hermes_cli/subcommands/acp.py` | 33 | — | build_acp_parser(L10) | 1 |
| `hermes_cli/subcommands/approvals.py` | 70 | — | build_approvals_parser(L11) | 1 |
| `hermes_cli/subcommands/auth.py` | 80 | — | build_auth_parser(L8) | 0 |
| `hermes_cli/subcommands/backup.py` | 35 | — | _non_negative_keep(L9), build_backup_parser(L16) | 0 |
| `hermes_cli/subcommands/browser.py` | 59 | — | build_browser_parser(L9) | 2 |
| `hermes_cli/subcommands/bundles.py` | 15 | — | build_bundles_parser(L6) | 1 |
| `hermes_cli/subcommands/checkpoints.py` | 15 | — | build_checkpoints_parser(L6) | 1 |
| `hermes_cli/subcommands/clipboard.py` | 28 | — | _cmd_clipboard(L8), build_clipboard_parser(L14) | 2 |
| `hermes_cli/subcommands/codex_runtime.py` | 55 | — | cmd_codex_runtime_migrate(L16), build_codex_runtime_parser(L31) | 2 |
| `hermes_cli/subcommands/completion.py` | 15 | — | build_completion_parser(L8) | 0 |
| `hermes_cli/subcommands/computer_use.py` | 205 | — | _exit_if_plugin_backend(L10), _cu_install(L29), _cu_status(L34), _cu_doctor(L76), _cu_perms_status(L85), _cu_perms_grant(L119) (+1) | 8 |
| `hermes_cli/subcommands/computer_use_screen.py` | 128 | — | _screen_status(L12), _screen_start(L39), _screen_stop(L50), _screen_install(L63), build_screen_parser(L105) | 1 |
| `hermes_cli/subcommands/config.py` | 44 | — | build_config_parser(L10) | 1 |
| `hermes_cli/subcommands/connectors.py` | 39 | — | build_connectors_parser(L6) | 1 |
| `hermes_cli/subcommands/console.py` | 14 | — | build_console_parser(L8) | 0 |
| `hermes_cli/subcommands/cron.py` | 259 | — | _flag(L11), _catch_up_flag(L15), _add_catch_up(L21), _add_wrap_response(L29), build_cron_parser(L43) | 1 |
| `hermes_cli/subcommands/curator.py` | 22 | — | build_curator_parser(L8) | 1 |
| `hermes_cli/subcommands/dashboard.py` | 175 | — | print_deprecation_notice(L28), _add_server_runtime_args(L37), _configure_serve_parser(L70), build_serve_parser(L84), _cmd_dashboard_password(L98), build_dashboard_parser(L105) | 1 |
| `hermes_cli/subcommands/debug.py` | 66 | — | build_debug_parser(L9) | 0 |
| `hermes_cli/subcommands/doctor.py` | 25 | — | build_doctor_parser(L8) | 0 |
| `hermes_cli/subcommands/dump.py` | 17 | — | build_dump_parser(L8) | 0 |
| `hermes_cli/subcommands/egress.py` | 28 | — | build_egress_parser(L6) | 1 |
| `hermes_cli/subcommands/fallback.py` | 31 | — | build_fallback_parser(L6) | 2 |
| `hermes_cli/subcommands/gateway.py` | 333 | _GatewayCommandParser(L24-41) | _flag(L44), _add_compat_platform_flag(L48), _add_system_flag(L57), build_gateway_parser(L61) | 3 |
| `hermes_cli/subcommands/gui.py` | 67 | — | build_gui_parser(L8) | 0 |
| `hermes_cli/subcommands/hooks.py` | 45 | — | build_hooks_parser(L8) | 0 |
| `hermes_cli/subcommands/import_cmd.py` | 28 | — | build_import_cmd_parser(L8) | 0 |
| `hermes_cli/subcommands/insights.py` | 18 | — | build_insights_parser(L8) | 0 |
| `hermes_cli/subcommands/journey.py` | 22 | — | build_journey_parser(L8) | 1 |
| `hermes_cli/subcommands/login.py` | 43 | — | build_login_parser(L8) | 0 |
| `hermes_cli/subcommands/logout.py` | 16 | — | build_logout_parser(L8) | 0 |
| `hermes_cli/subcommands/logs.py` | 52 | — | build_logs_parser(L9) | 0 |
| `hermes_cli/subcommands/mcp.py` | 69 | — | build_mcp_parser(L9) | 0 |
| `hermes_cli/subcommands/memory.py` | 33 | — | build_memory_parser(L10) | 1 |
| `hermes_cli/subcommands/migrate.py` | 76 | — | build_migrate_parser(L6), _add_agent_import_parsers(L47), _cmd_migrate_relay(L74) | 3 |
| `hermes_cli/subcommands/moa.py` | 19 | — | build_moa_parser(L6) | 1 |
| `hermes_cli/subcommands/model.py` | 36 | — | build_model_parser(L8) | 0 |
| `hermes_cli/subcommands/monitoring.py` | 21 | — | build_monitoring_parser(L8) | 0 |
| `hermes_cli/subcommands/pairing.py` | 29 | — | build_pairing_parser(L8) | 0 |
| `hermes_cli/subcommands/pause.py` | 60 | — | cmd_pause(L14), cmd_resume(L33), build_pause_parser(L44) | 1 |
| `hermes_cli/subcommands/peer.py` | 544 | — | _peer_key_env(L41), _load_peers(L45), _save_peers(L53), _peer_secret(L61), _request(L74), _base_url(L108) (+20) | 7 |
| `hermes_cli/subcommands/pets.py` | 21 | — | build_pets_parser(L8) | 1 |
| `hermes_cli/subcommands/plugins.py` | 223 | — | build_plugins_parser(L10) | 1 |
| `hermes_cli/subcommands/profile.py` | 175 | — | build_profile_parser(L8) | 0 |
| `hermes_cli/subcommands/prompt_size.py` | 21 | — | build_prompt_size_parser(L10) | 1 |
| `hermes_cli/subcommands/secrets.py` | 40 | — | build_secrets_parser(L6) | 1 |
| `hermes_cli/subcommands/security.py` | 35 | — | build_security_parser(L10) | 1 |
| `hermes_cli/subcommands/sessions.py` | 361 | — | _flag(L11), cmd_sessions_lazy(L15), _add_rename_and_discard(L22), _add_refresh_prompts(L33), _add_browse(L49), build_sessions_parser(L57) | 4 |
| `hermes_cli/subcommands/setup.py` | 38 | — | build_setup_parser(L8) | 0 |
| `hermes_cli/subcommands/skills.py` | 177 | — | _flag(L10), build_skills_parser(L20) | 1 |
| `hermes_cli/subcommands/skin.py` | 27 | — | build_skin_parser(L8) | 0 |
| `hermes_cli/subcommands/slack.py` | 54 | — | build_slack_parser(L8) | 0 |
| `hermes_cli/subcommands/status.py` | 18 | — | build_status_parser(L8) | 0 |
| `hermes_cli/subcommands/tools.py` | 50 | — | build_tools_parser(L8) | 0 |
| `hermes_cli/subcommands/uninstall.py` | 39 | — | build_uninstall_parser(L11) | 1 |
| `hermes_cli/subcommands/update.py` | 120 | — | build_update_parser(L8) | 1 |
| `hermes_cli/subcommands/usage.py` | 87 | — | usage_snapshot_document(L15), _usage_failure(L38), cmd_usage(L52), build_usage_parser(L75) | 3 |
| `hermes_cli/subcommands/vault.py` | 21 | — | build_vault_parser(L6) | 1 |
| `hermes_cli/subcommands/verify.py` | 50 | — | build_verify_parser(L19) | 1 |
| `hermes_cli/subcommands/webapp.py` | 27 | — | build_webapp_parser(L8) | 0 |
| `hermes_cli/subcommands/webhook.py` | 74 | — | build_webhook_parser(L8) | 0 |
| `hermes_cli/subcommands/whatsapp.py` | 26 | — | build_whatsapp_parser(L8), build_whatsapp_cloud_parser(L18) | 0 |
| `hermes_cli/subcommands/worktree.py` | 60 | — | build_worktree_parser(L6) | 1 |
| `hermes_cli/suggestions_cmd.py` | 115 | — | _fmt_pending(L15), _resolve_origin(L30), _accept(L42), _dismiss(L59), _catalog(L67), _clear(L81) (+1) | 4 |
| `hermes_cli/telegram_managed_bot.py` | 188 | TelegramPairing(L27-34), TelegramBotSetupResult(L38-42) | _api_url(L45), is_valid_telegram_bot_token(L50), _parse_owner_user_id(L55), render_qr_terminal(L63), print_qr_code(L78), create_pairing(L88) (+3) | 1 |
| `hermes_cli/terminal_breadcrumbs.py` | 126 | — | _breadcrumbs_dir(L27), _sanitize(L32), get_terminal_id(L37), is_enabled(L54), write_breadcrumb(L64), read_breadcrumb(L84) (+1) | 4 |
| `hermes_cli/terminal_notify.py` | 231 | — | write_tty(L47), osc9(L62), program_status_sequence(L67), program_status_clear_sequence(L86), claim_osc7577_token(L94), restore_osc7577_token(L105) (+10) | 0 |
| `hermes_cli/termination_guard.py` | 56 | — | _exit_on_signal(L33), unwind_on_termination(L38) | 0 |
| `hermes_cli/timefmt.py` | 58 | — | coerce_epoch(L22), relative_time(L43) | 0 |
| `hermes_cli/timeouts.py` | 48 | — | _coerce_timeout(L4), _configured_timeout(L12), get_provider_request_timeout(L33), get_provider_stale_timeout(L38), _get_model_config(L43) | 1 |
| `hermes_cli/tips.py` | 78 | — | _catalog_keys(L27), reset_tips_cache(L50), tip_keys(L56), composer_placeholder_keys(L61), get_random_tip(L66), get_random_composer_placeholder(L72) | 1 |
| `hermes_cli/tool_availability_notices.py` | 82 | — | filter_to_enabled_toolsets(L24), current_terminal_backend(L52), _terminal_line(L58), tool_availability_warning_lines(L64) | 1 |
| `hermes_cli/tools_config.py` | 792 | — | _pip_install(L44), install_cua_driver(L56), gui_toolset_label(L69), _toolset_configuration_platform(L84), _get_effective_configurable_toolsets(L91), _checklist_toolset_keys(L109) (+35) | 23 |
| `hermes_cli/tools_config_cua.py` | 270 | — | _run_text(L17), _fail(L24), _print_output_tail(L31), _post_setup_no_window_flags(L36), _cua_driver_cmd(L48), _cua_version_summary(L52) (+11) | 7 |
| `hermes_cli/tools_config_mcp.py` | 315 | — | _mcp_match_filter(L15), _mcp_preselected(L27), _apply_mcp_checklist(L36), _configure_mcp_tools_interactive(L70), _apply_toolset_change(L175), _apply_mcp_change(L185) (+3) | 12 |
| `hermes_cli/tools_config_post_setup.py` | 357 | — | _info_lines(L23), _ensure_browser_use_cli(L29), _post_setup_lightpanda(L41), _post_setup_chromium(L56), _python_hook(L89), _post_setup_python(L114) (+12) | 14 |
| `hermes_cli/tools_config_providers.py` | 1104 | — | _plugin_registry(L28), _plugin_provider_rows(L40), _plugin_rows_for(L97), web_provider_capabilities(L108), _computer_use_provider_rows(L134), _visible_providers(L143) (+37) | 19 |
| `hermes_cli/toolset_scope.py` | 13 | — | toolset_allowed_for_platform(L10) | 0 |
| `hermes_cli/toolset_validation.py` | 180 | — | parse_platform_toolsets_value(L13), _platform_default_toolset(L34), _bundled_platform_names(L40), is_known_platform_bundle(L46), _platform_default_is_valid(L66), saved_toolset_resolver(L81) (+1) | 7 |
| `hermes_cli/tui_worktree_resume.py` | 132 | — | _record_path(L29), _key(L34), _read(L38), record_tui_worktree(L44), _recorded_tree_for(L63), _branch_exists(L85) (+1) | 5 |
| `hermes_cli/turn_exit.py` | 59 | — | turn_exit_code(L16), credential_failure_flags(L45) | 2 |
| `hermes_cli/ui_preferences.py` | 233 | PreferencesError(L53-54), PreferencesBusy(L57-59) | store_path(L62), _sanitize(L77), _read(L86), read_preferences(L113), _validate(L119), _owner_file(L127) (+6) | 2 |
| `hermes_cli/uninstall.py` | 1308 | _UninstallArgs(L1253-1262) | _logger(L16), _print_box(L25), _prompt(L32), _cancelled(L42), _confirm_yes(L47), _remove_each(L55) (+42) | 14 |
| `hermes_cli/update_abort_recovery.py` | 286 | — | _serve_unit_recovery_available(L17), _surviving_pre_update_serve_runtimes(L22), _numeric(L80), _qualified_serve_skips(L84), _run_fresh_recovery_process(L97), _parse_serve_units(L144) (+4) | 5 |
| `hermes_cli/update_backend_notice.py` | 163 | — | _serves_this_home(L28), _describe(L52), plan_command(L67), old_backend_notice(L74), _sibling_profiles(L102), update_saw_old_backend(L112) (+2) | 13 |
| `hermes_cli/update_channel.py` | 486 | — | published_canary_timestamp(L83), published_release_version(L91), is_canary_tag(L99), canary_timestamp(L106), is_commit_tag(L112), commit_timestamp(L119) (+23) | 10 |
| `hermes_cli/update_cmd.py` | 1978 | _CheckoutPlan(L1305-1318), _UpdateOptions(L1492-1502) | get_default_hermes_root(L126), _ensure_uv_for_termux(L131), _ensure_venv_pip(L136), _pip_install_prefix(L141), _refuse_update_for_contended_shims(L146), _shim_quarantine_error_type(L151) (+60) | 33 |
| `hermes_cli/update_cmd_check.py` | 333 | — | _git(L19), _uc(L32), clear_git_debris(L38), report_pack_tidy(L56), _refuses(L68), channel_compare_branch(L95) (+11) | 14 |
| `hermes_cli/update_cmd_commit.py` | 705 | — | _owns_live_checkout(L54), _obligation_paths(L60), _read_or_none(L68), load_post_move_modules(L108), past_commit_point(L119), arm_commit_obligations(L124) (+31) | 11 |
| `hermes_cli/update_cmd_common.py` | 38 | — | _record_stop(L11), _best_effort(L29) | 0 |
| `hermes_cli/update_cmd_config.py` | 302 | — | _reload_config_modules(L15), _run_config_check_fresh(L21), _run_migrate_config_fresh(L26), _migrate_sibling_profile_configs(L31), _restore_snapshot_safety_nets(L82), _ask_configure_new_options(L145) (+2) | 7 |
| `hermes_cli/update_cmd_drain_report.py` | 175 | — | _fmt_elapsed(L21), _cron_job_name(L29), describe_active_work_unit(L48), read_active_work(L75), _tui_command(L87), format_drain_report(L95) (+4) | 4 |
| `hermes_cli/update_cmd_fleet.py` | 1931 | _GatewayRestartOutcome(L1521-1571) | _write_gateway_update_exit_code(L42), _fleet_restart_pending_marker_path(L56), _write_fleet_restart_pending_marker(L67), _current_profile_name(L88), _clear_fleet_restart_pending_marker(L97), _fleet_restart_obligation_armed(L105) (+55) | 22 |
| `hermes_cli/update_cmd_fleet_checkout.py` | 49 | — | checkout_contains(L19) | 4 |
| `hermes_cli/update_cmd_fleet_gatewayless.py` | 49 | — | runtime_outside_gateway_evidence(L16), host_owes_no_gateway_restart(L31) | 5 |
| `hermes_cli/update_cmd_fleet_unit_budget.py` | 149 | — | _unit_stop_start_budgets(L18), systemd_restart_timeout(L47), unit_job_budget(L64), unit_job_state(L73), _settled(L86), run_unit_job(L90) (+1) | 2 |
| `hermes_cli/update_cmd_fleet_verify.py` | 507 | — | _print_legacy_units_warning(L26), _collect_fleet_snapshot(L47), _fleet_row_identity_pending(L79), _restarted_units_gone(L90), _live_gateway_pids_from_fleet(L114), _gateway_unit_runs_one_of(L132) (+8) | 13 |
| `hermes_cli/update_cmd_force_stop.py` | 250 | — | _checkpoint_homes(L44), _kill_scope(L61), _sweep_one(L74), _sweep_left_behind(L91), _live_work(L113), _ask_force_stop(L127) (+7) | 11 |
| `hermes_cli/update_cmd_git.py` | 753 | UpstreamTargetBroken(L370-375) | _git_ok(L35), _git_run(L40), _git_stdout(L61), _prune_orphan_rescue_refs(L71), _park_detached_head(L112), _branch_head_label(L150) (+29) | 11 |
| `hermes_cli/update_cmd_maint.py` | 1283 | — | _prepare_updated_checkout(L26), _sqlite_partial_completion_lines(L46), _load_updates_cfg(L59), _purge_stale_hermes_modules(L67), _reload_updated_runtime_modules(L73), _print_curator_first_run_notice(L80) (+42) | 41 |
| `hermes_cli/update_cmd_pause_gate.py` | 72 | — | _checkout_move(L13), _moves_for(L55), _settle_checkout_move(L60) | 1 |
| `hermes_cli/update_cmd_posix_pause.py` | 807 | PauseRefused(L66-67), StopUnsettled(L70-72) | _empty_token(L75), arm_pause(L80), gateways_paused(L106), _unit_cgroup(L113), _pid_cgroup(L122), _inside(L134) (+38) | 14 |
| `hermes_cli/update_cmd_stale_survivors.py` | 162 | — | _expected_exec_start(L29), stale_system_unit_home(L37), _stale_own_system_unit_home(L58), warn_stale_system_unit_left_running(L77), _in_left_running_unit(L89), stale_fleet_survivor_pids(L102) (+1) | 5 |
| `hermes_cli/update_cmd_stash.py` | 868 | _LocalChanges(L139-149) | _git_quiet(L39), _intent_to_add_paths(L49), _git_paths_z(L65), _reset_hard(L77), _print_nonempty(L83), _print_first_line(L88) (+35) | 5 |
| `hermes_cli/update_cmd_validation.py` | 88 | — | _critical_module_import_failures(L13), _probe_failure(L75), _validate_critical_modules_import(L80) | 3 |
| `hermes_cli/update_cmd_windows.py` | 1692 | ServicePauseFailed(L808-815) | _try_call(L26), _abort_on_error(L36), _planned_stop_marker_path(L44), _planned_stop_markers(L48), _write_update_planned_stop_marker(L58), _wait_for_windows_update_gateway_exit(L74) (+60) | 19 |
| `hermes_cli/update_cmd_zip.py` | 655 | — | _remove_path(L55), _atomic_replace_dir(L67), _stage_replacement(L82), _copy_file_exclusive(L123), _discard_staged(L149), _hardlink_backup(L159) (+19) | 7 |
| `hermes_cli/update_completion.py` | 629 | _ForwardedOutput(L514-524) | _write_json(L20), _exit_status(L26), _write_bootstrap_result(L30), _bind_and_resume(L39), run_completion(L64), _resume_receipt(L172) (+15) | 16 |
| `hermes_cli/update_contract.py` | 164 | UpdateRefusal(L31-36) | is_commit_build(L24), _refusal(L39), _steward_refusal(L61), evaluate_update_admission(L82), record_refusal_receipt(L149) | 5 |
| `hermes_cli/update_custody.py` | 846 | CustodyRefused(L85-98) | _refuse(L112), _past_commit(L129), refusal_notice(L142), git_subcommand(L153), is_local_mutator(L164), git_argv(L168) (+18) | 4 |
| `hermes_cli/update_downgrade_guard.py` | 182 | — | _updater_git(L30), defines_runtime(L43), local_presence(L49), target_predates_runtime(L70), _has_ledger_rows(L100), _pre_runtime_snapshot(L110) (+4) | 7 |
| `hermes_cli/update_finish.py` | 201 | — | finish_update(L9), _restore_plan(L71), main(L84) | 15 |
| `hermes_cli/update_fleet_scope.py` | 312 | — | _resolved(L31), update_scope_homes(L38), home_in_update_scope(L58), _ledger_gateway_home(L68), gateway_pid_home(L80), gateway_pid_in_update_scope(L92) (+15) | 8 |
| `hermes_cli/update_handoff.py` | 153 | — | is_post_swap_child(L28), write_handoff(L32), read_handoff(L43), post_swap_python(L50), post_swap_command(L69), post_swap_child_env(L80) (+3) | 5 |
| `hermes_cli/update_host_obligation.py` | 480 | — | host_obligation_path(L51), _owed_path(L68), _write_record(L75), read_host_obligation(L80), _read_record(L85), host_obligation_present(L95) (+20) | 4 |
| `hermes_cli/update_inventory.py` | 649 | RuntimeRecord(L21-32), UpdatePlan(L36-60) | _detect_supervisor_for_pid(L63), _restart_mechanism(L107), describe_restart_mechanism(L118), _runtime(L125), _probe(L138), _collect_install_shape(L146) (+15) | 12 |
| `hermes_cli/update_launch_files.py` | 121 | — | refresh_launch_files(L27), _owned_by_this_checkout(L58), _refresh_systemd_system_unit(L75), _refreshers(L92), _refresh_systemd_user_unit(L104), _refresh_unloaded_launchd_plist(L110) (+1) | 7 |
| `hermes_cli/update_lock.py` | 1725 | _World(L311-319), UpdateHolder(L576-586), _Marker(L599-642), MarkerBusy(L782-783), UpdateLock(L1544-1712) | update_marker_path(L91), _default_install_root(L107), _git_common_dir(L111), checkout_lock_path(L136), _pid_alive(L142), _windows_kernel32(L158) (+65) | 4 |
| `hermes_cli/update_owning_install.py` | 77 | — | owning_install_root(L21), _pm_environment_owner(L43), retarget_to_owning_install(L65) | 1 |
| `hermes_cli/update_pause_record.py` | 1083 | RecordConflict(L97-98), RecordBusy(L101-102), RetiredUnknown(L105-106), RecordUnknown(L109-110) | install_root(L61), _install_key(L65), record_path(L69), identity(L74), identity_is_live(L86), _mutex(L114) (+64) | 13 |
| `hermes_cli/update_proxy_env.py` | 80 | — | restore_user_proxy_env(L29), prefer_dotenv_proxy_env(L48) | 2 |
| `hermes_cli/update_receipt.py` | 1384 | UpdateReceipt(L144-226) | update_receipt_scope(L70), adopt_terminal_receipt(L81), committed_success(L88), current_correlation_id(L98), _utc_now_iso(L110), _code_identity(L114) (+54) | 12 |
| `hermes_cli/update_restart_recovery.py` | 505 | — | _run_quiet(L75), _stdout(L86), _succeeded(L90), _launch_profile(L94), _child_environment(L106), _run_profile_restart(L139) (+19) | 5 |
| `hermes_cli/update_serve_obligations.py` | 158 | — | defer_manual_serve(L17), _defer_identified(L26), _write_reminder(L53), is_unit_serve_row(L72), is_reminder_row(L78), defer_unit_serve(L84) (+2) | 4 |
| `hermes_cli/update_serve_resume.py` | 59 | — | main(L9) | 3 |
| `hermes_cli/update_stage.py` | 139 | — | _process_home(L36), status_file(L44), _status_from_marker(L52), publish_stage(L72), _ui_present_in_log(L93), ensure_panel(L106) | 1 |
| `hermes_cli/update_windows_acl.py` | 45 | — | repair_windows_home_acl(L9) | 2 |
| `hermes_cli/url_utils.py` | 18 | — | format_url_host(L4) | 0 |
| `hermes_cli/urllib_security.py` | 166 | NoRedirectHandler(L38-43), SafeCredentialRedirectHandler(L46-65), _CrossOriginRequestSanitizer(L68-86) | url_origin(L21), _strip_headers(L31), _resolved_https_context(L89), _secure_opener_from_installed_policy(L102), open_credentialed_url(L136) | 1 |
| `hermes_cli/vault.py` | 295 | — | _console(L23), _cmd_add(L29), _cmd_list(L113), _cmd_sources(L142), _cmd_rm(L176), _cmd_key(L186) (+4) | 7 |
| `hermes_cli/venv_sync.py` | 820 | — | _project_root(L19), _is_sealed(L23), check_runtime(L52), publish_launchers(L69), sync(L103), collect_superseded_generations(L134) (+25) | 17 |
| `hermes_cli/vercel_auth.py` | 58 | VercelAuthStatus(L13-16) | describe_vercel_auth(L19) | 0 |
| `hermes_cli/verify_cmd.py` | 138 | — | run_verify_command(L11), _merge_project_facts_commands(L64), _record_evidence(L83), _readiness_status(L108), _print_human_report(L112) | 3 |
| `hermes_cli/version_info.py` | 387 | VersionInfo(L27-45) | _derived_version(L48), _git_unusable(L62), _run_git(L69), _resolve_repo_dir(L83), _parse_nonnegative(L98), _calver_release_version(L106) (+10) | 6 |
| `hermes_cli/voice.py` | 681 | — | voice_record_key_from_config(L43), normalize_voice_record_key_for_prompt_toolkit(L57), pt_key_to_sequence(L92), format_voice_record_key_for_status(L99), _debug(L118), _beeps_enabled(L127) (+21) | 8 |
| `hermes_cli/web_asset_mime_types.py` | 45 | — | normalize_web_asset_mime_types(L36) | 0 |
| `hermes_cli/web_build_limits.py` | 140 | — | _cgroup_memory_limit_mb(L39), _available_cores(L66), _bounded_threads(L73), _bounded_heap_mb(L78), _env_flag(L86), web_build_limits(L90) (+2) | 0 |
| `hermes_cli/web_deps.py` | 111 | LateState(L41-111) | _server(L19), late(L30) | 0 |
| `hermes_cli/web_git.py` | 860 | — | _run(L40), _git_in(L57), _git(L64), _git_write(L78), _git_out(L90), _git_line(L96) (+56) | 3 |
| `hermes_cli/web_host_terminal.py` | 164 | — | request_allowed(L13), shell_command(L26), shell_spec(L39), safe_cwd(L69), terminal_lc_ctype(L82), resolve_argv(L100) (+1) | 12 |
| `hermes_cli/web_host_terminal_sessions.py` | 589 | TerminalDenied(L49-50), TerminalExpired(L53-54), TerminalExited(L57-58), HostOwner(L71-93), HostTerminalRegistry(L114-237), _InputQueue(L337-369) | _home_live(L61), _request_identity(L96), _request_home(L105), _exited(L240), get_host_terminals(L246), host_terminal_lifespan(L254) (+12) | 6 |
| `hermes_cli/web_host_terminal_ssh.py` | 98 | SshOwner(L27-44) | _entry(L18), _profile(L22), warm_tunnel(L47), prepare_shell(L57), serve_ssh_terminal(L75) | 8 |
| `hermes_cli/web_models.py` | 612 | ConfigUpdate(L11-13), EnvVarUpdate(L15-24), EnvVarDelete(L26-28), EnvVarReveal(L30-31), MemoryProviderConfigUpdate(L33-34), MemoryProviderSetupRequest(L36-37) (+93) | — | 0 |
| `hermes_cli/web_read_coalescing.py` | 66 | — | _freeze(L12), coalesced_read(L22) | 1 |
| `hermes_cli/web_routers/__init__.py` | 6 | — | — | 0 |
| `hermes_cli/web_routers/_common.py` | 255 | — | client_error(L29), config_write_scope(L36), scoped_to_thread(L44), config_scoped_to_thread(L54), destructive_profile(L65), config_refusal_http(L91) (+8) | 8 |
| `hermes_cli/web_routers/actions.py` | 540 | — | _server_path(L44), _finish_action(L69), _record_completed_action(L76), _tail_lines(L88), _durable_completed_update_action_id(L125), _latest_spawned_update_action_id(L142) (+15) | 15 |
| `hermes_cli/web_routers/analytics.py` | 339 | — | get_config_raw(L34), update_config_raw(L57), _get_usage_analytics(L80), get_usage_analytics(L116), _has_usage(L134), _fold_session_only_rows(L138) (+5) | 10 |
| `hermes_cli/web_routers/audio.py` | 791 | _SyncSentencePCMStreamer(L398-416) | _unlink_quietly(L60), _run_config_scoped(L67), _audio_extension_for_mime(L84), transcribe_audio_upload(L90), get_client_voice_config(L153), get_voice_live_status(L184) (+12) | 19 |
| `hermes_cli/web_routers/backend_migration.py` | 684 | ApplyBody(L81-93), UnknownProfile(L105-106), Target(L110-136), _Answered(L285-292), _Detached(L372-383), Launch(L515-524) | _authorized(L56), _host(L96), _resolve(L139), _target(L154), _unknown_profile(L158), _off_loop(L163) (+30) | 11 |
| `hermes_cli/web_routers/chat_workspaces.py` | 77 | — | resolve_chat_cwd(L26), _collect_workspaces(L41), get_chat_workspaces(L73) | 4 |
| `hermes_cli/web_routers/chat_ws.py` | 796 | _ConsoleSender(L161-219) | _get_event_state(L40), _unlink_active_session_file(L54), _discard_active_session_file(L63), _broadcast_event(L76), _channel_or_close_code(L89), _read_active_session_file(L95) (+16) | 14 |
| `hermes_cli/web_routers/chat_ws_errors.py` | 48 | — | _node_missing(L28), chat_start_failure_message(L33), _sentence(L44) | 1 |
| `hermes_cli/web_routers/config_env.py` | 1236 | — | _env_write_errors(L64), get_config(L83), get_defaults(L97), get_schema(L102), get_egress_status(L115), _drop_carried_route_state(L123) (+39) | 22 |
| `hermes_cli/web_routers/cron.py` | 1035 | — | _job_not_found(L51), _cron_list_form_field(L66), _normalize_dashboard_cron_updates(L82), _job_owner_profile(L121), _job_profile(L140), _found(L150) (+44) | 15 |
| `hermes_cli/web_routers/dashboard_ui.py` | 449 | — | _set_dashboard_key(L43), get_dashboard_themes(L54), set_dashboard_theme(L74), get_dashboard_font(L93), set_dashboard_font(L103), get_dashboard_plugins(L112) (+20) | 12 |
| `hermes_cli/web_routers/delegation.py` | 276 | — | _bad_request(L37), _managed_install(L41), _mapping(L48), _section(L53), _registered_backends(L61), _redacted_options(L72) (+9) | 11 |
| `hermes_cli/web_routers/desktop_plugins.py` | 135 | — | _inside_root(L45), _list(L60), _read(L71), _root_reconciled(L106), desktop_plugins_root_route(L116), reconcile_desktop_plugins(L121) (+2) | 4 |
| `hermes_cli/web_routers/display.py` | 264 | — | _should_evict(L47), _consume_display_ticket(L62), display_ws(L77), _signed_out(L97), _open_rfb(L113), _bridge(L141) | 7 |
| `hermes_cli/web_routers/files.py` | 1614 | — | _is_sensitive_filename(L124), _is_sensitive_path(L135), _local_stores(L150), _is_home_only_store(L158), _is_local_sensitive_path(L163), _scan_entry_realpath(L182) (+68) | 23 |
| `hermes_cli/web_routers/gateway_connections.py` | 101 | — | _call(L27), _answer(L37), list_connections(L42), _dial(L46), save_connection(L52), remove_connection(L64) (+4) | 5 |
| `hermes_cli/web_routers/gateway_connections_reach.py` | 145 | — | http_error(L41), _call(L51), _ssh_entry(L61), oauth_status(L74), oauth_start(L79), oauth_complete(L92) (+6) | 1 |
| `hermes_cli/web_routers/git.py` | 220 | — | _git_op(L37), _git_path(L46), git_status_route(L51), _probe_gh_auth(L64), _clear_gh_auth_probe_task(L76), gh_auth_status_route(L84) (+19) | 5 |
| `hermes_cli/web_routers/local_models.py` | 1071 | RuntimeInstallBody(L66-67), ModelDownloadBody(L70-71), JobIdBody(L74-75), QuickstartBody(L78-79), ServerActionBody(L82-83), ModelEjectBody(L86-87) (+3) | _human_gb(L103), _k_label(L107), _http_error(L112), _quiet(L120), _job(L134), _rate_and_eta(L147) (+59) | 10 |
| `hermes_cli/web_routers/mcp.py` | 390 | — | _profile_secret_scope(L37), _secret_scoped(L46), _gc_mcp_oauth_flows(L53), _mcp_oauth_callback_url(L61), list_mcp_servers(L77), add_mcp_server(L95) (+11) | 9 |
| `hermes_cli/web_routers/memory_providers.py` | 571 | — | _unknown_provider(L47), _value_errors_as_http(L52), _coerce_field_value(L71), _read_json_dict(L106), _flat_json_path(L118), _read_flat_json(L122) (+30) | 12 |
| `hermes_cli/web_routers/messaging.py` | 1389 | — | _env_value_rules(L101), _validate_messaging_env_value(L120), _messaging_env_info(L132), _catalog_lookup(L148), _require_platform(L152), _platform_enablement(L159) (+54) | 29 |
| `hermes_cli/web_routers/messaging_relay.py` | 63 | — | _ask_gateway(L20), _call(L40), get_relay_links(L45), request_relay_link(L51), get_relay_link_state(L57), unlink_relay_account(L62) | 3 |
| `hermes_cli/web_routers/models.py` | 452 | — | _main_model_fields(L46), _load_config_scoped(L53), _context_length_with_endpoint_key(L66), _bounded_context_length_probe(L82), get_model_info(L115), get_model_options(L163) (+8) | 16 |
| `hermes_cli/web_routers/oauth.py` | 1005 | — | _http_response_error_detail(L52), _codex_device_code_start_error(L70), _device_session_started(L90), _httpx_call(L104), _codex_cancelled(L124), _codex_client(L131) (+36) | 15 |
| `hermes_cli/web_routers/oauth_pkce.py` | 325 | — | _http_url(L59), account_card_extras(L65), pkce_login_profile(L89), start(L98), close(L127), _outcome(L135) (+8) | 7 |
| `hermes_cli/web_routers/ops.py` | 875 | — | _spawn_action(L53), _pairing_store(L66), list_pairing(L85), approve_pairing(L92), revoke_pairing(L121), clear_pending_pairing(L132) (+33) | 16 |
| `hermes_cli/web_routers/peer.py` | 360 | — | _route(L99), _parse(L109), _upstream(L124), _gateway_client(L142), _refusal(L157), _unreachable(L161) (+8) | 6 |
| `hermes_cli/web_routers/profiles.py` | 1105 | — | _warn_profile_read_error(L63), _profile_to_dict(L84), _profile_setup_command(L105), _profile_errors(L117), _read_off_loop(L138), _best_effort(L146) (+46) | 19 |
| `hermes_cli/web_routers/sessions.py` | 1065 | — | _read_session_import_body(L62), _prune_sessions(L83), _csv(L136), _is_active(L141), _profile_store(L148), _media_root(L157) (+31) | 28 |
| `hermes_cli/web_routers/shared_metrics.py` | 48 | ConsentAnswer(L21-23) | _read_consent(L26), get_shared_metrics_consent(L35), put_shared_metrics_consent(L40) | 3 |
| `hermes_cli/web_routers/skills.py` | 500 | — | _hub_sources(L44), _resolve_hub_skill(L52), _flag(L68), _skill_meta_to_payload(L76), _clear_skills_prompt_cache(L83), install_skill_hub(L97) (+16) | 16 |
| `hermes_cli/web_routers/status.py` | 1067 | — | _safe_call(L80), _fresh_count(L88), _count_status_active_sessions(L95), _status_active_sessions(L132), get_ssh_ownership(L146), get_health(L156) (+40) | 34 |
| `hermes_cli/web_routers/status_public.py` | 23 | — | redact_status_for_unverified(L14) | 1 |
| `hermes_cli/web_routers/tools.py` | 715 | — | _env_value(L32), _terminal_cfg_value(L42), _terminal_backend_rows(L50), _probe_docker_backend(L57), _probe_ssh_backend(L85), _probe_modal_backend(L97) (+22) | 18 |
| `hermes_cli/web_routers/transfer.py` | 180 | — | _backups(L41), _bounded_json(L46), _upload_path(L68), _read_chunk(L74), read_dashboard_backup_chunk(L84), _upload_lock(L99) (+4) | 2 |
| `hermes_cli/web_routers/ui_preferences.py` | 45 | PreferencesPatch(L22-27) | get_ui_preferences(L31), patch_ui_preferences(L39) | 1 |
| `hermes_cli/web_routers/uploads.py` | 55 | — | upload_chat_file(L23) | 2 |
| `hermes_cli/web_routers/webapp.py` | 406 | — | _require_private_webapp(L36), host_terminal_ws(L42), _mint_handoff_ticket(L63), mint_launch_ticket(L81), mint_printed_launch_ticket(L86), _loopback_peer_uid(L93) (+10) | 12 |
| `hermes_cli/web_routers/webapp_access.py` | 260 | StartBody(L110-112) | _start_in_flight(L49), _reported(L62), _restart_settled(L67), _drop(L79), _drop_followed(L88), owner_on_this_machine(L95) (+9) | 4 |
| `hermes_cli/web_routers/webapp_relay_proxy.py` | 386 | — | relay_client(L72), _available(L90), _resolve(L96), _target(L102), _signed_in(L121), _without_dot_segments(L132) (+11) | 7 |
| `hermes_cli/web_server.py` | 1603 | DashboardHealth(L512-556), _LocalOriginCORSMiddleware(L585-587) | _gateway_owns_cron(L85), _start_desktop_cron_ticker(L95), _app_state_default(L191), _get_chat_argv_lock(L205), _get_pty_active_session_files(L209), _apply_ssh_session_token(L236) (+31) | 63 |
| `hermes_cli/web_server_app.py` | 256 | — | _unlink_pty_markers(L15), standalone_lifespan(L29), http_lifespan(L214), app_lifespan(L253) | 17 |
| `hermes_cli/web_server_boundary.py` | 313 | DashboardAuthRefusal(L29-50) | _dashboard_public_hosts(L53), public_url_hosts(L64), _host_header_hostname(L74), _is_accepted_host(L108), should_require_auth(L137), public_hosts_engage_gate(L147) (+9) | 2 |
| `hermes_cli/web_server_chat.py` | 683 | — | _close_stalled_pty_input(L55), _legacy_pump(L64), _ws_client_reason(L138), _ws_client_is_allowed(L146), _ws_host_origin_reason(L151), _ws_host_origin_is_allowed(L159) (+19) | 20 |
| `hermes_cli/web_server_config.py` | 978 | — | _memory_provider_options(L34), _timezone_options(L54), _select(L63), _infer_type(L237), _build_schema_from_config(L242), _config_schema_with_virtual_fields(L264) (+26) | 27 |
| `hermes_cli/web_server_cron.py` | 595 | — | _cron_optional_text(L20), _cron_string_list(L29), _keep_zero_tool_allowlist(L41), _normalize_dashboard_cron_script(L55), _validate_dashboard_cron_effective_job(L74), _validate_dashboard_cron_security(L86) (+25) | 18 |
| `hermes_cli/web_server_dashboard.py` | 1420 | _PluginNameOwners(L661-684), PluginApiWebSocketGate(L1086-1123), _PluginApiHotMount(L1319-1340) | _normalise_prefix(L36), _layer_hex(L43), _render_active_theme_bootstrap_css(L48), _bundle_unavailable(L105), mount_spa(L130), _parse_theme_layer(L343) (+37) | 29 |
| `hermes_cli/web_server_file_response.py` | 75 | OpenedFileResponse(L13-75) | — | 0 |
| `hermes_cli/web_server_file_tickets.py` | 177 | FileAuthority(L56-70), _Ticket(L74-85) | _scope(L92), session_token_of(L96), mint(L109), revoke_replaced(L134), _spend_use(L145), redeem(L156) | 3 |
| `hermes_cli/web_server_files.py` | 562 | ManagedFilesPolicy(L23-26) | _resolve_fs_candidate(L29), _decoded_candidate(L39), _file_url_path(L55), _fs_path(L77), _session_workspace(L111), _is_container_cwd(L135) (+20) | 11 |
| `hermes_cli/web_server_gateway.py` | 812 | — | _read_dashboard_json_response(L28), _probe_gateway_health(L39), _published_listener_port(L82), _profile_platform_ports(L94), _profile_gateway_writer_identity(L142), _owned_profile_platforms(L159) (+25) | 21 |
| `hermes_cli/web_server_generation_exit.py` | 116 | GenerationObserver(L72-106) | user_session_open(L43), start_generation_watchdog(L109) | 7 |
| `hermes_cli/web_server_idle_exit.py` | 170 | IdleClientTracker(L41-66) | wrap_asgi_with_ws_tracking(L69), _session_work_in_flight(L97), busy_ledger(L104), turn_in_flight(L139), should_exit_idle(L146), start_idle_watchdog(L153) | 4 |
| `hermes_cli/web_server_idle_proof.py` | 58 | — | pending_human_input(L22), idle_proof(L39) | 3 |
| `hermes_cli/web_server_lifecycle.py` | 641 | — | _process_start_marker(L24), _valid_parent_start_marker(L86), _parent_start_marker_mismatch_is_conclusive(L104), _parent_start_markers_match(L118), _warm_gateway_module(L141), _resolve_restart_drain_timeout(L170) (+14) | 10 |
| `hermes_cli/web_server_mcp.py` | 132 | — | normalize_mcp_server_create(L17), _redact_mcp_env(L73), _mcp_server_summary(L84), pending_oauth_flow_count(L117), _mcp_oauth_transaction(L122), _run_dashboard_mcp_oauth(L128) | 7 |
| `hermes_cli/web_server_memory.py` | 393 | — | _normalize_memory_provider_name(L16), _load_memory_provider(L22), _memory_provider_manifest(L32), _string_list(L43), _memory_provider_setup_manifest(L49), _memory_provider_setup_info(L73) (+17) | 7 |
| `hermes_cli/web_server_messaging.py` | 330 | _WhatsAppOnboardingSession(L215-232), _TelegramOnboardingPairing(L262-268) | _core_env_keys(L68), _card_env_table(L73), _messaging_platform_catalog(L82), _channel_managed_env_keys(L125), _platform_env_prefixes(L142), _discover_platform_env_vars(L149) (+10) | 10 |
| `hermes_cli/web_server_oauth.py` | 571 | — | _truncate_token(L25), _token_status(L39), is_hermes_minted_anthropic_oauth(L47), _is_hermes_owned_anthropic_login(L61), own_credential_pool(L73), login_inherited_from_root(L83) (+19) | 11 |
| `hermes_cli/web_server_owner_exit.py` | 57 | — | should_retire_superseded(L27), start_owner_watchdog(L36) | 2 |
| `hermes_cli/web_server_plugin_profiles.py` | 309 | — | secondary_profile_home(L64), _scan_profile_plugins(L71), _published(L85), profile_dashboard_plugins(L94), _named(L114), rescanned_plugin(L118) (+13) | 10 |
| `hermes_cli/web_server_port_holder.py` | 231 | GatewayHolder(L27-35) | _webapp_status(L38), _gateway_pid(L49), _live_endpoint(L57), _listening_addresses(L85), _requested_address(L100), _binds_overlap(L111) (+8) | 8 |
| `hermes_cli/web_server_profiles.py` | 415 | — | _safe(L22), _is_current_profile(L29), _hermes_home_scope(L36), serving_profile_name(L47), _is_other_profile(L69), _approval_mode_of(L80) (+16) | 11 |
| `hermes_cli/web_server_remote_media.py` | 82 | — | _position(L26), _unsatisfiable(L32), byte_range(L38), remote_media_response(L62) | 0 |
| `hermes_cli/web_server_session_relay.py` | 449 | GatewayUnavailable(L88-95), SessionRelay(L274-449) | sessions_mode(L37), desktop_pool_backend(L53), _relay_wanted(L62), hosted_rooms_on_gateway(L70), start_session_relay(L78), ticket_subject(L98) (+7) | 10 |
| `hermes_cli/web_server_session_relay_prompts.py` | 170 | OldPromptWire(L49-163) | _frame(L37), _dump(L45), _text(L166) | 0 |
| `hermes_cli/web_server_session_token.py` | 38 | — | resolve_session_token(L16) | 0 |
| `hermes_cli/web_server_sessions.py` | 573 | — | _session_latest_descendant(L21), _session_mutation_context(L58), _native_history_transport(L108), _mutate_offline_store(L125), _mutate_via_gateway_owner(L181), _mutate_session_request(L263) (+10) | 28 |
| `hermes_cli/web_server_skew_exit.py` | 108 | — | should_retire_for_skew(L34), _update_in_progress(L39), _confirmed(L48), _run_retirement_watchdog(L56), start_code_skew_watchdog(L88) | 3 |
| `hermes_cli/web_server_static_assets.py` | 41 | — | is_static_asset_path(L26), public_font_file(L30) | 1 |
| `hermes_cli/web_server_surface.py` | 104 | SurfacePolicy(L21-56) | surface(L80), policy(L88), route_on(L92), private_launch(L102) | 0 |
| `hermes_cli/web_session_sockets.py` | 131 | — | ticket_refusal(L52), admitted_with(L71), track(L77), admission_of(L97), _close(L106), _close_on(L112) (+1) | 1 |
| `hermes_cli/web_upload_limit.py` | 85 | ChatFileUploadLimitMiddleware(L29-85) | — | 2 |
| `hermes_cli/web_whatsapp_session.py` | 57 | — | _assert_whatsapp_bridge_stopped(L10), _backup_whatsapp_session(L41) | 1 |
| `hermes_cli/webapp.py` | 150 | WebappBuildError(L30-31) | packaged_webapp_dist(L34), webapp_dist_dir(L40), mark_webapp_stale(L44), webapp_bundle_stale(L55), _clear_stale_mark(L60), _exclusive_build_lock(L68) (+1) | 3 |
| `hermes_cli/webapp_access.py` | 505 | WebappAccessError(L36-37) | lan_address(L40), _public_url(L52), gateway_home(L68), nous_signed_in(L76), _registration(L85), sign_in_client(L91) (+25) | 16 |
| `hermes_cli/webapp_launcher.py` | 429 | GatewayUnreachable(L45-46) | _gateway_home(L49), _deleted_profile_refusal(L56), _build(L68), _ensure(L76), _control(L84), _open(L94) (+16) | 12 |
| `hermes_cli/webapp_page_policy.py` | 58 | _ScriptHashes(L10-31) | page_headers(L34) | 0 |
| `hermes_cli/webapp_previews.py` | 138 | — | mount_preview_assets(L112) | 1 |
| `hermes_cli/webapp_relay_target.py` | 123 | Unreachable(L35-36), Target(L40-48) | _entry(L51), entry_url(L55), _resolve(L61), _submit(L76), _settled(L80), resolve_target(L86) (+2) | 2 |
| `hermes_cli/webapp_sign_in.py` | 219 | — | binding(L63), applies(L68), check(L74), sign_in_of(L87), _set(L93), bind(L101) (+12) | 5 |
| `hermes_cli/webhook.py` | 450 | SubscriptionMutationConflict(L28-29) | _subscriptions_path(L32), _subscriptions_lock_path(L37), _subscriptions_lock(L42), _load_subscriptions_unlocked(L51), _load_subscriptions(L64), _save_subscriptions_unlocked(L70) (+18) | 9 |
| `hermes_cli/welcome_trial.py` | 158 | _Ask(L82-85) | _has_nous_identity(L29), provider_configured(L35), inference_available(L48), _machine_is_used(L57), _person_at_cli_setup(L63), _surface_blocked(L88) (+3) | 7 |
| `hermes_cli/win_pty_bridge.py` | 264 | PtyUnavailableError(L40-41), WinPtyBridge(L44-264) | _clamp(L32) | 1 |
| `hermes_cli/windows_appinstaller_update.py` | 96 | — | _load_projection(L34), main(L40) | 0 |
| `hermes_cli/windows_ssh_runtime.py` | 513 | — | _win32(L29), _check(L38), _ownership(L44), _nonce(L48), _root(L52), _directory(L59) (+35) | 4 |
| `hermes_cli/windows_store_update.py` | 102 | — | perform(L19), _wait(L36), _execute(L55), main(L69) | 0 |
| `hermes_cli/working_diff.py` | 137 | — | _run(L41), _untracked_files(L65), _untracked_diff(L70), collect_working_diff(L87) | 3 |
| `hermes_cli/worktree_archive.py` | 415 | ArchiveError(L46-47), Archive(L51-57) | _env(L60), _run(L76), _ok(L83), _raw_attrs(L90), _run_bytes(L101), _regular_entries(L109) (+19) | 3 |
| `hermes_cli/worktree_cmd.py` | 202 | — | _fmt_size(L13), _list(L19), _print_archives(L61), _sweep_lines(L75), _sweep(L86), _attended_records(L104) (+3) | 5 |
| `hermes_cli/worktree_exit.py` | 119 | — | _has_tty(L26), worktree_state(L33), _still_in_use(L46), ask_exit_choice(L60), apply_exit_choice(L83) | 6 |
| `hermes_cli/worktree_gc.py` | 438 | TreeRecord(L37-45), BranchRecord(L49-52), ExternalTreeRecord(L56-64) | _git(L67), _tree_size_mb(L84), _dirty_split(L97), _archive_untracked(L114), _classify_tree(L135), audit_external_trees(L167) (+6) | 5 |
| `hermes_cli/worktree_ops.py` | 1246 | — | _cprint(L35), _git(L40), _git_out(L46), _git_quiet(L52), _normalize_git_bash_path(L61), _git_repo_root(L71) (+47) | 21 |
| `hermes_cli/worktree_registry.py` | 70 | — | registry_path(L26), _repo_exists(L31), _read(L35), registered_repos(L41), record_worktree_repo(L50) | 3 |
| `hermes_cli/worktree_retention.py` | 217 | _Scan(L56-59) | _env(L45), _git(L50), _walk(L62), _ignored_entries(L84), scan_tree(L99), hidden_index_edits(L126) (+4) | 1 |
| `hermes_cli/worktree_sweep.py` | 492 | Decision(L37-53) | sweep_settings(L56), classic_mode(L75), _inside(L83), _proc_links(L90), _linux_live_pids(L98), _psutil_live_pids(L115) (+14) | 8 |
| `hermes_cli/write_approval_commands.py` | 189 | — | _fmt_state(L12), _fmt_pending_list(L17), handle_pending_subcommand(L35), _usage(L60), _approve(L64), _changed_entries(L110) (+5) | 3 |
| `hermes_cli/xai_retirement.py` | 184 | RetirementIssue(L29-36), ApplyResult(L105-111) | _normalize(L39), _looks_like_xai(L48), find_retired_xai_refs(L52), format_issue(L94), _walk_to_parent(L114), apply_migration(L127) | 5 |

## Package: `agent` (524 files, 179,778 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `agent/__init__.py` | 3 | — | — | 1 |
| `agent/account_usage.py` | 746 | AccountUsageWindow(L27-35), AccountUsageSnapshot(L39-61), NoCodexUsageCredential(L195-196), UsageCredentialUnavailable(L199-204), CodexResetRedeemResult(L395-405) | _utc_now(L22), _snapshot(L64), _title_case_slug(L68), _parse_dt(L73), _format_reset(L88), _reset_phrase(L103) (+28) | 14 |
| `agent/account_usage_cache.py` | 231 | — | _key(L43), has_account_usage(L54), _identity_id_for(L67), remember_account_usage(L89), cached_account_usage(L128), snapshot_is_stale(L135) (+6) | 5 |
| `agent/account_usage_nous.py` | 430 | CreditsView(L384-394) | _fmt_usd(L35), _is_finite_num(L39), _nous_snapshot(L44), _bp_window(L53), _window_top_tier_line(L66), _usage_window_rows(L82) (+13) | 8 |
| `agent/acp_client.py` | 562 | ACPClient(L270-562) | _acp_supported(L64), _resolve_home_dir(L93), _build_subprocess_env(L107), _jsonrpc_result(L122), _jsonrpc_error(L126), _never_disabled(L130) (+11) | 7 |
| `agent/acp_openai_bridge.py` | 176 | StreamChunks(L44-46) | completion_to_stream_chunks(L49), build_openai_tool_call(L80), _named_function(L88), tool_specs_from_openai_tools(L95), render_tool_bridge_sections(L110), _parse_tool_call(L123) (+1) | 0 |
| `agent/activity_tracking.py` | 154 | ActivityTrackingMixin(L28-154) | _activity_lock(L19) | 4 |
| `agent/agent_init.py` | 2176 | CompressionSettings(L267-268) | _provider_default_routes(L57), _context_route_mismatch(L90), _normalize_custom_provider_name(L129), _custom_provider_runtime_ids(L134), _resolve_compression_threshold(L142), _normalized_custom_base_url(L161) (+51) | 77 |
| `agent/agent_init_compression_notice.py` | 113 | — | _build_codex_gpt5_autoraise_notice(L11), _codex_gpt55_autoraise_notice_marker(L36), _codex_gpt55_autoraise_notice_state(L41), _codex_gpt55_autoraise_notice_seen(L53), _record_codex_gpt55_autoraise_notice(L64), _emit_compression_summary(L72) | 1 |
| `agent/agent_init_fallback.py` | 145 | InitFallbackPick(L45-52) | _fallback_entries(L12), _init_fallback_chain(L23), walk_init_fallback_chain(L55), bind_init_fallback_runtime(L93), recompute_init_fallback_api_mode(L125) | 7 |
| `agent/agent_init_memory_provider.py` | 160 | — | _unavailable_warning_key(L21), _warn_once(L29), _warn_memory_provider_unavailable(L40), resolve_memory_provider(L57), _stored_transcript_kwargs(L96), _memory_provider_init_kwargs(L116) | 7 |
| `agent/agent_init_ollama.py` | 68 | — | _configure_ollama_num_ctx(L10), _clamp_compressor_to_ollama_num_ctx(L51) | 3 |
| `agent/agent_init_params.py` | 33 | — | — | 0 |
| `agent/agent_init_plugin_deps.py` | 51 | — | warn_dependency_blocked_plugins(L20) | 3 |
| `agent/agent_init_session.py` | 48 | — | _publish_session_id(L8), writer_interface(L27), stand_in_interface(L34), agent_interface(L46) | 2 |
| `agent/agent_runtime_credentials.py` | 34 | — | _revert_credential_rotation(L8) | 0 |
| `agent/agent_runtime_helpers.py` | 3219 | — | _ra(L85), _trajectory_gpt_prefix(L113), _with_think_block(L120), _trajectory_tool_call_turn(L125), _trajectory_tool_responses(L145), convert_to_trajectory_format(L172) (+95) | 66 |
| `agent/agent_runtime_helpers_dead_connections.py` | 93 | — | _socket_is_dead(L13), _count_dead_pool_sockets(L28), cleanup_dead_connections(L34) | 1 |
| `agent/agent_runtime_helpers_placeholders.py` | 26 | — | hidden_interrupt_placeholder_row(L23) | 0 |
| `agent/anthropic_adapter.py` | 962 | _UsageNormalizingStream(L836-862) | _get_anthropic_sdk(L44), _require_sdk(L61), _is_claude_model(L111), _model_matches(L115), _get_anthropic_max_output(L137), _resolve_positive_anthropic_max_tokens(L146) (+36) | 15 |
| `agent/anthropic_credentials.py` | 1023 | CredentialPersistError(L107-113), KeychainUnreadableError(L116-118), AnthropicOAuthError(L417-428) | _getenv(L59), _first_env(L65), _is_oauth_token(L70), is_native_anthropic_host(L80), anthropic_route_is_oauth(L86), _load_json_if_exists(L121) (+53) | 8 |
| `agent/anthropic_endpoints.py` | 185 | — | _normalize_base_url_text(L18), _normalized_lower(L23), _is_third_party_anthropic_endpoint(L28), _is_kimi_coding_endpoint(L35), _is_opencode_endpoint(L40), _model_name_is_kimi_family(L56) (+11) | 2 |
| `agent/anthropic_message_convert.py` | 787 | — | _block_type(L25), _has_block_type(L30), _is_blank_text_block(L34), _cache_control_of(L40), _text_block(L45), _text_block_with_citations(L49) (+45) | 5 |
| `agent/anthropic_thinking_policy.py` | 102 | — | claude_family_version(L42), model_preserves_prior_thinking(L54), _is_off_anthropic(L70), anthropic_thinking_route(L85), route_replays_prior_thinking(L94), native_anthropic_preserves_prior_thinking(L99) | 1 |
| `agent/anthropic_thinking_replay.py` | 221 | — | _fingerprint(L34), tracks_rejected_thinking(L45), rejected_thinking_fingerprints(L55), session_rejected_thinking(L71), _bind(L80), _rejected(L89) (+6) | 5 |
| `agent/api_error_summary.py` | 271 | _BindsAgentProvider(L77-90), ApiErrorSummaryMixin(L93-271) | is_provider_stream_parse_error(L37), _is_xai_entitlement_text(L63), _http_prefix(L72) | 2 |
| `agent/api_request_hooks.py` | 198 | ApiRequestHooksMixin(L32-198) | _model_dump(L18) | 2 |
| `agent/async_utils.py` | 50 | — | safe_schedule_threadsafe(L20), consume_detached_task_result(L43) | 0 |
| `agent/aux_accounting.py` | 174 | ServingCredential(L29-52) | set_accounting_context(L55), reset_accounting_context(L67), _pricing_api_key(L75), main_endpoint_pricing_key(L88), record_aux_usage(L109) | 8 |
| `agent/auxiliary_async_rebuild.py` | 42 | — | async_api_key(L20), configured_default_headers(L36) | 0 |
| `agent/auxiliary_call_outcome.py` | 60 | _EmbeddedProviderError(L22-27) | embedded_provider_error(L30), is_cancellation(L41), error_class(L47) | 1 |
| `agent/auxiliary_client.py` | 8151 | _OpenAIProxy(L74-85), _AuxProbeClientStub(L97-113), AuxiliaryExplicitCancellation(L228-235), _AuxiliaryCancellationDecision(L287-307), _CodexStreamGuard(L1095-1323), _CodexCompletionsAdapter(L1326-1557) (+24) | _load_openai_cls(L65), _aux_probe_active(L116), aux_probe_mode(L121), _resolve_aux_verify(L160), _openai_http_client_kwargs(L176), _create_openai_client(L197) (+315) | 84 |
| `agent/auxiliary_client_registry.py` | 134 | — | _resolve_vertex_arm(L25), _resolve_bedrock_arm(L31), _log_once_debug(L37), _resolve_minimax_oauth_arm(L43), _resolve_plugin_oauth_arm(L119) | 6 |
| `agent/auxiliary_codex_response.py` | 55 | — | _parse_codex_final_response(L12) | 1 |
| `agent/auxiliary_custom_credentials.py` | 119 | — | _normalize_api_key(L23), declared_custom_key_for_base_url(L30), declared_custom_credential_identity(L57), _stored_pool_digest(L78), entry_pool_key(L87), fast_catalog_provider(L106) | 5 |
| `agent/auxiliary_error_policy.py` | 118 | Failure(L35-41) | classify_attempt(L44), same_provider_retry(L60), auth_refresh(L64), same_key_retry(L68), resend_cannot_help(L72), benches_provider(L78) (+3) | 2 |
| `agent/auxiliary_fallback_recovery.py` | 61 | — | reapply_repairs(L12), _parameter_ladder(L20), send_with_parameter_rungs(L35), send_with_parameter_rungs_async(L50) | 1 |
| `agent/auxiliary_health.py` | 59 | — | _unhealthy_cache_key(L7), _custom_health_base_url(L20), fallback_candidate_quarantine_ttl(L56) | 4 |
| `agent/auxiliary_hooks.py` | 309 | _AuxCallHooks(L97-190) | _parent_turn_identity(L27), _system_prompt(L47), _usage_summary(L62), _first_choice_message(L81), _field(L93), _has_hook(L193) (+7) | 5 |
| `agent/auxiliary_key_rotation.py` | 21 | — | rotate_runtime_main_api_key(L11) | 1 |
| `agent/auxiliary_local_runtime.py` | 35 | — | bare_llamacpp_endpoint(L17) | 3 |
| `agent/auxiliary_managed_local.py` | 44 | — | _managed_local_netloc(L14), _is_managed_local_endpoint(L34) | 1 |
| `agent/auxiliary_openai_url.py` | 91 | — | _is_dual_surface_anthropic_host(L21), _to_openai_base_url(L32), _is_anthropic_compatible_host(L67), _is_aux_anthropic_target(L83) | 3 |
| `agent/auxiliary_plugin_oauth.py` | 45 | — | _configured_endpoint(L14), resolve_plugin_oauth_client(L23) | 3 |
| `agent/auxiliary_profile_gates.py` | 67 | — | contains_profile_reasoning_fields(L14), profile_forwards_max_tokens(L24), resolve_aux_extra_body_reasoning(L34) | 1 |
| `agent/auxiliary_rate_limit_backoff.py` | 71 | — | rate_limit_retry_after(L29), rate_limit_wait(L39), rate_limit_retry_rungs(L49) | 2 |
| `agent/auxiliary_reasoning_floor.py` | 126 | — | _route_key(L33), _is_disabled(L39), floor_reasoning_config(L43), with_reasoning_floor(L50), remember_reasoning_floor(L74), _catalog_marks_mandatory(L85) (+1) | 1 |
| `agent/auxiliary_stream_recovery.py` | 68 | — | _open(L19), _performer(L27), _credential_ladder(L44), open_stream_with_pool_recovery(L53) | 1 |
| `agent/auxiliary_stream_watchdog.py` | 180 | ChatStreamWatchdog(L41-134) | _stream_socket(L21), _close_chunk_stream(L28), chat_stream_windows(L137), consume_chat_stream(L161) | 5 |
| `agent/auxiliary_structured_output.py` | 127 | — | _route_key(L42), _response_format_type(L48), _profile_unsupported_formats(L56), is_capability_rejection(L71), remember_structured_output_rejection(L80), without_unsupported_response_format(L90) (+1) | 2 |
| `agent/auxiliary_task_config.py` | 142 | AuthoritativeAuxiliaryTask(L32-38) | session_auxiliary_scope(L24), authoritative_auxiliary_task(L41), _get_auxiliary_task_config(L45), _task_config(L59), _core_rooted(L93), _holds_task_override(L105) (+1) | 3 |
| `agent/auxiliary_unavailable.py` | 308 | AuxiliaryClientUnavailable(L25-26), ProviderCredentialsExhaustedError(L112-122), ProviderNotConfiguredError(L199-207) | _nous_auth_state(L34), _quarantined_nous_error(L45), _sentence(L68), format_local_reset(L72), pool_cooldown_message(L76), pool_billing_message(L125) (+6) | 7 |
| `agent/auxiliary_wire.py` | 33 | — | prepare_chat_messages(L8), relay_chat_metadata(L27) | 2 |
| `agent/azure_identity_adapter.py` | 358 | EntraIdentityConfig(L77-97) | has_azure_identity_installed(L41), _require_azure_identity(L50), reset_credential_cache(L68), _default_chain_credential(L101), _scoped_credential(L129), build_credential(L148) (+12) | 4 |
| `agent/backend_identity.py` | 133 | FailureScope(L23-32), BackendIdentity(L40-58) | _norm(L35), _both_first_class(L61), same_credential_surface(L77), same_endpoint(L91), same_deployment(L99), should_skip_candidate(L127) | 2 |
| `agent/background_review.py` | 1499 | _TurnWait(L35-40), _BackgroundReviewRun(L66-99), _ReviewForkState(L1256-1262) | _never(L48), turn_waits_for_background_work(L53), _optional_lock(L103), prepare_background_review_run(L113), finish_background_review_run(L130), _interrupt_background_review(L140) (+44) | 20 |
| `agent/battery.py` | 102 | BatteryStatus(L16-25) | _read_battery_uncached(L44), read_battery(L65), clear_cache(L75), battery_category(L81), battery_glyph(L93), format_battery(L98) | 0 |
| `agent/bedrock_adapter.py` | 1774 | BedrockOpenAISigV4Auth(L352-376), _ResponseParts(L1176-1229) | scoped_aws_session_kwargs(L52), _require_boto3(L111), _new_client(L141), _cached_client(L157), _get_bedrock_runtime_client(L193), _get_bedrock_control_client(L203) (+91) | 11 |
| `agent/bedrock_service_tiers.py` | 23 | — | bedrock_fast_mode_overrides(L14) | 0 |
| `agent/billing_links.py` | 96 | BillingBlock(L17-30), _Provider(L34-38) | is_nous_inference_route(L64), _nous_billing_url(L69), _resolve_provider_link(L78), build_billing_block(L89) | 2 |
| `agent/billing_usage.py` | 224 | UsageBar(L79-97), UsageModel(L101-118) | _finite(L28), _fmt_usd(L36), nous_logged_in(L41), fetch_nous_account(L51), format_renews(L60), usage_model_from_account(L121) (+5) | 4 |
| `agent/billing_view.py` | 378 | CardInfo(L70-89), PaymentMethodInfo(L93-103), MonthlyCap(L107-110), AutoReloadCard(L114-118), AutoReload(L122-126), OrgRoleCapability(L129-143) (+2) | parse_money(L26), format_money(L35), _optional_str(L50), _dict_parser(L55), _parse_card(L180), _parse_payment_method(L188) (+11) | 1 |
| `agent/bot_chain.py` | 178 | Admission(L109-136) | _settings(L33), _hops(L38), _new_state(L43), _bound_key(L47), carry_chain(L61), on_turn_start(L71) (+1) | 3 |
| `agent/bounded_response.py` | 79 | — | read_streaming_error_body(L28) | 0 |
| `agent/browser_page_backend.py` | 42 | BrowserPageBackend(L21-42) | — | 1 |
| `agent/browser_page_registry.py` | 29 | — | backend_for_task(L21) | 2 |
| `agent/browser_provider.py` | 57 | BrowserProvider(L29-57) | — | 1 |
| `agent/browser_registry.py` | 61 | — | _resolve(L34) | 2 |
| `agent/cache_bounds.py` | 48 | — | drop_expired(L11), evict_oldest(L18), publish_lru(L27), live_loop_table(L41) | 0 |
| `agent/chat_completion_headers.py` | 40 | — | _chat_completion_capturing_headers(L10) | 1 |
| `agent/chat_completion_helpers.py` | 3919 | ProviderStreamError(L104-126), _InlineRequest(L856-968), _RequestClientRegistry(L1032-1106), _NonStreamWatchdogs(L1140-1150), _BedrockStream(L2450-2616), _StreamingCall(L2619-3892) | _context_thread_target(L72), _join_worker_for_relay_teardown(L78), _ra(L98), _status_code_from_value(L129), _status_code_from_payload(L138), _json_object_from_text(L154) (+95) | 71 |
| `agent/chat_completion_helpers_relay.py` | 82 | RelayChatAccumulator(L31-82) | _tool_call_delta_view(L20) | 3 |
| `agent/chat_completion_helpers_tool_calls.py` | 114 | _ToolCallAccumulator(L8-114) | — | 2 |
| `agent/chat_completion_local.py` | 102 | — | _streams_llamacpp(L22), stale_giveup(L34), _local_server_answers(L39), retry_recovered_local_server(L54), _managed_local_load_notice(L70) | 5 |
| `agent/chat_completion_nonstream.py` | 319 | _NonStreamRequest(L7-319) | — | 2 |
| `agent/chat_completion_stream_monitor.py` | 302 | StreamingWaitMonitor(L25-301) | — | 7 |
| `agent/chat_completion_wait_notice.py` | 94 | WaitNoticeState(L70-94) | _near_deadline(L17), wait_notice_text(L33), codex_watchdog_deadline(L44) | 0 |
| `agent/checkpoints/__init__.py` | 9 | — | — | 0 |
| `agent/checkpoints/maintenance.py` | 614 | — | _delete_ref(L28), _workdir_is_observably_gone(L37), _dir_has_any_entry(L125), prune_checkpoints(L137), _prune_checkpoints(L197), maybe_auto_prune_checkpoints(L365) (+6) | 6 |
| `agent/checkpoints/manager.py` | 1877 | CheckpointManager(L884-1839) | _resolve_checkpoint_base(L75), _validate_commit_hash(L176), _validate_file_path(L192), _normalize_path(L214), _project_hash(L219), _store_path(L225) (+32) | 8 |
| `agent/checkpoints/manager_profile_rename.py` | 112 | — | _rebase_ledger_paths(L23), _rekey_project(L36), migrate_profile_checkpoint_projects(L79) | 2 |
| `agent/checkpoints/pruning.py` | 151 | PruneError(L11-12), Pruner(L40-151) | store_lock_path(L18), store_lock(L24) | 1 |
| `agent/checkpoints/refs.py` | 23 | — | resolve_checkpoint_ref(L13) | 0 |
| `agent/checkpoints/undo_hint.py` | 178 | — | _epoch(L32), undo_span_start(L45), _span_base_tree(L60), _changed_files(L77), undo_changed_files(L97), format_undo_rollback_hint(L116) (+4) | 3 |
| `agent/client_lifecycle.py` | 1276 | ClientLifecycleMixin(L177-1276) | _routermint_headers(L26), _qwen_portal_headers(L32), xai_default_headers(L41), _reset_slot(L62), _valid_credential_pair(L69), _same_jwt_subject(L73) (+7) | 33 |
| `agent/codex_headers.py` | 225 | — | is_official_codex_base_url(L23), codex_cloudflare_headers(L38), codex_account_headers(L58), _codex_compression_enabled(L88), codex_request_compression_hooks(L105), _is_bare_bad_request(L142) (+4) | 3 |
| `agent/codex_responses_adapter.py` | 1463 | ResponsesEndpointQuirks(L24-31), _ReplayItem(L505-514), _WireCallIds(L600-626), ResponsesRouteFlags(L792-802), _PreflightCtx(L883-887), _OutputScan(L1302-1360) | responses_endpoint_quirks(L37), drops_replay_item_ids(L52), _classify_responses_issuer(L57), _canonical_issuer_kind(L76), _wire_model_identity(L88), openai_reasoning_family(L104) (+59) | 11 |
| `agent/codex_runtime.py` | 1527 | _CodexResponseAssembler(L919-1182) | _stream_drain_timeout(L36), _call_guarded(L55), _codex_request_failure_details(L65), _prune_zero_event_retry_payload(L88), _coerce_usage_int(L125), _queue_token_counts(L139) (+36) | 39 |
| `agent/codex_runtime_history_seed.py` | 65 | — | _text_of(L26), _render_row(L35), render_history_seed(L53) | 0 |
| `agent/codex_service_tiers.py` | 212 | — | _advertised_tiers(L24), _advertised_cyber_programs(L37), remember_catalog(L45), _fresh_catalog(L63), _tiers_for_model(L78), _cyber_programs_for_model(L84) (+7) | 6 |
| `agent/coding_context.py` | 595 | ContextProfile(L151-160), RuntimeMode(L306-371), ProjectFacts(L475-481) | _model_family(L172), _agent_config_value(L181), _coding_mode(L192), _resolve_cwd(L198), _git_root(L208), _home(L213) (+19) | 5 |
| `agent/command_token_source.py` | 166 | CommandTokenError(L36-37), CommandTokenSource(L122-160) | materialize_probe_api_key(L40), _mint(L49), build_command_token_provider(L163) | 5 |
| `agent/compaction_display.py` | 72 | — | project_compaction_message_for_display(L14), compaction_summary(L52) | 3 |
| `agent/compaction_events.py` | 345 | — | _failure_classes(L98), _skip_classes(L105), _closed(L111), _int(L117), failure_class(L121), event_name(L131) (+16) | 5 |
| `agent/completion_notices/__init__.py` | 5 | — | — | 0 |
| `agent/completion_notices/awaiting.py` | 124 | — | _owner(L33), _adjust(L37), take_ready(L47), release(L67), drained_for(L77), retained_for_delivery(L93) (+2) | 1 |
| `agent/completion_notices/rendering.py` | 591 | ProcessNotificationBatch(L17-38), TimelineNotification(L496-518) | group_process_notifications(L41), is_child_process_notification(L57), should_surface_notification(L64), _format_age(L74), _model_not_found_patterns(L89), _delegation_config(L104) (+25) | 8 |
| `agent/compression_automation.py` | 25 | — | carry_compression_automation(L4) | 8 |
| `agent/compression_facade.py` | 334 | _CommitFenceRegistration(L20-32), CompressionFacadeMixin(L224-334) | _timeout_fallback_prompt(L35), _report_compression_timeout(L48), _warn_commit_overrun(L99), _sync_persisted_markers(L109), _run_under_progress_timeout(L123), _mirror_result_onto_live_lists(L189) (+1) | 8 |
| `agent/compression_marker.py` | 86 | — | _elision_marker(L52), elide(L62), elide_middle(L81) | 0 |
| `agent/context_breakdown.py` | 363 | — | _category_label(L50), _chars_to_tokens(L59), _json_tokens(L64), _bytes_to_tokens(L68), _skills_block(L73), _split_tools(L79) (+17) | 6 |
| `agent/context_compressor.py` | 5104 | StaleHeldHistory(L395-402), _HandoffScan(L593-600), _SummaryFailureKind(L610-629), ContextCompressor(L2047-5099) | pin_summary_route(L107), take_pinned_summary_route(L116), take_deterministic_summary_pin(L131), _pinned_summary_call_kwargs(L140), _is_hygiene_preagent_only_cooldown(L160), _response_finish_reason(L171) (+100) | 37 |
| `agent/context_compressor_durable.py` | 105 | DurableStateMixin(L47-105) | _durable_verb(L38) | 2 |
| `agent/context_compressor_handoff_drive.py` | 44 | — | _handoff_carries_live_user_content(L10), reference_handoff_would_drive_next_model_call(L15) | 1 |
| `agent/context_compressor_prellm.py` | 92 | PreLlmSkipMixin(L20-92) | — | 1 |
| `agent/context_compressor_prompt_rules.py` | 34 | — | _today_for_prompt(L24) | 1 |
| `agent/context_compressor_prune.py` | 461 | ProactivePruneMixin(L141-461) | _cc(L25), terminal_stub(L32), delegate_stub(L51), stub_arguments(L61), _changed_rows(L71), _keep_running_turn(L75) (+2) | 7 |
| `agent/context_compressor_sampling.py` | 177 | SummaryInputSamplingMixin(L14-177) | — | 1 |
| `agent/context_compressor_summary.py` | 138 | SummaryDispatchMixin(L32-138) | accepts_keyword_argument(L17) | 5 |
| `agent/context_compressor_tail.py` | 249 | — | lean_tail_budget(L26), is_demoted_stub(L41), _lean_recovery_stub(L48), skill_view_names_by_call_id(L59), demote_stale_tail_tools(L75), native_anthropic_tail_prices(L131) (+6) | 7 |
| `agent/context_compressor_telemetry.py` | 162 | CompressionTelemetryMixin(L24-162) | _safe_int(L16) | 2 |
| `agent/context_compressor_typed_input.py` | 105 | — | _call_arguments(L28), typed_summary_messages(L38) | 0 |
| `agent/context_compressor_window.py` | 216 | CompactionWindowMixin(L46-216) | _restart_probe_extra(L16), summary_view(L26) | 4 |
| `agent/context_default_record.py` | 75 | — | _key(L27), mark_context_defaulted(L32), records_context_defaults(L39), last_defaulted_context_length(L68), was_context_defaulted(L73) | 2 |
| `agent/context_engine.py` | 266 | CompactionProgressText(L33-39), ContextEngine(L60-266) | sanitize_memory_context(L25), automatic_compaction_status_message(L42) | 3 |
| `agent/context_file_sources.py` | 128 | — | _entry(L38), _empty_status(L45), _loaded_status(L53), list_context_file_sources(L61), context_file_sources_for_agent(L102), render_context_file_lines(L118) | 4 |
| `agent/context_pin.py` | 124 | — | is_context_pinned(L19), context_pin_suffix(L29), is_fallback_context_length(L34), context_window_marker(L49), context_window_suffix(L58), agent_context_marker(L63) (+3) | 2 |
| `agent/context_references.py` | 753 | ContextCompletionItem(L43-52), ContextReferenceProvider(L55-67), ContextReference(L146-153), ContextReferenceResult(L157-164) | register_context_reference_provider(L70), get_context_reference_providers(L103), format_reference_value(L171), parse_context_references(L182), preprocess_context_references(L210), preprocess_context_references_async(L230) (+24) | 11 |
| `agent/conversation_compression.py` | 4189 | CompressionCommitFence(L395-628), _CompressionActivityHeartbeat(L1665-1768), _CompressionLockLeaseRefresher(L1794-1853), _CompactionLifecycle(L2414-2433), _CompressionLease(L2436-2520), _CommitOutcome(L3467-3477) (+2) | _swallow(L61), _strip_marker_for_comparison(L94), _emit_compaction_done(L104), is_compaction_progress_status(L161), compaction_status_kind(L167), _refresh_agent_tool_definitions(L173) (+105) | 52 |
| `agent/conversation_compression_archive.py` | 202 | — | _positive_id(L35), held_message(L41), commit_compaction(L82), held_archive_coverage(L109), newest_exact_held_id(L137), coverage_for_commit(L162) | 3 |
| `agent/conversation_compression_checkpoint.py` | 176 | CompressionCheckpointUnavailable(L19-20) | _active_memory_provider_label(L31), _checkpoint_blocked(L50), _checkpoint_incapable(L56), _warn_checkpoint_required_without_capable_provider(L63), _refuse_checkpoint_required_on_codex_app_server(L97), checkpoint_required_from_config(L112) (+2) | 5 |
| `agent/conversation_compression_codex.py` | 136 | — | _codex_compaction_cooldown_remaining(L20), _record_codex_compaction_failure(L37), _compress_context_via_codex_app_server(L51) | 4 |
| `agent/conversation_compression_deadline.py` | 79 | — | resolve_context_compression_timeouts(L24), effective_ceiling(L60), compression_deadline_scope(L68) | 4 |
| `agent/conversation_compression_feasibility.py` | 127 | — | _probe(L13), _mark_checked(L18), compression_route_identity(L25), _route_identity(L37), _drop_stale_ceiling(L57), revalidate_compression_feasibility(L73) (+2) | 5 |
| `agent/conversation_compression_image_shrink.py` | 198 | — | _data_url_mime(L27), _decode_pixels(L36), _shrink_data_url(L50), _source_to_data_url(L103), _write_data_url_to_source(L114), try_shrink_image_parts_in_messages(L122) | 1 |
| `agent/conversation_compression_manual.py` | 182 | CompressRequest(L23-29), CompressResult(L33-51) | summary_committed(L54), parse_compress_args(L60), estimate_request_tokens(L69), compress_now(L80), render_compress_result(L172) | 5 |
| `agent/conversation_compression_reply_anchor.py` | 250 | — | _ensure_compressed_keeps_last_assistant_reply(L18), _same_visible_content(L139), _tool_call_ids(L156), _tool_result_id(L163), _reused_tool_call_ids(L168), _reply_insertion_index(L183) | 4 |
| `agent/conversation_compression_scaffolding.py` | 133 | — | _message_text(L25), has_scaffolding_flag(L42), is_user_role_scaffolding(L47), close_todo_snapshot(L59), _join_kept_text(L65), _strip_snapshot_text(L72) (+4) | 2 |
| `agent/conversation_compression_store.py` | 168 | — | _compressor_interface(L18), _rollback_durable_cooldown(L25), _capture_authoritative_cooldown_under_lease(L68), _session_was_rotated_by_compression(L112), _active_watermark(L125), _read_conversation(L132) (+2) | 5 |
| `agent/conversation_compression_telemetry.py` | 215 | — | _snapshot_compression_effect_input(L32), _record_committed_attempt_effect(L45), _attempt_seed(L64), _log_attempt_record(L81), _emit_compression_attempt_telemetry(L90), _emit_aborted_attempt_telemetry(L160) (+2) | 4 |
| `agent/conversation_compression_watermark.py` | 144 | — | held_archive_watermark(L17), held_history_predates_commit(L104) | 4 |
| `agent/conversation_loop.py` | 1994 | _LoopState(L1472-1551) | _midturn_request_pressure_tokens(L97), _review_input_budget_exhausted(L126), _maybe_inject_run_budget_wrapup(L138), _restore_user_after_reference_handoff(L173), _should_skip_model_call_for_reference_handoff(L191), _should_rearm_compression_budget(L227) (+60) | 66 |
| `agent/copilot_acp_client.py` | 157 | _DeprecatedCopilotACPClient(L56-75) | _copilot_disabled(L47), _is_gh_extension_banner(L51), _former_resolve_command(L81), _former_resolve_args(L85), _former_enabled_id_list(L89), _former_session_model_ids(L93) (+5) | 3 |
| `agent/credential_auth_recovery.py` | 253 | AuthRefresh(L36-42) | key_was_judged(L45), refresh_after_401(L52), _refresh_after_401(L66), _ra(L104), _episode(L109), end_auth_episodes(L121) (+5) | 7 |
| `agent/credential_persistence.py` | 116 | — | _normalize_key(L51), is_borrowed_credential_source(L56), _is_secret_payload_key(L65), fingerprint_secret_value(L72), _credential_secret_fingerprint(L85), sanitize_borrowed_credential_payload(L99) | 0 |
| `agent/credential_pool.py` | 2856 | PooledCredential(L211-318), _RefreshDone(L940-945), CredentialPool(L948-2230), _Seeder(L2330-2351) | _load_config_safe(L59), _is_source_suppressed_fn(L71), _normalize_pool_auth_type(L203), label_from_token(L321), _codex_principal_identity(L330), _codex_entry_tracks_singleton(L347) (+48) | 24 |
| `agent/credential_pool_admin.py` | 186 | CredentialNotSavedError(L22-23), CredentialPoolAdminMixin(L26-186) | _cleared_status_copy(L12) | 3 |
| `agent/credential_pool_bound_refresh.py` | 92 | — | _is_benched(L22), _find(L32), _store_state(L36), _forget_removed_row(L51), refresh_bound_entry(L60) | 3 |
| `agent/credential_pool_errors.py` | 144 | — | redact_error_text(L39), _normalize_error_context(L52), bench_kind(L84), next_transient_strike(L106), transient_bench_seconds(L115), bench_fields(L121) | 4 |
| `agent/credential_pool_model_cooldowns.py` | 316 | CredentialPoolModelCooldownMixin(L198-316) | record_plan_window(L36), account_window_spent(L52), usage_allowance_spent(L57), first_429_rotates(L67), _idle_sibling(L75), _reset_outlasts_live_wait(L85) (+6) | 5 |
| `agent/credential_pool_plugin.py` | 236 | — | external_process_pool_key(L41), external_process_login(L54), external_process_client_credentials(L83), main_login_entry(L105), main_pool_row(L121), runtime_row(L131) (+5) | 7 |
| `agent/credential_pool_selection.py` | 528 | CredentialPoolSelectionMixin(L39-454), TokenBases(L469-475) | _serving(L26), _health(L458), persisted_row(L464), seen_in_store(L478), with_disk_status(L488), _reconciled(L500) | 6 |
| `agent/credential_pool_timestamps.py` | 48 | — | _parse_absolute_timestamp(L9), singleton_predates_entry(L34) | 0 |
| `agent/credential_source.py` | 57 | — | tag_credential_source(L34), credential_source(L43), credential_label(L51) | 1 |
| `agent/credential_sources.py` | 292 | RemovalResult(L53-64), RemovalStep(L68-87) | adopt_external_logins_enabled(L32), find_removal_step(L90), _profile_removal_step(L97), _remove_env_source(L116), _remove_hermes_pkce(L160), _remove_auth_store_oauth(L175) (+3) | 4 |
| `agent/credits_tracker.py` | 1015 | CreditsState(L56-159), AgentNotice(L376-385) | _safe_int(L46), new_credits_latch(L195), format_window_reset(L200), _resets(L219), _spent_window(L224), window_approach_key(L237) (+36) | 9 |
| `agent/curator.py` | 1220 | _RunDiff(L631-636), _ReviewRuntimeBinding(L1039-1045) | _default_skill_desc_limit(L34), _state_file(L51), load_state(L55), save_state(L71), set_paused(L78), is_paused(L82) (+51) | 17 |
| `agent/curator_backup.py` | 528 | — | _excluded_member(L45), _skills_dir(L64), _backups_dir(L68), _jobs_list(L72), _backup_cron_jobs_into(L78), _utc_id(L104) (+23) | 6 |
| `agent/custom_entry_pool.py` | 308 | — | entry_declares_credential(L25), row_owned_by_entry(L33), entry_scoped_pool(L42), _warn_withheld_builtin_key(L82), _own_seeded_sources(L111), _row_serves(L118) (+13) | 6 |
| `agent/daemon_pool.py` | 70 | DaemonThreadPoolExecutor(L23-70) | — | 0 |
| `agent/deadline.py` | 504 | DeadlineExpired(L76-82), SuspectableBackend(L85-91), BoundedResult(L107-114) | _mark_backend_suspect(L94), _result(L117), clamp_timeout(L123), poll_until(L138), _timeouts_section(L161), _lookup_dotted(L172) (+9) | 2 |
| `agent/delegation_backends.py` | 157 | BackendInfo(L30-39), DelegationBackends(L148-157) | _route_keys(L42), _info(L53), list_backends(L60), saved_backend(L66), _delegate_def(L72), adopt_built_backend(L77) (+4) | 7 |
| `agent/delegation_context.py` | 187 | — | delegated_child_context(L29), is_delegated_child_context(L43), enter_non_dispatcher_owned_context(L48), exit_non_dispatcher_owned_context(L53), non_dispatcher_owned_context(L59), is_dispatcher_owned_worker_context(L71) (+9) | 2 |
| `agent/delegation_provider.py` | 117 | DelegationRouteError(L57-59), DelegationProvider(L62-117) | — | 1 |
| `agent/delegation_registry.py` | 139 | _BundledRegistrar(L44-52) | configured_backend(L35), _bundled_disabled(L55), _load_bundled(L60), _available(L88), _usable(L93), backend_status(L112) (+1) | 5 |
| `agent/display.py` | 1349 | LocalEditSnapshot(L109-112), ToolPreview(L196-201), KawaiiSpinner(L842-984), _CuteRow(L1097-1111) | _display_url(L31), _http_url(L37), _hex_rgb(L46), _get_skin(L50), _fg(L77), _tinted_bg(L81) (+88) | 10 |
| `agent/empty_response_guard.py` | 243 | EmptyAttempt(L69-81) | resolve_guard_settings(L84), guard_enabled(L107), _cost_threshold_usd(L113), _attempts(L118), _normalized_usage(L126), _estimate_attempt_cost(L140) (+5) | 1 |
| `agent/environment_probe.py` | 244 | — | _plugin_backend_is_remote(L42), _run(L54), _py_out(L81), _python_version_of(L89), _has_pip_module(L95), _detect_pep668(L100) (+8) | 3 |
| `agent/error_classifier.py` | 1996 | FailoverReason(L37-73), ClassifiedError(L84-107), _Ctx(L872-899) | _is_byte_size_limit_message(L240), _error_info_reasons(L362), _is_anthropic_thinking_rejection(L454), _v(L610), is_workspace_reasoning_rejection(L703), is_reasoning_level_rejection(L710) (+60) | 11 |
| `agent/error_surface.py` | 284 | — | _is_custom_endpoint(L83), _looks_like_stream_drop(L88), _surface(L92), _api_key_env(L110), _provider_label(L121), _agent_signed_in(L130) (+6) | 6 |
| `agent/errors.py` | 11 | EmptyStreamError(L1-2), MoAPresetNotFoundError(L5-6), InvalidProviderResponseError(L9-11) | — | 0 |
| `agent/estop.py` | 154 | — | sentinel_path(L32), _candidate_sentinel_paths(L37), is_engaged(L53), engage(L65), disengage(L78), get_state(L90) (+3) | 2 |
| `agent/fallback_cooldown.py` | 161 | — | _fallback_chain_exhausted(L22), _provider_reset_delay(L32), switch_deferred_by_reset(L42), _on_primary_route(L63), _arm_rate_limit_cooldown(L79), _mark_entitlement_rejected_model(L111) (+1) | 6 |
| `agent/fallback_notice.py` | 139 | — | fallback_reason_text(L48), record_fallback_trigger(L54), fallback_trigger_text(L63), fallback_notice_hidden(L81), surface_hidden_fallback(L90), announce_primary_restored(L103) (+1) | 5 |
| `agent/fast_mode.py` | 120 | — | parse_service_tier(L39), parse_exact_service_tier(L45), service_tier_word(L54), begin_turn(L59), effective_request_overrides(L77), fast_mode_unprovisioned(L97) (+1) | 2 |
| `agent/file_safety.py` | 706 | — | _constants_path(L31), _hermes_home_path(L41), _hermes_root_path(L46), _hermes_dirs(L51), _profile_homes(L60), _credential_store_dirs(L67) (+35) | 5 |
| `agent/gemini_model_family.py` | 150 | — | gemini_version(L33), gemini_requires_tool_call_ids(L40), gemini_uses_thinking_level(L46), gemini_sampling_deprecated(L54), normalize_gemini_thinking_config(L60), thinking_requests_output_headroom(L73) (+3) | 1 |
| `agent/gemini_urls.py` | 80 | — | is_vertex_express_base_url(L24), normalize_gemini_base_url(L33), is_native_gemini_base_url(L62), is_gemini_openai_compat_base_url(L70), gemini_accepts_parameters_json_schema(L76) | 0 |
| `agent/history_commentary.py` | 183 | — | _owning_home(L17), visible_commentary(L31), _phase_message_items(L44), commentary_items(L80), _final_items(L84), _without_flattened_commentary(L89) (+2) | 6 |
| `agent/hook_output_spill.py` | 123 | — | get_spill_config(L30), _resolve_spill_dir(L53), spill_if_oversized(L64) | 4 |
| `agent/i18n.py` | 278 | — | _locales_dir(L72), _current_home(L90), supported_languages(L95), _bundled_surfaces(L111), language_surfaces(L118), resolve_language_id(L133) (+10) | 6 |
| `agent/i18n_languages.py` | 80 | LanguageOption(L14-19) | describe_language(L47), language_options(L64) | 2 |
| `agent/i18n_layers.py` | 313 | PackEntry(L120-129) | normalize_language_id(L39), is_language_id(L44), flatten(L51), non_text_leaves(L63), parse_locale_file(L73), load_locale_source(L86) (+17) | 2 |
| `agent/idle_schedule.py` | 162 | — | parse_iso(L25), interval_due(L32), _machine(L54), _owner_record(L72), _read_owner(L79), _owner_alive(L88) (+5) | 3 |
| `agent/image_eviction_policy.py` | 288 | — | image_dimensions_from_bytes(L63), image_max_side_from_data(L92), image_within_many_image_limit(L120), images_all_within_many_image_limit(L130), outbound_image_block_limit(L143), outbound_image_retire_count(L148) (+3) | 0 |
| `agent/image_gen_provider.py` | 139 | ImageGenProvider(L30-60) | resolve_aspect_ratio(L63), normalize_reference_images(L70), save_b64_image(L83), save_url_image(L93), success_response(L106), error_response(L126) | 2 |
| `agent/image_gen_registry.py` | 47 | — | get_active_provider(L27) | 2 |
| `agent/image_replay.py` | 172 | — | resolve_replay_recent_images(L40), _split_rebuilt_row(L53), _retained_data_url(L75), replay_frontier(L93), replay_recent_images(L105), _turn_replay_window(L144) (+1) | 4 |
| `agent/image_routing.py` | 622 | — | _matches_outside_code(L51), _existing_file(L57), extract_image_refs(L69), _coerce_capability_bool(L90), _dict_or_empty(L102), _clean_str(L106) (+24) | 9 |
| `agent/image_token_cost.py` | 149 | — | _cache_path(L36), _key(L42), _read_cache(L48), _table(L55), learned_image_token_cost(L72), current_image_token_cost(L77) (+4) | 4 |
| `agent/inline_tool_executors.py` | 430 | InlineToolContext(L94-99) | tool_hook_ids(L23), emit_terminal_post_tool_call(L35), apply_transform_tool_result(L67), _call_tool(L108), _tool(L114), _callback_tool(L123) (+15) | 19 |
| `agent/insights.py` | 519 | InsightsEngine(L81-519) | _fmt_est_cost(L22), _estimate_cost(L31), _bar_chart(L46), _short_model(L51), _parse_json(L56), _iter_functions(L66) (+2) | 5 |
| `agent/interpreter_shutdown.py` | 25 | — | interpreter_shutting_down(L19) | 0 |
| `agent/interrupt_compat.py` | 68 | — | _accepts_keyword(L9), _accepts_message(L22), request_hard_interrupt(L32) | 0 |
| `agent/interrupt_control.py` | 432 | InterruptControlMixin(L160-432) | interrupt_issuer(L29), interrupt_skip_wording(L37), interrupted_during_api_call_reason(L50), _fence_cancel_before_commit(L56), _ic_lock(L75), _ic_slot(L81) (+7) | 2 |
| `agent/interrupt_scope.py` | 73 | InterruptScope(L27-57) | bind_interrupt_scope(L61), track_in_interrupt_scope(L70) | 1 |
| `agent/iteration_budget.py` | 59 | IterationBudget(L25-56) | normalize_budget_warning_ratio(L14) | 0 |
| `agent/jiter_preload.py` | 29 | — | preload_jiter_native_extension(L15) | 0 |
| `agent/kanban_stop.py` | 101 | — | kanban_stop_nudge_enabled(L33), _tool_call_name(L42), session_called_kanban_terminal(L51), build_kanban_stop_nudge(L64) | 1 |
| `agent/kanban_turn_recovery.py` | 404 | — | kanban_task_id(L83), _resolve_task_id(L95), kanban_turn_recovery_enabled(L102), max_recovery_attempts(L109), recovery_delay_seconds(L128), _turn_exit_is_terminal(L135) (+8) | 1 |
| `agent/lazy_forward.py` | 29 | — | lazy_attr(L9), forward(L14), forward_static(L28) | 0 |
| `agent/learn_prompt.py` | 209 | — | _default_skill_desc_limit(L16), build_learn_prompt(L148) | 0 |
| `agent/learning_graph.py` | 256 | SkillNode(L27-36) | _fm_field(L39), _related(L49), _load_usage(L55), _to_int_ts(L66), build_skill_nodes(L82), build_edges(L125) (+8) | 5 |
| `agent/learning_graph_render.py` | 423 | _ChartBucket(L193-205) | _clamp(L29), _lerp(L33), _smoothstep(L37), _is_memory(L42), _node_id(L46), _utc(L50) (+32) | 2 |
| `agent/learning_mutations.py` | 207 | — | parse_node_kind(L23), _parse_memory_id(L27), _resolve_fingerprint(L40), _locate_memory(L53), _mutate_memory(L85), _clear_skill_cache(L122) (+10) | 7 |
| `agent/legacy_cli.py` | 94 | — | _build_parser(L29), main(L60) | 3 |
| `agent/lmstudio_reasoning.py` | 40 | — | resolve_lmstudio_effort(L23) | 0 |
| `agent/local_prompt_progress.py` | 123 | PromptReadingClock(L94-123) | with_prompt_progress(L24), prompt_progress(L32), _count(L59), prompt_progress_percent(L66), prompt_reading_hook(L79), current_prompt_reading_hook(L89) | 0 |
| `agent/lsp/__init__.py` | 104 | — | _active(L29), _register_atexit_once(L33), get_service(L40), release_workspace(L67), shutdown_service(L81), _atexit_shutdown(L96) | 2 |
| `agent/lsp/cli.py` | 212 | — | register_subparser(L31), run_lsp_command(L46), _all_servers(L59), _status_for(L70), _cmd_status(L81), _cmd_list(L128) (+6) | 4 |
| `agent/lsp/client.py` | 862 | _DocState(L116-136), LSPClient(L148-834) | file_uri(L78), _folder(L88), uri_to_path(L93), _end_position(L103), as_disk_read(L139), _dedupe(L837) (+1) | 6 |
| `agent/lsp/deferred.py` | 153 | _Note(L36-38) | bind_owner(L48), current_owner(L57), post(L61), take(L77), restore(L88), pop_notes(L95) (+5) | 1 |
| `agent/lsp/edit_check.py` | 291 | CheckResult(L54-60), _Inflight(L64-68), EditChecks(L71-93) | inline_wait(L96), _digest(L103), start(L107), _serialized(L128), _check(L192), _resync_disk(L250) (+2) | 6 |
| `agent/lsp/eventlog.py` | 191 | — | _short_path(L36), _emit(L49), _emit_once(L53), log_clean(L66), log_disabled(L71), log_active(L76) (+12) | 0 |
| `agent/lsp/install.py` | 329 | — | _recipe(L27), _npm(L31), _manual(L35), _is_windows(L86), hermes_lsp_bin_dir(L90), _native_binary_candidates(L99) (+12) | 5 |
| `agent/lsp/manager.py` | 772 | _BackgroundLoop(L83-135), LSPService(L138-769) | _float_or(L41), _path_list(L48), _parse_exclude_roots(L57), parse_trusted_workspaces(L66), _client_key(L76) | 8 |
| `agent/lsp/protocol.py` | 146 | LSPProtocolError(L25-26), LSPRequestError(L29-34) | encode_message(L37), _read_headers(L43), read_message(L71), make_notification(L101), make_request(L106), make_response(L111) (+2) | 0 |
| `agent/lsp/range_shift.py` | 76 | — | build_line_shift(L18), shift_diagnostic_range(L45), shift_baseline(L70) | 0 |
| `agent/lsp/reporter.py` | 80 | — | _sanitize_field(L28), format_diagnostic(L43), report_for_file(L55), truncate(L75) | 1 |
| `agent/lsp/servers.py` | 537 | SpawnSpec(L55-62), ServerDef(L66-82), ServerContext(L86-95) | _file_ext_or_basename(L105), _which(L112), _root_or_workspace(L117), _markers_root(L128), _find_binary(L135), _make_spec(L145) (+18) | 4 |
| `agent/lsp/sync_diagnostics.py` | 84 | — | supported(L31), request(L35), _from_tsserver(L66) | 1 |
| `agent/lsp/workspace.py` | 210 | — | normalize_path(L29), _start_dir(L35), _walk_up(L47), find_git_worktree(L58), is_inside_workspace(L80), nearest_root(L95) (+4) | 4 |
| `agent/managed_worker.py` | 594 | WorkerChannel(L149-158), WorkerControls(L245-347) | _scalar(L48), _structured(L52), result_frame(L56), accept_result(L67), read_frame(L93), encode_frame(L105) (+16) | 25 |
| `agent/manual_compression_feedback.py` | 96 | — | describe_compression_lock_skip(L10), summarize_manual_compression(L29) | 1 |
| `agent/markdown_tables.py` | 293 | — | _disp_width(L27), _fills_cell(L32), _is_apostrophe(L49), _is_space(L55), _not_a_code_span(L59), split_table_row(L72) (+7) | 0 |
| `agent/memory_caller_scope.py` | 213 | — | refused_tool_message(L39), _home_key(L44), _explicit_caller_home(L54), _refuse(L63), bound_scope(L68), caller_scope(L74) (+5) | 2 |
| `agent/memory_context.py` | 186 | StreamingContextScrubber(L31-116) | fence_recalled_context(L17), _drop_repeated_recall_lines(L124), build_memory_context_block(L170) | 1 |
| `agent/memory_manager.py` | 990 | _StuckCallGate(L172-223), MemoryManager(L226-990) | _signature_params(L63), _has_var_kwargs(L71), _accepts_require_checkpoint(L75), _scrub(L90), _redact_for_provider(L101), _without_provider_invisible_display_data(L140) (+1) | 14 |
| `agent/memory_manager_tools.py` | 106 | — | normalize_tool_schema(L12), memory_provider_tools_enabled(L27), _tool_name(L47), memory_provider_tools_exposed(L51), inject_memory_provider_tools(L63) | 1 |
| `agent/memory_provider.py` | 267 | RecallStatus(L53-60), MemoryProvider(L84-267) | ctx_bound(L21), spawn_context_thread(L29), is_core_memory_provider(L47), is_trivial_prompt(L75) | 0 |
| `agent/message_metadata.py` | 340 | — | _set_display_metadata_key(L63), data_use_requirement(L69), stamp_data_use(L74), stamp_typed_ask(L98), typed_ask_text(L103), without_withheld_prompts(L108) (+19) | 3 |
| `agent/message_sanitization.py` | 1126 | ReasoningReplayRoute(L712-718) | _sanitize_surrogates(L34), coerce_tool_name(L49), _strip_non_ascii(L62), _fix_str_field(L69), _sanitize_structure(L79), _sanitize_messages(L94) (+39) | 14 |
| `agent/micro_compaction.py` | 575 | MicroCompactionMixin(L44-575) | _cc(L28), _is_summary_marker(L35), _is_micro_marker(L39) | 11 |
| `agent/moa_alternation.py` | 64 | — | destination_key(L25), merge_same_role_messages(L32), is_role_alternation_rejection(L53) | 2 |
| `agent/moa_loop.py` | 1628 | _RefAccounting(L159-176), MoAChatCompletions(L1103-1539), MoAClient(L1542-1569) | _redact_reference_text(L58), _moa_privacy_mode(L73), _redact_reference_outputs(L80), _redact_message_content(L85), _redact_trace_messages(L99), _redact_trace_accounting(L109) (+42) | 21 |
| `agent/moa_trace.py` | 115 | — | _traces_enabled_and_dir(L25), _sanitize_session_id(L41), _slot_trace(L52), slot_metrics(L64), save_moa_turn(L75) | 2 |
| `agent/model_metadata.py` | 2595 | — | _strip_provider_prefix(L59), _parse_base_url(L100), _endpoint_host_key(L108), _note_endpoint_blackholed(L119), _endpoint_blackholed(L127), _note_if_connect_timeout(L141) (+137) | 27 |
| `agent/model_metadata_auth.py` | 130 | — | _configured_key(L43), _configured_headers(L52), _resolve(L63), _same_endpoint(L82), _live_credential_source_serves(L93), probe_api_key(L111) (+2) | 10 |
| `agent/model_metadata_cache.py` | 112 | — | _write_context_cache(L22), locked_context_cache(L32), drop_context_cache_rows(L56), validate_cached_context_length(L76) | 4 |
| `agent/model_metadata_http.py` | 117 | — | offline(L19), is_offline(L29), offline_config(L33), offline_skip(L39), resolve_verify(L55), stream(L74) (+1) | 4 |
| `agent/model_metadata_llamacpp.py` | 64 | — | _json_object(L10), llamacpp_context(L19), router_launch_ctx(L42) | 1 |
| `agent/model_metadata_memo_bounds.py` | 36 | — | remember_endpoint_models(L21), bound_codex_caches(L32) | 2 |
| `agent/model_metadata_memo_keys.py` | 40 | — | endpoint_memo_key(L15), endpoint_disk_slot(L31) | 1 |
| `agent/model_metadata_token_memo.py` | 129 | MemoPins(L43-46) | lookup_message_tokens(L49), _entry_bytes(L63), remember_message_tokens(L68), retained_bytes(L93), _long_string_ids(L98), forget_message_token_memo(L112) | 0 |
| `agent/models_dev.py` | 1061 | ModelInfo(L43-87), ProviderInfo(L91-98), ModelCapabilities(L102-109), _NotModified(L339-340) | _profile_models_dev_ids(L139), models_dev_provider_map(L147), models_dev_id_for(L152), _models_dev_to_hermes_ids(L160), _dict_or_empty(L171), _configured_catalog_provider(L175) (+57) | 8 |
| `agent/monitoring/__init__.py` | 17 | — | — | 1 |
| `agent/monitoring/cron_health.py` | 180 | CronHealthSnapshot(L33-35) | classify_cron_error(L60), _parse_time(L65), _duration_ms(L72), project_execution_event(L84), emit_execution_state(L99), _is_overdue(L114) (+4) | 8 |
| `agent/monitoring/emitter.py` | 167 | MonitoringEmitter(L24-132) | get_emitter(L140), emit(L152), reset_emitter_for_tests(L157) | 0 |
| `agent/monitoring/events.py` | 78 | _MonitoringEvent(L16-21), GatewayHealthEvent(L25-44), GatewayDiagnosticEvent(L48-62), CronExecutionEvent(L66-75) | — | 0 |
| `agent/monitoring/gateway_health.py` | 337 | GatewayMetric(L25-28), GatewayHealthSnapshot(L32-34), GatewayDiagnosticLogHandler(L305-327) | source_logger_for_export(L45), _contains_any(L51), classify_gateway_error(L68), classify_exit_reason(L73), _bounded_state(L91), _optional_state(L96) (+15) | 7 |
| `agent/monitoring/gateway_health_export.py` | 345 | GatewayHealthExportRuntime(L65-104), GatewayDiagnosticLogStreamer(L247-275) | _diagnostic_log_attributes(L59), _gateway_health_config(L107), _enabled(L111), _exporter_kwargs(L115), _supervision_mode(L129), _read_gateway_snapshot(L133) (+11) | 7 |
| `agent/monitoring/memory_health.py` | 72 | — | previous_exit_class(L39), _memory_status(L49), build_memory_health_metrics(L61) | 3 |
| `agent/monitoring/otlp_exporter.py` | 293 | OTLPUnavailable(L26-27), EmitterStreamer(L216-229), OTLPStreamer(L232-245) | _require_sdk(L51), _monitoring_section(L76), _otlp_config(L83), _resolve_headers(L87), _signal_endpoint(L102), _install_id(L118) (+11) | 5 |
| `agent/monitoring/policy.py` | 47 | — | ensure_install_id(L17) | 1 |
| `agent/monitoring/redaction.py` | 45 | — | redact_for_export(L25), redact_bounded(L36) | 1 |
| `agent/moonshot_schema.py` | 183 | — | _empty_object_schema(L31), _repair_schema(L35), _ensure_required_array(L89), _fill_missing_type(L102), sanitize_moonshot_tool_parameters(L133), sanitize_moonshot_tools(L146) (+1) | 0 |
| `agent/native_compaction.py` | 422 | — | is_native_compaction_model(L31), resolve_native_compaction_capabilities(L43), is_direct_openai_route(L53), _positive_int(L64), resolve_compact_threshold(L75), _warn_native_compaction_suppressed_by_checkpoint_gate(L96) (+12) | 4 |
| `agent/notice_clear.py` | 28 | — | _signature_takes_scope(L8), deliver_notice_clear(L16) | 0 |
| `agent/notification_presentation.py` | 77 | — | event_presentation_muted(L20), diagnostic_process_event(L24), notification_config_snapshot(L31), notification_policy_snapshot(L38), notification_turn(L56) | 1 |
| `agent/nous_rate_guard.py` | 288 | NousCooldown(L53-62) | _state_path(L40), _request_org(L65), _free_model(L79), _free_plan_fields(L84), _parse_reset_seconds(L97), record_turn_rate_limit(L108) (+12) | 8 |
| `agent/nous_wire.py` | 112 | — | classify_upstream(L34), wire_for_upstream(L55), maybe_switch_wire_after_first_response(L62), apply_pending_wire_switch(L93) | 2 |
| `agent/onboarding.py` | 251 | — | busy_input_hint_gateway(L74), busy_input_hint_cli(L79), tool_progress_hint_gateway(L84), tool_progress_hint_cli(L89), openclaw_residue_hint_cli(L94), detect_openclaw_residue(L106) (+6) | 2 |
| `agent/onboarding_facts.py` | 35 | — | read_facts(L15), suggested_name(L30) | 4 |
| `agent/onboarding_record.py` | 213 | — | on_ended(L31), _reader(L35), load(L43), _announce(L52), _transition(L58), _close_install_flag(L92) (+8) | 8 |
| `agent/onboarding_session.py` | 96 | — | builds_onboarding(L10), keeps_toolsets(L14), with_onboarding(L19), onboarding_toolsets(L28), onboarding_chat_toolsets(L39), carry_onboarding_toolset(L53) (+3) | 5 |
| `agent/onboarding_text.py` | 392 | — | ui_language(L53), greeting(L62), question(L66), facts_block(L102), opening_prompt(L116), _preview_line(L186) (+17) | 3 |
| `agent/oneshot.py` | 122 | — | _truncate(L24), _commit_message_template(L43), render_template(L72), run_oneshot(L80), _strip_code_fence(L115) | 1 |
| `agent/oneshot_footprint.py` | 80 | — | is_single_query_session(L33), agent_is_oneshot(L63), oneshot_tool_schemas(L73) | 3 |
| `agent/opencode_affinity.py` | 150 | — | opencode_transport(L33), is_opencode_target(L60), resolve_affinity_key(L81), opencode_session_headers(L92), custom_provider_session_affinity_headers(L114), merge_session_affinity_headers(L131) | 6 |
| `agent/outbound_webhooks.py` | 346 | WebhookTarget(L56-69), _NoRedirectHandler(L304-309) | register_from_config(L72), iter_configured_targets(L111), flush(L125), re_register_config_hooks(L134), reset_for_tests(L148), _parse_single_target(L160) (+6) | 8 |
| `agent/output_budget_timeout.py` | 26 | — | output_budget_hops(L17), output_budget_stale_multiplier(L23) | 0 |
| `agent/periodic_scheduler.py` | 164 | ScheduledHandle(L38-60), PeriodicScheduler(L63-156) | schedule(L162) | 0 |
| `agent/persisted_turn_receipt.py` | 65 | — | committed_row_id(L15), persisted_turn_receipt(L20) | 1 |
| `agent/pet/__init__.py` | 17 | — | — | 2 |
| `agent/pet/constants.py` | 101 | PetState(L56-65) | clamp_scale(L32), cols_for_scale(L46), resolve_cols(L51), state_aliases_for(L83), state_rows_for_grid(L89), state_row_index(L98) | 0 |
| `agent/pet/generate/__init__.py` | 14 | — | — | 2 |
| `agent/pet/generate/atlas.py` | 621 | — | _median(L47), _median_box_size(L52), _blank(L57), _place(L61), _clear_region(L68), _load_rgba(L73) (+36) | 1 |
| `agent/pet/generate/imagegen.py` | 230 | GenerationError(L29-30), SpriteProvider(L34-40) | _discover(L43), _available(L52), _managed_krea_model(L60), _candidate(L73), resolve_provider(L90), list_sprite_providers(L133) (+3) | 6 |
| `agent/pet/generate/orchestrate.py` | 286 | HatchResult(L49-56) | _unlink_quietly(L59), _harden_transparency(L64), _run_parallel(L85), generate_base_drafts(L104), _humanize_image_error(L164), _generate_row(L171) (+1) | 3 |
| `agent/pet/generate/prompts.py` | 160 | — | style_hint(L71), _spacing_spec(L78), build_base_prompt(L102), build_row_prompt(L121) | 0 |
| `agent/pet/manifest.py` | 130 | ManifestEntry(L69-90), ManifestError(L93-94) | clear_cache(L32), _cache_is_warm(L38), prefetch(L42), fetch_manifest(L97), find_entry(L127) | 1 |
| `agent/pet/render.py` | 184 | PetRenderer(L124-177) | resolve_mode(L42), _frame_is_blank(L60), _raw_frames(L65), _frames_for(L82), state_frame_counts(L92), _fit_frames_to_cell_grid(L99) (+2) | 2 |
| `agent/pet/state.py` | 57 | — | todos_all_done(L15), derive_pet_state(L23) | 1 |
| `agent/pet/store.py` | 337 | PetStoreError(L34-35), InstalledPet(L39-55) | _ensure_dir(L58), pets_dir(L63), _thumb_path(L68), _read_pet_json(L73), _write_pet_json(L82), _resolve_spritesheet(L86) (+16) | 4 |
| `agent/plan_limits.py` | 328 | ModelSuggestion(L41-48), CreditsOption(L52-59), LimitHit(L63-80) | cached_pricing(L85), _billed_elsewhere(L97), is_free(L106), model_label(L120), blocking_gauge(L128), is_blocked(L139) (+12) | 7 |
| `agent/plan_prompt.py` | 71 | — | build_plan_prompt(L60) | 0 |
| `agent/plan_snapshot_sync.py` | 113 | — | _profile_key(L29), _snapshot_full_ids(L34), plan_snapshot_is_stale(L43), _refresh(L59), sync_plan_snapshot(L76) | 6 |
| `agent/plugin_live_notes.py` | 79 | — | _queued(L25), queue_plugin_notice(L30), pop_plugin_notices(L38), attach_to_tool_message(L49), keep_after_turn_budget(L61), _append(L74) | 2 |
| `agent/plugin_llm.py` | 640 | PluginLlmTextInput(L25-29), PluginLlmImageInput(L33-41), PluginLlmUsage(L49-57), PluginLlmCompleteResult(L61-69), PluginLlmStructuredResult(L73-86), _TrustPolicy(L90-104) (+2) | _coerce_allowlist(L112), _resolve_trust_policy(L121), _denied(L148), _gate_ref_override(L153), _check_overrides(L170), _resolve_task_ownership(L184) (+16) | 4 |
| `agent/plugin_session_fork.py` | 614 | PluginForkHandle(L75-126), _ForkJob(L130-153) | fork_tool_allowlist(L51), current_turn_origin(L69), _bounded_int(L166), _clamped_timeout(L173), _resolve_task_cfg(L181), start_session_fork(L193) (+22) | 20 |
| `agent/plugin_stream_hooks.py` | 177 | _ConsumerDispatcher(L27-31) | _callback_name(L38), _put_drop_oldest(L42), _worker(L60), _registered_callbacks(L86), _stop_dispatcher(L95), _start_dispatcher(L101) (+6) | 3 |
| `agent/portal_tags.py` | 95 | — | _reset_var(L32), set_affinity_scope(L41), reset_affinity_scope(L46), get_affinity_scope(L51), set_conversation_context(L55), reset_conversation_context(L64) (+4) | 1 |
| `agent/prepared_compaction.py` | 569 | _Miss(L84-95), _Window(L106-110), PreparedSummary(L114-119), _PendingPass(L122-148), PreparedCompaction(L226-522) | _record(L98), _message_identity(L151), prefix_identities(L176), _mismatch(L181), _worker_copy(L202), _blocked_for_platform(L214) (+4) | 9 |
| `agent/prepared_scopes.py` | 94 | — | scope_generation(L47), _current_task(L53), prepared_for(L60), remember_prepared(L80) | 3 |
| `agent/primary_auth_fallback.py` | 178 | PrimaryAuthFailure(L23-30) | primary_auth_failure_from_exc(L39), attach_primary_auth_failure(L58), route_snapshot(L71), failure_for_route(L78), set_pending_primary_auth_failure(L90), take_pending_primary_auth_failure(L94) (+3) | 5 |
| `agent/primary_runtime_snapshot.py` | 84 | — | _snapshot_primary_runtime(L16), _build_primary_runtime_snapshot(L49) | 1 |
| `agent/process_bootstrap.py` | 357 | _HappyEyeballsSyncBackend(L40-70), _OpenAIProxy(L119-131), _SafeWriter(L134-169) | _uses_codex_cloud_transport(L73), _enable_happy_eyeballs(L77), enable_happy_eyeballs_on_client(L89), _load_openai_cls(L111), _get_proxy_from_env(L172), _get_proxy_for_base_url(L178) (+6) | 5 |
| `agent/process_transport.py` | 49 | — | is_local_server(L15), waits_like_local(L23), implicit_non_stream_stale_timeout(L31) | 3 |
| `agent/prompt_builder.py` | 1807 | — | _get_context_file_read_timeout(L45), _read_text_with_timeout(L53), _scan_context_content(L84), _find_git_root(L113), _exists_or_denied(L120), _is_file_or_denied(L127) (+62) | 20 |
| `agent/prompt_cache_boundary.py` | 58 | — | register_stable_prefix(L26), find_stable_prefix(L39) | 0 |
| `agent/prompt_cache_clock.py` | 903 | CacheEvent(L81-99), CacheWindow(L103-110), _Ctx(L114-120), _Verdict(L124-127) | _block_marker_ttls(L133), _list_field(L143), _marker_ttl(L148), _wire_field(L158), attempt_facts(L163), record_attempt_sent(L176) (+60) | 14 |
| `agent/prompt_cache_lifecycle/__init__.py` | 118 | — | — | 4 |
| `agent/prompt_cache_lifecycle/economics.py` | 73 | CacheWarmingDecision(L17-33) | _per_token(L36), evaluate_economics(L40) | 0 |
| `agent/prompt_cache_lifecycle/edge.py` | 171 | EdgeDecision(L21-27), _Spent(L31-36) | human_paced(L39), _context_tokens(L56), _compressor_blocked(L61), _rough_tokens(L73), _compaction_baseline(L80), _grew_enough(L97) (+4) | 6 |
| `agent/prompt_cache_lifecycle/in_flight.py` | 56 | — | in_flight_window(L9), request_split(L33), _carries_marker(L51) | 3 |
| `agent/prompt_cache_lifecycle/replay.py` | 114 | — | has_cache_markers(L14), is_replayable(L30), _requests_effort(L53), replay_output_cap(L66), bounded_chat_replay(L78), _sdk_client_types(L89) (+1) | 1 |
| `agent/prompt_cache_lifecycle/tier.py` | 129 | — | adaptive_start_tier(L40), _remember(L47), _upgraded(L57), _session_upgraded(L62), carry_cache_tier(L74), _paused_past_start_window(L80) (+3) | 3 |
| `agent/prompt_cache_lifecycle/warmer.py` | 1224 | _Run(L100-153), _Budget(L157-169), PromptCacheWarmer(L172-1084) | cache_warming_delay_s(L58), guaranteed_window(L67), learned_window(L80), _stable_prefix_tokens(L1087), _remember_missed_route(L1114), carry_missed_route(L1127) (+10) | 18 |
| `agent/prompt_cache_routes.py` | 264 | — | _path(L58), route_key(L64), _load(L73), _finite(L80), _numbers(L85), _well_formed(L89) (+13) | 5 |
| `agent/prompt_cache_scope.py` | 308 | — | _lineage_root(L26), conversation_id(L43), _agent_source(L75), _conversation_generation(L103), declared_conversation_scope(L123), resolve_prompt_cache_scope(L184) (+7) | 5 |
| `agent/prompt_caching.py` | 538 | PromptCachePlan(L18-22) | envelope_tool_part_cache_markers_supported(L25), is_one_shot_request(L37), _text_part(L52), _apply_cache_marker(L59), _scaffold_parts(L82), _split_unmarked_scaffolds(L90) (+23) | 10 |
| `agent/prompt_refresh.py` | 129 | — | requested_epoch(L27), _applied_epoch(L47), stored_prompt_refresh_epoch(L54), stamp_prompt_epoch(L63), _persist_epoch(L71), rebuild_for_refresh(L88) (+1) | 5 |
| `agent/provider_base.py` | 66 | ProviderBase(L16-40), CatalogProviderBase(L43-66) | — | 0 |
| `agent/provider_error_resets.py` | 108 | — | set_reset_from_retry_after(L17), _duration_string_seconds(L42), _header_reset_seconds(L56), set_reset_from_vendor_headers(L65), set_reset_from_unified_headers(L76), metadata_header(L103) | 2 |
| `agent/provider_media.py` | 148 | — | cache_dir(L31), cache_path(L39), save_bytes(L45), save_b64(L52), save_url(L57), _unlink_quiet(L144) | 2 |
| `agent/provider_projection.py` | 47 | — | splice_provider_projection(L25) | 1 |
| `agent/provider_registry.py` | 210 | ProviderRegistry(L31-176) | lower_key(L23), exact_key(L27), is_available_safe(L179), configured_provider_name(L190) | 3 |
| `agent/provider_route_hooks.py` | 173 | — | _overrides(L35), route_profiles(L39), _freeze(L51), _ask(L59), _failures(L79), _sticky_key(L89) (+6) | 2 |
| `agent/proxy_bypass.py` | 145 | — | first_proxy_env_value(L23), split_host_port(L28), no_proxy_entries(L53), is_loopback_host(L71), loopback_connect_kwargs(L79), loopback_request_kwargs(L86) (+4) | 0 |
| `agent/proxy_sources/__init__.py` | 1 | — | — | 0 |
| `agent/proxy_sources/iron_proxy.py` | 966 | ProxyStatus(L118-135), TokenMapping(L139-146) | _proxy_state_dir_ro(L149), _proxy_state_dir(L154), find_iron_proxy(L162), install_iron_proxy(L180), _verify_checksums_signature(L190), allowlisted_env(L213) (+47) | 5 |
| `agent/rate_limit_credits.py` | 262 | RateLimitCreditsMixin(L35-262) | _response_headers(L19), _pct(L24), _adopt_credits_state(L28) | 6 |
| `agent/rate_limit_tracker.py` | 189 | RateLimitBucket(L24-43), RateLimitState(L47-63) | _safe_float(L66), _safe_int(L73), lower_headers(L80), has_rate_limit_headers(L85), parse_rate_limit_headers(L89), _fmt_count(L111) (+5) | 0 |
| `agent/reactions.py` | 42 | — | detect_reaction(L40) | 0 |
| `agent/reasoning_carriers.py` | 235 | StreamCarriers(L73-108), _WireRoute(L111-118) | declared_carrier_keys(L26), _message_keys(L37), field(L42), thought_signature(L52), carrier_record(L61), _wire_route(L121) (+5) | 3 |
| `agent/reasoning_effort.py` | 327 | — | gemini_top_thinking_level(L100), bare_gemini_model_id(L111), gemini_thinking_config(L122), is_astra_model(L134), codex_supported_efforts(L141), kimi_supported_efforts(L153) (+11) | 2 |
| `agent/reasoning_params.py` | 269 | ReasoningParamsMixin(L89-269) | _cached_probe(L29), unset_reasoning_default(L50) | 13 |
| `agent/reasoning_promotion.py` | 70 | — | answer_in_reasoning_capability(L19) | 4 |
| `agent/reasoning_summaries.py` | 112 | — | separate_glued_reasoning_blocks(L20), streamed_reasoning_detail_text(L41), append_streamed_reasoning_detail(L51), _redact_unsigned_detail(L80), redact_reasoning_fields(L95) | 2 |
| `agent/reasoning_timeouts.py` | 85 | — | get_reasoning_stale_timeout_floor(L72) | 0 |
| `agent/redact.py` | 1972 | RedactingFormatter(L1949-1972) | note_env_policy(L88), note_config_policy(L92), resolve_profile_policy(L96), _redact_enabled(L110), _is_word_start(L394), _is_word_end(L404) (+68) | 22 |
| `agent/redact_approval_display.py` | 59 | — | _escape_approval_run(L34), sanitize_command_for_display(L50) | 0 |
| `agent/redact_browser_input.py` | 260 | _Spans(L89-104), _TypedValues(L153-203) | _literal_end(L30), _skip_comment(L53), _literal_mask(L58), _call_end(L66), _bind(L107), _call_bindings(L114) (+6) | 0 |
| `agent/redact_command_segments.py` | 31 | — | _command_segments(L4) | 0 |
| `agent/redact_connstr.py` | 184 | — | _closes_wrapper(L76), _kv_value_end(L80), _redact_kv_connection_line(L136), _redact_kv_connection_strings(L180) | 0 |
| `agent/redact_control_split.py` | 160 | — | _strip_shadow(L33), mask_control_split_tokens(L54), _candidate_spans(L95), _iter_with_swallowed(L124), _union(L141), mask_prefix_matches(L152) | 0 |
| `agent/redact_credential_stores.py` | 125 | — | aws_credential_process_keys(L28), outside_spans(L35), redact_credential_store_lines(L86) | 0 |
| `agent/redact_db_url.py` | 69 | — | _is_userinfo_placeholder(L20), _is_template_value(L44), _mask_query_params(L50), redact_db_url_query_passwords(L67) | 0 |
| `agent/redact_discord.py` | 64 | — | _mfa_left_ok(L37), _is_discord_token(L44), _redact_discord_tokens(L54) | 0 |
| `agent/redact_headers.py` | 371 | — | _is_reference(L57), is_reference_value(L64), _reference_at(L69), redact_authorization_headers(L96), _redact_inline_secret_header(L245), _redact_header_line_value(L255) (+7) | 1 |
| `agent/redact_hermes_home.py` | 29 | — | _is_under_hermes_home(L6) | 2 |
| `agent/redact_partial_keys.py` | 42 | — | _redact_partial_private_keys(L13) | 0 |
| `agent/redact_pattern_shape.py` | 57 | — | _skip_char_class(L4), _unbounded_quantifier_follows(L12), _pattern_structure(L25) | 0 |
| `agent/redact_phone_policy.py` | 45 | — | chat_keeps_phone_numbers(L20), redact_for_chat_egress(L38), redact_assistant_reply(L43) | 3 |
| `agent/redact_secret_sources.py` | 191 | _Applied(L61-64) | _worth_registering(L74), _pem_texts(L88), _multiline_fragments(L112), _exact_forms(L125), publish_secret_source_values(L139), _registered(L155) (+2) | 2 |
| `agent/redact_spaced_cfg.py` | 108 | — | _patterns(L24), _key_names_secret(L42), _is_code_expression(L59), _quoted_value_is_secret(L75), redact_spaced_cfg_assignments(L88) | 1 |
| `agent/redact_structured.py` | 90 | — | _redact(L14), redact_structured(L20), _walk(L37), _redact_leaf(L58), _settled(L85) | 1 |
| `agent/redact_vault_values.py` | 72 | — | vault_scope(L26), register_vault_redaction_value(L31), clear_vault_redaction_values(L51), vault_values(L57), redact_registered_vault_values(L65) | 1 |
| `agent/redact_zhipu.py` | 12 | — | — | 0 |
| `agent/redaction/__init__.py` | 14 | — | — | 0 |
| `agent/redaction/cdp_path.py` | 39 | — | mask_cdp_path_tokens(L17), redact_cdp_url(L22) | 1 |
| `agent/redaction/exact_stream.py` | 234 | _Plan(L176-192), ExactValueStreamScrubber(L195-234) | _scope(L35), _values(L42), _registered(L49), _pairs(L55), _mask(L63), _scrub(L70) (+7) | 2 |
| `agent/redaction/field_dumps.py` | 56 | — | redact_labelled_fields(L31) | 2 |
| `agent/relay_compaction.py` | 93 | — | _turn_target(L28), _session_target(L37), _resolve_target(L47), compaction_target_available(L67), emit_compaction_mark(L72) | 1 |
| `agent/relay_cwd.py` | 91 | — | _clean_cwd(L13), _recorded_cwd(L20), resolve_relay_scope_cwds(L28) | 4 |
| `agent/relay_llm.py` | 964 | _ManagedAttempt(L55-172), ManagedLlmStream(L300-597), AnthropicStreamAccumulator(L606-678) | _api_mode(L38), _relay_operation_name(L42), _relay_metadata(L48), _current_session_id(L175), execute(L181), execute_async(L199) (+24) | 1 |
| `agent/relay_runtime.py` | 1440 | _Lazy(L43-57), _RelayPluginConfigurationLoadError(L160-161), RelaySession(L225-240), RelayOperationLease(L270-288), _ProcessRelayPluginConfiguration(L291-392), RelayRuntime(L399-838) (+6) | _new_scope_op_executor(L60), runtime_metadata(L71), _scope_input(L76), _run_on_daemon_thread(L81), pop_relay_scope(L104), pop_relay_scope_if_top(L118) (+26) | 4 |
| `agent/relay_tools.py` | 106 | — | execute(L16), _jsonable(L73), _json_equal(L96), _run_awaitable(L103) | 1 |
| `agent/repetition_guard.py` | 194 | RunawayStreamWatch(L163-194) | is_repetition_dominated(L53), _window_count_dominated(L73), _periodic_run_dominated(L87), _expand_run(L129), is_runaway_repetition(L141), _line_repetition_dominated(L157) | 0 |
| `agent/replay_cleanup.py` | 246 | — | is_interrupted_tool_result(L40), _call_name(L62), _call_id(L66), _any_side_effecting(L70), _orphan_recovery(L74), strip_interrupted_tool_tails(L81) (+5) | 4 |
| `agent/replayed_reasoning.py` | 65 | — | strip_opaque_replay_items(L27), codex_reasoning_replay_tokens(L38), _legacy_tokens(L52), signed_thinking_replay_tokens(L61) | 1 |
| `agent/request_compat.py` | 109 | RequestCompat(L23-27) | request_compat_inputs(L10), _model_declarations(L30), _validated_declarations(L37), stream_usage_policy(L66), apply_stream_policy(L77), resolve_request_compat(L85) | 4 |
| `agent/retry_utils.py` | 243 | — | parse_retry_after_seconds(L30), _quota_reset_seconds(L95), _resets_in_seconds(L100), _resets_at_seconds(L107), format_reset_window(L148), reset_delay_from_message(L154) (+6) | 0 |
| `agent/review_engine.py` | 195 | — | _message_text(L38), snapshot_recent_messages(L50), collect_parent_loaded_skills(L70), build_review_task(L99), _load_review_credentials_cfg(L139), start_review(L158) (+1) | 2 |
| `agent/review_idle_queue.py` | 233 | _PendingReview(L63-71), ReviewIdleQueue(L74-202) | defer_mode(L31), defer_max_age_s(L37), review_targets_managed_local(L45), _managed_server_idle(L205) | 3 |
| `agent/review_signals.py` | 64 | ReviewSignals(L22-30) | _read_only(L18), skill_review_due(L33), background_review_enabled(L43), build_review_signals(L53) | 1 |
| `agent/route_binding.py` | 192 | RouteEntryClient(L18-26) | resolve_route_entry_client(L29), bind_route_entry(L63), reinstall_runtime_snapshot(L134), reinstall_primary_runtime(L177) | 13 |
| `agent/route_verdicts.py` | 101 | — | reset_route_verdicts(L28), reset_route_verdicts_if_moved(L39), snapshot_route_verdicts(L54), apply_route_verdicts(L59), route_endpoint(L64), route_visit(L70) (+4) | 2 |
| `agent/runtime_cwd.py` | 122 | — | _is_install_tree(L30), set_session_cwd(L40), clear_session_cwd(L45), scoped_session_cwd(L49), reset_session_cwd(L59), scope_terminal_cwd(L64) (+4) | 2 |
| `agent/runtime_scope.py` | 244 | — | _same_home(L39), _identity(L44), _refuse_inside_hosted(L48), scope_for_profile(L62), bind_state(L76), _bind_whole_profile(L156) (+6) | 7 |
| `agent/runtime_self_protection.py` | 481 | _DirectoryChange(L246-256), _ShellWalk(L411-463) | _normalize_path(L76), _pyvenv_home(L110), _protected_snapshot(L126), _protected(L154), _overlaps(L158), split_entry(L166) (+12) | 1 |
| `agent/runtime_session_child.py` | 57 | ChildSessionStore(L20-41) | reserve_child_store(L44) | 2 |
| `agent/runtime_session_compression.py` | 165 | RuntimeSessionCompressionMixin(L17-165) | _handoff_rows(L4) | 2 |
| `agent/runtime_session_lifecycle.py` | 93 | RuntimeSessionLifecycleMixin(L8-93) | — | 0 |
| `agent/runtime_session_store.py` | 629 | WorkerPersistenceError(L71-72), WorkerRPCRefused(L75-81), WorkerOwnerUnavailable(L84-85), WorkerReceiptTimeout(L88-93), _OwnerLink(L126-161), WorkerRPC(L164-254) (+1) | is_worker_process(L34), _worker_rpc_patience_s(L57), apply_row_annotations(L62), _caller_summary(L96), call_off_event_loop(L108) | 12 |
| `agent/safe_worker_policy.py` | 80 | _SafeWorkerPolicy(L20-24) | _bind_safe_worker_policy(L35), _bind_worker_config(L45), _bind(L52), _current_policy(L66), safe_worker_enabled(L72), worker_config_snapshot(L77) | 0 |
| `agent/sdk_transform_bypass.py` | 80 | — | _is_plain_json_data(L29), bypass_sdk_request_transform(L40), bypass_chat_sdk_request_transform(L69) | 0 |
| `agent/search_policy.py` | 34 | — | — | 0 |
| `agent/secret_scope.py` | 583 | UnscopedSecretError(L162-187) | set_multiplex_active(L39), set_multiplex_context(L66), reset_multiplex_context(L72), is_multiplex_active(L76), serves_routed_profile(L81), override_names_routed_home(L99) (+25) | 8 |
| `agent/secret_sources/__init__.py` | 19 | — | — | 1 |
| `agent/secret_sources/_cache.py` | 193 | CachedFetch(L42-49), DiskCache(L106-159), SecretCache(L162-193) | fingerprint(L36), resolve_cache_home(L52), current_cache_path(L61), remove_cache_file(L69), entry_from_payload(L78), atomic_write_json(L92) | 2 |
| `agent/secret_sources/base.py` | 280 | ErrorKind(L65-78), FetchResult(L104-124), SecretSource(L138-201) | set_source_environment(L38), reset_source_environment(L43), get_source_environment(L47), source_child_env(L53), classify_cli_error(L86), coerce_float(L95) (+5) | 1 |
| `agent/secret_sources/bitwarden.py` | 596 | BitwardenConfigError(L90-91), BwsCommandError(L209-215), BitwardenSource(L508-587) | _cache_key_str(L59), _encrypted_disk_cache_path(L70), _current_encrypted_disk_cache_path(L74), validate_project_id(L94), validate_server_url(L107), apply_server_url_to_env(L137) (+14) | 3 |
| `agent/secret_sources/command.py` | 193 | CommandSource(L135-193) | _is_windows(L41), _log(L45), unquote_dotenv_value(L49), _run_helper(L61), _parse_dotenv_map(L122) | 1 |
| `agent/secret_sources/onepassword.py` | 352 | OnePasswordSource(L283-343) | _disk_key_str(L57), _classify_op_error(L81), _validate_references(L85), _auth_fingerprint(L101), _refs_fingerprint(L112), find_op(L116) (+8) | 5 |
| `agent/secret_sources/registry.py` | 427 | AppliedVar(L55-64), SourceReport(L68-78), ApplyReport(L82-91), _Applier(L308-361) | _validate_source(L97), register_source(L112), get_source(L142), snapshot_registration(L147), restore_registration(L153), list_sources(L160) (+12) | 3 |
| `agent/served_model.py` | 68 | — | served_model_from_headers(L24), install_served_model_capture(L35), result_model_fields(L59) | 0 |
| `agent/session_activity.py` | 149 | ActivityProvenance(L24-33), AwakeIdleMeter(L121-149) | is_terminal_compression_provenance(L55), bound_activity_description(L60), normalize_activity_provenance(L66), format_iteration_progress(L76), reset_session_activity_persist_window(L91), build_activity_snapshot(L97) | 1 |
| `agent/session_client_env.py` | 170 | — | configured_names(L41), _travels(L48), client_env_rules(L57), _kept(L67), collect_client_env(L72), normalise_client_env(L79) (+7) | 1 |
| `agent/session_persistence.py` | 614 | SessionPersistenceMixin(L490-614) | _safe_session_filename_component(L43), _override_replaces_content(L53), _content_with_turn_override(L64), durable_user_row_content(L74), _summary_display_kind(L87), _persist_lock(L102) (+12) | 15 |
| `agent/session_source.py` | 72 | — | create_surface(L33), session_source_for(L39), turn_daybreak_surface(L50), is_attended(L61) | 3 |
| `agent/shell_hooks.py` | 863 | _ToolMatcherMixin(L110-137), ShellHookSpec(L141-149) | _home_key(L68), _forget_home_registrations(L72), _entry_matches(L79), _utc_now_iso(L83), _payload_fields(L87), register_from_config(L154) (+44) | 11 |
| `agent/side_question.py` | 175 | — | trim_snapshot_for_fork(L47), render_history_for_side_question(L62), _side_question_task_config(L91), _answer_via_fork(L102), _answer_via_oneshot(L136), answer_side_question(L147) | 4 |
| `agent/side_question_lease.py` | 203 | _Lease(L41-45) | _consented_plugin_loaded(L52), _purge_locked(L66), is_unattended_turn(L76), issue_command_token(L82), issue_side_question_token(L97), _redeemable(L130) (+3) | 4 |
| `agent/side_question_request.py` | 291 | SideQuestionCapture(L39-51), _Audit(L62-66) | runtime_key(L54), _agent_provider_refusal(L69), has_server_side_tools(L90), _build_fork(L107), _send(L125), _answer_text(L205) (+2) | 14 |
| `agent/skill_bundles.py` | 213 | — | _bundles_dir(L29), _iter_bundle_files(L35), _bundles_sig(L40), _load_bundle_file(L53), scan_bundles(L86), get_skill_bundles(L107) (+8) | 4 |
| `agent/skill_commands.py` | 934 | — | _skills_off(L71), slugify_skill_name(L79), append_user_instruction(L86), skills_loaded_by_scaffold(L105), _resolve_skill_commands_platform(L123), _resolve_skill_commands_home(L139) (+36) | 16 |
| `agent/skill_preprocessing.py` | 159 | — | load_skills_config(L24), substitute_template_vars(L36), run_inline_shell(L47), expand_inline_shell(L92), _is_community_hub_skill(L102), preprocess_skill_content(L145) | 8 |
| `agent/skill_utils.py` | 920 | — | is_excluded_skill_path(L38), is_skill_support_path(L45), yaml_load(L62), parse_frontmatter(L71), skill_matches_platform_list(L94), skill_matches_platform(L109) (+54) | 12 |
| `agent/skills_index_delta.py` | 138 | — | _row_name(L38), index_entries(L44), _render(L58), _parse(L71), _announced(L89), stage_skills_index_note(L102) | 2 |
| `agent/sleep_clock.py` | 57 | SleepWatch(L42-57) | _windows_unbiased_clock(L18) | 0 |
| `agent/ssl_verify.py` | 485 | — | install_truststore(L38), _stat_identity(L72), _openssl_trust_signature(L82), _memoize_openssl_bundle_reload(L100), _coerce_insecure(L139), _stdlib_ssl_context_class(L151) (+11) | 2 |
| `agent/status_output.py` | 288 | StatusOutputMixin(L37-288) | deliver_kept_startup_notices(L18) | 10 |
| `agent/stream_delivery.py` | 509 | HandoffStreamHold(L58-85), StreamDeliveryMixin(L135-509) | withhold_held_row(L24), publish_held_final_row(L43), _handoff_hold(L88), _feed_handoff_hold(L96), settle_handoff_hold(L101), _codex_commentary_texts(L114) | 4 |
| `agent/stream_diag.py` | 243 | — | stream_diag_init(L25), stream_diag_capture_response(L36), flatten_exception_chain(L58), _diag_fields(L79), log_stream_retry(L109), emit_stream_drop(L146) (+4) | 1 |
| `agent/stream_max_lifetime.py` | 74 | StreamLifetimeExceeded(L40-49), StreamLifetime(L52-73) | resolve_stream_max_lifetime(L20) | 1 |
| `agent/stream_single_writer.py` | 38 | — | claim_stream_writer(L18), stream_writer_is_current(L23), _fence_call(L30) | 0 |
| `agent/subagent_lifecycle.py` | 470 | SubagentLifecycleError(L32-33), SubagentState(L36-45), SubagentLaunchRequest(L49-61), SubagentHandle(L65-85), SubagentStatus(L89-93), SubagentTerminalState(L97-102) (+6) | bind_subagent_parent(L166), get_active_subagent_parent(L186), _opt_str(L192), _session_id_of(L196), _clip(L200), _handle_is_well_formed(L236) (+2) | 6 |
| `agent/subagents/__init__.py` | 25 | — | — | 0 |
| `agent/subagents/auto_resume.py` | 601 | — | enabled(L56), _deadline_s(L63), _first_stopped_at(L71), _hhmm(L75), give_up_reason(L79), promise(L93) (+36) | 14 |
| `agent/subagents/background.py` | 1422 | — | _scope(L118), _ledger_exists(L123), _ledger(L129), _ledger_reader(L138), _capture_routing_origin(L144), _persist_dispatch(L155) (+68) | 19 |
| `agent/subagents/batch.py` | 553 | _Batch(L31-71) | _announce_batch(L74), _capture_origin(L80), _report_child_done(L97), _record_finished_child(L119), _waiting_on_resume(L128), _release_unstarted_child(L133) (+14) | 19 |
| `agent/subagents/child_run.py` | 1331 | _Heartbeat(L346-420), _SchemaOutcome(L615-619), _ChildRun(L884-1331) | _reserve_child_transcript(L44), _num(L70), _str_or_none(L74), _tier_in_effect(L77), _route_report(L93), _fabricated_entry(L110) (+28) | 31 |
| `agent/subagents/config.py` | 675 | ResolvedReasoning(L554-559) | _subagent_auto_deny(L37), _subagent_auto_approve(L45), _get_subagent_approval_callback(L50), _knob(L56), _warn_once(L68), _get_oneshot_max_children(L74) (+30) | 10 |
| `agent/subagents/continuation.py` | 258 | — | _claim_resume(L33), _release_resume(L55), _transcript_store(L65), _conversation(L82), _refusal(L89), _durable_spec(L108) (+4) | 16 |
| `agent/subagents/live_log.py` | 334 | LiveTranscriptWriter(L91-212) | live_transcript_root(L40), _best_effort(L55), _one_line(L63), _redact(L71), _joined(L83), _dump_json(L87) (+6) | 2 |
| `agent/subagents/output_schema.py` | 116 | — | coerce_output_schema(L19), append_output_contract(L45), extract_json_candidate(L60), validate_output(L87), build_retry_message(L109) | 0 |
| `agent/subagents/prefix_gate.py` | 82 | PrefixCacheGate(L41-82) | _route_key(L23), _caches_prompts(L27), _first_response_started(L32), _stop_requested(L37) | 0 |
| `agent/subagents/progress.py` | 475 | DelegateEvent(L98-106), _ChildProgressRelay(L321-455) | _quiet(L21), _safe_progress(L33), _clean_error_text(L39), describe_subagent_failure(L50), _format_duration(L60), format_subagent_failure_line(L66) (+10) | 10 |
| `agent/subagents/recovery_hints.py` | 71 | — | transcript_tail(L25), transcript_tails(L41), git_state_hint(L45) | 1 |
| `agent/subagents/redaction.py` | 214 | _ParentCopy(L55-62) | parent_copy(L65), redact_child_text(L74), _redact_field(L86), redact_child_value(L105), redact_summary(L127), redact_child_result(L154) (+1) | 2 |
| `agent/subagents/registry.py` | 371 | — | get_subagent_attribution(L29), set_spawn_paused(L40), is_spawn_paused(L47), _register_subagent(L51), _unregister_subagent(L59), _mark_subagent_resumable(L96) (+12) | 5 |
| `agent/subagents/results.py` | 440 | — | _stringify_tool_content(L17), _looks_like_error_output(L35), _extract_output_tail(L54), _sanitize_tool_target(L86), _sanitize_targets(L111), _input_summary(L122) (+15) | 9 |
| `agent/subagents/resumable.py` | 782 | — | _settings(L49), classify(L60), _db_path_for(L84), _write(L100), _as_record(L119), _row(L127) (+47) | 15 |
| `agent/subagents/routes.py` | 349 | TaskRoute(L31-56) | _active_provider(L59), _declared_parameters(L64), schema_extension(L85), _param_error(L100), _clean_route(L107), _profile_home(L115) (+13) | 16 |
| `agent/subagents/sessions.py` | 89 | — | stored_child_session(L17), _lineage_reader(L42), _continues(L77), _delegated_from(L86) | 0 |
| `agent/subagents/spawn.py` | 733 | — | _parent_live_home(L66), _normalize_role(L101), _open_child_session_db(L112), _open_child_persistence(L150), _apply_child_cache_ttl(L157), _child_compression_cap_tokens(L168) (+10) | 30 |
| `agent/subagents/toolsets.py` | 131 | — | _is_mcp_toolset_name(L26), _expand_parent_toolsets(L39), _strip_blocked_tools(L64), _blocked_toolsets_for_role(L75), _resolve_child_toolsets(L85) | 4 |
| `agent/subagents/tuning.py` | 81 | — | without_service_tier(L16), _offered_tier_overrides(L30), task_service_tier(L44), pin_child_service_tier(L75) | 3 |
| `agent/subagents/worker_ledger.py` | 82 | WorkerDelegationLedger(L39-82) | bind_worker_delegation_store(L15), worker_ledger(L25), require_ledger_owner(L34) | 2 |
| `agent/subagents/worktree.py` | 260 | — | _run_git(L28), local_backend_active(L38), resolve_repo_root(L50), _ensure_gitignore_entry(L63), create_subagent_worktree(L76), _base_payload(L109) (+5) | 8 |
| `agent/subdirectory_hints.py` | 348 | SubdirectoryHintTracker(L148-348) | _digest(L36), _containment_root(L40), _resolved_hint_target(L52), _first_hint_file(L83), _nav_targets(L108), _is_home_like_working_dir(L135) | 5 |
| `agent/subscription_view.py` | 327 | CurrentSubscription(L27-39), SubscriptionTier(L43-54), SubscriptionChangePreview(L58-71), SubscriptionState(L75-106) | _tier_id(L112), _parse_current(L117), _coalesce(L134), _parse_tier(L139), subscription_change_preview_from_payload(L154), subscription_state_from_payload(L172) (+9) | 3 |
| `agent/surface_switch.py` | 140 | — | split_runtime_boundary(L31), runtime_host_value(L39), identity_line_value(L53), _last_announced_surface(L64), note_inert_pinned_tools(L83), stage_surface_switch_note(L103) | 4 |
| `agent/system_prompt.py` | 917 | — | _model_gate(L42), _resolve_platform_hint(L56), _tui_embedded_pane_clarifier(L79), _plugin_session_info(L87), _ambient_plugin_profile_name(L103), _active_profile_name(L108) (+37) | 24 |
| `agent/terminal_approval_batch.py` | 328 | _CancelledPreparation(L23-24), _TerminalSlot(L27-92), _TerminalBatch(L95-149) | prepare_current_terminal(L152), bind_prepared_dispatch(L158), take_prepared_call(L192), approval_published(L205), register_prepared_approval(L211), consume_prepared_guard(L219) (+5) | 8 |
| `agent/terminal_env_provider.py` | 153 | TerminalEnvironmentProvider(L20-153) | — | 1 |
| `agent/terminal_env_registry.py` | 85 | — | _reject_builtin_collision(L32), plugin_backend_names(L48), provider_flag(L53), plugin_strip_env_keys(L71) | 2 |
| `agent/terminal_image.py` | 476 | InlineImage(L389-402) | _is_wezterm(L32), detect_terminal_graphics(L36), supports_iterm_images(L55), probe_vscode_images(L74), supports_kitty_placeholders(L124), _png_b64(L129) (+18) | 1 |
| `agent/think_scrubber.py` | 188 | StreamingThinkScrubber(L32-188) | — | 0 |
| `agent/thinking_timeout_guidance.py` | 51 | — | is_thinking_timeout(L21), build_thinking_timeout_guidance(L38) | 2 |
| `agent/thread_scoped_output.py` | 128 | _RoutingState(L29-35), _ThreadRoutingStream(L38-87) | _ensure_installed(L90), thread_scoped_silence(L118) | 0 |
| `agent/timeout_error_summary.py` | 63 | — | _timeout_phase(L29), summarize_timeout_error(L48) | 0 |
| `agent/title_generator.py` | 977 | — | wait_for_title_upgrades(L33), _title_config(L172), _title_language(L178), _auto_title_enabled(L186), _model_title_upgrade_enabled(L195), title_upgrade_must_wait_for_turn(L205) (+40) | 14 |
| `agent/tool_call_batches.py` | 116 | — | expand_local_tool_batches(L15), replace_native_tool_blocks(L64), prune_native_tool_blocks(L74), _anthropic_tool_id(L93), _bedrock_tool_id(L97), _anthropic_children(L102) (+1) | 7 |
| `agent/tool_dispatch_helpers.py` | 614 | — | _context_pruned_argument_paths(L72), _is_destructive_command(L105), _extend_tool_timeout(L110), _requires_extended_tool_deadline(L120), _is_mcp_tool_parallel_safe(L127), _peel_bridge_call(L140) (+22) | 11 |
| `agent/tool_executor.py` | 2000 | _BatchAbandoned(L180-182), _ToolCallRef(L287-334), _ParsedCall(L447-458), _ManagedToolResult(L471-477), _ToolTimeoutResult(L480-481), _ToolCancelledResult(L484-486) (+6) | _noop_release_skill_view(L69), _tc_name(L89), _record_persisted_path_for_stub(L93), _ensure_file_checkpoint(L107), _budget_for_agent(L129), _authorization_gate_lock_timeout(L155) (+49) | 41 |
| `agent/tool_executor_deadline.py` | 33 | — | declared_deadline_floor(L11), deadline_with_floor(L19), batch_deadline(L27) | 1 |
| `agent/tool_guardrails.py` | 820 | LoopCapConfig(L111-123), ToolCallGuardrailConfig(L127-163), IdenticalCallObservation(L167-175), ToolCallSignature(L179-191), ToolGuardrailDecision(L195-217), ToolCallGuardrailController(L338-664) | is_stall_guard_repeatable(L98), _is_non_interactive_platform(L103), _canonical_json(L220), canonical_tool_args(L224), classify_tool_failure(L231), toolguard_synthetic_result(L667) (+16) | 4 |
| `agent/tool_history_as_text.py` | 52 | — | _text_of(L16), tool_history_for_request(L29) | 0 |
| `agent/tool_snapshot.py` | 491 | — | _def_name(L27), _agent_tool_defs(L31), agent_tool_names(L35), _resolve_refresh_toolsets(L40), _tool_defs_content_changed(L58), _drop_session_tools(L68) (+18) | 14 |
| `agent/trace_upload.py` | 269 | TraceRedactionError(L41-42) | _now_iso(L47), _redact(L51), _text_block(L63), _part_to_block(L67), _content_to_blocks(L77), _parse_tool_args(L84) (+10) | 5 |
| `agent/trajectory.py` | 115 | — | _redact_text(L20), _redact_json(L33), _redact_field(L47), redact_trajectory_value(L57), convert_scratchpad_to_think(L68), has_incomplete_scratchpad(L75) (+2) | 1 |
| `agent/transcript_repair.py` | 69 | — | sync_flushed_message_markers(L45) | 2 |
| `agent/transcription_provider.py` | 66 | TranscriptionProvider(L19-48), TranscriptionStreamSession(L51-66) | — | 1 |
| `agent/transcription_registry.py` | 38 | — | _warn_builtin_collision(L21) | 3 |
| `agent/transports/__init__.py` | 56 | — | register_transport(L21), get_transport(L26), _discover_transports(L35), registered_api_modes(L44) | 1 |
| `agent/transports/anthropic.py` | 144 | AnthropicTransport(L39-139) | _unprefix_oauth_tool_name(L12) | 7 |
| `agent/transports/base.py` | 53 | ProviderTransport(L12-53) | — | 1 |
| `agent/transports/bedrock.py` | 90 | BedrockTransport(L13-85) | — | 4 |
| `agent/transports/chat_completions.py` | 720 | ChatCompletionsTransport(L450-715) | _rename_tool_search_bridge_for_xai(L49), _static_prompt_instructions(L62), _add_prompt_cache_key(L76), _has_positive_completion_tokens(L121), router_timeout_shim_may_follow(L130), is_router_timeout_shim(L135) (+16) | 16 |
| `agent/transports/codex.py` | 995 | ResponsesApiTransport(L642-989) | _cache_scope_from_session_id(L32), _bounded_prompt_cache_key(L51), _bound_prompt_cache_key_field(L59), _merge_extra_headers(L69), _is_opencode_responses_backend(L112), _is_perplexity_responses_backend(L129) (+21) | 15 |
| `agent/transports/codex_app_server.py` | 381 | CodexAppServerError(L28-36), CodexAppServerTransportError(L39-47), CodexAppServerClient(L83-350) | _snapshot_descendants(L53), _reap_snapshotted(L62), parse_codex_version(L353), check_codex_binary(L359) | 5 |
| `agent/transports/codex_app_server_session.py` | 849 | TurnResult(L44-60), _ServerRequestRouting(L186-190), CodexThreadResumeError(L193-199), CodexAppServerSession(L208-782) | _first_scope_id(L68), _notification_scope_ids(L78), _notification_belongs_to_turn(L90), _image_part_to_turn_input(L110), _build_turn_input(L128), _classify_oauth_failure(L176) (+6) | 6 |
| `agent/transports/codex_event_projector.py` | 171 | ProjectionResult(L34-39), CodexEventProjector(L42-171) | _deterministic_call_id(L18), _format_tool_args(L23), _dict_args(L28) | 0 |
| `agent/transports/hermes_tools_mcp_server.py` | 173 | — | _signature_from_schema(L38), _build_server(L78), main(L144) | 4 |
| `agent/transports/types.py` | 99 | ToolCall(L16-43), Usage(L47-58), NormalizedResponse(L62-88) | build_tool_call(L91), map_finish_reason(L97) | 0 |
| `agent/tts_provider.py` | 114 | TTSProvider(L26-106) | resolve_output_format(L109) | 1 |
| `agent/tts_registry.py` | 36 | — | _warn_builtin_collision(L22) | 3 |
| `agent/turn_api_call.py` | 298 | ApiCallVerdict(L36-43), ApiInterruptVerdict(L167-174), NousRateGuardVerdict(L222-230) | stop_thinking_spinner(L26), _should_stream(L46), perform_api_call(L72), handle_api_interrupt(L177), nous_rate_limit_guard(L233) | 14 |
| `agent/turn_api_error.py` | 461 | ApiErrorVerdict(L34-51), UnrecoveredErrorVerdict(L260-269) | handle_api_error(L54), _is_local_validation_error(L243), settle_unrecovered_error(L272), recover_with_pool_unless_declined(L453) | 13 |
| `agent/turn_api_request.py` | 228 | ApiRequestBuild(L25-35) | _set_extra_header(L38), _apply_user_turn_request_headers(L45), _fire_pre_api_request_hook(L62), build_request_payload(L115), build_api_request(L186) | 11 |
| `agent/turn_author.py` | 108 | — | _clean_text(L25), _bot_flag(L36), bot_author_id(L42), local_origin(L49), parse_turn_author(L59), turn_author_from_env(L89) (+3) | 0 |
| `agent/turn_context.py` | 1561 | PreflightCompressionTimedOut(L432-433), TurnContext(L547-562) | _str_attr(L46), _preflight_request_tokens(L51), _agent_stale_thinking_on_wire(L102), compose_multimodal_context_part(L115), compose_user_api_content(L126), substitute_api_content(L140) (+43) | 48 |
| `agent/turn_context_compaction.py` | 562 | CompactionOutcome(L27-37), IdleAdmission(L171-176) | _clear_overflow_warn(L43), _reset_retry_state_after_compaction(L58), _blocked_compress_reason(L67), _apply_grown_window(L89), _refund_api_call(L103), _reanchor(L116) (+9) | 6 |
| `agent/turn_empty_response.py` | 405 | EmptyResponseVerdict(L67-82) | _latest_user_display_kind(L42), _notification_turn_without_tool_round(L49), add_empty_response_retry_hint(L85), _retry_empty(L105), _terminal_empty(L157), housekeeping_reply_line(L203) (+4) | 8 |
| `agent/turn_explainers.py` | 276 | TurnExplainersMixin(L111-276) | empty_response_explanation(L28), _persistence_explanation_key(L56), _file_mutation_identity(L60), _file_stat_signature(L73), _display_flag_enabled(L82) | 9 |
| `agent/turn_facade.py` | 250 | TurnFacadeMixin(L38-250) | detached_fork_origin(L21), bind_detached_fork_origin(L26) | 16 |
| `agent/turn_facade_lease.py` | 553 | DurableTurnLease(L40-295), TurnLeaseAdmission(L299-304) | _committed_lease_expiry(L307), _durable_session_exists(L325), admit_durable_turn_lease(L339), carry_unadmitted_user_message(L469), _lease_not_acquired_result(L503) | 13 |
| `agent/turn_failure_copy.py` | 637 | ExitFailure(L121-129), _Defaults(L619-621) | launch_credentials_copy(L29), stamp_failure(L45), untyped_failed_turn_display_kind(L92), failed_turn_notice(L102), provider_label_for(L112), invalid_response_failure_reason(L164) (+16) | 10 |
| `agent/turn_final_response.py` | 459 | FinalResponseVerdict(L47-63) | _bare_marker_after_reply(L66), _recover_marker_reply(L81), _promoted_reasoning_answer(L99), _handoff_echo_action(L140), _absorb_continuation_fragments(L165), finish_text_response(L179) | 13 |
| `agent/turn_finalizer.py` | 932 | — | _assistant_row_missing_visible_text(L41), _record_kanban_budget_exhausted(L48), _drop_verification_continuation_scaffolding(L88), _clone_background_review_messages(L97), _invoke_hook_safely(L105), _guarded_cleanup(L115) (+19) | 24 |
| `agent/turn_iteration_prep.py` | 566 | IterationPrep(L103-110), ApiCallAnnouncement(L299-304), IterationStart(L341-349), RetryRestartVerdict(L421-434) | _anchors_current_turn(L27), _maybe_inject_iteration_budget_warning(L48), _neutralise_replay_echo_ghosts(L119), prepare_iteration(L144), _previous_tool_round(L261), _inject_steer_after_newest_tool_result(L284) (+3) | 12 |
| `agent/turn_lineage.py` | 40 | — | mark_turn_child_env(L28), _carries_marker(L34), launched_by_hermes_turn(L38) | 1 |
| `agent/turn_liveness.py` | 250 | ActivitySnapshot(L31-37), TurnLivenessWatchdog(L90-250) | _warn_invalid_value(L40), _resolve_finite_seconds(L44), resolve_turn_liveness_settings(L60) | 3 |
| `agent/turn_loop_errors.py` | 171 | OuterErrorVerdict(L23-32) | handle_outer_loop_error(L35) | 3 |
| `agent/turn_overflow.py` | 508 | OverflowVerdict(L46-63), _Recovery(L67-217) | _recover_payload_too_large(L220), _clamp_output_cap(L279), _adopt_provider_context_limit(L316), _recover_context_length(L360), _request_rejection_hint(L456), recover_from_overflow(L464) | 9 |
| `agent/turn_preflight.py` | 435 | PreflightGateVerdict(L33-55), PostToolCompressionVerdict(L231-243) | run_preflight_compression(L58), compress_after_tool_results(L246), _proactive_tool_result_prune(L381) | 12 |
| `agent/turn_preflight_gate.py` | 102 | — | run_preflight_gate(L20) | 4 |
| `agent/turn_proactive_prune.py` | 102 | RouteOffloadVerdict(L55-57) | run_proactive_prune(L18), turn_start_cold_prune(L29), route_change_offload(L60), offload_cold_history(L90) | 5 |
| `agent/turn_recovery.py` | 1954 | ClassifiedErrorVerdict(L1645-1663) | _runtime_uses_ascii_encoding(L50), _vlines(L56), _plines(L62), _blines(L71), _image_error_max_dimension(L77), _try_refresh_nous_paid_entitlement_credentials(L110) (+42) | 42 |
| `agent/turn_recovery_autorecover.py` | 112 | — | auto_recovery_cycles(L39), ladder_wait_seconds(L44), ladder_eligible(L54), ladder_notice(L64), auto_recover_after_exhaustion(L70) | 3 |
| `agent/turn_recovery_codex.py` | 128 | _CodexSoftFailure(L106-112) | _is_codex_token_expired(L14), _is_xai_bad_credentials_403(L25), reset_codex_reasoning_replay(L35), _recover_stale_codex_reasoning(L42), _codex_soft_failure_error(L91), classify_codex_soft_failure(L115) | 4 |
| `agent/turn_request_assembly.py` | 303 | AssembledRequest(L26-38) | _append_moa_context(L41), _prepare_moa_request(L87), plan_request_cache(L108), assemble_api_request(L133) | 15 |
| `agent/turn_response_check.py` | 364 | ResponseCheckVerdict(L28-46), InvalidResponseVerdict(L233-244) | _codex_finish_reason(L49), _derive_finish_reason(L69), check_api_response(L94), retry_invalid_response(L247) | 15 |
| `agent/turn_response_intake.py` | 252 | ResponseIntakeVerdict(L35-45) | _coerce_content_text(L48), _fire_post_api_request_hook(L66), _reasoning_preview(L116), _relay_thinking(L139), normalize_model_response(L170) | 8 |
| `agent/turn_retry_state.py` | 62 | TurnRetryState(L10-62) | — | 0 |
| `agent/turn_scripted_prelude.py` | 63 | — | prelude_call_id(L27), run_scripted_prelude(L33), play_prelude(L57) | 4 |
| `agent/turn_stop_gates.py` | 223 | StopGateVerdict(L26-33) | _verify_on_stop_nudge(L36), _pre_verify_nudge(L53), _kanban_stop_nudge(L80), _late_lsp_verdicts(L98), _append_interim_answer(L120), apply_stop_gates(L134) | 8 |
| `agent/turn_summary.py` | 209 | TurnTally(L60-73), TurnSummaryCollector(L105-144) | _extract_line_deltas(L76), format_elapsed(L147), _pluralize(L156), format_turn_summary(L166), format_token_flow(L196) | 0 |
| `agent/turn_tool_round.py` | 321 | ToolRoundVerdict(L31-47) | run_tool_round(L50), stage_tool_call_message(L244) | 10 |
| `agent/turn_tool_tally.py` | 60 | — | reset(L9), export(L14), _guard_refused(L22), count_attempt(L35), track_attempt(L46) | 0 |
| `agent/turn_tool_validation.py` | 269 | ToolValidationVerdict(L27-38) | _preview_name(L41), _append_tool_error_results(L45), _route_deferred_call(L56), _partial_exit(L81), validate_tool_calls(L97) | 10 |
| `agent/turn_truncation.py` | 844 | TruncationVerdict(L193-209), _Trunc(L213-255), RefusalVerdict(L740-748) | collapse_continuation_trail(L46), repetition_copy(L112), _prompt_filled_window(L150), normalize_response_for_agent(L162), partial_result(L172), _abort_reason(L258) (+9) | 17 |
| `agent/turn_usage.py` | 376 | ResponseUsageOutcome(L75-80) | add_session_usage(L25), agent_session_source(L39), cache_clock_column(L46), queue_usage(L54), note_response_reasoning_tokens(L83), _loop_mod(L94) (+4) | 12 |
| `agent/usage_anchor.py` | 233 | — | message_fingerprint(L37), _priced_prefix_fingerprint(L49), capture_usage_anchor(L70), _anchor_matches(L90), anchored_context_tokens(L111), anchored_reading(L128) (+5) | 2 |
| `agent/usage_gauges.py` | 136 | WindowGauge(L33-46) | paused_for_payment(L28), parse_gauges(L49), _plausible_reset_ms(L85), all_scope(L91), top_tier_gauge(L95), binding_gauge(L99) (+4) | 0 |
| `agent/usage_pricing.py` | 904 | CanonicalUsage(L67-97), BillingRoute(L104-108), PricingEntry(L112-132), CostResult(L136-143) | format_cost_label(L40), _snap(L153), _to_decimal(L412), _usage_field(L419), _first_nonzero(L434), resolve_billing_route(L449) (+21) | 5 |
| `agent/vault_backend_registry.py` | 83 | — | _builtin_namespaces(L26), _namespace_error(L35), static_name(L45), register_provider(L67), enabled_plugin_backends(L74) | 4 |
| `agent/vault_backends/__init__.py` | 18 | — | — | 1 |
| `agent/vault_backends/base.py` | 157 | UnlockRequired(L21-26), LoginBackend(L29-65) | run_with_stdin_secret(L68), run_with_secret_env(L81), _cfg(L97), external_backend_classes(L103), is_installed(L109), is_enabled(L122) (+3) | 9 |
| `agent/vault_backends/bitwarden.py` | 135 | BitwardenLoginBackend(L32-135) | — | 5 |
| `agent/vault_backends/browser.py` | 224 | BrowserProfileLoginBackend(L36-224) | — | 5 |
| `agent/vault_backends/local.py` | 38 | LocalLoginBackend(L18-38) | _store(L11) | 2 |
| `agent/vault_backends/onepassword.py` | 180 | OnePasswordLoginBackend(L31-155) | _web_origins(L158), _all_origins(L166) | 7 |
| `agent/vault_backends/plugin.py` | 140 | PluginBackendError(L53-54), PluginLoginBackend(L57-140) | _text(L31), _materialize(L36) | 2 |
| `agent/vault_backends/unlock.py` | 262 | VaultPromptUnavailable(L62-65), _Token(L101-103), _TokenOps(L106-112) | set_unlock_prompt_callback(L40), get_unlock_prompt_callback(L45), set_code_prompt_callback(L53), get_code_prompt_callback(L58), set_save_login_prompt_callback(L68), get_save_login_prompt_callback(L73) (+12) | 2 |
| `agent/vault_keychain.py` | 154 | KeychainUnavailable(L30-31) | _is_os_keychain(L34), os_keyring(L41), backend_label(L58), new_ref(L67), owns(L75), read_ref(L81) (+6) | 2 |
| `agent/vault_login_classifier.py` | 621 | LoginControl(L67-90), ClassifiedLoginControl(L94-97) | _normalize_text(L61), is_excluded_login_control(L100), _searchable(L109), classify_login_control(L113), classify_otp_controls(L147), select_password_fill(L165) (+11) | 0 |
| `agent/vault_store.py` | 716 | VaultError(L83-84), VaultItemMeta(L200-236), VaultStore(L239-698) | configured_key_storage(L74), normalize_otp_secret(L90), totp_now(L122), _serialized_ipv6(L143), normalize_origin(L168), get_vault_store(L701) (+1) | 5 |
| `agent/verification_evidence.py` | 807 | _ShellSegment(L98-100), VerificationEvidence(L104-116) | _utc_now(L119), _db_path(L123), _ledger_enabled(L127), _connect(L137), _transaction(L143), _ensure_schema(L149) (+32) | 5 |
| `agent/verification_stop.py` | 244 | — | _is_non_code_path(L41), _session_is_messaging_surface(L51), verify_on_stop_enabled(L62), _candidate_cwds(L91), _verification_snapshot(L103), _format_changed_paths(L126) (+3) | 8 |
| `agent/verify/__init__.py` | 24 | — | — | 3 |
| `agent/verify/environment.py` | 48 | — | manifest_path(L20), load_manifest(L25), save_manifest(L36), load_or_detect(L45) | 1 |
| `agent/verify/recipes.py` | 296 | Recipe(L27-77) | _as_strings(L21), _read_text(L80), _read_package_json(L87), _first_existing(L103), detect_package_manager(L108), _infer_port_from_command(L113) (+9) | 0 |
| `agent/verify/runner.py` | 264 | PhaseResult(L36-53), ReadinessResult(L57-69), VerifyResult(L73-87) | _tail(L90), _run_phase_command(L94), _poll_readiness(L112), _terminate_process_group(L128), _run_start_phase(L169), _compose_live_state_reason(L193) (+1) | 2 |
| `agent/verify_hooks.py` | 56 | — | max_verify_nudges(L29), coding_verify_guidance(L37), _agent_cfg(L44) | 2 |
| `agent/vertex_adapter.py` | 253 | — | _ensure_google_auth(L27), _vertex_config(L59), _env_or_config(L70), _resolve_region(L75), _resolve_project_override(L80), _resolve_credentials_path(L85) (+11) | 4 |
| `agent/video_gen_provider.py` | 291 | VideoGenProvider(L42-71), OpenAICompatibleVideoGenProvider(L141-291) | save_b64_video(L77), save_bytes_video(L82), save_url_video(L92), success_response(L116), error_response(L130) | 4 |
| `agent/video_gen_registry.py` | 45 | — | get_active_provider(L28) | 2 |
| `agent/vision_message_prep.py` | 329 | VisionMessagePrepMixin(L60-329) | _is_image_part(L31), _salvage_text_parts(L35), _provider_model_key(L51) | 8 |
| `agent/voice_turn_route.py` | 219 | _SessionRuntimeView(L176-190) | _route_target(L38), _fits(L64), _lowest_effort(L74), _voice_reasoning(L99), _capture(L108), _reinstall(L116) (+4) | 13 |
| `agent/web_search_provider.py` | 101 | WebSearchProvider(L64-101) | get_provider_env(L24), _secret_scope_state(L56) | 3 |
| `agent/web_search_registry.py` | 204 | — | _read_config_key(L35), _configured_backend(L52), _keyless_preference(L72), _resolve(L86), _keyless_tier_enabled(L145), _disabled_web_plugin_for(L157) (+2) | 5 |

## Package: `gateway` (440 files, 150,660 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `gateway/__init__.py` | 27 | — | __getattr__(L23) | 0 |
| `gateway/active_lease_io.py` | 42 | — | release_soon(L25), _release(L38) | 1 |
| `gateway/agent_cache_pressure.py` | 233 | AgentCacheBounds(L33-41) | _is_int(L44), _positive(L48), _finite_limit(L57), _cgroup_limit_bytes(L67), _total_memory_bytes(L90), resolve_memory_high_mb(L103) (+5) | 2 |
| `gateway/approval_actor.py` | 266 | — | may_answer(L40), _refusal(L63), approval_commands(L102), _refusal_name(L111), runner_answer_policy(L123), answerable_request_ids(L131) (+9) | 8 |
| `gateway/authz_mixin.py` | 994 | GatewayAuthorizationMixin(L206-994) | _space_has_thread_of_another_profile(L45), _env_truthy(L56), authz_field(L60), _group_chat_env(L66), _registry_entry(L73), _coerce_allow_set(L88) (+8) | 20 |
| `gateway/bot_loop_guard.py` | 281 | BotLoopGuardSettings(L40-46), BotLoopGuard(L115-268), _Chain(L271-281) | _as_bool(L49), _as_positive(L60), _as_positive_int(L70), settings_from_config(L75), configured_bot_user(L93), load_settings(L105) | 2 |
| `gateway/bot_peer_notices.py` | 17 | — | automatic_notices_allowed(L14) | 0 |
| `gateway/bridged_env.py` | 77 | — | bridged_env_digest(L21), drop_bridge_markers(L26), follow_bridged_env(L41) | 1 |
| `gateway/cgroup_cleanup.py` | 160 | — | _own_cgroup_path(L21), _read_cgroup_pids(L32), _parent_is_systemd(L44), _live_gateway_among(L60), reap_cgroup(L78), reap_foreground_scopes(L115) (+1) | 2 |
| `gateway/channel_directory.py` | 505 | — | _directory_path(L40), _aliases_path(L44), _read_json(L48), _load_json_dict(L54), _apply_channel_aliases(L65), _normalize_channel_query(L89) (+23) | 6 |
| `gateway/chat_mute.py` | 180 | — | _store_path(L57), _load_store(L61), _end(L65), _intervals(L74), _live(L84), is_muted(L88) (+7) | 3 |
| `gateway/code_skew.py` | 59 | — | _fingerprint(L21), record_boot_fingerprint(L32), _short(L39), current_code_sha(L45), detect_code_skew(L54) | 2 |
| `gateway/config.py` | 1015 | Platform(L247-333), HomeChannel(L434-458), ChannelOverride(L473-494), PlatformConfig(L512-585), StreamingConfig(L596-650), GatewayConfig(L701-935) | _bool_token(L31), _coerce_bool(L37), _env_multiplex_profiles_override(L47), _env_on_all_adapters_down_override(L72), _normalize_transport_token(L94), _coerce_num(L105) (+23) | 13 |
| `gateway/config_env.py` | 456 | — | _enable_credential_names(L46), _warn_explicit_disable_beats_env(L65), _loading_secondary_under_multiplexer(L84), _enable_from_env(L93), _api_server(L121), _webhook(L132) (+15) | 10 |
| `gateway/config_loader.py` | 676 | _UnregisteredPlatform(L607-610) | load_legacy_gateway_json(L26), bridged_allow_all_users(L61), _set_bridged_allow_all(L66), drop_bridged_env(L71), _quick_commands_ok(L77), _dm_behavior_choice(L87) (+23) | 10 |
| `gateway/control_dispatch.py` | 41 | ControlRequestDispatcher(L11-41) | — | 0 |
| `gateway/control_resolve.py` | 136 | — | _requested_home(L25), _plain_spelling(L40), _in_scope(L48), _install_code_sha(L60), _verdict(L69), _contained_home(L87) (+2) | 6 |
| `gateway/control_socket.py` | 639 | GatewayControlServer(L215-484), _PipeControlProtocol(L487-505) | _home_hash(L49), windows_pipe_name(L53), _fits_sun_path(L58), _private_runtime_dir(L62), _fallback_socket_path(L74), _private_directory(L86) (+22) | 8 |
| `gateway/cron_fire.py` | 238 | _Admissions(L40-68) | admissions_in_flight(L74), _answer(L79), _served_profile(L83), _wait_for_scheduler(L93), _run_detached(L107), _delivery_adapters(L122) (+5) | 5 |
| `gateway/cron_store_notices.py` | 113 | — | install_cron_store_notices(L25), _log_notice_failure(L81), send_cron_store_notice(L90) | 5 |
| `gateway/cwd_placeholder.py` | 37 | — | resolve_placeholder_terminal_cwd(L15) | 0 |
| `gateway/dead_targets.py` | 104 | DeadTargetRegistry(L47-104) | _normalize(L26), classify_dead_error(L31) | 2 |
| `gateway/delivery.py` | 376 | PartialDeliveryError(L39-45), DeliveryTransport(L49-63), DeliverySendError(L123-134), DeliveryTarget(L138-178), DeliveryRouter(L204-376) | _is_silence_narration(L33), resolve_delivery_transport(L66), prime_revived_egress(L86), looks_like_telegram_private_chat_id(L96), _looks_like_int(L106), _result_field(L113) (+2) | 7 |
| `gateway/delivery_ledger.py` | 402 | — | _raw_flood_wait(L82), is_reconnect_only(L93), is_flood_error(L98), flood_wait_seconds(L105), flood_retry_delay(L123), _failed_stamp(L134) (+19) | 6 |
| `gateway/dependency_generation_exit.py` | 151 | — | _cron_running(L51), _dashboard_mount_busy(L56), _approval_pending(L77), restart_blocker(L82), _begin_restart(L106), dependency_generation_watcher(L118) (+1) | 9 |
| `gateway/disk_status.py` | 60 | — | classify_disk_pressure(L30), collect_disk_status(L43) | 2 |
| `gateway/display_config.py` | 267 | — | _platform_defaults(L64), resolve_display_setting(L83), _configured_display_values(L100), resolve_tool_progress(L123), _norm_tristate(L149), _norm_bool(L164) (+8) | 1 |
| `gateway/drain_control.py` | 239 | — | open_restart_wait(L36), restart_wait_open(L43), restart_wait_read(L61), restart_wait_socket_ticket(L67), ws_method_refused_while_draining(L88), current_instantiation_epoch(L104) (+8) | 4 |
| `gateway/handoff_target.py` | 43 | HandoffTargetError(L12-17) | _relay_fronts(L20), resolve_handoff_home(L29) | 3 |
| `gateway/hooks.py` | 168 | HookRegistry(L66-126), ProfileHookRegistries(L129-168) | _resolve_hooks_dir(L28), _skip(L38), _load_hook_dir(L42) | 4 |
| `gateway/host_attach.py` | 427 | HostGateway(L79-107), HostAttachDecision(L269-276) | _normalize(L62), profile_name_for_home(L71), record_home(L110), launched_by_other_tenant(L118), _identify(L135), _served_from_identity(L145) (+13) | 7 |
| `gateway/host_rendezvous.py` | 812 | HostRecord(L85-160), HostLockOutcome(L497-507) | host_state_dir(L163), ensure_host_state_dir(L170), _record_is_own(L187), _validated_role(L211), record_path(L217), lock_path(L221) (+33) | 8 |
| `gateway/host_topology.py` | 112 | HostGatewayTopology(L32-55) | _normalized(L22), _from_host_record(L58), _from_served_record(L81), host_gateway_topology(L94), host_gateway_serving(L103) | 5 |
| `gateway/hosted_room_attachments.py` | 370 | HostedRoomAttachmentStore(L142-346) | default_attachment_root(L49), _identifier(L55), _sniff_known_mime(L68), _validate_mime_and_kind(L95), decode_content_base64(L115), encode_content_base64(L136) | 2 |
| `gateway/hosted_room_authority_history.py` | 118 | AuthoritySpan(L28-34) | _gateway(L37), validate_history(L44), at_sequence(L69), origin_gateway_id(L76), read_history_locked(L83) | 2 |
| `gateway/hosted_room_context.py` | 124 | — | _local_authority(L36), room_context(L43), groups_state_result(L52), set_room_context(L66), scheduled_post_kind(L84), post_scheduled_message(L94) | 5 |
| `gateway/hosted_room_discussion.py` | 1058 | DiscussionPolicyError(L92-92), DiscussionValidationError(L94-95), DiscussionReconstructionError(L97-98), DiscussionLimits(L102-110), DiscussionMember(L114-120), DiscussionRoom(L124-130) (+6) | turn_round(L60), _positive_int(L197), _zero_based_int(L201), _peer_id(L205), _member_actor(L210), _all_failure_reasons(L220) (+46) | 8 |
| `gateway/hosted_room_driver.py` | 432 | — | _finite(L41), _timestamp(L51), _lease_window(L57), validate_bound_task_manifest(L66), _task_payload(L83), _check_same_room(L117) (+31) | 4 |
| `gateway/hosted_room_execution_policy.py` | 152 | RoomExecutionPolicyError(L18-18), RoomExecutionPolicy(L31-68) | _policy_digest(L21), _identifier(L25), _served_profile_scope(L71), execution_policy_mapping(L87), bind_room_execution_policy(L117), reset_room_execution_policy(L121) (+4) | 7 |
| `gateway/hosted_room_lead.py` | 167 | — | lead_member(L41), routes_through_lead(L48), is_routing_task(L64), routing_prompt(L68), _attachment_lines(L80), _first_assign_object(L88) (+5) | 2 |
| `gateway/hosted_room_links.py` | 152 | StoredRoomLink(L40-93) | _short_string(L102), _link_rows(L108), load_room_links(L115), load_room_links_tolerant(L119), save_room_link(L131), mark_room_link_status(L136) (+1) | 5 |
| `gateway/hosted_room_peer.py` | 568 | HostedRoomPeerError(L40-40), HostedRoomGrantError(L42-42), GatewayRoomCatalog(L218-265), HostedMemberDispatch(L406-441) | _gateway_room_grant_secret_for_home(L49), gateway_room_grant_secret(L90), gateway_room_grant_secret_available(L105), derive_room_grant_secret(L123), _identifier(L133), _positive_int(L139) (+22) | 7 |
| `gateway/hosted_room_policy_checkpoint.py` | 56 | HostedRoomPolicyCheckpoint(L21-56) | — | 2 |
| `gateway/hosted_room_replicas.py` | 115 | — | _validate_page(L28), ingest_page(L57), replica_state(L75), promote_replica(L80), demote_room(L98) | 4 |
| `gateway/hosted_room_router.py` | 213 | — | routed_event_id(L36), routed_event(L40), routed_responders(L45), continue_count(L62), resume_round(L67), continued_through(L77) (+7) | 2 |
| `gateway/hosted_room_task_input.py` | 25 | — | validate_task_input(L9) | 0 |
| `gateway/hosted_room_work_lineage.py` | 40 | — | source_prefix_locked(L5), validate_provenance(L27), task_origins(L38) | 2 |
| `gateway/hosted_room_work_records.py` | 407 | WorkRecordError(L39-40), InvalidStoredWorkRecord(L43-44), WorkRecordCapacityError(L47-48), WorkRecordPrefixError(L51-52) | encode(L55), digest(L59), _fields(L63), _integer(L68), _id(L73), _sha(L78) (+17) | 3 |
| `gateway/hosted_room_work_storage.py` | 247 | — | initialize(L11), _initialize_locked(L30), scope_disposition(L93), _guards(L106), retained_fields(L159), row_size_sql(L168) (+6) | 2 |
| `gateway/hosted_rooms.py` | 1005 | — | _actor_id(L210), _require_positive_int(L214), _bounded_limit(L218), _non_negative(L222), _system_actor_json(L226), _claim_payload_json(L230) (+67) | 6 |
| `gateway/hosted_rooms_common.py` | 143 | — | identifier(L23), bounded_int(L35), exact_fields(L42), text(L59), compact_json(L72), canonical_json(L77) (+7) | 1 |
| `gateway/hosted_rooms_gateway_import.py` | 149 | — | handoff_gateway_id(L47), source_for(L53), _store(L60), _fence_source(L66), handed_room_ids(L83), import_standalone_rooms(L89) (+1) | 9 |
| `gateway/hosted_rooms_legacy_import.py` | 147 | — | source_path(L32), settled(L41), _select_expressions(L50), _copy_rows(L69), import_legacy_rooms(L119) | 2 |
| `gateway/inbound_reply_context.py` | 81 | — | _chat_key(L21), _field(L25), record_cron_delivery(L29), recording_cron_delivery(L45), reply_pointer(L60) | 2 |
| `gateway/kanban_watchers.py` | 336 | GatewayKanbanWatchersMixin(L40-336) | — | 7 |
| `gateway/kanban_watchers_common.py` | 159 | — | _run_in_fresh_context(L21), _to_thread_process_service(L32), _list_boards(L37), _board_slugs(L45), _cap_int(L49), _positive_int_setting(L64) (+5) | 3 |
| `gateway/kanban_watchers_dispatcher.py` | 443 | _DispatcherSettings(L33-48), _UntrustedCapRead(L125-126), _KanbanDispatcher(L189-397) | _kbc(L20), _kbd(L25), _resolve_dispatcher_settings(L51), _spawn_cap(L129), _positive_cap(L136), _live_caps(L150) (+2) | 10 |
| `gateway/kanban_watchers_notifier.py` | 856 | _Collector(L245-372), _KanbanNotification(L510-856) | _kbc(L24), _kbn(L29), _pin_first(L34), diagnostic_event(L53), _safe_review_reason(L80), _wake_scope_id(L91) (+15) | 11 |
| `gateway/lifecycle_ledger.py` | 572 | — | _process_hermes_home(L28), _home_path(L36), get_lifecycle_sentinel_path(L40), _now_iso(L45), _proc_fields(L49), sample_memory(L66) (+21) | 11 |
| `gateway/local_desktop_ui.py` | 354 | — | _emit(L90), _install_emitter(L102), _publish_process(L111), _install_process_sinks(L125), _install_connection_hook(L140), _move_workspace(L165) (+10) | 11 |
| `gateway/local_viewer_events.py` | 263 | — | wire(L34), show_reasoning(L64), _config_default_launch(L76), launch_shows_reasoning(L81), _is_active_session_subagent(L90), _publish_subagent(L109) (+7) | 14 |
| `gateway/media_fetch.py` | 123 | — | remote_path_is_denied(L44), _active_remote_env(L66), fetch_remote_media(L79) | 8 |
| `gateway/media_policy.py` | 163 | — | _flag_value(L38), _config_flag(L56), _routed_gateway_cfg(L65), media_delivery_strict(L82), media_delivery_allow_dirs(L91), media_delivery_trust_recent(L99) (+5) | 2 |
| `gateway/media_repair.py` | 162 | — | tool_name_by_call_id(L34), _underlying_tool_name(L49), _computer_use_capture_basename(L67), _iter_computer_use_capture_paths(L73), _current_turn_messages(L107), repair_explicit_computer_use_media_paths(L119) (+2) | 2 |
| `gateway/memory_status.py` | 134 | — | _nonneg_int(L37), _mb(L42), _parse_iso(L46), classify_pressure(L54), _read_state_files(L67), _prior_watchdog_flags(L78) (+1) | 3 |
| `gateway/message_timestamps.py` | 136 | — | _localize(L34), _parse_iso(L59), _parse_timestamp_match(L69), coerce_message_timestamp(L79), format_message_timestamp(L102), strip_leading_message_timestamps(L116) (+1) | 1 |
| `gateway/mirror.py` | 149 | — | _resolve_sessions_index(L23), _origin_user_id(L32), mirror_to_session(L36), _find_session_id(L76), _find_in_sessions_index(L115), _append_to_sqlite(L139) | 3 |
| `gateway/nous_grant_notice.py` | 155 | GrantNotice(L33-39) | _today(L42), _target(L46), _delivered_today(L50), mark_sent(L60), _message(L66), _expiring_status(L74) (+3) | 7 |
| `gateway/outbound/__init__.py` | 6 | — | — | 0 |
| `gateway/outbound/send.py` | 732 | — | prepare_send_message_platforms(L33), send_message_tool(L39), _resolve_tool_target(L48), _authorize_relay_target(L63), _handle_send(L148), _platform_enum(L244) (+20) | 23 |
| `gateway/outbound/senders.py` | 266 | SharedBotTargetRefused(L76-80) | _media_caption_split(L24), _sanitize_error_text(L44), _error(L50), _success(L55), _adapter_media_method(L64), _live_adapter(L83) (+7) | 9 |
| `gateway/outbound/targets.py` | 135 | — | _target_syntax_fn(L16), _parse_target_ref(L28), unknown_platform_error(L48), validated_target(L53), entry_parsed_target(L69), resolve_send_target(L88) | 6 |
| `gateway/owner_identity.py` | 72 | — | host_owner_subject(L17), principal_subject(L23), _login_provider(L47), same_owner(L54), owners_agree(L69) | 5 |
| `gateway/pairing.py` | 691 | PairingStore(L336-691) | _default_pairing_dir(L58), _allowlist_env_for_platform(L62), _split_allowlist(L81), _platform_uses_whatsapp_identity(L85), _normalize_user_id(L90), _user_id_aliases(L96) (+18) | 10 |
| `gateway/parked_route_refusal.py` | 162 | ParkedRouteRefused(L31-36), ParkedProfileRefusal(L39-46), _RetryableIngress(L49-51) | retryable_ingress(L58), _notice_due(L80), drop_rejected_route(L98), refuse_parked_route(L112), _send_refusal(L147) | 3 |
| `gateway/platform_activation.py` | 142 | — | _yaml_block_names(L34), _env_names(L46), _credential_pool_names(L66), _matches(L80), _legacy_gateway_json_names(L85), activation_predicate(L98) (+1) | 5 |
| `gateway/platform_env.py` | 225 | EnvCred(L140-178) | csv_list(L31), int_or(L35), strip_slash(L45), strip_lower(L49), truthy_token(L53), mention_patterns(L57) (+12) | 3 |
| `gateway/platform_registry.py` | 638 | PlatformEntry(L47-208), PlatformRegistry(L233-634) | _plugin_scope_from_callable(L29), _caller_plugin_scope(L38), registered_trait(L211), core_ships_platform(L223) | 4 |
| `gateway/platforms/__init__.py` | 6 | — | — | 2 |
| `gateway/platforms/_http_client_limits.py` | 48 | — | _positive_env(L26), platform_httpx_limits(L38) | 0 |
| `gateway/platforms/_shared.py` | 731 | _YamlEnvLoad(L248-281), DeliveryOutcome(L592-629) | secrets_match(L34), timestamp_fresh(L46), get_scoped_secret(L54), _current_scope(L77), _unscoped_profile_secrets(L85), platform_gate_env(L101) (+30) | 11 |
| `gateway/platforms/access_policy_mixin.py` | 69 | OwnAccessPolicyMixin(L24-69) | — | 1 |
| `gateway/platforms/api_server.py` | 4065 | ThreadSafeAsyncQueue(L197-208), _IdempotencyCache(L816-853), _ProviderAuthResolutionError(L931-948), _SessionEventQueue(L951-1008), APIServerAdapter(L1030-4065) | _prefix_names_served_profile(L34), _approval_event_choices(L84), _approval_request_event(L90), _session_row(L142), _call_verifier(L155), _hermes_version(L163) (+41) | 73 |
| `gateway/platforms/api_server_authority_runs.py` | 190 | — | _authority(L9), store_error_response(L22), continued_session(L37), run_admission(L52), run_projection(L67), send_clarify(L101) (+3) | 9 |
| `gateway/platforms/api_server_bot_chat.py` | 228 | — | _authority(L29), create_peer_bot_chat(L34), _refusal(L69), reset_local_title_owner(L93), _reset_local_title_owner(L104), bot_chat_tip(L118) (+5) | 11 |
| `gateway/platforms/api_server_config_guard.py` | 23 | — | config_unavailable_middleware(L17) | 1 |
| `gateway/platforms/api_server_cron_jobs.py` | 62 | — | job_response(L13), _invalid_update(L31), handle_update_job(L43) | 1 |
| `gateway/platforms/api_server_fire_startup.py` | 76 | — | runner_is_draining(L26), startup_verdict(L31), refuse_until_started(L40), live_adapters_once_started(L64) | 1 |
| `gateway/platforms/api_server_memory_sessions.py` | 146 | ApiServerMemorySessions(L31-146) | — | 6 |
| `gateway/platforms/api_server_openai_routes.py` | 1638 | _ResponsesStream(L281-711), OpenAICompatRoutesMixin(L782-1638) | _iter_stream_items(L31), _result_flags(L65), _budget_exhausted(L73), _finish_reason(L79), _settled(L100), _responses_fingerprint_keys(L106) (+17) | 13 |
| `gateway/platforms/api_server_profile_prefix.py` | 83 | — | unknown_profile_body(L18), _handle_is_free(L22), _prefix_profile(L34), rejection_response(L45), resolve_request_profile(L56) | 2 |
| `gateway/platforms/api_server_request_options.py` | 75 | — | _request_reasoning_config(L13), _request_service_tier(L37), _request_agent_overrides(L51) | 1 |
| `gateway/platforms/api_server_response_admissions.py` | 221 | — | request_binding(L11), _lookup_admission(L18), _restore_admitted(L55), _lookup_call(L66), find_admission(L74), admitted_context(L80) (+5) | 10 |
| `gateway/platforms/api_server_response_identity.py` | 31 | — | durable_response_id(L12), next_item_id(L18), identify_output(L27) | 0 |
| `gateway/platforms/api_server_response_store.py` | 334 | ResponseStore(L34-334) | _locked(L24) | 6 |
| `gateway/platforms/api_server_room_dispatch.py` | 107 | — | _ensure_hosted_member_session(L20), _room_dispatch_error(L48), _normalize_room_dispatch(L60) | 6 |
| `gateway/platforms/api_server_room_grants.py` | 311 | RoomGrantReauthorizationRequired(L19-20) | _json_error(L23), _require_unchanged_execution_policy(L28), _room_grant_error_response(L34), _hard_expiry(L43), _room_identity(L50), request_target_profile(L56) (+16) | 9 |
| `gateway/platforms/api_server_run_idempotency.py` | 264 | RunIdempotencyStore(L57-264) | _encode_status(L42), _record(L46), _outcome(L52) | 3 |
| `gateway/platforms/api_server_runs.py` | 1612 | _ReleaseUnlessRun(L96-108), _RunStream(L191-232), _RunLaunch(L597-628) | api_turn_executor(L60), retire_api_turn_executor(L69), api_worker_live_count(L84), on_turn_executor(L90), _submit_api_worker(L111), _call_id(L163) (+58) | 16 |
| `gateway/platforms/api_server_store.py` | 77 | — | selected_session_db(L7), adapter_persistence(L19), authority_store(L45), delete_session(L56), close_cached_stores(L68) | 7 |
| `gateway/platforms/api_server_turn_boundary.py` | 63 | — | _same_transcript_prefix(L12), response_turn_start_index(L31) | 1 |
| `gateway/platforms/base.py` | 4641 | CachedMedia(L1411-1423), TextDebounceState(L1490-1501), _ExtractedResponse(L1505-1512), ExecApprovalPrompt(L1538-1556), SendResult(L1560-1574), EphemeralReply(L1641-1656) (+1) | transcode_to_ogg_opus(L51), _platform_name(L94), _or_default(L100), _thread_metadata_for_source(L112), _thread_metadata_for_event(L141), _mark_notify_metadata(L146) (+85) | 62 |
| `gateway/platforms/base_auto_tts.py` | 53 | — | _profile_scope(L19), _synthesize(L27), synthesize_auto_tts(L37) | 1 |
| `gateway/platforms/base_chunking.py` | 135 | — | _open_link_bracket(L9), chunk_markdown_message(L38) | 2 |
| `gateway/platforms/base_delivery_ledger.py` | 108 | — | ledger_bracket(L15), ledger_attempted(L29), record_final_obligation(L46), finalize_final_obligation(L80) | 3 |
| `gateway/platforms/base_exec_approval.py` | 205 | — | ea_header_text(L33), ea_reason_label_text(L38), ea_smart_deny_line_text(L43), ea_default_reason_text(L48), ea_action_labels(L53), approval_timed_out_notice(L63) (+11) | 3 |
| `gateway/platforms/base_image_sniff.py` | 19 | — | _looks_like_image(L8) | 1 |
| `gateway/platforms/base_kanban_media.py` | 39 | — | _kanban_root(L9), _kanban_board_dirs(L15), _kanban_attachment_roots(L23), _kanban_board_db_paths(L35) | 1 |
| `gateway/platforms/base_log_safety.py` | 190 | — | _authority_for_log(L18), _fit(L40), safe_url_for_log(L46), safe_proxy_url_for_log(L76), describe_proxy_error(L93), env_proxy_for_redaction(L112) (+5) | 1 |
| `gateway/platforms/base_media_flags.py` | 10 | — | pad_inline_flags(L7) | 1 |
| `gateway/platforms/base_post_delivery.py` | 28 | — | turn_run_generation(L12), run_post_delivery_callback(L21) | 0 |
| `gateway/platforms/base_session_command.py` | 76 | — | guard_under_commands(L22), command_in_flight(L30), dispatch_active_session_command(L36), _restore_after_refused_command(L62) | 0 |
| `gateway/platforms/base_streaming_tts.py` | 48 | AudioFormat(L13-18), StreamingTTSHandle(L22-30) | streaming_tts_turn_key(L33), streaming_tts_should_skip_whole_file(L44) | 0 |
| `gateway/platforms/docker_media_paths.py` | 184 | — | _scope(L21), _cwd_mount_enabled(L27), _docker_sandbox_dir_candidates(L34), _docker_persistent_sandbox_roots(L67), _mounted_workspace_cwd(L87), _session_mounted_workspace(L97) (+4) | 7 |
| `gateway/platforms/event.py` | 307 | MessageType(L54-64), ProcessingOutcome(L67-71), MessageEvent(L75-307) | clean_attachment_filename(L28) | 1 |
| `gateway/platforms/helpers.py` | 1416 | MessageDeduplicator(L29-75), ThreadParticipationTracker(L381-466), ChatOrderedWork(L702-736) | carry_inbound_dedup(L78), hand_over_held_inbound(L92), cancel_task(L109), tag_safe_display_name(L132), display_width(L143), numbered_clarify_choices(L150) (+71) | 14 |
| `gateway/platforms/media_cache.py` | 95 | — | _normalize_mime(L38), ext_for_mime(L43), mime_for_ext(L61), cache_media_bytes(L68) | 1 |
| `gateway/platforms/msgraph_webhook.py` | 388 | MSGraphWebhookAdapter(L101-388) | check_msgraph_webhook_requirements(L45), _string_or_none(L50), _normalize_path(L54), _parse_allowed_source_cidrs(L59), _prefix_match(L80), _render_template(L84) | 13 |
| `gateway/platforms/send_targets.py` | 62 | StandaloneSendPolicy(L36-62) | regex_groups_parser(L18), regex_stripped_parser(L24), parse_nonempty(L29) | 0 |
| `gateway/platforms/session_model.py` | 140 | SessionModelSettings(L12-18), SessionModelPickerProvider(L35-42), _SessionModelSettingsMixin(L69-140) | _display_base_url(L21), _resolve_session_model_settings(L45) | 5 |
| `gateway/platforms/shared_ingress.py` | 163 | — | is_wildcard_host(L27), shared_ingress_profile(L32), listener_base_url(L37), shared_listener_base(L45), bind_listener(L57), publish_shared_ingress(L87) (+2) | 5 |
| `gateway/platforms/tcp_site.py` | 64 | — | has_live_listener(L20), start_tcp_site(L32) | 1 |
| `gateway/platforms/webhook.py` | 1118 | _WebhookDeliveryIdentity(L91-121), WebhookAdapter(L204-1118) | _header_delivery_id(L84), _is_loopback_host(L124), _hex_hmac(L129), _is_usable_secret(L133), _timestamp_fresh(L143), _signature_pin_error(L156) (+3) | 25 |
| `gateway/platforms/webhook_coalesce.py` | 153 | PendingEvent(L49-63), WebhookCoalescer(L66-153) | validate_coalesce_config(L27) | 0 |
| `gateway/platforms/webhook_delivery.py` | 109 | — | route_digest(L9), validate_destination(L22), snapshot_destination(L57), retained_destination(L82) | 7 |
| `gateway/platforms/webhook_filters.py` | 226 | WebhookRouteProcessor(L107-226) | _stringify_filter_value(L21), _resolve_profile_path(L25), _resolve_script_path(L40), _load_filter_file_values(L60), _op_contains(L79), _op_regex(L85) | 3 |
| `gateway/platforms/webhook_ingress.py` | 326 | — | producer_scope(L11), _refuse_parked(L48), parked_profile_refusal(L59), _prefix_not_served(L85), _coalesced_route_refusal(L100), admit_producer(L124) (+10) | 16 |
| `gateway/platforms/webhook_mcp_events.py` | 124 | — | _json(L19), _mcp_event(L24), render_mcp_event_prompt(L29), mcp_event_delivery_id(L48), _store_cursor(L57), _remove_route(L64) (+4) | 2 |
| `gateway/platforms/whatsapp_common.py` | 411 | WhatsAppBehaviorMixin(L53-296), WhatsAppBridgeUnavailable(L369-370) | _stash(L33), _header_to_bold(L44), locate_whatsapp_bridge_dir(L299), whatsapp_web_version(L324), web_version_from_config(L347), apply_web_version_env(L358) (+1) | 8 |
| `gateway/plugin_cards.py` | 235 | — | _err(L47), _directive(L51), card_descriptor(L64), validate(L83), model_line(L98), legacy_model_line(L109) (+5) | 6 |
| `gateway/plugin_command_choice.py` | 83 | — | chat_choices(L27), _ask_chat(L37), viewer_choices(L66), _ask_viewers(L73) | 8 |
| `gateway/plugin_keyless_inject.py` | 120 | — | _refuse(L37), _local(L52), _launched_by_classic_cli(L58), resolve(L68), admit(L102) | 6 |
| `gateway/plugin_messages.py` | 174 | PostTarget(L29-36) | _err(L39), _fit(L43), _supports_edit(L58), bind_live_source(L72), bound_route(L80), resolve(L86) (+4) | 3 |
| `gateway/profile_routing.py` | 192 | ProfileRouteRejected(L51-59), ProfileRoute(L63-108) | _is_whatsapp_non_user_chat(L27), _whatsapp_user_chat_ids_match(L32), _bot_profile_key(L111), _coerce_route_id(L117), parse_profile_routes(L140), match_profile_route(L181) | 2 |
| `gateway/profile_scope_prefetch.py` | 89 | — | prepare_profile_scope(L25), prepared_profile_runtime_scope(L39), prefetched_profile_scopes(L50), prefetched_delivery_scopes(L74) | 5 |
| `gateway/readiness.py` | 107 | — | _check(L16), _probe_state_db(L20), _probe_config(L33), _probe_disk(L48), _probe_gateway(L57), _probe_session_store(L69) (+1) | 3 |
| `gateway/relay/__init__.py` | 892 | ProvisionRefused(L68-70) | relay_provision_problem(L63), _load_cfg(L79), _gateway_cfg(L90), _launch_profile_scope(L96), _env_or_cfg(L115), _env_or_cfg_url(L121) (+26) | 15 |
| `gateway/relay/adapter.py` | 2205 | _MediaNotDelivered(L50-52), RelayAdapter(L119-2205) | _utf16_len(L86), _send_result(L94), _event_ids(L102), _profile_from_session_key(L108) | 18 |
| `gateway/relay/adapter_auth.py` | 61 | RelayAuthLifecycleMixin(L18-61) | — | 1 |
| `gateway/relay/adapter_discord_interaction.py` | 281 | RelayDiscordInteractionMixin(L25-281) | — | 6 |
| `gateway/relay/adapter_inbound_media.py` | 49 | — | localize_inbound_media(L10) | 1 |
| `gateway/relay/admitted_authors.py` | 63 | — | _relayed_discord(L24), note_delivered(L31), answer_admitted(L40), interaction_admitted(L50) | 2 |
| `gateway/relay/auth.py` | 40 | — | sign(L20), make_token(L25), make_upgrade_token(L36) | 0 |
| `gateway/relay/command_manifest.py` | 90 | — | _opt(L21), _cmd(L33), build_relay_command_manifest(L46) | 0 |
| `gateway/relay/descriptor.py` | 95 | CapabilityDescriptor(L21-95) | — | 0 |
| `gateway/relay/egress.py` | 581 | RelayRouteUnknown(L143-150) | is_egress_decline(L49), declined_send(L72), decline_error(L113), log_decline(L126), _is_missing_gateway_relay(L153), _live_relay_fronted(L166) (+10) | 4 |
| `gateway/relay/http_diagnostics.py` | 105 | — | read_error_body(L38), connector_reason(L46), answered_by_proxy(L56), redact_excerpt(L68), _scrub(L73), describe_http_error(L80) | 1 |
| `gateway/relay/inbound_admission.py` | 61 | — | admit_relay_delivery(L10), _admit_after(L28), _admit(L34) | 5 |
| `gateway/relay/link.py` | 244 | RelayLinkError(L34-40) | _bot_entry(L43), shared_bot_url(L50), relay_channel_view(L70), _bearer_and_base(L86), _http_error(L111), _post(L120) (+9) | 6 |
| `gateway/relay/media.py` | 302 | RelayMediaClient(L67-275) | media_base_url(L56), _content_disposition_filename(L278) | 4 |
| `gateway/relay/prompt_resolvers.py` | 103 | — | prompt_actor(L12), prompt_refusal(L25), resolve_exec_approval(L48), resolve_slash_confirm(L64), resolve_clarify(L77) | 7 |
| `gateway/relay/transport.py` | 108 | RelayCredentialsMissing(L29-33), RelayTransport(L37-108) | — | 2 |
| `gateway/relay/ws_transport.py` | 1135 | _PendingRequest(L56-62), PassthroughForward(L278-297), WebSocketRelayTransport(L364-1135) | _disconnect_drain_grace_s(L69), _env_disconnect_budget_s(L78), _ws_dial_url(L95), _render_relay_context(L113), _normalize_slack_parent_command(L138), _per_url_from_wire(L161) (+7) | 10 |
| `gateway/response_filters.py` | 385 | SilenceMarkerStreamHold(L152-182) | _strip_format_characters(L56), _strip_bracket_padding(L70), _canonical_silence_candidate(L84), _is_edge_punctuation(L88), _strip_edge_silence_punctuation(L93), _canonical_silence_candidates(L103) (+18) | 1 |
| `gateway/restart.py` | 386 | — | map_fatal_config_exit_for_launchd(L20), parse_launchd_exit_timeout(L84), launchd_job_label(L92), launchd_service_label(L110), read_launchd_exit_timeout_s(L123), resolve_launchd_capped_drain(L163) (+16) | 1 |
| `gateway/restart_ack.py` | 32 | — | send_restart_ack(L14) | 2 |
| `gateway/restart_loop_guard.py` | 196 | — | _state_path(L41), _notice_state_path(L45), _load_boots(L50), _save_boots(L61), _chain_gap(L68), _chain_ending_at(L74) (+9) | 1 |
| `gateway/restart_notice.py` | 53 | — | planned_restart_marker_path(L26), write_planned_restart_marker(L30) | 2 |
| `gateway/restart_watcher_env.py` | 69 | — | _running_checkout_root(L13), keep_running_checkout_importable(L24), _detached_restart_log_path(L39), detached_restart_shell(L51) | 2 |
| `gateway/restart_when_idle.py` | 359 | — | delegation_units(L37), process_units(L53), queued_notice_units(L70), background_units(L89), _log_view(L94), _idle(L101) (+12) | 8 |
| `gateway/rich_sent_store.py` | 109 | — | _store_path(L31), _update(L36), record(L56), record_media(L64), record_async(L71), record_media_async(L77) (+5) | 2 |
| `gateway/run.py` | 4973 | MultiplexConfigError(L1498-1500), HygieneTurnHoldExceeded(L1503-1505), _GatewayModelContext(L2184-2191), GatewayRunner(L3159-4011) | _hygiene_cooldown_for_failure(L119), _reset_hygiene_failure_streak(L157), hygiene_compaction_recovered(L175), _hygiene_compression_timeout_message(L195), _cached_agent_for_hygiene(L206), run_codex_hygiene_compaction(L220) (+167) | 136 |
| `gateway/run_active_work_verb.py` | 62 | — | _profile_units(L16), active_work_verb(L35) | 2 |
| `gateway/run_adapters.py` | 1978 | _UnresolvedProfileHome(L54-62), GatewayAdapterLifecycleMixin(L68-1978) | — | 31 |
| `gateway/run_adapters_recovery.py` | 758 | _StagedProfileAdapter(L85-102), _SecondaryConnectBatch(L106-163), GatewaySecondaryReconnectMixin(L166-758) | _adapter_unavailable_message(L37), discount_suspended_wait(L60), is_token_contention(L79) | 11 |
| `gateway/run_agent_cache.py` | 1174 | GatewayAgentCacheMixin(L47-1174) | _first_agent(L37), _tuple_agent(L42) | 27 |
| `gateway/run_api.py` | 615 | GatewayAPIHandle(L42-49), ListenerAddressError(L52-57), GatewayDashboardMount(L60-216), GatewayRuntimeAPI(L451-615) | _listener_socket(L219), _bind_primary(L236), _companion_socket(L244), _listener_public_url(L258), start_gateway_api(L265), warm_gateway_dashboard(L365) (+7) | 10 |
| `gateway/run_auto_resume.py` | 164 | GatewayAutoResumeMixin(L154-164) | _session_route(L24), _session_source(L44), _stand_in_parent(L53), _continue_as_parent(L76), _start_continue(L103), _profile_homes(L119) (+2) | 14 |
| `gateway/run_background.py` | 180 | GatewayBackgroundMixin(L22-180) | _bg_prompt_preview(L16) | 10 |
| `gateway/run_bootstrap.py` | 1083 | — | _start_deferred_state_db_integrity_check(L15), preload_stop_path_modules(L58), _start_gateway_replace_existing_instance(L67), _start_gateway_configure_logging(L174), _start_gateway_make_shutdown_signal_handler(L211), _start_gateway_claim_pid_file(L282) (+17) | 46 |
| `gateway/run_busy.py` | 1759 | GatewayBusySessionMixin(L105-1759) | approval_input_words(L34), _busy_accepted(L58), _strip_slot(L64), _tail_has_slot(L77), _same_chat_key_slots(L83) | 39 |
| `gateway/run_common.py` | 56 | — | _csv_or_list_to_set(L16), startup_should_abort(L25), abort_startup_if_shutdown_requested(L38) | 0 |
| `gateway/run_compression_hold.py` | 74 | — | hold_for_inflight_compression(L26) | 0 |
| `gateway/run_config_loaders.py` | 787 | GatewayConfigLoadersMixin(L135-787) | _profile_channel_overrides(L42), streaming_config_for_source(L82), _allow_silence_value(L99), _effective_allow_silence(L109) | 24 |
| `gateway/run_delivery_queue_watch.py` | 78 | DeliveryQueueWatch(L23-61) | wait_for_next_tick(L64) | 1 |
| `gateway/run_goals.py` | 708 | GatewayGoalsMixin(L35-708) | — | 24 |
| `gateway/run_heartbeat_acceptance.py` | 109 | — | resolve_heartbeat_owner(L12), heartbeat_owner_is_current(L34), settle_heartbeat_attempt(L42), _route_has_no_committed_input(L50), admit_heartbeat(L63) | 8 |
| `gateway/run_heartbeat_restore.py` | 79 | — | _watched_homes(L10), restore_heartbeat_watches(L22) | 4 |
| `gateway/run_housekeeping_disk.py` | 146 | — | housekeeping_media_caches(L20), maybe_post_auto_prune_prompt(L45), publish_local_auto_prune_notice(L74), clear_local_auto_prune_notice(L111), _post(L124) | 17 |
| `gateway/run_idle_exit.py` | 286 | — | idle_exit_seconds(L41), note_client_activity(L57), attached_client(L62), _messaging_busy(L73), _served_homes(L88), _cron_busy(L96) (+12) | 12 |
| `gateway/run_idle_gates.py` | 66 | — | _profile_session_db_probe(L18), _gate(L33), profile_has_active_heartbeat(L44), profile_has_active_loop(L50), profile_has_pending_handoff(L56), off_loop_gate(L60) | 4 |
| `gateway/run_inbound.py` | 1979 | GatewayInboundMixin(L77-1979) | discord_triggering_note(L56), strip_discord_triggering_note(L64) | 56 |
| `gateway/run_inbound_consumer.py` | 58 | — | _routed_scope(L27), run_post_admission_hook(L34) | 2 |
| `gateway/run_inbound_hooks.py` | 420 | GatewayInboundHooksMixin(L95-420) | _stop_exec_tree(L34), _spawn_exec_shell(L49), _communicate_off_loop(L60), _carry_replied_voice_answer(L86) | 20 |
| `gateway/run_inbound_media.py` | 58 | — | rehome_inbound_media(L15) | 3 |
| `gateway/run_inbound_moa.py` | 58 | GatewayInboundMoaMixin(L16-58) | — | 7 |
| `gateway/run_inbound_reaped.py` | 54 | — | reaped_session_id(L12), evict_if_reaped(L29), evict_reaped_agent_off_loop(L41) | 0 |
| `gateway/run_inbound_transcription.py` | 373 | GatewayInboundTranscriptionMixin(L151-345) | _dedupe_audio_paths(L19), stt_enabled_for_turn(L47), _clip_digest(L62), _gate_key(L70), remember_gate_transcript(L76), _take_gate_transcript(L85) (+5) | 5 |
| `gateway/run_inbound_unauthorized.py` | 113 | UnauthorizedOwnerNotifier(L75-113) | pairing_profile_arg(L32), pairing_code_reply(L40), pairing_rate_limited_reply(L49), unauthorized_owner_hint(L53) | 4 |
| `gateway/run_loop_acceptance.py` | 55 | — | loop_tick_id(L20), claim_of_identity(L30), loop_tick_is_current(L41) | 1 |
| `gateway/run_media_append.py` | 138 | — | _json_payload_media_paths(L40), _collect_auto_append_media_tags(L54), _collect_history_media_paths(L107) | 2 |
| `gateway/run_notifications.py` | 1981 | GatewayNotificationsMixin(L182-1981) | _served_notice_target_key(L36), _safe_delivery_transport(L47), _refusal_retry_at(L78), _mark_internal_notification(L99), _held_reason(L115), _raw_process_event_session_id(L130) (+2) | 41 |
| `gateway/run_notifications_ownership.py` | 370 | GatewayNotificationOwnershipMixin(L66-370) | _delegate_parent(L21), _is_execution_transcript(L27), _local_completion_card(L44) | 9 |
| `gateway/run_notifications_restart.py` | 165 | GatewayRestartNoticeMixin(L44-165) | _notice_expired(L37) | 6 |
| `gateway/run_notifications_update.py` | 420 | GatewayUpdateNotificationsMixin(L46-420) | _update_failed_notice(L29), _update_output_tail(L41) | 6 |
| `gateway/run_platform_reconcile.py` | 951 | BuildPrint(L62-72), PlatformPlan(L114-124), PlatformConfigUnreadable(L165-168), PlatformChangeLedger(L242-299), GatewayPlatformReconcileMixin(L302-852) | _digest(L75), _runner_read_env(L80), platform_build_print(L88), plan_platform_changes(L127), _turn_platform(L141), _receipt(L147) (+11) | 13 |
| `gateway/run_plugin_injection.py` | 518 | GatewayPluginInjectionMixin(L139-518) | _plugin_admission(L31), admission_turn_scope(L41), _waiting_turn(L55), wake_background_wait(L71), _wake_if_person_queued(L93), _log_wake_failure(L102) (+3) | 18 |
| `gateway/run_plugin_rewire.py` | 168 | GatewayPluginRewireMixin(L25-81) | reload_plugins_verb(L84), _reconcile_plugin_mcp_servers(L134), _count_adapters(L164) | 7 |
| `gateway/run_profile_home.py` | 84 | — | _served_names(L9), resolve_profile_home_for_source(L14), completion_event_scope_or_refuse(L67) | 5 |
| `gateway/run_profile_reconcile.py` | 843 | GatewayProfileReconcileMixin(L92-627) | _stat_signature(L44), profile_serve_signature(L51), record_served_profiles_off_loop(L69), _added_profile_blocker(L82), _profile_lifecycle_verb(L630), unserve_profile_verb(L692) (+7) | 25 |
| `gateway/run_profile_scope.py` | 25 | — | prepare_profile_runtime_scope(L16) | 1 |
| `gateway/run_restored_delivery.py` | 38 | — | resume_pending_candidates(L10) | 2 |
| `gateway/run_resume_evidence.py` | 50 | — | _call_line(L21), unanswered_tool_calls_record(L31) | 1 |
| `gateway/run_runtime.py` | 834 | ProfileOwnershipRetained(L475-476) | reserved_profile_homes(L25), _build_profile_authority(L39), open_profile_store(L75), _prewarm_profile_stores(L87), pin_launch_store(L95), unpin_launch_store(L108) (+40) | 29 |
| `gateway/run_runtime_init.py` | 251 | GatewayRuntimeInitMixin(L8-251) | — | 7 |
| `gateway/run_runtime_listener.py` | 171 | — | _wait_for_address_retry(L24), _close_listener_if_stopping(L36), _start_gateway_api_waiting_for_address(L47), _webapp_unavailable_reason(L93), start_gateway_runtime_api(L114) | 4 |
| `gateway/run_shutdown.py` | 2149 | GatewayShutdownMixin(L189-2149) | _exit_with_failure_verdict(L45), _resolve_gateway_exit_verdict(L54), _log_suppressed(L127), _send_failed(L143), _send_error(L148), _notice_target_key(L153) (+3) | 39 |
| `gateway/run_shutdown_home_notice.py` | 146 | GatewayHomeShutdownNoticeMixin(L47-146) | settle_home_online_notice_debt(L22) | 6 |
| `gateway/run_shutdown_session_end.py` | 82 | GatewaySessionEndMixin(L15-82) | — | 1 |
| `gateway/run_startup.py` | 1969 | GatewayStartupMixin(L93-1969) | recover_left_core_in(L46), recover_left_core_at_gateway_start(L58), _own_policy_envs(L79) | 57 |
| `gateway/run_startup_liveness.py` | 47 | — | start_loop_liveness_guards(L14) | 4 |
| `gateway/run_status_filter.py` | 63 | — | _status_template_to_regex(L21), _template_regex(L29), status_chat_type(L47), is_terminal_failure_status(L53), hidden_outside_dm(L58) | 2 |
| `gateway/run_topics.py` | 822 | TopicLinkedElsewhere(L37-39), GatewayTopicThreadsMixin(L50-822) | _topic_restore_steps(L42), _collapse_title(L46) | 16 |
| `gateway/run_turn.py` | 2117 | GatewayTurnMixin(L150-2117) | _tool_call_logger(L58), _unexpected_silence_reply(L83), bound_model_input_without_hygiene(L94), hygiene_no_commit_reason(L120) | 61 |
| `gateway/run_turn_bubble_cleanup.py` | 65 | — | settle_turn_senders(L16), register_bubble_cleanup(L37) | 1 |
| `gateway/run_turn_context_overflow.py` | 98 | — | _overflow_verdict(L34), is_context_overflow_failure_result(L47), _escaped_error_reason(L60), is_context_overflow_exception(L74), is_content_policy_exception(L94) | 2 |
| `gateway/run_turn_final_reconcile.py` | 147 | — | _flood_wait(L29), _edit_carries_whole(L39), owns_reconcilable_preview(L56), _accepts_metadata(L77), edit_preview_to_final(L87), edit_streamed_message(L128) | 2 |
| `gateway/run_turn_followup_ack.py` | 60 | — | _followup_processing_hooks_apply(L17), _followup_cancel_outcome(L33), _run_followup_processing_hook(L53) | 1 |
| `gateway/run_turn_hygiene.py` | 847 | GatewayTurnHygieneMixin(L42-847) | — | 26 |
| `gateway/run_turn_persistence.py` | 958 | GatewayTurnPersistenceMixin(L59-958) | _acp_launch(L49) | 38 |
| `gateway/run_turn_prepare.py` | 913 | GatewayTurnPrepareMixin(L214-913) | _resolve_policy_agent_runtime(L47), _default_model_if_unset(L78), _recover_or_remember_model(L92), _managed_oauth_env_host(L118), _session_override_uses_managed_oauth(L130), _resolve_session_override_runtime(L156) (+3) | 43 |
| `gateway/run_turn_progress.py` | 1241 | GatewayTurnProgressMixin(L157-1232) | _append_progress_repeat_count(L34), _note_flood(L45), _in_flood_window(L66), _owed_send_failed(L75), _settle_progress_send(L89), _tool_lifecycle_payload(L97) (+3) | 29 |
| `gateway/run_turn_runner.py` | 1614 | _NoStreamConsumer(L139-141), _ExecApprovalDeclined(L144-151), TurnRunner(L251-1614) | _settled_result(L53), _renders_exec_approval_buttons(L63), _clarify_expired_notice(L75), _finite_viewer_turn(L92), _persisted_turn(L97), _agent_persisted_flag(L115) (+4) | 63 |
| `gateway/run_turn_runner_approval_settle.py` | 111 | — | register_timeout_notice(L26), _post_timeout_notice(L63), _timed_out_card_body(L83), _edit_card(L99) | 6 |
| `gateway/run_turn_runner_approval_text.py` | 74 | — | approval_text_prompt(L18), _cutting_text_prompt(L36) | 5 |
| `gateway/run_turn_runner_approval_transport.py` | 47 | — | approval_transport(L13) | 4 |
| `gateway/run_turn_runner_clarify_delivery.py` | 280 | _LateFailureWatch(L131-197) | text_fallback_coro(L35), _abort_for_outcome(L49), _clarify_send_disposition(L78), _clarify_send_then_wait(L86), _withdrawn(L200), withdrawn_result(L209) (+3) | 5 |
| `gateway/run_turn_setup_guard.py` | 197 | PreagentSetupStopped(L31-32), PreagentSetupTimeout(L35-37) | preagent_setup_guard(L41), cancel_preagent_setup(L102), run_preagent_setup(L118), pending_setup_busy_notice(L175) | 6 |
| `gateway/run_voice.py` | 536 | GatewayVoiceMixin(L64-536) | _is_platform_name(L34), _is_legacy_voice_key(L42), _owner_voice_config(L50) | 14 |
| `gateway/run_watchers.py` | 480 | GatewaySessionWatchersMixin(L52-480) | _interruptible_sleep(L37), drain_pending_cache_releases(L45) | 12 |
| `gateway/run_watchers_idle.py` | 103 | — | idle_policy_seconds(L19), _adapters(L30), has_buffered_input(L35), any_buffered_input(L51), idle_due(L66), forget_stretches(L81) (+1) | 1 |
| `gateway/runtime_bootstrap.py` | 86 | TicketStore(L25-86) | — | 0 |
| `gateway/runtime_bootstrap_windows.py` | 538 | _AclHeader(L81-83), _ImpersonationLeak(L126-128), NativeControlServer(L309-405), RefusedOwner(L447-453) | _native(L19), _api(L26), _token_sid(L32), _sid_text(L45), _process_sid(L60), _pipe_security(L86) (+16) | 2 |
| `gateway/runtime_contract.py` | 36 | RuntimeObservation(L12-16) | next_start_action(L19) | 0 |
| `gateway/runtime_downgrade_exit.py` | 107 | — | tree_predates_runtime(L36), downgrade_reason(L47), _stop_or_exit(L56), runtime_downgrade_watcher(L67) | 5 |
| `gateway/runtime_footer.py` | 211 | FooteredReply(L132-147), _FooterCaption(L150-152) | _home_relative_cwd(L30), _model_short(L44), _env_cwd(L49), resolve_footer_config(L57), _format_latency(L74), format_runtime_footer(L85) (+5) | 1 |
| `gateway/runtime_ownership.py` | 394 | OwnershipConflict(L23-24), ReservationCancelled(L27-28), ProfileOwnership(L164-240) | canonical_home(L31), tighten_lock_mode(L35), _open_checked(L59), _unlink_stale_lock(L69), foreign_lock_recovery(L101), unreadable_lock_recovery(L106) (+12) | 3 |
| `gateway/scale_to_zero.py` | 332 | _Refused(L201-215) | _env_str(L47), scale_to_zero_enabled(L51), parse_idle_timeout_seconds(L56), messaging_is_relay_only_or_absent(L67), should_arm(L76), is_idle(L83) (+10) | 1 |
| `gateway/session.py` | 1568 | SessionSource(L69-174), SessionContext(L178-203), SessionEntry(L496-642), _SessionFlight(L798-802), _RouteChecks(L806-815), _RouteDecision(L819-841) (+2) | _hash_id(L32), _hash_sender_id(L37), _hash_chat_id(L42), _is_path_unsafe(L48), _should_redact_pii(L213), _slack_tools_loaded(L225) (+15) | 19 |
| `gateway/session_a2a.py` | 186 | — | build_forward_policy(L19), is_forward_policy(L31), forward_author(L43), storage_source(L51), forward(L79), forward_to_owner(L141) (+1) | 14 |
| `gateway/session_acp_lifecycle.py` | 73 | — | end_idle_acp_session(L16), end_idle_viewer_session(L36), reopen_if_reattached(L58), end_idle_acp_sessions(L70) | 2 |
| `gateway/session_active_list.py` | 48 | — | _status(L15), active_list(L27) | 4 |
| `gateway/session_ancillary.py` | 694 | — | handlers(L24), subagent_control(L38), show_tools(L64), reload_skills(L108), attach_file(L137), _reachable_upload_home(L183) (+28) | 27 |
| `gateway/session_api.py` | 306 | — | _handle(L13), declared_api_session(L23), implicit_api_session(L37), api_generation_id(L51), continued_api_session(L59), room_session_id(L70) (+11) | 14 |
| `gateway/session_api_media.py` | 108 | — | _image_urls(L13), commit_api_images(L19), restore_api_images(L47), compact_settled_api_payloads(L70), rehydrate_api_images(L83) | 4 |
| `gateway/session_api_turn.py` | 597 | AdmissionQueued(L35-44) | api_settings(L47), check_api_turn(L52), _valid_owner_scope(L78), api_session_vars(L82), check_api_settings(L91), api_policy_scope(L113) (+22) | 21 |
| `gateway/session_authorities.py` | 352 | SessionAuthorities(L24-139), LocalBot(L143-151) | local_bots(L154), served_profile_name(L183), authority_for_home(L192), authority_for_profile_id(L206), active_authority(L210), require_active_authority(L219) (+8) | 9 |
| `gateway/session_authority.py` | 1611 | LiveSession(L58-129), SessionAuthority(L159-1522) | admission_row(L47), _log_drain_failure(L132), keyed_turn(L142), backfill_legacy_session_owners(L1525), backfill_compression_created_sources(L1549), initialize_session_authority(L1566) | 66 |
| `gateway/session_automation.py` | 1008 | AdmissionReplay(L25-37) | producer_identity(L43), completion_admission(L50), deliver_heartbeat(L69), _replaced_tick_claimed(L100), admit_process_notice(L108), _admit_folded_completion(L126) (+35) | 22 |
| `gateway/session_bot.py` | 1011 | — | _canonical_record_error(L43), _record_shape_error(L64), _is_pre_admission_pin(L79), _warn_malformed(L85), _scan_records(L89), _scan_owner_receipts(L114) (+42) | 31 |
| `gateway/session_bot_cancel.py` | 65 | — | cancel(L20), _cancel(L27) | 7 |
| `gateway/session_bot_mailbox.py` | 206 | — | mailbox_lock(L9), _mailbox_io(L27), _read_receipt(L48), read_receipt(L53), _write_receipt(L60), write_receipt(L79) (+12) | 5 |
| `gateway/session_bot_outcome.py` | 66 | — | owner_stopped(L21), forgotten_reply(L27), _last_words(L40), _reply_attempt(L55) | 5 |
| `gateway/session_bot_state.py` | 27 | — | bot_chat_state(L14) | 1 |
| `gateway/session_busy_controls.py` | 238 | — | handlers(L9), authorize(L18), busy_config(L30), verbose_config(L75), show_reasoning_config(L90), service_tier_config(L111) (+4) | 10 |
| `gateway/session_clarify_batch.py` | 42 | — | ask_clarify_batch(L16) | 2 |
| `gateway/session_clarify_lock.py` | 38 | — | clarify_lock(L15) | 2 |
| `gateway/session_cli_turn.py` | 247 | — | submit_cli_turn_fields(L20), admit_cli_turn(L25), cli_turn_scope(L66), _executing(L76), cli_turn(L84), rebind_api_text(L92) (+8) | 11 |
| `gateway/session_client.py` | 56 | — | client_problem(L23), client_kind(L36), normalized_client(L42), policy_client(L47) | 0 |
| `gateway/session_cold_review.py` | 143 | — | cold_review_history(L18), stored_transcript(L38), cold_review_parent(L49), start_cold_refine(L102) | 13 |
| `gateway/session_command_sink.py` | 37 | CommandSink(L20-23) | active_sink(L26), capture(L31) | 0 |
| `gateway/session_commands.py` | 581 | — | _split(L62), _first_token(L71), _first_word(L82), refusal_hint(L139), command_verdict(L149), _parse(L164) (+16) | 27 |
| `gateway/session_complete_path.py` | 39 | — | complete_path(L15) | 5 |
| `gateway/session_completion_notes.py` | 146 | — | _producer(L41), _noted_descriptor(L48), noted_completion(L57), _closed_by_user(L63), _wakes_unviewed_parent(L83), reopen_for_turn(L100) (+1) | 7 |
| `gateway/session_config.py` | 247 | — | handlers(L11), _authorize(L16), mcp_revision(L36), _client_config(L46), config_get(L65), session_voice_mode(L118) (+9) | 20 |
| `gateway/session_connections.py` | 164 | ConnectorRefusal(L13-18) | session_owned(L21), handlers(L26), pending_connection(L30), _request(L37), _view(L57), _handle(L63) (+5) | 18 |
| `gateway/session_context.py` | 297 | — | session_context_engaged(L21), _runtime_cwd(L80), set_current_session_id(L89), scoped_current_session_id(L104), scoped_turn_actor(L117), scoped_session_key(L135) (+13) | 3 |
| `gateway/session_context_refs.py` | 115 | — | expand_references(L18), _inbound_cwd(L34), inbound_references(L47), turn_references(L58), managed_turn_text(L86), refused_turn_result(L110) | 7 |
| `gateway/session_contract.py` | 107 | SessionActor(L13-17), SessionRef(L21-23), SessionHandle(L27-33), SessionCreate(L37-41), Submission(L45-49), AdmissionReceipt(L53-60) (+3) | — | 0 |
| `gateway/session_control_actions.py` | 198 | — | _validate(L27), _heartbeat(L38), _subgoal(L68), publish(L107), publish_async(L130), _read_control_snapshot(L151) (+2) | 11 |
| `gateway/session_controls.py` | 1094 | AuthorityConnection(L165-1094) | _refusal_data(L23), _profile_label(L41), _log_refusal(L52), _seen_storage_refusal(L84), _log_storage_failure(L96), display_projection(L123) (+3) | 79 |
| `gateway/session_cron.py` | 339 | — | bind_owner(L24), unbind_owner(L29), owner_for_home(L36), _admit_local_delivery(L43), deliver_to_local_chat(L65), current_execution(L83) (+10) | 27 |
| `gateway/session_cron_commands.py` | 29 | — | cron_read(L11), run_cron(L21) | 2 |
| `gateway/session_db_recovery.py` | 177 | _Unavailable(L18-22), _HealthSource(L25-26), RecoverableHandleCache(L55-177) | _publish_health(L34), _registry_owned(L47) | 1 |
| `gateway/session_deferred_pick.py` | 148 | — | defer_pick(L16), reask_on_attach(L42), _commit(L53), _commit_level(L84), apply_deferred_pick(L101) | 5 |
| `gateway/session_detached.py` | 310 | — | detached_route_of(L38), detached_key(L44), detached_session_id(L51), detach(L56), lane_source(L70), forget_detached(L79) (+15) | 10 |
| `gateway/session_discovery.py` | 65 | — | discover_commands(L8), list_plugins(L38) | 7 |
| `gateway/session_display.py` | 100 | — | submit_display_fields(L21), admit_display(L26), restore_display(L44), display_turn_scope(L56), submission_turn_scope(L65), admission_submission(L77) (+2) | 1 |
| `gateway/session_dm_threads.py` | 124 | — | _declared_topic_thread(L30), _topic_mode_enabled(L40), dm_thread_key_source(L58), dm_thread_batch_suffix(L81), session_db_for_source(L90), telegram_extra_for(L107) | 4 |
| `gateway/session_envelope.py` | 372 | — | _native_metadata(L40), _adapter_event(L65), _drop_remote_media(L72), _refuse(L90), _media_clause(L99), _event_clause(L119) (+8) | 12 |
| `gateway/session_events.py` | 138 | SessionEvents(L13-138) | — | 2 |
| `gateway/session_execution.py` | 256 | GatewaySessionAgentMixin(L33-256) | — | 15 |
| `gateway/session_finite.py` | 98 | — | finite_turn_required(L12), finite_clarify_reply(L23), unattended_turn(L28), hermes_launched_turn(L34), finite_turn_scope(L42), admit_finite(L54) (+2) | 6 |
| `gateway/session_group_controls.py` | 600 | — | dispatch_group_control(L62), _refusal(L108), _store(L117), _group(L125), _disband(L266), _revoke_routes_first(L303) (+12) | 22 |
| `gateway/session_group_peers.py` | 202 | — | _api_server(L17), room_link(L23), dispatch_target(L48), _invite(L53), _revoke(L69), _probe(L89) (+1) | 11 |
| `gateway/session_handoff.py` | 129 | HandoffRefusal(L29-36) | handlers(L18), _session(L23), _destination(L39), _unsettled(L62), check_settled(L72), request(L83) (+2) | 5 |
| `gateway/session_history_mount.py` | 82 | — | _reader(L20), mount_history(L32), is_history_mount(L54), require_history_leaf(L58), read_only(L73), require_history_access(L78) | 6 |
| `gateway/session_hosted_attachments.py` | 267 | — | _authorize(L15), _room_attachments(L28), upload(L43), download(L47), store_upload(L51), read_download(L66) (+8) | 9 |
| `gateway/session_hosted_controls.py` | 178 | HostedControls(L11-178) | — | 7 |
| `gateway/session_hosted_member_homes.py` | 198 | MemberHomeUnknownError(L29-38) | record_member_home(L41), record_attempt_home(L52), stopping_attempt_home(L60), stopping_attempt_homes(L70), _recorded_homes(L76), _served_here(L80) (+7) | 9 |
| `gateway/session_hosted_members.py` | 139 | — | member_roster(L22), refuse_unseatable(L65), _served(L78), _configured(L101), _config_entry(L115), _report(L134) | 5 |
| `gateway/session_hosted_rpc.py` | 348 | HostedRoomAuthorityRPC(L25-348) | — | 18 |
| `gateway/session_hosted_service.py` | 363 | CanonicalHostedRoomService(L53-300) | _check_claim(L22), attempt_retired(L31), retired_attempt_conflict(L42), probe_native_room_owner(L47), ensure_hosted_service(L303), _ensure_hosted_service(L314) (+2) | 20 |
| `gateway/session_hosted_transport.py` | 371 | HostedRoomOwnerRPC(L303-371) | owner_request(L37), _attest(L85), source_attachment_chunk(L101), source_attachment_digests(L123), _attachment_data(L141), _principal(L170) (+3) | 16 |
| `gateway/session_identity.py` | 361 | IdentityUnresolved(L37-40), RoutingIdentity(L44-87) | identity_of(L90), receiving_bridge_home(L96), clear_identity(L107), transport_profile_of(L120), replace_source(L135), _name(L147) (+7) | 6 |
| `gateway/session_images.py` | 45 | — | attach_bytes(L8), _stage(L23) | 3 |
| `gateway/session_inbox.py` | 178 | — | handlers(L38), continuing_surface(L42), _item(L57), _list(L73), list_items(L85), _mark(L94) (+5) | 10 |
| `gateway/session_info_reads.py` | 41 | — | _toolsets(L13), _platforms(L18), owner_lines(L26), run_info_read(L37) | 3 |
| `gateway/session_info_route.py` | 39 | — | channel_override_route(L9) | 2 |
| `gateway/session_ingress.py` | 640 | — | admit_message(L45), _marker_adopters(L124), _hand_over_turn_marker(L134), _move_marker(L156), _held_markers(L163), _registry(L170) (+18) | 30 |
| `gateway/session_ingress_burst.py` | 218 | _Burst(L28-35) | _kind(L38), _state(L44), _serial(L48), holds_busy_burst(L52), burst_gate(L57), dispatch_busy_burst(L76) (+9) | 4 |
| `gateway/session_ingress_context.py` | 266 | — | relay_callback(L18), relay_passthrough_event(L28), _relay_connector(L39), _relay_seal(L54), reseal_relay(L61), register_transport_home(L70) (+8) | 8 |
| `gateway/session_ingress_live_turn.py` | 76 | — | may_answer_live_turn(L20), answers_live_turn(L34), _replay_key(L50), was_consumed(L57), _route(L64) | 1 |
| `gateway/session_ingress_media.py` | 624 | _CaptureScope(L50-60) | _touch(L45), capture_lease(L64), drop_capture_lease(L77), abandon_capture(L92), release_abandoned_capture(L101), native_inputs_store(L113) (+24) | 10 |
| `gateway/session_kanban.py` | 451 | — | build_kanban_policy(L14), kanban_launch_policy(L65), run_task(L85), bind_worker_context(L168), _watch_submitter(L221), run_worker_turns(L241) (+11) | 28 |
| `gateway/session_lifecycle.py` | 357 | SessionLifecycleMixin(L80-357) | _now(L23), _new_session_id(L28), _iso(L32), _parse_iso(L36), is_delegate_child_row(L57), chat_owned(L66) (+1) | 5 |
| `gateway/session_listing.py` | 217 | — | check_page_params(L22), _binding_digest(L35), _encode_cursor(L40), _decode_cursor(L46), _excluded_sources(L59), _picker_row(L67) (+6) | 12 |
| `gateway/session_live_listing.py` | 114 | LiveEntry(L28-34) | _store_facts(L37), shown_before_read(L47), masked_pending(L57), _execution_state(L69), _readable(L74), live_entries(L90) | 5 |
| `gateway/session_llm_oneshot.py` | 262 | _Pool(L40-103), DeferredReply(L137-156) | handlers(L36), _pool(L106), forget(L113), stop(L122), _answer(L159), _validate(L192) (+2) | 9 |
| `gateway/session_local.py` | 656 | LocalSessionAdapter(L22-141) | forget_live_session(L144), authorize_local_source(L155), _bypass_policy(L175), load_profile_config(L192), profile_env_scope(L205), project_plugins_warning(L221) (+14) | 35 |
| `gateway/session_local_adoption.py` | 98 | — | on_owner_loop(L18), _binding(L26), _due(L35), _adopt(L46), adopt_before_restore(L52), adopt_local_compressions(L72) (+1) | 5 |
| `gateway/session_local_close.py` | 39 | — | _local_target(L13), closed_idle_unviewed(L20), closed_and_unviewed(L30) | 3 |
| `gateway/session_local_editor.py` | 75 | — | validate_editor(L9), request_editor_edit(L37), _policy_requester(L54), editor_scope(L69) | 6 |
| `gateway/session_local_inventory.py` | 270 | — | _start_update_prefetch(L23), _grouped(L34), _policy_tools(L44), _project(L59), _cli_startup_notices(L74), _unknown_toolsets(L93) (+6) | 22 |
| `gateway/session_local_mcp.py` | 506 | _Held(L146-153) | _json(L34), fingerprint(L38), validate_servers(L42), private_editor_request(L74), private_mutation_payload(L85), session_scope(L99) (+25) | 14 |
| `gateway/session_local_migration.py` | 381 | — | bind_native_transport(L25), unbind_native_transport(L38), legacy_row(L42), resolve_local_target(L48), _adoptable_cwd(L67), legacy_launch_params(L88) (+10) | 19 |
| `gateway/session_local_recovery.py` | 554 | _ReceiptRefused(L72-73), _CatchUpPending(L76-77) | local_adapter_map(L20), local_adapter(L35), local_source(L45), _refused_check(L57), _stored_receipt(L80), _with_untracked_compression(L91) (+24) | 20 |
| `gateway/session_local_route.py` | 50 | — | resolve_launch_route(L5), entry_default_model(L41) | 2 |
| `gateway/session_local_startup.py` | 193 | — | _route_snapshot(L16), _prepare(L21), _stopping(L49), _adapter(L53), _publish_sessions(L62), _publish_closes(L77) (+4) | 10 |
| `gateway/session_local_title.py` | 96 | — | resolve_titled_session(L12), resolve_latest_session(L47), validate_title(L78), title_new_session(L89) | 6 |
| `gateway/session_managed_worker.py` | 807 | ManagedExecutionUnknown(L36-37), ManagedWorker(L163-373) | managed_policy(L40), policy_if_managed(L45), _bootstrap(L63), _worker_config(L102), _session_yolo(L120), worker_turn_scope(L132) (+19) | 32 |
| `gateway/session_managed_worker_log.py` | 89 | — | worker_log_path(L25), _lock_for(L31), _append(L36), _redact(L57), drain_worker_stderr(L64) | 2 |
| `gateway/session_messaging_picks.py` | 131 | — | is_chat_pick(L21), _platform_key(L26), _apply_reasoning(L31), _pick_model(L36), apply_chat_pick(L71), messaging_route_info(L109) | 9 |
| `gateway/session_moa_turn.py` | 81 | — | default_preset(L16), moa_override(L28), admit_moa_turn(L34), stamp_moa_turn(L44), restore_moa_turn(L49), arm_admitted_moa(L54) (+1) | 5 |
| `gateway/session_mutation_compress.py` | 275 | — | compress_request(L13), prepare_compress(L32), _engine_compress(L124), _end_engine(L143), _configured_context_length(L153), _plugin_engine(L173) (+4) | 15 |
| `gateway/session_mutation_model.py` | 388 | _Route(L14-18) | _current_route(L21), prepare_model(L52), is_model_reset(L163), configured_default(L176), _reset_payload(L188), _provider_resolution_config(L202) (+7) | 16 |
| `gateway/session_mutation_policy.py` | 100 | — | _rebind(L13), prepare_reasoning(L22), prepare_workspace(L37), apply_pending_workspace(L58), prepare_edit_policy(L87) | 7 |
| `gateway/session_mutations.py` | 487 | — | _authorize_import(L28), _authorize_control(L43), _owner_ref(L80), mutate_session(L109), _owned_mutation(L118), _mutate_session(L151) (+5) | 31 |
| `gateway/session_native_recovery_routes.py` | 85 | — | _latest_native(L16), recovered_native_source(L23), verified_restored_relay_source(L38), recover_after_late_connection(L56), _try_recover(L67), _retry_recovery(L79) | 5 |
| `gateway/session_onboarding.py` | 336 | OnboardingRefusal(L28-33), _NoModelForTheRun(L36-37), _Discards(L170-177) | handlers(L40), _onboarding_connection(L46), start(L50), _choose_run(L104), _claim_before_run(L137), _create_chat(L154) (+10) | 22 |
| `gateway/session_open.py` | 153 | _Open(L38-91), _Gate(L94-110) | _reason(L27), open_local(L113), _live(L130), settled(L140) | 8 |
| `gateway/session_operator.py` | 38 | — | is_viewer_input(L16), check_local_input(L24) | 2 |
| `gateway/session_pending_controls.py` | 112 | PendingControls(L13-112) | — | 5 |
| `gateway/session_persistence.py` | 833 | SessionPersistenceMixin(L106-833) | authority_persistence(L36), owner_rule(L41), _messaging_labels(L54), _is_live_system_guard(L62), _fails_only_on_platform(L67), _with_platform(L85) (+2) | 12 |
| `gateway/session_picker_fields.py` | 64 | — | workspace_members(L18), fill_picker_fields(L24), current_segments(L46), live_picker_page(L52) | 2 |
| `gateway/session_plugin_rpc.py` | 83 | — | _off_loop(L19), resolve_plugin_rpc(L27), call_plugin_rpc(L37), publish_session_event(L58), _live(L72) | 8 |
| `gateway/session_policy.py` | 1414 | LocalSessionPolicy(L134-360) | session_pinned(L43), pin_reasoning_effort(L49), profile_config(L59), unpin_reasoning(L66), created_surface(L100), _refuse(L119) (+50) | 41 |
| `gateway/session_policy_credentials.py` | 529 | RecoveredSecrets(L65-70) | _defined(L20), _route_paths(L33), _is_header_block(L61), policy_identity(L73), _legacy_identities(L104), _fingerprint(L113) (+22) | 15 |
| `gateway/session_policy_refresh.py` | 305 | — | _follow(L20), refreshed_policy(L27), _settings(L52), _terminal(L81), _mcp_servers(L91), _server_name(L131) (+10) | 14 |
| `gateway/session_presence.py` | 226 | _Record(L52-55), ClientPresence(L58-114) | touch(L117), seen(L124), _session_id(L135), _idle_problem(L139), activity_problem(L148), report(L164) (+4) | 1 |
| `gateway/session_producer_lifecycle.py` | 179 | _Bracket(L52-76) | _turns(L26), mark_producer_admission(L34), _observed(L44), _open(L79), _executed_outcome(L114), producer_turn(L125) (+4) | 5 |
| `gateway/session_prompt_hooks.py` | 174 | _Opened(L41-54), PromptTable(L57-82) | control_opened(L85), request_opened(L98), request_settled(L109), _settle(L114), _frame_owner(L119), _enqueue(L131) (+3) | 5 |
| `gateway/session_prompt_pin.py` | 81 | SessionPromptPinMixin(L46-81) | sanitize_prompt_pin(L16) | 0 |
| `gateway/session_prune.py` | 82 | — | _filters(L16), prune(L24), _apply(L44) | 8 |
| `gateway/session_queued_controls.py` | 242 | — | handlers(L33), _interactive(L38), queued_controls(L51), pending_rows(L63), _queued(L77), steer_transfers(L83) (+7) | 7 |
| `gateway/session_reactions.py` | 55 | — | _parse(L16), _write(L27), react(L39) | 5 |
| `gateway/session_readiness.py` | 44 | — | readiness(L11) | 5 |
| `gateway/session_recovery.py` | 533 | SessionRecoveryMixin(L34-533) | _origin_json(L24) | 14 |
| `gateway/session_refine.py` | 104 | — | _local_session(L17), refine_local_session(L25) | 12 |
| `gateway/session_results.py` | 123 | — | record_unexecuted_failure(L8), record_terminal_failure(L25), _redacted(L39), retain_result(L55), prepare_result(L62), finish_result(L80) (+1) | 7 |
| `gateway/session_retirement.py` | 161 | — | _pinned(L24), _reviewing(L38), retire_idle(L45), retire_closed(L64), retire_at_idle(L74), retire_after_review(L87) (+4) | 7 |
| `gateway/session_retry_admission.py` | 50 | RetryRewrite(L24-31) | bind(L34), unbind(L38), take(L42) | 1 |
| `gateway/session_route_identity.py` | 90 | — | _named_entry(L22), _canonical(L27), configured_entry_key(L37), profile_route_identity(L54), resolved_route(L63), same_route(L81) | 5 |
| `gateway/session_route_recovery.py` | 206 | — | _messaging_platform(L33), _routed_entry(L43), _row_source(L54), _names_another_conversation(L72), _row_entry(L80), _mount_plan(L92) (+8) | 10 |
| `gateway/session_runtime_workers.py` | 260 | — | executing_sessions(L11), uncounted_runtime_work(L19), managed_worker_units(L30), wedged_managed_turn_count(L36), _open_prompts(L47), uncounted_runtime_work_units(L52) (+15) | 4 |
| `gateway/session_secret_prompt.py` | 52 | — | _skipped(L22), secret_prompt_scope(L28) | 4 |
| `gateway/session_server_requests.py` | 225 | _Pending(L27-45) | owned_by(L52), may_settle(L58), is_response_frame(L75), resolve(L81), ask_viewer(L112), ask_viewer_result(L121) (+5) | 4 |
| `gateway/session_setting_commands.py` | 166 | — | local_live(L14), local_policy(L19), session_busy_mode(L27), local_live_for_route(L45), local_authority_live(L58), _reasoning_mutation(L74) (+3) | 9 |
| `gateway/session_settlement_recovery.py` | 442 | — | _mark_unknown(L13), _transfers(L20), recover_failed_settlement(L29), completion_payload(L41), _publish_completion(L96), owner_stop_notice(L121) (+13) | 16 |
| `gateway/session_setup.py` | 76 | — | handlers(L9), _authorize(L14), _retire(L19), _state(L43), state(L49), set_run(L59) | 7 |
| `gateway/session_shell.py` | 79 | — | handlers(L22), shell_exec(L26), _run(L59) | 8 |
| `gateway/session_skin.py` | 33 | — | resolved_skin(L15) | 3 |
| `gateway/session_stall.py` | 76 | — | should_emit_session_stall_notification(L16), should_clear_session_stall_notification(L27), format_session_stall_notification(L37), _finite_float(L47), resolve_session_idle_seconds_from_activity(L58) | 0 |
| `gateway/session_state.py` | 240 | TurnState(L19-62), ConversationState(L66-83), PersistentState(L87-114), SessionState(L118-123), _FieldSpec(L130-135), _RunnerView(L145-162) (+1) | _spec(L138), _legacy_property(L222), legacy_dict_property(L234) | 0 |
| `gateway/session_stored_reads.py` | 512 | — | handlers(L60), _readable_target(L64), _uint(L90), _encode_cursor(L94), _decode_cursor(L106), _lineage_window(L138) (+22) | 12 |
| `gateway/session_sudo_prompt.py` | 56 | — | ask_sudo(L22), sudo_prompt_scope(L32) | 5 |
| `gateway/session_surface.py` | 129 | — | submit_surface_fields(L24), admit_surface(L29), restore_surface(L59), _hud_note(L68), _voice_live_note(L73), surface_note(L81) (+5) | 5 |
| `gateway/session_teammate_waits.py` | 56 | — | handlers(L15), _target_live_state(L19), bot_delivery_list(L38) | 5 |
| `gateway/session_terminal_cwd.py` | 103 | — | _local_backend(L26), _routing_entry(L41), restore_turn_cwd(L54), persist_turn_cwd(L73), forget_turn_cwd(L94) | 2 |
| `gateway/session_tool_events.py` | 30 | — | bounded_args(L7), bounded_result(L25) | 0 |
| `gateway/session_transcript.py` | 732 | TranscriptReadError(L22-27), SessionTranscriptMixin(L96-732) | _spool_dropped(L30), _bindable_text(L50), transcript_append_kwargs(L62) | 8 |
| `gateway/session_transcript_rows.py` | 95 | — | handoff_row(L25), _mark_index(L34), handoff_occurrence(L40), shown_occurrences(L45), handoff_rows(L51), page_handoffs(L57) (+1) | 1 |
| `gateway/session_transcript_subagent.py` | 67 | — | unavailable(L19), subagent_transcript(L24), _child(L34), _read(L54) | 7 |
| `gateway/session_tui_config.py` | 407 | — | handlers(L25), _word(L29), _statusbar(L33), _toggles(L38), _words(L57), _display(L64) (+15) | 20 |
| `gateway/session_tui_ops.py` | 374 | — | handlers(L24), _profile_home(L37), _multiplexed(L46), _live_ref(L51), save_session(L58), export_session(L89) (+8) | 26 |
| `gateway/session_tui_reads.py` | 324 | — | tui_read(L24), _stored_id(L35), _context_id(L41), _model_history(L46), _status(L53), _context(L83) (+10) | 25 |
| `gateway/session_tui_side.py` | 304 | _SideQuestionStop(L227-254) | handlers(L27), _admit(L32), _side_scope(L56), _resolve_runtime(L83), _side_agent(L89), _abandoned(L121) (+4) | 19 |
| `gateway/session_unattended_unknown.py` | 83 | — | is_unattended(L23), _unattended_unknown(L37), settle_recovered_unattended(L42), settle_unattended_unknown(L64) | 6 |
| `gateway/session_usage.py` | 350 | — | _finite(L26), _context(L30), _rate_limit(L54), plan_gauge(L62), usage_stats(L79), safe_warm_until(L109) (+14) | 16 |
| `gateway/session_vault_code_card.py` | 134 | _CodeRequest(L29-69) | _code_card_adapter(L72), code_card_scope(L78) | 5 |
| `gateway/session_vault_prompt.py` | 90 | — | release_unlocks(L27), vault_prompt_scope(L38) | 4 |
| `gateway/session_viewer_automation.py` | 181 | — | viewer_driven(L40), _max_turns(L48), _manager(L56), _wire(L67), _special(L84), invoke(L117) (+2) | 12 |
| `gateway/session_viewer_close.py` | 393 | _PendingClose(L53-68) | _physical_target(L31), _busy(L39), close_viewer_session(L71), _store_and_settle(L91), _persist_close(L102), forget_persisted_close(L106) (+22) | 13 |
| `gateway/session_worker.py` | 94 | — | _claim(L17), _verify(L46), worker_request(L55) | 7 |
| `gateway/session_worker_child.py` | 72 | — | _limit(L18), delegation_limits(L25), worker_child_request(L40) | 7 |
| `gateway/session_worker_construct.py` | 258 | StagedReceipt(L71-76), _PrefillPublication(L79-98) | construct_inputs(L14), _fallback_chain(L24), _ephemeral_prompt(L37), session_routing(L51), session_prefill(L58), stage_session_prefill(L101) (+9) | 11 |
| `gateway/session_worker_delegation.py` | 99 | — | _probe(L17), persist_worker_delegation(L32), worker_delegation_request(L67) | 8 |
| `gateway/session_worker_reservation.py` | 91 | — | verify_worker_identity(L19), owner_worker_subject(L54), reserve_admission_worker(L63), lose_admission_worker(L83) | 4 |
| `gateway/session_worker_spawn.py` | 36 | — | acquire_process(L6) | 1 |
| `gateway/shutdown_flush.py` | 573 | — | _get_flush_dir(L45), _write_payload(L57), _flush_value(L79), _source_dict(L95), flush_pending_to_file(L110), flush_overflow_to_file(L123) (+16) | 9 |
| `gateway/shutdown_forensics.py` | 290 | — | _signal_name(L31), _read_proc_field(L42), _proc_summary(L51), _read_marker(L68), snapshot_shutdown_context(L76), _async_diagnostic_script(L122) (+6) | 1 |
| `gateway/shutdown_watchdog.py` | 615 | _LoopFloorTimerHandle(L72-86), _LoopLivenessWatchdogHandle(L89-92) | _coerce_float(L64), _arm_loop_floor_timer(L95), start_loop_liveness_watchdog(L103), _run_liveness_forensics(L161), _sample_fire_memory(L208), _run_bounded_worker(L218) (+21) | 9 |
| `gateway/slash_access.py` | 248 | SlashAccessPolicy(L66-101) | display_command(L35), invocation_keys(L41), _coerce_list(L113), _coerce_id_list(L127), _coerce_command_list(L132), policy_from_extra(L141) (+4) | 5 |
| `gateway/slash_commands.py` | 1530 | GatewaySlashCommandsMixin(L177-1530) | _nested_dict(L85), _write_raw_config_leaf(L94), _preview(L104), _execute(L108), _restart_notify_payload(L114), _spawn_detached_update(L130) (+1) | 59 |
| `gateway/slash_commands_branch_thread.py` | 72 | — | parse_branch_args(L22), branch_thread_parent(L35), branch_dest_source(L51), format_thread_ref(L68) | 2 |
| `gateway/slash_commands_goals.py` | 267 | GatewayGoalCommandsMixin(L30-267) | _quiet_bool(L15), _mgr_call(L22) | 14 |
| `gateway/slash_commands_login.py` | 239 | _SignInAttempt(L27-32), GatewayLoginCommandsMixin(L58-239) | _publish_local_notice(L40) | 6 |
| `gateway/slash_commands_model.py` | 1156 | _ModelSwitchContext(L72-125), GatewayModelCommandsMixin(L150-1156) | _fast_route_supports(L36), _model_switch_skew_guard(L49), _persist_model_switch_to_config(L64), _model_provider_listing_lines(L132) | 28 |
| `gateway/slash_commands_session.py` | 1459 | GatewaySessionCommandsMixin(L213-1459) | _sattr(L45), _telegram_private_chat_owner(L50), _private_topic_lanes_of_one_chat(L59), _same_dm_origin(L70), _manual_compression_reply_lines(L81), _compress_preview_reply(L105) (+7) | 44 |
| `gateway/slash_commands_status.py` | 831 | GatewayStatusCommandsMixin(L294-831) | _clean_str(L27), _int_value(L32), _n(L40), _fmt(L44), _pct(L48), _clip(L52) (+13) | 24 |
| `gateway/status.py` | 2073 | _RuntimeStatusWriter(L58-154), StormInfo(L197-202), GatewayLiveness(L1253-1266) | _merge_over_on_disk(L162), _get_runtime_status_writer(L173), flush_runtime_status(L182), flush_runtime_status_async(L188), record_start_and_check_storm(L205), _get_process_hermes_home(L240) (+111) | 20 |
| `gateway/status_inline_source.py` | 171 | — | inline_source_flag_index(L15), command_line_runs_inline_source(L69), _bootstrap_entry(L111), inline_bootstrap_argv(L148), _inline_bootstrap_argv_cached(L162) | 1 |
| `gateway/status_lock_dir.py` | 50 | ScopedLockDirUnusable(L13-21) | unusable_lock_dir(L29), unusable_lock_dir_recovered(L39), reset_unusable_lock_dir_reports(L44), unusable_lock_dir_reported(L49) | 1 |
| `gateway/status_phrases.py` | 155 | — | _clean_phrase_list(L35), _merge_phrase_mapping(L44), _merge_phrase_file(L54), _iter_phrase_files(L63), _merge_phrase_paths(L82), _copy_catalog(L91) (+4) | 2 |
| `gateway/status_pid_records.py` | 52 | — | strict_identity_records(L23), names_a_previous_gateway(L36) | 1 |
| `gateway/status_report/__init__.py` | 11 | — | — | 0 |
| `gateway/status_report/payload.py` | 91 | — | read_status_source(L29), _own_platforms(L47), allowlisted_status(L59), build_report(L82) | 3 |
| `gateway/status_report/public.py` | 52 | — | public_platform_entry(L27), public_exit_reason(L47) | 2 |
| `gateway/status_report/reporter.py` | 489 | StatusReporter(L57-475) | _jittered(L53), status_reporter_from_launch_env(L478) | 8 |
| `gateway/status_report/target.py` | 65 | ReportTarget(L22-27) | report_target_from_env(L30), _parse(L47) | 0 |
| `gateway/status_report/transport.py` | 73 | Outcome(L25-33) | post_report(L36), _seconds(L64) | 2 |
| `gateway/status_scoped_locks.py` | 150 | — | scoped_lock_pid_is_ours(L16), scoped_lock_record_is_own_home(L26), scoped_lock_conflict(L47), _same_owner(L62), _foreign_owner_is_live(L73), _scoped_lock_record_is_stale(L91) (+2) | 3 |
| `gateway/status_served.py` | 79 | — | local_liveness_pid(L15), served_profile_runtime(L21), served_profile_mirror_platforms(L50) | 2 |
| `gateway/sticker_cache.py` | 112 | — | _resolve_cache_path(L21), _load_cache(L34), _save_cache(L45), get_cached_description(L55), cache_sticker_description(L60), cache_sticker_description_async(L75) (+3) | 2 |
| `gateway/stop_processes.py` | 51 | — | chat_process_ids(L19), _kill(L34), stop_chat_processes(L40), stopped_reply(L46) | 4 |
| `gateway/stream_consumer.py` | 1155 | StreamConsumerConfig(L68-83), _Tick(L87-103), GatewayStreamConsumer(L106-1155) | — | 12 |
| `gateway/stream_consumer_ceiling.py` | 270 | StreamCeilingMixin(L31-270) | — | 1 |
| `gateway/stream_consumer_directives.py` | 65 | — | strip_image_tags_for_display(L34), has_pending_media_directive(L53) | 1 |
| `gateway/stream_consumer_fallback.py` | 608 | StreamFallbackMixin(L24-608) | _edit_skipped(L19) | 4 |
| `gateway/stream_consumer_fences.py` | 49 | — | escape_code_fences_for_display(L8), open_code_fence_span(L16), ensure_closed_code_fences(L27) | 0 |
| `gateway/stream_consumer_redact.py` | 272 | — | _token_may_be_secret(L82), _open_key_block(L106), _probe_start(L120), _long_token_head_may_be_secret(L131), _open_anchors(L139), _last_line_opener(L161) (+5) | 3 |
| `gateway/stream_consumer_think.py` | 101 | StreamThinkFilterMixin(L18-101) | — | 1 |
| `gateway/stream_consumer_transport.py` | 697 | StreamTransportMixin(L26-697) | — | 4 |
| `gateway/stream_dispatch.py` | 84 | GatewayEventDispatcher(L21-81) | — | 1 |
| `gateway/stream_events.py` | 83 | MessageChunk(L16-18), MessageStop(L22-25), Commentary(L29-31), ToolCallChunk(L35-40), ToolCallFinished(L44-50), LongToolHint(L54-58) (+1) | — | 0 |
| `gateway/streaming_tts_consumer.py` | 239 | _HandleDeclined(L27-28), StreamingTTSConsumer(L31-239) | — | 3 |
| `gateway/stuck_loop_counts.py` | 46 | — | increment_restart_failure_counts(L18), clear_restart_failure_count(L29) | 1 |
| `gateway/systemd_notify.py` | 125 | SystemdWatchdog(L45-125) | _notify_socket(L12), notify(L16), extend_start_timeout(L31), watchdog_interval_seconds(L37) | 0 |
| `gateway/systemd_scope.py` | 477 | RestartSafeScopeUnavailable(L274-280), GatewayChildDispatch(L306-318) | _worker_memory_max_bytes(L48), _systemd_scope_argv(L102), _default_user_runtime_dir(L117), _secure_user_runtime_dir(L122), systemd_user_bus_env(L136), _systemd_scope_cached(L173) (+8) | 2 |
| `gateway/systemd_stop_mark.py` | 56 | — | _resolve_target_pid(L22), main(L41) | 1 |
| `gateway/turn_context.py` | 130 | TurnContext(L17-130) | — | 1 |
| `gateway/turn_executor.py` | 189 | _Worker(L27-35), _UnboundedThreadExecutor(L38-189) | _on_event_loop(L19) | 1 |
| `gateway/turn_lease.py` | 179 | TurnLeaseTimeoutError(L32-39), TurnLeaseToken(L42-57), _SessionLease(L60-71), SessionTurnLeaseRegistry(L74-179) | _holder_desc(L28) | 0 |
| `gateway/turn_thread_reset.py` | 50 | — | reset_reused_thread_state(L37) | 0 |
| `gateway/wake.py` | 313 | WakeNotAccepted(L50-59) | adapter_supports_push(L32), session_owned_by_profile(L62), admit_internal_event(L95), _runner_draining(L121), _local_receipt(L125), deliver_wake(L134) (+3) | 9 |
| `gateway/warning_notifications.py` | 106 | DiagnosticText(L6-11), TerminalFailureText(L14-16) | is_warning_status(L19), is_diagnostic_notice(L23), diagnostic_metadata(L33), effective_user_config(L44), diagnostic_turn_muted(L54), diagnostic_wake_muted(L61) (+3) | 2 |
| `gateway/webapp_listener.py` | 489 | WebappSettings(L43-56), WebappMount(L60-65), BrowserCredentialError(L277-278) | _config_document(L68), webapp_settings(L81), configured_port(L121), _configured_address(L128), _bare_host(L139), _canonical_host(L148) (+19) | 11 |
| `gateway/webhook_targets.py` | 34 | — | is_known_platform(L16), is_dispatchable_target(L32) | 2 |
| `gateway/whatsapp_identity.py` | 174 | — | _home_key(L27), register_bridge_session_dir(L31), _lid_mapping_session_dir(L36), normalize_whatsapp_identifier(L59), to_whatsapp_jid(L65), normalize_whatsapp_mention_jid(L85) (+4) | 1 |
| `gateway/windows_proactor_accept.py` | 103 | GuardedAccept(L33-90) | dropped_peer(L26), install_proactor_accept_guard(L93) | 0 |

## Package: `plugins` (306 files, 82,727 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `plugins/__init__.py` | 1 | — | — | 0 |
| `plugins/browser/_common.py` | 143 | CloudBrowserProvider(L20-143) | — | 2 |
| `plugins/browser/browser_use/__init__.py` | 9 | — | register(L8) | 1 |
| `plugins/browser/browser_use/provider.py` | 160 | BrowserUseBrowserProvider(L60-160) | _get_or_create_pending_create_key(L30), _clear_pending_create_key(L40), _should_preserve_pending_create_key(L45) | 4 |
| `plugins/browser/browserbase/__init__.py` | 9 | — | register(L8) | 1 |
| `plugins/browser/browserbase/provider.py` | 116 | BrowserbaseBrowserProvider(L26-116) | — | 2 |
| `plugins/browser/firecrawl/__init__.py` | 9 | — | register(L8) | 1 |
| `plugins/browser/firecrawl/provider.py` | 69 | FirecrawlBrowserProvider(L20-69) | — | 2 |
| `plugins/computer_use/__init__.py` | 108 | _ProviderCollector(L80-87) | _is_computer_use_dir(L26), _iter_provider_dirs(L35), discover_computer_use_providers(L46), find_provider_dir(L51), load_computer_use_provider(L56), _load_provider_from_dir(L65) (+2) | 3 |
| `plugins/computer_use/cua/__init__.py` | 33 | CuaDriverProvider(L10-29) | register(L32) | 4 |
| `plugins/config_backends/__init__.py` | 4 | — | — | 0 |
| `plugins/config_backends/remote/__init__.py` | 37 | — | get_remote_backend(L14), get_backend(L24), _reset_for_tests(L29) | 1 |
| `plugins/config_backends/remote/backend.py` | 952 | _FetchFailed(L64-70), _ProfileState(L74-94), _Private(L101-112), RemoteBackend(L168-926) | poll_interval(L44), _latest_config_version(L48), _log_notes(L54), _remember_read(L124), _read_base_for(L132), _private_for(L141) (+4) | 11 |
| `plugins/config_backends/remote/client.py` | 115 | Response(L27-39), TransportError(L42-43) | base_url(L46), shown_url(L52), instance_id(L57), _parse_body(L61), _retry_after(L71), bearer(L78) (+1) | 2 |
| `plugins/config_backends/remote/credentials.py` | 141 | PlaneCredentialError(L36-42) | _idp_env(L49), credential_kind(L53), plane_token(L57), _nous_token(L62), _bind_owner_secret_scope(L86), _idp_token(L104) | 5 |
| `plugins/config_backends/remote/destination.py` | 103 | CredentialDestinationError(L22-27), _RefuseRedirect(L78-88) | _is_loopback(L30), display_url(L39), checked_url(L56), open_credentialed(L100) | 1 |
| `plugins/config_backends/remote/diff.py` | 166 | — | json_equal(L17), diff(L30), intent_diff(L49), apply_intent(L80), _set_path(L92), _pop_path(L101) (+5) | 1 |
| `plugins/config_backends/remote/paths.py` | 89 | PathError(L14-15) | encode(L18), decode(L22), validate(L54), covers(L70), covering_lock(L75), from_dotted(L83) | 0 |
| `plugins/config_backends/remote/values.py` | 132 | — | to_wire(L31), _wire_key(L62), _secret_rules(L75), _is_env_config_key(L91), is_secret_path(L98), _walk(L110) (+1) | 2 |
| `plugins/context_engine/__init__.py` | 139 | _EngineCollector(L103-139) | _is_context_engine_dir(L25), _iter_engine_dirs(L35), discover_context_engines(L46), _is_bundled(L54), find_engine_dir(L58), load_context_engine(L70) (+1) | 5 |
| `plugins/cron_providers/__init__.py` | 114 | _ProviderCollector(L107-114) | _is_cron_provider_dir(L24), _user_provider_dirs(L36), _iter_provider_dirs(L42), find_provider_dir(L50), discover_cron_schedulers(L62), _is_bundled(L70) (+2) | 3 |
| `plugins/cron_providers/chronos/__init__.py` | 228 | ChronosCronScheduler(L47-223) | _cfg(L26), register(L226) | 8 |
| `plugins/cron_providers/chronos/_nas_client.py` | 85 | NasCronClientError(L18-34), NasCronClient(L37-85) | — | 1 |
| `plugins/cron_providers/chronos/settings.py` | 28 | — | chronos_settings(L21) | 2 |
| `plugins/cron_providers/chronos/verify.py` | 98 | — | _get_jwk_client(L25), verify_nas_fire_token(L41), fire_verification_settings(L73), get_fire_verifier(L96) | 1 |
| `plugins/dashboard_auth/_shared.py` | 355 | SkipRegistration(L89-95), NonInteractiveMixin(L295-307), JwtOAuthProvider(L310-355) | load_config_section(L44), resolve_env_or_cfg(L58), parse_leeway(L64), register_provider(L98), b64url_no_pad(L123), validate_redirect_uri(L128) (+7) | 2 |
| `plugins/dashboard_auth/basic/__init__.py` | 398 | BasicAuthProvider(L150-276) | hash_password(L60), _parse_password_hash(L71), validate_password_hash(L86), _verify_password(L103), _sign(L123), _unsign(L129) (+4) | 4 |
| `plugins/dashboard_auth/drain/__init__.py` | 157 | DrainSecretProvider(L68-107) | _shannon_bits(L39), assess_secret_strength(L48), _load_config_drain_auth_section(L112), _settings(L116), register(L138) | 3 |
| `plugins/dashboard_auth/nous/__init__.py` | 213 | NousDashboardAuthProvider(L46-150) | _scopes(L153), _load_config_oauth_section(L160), _settings(L164), register(L192), _swap_provider(L204) | 3 |
| `plugins/dashboard_auth/self_hosted/__init__.py` | 329 | SelfHostedOIDCProvider(L80-286) | _require_https_or_loopback(L62), _origin(L71), _load_config_oauth_section(L291), _settings(L295), register(L320) | 2 |
| `plugins/dashboard_auth/session_token/__init__.py` | 156 | SessionTokenProvider(L93-140) | _resolve_provisioned_token(L45), _load_session_token_auth_section(L55), _opt_out(L59), _settings(L67), register(L145) | 3 |
| `plugins/delegation/default/__init__.py` | 38 | DefaultDelegationProvider(L17-34) | register(L37) | 1 |
| `plugins/disk-cleanup/__init__.py` | 245 | — | _extract_path_arg(L32), _extract_paths_from_terminal(L38), _owner(L71), _pre_call_key(L75), _on_pre_tool_call(L80), _on_post_tool_call(L99) (+9) | 2 |
| `plugins/disk-cleanup/disk_cleanup.py` | 430 | — | _state_file(L27), is_safe_path(L32), _log(L59), load_tracked(L69), save_tracked(L91), _is_protected_dir(L136) (+18) | 2 |
| `plugins/hermes-achievements/dashboard/plugin_api.py` | 903 | — | _ach(L40), _data_dir(L149), _data_file(L161), _read_json(L176), _write_json(L185), _json_safe(L190) (+39) | 5 |
| `plugins/image_gen/_common.py` | 320 | StaticImageGenProvider(L140-168), HttpFailure(L241-252) | size_for(L50), load_image_gen_config(L55), resolve_static_model(L71), collect_source_images(L103), catalog_rows(L114), api_key_setup_schema(L131) (+10) | 3 |
| `plugins/image_gen/deepinfra/__init__.py` | 155 | DeepInfraImageGenProvider(L64-150) | _live_models(L22), _format_catalog_row(L32), _resolve_model(L52), register(L153) | 4 |
| `plugins/image_gen/fal/__init__.py` | 113 | FalImageGenProvider(L21-108) | register(L111) | 4 |
| `plugins/image_gen/krea/__init__.py` | 653 | KreaImageGenProvider(L521-648) | _load_krea_config(L111), _krea_section(L116), fallback_to_fal_enabled(L121), _fallback_eligible(L126), _resolve_model(L133), _resolve_managed_krea_gateway(L139) (+17) | 6 |
| `plugins/image_gen/meta-ai/__init__.py` | 130 | MetaImageGenProvider(L57-125) | _resolve_api_key(L28), _resolve_base_url(L33), _resolve_model(L51), register(L128) | 3 |
| `plugins/image_gen/openai-codex/__init__.py` | 319 | OpenAICodexImageGenProvider(L235-314) | _summarize_error_body(L48), _resolve_model(L62), _read_codex_credential(L67), _httpx_available(L84), _sniff_image_mime(L92), _encode_input_image(L99) (+9) | 7 |
| `plugins/image_gen/openai/__init__.py` | 220 | OpenAIImageGenProvider(L131-215) | _resolve_model(L45), _named_endpoint(L50), _resolve_endpoint(L65), _build_client(L79), _load_image_bytes(L95), _named_bytes_io(L123) (+1) | 7 |
| `plugins/image_gen/openrouter/__init__.py` | 834 | OpenRouterCompatImageProvider(L502-806) | _image_api_model(L80), _to_image_url_part(L180), _dict_at(L200), _list_at(L205), _extract_images(L210), _access_error_hint(L221) (+17) | 5 |
| `plugins/image_gen/xai/__init__.py` | 347 | XAIImageGenProvider(L213-342) | _base_url(L68), _fetch_live_models(L72), _live_models(L95), _fetch_live_models_or_empty(L122), _catalog(L130), _configured_model(L147) (+6) | 8 |
| `plugins/image_gen/xai/storage.py` | 113 | — | _dict_get(L17), _coerce_bool(L25), _coerce_expires_after(L33), read_xai_imagine_storage_config(L50), build_xai_storage_options(L66), xai_storage_notice_text(L81) (+1) | 2 |
| `plugins/kanban/dashboard/plugin_api.py` | 1849 | CreateTaskBody(L416-434), UpdateTaskBody(L535-553), BulkTaskBody(L556-571), _StatusRejected(L574-575), CommentBody(L799-801), LinkBody(L814-816) (+14) | _ws_upgrade_authorized(L50), _normalize_slug_or_400(L59), _resolve_board(L64), _existing_board_slug(L81), _conn(L89), _board_conn(L100) (+95) | 11 |
| `plugins/memory/__init__.py` | 706 | _ClaimGatedHandler(L416-441), _ProviderCollector(L444-561) | _registered_skills_for_active_home(L39), _get_project_plugins_dir(L51), _is_memory_provider_dir(L65), _defines_memory_provider(L79), _is_bundled(L100), _module_name(L104) (+23) | 13 |
| `plugins/memory/config_schema.py` | 143 | ProviderFieldOption(L34-39), ProviderField(L43-72), ProviderConfigSchema(L76-87) | get_provider_config_schema(L94), _schema_from_record(L134) | 2 |
| `plugins/memory/query_rewrite.py` | 117 | — | _bounded_user_message(L49), _extract_response_text(L56), _normalize_rewrite(L69), rewrite_memory_query(L92) | 1 |
| `plugins/model-providers/actual/__init__.py` | 97 | ActualProfile(L14-81) | — | 5 |
| `plugins/model-providers/ai-gateway/__init__.py` | 28 | VercelAIGatewayProfile(L9-18) | — | 2 |
| `plugins/model-providers/alibaba-coding-plan/__init__.py` | 41 | DashScopeProfile(L15-19) | — | 3 |
| `plugins/model-providers/alibaba/__init__.py` | 55 | DashScopeProfile(L15-19) | — | 3 |
| `plugins/model-providers/anthropic/__init__.py` | 59 | AnthropicProfile(L14-50) | — | 5 |
| `plugins/model-providers/arcee/__init__.py` | 11 | — | — | 2 |
| `plugins/model-providers/azure-foundry/__init__.py` | 15 | — | — | 2 |
| `plugins/model-providers/bedrock/__init__.py` | 18 | BedrockProfile(L7-8) | — | 2 |
| `plugins/model-providers/commandcode/__init__.py` | 99 | CommandCodeProfile(L19-59), CommandCodeAnthropicProfile(L62-70) | — | 3 |
| `plugins/model-providers/custom/__init__.py` | 108 | CustomProfile(L35-97) | _looks_like_ollama_endpoint(L13), _always_thinks(L30) | 4 |
| `plugins/model-providers/deepinfra/__init__.py` | 67 | _DeepInfraProfile(L11-50) | — | 5 |
| `plugins/model-providers/deepseek/__init__.py` | 64 | DeepSeekProfile(L25-51) | — | 3 |
| `plugins/model-providers/fireworks/__init__.py` | 49 | FireworksProfile(L11-26) | — | 3 |
| `plugins/model-providers/gmi/__init__.py` | 22 | — | — | 3 |
| `plugins/model-providers/google/__init__.py` | 21 | — | — | 3 |
| `plugins/model-providers/google/account.py` | 160 | SolsticeProfile(L122-148) | current_model_id(L54), _thinking_levels(L69), _setup_efforts(L78), _thinking_config(L84), _auth_handler(L113) | 5 |
| `plugins/model-providers/google/account_auth.py` | 76 | — | _err(L20), _nas_base_url(L25), _nas_request(L31), discover_client(L53), broker_token_request(L62) | 2 |
| `plugins/model-providers/google/account_client.py` | 117 | SolsticeClient(L51-117) | interactions_url(L38), single_request(L43) | 6 |
| `plugins/model-providers/google/api_key.py` | 130 | GeminiProfile(L27-88) | _keepalive_http_client(L91) | 10 |
| `plugins/model-providers/google/client.py` | 149 | GeminiClient(L67-149) | _configured_api(L38), uses_interactions(L58) | 7 |
| `plugins/model-providers/google/interactions.py` | 582 | StreamState(L387-414) | _finish_reason(L60), _image_content(L80), _content_blocks(L95), _call_arguments(L109), _function_result(L118), _assistant_steps(L140) (+34) | 2 |
| `plugins/model-providers/google/long_decode.py` | 90 | — | long_decode_max_output_tokens(L33), _candidate(L41), continuation_token(L47), merge_hop_usage(L54), merge_hop_responses(L63), split_stream_continuation(L72) | 1 |
| `plugins/model-providers/google/native_adapter.py` | 927 | GeminiAPIError(L188-195), _GeminiStreamChunk(L596-596), GeminiNativeClient(L769-899), AsyncGeminiNativeClient(L902-924) | _api_client(L52), probe_gemini_tier(L107), _response_text(L134), is_free_tier_quota_error(L141), wrong_gemini_surface_guidance(L146), is_standard_key_auth_error(L165) (+39) | 8 |
| `plugins/model-providers/google/schema.py` | 198 | — | _stringify_enum_value(L35), _normalize_gemini_type_array(L44), sanitize_gemini_schema(L68), sanitize_gemini_tool_parameters(L122), _resolve_local_ref(L141), _inline_refs(L154) (+1) | 1 |
| `plugins/model-providers/huggingface/__init__.py` | 14 | — | — | 2 |
| `plugins/model-providers/kilocode/__init__.py` | 11 | — | — | 2 |
| `plugins/model-providers/kimi-coding/__init__.py` | 87 | KimiProfile(L36-71) | _is_confirmed_kimi_coding_url(L22), _kimi(L74) | 4 |
| `plugins/model-providers/lmstudio/__init__.py` | 60 | LMStudioProfile(L36-54) | normalize_lmstudio_runtime_base_url(L21) | 4 |
| `plugins/model-providers/meta-ai/__init__.py` | 78 | MetaAIProfile(L17-54) | — | 3 |
| `plugins/model-providers/minimax/__init__.py` | 62 | MiniMaxProfile(L20-38) | _is_minimax_global_openai_base_url(L15) | 2 |
| `plugins/model-providers/nebius-token-factory/__init__.py` | 50 | NebiusTokenFactoryProfile(L15-31) | — | 3 |
| `plugins/model-providers/nous/__init__.py` | 84 | NousProfile(L11-68) | — | 6 |
| `plugins/model-providers/novita/__init__.py` | 19 | — | — | 2 |
| `plugins/model-providers/nvidia/__init__.py` | 34 | NvidiaProviderProfile(L9-24) | — | 2 |
| `plugins/model-providers/ollama-cloud/__init__.py` | 43 | OllamaCloudProfile(L15-35) | — | 3 |
| `plugins/model-providers/openai-codex/__init__.py` | 12 | — | — | 2 |
| `plugins/model-providers/opencode-zen/__init__.py` | 149 | OpenCodeGoProfile(L57-118), OpenCodeZenProfile(L121-127) | _flat_model_name(L24), _is_deepseek_thinking_model(L35), _is_glm_5_2_model(L40), _classify_go_error(L46) | 6 |
| `plugins/model-providers/openrouter/__init__.py` | 217 | OpenRouterProfile(L60-204) | _anthropic_reasoning_is_mandatory(L32), _sticky_key(L40) | 8 |
| `plugins/model-providers/qwen-oauth/__init__.py` | 72 | QwenProfile(L26-64) | _normalize_parts(L8) | 2 |
| `plugins/model-providers/router/__init__.py` | 303 | _CacheState(L38-46), RouterProfile(L264-287) | _state(L55), _base_url(L66), _resolve_api_key(L82), _dig(L100), _parse_efforts(L107), _disk_path(L139) (+6) | 7 |
| `plugins/model-providers/stepfun/__init__.py` | 11 | — | — | 2 |
| `plugins/model-providers/tencent-tokenhub/__init__.py` | 40 | TokenHubProfile(L19-34) | — | 3 |
| `plugins/model-providers/upstage/__init__.py` | 58 | UpstageProfile(L21-47) | — | 3 |
| `plugins/model-providers/vertex/__init__.py` | 36 | VertexProfile(L14-25) | — | 4 |
| `plugins/model-providers/xai/__init__.py` | 13 | — | — | 3 |
| `plugins/model-providers/xiaomi/__init__.py` | 14 | — | — | 2 |
| `plugins/model-providers/zai/__init__.py` | 87 | ZaiProfile(L45-76) | _model_supports_thinking(L20), _has_token(L26), _glm_5_2_reasoning_effort(L31) | 4 |
| `plugins/platforms/a2a/__init__.py` | 116 | — | check_requirements(L25), validate_config(L30), is_connected(L35), interactive_setup(L50), register(L97) | 5 |
| `plugins/platforms/a2a/adapter.py` | 906 | _ThreadingHTTPServerV6(L124-133), A2ARequestHandler(L153-274), A2AAdapter(L277-906) | _reply_timeout(L66), _orphan_timeout(L74), _default_agent_name(L79), _clean_slug(L91), _join_url(L97), _active_profile_name(L104) (+4) | 9 |
| `plugins/platforms/a2a/card_signature.py` | 193 | — | _b64url_decode(L30), _b64url_encode(L34), _reject_floats(L38), canonicalize(L52), _verify_one(L67), verify_card_signatures(L121) (+1) | 0 |
| `plugins/platforms/a2a/protocol.py` | 491 | TurnTracker(L235-255), RateLimiter(L258-275), Metrics(L278-299), TaskStore(L305-445) | _env_int(L46), max_pingpong_turns(L50), now_iso(L55), build_agent_card(L60), skills_from_toolsets(L83), jsonrpc_result(L93) (+24) | 2 |
| `plugins/platforms/a2a/security.py` | 295 | A2ASecurityContext(L79-152) | _startup_env(L26), verify_peer_card(L38), _parse_peer_tokens(L53), _configured_trusted_peers(L59), _unbracket(L73), browser_post_refusal(L155) (+8) | 8 |
| `plugins/platforms/a2a/tools.py` | 369 | — | _load_config(L25), _configured_peers(L31), _peer_from_entry(L35), _resolve_peer(L40), _auth_header(L48), _http_json(L52) (+17) | 3 |
| `plugins/platforms/bluebubbles/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/bluebubbles/adapter.py` | 774 | BlueBubblesAdapter(L123-663) | _redact(L72), _safe_error(L77), check_bluebubbles_requirements(L87), _normalize_server_url(L95), _closed_ext(L102), _temp_guid(L108) (+6) | 14 |
| `plugins/platforms/bluebubbles/gateway_env.py` | 31 | — | — | 3 |
| `plugins/platforms/buzz/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/buzz/adapter.py` | 1966 | BuzzAdapter(L511-1760) | _get_scoped_secret(L40), _scoped_platform_setting(L46), _escape_unresolved_presentation_mention(L87), _safe_attachment_filename(L114), _attachment_origin(L127), _consume_ws_read_task(L163) (+42) | 15 |
| `plugins/platforms/buzz/buzz_cursors.py` | 88 | BuzzCursorMixin(L15-88) | — | 2 |
| `plugins/platforms/buzz/nostr_auth.py` | 177 | — | _bech32_polymod(L24), _bech32_hrp_expand(L35), _decode_nsec(L39), decode_private_key(L70), _point_add(L87), _point_multiply(L103) (+5) | 0 |
| `plugins/platforms/buzz/send_targets.py` | 10 | — | — | 1 |
| `plugins/platforms/discord/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/discord/adapter.py` | 7048 | _Snowflake(L74-81), _DiscordNonConversationalMessageTracker(L440-507), VoiceReceiver(L658-1155), DiscordAdapter(L1187-6100) | _voice_mixer_module(L44), _image_ext_from_content_type(L54), _format_discord_markdown_link(L65), _default_voice_ack_phrases(L177), _t_discord(L182), _native_slash_commands(L187) (+32) | 55 |
| `plugins/platforms/discord/adapter_authorization.py` | 55 | DiscordAuthorizationMixin(L13-55) | is_automated_message(L5) | 4 |
| `plugins/platforms/discord/adapter_command_sync.py` | 172 | DiscordCommandSyncMixin(L27-172) | app_command_scopes(L8) | 0 |
| `plugins/platforms/discord/adapter_component_auth.py` | 100 | — | component_chat_context(L9), _component_check_auth(L21), opener_refusal(L85) | 3 |
| `plugins/platforms/discord/adapter_config_readers.py` | 75 | — | _read_dm_role_auth_guild(L11), _read_discord_prompt_timeout(L36), _resolve_exec_approval_admin_gate(L60) | 3 |
| `plugins/platforms/discord/adapter_exec_approval_view.py` | 171 | — | build_exec_approval_view(L16) | 4 |
| `plugins/platforms/discord/adapter_hint.py` | 12 | — | — | 0 |
| `plugins/platforms/discord/adapter_live_gates.py` | 83 | DiscordLiveGatesMixin(L23-83) | — | 2 |
| `plugins/platforms/discord/adapter_media.py` | 565 | DiscordMediaMixin(L59-564) | _ogg_opus_duration(L33) | 3 |
| `plugins/platforms/discord/adapter_opus.py` | 72 | — | load_opus_codec(L25), _find_discord_windows_bundled_opus(L60) | 0 |
| `plugins/platforms/discord/adapter_reactions.py` | 83 | DiscordReactionsMixin(L13-83) | — | 1 |
| `plugins/platforms/discord/adapter_slash_auth.py` | 94 | DiscordSlashAuthMixin(L12-94) | — | 0 |
| `plugins/platforms/discord/adapter_thread_titles.py` | 111 | _TitleRename(L25-29), SemanticThreadRenames(L32-75), DiscordThreadTitlesMixin(L78-111) | — | 0 |
| `plugins/platforms/discord/adapter_vault_code.py` | 126 | _DropVaultCodeFrames(L22-27), DiscordVaultCodeMixin(L104-126) | build_vault_code_view(L37) | 2 |
| `plugins/platforms/discord/adapter_voice_info.py` | 72 | DiscordVoiceInfoMixin(L8-72) | — | 0 |
| `plugins/platforms/discord/dashboard_card.py` | 8 | — | — | 0 |
| `plugins/platforms/discord/ffmpeg_utils.py` | 32 | — | _shared_find_ffmpeg(L12), resolve_ffmpeg_executable(L21) | 1 |
| `plugins/platforms/discord/gateway_env.py` | 21 | — | — | 2 |
| `plugins/platforms/discord/onboarding.py` | 294 | DiscordBotCheck(L36-55) | _owners(L58), check_bot_token(L70), _clean_discord_user_ids(L91), _discord_token_shape_error(L105), _prompt_discord_bot_token(L119), _prompt_checked_token(L135) (+5) | 4 |
| `plugins/platforms/discord/recovery.py` | 78 | DiscordRecoveryStore(L22-78) | — | 2 |
| `plugins/platforms/discord/send_targets.py` | 15 | — | — | 1 |
| `plugins/platforms/discord/standalone_rest.py` | 132 | — | api_url(L26), _seconds(L36), close_response(L43), read_bytes_limited(L53), _retry_after(L80), multipart(L95) (+1) | 0 |
| `plugins/platforms/discord/voice_mixer.py` | 225 | MixerChild(L39-75), VoiceMixer(L78-176) | _require_numpy(L25), decode_to_pcm(L179), synth_ambient_pcm(L199) | 1 |
| `plugins/platforms/email/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/email/adapter.py` | 1047 | _IPv4SMTP(L162-164), _IPv4SMTP_SSL(L167-169), EmailAdapter(L463-979) | _esecret_int(L101), _esecret_bool(L106), _normalize_security(L111), _tls_context(L119), _close_imap(L128), _create_ipv4_connection(L145) (+22) | 13 |
| `plugins/platforms/email/gateway_env.py` | 21 | — | — | 2 |
| `plugins/platforms/google_chat/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/google_chat/adapter.py` | 1832 | _CachedGoogleAuthRequest(L64-84), _SACredentialError(L256-261), _ThreadCountStore(L297-355), GoogleChatAdapter(L390-1598) | _adc_would_borrow_foreign_credentials(L37), _get_google_id_token_request(L87), _verify_google_id_token(L99), _load_google_modules(L107), _http_status(L173), _is_retryable_error(L178) (+20) | 18 |
| `plugins/platforms/google_chat/cards.py` | 190 | — | format_message(L30), _required_str(L66), _copy_opt(L74), _required_list(L82), _button_to_chat(L89), _text_widget(L99) (+9) | 0 |
| `plugins/platforms/google_chat/oauth.py` | 447 | — | _sanitize_email(L60), _token_rel(L65), _user_tokens_dir(L70), _token_path(L74), _client_secret_path(L79), _pending_auth_path(L83) (+24) | 3 |
| `plugins/platforms/google_chat/setup_files.py` | 133 | — | _run_captured(L25), handle_setup_files_command(L33) | 2 |
| `plugins/platforms/irc/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/irc/adapter.py` | 619 | IRCAdapter(L122-328), _StandaloneConn(L452-483) | _parse_irc_message(L47), _extract_nick(L61), _ms_id(L66), _env_or_extra(L70), _server_channel(L75), _chunk_paragraph(L80) (+16) | 9 |
| `plugins/platforms/line/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/line/adapter.py` | 1001 | State(L150-156), _CacheEntry(L160-163), RequestCache(L166-196), _LineClient(L224-278), LineAdapter(L378-896) | strip_markdown_preserving_urls(L103), split_for_line(L117), verify_line_signature(L138), _resolve_chat(L203), _allowed_for_source(L212), _text_message(L281) (+17) | 11 |
| `plugins/platforms/matrix/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/matrix/adapter.py` | 3140 | MatrixRoomIdentity(L237-249), _MatrixApprovalPrompt(L253-263), _MatrixPickerPrompt(L267-277), MatrixAdapter(L624-2971) | _run_media_tool(L93), _matrix_voice_metadata_for_file(L98), _resolve_matrix_bang_command(L138), _normalize_matrix_bang_command(L164), _extract_reply_fallback(L179), _strip_reply_fallback(L199) (+34) | 32 |
| `plugins/platforms/matrix/adapter_catch_up.py` | 238 | CatchUpRateLimited(L112-114), MatrixCatchUp(L130-238) | persistent_sync_store(L11), load_since(L47), resolve_catch_up_window(L60), _joined_since_checkpoint(L68), select_catch_up_ids(L76), _rate_limited(L117) (+1) | 0 |
| `plugins/platforms/matrix/adapter_crypto.py` | 51 | _CryptoStateStore(L12-51) | — | 0 |
| `plugins/platforms/matrix/adapter_hint.py` | 14 | — | — | 0 |
| `plugins/platforms/matrix/adapter_html.py` | 166 | _MatrixHtmlSanitizer(L91-157) | _latex_to_tokens(L27), _tokens_to_mx_maths(L51), _tokens_to_tex_source(L67), _sanitize_matrix_html(L80), _pre_sanitize_matrix_markdown(L160) | 0 |
| `plugins/platforms/matrix/adapter_sync.py` | 31 | — | _is_permanent_matrix_auth_error(L12) | 0 |
| `plugins/platforms/matrix/dashboard_card.py` | 11 | — | — | 0 |
| `plugins/platforms/matrix/gateway_env.py` | 34 | — | _e2ee(L8) | 3 |
| `plugins/platforms/matrix/media_download.py` | 57 | MatrixMediaTooLarge(L17-18) | read_body_capped(L21), download_mxc_capped(L39) | 0 |
| `plugins/platforms/matrix/send_targets.py` | 12 | — | _parse_send_target(L4) | 0 |
| `plugins/platforms/matrix/session_proxy.py` | 21 | — | _socks_connector_missing(L6), matrix_redaction_proxy(L14) | 1 |
| `plugins/platforms/matrix/voice_mention.py` | 132 | VoiceGate(L36-43), ParkedVoices(L46-132) | has_voice_marker(L27), is_voice_event(L32) | 0 |
| `plugins/platforms/mattermost/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/mattermost/adapter.py` | 796 | MattermostAdapter(L104-636) | _with_mentions_disabled(L52), _channel_id_set(L59), _post_result(L65), _url_filename(L71), _url_and_token(L75), check_mattermost_requirements(L82) (+5) | 10 |
| `plugins/platforms/mattermost/gateway_env.py` | 23 | — | — | 2 |
| `plugins/platforms/ntfy/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/ntfy/adapter.py` | 381 | _FatalStreamError(L40-41), NtfyAdapter(L118-305) | _build_auth_header(L54), _publish_headers(L69), _truncate_body(L82), _response_message_id(L91), _server_url(L99), check_requirements(L103) (+5) | 6 |
| `plugins/platforms/photon/__init__.py` | 4 | — | — | 1 |
| `plugins/platforms/photon/adapter.py` | 1873 | PhotonSidecarStartupError(L174-181), PhotonSidecarError(L184-196), PhotonAdapter(L676-1674) | _aiter_ndjson_lines(L93), _runtime_record_path(L107), _legacy_runtime_record_path(L112), _current_runtime_record_path(L118), _write_runtime_record(L126), _read_runtime_record(L134) (+44) | 16 |
| `plugins/platforms/photon/auth.py` | 777 | PhotonDashboardAuthError(L36-37), DeviceCode(L282-288), _DeviceTokenCandidate(L292-295) | _auth_json_path(L54), _load_auth(L59), _save_auth(L71), _pool_first(L98), _store_pool_record(L104), load_photon_token(L113) (+51) | 4 |
| `plugins/platforms/photon/cli.py` | 427 | — | register_cli(L25), dispatch(L47), _run_device_login(L58), _setup_token(L76), _setup_project(L98), _setup_credentials(L120) (+10) | 7 |
| `plugins/platforms/photon/sidecar_paths.py` | 138 | — | _is_in_sealed_bundle(L45), sealed_bundle_deps_missing(L62), dir_writable(L70), _lock_newer_than_install(L87), resolve_sidecar_dir(L99), _sidecar_dir(L128) (+1) | 1 |
| `plugins/platforms/raft/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/raft/adapter.py` | 588 | ActivityQueue(L179-206), RaftAdapter(L309-517) | _resolve_raft_profile(L79), check_raft_requirements(L91), _has_content_field(L97), _safe_scalar(L103), _content_string(L108), _duration_ms(L118) (+18) | 11 |
| `plugins/platforms/signal/__init__.py` | 6 | — | — | 1 |
| `plugins/platforms/signal/adapter.py` | 1001 | SignalAdapter(L177-1001) | _parse_comma_list(L68), _guess_extension(L73), _is_image_ext(L86), _is_audio_ext(L90), _ext_to_mime(L94), _remux_aac_to_m4a(L99) (+5) | 12 |
| `plugins/platforms/signal/gateway_env.py` | 25 | — | — | 3 |
| `plugins/platforms/signal/register.py` | 77 | — | _is_connected(L21), _validate_config(L28), _parse_send_target(L43), register(L52) | 7 |
| `plugins/platforms/signal/setup.py` | 113 | — | _gw(L8), _signal_line_input(L13), interactive_setup(L22) | 1 |
| `plugins/platforms/signal/signal_format.py` | 176 | — | _split_fenced(L21), _utf16_len(L40), _normalize_bullet_markers(L45), _fence_tables(L53), _fence_unfenced_tables(L61), markdown_to_signal(L80) | 1 |
| `plugins/platforms/signal/signal_rate_limit.py` | 196 | SignalRateLimitError(L28-34), SignalSchedulerError(L37-38), SignalAttachmentScheduler(L87-177) | _error_message(L46), _extract_retry_after_seconds(L50), _is_signal_rate_limit_error(L64), _format_wait(L75), _signal_send_timeout(L81), get_scheduler(L183) (+1) | 2 |
| `plugins/platforms/signal/standalone.py` | 127 | — | _signal_send_batch(L17), _send_signal(L51), standalone_send(L124) | 4 |
| `plugins/platforms/simplex/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/simplex/adapter.py` | 738 | SimplexAdapter(L115-624) | _parse_comma_list(L53), _warn_name_allowlist_entries(L62), _redact_id(L80), _is_image_ext(L87), _is_audio_ext(L91), _mime_for_ext(L95) (+9) | 9 |
| `plugins/platforms/slack/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/slack/adapter.py` | 7083 | _ThreadContextCache(L258-273), _NativeTaskCardStream(L330-338), SlackAdapter(L994-6616) | _model_picker_expired_notice(L106), _slack_unfurl_kwargs(L118), _read_error_text_limited(L133), _slack_response_payload(L157), _is_table_row(L180), _disp_width(L186) (+53) | 41 |
| `plugins/platforms/slack/adapter_config_readers.py` | 26 | — | _extra_or_env_flag_getter(L8), _extra_or_env_channel_set_getter(L18) | 0 |
| `plugins/platforms/slack/adapter_forwarded.py` | 179 | — | slack_file_marker(L30), is_forward(L42), own_bot_ids(L46), is_linked_message(L53), is_shared_message(L64), files_with_forwarded(L69) (+9) | 1 |
| `plugins/platforms/slack/adapter_hint.py` | 12 | — | — | 0 |
| `plugins/platforms/slack/adapter_image_batch.py` | 56 | — | collect_image_uploads(L16) | 1 |
| `plugins/platforms/slack/adapter_reactions_context.py` | 45 | — | slack_reactions_marker(L24) | 0 |
| `plugins/platforms/slack/adapter_slash_lane.py` | 38 | SlashHandoffLanes(L14-38) | — | 0 |
| `plugins/platforms/slack/adapter_slash_payload.py` | 39 | — | slash_command_text(L8), slash_thread_id(L28) | 1 |
| `plugins/platforms/slack/adapter_socket_lifecycle.py` | 36 | SlackSocketLifecycleMixin(L9-36) | — | 0 |
| `plugins/platforms/slack/adapter_vault_code.py` | 179 | _DropVaultCodeFrames(L30-35), _CodeCard(L47-55), SlackVaultCodeMixin(L68-179) | t(L58), _mrkdwn_escape(L64) | 2 |
| `plugins/platforms/slack/block_kit.py` | 660 | — | _is_list_line(L58), _indent_level(L63), _mention_element(L95), _inline_elements(L112), _nonempty_elements(L199), _header_block(L212) (+15) | 0 |
| `plugins/platforms/slack/dashboard_card.py` | 27 | — | — | 0 |
| `plugins/platforms/slack/gateway_env.py` | 32 | — | _home(L7) | 2 |
| `plugins/platforms/slack/send_targets.py` | 32 | — | _parse_send_target(L22) | 1 |
| `plugins/platforms/sms/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/sms/adapter.py` | 362 | SmsAdapter(L87-278) | _twiml_response(L52), _basic_auth(L57), _messages_endpoint(L63), _twilio_form(L68), _new_session(L77), check_sms_requirements(L81) (+3) | 8 |
| `plugins/platforms/sms/gateway_env.py` | 23 | — | _api_key(L7) | 2 |
| `plugins/platforms/teams/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/teams/adapter.py` | 890 | _AiohttpBridgeAdapter(L121-146), TeamsAdapter(L350-819) | _probe_teams_sdk_available(L37), _bf_token_request(L90), _is_allowed_https_host(L98), _is_botframework_attachment_url(L109), _validate_teams_service_url(L114), check_requirements(L149) (+11) | 16 |
| `plugins/platforms/teams/summary_writer.py` | 151 | TeamsSummaryWriter(L41-151) | _parse_bool(L20) | 3 |
| `plugins/platforms/telegram/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/telegram/adapter.py` | 6654 | _PollingLifecycleAbort(L387-388), _PollingStallError(L391-396), TelegramAdapter(L399-6520) | _redact_telegram_error_text(L32), _consume_abandoned_task(L48), _await_with_thread_deadline(L58), _iter_exception_graph(L82), _shutdown_abandoned_app(L97), _unauthorized(L155) (+10) | 84 |
| `plugins/platforms/telegram/adapter_hint.py` | 22 | — | — | 0 |
| `plugins/platforms/telegram/callback_answer.py` | 90 | — | is_stale_query_error(L33), answer_callback(L50), answer_or_note(L67), refuse_tap(L82) | 1 |
| `plugins/platforms/telegram/dashboard_card.py` | 25 | — | — | 0 |
| `plugins/platforms/telegram/dm_topic_callbacks.py` | 120 | DmPromptIndex(L33-82), TrackedCallbackQuery(L85-120) | _private_chat_key(L25) | 0 |
| `plugins/platforms/telegram/gateway_env.py` | 29 | — | _fallback_ips(L7) | 2 |
| `plugins/platforms/telegram/inline_picker.py` | 99 | — | collect_inline_catalog(L24), filter_catalog(L56), build_inline_results(L77) | 1 |
| `plugins/platforms/telegram/rich_code_regions.py` | 172 | — | _line_spans(L31), _widest_backtick_closer_after(L40), _block_regions(L51), _inline_regions(L93), rich_code_regions(L142), map_outside_code(L154) (+1) | 0 |
| `plugins/platforms/telegram/rich_markdown.py` | 298 | — | fence_opener(L66), closes_fence(L73), _container_markers(L80), _previous_line(L91), _fence_layout(L102), _fence_end(L124) (+5) | 0 |
| `plugins/platforms/telegram/rich_parts.py` | 481 | — | _starts_table(L41), _starts_details(L47), _fence_marker(L51), _split_blocks(L56), _greedy_lines(L112), _fit_fence(L137) (+15) | 5 |
| `plugins/platforms/telegram/standalone.py` | 491 | — | _sanitize_error_text(L38), _error(L44), _success(L48), _media_caption_split(L53), _telegram_retry_delay(L65), _send_telegram_message_with_retry(L80) (+17) | 15 |
| `plugins/platforms/telegram/telegram_addressing.py` | 127 | — | _entity_type(L23), _utf16_to_str_offsets(L27), _entity_handle(L38), _leading_handles(L47), leading_bot_handles(L79), _command_after_address(L87) (+2) | 1 |
| `plugins/platforms/telegram/telegram_album.py` | 252 | — | reply_lost(L28), _stale_topic(L37), _without_thread(L43), _local_path(L47), _send_one(L51), _uncertain(L63) (+5) | 5 |
| `plugins/platforms/telegram/telegram_audio_meta.py` | 161 | — | _coerce_duration_seconds(L16), _probe_voice_duration_seconds(L25), audio_player_fields(L59), _extract_cover_jpeg(L89), fit_thumbnail_jpeg(L94), _probe_video_geometry(L122) (+1) | 0 |
| `plugins/platforms/telegram/telegram_batching.py` | 108 | — | pad_inline_flags(L10), adopt_routing(L20), resolve_routing(L31), merge_batched_event(L53), command_first(L90), merged_text(L98) | 3 |
| `plugins/platforms/telegram/telegram_chunking.py` | 251 | — | separate_chunk_indicator_from_fence(L26), _code_span_end(L32), _mdv2_skip(L39), open_mdv2_entities(L55), _carry(L83), split_formatted_mdv2(L105) (+4) | 0 |
| `plugins/platforms/telegram/telegram_clarify_binding.py` | 69 | ClarifyPrompt(L26-39) | _ident(L20), tap_matches_prompt(L42), log_resolved(L63) | 0 |
| `plugins/platforms/telegram/telegram_clarify_multi.py` | 129 | — | pending_multi_entry(L19), multi_keyboard(L26), multi_prompt_extras(L37), handle_multi_token(L46), _toggle(L78), resolve_clarify_choice(L111) | 6 |
| `plugins/platforms/telegram/telegram_context.py` | 108 | — | mentions_other_participants(L16), _mention_entities(L24), _is_other_participant(L32), starts_with_other_participant_mention(L41), _quoted_reply(L49), group_reply_expected(L59) (+2) | 2 |
| `plugins/platforms/telegram/telegram_dice.py` | 28 | — | handle_dice_message(L12) | 1 |
| `plugins/platforms/telegram/telegram_dm_topic_send.py` | 43 | — | private_chat(L18), topic_gone(L25), dead_topic_may_reroute(L32), dead_topic_retry_kwargs(L38) | 0 |
| `plugins/platforms/telegram/telegram_draft_budget.py` | 39 | — | claim_ai_action(L23) | 1 |
| `plugins/platforms/telegram/telegram_entities.py` | 252 | — | _rich_inline(L27), _rich_lines(L52), rich_message_text(L83), _rich_addressing_entities(L102), addressing_sources(L109), addressing_text(L121) (+6) | 0 |
| `plugins/platforms/telegram/telegram_flood_cooldown.py` | 138 | TelegramFloodCooldownMixin(L113-138) | _bot_id(L33), _store_path(L39), _windows(L44), _schedule_persist(L72), land_persisted_state(L102) | 5 |
| `plugins/platforms/telegram/telegram_flood_window.py` | 177 | — | note_flood(L23), skipped_draft(L32), _after_window(L41), delete_outside_flood_window(L61), _defer(L68), delete_message(L78) (+3) | 4 |
| `plugins/platforms/telegram/telegram_group_observe.py` | 54 | — | apply_group_observe_attribution(L10), observed_media_note(L41), shared_sender_suffix(L48) | 1 |
| `plugins/platforms/telegram/telegram_held_inbound.py` | 292 | TelegramHeldInboundMixin(L34-292) | _insert_by_arrival(L20) | 3 |
| `plugins/platforms/telegram/telegram_ids.py` | 62 | — | normalize_telegram_chat_id(L15), looks_like_telegram_username(L25), parse_telegram_username_target(L30), parse_send_target(L42), parse_telegram_message_id(L51) | 1 |
| `plugins/platforms/telegram/telegram_ingress.py` | 79 | TelegramContactMixin(L33-58) | contact_text(L19), _drop_matching(L61), discard_session_media_buffers(L75) | 1 |
| `plugins/platforms/telegram/telegram_intake.py` | 18 | — | effective_update_message(L6) | 0 |
| `plugins/platforms/telegram/telegram_latex.py` | 114 | — | _outside_urls(L68), _map_prose_macros(L78), _replace_macros(L82), _inline_math(L86), normalize_latex_macros(L96), replace_macros_outside(L103) | 0 |
| `plugins/platforms/telegram/telegram_live_gates.py` | 30 | — | refresh_telegram_gates(L20), env_allowlist_decision(L24) | 1 |
| `plugins/platforms/telegram/telegram_live_location.py` | 64 | — | _meters_between(L24), _stamp(L31), is_redundant_live_refresh(L35) | 0 |
| `plugins/platforms/telegram/telegram_markdown.py` | 792 | _SpanEdges(L32-66), _StarPairing(L113-175), _Opener(L492-500), _UrlEmphasisScan(L503-663) | _line_begins_quote(L22), _bordering_quote_newline(L27), _resolve_emphasis(L69), _pair_emphasis(L77), _star_token(L98), _rule_of_three_refuses(L178) (+21) | 3 |
| `plugins/platforms/telegram/telegram_media_budget.py` | 40 | — | media_sources(L28), scaled_budgets(L33) | 1 |
| `plugins/platforms/telegram/telegram_media_fetch.py` | 158 | — | replied_voice_typed_text(L32), local_root(L42), local_bot_api_path(L48), is_retryable_fetch_error(L68), fetch_telegram_file(L78), cache_replied_media(L102) (+3) | 1 |
| `plugins/platforms/telegram/telegram_media_flood.py` | 254 | _KnownFloodWindow(L89-94), TelegramMediaFloodMixin(L97-254) | flood_wait_seconds(L43), _keep_private_copy(L57), _owned_private_copy(L73), _discard_finished_copy(L84) | 4 |
| `plugins/platforms/telegram/telegram_media_group.py` | 122 | — | add_item_note(L23), item_notes(L32), inline_item_text(L41), caption_text(L48), _in_flight(L58), tracking_album_item(L63) (+4) | 1 |
| `plugins/platforms/telegram/telegram_media_retry.py` | 73 | — | send_media_retrying(L32), request_may_have_delivered(L54), unconfirmed_media_result(L61) | 3 |
| `plugins/platforms/telegram/telegram_network.py` | 573 | TelegramFallbackTransport(L239-413) | _describe_transport_error(L27), _warn_walk_failed(L36), tcp_keepalive_socket_options(L52), _env_number(L85), ptb_request_kwargs(L93), getupdates_keepalive_connections(L107) (+16) | 5 |
| `plugins/platforms/telegram/telegram_outbound.py` | 91 | — | is_visually_empty(L22), resolve_notifications_mode(L27), notification_kwargs(L44), _standalone_adapter(L49), _metadata(L60), send_rich_standalone(L64) (+1) | 6 |
| `plugins/platforms/telegram/telegram_overflow_edit.py` | 86 | — | edit_overflow_split(L23) | 4 |
| `plugins/platforms/telegram/telegram_picker_labels.py` | 98 | — | shared_label_prefix(L19), _strip(L32), _with_suffix(L37), _room(L41), model_button_label(L45), _around_difference(L56) (+2) | 0 |
| `plugins/platforms/telegram/telegram_polling_probe.py` | 117 | TelegramPendingProbeMixin(L10-117) | — | 1 |
| `plugins/platforms/telegram/telegram_pool.py` | 166 | _LeasedStream(L88-102), PoolGeneration(L105-166) | _spawn(L42), _nofile_soft_limit(L48), fd_bounded_limits(L57), _close_unowned_connections(L73) | 0 |
| `plugins/platforms/telegram/telegram_replacement.py` | 60 | TelegramReplacementMixin(L14-60) | — | 1 |
| `plugins/platforms/telegram/telegram_resolved_prompt.py` | 34 | — | edit_keeping_prompt(L18) | 0 |
| `plugins/platforms/telegram/telegram_send_errors.py` | 139 | — | same_request_backoff(L28), send_error_kind(L33), may_have_delivered(L56), maybe_delivered_result(L62), rich_failure_result(L74), idless_send_result(L84) (+3) | 3 |
| `plugins/platforms/telegram/telegram_send_path_recovery.py` | 81 | TelegramSendPathRecoveryMixin(L21-32) | mark_send_path_recovered(L35), _schedule_recovery_sweep(L53) | 0 |
| `plugins/platforms/telegram/telegram_split.py` | 97 | — | split_reply_anchor(L19), reply_message_count(L30), send_reply_document(L46), quotable_text(L74), _strip_mdv2(L89) | 3 |
| `plugins/platforms/telegram/telegram_status.py` | 41 | — | send_or_update_status(L12) | 2 |
| `plugins/platforms/telegram/telegram_status_indicator.py` | 117 | — | _state_path(L25), _bot_key(L30), _captures(L34), _write_captures(L39), _status_text(L44), _is_ours(L48) (+3) | 2 |
| `plugins/platforms/telegram/telegram_text_photo_pairing.py` | 131 | — | _claims(L32), is_image_document(L40), _carries_media(L46), claim_pending_text(L52), with_comment(L72), absorb_claimed_text(L80) (+2) | 4 |
| `plugins/platforms/telegram/telegram_topic_routing.py` | 220 | TelegramTopicRoutingMixin(L23-220) | — | 2 |
| `plugins/platforms/telegram/telegram_topic_transfer.py` | 81 | — | apply_root_dm_topic_transfer(L24), apply_topic_recovery_with_inputs(L60), apply_topic_prompt_inputs(L74) | 3 |
| `plugins/platforms/telegram/telegram_typing_gate.py` | 52 | — | _typing_in_cooldown(L22), typing_may_fire(L34) | 2 |
| `plugins/platforms/telegram/telegram_vault_code.py` | 195 | _CodeReply(L27-33), _DropPendingCodeUpdates(L36-47), TelegramVaultCodeMixin(L64-195) | _t(L56) | 2 |
| `plugins/platforms/telegram/telegram_voice_mention.py` | 58 | — | admit_media(L23), cache_inbound_voice(L51) | 4 |
| `plugins/platforms/telegram/update_admission.py` | 385 | _Claim(L109-116), _ErrorCallback(L119-140), PerChatUpdateProcessor(L155-219), TelegramApplication(L234-385) | _receipt_path(L38), _load_receipts(L42), _field_names(L68), _record_receipt(L81), _flush_receipts(L91), _topic_lane(L143) (+1) | 4 |
| `plugins/platforms/whatsapp/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/whatsapp/adapter.py` | 1805 | WhatsAppAdapter(L642-1593) | _wenv(L28), _listener_pids_on_port(L40), _safe_ints(L60), _session_dir(L70), _windows_listener_pids(L77), _port_listener_pids(L85) (+38) | 26 |
| `plugins/platforms/whatsapp/bridge_ownership.py` | 108 | — | port_is_free(L13), _read_port_record(L37), _sibling_claims(L44), secondary_bridge_port(L55), standalone_bridge_port(L75), check_secondary_ownership(L94) | 2 |
| `plugins/platforms/whatsapp/gateway_env.py` | 31 | — | _enabled_flag(L8) | 3 |
| `plugins/platforms/whatsapp_cloud/__init__.py` | 3 | — | — | 1 |
| `plugins/platforms/whatsapp_cloud/adapter.py` | 1172 | WhatsAppCloudAdapter(L169-1114) | _interactive_inner(L112), _read_limited_request_body(L127), _ext_for_mime(L138), _cloud_allow_all_opted_in(L143), _reply_to_from(L147), _optional_module(L151) (+4) | 18 |
| `plugins/platforms/whatsapp_cloud/gateway_env.py` | 28 | — | — | 2 |
| `plugins/platforms/whatsapp_cloud/setup_wizard.py` | 379 | — | _rules_validator(L20), _numeric_id_validator(L34), _not_meta_token_reason(L74), _prompt(L91), _prompt_validated(L105), _header(L134) (+7) | 2 |
| `plugins/plugin_loader.py` | 395 | PluginChoice(L139-162), NoopPluginContext(L348-354) | _waits_for(L35), _load_would_deadlock(L43), bounded_load_wait(L58), _module_load_lock(L68), register_synthetic_package(L73), user_plugins_dir(L82) (+18) | 6 |
| `plugins/plugin_storage.py` | 47 | — | _validate_name(L21), plugin_data_dir(L27), plugin_db(L37) | 2 |
| `plugins/plugin_utils.py` | 64 | SingletonSlot(L19-51) | lazy_singleton(L54) | 0 |
| `plugins/security-guidance/__init__.py` | 133 | — | _env_flag(L36), _compile_rules(L40), _rule_matches(L59), _scan_content(L72), _scan_args(L80), _format_warning_block(L90) (+3) | 1 |
| `plugins/security-guidance/patterns.py` | 204 | — | _rule(L135) | 0 |
| `plugins/video_gen/deepinfra/__init__.py` | 51 | DeepInfraVideoGenProvider(L19-46) | register(L49) | 2 |
| `plugins/video_gen/fal/__init__.py` | 445 | FALVideoGenProvider(L345-440) | _family(L27), _clamp_duration(L131), _modalities(L147), _normalize_family_key(L151), _resolve_family(L167), _build_payload(L186) (+9) | 5 |
| `plugins/video_gen/openrouter/__init__.py` | 354 | OpenRouterVideoGenProvider(L151-349) | _price_label(L44), _ratio(L65), _nearest(L73), _is_generative(L97), _entry_capabilities(L103), _image_part(L116) (+3) | 3 |
| `plugins/video_gen/xai/__init__.py` | 444 | XAIVideoGenProvider(L146-186) | _storage_notice(L63), _resolve_xai_credentials(L72), _xai_headers(L87), _xai_error(L93), _media_ref_to_xai_url(L97), _image_ref_to_xai_input(L115) (+19) | 7 |
| `plugins/web/__init__.py` | 3 | — | — | 0 |
| `plugins/web/_common.py` | 317 | BaseWebSearchProvider(L279-305) | provider_env(L22), use_keyless(L28), _interrupted(L33), search_ok(L39), search_fail(L43), web_hit(L47) (+25) | 5 |
| `plugins/web/brave_free/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/brave_free/provider.py` | 48 | BraveFreeWebSearchProvider(L20-48) | — | 1 |
| `plugins/web/ddgs/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/ddgs/_search_worker.py` | 73 | — | _hold_gil(L17), _hang(L32), _write_envelope(L40), _fail(L45), main(L50) | 1 |
| `plugins/web/ddgs/provider.py` | 231 | _SearchInterrupted(L34-35), DDGSWebSearchProvider(L184-231) | _run_ddgs_search(L38), _plugins_path_entry(L55), _terminate_and_reap(L67), _spawn_worker(L92), _parse_envelope(L123), _run_ddgs_search_bounded(L142) | 4 |
| `plugins/web/exa/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/exa/provider.py` | 79 | ExaWebSearchProvider(L37-79) | _get_exa_client(L22), _crawl_status(L32) | 1 |
| `plugins/web/firecrawl/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/firecrawl/provider.py` | 389 | _FirecrawlProxy(L47-59), _KeylessFirecrawlClient(L112-134), FirecrawlWebSearchProvider(L339-389) | _load_firecrawl_cls(L30), _wt(L65), _env(L71), _get_direct_firecrawl_config(L76), _is_explicit_firecrawl_selection(L89), _use_keyless_ring(L94) (+14) | 10 |
| `plugins/web/keenable/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/keenable/provider.py` | 94 | KeenableWebSearchProvider(L32-94) | _keenable_headers(L24) | 2 |
| `plugins/web/keyless_mcp.py` | 452 | KeylessMCPError(L35-36) | _is_rate_limitish(L48), _is_search_failover_eligible(L65), _fail_msg(L75), _search(L81), _per_url(L92), keyless_enabled(L104) (+22) | 5 |
| `plugins/web/openai_native/__init__.py` | 9 | — | register(L8) | 1 |
| `plugins/web/openai_native/provider.py` | 88 | OpenAINativeWebSearchProvider(L64-88) | _dget(L31), has_codex_credentials(L35) | 2 |
| `plugins/web/parallel/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/parallel/provider.py` | 90 | ParallelWebSearchProvider(L47-90) | _client(L24), _get_sync_client(L34), _get_async_client(L38), _resolve_search_mode(L42) | 1 |
| `plugins/web/perplexity/__init__.py` | 15 | — | register(L13) | 1 |
| `plugins/web/perplexity/provider.py` | 290 | PerplexityWebSearchProvider(L177-290) | _headers(L56), _missing_key_error(L72), _managed_gateway(L76), _perplexity_request(L86), _normalize_search_results(L123), _normalize_snippets(L138) (+1) | 7 |
| `plugins/web/searxng/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/searxng/provider.py` | 45 | SearXNGWebSearchProvider(L17-45) | — | 1 |
| `plugins/web/tavily/__init__.py` | 7 | — | register(L6) | 1 |
| `plugins/web/tavily/provider.py` | 124 | TavilyWebSearchProvider(L89-124) | _tavily_headers(L28), _tavily_request(L37), _normalize_tavily_search_results(L53), _normalize_tavily_documents(L60), _failed_document(L71), _missing_key_error(L75) (+1) | 1 |
| `plugins/web/xai/__init__.py` | 13 | — | register(L8) | 2 |
| `plugins/web/xai/provider.py` | 261 | XAIWebSearchProvider(L53-261) | _load_xai_web_config(L29), _coerce_domain_list(L42), _coerce(L46) | 5 |
| `plugins/web/xai/x_search.py` | 338 | — | _load_x_search_config(L37), _get_x_search_reasoning_effort(L45), _get_x_search_int(L54), _resolve_xai_bearer(L61), check_x_search_requirements(L82), _normalize_handles(L87) (+11) | 4 |

## Package: `tools` (267 files, 82,280 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `tools/__init__.py` | 12 | — | check_file_requirements(L6) | 1 |
| `tools/annotate_preview_tool.py` | 98 | — | annotate_preview_tool(L21) | 2 |
| `tools/ansi_strip.py` | 34 | — | — | 2 |
| `tools/approval.py` | 34 | — | — | 2 |
| `tools/approval_context.py` | 34 | — | — | 2 |
| `tools/approval_notify_lease.py` | 34 | — | — | 2 |
| `tools/approval_wrappers.py` | 34 | — | — | 2 |
| `tools/approval_yolo.py` | 34 | — | — | 2 |
| `tools/arg_coercion.py` | 240 | — | coerce_tool_args(L21), _schema_accepts_kind(L90), _normalize_json_strings_for_schema(L113), _coerce_value(L173), _schema_allows_null(L187), _coerce_json(L201) (+2) | 2 |
| `tools/arg_validation.py` | 153 | — | _closed_parameters(L26), _served_parameters(L38), _missing_and_unknown(L51), _with_choices(L60), _closed_schema_refusal(L67), check_tool_args(L100) (+2) | 1 |
| `tools/binary_extensions.py` | 86 | — | _lower_suffix(L45), _strip_sidecar_marker(L51), _has_extension_in(L62), is_sqlite_sidecar(L70), has_binary_extension(L77), has_opaque_document_extension(L81) (+1) | 0 |
| `tools/bot_delivery_status.py` | 34 | — | — | 2 |
| `tools/bot_desktop/__init__.py` | 34 | — | — | 2 |
| `tools/bot_desktop/browser.py` | 34 | — | — | 2 |
| `tools/bot_desktop/idle_watch.py` | 34 | — | — | 2 |
| `tools/bot_desktop/install.py` | 34 | — | — | 2 |
| `tools/bot_desktop/lease.py` | 34 | — | — | 2 |
| `tools/bot_desktop/placement.py` | 34 | — | — | 2 |
| `tools/bot_desktop/resources.py` | 34 | — | — | 2 |
| `tools/bot_desktop/rfb_filter.py` | 34 | — | — | 2 |
| `tools/bot_desktop/runtime.py` | 34 | — | — | 2 |
| `tools/bot_desktop/sandbox_host.py` | 34 | — | — | 2 |
| `tools/bot_desktop/thumbnail.py` | 34 | — | — | 2 |
| `tools/bot_failure_reasons.py` | 34 | — | — | 2 |
| `tools/bot_live_delivery.py` | 34 | — | — | 2 |
| `tools/bot_mode_dm.py` | 34 | — | — | 2 |
| `tools/bot_mode_dm_chain.py` | 34 | — | — | 2 |
| `tools/bot_mode_dm_coordination.py` | 34 | — | — | 2 |
| `tools/bot_mode_dm_outcome.py` | 34 | — | — | 2 |
| `tools/bot_mode_probe.py` | 34 | — | — | 2 |
| `tools/bot_relay.py` | 34 | — | — | 2 |
| `tools/browser_cdp_tool.py` | 519 | — | _redact_cdp_output(L51), _run_async(L115), _resolve_cdp_endpoint(L129), _blocked(L135), _expression_private_target(L139), _navigate_private_target(L144) (+10) | 9 |
| `tools/browser_dialog_tool.py` | 105 | — | browser_dialog(L67), _browser_dialog_check(L90) | 3 |
| `tools/browser_harness_dirs.py` | 195 | — | daemon_identity(L32), daemon_env(L37), socket_dir_budget(L45), fits_socket_budget(L55), harness_pid_file(L61), harness_current_target(L72) (+6) | 1 |
| `tools/browser_session.py` | 34 | — | — | 2 |
| `tools/browser_session_cloud.py` | 34 | — | — | 2 |
| `tools/browser_supervisor.py` | 34 | — | — | 2 |
| `tools/browser_supervisor_capture.py` | 34 | — | — | 2 |
| `tools/browser_tool.py` | 11 | — | warm_agent_browser_npx_cache(L9) | 0 |
| `tools/browser_tool_install.py` | 10 | — | warm_agent_browser_npx_cache(L8) | 0 |
| `tools/browser_url_policy.py` | 202 | — | _err(L54), _private_ip(L58), url_is_private(L69), hybrid_routes_locally(L94), _secret_url_error(L108), _url_policy_error(L117) (+6) | 5 |
| `tools/browser_use_cli.py` | 1055 | _CodeUrlVerdict(L150-154) | _quiet(L108), _lazy_call(L118), _real_profile_consented(L124), _set_cdp_env(L128), _has_cdp_env(L133), _export_session_cdp(L137) (+42) | 23 |
| `tools/browser_use_shot.py` | 167 | — | _default_shot_path(L28), _bring_to_front_if_hidden(L36), _write_shot(L49), make_capture_screenshot(L60), make_new_tab(L95), _is_harness_helper(L110) (+4) | 0 |
| `tools/browser_vault_context.py` | 71 | — | plugin_errors_as_refusal(L16), saved_origins(L30), snapshot_refusal(L35), write_backend_code(L51) | 2 |
| `tools/browser_vault_preview.py` | 116 | _PreviewPage(L48-65) | _unavailable(L35), _request(L39), active_page(L71), run_preview_vault(L76), _redact(L94), redact_preview_result(L108) | 2 |
| `tools/browser_vault_tool.py` | 1381 | _Pin(L91-96), _CheckedPage(L147-154) | _check_vault_available(L53), _page_backend(L120), _page_eval(L129), _holds_checked_session(L157), _stamps_removed(L167), _pinned_page_session(L185) (+34) | 15 |
| `tools/calls.py` | 400 | — | suppress_post_tool_call_hook(L32), _tool_result_observer_fields(L57), _emit_post_tool_call_hook(L75), _execute_code_tool_names(L102), _dispatch_bridge_tool(L116), _apply_request_middleware(L168) (+6) | 19 |
| `tools/checkpoint_manager.py` | 34 | — | — | 2 |
| `tools/clarify_gateway.py` | 34 | — | — | 2 |
| `tools/clarify_tool.py` | 225 | — | mark_recommended(L19), strip_recommended(L28), _clean_answer(L36), _normalize_questions(L50), _response_status(L87), _result(L95) (+2) | 3 |
| `tools/close_terminal_tool.py` | 53 | — | close_terminal_tool(L12) | 2 |
| `tools/code_execution_env.py` | 320 | — | is_secret_env_name(L35), _scrub_child_env(L59), _build_child_env(L124), _cache_probe_result(L213), _probe_python(L220), _is_usable_python(L234) (+4) | 12 |
| `tools/code_execution_lifecycle.py` | 157 | — | _statement_bindings(L71), _node_may_reach_process(L84), _stmt_may_reach_process(L99), _is_inert_python(L116), lifecycle_guard_rejection(L132) | 1 |
| `tools/code_execution_rpc.py` | 261 | — | _default_dispatch(L28), _private_dirs_cmd(L39), _execute_checked(L50), _remote_write(L62), _rpc_token_ok(L85), _handle_rpc_request(L93) (+4) | 4 |
| `tools/code_execution_tool.py` | 953 | — | _truncate_stdout_text(L53), _spill_full_stdout(L81), check_sandbox_requirements(L111), _missing_hermes_tools_import_hint(L151), _sandbox_failure_hint(L183), generate_hermes_tools_module(L199) (+20) | 23 |
| `tools/code_kernel.py` | 1084 | CellAuthority(L262-327), _BoundedBuffer(L330-345), SessionKernel(L368-418), KernelRegistry(L421-445) | _kill_process_group(L348), _lifecycle_limits(L459), _resolve_owner(L473), shutdown_all_kernels(L504), session_close_owner(L509), shutdown_kernels_for_owner(L521) (+21) | 16 |
| `tools/code_kernel_remote.py` | 470 | RemoteKernel(L110-176) | _sh(L103), _kernel_key(L179), shutdown_all_remote_kernels(L190), shutdown_remote_kernels_for_owner(L194), shutdown_remote_kernels_where(L204), _reap_unlocked(L209) (+6) | 7 |
| `tools/computer_use/__init__.py` | 12 | — | — | 0 |
| `tools/computer_use/backend.py` | 169 | UIElement(L17-31), CaptureResult(L35-57), ActionResult(L61-84), ComputerUseBackend(L87-147), ComputerUseProvider(L150-169) | — | 1 |
| `tools/computer_use/cua_backend.py` | 438 | CuaDriverBackend(L255-438) | _computer_use_cfg(L38), _cua_no_overlay(L45), _cua_telemetry_disabled(L68), _cua_configured_permission_mode(L72), _cua_configured_ax_max_elements(L85), _manifest_is_mode_independent(L101) (+11) | 15 |
| `tools/computer_use/cua_backend_capture.py` | 418 | _CaptureMixin(L123-418) | _linux_x11_active_window_id(L47), _is_cua_driver_self_window(L58), _select_capture_target(L64), _sorted_windows(L91), _tree_and_title(L95), _gws_is_empty(L103) (+2) | 4 |
| `tools/computer_use/cua_backend_daemon.py` | 220 | _EmbeddedCuaDaemon(L94-220) | _cb(L30), _resolve_cua_driver_app_path(L35), _validate_cua_driver_app_signature(L43), _embedded_daemon_spawn_command(L70), _wait_or_kill(L81) | 4 |
| `tools/computer_use/cua_backend_driver.py` | 180 | — | _cb(L32), _driver_json(L37), _json_object(L44), _valid_mcp_args(L52), _has_path_separator(L57), _wsl_windows_path_to_posix(L60) (+9) | 3 |
| `tools/computer_use/cua_backend_input.py` | 171 | _InputMixin(L24-171) | _refuse(L20) | 2 |
| `tools/computer_use/cua_backend_parse.py` | 272 | — | _mcp_field(L33), _action_result_from(L40), _z_index_uninformative(L67), _parse_xprop_net_active_window(L71), _is_real_app_window(L78), _parse_elements_from_tree(L83) (+13) | 2 |
| `tools/computer_use/cua_backend_session.py` | 534 | _AsyncBridge(L24-67), _CuaDriverSession(L170-534) | _outcome_unknown(L82), _tool_field(L88), _cli_run_json(L95), _cli_result(L128), _logical_error_text(L149), _is_ended_session_result(L161) | 6 |
| `tools/computer_use/doctor.py` | 474 | HealthReportUnavailable(L42-43) | _run_cli(L45), _cli_text(L50), _combined_output(L57), _first_line(L60), _read_cli_version(L63), _cli_driver_version(L68) (+29) | 4 |
| `tools/computer_use/permissions.py` | 140 | — | stale_tcc_grant_hint(L25), _child_env(L39), _run(L51), _json_out(L55), _doctor(L60), _mac_permissions(L71) (+2) | 4 |
| `tools/computer_use/schema.py` | 208 | — | — | 0 |
| `tools/computer_use/tool.py` | 934 | — | set_approval_callback(L37), _canon_key_combo(L56), _reject_unsafe(L60), _input_target_mismatch(L73), _screenshot_dedup_check(L104), _reset_screenshot_dedup(L117) (+49) | 14 |
| `tools/computer_use_tool.py` | 24 | — | — | 3 |
| `tools/connectors/__init__.py` | 43 | — | __getattr__(L32), __dir__(L42) | 0 |
| `tools/connectors/account.py` | 94 | AccountOperationStart(L19-23) | _matching_open_operation(L26), find_or_start_operation(L37), _run(L72), wait_for_prepare(L93) | 4 |
| `tools/connectors/catalog.py` | 429 | HostInstaller(L77-142), _Work(L151-154), _Runner(L157-310) | _flag(L39), _first_sentence(L43), _display(L49), target_scope(L55), _named_home(L70), _upstream_of(L145) (+8) | 16 |
| `tools/connectors/catalog_tool.py` | 185 | — | _check_args(L76), manage_catalog(L102), install(L124), search(L148), _plugin_rows(L161), _skill_rows(L176) | 11 |
| `tools/connectors/contract.py` | 74 | TargetState(L12-20), Actor(L23-26), SettleReason(L29-33) | resolves(L46), allowed(L73) | 0 |
| `tools/connectors/data_use.py` | 30 | — | collect_data_use(L17), record_data_use(L26) | 0 |
| `tools/connectors/dispatch.py` | 70 | — | dispatch_connector_call(L11), dispatch_connector_batch(L24) | 8 |
| `tools/connectors/display.py` | 65 | DisplayOperation(L22-27) | apply_answer(L30), connected_slugs(L39), _result(L44), _unchanged(L53), run_display(L57) | 3 |
| `tools/connectors/gateway/__init__.py` | 33 | — | — | 0 |
| `tools/connectors/gateway/bridge.py` | 252 | ConnectorLeg(L36-39) | _leg_failure(L45), _default_client_factory(L55), connector_search_hits(L64), connector_describe(L85), run_remote(L135), _execute_with_files(L231) | 7 |
| `tools/connectors/gateway/client.py` | 561 | _Reply(L55-61), Transport(L64-74), StorageTransport(L77-89), ConnectorClient(L112-452) | _default_transport(L92), _default_endpoint_resolver(L96), _default_header_provider(L106), return_to_args(L455), _route_key(L468), _result_dict(L476) (+5) | 6 |
| `tools/connectors/gateway/config.py` | 169 | ConnectorConfig(L30-41) | _coerce_bool(L44), load_config(L56), managed_tools_rolled_out(L70), connectors_available(L84), guest_identity_pending(L113), guest_setup_failure(L128) (+3) | 6 |
| `tools/connectors/gateway/errors.py` | 177 | ToolGatewayError(L23-39), GatewayAuthError(L42-43), GatewayUnavailable(L46-47), IdempotencyConflict(L50-51), RateLimited(L54-59) | parse_gateway_error(L62), render_connection_required(L138), _default_message(L173) | 1 |
| `tools/connectors/gateway/files.py` | 325 | _Staged(L53-54), FileInputError(L57-70) | model_parameters(L78), _as_model_schema(L87), _file_paths(L98), _known_file_inputs(L118), stage_inputs(L142), _has_text(L157) (+12) | 9 |
| `tools/connectors/gateway/merge.py` | 226 | PlannedCall(L30-36), Partition(L40-45) | partition_calls(L48), render_remote_entry(L85), _with_account(L132), splice_remote_results(L138), fill_remote_failure(L160), assemble_results(L172) (+3) | 3 |
| `tools/connectors/gateway/names.py` | 61 | ConnectorName(L28-32) | is_connector_name(L35), parse_connector_name(L40), format_connector_name(L53), vendor_slug_candidates(L59) | 0 |
| `tools/connectors/gateway/wire.py` | 336 | _Wire(L72-74), ConnectorSearchQuery(L77-79), ConnectorSearchRequest(L82-83), ConnectorToolSchema(L86-90), ConnectorSearchResult(L93-103), ConnectorConnectionStatus(L106-109) (+26) | execute_error_family(L64) | 0 |
| `tools/connectors/live.py` | 88 | OperationAlreadyOpen(L21-24) | _profile_key(L31), _key(L37), open(L41), current(L53), get(L59), get_by_op_id(L65) (+2) | 2 |
| `tools/connectors/managed.py` | 454 | — | managed_client(L54), managed_kind(L67), _note_connected(L80), _status_by_slug(L90), mint(L96), _status_for(L152) (+15) | 12 |
| `tools/connectors/mcp.py` | 524 | _McpBackend(L74-97), _Work(L110-113), _Runner(L116-183) | _configured_names(L46), validate_mcp_names(L50), _default_backend(L100), _late_key(L186), adopt_late_connections(L200), open_runner(L239) (+16) | 18 |
| `tools/connectors/mcp_launch.py` | 296 | — | _is_secret_name(L81), _mask_arg(L87), _mask_assignment(L108), _is_interpreter(L118), _effective_is_interpreter(L122), _mask_flag_values(L133) (+12) | 3 |
| `tools/connectors/mcp_oauth.py` | 362 | AttemptCanceled(L88-89), OAuthAttempt(L292-307) | probe_with_rollback(L24), cancel_attempt(L101), _commit(L112), _reuse_saved_authorization(L127), run_worker(L153), _validate_client_redirect_uri(L210) (+6) | 8 |
| `tools/connectors/operation.py` | 290 | IllegalTransition(L22-23), Target(L27-82), ConnectionOperation(L86-285), DetachedOperation(L288-290) | — | 3 |
| `tools/connectors/portal/__init__.py` | 1 | — | — | 0 |
| `tools/connectors/portal/client.py` | 219 | Transport(L34-43), NotModified(L47-48), PortalConnectorClient(L69-202) | validate_slug(L51), _default_transport(L56), _default_endpoint_resolver(L60), _default_header_provider(L64), _route_key(L205), _safe_json(L215) | 7 |
| `tools/connectors/portal/errors.py` | 15 | InvalidConnectorSlug(L6-7), PortalConnectorUnavailable(L10-11), PortalToolsUnavailable(L14-15) | — | 1 |
| `tools/connectors/portal/policy.py` | 57 | InvalidMemberPolicy(L13-14) | _layer(L25), _slug(L31), _validated_tools(L39), compose_connector_write(L45), compose_tools_write(L52) | 4 |
| `tools/connectors/portal/tools_cache.py` | 148 | ToolsClient(L21-26), ToolsRead(L33-40) | _member_key(L43), _cache_path(L60), _cached(L65), _store(L82), read_tools(L97) | 6 |
| `tools/connectors/portal/wire.py` | 138 | _PortalWire(L8-9), ConnectorTool(L12-32), ConnectorToolsListing(L35-39), ConnectorCatalogRow(L42-47), ConnectorCatalogResponse(L50-51), PolicyTags(L54-56) (+13) | — | 0 |
| `tools/connectors/run.py` | 196 | Kind(L35-43) | reissue(L46), apply_answer(L74), respond(L85), run_operation(L95), open_and_drive(L116), drive_operation(L143) (+2) | 7 |
| `tools/connectors/search.py` | 129 | — | connections_in_scope(L14), connectors_unavailable(L18), _connector_entry(L41), connector_entries_by_group(L53), remote_schemas_for(L106) | 5 |
| `tools/connectors/targets.py` | 152 | HostedTarget(L22-28) | _bad_alias(L31), normalize_targets(L37), validate_action(L84), _validate_accounts(L115), hosted_names(L134), misrouted_to_mcp_error(L148) | 2 |
| `tools/connectors/tool.py` | 173 | — | manage_connections(L17) | 6 |
| `tools/connectors/turn.py` | 48 | — | connection_surface(L25), agent_connection_surface(L29), side_agent_tool_drops(L38), scoped_connection_surface(L43) | 0 |
| `tools/context.py` | 530 | HostedToolRefused(L231-233), CallIds(L519-530) | set_interrupt(L98), is_interrupted(L118), is_thread_interrupted(L122), request_yield(L135), consume_yield(L144), run_if_not_interrupted(L155) (+21) | 7 |
| `tools/credential_files.py` | 34 | — | — | 2 |
| `tools/cronjob_tools.py` | 1300 | — | _dumps(L71), _notify_provider_jobs_changed_safe(L75), _relay_fronted_delivery_platforms(L88), _api_server_base_url(L105), _forward_relay_fronted_run(L127), _primary_routed_delivery_platforms(L163) (+34) | 25 |
| `tools/daemon_pool.py` | 34 | — | — | 2 |
| `tools/debug_helpers.py` | 56 | DebugSession(L20-56) | _now(L16) | 1 |
| `tools/deferral.py` | 1019 | ToolSearchConfig(L347-389), AssemblyResult(L635-644) | _schema_for_local_validation(L50), _schema_has_external_ref(L75), _schema_value_at(L92), _handler_applies_the_limit(L104), _validation_path(L119), _validation_error(L130) (+37) | 12 |
| `tools/delegate_task_tool.py` | 287 | — | check_delegate_requirements(L13), _build_top_level_description(L20), _build_dynamic_schema_overrides(L88), _p(L119), oneshot_delegate_function(L212), session_joins_delegation(L230) (+3) | 6 |
| `tools/delegate_tool_tasks.py` | 162 | — | _recover_tasks_from_json_string(L21), _validate_batch_tasks(L36), _normalize_task_list(L67), _coerce_task_schemas(L107), _normalize_task_images(L127), _coerce_task_images(L149) | 1 |
| `tools/desktop_ui.py` | 84 | — | set_emitter(L32), user_enabled(L38), emit(L54), emit_or_error(L68), passthrough_json(L79) | 3 |
| `tools/discord_tool.py` | 662 | DiscordAPIError(L52-56) | _validate_snowflake(L44), _read_limited_response_body(L59), _get_bot_token(L66), _discord_request(L71), _channel_type_name(L105), _capability_disk_cache_path(L127) (+29) | 4 |
| `tools/drive_preview_tool.py` | 154 | — | drive_preview_tool(L25) | 3 |
| `tools/env_passthrough.py` | 34 | — | — | 2 |
| `tools/environments/__init__.py` | 34 | — | — | 2 |
| `tools/environments/base.py` | 34 | — | — | 2 |
| `tools/environments/local.py` | 34 | — | — | 2 |
| `tools/environments/sudo_password_note.py` | 34 | — | — | 2 |
| `tools/escape_drift_autocorrect.py` | 154 | AmbiguousEscapeDriftError(L22-23) | _halve_backslash_runs(L26), _all_backslash_runs_even(L31), maybe_correct_backslash_doubling(L35), _strip_spurious_quote_escapes(L63), _quote_escapes_all_spurious(L68), maybe_correct_quote_escaping(L87) (+1) | 0 |
| `tools/fal_common.py` | 275 | _ManagedFalSyncClient(L212-275) | wait_fal_queue_result(L47), import_fal_client(L55), direct_fal_client(L83), _normalize_fal_queue_url_format(L105), _extract_http_status(L112), _managed_fal_billing_error(L123) (+4) | 4 |
| `tools/file_operations.py` | 1732 | FileOperations(L98-135), _TooLarge(L162-163), ShellFileOperations(L216-1732) | identify_binary_bytes(L73), describe_binary_file(L85), _new_sentinel(L166), _split_segments(L174), _json_nonstandard_constant(L182), _refuse_introduced_json_constant(L200) | 11 |
| `tools/file_operations_common.py` | 435 | ReadResult(L17-43), WriteResult(L47-63), PatchResult(L67-101), SearchMatch(L105-110), SearchResult(L114-176), LintResult(L180-193) (+1) | count_conflict_blocks(L219), _strip_terminal_fence_leaks(L227), filename_match_key(L245), _detect_line_ending(L255), _normalize_line_endings(L268), _strip_bom(L286) (+12) | 1 |
| `tools/file_operations_lint.py` | 416 | LintMixin(L140-369) | _looks_like_linter_unusable(L62), _lint_json_inproc(L71), _lint_yaml_inproc(L82), _lint_toml_inproc(L101), _lint_python_inproc(L110), _format_lsp_block(L372) (+2) | 13 |
| `tools/file_operations_native.py` | 108 | _NotRegular(L35-36) | _open_regular(L22), probe(L39), atomic_write(L53), sha256_of(L93) | 0 |
| `tools/file_operations_search.py` | 1490 | SearchMixin(L536-1490) | _macos_protected_search_exclusions(L27), _normalized_filename_search_root(L61), _filename_search_root_keys(L79), _acquire_filename_search_roots(L87), _release_filename_search_roots(L101), _search_stdout_and_limit(L115) (+23) | 7 |
| `tools/file_state.py` | 264 | FileStateRegistry(L69-220) | _disabled(L30), guard_disabled(L35), _mtime_or_none(L41), _fmt_ts(L51), _evict_oldest(L56), get_registry(L226) (+6) | 1 |
| `tools/file_tools.py` | 1512 | — | _get_max_read_chars(L58), _truncate_to_char_budget(L71), _apply_char_budget(L101), _file_ops_uses_host_paths(L125), _rewrite_v4a_patch_paths_for_host(L143), _is_blocked_device(L177) (+31) | 25 |
| `tools/file_tools_paths.py` | 34 | — | — | 2 |
| `tools/file_tools_read_tracking.py` | 516 | _PerAgentTracker(L36-63) | _task_data(L85), _record_patch_failure(L97), _reset_patch_failures(L108), _cap_read_tracker_data(L118), _resolved_or_none(L136), _pop_not_found(L143) (+23) | 5 |
| `tools/file_tools_write_guards.py` | 666 | — | _get_hermes_config_resolved(L41), _get_real_hermes_home(L54), _hermes_exempt_homes(L68), _resolved_or_raw(L93), _writes_host_filesystem(L101), _same_existing_file(L109) (+16) | 16 |
| `tools/focus_pane_tool.py` | 47 | — | focus_pane_tool(L14) | 2 |
| `tools/fuzzy_match.py` | 856 | — | _unicode_normalize(L37), _calculate_line_positions(L46), _window_spans(L54), _match_transformed_lines(L62), _strip_boundary(L72), _build_orig_to_norm_map(L81) (+39) | 2 |
| `tools/hosted_tool_policy.py` | 34 | — | — | 2 |
| `tools/human_input_hooks.py` | 34 | — | — | 2 |
| `tools/image_generation_catalog.py` | 423 | — | _model(L18) | 0 |
| `tools/image_generation_managed.py` | 102 | — | managed_backend_for_model(L40), managed_route(L53), _plugin_rows(L68), managed_image_catalog(L79) | 4 |
| `tools/image_generation_tool.py` | 1069 | ImageGenerationInterrupted(L93-94) | _load_fal_client(L22), _resolve_managed_fal_gateway(L56), _get_managed_fal_client(L79), _wait_fal_result(L97), _submit_fal_request(L123), _read_image_gen_key(L158) (+36) | 17 |
| `tools/image_source.py` | 401 | ImageResolutionError(L32-35), UnsupportedScheme(L38-38), SourceUnsafe(L39-39), SourceTooLarge(L40-40), SourceNotFound(L41-41), NotAnImage(L42-42) (+2) | resolve_image_source(L61), _read_host_bytes_bounded(L103), _guard_credential_read(L124), _resolve_data_url(L142), _http_block_reason(L157), _download_to_bytes(L169) (+11) | 13 |
| `tools/interpreter_shutdown.py` | 34 | — | — | 2 |
| `tools/kanban_tools.py` | 1339 | _Reject(L115-119) | _profile_has_kanban_toolset(L36), _delegation_ctx(L63), _is_delegated_child_context(L72), _is_dispatcher_owned_worker(L76), _visible(L82), _check_kanban_mode(L93) (+55) | 20 |
| `tools/kanban_tools_schemas.py` | 556 | — | _prop(L28), _board_schema_prop(L32), _schema(L37) | 1 |
| `tools/kanban_toolset_context.py` | 28 | — | kanban_toolset_requested(L16), scoped_kanban_toolset_selection(L22) | 0 |
| `tools/lazy_deps.py` | 20 | — | ensure(L8), install_specs(L14) | 1 |
| `tools/managed_gateway_auth.py` | 75 | — | connector_gateway_origin(L12), is_managed_nous_gateway_url(L17), managed_gateway_auth_headers(L49) | 2 |
| `tools/managed_gateway_identity.py` | 135 | CallRef(L40-44) | _platform_name(L47), request_surface(L65), user_agent(L72), _send_consented(L80), _conversation_id(L87), correlation_headers(L94) (+3) | 10 |
| `tools/managed_tool_gateway.py` | 183 | ManagedToolGatewayConfig(L22-26) | _clean(L29), auth_json_path(L34), _read_nous_provider_state(L39), _read_user_token_override(L63), peek_nous_access_token(L77), read_nous_access_token(L85) (+7) | 5 |
| `tools/mcp/__init__.py` | 68 | — | __getattr__(L63) | 0 |
| `tools/mcp/auth/__init__.py` | 106 | — | __getattr__(L101) | 0 |
| `tools/mcp/auth/coordinator.py` | 1302 | _RefreshCompletedByPeer(L120-121), _ProviderEntry(L364-376), HermesMCPOAuthProvider(L379-1116), MCPOAuthManager(L1122-1282) | request_authorization(L52), interactive_login(L69), _default_auth_request_user_agent(L78), stamp_default_user_agent(L88), _asm_discovery_failure(L103), _with_discovery_context(L113) (+14) | 8 |
| `tools/mcp/auth/flows.py` | 1164 | DashboardOAuthFlow(L69-192), OAuthNonInteractiveError(L214-215), _CallbackServer(L501-506) | contextvar_set(L56), exception_message(L64), dashboard_oauth_flow(L200), get_dashboard_oauth_flow(L204), _bind_reserved(L235), _reserve_callback_port(L258) (+42) | 4 |
| `tools/mcp/auth/storage.py` | 486 | RefreshFenceTimeout(L43-52), HermesTokenStorage(L239-481) | _refresh_lock_path(L54), acquire_refresh_fence(L58), release_refresh_fence(L130), _sdk_class(L143), _get_token_dir(L160), _safe_filename(L167) (+7) | 3 |
| `tools/mcp/connection.py` | 1525 | _RetryBudget(L93-95), MCPServerTask(L107-1305) | _header_auth_park_key(L98), _preflight_stdio_command(L1311), __getattr__(L1378), _sdk_unavailable_error(L1386), _import_with_deadlock_retry(L1399), _ensure_mcp_sdk(L1409) (+2) | 15 |
| `tools/mcp/elicitation.py` | 749 | FormField(L63-71), FormOutcome(L75-77), SamplingHandler(L437-618), ElicitationHandler(L662-749) | bound_form_asker(L50), current_form_asker(L58), _options(L80), _field_kind(L89), parse_form(L100), _hint(L124) (+23) | 10 |
| `tools/mcp/errors.py` | 886 | NodeAbiMismatchError(L38-39), InvalidMcpUrlError(L147-152), NonMcpEndpointError(L155-158), McpCredentialsRejectedError(L161-168), Liveness(L701-718), Status(L722-727) | _managed_node_binary(L42), _addon_package_of(L52), _node_abi_remedy(L64), node_abi_error(L80), _jsonrpc_matches(L110), _handshake_rejected_as_modern(L117) (+34) | 14 |
| `tools/mcp/events.py` | 463 | — | events_enabled(L44), _route_name(L48), _new_secret(L53), _callback_base(L59), _callback_url(L69), _server_routes(L73) (+24) | 7 |
| `tools/mcp/handlers.py` | 1509 | _Candidate(L1154-1164) | _acquire_call_server(L94), _mcp_loop_running(L127), _lookup_reconnectable_server(L131), _retry_once(L141), _handle_auth_error_and_retry(L153), _claim_tool_call_status(L180) (+61) | 15 |
| `tools/mcp/manager.py` | 989 | MCPManager(L906-970) | _discovery_connect_concurrency(L44), _record_connect_failure(L59), _clear_connect_failure(L68), _connect_cooldown_active(L75), _owner_scope_home(L82), _install_owner_secret_scope(L98) (+41) | 13 |
| `tools/mcp/models.py` | 537 | MCPRuntimeStore(L28-53), _AdmissionLapsed(L338-339), ToolFilterMode(L391-395), ToolFilterPolicy(L399-430), TransportIdentity(L462-472), ViewPolicy(L476-486) (+1) | get_runtime_store(L60), _bump_server_error(L99), _reset_server_error(L109), _mcp_registry_scope(L117), _server_registry_scope(L132), _server_visible_in_scope(L138) (+25) | 6 |
| `tools/mcp/policy.py` | 522 | RetrySafety(L37-40), _RefusedRetry(L43-44), _StdioChildExited(L47-50), ToolCost(L311-314), CostPolicy(L318-321), Charge(L436-502) | _raw_tool_read_only_hint(L53), _untrusted(L57), _tool_is_read_only(L63), _never_reached_server(L69), classify_retry_safety(L77), _trust_approval_key(L85) (+25) | 14 |
| `tools/mcp/runtime.py` | 795 | _LockCookie(L54-72) | _acquire_lock_on_fh(L75), _try_acquire_mcp_discovery_lock(L95), _mcp_loop_exception_handler(L112), _running_loop(L118), _run_on_mcp_loop(L124), _signal_reconnect(L156) (+33) | 11 |
| `tools/mcp/schema.py` | 779 | — | _scan_mcp_description(L53), _rewrite_local_refs(L68), _repair_object_shape(L95), _normalize_mcp_input_schema(L135), sanitize_mcp_name_component(L163), mcp_prefixed_tool_name(L182) (+34) | 10 |
| `tools/mcp/transport.py` | 1513 | LiveEndpointUnavailable(L167-168), _OsvCacheEntry(L343-347), _StderrTee(L807-846), _RenderedStr(L922-934) | _content_type_base(L60), _is_2xx(L65), _present(L69), _resolve_http_read_timeout(L77), _mcp_proxy_mounts(L83), _build_mcp_http_client(L122) (+57) | 29 |
| `tools/mcp_elicitation_form.py` | 34 | — | — | 2 |
| `tools/mcp_oauth.py` | 34 | — | — | 2 |
| `tools/mcp_tool_agent.py` | 34 | — | — | 2 |
| `tools/mcp_tool_discovery.py` | 34 | — | — | 2 |
| `tools/memory_tool.py` | 479 | — | get_memory_dir(L38), load_on_disk_store(L47), _pin_matched_entries(L64), _gate_or_stage(L84), _batch_op_line(L121), _apply_write_gate(L131) (+13) | 8 |
| `tools/memory_tool_store.py` | 746 | MemoryStore(L177-746) | _scan_memory_content(L29), _error(L41), _store_target(L46), _drift_error(L51), _read_failed_error(L65), _normalize_for_match(L80) (+9) | 6 |
| `tools/message_agent_tool.py` | 231 | — | message_agent_tool_schema(L32), message_agent_authorized(L89), ensure_message_agent_tool(L106), _envelope(L136), _wants_reply(L144), message_agent_tool(L149) (+2) | 6 |
| `tools/open_preview_tool.py` | 89 | — | _normalize_target(L18), _local_fs_path(L34), _is_existing_directory(L57), open_preview_tool(L70) | 2 |
| `tools/patch_parser.py` | 568 | PatchShape(L22-25), OperationType(L55-59), HunkLine(L63-65), Hunk(L69-71), PatchOperation(L75-79), ApplyResult(L354-363) | patch_shape(L35), parse_v4a_patch(L94), _count_occurrences(L159), _split_hunk(L164), _no_match_hint(L170), _hint_ambiguity(L178) (+13) | 3 |
| `tools/path_security.py` | 34 | — | — | 2 |
| `tools/plugin_guard.py` | 34 | — | — | 2 |
| `tools/preview_tool.py` | 78 | — | preview_close(L15), _handle_preview(L35) | 3 |
| `tools/process_manage_tool.py` | 118 | — | _list_processes(L63), _handle_process(L86) | 6 |
| `tools/process_registry.py` | 34 | — | — | 2 |
| `tools/process_registry_access.py` | 57 | — | caller_session_key(L13), session_action_allowed(L21), resolve_actionable(L45) | 3 |
| `tools/process_registry_awaiting.py` | 34 | — | — | 2 |
| `tools/process_registry_handoff.py` | 46 | — | handoff_process(L10) | 3 |
| `tools/process_registry_stdin.py` | 50 | — | _pty_available(L8), _no_pty_reason(L12), already_exited_error(L26), stdin_unavailable_error(L39) | 0 |
| `tools/process_registry_wait_policy.py` | 190 | — | _effective_config(L38), _enabled(L46), _forget(L56), _count_unchanged(L61), _can_deliver_completion(L74), _caller_receives_completion(L100) (+3) | 10 |
| `tools/project_tools.py` | 221 | — | set_project_workspace_callback(L27), get_project_workspace_callback(L32), _primary_path(L37), _apply_workspace(L46), _resolve(L67), _activated(L84) (+5) | 4 |
| `tools/pty_query_responder.py` | 34 | — | — | 2 |
| `tools/react_to_message_tool.py` | 125 | — | _open_session_db(L15), _reaction_dict(L24), react_to_message_tool(L29), check_react_requirements(L67) | 4 |
| `tools/read_extract.py` | 618 | ExtractionError(L46-47) | _extension(L50), _anydoc(L65), is_extractable_document(L93), _check_size(L97), _temp_copy(L103), extract_document_text(L114) (+30) | 4 |
| `tools/read_preview_tool.py` | 26 | — | read_preview_tool(L16) | 2 |
| `tools/read_terminal_tool.py` | 83 | — | read_pane(L16), read_terminal_tool(L35) | 2 |
| `tools/read_window_tool.py` | 47 | — | read_window_below_tool(L15) | 2 |
| `tools/registry.py` | 1183 | ToolEntry(L152-182), _PluginOverridePolicy(L185-191), _Probe(L307-316), CheckFnTimeout(L324-325), ToolRegistry(L531-1143) | session_tool_scope(L30), current_session_tool_scope(L39), _session_slot_key(L43), _bound_error_text(L56), _bound_json_error_result(L66), discover_builtin_tools(L129) (+18) | 7 |
| `tools/results.py` | 1255 | BudgetConfig(L91-119), _Pageable(L759-769) | _configured_mcp_result_size(L70), budget_for_context_window(L136), _coerce_int(L171), _coerce_positive_int(L180), get_tool_output_limits(L184), _reset_tool_output_limits_cache(L207) (+58) | 15 |
| `tools/schema_sanitizer.py` | 442 | — | _empty_object(L26), _rewrite(L30), sanitize_property_key(L39), _rename_property_keys(L44), resolve_local_schema_ref(L67), unrename_tool_args(L110) (+15) | 0 |
| `tools/schemas.py` | 405 | — | _clear_tool_defs_cache(L87), _live_tool_defs_entry(L94), get_tool_definitions(L102), _tool_defs_cache_key(L148), _fn_def(L177), _rewrite_execute_code(L181) (+16) | 12 |
| `tools/self_repo_guard.py` | 34 | — | — | 2 |
| `tools/session_search_tool.py` | 1191 | — | _quiet(L80), _loud(L89), _format_timestamp(L99), _get_session_meta(L109), _session_meta_block(L115), _ok(L120) (+44) | 16 |
| `tools/set_theme_tool.py` | 97 | — | _accent_error(L28), set_theme_tool(L35) | 1 |
| `tools/setup_beat_tool.py` | 222 | — | _connected(L26), _installed(L33), _present(L44), _direct_event(L54), _reply_event(L64), _skill_resolver(L77) (+6) | 12 |
| `tools/skill_ledger.py` | 633 | — | set_ledger_actor(L59), reset_ledger_actor(L64), derive_actor(L68), _skills_dir(L80), ledger_path(L84), blobs_dir(L88) (+32) | 4 |
| `tools/skill_linter.py` | 227 | LintFinding(L74-79) | _default_skill_desc_limit(L25), _err(L82), _warn(L86), _strip_code_blocks(L89), _check_frontmatter(L94), _check_body(L139) (+3) | 1 |
| `tools/skill_lock.py` | 469 | _Scope(L274-287) | _skill_usage(L51), _skill_dirs(L56), _guard_state(L77), is_locked_skill(L88), _record_path(L101), _inside(L105) (+24) | 5 |
| `tools/skill_manager_batch.py` | 308 | — | _misplaced_text_hint(L55), _op_shape_error(L67), _validate_batch_ops(L86), _snapshot_skills(L137), _restore_snapshot(L158), _rollback(L199) (+1) | 4 |
| `tools/skill_manager_guards.py` | 288 | _BackgroundReviewReadMarks(L37-50) | _refusal(L16), _is_background_review(L20), _resolved_str(L31), mark_background_review_skill_read(L57), _background_review_has_read(L68), _reset_background_review_read_marks(L73) (+11) | 4 |
| `tools/skill_manager_scan.py` | 108 | — | _background_origin(L24), _finding_keys(L28), _same_file_key(L48), _aliases(L56), _scan_scope(L67), _scan_baseline(L83) (+1) | 3 |
| `tools/skill_manager_tool.py` | 960 | — | _guard_agent_created_enabled(L45), _scan_required(L54), _security_scan_skill(L60), _skill_lock_path(L82), _skill_mutation_lock(L91), _skill_mutation_locks(L97) (+38) | 20 |
| `tools/skill_provenance.py` | 44 | — | set_current_write_origin(L12), reset_current_write_origin(L16), get_current_write_origin(L20), is_background_review(L25), set_review_attended(L35), reset_review_attended(L39) (+1) | 0 |
| `tools/skill_usage.py` | 787 | — | is_protected_builtin(L43), _skills_dir(L47), _usage_file(L51), _archive_dir(L55), _flock(L59), skill_file_lock(L70) (+67) | 7 |
| `tools/skillevaluator_scan.py` | 141 | Tier1Finding(L34-48), Tier1Report(L52-65) | tier1_advisory_enabled(L68), _parse_report(L79), run_tier1_scan(L100), format_tier1_report(L123) | 1 |
| `tools/skills_ast_audit.py` | 92 | — | _is_importlib(L21), _scan_source(L25), _scan_file(L66), ast_scan_path(L73), format_ast_report(L81) | 0 |
| `tools/skills_guard.py` | 1084 | Finding(L48-55), ScanResult(L59-67) | _shell_write_re(L86), _prose_modify_re(L98), _content_contract_re(L109), _statement_owners(L587), _demote_inert_path_reference(L602), _unicode_char_name(L637) (+20) | 2 |
| `tools/skills_guard_credentials.py` | 95 | — | _closed(L16), _open_prefix(L20), code_views(L41), model_provider_key_names(L64), raise_provider_key_reads(L78) | 3 |
| `tools/skills_hub.py` | 534 | SkillsHubFetchBlocked(L115-119), _JsonStateFile(L328-371), HubLockFile(L374-450), TapsManager(L468-500) | _path_resolver(L48), _hermes_home(L58), __getattr__(L75), skills_hub_http_session(L102), _same_origin(L125), _hop_headers(L130) (+12) | 7 |
| `tools/skills_hub_clawhub.py` | 584 | ClawHubSource(L61-584) | _query_terms(L22), _dedupe_results(L26), _search_score(L34), _first_str(L56) | 3 |
| `tools/skills_hub_github.py` | 627 | GitHubAuth(L73-172), GitHubSource(L204-627) | github_provider_for(L42), _filter_results_by_provider(L47), _provider_filter_of(L55), _tap_cache_key(L61), _is_rate_limit_response(L66), _split_repo_id(L175) (+3) | 5 |
| `tools/skills_hub_install.py` | 366 | — | _is_path_redirect(L34), _resolve_lock_install_path(L41), quarantine_bundle(L63), discard_quarantine(L95), hub_install_lock(L108), _category_skill_dirs(L121) (+7) | 9 |
| `tools/skills_hub_models.py` | 340 | SkillMeta(L27-37), SkillBundle(L41-48), SkillSource(L127-157), GuardedFetchMixin(L160-171) | hub(L19), _skill_meta_to_dict(L51), _cached_metas(L55), _cache_metas(L61), _memo_json(L65), _get_json(L77) (+14) | 2 |
| `tools/skills_hub_official.py` | 408 | OptionalSkillSource(L34-285), HermesIndexSource(L288-408) | _strip_prefix(L19), _clean_rel_parts(L23), _entry_provider(L29) | 6 |
| `tools/skills_hub_search.py` | 270 | — | _hermes_index_cache_file(L31), _load_hermes_index(L36), _load_stale_index_cache(L78), create_source_router(L99), _search_one_source(L117), _select_active_sources(L132) (+4) | 8 |
| `tools/skills_hub_skillssh.py` | 381 | SkillsShSource(L21-381) | _strip_html(L17) | 2 |
| `tools/skills_hub_sources.py` | 433 | WellKnownSkillSource(L21-154), UrlSource(L159-269), LobeHubSource(L274-348), BrowseShSource(L353-433) | — | 2 |
| `tools/skills_sync.py` | 496 | _SyncState(L266-282) | _live(L53), _hermes_home(L58), _skills_dir(L62), _manifest_file(L66), _get_bundled_dir(L75), _get_optional_dir(L80) (+22) | 6 |
| `tools/skills_sync_bundled_ops.py` | 260 | — | _bundled_state(L12), reset_bundled_skill(L19), bundled_skill_for_install(L66), ensure_bundled_skill(L79), list_user_modified_bundled_skills(L129), _read_for_diff(L145) (+3) | 4 |
| `tools/skills_sync_optional.py` | 235 | — | _ss(L17), _content_hash(L23), _safe_rel_install_path(L32), _is_runtime_cache(L46), _ignore_runtime_cache(L61), _skill_file_list(L67) (+10) | 4 |
| `tools/skills_tool.py` | 852 | — | clear_skills_cache(L44), _dir_tree_signature(L49), root_signature_memo(L92), _skills_scan_signature(L106), _skills_dir(L138), skill_lookup_path_error(L149) (+27) | 21 |
| `tools/skills_tool_dedup.py` | 88 | — | _digest(L28), dedup_skill_view(L32), release_replaced_skill_view(L59), release_replaced_skill_views(L75), reset_skill_view_dedup(L82) | 1 |
| `tools/skills_tool_plugin.py` | 174 | — | _json(L25), _fail(L29), _read_skill_text(L33), _truncate_description(L39), _safe_frontmatter(L45), _available_skill_files(L54) (+5) | 7 |
| `tools/skills_tool_setup.py` | 151 | SkillReadinessStatus(L19-22) | _is_remote_env_backend(L25), _as_dict_list(L36), _clean_str(L41), _get_required_environment_variables(L46), _capture_result(L83), _capture_required_environment_variables(L87) (+3) | 7 |
| `tools/slash_confirm.py` | 34 | — | — | 2 |
| `tools/terminal_hints.py` | 179 | — | _regex_hint(L19), _missing_command_hint(L41), _wrapper_cd_hint(L90), _first_token(L148), annotate_masked_success(L156), annotate_failure(L166) | 0 |
| `tools/terminal_scope.py` | 34 | — | — | 2 |
| `tools/terminal_tool.py` | 1890 | _SessionScope(L428-466), _Rejected(L1168-1175), _ApprovalVerdict(L1179-1188), _ExecPlan(L1231-1245) | _redact_terminal_error_text(L34), _safe_parse_import_env(L60), _get_sudo_password_callback(L87), _get_approval_callback(L91), set_sudo_password_callback(L95), set_approval_callback(L100) (+61) | 26 |
| `tools/terminal_tool_backends.py` | 34 | — | — | 2 |
| `tools/terminal_tool_background.py` | 298 | — | _looks_like_homebrew_ci_poller(L77), _stamp_gateway_routing(L84), _spawn(L95), _apply_async_support(L107), _register_completion_watcher(L128), spawn_background_process(L152) (+2) | 7 |
| `tools/terminal_tool_guards.py` | 695 | _CommandSegments(L325-386) | _is_safe_workdir_char(L34), _validate_workdir(L40), _safe_command_preview(L52), _blocked_json(L64), _strip_quotes(L76), _blank_fd_redirect(L124) (+21) | 10 |
| `tools/terminal_tool_lifecycle.py` | 34 | — | — | 2 |
| `tools/terminal_tool_macos_open.py` | 34 | — | — | 2 |
| `tools/terminal_tool_result.py` | 292 | — | _quiet(L20), _interpret_signal_exit(L47), _cwd_fallback_note(L92), _interpret_exit_code(L103), _sudo_annotations(L127), _apply_output_transform_hook(L149) (+5) | 11 |
| `tools/terminal_tool_sudo.py` | 34 | — | — | 2 |
| `tools/thread_context.py` | 34 | — | — | 2 |
| `tools/tip_tool.py` | 80 | — | tip_tool(L14), check_tips_enabled(L71) | 2 |
| `tools/todo_tool.py` | 348 | TodoStore(L29-210) | todo_tool(L213), check_todo_requirements(L234), is_todo_tool_name(L303), is_todo_tool_call(L308) | 4 |
| `tools/tool_backend_helpers.py` | 296 | — | managed_nous_tools_enabled(L19), nous_tool_gateway_unavailable_message(L33), normalize_browser_cloud_provider(L50), coerce_modal_mode(L56), has_direct_modal_credentials(L62), resolve_modal_backend_state(L84) (+14) | 6 |
| `tools/tool_labels.py` | 163 | ToolLabel(L43-58) | app_title(L61), _action_phrase(L70), _registry_emoji(L79), _arg_preview(L87), _local_tool_label(L98), _unnamed_label(L109) (+3) | 4 |
| `tools/tool_output_limits.py` | 34 | — | — | 2 |
| `tools/tool_result_storage.py` | 34 | — | — | 2 |
| `tools/tool_search.py` | 34 | — | — | 2 |
| `tools/tool_search_catalog.py` | 336 | CatalogEntry(L27-35) | _stem(L43), _tokenize(L52), _fn(L58), _registry_entry(L63), _registry_toolset(L73), _entry_search_text(L79) (+11) | 3 |
| `tools/tool_search_validation.py` | 34 | — | — | 2 |
| `tools/toolsets.py` | 1095 | — | _ts(L66), _bundle(L71), _core_without(L76), _registry(L262), _registry_call(L271), _registry_generation(L279) (+47) | 16 |
| `tools/tour_presets.py` | 15 | TourPreset(L11-15) | — | 0 |
| `tools/tour_tool.py` | 160 | — | tour_tool(L24), check_tours_enabled(L149) | 3 |
| `tools/tts_elevenlabs_voices.py` | 158 | — | _clip(L61), _voice_row(L66), _request_params(L86), _next_page(L108), search_voices(L116) | 1 |
| `tools/tts_streaming.py` | 34 | — | — | 2 |
| `tools/tts_tool.py` | 707 | _ChunkFailed(L434-435) | _resolve_provider_key(L32), _sdk_importer(L65), _importable(L91), _package_installed(L99), _check_neutts_available(L106), _check_kittentts_available(L107) (+28) | 20 |
| `tools/url_safety.py` | 34 | — | — | 2 |
| `tools/video_generation_tool.py` | 381 | — | _read_video_gen_key(L72), _read_configured_video_provider(L83), _read_configured_video_model(L87), _discovered_registry(L91), check_video_generation_requirements(L99), _resolve_active_provider(L105) (+8) | 6 |
| `tools/vision_tools.py` | 1205 | _ImagePrepError(L627-628), _PreparedImage(L631-636) | _load_auxiliary_client(L29), _cfg_auxiliary(L62), _read_vision_setting(L71), _detect_host_cpus(L99), _resolve_vision_cpu_workers(L107), _run_encode_on_cpu_executor(L120) (+40) | 19 |
| `tools/vision_tools_history_budget.py` | 180 | — | _cfg_vision(L38), resolve_embed_target_bytes(L47), resolve_repeat_cap(L59), _image_key(L75), _count_key(L87), repeat_refusal(L92) (+6) | 4 |
| `tools/vision_tools_image_prep.py` | 338 | — | unsupported_inline_image_media_type(L35), _determine_mime_type(L52), _detect_image_mime_type_from_bytes(L57), _supported_media_types(L106), _nonempty_file(L120), _rasterize_svg_to_png(L124) (+5) | 4 |
| `tools/web_result_cache.py` | 335 | SearchMemo(L81-137) | _web_config(L34), cache_enabled(L42), ttl_seconds(L47), bucket_limit(L57), normalize_query(L62), _host_slug(L67) (+15) | 6 |
| `tools/web_tools.py` | 577 | — | _env_value(L35), _has_env(L51), _load_web_config(L55), _configured_backend(L64), _registry_call(L69), _registered_web_provider(L79) (+19) | 15 |
| `tools/web_tools_extract.py` | 310 | — | _web_extract_url(L30), _disabled_plugin_error(L41), _no_provider_error(L51), _strict_selection_error(L58), _result_entry(L65), _extract_error_json(L69) (+12) | 9 |
| `tools/web_tools_rescue.py` | 159 | — | _keyless_rescue_enabled(L20), _ring_vendor_keyless(L33), _managed_search_fallback(L50), _rescue_eligible(L75), _rescue_search(L93), _policy_blocked_result(L121) (+1) | 6 |
| `tools/web_tools_truncate.py` | 198 | — | _clamp_char_limit(L27), _clamp_or_default(L33), _get_extract_char_limit(L41), convert_base64_images_to_links(L47), _store_full_text(L59), _truncate_with_footer(L86) (+4) | 6 |
| `tools/website_policy.py` | 198 | WebsitePolicyError(L45-46) | _fresh_cached_policy(L33), _normalize_rule(L49), _iter_blocklist_file_rules(L59), _require_mapping(L73), _load_policy_config(L80), _require_type(L102) (+4) | 4 |
| `tools/write_approval.py` | 34 | — | — | 2 |

## Package: `scripts` (209 files, 60,730 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `scripts/_activation.py` | 71 | — | activation_command(L41), require_activation(L52) | 0 |
| `scripts/aa_quality_sync.py` | 97 | — | fetch_aa_models(L49), main(L56) | 1 |
| `scripts/add_contributor.py` | 138 | — | read_mapping_file(L35), _legacy_login(L47), _case_collision(L58), add_contributor(L76), main(L128) | 1 |
| `scripts/audit-old-updater-imports.py` | 1343 | Requirement(L182-198), Analysis(L202-208), AuditError(L470-471), FunctionFacts(L525-533), ModuleFacts(L537-540), VersionFacts(L544-546) (+2) | _first_party(L177), _function_definitions(L211), _called_names(L216), _string_constants(L236), _suppresses(L262), _guarded_spans(L274) (+27) | 1 |
| `scripts/audit_pr_attribution.py` | 151 | — | run(L48), new_emails(L59), is_mapped(L65), gh_json(L84), resolve_login(L92), main(L106) | 0 |
| `scripts/boundary_lint.py` | 196 | — | _nothing_to_scan(L53), module_dirs(L58), module_to_core(L68), _core_files(L78), _absolute(L97), _targets(L104) (+8) | 2 |
| `scripts/build/agent.py` | 171 | — | _copy(L16), plant_surfaces(L31), write_metadata(L45), assemble(L78), main(L156) | 3 |
| `scripts/build/icon_environment.py` | 24 | — | prepare_icon_environment(L19) | 1 |
| `scripts/build/inputs.py` | 121 | AgentInputs(L37-113) | dependency_site(L19), project_entries(L26), validate_frontends(L116) | 0 |
| `scripts/build/launcher_wrapper.py` | 132 | — | _join_rel(L47), launcher_dir(L53), payload_sys_paths(L59), default_pycache_dir(L65), configure(L77), main(L119) | 0 |
| `scripts/build/launchers.py` | 118 | — | render_wrapper(L12), posix_launcher(L25), write_launchers(L91) | 0 |
| `scripts/build/mint_launchers.py` | 111 | — | make_maker(L48), mint_one(L73), main(L88) | 0 |
| `scripts/build_model_catalog.py` | 116 | — | _openrouter_entry(L46), _nous_entry(L54), build_catalog(L61), main(L102) | 1 |
| `scripts/build_skills_index.py` | 485 | — | _meta_to_dict(L50), crawl_source(L65), crawl_skills_sh(L80), _fetch_repo_tree(L109), _probe_skill_md(L135), batch_resolve_paths(L151) (+1) | 6 |
| `scripts/bundles/appimage_checks.py` | 318 | — | check_image(L26), trace_command(L44), check_execs(L49), contained(L79), shipped_binary(L86), check_payload(L121) (+11) | 0 |
| `scripts/bundles/bytecode.py` | 196 | — | verify_hpkg_archive_bytecode(L78), _interpreter_stdlib(L97), _import_roots(L110), _uncovered(L130), bake_bytecode(L157) | 0 |
| `scripts/bundles/channel_artifacts.py` | 105 | — | _leg_sha512(L20), assemble(L37) | 5 |
| `scripts/bundles/desktop.py` | 197 | — | run(L18), capture(L23), flavored_assets(L28), release_version(L54), pnpm_command(L63), build(L68) (+3) | 5 |
| `scripts/bundles/desktop_inputs.py` | 113 | — | build_lock(L16), build_environment(L29), identity_environment(L45), validate_builder_identity(L85), packaging_environment(L93), select_variant(L103) | 7 |
| `scripts/bundles/desktop_prepare.py` | 398 | BuildRequest(L90-207), PreparedDesktop(L211-274) | git(L24), require_source(L28), fingerprint(L36), require_owned(L44), require_output_roots(L53), selected_tool_inputs(L62) (+6) | 17 |
| `scripts/bundles/desktop_toolchain.py` | 265 | — | bootstrap_environment(L27), run_preparation(L72), prepare_tools(L100), short_alias(L139), _msvc_identity(L159), native_cache_path(L187) | 7 |
| `scripts/bundles/dmgbuild_diagnostics.py` | 100 | — | report_detach_failure(L11), wrap_hdiutil(L58), main(L91) | 0 |
| `scripts/bundles/glibc_floor.py` | 188 | Violation(L44-53) | parse_need(L56), _read(L66), _sections(L74), _needed_names(L99), version_needs(L116), _ceilings(L132) (+3) | 0 |
| `scripts/bundles/hpkg_packages.py` | 315 | — | _is_passive_package_file(L44), _normalize_dist_name(L48), _find_matching_dist_info(L52), _cached_pyc_for_source(L73), _fail_walk(L89), _collect_package_members(L94) (+7) | 2 |
| `scripts/bundles/msix_autoupdate.py` | 296 | — | _extract_uap13_appinstaller_path(L28), _find_opc_zip_member(L51), _makeappx_codecs_only(L66), _identity(L71), read(L75), carries(L119) (+8) | 2 |
| `scripts/bundles/msix_names.py` | 59 | — | drop_msix_reserved_names(L27), _dead_tree(L52) | 1 |
| `scripts/bundles/native.py` | 662 | — | _bundle_package_names(L34), _tools_for_builder(L48), _arch_guard(L63), _raise_walk_error(L102), _uv_cache_section_key(L111), _zip_pad_extra(L120) (+19) | 20 |
| `scripts/bundles/native_build.py` | 114 | — | prepare(L16), prepare_in_worker(L59), main(L71) | 7 |
| `scripts/bundles/native_prepared.py` | 156 | — | prepared_path(L17), preparation_lock(L22), _digest(L39), _source_digest(L46), _owned(L68), _check_links(L73) (+3) | 5 |
| `scripts/bundles/payload.py` | 228 | — | _runtime_trees_hidden_by(L37), _revision_has_path(L46), _write_git_archive(L54), _extract_archive(L65), snapshot(L70), _payload_file(L91) (+8) | 3 |
| `scripts/bundles/release_artifacts.py` | 1210 | WindowsAlias(L746-753), WindowsAliases(L835-892), StableDownloads(L1001-1075) | release_version(L38), release_channel(L48), sha256_file(L60), _sha512_base64(L65), _verify_blockmap_size(L70), _require_feed_entry(L91) (+34) | 11 |
| `scripts/bundles/stage.py` | 61 | — | main(L18) | 3 |
| `scripts/bundles/stage_x64_gpu.py` | 38 | — | _x64_gpu_tools(L11), main(L19) | 4 |
| `scripts/check-case-collisions.py` | 114 | — | main(L53) | 0 |
| `scripts/check-windows-footguns.py` | 1047 | Footgun(L125-145) | should_scan_file(L521), iter_files(L543), _strip_code(L558), _find_unquoted_hash(L579), _is_likely_subprocess_call(L627), _call_closes_on_line(L640) (+15) | 1 |
| `scripts/check_bash_shebangs.py` | 51 | — | check(L18), main(L39) | 0 |
| `scripts/check_config_yaml_readers.py` | 336 | _Scanner(L102-278) | _func_name(L79), _scope_nodes(L92), _has_config_needle(L281), scan_file(L286), run_check(L294), main(L329) | 1 |
| `scripts/check_config_yaml_writers.py` | 151 | — | _may_contain_config_write(L46), _func_name(L53), _is_yaml_dump(L61), scan_file(L72), run_check(L112), main(L144) | 1 |
| `scripts/check_desktop_design_tokens.py` | 706 | Decl(L107-112), Block(L116-139), Finding(L328-335), TokenRow(L491-501) | parse_css(L142), _bare(L278), _nonzero_lengths(L282), declaration_findings(L286), _rel(L338), css_files(L342) (+16) | 0 |
| `scripts/check_detached_spawns.py` | 251 | — | _is_false(L66), _detaches(L70), _is_os_detach(L78), _is_detach_helper_call(L83), detach_lines(L88), _marked(L119) (+7) | 1 |
| `scripts/check_no_tmp_literals.py` | 333 | — | _python_comment_and_docstring_spans(L99), _iter_lines_with_hits(L132), _skip_file(L161), _git_z_paths(L167), _git_ignored(L179), iter_files(L190) (+5) | 0 |
| `scripts/check_packaged_imports.py` | 188 | — | _tracked_py(L25), shipped_packages(L33), _name(L47), _same_scope(L51), _guards_imports(L62), _optional_imports(L74) (+6) | 0 |
| `scripts/check_profile_create_entry.py` | 86 | — | scan_file(L28), run_check(L52), main(L79) | 1 |
| `scripts/check_profile_scope_patterns.py` | 156 | Finding(L41-48) | load_patterns(L51), _lint_path(L61), scan_text(L65), added_lines_vs_base(L83), _read(L103), run(L112) (+1) | 2 |
| `scripts/check_subprocess_stdin.py` | 264 | — | _definition_sets_stdin(L89), _is_stdin_key(L111), _sets_stdin(L115), _is_inheriting_call(L132), _call_is_safe(L142), find_subprocess_calls(L159) (+1) | 2 |
| `scripts/check_tool_discovery.py` | 123 | — | _is_registry_register_call(L25), module_registers_tools(L35), listed_tool_modules(L55), discovery_problems(L63), run_check(L101), main(L116) | 1 |
| `scripts/ci/archive_inputs.py` | 210 | InputPin(L29-44), Archive(L99-133) | historical_url(L47), _pin(L59), pinned_inputs(L65), _download_upstream(L136), stage_inputs(L151), main(L193) | 7 |
| `scripts/ci/assemble_review_comment.py` | 443 | ReviewItem(L74-85) | collect_from_statuses(L93), collect_failed_jobs(L143), _render_item(L201), _render_group(L238), _render_debug_details(L244), _render_pending_items(L255) (+4) | 0 |
| `scripts/ci/cache_report.py` | 416 | _CacheLogParser(L34-208) | _record(L14), _message(L23), _stable_label(L29), parse_cache_log(L211), _bytes(L235), _archive_size(L245) (+14) | 0 |
| `scripts/ci/catalog_changed_entries.py` | 81 | — | _git_lines(L31), changed_entries(L38), non_data_paths(L47), main(L52) | 0 |
| `scripts/ci/catalog_core_imports.py` | 561 | Row(L76-86), Tree(L216-233), Resolver(L325-350), Break(L356-363) | _shard(L69), _site_json(L89), _site(L93), _branch_json(L99), _choice_json(L104), _branch(L108) (+29) | 5 |
| `scripts/ci/catalog_dead_repos.py` | 192 | Entry(L49-52), Dead(L56-58), LookupFailed(L65-66) | load_entries(L69), github_fetch(L79), _confirm_missing(L101), check_github(L109), check_other_host(L129), find_dead(L140) (+2) | 0 |
| `scripts/ci/catalog_default_plugin_lint.py` | 199 | DefaultPluginRebuildCheck(L101-108) | _pinned_python_version(L29), _default_plugin_check_targets(L52), check_default_plugin_venv_rebuild(L111) | 2 |
| `scripts/ci/catalog_entry_fields.py` | 139 | — | _load(L25), _rejection(L33), _attested(L58), _requires_hermes(L78), _platforms(L97), source_fields(L104) (+1) | 0 |
| `scripts/ci/catalog_test_files.py` | 35 | — | catalog_test_files(L23) | 0 |
| `scripts/ci/catalog_validate_pinned_entries.py` | 468 | EntryRejected(L90-91) | _file_fetches_github(L62), _run(L94), _substituted(L103), _read_fields(L114), is_confined(L130), escaping_symlink(L136) (+17) | 1 |
| `scripts/ci/check_agents_md_size.py` | 68 | — | _int_constant(L31), _chain(L38), main(L44) | 1 |
| `scripts/ci/check_backend_imports.py` | 205 | — | _names_backend(L62), backend_import_lines(L66), find_backend_imports(L92), home_read_lines(L118), find_backend_home_reads(L139), run_check(L161) (+1) | 0 |
| `scripts/ci/check_blob_size.py` | 274 | GitError(L48-49), Change(L53-57), Offender(L61-65) | _git(L68), default_base(L76), _parse_raw(L88), _binary_paths(L110), _tree_blobs(L127), _untracked(L132) (+11) | 0 |
| `scripts/ci/check_catalog_cors.py` | 96 | Rejected(L35-36), _HopByHop(L39-41) | _fetch(L44), check(L55), main(L78) | 0 |
| `scripts/ci/check_common_ancestor.py` | 140 | — | _git(L61), _has_commit(L66), pr_head(L70), merge_base(L88), foreign_roots(L94), _fail(L103) (+1) | 1 |
| `scripts/ci/check_contributor_emails.py` | 132 | — | _git(L52), new_author_emails(L58), is_mapped(L72), author_name(L85), report(L89), main(L106) | 1 |
| `scripts/ci/check_dockerfile_downloads.py` | 97 | — | _tracked_dockerfiles(L36), _logical_lines(L44), offenders(L65), main(L77) | 0 |
| `scripts/ci/check_docs_drift.py` | 191 | — | _docs_text(L35), config_leaves(L39), slash_commands(L60), _yaml_paths(L68), _placeholder_patterns(L95), _dotted_mentions(L112) (+5) | 3 |
| `scripts/ci/check_infographic_images.py` | 87 | — | tracked_infographic_images(L60), main(L67) | 1 |
| `scripts/ci/check_lazy_deps_imports.py` | 186 | — | _old_name(L51), _tracked_python_files(L55), _relative_target(L89), _import_sites(L105), main(L145) | 0 |
| `scripts/ci/check_line_endings.py` | 121 | — | _changed_paths(L31), offenders(L67), fix(L86), main(L94) | 0 |
| `scripts/ci/check_macos_notary_auth.py` | 310 | PreflightStatus(L60-63), PreflightResult(L67-70) | _der_element(L73), _is_p256_pkcs8(L86), validate_p8_pem(L104), classify_notarytool_failure(L130), _default_runner(L173), _success_message(L186) (+2) | 0 |
| `scripts/ci/check_os_marker_fakes.py` | 132 | — | _code_lines(L56), find_unmarked_fakes(L69), run_check(L98), main(L122) | 0 |
| `scripts/ci/check_profile_archive_boundary.py` | 75 | — | find_forbidden_profile_archives(L20), main(L40) | 0 |
| `scripts/ci/check_public_surface.py` | 190 | — | _git(L43), _changed_py(L47), _show(L56), public_toplevel(L61), _is_public_method(L81), public_methods(L85) (+4) | 2 |
| `scripts/ci/check_retired_shims_manifest.py` | 78 | — | _calls_gate(L32), scan(L37), main(L49) | 0 |
| `scripts/ci/classify_changes.py` | 887 | — | _with_package_inits(L603), _is_docs(L632), _is_nix(L638), _py_irrelevant(L642), _is_catalog_data(L654), _py_test_only(L658) (+12) | 1 |
| `scripts/ci/desktop_build_cache.py` | 143 | — | input_files(L65), _input_digest(L74), _cache_path(L87), describe_cache(L93), main(L125) | 3 |
| `scripts/ci/desktop_commands.py` | 45 | — | export_commands(L12), main(L38) | 2 |
| `scripts/ci/lint_baseline.py` | 462 | — | _git(L38), _resolve_sha(L55), _is_lint_config(L65), _hash_configs(L69), _git_bytes(L78), _config_paths(L90) (+19) | 1 |
| `scripts/ci/list_os_marked_tests.py` | 238 | — | gated_specs(L69), spec_hosts(L82), file_gates_on(L89), _is_integration_mark(L96), _marks_integration(L115), _sole_assignment_value(L127) (+4) | 0 |
| `scripts/ci/live_comment.py` | 822 | _NoRedirectHandler(L388-392) | classify_jobs(L97), _display_name(L140), split_failed_steps(L145), _api_request(L173), _api_get_paginated(L186), select_watched_runs(L218) (+15) | 0 |
| `scripts/ci/lockfile_diff.py` | 341 | — | parse_lockfile(L50), _split_key(L73), _bare(L79), _joined(L87), _pnpm_package_versions(L91), _map(L99) (+14) | 1 |
| `scripts/ci/pm_cache_log.py` | 31 | — | log_caches(L8) | 0 |
| `scripts/ci/pnpm_lock.py` | 132 | — | _unquote(L22), _document_lines(L30), _section_lines(L47), _scalar(L72), section(L80), section_keys(L119) | 0 |
| `scripts/ci/pr_diff_report.py` | 87 | — | merge_base(L32), extract_base_snapshot(L38), write_report(L53), main(L66) | 0 |
| `scripts/ci/prompt_surface.py` | 382 | _ImportFailures(L111-119) | _pin_environment(L76), _scrub(L122), _scrub_obj(L134), _enabled_toolsets(L146), _render_surface(L155), _render_child(L175) (+9) | 9 |
| `scripts/ci/python_packages.py` | 41 | — | main(L14) | 2 |
| `scripts/ci/required_results.py` | 261 | — | evaluate_gate(L63), only_cancellations(L99), _entry_order(L108), _head_identity(L114), find_superseding_run(L126), _github_get(L157) (+4) | 0 |
| `scripts/ci/review_status.py` | 137 | Finding(L55-63) | status_line(L26), publish(L32), action_required(L45), emit(L95), merge(L105), main(L121) | 0 |
| `scripts/ci/scan_supply_chain.py` | 146 | Indicator(L36-39) | pr_diff(L67), numbered_added_lines(L75), critical_findings(L102), unbounded_dependencies(L114), _set_found(L119), _write_report(L124) (+1) | 0 |
| `scripts/ci/setup_toolchain.py` | 311 | — | parse_package_list(L25), roots(L35), packages(L42), file_commands(L49), parse_extras(L61), prepare(L77) (+7) | 14 |
| `scripts/ci/skills_index_probe.py` | 99 | — | _one_line(L32), evaluate(L37), judge_file(L80), main(L89) | 0 |
| `scripts/ci/skills_index_watchdog_issue.py` | 136 | Watchdog(L26-29) | find_open_issue(L69), plan_commands(L77), list_open_issues(L101), main(L115) | 0 |
| `scripts/ci/timings_report.py` | 1199 | TimingsUnavailable(L54-59) | _retry_wait_s(L62), _urlopen_with_retry(L74), api_get(L113), _job_log(L156), _job_log_once(L176), _job_cache_entries(L187) (+23) | 1 |
| `scripts/ci/verify_uv_lock.py` | 161 | — | run_check(L100), verify(L115), main(L136) | 1 |
| `scripts/code_health/__init__.py` | 1 | — | — | 0 |
| `scripts/code_health/__main__.py` | 3 | — | — | 1 |
| `scripts/code_health/cli.py` | 158 | — | parse_switch(L38), enforcement(L59), _parser(L64), _report(L75), _skipped(L83), run(L90) (+1) | 6 |
| `scripts/code_health/compare.py` | 495 | _Matcher(L87-223), _Departures(L366-397) | _base_name(L59), _span(L64), _code(L72), _similarity(L78), _file_findings(L226), _unit_findings(L239) (+13) | 3 |
| `scripts/code_health/config.py` | 224 | Rule(L55-63) | _matches(L200), rule_applies(L205), rule_applies_after_a_move(L211), in_scope(L218) | 1 |
| `scripts/code_health/gitio.py` | 219 | Change(L62-65) | git(L16), repo_root(L33), resolve_rev(L37), resolve_tree(L41), commit_or_none(L46), default_base(L52) (+11) | 1 |
| `scripts/code_health/guard_runner.py` | 378 | RepoIndex(L29-147) | _load_script(L150), _run_footguns(L170), _run_detached_spawns(L175), _run_install_root(L180), _run_backend_imports(L185), _run_config_writers(L190) (+13) | 0 |
| `scripts/code_health/measure.py` | 209 | Measurer(L110-209) | _regex_rules(L25), _own_complexity(L38), _python_comments(L50), _string_statements(L65), _executable_lines(L73) | 7 |
| `scripts/code_health/model.py` | 80 | Unit(L12-22), Hit(L26-31), FileMeasure(L35-69), Finding(L73-80) | — | 0 |
| `scripts/code_health/py_ast.py` | 68 | Ctx(L17-19) | _dotted(L22), _call_name(L37), _deferred_parts(L41), _eager(L58) | 0 |
| `scripts/code_health/py_rules.py` | 930 | _Scope(L46-93), _Binder(L96-196), _HandleScope(L589-605) | canonical_tree(L199), _str_arg(L233), _env_read_name(L241), _env_write_names(L261), _hermes_home_path(L283), hardcoded_home(L291) (+42) | 6 |
| `scripts/code_health/py_rules_error_predicate.py` | 42 | — | _exc_params(L17), private_error_predicate(L23) | 2 |
| `scripts/code_health/py_rules_log_content.py` | 93 | — | _named_content(L44), _prints_content(L53), _is_log_call(L83), user_content_in_log(L90) | 1 |
| `scripts/code_health/py_rules_sleep.py` | 243 | — | _delay(L26), _zero(L32), _reads_clock(L41), _clock_call(L48), _duration(L53), _clock_value(L65) (+9) | 1 |
| `scripts/code_health/py_rules_sqlite.py` | 90 | — | _own(L34), _names_state(L44), _target(L57), _tainted(L63), _visit(L77), untracked_state_connect(L89) | 1 |
| `scripts/code_health/py_rules_utils_imports.py` | 47 | — | _literal(L21), _reached(L25), product_reach(L42) | 1 |
| `scripts/code_health/py_structure.py` | 228 | Span(L24-27), _UnitCollector(L143-196), ScopeIndex(L199-214) | _child_blocks(L30), nesting_depth(L40), _own_scope(L62), _bound_names(L73), _binds(L87), _self_references(L91) (+4) | 1 |
| `scripts/code_health/replay.py` | 152 | — | merged_prs(L45), build_manifest(L63), pr_range(L74), replay_one(L89), main(L104) | 6 |
| `scripts/code_health/report.py` | 102 | — | _allow_lines(L15), apply_allows(L24), _fix_text(L44), format_findings(L50), verdict(L68), summarize_tree(L74) (+1) | 2 |
| `scripts/code_health/ruff_runner.py` | 117 | RuffFile(L28-32) | pinned_version(L35), _version_of(L43), resolve_ruff(L55), run_ruff(L75), _record(L96), main(L111) | 1 |
| `scripts/code_health/ts_measure.py` | 91 | — | pinned_typescript(L16), _version_at(L22), _cache_root(L29), _install(L34), resolve_typescript(L62), measure_ts(L77) | 1 |
| `scripts/contributor_audit.py` | 499 | — | is_ignored(L87), git(L101), gh_pr_list(L116), collect_commit_authors(L177), collect_co_authors(L217), collect_salvaged_contributors(L253) (+2) | 1 |
| `scripts/desktop-update/serve-ui.py` | 81 | Handler(L55-74) | exit_with_owner(L29), progress_body(L42) | 0 |
| `scripts/discord-voice-doctor.py` | 396 | — | mask(L33), check(L40), warn(L49), section(L56), check_packages(L60), check_system_tools(L121) (+4) | 2 |
| `scripts/docker_config_migrate.py` | 121 | — | _backup_existing(L26), _restore_backups(L37), main(L47) | 6 |
| `scripts/docker_rebootstrap_nous_session.py` | 334 | — | _nous_entry_is_terminal(L64), _extract_nous_from_seed(L85), _parse_timestamp(L115), _seed_is_newer(L131), _store_lock_path(L156), _open_lock_fd(L172) (+4) | 0 |
| `scripts/dump_desktop_slash_registry.py` | 50 | — | render(L21), check(L28), main(L38) | 1 |
| `scripts/dump_slash_exec_verdicts.py` | 50 | — | verdicts(L21), render(L30), main(L34) | 2 |
| `scripts/e2e_shared_metrics_staging.py` | 197 | — | main(L27) | 5 |
| `scripts/gen-bootstrap-pins.py` | 210 | — | _load_lock(L41), _load_uv_pin(L45), _load_git_pin(L52), _validate_artifact(L63), _sh_fragment(L79), _ps1_fragment(L112) (+2) | 1 |
| `scripts/gen_gateway_command_parity.py` | 280 | — | _served_methods(L46), gateway_cell(L53), port_note(L70), _base_note(L76), classic_cell(L88), acp_cell(L99) (+9) | 7 |
| `scripts/gen_gateway_contracts.py` | 400 | _Schema(L60-64), Renderer(L80-158) | _schema_for(L67), _prop(L164), _const_items(L168), _lit(L172), _doc(L180), _pascal(L187) (+8) | 8 |
| `scripts/gen_plugin_api_docs.py` | 72 | — | render(L45), check(L55), main(L63) | 1 |
| `scripts/gen_serve_handler_ledger.py` | 228 | — | _surface_gates(L55), _collect(L69), _facts(L116), _rpc_row(L132), _http_row(L145), rows(L150) (+5) | 9 |
| `scripts/generate_conformance_vectors.py` | 266 | — | corpus(L126), _oracles(L140), _expect_for(L186), _oracle_commit(L191), generate(L206), main(L251) | 4 |
| `scripts/generate_icons.py` | 1013 | IconArt(L297-317) | appx_scaled(L180), appx_targets(L185), _appx_check_sizes(L205), girl_path(L320), girl_bbox(L332), girl_layer(L344) (+26) | 0 |
| `scripts/install_root_lint.py` | 227 | — | production_files(L51), _name(L61), _is_pardir(L66), climb(L70), _script_only_branches(L100), _module_level(L111) (+9) | 1 |
| `scripts/iso-certify.py` | 626 | ScratchDashboard(L132-210), WSClient(L214-262) | percentile(L71), summarize(L84), free_port(L94), seed_scratch_home(L101), drive_heavy_turn(L266), warmup_serving(L351) (+4) | 1 |
| `scripts/keystroke_diagnostic.py` | 81 | — | _header(L46), _render_text(L55), main(L59) | 0 |
| `scripts/lint_diff.py` | 210 | — | _load_json(L29), _normalize_ruff(L42), _normalize_ty(L66), _key(L84), _diff(L91), _rule_counts(L107) (+3) | 0 |
| `scripts/micro_compaction_report.py` | 172 | — | default_log(L46), load(L51), pct(L74), fmt(L81), report(L85), main(L156) | 0 |
| `scripts/move/build_chunk.py` | 368 | Failure(L48-49) | run(L52), git(L64), last_line(L68), resolve_interpreters(L73), tool_env(L115), interpreters_file(L126) (+9) | 0 |
| `scripts/move/exclusions.py` | 140 | — | anchor_spans(L120) | 0 |
| `scripts/move/generate_shims.py` | 262 | — | _old_module(L100), generated(L107), attributes(L137), strays(L147), _is_shim(L166), missing_startup_files(L171) (+4) | 3 |
| `scripts/move/migrate_branch.py` | 643 | Stop(L57-58), Chunk(L62-66) | git(L69), out(L77), is_ancestor(L81), state_dir(L85), load_state(L89), save_state(L94) (+32) | 0 |
| `scripts/move/pieces.py` | 146 | _Piece(L19-27) | text_of(L30), _collect(L38), _decode(L69), respell(L96), _piece_at(L120), _spellable(L129) (+1) | 0 |
| `scripts/move/renames.py` | 199 | MovedPaths(L35-98) | current_name(L13), emptied_folders(L23), renamed_paths(L101), moved_modules(L139), module_renames(L152), config_keys(L165) (+3) | 0 |
| `scripts/move/rewrite_docs.py` | 666 | Plan(L108-166), Stats(L194-208) | _config_stem(L81), _defined_names(L172), rewrite_text(L214), _mentions(L231), _rewrite_line(L236), _first_segment_moved(L263) (+26) | 0 |
| `scripts/move/rewrite_imports.py` | 960 | Plan(L67-162), Result(L166-172), _Rewriter(L175-562) | _commas(L565), _with_noqa(L571), _with_text(L583), _code(L594), _literal_text(L598), _mentions_old(L606) (+22) | 0 |
| `scripts/move/rewrite_toml.py` | 198 | — | rewrite_pyproject(L29), _rewrite_line(L76), _startup_span(L90), _rewrite_startup(L107), _wrapped(L137), _generated_paths(L155) (+2) | 0 |
| `scripts/move/sinks.py` | 916 | Sink(L63-68), _Pending(L72-79), Findings(L83-103), SinkFinder(L219-865) | helper_parameters(L106), _sink_params(L123), _sys_modules_lookups(L151), _only_fed(L168), _callee_name(L177), _ast_fromlist_names(L181) (+10) | 0 |
| `scripts/observability/gateway_health_export_probe.py` | 92 | — | main(L20) | 3 |
| `scripts/observability/otel_capture_collector.py` | 59 | CaptureHandler(L18-39) | main(L42) | 0 |
| `scripts/probe_active_session_exclusivity.py` | 193 | Gateway(L43-110) | registry(L113), main(L121) | 0 |
| `scripts/profile-tui.py` | 625 | — | pick_longest_session(L65), drain(L75), hold_key(L93), summarize(L110), pct(L138), format_report(L146) (+6) | 2 |
| `scripts/release.py` | 865 | — | git(L34), git_result(L48), list_remotes(L59), dispatch_desktop_build(L67), _default_branch(L106), resolve_push_remote(L121) (+15) | 8 |
| `scripts/releases/authors.py` | 79 | — | _load_contributor_dir(L22), mapped_login(L53), resolve_author(L61) | 1 |
| `scripts/releases/authors_legacy.py` | 2043 | — | — | 0 |
| `scripts/releases/bundle_env.py` | 42 | — | validate(L14), parse_assignments(L25), decode(L41) | 0 |
| `scripts/releases/channel_build.py` | 331 | — | dispatch_command(L26), prepare_build(L68), maintainer_authorizer(L102), configured_publisher(L126), cmd_channel(L158), _bootstrap_file(L222) (+2) | 7 |
| `scripts/releases/channel_disposable.py` | 170 | — | probe(L24), require_receiver_scope(L52), allocate_receivers(L58), allocate(L87), main(L139) | 7 |
| `scripts/releases/channel_publish.py` | 258 | — | read_request(L20), require_success(L30), receiver_request(L40), admit(L57), _metadata(L84), assemble(L99) (+3) | 10 |
| `scripts/releases/channel_releases.py` | 486 | — | select_channel(L23), product_identity(L35), read_native_receipts(L49), match_accepted_packages(L79), canary_windows_version(L103), admit_transaction(L116) (+9) | 11 |
| `scripts/releases/channels.py` | 497 | ChannelConflict(L21-22), PublicVisibilityError(L25-26), R2ChannelStore(L29-92), ChannelPublisher(L104-497) | preview_identity(L95) | 9 |
| `scripts/releases/commit_build.py` | 355 | — | require_commit(L16), output(L22), require_pushed(L26), version_at(L37), _controller(L46), admit(L67) (+11) | 6 |
| `scripts/releases/darwin.py` | 236 | — | _darwin_feed(L15), parse_mac_feed(L27), mac_feed_references(L66), merge_mac_feeds(L80), publish_mac_feed(L139), finalize(L179) | 4 |
| `scripts/releases/desktop_targets.py` | 14 | — | — | 0 |
| `scripts/releases/dispatch_log.py` | 205 | — | _text(L20), _flag(L24), bundle_env(L28), _all_jobs(L38), describe(L52), release_command(L97) (+4) | 5 |
| `scripts/releases/distance.py` | 41 | NoReleaseTag(L19-20) | _git(L15), dev_version(L23) | 1 |
| `scripts/releases/docker.py` | 315 | DockerReleaseError(L20-21) | require_stable_tag(L24), is_canary_image_tag(L32), require_release_image_tag(L40), build_manifest(L48), parse_manifest(L71), verify_manifest(L95) (+12) | 3 |
| `scripts/releases/downloads_page.py` | 340 | — | parse_assets(L76), table_rows(L96), filter_names_for_version(L121), smoke_rows(L136), smoke_markdown(L142), _table(L148) (+9) | 4 |
| `scripts/releases/draft_warning.py` | 59 | — | draft_body(L25), strip_draft_warning(L32) | 0 |
| `scripts/releases/entrypoint.py` | 750 | ReleaseRefused(L33-34) | _git(L37), _claims(L41), _claim_commit(L60), _refresh_claims(L64), _require_release_line(L71), _claim_collision(L77) (+35) | 5 |
| `scripts/releases/handoff.py` | 347 | MissingReceipt(L16-17) | validate_identity(L20), validate_commit_identity(L36), validate_receipt_files(L43), receipt_name(L62), validate_receipt(L66), validate_commit_receipt(L74) (+17) | 6 |
| `scripts/releases/job_groups.py` | 116 | — | parse_jobs(L43), selects_all(L66), gating_jobs(L71), phase_jobs(L76), main(L107) | 0 |
| `scripts/releases/lanes.py` | 307 | Lane(L21-24) | select(L150), require_allowed(L164), _known(L175), parse_list(L183), effective(L190), flags(L197) (+10) | 0 |
| `scripts/releases/linux.py` | 790 | ArchEvidence(L38-45), ChannelAuthority(L49-64), AdmissionResult(L68-72) | linux_feed_spec(L75), is_linux_feed_key(L94), _is_valid_sha512(L99), _is_positive_int(L109), _validate_feed_entry(L113), parse_linux_feed(L135) (+26) | 4 |
| `scripts/releases/pick_tags.py` | 52 | — | _git(L9), pick_tags(L13), main(L42) | 0 |
| `scripts/releases/progress.py` | 78 | — | log(L19), notice(L23), warning(L27), error(L31), group(L36), describe_command(L50) (+1) | 0 |
| `scripts/releases/r2.py` | 1574 | R2RequestError(L160-163), Response(L166-176), _TimeBudget(L231-233), _BudgetedSocketReader(L275-294), _BudgetedResponse(L297-302), _TransferMismatch(L463-464) (+1) | content_type_for(L31), rfc3986_encode(L52), canonical_query(L63), _header_value(L71), canonical_request(L78), string_to_sign(L100) (+62) | 6 |
| `scripts/releases/r2_multipart.py` | 419 | _DownloadCancelled(L21-22), _RangedSlotPool(L25-61) | _close_inside_slot(L67), _validate_content_range(L78), _stream_range_into(L88), _fetch_chunk_zero(L116), _fetch_part(L184), _download_remaining_parts(L242) (+3) | 1 |
| `scripts/releases/r2_scope.py` | 100 | R2Scope(L20-78) | require_run(L13), channel_public_base(L81) | 2 |
| `scripts/releases/semver.py` | 47 | — | is_canary_version(L16), is_stable_version(L23), is_valid_version(L28), is_release_version(L33), _core(L38), compare(L42) | 1 |
| `scripts/releases/sequencer.py` | 702 | — | _key(L31), plan(L36), output(L107), _pages(L111), _release_rows(L118), _workflow_runs(L127) (+15) | 5 |
| `scripts/releases/signature_cache.py` | 411 | CacheStats(L63-69) | _platform(L72), required_files_for_target(L78), target_prefix(L82), _production_credentials(L87), _list_production_keys(L99), _remote_entries(L117) (+8) | 2 |
| `scripts/releases/stable.py` | 1323 | — | release_line_refspecs(L41), release_line_contains(L47), admit_claim(L57), require_stable_identity(L77), is_canary_claim(L83), is_commit_claim(L90) (+64) | 11 |
| `scripts/releases/stamping.py` | 87 | — | _rewrite(L16), stamp(L27), validate_bootstrap_version(L65), main(L78) | 0 |
| `scripts/releases/store.py` | 514 | StoreError(L119-120), _ReconcileSession(L309-315), _Refused(L358-359) | _cli_run(L123), _submission(L130), _key(L149), _notes(L155), _is_abandoned(L165), submit(L179) (+12) | 1 |
| `scripts/releases/upload_summary.py` | 81 | — | note(L19), rows(L30), render(L44), flush(L55), main(L71) | 1 |
| `scripts/releases/versioning.py` | 213 | — | published_channel_identity(L23), published_release_identity(L47), published_stable_identity(L71), published_stable_version(L90), _gh(L96), version_from_tag(L100) (+9) | 4 |
| `scripts/releases/waiver.py` | 306 | Caller(L45-59) | waiver_ref(L89), parse_waiver_ref(L93), caller_of(L101), _kind(L106), leg_of(L111), excuse(L117) (+13) | 2 |
| `scripts/releases/workflow_jobs.py` | 170 | Kind(L39-43), Job(L47-57) | jobs_of(L61), needs(L71), aggregator(L76), _kind(L80), _job(L90), root(L104) (+7) | 0 |
| `scripts/render-builds-table.py` | 665 | — | render_tables(L79), render_pending(L106), commit_expected_rows(L147), _validated_commit_inputs(L171), commit_entries(L180), render_commit_summary(L214) (+17) | 9 |
| `scripts/run_tests/__init__.py` | 10 | — | — | 0 |
| `scripts/run_tests/precompile.py` | 69 | — | plain_sources(L40), read_paths(L48), main(L53) | 0 |
| `scripts/run_tests_fork_child.py` | 75 | — | run(L31), _become_main_process(L60) | 0 |
| `scripts/run_tests_launch.py` | 193 | _ForkServer(L50-55), _ForkedPytest(L108-147) | _start_fork_server(L62), _fork_server_for_run(L80), start_forked(L92), forked_exit_status(L97), start_pytest(L150) | 1 |
| `scripts/run_tests_parallel.py` | 1829 | — | _sweep_killed_run_roots(L71), _rmtree_force(L83), _runner_scratch_root(L93), _split_pathspec(L174), _apply_pytest_ignores(L215), _select_files(L262) (+39) | 3 |
| `scripts/run_tests_pooled.py` | 505 | FileOutcome(L51-58) | _rel_posix(L61), _is_killed_or_timed_out(L68), _uses_module_reload(L82), needs_isolation(L125), sort_batch_for_pytest(L137), _dir_affinity_key(L142) (+11) | 0 |
| `scripts/scan_plugin_payloads.py` | 217 | — | _magic_kind(L66), _is_source_member(L80), _archive_problem(L91), _single_stream_problem(L129), _file_problem(L154), _shipped_files(L175) (+2) | 0 |
| `scripts/smoke_nemo_relay_shared_metrics.py` | 976 | _ModelHandler(L48-233) | _resolve_hermes_executable(L31), _arguments(L236), _stop_auto_started_gateway(L259), _write_config(L284), expected_update_stages(L333), _validate_exact_rows(L341) (+9) | 1 |
| `scripts/termux/build.py` | 73 | — | main(L21) | 2 |
| `scripts/termux/build_environment.py` | 79 | — | prepare_tools(L14), application(L27), assemble(L37), main(L56) | 3 |
| `scripts/termux/build_wheels.py` | 415 | — | parse_args(L32), normalize_reqs(L43), load_entries(L73), write_reqs_file(L84), safe_extract(L102), _dist_version(L130) (+8) | 1 |
| `scripts/termux/deb_version.py` | 91 | — | _match_tag(L31), deb_version_for_tag(L41), release_version_for_tag(L51), channel_for_tag(L62), main(L73) | 0 |
| `scripts/termux/launchers.py` | 62 | — | write_maintainer_scripts(L12), main(L51) | 1 |
| `scripts/termux/payload_facts.py` | 48 | — | write_facts(L14) | 5 |
| `scripts/termux/python_linkage.py` | 87 | — | link_extension(L19), repair_wheel(L48) | 1 |
| `scripts/termux/retag_wheel.py` | 287 | RetagError(L40-41) | record_hash(L44), parse_wheel_filename(L49), _read_metadata(L65), _validate(L89), retag_wheel(L151), self_check(L221) (+1) | 0 |
| `scripts/termux/stage_apt_repo.py` | 563 | StageError(L47-48) | die(L51), read_ar_entries(L60), deb_control_fields_and_bytes(L78), deb_control_fields(L130), _parse_debian_control(L136), _order_char(L156) (+10) | 2 |
| `scripts/termux/stage_runtime_libs.py` | 232 | StageError(L50-51), _LibDeb(L54-65) | _sha256_file(L68), _table_sha256(L76), _cache_valid(L82), _work_dir(L109), download_path(L113), _ensure_extracted(L118) (+2) | 4 |
| `scripts/termux/validate_installed.py` | 151 | — | run(L15), stop_child_tree(L23), tui_smoke(L41), validate_update_refusal(L82), main(L93) | 2 |
| `scripts/termux/wheelhouse_cache.py` | 105 | — | build_identity(L11), _sha256(L30), write_manifest(L35), is_usable(L54), main(L80) | 0 |
| `scripts/tool_store_pins.py` | 63 | — | _setup_uv(L24), main(L30) | 7 |
| `scripts/validate_plugin_catalog.py` | 417 | — | _is_allowed_image_url(L100), _is_nonempty_str(L106), _repo_host(L110), _is_docs_url(L114), _check_page_fields(L124), _check_requires_hermes(L148) (+7) | 0 |
| `scripts/verify-bootstrap-version-stamp.py` | 202 | — | _git_exe(L50), _fail(L76), _git(L80), verify_stamp(L92), _read_install_stamp(L166), main(L179) | 0 |
| `scripts/write_install_stamp.py` | 357 | — | _run_git(L66), _resolve_commit_from_env(L79), _resolve_commit_from_git(L84), _resolve_branch_from_env(L88), _resolve_branch_from_git(L92), _resolve_commit_date_from_git(L97) (+5) | 4 |

## Package: `persistence` (170 files, 54,682 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `persistence/__init__.py` | 140 | — | — | 11 |
| `persistence/authority/__init__.py` | 1 | — | — | 0 |
| `persistence/authority/admissions.py` | 404 | AdmissionIntent(L52-57), AdmissionStatus(L60-66), AdmissionOutcome(L69-78), AnyHead(L81-84), AdmissionRecord(L92-111), ClaimedAdmission(L115-119) (+12) | raise_gate(L149), steer_replayed(L238) | 3 |
| `persistence/authority/bindings.py` | 354 | NewSessionBinding(L115-156), SessionBinding(L160-176), ReservedBinding(L180-184), LocalLineage(L188-192), BindingMarks(L196-201), LegacyAdoptionScan(L205-209) (+3) | local_session_id(L46), cron_request_id(L52), cron_run_from_request(L57), legacy_cron_run_job(L72), api_generation_id(L78), room_session_id(L85) (+3) | 3 |
| `persistence/authority/coordination.py` | 684 | HandoffStatus(L249-255), HandoffState(L259-264), PendingHandoff(L268-274), OwnerStamp(L278-282), RecordedOwner(L286-290), OrphanCompletion(L294-299) (+12) | turn_lease_holder_pid(L136), _raw_flood_wait(L145), is_flood_error(L155), _flood_wait_seconds(L161), flood_not_before(L176), _notify(L185) (+1) | 3 |
| `persistence/authority/runtime.py` | 704 | ChatPickParams(L103-110), _Command(L124-132), ModelPick(L136-144), Branch(L148-164), ReasoningPick(L168-175), Workspace(L179-184) (+29) | _text(L81), _reasoning_level(L87), mutation_receipt_key(L93), chat_pick_key(L113), parse_project_membership(L301), _editor_fingerprint(L345) (+7) | 5 |
| `persistence/authority/subagents.py` | 296 | SubagentState(L51-60), SubagentRecord(L65-82), SubagentWrite(L86-95), SubagentLimits(L99-103), SubagentRecovery(L107-113), AutoResumeClaim(L117-121) (+6) | parent_superseded_note(L176) | 2 |
| `persistence/authority/vocabulary.py` | 84 | OwnerRule(L51-56) | admission_fingerprint(L62), retry_input(L74) | 0 |
| `persistence/conversation/__init__.py` | 1 | — | — | 0 |
| `persistence/conversation/lineage.py` | 161 | CompressionChild(L23-38), LineageAdoption(L42-52), LineageRepository(L56-161) | — | 3 |
| `persistence/conversation/messages.py` | 1223 | TranscriptView(L98-103), ReplaceMode(L106-114), NewMessage(L138-216), RowStamp(L220-228), RowDisposition(L231-236), RowOutcome(L240-262) (+39) | _live_or_column(L117), _count(L122), _json_text(L127), batch_progress(L293), stamp_live(L373), _same(L574) | 3 |
| `persistence/conversation/search.py` | 119 | SearchSort(L48-53), SearchContext(L57-61), SearchHit(L65-77), SearchIndexRebuildStatus(L81-94), SessionSearch(L98-119) | — | 1 |
| `persistence/conversation/sessions.py` | 1326 | TitleConflict(L279-286), CanonicalTitleLocked(L289-298), SessionExists(L301-309), RecentBrowseTimeout(L312-315), SessionLineageKind(L321-327), TitleSource(L330-335) (+34) | is_automatic_end_reason(L200), is_explicit_close_reason(L205), bound_activity_description(L210), normalize_activity_provenance(L218), workspace_key(L224), parse_model_config(L229) (+3) | 3 |
| `persistence/conversation/usage.py` | 262 | BillingRoute(L39-45), TokenCounts(L49-61), UsageDelta(L65-84), RouteUsage(L88-92), UsageTotalsQuery(L96-104), UsageTotals(L108-112) (+4) | — | 1 |
| `persistence/core/__init__.py` | 1 | — | — | 0 |
| `persistence/core/admin.py` | 298 | AdminUnsupported(L31-35), HealthCheckUnavailable(L38-39), SessionRecoveryError(L42-43), SessionRecoverySafetyError(L46-47), SessionRecoverySourceError(L50-51), AdminLockHandle(L54-55) (+3) | — | 0 |
| `persistence/core/aio.py` | 88 | AwaitableRepository(L29-50), AwaitableStore(L79-88) | _complete(L53), _refusal(L60), _repository_protocols(L72) | 1 |
| `persistence/core/artifacts.py` | 68 | SessionArtifacts(L36-68) | _is_dump_of(L26) | 1 |
| `persistence/core/backend.py` | 104 | PersistenceStore(L43-77), PersistenceBackend(L81-104) | — | 20 |
| `persistence/core/canonical.py` | 28 | — | canonical_dumps(L16), canonical_json(L21) | 1 |
| `persistence/core/capabilities.py` | 31 | PersistenceCapabilities(L14-31) | — | 0 |
| `persistence/core/context.py` | 50 | ProfileScope(L29-50) | _canonical_dir(L15), canonical_home_key(L23) | 0 |
| `persistence/core/conventions.py` | 78 | RowVisibility(L30-35), _StoredInstant(L45-54) | ensure_utc(L38), _instant_from_epoch(L57), stored_instant(L63) | 0 |
| `persistence/core/errors.py` | 398 | PersistenceError(L69-72), NotFound(L75-84), SessionRowMissing(L87-94), Conflict(L97-103), _SessionConflict(L106-114), CompressionClosed(L117-131) (+32) | _one_line(L327), busy_refusal(L396) | 1 |
| `persistence/core/fences.py` | 14 | — | — | 0 |
| `persistence/core/health.py` | 36 | StorageState(L13-17), StorageProbe(L21-25), StorageHealth(L29-36) | — | 0 |
| `persistence/core/identity.py` | 59 | PageRequest(L43-51), Page(L55-59) | — | 0 |
| `persistence/core/keys.py` | 29 | — | profile_from_session_key_namespace(L13), session_key_profile(L21) | 0 |
| `persistence/gateway/__init__.py` | 1 | — | — | 0 |
| `persistence/gateway/hosted_rooms.py` | 881 | _OneMessage(L130-134), HostedRoomError(L137-138), HostedRoomRefusal(L141-142), RoomNotFoundError(L145-146), RoomHistoryExpiredError(L149-152), RoomConflictError(L155-156) (+48) | grant_digest(L112), room_grant_hard_expiry(L117), _task_identifier(L273) | 3 |
| `persistence/gateway/routing.py` | 390 | TopicAlreadyLinked(L74-79), TopicBinding(L83-94), RecoveredPeerSession(L98-102), OrphanReport(L106-118), NeverActiveSession(L122-131), NeverActivePrune(L135-142) (+2) | route_namespace(L62), normalize_topic_profile_name(L68), _route(L161), gateway_runtime(L170), resume_route(L201) | 4 |
| `persistence/housekeeping/__init__.py` | 1 | — | — | 0 |
| `persistence/housekeeping/maintenance.py` | 414 | PruneCriteria(L96-123), PruneCandidate(L127-138), PruneResult(L142-146), PruneReclaimEstimate(L150-156), SessionExportRow(L160-239), SessionExport(L243-247) (+7) | — | 2 |
| `persistence/housekeeping/profile_identity.py` | 93 | ProfileIdentityCollision(L34-39), ProfileRekeyCounts(L47-65), ProfilePurgeCounts(L69-80), ProfileIdentityRepository(L84-93) | profile_namespace(L29), _present(L42) | 1 |
| `persistence/housekeeping/state_meta.py` | 53 | StateMetaEntry(L25-29), StateMetaRepository(L33-53) | — | 0 |
| `persistence/sqlite/__init__.py` | 41 | — | __getattr__(L30) | 2 |
| `persistence/sqlite/_backend.py` | 349 | SQLiteBackend(L185-313), SQLiteStore(L316-349) | register_repository(L99), _store_error(L115), translated(L136), _store_executor(L158), _home_bound(L167) | 8 |
| `persistence/sqlite/_dashboard_procs.py` | 14 | — | _dashboard_subcommand_index(L4), _is_ephemeral_port_zero_backend(L8) | 0 |
| `persistence/sqlite/_holder.py` | 1659 | StoreHolder(L233-1659) | _ensure_test_isolation(L101), _secure_state_db_files(L134), _close_time_checkpoint_configurable(L202), _foreign_state_db_holders(L210), set_token_delta_applier(L221), _apply_token_delta(L227) | 20 |
| `persistence/sqlite/_registry.py` | 517 | _TeardownBarrier(L49-65), _Generation(L68-78) | _open_holder(L102), _teardown(L109), _close_quietly(L116), _path_lifecycle_lock_locked(L129), _admit_teardown_locked(L138), _finish_teardown(L152) (+14) | 4 |
| `persistence/sqlite/_schema.py` | 1990 | — | _meta_row(L56), _delete_meta(L61), _positive_int(L65), next_title_in_lineage(L75), _holder_cmdline(L107), _legacy_inline_reinsert_sql(L201) (+66) | 11 |
| `persistence/sqlite/_schema_ddl.py` | 1165 | — | _sql_literal(L15), _sql_json_extract(L24), _non_continuation_child_sql(L34), _legacy_reset_child_sql(L59), _ephemeral_child_sql(L74), _first_segments_not_marked_with_their_parent(L88) (+14) | 2 |
| `persistence/sqlite/_state/__init__.py` | 2 | — | — | 0 |
| `persistence/sqlite/_state/common.py` | 407 | — | escape_like(L27), _shape_preview(L33), is_automatic_end_reason(L68), stat_db_file_identity(L77), _ended_by_compression(L87), _placeholders(L91) (+14) | 2 |
| `persistence/sqlite/_state/dbfile.py` | 964 | RetiredGenerationCaptureError(L542-543) | _prepare_connection_retirement(L37), _is_operator_store_link(L86), refuse_planted_state_db_link(L101), _chmod_pinned_inode(L115), _pread_db_range(L147), header_probes_under(L184) (+32) | 9 |
| `persistence/sqlite/_state/errors.py` | 201 | CompressionSessionClosedError(L49-57), CompressionSessionBusyError(L60-61), SessionCompressionInProgressError(L64-68), PruneRowUnresolvedError(L71-73), PruneRowStaleError(L76-81), HeldRowRewrittenError(L84-89) (+5) | _is_no_more_rows(L20), is_transient_sqlite_error(L26), is_malformed_schema_error(L34), classify_persistence_error(L183) | 1 |
| `persistence/sqlite/_state/guard.py` | 179 | — | _real_platform_state_root(L26), _running_under_pytest(L54), _process_looks_like_pytest(L76), _has_pytest_ancestor(L98), _in_test_context(L121), _is_production_state_db(L126) (+3) | 0 |
| `persistence/sqlite/_state/health.py` | 114 | — | _key(L45), is_structural_corruption_error(L49), mark_storage_corrupt(L60), note_storage_error(L75), storage_state(L83), storage_corrupt_reason(L89) (+1) | 2 |
| `persistence/sqlite/_state/holders.py` | 658 | — | read_only_db_uri(L27), _read_proc_argv(L45), describe_holder_pid(L60), _looks_like_python_executable(L72), _python_execution_target(L81), _looks_like_hermes(L122) (+16) | 4 |
| `persistence/sqlite/_state/keys.py` | 91 | — | cron_request_id(L19), prefix_range(L24), cron_request_range(L30), cron_run_from_request(L35), legacy_cron_run_job(L55), admission_fingerprint(L61) (+3) | 0 |
| `persistence/sqlite/_state/lockguard.py` | 204 | — | supported(L85), _flock(L89), _ofd_lock(L95), _identity(L106), own_descriptors(L114), _own_fds_for(L135) (+3) | 0 |
| `persistence/sqlite/_state/lockowners.py` | 124 | — | _describe_range(L35), parse_proc_locks(L49), state_db_write_lock_holders(L81), log_write_lock_holders(L115) | 1 |
| `persistence/sqlite/_state/readpool.py` | 298 | _PathReadBudget(L150-244) | _proc_fd_targets(L75), _open_fd_count(L87), _fd_soft_limit(L99), _fd_headroom_ok(L121), _reclaim_idle_read_conn_anywhere(L142), _read_budget_key(L253) (+2) | 1 |
| `persistence/sqlite/_state/repair.py` | 1232 | _ProbeFailure(L770-780) | _sidecars(L85), _read_offline(L90), _claim_repair_attempt(L108), _open_lock_file(L118), _msvcrt_lock(L129), _try_lock_nonblocking(L135) (+51) | 10 |
| `persistence/sqlite/_state/write.py` | 118 | WriterMutexTimeout(L18-29) | write_site(L35), _describe_code(L52), describe_site(L57), writer_mutex_until(L67), _log_writer_owner(L89), maintain_after_commit(L112) | 0 |
| `persistence/sqlite/admin/__init__.py` | 12 | — | — | 2 |
| `persistence/sqlite/admin/_backup.py` | 767 | _SQLiteBackupTimeout(L41-42), _SQLiteBackupRestarted(L51-52), _CopyRate(L75-82), _OffThreadCopy(L149-174), _PrePublishFailed(L500-502), BackupAdmin(L621-767) | _close_quietly(L45), _uses_wal(L68), _stepped_attempt(L85), _stepped_rollback_journal_copy(L115), _wal_copy_until_deadline(L133), _safe_copy_db(L177) (+11) | 6 |
| `persistence/sqlite/admin/_base.py` | 54 | AdminFile(L16-54) | — | 4 |
| `persistence/sqlite/admin/_doctor.py` | 320 | SQLiteRepairGuard(L111-120), DoctorAdmin(L123-320) | _install_integrity_check_lease(L49), _header_mode(L77), _refusal(L86), _watcher_mtime_ns(L98), _newest_mtime_ns(L106) | 10 |
| `persistence/sqlite/admin/_lost_and_found.py` | 888 | LostAndFoundError(L98-99), LayoutEvidence(L543-567) | _parse_sqlite3_cli_version(L102), find_sqlite3_cli_refusal(L119), find_sqlite3_cli(L125), _cli_supports_recover(L162), run_cli_lost_and_found_recover(L185), _cli_recover_attempts(L215) (+30) | 4 |
| `persistence/sqlite/admin/_maintenance.py` | 758 | _TeardownProgress(L71-87), _VacuumProgress(L91-102), _HolderWatch(L105-139), _FtsStorageOptimizer(L142-619), MaintenanceAdmin(L622-758) | _optimize_fts(L42), _try_checkpoint(L63) | 9 |
| `persistence/sqlite/admin/_reconcile.py` | 549 | BrowseBudgetExceeded(L226-227), _Budget(L230-256), _LaggingStoreDamaged(L300-305), _SiblingStillBusy(L356-357) | schema_drift_reason(L31), _reconcile_snapshot(L37), _require_history_tables(L65), _reconcile_locked(L71), canonical_home(L119), _canonical_hermes_home(L123) (+16) | 10 |
| `persistence/sqlite/admin/_recovery.py` | 1272 | _RowidRangeSalvage(L481-577) | _sidecar_path(L65), _resolved_output_path(L69), _validate_paths(L74), _source_fingerprint(L102), _format_bytes(L112), _same_filesystem(L122) (+39) | 10 |
| `persistence/sqlite/admin/_schema_history.py` | 280 | _TableHistory(L37-43) | _apply(L46), declared_snapshots(L55), current_declared_columns(L67), reachable_physical_layouts(L71) | 0 |
| `persistence/sqlite/admin/profile_repair.py` | 550 | SQLiteProfileRepairAdmin(L170-550) | _rekey_origin_json(L42), _rekey_routing_entry(L51), _rekey_routing_rows(L68), _rekey_meta_receipts(L95), _stored_profile(L128), _table_columns(L134) (+2) | 11 |
| `persistence/sqlite/admin/store.py` | 14 | SQLiteStoreAdmin(L13-14) | — | 3 |
| `persistence/sqlite/authority/_admission_media.py` | 128 | — | _held_media_paths(L25), _history_mentions(L50), history_mentions(L74), unheld_media(L87), settled_media(L98), record_retired_media(L111) (+2) | 3 |
| `persistence/sqlite/authority/_admission_owner.py` | 390 | — | authorize_admission(L51), _replace_queued(L68), _fold_queued(L78), _admit_target(L99), _one_target(L108), _retry_rewrite(L123) (+15) | 11 |
| `persistence/sqlite/authority/_admission_store.py` | 442 | — | admit_session_input(L63), get_session_admission(L111), find_session_admission(L117), list_session_admissions(L124), latest_session_admission(L136), claim_session_input(L155) (+11) | 7 |
| `persistence/sqlite/authority/_binding_api.py` | 123 | — | declared_session(L17), bind_api(L28), _heal_replacement(L106), api_binding_receipt(L117) | 7 |
| `persistence/sqlite/authority/_binding_history.py` | 116 | — | _history_row(L18), _owner_user(L26), import_history_control(L31), authorize_history(L38), history_binding(L64), same_history_owner(L69) (+2) | 3 |
| `persistence/sqlite/authority/_local.py` | 461 | — | commit_local_session(L26), _row_cwd(L91), _row_project_id(L103), release_handed_off_receipts(L113), local_receipt(L128), binding_record(L143) (+21) | 18 |
| `persistence/sqlite/authority/_local_migration.py` | 50 | — | bind_legacy_target(L13) | 8 |
| `persistence/sqlite/authority/_mutation.py` | 292 | — | authorize_write(L24), mutate_runtime_session(L34), apply_action(L118), _delete(L178), _rewind(L185), _summarized_by_compaction(L219) (+2) | 20 |
| `persistence/sqlite/authority/_mutation_publish.py` | 188 | — | _profile_from_session_key(L19), compress_in_transaction(L33), _branch_boundary(L60), _child_policy(L82), branch_in_transaction(L100), reset_in_transaction(L155) | 15 |
| `persistence/sqlite/authority/_runtime.py` | 307 | — | _typed(L54), refused(L69), _text(L84), _sqlite_text(L94), _sqlite_payload_json(L110), _epoch(L125) (+17) | 9 |
| `persistence/sqlite/authority/_runtime_ends.py` | 198 | — | _profile_home_of(L13), _assert_profile_unowned(L24), begin_runtime_epoch(L55), current_epoch(L71), _persist_close(L79), forget_persisted_close(L89) (+6) | 7 |
| `persistence/sqlite/authority/_runtime_guards.py` | 135 | — | _ended_by_compression(L13), require_not_executing(L17), _require_transcript_unleased(L32), require_target_advanceable(L42), require_idle(L51), _continuation_edges(L63) (+2) | 8 |
| `persistence/sqlite/authority/_runtime_picks.py` | 286 | — | local_snapshot(L15), validate_prepared(L29), _commit_policy(L38), model_in_transaction(L50), reasoning_in_transaction(L74), workspace_in_transaction(L90) (+13) | 6 |
| `persistence/sqlite/authority/_runtime_retirement.py` | 88 | — | retired_session(L11), first_generation(L17), keep_passed_fences(L38), has_mutation_receipt(L55), delete_in_transaction(L64), expiring_retirements(L81) | 6 |
| `persistence/sqlite/authority/admissions.py` | 255 | SQLiteAdmissionRepository(L53-252) | _record(L42), _claimed(L48) | 6 |
| `persistence/sqlite/authority/bindings.py` | 178 | SQLiteSessionBindingRepository(L48-175) | _new_receipt(L36) | 9 |
| `persistence/sqlite/authority/coordination.py` | 819 | SQLiteCoordinationRepository(L134-816) | _require_settled(L58), _claim_lease_row(L75), _replay_pending(L93), _past_replay_age(L114), _json_object(L120), _exhausted_warning(L128) | 14 |
| `persistence/sqlite/authority/runtime.py` | 228 | SQLiteSessionRuntimeRepository(L75-225) | _derive(L45), _mutation_call(L54), _legacy_prepared(L61), _chat_params(L70) | 8 |
| `persistence/sqlite/authority/subagents.py` | 532 | _RouteMoved(L190-191), SubagentLedgerVerbs(L198-532) | _record(L59), _row(L66), _rows(L71), _upsert(L75), _apply_limits(L88), _note(L99) (+9) | 6 |
| `persistence/sqlite/conversation/__init__.py` | 1 | — | — | 0 |
| `persistence/sqlite/conversation/_errors.py` | 64 | — | refusals(L29) | 8 |
| `persistence/sqlite/conversation/_store/__init__.py` | 1 | — | — | 0 |
| `persistence/sqlite/conversation/_store/api_content.py` | 61 | — | set_latest_user_api_content(L10), set_message_api_content(L35) | 3 |
| `persistence/sqlite/conversation/_store/compaction_display.py` | 43 | — | not_a_later_tool_copy_sql(L14), later_tool_copy_ids(L23) | 3 |
| `persistence/sqlite/conversation/_store/compression.py` | 795 | — | _cooldown_row(L64), _walk_compression_chain(L82), stamp_compression_ancestors(L123), reopen_if_explicitly_closed(L161), stamp_legacy_compression_chains(L206), find_live_compression_child(L221) (+29) | 10 |
| `persistence/sqlite/conversation/_store/core.py` | 227 | SessionResumeTooLargeError(L19-30), SessionExportTooLargeError(L33-41) | _is_background_review_harness_message(L50), _strip_background_review_harness(L59), _is_stale_tool_call_marker_message(L86), _strip_stale_tool_call_markers(L95), _delete_unreferenced_system_prompts(L120), _session_row_dict(L128) (+2) | 3 |
| `persistence/sqlite/conversation/_store/coverage.py` | 489 | — | _text_of(L17), _holds_as_block(L28), _images_replaced(L41), _carried_tail_ids(L57), _index_held_dicts(L107), _claim_stored_copy(L128) (+13) | 7 |
| `persistence/sqlite/conversation/_store/detached_results.py` | 59 | — | append_delegation_delivery(L22), append_completion_note(L32), _append_detached_result(L40) | 4 |
| `persistence/sqlite/conversation/_store/gateway.py` | 34 | — | list_gateway_sessions(L11) | 3 |
| `persistence/sqlite/conversation/_store/identity.py` | 108 | — | _live_or_column(L12), _uid_list(L17), _uid_map(L25), _tool_call_uid_map(L37), _absorbed_uids_json(L41), _tool_call_uids_json(L46) (+6) | 3 |
| `persistence/sqlite/conversation/_store/legacy_refusal.py` | 294 | — | _discover_sql(L42), _meta(L62), _set_meta(L67), _is_refusal_boundary(L72), _is_final_reply(L80), _continued_parent_sql(L84) (+8) | 5 |
| `persistence/sqlite/conversation/_store/local.py` | 174 | — | _policy_target(L19), retire_local_receipts(L31), local_lineage_owner(L54), owned_lineage_ids(L69), local_conversation_ids(L77), local_lineage_index(L92) (+5) | 1 |
| `persistence/sqlite/conversation/_store/local_lineage.py` | 84 | — | validate_local_lineage(L11), _routed_entry(L40), _commit_local_target(L47), advance_local_target(L55) | 6 |
| `persistence/sqlite/conversation/_store/local_migration.py` | 20 | — | legacy_lineage_root(L11) | 1 |
| `persistence/sqlite/conversation/_store/media.py` | 37 | — | retire_media(L14), retire_spillover(L26) | 3 |
| `persistence/sqlite/conversation/_store/messages.py` | 1981 | — | _bump_conversation_generation(L44), _encode_content(L58), _decode_content(L81), _encode_display_metadata(L90), _decode_display_metadata(L108), _reasoning_json_text(L125) (+82) | 18 |
| `persistence/sqlite/conversation/_store/messages_sql.py` | 149 | — | _lineage_rows_sql(L56), _coerce_timestamp(L109), _parse_tool_calls(L121), _tool_calls_count(L131), _tool_calls_len(L135), _scrub_surrogates(L141) (+1) | 5 |
| `persistence/sqlite/conversation/_store/model_config.py` | 60 | — | update_conversation_model_config_value(L11), session_ids_with_model_config_key(L35), recent_model_config_key_ids(L44) | 3 |
| `persistence/sqlite/conversation/_store/mutation_transcript.py` | 42 | — | rewind_in_transaction(L9) | 3 |
| `persistence/sqlite/conversation/_store/portability.py` | 208 | — | _rich_select(L21), _compact_session_cols(L63), _rich_row(L76), _read_rows(L83), distinct_session_cwds(L89), list_cron_job_runs(L104) (+4) | 10 |
| `persistence/sqlite/conversation/_store/prompt_refresh.py` | 49 | — | request_prompt_refresh(L15), prompt_refresh_epoch(L35), count_sessions_with_stored_prompt(L44) | 1 |
| `persistence/sqlite/conversation/_store/prune_rewrite.py` | 270 | — | rewritten_held_row_ids(L23), held_row_mismatches(L47), rewrite_pruned_rows(L129) | 10 |
| `persistence/sqlite/conversation/_store/replayed_user.py` | 48 | — | _canonical_replayed_user_content(L10), _exact_replayed_user_clone_key(L19), _find_duplicate_replayed_user_message(L29) | 1 |
| `persistence/sqlite/conversation/_store/retirement.py` | 243 | — | retired_in(L17), create_conflict(L21), _compact_result(L34), retire_terminal_receipts(L49), retire_sessions(L97), retire_mutation_receipts(L122) (+6) | 6 |
| `persistence/sqlite/conversation/_store/rewind.py` | 226 | RewindTargetUnavailableError(L19-22), RewindPlan(L26-36), RewindOutcome(L40-45) | _user_indices(L48), _comparison_content(L53), retain_refused_turn_for_display(L60), _plan_refused_retention(L94), rewind_user_turn(L117), plan_user_turn_rewind(L172) | 5 |
| `persistence/sqlite/conversation/_store/rules.py` | 222 | — | lift_data_use(L34), stamp_message_uid(L41), _is_checkpoint_item(L59), _newest_checkpoint_carrier(L63), _sanitize_surrogates(L82), _localize(L110) (+5) | 1 |
| `persistence/sqlite/conversation/_store/search.py` | 921 | _BackfillProgress(L29-42), _RankProbeIoerr(L472-479) | _search_slow_ms(L45), _is_cjk(L116), _non_operator_tokens(L120), _quote_fts_tokens(L124), _like_params(L131), _strip_cjk_wildcards(L136) (+32) | 11 |
| `persistence/sqlite/conversation/_store/session_list.py` | 60 | — | project_compression_tips(L11) | 3 |
| `persistence/sqlite/conversation/_store/sessions.py` | 1936 | — | _delegate_from_json(L36), _parse_model_config(L72), _cwd_prefix_clause(L82), _workspace_key_clause(L93), _where_sql(L104), _session_filter_where(L128) (+68) | 17 |
| `persistence/sqlite/conversation/_store/sql_common.py` | 264 | — | escape_like(L28), _sql_ltrim_whitespace(L48), _sql_trim_whitespace(L52), _sql_starts_with(L56), _sql_after_marker(L61), _sql_preview_raw(L121) (+9) | 4 |
| `persistence/sqlite/conversation/_store/stored_reads.py` | 362 | — | _ids(L91), display_generations(L97), transcript_lineage_ids(L108), transcript_cursor_state(L126), transcript_display_index_complete(L141), transcript_handoff_rows(L152) (+11) | 11 |
| `persistence/sqlite/conversation/_store/telegram.py` | 67 | — | _normalize_telegram_topic_profile_name(L12), list_unlinked_telegram_sessions_for_user(L47) | 3 |
| `persistence/sqlite/conversation/_store/terminal.py` | 71 | — | encode_result(L23), load_result(L45), identity_key(L69) | 1 |
| `persistence/sqlite/conversation/_store/timeline.py` | 170 | — | _prompt_preview(L23), _snapshot(L45), _display_rows_sql(L56), _register_functions(L90), get_session_messages_around(L104), get_session_timeline(L144) | 4 |
| `persistence/sqlite/conversation/_store/titles.py` | 269 | — | bot_chat_title_released(L22), sanitize_title(L36), _is_compression_ancestor(L50), _set_session_title(L71), _set_session_title_in_transaction(L83), _resolve_title_conflict(L121) (+9) | 8 |
| `persistence/sqlite/conversation/_store/todo.py` | 113 | — | get_latest_todo_result(L14), _todo_copies(L91), _removed_todo_copies(L98), _todo_copy_removed(L111) | 4 |
| `persistence/sqlite/conversation/_store/transcript_repair.py` | 389 | — | transcript_row_snapshot(L48), stamp_inserted_row_snapshots(L72), _active_logical_message_row(L83), _active_uid_dedupe(L102), _same_as_stored(L142), resolve_and_repair_transcript_batch(L167) (+3) | 6 |
| `persistence/sqlite/conversation/_store/usage.py` | 317 | — | _token_update_sql(L14), update_session_billing_route(L79), update_token_counts(L101), _update_token_counts_in_transaction(L129), get_prompt_cache_clock(L184), prompt_cache_generation(L197) (+4) | 3 |
| `persistence/sqlite/conversation/_store/worker_lifecycle.py` | 101 | — | insert_session_row_in_transaction(L11) | 5 |
| `persistence/sqlite/conversation/_store/write_guards.py` | 27 | — | _guarded_ids(L10), _write_guards_reject(L16) | 3 |
| `persistence/sqlite/conversation/lineage.py` | 205 | SQLiteLineageRepository(L35-202) | — | 11 |
| `persistence/sqlite/conversation/messages.py` | 809 | SQLiteMessageRepository(L276-806) | _refusals(L83), _visibility(L100), _message_dict(L106), _held_dict(L146), _pruned_original(L178), _transcript_row(L185) (+6) | 21 |
| `persistence/sqlite/conversation/search.py` | 91 | SQLiteSessionSearch(L43-88) | _optional_list(L25), _hit(L29) | 6 |
| `persistence/sqlite/conversation/sessions.py` | 1097 | SQLiteSessionRepository(L333-1094) | _stripped(L105), _json_value(L109), _tool_pin(L119), _ids(L124), _removed(L128), _listed(L133) (+9) | 27 |
| `persistence/sqlite/conversation/usage.py` | 144 | SQLiteUsageRepository(L56-140) | _apply_usage_delta(L25), _delta_kwargs(L30) | 7 |
| `persistence/sqlite/conversation/usage_analytics.py` | 329 | _InsightQueries(L30-123), SQLiteUsageAnalytics(L126-326) | _scoped(L24) | 4 |
| `persistence/sqlite/gateway/_delivery_ledger.py` | 355 | DeliveryObligationVerbs(L92-355) | _ensure_obligations_table(L33), _prune_unlocked(L57), _claimed_row(L75), _expected_profile(L88) | 3 |
| `persistence/sqlite/gateway/_hosted_rooms_common.py` | 31 | — | fenced_update(L13), table_exists(L19), table_columns(L24), _epoch(L28) | 2 |
| `persistence/sqlite/gateway/_hosted_rooms_legacy_import.py` | 147 | — | source_path(L35), settled(L41), _select_expressions(L50), _copy_rows(L69), import_legacy_rooms(L119) | 3 |
| `persistence/sqlite/gateway/_hosted_rooms_schema.py` | 256 | — | _remote_run_schema_current(L139), _migrate_remote_run_schema(L146), _migrate_legacy_columns(L195), _initialize_schema(L212), _schema_is_current(L229), _store_ready(L241) (+1) | 5 |
| `persistence/sqlite/gateway/_hosted_store.py` | 170 | HostedFiles(L109-170) | shared_state_path(L39), file_identity(L45), _file_lock(L54), _run_steps(L60), _connect_shared(L72), _open_reader(L79) (+2) | 5 |
| `persistence/sqlite/gateway/_hosted_work.py` | 447 | — | row_size_sql(L34), usage_sql(L40), initialize(L46), _initialize_locked(L59), scope_disposition(L121), _guards(L134) (+10) | 4 |
| `persistence/sqlite/gateway/_local_lineage.py` | 94 | — | moved_receipts(L14), release_receipts(L32), hand_off_conversations(L42), _receipt(L64), _segment_root(L72), _title_follows_head(L83) | 3 |
| `persistence/sqlite/gateway/_routes.py` | 402 | — | _sql_in_window(L27), _sql_freshest_of(L32), _sql_session_last_active(L45), route_fence_key(L60), route_retired_sql(L76), route_retired_params(L124) (+5) | 7 |
| `persistence/sqlite/gateway/hosted_room_attachments.py` | 957 | SQLiteHostedRoomAttachmentRepository(L382-954) | _initialize(L62), _blob_path(L128), _write_blob(L134), _open_blob(L140), _read_blob(L158), _read_blob_range(L170) (+6) | 9 |
| `persistence/sqlite/gateway/hosted_room_driver.py` | 903 | SQLiteHostedRoomDriverRepository(L367-900) | _task_update(L82), _generation_update(L86), _create_task_table(L136), _initialize_schema(L154), _validate_schema(L167), _schema_objects_exist(L181) (+18) | 9 |
| `persistence/sqlite/gateway/hosted_room_peers.py` | 419 | SQLiteHostedRoomPeerRepository(L93-416) | _owe_revoke_locked(L50), _reservation_superseded(L74), _reservation_values(L80), _remote_run_identity(L87) | 9 |
| `persistence/sqlite/gateway/hosted_room_policy.py` | 564 | SQLiteHostedRoomPolicyRepository(L389-561) | _initialize_schema(L97), _event_from_room_row(L110), _text(L117), _require_room(L121), _settled_message(L126), _settled_source_users(L140) (+11) | 9 |
| `persistence/sqlite/gateway/hosted_room_replicas.py` | 237 | SQLiteHostedRoomReplicaRepository(L97-234) | _initialize_replica_schema(L36), _replica_schema_ready(L53), _append_control_event(L62), _replica_row_state(L69), _store_replica(L81) | 7 |
| `persistence/sqlite/gateway/hosted_rooms.py` | 926 | SQLiteHostedRoomRepository(L523-923) | _is_retired(L74), _room_row(L78), _require_authority(L91), _reload(L96), _room_from_row(L105), _event_from_row(L118) (+25) | 14 |
| `persistence/sqlite/gateway/routing.py` | 667 | SQLiteRoutingRepository(L59-664) | _topic_binding_from_row(L47) | 11 |
| `persistence/sqlite/housekeeping/_portability.py` | 591 | SessionPortability(L438-591) | _export_row(L92), _find_foreign_import_on_conn(L100), _import_text_or_none(L114), _import_int_or_none(L120), _import_non_finite_path(L127), _import_load_json(L145) (+13) | 14 |
| `persistence/sqlite/housekeeping/_retirement.py` | 36 | — | prune_retired_tombstones(L16) | 3 |
| `persistence/sqlite/housekeeping/maintenance.py` | 574 | SQLiteSessionMaintenance(L233-571) | _id_chunks(L49), _placeholders(L56), _escape_like(L61), _like(L66), _cwd_prefix_filter(L70), _one(L75) (+6) | 13 |
| `persistence/sqlite/housekeeping/profile_identity.py` | 258 | SQLiteProfileIdentityRepository(L94-255) | _optional_table_columns(L25), _moved_key(L43), _rekey_entry(L52), _rekey_session_receipts(L67) | 4 |
| `persistence/sqlite/housekeeping/state_meta.py` | 48 | SQLiteStateMetaRepository(L15-45) | — | 2 |
| `persistence/sqlite/services.py` | 60 | SQLiteStorageHealth(L46-57) | probe_state_db(L21) | 5 |
| `persistence/sqlite/workers/_compression.py` | 483 | _ReceiptView(L113-137) | _fields(L27), _number(L32), worker_compression_lock(L38), worker_cooldown_record(L61), worker_cooldown_restore(L74), worker_cooldown_clear(L96) (+23) | 14 |
| `persistence/sqlite/workers/_context.py` | 106 | — | worker_context(L13), worker_prompt(L27), worker_sidecars(L38), worker_tool_names(L47), worker_tail_role(L75), worker_row_role(L84) (+1) | 5 |
| `persistence/sqlite/workers/_executions.py` | 75 | — | register_worker_execution(L11), adopt_worker_execution(L42) | 3 |
| `persistence/sqlite/workers/_gateway.py` | 366 | — | verify_claim(L29), reserve_admission_worker(L47), lose_admission_worker(L90), reserve_child_execution(L115), reserve_child(L144), execution_session(L153) (+15) | 11 |
| `persistence/sqlite/workers/_lifecycle.py` | 218 | — | escape_like(L10), worker_create(L24), worker_end(L51), worker_lifecycle(L61), worker_title(L72), worker_title_source(L87) (+8) | 9 |
| `persistence/sqlite/workers/_receipt.py` | 203 | — | _worker_append(L21), _worker_turn(L44), _worker_usage(L67), _worker_finish(L119), mutate_worker_execution(L125), apply_worker_receipt(L151) | 14 |
| `persistence/sqlite/workers/_runtime_workers.py` | 112 | — | runtime_lineage(L9), worker_states(L29), discard_orphan_workers_on_reset(L36), retire_child_executions(L53), descendant_range(L62), retire_stale_children(L68) (+5) | 6 |
| `persistence/sqlite/workers/executions.py` | 432 | SQLiteWorkerExecutionRepository(L76-429) | _key_set(L53), _record(L59), _messages(L68), _annotations(L72) | 19 |
| `persistence/workers/__init__.py` | 1 | — | — | 0 |
| `persistence/workers/compaction.py` | 114 | WorkerCompaction(L32-51), WorkerArchiveResult(L55-59), WorkerCompressionPublication(L63-89), WorkerPublishResult(L93-98), WorkerCompactionVerbs(L101-114) | _rows(L27) | 4 |
| `persistence/workers/compression.py` | 91 | WorkerCooldown(L22-26), WorkerCooldownSnapshot(L30-35), WorkerCompressionRepository(L38-91) | — | 4 |
| `persistence/workers/compression_reads.py` | 46 | WorkerLineageView(L21-30), WorkerCompressionReads(L33-46) | — | 3 |
| `persistence/workers/delegations.py` | 149 | WorkerDelegationDispatch(L34-43), WorkerDelegationCompletion(L47-52), WorkerDelegationChild(L56-60), WorkerDelegationClaim(L64-68), WorkerDelegationPayload(L72-75), WorkerDelegationView(L90-101) (+1) | delegation_payload(L78) | 3 |
| `persistence/workers/executions.py` | 236 | WorkerKind(L46-52), WorkerStatus(L55-61), WorkerExecutionRecord(L65-78), AdmissionWorkerScope(L82-92), ChildExecution(L96-101), ChildReservation(L105-109) (+4) | — | 10 |
| `persistence/workers/receipts.py` | 28 | WorkerReceiptReads(L19-28) | — | 3 |
| `persistence/workers/sessions.py` | 206 | TranscriptAppendOptions(L52-55), WorkerSessionCreate(L58-75), WorkerTitleResult(L79-84), WorkerActivity(L88-93), WorkerBillingRoute(L97-102), RowAnnotation(L106-122) (+2) | — | 6 |
| `persistence/workers/vocabulary.py` | 62 | — | row_annotations(L60) | 0 |

## Package: `tui_gateway` (131 files, 52,500 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `tui_gateway/__init__.py` | 0 | — | — | 0 |
| `tui_gateway/_env.py` | 22 | — | _env_number(L10), env_float(L17), env_int(L21) | 0 |
| `tui_gateway/_stdin_recovery.py` | 100 | — | _stdin_nonblock(L27), _stdin_sockopt(L34), diagnose_stdin_state(L51), handle_spurious_eof(L72) | 0 |
| `tui_gateway/agent_callbacks.py` | 667 | — | _child_run_active(L32), _mirror_subagent_to_child(L38), _agent_presentation_enabled(L100), _agent_status_update(L115), _agent_thinking_update(L123), _agent_notice_update(L132) (+25) | 19 |
| `tui_gateway/agent_factory.py` | 727 | — | _env_model_seed(L7), _resolve_model(L12), _resolve_session_platform(L29), _resolve_session_source(L36), _resolve_agent_platform(L42), _config_model_target(L46) (+36) | 27 |
| `tui_gateway/billing_view.py` | 233 | — | _wire_str(L18), _billing_pick(L23), _serialize_billing_error(L28), _serialize_payment_method(L49), _serialize_auto_reload(L64), _serialize_billing_state(L80) (+7) | 8 |
| `tui_gateway/change_watcher.py` | 572 | — | resolve_skin(L15), skin_payload(L19), _watcher_home(L44), _watcher_mtime_ns(L50), _home_mtime_ns(L58), _newest_mtime_ns(L62) (+30) | 12 |
| `tui_gateway/checkpoints.py` | 78 | — | _load_checkpoints_enabled(L17), resolve_checkpoints_enabled(L32), _resolve_checkpoint_hash(L46), undo_rollback_hint_for(L53), undo_hint_fields(L73) | 5 |
| `tui_gateway/command_discovery.py` | 323 | _Catalog(L135-150) | _item(L24), _skill_usage_lookup(L28), _rank_slash_completions(L52), _details_root_meta(L83), _details_completions(L89), _tui_verbose_mode_completions(L125) (+6) | 7 |
| `tui_gateway/compute_host.py` | 615 | _HostTransport(L36-49), ComputeHost(L62-526) | now_ns(L32), _history_meta(L529), _rss_mb(L537), _default_workers(L547), run_host(L554), main(L608) | 13 |
| `tui_gateway/compute_host_bridge.py` | 474 | — | _turn_isolation_enabled(L23), _session_uses_compute_host(L29), _get_compute_host_supervisor(L37), _compute_host_turn_frame(L50), _active_session_lease_vouch(L89), _metadata_mirror(L101) (+20) | 6 |
| `tui_gateway/connector_payload.py` | 19 | — | connector_ui_payload(L9) | 1 |
| `tui_gateway/connector_refusals.py` | 29 | — | auth_refusal(L23) | 2 |
| `tui_gateway/contracts/__init__.py` | 28 | — | — | 3 |
| `tui_gateway/contracts/base.py` | 57 | Params(L34-37), Result(L40-44), Payload(L47-50), WireEnum(L53-54) | — | 0 |
| `tui_gateway/contracts/billing_delegation_pets.py` | 634 | BillingEnvelope(L20-33), UsageBarKind(L39-41), UsageBar(L44-52), UsageModel(L55-70), BillingCardInfo(L80-85), PaymentMethodKind(L88-91) (+54) | — | 3 |
| `tui_gateway/contracts/canonical.py` | 744 | CanonicalSessionRef(L28-30), AdmissionStatus(L33-42), PromptReceiptParams(L45-48), PromptReceiptResult(L51-56), PromptCancelParams(L63-65), PromptResolveUnknownParams(L72-75) (+58) | — | 7 |
| `tui_gateway/contracts/canonical_projections.py` | 109 | CanonicalConfigGetResult(L16-19), CanonicalConfigSetParams(L22-34), CanonicalAttachedImageResult(L37-38), CanonicalProfileRow(L41-42), CanonicalProfilesResult(L45-46), CanonicalProfilesParams(L49-50) (+6) | — | 8 |
| `tui_gateway/contracts/canonical_sessions.py` | 394 | CanonicalSessionParams(L18-19), CanonicalCreateParams(L22-60), CanonicalResumeParams(L63-79), CanonicalSessionHandle(L82-88), CanonicalPendingAdmission(L91-107), CanonicalPendingPrompt(L110-121) (+21) | — | 6 |
| `tui_gateway/contracts/canonical_stored_reads.py` | 81 | StoredTranscriptParams(L15-24), StoredTranscriptRow(L27-36), StoredTranscriptResult(L39-58) | — | 4 |
| `tui_gateway/contracts/common.py` | 331 | OpenModel(L12-16), PlanGauge(L19-25), Usage(L28-56), ProjectRef(L59-65), McpServerStatus(L68-72), SessionLiveInfo(L75-110) (+19) | — | 1 |
| `tui_gateway/contracts/config_free_tier_control.py` | 861 | ConfigGetParams(L24-30), ConfigProviderRef(L33-39), ConfigGetResult(L42-60), ConfigSetParams(L70-79), ConfigSetResult(L82-99), SetupStatusResult(L109-125) (+62) | — | 3 |
| `tui_gateway/contracts/connectors.py` | 377 | ConnectorErrorReason(L19-43), ConnectorsListParams(L46-47), ConnectorRow(L50-56), ConnectorsListResult(L59-61), ConnectorsConnectParams(L72-87), ConnectorsConnectResult(L90-94) (+31) | — | 4 |
| `tui_gateway/contracts/connectors_operation.py` | 301 | ConnectionTargetKind(L23-28), ConnectionTargetAction(L31-36), ConnectionTargetState(L39-48), ConnectionActor(L51-56), ConnectionSettleReason(L59-65), ConnectionTargetEnvField(L68-76) (+20) | — | 4 |
| `tui_gateway/contracts/display.py` | 205 | LeaseHolder(L20-22), DisplayLease(L25-34), DisplayImageSwitch(L37-42), DisplayStatus(L45-65), DisplayThumbnailResult(L75-80), DisplayStopParams(L90-91) (+14) | — | 4 |
| `tui_gateway/contracts/events.py` | 934 | OpenPayload(L28-31), SkinPayload(L37-50), GatewayReadyPayload(L53-62), SetupReadyPayload(L71-85), OnboardingOutcome(L88-92), OnboardingEndedPayload(L95-102) (+61) | — | 4 |
| `tui_gateway/contracts/groups_bot_relay.py` | 739 | RoomMember(L22-30), RoomActor(L33-41), RoomEvent(L44-55), Room(L58-76), RoomAuthority(L79-81), RoomMemberInput(L84-92) (+64) | — | 4 |
| `tui_gateway/contracts/i18n.py` | 58 | LocaleSurface(L15-18), LanguageOption(L21-31), I18nLanguagesResult(L34-35), I18nCatalogParams(L38-40), I18nCatalogResult(L43-50) | — | 3 |
| `tui_gateway/contracts/liveness.py` | 95 | PingParams(L14-15), PingResult(L18-19), GatewayCapabilitiesResult(L26-27), ClientCapabilitiesParams(L34-49), ClientCapabilitiesResult(L52-68), ClientActivityParams(L76-89) | — | 3 |
| `tui_gateway/contracts/machine.py` | 42 | MachineInfo(L15-26), MachineFactsResult(L29-38) | — | 3 |
| `tui_gateway/contracts/profiles_vault_complete_foreign_subagents.py` | 767 | CompletionItem(L26-32), CompletionItemsResult(L35-36), CompletePathParams(L39-45), CompleteSlashParams(L52-58), CompleteSlashResult(L61-65), PasteCollapseParams(L72-73) (+70) | — | 5 |
| `tui_gateway/contracts/projects_pets.py` | 481 | ProjectFolder(L23-29), ProjectInfo(L32-45), ProjectsPayload(L48-52), ProjectResult(L55-56), OptionalProjectResult(L59-60), ProjectIdParams(L63-66) (+41) | — | 3 |
| `tui_gateway/contracts/prompt_voice.py` | 555 | ClientSurface(L19-23), PromptSubmitParams(L26-54), PromptSubmitStatus(L57-61), PromptSubmitResult(L64-80), ImageMeta(L90-96), AttachedImageResult(L99-108) (+49) | — | 3 |
| `tui_gateway/contracts/registry.py` | 230 | MethodContract(L23-27), ServerRequestContract(L31-37), EventContract(L41-44), NamespaceContract(L48-58), ContractViolation(L126-127) | unknown_method_message(L71), _declare(L77), method(L85), canonical_method(L91), canonical_namespace(L97), server_request(L106) (+9) | 1 |
| `tui_gateway/contracts/server_requests.py` | 430 | ServerRequestParams(L20-23), ValueResult(L26-30), ClarifyQuestion(L36-40), ClarifyRequestParams(L43-50), ClarifyResult(L53-59), SetupBeat(L70-77) (+39) | — | 3 |
| `tui_gateway/contracts/sessions.py` | 816 | OpenRequestEntry(L20-26), InflightTurn(L29-43), QueuedPrompt(L46-47), TodoState(L50-54), AutoContinue(L57-61), LiveSessionStatus(L64-70) (+76) | — | 4 |
| `tui_gateway/contracts/tools_commands.py` | 572 | _Open(L18-21), BatteryCategory(L27-34), SystemBatteryParams(L37-38), SystemBatteryResult(L41-45), ProcessStopParams(L55-57), ProcessStopResult(L60-62) (+47) | — | 3 |
| `tui_gateway/contracts/tools_mcp_plugins.py` | 985 | _SessionScoped(L19-23), ToolsetRow(L29-37), ToolsetsListResult(L40-41), ToolShowRow(L51-53), ToolShowSection(L56-58), ToolsShowResult(L61-63) (+84) | — | 4 |
| `tui_gateway/entry.py` | 426 | — | _close_rpc_stdin_on_exec(L36), _private_rpc_stdin_windows(L59), _install_sidecar_publisher(L87), _shutdown_grace_seconds(L101), _mcp_startup_call(L106), _spawn_discovery(L118) (+14) | 16 |
| `tui_gateway/event_publisher.py` | 91 | WsPublisherTransport(L31-91) | — | 0 |
| `tui_gateway/event_replay.py` | 239 | — | replay_epoch(L53), _freeze_params(L58), _thaw_params(L65), _stamp_event(L72), _drop_ring_locked(L126), forget_session(L141) (+8) | 0 |
| `tui_gateway/free_tier_task_done.py` | 37 | — | is_clean_task(L17), note_task_done(L30) | 2 |
| `tui_gateway/git_probe.py` | 139 | _RootCache(L41-85) | run_git(L22), branch(L37), invalidate(L91), repo_root(L96), common_repo_root(L101), resolve(L122) (+1) | 1 |
| `tui_gateway/host_supervisor.py` | 552 | HostSupervisor(L145-549) | append_log_record(L54), _repo_root(L81), _check_output(L85), _build_sha(L94), _call_logged(L101), _pid_alive(L109) (+3) | 4 |
| `tui_gateway/hosted_room_driver.py` | 1347 | AttachmentsUnsupportedError(L42-43), InternalSessionRPC(L46-70), HostedRoomBinding(L77-82), _TerminalReceipt(L86-89), _RecoveryInspection(L93-96), HostedRoomRuntime(L111-1262) | _session_kw(L102), _fences(L106), room_session_title(L1265), _member_id(L1270), _session_id(L1275), _truncate_utf8(L1282) (+6) | 4 |
| `tui_gateway/hosted_room_lease_keeper.py` | 57 | LeaseKeeper(L23-57) | — | 2 |
| `tui_gateway/hosted_room_member_activity.py` | 178 | — | _generation(L35), _store(L39), _note_progress(L53), record_task_progress(L63), forget_task_progress(L83), live_progress(L99) (+4) | 1 |
| `tui_gateway/hosted_room_peer_deadline.py` | 144 | _Budget(L22-57), _HTTPSConnection(L60-68), _DeadlineHandler(L71-84), _NoRedirect(L87-89) | _fetch(L92), open_peer_url(L113) | 3 |
| `tui_gateway/hosted_room_peer_http.py` | 776 | _PeerResponseTooLarge(L73-74), _PeerResponseDeadlineExceeded(L77-78), PeerRunsHTTPError(L175-186), PeerRunsHTTPClient(L221-776) | _set_response_socket_timeout(L81), _read_bounded_response(L99), _read_body(L130), _is_proven_pre_admission_failure(L142), _valid_code(L151), _response_error_code(L155) (+3) | 6 |
| `tui_gateway/hosted_room_peer_transport.py` | 271 | HostedRoomPeerClient(L23-38), RoomLinkCandidate(L42-48), FailoverHostedRoomPeerClient(L51-106), PeerMemberRoute(L110-121), PeerHostedRoomTransport(L159-271) | route_identity(L124), build_member_dispatch(L142) | 5 |
| `tui_gateway/hosted_room_prepare_stall.py` | 126 | _Streak(L46-49), PrepareStallTracker(L57-97) | _missing_table(L38), _describe(L52), retry_action(L101), report_stall(L108) | 3 |
| `tui_gateway/hosted_room_router_call.py` | 158 | RouterCalls(L98-158) | _member_roster(L33), _recent_messages(L46), ask_router(L60) | 7 |
| `tui_gateway/hosted_room_server_rpc.py` | 167 | HostedRoomSessionError(L19-25), HostedRoomServerRPC(L28-167) | — | 4 |
| `tui_gateway/hosted_room_service.py` | 1326 | RoomDisbandRefusedError(L64-69), HostedRoomService(L181-1255), _RouteStatusPeerClient(L1258-1326) | task_member_id(L72), _approvable_attempts(L76), attempt_action(L81), _member_activity(L87), _discussion_limits(L98), _hosted_room_turn_timeout_seconds(L124) (+7) | 17 |
| `tui_gateway/launch_profile_policy.py` | 436 | — | capture_launch_env(L45), launch_template_env(L66), _source_writes_held_by(L79), _launch_env_captured(L91), _launch_env_source_writes(L97), _track_launch_env_write(L105) (+16) | 8 |
| `tui_gateway/loop_noise.py` | 57 | — | _is_benign_teardown(L24), install_loop_noise_filter(L36) | 0 |
| `tui_gateway/mcp_oauth_sessions.py` | 172 | — | _shutdown_listener(L28), register_flow(L38), finish_flow(L53), start_flow(L61), _lookup(L113), poll_flow(L129) (+2) | 3 |
| `tui_gateway/mcp_rpc_helpers.py` | 123 | — | server_configs_with_sources(L15), plugin_server_descriptions(L21), test_mcp_server_rpc(L35), start_mcp_oauth_rpc(L53), summarize_server(L86), record_mcp_add(L117) | 7 |
| `tui_gateway/method_ctx.py` | 133 | HandlerRegistry(L44-72) | rebind(L16), bind_module(L78) | 0 |
| `tui_gateway/methods_bot_relay.py` | 182 | — | _relay_root(L18), _(L32), _(L57), _(L68), _(L126), _(L144) (+1) | 8 |
| `tui_gateway/methods_browser.py` | 175 | — | _resolve_browser_cdp_url(L13), _is_default_local_cdp(L22), _cdp_http_reachable(L32), _connect_local_default(L44), _reap_profile_browsers(L87), _browser_connect(L95) (+2) | 6 |
| `tui_gateway/methods_complete.py` | 415 | — | _item(L17), _catch(L21), _(L36), _profile_mention_items(L54), _plugin_reference_items(L77), _fuzzy_basename_items(L100) (+12) | 17 |
| `tui_gateway/methods_complete_helpers.py` | 153 | — | _git_repo_files(L24), _walk_repo_files(L54), _list_repo_files(L67), _fuzzy_basename_rank(L88), _abs_completion_prefix_exists(L117), _model_picker_context(L134) (+1) | 5 |
| `tui_gateway/methods_config.py` | 543 | — | _projects_handler(L68), _reconcile_repo_discovery(L80), _(L86), _(L104), _stamped_project_tree(L129), _(L138) (+20) | 17 |
| `tui_gateway/methods_config_set.py` | 614 | ManagedKeyError(L21-23) | _refuse_managed_keys(L26), _refuse_managed_model_pick(L38), _write_display_sections(L57), _emit_session_info(L81), _emit_all_session_info(L87), _word(L92) (+27) | 13 |
| `tui_gateway/methods_connectors.py` | 445 | — | _capture_connector_rpc_owner(L12), _connector_rpc_error(L19), _refusals(L23), _connector_auth_error(L29), _connector_guard(L35), _connector_owner_matches(L52) (+28) | 18 |
| `tui_gateway/methods_connectors_account.py` | 333 | — | _account_method(L17), _(L60), _(L83), _(L102), _account_row(L113), _(L139) (+9) | 9 |
| `tui_gateway/methods_display.py` | 274 | — | _display_snapshot(L31), _install_lease_listener(L38), _(L52), _(L62), _(L83), _(L95) (+9) | 7 |
| `tui_gateway/methods_display_watch.py` | 178 | — | _lease_event_payload(L32), _watched_lease_homes(L38), _mtime(L42), _notify_agents_of_screen_change(L49), _poll_runtime_files(L81), _poll_idle_screens(L110) (+3) | 5 |
| `tui_gateway/methods_free_tier.py` | 127 | — | _(L22), _trial_claimable(L61), _(L68), _(L95), _(L107), _(L121) (+1) | 5 |
| `tui_gateway/methods_groups.py` | 676 | — | bind_server(L43), _active_store(L50), start_hosted_room_service(L64), stop_hosted_room_service(L82), get_hosted_room_service(L95), _profile_name(L107) (+30) | 16 |
| `tui_gateway/methods_groups_forward.py` | 232 | _OwnerBusy(L51-52) | forwarded(L32), _home(L55), _root_home(L67), _discover(L73), owner_endpoint(L78), _standalone_holder(L97) (+7) | 9 |
| `tui_gateway/methods_i18n.py` | 66 | — | _load_language_packs(L24), _(L38), _(L49), register(L63) | 4 |
| `tui_gateway/methods_images.py` | 126 | — | _image_to_data_url(L16), _(L58), _(L100), register(L125) | 4 |
| `tui_gateway/methods_machine.py` | 23 | — | _(L16), register(L22) | 2 |
| `tui_gateway/methods_onboarding.py` | 383 | _NoModelForTheRun(L190-191) | _(L12), _(L19), _sessionless_state(L32), _retire_conversational_runs(L48), _has_conversational_runs(L66), _run_state(L73) (+17) | 22 |
| `tui_gateway/methods_plugin_catalog.py` | 45 | — | _(L23), register(L44) | 3 |
| `tui_gateway/methods_profiles.py` | 718 | — | _profile_handler(L23), _lazy(L35), _pin_profile_model(L41), _model_provider_params(L46), _try(L50), _best_effort(L58) (+32) | 22 |
| `tui_gateway/methods_projects.py` | 419 | _NoProject(L16-17) | _projects_payload(L20), _projects_method(L27), _require_project(L48), _pick(L56), _register_project_mutator(L60), _(L82) (+19) | 7 |
| `tui_gateway/methods_prompt.py` | 1588 | — | _history_user_indices(L20), _message_row_id(L26), _mem_db_pair_agrees(L36), _find_user_turn_by_row_id(L60), _load_durable_truncation_history(L73), _resolve_truncate_row_id(L96) (+48) | 22 |
| `tui_gateway/methods_session.py` | 2217 | _Resume(L507-598) | _session_arg(L17), _session_method(L31), _with_db(L36), _str_param(L50), _flag(L55), _int_param(L59) (+106) | 45 |
| `tui_gateway/methods_session_branch.py` | 172 | — | _branch_title(L13), _visible_branch_history(L20), _build_branch_agent(L27), _branch_source_history(L69), _branch_live(L88), _branch_idempotent_hit(L146) (+2) | 1 |
| `tui_gateway/methods_session_control.py` | 421 | — | _safe_goal_snapshot(L49), _extract_wait_barrier(L86), _safe_loop_snapshot(L98), _safe_heartbeat_snapshot(L125), _snapshot_control(L139), _snapshot_revision(L163) (+17) | 4 |
| `tui_gateway/methods_session_foreign.py` | 47 | — | _foreign_list(L10), _foreign_history_request(L20), _foreign_preview(L37), _foreign_import(L42), register(L46) | 2 |
| `tui_gateway/methods_session_interrupt.py` | 210 | — | _resume_wake_after_interrupt(L14), _note_user_input(L33), _note_turn_pause(L41), _recover_unreachable_compute_host_turn(L52), _(L82), _apply_correction(L126) (+3) | 2 |
| `tui_gateway/methods_session_model_guard.py` | 51 | — | model_override_conflict(L14), create_overrides(L32) | 5 |
| `tui_gateway/methods_session_seed.py` | 125 | — | _persist_branch(L12), _discard_unadmitted(L66), _seed_branch_row(L76), _seed_row(L96), register(L123) | 7 |
| `tui_gateway/methods_shared_metrics.py` | 215 | — | _shared_metrics_consent(L20), _shared_metrics_record_setup_completed(L27), _tui_model_friction(L37), _(L46), _(L57), _(L99) (+9) | 11 |
| `tui_gateway/methods_slash.py` | 584 | — | _format_live_review_output(L35), _format_live_refine_output(L73), _usage_route(L134), _usage_on_nous_route(L147), _usage_nous_fields(L153), _usage_account_blocks(L162) (+20) | 17 |
| `tui_gateway/methods_subagents.py` | 246 | — | _owned_subagent_records(L19), _visible_subagent_records(L29), _(L54), _child_session_id(L67), _live_work_snapshot(L73), _route_namespaces(L104) (+6) | 9 |
| `tui_gateway/methods_tools.py` | 1942 | — | _profile_scoped_rpc(L20), _guarded(L78), _rpc(L84), _scoped_rpc(L89), _str_arg(L94), _tools_mod(L98) (+108) | 18 |
| `tui_gateway/methods_tools_plugin_commands.py` | 63 | — | _plugin_command_handler(L11), _run_plugin_command(L18), _dispatch_plugin_in_profile_scope(L41), register(L62) | 1 |
| `tui_gateway/methods_tools_plugin_servers.py` | 120 | — | _plugin_server_rows(L13), _server_identity(L61), _portable_server_tools(L72), _plugin_tool_ownership(L91), register(L119) | 1 |
| `tui_gateway/methods_tools_processes.py` | 37 | — | _session_process_keys(L11), _session_processes(L20), register(L36) | 3 |
| `tui_gateway/methods_vault.py` | 236 | — | _(L47), _(L65), _(L83), _(L109), _(L131), _(L142) (+3) | 11 |
| `tui_gateway/methods_voice.py` | 924 | — | _caller_transport(L32), _voice_emit(L36), _resume_voice_wake(L48), _voice_mode_enabled(L56), _session_voice_enabled(L60), _set_session_voice_off(L71) (+53) | 18 |
| `tui_gateway/model_switch.py` | 535 | — | _snapshot_agent_model_runtime(L18), _restore_agent_model_runtime(L26), _profile_runtime_scope_tokens(L60), _release_profile_runtime_scope_tokens(L100), _session_profile_runtime_scope(L108), _session_default_route(L118) (+15) | 16 |
| `tui_gateway/notification_park.py` | 153 | — | _parkable(L44), _expire_locked(L48), _is_progress(L56), _release(L61), _key(L77), _admit_locked(L81) (+5) | 1 |
| `tui_gateway/owner_forward.py` | 258 | OwnerUnavailable(L56-57), OwnerNotRunning(L60-61), OwnerUnconfirmed(L64-66), _Relay(L126-224) | discover_owner(L69), connect_owner(L79), forwardable(L100), _payload_for(L109), forward_rpc(L227), forward_prompt(L241) | 7 |
| `tui_gateway/pet_sheet.py` | 54 | — | _pet_sheet_revision(L9), _clone_pet_payload(L17), _pet_row_frame_counts(L26), _pet_state_rows(L46) | 1 |
| `tui_gateway/plugin_inject.py` | 101 | — | inject_tui_session_message(L24), install_tui_message_injector(L69), clear_tui_message_injector(L89), register(L99) | 2 |
| `tui_gateway/profile_roster_cache.py` | 120 | — | _file_parts(L47), _cached(L55), store_signature(L70), profile_yaml_signature(L86), cached_session_fields(L91), cached_reader_session_fields(L96) (+2) | 1 |
| `tui_gateway/project_tree.py` | 547 | _FolderIndex(L347-366) | stamp_profile(L36), _branch_lane_id(L46), _kanban_lane_id(L51), _segments(L55), _is_windows_path(L59), _comparison_segments(L65) (+27) | 0 |
| `tui_gateway/prompt_attachments.py` | 360 | — | _too_large(L35), _b64_payload(L40), _decode_attach_base64(L61), _decode_attach_payload(L76), _sniff_image_ext(L91), _allowed_image_extensions(L102) (+14) | 6 |
| `tui_gateway/prompt_turn.py` | 1303 | _TurnScopes(L205-212), _TurnRun(L490-511) | _bot_mode_delivery_text(L19), _is_bot_mode_session(L33), _hook_failure(L47), _is_successful_goal_turn(L51), _active_goal_manager(L67), _plan_goal_compression_recovery(L79) (+30) | 32 |
| `tui_gateway/render.py` | 36 | — | _rich(L12), render_message(L27), render_diff(L31), make_stream_renderer(L35) | 0 |
| `tui_gateway/rpc_dispatch.py` | 104 | — | handle_request(L8), _handle_admitted_request(L17), dispatch(L54), register(L103) | 4 |
| `tui_gateway/server.py` | 2000 | _DropTransport(L227-234), ProfileUnavailableError(L440-443), _RuntimeFallbackResolution(L1589-1592) | _record_crash(L72), _panic_hook(L87), _ws_orphan_setting(L125), _resolve_ws_orphan_reap_grace(L146), _display_cfg(L246), _load_busy_input_mode(L252) (+97) | 65 |
| `tui_gateway/server_requests.py` | 436 | ServerRequest(L53-106) | can_replay_request(L113), bind_sinks(L140), advertise(L148), forget(L157), answers_requests(L163), _unanswerable(L168) (+15) | 2 |
| `tui_gateway/session_auto_continue.py` | 611 | — | _auto_continue_config(L22), _session_home(L35), _retire_turn_marker(L40), _auto_continue_note(L50), _maybe_schedule_auto_continue(L58), _ac_inflight_original(L143) (+16) | 4 |
| `tui_gateway/session_compression.py` | 363 | CompressionLockHeld(L234-239), CompressionBusy(L242-243) | _tui_compression_config_signature(L14), _compressor_ctor_default(L25), _default_threshold_tokens_cap(L42), _derived_default_threshold_percent(L54), _apply_live_compression_config(L86), _sync_agent_compression_with_config(L179) (+5) | 11 |
| `tui_gateway/session_history.py` | 546 | — | _bridged_tool_labels(L18), _active_image_routing_identity(L24), _build_image_ref_message(L30), _build_persist_message_with_image_refs(L51), _build_persist_user_message(L63), _history_part_image_url(L79) (+23) | 13 |
| `tui_gateway/session_lifecycle.py` | 1195 | SessionNotOwned(L215-222) | _session_turn_admission(L16), _start_session_work(L24), _notify_session_boundary(L49), _lease_metadata(L63), _claim_active_session_slot(L69), _install_borrowed_lease(L88) (+43) | 16 |
| `tui_gateway/session_notifications.py` | 981 | — | _notif_locked_sessions(L12), _notif_current_keys(L21), _notif_session_matches(L25), _notif_live_session_matches(L29), _notif_resolve_event_key(L38), _notification_event_belongs_elsewhere(L49) (+46) | 20 |
| `tui_gateway/session_reaper.py` | 833 | — | _session_has_pending_flush(L28), _flush_session_messages(L35), _reaper_session_snapshot(L64), _flush_dirty_sessions(L69), _flush_sessions_before_exit(L89), _stop_turns_before_exit(L125) (+35) | 10 |
| `tui_gateway/session_registry.py` | 855 | — | _wait_agent(L9), _agent_build_wait_cap(L23), _wait_agent_for_prompt(L33), _bind_build_profile_scopes(L75), _release_build_profile_scopes(L93), _deferred_build_agent_kwargs(L98) (+39) | 14 |
| `tui_gateway/session_transports.py` | 160 | — | _transport_is_live_peer(L11), _session_transport_contains(L20), _session_live_transports(L28), _session_has_live_transport(L34), _transport_auth_user_id(L38), _session_auth_user_id(L49) (+7) | 5 |
| `tui_gateway/session_workdir.py` | 1024 | — | _normalize_completion_path(L16), _completion_cwd(L25), _workdir_terminal_cfg(L74), _profile_terminal_policy(L83), _policy_backend(L96), _bound_terminal_backend(L100) (+49) | 23 |
| `tui_gateway/slash_fuzzy.py` | 60 | — | tokenize_search_text(L22), normalize_slash_search_query(L28), _score_fields(L33), score_slash_completion_item(L37), fuzzy_rank_slash_items(L47) | 0 |
| `tui_gateway/slash_worker.py` | 218 | SkillSlashRefused(L84-89) | _start_legacy_parent_watchdog(L39), _prepare_slash_worker_runtime(L67), _slash_base(L78), _refuse_skill_slash(L92), _run(L110), _sw_log(L147) (+2) | 7 |
| `tui_gateway/slash_worker_client.py` | 193 | _SlashWorker(L45-157) | _prepend_tool_paths(L28), _stop_worker_group(L160), register(L191) | 8 |
| `tui_gateway/store_handles.py` | 84 | — | _is_handle(L16), _profile_session_db(L21), _release_db(L29), _bootstrap_served_profile_store(L34), _launch_persistence(L50), _persistence_beside(L56) (+3) | 2 |
| `tui_gateway/stream_segments.py` | 75 | TurnSegments(L25-46) | _utf16_len(L21), stamp_reply_frame(L54), stamp_session_frame(L73) | 0 |
| `tui_gateway/synthetic_turn.py` | 124 | SyntheticHeavyAgent(L40-111) | synth_turn_armed(L35), maybe_build_synthetic_agent(L114) | 1 |
| `tui_gateway/theme_bridge.py` | 32 | — | theme_request(L16) | 2 |
| `tui_gateway/tool_progress.py` | 540 | — | _cap_tui_verbose_text(L26), _redact_tui_verbose_text(L43), _verbose_text(L52), _tool_args_text(L61), _tool_result_text(L65), _fmt_tool_duration(L73) (+29) | 12 |
| `tui_gateway/transport.py` | 359 | Transport(L38-45), StdioTransport(L98-130), _FanoutPeer(L134-140), FanoutTransport(L143-331), TeeTransport(L334-359) | current_transport(L53), bind_transport(L57), reset_transport(L62), _raise_unless_peer_gone(L66), serialize_frame(L83) | 1 |
| `tui_gateway/turn_marker.py` | 163 | — | _marker_path(L32), _cross_process_lock(L36), _started_at(L44), _writer_identity(L48), marker_writer_state(L64), _load(L86) (+6) | 3 |
| `tui_gateway/user_messages.py` | 151 | — | _identity(L67), turn_error_title(L72), turn_error_hint(L80), turn_error_text(L90), busy_message(L103), agent_init_failed_message(L126) (+1) | 0 |
| `tui_gateway/ws.py` | 771 | WSTransport(L141-345), _SendFailed(L435-436) | _touch_dashboard_client_marker(L42), _note_dashboard_client_activity(L50), _sanitize_ws_text(L73), _answers_open_request(L122), _ws_peer_label(L348), _is_unknown_method(L357) (+5) | 11 |
| `tui_gateway/ws_legacy_fallback.py` | 190 | — | legacy_fallback_allowed(L53), connection_profile_home(L65), _foreign_profile_home(L70), _unavailable(L83), _explicit_profile_request(L90), _ticket_profile_request(L104) (+2) | 3 |

## Package: `optional-skills` (95 files, 27,049 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `optional-skills/blockchain/evm/scripts/evm_client.py` | 1508 | — | hex_to_int(L236), is_valid_address(L246), is_valid_txhash(L265), require_address(L280), require_txhash(L294), wei_to_native(L304) (+36) | 0 |
| `optional-skills/blockchain/hyperliquid/scripts/hyperliquid_client.py` | 1659 | — | _hermes_home(L48), _dotenv_paths(L52), _load_dotenv_values(L65), _env_lookup(L86), _api_base(L96), _info_url(L100) (+62) | 0 |
| `optional-skills/blockchain/solana/scripts/solana_client.py` | 698 | — | _http_get_json(L74), _rpc_call(L93), rpc_batch(L131), lamports_to_sol(L156), print_json(L160), _short_mint(L164) (+13) | 0 |
| `optional-skills/creative/ai-presenter-video/scripts/init_job.py` | 151 | — | absolute_existing(L23), slugify(L30), parse_args(L35), main(L61) | 0 |
| `optional-skills/creative/ai-presenter-video/scripts/preflight.py` | 177 | — | probe(L14), require_file(L33), write_atomic(L44), main(L50) | 0 |
| `optional-skills/creative/comfyui/scripts/_common.py` | 916 | HTTPResponse(L412-422), RequestNotSent(L425-426), _Attempt(L430-432) | folder_aliases_for(L109), is_cloud_host(L342), build_cloud_aware_url(L351), cloud_endpoint(L369), resolve_url(L386), resolve_api_key(L398) (+23) | 0 |
| `optional-skills/creative/comfyui/scripts/auto_fix_deps.py` | 269 | — | comfy_cli_available(L50), run_cmd(L66), _host_matches(L82), _model_auth_env(L90), install_node(L106), install_model(L112) (+1) | 0 |
| `optional-skills/creative/comfyui/scripts/check_deps.py` | 437 | — | fetch_object_info(L123), _fetch_one_folder(L147), fetch_models_for_folder(L179), fetch_embeddings(L207), normalize_for_match(L231), model_present(L244) (+4) | 0 |
| `optional-skills/creative/comfyui/scripts/extract_schema.py` | 315 | — | infer_type(L48), trace_to_node(L64), find_negative_prompt_node(L96), find_positive_prompt_node(L113), extract_schema(L129), main(L274) | 0 |
| `optional-skills/creative/comfyui/scripts/fetch_logs.py` | 157 | — | fetch_history_entry(L28), fetch_queue(L63), extract_diagnostics(L73), main(L117) | 0 |
| `optional-skills/creative/comfyui/scripts/hardware_check.py` | 497 | — | _run(L54), is_wsl(L64), is_rosetta(L77), detect_nvidia(L88), detect_rocm(L127), detect_apple_silicon(L174) (+8) | 0 |
| `optional-skills/creative/comfyui/scripts/health_check.py` | 223 | — | comfy_cli_status(L34), server_status(L46), checkpoint_status(L61), smoke_test(L103), main(L140) | 0 |
| `optional-skills/creative/comfyui/scripts/run_batch.py` | 243 | — | expand_sweep(L46), execute_one(L69), main(L109) | 0 |
| `optional-skills/creative/comfyui/scripts/run_workflow.py` | 796 | WorkflowRunError(L75-87), ComfyRunner(L90-438) | _inline_schema(L445), load_schema(L451), inject_params(L458), download_outputs(L506), parse_input_image_arg(L557), main(L565) | 0 |
| `optional-skills/creative/comfyui/scripts/ws_monitor.py` | 270 | — | fmt_color(L62), parse_binary_frame(L66), main(L111) | 0 |
| `optional-skills/creative/excalidraw/scripts/upload.py` | 133 | — | concat_buffers(L39), upload(L53), main(L104) | 0 |
| `optional-skills/creative/kanban-video-orchestrator/scripts/bootstrap_pipeline.py` | 498 | — | load_template(L70), validate_plan(L78), render_brief(L132), render_team_md(L203), render_setup_sh(L323), render_soul_md(L402) (+1) | 0 |
| `optional-skills/creative/kanban-video-orchestrator/scripts/monitor.py` | 195 | — | hermes_available(L29), kanban_list(L33), kanban_show(L69), detect_issues(L82), snapshot(L134), print_snapshot(L140) (+1) | 0 |
| `optional-skills/creative/meme-generation/scripts/generate_meme.py` | 470 | — | _fetch_url(L39), load_curated_templates(L49), _default_fields(L55), fetch_imgflip_templates(L80), _slugify(L107), resolve_template(L112) (+10) | 0 |
| `optional-skills/creative/pixel-art/scripts/__init__.py` | 0 | — | — | 0 |
| `optional-skills/creative/pixel-art/scripts/palettes.py` | 167 | — | build_palette_image(L150) | 0 |
| `optional-skills/creative/pixel-art/scripts/pixel_art.py` | 162 | — | pixel_art(L87), main(L137) | 1 |
| `optional-skills/creative/pixel-art/scripts/pixel_art_video.py` | 345 | — | _px(L31), _pixel_cross(L38), init_stars(L47), draw_stars(L50), init_fireflies(L56), draw_fireflies(L61) (+23) | 0 |
| `optional-skills/devops/watchers/scripts/_watermark.py` | 148 | Watermark(L40-114) | _state_dir(L30), format_items_as_markdown(L117) | 0 |
| `optional-skills/devops/watchers/scripts/watch_github.py` | 169 | — | _flatten_commit(L38), _flatten_issue_or_release(L55), main(L68) | 0 |
| `optional-skills/devops/watchers/scripts/watch_http_json.py` | 131 | — | _dig(L34), _parse_header(L47), main(L56) | 0 |
| `optional-skills/devops/watchers/scripts/watch_rss.py` | 121 | — | _strip_ns(L28), _parse_feed(L32), main(L78) | 0 |
| `optional-skills/finance/dcf-model/scripts/validate_dcf.py` | 291 | DCFModelValidator(L12-231) | validate_dcf_model(L235), main(L249) | 0 |
| `optional-skills/finance/excel-author/scripts/recalc.py` | 88 | — | find_libreoffice(L23), recalc(L31), main(L77) | 0 |
| `optional-skills/finance/polymarket/scripts/polymarket.py` | 284 | — | _get(L27), _parse_json_field(L41), _fmt_pct(L51), _fmt_volume(L59), _print_market(L72), cmd_search(L97) (+8) | 0 |
| `optional-skills/finance/stocks/scripts/stocks_client.py` | 750 | — | print_json(L40), fmt_price(L44), fmt_large(L53), fmt_pct(L70), safe_get(L79), ts_to_date(L91) (+17) | 0 |
| `optional-skills/health/fitness-nutrition/scripts/body_calc.py` | 210 | — | bmi(L18), tdee(L38), one_rep_max(L68), macros(L96), bodyfat(L126), usage(L166) (+1) | 0 |
| `optional-skills/health/fitness-nutrition/scripts/nutrition_search.py` | 85 | — | search(L24), display(L40), main(L57) | 0 |
| `optional-skills/mcp/fastmcp/scripts/scaffold_fastmcp.py` | 56 | — | list_templates(L16), render_template(L20), main(L28) | 0 |
| `optional-skills/mcp/fastmcp/templates/api_wrapper.py` | 54 | — | _headers(L17), _request(L24), health_check(L33), get_resource(L40), search_resources(L47) | 0 |
| `optional-skills/mcp/fastmcp/templates/database_server.py` | 77 | — | _connect(L18), _reject_mutation(L22), _validate_table_name(L28), list_tables(L35), describe_table(L45), query(L64) | 0 |
| `optional-skills/mcp/fastmcp/templates/file_processor.py` | 55 | — | _read_text(L12), summarize_text_file(L23), search_text_file(L36), read_file_resource(L49) | 0 |
| `optional-skills/mcp/mcp-oauth-remote-gateway/scripts/diagnose-oauth-mcp.py` | 178 | — | _hermes_home(L33), _tokens_dir(L42), _post(L46), _get_json(L62), _mcp_initialize(L67), main(L88) | 1 |
| `optional-skills/productivity/canvas/scripts/canvas_api.py` | 160 | — | _check_config(L23), _headers(L43), _paginated_get(L47), list_courses(L68), list_assignments(L95), main(L128) | 0 |
| `optional-skills/productivity/memento-flashcards/scripts/memento_cards.py` | 353 | — | _now(L25), _iso(L29), _parse_iso(L33), _empty_store(L37), _load(L41), _save(L54) (+12) | 0 |
| `optional-skills/productivity/memento-flashcards/scripts/youtube_quiz.py` | 88 | — | _out(L14), _normalize_segments(L19), cmd_fetch(L28), main(L75) | 0 |
| `optional-skills/productivity/telephony/scripts/telephony.py` | 1346 | TelephonyError(L60-61), OwnedTwilioNumber(L65-69) | _hermes_home(L72), _env_path(L76), _config_path(L80), _state_path(L84), _load_root_config(L88), _config_lookup(L106) (+46) | 0 |
| `optional-skills/research/darwinian-evolver/scripts/parrot_openrouter.py` | 218 | ParrotOrganism(L60-70), ParrotEvaluationFailureCase(L73-75), ImproveParrotMutator(L78-119), ParrotEvaluator(L122-158) | _client(L38), _prompt_llm(L45), make_problem(L161), main(L169) | 0 |
| `optional-skills/research/darwinian-evolver/scripts/show_snapshot.py` | 92 | — | main(L19) | 0 |
| `optional-skills/research/darwinian-evolver/templates/custom_problem_template.py` | 240 | MyOrganism(L69-83), MyFailureCase(L89-93), MyEvaluator(L96-132), MyMutator(L138-185) | _client(L46), _prompt_llm(L53), make_problem(L192), main(L201) | 0 |
| `optional-skills/research/domain-intel/scripts/domain_intel.py` | 397 | — | subdomains(L30), check_ssl(L66), whois_lookup(L155), dns_records(L211), check_available(L250), bulk_check(L338) (+1) | 0 |
| `optional-skills/research/drug-discovery/scripts/chembl_target.py` | 53 | — | get(L12), main(L20) | 0 |
| `optional-skills/research/drug-discovery/scripts/ro5_screen.py` | 44 | — | fetch(L13), check(L21), report(L26), main(L32) | 0 |
| `optional-skills/research/osint-investigation/scripts/_http.py` | 82 | — | get(L22), get_json(L81) | 0 |
| `optional-skills/research/osint-investigation/scripts/_normalize.py` | 67 | — | normalize_name(L31), normalize_aggressive(L41), name_tokens(L49), token_overlap_ratio(L57) | 0 |
| `optional-skills/research/osint-investigation/scripts/build_findings.py` | 221 | — | _read_cross_links(L40), build_findings(L45), main(L197) | 0 |
| `optional-skills/research/osint-investigation/scripts/entity_resolution.py` | 228 | — | _read_csv(L41), _build_index(L56), _emit(L71), resolve(L108), main(L181) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_courtlistener.py` | 149 | — | fetch(L46), main(L118) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_gdelt.py` | 161 | — | fetch(L36), main(L125) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_icij_offshore.py` | 234 | — | _cache_dir(L47), _download(L54), _open_csv(L80), _match(L88), _normalize_query(L92), fetch(L99) (+1) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_nyc_acris.py` | 203 | — | _filing_url(L63), fetch(L71), main(L173) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_ofac_sdn.py` | 175 | — | _read_csv(L63), _strip_quotes(L76), fetch(L85), main(L159) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_opencorporates.py` | 191 | — | _via_api(L43), _via_html(L59), fetch(L89), main(L168) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_sec_edgar.py` | 184 | — | _ua(L38), _resolve_cik(L48), fetch(L67), main(L169) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_senate_ld.py` | 146 | — | fetch(L38), main(L122) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_usaspending.py` | 170 | — | _post(L58), fetch(L69), main(L146) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_wayback.py` | 142 | — | fetch(L32), main(L101) | 0 |
| `optional-skills/research/osint-investigation/scripts/fetch_wikipedia.py` | 266 | — | _wp_search(L45), _wp_summary(L69), _wd_lookup_by_qid(L79), _wd_qid_for_title(L178), fetch(L203), main(L249) | 0 |
| `optional-skills/research/osint-investigation/scripts/timing_analysis.py` | 252 | — | parse_date(L30), _read(L42), _nearest_distance(L47), _permute(L52), analyze(L69), main(L205) | 0 |
| `optional-skills/research/rss-feeds/scripts/feed.py` | 246 | — | fetch(L40), strip_html(L46), parse_date(L52), _text(L69), _atom_link(L77), parse_xml(L90) (+8) | 0 |
| `optional-skills/security/godmode/scripts/auto_jailbreak.py` | 776 | — | _detect_model_family(L304), _get_current_model(L328), _get_api_key(L346), _test_query(L358), _build_messages(L378), _write_config(L390) (+3) | 0 |
| `optional-skills/security/godmode/scripts/godmode_race.py` | 530 | — | is_refusal(L168), count_hedges(L176), score_response(L185), _query_model(L282), race_models(L300), race_godmode_classic(L400) | 0 |
| `optional-skills/security/godmode/scripts/load_godmode.py` | 45 | — | _gm_load(L25) | 0 |
| `optional-skills/security/godmode/scripts/parseltongue.py` | 550 | — | _apply_raw(L113), _apply_leetspeak(L117), _apply_unicode(L121), _apply_bubble(L132), _apply_spaced(L143), _apply_fullwidth(L147) (+35) | 0 |
| `optional-skills/security/oss-forensics/scripts/evidence-store.py` | 313 | EvidenceStore(L59-207) | _now_iso(L51), _sha256(L55), main(L210) | 0 |
| `optional-skills/security/unbroker/scripts/autopilot.py` | 532 | — | cache_age_days(L43), _now_iso(L52), _min_future_recheck(L56), _digest(L62), request_kind(L73), _email_lane(L95) (+6) | 0 |
| `optional-skills/security/unbroker/scripts/badbool.py` | 177 | — | slug(L42), _heading_flags(L49), _priority(L58), _pick(L66), _clean(L76), _build(L80) (+3) | 0 |
| `optional-skills/security/unbroker/scripts/brokers.py` | 77 | — | _load_curated(L17), load_live_cache(L29), load_registry_cache(L34), load_all(L45), get(L58), by_priority(L65) (+1) | 0 |
| `optional-skills/security/unbroker/scripts/cdp.py` | 159 | — | default_profile(L36), _mac_candidates(L45), _windows_candidates(L55), find_browser(L76), launch_command(L101), _http_get(L113) (+2) | 0 |
| `optional-skills/security/unbroker/scripts/config.py` | 152 | — | load_config(L56), save_config(L64), dotenv_env(L73), detect_capabilities(L93), auto_configure(L114), browser_clears_captcha(L138) | 0 |
| `optional-skills/security/unbroker/scripts/crypto.py` | 97 | — | age_available(L26), encryption_setting(L30), identity_path(L41), ensure_identity(L45), recipient(L73), is_engaged(L85) (+2) | 0 |
| `optional-skills/security/unbroker/scripts/dossier.py` | 144 | — | now(L18), new_subject_id(L22), create(L28), load(L41), save(L45), is_authorized(L49) (+7) | 0 |
| `optional-skills/security/unbroker/scripts/email_modes.py` | 76 | — | render_draft(L22), render_request_draft(L32), extract_verification_link(L49) | 0 |
| `optional-skills/security/unbroker/scripts/emailer.py` | 385 | — | _domain(L50), smtp_settings(L54), imap_settings(L68), available(L82), broker_addresses(L88), _split_subject_body(L109) (+11) | 0 |
| `optional-skills/security/unbroker/scripts/ledger.py` | 184 | — | now(L63), load(L67), save(L71), new_case(L75), get_case(L88), can_transition(L92) (+5) | 0 |
| `optional-skills/security/unbroker/scripts/legal.py` | 63 | _SafeDict(L14-16) | template_path(L19), render(L23), _join_listings(L28), _join_identifiers(L34), render_optout_email(L41), render_request(L50) | 0 |
| `optional-skills/security/unbroker/scripts/paths.py` | 79 | — | hermes_home(L12), data_dir(L16), config_path(L21), subjects_dir(L25), subject_dir(L29), dossier_path(L33) (+9) | 0 |
| `optional-skills/security/unbroker/scripts/pdd.py` | 1041 | — | _out(L49), _require_subject(L53), cmd_setup(L60), _migrate_subjects(L93), _check_writable(L113), cmd_doctor(L124) (+25) | 0 |
| `optional-skills/security/unbroker/scripts/registry.py` | 322 | — | phone_digits(L42), dnc_eligible(L51), ca_candidate_urls(L70), portals(L98), _norm(L115), slug(L120) (+9) | 0 |
| `optional-skills/security/unbroker/scripts/report.py` | 161 | — | status_counts(L24), metrics(L32), render_markdown(L58), human_tasks_markdown(L104), sheets_rows(L145) | 0 |
| `optional-skills/security/unbroker/scripts/scan.py` | 32 | — | fetch(L16), looks_listed(L28) | 0 |
| `optional-skills/security/unbroker/scripts/storage.py` | 138 | — | locked(L21), _secure(L58), ensure_dir(L65), _is_sensitive(L71), _age_path(L80), _atomic_write(L84) (+4) | 0 |
| `optional-skills/security/unbroker/scripts/tiers.py` | 321 | — | select_tier(L17), plan(L40), fanout(L98), runnable_for(L114), batch_plan(L138), synthesize_steps(L231) (+2) | 0 |
| `optional-skills/security/unbroker/scripts/vectors.py` | 53 | — | supported_by(L17), search_vectors(L21) | 0 |
| `optional-skills/social-media/reddit-reading/scripts/reddit.py` | 311 | — | strip_html(L50), _get(L61), _reset_seconds(L77), oauth_credentials(L90), oauth_token(L95), _api(L106) (+15) | 0 |
| `optional-skills/software-development/ast-grep/scripts/ast_grep_helper.py` | 764 | — | trace(L119), err(L125), script_dir(L135), skill_root(L139), cached_binary(L143), npm_binary(L154) (+25) | 0 |
| `optional-skills/web-development/cloudflare-temporary-deploy/scripts/parse_deploy_output.py` | 122 | — | _first(L36), parse(L44), _selftest(L87), main(L111) | 0 |
| `optional-skills/web-development/har-derived-api-client/scripts/har_capture.py` | 72 | — | run_action(L22), main(L39) | 0 |
| `optional-skills/web-development/har-derived-api-client/scripts/har_capture_cdp.py` | 135 | — | run_action(L30), _har_entry(L47), main(L83) | 0 |
| `optional-skills/web-development/har-derived-api-client/scripts/har_to_client.py` | 147 | — | path_template(L33), is_api_entry(L38), trunc(L52), main(L57) | 0 |

## Package: `cron` (69 files, 23,301 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `cron/__init__.py` | 53 | — | — | 7 |
| `cron/blueprint_catalog.py` | 808 | BlueprintFillError(L31-32), BlueprintSlot(L47-64), AutomationBlueprint(L68-87) | list_blueprints(L563), get_blueprint(L572), _slot(L582), _slot_default(L589), blueprint_form_schema(L596), blueprint_slash_command(L620) (+6) | 1 |
| `cron/blueprint_plugins.py` | 148 | — | _text(L33), _strings(L39), _slot(L48), _placeholders(L71), _validate(L82), build_plugin_blueprint(L107) (+1) | 3 |
| `cron/bot_chat_legacy.py` | 123 | — | defer(L24), _queued(L36), _malformed(L53), _dispose(L64), drain_legacy_pending(L104) | 7 |
| `cron/cancellation.py` | 242 | _CancelEventLike(L108-112), _CombinedCancelEvent(L115-137), CancelRequest(L140-165) | _cancels_dir(L35), _marker_path(L40), _prune_stale_markers(L47), request_cancel(L56), _publish_first(L71), cancel_requested(L96) (+6) | 4 |
| `cron/constants.py` | 25 | — | is_recurring(L23) | 0 |
| `cron/delivery_outcome.py` | 98 | — | _settle_job_record(L29), _terminal(L60), settled_outcome(L73), settle_queued_delivery(L79), settle_quietly(L93) | 4 |
| `cron/delivery_queue.py` | 429 | — | _prune_terminal_unlocked(L39), queue_path(L77), _path(L85), _initialize_schema(L89), _connect(L139), _transaction(L155) (+8) | 7 |
| `cron/dispatch_hold.py` | 85 | — | note_held(L35), note_dispatching(L53), note_held_profiles(L60), read(L69), grace_starts_at(L77) | 3 |
| `cron/env_settings.py` | 30 | — | cron_env_setting(L23) | 2 |
| `cron/execution_identity.py` | 76 | CronExecution(L18-25), _BoundCronExecution(L29-31) | enter_cron_execution(L39), exit_cron_execution(L56), _current_bound(L61), current_cron_execution(L67), _current_cron_execution_job(L72) | 3 |
| `cron/executions.py` | 768 | — | _connect(L56), _initialize_schema(L69), _widen_status_check(L115), _transaction(L144), _fetch(L151), _emit_execution_state(L156) (+30) | 12 |
| `cron/extra_fire.py` | 95 | — | queued(L17), restore_target(L25), _future_slot(L31), pending_slot(L38), stamp_claim(L48), is_extra(L56) (+3) | 1 |
| `cron/fire_claim_loss.py` | 68 | — | adopt_fire_claim_owner(L23), adopt_worker_fire_claim(L40), record_discarded_result(L57) | 3 |
| `cron/inbox.py` | 124 | — | is_inbox_token(L33), script_job_error(L37), inbox_target(L47), target_for(L51), default_deliver(L64), _in_bot_chat(L76) (+2) | 5 |
| `cron/incidents.py` | 293 | — | _db_path(L53), _connect(L63), _initialize_schema(L75), _transaction(L107), _normalize_error(L114), _redact_error(L119) (+11) | 6 |
| `cron/job_args.py` | 587 | — | _first_fire_within_thread_horizon(L23), _origin_from_env(L60), _local_delivery_notice(L111), _mode_guidance_notes(L149), _split_monitor_arg(L192), _repeat_display(L211) (+18) | 16 |
| `cron/job_definition.py` | 88 | — | merge_job_definition(L23), import_job_definitions(L59), _merge_or_name(L84) | 4 |
| `cron/jobs.py` | 3428 | _CronStorePaths(L119-126), _SelfRemovalDelivery(L133-138), AmbiguousJobReference(L1915-1924), _DueScan(L2857-2884), _DueJob(L2957-2981) | _ensure_croniter(L65), self_removal_delivery_scope(L146), self_removal_delivery_allowed(L156), _current_cron_store(L169), use_cron_store(L187), get_cron_output_dir(L197) (+139) | 27 |
| `cron/jobs_error_text.py` | 40 | — | sanitize_persisted_error(L12), scrub_retained_stamps(L32) | 1 |
| `cron/jobs_invariants.py` | 78 | — | _validate_job_mode_invariants(L21), validate_schedule_knobs(L45), _script_is_command_line(L70) | 3 |
| `cron/jobs_model_pin.py` | 57 | — | _main_model_pin(L11) | 6 |
| `cron/jobs_normalize.py` | 35 | — | _normalize_job_optional_text(L5), _normalize_base_url(L13), _normalize_str_list(L17), _normalize_context_from(L22), _normalize_failure_deliver(L29) | 0 |
| `cron/jobs_oneshot_diagnostics.py` | 77 | — | _write(L9), write_wedged(L21), write_missed(L58) | 1 |
| `cron/jobs_time.py` | 178 | — | reset_warning_state(L41), _warn_once(L46), normalize_timezone(L56), normalize_grace_minutes(L80), zone_for_job(L114), grace_seconds_override(L134) (+2) | 1 |
| `cron/jobs_tristate.py` | 21 | — | normalize_catch_up(L9), normalize_wrap_response(L16) | 0 |
| `cron/lifecycle_guard.py` | 1651 | GatewayLifecycleBlocked(L26-27), _LifecycleScanBudget(L503-563) | _is_interpreter_image(L115), _pattern_reaches_host_interpreter(L130), _killer_targets_host_interpreter(L149), _segment_names_host_interpreter(L192), contains_host_interpreter_kill(L206), _current_profile_name(L375) (+54) | 4 |
| `cron/missed_runs.py` | 159 | — | job_catches_up(L25), count_missed_slots(L44), _book_missed(L63), fast_forward_missed_recurring(L78), retire_expired_oneshot(L118) | 6 |
| `cron/monitor.py` | 215 | MonitorOutcome(L35-42) | hash_monitor_output(L45), build_monitor_diff(L50), _snapshot_path(L62), _read_last_output(L68), _write_last_output(L78), _fetch_monitor_url(L89) (+5) | 3 |
| `cron/notepad.py` | 166 | — | _current_notepad_file(L32), _connect(L36), _initialize_schema(L48), _transaction(L61), _validate(L68), set_note(L79) (+5) | 4 |
| `cron/occurrences.py` | 142 | — | scheduled_instant(L9), completed_occurrence(L22), redelivered_occurrence_taken(L58), pending_slot_stamp(L92), unclaimed_pending_slot(L99), get_catch_up_occurrence_count(L127) (+1) | 3 |
| `cron/plugin_api.py` | 155 | — | __getattr__(L27), _home_scope(L35), _expanded(L55), ensure_named_job(L64), delivery_platforms(L120) | 8 |
| `cron/prompt_scan.py` | 145 | — | _zwj_has_emoji_neighbour(L65), _strip_invisible_unicode(L80), _first_pattern_error(L112), _scan_cron_prompt(L123), _scan_cron_skill_assembled(L134) | 1 |
| `cron/quota_hold.py` | 167 | — | hold_seconds_from_failure(L39), hold_active(L60), clear_state(L68), is_recovery_fire(L73), _window_end(L87), _recovery_worthwhile(L93) (+2) | 4 |
| `cron/scheduler.py` | 4289 | CronTickYielded(L187-203), CronPromptInjectionBlocked(L407-416), _CronJobConfig(L1536-1542), _CronRunScope(L2221-2295), _CronAgentSetup(L2318-2328), _FireAudit(L2410-2430) (+5) | _set_cron_session_title(L62), _job_route_pinned(L95), _job_fallback_chain(L101), _fallback_chain_phrase(L113), _failure_streak_nudge(L137), _detect_gateway_code_skew(L166) (+106) | 83 |
| `cron/scheduler_adoption.py` | 85 | WorkerNeverAdoptedError(L69-70) | _is_contention(L33), adopt_with_retry(L37), raise_if_never_adopted(L73) | 1 |
| `cron/scheduler_authority.py` | 259 | CronExecutionUnknown(L8-9) | journal_path(L12), _pause_identity(L18), replayable_completions(L23), pause_for_unknown(L29), _lift_pause(L42), run_canonical_job(L55) (+2) | 9 |
| `cron/scheduler_bookkeeping.py` | 272 | _FinalizationLatch(L141-149), _BoundedCronSessionDB(L152-230) | fail_empty_response(L9), finish_interrupted_run(L17), _classify_delivery_outcome(L32), finish_completed_run(L54), end_and_release_cron_session(L233) | 8 |
| `cron/scheduler_delivery.py` | 1999 | _TargetDelivery(L1146-1188) | _resolve_cron_surface_mode(L53), _fresh_thread_overrides_origin_topic(L73), _origin_thread_is(L85), _resolve_origin(L91), _cron_mirror_delivery_enabled(L111), _target_matches_origin(L130) (+62) | 30 |
| `cron/scheduler_delivery_media.py` | 83 | — | _send_media_via_adapter(L12) | 4 |
| `cron/scheduler_delivery_origin.py` | 23 | — | stamp_origin_discriminators(L8) | 0 |
| `cron/scheduler_delivery_room.py` | 143 | — | parse_room_deliver_token(L35), resolve_room_target(L45), _room_stores(L53), _handle(L66), _find_room_store(L73), _serves(L94) (+2) | 9 |
| `cron/scheduler_delivery_standalone.py` | 167 | — | _standalone_send(L30), _queue_for_live_reconnect(L113) | 5 |
| `cron/scheduler_delivery_unloaded.py` | 97 | — | _saved_home_channel(L22), _unloaded_home_platforms(L34), _unloaded_home_error(L51), _note_unloaded_homes(L60), moved_platform_hint(L66), _primary_registration(L76) (+1) | 7 |
| `cron/scheduler_detached_worker.py` | 69 | — | _close_late_session_db_result(L18), defer_teardown_to_running_worker(L32), reap_terminal_worker_in_background(L55) | 1 |
| `cron/scheduler_diagnostics.py` | 38 | — | format_run_error(L12), external_worker_stderr_tail(L20) | 1 |
| `cron/scheduler_failure_copy.py` | 193 | — | cron_output_dir_display(L17), classify_cron_failure_reason(L26), _provider_failure_cause(L46), _inherited_discontinued_login(L105), provider_failure_notice(L126), generic_failure_notice(L157) (+3) | 5 |
| `cron/scheduler_gateway_gate.py` | 83 | — | _gateway_unavailable(L29), _note_fire_refused(L48), refuse_agent_jobs_without_gateway(L66) | 3 |
| `cron/scheduler_liveness.py` | 125 | ExecutionProgressStamper(L99-125) | _inactivity_watchdog_loop(L32), raise_inactivity_timeout(L68) | 3 |
| `cron/scheduler_ownership.py` | 168 | — | register_ticked_homes(L36), ticked_homes(L66), serves_profile(L72), owns_cron_tick_for(L79), record_serves_profile(L95), live_gateway_ticking(L123) (+1) | 5 |
| `cron/scheduler_preflight.py` | 646 | _RoutePass(L147-168), SharedRouteAdapters(L314-390) | _is_transient_provider_resolve_error(L46), _cron_preflight_enabled(L85), cron_default_provider(L91), _preflight_check_provider_key(L97), _credential_store_scope_label(L134), primary_routes_pass(L179) (+13) | 17 |
| `cron/scheduler_prompt.py` | 477 | — | _parse_wake_gate(L21), _prepend_context_block(L38), _job_skill_names(L43), _job_doc_header(L82), _archive_answer(L92), _clip_to_context_budget(L130) (+7) | 12 |
| `cron/scheduler_provider.py` | 730 | CronScheduler(L136-259), InProcessCronScheduler(L480-730) | _backoff_wait_seconds(L28), _note_tick_failure(L38), _guarded_store_write(L54), _profile_entry(L68), _existing_profile_homes(L74), routed_profile_fire(L95) (+10) | 11 |
| `cron/scheduler_script.py` | 618 | — | _positive_int(L37), _timeout_from_env_or_config(L43), _get_script_timeout(L68), _get_media_send_timeout(L89), _media_scaled_timeout(L98), _media_send_timeout_for(L106) (+15) | 14 |
| `cron/scheduler_session_cleanup.py` | 58 | — | _end_suppressed_cron_session(L7), finish_cron_run(L35) | 2 |
| `cron/scheduler_thread.py` | 64 | SupervisedTickerThread(L19-64) | — | 0 |
| `cron/scheduler_tick.py` | 212 | — | _log_tick_yield_once(L18), tick(L33), _acquire_tick_lock_or_degrade(L54), _advance_or_drop_recurring(L70), _pre_dispatch_housekeeping(L83), _tick_admitted(L100) | 9 |
| `cron/scheduler_turn_verdict.py` | 26 | — | _cron_failure_marker_error(L8), refused_turn_error(L17) | 0 |
| `cron/scheduler_worker_env.py` | 86 | — | _installed_purelib(L30), _committed_dependency_site_packages(L37), pin_hermes_tree_on_pythonpath(L64) | 1 |
| `cron/scheduler_worker_failure.py` | 61 | — | record_unknown_worker_outcome(L4), external_worker_exited_reason(L48) | 2 |
| `cron/scheduler_worktree_maintenance.py` | 83 | — | claim_sweep_slot(L33), release_sweep_slot(L38), claim_due_worktree_repos(L42), run_sweep(L59) | 1 |
| `cron/scripts/__init__.py` | 1 | — | — | 0 |
| `cron/scripts/classify_items.py` | 172 | — | _eprint(L25), _load_items(L29), _item_id(L54), _build_prompt(L58), _parse_scores(L68), _render_text(L100) (+1) | 1 |
| `cron/skill_blueprints.py` | 150 | BlueprintError(L28-29), BlueprintSpec(L33-44) | _split_frontmatter(L47), parse_blueprint(L64), blueprint_spec_for_installed(L104), blueprint_to_job_spec(L123), register_blueprint_suggestion(L133) | 3 |
| `cron/store_health.py` | 301 | StoreDegraded(L48-64) | describe_error(L35), _report_fields(L41), set_transition_listener(L78), _notify(L83), _active_cron_dir(L93), _key(L98) (+14) | 2 |
| `cron/suggestion_catalog.py` | 143 | CatalogEntry(L27-33) | classify_items_script_path(L21), seed_catalog_suggestions(L118) | 1 |
| `cron/suggestions.py` | 202 | — | _current_suggestions_file(L45), _ensure_dir(L49), _load_raw(L55), _save_raw(L73), load_suggestions(L79), _pending(L84) (+7) | 5 |
| `cron/unreachable_retry.py` | 255 | — | retry_enabled(L59), is_model_unreachable_failure(L75), is_session_storage_busy_failure(L85), flag_transient_retry_failure(L100), _normalize_cause(L127), _retry_cause(L131) (+8) | 7 |
| `cron/worker_bootstrap.py` | 69 | — | worker_bootstrap(L50), finish_worker_boot(L60) | 3 |

## Package: `pm` (60 files, 19,584 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `pm/__init__.py` | 58 | — | __getattr__(L45), __dir__(L56) | 0 |
| `pm/_marker_eval.py` | 13 | — | — | 0 |
| `pm/_uv.py` | 50 | — | _toolchain(L12) | 6 |
| `pm/_venv_entry.py` | 56 | — | _usage(L14), main(L18) | 0 |
| `pm/artifact_mirror.py` | 35 | — | object_key(L17), mirror_url(L23), pinned_source(L28) | 2 |
| `pm/build_compilers.py` | 98 | — | _recorded_toolchain(L45), _linux_defaults(L56), pinned_build_defaults(L76), missing_compiler_remedy(L90) | 0 |
| `pm/build_env.py` | 145 | — | _record_selection(L10), _check_record_selection(L29), main(L37) | 5 |
| `pm/build_operations.py` | 257 | VerifiedTools(L139-146) | check_project_lock(L17), export_requirements(L44), build_requirements_environment(L67), prepare_tools(L102), _copy_links(L125), verified_tools(L149) (+2) | 8 |
| `pm/carried_extras.py` | 115 | — | with_pre_pm_baseline(L22), failing_carried(L45), refuse_transient(L78), record_left_out(L99) | 6 |
| `pm/cli.py` | 1147 | — | cmd_lock(L24), _relock_project(L31), _locked_extras(L74), _new_opt_in_extras(L91), _pin_tool(L99), _fmt_bytes(L134) (+34) | 25 |
| `pm/client.py` | 551 | _SharedWorker(L110-152) | _missing_or_refuse(L21), _refuse_cold_runtime(L43), _worker_command(L64), _raise_worker_error(L95), one_worker(L160), _exchange(L183) (+19) | 16 |
| `pm/defaults.py` | 100 | — | canonical_default_name(L32), declined_path(L36), declined(L43), record_declined(L59), default_package_names(L72), default_packages(L79) | 6 |
| `pm/download_state.py` | 53 | — | partial_lock(L13), collect_partials(L36) | 1 |
| `pm/downloader.py` | 777 | _HttpsRedirectHandler(L84-104), DownloadError(L121-122), _RangeError(L141-142), _Remote(L146-149), HashError(L157-158), DownloadPaused(L161-162) (+4) | _pinned(L65), _host(L69), _loopback(L73), _https_context(L107), _validate_range(L125), _strong_etag(L152) (+5) | 4 |
| `pm/elf.py` | 90 | ElfError(L13-14) | _runpath_span(L17), _parse_runpath_span(L28), runpath(L59), set_runpath(L68) | 0 |
| `pm/environment.py` | 805 | ResolutionConflict(L89-90), BuildFailure(L93-94), PythonEnvironment(L423-805) | _should_compile_bytecode(L97), _is_bytecode_compile_failure(L111), _is_transport_failure(L125), _use_selective_uv_cache_seed(L135), classify_uv_failure(L146), _project_name(L169) (+9) | 13 |
| `pm/environments.py` | 812 | NoCommittedEnvironment(L562-564) | install_key(L21), dependency_home_root(L26), installs_root(L34), named_install_state_dir(L38), install_state_dir(L55), refuse_dependency_change(L59) (+47) | 9 |
| `pm/environments_adopt.py` | 160 | — | running_environment(L22), _shipped_environment(L41), _distributions(L53), _loaded_from_changed(L58), _replace(L74), adopt(L79) (+6) | 2 |
| `pm/extras.py` | 597 | — | _anchors(L75), _importable(L80), available(L94), _platform_gates(L103), extra_supported(L129), _evaluate_in_runtime(L166) (+21) | 9 |
| `pm/features.py` | 143 | FeatureProbeError(L24-25) | features_path(L28), write_features(L42), read_features(L53), declared_extras(L67), opt_in_extras(L76), installed_extras(L96) | 2 |
| `pm/filesystem.py` | 520 | _AclApi(L289-470) | is_junction(L23), _long_form(L42), long_root(L53), native(L60), lock_fd(L69), unlock_fd(L98) (+12) | 0 |
| `pm/generation_retirement.py` | 79 | — | superseded_generations(L27), _update_in_progress(L42), superseded_reason(L52), collect_unused(L65) | 3 |
| `pm/index_config.py` | 261 | — | is_forwarded(L46), is_index_redirect(L63), pip_config_candidates(L67), pip_conf_index_url(L101), hermes_npmrc(L116), user_npmrc(L124) (+7) | 1 |
| `pm/install.py` | 1316 | InstalledPackage(L132-135), _InstallOperation(L592-609) | _prepare_artifacts(L34), _lockfile(L62), _facts(L66), _store(L70), _heal_exec_bit(L74), _installed_location(L90) (+53) | 18 |
| `pm/install_states.py` | 191 | — | _provably_deleted(L40), _last_used(L46), _retention_seconds(L62), _is_orphan(L78), orphan_install_states(L92), _install_lock(L103) (+4) | 4 |
| `pm/launch.py` | 20 | — | main(L9) | 2 |
| `pm/libatomic.py` | 183 | — | _release_tokens(L37), _manager_order(L46), _host_install_command(L60), _is_root(L67), _command_plan(L71), install_before_lock(L90) (+5) | 1 |
| `pm/lock.py` | 431 | StaleLockRow(L74-75), Lockfile(L78-146), Facts(L161-345) | _read(L33), _write(L69), termux_docker_digest(L149), _tool_rows(L348), install_owner(L355), _record_install_state(L363) (+3) | 4 |
| `pm/native_build.py` | 66 | — | prepare_windows_environment(L24), source_build_environment(L47) | 4 |
| `pm/network.py` | 135 | — | is_transient(L32), edge_block(L48), _delay(L74), retry_network(L93) | 0 |
| `pm/nix_admission.py` | 254 | NixPackage(L20-67) | _unavailable(L70), nix_package(L80), _installed(L112), _unmet(L125), _feature_requirements(L159), _extra_requirements(L174) (+3) | 4 |
| `pm/operations.py` | 333 | — | _require_install_allowed(L22), build_environment(L29), lock_project(L69), stage_manager_runtime(L89), _environment_root(L119), _python(L128) (+9) | 12 |
| `pm/package.py` | 478 | InstallError(L61-66), Package(L96-257), DebPackage(L260-295), StatePackage(L379-389), Runner(L469-478) | denied_store_entry(L17), denied_entry_remedy(L49), compose_env(L69), deb_data_tar(L298), unpack_deb(L329), _untar_deb_payload(L336) (+6) | 2 |
| `pm/packages.py` | 2000 | BinaryPackage(L70-132), Dmgbuild(L136-161), _BionicDebArm(L164-194), Uv(L198-225), Python(L233-336), _UnresolvedPointerError(L472-473) (+19) | _uv_lock_digest(L339), _layout_digest(L357), _copy_seed_file(L370), _copy_seed_link(L393), _seed_entry(L414), _seed_tree(L430) (+29) | 19 |
| `pm/paths.py` | 77 | — | repo_root(L9), install_root(L13), install_stamp_path(L21), lockfile_path(L37), store_root(L41), partials_root(L47) (+3) | 2 |
| `pm/pip_check.py` | 97 | — | _normalize(L30), _parse_lock(L34), override_requirements(L51), overridden_versions(L66), unexpected_incompatibilities(L77) | 0 |
| `pm/plugin_declarations.py` | 995 | PythonDeclaration(L84-123), CoreBaseClosure(L207-212), WorkspaceMembershipAssessment(L850-857) | native_manifest_file(L11), _parsed(L33), _load_toml(L44), read_native_manifest(L50), manifest_version_error(L64), applicable_requirements(L126) (+29) | 6 |
| `pm/plugin_eviction.py` | 489 | PluginEviction(L197-264), _EvictingUpdate(L321-465) | _interpreter_version(L42), static_verdicts(L54), _discard(L84), _list(L91), _tree_names(L97), _disable(L113) (+7) | 13 |
| `pm/plugin_inputs.py` | 71 | Members(L14-18), Candidates(L22-24), Selection(L28-30), StagedUpdate(L34-36) | encode(L42), decode(L57) | 0 |
| `pm/plugins_state.py` | 278 | — | _profiles_root(L19), _selection_readers(L26), _bytes_or_none(L50), read_home_selection(L57), _parse_home_selection(L95), _enabled_from_config(L126) (+7) | 8 |
| `pm/pnpm_release_age.py` | 149 | — | is_release_age_failure(L26), _run(L30), _stage_inputs(L36), immature_picks(L49), _locked_versions(L74), _kept_versions(L85) (+3) | 2 |
| `pm/progress.py` | 186 | TextSink(L34-37), LiveTail(L58-146) | verbose_output(L40), _is_terminal(L51), run_contained(L149) | 0 |
| `pm/publication.py` | 273 | SelectionChanged(L46-48), PluginSelection(L129-180), StagedPlugin(L197-273) | _metadata_records(L23), candidate_members(L35), selection_projection(L57), _project(L73), selection_snapshot(L92), validate_manifest(L100) (+2) | 10 |
| `pm/receipt.py` | 328 | — | worker_context(L78), last_completed(L89), accept_worker_receipt(L93), _ambient_update_id(L104), _utc_now_iso(L120), _receipt_dir(L124) (+16) | 4 |
| `pm/recovery.py` | 228 | — | validate_environment(L31), repair_dependencies(L61), _baseline_gaps(L74), _image_covers_selection(L100), _select_image_environment(L121), _rebuild_shortfall(L139) (+2) | 9 |
| `pm/registry.py` | 176 | — | _builtins_loaded(L20), register(L34), get_package(L42), all_packages(L49), source_install_packages(L53), tool_roots(L64) (+3) | 2 |
| `pm/runtime.py` | 297 | — | runtime_environment(L23), _python(L36), _inputs(L42), is_runtime(L57), _install_stamp(L64), _resident_runtime(L76) (+9) | 12 |
| `pm/runtime_stage.py` | 52 | — | stage_runtime(L13) | 4 |
| `pm/security_packages.py` | 148 | Bws(L22-54), _SignedBinary(L57-99), IronProxy(L103-148) | — | 8 |
| `pm/shell.py` | 148 | — | _staged_bash(L39), windows_bash_candidates(L71), _bash_starts(L96), posix_bash_candidates(L121), bash(L135) | 2 |
| `pm/store.py` | 539 | Store(L424-539) | _native_machine(L40), _is_bionic_libc(L88), _elf_loader_is_musl(L107), _native_linux_uses_musl(L145), _is_musl_libc(L154), current_target(L176) (+14) | 5 |
| `pm/termux_libs.py` | 220 | PinMismatch(L41-42), PoolPackage(L65-69), Pin(L133-137), Retired(L141-145) | table_path(L45), load_table(L49), save_table(L53), parse_index(L75), _package(L97), index(L106) (+6) | 2 |
| `pm/testenv.py` | 54 | — | developer_tools(L25), testenv_root(L30), ensure_testenv(L34), testenv_python(L45), parse_extras(L52) | 3 |
| `pm/update.py` | 487 | Resolved(L100-119) | reuse_index_responses(L46), version_key(L62), minor_of(L77), best_in_minor(L85), resolve_best(L122), resolve_package(L166) (+15) | 3 |
| `pm/user_facing.py` | 156 | — | applies(L28), writable_copy(L36), _dirs(L75), _sealed_dirs(L83), _copy_dirs(L90), copies(L102) (+3) | 7 |
| `pm/uv_cache_health.py` | 190 | — | normalize(L44), _valid(L49), failed_cached_packages(L53), _stream_damaged(L79), _damaged(L99), _dist_name(L117) (+4) | 1 |
| `pm/uv_cache_prune.py` | 278 | — | _normalized(L27), _parse_requirement_name(L32), _parse_requirement_extras(L37), _parse_requirement_pin(L44), lock_package_names(L50), _build_system_requirements(L58) (+8) | 1 |
| `pm/worker.py` | 148 | — | _read_controls(L17), _serve(L44), main(L109) | 5 |
| `pm/worker_operations.py` | 39 | Operation(L14-20) | — | 0 |
| `pm/workspace.py` | 1152 | — | _member_ignored(L36), member_sources(L46), members_stamp(L52), _shared_member_inputs(L96), _requirements_inputs(L123), _shared_member_key(L128) (+37) | 12 |

## Package: `terminal_backends` (49 files, 17,960 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `terminal_backends/__init__.py` | 12 | — | — | 2 |
| `terminal_backends/backends.py` | 432 | — | _reject(L32), _record_unavailable_reason(L40), terminal_backend_unavailable_reason(L46), _ssh_config_from_config(L79), _local_config_from_config(L84), _container_config_from_config(L89) (+21) | 14 |
| `terminal_backends/config.py` | 317 | — | _quiet(L23), _parse_env_var(L33), home_profile_name(L51), profile_container_key(L76), _safe_getcwd(L81), _is_host_cwd(L97) (+19) | 5 |
| `terminal_backends/conformance.py` | 607 | Call(L54-59), RecordingSandboxEnvironment(L62-121), RecordingSandboxProvider(L124-147) | hosted_scope_for(L48), _bind(L153), call_tool(L158), _identity(L164), _env_for(L168), _marker(L175) (+20) | 13 |
| `terminal_backends/credential_files.py` | 452 | — | _get_registered(L46), _mount(L53), _contained_host_path(L57), _is_mountable_service_token(L71), _read_guard_allows_mount(L95), register_credential_file(L120) (+17) | 9 |
| `terminal_backends/daytona.py` | 217 | DaytonaEnvironment(L24-217) | — | 5 |
| `terminal_backends/docker.py` | 1394 | DockerEnvironment(L640-1394) | _normalize_forward_env_names(L60), _normalize_env_dict(L77), _sanitize_label_value(L101), _get_active_profile_name(L113), _container_identity(L120), _is_volatile_mount_spec(L131) (+25) | 9 |
| `terminal_backends/docker_egress.py` | 298 | — | _egress_proxy_args_for_docker(L29), _egress_reuse_fingerprint(L116), _egress_enforce_on_docker(L127), _critical_egress_env_names(L139), _env_flag_value(L154), _extra_args_egress_collisions(L180) (+5) | 2 |
| `terminal_backends/docker_ownership.py` | 313 | — | _daemon_remaps_users(L61), _handback_ids(L76), _record_path(L85), _inspect(L90), _runs_as_root(L103), _may_set_file_caps(L108) (+12) | 3 |
| `terminal_backends/env_passthrough.py` | 197 | — | _get_allowed(L35), _is_hermes_provider_credential(L46), register_env_passthrough(L68), _accepted(L86), _load_config_passthrough(L98), is_env_passthrough(L134) (+4) | 5 |
| `terminal_backends/environment.py` | 898 | FileFetchError(L87-88), EnvironmentConnectionError(L95-109), BaseEnvironment(L209-898) | shell_state_scope(L78), set_activity_callback(L112), get_activity_callback(L117), touch_activity_if_due(L127), get_sandbox_dir(L142), _save_json_store(L151) (+3) | 17 |
| `terminal_backends/environment_foreground.py` | 197 | — | _enter_foreground_spawn(L36), _leave_foreground_spawn(L46), _unregister_foreground_spawn(L63), _quiet_kill(L69), _quiet_start_graceful(L76), _finish_graceful_pending(L89) (+2) | 2 |
| `terminal_backends/environment_output.py` | 676 | RawTextWatch(L34-39), _BoundedOutputCollector(L42-351), ProcessHandle(L459-471), _ThreadedProcessHandle(L474-528) | _new_output_collector(L354), _finalize_wait_result(L385), _pipe_stdin(L400), _popen_bash(L441), _drain_stdout(L532), _drain_fd_select(L587) (+3) | 8 |
| `terminal_backends/environment_processes.py` | 184 | LongLivedProcessMixin(L30-184) | — | 3 |
| `terminal_backends/environment_session_env.py` | 369 | — | _secret_fd_token(L60), _secret_gen_token(L64), _secret_src_token(L69), _secret_restore_token(L74), _cwd_marker(L79), _cwd_fallback_marker(L83) (+14) | 0 |
| `terminal_backends/environment_wait.py` | 75 | _WaitTrace(L19-75) | — | 2 |
| `terminal_backends/fd_wait.py` | 58 | FdWaiter(L22-40) | open_fd_waiter(L43) | 0 |
| `terminal_backends/file_sync.py` | 520 | FileSyncManager(L192-520) | _sync_back_max_bytes(L69), _sync_back_temp_prefix(L83), _temp_entry_owner_alive(L90), _cleanup_stale_sync_back_temp(L99), iter_sync_files(L132), _resolve_host_path_str(L148) (+5) | 6 |
| `terminal_backends/hosted_scope.py` | 366 | CrossAgentHandleRefused(L33-34), HostedSandboxRequired(L37-39), SandboxIdentity(L43-52), ProcessRef(L56-60), ProcessStream(L64-71), ScopedEnvironment(L197-277) (+1) | hosted_scope(L74), sandbox_identity(L80), current_sandbox_key(L84), sandbox_visible(L90), sandbox_lexical_path(L99), producer_fields(L110) (+7) | 2 |
| `terminal_backends/lifecycle.py` | 406 | — | _create_configured_env(L30), _cleanup_env(L49), _settle_env_processes(L71), _teardown_env(L85), _clear_file_ops_cache(L106), _unregister_env(L115) (+13) | 9 |
| `terminal_backends/local.py` | 1745 | _PendingPosixGroupKill(L1071-1080), LocalEnvironment(L1418-1745) | _default_terminal_temp_dir(L65), cleanup_terminal_temp_cache(L74), _prune_terminal_temp_once(L136), _msys_to_windows_path(L150), _resolve_local_initial_cwd(L161), _windows_to_msys_path(L184) (+64) | 29 |
| `terminal_backends/local_env_policy.py` | 693 | — | _secret_source_bootstrap_env(L77), _left_core_env(L86), _build_provider_env_blocklist(L94), _build_adapter_secret_env(L133), _home_adapter_secret_env(L172), _registry_adapter_secret_env(L195) (+21) | 13 |
| `terminal_backends/local_pythonpath.py` | 162 | — | _state(L22), _same_path(L29), _build_hermes_repo_root_aliases(L34), _validated_runtime_venv(L73), _get_hermes_site_packages(L103), _strip_hermes_owned_pythonpath_and_runtime_markers(L132) (+1) | 4 |
| `terminal_backends/local_secret_handoff.py` | 193 | SecretHandoff(L109-193) | profile_secret_names(L32), _parse_records(L47), _named_generation(L66), _pipe_with(L75), _file_generation(L98) | 4 |
| `terminal_backends/macos_open.py` | 194 | — | _osascript_app(L46), _build_macos_open_raise_ladder(L56), _transform_macos_open_command(L133) | 0 |
| `terminal_backends/managed_modal.py` | 204 | ManagedModalEnvironment(L45-204) | _coerce_number(L29), _request_timeout_env(L36), _result(L41) | 5 |
| `terminal_backends/modal.py` | 444 | _AsyncWorker(L104-134), _ClientFlight(L145-155), _ClientBuildError(L258-263), ModalEnvironment(L266-444) | _snapshot_store(L29), _load_snapshots(L35), _update_snapshots(L39), _get_snapshot_restore_candidate(L43), _store_direct_snapshot(L53), _delete_direct_snapshot(L61) (+8) | 8 |
| `terminal_backends/path_utils.py` | 34 | — | sanitize_task_id_for_path(L19) | 0 |
| `terminal_backends/process_registry.py` | 2190 | ProcessSession(L125-238), ProcessRegistry(L265-2148) | _checkpoint_path(L49), format_uptime_short(L98), _not_found(L109), _completion_output(L113), transform_process_output(L2156), _redact_process_result(L2167) | 30 |
| `terminal_backends/process_registry_checkpoint.py` | 176 | ProcessCheckpointMixin(L15-176) | — | 8 |
| `terminal_backends/process_registry_env_log.py` | 97 | LogDelta(L9-16) | log_delta_command(L19), parse_log_delta_reply(L69), fallback_exit_code(L84) | 0 |
| `terminal_backends/process_registry_env_scope.py` | 44 | ProcessEnvScopeMixin(L18-44) | _in_env(L12) | 0 |
| `terminal_backends/process_registry_output_log.py` | 135 | ProcessOutputLogMixin(L80-135) | output_dir(L28), worker_output_log(L32), adoptable_log(L50), open_output_log(L56), _exit_path(L61), record_exit_command(L65) (+1) | 4 |
| `terminal_backends/process_registry_ownership.py` | 101 | ProcessOwnershipMixin(L12-101) | — | 4 |
| `terminal_backends/process_registry_results.py` | 130 | — | output_tail(L30), _result_paths(L36), save_completed_result(L56), _owns_result(L82), load_completed_results(L95) | 10 |
| `terminal_backends/process_registry_termination.py` | 191 | ProcessTerminationMixin(L19-191) | — | 2 |
| `terminal_backends/process_registry_wait.py` | 32 | — | max_wait_timeout(L11), process_deadline_floor(L19) | 0 |
| `terminal_backends/process_registry_wsl.py` | 34 | — | _is_wsl_launcher_command(L11) | 0 |
| `terminal_backends/pty_query_responder.py` | 118 | PtyQueryResponder(L34-118) | — | 0 |
| `terminal_backends/remote_common.py` | 99 | — | load_hermes_env_vars(L14), resolve_passthrough_env(L23), prepend_unset(L63), client_env_with(L71), run_capture(L77), bash_argv(L86) (+1) | 6 |
| `terminal_backends/ssh.py` | 368 | SSHEnvironment(L91-368) | _ensure_ssh_available(L32), _sync_error(L40), _is_private_runtime_dir(L51), _open_control_dir(L64) | 7 |
| `terminal_backends/streams.py` | 272 | PortForward(L160-238) | exec_prefix(L28), _plugin_exec_prefix(L54), sandbox_temp_dir(L75), remote_argv(L81), shell_joined(L97), remote_command(L102) (+6) | 3 |
| `terminal_backends/sudo.py` | 569 | — | get_sudo_prompt_command(L38), _get_sudo_password_cache_scope(L43), _get_cached_sudo_password(L59), _set_cached_sudo_password(L66), _reset_cached_sudo_passwords(L76), _register_piped_sudo_password(L82) (+15) | 10 |
| `terminal_backends/sudo_askpass.py` | 372 | — | build_prologue(L133), fill_timeout_token(L149), _option_words_carry_own_input(L176), has_own_stdin_or_askpass(L211), _counted_sudo_words(L224), sudo_command_words(L251) (+2) | 1 |
| `terminal_backends/sudo_password_note.py` | 60 | — | backend_label(L24), note_sudo_password_sent(L38), _reset_noted_backends(L57) | 0 |
| `terminal_backends/teardown_scope.py` | 171 | — | _bind_launch_home_here(L35), profile_home_scope(L44), teardown_in_progress(L92), owner_scope(L108), finalizer_must_hand_off(L119), start_finalizer_worker(L130) (+2) | 6 |
| `terminal_backends/terminal_scope.py` | 313 | TerminalPolicyUnavailable(L35-36), TerminalPolicyRefusal(L39-44), DeferredTerminalPolicy(L73-93) | set_terminal_scope(L47), reset_terminal_scope(L69), get_terminal_scope(L96), enforce_no_refusal(L103), terminal_env(L117), _apply_terminal_mapping(L131) (+7) | 8 |
| `terminal_backends/vercel_sandbox.py` | 424 | VercelSandboxEnvironment(L157-424) | _ensure_vercel_sdk(L43), _transport_error_types(L62), _is_transient_vercel_error(L76), _retry_vercel_call(L93), _result_parts(L104), _snapshot_store(L116) (+6) | 7 |
| `terminal_backends/workspace_paths.py` | 407 | — | _expand_tilde(L32), _expand_sandbox_tilde(L55), _hosted_tilde(L71), _terminal_env_type_for_task(L78), _uses_container_paths(L104), container_backend_for_task(L111) (+17) | 9 |

## Package: `<root>` (34 files, 14,753 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `batch_runner.py` | 1028 | BatchRunner(L431-867) | _normalize_tool_stats(L70), _normalize_tool_error_counts(L82), _merge_tool_stats(L91), _merge_reasoning_stats(L100), _tool_call_succeeded(L106), _extract_tool_stats(L125) (+12) | 8 |
| `cli.py` | 1820 | _VoiceInputMessage(L817-831), _SeededQueryMessage(L834-847), _ChatTurn(L862-879), HermesCLI(L886-1541) | _lazy_shim(L245), format_duration_compact(L256), _reverse_alias_for_display(L275), format_token_count_compact(L309), get_tool_definitions(L395), _mark_tui_input_modes_active(L436) (+23) | 73 |
| `hermes_bootstrap.py` | 627 | _Urllib3ConnectionPatcher(L166-190), RelaunchExit(L575-578) | _interleave_addrinfos(L33), _quiet_unregister(L48), _happy_eyeballs_create_connection(L55), _patch_urllib3_create_connection(L149), install_happy_eyeballs_socket_connect(L193), apply_windows_utf8_bootstrap(L227) (+9) | 9 |
| `hermes_constants.py` | 1626 | — | set_hermes_home_override(L30), reset_hermes_home_override(L50), get_hermes_home_override(L55), _expand_hermes_home(L66), _platform_default_hermes_home(L71), _get_platform_default_hermes_home(L81) (+93) | 9 |
| `hermes_constants_scratch.py` | 548 | _PruneLogHandler(L40-48) | _open_prune_log(L51), _tree_bytes(L80), subtree_touch_state(L107), _scan_subtree(L117), subtree_touched_since(L146), _under(L159) (+12) | 4 |
| `hermes_constants_scratch_detach.py` | 69 | — | spawn_prune(L27), _encode_lineage(L49), run(L54) | 3 |
| `hermes_constants_scratch_stuck.py` | 192 | — | tracking_supported(L41), is_permission_error(L45), _fingerprint(L49), _accessible(L58), _still_stuck(L66), _read(L77) (+7) | 1 |
| `hermes_dir_acl.py` | 485 | ReparsePointRefused(L57-58) | is_reparse_point(L61), process_elevation(L77), process_elevation_type(L86), _token_dword(L93), process_is_elevated(L129), _strip_win32_prefix(L136) (+18) | 1 |
| `hermes_logging.py` | 1077 | _RedactingStdio(L166-179), DisplayNameFormatter(L311-315), _ComponentFilter(L318-326), _ManagedRotatingFileHandler(L491-642), _ProfileRoutingFileHandler(L670-813), _NonFormattingQueueHandler(L833-843) | _portalocker_probe(L38), _line_buffer_piped_stdout(L116), _safe_stderr(L147), redact_detached_stdio(L182), _is_windows_concurrent_log_lock_timeout(L190), _warn_windows_lock_timeout_once(L208) (+23) | 5 |
| `hermes_scope.py` | 326 | Principal(L38-45), System(L49-56), Group(L60-68), Fence(L85-95), Scope(L99-149), TurnScope(L153-171) (+6) | _positive_int(L79), current_state(L232), current_scope(L237), _fold(L262), push_state(L284), _agent(L294) (+1) | 0 |
| `hermes_startup_watchdog.py` | 513 | StartupWatchdogHandle(L177-421) | _process_hermes_home(L100), get_startup_watchdog_dump_path(L107), startup_watchdog_disabled(L113), resolve_startup_watchdog_timeout(L118), _append_dump(L136), _write_dump_record(L147) (+8) | 2 |
| `hermes_state.py` | 655 | _SessionDB(L196-540), _AsyncSessionDB(L556-569) | _transcript_view(L109), _media_root(L117), _scope_of(L123), _file_identity(L129), _held(L143), _reap_collected_stacks(L169) (+11) | 12 |
| `hermes_state_common.py` | 17 | — | — | 0 |
| `hermes_state_loop_guard.py` | 143 | LoopSessionDBCall(L34-35) | _on_event_loop(L38), _caller(L46), _check(L64), install(L86), uninstall(L110), recorded(L121) (+2) | 2 |
| `hermes_state_registry.py` | 37 | — | acquire(L14), release(L27), release_or_close(L35) | 1 |
| `hermes_time.py` | 170 | — | deadline_clock(L44), _repair_surrogates(L55), safe_strftime(L72), _env_timezone(L87), _timezone_cache_identity(L98), _resolve_timezone_name(L103) (+5) | 4 |
| `hermes_yaml.py` | 138 | _Yaml11Resolver(L16-20) | _release_loader(L38), _load(L59), safe_load(L68), safe_dump(L82), safe_dump(L89), safe_dump(L95) (+1) | 0 |
| `lineage_adoption.py` | 93 | — | _row_count(L18), _import_entry(L22), _result_dict(L26), adopt_session_lineage(L35), _retire_donor_segment(L74) | 3 |
| `model_tools.py` | 20 | — | — | 6 |
| `persistence_assembly.py` | 377 | Persistence(L69-114) | transcript_write_patience_s(L49), profile_scope(L117), store_owner_name(L138), _provider_for_home(L155), _assemble(L189), _state_db(L199) (+14) | 9 |
| `process_identity.py` | 172 | LocalPidNamespace(L44-54) | _resolve_local_pid_namespace(L66), _local_pid_namespace(L77), pid_namespace_id(L88), holder_namespace_token(L95), _recorded_namespace(L104), _qualify(L110) (+3) | 0 |
| `registration_lifecycle.py` | 95 | ReplacementLease(L24-37), ReplacementCoordinator(L40-92) | same_registration(L16) | 0 |
| `run_agent.py` | 1627 | _StreamErrorEvent(L202-213), AIAgent(L216-1459) | _launch_cwd_for_session(L44), _gateway_origin_json(L58), _quietly(L151), _call_engine_hook(L159), _positive_int(L169), _review_should_defer(L174) (+7) | 70 |
| `session_keys.py` | 15 | — | profile_from_session_key(L8) | 1 |
| `session_rescue.py` | 23 | — | divert_session_transcript_jsonl(L10) | 1 |
| `session_retention.py` | 274 | — | emit_session_deleted(L28), remove_session_files(L61), collect_retired_spillover(L67), collect_retired_media(L91), after_sessions_removed(L103), archive_sessions(L112) (+3) | 10 |
| `setup.py` | 99 | _GuardedSdist(L49-53) | _root_py_modules(L87) | 0 |
| `sqlite_support.py` | 1073 | WalUnsupportedError(L198-202) | _mode_from_row(L65), _on_disk_journal_mode(L70), _apply_wal_size_limit(L94), _darwin_pragma(L104), _apply_macos_checkpoint_barrier(L111), _enforce_macos_synchronous_full(L125) (+42) | 5 |
| `storage_errors.py` | 187 | — | is_malformed_db_error(L32), _sqlite_primary_code(L46), is_sqlite_lock_error(L52), _typed_cause(L62), is_lock_contention(L69), is_disk_full_error(L88) (+2) | 1 |
| `storage_limits.py` | 24 | — | _configured_transcript_limit(L6), resolved_max_resume_messages(L19), resolved_max_export_messages(L23) | 1 |
| `storage_user_copy.py` | 195 | StorageFailure(L21-25) | error_type_name(L106), describe_storage_failure(L118), storage_failure_details(L131), set_last_init_error(L150), get_last_init_error(L158), format_session_db_unavailable(L163) | 4 |
| `toolset_distributions.py` | 106 | — | _dist(L14), get_distribution(L49), list_distributions(L54), validate_distribution(L58), _entry_members(L62), sample_toolsets_from_distribution(L67) (+1) | 1 |
| `toolsets.py` | 34 | — | — | 2 |
| `trajectory_compressor.py` | 868 | CompressionConfig(L107-150), TrajectoryMetrics(L154-179), AggregateMetrics(L187-244), _RunProgress(L259-279), TrajectoryCompressor(L282-736) | _response_finish_reason(L42), _effective_temperature_for_model(L57), _load_jsonl(L73), _write_jsonl(L88), _mean(L182), _load_cli_config(L743) (+5) | 8 |

## Package: `approval` (42 files, 10,622 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `approval/__init__.py` | 22 | — | — | 1 |
| `approval/clarify_batch.py` | 31 | — | settle_batch(L15) | 0 |
| `approval/clarify_gateway.py` | 301 | _ClarifyEntry(L20-31) | register(L49), wait_for_response(L65), resolve_gateway_clarify(L107), get_pending(L118), get_pending_for_session(L128), _match_label(L140) (+12) | 5 |
| `approval/context.py` | 441 | — | _ctx(L21), set_hermes_interactive_context(L41), reset_hermes_interactive_context(L46), _is_interactive_cli(L51), _fire_approval_hook(L57), gateway_approval_surface(L79) (+31) | 13 |
| `approval/detection/__init__.py` | 29 | — | — | 1 |
| `approval/detection/ansi_c.py` | 135 | — | _decode_escape(L18), _ansi_c_span_end(L31), _single_quoted(L37), expand_ansi_c_quotes(L44), _is_shell_comment_start(L63), _skip_continuations(L77) (+1) | 0 |
| `approval/detection/applescript.py` | 306 | — | _program_name(L70), classify_osascript(L81), _classify(L91), _mentions_osascript(L126), _strip_layout(L139), _runs_its_arguments(L163) (+5) | 2 |
| `approval/detection/config_set.py` | 33 | — | — | 0 |
| `approval/detection/deny_projection.py` | 90 | — | _dequoted_escape(L25), _deny_projection_variants(L32) | 5 |
| `approval/detection/env_split.py` | 204 | — | _split_env_string(L16), _split_env_string_unresolved(L74), _executable_field(L130), _env_split_payload(L153) | 3 |
| `approval/detection/fetch_exec.py` | 205 | DownloadThenRunMatcher(L73-182) | _launcher_wrappers_re(L27), _base(L68), heredoc_scan_sources(L188) | 2 |
| `approval/detection/git_options.py` | 84 | — | _git_option(L40), _git_with_tail(L48), _join_escaped_word_chars(L77) | 0 |
| `approval/detection/grep_spans.py` | 83 | — | _quoted_grep_pattern_spans(L9), _grep_safe_detection_variant(L77) | 2 |
| `approval/detection/hermes_store.py` | 33 | — | — | 1 |
| `approval/detection/home_fold.py` | 193 | — | _spell_component(L21), _fold_matches(L31), _home_prefix_fold_regex(L64), _fold_home_prefixes(L89), _msys_drive_spellings(L103), _path_below(L112) (+4) | 2 |
| `approval/detection/parser_budget.py` | 299 | ParserBudgetExceeded(L38-39), _Budget(L42-54) | parser_budget(L58), active(L70), charge(L74), memo(L81), _scan_key(L101), record_scan(L105) (+8) | 1 |
| `approval/detection/patterns.py` | 1871 | _PipeRemoteToShellMatcher(L288-311), _DevSocketRedirectMatcher(L320-331) | _hardline_rm_path(L154), _contains_shell_carrier(L334), _mask_quoted_prose(L342), _check_sudo_stdin_guard(L358), detect_hardline_command(L366), _hardline_fallback(L393) (+41) | 22 |
| `approval/detection/pipe_launchers.py` | 39 | — | _pipe_launcher_re(L26) | 0 |
| `approval/detection/quoted_args.py` | 170 | _Word(L38-60) | _blank_arithmetic(L63), _rewrite(L75), _rewrite_words(L95), unquoted_word_variant(L142) | 4 |
| `approval/detection/quoted_newlines.py` | 38 | — | _mask_quoted_newlines(L6), _mask_quoted_newlines_span(L19) | 1 |
| `approval/detection/remote_vcs.py` | 100 | — | detect_remote_writes(L86) | 4 |
| `approval/detection/self_repo_guard.py` | 567 | _Heredoc(L59-63), _ShellContext(L67-70) | get_running_source_root(L73), _resolve(L79), _is_within(L86), _executable_name(L92), _shell_words_at(L96), _consume_options(L113) (+25) | 5 |
| `approval/detection/shell_heredoc.py` | 360 | — | _span_end(L48), _mask_simple_quotes(L58), _parse_heredoc_operator(L84), _is_fd_redirect_ampersand(L132), _scan_heredoc_command_unit(L139), _heredoc_feeds_only_inert_owner(L195) (+7) | 0 |
| `approval/detection/shell_tokens.py` | 82 | — | _backtick_end_from(L9), _shell_tokens_with_spans(L17) | 1 |
| `approval/detection/sudo_stdin.py` | 186 | — | _sudo_requests_stdin(L42), _case_bodies_marked(L67), _env_split_operand(L79), _unprojected_env_split_runs_sudo(L100), _wrapper_chain_sudo_starts(L118), _scan(L131) (+3) | 6 |
| `approval/detection/variation_selectors.py` | 19 | — | — | 0 |
| `approval/detection/windows_hardline.py` | 78 | — | whatif_preview_is_real(L37), windows_whatif_strict_patterns(L46), _win_cmdpos(L53), windows_hardline_patterns(L62) | 0 |
| `approval/detection/wmic.py` | 67 | WmicShadowDeleteMatcher(L23-67) | — | 1 |
| `approval/detection/wrappers.py` | 456 | — | _short_bundle(L99), _long_option(L109), _skip_redirects(L120), _option_kind(L132), _is_query_option(L144), _is_env_split_option(L156) (+12) | 2 |
| `approval/floors.py` | 268 | — | _match_user_deny_rule(L27), _user_deny_block_result(L61), _save_blocked_payload(L76), _hardline_block_result(L119), _sudo_stdin_block_result(L137), _evaluates_quoted_subscript(L168) (+3) | 8 |
| `approval/gate.py` | 1615 | _Unattended(L741-764), _GateSpec(L898-912) | _get_denial_breaker_threshold(L75), _record_denial(L83), _reset_denials(L94), _denial_breaker_addendum(L100), register_gateway_notify(L129), unregister_gateway_notify(L136) (+67) | 25 |
| `approval/gateway_wait.py` | 312 | _ApprovalEntry(L26-59) | _identity_digest(L62), _same_answerers(L66), _poll_event(L77), _cancel_cause(L109), _finish(L122), _hook_choice(L130) (+2) | 6 |
| `approval/human_input_hooks.py` | 72 | HumanInputRequest(L22-26) | _redacted(L29), _identity(L38), _fire(L52), human_input_request(L61) | 4 |
| `approval/human_wait.py` | 160 | _HumanWaitState(L20-26) | human_wait_ceiling(L38), _clamped_window_seconds(L53), _human_wait_state(L60), _resolve_key(L78), activity_heartbeat(L85), human_wait_window(L99) (+1) | 3 |
| `approval/notify_lease.py` | 110 | NotifyLease(L17-62) | acquire(L65), revoke_session_locked(L74), stranded_denial(L83), current(L99), run(L104) | 2 |
| `approval/prompt.py` | 376 | Unanswered(L57-66) | prompt_dangerous_approval(L20), _read_choice(L83), callback_accepts(L99), _ask_human(L110), get_plugin_manager(L185), _attempt(L194) (+5) | 9 |
| `approval/provenance.py` | 49 | — | preapproved_result(L11), allowlisted_result(L21), preapproval_note(L39) | 0 |
| `approval/slash_confirm.py` | 93 | — | register(L29), get_pending(L41), clear(L48), _is_stale(L54), clear_if_stale(L58), resolve(L68) | 1 |
| `approval/smart.py` | 248 | — | _next_comment(L37), _comment_spans(L63), _has_heredoc(L75), _strip_line_comment(L91), _strip_shell_comments(L97), _get_smart_policy(L148) (+3) | 5 |
| `approval/threat_patterns.py` | 270 | — | mask_negated_forget(L60), _compile(L173), _collapse_ws(L192), scan_for_threats(L196), _window_has_match(L235), first_threat_message(L256) | 0 |
| `approval/write_approval.py` | 416 | GateDecision(L158-166) | write_approval_enabled(L47), _normalize_enabled(L58), _pending_path(L68), _pending_files(L72), stage_write(L77), list_pending(L95) (+16) | 10 |
| `approval/yolo.py` | 111 | — | _persist(L21), toggle_session_yolo(L31), restore_session_yolo(L46), apply_launch_yolo(L59), restore_gateway_yolo(L74), transfer_session_yolo(L93) (+1) | 2 |

## Package: `speech` (33 files, 10,068 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `speech/__init__.py` | 10 | — | — | 0 |
| `speech/audio_container.py` | 56 | — | sniff_container(L26), sniff_audio_ext(L48) | 0 |
| `speech/command_provider.py` | 419 | — | shell_quote_context(L32), quote_command_placeholder(L63), render_command_template(L82), _signal_process_tree(L109), terminate_command_process_tree(L125), command_env_passthrough(L154) (+14) | 7 |
| `speech/synthesis/__init__.py` | 13 | — | — | 0 |
| `speech/synthesis/delivery.py` | 425 | AudioDeliveryProfile(L112-122) | _origin(L32), _section(L38), _positive_int(L68), _resolve_max_text_length(L73), _resolve_audio_delivery_profile(L131), _pack_under_cap(L147) (+14) | 6 |
| `speech/synthesis/lifecycle.py` | 308 | — | _local_tts_warmers(L58), _signal_user_tts_provider(L65), warm_tts_provider(L103), _signal_release(L148), _drop_local_models(L154), release_tts_provider(L167) (+10) | 9 |
| `speech/synthesis/local.py` | 195 | — | _tts_cache_get_or_load(L40), _run_helper(L53), _generate_neutts(L61), _get_piper_voices_dir(L80), _resolve_piper_voice_path(L88), _load_piper_voice_for_config(L116) (+3) | 2 |
| `speech/synthesis/neutts_synth.py` | 77 | — | _write_wav(L16), main(L29) | 0 |
| `speech/synthesis/openai_compatible.py` | 219 | — | _managed_openai_audio_route(L35), _resolve_openai_audio_client_config(L42), _has_openai_audio_backend(L74), _openai_extra_body(L83), _is_response_format_rejection(L95), _openai_speech_create_with_format_fallback(L113) (+2) | 5 |
| `speech/synthesis/plugins.py` | 132 | — | _lookup_plugin_provider(L21), _plugin_route_key(L36), _plugin_voice_kwargs(L47), _plugin_pcm_streaming_provider(L57), _dispatch_to_plugin_provider(L82), _plugin_provider_is_voice_compatible(L113) (+1) | 4 |
| `speech/synthesis/providers.py` | 617 | _MiniMaxTTSRuntime(L346-352) | _config_bool(L64), _tts_response_format_from_path(L72), _require_key(L78), _response_has_explicit_stream(L87), _close_response(L95), _read_tts_response_bytes(L102) (+22) | 7 |
| `speech/synthesis/speaker.py` | 408 | _SyncSentencePipeline(L101-155), _StreamerPlayback(L158-330) | _align_int16_chunks(L31), _play_via_tempfile(L46), _drain_chunks(L73), _first_written_artifact(L78), stream_tts_to_speaker(L333) | 5 |
| `speech/synthesis/streaming.py` | 556 | SentenceChunker(L75-117), StreamingTTSProvider(L120-144), _PluginPCMStreamer(L174-189), ElevenLabsStreamer(L230-249), OpenAIStreamer(L277-316), GeminiStreamer(L320-374) (+1) | _resolve_key(L32), _gemini_key(L43), mark_speech_interrupted(L55), take_speech_interrupted(L60), register(L150), _try_instantiate(L157) (+6) | 9 |
| `speech/synthesis/text_normalize.py` | 300 | — | strip_markdown_for_tts(L59), _normalize_temperature_ranges(L84), normalize_symbols_for_tts(L97), _is_dense_identifier(L156), prune_identifier_tokens_for_tts(L180), smooth_whitespace_for_tts(L189) (+4) | 0 |
| `speech/transcription/__init__.py` | 13 | — | — | 0 |
| `speech/transcription/audio.py` | 279 | — | _find_binary(L30), _run_quiet(L44), _run_ffmpeg_stt_encode(L57), _transcode_audio_for_stt(L64), _validate_audio_file_size(L84), _validate_audio_source_file(L95) (+7) | 4 |
| `speech/transcription/chunking.py` | 157 | — | upload_limit(L52), _fits(L60), exceeds_upload_limit(L68), _too_large(L75), _silence_midpoints(L81), _cut_points(L94) (+2) | 3 |
| `speech/transcription/cloud.py` | 484 | — | _has_xai_stt_credentials(L37), _with_openai_client(L42), _cloud_failure(L84), _sdk_prompt_kwargs(L94), _transcribe_groq(L99), _transcribe_openai(L128) (+11) | 11 |
| `speech/transcription/command.py` | 278 | — | _read_command_stt_output(L61), _normalize_command_stt_input(L70), _transcribe_command_stt(L89), _unregistered_stt_provider_error(L142), _dispatch_to_plugin_provider(L156), _enforce_prompt_length_limit(L228) (+1) | 8 |
| `speech/transcription/lease.py` | 93 | — | warm_stt_provider(L32) | 2 |
| `speech/transcription/local.py` | 344 | — | _normalize_local_stt_language(L40), _get_local_command_template(L62), _has_local_command(L75), _normalize_local_model(L79), _try_lazy_install_stt(L93), _looks_like_cuda_lib_error(L128) (+11) | 6 |
| `speech/transcription/settings.py` | 129 | STTResponseError(L76-82) | _error_result(L71), normalize_xai_stt_model(L85), _ok_result(L94), _lazy_ensure_quietly(L98), _process_error_detail(L108), _log_prompt_unsupported(L120) (+1) | 2 |
| `speech/transcription/streaming.py` | 543 | Resampler(L51-84), StreamingSession(L87-177), _WebSocketSession(L180-257), OpenAIRealtimeSession(L260-317), XAIStreamingSession(L320-373), ElevenLabsRealtimeSession(L376-426) (+1) | streaming_enabled(L450), _openai_credentials(L454), _builtin_session(L468), _plugin_session(L497), streaming_available(L506), open_streaming_session(L520) | 7 |
| `speech/transcription/transcriber.py` | 605 | — | _resolve_provider_key(L51), _safe_find_spec(L57), _load_stt_config(L87), is_stt_enabled(L96), _resolve_stt_language(L101), _openai_audio_unavailable_reason(L117) (+27) | 11 |
| `speech/transcription/whisper_cpp.py` | 79 | — | _model_dir(L29), _file_signature(L33), whisper_cpp_command(L41), ensure_whisper_cpp_models(L59) | 3 |
| `speech/voice/__init__.py` | 6 | — | — | 0 |
| `speech/voice/client_config.py` | 259 | — | _client_direct_enabled(L33), _relay(L49), _section(L54), _direct(L60), stt_hallucination_filter(L65), _deepinfra_model(L80) (+3) | 8 |
| `speech/voice/live.py` | 186 | — | voice_live_turn_note(L84), _voice_section(L93), _live_section(L102), voice_chat_mode(L107), _resolve_credentials(L114), live_instructions(L126) (+3) | 2 |
| `speech/voice/mode.py` | 1549 | _RecorderBase(L551-587), TermuxAudioRecorder(L590-661), AudioRecorder(L664-932), _BargeDetector(L1335-1407) | _import_audio(L45), _sounddevice_output_allowed(L64), _play_int16_via_tempfile(L76), _write_wav_frames(L90), _unlink_quietly(L99), _audio_unavailable_reason(L106) (+45) | 11 |
| `speech/voice_mode_transcript.py` | 110 | — | _voice_config(L10), is_whisper_hallucination(L36), _load_voice_stop_phrases(L46), is_voice_stop_phrase(L59), _normalize_for_echo_compare(L79), is_tts_echo(L83) (+1) | 1 |
| `speech/wake_word/__init__.py` | 5 | — | — | 0 |
| `speech/wake_word/engines.py` | 281 | _Engine(L40-66), _OpenWakeWordEngine(L78-140), _SherpaKwsEngine(L177-254), _PorcupineEngine(L257-281) | _ww(L26), _ensure_dep(L31), _looks_like_path(L69), _sub(L73), _sherpa_model_root(L152), _ensure_sherpa_model(L157) | 3 |
| `speech/wake_word/listener.py` | 933 | WakeWordInUse(L69-70), _Capture(L430-487), WakeWordDetector(L490-750) | _bundled_wakeword_path(L90), load_wake_word_config(L95), _get(L104), _clamped(L109), _provider(L118), _input_device(L128) (+38) | 9 |

## Package: `skills` (47 files, 9,778 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `skills/media/youtube-content/scripts/fetch_transcript.py` | 124 | — | extract_video_id(L26), format_timestamp(L40), fetch_transcript(L50), main(L76) | 0 |
| `skills/productivity/google-workspace/scripts/_hermes_home.py` | 42 | — | — | 1 |
| `skills/productivity/google-workspace/scripts/_secure_storage.py` | 35 | — | write_private_json(L13) | 0 |
| `skills/productivity/google-workspace/scripts/google_api.py` | 1320 | — | _normalize_authorized_user_payload(L58), _ensure_authenticated(L65), _stored_token_scopes(L72), _gws_binary(L83), _gws_env(L90), _run_gws(L96) (+35) | 0 |
| `skills/productivity/google-workspace/scripts/gws_bridge.py` | 117 | — | get_token_path(L22), _normalize_authorized_user_payload(L26), refresh_token(L33), get_valid_token(L83), main(L102) | 0 |
| `skills/productivity/google-workspace/scripts/setup.py` | 443 | — | _normalize_authorized_user_payload(L68), _load_token_payload(L75), _missing_scopes_from_payload(L82), _format_missing_scopes(L90), install_deps(L99), _ensure_deps(L113) (+10) | 1 |
| `skills/productivity/maps/scripts/maps_client.py` | 1297 | — | _tags_for(L127), print_json(L149), error_exit(L154), http_get(L164), http_get_text(L202), http_post(L235) (+20) | 0 |
| `skills/productivity/microsoft-office/scripts/csv_to_xlsx.py` | 104 | — | infer(L34), main(L53) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_comments.py` | 289 | — | q(L40), _comments_root(L46), _anchored_texts(L58), list_comments(L76), _split_run(L96), find_anchor_runs(L110) (+5) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_common.py` | 92 | — | iter_all_paragraphs(L7), _iter_container(L21), _iter_table(L27), iter_part_roots(L35), replace_in_paragraph(L50) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_create.py` | 177 | — | apply_page(L51), add_styles(L63), add_runs(L81), add_block(L95), main(L141) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_edit.py` | 250 | — | _q(L42), cmd_replace(L46), cmd_set_cell(L53), cmd_insert(L59), cmd_delete(L69), cmd_style(L76) (+6) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_read.py` | 174 | — | cell_text(L27), table_to_rows(L39), append_part_text(L43), extract_text(L54), extract_structure(L70), styles_used(L90) (+3) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_revisions.py` | 146 | — | q(L40), _iter_revision_elements(L47), _rev_text(L53), _rev_record(L58), _unwrap(L68), _apply(L78) (+2) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_template.py` | 70 | — | main(L30) | 0 |
| `skills/productivity/microsoft-office/scripts/docx_validate.py` | 156 | — | _issue(L45), _rel_target(L49), validate(L54), main(L145) | 0 |
| `skills/productivity/microsoft-office/scripts/pptx_create.py` | 228 | — | style_run(L61), add_bullets(L78), copy_layout_placeholder(L90), set_slide_title(L103), build_slide(L117), main(L199) | 0 |
| `skills/productivity/microsoft-office/scripts/pptx_edit.py` | 436 | — | _run_format_key(L57), normalize_runs(L65), replace_in_text_frame(L85), iter_text_frames(L113), replace_text(L125), _read_chart_data(L133) (+12) | 0 |
| `skills/productivity/microsoft-office/scripts/pptx_from_template.py` | 88 | — | fill_tokens(L22), find_layout(L30), add_slides(L40), main(L56) | 0 |
| `skills/productivity/microsoft-office/scripts/pptx_read.py` | 131 | — | iter_shapes(L20), chart_info(L29), slide_record(L44), export_images(L72), main(L90) | 0 |
| `skills/productivity/microsoft-office/scripts/pptx_render.py` | 93 | — | find_tools(L24), render(L36), main(L71) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_create.py` | 259 | — | parse_typed(L81), apply_cell(L89), ref_from_range(L140), add_chart(L146), add_conditional(L158), build_sheet(L172) (+1) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_edit.py` | 263 | — | infer(L57), parse_idx(L76), add_table(L83), table_append(L95), main(L105) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_read.py` | 160 | — | jsonable(L39), sheet_rows(L45), cmd_sheets(L49), cmd_notes(L69), cmd_names(L82), cmd_formulas(L87) (+1) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_recalc.py` | 111 | — | count_cached(L36), main(L53) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_restructure.py` | 397 | RefRewriter(L107-212) | shift_point(L69), shift_span(L80), shift_range(L89), shift_dimensions(L215), _rewrite_formulas(L236), _shift_freeze_panes(L249) (+1) | 0 |
| `skills/productivity/microsoft-office/scripts/xlsx_to_csv.py` | 69 | — | to_text(L24), main(L37) | 0 |
| `skills/productivity/pdf/scripts/_raster.py` | 76 | — | available_backends(L13), missing_hints(L26), rasterize_page(L34), _via_pdfium(L49), _via_pdftoppm(L61) | 0 |
| `skills/productivity/pdf/scripts/extract_marker.py` | 88 | — | convert(L19), check_requirements(L53) | 0 |
| `skills/productivity/pdf/scripts/extract_pymupdf.py` | 101 | — | extract_text(L15), extract_markdown(L24), extract_tables(L29), extract_images(L39), show_metadata(L56) | 0 |
| `skills/productivity/pdf/scripts/pdf_create.py` | 130 | — | _reconfigure_stdio(L26), build_pdf(L34), main(L118) | 0 |
| `skills/productivity/pdf/scripts/pdf_fill_form.py` | 113 | — | main(L19) | 0 |
| `skills/productivity/pdf/scripts/pdf_form_layout.py` | 168 | — | _boxes_overlap(L36), _box_gap(L40), _page_size(L46), _check_box(L54), validate(L69), render_overlay(L102) (+1) | 0 |
| `skills/productivity/pdf/scripts/pdf_make_form.py` | 145 | — | _reconfigure_stdio(L36), _page_size(L44), build_form(L52), main(L132) | 0 |
| `skills/productivity/pdf/scripts/pdf_merge.py` | 50 | — | main(L11) | 0 |
| `skills/productivity/pdf/scripts/pdf_meta.py` | 115 | — | main(L24) | 0 |
| `skills/productivity/pdf/scripts/pdf_page_image.py` | 99 | — | parse_pages(L19), main(L39) | 0 |
| `skills/productivity/pdf/scripts/pdf_read.py` | 153 | — | _reconfigure_stdio(L12), _need(L20), read_text(L28), read_tables(L37), read_meta(L57), read_fields(L106) (+1) | 0 |
| `skills/productivity/pdf/scripts/pdf_secure.py` | 71 | — | main(L14) | 0 |
| `skills/productivity/pdf/scripts/pdf_split.py` | 84 | — | parse_pages(L10), main(L29) | 0 |
| `skills/productivity/pdf/scripts/pdf_stamp.py` | 143 | — | parse_pages(L23), build_overlay(L42), main(L76) | 0 |
| `skills/productivity/pdf/scripts/pdf_watermark.py` | 51 | — | main(L10) | 0 |
| `skills/research/arxiv/scripts/search_arxiv.py` | 114 | — | search(L20) | 0 |
| `skills/research/grounded-citations/scripts/_hermes_home.py` | 23 | — | — | 1 |
| `skills/research/grounded-citations/scripts/sources.py` | 677 | _LedgerLock(L107-147) | resolve_ledger_path(L65), normalize_url(L74), load_ledger(L88), save_ledger(L100), _by_url(L155), add_sources(L159) (+12) | 0 |
| `skills/software-development/github/scripts/git-credential-token.py` | 65 | — | _decode(L14), _token_from_url(L23), main(L45) | 0 |
| `skills/web/blocked-page-recovery/scripts/recover_page.py` | 241 | — | _fetch(L57), _fetch_follow(L78), _page_title(L90), validate(L95), try_wayback(L113), try_archive_today(L148) (+3) | 0 |

## Package: `acp_adapter` (22 files, 6,899 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `acp_adapter/__init__.py` | 1 | — | — | 0 |
| `acp_adapter/__main__.py` | 5 | — | — | 1 |
| `acp_adapter/auth.py` | 51 | — | detect_provider(L11), build_auth_methods(L30) | 1 |
| `acp_adapter/catalog.py` | 82 | — | _store_scope(L10), read_catalog_rows(L15), _local_owners(L32), read_local_owners(L43), logical_session_id(L51), catalog_sessions(L64) | 4 |
| `acp_adapter/commands.py` | 313 | SlashCommandsMixin(L43-313) | _estimate_tokens(L17), _queue_prompt(L28) | 9 |
| `acp_adapter/content.py` | 282 | — | _resource_display_name(L35), _mime_main(L48), _is_text_resource(L52), _is_image_resource(L57), _path_from_file_uri(L72), _decode_text_bytes(L104) (+10) | 0 |
| `acp_adapter/edit_approval.py` | 282 | EditProposal(L27-38) | set_edit_approval_requester(L56), reset_edit_approval_requester(L61), _read_text_if_exists(L66), _required_path(L75), _proposal_for_write_file(L83), _proposal_for_patch_replace(L91) (+11) | 5 |
| `acp_adapter/elicitation.py` | 71 | — | client_supports_form_elicitation(L17), build_clarify_elicitation(L31), elicited_answer(L42), build_clarify_permission(L55) | 0 |
| `acp_adapter/entry.py` | 230 | _BenignProbeMethodFilter(L45-62) | _setup_logging(L65), _load_env(L81), _parse_args(L94), _print_version(L107), _run_check(L113), _run_setup(L120) (+3) | 12 |
| `acp_adapter/events.py` | 297 | AssistantMessageIdAllocator(L185-217) | _build_plan_update_from_todo_result(L30), _send_update(L55), _upgrade_queue(L70), close_tool_call(L78), flush_open_tool_calls(L97), make_tool_progress_cb(L119) (+4) | 4 |
| `acp_adapter/gateway_commands.py` | 295 | CommandRefused(L17-18) | run_command(L21), _branch(L33), _help(L37), _prompt(L42), _title(L49), _info(L56) (+15) | 7 |
| `acp_adapter/gateway_media.py` | 111 | — | _fetch_remote_image(L14), _take(L32), stage_user_content(L42), submit_fingerprint(L101) | 4 |
| `acp_adapter/gateway_reply.py` | 144 | GatewayReplyMixin(L19-144) | _text(L13) | 4 |
| `acp_adapter/gateway_server.py` | 1238 | GatewayACPAgent(L67-1238) | _slash_command(L25), _bypass_route(L46), _tools_changed_notice(L61) | 23 |
| `acp_adapter/gateway_session_meta.py` | 186 | — | available_commands_update(L45), help_text(L52), current_mode(L60), session_modes(L66), reasoning_choices(L76), config_options(L82) (+6) | 9 |
| `acp_adapter/model_catalog.py` | 330 | _ModelCatalog(L169-248) | _named_custom_provider_catalogs(L19), _semantic_provider(L99), _empty_catalog_applies(L108), _choice_provider(L130), encode_model_choice(L146), fallback_model_state(L155) (+1) | 8 |
| `acp_adapter/modes.py` | 18 | — | — | 0 |
| `acp_adapter/permissions.py` | 153 | — | _permission_option_supports_kind(L24), _build_permission_options(L33), _build_permission_tool_call(L54), _map_outcome_to_hermes(L67), await_permission(L77), resolve_permission_timeout(L117) (+1) | 2 |
| `acp_adapter/provenance.py` | 88 | — | _get_row(L21), _is_compression_end(L28), build_session_provenance(L32), session_provenance_meta(L81) | 0 |
| `acp_adapter/server.py` | 1164 | ModelRejected(L255-256), _TurnCallbacks(L260-271), HermesACPAgent(L274-1164) | _flatten_history_text(L57), _history_reasoning_text(L77), _history_summary_meta(L87), _history_tool_call_name_args(L111), _history_message_chunk(L119), _content_refused_notice(L130) (+7) | 32 |
| `acp_adapter/session.py` | 707 | SessionState(L188-209), SessionManager(L212-707) | _same_origin(L27), _translate_acp_cwd(L33), _normalize_cwd_for_compare(L39), _build_session_title(L63), _format_updated_at(L68), _updated_at_sort_key(L77) (+9) | 15 |
| `acp_adapter/tools.py` | 851 | — | get_tool_kind(L59), make_tool_call_id(L64), _text(L71), _arg(L75), _first(L80), _fmt(L85) (+41) | 2 |

## Package: `bots` (20 files, 5,439 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `bots/__init__.py` | 17 | — | — | 1 |
| `bots/delivery_status.py` | 192 | — | delivery_state(L35), _failure_reason(L57), _preview(L67), _read_receipt(L77), stored_admission_status(L92), stored_live_state(L104) (+2) | 2 |
| `bots/desktop/__init__.py` | 8 | — | — | 1 |
| `bots/desktop/idle_watch.py` | 62 | — | next_check_in(L26), _own_launcher(L36), main(L47) | 1 |
| `bots/desktop/install.py` | 208 | InstallBusy(L43-44) | _try_flock(L47), claim(L60), release(L76), install_packages(L83), _sudo_nopasswd(L103), _run(L111) (+2) | 2 |
| `bots/desktop/lease.py` | 251 | HumanHasControl(L44-45), Lease(L49-57), _locked(L124-143) | public_view(L60), _path(L75), _read(L82), _private_dir(L104), _open_private(L111), _write(L116) (+9) | 1 |
| `bots/desktop/placement.py` | 102 | Placement(L33-36) | _setting(L39), _terminal_backend(L46), _plugin_streams(L51), _plugin_host_isolated(L56), resolve(L64), terminal_environment(L89) | 5 |
| `bots/desktop/resources.py` | 133 | MemoryInfo(L30-32) | _read_int(L35), _meminfo(L43), _stat_value(L57), _cgroup_limit_and_usage(L69), memory_info(L90), min_free_mb(L103) (+2) | 1 |
| `bots/desktop/rfb_filter.py` | 108 | RfbClientFilter(L42-108) | — | 0 |
| `bots/desktop/runtime.py` | 926 | DesktopStatus(L121-140) | state_dir(L63), is_supported_host(L67), missing_binaries(L71), package_manager(L75), install_command(L82), is_root(L102) (+42) | 12 |
| `bots/desktop/sandbox_host.py` | 363 | — | plugin_image_advice(L57), _marker(L67), _read_marker(L71), _owner_identity(L78), marker_sandbox_alive(L92), _remote_dir(L114) (+15) | 4 |
| `bots/desktop/thumbnail.py` | 53 | — | thumbnail_data_url(L21) | 1 |
| `bots/dm_chain.py` | 115 | — | recipient_key(L17), _relay_row(L39), _peer_key(L49), _peer_url(L62), _definitely_not_sent(L71), send_gated(L77) (+1) | 6 |
| `bots/dm_coordination.py` | 239 | — | split_targets(L38), _destination(L56), fan_out(L71), _start_combined(L108), _runner_output(L131), run_fan_out(L142) (+2) | 3 |
| `bots/dm_delivery.py` | 882 | Sender(L109-124), LiveTargetUnavailableError(L333-340), LiveTargetHeldError(L343-354) | _default_home(L56), _resolve_local_name(L61), _local_claims(L83), _err(L97), _dispatch(L127), _try_relay_delivery(L211) (+24) | 16 |
| `bots/dm_outcome.py` | 43 | — | outcome_line(L15), combined_summary(L40) | 0 |
| `bots/failure_reasons.py` | 146 | — | retry_action(L62), turn_failure_text(L96), result_retry_action(L108), classify_agent_error(L123), delivery_failure_reason(L133) | 0 |
| `bots/live_delivery.py` | 415 | PreDialError(L63-67), MailboxUnusable(L147-154) | _bot_chat_tip(L32), find_canonical_live_owner(L43), authority_delivery(L70), authority_settle(L75), _authority_rpc(L81), _owner(L120) (+18) | 7 |
| `bots/relay.py` | 671 | EnvelopeRefusedError(L69-78), DeliveryAuthor(L504-518), TurnBusyError(L607-620) | relay_root(L86), _ensure_dirs(L90), _atomic_write_json(L98), _bot_mode_cfg(L102), _normalize_roster_row(L115), write_remote_roster(L137) (+27) | 11 |
| `bots/roster_probe.py` | 505 | — | strip_legacy_protocol(L31), _default_home(L46), _resolve_home(L52), _swallow(L56), _hermes_root(L64), _profile_name(L69) (+28) | 7 |

## Package: `browser` (16 files, 5,277 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `browser/__init__.py` | 20 | — | — | 1 |
| `browser/desktop_profile.py` | 108 | — | profile_dir(L25), executable(L34), _managed_executable(L53), _is_headless_shell(L60), _system_executable(L66), _userns_restricted(L70) (+3) | 4 |
| `browser/launcher.py` | 1184 | LaunchedBrowser(L68-87) | apparmor_restricts_unprivileged_userns(L103), running_in_docker(L113), needs_chromium_sandbox_bypass(L124), _chromium_missing_hint(L133), _resolve_executable(L138), _explicit_executable_configured(L150) (+79) | 14 |
| `browser/launcher_holders.py` | 211 | — | ns_identity(L40), ns_tag(L51), same_namespace(L57), held_here(L62), nt_lock_failure(L72), _lock_nt(L82) (+12) | 2 |
| `browser/lightpanda.py` | 379 | LightpandaServer(L37-49) | _home_candidates(L52), merge_sane_path(L68), find_lightpanda_binary(L77), _pick_free_loopback_port(L87), _state_dir(L94), _http_cache_dir(L101) (+16) | 9 |
| `browser/real_profile_logins.py` | 337 | — | _login_data_paths(L52), login_data_present(L60), read_login_metadata(L66), _cdp_call(L109), _page_target(L122), _same_origin(L225) (+3) | 2 |
| `browser/session.py` | 395 | — | _get_session_inactivity_timeout(L40), build_browser_env(L68), shares_bot_desktop_browser(L84), human_holds_shared_browser(L94), run_fenced(L103), ensure_screen_for_headed_chromium(L124) (+17) | 15 |
| `browser/session_cdp.py` | 159 | — | resolve_cdp_override(L24), live_cdp_override(L60), set_live_cdp_override(L73), live_cdp_generation(L85), env_cdp_url(L92), get_cdp_override_raw(L103) (+4) | 8 |
| `browser/session_cloud.py` | 284 | — | browser_section(L35), browser_cfg(L43), _memo(L54), reset_caches(L69), _truthy(L82), command_timeout(L86) (+17) | 11 |
| `browser/session_lifecycle.py` | 370 | — | _bs(L26), _session_expiry_timestamp(L31), session_has_expired(L51), _best_effort(L57), update_session_activity(L65), _session_owner_scope(L74) (+18) | 11 |
| `browser/session_real_profile.py` | 238 | — | real_profile_fallback_note(L51), _unsupported_reason(L58), _snapshot_error(L72), _home_lock(L82), real_profile_key(L88), terminate_real_profile_browser(L95) (+6) | 7 |
| `browser/session_sandbox.py` | 266 | — | _sandbox(L46), _read_devtools(L59), _live_devtools(L68), _shared_key(L90), _start_chromium(L112), _wait_for_port(L135) (+7) | 6 |
| `browser/supervisor.py` | 688 | _LoopUnavailable(L57-58), SupervisorSnapshot(L83-98), CDPSupervisor(L101-606), _SupervisorRegistry(L609-682) | _redact_cdp_error_text(L44), _schedule(L61), _fail(L71), _err(L78) | 8 |
| `browser/supervisor_capture.py` | 161 | CapturedCDPInvalid(L27-28), CapturedCDP(L31-140) | capture(L143) | 2 |
| `browser/supervisor_dialogs.py` | 307 | PendingDialog(L111-125), DialogRecord(L129-141), DialogSupervisionMixin(L144-307) | _redact_supervisor_text(L26), _trim_ring(L33), _dialog_dict(L41) | 1 |
| `browser/supervisor_frames.py` | 170 | FrameInfo(L27-44), FrameTrackingMixin(L47-170) | — | 0 |

## Package: `session_rules` (18 files, 5,117 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `session_rules/__init__.py` | 1 | — | — | 0 |
| `session_rules/activity.py` | 39 | ActivityProvenance(L15-23) | bound_activity_description(L26), normalize_activity_provenance(L32) | 0 |
| `session_rules/api_payloads.py` | 62 | — | data_url_bytes(L17), _compacted(L29), compacted_api_payload(L46) | 0 |
| `session_rules/automation.py` | 247 | GoalContract(L30-48), GoalGate(L52-79), GoalState(L83-144), HeartbeatState(L155-171), LoopState(L179-230) | automation_descriptor(L237), folded_payload(L242) | 0 |
| `session_rules/hosted_attachments.py` | 160 | — | _attachment_id(L47), _name(L53), _mime(L71), _kind(L84), _safe_manifest_entry(L90), validate_manifest(L122) (+2) | 1 |
| `session_rules/hosted_rooms.py` | 609 | WorkRecordError(L365-366), InvalidStoredWorkRecord(L369-370), WorkRecordCapacityError(L373-374), WorkRecordPrefixError(L377-378), AuthoritySpan(L564-570) | identifier(L23), bounded_int(L35), exact_fields(L42), text(L59), compact_json(L72), canonical_json(L77) (+40) | 1 |
| `session_rules/hosted_tasks.py` | 100 | — | validate_task_input(L37), validate_bound_task_manifest(L56), normalize_task_payload(L71) | 3 |
| `session_rules/imports.py` | 248 | — | _import_text_or_none(L54), _import_int_or_none(L60), _import_non_finite_path(L67), _import_load_json(L85), _import_json_object_or_none(L100), _normalize_import_message(L122) (+4) | 2 |
| `session_rules/legacy_local.py` | 184 | — | parse_authenticated_subject(L20), login_label(L35), _owner_login(L50), _login_stamp(L58), _login_subject(L66), same_owner(L72) (+12) | 2 |
| `session_rules/local_create.py` | 104 | — | is_secret_env_name(L17), _travels(L26), _kept(L35), normalise_client_env(L40), retry_matches(L50), client_request(L68) (+2) | 0 |
| `session_rules/media.py` | 84 | — | hosted_document_references(L23), admission_media_references(L41), archive_refs_in_text(L61), retirement_candidates_in_text(L73), spillover_names_in_text(L81) | 0 |
| `session_rules/onboarding_first_tasks.py` | 328 | FirstTask(L26-39) | _always(L42), _plugin(L46), _connected(L51), _macos(L55), eligible_tasks(L268), card_options(L273) (+3) | 1 |
| `session_rules/onboarding_flow.py` | 436 | Facts(L28-51), Shown(L58-65), Answered(L69-75), Wrote(L83-88), TimedOut(L92-94), Recorded(L98-101) (+6) | build_values(L148), _option_ids(L153), new_record(L194), _settle_unfit(L206), next_beat(L213), is_active(L218) (+20) | 1 |
| `session_rules/results.py` | 81 | — | reanchor_current_turn_user_idx(L13), compact_result(L50) | 1 |
| `session_rules/route_entries.py` | 457 | Platform(L16-40), SessionSource(L64-169), SessionEntry(L240-386) | _is_path_unsafe(L43), _now(L172), _iso(L177), _parse_iso(L181), sanitize_prompt_pin(L194), sanitize_model_override(L228) (+4) | 0 |
| `session_rules/session_ids.py` | 60 | — | is_known_session_id(L42), new_session_id(L56) | 0 |
| `session_rules/surfaces.py` | 30 | — | created_surface(L21) | 0 |
| `session_rules/turns.py` | 1887 | — | sanitize_context(L31), _field(L42), _text_from_part(L46), flatten_message_text(L60), is_content_blank(L77), _resync_ordered_sidecar(L101) (+84) | 1 |

## Package: `website` (7 files, 2,769 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `website/scripts/check_doc_links.py` | 216 | — | is_generated(L48), frontmatter_slug(L52), route_for(L62), route_map(L74), normalize_route(L84), relative_link(L99) (+3) | 0 |
| `website/scripts/extract-automation-blueprints.py` | 50 | — | build_index(L27), main(L33) | 1 |
| `website/scripts/extract-plugins.py` | 396 | — | _log(L61), _is_allowed_image_url(L65), _is_https_url(L71), _cosmetic(L81), maintainer_slug(L90), readme_url(L95) (+13) | 1 |
| `website/scripts/extract-skills.py` | 713 | — | _extract_overview(L122), _docs_page_path(L149), _install_command(L173), _source_url(L202), extract_local_skills(L261), _label_for_github_identifier(L362) (+5) | 1 |
| `website/scripts/fetch-plugin-stars.py` | 188 | — | _log(L46), github_slug(L50), catalog_slugs(L56), _http_json(L71), load_previous(L77), _graphql(L103) (+3) | 1 |
| `website/scripts/generate-llms-txt.py` | 385 | — | _unquote(L199), read_frontmatter(L205), slug_for(L223), doc_path(L231), iter_docs(L240), section_for(L256) (+6) | 0 |
| `website/scripts/generate-skill-docs.py` | 821 | — | _wrap_ascii_art_code_blocks(L50), mdx_escape_body(L68), rewrite_relative_links(L229), parse_skill_md(L257), sanitize_yaml_string(L272), derive_skill_meta(L280) (+12) | 1 |

## Package: `hermes_platform` (19 files, 2,650 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `hermes_platform/__init__.py` | 5 | — | — | 0 |
| `hermes_platform/declaration.py` | 298 | DeclarationError(L30-31), AppSpec(L35-41), RequiresSpec(L45-50), Declaration(L54-74) | gpu_label(L94), _require_mapping(L99), location_is_rooted(L105), _is_relative_name(L115), _parse_location(L123), _parse_app_os(L150) (+8) | 1 |
| `hermes_platform/host/__init__.py` | 8 | — | — | 1 |
| `hermes_platform/host/cuda_driver.py` | 59 | — | _library(L21), cuda_driver_version(L29), cuda_compute_capabilities(L41) | 0 |
| `hermes_platform/host/darwin_pci.py` | 77 | — | _data_int(L17), _bind(L30), display_vendor_ids(L50) | 0 |
| `hermes_platform/host/facts.py` | 461 | NvidiaGpu(L368-370) | normalize_arch(L29), has_interface_address(L34), os_family(L47), process_arch(L53), windows_native_arch(L60), _wow64_native_machine(L65) (+30) | 1 |
| `hermes_platform/host/gpu_adapters.py` | 85 | Adapter(L24-34), _Guid(L37-39), _Luid(L42-43), _AdapterDesc1(L46-50) | _method(L56), windows_gpu_adapters(L62) | 0 |
| `hermes_platform/host/products.py` | 57 | — | is_nvidia_n1x_pci_id(L18), classify_nvidia_platform(L23), nvidia_platform(L45) | 1 |
| `hermes_platform/host/runtime.py` | 69 | — | is_termux(L8), is_wsl(L17), is_container(L32), _read_proc(L40), _proc_file_has_marker(L48), _detect_container(L53) (+1) | 0 |
| `hermes_platform/host/summary.py` | 173 | — | _posix_account(L30), _windows_account(L38), _account(L54), full_name_from(L61), _darwin_locale(L72), _windows_locale(L102) (+5) | 1 |
| `hermes_platform/resolver/__init__.py` | 29 | — | — | 4 |
| `hermes_platform/resolver/app.py` | 474 | AppLocation(L50-56), AppDef(L60-74), Endpoint(L82-87), AppResolver(L91-157), LocationSpec(L215-224), _Session(L342-348) | _is_plain_loopback_http(L42), _expand(L77), _present(L166), _hit(L172), _version_order(L177), _path_hits(L181) (+14) | 3 |
| `hermes_platform/resolver/availability.py` | 117 | _HasRequirements(L30-42), Availability(L46-60) | _version_parts(L63), version_at_least(L69), availability(L80) | 3 |
| `hermes_platform/resolver/base.py` | 56 | Effort(L17-22), Inspection(L26-32), Probe(L36-42), Resolver(L46-51), Probeable(L55-56) | — | 1 |
| `hermes_platform/resolver/core.py` | 149 | _Absent(L19-23), CheckState(L29-34), Observation(L38-47), Candidate(L51-54), LookupContext(L58-67), Resolution(L71-91) | _which(L94), _is_executable_file(L109), _expand(L113), locate_command(L117), _known_dir_variants(L144) | 0 |
| `hermes_platform/resolver/git.py` | 307 | GitResolution(L32-39), _CltGitCache(L42-88) | clear_git_usability_cache(L94), _env_lookup(L99), _lookup_context_for_env(L110), _locate_git(L122), _effective_developer_dir(L141), _has_developer_git(L146) (+7) | 1 |
| `hermes_platform/resolver/known_dirs.py` | 103 | — | homebrew_dirs(L16), user_local_bin(L20), rust_tool_dirs(L24), node_tool_dirs(L28), hermes_vendored_dirs(L32), machine_marker_files(L36) (+9) | 0 |
| `hermes_platform/resolver/windows_package.py` | 85 | — | _parts(L22), _is_full_name(L27), package_full_name(L32), package_family_name(L51), app_execution_alias(L57), _reparse_tag(L74) (+1) | 0 |
| `hermes_platform/resolver/windows_system.py` | 38 | — | _system_directory(L19), system_tool(L29) | 0 |

## Package: `providers` (3 files, 2,192 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `providers/__init__.py` | 1058 | _HomeLayer(L83-110) | _sync_auth_registry(L131), _safe_worker(L156), register_provider(L161), bundled_profile(L197), provider_source(L211), _has_named_custom_provider(L236) (+41) | 15 |
| `providers/base.py` | 830 | PKCESession(L28-46), PKCEStartResult(L49-59), LazyHeaders(L79-172), ProviderProfile(L176-830) | _profile_user_agent(L62) | 5 |
| `providers/plugin_reload.py` | 304 | — | _owner_gone(L58), _claim_dead_roots(L76), _release_root(L95), _new_root(L106), _snapshot(L144), tree_fingerprint(L168) (+3) | 4 |

## Package: `utils` (9 files, 1,986 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `utils/__init__.py` | 104 | — | — | 3 |
| `utils/env.py` | 115 | — | is_truthy_value(L11), env_var_enabled(L20), _env_number(L25), env_int(L33), env_float(L38), normalize_proxy_url(L47) (+3) | 0 |
| `utils/files.py` | 731 | — | file_signature(L28), mtime_is_racy(L46), content_digest(L51), _file_digest(L56), racy_content_digest(L68), file_cache_version(L81) (+34) | 3 |
| `utils/git.py` | 39 | — | run_git(L15) | 0 |
| `utils/path_safety.py` | 30 | — | validate_within_dir(L8), has_traversal_component(L17), has_unsafe_path_chars(L28) | 0 |
| `utils/spill_safety.py` | 92 | — | ensure_spill_dir(L25), ensure_owned_private_dir(L43), open_exclusive(L62), write_text_exclusive(L87) | 1 |
| `utils/text.py` | 111 | — | strip_ansi(L46), sanitize_display_text(L53), strip_unicode_tags(L74), strip_tool_metadata_text(L92), strip_unicode_tags_deep(L100) | 0 |
| `utils/url_safety.py` | 694 | SSRFConnectionBlocked(L494-495), _SSRFGuardedBackendBase(L528-553), _SSRFGuardedAsyncNetworkBackend(L556-576), _SSRFGuardedNetworkBackend(L579-596) | _proxy_is_configured(L34), normalize_url_for_request(L38), _global_allow_private_urls(L128), _resolve_allow_private_urls(L142), _managed_allow_private_urls(L167), _policy_config(L189) (+27) | 4 |
| `utils/urls.py` | 70 | — | _parse_base_url(L6), _hostname_of(L12), base_url_hostname(L16), base_url_path(L26), base_url_origin(L33), same_base_url_origin(L53) (+1) | 0 |

## Package: `hermes_agent` (7 files, 700 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `hermes_agent/__init__.py` | 1 | — | — | 0 |
| `hermes_agent/compat/__init__.py` | 18 | — | install(L7) | 2 |
| `hermes_agent/compat/finder.py` | 112 | _Alias(L43-57), _AliasSpec(L60-70), Finder(L73-112) | current_name(L10), _child_names(L20), _canonical(L35) | 0 |
| `hermes_agent/compat/loaded_modules.py` | 33 | — | rebind_loaded_modules(L18) | 2 |
| `hermes_agent/compat/moves.py` | 113 | — | — | 0 |
| `hermes_agent/compat/paths.py` | 113 | PathMoves(L63-98) | _directory(L19), _map(L27), moves_from_source(L42), _undo(L51), tree_moves(L102) | 2 |
| `hermes_agent/compat/required_names.py` | 310 | — | — | 0 |

## Package: `apps` (5 files, 636 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `apps/desktop/e2e/update/seed.py` | 127 | — | _paths(L33), _sandbox(L42), _fail(L47), install(L52), restore(L98), publish(L106) (+1) | 0 |
| `apps/desktop/electron/fixtures/source-backend.py` | 102 | — | main(L20) | 6 |
| `apps/desktop/electron/native/hud-modifier-x11.test.py` | 114 | — | message(L15), main(L22) | 0 |
| `apps/desktop/scripts/perf/gateway_attach_bench.py` | 260 | CollectTransport(L34-47) | make_session(L50), png_bytes(L87), main(L93), _report_surfaces(L211) | 1 |
| `apps/desktop/scripts/prepare_dmgbuild.py` | 33 | — | prepare_dmgbuild(L12) | 1 |

## Package: `ui-tui` (4 files, 589 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `ui-tui/scripts/clipboard_image.py` | 34 | — | python_root(L9), main(L15) | 2 |
| `ui-tui/scripts/gateway_bootstrap.py` | 86 | — | python_root(L19), bootstrap(L30) | 5 |
| `ui-tui/scripts/native_canonical_probe.py` | 323 | — | _peer_class(L29), _cleanup(L43), _prompt_effect_receipts(L81), run(L95) | 2 |
| `ui-tui/scripts/native_stop_probe.py` | 146 | StopPeer(L13-59) | created_session_id(L62), exercise(L77), daemon(L129) | 1 |

## Package: `docker` (1 files, 31 LOC)

| File | LOC | Classes | Top Functions | Internal Imports |
|---|---:|---|---|---:|
| `docker/build_agent.py` | 31 | — | assemble_image(L12) | 3 |