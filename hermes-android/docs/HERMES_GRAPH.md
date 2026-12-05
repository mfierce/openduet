# Hermes Agent Complete Visual & Dependency Graphs

> **Repository Analyzed:** `NousResearch/hermes-agent` (`main`)  
> **AST Coverage:** `3,550` non-test Python files (`1,180,638` LOC, `4,124` classes, `40,855` functions, `0` parse errors), `185` `SKILL.md` files, `6,796` `.ts/.tsx/.js` files.  
> **Raw Graph Artifacts:** [hermes_dependency_graph.json](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/hermes_dependency_graph.json), [hermes_dependency_graph.dot](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/hermes_dependency_graph.dot), [COMPLETE_MODULE_INVENTORY.md](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/COMPLETE_MODULE_INVENTORY.md).

---

## 1. End-to-End Narrow-Waist Layered Topology

```mermaid
flowchart TD
    subgraph Surfaces["Entry Surfaces (Thin Frontends)"]
        CLI["cli.py + hermes_cli/ (943 files, 349,881 LOC)"]
        GW["gateway/ + plugins/platforms/* (440 + 306 files)"]
        TUI["tui_gateway/ + ui-tui/ (131 + 4 files)"]
        ACP["acp_adapter/ (22 files, 6,899 LOC)"]
        WEB["web/ + apps/desktop/"]
        CRON["cron/ Scheduler & Workers (69 files, 23,301 LOC)"]
    end

    subgraph Waist["Narrow-Waist Execution Core"]
        AUTH["SessionAuthority + ProfileScope (hermes_scope.py)"]
        AGENT["AIAgent Facade (run_agent.py, 14 mixins)"]
        LOOP["Turn Loop (agent/conversation_loop.py + turn_*.py)"]
        PROV["ProviderProfile Narrow Waist (providers/ + runtime_provider.py)"]
        TOOLS["ToolRegistry & Dispatch (tools/registry.py + tool_executor.py)"]
    end

    subgraph State["Persistence, Memory & Backends"]
        PERS["persistence/ + persistence_assembly.py (170 files, 54,682 LOC)"]
        MEM["Skills + Bounded Memory + Curator (skills/, agent/curator.py)"]
        SEC["ApprovalGate + ThreatPatterns + session_rules/ (42 + 18 files)"]
        TERM["terminal_backends/ + browser/ + speech/ (49 + 16 + 33 files)"]
    end

    CLI --> AUTH
    GW --> AUTH
    TUI --> AUTH
    ACP --> AUTH
    WEB --> AUTH
    CRON --> AGENT

    AUTH --> AGENT
    AGENT --> LOOP
    LOOP --> PROV
    LOOP --> TOOLS
    LOOP --> PERS
    LOOP --> MEM
    TOOLS --> SEC
    TOOLS --> TERM
    TOOLS --> PERS
```

---

## 2. AST Package Dependency Graph (Measured Import Edge Weights)

