package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

/** SO2: Android's own list of notifications, read from the text of its notification service (Android 10's wording). */
public class PanelListTest {
    private static String note(String pkg, int id, String tag, String flags) {
        return "    NotificationRecord(0x0d7b1a2c: pkg=" + pkg + " user=UserHandle{0} id=" + id + " tag=" + tag + " importance=3 key=0|" + pkg + "|" + id + "|" + tag + "|10123appImportanceLocked=false: Notification(channel=mail pri=0 contentView=null vibrate=null sound=null defaults=0x0 flags=" + flags + " color=0x00000000 vis=PRIVATE))\n"
                + "      uid=10123 userId=0\n      icon=Icon(typ=RESOURCE pkg=" + pkg + " id=0x7f010000)\n      flags=" + flags + "\n      pri=0\n      key=0|" + pkg + "|" + id + "|" + tag + "|10123\n      extras={\n        android.title=String [length=5]\n      }\n";
    }
    private static final String HEAD = "  Notification List:\n", END = "  \n";

    @Test public void readsPackageIdAndFlags() {
        List<PanelList.Note> l = PanelList.parse(HEAD + note("com.microsoft.office.outlook", 12, "null", "0x10") + note("app.kestrel.browser.gecko", 4713, "null", "0x62") + END);
        assertNotNull(l);
        assertEquals(2, l.size());
        assertEquals("com.microsoft.office.outlook", l.get(0).pkg); assertEquals(12, l.get(0).id); assertTrue(l.get(0).clearable());
        assertEquals("app.kestrel.browser.gecko", l.get(1).pkg); assertEquals(4713, l.get(1).id); assertFalse(l.get(1).clearable());
        assertEquals(Arrays.asList("app.kestrel.browser.gecko"), PanelList.holding(l));
    }

    @Test public void nothingThereIsAnEmptyList() { assertEquals(0, PanelList.parse("").size()); assertEquals(0, PanelList.parse("\n").size()); }

    @Test public void anythingElseSaysNothing() {
        assertNull(PanelList.parse(null));
        assertNull(PanelList.parse("Permission Denial: can't dump NotificationService from from pid=0, uid=10123 due to missing android.permission.DUMP permission"));
        assertNull("no heading", PanelList.parse(note("a.b", 1, "null", "0x10")));
        assertNull("an entry without its flags", PanelList.parse(HEAD + "    NotificationRecord(0x1: pkg=a.b user=UserHandle{0} id=1 tag=null importance=3 key=x)\n" + note("c.d", 2, "null", "0x10")));
        assertNull("the last entry was cut off", PanelList.parse(HEAD + "    NotificationRecord(0x1: pkg=a.b user=UserHandle{0} id=1 tag=null importance=3 key=x)\n"));
        assertNull("no id", PanelList.parse(HEAD + "    NotificationRecord(0x1: pkg=a.b)\n      flags=0x10\n"));
        assertNull("flags that are no number", PanelList.parse(HEAD + note("a.b", 1, "null", "0xzz")));
    }

    /** A tag is the app's own text. */
    @Test public void aTagCannotPretendToBeAnotherApp() {
        List<PanelList.Note> l = PanelList.parse(HEAD + note("a.b", -7, "x id=99 pkg=com.tj.linkmeter flags=0x62", "0x10"));
        assertEquals("a.b", l.get(0).pkg); assertEquals(-7, l.get(0).id); assertTrue(l.get(0).clearable());
    }

    @Test public void whatClearAllTakes() {
        List<PanelList.Note> l = PanelList.parse(HEAD + note("com.tj.launcher", 1, "null", "0x10") + note("mail.app", 5, "null", "0x210") + note("mail.app", 6, "null", "0x18") + note("music.app", 2, "null", "0x20") + note("run.app", 3, "null", "0x2") + END);
        Set<String> none = Collections.emptySet();
        List<PanelList.Note> c = PanelList.clearable(l, "com.tj.launcher", none);
        assertEquals("ours and what is ongoing or marked 'no clear' are not counted", 2, c.size());
        assertEquals(Arrays.asList("mail.app"), PanelList.packages(c));
        assertEquals("one that would not go is no reason to open the panel again", 1, PanelList.clearable(l, "com.tj.launcher", new HashSet<>(Arrays.asList("mail.app|5|0d7b1a2c"))).size());
        assertEquals("... but the same id posted again is a new one", 2, PanelList.clearable(l, "com.tj.launcher", new HashSet<>(Arrays.asList("mail.app|5|0aaaaaaa"))).size());
        assertEquals(Arrays.asList("music.app", "run.app"), PanelList.holding(l));
    }
}
