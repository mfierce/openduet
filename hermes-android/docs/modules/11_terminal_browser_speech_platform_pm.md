# Subsystem 11: Terminal Backends, Browser Automation, Speech, Platform Abstraction, Package Manager & Compatibility Utilities

> **Scope:** Authoritative architectural manual and serverless Android Kotlin port blueprint covering seven foundational execution/runtime packages in `hermes-agent-src`:
> 1. `terminal_backends/` (Sandboxed shell execution & background process lifecycle)
> 2. `browser/` (Chromium/Lightpanda/cloud launcher, CDP supervisor, real-profile read-only cookie/login adapters)
> 3. `speech/` (TTS synthesis + streaming, STT transcription + chunking/streaming, terminal voice mode, WebRTC live, wake word)
> 4. `hermes_platform/` (Host hardware/OS/runtime facts, three-tier resolver protocol, app declarations)
> 5. `pm/` (Hermes isolated toolchain & dependency manager, atomic `venv` generations, Termux `bionic` `.deb` payload resolver)
> 6. `utils/` (SSRF-safe HTTP backends, atomic filesystem primitives, text/path sanitization, proxy normalization)
> 7. `hermes_agent/` (Backward-compatibility `sys.meta_path` package relocation shims)
>
> **Companion docs:** `hermes_platform/AGENTS.md`, `pm/AGENTS.md`, `website/docs/developer-guide/terminal-environment-plugin.md`, `website/docs/developer-guide/browser-supervisor.md`, `website/docs/developer-guide/streaming-tts.md`.

---

## 1. Overview & Role in Hermes Narrow-Waist Architecture

Hermes separates the **agent cognitive/tool loop** from **OS, execution environment, browser, audio, and packaging substrate**. Subsystem 11 sits beneath the `tools/` layer and acts as Hermes's hardware, OS, sandbox, media, and dependency narrow-waist:

| Layer | Role in Hermes | Narrow-Waist Boundary |
|---|---|---|
| `terminal_backends/` | Unified shell execution (`BaseEnvironment`), remote/local sandbox lifecycle, secret/credential isolation, streaming TCP port relays, and persistent background process tracking (`ProcessRegistry`). | `TerminalEnvironmentProvider` / `BaseEnvironment` (`execute()`, `cleanup()`, `start_process()`, `attach_process()`, `stop_process()`, `stop_idle()`) + `ScopedEnvironment` (`SandboxIdentity(tenant, agent)`). |
| `browser/` | Session routing across Chrome DevTools Protocol (CDP), cloud providers (`Browserbase`/`Cloudflare`), local real-profile cookie/login snapshots, Xvnc desktop isolation (`session_sandbox`), Lightpanda, and Chromium; plus persistent `CDPSupervisor` telemetry. | Per-task session key (`get_or_create_session`, `_create_session_for_key`) and `SUPERVISOR_REGISTRY.capture(task_id) -> CapturedCDP` attachment contract. |
| `speech/` | Modular Text-to-Speech (batch + 4-stage streaming PCM), Speech-to-Text (cloud + local + WebSocket streaming + FFmpeg duration chunking), interactive terminal voice mode + barge-in detector, WebRTC `gpt-live`, and wake-word detection. | `StreamingTTSProvider`, normalized STT envelope (`_ok_result`/`_error_result`), `AudioDeliveryProfile`, and `StreamingSession`. |
| `hermes_platform/` | Single source of truth for OS/CPU/GPU/RAM/Termux/WSL/container detection (`hermes_platform.host`) and passive/in-process/probed dependency discovery (`Resolver` three-tier protocol). | Immutable `@functools.cache` host queries (`no env var` rule) and `Declaration` / `Resolution` descriptors; forbids ad-hoc `shutil.which` outside `hermes_platform/`. |
| `pm/` |hermes-owned relocatable toolchain & isolated Python venv generator (`uv`, Python builds, Termux `linux-arm64-bionic` `.deb` runtime libraries, node/pnpm, Nix store admission). | Isolated worker protocol (`pm.client` -> `pm.worker`), atomic generation switching, and `hermes pm` CLI. |
| `utils/` | Cross-cutting safety primitives: DNS-pinned anti-SSRF HTTP transport, atomic temp+fsync+rename writes, private `O_NOFOLLOW` spill files, path containment, Unicode tag/ANSI stripping, proxy URL sanitization. | Zero-dependency or leaf-level pure helpers imported across all subsystems. |
| `hermes_agent/` | Legacy import-path preservation across major package moves (`tools.environments` -> `terminal_backends`, `tools.browser_*` -> `browser.*`, `tools.tts_*`/`voice_*` -> `speech.*`, etc.). | `sys.meta_path` `MetaPathFinder` installed on package import. |

For an upcoming **100% serverless Android Kotlin harness** (`hermes-android` / OpenDuet `SandboxExecutor` + `BrowserAgent`), Subsystem 11 exhibits the sharpest split in the entire codebase:
- Pure algorithmic logic, cloud HTTP/WebSocket streaming contracts, SSRF defenses, credential scrubbing, output truncation/spill, and VAD/barge-in math **translate cleanly 1:1 to Kotlin**.
- OS-process spawning against host toolchains (`docker`, `modal`, `daytona`, `vercel_sandbox`, `ssh`, `iron-proxy`, `systemd` scopes, desktop Chromium/Xvnc launch, Keychain cookie/login autofill, `uv`/`pnpm`/Termux `.deb` `pm` generation management, and `sys.meta_path` shims) are **server/desktop-only** and must be replaced by Android-native sandboxes (`WebView`, `AudioTrack`/`AudioRecord`, `TextToSpeech`, `OkHttp`, `EncryptedSharedPreferences`/Keystore, and Gradle/APK bundling).

---

## 2. Complete Module Coverage Table

*(Compiled from direct source inspection and package layout in `hermes-agent-src/`.)*

### 2.1 `terminal_backends/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `terminal_backends/environment.py` (`898` LOC) | Abstract execution contract, bash session-snapshot wrapper, interrupt/timeout wait loop, bounded base64 `fetch_file`. | `BaseEnvironment` (`L209-898`), `init_session` (`L394-421`), `_wait_for_process` (`L501-606`), `execute` (`L685-825`), `fetch_file` (`L308-336`), `shell_state_scope` (`L78`), `EnvironmentConnectionError` (`L95-109`), `FileFetchError` (`L87-88`) |
| `terminal_backends/environment_output.py` (`676` LOC) | Bounded 40%/60% output collector with 5M char disk spill, inline secret scrubber, holdback/watch, select/NamedPipe drainers. | `_BoundedOutputCollector` (`L42-351`), `RawTextWatch` (`L34-39`), `ProcessHandle` (`L459-471`), `_ThreadedProcessHandle` (`L474-528`), `_drain_stdout` (`L532`), `_drain_fd_select` (`L587`), `_pipe_stdin` (`L400`) |
| `terminal_backends/environment_session_env.py` (`369` LOC) | Pure bash command/env/cwd/PIPESTATUS wrapper scripts and secret FD handoff bash snippets. | `_secret_fd_token` (`L60`), `_secret_gen_token` (`L64`), `_cwd_marker` (`L79`), `_snapshot_bootstrap_script`, `_wrap_command_script`, `_secret_handoff_snippet`, `_cd_with_fallback`, `_eval_capturing_pipestatus` |
| `terminal_backends/environment_processes.py` (`184` LOC) | Remote/long-lived service wrapper using `/bin/sh -c` PID + `/proc/$$/stat` start-time pidfiles. | `LongLivedProcessMixin` (`start_process`, `attach_process`, `stop_process`, `stop_all_processes`) |
| `terminal_backends/local.py` (`1745` LOC) | Host bash spawn-per-call with MSYS/Windows path translation, Git-Bash >8KB command staging, systemd transient scopes, process-group cleanup. | `LocalEnvironment` (`L1418-1745`), `_PendingPosixGroupKill` (`L1071-1080`), `cleanup_terminal_temp_cache` (`L74`), `_msys_to_windows_path` (`L150`), `_windows_to_msys_path` (`L184`) |
| `terminal_backends/local_env_policy.py` (`693` LOC) | Pure allow/block data & predicates scrubbing Hermes provider/adapter secrets from child processes. | `_secret_source_bootstrap_env` (`L77`), `_build_provider_env_blocklist` (`L94`), `_build_adapter_secret_env` (`L133`), `_home_adapter_secret_env` (`L172`) |
| `terminal_backends/local_secret_handoff.py` (`193` LOC) | In-memory pipe/FD handoff (`_MAX_HANDOFF_BYTES=16MB`, `_PENDING_KEPT=8`) preserving exported shell secrets across `bash -c` calls. | `SecretHandoff` |
| `terminal_backends/docker.py` (`1394` LOC) | Hardened Docker sandbox (`cap-drop=ALL`, `--pids-limit`, `--shm-size`, s6 `/init` detection, label reuse, orphan cleanup). | `DockerEnvironment` (`L640-1394`), `_normalize_forward_env_names` (`L60`), `_sanitize_label_value` (`L101`), `_container_identity` (`L120`) |
| `terminal_backends/docker_egress.py` (`150` LOC) | Container egress HTTP proxy (`iron-proxy`) wiring with CA trust & fake placeholder tokens. | `_CONTAINER_CA`, `iron-proxy` setup helpers |
| `terminal_backends/docker_ownership.py` (`313` LOC) | Reclaims root-owned files created by container back to host UID. | Ownership handback helpers |
| `terminal_backends/ssh.py` (`368` LOC) | Remote SSH sandbox with ControlMaster sockets (`sun_path` budget), per-`SendEnv` hashing, tar bulk sync. | `SSHEnvironment` (`L91-368`), `_ensure_ssh_available` (`L32`), `_open_control_dir` (`L64`) |
| `terminal_backends/modal.py` (`444` LOC) | Direct Modal cloud SDK backend with async-to-sync loop thread, client singleflight, `modal_snapshots.json` persistence. | `ModalEnvironment` (`L266-444`), `_AsyncWorker` (`L104-134`), `_ClientFlight` (`L145-155`), `_ClientBuildError` (`L258-263`) |
| `terminal_backends/managed_modal.py` (`204` LOC) | Hosted tool-gateway-backed Modal sandbox overriding `execute()` cleanly without credential file mounts. | `ManagedModalEnvironment` (`L45-204`), `_TERMINAL_EXEC_STATUSES` (`L25`) |
| `terminal_backends/daytona.py` (`217` LOC) | Daytona cloud sandbox backend with pause/resume filesystem persistence and `FileSyncManager`. | `DaytonaEnvironment` (`L24-217`) |
| `terminal_backends/vercel_sandbox.py` (`424` LOC) | Vercel Sandbox backend with transient retry, snapshot create/restore, and `write_files` bulk sync. | `VercelSandboxEnvironment` (`L157-424`), `_retry_vercel_call` (`L93`), `_is_terminal` (`L152`) |
| `terminal_backends/backends.py` (`432` LOC) | Config-to-kwarg builders, requirement validation, hosted & plugin backend routing. | `terminal_backend_unavailable_reason` (`L46`), `_ENV_BUILDERS`, `_SANDBOX_ROWS`, `_BACKEND_SPECS`, `_build_hosted_env`, `_build_plugin_env` |
| `terminal_backends/config.py` (`317` LOC) | Scope-aware `TERMINAL_*` reads, container CWD sanitization, SSH home coercion, host-mount path translation. | `home_profile_name` (`L51`), `profile_container_key` (`L76`), `coerce_ssh_remote_cwd`, `translate_mounted_host_path` |
| `terminal_backends/terminal_scope.py` (`313` LOC) | Per-profile/deferred terminal policy enforcement (`DeferredTerminalPolicy`, refusals). | `DeferredTerminalPolicy`, `TerminalPolicyRefusal`, `TerminalPolicyUnavailable`, `build_profile_terminal_scope` |
| `terminal_backends/hosted_scope.py` (`366` LOC) | Multi-tenant hosted isolation (`SandboxIdentity(tenant, agent)`), handle visibility, `ScopedEnvironment`, `ScopedPipe`. | `SandboxIdentity` (`L43-52`), `ProcessRef` (`L56-60`), `ProcessStream` (`L64-71`), `ScopedEnvironment` (`L197-278`), `ScopedPipe` (`L288-366`), `CrossAgentHandleRefused` (`L33-34`) |
| `terminal_backends/lifecycle.py` (`406` LOC) | Task-keyed env cache, idle reaping (`stop_idle`), active call guard, atexit & async teardown drainers. | `_create_configured_env` (`L30`), `_cleanup_env` (`L49`), `_teardown_env` (`L85`), `ensure_task_env`, `cleanup_all_environments` |
| `terminal_backends/file_sync.py` (`520` LOC) | Rate-limited (5s) host<->remote Hermes skill/file sync and `2GiB` `sync_back` tarball extraction. | `FileSyncManager` (`L192-520`), `iter_sync_files` (`L132`), `_sync_back_max_bytes` (`L69`) |
| `terminal_backends/credential_files.py` (`452` LOC) | Fail-closed passthrough registry for Google OAuth token/client-secret files into Docker/Modal/SSH. | `register_credential_file` (`L120`), `_is_mountable_service_token` (`L71`), `_read_guard_allows_mount` (`L95`) |
| `terminal_backends/streams.py` (`160` LOC) | `exec_prefix` builders (`docker exec`, `ssh`, plugin hooks) and in-sandbox Python `_TCP_RELAY` streamer. | `exec_prefix`, `remote_argv`, `_TCP_RELAY` |
| `terminal_backends/sudo.py` (`569` LOC) & `sudo_askpass.py` (`372` LOC) | Per-scope sudo password cache, sudo rewrite, askpass delivery prologue & option parser. | `build_prologue` (`L133`), `fill_timeout_token` (`L149`), `sudo_command_words` (`L251`), `get_sudo_prompt_command` (`L38`) |
| `terminal_backends/workspace_paths.py` (`407` LOC) | Task-aware workspace CWD resolution, `~` expansion in containers, host/sandbox divergence warnings. | `_expand_tilde` (`L32`), `_expand_sandbox_tilde` (`L55`), `container_backend_for_task` (`L111`) |
| `terminal_backends/conformance.py` (`607` LOC) | Hosted-scope conformance test harness (`RecordingSandboxEnvironment`, `RecordingSandboxProvider`). | `hosted_scope_for` (`L48`), `RecordingSandboxEnvironment` (`L62-121`), `RecordingSandboxProvider` (`L124-147`) |
| `terminal_backends/process_registry.py` (`2190` LOC) + `process_registry_checkpoint.py` (`176` LOC) + `process_registry_termination.py` (`191` LOC) | Background process table, output-log buffering, regex watch triggers, completion queue, PID-start-time safe termination, crash-recovery checkpoints. | `ProcessSession` (`L125-238`), `ProcessRegistry` (`L265-2148`), `ProcessCheckpointMixin` (`L15`), `ProcessTerminationMixin` (`L19`) |

