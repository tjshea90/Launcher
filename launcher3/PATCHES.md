# Deviations from AOSP Launcher3 android-10.0.0_r47 (Go flavor, no Quickstep)

Upstream: `bash tools/fetch_launcher3.sh /tmp/x` then diff `/tmp/x/Launcher3/<dir>` against `launcher3/<dir>`. Keep this list current; every patch is also a git commit.
Imported dirs: `src`, `src_ui_overrides`, `go` (minus `go/quickstep`), `res`, `protos`, `proto_overrides`, `iconloaderlib`, `src_plugins`, `plugin_core_src` (= SystemUI `plugin_core/src`, 8 files, replaces the unpublished `plugin_core.jar`).

## Manifest (`app/src/main/AndroidManifest.xml`, merged from upstream AndroidManifest-common.xml + AndroidManifest.xml + go/AndroidManifest.xml)
- Removed the `<permission>` declaration of `com.android.launcher.permission.INSTALL_SHORTCUT` (the stock launcher already declares it; a second declaration blocks install).
- Removed `RECEIVE_BOOT_COMPLETED` (safety rule: nothing runs at boot) and the backup agent (`allowBackup=false`).
- All provider authorities/permissions use `${packageName}` = `com.tj.launcher`, so they cannot collide with the stock `com.android.launcher3`.
- applicationId `com.tj.launcher`, resource namespace stays `com.android.launcher3` (the code imports `com.android.launcher3.R`).
- `launcher3/iconloaderlib/src_full_lib` is not compiled (unused by the app; needs hidden UserHandle.getIdentifier).

## Source patches (Launcher.java and resources)
- `Launcher.java`: `onResume`/`onPause` call `TjHooks` (foreground tracking);
  `onNewIntent`'s `alreadyOnHome` is also true when the router passes `EXTRA_HOME_WHILE_ON_HOME` (the invisible router answers Home, so Launcher has already lost focus).
