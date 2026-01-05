package en.openvem.standardv2.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.GridView;

/* loaded from: classes3.dex */
public class SourcePanelGridView extends GridView {
    public SourcePanelGridView(Context context) {
        super(context);
    }

    public SourcePanelGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SourcePanelGridView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == 2) {
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }
}
