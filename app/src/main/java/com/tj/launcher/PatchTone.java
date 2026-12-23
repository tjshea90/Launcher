package com.tj.launcher;

import android.content.Context;

/**
 * SB1 (Tj, 2026-12-23: "allow me to adjust the brightness of the solitaire patch and the Home screen Patch and lock screen patches separately"): one brightness correction per patch, in percent, on top of the menu's own
 * dimming. It counts while the power menu is OPEN: with the menu closed the lock and home patches are the real pixels and stay exact, and the Solitaire patch is not on the screen.
 *
 * Until a patch has its own value ({@link #UNSET}) it keeps what the two older settings ({@code patch_dim_pct}, {@code patch_scrim_pct}, which moved all three patches together) made of it, so an update changes nothing
 * that was already right. One exception: when the menu's tint is now worked out ({@link StockScrim}) where the patch used to do without it, an old correction made up for the missing tint and is not added on top.
 *
 * Everything that takes no Context is pure (JVM-tested by PatchToneTest).
 */
public final class PatchTone {
    private PatchTone() {}

    public static final int LOCK = 0, HOME = 1, SOLITAIRE = 2;
    private static final String[] KEYS = { "patch_tone_lock", "patch_tone_home", "patch_tone_sol" };
    public static final int UNSET = Integer.MIN_VALUE, MIN = -40, MAX = 40;
    /** The brightest a patch may be drawn (the darkest stays 0.3 of the picture, as before). Above 1 = brighter than the picture itself. */
    static final float MAX_SCALE = 1.3f;

    /** SB1: until this time (epoch ms) the volume keys change the brightness of the patch under the open power menu. Launcher control sets it for {@link #TUNE_MS}; it ends by itself. */
    public static final String TUNE_KEY = "patch_tune_until";
    public static final long TUNE_MS = 15 * 60_000L;
    /** A held volume key repeats: the first repeat after this long, then one step each. */
    static final long HOLD_FIRST_MS = 450, HOLD_NEXT_MS = 110;

    public static String key(int patch) { return KEYS[patch]; }
    static boolean isKey(String k) { return KEYS[0].equals(k) || KEYS[1].equals(k) || KEYS[2].equals(k); }

    /** Pure: the correction in percent that is in effect: the patch's own value, else the two older settings together ({@code tintIsNew} = the exception above). */
    static int percent(int own, int dimPct, int scrimPct, boolean tintIsNew) {
        if (own != UNSET) return clamp(own);
        return tintIsNew ? 0 : clamp(Math.round(((1f + scrimPct / 100f) * (1f + dimPct / 100f) - 1f) * 100f));
    }

    /** Pure: the same as a factor on the menu's scale. Without an own value it is the exact product the older versions used, not the rounded percent. */
    static float factor(int own, int dimPct, int scrimPct, boolean tintIsNew) {
        if (own != UNSET) return 1f + clamp(own) / 100f;
        return tintIsNew ? 1f : (1f + scrimPct / 100f) * (1f + dimPct / 100f);
    }

    static int clamp(int pct) { return Math.max(MIN, Math.min(MAX, pct)); }

    /** Pure: is the volume-key adjustment on at {@code now}? An end further away than {@link #TUNE_MS} (the clock was set back) does not count. */
    static boolean tuning(long until, long now) { return now < until && until - now <= TUNE_MS; }

    static long tuneUntil(Context c) { try { return Long.parseLong(Features.getString(c, TUNE_KEY, "0").trim()); } catch (NumberFormatException e) { return 0; } }

    static int own(Context c, int patch) { return Features.getInt(c, KEYS[patch], UNSET); }

    /** What Launcher control shows and the next step starts from. */
    static int shown(Context c, int patch) {
        return percent(own(c, patch), Features.getInt(c, TjAccessibilityService.PATCH_DIM_KEY, 0), Features.getInt(c, TjAccessibilityService.PATCH_SCRIM_KEY, 0), Features.get(c, TINT_NEW_KEY, false));
    }

    /** Whether the tint in use now is one the patch did without before (written by the helper together with {@link StockScrim#LOOK_KEY}). */
    static final String TINT_NEW_KEY = "patch_tint_new";
}