*(Additional small helpers in `terminal_backends/`: `env_var_helpers.py`, `remote_common.py`, `process_registry_env_scope.py`, `process_registry_output_log.py`, `process_registry_ownership.py`, etc. sit alongside the modules above.)*

### 2.2 `browser/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `browser/session.py` (`395` LOC) | Session lookup/routing, inactivity janitor, orphan PID reaping, real-profile/local/cloud fallback arbitration. | `DEFAULT_SESSION_INACTIVITY_TIMEOUT`, `BROWSER_ORPHAN_REAP_INTERVAL = 300`, `_create_session_for_key` (`L279-292`) |
| `browser/session_cloud.py` (`284` LOC) | Cloud browser provisioning (Browserbase/Cloudflare), retry/fallback gates. | `_create_cloud_session_or_fallback` |
| `browser/session_cdp.py` (`159` LOC) | External CDP endpoint validation and attachment. | CDP override attachment helpers |
| `browser/session_sandbox.py` (`266` LOC) | Desktop Bot/sandbox isolation (Xvnc display + virtual audio/profile isolation). | Sandbox display & profile launcher |
| `browser/session_real_profile.py` (`238` LOC) | User's real Chromium/Chrome profile copy + consent + `real_profile_cdp`. | `real_profile_cdp`, `real_profile_copy_dir` |
| `browser/session_lifecycle.py` (`370` LOC) | Process-wide cleanup hooks, session close/release refcounting, atexit teardown. | Session close & registry teardown |
| `browser/desktop_profile.py` (`108` LOC) | Shared bot desktop Chromium user-data-dir locking and path resolution. | Bot desktop profile helpers |
| `browser/launcher.py` (`750` LOC) | Chromium binary discovery, flags (`--headless`, userns/AppArmor checks, `/dev/shm`), CDP readiness poll, SingletonLock cleanup. | Chromium launcher & readiness helpers |
| `browser/launcher_holders.py` (`211` LOC) | Cross-process shared Chromium reference-counting via file locks, PID start-times, and Linux PID-namespace/boot tags. | `ns_identity` (`L40-48`), `ns_tag` (`L51-54`), `nt_lock_failure` (`L72-79`), `_lock_posix` (`L99`) |
| `browser/lightpanda.py` (`379` LOC) | Lightweight headless Zig/WebKit-based Lightpanda browser subprocess + CDP bridge. | Lightpanda launcher |
| `browser/supervisor.py` (`688` LOC) | Persistent raw WebSocket CDP monitor tracking JS dialogs, frames/OOPIFs, download/network/console state across reconnects. | `CDPSupervisor` (`L101-606`), `_SupervisorRegistry` (`L609-682`), `SUPERVISOR_REGISTRY` (`L685`), `MAX_POST_ATTACH_RECONNECT_FAILURES = 5` (`L41`) |
| `browser/supervisor_dialogs.py` (`307` LOC) | Dual native `Page.javascriptDialogOpening` + Browserbase XHR bridge (`hermes-dialog-bridge.invalid`) dialog queue & auto/manual policy. | `DIALOG_BRIDGE_HOST = "hermes-dialog-bridge.invalid"` (`L61`), `DEFAULT_DIALOG_POLICY = "must_respond"` (`L52`), `RECENT_DIALOGS_MAX = 20` (`L57`) |
| `browser/supervisor_frames.py` (`170` LOC) | Bounded iframe & OOPIF `Target.setAutoAttach` tree tracker. | `FRAME_TREE_MAX_ENTRIES = 30` (`L20`), `FRAME_TREE_MAX_OOPIF_DEPTH = 2` (`L21`) |
| `browser/supervisor_capture.py` (`161` LOC) | Immutable `CapturedCDP` state snapshot (`pending_dialogs`, `recent_dialogs`, `frame_tree`) taken atomically for tools. | `CapturedCDP`, `capture()` |
| `browser/real_profile_logins.py` (`337` LOC) | Decryption-free saved-login metadata SQLite read (`Login Data`) + exact-origin CDP autofill password resolution. | `read_login_metadata` (`L66`), `login_data_present` (`L60`), `_login_data_paths` (`L52`) |

### 2.3 `speech/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `speech/audio_container.py` (`56` LOC) | Magic-byte container sniffer (`ogg`, `wav`, `flac`, `mp3`, `mp4`/`m4a`). | Container sniffers (`sniff_container`) |
| `speech/command_provider.py` (`200` LOC) | External CLI TTS/STT subprocess provider adapter. | Subprocess provider runner |
| `speech/synthesis/providers.py` (`617` LOC) | Unified batch TTS router (ElevenLabs, OpenAI, Gemini, xAI, Edge, Piper, Sherpa-ONNX, macOS `say`). | Batch TTS provider dispatch |
| `speech/synthesis/streaming.py` (`556` LOC) | Sentence chunking (`SentenceChunker`), 16 MiB cap, live SSE/WS streaming PCM providers, priority chain. | `_PROVIDER_PRIORITY` (`L171`), `_STREAM_SENTENCE_BYTE_CAP` (`L29`), `SentenceChunker` (`L75-117`), `StreamingTTSProvider` (`L120-144`) |
| `speech/synthesis/speaker.py` (`408` LOC) | Local audio playback (`sounddevice.OutputStream`, OS players `afplay`/`paplay`/`aplay`) and streaming consumer. | Streaming speaker consumer |
| `speech/synthesis/delivery.py` (`300` LOC) | Channel-specific `AudioDeliveryProfile`, Opus voice-note transcode args, per-provider text max length. | `PROVIDER_MAX_TEXT_LENGTH` (`L47-58`), `AudioDeliveryProfile` (`L112-122`), `_OPUS_VOICE_ARGS` (`L105-107`) |
| `speech/synthesis/local.py` (`195` LOC) | Offline local TTS backends (Piper, Sherpa-ONNX, OS engines). | Local synthesizers |
| `speech/synthesis/openai_compatible.py` (`219` LOC) | Custom OpenAI-compatible HTTP TTS endpoints. | OpenAI-compatible adapter |
| `speech/synthesis/text_normalize.py` (`300` LOC) | Markdown/URL/code stripping & spoken-text normalization (`prepare_spoken_text`). | `prepare_spoken_text` |
| `speech/transcription/transcriber.py` (`605` LOC) | Top-level STT orchestrator routing to cloud, local, or command providers with normalized envelopes. | `_ok_result`, `_error_result`, top-level `transcribe` facade |
| `speech/transcription/cloud.py` (`484` LOC) | Cloud STT clients (OpenAI, Groq, DeepInfra, Mistral Voxtral `<asr_text>` strip, xAI, ElevenLabs). | `_with_openai_client` (`L42-82`), `_transcribe_groq` (`L99`), `_ASR_TEXT_RE` (`L32-34`) |
| `speech/transcription/local.py` (`344` LOC) | Offline `faster-whisper` and `whisper.cpp` subprocess transcription. | Local STT drivers |
| `speech/transcription/streaming.py` (`543` LOC) | Live 16 kHz PCM linear resampler & WebSocket/realtime STT clients (`openai`, `xai`, `elevenlabs`). | `INPUT_RATE = 16000` (`L41`), `STREAMING_PROVIDERS` (`L44`), `Resampler` (`L51-84`), `StreamingSession` (`L87-177`) |
| `speech/transcription/chunking.py` (`157` LOC) | `ffprobe`/`ffmpeg` split for oversized audio files exceeding provider duration/byte limits. | Audio chunker |
| `speech/voice/mode.py` (`~1430` LOC) | Interactive CLI voice loop: `AudioRecorder` (PortAudio), `TermuxAudioRecorder` (`termux-api`), `_BargeDetector`. | `TermuxAudioRecorder` (`L590-661`), `AudioRecorder` (`L664-932`), `_BargeDetector` (`L1335-1407`), `PLAYBACK_MIN_TRIGGER = 1500.0` (`L1308`) |
| `speech/voice/live.py` (`186` LOC) | WebRTC `gpt-live` realtime SDP/offer audio bridge. | WebRTC live session bridge |
| `speech/wake_word/engines.py` (`281` LOC) | Wake-word detection engines (`openwakeword`, `sherpa-onnx` keyword spotter). | Wake-word engines |
| `speech/wake_word/listener.py` (`~750` LOC) | Background mic listener driving wake-word detection + handoff into voice mode. | Wake-word listener loop |

