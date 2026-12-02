package org.lineageos.eleven;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

/**
 * GUARD for TASKS DH1 (Tj, 2026-12-02: "the music app crashes every time I try to use the playlist feature such as making or opening a playlist").
 *
 * Plain JVM test (reads the sources, like NoAlbumArtGuardTest), so it runs in every release. The real behaviour is tested with the REAL fragments and dialogs by the opt-in
 * Robolectric suite in src/uiTest (bash tools/gradle.sh :eleven:testDebugUnitTest -PelevenUi=true; eleven/CHANGES.md section 6).
 */
public class PlaylistGuardTest {

    private static File module() {
        if (new File("src/main/java").isDirectory()) return new File(".");
        if (new File("eleven/src/main/java").isDirectory()) return new File("eleven");
        throw new AssertionError("cannot find the eleven module from " + new File(".").getAbsolutePath());
    }

    private static String code(File f) throws IOException {
        final String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        return s.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("(?m)//.*$", " ");
    }

    private static void walk(File d, List<File> out) {
        final File[] kids = d.listFiles();
        if (kids == null) return;
        for (File k : kids) {
            if (k.isDirectory()) walk(k, out);
            else if (k.getName().endsWith(".java")) out.add(k);
        }
    }

    /** The text of the first method with this header, from its opening brace to its matching closing brace; null when there is none. */
    private static String body(String code, String header) {
        final int at = code.indexOf(header);
        if (at < 0) return null;
        final int open = code.indexOf('{', at);
        int depth = 0;
        for (int i = open; i < code.length(); i++) {
            final char c = code.charAt(i);
            if (c == '{') depth++;
            else if (c == '}' && --depth == 0) return code.substring(open, i + 1);
        }
        return null;
    }

    /**
     * androidx.loader calls onCreateLoader() INSIDE initLoader(), and the callbacks of these screens use views that the setup methods find. A screen that starts its loader first
     * dies with a NullPointerException when it opens (upstream's PlaylistDetailFragment did: every playlist). So in every fragment's onViewCreated() the loader starts last.
     */
    @Test
    public void everyScreenStartsItsLoaderAfterItsViewsAreSetUp() throws IOException {
        final List<File> files = new ArrayList<>();
        walk(new File(module(), "src/main/java/org/lineageos/eleven/ui/fragments"), files);
        assertTrue("no fragments found: the guard would pass on nothing", files.size() > 10);
        int checked = 0;
        for (File f : files) {
            final String code = code(f);
            final String body = body(code, "void onViewCreated()");
            if (body == null) continue;
            final int loader = body.indexOf("initLoader(");
            if (loader < 0) continue;
            checked++;
            final Matcher m = Pattern.compile("\\bsetup\\w*\\s*\\(").matcher(body);
            while (m.find()) {
                assertTrue(f.getName() + ".onViewCreated() calls " + m.group() + " AFTER initLoader(): the loader callbacks would run before the views exist",
                        m.start() < loader);
            }
        }
        assertTrue("expected the detail screens (album, artist, playlist) to be checked, got " + checked, checked >= 3);
    }

    /** The name of a playlist is user text: it must reach the media provider as a bound argument, never pasted into the SQL (a name with an apostrophe broke the statement). */
    @Test
    public void playlistNamesAreNeverPastedIntoSql() throws IOException {
        final String code = code(new File(module(), "src/main/java/org/lineageos/eleven/utils/MusicUtils.java"));
        final String create = body(code, "public static long createPlaylist(");
        assertTrue("createPlaylist not found", create != null);
        assertFalse("the playlist name is pasted into a selection again", Pattern.compile("=\\s*'\"\\s*\\+").matcher(create).find());
        assertTrue("createPlaylist must pass the name as a selection argument", create.contains("new String[]{name}"));
    }

    /** A provider that refuses a playlist change must not end the app: every write in MusicUtils is answered with a message. */
    @Test
    public void playlistWritesAreAnsweredWithAMessageNotACrash() throws IOException {
        final String code = code(new File(module(), "src/main/java/org/lineageos/eleven/utils/MusicUtils.java"));
        for (String header : new String[]{"public static long createPlaylist(", "public static void clearPlaylist(",
                "public static void addToPlaylist(", "public static void removeFromPlaylist("}) {
            final String b = body(code, header);
            assertTrue(header + " not found", b != null);
            assertTrue(header + " must catch the provider's exception and call playlistFailed", b.contains("catch (final RuntimeException") && b.contains("playlistFailed("));
        }
    }
}
