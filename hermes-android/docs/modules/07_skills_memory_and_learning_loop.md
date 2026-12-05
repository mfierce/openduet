# Subsystem 07: Skills, Memory, and the Cross-Session Learning Loop

**Source tree:** `hermes-agent-src/` (`skills/`, `agent/`, `tools/`, `hermes_cli/`, `website/docs/developer-guide/`)  
**Target:** Authoritative architectural manual & serverless Android/Kotlin harness blueprint

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Hermes Agent separates persistent cross-session state into two complementary memory planes and a three-stage background learning loop, all connected through a narrow waist (`AIAgent`, `TurnContext`, `MemoryManager`, and `tools/registry.py`) that isolates storage, security, and concurrency from the inference loop:

1. **Declarative Memory (`MEMORY.md` & `USER.md`) — Always-On Frozen Snapshot:**
   - Implemented by `MemoryStore` (`tools/memory_tool_store.py`) and exposed via the single `memory` tool (`tools/memory_tool.py`).
   - Holds bounded, `§`-delimited (`"\n§\n"`) entries in two profile-scoped Markdown files under `$HERMES_HOME/memories/`: `MEMORY.md` (default `2,200` chars — agent environment/tool notes) and `USER.md` (default `1,375` chars — user identity/preferences).
   - **Narrow-waist invariant:** `MemoryStore.load_from_disk()` freezes `_system_prompt_snapshot` at agent initialization (and refreshes it only on context compression via `invalidate_system_prompt()`). Mid-session `memory` writes hit disk atomically under a file lock, never mutating the live system prompt, preserving upstream LLM prefix caches.

2. **External Pluggable Memory (`MemoryProvider` + `MemoryManager`) — Sidecar Recall & Sync:**
   - Implemented by `MemoryProvider` (`agent/memory_provider.py`) and `MemoryManager` (`agent/memory_manager.py`).
   - Built-in memory is always first; at most **one** external memory provider plugin may be active (`memory.provider`).
   - External recall enters via `prefetch_all()` into `<memory-context>` fences (`agent/memory_context.py`) appended to the **user message's `api_content` sidecar** (`agent/turn_context.py`), keeping the system prompt invariant across turns while replaying exact bytes on subsequent turns.

3. **Procedural Memory (`skills/` & `optional-skills/`) — Progressive Disclosure & Mutation:**
   - Skills live as directory packages (`<root>/[category/]<skill>/SKILL.md` + optional `references/`, `templates/`, `scripts/`, `assets/`) across four precedence tiers (`TIER_PROJECT > TIER_LOCAL > TIER_CREATE_DIR > TIER_EXTERNAL`).
   - **Progressive Disclosure:**
     1. **Index (`<available_skills>` or `skills_list`):** Compact `name: description` rows (default `60` chars via `SKILL_PROMPT_DESC_LIMIT`, configurable via `skills.index_desc_limit`).
     2. **Activation (`skill_view(name)` or `/skill-name`):** Full `SKILL.md` body + template substitution (`${HERMES_SKILL_DIR}`, `${HERMES_SESSION_ID}`) + optional inline shell expansion + readiness/secret check + `linked_files` manifest.
     3. **Execution / Depth (`skill_view(name, file_path=...)` / `terminal`):** On-demand loading of `references/`, `templates/`, `assets/`, and running bundled `scripts/`.
   - **Mid-Session Index Delta (`agent/skills_index_delta.py`):** If skills are created/installed/deleted mid-session, `stage_skills_index_note()` computes the diff against the frozen `<available_skills>` block and injects a one-shot note behind the cached prefix via the user-message channel rather than rebuilding the system prompt.

4. **The Cross-Session Learning Loop (`background_review.py` + `curator.py`):**
   - **Per-Turn / Periodic Review Fork (`agent/background_review.py`):** Driven by `memory.nudge_interval` (default `10` user turns) and `skills.creation_nudge_interval` (default `10` tool-calling iterations), `turn_finalizer.py` spawns a detached, persistence-disabled `AIAgent` fork (`build_cache_parity_fork`). When running on the same model, the fork inherits the parent's exact `_cached_system_prompt`, `tools[]`, `reasoning_config`, `session_start`, and cache scope key so request #1 is a warm KV-cache read; tool execution is restricted at dispatch time via `set_thread_tool_whitelist()`.
   - **Inactivity-Triggered Skill Curator (`agent/curator.py` + `agent/curator_backup.py` + `tools/skill_usage.py`):** Tracks telemetry in `$HERMES_HOME/skills/.usage.json`, transitions unused `created_by: "agent"` skills (`active` → `stale` after 14d → `archived` in `.archive/` after 30d), and optionally runs an `auxiliary.curator` LLM umbrella-consolidation fork after taking a `tar.gz` + `cron-jobs.json` backup snapshot.

---

## 2. Complete Module Coverage Table