### 2.4 `hermes_platform/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `hermes_platform/host/facts.py` (`461` LOC) | `@functools.cache` OS/CPU/RAM/GPU/TTY probes with zero env var reads. | `native_arch`, `cpu_model`, `cpu_vendor` (`_ARM_IMPLEMENTERS`), `ram_total_bytes`, `gpu_class`, `nvidia_gpus`, `interactive_session` |
| `hermes_platform/host/runtime.py` (`69` LOC) | Detects Termux (`PREFIX`/`TERMUX_VERSION`), WSL (`/proc/version`), and containers (`mountinfo`, cgroup, sentinel files). | `is_termux`, `is_wsl`, `is_container` |
| `hermes_platform/host/summary.py` (`173` LOC) | Compact summary + account (`pwd`/`GetUserNameExW`) and locale (`CFLocale`/Win32/`locale.conf`) lookup. | `summary`, `_account`, `_locale` |
| `hermes_platform/host/products.py` (`57` LOC) | NVIDIA N1X/DGX Spark/RTX Spark PCI classification. | `is_nvidia_n1x_pci_id`, `classify_nvidia_platform` |
| `hermes_platform/host/cuda_driver.py` (`59` LOC) | Pure `ctypes` `nvcuda.dll`/`libcuda.so.1` driver version + compute capability probe. | `cuDriverGetVersion`, `cuDeviceGetAttribute` wrappers |
| `hermes_platform/declaration.py` (`298` LOC) | Declarative capability & requirement specs + thread-safe registry. | `Declaration`, `AppSpec`, `RequiresSpec`, `parse_declaration`, `_REGISTRY` |
| `hermes_platform/resolver/core.py` (`149` LOC) | Core types (`Observation`, `Resolution`, `Candidate`, `LookupContext`) and `locate_command`. | `ABSENT`, `CheckState`, `Observation`, `Candidate`, `LookupContext`, `Resolution`, `locate_command` |
| `hermes_platform/resolver/base.py` (`56` LOC) | Three-tier protocol: passive `locate`, in-process `inspect`, fresh `probe` (`Effort`, `Probe`). | `Inspection`, `Probe`, `Effort` |
| `hermes_platform/resolver/availability.py` (`117` LOC) | Availability scoring (`OFFERABLE`), semver comparisons, combined status checks. | `Availability`, `OFFERABLE`, `version_at_least`, `availability` |
| `hermes_platform/resolver/app.py` (`474` LOC) | Cross-platform app discovery (`command`, `uninstall_registry`, `app_bundle`, `flatpak`, `snap`), plist/PE versions, loopback MCP init. | `AppResolver`, `LOCATION_KINDS`, `_plist_version`, `_pe_version`, `_is_plain_loopback_http`, `_mcp_initialize` |
| `hermes_platform/resolver/known_dirs.py` (`103` LOC) | Canonical table of out-of-`PATH` bin dirs, Homebrew, Rust/Node tool dirs, Hermes state globs. | `homebrew_dirs`, `user_local_bin`, `rust_tool_dirs`, `node_tool_dirs`, `hermes_vendored_dirs`, `machine_marker_files` |
| `hermes_platform/resolver/git.py` (`160` LOC) | macOS `/usr/bin/git` CLT stub rejection and cached `xcode-select -p` lookup (2s bound, 5s negative TTL). | `_CltGitCache` |

### 2.5 `pm/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `pm/__init__.py` (`58` LOC) | Public package facade re-exporting core client, lock, store, and install entry points. | `pm` public API |
| `pm/paths.py` (`77` LOC) | Canonical paths for repo root, `uv.lock`, `pm/lock.json`, store, runtime facts, and stamps. | `repo_root`, `install_stamp_path` |
| `pm/package.py` (`478` LOC) | Package descriptor hierarchy, verification specs, `InstallError`. | `InstallError`, package descriptor classes |
| `pm/packages.py` (`~400+` LOC) | Concrete managed packages: `Uv`, `Python`, `_BionicDebArm`, `Venv`, Node/Chromium/tool specs. | `_BionicDebArm` (`L164-194`), `Uv` (`L198-225`), `Python` (`L233-336`), `Venv` |
| `pm/registry.py` (`176` LOC) | Registry of all PM-managed packages and tool roots. | `get_package`, `source_install_packages`, `tool_roots` |
| `pm/lock.py` (`~350+` LOC) | Lockfile (`pm/lock.json`) and installed `Facts` persistence. | `Facts`, lockfile read/write |
| `pm/store.py` (`539` LOC) | Content-addressed archive store, platform target matrix (`ALL_TARGETS` incl. `linux-arm64-bionic`), bionic libc detection. | `ALL_TARGETS` (`L26-36`), `current_target` (`L176-192`), `Store` (`L424-539`), `_is_bionic_libc` (`L88-104`), `hash_url` |
| `pm/install.py` (`~850+` LOC) | Package resolution, staging, verification, activation, `ensure`, `stage_only`, generational GC. | `ensure`, `stage_only`, `_facts`, `_lockfile`, `_store` |
| `pm/termux_libs.py` (`220` LOC) | Termux APT repository (`packages.termux.dev`) index resolver for bionic shared library dependencies. | `POOL`, `INDEX_URL`, `TABLE_NAME = "termux_runtime_libs.json"` |
| `pm/downloader.py` (`~200+` LOC) | Resumable HTTP downloader with SHA-256 verification. | Download primitives |
| `pm/environment.py` (`~200+` LOC) & `pm/environments.py` (`~400+` LOC) & `pm/environments_adopt.py` (`~200+` LOC) | Atomic `venv` generation builder, side-environments, and hot adoption of pre-built venvs. | `managed_environment`, `_fresh_build`, `runtime_facts_path`, `install_state_permission_message` |
| `pm/operations.py` (`333` LOC) | High-level isolated PM operations (`build_environment`, `lock_project`, `stage_manager_runtime`). | `build_environment` (`L29-66`), `lock_project` (`L69-86`), `stage_manager_runtime` (`L89+`) |
| `pm/worker.py` (`148` LOC) & `pm/client.py` (`~300+` LOC) | Out-of-process isolated PM worker IPC so Hermes updates do not mutate its own running dependencies mid-flight. | `sync_venv`, worker JSON protocol |
| `pm/workspace.py` (`120` LOC) | `pyproject.toml` / `uv.lock` rewriting (e.g., `_without_release_age` dropping `exclude-newer` on user installs). | `_without_release_age` |
| `pm/shell.py` (`148` LOC) | Shell activation snippet emission and `PATH` composition for managed tools. | Shell activation writers |
| `pm/cli.py` (`1147` LOC) | `hermes pm` CLI commands (`lock`, `install`, `env`, `doctor`, `repair`, `environment`, `gc`, `bundle`, `status`, `update`). | `cmd_lock` (`L24`), `main()` (`L1125-1144`) |
| `pm/nix_admission.py` (`254` LOC) | Immutable Nix store closure admission checker (`NixPackage.missing` / `unavailable`). | `NixPackage` (`L20-67`), `nix_package` (`L80+`), `REMEDY` (`L15-16`) |
| `pm/recovery.py` (`228` LOC) | Damaged-venv diagnosis & baseline recovery without importing broken runtime libs. | `STARTUP_IMPORTS` (`L13-23`), `REBUILD_HEADROOM_BYTES` (`L28`), `validate_environment` (`L31-58`), `repair_dependencies` (`L61-71`) |
| `pm/security_packages.py` (`148` LOC) | Authenticode/signature & hash verification for security binaries (`iron-proxy`, `bws`). | Security package specs |

