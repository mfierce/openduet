from pathlib import Path
import json

docs = Path(r"d:\D drive\bekar\New folder (4)\openduet final\hermes-android\docs")
required = [
    docs / "COMPLETE_MODULE_INVENTORY.md",
    docs / "hermes_dependency_graph.json",
    docs / "hermes_dependency_graph.dot",
    docs / "HERMES_GRAPH.md",
    docs / "HERMES_ARCHITECTURE_COMPLETE.md",
    docs / "ANDROID_REBUILD_MAPPING.md",
] + [
    docs / "modules" / f for f in [
        "01_root_runtime_and_run_agent.md",
        "02_agent_core_loop_and_compression.md",
        "03_providers_and_auth.md",
        "04_tools_and_toolsets.md",
        "05_persistence_and_sqlite_state.md",
        "06_approval_security_and_session_rules.md",
        "07_skills_memory_and_learning_loop.md",
        "08_cron_scheduler_and_background.md",
        "09_plugins_mcp_and_boundaries.md",
        "10_gateway_cli_tui_web_acp.md",
        "11_terminal_browser_speech_platform_pm.md",
    ]
]

for p in required:
    assert p.exists() and p.stat().st_size > 1000, f"Missing or too small: {p}"

g = json.loads((docs / "hermes_dependency_graph.json").read_text(encoding="utf-8"))
assert g["summary"]["parse_errors"] == 0
assert g["summary"]["total_non_test_py_files"] == len(g["modules"]) == 3550

mermaid_text = (docs / "HERMES_GRAPH.md").read_text(encoding="utf-8")
fence_count = mermaid_text.count("```")
assert fence_count % 2 == 0 and fence_count >= 18, f"Unbalanced/missing mermaid fences: {fence_count}"
print(f"DOCS VERIFIED: {len(required)} files OK, 3550 modules in AST graph, {fence_count // 2} balanced Mermaid blocks.")