| File | LOC | Role in Subsystem | Key Classes / Functions (Observed Lines) |
|---|---:|---|---|
| `skills/AGENTS.md` | 81 | Authoring standards & curator invariants | Two surfaces (`skills/` vs `optional-skills/`), 8 hardline authoring rules (`L24-L62`), Curator invariants (`L64-L81`) |
| `website/docs/developer-guide/creating-skills.md` | 438 | Developer guide for `SKILL.md` & blueprints | Frontmatter schema (`L44-L99`), conditional activation (`L113-L136`), env/config/credential files (`L137-L265`), template vars & inline shell (`L284-L324`), blueprints & `/suggestions` (`L344-L399`), trust levels (`L418-L438`) |
| `website/docs/developer-guide/memory-provider-plugin.md` | 630 | Developer guide for memory provider plugins | Discovery precedence (`L15-L51`), `MemoryProvider` ABC (`L87-L249`), pre-compress checkpoint v2 (`L250-L359`), threading & `HERMES_HOME` isolation (`L488-L630`) |
| `tools/memory_tool.py` | 479 | `memory` tool entry, validation, gating, schema | `get_memory_dir` (`L38-L40`), `load_on_disk_store` (`L47-L61`), `_pin_matched_entries` (`L64-L81`), `_gate_or_stage` (`L84-L102`), `_background_delete_gate` (`L179-L219`), `memory_tool` (`L222-L238`), `_memory_tool` (`L250-L289`), `apply_memory_pending` (`L353-L370`), `MEMORY_SCHEMA` (`L373-L438`), `_build_memory_schema_overrides` (`L450-L463`) |
| `tools/memory_tool_store.py` | 746 | Bounded `MEMORY.md`/`USER.md` file store | `ENTRY_DELIMITER` (`L26`), `_scan_memory_content` (`L29-L32`), `_normalize_for_match` (`L80-L85`), `_find_unique_match` (`L98-L109`), `_patch_entry` (`L147-L158`), `MemoryStore` (`L177-L746`), `load_from_disk` (`L223-L258`), `_file_lock` (`L262-L301`), `_mutate` (`L353-L401`), `add`/`replace`/`patch`/`remove` (`L403-L474`), `apply_batch`/`_batch` (`L568-L653`), `format_for_system_prompt` (`L655-L658`) |
| `agent/memory_provider.py` | 267 | `MemoryProvider` ABC & context-thread helpers | `ctx_bound` (`L21-L26`), `spawn_context_thread` (`L29-L33`), `PRE_COMPRESS_CHECKPOINT_API_VERSION` (`L37`), `CORE_MEMORY_PROVIDER_SENTINELS` (`L44`), `RecallStatus` (`L52-L60`), `is_trivial_prompt` (`L75-L81`), `MemoryProvider` (`L84-L267`) |
| `agent/memory_manager.py` | 990 | Fan-out manager, circuit breaker, egress scrub | `_redact_for_provider` (`L101-L137`), `_StuckCallGate` (`L172-L223`), `MemoryManager` (`L226-L990`), `add_provider` (`L310-L368`), `prefetch_all`/`_prefetch_provider` (`L387-L450`), `sync_all` (`L486-L519`), `_submit_background` (`L521-L558`), `handle_tool_call` (`L636-L658`), `commit_session_boundary_async` (`L686-L717`), `on_pre_compress` (`L746-L791`), `notify_memory_tool_write` (`L836-L885`), `claim_teardown`/`shutdown_all` (`L896-L962`), `initialize_all` (`L977-L990`) |
| `agent/memory_manager_tools.py` | 106 | External memory provider tool injection gate | `normalize_tool_schema` (`L12-L24`), `memory_provider_tools_enabled` (`L27-L44`), `memory_provider_tools_exposed` (`L51-L60`), `inject_memory_provider_tools` (`L63-L106`) |
| `agent/memory_caller_scope.py` | 213 | Multiplexed profile isolation & single-instance claim | `bound_scope` (`L68-L71`), `caller_scope` (`L74-L103`), `claim_instance` (`L126-L171`), `serves_caller` (`L174-L196`), `in_owner_home` (`L199-L213`) |
| `agent/memory_context.py` | 186 | `<memory-context>` fencing & stream scrubber | `fence_recalled_context` (`L17-L28`), `StreamingContextScrubber` (`L31-L116`), `_drop_repeated_recall_lines` (`L124-L167`), `build_memory_context_block` (`L170-L186`) |
| `tools/skills_tool.py` | 852 | Progressive disclosure (`skills_list` & `skill_view`) | `_SKILLS_CACHE` (`L38-L46`), `_dir_tree_signature` (`L49-L74`), `root_signature_memo` (`L91-L103`), `skill_lookup_path_error` (`L149-L160`), `_skill_catalog` (`L274-L319`), `skills_list` (`L350-L377`), `_resolve_plugin_skill` (`L392-L442`), `locate_skill` (`L599-L651`), `skill_view` (`L679-L781`), `_skill_view_with_bump` (`L824-L847`) |
| `tools/skills_tool_setup.py` | 151 | Skill readiness, secret capture, env passthrough | `SkillReadinessStatus` (`L19-L22`), `_get_required_environment_variables` (`L46-L80`), `_capture_required_environment_variables` (`L87-L118`), `_is_env_var_persisted` (`L128-L142`) |
| `tools/skills_tool_plugin.py` | 174 | Plugin skill serving & safe file serving | `_INJECTION_PATTERNS` (`L17-L20`), `_serve_skill_file` (`L68-L102`), `_serve_plugin_skill` (`L123-L162`), `_plugin_skill_linked_files` (`L165-L174`) |
| `tools/skills_tool_dedup.py` | 88 | Repeat `skill_view` SHA-256 deduplication | `_skill_view_tracker` (`L17-L19`), `dedup_skill_view` (`L32-L56`), `release_replaced_skill_view` (`L59-L72`), `reset_skill_view_dedup` (`L82-L88`) |
| `tools/skill_manager_tool.py` | 960 | `skill_manage` create/edit/patch/delete/files | `_security_scan_skill` (`L60-L79`), `_skill_mutation_lock`/`_skill_mutation_locks` (`L91-L103`), `_validate_frontmatter` (`L144-L168`), `_find_skill` (`L251-L304`), `_guarded_write` (`L406-L431`), `_create_skill`/`_edit_skill`/`_patch_skill`/`_delete_skill`/`_write_file`/`_remove_file` (`L471-L665`), `apply_skill_pending` (`L719-L730`), `_record_success` (`L754-L788`), `skill_manage` (`L791-L840`), `SKILL_MANAGE_SCHEMA` (`L890-L947`) |
| `tools/skill_manager_guards.py` | 288 | Read-before-write, lock, pin, & provenance guards | `_BackgroundReviewReadMarks` (`L37-L75`), `_validate_delete_target` (`L107-L132`), `_pinned_guard` (`L145-L163`), `_background_review_delete_guard` (`L166-L210`), `_background_review_read_before_write_guard` (`L213-L223`), `_locked_guard` (`L226-L254`), `_curator_consolidation_delete_guard` (`L268-L288`) |
| `tools/skill_manager_batch.py` | 308 | Atomic multi-op `skill_manage` batch execution | `_validate_batch_ops` (`L86-L134`), `_snapshot_skills` (`L137-L155`), `_restore_snapshot` (`L158-L196`), `_rollback` (`L199-L213`), `_skill_manage_batch` (`L219-L308`) |
| `tools/skill_manager_scan.py` | 108 | Diff-based security scan for background writes | `_finding_keys` (`L28-L45`), `_scan_scope` (`L67-L80`), `_scan_baseline` (`L83-L96`), `_introduced_findings` (`L100-L108`) |
| `tools/skill_provenance.py` | 44 | Write-origin & attendedness `ContextVar`s | `BACKGROUND_REVIEW` (`L9`), `set_current_write_origin`/`is_background_review` (`L12-L26`), `is_unattended_review` (`L43-L44`) |
| `tools/skill_usage.py` | 787 | `.usage.json` telemetry, provenance, & `.archive/` | `skill_file_lock` (`L70-L92`), `list_agent_created_skill_names` (`L232-L237`), `is_curation_eligible` (`L278-L287`), `adopt_skill` (`L321-L344`), `bump_view`/`bump_use`/`bump_patch`/`record_created` (`L502-L543`), `set_state`/`set_pinned`/`set_locked` (`L559-L594`), `archive_skill`/`restore_skill` (`L649-L703`), `curated_report`/`usage_report` (`L727-L787`) |
| `tools/skill_lock.py` | 469 | Enforcement of `hermes curator lock` across tools | `_guard_state` (`L77-L85`), `is_locked_skill` (`L88-L98`), `path_refusal` (`L148-L160`) |
| `tools/skill_ledger.py` | 633 | Content-addressed JSONL mutation audit ledger | `TRANSIENT_DIRS` (`L46-L51`), `derive_actor` (`L68-L77`), `_store_blob`/`read_blob` (`L137-L155`), `snapshot_paths` (`L158-L173`) |
| `tools/skill_linter.py` | 227 | Advisory authoring-standards linter | `_SHELL_UTIL_TO_TOOL` (`L33-L36`), `_BODY_SOFT_BUDGET_CHARS = 24_000` (`L67`), `LintFinding` (`L74-L79`) |
| `tools/skills_guard.py` | 1084 | Regex static scanner & trust-level install policy | `SCANNER_VERSION = "skills-guard-v16"` (`L26`), `TRUSTED_REPOS` (`L29-L33`), `INSTALL_POLICY` (`L35-L42`), `ScanResult` (`L59-L67`) |
| `agent/skill_utils.py` | 920 | Shared lightweight skill discovery & precedence | `EXCLUDED_SKILL_DIRS` (`L28-L32`), `parse_frontmatter` (`L71-L91`), `TIER_PROJECT..TIER_EXTERNAL` (`L405`), `pick_skill_candidate`/`resolve_skill_catalog` (`L452-L508`), `is_quarantined_project_skill` (`L635-L658`), `clip_skill_description` (`L873-L882`) |
| `agent/skill_commands.py` | 934 | `/skill-name`, stacked skills, `auto_load`, reload | `append_user_instruction` (`L86-L99`), `_build_skill_message` (`L268-L318`), `scan_skill_commands` (`L419-L459`), `published_scopes_signature` (`L488-L517`), `reload_skills` (`L689-L725`), `split_stacked_skill_commands` (`L768-L786`), `build_auto_load_prompt` (`L904-L934`) |
| `agent/skill_preprocessing.py` | 159 | `${HERMES_*}` tokens & trust-scoped `!`cmd`` | `substitute_template_vars` (`L36-L44`), `run_inline_shell` (`L47-L89`), `_is_community_hub_skill` (`L102-L142`), `preprocess_skill_content` (`L145-L159`) |
| `agent/skills_index_delta.py` | 138 | Mid-session `<available_skills>` diff note | `index_entries` (`L44-L55`), `_render`/`_parse` (`L58-L86`), `_announced` (`L89-L99`), `stage_skills_index_note` (`L102-L138`) |
| `agent/prompt_cache_boundary.py` | 58 | Builder-declared stable prefix breakpoints | `register_stable_prefix` (`L26-L36`), `find_stable_prefix` (`L39-L58`) |
| `agent/prompt_builder.py` | 1807 | Prompt blocks, skills index cache, snapshot JSON | `build_memory_guidance` (`L195-L233`), `SKILLS_GUIDANCE` (`L261`), `clear_skills_system_prompt_cache` (`L1101-L1109`), `build_skills_system_prompt` (`L1246-L1279`), `_render_skills_index` (`L1309-L1373`) |
| `agent/system_prompt.py` | 917 | Three-tier (`stable`/`context`/`volatile`) prompt assembly | `_skills_prompt` (`L316-L329`), `_auto_load_parts` (`L332-L356`), `_memory_parts` (`L548-L573`), `build_system_prompt_parts` (`L772-L835`), `invalidate_system_prompt` (`L850-L868`) |
| `agent/background_review.py` | 1499 | Cache-parity review fork & action summarization | `_BackgroundReviewRun` (`L66-L99`), `cancel_background_review_for_live_turn` (`L195-L243`), `_digest_history` (`L408-L438`), `_MEMORY_REVIEW_PROMPT`/`_SKILL_REVIEW_PROMPT`/`_COMBINED_REVIEW_PROMPT` (`L467-L655`), `build_cache_parity_fork` (`L1067-L1157`), `_review_tool_whitelist` (`L1212-L1252`), `_run_review_fork` (`L1286-L1347`), `spawn_background_review_thread` (`L1460-L1488`) |
| `agent/review_signals.py` | 64 | Read-only cadence signals for `post_llm_call` | `ReviewSignals` (`L22-L30`), `skill_review_due` (`L33-L40`), `background_review_enabled` (`L43-L50`), `build_review_signals` (`L53-L64`) |
| `agent/review_idle_queue.py` | 233 | Local `llama-server` idle-gated review deferral | `defer_mode` (`L31-L34`), `review_targets_managed_local` (`L45-L59`), `ReviewIdleQueue` (`L74-L200+`) |
| `agent/curator.py` | 1220 | Inactivity transitions & LLM umbrella consolidation | `should_run_now` (`L170-L180`), `apply_automatic_transitions` (`L210-L264`), `CURATOR_REVIEW_PROMPT` (`L293-L471`), `_diff_and_classify` (`L639-L649`), `run_curator_review` (`L932-L1019`), `_run_llm_review` (`L1104-L1180`), `maybe_run_curator` (`L1206-L1220`) |
| `agent/curator_backup.py` | 528 | Pre-run `tar.gz` + `cron-jobs.json` snapshot & rollback | `_EXCLUDE_TOP_LEVEL` (`L42`), `_sync_snapshot` (`L157-L180`), `snapshot_skills` (`L183-L223`), `_restore_cron_skill_links` (`L295-L357`), `rollback` (`L437-L517`) |
| `agent/idle_schedule.py` | 162 | Shared interval deferral & cross-process run claim | `interval_due` (`L32-L51`), `_owner_alive` (`L88-L103`), `_abandoned` (`L106-L112`) |
| `hermes_cli/curator.py` | 769 | CLI surface (`hermes curator <subcommand>`) | `_print_unmanaged_summary` (`L57-L73`), `_print_curator_config` (`L76-L80+`) |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 Skill Authoring Standards & `SKILL.md` Package Format
*Sources: `skills/AGENTS.md` (`L1-L81`), `website/docs/developer-guide/creating-skills.md` (`L1-L438`), `skills/research/arxiv/SKILL.md`, `skills/productivity/google-workspace/SKILL.md`, `skills/web/blocked-page-recovery/SKILL.md`.*

