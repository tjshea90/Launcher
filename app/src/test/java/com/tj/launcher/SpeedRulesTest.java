package com.tj.launcher;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Test;

/** SP2: the launcher has itself compiled once per install, at most three tries, only on Android 9 to 11, never a debug build, and never ends its own process for it. */
public class SpeedRulesTest {
    private static final long NOW = 1_000_000L;

    @Test public void oncePerInstall() {
        assertTrue("a new install", SpeedRules.due(29, false, NOW, -1, -1, 0));
        assertTrue("an update", SpeedRules.due(29, false, NOW, NOW - 5, NOW - 5, 1));
        assertFalse("done", SpeedRules.due(29, false, NOW, NOW, NOW, 1));
    }

    @Test public void threeTriesAtMost() {
        assertTrue(SpeedRules.due(29, false, NOW, -1, NOW, 1));
        assertTrue(SpeedRules.due(29, false, NOW, -1, NOW, 2));
        assertFalse(SpeedRules.due(29, false, NOW, -1, NOW, 3));
        assertTrue("the next version has its own three", SpeedRules.due(29, false, NOW + 1, -1, NOW, 3));
    }

    @Test public void onlyWhereAndroidTakesIt() {
        assertFalse(SpeedRules.due(27, false, NOW, -1, -1, 0));
        assertFalse(SpeedRules.due(31, false, NOW, -1, -1, 0));
        assertFalse(SpeedRules.due(37, false, NOW, -1, -1, 0));
        assertFalse("a debug build", SpeedRules.due(29, true, NOW, -1, -1, 0));
        assertFalse("install time not known", SpeedRules.due(29, false, 0, -1, -1, 0));
    }

    @Test public void aSmallFileIsNotMachineCode() {
        assertFalse("98 KB beside 8.3 MB of code", SpeedRules.compiled(98 << 10, 8_258_808L));
        assertTrue("7 MB beside 8.3 MB of code", SpeedRules.compiled(7L << 20, 8_258_808L));
        assertFalse(SpeedRules.compiled(0, 8_258_808L));
        assertFalse(SpeedRules.compiled(100, 0));
    }

    /** The home app holds the lock-screen service: this class must never end or restart the process. */
    @Test public void neverEndsTheProcess() throws Exception {
        Path p = Paths.get("src/main/java/com/tj/launcher/SpeedUp.java");
        if (!Files.exists(p)) p = Paths.get("app").resolve(p);
        String src = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
        for (String bad : new String[] {"killProcess", "System.exit", "Runtime.getRuntime().exit", "AlarmManager", "startActivity", "recreate(", "force-stop", "halt(", "setComponentEnabledSetting"}) assertFalse(bad, src.contains(bad));
    }

    /** Only the idle job's own command, and never a profile of our own: the raw asset names the code "classes.dex", Android 10 then compiles nothing and the library's good file is lost (review of SP2). */
    @Test public void onlyAsksForTheIdleJobsWork() throws Exception {
        Path p = Paths.get("src/main/java/com/tj/launcher/SpeedUp.java");
        if (!Files.exists(p)) p = Paths.get("app").resolve(p);
        String code = new String(Files.readAllBytes(p), StandardCharsets.UTF_8).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
        assertTrue(code.contains("new ProcessBuilder(\"/system/bin/cmd\", \"package\", \"compile\", \"-m\", \"speed-profile\", pkg)"));
        assertTrue("one command only", code.indexOf("ProcessBuilder(") == code.lastIndexOf("ProcessBuilder("));
        assertFalse(code.contains("primary.prof"));
        assertFalse(code.contains("getAssets"));
        assertFalse(code.contains("FileOutputStream("));
    }
}
