#!/usr/bin/env python3
"""
Deterministic full-repository AST graph & module inventory extractor for NousResearch/hermes-agent.
Produces:
  1. docs/hermes_dependency_graph.json
  2. docs/hermes_dependency_graph.dot
  3. docs/COMPLETE_MODULE_INVENTORY.md
"""

from __future__ import annotations

import ast
import json
import os
import re
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(r"d:\D drive\bekar\New folder (4)\openduet final\hermes-android")
SRC = ROOT / "hermes-agent-src"
DOCS = ROOT / "docs"
DOCS.mkdir(parents=True, exist_ok=True)

SKIP_TOP_DIRS = {".git", "tests", "tests-js", "evals", "__pycache__", "node_modules", ".venv", "venv"}


def module_name_from_path(rel_path: str) -> str:
    p = rel_path.replace("\\", "/")
    if p.endswith("/__init__.py"):
        p = p[: -len("/__init__.py")]
    elif p.endswith(".py"):
        p = p[:-3]
    return p.replace("/", ".")


def resolve_relative_import(current_mod: str, is_init: bool, level: int, target: str | None) -> str | None:
    parts = current_mod.split(".")
    if not is_init:
        parts = parts[:-1]
    if level > 1:
        up = level - 1
        if up > len(parts):
            return target
        parts = parts[: len(parts) - up]
    if target:
        parts.extend(target.split("."))
    return ".".join(p for p in parts if p)


def analyze_python_file(path: Path, rel_path: str, known_roots: set[str]) -> dict:
    text = path.read_text(encoding="utf-8", errors="replace")
    lines = text.splitlines()
    loc = len(lines)
    mod_name = module_name_from_path(rel_path)
    is_init = path.name == "__init__.py"
    pkg = rel_path.split("/")[0] if "/" in rel_path else "<root>"

    info = {
        "path": rel_path,
        "module": mod_name,
        "package": pkg,
        "loc": loc,
        "docstring": "",
        "classes": [],
        "functions": [],
        "internal_imports": [],
        "external_imports": [],
        "parse_error": None,
    }

    try:
        tree = ast.parse(text, filename=rel_path)
    except SyntaxError as exc:
        info["parse_error"] = f"SyntaxError line {exc.lineno}: {exc.msg}"
        return info

    doc = ast.get_docstring(tree)
    if doc:
        info["docstring"] = " ".join(doc.strip().splitlines()[:2])[:220]

    internal_set: set[str] = set()
    external_set: set[str] = set()

    for node in tree.body:
        if isinstance(node, ast.ClassDef):
            methods = [
                {
                    "name": n.name,
                    "start_line": n.lineno,
                    "end_line": getattr(n, "end_lineno", n.lineno),
                    "is_async": isinstance(n, ast.AsyncFunctionDef),
                }
                for n in node.body
                if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef))
            ]
            bases = []
            for b in node.bases:
                try:
                    bases.append(ast.unparse(b))
                except Exception:
                    pass
            info["classes"].append(
                {
                    "name": node.name,
                    "bases": bases,
                    "start_line": node.lineno,
                    "end_line": getattr(node, "end_lineno", node.lineno),
                    "methods": methods,
                }
            )
        elif isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef)):
            info["functions"].append(
                {
                    "name": node.name,
                    "start_line": node.lineno,
                    "end_line": getattr(node, "end_lineno", node.lineno),
                    "is_async": isinstance(node, ast.AsyncFunctionDef),
                }
            )

    for node in ast.walk(tree):
        if isinstance(node, ast.Import):
            for alias in node.names:
                top = alias.name.split(".")[0]
                if top in known_roots or alias.name in known_roots:
                    internal_set.add(alias.name)
                else:
                    external_set.add(top)
        elif isinstance(node, ast.ImportFrom):
            if node.level and node.level > 0:
                resolved = resolve_relative_import(mod_name, is_init, node.level, node.module)
                if resolved:
                    internal_set.add(resolved)
            elif node.module:
                top = node.module.split(".")[0]
                if top in known_roots or node.module in known_roots:
                    internal_set.add(node.module)
                else:
                    external_set.add(top)

    info["internal_imports"] = sorted(internal_set)
    info["external_imports"] = sorted(external_set)
    return info


