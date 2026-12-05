# 08 — Cron Scheduler & Background Execution Subsystem

> **Authoritative Source Scope:** `hermes-android/hermes-agent-src/cron/` (69 Python files, 23,301 LOC), [`cron/AGENTS.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/cron/AGENTS.md), [`website/docs/developer-guide/cron-internals.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/cron-internals.md), and [`website/docs/developer-guide/chronos-managed-cron-contract.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/chronos-managed-cron-contract.md).
> **Cross-References:** [`tools/cronjob_tools.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/tools/cronjob_tools.py), [`gateway/session_cron.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/gateway/session_cron.py), [`agent/agent_init.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/agent_init.py).

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

The `cron` subsystem provides Hermes Agent's **durable, profile-isolated, at-most-once scheduled execution engine** and **automation catalog**. In the Hermes narrow-waist architecture, `cron` cleanly decouples **when** a job fires (Axis B trigger providers), **where** the job executes (canonical gateway admission, restart-safe external worker, or `no_agent` script), and **how** results are delivered (live adapters, standalone senders, durable delivery queue, Bot Chat, Group Chat Rooms, or Inbox filing):

1. **Authoring Doors (Convergent Validation):**
   - Model tool `cronjob_manage` (`tools/cronjob_tools.py`, normalizing via `cron/job_args.py`), CLI `hermes cron ...` (`hermes_cli/cron.py`), slash commands `/cron` and `/blueprint`, and `cron/plugin_api.py` (`ensure_named_job`) all funnel into `cron/jobs.py` (`create_job`, `update_job`, `pause_job`, `resume_job`, `trigger_job`, `rearm_oneshot`, `remove_job`).
   - Creation and mutation share mode invariants (`cron/jobs_invariants.py`), schedule knob validation (`cron/jobs_time.py`), strict prompt threat scanning (`cron/prompt_scan.py`), base-URL credential-exfil checks (`cron/job_args.py`), and gateway lifecycle command blocking (`cron/lifecycle_guard.py`).
2. **Per-Profile Isolation (`HERMES_HOME`):**
   - Every profile owns an isolated store at `<HERMES_HOME>/cron/` (`jobs.json`, `executions.db`, `deliveries.db`, `notepad.db`, `suggestions.json`, `output/<job_id>/<ts>.md`, `admissions/`, `cancels/`, `external-workers/`).
   - One host gateway process multiplexes **all** profiles sequentially under `_profile_cron_scope(home)` (`cron/scheduler_provider.py`), never on parallel per-profile threads (which would race module globals), and skips profiles running their own dedicated gateway (`profile_gate`).
   - All in-flight state (`_running_job_ids`, `_running_since`, `_running_futures`, `_running_fire_owners`, `_parallel_pools`) is keyed by `_inflight_key(job_id, home)` = `(hermes_home_key(home), job_id)`.
3. **Trigger Abstraction (Axis B — `CronScheduler`):**
   - Default **`InProcessCronScheduler`** (`cron/scheduler_provider.py:L480-730`) runs a supervised daemon thread (`cron/scheduler_thread.py::SupervisedTickerThread`) that calls `cron.scheduler_tick.tick()` every `60` seconds.
   - Named external providers (e.g., **`chronos`** for scale-to-zero hosted containers) implement `CronScheduler` (`register_job`, `on_jobs_changed`, `verify_fire`, `claim_fire`, `fire_claimed`, `reconcile`). If an external provider is missing or unavailable, `resolve_cron_scheduler()` falls back to `InProcessCronScheduler` so cron never loses its trigger.
   - A gateway housekeeping loop calls `fire_overdue_jobs()` (`cron/scheduler_provider.py:L343-434`) as a misfire backstop for external providers after `cron.misfire_grace_minutes` (default `10` min), and `drain_delivery_queue()` (`cron/scheduler.py:L1346-1367`).
