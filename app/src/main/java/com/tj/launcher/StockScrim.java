package com.tj.launcher;

import java.util.Locale;

/**
 * SB1 (Tj, 2026-12-23: "find a way for the solitaire patch and lock screen and home screen patches to match better because the colors are slightly off"): what Android 10's stock power menu does to the screen around it,
 * worked out from its own source instead of measured, so it needs no screenshot and holds for every rotation and for whatever is under the menu (lock screen, home screen, Solitaire).
 *
 * {@code GlobalActionsDialog} fades in a {@code ScrimDrawable} at alpha {@code ScrimController.GRADIENT_SCRIM_ALPHA} = 0.2 (51 of 255) in the colour {@code SysuiColorExtractor.getNeutralColors()}, and
 * {@code Tonal.applyFallback} picks that colour from the wallpaper's colour hints: "supports dark text" = #DADCE0, else "dark theme" (or the system in night mode) = #202124, else black. So a pixel p becomes
 * {@code 0.8 p + 0.2 C}. For #202124 that adds (6, 7, 7) levels, which is exactly what the tablet itself measured on 2026-11-07 (scale 0.800, offset 6.01 / 6.99 / 6.98: {@link ScrimFit}). The generic 0.80 the patch
 * used whenever no measurement fitted (landscape, a new wallpaper, a measurement that never finished) left those levels out: the patch was slightly too dark. Source files: android-10.0.0_r2, the tablet's build.
 *
 * Everything but {@link #readHints} is pure (JVM-tested by StockScrimTest).
 */
public final class StockScrim {
    private StockScrim() {}

    /** Hidden preference (no row in Launcher control): use the worked-out tint when nothing measured fits. Default ON in the app, OFF in a debuggable build (the older emulator sections keep their premises). */
    public static final String KEY = "patch_stock_tint";
    public static boolean defaultOn(boolean debuggable) { return !debuggable; }

    /** "wallpaper id # hints" of the wallpaper the hints were read for (one number, no picture). */
    public static final String HINTS_KEY = "patch_wall_hints";
    /** What dimming the patches use right now and where it comes from (Launcher control, the tablet report). */
    public static final String LOOK_KEY = "patch_look";

    /** {@code WallpaperColors.HINT_SUPPORTS_DARK_TEXT} / {@code HINT_SUPPORTS_DARK_THEME}; {@link #UNKNOWN} = not read yet. */
    public static final int HINT_DARK_TEXT = 1, HINT_DARK_THEME = 2, UNKNOWN = -1;
    /** {@code Tonal.MAIN_COLOR_LIGHT / _DARK / _REGULAR}, and the dialog's scrim alpha. */
    static final int LIGHT = 0xDADCE0, DARK = 0x202124, REGULAR = 0x000000, ALPHA = 51;

    /** The generic look of every version before SB1: 0.80 of the brightness, no tint. */
    public static final ScrimFit.Transform PLAIN = of(REGULAR);

    /** Pure: the scrim's colour for these wallpaper hints. */
    static int colour(int hints, boolean night) { return (hints & HINT_DARK_TEXT) != 0 ? LIGHT : (hints & HINT_DARK_THEME) != 0 || night ? DARK : REGULAR; }

    /** Pure: the transform of a scrim of colour {@code rgb}: scale 0.8, offset = the colour premultiplied by the alpha in 8 bits, as the screen's own blending holds it. */
    static ScrimFit.Transform of(int rgb) {
        float s = (255 - ALPHA) / 255f;
        float[] o = new float[3];
        for (int c = 0; c < 3; c++) o[c] = Math.round(((rgb >> (16 - 8 * c)) & 255) * ALPHA / 255f);
        return new ScrimFit.Transform(new float[] { s, s, s }, o, 0, 0);
    }

    /** Pure: what the stock menu does to the screen with this wallpaper and theme; null while the hints are not known. */
    public static ScrimFit.Transform look(int hints, boolean night) { return hints == UNKNOWN ? null : of(colour(hints, night)); }

