package en.openvem.standardv2.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;

/* loaded from: classes3.dex */
public class KeypadFocus {
    public void NummericeKeypad(Context context, final ImageView pos_close_image) {
        SharedPreferences userSettings = context.getSharedPreferences("setting", 0);
        Boolean isInitScanner = Boolean.valueOf(userSettings.getBoolean("numeric_keypad_status", true));
        if (isInitScanner.booleanValue()) {
            pos_close_image.setFocusable(true);
            pos_close_image.requestFocus();
            pos_close_image.setOnKeyListener(new View.OnKeyListener() { // from class: en.openvem.standardv2.utils.KeypadFocus.1
                @Override // android.view.View.OnKeyListener
                public boolean onKey(View view, int keyCode, KeyEvent event) {
                    if (keyCode == 111) {
                        Log.i("keypadFocus", "点击了KEYCODE_ESCAPE");
                        pos_close_image.performClick();
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}
