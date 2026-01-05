package com.shuyu.gsyvideoplayer.view;

import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import com.shuyu.gsyvideoplayer.video.base.GSYBaseVideoPlayer;

/* loaded from: classes2.dex */
public class SmallVideoTouch implements View.OnTouchListener {
    private int _xDelta;
    private int _yDelta;
    private int mDownX;
    private int mDownY;
    private GSYBaseVideoPlayer mGsyBaseVideoPlayer;
    private int mMarginLeft;
    private int mMarginTop;

    public SmallVideoTouch(GSYBaseVideoPlayer gsyBaseVideoPlayer, int marginLeft, int marginTop) {
        this.mMarginLeft = marginLeft;
        this.mMarginTop = marginTop;
        this.mGsyBaseVideoPlayer = gsyBaseVideoPlayer;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent event) {
        int X = (int) event.getRawX();
        int Y = (int) event.getRawY();
        switch (event.getAction() & 255) {
            case 0:
                this.mDownX = X;
                this.mDownY = Y;
                FrameLayout.LayoutParams lParams = (FrameLayout.LayoutParams) this.mGsyBaseVideoPlayer.getLayoutParams();
                this._xDelta = X - lParams.leftMargin;
                this._yDelta = Y - lParams.topMargin;
                return false;
            case 1:
                return Math.abs(this.mDownY - Y) >= 5 || Math.abs(this.mDownX - X) >= 5;
            case 2:
                FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.mGsyBaseVideoPlayer.getLayoutParams();
                layoutParams.leftMargin = X - this._xDelta;
                layoutParams.topMargin = Y - this._yDelta;
                int i = layoutParams.leftMargin;
                int i2 = this.mMarginLeft;
                if (i >= i2) {
                    layoutParams.leftMargin = i2;
                }
                int i3 = layoutParams.topMargin;
                int i4 = this.mMarginTop;
                if (i3 >= i4) {
                    layoutParams.topMargin = i4;
                }
                if (layoutParams.leftMargin <= 0) {
                    layoutParams.leftMargin = 0;
                }
                if (layoutParams.topMargin <= 0) {
                    layoutParams.topMargin = 0;
                }
                this.mGsyBaseVideoPlayer.setLayoutParams(layoutParams);
                return false;
            default:
                return false;
        }
    }
}