    /** Pure: a measurement taken in one theme, corrected for the other one (the scrim's colour can depend on the theme). Unchanged when the theme is the same, the hints are unknown or the colour does not depend on it. */
    public static ScrimFit.Transform forTheme(ScrimFit.Transform t, boolean measuredNight, boolean nightNow, int hints) {
        if (t == null || measuredNight == nightNow || hints == UNKNOWN || colour(hints, measuredNight) == colour(hints, nightNow)) return t;
        ScrimFit.Transform a = look(hints, measuredNight), b = look(hints, nightNow);
        float[] o = new float[3];
        for (int c = 0; c < 3; c++) o[c] = t.o[c] + b.o[c] - a.o[c];
        return new ScrimFit.Transform(t.s, o, t.n, t.rms);
    }

    /** Pure: do both draw the same picture (within a third of a level)? */
    static boolean sameAs(ScrimFit.Transform a, ScrimFit.Transform b) {
        for (int c = 0; c < 3; c++) if (Math.abs(a.s[c] - b.s[c]) * 255 > 0.34 || Math.abs(a.o[c] - b.o[c]) > 0.34) return false;
        return true;
    }

    /** Pure: the wallpaper id a lock-screen signature ({@link PatchShot#sig}) begins with. */
    static String idOf(String sig) { int i = sig == null ? -1 : sig.indexOf('|'); return i < 0 ? "" : sig.substring(0, i); }

    /** Pure: the signature the same wallpaper has in another rotation (width and height swap between upright and sideways), or null when {@code sig} is not one of ours. */
    static String sigAt(String sig, int rotation) {
        try {
            String[] p = sig.split("\\|");
            int x = p[2].indexOf('x'), from = Integer.parseInt(p[1].substring(1)), w = Integer.parseInt(p[2].substring(0, x)), h = Integer.parseInt(p[2].substring(x + 1));
            boolean swap = ((from ^ rotation) & 1) != 0;
            return p[0] + "|r" + rotation + "|" + (swap ? h + "x" + w : w + "x" + h);
        } catch (RuntimeException e) { return null; }
    }

    /** Pure: the stored hints when they belong to this wallpaper, else {@link #UNKNOWN}. */
    static int storedHints(String stored, String id) {
        try {
            int i = stored.indexOf('#');
            return i > 0 && stored.substring(0, i).equals(id) ? Integer.parseInt(stored.substring(i + 1)) : UNKNOWN;
        } catch (RuntimeException e) { return UNKNOWN; }
    }

    /** Pure: one line for Launcher control. */
    public static String describe(ScrimFit.Transform t, String source) {
        if (t == null) return "0.80 of the brightness, no tint (" + source + ")";
        return String.format(Locale.US, "%.3f of the brightness, tint +%.0f / +%.0f / +%.0f (%s)", (t.s[0] + t.s[1] + t.s[2]) / 3f, t.o[0], t.o[1], t.o[2], source);
    }

    /**
     * The colour hints of the wallpaper the stock menu looks at (the lock wallpaper; Android answers with the home wallpaper when there is no separate one). {@code getColorHints} is not public in Android 10, but the
     * object is a Parcelable whose fields are fixed: count, that many colours, the hints. No colours at all = no hints (the menu then uses its plain colour too). Binder call: never on the main thread.
     */
    static int readHints(android.content.Context c) {
        android.os.Parcel p = null;
        try {
            android.app.WallpaperColors wc = android.app.WallpaperManager.getInstance(c).getWallpaperColors(android.app.WallpaperManager.FLAG_LOCK);
            if (wc == null) return 0;
            p = android.os.Parcel.obtain();
            wc.writeToParcel(p, 0);
            p.setDataPosition(0);
            int n = p.readInt();
            if (n < 1 || n > 3) return UNKNOWN;
            for (int i = 0; i < n; i++) p.readInt();
            if (p.dataAvail() != 4) return UNKNOWN;   // another Android version writes more: do not guess
            return p.readInt();
        } catch (Throwable t) { return UNKNOWN; } finally { if (p != null) p.recycle(); }
    }
}
