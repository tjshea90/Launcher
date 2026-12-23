package com.tj.launcher;

import android.app.Activity;
import android.os.Bundle;

/** SO1 (debug builds only): a blank card. It is never meant to be launched (SoPush removes it while it is only a record in Android's list); if Android does launch it, it goes at once and says so in the log. */
public class SoFillerActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        android.util.Log.i("RA", "filler LAUNCHED " + getIntent().getData());
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
    }
}
