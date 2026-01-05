package com.shuyu.gsyvideoplayer.utils;

import android.app.Activity;
import android.provider.Settings;
import android.view.OrientationEventListener;
import com.shuyu.gsyvideoplayer.video.base.GSYBaseVideoPlayer;

/* loaded from: classes2.dex */
public class OrientationUtils {
    private Activity activity;
    private GSYBaseVideoPlayer gsyVideoPlayer;
    private boolean mClickPort;
    private int mIsLand;
    private OrientationEventListener orientationEventListener;
    private int screenType = 1;
    private boolean mClick = false;
    private boolean mClickLand = false;
    private boolean mEnable = true;
    private boolean mRotateWithSystem = true;

    public OrientationUtils(Activity activity, GSYBaseVideoPlayer gsyVideoPlayer) {
        this.activity = activity;
        this.gsyVideoPlayer = gsyVideoPlayer;
        init();
    }

    private void init() {
        OrientationEventListener orientationEventListener = new OrientationEventListener(this.activity) { // from class: com.shuyu.gsyvideoplayer.utils.OrientationUtils.1
            @Override // android.view.OrientationEventListener
            public void onOrientationChanged(int rotation) {
                boolean autoRotateOn = Settings.System.getInt(OrientationUtils.this.activity.getContentResolver(), "accelerometer_rotation", 0) == 1;
                if (autoRotateOn || !OrientationUtils.this.mRotateWithSystem) {
                    if (OrientationUtils.this.gsyVideoPlayer != null && OrientationUtils.this.gsyVideoPlayer.isVerticalFullByVideoSize()) {
                        return;
                    }
                    if ((rotation >= 0 && rotation <= 30) || rotation >= 330) {
                        if (OrientationUtils.this.mClick) {
                            if (OrientationUtils.this.mIsLand <= 0 || OrientationUtils.this.mClickLand) {
                                OrientationUtils.this.mClickPort = true;
                                OrientationUtils.this.mClick = false;
                                OrientationUtils.this.mIsLand = 0;
                                return;
                            }
                            return;
                        }
                        if (OrientationUtils.this.mIsLand > 0) {
                            OrientationUtils.this.screenType = 1;
                            OrientationUtils.this.activity.setRequestedOrientation(1);
                            if (OrientationUtils.this.gsyVideoPlayer.getFullscreenButton() != null) {
                                if (OrientationUtils.this.gsyVideoPlayer.isIfCurrentIsFullscreen()) {
                                    OrientationUtils.this.gsyVideoPlayer.getFullscreenButton().setImageResource(OrientationUtils.this.gsyVideoPlayer.getShrinkImageRes());
                                } else {
                                    OrientationUtils.this.gsyVideoPlayer.getFullscreenButton().setImageResource(OrientationUtils.this.gsyVideoPlayer.getEnlargeImageRes());
                                }
                            }
                            OrientationUtils.this.mIsLand = 0;
                            OrientationUtils.this.mClick = false;
                            return;
                        }
                        return;
                    }
                    if (rotation >= 230 && rotation <= 310) {
                        if (OrientationUtils.this.mClick) {
                            if (OrientationUtils.this.mIsLand == 1 || OrientationUtils.this.mClickPort) {
                                OrientationUtils.this.mClickLand = true;
                                OrientationUtils.this.mClick = false;
                                OrientationUtils.this.mIsLand = 1;
                                return;
                            }
                            return;
                        }
                        if (OrientationUtils.this.mIsLand != 1) {
                            OrientationUtils.this.screenType = 0;
                            OrientationUtils.this.activity.setRequestedOrientation(0);
                            if (OrientationUtils.this.gsyVideoPlayer.getFullscreenButton() != null) {
                                OrientationUtils.this.gsyVideoPlayer.getFullscreenButton().setImageResource(OrientationUtils.this.gsyVideoPlayer.getShrinkImageRes());
                            }
                            OrientationUtils.this.mIsLand = 1;
                            OrientationUtils.this.mClick = false;
                            return;
                        }
                        return;
                    }
                    if (rotation > 30 && rotation < 95) {
                        if (OrientationUtils.this.mClick) {
                            if (OrientationUtils.this.mIsLand == 2 || OrientationUtils.this.mClickPort) {
                                OrientationUtils.this.mClickLand = true;
                                OrientationUtils.this.mClick = false;
                                OrientationUtils.this.mIsLand = 2;
                                return;
                            }
                            return;
                        }
                        if (OrientationUtils.this.mIsLand != 2) {
                            OrientationUtils.this.screenType = 0;
                            OrientationUtils.this.activity.setRequestedOrientation(8);
                            if (OrientationUtils.this.gsyVideoPlayer.getFullscreenButton() != null) {
                                OrientationUtils.this.gsyVideoPlayer.getFullscreenButton().setImageResource(OrientationUtils.this.gsyVideoPlayer.getShrinkImageRes());
                            }
                            OrientationUtils.this.mIsLand = 2;
                            OrientationUtils.this.mClick = false;
                        }
                    }
                }
            }
        };
        this.orientationEventListener = orientationEventListener;
        orientationEventListener.enable();
    }

