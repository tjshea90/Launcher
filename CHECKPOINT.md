# CHECKPOINT 1757 — read me first, then TASKS.md

**Written:** 2026-11-28T21:39:46Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `54ba69c3` (this checkpoint is the commit after it)

## Just done
DB2 DONE: v0.9.22 (code 61) released and recorded (android.yml run 63 id 46191779451 on d88784c4, BUILDLOG 21:38Z); nq run 826 green with the polling fix; heartbeat trig_018YoH1LNxtFokvRezpWCw1S deleted

## Do this next
Nothing Claude-owned is open. Only Tj-blocked items remain: DB2f (try tile + drawer icon with Kestrel open, send a tablet report; if the shade rows do not expose names the lock-log line says 'found 0'), DB1d, DA1f, CW1g, CX1g. Next release is v0.9.23 / code 62. New work starts only from a Tj message or a tablet report (tools/tablet-intake.sh)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  85046b34 ckpt 1756: DB2 v0.9.22 shipped from ship.sh (tip d88784c4), android.yml full_build=true
  d88784c4 ckpt 1755: gated v0.9.22 (code 61) and pushed it: the handoff self-test, the full unit 
  ebd71c65 ckpt 1754: pre-ship: DB2 helper-free tidy: tile / icon return ends foreground-service a
  5e9d87fc ckpt 1753: DB2 gate read: 4 of 5 runs green (820,821,822,824); 823 base,legacy,y2,b4,o,
  809370e9 ckpt 1752: Usage 91%: paused for the reset; gate runs (5, dispatched 19:59Z) finish on 
  f1341702 ckpt 1751: DB2 gate dispatched 19:59Z: 5 runs (n6,uf,cs2,cu,pf | e1,cs,rt,rb,last | x1,
  0b783578 ckpt 1750: DB2b: td run 819 id 46183229472 = 38 PASS 0 FAIL (two holds both stopped; D1
  e5c15265 ckpt 1749: DB2b: td two-app run in flight (CI, dispatched 19:49Z)
  e9096b6a ckpt 1748: DB2b review fixes: since list cleared at every return, readShade deadline fi
  f5efa53f ckpt 1747: DB2b review fix: Clear all respects its switch; td phase F (two holding apps
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
