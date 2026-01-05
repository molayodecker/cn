package com.shuyu.gsyvideoplayer.utils;

import android.view.View;
import java.lang.ref.WeakReference;

/* loaded from: classes2.dex */
public final class MeasureHelper {
    private int mCurrentAspectRatio = 0;
    private int mMeasuredHeight;
    private int mMeasuredWidth;
    private final MeasureFormVideoParamsListener mParamsListener;
    private int mVideoHeight;
    private int mVideoRotationDegree;
    private int mVideoSarDen;
    private int mVideoSarNum;
    private int mVideoWidth;
    private WeakReference<View> mWeakView;

    public interface MeasureFormVideoParamsListener {
        int getCurrentVideoHeight();

        int getCurrentVideoWidth();

        int getVideoSarDen();

        int getVideoSarNum();
    }

    public MeasureHelper(View view, MeasureFormVideoParamsListener listener) {
        this.mParamsListener = listener;
        this.mWeakView = new WeakReference<>(view);
    }

    public View getView() {
        WeakReference<View> weakReference = this.mWeakView;
        if (weakReference == null) {
            return null;
        }
        return weakReference.get();
    }

    public void setVideoSize(int videoWidth, int videoHeight) {
        this.mVideoWidth = videoWidth;
        this.mVideoHeight = videoHeight;
    }

    public void setVideoSampleAspectRatio(int videoSarNum, int videoSarDen) {
        this.mVideoSarNum = videoSarNum;
        this.mVideoSarDen = videoSarDen;
    }

    public void setVideoRotation(int videoRotationDegree) {
        this.mVideoRotationDegree = videoRotationDegree;
    }

