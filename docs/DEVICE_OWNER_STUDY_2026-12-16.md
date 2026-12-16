# Device owner for Launcher: full study (2026-12-16)

Study only. No Launcher code was changed, nothing was released, nothing was installed on the tablet.

## The answer in short

Yes, device owner (DO) can make Launcher more reliable, and two of its abilities are real improvements over what Launcher does today. It does **not** remove the pencil while keeping the auto-rotate tile, it does **not** hide the power menu's Screenshot entry by itself, and it does **not** make the spoof Settings app unnecessary. It adds no speed to Launcher's own drawing; any speed gain comes only from retiring the accessibility scans and cover overlays that DO would make unnecessary.

The biggest wins, best first:

1. **Lock task mode for the custom profile** blocks the whole power menu (Screenshot included) and the whole quick settings panel (pencil included) at the system level, with no overlays and no scans. The price: the auto-rotate tile goes too, so Launcher would need its own rotate button.
2. **Suspending the apps that belong to the unlocked profile** while the custom profile is on: their notifications are hidden, they leave Recents, and they can't open. This is a cleaner base for the Recents and "no hidden app may show" rules (BD1, BE2) than sweeping after the fact.
3. **A permanent default Home**, so a crash can no longer clear Launcher as the home app and no "Choose a home app" dialog can appear.

The rest is smaller (listed in section 4).

