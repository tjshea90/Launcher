# Summary

Overall verdict: `com.tj.launcher` v0.9.29 (`main` @ `14e5202`) is unusually well-disciplined for a 29k-line Android 10 Go accessibility launcher—idle CPU (~0.03% of one core), receiver lifecycles, and Launcher3 fork hooks are clean, and earlier audits (DA1–DQ1) already picked off the easy preference and polling wins.
The real issues left are **functional bugs** in the shell helper client/server (`ShellHelper.forceStop()` silently truncating past 40 packages; `ShellHelper` long-answer commands bypassing the abstract Unix socket; `ShellServer.runShell()` zombie processes and unsynchronized `StringBuilder` on timeout), **main-thread flash I/O** on the power-menu critical path (`PowerMenuDump.write()` before `showOverlay()`) and during wallpaper-picker scrolling (`PickerGuard`), and **systemic `AccessibilityNodeInfo` recycling leaks** plus minor lifecycle/concurrency gaps in `TjAccessibilityService`.
Fixing F1–F4 gives immediate, low-effort reliability and latency wins on the MT8168B's slow eMMC and in-order Cortex-A53 cores without touching any user-visible look, default, or behavior.
F5 (node recycling) and F3 (power-menu dump I/O) touch lock-screen / power-menu code paths and are flagged **HIGH RISK** with narrow, verifiable diffs so lock safety is preserved.
Nothing here requires new libraries, Kotlin, R8, extra logging, or Play services.

# Findings

## F1 — `ShellHelper.forceStop()` silently drops packages beyond `MAX_PACKAGES` (40)

- **Type**: bug
- **Where**: `app/src/main/java/com/tj/launcher/ShellHelper.java:218-223`, `app/src/main/java/com/tj/launcher/ShellProtocol.java:20, 42`, caller `app/src/main/java/com/tj/launcher/ReturnReset.java:110-115, 154`
- **What happens now**:
```java
// ShellHelper.java:218-223
public static int forceStop(Collection<String> pkgs) {
    if (pkgs == null || pkgs.isEmpty()) return 0;
    String r = ask("FORCESTOP " + android.text.TextUtils.join(" ", pkgs), 25_000);
    if (r == null || !r.startsWith("OK")) return -1;
    try { return Integer.parseInt(r.substring(2).trim().split("\\s+")[0]); } catch (NumberFormatException e) { return 0; }
}
```
```java
// ShellProtocol.java:20, 42
public static final int MAX_PACKAGES = 40;
...
for (int i = 1; i < parts.length && out.size() < MAX_PACKAGES; i++) {
```
Unlike `ShellHelper.removeTasks()` (`ShellHelper.java:197-215`), which explicitly chunks IDs into batches of `ShellProtocol.MAX_PACKAGES`, `forceStop()` joins the entire collection into one command line. `ShellProtocol.forceStopTargets()` silently stops parsing at 40 packages and returns `OK <n>` (`n >= 0`).
- **Why it matters on THIS tablet**: On a first-run reset (`ReturnReset.invisibleTargets`, `ReturnReset.java:110-115`) or a large DB1 `tidyStop` sweep, a tablet with 60–100 installed non-visible packages sends all of them in a single `FORCESTOP` line **[Verified in code]**. Packages #41+ are silently ignored by `ShellServer`, while `ReturnReset.java:154` sees `n >= 0` and clears `AppOrigin.pending` / marks the sweep complete **[Verified in code]**. Estimated gain: eliminates silent partial-cleanup failures whenever >40 packages are targeted; zero added CPU/RAM cost in the normal `<= 40` case **[Reasoned]**.
- **Proposed change**:
```diff
--- a/app/src/main/java/com/tj/launcher/ShellHelper.java
+++ b/app/src/main/java/com/tj/launcher/ShellHelper.java
@@ -217,9 +217,22 @@ public final class ShellHelper {
     /** Force-stops the packages (the helper re-checks its deny-list). @return how many it stopped, or -1 if the helper could not be reached. Blocking: call off the main thread. */
     public static int forceStop(Collection<String> pkgs) {
         if (pkgs == null || pkgs.isEmpty()) return 0;
-        String r = ask("FORCESTOP " + android.text.TextUtils.join(" ", pkgs), 25_000);
-        if (r == null || !r.startsWith("OK")) return -1;
-        try { return Integer.parseInt(r.substring(2).trim().split("\\s+")[0]); } catch (NumberFormatException e) { return 0; }
+        int total = 0;
+        StringBuilder sb = new StringBuilder("FORCESTOP");
+        int inLine = 0;
+        java.util.Iterator<String> it = pkgs.iterator();
+        while (true) {
+            boolean more = it.hasNext();
+            if (more) { sb.append(' ').append(it.next()); inLine++; }
+            if (inLine >= ShellProtocol.MAX_PACKAGES || (!more && inLine > 0)) {
+                String r = ask(sb.toString(), 25_000);
+                if (r == null || !r.startsWith("OK")) return -1;
+                try { total += Integer.parseInt(r.substring(2).trim().split("\\s+")[0]); } catch (NumberFormatException e) { /* counted as 0 */ }
+                sb.setLength(0); sb.append("FORCESTOP"); inLine = 0;
+            }
+            if (!more) break;
+        }
+        return total;
     }
```
- **Risk**: low. Mirrors the exact batching loop already proven in `removeTasks()`. What could break: if a second batch fails mid-way, `-1` is returned after the first 40 were already stopped—identical to `removeTasks()` and safe because `forceStop` is idempotent. Does not touch lock screen, PIN pad, or power menu.
- **How to verify**: Add a JVM unit test (extracting the chunking helper or testing with a mockable sender) asserting that 85 packages produce 3 `FORCESTOP` lines of sizes 40, 40, and 5 and sum the returned counts; optionally verify with `ShellServer` on device/emulator using >40 dummy package names.
- **Already covered?**: No. `BE2` fixed this exact truncation for `removeTasks()` (`ShellHelper.java:206`), but `forceStop()` was missed.

---

## F2 — `ShellHelper` long-answer commands bypass the abstract Unix socket (`HLP2`)

