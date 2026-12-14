# Architecture, Technical & Design Polish Summary (2026-12-13 / 2026-12-14)

Consolidated summary of the multi-track audit and hardening completed across **PR #47–#51** on `xenoxnotemp/notemp` (`dev`), starting from checkpoint `bc8acdf895e8` (PR #46).

---

## 1. CI & Verification Infrastructure (PR #47)

- **Restored `.github/workflows/composite-verification.yml`** (`34270e8f`): removed a truncated YAML `...` stub at line 54 so the standalone verification workflow builds the reference AAR, composite arm64 AAR, and `SFAxtnd-verification-arm64-debug.apk` (+ `.sha256`) cleanly with verified artifact upload.
- **No core flip / release side effects**: production core selection remains on `sing-box`, `DefaultNetworkListener` contract stays intact, and Xray production activation remains strictly gated on real-device gates D1–D6 per [xray-device-gate-matrix.md](xray-device-gate-matrix.md).

---

## 2. Subscription Parsing, Diagnostics & Network Lifecycle (PR #48 + PR #50)

### Subscription Import & Capability Accuracy (PR #48 — `941fc895`)
- **Settings preservation & migrations:** preserved `"fakeip"` DNS server address for `DnsFakeIpMigration.migrate()`, emitted explicit warnings on removed `type: "rcode"` DNS entries, and mapped `LegacyDnsFakeIpIncompatibleException` to `IMPORT_FAKEIP_INCOMPATIBLE`.
- **Honest parser validation & diagnostics:** preserved `YAMLException` root causes (`IMPORT_YAML_INVALID`), mapped Base64/JSON failures cleanly to `PARSE_ERROR`, restricted `spiderX` path fallback to path-backed transports (fixes Reality over `grpc`), narrowed Trojan share-link parameter allowlists, dropped unimplemented `seed`/`authority` claims from `vlessShareKnown`, validated Hysteria non-UDP and `headerType` (`tcp`/`raw` and `grpc`), and added 6 missing `Unsupported ...` capability diagnostics.
- **Actionable network error categorization:** classified `handshake timeout` under `TLS_TIMEOUT`, HTTP `429`/`504`/`gateway timeout` under `HTTP_STATUS`, and `eof`/`broken pipe` under `CONNECTION`.

### Core Lifecycle, Storage, Routing & Build Cleanliness (PR #50)
- **Storage encoding safety (`KeyValueEntity`):** encoded `Set<String>` element lengths using UTF-8 byte counts (`toByteArray(Charsets.UTF_8).size`) rather than UTF-16 `String.length`, added bounds checks on `stringSet`/`long`/`boolean`/`float` reads, and removed unsafe `!!` in `Parcel` deserialization.
- **Service & receiver lifecycle (`Application`, `BootReceiver`, `BoxService`, `DefaultNetworkMonitor`, `PlatformInterfaceWrapper`, `CommandClient`, `OfflineOutboundProbe`, `LocalResolver`):**
  - Added `ContextCompat.registerReceiver(..., RECEIVER_EXPORTED)` for package-change broadcasts in `Application`.
  - Added `goAsync()` + `finally { pendingResult.finish() }` in `BootReceiver`.
  - Added generation-scoped `stopIfGeneration(token)` and `NonCancellable` cleanup in `DefaultNetworkMonitor` so stale `start()` failures cannot tear down a newer monitor generation.
  - Hardened `BoxService` with `Stopping` guards in `stopAndAlert`, `NonCancellable` teardown in `closeRuntimeResources`, lock-guarded `replaceTun`/`closeTun`, unique `PendingIntent` request codes (`FLAG_UPDATE_CURRENT`), and null-safe debug logging.
  - Synchronized `neighborCallback`, null-checked `NetworkInterface.getNetworkInterfaces()` & `readWIFIState()`, and guarded `supportsMulticast`/`isLoopback`/`isPointToPoint` exceptions in `PlatformInterfaceWrapper`.
  - Tracked active `connectJob` and moved `CommandClient.addHandler` initial callbacks outside `synchronized(additionalHandlers)` locks.
- **Root IPC & diagnostics hygiene (`RootClient`, `RootServer`, `DebugInfoExporter`, `*ReportManager`, `NodeCoreValidator`):**
  - Guarded single-shot continuation settlement (`AtomicBoolean` + `isActive`) and main-thread `unbind` in `RootClient`.
  - Tracked and shut down `tetheringExecutor` in `RootServer.stopTetheringMonitor()` and moved `neighborCallbacks.register`/`unregister` inside `synchronized(neighborCallbacks)`.
  - Destroyed leaked subprocesses on error in `DebugInfoExporter`, replaced shared mutable `SimpleDateFormat` instances and ensured `strippedDir.deleteRecursively()` in `*ReportManager.createZipArchive()`, and cleared `ThreadLocal` `NodeCoreValidationEngine` via `engine.remove()` in `NodeCoreValidator.endBatch()`.