One correction to an earlier answer in the main chat: the tablet is **not a Samsung**. It is an Alps 711 (MediaTek MT8168B, Android 10 Go, MTK's SystemUI and Settings, per `research/tablet/LATEST.md`). The Galaxy A15 is the phone. Samsung's Knox limits don't apply here; MediaTek's builds stay close to AOSP, so the AOSP findings below are a fair guide, though nothing was tested on MTK's own SystemUI.

## 1. What was checked, and how

- Launcher's code (`app/src/main/java/com/tj/launcher`, ~42.8k lines), its manifest, `BRIEF.md`, `HANDOFF.md`, `research/ADB_COMMANDS.txt`, the 2026-11-10 tablet report, and earlier research: `PENCIL_REMOVAL_2026-11-10.md`, `BUTTONMAPPER_2026-11-05.md`, `DE1_APK_REVIEW_2026-12-02.md`, `DESIGN_2026-11-02.md`, `REEXAMINE_2026-11-05.md`.
- Android 10's own source, tag `android-10.0.0_r47` (the same base as the tablet), read line by line for each claim marked **[source]**: `DevicePolicyManagerService.java`, `LockTaskController.java`, `GlobalActionsDialog.java`, `PackageManagerService.java`, `DevicePolicyManager.java`.
- **[reasoned]** marks a conclusion drawn from the code but not run anywhere. **Nothing was run on an emulator** (no emulator in this workspace, and the brief asked for minimal usage); section 7 lists the cheap checks worth running before any build.

## 2. Can the tablet take a device owner at all?

- The tablet has the `android.software.device_admin` feature and a single user (`getMaxSupportedUsers = 1`). Both are what `dpm set-device-owner` needs. **[tablet report]**
- **Accounts are the blocker.** Android 10 refuses a device owner set over adb while any account exists, unless the owner app is a *test-only* build **and** every account carries a special "owner allowed" flag that ordinary apps never set. **[source: `hasIncompatibleAccountsOrNonAdbNoLock`, DPMS line 13136]** The earlier design notes ruled DO out because Telegram adds an account (DESIGN L4). So: **every account must be removed first** (Settings > Accounts), then DO is set, then the accounts can be signed back in. Removing Telegram's account may sign Telegram out on the tablet; plan to log in again.
- DO grants nothing on its own of what "option 1" gives. `setPermissionGrantState` only works for **runtime ("dangerous") permissions** **[source: DPMS 11764, `isRuntimePermission`]**, so `WRITE_SECURE_SETTINGS`, `DUMP`, `CHANGE_CONFIGURATION` and `PACKAGE_USAGE_STATS` still need the adb grants Tj already uses. DO and option 1 add up; neither replaces the other.
- DO's own list of settings it may write (`setSecureSetting`/`setGlobalSetting`/`setSystemSetting`) is short: default keyboard, adb on/off, auto time, stay awake, brightness, screen timeout, private DNS and a few more **[source: DPMS allow-lists]**. Launcher already writes more than that with `WRITE_SECURE_SETTINGS`, so this adds nothing.

## 3. Feature by feature: what DO changes

| Launcher today | What does the work now | What DO could do | Verdict |
| :- | :- | :- | :- |
| Power menu without Screenshot | Accessibility service spots the menu, wallpaper patches and cover overlays (PatchShot, PatchRest, PatchFade, ScrimFit, PowerMenuPrime, MenuLabels); the tablet report counted 984 scans at ~28 ms | **Lock task mode** without the GLOBAL_ACTIONS feature sets DISABLE2_GLOBAL_ACTIONS, so a long press on power shows **no menu at all** **[source: LockTaskController, and GlobalActionsImpl returns early when disabled, as measured on the emulator in BUTTONMAPPER_2026-11-05]**. `setScreenCaptureDisabled` does **not** remove the Screenshot entry: Android 10 adds it with no policy check **[source: GlobalActionsDialog 385-386]**; it would only make a press save a blank or failed shot **[reasoned]** | Big win if a menu with no Screenshot can become no menu (the same as the existing BLOCK mode). DO alone can't keep the menu and drop one line. Note: Power off would then need its own button in Launcher |
| Pencil gone from the notification panel, only auto-rotate left | TileProfile writes `sysui_qs_tiles`, a flat white cover view over the pencil, tree searches (834 runs, average 33 ms, worst 1.3 s) | Lock task mode **always** sets DISABLE2_QUICK_SETTINGS **[source: LockTaskController starts from DISABLE2_MASK and never clears QUICK_SETTINGS]**, so the quick settings panel is gone: pencil, gear and every tile, auto-rotate included. With the NOTIFICATIONS feature the notification list still pulls down, without it the shade is gone. `setStatusBarDisabled` gives the same "everything off" result outside lock task. No DO call hides just the pencil; the earlier research found the only pencil-only switch is demo mode, already rejected | Win only if Tj accepts losing the auto-rotate tile; Launcher would offer its own rotate button (it can already write the rotation setting). Otherwise keep today's cover |
| Lock screen handshake (UnlockMethods) and PIN | Accessibility service watches the lock screen | Lock task must keep the **KEYGUARD feature** on, or Android turns the lock screen off while lock task runs **[source: LockTaskController]**. `setKeyguardDisabled` is refused while a PIN is set **[source: DPMS 11017]**. The handshake would have to end lock task before Quickstep takes over **[reasoned]** | Workable, but it's the riskiest part of a lock task design: test it first |
| Hidden apps never in Recents, never in notifications (BD1, BE2, RecentsFilter, RecentsSweep, RecentsGuard, NotifQuiet) | Sweeps and filters after the fact | **`setPackagesSuspended`** on the apps the custom profile must not show: "will not be able to start activities. Its notifications will be hidden, it will not show up in recents, will not be able to show toasts or dialogs or ring the device" **[source: DevicePolicyManager javadoc, line 6248]**. Lift it at the handshake, set it again on return. Can't be suspended: the active home app, the installer, the default dialer, the permission controller, any device admin, and the platform **[source: PMS 13928-13987]**. A suspended app's running service keeps running **[reasoned]** | Strong win: prevention instead of cleanup. Needs a fast, reliable switch at both ends of the handshake |
| Closing apps on return (TidyRules, ReturnReset, ShadeStopRules, StockForceStop, `forceStopApps` via Settings automation, the adb ShellServer) | Accessibility clicks Force stop in Settings, or the shell helper, which dies on reboot and which Tj doesn't run now (DB2) | `setApplicationHidden(true)` then `false` kills the app's process **[source: PMS 13320 calls killApplication]**. Side effects: launchers are told the app was removed, so its icons drop off home screens, and alarms and jobs are cleared **[reasoned from the removal broadcast]** | A helper-free force stop, but blunt. Only for a short list of apps where losing icons and alarms doesn't matter. Suspension (row above) covers most of the need more gently |
| Crash clears default home (B1, CrashGuard, StrayHomeGuard, `cmd package set-home-activity` in ADB_COMMANDS section 7) | Accepted cost today; Tj re-sets it by adb | **`addPersistentPreferredActivity`** for HOME pointing at Launcher's router. A crash no longer clears it and the "Choose a home app" dialog can't appear (REEXAMINE_2026-11-05 already pointed here) | Clear win, small change, low risk |
| Settings look-alike (SettingsSpoof, GearRules, PickerGuard) | The gear opens the spoof | DO can't change what real Settings pages show. It can **block sections** with user restrictions: DISALLOW_CONFIG_WIFI, DISALLOW_CONFIG_BLUETOOTH, DISALLOW_CONFIG_VPN, DISALLOW_FACTORY_RESET, DISALLOW_UNINSTALL_APPS, DISALLOW_SAFE_BOOT, DISALLOW_ADD_USER, DISALLOW_MODIFY_ACCOUNTS, DISALLOW_CONFIG_DATE_TIME and more. Hiding or suspending real Settings would break StockForceStop, the Settings automation and enabling accessibility, so don't | The spoof stays. Restrictions are a useful lock behind it (for example no factory reset, no safe mode, no uninstalling Launcher) |
| Lock screen notifications hidden (LockQuiet) | Settings writes | `setKeyguardDisabledFeatures(KEYGUARD_DISABLE_SECURE_NOTIFICATIONS)` makes it a policy the user can't switch back | Small win |
| Launcher getting removed or stopped | Nothing | `setUninstallBlocked` for Launcher and the helper; the DO app itself can't be uninstalled | Small win |
| Updates by sideload | Package installer prompt each time | A DO app can install APKs silently through `PackageInstaller` sessions **[reasoned]** | Convenience. Careful: a silent installer is a lever for a bad update too |
| Keyboard, immersive, heads-up, VPN, battery saver, radio icons, animation speed | `WRITE_SECURE_SETTINGS` | DO adds nothing here (its settings list is shorter) | No change |
| Runtime permission prompts (storage) | adb grants | `setPermissionGrantState` grants and locks runtime permissions for any app | Small convenience |
| Reboot | Not offered | `DevicePolicyManager.reboot()` | Useful if the power menu is blocked |

## 4. Ranked plan, if Tj wants to go ahead

1. **Persistent default Home** (fixes the crash cost B1). Low risk, small code.
2. **Suspend the unlocked-profile apps while the custom profile is on.** Retires most Recents and notification cleanup. Medium work; needs the handshake to unsuspend first.
3. **User restrictions behind the spoof:** no factory reset, no safe mode, no uninstalling Launcher, no adding users or accounts while locked. Low work.
4. **Lock task mode for the custom profile** (features HOME and KEYGUARD, perhaps NOTIFICATIONS; not GLOBAL_ACTIONS, not OVERVIEW). Replaces the power-menu patches and the pencil cover with system blocks and saves the scan time. Biggest change and the one with the most risk. Only worth it if "no power menu" and "no quick settings, own rotate button" are acceptable.
5. Small items: lock screen notifications as policy, silent self-update, permission grants, reboot button.

Not possible with DO on Android 10: removing only the pencil, removing only the Screenshot line, rewriting real Settings pages, running shell commands, reading `dumpsys`, force-stopping without side effects.

## 5. Which app should be the device owner

A **separate, tiny helper app** (say `com.tj.dohelper`), not Launcher itself:

- It can be built **test-only**, which is what lets `adb shell dpm remove-active-admin` take DO off without a factory reset **[source: `forceRemoveActiveAdmin` works only for test-only admins, DPMS 4007]**. A test-only Launcher would no longer install through the normal installer, which breaks Launcher's update path.
- Only one DO is allowed, and a DO app can't be uninstalled. A small helper that rarely changes is safer to hold that role than a 43k-line launcher that is updated often.
- Launcher asks the helper to act through a signature-protected permission, the way SolHost and SolitaireHelper already talk to Launcher.
- The helper carries a "Turn off device owner" button that calls `clearDeviceOwnerApp`.

## 6. Setup and undo (when Tj says go; nothing here has been done)

Before: back up anything on the tablet that matters; know the PIN.

1. Settings > Accounts: remove **every** account (Telegram and any other). Settings > Users: confirm there is only the owner.
2. Install the helper: `adb install -t dohelper.apk`
3. Make it DO: `adb shell dpm set-device-owner com.tj.dohelper/.AdminReceiver`
4. Check: `adb shell dumpsys device_policy | grep -A3 "Device Owner"`
5. Sign the accounts back in. Keep the option 1 grants (`adb shell pm grant com.tj.launcher android.permission.WRITE_SECURE_SETTINGS` and the others in `ADB_COMMANDS.txt`); DO doesn't replace them.

Undo, in order of preference:

1. The helper's own "Turn off device owner" button (`clearDeviceOwnerApp`).
2. `adb shell dpm remove-active-admin com.tj.dohelper/.AdminReceiver` (works because the helper is test-only).
3. Factory reset, if both fail.

Lock-out risks and guards:

- Lock task with a broken handshake could trap the tablet in the custom profile. The helper should keep a hard exit (for example its own PIN screen or an adb command) that ends lock task, and DISALLOW_DEBUGGING_FEATURES must **never** be set, so adb always stays as a way back.
- Never block the helper's own uninstall-from-adb path and never remove adb (`ADB_ENABLED`).
- Android 10 Go is low on memory; the helper should hold no running service. DO policies persist without one.

## 7. Cheap checks before building anything (not run)

On an Android 10 Go emulator with a test-only helper:

1. `dpm set-device-owner` with no accounts, then `dpm remove-active-admin` (undo works).
2. Persistent HOME survives a Launcher crash.
3. A suspended app: gone from Recents and notifications, comes back on unsuspend.
4. Lock task with HOME + KEYGUARD: power long-press shows nothing, the PIN lock screen still appears, and Launcher's handshake can end lock task cleanly.

The real MTK SystemUI should then be checked on the tablet itself, because MediaTek can change these screens.
