package com.tj.launcher;

import android.content.Context;

/**
 * HS5 (Tj, AI Hub round "Launcher 0.9.34", built in v0.9.36): "Solitaire mode", a switch in Launcher control, default OFF in release AND debug. With it ON every way back into the custom launcher ends with
 * Solitaire (the configured target app) full screen: the quick-settings return tile, the double Home press, a plain PIN unlock (no handshake), a boot and a launcher restart. The clean-up of the return
 * (tidy, pocket, Recents, notifications, radios) still runs as before, but never closes Solitaire, and the power menu opened over Solitaire hides its Screenshot button with a stored screenshot crop of
 * Solitaire ({@link SolitaireShot}), drawn by the accessibility service exactly like the home screen's patch. OFF = v0.9.35 exactly: every caller asks {@link #on} first.
 * Everything here except {@link #on} is pure (JVM-tested by SolitaireModeTest).
 */
public final class SolitaireMode {
    private SolitaireMode() {}

    /** The switch (Launcher control, under "Open Solitaire automatically"). Default OFF everywhere: unlike startup_open (default ON), so no stored value turns it on by itself. */
    public static final String KEY = "solitaire_mode";
    /** Status line of the Solitaire patch (calibration, store, why not): Launcher control and the tablet report. */
    public static final String STATUS_KEY = "sol_patch_status";
    /** "yyyyMMdd:n": how many Solitaire calibrations started today (each is one visible screenshot flash). HS6 (v0.9.37): a new key, so the update may calibrate today even when v0.9.36 used up its 3 tries on crops it refused. */
    public static final String CAL_DAY_KEY = "sol_cal_day2";

    public static boolean defaultOn() { return false; }
    public static boolean on(Context c) { return Features.get(c, KEY, defaultOn()); }

    /**
     * Pure: the lock-screen preparation, the boot / restart start and the return's ending open the target app when Solitaire mode is ON, or (the old rule, unchanged) when "Open Solitaire automatically"
     * is ON and the clean start is OFF.
     */
    public static boolean autoOpen(boolean modeOn, boolean cleanStart, boolean startupOpen) { return modeOn || (!cleanStart && startupOpen); }

    /** Pure: how the return ends. Solitaire mode = Solitaire, whatever the clean start, tidy or pocket made of the clean-up; else the old rule (a clean clean-up settles on the home, otherwise the target app). */
    public static final int END_HOME = 0, END_APP = 1, END_SOLITAIRE = 2;
    public static int ending(boolean modeOn, boolean clean) { return modeOn ? END_SOLITAIRE : (clean ? END_HOME : END_APP); }

    /** Pure: may the clean-up close {@code pkg}? Never the target app while Solitaire mode is ON (it is the screen the return ends on); everything else follows the old guard ({@code guardSays}). */
    public static boolean mayClose(boolean modeOn, String target, String pkg, boolean guardSays) {
        if (modeOn && target != null && target.equals(pkg)) return false;
        return guardSays;
    }

    /** Pure: the target the clean-up keeps (its Recents task, its process): the target app when it is opened at the end, else none (a clean start has no stand-in: Solitaire is an app like any other). */
    public static boolean keepsTarget(boolean modeOn, boolean clean) { return modeOn || !clean; }

    /** Pure: the power-menu prime (it needs the custom HOME in front and uses the home curtain) is skipped when the return ends in Solitaire: it would wait 12 s for a home that never comes, or flash the home over Solitaire. */
    public static boolean primeWanted(boolean modeOn, String pocketVia) { return pocketVia != null && !modeOn; }

    /** Pure: the black cover is used instead of the picture of the home screen (the curtain) when the screen the cover gives way to is Solitaire, not the home. */
    public static boolean curtainAllowed(boolean modeOn) { return !modeOn; }

    /** Pure: the start of the target app has no window animation in Solitaire mode ("fast"); the old auto-open keeps its animation (v0.9.35 unchanged with the switch OFF). */
    public static boolean noAnimation(boolean modeOn) { return modeOn; }

    /** Pure: the boot / restart start waits 350 ms (the old rule) or none in Solitaire mode. */
    public static long startupDelayMs(boolean modeOn) { return modeOn ? 0L : 350L; }

    // ---------------------------------------------------------------- the patch over the power menu's Screenshot button while Solitaire is in front

    /** The facts {@link #patchWhyNot} decides on. */
    public static final class PatchFacts {
        public boolean modeOn, coverMode, customMode, unlocked, targetKnown, targetInFront, rectKnown, cropValid, calibrating;
    }

    /** Pure: why the Solitaire patch window must NOT exist now ("" = it may, with its stored crop). */
    public static String patchWhyNot(PatchFacts f) {
        if (!f.modeOn) return "Solitaire mode off";
        if (!f.coverMode) return "power menu mode is not 'hide Screenshot'";
        if (!f.customMode) return "Quickstep mode";
        if (!f.unlocked) return "locked";
        if (!f.targetKnown) return "no Solitaire app found";
        if (!f.targetInFront) return "Solitaire is not in front";
        if (!f.rectKnown) return "the power menu's place is not learned yet (open it once on the home or lock screen)";
        if (f.calibrating) return "calibrating";
        if (!f.cropValid) return "no screenshot of Solitaire stored yet";
        return "";
    }