### 2.6 `utils/` & `hermes_agent/`
| Module | Responsibility | Key Symbols / Entry Points |
|---|---|---|
| `utils/__init__.py` (`104` LOC) | Public utility re-exports (`is_truthy_value`, `atomic_json_write`, etc.). | Package facade |
| `utils/env.py` (`115` LOC) | Boolean env parsing (`TRUTHY_STRINGS`), `socks://` -> `socks5://` proxy URL normalization, `NO_PROXY` IPv6 sanitization for httpx 0.28.1. | `TRUTHY_STRINGS`, `normalize_proxy_url`, `sanitize_no_proxy_entries` |
| `utils/text.py` (`111` LOC) | ANSI escape stripping, Unicode Tags (`U+E0000-U+E007F`) stripping preserving TR51 flags, bidi isolate/override stripping. | `strip_ansi`, `sanitize_display_text`, `strip_unicode_tags`, `strip_tool_metadata_text` |
| `utils/path_safety.py` (`30` LOC) | Lexical/symlink-safe `validate_within_dir` and dangerous-character checks. | `validate_within_dir`, `has_unsafe_path_chars` |
| `utils/spill_safety.py` (`92` LOC) | Owner-checked private dir creation and exclusive `O_CREAT | O_EXCL | O_NOFOLLOW` temp spill file writes. | `ensure_owned_private_dir` |
| `utils/urls.py` (`70` LOC) | Base URL origin comparison and host matching helpers. | `base_url_origin`, `same_base_url_origin`, `base_url_host_matches` |
| `utils/git.py` (`39` LOC) | Safe `run_git` wrapper avoiding shell interpolation and non-interactive hangs. | `run_git` |
| `utils/url_safety.py` (`694` LOC) | Anti-SSRF URL validation, private/CGNAT/metadata IPv4/IPv6 blocklists, connect-time DNS-pinned transport (`_SSRFGuardedBackendBase`). | `_METADATA_V4`, `_CGNAT_NETWORK`, `_IPV4_TRANSLATED_NETWORK`, `_SSRFGuardedBackendBase`, `_schemes_by_origin_var` |
| `utils/files.py` (`731` LOC) | `file_signature` (`RACY_MTIME_WINDOW_NS=2e9`), Windows retry `atomic_replace`, flock `publish_new_file` without hardlinks (Termux/FAT), YAML 1.1 safe dumper. | `file_signature`, `atomic_replace`, `publish_new_file`, `rmtree_readonly`, `atomic_roundtrip_yaml_save` |
| `hermes_agent/compat/*` (6 files) | `MetaPathFinder` (`finder.py`), `MOVES` (`moves.py`), `PathMoves` (`paths.py`), `rebind_loaded_modules` (`loaded_modules.py`), `required_names.py` (`L1-120`). | Package migration shims |

---

## 3. Line-by-Line Deep Walkthrough

### 3.1 `terminal_backends/`: Sandboxed Execution, Scope Isolation & Process Registry

#### 3.1.1 Base Execution Contract (`environment.py`, `environment_output.py`, `environment_session_env.py`, `environment_processes.py`)
`BaseEnvironment(LongLivedProcessMixin, ABC)` (`terminal_backends/environment.py:L209-898`) defines the narrow-waist execution engine across all backends (`LocalEnvironment`, `DockerEnvironment`, `SSHEnvironment`, `ModalEnvironment`, `DaytonaEnvironment`, `VercelSandboxEnvironment`, plus plugins):

1. **Per-Command Session Persistence Without Sticky Subshells (`environment_session_env.py:L1-369`):**
   - Most backends spawn a fresh shell per `execute()` call rather than keeping an interactive PTY alive (which deadlocks on stray prompts or partial buffers).
   - To preserve `cd` working directories and `export`ed variables across calls, `init_session()` (`environment.py:L394-421`) runs `_snapshot_bootstrap_script` and `_wrap_command_script` (`environment_session_env.py`):
     - Commands are wrapped with `_cd_with_fallback`, evaluated via `_eval_capturing_pipestatus` (preserving `$PIPESTATUS`), followed by `_cwd_marker` / `_cwd_fallback_marker` (`L79`, `L83`) so the runner parses out the final working directory via `_split_cwd_marker`.
     - Environment exports are snapshotted excluding volatile vars matching `_SNAPSHOT_EXCLUDED_ENV_REGEX`.
     - **Secret Isolation:** Rather than serializing sensitive env vars into command strings or temp files, `_secret_handoff_snippet` (`compgen -A export` + `declare -p`) delivers exported secrets NUL-delimited over a dedicated file descriptor (`_secret_fd_token` at `L60`, `_secret_gen_token` at `L64`, `_secret_src_token` at `L69`, `_secret_restore_token` at `L74`) backed by `LocalEnvironment`'s `SecretHandoff` (`local_secret_handoff.py:L1-193`, capped at `_MAX_HANDOFF_BYTES = 16MB`, retaining `_PENDING_KEPT = 8` pending tokens via `/dev/fd/`).
2. **Interruptible Wait Loop & Bounded Backstop (`environment.py:L501-606`, `L685-825`):**
   - `_wait_for_process()` (`L501-606`) avoids blocking uninterruptibly: it polls with exponential backoff from **2 ms to 200 ms**, checking `is_interrupted()`, invoking `yield_handler` if cooperative preemption is requested, and firing `touch_activity_if_due()` (`L127`) every 10 seconds so idle-reaping timers stay reset during legitimate long commands.
   - `execute()` (`L685-825`) wraps remote/blocking runs with `run_bounded_sync` plus `_EXECUTE_WAIT_BOUND_GRACE_S = 2.0` (`L58`), handles `allow_cwd_fallback`, tracks `environment_recreated` flags if a container died and respawned mid-task, and rewrites sudo invocations via `sudo.py` + `sudo_askpass.py` (when `_stdin_mode = "payload"`, passwords lead `stdin_data` rather than `SUDO_ASKPASS` sockets).
3. **Output Bounding, Disk Spill & Live Secret Redaction (`environment_output.py:L42-351`, `L459-676`):**
   - `_BoundedOutputCollector` (`L42-351`) preserves the **40% head and 60% tail** of large command outputs in memory, spilling excess bytes up to `_SPILL_CAP_CHARS = 5_000_000` into private files under `cache/terminal-output` (created using `utils/spill_safety.py`).
   - An `ExactValueStreamScrubber` masks known secret values **inline as bytes arrive**, using a trailing holdback buffer so control markers (`_cwd_marker`) and `RawTextWatch` (`L34-39`) patterns split across read chunks are neither leaked nor misparsed.
   - `_drain_stdout` (`L532`) + `_drain_fd_select` (`L587`) use `open_fd_waiter` (`select`/`epoll` on POSIX, `PeekNamedPipe` on Windows) and stop draining **300 ms after main-process exit** — critical so orphaned background grandchildren that inherited stdout/stderr file descriptors cannot hang the terminal tool indefinitely.
   - `_pipe_stdin` (`L400`) preserves arbitrary binary bytes via `surrogateescape`.
4. **Safe In-Sandbox File Fetch (`environment.py:L308-336`):**
   - `fetch_file()` reads files inside the sandbox using `head -c max+1 | base64` with `_FETCH_TIMEOUT_SECONDS = 300` (`L92`), raising `FileFetchError` (`L87-88`) if oversized, rather than attempting unconstrained raw transfers.
5. **Long-Lived Processes (`environment_processes.py:L1-184`):**
   - `LongLivedProcessMixin` provides `start_process`, `attach_process`, `stop_process`, `stop_all_processes` by launching `/bin/sh -c` wrappers that record both the PID and `/proc/$$/stat` field 20 (kernel start-time ticks) into a pidfile — guaranteeing later `stop_process` calls never kill an unrelated process after PID wraparound.

#### 3.1.2 Concrete Backends: Local, Docker, SSH & Cloud (`local.py`, `docker.py`, `ssh.py`, `modal.py`, `managed_modal.py`, `daytona.py`, `vercel_sandbox.py`)
- **`LocalEnvironment` (`local.py:L1418-1745`):**
  - Sets `is_local=True` and `uses_host_filesystem=True`.
  - Uses `local_env_policy.py` (`_build_provider_env_blocklist` at `L94`, `_build_adapter_secret_env` at `L133`, `_home_adapter_secret_env` at `L172`, `_registry_adapter_secret_env` at `L195`) to scrub Tier-1/Tier-2 Hermes API keys and adapter tokens from child subprocess environments unless explicitly opted in.
  - Handles Windows MSYS2/Git-Bash quirks via `_msys_to_windows_path` (`L150`), `_windows_to_msys_path` (`L184`), and `_stage_bash_command` (writes commands exceeding `8000` chars to pruned temp files via `cleanup_terminal_temp_cache`, `TERMINAL_TEMP_MAX_IDLE_HOURS = 24`, `L74`).
  - Wraps foreground tasks in `systemd` transient scopes where available (`_foreground_scope_argv`) and cleans up POSIX process groups safely (`_PendingPosixGroupKill` at `L1071-1080`, `_force_kill_process` checking start-time ticks).
- **`DockerEnvironment` (`docker.py:L640-1394`) + `docker_egress.py` + `docker_ownership.py`:**
  - Hardens containers (`cap-drop=ALL`, `--pids-limit`, `--shm-size`), detects `s6-overlay` `/init` PID-1 images, attaches profile-scoped labels (`_sanitize_label_value` at `L101`, `_container_identity` at `L120`), and optionally routes container egress through `iron-proxy` (`docker_egress.py`), substituting real host credentials with temporary placeholder tokens verified over `host.docker.internal` + `_CONTAINER_CA`.
  - Root-created workspace files are chown-reclaimed to host UID via `docker_ownership.py`.
- **`SSHEnvironment` (`ssh.py:L91-368`):**
  - Sets `cleanup_stops_processes=False` (remote jobs survive client exit).
  - Opens a short ControlMaster directory (`_open_control_dir` at `L64`) within Unix socket `sun_path` byte limits (`_CONTROL_DIR_MAX_BYTES`), hashing sockets per `SendEnv` tuple (`_control_socket_for`), and transfers workspace files via tar-over-SSH (`_ssh_bulk_download` explicitly passing `--exclude='*.sock'`).
- **Cloud Sandboxes (`modal.py`, `managed_modal.py`, `daytona.py`, `vercel_sandbox.py`):**
  - `ModalEnvironment` (`modal.py:L266-444`): bridges Modal's async SDK onto a synchronous `_AsyncWorker` (`L104-134`) event-loop thread, deduplicates client creation per `(home, token_pair)` with `_ClientFlight` (`L145-155`), and stores snapshots in `modal_snapshots.json`.
  - `ManagedModalEnvironment` (`managed_modal.py:L45-204`): delegates sandbox creation, CWD tracking, and env snapshots to the hosted Nous `tool-gateway` (`resolve_managed_tool_gateway("modal")`), overriding `execute()` (`L81-100`) to poll REST exec statuses (`_TERMINAL_EXEC_STATUSES = {"completed", "failed", "cancelled", "timeout"}`, `L25`) with `_CLIENT_TIMEOUT_GRACE_SECONDS = 10.0` (`L26`), refusing any host credential-file passthrough (`L65-70`).
  - `DaytonaEnvironment` (`daytona.py:L24-217`): wraps Daytona's blocking Python SDK inside `_ThreadedProcessHandle` with `cancel_fn` wired to `sandbox.stop()`, enforces profile-scoped `DAYTONA_API_KEY` (`L47-50`), caps disk to 10 GiB (`L56-59`), and resumes persistent containers by `hermes-<task_id>` name/label (`L63-81`).
  - `VercelSandboxEnvironment` (`vercel_sandbox.py:L157-424`): uses `_retry_vercel_call` (`L93`) on transient transport errors, prefers `image` over deprecated `runtime` (`L184-190`), snapshots filesystem state on persistent teardown (`_snapshot_sandbox`, `L278-297`), and uses `sandbox.write_files()` for bulk sync (`L324-330`).

