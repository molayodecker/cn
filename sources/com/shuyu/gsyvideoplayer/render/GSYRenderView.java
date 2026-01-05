package com.shuyu.gsyvideoplayer.render;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import com.shuyu.gsyvideoplayer.listener.GSYVideoShotListener;
import com.shuyu.gsyvideoplayer.listener.GSYVideoShotSaveListener;
import com.shuyu.gsyvideoplayer.render.glrender.GSYVideoGLViewBaseRender;
import com.shuyu.gsyvideoplayer.render.view.GSYSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYTextureView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;
import com.shuyu.gsyvideoplayer.render.view.IGSYRenderView;
import com.shuyu.gsyvideoplayer.render.view.listener.IGSYSurfaceListener;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.utils.MeasureHelper;
import java.io.File;

/* loaded from: classes2.dex */
public class GSYRenderView {
    protected IGSYRenderView mShowView;

    public void requestLayout() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.getRenderView().requestLayout();
        }
    }

    public float getRotation() {
        return this.mShowView.getRenderView().getRotation();
    }

    public void setRotation(float rotation) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.getRenderView().setRotation(rotation);
        }
    }

    public void invalidate() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.getRenderView().invalidate();
        }
    }

    public int getWidth() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            return iGSYRenderView.getRenderView().getWidth();
        }
        return 0;
    }

    public int getHeight() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            return iGSYRenderView.getRenderView().getHeight();
        }
        return 0;
    }

    public View getShowView() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            return iGSYRenderView.getRenderView();
        }
        return null;
    }

    public ViewGroup.LayoutParams getLayoutParams() {
        return this.mShowView.getRenderView().getLayoutParams();
    }

    public void setLayoutParams(ViewGroup.LayoutParams layoutParams) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.getRenderView().setLayoutParams(layoutParams);
        }
    }

    public void addView(final Context context, final ViewGroup textureViewContainer, final int rotate, final IGSYSurfaceListener gsySurfaceListener, final MeasureHelper.MeasureFormVideoParamsListener videoParamsListener, final GSYVideoGLView.ShaderInterface effect, final float[] transform, final GSYVideoGLViewBaseRender customRender, int mode) {
        if (GSYVideoType.getRenderType() == 1) {
            this.mShowView = GSYSurfaceView.addSurfaceView(context, textureViewContainer, rotate, gsySurfaceListener, videoParamsListener);
        } else if (GSYVideoType.getRenderType() == 2) {
            this.mShowView = GSYVideoGLView.addGLView(context, textureViewContainer, rotate, gsySurfaceListener, videoParamsListener, effect, transform, customRender, mode);
        } else {
            this.mShowView = GSYTextureView.addTextureView(context, textureViewContainer, rotate, gsySurfaceListener, videoParamsListener);
        }
    }

    public void setTransform(Matrix transform) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.setRenderTransform(transform);
        }
    }

    public Bitmap initCover() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            return iGSYRenderView.initCover();
        }
        return null;
    }

    public Bitmap initCoverHigh() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            return iGSYRenderView.initCoverHigh();
        }
        return null;
    }

    public void taskShotPic(GSYVideoShotListener gsyVideoShotListener) {
        taskShotPic(gsyVideoShotListener, false);
    }

    public void taskShotPic(GSYVideoShotListener gsyVideoShotListener, boolean shotHigh) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.taskShotPic(gsyVideoShotListener, shotHigh);
        }
    }

    public void saveFrame(final File file, GSYVideoShotSaveListener gsyVideoShotSaveListener) {
        saveFrame(file, false, gsyVideoShotSaveListener);
    }

    public void saveFrame(final File file, final boolean high, final GSYVideoShotSaveListener gsyVideoShotSaveListener) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.saveFrame(file, high, gsyVideoShotSaveListener);
        }
    }

    public void onResume() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.onRenderResume();
        }
    }

    public void onPause() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.onRenderPause();
        }
    }

    public void releaseAll() {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.releaseRenderAll();
        }
    }

    public void setGLRenderMode(int mode) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.setRenderMode(mode);
        }
    }

    public void setGLRenderer(GSYVideoGLViewBaseRender renderer) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.setGLRenderer(renderer);
        }
    }

    public void setMatrixGL(float[] matrixGL) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.setGLMVPMatrix(matrixGL);
        }
    }

    public void setEffectFilter(GSYVideoGLView.ShaderInterface effectFilter) {
        IGSYRenderView iGSYRenderView = this.mShowView;
        if (iGSYRenderView != null) {
            iGSYRenderView.setGLEffectFilter(effectFilter);
        }
    }

    public static void addToParent(ViewGroup textureViewContainer, View render) {
        int params = getTextureParams();
        if (textureViewContainer instanceof RelativeLayout) {
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(params, params);
            layoutParams.addRule(13);
            textureViewContainer.addView(render, layoutParams);
        } else if (textureViewContainer instanceof FrameLayout) {
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(params, params);
            layoutParams2.gravity = 17;
            textureViewContainer.addView(render, layoutParams2);
        }
    }

    public static int getTextureParams() {
        boolean typeChanged = GSYVideoType.getShowType() != 0;
        return typeChanged ? -2 : -1;
    }
}