1. **Two Built-in Surfaces (`skills/AGENTS.md:L6-L14`):**
   - `skills/` ships built-in, loadable by default, organized by category (`skills/research/arxiv/`, `skills/productivity/google-workspace/`, `skills/web/blocked-page-recovery/`).
   - `optional-skills/` ships heavier/niche skills inactive until installed via `hermes skills install official/<category>/<skill>` (`tools/skills_hub_official.py::OptionalSkillSource`).
2. **YAML Frontmatter Contract (`skills/AGENTS.md:L16-L23`, `creating-skills.md:L44-L99`):**
   - Standard fields: `name`, `description`, `version`, `author`, `license`, `platforms` (`[macos]`, `[linux, macos]`, `[windows]`), `deps` (pm tool packages ensured at `skill_view` load time in `tools/skills_tool.py:L743-L762`), `required_environment_variables` (`name`, `prompt`, `help`, `required_for`, `optional`), `required_credential_files` (`path` relative to `$HERMES_HOME`, `description`), `environments` (`kanban`, `docker`, `s6`), `requires_apps`.
   - Namespaced under `metadata.hermes`: `tags`, `category`, `related_skills`, `requires_toolsets`, `requires_tools`, `fallback_for_toolsets`, `fallback_for_tools`, `session_platforms`, `config` (`key`, `description`, `default`, `prompt`), and `blueprint` (`schedule`, `deliver`, `prompt`, `no_agent`).
   - Top-level `tags:` / `category:` are accepted and mirrored alongside `metadata.hermes.*` (`skills/AGENTS.md:L21-L22`, `tools/skills_tool.py:L724-L727`).
3. **Hardline Authoring Standards (`skills/AGENTS.md:L24-L58`, checked by `tools/skill_linter.py`):**
   - `description` ≤ `60` chars, one sentence ending with a period, no marketing words (`_MARKETING_WORDS` in `tools/skill_linter.py:L37-L39`), no repeating skill/category names.
   - Prose names native Hermes tools in backticks (`terminal`, `web_extract`, `read_file`, `patch`, `search_files`, `vision_analyze`, `browser_exec`, `delegate_task`) rather than raw shell utilities (`_SHELL_UTIL_TO_TOOL`, `tools/skill_linter.py:L33-L36`).
   - `platforms:` audited against POSIX-only primitives (`_POSIX_PRIMITIVES`, `tools/skill_linter.py:L42-L50`).
   - Modern section order (`~100–200` lines): `# <Skill> Skill`, 2–3 sentence intro, `## When to Use`, `## Prerequisites`, `## How to Run`, `## Quick Reference`, `## Procedure`, `## Pitfalls`, `## Verification`. Complex logic belongs in `scripts/`, `references/`, `templates/`, or `assets/` rather than inlined parsers.
4. **Blueprints & Suggested Cron Jobs (`creating-skills.md:L344-L399`):**
   - Any skill with `metadata.hermes.blueprint` flows through the standard skills pipeline; installing it adds a pending suggestion to `/suggestions` (never auto-scheduling) alongside `catalog`, `usage` (from background review), and `integration` proposals. Accepting calls `cron.jobs.create_job`.

---

### 3.2 Bounded Curated Memory (`tools/memory_tool.py` & `tools/memory_tool_store.py`)

1. **Storage Layout & Delimiter (`tools/memory_tool.py:L38-L40`, `tools/memory_tool_store.py:L23-L26`):**
   - `get_memory_dir()` resolves `get_hermes_home() / "memories"` per call (supporting `HERMES_HOME` `ContextVar` switches).
   - Two files: `MEMORY.md` (default limit `2200` chars) and `USER.md` (default limit `1375` chars).
   - Entries are separated by `ENTRY_DELIMITER = "\n§\n"` (`L26`). Character count is measured over `ENTRY_DELIMITER.join(entries)` (`L314-L315`), making budgets model-independent.

2. **Frozen Prompt Snapshot & Threat Sanitization (`tools/memory_tool_store.py:L223-L258`, `L655-L681`):**
   - `MemoryStore.load_from_disk()` checks `host_feature_enabled("builtin_memory")`, reads both files with `utf-8-sig` (stripping Windows Notepad BOMs so `U+FEFF` never corrupts matching, `L690-L697`), deduplicates preserving order (`dict.fromkeys`), warns if already over char limit (never truncating user data, `L254-L257`), and populates `self._system_prompt_snapshot[target]`.
   - Each entry in the snapshot passes `_sanitize()`: `scan_for_threats(entry, scope="strict")` replaces poisoned entries in the **snapshot only** with `[BLOCKED: <filename> entry contained threat pattern(s): ...]` (`L233-L241`) while keeping raw text in `memory_entries`/`user_entries` so the user can inspect and delete them.
   - `format_for_system_prompt(target)` (`L655-L658`) returns the frozen snapshot — never the live mutable list — preserving the prompt prefix cache across mid-session writes.

3. **Concurrency, Drift Protection, & Atomic Mutation (`tools/memory_tool_store.py:L260-L401`):**
   - `_file_lock(path)` (`L262-L301`) locks `<path>.lock` (`0o600`, `O_NOFOLLOW`, `fchmod` before lock) via `fcntl.flock(..., LOCK_EX)` on Unix or `msvcrt.locking` on Windows.
   - Inside `_mutate(target, mutate, skip_drift=False)` (`L353-L401`):
     1. Re-reads raw file under lock via `_read_raw_checked(path)` (`L684-L699`). Uses strict UTF-8 decoding (`errors` not `"replace"`): if the file exists but cannot be read/decoded (`read_ok=False`), aborts with `_read_failed_error` (`L65-L71`) so an unreadable file is never wiped as empty.
     2. Checks `_has_oversized_entry(target, raw)` (`L722-L729`): an entry larger than the whole store's `char_limit` indicates external free-form text without `§` delimiters. Unless `skip_drift=True` (used by append-only `add` and read-only `resolve_*`), writes that add or modify entries refuse with `_drift_error()` (`L51-L62`) after saving an exclusive `.bak.<ts>[.<n>]` snapshot (`_drift_backup`, `L731-L746`). Deletions of oversized entries are permitted only after the `.bak` snapshot succeeds (`L390-L395`).
     3. Writes via `atomic_write_text(path, ENTRY_DELIMITER.join(entries), tmp_prefix=".mem_")` (`L713-L720`).

4. **Tolerant Substring Matching, Patching, & Atomic Batches (`tools/memory_tool_store.py:L80-L169`, `L403-L653`):**
   - `_find_unique_match(entries, old_text)` (`L98-L109`): whole-entry exact equality wins first; otherwise `_substring_matches()` (`L88-L95`) tries byte-exact substring, then `_normalize_for_match()` (folding curly quotes/backticks to `'`, Unicode dashes to `-`, literal `\n` and whitespace runs to single spaces, requiring at least one alphanumeric char). Multiple distinct matches fail with `"ambiguous"`. Zero matches compute word-overlap Jaccard-like scores (`>= 0.3`, top 3) into `closest_entries` (`_no_match_error`, `L112-L126`).
   - `patch` (`L435-L468`) calls `_patch_entry()` (`L147-L158`), verifying the `old_text` span appears at most once (`_span_occurrences` counts overlapping spans), is non-noop, and passes `_scan_memory_content` (`scope="strict"`). `replace` is removed from the advertised `MEMORY_SCHEMA` (`tools/memory_tool.py:L165-L170`, `L261`, `L280`), though kept in `_STORE_ACTIONS` for replaying legacy staged writes.
   - `apply_batch(target, operations)` (`L568-L653`): scans every `add`/`replace` first, applies all ops in memory against `working = list(entries)`, refuses to empty a non-empty store unless `len(ops) == 1 and ops[0].action == "remove"` (`L612-L623`, `#103419`), checks `len(ENTRY_DELIMITER.join(working)) > limit` **only on the final state** (`L624-L635`) when the batch grows, and returns `replaced_entries`, `patched_entries`, `patched_entries_after`, `removed_entries` keyed by 1-based op index (`L640-L652`).
   - **Consolidation Failure Cap (`L186`, `L202-L221`, `L668`):** `_MAX_CONSOLIDATION_FAILURES_PER_TURN = 3` (reset at turn start via `reset_consolidation_failures()`, and reset on any successful write in `_success_response`). Exceeding 3 failures returns `{"success": False, "done": True, "error": ...}` (`failure_class="retry_cap"`) so retry loops cannot starve the user's reply.

