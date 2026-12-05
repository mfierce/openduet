import json
from collections import defaultdict
from pathlib import Path

BASE = Path(r"d:\D drive\bekar\New folder (4)\openduet final\hermes-android")
SRC = BASE / "hermes-agent-src"
OUT_DIR = BASE / "docs" / "modules"
OUT_DIR.mkdir(parents=True, exist_ok=True)

graph = json.loads((BASE / "docs" / "hermes_dependency_graph.json").read_text(encoding="utf-8"))
by_pkg = defaultdict(list)
for mod in graph["modules"]:
    by_pkg[mod["package"]].append(mod)


def pkg_manifest(pkgs):
    lines = []
    for p in pkgs:
        mods = sorted(by_pkg.get(p, []), key=lambda m: (-m["loc"], m["path"]))
        lines.append(f"### Package `{p}` ({len(mods)} files, {sum(m['loc'] for m in mods):,} LOC)")
        for m in mods[:45]:
            cls = ", ".join(f"{c['name']}(L{c['start_line']}-{c['end_line']})" for c in m["classes"][:5])
            fns = ", ".join(f"{f['name']}(L{f['start_line']})" for f in m["functions"][:6])
            lines.append(
                f"- `{m['path']}` ({m['loc']} LOC) | doc: {m['docstring'][:100]} | "
                f"classes: [{cls}] | funcs: [{fns}] | imports: {len(m['internal_imports'])}"
            )
        if len(mods) > 45:
            rest = ", ".join(m["path"] for m in mods[45:])
            lines.append(f"- Remaining {len(mods)-45} modules in `{p}` (see COMPLETE_MODULE_INVENTORY.md): {rest[:1200]}")
    return "\n".join(lines)


