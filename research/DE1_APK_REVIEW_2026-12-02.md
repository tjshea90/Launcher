# DE1 — verdicts on the third-party "Launcher v0.9.22 Claude Code Review" document (2026-12-02)

**Source:** Tj uploaded `Launcher_V0922_Claude_Code_Review.md` (244 lines): a static audit of the **v0.9.22 APK** by another tool. It never saw the source, so every claim is
checked here against the code, `BRIEF.md`, `TASKS.md`, `LESSONS.md` before it is judged. The file itself is NOT in the repo (upload folder only; Tj can resend it).
**Tj's ask (verbatim):** "Tell me if anything is worth implementing. Keep in mind it only looked at the apk and not source code".
**Rule:** implement NOTHING until Tj picks from the ranked answer. Scope of Tj's speed work stays CY1a (speed / code / RAM / CPU, no look change, each change proven).

Status words: UNVERIFIED, CONFIRMED, WRONG, ALREADY DONE (name the id), WORTH IT, NOT WORTH IT, TJ DECIDES.

| # | Claim in the document (its section) | Status | Evidence |
| :- | :- | :- | :- |
| C1 | R8 minify + resource shrink are OFF; turning them on takes classes.dex 8.0 MB to about 2-3 MB (1, P0) | UNVERIFIED | |
| C2 | kotlinx-coroutines 1.6.4 (857 classes) and the Kotlin stdlib sit on the classpath with zero call sites; drop them (1) | UNVERIFIED | |
| C3 | Packaging excludes (`DebugProbesKt.bin`, `*.kotlin_builtins`, `kotlin-tooling-metadata.json`, `META-INF/*.version`); `probe-commands.txt` sits in the APK root (1) | UNVERIFIED | |
| C4 | `baseline.prof` is a 799-byte stub; a sideloaded app runs un-optimised until bg-dexopt; run `cmd package compile -m speed-profile -f` after install (1) | UNVERIFIED | |
| C5 | The accessibility config listens globally to TYPE_WINDOW_CONTENT_CHANGED with notificationTimeout 0 and INCLUDE_NOT_IMPORTANT_VIEWS; scope it with `setServiceInfo()` when SystemUI is not in front (2A, P0) | UNVERIFIED | |
| C6 | AccessibilityNodeInfo `recycle()` is not guaranteed in `finally` blocks (2A) | UNVERIFIED | |
| C7 | Some of the 9 `findAccessibilityNodeInfosByText` sites could use view ids (locale fragility) (2A) | UNVERIFIED | |
| C8 | 28 `SharedPreferences.commit()` calls in 26 methods stall the main thread on eMMC; change routine ones to `apply()` (2B, P1) | UNVERIFIED | |
| C9 | 63 raw `new Thread` and 19 `Thread.sleep` sites; replace with 1-2 shared executors / HandlerThread (2C, P1) | UNVERIFIED | |
| C10 | `ProcessBuilder` is used in the app process (DexoptWatch.read, SsBatteryStats.read, SsPagesSize.setDensity, TabletReport.ownLog); keep it off the unlock path (2C) | UNVERIFIED | |
| C11 | Memory: only the service overrides onTrimMemory; use RGB_565 / BitmapRegionDecoder for opaque crops; `largeHeap` is on; unused Launcher3 processes `:wallpaper_picker` / `:wallpaper_chooser`; KeepAliveService PSS target under 40-60 MB (2D, P2) | UNVERIFIED | |
| C12 | TjAccessibilityService is a 56K-code-unit / 418-field monolith; split into 4-5 controllers (3, P2) | UNVERIFIED | |
| C13 | Hiding the power-menu Screenshot button and the QS pencil: the overlay is the best non-root way; resource overlay needs root, Device Owner is too blunt; fast open on the dialog window event; pencil cover should be a flat View (4) | UNVERIFIED | |

## Answer for Tj (fill in last)
(ranked list: worth implementing / already done / wrong because an APK-only view cannot see the source / not worth the risk)
