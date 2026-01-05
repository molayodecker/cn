package en.openvem.standardv2.utils;

import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.widget.TextView;

/* loaded from: classes3.dex */
public class ViewUtil {
    public static void setTextViewStyles(TextView textView) {
        float x1 = textView.getPaint().measureText(textView.getText().toString());
        textView.getPaint().getTextSize();
        int c1 = Color.parseColor("#FF1186BF");
        int c2 = Color.parseColor("#FFC360FE");
        LinearGradient leftToRightLG = new LinearGradient(0.0f, 0.0f, x1, 0.0f, c1, c2, Shader.TileMode.CLAMP);
        textView.getPaint().setShader(leftToRightLG);
        textView.invalidate();
    }
}
