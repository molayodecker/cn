package com.shuyu.gsyvideoplayer.render.effect;

import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class FillLightEffect implements GSYVideoGLView.ShaderInterface {
    private float strength;

    public FillLightEffect(float strength) {
        this.strength = 0.0f;
        strength = strength < 0.0f ? 0.0f : strength;
        this.strength = strength > 1.0f ? 1.0f : strength;
    }

    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        float amt = 1.0f - this.strength;
        float mult = 1.0f / ((0.7f * amt) + 0.3f);
        float faded = ((1.0f - 0.3f) * mult) + 0.3f;
        float igamma = 1.0f / faded;
        String multString = "mult = " + mult + ";\n";
        String igammaString = "igamma = " + igamma + ";\n";
        String shader = "#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n float mult;\n float igamma;\nvarying vec2 vTextureCoord;\nvoid main()\n{\n" + multString + igammaString + "  const vec3 color_weights = vec3(0.25, 0.5, 0.25);\n  vec4 color = texture2D(sTexture, vTextureCoord);\n  float lightmask = dot(color.rgb, color_weights);\n  float backmask = (1.0 - lightmask);\n  vec3 ones = vec3(1.0, 1.0, 1.0);\n  vec3 diff = pow(mult * color.rgb, igamma * ones) - color.rgb;\n  diff = min(diff, 1.0);\n  vec3 new_color = min(color.rgb + diff * backmask, 1.0);\n  gl_FragColor = vec4(new_color, color.a);\n}\n";
        return shader;
    }
}
