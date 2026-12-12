# CHECKPOINT 1914 — read me first, then TASKS.md

**Written:** 2026-12-12T17:52:54Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/hs1-handshake-reset` · **builds on:** `79ccb19` (this checkpoint is the commit after it)

## Just done
HS1b: HandshakeReset (once-file marker) + HandshakeResetTest 4/4 green (stub JVM run), wired in TjApplication; v0.9.33 code 72

## Do this next
HS1c: bash ship.sh then dispatch android.yml full_build=true on claude/hs1-handshake-reset, then record-release v0.9.33

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/build.gradle.kts
     M app/src/main/java/com/tj/launcher/TjApplication.java
    ?? app/src/main/java/com/tj/launcher/HandshakeReset.java
    ?? app/src/test/java/com/tj/launcher/HandshakeResetTest.java

## Last ten checkpoints
```
  79ccb19 ckpt 1913: HS1 written into TASKS (Tj's handshake reset ask)
```