    /** Pure: the patch wants a calibration (one screenshot of Solitaire) now: every other reason is fine and only the crop is missing. */
    public static boolean needsCalibration(PatchFacts f) {
        return f.modeOn && f.coverMode && f.customMode && f.unlocked && f.targetKnown && f.targetInFront && f.rectKnown && !f.calibrating && !f.cropValid;
    }

    /** At most this many calibrations (= visible screenshot flashes) a day, at least this far apart. Tj: "One visible screenshot flash for the patch capture, once, is fine." */
    public static final int CAL_MAX_PER_DAY = 3;
    public static final long CAL_MIN_GAP_MS = 60_000L;
    /** Solitaire must have been in front, the menu closed, the screen on for this long before the screenshot (its first frame is drawn, the power menu's own fade is over). */
    public static final long CAL_SETTLE_MS = 1500L;
    /** The screenshot must appear within this time, else the calibration ends (and is tried again later). */
    public static final long CAL_ABORT_MS = 6000L;

    /** Pure: may a calibration start now? */
    public static boolean calAllowed(int startsToday, long msSinceLastStart, long msSinceMenu, long msSinceScreenOn, boolean otherCalibration, boolean permission) {
        return permission && !otherCalibration && startsToday < CAL_MAX_PER_DAY && msSinceLastStart >= CAL_MIN_GAP_MS && msSinceMenu >= 3000 && msSinceScreenOn >= CAL_SETTLE_MS;
    }

    /**
     * SB1 (Tj, 2026-12-23: "add one feature to recalibrate (Take a new photo) the solitaire patch"): how many tries a picture asked for in Launcher control still has (0 = none asked for). Asking never throws the stored
     * picture away: it stays in use until the new one is saved over it.
     */
    public static final String ASK_KEY = "sol_photo_ask";
    public static final int ASK_TRIES = 3;
    public static final long ASK_GAP_MS = 10_000L;
    /**
     * SB1: Solitaire must have been the app in front for this long before its picture is taken. It was {@link #CAL_SETTLE_MS}: on the slow tablet the picture could be the app's start screen, or the board while a start
     * message still dims it, and was then kept for good.
     */
    public static final long FRONT_SETTLE_MS = 8000L;

    /** Pure: how much longer Solitaire must stay in front (0 = long enough). */
    public static long frontWaitMs(long msInFront) { return Math.max(0, FRONT_SETTLE_MS - Math.max(0, msInFront)); }

    /** Pure: {@link #calAllowed} for a picture that was asked for: the limits that protect against flashes nobody wanted (tries a day, a minute apart) do not count, everything else does. */
    public static boolean askAllowed(long msSinceLastStart, long msSinceMenu, long msSinceScreenOn, boolean otherCalibration, boolean permission) {
        return calAllowed(0, msSinceLastStart >= ASK_GAP_MS ? CAL_MIN_GAP_MS : 0, msSinceMenu, msSinceScreenOn, otherCalibration, permission);
    }

    /** Launcher control's button. */
    public static void askNewPicture(Context c) {
        Features.setString(c, STATUS_KEY, "a new picture was asked for: it is taken after Solitaire has been open for " + FRONT_SETTLE_MS / 1000 + " seconds in the custom launcher");
        Features.setInt(c, ASK_KEY, ASK_TRIES);
    }

    /**
     * HS6 (Tj, 2026-12-14: "it took a screenshot of the solitaire app for the power menu patch, but it isn't using it to cover the screenshot button"): v0.9.36 REFUSED a crop whose region was not one colour
     * (cards under the slot; the stock panel sits at the right edge, over Solitaire's right-hand column) and also refused a bright, colourless crop as "the power menu" (white cards look like it), so the
     * flash happened and the card was used. Every screenshot of Solitaire is now kept: the menu is excluded by TIME instead of colour.
     * Pure: was the power menu up at or after the moment the screenshot was asked for ({@code menuUpAt} and {@code askedAt} on the same uptime clock)? Then it may be in the picture: not kept.
     */
    public static boolean menuSinceAsked(long menuUpAt, long askedAt) { return menuUpAt >= askedAt; }

    /**
     * Pure: the signature a stored Solitaire crop must have been taken for: the app (package + its last update), the rotation and the display size. HS6: NOT the patch window any more. The menu's place is
     * measured again at every opening and moves by 1-2 px; with the exact window in the signature that wobble threw the crop away (the card, and one more flash). Whether the crop still covers the window
     * is {@link PatchShot#covers}' job (the crop is the window plus {@link PatchShot#MARGIN_PX}), exactly as for the lock-screen and home crops.
     */
    public static String sig(String pkg, long appUpdatedMs, int rotation, int dispW, int dispH) {
        return pkg + "|" + appUpdatedMs + "|r" + rotation + "|" + dispW + "x" + dispH;
    }
}
