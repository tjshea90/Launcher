# CHECKPOINT 1770 — read me first, then TASKS.md

**Written:** 2026-12-02T04:23:56Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `8a9290a5` (this checkpoint is the commit after it)

## Just done
DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed / RAM / CPU in the emulator); heartbeat armed trig_01LWsGPjr9Tb2q48ZDYWfasZ (cron 22 */2 * * *, bound to this session, first firing 06:22Z)

## Do this next
DE2c: (1) read .github/workflows/emulator.yml release-apk step (~line 90) + tools/emulator_scenario.sh sections pr / pr2 + tools/trace_top.py + tools/gate-map.txt; (2) add experiment SWITCHES whose DEFAULT IS UNCHANGED: Gradle props exp.* in app/build.gradle.kts (E1 exclude org.jetbrains.kotlinx + packaging excludes, E2 R8 shrink-only, E3 R8 full, E4 locales en+es) + an emulator.yml input 'variant' passed to the pr2 release build; never change a default (MIRROR_MAIN on = main within seconds); (3) dispatch with gh api -X POST repos/tjshea90/Launcher/actions/workflows/emulator.yml/dispatches (github MCP is down this session), one run per variant, wait on a background timer; (4) write research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md (PROVEN vs ONLY REASONED; emulator is x86 + software GL). Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives: delete it when shipped or only Tj-blocked

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
  e1c530d0 ckpt 1766: DD1 DONE: v0.9.23 released and recorded (run 64); waits on Tj installing it 
  df331ffb ckpt 1765: DD1 v0.9.23 (code 62) shipped, android.yml run 64 id 46741388786 full_build=
  36fa5712 ckpt 1764: gated v0.9.23 (code 62) and pushed it: the handoff self-test, the full unit 
  cdf0032c ckpt 1763: pre-ship: Spanish power-menu texts (lock patch)
  eda61b34 ckpt 1762: DD1 gate dispatched: emulator.yml runs 827 (id 46738625289) 828 (46738631826
  9d209f69 ckpt 1761: DD1b coded: MenuLabels.java + findMenuText in TjAccessibilityService; unit t
  9b09127b ckpt 1760: DD1 written: Spanish lock patch (English power-menu text match)
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
