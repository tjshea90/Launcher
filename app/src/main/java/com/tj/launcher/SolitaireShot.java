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
 * the screenshot is deleted again, and only the crop is kept: one PNG per rotation in the app's private files plus its meta ({@code signature#left#top#width#height}, HS6) in a preference. Write order = PatchShot.save's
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
            Features.setString(c, metaKey(rot), meta(signature, left, top, crop.getWidth(), crop.getHeight()));
            return true;
        } catch (Throwable t) { if (tmp != null) tmp.delete(); Log.e(TAG, "saving the Solitaire shot failed", t); return false; }
    }

    /** Pure: the meta line stored with a crop (HS6: with its size, so {@link #has} can tell without decoding whether it still covers the patch window). */
    static String meta(String signature, int left, int top, int w, int h) { return signature + "#" + left + "#" + top + "#" + w + "#" + h; }

    /** Pure: {left, top, width, height} of a stored meta line that belongs to {@code signature}, else null (a v0.9.36 line without the size is no match: its signature held the window). */
    static int[] metaPos(String meta, String signature) {
        if (meta == null || signature == null || signature.isEmpty()) return null;
        String[] p = meta.split("#", -1);
        if (p.length != 5 || !p[0].equals(signature)) return null;
        try {
            int[] r = { Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]) };
            return r[2] > 0 && r[3] > 0 ? r : null;
        } catch (NumberFormatException e) { return null; }
    }

    /** Pure: does the stored meta line belong to {@code signature} AND does its crop contain the whole patch window (wl, wt, wr, wb)? */
    static boolean metaFits(String meta, String signature, int wl, int wt, int wr, int wb) {
        int[] r = metaPos(meta, signature);
        return r != null && PatchShot.covers(r[0], r[1], r[2], r[3], wl, wt, wr, wb);
    }

    /** Cheap (no decoding): is a crop stored for this rotation, valid for {@code signature} and covering the patch window? Never throws. */
    public static boolean has(Context c, int rot, String signature, int wl, int wt, int wr, int wb) {
        try { return metaFits(Features.getString(c, metaKey(rot), ""), signature, wl, wt, wr, wb) && file(c, rot).isFile(); } catch (Throwable t) { return false; }
    }

    /** The stored crop for this rotation if valid for {@code signature}, else null. Decodes the PNG. Never throws. */
    public static PatchShot.Loaded load(Context c, int rot, String signature) {
        try {
            int[] r = metaPos(Features.getString(c, metaKey(rot), ""), signature);
            if (r == null) return null;
            File f = file(c, rot);
            if (!f.isFile()) return null;
            Bitmap bmp = BitmapFactory.decodeFile(f.getPath());
            return bmp == null ? null : new PatchShot.Loaded(bmp, r[0], r[1]);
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