5. **Approval Gates, Pinning, & Unattended Background Delete Gate (`tools/memory_tool.py:L64-L220`, `L353-L370`):**
   - `_gate_or_stage()` (`L84-L102`) consults `approval.write_approval.evaluate_gate(wa.MEMORY)`. Before staging a `patch`/`remove`/`replace`/batch, `_pin_matched_entries()` (`L64-L81`) resolves under lock and attaches `matched_entry` to each op; at `/memory approve` replay (`apply_memory_pending`, `L353-L370`), `_locate()` requires exact equality with `matched_entry` (`_pinned_index`, `L161-L163`), failing with `"stale_entry"` if the entry changed since review.
   - `_background_delete_gate()` (`L179-L219`): when `is_unattended_review()` is `True`, `add` proceeds immediately, whereas any `patch`/`remove`/`replace` (standalone or inside `operations[]`) is **never applied unattended** — it pins `matched_entry` and stages a proposal via `wa.stage_write(...)` returning `proposal_staged: True` (surfaced to the user via `/memory pending`). If staging fails, it fails closed to a plain denial.

---

### 3.3 Pluggable External Memory & Provider Isolation (`agent/memory_provider.py`, `agent/memory_manager.py`, `agent/memory_caller_scope.py`, `agent/memory_context.py`)

1. **`MemoryProvider` ABC (`agent/memory_provider.py:L84-L267`):**
   - Core methods: `name`, `is_available()` (no network calls), `initialize(session_id, **kwargs)` (receives `hermes_home`, `platform`, `agent_context` in `{"primary", "subagent", "cron", "flush"}`, `resumed`, `message_count`, `cwd`, gateway IDs), `get_tool_schemas()`, `handle_tool_call(tool_name, args, **kwargs)`, `shutdown()`.
   - Turn/lifecycle hooks: `system_prompt_block()`, `prefetch()`, `queue_prefetch()`, `recall_status() -> RecallStatus(provider_label, count, glyph="🧠")`, `sync_turn()`, `on_turn_start()`, `on_session_end()`, `on_session_switch()`, `on_pre_compress()`, `on_delegation()`, `on_memory_write()`.
   - Trivial prompt short-circuit (`L66-L81`): `is_trivial_prompt()` skips recall on empty input, `/` commands, or bare acknowledgements (`TRIVIAL_PROMPT_RE`: `yes`, `ok`, `thanks`, `hi`, `continue`, `lgtm`, etc.).

2. **`MemoryManager` Fan-Out & Safety Architecture (`agent/memory_manager.py:L1-L990`):**
   - **Single External Provider Rule (`L310-L368`):** Built-in provider is always allowed; registering a second non-`"builtin"` provider logs a warning and returns. Reserved `_HERMES_CORE_TOOLS` cannot be shadowed (`L354-L359`). Schemas are normalized via `normalize_tool_schema()` (`agent/memory_manager_tools.py:L12-L24`), and injection into `agent.tools` is gated by `memory_provider_tools_exposed()` (`L51-L60`) so `_memory_parts` in `system_prompt.py:L561-L572` never advertises disabled provider tools.
   - **Egress Secret Scrubbing (`L90-L170`):** `_redact_for_provider(*values, urls=True)` walks strings/dicts/lists/tuples (skipping `data:` URLs) through `redact_for_egress()`, records any `_TOKEN_RE` tokens masked anywhere in the hand-off into `learned`, and masks those tokens across the entire payload (so a secret stripped from a tool result is also stripped if repeated in assistant prose). Tool calls pass `urls=False` so pre-signed URLs remain actionable. `_without_provider_invisible_display_data()` (`L140-L162`) strips withheld prompts, `display_text`, and `plugin_card` metadata.
   - **Process-Wide Circuit Breaker `_StuckCallGate` (`L172-L223`, `L236-L237`):** Keyed by `(hermes_home_key, provider.name)` so one profile's wedged backend never silences another profile's.
     - Prefetch timeout: `_EXTERNAL_PREFETCH_TIMEOUT_S = 8.0` (`L43`). Background stall deadline: `_BACKGROUND_CALL_STALL_S = 30.0` (`L47`).
     - Gate trips when `_MAX_STUCK_CALLS = 4` calls started after `last_ok` exceed their deadline (`L196-L199`). While closed, admits 1 half-open probe every `_PROBE_INTERVAL_S = 60.0` (`L204-L206`), capped at `_MAX_INFLIGHT_CALLS = 16` total threads (`L197`).
   - **Serialized Background Worker & Bounded Shutdown (`L253-L257`, `L521-L558`, `L928-L962`):** Lazy single-worker `DaemonThreadPoolExecutor(max_workers=1, thread_name_prefix="mem-sync")` serializes turn `sync_turn` + `queue_prefetch` and guarantees `commit_session_boundary_async()` (`L686-L717`) runs `on_session_end()` strictly before `on_session_switch()`. `shutdown_all()` drains futures for up to `_SYNC_DRAIN_TIMEOUT_S = 5.0` (`L42`, `L946`), explicitly cancelling and accounting `abandoned_writes` / `abandoned_prefetches`.
   - **Fork Suppression (`L288-L293`):** When `agent_context == "subagent"`, `_fork_turn_hooks_suppressed()` suppresses `prefetch_all`, `queue_prefetch_all`, `sync_all`, `on_turn_start`, `on_session_end`, and `on_delegation`, keeping only `initialize`, `on_session_switch`, and `on_pre_compress` active (for checkpointing).
   - **Pre-Compress Checkpoint v2 Contract (`L37`, `L733-L791`, `memory-provider-plugin.md:L250-L359`):** Providers setting `pre_compress_checkpoint_api_version = 2` receive normalized direct-evidence `evidence_messages` (filtering out tool results, system messages, `tool_calls` payloads, and `_compressed_summary` rows). Under `compression.checkpoint_required: true`, any failure or absence of a v2 checkpoint raises and aborts compaction (`BLOCKED_MISSING_PREREQUISITE`).
   - **Built-in Write Mirroring (`L802-L885`):** `notify_memory_tool_write()` mirrors only committed, non-staged built-in memory ops (`_MIRRORED_MEMORY_ACTIONS = {"add", "replace", "patch", "remove"}`), translating `patch` into `replace` with `content = patched_entry_after` and attaching `metadata["previous_content"]` from the locked store result.

3. **Multiplexed Profile Isolation (`agent/memory_caller_scope.py:L1-L213`, `agent/memory_provider.py:L21-L33`):**
   - `ctx_bound()` and `spawn_context_thread()` copy `contextvars` so background threads retain `HERMES_HOME` and secret scopes.
   - `claim_instance()` (`L126-L171`) uses `weakref` tracking keyed by `id(provider)` to reject sharing one provider instance across two profile homes (`SHARED_INSTANCE_REFUSAL = "memory_provider_instance_shared"`).
   - `caller_scope()` (`L74-L103`) verifies every tool call and lifecycle hook originates from the profile bound at `initialize_all()`, refusing unresolved callers on multiplexed processes (`CALLER_PROFILE_REFUSAL = "memory_caller_profile_unresolved"`).

4. **Memory Context Fencing (`agent/memory_context.py:L1-L186`):**
   - `build_memory_context_block()` (`L170-L186`) sanitizes pre-existing tags, deduplicates repeated single-line bullets per section (`_drop_repeated_recall_lines`, `L124-L167`), and wraps the recall in `<memory-context>...</memory-context>`.
   - `StreamingContextScrubber` (`L31-L116`) strips `<memory-context>` blocks across streaming deltas (holding back partial tag suffixes between chunks) so recalled blocks never leak into user-visible output.

---

### 3.4 Progressive Disclosure, Discovery, & Skill Execution (`tools/skills_tool.py`, `agent/skill_utils.py`, `agent/skill_commands.py`, `agent/skill_preprocessing.py`, `agent/prompt_builder.py`)