#### 3.1.3 Cross-Backend Orchestration, Credential Passthrough, File Sync & Hosted Scope (`backends.py`, `lifecycle.py`, `hosted_scope.py`, `file_sync.py`, `credential_files.py`, `streams.py`)
- **Backend Dispatch & Scope (`backends.py:L1-432`, `terminal_scope.py:L1-313`):** `_ENV_BUILDERS`, `_SANDBOX_ROWS`, and `_BACKEND_SPECS` map `terminal.backend` strings (`local`, `docker`, `ssh`, `modal`, `daytona`, `vercel_sandbox`, or third-party `TerminalEnvironmentProvider` plugins) to builder callables. `DeferredTerminalPolicy` handles profile-level refusals (`TerminalPolicyRefusal` / `TerminalPolicyUnavailable`).
- **Lifecycle & Idle Reaping (`lifecycle.py:L1-406`):** Caches task environments by `task_id`, skips eviction when `_call_in_flight` is active, calls `stop_idle()` on backends where `_suspends_when_idle` is true (Modal/Daytona), and drains async teardown workers on shutdown/atexit. Note: `__del__` in `BaseEnvironment` hands off cleanup via `teardown_scope` rather than blocking GC.
- **File Sync & Credential Passthrough (`file_sync.py:L1-520`, `credential_files.py:L1-452`):**
  - `FileSyncManager` (`L192-520`) rate-limits sync passes to once every 5s, avoids mtime races (`_RACY_SYNC_KEY`), and pulls remote `.hermes` artifacts back via `sync_back` up to `_SYNC_BACK_MAX_BYTES = 2GiB` using PID-prefixed temp directories.
  - `credential_files.py` maintains an explicit fail-closed allowlist (`_MOUNTABLE_SERVICE_TOKENS`: `google_token.json`, `google_client_secret.json`) gated by `agent.file_safety.get_read_block_error` (`_read_guard_allows_mount` at `L95`).
- **Hosted Multi-Tenant Scope (`hosted_scope.py:L1-366`):**
  - Derives identity exclusively from bound context (`SandboxIdentity(tenant, agent)` -> `sandbox:<tenant>/<agent>`, `L43-52`), never trusting caller-supplied parameters (`REQUIRED_OPERATIONS = ("execute", "cleanup", "start_process", "attach_process", "stop_process", "stop_idle")` at `L168`).
  - Wraps backends in `ScopedEnvironment` (`L197-278`) and streaming relays in `ScopedPipe` (`L288-366`), throwing `CrossAgentHandleRefused` (`L33-34`) if agent A tries to attach/kill agent B's `ProcessRef` (`L56-60`) or `ProcessStream` (`L64-71`).
  - `streams.py` builds backend `exec_prefix` commands and uploads `_TCP_RELAY` (a compact pure-Python stdio<->TCP relay executed via `exec_prefix` for live port forwarding inside remote sandboxes).

#### 3.1.4 Background Process Registry (`process_registry.py`, `process_registry_checkpoint.py`, `process_registry_termination.py`)
- `ProcessRegistry` (`process_registry.py:L265-2148`) composes five mixins: `ProcessTerminationMixin`, `ProcessCheckpointMixin`, `ProcessOutputLogMixin`, `ProcessOwnershipMixin`, and `ProcessEnvScopeMixin`.
- Each background job is represented by `ProcessSession` (`L125-238`), holding command, sandbox key, `pid`, `host_start_time`, rolling output buffers, regex watch triggers (`_check_watch_patterns`), `heartbeat_seconds`, and completion events posted onto `completion_queue`.
- **Crash Recovery (`process_registry_checkpoint.py:L15-100+`):** `_write_checkpoint` (`L22-70`) skips hosted scopes (`hosted_scope() is not None` or `s.sandbox_key`), redacts inline secrets from `command` via `redact_sensitive_text(..., code_file=True)` (`L52`), backfills `host_start_time`, and merges foreign-worker handoffs (`_foreign_handoffs` at `L72-84`) under an exclusive `.lock` + `atomic_json_write`. `recover_from_checkpoint` (`L86+`) sets `self._jobs_outlive_host = True` and re-adopts live jobs.
- **PID-Safe Termination (`process_registry_termination.py:L19-100+`):** `_terminate_host_pid` (`L33`) re-validates kernel start time (`_host_pid_is_ours(pid, expected_start)`, `L45-49`) before signalling — refusing to touch a recycled PID ("a leaked orphan beats tree-killing someone's browser"). On Windows it runs `taskkill /PID <pid> /T /F` (`L56`); on POSIX it snapshots `psutil.Process(pid).children(recursive=True)` *before* `parent.terminate()` so self-managing trees like Chromium/Electron close cleanly before leftover descendants are cleaned up (`L75-100`).

---

### 3.2 `browser/`: Session Routing, Launcher Leases, CDP Supervisor & Real-Profile Adapters

#### 3.2.1 Session Arbitration & Isolation (`session.py`, `session_cloud.py`, `session_cdp.py`, `session_sandbox.py`, `session_real_profile.py`, `desktop_profile.py`)
- `_create_session_for_key` (`browser/session.py:L279-292`) enforces strict priority order:
  1. Explicit external CDP endpoint (`session_cdp.py`)
  2. `force_local` (`::local` suffix)
  3. Cloud provider (`_create_cloud_session_or_fallback` in `session_cloud.py`: Browserbase / Cloudflare)
  4. `_create_local_session`: Real user profile copy (`session_real_profile.py`) -> Lightpanda (`lightpanda.py`) -> headless/desktop Chromium (`launcher.py` / `session_sandbox.py`).
- An inactivity janitor expires idle sessions (`DEFAULT_SESSION_INACTIVITY_TIMEOUT`, fallback `120`s at `L37`), retries up to `MAX_INACTIVITY_CLEANUP_FAILURES = 3` (`L48`), and reaps orphan browser processes every `BROWSER_ORPHAN_REAP_INTERVAL = 300`s (`L47`).
- `session_sandbox.py` isolates bot desktop UI sessions inside a dedicated Xvnc display + `desktop_profile.py` profile directory.

#### 3.2.2 Cross-Process Browser Leasing & Binary Discovery (`launcher.py`, `launcher_holders.py`, `lightpanda.py`)
- Persistent profiles allow **one** Chromium process shared across multiple Hermes processes (CLI + Gateway). `launcher_holders.py` (`L1-211`) coordinates ownership without zombie races:
  - `ns_identity()` (`L40-48`) hashes `/proc/self/ns/pid` inode + `/proc/sys/kernel/random/boot_id` (`ns_tag` at `L51-54`) so container-vs-host shared homes never misjudge foreign PIDs as alive or dead (`same_namespace` at `L57-59`).
  - Records and per-attacher leases live under a file-locked state directory (`_lock_nt` using `msvcrt.locking` bounded by `_NT_LOCK_TIMEOUT_S = 30.0`, `L69-97`; `_lock_posix` using `fcntl`, `L99+`). When the primary holder exits, it hands the browser record to any surviving lease holder; only the **last** holder terminates Chromium.
- `launcher.py` (`750` LOC) handles Chromium binary resolution, AppArmor userns / `/dev/shm` sandbox flag checks, stale `SingletonLock` pruning, and CDP WebSocket readiness polling. `lightpanda.py` (`379` LOC) provides a lightweight fast-startup CDP server alternative when full Chromium isn't requested.

#### 3.2.3 Persistent CDP Supervisor & Browserbase XHR Dialog Bridge (`supervisor.py`, `supervisor_dialogs.py`, `supervisor_frames.py`, `supervisor_capture.py`)
As documented in `website/docs/developer-guide/browser-supervisor.md` and implemented in `browser/supervisor*.py`:
- **`CDPSupervisor` (`supervisor.py:L101-606`) & `SUPERVISOR_REGISTRY` (`L609-685`):**
  - Attaches a dedicated raw WebSocket listener alongside Playwright/browser tools per `task_id`, surviving re-navigation and up to `MAX_POST_ATTACH_RECONNECT_FAILURES = 5` (`L41`) transient disconnects.
  - Exposes `SUPERVISOR_REGISTRY.capture(task_id) -> CapturedCDP` (`supervisor_capture.py`) to hand tools an atomic snapshot (`pending_dialogs`, `recent_dialogs`, `frame_tree`).
- **Dual Dialog Strategy (`supervisor_dialogs.py:L1-307`):**
  - *Standard Chromium/CDP:* Subscribes to `Page.javascriptDialogOpening` and auto-responds or queues under `DEFAULT_DIALOG_POLICY = "must_respond"` (`L52`), `DEFAULT_DIALOG_TIMEOUT_S = 300.0` (`L53`), retaining `RECENT_DIALOGS_MAX = 20` (`L57`).
  - *Cloud/Browserbase fallback:* Where cloud proxies intercept native dialogs before CDP sees them, injects an init script overriding `window.alert`/`confirm`/`prompt` to issue a synchronous `XMLHttpRequest` to a synthetic host `DIALOG_BRIDGE_HOST = "hermes-dialog-bridge.invalid"` (`L61`). `Fetch.enable` pauses that synthetic request in the supervisor until the agent answers via `browser_dialog`, returning the boolean/string answer straight back into JS execution!
- **Bounded Frame/OOPIF Tree (`supervisor_frames.py:L1-170`):**
  - Tracks `Target.setAutoAttach` out-of-process iframes (OOPIFs) capped at `FRAME_TREE_MAX_ENTRIES = 30` (`L20`) and `FRAME_TREE_MAX_OOPIF_DEPTH = 2` (`L21`) so tools can target nested frames (`browser_cdp(frame_id=...)`) without unbounded memory growth.

#### 3.2.4 Zero-Decryption Saved Logins (`real_profile_logins.py:L1-337`)
- Hermes **never** extracts Keychain/DPAPI master keys to decrypt Chrome passwords in Python:
  1. **Listing (`read_login_metadata` at `L66`):** Opens the snapshot copy's `Default/Login Data` and `Default/Login Data For Account` SQLite databases with `?mode=ro` (deliberately omitting `immutable=1` so WAL updates remain visible, and resolving to `.absolute().as_uri()` to escape `#`/`?`/spaces, `L75-84`) and reads plaintext `origin_url` and `username_value` where `blacklisted_by_user = 0`.
  2. **Password Resolution (`resolve_password`):** Drives the real-profile Chrome over CDP (`_CDP_TIMEOUT_S = 20.0`, `_FORM_WAIT_S = 6.0`, `_AUTOFILL_WAIT_S = 6.0`, `_POLL_INTERVAL_S = 0.15`, `L40-47`) to the exact saved login URL, dispatches a trusted click gesture so Chrome's own `PasswordAutofillAgent` unlocks & populates the DOM input, verifies both **exact final page origin match** (blocking cross-origin redirect leakage) and **username match**, and reads the filled value straight into the fill tool's redaction boundary so the agent LLM never sees plaintext credentials.

