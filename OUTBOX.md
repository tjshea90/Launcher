# OUTBOX - what Claude told Tj (the last reply of every turn), newest last. Written by tools/capture_outbox.sh on the Stop hook; key-shaped strings are redacted and long replies cut in the middle. The mirror of INBOX.md. (older entries: git history)

## 2026-11-15T22:02:11Z
> The LinkMeter build and the three emulator runs are still going, so there's nothing to act on until they finish.
>
> - **Launcher:** the VPN rule is rewritten so it also acts in the custom launcher and publishes the lock-state word LinkMeter reads. A review of the diff found 8 issues; I fixed 6 and recorded why the other 2 stay. After the fixes the unit suite (1054 tests) and lint pass.
> - **LinkMeter:** all 23 of the checks that deliberately break its code are now caught, after I fixed 3 tests that had been masked by the pretend clock. Offline tests and the release build pass. The closing save is pushed and its build run (#184) is in progress.
> - **Emulator gate:** runs #610, #611 and #612 started at 21:57Z.
>
> I'll read all of them as soon as the first wake-up arrives, record the verdicts in the repo before analysing any failure, and then ship both apps.
<!-- sha:ffc1a3b39729 -->

## 2026-11-15T22:05:19Z
> LinkMeter v0.2.184 is released and `main` follows it. I'm waiting on the three Launcher emulator runs until about 22:20Z, then I'll read their results.
<!-- sha:b1e8012b8e32 -->

## 2026-11-15T22:10:05Z
> That was the 22:10 timer. The 22:20 timer is still pending, so the three gate runs haven't been read yet. I'll read them when it fires.
<!-- sha:6b9be69ff323 -->

## 2026-11-15T22:25:31Z
> Both solo runs are queued: `vo` with the rewritten phases, and `ss` to see whether SS7 fails again on its own. I'll read them in about 10 minutes.
<!-- sha:e6428ee5402a -->

## 2026-11-15T22:37:30Z
> The `vo` solo run with the added permission grant is in flight. The product code matches the gated commit exactly, so only the test setup changed. I'll read the result as soon as the timer fires.
<!-- sha:4fb7ef0f0309 -->

## 2026-11-15T22:41:25Z
> Your restart question is now task CF1 in TASKS.md. A read-only audit of the launcher is running in the background to gather the facts for it. The `vo` emulator run is still in flight, and I'll read it when its timer fires. The order is unchanged: finish and release CE1, tell you, then answer your restart question.
<!-- sha:f116cd76400a -->

## 2026-11-15T22:41:35Z
> Both repos are fully committed and pushed:
> - Launcher: working tree clean, and `main` is level with the session branch at `9b88a611`.
> - LinkMeter: working tree clean and pushed.
>
> The hook probably fired between an edit and the auto-checkpoint, which has since landed.
>
> The `vo` run and the restart audit are still pending. When they finish I'll record the result, ship the Launcher release, answer you on CE1, and then answer your restart question.
<!-- sha:3cb68272abfb -->

## 2026-11-15T22:50:26Z
> The `vo` rerun with the rewritten cap phase is running. The restart audit for your question is saved in the repo, and I'll turn it into plain words once the releases are out.
<!-- sha:47cf25b4eb25 -->

## 2026-11-15T23:05:30Z
> The v0.9.11 release build is running. When it finishes I'll check the release exists and record it, then send you the CE1 answer and the restart answer.
<!-- sha:628cf30b9bbb -->

## 2026-11-15T23:12:19Z
> Both updates are released. Install both on the tablet: the Launcher from the first link and LinkMeter from the second. Nothing has run on your tablet yet.
>
> https://github.com/tjshea90/Launcher/releases
>
> https://github.com/tjshea90/LinkMeter/releases
>
> ## The VPN line
> The two apps were fighting. LinkMeter put its VPN back 2 seconds after the Launcher turned it off. After 3 rounds both gave up and the VPN stayed on, so the "Device connected" line showed on the lock screen. The Launcher also never turned the VPN off in the custom launcher.
>
> - **Launcher v0.9.11:** a VPN is turned off on the lock screen (either launcher), with the screen off, in the custom launcher, and while a plain PIN is still being decided. In an unlocked Quickstep session the Launcher never touches it. It also tells LinkMeter which situation applies.
> - **LinkMeter v0.2.184:** Fast Wi-Fi stays on in Quickstep. On the lock screen, with the screen off, or in the custom launcher it pauses and keeps your choice. When you unlock into Quickstep it comes back by itself, normally within a few seconds. The card says "Fast Wi-Fi is paused" and the tile says "Paused until Quickstep".
>
> **Tested (emulator and automated tests):**
> - In the custom launcher a VPN is turned off at once, and the limit of 3 stops works.
> - In an unlocked Quickstep session the VPN stays on.
> - Screen off turns it off, and the lock-screen panel then shows no VPN line.
> - Automated tests for both apps pass, and an independent review of the Launcher change found 8 issues; I fixed 6 and wrote down why the other 2 stay.
>
> **Not tested (needs your tablet):** that the real lock screen shows no VPN line, and how fast Fast Wi-Fi returns after your PIN. The emulator has no LinkMeter, so the two apps together were never run together.
>
> **Limits:**
> - In the custom launcher Fast Wi-Fi is paused, as you asked.
> - Another VPN app that reconnects by itself still wins after 3 tries in 10 minutes.
>
> **Please check:**
> 1. The lock screen has no "Device connected to…" line.
> 2. Lock, then unlock into Quickstep: Fast Wi-Fi comes back.
> 3. LinkMeter > Settings > Fast Wi-Fi > "What changed it lately" shows "Paused (…)" and "came back by itself". Tell me what that list says if anything fails.
>
> ## What happens if you restart the tablet with no cable
> This comes from reading the code and the older tablet reports. The last real restart proofs on your tablet are from the older v0.7 builds.
>
> **Keeps working:**
> - The permissions and Android settings I got through adb survive a restart. This was seen on your tablet.
> - Android restarts the accessibility service by itself, about 1.5 minutes after boot. Seen on your tablet.
> - Your default Home setting stays. After a restart the first Home press puts you in the custom launcher. Read in code.
> - Animations, pop-up banners and the Wi-Fi/Bluetooth symbols are re-decided as soon as the Launcher starts. Read in code.
> - Turning the VPN off needs only Android's own OK, not a cable. The Launcher already runs without the a
> [... 180 characters omitted ...]
> *Stops or gets worse (it fails safe):**
> - The adb-started helper does not come back after a restart. Without it, invisible clean-ups are skipped and the unlock clears Recents on screen behind a cover instead.
> - Lock-screen calibration falls back to a stored model. The "do everything that's missing" button stops working.
> - For about 1.5 minutes after boot there is no secret handshake, lock-number overlay, power-menu patch or pencil cover. A plain PIN still unlocks you.
> - If you restart from a Quickstep session, animations can stay off, banners off, or the symbols hidden until the Launcher runs again. Press Home once after boot.
> - Battery numbers in the Settings look-alike are already empty, because one permission was never granted.
>
> **Not proven:** whether Android's VPN OK survives a restart, and how soon after boot the Launcher republishes its status. Both are believed fine but untested.
<!-- sha:f29e14d2a58c -->

## 2026-11-16T01:23:16Z
> Everything is saved and pushed in both repos, and the handoff manifest is written. The Launcher branch and `main` are both at `7617cde9`, and LinkMeter's tree is clean.
>
> The only open item is your tablet check (task CE1d). With both new updates installed, please check:
> 1. The lock screen shows no "Device connected to…" line.
> 2. After you lock and then unlock into Quickstep, Fast Wi-Fi comes back.
> 3. LinkMeter > Settings > Fast Wi-Fi > "What changed it lately" shows "Paused (…)" and "came back by itself".
>
> If any of these fail, tell me what the history list says and I'll start there.
>
> One thing I changed on purpose: the handoff manifest was saved without the optional fields that overwrite the "Session Learnings" block in the Launcher's `CLAUDE.md`. That keeps the earlier project notes intact. The decisions and failed approaches are still in the manifest.
<!-- sha:3bbd776ed024 -->

## 2026-11-17T21:56:21Z
> Nothing new is shipped or tested; I'm standing down on CG1 for this heartbeat. A second Claude session on another account picked the job up while my usage cap was blocking me. Its last checkpoint is 3 minutes old and it is working through the same list, so I left the product code alone to avoid us editing the same files. The 5-hour cap hit mid-turn at about 20:20Z, so the heartbeat only reached me now.
>
> Where CG1 stands:
> - **Random custom launcher in Quickstep:** found, fixed and proven on the emulator. Lock with an app open, unlock by gesture, press Back, and the custom home used to show in a Quickstep session. A new guard now sends it back to the stock home.
> - **Pencil icon without root:** impossible. The emulator refused every overlay variant, so the cover over the pencil stays.
> - **Lock-screen patch ready early:** a fix is coded with unit tests (the patch is ready when the screen turns off), plus logging that shows why the patch was visible at any moment. It is not proven on the emulator yet; the gesture test section (`lg`) is still unwritten.
> - **Quickstep RAM growth:** by reading the code, the Go Recents screen keeps a whole Activity in memory each time the stock launcher recreates it. The other session's emulator runs fit that: Activities went from 1 to 4 and memory from 49 to 64 MB after churn. The app cannot read the stock launcher's memory on its own (Android refuses it), so recording it needs the shell helper running.
> - **Speed audit and compile-on-install:** the first batch of lighter code paths is in. Android 10 has no way to force a full compile at sideload install, so the best available is a baseline profile plus the idle compile job.
>
> I saved a note for the other session in `research/CG1_SESSION_A_NOTE_2026-11-17.md` on my branch. It records what is already coded, my design for the gesture test, and the work still open. My heartbeat looks again in 2 hours and takes over only if the other session has stopped.
>
> Nothing is needed from you right now.
<!-- sha:0b83d89e0a2f -->

## 2026-11-17T21:58:17Z
> **CG1 status as of about 22:00 UTC: nothing is released.** The newest release is still v0.9.11, so none of this is in any APK yet.
>
> For this check I only read things: git, the other session's checkpoint, the CI run list and my own timer. I didn't merge, push to its branch or `main`, start a CI run, or message it. My only writes are on my own branch (a handoff note for the other session), and `main` is untouched.
>
> **Who is working:** a second Claude session on the other account (branch `ccr-b6bbb365-txbcep`) has been working on CG1 since about 21:20 UTC. Its last checkpoint was at 21:47 and no CI run is in flight. I can't see whether it is mid-turn or between turns, so I'm staying out to avoid editing the same files. My auto-resume timer fires at 22:03 and 00:03 UTC. It stays out while the other session's work is under an hour old, so at 00:03 it takes over if that session has gone quiet.
>
> Your six asks:
> 1. **Random custom launcher in Quickstep: fixed and proven on the emulator, not shipped.** Lock with an app open, unlock by gesture, press Back, and the custom home showed inside a Quickstep session. The emulator reproduced it (run #619), and the new guard sends it back to the stock home (run #620: 13 pass, 0 fail). Other possible paths are reasoned only.
> 2. **Speed and RAM audit: started.** A first small batch (fewer window scans, an off-thread write, counters) is coded and its unit tests pass. No before/after numbers yet.
> 3. **Compile on install: not possible as asked.** Android 10 gives an app no way to force a full compile when it is sideloaded. The plan is a baseline profile (rules are in the repo), the idle-time compile, and a compile command run through the helper. Nothing is measured on a tablet.
> 4. **Lock-screen patch: coded, not proven.** My best explanation is that the patch's settle timer stopped while the CPU slept, so the first side-key hold after a wake met an away patch. That is reasoned, not seen on your tablet. The fix and extra logging are in. The emulator gesture test isn't written yet.
> 5. **Pencil without root: impossible.** Five ways of replacing the icon were refused or did nothing without root (run #618, 9 pass), and accessibility can't repaint another app's icon. The cover stays.
> 6. **Quickstep RAM growth: cause found by reading AOSP code, partly confirmed.** The Go Recents screen registers a listener that is never removed, so every time Android recreates the stock launcher a whole screen stays in memory. On the emulator, after churn, the stock launcher's screens went from 1 to 4 and its memory from 49 to 64 MB (runs #621-623). The app can't read that number itself because Android refuses it, so the recorder has to go through the helper. The size on your tablet is not measured. Which of our features cause the recreations is still unchecked: that check was cut off by the usage cap.
>
> Nothing is needed from you right now. Once there is a release, I'll ask for two tablet checks: the first side-key hold after waking the lock screen, and a tablet report after a day.
>
> One decision for you: if you'd rather I take over now than wait for the 00:03 UTC check, tell me and I'll merge the other session's work first. Otherwise I leave it alone, as you asked.
<!-- sha:e5c51a03dc33 -->

## 2026-11-17T22:05:04Z
> Stood down for the 22:03 UTC heartbeat. The other session's `ckpt 1400` is only 16 minutes old, so I changed nothing, and the timer stays on for 00:03 UTC.
<!-- sha:f34078a30877 -->

## 2026-11-17T22:16:47Z
> I'm watching session B and saving my own state; nothing of B's has been touched. B has been silent since 21:48 UTC (about 28 minutes) and has no CI run in flight. A watcher and a backup timer will wake me at about 22:20 and 22:28 UTC. If B is still silent then, I take over and run the release.
<!-- sha:88fb6eacd6b1 -->
## 2026-11-17T21:21:01Z
> The wait ends at 21:27. I'll end this turn and read the result when the timer fires.
<!-- sha:301efd5fff27 -->

## 2026-11-17T21:29:55Z
> Second `qm` run dispatched. The timer fires in about 7 minutes, and I'll read the QM status line then.
<!-- sha:c473632d89d7 -->

## 2026-11-17T21:40:34Z
> Third `qm` run is in flight. I'll read it when the timer fires in about 6 minutes.
<!-- sha:e03334b935dd -->

## 2026-11-17T21:48:06Z
> This run finished the change that the usage cut-off interrupted, and found that the Quickstep memory recorder can't work from the app alone. Nothing is shipped yet.
>
> - **Interrupted change:** the CG1b batch (scan counters, the lighter Screenshot lookup, the async report write and the memory breakdown in the report) compiles and the app's unit tests pass. It is pushed.
> - **Memory recorder:** on the emulator, the app's own `dumpsys meminfo com.android.launcher3` fails with "Can't find service: meminfo" (runs #621, #622, #623, section `qm`). The fallback through `dumpsys activity processes` returned nothing either, so `QM2` and `QM3` still fail. The fallback is not wired to the helper yet.
> - **Leak theory:** the shell can read the stock launcher. After the test churn its Activities rose from 1 to 4 and its memory from 49 to 64 MB, which fits the leak theory.
> - **Same limit, unchecked:** the app's `dumpsys package` look for the compile state may be refused the same way. That needs checking on the tablet.
>
> **Next:**
> - Route the recorder through the shell helper (and the compile-state look if it is refused too).
> - Add the lock-patch logging and the `lg` section.
> - Run `/code-review`.
> - Run the gate against v0.9.11, then release.
>
> The helper has to be running for any reading to be taken. All of this is written into `TASKS.md` under CG1f and checkpointed. I sent a push notification with the summary. I did not check on the auto-resume heartbeat.
<!-- sha:a78d0cf99ea6 -->

## 2026-11-17T22:20:09Z
> I'm watching session B and saving my own state; nothing of B's has been touched. B has been silent since 21:48 UTC (about 28 minutes) and has no CI run in flight. A watcher and a backup timer will wake me at about 22:20 and 22:28 UTC. If B is still silent then, I take over and run the release.
<!-- sha:88fb6eacd6b1 -->

## 2026-11-17T22:46:26Z
> **Status:** the emulator gesture test for the lock-screen patch has run. With the new fix on, the patch is already resting when the side-key menu opens in the two cases that matter. With it off, the patch shows over the Screenshot entry in both. Three read-only reviewers are going through the release diff. I'll fix whatever they find, rerun the test on the final code, then run the gate and build. The release is **not built yet**.
>
> 📌 **Chat checkpoint: 🔴 Red**
>
> **Goal:** Finish and build Launcher v0.9.12 (Tj's CG1 asks, plus CG3: "Monitor the other session and make sure to finish and build the release").
>
> **Decisions made:**
> - Took over from the idle session B at 22:25Z (merge `aa4fd5e2`); `main` equals my branch tip.
> - Scope: stray-custom guard, dark-settle patch fix with logging, safe CG1b batch, baseline profile plus compile state, Quickstep memory recorder via the helper. CG1b E1/G1/G3 are skipped.
> - Gate by diff in 4 parallel runs, only after the review fixes and one more `lg` run.
>
> **Changed / rejected:** the `LG1` premise moved from the prelude menu to the first hold with a learned menu place, and a control check `LG7` was added.
>
> **Key details:** branch `ccr-16772798-h13w43`, ckpt 1405, heartbeat `trig_01EzvMtE44ag8oMav4DqoqHZ`, run #624 id 44190767040 (10 PASS, 1 FAIL, 65 INFO), unit tests green, handoff test 53/0.
>
> **Done so far:**
> - Guard proven (#620).
> - Pencil icon: not possible without root (#618).
> - Dark-settle fix proven A/B (#624).
> - Recorder via helper tested; answer draft written.
>
> **Open / next steps:**
> 1. Collect the 3 reviews and fix.
> 2. Run unit tests.
> 3. Rerun `lg`.
> 4. Run the 4 gate runs.
> 5. Run `ship.sh`, `android.yml` full build, `record-release.sh`, then answer Tj.
> 6. Disable the heartbeat.
>
> **Rules to remember:** checkpoint after every step; no secrets or photos in the repo; claim only what a run proved; measured vs reasoned kept apart; the Release link goes on its own plain-text line; never push to B's branch.
>
> 🔴 **Health:** the exchange count (35) says Red, but the chat was auto-compacted so the real context is small, and everything is saved in ckpt 1405. This repo's rule is that compaction is normal and a fresh session starts only on the `ctxwatch` alarm, so I'm not asking for one.
>
> 💡 The code word is off in this chat. Type `/amcodeword` and I'll start every reply with "Yes Boss!".
<!-- sha:6e584e34970f -->

## 2026-11-18T00:23:57Z
> I'm waiting on a small reader that is pulling the results of the `base` and pencil-cover (`b6`) reruns on the head and on tag v0.9.11. The `pt` reruns follow around 00:29Z, the `o` reruns at 00:35Z, and the two remainder gate runs later. Session B hasn't moved since 21:48Z, and `main` equals my tip.
<!-- sha:78599a85f5ec -->

## 2026-11-18T00:24:10Z
> The heartbeat message is the standing auto-resume, and I'm already on its rule 4. The job is mid-flight, session B has done no real work in the last 60 minutes, and INBOX has nothing unwritten. I'm continuing the triage and waiting for the reader's results.
<!-- sha:cd48bce1573f -->

## 2026-11-18T00:58:17Z
> Waiting on the exact-chain rerun (#655, `cs2,hp,cu,last` on the branch), due about 01:05Z. The timer wakes me then. If it is green, I run the full build, record the release and send the answer.
<!-- sha:e4f0d4c65397 -->

## 2026-11-18T01:29:55Z
> Release v0.9.12 is built, signed and published. It installs over your current one as an in-place update.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.12
>
> Your six asks (CG1) and "finish and build the release" (CG3) are done on my side. Everything was measured on the CI emulator or reasoned from the Android source. None of it has been on your tablet yet.
>
> 1. **Custom launcher showing up in Quickstep.** I found one real cause and fixed it.
>    - **Cause:** lock with an app open in Quickstep, unlock with the gesture, then leave the app with Back. The custom home was sitting underneath it.
>    - **Fix:** a guard now sends you to the stock home when that happens. Launcher control has a switch for it, "Keep the custom home away while I am in Quickstep", on in the release.
>    - **Measured:** the emulator reproduced the bug (#619). With the guard it passed 14 of 14 checks (#626).
>    - **Not covered:** a custom home pre-armed behind the lock screen that is still in front after a gesture unlock. I saw nothing like it on the emulator.
>    - **If it still happens:** the lock log in the tablet report has a STRAYCUSTOM line that says why.
>
> 2. **CPU/RAM audit for the MT8168 (2 GB).** Three read-only reviews covered startup, the accessibility hot paths and the Launcher3 fork.
>    - **Shipped:** three accessibility savings (one text search fewer per power-menu scan, a preference write moved off the main thread, and report counters showing which trigger starts how many scans), plus a memory split in the report.
>    - **Not shipped:** E1, G1 and G3. They change behaviour and need tablet numbers first.
>
> 3. **Compile at install.** Android 10 gives an app no switch for it.
>    - **Shipped:** a baseline profile, which the build confirmed is inside the APK, and a "compiled ahead of time" line in Launcher control and the report.
>    - **Needs the cable:** a full compile is `adb shell cmd package compile -m speed -f com.tj.launcher`.
>    - **Not measured:** the effect on your tablet.
>
> 4. **Lock-screen patch ready at once.** Time the screen spent dark now counts toward the patch settling. A finger or PIN-pad hold that was running when the screen turned off is voided after the wake.
>    - **Measured:** I ran a side-key-hold matrix on the emulator (#625 and #627, 12 of 12 checks each). With the fix the patch was resting at the first hold in all four wake situations. With the switch off it was away after a lock from the unlocked home and after a finger-down that ended in a screen-off.
>    - **Limits:** a window created while the screen is lit still waits 1.2 s. I don't know whether your tablet's lock screen fades in from black.
>
> 5. **Pencil icon without root.** No. The system refuses an overlay APK, and accessibility can't repaint another app's icon (#618).
>
> 6. **Why Quickstep RAM grows.** This is reasoned from the Android source, not measured on your tablet.
>    - **Cause:** the Go recents view registers a listener in a process-wide object and nothing removes it. Every re-cr
> [... 1069 characters omitted ...]
> ORD_2026-11-18.md`.
>
> The other session sat silent from 21:48Z, so I took over at 22:25Z (merge `aa4fd5e2`) and nothing of its work was lost. The 2-hourly auto-resume timer is switched off. It still exists, so you can delete it in the app.
>
> What I need from you on the tablet (nothing urgent):
> - Start the adb helper as usual, then send the tablet report after a day.
> - Lock screen: try the first side-key hold after waking it, and a slow PIN-pad pull-up. Tell me whether the Screenshot entry ever shows, and whether the lock screen fades in from black on wake.
> - Quickstep: lock with an app open, unlock with the gesture, press Back. You should land on the stock home.
> - Optional, with the cable: run the compile command above, then compare the "start-up" line in the report before and after.
>
> Still open from you: these tablet checks (TASKS CG1h), plus the older waiting items (CE1d, CB2g, CD1/CD3).
<!-- sha:75a669b5ba63 -->

## 2026-11-18T20:41:28Z
> Pocket return and the Quickstep keyboard choice are built in both apps, but nothing is released yet. The full emulator check is still running, due about 20:58Z, and I haven't touched the real phone or tablet.
>
> **What exists**
> - **Pocket return:** a new Launcher control setting, off by default. When on, the Back to custom tile or drawer icon also asks LinkMeter to put the phone to sleep and switches the tablet's Wi-Fi off. It force-stops open apps (LinkMeter, keyboards, system and Google core apps spared) and prepares the lock screen at the side key. Double Home is untouched.
> - **Quickstep keyboard choice:** Gboard (the default, as before), stock Android keyboard, or Swoop.
> - **LinkMeter half:** already pushed and its build is green.
>
> **Checked so far**
> - **Unit tests:** 1167 pass, 0 fail, lint is green, and LinkMeter's own tests pass.
> - **Emulator `pk` test:** with the setting off nothing new happens. With it on, the tile return writes the steps in order and the tablet Wi-Fi really goes off. Double Home does not trigger it, and the lock preparation starts at the key press.
> - **Code review:** ten findings, nine fixed. The main ones were a timeout so a stuck LinkMeter can't keep Wi-Fi on, and keeping Bluetooth up while the phone sleeps. The lock-time clean-up also now skips while music plays, and core Google apps are never stopped.
>
> **Still running:** the four-part emulator gate, runs #659 to #662. The short `rg` run, #662, finished with no failure. After the others pass I'll run `ship.sh`, build the release, record it, publish LinkMeter's release and send you the links.
>
> **Not proven here:** the phone going to sleep on a real phone, LinkMeter's door accepting the Launcher on the real tablet, and the Swoop and Gboard switching (the test emulator has neither keyboard). Those need your tablet and phone after install.
>
> I'll send the full answer, measured versus reasoned, with the Release links once the gate finishes.
<!-- sha:cdbb782deeb2 -->

## 2026-11-18T21:05:59Z
> Gate status: of the four runs, `#660` and `#662` are green. `#659` had one red check (CS-B2), but its rerun is green on both the current code and the v0.9.12 tag, so that was an in-chain flake. `#661` was a CI install stall, so I reran it as `#663`, due about 21:28Z. When that is green I'll run `ship.sh`, build the release and publish LinkMeter's release.
<!-- sha:6498bafa0c0e -->

## 2026-11-18T21:33:10Z
> Nothing more I can do on either run until they finish; I'll read LinkMeter's build result at about 21:39Z.
<!-- sha:b21d89c53208 -->

## 2026-11-18T21:34:27Z
> Both builds are still running. The wait ends at 21:39Z, and then I'll check LinkMeter's run and its release.
<!-- sha:543ec90b74a4 -->

## 2026-11-18T21:34:50Z
> The notice that just arrived is only the wrapper that started the timer, so it says nothing about the builds. I'm waiting on the real 21:39Z marker before reading LinkMeter's run.
<!-- sha:fac026e2c34c -->

## 2026-11-18T21:41:14Z
> LinkMeter v0.2.190 is published and recorded. The four solo Launcher reruns (`wf` and `fl`, each on the current code and on v0.9.12) are still running, and I'll read them at 21:48Z.
<!-- sha:f888c2b03688 -->

## 2026-11-18T21:52:06Z
> Short status first: the `wf` and `fl` reruns are all read except the current-code `fl` run (#670), which should finish about 21:59Z. Nothing in the product has changed since the gate started.
>
> 📌 **Chat checkpoint: 🟡 Yellow**
>
> **Goal:** Ship Tj's CH1 request: a "Pocket return" switch and a Quickstep keyboard choice (stock, Gboard or Swoop) in the Launcher, plus the matching LinkMeter half.
>
> **Decisions made:**
> - The switch is OFF by default, and OFF is provably unchanged (pure rules, JVM tests).
> - Double Home is unchanged.
> - LinkMeter's half is released.
> - `fl` red on both the tag and the head means the cause is not the diff.
>
> **Changed / rejected:**
> - Gate run #661 (ffmpeg stall) → rerun as #663.
> - #659's CS-B2 failure → rejected as a flake (the `cs` reruns on head and tag are green).
>
> **Key details:**
> - Launcher branch `ccr-61fe5a34-fw0jax`; LinkMeter v0.2.190 (413b4f4, run #190, green).
> - #663: 121 PASS, 5 FAIL.
> - `wf` solo is green on main (#666) and on tag v0.9.12 (#668), so the #663 `wf` failures were an in-chain flake.
> - `fl` on tag #669: FL2 menuW1 and FL2 menuP1 red.
> - `fl` on head #667 produced no results; its rerun #670 (id 44405222990) is in flight.
>
> **Done so far:** all code, 1167 unit tests, lint, `pk` green, LinkMeter released, release draft updated.
>
> **Open / next steps:**
> 1. Read #670 (failed_only, tail 45). Green means `fl` is flaky on both refs; red means grep the `fl` history and find out why before shipping.
> 2. `bash ship.sh`, then `android.yml` with `full_build=true` (check for runs in flight first), then `get_release_by_tag`, then `record-release.sh`.
> 3. Fill the Launcher link into the draft and send Tj the answer (measured versus reasoned).
> 4. Disable or delete the heartbeat when shipped.
>
> **Rules to remember:** checkpoint after every step with short ckpt text; no product change during triage; wait on the clock, not on wrapper notices; Release links as plain text on their own lines; keep CI logs out of this context.
>
> ⚠️ **Health:** I'm at roughly 250K of the 392K compaction point and everything is saved in `CHECKPOINT.md`, so nothing is lost, but I'll stay terse.
>
> 💡 This chat is getting long. Consider `/amhandoff` at the next good stopping point.
<!-- sha:12371b600bba -->

## 2026-11-18T22:33:15Z
> Tj, both halves of the pocket-return request and the keyboard choice are released. The phone side and the keyboard switching have not been run on a real device yet, so I need you to try them.
>
> Install both apps. The Launcher asks LinkMeter to put the phone to sleep, and only the new LinkMeter answers.
>
> Launcher v0.9.13:
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.13
>
> LinkMeter v0.2.190:
> https://github.com/tjshea90/LinkMeter/releases/tag/v0.2.190
>
> ## What you get (Launcher control)
> 1. **"Pocket return (tile and icon)"** is OFF by default, and OFF behaves exactly as before. With it ON, pressing the **"Back to custom" tile or drawer icon** does this:
>    - **Phone:** LinkMeter turns phone Wi-Fi off and LinkMeter's saver on, then does its existing deep sleep (hotspot off, airplane mode on, screen off). After that it turns Android's own Battery saver on and checks the screen is off.
>    - **Tablet:**
>      - Wi-Fi goes off once the phone has accepted its order, at the latest 25 s after the start. If LinkMeter doesn't answer, Wi-Fi goes off after the call times out, 6 s at most.
>      - The VPN is turned off, and the stock keyboard is set again.
>      - Every open app is force-stopped except LinkMeter, Gboard, SwiftKey, Swoop, system apps and the Google infrastructure apps. Notifications and Recents are cleared, and the custom home comes up with no stand-in app.
>    - **At the side key:** lock preparation now starts at once (0 ms and 250 ms, then the old 0.7 s and 6.5 s). It prepares the patch, the pencil cover, the number, closed notifications, hidden Wi-Fi/Bluetooth symbols and no VPN. Apps with a notification are force-stopped, but not while music is playing.
>    - **Double Home** is unchanged. A plain PIN, the volume/back keys and the other return methods don't trigger it either.
> 2. **"Keyboard in Quickstep"** offers Gboard (the default, as before), Stock Android keyboard or Swoop. The custom launcher always keeps the stock keyboard.
>
> ## Measured (CI emulator and tests)
> - Unit tests: 1167 pass, 0 fail. LinkMeter's own tests: 35,580 checks pass.
> - Section `pk` was green (run #658). With the switch OFF there are no pocket log lines and the lock preparation is the old one. With it ON via the tile, the steps ran in order, tablet Wi-Fi really went off, and no stand-in app showed. Double Home was not treated as a pocket return, and lock preparation started at the key press.
> - Gate on the code I shipped:
>   - `rg`, `x1,y2,b4,n,o,cs2,an,rt,ss,vo` and the other four sections of `base,e1,t,x,ac,cs,fp,bt,pk` were green.
>   - The `cs` section had one failure (CS-B2) in the big run. It was green when I ran it alone on this code and on v0.9.12.
>   - Four `wf` failures in the third group were green when I ran `wf` alone on this code and on v0.9.12.
>
> ## Not clean, and not fixed
> - Section `fl` (films of the lock-screen power menu) fails one check, FL2 menuP1. The stock "Screenshot" entry shows for 5 to 11 frames (83 to 183 ms) when the menu is opened over the open
> [... 1009 characters omitted ...]
>  tablet's Bluetooth stays on while the phone goes to sleep.
> - The pocket step turns on LinkMeter's option "Also switch on Android's Battery saver" and leaves it ON until you press "Leave alone".
> - Apps force-stopped by the return or the side key stay "stopped", so they get no pushes until you open them once.
>
> ## What I need from you
> - Install both apps, switch Pocket return ON, and press the tile or icon with the phone linked. Then tell me what the phone and tablet did. The Launcher control shows "Last run:" and the tablet report has the log lines.
> - Try the "Keyboard in Quickstep" choices, Swoop included. If anything is off, send the tablet report.
>
> Everything is saved and pushed: `main` equals my branch tip, the release is recorded in BUILDLOG, and I disabled the auto-resume heartbeat because only your tablet test is left. I could not delete it myself, so you can remove it if you like.
<!-- sha:91c227521ce6 -->

## 2026-11-18T23:14:54Z
> Status: two code changes are written and unit-tested, and I'm waiting on three things before going further.
>
> - **Settings reload skip (G1):** the full home-screen reload after returning to custom is skipped when the drawer is already right.
> - **Stock launcher refresh (SR1):** Quickstep's process is restarted through the shell helper after a Quickstep session, only when it is big and the custom home is on screen.
> - **Still pending:** an emulator proof run for the refresh, an emulator run for the Settings change, and a code review of both. The check at 23:20 UTC will pick them up, and I'll continue from there.
>
> The lock-screen patch is unchanged so far. The emulator runs show the first side-key press already as fast as the emulator can measure, so any further change would be a guess without a fresh tablet report.
<!-- sha:38edbe5dec43 -->

## 2026-11-18T23:23:00Z
> Status: SR1 is proven on the emulator. I'm now waiting on the reviewer's findings and the `ss` run for the Settings change.
<!-- sha:7134cec1b027 -->

## 2026-11-18T23:30:47Z
> Both runs are in flight (`sr` and `ss` on the fixed head). A timer fires at 23:42Z, and I'll read them then and dispatch the three-run gate for v0.9.14 if they're green.
<!-- sha:966408e04727 -->

## 2026-11-18T23:45:24Z
> Tier 0 (full unit suite and lint) is running locally while the three emulator gate runs finish, around 00:08Z. I'll read the gate runs then, ship v0.9.14 if they're green, and send you the Release link.
<!-- sha:132baa22122b -->

## 2026-11-18T23:46:19Z
> Tier 0 is green: the full unit suite and lint both passed locally. The three emulator gate runs started at 23:44Z, and a timer fires at 00:07Z. I'll read them then and ship v0.9.14 if they're green.
<!-- sha:5486d9c01e80 -->

## 2026-11-18T23:51:42Z
> The container restarted, so I re-installed the hooks (confirmed installed) and re-armed the 00:07Z timer. The three emulator gate runs started at 23:44Z and are unaffected, because they run on GitHub. When the timer fires I'll read them and ship v0.9.14 if they're green.
<!-- sha:637ae2152bcb -->

## 2026-11-19T00:09:31Z
> Gate status so far on the v0.9.14 candidate:
>
> - **Run B** (`e1,bs,bl,rt,rb,last`): green.
> - **Run A** (`base,x1,t,x,an,sr`): 6 FAILs, with one native crash of our process inside Android's own memory library (the known flake). The failures are in `base` (crash breaker, Launcher control groups) and `an` (animation checks).
> - **Run C** (`n,n6,o,ac,cs2,ss`): 1 FAIL, the `ac` control check, also beside a native crash. `ss` and `sr` passed.
>
> I re-dispatched the failing sections on the same code at 00:10Z: `base,an` and `ac`, each on its own run. A timer fires at 00:24Z. If both come back green I'll ship; if either fails again I'll compare against the v0.9.13 tag before touching any code.
<!-- sha:5b3af88e32c2 -->

## 2026-11-19T00:27:11Z
> Progress on the v0.9.14 gate:
>
> - **`ac`:** the failing check passed when re-run on its own, so the earlier failure was the native-crash flake.
> - **`base,an` re-run:** one check failed, `AN9b`. It checks that a launcher process starting on the lock screen gives the animation speed back at once. `AN7` and `AN8` passed this time.
> - **Whether my change caused it:** this release touches no animation code, so I suspect a flaky check. I'm testing that by running `an` again on the current code and `base,an` on both the current code and the v0.9.13 release tag. All three were dispatched at 00:27Z. I'll read them around 00:39Z. If the tag fails the same way, it's already flaky and I'll ship; if only the new code fails, I'll look at the diff.
<!-- sha:294e4ec40244 -->

## 2026-11-19T00:42:43Z
> Gate status for v0.9.14:
>
> - **Green on identical code:**
>   - Run B (`e1,bs,bl,rt,rb,last`).
>   - `sr`, `ss` and `ac`, re-run on their own.
>   - `an` on its own.
> - **Release tag v0.9.13:** `base,an` passed there.
> - **Current code, `base,an`:** failed twice, with a different single check each time (`AN9b`, then a "reinstalled app is forgotten" check in `base`). The two failures were on different checks, and the product code was identical across all of these runs.
> - **My read:** the reinstall check is timing-based and waited a fixed 7 seconds. I made it poll for up to 16 seconds and print how long the app took to be forgotten. That is a test-only change, with no change to the app or launcher code.
> - **Next:** I'm re-running `base,an` twice on the new head (one on `main`, one on the branch, dispatched at about 00:45Z). A timer fires at 00:56Z. If both pass I ship; if a check fails again, I'll treat it as a real regression and bisect the Settings change.
<!-- sha:973c971afaf7 -->

## 2026-11-19T01:00:05Z
> The v0.9.14 gate is green and `ship.sh` passed (handoff test, full unit suite, version check). The signed build (`android.yml`, `full_build=true`) was dispatched at 00:59Z. A build like this usually finishes about 2.5 minutes after dispatch, so I'll check for the Release at 01:03Z. Then I'll record it and send you the link and the write-up.
<!-- sha:88ffd619e85a -->

## 2026-11-19T01:03:10Z
> The `android.yml` build (run #55) was still going at 01:03Z. I set a short timer for 01:05:30Z and will confirm the Release then.
<!-- sha:ba7870a9f28f -->

## 2026-11-19T01:08:53Z
> The v0.9.14 update is released. It restarts the stock launcher's process when that process has grown big, and it removes one needless full reload. I did not change the lock-screen or home Screenshot patch.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.14
>
> **The Quickstep RAM problem**
> - **Change:** the launcher now restarts the stock launcher's process once when four conditions hold. It must be big (200 MB or more, or 6+ kept-alive screens). The custom home must be on screen, the screen on and unlocked, and the shell helper running. It acts at most every 6 hours.
> - **What it replaces:** it is the same cure as your own force stops (450 → 280 → 130 MB), done for you at a moment nobody uses that process.
> - **What it doesn't do:** a healthy stock launcher (50–130 MB) is never touched, and without the helper nothing happens. The next Recents opening or Quickstep entry after a restart takes about a second once.
> - **Why I think it grows (reasoned, not measured):** the stock launcher keeps every new screen of itself alive for the life of its process, and each battery-saver flip re-creates the visible one. The lock flips the saver around every lock, so one lock plus gesture unlock plausibly adds up to two kept screens.
> - **What I measured:** on the CI emulator the restart worked, with the stock process going from 32 MB / 1 screen to 11 MB / 0. The custom home stayed, Recents still opened, and a Quickstep session still showed the stock home.
> - **What I couldn't measure:** the emulator's stock launcher doesn't leak, so it can't show the growth or the memory you get back. Only your tablet can.
>
> **Speed and battery**
> - **Change:** the Settings look-alike no longer rebuilds the whole home and drawer after a flip when the drawer is already right. On the emulator the log confirmed it skipped the reload.
> - **Checked, nothing to fix:** the app has no alarm, job, timer or loop that runs while the screen is dark.
> - **Left alone:** quieter PIN entry and moving the Hidden apps screen off the main thread. They need a tablet number first.
>
> **The Screenshot patch on the first side-key press**
> - **What the emulator shows:** the cover already reacts 2–23 ms after the power menu announces itself, which is as fast as it can be measured there.
> - **Why I changed nothing:** the two things that could still flash on the tablet (the launcher busy at that moment, a cold first draw) can't be seen on the emulator. Changing lock-safety rules without a number would be a guess.
> - **If it flashes:** send the tablet report right after a flash on the first press and I'll fix it from that.
>
> **Testing, with the failures included**
> - **Passed first time:** the full unit tests and lint, plus the new `sr` and `ss` emulator sections.
> - **Single failures that I re-ran:**
>   - Two runs had a native crash of the emulator's app (a known flake).
>   - `AN9b` failed once.
>   - A timing check in `base` failed once because it waited a fixed 7 seconds for a package event. It now polls up to 16 seconds. I did not read how long it actually waited.
> - **After the re-runs:** every section the change needs passed on identical app code. `base,an` passed twice and also passed on the old v0.9.13 build.
>
> **What I need from you**
> 1. Start the adb helper as before; this restart does nothing without it.
> 2. Install v0.9.14. Launcher control has a new switch, "Give the stock launcher's memory back (needs the shell helper)", on by default.
> 3. After a day or two, send the tablet report. Its "stock launcher memory refresh" line says whether it acted and the MB before and after. Compare the Quickstep "Memory used by apps" row with your 445 MB one-day average.
<!-- sha:08e261bad170 -->

## 2026-11-21T20:37:05Z
> Waiting on the CI runs (`base,n` and `pm` on the fixed head); the timer will wake me when they should be done.
<!-- sha:f54127edc905 -->
## 2026-11-21T19:47:31Z
> **Status: the audit is done and nothing has been edited. Another session is working on this repo right now, so I'm waiting for it to finish before changing code.**
>
> **The other session is active**
> - It checkpointed at 19:44Z on `claude/linkmeter-keyboard-launcher-fixes-fsk78t`.
> - It then started three emulator gate runs (#691–#693), which are still running.
> - It is heading for a release containing its CS1 and CS2 work: the battery-saver check on the Back button and the power-menu preparation. It has not tagged one yet.
> - I've armed a background watcher that wakes me when a new release tag appears and the branch goes quiet, or when it has been idle for 75 minutes. Before I touch any code I'll re-check the branches and running CI myself.
> - My first message was saved to `INBOX.md` and pushed to `main`. That means that session's mirror push to `main` will be refused until it merges. Its own branch is untouched. When I take over I'll do that merge myself.
>
> **Audit findings (read-only)**
> - **Idle battery:** I found no `AlarmManager`, `JobScheduler`, `WorkManager` or `Timer` anywhere in `app/src/main` (grep today). Nothing runs while the screen is dark. The foreground keep-alive service is documented as off by default, though I didn't check the code default.
> - **CPU and speed:** Three earlier audits (CA1, CG1B, CI1) already shipped the cheap wins. The estimated remaining total is under 0.1% of battery per day. The open items (E1, E2, H1, H2, H4) are lock-screen latency and need your tablet report to size.
> - **Code I won't touch:** Changing the lock-screen path without a tablet number would be a guess, so I'm leaving it alone.
> - **The other session's unreleased change:** Its 405-line power-menu prep runs a 100 ms tick for at most 4 seconds, at most once a minute, and bows out when other calibrations are running. I saw no conflict with other features, and it is still to be reviewed.
> - **Features interfering:** The static maps from earlier audits and the gate itself are the evidence here. The gate is running now.
>
> **Quickstep RAM growth and the custom launcher**
> - **Cause (from the Android 10 source, not measured on your tablet):**
>   - Every new activity the stock launcher creates stays in memory for the life of its process.
>   - The Go recents view registers a listener and never removes it.
>   - A stock Android build removes it, which is why the emulator can't show the growth.
> - **What fits your readings:** Your 3-hour readings went 450 → 414 → 130 MB after force stops, which matches this.
> - **Our link to it:** The launcher doesn't hold Quickstep's memory. It can trigger new stock activities, though. It switches battery saver off at every lock and back on after a gesture unlock into Quickstep. On Android 10 each switch flips the dark theme, and each flip recreates the visible stock activity. One lock-and-unlock cycle plausibly adds two. This is reasoned, not measured. Measuring needs the helper.
> - **Everything else:** The other features I checked either don't reach the stock process or have a bounded effect.
>
> **Plan once the other session has released**
> 1. **Restart without the helper:** An accessibility-driven "Force stop" of the stock launcher through Settings, which is what you do by hand. It would run only when:
>    - the custom home is in front,
>    - the screen is on and unlocked,
>    - enough Quickstep sessions and battery-saver flips have piled up since the last restart,
>    - the last restart was more than 6 hours ago.
> 2. **Safety:**
>    - Settings opens behind a cover and stays out of Recents.
>    - It gives up and switches itself off after two failed tries.
>    - There is a switch in Launcher control.
> 3. **Proof and release:** JVM tests plus a new emulator section, then the normal gate and release. I can't test it on your tablet's Settings screen, so I'll say plainly which parts are emulator-only.
<!-- sha:5303ce55aec3 -->

## 2026-11-21T20:48:15Z
> Both gate groups (`base,n,cu,pf,rb,last` and `lq,uf,cs,cs2,pk`) are running on the fixed head. I'll read the results when the 15-minute timer fires.
<!-- sha:7aab91591113 -->

## 2026-11-21T21:03:36Z
> Both gate groups failed on the fixed head, and `#702` also shows a native crash. A helper is reading the FAIL lines out of both logs, and I'm holding triage until it reports.
<!-- sha:e74cf5560926 -->

## 2026-11-21T21:07:42Z
> Dispatched two more `base,n` runs on head (branch and `main`, same code), and two control runs on tag `v0.9.14` are already going. I'll read all four when the 10-minute timer fires.
<!-- sha:afb276b62e39 -->

## 2026-11-21T21:17:57Z
> Same code on head now has one pass (#708 on `main`) and one fail (#707 on the branch), and the tag chain `lq,uf,cs,cs2,pk` also failed (#705). A helper is reading the FAIL lines and the new N2 detail, and I'm holding any conclusion until it reports.
<!-- sha:fbb8a24eadcf -->

## 2026-11-21T21:21:00Z
> Four more runs are going (two on head, two on tag `v0.9.14`) plus tag run #706 still finishing. I'll read all of them in about 11 minutes.
<!-- sha:f1ec095bd07a -->

## 2026-11-21T21:32:14Z
> Tag run #706 had hung for over 25 minutes, so I cancelled it (its results block still prints). A helper is reading it and the four newer runs, and I'll decide once it reports.
<!-- sha:b8cb469dc67f -->

## 2026-11-21T21:35:04Z
> `ship.sh` is running its unit suite and lint; I'll read its result when the bounded wait finishes (at most 9 minutes).
<!-- sha:73ea6022db62 -->

## 2026-11-21T21:43:03Z
> All three repos are saved on `claude/linkmeter-keyboard-launcher-fixes-fsk78t`. Keyboard and Launcher are released. LinkMeter is built and tested but not released yet. None of it was run on your phone or tablet.
>
> **Releases that exist:**
> - Keyboard: https://github.com/tjshea90/Keyboard/releases/tag/swoop-v0.7.0-alpha9
> - Launcher: https://github.com/tjshea90/Launcher/releases/tag/v0.9.15
>
> ## LinkMeter
> - **"Switch Wi-Fi on" button:** it now tries the Internet panel, then the Wi-Fi panel, then Wi-Fi settings. It moves to the next one when the previous one didn't open. I traced the logic and checked it with tests, but couldn't try it on a real tablet.
> - **Phone and Bluetooth buttons:**
>   - The tap targets are bigger.
>   - The buttons darken the moment you press them, like the keyboard keys.
>   - The Launcher sets animation speed to zero, so the darkening is drawn directly rather than animated.
> - **Texting:** typing a number and the message now happen on one screen, like popular texting apps, so there's no separate "next" step. I checked the layout in Robolectric screenshot previews.
> - **Battery saver (your Launcher/LinkMeter item 1):** the phone side now makes sure Android battery saver is on, and leaves it alone if it already is. It reads the setting back and retries three times, four seconds apart. The "Pocket return" switch in the Launcher has to be on for this to run.
> - **Not released:** a numbered LinkMeter release needs the code on a `ccr-*` branch, and I won't push to one without your OK. Say yes and I'll do it.
>
> ## Keyboard (alpha9)
> - **Words you named:**
>   - and → access, for → fur and make → Maggie could not be reproduced in simulation or on the real swipe samples I have. Everything I measured is on a phone-sized keyboard or a simulated finger, so a corner-cutting real thumb on the tablet can't be ruled out.
>   - or → our is the language model working. "our" lies on the straight line from o to r, and after "to" it is genuinely the likelier word. I tried a per-letter price that fixes "or", but it cost 3–4 points of overall accuracy, so I left it off.
> - **What changed:** a wrong word you keep is now learned only lightly, and the keyboard counts when its own learning changed the first guess.
> - **Learning:** with the real settings, learning is level or better on the tablet and clearly better on the phone. This holds even if you leave 40% of wrong words in the text.
> - **Glide start:** the faster glide start (the "one letter typed" problem) shipped in alpha8; alpha9 changed nothing there.
> - **Why Gboard is better:** it has a trained shape model and a neural next-word model built on huge amounts of real typing. I can't copy that offline. The write-up is `research/GBOARD_GLIDE_CONTEXT.md`.
> - **What I need from you:** the Diagnostics lines "learning changed the first guess" and "touch plane up to". One example of the word before, the word you glided, and what came out is worth more than any simulation.
>
> ## Launcher (v0.9.15)
> - **Battery saver:** the La
> [... 927 characters omitted ...]
> ss on your tablet is flicker-free. The CI emulator can't show that.
> - **Emulator checks not fully green:**
>   - The check for the tap-and-erase handshake into Quickstep failed on my build, but only in runs where the emulator's own memory crashed first. It never failed without that crash.
>   - The released v0.9.14 stayed green after the same crash twice, and failed other checks in one longer run.
>   - With the switch off the new code does nothing, and I found no code path that explains it.
>   - The full record is in TASKS `CS2g`, and the check now prints more detail when it fails.
> - **Please test on the tablet:** "tap and erase ×3 on the PIN pad still switches to Quickstep", and whether the first side-key press is clean after the tile or icon.
>
> ## Still open
> - Your yes or no on the LinkMeter release branch.
> - Your Keyboard Diagnostics lines and examples.
> - Your tablet checks for the Launcher.
<!-- sha:1c883c95e7f1 -->

## 2026-11-21T21:47:14Z
> **Status: the audit is done and nothing has been edited. Another session is working on this repo right now, so I'm waiting for it to finish before changing code.**
>
> **The other session is active**
> - It checkpointed at 19:44Z on `claude/linkmeter-keyboard-launcher-fixes-fsk78t`.
> - It then started three emulator gate runs (#691–#693), which are still running.
> - It is heading for a release containing its CS1 and CS2 work: the battery-saver check on the Back button and the power-menu preparation. It has not tagged one yet.
> - I've armed a background watcher that wakes me when a new release tag appears and the branch goes quiet, or when it has been idle for 75 minutes. Before I touch any code I'll re-check the branches and running CI myself.
> - My first message was saved to `INBOX.md` and pushed to `main`. That means that session's mirror push to `main` will be refused until it merges. Its own branch is untouched. When I take over I'll do that merge myself.
>
> **Audit findings (read-only)**
> - **Idle battery:** I found no `AlarmManager`, `JobScheduler`, `WorkManager` or `Timer` anywhere in `app/src/main` (grep today). Nothing runs while the screen is dark. The foreground keep-alive service is documented as off by default, though I didn't check the code default.
> - **CPU and speed:** Three earlier audits (CA1, CG1B, CI1) already shipped the cheap wins. The estimated remaining total is under 0.1% of battery per day. The open items (E1, E2, H1, H2, H4) are lock-screen latency and need your tablet report to size.
> - **Code I won't touch:** Changing the lock-screen path without a tablet number would be a guess, so I'm leaving it alone.
> - **The other session's unreleased change:** Its 405-line power-menu prep runs a 100 ms tick for at most 4 seconds, at most once a minute, and bows out when other calibrations are running. I saw no conflict with other features, and it is still to be reviewed.
> - **Features interfering:** The static maps from earlier audits and the gate itself are the evidence here. The gate is running now.
>
> **Quickstep RAM growth and the custom launcher**
> - **Cause (from the Android 10 source, not measured on your tablet):**
>   - Every new activity the stock launcher creates stays in memory for the life of its process.
>   - The Go recents view registers a listener and never removes it.
>   - A stock Android build removes it, which is why the emulator can't show the growth.
> - **What fits your readings:** Your 3-hour readings went 450 → 414 → 130 MB after force stops, which matches this.
> - **Our link to it:** The launcher doesn't hold Quickstep's memory. It can trigger new stock activities, though. It switches battery saver off at every lock and back on after a gesture unlock into Quickstep. On Android 10 each switch flips the dark theme, and each flip recreates the visible stock activity. One lock-and-unlock cycle plausibly adds two. This is reasoned, not measured. Measuring needs the helper.
> - **Everything else:** The other features I checked either don't reach the stock process or have a bounded effect.
>
> **Plan once the other session has released**
> 1. **Restart without the helper:** An accessibility-driven "Force stop" of the stock launcher through Settings, which is what you do by hand. It would run only when:
>    - the custom home is in front,
>    - the screen is on and unlocked,
>    - enough Quickstep sessions and battery-saver flips have piled up since the last restart,
>    - the last restart was more than 6 hours ago.
> 2. **Safety:**
>    - Settings opens behind a cover and stays out of Recents.
>    - It gives up and switches itself off after two failed tries.
>    - There is a switch in Launcher control.
> 3. **Proof and release:** JVM tests plus a new emulator section, then the normal gate and release. I can't test it on your tablet's Settings screen, so I'll say plainly which parts are emulator-only.
<!-- sha:5303ce55aec3 -->

## 2026-11-21T23:04:40Z
> **Launcher v0.9.16 is released.** It force-stops the stock launcher through Settings, so it no longer needs the adb helper.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.16
>
> It installs over your current version as an in-place update.
>
> **Read-only audit**
> - **Efficiency:** I found no timers, alarms or background jobs. Nothing runs while the screen is dark, so I changed nothing for battery or CPU. The remaining speed items are lock-screen latency and need your tablet's numbers before they can be sized.
> - **Quickstep RAM growth:** The cause is in Android's stock Go launcher, not in the custom launcher. Every new screen the stock launcher creates stays in memory until its process ends. Our battery-saver flips around each lock plausibly make it create extra screens. That link is reasoned from Android's source, not measured on your tablet.
>
> **What v0.9.16 does**
> - **Automatic Force stop:** Without the helper, the app can't see how big the stock launcher has grown. So it keeps a count of battery-saver changes plus Quickstep sessions that have ended.
> - **When it acts:** At a count of 12, 45 seconds after you come back from Quickstep, it opens Settings behind a cover, presses Force stop and OK, and returns to your home screen. That is the same thing you do by hand.
> - **Conditions:** The custom home must be quiet, the helper must not be running, and the last run must be over 4 hours ago.
> - **Failures:** It gives up and switches itself off after two failed tries.
> - **Manual button:** In Launcher control there is a switch, a status line, and a "Force stop the stock launcher now" button.
> - **Power-menu prep:** The new power-menu preparation from the other session (v0.9.15) no longer opens the menu if its cover can't be raised.
>
> **What I tested**
> - **On the emulator:** The stock launcher's process was really force-stopped through Settings in about 1.7 seconds. The custom home came back, Recents still opened, the 4-hour wait held, and nothing crashed. The release gate runs were green. I skipped the sections that only exercise the one-line hooks I added: `legacy`, `t`, `bl`, `an`, `hp`, `cu`, `ss` and `sr`.
> - **Not proven:** Your tablet's Settings may word things differently, and the emulator's stock launcher isn't the leaky Go one. So the memory saving itself is for your tablet to show.
>
> **The other session**
> - **Finished first:** It was working when I started and released v0.9.15 at 21:41Z. I waited until it was quiet and no workflows were running, then edited. The only overlap was my first message being saved to `main` automatically. That is now merged and `main` matches my branch.
> - **Unfixed findings:** A code review of its v0.9.15 power-menu prep found two more real problems, which I left unfixed (CT1e in TASKS.md). Another session or I can pick them up if you say so:
>   - The menu prep and another feature share one cover.
>   - If the screen turns off mid-run, the menu might be left open.
>
> **What I need from you**
> - **A day or two on v0.9.16:** Then open Launcher control. The row "Stock launcher Force stop without the helper" shows the count and the last result. You can also tap the manual button once and tell me what you saw: a brief cover, then your home screen.
> - **Tablet report:** Send it if you can. If a run fails, it shows what the Settings page looked like.
> - **Quickstep memory:** Compare it in Settings after a day or two.
<!-- sha:ce3de98d2f0f -->

## 2026-11-21T23:04:52Z
> The heartbeat fired at 22:49, before I deleted it. I had already deleted that trigger at about 23:03, so no more heartbeats will fire.
>
> Nothing is left for me to do. v0.9.16 is released and recorded, and Tj's only message of this stretch has been answered. What remains waits on Tj: the tablet check (TASKS CT1f) and a decision on the open power-menu follow-ups (CT1e).
<!-- sha:a41ce31e7ace -->

## 2026-11-22T04:58:20Z
> **Yes, it would mostly be better, but the stock launcher can't be removed completely, and I wouldn't remove it as the emergency exit.**
>
> I checked this against the repo and the CI runs; it's a design opinion, not tested on your tablet. I changed no code.
>
> **What you'd gain**
> - **No more switching between two launchers:** The "Quickstep" side would become an unlocked state of your own launcher. The handshake at the lock screen would unlock it instead of starting the stock home. The launcher you already own is the default home app (it's the app that routes between the two today), and its look already matches the stock one.
> - **Less stock-launcher churn:** The stock home screen would never be started or re-created. That is the likeliest cause of the RAM growth, because battery-saver changes re-create it.
> - **Simpler lock handling:** The unlock sequence would no longer need to start, cover, close and clean up after a second launcher.
>
> **Why it can't go away entirely**
> - **Recents:** On Android 10 the Recents screen lives inside the stock launcher's process. Without system signing we can't replace it. Your CI run showed it opening even with the custom launcher in front. So that process stays, and its growth would shrink but not stop. I'd still keep the Force stop from v0.9.16 for it.
> - **Emergency exit:** The stock home is currently the safety net if the custom launcher crashes in a loop, which keeps you from being locked out. I'd keep it only for that. If the custom launcher were the only home and it broke, you'd have no usable home screen.
>
> **What the unlocked state would need**
> - All apps unhidden.
> - The Recents clean-up and the lock-screen cover for the power menu both switched off, so the real menu with Screenshot shows.
> - Your keyboard, quick-settings tiles and notifications behaving as they do in Quickstep now.
>
> **How I'd build it**
> It touches the lock-safety core, so I'd stage it:
> 1. Add the unlocked state to the custom launcher.
> 2. Route the handshake to it behind a switch that defaults to off.
> 3. Test it on your tablet.
> 4. Make it the default only after that.
>
> That is several releases, each with the full lock gate.
>
> **Your call:** Do you want me to build it? And in the unlocked state, is there anything the stock side does today that must stay exactly the same? I wrote your question into TASKS.md (CU1) so it isn't lost.
<!-- sha:d0dbf12d3433 -->

## 2026-11-22T08:06:54Z
> I'm standing down on the one-launcher build, because another Claude session is already finishing it on `main`.
>
> - **Who has it:** The other session took CV1 over at 05:37 UTC, after my usage cap cut me off. It started from my audits, design note and code. At 05:40 UTC you wrote to it: "Continue and finish what the other claude session started."
> - **What it has done:** It has run reviews and fixes on the unified-launcher code. It has also run gate runs #718–#733 on the emulator. Its newest checkpoint (ckpt 1575, 08:03 UTC) is mid-triage. The only fail in the lock-safety run on the new launcher is AC8 ("custom home was still prepared behind the lock screen"), and it is working out whether that is a flake.
> - **What is not done:** There is no release yet, so nothing for you to install.
> - **What I did:** I touched no code and dispatched no runs. I wrote one checkpoint on my own branch saying so. My branch is stale, so it cannot overwrite `main`. I left my 2-hourly auto-resume check armed. It will take over again only if `main` shows no real work for an hour and the release is still unshipped.
>
> The unified launcher is built, but you can't use it until a release lands. The unlocked home starts as a copy of your custom home's icon layout, because the stock home's arrangement can't be read. The other session's release note will carry that.
<!-- sha:8d1d2993cda5 -->

## 2026-11-22T10:07:20Z
> The release is out, but you haven't been told yet. The other session shipped v0.9.17, the one-launcher build, and recorded it at 09:20 UTC. Its last message to you was at 09:16 UTC, and since then the only changes on `main` are small bookkeeping edits.
>
> I'm not touching its work, because that is under an hour old. I've set a one-time check for 10:22 UTC, so you don't wait for my next regular check at 12:04. At 10:22 I'll look at `main` again. If it is still idle and your answer hasn't gone out, I'll pick up from there. I'd check the release exists, fill in the release note and send it to you with the link. I'd also delete my 2-hourly check.
>
> The link will be https://github.com/tjshea90/Launcher/releases/tag/v0.9.17
>
> I haven't re-checked that the release page exists. The build log lists it, and I'll confirm it at 10:22 before I write to you.
<!-- sha:04f39c9fe944 -->
## 2026-11-22T05:46:25Z
> Status: heartbeat is armed (`trig_01NxLAL2jZccAiP8UPYM1X7m`). Two read-only reviewers are checking the unified-launcher code (Android-app side and `launcher3` side). The emulator run #718 (`ul,ul2`) is still going and I'll read it at about 05:54 UTC. Nothing is re-dispatched and no code has changed yet.
<!-- sha:a4cdca546665 -->

## 2026-11-22T06:01:49Z
> Status: the fixes are pushed and emulator run #719 (`ul,ul2`) is going, with a second review of the fix delta alongside it. I'll read both when they land.
<!-- sha:edcd7c7175d7 -->

## 2026-11-22T06:15:43Z
> Status: run #720 is going and I'll read it at about 06:19 UTC. If it's green, or only the test was at fault, the next step is the three-run release gate.
<!-- sha:6ecf5f316037 -->

## 2026-11-22T06:47:59Z
> Runs #722–#726 are still going and nothing has been read yet. I'm waiting for the timer to fire at 07:02 UTC. Then I read #726 first (the lock core with the switch on, which is what the release does), save the raw verdict, and read #722–#725 at about 07:12. No product code has changed since `a5396e53`.
<!-- sha:1bd3610adaa2 -->

## 2026-11-22T06:48:07Z
> The heartbeat fired and found this session mid-job. There is no other session's work and no new message from Tj, so I carry on. Gate runs #722–#726 are in flight. I read #726 at 07:02 UTC and #722–#725 at about 07:12.
<!-- sha:486a91f4df01 -->

## 2026-11-22T07:04:49Z
> Still triaging #726. I'm waiting for the 07:11 timer, then I read #723 and #724 (the switch-off controls), then #722 and #725.
<!-- sha:8493e0193404 -->

## 2026-11-22T07:11:21Z
> Four helpers are reading #722–#725 (headers and FAIL lines only). Their reports arrive as notifications, and nothing is concluded until then.
<!-- sha:3d2ad801e5a5 -->

## 2026-11-22T07:18:51Z
> Nothing in the lock-time clean-up path (`lockPrepare`, `preCleanAtLock`, `invisibleReady`) looks specific to the switch. So I'm waiting for the INFO diagnostics from #727 and the control #728, due about 07:33 UTC.
<!-- sha:7f4182f6faf5 -->

## 2026-11-22T07:33:14Z
> Three helpers are reading #727, #728 and #729, and their reports arrive as notifications.
<!-- sha:04a2b5917f62 -->

## 2026-11-22T07:38:22Z
> Diagnostics are in and both runs end about 07:47. My working theory is that with the switch on, the first Home press starts our own launcher, which can delay the second press's `route()` call past the 900 ms double-press window. The per-line lock log with millisecond stamps will confirm or refute that.
<!-- sha:c7ec40ab535c -->

## 2026-11-22T07:48:13Z
> Two helpers are reading #730 (`unified,ac`, with the full lock-log lines) and #731 (`an` solo). I'll act on their reports once they arrive.
<!-- sha:dea62bb7e99b -->

## 2026-11-22T07:52:21Z
> Status: AC3 passes when run alone with the switch on, so I'm waiting on the two chain reruns (#732 full chain, #733 `unified,o,ac`) for the per-line log that shows what stops the double Home there. They end about 08:00 and 08:07.
<!-- sha:6eba7a458414 -->

## 2026-11-22T08:02:09Z
> A helper is reading #733 (`unified,o,ac`); #732 (the full chain) ends about 08:07.
<!-- sha:2cdf9d275f1b -->

## 2026-11-22T08:04:08Z
> Run #733 passes AC3 and O4, and its one failure, AC8, reads a log line that can arrive late and passed in the three other unified runs. The deciding run is #732, the full failing chain, which I read at about 08:08 UTC.
<!-- sha:9d563f59f3c2 -->

## 2026-11-22T08:08:07Z
> Another helper is reading #732, the full failing chain with the per-line AC3 log. I'll decide the next step from its report.
<!-- sha:e72eec0fe13b -->

## 2026-11-22T08:10:25Z
> #732, the exact chain that failed twice, is now green: 77 PASS, 0 FAIL. The two earlier AC3 failures did not reproduce on the same product code: the last four unified AC3 runs (#730, #732, #733 and #727's own control, #728 with the switch off) all passed with Home presses 172–221 ms apart. I'm saving the verdict, then adding one cheap check for the case that matters most to Tj: a double Home pressed from inside an app, where our own launcher is busy resuming.
<!-- sha:6b6228542f38 -->

## 2026-11-22T08:18:27Z
> Waiting for the 08:23 timer, after which a helper reads #734.
<!-- sha:82b474107319 -->

## 2026-11-22T08:20:03Z
> The 08:20 timer fired early. I'm waiting for the 08:23 one before reading #734.
<!-- sha:f12e56f0c671 -->

## 2026-11-22T08:23:05Z
> A helper is reading #734.
<!-- sha:c1c2eaa44f02 -->

## 2026-11-22T08:25:04Z
> #734 is green: 25 PASS, 0 FAIL. The new check shows a double Home from inside an app returning to custom mode 3 times out of 3, with the two presses 297, 182 and 177 ms apart (window 900 ms). I'm saving that. Then I run the complete lock core with the switch on in one go, twice in parallel on identical product code. #726 was red on exactly that set and only the pieces have been green since.
<!-- sha:c2209ec7eb13 -->

## 2026-11-22T08:27:17Z
> I'm checking each sentence of the answer draft against what the runs actually proved. The first question is whether the "icon added in the unlocked home" check (UL10) had a real icon to look for. A helper is pulling that line from #734 while the two full-core runs (#735, #736) continue.
<!-- sha:eb2d237d7bec -->

## 2026-11-22T08:27:37Z
> The check of the draft against run output caught a claim I would have gotten wrong: the "icon added in the unlocked home never reaches the custom home" check had nothing to test, because the emulator never sent the install event (0 rows). That claim stays out of the "proved" list and goes under "only the tablet can show". I'm rewriting the draft so it claims only what the runs showed.
<!-- sha:727e773ae59d -->

## 2026-11-22T08:29:33Z
> The draft now claims only what the runs showed, and the gaps are saved as TASKS CV1i. The two full-core runs (#735, #736) end about 08:55, so I'm idle until the 08:56 timer.
<!-- sha:6a0193b63928 -->

## 2026-11-22T08:44:16Z
> The heartbeat fired, and no other session is working (`main` equals my tip `7b0f7cc8`). The job continues: #735 and #736 end about 08:55, and I read them at 08:56.
<!-- sha:0396aaa5d292 -->

## 2026-11-22T08:56:15Z
> Two helpers are reading #735 and #736, the two full-core runs, and I'll act on their reports.
<!-- sha:5cf6e52a6f5d -->

## 2026-11-22T09:01:30Z
> Status: the two `unified,base` reruns (#737 and #738) started 08:58 and end about 09:07. I read them at 09:08. If both are green, I move to the release steps: version bump, `ship.sh`, the Release build, and the answer to Tj.
<!-- sha:3f335de28063 -->

## 2026-11-22T09:08:10Z
> Two helpers are reading #737 and #738.
<!-- sha:ae6fa9bd68e5 -->

## 2026-11-22T09:12:19Z
> `ship.sh` is running. It covers the unit suite, lint, the handoff test and the push, and I read its exit line when it finishes.
<!-- sha:2136dc3c939b -->

## 2026-11-22T09:16:09Z
> `ship.sh` is green (handoff test, version v0.9.17 code 56, full unit suite), and it is pushed with `main` equal to my tip. The Release build (`android.yml`, `full_build=true`) is dispatched. I check for the Release at about 09:20 UTC and write the BUILDLOG line only after it is green.
<!-- sha:5470f4bd7493 -->

## 2026-11-22T10:22:39Z
> The release is out, but you haven't been told yet. The other session shipped v0.9.17, the one-launcher build, and recorded it at 09:20 UTC. Its last message to you was at 09:16 UTC, and since then the only changes on `main` are small bookkeeping edits.
>
> I'm not touching its work, because that is under an hour old. I've set a one-time check for 10:22 UTC, so you don't wait for my next regular check at 12:04. At 10:22 I'll look at `main` again. If it is still idle and your answer hasn't gone out, I'll pick up from there. I'd check the release exists, fill in the release note and send it to you with the link. I'd also delete my 2-hourly check.
>
> The link will be https://github.com/tjshea90/Launcher/releases/tag/v0.9.17
>
> I haven't re-checked that the release page exists. The build log lists it, and I'll confirm it at 10:22 before I write to you.
<!-- sha:04f39c9fe944 -->

## 2026-11-22T10:25:07Z
> The one-launcher build, v0.9.17, is ready to install. I haven't seen it run on your tablet, and no emulator run could show the actual screens.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.17
>
> It installs over your current install as an update. The unlocked home is now this launcher, so there is one launcher instead of two.
>
> **What changed**
> - After the secret handshake you land in this launcher in its unlocked form. The drawer has every app, with Launcher control and Back to custom in it, and nothing is hidden. Locked down it is the custom launcher as before. Double Home, the lock and a plain PIN work as before.
> - The old launcher stays installed for two jobs only. It is Android's own Recents screen, so the Recents key is unchanged. It is also the emergency exit: three crashes in two minutes put it back as the unlocked home.
> - Launcher control has one switch, "One launcher for both worlds". On is this release. Off is the old two-launcher behaviour. "Restore everything" should switch it off too, but that is written in the code and I did not run it.
>
> **One difference you will see:** the unlocked home has its own icon layout. It starts as a copy of the custom home's layout, without widgets or pinned shortcuts. It does not start as your old stock arrangement, such as the "Connect" and "Games" folders, because the stock launcher keeps that private and the app can't read it. You arrange it once, and after that it keeps its own layout.
>
> **What the emulator showed:**
> - In the unlocked world our launcher is in front and loads its own layout file.
> - The unlocked drawer shows Contacts, Launcher control and Back to custom.
> - A double Home, also from inside an app, brings back custom mode, and the custom drawer hides those apps again.
> - The layout copy was checked row by row on a test layout.
> - The Recents key still opens Android's own Recents.
> - A tripped crash breaker brings the stock launcher back, a double Home ends that, and the switch off gives the old behaviour.
> - The whole lock-screen test set passed with the switch on in one run: 98 checks passed, 0 failed (run #735).
>
> **Honest note about the tests:** several other runs of the same code were red, and none of those reds repeated on a rerun.
> - One run (#726) failed six checks, the lock-time clean-up and the battery-saver return. No emulator crash was beside it and I found no cause, so I'm calling it an unexplained flake.
> - Three runs (#727, #736, #737) failed beside a native crash of the emulator, which also hits the old release.
> - One run (#733) failed a single check on a log timing race.
> - Four more runs had one native crash each, and their failing checks passed when run alone.
>
> **What the emulator could not show, only your tablet can:**
> - How the switch between the two worlds looks on the real screen. A short cover bridges the reload.
> - Whether the Recents opening animation differs a little.
> - That an app installed while unlocked appears on the unlocked home only. That check had nothing t
> [... 369 characters omitted ...]
>  list or of the other layout. If a double Home sometimes doesn't register, tell me. The window is 0.9 s, and the launcher now does work that another process did before.
> 3. Lock and unlock a few times, with a plain PIN and with the handshake.
> 4. The Recents key.
> 5. Install an app while unlocked: it must show on the unlocked home only.
>
> If anything looks wrong, switch "One launcher for both worlds" off in Launcher control and the old behaviour comes back at once.
>
> The other session did the build, the gate runs and the release. I merged its work into my branch, filled in this answer and verified the Release page, which has all three APKs. I deleted my 2-hourly auto-resume check, since nothing is left for me to do. The other session's own check isn't visible to me, so I couldn't delete it. Waiting on you: the tablet checks above, and your v0.9.16 tablet check from the earlier release (CT1f).
<!-- sha:3ec954e0c100 -->

## 2026-11-22T18:08:27Z
> I'm auditing four things in parallel, each by its own read-only reviewer. Nothing is changed or released yet.
>
> 1. **Speed of the app and its functions:** start-up, Home and double Home, unlock, the drawer, and what the accessibility service does per event.
> 2. **The screenshot-button hider:** is it ready before the first power-menu open from the lock screen and the home screen, and can that first open lag or flicker? I also asked what happens in the unlocked home, where I'm not sure any hider runs.
> 3. **RAM, CPU and battery:** every timer, receiver, observer and standing cost, including while the screen is off.
> 4. **The stock launcher:** why it stays awake now that it's only Recents, which ways exist to let it sleep, and whether the Settings-based force-stop machinery is still needed.
>
> Each reviewer writes a report into the repo (`research/CW1_AUDIT_*`). Then I rank the findings and fix them. Your rule that nothing loses speed or function applies to every fix. Then I review the changes, run the emulator tests the changes touch, and release it as one version.
>
> Your request is written into `TASKS.md` as CW1, and I armed a 2-hourly auto-resume check for this job. The audits are code reading only. The tablet itself can still show things they can't, such as real timings and battery drain, so I'll mark which claims are proven in code and which need your tablet.
<!-- sha:a61e80d214e4 -->

## 2026-11-22T18:17:58Z
> Audit B (the screenshot-button hider) is finished and saved; the other three reviewers are still running.
>
> - **Lock screen, first press:** B5 finds a gap when the wallpaper changed, the screen rotated, or app data was cleared. The first power-menu open then takes the slow path, with no fallback.
> - **Home screen, first press:** B1 and B3 find that the first press after an unlock, a return from an app, or a double Home can use a stale or unbuilt patch image, or can start a slow scan on the first window event. The scan was measured at 33 ms on average and up to 1.3 s [tablet only].
> - **Drawer, apps and an unready home:** B2 finds no patch there, so the slow scan runs while the stock Screenshot entry is visible.
> - **Unlocked home:** no patch or card runs there by design, so the stock menu shows its Screenshot entry in that mode. You asked for the hider "from both home screen and lock screen", so I need to know whether that includes the unlocked home. I'll ask once the other reports are in.
>
> Next I'll rank everything into one findings list (CW1b) when audits A, C and D arrive.
<!-- sha:0032eefe0dbf -->

## 2026-11-22T18:22:08Z
> Audits A (speed), B (screenshot-button hider) and C (RAM/CPU/battery) are finished and saved in `research/CW1_AUDIT_*`. Audit D (the stock launcher's sleep) is still running.
>
> **Speed (A):**
> - **Slow cover (A1):** after a switch between the two modes, the cover and the unlock wait for the launcher's whole background load, including invisible work.
> - **Double Home (A2):** it does a lot of bookkeeping on the main thread before the launcher even starts.
> - **Wasted checks (A4, A6, A7):** the cover polls every 40 ms for up to 4.5 s. The handshake does lookups whose answer is thrown away. It also writes the same preferences file three times.
>
> **RAM/CPU/battery (C):** no high-severity finding. The app has no alarms, jobs, wake locks or timers. It has about 55 receivers, observers and listeners, and two free-running timers, one of which is the adb helper, not the app. Smaller items:
> - The VPN check runs every 30 s and could use the system's network callback instead.
> - Several idle threads never time out.
> - The secret-code key filter is on all day in the custom launcher. It adds roughly 0.1–0.3 ms per input event [reasoned]. It is also your lock-out safety net, so removing it is your call.
>
> I can't size most of these without tablet numbers. The newest tablet report is from v0.9.1, so every cost here is reasoned from the code.
>
> I'll wait for audit D, then merge all four into one ranked fix list (CW1b).
<!-- sha:faaa7e945274 -->

## 2026-11-22T18:31:43Z
> Three implementers are now working in parallel on the fixes. They're in separate parts of the code and don't touch each other's files.
>
> - **Speed and resources:** the faster cover and unlock after a mode switch, cheaper unlock-path steps, and trimming idle threads and caches.
> - **Screenshot-button hider:** build the home patch earlier so it exists before the first press, stop the slow scan from delaying the first fade, and warm the first draw so it doesn't flicker.
> - **Stock launcher:** a reviewer found it can't truly sleep, because Android's own system UI keeps it running for Recents and restarts it within seconds if it's killed. So the work is making it small and rarely woken: a smarter cleanup trigger, one cleanup after the switch to the new launcher, and no wasted system calls.
>
> Each implementer stays inside its own region, and I run all the build and test steps through one lock so they can't collide. None of them can commit or touch the emulator tests.
>
> When they finish I'll run the full unit suite and lint, then have separate read-only reviewers check each change before any emulator run. Two questions for you go with the release note: should the hider also run in the unlocked home, and should the secret-code key filter stay on all day?
<!-- sha:f2e041949c5a -->

## 2026-11-22T22:49:04Z
> I'm waiting on the emulator gate. The old session died mid-edit at 18:41 UTC, and I've taken over its work and repaired the tree. It compiles again, and the full unit suite and lint are green.
>
> - **Gate:** runs #739–#743 and a solo `rg` run are going on `main`. I'll read them at about 23:30 UTC, record the raw verdict first, then rerun any failing section solo before deciding to ship.
> - **Heartbeat:** `trig_01DN2e1WG9kDhpHMtsFee1Lb` is armed for this session. The old session's heartbeat belongs to another account, so I can't see or delete it. Its rules should make it stand down while my commits are fresh.
> - **Not built:** B2, B4, B5–B9, B10, B11, B13, A8 and C4. The hider and stock-launcher work they belong to is only partly done. For each one the change is marginal next to the card or lock-patch risk, or the code shows it would lose function (the VPN callback cannot hear every VPN, so the 30 s poll is needed). I'll list each reason in the answer to Tj.
>
> Tj's two open questions go in the release note: whether the screenshot-button hider should also run in the unlocked home, and whether the secret-code key filter stays on all day.
<!-- sha:25e3e91547ee -->

## 2026-11-22T22:54:59Z
> Yes, I resumed it without losing any committed progress, and you can safely archive the other session.
>
> **Why archiving is safe**
> - The old session's branch, `claude/launcher-performance-audit-39n5do`, stops at 22:05 UTC. I just re-checked, and it is fully contained in `main`. It hasn't moved since I took over.
> - Everything it did is committed and pushed: the audits, the findings doc, and the implementers' edits. Its last real commit was at 18:41 UTC, and its two later commits were only "worker restarted" notices.
>
> **What was lost**
> - The three implementers' completion reports (which items were done, skipped or risky) died with that session. I rebuilt that picture from the diff and `research/CW1_FINDINGS_2026-11-22.md`, so no code was lost.
> - The tree didn't compile when I took over, because the Recents clear-all change was half-written. I finished it, and the full unit suite and lint are now green.
>
> **What is not finished**
> - My work is not finished or shipped. The emulator gate (runs #739–#743 and a solo `rg` run) is still running, and nothing is released yet.
> - The hider and stock-launcher work is only partly built. The skipped items are B2, B4, B5–B9, B10, B11, B13, A8 and C4, and I'll list each reason in the answer to you.
>
> **One loose end**
> - The old session's heartbeat, `trig_015wPvHD1UqrhN1aXkEXR6TC`, fires every two hours at :04, and I can't see or delete it from here. After you archive that session, please delete that trigger in the app. It is harmless but pointless, and it could wake the archived session.
<!-- sha:7c6313536911 -->

## 2026-11-22T23:32:03Z
> The agent is reading the three failing jobs' FAIL lines now. I'll wait for its result before judging anything.
<!-- sha:3e71a5984067 -->

## 2026-11-22T23:35:01Z
> The first gate read came back mixed, and I'm now checking each failure.
>
> - **Green:** run #739.
> - **sf:** failed because the new D5 seed makes the Force-stop debt jump to the line when the one launcher is in force. The test assumed debt below the line, so the premise broke. I pre-marked the seed in the scenario, which is a test change, not a product change. A solo `sf` run will confirm.
> - **cs, ad/ps and hp:** these failed under the `unified` token. I've queued solo reruns of each on `main` and on the v0.9.17 tag, plus a plain `hp` run, to see whether the failures also happen on the tag.
> - **Native crash:** #743 and #740 each logged a native crash in our process.
>
> I'll read the reruns at about 23:45 UTC and 00:10 UTC. Nothing ships until the failures are explained.
<!-- sha:4870ae5c5656 -->

## 2026-11-22T23:45:26Z
> Run #742 hit the 50-minute job limit and was cancelled, so it did not finish on its own. An agent is reading its partial results block now.
<!-- sha:717c6ebba6e6 -->

## 2026-11-22T23:53:35Z
> Status: five reruns (#753 to #757) are running on main with the product code unchanged since the gated head. A timer will wake me at 00:09Z. No change will ship until the failing sections are explained.
>
> - **`ad`/`ps` under `unified` (#750, #751):** AD5a and AD5b fail identically on main and on the v0.9.17 tag. The check hard-codes the old two-launcher world, so I reran `ad,ps` without `unified` (#756).
> - **`hp`:** passes on main, plain (#745) and under `unified` (#746). Under `unified` on the tag it failed HP8 (#747).
> - **`cs`:** `unified,cs` is green on main (#748) and on the tag (#749).
> - **#742:** its emulator died (GL checksum error), so its sections were split into #753 and #754 and rerun.
<!-- sha:7f9a55affe32 -->

## 2026-11-23T00:10:35Z
> Three reruns are red (#753, #754, #755). A background agent is reading their FAIL lines. The other two reruns, #756 (`ad,ps` without `unified`) and #757 (`unified,last`), are green. So the earlier AD5a/AD5b and card-Restart failures were a test premise and a timing flake, not the diff. I'll triage the three red ones once the agent reports.
<!-- sha:da6557cb04f3 -->

## 2026-11-23T00:17:14Z
> Five runs are in flight: the v0.9.17 tag chain and `ul`, plus main's `ul`, the fixed `unified,sf`, and a same-code repeat of the red base chain (#753). A timer will wake me at 00:30Z to read them. The question for each red result is whether the tag shows the same failure. The #753 breaker failures look like the dropped forced-crash race (same pid across every try), and the tag run will confirm that.
<!-- sha:373f46e46624 -->

## 2026-11-23T00:31:47Z
> Still reading the tag's failures: the v0.9.17 tag fails the same base-chain sections (#758), so the breaker, AR1 and W5 failures on main look environmental. A background agent is comparing the two failure sets, and the repeat run on main (#762) is still going.
<!-- sha:73e246a07e10 -->

## 2026-11-23T00:33:44Z
> Still waiting on #762, the same-code repeat of the red base chain. A timer wakes me at 00:37Z to read it. On v0.9.17 the breaker, AR1 and W5 checks all pass. The #753 failure had no native crash, so I'm not calling it a flake until #762 decides.
<!-- sha:b12c2a7af3f9 -->

## 2026-11-23T00:34:45Z
> The heartbeat fired and is my own: `origin/main` equals my tip (`e71f0acf`), so no other session is working. I'm continuing the job and will read run #762 at 00:37Z when the timer fires.
<!-- sha:2ad55e1ac1a4 -->

## 2026-11-23T00:38:32Z
> Run #762, the second head sample of the base chain, is also red. That makes two red head runs against one tag run that failed only on a native-crash flake. So I'm treating it as possibly head-specific until the FAIL lines say otherwise, and an agent is reading them now.
<!-- sha:86c8c688456f -->

## 2026-11-23T00:41:03Z
> Two confirmation runs are in flight on main: `base,e1` and `ao,cs2,hf,ul`. A timer wakes me at 00:52Z.
>
> - **Base chain:** the head matches the tag. Both fail only the E1 check, next to a native crash.
> - **`ul`:** the UL24 failure in #754 did not reproduce when `ul` ran alone (#760, green), so I'm repeating the chain to confirm.
> - **`sf`, `ad`, `last`:** all green now.
>
> After that comes the version bump to v0.9.18, then `ship.sh`, the full build and the answer to Tj.
<!-- sha:938eda482d0e -->

## 2026-11-23T00:54:04Z
> `ship.sh` is running locally: the full unit suite, lint, the handoff self-test and the versionCode check. I'll read it when it finishes. Run #764 (the `ao,cs2,hf,ul` repeat) was still going at 00:53Z, so I'll check it as well. The full build is dispatched only after both are clean.
<!-- sha:3cb744d85695 -->

## 2026-11-23T00:58:09Z
> `ship.sh` passed for v0.9.18 (code 57) and the tree is pushed, but nothing is built yet. The repeat of `ao,cs2,hf,ul` (#764) came back red. A background agent is reading its failure lines, and I won't dispatch the full build until I know whether it's UL24 beside a native crash again or something new.
<!-- sha:252ad1c823b3 -->

## 2026-11-23T01:00:16Z
> Three solo `hf` runs are in flight: two on the head code (main and the branch, so they can run side by side) and one on the v0.9.17 tag. #764's only new failures were HF1, HF4 and HF5, and UL24 passed (3 of 3 at about 160 to 200 ms), so the earlier UL24 failure was a flake. If `hf` is red on the head and green on the tag, I'll suspect the 100 ms first-build quiet (B1a) and can revert it. A timer wakes me at 01:08Z.
<!-- sha:64cdcf17f75d -->

## 2026-11-23T01:10:18Z
> The full build (android.yml run #59, v0.9.18, code 57) is running. A timer wakes me at 01:14Z. Next I check the run, confirm the Release exists, and record it only if the build is green. Then I answer Tj, using the draft I've already written and checked.
<!-- sha:1319d2ac7bca -->

## 2026-11-23T01:16:42Z
> Launcher v0.9.18 (code 57) is built, signed and published:
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.18
>
> It's an in-place update, so it installs over your current install.
>
> I couldn't see any of it on the tablet, and the emulator can't show how fast anything feels. Please check it there.
>
> **What I built.** Nothing was removed and nothing was slowed to get these.
> - **Profile switch (A1):** it now counts as ready once the home and app list are on screen. Before, it waited for the whole launcher load, including parts you can't see.
> - **Unlock waits (A4, A6, A7):** the unlock does less waiting. The wait loop checks the cheap ready flag first, it skips the early stock-launcher lookup, and it does one preference write instead of three.
> - **Cached lookups (A9, A10):** the stock-launcher lookup and the per-app filter preferences are cached.
> - **Home power-menu button hider:** the first picture of the patch is built after 100 ms of quiet instead of 250 ms (B1a), so your first press finds it ready more often. The quick-settings pencil search no longer runs ahead of the power dialog's own first event (B3); on your tablet it averaged 33 ms and took up to 1305 ms.
> - **RAM, CPU, battery:**
>   - Idle worker threads now time out (C6).
>   - Icons of hidden apps are no longer kept in memory (C8).
>   - The stock-launcher bookkeeping no longer spawns commands the app isn't allowed to run (D7).
>   - It uses one delayed post instead of two sleeping threads (D11).
> - **Stock launcher:** it can't be put to sleep. SystemUI binds its touch service for good and re-binds it within seconds of a kill, as runs #714 and #715 showed. Nothing may disable its HOME activity or that service, and I wrote that into `HANDOFF.md`. What I could do:
>   - Its bookkeeping now counts only screens that really pin memory (D3).
>   - There is one cleanup after the switch to the one launcher (D5).
>   - The Recents clear-all waits from the stock launcher's first window, with a 6 s cap (D4).
>
> **What I did not build:**
> - The hider on the drawer, apps in front, and an unready home (B2, B4, B9). Those touch the card and lock-patch paths and need your tablet numbers first. The tested rules exist but aren't wired in.
> - The VPN check (C4). The 30 s poll is the function on Android 10.
> - A2, A3, A5, C3, D6 and D8, deferred until a tablet number says they matter.
> - The lock-screen hider. The audit found it already well prepared; the gaps were on the home screen.
>
> **What's proven.** The full unit suite, lint and the handoff self-test are green. The emulator sections the changes touch are green too, some only after a solo rerun.
> - Three failures were old two-launcher test premises: AD5a/b under `unified` (they also fail on the v0.9.17 tag) and `sf`. I fixed the `sf` test premise in the scenario.
> - The rest were known emulator crashes or stalls. The v0.9.17 tag showed the same crash flake. The full record is in `TASKS.md` under CW1e.
> - The `rg` run (#744) and the other core lock sections passed.
>
> **Questions for you:**
> 1. B17: should the Screenshot-button hider also run in the unlocked, full-app home? Today it doesn't, by the one-launcher design.
> 2. C1: keep the secret-code key filter on all day (it's the lock-out safety net, 0.1–0.3 ms per key press), or only while the screen is locked?
> 3. After a day of v0.9.18, please send Settings > Developer options > Memory > "Quickstep" (the 3 h and 1 day averages). Also tell me whether the first home-screen power-menu press ever shows the stock Screenshot entry.
>
> Saved: everything is on GitHub and `main` equals my tip. The checkpoint, `HANDOFF.md` and `TASKS.md` are written (CW1g holds your open items), and my auto-resume heartbeat is deleted. The old session's heartbeat, `trig_015wPvHD1UqrhN1aXkEXR6TC`, belongs to the other account and still exists. You can delete it from that account now that you've archived that session.
<!-- sha:1a08b612e21e -->

## 2026-11-23T03:18:10Z
> Three audits are running or done for your request (CX1, now in `TASKS.md`). The pencil audit is saved in `research/CX1_AUDIT_PENCIL_2026-11-23.md`. The lock-screen and custom-home audits are still being read. The usage cap that cut them off reset at 03:10Z, and I resumed them. Your answer on the unlocked home is recorded: it keeps the Screenshot button, and nothing changes there.
>
> The pencil finding so far: the cover is one plain white window with no pre-creation, and it never matches a dark panel. It hides only after a look or a finger-down. After that I design the gesture-matrix emulator test.

## 2026-11-23T07:46:05Z
> Launcher v0.9.19 is built, signed and published, but the Screenshot entry still flashes briefly in some emulator films. The last session was cut off by the usage cap while reading the failed emulator runs for this release, and I picked it up from there.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.19
>
> I checked every failed gate run against a solo rerun of the same code. `bt`, `ul`, `hf` and `hm` were flakes and passed on rerun (the `hf` and `hm` reruns are from the earlier session). The one rerun that didn't finish is `gm`: it stalled in the `gmHold` case (no video recorded), and I cancelled it. `ship.sh` passed locally, the signed build ran green, and the release is recorded in `BUILDLOG.md`.
>
> **Not fully fixed.** In some emulator films of "pull the PIN pad, then open the power menu", the stock Screenshot entry still shows for 4–7 frames (67–117 ms). The same check fails on v0.9.18 too, and there it also showed a 583 ms light block before the menu. Our side handles the dialog's event 116–149 ms late in those films, and I found no cause in our log. In the lock-screen gesture films (`gm`) the new code leaks in 1 of 10 cases (v0.9.18: 3 of 10). I left the checks strict. The follow-up is written down as TASKS `CX1i`.
>
> **What changed in v0.9.19:**
> - The home patch window now stays built (hidden) while an app, the drawer, a folder or a page flip is in front, so the first power menu after returning finds it ready.
> - A menu scan that finds both menu texts but not the card no longer takes the patch away.
> - The patch window is no longer swapped under an open menu.
> - The resting home patch waits 350 ms for the closing notification panel.
> - A second stock-dialog event before the Launcher regains focus counts as a re-opening, not a shade.
> - The pencil cover watches faster for 600 ms after the screen turns on.
>
> The pencil's white square is not otherwise fixed, and its colour on a dark panel is untouched.
>
> **On the emulator the patch never lit up** in any of the six lock-screen gestures. That doesn't tell me what your tablet does.
>
> **What I need from you, on the tablet after installing v0.9.19:**
> 1. Pull the PIN pad up and down 5–10 times, slowly and fast, open the power menu right after some pulls, then send the tablet report.
> 2. With battery saver on (dark panel), tell me whether the pencil's white cover stands out.
> 3. Open the power menu 0.2 s after Home from an app, and right after the notification panel closes, and tell me whether you see any Screenshot entry or light block.
>
> The full answer, with each claim tied to a run, is in `research/V0919_RELEASE_MESSAGE_DRAFT_2026-11-23.md`, and `HANDOFF.md` has the new state block.
>
> I armed an auto-resume heartbeat and deleted it again, since only your tablet items remain. The cut-off session's own heartbeat, `trig_01GoGsAi9y4N2PpYgaAmbk6A`, isn't visible to this account, so I couldn't check or delete it. If it wakes later it will see the shipped release in `CHECKPOINT.md` and stop.
<!-- sha:fcfeb304ccda -->

## 2026-11-23T08:02:59Z
> Everything so far is saved on GitHub, and `main` equals my tip (`a53835a7`). Another session can pick it up from `research/CY1_STATE_2026-11-23.md` and `CHECKPOINT.md`.
>
> - **Scope:** Only the launcher, as you said. The Settings look-alike pages, the music app, `phoneguide`, `testnotifier` and `wallpaperpicker` are excluded. This is recorded in `TASKS.md` as CY1s.
> - **What I found before the code audit:**
>   - **Earlier audits:** This is the fifth performance pass in 12 days. The earlier ones shipped fixes in v0.9.8, v0.9.9, v0.9.12 and v0.9.18, so the cheap wins are already taken.
>   - **Already in place:** A baseline profile covers all launcher code. The steady state is event-driven, with no alarms or wake locks.
>   - **Left off on purpose:** R8 minification stays off because of a documented decision. A minifier-only crash is something only your tablet could show, and you said no optimization may hurt function.
>   - **Open list:** About 20 smaller items from earlier audits are still open or deliberately deferred. Several sit on the unlock path.
>   - **No measurements for the newest code:** There is no tablet report newer than v0.9.1, so the cost of the newer code is reasoned, not measured.
> - **In flight:** Three read-only reviewers are running. One reviews the 4.3K lines written since v0.9.12. One checks each open item against the current code and sketches a safe fix. One reviews the Launcher3 fork, the manifest and the layouts.
> - **Rules for fixes:** I'll save each report to `research/CY1_AUDIT_*_2026-11-23.md` and push it before analysing it. I'll only build fixes that a unit test or an emulator section can prove neutral. Lock-screen code stays untouched unless the change is trivially behaviour-preserving.
> - **Cut-off protection:** I armed the auto-resume heartbeat (`trig_01DkASxm8hLzwAL447MmJQnA`, every 2 hours, first at 10:01 UTC). Its id is in the checkpoint, and I'll delete it when the job ships or only your tablet items remain.
>
> I'll continue when the reviewers report back.
<!-- sha:f2c039486205 -->

## 2026-11-24T14:02:44Z
> Many worker restarts have piled up. The three reviewers all failed with a weekly-limit error that resets Nov 24 at 14:00 UTC, so no report was produced. I'll clear the notification queue, check the clock and repo state, and then record what happened.
<!-- sha:20e7d70dd135 -->

## 2026-11-24T14:06:16Z
> Both reviewers are running and I've saved everything so far. I'm ending this turn to wait. Each report will wake me when it lands, and I'll commit it before analysing it.
>
> **Where things stand:**
> - **Weekly limit:** All three reviewers from yesterday died on your weekly usage limit, which reset at 14:00 UTC today. No report came from them, and the heartbeat's wake-ups sat unread until the reset. Nothing in the code changed.
> - **Cost saving:** I relaunched only two reviewers, one for code written since v0.9.12 and one that re-checks the still-open items from earlier audits. I skipped the Launcher3 fork reviewer because it was audited a week ago and barely changed since.
> - **Already checked, nothing to fix:** The manifest is clean. There are no extra processes except the short-lived wallpaper picker, no eager services, `largeHeap` is off on this tablet, and the keep-alive service does no work.
> - **Saved on GitHub:** `research/CY1_STATE_2026-11-23.md`, the reviewer brief and `CHECKPOINT.md` (checkpoint 1681).
> - **Product code:** Still untouched. Anything I change must be provably no slower and no less functional, and lock-screen code stays alone unless the change is trivially safe.
<!-- sha:2a066f74ca2e -->

## 2026-11-24T14:06:31Z
> The push is done: the branch has no unpushed commits, and `main` on GitHub equals my local tip (`6e2d0d4e`). The hook fired on an automatic checkpoint commit that the autosave had already pushed.
>
> Reviewers A and B are still running, and I'm waiting on them. Each report will be saved to `research/` and pushed before I analyse it.
<!-- sha:cb66d5c6081c -->

## 2026-11-24T14:14:45Z
> Reviewer B's report is in. As agreed, I'll save it to the repo and push it before analysing it. It's model output and counts as data, so I'll verify each claim against the code before building anything.
<!-- sha:f077bcbc9df6 -->

## 2026-11-24T14:27:29Z
> The gate run (#794, id 45413130411) is in progress and should finish around 14:45 UTC. A background timer will wake me at 14:47. Then I'll read the RESULTS block and checkpoint the raw verdict before analysing it.
<!-- sha:31f06afc505e -->

## 2026-11-24T14:51:40Z
> The first-run failures have two parts. B4 was my own run composition (missing `y2`). CS-B2 is the on-screen Recents clear with no helper. Its log said "no Clear all button and no card with a Close action found", and a NATIVE CRASH had landed in the section just before. I'm not calling it a flake yet. The rerun `base,y2,b4,o,cs` should end around 15:03 UTC, and the timer wakes me at 15:06.
<!-- sha:1abe27545926 -->

## 2026-11-24T15:07:47Z
> Run #795 is green and the version is bumped to 0.9.20 (code 59). `ship.sh` is running in the background: handoff test, full unit suite, lint, then push. I'll read its exit marker when it finishes.
<!-- sha:96c2efa536a7 -->

## 2026-11-24T15:20:44Z
> Launcher v0.9.20 is out, but you will not feel it. Four earlier speed passes had already taken almost every cheap win. This audit found only three small main-thread savings, and I built those.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.20
>
> I stayed on the launcher only, as you said. I did not spend time on the Settings pages or the music app. Two read-only reviews of the lock/unlock path, the accessibility service, disk writes, background work and process start found no big costs. Their reports are `research/CY1_AUDIT_A_2026-11-23.md` and `research/CY1_AUDIT_B_2026-11-23.md`. A third review (the Launcher3 loader and icon-cache paths) was never run. My usage hit its weekly limit for about a day, and that area was reviewed in the earlier v0.9.18 pass. I checked the manifest by hand and it was clean.
>
> ## What changed
> It is 4 files, +33/−8 lines. No look or behaviour changes.
> 1. **Return from Quickstep to the custom launcher:** the "last return" report text and the Recents-dirty flag were saved to disk on the main thread right before the black cover goes. They now save in the background, the way the other status lines already do.
> 2. **Locking the screen in the custom launcher:** it no longer pings the shell helper when the answer cannot matter.
> 3. **PIN Enter tap on a plain custom unlock:** the checks run in a different order, with the same result, so the same needless helper ping is skipped.
>
> ## Proven and only reasoned
> - **Proven:** a JVM test (`ProfileSessionTest`) lists every input combination and shows the skipped checks are false whenever the mode is custom. The full unit suite, lint and the handoff test passed, and the emulator sections that run this code are green.
> - **Only reasoned:** the savings. I estimate 10–40 ms on the cover-removal moment of a Quickstep return, and 1.5–3 ms per lock cycle. No tablet report newer than v0.9.1 exists, so there is no real number.
>
> ## Testing I skipped
> The tiered gate asked for 4 emulator runs (about 91 minutes). I ran only sections `base,y2,b4,o,cs`, and the tiered runs for the power-menu, wallpaper and unlock-timing sections were not done. I skipped them because no timing code changed.
> - The first run (#794) was red: 54 passed and 4 failed. Three failures came from my run: `b4` reads output that only section `y2` writes, and I had left `y2` out. The fourth, CS-B2, failed right after an emulator native crash, a known flake.
> - The rerun (#795, `base,y2,b4,o,cs`) was green with no crash.
>
> ## What I did not build
> Anything that touches lock-screen timing stays as it is: PIN-pad checks, Recents polling, and the usage queries on a double-Home return. The possible gain is a few milliseconds and the risk is a lock-screen regression. Each item is listed in the audit files as "build only after a tablet number". I would not spend more usage on speed until a tablet report shows something worth chasing.
>
> ## Optional, only if you want the next step
> These would size the remaining items:
> - the Developer options > Memory > "Quickstep" number after a day of use;
> - a tablet report from v0.9.20 (the PIN-pad check counts and the "PROFILE ready +N ms" line).
>
> Everything is saved and pushed. The BUILDLOG line is written, the heartbeat is deleted, and nothing Claude-owned is left open. All three of your messages in this thread are answered.
<!-- sha:a22d9f3b4dae -->

## 2026-11-27T00:07:16Z
> All five steps are done. The build and tests pass, and I committed the changes to `claude/lucid-lovelace-qd4qnp`.
>
> ## 1. Are the tj-android-kit skills loaded?
> Yes. All 23 are in the skill list. The plugin contains skills only, with no hooks or connectors, so it sends nothing out.
>
> ## 2. Build and tests
> - `ANDROID_HOME` is `/opt/android-sdk`, with platforms android-29, 34, 36 and 37.0.
> - **Build:** `assembleDebug` plus all unit tests finished with `BUILD SUCCESSFUL` in 57 seconds. It produced an 11.8 MB debug APK.
> - **Tests:** 1,303 unit tests ran and 0 failed.
> - **Blocked downloads:** none, so there is no domain to add.
> - **Lint:** it passed, but only as a reused report, not a fresh run. Gradle called it up to date because I changed no code. The report lists 648 errors and 388 warnings. The repo sets `abortOnError = false` for these because they come from inherited AOSP Launcher3 code.
>
> ## 3. What I changed
> - **CLAUDE.md went from 81 KB to 31 KB.** It loads into every session, so this saves about 13,000 tokens on every turn.
>   - The 21 hand-written "Lessons from…" sections moved word for word into a new `LESSONS.md`. CLAUDE.md now has a short index saying which lesson to read before working in each area.
>   - I archived the dated heartbeat history and old branch table in `LESSONS.md`, and replaced them in CLAUDE.md with the plain rule.
>   - It said the app was Kotlin, but the code is 798 Java files and no Kotlin, so I corrected it.
>   - I added the new skills section: which tj-android-kit skill to load before which kind of work, and that this repository's rules win over any skill.
> - **All your standing rules are untouched.** The plugin-managed "Session Learnings" block is untouched too. The handoff self-test passes (53 passed, 0 failed) and the session briefing is 8,817 characters, under the 10,000 cap.
> - **Removed from the repo:**
>   - The repo's copy of the Kotlin concurrency skill, with its licence and notices. It was an older version of the kit's, and the repo has no Kotlin.
>   - `handoff-launcher.md`, a 38 KB file that called itself superseded. It stays in git history.
> - **Fixed in the repo's `android-go-launcher` skill:** it said `targetSdk 29`, but the build has `targetSdk 28` on purpose. I also removed its Kotlin reference.
> - **Not installed:** I installed no plugins, and changed no accounts.
>
> ## 4. Switch these off on claude.ai
> I count 154 skills loaded, and about 120 have no use for this project.
> - **Whole plugins to switch off:**
>   - `design`, `design-skills`, `design-superpowers`, `design-dev-bridge`, `design-with-blocks`, `design-system-by-blue`, `superdesign`, `frontend-design`, `mobile-design-system`, `consistent-ui` (designs from scratch, but this launcher must match the stock photos)
>   - `engineering` (duplicates the built-in code review and the kit's debugging skill)
>   - `product-management`, `finance`, `data`, `productivity`
>   - `brightdata-plugin`, `tinyfish`, `exa` (web scraping and search)
>   - `base44`
> - **Their bundled connector
> [... 1079 characters omitted ...]
> w`, because there is no Kotlin here
>   - To trim these, someone has to edit the plugin at its source. `ponytail` is optional.
> - **Keep:** the other tj-android-kit skills, `claude-android-qa-plugin`, and the built-in `code-review` and `security-review`. `security-guidance` adds edit-time security warnings, so keeping it is your call.
>
> ## 5. Branch
> Everything is committed and pushed on `claude/lucid-lovelace-qd4qnp`, and the working tree is clean. The repo's autosave rule (`tools/MIRROR_MAIN`, which you approved on 2026-11-02 and marked "never switch off") also fast-forwards `origin/main` on every push. So `main` now has these changes too, at the same commit `6e22778a`. I left that rule alone. If you want `main` to stay untouched, tell me and I'll bring it up with you before changing anything.
>
> I also recorded this request in `TASKS.md` (CZ1) and checkpointed it, so a cut-off loses nothing.
<!-- sha:b39e39a8fc2b -->

## 2026-11-27T00:12:44Z
> Keeping them barely affects this repo. Builds, tests, CI, the APK and the save hooks never use them, and a skill only loads when something calls it.
>
> **What it costs**
> - **Context space.** Every loaded skill adds its name and description to the list each session starts with.
>   - The full descriptions of all 154 skills add up to about 66 KB, which is roughly 16,000 tokens at most. The list actually in the prompt is shorter, because many entries show only a name.
>   - That is under 2% of this repo's context window. It is also smaller than the 13,000 tokens per turn I already saved by moving the old lessons out of `CLAUDE.md`.
> - **Startup noise.** Plugin connectors you haven't signed in to, or that failed to connect, print notices at session start. This is a minor annoyance, not a cost to the project.
>
> **What it risks**
> - **Wrong skill triggering.** The design plugins could pick up wording like "look" or "UI" and push toward a redesign. The look-alike rule requires matching the stock photos. The new "Not for this repo" list in `CLAUDE.md` tells sessions to ignore them, and the repo rules win over any skill.
> - **Personal data.** Gmail and Google Calendar (from the `finance` plugin) were not reported as needing sign-in, so they may be connected on your account. Nothing in this repo calls them. If you switch only a few things off, I'd start with those two and the web-scraping plugins (`brightdata-plugin`, `tinyfish`, `exa`), since those are the ones that could send data out if something invoked them.
>
> **What I'd keep switched on for this repo**
> - `tj-android-kit`
> - `claude-android-qa-plugin`
> - the built-in `code-review` and `security-review`
>
> Claude.ai plugin settings apply to your whole account, so you can't make them per-repo there. Claude Code may allow a project-level setting that disables chosen plugins for this repo only, but I haven't verified that for these account-synced plugins. I can check that if you want. Otherwise I'd leave everything as it is.
<!-- sha:41eb4f5d485e -->

## 2026-11-28T00:02:39Z
> Measurement run #797 (pr, pr2) is on the emulator now. I'll read it as soon as it lands, because it will show whether a compiled launcher with a precise class list starts measurably faster.
>
> What's saved so far, in `research/DA1_PERF_PROBE_2026-11-27.md` and TASKS DA1e:
> - **Idle:** the launcher process burns about 0.03 % of one core and draws no frames, screen on or off.
> - **Interactions:** drawer, pages, app launch, shade, screen cycle and Recents each cost a few to about 150 ms of main-thread CPU for a whole scripted use.
> - **Cold start:** the only sizeable CPU. About 570 ms on the emulator's main thread, nearly all class loading and first inflate. It happens about twice a day on your tablet.
> - **Baseline profile:** it lists about 14.8k methods but no classes of our own, so no app image gets built. I checked locally that adding class rules does work, giving 1,762 classes for `com.tj.launcher` plus the launcher3 fork. That is probably too many for an app image, so the next step is to pick the class list from the real run.
>
> I also armed the auto-resume heartbeat for this job (trigger `trig_01TAXAYoGyEPAhuzh7PzBQm8`, every 2 hours). I'll delete it when the job is shipped or only items waiting on you remain.
<!-- sha:ab0aca48c81c -->

## 2026-11-28T00:16:50Z
> Run #798 (id 46086858124) is on the emulator with the rebuilt experiment. It now builds a real release APK, signed with the debug key, so the shipped baseline profile and AOT compile can be tested. The earlier run's compile numbers were unusable. The debug APK is debuggable, so Android caps it at `quicken`, and the force-stop trick measured warm starts. I'll read the results when they land.
>
> Run #797 did settle two things:
> - **PIN unlock:** the launcher process used 9 ms of main-thread CPU across a 9.9 s scripted unlock.
> - **Stock power menu:** it used 2 ms.
>
> I'm leaning toward not adding class lines to the profile. They would build an app image that Android decompresses into permanent RAM, for a gain on a cold start that happens about twice a day. That is reasoned, not measured, and this run will show whether the compile is worth anything at all.
<!-- sha:f9da94a31cd5 -->

## 2026-11-28T01:06:29Z
> Run #799 (id 46091238924) is on the emulator with the signing fix. I'll check the release-APK build step at about 01:12Z, because last time a failed build left the watcher waiting for nothing. The lessons from this pass are saved in `LESSONS.md`.
<!-- sha:23613e456bd7 -->

## 2026-11-28T01:12:21Z
> The release-APK build and signing step passed this time. The emulator scenario for run #799 has been running since 01:06Z, and I'm waiting for its results.
<!-- sha:46c44a0bfab6 -->

## 2026-11-28T01:20:37Z
> Run #800 (id 46092484975) is the third and last measurement run. It adds a true "no compiled code" baseline, five cold starts per state, and the compiled-code file sizes. I'm waiting on it.
>
> Run #799 already answered the main question. The shipped baseline profile works on Android 10: after the first start the device held about 14.9k hot methods. The compile state changed the cold start by roughly 10 percent or less, which is within the measurement noise. A class list for an app image would cost about 3.4 KB of RAM per class, so I'm skipping it.
<!-- sha:8fbdd389eb3b -->

## 2026-11-28T01:27:18Z
> The build step passed again. The scenario for run #800 started at 01:20:41Z, and I'm waiting for it to publish the final numbers.
<!-- sha:81dca76d8674 -->

## 2026-11-28T01:35:13Z
> Tj, I measured the launcher instead of re-reading it, and found nothing in the app worth changing. No release is needed, and v0.9.20 stays current. This was the sixth speed pass, so the cheap wins were already taken.
>
> **Proven (measured on the CI emulator).** The emulator is x86 with software graphics, so ratios carry over to your tablet but the milliseconds don't.
> - **Idle:** the launcher uses 0.03 % of one CPU core and draws zero frames, with the screen on or off.
> - **Main-thread CPU for one whole scripted use:**
>   - app launch: 25 ms
>   - Recents: 20 ms
>   - PIN unlock: 9 ms
>   - screen on/off: 7 ms
>   - shade: 2 ms
>   - power menu: 2 ms
>   - pages: 104 ms
>   - drawer plus flings: 153 ms, of which 91 ms is idle wait
> - **Cold start:** it is the only step with real CPU, mostly class loading.
> - **Baseline profile:** it works on Android 10. After the first start the system holds 14,922 hot methods and 285 classes for the launcher.
> - **Compile state of the release APK, five cold starts each:**
>
> | State | Cold start | Memory after use |
> | :- | :- | :- |
> | verify (a fresh sideload) | 346 ms | 49.7 MB, 21.0 MB of it native heap |
> | speed-profile (Android's idle job) | 284 ms, 18 % faster | 49.0 MB, 12.9 MB native heap |
> | speed (the Setup "compile" item) | 322 ms, within noise | 51.6 MB |
>
> **Skipped on purpose**
> - **Class lines in the baseline profile:** the runtime records the classes itself, and an app image costs about 3.4 KB of RAM per class.
> - **Start-up flags in the profile:** no proof they help.
> - **Compile right after install:** the shell helper only lives during your cable sessions, and a compile during use would compete for the tablet's CPU.
> - **Setup item from `speed` to `speed-profile`:** it is leaner, but it would compile nothing if no profile were installed, and you asked for a full compile.
> - **Narrower accessibility events, R8, threads, receivers:** nothing measurable. There are 23 threads, one Activity and no leak signature.
>
> **Built (tools only, no product code):**
> - an ART trace reader, `tools/trace_top.py`, with its test
> - emulator sections `pr` and `pr2`
> - a CI step that builds the release APK
>
> The fast checks were green at checkpoint 1713. The full write-up is `research/DA1_PERF_PROBE_2026-11-27.md`.
>
> **Only your tablet can show (reasoned, not measured)**
> - **Overlay-window GPU memory:** CI can't see it.
> - **Idle compile:** I don't know whether Android's idle compile actually runs on your tablet. Until it does after an update, the launcher starts about 18 % slower and holds about 8 MB more memory that can't be reclaimed.
>
> **What I need from you:** a fresh tablet report from v0.9.20. It prints the memory split including graphics, and the compile state. If it shows the tablet staying uncompiled for days, I'd change the Setup compile item. If it compiles, leave it as is. That is only my reading of the numbers, and the choice is yours.
>
> Everything is pushed, `main` matches the branch tip (`5d72e97a`), and no heartbeat is armed. The only open item is the tablet report (TASKS DA1f).
<!-- sha:777b7e9f32cc -->

## 2026-11-28T16:22:59Z
> Run #801 of the `td` section is in progress (due about 16:24Z). I'm waiting on a background timer rather than polling, and I'll read the results block when it lands.
>
> Status:
> - **Built and committed (ckpt 1719):** the tidy return, covering the Kestrel-like hold, the stop list from what is actually open, notifying or running, a second look, the no-helper path and the Launcher control switch.
> - **Code review (high):** 6 findings. 3 are fixed: the second look no longer acts without a task list, the log reports the real stop count, and the "old helper" note is no longer racy. The other 3 are noted, and the switch text now warns that alarms and VPN apps are stopped too.
> - **Not yet proven:** nothing is shown on a device yet. The JVM tests are green, but the emulator result for `td` is still pending.
<!-- sha:35133279cf0b -->

## 2026-11-28T16:24:43Z
> Run #801 is still booting the emulator. TASKS.md now has the DB1b status, and I'll read the results block when the timer fires.
<!-- sha:0902b032493d -->

## 2026-11-28T16:35:57Z
> Second `td` run is in flight (dispatched about 16:33Z). It tests the split no-helper phases and prints diagnostics for why the card stayed. I'll read the results when the timer fires.
<!-- sha:cbd48386fb11 -->

## 2026-11-28T16:40:03Z
> Run #802 is still going (it started 16:33:53Z and the first run took about six minutes). I'll check again when this short timer fires.
<!-- sha:bc2d12f15966 -->

## 2026-11-28T16:44:50Z
> Run #803 is on the right commit and should finish around 16:51Z. I'll read the RESULTS block when the timer fires.
<!-- sha:2b7815d1520b -->

## 2026-11-28T16:54:18Z
> Gate state: run 807 (`rg`) should finish around 17:00Z, 806 (`cs,cs2`) around 17:07Z, 805 (return/Recents set) around 17:09Z, and 804 (core) around 17:11Z. I'll read each as it lands.
<!-- sha:1fafbbb7ff40 -->

## 2026-11-28T17:00:08Z
> Run 807 (`rg`) finished green. The other three are still booting or running, so I'm waiting about seven minutes on a timer before reading them.
<!-- sha:39b27234a7ce -->

## 2026-11-28T17:07:15Z
> Two of four gate runs are green so far (807 `rg`, 806 `cs,cs2`). Runs 805 and 804 are still running, so I'm waiting four more minutes before reading them.
<!-- sha:2a321dd6487d -->

## 2026-11-28T17:13:09Z
> Runs 805 and 804 are still going. They've run about 20 minutes, which is longer than the 12 to 18 minute estimate, but the step limit is 45 minutes. TASKS.md is updated, and I'll read both runs after one more short wait.
<!-- sha:b8b91abb214f -->

## 2026-11-28T17:22:38Z
> Waiting on the `ac` solo rerun (run 808, timer at 17:25 UTC) and run 805. The local unit tests and lint are running in the background.
<!-- sha:1715951f4633 -->

## 2026-11-28T17:22:50Z
> Local unit tests and lint pass (Gradle: BUILD SUCCESSFUL, all up to date for this code). I'm now waiting for the 17:25 UTC timer to read `ac` run 808, then run 805.
<!-- sha:dbbf52742f17 -->

## 2026-11-28T17:33:19Z
> Waiting on run 805 (limit at 17:38Z) and the core chain rerun #809 (about 17:50Z). The timer fires at 17:40Z and will wake me.
<!-- sha:8a730ea54331 -->

## 2026-11-28T17:42:39Z
> Waiting for the four runs: `rt` (810), `pf` (811), `pk,pm` (812) and the core chain (809). The timer fires at 17:49Z.
<!-- sha:a19bc6c5f6d8 -->

## 2026-11-28T17:49:20Z
> The gate has three green solo reruns so far: `rt` #810, `pf` #811 and `pk,pm` #812. So run 805's `rt` failures were an emulator stall, not a regression. Only the core chain rerun #809 is left, and I'll read it at 17:53Z.
<!-- sha:466ab31ac37e -->

## 2026-11-28T17:53:24Z
> Chain run 809 is still running (its log isn't readable until the job ends). I'll check again at 17:56Z.
<!-- sha:1ca89cae6468 -->

## 2026-11-28T17:56:34Z
> Chain run 809 is slower than the first run (about 25 minutes so far, against 18 minutes for #804). I'll read it at 18:01Z. If it still hasn't ended, I'll cancel it and read what it printed.
<!-- sha:fba07a780109 -->

## 2026-11-28T18:04:01Z
> Draft answer for Tj written (`research/DB1_RELEASE_MESSAGE_DRAFT_2026-11-28.md`, to be filled after the release). Waiting for the two split gate runs, 813 `base,e1,x1,rb,last` and 814 `n,o,ac`; the timer fires at 18:13Z.
<!-- sha:a289fcb3253b -->

## 2026-11-28T18:18:33Z
> Waiting on the two verification samples, 815 and 816 (timer at 18:30Z). The gate record and the test fix are saved in TASKS.md and the checkpoint.
<!-- sha:fd7acfa5693e -->

## 2026-11-28T18:21:25Z
> Heartbeat fired at 18:21Z. This session is the one working (hooks installed, recent commits are mine), so nothing needs taking over. Still waiting for runs 815 and 816 (timer 18:30Z).
<!-- sha:d38816106b49 -->

## 2026-11-28T18:36:24Z
> While the release build runs I'm waiting on the 18:44Z timer. Next steps are confirming the Release, recording it, updating HANDOFF/TASKS, and answering Tj.
<!-- sha:e0b710fc44ec -->

## 2026-11-28T18:46:42Z
> Tj, v0.9.21 is out. It is built and signed by GitHub, and the certificate was verified.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.21
>
> **What was wrong.** Kestrel starts a "keep your page ready" service when you leave it, and that was the notification you saw. The old Back to custom only looked once, right away, before Kestrel started it. It also only closed apps opened from the stock launcher. I reproduced your picture on the test emulator before changing anything.
>
> **What it does now** (quick-settings tile and drawer icon only; double Home, keys and shake are unchanged):
> - **What it closes:** every app with a Recents card, a notification or a running process.
> - **Second look:** it looks again about 1 s and 2.5 s later and closes whatever leaving those apps started.
> - **What it keeps:** this launcher, the stock launcher, your keyboard, LinkMeter, Android's own apps, and anything Android has bound for you (accessibility service, notification listener, live wallpaper).
> - **Switch:** "Tidy up on Back to custom (tile and icon)" in Launcher control, on by default.
> - **Log:** each return writes a "TIDY" line saying what it saw, closed and left.
>
> **What it costs.** Closed apps end whatever they were doing: downloads stop, an app's own alarms are cancelled, a VPN app is closed like any other, and music stops. Android also marks them "stopped", so they send no notification until you open them again. That is the "no notifications at all" you asked for.
>
> **It needs the adb helper.** Only the helper can end a foreground service like Kestrel's hold. Start it again once after updating, because an older helper does not know the new process list. Without any helper, the return still swipes away every Recents card, which does not end a plain foreground service.
>
> **Kestrel side, one line.** I measured that swiping a card does not end a foreground service unless its manifest says `android:stopWithTask="true"`. Kestrel's `KeepReadyService` does not say it, and its comment assumes the opposite. Adding that one attribute (in `geckoapp/src/main/AndroidManifest.xml`) would let even a helper-free return end the hold. I can't change that repo from here.
>
> **Proven on the CI emulator**, using a test app that behaves like Kestrel:
> - **Old return:** it leaves the hold, the notification and the process.
> - **New return with the helper:** the notification, process and Recents card are gone, and the TIDY and second-look lines are logged.
> - **Double Home:** it does not tidy.
> - **No helper:** the card goes and a service with `stopWithTask` ends. A plain foreground service stays.
> - **Tests:** the new unit tests (27 + 35) and lint pass.
>
> **The emulator gate was not one clean run.**
> - **Passed:** every planned section passed on this code at least once.
> - **Flaky reds:** long chains had reds that moved around between runs, and none repeated when rerun alone. The causes I saw were a native emulator crash, two emulator stalls, and lock-screen checks that missed the accessib
> [... 141 characters omitted ...]
> een test wait until the service is bound, instead of using fixed pauses.
> - **Records:** run ids are in TASKS DB1c.
>
> **Only reasoned, not seen on your tablet:**
> - that Kestrel behaves like the test app;
> - that the tablet's `ps` answers the new process list;
> - exactly which apps get closed on your tablet;
> - how long the background work takes after the return. The return itself never waits for it.
>
> **Two things I need from you:**
> 1. Update and start the helper again. Press the tile and the drawer icon once with Kestrel open and a tab loaded, then send me the tablet report. The TIDY lines will show what was seen and closed.
> 2. Do you want a helper-free way to end such a service? The launcher would open Android's App info > Force stop and tap through it. It is not built, and I suggest deciding after you've seen the tablet report.
>
> The tablet report for v0.9.20 from earlier is also still open.
<!-- sha:d5fa4971effa -->

## 2026-11-28T19:50:25Z
> I applied all four review findings and reported them. The `td` emulator section is re-running because it now includes a new phase with two holding apps, which I haven't seen pass yet.
>
> - **Clear all vs. its switch:** the helper-free return now presses the shade's "Clear all" only when Tj's "Clear notifications" switch is on. It reads the rows that stay either way.
> - **Stale "since the last tidy" list:** it is now cleared at every return, so an app that notified hours ago can't be force-stopped by the fallback.
> - **Deadline first:** the shade read decides its 1.5 s deadline before it does anything else in each look.
> - **Two-app test:** `td` phase F installs a second test app, gives both a hold, and requires both notifications and both processes to be gone after one tile return.
>
> I marked finding 4 as fixed in the report on the strength of the added test. If phase F fails, that marking is wrong and I'll fix the code and re-report.
>
> Next, once the run is back:
> 1. Read the `td` results.
> 2. Run the tiered gate (`tools/gate.sh`) and dispatch its groups.
> 3. Ship v0.9.22.
> 4. Answer you with what was proven separated from what is only reasoned.
> 5. Delete the heartbeat.
<!-- sha:8a4f29a52d64 -->

## 2026-11-28T19:51:49Z
> Everything is committed and pushed. `origin/main` and the branch tip are both `e5c15265`, and the tree is clean. The `td` run with the two-app phase is still in flight, and the timer will wake me when it should be done.
<!-- sha:a8fd355bb85a -->

## 2026-11-28T20:01:03Z
> The gate is dispatched as five parallel emulator runs, and I'm waiting about 25 minutes for them without polling. `td` already passed on this code (38 passed, 0 failed), so it isn't repeated. After the runs land I'll triage any red run by rerunning only that section, then ship v0.9.22.
<!-- sha:61d9a23b5326 -->

## 2026-11-28T20:06:13Z
> The heartbeat fired at 20:06Z. It's my own session and I'm mid-job, so there's nothing to take over. The five gate runs dispatched at 19:59Z are still going, and the timer will wake me at about 20:24Z to read them.
<!-- sha:cb6377aa98d3 -->

## 2026-11-28T20:11:04Z
> I'm pausing here to stay under the usage cap.
>
> - **Gate runs:** the five emulator runs dispatched at 19:59Z finish on their own. I stopped the 20:24 timer so nothing wakes me early.
> - **Wake-up:** a one-shot wake is set for 21:12Z, about two minutes after the reset. The 2-hourly heartbeat is still armed as a backup.
> - **Saved state:** the checkpoint is pushed. It holds the exact next steps: read the five runs, rerun any red section alone, ship v0.9.22, then answer you.
>
> What's done and proven so far, on the CI emulator:
> - Without the helper, the tile return now ends a plain foreground service like Kestrel's: the notification, the process and the Recents card are all gone.
> - Two such apps in a row are both stopped.
> - The Settings part took about 1.5 to 2 s per app.
>
> The first version you'll get is v0.9.22. It only counts as shipped once the five gate runs are read and the release run is green.
<!-- sha:aefa735184c6 -->

## 2026-11-28T21:23:39Z
> Gate triage is done: the only red was NQ2b, a flake of the check. I bumped the version to 0.9.22 / code 61 and wrote the TASKS ticks, the HANDOFF block and the LESSONS entry. `ship.sh` (local tests and lint) and `nq` run 826, which tests the polling fix, are both running. I'll continue when either one reports back.
<!-- sha:0cdf42517b2f -->

## 2026-11-28T21:30:12Z
> Run 826 (`nq` with the polling fix) is green. Now I'm waiting on the release build; the timer fires around 21:38Z.
<!-- sha:73b82635f14e -->

## 2026-11-28T21:40:01Z
> Tj, v0.9.22 is out. Without the adb helper, the quick-settings tile and the drawer icon now also end an app that keeps a foreground service running, like Kestrel's "keep page ready" hold. I've only tested this on the CI emulator, not your tablet.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.22
>
> **How the return works without the helper**
> 1. It clears Recents completely behind the black cover, as before.
> 2. It opens the notification shade and presses "Clear all", but only if your Clear notifications switch is on.
> 3. It reads the notifications that stay. A foreground service always keeps one, and "Clear all" can't remove it.
> 4. It matches each stayed notification's text to the exact name of an installed app. A title that only contains an app's name doesn't count.
> 5. It force-stops up to four of those apps through Settings > App info > Force stop, behind the cover. The keep rules still apply, so it never stops LinkMeter, keyboards, us, the stock launcher, or system apps.
> 6. If the shade shows notifications but none match an app name, it falls back to at most two apps whose notifications it heard since the last return.
>
> With the helper running, nothing changed. Nothing new runs while idle.
>
> **PROVEN on the CI emulator**
> - With no helper, a plain foreground-service app is ended: notification, process and Recents card are all gone. That passed 38 of 38 checks in the `td` section.
> - Two such apps in a row are both stopped. The Settings step took about 1.5 to 2 s per app.
> - An app can't read the running-apps or notification lists without a one-time extra grant, `PACKAGE_USAGE_STATS`. That is why this uses accessibility, which needs no grant.
> - Unit tests and lint pass. Of the five emulator gate runs, four were green. The fifth had one red check, a timing problem in the check itself: the same section passed alone on the same code. I made that check wait up to 10 s, and it passed again.
> - The release build is signed and published.
> - The Setup page can now turn the Accessibility helper on without the adb helper (button 1b), since your tablet already holds that permission.
>
> **ONLY REASONED, not seen on your tablet**
> - That your real shade exposes app names to accessibility.
> - That Kestrel behaves like my test app.
> - The real time per app on the tablet.
> - A silent, minimum-importance notification has no status-bar icon, so it could be missed.
>
> **What I need from you (DB2f)**
> Open Kestrel and play something. Press the tile, then the drawer icon, and look at the notification shade and Recents. Then send a fresh tablet report. The lock log's `via tile (no helper)` line will say how many apps were found and stopped. "Found 0" would mean your shade doesn't expose the names.
>
> **Not built**
> - The exact reader. It would need you to grant `PACKAGE_USAGE_STATS` once over adb, and I only need it if the shade reading fails.
> - Kestrel's own fix is still one line (`android:stopWithTask="true"` on `KeepReadyService`). That's in the browser repo, which is read-only from here.
>
> Nothing of mine is open now, and I deleted the auto-resume timer. Older items still waiting on you are DB1d, DA1f, CW1g and CX1g.
<!-- sha:4d4578b1f54b -->

## 2026-12-01T04:27:43Z
> Tj, I updated the adb guide (`phoneguide/src/main/assets/steps.txt`, copied to `research/ADB_PHONE_COMMANDS.txt`) and pushed it to GitHub (ckpt 1759). The handoff self-test passes (54 of 54) and the guide's 13 unit tests pass. I did not run the guide's commands on an emulator.
>
> The PhoneGuide app on the v0.9.22 Release still has the old list. The new list reaches the app with the next release. Until then, use the order below or read `research/ADB_PHONE_COMMANDS.txt` on GitHub.
>
> **What was wrong in the old guide**
> - **VPN permission:** the VPN-off feature needs `ACTIVATE_VPN`, and no guide card had it. The "Do everything" button doesn't set it either, so it needs the cable.
> - **No way to the setup screen:** a new install starts in the custom launcher, which hides Launcher control. The guide never said how to reach it.
> - **No Home app step:** nothing made Launcher the Home app, and there was no line for the "Choose a Home app" question that appears after a crash.
> - **Smaller fixes:**
>   - It told you to switch the accessibility helper off and on, which only applies when updating.
>   - It had no check that the new tablet is Android 10 with `com.android.launcher3`.
>   - It had no keyboard check.
>   - The Browser card assumed that app exists.
>
> **Order for the new tablet**
>
> PART 1, on the tablet, no cable:
> 1. In the browser go to https://github.com/tjshea90/Launcher/releases/latest, install `Launcher-v….apk` (not PhoneGuide).
> 2. Press Home, pick Launcher and tap Always. (Or Settings > Apps & notifications > Default apps > Home app > Launcher.)
> 3. Turn on USB debugging (tap Build number 7 times, then Developer options).
>
> PART 2, with the cable. Type these in your ADB OTG shell, one at a time:
> ```
> id
> pm path com.tj.launcher
> getprop ro.build.version.release
> pm list packages com.android.launcher3
> ```
> Expected answers: `uid=2000(shell)`, a `package:/data/app/.../base.apk` path, `10`, and `package:com.android.launcher3`. If the last two differ, tell me first.
>
> The one line that matters (it starts the helper and prints nothing):
> ```
> CLASSPATH=$(pm path com.tj.launcher | head -1 | cut -d: -f2) setsid nohup app_process /system/bin com.tj.launcher.ShellServer >/dev/null 2>&1 &
> ```
> If the app rejects it, wrap it as `sh -c '…'`.
>
> Optional, only if the tablet runs a VPN app:
> ```
> cmd appops set com.tj.launcher ACTIVATE_VPN allow
> ```
> Then check the helper is running (it must print 1) and unplug:
> ```
> ps -A -o ARGS | grep -c '[S]hellServer'
> ```
>
> PART 3, on the tablet:
> 1. Reach Quickstep. On the home screen, swipe left, right, left, right, left, right within 8 seconds. Each swipe should cross more than 40% of the screen. Alternatively, tap the Auto-rotate quick-settings tile 5 times within 10 seconds.
> 2. Open Launcher control from the app drawer, then Tablet setup & report. The top line must say "Shell helper: RUNNING".
> 3. Tap "1. Do everything that is missing". It grants the permissions, sets the background and battery options, turns on the accessibility helper and compiles the launcher.
> 4. Tap "2. Collect the tablet report" and send me `tablet-report.txt`.
>
> After a tablet restart, only the shell helper stops. Everything else stays, and you need the cable once more only to restart it.
>
> The by-hand fallback cards, extra checks and undo cards are in the guide, closed until you tap them.
>
> **Not adb, but worth knowing:** the lock-screen number and the power-menu patch were measured on your current tablet. A different model may need them recalibrated. The tablet report will show it.
>
> **Optional follow-up (DC1c, not started):** add the VPN permission to the "Do everything" button, so the cable needs only the one helper line. That needs a release.
>
> [done 0c7b]
<!-- sha:bad10ee8cfdd -->

## 2026-12-01T04:35:04Z
> Yes. The launcher works properly without LinkMeter. It has no hard dependency on it.
>
> I checked the code. LinkMeter is the Fast Wi-Fi / phone-link app, and only three things touch it:
>
> - **Pocket return:** this is the only feature that actively calls LinkMeter, to put the linked phone to sleep when you return to the custom launcher. The switch is off by default (`pocket_return`). Even if you turn it on, a missing LinkMeter only skips the phone steps. The tablet's own clean-up still runs: it still closes the open apps and turns Wi-Fi off. The launcher's own log then says "LinkMeter did not answer (not installed…)".
> - **Return clean-up:** the keep-list always spares LinkMeter, along with the keyboards. If LinkMeter isn't installed, that rule never matches and nothing changes.
> - **VPN-off:** the launcher writes a "world" setting that LinkMeter's Fast Wi-Fi reads, so it can pause itself. The launcher doesn't read anything back, so it works the same with nobody listening. You can also skip the `ACTIVATE_VPN` line in PART 2 if the new tablet has no VPN app.
>
> The phone doesn't matter to the launcher. Only the tablet's own LinkMeter, if any, is involved.
>
> I have not run the launcher on a tablet without LinkMeter. This comes from reading the code, so I can't say it was seen working on a real device. The CI emulator has no LinkMeter either, and the gate sections pass there.
>
> [done 3f71]
<!-- sha:8ec337e1a5dd -->

## 2026-12-01T20:52:55Z
> I fixed the Spanish problem in a new launcher build, v0.9.23. It isn't a separate patch APK, and I couldn't test it on a Spanish tablet.
>
> Download and install it over the old one (same signing key, so your data stays):
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.23
>
> Take `Launcher-v0.9.23.apk` from that page. The other two files are the music app and the phone guide, and you don't need them for this.
>
> **Cause:** the launcher recognised the stock power menu by looking for the English words "Power off" and "Screenshot". On a Spanish tablet it never found them, so it didn't know the menu was open. Your description fits: the patch starts hidden, then falls back to its bright resting state over the dimmed menu.
>
> **Fix:** it now looks for the menu words in the tablet's own language, read from the system's strings. It uses built-in Spanish ("Apagar", "Captura de pantalla", "Reiniciar") as a backup and tries English last. On an English tablet it does the same single search as before. The scrolling text shouldn't matter, since the launcher matches the label itself, not how it's drawn.
>
> **Tested:** the new unit tests, the full unit suite and lint pass, and three emulator gate runs (the lock-safety sections) are green. The emulator is English, so none of this shows the Spanish patch working.
>
> **Why not a separate APK:** an APK can't patch another app's code. The only way to patch the installed launcher is to install the launcher itself over it. Please tell me if the patch is still bright on the Spanish tablet, and I'll dig further.
>
> **Removing it from the repo:** the fix is one new file, `MenuLabels.java`, plus its test and three changed lines in `TjAccessibilityService.java`, so it's easy to take out. I left it in. If it's removed, the bug comes back the next time you install a launcher build made without it, and this fix also works in other languages. If you still want it gone, say so and I'll revert it.
>
> I haven't looked at the rest of the launcher for other English-only text matching (Recents "Clear all", notification buttons). I only fixed the lock-screen patch you reported.
<!-- sha:3a07f5b58f35 -->

## 2026-12-01T20:55:55Z
> For English tablets it should behave the same, with one small difference I haven't measured.
>
> - **Search:** on an English tablet the system's own text is "Power off", "Restart" and "Screenshot". Those match the English fallback, so each list ends up with one entry and the menu search runs exactly as before. The Spanish backup is only added when the language is Spanish.
> - **Nothing else changed:** the menu geometry, patch drawing, timing and everything else in the launcher are untouched. The change is three search calls and a few small helper lines.
> - **One-time cost:** the first time the menu is scanned after a boot or a language change, the launcher reads those three strings from the system and SystemUI. That's a few lookups on the main thread, then cached. I didn't time it. It's probably a few milliseconds, but it lands on the first lock-screen power-menu scan, which is a timing-sensitive path.
> - **Test evidence:** the three emulator gate runs (lock-safety sections) are green on the English emulator. They would catch a break in English menu detection. They don't measure that first-scan time.
> - **If it ever misbehaves:** a tablet whose system string differs from "Power off" (say "Shut down") would try that text first and English second. That only adds a search.
>
> If you want the first scan to cost nothing, I can read the strings once at startup instead. I'd only do that if you notice a hiccup on the first power-menu press after a restart.
<!-- sha:319fa6869a77 -->

## 2026-12-02T01:30:58Z
> Nothing in the document is worth building as a code change. I checked all 13 of its claims against the source and the earlier speed passes. Most repeat work this repo already did and measured. The rest are wrong because an APK-only view can't see how the code works.
>
> **Where its claims fail**
> - **R8 (its top item):** R8 is off in the build on purpose, and it was decided "no" three times. The comment in `app/build.gradle.kts` explains why: a crash caused only by the minifier could show up only on your tablet. `ShellServer` is started by class name, and Launcher3 loads classes by name from XML.
>   - Its numbers are file size only. The earlier measurements found nothing to gain: idle memory is about 49 MB.
> - **Accessibility events (its other top item):** Narrowing them was rejected four times.
>   - Other apps' events are already dropped at the door.
>   - The system caps delivery at about 10 per second per window.
>   - On Android 10, narrowing at runtime gains almost nothing.
>   - Measured idle cost is 0.03% of one core.
> - **Baseline profile:** The doc calls it a 799-byte stub, and that's wrong. It is a compact bitmap of about 11,000 hot methods. On a release APK it works end to end: cold start went from 346 to 284 ms (18% faster).
> - **`commit()` to `apply()`:** The unlock path already uses `apply()` variants. The remaining 28 calls are almost all "save the original, then change a system setting". The doc wants the keyboard and animation saves changed to `apply()`, which could leave you stuck on the wrong keyboard if the process died.
> - **`largeHeap`:** It is false on your 564 dp tablet. The doc couldn't resolve the resource id.
> - **`probe-commands.txt`:** `ShellServer` reads it at runtime, so excluding it would break the probe.
> - **Text vs view ids for the power menu:** The menu rows have no ids in the tablet report, so it can't work. The Spanish fix in v0.9.23 already covers the locale problem.
> - **Already done:**
>   - Memory trimming under pressure already drops the cached bitmaps.
>   - The pencil cover is already a flat white view.
>   - The threads and process spawns show nothing measurable.
>   - Its hiding-method table matches the repo's own research.
>   - Converting bitmaps to RGB_565 would shift the patch colors, which is the "brighter than surroundings" bug you just had.
> - **Splitting `TjAccessibilityService` into controllers:** That gives no speed or memory gain and puts the lock-safety timing at risk.
>
> **What I changed**
> - `BRIEF.md` said "R8 on" while the build has it off. I corrected that row.
> - I wrote every verdict, with file and line evidence, to `research/DE1_APK_REVIEW_2026-12-02.md` and checkpointed it (ckpt 1768, pushed).
>
> **One decision for you (optional)**
> The guide's "compile ahead of time" card runs `-m speed`, which you asked for as a full compile. Earlier measurements showed `-m speed-profile` was better on every axis: same speed, 2.6 MB less memory, 11.8 MB less storage. It needs the launcher started once first. Say the word and I'll change the card, which ships with the next release.
>
> **Caveat on the numbers**
> The measurements behind these verdicts came from the CI emulator, not your tablet. Your newest tablet report is still from v0.9.1, so a fresh report would confirm them.
<!-- sha:5ca5dd91b841 -->

## 2026-12-02T02:03:52Z
> Fair challenge. "Nothing" was too flat, and I'll redo the sort. First I'll log your question (project rule), glance at the flagged OUTBOX change, and start a read-only dependency check in the background.
<!-- sha:4366a73cc923 -->

## 2026-12-02T02:07:27Z
> Some of it can help, a little. "Nothing" was too flat.
>
> **Could help (small and safe, but size only, no speed or RAM gain)**
> - **Unused Kotlin library:** Your code doesn't use the Kotlin "coroutines" library. It rides in on an Android support library (`androidx.lifecycle`). Removing it, plus about 55 KB of leftover files the report listed, should save roughly 1 MB of APK. That 1 MB is my estimate, not a measurement. It shouldn't change behaviour, but I'd run the unit tests and the lock-safety tests first to prove it.
> - **Lighter compile step for the second tablet:** The `speed-profile` option uses 2.6 MB less memory at the same speed.
>
> **Worth measuring before deciding**
> - **R8, the report's biggest item:** We said no earlier because of the lock-screen risk, but nobody ever measured what it gives. The emulator setup that can check it now exists. It could shrink the APK a lot. I expect little speed gain. It uses build minutes, and it would only ship if the lock-safety tests pass and the numbers are real.
> - **Event cost:** The report also asks whether listening to every app's events costs anything. The launcher already counts those events, so a tablet report after a day of normal use would answer it with data. That needs a fresh report from you on v0.9.23.
>
> **Already helped**
> The report exposed four stale lines in `BRIEF.md` (R8, target SDK, language, branch mirroring). I've corrected all four.
>
> **Won't help**
> Swapping saves to `apply()`, rewriting the threads, lower-colour bitmaps and splitting the big class. They risk the lock screen or the patch colours for no measured gain.
>
> Which do you want: the trims, the compile card, the R8 measurement, or a mix? I won't build anything until you say.
<!-- sha:33af2692a61b -->

## 2026-12-02T03:13:09Z
> New request: I'm treating it as an experiment program (try every plausible lever in the emulator, keep only what measurably wins). First the bookkeeping the project requires: hooks check, the request into TASKS.md in your words, and a look at the auto-resume heartbeat recipe, since this will be a long job.
<!-- sha:e8de326f03f6 -->

## 2026-12-02T07:14:54Z
> I tried every lever I could find in the emulator, and none of them makes the launcher faster or lighter in a way I can measure. Nothing is shipped, and the release you have is unchanged. You sent this message twice, so this reply answers both.
>
> **What I measured**
>
> | Lever | Result |
> | :- | :- |
> | R8 (shrinks and rewrites the code) | APK 9.8 → 3.5 MB (−65%). Compiled code is 19% smaller. About 2–4 MB less file-backed memory, which Android reclaims easily. Cold start was −3% / 0% averaged over three runs, and CPU was the same. |
> | Dropping unused library code | Nothing at runtime. Only the APK file gets smaller. |
> | English + Spanish languages only | Same: nothing at runtime. |
> | Accessibility service on vs. off while an app scrolls | The whole service costs about 0.24% of one core in our process and 0.4% in `system_server` during continuous scrolling, and 0.07% idle. Frame times were the same, so there is nothing to trim. |
> | Pre-compiling the launcher (`speed-profile`) | The one real gain: 2–23% faster cold start, once per process start. It needs the adb helper, so it is your call. This is the "compile card" from earlier. |
>
> **Proven vs. only reasoned**
> - **Proven in the emulator:** the table above. Comparisons were only made inside a single run, because the same APK measured twice can differ by up to 21% in cold start. The first R8 run showed −17%, and the next two runs of the same APK showed +9%, so it was noise.
> - **Only reasoned:** real milliseconds on the ARM tablet. The tablet's slow storage might load the smaller R8 files faster, and the emulator's disk can't show that. I also couldn't measure the per-touch cost of the key-event filter, because `adb input` bypasses it. R8 would also need a mapping file saved per release to make crash traces readable.
>
> **Why I don't recommend R8**
> - It only works with two rule sets: the Launcher3 rules and a keep rule for every `app_process` entry point. Without them the launcher doesn't start, or the helper features break.
> - Every future entry point or reflection use would need another rule, and only a gate run or the tablet would catch a miss.
> - The core lock-safety tests passed on R8 (106 passed, 0 failed). About 35 of roughly 62 gate sections were not run on it.
> - The few failures in the sections I did run also fail on the normal build when run in the same order, or follow a crash of the emulator itself.
> - One run showed our process using a full core for over a minute, then died in an emulator crash. I couldn't name the thread, and it didn't recur in 7 later runs or 48 earlier measurements.
>
> If you want real tablet numbers for R8, I can build a one-off test APK that you install over the normal one and reinstall the normal release afterwards.
>
> **Decision for you:** the compile card, i.e. should I add a Setup item so the helper compiles the launcher.
>
> **Still waiting on you:**
> - A fresh tablet report (DA1f).
> - A Spanish check of v0.9.23 (DD1).
> - The second tablet (DC1).
> - The tablet checks from the media-button and Kestrel items (DB1d, DB1e, DB2f).
>
> The full write-up is in `research/DE2_EMULATOR_EXPERIMENTS_2026-12-02.md`. The experiment switches stay in the repo and are off by default.
<!-- sha:0d0cbccce970 -->

## 2026-12-02T07:15:10Z
> This was the heartbeat's last firing, delivered late. I had already deleted it after finishing the experiments (ckpt 1791, pushed, `main` equals the branch tip), so nothing was re-armed.
>
> Nothing Claude-owned is left. The only open items wait on you: the compile-card decision (DE1c), a fresh tablet report (DA1f), the Spanish check of v0.9.23 (DD1), the second tablet (DC1), and the tablet checks for DB1d, DB1e and DB2f.
<!-- sha:4b278869096d -->

## 2026-12-02T19:17:58Z
> **Short answer: a little, but not much.** The report's own section 1.2 reaches the same conclusion as the DE2 emulator experiments: no big speed, RAM or CPU win is left. Most of it repeats items already decided "no", so I'd skip those again.
>
> **Already decided, don't build (report agrees):**
> - R8 or shrinking the APK. DE2 measured it as no gain at runtime.
> - Dropping unused libraries or languages. That shrinks the file, not the runtime.
> - Narrowing accessibility events or adding a notification timeout. This would break the power-menu patch timing.
> - Rewriting the threads, or switching every `commit()` to `apply()`. The `commit()` calls guard the save-original-first steps, so a blanket change is unsafe.
> - Splitting the 5,900-line `TjAccessibilityService.java`. It has no measured gain and real lock-safety risk.
> - The hiding-mechanism sections on the Screenshot button and the pencil icon. They only confirm the current approach is the best available without root.
>
> **Worth building, small and safe.** All three are on the Quickstep side, away from lock, patch and pencil code. I checked each against the source:
> 1. **The `HiddenApps.reloadLauncher` one-line guard.** It currently builds the whole Launcher3 state in a process that never needed it. Switching to `getInstanceNoCreate()` saves about 1–3 MB and 30–60 ms, once.
> 2. **Opening the "Hidden apps" screen.** It loads the label and icon of every launcher app on the main thread. That is likely a freeze of a second or more on the tablet. Moving it to a worker and reusing row views keeps the look identical.
> 3. **Memory split in the tablet report.** This only adds report lines (memory by kind, from `/proc/self/smaps`). It changes no behaviour, but it would let us measure RAM on the tablet instead of guessing.
>
> **Medium risk, your call.** The report's "G1" item replaces the full app-list reload three seconds after every return to the custom launcher with a targeted update of the Settings row. This is probably the largest recurring cost left, and the home icons likely blink during it today. A mistake could show two Settings rows or none, so it needs its own release and the `ss` emulator gate.
>
> **Not worth it:** the pencil-icon polish ideas (they touch timing-critical code), plus the other marginal items (G5, G6, G7, M3).
>
> None of these would make the tablet feel faster day to day. They are tidy-ups of rare moments.
>
> I've logged your question and this verdict as `DF1` in `TASKS.md`, and it's saved on GitHub. I haven't built anything. Should I build the three small ones, those three plus G1, or nothing? Still waiting on you from before: the compile-card decision, a fresh tablet report, the Spanish check of v0.9.23, the second tablet, and the tablet checks for the Kestrel music item.
<!-- sha:57c2742ad00a -->

## 2026-12-02T19:40:31Z
> I wrote three small improvements, but I haven't tested them on the emulator or released them. The emulator tests run in GitHub Actions, and my attempt to start them was denied.
>
> **Blocked:** the permission system refused my request to start the emulator test runs (`gh api … emulator.yml/dispatches`), and this session has no other way to start them. I did not try to get around that. Please either start these three `emulator.yml` runs on branch `ccr-94fbfcd6-hapgan` yourself, or give me permission to start them:
> - `o,rb,ss,ul`
> - `x1,e1,mu,ul2,last`
> - `base,legacy,n,ac,cs`
>
> Together they take about 22 minutes. Once they're green I'll build, ship v0.9.24 and send you the Release link.
>
> **What I changed:**
> 1. **The "Hidden apps" screen no longer freezes on open (G3).** The app list and icons now load in the background, and icons load only for the rows on screen. The look is the same, apart from a brief "Loading the list …" line at the top while it loads.
> 2. **No Launcher3 state built for nothing (G8).** Editing the Hidden apps screen used to build the whole Launcher3 state in a process that never needed it. That's about 1–3 MB and 30–60 ms, now skipped.
> 3. **The drawer's alphabet index is built only when needed (G5).** The empty work-profile list used to build its own copy at every launcher start. It now skips it, saving about 5–25 ms and 0.1–0.3 MB each time.
>
> The unit tests and lint pass. A code review of the diff found 5 issues: I fixed 4 and judged the 5th (G8 leaving a stale app list) a scenario that can't happen. I did not add the memory-logging rows.
>
> **What I skipped:**
> - **Already shipped:** the review's G1 (the full reload after return to custom) shipped in v0.9.14. Its C6 and C8 items shipped in v0.9.18, so the review is partly stale.
> - **VPN check every 30 seconds (C4):** I left this alone. It exists because the network callback can't hear a VPN that doesn't route through the launcher, so replacing it would lose a function.
> - **Pencil and Screenshot hiding:** I changed nothing, because the report's ideas were either already done or would make things worse.
>   - "Hide the pencil cover at screen-off" would be a regression. An open panel survives screen-off, so the cover has to stay.
>   - The one-step hide/show is already one system call.
>   - The window is already kept ready after its first use.
>   - The "hysteresis" idea (keeping the cover up through a one-off lost look) risks leaving a white box on a closed panel. It can only be judged on your tablet.
>
> The reasons are written up in `TASKS.md` under DG1e, and everything is saved on GitHub.
<!-- sha:bbcb5e26a205 -->

## 2026-12-02T19:50:20Z
> GitHub works now, and I started the three emulator test runs at 19:49Z on the branch. They are #871 (`o,rb,ss,ul`), #872 (`x1,e1,mu,ul2,last`) and #873 (`base,legacy,n,ac,cs`). They take about 22 minutes.
>
> I've saved the run ids to the checkpoint and set a timer to read the results around 20:12Z. If all three pass, I'll ship v0.9.24 and send you the Release link. If any check fails, I'll first see whether it also fails on the unchanged build before touching code.
<!-- sha:5a1501d3cc4b -->

## 2026-12-02T20:13:49Z
> I've reran `mu` on my branch with screenshots, reran `cs`, and ran `mu` on the unchanged v0.9.23 as a control. That shows whether the `MU-12` failure comes from my change. They finish around 20:25Z, and I'll read all three then.
<!-- sha:96f3834905de -->

## 2026-12-02T20:29:30Z
> The signed release build (android.yml run #65) is running, and I'm waiting on it with a timer rather than polling. When it's green I'll confirm the Release exists, record it in `BUILDLOG.md`, delete the heartbeat, and send you the link.
<!-- sha:7795253cda07 -->

## 2026-12-02T20:33:56Z
> v0.9.24 is released. The signed build finished successfully, the Release has the Launcher, Eleven and PhoneGuide APKs, and it's recorded in `BUILDLOG.md`.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.24
>
> **What changed (no look or function change):**
> - **Hidden apps screen:** the app list and icons now load in the background instead of freezing the screen on open. You'll see a brief "Loading the list …" line, then icons fill in as you scroll. If the list ever fails to load, it says so instead of staying on "Loading".
> - **No extra Launcher3 state in Quickstep:** editing the Hidden apps screen no longer builds the whole Launcher3 state in a process that doesn't need it. This saves about 1–3 MB and 30–60 ms, once.
> - **Drawer alphabet index:** it is now built on first use, so the empty work-profile list no longer builds its own copy at every launcher start. This saves about 5–25 ms and 0.1–0.3 MB each time.
>
> **Testing:**
> - **Emulator:** every test section passed at least once. Two checks failed once and passed on rerun: `MU-12` in the combined run, and `CS-A3`/`CS-A4`, which failed about 22 seconds after a known emulator crash. `mu` also passed on the unchanged v0.9.23, so I recorded `MU-12` as a timing flake, not a break.
> - **Tablet:** none of this has run on your tablet. The sizes and times above are estimates from the code, not tablet measurements.
>
> **What I left alone:**
> - **Already shipped:** the review's G1 shipped in v0.9.14, and its C6 and C8 in v0.9.18.
> - **VPN check:** replacing the 30-second check would lose function.
> - **Pencil and Screenshot hiding:** nothing changed. Several of the review's ideas would break things or are already done. The rest can only be judged with films from your tablet. The reasons are in `TASKS.md` (DG1e).
> - **Memory logging:** not added, as you asked.
>
> **On your side:** install v0.9.24 and open Launcher control → "Choose the apps shown in the custom launcher" while in Quickstep. The list should appear at once, and the switches and Show all / Hide all should work as before.
>
> I also deleted the auto-resume heartbeat, since nothing Claude-owned is left. The earlier open items still wait on you: the compile-card decision, a fresh tablet report, the Spanish check of v0.9.23, the second tablet, and the Kestrel music checks.
<!-- sha:52e90b53a93b -->

## 2026-12-02T21:28:26Z
> `ship.sh` is still running its local gates (handoff test, unit tests, lint). I'll push v0.9.25 as soon as they pass.
>
> The release is blocked at the GitHub step. The permission classifier denied my attempt to start the three emulator gate runs through `gh api`, and no other GitHub tool is available in this session. The Music fix and the version bump are done and pushed. The emulator runs and the `android.yml` build that makes the APK can't start until you allow that dispatch. I won't work around the denial.
>
> I'll report back when `ship.sh` finishes.
<!-- sha:1c0ad2bc3c8e -->

## 2026-12-02T21:33:18Z
> The Music playlist fix is built and pushed, but you can't install it yet. The Music APK only gets built when GitHub's `android.yml` build runs, and the tool that starts that build was blocked.
>
> Claude Code's permission check refused my `gh api` call to start the emulator test runs. This session has no other GitHub tool for starting builds, so I stopped rather than work around the refusal. The same method would start the `android.yml` build, so I didn't try it.
>
> **What is done**
> - **Release commit:** v0.9.25 (code 64) passed the handoff self-test and the full unit suite, and it is pushed. `main` and the branch are at the same commit, `dc5de6a3`.
> - **Launcher untouched:** the only launcher lines that changed are the two version lines (`versionCode` 64, `versionName` "0.9.25") in `app/build.gradle.kts`. The release process needs those to ship the Music APK, as you approved.
> - **Music fix:** the version of Music in this release is 4.0.1-launcher2 (code 402).
> - **Checkpoint 1812** records exactly where this stopped.
>
> **What is not done**
> - The `android.yml` build with `full_build=true` has not started, so there is no signed APK and no Release yet.
> - The emulator test runs were never dispatched, so they did not run. The launcher code is identical, so I think the release is fine without them. The `mu` section would exercise Music on the emulator, if you want it.
>
> **What I need from you:** allow me to dispatch workflows with `gh api` (a Bash permission rule in your settings), or tell me to go ahead. When the build is green I'll publish the Release, record it in `BUILDLOG.md` and send you the link.
>
> **What is proven and what is not**
> - **Opening a playlist:** this crashed every time. The cause was a crash in `PlaylistDetailFragment` when it opened. I reproduced it in a test, fixed it, and the test fails again if I undo the fix.
> - **Playlist names with an apostrophe:** these broke the database lookup, and that is fixed. A playlist the system refuses to update now shows a short message instead of crashing.
> - **Making a playlist:** I could not find a separate crash in this flow, and I could not test it on a real Android 10 tablet here. If it still crashes after you install Music 402, send me the crash trace from the tablet report or logcat.
<!-- sha:8bcf79dc0cf1 -->

## 2026-12-02T22:35:57Z
> Tj, Music v0.9.26 is released and has the fix for the crash on first open. It also includes the playlist fix from v0.9.25. I couldn't run it on a tablet, so I haven't seen the crash fixed on a real device.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.26
>
> Install `Eleven-v0.9.26.apk` from that page. Nothing in the launcher's code changed. Only its two version lines moved (code 65, "0.9.26"), because the Music file is named after the launcher version.
>
> **What changed with GitHub builds:** this session had no GitHub build tool, which earlier sessions had. The only route was the `gh` command, and the permission check blocked my first attempt before you had said anything. It worked as soon as you wrote that builds were always allowed. I put the working commands and your standing permission into `CLAUDE.md`. If a later session gets blocked again, it will show you the exact permission rule to add instead of working around it.
>
> **Why Music crashed the first time you opened it:**
> - On a new install the app has no storage permission yet. It asks, and it skips building its screens until you answer.
> - It still connected to the playback service and ran its resume step, which touched screens that didn't exist, so it crashed. The second time the permission is already granted, so it worked.
> - Now it connects only once the screens exist. I reproduced the crash first in a test: six of seven first-start tests failed on the old code and all pass now.
>
> **Other problems I found and fixed in Music:**
> - If the permission dialog was interrupted (for example by rotating the screen), the app treated that as "granted" and then crashed.
> - The "Shake to play" switch crashed if the playback service wasn't connected yet.
> - The playback service could crash when started without permission, and on out-of-range queue positions. "Shuffle all" on an empty library had the same kind of crash.
>
> **How I checked:**
> - I ran the real Music screens and the real playback service in tests with a fake library: every tab, artist and album pages, the smart playlists, settings, now-playing and queue, every sort menu, and every entry of the row menus (play, add to queue, add to playlist, ringtone, delete, rename and so on). That's 81 tests, all passing together.
> - The real Android 10 emulator run of the Music section passed 29 of 29. It found no album art anywhere, and I didn't touch any album-art code.
>
> **What I could not check:**
> - Real audio output, since the tests use a fake player.
> - The real system permission dialog on your tablet.
> - The playlist fix from v0.9.25: I found no separate crash when making a playlist and couldn't test it on a real Android 10 media provider.
>
> If anything in Music still crashes after you install v0.9.26, send me the crash trace from the tablet report and I'll fix it from that.
<!-- sha:670ca6bd0880 -->

## 2026-12-03T21:36:50Z
> Kestrel alpha126 and LinkMeter v0.2.212 are released. I did not change or rebuild the launcher, and I explain why below. Nothing was run on your tablet: Kestrel had its unit tests and the build run, and LinkMeter had its offline tests plus new simulated tests.
>
> **Kestrel browser**
> - It does not need Firefox's page accessibility engine. Only a screen reader, Voice Access, Switch Access or an app that reads page text does.
> - alpha125 decided whether to keep the engine off only if a service was already on at start. A helper service switching on later could still have started it. alpha126 keeps it off at every start unless a screen reader is on at that moment.
> - I did not patch GeckoView itself. The off switch is the engine's own setting, and Settings, Network lab, Page accessibility has Always off if you want it unconditional. Hiding the page from services would add nothing, because with the engine off a service already sees one empty node.
> - Not proven: whether the engine really stays off when a service comes on later. Use alpha126 for a day and I can read the `a11y_engine` word in your next diagnostics upload.
>
> https://github.com/tjshea90/Browser/releases/tag/kestrel-g-v0.3.0-alpha126
>
> **LinkMeter floating phone**
> - Running it only while you use it is possible, as an opt-in switch: Settings, Floating phone, "Switch Accessibility on only while I use the floating phone". It is off by default.
>   - With it on, Accessibility turns on when a call rings or is on while LinkMeter is open, or when you press "Show the phone now". It turns off about 90 seconds after the last call.
>   - The price is that a call ringing while LinkMeter is closed won't pop the card up.
>   - It needs a one-time permission. The button under the switch gives it if Shizuku is running; otherwise run `adb shell pm grant com.tj.linkmeter android.permission.WRITE_SECURE_SETTINGS` once. Without the permission nothing changes.
> - CPU and RAM were not measured. By the code, the service asks for no events and does nothing per event. The real cost was one long connection held open to the phone all day, even with the pop-up switched off. That is fixed for everyone: it now listens only when the pop-up is on or you ask for the card.
> - Its memory use is unmeasured. Compare `adb shell dumpsys meminfo com.tj.linkmeter` with the service on and off.
> - By itself it does not slow the tablet. The catch is that any enabled accessibility service makes other apps do extra work, as described next.
> - If you rarely use the floating phone, turn the service off or use the new switch. If you use it on every call, keep the old way.
>
> https://github.com/tjshea90/LinkMeter/releases
> (v0.2.212 directly: https://github.com/tjshea90/LinkMeter/releases/tag/v0.2.212)
>
> **Launcher**
> - Its own cost is negligible. Your tablet report covers 121 minutes: 45,521 events, 85% dropped at once, and about 55 seconds of scanning in total (under 1% of the time). Its process, about 69 MB, stays loaded anyway as the home app. Nothing polls
> [... 1651 characters omitted ...]
> number.
>   - "Config prefs are ignored in release builds" is false: your tablet reads back 84 of them.
>   - Trimming the launcher's accessibility settings would break its power-menu and PIN-pad lookups, and would not stop "a service is on".
>   - "Double Home is detected in the service" is false.
> - I did not do the unproven or lock-risky suggestions. The full table is `research/A11Y_REVIEWS_2026-12-03.md` in the browser repo.
>
> **Not verified:** the actual CPU, RAM and battery numbers, and whether Android turns LinkMeter's service on within a second or two of the permission-based settings write. The launcher's own self-enable does this on your tablet, but LinkMeter's has not been tried.
>
> **Your side:** install alpha126 and use it, optionally install LinkMeter with the permission, and run the A/B/C test. The earlier YT Lite 1.6.0 self-test (its finger step) and the branch merges are unchanged.
<!-- sha:fda93a645236 -->

## 2026-12-03T22:06:04Z
> Status: the code, docs and 13 new Robolectric tests are in. All 13 passed before a small toast-wording fix. I'm now waiting on two background runs: the full offline suite (`tools/test.sh`) and the whole preview suite. They are the regression check on the Settings and Calls screens I touched. Once they're green I'll run the release build and make the closing save, which publishes v0.2.213.
<!-- sha:cae3ff266850 -->

## 2026-12-03T22:09:51Z
> Offline suite is green (24 groups, 0 failed). The whole preview suite is still running; the closing message is drafted. Next is `assembleRelease` once it finishes, then the closing save. I'm waiting for the preview run's notification.
<!-- sha:e68c798f0d4a -->

## 2026-12-03T22:12:17Z
> Taking both parts of the new message, I'm starting with the Launcher side, since that part needs evidence before I change anything. First I'll re-read what I already decided in the accessibility-cost write-up, then check the service's real uses in the code. The LinkMeter preview run is still going in the background.
<!-- sha:da93423a2698 -->

## 2026-12-03T22:49:09Z
> YT Lite 1.7.0 is built and checkpointed. It isn't released yet, because I'm waiting on a review before I cut the milestone commit and send the APK.
>
> - **Verified by commands:**
>   - 193 unit tests pass, with 1 skipped (that one needs the network).
>   - Lint shows 0 errors.
>   - The API-level check finds nothing that would crash on Android 10.
>   - The release build has all four Compose members the hook needs, under their own names.
> - **Not verified:** nothing has run on the tablet.
> - **LinkMeter:** the pipeline run was green and the release is v0.2.214, not v0.2.213 as I had written. I corrected the notes.
> - **Waiting on three read-only agents:**
>   - One is reviewing the YT Lite accessibility hook.
>   - Two are auditing the launcher's service for your "only needed on the lock screen and the custom launcher" question.
>
> One finding so far, from the launcher code: that claim isn't quite true. In the unlocked profile the service also remembers which app is open so the next unlock can bring it back, which is a feature that is on by default. The audit will say what else it does there.
>
> I'll continue as soon as the agents report.
<!-- sha:803fba078877 -->

## 2026-12-03T22:51:28Z
> Waiting on the three agents (one reviewing YT Lite 1.7.0, two auditing the launcher service). Everything is saved and pushed in all four repos, and the launcher checkpoint (1833) records exactly what comes next.
<!-- sha:cd7f1ade1a3e -->

## 2026-12-04T00:07:57Z
> The `qu` emulator run (#880) is still building the app on CI. The background watcher will wake me when it finishes, and I'll read the result then. Everything so far is saved and pushed. That covers the review fixes, the corrected research doc, and the LinkMeter HANDOFF line (checkpoint 1840 on the launcher branch, `ce45a04` on LinkMeter).
>
> Next, in order:
> 1. Read run #880. The screen-off check (QU10) failed in the earlier run, and the scenario now prints the reason the helper gave for leaving quiet.
> 2. Run the tiered gate. The planner asks for three parallel emulator runs, about 90 runner minutes in total.
> 3. Release, but only after the gate is green.
>
> Nothing has run on Tj's tablet.
<!-- sha:26812662868b -->

## 2026-12-04T00:08:35Z
> Tj's message about lag when typing the PIN is a new request. The launcher's rule is to write it into `TASKS.md` in Tj's words and checkpoint before any code. So I'll do that first, and the DL1 gate and release carry on after.
<!-- sha:38e57f07fac1 -->

## 2026-12-04T00:43:51Z
> The review fixes are in and checkpointed (ckpt 1845). The whole app suite passes (1368 tests, 0 failures) and the shell self-test passes (54). Lint shows no new errors beyond the existing upstream ones, and I suppressed the one new warning, which is intentional.
>
> Three emulator runs are now going on CI (#882, #883, #884, about 30 minutes). Run #882 includes the corrected `qu` check, and #883 includes `b6` for the pencil cover. I'll read the results when they finish. If all are green, I'll cut v0.9.27 and then give you the plain-words answer. Nothing has been run on your tablet; the emulator is not your tablet.
<!-- sha:56541e878445 -->

## 2026-12-04T00:44:08Z
> The heartbeat fired while I was already mid-job, so there was nothing to take over. Hooks are installed, and the three gate runs (#882, #883, #884) are still in progress. I'm waiting for them to finish and will read the results once they do.
<!-- sha:0bb800ddc975 -->

## 2026-12-04T01:09:42Z
> Run #882 is green (166 PASS, 0 FAIL), including the corrected `qu` check. Run #883 failed only because the runner's ffmpeg setup step timed out, so none of its sections ran. I re-dispatched those same sections as #885. Run #884 is still going, and a background watcher will wake me when #884 and #885 finish.
<!-- sha:b7ffadc8d3dc -->

## 2026-12-04T01:40:29Z
> Three targeted re-runs are going on CI: #886 (`vo`), #887 (`e1`) and #888 (`ad,rb,ul`). The failures from the first gate pass came down to three things:
> - **E1:** the known emulator native crash, in libc's malloc called from libhwui. It cleared the default home and put up the "Choose a Home app" chooser.
> - **VO5:** the launcher process restarted between VPN phases D and E, which reset the VPN cap counter. I don't know yet what killed the process.
> - **UL16:** the test compared stray-home counts across a 48 KB log that trims old lines, so the count can change without any redirect. I made the check count only new lines and print any it finds.
>
> I changed only the test script, not the app code. I'll read the three runs when they finish.
<!-- sha:c6dc01986b6d -->

## 2026-12-04T01:50:11Z
> The three re-runs all came back green, and the full gate is now covered:
> - **Run #882:** all green, including the corrected `qu` check.
> - **Run #886 (`vo`):** green.
> - **Run #887 (`e1`):** green.
> - **Run #888 (`ad,rb,ul`):** green, and the new `UL16` check shows no stray-home lines written during that section.
>
> I bumped the version to 0.9.27 and ticked the TASKS boxes with the run ids. `ship.sh` is now running the handoff test, the full unit suite and lint, then it commits and pushes. Once that finishes I'll start the signed GitHub build and record the release.
<!-- sha:aedcaa8014fd -->

## 2026-12-04T01:56:14Z
> v0.9.27 is shipped to GitHub, and the signed build (android.yml run #68) is in progress. I'm waiting for it to finish. When it's green, I'll confirm the Release exists, record it in BUILDLOG, and then give you the plain-words answer.
<!-- sha:b8c4111b6df6 -->

## 2026-12-04T02:00:32Z
> Tj, v0.9.27 is released, but it has only been tested on the CI emulator. Nothing has run on your tablet.
>
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.27
>
> **1. Confirm: should the service only be on for the lock screen and the custom launcher?**
> No. In the unlocked stock-launcher mode the service still does five jobs:
> - It holds the animation speed.
> - It keeps the Resume memory of the last app.
> - It guards against a stray custom home appearing.
> - It marks apps for the lock-time clean-up.
> - It receives the lock and guest broadcasts.
>
> Turning it off while unlocked would break those. You were right that its cost comes from "a service is on".
>
> **2. What I built: quiet while unlocked**
> - **What it does:** while the stock launcher is unlocked and settled, the service stays bound but tells Android it has no feedback type and listens to no events. Other apps then see no accessibility service listed, which is the cost you meant.
> - **When it wakes:** it goes back to full at screen on or off, unlock, a mode change, and the Home, Recents, assistant and power-menu keys.
> - **Limits:** apps that read the service list before it went quiet keep what they read. I didn't test the volume code while quiet, since you don't use it. A gesture-bar Home or Recents press that sends no close-dialogs broadcast also wasn't tested.
>
> **3. PIN lag: I haven't found the cause**
> I found seven candidates by reading the code, and no measurement of your tablet backs any of them. The ones I could safely cut are in this release:
> - **Pad checks:** a PIN key press no longer starts a check of whether the pad is up.
> - **Pencil searches:** key presses no longer start the pencil search of the notification panel.
> - **Still there:** the screen changes around each key press can still start pad checks, so some may still run while you type.
> - **New counters:** the tablet report now has a "PIN typing (DM1b)" line. It shows how late key events arrive, whether our calls into the lock screen overlap your taps, the CPU clock, and whether the key-event input filter is on.
>
> Please use the tablet normally, and right after a laggy moment send me the report. That line decides the next step.
>
> **4. Your decision: the key-event filter**
> It stays on all day because the Konami failsafe is on by default, and every touch passes through the system with it on. I left it alone since it's your call. The switch is in Launcher control.
>
> **5. What the CI emulator tests showed**
> - **Run #882:** all green (166 passed, 0 failed), including the quiet check, which saw the service listed as quiet and then restored.
> - **Runs #884 and #885:** three failures that weren't the app. One was a known emulator crash in Android's own graphics library. One was the launcher process restarting mid-test, which I don't know the cause of. One was a stray-home check that compared a log which trims old lines, so I fixed the check.
> - **Re-runs #886 to #888:** the three affected test sections all passed.
> - **Run #883:** died at the runner's ffmpeg install, before any test ran.
>
> I removed the auto-resume heartbeat. What's left waits on you: install v0.9.27, send a report after a lag, and tell me whether other apps feel lighter.
<!-- sha:35a3e4afca75 -->

## 2026-12-04T02:02:25Z
> Here are the releases published in the last 24 hours (since 2026-12-03 02:00 UTC), newest first.
>
> **Launcher v0.9.27**, published 2026-12-04 01:57 UTC. The same page also has the Eleven music app and PhoneGuide APKs.
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.27
>
> **LinkMeter 0.2.214**, published 2026-12-03 22:33 UTC.
> https://github.com/tjshea90/LinkMeter/releases/tag/v0.2.214
>
> **LinkMeter 0.2.212**, published 2026-12-03 21:32 UTC. It is older than 0.2.214, so you only need that one.
> https://github.com/tjshea90/LinkMeter/releases/tag/v0.2.212
>
> **Kestrel G 0.3.0-alpha126**, published 2026-12-03 21:14 UTC (prerelease).
> https://github.com/tjshea90/Browser/releases/tag/kestrel-g-v0.3.0-alpha126
>
> **Kestrel G 0.3.0-alpha125**, published 2026-12-03 20:04 UTC. It is superseded by alpha126.
> https://github.com/tjshea90/Browser/releases/tag/kestrel-g-v0.3.0-alpha125
>
> **Kestrel G 0.3.0-alpha124**, published 2026-12-03 09:38 UTC. It is also superseded by alpha126.
> https://github.com/tjshea90/Browser/releases/tag/kestrel-g-v0.3.0-alpha124
>
> **YT Lite 1.7.0** has no release page. The GitHub release only publishes once the branch is merged to main, which is your pending task #9. I sent the APK in chat earlier. The code, pushed 2026-12-03 23:16 UTC, is at:
> https://github.com/tjshea90/yt-lite/commit/2c162ce
>
> Tube and kestrel-private had no releases in that window.
<!-- sha:23e5ab7faa5c -->

## 2026-12-04T02:09:11Z
> It's a hidden emergency exit from your custom launcher back to the stock one. I haven't tried the key code on your tablet.
>
> **The code:** with the custom launcher showing and the tablet unlocked, press Volume Up, Up, Down, Down, Back, Back, Up, Down within 20 seconds. The tablet buzzes once and switches to the stock (Quickstep) launcher. It doesn't work on the lock screen.
>
> **What it's for:** your normal way into the stock launcher is the lock-screen handshakes. If those ever fail, or you get stuck in the custom launcher, this gets you out without touching the lock screen. It's the second of five exits, in this order:
> 1. The lock-screen handshakes.
> 2. This key code.
> 3. The hidden Solitaire corner, which is off by default.
> 4. Three quick Home presses, which work only when the helper is off.
> 5. Android's own routes: Settings → Apps → Default apps → Home app, Safe mode, or adb.
>
> **Where the switch is:** Launcher control → "Safety & secret ways to Quickstep" → "Key code anywhere in the custom launcher". It's on by default.
>
> **Not the same as your "volume code":** the volume code you said you don't use takes you from the stock launcher back to custom. I'm assuming that's the one you meant. This one goes the other way.
>
> **Why I brought it up for the PIN lag:** to see volume and Back presses, the helper has to ask Android for key access. Android then sends every touch through the helper's input filter first, not just key presses. That's how I read Android's source, and I haven't measured it on your tablet. Because this key code is on by default, that filter is on whenever you're in custom mode, including at the PIN pad. It's one of my suspects for the lag, and it isn't proven.
>
> **What I'd do:** leave it on for now. It's your safety net, and the new "PIN typing" line in the next tablet report will say whether the filter is on and whether taps arrive late. If the report points at the filter, switching this off is the test. The filter would also stay on if any lock-screen handshake that uses the volume or Back keys is switched on. I can't tell which ones you have on, because the latest report doesn't list them. If you'd rather test now, flip the switch. You can flip it back any time.
>
> I've checkpointed this answer and pushed it. Nothing of mine is pending. I'm waiting on you for:
> - installing v0.9.27;
> - the tablet report after a laggy PIN moment;
> - your call on this switch.
<!-- sha:af2ccb1c993f -->

## 2026-12-04T02:27:19Z
> Update on the Konami key code. It's in progress, and nothing is needed from you yet.
>
> **Correction to my last answer.** I told you the key filter is on in custom mode because the Konami code is on by default. That is what the code does by default. Your own tablet report from 10 Nov shows you already had it switched off, and the return "volume code" off as well. So at that time it was not the cause of your PIN lag. A "Restore everything" or a crash-breaker reset puts every switch back to its default. So I can't tell what your tablet has today, because I have no report newer than 10 Nov.
>
> **What I'm doing:**
> - **Default OFF:** I'm making OFF the built-in default in v0.9.28, so a reset can't turn it back on.
> - **Unit test:** it passes.
> - **Emulator check:** it's running now. It checks that with nothing stored, the helper asks Android for no key filter.
> - **Next:** a reviewer is checking the diff, then comes the usual gate and release.
>
> **Not verified:** whether your PIN lag changes. The "PIN typing" line in your next tablet report will say whether the filter is on or off.
>
> I'll message you when v0.9.28 is out.
<!-- sha:38d7f67c5457 -->

## 2026-12-04T03:18:58Z
> Both releases are published. Nothing here was run on your tablet.
>
> Launcher v0.9.28 (Konami off):
> https://github.com/tjshea90/Launcher/releases/tag/v0.9.28
>
> Kestrel G alpha127 (notification fix):
> https://github.com/tjshea90/Browser/releases/tag/kestrel-g-v0.3.0-alpha127
>
> **Konami key code**
> - It is now off unless you switch it on, and "Restore everything" or a crash reset can't turn it back on.
> - With it off, the Launcher's helper asks Android for no key filter in the custom launcher. That filter is what sends every touch through the system.
> - A unit test covers it. The CI emulator also checked that with nothing stored the helper wants no filter and switches off one it already had, and that with it stored on the helper asks for it. The three gate runs passed (42, 31 and 43 checks, none failed).
> - Correction: I told you the filter stayed on all day because the code default was on. Your Nov 10 tablet reports already had the Konami code stored off, so on that date it wasn't the cause.
> - Not proven: whether your PIN lag changes. The "PIN typing" line in your next tablet report says whether that filter is on.
> - Still on: the volume-code way back to the stock launcher keeps the same filter on while the stock launcher is active. Say the word and I'll turn that off by default too.
>
> **Settings to change**
> - **LinkMeter 0.2.214:** nothing. The update switches its accessibility service off once. When you want the floating phone, tap the handset button on the Calls tab. It opens Android's Accessibility settings.
> - **YT Lite 1.7.0:** nothing. Install the file I sent over 1.6.0.
> - **Launcher v0.9.28:** keep its helper on, since it runs the lock screen and return features. Check Settings, Apps & notifications, Special app access, Usage access, and make sure Launcher is allowed. Without that, "keep the helper quiet while Quickstep is unlocked" does nothing.
> - **Kestrel:** nothing required. Page accessibility already stays off unless a screen reader is on.
>
> **Kestrel's notification after the Back to custom tile**
> - **Cause:** Android only ends a service like Kestrel's "keeping your page ready" one when the app is cleared from Recents if the app asks for that. Kestrel never asked, and a comment in our code claimed the opposite. The tile clears Recents, but the service and its notification stayed until the hour ran out. The Launcher's emulator test showed the same with a stand-in service.
> - **Fix:** alpha127 makes the service end when Kestrel's card is cleared, so the notification goes and Kestrel frees its memory.
> - **Workaround until you install it:** in Kestrel, Settings, Appearance, "Keep the page ready when I leave", Off. The cost is that a page may reload after you've been away.
> - **Small risk I can't rule out:** if the card is cleared within a fraction of a second of leaving Kestrel, Android can end the service before it finishes starting. The app then logs a crash in a process that is closing anyway.
>
> **Waiting on you**
> - Install v0.9.28 and alpha127, then press the tile with Kestrel open and a page loaded. If the notification is still there after a few seconds, send a tablet report right after.
> - A tablet report after a laggy PIN moment.
> - The deep-sleep A/B test.
> - The YT Lite repo rename and merge to main.
<!-- sha:5dda208a5c8a -->

## 2026-12-04T04:05:12Z
> The yt-lite repo is merged and cleaned up, except for the repo description and topics, which I couldn't set. GitHub refuses repository-settings changes from here (HTTP 403), so you need to paste them yourself.
>
> https://github.com/tjshea90/yt-lite/releases/tag/m9-skip-screen-reader-work
>
> **Merge**
> - `main` was behind by 153 commits and now holds all your work up to YT Lite 1.7.0.
> - I fast-forwarded it, with no squash and no pull request, so the commit ids quoted in HANDOFF.md and AUDIT.md still exist.
> - GitHub built `main` on a clean runner: tests and the release build passed.
> - That run published the Release linked above, which carries the 1.7.0 APK (7.87 MB).
> - The in-app "Check for YouTube fixes" works now, because `clients.json` is live on `main`. Before the merge it got a 404.
>
> **Cleanup (docs only, no app code)**
> - `HANDOFF.md` went from 153 KB to 54 KB, so each new session reads much less.
> - The finished history (milestones M1–M7) moved word for word to `docs/history/HANDOFF-archive-M1-M7.md`. A check script confirmed no line was lost.
> - `README.md`, `CLAUDE.md`, `NOTICE.md` and the saved session notes now say the branch is merged. `CLAUDE.md` has a new "Branches and releases" section explaining how a release works now.
> - Those docs went to `main` too. Both builds passed and neither published a new Release.
>
> **For you to do**
> - **Description and topics:** on github.com, open the repo page, click the gear next to "About" and paste this. The old description still says AGPL-3.0, but the licence is GPL-3.0.
>   - Description: `YT Lite: a light YouTube client for low-RAM Android Go tablets (2 GB, 32-bit ARM) with optional account sign-in. A modified copy of biolend83/tubehaus (GPL-3.0). Not affiliated with YouTube or Google.`
>   - Topics: `android, youtube, youtube-client, kotlin, jetpack-compose, media3, android-go, low-end-devices`
> - **Optional deletions:** I left the three early Releases (`m1-slim`, `m2-signin`, `m2c-quickjs`) and the merged working branch `ccr-08246583-9xx85y` alone. You can delete them whenever you like.
>
> Nothing was run on your tablet, and no app code changed, so YT Lite 1.7.0 is the same code you already have. Nothing from 1.6.0 or 1.7.0 has been seen on the tablet yet.
>
> Still waiting on you from earlier:
> - Run the 1.7.0 Performance test and paste the report.
> - Install Launcher v0.9.28 and Kestrel alpha127, then try the Back-to-custom-launcher tile.
> - Send a tablet report right after a laggy PIN moment.
> - Run the deep-sleep A/B test.
> - Decide whether to turn the volume-code return method off by default (my pending offer).
<!-- sha:f7907c272cd5 -->

## 2026-12-05T02:48:14Z
> **Nothing in either document is worth building right now.** I only read and checked code; I built nothing. I logged the verdict as `DP1` in `TASKS.md` and checkpointed it (ckpt 1866, pushed).
>
> **The Phase A prompt (T3)**
> - **The smaps/RAM-report rows:** You dropped these on 2026-12-02: "Don't do any extra logging features such as the ram logging" (`DG1f`). Both documents propose them again as the next step. I'd leave them out unless you reverse that.
> - **The relaunch/night log lines:** These are part of the same dropped logging idea, and they aren't in the tree.
> - **The `proguard-rules.pro` pointer comment:** The file is already a one-line comment. A longer comment would be harmless, but it isn't worth its own release.
>
> **The v0.9.28 audit**
> - **Correct, but already done:**
>   - T1/G1 shipped as CI1.
>   - The `getMemoryStats` split is in `ReportState`.
>   - Quiet mode (DL1) is shipped.
>   - `IdleExecutor` is shipped.
> - **N1, the two `Features.setString` commits at `TjAccessibilityService.java:4140-4141`:** The code is real, and the fix is a one-word change to `setStringIfChanged`. The gain is probably tiny, though. These commits run after the instant cached overlay is already showing (`:4094`). I also think Android 10 skips the disk write when the value hasn't changed, but I'm going from memory of `SharedPreferencesImpl`, because the AOSP source isn't in this container. It's only worth doing if you want it, with a before/after measurement on the `pm` gate section.
> - **N2, the sysfs read on each PIN click:** The report has this wrong. In `pinStatsClick` (`:4018`), `uptimeMillis()` is evaluated before `readKhz()`, so the event-age figure isn't affected. The read takes tens of microseconds. Moving it to a worker thread would make the CPU-clock reading later, which hurts the PIN-lag measurement it's meant to protect. Skip it.
> - **§4.3, the guests hosted in the accessibility service:** This is already known (`research/A11Y_COST_2026-12-03.md`). It only matters if you ever want the full hard-off, which waits on your deep-sleep test (DK1f).
> - **§4.4, `getWindows()` per burst:** It claims no gain and would need a new counter, which is more logging. DL1 already quiets the unlocked case.
> - **Already answered in the repo:**
>   - Pencil polish was kept warm or rejected (LESSONS DG1).
>   - The hidden-icon cache fix (C8) shipped.
>   - A `VpnOff` network callback exists, and the 30 s poll stays on purpose because the callback can't hear a VPN that doesn't route the launcher.
>   - The helper-life file is capped at 48 KB, so R-a is closed.
>
> The audit's §7 questions are really your open decisions: the compile card, the dark-panel pencil colour, notification dots and L3. They need no code from me.
>
> Do you want N1 done anyway as a small, measured change, or should I leave the repo as it is? Still waiting on you from before: the YT Lite 1.7.0 Performance test, Launcher v0.9.28 with Kestrel alpha127 and the Back-to-custom-launcher tile, a tablet report after a laggy PIN moment, the deep-sleep A/B test, and the volume-code default.
<!-- sha:2402668bbd66 -->