- Manifest: `Launcher` no longer has the HOME category — `com.tj.launcher.RouterActivity` is the only HOME activity (fails open to the stock launcher).
- `res/values/strings.xml`: `app_name` Launcher3 -> Launcher.
- `go/res/xml/device_profiles.xml`: single grid `5_by_8` = 5 columns x 8 rows (measured from Tj's stock-launcher photos, 170 dpi; row pitch 113 px), icon 60dp, text 14sp (AOSP Go values; measured against the stock photo: stock tile 55 px); `numHotseatIcons` stays 5 but the dock is never shown (see No dock below); default layout `res/xml/default_workspace_5x8.xml`. (Corrected 2026-12-11, DR1: this line said 7 rows + a 5-icon dock.)
- `config/BaseFlags.java`: `QSB_ON_FIRST_SCREEN = false` (stock has no home search bar).
- `res/values/styles.xml`: `allAppsScrimColor` #EAFFFFFF -> #80FFFFFF (stock drawer measured from Tj's photos: 50% white over the wallpaper, least-squares fit, residual 8).
- No dock (Tj, 2026-11-02): `com.tj.launcher.TjLook.NO_DOCK`; `DeviceProfile` sets `hotseatBarSizePx = 0`; `Hotseat.setInsets` hides the view; `ScrimView.updateDragHandleVisibility` no longer shows the "^" caret when accessibility is on; grid is now 5 columns x 8 rows (`go/res/xml/device_profiles.xml`, `res/xml/default_workspace_5x8.xml` without hotseat entries).
- (removed 2026-11-04, N3a: the `Launcher.dispatchTouchEvent` override / two-finger twist gesture is gone; Launcher3 touch handling is stock again. Quickstep is reachable only by an unlock handshake.)
- Hidden apps (Tj, 2026-11-02): `AppFilter.shouldShowApp` -> `com.tj.launcher.HiddenApps.isShown`; `SessionCommitReceiver.queueAppIconAddition` and `AllAppsList.addPromiseApp` skip not-allowed packages; `PackageUpdatedTask` OP_REMOVE forgets the package (reinstall = new = hidden until allowed).
- `BaseDraggingActivity.startActivitySafely`: `RecentsPolicy.apply` adds FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS to every launch except the target app (Solitaire), so Recents shows only Solitaire.
- `WallpaperOffsetInterpolator.setOffsetSafely`: calls `TjHooks.onWallpaperOffset` (W3b: the wallpaper patch over the power-menu area needs the current wallpaper x offset).
- `Launcher.onCreate`: `TjHooks.watchState(mStateManager)` (D0: the power-menu wallpaper patch is shown only while the home screen is in the NORMAL state, not during All Apps / transitions, not over other apps).
- `Launcher.dispatchTouchEvent` (AD4, 2026-11-06): calls `TjHooks.onTouch` first, then `super`. A passive observer (never consumes or alters an event) for the hidden page-flick entrance to Quickstep (`SecretEntrances.Flick`); it replaces nothing of the N3a removal: no two-finger gesture, only a count of alternating single-finger swipes that start on the settled home screen, switchable in Launcher control.
- `views/OptionsPopupView.startWallpaperPicker` (AO1b, since v0.7.8): the Wallpapers entry starts OUR copy of the AOSP picker by its explicit component, `com.android.wallpaperpicker.WallpaperPickerActivity` (module `wallpaperpicker/`, without the "My photos" tile); never a chooser or another app. The old `intent.setPackage(wallpaper_picker_package)` is replaced.
- `views/OptionsPopupView.showDefaultOptions` (AE7, 2026-11-06): the long-press menu on the home screen (and the menu key) offers ONLY the Wallpapers entry; the stock Widgets and Home settings entries are no longer added (Tj: "it should show wallpapers only"). `onWidgetsClicked` / `startSettings` stay for ScrimView's accessibility actions.

## Later patches (inventory added 2026-12-11, DR1 / second review F8: these files carried Tj hooks but were not listed above)
Found with `grep -rln 'com\.tj\.launcher\|\bTj\b' launcher3/src launcher3/go launcher3/iconloaderlib/src`; re-run it after any upstream merge.
- `model/LoaderTask.java` (CV1, one launcher for both worlds): the first step of every load is `HomeProfile.onLoadStart` (the layout database of the wanted profile, custom or unlocked, on the model thread); `markAppsBound` after `bindAllApps` (CW1 A1, the profile switch may call the load ready there); pinned deep shortcuts are not unpinned once the unlocked layout exists (`HomeProfile.sharedShortcutPins`, both profiles share them); a shortcut to the Settings look-alike keeps its target while its alias is switched off (`SettingsSpoof.isLookAlikeComponent`, BN1).
- `LauncherModel.java` (CW1 A1): `mAppsBound` + `isAppsBound()` (`markAppsBound`): the running load has bound the full app list; only `HomeProfile.ready` asks it, every upstream reader keeps `isModelLoaded()`.
- `model/BaseLoaderResults.java` (CW1 A1): `afterBindAllApps(Runnable)` runs after everything `bindAllApps()` posted (the executor is FIFO).
- `model/BgDataModel.java` (CV1 review 2): the shortcut-pin bookkeeping leaves the shared pins alone once the unlocked layout exists (`HomeProfile.sharedShortcutPins`).
- `InstallShortcutReceiver.java` (CV1 review): an entry queued while the UNLOCKED profile was shown is dropped instead of landing on the custom home when the custom drawer hides that app (`HomeProfile.queuedInstallAllowed`).
- `icons/IconCache.java` + `iconloaderlib/.../cache/BaseIconCache.java` (C8, CW1): new hook `BaseIconCache.keepInMemory` (default true); `IconCache` keeps an icon in MEMORY only when the launcher shows the app (`HiddenApps.isPackageShown`); the icon still goes to the DB. Any doubt keeps the icon.
- `allapps/AlphabeticalAppsList.java` (G5, CG1B 2026-12-02): the ICU section index and the collator are built on first use (the work-profile list exists on every device but stays empty on this tablet).

Added 2026-12-30 (AH9 F16: these calls were missing here; `tools/test_handoff.sh` now fails when a file under `launcher3/src` that names `com.tj.launcher` is not in this list):
- `BaseDraggingActivity.startActivitySafely` (HS10): `SolHost.forDrawer`: Solitaire started from the drawer goes into its host task (switch OFF = null, nothing changes).
- `SessionCommitReceiver.queueAppIconAddition`: `AppVisibility.noHomeIconOnInstall`: such a package gets no home icon when it is installed.
- `Launcher.onCreate` (CA1 U12): `TjHooks.onLauncherCreated`: one lock-log line for each Launcher that is created.
- `Launcher.onWindowFocusChanged` (BI1): `TjHooks.onWindowFocus`: the home screen's patch must not paint over a shade or dialog that has the focus.
- `model/PackageUpdatedTask.java`: `SettingsSpoof.isLookAlikeComponent`: the Settings look-alike's entry is left alone there.
