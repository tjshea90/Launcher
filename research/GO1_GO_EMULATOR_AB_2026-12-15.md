# GO1 - Launcher speed A/B on an Android 10 Go emulator (2026-12-15)

Tj (2026-12-15 05:21Z, verbatim): "Start a github runner with an android 10 go emulator which matches my tablet specs as much as possible and install the launcher app from my github repo. Do extensive a/b testing and logging. Experiment with different viable ways to speed up any part of the launcher and improve the code efficiency by testing different settings, different code, etc. Build a report with any verified improvements based on data from the emulator"
Tj (05:32Z): "The testing may take as long as needed"

How to rerun: `emulator.yml`, ref = branch, inputs `sections=gb`, `device=go` (optional `exp=<switches>` for a code variant, `shots=true`). Section code: `tools/gb_section.sh` (research, ZERO checks); frame parser `tools/gb_frames.py`; trace parser `tools/gb_trace.py`. Each run writes `gb-raw.csv` (every sample) and `gb-summary.txt` (median/min/max/n) and prints them as `INFO GB` lines in the job log (the job log is the record here: the artifact zip could not be downloaded from this container).

## BOTTOM LINE

**No change is verified as a speed improvement, so nothing is recommended for shipping and no release was made.** What the data does show:

1. The launcher is already fast where it is used most: a Home press reaches the launcher's screen in about 20 ms on this emulator (the RouterActivity hop is 4-12 ms of that), a cold start in about 210 ms, a warm drawer open in about 420 ms (25 frames of the slide animation itself).
2. **The one slow spot is the app drawer's FIRST open after the launcher process starts: 750-1000 ms instead of about 420 ms**, in every run (5 runs, 9 of 9 cold starts each). Traces put it on the graphics side: the main thread is mostly waiting for the render thread, which does first-time drawing work, plus one 100-150 ms hardware-layer build. It happens once per process start; the tablet keeps the process alive (accessibility binding, oom_score_adj 100), so Tj meets it after a reboot, an update or a rare low-memory kill, not many times a day.
3. Two code fixes for it were built behind test switches and measured against the normal build in the same emulator boot: drawing the hidden drawer early (`pw`) and rendering it once off screen on the GPU (`pw2`). Both ran as intended (logged in every process) and **neither helped**: 755 vs 770 ms and 771 vs 753 ms (`pw`), 1006 vs 991 ms (`pw2`), n=9 each. Rejected; the switches stay in the build, off.
4. Settings: animator speed 0.5x saves about 21 % CPU on the drawer slide but not visible time and raises the frames over 16 ms; the keep-alive switch leans helpful but is not proven: under heavy memory pressure the launcher was killed in 7 of 24 trials with it off and 1 of 12 with it on (runs 49478174802, 49503350257, 49512960226; too few trials to rule out chance), and after a kill the system restarted the process at once (the accessibility binding), so the next Home press was only 20-190 ms slower.
5. Next useful step, only if Tj wants it: one `dumpsys gfxinfo com.tj.launcher` right after a reboot and the first drawer open on the tablet itself (Mali GPU, real ARM cores), to see whether the first-open penalty is real there; the emulator's software GPU may exaggerate it.

## The emulator vs the tablet

