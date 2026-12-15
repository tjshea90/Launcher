# HS10 — keep Solitaire out of the unlocked launcher (2026-12-15)

Tj's request is in TASKS.md HS10 (verbatim). Code read on main at 7da87ba (v0.9.39). Nothing built, nothing released.

## Why Solitaire shows up after the handshake

1. Every lock prepares the custom side behind the keyguard: `TjAccessibilityService.lockPrepare` / the locked wake ->
   `prearmCustom` -> `RouterActivity` (custom home, then `ReturnReset.startTargetBehindLock`). With Solitaire mode ON
   (`SolitaireMode.autoOpen`) Solitaire is started there. This is what makes the plain-PIN unlock show Solitaire at once.
2. The handshake (`secretAccepted`) then starts Quickstep's home (or the resume app) behind the keyguard, ON TOP of that
   live Solitaire task. Nothing removes Solitaire's task: there is no helper on the tablet (Tj's rule).
3. Recents is one list for both sides, so Solitaire's card is in Quickstep's Recents, and its task is alive behind.
4. On screen it is already handled: `verifyQuickstepFront` (two looks after the unlock), `scheduleVerify` and the TjHooks
   startup run check `Mode.isCustom` (v0.9.39), and Solitaire is never the resume app (v0.9.39).
   The card is closed only AFTER Quickstep's Recents opens (`RecentsFilter.solStart`, v0.9.39): visible, and untested on
   the tablet (HS8e).

## Ways to remove it without a helper

| Way | Verdict |
| :- | :- |
| `FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS` on the Solitaire start | REJECTED (AOSP 10 behaviour as remembered; googlesource was not reachable from this session, not re-checked on the emulator). Android 10 (`RecentTasks.isInVisibleRange` / `trimInactiveRecentTasks` / `isTrimmable`) hides an excluded task only when it is not the newest one, and then trims it once its stack is behind the home stack, which finishes its activities (`onRecentTaskRemoved`, "recent-task-trimmed"). That would happen on every Home press in the CUSTOM launcher too: Solitaire destroyed, game restarted from the drawer. This is why v0.3.0 exempted Solitaire from the flag that every other custom launch carries. The flag also only applies when the task is created. |
| `killBackgroundProcesses` at the handshake | Not enough: the card and its snapshot stay in Recents. |
| Close the card in Recents (accessibility) | Exists (v0.9.39), only when Recents opens, so it can be seen. Doing it at every handshake unlock behind a black cover would add a black screen to every Quickstep unlock; HS8b judged it unsafe. |
| Run Solitaire inside a task our app owns (a small host activity of ours is the task root and starts Solitaire's activity WITHOUT NEW_TASK), then at the handshake remove that task with `ActivityManager.getAppTasks()` + `AppTask.finishAndRemoveTask()` (public API, no helper, behind the keyguard) | The only invisible way. COSTS: (a) the return tile and double Home from Quickstep must start Solitaire fresh (process alive, activity re-created) instead of bringing a live task forward: slower than now, which breaks Tj's condition; the plain PIN stays instant because the next lock's prearm re-creates it behind the keyguard; (b) it fails (falls back to today) if the real Solitaire app's launcher activity is singleTask / singleInstance; (c) the first switch-over leaves the old Solitaire task once; (d) the Recents card label / icon must be set by the host (TaskDescription); (e) whether a game resumes after its activity is finished depends on the app, the same as the v0.9.39 card close. Needs an emulator section (Calendar as stand-in) and a tablet test. |

## Decision

Not built: the only invisible way slows the return tile and double Home, and Tj made "doesn't interfere with Solitaire
opening immediately" the condition. Asked Tj (2026-12-15) whether that trade is acceptable.

## Built (v0.9.40, Tj chose a switch 06:18Z)
Switch "Keep Solitaire out of the unlocked launcher" (Launcher control, under Solitaire mode), key `sol_keep_out`, default OFF.
- OFF: every new entry (SolHost.hostIntent / forDrawer / sweepSoon / removeIfQuickstep) returns after one preference read; the old start code runs unchanged. Emulator SK0 confirms (stand-in still alive after the handshake, as before).
- ON, Solitaire start screen is standard/singleTop: started inside our own task (SolHostActivity, affinity com.tj.launcher.solhost, Recents card named after Solitaire). Going to Quickstep closes the task (AppTask.finishAndRemoveTask): no screen, no card. Emulator SK1-SK6 with Contacts.
- ON, Solitaire start screen is singleTask/singleInstance/document: cannot be hosted; at the handshake its app process is closed (killBackgroundProcesses, never while on screen); its card is closed by the v0.9.39 Recents filter when Recents opens. Emulator SK7-SK8 with Calendar.
- Launcher control's row says which kind is installed ("Here: ...") and the last thing it did ("Last: ...").
- Known limit: turning it ON does not close a Solitaire already running in its own task; it is replaced after the next lock or once closed.

## Tablet checklist (not tried on the tablet yet)
1. Launcher control: turn on "Keep Solitaire out of the unlocked launcher"; read the "Here:" part (which kind of Solitaire you have).
2. Lock, PIN unlock: Solitaire is in front at once.
3. Lock, handshake: in Quickstep open Recents: no Solitaire card (own-task kind: the card closes a moment after Recents opens).
4. Return tile or double Home: Solitaire opens (fresh game; note how long it takes).
5. Lock, PIN: Solitaire instant again.
6. Turn the switch off: everything as in v0.9.39.
