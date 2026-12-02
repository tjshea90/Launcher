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
}
