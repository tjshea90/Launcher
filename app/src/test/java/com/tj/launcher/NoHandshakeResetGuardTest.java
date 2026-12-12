package com.tj.launcher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Test;

/**
 * HS2 (Tj, 2026-12-12, permanent): v0.9.33's one-time "switch the lock-screen Double erase on at install" (HS1, class HandshakeReset) was a ONE-TIME fix.
 * Tj: "make all future versions ignore the last version update ... I don't want any future versions to do this." It was removed after v0.9.33; this test keeps it out.
 * An update must never switch an unlock method on (or off) by itself: what Tj stored in Launcher control is what applies.
 * Tj, 2026-12-12 18:59Z (verbatim): "Ensure that if i already had the double erase turned on, new versions don't turn it off. They just shouldn't automatically turn it on"
 * So both directions are guarded: no code path writes an unlock-method switch except Tj's own toggle in Launcher control, and a stored ON keeps the double erase selected.
 */
public class NoHandshakeResetGuardTest {
    @Test public void theOneTimeResetClassIsGone() {
        try {
            Class.forName("com.tj.launcher.HandshakeReset");
            fail("HandshakeReset is back: v0.9.33's one-time double erase reset must not return (TASKS HS2, CLAUDE.md)");
        } catch (ClassNotFoundException expected) { /* good */ }
    }

    @Test public void noAppSourceSwitchesTheDoubleEraseOnAtStart() throws IOException {
        File dir = new File("src/main/java/com/tj/launcher");
        if (!dir.isDirectory()) dir = new File("app/src/main/java/com/tj/launcher");
        assertTrue("source folder not found from " + new File(".").getAbsolutePath(), dir.isDirectory());
        File[] files = dir.listFiles((d, n) -> n.endsWith(".java"));
        assertTrue(files != null && files.length > 0);
        for (File f : files) {
            String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            assertFalse(f.getName() + " brings back the HS1 reset", s.contains("HandshakeReset") || s.contains("hs1_double_erase_reset"));
        }
        String app = new String(Files.readAllBytes(new File(dir, "TjApplication.java").toPath()), StandardCharsets.UTF_8);
        assertFalse("TjApplication must not write an unlock method at process start", app.contains("ERASE2") || app.contains("unlock_m_"));
    }

    /** Neither on nor off by itself: the ONLY code that writes an unlock_m_ switch is Tj's toggle in Launcher control (ControlActivity). Restore everything / the crash breaker
     *  clear the whole switch file (Features.allOff), which leaves the double erase at its default (on) and is a deliberate reset, not an update. */
    @Test public void onlyLauncherControlWritesTheUnlockSwitches() throws IOException {
        File dir = new File("src/main/java/com/tj/launcher");
        if (!dir.isDirectory()) dir = new File("app/src/main/java/com/tj/launcher");
        File[] files = dir.listFiles((d, n) -> n.endsWith(".java"));
        assertTrue(files != null && files.length > 0);
        for (File f : files) {
            if (f.getName().equals("ControlActivity.java")) continue;
            for (String line : new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).split("\n")) {
                boolean write = line.contains("Features.set") || line.contains("Features.remove") || line.contains("putBoolean") || line.contains(".remove(");
                boolean unlockKey = line.contains("unlock_m_") || (line.contains("prefKey()") && (line.contains("UnlockMethods") || line.contains("ERASE2")));
                assertFalse(f.getName() + " writes a lock-screen method switch (HS2: only Tj's toggle may): " + line.trim(), write && unlockKey);
            }
        }
    }

    /** Already on stays on: a stored ON keeps the double erase selected, whatever else is stored. */
    @Test public void aStoredOnDoubleEraseStaysSelected() {
        for (final boolean others : new boolean[] { false, true }) {
            java.util.List<UnlockMethods.Method> sel = UnlockMethods.selected(m -> m == UnlockMethods.Method.ERASE2 || others);
            assertTrue(sel.contains(UnlockMethods.Method.ERASE2));
        }
    }
}
