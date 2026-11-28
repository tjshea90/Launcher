# CHECKPOINT 1753 — read me first, then TASKS.md

**Written:** 2026-11-28T21:22:45Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `claude/fervent-bardeen-ursmax` · **builds on:** `280c757c` (this checkpoint is the commit after it)

## Just done
DB2 gate read: 4 of 5 runs green (820,821,822,824); 823 base,legacy,y2,b4,o,nq,pk had ONE fail NQ2b (prefs read once after 2 s; two native SIGSEGV in base); nq solo run 825 green on same product code; NQ2b now polls 10 s

## Do this next
HEARTBEAT trig_018YoH1LNxtFokvRezpWCw1S. Dispatch emulator.yml sections=nq once to prove the polling fix, then bash ship.sh 'DB2 helper-free tidy' (v0.9.22 code 61), android.yml full_build=true on claude/fervent-bardeen-ursmax, get_release_by_tag v0.9.22, record-release.sh, TASKS DB2a-e ticks, HANDOFF 0zi, answer Tj PROVEN vs ONLY REASONED, delete heartbeat

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  809370e9 ckpt 1752: Usage 91%: paused for the reset; gate runs (5, dispatched 19:59Z) finish on 
  f1341702 ckpt 1751: DB2 gate dispatched 19:59Z: 5 runs (n6,uf,cs2,cu,pf | e1,cs,rt,rb,last | x1,
  0b783578 ckpt 1750: DB2b: td run 819 id 46183229472 = 38 PASS 0 FAIL (two holds both stopped; D1
  e5c15265 ckpt 1749: DB2b: td two-app run in flight (CI, dispatched 19:49Z)
  e9096b6a ckpt 1748: DB2b review fixes: since list cleared at every return, readShade deadline fi
  f5efa53f ckpt 1747: DB2b review fix: Clear all respects its switch; td phase F (two holding apps
  b88ff037 ckpt 1746: DB2c: Setup 1b turns the Accessibility helper on without the shell helper (A
  8caf30e1 ckpt 1745: DB2b PROVEN on emulator: td run 818 id 46181978098 = 34 PASS 0 FAIL; no help
  07b1e7c9 ckpt 1744: DB2b: td phase D now expects the no-helper return to END a plain foreground 
  cb02eced ckpt 1743: DB2b code: ShadeStopRules + queue Force stop drive + shade read + ReturnRese
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
