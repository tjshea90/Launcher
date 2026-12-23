package com.tj.testnotifier;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * CI-only (SO1, emulator section so). My own small card table that starts the way a simple Solitaire does: it draws the 52 cards into bitmaps when it knows its size, reads the saved game, draws the table, and saves the
 * game when it is left. It logs every step under the tag SOLI, so the test knows when the player SEES the table (the first frame that reached the screen), not only when Android called it resumed.
 * {@code settings put global soli_weight N} makes the start heavier (N extra rounds of card drawing), to see what a slower game changes.
 */
public class SoliActivity extends Activity {
    private static boolean processNew = true;   // the first screen of this process = a cold start
    private final long t0 = SystemClock.uptimeMillis();
    private Bitmap[] cards;
    private int[] saved = new int[52];

    private void say(String s) { Log.i("SOLI", s + " pid=" + Process.myPid() + " id=" + Integer.toHexString(System.identityHashCode(this))); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        say("create " + (processNew ? "COLD" : "warm") + " sinceProcess=" + (SystemClock.uptimeMillis() - Process.getStartUptimeMillis()));
        processNew = false;
        load();
        final View table = new View(this) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private boolean first = true;
            @Override protected void onSizeChanged(int w, int h, int ow, int oh) { drawCards(w); }
            @Override protected void onDraw(Canvas c) {
                c.drawColor(Color.rgb(10, 100, 40));
                if (cards != null) {
                    int cw = cards[0].getWidth(), ch = cards[0].getHeight();
                    for (int i = 0; i < 28; i++) { int col = i % 7, row = i / 7; c.drawBitmap(cards[(i + saved[i]) % 52], 8 + col * (cw + 6), 60 + ch + row * 26, p); }
                }
                if (first) { first = false; say("draw"); }
            }
        };
        setContentView(table);
        final ViewTreeObserver o = table.getViewTreeObserver();
        o.registerFrameCommitCallback(new Runnable() { @Override public void run() { say("frame +" + (SystemClock.uptimeMillis() - t0)); } });
    }

    private void drawCards(int w) {
        int cw = Math.max(20, (w - 60) / 7), ch = cw * 3 / 2, rounds = 1 + Math.max(0, Settings.Global.getInt(getContentResolver(), "soli_weight", 0));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        cards = new Bitmap[52];
        for (int r = 0; r < rounds; r++) for (int i = 0; i < 52; i++) {
            Bitmap bm = r == 0 ? Bitmap.createBitmap(cw, ch, Bitmap.Config.RGB_565) : cards[i];
            Canvas c = new Canvas(bm);
            c.drawColor(Color.WHITE);
            p.setStyle(Paint.Style.STROKE); p.setColor(Color.BLACK); c.drawRoundRect(new RectF(1, 1, cw - 1, ch - 1), 6, 6, p);
            p.setStyle(Paint.Style.FILL); p.setColor(i % 26 < 13 ? Color.RED : Color.BLACK); p.setTextSize(cw / 3f);
            c.drawText(String.valueOf(1 + i % 13), 5, cw / 3f, p);
            for (int k = 0; k <= i % 10; k++) c.drawCircle(cw * (1 + k % 3) / 4f, ch * (2 + k / 3) / 6f, cw / 12f, p);
            cards[i] = bm;
        }
        say("cards");
    }

    private void load() {
        try (DataInputStream in = new DataInputStream(new FileInputStream(getFileStreamPath("game")))) { for (int i = 0; i < 52; i++) saved[i] = in.readInt(); } catch (Exception e) { for (int i = 0; i < 52; i++) saved[i] = (i * 17) % 52; }
    }

    @Override protected void onResume() { super.onResume(); say("resume"); }
    @Override protected void onPause() { super.onPause(); say("pause"); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); say(f ? "focus" : "nofocus"); }
    @Override protected void onDestroy() { super.onDestroy(); say("destroy"); }
    @Override protected void onStop() {
        super.onStop();
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(getFileStreamPath("game")))) { for (int i : saved) out.writeInt(i); } catch (Exception ignored) { }
        say("stop");
    }
}
