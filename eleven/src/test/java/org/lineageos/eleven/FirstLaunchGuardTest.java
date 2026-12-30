package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Test;

/**
 * GUARD for TASKS DJ1a (Tj, 2026-12-02: "the first time I opened it, the app crashed. But it works
 * after the first crash"). On a fresh install the storage permission is not granted yet:
 * HomeActivity asks and skips init() (no layout) until the answer comes. Upstream still bound the
 * playback service in onStart, so isInitialized() was already true in onResume and
 * updatePlaybackControls() hit null views.
 *
 * Plain JVM test (reads the sources) so it runs in every release. The real behaviour is tested
 * with the real activity by src/uiTest/.../FirstLaunchTest (opt-in Robolectric suite,
 * eleven/CHANGES.md section 6).
 */
public class FirstLaunchGuardTest {

    private static File module() {
        if (new File("src/main/java").isDirectory()) return new File(".");
        if (new File("eleven/src/main/java").isDirectory()) return new File("eleven");
        throw new AssertionError("cannot find the eleven module from " + new File(".").getAbsolutePath());
    }

    private static String code(String relative) throws IOException {
        final File f = new File(module(), "src/main/java/org/lineageos/eleven/ui/activities/" + relative);
        final String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        return s.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("(?m)//.*$", " ");
    }

    private static String any(String relativeToEleven) throws IOException {
        final File f = new File(module(), "src/main/java/org/lineageos/eleven/" + relativeToEleven);
        final String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        return s.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("(?m)//.*$", " ");
    }

    private static String body(String code, String header) {
        final int at = code.indexOf(header);
        assertTrue("method not found: " + header, at >= 0);
        final int open = code.indexOf('{', at);
        int depth = 0;
        for (int i = open; i < code.length(); i++) {
            final char c = code.charAt(i);
            if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return code.substring(open, i + 1);
        }
        throw new AssertionError("unbalanced braces after " + header);
    }

    private static String squash(String s) {
        return s.replaceAll("\\s+", " ");
    }

    /** The service is bound (and the receiver registered) in ONE place, and only once the screen exists. */
    @Test
    public void theServiceIsOnlyBoundAfterTheScreenExists() throws IOException {
        final String base = code("BaseActivity.java");
        assertEquals("bindToService must appear once, inside attachToPlayback()", 1,
                base.split("bindToService\\(", -1).length - 1);
        assertTrue(squash(body(base, "private void attachToPlayback()")).contains("bindToService("));

        final String onStart = squash(body(base, "protected void onStart()"));
        assertFalse("onStart must not bind directly", onStart.contains("bindToService("));
        assertTrue("onStart attaches only when the screen exists",
                onStart.contains("if (mUiReady) { attachToPlayback(); }"));

        final String init = squash(body(base, "protected void init("));
        assertTrue("init() attaches when the permission answer came after onStart",
                init.contains("mUiReady = true; if (mStarted) { attachToPlayback(); }"));
    }

    /** onResume and getCurrentPanel() trust isInitialized(): it must mean "views exist". */
    @Test
    public void isInitializedMeansTheViewsExist() throws IOException {
        final String base = squash(code("BaseActivity.java"));
        assertTrue(base.contains("public boolean isInitialized() { return mUiReady && mToken != null; }"));
        assertNotNull(body(code("BaseActivity.java"), "public void onServiceConnected("));
    }

    /** Things that run while the permission dialog is up. */
    @Test
    public void nothingTouchesMissingViewsWhileWaitingForThePermission() throws IOException {
        final String sliding = code("SlidingPanelActivity.java");
        assertTrue("blur recreate only after init() read the preference",
                squash(body(sliding, "protected void onResume()")).contains("if (isUiReady())"));
        final String back = squash(body(sliding, "public void onBackPressed()"));
        assertTrue("back with no screen just leaves", back.contains("case None:"));

        final String home = squash(body(code("HomeActivity.java"), "protected void onNewIntent("));
        assertTrue("a new intent before init() is kept for init()",
                home.contains("if (!isUiReady()) { setIntent(intent); return; }"));
    }

    /**
     * TASKS DJ1b, the whole-app pass: things found with the Robolectric tour (src/uiTest) that a
     * plain source scan can keep in place for every release.
     */
    @Test
    public void theServiceStaysQuietWithoutThePermission() throws IOException {
        final String svc = any("MusicPlaybackService.java");
        assertTrue("no binder to a half-built service",
                squash(body(svc, "public IBinder onBind(")).contains("return mReadGranted ? mBinder : null;"));
        final String start = squash(body(svc, "public int onStartCommand("));
        assertTrue("a start without the permission stops itself before touching anything",
                start.indexOf("if (!mReadGranted) { stopSelf(startId); return START_NOT_STICKY; }")
                        < start.indexOf("handleCommandIntent("));
    }

    @Test
    public void queueCallsCannotIndexPastTheList() throws IOException {
        final String svc = any("MusicPlaybackService.java");
        assertTrue(squash(body(svc, "public void setQueuePosition(")).contains("index >= mPlaylist.size()"));
        final String open = squash(body(svc, "public void open("));
        assertTrue("an empty list opens nothing", open.contains("list.length == 0"));
        assertTrue("a position past the end starts at the top", open.contains("position >= mPlaylist.size()"));
        assertTrue(squash(body(svc, "public void moveQueueItem(")).contains("index1 < 0 || index2 < 0"));
        final String rm = squash(body(svc, "private int removeTracksInternal("));
        assertFalse("the range clamps must not be chained with else-if", rm.contains("} else if (first < 0)"));
        assertTrue(rm.contains("if (first < 0) { first = 0; } if (last >= mPlaylist.size())"));
    }

    @Test
    public void screensTolerateAMissingServiceAndAnInterruptedPermissionDialog() throws IOException {
        final String utils = any("utils/MusicUtils.java");
        assertTrue("clearQueue with no service connected",
                squash(body(utils, "public static void clearQueue()")).contains("if (service == null) { return; }"));
        final String settings = any("ui/activities/SettingsActivity.java");
        assertTrue("shake switch with no service", squash(settings).contains("if (mService != null) { try { mService.setShakeToPlayEnabled("));
        assertTrue("an interrupted record-audio request answers with empty arrays",
                squash(body(settings, "public void onRequestPermissionsResult(")).contains("permissions.length == 0 || grantResults.length == 0"));
        assertTrue("an interrupted storage request is not 'granted'",
                squash(body(code("HomeActivity.java"), "public void onRequestPermissionsResult(")).contains("if (grantResults.length == 0) { return; }"));
    }

    /** AH9 F14: the play button's 0.5 s timer must not run while the screen is not visible. */
    @Test
    public void thePlayButtonsTimerRestsWhileTheScreenIsNotVisible() throws IOException {
        final String base = code("BaseActivity.java");
        assertTrue(squash(body(base, "protected void onStart()")).contains("mPlayPauseProgressButton.resume();"));
        assertTrue(squash(body(base, "protected void onStop()")).contains("mPlayPauseProgressButton.pause();"));
        final String button = any("widgets/PlayPauseProgressButton.java");
        assertTrue(squash(body(button, "public void resume()")).contains("mPaused = false; onStateChanged();"));
    }
}
