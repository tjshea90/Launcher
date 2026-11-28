# DB1 answer to Tj (draft, 2026-11-28; fill the two placeholders after the release, then send; OUTBOX.md keeps the sent text)

Tj, the Back to custom tidy-up is built: **v0.9.21** (link below).

**What was wrong.** When you leave Kestrel it starts its "keep your page ready" service (that was the notification you saw). The old Back to custom only closed apps that were opened from the stock launcher, and it looked once, a moment BEFORE Kestrel started that service, so the hold stayed. I reproduced exactly that on the test emulator before changing anything.

**What it does now** (tile and drawer icon only; double Home, keys and shake are unchanged). It closes every app that has a card in Recents, a notification, or a running process, then looks again about 1 s and 2.5 s later and closes what leaving the apps started. It keeps this launcher, the stock launcher, your keyboard, LinkMeter, Android's own apps, and anything Android has bound for you (accessibility service, notification listener, live wallpaper). A switch in Launcher control, "Tidy up on Back to custom (tile and icon)", is on by default. The lock log gets one "TIDY" line per return: how many apps it saw, what it closed, what it left.

**What it costs you.** Closed apps end whatever they were doing: downloads stop, an app's own alarms are cancelled, a VPN app is closed like any other, music stops. Android also marks them "stopped", so they send no notification until you open them again. That is the "no notifications at all" you asked for.

**Needs the adb helper.** Ending a foreground service like Kestrel's hold is only possible with the helper (force stop). Start the helper again once after updating: the old helper does not know the new process list; if it is old, the tidy still works from the Recents cards and notifications and the TIDY line says "start it again". Without any helper the return clears every Recents card (swiping them), which ends services that stop with their task, but NOT a plain foreground service.

**Kestrel side, one line.** I measured that Android does not end a foreground service when its card is swiped unless the manifest says `android:stopWithTask="true"`. Kestrel's `KeepReadyService` (geckoapp/src/main/AndroidManifest.xml in the browser repo) does not say it, and its comment assumes the opposite. With that one attribute even a helper-free return ends the hold. I cannot change that repo from here.

**PROVEN on the CI emulator** (a test app that behaves like Kestrel; run ids in TASKS DB1c): the old return leaves the hold, notification and process (your picture); with the new switch ON and the helper, the notification, the process and the Recents card are gone and the TIDY and second-look lines are logged; double Home does not tidy; without the helper the card goes, a service with stopWithTask ends, a plain foreground service stays (Android's rule). Unit tests 27 + 35 and lint pass. The emulator gate was NOT one clean run: every section passed on this code at least once (the lock-screen sections alone and in a second chain), but long chains had flaky reds that moved around between runs (a native emulator crash, two emulator stalls, lock-screen checks that missed the accessibility service reconnecting). Nothing red was in code this change touched. I made the lock-screen test wait for the service instead of guessing; the run ids are in TASKS DB1c.

**ONLY REASONED, not seen on your tablet:** that Kestrel really behaves like the test app; that the tablet's `ps` answers the new process list; which apps exactly get closed on your tablet; the real time the background work takes after the return (the return itself never waits for it).

**Two questions for you.**
1. Do you want a helper-free way to end such a service (the launcher would open Android's App info > Force stop for it and tap through; visible, a second or two per app, not built)? I recommend deciding after you see the tablet report below.
2. After updating and starting the helper again, press the tile and the drawer icon once with Kestrel open and a tab loaded, then send me the tablet report: the TIDY lines say what was seen and closed.

Release link:

https://github.com/tjshea90/Launcher/releases/tag/v0.9.21
