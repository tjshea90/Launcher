# CHECKPOINT 1818 — read me first, then TASKS.md

**Written:** 2026-12-02T22:09:27Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `4995efc3` (this checkpoint is the commit after it)

## Just done
DJ1b: found+fixed by tests (negative controls done): Settings shake switch NPE with no service, Settings permissions[0] AIOOBE on interrupted request, HomeActivity empty grantResults treated as granted; SettingsTest 4 + FirstLaunchTest 8 green; uiTest suite now: FirstLaunch 8, AppTour 9, ServiceTour 4, AppActions 5, RowMenu 4, Settings 4 (+PlaylistFlow 11); run them: bash /tmp/claude-0/-home-user-Launcher/a8e762f9-8e19-5d03-9d34-eff3235514e0/scratchpad/runui.sh '*SomeTest' (offline jars in scratchpad/rbl; if scratchpad is gone: recipe in eleven/CHANGES.md section 6). android.yml run #66 id 46977150593 v0.9.25 RELEASED+recorded; mu emulator run 46977181433: 28 PASS 1 FAIL MU-12 = the known drawer flake (LESSONS DG1h), nothing Music.

## Do this next
NEXT (in this order): (1) NowPlaying+Queue test with the REAL service connected: ShadowApplication.setComponentNameAndServiceForBindService + setBindServiceCallsOnServiceConnectedDirectly(true) with the binder from Robolectric.buildService(MusicPlaybackService); open a queue; show Panel.MusicPlayer/Queue; click R.id.action_button_next/previous/shuffle/repeat, playPauseProgressButton; queue popup entries. (2) default-suite JVM guard ServiceGuardTest (service no-binder-without-permission, open/removeTracks/setQueuePosition guards, SettingsActivity null mService, HomeActivity empty grantResults) with negative control. (3) eleven/CHANGES.md section 7 + TASKS DJ1b/DJ1c ticks. (4) versions: eleven/build.gradle.kts versionCode 403 + versionName 4.0.1-launcher3, ELEVEN manifest untouched; app/build.gradle.kts versionCode 65 versionName 0.9.26 ONLY (launcher code identical). (5) bash tools/gradle.sh :eleven:testDebugUnitTest :eleven:lintDebug :eleven:assembleDebug + the whole uiTest suite (-PelevenUi=true) once. (6) gate: gh api dispatch emulator.yml sections mu (check MU-12 flake), ship.sh, android.yml full_build=true via gh api POST repos/tjshea90/launcher/actions/workflows/android.yml/dispatches -f ref=ccr-234acee5-pbd8kp -f inputs[full_build]=true, record-release.sh, tell Tj

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  27156601 ckpt 1817: DJ1b: AppActionsTest (5) + RowMenuTest (4, every popup entry chosen on artis
  fbccf158 ckpt 1816: DJ1b: AppTourTest (9: tabs, artist/album detail, 3 smart playlists, settings
  2f08918e ckpt 1815: DJ1a FIXED + PROVEN: eleven/ BaseActivity (mUiReady/mStarted/attachToPlaybac
  235cdc92 ckpt 1814: DJ1a: first-launch crash REPRODUCED (FirstLaunchTest, 6/7 red on old code: N
  fad56b84 ckpt 1813: DI1/DJ1 written in TASKS (Tj: builds were always allowed; music first-launch
  df4f4d00 ckpt 1812: DH1e: ship.sh v0.9.25 (code 64) green + pushed, main == branch tip dc5de6a3;
  dc5de6a3 ckpt 1811: gated v0.9.25 (code 64) and pushed it: the handoff self-test, the full unit 
  80a2e58e ckpt 1810: DH1e: v0.9.25 version lines written (app/build.gradle.kts 63->64, 0.9.24->0.
  0b386451 ckpt 1809: DH1e: Tj said YES to releasing v0.9.25 (Music 402)
  9e06fc9e ckpt 1808: DH1 DONE in code: music app playlist crash fixed + hardened in eleven/ only 
```

(2 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