    public void doMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float displayAspectRatio;
        int i;
        this.mCurrentAspectRatio = GSYVideoType.getShowType();
        int i2 = this.mVideoRotationDegree;
        if (i2 == 90 || i2 == 270) {
            widthMeasureSpec = heightMeasureSpec;
            heightMeasureSpec = widthMeasureSpec;
        }
        int tempSpec = this.mVideoWidth;
        int width = View.getDefaultSize(tempSpec, widthMeasureSpec);
        int height = View.getDefaultSize(this.mVideoHeight, heightMeasureSpec);
        if (this.mCurrentAspectRatio == -4) {
            width = widthMeasureSpec;
            height = heightMeasureSpec;
        } else if (this.mVideoWidth > 0 && this.mVideoHeight > 0) {
            int widthSpecMode = View.MeasureSpec.getMode(widthMeasureSpec);
            int widthSpecSize = View.MeasureSpec.getSize(widthMeasureSpec);
            int heightSpecMode = View.MeasureSpec.getMode(heightMeasureSpec);
            int heightSpecSize = View.MeasureSpec.getSize(heightMeasureSpec);
            if (widthSpecMode == Integer.MIN_VALUE && heightSpecMode == Integer.MIN_VALUE) {
                float specAspectRatio = widthSpecSize / heightSpecSize;
                int i3 = this.mCurrentAspectRatio;
                switch (i3) {
                    case 1:
                        displayAspectRatio = 1.7777778f;
                        int i4 = this.mVideoRotationDegree;
                        if (i4 == 90 || i4 == 270) {
                            displayAspectRatio = 1.0f / 1.7777778f;
                            break;
                        }
                    case 2:
                        displayAspectRatio = 1.3333334f;
                        int i5 = this.mVideoRotationDegree;
                        if (i5 == 90 || i5 == 270) {
                            displayAspectRatio = 1.0f / 1.3333334f;
                            break;
                        }
                    default:
                        displayAspectRatio = this.mVideoWidth / this.mVideoHeight;
                        int i6 = this.mVideoSarNum;
                        if (i6 > 0 && (i = this.mVideoSarDen) > 0) {
                            displayAspectRatio = (i6 * displayAspectRatio) / i;
                            break;
                        }
                        break;
                }
                boolean shouldBeWider = displayAspectRatio > specAspectRatio;
                switch (i3) {
                    case 0:
                    case 1:
                    case 2:
                        if (shouldBeWider) {
                            width = widthSpecSize;
                            height = (int) (width / displayAspectRatio);
                            break;
                        } else {
                            width = (int) (heightSpecSize * displayAspectRatio);
                            height = heightSpecSize;
                            break;
                        }
                    case 3:
                    default:
                        if (shouldBeWider) {
                            width = Math.min(this.mVideoWidth, widthSpecSize);
                            height = (int) (width / displayAspectRatio);
                            break;
                        } else {
                            int height2 = Math.min(this.mVideoHeight, heightSpecSize);
                            width = (int) (height2 * displayAspectRatio);
                            height = height2;
                            break;
                        }
                    case 4:
                        if (shouldBeWider) {
                            width = (int) (heightSpecSize * displayAspectRatio);
                            height = heightSpecSize;
                            break;
                        } else {
                            width = widthSpecSize;
                            height = (int) (width / displayAspectRatio);
                            break;
                        }
                }
            } else if (widthSpecMode == 1073741824 && heightSpecMode == 1073741824) {
                width = widthSpecSize;
                height = heightSpecSize;
                int i7 = this.mVideoWidth;
                int i8 = i7 * height;
                int i9 = this.mVideoHeight;
                if (i8 < width * i9) {
                    width = (i7 * height) / i9;
                } else if (i7 * height > width * i9) {
                    height = (i9 * width) / i7;
                }
            } else if (widthSpecMode == 1073741824) {
                width = widthSpecSize;
                height = (this.mVideoHeight * width) / this.mVideoWidth;
                if (heightSpecMode == Integer.MIN_VALUE && height > heightSpecSize) {
                    height = heightSpecSize;
                }
            } else if (heightSpecMode == 1073741824) {
                height = heightSpecSize;
                width = (this.mVideoWidth * height) / this.mVideoHeight;
                if (widthSpecMode == Integer.MIN_VALUE && width > widthSpecSize) {
                    width = widthSpecSize;
                }
            } else {
                width = this.mVideoWidth;
                int height3 = this.mVideoHeight;
                if (heightSpecMode == Integer.MIN_VALUE && height3 > heightSpecSize) {
                    height = heightSpecSize;
                    width = (this.mVideoWidth * heightSpecSize) / this.mVideoHeight;
                } else {
                    height = height3;
                }
                if (widthSpecMode == Integer.MIN_VALUE && width > widthSpecSize) {
                    width = widthSpecSize;
                    height = (this.mVideoHeight * width) / this.mVideoWidth;
                }
            }
        }
        this.mMeasuredWidth = width;
        this.mMeasuredHeight = height;
    }

    public void prepareMeasure(int widthMeasureSpec, int heightMeasureSpec, int rotate) {
        MeasureFormVideoParamsListener measureFormVideoParamsListener = this.mParamsListener;
        if (measureFormVideoParamsListener != null) {
            try {
                int videoWidth = measureFormVideoParamsListener.getCurrentVideoWidth();
                int videoHeight = this.mParamsListener.getCurrentVideoHeight();
                Debuger.printfLog("videoWidth: " + videoWidth + " videoHeight: " + videoHeight);
                int videoSarNum = this.mParamsListener.getVideoSarNum();
                int videoSarDen = this.mParamsListener.getVideoSarDen();
                if (videoWidth > 0 && videoHeight > 0) {
                    setVideoSampleAspectRatio(videoSarNum, videoSarDen);
                    setVideoSize(videoWidth, videoHeight);
                }
                setVideoRotation(rotate);
                doMeasure(widthMeasureSpec, heightMeasureSpec);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public int getMeasuredWidth() {
        return this.mMeasuredWidth;
    }

    public int getMeasuredHeight() {
        return this.mMeasuredHeight;
    }

    public void setAspectRatio(int aspectRatio) {
        this.mCurrentAspectRatio = aspectRatio;
    }
}
