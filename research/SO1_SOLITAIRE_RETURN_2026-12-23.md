# SO1 - how fast can every way back reach Solitaire? (2026-12-23, v0.9.45, commit 07a4e416)

Tj (2026-12-23 16:35Z, verbatim): "Do a deep study on ways to improve the speed of returning to the custom launcher solitaire so it returns as fast as possible without breaking anything or slowing anything else down or compromising any feature."

## State (rewritten at every step; read this first when you take over)

- Done: every way back read from the code (section 1); Android 10's rules for Recents read from its source (section 2); the emulator section `so` (`tools/so_section.sh`, `tools/so_parse.py`, stand-in Solitaire =
  `testnotifier` flavour `soli`, host-side slow-down calibrated to the tablet's own 811 ms Recents clear); research switches in DEBUG builds only (`look`, `push`; `Exp.java`, `ReturnReset.runPush`, `app/src/debug/`).
- First looks (2 rounds each, spikes 51388337282, 51390711153, 51393329182, 51396059179): the invisible clear works on Android 10 Go; at about the tablet's speed a tile return took 1982 ms as shipped and 785 ms with it.
- Now: the four full runs of commit eb5f7404: 51398902074 (plan tile), 51398936487 (home2), 51398968836 (pin), 51399002696 (keep). Their result lines are in the job log after `===== RESULTS`.
- Next: put their numbers into section 3; the plan `cost` (Home, unlock, app opening, memory, processor before / after many returns, handshake afterwards); a fresh reviewer; the verdict.
- Run it: `gh api -X POST repos/tjshea90/launcher/actions/workflows/emulator.yml/dispatches -f ref=claude/solitaire-return-speed -f 'inputs[sections]=so' -f 'inputs[device]=go' -f 'inputs[plan]=tile'`

## 1. The ways back (from the code)

Every way ends in `ReturnReset.openApp`, but what runs before it differs. "Clean-up on screen" = the black cover goes up, Android's Recents screen is opened, "Clear all" is pressed, then (only when something is in the
status bar or was heard) the notification shade is read and cleared, then (only for apps that hold a foreground service) Settings is visited per app. The tablet has no shell helper and never will, so this is always the path.

| Way | Entry in the code | What Solitaire waits for |
| --- | --- | --- |
| Quick-settings tile | `ReturnTile` -> `BackToCustomActivity` -> `ProfileSession.returnToCustom` | the whole clean-up on screen (tidy), then a new start of Solitaire (its first copy, started behind the home, was closed by "Clear all") |
| Drawer icon "Back to custom" | `BackToCustomActivity` -> the same | the same |
| Double Home | `RouterActivity.route` -> `beginReturn` / `finishReturn` | the same |
| Key code, side-key flurry, shake, double knock | `returnToCustom(app, why)` | clean-up on screen without the "tidy" extras (no Settings visits); Recents only if an app was used |
| Plain PIN after a Quickstep session | `TjAccessibilityService.applyUnlockChoiceBody` | the same as the line above; Solitaire was already standing behind the lock screen and is closed and started again |
| Plain PIN in the custom launcher | `openSolitaireAfterUnlock` | nothing: Solitaire is already in front behind the lock screen, the cover (if any) goes at once |
| First unlock after a restart | the same method, boot branch | clean-up on screen (the cards of the last boot) |
| Launcher process restarted, reopened | `TjHooks` -> `openStartupApp` | nothing but the start of Solitaire |

So the time to win is in the first six lines, and it is the same block in all of them: Solitaire is started LAST, after Android's Recents screen came and went.

## 2. What Android 10 Go allows (its own source, android10-release)

- "Clear all" (`RecentTasks.removeAllVisibleTasks`) removes every normal task, Solitaire's early copy too. There is no public call that does it, and only the Recents screen or the shell may remove another app's card.
- But Android trims by itself: on a low-memory device it keeps at most 9 cards (`config_maxNumVisibleRecentTasks_lowRam`). Each time a card is added, every older card beyond the 9th whose task lies behind the home screen is
  removed the way a swipe removes it (`trimInactiveRecentTasks` -> `removeTaskByIdLocked`): its screens are closed, services that end with their task end. The app's process is left (the launcher closes it afterwards with the call
  it already uses, `killBackgroundProcesses`).
- So nine blank cards of our own push every app out, with nothing on screen. They need not be launched: a start with the option `android.activity.avoidMoveToFront` makes the record and the card and stops there
  (`ActivityStarter`: `mDoResume = false` -> `mRecentTasks.add`). Removing such a card destroys the record at once (it never ran), so nothing stays behind.
- Such a card is made at the very bottom of the stack order (`getLaunchStack`: `onTop = !avoidMoveToFront`), behind the home from birth. It can never come in front of Solitaire.
- Proof that it worked, without being allowed to see other apps' cards: one more blank card (the "canary") is made just before the nine. It is newer than every app's card and lies behind the home like them. If the push removed
  the canary, everything older that lies behind the home is gone too. If the canary is still there, this Android does not work that way and the Recents screen is used as today. (The custom home is started first, so the apps
  do lie behind it.)
- The nine must not be flagged "exclude from recents" (tried in spike 3): Android then removes each of them when the next one comes and nothing is pushed out. So for the half second until they are taken away they are cards
  in the list; the custom launcher's Recents button would have to be pressed in that half second to see one.
- A first form of this idea used `ActivityManager.addAppTask`; dropped, because a card added that way leaves an empty task record in Android's memory until the next restart when it is removed.