1. **Four-Tier Resolution & Precedence (`agent/skill_utils.py:L402-L508`, `tools/skills_tool.py:L599-L651`):**
   - Precedence order (lowest tier number wins): `TIER_PROJECT (0)` (`<git_root>/.hermes/skills` and `<git_root>/.agents/skills`, only if listed in `skills.trusted_project_dirs`) > `TIER_LOCAL (1)` (`$HERMES_HOME/skills`) > `TIER_CREATE_DIR (2)` (`skills.create_dir`) > `TIER_EXTERNAL (3)` (`skills.external_dirs`).
   - Same-tier collisions of distinct skills (`not provably_same_skill`) are **refused** with `AMBIGUOUS_SKILL_PREFIX = "Ambiguous skill name "` (`locate_skill`, `tools/skills_tool.py:L623-L635`), requiring the exact relative path (`category/skill`). Identical copies within one root resolve to `SKILL.md` over `<name>.md` and shallower depth (`skill_candidate_rank`, `agent/skill_utils.py:L445-L449`).
   - **Project-Tier Quarantine (`agent/skill_utils.py:L615-L665`, `tools/skills_tool.py:L639-L646`):** `iter_project_skill_files()` and `locate_skill()` run `is_quarantined_project_skill()`, calling `skills_guard.scan_skill_cached(..., source="project-local", cache_dir=$HERMES_HOME/cache/project_skill_scans)`. Any `"dangerous"` verdict (or scanner crash — fail-closed) quarantines the skill from index, `skills_list`, `skill_view`, and slash commands.

2. **Three-Stage Progressive Disclosure:**
   - **Stage 1 — Index / `skills_list()` (`agent/prompt_builder.py:L1246-L1474`, `tools/skills_tool.py:L274-L377`):**
     - `build_skills_system_prompt()` emits `<available_skills>` containing only `name: description` (clipped at word boundaries to `get_skill_desc_limit()`, default `60` chars, by `clip_skill_description()`).
     - Conditional gating (`_skill_should_show`, `prompt_builder.py:L1181-L1199`): filters by `platforms`, `environments` (`kanban`, `docker`, `s6`), `requires_apps`, `session_platforms`, `requires_toolsets`/`requires_tools`, and `fallback_for_toolsets`/`fallback_for_tools`. Coding-posture focus mode (`compact_categories`) collapses off-topic categories to `[names only]: a, b` (`L1334-L1336`).
     - Uses a two-layer cache: in-process LRU (`_SKILLS_PROMPT_CACHE_MAX = 32`, keyed by manifest file hashes, tools, toolsets, platform, disabled set, compact categories, oneshot mode, plugin rows, `desc_limit`) and disk snapshot (`$HERMES_HOME/.skills_prompt_snapshot.json`, `_SKILLS_SNAPSHOT_VERSION = 5`).
     - `skills_list()` (`tools/skills_tool.py:L350-L377`) uses `_SKILLS_CACHE` (`_SKILLS_CACHE_TTL_SECONDS = 30.0`, signature-checked via `_dir_tree_signature()` + `root_signature_memo()`).
   - **Stage 2 — Activation / `skill_view(name)` (`tools/skills_tool.py:L679-L852`):**
     - Supports bare name, relative path (`mlops/axolotl`), frontmatter `name:`, legacy flat `.md`, and `plugin:skill` (`_resolve_plugin_skill`, `L392-L442`, including legacy `agent-plugin-<slug>-<sha8>:<skill>` fallback).
     - Enforces `skill_lookup_path_error()` (rejecting `..`, absolute paths, Windows drive letters), platform match, and `_is_skill_disabled()`.
     - **Preprocessing (`agent/skill_preprocessing.py:L36-L159`):** Substitutes `${HERMES_SKILL_DIR}` and `${HERMES_SESSION_ID}` when `skills.template_vars` is true (default). When `skills.inline_shell` is true (default `False`), expands single-line `` !`cmd` `` snippets (4,000-char cap, bash with skill dir as CWD) **except** for community hub installs in `.hub/lock.json` (`_is_community_hub_skill`, `L102-L142`, failing closed if the lock is unreadable).
     - **Readiness & Secret Capture (`tools/skills_tool_setup.py:L19-L151`, `tools/skills_tool.py:L530-L589`):** Checks `required_environment_variables` (plus `setup.collect_secrets` and legacy `prerequisites.env_vars`), prompts via `_turn_secret_capture` `ContextVar` or `_secret_capture_callback` on interactive surfaces, registers present vars via `register_env_passthrough()`, registers `required_credential_files` via `register_credential_files()`, and runs `pm.ensure(dep)` for `deps:`.
     - **Repeat-View Dedup (`tools/skills_tool_dedup.py:L17-L88`, `tools/skills_tool.py:L824-L847`):** `_skill_view_with_bump()` skips dedup if `setup_needed` or inside `is_background_review()`; otherwise `dedup_skill_view()` caches SHA-256 digests per `task_id` (LRU cap `200`) and returns an `"unchanged"` stub on byte-identical repeats. `release_replaced_skill_view()` evicts entries if spilled/pruned, and `reset_skill_view_dedup()` clears on context compression. Every non-deduped view bumps `view_count` and `use_count`.
   - **Stage 3 — Supporting Files & Slash Invocations (`tools/skills_tool_plugin.py:L68-L102`, `agent/skill_commands.py:L268-L934`):**
     - `skill_view(name, file_path=...)` serves files strictly inside `skill_root` via `validate_within_dir()`, handles binary files gracefully, and marks reads for background review (`_mark_background_review_read`).
     - Slash commands (`/skill-name`, stacked up to `_MAX_STACKED_SKILLS = 5`, `skills.auto_load`, and `hermes -s <skill>`) render via `_build_skill_message()` (`skill_commands.py:L268-L318`), appending `[Skill directory: ...]`, `[Skill config: ...]`, `[Skill setup note: ...]`, supporting file list, and calling `append_user_instruction()` + `register_stable_prefix()` (`agent/prompt_cache_boundary.py:L26-L58`) so Anthropic prompt-cache breakpoints split the static skill scaffold from the volatile user instruction.

---

### 3.5 Procedural Skill Mutation, Guards, Batches, & Audit Ledger (`tools/skill_manager_tool.py`, `skill_manager_guards.py`, `skill_manager_batch.py`, `skill_manager_scan.py`, `skill_lock.py`, `skill_ledger.py`)

1. **Tool Surface (`tools/skill_manager_tool.py:L890-L960`):**
   - `SKILL_MANAGE_SCHEMA` advertises one `operations` array where each item is an `anyOf` discriminated union (`additionalProperties: False`) over `create`, `patch` (targeted `old_string`/`new_string`), `patch` (full `content` rewrite), `write_file`, `remove_file`, and `delete` (with `absorbed_into`). Legacy flat single-op kwargs remain accepted via `compat_args` for replay/staging.
   - Validation constants (`L106-L111`): `MAX_NAME_LENGTH = 64`, `MAX_DESCRIPTION_LENGTH = 1024`, `MAX_SKILL_CONTENT_CHARS = 100_000`, `MAX_SKILL_FILE_BYTES = 1_048_576`, `VALID_NAME_RE = r'^[a-z0-9][a-z0-9._-]*$'`, `ALLOWED_SUBDIRS = {"references", "templates", "scripts", "assets"}`.
   - `_description_budget_error()` (`L171-L183`) enforces `get_skill_desc_limit()` on new creations or modified descriptions while permitting body-only patches on legacy over-limit descriptions.

2. **Layered Security & Integrity Guards:**
   - **Per-Skill Cross-Process Locking (`L82-L103`):** `_skill_lock_path(name)` hashes the basename (`SHA-256`) into `$HERMES_HOME/skills/.locks/<digest>.lock` (outside the skill directory so delete/recreate cannot unlink the lock). Batches acquire locks in sorted path order (`_skill_mutation_locks`) to prevent deadlocks.
   - **User Skill Locks (`tools/skill_lock.py:L1-L160`, `tools/skill_manager_guards.py:L226-L254`):** `hermes curator lock <skill>` sets `locked: true` in `.usage.json`. `_locked_guard()` blocks every mutating `skill_manage` action (except `create`), `path_refusal()` blocks `write_file`/`patch`, and `skill_lock` inspects `terminal` commands. Crucially, `is_locked()` (`skill_usage.py:L597-L601`) uses strict JSON parsing and **fails closed** for autonomous passes if `.usage.json` is unreadable.
   - **Background-Review Guards (`tools/skill_manager_guards.py:L57-L224`, `L268-L288`):**
     - **Read-Before-Write (`L57-L75`, `L213-L223`):** `skill_view` and `read_file` record resolved paths into `_background_review_read_paths` (`_BackgroundReviewReadMarks` with `threading.Lock`, initialized on the parent review context before tool workers spawn). `patch`, overwriting `write_file`, and `remove_file` fail with `_read_before_write_required=True` unless that exact target was loaded in the current review turn.
     - **Delete / Provenance Guard (`L166-L210`):** Background reviews cannot delete pinned skills, `skills.external_dirs`, protected built-ins, hub-installed skills, bundled skills, or any skill lacking `created_by: "agent"` (`_is_curator_managed_record`).
     - **Consolidation Delete Guard (`L268-L288`):** During background review (`curator` consolidation), `delete` fails closed unless `absorbed_into=<existing_umbrella>` is provided (`_fail_closed=True`), and `_delete_skill()` (`skill_manager_tool.py:L601-L611`) **archives** via `skill_usage.archive_skill()` instead of `shutil.rmtree()`.
   - **Pinned & Essential Guards (`L145-L163`):** `ESSENTIAL_SKILLS` (`{"hermes-agent"}`) and `pinned: true` skills block deletion (`patch`/`edit` remain allowed). `_validate_delete_target()` (`L107-L132`) rejects symlinks/junctions, skills roots, and anything outside known roots before `shutil.rmtree`.
   - **Mandatory Differential Security Scan (`tools/skill_manager_tool.py:L45-L79`, `tools/skill_manager_scan.py:L28-L108`):** `_scan_required()` is opt-in in foreground (`skills.guard_agent_created`) and **always on** for background reviews (including replaying staged background writes). `_scan_baseline()` snapshots existing `(file, pattern_id, severity, sha256(line))` counts over `_scan_scope()` before writing; `_guarded_write()` (`L406-L431`) writes atomically, runs `scan_skill(..., source="agent-created")`, subtracts baseline findings (`_introduced_findings`), and rolls back the file if any newly introduced `"dangerous"` finding fails `should_allow_install()`.

