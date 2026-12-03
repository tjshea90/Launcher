# CHECKPOINT 1826 — read me first, then TASKS.md

**Written:** 2026-12-03T20:48:46Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `4dfe546d` (this checkpoint is the commit after it)

## Just done
DK1a evidence: YT Lite 1.5.0 report shows the big accessibility cost is Compose semantics-tree work done whenever ANY service is bound; soft mute (event mask) only removes the send/parcel part; deep sleep (no service bound in Quickstep unlocked) is the real lever and needs lockReceiver + volume-code + onServiceConnected guests handled; written to research/A11Y_COST_2026-12-03.md

## Do this next
DK1a rest: read TjAccessibilityService.startLockNumber/lockReceiver (~3047-3110), TjApplication, Mode.set, KeepAliveService, ProfileSession, RouterActivity, tools/gate-map.txt + emulator_scenario.sh; then decide soft mute + opt-in deep sleep and write A11yProfile.java (pure) + A11yProfileTest. Parallel lanes: browser AX1c code done + tests green locally (core+app+gecko compile), NOT yet shipped: bump geckoapp versionCode 227 / 0.3.0-alpha126, bash tools/sync-ext-version.sh, bash ship.sh gecko with docs/handoff/ALPHA126_RELEASE_NOTE.txt, ONE dispatch; linkmeter branch ccr-08246583-9xx85y has HANDOFF block + LM1 plan (wip c3f0a54), design: dormant controller (CallWatch hold only if floatOn or pinned) + opt-in self-toggle with WRITE_SECURE_SETTINGS grant. Heartbeat trig_017AmLwDveEDrbNwXQeGFHz2

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  884c0fea ckpt 1825: DK1a: launcher service facts verified against code + Tj's own tablet report;
  eea98408 ckpt 1824: DK1 written: Tj's accessibility request (launcher part + five other-AI revie
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
