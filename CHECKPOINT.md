# CHECKPOINT 1807 — read me first, then TASKS.md

**Written:** 2026-12-02T21:04:51Z · **tests:** all 12 fast checks green (gradle suite: see ship.sh)
**Branch:** `ccr-234acee5-pbd8kp` · **builds on:** `7ec4b34c` (this checkpoint is the commit after it)

## Just done
DH1: 6 Robolectric playlist tests green (open empty / with songs / tab+bind / save dialog / typing); fix #1 in PlaylistDetailFragment proven by negative control; Android 10 MediaProvider read: playlist insert + member insert need storage perm only (app has it)

## Do this next
DH1 NEXT (eleven/ only, NO launcher files): (1) harden dialogs: BasePlaylistDialog.onCreateDialog NPE if mDefaultName null (RenamePlaylist of a missing playlist, CreateNewPlaylist null cursor) -> use "" and dismissAllowingStateLoss; (2) MusicUtils.createPlaylist/addToPlaylist/clearPlaylist/removeFromPlaylist + RenamePlaylist.onSaveClick: catch RuntimeException, Toast new string playlist_error (values/strings.xml only), skip addToPlaylist when createPlaylist returned -1; (3) add a Robolectric test per hardening (provider throws SecurityException / returns null) in PlaylistFlowTest; (4) bump eleven versionCode 401->402 + versionName in eleven/build.gradle.kts, CHANGES.md section 6; (5) decide Robolectric deps: run offline with JAVA_TOOL_OPTIONS += -Drobolectric.offline=true -Drobolectric.dependency.dir=/tmp/claude-0/-home-user-Launcher/a8e762f9-8e19-5d03-9d34-eff3235514e0/scratchpad/rbl (jars android-all-instrumented-10-robolectric-5803371-i7 + 15-robolectric-12650502-i7 there; re-curl from repo.maven.apache.org if gone); Maven Central 429s Robolectric's own downloader; (6) full: bash tools/gradle.sh :eleven:testDebugUnitTest :eleven:lintDebug; (7) tell Tj; ship only if he wants (ship.sh gates the launcher too).

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session" — do that one first, or autosave stays off all session.)*

## Uncommitted right now
     M CHECKPOINT.md

## Last ten checkpoints
```
  f5e940cc ckpt 1806: DH1b: PlaylistDetailFragment fixed (views first, loader last), 6 Robolectric
  a94c697a ckpt 1805: DH1a: crash REPRODUCED in Robolectric (NPE PlaylistDetailFragment.onCreateLo
  ce633215 ckpt 1804: DH1a root cause 1 found+written: PlaylistDetailFragment.initLoader before se
  54e7a0f6 ckpt 1803: DH1 written: Tj's music-app playlist crash (eleven/ only, launcher untouched
  9dfad91b ckpt 1802: DG1 SHIPPED: Release v0.9.24 (code 63) android.yml run #65 green, recorded i
  7fe4c72f ckpt 1801: DG1: ship.sh v0.9.24 (code 63) pushed d822fdb7 = main; android.yml full_buil
  d822fdb7 ckpt 1800: gated v0.9.24 (code 63) and pushed it: the handoff self-test, the full unit 
  09628a02 ckpt 1799: DG1h: gate green after reruns (874 mu, 875 cs, 876 control mu); LESSONS DG1 
  9aed88aa ckpt 1798: DG1h gate read 20:12Z: 871 (o,rb,ss,ul) GREEN; 873 (base,legacy,n,ac,cs) 95 
  c331b324 ckpt 1797: DG1h: gate dispatched 19:49Z on ccr-94fbfcd6-hapgan (head 0d9baf82): runs 87
```

(1 automatic checkpoint(s) since the last deliberate one — the
session was still mid-step. `git diff` against it shows what changed.)
