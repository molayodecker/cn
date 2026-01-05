package com.shuyu.gsyvideoplayer.render.effect;

import android.graphics.Color;
import android.opengl.GLSurfaceView;
import androidx.core.view.InputDeviceCompat;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class DuotoneEffect implements GSYVideoGLView.ShaderInterface {
    private int mFirstColor;
    private int mSecondColor;

    public DuotoneEffect(int mFirstColor, int mSecondColor) {
        this.mFirstColor = -65281;
        this.mSecondColor = InputDeviceCompat.SOURCE_ANY;
        this.mFirstColor = mFirstColor;
        this.mSecondColor = mSecondColor;
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        float[] first = {Color.red(this.mFirstColor) / 255.0f, Color.green(this.mFirstColor) / 255.0f, Color.blue(this.mFirstColor) / 255.0f};
        float[] second = {Color.red(this.mSecondColor) / 255.0f, Color.green(this.mSecondColor) / 255.0f, Color.blue(this.mSecondColor) / 255.0f};
        String[] firstColorString = {"first[0] = " + first[0] + ";\n", "first[1] = " + first[1] + ";\n", "first[2] = " + first[2] + ";\n"};
        String[] secondColorString = {"second[0] = " + second[0] + ";\n", "second[1] = " + second[1] + ";\n", "second[2] = " + second[2] + ";\n"};
        StringBuilder sb = new StringBuilder();
        sb.append("#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n vec3 first;\n vec3 second;\nvarying vec2 vTextureCoord;\nvoid main() {\n");
        sb.append(firstColorString[0]);
        sb.append(firstColorString[1]);
        sb.append(firstColorString[2]);
        sb.append(secondColorString[0]);
        sb.append(secondColorString[1]);
        sb.append(secondColorString[2]);
        sb.append("  vec4 color = texture2D(sTexture, vTextureCoord);\n  float energy = (color.r + color.g + color.b) * 0.3333;\n  vec3 new_color = (1.0 - energy) * first + energy * second;\n  gl_FragColor = vec4(new_color.rgb, color.a);\n}\n");
        String shader = sb.toString();
        return shader;
    }
}
