package com.tj.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;

/**
 * HS5: the stored crop of SOLITAIRE around the power menu's Screenshot slot (the counterpart of {@link PatchShot} for the lock screen and {@link HomeShot} for the home screen). Another app's window cannot be
 * copied live (PixelCopy reaches only this process's own windows), so one system screenshot is taken once while Solitaire is in front ({@link SolitaireMode#CAL_MAX_PER_DAY} at most), the slot region is cut out,
 * the screenshot is deleted again, and only the crop is kept: one PNG per rotation in the app's private files plus its meta ({@code signature#left#top}) in a preference. Write order = PatchShot.save's
 * (temporary file, size check, rename, then the meta), so a failed write never becomes "the crop".
 */
public final class SolitaireShot {
    private static final String TAG = "TjSolShot";

    private SolitaireShot() {}

    private static File file(Context c, int rot) { return new File(c.getFilesDir(), "solshot_r" + rot + ".png"); }
    static String metaKey(int rot) { return "sol_shot_r" + rot; }

    public static boolean save(Context c, int rot, Bitmap crop, String signature, int left, int top) {
        File tmp = null;
        try {
            File f = file(c, rot); tmp = new File(f.getPath() + ".tmp");
            FileOutputStream o = new FileOutputStream(tmp);
            boolean written;
            try { written = crop.compress(Bitmap.CompressFormat.PNG, 100, o); } finally { o.close(); }
            if (!written || tmp.length() <= 0) { tmp.delete(); Log.e(TAG, "the Solitaire shot could not be written (disk full?)"); return false; }
            if (!tmp.renameTo(f)) { tmp.delete(); return false; }
            Features.setString(c, metaKey(rot), signature + "#" + left + "#" + top);
            return true;
        } catch (Throwable t) { if (tmp != null) tmp.delete(); Log.e(TAG, "saving the Solitaire shot failed", t); return false; }
    }

    /** Pure: does a stored meta line belong to {@code signature}? */
    static boolean metaMatches(String meta, String signature) {
        if (meta == null || signature == null || signature.isEmpty()) return false;
        int a = meta.lastIndexOf('#');
        if (a <= 0) return false;
        int b = meta.lastIndexOf('#', a - 1);
        return b > 0 && meta.substring(0, b).equals(signature);
    }

    /** Cheap (no decoding): is a crop stored for this rotation and valid for {@code signature}? Never throws. */
    public static boolean has(Context c, int rot, String signature) {
        try { return metaMatches(Features.getString(c, metaKey(rot), ""), signature) && file(c, rot).isFile(); } catch (Throwable t) { return false; }
    }

    /** The stored crop for this rotation if valid for {@code signature}, else null. Decodes the PNG. Never throws. */
    public static PatchShot.Loaded load(Context c, int rot, String signature) {
        try {
            String meta = Features.getString(c, metaKey(rot), "");
            if (!metaMatches(meta, signature)) return null;
            File f = file(c, rot);
            if (!f.isFile()) return null;
            int a = meta.lastIndexOf('#'), b = meta.lastIndexOf('#', a - 1);
            Bitmap bmp = BitmapFactory.decodeFile(f.getPath());
            return bmp == null ? null : new PatchShot.Loaded(bmp, Integer.parseInt(meta.substring(b + 1, a)), Integer.parseInt(meta.substring(a + 1)));
        } catch (Throwable t) { Log.e(TAG, "loading the Solitaire shot failed", t); return null; }
    }

    /** Forgets the crop of this rotation (it no longer covers the window, or it could not be decoded). */
    public static void invalidate(Context c, int rot) {
        try { file(c, rot).delete(); Features.remove(c, metaKey(rot)); } catch (Throwable ignored) { }
    }

    /** Forgets every crop. */
    public static void forget(Context c) { for (int r = 0; r < 4; r++) invalidate(c, r); }

    /** How many rotations hold a crop (Launcher control, the tablet report). */
    public static int count(Context c) {
        int n = 0;
        for (int r = 0; r < 4; r++) { try { if (file(c, r).isFile() && !Features.getString(c, metaKey(r), "").isEmpty()) n++; } catch (Throwable ignored) { } }
        return n;
    }
}
