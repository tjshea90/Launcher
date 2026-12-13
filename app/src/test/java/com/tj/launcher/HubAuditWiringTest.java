package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/** HS1d + AI Hub audit of v0.9.33: source pins for fixes in Android-only code (the behaviour of the pure parts is tested elsewhere). */
public class HubAuditWiringTest {
    private static String read(String rel) throws Exception {
        File f = new File("src/main/java/com/tj/launcher/" + rel);
        if (!f.exists()) f = new File("app/src/main/java/com/tj/launcher/" + rel);
        assertTrue(rel + " not found", f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test public void theTripleHomeFailsafeIsNotUndoneByTheDoubleHomeRuleOfTheSamePress() throws Exception {
        String s = read("RouterActivity.java");
        int fs = s.indexOf("ProfileSession.homeFailsafe(");
        int flag = s.indexOf("failsafed = true;", fs);
        int dbl = s.indexOf("HomeDoublePress.isDouble(last, now)");
        int gap = s.indexOf("UsageGap.sessionEndedWhileAway(this)");
        assertTrue(fs > 0 && flag > fs && dbl > flag && gap > dbl);
        assertTrue(s.contains("!failsafed && !Mode.isCustom(this) && HomeDoublePress.isDouble(last, now)"));
        assertTrue(s.contains("!failsafed && !Mode.isCustom(this) && UsageGap.sessionEndedWhileAway(this)"));
    }

    @Test public void backToCustomChecksTheSwitchOfTheWayItWasStartedBy() throws Exception {
        String s = read("BackToCustomActivity.java");
        assertTrue(s.contains("isTile ? ReturnMethods.Method.TILE : ReturnMethods.Method.ICON"));
    }

    @Test public void aFailedDumpsysIsAnErrorNotAnEmptyList() throws Exception {
        String s = read("ShellServer.java");
        int a = s.indexOf("ShellProtocol.isListTasks(line)");
        assertTrue(a > 0 && s.indexOf("ERR no task list", a) > a);
    }

    @Test public void everyGroupIsInOpenAllCloseAll() throws Exception {
        String s = read("ControlActivity.java");
        int a = s.indexOf("GROUPS = {");
        String list = s.substring(a, s.indexOf("};", a));
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("group\\(\"(\\w+)\"").matcher(s);
        int n = 0;
        while (m.find()) { n++; assertTrue(m.group(1), list.contains("\"" + m.group(1) + "\"")); }
        assertTrue(n >= 11);
    }

    @Test public void noToggleBodyRebuildsThePageItself() throws Exception {
        String s = read("ControlActivity.java");
        int i = -1;
        while ((i = s.indexOf("new Chg() {", i + 1)) >= 0) {
            int d = 1, j = i + "new Chg() {".length();
            while (d > 0) { char c = s.charAt(j++); if (c == '{') d++; else if (c == '}') d--; }
            assertFalse("toggle() rebuilds after the handler", s.substring(i, j).contains("rebuild();"));
        }
    }
}
