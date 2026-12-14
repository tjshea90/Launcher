# CHECKPOINT 1930 — read me first, then TASKS.md

**Written:** 2026-12-14T01:15:45Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-security-audit-wnlevu` · **builds on:** `ea7fbc59` (this checkpoint is the commit after it)

## Just done
dropped fix 3 (NO_ANIMATION) after td bisect; tmp branches a,b,c can be deleted

## Do this next
re-run td twice on head, then ship.sh + android.yml full_build + record-release v0.9.35

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  77d4243e ckpt 1929: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  4adcae96 ckpt 1928: HS4: double Home = tile path (beginReturn/finishReturn, VIA_HOME2), tests + 
  aec32a66 ckpt 1927: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  f091646a ckpt 1926: pre-ship: Return paths: Launcher3 start without window animation on a return
  5d98deac ckpt 1925: gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit 
  eda7cbc7 ckpt 1924: pre-ship: AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescu
  69232dbe ckpt 1923: HS3d: Tj keeps the reset/fresh-install defaults; HS2/HS3 done
  9cc55059 ckpt 1922: HS3c green: ci.yml 49013410355; no release
  c5e79d2c ckpt 1921: HS3: guard both ways (only Tj's toggle writes unlock switches; stored ON sta
  db7010fe ckpt 1920: HS2d green: ci.yml 49012806640 (unit tests + lint), android.yml gates 490127
```

(5 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