SPECS = [
    {
        "id": "01",
        "out": OUT_DIR / "01_root_runtime_and_run_agent.md",
        "role": "01 Root Runtime Analyst",
        "pkgs": ["<root>"],
        "extra_docs": ["AGENTS.md", "SOUL.md", "hermes", "pyproject.toml"],
        "focus": (
            "Read `run_agent.py` (all 1627 lines), `hermes_bootstrap.py`, `hermes_constants.py`, "
            "`hermes_scope.py`, `hermes_logging.py`, `hermes_startup_watchdog.py`, `hermes_dir_acl.py`, "
            "`hermes_time.py`, `hermes_yaml.py`, `process_identity.py`, `registration_lifecycle.py`, "
            "`lineage_adoption.py`, `batch_runner.py`, `session_keys.py`, `session_rescue.py`, "
            "`session_retention.py`, `toolsets.py`, `model_tools.py`. Document every root module line-by-line, "
            "all AIAgent constructor parameters, mixins, cleanup/close lifecycle, and bootstrap invariants."
        ),
    },
    {
        "id": "02",
        "out": OUT_DIR / "02_agent_core_loop_and_compression.md",
        "role": "02 Agent Loop Analyst",
        "pkgs": ["agent"],
        "extra_docs": [
            "agent/AGENTS.md",
            "website/docs/developer-guide/agent-loop.md",
            "website/docs/developer-guide/prompt-assembly.md",
            "website/docs/developer-guide/context-compression-and-caching.md",
            "website/docs/developer-guide/micro-compaction.md",
            "trajectory_compressor.py",
        ],
        "focus": (
            "Read `agent/AGENTS.md`, `agent/conversation_loop.py`, `agent/agent_init.py`, `agent/turn_*.py` "
            "(preflight, iteration_prep, request_assembly, api_call, api_error, response_intake, overflow, "
            "truncation, context_compaction, recovery, finalizer), `agent/system_prompt.py`, "
            "`agent/prompt_builder.py`, `agent/prompt_caching.py`, `agent/context_engine.py`, "
            "`agent/context_compressor.py`, `trajectory_compressor.py`, `agent/tool_executor.py`, "
            "`agent/inline_tool_executors.py`, `agent/tool_guardrails.py`, `agent/anthropic_adapter.py`, "
            "`agent/codex_responses_adapter.py`, `agent/auxiliary_client.py`, `agent/subagents/spawn.py`. "
            "Document the exact turn loop state machine, 3-tier prompt assembly, prompt-cache freeze invariant, "
            "role alternation rules, compression algorithm, stall guardrails, and subagent delegation."
        ),
    },
    {
        "id": "03",
        "out": OUT_DIR / "03_providers_and_auth.md",
        "role": "03 Providers Auth Analyst",
        "pkgs": ["providers"],
        "extra_docs": [
            "providers/README.md",
            "website/docs/developer-guide/provider-runtime.md",
            "website/docs/developer-guide/model-provider-plugin.md",
            "hermes_cli/auth.py",
            "hermes_cli/runtime_provider.py",
            "hermes_cli/runtime_provider_backends.py",
            "hermes_cli/providers.py",
            "hermes_cli/models.py",
            "agent/model_metadata.py",
            "agent/secret_scope.py",
            "agent/provider_route_hooks.py",
        ],
        "focus": (
            "Read `providers/base.py`, `providers/__init__.py`, `providers/plugin_reload.py`, "
            "`hermes_cli/runtime_provider.py`, `hermes_cli/auth.py`, `hermes_cli/providers.py`, "
            "`hermes_cli/models.py`, `agent/model_metadata.py`, `agent/secret_scope.py`, and key plugins under "
            "`plugins/model-providers/`. Document ProviderProfile ABC, api_mode routing (`chat_completions`, "
            "`codex_responses`, `anthropic_messages`), credential pools, fallback chains, OAuth/refresh, and "
            "profile-scoped secret isolation."
        ),
    },
    {
        "id": "04",
        "out": OUT_DIR / "04_tools_and_toolsets.md",
        "role": "04 Tools Toolsets Analyst",
        "pkgs": ["tools"],
        "extra_docs": [
            "tools/AGENTS.md",
            "website/docs/developer-guide/tools-runtime.md",
            "toolsets.py",
            "toolset_distributions.py",
            "model_tools.py",
        ],
        "focus": (
            "Read `tools/AGENTS.md`, `tools/registry.py`, `tools/schemas.py`, `tools/calls.py`, "
            "`tools/toolsets.py`, `tools/arg_coercion.py`, `tools/arg_validation.py`, `tools/context.py`, "
            "`tools/file_tools.py`, `tools/terminal_tool.py`, `tools/web_tools.py`, `tools/memory_tool.py`, "
            "`tools/skill_manager_tool.py`, `tools/skills_tool.py`, `tools/session_search_tool.py`, "
            "`tools/todo_tool.py`, `tools/delegate_task_tool.py`, `tools/checkpoint_manager.py`, "
            "`tools/cronjob_tools.py`, `tools/clarify_tool.py`, `tools/code_execution_tool.py`, "
            "`tools/process_registry.py`. Document registration, toolset graph, arg coercion, parallel vs "
            "sequential batch planning, checkpoints, and every core tool's schema & behavior."
        ),
    },
    {
        "id": "05",
        "out": OUT_DIR / "05_persistence_and_sqlite_state.md",
        "role": "05 Persistence SQLite Analyst",
        "pkgs": ["persistence"],
        "extra_docs": [
            "website/docs/developer-guide/session-storage.md",
            "website/docs/developer-guide/state-db-recovery.md",
            "persistence_assembly.py",
            "hermes_state.py",
            "hermes_state_common.py",
            "hermes_state_loop_guard.py",
            "hermes_state_registry.py",
            "sqlite_support.py",
            "storage_errors.py",
            "storage_limits.py",
            "storage_user_copy.py",
            "session_rescue.py",
            "session_retention.py",
        ],
        "focus": (
            "Read `persistence_assembly.py`, `hermes_state.py`, `hermes_state_loop_guard.py`, "
            "`sqlite_support.py`, and key files in `persistence/{authority,conversation,core,gateway,housekeeping,sqlite,workers}/`. "
            "Document the complete SQLite schema, WAL/busy_timeout/FK pragmas, FTS5 search, session lineage "
            "(parent/child across compactions), message append/flush semantics, atomic recovery, and JSONL fallback."
        ),
    },
    {
        "id": "06",
        "out": OUT_DIR / "06_approval_security_and_session_rules.md",
        "role": "06 Security Approval Analyst",
        "pkgs": ["approval", "session_rules"],
        "extra_docs": ["SECURITY.md", "tools/approval.py", "tools/browser_url_policy.py"],
        "focus": (
            "Read every core module in `approval/` (`gate.py`, `threat_patterns.py`, `smart.py`, `yolo.py`, "
            "`write_approval.py`, `floors.py`, `provenance.py`, `context.py`, `prompt.py`, `detection/*`, "
            "`clarify_batch.py`, `clarify_gateway.py`, `human_wait.py`) and `session_rules/` (`__init__.py`, "
            "`turns.py`, `activity.py`, `surfaces.py`, `automation.py`, `api_payloads.py`, `session_ids.py`). "
            "Document threat regex patterns, smart/yolo/ask modes, allowlist scoping, URL SSRF policy, and session rules."
        ),
    },
    {
        "id": "07",
        "out": OUT_DIR / "07_skills_memory_and_learning_loop.md",
        "role": "07 Skills Memory Analyst",
        "pkgs": ["skills", "optional-skills"],
        "extra_docs": [
            "skills/AGENTS.md",
            "website/docs/developer-guide/creating-skills.md",
            "website/docs/developer-guide/memory-provider-plugin.md",
            "agent/curator.py",
            "agent/curator_backup.py",
            "agent/memory_manager.py",
            "agent/memory_provider.py",
            "agent/background_review.py",
            "agent/skill_commands.py",
            "agent/skills_index_delta.py",
            "tools/memory_tool.py",
            "tools/skill_manager_tool.py",
            "tools/skills_tool.py",
        ],
        "focus": (
            "Read `skills/AGENTS.md`, `agent/curator.py`, `agent/memory_manager.py`, `agent/memory_provider.py`, "
            "`agent/background_review.py`, `agent/skills_index_delta.py`, `tools/memory_tool.py`, `tools/skill_manager_tool.py`, "
            "and sample bundled `SKILL.md` files under `skills/`. Document how Hermes learns across sessions: "
            "bounded MEMORY.md/USER.md, progressive disclosure (`list` -> `skill_view` -> execute), `skill_manage` "
            "(create/patch/edit/delete), background review forks, and how prompt caching stays unbroken."
        ),
    },
    {
        "id": "08",
        "out": OUT_DIR / "08_cron_scheduler_and_background.md",
        "role": "08 Cron Scheduler Analyst",
        "pkgs": ["cron"],
        "extra_docs": [
            "cron/AGENTS.md",
            "website/docs/developer-guide/cron-internals.md",
            "website/docs/developer-guide/chronos-managed-cron-contract.md",
        ],
        "focus": (
            "Read `cron/AGENTS.md` and key modules in `cron/` (`scheduler.py`, `jobs.py`, `job_definition.py`, "
            "`jobs_time.py`, `jobs_invariants.py`, `missed_runs.py`, `delivery_queue.py`, `quota_hold.py`, "
            "`lifecycle_guard.py`, `prompt_scan.py`, `executions.py`, `inbox.py`, `notepad.py`, `occurrences.py`). "
            "Document job schemas, schedule expressions, missed-run recovery, prompt security scanning, isolated "
            "AIAgent execution (`skip_memory=True`), delivery routing, and anti-drift invariants."
        ),
    },
    {
        "id": "09",
        "out": OUT_DIR / "09_plugins_mcp_and_boundaries.md",
        "role": "09 Plugins MCP Analyst",
        "pkgs": ["plugins"],
        "extra_docs": [
            "plugins/AGENTS.md",
            "plugin-catalog/README.md",
            "hermes_cli/plugins.py",
            "hermes_cli/agent_plugins.py",
            "tools/mcp/",
            "scripts/boundary_lint.py",
        ],
        "focus": (
            "Read `plugins/AGENTS.md`, `hermes_cli/plugins.py`, `hermes_cli/agent_plugins.py`, "
            "`scripts/boundary_lint.py`, and key files in `tools/mcp/` (`client.py`, etc.) + `plugins/`. "
            "Document plugin discovery roots, plugin API (`ctx`), single-select plugins (memory_provider, "
            "context_engine) vs multi-select plugins (platforms, providers), boundary lint rules, and dynamic MCP tool lifecycle."
        ),
    },
    {
        "id": "10",
        "out": OUT_DIR / "10_gateway_cli_tui_web_acp.md",
        "role": "10 Frontends Gateway Analyst",
        "pkgs": ["hermes_cli", "gateway", "tui_gateway", "acp_adapter", "bots", "apps", "ui-tui"],
        "extra_docs": [
            "hermes_cli/AGENTS.md",
            "gateway/AGENTS.md",
            "tui_gateway/AGENTS.md",
            "web/AGENTS.md",
            "apps/desktop/AGENTS.md",
            "website/docs/developer-guide/gateway-internals.md",
            "website/docs/developer-guide/cli-internals.md",
            "website/docs/developer-guide/acp-internals.md",
            "cli.py",
        ],
        "focus": (
            "Read `cli.py`, `hermes_cli/AGENTS.md`, `hermes_cli/main.py`, `hermes_cli/commands.py`, "
            "`hermes_cli/config.py`, `hermes_cli/profiles.py`, `gateway/AGENTS.md`, `gateway/run.py`, "
            "`gateway/session.py`, `gateway/delivery.py`, `tui_gateway/AGENTS.md`, `acp_adapter/`, `apps/desktop/AGENTS.md`. "
            "Document how Hermes preserves a narrow-waist `AIAgent` core across CLI, TUI, Electron desktop, Web dashboard, "
            "ACP IDE servers, and 25+ gateway messaging bots, plus profile multiplexing (`ProfileScope`) and slash parity."
        ),
    },
    {
        "id": "11",
        "out": OUT_DIR / "11_terminal_browser_speech_platform_pm.md",
        "role": "11 Runtime Backends Analyst",
        "pkgs": ["terminal_backends", "browser", "speech", "hermes_platform", "pm", "utils", "hermes_agent"],
        "extra_docs": [
            "hermes_platform/AGENTS.md",
            "pm/AGENTS.md",
            "website/docs/developer-guide/terminal-environment-plugin.md",
            "website/docs/developer-guide/browser-supervisor.md",
            "website/docs/developer-guide/streaming-tts.md",
        ],
        "focus": (
            "Read `hermes_platform/AGENTS.md`, `pm/AGENTS.md`, key files in `terminal_backends/` (local, docker, ssh, modal, etc.), "
            "`browser/` (`session.py`, `launcher.py`, `supervisor.py`), `speech/`, `utils/`, and `hermes_agent/`. "
            "Document how Hermes abstracts OS platform differences, sandboxed terminal backends, CDP browser lifecycle, "
            "TTS/STT speech, and package management — and explicitly explain what translates vs what is server-only for Android."
        ),
    },
]


