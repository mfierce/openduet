# Subsystem 05 — Persistence, SQLite State, Recovery, and Lineage (`persistence/` & Root Storage Layer)

> **Scope & Accuracy Notice:** This manual documents Subsystem 05 of `NousResearch/hermes-agent` (`hermes-android/hermes-agent-src`) strictly from direct inspection of the Python source files, SQLite DDL, helper scripts, developer documentation, and the target Android Kotlin harness (`hermes-android/android-harness` and `android-app`). Every file path, symbol name, constant, SQLite table/column/trigger, and `Lstart-Lend` line range cited below was directly observed.

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Hermes enforces a **strict narrow-waist storage architecture** rooted at [`persistence_assembly.py`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/persistence_assembly.py): **application code never constructs raw `sqlite3.connect(...)` handles to `state.db` or switches behavior by inspecting backend names** (guarded statically via repository health rules HX001/HX002/HX012 in [`AGENTS.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/AGENTS.md) and [`website/docs/developer-guide/session-storage.md`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/website/docs/developer-guide/session-storage.md)). Instead:

1. **Single Application Entry Point (`persistence_assembly.py`)**: Every caller acquires a profile-bound [`PersistenceStore`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/hermes-agent-src/persistence/core/backend.py#L43-L77) through `open_persistence(scope)`, `open_persistence_reader(scope)`, `open_store_admin(...)`, or `open_profile_repair(...)`. Each `ProfileScope` isolates a Hermes profile's `state.db`, `sessions/`, `pending_messages/`, and cache artifacts under a dedicated home directory (`~/.hermes` or `~/.hermes/profiles/<name>`).
2. **22 Typed Repository Protocols (`persistence/core/backend.py` L43–77)**: `PersistenceStore` exposes 22 cohesive domain repositories (`sessions`, `messages`, `lineage`, `search`, `usage`, `usage_analytics`, `admissions`, `runtime`, `bindings`, `coordination`, `routing`, `hosted_rooms`, `hosted_room_peers`, `hosted_room_replicas`, `hosted_room_driver`, `hosted_room_policy`, `hosted_room_attachments`, `worker_executions`, `maintenance`, `state_meta`, `profile_identity`, plus `health`) and an async façade (`aio: AwaitableStore`).
3. **Capability-Driven Branching (`PersistenceCapabilities`)**: Rather than `isinstance(store, SQLiteStore)`, callers inspect declarative boolean flags on `store.capabilities` (`full_text_search`, `substring_search`, `transactional_claims`, `cross_process`, `remote`, `reopen_durability`, `authority_fences`, `durable_admissions`, `receipted_writes`, `physical_admin`).
4. **Canonical Source of Truth & Prompt-Cache Stability**: `state.db` is the single durable authority across CLI, TUI, Gateway messaging adapters, Desktop/Dashboard HTTP server, cron runs, async subagents, and hosted bot rooms. Transcript storage preserves exact prompt-cache stability: `system_prompts` deduplicates prompts by hash, active vs. compacted history is separated via `active` / `compacted` flags + child `sessions` rows linked by `parent_session_id`, and writes trigger monotonic `transcript_revision` / `sessions_list_revision` / `runtime_revision` counters without mutating already-emitted prompt prefixes.
5. **Fail-Open FTS & Fail-Safe Quarantine**: Search indexes (`messages_fts`, `messages_fts_trigram`) can fail open (detaching corrupted virtual table triggers and logging `state_meta['fts_stale'] = '1'`) so canonical writes to `messages` never stall on FTS corruption, whereas structural corruption (`SQLITE_CORRUPT`, `SQLITE_NOTADB`) latches a process-wide corrupt quarantine (`StoreQuarantined`) and diverts live agent/gateway turns to append-only JSONL (`sessions/<id>.jsonl`) and atomic `pending_messages/` recovery payloads.
6. **Backward Compatibility Shim (`hermes_state.py`)**: The legacy `SessionDB` / `AsyncSessionDB` API (`hermes_state.py`) is now a deprecated thin adapter delegating to `persistence_assembly` (scheduled for removal in `v0.27.0`), accompanied by a development-time `gateway.sessiondb_loop_guard` (`hermes_state_loop_guard.py`) that flags synchronous DB calls on an active `asyncio` event loop.

At repository scale (`docs/COMPLETE_MODULE_INVENTORY.md`), `persistence/` comprises **170 Python files totaling 54,682 LOC** (454 classes, 1,508 top-level functions), making it the primary persistence spine imported across `gateway` (234 import edges), `hermes_cli` (62 edges), and coupled to `session_rules` (57 edges).

---

## 2. Complete Module Coverage Table

### 2.1 Root Storage, Facade, Rescue & Policy Modules (`hermes-agent-src/*.py`)

| File | LOC | Role | Key Classes / Functions (Exact Lines) |
|---|---:|---|---|
| `persistence_assembly.py` | 377 | Single application door; resolves provider, caches `PersistenceBackend` per home, exposes open/admin/repair/health/close APIs | `Persistence`, `profile_scope`, `open_persistence`, `open_persistence_reader`, `open_store_admin`, `open_profile_repair`, `live_stores`, `storage_health`, `store_exists`, `close_stores_under`, `close_all_stores`, `_provider_for_home`, `_KNOWN_PROVIDERS = ("sqlite",)` (L1–377) |
| `hermes_state.py` | 655 | Deprecated `SessionDB` & `AsyncSessionDB` facade (removed in `v0.27.0`) forwarding to `persistence_assembly`; GC reaper for unclosed instances | `_SessionDB`, `_AsyncSessionDB`, `_reap_collected_stacks`, `_divert_session_transcript_jsonl` (L586), `__getattr__` (L1–655) |
| `hermes_state_common.py` | 17 | Shared schema downgrade sentinel comment & title source constants | `# CREATE TABLE IF NOT EXISTS session_admissions`, `TITLE_SOURCE_DERIVED = "derived"`, `TITLE_SOURCE_LLM = "llm"` (L1–17) |
| `hermes_state_loop_guard.py` | 143 | Event-loop guard detecting synchronous SQLite reads/writes inside an active `asyncio` loop | `LoopSessionDBCall`, `CONFIG_KEY = 'gateway.sessiondb_loop_guard'`, `_MODES = ('warn', 'raise', 'record')` (L1–143) |
| `hermes_state_registry.py` | 37 | Deprecated plugin compatibility wrappers over `persistence_assembly` | `acquire()`, `release()`, `release_or_close()` (L1–37) |
| `sqlite_support.py` | 1073 | Low-level SQLite PRAGMA, WAL fallback, cross-VM/NFS guard, WAL-reset vulnerability gate, macOS fullfsync barrier, permissions, writability preflight | `WalUnsupportedError`, `apply_wal_with_fallback`, `is_sqlite_wal_reset_vulnerable`, `_WAL_SIZE_LIMIT_BYTES = 64*1024*1024`, `_CROSS_VM_FSTYPES`, `_NETWORK_FS_FSTYPES`, `apply_database_pragmas`, `open_db`, `add_column_if_missing`, `read_only_db_uri`, `secure_db_files`, `preflight_db_writability`, `is_zeroed_sqlite_file` (L1–1073) |
| `storage_errors.py` | 187 | Canonical error classifiers for malformed DB, lock contention, disk full, and FTS5-scoped corruption | `SQLITE_CORRUPT_VTAB = 267`, `is_malformed_db_error`, `is_sqlite_lock_error`, `is_lock_contention`, `is_disk_full_error`, `is_fts_scoped_corruption_error`, `classify_persistence_error` (L1–187) |
| `storage_limits.py` | 24 | Hard message pagination / safety caps (`_MAX_SAFE_MESSAGES = 20_000`) for resume and export | `_MAX_SAFE_MESSAGES`, `resolved_max_resume_messages()`, `resolved_max_export_messages()` (L1–24) |
| `storage_user_copy.py` | 195 | User-facing error taxonomy & machine codes for init/runtime DB failures | `StorageFailure`, `_STORAGE_FAILURES`, `describe_storage_failure`, `set_last_init_error`, `get_last_init_error`, `format_session_db_unavailable` (L1–195) |
| `session_rescue.py` | 23 | Emergency append-only JSONL transcript writer used when `state.db` is quarantined/replaced | `divert_session_transcript_jsonl` (L10) (L1–23) |
| `session_retention.py` | 274 | Archiving, pruning, spillover/media cleanup, deletion hook dispatch, and `VACUUM` trigger gating | `AUTO_VACUUM_MIN_FREELIST_RATIO = 0.25`, `emit_session_deleted`, `remove_session_files`, `collect_retired_spillover`, `collect_retired_media`, `after_sessions_removed`, `archive_sessions`, `run_auto_archive`, `run_auto_prune_and_vacuum` (L1–274) |
| `session_keys.py` | 15 | Extracts named profile namespace from `agent:<ns>:...` session keys | `profile_from_session_key` (L1–15) |

### 2.2 `persistence/` Package Manifest (170 Files, 54,682 LOC)

#### A. Package Root & `persistence/core/` (Architecture Contracts, Errors, Identity & Async Bridge)

| File | LOC | Classes | Top Functions |
|---|---:|---|---|
| `persistence/__init__.py` | 140 | — (public contract re-exports) | — |
| `persistence/core/__init__.py` | 1 | — | — |
| `persistence/core/backend.py` | 104 | `PersistenceStore(L43-77)`, `PersistenceBackend(L81-104)` | — |
| `persistence/core/capabilities.py` | 31 | `PersistenceCapabilities(L14-31)` | — |
| `persistence/core/context.py` | 50 | `ProfileScope(L29-50)` | `_canonical_dir(L15)`, `canonical_home_key(L23)` |
| `persistence/core/conventions.py` | 78 | `RowVisibility(L30-35)`, `_StoredInstant(L45-54)` | `ensure_utc(L38)`, `_instant_from_epoch(L57)`, `stored_instant(L63)` |
| `persistence/core/errors.py` | 398 | `PersistenceError(L69-72)`, `NotFound(L75-84)`, `SessionRowMissing(L87-94)`, `Conflict(L97-103)`, `_SessionConflict(L106-114)`, `CompressionClosed(L117-131)` (+32 subclasses) | `_one_line(L327)`, `busy_refusal(L396)` |
| `persistence/core/fences.py` | 14 | Type aliases (`RuntimeEpoch`, `Generation`, `FenceToken`, etc.) | — |
| `persistence/core/health.py` | 36 | `StorageState(L13-17)`, `StorageProbe(L21-25)`, `StorageHealth(L29-36)` | — |
| `persistence/core/identity.py` | 59 | `PageRequest(L43-51)`, `Page(L55-59)` | — |
| `persistence/core/keys.py` | 29 | — | `profile_from_session_key_namespace(L13)`, `session_key_profile(L21)` |
| `persistence/core/canonical.py` | 28 | — | `canonical_dumps(L16)`, `canonical_json(L21)` |
| `persistence/core/artifacts.py` | 68 | `SessionArtifacts(L36-68)` | `_is_dump_of(L26)` |
| `persistence/core/aio.py` | 88 | `AwaitableRepository(L29-50)`, `AwaitableStore(L79-88)` | `_complete(L53)`, `_refusal(L60)`, `_repository_protocols(L72)` |
| `persistence/core/admin.py` | 298 | `AdminUnsupported(L31-35)`, `HealthCheckUnavailable(L38-39)`, `SessionRecoveryError(L42-43)`, `SessionRecoverySafetyError(L46-47)`, `SessionRecoverySourceError(L50-51)`, `AdminLockHandle(L54-55)` (+3) | — |

#### B. Abstract Domain Protocols (`persistence/conversation/`, `persistence/authority/`, `persistence/gateway/`, `persistence/housekeeping/`, `persistence/workers/`)

| File | LOC | Classes | Top Functions |
|---|---:|---|---|
| `persistence/conversation/__init__.py` | 1 | — | — |
| `persistence/conversation/sessions.py` | 1326 | `TitleConflict(L279-286)`, `CanonicalTitleLocked(L289-298)`, `SessionExists(L301-309)`, `RecentBrowseTimeout(L312-315)`, `SessionLineageKind(L321-327)`, `TitleSource(L330-335)` (+34) | `is_automatic_end_reason(L200)`, `is_explicit_close_reason(L205)`, `bound_activity_description(L210)`, `normalize_activity_provenance(L218)`, `workspace_key(L224)`, `parse_model_config(L229)` (+3) |
| `persistence/conversation/messages.py` | 1223 | `TranscriptView(L98-103)`, `ReplaceMode(L106-114)`, `NewMessage(L138-216)`, `RowStamp(L220-228)`, `RowDisposition(L231-236)`, `RowOutcome(L240-262)` (+39) | `_live_or_column(L117)`, `_count(L122)`, `_json_text(L127)`, `batch_progress(L293)`, `stamp_live(L373)`, `_same(L574)` |
| `persistence/conversation/lineage.py` | 161 | `CompressionChild(L23-38)`, `LineageAdoption(L42-52)`, `LineageRepository(L56-161)` | — |
| `persistence/conversation/search.py` | 119 | `SearchSort(L48-53)`, `SearchContext(L57-61)`, `SearchHit(L65-77)`, `SearchIndexRebuildStatus(L81-94)`, `SessionSearch(L98-119)` | — |
| `persistence/conversation/usage.py` | 262 | `BillingRoute(L39-45)`, `TokenCounts(L49-61)`, `UsageDelta(L65-84)`, `RouteUsage(L88-92)`, `UsageTotalsQuery(L96-104)`, `UsageTotals(L108-112)` (+4) | — |
| `persistence/authority/__init__.py` | 1 | — | — |
| `persistence/authority/admissions.py` | 404 | `AdmissionIntent(L52-57)`, `AdmissionStatus(L60-66)`, `AdmissionOutcome(L69-78)`, `AnyHead(L81-84)`, `AdmissionRecord(L92-111)`, `ClaimedAdmission(L115-119)` (+12) | `raise_gate(L149)`, `steer_replayed(L238)` |
| `persistence/authority/bindings.py` | 354 | `NewSessionBinding(L115-156)`, `SessionBinding(L160-176)`, `ReservedBinding(L180-184)`, `LocalLineage(L188-192)`, `BindingMarks(L196-201)`, `LegacyAdoptionScan(L205-209)` (+3) | `local_session_id(L46)`, `cron_request_id(L52)`, `cron_run_from_request(L57)`, `legacy_cron_run_job(L72)`, `api_generation_id(L78)`, `room_session_id(L85)` (+3) |
| `persistence/authority/coordination.py` | 684 | `HandoffStatus(L249-255)`, `HandoffState(L259-264)`, `PendingHandoff(L268-274)`, `OwnerStamp(L278-282)`, `RecordedOwner(L286-290)`, `OrphanCompletion(L294-299)` (+12) | `turn_lease_holder_pid(L136)`, `_raw_flood_wait(L145)`, `is_flood_error(L155)`, `_flood_wait_seconds(L161)`, `flood_not_before(L176)`, `_notify(L185)` (+1) |
| `persistence/authority/runtime.py` | 704 | `ChatPickParams(L103-110)`, `_Command(L124-132)`, `ModelPick(L136-144)`, `Branch(L148-164)`, `ReasoningPick(L168-175)`, `Workspace(L179-184)` (+29) | `_text(L81)`, `_reasoning_level(L87)`, `mutation_receipt_key(L93)`, `chat_pick_key(L113)`, `parse_project_membership(L301)`, `_editor_fingerprint(L345)` (+7) |
| `persistence/authority/subagents.py` | 296 | `SubagentState(L51-60)`, `SubagentRecord(L65-82)`, `SubagentWrite(L86-95)`, `SubagentLimits(L99-103)`, `SubagentRecovery(L107-113)`, `AutoResumeClaim(L117-121)` (+6) | `parent_superseded_note(L176)` |
| `persistence/authority/vocabulary.py` | 84 | `OwnerRule(L51-56)` | `admission_fingerprint(L62)`, `retry_input(L74)` |
| `persistence/gateway/__init__.py` | 1 | — | — |
| `persistence/gateway/routing.py` | 390 | `TopicAlreadyLinked(L74-79)`, `TopicBinding(L83-94)`, `RecoveredPeerSession(L98-102)`, `OrphanReport(L106-118)`, `NeverActiveSession(L122-131)`, `NeverActivePrune(L135-142)` (+2) | `route_namespace(L62)`, `normalize_topic_profile_name(L68)`, `_route(L161)`, `gateway_runtime(L170)`, `resume_route(L201)` |
| `persistence/gateway/hosted_rooms.py` | 881 | `_OneMessage(L130-134)`, `HostedRoomError(L137-138)`, `HostedRoomRefusal(L141-142)`, `RoomNotFoundError(L145-146)`, `RoomHistoryExpiredError(L149-152)`, `RoomConflictError(L155-156)` (+48) | `grant_digest(L112)`, `room_grant_hard_expiry(L117)`, `_task_identifier(L273)` |
| `persistence/housekeeping/__init__.py` | 1 | — | — |
| `persistence/housekeeping/maintenance.py` | 414 | `PruneCriteria(L96-123)`, `PruneCandidate(L127-138)`, `PruneResult(L142-146)`, `PruneReclaimEstimate(L150-156)`, `SessionExportRow(L160-239)`, `SessionExport(L243-247)` (+7) | — |
| `persistence/housekeeping/profile_identity.py` | 93 | `ProfileIdentityCollision(L34-39)`, `ProfileRekeyCounts(L47-65)`, `ProfilePurgeCounts(L69-80)`, `ProfileIdentityRepository(L84-93)` | `profile_namespace(L29)`, `_present(L42)` |
| `persistence/housekeeping/state_meta.py` | 53 | `StateMetaEntry(L25-29)`, `StateMetaRepository(L33-53)` | — |
| `persistence/workers/__init__.py` | 1 | — | — |
| `persistence/workers/executions.py` | 236 | `WorkerKind(L46-52)`, `WorkerStatus(L55-61)`, `WorkerExecutionRecord(L65-78)`, `AdmissionWorkerScope(L82-92)`, `ChildExecution(L96-101)`, `ChildReservation(L105-109)` (+4) | — |
| `persistence/workers/compaction.py` | 114 | `WorkerCompaction(L32-51)`, `WorkerArchiveResult(L55-59)`, `WorkerCompressionPublication(L63-89)`, `WorkerPublishResult(L93-98)`, `WorkerCompactionVerbs(L101-114)` | `_rows(L27)` |
| `persistence/workers/compression.py` | 91 | `WorkerCooldown(L22-26)`, `WorkerCooldownSnapshot(L30-35)`, `WorkerCompressionRepository(L38-91)` | — |
| `persistence/workers/compression_reads.py` | 46 | `WorkerLineageView(L21-30)`, `WorkerCompressionReads(L33-46)` | — |
| `persistence/workers/delegations.py` | 149 | `WorkerDelegationDispatch(L34-43)`, `WorkerDelegationCompletion(L47-52)`, `WorkerDelegationChild(L56-60)`, `WorkerDelegationClaim(L64-68)`, `WorkerDelegationPayload(L72-75)`, `WorkerDelegationView(L90-101)` (+1) | `delegation_payload(L78)` |
| `persistence/workers/receipts.py` | 28 | `WorkerReceiptReads(L19-28)` | — |
| `persistence/workers/sessions.py` | 206 | `TranscriptAppendOptions(L52-55)`, `WorkerSessionCreate(L58-75)`, `WorkerTitleResult(L79-84)`, `WorkerActivity(L88-93)`, `WorkerBillingRoute(L97-102)`, `RowAnnotation(L106-122)` (+2) | — |
| `persistence/workers/vocabulary.py` | 62 | — | `row_annotations(L60)` |

#### C. SQLite Core Engine (`persistence/sqlite/` & `persistence/sqlite/_state/`)

| File | LOC | Classes | Top Functions |
|---|---:|---|---|
| `persistence/sqlite/__init__.py` | 41 | — | `__getattr__(L30)` |
| `persistence/sqlite/_backend.py` | 349 | `SQLiteBackend(L185-313)`, `SQLiteStore(L316-349)` | `register_repository(L99)`, `_store_error(L115)`, `translated(L136)`, `_store_executor(L158)`, `_home_bound(L167)` |
| `persistence/sqlite/_registry.py` | 517 | `_TeardownBarrier(L49-65)`, `_Generation(L68-78)` | `_open_holder(L102)`, `_teardown(L109)`, `_close_quietly(L116)`, `_path_lifecycle_lock_locked(L129)`, `_admit_teardown_locked(L138)`, `_finish_teardown(L152)` (+14) |
| `persistence/sqlite/_holder.py` | 1659 | `StoreHolder(L233-1659)` | `_ensure_test_isolation(L101)`, `_secure_state_db_files(L134)`, `_close_time_checkpoint_configurable(L202)`, `_foreign_state_db_holders(L210)`, `set_token_delta_applier(L221)`, `_apply_token_delta(L227)` |
| `persistence/sqlite/_schema.py` | 1990 | — | `_meta_row(L56)`, `_delete_meta(L61)`, `_positive_int(L65)`, `next_title_in_lineage(L75)`, `_holder_cmdline(L107)`, `_legacy_inline_reinsert_sql(L201)` (+66) |
| `persistence/sqlite/_schema_ddl.py` | 1165 | — | `_sql_literal(L15)`, `_sql_json_extract(L24)`, `_non_continuation_child_sql(L34)`, `_legacy_reset_child_sql(L59)`, `_ephemeral_child_sql(L74)`, `_first_segments_not_marked_with_their_parent(L88)` (+14) |
| `persistence/sqlite/services.py` | 60 | `SQLiteStorageHealth(L46-57)` | `probe_state_db(L21)` |
| `persistence/sqlite/_dashboard_procs.py` | 14 | — | `_dashboard_subcommand_index(L4)`, `_is_ephemeral_port_zero_backend(L8)` |
| `persistence/sqlite/_state/__init__.py` | 2 | — | — |
| `persistence/sqlite/_state/common.py` | 407 | — | `escape_like(L27)`, `_shape_preview(L33)`, `is_automatic_end_reason(L68)`, `stat_db_file_identity(L77)`, `_ended_by_compression(L87)`, `_placeholders(L91)` (+14) |
| `persistence/sqlite/_state/dbfile.py` | 964 | `RetiredGenerationCaptureError(L542-543)` | `_prepare_connection_retirement(L37)`, `_is_operator_store_link(L86)`, `refuse_planted_state_db_link(L101)`, `_chmod_pinned_inode(L115)`, `_pread_db_range(L147)`, `header_probes_under(L184)` (+32) |
| `persistence/sqlite/_state/errors.py` | 201 | `CompressionSessionClosedError(L49-57)`, `CompressionSessionBusyError(L60-61)`, `SessionCompressionInProgressError(L64-68)`, `PruneRowUnresolvedError(L71-73)`, `PruneRowStaleError(L76-81)`, `HeldRowRewrittenError(L84-89)` (+5) | `_is_no_more_rows(L20)`, `is_transient_sqlite_error(L26)`, `is_malformed_schema_error(L34)`, `classify_persistence_error(L183)` |
| `persistence/sqlite/_state/guard.py` | 179 | — | `_real_platform_state_root(L26)`, `_running_under_pytest(L54)`, `_process_looks_like_pytest(L76)`, `_has_pytest_ancestor(L98)`, `_in_test_context(L121)`, `_is_production_state_db(L126)` (+3) |
| `persistence/sqlite/_state/health.py` | 114 | — | `_key(L45)`, `is_structural_corruption_error(L49)`, `mark_storage_corrupt(L60)`, `note_storage_error(L75)`, `storage_state(L83)`, `storage_corrupt_reason(L89)` (+1) |
| `persistence/sqlite/_state/holders.py` | 658 | — | `read_only_db_uri(L27)`, `_read_proc_argv(L45)`, `describe_holder_pid(L60)`, `_looks_like_python_executable(L72)`, `_python_execution_target(L81)`, `_looks_like_hermes(L122)` (+16) |
| `persistence/sqlite/_state/keys.py` | 91 | — | `cron_request_id(L19)`, `prefix_range(L24)`, `cron_request_range(L30)`, `cron_run_from_request(L35)`, `legacy_cron_run_job(L55)`, `admission_fingerprint(L61)` (+3) |
| `persistence/sqlite/_state/lockguard.py` | 204 | — | `supported(L85)`, `_flock(L89)`, `_ofd_lock(L95)`, `_identity(L106)`, `own_descriptors(L114)`, `_own_fds_for(L135)` (+3) |
| `persistence/sqlite/_state/lockowners.py` | 124 | — | `_describe_range(L35)`, `parse_proc_locks(L49)`, `state_db_write_lock_holders(L81)`, `log_write_lock_holders(L115)` |
| `persistence/sqlite/_state/readpool.py` | 298 | `_PathReadBudget(L150-244)` | `_proc_fd_targets(L75)`, `_open_fd_count(L87)`, `_fd_soft_limit(L99)`, `_fd_headroom_ok(L121)`, `_reclaim_idle_read_conn_anywhere(L142)`, `_read_budget_key(L253)` (+2) |
| `persistence/sqlite/_state/repair.py` | 1232 | `_ProbeFailure(L770-780)` | `_sidecars(L85)`, `_read_offline(L90)`, `_claim_repair_attempt(L108)`, `_open_lock_file(L118)`, `_msvcrt_lock(L129)`, `_try_lock_nonblocking(L135)` (+51) |
| `persistence/sqlite/_state/write.py` | 118 | `WriterMutexTimeout(L18-29)` | `write_site(L35)`, `_describe_code(L52)`, `describe_site(L57)`, `writer_mutex_until(L67)`, `_log_writer_owner(L89)`, `maintain_after_commit(L112)` |

#### D. SQLite Admin, Authority, Conversation, Gateway, Housekeeping & Workers Implementations

| File | LOC | Classes | Top Functions |
|---|---:|---|---|
| `persistence/sqlite/admin/__init__.py` | 12 | — | — |
| `persistence/sqlite/admin/_backup.py` | 767 | `_SQLiteBackupTimeout(L41-42)`, `_SQLiteBackupRestarted(L51-52)`, `_CopyRate(L75-82)`, `_OffThreadCopy(L149-174)`, `_PrePublishFailed(L500-502)`, `BackupAdmin(L621-767)` | `_close_quietly(L45)`, `_uses_wal(L68)`, `_stepped_attempt(L85)`, `_stepped_rollback_journal_copy(L115)`, `_wal_copy_until_deadline(L133)`, `_safe_copy_db(L177)` (+11) |
| `persistence/sqlite/admin/_base.py` | 54 | `AdminFile(L16-54)` | — |
| `persistence/sqlite/admin/_doctor.py` | 320 | `SQLiteRepairGuard(L111-120)`, `DoctorAdmin(L123-320)` | `_install_integrity_check_lease(L49)`, `_header_mode(L77)`, `_refusal(L86)`, `_watcher_mtime_ns(L98)`, `_newest_mtime_ns(L106)` |
| `persistence/sqlite/admin/_lost_and_found.py` | 888 | `LostAndFoundError(L98-99)`, `LayoutEvidence(L543-567)` | `_parse_sqlite3_cli_version(L102)`, `find_sqlite3_cli_refusal(L119)`, `find_sqlite3_cli(L125)`, `_cli_supports_recover(L162)`, `run_cli_lost_and_found_recover(L185)`, `_cli_recover_attempts(L215)` (+30) |
| `persistence/sqlite/admin/_maintenance.py` | 758 | `_TeardownProgress(L71-87)`, `_VacuumProgress(L91-102)`, `_HolderWatch(L105-139)`, `_FtsStorageOptimizer(L142-619)`, `MaintenanceAdmin(L622-758)` | `_optimize_fts(L42)`, `_try_checkpoint(L63)` |
| `persistence/sqlite/admin/_reconcile.py` | 549 | `BrowseBudgetExceeded(L226-227)`, `_Budget(L230-256)`, `_LaggingStoreDamaged(L300-305)`, `_SiblingStillBusy(L356-357)` | `schema_drift_reason(L31)`, `_reconcile_snapshot(L37)`, `_require_history_tables(L65)`, `_reconcile_locked(L71)`, `canonical_home(L119)`, `_canonical_hermes_home(L123)` (+16) |
| `persistence/sqlite/admin/_recovery.py` | 1272 | `_RowidRangeSalvage(L481-577)` | `_sidecar_path(L65)`, `_resolved_output_path(L69)`, `_validate_paths(L74)`, `_source_fingerprint(L102)`, `_format_bytes(L112)`, `_same_filesystem(L122)` (+39) |
| `persistence/sqlite/admin/_schema_history.py` | 280 | `_TableHistory(L37-43)` | `_apply(L46)`, `declared_snapshots(L55)`, `current_declared_columns(L67)`, `reachable_physical_layouts(L71)` |
| `persistence/sqlite/admin/profile_repair.py` | 550 | `SQLiteProfileRepairAdmin(L170-550)` | `_rekey_origin_json(L42)`, `_rekey_routing_entry(L51)`, `_rekey_routing_rows(L68)`, `_rekey_meta_receipts(L95)`, `_stored_profile(L128)`, `_table_columns(L134)` (+2) |
| `persistence/sqlite/admin/store.py` | 14 | `SQLiteStoreAdmin(L13-14)` | — |
| `persistence/sqlite/authority/_admission_media.py` | 128 | — | `_held_media_paths(L25)`, `_history_mentions(L50)`, `history_mentions(L74)`, `unheld_media(L87)`, `settled_media(L98)`, `record_retired_media(L111)` (+2) |
| `persistence/sqlite/authority/_admission_owner.py` | 390 | — | `authorize_admission(L51)`, `_replace_queued(L68)`, `_fold_queued(L78)`, `_admit_target(L99)`, `_one_target(L108)`, `_retry_rewrite(L123)` (+15) |
| `persistence/sqlite/authority/_admission_store.py` | 442 | — | `admit_session_input(L63)`, `get_session_admission(L111)`, `find_session_admission(L117)`, `list_session_admissions(L124)`, `latest_session_admission(L136)`, `claim_session_input(L155)` (+11) |
| `persistence/sqlite/authority/_binding_api.py` | 123 | — | `declared_session(L17)`, `bind_api(L28)`, `_heal_replacement(L106)`, `api_binding_receipt(L117)` |
| `persistence/sqlite/authority/_binding_history.py` | 116 | — | `_history_row(L18)`, `_owner_user(L26)`, `import_history_control(L31)`, `authorize_history(L38)`, `history_binding(L64)`, `same_history_owner(L69)` (+2) |
| `persistence/sqlite/authority/_local.py` | 461 | — | `commit_local_session(L26)`, `_row_cwd(L91)`, `_row_project_id(L103)`, `release_handed_off_receipts(L113)`, `local_receipt(L128)`, `binding_record(L143)` (+21) |
| `persistence/sqlite/authority/_local_migration.py` | 50 | — | `bind_legacy_target(L13)` |
| `persistence/sqlite/authority/_mutation.py` | 292 | — | `authorize_write(L24)`, `mutate_runtime_session(L34)`, `apply_action(L118)`, `_delete(L178)`, `_rewind(L185)`, `_summarized_by_compaction(L219)` (+2) |
| `persistence/sqlite/authority/_mutation_publish.py` | 188 | — | `_profile_from_session_key(L19)`, `compress_in_transaction(L33)`, `_branch_boundary(L60)`, `_child_policy(L82)`, `branch_in_transaction(L100)`, `reset_in_transaction(L155)` |
| `persistence/sqlite/authority/_runtime.py` | 307 | — | `_typed(L54)`, `refused(L69)`, `_text(L84)`, `_sqlite_text(L94)`, `_sqlite_payload_json(L110)`, `_epoch(L125)` (+17) |
| `persistence/sqlite/authority/_runtime_ends.py` | 198 | — | `_profile_home_of(L13)`, `_assert_profile_unowned(L24)`, `begin_runtime_epoch(L55)`, `current_epoch(L71)`, `_persist_close(L79)`, `forget_persisted_close(L89)` (+6) |
| `persistence/sqlite/authority/_runtime_guards.py` | 135 | — | `_ended_by_compression(L13)`, `require_not_executing(L17)`, `_require_transcript_unleased(L32)`, `require_target_advanceable(L42)`, `require_idle(L51)`, `_continuation_edges(L63)` (+2) |
| `persistence/sqlite/authority/_runtime_picks.py` | 286 | — | `local_snapshot(L15)`, `validate_prepared(L29)`, `_commit_policy(L38)`, `model_in_transaction(L50)`, `reasoning_in_transaction(L74)`, `workspace_in_transaction(L90)` (+13) |
| `persistence/sqlite/authority/_runtime_retirement.py` | 88 | — | `retired_session(L11)`, `first_generation(L17)`, `keep_passed_fences(L38)`, `has_mutation_receipt(L55)`, `delete_in_transaction(L64)`, `expiring_retirements(L81)` |
| `persistence/sqlite/authority/admissions.py` | 255 | `SQLiteAdmissionRepository(L53-252)` | `_record(L42)`, `_claimed(L48)` |
| `persistence/sqlite/authority/bindings.py` | 178 | `SQLiteSessionBindingRepository(L48-175)` | `_new_receipt(L36)` |
| `persistence/sqlite/authority/coordination.py` | 819 | `SQLiteCoordinationRepository(L134-816)` | `_require_settled(L58)`, `_claim_lease_row(L75)`, `_replay_pending(L93)`, `_past_replay_age(L114)`, `_json_object(L120)`, `_exhausted_warning(L128)` |
| `persistence/sqlite/authority/runtime.py` | 228 | `SQLiteSessionRuntimeRepository(L75-225)` | `_derive(L45)`, `_mutation_call(L54)`, `_legacy_prepared(L61)`, `_chat_params(L70)` |
| `persistence/sqlite/authority/subagents.py` | 532 | `_RouteMoved(L190-191)`, `SubagentLedgerVerbs(L198-532)` | `_record(L59)`, `_row(L66)`, `_rows(L71)`, `_upsert(L75)`, `_apply_limits(L88)`, `_note(L99)` (+9) |
| `persistence/sqlite/conversation/__init__.py` | 1 | — | — |
| `persistence/sqlite/conversation/_errors.py` | 64 | — | `refusals(L29)` |
| `persistence/sqlite/conversation/_store/__init__.py` | 1 | — | — |
| `persistence/sqlite/conversation/_store/api_content.py` | 61 | — | `set_latest_user_api_content(L10)`, `set_message_api_content(L35)` |
| `persistence/sqlite/conversation/_store/compaction_display.py` | 43 | — | `not_a_later_tool_copy_sql(L14)`, `later_tool_copy_ids(L23)` |
| `persistence/sqlite/conversation/_store/compression.py` | 795 | — | `_cooldown_row(L64)`, `_walk_compression_chain(L82)`, `stamp_compression_ancestors(L123)`, `reopen_if_explicitly_closed(L161)`, `stamp_legacy_compression_chains(L206)`, `find_live_compression_child(L221)` (+29) |
| `persistence/sqlite/conversation/_store/core.py` | 227 | `SessionResumeTooLargeError(L19-30)`, `SessionExportTooLargeError(L33-41)` | `_is_background_review_harness_message(L50)`, `_strip_background_review_harness(L59)`, `_is_stale_tool_call_marker_message(L86)`, `_strip_stale_tool_call_markers(L95)`, `_delete_unreferenced_system_prompts(L120)`, `_session_row_dict(L128)` (+2) |
| `persistence/sqlite/conversation/_store/coverage.py` | 489 | — | `_text_of(L17)`, `_holds_as_block(L28)`, `_images_replaced(L41)`, `_carried_tail_ids(L57)`, `_index_held_dicts(L107)`, `_claim_stored_copy(L128)` (+13) |
| `persistence/sqlite/conversation/_store/detached_results.py` | 59 | — | `append_delegation_delivery(L22)`, `append_completion_note(L32)`, `_append_detached_result(L40)` |
| `persistence/sqlite/conversation/_store/gateway.py` | 34 | — | `list_gateway_sessions(L11)` |
| `persistence/sqlite/conversation/_store/identity.py` | 108 | — | `_live_or_column(L12)`, `_uid_list(L17)`, `_uid_map(L25)`, `_tool_call_uid_map(L37)`, `_absorbed_uids_json(L41)`, `_tool_call_uids_json(L46)` (+6) |
| `persistence/sqlite/conversation/_store/legacy_refusal.py` | 294 | — | `_discover_sql(L42)`, `_meta(L62)`, `_set_meta(L67)`, `_is_refusal_boundary(L72)`, `_is_final_reply(L80)`, `_continued_parent_sql(L84)` (+8) |
| `persistence/sqlite/conversation/_store/local.py` | 174 | — | `_policy_target(L19)`, `retire_local_receipts(L31)`, `local_lineage_owner(L54)`, `owned_lineage_ids(L69)`, `local_conversation_ids(L77)`, `local_lineage_index(L92)` (+5) |
| `persistence/sqlite/conversation/_store/local_lineage.py` | 84 | — | `validate_local_lineage(L11)`, `_routed_entry(L40)`, `_commit_local_target(L47)`, `advance_local_target(L55)` |
| `persistence/sqlite/conversation/_store/local_migration.py` | 20 | — | `legacy_lineage_root(L11)` |
| `persistence/sqlite/conversation/_store/media.py` | 37 | — | `retire_media(L14)`, `retire_spillover(L26)` |
| `persistence/sqlite/conversation/_store/messages.py` | 1981 | — | `_bump_conversation_generation(L44)`, `_encode_content(L58)`, `_decode_content(L81)`, `_encode_display_metadata(L90)`, `_decode_display_metadata(L108)`, `_reasoning_json_text(L125)` (+82) |
| `persistence/sqlite/conversation/_store/messages_sql.py` | 149 | — | `_lineage_rows_sql(L56)`, `_coerce_timestamp(L109)`, `_parse_tool_calls(L121)`, `_tool_calls_count(L131)`, `_tool_calls_len(L135)`, `_scrub_surrogates(L141)` (+1) |
| `persistence/sqlite/conversation/_store/model_config.py` | 60 | — | `update_conversation_model_config_value(L11)`, `session_ids_with_model_config_key(L35)`, `recent_model_config_key_ids(L44)` |
| `persistence/sqlite/conversation/_store/mutation_transcript.py` | 42 | — | `rewind_in_transaction(L9)` |
| `persistence/sqlite/conversation/_store/portability.py` | 208 | — | `_rich_select(L21)`, `_compact_session_cols(L63)`, `_rich_row(L76)`, `_read_rows(L83)`, `distinct_session_cwds(L89)`, `list_cron_job_runs(L104)` (+4) |
| `persistence/sqlite/conversation/_store/prompt_refresh.py` | 49 | — | `request_prompt_refresh(L15)`, `prompt_refresh_epoch(L35)`, `count_sessions_with_stored_prompt(L44)` |
| `persistence/sqlite/conversation/_store/prune_rewrite.py` | 270 | — | `rewritten_held_row_ids(L23)`, `held_row_mismatches(L47)`, `rewrite_pruned_rows(L129)` |
| `persistence/sqlite/conversation/_store/replayed_user.py` | 48 | — | `_canonical_replayed_user_content(L10)`, `_exact_replayed_user_clone_key(L19)`, `_find_duplicate_replayed_user_message(L29)` |
| `persistence/sqlite/conversation/_store/retirement.py` | 243 | — | `retired_in(L17)`, `create_conflict(L21)`, `_compact_result(L34)`, `retire_terminal_receipts(L49)`, `retire_sessions(L97)`, `retire_mutation_receipts(L122)` (+6) |
| `persistence/sqlite/conversation/_store/rewind.py` | 226 | `RewindTargetUnavailableError(L19-22)`, `RewindPlan(L26-36)`, `RewindOutcome(L40-45)` | `_user_indices(L48)`, `_comparison_content(L53)`, `retain_refused_turn_for_display(L60)`, `_plan_refused_retention(L94)`, `rewind_user_turn(L117)`, `plan_user_turn_rewind(L172)` |
| `persistence/sqlite/conversation/_store/rules.py` | 222 | — | `lift_data_use(L34)`, `stamp_message_uid(L41)`, `_is_checkpoint_item(L59)`, `_newest_checkpoint_carrier(L63)`, `_sanitize_surrogates(L82)`, `_localize(L110)` (+5) |
| `persistence/sqlite/conversation/_store/search.py` | 921 | `_BackfillProgress(L29-42)`, `_RankProbeIoerr(L472-479)` | `_search_slow_ms(L45)`, `_is_cjk(L116)`, `_non_operator_tokens(L120)`, `_quote_fts_tokens(L124)`, `_like_params(L131)`, `_strip_cjk_wildcards(L136)` (+32) |
| `persistence/sqlite/conversation/_store/session_list.py` | 60 | — | `project_compression_tips(L11)` |
| `persistence/sqlite/conversation/_store/sessions.py` | 1936 | — | `_delegate_from_json(L36)`, `_parse_model_config(L72)`, `_cwd_prefix_clause(L82)`, `_workspace_key_clause(L93)`, `_where_sql(L104)`, `_session_filter_where(L128)` (+68) |
| `persistence/sqlite/conversation/_store/sql_common.py` | 264 | — | `escape_like(L28)`, `_sql_ltrim_whitespace(L48)`, `_sql_trim_whitespace(L52)`, `_sql_starts_with(L56)`, `_sql_after_marker(L61)`, `_sql_preview_raw(L121)` (+9) |
| `persistence/sqlite/conversation/_store/stored_reads.py` | 362 | — | `_ids(L91)`, `display_generations(L97)`, `transcript_lineage_ids(L108)`, `transcript_cursor_state(L126)`, `transcript_display_index_complete(L141)`, `transcript_handoff_rows(L152)` (+11) |
| `persistence/sqlite/conversation/_store/telegram.py` | 67 | — | `_normalize_telegram_topic_profile_name(L12)`, `list_unlinked_telegram_sessions_for_user(L47)` |
| `persistence/sqlite/conversation/_store/terminal.py` | 71 | — | `encode_result(L23)`, `load_result(L45)`, `identity_key(L69)` |
| `persistence/sqlite/conversation/_store/timeline.py` | 170 | — | `_prompt_preview(L23)`, `_snapshot(L45)`, `_display_rows_sql(L56)`, `_register_functions(L90)`, `get_session_messages_around(L104)`, `get_session_timeline(L144)` |
| `persistence/sqlite/conversation/_store/titles.py` | 269 | — | `bot_chat_title_released(L22)`, `sanitize_title(L36)`, `_is_compression_ancestor(L50)`, `_set_session_title(L71)`, `_set_session_title_in_transaction(L83)`, `_resolve_title_conflict(L121)` (+9) |
| `persistence/sqlite/conversation/_store/todo.py` | 113 | — | `get_latest_todo_result(L14)`, `_todo_copies(L91)`, `_removed_todo_copies(L98)`, `_todo_copy_removed(L111)` |
| `persistence/sqlite/conversation/_store/transcript_repair.py` | 389 | — | `transcript_row_snapshot(L48)`, `stamp_inserted_row_snapshots(L72)`, `_active_logical_message_row(L83)`, `_active_uid_dedupe(L102)`, `_same_as_stored(L142)`, `resolve_and_repair_transcript_batch(L167)` (+3) |
| `persistence/sqlite/conversation/_store/usage.py` | 317 | — | `_token_update_sql(L14)`, `update_session_billing_route(L79)`, `update_token_counts(L101)`, `_update_token_counts_in_transaction(L129)`, `get_prompt_cache_clock(L184)`, `prompt_cache_generation(L197)` (+4) |
| `persistence/sqlite/conversation/_store/worker_lifecycle.py` | 101 | — | `insert_session_row_in_transaction(L11)` |
| `persistence/sqlite/conversation/_store/write_guards.py` | 27 | — | `_guarded_ids(L10)`, `_write_guards_reject(L16)` |
| `persistence/sqlite/conversation/lineage.py` | 205 | `SQLiteLineageRepository(L35-202)` | — |
| `persistence/sqlite/conversation/messages.py` | 809 | `SQLiteMessageRepository(L276-806)` | `_refusals(L83)`, `_visibility(L100)`, `_message_dict(L106)`, `_held_dict(L146)`, `_pruned_original(L178)`, `_transcript_row(L185)` (+6) |
| `persistence/sqlite/conversation/search.py` | 91 | `SQLiteSessionSearch(L43-88)` | `_optional_list(L25)`, `_hit(L29)` |
| `persistence/sqlite/conversation/sessions.py` | 1097 | `SQLiteSessionRepository(L333-1094)` | `_stripped(L105)`, `_json_value(L109)`, `_tool_pin(L119)`, `_ids(L124)`, `_removed(L128)`, `_listed(L133)` (+9) |
| `persistence/sqlite/conversation/usage.py` | 144 | `SQLiteUsageRepository(L56-140)` | `_apply_usage_delta(L25)`, `_delta_kwargs(L30)` |
| `persistence/sqlite/conversation/usage_analytics.py` | 329 | `_InsightQueries(L30-123)`, `SQLiteUsageAnalytics(L126-326)` | `_scoped(L24)` |
| `persistence/sqlite/gateway/_delivery_ledger.py` | 355 | `DeliveryObligationVerbs(L92-355)` | `_ensure_obligations_table(L33)`, `_prune_unlocked(L57)`, `_claimed_row(L75)`, `_expected_profile(L88)` |
| `persistence/sqlite/gateway/_hosted_rooms_common.py` | 31 | — | `fenced_update(L13)`, `table_exists(L19)`, `table_columns(L24)`, `_epoch(L28)` |
| `persistence/sqlite/gateway/_hosted_rooms_legacy_import.py` | 147 | — | `source_path(L35)`, `settled(L41)`, `_select_expressions(L50)`, `_copy_rows(L69)`, `import_legacy_rooms(L119)` |
| `persistence/sqlite/gateway/_hosted_rooms_schema.py` | 256 | — | `_remote_run_schema_current(L139)`, `_migrate_remote_run_schema(L146)`, `_migrate_legacy_columns(L195)`, `_initialize_schema(L212)`, `_schema_is_current(L229)`, `_store_ready(L241)` (+1) |
| `persistence/sqlite/gateway/_hosted_store.py` | 170 | `HostedFiles(L109-170)` | `shared_state_path(L39)`, `file_identity(L45)`, `_file_lock(L54)`, `_run_steps(L60)`, `_connect_shared(L72)`, `_open_reader(L79)` (+2) |
| `persistence/sqlite/gateway/_hosted_work.py` | 447 | — | `row_size_sql(L34)`, `usage_sql(L40)`, `initialize(L46)`, `_initialize_locked(L59)`, `scope_disposition(L121)`, `_guards(L134)` (+10) |
| `persistence/sqlite/gateway/_local_lineage.py` | 94 | — | `moved_receipts(L14)`, `release_receipts(L32)`, `hand_off_conversations(L42)`, `_receipt(L64)`, `_segment_root(L72)`, `_title_follows_head(L83)` |
| `persistence/sqlite/gateway/_routes.py` | 402 | — | `_sql_in_window(L27)`, `_sql_freshest_of(L32)`, `_sql_session_last_active(L45)`, `route_fence_key(L60)`, `route_retired_sql(L76)`, `route_retired_params(L124)` (+5) |
| `persistence/sqlite/gateway/hosted_room_attachments.py` | 957 | `SQLiteHostedRoomAttachmentRepository(L382-954)` | `_initialize(L62)`, `_blob_path(L128)`, `_write_blob(L134)`, `_open_blob(L140)`, `_read_blob(L158)`, `_read_blob_range(L170)` (+6) |
| `persistence/sqlite/gateway/hosted_room_driver.py` | 903 | `SQLiteHostedRoomDriverRepository(L367-900)` | `_task_update(L82)`, `_generation_update(L86)`, `_create_task_table(L136)`, `_initialize_schema(L154)`, `_validate_schema(L167)`, `_schema_objects_exist(L181)` (+18) |
| `persistence/sqlite/gateway/hosted_room_peers.py` | 419 | `SQLiteHostedRoomPeerRepository(L93-416)` | `_owe_revoke_locked(L50)`, `_reservation_superseded(L74)`, `_reservation_values(L80)`, `_remote_run_identity(L87)` |
| `persistence/sqlite/gateway/hosted_room_policy.py` | 564 | `SQLiteHostedRoomPolicyRepository(L389-561)` | `_initialize_schema(L97)`, `_event_from_room_row(L110)`, `_text(L117)`, `_require_room(L121)`, `_settled_message(L126)`, `_settled_source_users(L140)` (+11) |
| `persistence/sqlite/gateway/hosted_room_replicas.py` | 237 | `SQLiteHostedRoomReplicaRepository(L97-234)` | `_initialize_replica_schema(L36)`, `_replica_schema_ready(L53)`, `_append_control_event(L62)`, `_replica_row_state(L69)`, `_store_replica(L81)` |
| `persistence/sqlite/gateway/hosted_rooms.py` | 926 | `SQLiteHostedRoomRepository(L523-923)` | `_is_retired(L74)`, `_room_row(L78)`, `_require_authority(L91)`, `_reload(L96)`, `_room_from_row(L105)`, `_event_from_row(L118)` (+25) |
| `persistence/sqlite/gateway/routing.py` | 667 | `SQLiteRoutingRepository(L59-664)` | `_topic_binding_from_row(L47)` |
| `persistence/sqlite/housekeeping/_portability.py` | 591 | `SessionPortability(L438-591)` | `_export_row(L92)`, `_find_foreign_import_on_conn(L100)`, `_import_text_or_none(L114)`, `_import_int_or_none(L120)`, `_import_non_finite_path(L127)`, `_import_load_json(L145)` (+13) |
| `persistence/sqlite/housekeeping/_retirement.py` | 36 | — | `prune_retired_tombstones(L16)` |
| `persistence/sqlite/housekeeping/maintenance.py` | 574 | `SQLiteSessionMaintenance(L233-571)` | `_id_chunks(L49)`, `_placeholders(L56)`, `_escape_like(L61)`, `_like(L66)`, `_cwd_prefix_filter(L70)`, `_one(L75)` (+6) |
| `persistence/sqlite/housekeeping/profile_identity.py` | 258 | `SQLiteProfileIdentityRepository(L94-255)` | `_optional_table_columns(L25)`, `_moved_key(L43)`, `_rekey_entry(L52)`, `_rekey_session_receipts(L67)` |
| `persistence/sqlite/housekeeping/state_meta.py` | 48 | `SQLiteStateMetaRepository(L15-45)` | — |
| `persistence/sqlite/workers/_compression.py` | 483 | `_ReceiptView(L113-137)` | `_fields(L27)`, `_number(L32)`, `worker_compression_lock(L38)`, `worker_cooldown_record(L61)`, `worker_cooldown_restore(L74)`, `worker_cooldown_clear(L96)` (+23) |
| `persistence/sqlite/workers/_context.py` | 106 | — | `worker_context(L13)`, `worker_prompt(L27)`, `worker_sidecars(L38)`, `worker_tool_names(L47)`, `worker_tail_role(L75)`, `worker_row_role(L84)` (+1) |
| `persistence/sqlite/workers/_executions.py` | 75 | — | `register_worker_execution(L11)`, `adopt_worker_execution(L42)` |
| `persistence/sqlite/workers/_gateway.py` | 366 | — | `verify_claim(L29)`, `reserve_admission_worker(L47)`, `lose_admission_worker(L90)`, `reserve_child_execution(L115)`, `reserve_child(L144)`, `execution_session(L153)` (+15) |
| `persistence/sqlite/workers/_lifecycle.py` | 218 | — | `escape_like(L10)`, `worker_create(L24)`, `worker_end(L51)`, `worker_lifecycle(L61)`, `worker_title(L72)`, `worker_title_source(L87)` (+8) |
| `persistence/sqlite/workers/_receipt.py` | 203 | — | `_worker_append(L21)`, `_worker_turn(L44)`, `_worker_usage(L67)`, `_worker_finish(L119)`, `mutate_worker_execution(L125)`, `apply_worker_receipt(L151)` |
| `persistence/sqlite/workers/_runtime_workers.py` | 112 | — | `runtime_lineage(L9)`, `worker_states(L29)`, `discard_orphan_workers_on_reset(L36)`, `retire_child_executions(L53)`, `descendant_range(L62)`, `retire_stale_children(L68)` (+5) |
| `persistence/sqlite/workers/executions.py` | 432 | `SQLiteWorkerExecutionRepository(L76-429)` | `_key_set(L53)`, `_record(L59)`, `_messages(L68)`, `_annotations(L72)` |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 Single Application Door, Legacy Shim & Event-Loop Guard

#### `persistence_assembly.py` (L1–377)
- **Provider Resolution (`_KNOWN_PROVIDERS = ("sqlite",)`, `_provider_for_home`)**: Maps any resolved `ProfileScope` home directory to a `PersistenceBackend` implementation. Caches backends by resolved profile home so multiple callers inside the same process share one backend (`open_persistence`, `open_persistence_reader`).
- **Open & Admin Entry Points**:
  - `profile_scope(...)`: Builds canonical immutable `ProfileScope` containing `profile`, `profile_dir`, and canonicalized home key.
  - `open_persistence(scope)` / `open_persistence_reader(scope)`: Returns writable or read-only `PersistenceStore`. Note that `SQLiteBackend.open()` constructs `SQLiteStore` **lazily** — opening touches no file until the first repository verb acquires the `StoreHolder` from `_registry.py` (`persistence/sqlite/_backend.py` L185–349).
  - `open_store_admin(target, *, read_only=True)` and `open_profile_repair(scope, *, read_only)`: Expose `StoreAdmin` (`backup`, `doctor`, `maintenance`, `recover`, `reconcile`) and `ProfileRepairAdmin` when `capabilities.physical_admin` is true.
  - `live_stores()`, `storage_health(scope)`, `store_exists(scope)`, `close_stores_under(root)`, `close_all_stores()`: Lifecycle and health hooks used by shutdown handlers and test harness isolation.

#### `hermes_state.py` (L1–655) & `hermes_state_registry.py` (L1–37)
- **Deprecated Facade**: `SessionDB` / `AsyncSessionDB` (`_SessionDB`, `_AsyncSessionDB`) wrap `open_persistence()` / `open_persistence_reader()` and forward attribute lookups via `__getattr__`. Annotated for removal in `v0.27.0`.
- **GC Reaper Thread (`_reap_collected_stacks`)**: Tracks `SessionDB` wrappers with `weakref` so garbage-collected, unclosed DB handles still close their underlying pooled/registry references safely on a daemon reaper rather than leaking file descriptors or SQLite pins.
- **`_divert_session_transcript_jsonl` (L586–600)**: Bridges legacy callers to `session_rescue.divert_session_transcript_jsonl(..., sessions_dir=get_hermes_home() / "sessions")`.
- **`hermes_state_registry.py` (L1–37)**: Exposes `acquire()`, `release()`, and `release_or_close()` as thin compatibility wrappers for third-party plugins.

#### `hermes_state_common.py` (L1–17) & `hermes_state_loop_guard.py` (L1–143)
- `hermes_state_common.py` anchors two invariants: `TITLE_SOURCE_DERIVED = "derived"`, `TITLE_SOURCE_LLM = "llm"`, and the update downgrade guard marker `# CREATE TABLE IF NOT EXISTS session_admissions`.
- `hermes_state_loop_guard.py`: Controlled by config key `gateway.sessiondb_loop_guard` (`_MODES = ('warn', 'raise', 'record')`). Monkey-patches/wraps `StoreHolder._read_ctx` and `StoreHolder._execute_write`; if invoked synchronously from a running `asyncio` loop thread (instead of via `store.aio.*` or a worker executor), raises `LoopSessionDBCall`, logs a warning, or records diagnostics.

---

### 3.2 Core Contracts, Capabilities, Errors & Async Offload (`persistence/core/`)

- **`persistence/core/capabilities.py` (L14–31)**: `PersistenceCapabilities` defines boolean feature gates: `full_text_search`, `substring_search`, `transactional_claims`, `cross_process`, `remote`, `reopen_durability`, `authority_fences`, `durable_admissions`, `receipted_writes`, `physical_admin`.
- **`persistence/core/errors.py` (L69–398)**: Strict exception hierarchy translating backend-specific failures:
  - `PersistenceError` (base)
  - Transient errors: `TransientStoreError` -> `StoreContention` (`SQLITE_BUSY` / writer mutex timeout), `DiskFull` (`ENOSPC` / `SQLITE_FULL`)
  - Permanent / structural errors: `PermanentStoreError` -> `CorruptStoreError` -> `StoreQuarantined`, `MalformedSchema`, `SearchIndexCorrupt`
  - Generation & handle lifecycle: `StoreReplaced` (underlying DB inode or `application_id` swapped), `DeletedWalGeneration` (unlinked `-wal`/`-shm` sidecars)
  - Domain refusals: `AuthorityRefusal`, `FenceStale`, `UnknownExecution`, `ProofRejected`, `HandoffUnsettled`, `RetiredSessionError`, `NotFound` / `SessionRowMissing`, `Conflict` / `CompressionClosed`.
- **`persistence/core/aio.py` (L29–88)**: `AwaitableStore` wraps synchronous `PersistenceStore` repository methods via an executor (`asyncio.to_thread` / `SQLiteBackend._store_executor()` using `ThreadPoolExecutor(max_workers=min(32, (os.cpu_count() or 1) + 4))`). Explicitly rejects returning context managers or lazy iterators across threads so connections and transactions are never leaked or crossed between threads.

---

### 3.3 SQLite Backend, Generation Registry & Repository Wiring (`_backend.py`, `_registry.py`)

- **`persistence/sqlite/_backend.py` (L99–349)**:
  - `register_repository(attr, factory, capability_overrides)` binds each repository adapter class to `SQLiteStore`.
  - `translated()` context manager routes any `sqlite3.Error` through `_store_error()` into the canonical `PersistenceError` hierarchy (`StoreContention`, `StoreQuarantined`, `StoreReplaced`, `DiskFull`, etc.).
  - `_home_bound(path)` binds each `SQLiteBackend` to a normalized `ProfileScope`.
- **`persistence/sqlite/_registry.py` (L49–517)**:
  - Manages process-wide shared `StoreHolder` instances keyed by `(resolved_db_path, read_only)` inside `_Generation` (L68–78) entries.
  - **`_TeardownBarrier` (L49–65)** & **`_path_lifecycle_lock_locked` (L129)**: Coordinate clean closing (`close_all`, `close_all_under`, `release`) so concurrent readers/writers drain before closing, preventing half-closed handle races or premature POSIX lock drops.
  - **`borrow_live_shared_session_dbs`** & **`other_generations_for_path`**: Allow maintenance/reconciliation tools to inspect active holders without bypassing profile isolation.

---

### 3.4 Complete SQLite Schema (`_schema_ddl.py`) & Migration Ladder (`_schema.py`)

Current schema version: **`SCHEMA_VERSION = 35`** (`_schema_ddl.py` L124), FTS storage layout: **`FTS_STORAGE_VERSION = 3`**, tool truncation prefix: **`FTS_TOOL_CONTENT_PREFIX_CHARS = 8_192`**.

#### A. Complete Core Schema (`SCHEMA_SQL`, `_schema_ddl.py` L179–529)

1. **`schema_version`** (`L180–182`): `version INTEGER NOT NULL`.
2. **`system_prompts`** (`L184–187`): `hash TEXT PRIMARY KEY, prompt TEXT NOT NULL` — content-addressed prompt deduplication table.
3. **`sessions`** (`L189–259`, **66 columns**):
   - Identity & revisions: `id TEXT PRIMARY KEY`, `runtime_revision INTEGER NOT NULL DEFAULT 0`, `runtime_generation INTEGER NOT NULL DEFAULT 0`, `transcript_revision INTEGER NOT NULL DEFAULT 0`.
   - Origin & peer routing: `source TEXT NOT NULL`, `created_source TEXT`, `user_id TEXT`, `session_key TEXT`, `chat_id TEXT`, `chat_type TEXT`, `thread_id TEXT`, `display_name TEXT`, `origin_json TEXT`, `profile_name TEXT`, `transport_profile TEXT`, `project_id TEXT`.
   - Model & hierarchy: `model TEXT`, `model_config TEXT`, `system_prompt TEXT`, `system_prompt_hash TEXT REFERENCES system_prompts(hash)`, `parent_session_id TEXT REFERENCES sessions(id)`.
   - Lifecycle & workspace: `started_at REAL NOT NULL`, `ended_at REAL`, `end_reason TEXT`, `expiry_finalized INTEGER DEFAULT 0`, `cwd TEXT`, `git_branch TEXT`, `git_repo_root TEXT`, `git_metadata_generation INTEGER NOT NULL DEFAULT 0`, `rewind_count INTEGER NOT NULL DEFAULT 0`, `archived INTEGER DEFAULT 0`, `auto_archived INTEGER DEFAULT 0`, `pinned INTEGER DEFAULT 0`, `hidden INTEGER DEFAULT 0`, `last_read_at REAL`, `tool_names TEXT`, `prompt_cache_clock TEXT`.
   - Counters, tokens & billing: `message_count INTEGER DEFAULT 0`, `tool_call_count INTEGER DEFAULT 0`, `api_call_count INTEGER DEFAULT 0`, `input_tokens`, `output_tokens`, `cache_read_tokens`, `cache_write_tokens`, `reasoning_tokens` (all `INTEGER DEFAULT 0`), `billing_provider`, `billing_base_url`, `billing_mode`, `estimated_cost_usd REAL`, `actual_cost_usd REAL`, `cost_status`, `cost_source`, `pricing_version`.
   - Titles & activity: `title TEXT`, `title_source TEXT`, `last_activity_at REAL`, `last_activity_description TEXT`, `last_activity_provenance TEXT`.
   - Handoff & compression state: `handoff_state`, `handoff_platform`, `handoff_error`, `compression_failure_cooldown_until REAL`, `compression_failure_error TEXT`, `compression_fallback_streak INTEGER NOT NULL DEFAULT 0`, `compression_ineffective_count INTEGER NOT NULL DEFAULT 0`, `compression_recovery_deadline REAL`, `compression_overload_streak INTEGER NOT NULL DEFAULT 0`.
4. **`messages`** (`L261–292`, **30 columns**):
   - `id INTEGER PRIMARY KEY AUTOINCREMENT`, `session_id TEXT NOT NULL REFERENCES sessions(id)`, `role TEXT NOT NULL`, `content TEXT`, `tool_call_id TEXT`, `tool_calls TEXT`, `tool_name TEXT`, `effect_disposition TEXT`, `timestamp REAL NOT NULL`, `token_count INTEGER`, `finish_reason TEXT`, `reasoning TEXT`, `reasoning_content TEXT`, `reasoning_details TEXT`, `codex_reasoning_items TEXT`, `codex_message_items TEXT`, `platform_message_id TEXT`, `observed INTEGER DEFAULT 0`, `_compressed_summary INTEGER NOT NULL DEFAULT 0`, `active INTEGER NOT NULL DEFAULT 1`, `compacted INTEGER NOT NULL DEFAULT 0`, `api_content TEXT`, `display_kind TEXT`, `display_metadata TEXT`, `display_identity BLOB`, `display_order INTEGER`, `message_uid TEXT`, `absorbed_message_uids TEXT`, `tool_call_uids TEXT`, `tool_call_uid TEXT`.
5. **`session_model_usage`** (`L294–314`): PK `(session_id, model, billing_provider, billing_base_url, billing_mode, task)`, `ON DELETE CASCADE` on `session_id`, tracks per-route/per-task `api_call_count`, 5 token counters, `estimated_cost_usd`, `actual_cost_usd`, `cost_status`, `cost_source`, `first_seen`, `last_seen`.
6. **`runtime_epoch`** (`L316–320`): Singleton (`CHECK (singleton = 1)`), `epoch INTEGER NOT NULL CHECK (epoch > 0)`, `instance_id TEXT NOT NULL`.
7. **`session_admissions`** (`L321–337`): `seq INTEGER PRIMARY KEY AUTOINCREMENT`, `admission_id UNIQUE`, `(principal_id, target_session_id, request_id)` UNIQUE, `target_session_id REFERENCES sessions(id) ON DELETE RESTRICT`, `lineage_json`, `payload_json`, `payload_digest`, `intent IN ('queue','steer','redirect')`, `status IN ('queued','started','unknown','terminal')`, `outcome`, `owner_epoch`, `generation` (enforced non-NULL when `status = 'started'`).
8. **`worker_executions`** (`L348–357`): `execution_id TEXT PRIMARY KEY`, `session_id REFERENCES sessions(id) ON DELETE RESTRICT`, `kind IN ('cron','child','compute','kanban')`, `owner_epoch`, `generation`, `status IN ('registered','running','unknown','terminal')`, `adoption_digest`, `last_sequence >= 0`.
9. **`worker_receipts`** (`L362–368`): Composite PK `(execution_id, sequence)`, FK `ON DELETE RESTRICT` to `worker_executions`, `payload_digest`, `result_json`.
10. **`state_meta`** (`L370–373`): `key TEXT PRIMARY KEY, value TEXT` — durable KV store for FTS rebuild cursors, `fts_stale`, `sessions_list_revision`, loop/heartbeat/goal metadata, local-policy receipts (`gateway.local_policy.v1:*`), retirement fences, etc.
11. **`gateway_routing`** (`L375–381`): PK `(scope, session_key)`, `entry_json TEXT NOT NULL`, `updated_at REAL NOT NULL`.
12. **`gateway_hygiene_state`** (`L383–386`): `session_key TEXT PRIMARY KEY, failure_streak INTEGER NOT NULL DEFAULT 0`.
13. **`conversation_generations`** (`L410–415`): PK `(source, session_key)`, `generation INTEGER NOT NULL DEFAULT 0` — **deliberately NEVER garbage-collected** (even when all session rows are deleted) to prevent prompt-cache affinity ABA reuse.
14. **`gateway_heartbeats`** (`L425–432`): `backend_id TEXT PRIMARY KEY`, `pid`, `started_at`, `last_heartbeat`, `profile`, `host`.
15. **`compression_locks`** (`L434–439`): `session_id TEXT PRIMARY KEY, holder, acquired_at, expires_at`.
16. **`session_turn_leases`** (`L441–446`): `conversation_id TEXT PRIMARY KEY, holder, acquired_at, expires_at`.
17. **`async_delegations`** (`L448–478`): `delegation_id TEXT PRIMARY KEY`, `origin_session`, `origin_ui_session_id`, `parent_session_id`, `state`, `dispatched_at`, `completed_at`, `updated_at`, `event_json`, `result_json`, `delivery_state DEFAULT 'pending'`, `delivery_attempts DEFAULT 0`, `delivered_at`, `owner_pid`, `owner_started_at`, `task_json`, `owner_execution_id`, `delivery_claim`, `delivery_claimed_at`, `origin_session_id DEFAULT ''`.
18. **`resumable_subagents`** (`L482–493`): `subagent_id TEXT PRIMARY KEY`, `state`, `pinned DEFAULT 0`, `stop_cause`, `owner_pid`, `owner_started_at`, `record_json`, `created_at`, `updated_at`, `expires_at`.

*(Plus lazy/addon tables outside `SCHEMA_SQL`: `delivery_obligations` in `persistence/sqlite/gateway/_delivery_ledger.py` L35–50, Telegram topic tables in `routing.py`, and hosted-room tables in `_hosted_rooms_schema.py`.)*

#### B. Indexes, Triggers & FTS5 Architecture (`_schema_ddl.py` L495–947)
- **Indexes in `SCHEMA_SQL` & `DEFERRED_INDEX_SQL`**:
  - `idx_sessions_source`, `idx_sessions_source_id`, `idx_sessions_parent`, `idx_sessions_started`, `idx_sessions_session_key`, `idx_sessions_gateway_peer`, `idx_sessions_handoff_state`, `idx_sessions_system_prompt_hash`, `idx_sessions_tool_names`, `idx_sessions_effective_activity` (`COALESCE(last_activity_at, started_at) DESC, started_at DESC`), partial `idx_sessions_local_created_started` (`WHERE source = 'local'`), partial `idx_sessions_project_id`, partial `idx_sessions_model_config_key_live` (`json_extract(... '$.cron_inbox') IS NOT NULL AND COALESCE(end_reason, '') != 'compression'`).
  - `idx_messages_session`, `idx_messages_session_id`, partial `idx_messages_assistant_calls_by_session` (`WHERE role = 'assistant' AND tool_calls IS NOT NULL`), `idx_messages_session_active`, partial `idx_messages_display_page`, partial `idx_messages_display_backfill`, partial `idx_messages_display_identity`, partial `idx_messages_active_null` (`WHERE active IS NULL`), partial `idx_messages_session_uid` (`WHERE active = 1`).
  - Partial `idx_session_admissions_cron_request` (`WHERE principal_id = 'cron'`), `session_admissions_pending`, `idx_worker_executions_session_status`, expression/partial indexes on `state_meta` (`idx_state_meta_local_lineage`, `idx_state_meta_local_policy_target`) so lookups never deserialize large `gateway.local_policy.v1:*` JSON blobs.
- **Database Triggers (`L541–680`)**:
  - `sessions_list_revision_{insert,delete,update}` increment `state_meta['sessions_list_revision']` whenever session projection fields change.
  - `sessions_runtime_ledger_delete_guard` (`BEFORE DELETE ON sessions`) raises an explicit downgrade-protection error if an older binary tries to delete a session still referenced by `session_admissions` or `worker_executions` (`ON DELETE RESTRICT`).
  - `messages_transcript_revision_update` & `messages_display_revision_update` bump `sessions.transcript_revision` on content or display metadata updates.
  - `messages_message_uid_insert` mints `lower(hex(randomblob(16)))` if legacy writers bind `message_uid = NULL`.
  - `messages_display_order_insert`, `messages_display_visibility_update`, `messages_display_identity_update`, `messages_display_identity_delete` keep `display_order` synchronized across merged/grouped `display_identity` BLOB clusters.
- **External-Content FTS5 Split (`FTS_SQL` L752–833 & `FTS_TRIGRAM_SQL` L877–939)**:
  - **Base Word Index (`messages_fts`)**: `USING fts5(content, tool_name, tool_calls, content='messages_fts_src', content_rowid='id')`. The view `messages_fts_src` truncates `role = 'tool'` `content` via `substr(COALESCE(content, ''), 1, 8192)` while triggers (`messages_fts_insert`, `messages_fts_delete`, `messages_fts_update` over `OF content, tool_name, tool_calls, role`) emit exact matching expressions so FTS5 `'integrity-check'` and `'delete'` never hit checksum mismatch.
  - **Trigram Substring Index (`messages_fts_trigram`)**: `USING fts5(content, tool_name, content='messages_fts_trigram_src', content_rowid='id', tokenize='trigram')`. Excludes `role = 'tool'`, `tool_calls`, `source IN ('cron', 'subagent')`, and delegate children (`$._delegate_from IS NOT NULL` in `sessions.model_config`).
  - **Background Rebuild Windowing**: Triggers inspect `state_meta['fts_rebuild_high_water']` ($H$) and `state_meta['fts_rebuild_progress']` ($P$). A row is maintained in FTS **iff** `id <= P OR id > H`.
  - **Legacy Pre-v23 Support**: Older DBs stay on inline-content `LEGACY_FTS_SQL` / `LEGACY_FTS_TRIGRAM_SQL` until the user opts into `hermes db optimize` (`_FtsStorageOptimizer` in `_maintenance.py`).

#### C. Initialization & Migration Ladder (`_schema.py` L1–1990)
- **`_init_schema` & `_reconcile_columns`**:
  - Parses declared `CREATE TABLE` definitions using `_parse_schema_columns` (with `<home>/cache/schema_columns.json` fast-path cache), executes `SCHEMA_SQL`, runs `ALTER TABLE ... ADD COLUMN` via `add_column_if_missing` for any missing columns on legacy tables, repairs legacy primary keys (`_heal_gateway_routing_pk`, `_heal_session_model_usage_pk`), heals delegate markers (`_heal_reset_rows_carrying_a_delegate_marker`), then applies `DEFERRED_INDEX_SQL`.
  - Runs `_run_data_migrations` sequentially across historical versions (v16 system prompt normalization, v18, v20, v22, v23 opt-in FTS split, v25, v29/v30 trigram exclusions, v33, v34, v35) plus incremental `message_uid` backfill (`_advance_message_uid_backfill`), advancing `schema_version` to `35`.
  - Calls `_init_fts`: detects whether DB is fresh vs. legacy inline vs. `fts_stale == '1'`, drops orphaned shadow tables (`_drop_orphan_fts_shadow_tables`), heals missing triggers, and provides `_enter_fts_fail_open`, `_recover_stale_fts`, `retry_deferred_fts_recovery` (exponential `60s -> 3600s` backoff recorded in `fts_rebuild_deferral`), and `_try_incremental_merge_fts`.

---

### 3.5 WAL Policy, Pragmas, Locking, Read Pool & Generation Safety (`sqlite_support.py`, `_holder.py`, `_state/*`)

#### `sqlite_support.py` (L1–1073)
- **WAL Fallback & Filesystem Safety (`apply_wal_with_fallback`, `WalUnsupportedError`)**:
  - Cross-VM mounts (`_CROSS_VM_FSTYPES`: `virtiofs`, `9p*`) **refuse** WAL because mmap shared-memory (`-shm`) is non-coherent across hypervisor boundaries.
  - Network filesystems (`_NETWORK_FS_FSTYPES`: `nfs*`, `cifs`, `smb*`, `sshfs`) default **new** stores to `journal_mode=DELETE`.
  - **SQLite WAL-Reset Bug Gate (`is_sqlite_wal_reset_vulnerable`)**: Protects against the upstream SQLite WAL-reset corruption bug (`3.7.0 <= ver < 3.51.3`, except patched `3.50.7+` and `3.44.6+`). Vulnerable SQLite versions keep `DELETE` unless the DB on disk is already in WAL mode; **never** live-downgrades an existing WAL DB to `DELETE` (`_set_journal_mode_no_wait` runs with `PRAGMA busy_timeout=0` to avoid hanging).
- **Durability & Size Pragmas (`apply_database_pragmas`, `open_db`)**:
  - `PRAGMA journal_size_limit = 67108864` (`_WAL_SIZE_LIMIT_BYTES = 64 MiB`).
  - macOS (`sys.platform == "darwin"`): Sets `PRAGMA checkpoint_fullfsync = 1` and `PRAGMA synchronous = FULL` to enforce `F_FULLFSYNC` hardware barriers.
  - Standard pragmas: `PRAGMA foreign_keys = ON`, `cache_size`, `mmap_size`, `temp_store`, `wal_autocheckpoint`, `busy_timeout`.
  - Permissions & preflight: `secure_db_files` (`0600` on DB + sidecars), `preflight_db_writability`, `is_zeroed_sqlite_file` (detects 0-byte or all-null-header files).

#### `StoreHolder` (`persistence/sqlite/_holder.py` L233–1659) & `_state/` Helpers
1. **Connection Architecture**:
   - **Writer Connection (`_open_writer`)**: Single dedicated `sqlite3.Connection` per `StoreHolder` opened with `timeout=1.0`, `isolation_level=None` (explicit manual transaction control), `row_factory=sqlite3.Row`, guarded by `self._lock`. Calls `_ensure_test_isolation()` (refusing accidental writes to live `~/.hermes/state.db` under `pytest` via `_state/guard.py`).
   - **Read Pool (`_open_read_only`, `_read_ctx`, `_state/readpool.py`)**: Uses read-only URI (`?mode=ro`), `_READ_BUSY_TIMEOUT_S = 5.0`, `check_same_thread=False`, `isolation_level=None`. Bounded by `_PathReadBudget` (`_READ_POOL_MAX = 8` per path, `_READ_POOL_PROCESS_MAX = 24` process-wide, checking `/proc/self/fd` vs `RLIMIT_NOFILE` to keep `_FD_HEADROOM_RESERVE = 64`). Retries transient `SQLITE_IOERR` up to 3 times (`0.05s` delay). Also offers `transcript_read_snapshot` for consistent multi-query reads.
2. **Two-Tier Write Contention & Backoff (`_execute_write`, `_state/write.py`)**:
   - **Tier 1 (`writer_mutex_until`)**: Acquires Python thread lock `self._lock` up to deadline; timeout raises `WriterMutexTimeout` (classified as `StoreContention` / `SQLITE_BUSY`) while logging active holder stack info.
   - **Tier 2 (`BEGIN IMMEDIATE`)**: Inside `_lock`, executes `BEGIN IMMEDIATE` with outer jittered retry (`20–150ms` sleep during first 2 seconds, `250–1000ms` thereafter):
     - `_WRITE_PATIENCE_S = 20.0` (standard writes)
     - `_TRANSCRIPT_WRITE_PATIENCE_S = 60.0` (transcript inserts/updates)
     - `_ACTIVITY_WRITE_PATIENCE_S = 0.5` (best-effort activity stamps)
     - `_COMPRESSION_BUSY_WAIT_S = 5.0` (compression coordination)
3. **POSIX OFD Lock Guard & Diagnostics (`_state/lockguard.py`, `_state/lockowners.py`)**:
   - On Linux, `F_OFD_SETLK` holds open-file-description locks over `state.db` (`0x40000002..+510`) and `state.db-shm` (byte 128 DMS) so an unrelated in-process `close()` on another fd for the same inode never silently drops SQLite's advisory POSIX byte-range locks.
   - When contention hits, `lockowners.py` parses `/proc/locks` to log exact PIDs holding WAL write (byte `120`), checkpoint (`121`), recover (`122`), or read slots (`123–127`).
4. **Periodic Maintenance (`maintain_after_commit`)**:
   - Checkpoints WAL (`PASSIVE`) every **`_CHECKPOINT_EVERY_N_WRITES = 50`** commits and invokes incremental FTS5 merge every **`_FTS_MERGE_EVERY_N_WRITES = 1000`** writes.
5. **Generation & Replacement Guards (`_state/dbfile.py`, `_holder.py`)**:
   - `_ensure_db_file_generation` & `_halt_if_db_generation_changed`: Track `(st_dev, st_ino)` and SQLite `application_id` header. External replacement raises `StoreReplaced`.
   - If `-wal` or `-shm` sidecar inodes are unlinked while a holder is active, `RetiredGenerationCaptureError` / `DeletedWalGeneration` triggers raw `pread` salvage of the unlinked WAL inode frames into `<home>/.retired-wal-<ts>-<pid>/` before failing.
6. **Close-Time Checkpoint Suppression & Corrupt Quarantine (`_halt_db_corrupt`, `_disable_close_time_checkpoint`)**:
   - On bare corruption (`_state/health.py` `is_structural_corruption_error`), latches process-wide `storage_state = 'corrupt'`, marks the holder quarantined, suppresses SQLite's close-time WAL checkpoint (`SQLITE_DBCONFIG_NO_CKPT_ON_CLOSE` on Python 3.12+; C-extension `Py_IncRef` pin on `<3.12` leaving the connection safely uncheckpointed) so a corrupt WAL never overwrites valid DB pages.
7. **Coalescing Async Token Accounting Queue (`_holder.py`, `sqlite/conversation/usage.py`)**:
   - Token/cost deltas enqueue onto `_token_queue` and coalesce per session (`_coalesce_token_deltas`) before applying via `update_token_counts`; `flush_token_counts()` / `flush_for_read()` drain pending deltas before `usage_totals` or `recent_route` reads.

---

### 3.6 Transcript Append, CAS Repair, Compression Lineage, Rewind & Search (`sqlite/conversation/`)

#### A. Message Write Guards, Batching & CAS Repair (`_store/messages.py`, `_store/transcript_repair.py`, `messages.py`)
- **Write Guards (`_check_transcript_write_guards`)**: Before inserting messages into `session_id`, checks whether the session is closed by compression (`CompressionClosed` -> triggers tip adoption retry at caller), retired/deleted, or leased by another execution (`AuthorityRefusal` / `SessionRowMissing`).
- **Batch Append & Deduplication (`append_message`, `append_messages_batch`, `_execute_transcript_write`, `_insert_message_rows`)**:
  - Stamps every outgoing `NewMessage` with a deterministic/UUID `message_uid`, content-addressed `display_identity` BLOB, and `display_order`.
  - Computes 16-byte `blake2b` CAS digests (`transcript_row_snapshot`) for in-place modifications (`replace_messages`, `prune_rewrite.py`) so concurrent rewrites (`HeldRowRewrittenError`) are detected without silent data loss.
  - `_active_uid_dedupe` and `resolve_and_repair_transcript_batch` collapse accidental duplicate `message_uid` deliveries on retry while preserving tool-call pairing and `api_content` vs. display content boundaries (`_encode_content` / `_decode_content`).
- **FTS Corruption Retry inside Transcript Writes**: If `INSERT`/`UPDATE` onto `messages` fails inside an FTS5 trigger (`SQLITE_CORRUPT_VTAB = 267` or `fts5:`/`messages_fts*`), `_enter_fts_fail_open()` atomically deletes/drops all 6 FTS triggers, sets `state_meta['fts_stale'] = '1'`, commits, and immediately retries the canonical `messages` write.

#### B. Session Lifecycle, Compression Lineage, Rewind & Resume (`_store/compression.py`, `_store/sessions.py`, `_store/rewind.py`, `lineage.py`)
- **Compression Chain Walk (`_walk_compression_chain`, `_CHAIN_STEP_SQL`)**: Traverses `parent_session_id` edges recursively (root-to-tip or tip-to-root) across `end_reason = 'compression'` boundaries.
- **Child Publication (`publish_compression_child`, `_publish_child_session_row`)**: Atomically ends the parent with `end_reason = 'compression'`, increments compression counters, creates the child session row pointing `parent_session_id = parent`, seeds carried tail rows + `_compressed_summary = 1` summary row (preserving `display_order` continuity via `_restore_display_index` and `lineage.py` / `SQLiteLineageRepository`).
- **Orphan & Explicit-Close Recovery**: `find_live_compression_child`, `reopen_orphaned_compression_session`, `finalize_orphaned_compression_sessions`, and `reopen_if_explicitly_closed` recover interrupted mid-compression sessions on startup or turn resume.
- **Resume & Export Pagination (`get_resume_conversations`, `get_messages_as_conversation`, `storage_limits.py`)**: Enforces `_MAX_SAFE_MESSAGES = 20_000` (`SessionResumeTooLargeError`, `SessionExportTooLargeError`) and respects `RowVisibility` (`live`, `compacted`, `all`).
- **User-Turn Rewind (`rewind_user_turn`, `plan_user_turn_rewind`)**: Computes a `RewindPlan` anchored on a user message index, optionally marks refused/discarded turns inactive (`active = 0`) while retaining display markers (`retain_refused_turn_for_display`), increments `sessions.rewind_count`, and bumps `transcript_revision`.

#### C. Full-Text, Trigram & Fallback Search (`_store/search.py`, `sqlite/conversation/search.py`)
- **Query Routing & Sanitization (`search_messages`, `_sanitize_fts5_query`, `_trigram_route_ok`)**:
  - Sanitizes special characters/operators (`_quote_fts_tokens`) to prevent FTS5 syntax errors.
  - Detects CJK characters (`_is_cjk`): routes interactive non-tool CJK substring queries to `messages_fts_trigram`, while explicit `tool` or `cron`/`subagent` CJK searches route directly to escaped `LIKE` (`_search_cjk`) because trigram intentionally excludes them.
  - When zero hits occur on strict AND queries, offers `_or_relaxed_query` relaxation.
  - When `fts_stale == '1'`, gracefully degrades to `_search_messages_stale` (`LIKE` scan); if a background rebuild is in `(P, H]` progress, `_search_unindexed_gap` combines FTS results over indexed IDs with `LIKE` over the unbackfilled `(P, H]` gap.
  - On search-time FTS5 rank corruption (`_RankProbeIoerr`, `_attribute_ranked_corruption`), `_detach_fts_for_search` safely marks FTS stale rather than crashing user search.

---

### 3.7 Authority, Admissions, Worker Executions, Coordination & Gateway Routing

- **Runtime Epoch & Fencing (`authority/runtime.py`, `sqlite/authority/_runtime*.py`)**: Single-row `runtime_epoch` issues monotonically increasing `owner_epoch` values on startup; writes verify `(owner_epoch, generation)` fences (`FenceStale` on stale actors) and persist idempotent mutation receipts in `state_meta` so retried branch/reset/model-pick mutations replay or short-circuit cleanly.
- **Durable Input Admissions (`authority/admissions.py`, `sqlite/authority/_admission_store.py`)**: `session_admissions` queues inbound user inputs with `intent IN ('queue','steer','redirect')` and unique `(principal_id, target_session_id, request_id)` idempotency keys, transitioning `queued -> started -> terminal | unknown`. `ON DELETE RESTRICT` prevents deleting a session while ledger rows exist.
- **Worker Executions & Receipts (`workers/executions.py`, `sqlite/workers/{executions,_receipt}.py`)**: `worker_executions` + `worker_receipts` sequence-fence `cron`, `child`, `compute`, and `kanban` workers with `last_sequence` + `payload_digest` proof verification (`ProofRejected`).
- **Leases, Delivery Obligations & Subagents (`sqlite/authority/{coordination,subagents}.py`, `sqlite/gateway/_delivery_ledger.py`)**:
  - `SQLiteCoordinationRepository` manages TTL + dead-PID-reclaimable leases in `compression_locks` and `session_turn_leases` (refresh checks `holder` alone so slow live workers aren't split-brained), plus durable outbound message retry in `delivery_obligations` (`OBLIGATION_RETENTION_SECONDS`, `OBLIGATION_MAX_ROWS`, flood backoff markers `OBLIGATION_FLOOD_MARKER` / `OBLIGATION_RECONNECTED_MARKER`).
  - `SubagentLedgerVerbs` persists `resumable_subagents` (and coordinates `async_delegations`), honoring `pinned = 1` worktrees across startup orphan sweeps.
- **Gateway Routing & Telegram DM Topics (`sqlite/gateway/{routing,_routes}.py`, `sqlite/gateway/hosted_*.py`)**: `gateway_routing` persists `session_key -> session_id` entries respecting retirement fences (`ROUTE_RETIRED_SQL`) and Telegram topic bindings (`TopicBinding`), while `hosted_rooms*` manages multi-user hosted bot rooms, content-deduplicated attachments, fenced room drivers, and replica logs.

---

### 3.8 Offline Atomic Recovery, Quarantine, Maintenance & JSONL Fallback

1. **Pre-Flight Repair & Doctor (`_state/repair.py`, `admin/_doctor.py`)**:
   - Acquires a non-blocking OS lock (`msvcrt` on Windows / `fcntl` on POSIX) before attempting offline inspection. Runs bounded `PRAGMA quick_check` / header magic probes (`header_probes_under`), verifies WAL coherence, and refuses links/symlinks (`refuse_planted_state_db_link`).
2. **Non-Destructive Offline Recovery (`admin/_recovery.py`, L1–1272)**:
   - Never mutates source DB in place until a complete replacement candidate passes integrity verification on the same filesystem (`_same_filesystem`) and swaps atomically.
   - Performs `_RowidRangeSalvage` across damaged B-tree pages (isolating corrupt rowid ranges so readable sessions/messages are salvaged without failing the entire table).
3. **Last-Resort `.recover` Schema Inference (`admin/_lost_and_found.py`, L1–888)**:
   - Invokes external `sqlite3` CLI `.recover` when `sqlite_schema` itself is unreadable; matches recovered `lost_and_found` column signatures against `LayoutEvidence` derived from `admin/_schema_history.py` (`reachable_physical_layouts`) to reconstruct rows into a clean `SCHEMA_SQL` database.
4. **Backup & Restore (`admin/_backup.py`, L1–767)**:
   - Uses stepped `sqlite3.Connection.backup()` with deadline monitoring (`_SQLiteBackupTimeout`) and emergency snapshot staging (`state.db.pre-update-emergency-<stamp>-<pid>.partial` -> `PRAGMA quick_check` -> `os.replace(..., .bak)`, retaining latest 2).
   - `restore_from()` validates source integrity, acquires `exclusive_maintenance`, enforces monotonic `runtime_epoch` floor (`restore_epoch_floor`), and swaps via `_restore_db_pages`.
5. **Maintenance, Retention & Pruning (`admin/_maintenance.py`, `housekeeping/maintenance.py`, `session_retention.py`)**:
   - `SQLiteSessionMaintenance` prunes aged sessions (`prune_sessions`, `prune_empty_ghost_sessions`, `prune_stale_open_empty_sessions`) honoring active write guards and `retire_prunable`, then `session_retention.py` cleans orphaned media/spillover files and runs `VACUUM` only when freelist ratio `>= AUTO_VACUUM_MIN_FREELIST_RATIO (0.25)`.
   - `SessionPortability` (`housekeeping/_portability.py`) implements validated batch export/import (`import_sessions`, rejecting previously deleted tombstoned IDs) and foreign history adoption (`import_foreign_history`).
6. **JSONL & `pending_messages/` Fail-Safe Divert (`session_rescue.py`, `agent/session_persistence.py`, `gateway/{session_transcript,shutdown_flush}.py`)**:
   - When `StoreReplaced` or `StoreQuarantined` rejects transcript writes in `agent/session_persistence.py` (L469–479) or `gateway/session_transcript.py` (L202–227), uncommitted rows (stripped of internal CAS `REPAIR_BOOKKEEPING_FIELDS`) are appended atomically via `divert_session_transcript_jsonl()` to `<profile_dir>/sessions/<session_id>.jsonl`.
   - Meanwhile `gateway/shutdown_flush.py` spools overflowed or shutdown `_pending_messages` and evicted retry queue items as `0600` JSON payloads under `<hermes_home>/pending_messages/pending-<uuid>.json`, replaying them through `messages.append` on the next clean startup (`recover_pending_to_db`) and renaming rejected payloads to `.bad`.

---

## 4. Internal Dependencies & Data Flow

```mermaid
flowchart TD
    Callers["Agent / Gateway / CLI / Dashboard HTTP / Cron"]
    LoopGuard["hermes_state_loop_guard.py\n(async loop violation detector)"]
    Facade["hermes_state.py (deprecated v0.27.0)\n+ persistence_assembly.py (single door)"]
    Store["PersistenceStore + AwaitableStore (.aio)\n22 Repository Protocols + Capabilities"]
    SQLiteRepo["SQLite Repositories\n(conversation, authority, gateway, workers, housekeeping)"]
    StoreLayer["_store/* Domain Functions\n(messages, sessions, search, compression, transcript_repair)"]
    Holder["StoreHolder (_holder.py)\nWriter Lock + BEGIN IMMEDIATE + Read Pool + Token Queue"]
    Support["sqlite_support.py + _schema.py\nPRAGMAs, WAL Gate, Migrations v1..35, FTS5"]
    SQLiteDB[("state.db + -wal + -shm\n(Profile-Isolated Home)")]
    Recovery["Admin / Recovery / Rescue\n_recovery.py, _lost_and_found.py, session_rescue.py, shutdown_flush.py"]
    JSONL[("sessions/<id>.jsonl\n+ pending_messages/*.json")]

    Callers -->|"sync / await store.aio.*"| Facade
    Facade --> Store
    Store --> SQLiteRepo
    SQLiteRepo --> StoreLayer
    StoreLayer --> Holder
    LoopGuard -.->|"wraps _read_ctx / _execute_write"| Holder
    Holder --> Support
    Support --> SQLiteDB
    Holder -->|"FTS_CORRUPT -> fail-open (fts_stale=1)"| Support
    Holder -->|"SQLITE_CORRUPT / StoreReplaced / StoreQuarantined"| Recovery
    Recovery -->|"append-only transcript + atomic spool"| JSONL
```

### Key Callback, Locking & Error Boundaries
- **Thread-Pool Boundary (`AwaitableStore`)**: Async callers (`gateway`, `agent`) invoke `await store.aio.<repo>.<method>(...)`; work runs on `_store_executor()`, which enters `SQLiteStore` -> `StoreHolder` completely outside the event loop. `StoreHolder._lock` enforces intra-process single-writer serialization before SQLite even sees `BEGIN IMMEDIATE`.
- **Write-Guard & Compression Boundary**: `messages.py` / `transcript_repair.py` never silently append to a session whose `end_reason == 'compression'` or whose `target_session_id` was removed. Instead they raise `CompressionClosed` or `SessionRowMissing`; `agent/session_persistence.py` (L431–485) catches `SessionRowMissing` (once per `adoption_budget`) to recreate the deleted session row and replay memory, or catches `CompressionClosed` to adopt the live compression tip child once, falling back to `divert_session_transcript_jsonl` only on unrecoverable `StoreQuarantined` / `StoreReplaced`.
- **Token Accounting Boundary**: Token/cost mutations push `UsageDelta` records into `StoreHolder._token_queue` and wake the background applier (`_apply_token_delta` -> `update_token_counts`). Every read on `usage` calls `flush_for_read()` first so totals reflect already-dispatched turns.
- **Profile Isolation Invariant**: Every repository call binds to `store.scope.profile_dir`; `gateway_routing`, `state_meta` receipts, and `sessions.profile_name` carry explicit namespace checks so gateway/subagent/cron actors never cross-contaminate another profile's `state.db`.

---

## 5. Serverless Android Port Blueprint (Pure Kotlin + Android)

In `hermes-android`, the Python multi-process CLI + Gateway daemon collapses into a **100% serverless, single-process Android application** backed by `:hermes-core` (pure Kotlin JVM 17 library) and `:app` (`minSdk = 26`, `targetSdk = 36`, `WorkManager`, Android WebView). Already, `:hermes-core` establishes the narrow-waist contracts in [`PersistenceAndExport.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/persistence/PersistenceAndExport.kt) (`SessionStore`, `CronJobStore`, `InMemorySessionStore`, `TrajectoryExporter`) and profile isolation in [`HermesScope.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/android-harness/hermes-core/src/main/kotlin/com/hermes/android/core/scope/HermesScope.kt) (`ProfileScope` with `profileDir/state.db`, `checkpoints/`, `exports/`, `logs/`), while OpenDuet's `:app` proves the on-device Android SQLite pattern in [`OpenDuetDatabase.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/OpenDuetDatabase.kt).

### 5.1 Architectural Translation Matrix (Python -> Pure Kotlin/Android)

| Hermes Python Concept | Android Serverless Kotlin Replacement | Implementation Notes |
|---|---|---|
| `persistence_assembly.py` + `ProfileScope` | `ProfileStoreRegistry` + existing `HermesScope.ProfileScope` | Hold a `ConcurrentHashMap<File, AndroidSqliteSessionStore>` keyed by `scope.dbFile.canonicalFile`. Never expose raw `SQLiteDatabase` outside `:app` storage adapter. |
| `StoreHolder._lock` + `OFD locks` + `/proc/locks` | Single-process `kotlinx.coroutines.sync.Mutex` (write) + WAL concurrent readers on `Dispatchers.IO` (or `synchronized(lock)` matching `OpenDuetDatabase`) | Android apps run inside one Linux UID/process (unless dedicated `:remote` services are added; avoid multi-process DB access altogether). Eliminates POSIX OFD locks, `/proc/locks`, and PID heartbeat tables. |
| `sqlite_support.py` WAL & PRAGMAs | `SQLiteOpenHelper.onConfigure(db)`: `db.enableWriteAheadLogging()`, `db.setForeignKeyConstraintsEnabled(true)`, `PRAGMA journal_size_limit = 67108864`, `PRAGMA synchronous = NORMAL` (or `FULL` during schema migration) | Android SQLite ships built into framework / `androidx.sqlite:sqlite-bundled` (if newer FTS5/JSON1 consistency across OEM API 26–36 is required). Bundled SQLite (e.g., Requery/SQLite-bundled) avoids vendor-specific SQLite 3.19–3.32 FTS5 & `json_extract` discrepancies on API 26+. |
| `SCHEMA_SQL` (18 core tables) | Modularize into `sessions`, `messages`, `system_prompts`, `session_model_usage`, `state_meta`, `compression_locks` (in-memory/DB mutex), `cron_jobs` + `cron_runs`, `checkpoints`, `todos`, `audit_events` | Drop hosted multi-user room tables (`hosted_rooms*`), multi-backend `gateway_heartbeats`, and Telegram topic bindings unless local connectors are enabled. Keep `conversation_generations` monotonic per `session_key` and `sessions.parent_session_id` + `messages.message_uid` / `active` / `compacted` / `_compressed_summary` for compaction parity. |
| `messages_fts` + `messages_fts_trigram` + fail-open | `CREATE VIRTUAL TABLE messages_fts USING fts5(...)` (requires bundled SQLite on API < 28, or FTS4 fallback on stock `android.database.sqlite` with `state_meta['fts_stale']` fail-open flag) | Wrap `messages_fts` updates in `try/catch (SQLiteException)`; on `SQLITE_CORRUPT_VTAB` or missing FTS5 module on old OEM ROMs, drop triggers, set `fts_stale=1`, and degrade cleanly to parameterized `LIKE` / normalized trigram Kotlin fallback without dropping messages. |
| `gateway/shutdown_flush.py` + `session_rescue.py` | Atomic write-ahead JSONL file under `File(scope.rootDir, "sessions/$sessionId.jsonl")` + `File(scope.rootDir, "pending_messages/")` | In `Application.onTrimMemory` / `ProcessLifecycleOwner` `ON_STOP` / uncaught DB exception handlers, append unpersisted messages to `$sessionId.jsonl` using `AtomicFile` (`androidx.core.util.AtomicFile`) and replay via `WorkManager` one-time expedited job (`RoutineWorker`-style worker) on next healthy open. |
| `admin/_recovery.py` + `_backup.py` | Pure Kotlin `SqliteRecoveryManager`: `PRAGMA quick_check` on open, `VACUUM INTO` hot backups into `scope.rootDir/backups/`, rowid-range SQL salvage copy on `SQLiteDatabaseCorruptException` | No external `sqlite3` CLI binary exists reliably across unrooted Android devices; perform chunked `SELECT ... WHERE id BETWEEN ? AND ?` cursor salvage inside Kotlin into a fresh `state.db.staged` and swap with `renameTo` after `quick_check == "ok"`. |

### 5.2 Extending `:hermes-core` (`PersistenceAndExport.kt`) & Integrating OpenDuet Patterns

1. **Expanding `SessionStore` in `:hermes-core` (`PersistenceAndExport.kt` L26–46)**:
   - Currently `SessionStore` covers CRUD for sessions, messages, search, todos, checkpoints, and `StoreStats`, plus `CronJobStore`. To achieve full Hermes parity in `:hermes-core`, add sub-interfaces (mirrored cleanly on `HermesSessionStore` with a `StoreCapabilities` data class):
     - `LineageRepository`: `publishCompressionChild(parentId, childSession, summaryMessage, carriedTailIds)`, `getCompressionChain(sessionId)`, `getCompressionTip(sessionId)` so `ContextCompressor.kt` persists lossless parent/child compaction chains identically to `_store/compression.py`.
     - `UsageRepository`: Async coalesced `Channel<UsageDelta>` coroutine actor flushing token counts (`input`, `output`, `cacheRead`, `cacheWrite`, `reasoning`) and cost estimates to `sessions` and `session_model_usage`.
     - `ExecutionLedger`: Durable `RoutineWorker` / `WorkManager` execution receipts (`worker_executions`, `worker_receipts`) preventing duplicate cron/subagent tool side effects when Android kills and restarts a background `CoroutineWorker`.
2. **Audit & Workspace Persistence with `SandboxExecutor` ([`SandboxExecutor.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/SandboxExecutor.kt))**:
   - OpenDuet's `SandboxExecutor` enforces path containment inside `filesDir/workspace` and logs actions via `db.addAuditEvent(...)` (L81, L95). In the Hermes Android harness, bind `SandboxExecutor`'s root strictly to `scope.workspaceDir` per `ProfileScope`, and persist command execution records (`exitCode`, bounded head+tail output, `durationMs`, touched paths) directly as `MessageRole.TOOL` rows + structured `display_metadata` JSON and `audit_events` rows inside `AndroidSqliteSessionStore` rather than a global singleton DB.
3. **Browser & Offscreen Session Durability with `BrowserAgent` & OpenMinis Patterns ([`BrowserAgent.kt`](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/android-app/app/src/main/java/com/openduet/app/engine/BrowserAgent.kt))**:
   - OpenDuet's `BrowserAgent` integrates Kimi WebBridge DOM helpers (`__odDeepWalk`, `trusted_click`), OpenMinis `HeadlessRenderHost.kt`-style off-screen `VirtualDisplay` + `ImageReader` + `Presentation` rendering, and persistent cookies (`CookieManager.flush()`).
   - For serverless Hermes on Android:
     - Store per-session tab URLs, DOM element ref snapshots, and captured screenshot file paths (saved under `scope.checkpointsDir/browser/<sessionId>/`) inside `state_meta` / message `display_metadata`, referencing relative artifact paths so `SessionRetention` pruning cleans up screenshots when `deleteSession(sessionId)` runs.
     - Use the same fail-open JSONL backup + `SandboxExecutor` workspace isolation for downloaded files (`scope.workspaceDir/downloads/`) so browser agent artifacts, checkpoints, and LLM transcripts remain recoverable and profile-scoped without any cloud backend.