def main() -> None:
    py_paths: list[tuple[Path, str]] = []
    skill_md_paths: list[str] = []
    ts_js_paths: list[str] = []

    for root, dirs, files in os.walk(SRC):
        rel_root = Path(root).relative_to(SRC).as_posix()
        top = rel_root.split("/")[0] if rel_root != "." else ""
        if top in SKIP_TOP_DIRS:
            dirs[:] = []
            continue
        dirs[:] = [d for d in sorted(dirs) if d not in SKIP_TOP_DIRS]
        for f in sorted(files):
            p = Path(root) / f
            rel = p.relative_to(SRC).as_posix()
            if f.endswith(".py"):
                py_paths.append((p, rel))
            elif f == "SKILL.md":
                skill_md_paths.append(rel)
            elif f.endswith((".ts", ".tsx", ".js", ".mjs", ".mts")):
                ts_js_paths.append(rel)

    known_roots: set[str] = set()
    for _, rel in py_paths:
        if "/" in rel:
            known_roots.add(rel.split("/")[0])
        else:
            known_roots.add(rel[:-3])

    modules = [analyze_python_file(p, rel, known_roots) for p, rel in py_paths]

    # Build package adjacency matrix & module-level edges
    pkg_edges: Counter[tuple[str, str]] = Counter()
    pkg_stats: dict[str, dict] = defaultdict(lambda: {"files": 0, "loc": 0, "classes": 0, "functions": 0})
    mod_lookup = {m["module"]: m["path"] for m in modules}

    for m in modules:
        src_pkg = m["package"]
        pkg_stats[src_pkg]["files"] += 1
        pkg_stats[src_pkg]["loc"] += m["loc"]
        pkg_stats[src_pkg]["classes"] += len(m["classes"])
        pkg_stats[src_pkg]["functions"] += len(m["functions"])

        for imp in m["internal_imports"]:
            tgt_pkg = imp.split(".")[0]
            if tgt_pkg not in known_roots:
                tgt_pkg = "<root>"
            elif f"{tgt_pkg}.py" in [x["path"] for x in modules if x["package"] == "<root>"]:
                if "/" not in mod_lookup.get(tgt_pkg, ""):
                    tgt_pkg = "<root>"
            if tgt_pkg != src_pkg:
                pkg_edges[(src_pkg, tgt_pkg)] += 1

    # Inbound count per module
    inbound_counts: Counter[str] = Counter()
    for m in modules:
        for imp in m["internal_imports"]:
            inbound_counts[imp] += 1
            parts = imp.split(".")
            if len(parts) > 1:
                inbound_counts[".".join(parts[:-1])] += 1

    graph_payload = {
        "repo": "NousResearch/hermes-agent",
        "branch": "main",
        "summary": {
            "total_non_test_py_files": len(modules),
            "total_loc": sum(m["loc"] for m in modules),
            "total_classes": sum(len(m["classes"]) for m in modules),
            "total_top_functions": sum(len(m["functions"]) for m in modules),
            "total_skill_md_files": len(skill_md_paths),
            "total_ts_js_files": len(ts_js_paths),
            "parse_errors": sum(1 for m in modules if m["parse_error"]),
        },
        "packages": dict(sorted(pkg_stats.items(), key=lambda kv: -kv[1]["loc"])),
        "package_edges": [
            {"source": s, "target": t, "weight": w}
            for (s, t), w in pkg_edges.most_common()
        ],
        "skill_files": skill_md_paths,
        "ts_js_file_count": len(ts_js_paths),
        "modules": modules,
    }

    (DOCS / "hermes_dependency_graph.json").write_text(
        json.dumps(graph_payload, indent=2), encoding="utf-8"
    )

    # Write DOT graph
    dot_lines = [
        "digraph HermesAgentArchitecture {",
        '  rankdir=LR;',
        '  node [shape=box, style="rounded,filled", fillcolor="#F5F7FA", fontname="Inter"];',
        '  edge [fontname="Inter", fontsize=10];',
        "",
        "  // Top-level packages",
    ]
    for pkg, st in sorted(pkg_stats.items(), key=lambda kv: -kv[1]["loc"]):
        safe = re.sub(r"[^a-zA-Z0-9_]", "_", pkg)
        label = f"{pkg}\\n({st['files']} files, {st['loc']:,} LOC)"
        dot_lines.append(f'  {safe} [label="{label}"];')

    dot_lines.append("")
    dot_lines.append("  // Package import edges (weight >= 2)")
    for (s, t), w in pkg_edges.most_common():
        if w < 2:
            continue
        s_id = re.sub(r"[^a-zA-Z0-9_]", "_", s)
        t_id = re.sub(r"[^a-zA-Z0-9_]", "_", t)
        pen = min(4.0, 0.8 + w / 40.0)
        dot_lines.append(f'  {s_id} -> {t_id} [label="{w}", penwidth={pen:.2f}];')

    dot_lines.append("}")
    (DOCS / "hermes_dependency_graph.dot").write_text("\n".join(dot_lines), encoding="utf-8")

    # Write COMPLETE_MODULE_INVENTORY.md
    by_pkg: dict[str, list[dict]] = defaultdict(list)
    for m in modules:
        by_pkg[m["package"]].append(m)

    md: list[str] = [
        "# Hermes Agent Complete Module Inventory (100% Non-Test Python Coverage)",
        "",
        f"- **Repository:** `NousResearch/hermes-agent` (`main`)",
        f"- **Total Non-Test Python Files:** `{len(modules)}`",
        f"- **Total Python LOC:** `{sum(m['loc'] for m in modules):,}`",
        f"- **Total Classes:** `{sum(len(m['classes']) for m in modules):,}`",
        f"- **Total Top-Level Functions:** `{sum(len(m['functions']) for m in modules):,}`",
        f"- **Total `SKILL.md` Files:** `{len(skill_md_paths)}`",
        f"- **Total `.ts/.tsx/.js` Files (UI/TUI/Website/Tests-exempt):** `{len(ts_js_paths)}`",
        f"- **AST Parse Errors:** `{graph_payload['summary']['parse_errors']}`",
        "",
        "## Package Summary",
        "",
        "| Package | Python Files | Total LOC | Classes | Top-Level Functions |",
        "|---|---:|---:|---:|---:|",
    ]
    for pkg, st in sorted(pkg_stats.items(), key=lambda kv: -kv[1]["loc"]):
        md.append(f"| `{pkg}` | {st['files']} | {st['loc']:,} | {st['classes']} | {st['functions']} |")

    md.append("")
    md.append("## Top Cross-Package Dependencies")
    md.append("")
    md.append("| Source Package | Target Package | Import Edges |")
    md.append("|---|---|---:|")
    for (s, t), w in pkg_edges.most_common(45):
        md.append(f"| `{s}` | `{t}` | {w} |")

    for pkg, st in sorted(pkg_stats.items(), key=lambda kv: -kv[1]["loc"]):
        md.append("")
        md.append(f"## Package: `{pkg}` ({st['files']} files, {st['loc']:,} LOC)")
        md.append("")
        md.append("| File | LOC | Classes | Top Functions | Internal Imports |")
        md.append("|---|---:|---|---|---:|")
        for m in sorted(by_pkg[pkg], key=lambda x: x["path"]):
            cls_names = ", ".join(
                f"{c['name']}(L{c['start_line']}-{c['end_line']})" for c in m["classes"][:6]
            )
            if len(m["classes"]) > 6:
                cls_names += f" (+{len(m['classes']) - 6})"
            fn_names = ", ".join(
                f"{f['name']}(L{f['start_line']})" for f in m["functions"][:6]
            )
            if len(m["functions"]) > 6:
                fn_names += f" (+{len(m['functions']) - 6})"
            cls_names = cls_names.replace("|", "\\|") or "—"
            fn_names = fn_names.replace("|", "\\|") or "—"
            md.append(
                f"| `{m['path']}` | {m['loc']} | {cls_names} | {fn_names} | {len(m['internal_imports'])} |"
            )

    (DOCS / "COMPLETE_MODULE_INVENTORY.md").write_text("\n".join(md), encoding="utf-8")
    print(
        f"DONE: {len(modules)} py modules, {len(skill_md_paths)} skills, "
        f"{len(ts_js_paths)} ts/js files, {len(pkg_edges)} pkg edges"
    )


if __name__ == "__main__":
    main()