- **Routing, DNS, backup & Gradle (`UserRoutingConfig`, `ClientSettingsConfig`, `BackupManager`, `app/build.gradle.kts`):**
  - Normalized bare IPv4 (`/32`) and IPv6 (`/128`) inputs in `UserRoutingConfig` `IP_CIDR` rules so invalid values cannot turn into catch-all rules; guarded `findProxyOutboundTag(root) == null` and removed dead `needBlock`/`ensureBlockOutbound`.
  - Skipped `rcode://` servers cleanly and bracketed raw IPv6 literals before `URI(...)` parsing in `ClientSettingsConfig.applyDns`.
  - Returned explicit failures on null export streams or unsupported `valueType` values in `BackupManager`.
  - Closed property streams with `.use {}` and deduplicated dependencies/build rules in `app/build.gradle.kts`.
- **Tests:** added JVM regression coverage in `protocol-tests` (`ClientSettingsConfigTest`, `NetworkPlatformAdapterTest`, alongside the PR #48 parser/diagnostics tests).

---

## 3. Compose UI/UX, Material 3, Accessibility & Performance (PR #49 + PR #51)

- **Unified Motion (`UiMotion`, PR #49 — `40cb9a2a`):** consolidated navigation, expand/collapse, bar, and FAB animations onto `UiMotion` tokens (`normalTween`, `quickTween`, `reorderSpring`, `fadeEnter`/`Exit`, `expandEnter`/`shrinkExit`, `barSlideIn`/`Out`, `fabScaleIn`/`Out`), aligned settings subscreen navigation transitions, and resolved `GroupsCard` compilation (`0043eba`).
- **Material 3 Colors & Theme Consistency (PR #49 + PR #51):** added memoized `SemanticColors` (`rememberSemanticColors()`) and light/dark `AnsiColorUtils` palettes; migrated hardcoded `Color(0x...)` and legacy `ServiceRunning`/`ServiceError` usages in `GroupsCard`, `EditRemoteServerScreen`, `TailscaleEndpointScreen` badges, and `ClashModeCard` (`surfaceContainerHigh`); fixed `onPrimaryContainer` icon contrast in `ProfilesCard` and transparent `ListItem` backgrounds inside cards (`ClientSettingsComponents`, `DnsSettingsScreen`, `DnsRoutingContent`, `RuleSetsScreen`).
- **Layout, Edge-to-Edge & Ergonomics:** gated bottom bar `HorizontalDivider` with `AnimatedVisibility` when session panel is hidden, added `.verticalScroll` on `NavigationRail` and `maxLines = 1, overflow = TextOverflow.Ellipsis` on rail/bar labels, fixed `TaildropTransferItem` close button touch target (`48.dp`), removed empty `beta_settings` placeholder card in `CoreSettingsScreen`, and added `.imePadding()` / `.verticalScroll()` across form screens and dialogs.
- **Accessibility & Localization:** supplied localized `contentDescription` labels on interactive `IconButton`s across report screens, `ConnectionsScreen`, `ConnectionDetailsScreen`, `PerAppProxyScreen`, `EditRemoteServerScreen`, and `AppSettingsScreen`; achieved 100% translatable key parity in `values-ru-rRU/strings.xml` and corrected English strings in `values/strings.xml`.
- **Compose Performance & Code Hygiene:** eliminated per-frame `Path`/`PathEffect` allocations in `LineChart`, memoized filtered/sorted/chunked outbound rows in `GroupsCard`, consolidated duplicate `rememberBounceBlockingNestedScrollConnection` helpers into `SheetNestedScroll.kt`, migrated deprecated `.menuAnchor(MenuAnchorType.PrimaryNotEditable)`, `Icons.AutoMirrored.Filled.Sort`, and `androidx.lifecycle.compose.LocalLifecycleOwner`, and removed duplicate imports.

---

## 4. Verification & Device-Gate Status

- **Host CI gates (`build.yml` + `composite-verification.yml`):**
  - 17 ordered Xray patches over `v26.9.9` (`scripts/prepare_xray_core.py`)
  - `sing-box-core` (`v1.14.2`) patch application (`scripts/apply_core_patches.py`)
  - Sequential Go race-detector suites (`go test -race -count=3` on `libbox/xraybridge` and `libbox/composite_harness`)
  - Reference & isolated composite arm64 AAR builds + JNI/API parity + `assembleOtherDebug -PverifyCompositeJni=true` + `verify_composite_apk.py`
  - All `protocol-tests` suites
- **Device Gates (Realme GT 6 — `io.nekonasekai.sfaxtnd`):**
  - Host CI does **not** constitute device evidence. Scenarios **D1–D6** in [xray-device-gate-matrix.md](xray-device-gate-matrix.md) remain open pending execution with `SFAxtnd-verification-arm64-debug.apk` on Realme GT 6.
