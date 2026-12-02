# CHECKPOINT 1800 — read me first, then TASKS.md

**Written:** 2026-12-02T20:28:45Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-94fbfcd6-hapgan` · **builds on:** `09628a02` (this checkpoint is the commit after it)

## Just done
gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit suite + lint
and the versionCode check all passed here. NOT yet built - GitHub has not been asked.

## Do this next
TRIGGER THE BUILD: mcp__github__actions_run_trigger, method run_workflow, workflow
android.yml, ref main, inputs {"full_build": "true"}. When that run is green,
confirm the Release is published (get_release_by_tag is enough) and then run:
  bash tools/record-release.sh v0.9.24 "v0.9.24: Hidden apps screen off the main thread (G3), no Launcher3 state built for a Hidden apps reload in Quickstep (G8), drawer index built on first use (G5); no look or function change"

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  09628a02 ckpt 1799: DG1h: gate green after reruns (874 mu, 875 cs, 876 control mu); LESSONS DG1 
  9aed88aa ckpt 1798: DG1h gate read 20:12Z: 871 (o,rb,ss,ul) GREEN; 873 (base,legacy,n,ac,cs) 95 
  c331b324 ckpt 1797: DG1h: gate dispatched 19:49Z on ccr-94fbfcd6-hapgan (head 0d9baf82): runs 87
  3d2f4828 ckpt 1796: DG1: G8 + G3 + G5 coded, unit tests + lint green, code-review high done; gat
  62b2b820 ckpt 1795: DG1 review fixes: error state, switch jump, default icon + worker cache chec
  b3ff615f ckpt 1794: DG1a/b + G5 written (G8 reloadLauncherIfPresent, G3 HiddenAppsActivity worke
  96338d9b ckpt 1793: DG1: Tj said GO (no RAM-logging): TASKS DG1a-f written, heartbeat trig_01Gu6
  d8aa17e5 ckpt 1792: DF1: Tj asked if the 400-line comprehensive review is worth building; verdic
  c9bd92d8 ckpt 1791: DE2 DONE 07:20Z: all experiments finished and written (research file BOTTOM 
  633aaf7f ckpt 1790: DE2g pr4 v2: first pr4 runs 860 862 (0 launcher ticks idle, service-OFF was 
```
