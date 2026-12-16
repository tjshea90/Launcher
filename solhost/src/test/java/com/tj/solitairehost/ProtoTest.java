package com.tj.solitairehost;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;

/** HS11: the helper's pure rules, and the source facts the whole feature stands on (above all: the Recents name is this app's own label, "Solitaire"). */
public class ProtoTest {
    private static String read(String rel) throws Exception {
        File f = new File(rel);
        if (!f.exists()) f = new File("../" + rel);
        if (!f.exists() && rel.startsWith("solhost/")) f = new File(rel.substring(8));
        assertTrue(rel + " not found from " + new File(".").getAbsolutePath(), f.exists());
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test public void startableRefusesOurOwnAndEmpty() {
        assertTrue(Proto.startable("com.example.solitaire", "com.example.solitaire.Main", "com.tj.solitairehost"));
        assertFalse(Proto.startable("com.tj.solitairehost", "com.tj.solitairehost.HostActivity", "com.tj.solitairehost"));
        assertFalse(Proto.startable(null, "x", "com.tj.solitairehost"));
        assertFalse(Proto.startable("p", "", "com.tj.solitairehost"));
    }

    @Test public void isHostTaskRejectsNull() { assertFalse(Proto.isHostTask(null, "com.tj.solitairehost")); }

    @Test public void theAppIsCalledSolitaire() throws Exception {
        String s = read("solhost/src/main/res/values/strings.xml");
        assertTrue(s.contains("<string name=\"app_name\" translatable=\"false\">Solitaire</string>"));
        String m = read("solhost/src/main/AndroidManifest.xml");
        assertTrue(m.contains("android:label=\"@string/app_name\">"));
    }

    @Test public void theTaskIsNamedWithTheAppLabel() throws Exception {
        String s = read("solhost/src/main/java/com/tj/solitairehost/HostActivity.java");
        assertTrue("one word in Recents: the task label IS the app label", s.contains("String label = String.valueOf(getApplicationInfo().loadLabel(pm));"));
        int i = s.indexOf("Intent sol = new Intent(");
        String stmt = s.substring(i, s.indexOf(";", i));
        assertFalse("no NEW_TASK: Solitaire's screen must go into the helper task", stmt.contains("NEW_TASK"));
        assertTrue("leaving Solitaire closes the empty task", s.contains("protected void onRestart() {\n        super.onRestart();\n        finishAndRemoveTask();"));
    }

    @Test public void everyEntryIsGuardedBySignature() throws Exception {
        String m = read("solhost/src/main/AndroidManifest.xml");
        assertTrue(m.contains("android:protectionLevel=\"signature\""));
        int a = m.indexOf("android:name=\".HostActivity\"");
        String act = m.substring(a, m.indexOf("/>", a));
        assertTrue(act.contains("android:permission=\"com.tj.launcher.permission.SOLHOST\""));
        assertTrue(act.contains("android:taskAffinity=\"com.tj.solitairehost\""));
        assertFalse(act.contains("launchMode"));
        assertFalse(act.contains("excludeFromRecents"));
        int r = m.indexOf("android:name=\".CloseReceiver\"");
        assertTrue(m.substring(r, m.indexOf(">", r)).contains("android:permission=\"com.tj.launcher.permission.SOLHOST\""));
        assertFalse("never opened by hand", m.contains("android.intent.category.LAUNCHER"));
    }

    @Test public void constants() {
        assertEquals("com.tj.launcher.permission.SOLHOST", Proto.PERM);
        assertEquals("com.tj.launcher.solhost.pkg", Proto.EXTRA_PKG);
    }
}
