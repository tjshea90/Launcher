# CHECKPOINT 1941 — read me first, then TASKS.md

**Written:** 2026-12-14T06:36:23Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `9db137e` (this checkpoint is the commit after it)

## Just done
HS6a coded: crop always kept, menu by time, window-free signature + covers check, day key sol_cal_day2; v0.9.37 code 76; SolitaireModeTest updated (local Gradle impossible: dl.google.com blocked by the proxy)

## Do this next
HS6b: run the unit suite + lint on GitHub (android.yml full_build=false on claude/solitaire-patch-fix), then emulator gate runs from tools/gate.sh 32cf6dcc, then full build

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/build.gradle.kts
     M app/src/main/java/com/tj/launcher/SolitaireMode.java
     M app/src/main/java/com/tj/launcher/SolitaireShot.java
     M app/src/main/java/com/tj/launcher/TjAccessibilityService.java
     M app/src/test/java/com/tj/launcher/SolitaireModeTest.java

## Last ten checkpoints
```
  9db137e ckpt 1940: HS6 written into TASKS (Solitaire crop refused / signature wobble)
  2b93757 ckpt 1939: v0.9.36 RELEASED (android.yml run 49223616903 green, Release published) and o
  b4d915d ckpt 1938: gated v0.9.36 (code 75) and pushed it: the handoff self-test, the full unit s
  502d7b5 ckpt 1937: merged yckvme (HS5 v0.9.36 code 75) + code-review fixes in Solitaire calibrat
  01cd688 ckpt 1936: emulator core run 49201861353 green (101 PASS 0 FAIL, base,n,o,ac,e1,x1,rb,la
  00c5f9b ckpt 1935: android.yml run 49201816207 green: signed v0.9.36 APKs as artifact launcher-s
  553d491 ckpt 1934: android.yml: publish_release input (default true) to keep a signed build as a
  b4d9e06 ckpt 1933: HS5 built: Solitaire mode + patch flavour, v0.9.36 code 75; unit 1428 green, 
  2df0ea0 ckpt 1932: HS5: SolitaireMode + SolitaireShot written; TASKS HS5
  2ff8171 ckpt 1931: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit s
```