- **Type**: bug / speed
- **Where**: `app/src/main/java/com/tj/launcher/ShellHelper.java:101-179`
- **What happens now**:
```java
// ShellHelper.java:127-137, 148-179, 186
public static String run(String jobId) { return askLong("RUN " + jobId, 60_000); }
public static String shots() { return askLong("SHOTS", 300_000); }
public static String apks() { return askLong("APKS", 300_000); }
public static String keyTest() { return askLong("KEYTEST", 45_000); }
public static String probe() { return askLong("PROBE", 300_000); }
public static String a11yOn() { return askLong("A11YON", 20_000); }
...
public static java.util.LinkedHashMap<Integer, String> listTasks() {
    String r = askLong("LISTTASKS", 20_000);
...
public static java.util.Set<String> notifPackages() {
    String r = askLong("NOTIFPKGS", 20_000);
...
public static java.util.Set<String> runningPackages() {
    String r = askLong("PROCPKGS", 20_000);
...
public static String stockMeminfo() { return askLongAny("STOCKMEM", 25_000); }
```
`ask()` (`:31-42`) and `askLongAny()` (`:101-124`) try the abstract Unix domain socket (`ShellProtocol.SOCKET`) first and fall back to loopback TCP (`askLong()`). However, only `stockMeminfo()` calls `askLongAny()`. All nine other multi-line commands (`listTasks`, `notifPackages`, `runningPackages`, `run`, `shots`, `apks`, `keyTest`, `probe`, `a11yOn`) call TCP-only `askLong()`.
- **Why it matters on THIS tablet**: `HLP2` introduced the abstract Unix socket specifically for cases where loopback TCP is refused or blocked by firewall/VPN/SELinux rules **[Verified in code]**. When loopback TCP is unavailable, `running()` (`PING`), `forceStop()`, and `removeTasks()` succeed over Unix socket, while `listTasks()`, `notifPackages()`, and `runningPackages()` silently fail and return `null` after scanning up to 5 TCP ports (up to ~2 s of wasted wait per call) **[Verified in code]**. Even when TCP works, Unix domain sockets avoid TCP loopback overhead (~0.5–2 ms saved per call) **[Reasoned]**.
- **Proposed change**:
```diff
--- a/app/src/main/java/com/tj/launcher/ShellHelper.java
+++ b/app/src/main/java/com/tj/launcher/ShellHelper.java
@@ -124,17 +124,17 @@ public final class ShellHelper {
     }
 
     /** Runs one allow-listed job (ShellProtocol.RUN) and returns its output, or null. */
-    public static String run(String jobId) { return askLong("RUN " + jobId, 60_000); }
+    public static String run(String jobId) { return askLongAny("RUN " + jobId, 60_000); }
     /** Photographs the stock Settings pages + dumps their screen structure into Downloads/launcher-probe/shots (about 1.5 minutes). */
-    public static String shots() { return askLong("SHOTS", 300_000); }
+    public static String shots() { return askLongAny("SHOTS", 300_000); }
     /** Copies the tablet's Settings / SystemUI / stock launcher / framework APKs into Downloads/launcher-probe/apk. */
-    public static String apks() { return askLong("APKS", 300_000); }
+    public static String apks() { return askLongAny("APKS", 300_000); }
     /** The side-key / "no power menu" readiness test (about 13 s, see ShellProtocol.isKeyTest). Blocking: call off the main thread. */
-    public static String keyTest() { return askLong("KEYTEST", 45_000); }
+    public static String keyTest() { return askLongAny("KEYTEST", 45_000); }
     /** Runs the whole read-only probe list bundled in the APK. */
-    public static String probe() { return askLong("PROBE", 300_000); }
+    public static String probe() { return askLongAny("PROBE", 300_000); }
     /** Adds the accessibility helper to the enabled services. */
-    public static String a11yOn() { return askLong("A11YON", 20_000); }
+    public static String a11yOn() { return askLongAny("A11YON", 20_000); }
 
     /** Is the shell helper running right now? (a refused connection fails at once, so this is cheap) */
     public static boolean running() {
@@ -146,7 +146,7 @@ public final class ShellHelper {
 
     /** AA3: id -> package of every task Android lists in Recents (the helper reads `dumpsys activity recents`), or null if the helper cannot be reached. Blocking: call off the main thread. */
     public static java.util.LinkedHashMap<Integer, String> listTasks() {
-        String r = askLong("LISTTASKS", 20_000);
+        String r = askLongAny("LISTTASKS", 20_000);
         if (r == null) return null;
         java.util.LinkedHashMap<Integer, String> out = new java.util.LinkedHashMap<>();
         for (String l : r.split("\\n")) {
@@ -158,7 +158,7 @@ public final class ShellHelper {
 
     /** AB3: every app that has a notification in the shade right now, or null if the helper cannot be reached. Blocking: call off the main thread. */
     public static java.util.Set<String> notifPackages() {
-        String r = askLong("NOTIFPKGS", 20_000);
+        String r = askLongAny("NOTIFPKGS", 20_000);
         if (r == null) return null;
         java.util.Set<String> out = new java.util.LinkedHashSet<>();
         for (String l : r.split("\\n")) { String t = l.trim(); if (!t.isEmpty() && t.indexOf(' ') < 0) out.add(t); }
@@ -170,7 +170,7 @@ public final class ShellHelper {
      * command": {@link #lastError} then says "refused: ERR unknown command"; start it again). Blocking: call off the main thread.
      */
     public static java.util.Set<String> runningPackages() {
-        String r = askLong("PROCPKGS", 20_000);
+        String r = askLongAny("PROCPKGS", 20_000);
         procUnknown = r == null && lastError != null && lastError.contains("ERR unknown command");
```
- **Risk**: low. `askLongAny()` is already used in production by `stockMeminfo()` and falls back cleanly to `askLong()` when the Unix socket is not bound (`!connected`). What could break: none observed—`ShellServer` serves the exact same protocol over both sockets (`ShellServer.java:162-186`).
- **How to verify**: On the tablet with `ShellServer` running, verify `listTasks()`, `notifPackages()`, and `runningPackages()` succeed via abstract Unix socket (check `ShellHelper.lastError` is empty and no TCP fallback occurs); also confirm older TCP-only helper still falls back cleanly.
- **Already covered?**: No. `CG1f` added `askLongAny()` for `stockMeminfo()` without migrating the earlier `askLong()` callers.

---

## F3 — `PowerMenuDump.write()` runs synchronous disk read+write on the main thread inside `evaluateScan()` BEFORE `showOverlay(shot)`

