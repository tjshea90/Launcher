package com.tj.launcher;

import android.app.Activity;
import android.os.Bundle;

/** N4: the "Back to custom" icon (an app icon that acts as the kill switch) and the target of the quick-settings tile. Invisible: switches and finishes. Does nothing in the custom launcher. */
public class BackToCustomActivity extends Activity {
    /** CH1: set by the quick-settings tile ("tile"); the drawer icon starts this activity without it. */
    public static final String EXTRA_VIA = "via";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            if (ReturnReset.isDebuggable(this)) {   // HS9: research switches, debug builds only
                String ex = getIntent().getStringExtra("exp");
                Exp.cur = ex != null ? ex : Exp.kept != null ? Exp.kept : Exp.base;   // "base" = no switch, but the timing lines are written
                if (getIntent().getBooleanExtra("ra_q", false)) { Exp.kept = getIntent().getBooleanExtra("exp_keep", false) ? ex : null; if (Exp.kept == null) Exp.cur = Exp.base; ProfileSession.goToQuickstep(this, "ra"); finish(); overridePendingTransition(0, 0); return; }
                Exp.log("begin exp=" + Exp.cur);
            }
            boolean isTile = PocketRules.VIA_TILE.equals(getIntent().getStringExtra(EXTRA_VIA));   // CH1: the tile says so; the drawer icon has no extra
            if (!Mode.isCustom(this) && ReturnMethods.on(this, isTile ? ReturnMethods.Method.TILE : ReturnMethods.Method.ICON)) {   // each way obeys its own switch
                String via = isTile ? PocketRules.VIA_TILE : PocketRules.VIA_ICON;
                ProfileSession.returnToCustom(this, isTile ? "tile" : "icon", via);
            }
        } catch (Throwable t) { android.util.Log.e("TjBack", "return failed", t); }
        finish();
        overridePendingTransition(0, 0);
    }
}