---

### 3.3 `speech/`: Synthesis, Transcription, Interactive Voice Mode, Live & Wake Word

#### 3.3.1 Batch & 4-Stage Streaming TTS (`synthesis/*.py`, `audio_container.py`, `command_provider.py`)
- **Text Normalization & Container Sniffing:** `text_normalize.py` (`prepare_spoken_text`) strips markdown/code blocks/URLs for natural speech; `audio_container.py` sniffs OGG/WAV/FLAC/MP3/M4A magic bytes regardless of file extension.
- **Delivery Profiles (`synthesis/delivery.py:L47-122`):** Maps messaging surfaces to `AudioDeliveryProfile` (`L112-122`), enforces `PROVIDER_MAX_TEXT_LENGTH` (`L47-58`), and normalizes voice-note Opus encoding via `_OPUS_VOICE_ARGS` (`L105-107`).
- **4-Stage Streaming TTS Pipeline (`synthesis/streaming.py:L1-556`, `synthesis/speaker.py:L1-408`):**
  1. *Producer* feeds LLM token chunks into `SentenceChunker` (`L75-117`), splitting on sentence boundaries while capping each queued utterance at `_STREAM_SENTENCE_BYTE_CAP = 16 * 1024 * 1024` (`L29`).
  2. *Provider Dispatch* selects `StreamingTTSProvider` (`L120-144`, advertising `streams_pcm` + `stream_sample_rate`) in priority order `_PROVIDER_PRIORITY = ["elevenlabs", "gemini", "openai", "xai"]` (`L171`).
  3. *PCM Streamer* emits raw signed 16-bit PCM chunks incrementally over HTTP/SSE or WebSocket without waiting for full-file synthesis.
  4. *Consumer* plays chunks continuously via `sounddevice.OutputStream` (`speaker.py`) or pipes them to gateway streaming consumers, falling back cleanly to batch `synthesis/providers.py` + `synthesis/local.py` (Piper / Sherpa-ONNX / macOS `say`) or `command_provider.py`.

#### 3.3.2 STT: Cloud, Local, Streaming & Duration Chunking (`transcription/*.py`)
- **Facade & Providers (`transcriber.py`, `cloud.py`, `local.py`):**
  - `cloud.py` wraps OpenAI-SDK providers (OpenAI, Groq, DeepInfra) in `_with_openai_client` (`L42-82`, default 60s timeout / 1 retry for self-hosted cold starts), Mistral Voxtral (stripping `_ASR_TEXT_RE` `<asr_text>` prefixes at `L32-34`), and multipart REST clients (xAI, ElevenLabs), normalizing errors to `_error_result` / `_ok_result`.
  - `local.py` supports offline `faster-whisper` and `whisper.cpp` binaries.
  - `chunking.py` splits long audio files via `ffprobe`/`ffmpeg` before cloud upload.
- **Streaming STT (`transcription/streaming.py:L1-543`):**
  - Defines `INPUT_RATE = 16000` (`L41`) and `STREAMING_PROVIDERS = ("openai", "xai", "elevenlabs")` (`L44`).
  - `Resampler` (`L51-84`) converts arbitrary device microphone sample rates cleanly to 16 kHz mono PCM16 using linear interpolation before feeding `StreamingSession` (`L87-177`) WebSockets.

#### 3.3.3 Voice Mode, Termux Audio, Barge-In & Wake Word (`voice/mode.py`, `voice/live.py`, `wake_word/*.py`)
- **`AudioRecorder` vs `TermuxAudioRecorder` (`voice/mode.py:L590-932`):** Uses `sounddevice` (PortAudio) on desktop and shells out to `termux-microphone-record` (`TermuxAudioRecorder`, `L590-661`) on Termux Android.
- **Barge-In Detector (`_BargeDetector` at `L1335-1407`):** Prevents speaker bleed from triggering false interruptions during TTS playback by dynamically gating microphone RMS against `PLAYBACK_MIN_TRIGGER = 1500.0` (`L1308`), `TRIGGER_CEILING = 4000.0` (`L1309`), and `DEFAULT_BARGE_MULTIPLIER = 3.0` (`L1310`) over ambient/echo baseline.
- **`voice/live.py` (`186` LOC):** Exchanges WebRTC SDP offers for `gpt-live` realtime duplex audio.
- **`wake_word/` (`engines.py`, `listener.py`):** Continuous background mic loop running `openwakeword` or `sherpa-onnx` keyword spotting to wake interactive voice mode.

---

### 3.4 `hermes_platform/`: Host Facts, Three-Tier Resolver & App Discovery

Per `hermes_platform/AGENTS.md` (`L1-18`), this package is the **sole authorized location** for OS, hardware, and binary discovery (enforced across the codebase by `tests/test_managed_runtime_resolution.py`). No other module may call bare `shutil.which` or maintain ad-hoc binary path tables.

#### 3.4.1 Host Facts & Runtime Environments (`host/facts.py`, `host/runtime.py`, `host/summary.py`, `host/products.py`, `host/cuda_driver.py`)
- **Zero-Env-Var Caching (`host/facts.py:L1-461`):** Host facts are decorated with `@functools.cache` and deliberately take **no environment variable inputs** so test or profile overrides never corrupt immutable machine state:
  - `native_arch()`: resolves true silicon architecture even under emulation, calling Win32 `IsWow64Process2` on Windows and `sysctl.proc_translated` on Apple Silicon Rosetta.
  - `cpu_model()` / `cpu_vendor()`: decodes ARM MIDR implementer IDs via `_ARM_IMPLEMENTERS`.
  - `ram_total_bytes()`: reads `GlobalMemoryStatusEx` (Windows), `hw.memsize` (macOS), or `/proc/meminfo` (Linux).
  - `gpu_class()` & `nvidia_gpus()`: classifies GPUs along strict priority `nvidia` > `amd` > `intel` > `apple_silicon` > `none` > `unknown`, inspecting `/proc/driver/nvidia/version`, `_WSL_NVIDIA_CUDA = "/usr/lib/wsl/lib/libcuda.so.1"`, Linux sysfs DRM, Windows DXGI/registry, and macOS IOKit. `products.py` detects NVIDIA N1X/DGX Spark/RTX Spark (`is_nvidia_n1x_pci_id` matching vendor `0x10DE` & device `0x2E00..0x2E3F`), and `cuda_driver.py` queries `nvcuda.dll`/`libcuda.so.1` via `ctypes` (`cuDriverGetVersion`, `cuDeviceGetAttribute(75/76)`).
- **Runtime Container/Android Detection (`host/runtime.py:L1-69`):**
  - `is_termux()` checks `PREFIX`, `TERMUX_VERSION`, or `com.termux/files/usr`.
  - `is_wsl()` checks `"microsoft"` in `/proc/version`.
  - `is_container()` checks `/.dockerenv`, `/run/.containerenv`, `KUBERNETES_SERVICE_HOST`, `/proc/1/cgroup`, and `/proc/self/mountinfo` (explicitly matching only the root `/` mount entry to avoid false positives from nested bind mounts).
- **Account & Locale (`host/summary.py:L1-173`):** `_account()` (`pwd.getpwuid` / Win32 `GetUserNameW` + `GetUserNameExW`), `_locale()` (`CFLocaleCopyPreferredLanguages` on macOS, `GetUserDefaultLocaleName` on Windows, `/etc/locale.conf` on Linux).

#### 3.4.2 Three-Tier Resolver Protocol (`resolver/base.py`, `resolver/core.py`, `resolver/availability.py`, `resolver/app.py`, `resolver/known_dirs.py`, `resolver/git.py`, `declaration.py`)
- **Three-Tier Protocol (`resolver/base.py:L1-56`):** Separates resolution strictly by side-effect cost:
  1. `locate` (passive `stat`/filesystem scan only — never spawns subprocesses or hits network).
  2. `inspect` (`Inspection` — cheap in-process metadata read, e.g., plist/PE header/file read).
  3. `probe` (`Probe`, whose `__bool__` raises `TypeError` to prevent silent truthy misuse — explicit `Effort.LOCAL`, `Effort.NETWORK`, or `Effort.DIAGNOSTIC` active checks).
- **Core Resolution & Commands (`resolver/core.py:L1-149`, `resolver/known_dirs.py:L1-103`):**
  - `locate_command` scans `PATH` first and then `known_dirs` (`homebrew_dirs`, `user_local_bin`, `rust_tool_dirs`, `node_tool_dirs`, `hermes_vendored_dirs`, plus `machine_marker_files`, `hermes_home_globs`, `gateway_service_definition_globs`), rejecting bare relative explicit paths.
  - Returns `ABSENT` / `Observation[T]` / `Candidate` / `Resolution` descriptors scored cleanly via `availability(entry)` (`Availability`, `OFFERABLE`, `version_at_least` in `resolver/availability.py:L1-117`).
- **App Discovery & Declarations (`declaration.py:L1-298`, `resolver/app.py:L1-474`, `resolver/git.py:L1-160`):**
  - `parse_declaration` registers `Declaration`, `AppSpec`, and `RequiresSpec` into thread-safe `_REGISTRY`.
  - `AppResolver` inspects `LOCATION_KINDS = ("command", "uninstall_registry", "app_bundle", "flatpak", "snap")`, extracts versions natively in-process (`_plist_version`, `_pe_version`), and supports SSRF-guarded local MCP probing (`_is_plain_loopback_http` + `_mcp_initialize` with userinfo/redirect-safe bearer delivery).
  - The **only** permitted subprocess spawn during discovery is `_CltGitCache` (`resolver/git.py:L1-160`), which runs `/usr/bin/xcode-select -p` (macOS, 2s timeout, permanent positive cache / 5s negative TTL) so `/usr/bin/git` Command Line Tools stubs don't trigger interactive macOS GUI install prompts.

---

### 3.5 `pm/`: Relocatable Toolchain, Atomic Generations & Termux Bionic Payloads

Per `pm/AGENTS.md` (`L1-37`), Hermes manages its own Python interpreters, `uv`, Node/pnpm, Chromium/binary tools, and isolated `venv` generations independently of system packages.

1. **Pinning & Quarantine Discipline (`pm/AGENTS.md`, `pm/workspace.py:L1-120`):**
   - Python deps follow strict floor+major caps (`>=floor,<next_major`, pre-1.0 `<0.(minor+2)`, git 40-char SHAs, CI exact `==`).
   - `[tool.uv] exclude-newer = "3 days"` quarantines newly uploaded PyPI releases during `hermes pm lock`, while `pm/workspace.py::_without_release_age` drops `exclude-newer` on end-user machines so runtime installs never break mid-window (`certifi` is permanently exempted via `exclude-newer-package`). JS enforces `minimumReleaseAge` (14 days) in `pnpm-workspace.yaml`.