- **Type**: speed (main-thread I/O)
- **Where**: `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4127-4143, 4765-4780`, `app/src/main/java/com/tj/launcher/PowerMenuDump.java:78-100`
- **What happens now**:
```java
// TjAccessibilityService.java:4127-4142
found = !shot.isEmpty();
if (found) dumpMenu(root, locked, shot);   // AC6: what the stock menu really looks like on THIS tablet, for the report (cable-free)
break;
...
showOverlay(shot);
```
```java
// TjAccessibilityService.java:4778
PowerMenuDump.write(this, locked, h.toString(), PowerMenuDump.walk(root));
```
```java
// PowerMenuDump.java:91-97
String other = read(c);
...
FileOutputStream o = new FileOutputStream(c.getApplicationContext().getFileStreamPath(FILE), false);
try { o.write(all.getBytes("UTF-8")); } finally { o.close(); }
```
Whenever the power menu opens (and at least 20 s have passed since the last dump for that lock state), `evaluateScan()` walks the accessibility tree, reads up to 12 KB from `power-menu-dump.txt`, and synchronously rewrites the file on the **main thread** *before* `showOverlay(shot)` puts up the cover window.
- **Why it matters on THIS tablet**: `evaluateScan()` is the most latency-sensitive path for hiding the stock Screenshot button cleanly—every millisecond before `showOverlay(shot)` risks a visible flash of the stock button. On slow eMMC storage (especially under SystemUI contention when the power menu animates in), a synchronous `FileInputStream` read + `FileOutputStream` open/write on the main thread can stall 5–30 ms (occasionally >50 ms if eMMC is flushing) **[Reasoned]**, **[Needs device]** to measure exact eMMC tail latency. Walking `root` must stay synchronous (before `root.recycle()`), but the file read/write has zero dependency on the main thread and only feeds the diagnostic tablet report **[Verified in code]**.
- **Proposed change**:
Keep `PowerMenuDump.walk(root)` synchronous (so `root` is never touched off-thread or after `recycle()`), mark `due` immediately inside `PowerMenuDump` (or pass the walked `String` + header), and perform the disk read/write on a single background thread—or call `dumpMenu` after `showOverlay` with async I/O. Smallest safe diff in `PowerMenuDump.java` + `TjAccessibilityService.java`:
```diff
--- a/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
+++ b/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
@@ -4775,7 +4775,11 @@ public class TjAccessibilityService extends AccessibilityService {
             h.append("our card would be [").append(card[0]).append(',').append(card[1]).append("][").append(card[2]).append(',').append(card[3]).append("] (").append(card[2] - card[0]).append('x').append(card[3] - card[1]).append(")\n");
             h.append("patch: ").append(Features.getString(this, PATCH_STATUS_KEY, "?")).append(" | calibration: ").append(Features.getString(this, CAL_STATUS_KEY, "?")).append(" | brightness nudge ").append(Features.getInt(this, PATCH_DIM_KEY, 0)).append(" % | patch nudges dx ").append(Features.getInt(this, PATCH_DX_KEY, 0)).append(" dy ").append(Features.getInt(this, PATCH_DY_KEY, 0)).append(" size ").append(Features.getInt(this, PATCH_SCALE_KEY, 0)).append(" %\n");
             h.append("tree of the menu window (class #id 'label' [left,top][right,bottom] click):\n");
-            PowerMenuDump.write(this, locked, h.toString(), PowerMenuDump.walk(root));
+            final android.content.Context app = getApplicationContext();
+            final String header = h.toString();
+            final String tree = PowerMenuDump.walk(root);
+            PowerMenuDump.markWritten(locked);
+            new Thread(new Runnable() { @Override public void run() { PowerMenuDump.write(app, locked, header, tree); } }, "tj-menu-dump").start();
         } catch (Throwable t) { Log.e(TAG, "power menu dump failed", t); }
     }
```
```diff
--- a/app/src/main/java/com/tj/launcher/PowerMenuDump.java
+++ b/app/src/main/java/com/tj/launcher/PowerMenuDump.java
@@ -80,6 +80,11 @@ public final class PowerMenuDump {
         synchronized (LOCK) { long last = locked ? lastWriteLockedMs : lastWriteOpenMs; return last == 0 || now - last >= 20_000; }
     }
 
+    /** Reserves the 20 s cooldown immediately on the caller thread before async disk I/O runs. */
+    public static void markWritten(boolean locked) {
+        long now = android.os.SystemClock.elapsedRealtime();
+        synchronized (LOCK) { if (locked) lastWriteLockedMs = now; else lastWriteOpenMs = now; }
+    }
+
     /** Writes the dump (header + tree). The file holds the LAST dump of each state, lock screen first. Safe from any thread. */
```
*(Note: `PowerMenuDump.write()` is already synchronized on `LOCK` and thread-safe per its own Javadoc. A single reused executor/thread is even lighter than spawning one thread per 20 s, though at most 1 thread every 20 s is negligible.)*
- **Risk**: **HIGH RISK** (touches `evaluateScan()` / power-menu path). Why it is still safe: `PowerMenuDump.walk(root)` still runs synchronously before `finally { root.recycle(); }` so no `AccessibilityNodeInfo` ever crosses threads; `showOverlay(shot)` and `PowerMenuRule.decide()` do not depend on `power-menu-dump.txt` at all; `PowerMenuDump.write()` already catches `Throwable` and synchronizes on `LOCK`. What could break: if the process is killed within milliseconds of opening the power menu, the diagnostic dump file might not flush—zero effect on lock safety or menu hiding.
- **How to verify**: Run existing `PowerMenuDumpTest` (unchanged); run emulator power-menu gate section (`tools/gate.sh`) and confirm `power-menu-dump.txt` still contains both `LOCK SCREEN` and `UNLOCKED` sections; on tablet, check logcat timing between `evaluateScan` and `showOverlay`.
- **Already covered?**: No. `DQ1` (Q3) fixed `Features.setString` at `TjAccessibilityService:4140-4141` right below this line, but did not inspect `dumpMenu()` -> `PowerMenuDump.write()` at `:4128`.

---

## F4 — `PickerGuard` calls synchronous `Features.setString()` (`.commit()` + fsync) on the main thread during wallpaper-picker scrolling

- **Type**: speed (main-thread I/O)
- **Where**: `app/src/main/java/com/tj/launcher/PickerGuard.java:205, 282`
- **What happens now**:
```java
// PickerGuard.java:205
Features.setString(svc, STATUS_KEY, detail);
```
```java
// PickerGuard.java:282
Features.setString(svc, DUMP_KEY, out.toString());
```
`Features.setString()` uses `SharedPreferences.Editor.commit()` (synchronous XML rewrite + fsync on the calling thread). `PickerGuard` runs on the `TjAccessibilityService` main thread on `TYPE_WINDOW_CONTENT_CHANGED` / `TYPE_VIEW_SCROLLED` events while the user is browsing the wallpaper picker, writing both `picker_status` and a up-to-6,000-character `picker_dump` string synchronously.
- **Why it matters on THIS tablet**: Writing a 6 KB string into `SharedPreferences` via `.commit()` rewrites and fsyncs the entire `tj_features.xml` file on slow eMMC while the wallpaper picker is actively scrolling and decoding thumbnails **[Verified in code]**. That can stall the accessibility main thread for 10–40 ms during a scroll, delaying the cover overlay reposition (`positionCover`) **[Reasoned]**. Estimated gain: removes main-thread eMMC fsync stalls (10–40 ms) on picker open/state transitions **[Needs device]**.
- **Proposed change**:
```diff
--- a/app/src/main/java/com/tj/launcher/PickerGuard.java
+++ b/app/src/main/java/com/tj/launcher/PickerGuard.java
@@ -202,7 +202,7 @@ final class PickerGuard {
         // report: only the last state change is written, so a steady scroll is zero writes
         if (!detail.equals(lastStatus)) {
             lastStatus = detail;
-            Features.setString(svc, STATUS_KEY, detail);
+            Features.setStringAsync(svc, STATUS_KEY, detail);
         }
     }
@@ -279,7 +279,7 @@ final class PickerGuard {
         StringBuilder out = new StringBuilder();
         int[] count = { 0 };
         dumpNode(root, 0, out, count);
-        Features.setString(svc, DUMP_KEY, out.toString());
+        Features.setStringAsync(svc, DUMP_KEY, out.toString());
     }
```
- **Risk**: low. Both keys are read-only diagnostic strings for the tablet report; `TjAccessibilityService` already uses `Features.setStringAsync` for `restInfo` and `profileNote`. What could break: if the process crashed immediately after opening the picker before `apply()` flushed, the diagnostic string could lag by one event. Does not affect cover placement or lock safety.
- **How to verify**: Run `PickerGuardTest`; open the wallpaper picker on the emulator/tablet and confirm `picker_status` and `picker_dump` still populate in the tablet report.
- **Already covered?**: No. `DQ1` audited `TjAccessibilityService` preference writes, not `PickerGuard.java`.

