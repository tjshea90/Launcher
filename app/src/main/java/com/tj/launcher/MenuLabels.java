package com.tj.launcher;

import android.content.Context;
import android.content.res.Resources;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DD1 (Tj, 2026-12-01: "The lock screen wallpaper patch doesn't work properly if the tablet is set to Spanish"). The stock power menu was found by the English
 * texts "Power off" / "Screenshot" / "Restart"; on a Spanish tablet none matched ("Apagar", "Captura de pantalla", "Reiniciar"), the menu was never seen as open and the
 * patch fell back to its bright resting state over the dimmed menu. This class answers "which texts may the stock entry carry on THIS tablet", in the
 * order they should be tried: the system's own string for the current language first (framework, then SystemUI), a built-in Spanish fallback, English last.
 * Self-contained on purpose (one file, one call site in {@link TjAccessibilityService}) so it can be taken out again.
 */
final class MenuLabels {
    private MenuLabels() { }

    static final String KEY_POWER_OFF = "global_action_power_off", KEY_RESTART = "global_action_restart", KEY_SCREENSHOT = "global_action_screenshot";
    private static final String SYSTEMUI = "com.android.systemui";

    /** Pure: the texts to try, localized first, English last, no blanks, no duplicates (case-insensitive). {@code fromSystem} may hold nulls. */
    static List<String> merge(String english, String lang, String spanishFallback, String... fromSystem) {
        ArrayList<String> out = new ArrayList<>();
        if (fromSystem != null) for (String s : fromSystem) add(out, s);
        if ("es".equals(lang)) add(out, spanishFallback);
        add(out, english);
        return out;
    }

    private static void add(List<String> out, String s) {
        if (s == null) return;
        s = s.trim();
        if (s.isEmpty()) return;
        for (String o : out) if (o.equalsIgnoreCase(s)) return;
        out.add(s);
    }

    // ---------------------------------------------------------------- Android part (not unit tested: needs the real system resources)
    private static String cachedFor;
    private static List<String> offL, restartL, shotL;

    /** The texts for the Power off entry on this tablet (never empty: English is always in the list). */
    static synchronized List<String> powerOff(Context c) { refresh(c); return offL; }
    static synchronized List<String> restart(Context c) { refresh(c); return restartL; }
    static synchronized List<String> screenshot(Context c) { refresh(c); return shotL; }

    private static void refresh(Context c) {
        Locale loc = Locale.getDefault();
        String tag = loc.toString();
        if (tag.equals(cachedFor) && offL != null) return;
        String lang = loc.getLanguage();
        offL = merge("Power off", lang, "Apagar", sys(c, KEY_POWER_OFF));
        restartL = merge("Restart", lang, "Reiniciar", sys(c, KEY_RESTART));
        shotL = merge("Screenshot", lang, "Captura de pantalla", sys(c, KEY_SCREENSHOT));
        cachedFor = tag;
    }

    /** The string in the system's current language: the framework table first, SystemUI's own as a second source. Fail-open: nothing found = null. */
    private static String[] sys(Context c, String name) {
        String a = null, b = null;
        try {
            Resources r = Resources.getSystem();
            int id = r.getIdentifier(name, "string", "android");
            if (id != 0) a = r.getString(id);
        } catch (Throwable ignored) { }
        try {
            Resources r = c.getPackageManager().getResourcesForApplication(SYSTEMUI);
            int id = r.getIdentifier(name, "string", SYSTEMUI);
            if (id != 0) b = r.getString(id);
        } catch (Throwable ignored) { }
        return new String[] { a, b };
    }
}
