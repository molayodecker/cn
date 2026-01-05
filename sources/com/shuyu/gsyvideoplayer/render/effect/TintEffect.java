package com.shuyu.gsyvideoplayer.render.effect;

import android.graphics.Color;
import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class TintEffect implements GSYVideoGLView.ShaderInterface {
    private int mTint;

    public TintEffect(int color) {
        this.mTint = -16776961;
        this.mTint = color;
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        float[] color_ratio = {0.21f, 0.71f, 0.07f};
        String[] color_ratioString = {"color_ratio[0] = " + color_ratio[0] + ";\n", "color_ratio[1] = " + color_ratio[1] + ";\n", "color_ratio[2] = " + color_ratio[2] + ";\n"};
        float[] tint_color = {((float) Color.red(this.mTint)) / 255.0f, ((float) Color.green(this.mTint)) / 255.0f, ((float) Color.blue(this.mTint)) / 255.0f};
        String[] tintString = {"tint[0] = " + tint_color[0] + ";\n", "tint[1] = " + tint_color[1] + ";\n", "tint[2] = " + tint_color[2] + ";\n"};
        StringBuilder sb = new StringBuilder();
        sb.append("#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n vec3 tint;\n vec3 color_ratio;\nvarying vec2 vTextureCoord;\nvoid main() {\n");
        sb.append(color_ratioString[0]);
        sb.append(color_ratioString[1]);
        sb.append(color_ratioString[2]);
        sb.append(tintString[0]);
        sb.append(tintString[1]);
        sb.append(tintString[2]);
        sb.append("  vec4 color = texture2D(sTexture, vTextureCoord);\n  float avg_color = dot(color_ratio, color.rgb);\n  vec3 new_color = min(0.8 * avg_color + 0.2 * tint, 1.0);\n  gl_FragColor = vec4(new_color.rgb, color.a);\n}\n");
        String shader = sb.toString();
        return shader;
    }
}
