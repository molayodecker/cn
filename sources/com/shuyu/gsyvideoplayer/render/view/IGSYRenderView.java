package com.shuyu.gsyvideoplayer.render.view;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.view.View;
import com.shuyu.gsyvideoplayer.listener.GSYVideoShotListener;
import com.shuyu.gsyvideoplayer.listener.GSYVideoShotSaveListener;
import com.shuyu.gsyvideoplayer.render.glrender.GSYVideoGLViewBaseRender;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;
import com.shuyu.gsyvideoplayer.render.view.listener.IGSYSurfaceListener;
import com.shuyu.gsyvideoplayer.utils.MeasureHelper;
import java.io.File;

/* loaded from: classes2.dex */
public interface IGSYRenderView {
    IGSYSurfaceListener getIGSYSurfaceListener();

    View getRenderView();

    int getSizeH();

    int getSizeW();

    Bitmap initCover();

    Bitmap initCoverHigh();

    void onRenderPause();

    void onRenderResume();

    void releaseRenderAll();

    void saveFrame(final File file, final boolean high, final GSYVideoShotSaveListener gsyVideoShotSaveListener);

    void setGLEffectFilter(GSYVideoGLView.ShaderInterface effectFilter);

    void setGLMVPMatrix(float[] MVPMatrix);

    void setGLRenderer(GSYVideoGLViewBaseRender renderer);

    void setIGSYSurfaceListener(IGSYSurfaceListener surfaceListener);

    void setRenderMode(int mode);

    void setRenderTransform(Matrix transform);

    void setVideoParamsListener(MeasureHelper.MeasureFormVideoParamsListener listener);

    void taskShotPic(GSYVideoShotListener gsyVideoShotListener, boolean shotHigh);
}
