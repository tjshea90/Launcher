# CHECKPOINT 1835 — read me first, then TASKS.md

**Written:** 2026-12-03T23:27:18Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-08246583-9xx85y` · **builds on:** `d653275f` (this checkpoint is the commit after it)

## Just done
DL1c in progress: QuietRules.java + QuietRulesTest.java written, ResumeTarget.foldQuiet (+tests), QuickstepUsage.resumedEvents/usageAllowed added; NOT yet compiled; service integration next

## Do this next
HEARTBEAT trig_017utQUN61FrvnN5BgFShWzw (every 2 h at :22). NEXT 1) bash tools/gradle.sh testDebugUnitTest --tests '*QuietRulesTest' --tests '*ResumeTargetTest' (detached, one gradle at a time) to compile what exists 2) TjAccessibilityService.java: fields quietNow/holdUntil/quietSince/counters; applyQuiet(boolean,String) (getServiceInfo copy, override eventTypes+feedbackType only, setServiceInfo, read-back with QuietRules.readBackOk); evaluateQuiet(String trigger) building QuietRules.Facts (switch Features.get(this,QuietRules.KEY,QuietRules.defaultOn(debuggable())), Mode.isCustom, keyguardLocked(), PowerManager.isInteractive, AnimationSpeedup.lockCycleOpen(), unlock.armedMethod()!=null, Mode.failOpenUntil, CrashGuard.automationOff, usageMissing = ResumeTarget on && !QuickstepUsage.usageAllowed); hooks: first line of lockReceiver.onReceive (SCREEN_OFF/ON/USER_PRESENT -> hold + FULL + SCREEN_OFF fold of usage events into qsApp/qsAppAt/fgPkg BEFORE the qsAppAt=refreshedAt line ~3068), prefWatch mode (sync FULL when custom) + QuietRules.KEY, end of onServiceConnected (explicit FULL, hold SETTLE_MS, evaluate), closeDialogsReceiver BEFORE the early return (QuietRules.keyWakes -> FULL + KEY_LINGER_MS hold + evaluate later), onUnbind/onDestroy cleanup; quiet entry marks RecentsDirty.mark + NotifSightings.raiseDirty (add) 3) Launcher control switch + tablet report line (QuietRules.reportLine) 4) gate-map.txt + emulator_scenario.sh section qm + tools/test_handoff.sh 5) /code-review high, tools/gate.sh, ship.sh, android.yml full_build, record-release.sh 6) final plain-words answer to Tj (YT Lite 1.7.0 sent; LinkMeter v0.2.214; launcher confirm = NO + QM; nothing run on the tablet)

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  3043d5f1 ckpt 1834: DL1: confirm answer + new finding (setServiceInfo changes feedbackType at ru
  9e63d34f ckpt 1833: cross-repo state 2026-12-03 23:10Z: YT Lite 1.7.0 built+docs pushed (tubehau
  21bd8593 ckpt 1832: cross-repo state 2026-12-03 22:35Z: YT Lite plan M9 written in tubehaus-go H
  16d772c1 ckpt 1831: DL1 written: Tj's go-ahead for launcher deep sleep (off in unlocked mode, on
  6b58b820 ckpt 1830: AX1/DK1 round finished 2026-12-03: browser alpha126 released and recorded; c
  f9ee7b08 ckpt 1829: cross-repo state 2026-12-03 21:30Z: browser alpha126 shipped + recorded (run
  00a67483 ckpt 1828: DK1 decided and written: research/A11Y_COST_2026-12-03.md DECISION section (
  ec1dc48a ckpt 1827: cross-repo state 2026-12-03 21:10Z: browser alpha126 gated+pushed+DISPATCHED
  52834e59 ckpt 1826: DK1a evidence: YT Lite 1.5.0 report shows the big accessibility cost is Comp
  884c0fea ckpt 1825: DK1a: launcher service facts verified against code + Tj's own tablet report;
```

(4 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