async def analyze_one(spec):
    manifest = pkg_manifest(spec["pkgs"])
    prompt = f"""You are documenting subsystem {spec['id']} of NousResearch/hermes-agent (`d:/D drive/bekar/New folder (4)/openduet final/hermes-android/hermes-agent-src`) line-by-line for an authoritative architectural manual and an upcoming 100% serverless Android Kotlin harness rebuild.

CRITICAL INSTRUCTIONS:
1. Note: `codebase-memory-mcp` crashed on Windows (`exit=-1073741819`), so read the actual source files directly in `hermes-agent-src/` using `read_file` (with `StartLine`/`EndLine` windows) and targeted `rg`/`python` lookups where helpful.
2. Read the subsystem's `AGENTS.md`, relevant `website/docs/developer-guide/*.md` files, and the primary `.py` source files for this subsystem:
   Extra priority paths: {', '.join(spec['extra_docs'])}
   Specific scope: {spec['focus']}
3. Write your complete, exhaustive, line-by-line Markdown report directly to:
   `{spec['out']}` (use `write_file` with `Overwrite=True`).
4. Report Requirements (strict accuracy — only cite paths, symbol names, behaviors, constants, and `Lstart-Lend` line ranges you actually observed in files you read):
   - **Overview & Role in Hermes Narrow-Waist Architecture**
   - **Complete Module Coverage Table** (listing the modules in these packages, roles, key classes/functions with exact line ranges)
   - **Line-by-Line Deep Walkthrough** of the primary modules (exact entry points, classes, methods, data structures, config keys, edge cases, error/retry paths, concurrency/locking, and invariants)
   - **Internal Dependencies & Data Flow** (who calls whom, event/callback boundaries)
   - **Serverless Android Port Blueprint** (exact design notes for rebuilding/adapting this subsystem in pure Kotlin + Android without any backend server — referencing OpenDuet's `SandboxExecutor`/`BrowserAgent` and OpenMinis patterns where relevant).
5. After writing `{spec['out']}`, call `finish` with a concise 3-5 line summary verifying the file path and size.

## AST Module Manifest for Your Packages
{manifest}
"""
    return await agent(
        prompt=prompt,
        schema={"type": "string"},
        role=spec["role"],
        type_name="self",
        model="flash",
    )


phase("Parallel Deep-Dive: All 11 Hermes Agent Subsystems")
results = await parallel(SPECS, analyze_one)
for spec, res in zip(SPECS, results):
    log(f"[{spec['id']}] {spec['out'].name}: {res}")
log("All 11 subsystem deep-dive reports complete.")
