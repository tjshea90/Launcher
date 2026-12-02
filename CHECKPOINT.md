# CHECKPOINT 1794 — read me first, then TASKS.md

**Written:** 2026-12-02T19:34:07Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-94fbfcd6-hapgan` · **builds on:** `42e54a4c` (this checkpoint is the commit after it)

## Just done
DG1a/b + G5 written (G8 reloadLauncherIfPresent, G3 HiddenAppsActivity worker + icon LRU + convertView, G5 lazy indexer/comparator); G1 + C6 + C8 were ALREADY shipped (CI1d, CW1) so DG1c is moot; C4 NOT done on purpose: the 30 s poll covers a VPN the network callback cannot hear (VpnOffRules MED2)

## Do this next
trig_01Gu6BVKYh6EzrzxnKcEHd66; run bash tools/gradle.sh testDebugUnitTest :app:lintDebug (bg, one Gradle only), then gate by diff: bash tools/gate.sh <base>; then DG1e pencil: read research/CX1_AUDIT_PENCIL_2026-11-23.md + PencilRules.java, pick only what is not yet shipped

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  96338d9b ckpt 1793: DG1: Tj said GO (no RAM-logging): TASKS DG1a-f written, heartbeat trig_01Gu6
  d8aa17e5 ckpt 1792: DF1: Tj asked if the 400-line comprehensive review is worth building; verdic
  c9bd92d8 ckpt 1791: DE2 DONE 07:20Z: all experiments finished and written (research file BOTTOM 
  633aaf7f ckpt 1790: DE2g pr4 v2: first pr4 runs 860 862 (0 launcher ticks idle, service-OFF was 
  a43861c3 ckpt 1789: DE2 06:45Z: 856 (n6,x,ka,se,lq,rt,pf,im r8f,aosp) 110 PASS 1 FAIL = AA1 'sec
  d6987d1c ckpt 1788: DE2g: scenario section pr4 (accessibility service ON/OFF/ON/OFF while the sy
  e4f1b369 ckpt 1787: DE2 06:20Z: 853 (base,legacy,ss,gear r8f,aosp) 119 PASS 1 FAIL = 'startup: C
  7423c039 ckpt 1786: DE2 06:12Z: run 852 (n6,x,ka,se,lq,rt,pf,im r8f,aosp after the main() keep r
  c7b348bc ckpt 1785: DE2: extended R8 gate: 850 (ul,ul2,bt,ao) 49 PASS 0 FAIL and 851 (v,ps,ad,ae
  4ae68255 ckpt 1784: DE2: research Step 4 written: the pr3 repeats (836 843 844 r8f,aosp; 842 r8s
```

(3 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
