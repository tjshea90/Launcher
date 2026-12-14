# CHECKPOINT 1943 — read me first, then TASKS.md

**Written:** 2026-12-14T06:58:50Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `f47c776` (this checkpoint is the commit after it)

## Just done
HS6b gate: android.yml 49228468925 green (unit+lint+signed build, unpublished); emulator 49228471376 + 49228474337 green; 49228477059 68 PASS 1 FAIL = AN9b (known flake, v0.9.14), rerun an alone 49231137280

## Do this next
read 49231137280 (an); green = android.yml full_build publish on claude/solitaire-patch-fix, record-release.sh v0.9.37

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  f47c776 ckpt 1942: HS6b: dispatched android.yml #82 run 49228468925 (full_build, publish_release
  2f4a2de ckpt 1941: HS6a coded: crop always kept, menu by time, window-free signature + covers ch
  9db137e ckpt 1940: HS6 written into TASKS (Solitaire crop refused / signature wobble)
  2b93757 ckpt 1939: v0.9.36 RELEASED (android.yml run 49223616903 green, Release published) and o
  b4d915d ckpt 1938: gated v0.9.36 (code 75) and pushed it: the handoff self-test, the full unit s
  502d7b5 ckpt 1937: merged yckvme (HS5 v0.9.36 code 75) + code-review fixes in Solitaire calibrat
  01cd688 ckpt 1936: emulator core run 49201861353 green (101 PASS 0 FAIL, base,n,o,ac,e1,x1,rb,la
  00c5f9b ckpt 1935: android.yml run 49201816207 green: signed v0.9.36 APKs as artifact launcher-s
  553d491 ckpt 1934: android.yml: publish_release input (default true) to keep a signed build as a
  b4d9e06 ckpt 1933: HS5 built: Solitaire mode + patch flavour, v0.9.36 code 75; unit 1428 green, 
```
