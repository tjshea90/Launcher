# CHECKPOINT 1771 — read me first, then TASKS.md

**Written:** 2026-12-02T04:28:20Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-6258bab3-87op10` · **builds on:** `ef49de51` (this checkpoint is the commit after it)

## Just done
DE2c step 1: experiment switches added to app/build.gradle.kts (-Pexp=trim|loc|r8s|r8f, DEFAULT UNCHANGED when absent) + app/proguard-exp.pro + proguard-exp-shrinkonly.pro; local size builds of base/trim/loc/r8s/r8f started in the background (scratchpad sizes.sh -> scratchpad/sizes.txt, apk-<v>.apk, build-<v>.log)

## Do this next
read scratchpad sizes.txt (path: /tmp/claude-0/-home-user-Launcher/0b6880da-727b-5d3b-825b-c3b0e4bd60bd/scratchpad/sizes.txt): if base failed the Gradle edit is wrong, fix it; if r8s/r8f failed read build-<v>.log for 'Missing class' and add -dontwarn / keep rules to app/proguard-exp.pro; then DE2c step 2: emulator.yml input exp (env ORG_GRADLE_PROJECT_exp, concurrency group + exp), a paired baseline pr2-base.apk, tools/emulator_scenario.sh pr2 measures base then variant (verify + speed-profile only), dispatch with gh api (github MCP down). Heartbeat trig_01LWsGPjr9Tb2q48ZDYWfasZ lives

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  9a94a045 ckpt 1770: DE2 request written into TASKS.md (DE2a-DE2c, Tj: try every lever for speed 
  c645f786 ckpt 1769: DE1d: Tj asked 'none of the report can help?'; second look written (research
  a18a2b57 ckpt 1768: DE1 answered: all 13 claims of the APK-only review checked against source (r
  85c10e2b ckpt 1767: DE1: Tj uploaded the APK-only review doc; its 13 claims are listed in resear
  e1c530d0 ckpt 1766: DD1 DONE: v0.9.23 released and recorded (run 64); waits on Tj installing it 
  df331ffb ckpt 1765: DD1 v0.9.23 (code 62) shipped, android.yml run 64 id 46741388786 full_build=
  36fa5712 ckpt 1764: gated v0.9.23 (code 62) and pushed it: the handoff self-test, the full unit 
  cdf0032c ckpt 1763: pre-ship: Spanish power-menu texts (lock patch)
  eda61b34 ckpt 1762: DD1 gate dispatched: emulator.yml runs 827 (id 46738625289) 828 (46738631826
  9d209f69 ckpt 1761: DD1b coded: MenuLabels.java + findMenuText in TjAccessibilityService; unit t
```

(8 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