2. **Content-Addressed Store & Target Matrix (`pm/store.py:L1-539`, `pm/downloader.py`, `pm/registry.py`, `pm/package.py`):**
   - `ALL_TARGETS` (`pm/store.py:L26-36`) explicitly targets `"linux-arm64-bionic"` alongside Linux glibc/musl, macOS, and Windows x64/arm64 (`current_target` at `L176-192`, bionic detection via `_is_bionic_libc` at `L88-104`).
   - `Store` (`L424-539`) stores verified archives indexed by `hash_url` using SHA-256 digests (`pm/downloader.py` supports resumed downloads).
   - `pm/security_packages.py` (`148` LOC) adds Authenticode/code-signature verification for `iron-proxy` and `bws`.
3. **Termux Android Bionic Support (`pm/termux_libs.py:L1-220`, `pm/packages.py:L164-336`):**
   - Because standard Linux glibc manylinux wheels cannot execute against Android's Bionic `libc`, `pm/packages.py` models `_BionicDebArm` (`L164-194`) packages fetched from `POOL = "https://packages.termux.dev/apt/termux-main/"` (`pm/termux_libs.py:L33`) via `INDEX_URL` (`L35`) and tracked in `TABLE_NAME = "termux_runtime_libs.json"` (`L38`).
   - `.deb` `ar` archives containing `.tar.zst`/`.tar.xz` payloads are unpacked cleanly alongside `Uv` (`L198-225`) and standalone `Python` (`L233-336`) toolchains. `hermes pm update --termux` refreshes retired Termux pool pins atomically (`pm/cli.py:L1120-1123`).
4. **Atomic Venv Generations, Isolated Worker IPC & Recovery (`pm/install.py`, `pm/operations.py`, `pm/worker.py`, `pm/client.py`, `pm/recovery.py`, `pm/nix_admission.py`, `pm/cli.py`):**
   - **`pm/worker.py` + `pm/client.py`:** Venv builds never run inside the live gateway process whose site-packages they would overwrite; `pm.client.sync_venv` launches an isolated interpreter (`pm.worker`) carrying a private `uv` copy.
   - **`pm/operations.py:L29-100` & `pm/environments.py` / `pm/environments_adopt.py`:** `build_environment` creates a brand-new numbered generation directory under lock (`_fresh_build`), runs startup smoke tests, and atomically flips the active generation (or hot-adopts pre-staged bundle environments cleanly).
   - **`pm/recovery.py:L1-228`:** Repairs corrupted environments *without importing* any broken site-packages in the parent process: `validate_environment` (`L31-58`) executes `STARTUP_IMPORTS` (`ruamel.yaml`, `python-dotenv`, `click`, `certifi` bundle size >= 1024 B, `rich`, `cryptography._rust`, `PyJWT`, `pydantic_core`, `pydantic` at `L13-23`) in an isolated `-I` child interpreter, and requires `REBUILD_HEADROOM_BYTES = 256 MiB` (`L28`) before calling `repair_dependencies` (`L61-71`).
   - **`pm/nix_admission.py:L1-254`:** On read-only Nix store closures (`nix_package()`), PM refuses builds and verifies whether installed `import_path` closures satisfy extra/plugin specs via `NixPackage.missing()` (`L29-61`).

---

### 3.6 `utils/`: Security-First Transport, Atomic Storage & Sanitization Primitives

- **Anti-SSRF URL Safety (`utils/url_safety.py:L1-694`):**
  - Blocks loopback, link-local, RFC1918, `_CGNAT_NETWORK` (`100.64.0.0/10`), `_IPV4_TRANSLATED_NETWORK` (`::ffff:0:0:0/96`), cloud metadata IPs (`_METADATA_V4`: `169.254.169.254`, `169.254.170.2`, `169.254.169.253`, `100.100.100.200`, `fd00:ec2::254`), and configurable `security.fake_ip_ranges`.
  - `_SSRFGuardedBackendBase` closes **DNS-rebinding TOCTOU** attacks by validating resolved IPs *at TCP connect time* and pinning connections to the validated socket address while preserving original SNI/`Host` headers tracked across redirects in `ContextVar` `_schemes_by_origin_var`.
- **Filesystem Atomicity & Cross-Platform Races (`utils/files.py:L1-731`, `utils/spill_safety.py:L1-92`, `utils/path_safety.py:L1-30`):**
  - `file_signature` captures `(st_mtime_ns, st_size, st_ino)` while guarding `RACY_MTIME_WINDOW_NS = 2e9` (2s) filesystem timestamp quantization.
  - `atomic_replace` handles Windows AV/indexer transient sharing violations (`winerror in {5, 32, 33}`) with exponential backoff, falling back to `_rewrite_in_place` / `_copy_fallback`.
  - `publish_new_file` uses `flock` instead of `os.link` so atomic first-writer creation works identically on Android Termux / FAT32 / FUSE mounts lacking POSIX hardlinks.
  - `atomic_roundtrip_yaml_save` preserves comments via `ruamel.yaml` and quotes YAML 1.1 ambiguous booleans (`yes`/`no`/`on`/`off`).
  - `spill_safety.py` creates private `0o700` owner-verified dirs (`ensure_owned_private_dir`) and writes temp spill files with `os.O_CREAT | os.O_EXCL | os.O_NOFOLLOW`.
  - `path_safety.py` enforces `validate_within_dir` + `has_unsafe_path_chars`.
- **Text & Proxy Sanitization (`utils/text.py:L1-111`, `utils/env.py:L1-115`):**
  - `text.py` strips ANSI escapes (`strip_ansi`), invisible Unicode Tag characters `U+E0000-U+E007F` while explicitly **preserving** valid TR51 regional/subdivision flags (`U+1F3F4...U+E007F`, `strip_unicode_tags`), and strips bidi Trojan-Source overrides `U+202A-202E`/`U+2066-2069` (`strip_tool_metadata_text`).
  - `env.py` normalizes `socks://` -> `socks5://` (`normalize_proxy_url`) and strips bracketed/CIDR IPv6 `NO_PROXY` entries (`sanitize_no_proxy_entries`) that trigger `httpx 0.28.1` parser crashes.

---

### 3.7 `hermes_agent/`: Package Relocation Shims (`hermes_agent/compat/*`)

- `compat/moves.py` (`113` LOC) maintains the authoritative `MOVES` table mapping pre-refactor module paths to their modern top-level homes (including `tools.environments.*` -> `terminal_backends.*`, `tools.browser_*` -> `browser.*`, `tools.tts_*` / `voice_*` -> `speech.*`, `tools.env_utils` -> `utils.*`).
- `compat/finder.py` (`112` LOC) installs a `sys.meta_path` `MetaPathFinder` (`_Alias`/`_AliasSpec`) that transparently redirects legacy imports from plugins/tests, with `strict` test verification ensuring `compat/required_names.py` symbols remain intact and `compat/loaded_modules.py` (`rebind_loaded_modules`) prevents split module state if both old and new names are imported. `compat/paths.py` (`PathMoves`) remaps legacy config/data paths.

---

## 4. Internal Dependencies & Data Flow

```
  [ Agent Tool Call / CLI / Gateway ]
                 │
    ┌────────────┼────────────┬─────────────────┐
    ▼            ▼            ▼                 ▼
terminal_backends  browser/   speech/         hermes_platform/ + pm/
    │            │            │                 │
    ├─▶ backends.py + lifecycle.py + hosted_scope.py (SandboxIdentity)
    │     │
    │     ├─▶ BaseEnvironment.execute() ─▶ session_env (bash) / SecretHandoff (fd)
    │     │        └─▶ _BoundedOutputCollector + ExactValueStreamScrubber ─▶ utils/spill_safety
    │     └─▶ Concrete: Local | Docker (+egress/ownership) | SSH | Modal | Daytona | Vercel
    │     └─▶ ProcessRegistry (background queue, watch regex, checkpoint JSON, PID start-time kill)
    │
    ├─▶ browser/session.py (_create_session_for_key)
    │     ├─▶ Cloud (Browserbase/Cloudflare) / CDP / Real-Profile (logins) / Lightpanda / Chromium
    │     ├─▶ launcher_holders.py (ns_identity + file lock leases)
    │     └─▶ SUPERVISOR_REGISTRY -> CDPSupervisor -> { dialogs (CDP/XHR bridge), frames (OOPIF<=2), capture() }
    │
    ├─▶ speech/
    │     ├─▶ TTS: text_normalize -> SentenceChunker (<=16MiB) -> StreamingTTSProvider -> PCM -> speaker/gateway
    │     ├─▶ STT: transcriber -> chunking (ffmpeg) / Resampler (16kHz) -> cloud / local / StreamingSession
    │     └─▶ Voice: AudioRecorder | TermuxAudioRecorder -> _BargeDetector (RMS/mult) -> wake_word / live
    │
    └─▶ All HTTP/FS/Discovery calls cross into utils/ (url_safety SSRF, files atomic IO) & hermes_platform/ (host/resolver)
        and runtime provisioning routes through pm/ (pm.client -> pm.worker -> uv / Termux bionic .deb store).
```

Key callback & boundary contracts:
- **Activity / Preemption Callback:** `terminal_backends.environment.set_activity_callback` + `touch_activity_if_due()` (every 10s) informs idle monitors not to reap a busy sandbox; `is_interrupted()` + `yield_handler` allow cooperative cancellation within the 2–200 ms wait loop.
- **Browser Dialog Pause Boundary:** JS triggers `alert()`/`confirm()`/`prompt()` -> `CDPSupervisor` either traps `Page.javascriptDialogOpening` or holds the synthetic `Fetch.paused` request to `hermes-dialog-bridge.invalid` -> tool invokes `browser_dialog` -> `CDPSupervisor` releases Chromium JS thread cleanly without deadlock.
- **Credential Redaction Boundary:** Both `terminal_backends` (`ExactValueStreamScrubber`, `SecretHandoff` FD pipe, `ProcessCheckpointMixin` `redact_sensitive_text`) and `browser` (`real_profile_logins.py` `resolve_password`) keep raw secrets out of LLM-visible command strings, checkpoint files, and stdout logs.

---

## 5. Serverless Android Port Blueprint

When rebuilding Hermes as a **100% serverless, on-device Android Kotlin harness** (`hermes-android` / OpenDuet `SandboxExecutor` + `BrowserAgent` + `hermes-core`), Subsystem 11 cleanly splits into **(A) Direct Kotlin Ports**, **(B) Android-Native Substitutions**, and **(C) Server/Desktop-Only Features to Drop**.

### 5.1 What Translates vs. What Is Server-Only