    public void resolveByClick() {
        GSYBaseVideoPlayer gSYBaseVideoPlayer;
        if (this.mIsLand == 0 && (gSYBaseVideoPlayer = this.gsyVideoPlayer) != null && gSYBaseVideoPlayer.isVerticalFullByVideoSize()) {
            return;
        }
        this.mClick = true;
        if (this.mIsLand == 0) {
            this.screenType = 0;
            this.activity.setRequestedOrientation(0);
            if (this.gsyVideoPlayer.getFullscreenButton() != null) {
                this.gsyVideoPlayer.getFullscreenButton().setImageResource(this.gsyVideoPlayer.getShrinkImageRes());
            }
            this.mIsLand = 1;
            this.mClickLand = false;
            return;
        }
        this.screenType = 1;
        this.activity.setRequestedOrientation(1);
        if (this.gsyVideoPlayer.getFullscreenButton() != null) {
            if (this.gsyVideoPlayer.isIfCurrentIsFullscreen()) {
                this.gsyVideoPlayer.getFullscreenButton().setImageResource(this.gsyVideoPlayer.getShrinkImageRes());
            } else {
                this.gsyVideoPlayer.getFullscreenButton().setImageResource(this.gsyVideoPlayer.getEnlargeImageRes());
            }
        }
        this.mIsLand = 0;
        this.mClickPort = false;
    }

    public int backToProtVideo() {
        if (this.mIsLand <= 0) {
            return 0;
        }
        this.mClick = true;
        this.activity.setRequestedOrientation(1);
        GSYBaseVideoPlayer gSYBaseVideoPlayer = this.gsyVideoPlayer;
        if (gSYBaseVideoPlayer != null && gSYBaseVideoPlayer.getFullscreenButton() != null) {
            this.gsyVideoPlayer.getFullscreenButton().setImageResource(this.gsyVideoPlayer.getEnlargeImageRes());
        }
        this.mIsLand = 0;
        this.mClickPort = false;
        return 500;
    }

    public boolean isEnable() {
        return this.mEnable;
    }

    public void setEnable(boolean enable) {
        this.mEnable = enable;
        if (enable) {
            this.orientationEventListener.enable();
        } else {
            this.orientationEventListener.disable();
        }
    }

    public void releaseListener() {
        OrientationEventListener orientationEventListener = this.orientationEventListener;
        if (orientationEventListener != null) {
            orientationEventListener.disable();
        }
    }

    public boolean isClick() {
        return this.mClick;
    }

    public void setClick(boolean Click) {
        this.mClick = this.mClick;
    }

    public boolean isClickLand() {
        return this.mClickLand;
    }

    public void setClickLand(boolean ClickLand) {
        this.mClickLand = ClickLand;
    }

    public int getIsLand() {
        return this.mIsLand;
    }

    public void setIsLand(int IsLand) {
        this.mIsLand = IsLand;
    }

    public boolean isClickPort() {
        return this.mClickPort;
    }

    public void setClickPort(boolean ClickPort) {
        this.mClickPort = ClickPort;
    }

    public int getScreenType() {
        return this.screenType;
    }

    public void setScreenType(int screenType) {
        this.screenType = screenType;
    }

    public boolean isRotateWithSystem() {
        return this.mRotateWithSystem;
    }

    public void setRotateWithSystem(boolean rotateWithSystem) {
        this.mRotateWithSystem = rotateWithSystem;
    }
}
