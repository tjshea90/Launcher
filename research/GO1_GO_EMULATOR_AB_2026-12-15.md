# GO1 - Launcher speed A/B on an Android 10 Go emulator (2026-12-15)

Tj (2026-12-15 05:21Z, verbatim): "Start a github runner with an android 10 go emulator which matches my tablet specs as much as possible and install the launcher app from my github repo. Do extensive a/b testing and logging. Experiment with different viable ways to speed up any part of the launcher and improve the code efficiency by testing different settings, different code, etc. Build a report with any verified improvements based on data from the emulator"
Tj (05:32Z): "The testing may take as long as needed"

How to rerun: `emulator.yml`, ref = branch, inputs `sections=gb`, `device=go` (optional `exp=<switches>` for a code variant, `shots=true`). Section code: `tools/gb_section.sh` (research, ZERO checks); frame parser `tools/gb_frames.py`; trace parser `tools/gb_trace.py`. Each run writes `gb-raw.csv` (every sample) and `gb-summary.txt` (median/min/max/n) and prints them as `INFO GB` lines in the job log (the job log is the record here: the artifact zip could not be downloaded from this container).

## BOTTOM LINE

RESULTS_PLACEHOLDER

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
| RUN6_PLACEHOLDER | v0.9.40 + switch `pw` | normal build vs "pre-draw the drawer" build, same rounds | see below |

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

VARIANT_PLACEHOLDER

## Settings tested

- **Animator duration scale 0.5 vs 1** (a system Developer option, not the launcher's): run 49503350257 n=6 each: open 390 vs 423 ms (-8 %), CPU ticks 93 vs 118 (-21 %), but jank 19 % vs 5 % (more frames over 16 ms; the slide has fewer, heavier frames). Run 3: open 421 vs 426 ms, CPU -22 %. Verdict: **saves CPU, not visible time; not recommended as a speed fix** (it also speeds every other app's animations, Tj's choice).
- **Keep-alive service OFF vs ON under memory pressure** (tmpfs hog until swap is full and MemAvailable 25-60 MB): oom_score_adj 100 (off, the accessibility binding already protects it) vs 50 (on). Launcher killed: run 2: 1/8 off, 0/4 on; run 4: 1/8 off, 1/4 on; run 5: 1/8 off, 0/4 on. Each kill came in a trial where lmkd killed dozens of other processes first. Home after a kill: 190-288 ms instead of 62-99. Verdict: **no measurable benefit from keep-alive on top of the accessibility binding; not verified as an improvement.**
- Earlier emulator work (research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md) already measured R8 shrink/optimise, trimming Kotlin leftovers, locale filtering and the accessibility event cost: no cold-start or CPU win; not repeated here.

## Not tested / limits

- Real ARM timings and the Mali GPU: only the tablet can show them.
- Baseline profile on first install: the emulator compiles with `speed-profile` right after install, with an almost empty profile (as on the tablet after an update until the nightly background compile).
- The HOME check printed "No activity found" in run 49503350257 (the resolve call lacked `-a MAIN`; fixed afterwards); the launcher was resumed in every round, so the run is valid.
