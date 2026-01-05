package com.shuyu.gsyvideoplayer.render.effect;

import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class BrightnessEffect implements GSYVideoGLView.ShaderInterface {
    private float brightnessValue;

    public BrightnessEffect(float brightnessvalue) {
        brightnessvalue = brightnessvalue < 0.1f ? 0.1f : brightnessvalue;
        this.brightnessValue = brightnessvalue > 2.0f ? 2.0f : brightnessvalue;
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        String shader = "#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\nfloat brightness ;\nvarying vec2 vTextureCoord;\nvoid main() {\n  brightness =" + this.brightnessValue + ";\n  vec4 color = texture2D(sTexture, vTextureCoord);\n  gl_FragColor = brightness * color;\n}\n";
        return shader;
    }
}
