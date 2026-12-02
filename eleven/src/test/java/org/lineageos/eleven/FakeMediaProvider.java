package org.lineageos.eleven;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

/**
 * A tiny stand-in for Android's MediaProvider, enough for the playlist code: playlists (id + name) and their members (always empty unless a test fills them).
 * Test only; it is NOT a model of the real provider's rules (Android 10's own checks are not reproduced here).
 */
public class FakeMediaProvider extends ContentProvider {
    public static final List<Object[]> PLAYLISTS = new ArrayList<>();   // {id, name}
    public static int bulkInserted = 0;
    public static final List<String> LOG = new ArrayList<>();
    private static long sNextId = 100;

    public static void reset() {
        PLAYLISTS.clear();
        LOG.clear();
        bulkInserted = 0;
        sNextId = 100;
    }

    @Override public boolean onCreate() { return true; }

    private static boolean isPlaylists(Uri u) {
        final List<String> s = u.getPathSegments();   // external, audio, playlists [, id [, members]]
        return s.size() >= 3 && "playlists".equals(s.get(2));
    }

    private static boolean isMembers(Uri u) {
        final List<String> s = u.getPathSegments();
        return s.size() == 5 && "playlists".equals(s.get(2)) && "members".equals(s.get(4));
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        LOG.add("query " + uri + " sel=" + selection);
        final String[] cols = projection == null ? new String[]{"_id", "name"} : projection;
        final MatrixCursor c = new MatrixCursor(cols);
        if (isMembers(uri)) {
            return c;   // no tracks
        }
        if (isPlaylists(uri)) {
            final List<String> s = uri.getPathSegments();
            final String wantedName = selectionArgs != null && selectionArgs.length == 1 && selection != null
                    && selection.contains("name=") ? selectionArgs[0] : null;
            for (Object[] p : PLAYLISTS) {
                if (s.size() == 4 && !String.valueOf(p[0]).equals(s.get(3))) continue;
                if (selection != null && selection.contains("_id=") && selectionArgs != null
                        && !String.valueOf(p[0]).equals(selectionArgs[0])) continue;
                if (wantedName != null && !wantedName.equals(p[1])) continue;
                final Object[] row = new Object[cols.length];
                for (int i = 0; i < cols.length; i++) {
                    row[i] = "_id".equals(cols[i]) ? p[0] : "name".equals(cols[i]) ? p[1] : null;
                }
                c.addRow(row);
            }
        }
        return c;
    }

    @Override public String getType(Uri uri) { return null; }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        LOG.add("insert " + uri + " " + values);
        if (isPlaylists(uri) && !isMembers(uri)) {
            final long id = sNextId++;
            PLAYLISTS.add(new Object[]{id, values.getAsString("name")});
            return Uri.withAppendedPath(uri, String.valueOf(id));
        }
        return null;
    }

    @Override
    public int bulkInsert(Uri uri, ContentValues[] values) {
        LOG.add("bulkInsert " + uri + " n=" + values.length);
        bulkInserted += values.length;
        return values.length;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        LOG.add("delete " + uri);
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        LOG.add("update " + uri + " " + values);
        return 1;
    }
}
