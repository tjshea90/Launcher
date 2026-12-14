# CHECKPOINT 1926 — read me first, then TASKS.md

**Written:** 2026-12-14T00:14:49Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-security-audit-wffkeq` · **builds on:** `db9bdd76` (this checkpoint is the commit after it)

## Just done
pre-ship: Return paths: Launcher3 start without window animation on a return, back-to-custom tile activity without a window, return planning off the main thread

## Do this next
ship.sh gates and releases this

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/build.gradle.kts

## Last ten checkpoints
```
  5d98deac ckpt 1925: gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit 
  eda7cbc7 ckpt 1924: pre-ship: AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescu
  69232dbe ckpt 1923: HS3d: Tj keeps the reset/fresh-install defaults; HS2/HS3 done
  9cc55059 ckpt 1922: HS3c green: ci.yml 49013410355; no release
  c5e79d2c ckpt 1921: HS3: guard both ways (only Tj's toggle writes unlock switches; stored ON sta
  db7010fe ckpt 1920: HS2d green: ci.yml 49012806640 (unit tests + lint), android.yml gates 490127
  667c618b ckpt 1919: HS2: remove v0.9.33's one-time double erase reset (HandshakeReset); guard te
  28eb90df ckpt 1918: HS1 SHIPPED v0.9.33 (code 72), recorded
  c400a939 ckpt 1917: HS1c gate green (#75 #930 #931 #932); dispatching android.yml full_build=tru
  825f9754 ckpt 1916: HS1d: triple-Home failsafe self-cancels (code reading), told Tj, not fixed
```

(6 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
