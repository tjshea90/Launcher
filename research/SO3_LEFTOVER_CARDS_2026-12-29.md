# SO3 - blank "Settings" cards that stay in Recents (2026-12-29, v0.9.47, main f13217da)

Tj's words: TASKS SO3. Condition: build it only if nothing gets slower and no feature breaks.

## State (read this first when you take over)

2026-12-29 16:0xZ: started. Nothing is proven yet. Session = a Claude Duet thread, no autosave hooks (on purpose, see FD1 / SO1); it saves with `bash tools/so1/ck.sh "did" "next"`. No heartbeat trigger: a Duet thread sets none.

## What is known from the screenshot

Quickstep's Recents at 10:34 AM on 2026-12-29: five cards "Settings", gray, the launcher's own house icon = blank cards of `RecentsPush` (manifest label " ", so Recents falls back to the application label). Newest card at the bottom: LinkMeter.

## Candidates (inferred, NOT proven)

1. Android 10 holds back starts for 5 s after a Home press (`stopAppSwitches`); a held-back start is made later, after `RecentsPush.tidy` has run.
2. `tidy`: one `try` around the whole loop; `finishAndRemoveTask` throws when a task is already gone, and the rest stays.
3. An older quick return makes cards after a newer one has tidied.
