package com.tj.launcher;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Parcelable;
import android.util.Log;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SO2 (Tj, 2026-12-26: "it still took a long time to return to the custom launcher"): his tablet's report of that return shows 5.6 of its 8 seconds in Settings, to force-stop Swell, his volume app, which runs a service for as long as it
 * is switched on. Swell's own notification has a "Turn off" button that ends the service at once. An app in this list is switched off by that button, as a finger would do it, and never through Settings: when its button can be pressed
 * neither way it stays on, with its line in the panel, and the return stays quick.
 *
 * Only apps whose button is known to end them for good and to open no screen may stand here.
 */
final class OffSwitch {
    private OffSwitch() {}
    private static final String TAG = "TjOffSwitch";

    /** Package, the name of the button's words in the app's own resources, and the words when that name is not found. */
    private static final String[][] APPS = {
        { "com.tj.swell", "turn_off", "Turn off" },
    };

    /** How long an app gets, from the press, until its notification is gone. */
    static final long GONE_MS = 1500L;

    // ================================================================ pure rules (OffSwitchTest)

    static boolean known(String pkg) { return row(pkg) != null; }
    private static String[] row(String pkg) { for (String[] a : APPS) if (a[0].equals(pkg)) return a; return null; }

    /** Which of the buttons carries exactly these words (capitals and blanks at the ends do not count)? -1 = none. */
    static int pick(CharSequence[] titles, String words) {
        if (titles == null || words == null || words.trim().isEmpty()) return -1;
        for (int i = 0; i < titles.length; i++) if (titles[i] != null && titles[i].toString().trim().equalsIgnoreCase(words.trim())) return i;
        return -1;
    }

    // ================================================================ Android side

    /** What each app's button does, as it stood in its notification when that was heard. In memory only: a token of Android's, not the app's texts. */
    private static final Map<String, PendingIntent> HEARD = new ConcurrentHashMap<>();

    /** Apps whose button could not be pressed, or did not help: left alone until their notification is heard again (in memory: the next start of the launcher tries again too). */
    private static final java.util.Set<String> GIVEN_UP = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    static void giveUp(String pkg) { GIVEN_UP.add(pkg); }
    static boolean givenUp(String pkg) { return GIVEN_UP.contains(pkg); }

    /** The words on the app's button in its own language. */
    static String words(Context c, String pkg) {
        String[] a = row(pkg);
        if (a == null) return null;
        try {
            Resources r = c.getPackageManager().getResourcesForApplication(pkg);
            int id = r.getIdentifier(a[1], "string", pkg);
            if (id != 0) return r.getString(id);
        } catch (PackageManager.NameNotFoundException | RuntimeException ignored) { }
        return a[2];
    }

    /** The accessibility helper heard a notification (main thread): only a package check for every app that is not in the list. */
    static void heard(Context c, CharSequence pkg, Parcelable data) {
        String p = pkg == null ? null : pkg.toString();
        if (!known(p) || !(data instanceof Notification)) return;
        Notification.Action[] all = ((Notification) data).actions;
        if (all == null) return;
        CharSequence[] titles = new CharSequence[all.length];
        for (int i = 0; i < all.length; i++) titles[i] = all[i] == null ? null : all[i].title;
        int i = pick(titles, words(c, p));
        if (i >= 0 && all[i].actionIntent != null) { HEARD.put(p, all[i].actionIntent); GIVEN_UP.remove(p); }
    }

    /** Presses the button without its notification; false = it was not heard, or it is the button of a notification from before the app was stopped. */
    static boolean press(String pkg) {
        PendingIntent pi = known(pkg) && !Exp.has("unheard") ? HEARD.get(pkg) : null;
        if (pi == null || !pkg.equals(pi.getCreatorPackage())) return false;
        try { pi.send(); return true; }
        catch (PendingIntent.CanceledException e) { HEARD.remove(pkg); return false; }
        catch (RuntimeException e) { Log.e(TAG, "press failed", e); return false; }
    }
}
