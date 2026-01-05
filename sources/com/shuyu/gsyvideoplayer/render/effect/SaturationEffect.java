package com.shuyu.gsyvideoplayer.render.effect;

import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class SaturationEffect implements GSYVideoGLView.ShaderInterface {
    private float scale;

    public SaturationEffect(float scale) {
        this.scale = 0.0f;
        this.scale = scale;
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        float[] weights = {0.25f, 0.625f, 0.125f};
        float[] exponents = new float[3];
        String[] weightsString = new String[3];
        String[] exponentsString = {"", "", ""};
        String scaleString = "";
        float f = this.scale;
        if (f > 0.0f) {
            exponents[0] = (0.9f * f) + 1.0f;
            exponents[1] = (2.1f * f) + 1.0f;
            exponents[2] = (f * 2.7f) + 1.0f;
            exponentsString[0] = "exponents[0] = " + exponents[0] + ";\n";
            exponentsString[1] = "exponents[1] = " + exponents[1] + ";\n";
            exponentsString[2] = "exponents[2] = " + exponents[2] + ";\n";
        } else {
            scaleString = "scale = " + (this.scale + 1.0f) + ";\n";
        }
        weightsString[0] = "weights[0] = " + weights[0] + ";\n";
        weightsString[1] = "weights[1] = " + weights[1] + ";\n";
        weightsString[2] = "weights[2] = " + weights[2] + ";\n";
        String shiftString = "shift = 0.003921569;\n";
        String shader = "#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n float scale;\n float shift;\n vec3 weights;\n vec3 exponents;\nvarying vec2 vTextureCoord;\nvoid main() {\n" + weightsString[0] + weightsString[1] + weightsString[2] + shiftString + scaleString + "  vec4 oldcolor = texture2D(sTexture, vTextureCoord);\n  float kv = dot(oldcolor.rgb, weights) + shift;\n  vec3 new_color = scale * oldcolor.rgb + (1.0 - scale) * kv;\n  gl_FragColor= vec4(new_color, oldcolor.a);\n" + weightsString[0] + weightsString[1] + weightsString[2] + exponentsString[0] + exponentsString[1] + exponentsString[2] + "  vec4 color = texture2D(sTexture, vTextureCoord);\n  float de = dot(color.rgb, weights);\n  float inv_de = 1.0 / de;\n  vec3 verynew_color = de * pow(color.rgb * inv_de, exponents);\n  float max_color = max(max(max(verynew_color.r, verynew_color.g), verynew_color.b), 1.0);\n  gl_FragColor = gl_FragColor+vec4(verynew_color / max_color, color.a);\n}\n";
        return shader;
    }
}
