# CHECKPOINT 1977 — read me first, then TASKS.md

**Written:** 2026-12-16T06:12:13Z · **tests:** all 14 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/solitaire-helper` · **builds on:** `b5647584` (this checkpoint is the commit after it)

## Just done
HS11 review fixes: helper requests no permission (no made-up drawer icon), status as CLOSE result data, empty host task closed, failed helper start falls back, late/stale close guarded, SK G0 checks, quoting, gate path

## Do this next
CI + emulator sk again, then full gate + release

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md
     M app/src/main/AndroidManifest.xml
     M app/src/main/java/com/tj/launcher/ReturnReset.java
     M app/src/main/java/com/tj/launcher/SolHost.java
     D app/src/main/java/com/tj/launcher/SolHostStatusReceiver.java
     M app/src/test/java/com/tj/launcher/SolHostTest.java
     M solhost/build.gradle.kts
     M solhost/src/main/AndroidManifest.xml
     M solhost/src/main/java/com/tj/solitairehost/CloseReceiver.java
     M solhost/src/main/java/com/tj/solitairehost/HostActivity.java
     M solhost/src/main/java/com/tj/solitairehost/Proto.java
     M solhost/src/test/java/com/tj/solitairehost/ProtoTest.java
     M tools/emulator_scenario.sh
     M tools/gate-map.txt

## Last ten checkpoints
```
  b5647584 ckpt 1976: HS11d: emulator sk part G (helper installed: task in helper, label Solitaire
  7c7c9716 ckpt 1975: HS11: CI wiring (android.yml lint/assemble/verify/publish SolitaireHelper AP
  64a5111d ckpt 1974: HS11c: launcher routes to the helper when installed (same key), asks it to c
  d6adc5ca ckpt 1973: HS11b: solhost module written (manifest, HostActivity, CloseReceiver, Proto,
  9e236b64 ckpt 1972: HS11 written (Tj: helper app for the Solitaire Recents name)
  47901944 ckpt 1971: GO1 DONE: run8 49537089298 pw2 no gain (1006 vs 991); report final (no verif
  892b8529 ckpt 1970: GO1: run7 49531201426: pw fired but no gain (rejected); first open is Render
  1d08ff1c ckpt 1969: GO1: run6 49512960226: pw not verified (first open 755 vs 770 ms); added cpo
  0ee879f5 ckpt 1968: GO1: run5 49503350257 valid (first drawer open 754 vs 423 ms, trace: UI-thre
  7a263eb2 ckpt 1967: GO1: research switch pw (pre-draw hidden app drawer after bind, off by defau
```