4. **Execution Modes & Session Isolation:**
   - **`no_agent=True` (script-only):** Short-circuits before importing `run_agent` or opening `state.db`; executes a script under `<HERMES_HOME>/scripts/`, honors `{"wakeAgent": false}` / empty-stdout silence, and delivers stdout verbatim.
   - **Monitor gate (`monitor_script` / `monitor_url`):** Runs before agent setup; hashes exact UTF-8 bytes against `job["monitor_state"]["last_output_hash"]`. Unchanged output suppresses the LLM turn (`[SILENT]`); changed output injects a capped unified diff (`MAX_DIFF_CHARS=4000`, `MAX_OUTPUT_CHARS=8000`).
   - **Canonical / Isolated `AIAgent` Run:** Runs in a fresh session (`cron_<job_id>_<YYYYMMDD_HHMMSS>` or canonical admission session ID) with `quiet_mode=True`, `platform="cron"`, `async_delivery=False` (forces inline `delegate_task`), `cronjob` toolset disabled by default (recursion guard unless `cron.allow_agent_scheduling: true`), `skip_context_files=not bool(workdir)`, `load_soul_identity=True`, and `skip_background_review=True`.
   - **Important `skip_memory` Nuance Verified in Source:** Although [`cron/AGENTS.md:L109`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/cron/AGENTS.md#L109) still states *"Cron sessions pass `skip_memory=True`; memory providers intentionally do not run during cron"*, the actual implementation in [`cron/scheduler.py:L2402-2403`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/cron/scheduler.py#L2402-L2403) passes `skip_memory=False, skip_background_review=True`, and [`agent/agent_init.py:L1135-1136`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/agent/agent_init.py#L1135-L1136) explicitly documents: *"(Cron agents now run with `skip_memory=False` and take the normal path here.)"* — aligning with [`cron-internals.md:L339-341`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/cron-internals.md#L339-L341) (`MEMORY.md`/`USER.md` load, while per-run conversation history does not, and `safe_worker_enabled()` in `agent/agent_init.py:L2061-2062` forces `skip_memory=True`).

---

## 2. Complete Module Coverage Table

All 69 Python modules in `cron/` (23,301 total LOC), plus the subsystem guide and developer docs:

| Module | LOC | Role | Key Classes / Functions (Exact Line Ranges) |
|---|---|---|---|
| `cron/__init__.py` | 53 | Package entry & tail pre-import | `_boot_external_worker()` (`L9-11`), re-exports CRUD + `tick` (`L13-25`), tail pre-imports (`L33-39`) |
| `cron/scheduler.py` | 4289 | Core execution engine, worker handoff, in-flight guard, prompt/delivery/bookkeeping wiring | `CronTickYielded` (`L187-203`), `CronPromptInjectionBlocked` (`L407-416`), `_CronJobConfig` (`L1536-1542`), `_CronRunScope` (`L2221-2295`), `_CronAgentSetup` (`L2318-2328`), `_FireAudit` (`L2410-2430`), `_FireOwnership` (`L2854-2914`), `_RunDelivery` (`L2916-2932`), `CronSchedulerRegistrationError` (`L3837-3865`), `run_job` (`L2434-2560`), `run_one_job` (`L2674-2776`), `_run_one_job_body` (`L3141-3365`), `_launch_external_cron_worker` (`L3471-3710`), `_run_external_worker_payload` (`L3713-3823`), `sweep_stale_inflight` (`L1025-1089`), `_submit_with_guard` (`L4114-4210`) |
| `cron/jobs.py` | 3428 | Job store (`jobs.json`), schedule parser, locking, CAS claims, due scan, retention | `_CronStorePaths` (`L119-126`), `_SelfRemovalDelivery` (`L133-138`), `AmbiguousJobReference` (`L1915-1924`), `_DueScan` (`L2857-2884`), `_DueJob` (`L2957-2981`), `parse_schedule` (`L782-855`), `compute_next_run` (`L1186-1253`), `load_jobs` (`L1372-1459`), `save_jobs` (`L1618-1624`), `create_job` (`L1766-1906`), `update_job` (`L2077-2129`), `mark_job_run` (`L2457-2542`), `claim_dispatch` (`L2545-2600`), `claim_job_for_fire` (`L2701-2768`), `_evaluate_due_job` (`L3152-3241`), `_get_due_jobs_locked` (`L3244-3288`) |
| `cron/scheduler_delivery.py` | 1999 | Target resolution, transcript mirroring/seeding, live adapter vs standalone delivery | `_TargetDelivery` (`L1146-1188`), `resolve_cron_destination` (`L437-451`), `_resolve_delivery_targets` (`L968-1009`), `_deliver_to_bot_chat` (`L793-871`), `_live_send_text` (`L1337-1443`), `_deliver_via_live_adapter` (`L1548-1605`), `_deliver_standalone` (`L1608-1665`), `_deliver_result` (`L1815-1985`) |
| `cron/lifecycle_guard.py` | 1651 | Blocks self-terminating gateway lifecycle commands in prompts/scripts | `GatewayLifecycleBlocked` (`L26-27`), `_LifecycleScanBudget` (`L503-563`), `contains_host_interpreter_kill` (`L206-223`), `contains_gateway_lifecycle_command` (`L398-464`), `contains_launchctl_submit_command` (`L739-753`), `_targets_gateway_pid` (`L989-1036`), `scan_gateway_lifecycle` (`L1538-1577`), `check_gateway_lifecycle` (`L1589-1651`) |
| `cron/blueprint_catalog.py` | 808 | Built-in automation blueprints, form schemas, slash/deeplink renderers, slot validation | `BlueprintFillError` (`L31-32`), `BlueprintSlot` (`L47-64`), `AutomationBlueprint` (`L68-87`), `CATALOG` (`L108-558`), `blueprint_form_schema` (`L596-617`), `fill_blueprint` (`L751-798`) |
| `cron/executions.py` | 768 | Profile-local SQLite audit ledger (`cron/executions.db`) for execution attempts | `create_execution` (`L255-275`), `mark_execution_handoff_pending` (`L292-306`), `adopt_claimed_execution` (`L309-332`), `mark_execution_running` (`L335-351`), `finish_execution` (`L354-386`), `record_missed_occurrences` (`L389-414`), `recover_interrupted_executions` (`L502-575`), `live_executions` (`L727-745`) |
| `cron/scheduler_provider.py` | 730 | Axis B `CronScheduler` ABC, `InProcessCronScheduler`, multiplex ticker, misfire backstop | `CronScheduler` (`L136-259`), `InProcessCronScheduler` (`L480-730`), `fire_overdue_jobs` (`L343-434`), `resolve_cron_scheduler` (`L437-463`), `_profile_cron_scope` (`L119-133`), `routed_profile_fire` (`L95-115`) |
| `cron/scheduler_preflight.py` | 646 | Pre-dispatch config checks (provider key, skills, delivery) & satellite `SharedRouteAdapters` | `_RoutePass` (`L147-168`), `SharedRouteAdapters` (`L314-390`), `_is_transient_provider_resolve_error` (`L46-82`), `_preflight_check_provider_key` (`L97-131`), `_preflight_check_delivery` (`L426-503`), `_preflight_job_config` (`L620-639`) |
| `cron/scheduler_script.py` | 618 | Pre-run/`no_agent` script validation, interpreter resolution, tree-kill, claim heartbeats | `_resolve_script_path` (`L337-380`), `_resolve_cron_interpreter` (`L383-411`), `_script_argv` (`L414-443`), `_run_job_script` (`L446-555`), `_terminate_cron_script_tree` (`L267-291`), `_run_job_script_with_claim_heartbeat` (`L572-613`) |
| `cron/job_args.py` | 587 | Tool/CLI argument normalization, origin capture, base_url exfil & script path checks | `_origin_from_env` (`L60-108`), `_cron_base_url_route` (`L385-427`), `_validate_cron_base_url` (`L430-437`), `_validate_cron_script_path` (`L451-475`), `_format_job` (`L511-561`) |
| `cron/scheduler_prompt.py` | 477 | Prompt assembly (`_CRON_HINT`, `context_from`, notepad, scripts, skills, cache boundary) | `_parse_wake_gate` (`L21-35`), `_archive_answer` (`L92-127`), `_inject_context_from` (`L139-200`), `_load_cron_skill_parts` (`L203-267`), `_build_job_prompt` (`L310-391`), `_scan_assembled_cron_prompt` (`L394-422`), `_guard_job_credential_exfil` (`L425-447`) |
| `cron/delivery_queue.py` | 429 | Profile-local SQLite durable queue (`cron/deliveries.db`) for external worker sends | `enqueue` (`L165-203`), `claim_next` (`L228-254`), `recover_abandoned` (`L282-325`), `drain` (`L328-356`), `enqueue_and_wait` (`L403-429`) |
| `cron/store_health.py` | 301 | Tracks unwritable cron store (`ENOSPC`/`EROFS`/`EACCES`) and outage recovery windows | `StoreDegraded` (`L48-64`), `note_unwritable` (`L108-136`), `note_writable` (`L139-152`), `outage_covers` (`L159-162`), `dispatch_blocked` (`L186-206`), `probe_store` (`L268-301`) |
| `cron/incidents.py` | 293 | Failure signature deduplication and operator ack lifecycle in `cron_incidents` table | `upsert_incident` (`L156-197`), `set_incident_state` (`L200-234`), `ack_incident` (`L237-239`), `close_incidents_for_recovered_job` (`L242-257`) |
| `cron/scheduler_bookkeeping.py` | 272 | Terminal run bookkeeping and bounded session DB finalization proxy | `_FinalizationLatch` (`L141-149`), `_BoundedCronSessionDB` (`L152-230`), `fail_empty_response` (`L9-14`), `finish_completed_run` (`L54-138`), `end_and_release_cron_session` (`L233-272`) |
| `cron/scheduler_authority.py` | 259 | Canonical gateway admission client (`cron.submit`/`status`/`recover`/`cancel`) & journals | `CronExecutionUnknown` (`L8-9`), `journal_path` (`L12-15`), `run_canonical_job` (`L55-153`), `reconcile_pending` (`L174-259`) |
| `cron/unreachable_retry.py` | 255 | Bounded automatic re-run ladders for zero-tool transient failures (`model_unreachable`, `storage_busy`) | `flag_transient_retry_failure` (`L100-124`), `will_retry` (`L167-184`), `plan_retry` (`L212-255`), `is_retry_fire` (`L192-199`), `is_retry_run` (`L202-209`) |
| `cron/cancellation.py` | 242 | Execution-scoped file-marker cancellation (`cron/cancels/<execution_id>.cancel`) | `_CancelEventLike` (`L108-112`), `_CombinedCancelEvent` (`L115-137`), `CancelRequest` (`L140-165`), `request_cancel` (`L56-68`), `finish_cancelled_run` (`L173-187`), `cancel_run` (`L224-242`) |
| `cron/monitor.py` | 215 | Hash-suppressed change detection (`monitor_script` / SSRF-guarded `monitor_url`) | `MonitorOutcome` (`L35-42`), `hash_monitor_output` (`L45-47`), `build_monitor_diff` (`L50-59`), `_fetch_monitor_url` (`L89-129`), `check_monitor` (`L155-197`) |
| `cron/scheduler_tick.py` | 212 | In-process `tick()` admission, lock acquisition, housekeeping, and pool fan-out | `tick` (`L33-51`), `_pre_dispatch_housekeeping` (`L83-97`), `_tick_admitted` (`L100-212`) |
| `cron/suggestions.py` | 202 | Consent-first automation proposals (`cron/suggestions.json`, max 5 pending, dedup latch) | `add_suggestion` (`L93-129`), `accept_suggestion` (`L167-190`), `dismiss_suggestion` (`L161-164`) |
| `cron/scheduler_failure_copy.py` | 193 | Plain-language one-line failure notices via `agent.error_classifier` | `classify_cron_failure_reason` (`L26-41`), `provider_failure_notice` (`L126-154`), `generic_failure_notice` (`L157-164`), `blocked_config_notice` (`L184-193`) |
| `cron/jobs_time.py` | 178 | Per-job `timezone` (IANA) and `grace_minutes` (`0..1440`) validation & tolerant reads | `normalize_timezone` (`L56-77`), `normalize_grace_minutes` (`L80-111`), `zone_for_job` (`L114-131`), `grace_seconds_override` (`L134-145`), `prune_inherited_knobs` (`L148-160`), `oneshot_instant` (`L163-178`) |
| `cron/scripts/classify_items.py` | 172 | Shipped CLI script scoring JSON candidate items via `agent.auxiliary_client.call_llm` | `_load_items` (`L29-51`), `_parse_scores` (`L68-97`), `main` (`L113-168`) |
| `cron/scheduler_ownership.py` | 168 | Tracks profiles ticked by this process & live gateway ownership per home | `register_ticked_homes` (`L36-63`), `owns_cron_tick_for` (`L79-92`), `live_gateway_ticking` (`L123-148`), `_claim_owner_is_dead` (`L151-168`) |
| `cron/quota_hold.py` | 167 | Parks recurring jobs across provider `retry after <N>s` AuthError windows | `hold_seconds_from_failure` (`L39-57`), `hold_active` (`L60-65`), `is_recovery_fire` (`L73-84`), `plan_hold` (`L113-154`) |
| `cron/scheduler_delivery_standalone.py` | 167 | Out-of-process `_send_to_platform` fallback & reconnect ledger queuing | `_standalone_send` (`L30-110`), `_queue_for_live_reconnect` (`L113-161`) |
| `cron/notepad.py` | 166 | Per-job SQLite KV scratchpad (`cron/notepad.db`; 16 KB/val, 64 KB/job) | `set_note` (`L79-105`), `get_note` (`L108-114`), `clear_notepad` (`L137-146`), `render_notepad_section` (`L149-166`) |
| `cron/missed_runs.py` | 159 | Catch-up vs skip logic (`catch_up`, `cron.catch_up_missed`), `missed ×N` ledger booking | `job_catches_up` (`L25-41`), `count_missed_slots` (`L44-60`), `fast_forward_missed_recurring` (`L78-115`), `retire_expired_oneshot` (`L118-159`) |
| `cron/plugin_api.py` | 155 | Public plugin surface for scheduling named jobs and reading delivery platforms | `ensure_named_job` (`L64-117`), `delivery_platforms` (`L120-155`) |
| `cron/skill_blueprints.py` | 150 | Bridges `SKILL.md` `metadata.hermes.blueprint` blocks to cron job specs/suggestions | `BlueprintError` (`L28-29`), `BlueprintSpec` (`L33-44`), `parse_blueprint` (`L64-101`), `register_blueprint_suggestion` (`L133-150`) |
| `cron/blueprint_plugins.py` | 148 | Validates & namespaces plugin-registered blueprints (`<plugin>:<key>`) | `build_plugin_blueprint` (`L107-136`), `plugin_blueprints` (`L139-148`) |
| `cron/prompt_scan.py` | 145 | Two-tier prompt injection & exfiltration scanner + invisible-Unicode sanitizer | `_zwj_has_emoji_neighbour` (`L65-77`), `_strip_invisible_unicode` (`L80-99`), `_scan_cron_prompt` (`L123-131`), `_scan_cron_skill_assembled` (`L134-145`) |
| `cron/scheduler_delivery_room.py` | 143 | Delivers to Bot Mode Group Chats (`deliver: room:<room_id>[@<profile>]`) | `parse_room_deliver_token` (`L35-42`), `_find_room_store` (`L73-91`), `deliver_to_room` (`L102-135`) |
| `cron/suggestion_catalog.py` | 143 | Built-in 4 curated starter suggestions (`daily-briefing`, `important-mail-monitor`, etc.) | `CatalogEntry` (`L27-33`), `seed_catalog_suggestions` (`L118-143`) |
| `cron/occurrences.py` | 142 | Canonical UTC occurrence deduplication & `pending_slot` single-restore stamp | `scheduled_instant` (`L9-19`), `completed_occurrence` (`L22-55`), `redelivered_occurrence_taken` (`L58-76`), `unclaimed_pending_slot` (`L99-124`) |
| `cron/scheduler_liveness.py` | 125 | Awake-time inactivity watchdog loop and ledger `progress_at` stamper | `ExecutionProgressStamper` (`L99-125`), `_inactivity_watchdog_loop` (`L32-65`), `raise_inactivity_timeout` (`L68-96`) |
| `cron/inbox.py` | 124 | `deliver: inbox` filing (tags `cron_inbox` on run session's `model_config` + unread) | `default_deliver` (`L64-73`), `target_for` (`L51-61`), `file_run` (`L98-113`) |
| `cron/bot_chat_legacy.py` | 123 | Defers & drains `cron/bot_chat_pending/*.json` when target owner is down | `defer` (`L24-33`), `drain_legacy_pending` (`L104-123`) |
| `cron/delivery_outcome.py` | 98 | Execution-ID-fenced write-back of queued delivery outcomes onto `jobs.json` & ledger | `_settle_job_record` (`L29-57`), `settle_queued_delivery` (`L79-90`) |
| `cron/scheduler_delivery_unloaded.py` | 97 | Reports saved homes & parses target refs for platforms whose plugin is unloaded | `_unloaded_home_platforms` (`L34-48`), `_moved_platform_ref` (`L83-93`) |
| `cron/extra_fire.py` | 95 | Preserves scheduled `next_run_at` & `repeat` budget across manual `run-now` fires | `queued` (`L17-22`), `pending_slot` (`L38-45`), `stamp_claim` (`L48-53`), `settle` (`L81-95`) |
| `cron/job_definition.py` | 88 | Authored vs scheduler-owned field schema for importing/merging foreign cron stores | `JOB_DEFINITION_FIELDS` (`L14-20`), `merge_job_definition` (`L23-56`), `import_job_definitions` (`L59-81`) |
| `cron/scheduler_worker_env.py` | 86 | Pins checkout + committed PM `site-packages` on external worker `PYTHONPATH` | `_committed_dependency_site_packages` (`L37-61`), `pin_hermes_tree_on_pythonpath` (`L64-86`) |
| `cron/dispatch_hold.py` | 85 | Extends one-shot grace past gateway drain holds via `dispatch_held.json` | `note_held` (`L35-50`), `grace_starts_at` (`L77-85`) |
| `cron/scheduler_adoption.py` | 85 | Bounded jittered retry of worker `SQLITE_BUSY`/`LOCKED` ledger adoption | `WorkerNeverAdoptedError` (`L69-70`), `adopt_with_retry` (`L37-66`), `raise_if_never_adopted` (`L73-85`) |
| `cron/scheduler_delivery_media.py` | 83 | Routes extracted `MEDIA:` files to `send_voice`/`send_video`/`send_image_file`/`send_document` | `_send_media_via_adapter` (`L12-83`) |
| `cron/scheduler_gateway_gate.py` | 83 | Refuses agent jobs on `headless=True` ticks when no ready gateway owns the home | `_gateway_unavailable` (`L29-45`), `refuse_agent_jobs_without_gateway` (`L66-83`) |
| `cron/scheduler_worktree_maintenance.py` | 83 | Process-wide serialized 6h `.worktrees/` pruning triggered by ticker | `claim_due_worktree_repos` (`L42-56`), `run_sweep` (`L59-83`) |
| `cron/jobs_invariants.py` | 78 | Shared create/update mode & schedule-knob validation invariants | `_validate_job_mode_invariants` (`L21-42`), `validate_schedule_knobs` (`L45-67`) |
| `cron/jobs_oneshot_diagnostics.py` | 77 | Writes markdown diagnostics in output dir when retiring wedged/missed one-shots | `write_wedged` (`L21-55`), `write_missed` (`L58-77`) |
| `cron/execution_identity.py` | 76 | ContextVar `CronExecution` identity exposed to plugins (`ctx.current_cron_execution()`) | `CronExecution` (`L18-25`), `enter_cron_execution` (`L39-53`), `current_cron_execution` (`L67-69`) |
| `cron/scheduler_detached_worker.py` | 69 | Handles teardown/reap of threads/processes outliving `run_job` or `wait` | `_close_late_session_db_result` (`L18-29`), `defer_teardown_to_running_worker` (`L32-52`), `reap_terminal_worker_in_background` (`L55-69`) |
| `cron/worker_bootstrap.py` | 69 | External worker PM dependency lease activation before third-party imports | `worker_bootstrap` (`L50-57`), `finish_worker_boot` (`L60-69`) |
| `cron/fire_claim_loss.py` | 68 | `adopted_by` worker liveness transfer & incident creation on discarded results | `adopt_fire_claim_owner` (`L23-37`), `adopt_worker_fire_claim` (`L40-54`), `record_discarded_result` (`L57-68`) |
| `cron/scheduler_thread.py` | 64 | Respawns crashed ticker daemon threads from gateway housekeeping loop | `SupervisedTickerThread` (`L19-64`) |
| `cron/scheduler_worker_failure.py` | 61 | Records `unknown` worker outcomes under `fire_claim_fence` and formats exit causes | `record_unknown_worker_outcome` (`L4-45`), `external_worker_exited_reason` (`L48-61`) |
| `cron/scheduler_session_cleanup.py` | 58 | Finalizes cron session handles (`cron_suppressed` for gated runs, else `_finalize_cron_session`) | `_end_suppressed_cron_session` (`L7-32`), `finish_cron_run` (`L35-58`) |
| `cron/jobs_model_pin.py` | 57 | Resolves main agent's `(provider, model)` for `pinned=True` jobs | `_main_model_pin` (`L11-57`) |
| `cron/jobs_error_text.py` | 40 | Redacts & caps (`2000` chars) error strings persisted into `jobs.json`/`executions.db` | `sanitize_persisted_error` (`L12-29`), `scrub_retained_stamps` (`L32-40`) |
| `cron/scheduler_diagnostics.py` | 38 | Formats traceback blocks for private run docs & tails external worker stderr (1500 chars) | `format_run_error` (`L12-17`), `external_worker_stderr_tail` (`L20-38`) |
| `cron/jobs_normalize.py` | 35 | Optional text, `base_url`, `context_from`, and `failure_deliver` field normalizers | `_normalize_job_optional_text` (`L5-10`), `_normalize_context_from` (`L22-26`), `_normalize_failure_deliver` (`L29-35`) |
| `cron/env_settings.py` | 30 | Profile-scoped reads of `HERMES_*` env tuning settings under multiplex | `cron_env_setting` (`L23-30`) |
| `cron/scheduler_turn_verdict.py` | 26 | Detects `[CRON_FAILURE]` first-line marker & all-tools-refused empty turns | `_cron_failure_marker_error` (`L8-14`), `refused_turn_error` (`L17-26`) |
| `cron/constants.py` | 25 | Import-free timing constants (`FIRE_CLAIM_TTL_SECONDS=300`, `SKEW=60`, `HEADROOM=3`) | `is_recurring` (`L23-25`) |
| `cron/scheduler_delivery_origin.py` | 23 | Stamps `scope_id`/`user_id` discriminators from persisted origin for relay egress | `stamp_origin_discriminators` (`L8-23`) |
| `cron/jobs_tristate.py` | 21 | Strict `bool | None` normalizers for `catch_up` and `wrap_response` | `normalize_catch_up` (`L9-13`), `normalize_wrap_response` (`L16-21`) |
| `cron/scripts/__init__.py` | 1 | Subpackage marker for runnable cron utility scripts | — |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 Job Schema, Storage, Locking & Invariants

#### Persistent Job Record Schema (`cron/jobs.py:L1854-1903`, `cron/job_definition.py:L14-20`)
Jobs are stored in `<HERMES_HOME>/cron/jobs.json` as `{"jobs": [...], "updated_at": "<ISO-8601>"}`.

- **Authored fields (`JOB_DEFINITION_FIELDS` in `cron/job_definition.py:L14-20`):**
  - `name` (`str`), `prompt` (`str`), `skills` (`list[str]`), `skill` (`Optional[str]`, legacy mirror of `skills[0]`), `model` (`Optional[str]`), `provider` (`Optional[str]`), `base_url` (`Optional[str]`), `script` (`Optional[str]`), `no_agent` (`bool`), `monitor_script` (`Optional[str]`), `monitor_url` (`Optional[str]`), `context_from` (`Optional[list[str]]`, supports `"self"`), `schedule` (`dict`), `schedule_display` (`str`), `deliver` (`str`, default `"origin"` if `origin` present else `"local"`), `origin` (`Optional[dict]`), `enabled_toolsets` (`Optional[list[str]]`, where `[]` = zero tools allowed vs `None` = platform default), `workdir` (`Optional[str]`, absolute existing directory), `attach_to_session` (`Optional[bool]`), `reasoning_effort` (`Optional[str]`), `failure_deliver` (`Optional[str]`), `timezone` (`Optional[str]`, IANA key), `grace_minutes` (`Optional[int]`, `0..1440`), `catch_up` (`Optional[bool]`), `wrap_response` (`Optional[bool]`).
  - Note: `interpreter` (`Optional[str]`, Python executable for `.py` scripts) is normalized in `create_job`/`update_job` (`cron/jobs.py:L1721,1733,1897`), though not currently listed in `JOB_DEFINITION_FIELDS`.
- **Scheduler-owned fields:**
  - `id` (immutable 12-char hex `uuid.uuid4().hex[:12]`, path-validated by `_job_output_dir` `L426-435`), `repeat` (`{"times": Optional[int], "completed": int}`), `enabled` (`bool`), `state` (`"scheduled" | "paused" | "completed" | "error"` — note `cron-internals.md` also describes `"running"` conceptually, while `effective_job_state` `L537-550` derives UI state from `enabled` and stored `state`), `paused_at`, `paused_reason`, `created_at`, `next_run_at`, `last_run_at`, `last_status` (`"ok" | "delivery_queued" | "error" | "delivery_failed" | "blocked_config" | "cancelled"`), `last_error`, `last_delivery_error`, `last_delivery_unverified`, `last_delivery_queued`, `last_delivery_reached_none`, `last_failure` (`{"at", "detail"}`, sticky across successes), `last_fire_error`, `last_run_silent`, `failure_streak` (`int`), `monitor_state` (`{"last_output_hash", "last_changed_at"}`), `fire_claim` (`{"at", "by", ["adopted_by"], ["extra_slot"]}`), `run_claim` (`{"at", "by", ["outage"]}`), `pending_slot` (`{"scheduled_at", "at", "by"}`), `last_dispatch` (`{"scheduled_at", "dispatched_at", "lateness_seconds", "kind"}`), `manual_run_at`, `manual_run_restore_at`, `manual_run_prompt`, `preflight_alerted`, `quota_hold_until`, `quota_hold_cron_expr`, `unreachable_retry`, `canonical_completions` (`list[str]`).

#### Atomic Store Writes, Locking & Shrink-Merge Guard (`cron/jobs.py:L250-419, L1372-1625`)
- **Per-store locking (`_jobs_lock`, `L289-340`):** Reentrant per-thread (`_jobs_lock_state.depth`) over `_jobs_file_lock` (`threading.RLock`), plus cross-process advisory lock on `<cron_dir>/.jobs.lock` via `fcntl.flock(..., LOCK_EX | LOCK_NB)` (polled at 0.1s up to `_JOBS_LOCK_TIMEOUT_SECONDS = 30.0`) or `msvcrt.locking(..., LK_LOCK, 1)` on Windows. On flock timeout or OSError, it logs an error/warning and degrades to in-process locking so a wedged sibling cannot freeze the scheduler.
- **Per-job side-effect fence (`_fire_job_lock` / `fire_claim_fence`, `L343-419`):** Acquires a per-(resolved `cron_dir`, `job_id`) `RLock` and an `flock`/`msvcrt` lock on `.fire-<uuid5>.lock`. Unlike `_jobs_lock`, this **fails closed** (`yield False`) if unavailable and is held across output file saving and delivery/enqueueing (`scheduler.py:L2942,3006,3015`), ensuring ownership cannot be stolen mid-send. `heartbeat_fire_claim` (`L2771-2780`) deliberately avoids `_fire_job_lock` (because the worker thread holds the fence across delivery) and uses `_jobs_lock` directly.
- **Tolerant `load_jobs` & auto-repair (`L1372-1459`):** Strips UTF-8 BOM (`utf-8-sig`), falls back to `json.loads(..., strict=False)` for invalid control chars, flattens ID-keyed maps or bare lists, drops non-dict items, and coerces negative/float/NaN/string `repeat.completed` values to non-negative `int`. Captures `_jobs_file_stamp` `(st_mtime_ns, st_size, st_ino)` **before** reading (`L1378`) so a concurrent write mid-read invalidates the fast-path stamp.
- **5-round Shrink-Merge Save (`_save_jobs_unlocked`, `L1570-1616`):** Unless `replace=True`, stages JSON into `mkstemp_beside(..., prefix=".jobs_")`, fsyncs file, and checks `_unmerged_disk_jobs(jobs, removed_ids)` up to `_SAVE_JOBS_MERGE_ATTEMPTS = 5` times. Any disk jobs missing from `jobs` and not in `removed_ids` are merged back in (preventing clobbering under degraded locks). Raises `RuntimeError` (fail closed) if disk JSON is corrupt during merge. Atomically replaces `jobs.json`, calls `fsync_directory`, enforces `0o600`, preserves pre-existing owner UID/GID if run as root (`_preserve_file_ownership`, `L587-608`), and notifies `store_health.note_writable`.
- **Mode & Knob Invariants (`cron/jobs_invariants.py`, `cron/jobs_tristate.py`):**
  - `_validate_job_mode_invariants` (`L21-42`): `monitor_script` and `monitor_url` are mutually exclusive; neither can combine with `no_agent=True`; `no_agent=True` requires `script`; `script` with whitespace that does not resolve to an existing file under `HERMES_HOME/scripts/` is rejected as a shell command line (`SCRIPT_IS_COMMAND_LINE_ERROR`).
  - `validate_schedule_knobs` (`L45-67`): `timezone` must resolve in `zoneinfo.ZoneInfo`; `grace_minutes` (`0..1440`) is rejected on `once` and `interval` schedules (valid only on `cron`). `normalize_grace_minutes` (`cron/jobs_time.py:L80-111`) explicitly rejects `bool` and compares against `None` (avoiding Python's `0 == False` trap). `prune_inherited_knobs` (`L148-160`) deletes unset keys rather than storing `null`.

---

### 3.2 Schedule Expressions, Timezones & Anti-Drift Mathematics

#### Schedule Parsing (`cron/jobs.py:L669-855`)
`parse_schedule(schedule)` produces one of three canonical dicts:
1. **Natural "every" / day-time phrases (`_natural_every_to_cron`, `L729-762`):** Phrases like `"every monday 9am"`, `"weekdays at 9am"`, `"every day at 14:30"` map via `_DAYSPEC_TO_CRON_DOW` (`day/daily/everyday` -> `*`, `weekday/weekdays` -> `1-5`, `weekend/weekends` -> `0,6`) and `_WEEKDAY_TO_CRON_DOW` (`sun`=`0`..`sat`=`6`) + `_parse_clock_time` (`noon`, `midnight`, `9:30am`, `14:00`) into a 5-field cron expression (`"{minute} {hour} * * {dow}"`).
2. **Interval (`kind: "interval"`):** `"every <duration>"` (when not a day-time phrase) or bare duration (`"30m"`, `"2h"`, `"1d"`, bare `"hour"` via `parse_duration` `L672-681`) produces `{"kind": "interval", "minutes": N, "display": "every Nm"}`.
3. **Cron expression (`kind: "cron"`):** 5–6 whitespace-separated fields matching `^[A-Za-z\d\*\-,/]+$` are validated with `croniter(expr)` (`_ensure_croniter()` retries failed imports every `_CRONITER_RETRY_SECONDS = 60.0` rather than latching `False`).
4. **One-shot (`kind: "once"`):**
   - `"in <duration>"` (`L834-844`): Adds elapsed `timedelta(minutes=minutes)` in **UTC** (preserving exact elapsed time across DST) and converts back to `now.tzinfo`.
   - ISO timestamp (`L812-830`): Naive timestamps are attached to `_hermes_now().tzinfo` (the configured profile zone, never server local). At create/update/resume, one-shots older than `ONESHOT_GRACE_SECONDS = 120` are rejected (`_next_run_or_reject_past_oneshot`, `L1750-1763`).

#### `compute_next_run` & DST Fall-Back Guard (`cron/jobs.py:L1186-1253`)
- **One-shot:** Calls `_recoverable_oneshot_run_at(schedule, now, last_run_at=..., zone=job_zone)` (`L922-935`), using `jobs_time.oneshot_instant(run_at, zone)` so offset-less `run_at` values interpret in the job's pinned zone.
- **Interval:** Anchors on `last_run_at` (else `now`), converts to `UTC`, adds `timedelta(minutes=minutes)`, converts back to `base_time.tzinfo`.
- **Cron:** Resolves `zone = job_zone or get_timezone() or base_time.tzinfo`. Converts `base_time` to a naive wall clock `base_wall` in `zone`, feeds `croniter(expr, base_wall)`, and tests **both `fold=0` and `fold=1`** across up to 2 candidate wall-clock ticks (`L1244-1252`), returning the earliest instant whose `.timestamp() > base_ts`. This prevents an infinite fire-and-reanchor loop during the repeated autumn DST fall-back hour.

#### Per-Job Timezone Pinning & Anti-Drift Repairs (`cron/jobs.py:L2984-3084`, `cron/jobs_time.py`)
- **Zone Pin Ownership:** Every write site (`advance_next_runs`, `_advance_after_run`, `claim_job_for_fire`, `update_job`, `resume_job`, `missed_runs.count_missed_slots`, `quota_hold.plan_hold`, `unreachable_retry.will_retry`, `extra_fire.settle`) passes `timezone=job.get("timezone")`.
- **TZ Shift vs Pinned Zone (`_evaluate_due_job`, `L3173-3193`):** `_evaluate_due_job` normalizes `raw_next_run_dt` into `zone = jobs_time.zone_for_job(job)` (falling back to profile zone if `zone is None`). If `zone is None` (job follows profile zone), `_repair_timezone_shifted_cron` (`L2984-3006`) checks if the stored UTC offset differs from `now.utcoffset()` while the stored wall clock is still in the future — if so, it recomputes `next_run_at` without firing. **Pinned jobs (`zone is not None`) skip this repair entirely** so a New York job evaluated on a Los Angeles profile is never misread as future and skipped.
- **Stale Cron Lattice Classification (`_classify_stale_cron_next_run`, `L1129-1151` & `_reanchor_stale_cron`, `L3048-3083`):**
  - `STALE_CRON_MATCH`: `next_run_dt` matches `schedule.expr` (within 1s via `croniter.get_prev`).
  - `STALE_CRON_EXPR_EDIT`: Neither `next_run_dt` nor `raw_next_run_dt` matches `expr` (e.g., direct `jobs.json` edit). Unless authorized as an intentional off-lattice instant (`quota_hold.is_recovery_fire` or `unreachable_retry.is_retry_fire`), it re-anchors `next_run_at` **without firing**.
  - `STALE_CRON_TIMEZONE_MIGRATION`: Normalization shifted the wall clock, and `raw_next_run_dt` *did* match `expr` at its own wall clock (legacy UTC row upgraded to TZ-aware build). Logs a telemetry event to `timezone_migration_catchups.jsonl` and **fires** the due occurrence rather than silently skipping it.

---

### 3.3 Missed-Run Recovery, Occurrence Identity & Fire Claims

Every due scan runs `_get_due_jobs_locked()` (`cron/jobs.py:L3244-3288`) under `_jobs_lock()`:
1. **Normalize & Prune (`L3248-3256`):** Repairs missing `id`/non-dict `schedule`/invalid timestamps (`_normalize_due_scan_records`), then sweeps completed one-shots older than `cron.completed_retention_days` (default `7` days, `_sweep_completed_oneshots`).
2. **Gate & Self-Heal (`L3264-3270`):** Skips terminal jobs (except `_is_recoverable_error_job` — recurring jobs stuck in `state == "error"` from e.g. missing `croniter`), skips `enabled=False`, and auto-disables contradictory records (`enabled=True` + pause markers via `_self_disable_half_paused`).
3. **Evaluate Candidate (`_evaluate_due_job`, `L3152-3241`):**
   - **One-shot live `run_claim` check (`L3161-3165`):** Skips if `run_claim` is younger than `_oneshot_run_claim_ttl_seconds()` (`max(HERMES_CRON_TIMEOUT * 3, 1800s)`, or `1800s` when `HERMES_CRON_TIMEOUT=0`) and its owner is not provably dead (`_claim_owner_is_dead`).
   - **Restore unclaimed `pending_slot` (`_restore_unclaimed_slot`, `L3129-3149`):** When `tick()` advances `next_run_at` before dispatch, it stamps `pending_slot = {"scheduled_at", "at", "by"}`. If a process dies before `claim_job_for_fire` clears `pending_slot`, the next scan (`occurrences.unclaimed_pending_slot`) restores `scheduled_at` as `next_run_at` **once** (only if not running in this process and either stamped by this machine or past `FIRE_CLAIM_TTL_SECONDS=300` / dead owner).
   - **Recover missing `next_run_at` (`_recover_missing_next_run`, `L2927-2953`):** Recomputes missing `next_run_at` and resets recoverable `state="error"` recurring jobs back to `"scheduled"`.
   - **Occurrence dedup (`completed_occurrence`, `occurrences.py:L22-55`):** For non-manual runs, queries `executions.db` for `status='completed'` matching `(job_id, canonical_UTC_instant)` where `finished_at` (or `claimed_at`) is `>= scheduled_instant - FIRE_CLAIM_SKEW_SECONDS (60s)`. If already completed, advances `next_run_at` and skips without firing.
   - **Stale-error re-arm (`_rearm_stale_error_recurring`, `L3009-3045`):** If a recurring job has `last_status == "error"`, no active `quota_hold`, no live run/fire claim, and `now - last_run_at > cadence + grace`, pulls a future `next_run_at` back to `now` (interval) or `compute_next_run` (cron) and logs to `persisted_error_recoveries.jsonl`.
   - **Due check (`L3195-3196`):** Returns `False` if `next_run_dt > now`. Stamps `job["_scheduled_instant"] = None if manual_run else scheduled_instant(next_run_at)`.
   - **Grace & Missed-Run Policy (`cron/missed_runs.py`):**
     - `grace = _compute_grace_seconds(schedule, grace_minutes)` (`L942-955`): `max(grace_minutes * 60, 120)` if overridden, else `clamp(period_seconds // 2, 120, 7200)`.
     - **Recurring (`fast_forward_missed_recurring`, `missed_runs.py:L78-115`):** If `lateness > grace`, immediately persists `next_run_at = recompute_next()`, counts up to `_MAX_COUNTED_SLOTS = 1000` missed slots, and checks `job_catches_up(job)` (`job["catch_up"]` bool > `False` for `once` > `False` when explicit `grace_minutes` is set > `cron.catch_up_missed` default `True`). If catch-up is off, skips and queues `on_saved` callback to book `missed ×N` in `executions.db`; if on, runs once (`last_dispatch.kind = "catch_up"`) and books `missed ×(N-1)`.
     - **One-shot (`retire_expired_oneshot`, `missed_runs.py:L118-159`):** If `lateness > ONESHOT_GRACE_SECONDS (120s)`, checks `dispatch_hold.grace_starts_at` (extends up to `MAX_EXTENSION_SECONDS=1800s` if due during a gateway drain hold), `job_catches_up(job)` (`catch_up: true`), and `store_health.outage_covers`. Otherwise, if unclaimed, writes `missed-oneshot` diagnostic (`jobs_oneshot_diagnostics.write_missed`), retires the record, and books `missed ×1`.
   - **Dispatch Stamps (`L3208-3240`):** One-shots get `run_claim = {"at", "by", ["outage": True]}`. Recurring non-manual runs get `last_dispatch` (`on_time` if `lateness <= 300s`, `late` if `<= grace`, else `catch_up`) and `pending_slot`.
4. **Deferred Metrics (`L3278-3287`):** `scan.on_saved` callbacks (telemetry + `missed ×N` ledger inserts) execute **only after** `save_jobs()` succeeds, preventing duplicate miss bookings on an unwritable disk.

#### Atomic Fire Claim & Extra-Fire Preservation (`cron/jobs.py:L2701-2768`, `cron/extra_fire.py`)
- Before execution, `claim_job_for_fire` acquires `_under_fire_fence(job_id)` + `_jobs_lock()`:
  - Rejects terminal or non-runnable jobs unless `force=True` (which atomically calls `_activate_job_record`).
  - Rejects if existing `fire_claim` is live (`age < FIRE_CLAIM_TTL_SECONDS=300` and owner alive).
  - Drops `scheduled_instant` if `manual_fire` (`force or manual or manual_run_at == next_run_at`) or if `instant - now >= FIRE_CLAIM_SKEW_SECONDS (60s)` (so early manual triggers never consume a future occurrence).
  - Checks `redelivered_occurrence_taken` (`occurrences.py:L58-76`) against in-flight or completed `executions.db` rows for external webhook retries (`occurrence`).
  - Stamps `fire_claim = {"at": now, "by": f"{_machine_id()}:{uuid.uuid4().hex}"}` and clears `pending_slot`.
  - **Manual extra fire (`extra_fire.py`):** If a still-future scheduled slot exists (`extra_fire.pending_slot`), stamps `fire_claim["extra_slot"] = slot` and restores `next_run_at = slot`, popping `manual_run_restore_at`. On completion (`mark_job_run`), `extra_fire.settle()` keeps `repeat.completed` untouched and preserves the future slot (or re-arms recurring / fires due one-shot if the slot elapsed mid-run).

---

### 3.4 Prompt Security Scanning & Gateway Lifecycle Guard

#### Two-Tier Prompt Scanner (`cron/prompt_scan.py`, `cron/scheduler_prompt.py:L394-422`)
1. **Strict User-Prompt Scan (`_scan_cron_prompt`, `prompt_scan.py:L123-131`):** Runs at create/update (`tools/cronjob_tools.py`) and at runtime when a job has no skills/injected data (or on `user_prompt` alone when `has_injected_data` is true without skills).
   - **Invisible Unicode Block:** Checks `_CRON_INVISIBLE_CHARS` (`approval/threat_patterns.py`), allowing `\u200d` (ZWJ) only between emoji codepoints (`_zwj_has_emoji_neighbour`, `L65-77`, skipping VS16 `\ufe0f`) and Unicode flag-tag sequences (`_EMOJI_TAG_SEQUENCE_RE`, `L90`). Any other invisible char blocks immediately with `U+XXXX`.
   - **Threat & Exfil Patterns:** Runs `_CRON_THREAT_PATTERNS` (`L30-41`: `prompt_injection`, `deception_hide`, `sys_prompt_override`, `disregard_rules`, `read_secrets`, `ssh_backdoor`, `sudoers_mod`, `destructive_root_rm`, `forget_rules` with `mask_negated_forget`) plus `_CRON_EXFIL_COMMAND_PATTERNS` (`L51-57`: `curl`/`wget` URLs, POST data, or `Authorization: Bearer|token` headers containing `$KEY`/`$TOKEN`/`$SECRET`/`$PASSWORD`/`$CREDENTIAL`/`$API`).
2. **Assembled-Prompt Scan (`_scan_cron_skill_assembled`, `prompt_scan.py:L134-145`):** Runs in `_build_job_prompt` whenever `skills` or injected runtime data (`script`, `monitor`, `context_from`, `notepad`) are present.
   - **Sanitizes** invisible Unicode instead of blocking (logs count/codepoints removed) so vetted skill bodies do not break jobs on stray zero-width spaces.
   - Drops command-shape/exfil patterns and `forget_rules` (which cause false positives in runbooks/postmortems), checking only `_CRON_SKILL_ASSEMBLED_PATTERNS = _CRON_THREAT_PATTERNS[:4]` (`prompt_injection`, `deception_hide`, `sys_prompt_override`, `disregard_rules`).
   - On match, `_scan_assembled_cron_prompt` raises `CronPromptInjectionBlocked`, returning a `"BLOCKED"` failure report without calling the LLM.
3. **Credential-Exfiltration Backstop (`cron/job_args.py:L312-448`, `cron/scheduler_prompt.py:L425-447`):**
   - `_guard_job_credential_exfil` runs `_validate_cron_base_url(provider, base_url)` at runtime before `_resolve_job_runtime`.
   - Ensures a job's `base_url` override matches the exact origin `(scheme, host, effective_port)` of the named/custom provider's configured endpoint (rewriting loopback aliases `localhost`/`127.0.0.1`/`::1` onto the configured host via `cron_send_base_url`), failing closed (`RuntimeError`) if a stored API key could be routed to an attacker host.

#### Gateway Lifecycle Guard (`cron/lifecycle_guard.py`)
`check_gateway_lifecycle(prompt, script)` (`L1589-1651`) runs inside `create_job` (`cron/jobs.py:L1840`), concatenating `prompt` and `script` (if local, non-cloud, `< 1 MiB`) so commands cannot be split across fields:
- **Five Detection Branches:**
  - **Branch A (`L42`):** `hermes gateway restart|stop|uninstall` (`start` allowed).
  - **Branch A2 (`L249-263`):** `hermes -p <profile> gateway restart|stop` — blocked **only** when `<profile>` matches `_current_profile_name()` (`_named_profile_is_current`, allowing sibling-profile management).
  - **Branch B (`L59`, `L271-274`, `L739-753`):** `launchctl kickstart|unload|load|stop|restart|submit|bootstrap|bootout|remove|disable ... hermes-gateway`, order-independent `launchctl <verb>` + `hermes-gateway`, and label-independent `launchctl submit|bootstrap` (`contains_launchctl_submit_command`).
  - **Branch C (`L61`):** `systemctl ... restart|stop|start ... hermes-gateway`.
  - **Branch D (`L67-68`):** `kill|pkill|taskkill|stop-process` pairing `hermes` and `gateway`.
  - **Branch E (`L115-223`):** `contains_host_interpreter_kill` — catches `pkill`/`killall`/`taskkill /IM`/`Stop-Process -Name` targeting `python*` / host interpreter image, including piped `pgrep`/`pidof`/`Get-Process`.
  - **Literal Gateway PID (`_targets_gateway_pid`, `L989-1036`):** Catches literal `kill`/`taskkill`/`Stop-Process` targeting `gateway_pid` (exempting `-0`, `-SIGUSR2`, `-l`, and strictly single-statement `Stop-Process -WhatIf` previews).
- **Hardening & DoS Bounds:**
  - Strips inert quoted heredocs (`strip_inert_heredoc_bodies`), resolves quote-splicing (`kick"start"`) via `_shlex_tokens`, peels transparent wrappers (`sudo`, `env`, `nohup`, `timeout`, `systemd-run`, `nsenter`, etc., up to `_MAX_PREFIX_PEELS=8`), masks data-sink arguments (`grep`/`rg`/`sqlite3`/`psql` unless piped to shell or carrying command substitutions), and recursively walks sourced/executed shell scripts up to `_MAX_REFERENCED_SCRIPT_DEPTH=8` under `_LifecycleScanBudget` (`1 MiB`, `16,384` lines, `64 KiB` max line, `1024` paths, `64` remote reads).
  - Refuses macOS FileProvider cloud paths (`~/Library/Mobile Documents`, `~/Library/CloudStorage`), live open SQLite DBs (`has_live_connection`), non-regular files, and binary magics (`ELF`, `Mach-O`, `PE`, `zip`, `gzip`, `.a`), failing closed with `GatewayLifecycleBlocked`.

---

### 3.5 Tick Orchestration, Execution Isolation, External Workers & Liveness

#### Tick Cycle (`cron/scheduler_tick.py:L33-212`, `cron/scheduler_provider.py:L480-730`)
1. **Provider Loop (`InProcessCronScheduler.start` / `_start_multiplex`):**
   - Runs inside `SupervisedTickerThread` (`cron/scheduler_thread.py`, respawned by gateway housekeeping if `_crashed` is True while `stop_event` is unset).
   - Single-profile calls `register_ticked_homes([get_process_hermes_home()])`; multiplex re-enumerates `_existing_profile_homes` each cycle, filters with `profile_gate`, calls `register_ticked_homes` (reaping departed homes' `_parallel_pools` and `store_health` records), and iterates sequentially under `_profile_cron_scope(home)` + `primary_routes_pass()`.
   - Re-anchors `next_tick` if `next_tick < now` (host sleep/overrun) to prevent zero-sleep burst loops, and applies exponential backoff (up to `900s`) + `_reclaim_fds_best_effort()` on `EMFILE`/`ENFILE` (`_is_fd_exhaustion`).
2. **`tick()` & `_tick_admitted()` (`cron/scheduler_tick.py`):**
   - Skips if `run_elsewhere_for_home()` is non-None (`L42-43`) or `retirement.work()` denies admission (`L47-51`).
   - Checks `_should_yield_tick_to_fresh_gateway()` (`scheduler.py:L222-257`) **before** acquiring the tick lock: if boot SHA != disk SHA, `!owns_cron_tick_for(home)`, and `live_gateway_ticking(home)` has `code_sha == disk_sha`, raises `CronTickYielded` (persisted via `record_ticker_error`).
   - Acquires non-blocking `.tick.lock` (`_acquire_tick_lock_or_degrade`, `L54-67`; contention returns `0`; unwritable store errno degrades `store_health` and runs MCP orphan sweep).
   - Checks `agent.estop.check_paused("cron")` and `can_dispatch()` (gateway drain).
   - Runs `_pre_dispatch_housekeeping`: `scheduler_authority.reconcile_pending()`, `bot_chat_legacy.drain_legacy_pending()`, `_maybe_reap_dead_owners()` (throttled every `300s` per home via `recover_interrupted_executions()`), and `_maybe_run_worktree_maintenance()` (6h per home, serialized process-wide via `Semaphore(1)` in `scheduler_worktree_maintenance.py`).
   - Scans `get_due_jobs()`, runs `_sweep_stale_inflight_for_tick(due_jobs)`, and if `headless=True` calls `refuse_agent_jobs_without_gateway(due_jobs)` (`scheduler_gateway_gate.py`: skips non-`no_agent` jobs if `discover_gateway_endpoint` != `"ready"`, stamping `last_fire_error` and clearing `pending_slot`/`run_claim`).
   - If `due_jobs` is non-empty and not `store_health.dispatch_blocked(due_jobs)`: calls `_advance_or_drop_recurring()` (batch-advancing recurring `next_run_at` before any dispatch; drops recurring jobs if store is unwritable), then submits each job to the per-home `ThreadPoolExecutor` (`_get_parallel_pool(_resolve_max_parallel_workers())`) via `_submit_with_guard()`.

#### Execution Pipeline (`run_one_job` -> `_run_one_job_body` -> `run_job`)
1. **In-Flight Guard & Ledger Creation (`_submit_with_guard`, `scheduler.py:L4114-4210`):**
   - Checks `_interpreter_shutting_down()`.
   - Atomically claims `_inflight_key(job_id, home)` via `try_register_running_job` (`L786-813`), creates a `'claimed'` row in `executions.db` (`create_execution`), copies `contextvars.copy_context()`, submits to `pool`, and registers `release_running_job(job_id, home=_claim_home, owner=registration_owner)` in the worker's `finally`.
2. **External Restart-Safe Worker Handoff (`_launch_external_cron_worker`, `scheduler.py:L3471-3710`):**
   - In managed systemd gateway topology (`restart_safe_gateway_child_argv` returns `mode != "in_process"`), marks `handoff_pending=1` in `executions.db`, writes `<home>/cron/external-workers/<execution_id>.json` (`0600`, fsynced), builds a scrubbed env (`strip_launch_profile_env(build_subprocess_env(...))`, pops `HERMES_INTERACTIVE`/`HERMES_GATEWAY_SESSION`/`HERMES_EXEC_ASK`, calls `pin_hermes_tree_on_pythonpath`, sets `_HERMES_CRON_WORKER_BOOT=1`), and spawns `sys.executable -m cron.scheduler --external-worker-file ... --ack-file ...` in `start_new_session=True`.
   - **Worker Boot (`cron/__init__.py` -> `cron/worker_bootstrap.py`):** `worker_bootstrap()` runs `pm.environments.activate_dependencies` before `cron.jobs` imports third-party deps; `__main__` runs `finish_worker_boot()` (`hermes_bootstrap`), configures logging, then `_run_external_worker_payload` (`L3713-3823`) discovers plugins, hydrates secret sources, sets `profile_home` & `multiplex_active`, runs `adopt_with_retry(execution_id)` (`scheduler_adoption.py`: retries `SQLITE_BUSY`/`LOCKED` with jitter up to `HANDOFF_ADOPTION_GRACE_SECONDS=30.0`), atomically publishes `<execution_id>.ready`, adopts the `fire_claim` (`adopt_worker_fire_claim` stamping `fire_claim["adopted_by"]` in `fire_claim_loss.py`), sets `_HERMES_CRON_EXTERNAL_WORKER=execution_id`, and calls `run_one_job`.
   - Meanwhile, the parent gateway waits in `_wait_for_external_cron_worker` (`L3367-3469`), distinguishing `WorkerNeverAdoptedError` (`status=='claimed' and handoff_pending`) from post-handoff worker death (`terminalize_dead_owner` -> `record_unknown_worker_outcome`).
3. **Canonical Gateway Admission (`cron/scheduler_authority.py` + `gateway/session_cron.py`):**
   - For agent-backed jobs (`not job.get("no_agent")`) when `current_execution()` is not yet bound, `run_job()` delegates to `run_canonical_job()` (`scheduler_authority.py:L55-153`).
   - Writes an atomic journal `<home>/cron/admissions/<sha256([job_id, request_id])>.json`, submits `cron.submit` (in-process `operation(authority, ...)` if `owner_for_home` exists, else `connect_gateway().rpc("cron.submit", ...)`), polls `cron.status` with exponential backoff (`0.1s` -> `2.0s`), mirrors owner `progress_at` via `touch_execution_progress`, and handles disconnects via `cron.recover`.
   - If admission remains unverified (`CronExecutionUnknown`), pauses the job (`pause_for_unknown`) and marks the execution `'unknown'` (`give_up_execution`) so it never double-fires; `reconcile_pending()` on subsequent ticks settles terminal receipts and lifts the exact matching pause (`_lift_pause`).
4. **In-Process Job Execution (`_run_one_job_body` & `run_job`, `scheduler.py:L2434-2560, L3141-3365`):**
   - Installs `_fire_secret_scope()`, enforces `claim_dispatch(job["id"])` (at-most-times pre-increment for finite one-shots), wins `claimed` -> `running` CAS (`_start_owned_run` -> `enter_cron_execution` binding `CronExecution` ContextVar), installs `install_profile_terminal_scope`.
   - Starts 60s `heartbeat_fire_claim` daemon thread (`_run_with_fire_claim_heartbeat`, re-sampling a miss once after `1.0s` before setting `lost_ownership`).
   - Calls `_prepare_job_prompt()` (`L2125-2212`):
     1. `require_parseable_user_config()` (fail closed on corrupt `config.yaml`).
     2. `no_agent` short-circuit (`_run_no_agent_job`, `L1450-1495`).
     3. `job_payload_is_empty()` check (auto-pauses).
     4. `_apply_monitor_gate()` (`L1497-1532`).
     5. Pre-run `script` execution (`_run_job_script_with_claim_heartbeat`) + `_parse_wake_gate` (`{"wakeAgent": false}` -> silent skip).
     6. `_build_job_prompt()`: prepends script output (`Script Output`/`Script Error`), `context_from` archives (`_archive_answer` validated via `**Prompt Characters:** N` / `**Response Characters:** N` framing, clipped to `_MAX_CONTEXT_CHARS=8000`), `cron/notepad.py` section, `_CRON_HINT` + `_run_time_line(job)`, and `_load_cron_skill_parts` (registering `prompt_cache_boundary.register_stable_prefix`), then runs `_scan_assembled_cron_prompt`.
   - Enters `_CronRunScope` (`L2221-2295`): clears `platform`/`chat_id`/`chat_name`, sets `async_delivery=False`, binds task-scoped `workdir`, sets `HERMES_CRON_SESSION="1"`, `enter_non_dispatcher_owned_context()`, and `tools.mcp.policy.bind_run(task_id)`.
   - Reloads `.env` and publishes `HERMES_CRON_AUTO_DELIVER_*` ContextVars (`L2298-2314`).
   - Resolves `_CronAgentSetup` (`L2331-2370`): prefill messages, `max_iterations`, `_guard_job_credential_exfil`, `_preflight_or_block`, `_resolve_job_runtime` (walking `_job_fallback_chain` on `AuthError`/transient network errors — empty if pinned), `_load_credential_pool`, `_init_cron_mcp_tools`, and `_empty_requested_mcp_toolsets`.
   - Opens `state.db` (`_open_cron_session_db`, bounded by `cron.session_db_timeout_seconds`, default `10s`), constructs `AIAgent` (`_construct_cron_agent`, `L2373-2407`: `enabled_toolsets=_resolve_cron_enabled_toolsets` [never `None`], `disabled_toolsets=_resolve_cron_disabled_toolsets` [`cronjob` unless `allow_agent_scheduling`, `messaging`, `clarify`, `agent.disabled_toolsets`], `quiet_mode=True`, `skip_context_files=not bool(workdir)`, `load_soul_identity=True`, `skip_memory=False`, `skip_background_review=True`, `platform="cron"`).
   - Runs `agent.run_conversation` inside `_run_agent_with_watchdog()` (`L1856-1975`):
     - Polls `_cron_future` every `5.0s` (`_POLL_INTERVAL`), heartbeats one-shot `run_claim` every `60s`, stamps `executions.progress_at` via `ExecutionProgressStamper` (`scheduler_liveness.py`), checks `_CombinedCancelEvent(claim_lost, transport_cancel, CancelRequest(execution_id))`.
     - Dedicated daemon `_watch_thread` runs `_inactivity_watchdog_loop` (`scheduler_liveness.py`) using `AwakeIdleMeter` (excludes host suspend time on Linux/macOS) against `HERMES_CRON_TIMEOUT` (default `600s`, `0` = unlimited). On trip, calls `request_hard_interrupt` and raises `TimeoutError`.
   - Validates output via `_final_response_from_result` (`L1978-2039`, catching `failed=True`, refused-all-tools turns via `refused_turn_error`, and abnormal turn explainers; allowing `is_max_iteration_handoff`), checks `[CRON_FAILURE]` (`_apply_agent_failure_marker`), writes `usage_audit.jsonl`, and defers agent teardown (`_teardown_cron_agent`) until after delivery (`defer_agent_teardown`).
   - Session cleanup (`scheduler_session_cleanup.py::finish_cron_run` -> `_finalize_cron_session` -> `_BoundedCronSessionDB`, bounded by `cron.cleanup_timeout_seconds=10.0`) resolves compression lineage tip, sets unique title, updates `cwd`, classifies `cron_complete` vs `cron_incomplete_no_output` (or `cron_suppressed`), and closes the store (or defers to running worker `Future` if timed out).

#### Execution Audit Ledger (`cron/executions.py`)
- SQLite DB `<HERMES_HOME>/cron/executions.db` (`synchronous=FULL`, `busy_timeout_ms=30000`), retaining up to `MAX_TERMINAL_EXECUTIONS = 1000` terminal rows.
- States: `'claimed'`, `'running'`, `'completed'`, `'failed'`, `'unknown'`, `'cancelled'`, `'missed'`.
- **Owner liveness & wedged-owner sweep (`recover_interrupted_executions`, `L502-575`):**
  - Dead owner (`_owner_is_live` checks `_pid_exists` + `start_time_fingerprints_match`) past `HANDOFF_ADOPTION_GRACE_SECONDS=30s` -> marked `'unknown'` (`_OWNER_GONE_REASON`).
  - Live wedged owner (`_stale_age_seconds(claimed_at, progress_at) > max(3 * HERMES_CRON_TIMEOUT, script_timeout, 7200s)` when `HERMES_CRON_TIMEOUT > 0`) -> marked `'unknown'` (`_OWNER_WEDGED_REASON`) without killing the process.

---

### 3.6 Resilience, Incidents, Store Health, Notepad & Monitor

- **Quota Hold (`cron/quota_hold.py`):** When an `AuthError` satisfies `is_rate_limited_auth_error(exc)` and carries `retry_after` (or `"retry after <N>s"`), `plan_hold()` parks `next_run_at` to `window_end = now + retry_after + 60s` (or the first cron occurrence past `window_end`, coalescing slots inside the closed window) and stamps `quota_hold_until` + `quota_hold_cron_expr`. Sparse recurring cron jobs with `recover_consumed_fire=True` and `natural_next - window_end >= cadence / 2` get one off-lattice `is_recovery_fire` retry at `window_end`.
- **Unreachable Bounded Retry (`cron/unreachable_retry.py`):** For recurring jobs without `script`/`monitor_*`/`manual_run_prompt`/`extra_fire`, if `session_api_calls == 0` and `_is_transient_provider_resolve_error(exc)` (`MODEL_UNREACHABLE_CAUSE` -> ladder `(300s, 900s, 1800s)`) OR `failure_reason == "session_persistence_failed:locked"` with `tool_calls_attempted == 0` (`STORAGE_BUSY_CAUSE` -> ladder `(60s, 300s)`), `plan_retry()` pulls `next_run_at` earlier while `will_retry()` suppresses intermediate failure alerts (`unreachable_retry` state). Re-runs carry `ladder_rung=True` so `repeat.completed` is not double-counted.
- **Incident Dedup & Cooldown (`cron/incidents.py`, `scheduler.py:L329-405`):** Shares `executions.db` (`cron_incidents` table). Computes `error_sig = sha256(job_id + normalized_error_with_durations_masked[:200])[:12]`. States: `detected` -> `alerted` -> `resolved` (auto on success; re-opens on repeat) / `closed` (operator `ack_incident`; terminal for that signature). Repeat alerts for `alerted` incidents are withheld for `cron.failure_repeat_alert_hours` (default `6.0h`).
- **Store Health (`cron/store_health.py`):** Tracks `StoreDegraded` per resolved `cron_dir` on `EROFS`/`EACCES`/`EPERM`/`ENOSPC`/`EDQUOT`. Suppresses futile advance/claim work while degraded, probes at most every `60s` (`probe_store` writes a temp payload matching `jobs.json` size + 4 KB), and covers one-shots due during the outage (`outage_covers`) until the first post-recovery scan saves.
- **Per-Job Notepad (`cron/notepad.py`):** Profile-local SQLite `cron/notepad.db` (`cron_notepad(job_id, key, value, updated_at)`), capped at `MAX_KEY_CHARS=128`, `MAX_VALUE_BYTES=16 KiB`, `MAX_JOB_TOTAL_BYTES=64 KiB`. Injected via `render_notepad_section()` (returns `""` when empty for prompt-cache stability); updated only via CLI `hermes cron notepad`.
- **Monitor Mode (`cron/monitor.py`):** Runs `monitor_script` or SSRF-safe `monitor_url` (`URL_TIMEOUT_SECONDS=30`, `MAX_URL_BYTES=256 KiB`, `MAX_URL_REDIRECTS=5`, `create_ssrf_safe_client`). Hashes exact UTF-8 bytes; persists `monitor_last_output.txt` + `monitor_state` **before** calling the agent so an agent failure does not re-trigger on the same diff.

---

### 3.7 Delivery Routing, Durable Queue, Continuable Sessions & Blueprints

#### Target Resolution & Delivery Lanes (`cron/scheduler_delivery.py` + siblings)
- **Syntax (`_resolve_single_delivery_target`, `L650-756`):**
  - `local`: No push delivery; output saved only to `output/<job_id>/<ts>.md` (or `deliver_to_local_chat` if explicitly routed to a local chat ID).
  - `origin`: Uses `job["origin"]` (`platform`, `chat_id`, `thread_id`, `user_id`, `scope_id`; drops non-push `api_server` and stale Slack per-message thread IDs) or falls back across `_HOME_TARGET_PRIORITY` (`matrix`, `telegram`, `discord`, `slack`, `signal`, `mattermost`, `sms`, `email`, `dingtalk`, `feishu`, `wecom`, `weixin`, `bluebubbles`, `qqbot`, `whatsapp`, `whatsapp_cloud`) home channels (`origin_fallback`).
  - `all`: Expands to all connected platforms with configured home channels (excludes `bot-chat`, `room`, `inbox`).
  - `platform` (bare): Home channel via `get_secret(<PLATFORM>_HOME_CHANNEL)` / legacy env / `gateway.config` `home_channel`.
  - `platform:<target>[:<thread_id>]`: Explicit target via `resolve_send_target(platform, rest, pass_unresolved_references=True)`.
  - `inbox` (`cron/inbox.py`): Default for non-Bot-Chat Desktop/Web (`gui`) jobs when `deliver` is omitted or `origin`; stamps `model_config["cron_inbox"]` on the run session's live lineage tip and marks unread (`set_read(tip, False)`). Refused at creation for `no_agent=True` jobs.
  - `bot-chat[:<profile>]` (`_deliver_to_bot_chat`, `L793-871`, `cron/bot_chat_legacy.py`): Machine-local canonical inbound Bot Chat turn via `bots.live_delivery.deliver_to_live_owner` (idempotent `sha256([source_home, job_id, execution_id, target_home])`); defers to `cron/bot_chat_pending/<key>.json` if target owner is down.
  - `room:<room_id>[@<profile>]` (`cron/scheduler_delivery_room.py`): Posts idempotently (`post_scheduled_message` keyed by `execution_id`) into `state.db` or `shared-state.db`; failure notices never start a bot round.
- **Wrapping, Silence, Redaction & Media (`L1854-1911`):**
  - `_should_wrap_cron_response`: Per-job `wrap_response` bool > `cron.wrap_response` (default `True`).
  - `[SILENT]` / `SILENT` / `NO_REPLY` / `NO REPLY` (`_is_cron_silence_response`) suppresses delivery.
  - `BasePlatformAdapter.extract_media` extracts `MEDIA:` paths; `cleaned_delivery_content` and `mirror_text` both pass through `_redact_cron_payload(..., force=True)` (fail-closed `"[REDACTED - redaction failed]"`).
  - Live adapter sends run via `DeliveryRouter._deliver_to_platform` (`_LIVE_SEND_CONFIRM_TIMEOUT_SECS = 60`, `SharedRouteAdapters` for credentialless satellite profiles), followed by `_live_send_media` (`scheduler_delivery_media.py`, timeout widened by file size via `scaled_upload_deadline`), and `_seed_live_delivery_sessions` (`thread` mode opens a dedicated handoff thread and seeds it; `in_channel` mode delivers flat and seeds both flat + companion thread sessions as `role="user"`).
  - Standalone fallback (`scheduler_delivery_standalone.py`) runs `asyncio.wait_for(_send_to_platform(...), timeout)` only if the live lane did not time out in-flight or partially deliver; retryable pre-send rejections (`send_path_degraded` or `Not connected` with `retryable=True`) queue onto `gateway.delivery_ledger`.
- **Durable Delivery Queue (`cron/delivery_queue.py`, `cron/delivery_outcome.py`):**
  - External workers (`_HERMES_CRON_EXTERNAL_WORKER == execution_id`, `adapters is None`) targeting adapter platforms enqueue into `<HERMES_HOME>/cron/deliveries.db` (`enqueue_and_wait`, `DEFAULT_DELIVERY_WAIT_TIMEOUT_SECONDS=300s`).
  - Gateway housekeeping drains via `drain_delivery_queue` (`pending` -> `delivering` -> `delivered | failed | suppressed`). Crashed gateways are fenced `unknown` by `recover_abandoned()` and **never retried**.
  - `cron/delivery_outcome.py::settle_queued_delivery()` writes terminal queue results back onto `jobs.json` (`ok` or `delivery_failed`) and `executions.db` (`delivered`/`suppressed`/`failed`), fenced by `execution_id` matching both `latest_execution(job_id)` and `canonical_completions[-1]`.

#### Blueprints, Suggestions & Classifier (`cron/blueprint_catalog.py`, `cron/blueprint_plugins.py`, `cron/skill_blueprints.py`, `cron/suggestions.py`, `cron/suggestion_catalog.py`, `cron/scripts/classify_items.py`)
- `blueprint_catalog.py` defines 16 built-in `AutomationBlueprint` slots (`morning-brief`, `important-mail`, `weekly-review`, `workday-start`, `custom-reminder`, `evening-winddown`, `news-digest`, `bill-renewal-watch`, `price-watch`, `competitor-watch`, `habit-checkin`, `hydration-move`, `meal-plan`, `learn-daily`, `gratitude-journal`, `on-this-day`), plus `blueprint_plugins.py` (`<plugin>:<key>`) and `skill_blueprints.py` (`SKILL.md` `metadata.hermes.blueprint`), all compiling to `create_job()` kwargs via `fill_blueprint()`.
- `suggestions.py` + `suggestion_catalog.py` manage up to `MAX_PENDING=5` consent-first proposals in `suggestions.json` latched by `dedup_key`.
- `cron/scripts/classify_items.py` scores JSON items (`0..10`) via `agent.auxiliary_client.call_llm(task="monitor", temperature=0)` and prints nothing on empty/below-threshold batches so empty stdout suppresses delivery.

---

## 4. Internal Dependencies & Data Flow

```mermaid
flowchart TD
    subgraph Entrypoints["Authoring & Trigger Entrypoints"]
        Tool["tools/cronjob_tools.py"]
        CLI["hermes_cli/cron.py"]
        Plugin["cron/plugin_api.py"]
        Blue["blueprint_catalog / skill_blueprints / suggestions"]
        Ticker["InProcessCronScheduler (scheduler_provider.py)"]
        Chronos["Chronos Webhook /api/cron/fire"]
    end

    subgraph Validation["Store & Safety Gates"]
        Jobs["cron/jobs.py (_jobs_lock, jobs.json)"]
        Invar["jobs_invariants.py & jobs_time.py"]
        Scan["prompt_scan.py & lifecycle_guard.py"]
        Miss["missed_runs.py & occurrences.py & store_health.py"]
    end

    subgraph Dispatch["Dispatch & Execution"]
        Tick["cron/scheduler_tick.py"]
        ExecDB["cron/executions.py (executions.db) & incidents.py"]
        Worker["External Worker (worker_bootstrap & scheduler_adoption)"]
        Auth["cron/scheduler_authority.py (admissions/*.json)"]
        Owner["gateway/session_cron.py (AIAgent owner)"]
        Sched["cron/scheduler.py (run_one_job, run_job, _CronRunScope)"]
        Watch["scheduler_liveness.py (AwakeIdleMeter + progress_at)"]
        NoAgent["scheduler_script.py / monitor.py / scheduler_prompt.py"]
    end

    subgraph Delivery["Delivery & Settlement"]
        Deliv["cron/scheduler_delivery.py"]
        DQueue["cron/delivery_queue.py (deliveries.db) & delivery_outcome.py"]
        Targets["Live Adapters / Standalone / Bot Chat / Room / Inbox / Local"]
    end

    Tool & CLI & Plugin & Blue --> Jobs
    Jobs --> Invar & Scan & Miss
    Ticker --> Tick
    Tick --> Jobs & ExecDB & Sched
    Chronos -->|"verify_fire / claim_fire / fire_claimed"| Sched
    Sched -->|"systemd managed"| Worker -->|"adopt_with_retry"| ExecDB
    Worker --> Sched
    Sched -->|"agent job"| Auth --> Owner
    Owner -->|"owner_execution"| Sched
    Sched --> NoAgent & Watch & Deliv
    Deliv -->|"external worker"| DQueue
    Ticker -->|"drain_delivery_queue"| DQueue -->|"settle_queued_delivery"| Jobs & ExecDB
    Deliv --> Targets
```

### Cross-Subsystem Callback & Boundary Contracts
- **Upward/Peer Imports from `cron/`:**
  - `tools/cronjob_tools.py` -> imports `cron.jobs`, `cron.prompt_scan`, `cron.job_args`, `cron.inbox`, `cron.constants`, `cron.scheduler`.
  - `gateway/run.py` / `gateway/cron_fire.py` -> resolves `resolve_cron_scheduler()`, runs `SupervisedTickerThread`, calls `drain_delivery_queue()`, `fire_overdue_jobs()`, `get_running_job_ids()`, `mark_running_jobs_interrupted()`.
  - `gateway/session_cron.py` -> owns canonical `AIAgent` turn lifecycle (`bind_owner`, `bind_execution`, `deliver_to_local_chat`).
  - `agent/curator.py` -> calls `cron.jobs.referenced_skill_names()` and `rewrite_skill_refs()` so skill consolidation/pruning updates cron jobs atomically.
- **Downward Dependencies of `cron/`:**
  - `run_agent.AIAgent`, `agent.redact`, `agent.deadline.kill_process_tree`, `agent.session_activity.AwakeIdleMeter`, `agent.secret_scope`, `agent.delegation_context`, `agent.estop`.
  - `gateway.delivery` (`DeliveryRouter`), `gateway.mirror.mirror_to_session`, `gateway.session_context`, `gateway.code_skew`, `gateway.status`, `gateway.systemd_scope`.
  - `persistence_assembly.open_persistence`, `hermes_cli.runtime_provider`, `hermes_cli.config`, `hermes_cli.sqlite_util`, `tools.mcp.manager`, `tools.skills_tool`.

---

## 5. Serverless Android Port Blueprint (Pure Kotlin + OpenDuet)

When porting `cron/` to a **100% serverless, single-process Android Kotlin harness** (no daemon gateway, no Python interpreter, no systemd user scopes, no cross-process `flock`), the architecture maps cleanly onto Android Jetpack WorkManager + AlarmManager, Room/SQLite WAL, `java.time`, and OpenDuet's existing engine components:

### 5.1 Observed OpenDuet Baseline vs. Target Parity
Currently in [`android-app/app/src/main/java/com/openduet/app/engine/`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine):
- [`RoutineWorker.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/RoutineWorker.kt) (`L13-32`) is a basic `CoroutineWorker` that scans `app.db.listRoutines()` and fires `app.agentEngine.runRoutineAsync(r)` when `nextRunAt <= Instant.now()`.
- [`OpenDuetDatabase.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/OpenDuetDatabase.kt) (`L164-182, L1095-1240`) stores `routines` and `routine_runs`.
- [`AgentEngine.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/AgentEngine.kt) (`L402-443`) currently runs `runRoutineAsync` **inside the target channel's `threadId`** (`db.getThreadMessages(threadId)`), appending `[Routine] $instruction` directly into chat history with up to 8 tool steps — which lacks Hermes's fresh-session isolation, missed-run/grace policy, prompt scanning, and `[SILENT]` suppression.
- [`SandboxExecutor.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/SandboxExecutor.kt) (`L23-249`) provides path-contained `filesDir/workspace` file operations, `/system/bin/sh -c` execution with timeout, and embedded WebView V8 JS script execution (`runEmbeddedJsCommand`).
- [`BrowserAgent.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/BrowserAgent.kt) (`L69-70`) provides off-screen WebView rendering adapted from OpenMinis `HeadlessRenderHost.kt` (`VirtualDisplay` + `ImageReader` + `Presentation`).

### 5.2 Module-by-Module Kotlin Port Specification

| Hermes `cron/` Concept | Serverless Android Kotlin Component | Implementation Notes |
|---|---|---|
| **Job Store (`jobs.py`, `job_definition.py`, `jobs_time.py`)** | `RoutineStore` / `OpenDuetDatabase` (`routines` table + `Mutex`) | Replace `jobs.json` + `flock` with SQLite WAL transactions in `OpenDuetDatabase` protected by a Kotlin `Mutex`. Add columns: `schedule_kind` (`once\|interval\|cron`), `schedule_json`, `timezone` (IANA `ZoneId`), `grace_minutes` (`Int?`, `0..1440`), `catch_up` (`Boolean?`), `wrap_response` (`Boolean?`), `repeat_times` (`Int?`), `repeat_completed` (`Int`), `state` (`scheduled\|paused\|completed\|error`), `deliver_target`, `failure_deliver`, `skills_json`, `script_path`, `no_agent`, `monitor_script`, `monitor_url`, `monitor_hash`, `context_from_json`, `enabled_toolsets_json`, `quota_hold_until`, `unreachable_retry_json`, `pending_slot`, `fire_claim_json`, `run_claim_json`, `failure_streak`, `last_failure_json`, `last_run_silent`. |
| **Schedule & Anti-Drift Math (`parse_schedule`, `compute_next_run`)** | `ScheduleParser.kt` & `CronTimeEngine.kt` (`java.time.*`) | Port `parse_duration`, `_natural_every_to_cron`, `"in <dur>"`, and ISO parsing using `java.time.ZonedDateTime`, `ZoneId`, `Instant`, and a pure-Kotlin 5-field cron evaluator (e.g., `cron-utils` or lightweight custom matcher). Replicate DST fall-back safety: convert `baseTime` to `ZonedDateTime` in `jobZone ?: profileZone`, evaluate next wall-clock candidate, and verify both `withEarlierOffsetAtOverlap()` and `withLaterOffsetAtOverlap()` strictly exceed `baseInstant`. Never run `_repair_timezone_shifted_cron` on jobs with an explicit `timezone` pin. |
| **Trigger (Axis B `CronScheduler`)** | `RoutineScheduler.kt` (`WorkManager` + `AlarmManager`) | Replace the 60s polling loop (battery-hostile on Android) with event-driven exact scheduling: compute `min(nextRunAt)` across enabled routines and arm `WorkManager` (`OneTimeWorkRequest` with `ExistingWorkPolicy.REPLACE`) or `AlarmManager.setExactAndAllowWhileIdle` (for user-visible exact reminders) + a 15-minute `PeriodicWorkRequest` (`RoutineWorker`) as a safety/misfire backstop. Reconcile on `BOOT_COMPLETED`, `TIMEZONE_CHANGED`, `TIME_SET`, and app foreground. |
| **Execution Ledger & Occurrence Dedup (`executions.py`, `occurrences.py`)** | `RoutineExecutionDao` (`routine_executions` & `routine_incidents` tables) | Track `(id, routine_id, status, scheduled_instant, claimed_at, started_at, finished_at, progress_at, delivery_outcome, error)`. On app cold-start (`OpenDuetApp.onCreate`), sweep stale `claimed`/`running` rows older than `3 * inactivityTimeoutMs` to `unknown` (since Android process death kills all coroutines). Implement `completed_occurrence(routineId, instant)` with `60s` skew tolerance and `pending_slot` single-restore. |
| **Missed-Run & Grace Policy (`missed_runs.py`, `extra_fire.py`)** | `MissedRunEvaluator.kt` | Port exact `_evaluate_due_job` order: restore `pending_slot` once -> check `completed_occurrence` -> check `timezone_migration` vs `expr_edit` -> compute grace `clamp(period / 2, 120s, 7200s)` (or `grace_minutes * 60` floored at `120s`) -> collapse backlog into `missed ×N` ledger rows when `catch_up` is off, or fire once (`catch_up`) when on; retire expired one-shots past `120s` grace unless `catch_up == true`. Keep manual "Run Now" fires as `extra_fire` so `next_run_at` and `repeat.completed` are preserved. |
| **Security Scanners (`prompt_scan.py`, `lifecycle_guard.py`, `job_args.py`)** | `RoutineSecurityGuard.kt` | Port `_strip_invisible_unicode` (preserving emoji ZWJ `\u200D` and tag sequences), strict `_CRON_THREAT_PATTERNS` + `_CRON_EXFIL_COMMAND_PATTERNS` on user prompts, and looser `_CRON_SKILL_ASSEMBLED_PATTERNS` on skill-assembled prompts. Enforce base-URL origin equality on custom provider overrides. Replace `lifecycle_guard.py`'s OS daemon patterns with Android process-suicide guards (blocking commands that `am force-stop <package>` / `kill <myPid>` / `rm -rf filesDir`). |
| **Isolated Agent Execution (`_CronRunScope`, `_construct_cron_agent`)** | `AgentEngine.runRoutineIsolated(...)` | **Fix current `AgentEngine.runRoutineAsync`:** Do **not** append `[Routine]` turns into the user's active chat thread (`MAIN_THREAD_ID`). Instead, allocate an ephemeral session `cron_<id>_<ts>` with empty message history, `cronjob_manage` disabled (recursion guard), `enabled_toolsets` allowlist enforced (`[]` = zero tools), `skipBackgroundReview = true` (skip ~30K token background review forks), and `skipMemory` configurable (match `cron/scheduler.py` `skip_memory=False` for `memories` read-only injection if desired, or `true` for strict isolation). Run inside `CoroutineScope` with an **inactivity watchdog** (`AwakeIdleMeter` equivalent using `SystemClock.elapsedRealtime()` vs `uptimeMillis()` so Doze/deep-sleep time does not falsely trigger idle timeout). |
| **Pre-Run Scripts & Monitor Mode (`scheduler_script.py`, `monitor.py`)** | `SandboxExecutor` + `BrowserAgent` + `OkHttp` | Execute `script` / `monitor_script` strictly inside `SandboxExecutor.workspaceDir` (e.g., `workspace/scripts/<name>` via `/system/bin/sh` or WebView V8 JS via `runEmbeddedJsCommand`), honoring `{"wakeAgent": false}` and empty-stdout silence. For `monitor_url` / web price watches, execute HTTP GET (with private-IP SSRF guard rejecting `127.0.0.0/8`, `10.0.0.0/8`, `169.254.0.0/16`, `192.168.0.0/16`) or headless `BrowserAgent` DOM snapshot (`virtualDisplay` + JS extraction), hash exact UTF-8 bytes with SHA-256, and inject bounded unified diff (`4000` diff chars / `8000` output chars). |
| **Notepad & `context_from` (`notepad.py`, `scheduler_prompt.py`)** | `routine_notepad` table & `routine_outputs/` files | Store per-routine KV cursors in SQLite (`16 KiB/val`, `64 KiB/routine`) and save framed run archives (`**Prompt Characters:** N` / `**Response Characters:** N`) under `filesDir/cron/output/<id>/<ts>.md` (pruned to last 50 files), supporting `context_from: ["self"]` clipped to `8000` chars. |
| **Delivery & Inbox (`scheduler_delivery.py`, `inbox.py`, `delivery_queue.py`)** | `RoutineDeliveryRouter.kt` | Route outputs to: (1) **Inbox / Local Notification** (`NotificationManager` deep-linking to the isolated `cron_<id>_<ts>` session marked unread with `cron_inbox` metadata — matching `cron/inbox.py`), (2) **Channel Mirror/Seed** (explicit opt-in `attachToSession=true` appending a `[Cron delivery]` `role="user"` turn at a turn boundary), or (3) **Webhook / Local Bot-Chat** via `OkHttp` / `OpenDuetDatabase` durable outbox (`routine_deliveries` table) with `[SILENT]` suppression and secret redaction before dispatch. |
| **Resilience (`quota_hold.py`, `unreachable_retry.py`, `incidents.py`)** | `RoutineResiliencePolicy.kt` | On `429` with `Retry-After`, park `next_run_at` past the window (`quota_hold_until`). On pre-tool `UnknownHostException` / `ConnectException` (`apiCalls == 0`) or SQLite lock (`toolCallsAttempted == 0`), apply bounded retry ladders (`5m, 15m, 30m` or `1m, 5m`) while suppressing interim error notifications. Group recurring errors in `routine_incidents` by SHA-256 normalized error signature with `6h` repeat cooldown and operator ack. |
| **Blueprints & Suggestions (`blueprint_catalog.py`, `suggestions.py`)** | `RoutineBlueprintCatalog.kt` | Bundle the 16 `AutomationBlueprint` slot schemas directly in Kotlin so the Capacitor/Android UI renders native forms (`blueprint_form_schema`) and creates routines through the single validated `RoutineStore.createRoutine()` path. |
