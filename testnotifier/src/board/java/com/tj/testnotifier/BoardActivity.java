package com.tj.testnotifier;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.View;

/**
 * CI-only (SB1, emulator section sb): a card table that stands in for Solitaire: a felt gradient over the whole screen (so the stock menu's dimming can be measured beside the patch), and for its first five seconds a
 * dark start message over it, the way a game greets the player. A picture taken too early holds the dimmed table. {@code --es felt blue} changes the table while it runs (= a new theme: the stored picture is old).
 */
public class BoardActivity extends Activity {
    static final long MESSAGE_MS = 5000;
    private boolean blue, message = true;
    private View table;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        look(getIntent());
        table = new View(this) {
            private final Paint p = new Paint();
            @Override protected void onDraw(Canvas c) {
                int w = getWidth(), h = getHeight();
                p.setShader(new LinearGradient(0, 0, w, h, blue ? Color.rgb(12, 20, 60) : Color.rgb(8, 40, 14), blue ? Color.rgb(70, 110, 220) : Color.rgb(60, 190, 90), Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                if (message) c.drawColor(Color.argb(140, 0, 0, 0));
            }
        };
        table.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        setContentView(table);
        table.postDelayed(new Runnable() { @Override public void run() { message = false; table.invalidate(); } }, MESSAGE_MS);
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); look(i); table.invalidate(); }

    private void look(Intent i) { String f = i == null ? null : i.getStringExtra("felt"); if (f != null) blue = "blue".equals(f); }
}
