# CHECKPOINT 1827 — read me first, then TASKS.md

**Written:** 2026-12-03T21:09:14Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `52834e59` (this checkpoint is the commit after it)

## Just done
cross-repo state 2026-12-03 21:10Z: browser alpha126 gated+pushed+DISPATCHED (run 47202017256 #328, in test-jvm, branch ccr-08246583-9xx85y); linkmeter LM1 coded (Cfg.floatOnDemand, FloatAccessToggle, AccessList, FloatServiceRules, FloatingPhone.demand/showNow/onDemandChanged, controller syncHold/syncService, Settings rows, docs) tools/test.sh green + assembleRelease OK, WIP 119efd9 pushed, Robolectric floating previews running; launcher DK1 reading finished in notes only (no launcher code written yet)

## Do this next
1) BROWSER: gh api repos/tjshea90/browser/actions/runs/47202017256 --jq '.status+" "+.conclusion' ; when success: gh api repos/tjshea90/browser/releases/tags/kestrel-g-v0.3.0-alpha126 --jq .html_url, then in /home/user/browser: bash tools/record-release.sh kestrel-g-v0.3.0-alpha126 "$(cat docs/handoff/ALPHA126_RELEASE_NOTE.txt)" ; tick AX1b AX1c in its TASKS.md; ckpt. 2) LINKMETER (/home/user/linkmeter): read scratchpad lm-preview.log (FloatingPreviewTest + FloatingExtrasPreviewTest), add 2 preview tests (switch off = no hold; on demand off after linger), NO_RELEASE=1 tools/checkpoint.sh, then plain tools/checkpoint.sh closing save (release v0.2.N), check run, give https://github.com/tjshea90/LinkMeter/releases . 3) LAUNCHER DK1c: write A11yProfile.java (pure) + A11yProfileTest per research/A11Y_COST_2026-12-03.md design (soft mute IDLE=WindowStateChanged|WindowsChanged|NotificationStateChanged only when Mode QUICKSTEP + keyguard not locked + screen on + no pending wake; fail-open), glue via setServiceInfo, switch default ON release/OFF debug, /code-review, tools/gate.sh tiers, ship v0.9.27. 4) AX1e plain-words report to Tj; delete heartbeat trig_017AmLwDveEDrbNwXQeGFHz2 when AX1/DK1 done.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  52834e59 ckpt 1826: DK1a evidence: YT Lite 1.5.0 report shows the big accessibility cost is Comp
  884c0fea ckpt 1825: DK1a: launcher service facts verified against code + Tj's own tablet report;
  eea98408 ckpt 1824: DK1 written: Tj's accessibility request (launcher part + five other-AI revie
```