| | Tablet (Tj's report) | Emulator (`device=go`) | |
|---|---|---|---|
| Android | 10 Go (API 29) | API 29 userdebug, root | matched |
| Low-RAM mode | `ro.config.low_ram=true` | true (the `-prop` did not take; set by root setprop + framework restart, phase D checks it) | matched |
| RAM | 2 GB | MemTotal 1992 MB | matched |
| CPU | MT8168B, 4x Cortex-A53, 32-bit ARM | 4 cores x86 on a fast cloud host | count matched, speed NOT |
| GPU | Mali (hardware) | SwiftShader (software GL on the CPU) | NOT matched |
| Screen | 600x1024, 170 dpi, font 1.2 | wm size 600x1024, density 170, font_scale 1.2 | matched |
| Heap / zram / lmkd | not in the tablet report | heapsize 512m, zram 1.5 GB, lmkd minfree levels 18432..46080 | ASSUMED (emulator values) |

So: compare variants INSIDE one run (same boot, interleaved rounds, order flipped each round). Ratios and "where the time goes" carry to the tablet; milliseconds do not (the tablet's A53s are several times slower, its GPU is real).

## Runs (all `sections=gb device=go`, job logs on GitHub Actions, repo tjshea90/launcher)

| Run | Build benchmarked | What | Valid |
|---|---|---|---|
| 49472255391 | v0.9.39 (main 42d462f) + test tools | first pass; script fixes | partly (methods fixed after it) |
| 49478174802 | v0.9.39 | 10 rounds base, cold x9, keep-alive x12 | yes |
| 49484850956 | v0.9.39 | router timeline, first vs second drawer open x9, anim with warm-up | yes |
| 49493287519 | v0.9.40 (Solitaire change merged) | + traces | NO: HOME stopped pointing at the launcher in round 1, the stock launcher was measured afterwards; a HOME check/repair was added before every round |
| 49503350257 | v0.9.40 | full repeat + traces of first/second drawer open and a Home press | yes |
| 49512960226 | v0.9.40 normal vs switch `pw` | full set, both builds in the same interleaved rounds | yes |
| 49531201426 | v0.9.40 normal vs `pw` (focus mode `cpo`) | cold start + first/second drawer open, traces, simpleperf CPU profile, `pw` log check | yes |
| 49537089298 | v0.9.40 normal vs switch `pw2` (`cpo`) | same, for the off-screen GPU render | yes (simpleperf recorded nothing this time) |

v0.9.40 changed only Solitaire handling behind the handshake; nothing in the measured paths.

## Baseline (v0.9.40, run 49503350257; medians, min-max, n)

- Home press from an app, through RouterActivity (the only HOME activity, a no-display trampoline): marker -> Launcher onResume **20 ms** (16-26, n=20). Straight to Launcher (no trampoline): 16 ms (9-29, n=20). Event timeline of one router press: system creates the router record +8, router asks to finish +15, its onCreate returned +15, Launcher resumed +20. The trampoline costs about 4-12 ms on this host (run 3: 35 vs 22.5 ms).
- Real HOME key (`input keyevent`): 95.5 ms (91-101, n=20); about 80 ms of that is the `input` tool starting, the launcher's part is the same chain as above.
- Traced Home press (launcher process): main thread 17-22 ms, RenderThread 8-10 ms; one frame.
- Cold Home (process killed): total 212 ms (176-234), Launcher onResume 87 ms (66-97), n=9. (Run 3 on v0.9.39: 297 / 154; run-to-run spread of the shared runner is large, so cold numbers are compared only inside one run.)
- App drawer, warm open: 423 ms / 25 frames (406-440, n=10), jank 6 %, p90 frame 14.5 ms, 115 CPU ticks for open + flings.
- **App drawer, FIRST open after the process starts: 754 ms (720-803, n=9) vs the second open 423 ms (407-441), 9 of 9.** Run 3: 904 vs 438.
- Memory after use: PSS 37-48 MB (java 4.3 MB, code 11.7 MB, native 12-23 MB moving with the GL caches).

## Where the first drawer open goes (atrace, 3 + 3 traces, run 49503350257)

| | first open after start | second open |
|---|---|---|
| launcher main thread, sum | 744 / 767 / 754 ms | 60 / 82 / 95 ms |
| of it `draw` (display-list recording) | 720 / 742 / 732 ms over 22-25 frames | 49 / 53 / 83 ms |
| RenderThread, sum | 785 / 799 / 783 ms | 183 / 186 / 400 ms |
| one `flush_layers` | 101 / 99 / 113 ms | none |

So the first open is slow because the UI thread records the drawing of the hidden app list for the first time (and a hardware layer is built once), on every frame of the slide; the second open reuses it. That is code work in the launcher, not GPU work, so it should also show on the tablet (A53 cores are slower at exactly this).

## Code variants for the first drawer open (switches in `app/build.gradle.kts`, `Launcher.bindAllApplications`, default OFF)

| Switch | What it does | Fired? | First open, normal vs variant (median, n=9 each, same boot) | Verdict |
|---|---|---|---|---|
| `pw` (BuildConfig.GO1_PREWARM) | once per process, when idle after the apps are bound: the hidden list is made VISIBLE (alpha stays 0) for two frames, so its views record their drawing early | yes (13 log lines in run 49531201426) | run 49512960226: 770 vs 755 ms; run 49531201426: 753 vs 771 ms; second open 407-423 both | **no gain, rejected** |
| `pw2` (BuildConfig.GO1_PREWARM_RT) | the list is recorded into a private RenderNode and rendered for real into an off-screen ImageReader by a second HardwareRenderer (same render thread and GPU context), 4 ms of main thread | yes (13 log lines, "600x915, main thread 4 ms") | run 49537089298: 991 vs 1006 ms (this runner was slower overall) | **no gain, rejected** |

Why they did not help: the render thread skips a view it cannot see (alpha 0), which rules out `pw`; `pw2` drew the real content at full alpha, so the remaining first-open cost is not the shader programs or icon textures of the list itself. The atrace data still shows one `flush_layers` of 100-150 ms and slower `eglSwapBuffers` / `dequeueBuffer` on every frame of the first open only, which points at the window's own graphics state for the slide (its animation layer and buffers) on this software GPU. Going further needs a trace from the tablet's real GPU; on the emulator the next attempt would be guessing.

Also measured along the way (warm rounds of run 49512960226, normal vs `pw`, n=20 or 10): Home via router 20 vs 19 ms, direct 12.5 vs 11.5, HOME key 94 vs 95, warm drawer 415 vs 423 ms, cold start 218 vs 223 ms, PSS 47 vs 44 MB: the switch costs nothing measurable either.

## Settings tested

- **Animator duration scale 0.5 vs 1** (a system Developer option, not the launcher's): run 49503350257 n=6 each: open 390 vs 423 ms (-8 %), CPU ticks 93 vs 118 (-21 %), but jank 19 % vs 5 % (more frames over 16 ms; the slide has fewer, heavier frames). Run 3: open 421 vs 426 ms, CPU -22 %. Verdict: **saves CPU, not visible time; not recommended as a speed fix** (it also speeds every other app's animations, Tj's choice).
- **Keep-alive service OFF vs ON under memory pressure** (tmpfs hog until swap is full and MemAvailable 25-60 MB): oom_score_adj 100 (off, the accessibility binding already protects it) vs 50 (on). Launcher killed: run 49478174802: 1/8 off, 0/4 on; run 49503350257: 1/8 off, 0/4 on; run 49512960226: 5/8 off, 1/4 on (run 49493287519 is left out, invalid). Total 7/24 off vs 1/12 on. Each kill came in a trial where lmkd killed dozens to hundreds of other processes first. Home right after: the system had already restarted the process (accessibility binding), resume 22-288 ms vs 46-101 normal. Verdict: **leans helpful, not verified** (a difference this size in 36 trials can still be chance); a longer hog run (40+ trials per side) would settle it if Tj wants keep-alive switched on by default.
- Earlier emulator work (research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md) already measured R8 shrink/optimise, trimming Kotlin leftovers, locale filtering and the accessibility event cost: no cold-start or CPU win; not repeated here.

## Not tested / limits

- Real ARM timings and the Mali GPU: only the tablet can show them.
- Baseline profile on first install: the emulator compiles with `speed-profile` right after install, with an almost empty profile (as on the tablet after an update until the nightly background compile).
- Simpleperf: per-thread CPU samples were too few to name single hot functions; the useful result is that the main thread is mostly WAITING during the first open (few CPU samples while its draw sections last 700+ ms).
- The HOME check printed "No activity found" in runs 49503350257-49537089298 (the resolve call lacked `-a MAIN`; fixed afterwards); the launcher was resumed in every round, so the run is valid.
