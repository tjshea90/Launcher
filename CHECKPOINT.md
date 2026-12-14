# CHECKPOINT 1942 — read me first, then TASKS.md

**Written:** 2026-12-14T06:39:36Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-patch-fix` · **builds on:** `2f4a2de` (this checkpoint is the commit after it)

## Just done
HS6b: dispatched android.yml #82 run 49228468925 (full_build, publish_release=false) + emulator gate runs 49228471376 [o,t,bl,last], 49228474337 [x1,ac,rb,ul], 49228477059 [base,e1,n,bs,an] on 2f4a2de1

## Do this next
read those 4 runs (gh api runs/<id> status; emulator: jobs log grep RESULTS/FAIL); all green = dispatch android.yml full_build=true publish_release=true on claude/solitaire-patch-fix, then record-release.sh v0.9.37

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M research/HS5_SOLITAIRE_MODE_2026-12-14.md

## Last ten checkpoints
```
  2f4a2de ckpt 1941: HS6a coded: crop always kept, menu by time, window-free signature + covers ch
  9db137e ckpt 1940: HS6 written into TASKS (Solitaire crop refused / signature wobble)
  2b93757 ckpt 1939: v0.9.36 RELEASED (android.yml run 49223616903 green, Release published) and o
  b4d915d ckpt 1938: gated v0.9.36 (code 75) and pushed it: the handoff self-test, the full unit s
  502d7b5 ckpt 1937: merged yckvme (HS5 v0.9.36 code 75) + code-review fixes in Solitaire calibrat
  01cd688 ckpt 1936: emulator core run 49201861353 green (101 PASS 0 FAIL, base,n,o,ac,e1,x1,rb,la
  00c5f9b ckpt 1935: android.yml run 49201816207 green: signed v0.9.36 APKs as artifact launcher-s
  553d491 ckpt 1934: android.yml: publish_release input (default true) to keep a signed build as a
  b4d9e06 ckpt 1933: HS5 built: Solitaire mode + patch flavour, v0.9.36 code 75; unit 1428 green, 
  2df0ea0 ckpt 1932: HS5: SolitaireMode + SolitaireShot written; TASKS HS5
```