| Hermes Component | Android Disposition | Serverless Kotlin Replacement / Notes |
|---|---|---|
| `terminal_backends`: `docker`, `modal`, `managed_modal`, `daytona`, `vercel_sandbox`, `ssh`, `docker_egress`, `iron-proxy`, `hosted_scope`, `systemd` scopes | **Server/Desktop-Only (DROP from core; optional remote plugin)** | Android apps cannot run Docker/KVM/systemd locally. Keep `BaseEnvironment`-like interface (`TerminalBackend`) ONLY for optional user-configured remote SSH/cloud plugins if ever added later; default is 100% local Android sandbox. |
| `terminal_backends/local.py`, `environment.py`, `environment_output.py`, `local_env_policy.py` | **TRANSLATES + ADAPTS** | Adapt onto OpenDuet `SandboxExecutor.kt` (`filesDir/workspace` jail via `canonicalFile`, `/system/bin/sh -c`, `ProcessBuilder` clean-env allowlist instead of host bash `SecretHandoff` FDs). Port `_BoundedOutputCollector` (40%/60% head/tail + `cacheDir` spill), `ExactValueStreamScrubber`, coroutine cancellation (`withTimeoutOrNull` + `process.destroyForcibly()`), and 300ms child-drain grace. Keep `SandboxExecutor.runEmbeddedJsCommand` (`WebView.evaluateJavascript` fallback) for JS snippets. **SELinux Constraint:** Android `targetSdk >= 29` mounts app-writable `filesDir` `noexec` for downloaded ELFs (`app_data_file`); binaries must ship in APK `jniLibs` (`nativeLibraryDir`), `/system/bin/`, or run via WebView JS / JNI. |
| `terminal_backends/process_registry.py` | **TRANSLATES (Scoped Coroutines)** | Replace host PID checkpoints + `psutil` trees with an Android `SupervisorJob` + Room DB (`OpenDuetDatabase`) job table bound optionally to a foreground `Service` (`FOREGROUND_SERVICE_TYPE_DATA_SYNC`) for long tasks, retaining regex `watchPatterns` and rolling `outputLog` buffers. |
| `browser/launcher.py`, `launcher_holders.py`, `lightpanda.py`, `session_sandbox.py` (Xvnc), `real_profile*` | **Desktop/Server-Only (DROP)** | Android apps cannot spawn desktop Chromium binaries, read other apps' encrypted profiles (`Chrome` SQLite is sandboxed per UID), or launch X11/Xvnc. |
| `browser/supervisor.py`, `supervisor_dialogs.py`, `supervisor_frames.py`, `BRIDGE` logic | **TRANSLATES to Android `WebView` Host (`BrowserAgent.kt`)** | OpenDuet's `BrowserAgent.kt` (`VIEW_WIDTH=1024`, `VIEW_HEIGHT=640`, OpenMinis `VirtualDisplay` + `ImageReader` + `Presentation` off-screen GPU compositing with Canvas fallback, `BRIDGE_DOM_HELPERS`, `CookieManager`, `humanTakeoverWaiter`) directly replaces Playwright + Chromium. **Crucially:** `WebChromeClient` (`onJsAlert`, `onJsConfirm`, `onJsPrompt`, `onJsBeforeUnload` holding `JsResult`/`JsPromptResult` across coroutines) natively eliminates **both** native CDP `Page.javascriptDialogOpening` AND the Browserbase `hermes-dialog-bridge.invalid` XHR hack! `WebViewClient.shouldInterceptRequest` replaces `Fetch.enable`; iframe walks inside `evaluateJavascript` replace OOPIF frame trees (within same-origin / injected JS bounds). |
| `speech/synthesis/*` (cloud SSE/WS + `SentenceChunker` + `text_normalize`) | **TRANSLATES 1:1** | Port `SentenceChunker`, `prepare_spoken_text`, `AudioDeliveryProfile`, and `StreamingTTSProvider` (`elevenlabs`, `gemini`, `openai`, `xai`) onto `OkHttp` SSE/`WebSocket` -> `AudioTrack` (`ENCODING_PCM_16BIT`, `CHANNEL_OUT_MONO`, `MODE_STREAM`). Replace `local.py` (Piper/macOS `say`) with Android `android.speech.tts.TextToSpeech` + optional `sherpa-onnx` Android AAR. |
| `speech/transcription/*` & `voice/*` & `wake_word/*` | **TRANSLATES (Android Audio/JNI)** | Port `Resampler` (16kHz PCM), `_BargeDetector` RMS/percentile gate, and cloud REST/WS clients (`OpenAI`, `Groq`, `ElevenLabs`, `xAI`) using `android.media.AudioRecord` (`VOICE_COMMUNICATION` / built-in `AcousticEchoCanceler`!) + `OkHttp`. Replace `TermuxAudioRecorder` CLI calls completely. Replace `ffmpeg` chunking with `MediaExtractor` + `MediaCodec` (or `ffmpeg-kit` if optional). Replace Python `faster-whisper`/`openwakeword` with `sherpa-onnx` / `whisper.cpp` JNI Android libraries via APK `jniLibs`. Keep BYOK WebRTC `gpt-live` client-side (keys protected by Android Keystore / `EncryptedSharedPreferences`). |
| `hermes_platform/` (`host/*`, `resolver/*`) | **Desktop/Server-Only -> Android Replacement** | Drop Win32/macOS/`/proc/driver/nvidia`/Flatpak/Snap/CLT checks. Replace with `PlatformFacts` querying `Build.SUPPORTED_ABIS`, `ActivityManager.getMemoryInfo`, `ConnectivityManager`, NNAPI/Vulkan/GPU feature flags, and `PackageManager`. Keep the **3-tier passive->inspect->probe** mental model and centralized capability registry so tools never scatter hardware checks. |
| `pm/` (`uv`, `.deb` Termux, `venv` generations, `pm.worker`, `nix_admission`) | **Desktop/CLI-Only (DROP); Keep Resumable Model Downloader** | Static APK compilation via Gradle + Maven replaces runtime `uv`/`venv`/Termux `.deb` orchestration 100%. Extract **only** the `pm/downloader.py` + `pm/store.py` pattern (HTTP Range resume + SHA-256 verification + atomic commit) for downloading on-demand local GGUF/Whisper/TTS model weights into `noBackupFilesDir`/`filesDir/models`. |
| `utils/` (`url_safety.py`, `files.py`, `text.py`, `path_safety.py`, `env.py`) | **TRANSLATES 100%** | **High priority security port:** Implement `utils/url_safety.py` as a custom `okhttp3.Dns` + `EventListener`/interceptor validating resolved `InetAddress` objects (blocking loopback, RFC1918, CGNAT `100.64.0.0/10`, link-local `169.254.0.0/16` metadata, IPv6 ULA/v4-mapped) so OkHttp connects **only** to the validated IP (eliminating DNS-rebinding TOCTOU). Port `utils/text.py` (ANSI/Unicode-Tag U+E0000-E007F preserving TR51 flags/bidi override strip), `utils/path_safety.py` (`canonicalPath` containment), and `utils/files.py` (`File.createTempFile` + `fsync` + atomic rename). |
| `hermes_agent/compat/*` | **Python-Only (DROP)** | No `sys.meta_path` aliasing is needed in a statically typed Kotlin codebase. |

### 5.2 Target Kotlin Module Mapping (`hermes-android/android-harness`)

Existing packages in `hermes-core/src/main/kotlin/com/hermes/android/core/` (`approval/SecurityAndApproval.kt`, `compression/ContextCompressor.kt`, `model/HermesModels.kt`, `persistence/PersistenceAndExport.kt`, `prompt/PromptSystem.kt`, `provider/ProviderAndClients.kt`, `scope/HermesScope.kt`, `skills/SkillManager.kt`) and OpenDuet `engine/` (`SandboxExecutor.kt`, `BrowserAgent.kt`) map cleanly to the new Subsystem 11 Kotlin modules:

1. **`com.hermes.android.core.security.SsrfSafeHttpClient`** (ports `utils/url_safety.py` + `utils/env.py`): Shared `OkHttpClient.Builder` with custom IP-pinning `Dns` validator blocking private/metadata/CGNAT ranges before `Socket.connect`.
2. **`com.hermes.android.core.security.Sanitizers`** (ports `utils/text.py` + `utils/path_safety.py` + `terminal_backends/environment_output.py` scrubber): `stripAnsi()`, `stripUnicodeTagsPreservingFlags()`, `stripBidiOverrides()`, `resolveSafePath()`, and `ExactValueStreamScrubber`.
3. **`com.hermes.android.engine.AndroidTerminalExecutor`** (evolves OpenDuet `SandboxExecutor.kt` + `terminal_backends` `BaseEnvironment` / `ProcessRegistry`):
   - Scrubbed `ProcessBuilder` env (keep only `PATH` with `nativeLibraryDir` + `sandbox_bin`, `HOME=$workspaceDir`, `TMPDIR=$cacheDir/term`).
   - 40%/60% `BoundedOutputCollector` with private temp spill file + live secret masking.
   - `CoroutineScope` + `ProcessRegistry` tracking active foreground/background jobs with `withTimeoutOrNull` cancellation and `destroyForcibly()`.
   - Seamless `WebView` JS execution fallback for `js `/`node ` without needing Termux/bionic binaries.
4. **`com.hermes.android.engine.AndroidBrowserSupervisor`** (evolves OpenDuet `BrowserAgent.kt` + `browser/supervisor*.py`):
   - Wraps `BrowserAgent`'s `WebView` tabs and OpenMinis `VirtualDisplay` + `ImageReader` + `Presentation` compositor.
   - Adds a Kotlin `BrowserSupervisor` attached to each tab tracking `pendingDialogs` (`WebChromeClient.onJsAlert`/`onJsConfirm`/`onJsPrompt` suspended on `CompletableDeferred<DialogResponse>`), frame snapshots, `CookieManager` domain scopes, and `humanTakeoverWaiter` locking (`"bot"` vs `"human"`).
5. **`com.hermes.android.speech.*`** (`StreamingTtsEngine`, `SttClient`, `VoiceModeController`, `BargeInDetector`):
   - Connects directly to BYOK cloud APIs (or on-device Android `TextToSpeech` / `sherpa-onnx` JNI via `nativeLibraryDir`) over `SsrfSafeHttpClient` using `AudioTrack`/`AudioRecord` (with Android hardware `AcousticEchoCanceler` + ported `PLAYBACK_MIN_TRIGGER` / `DEFAULT_BARGE_MULTIPLIER` gating).
6. **`com.hermes.android.core.platform.AndroidPlatformFacts` & `AssetModelDownloader`**:
   - Replaces `hermes_platform/` (device ABI, RAM, NNAPI/Vulkan flags, connectivity) and `pm/downloader.py` (resumable SHA-256 verified downloads into app-private model storage with 256 MiB free-space headroom checks modeled on `pm/recovery.py`).
