package com.shuyu.gsyvideoplayer.render.effect;

import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class VignetteEffect implements GSYVideoGLView.ShaderInterface {
    private float mScale;
    private int mWidth = 0;
    private int mHeight = 0;
    private final float mShade = 0.85f;

    public VignetteEffect(float scale) {
        this.mScale = 0.0f;
        scale = scale < 0.0f ? 0.0f : scale;
        this.mScale = scale > 1.0f ? 1.0f : scale;
    }

    private void initValues(GLSurfaceView mGlSurfaceView) {
        this.mWidth = mGlSurfaceView.getWidth();
        this.mHeight = mGlSurfaceView.getHeight();
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        initValues(mGlSurfaceView);
        float[] scale = new float[2];
        int i = this.mWidth;
        int i2 = this.mHeight;
        if (i > i2) {
            scale[0] = 1.0f;
            scale[1] = i2 / i;
        } else {
            scale[0] = i / i2;
            scale[1] = 1.0f;
        }
        float max_dist = ((float) Math.sqrt((scale[0] * scale[0]) + (scale[1] * scale[1]))) * 0.5f;
        String[] scaleString = {"scale[0] = " + scale[0] + ";\n", "scale[1] = " + scale[1] + ";\n"};
        String inv_max_distString = "inv_max_dist = " + (1.0f / max_dist) + ";\n";
        String rangeString = "range = " + (1.3f - (((float) Math.sqrt(this.mScale)) * 0.7f)) + ";\n";
        String shader = "#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n float range;\n float inv_max_dist;\n float shade;\n vec2 scale;\nvarying vec2 vTextureCoord;\nvoid main() {\n" + scaleString[0] + scaleString[1] + inv_max_distString + "shade = 0.85;\n" + rangeString + "  const float slope = 20.0;\n  vec2 coord = vTextureCoord - vec2(0.5, 0.5);\n  float dist = length(coord * scale);\n  float lumen = shade / (1.0 + exp((dist * inv_max_dist - range) * slope)) + (1.0 - shade);\n  vec4 color = texture2D(sTexture, vTextureCoord);\n  gl_FragColor = vec4(color.rgb * lumen, color.a);\n}\n";
        return shader;
    }
}
