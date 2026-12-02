# DE2 — experiments: does anything measurably improve speed / RAM / CPU? (Tj, 2026-12-02: "Whatever could possibly improve speed and ram and cpu efficiency, try it in the emulator and see if it helps")

**Rules:** the switches live in `app/build.gradle.kts` (`-Pexp=trim,loc,r8s,r8f`, or the env var `ORG_GRADLE_PROJECT_exp`; emulator.yml input `exp`). With NO switch the build is exactly the old one
(MIRROR_MAIN is on: a changed default would be on `main` within seconds). Keep PROVEN (a measurement, noise stated) apart from ONLY REASONED. The emulator is x86 with software GL, the tablet is 32-bit ARM
with a Mali GPU: ratios carry over, milliseconds do not. Noise from DA1: cold start +-40 ms, PSS +-1 MB.
Candidates: **trim** (no kotlinx-coroutines + packaging leftovers), **loc** (English + Spanish translations only; the second tablet is Spanish), **r8s** (R8 shrink only: nothing renamed or rewritten),
**r8f** (R8 full), E5 (upper bound of the accessibility event cost: not built yet).

## Step 1 — SIZES, local debug builds (2026-12-02 04:2x UTC; no emulator, no Actions minutes) [PROVEN, sizes only]
`bash tools/gradle.sh :app:assembleDebug -Pexp=<v>`; numbers are the sums of the APK entries (the APK FILE size is useless here: AGP's incremental packaging leaves dead space in the zip).
| variant | all classes*.dex | resources.arsc | all entries | files | note |
| :- | -: | -: | -: | -: | :- |
| base (no switch) | 10,211,828 | 1,034,232 | 11,987,578 | 754 | debug dexing (many dex files, debug info): bigger than the release dex of about 8.0 MB |
| trim | 8,976,852 (-1.23 MB, -12 %) | 1,034,232 | 10,696,748 (-10.8 %) | 707 | the coroutines classes are gone; `DebugProbesKt.bin` and `kotlin/*.kotlin_builtins` gone |
| loc | 10,211,828 | 224,096 (-810 KB, -78 %) | 11,177,442 (-6.7 %) | 754 | English + Spanish only |
| r8s (debug mode) | 3,106,508 (-69 %, ONE dex) | 943,644 | 4,741,017 (-60 %) | 656 | tree shaking only |
| r8f (debug mode) | identical to r8s | | | | AGP runs R8 in a light debug mode for a DEBUGGABLE build (no renaming, no optimising), so full R8 only shows in a RELEASE build: step 2 |

## Step 2 — RELEASE-variant sizes (local `bash tools/gradle.sh :app:packageRelease -Pexp=<v>`, unsigned; 2026-12-02 04:30-04:33 UTC) [PROVEN, sizes only]
This is the build that ships. (The debug rows above are only the "what does R8 do to a debuggable build" side note: AGP runs R8 in a light mode there, so r8s = r8f.)
| variant | classes.dex | resources.arsc | all entries | files | baseline.prof | APK file (stat) |
| :- | -: | -: | -: | -: | -: | -: |
| base (what ships today) | 8,191,352 | 1,010,076 | 9,936,714 | 741 | 797 B | 9,759,124 |
| r8s (shrink only) | 2,648,464 (-67.7 %) | 915,036 | 4,247,889 (-57.3 %) | 660 | 628 B | 4,079,474 |
| r8f (shrink + optimise + rename) | 1,398,020 (-82.9 %) | 957,648 | 3,049,643 (-69.3 %) | 674 | 1,055 B | 2,878,047 |
| r8f + trim + loc | 1,398,136 | 189,172 (-81.3 %) | 2,224,907 (-77.6 %) | 628 | 1,054 B | 2,087,728 |
Reading: (1) R8 removes two thirds (shrink) to five sixths (full) of the code that is in the APK today and never runs (unused Launcher3 / AndroidX / Kotlin classes). (2) `trim` adds nothing on top of R8 (R8 already drops the unused
coroutines classes); on its own it is -1.2 MB of dex (debug table). (3) `loc` -810 KB of resources.arsc, in every combination. (4) The baseline profile survives R8: AGP hands it to R8, which rewrites it to the renamed / inlined code
(797 -> 1,055 B for r8f); if R8 did NOT rewrite it, the full-R8 profile would match nothing, so the paired run MUST show `profile hot=` counts for r8f (section pr2 prints them).
What this does and does NOT prove: smaller files. Whether it is faster or lighter in RAM is the question of steps 3 and up (paired emulator runs); the guess is "yes for odex size and PSS, little for cold start".
Open worry for r8f only: the renamed code must still boot, lock, unlock and open the power menu. That needs the lock-safety gate (`tools/gate.sh` core) on a MINIFIED debug apk (`exp=r8f`), not just a size number.