---

## F5 — Systemic `AccessibilityNodeInfo` recycling leaks in `TjAccessibilityService` and `PickerGuard`

- **Type**: bug / RAM / CPU
- **Where**:
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:1750-1752` (`trackUnlockKey` — runs on every PIN key tap)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:2885-2897` (`findPencilFull` — 834 searches/2h in tablet report)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:3333-3340` (`bouncerShownScan` — every lock-screen check)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4106-4126, 4782-4786` (`evaluateScan` & `clickableAncestor` — 984 scans/2h in tablet report)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4286-4299` (`shadeTexts` — up to 600 `n.getChild(i)` nodes per scan)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4312-4323` (`notificationIconsPresent`), `:4372-4374` (`anyTextPresent`)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4450-4487, 267-289` (`findTaskCards` / `collectCards` — never recycles `root`, child nodes, or returned `cards`)
  - `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:4747-4762` (`findScrollable`), `:4799-4805` (`pressReal`), `:5781-5849` (`sfObs` / `sfDump`)
  - `app/src/main/java/com/tj/launcher/PickerGuard.java:192-218` (`searchTile` / `clickableAncestor`)
- **What happens now**:
```java
// TjAccessibilityService.java:1750-1752 (runs on every PIN tap)
AccessibilityNodeInfo n = e.getSource();
if (n == null) return;
String id = n.getViewIdResourceName();
if (id == null) { AccessibilityNodeInfo p = n.getParent(); if (p != null) id = p.getViewIdResourceName(); }
// neither n nor p is recycled
```
```java
// TjAccessibilityService.java:4106-4126 (evaluateScan)
List<AccessibilityNodeInfo> off = findMenuText(root, MenuLabels.powerOff(this));
List<AccessibilityNodeInfo> sc = (off != null && !off.isEmpty()) ? findMenuText(root, MenuLabels.screenshot(this)) : null;
...
AccessibilityNodeInfo offItem = clickableAncestor(off.get(0));
...
clickableAncestor(sc.get(0)).getBoundsInScreen(scr);
...
AccessibilityNodeInfo t = offItem;
for (int i = 0; i < 6 && t != null; i++) {
    t.getBoundsInScreen(c);
    if (c.contains(scr.centerX(), scr.centerY()) && c.height() > scr.height()) { shot.set(c); break; }
    t = t.getParent();
}
// rst (line 4119) is recycled, but off, sc, clickableAncestor intermediates, and t.getParent() are not
```
```java
// TjAccessibilityService.java:4286-4299 (shadeTexts)
for (int i = 0; i < n.getChildCount(); i++) collectTexts(n.getChild(i), depth + 1, out, seen);
// up to 600 child nodes per shade scan, none recycled
```
- **Why it matters on THIS tablet**: On Android 10 (API 29, 32-bit ART), `AccessibilityNodeInfo` is backed by a 50-entry `SynchronizedPool` (`sPool`). Unlike Android 13+ (where `recycle()` became a no-op), API 29 actively pools and reuses these objects, each carrying multiple `Rect`, `SparseLongArray`, `ArrayList`, and `CharSequence` fields (~400–600 bytes per node) **[Verified in code / Android 10 framework]**. Missing `recycle()` on hot paths (`bouncerShownScan`, `findPencilFull`, `evaluateScan`, `shadeTexts`, `trackUnlockKey`) leaves the pool perpetually empty and forces fresh heap allocations + `HeapTaskDaemon` GC cycles on 4 slow Cortex-A53 cores **[Reasoned]**. Estimated gain: modest steady-state RAM (tens to hundreds of KB less garbage per burst) and fewer minor GC pauses during PIN typing and shade/power-menu events **[Needs device]**.
- **Proposed change**:
Add two tiny helper methods to `TjAccessibilityService` and apply them to the hottest paths first (`trackUnlockKey`, `bouncerShownScan`, `findPencilFull`, `shadeTexts`, `evaluateScan`, `clickableAncestor`, `pressReal`, `PickerGuard`). Example for the highest-frequency methods:
```diff
--- a/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
+++ b/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
@@ -1747,12 +1747,18 @@ public class TjAccessibilityService extends AccessibilityService {
     private void trackUnlockKey(AccessibilityEvent e) {
         if (e == null || e.getEventType() != AccessibilityEvent.TYPE_VIEW_CLICKED) return;
         AccessibilityNodeInfo n = e.getSource();
         if (n == null) return;
-        String id = n.getViewIdResourceName();
-        if (id == null) { AccessibilityNodeInfo p = n.getParent(); if (p != null) id = p.getViewIdResourceName(); }
+        String id = null;
+        AccessibilityNodeInfo p = null;
+        try {
+            id = n.getViewIdResourceName();
+            if (id == null) { p = n.getParent(); if (p != null) id = p.getViewIdResourceName(); }
+        } finally {
+            recycleQuietly(p);
+            recycleQuietly(n);
+        }
         if (id == null) return;
```
```java
// Reusable helpers in TjAccessibilityService:
private static void recycleQuietly(AccessibilityNodeInfo n) {
    if (n != null) { try { n.recycle(); } catch (Throwable ignored) { } }
}
private static void recycleAll(List<AccessibilityNodeInfo> list) {
    if (list == null) return;
    for (int i = 0; i < list.size(); i++) recycleQuietly(list.get(i));
}
```
And in `clickableAncestor(AccessibilityNodeInfo n)` (`:4782-4786`), recycle intermediate `getParent()` hops that are neither `n` nor the returned node:
```java
private AccessibilityNodeInfo clickableAncestor(AccessibilityNodeInfo n) {
    AccessibilityNodeInfo t = n;
    for (int i = 0; i < 4 && t != null && !t.isClickable(); i++) {
        AccessibilityNodeInfo next = t.getParent();
        if (t != n) recycleQuietly(t);
        t = next;
    }
    if (t != null && t.isClickable()) return t;
    if (t != n) recycleQuietly(t);
    return n;
}
```
*(Caller must recycle the returned node ONLY if `returned != n`—and recycle `n` via `recycleAll(hit)`.)*
In `shadeTexts()` (`:4297`), wrap `AccessibilityNodeInfo ch = n.getChild(i); if (ch != null) { try { collectTexts(ch, ...); } finally { recycleQuietly(ch); } }` exactly like `PowerMenuDump.walk()` (`PowerMenuDump.java:72-73`) already does.
- **Risk**: **HIGH RISK** (touches lock-screen bouncer scan, PIN tap tracking, pencil search, and power-menu scan). Why it is still safe: `recycleQuietly()` swallows any `IllegalStateException` (double-recycle), and we strictly recycle only nodes created inside the current method after all reads (`getText`, `getBoundsInScreen`, `performAction`) complete, never recycling a node still held by a caller or returned (like `findPencilFull`'s `AccessibilityNodeInfo.obtain(n)`). What could break: recycling a node while a reference to it is still used later in the same method would throw `IllegalStateException: Cannot perform this action on a sealed/recycled instance`—avoided by keeping `recycleAll`/`recycleQuietly` in `finally` blocks and checking `ret != orig` around `clickableAncestor`.
- **How to verify**: Run the full emulator gate (`tools/gate.sh`, especially lock screen, PIN unlock, power menu, pencil cover, and wallpaper picker sections) and verify zero `IllegalStateException` entries in logcat; on tablet, compare minor GC counts (`dumpsys meminfo com.tj.launcher` / `adb logcat -s art`) during a 5-minute lock/unlock + power-menu session.
- **Already covered?**: No. `PowerMenuDump.walk()` (`PowerMenuDump.java:73`) and `rst` in `evaluateScan` (`:4119`) already recycle properly, showing the codebase intends to recycle nodes on API 29, but the remaining ~12 call sites were missed.

---

## F6 — `TjAccessibilityService` teardown gaps in `onUnbind()` and `onDestroy()`

- **Type**: bug / battery / leak
- **Where**: `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:3982-3983, 4005`
- **What happens now**:
```java
// TjAccessibilityService.java:3982-3983 (onUnbind)
@Override public boolean onUnbind(android.content.Intent i) { instance = null; try { handler.removeCallbacks(quietLook); quietNow = false; } catch (Throwable ignored) { } ... try { ((android.hardware.SensorManager) getSystemService(SENSOR_SERVICE)).unregisterListener(sensorListener); motionOn = false; } catch (Throwable ignored) { } return super.onUnbind(i); }

// TjAccessibilityService.java:4005 (onDestroy)
@Override public void onDestroy() { instance = null; try { handler.removeCallbacks(quietLook); quietNow = false; } catch (Throwable ignored) { } VpnOff.unwatch(this); try { AnimationSpeedup.syncNow(this, "helper destroyed"); } catch (Throwable t) { Log.e(TAG, "animation sync failed", t); } cancelPatchWork(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); picker().remove("destroyed"); stopPatchWatch(); stopLockNumber(); stopRadioGuard(); stopTileGuard(); removeHotspot(); super.onDestroy(); }
```
1. `onDestroy()` omits `SensorManager.unregisterListener(sensorListener)` (present in `onUnbind()`), so if Android destroys the service without calling `onUnbind()` (or if `sensorListener` was re-registered), the 50 Hz `SENSOR_DELAY_GAME` accelerometer listener stays registered for the lifetime of the launcher process **[Verified in code]**.
2. Neither `onUnbind()` nor `onDestroy()` calls `handler.removeCallbacksAndMessages(null)`, leaving pending delayed runnables (`layerRefresh`, `lockEval`, `lockPrepareLater`, `recheck`, `qsMemRun`, `reconcileAfterGap`, `lockQuietNow`, `quietReadBack`, `radioRecheck`, `sfTick`, etc.) able to fire after the service is torn down **[Verified in code]**.
- **Why it matters on THIS tablet**: Because `TjAccessibilityService` lives in the same process as the home screen (`com.tj.launcher`), the process stays alive even if the user disables accessibility or Android restarts the service. A leaked 50 Hz accelerometer listener keeps the sensor hub active continuously, draining battery; stale `Handler` callbacks firing on a dead `Service` instance can re-add overlays or re-start timers **[Reasoned]**. Estimated gain: prevents rare but severe battery drain and post-teardown ghost callbacks **[Reasoned]**.
- **Proposed change**:
```diff
--- a/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
+++ b/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
@@ -3980,7 +3980,7 @@ public class TjAccessibilityService extends AccessibilityService {
     @Override public void onInterrupt() { scrimTeardown(); removeHotspot(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); removeLockNumber(); picker().remove("interrupted"); try { stopShotWatch(); handler.removeCallbacks(shotIngest); handler.removeCallbacks(autoShot); handler.removeCallbacks(shotEnd); Features.setString(this, PatchShot.CAL_UNTIL_KEY, "0"); } catch (Throwable ignored) { } }
 
     @Override public boolean onUnbind(android.content.Intent i) { instance = null; try { handler.removeCallbacks(quietLook); quietNow = false; } catch (Throwable ignored) { } LockLog.add(this, "SERVICE", "unbound"); VpnOff.unwatch(this); AnimationSpeedup.forgetGrant(); try { AnimationSpeedup.syncNow(this, "helper unbound"); } catch (Throwable t) { Log.e(TAG, "animation sync failed", t); }   // BF1: the helper is what hears the screen go off: without it the animations are real again
-        cancelPatchWork(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); picker().remove("unbound"); stopPatchWatch(); stopLockNumber(); stopRadioGuard(); stopTileGuard(); removeHotspot(); try { ((android.hardware.SensorManager) getSystemService(SENSOR_SERVICE)).unregisterListener(sensorListener); motionOn = false; } catch (Throwable ignored) { } return super.onUnbind(i); }
+        cancelPatchWork(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); picker().remove("unbound"); stopPatchWatch(); stopLockNumber(); stopRadioGuard(); stopTileGuard(); removeHotspot(); try { ((android.hardware.SensorManager) getSystemService(SENSOR_SERVICE)).unregisterListener(sensorListener); motionOn = false; } catch (Throwable ignored) { } handler.removeCallbacksAndMessages(null); return super.onUnbind(i); }
@@ -4002,7 +4002,7 @@ public class TjAccessibilityService extends AccessibilityService {
         } catch (Throwable ignored) { }
     }
 
-    @Override public void onDestroy() { instance = null; try { handler.removeCallbacks(quietLook); quietNow = false; } catch (Throwable ignored) { } VpnOff.unwatch(this); try { AnimationSpeedup.syncNow(this, "helper destroyed"); } catch (Throwable t) { Log.e(TAG, "animation sync failed", t); } cancelPatchWork(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); picker().remove("destroyed"); stopPatchWatch(); stopLockNumber(); stopRadioGuard(); stopTileGuard(); removeHotspot(); super.onDestroy(); }
+    @Override public void onDestroy() { instance = null; try { handler.removeCallbacks(quietLook); quietNow = false; } catch (Throwable ignored) { } VpnOff.unwatch(this); try { AnimationSpeedup.syncNow(this, "helper destroyed"); } catch (Throwable t) { Log.e(TAG, "animation sync failed", t); } cancelPatchWork(); removeOverlay(); removePatch(); removePencil(); hideResetCover(); curtainStop(); picker().remove("destroyed"); stopPatchWatch(); stopLockNumber(); stopRadioGuard(); stopTileGuard(); removeHotspot(); try { ((android.hardware.SensorManager) getSystemService(SENSOR_SERVICE)).unregisterListener(sensorListener); motionOn = false; } catch (Throwable ignored) { } handler.removeCallbacksAndMessages(null); super.onDestroy(); }
```
- **Risk**: medium (teardown only). What could break: `onUnbind` / `onDestroy` only run when the accessibility service is disabled or restarted by the OS. `removeCallbacksAndMessages(null)` cancels only pending messages on this service's private `handler` (`Looper.getMainLooper()`), not other handlers on the main looper. Verify that no post-unbind cleanup relies on a delayed `handler.postDelayed` (confirmed: `AnimationSpeedup.syncNow` runs synchronously before this line).
- **How to verify**: Toggle the accessibility service OFF and back ON in Settings on the tablet/emulator; verify via `adb shell dumpsys sensorservice` that `com.tj.launcher` has zero active accelerometer listeners while off, and that re-enabling restores normal behavior cleanly.
- **Already covered?**: No.

---

## F7 — `TjAccessibilityService.lockRadiosCheck()` data race on `lqLastWrite` / `lqWrites`

- **Type**: bug (concurrency)
- **Where**: `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:3892, 3928-3950`
- **What happens now**:
```java
// TjAccessibilityService.java:3892
private long lqLastWrite = 0; private int lqWrites = 0;

// TjAccessibilityService.java:3932-3946
new Thread(new Runnable() { @Override public void run() {
    try {
        if (!LockQuiet.anyRadioOn(app)) return;
        final long now = System.currentTimeMillis();
        final long delay = LockQuiet.retryDelayMs(true, true, false, now, lqLastWrite, lqWrites);
        handler.post(new Runnable() { @Override public void run() {
            try {
                if (delay < 0) { Log.i(TAG, "LOCKRADIOS gave up for this lock: " + lqWrites + " switch-offs spent"); return; }
                if (delay > 0) { handler.removeCallbacks(radioRecheck); handler.postDelayed(radioRecheck, delay + 100); return; }
                lqLastWrite = now; lqWrites++;
```
`lqLastWrite` (a non-volatile 64-bit `long`, which is not even guaranteed atomic on 32-bit armv7!) and `lqWrites` are read on the `tj-lock-radios-check` worker thread (`:3936`) and mutated on the main thread (`:3941`, `:2114`, `:2182`).
- **Why it matters on THIS tablet**:
  1. On **32-bit armv7**, non-volatile `long` reads/writes can tear (word tearing between upper and lower 32 bits) under JMM **[Verified in code / JLS §17.7]**.
  2. When Wi-Fi and Bluetooth state broadcasts arrive close together while locked, two `tj-lock-radios-check` threads can both read the old `lqLastWrite`/`lqWrites`, both compute `delay == 0`, and both post to `handler`—spawning duplicate `tj-lock-radios` threads and double-incrementing `lqWrites` **[Verified in code]**.
  Estimated gain: eliminates a real 32-bit race and duplicate radio-off calls on lock; zero runtime cost **[Reasoned]**.
- **Proposed change**:
Compute `delay` on the main thread inside `handler.post` right before updating `lqLastWrite`/`lqWrites` (so both fields become strictly main-thread-confined):
```diff
--- a/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
+++ b/app/src/main/java/com/tj/launcher/TjAccessibilityService.java
@@ -3932,12 +3932,13 @@ public class TjAccessibilityService extends AccessibilityService {
             new Thread(new Runnable() { @Override public void run() {   // the radio state reads are binder calls
                 try {
                     if (!LockQuiet.anyRadioOn(app)) return;
-                    final long now = System.currentTimeMillis();
-                    final long delay = LockQuiet.retryDelayMs(true, true, false, now, lqLastWrite, lqWrites);
                     handler.post(new Runnable() { @Override public void run() {
                         try {
+                            if (!keyguardLockedFast() || !LockQuiet.enabled(app) || CrashGuard.automationOff(app)) return;
+                            long now = System.currentTimeMillis();
+                            long delay = LockQuiet.retryDelayMs(true, true, false, now, lqLastWrite, lqWrites);
                             if (delay < 0) { Log.i(TAG, "LOCKRADIOS gave up for this lock: " + lqWrites + " switch-offs spent"); return; }
                             if (delay > 0) { handler.removeCallbacks(radioRecheck); handler.postDelayed(radioRecheck, delay + 100); return; }
                             lqLastWrite = now; lqWrites++;
```
*(Bonus: re-checking `keyguardLockedFast()` inside `handler.post` also closes the small window where the user unlocked while `anyRadioOn()` was running on the worker thread.)*
- **Risk**: low. Purely moves a trivial arithmetic call (`LockQuiet.retryDelayMs`) onto the main thread where `lqLastWrite`/`lqWrites` are already owned. Does not touch PIN pad, keyguard, or overlays.
- **How to verify**: Run `LockQuietTest`; on device, toggle Wi-Fi and BT on while locked and confirm logcat shows single serialized `LOCKRADIOS` entries respecting `MIN_GAP_MS`.
- **Already covered?**: No.

---

## F8 — `QuickstepUsage.resumedEvents()` uses O(N²) `ArrayList.remove(0)` + `Long` boxing, and runs on the main thread during Home/Recents press in DL1 Quiet mode

- **Type**: CPU / speed
- **Where**: `app/src/main/java/com/tj/launcher/QuickstepUsage.java:105-116`, `app/src/main/java/com/tj/launcher/TjAccessibilityService.java:642, 1915-1925, 1979`
- **What happens now**:
```java
// QuickstepUsage.java:105-116
java.util.ArrayList<Long> t = new java.util.ArrayList<>(); java.util.ArrayList<String> p = new java.util.ArrayList<>(), k = new java.util.ArrayList<>();
boolean overflow = false;
UsageEvents.Event e = new UsageEvents.Event();
while (ev.hasNextEvent()) {
    ev.getNextEvent(e);
    if (e.getEventType() != RESUMED || e.getPackageName() == null) continue;
    if (t.size() >= RESUMED_MAX) { t.remove(0); p.remove(0); k.remove(0); overflow = true; }
    t.add(e.getTimeStamp()); p.add(e.getPackageName()); k.add(e.getClassName());
}
```
And in `TjAccessibilityService.java:642` (`ACTION_CLOSE_SYSTEM_DIALOGS`, on Home or Recents press) -> `quietFold()` (`:1979`) -> `QuickstepUsage.resumedEvents()` (`:1915`) -> `isLaunchable()` (`:1925`), this Binder query + event loop runs **synchronously on the main thread** whenever the service is in DL1 Quiet mode.
- **Why it matters on THIS tablet**:
  1. Over a long unlocked stretch with >400 `ACTIVITY_RESUMED` events (`RESUMED_MAX = 400`), every event past 400 shifts three 400-element arrays (`System.arraycopy` x 3) and boxes a `Long` **[Verified in code]**. Replacing the three `ArrayList`s with fixed-size primitive/String ring buffers (`long[RESUMED_MAX]`, `String[RESUMED_MAX]`, `String[RESUMED_MAX]`) eliminates all `remove(0)` shifting and `Long` boxing.
  2. Calling `UsageStatsManager.queryEvents()` synchronously on the main thread inside `ACTION_CLOSE_SYSTEM_DIALOGS` adds Binder IPC + IPC parceling right when the user presses Home or Recents **[Verified in code]**. Estimated gain: ~1–5 ms saved on Home/Recents press during quiet stretches (more if `UsageStatsService` is busy writing stats to eMMC) **[Reasoned]**, **[Needs device]**.
- **Proposed change**:
First, replace the `ArrayList`s in `QuickstepUsage.resumedEvents()` with a zero-boxing circular buffer:
```diff
--- a/app/src/main/java/com/tj/launcher/QuickstepUsage.java
+++ b/app/src/main/java/com/tj/launcher/QuickstepUsage.java
@@ -102,18 +102,25 @@ public final class QuickstepUsage {
             if (um == null) return null;
             UsageEvents ev = um.queryEvents(Math.max(fromMs, toMs - UsageGap.MAX_LOOKBACK_MS), toMs);
             if (ev == null) return null;
-            java.util.ArrayList<Long> t = new java.util.ArrayList<>(); java.util.ArrayList<String> p = new java.util.ArrayList<>(), k = new java.util.ArrayList<>();
+            long[] ringT = new long[RESUMED_MAX];
+            String[] ringP = new String[RESUMED_MAX], ringK = new String[RESUMED_MAX];
+            int head = 0, count = 0;
             boolean overflow = false;
             UsageEvents.Event e = new UsageEvents.Event();
             while (ev.hasNextEvent()) {
                 ev.getNextEvent(e);
                 if (e.getEventType() != RESUMED || e.getPackageName() == null) continue;
-                if (t.size() >= RESUMED_MAX) { t.remove(0); p.remove(0); k.remove(0); overflow = true; }   // the end of the stretch decides what is remembered: keep the newest, say that older ones are gone
-                t.add(e.getTimeStamp()); p.add(e.getPackageName()); k.add(e.getClassName());
+                int slot = (head + count) % RESUMED_MAX;
+                ringT[slot] = e.getTimeStamp(); ringP[slot] = e.getPackageName(); ringK[slot] = e.getClassName();
+                if (count < RESUMED_MAX) count++; else { head = (head + 1) % RESUMED_MAX; overflow = true; }
             }
-            long[] times = new long[t.size()];
-            for (int i = 0; i < times.length; i++) times[i] = t.get(i);
-            return new Resumed(times, p.toArray(new String[0]), k.toArray(new String[0]), overflow);
+            long[] times = new long[count];
+            String[] pkgs = new String[count], clss = new String[count];
+            for (int i = 0; i < count; i++) {
+                int idx = (head + i) % RESUMED_MAX;
+                times[i] = ringT[idx]; pkgs[i] = ringP[idx]; clss[i] = ringK[idx];
+            }
+            return new Resumed(times, pkgs, clss, overflow);
         } catch (Throwable t) { return null; }
     }
 }
```
*(Optional follow-up: for the `ACTION_CLOSE_SYSTEM_DIALOGS` caller in `TjAccessibilityService.java:642`, only run `quietFold()` asynchronously on a background thread—or skip it on `homekey` if `quietFold` already runs on `SCREEN_OFF` / `USER_PRESENT` / `reconcileAfterGap`—verify against `QuietRulesTest` before changing when `quietFold` fires.)*
- **Risk**: low (for the ring-buffer change in `QuickstepUsage.java`). Output arrays (`times`, `pkgs`, `clss`, `overflow`) are bit-for-bit identical in order and content. What could break: off-by-one in ring wraparound if `count == RESUMED_MAX`—easily covered by a unit test.
- **How to verify**: Run `QuickstepUsageTest` and add a test case with `RESUMED_MAX + 50` events verifying exact tail order and `overflow == true`.
- **Already covered?**: No. `DL1` introduced `quietFold` in v0.9.27; `DQ1` noted `quietLook` one-shot looks but did not audit `QuickstepUsage.resumedEvents()`.

---

## F9 — `ShellServer.runShell()` never reaps child processes (`pr.waitFor()`) and races on `StringBuilder` after timeout

- **Type**: bug / RAM
- **Where**: `app/src/main/java/com/tj/launcher/ShellServer.java:291-304`
- **What happens now**:
```java
// ShellServer.java:291-304
private static String runShell(String sh, long timeoutMs) {
    try {
        Process pr = new ProcessBuilder("/system/bin/sh", "-c", sh).redirectErrorStream(true).start();
        final StringBuilder sb = new StringBuilder();
        final BufferedReader r = new BufferedReader(new InputStreamReader(pr.getInputStream()));
        Thread t = new Thread(new Runnable() { @Override public void run() {
            try { String l; while ((l = r.readLine()) != null) { if (sb.length() < 60_000) sb.append(l).append('\n'); } } catch (Throwable ignored) { }
        } });
        t.start();
        t.join(timeoutMs);
        if (t.isAlive()) { pr.destroy(); sb.append("(cut off after ").append(timeoutMs / 1000).append(" s)\n"); }
        return sb.toString();
    } catch (Throwable e) { return "(failed: " + e + ")\n"; }
}
```
1. `pr.waitFor()` is never called, and `r.close()` is never called in a `finally` block. On Linux/Android, child `/system/bin/sh` processes remain zombies and pipe FDs stay open until GC finalizes `UNIXProcess`.
2. When `t.join(timeoutMs)` times out (`t.isAlive()`), the caller thread calls `sb.append(...)` and `sb.toString()` concurrently with thread `t` still appending to the unsynchronized `StringBuilder` (`sb`), which can throw `ArrayIndexOutOfBoundsException` or corrupt the output buffer **[Verified in code]**.
- **Why it matters on THIS tablet**: `ShellServer` is a long-lived `app_process` JVM started over adb. Over days of `PROCPKGS`, `LISTTASKS`, `NOTIFPKGS`, and `PROBE` commands, unclosed pipe FDs and unreaped child processes waste FD table entries and kernel task_struct memory until GC runs **[Reasoned]**. Estimated gain: prevents FD/zombie accumulation and rare timeout crashes in the helper process **[Reasoned]**.
- **Proposed change**:
```diff
--- a/app/src/main/java/com/tj/launcher/ShellServer.java
+++ b/app/src/main/java/com/tj/launcher/ShellServer.java
@@ -291,15 +291,20 @@ public final class ShellServer {
     private static String runShell(String sh, long timeoutMs) {
+        Process pr = null;
         try {
-            Process pr = new ProcessBuilder("/system/bin/sh", "-c", sh).redirectErrorStream(true).start();
-            final StringBuilder sb = new StringBuilder();
+            pr = new ProcessBuilder("/system/bin/sh", "-c", sh).redirectErrorStream(true).start();
+            final StringBuffer sb = new StringBuffer();
             final BufferedReader r = new BufferedReader(new InputStreamReader(pr.getInputStream()));
             Thread t = new Thread(new Runnable() { @Override public void run() {
-                try { String l; while ((l = r.readLine()) != null) { if (sb.length() < 60_000) sb.append(l).append('\n'); } } catch (Throwable ignored) { }
+                try { String l; while ((l = r.readLine()) != null) { if (sb.length() < 60_000) sb.append(l).append('\n'); } }
+                catch (Throwable ignored) { }
+                finally { try { r.close(); } catch (Throwable ignored) { } }
             } });
             t.start();
             t.join(timeoutMs);
-            if (t.isAlive()) { pr.destroy(); sb.append("(cut off after ").append(timeoutMs / 1000).append(" s)\n"); }
+            if (t.isAlive()) { pr.destroy(); t.join(500); sb.append("(cut off after ").append(timeoutMs / 1000).append(" s)\n"); }
+            else { try { pr.waitFor(); } catch (InterruptedException ignored) { } }
             return sb.toString();
         } catch (Throwable e) { return "(failed: " + e + ")\n"; }
+        finally { if (pr != null) try { pr.destroy(); } catch (Throwable ignored) { } }
     }
```
- **Risk**: low. Runs only inside the optional adb shell helper (`ShellServer`), never in the launcher or accessibility service. Switching `StringBuilder` to `StringBuffer` makes concurrent `append`/`toString` safe; `finally` ensures `r.close()` and `pr.destroy()`.
- **How to verify**: Start `ShellServer` on device/emulator, run `LISTTASKS` / `PROCPKGS` / `PROBE` repeatedly, and check `ls /proc/$(pidof app_process)/fd | wc -l` and `ps -A | grep Z` stay flat with zero zombies.
- **Already covered?**: No.

---

# Feature ideas

- **Pure-JVM protocol/chunking guard test for `ShellHelper`**: Adding a tiny package-private `static List<String> chunkCommands(String verb, Collection<?> items, int maxPerLine)` helper used by both `removeTasks()` and `forceStop()` costs zero runtime CPU/RAM/battery, removes duplicated chunking code, and lets `ShellProtocolTest` verify both commands stay under `MAX_PACKAGES` in CI.

# Things I checked and found fine

- **`HiddenAppsActivity.java`**: Properly calls `bg.shutdownNow()` and `ui.removeCallbacksAndMessages(null)` in `onDestroy()`.
- **`EntranceWatcher.java` & `BatterySaverGuard.java`**: `start()` is `synchronized` and idempotent per process (`if (observer != null) return;`), so observers are never double-registered.
- **`SsPagesSound.java` & `SsPagesBattery.java`**: Both `Audio.shutdown()` (`thread.quitSafely()`) and `unregisterReceiver`/`unregisterContentObserver` are properly wired in page stop/teardown; `Audio` uses `getApplicationContext()` so `Ringtone` samples never leak the `Activity`.
- **`SettingsSpoof.java`**: Uses a dedicated `BG_LOCK` so `syncSoon()` on the unlock path never blocks on `syncNow()`'s PackageManager binder call, and `CI1 (G1)` avoids redundant full Launcher3 reloads when the model is already consistent.
- **`HomeCurtain.java`**: Avoids calling `Bitmap.recycle()` on cached bitmaps that may still be drawn by a live cover view, and drops the cache on real memory pressure (`onTrimMemory`). (Considered `RGB_565` to halve its ~2.46 MB RAM, but rejected under Hard Rule 1 because 5-6-5 gradient banding on smooth wallpapers could be visible.)
- **`VpnOff.java`**: Uses a `HandlerThread`, `ConnectivityManager.NetworkCallback`, and an `uptimeMillis`-based 30 s backstop (which pauses in deep sleep)—already justified in `DP1`/`A11Y_COST_2026-12-03.md` for API 29 VPNs that exclude the launcher.
- **`Mode.recordHomePress()`**: Already in-memory only (`BY1a A3`); zero disk I/O on Home press.
- **`TjApplication.onCreate()`**: Properly guarded by main-process check and defers heavy work off the main thread.
- **`launcher3/` custom hooks**: Checked all `com.tj.launcher.*` call sites across `Launcher.java`, `AppFilter.java`, `IconCache.java`, `LoaderTask.java`, `PackageUpdatedTask.java`, `WallpaperOffsetInterpolator.java`, `OptionsPopupView.java`, `ScrimView.java`, `BaseDraggingActivity.java`, `DeviceProfile.java`, and `Hotseat.java`—all are minimal, non-allocating hooks consistent with `launcher3/PATCHES.md`.

# Files I read

- **Docs & prior audits (full)**: `BRIEF.md`, `launcher3/PATCHES.md`, `research/DQ1_AUDIT_2026-12-11.md`, `research/A11Y_COST_2026-12-03.md`, `research/DA1_PERF_PROBE_2026-11-27.md`, `research/CW1_FINDINGS_2026-11-22.md`, plus `DA1`/`DE1`/`DF1`/`DG1`/`DP1`/`DQ1` entries in `TASKS.md`.
- **Custom launcher sources (full)**: `HiddenAppsActivity.java`, `EntranceWatcher.java`, `PowerMenuDump.java`, `QuickstepUsage.java`, `ShellHelper.java`, `ShellServer.java`, `VpnOff.java`, `TjApplication.java`, `TjHooks.java`, `RouterActivity.java`, `Features.java`, `Mode.java`, `UsageGap.java`, `HomeCurtain.java`, `HomeProfile.java`, `RecentsFilter.java`, `PickerGuard.java`, `LockQuiet.java`, `SettingsSpoof.java`.
- **Custom launcher sources (targeted sections & static scans)**: `TjAccessibilityService.java` (lines 60–720, 1730–2000, 2870–2905, 3130–3348, 3800–3875, 3920–4150, 4285–4390, 4445–4505, 4745–4820, 5770–5870, plus repo-wide grep for bitmaps, node getters/recycles, receivers, observers, threads, timers, and `SharedPreferences` commits), `BatterySaverGuard.java`, `ShellProtocol.java`, `ReturnReset.java`, `StockForceStop.java`, `VpnOffRules.java`, `AnimationSpeedup.java`, `SsPagesSound.java` (lifecycle/audio thread), `SsPagesBattery.java`, `SsPagesStorage.java`, `ControlActivity.java`, `SetupActivity.java`.
- **Launcher3 fork & tests (targeted)**: All `com.tj.launcher` hook call sites in `launcher3/src/`, `launcher3/go/`, `launcher3/iconloaderlib/`, plus `PowerMenuDumpTest.java` and `QuickstepUsageTest.java`.
- **Not reviewed (out of scope or untouched)**: `eleven/`, `phoneguide/`, `testnotifier/`, `wallpaperpicker/` (unmodified AOSP), and UI-only `SsPages*` layout builders beyond lifecycle/threading scans.
