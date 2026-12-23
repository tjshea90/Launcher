package com.tj.launcher;

import android.app.Activity;
import android.os.Bundle;

/** SO1: a blank card for {@link RecentsPush}. It is not launched: Android only makes its record and its place in the Recents list, and it is taken away half a second later. The one that is launched ({@link RecentsPush#tick}) goes at once. */
public class BlankCardActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!RecentsPush.launched(getIntent().getData())) android.util.Log.w("TjPush", "a blank card was launched (it should not be): " + getIntent().getData());
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
    }
}