3. **Atomic Multi-Op Batches (`tools/skill_manager_batch.py:L15-L308`):**
   - Up to `_BATCH_MAX_OPS = 20` (`create`, `patch`, `write_file`, `remove_file`; `delete` must be sole).
   - `_validate_batch_ops()` (`L86-L134`) checks arg shapes (giving `_misplaced_text_hint` when `content`/`new_string`/`file_content` are confused), enforces `create` before other ops on the same skill, runs preflight lock/delete guards, and forbids two destructive ops (`create`, `write_file`, `remove_file`, full rewrite) on the same `(skill, normalized_file)` in one batch.
   - Under `_skill_mutation_locks(names)`, `_snapshot_skills()` copies every touched skill dir into a temp `skill_batch_*` dir; on any op failure, `_rollback()` (`L199-L213`) atomically restores snapshots (moving broken state aside first) and unlinks newly created files from adopted empty dirs.

4. **Post-Mutation Side Effects & Content-Addressed Audit Ledger (`tools/skill_manager_tool.py:L754-L788`, `tools/skill_ledger.py:L1-L180`):**
   - On success, `_record_success()` records a `before`/`after` entry in `$HERMES_HOME/skills/.curator_ledger.jsonl` (blobs SHA-256 deduplicated in `$HERMES_HOME/.curator_backups/blobs/`, excluding `TRANSIENT_DIRS`), clears `clear_skills_system_prompt_cache(clear_snapshot=True)` (`prompt_builder.py:L1101-L1109`), and updates `.usage.json` (`record_created` stamps `created_by="agent"` only when `is_background_review()`, otherwise `"learn"`; `bump_patch`; or `forget` on hard delete).

---

### 3.6 Background Review Forks, Prompt-Cache Parity, & Mid-Session Delta (`agent/background_review.py`, `agent/skills_index_delta.py`, `agent/turn_context.py`, `agent/turn_finalizer.py`)

1. **Cadence Triggers (`agent/agent_init.py:L1122-L1199`, `agent/turn_context.py:L810-L828`, `agent/turn_iteration_prep.py:L165-L168`, `agent/review_signals.py:L33-L64`):**
   - **Memory cadence:** `memory.nudge_interval` (default `10` user turns). `_tick_memory_nudge()` increments `_turns_since_memory` at turn start when `"memory" in valid_tool_names` and `_memory_store` exists; fires `review_memory=True` on turn N and resets to 0. Hydrated on resume via `prior_user_turns % _memory_nudge_interval` (`turn_context.py:L814-L815`).
   - **Skill cadence:** `skills.creation_nudge_interval` (default `10` tool-calling iterations). `turn_iteration_prep.py:L166-L167` increments `_iters_since_skill` per tool iteration when `"skill_manage" in valid_tool_names` (reset whenever `skill_manage` runs and after `skill_review_due(agent)` fires in `turn_finalizer.py:L899-L900`).
   - **Suppressed for:** `skip_background_review=True` (cron), `_delegate_depth > 0` (subagents), `vetoed` turns (`PRE_LLM_BLOCK_EXIT_REASON`), interrupted turns, `safe_worker_enabled()`, and finite one-shot gateway turns (`finite_turn_required() is True`, `background_review.py:L313-L314`).
   - **Prompt Selection (`L1454-L1481`):** `(True, True)` → `_COMBINED_REVIEW_PROMPT` (`L605-L655`), `(True, False)` → `_MEMORY_REVIEW_PROMPT` (`L467-L472`), `(False, True)` → `_SKILL_REVIEW_PROMPT` (`L532-L603`). Explicit `/refine [focus]` sets `explicit=True` and appends the user's focus text.