*(Edge counts extracted directly via Python AST analysis in [hermes_dependency_graph.json](file:///d:/D%20drive/bekar/New%20folder%20(4)/openduet%20final/hermes-android/docs/hermes_dependency_graph.json).)*

```mermaid
flowchart LR
    hermes_cli["hermes_cli (943 files)"]
    agent["agent (524 files)"]
    gateway["gateway (440 files)"]
    plugins["plugins (306 files)"]
    tools["tools (267 files)"]
    persistence["persistence (170 files)"]
    tui_gateway["tui_gateway (131 files)"]
    cron["cron (69 files)"]
    terminal_backends["terminal_backends (49 files)"]
    approval["approval (42 files)"]
    session_rules["session_rules (18 files)"]
    providers["providers (3 files)"]
    root["<root> (34 files)"]

    hermes_cli -->|"668"| agent
    gateway -->|"489"| hermes_cli
    hermes_cli -->|"467"| root
    agent -->|"450"| hermes_cli
    gateway -->|"417"| agent
    hermes_cli -->|"287"| gateway
    plugins -->|"248"| gateway
    gateway -->|"234"| persistence
    tui_gateway -->|"218"| hermes_cli
    hermes_cli -->|"194"| tools
    plugins -->|"186"| hermes_cli
    tui_gateway -->|"180"| agent
    tools -->|"172"| agent
    agent -->|"169"| tools
    agent -->|"163"| root
    plugins -->|"139"| agent
    plugins -->|"77"| providers
    tools -->|"72"| terminal_backends
    cron -->|"63"| hermes_cli
    gateway -->|"57"| approval
    persistence -->|"57"| session_rules
    agent -->|"55"| session_rules
    tools -->|"34"| approval
    agent -->|"35"| providers
```

---

## 3. `AIAgent` Multi-Turn ReAct Execution Sequence

```mermaid
sequenceDiagram
    actor User
    participant Surface as Surface / SessionAuthority
    participant Agent as AIAgent (run_agent.py + conversation_loop.py)
    participant Prompt as PromptBuilder / PromptCache
    participant Comp as Preflight / ContextCompressor
    participant Provider as LlmRouter (Chat/Responses/Anthropic)
    participant Tools as ToolExecutor + ApprovalGate
    participant DB as persistence/ (SQLite + WAL)

    User->>Surface: Send user message
    Surface->>Agent: run_conversation(user_message)
    Agent->>Prompt: build_system_prompt_parts() (stable -> context -> volatile)
    Note over Prompt,DB: Frozen on SessionRecord; never mutated mid-session
    Agent->>DB: Ensure session row + persist user message
    loop While budget.remaining > 0
        Agent->>Comp: run_preflight_gate() (prune old tool results / 50% threshold)
        alt Threshold exceeded or Overflow error
            Comp->>DB: Summarize middle turns -> archive & commit compaction
        end
        Agent->>Provider: perform_api_call(frozen_system, sanitized_api_messages, sorted_tools)
        alt Transient 429/5xx/Auth failure
            Provider->>Provider: Credential pool rotation -> try_activate_fallback()
        end
        Provider-->>Agent: Stream deltas + normalized assistant message
        Agent->>DB: Persist assistant message + token usage
        alt response has tool_calls
            Agent->>Tools: _plan_tool_batch_segments() (parallel reads vs sequential barriers)
            Tools->>Tools: Arg coerce/validate -> ApprovalGate -> Execute -> LoopGuard
            Tools-->>Agent: Ordered tool result messages
            Agent->>DB: Append tool rows (+ drain any pending /steer user row)
        else Final text response
            Agent->>DB: Finalize turn + spawn background review fork (if due)
            Agent-->>Surface: ConversationResult
        end
    end
    Surface-->>User: Render final response
```

---

## 4. Prompt Cache Freeze & Context Compression State Machine

```mermaid
stateDiagram-v2
    [*] --> SessionStart: New Session
    SessionStart --> PromptFrozen: Build 3-tier system prompt (stable -> context -> volatile)
    PromptFrozen --> ActiveTurn: Hash & persist snapshot to state.db

    ActiveTurn --> ActiveTurn: Normal turns reuse byte-identical system prompt
    ActiveTurn --> SkillsDeltaNote: Mid-session skill change -> inject one-shot user note
    SkillsDeltaNote --> ActiveTurn: Prefix cache preserved!

    ActiveTurn --> MicroPrune: Preflight pressure rising
    MicroPrune --> ActiveTurn: Truncate old tool results (>protect_last_n)

    ActiveTurn --> FullCompaction: >=50% context (or 85% gateway / HTTP overflow)
    FullCompaction --> AuxSummarize: Summarize middle turns (head + tail protected)
    AuxSummarize --> ExtractiveFallback: Aux stream stalled / cooldown active
    AuxSummarize --> RebuildBoundary: Aux summary succeeded
    ExtractiveFallback --> RebuildBoundary: Deterministic fallback summary
    RebuildBoundary --> PromptFrozen: Sanctioned cache break + child lineage row / compaction count++
```

---

## 5. Tool Dispatch, Arg Validation, Checkpoint & Approval Gate Flow

```mermaid
flowchart TD
    Calls["Assistant tool_calls[]"] --> Dedup["Deduplicate (name, canonical_args) & uniquify IDs (_dN)"]
    Dedup --> Seg["Segment Planner (_plan_tool_batch_segments)"]
    Seg -->|"Read-only / distinct file paths"| Par["Parallel Segment (ThreadPool / Coroutines)"]
    Seg -->|"Shell, memory, skills, cron, delegate, overlapping paths"| Seq["Sequential Barrier"]

    Par --> Val["Coerce stringified args + Validate required schema keys"]
    Seq --> Val

    Val --> Inline{"INLINE_TOOL_EXECUTORS?"}
    Inline -->|"Yes (todo, memory, session_search, delegate_task, clarify)"| ExecInline["Execute directly with live agent state"]
    Inline -->|"No"| Gate{"ApprovalGate (ASK / SMART / YOLO)"}

    Gate -->|"Hardline block / User DENY"| Denied["Return synthetic denial result (never mutates prompt)"]
    Gate -->|"Allowed"| Mut{"Mutates workspace file?"}
    Mut -->|"Yes"| Snap["CheckpointManager snapshot before write"]
    Mut -->|"No"| RunTool["Invoke tool handler (terminal / web / browser / MCP)"]
    Snap --> RunTool

    ExecInline --> Guard["LoopGuard & Stall Stubbing (3 warn, 5 halt, ABAB cycle check)"]
    RunTool --> Guard
    Guard --> Cap["Cap/Spill oversized outputs + Wrap untrusted web text"]
```

---

## 6. SQLite Persistence Entity-Relationship Diagram

```mermaid
erDiagram
    SESSIONS ||--o{ MESSAGES : contains
    SESSIONS ||--o{ TODOS : tracks
    SESSIONS ||--o{ CHECKPOINTS : snapshots
    SESSIONS ||--o| SESSIONS : "parent_session_id (compression lineage)"
    MESSAGES ||--o{ MESSAGES_FTS : indexes
    CRON_JOBS ||--o{ CRON_RUNS : executes
    APPROVAL_RULES }o--|| SESSIONS : "profile-scoped allowlist"

    SESSIONS {
        string id PK
        string profile_name
        string title
        string model
        string provider_id
        string system_prompt_snapshot
        string system_prompt_hash
        string skills_fingerprint
        string tool_schema_hash
        string parent_session_id FK
        int compaction_count
        int total_input_tokens
        int total_output_tokens
        int cache_read_tokens
        int cache_write_tokens
    }
    MESSAGES {
        string id PK
        string session_id FK
        int seq
        string role
        string content
        string reasoning
        string tool_calls_json
        string tool_call_id
        string tool_name
        int is_compaction_summary
    }
    CRON_JOBS {
        string id PK
        string profile_name
        string name
        string cron_expression
        string prompt
        int enabled
        long next_run_at
    }
    CRON_RUNS {
        string id PK
        string job_id FK
        string session_id
        string status
        string summary
    }
```

---

## 7. Self-Improving Skills & Memory Learning Loop

```mermaid
flowchart LR
    Chat["Live Conversation Turns"] --> ToolUse["Tool Executions & Solved Workflows"]
    ToolUse -->|"Every N turns or user intent"| Curate["skill_manage(create/patch) + memory(add/replace)"]
    Curate --> Scan["PromptScanner / skills_guard Threat & Exfil Scan"]
    Scan -->|"Safe"| Disk["Profile Disk: skills/<slug>/SKILL.md + MEMORY.md + USER.md"]
    Scan -->|"Blocked"| Reject["Reject write & report finding"]

    Disk -->|"Same Session"| Delta["SkillsIndexDelta (one-shot user note; frozen prompt safe)"]
    Disk -->|"Next Session or /skills --now"| Frozen["PromptBuilder Tier-3 Snapshot (<available_skills> + Memory)"]
    Frozen --> Progressive["Model scans index -> calls skill_view(name) on demand"]
    Progressive --> Chat
```

---

## 8. Cron Scheduler & Delivery State Machine

```mermaid
stateDiagram-v2
    [*] --> Scheduled: CronJob created (5-field expr -> next_run_at)
    Scheduled --> DueCheck: Ticker / WorkManager sweep (15m + exact trigger)
    DueCheck --> Scheduled: Not due or disabled
    DueCheck --> PromptScan: Due (now >= next_run_at)
    PromptScan --> Blocked: Injection / exfil pattern detected
    PromptScan --> Running: Prompt safe -> launch isolated AIAgent (ProfileScope)
    Running --> Succeeded: Assistant reply completed
    Running --> Failed: Provider or tool error
    Blocked --> AdvanceNext: Log CronRunRecord
    Succeeded --> Deliver: Post Android Notification + File in Inbox
    Failed --> AdvanceNext: Log error summary
    Deliver --> AdvanceNext: Record run & update last_run_at
    AdvanceNext --> Scheduled: Compute next_run_at from CronExpression
```

---

## 9. Serverless On-Device Android Harness Architecture (`hermes-android/android-harness`)

```mermaid
flowchart TD
    subgraph UI["Jetpack Compose Material 3 UI (:app)"]
        ChatUI["ChatScreen (Markdown, Reasoning, Tool Capsules, Approval Sheet, Slash Palette)"]
        SessUI["SessionsScreen (FTS4 Search, Resume, JSONL Share)"]
        KnowUI["KnowledgeScreen (Skills, MEMORY/USER/SOUL, Workspace + Checkpoints)"]
        CronUI["AutomationsScreen (Jobs, Run Now, Inbox)"]
        SetUI["SettingsScreen (Profiles, Providers, Approval Mode, Toolsets, MCP, Diagnostics)"]
    end

    subgraph Runtime["HermesAppRuntime (:app) + :hermes-core (Pure Kotlin JVM)"]
        Scope["ProfileScope & ProfileManager (Strict per-profile dirs)"]
        Core["AIAgent + LoopGuard + MessageSanitizer + PromptBuilder (Frozen Cache)"]
        Comp["ContextCompressor + ToolResultPruner"]
        Auth["AndroidProfileVault (Keystore AES-GCM) + ApprovalGate + ThreatPatterns"]
        LLM["OpenAiCompatLlmClient (SSE) + AnthropicLlmClient (cache_control) + LlmRouter"]
        Tools["ToolRegistry (23 core + 5 Android tools + dynamic MCP HTTP)"]
    end

    subgraph AndroidOS["100% On-Device Android Execution (Zero Server)"]
        SQLite["AndroidSqliteSessionStore (WAL + FTS4 + LIKE fallback)"]
        Shell["AndroidTerminalBackend (/system/bin/sh Toybox + WebView V8 JS runner)"]
        Browser["AndroidBrowserAgent (VirtualDisplay + ImageReader + Shadow-DOM Refs)"]
        Work["WorkManager HermesCronWorker + HermesForegroundService"]
    end

    UI --> Runtime
    Runtime --> Scope
    Runtime --> Core
    Core --> Comp
    Core --> Auth
    Core --> LLM
    Core --> Tools
    Runtime --> SQLite
    Tools --> Shell
    Tools --> Browser
    Tools --> SQLite
    Work --> Core
    Work --> SQLite
```
