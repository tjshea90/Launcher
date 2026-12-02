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
    // failure switches (a test turns one on to see how the app copes with a provider that refuses or is unreachable)
    public static boolean throwOnInsert = false;
    public static boolean throwOnBulkInsert = false;
    public static boolean nullQueries = false;
    /** The tracks of EVERY playlist: {audio_id, title, artist, album_id, album, duration ms, year}. */
    public static final List<Object[]> MEMBERS = new ArrayList<>();
    public static final List<String> LOG = new ArrayList<>();
    private static long sNextId = 100;
    /** The music library (TASKS DJ1b): rows by column name; a column a row does not have reads as null. */
    public static final List<java.util.Map<String, Object>> SONGS = new ArrayList<>();
    public static final List<java.util.Map<String, Object>> ALBUMS = new ArrayList<>();
    public static final List<java.util.Map<String, Object>> ARTISTS = new ArrayList<>();

    /** Three artists, three albums, six songs (two per album), the names the lists then show. */
    public static void seedLibrary() {
        final String[] artists = {"Alpha Band", "Beta Trio", "Gamma Ensemble"};
        for (int a = 0; a < 3; a++) {
            final java.util.Map<String, Object> ar = new java.util.HashMap<>();
            ar.put("_id", 10L + a); ar.put("artist", artists[a]); ar.put("artist_key", artists[a].toLowerCase());
            ar.put("number_of_albums", 1); ar.put("number_of_tracks", 2);
            ARTISTS.add(ar);
            final java.util.Map<String, Object> al = new java.util.HashMap<>();
            al.put("_id", 20L + a); al.put("album_id", 20L + a); al.put("album", "Album " + (a + 1)); al.put("album_key", "album " + (a + 1));
            al.put("artist", artists[a]); al.put("artist_id", 10L + a); al.put("numsongs", 2);
            al.put("minyear", 2000 + a); al.put("maxyear", 2000 + a); al.put("album_art", null);
            ALBUMS.add(al);
            for (int s = 0; s < 2; s++) {
                final java.util.Map<String, Object> so = new java.util.HashMap<>();
                final String title = "Song " + (a * 2 + s + 1);
                so.put("_id", 30L + a * 2 + s); so.put("title", title); so.put("title_key", title.toLowerCase());
                so.put("artist", artists[a]); so.put("artist_id", 10L + a); so.put("artist_key", artists[a].toLowerCase());
                so.put("album", "Album " + (a + 1)); so.put("album_id", 20L + a); so.put("album_key", "album " + (a + 1));
                so.put("duration", 180000L + s * 1000); so.put("year", 2000 + a); so.put("track", s + 1);
                so.put("is_music", 1); so.put("date_added", 1700000000L + a * 100 + s); so.put("date_modified", 1700000000L);
                so.put("mime_type", "audio/mpeg"); so.put("_data", "/storage/emulated/0/Music/song" + (a * 2 + s + 1) + ".mp3");
                so.put("_display_name", "song" + (a * 2 + s + 1) + ".mp3"); so.put("_size", 4000000L);
                SONGS.add(so);
            }
        }
    }

    private static Cursor rows(String[] projection, List<java.util.Map<String, Object>> list, Uri uri) {
        return rows(projection, list, uri, null);
    }

    /** Honours the two selections the app uses to fetch known songs: "_id=30" and "_id IN (30,31)". */
    private static Cursor rows(String[] projection, List<java.util.Map<String, Object>> list, Uri uri, String selection) {
        java.util.Set<String> wanted = null;
        if (selection != null) {
            final java.util.regex.Matcher in = java.util.regex.Pattern.compile("_id\\s+IN\\s*\\(([^)]*)\\)").matcher(selection);
            final java.util.regex.Matcher eq = java.util.regex.Pattern.compile("(?<![a-z_])_id\\s*=\\s*(\\d+)").matcher(selection);
            if (in.find()) {
                wanted = new java.util.HashSet<>();
                for (String s : in.group(1).split(",")) wanted.add(s.trim());
            } else if (eq.find()) {
                wanted = new java.util.HashSet<>();
                wanted.add(eq.group(1));
            }
        }
        final String[] cols = projection == null ? new String[]{"_id"} : projection;
        final MatrixCursor c = new MatrixCursor(cols);
        final List<String> seg = uri.getPathSegments();
        String idFilter = null;       // .../media/31 or .../albums/21 or .../artists/10
        String artistFilter = null;   // .../artists/10/albums
        if (seg.size() == 4) idFilter = seg.get(3);
        if (seg.size() == 5 && "albums".equals(seg.get(4))) artistFilter = seg.get(3);
        for (java.util.Map<String, Object> r : list) {
            if (wanted != null && !wanted.contains(String.valueOf(r.get("_id")))) continue;
            if (idFilter != null && !idFilter.equals(String.valueOf(r.get("_id")))) continue;
            if (artistFilter != null && !artistFilter.equals(String.valueOf(r.get("artist_id")))) continue;
            final Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) row[i] = r.get(cols[i]);
            c.addRow(row);
        }
        return c;
    }

    public static void reset() {
        PLAYLISTS.clear();
        MEMBERS.clear();
        throwOnInsert = false;
        throwOnBulkInsert = false;
        nullQueries = false;
        LOG.clear();
        bulkInserted = 0;
        sNextId = 100;
        SONGS.clear();
        ALBUMS.clear();
        ARTISTS.clear();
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
        if (nullQueries) {
            return null;   // a provider that cannot be reached answers a query with null
        }
        if (selection != null && selectionArgs == null) {
            int quotes = 0;
            for (char ch : selection.toCharArray()) if (ch == '\'') quotes++;
            if (quotes % 2 != 0) {   // a name with an apostrophe pasted into the SQL: the real provider rejects the statement
                throw new android.database.sqlite.SQLiteException("unrecognized token: \"" + selection + "\"");
            }
        }
        final List<String> segs = uri.getPathSegments();   // external, audio, media|albums|artists [, id [, albums]]
        if (segs.size() >= 3 && "audio".equals(segs.get(1))) {
            if ("media".equals(segs.get(2))) return rows(projection, SONGS, uri, selection);
            if ("albums".equals(segs.get(2)) || ("artists".equals(segs.get(2)) && segs.size() == 5)) return rows(projection, ALBUMS, uri);
            if ("artists".equals(segs.get(2))) return rows(projection, ARTISTS, uri);
        }
        final String[] cols = projection == null ? new String[]{"_id", "name"} : projection;
        final MatrixCursor c = new MatrixCursor(cols);
        if (isMembers(uri)) {
            int pos = 0;
            for (Object[] m : MEMBERS) {
                final Object[] row = new Object[cols.length];
                for (int i = 0; i < cols.length; i++) {
                    switch (cols[i]) {
                        case "_id": row[i] = 1000 + pos; break;
                        case "audio_id": row[i] = m[0]; break;
                        case "title": row[i] = m[1]; break;
                        case "artist": row[i] = m[2]; break;
                        case "album_id": row[i] = m[3]; break;
                        case "album": row[i] = m[4]; break;
                        case "duration": row[i] = m[5]; break;
                        case "year": row[i] = m[6]; break;
                        case "play_order": row[i] = pos; break;
                        default: row[i] = null;
                    }
                }
                c.addRow(row);
                pos++;
            }
            return c;
        }
        if (isPlaylists(uri)) {
            final List<String> s = uri.getPathSegments();
            final String wantedName = selectionArgs != null && selectionArgs.length == 1 && selection != null
                    && selection.contains("name") && !selection.contains("_id") ? selectionArgs[0] : null;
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
        if (throwOnInsert) {
            throw new SecurityException("test: the provider refuses the insert");
        }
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
        if (throwOnBulkInsert) {
            throw new SecurityException("test: the provider refuses the members");
        }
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