2. **How Prompt Caching Stays Unbroken Across Everything:**
   - **Three-Tier System Prompt (`agent/system_prompt.py:L772-L848`):**
     - `stable`: `SOUL.md`/`DEFAULT_AGENT_IDENTITY`, help guidance, tool guidance, `SKILLS_GUIDANCE`, `skills.auto_load`, coding posture prefix.
     - `context`: caller `system_message`, project `AGENTS.md`/`.cursorrules`, pinned git workspace snapshot (`_frozen_workspace_snapshot`).
     - `volatile`: `<available_skills>` (`_skills_prompt`), frozen `MEMORY.md` + `USER.md` (`_memory_parts`), external provider `system_prompt_block()`, frozen plugin sections (`_frozen_plugin_prompt_sections`), active profile line, date-only `_timestamp_line` (`Conversation started:` anchored to lineage root, refreshed only at compaction rebuilds), runtime environment hints.
     - Built **once per session** (`_cached_system_prompt`), rebuilt only on context compression (`invalidate_system_prompt()`).
   - **User Message `api_content` Sidecar (`agent/turn_context.py:L126-L153`, `L1098-L1145`, `L1445-L1517`):**
     - Ephemeral per-turn injections (`<memory-context>` from `prefetch_all()`, `pre_llm_call` plugin context, gateway notes, surface-switch notes, and skills-index delta notes) are composed via `compose_user_api_content()` and stamped onto the user message dict as `msg["api_content"]` (and backfilled to SQLite under `_persist_lock`).
     - On every subsequent API call and session resume, `build_api_messages()` pops `api_content` and substitutes it as `api_msg["content"]`, guaranteeing historical turns replay **byte-identical** prefixes while keeping clean `content` in user transcripts.
   - **Mid-Session Skills Index Delta (`agent/skills_index_delta.py:L26-L138`, `agent/turn_context.py:L984-L988`, `L1383`):**
     - When a skill is created, installed, or archived mid-session, `build_system_prompt` is **not** re-run. Instead, `stage_skills_index_note(agent, active_system_prompt, messages)` parses `<available_skills>` from the frozen prompt (`index_entries`), compares it against current `_skills_prompt(agent)`, checks what the model was already told (`agent._skills_index_told` or `_announced(conversation_history)` scanning prior `api_content` sidecars), and if changed, stages `[System: The skills available in this conversation changed after its system prompt was built. ...]` into `agent._skills_index_note`. `_merge_gateway_notes()` pops it once and injects it into the current turn's `api_content` sidecar behind the cached prefix.
   - **Cache-Parity Fork (`agent/background_review.py:L925-L1157`):**
     - `build_cache_parity_fork()` resolves `auxiliary.background_review.{provider,model}`.
     - **Same-model path (`routed=False`):** Copies parent's `_cached_system_prompt`, `session_start`, `tools[]` (`_inherit_parent_tool_surface`, freezing `_tool_snapshot_generation = 2_147_483_647` so compaction cannot drop/rebuild tools), `reasoning_config`, `ephemeral_system_prompt`, `prefill_messages`, `_cache_ttl` (if adaptive), OpenRouter `_PROVIDER_PIN_ATTRS`, `_inherited_cache_scope`, and `_cached_conversation_root`. Replays full `messages_snapshot`, making API request #1 a warm prefix-cache hit (~26% measured cost reduction per `L1125`).
     - **Routed different-model path (`routed=True`):** Cache is cold anyway, so `_digest_history(messages_snapshot, tail=24)` collapses older turns into a compact digest and honors `auxiliary.background_review.reasoning_effort`.
     - **Persistence & Tool Isolation:** Fork sets `_persist_disabled = True`, `_end_session_on_close = False`, `_session_db = None`, `skip_memory = True` (reusing `agent._memory_store` directly), `_skip_mcp_refresh = True`, `_memory_nudge_interval = _skill_nudge_interval = 0`, `_memory_write_origin = "background_review"`, and `_detach_fork_compression()` (in-place-only compaction, `session_db=None`, deferred until after response #1).
     - **Dispatch-Side Whitelist (`_review_tool_whitelist`, `L1212-L1252`):** Keeps advertised `tools[]` identical to parent while restricting runtime execution via `set_thread_tool_whitelist()` to `skills` (`skills_list`, `skill_view`, `skill_manage`), `read_file`, `search_files`, `memory` (only when `review_memory=True` and memory is enabled), plus `auxiliary.background_review.extra_tools`.

3. **Preemption, Idle Deferral, & Usage Attribution:**
   - `_BackgroundReviewRun` (`L66-L99`) and `cancel_background_review_for_live_turn()` (`L195-L243`) ensure foreground priority: any new user turn or session teardown interrupts an in-flight review fork off-thread and waits at most `_BACKGROUND_REVIEW_CANCEL_TIMEOUT_SECONDS = 2.0` before proceeding. (Plugin-injected turns via `turn_waits_for_background_work` wait up to `120.0s`.)
   - On managed local `llama-server` endpoints, `ReviewIdleQueue` (`agent/review_idle_queue.py:L26-L200`) coalesces per-session snapshots and defers dispatch until `_IDLE_SETTLE_S = 15.0` quiet + idle `/slots` (bounded by `defer_max_age_s = 1800s`). Preempted local reviews requeue up to `_REVIEW_REQUEUE_MAX_ATTEMPTS = 3` (`run_agent.py:L869-L890`).
   - `_record_review_usage_to_parent()` (`background_review.py:L863-L897`) attributes fork token/cost counters to `session_model_usage` under `task="background_review"`, and `summarize_background_review_actions()` (`L794-L828`) skips `prior_snapshot` tool IDs so inherited tool results are not re-surfaced.

---

### 3.7 Skill Lifecycle Curator & Backup/Rollback (`agent/curator.py`, `agent/curator_backup.py`, `tools/skill_usage.py`, `agent/idle_schedule.py`)

1. **Provenance & Telemetry (`tools/skill_usage.py:L146-L787`):**
   - `$HERMES_HOME/skills/.usage.json` tracks per-skill `created_by` (`"agent"` | `"learn"` | `"installed"` | `None`), `use_count`, `view_count`, `patch_count`, `patch_generation`, `last_reused_patch_generation`, `last_used_at`, `last_viewed_at`, `last_patched_at`, `created_at`, `first_seen_at`, `state` (`active` | `stale` | `archived`), `pinned`, `locked`, `archived_at`.
   - Foreground `skill_manage(create)` stamps `created_by="learn"` (exempt from autonomous curation unless handed over via `hermes curator adopt <name>`, `L321-L344`, `L535-L542`); background review creates stamp `created_by="agent"`.
   - Bundled skills (`.bundled_manifest` + `.curator_suppressed`) and hub-installed skills (`.hub/lock.json`) are excluded from LLM curation; `curator.prune_builtins` only unlocks deterministic inactivity archival (never LLM rewrite, and `PROTECTED_BUILTIN_SKILLS` is always immune).

2. **Inactivity Trigger & Deterministic Transitions (`agent/curator.py:L42-L46`, `L170-L264`, `L1206-L1220`):**
   - `maybe_run_curator(idle_for_seconds=...)` checks `should_run_now()` (`curator.enabled=True`, not `paused`, `interval_due(..., interval_hours=168)` — first observation seeds `last_run_at` and defers one full week!), checks `idle_for_seconds >= min_idle_hours * 3600` (default `2h`), and acquires a cross-process PID+boot-epoch lock at `.locks/curator-run` (`agent/idle_schedule.py`, stale after `3600s`).
   - `apply_automatic_transitions()` (`L210-L264`): protects `pinned`, cron-referenced (`_cron_referenced_skills()`), and `locked` skills; seeds `first_seen_at` on first sight; skips `use_count == 0` skills younger than `stale_after_days` (default `14`); archives skills inactive `>= archive_after_days` (default `30`) to `.archive/<name>` (stamping `.curator_suppressed` if bundled); marks `<= stale_after_days` as `stale`; reactivates `stale` skills on new activity.

3. **Opt-In LLM Consolidation Fork (`agent/curator.py:L157-L160`, `L293-L471`, `L849-L1180`):**
   - `curator.consolidate` defaults to `False` (prune-only, zero LLM cost). When enabled (or `hermes curator run --consolidate`):
     1. `curator_backup.snapshot_skills(reason="pre-curator-run")` creates `$HERMES_HOME/skills/.curator_backups/<utc-iso>/skills.tar.gz` + `manifest.json` + `cron-jobs.json` (retaining `keep=2`, excluding `.curator_backups`, `.hub`, `.locks`, `.git`, `.archive`, `.curator_ledger.jsonl`, and `TRANSIENT_DIRS`), calling `_sync_snapshot()` (`fsync` files and parent dirs before pruning old snapshots).
     2. `_run_llm_review()` spawns an `AIAgent` resolved via `auxiliary.curator.*` (falling back to `curator.auxiliary.*` then main model) with `enabled_toolsets=["skills"]` (**no `terminal`** — closing the unledgered `mv`/`rm` hole), `max_iterations=9999`, `skip_context_files=True`, `memory_agent_context="subagent"`, `_memory_write_origin="background_review"`, and `_reset_background_review_read_marks()`.
     3. Post-run `_diff_and_classify()` (`L639-L649`) reconciles `absorbed_into` delete args (authoritative), the model's ```yaml block (`consolidations`/`prunings`), and a tool-call audit heuristic; `_rewrite_cron_refs()` updates `cron/jobs.json` skill links to point at the new umbrella; `_write_run_report()` writes `$HERMES_HOME/logs/curator/<stamp>/run.json` + `REPORT.md` + `cron_rewrites.json`; fires `post_curator_run` lifecycle hook.
   - `curator_backup.rollback()` (`L437-L517`) takes a mandatory pre-rollback safety snapshot first, stages live entries, extracts with `filter="data"` (plus path-traversal checks), carries over excluded subtrees (`.git`, `.hub`, `TRANSIENT_DIRS`), and restores only `skills`/`skill` fields on still-existing cron jobs under `_jobs_lock()`.

---

## 4. Internal Dependencies & Data Flow

```mermaid
flowchart TD
    subgraph SessionStart["Session Init & System Prompt (Prefix-Cache Boundary)"]
        AI["agent_init._init_memory()"] --> MS["MemoryStore.load_from_disk()"]
        AI --> MM["MemoryManager.initialize_all()"]
        SP["system_prompt.build_system_prompt_parts()"] -->|"stable"| AL["skill_commands.build_auto_load_prompt()"]
        SP -->|"volatile"| SI["prompt_builder.build_skills_system_prompt()"]
        SP -->|"volatile"| MP["MemoryStore.format_for_system_prompt() + MemoryManager.build_system_prompt()"]
    end

    subgraph TurnLoop["Per-Turn Execution (build_turn_context -> run_conversation -> finalize_turn)"]
        TC["turn_context.build_turn_context()"] -->|"every turn"| SID["skills_index_delta.stage_skills_index_note()"]
        TC -->|"!is_trivial_prompt"| PF["MemoryManager.prefetch_all() + build_memory_context_block()"]
        SID -->|"api_content sidecar"| BAM["turn_context.build_api_messages()"]
        PF -->|"api_content sidecar"| BAM
        BAM -->|"skill_view / skills_list"| ST["tools/skills_tool.py"]
        ST -->|"dedup + usage bump"| SU["tools/skill_usage.py (.usage.json)"]
        BAM -->|"memory"| MT["tools/memory_tool.py -> MemoryStore._mutate()"]
        MT -->|"committed write"| MIR["MemoryManager.notify_memory_tool_write()"]
        BAM -->|"skill_manage"| SMT["tools/skill_manager_tool.py"]
        SMT -->|"guards + atomic batch + diff scan"| SL["skill_ledger.py + clear_skills_system_prompt_cache()"]
    end

    subgraph LearningLoop["Background Learning & Lifecycle Maintenance"]
        TF["turn_finalizer.finalize_turn()"] -->|"!vetoed & !interrupted"| SYNC["MemoryManager.sync_all() + queue_prefetch_all()"]
        TF -->|"memory_review_due OR skill_review_due"| BG["background_review.spawn_background_review_thread()"]
        BG -->|"same-model cache parity / routed digest"| FORK["AIAgent fork (set_thread_tool_whitelist)"]
        FORK -->|"add only (unattended)"| MT
        FORK -->|"read-before-write + diff scan"| SMT
        IDLE["maybe_run_curator()"] -->|"interval_hours=168, idle>=2h"| CUR["curator.run_curator_review()"]
        CUR -->|"backup tar.gz + cron-jobs.json"| CB["curator_backup.snapshot_skills()"]
        CUR -->|"active->stale->.archive/"| SU
        CUR -->|"if curator.consolidate"| CFORK["auxiliary.curator AIAgent (skills toolset only)"]
    end
```

### Key Callback & `ContextVar` Boundaries
- **Profile Isolation (`ContextVar`s):** `hermes_constants` `HERMES_HOME` override + `agent/secret_scope` + `tools/skill_provenance._write_origin` (`"foreground"` vs `"background_review"`) + `tools/skill_provenance._review_attended` + `tools/skills_tool._turn_secret_capture` + `tools/skill_manager_guards._background_review_read_paths`. All background threads (`spawn_context_thread`, `propagate_context_to_thread`, `copy_context`, `ReviewIdleQueue`) explicitly capture and re-enter the caller's `Context`.
- **Write Approval & Staging:** `approval.write_approval` gates both `memory` (`_gate_or_stage`, pinning `matched_entry`) and `skill_manage` (`_apply_skill_write_gate`), plus unattended background review memory edits (`_background_delete_gate`).
- **Lifecycle Hooks (`hermes_cli/lifecycle`):** `on_skill_lifecycle` (`created`, `loaded`, `patched`, `edited`, `stale`, `archived`, `restored`, `installed`) emitted from `skill_usage.py`; `post_curator_run` emitted from `curator.py`.

---

## 5. Serverless Android Port Blueprint (Kotlin + OpenDuet)

OpenDuet (`android-app/app/src/main/java/com/openduet/app/engine/`) already provides the serverless primitives required to port Subsystem 07 onto Android without any backend server:
- `OpenDuetDatabase.kt` (SQLite WAL with `memories`, `skills`, `routines`, `routine_runs`, `approval_rules`, `approval_requests`, `audit_events`)
- `AgentEngine.kt` (`SupervisorJob + Dispatchers.IO` coroutine engine, AG-UI SSE streaming, `ToolLoopDetector`, `activeRuns` cancellation)
- `ToolExecutor.kt` (currently exposes flat `remember_fact` / `recall_memory` and `db.listMemories()`/`db.upsertMemory()`)
- `SandboxExecutor.kt` (path-contained `filesDir/workspace`, `/system/bin/sh` with 20s timeout, and WebView V8 `runEmbeddedJsCommand` fallback)
- `BrowserAgent.kt` (OpenMinis `HeadlessRenderHost` off-screen `VirtualDisplay` + `ImageReader` + `Presentation` WebView automation)
- `ApprovalEngine.kt` & `RoutineWorker.kt` (`WorkManager` `CoroutineWorker` for idle/periodic background execution)

### 5.1 Target Package Layout (`com.openduet.app.learning`)

| Hermes Component | Android Kotlin Replacement | Storage / Execution Mechanism |
|---|---|---|
| `MemoryStore` (`MEMORY.md`, `USER.md`) | `BoundedMemoryStore` | Files `filesDir/hermes/memories/{MEMORY,USER}.md` (or SQLite `memories` mirrored to `§`-delimited files) with Kotlin `Mutex` + `FileChannel.lock()` + atomic temp-file `File.renameTo()`. Preserve `memoryCharLimit = 2200`, `userCharLimit = 1375`, `MAX_CONSOLIDATION_FAILURES_PER_TURN = 3`, strict threat regex scan, and frozen `SystemPromptSnapshot` per `threadId`. |
| `MemoryManager` + `MemoryProvider` | `AndroidMemoryManager` + `MemoryProvider` interface | Keep single active external provider rule (e.g., on-device SQLite FTS5 / local embedding sidecar). Replace `ThreadPoolExecutor` + `_StuckCallGate` with a single-thread `CoroutineDispatcher` (`Dispatchers.IO.limitedParallelism(1)`) + `SupervisorJob` + circuit breaker (`StateFlow`/atomic counters). Replace `StreamingContextScrubber` in `AgentEngine.streamInteractiveRun` so `<memory-context>` never leaks into SSE `TEXT_MESSAGE_CONTENT` deltas. |
| `skills_tool` + `skill_utils` + `skill_commands` | `SkillCatalogManager` + `SkillTools` | Store skills in `filesDir/hermes/skills/<category>/<skill>/SKILL.md` (with bundled assets unpacked from `assets/skills/` on first launch, respecting `.bundled_manifest` & `.curator_suppressed`) plus optional `OpenDuetDatabase.skills` index mirror for UI. Implement 3-stage disclosure (`<available_skills>` `60`-char clipped index → `skill_view(name)` → `skill_view(name, file_path)`), SHA-256 `SkillViewDedupCache` (LRU 200 per `threadId`), and `/skill-name` slash expansion with `StablePrefixRegistry`. |
| `skill_preprocessing` (`${HERMES_SKILL_DIR}`, `!`cmd``) | `SkillPreprocessor` | Substitute `${HERMES_SKILL_DIR}` (`filesDir/hermes/skills/...`) and `${HERMES_SESSION_ID}` (`threadId`). Route **scripts** (`scripts/*.js`, `scripts/*.sh`) through `SandboxExecutor.runCommand()`: `.js` helper scripts run natively via `SandboxExecutor.runEmbeddedJsCommand()` (WebView V8), `.sh` via `/system/bin/sh`, and web-interactive skills invoke `BrowserAgent` (OpenMinis `HeadlessRenderHost` off-screen `VirtualDisplay`). Gate inline `!`cmd`` off by default and strictly off for imported/community skills. |
| `skill_manager_tool` + `guards` + `batch` + `ledger` | `SkillManager` + `SkillAuditLedger` | Port `operations[]` atomic batching (temp snapshot in `cacheDir/skill_batch_*` + rollback), `SkillReadMarks` (`ThreadLocal` / `CoroutineContext.Element` read-before-write guard), `SkillLockStore` (`locked`/`pinned` in `skill_usage` table in `OpenDuetDatabase`), regex `SkillsGuard` differential baseline scan, and append-only `curator_ledger.jsonl` + SHA-256 blobs in `filesDir/hermes/.curator_backups/blobs/`. |
| `background_review.py` + `skills_index_delta.py` | `BackgroundReviewRunner` + `SkillsIndexDeltaTracker` | Replace `threading.Thread` with `AgentEngine.scope.launch(ReviewCoroutineContext(...))` (carrying `readMarks`, `writeOrigin = BACKGROUND_REVIEW`, `ReviewToolWhitelist`). On `AgentEngine` turn completion (if `!interrupted && (memoryDue || skillDue)`), clone transcript snapshot, reuse exact `systemPrompt` + `tools[]` + `reasoningConfig` for prompt-cache parity, and cancel via `Job.cancel()` (with `withTimeoutOrNull(2000L)`) when `streamInteractiveRun` receives a new user turn on the same `threadId`. Track `api_content` in `OpenDuetDatabase.messages.metadata_json` (`"api_content"`) so `SkillsIndexDeltaTracker` and `<memory-context>` injections stay invisible in UI bubbles yet byte-identical on LLM replay. |
| `curator.py` + `curator_backup.py` | `SkillCuratorWorker` (`WorkManager`) | Replace `maybe_run_curator()` idle hook with an Android `WorkManager` `PeriodicWorkRequest` (`Constraints(requiresDeviceIdle = true, requiresBatteryNotLow = true)`) alongside `RoutineWorker.kt`. Run deterministic `applyAutomaticTransitions()` (`14d` stale, `30d` archive to `.archive/`) purely on-device with zero network; if `curator.consolidate` is enabled, create a `ZipOutputStream` backup (`skills.zip` + `routines.json`) before launching a `skills`-only `AgentEngine` consolidation coroutine. |

### 5.2 Key Android-Specific Adaptations
1. **No `fcntl`/`msvcrt` or `tar` assumptions:** Replace POSIX `fcntl` / `msvcrt` file locks with per-process Kotlin `Mutex` keyed by canonical path (since OpenDuet is a single-process Android app, plus `FileChannel.tryLock()` if multi-process WorkManager workers are ever enabled) and `java.util.zip.ZipOutputStream` instead of `tarfile` for curator backups.
2. **Scoped Storage & Binary Availability:** Android has no system Python/Node binaries in `/system/bin`. Bundled Android skills should ship JS helpers runnable via `SandboxExecutor.runEmbeddedJsCommand()` (V8/WebView), toybox shell commands, or `BrowserAgent` actions (OpenMinis `HeadlessRenderHost` `VirtualDisplay` + `CookieManager`), rather than Python-only CLI scripts.
3. **Coroutine Context Propagation:** Replace Python `contextvars` (`_write_origin`, `_background_review_read_paths`, `_review_attended`) with explicit immutable `CoroutineContext.Element` objects (`SkillProvenanceElement`, `ReviewReadMarksElement`) passed into `withContext(...)` so child tool coroutines launched in `Dispatchers.IO` inherit exact provenance and read-before-write marks without leaking across concurrent `threadId` runs.
4. **Prompt-Cache Parity on Mobile:** Persist `api_content` and `cached_system_prompt` in `OpenDuetDatabase` (`channels` / `messages.metadata_json`) so app restarts and WorkManager process deaths do not bust upstream Anthropic/OpenRouter KV caches on resume, and deliver mid-session skill additions/removals exclusively via `SkillsIndexDeltaTracker` on the next user turn's `api_content`.
