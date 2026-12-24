# SO1, v0.9.46: what to look at on the tablet (for Tj)

Before you start: Launcher control, Solitaire mode ON. The new switch "Solitaire first (the clean-up runs behind it)" is right below it and is ON.

What to expect: the screen still goes black for a moment on every return, but for a shorter time: about a third less from the tile and with a double Home, about half after Kestrel, more than half less after a plain PIN (measured on the emulator at the tablet's speed). It is not "at once": with "Quiet while unlocked" ON the launcher looks into the notification panel on nearly every return.

1. **Tile.** In Quickstep open two or three apps, stay there for ten seconds, pull down the panel, tap the return tile. Solitaire should be there clearly sooner than before.
2. **PIN.** In Quickstep open an app, lock the tablet with the side key, unlock with the plain PIN. Solitaire should come after a short black moment. (Up to v0.9.45 this one could stay black for about 6 seconds and close nothing.)
3. **Double Home.** The same from an app with two quick Home presses.
4. **After Kestrel.** The return from an app that keeps running in the background still takes a few seconds, because that app has to be stopped in Settings, as before; it should take about half as long as before. Kestrel's notification must be gone afterwards: please look at the top of the screen once.
5. **Is everything closed?** Go to Quickstep with the handshake and open Recents: it should be empty.
6. **Warm tablet or battery?** Play for ten minutes. The tablet should not get warmer than before.

If anything is wrong: Launcher control, switch "Solitaire first" OFF. Then the return works as in v0.9.45, but without the 6 second fault. Please send the tablet report then: the line `reset_last` says how the last return went.
