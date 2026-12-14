# CHECKPOINT 1928 — read me first, then TASKS.md

**Written:** 2026-12-14T01:08:35Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-security-audit-wffkeq` · **builds on:** `aab31a90` (this checkpoint is the commit after it)

## Just done
AI Hub 0.9.35 round: kept nothing. Fixes 3,4,5 tried; td TD5 failed 3 runs (49186934211, 49187795006, 49188631530) even with only fix 3; v0.9.34 td passed (49186146818). App code restored to v0.9.34. Skipped 1,2,6,7 (owner decisions).

## Do this next
Nothing to ship. Optional: rerun td on v0.9.34 to see whether TD5 is flaky there too; if fix 3 (NO_ANIMATION in RouterActivity.startOurs when prearm) is wanted, retry with the emulator td section.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  aec32a66 ckpt 1927: gated v0.9.35 (code 74) and pushed it: the handoff self-test, the full unit 
  f091646a ckpt 1926: pre-ship: Return paths: Launcher3 start without window animation on a return
  5d98deac ckpt 1925: gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit 
  eda7cbc7 ckpt 1924: pre-ship: AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescu
  69232dbe ckpt 1923: HS3d: Tj keeps the reset/fresh-install defaults; HS2/HS3 done
  9cc55059 ckpt 1922: HS3c green: ci.yml 49013410355; no release
  c5e79d2c ckpt 1921: HS3: guard both ways (only Tj's toggle writes unlock switches; stored ON sta
  db7010fe ckpt 1920: HS2d green: ci.yml 49012806640 (unit tests + lint), android.yml gates 490127
  667c618b ckpt 1919: HS2: remove v0.9.33's one-time double erase reset (HandshakeReset); guard te
  28eb90df ckpt 1918: HS1 SHIPPED v0.9.33 (code 72), recorded
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
