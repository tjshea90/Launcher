# CHECKPOINT 1857 — read me first, then TASKS.md

**Written:** 2026-12-04T02:41:08Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `93d38d98` (this checkpoint is the commit after it)

## Just done
DM1e: reviewer report applied to the emulator scenario: N5 key probe now stores the Konami key code ON (setfeat_konami at the N4 step, else the probe could never see a key line), DM1e check 1 reads the helper's WISH (want=false) + a second check that the filter ends off, rebindwait instead of a bare rebind, helper moved below setfeat, gate-map n 41->45, HANDOFF/PROFILES doc drift fixed; the reviewer's other 4 points: nothing wrong

## Do this next
1) dispatch the 3 tiered gate runs from 'bash tools/gate.sh 9aea005e' = {base,x1,n} {e1,o,rb} {ac,uf,last} via gh api -X POST repos/tjshea90/launcher/actions/workflows/emulator.yml/dispatches -f ref=ccr-08246583-9xx85y -f inputs[sections]=..., read each (grep FAIL + DM1e); 2) bash ship.sh 'v0.9.28 ...'; 3) android.yml full_build=true; 4) bash tools/record-release.sh v0.9.28 only after green; 5) answer Tj (Q1 per app, Q2 Kestrel alpha127 link, Konami correction, volcode offer). Kestrel (/home/user/browser): KH1b edits DONE (manifest stopWithTask, KDoc, OwnerRulesTest pin) not yet tested/shipped: run :core:test --tests '*OwnerRulesTest*', bump geckoapp 228/alpha127, sync-ext-version.sh, ALPHA127_RELEASE_NOTE.txt, ship.sh gecko, ONE dispatch, record-release. Heartbeat trig_01N2H1duYNuLyaH2F6FkBPqR: delete when shipped and only Tj-blocked items remain.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  0d81a922 ckpt 1856: version 67 / 0.9.28 set; emulator run #889 id 47251367208 (section n, head 2
  21f54cda ckpt 1855: DM1e built: FailsafeKeys.KONAMI_DEFAULT=false (konami() reads it), Launcher 
  cd88cb90 ckpt 1854: DM1e written in Tj's words + FINDING: tablet reports 11-09/10 show failsafe_
  6b4a4a60 ckpt 1853: answered Tj's question what the Konami failsafe is (FailsafeKeys N5: Vol Up,
  e989eedd ckpt 1852: v0.9.27 RELEASED and RECORDED: android.yml run #68 id 47247425403 green, Rel
  360d6eb8 ckpt 1851: v0.9.27 (code 66) shipped by ship.sh (handoff 54, full unit suite, lint gree
  8124b040 ckpt 1850: gated v0.9.27 (code 66) and pushed it: the handoff self-test, the full unit 
  af84ef1f ckpt 1849: re-runs dispatched on a398cca8: 47245214080 (#886 vo), 47245217486 (#887 e1)
  a398cca8 ckpt 1848: scenario: UL16 now counts only STRAYCUSTOM lines newer than the section star
  e5e75eff ckpt 1847: gate triage: run 884 (47237998400) 146 PASS 1 FAIL = VO5 only (vo): the laun
```

(6 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
