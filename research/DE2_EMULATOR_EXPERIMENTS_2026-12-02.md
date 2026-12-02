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

## Step 2 — release-variant sizes (local `:app:packageRelease`, unsigned, nothing leaves the container) — in progress
