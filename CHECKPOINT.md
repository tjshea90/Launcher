# CHECKPOINT 1925 — read me first, then TASKS.md

**Written:** 2026-12-13T21:58:36Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/launcher-ai-audit-fixes-7p48ga` · **builds on:** `eda7cbc7` (this checkpoint is the commit after it)

## Just done
gated v0.9.34 (code 73) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.34 "AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescue cleared, task list parse and failed dumpsys, Quickstep tile list, fewer rebuilds and flash writes, setup log kept, back-to-custom tile switch"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  eda7cbc7 ckpt 1924: pre-ship: AI Hub audit: triple-Home escape works (HS1d), stale PIN-pad rescu
  69232dbe ckpt 1923: HS3d: Tj keeps the reset/fresh-install defaults; HS2/HS3 done
  9cc55059 ckpt 1922: HS3c green: ci.yml 49013410355; no release
  c5e79d2c ckpt 1921: HS3: guard both ways (only Tj's toggle writes unlock switches; stored ON sta
  db7010fe ckpt 1920: HS2d green: ci.yml 49012806640 (unit tests + lint), android.yml gates 490127
  667c618b ckpt 1919: HS2: remove v0.9.33's one-time double erase reset (HandshakeReset); guard te
  28eb90df ckpt 1918: HS1 SHIPPED v0.9.33 (code 72), recorded
  c400a939 ckpt 1917: HS1c gate green (#75 #930 #931 #932); dispatching android.yml full_build=tru
  825f9754 ckpt 1916: HS1d: triple-Home failsafe self-cancels (code reading), told Tj, not fixed
  8125b5b9 ckpt 1915: HS1c gate dispatched on 21af0ce4: emulator #930 49006558269 base,e1,n,ac; #9
```
