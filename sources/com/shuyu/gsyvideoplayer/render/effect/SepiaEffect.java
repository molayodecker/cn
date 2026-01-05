package com.shuyu.gsyvideoplayer.render.effect;

import android.opengl.GLSurfaceView;
import com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView;

/* loaded from: classes2.dex */
public class SepiaEffect implements GSYVideoGLView.ShaderInterface {
    @Override // com.shuyu.gsyvideoplayer.render.view.GSYVideoGLView.ShaderInterface
    public String getShader(GLSurfaceView mGlSurfaceView) {
        float[] weights = {0.3930664f, 0.3491211f, 0.27197266f, 0.76904297f, 0.68603516f, 0.53564453f, 0.18896484f, 0.16796875f, 0.13085938f};
        String[] matrixString = {"  matrix[0][0]=" + weights[0] + ";\n", "  matrix[0][1]=" + weights[1] + ";\n", "  matrix[0][2]=" + weights[2] + ";\n", "  matrix[1][0]=" + weights[3] + ";\n", "  matrix[1][1]=" + weights[4] + ";\n", "  matrix[1][2]=" + weights[5] + ";\n", "  matrix[2][0]=" + weights[6] + ";\n", "  matrix[2][1]=" + weights[7] + ";\n", "  matrix[2][2]=" + weights[8] + ";\n"};
        StringBuilder sb = new StringBuilder();
        sb.append("#extension GL_OES_EGL_image_external : require\nprecision mediump float;\nuniform samplerExternalOES sTexture;\n mat3 matrix;\nvarying vec2 vTextureCoord;\nvoid main() {\n");
        sb.append(matrixString[0]);
        sb.append(matrixString[1]);
        sb.append(matrixString[2]);
        sb.append(matrixString[3]);
        sb.append(matrixString[4]);
        sb.append(matrixString[5]);
        sb.append(matrixString[6]);
        sb.append(matrixString[7]);
        sb.append(matrixString[8]);
        sb.append("  vec4 color = texture2D(sTexture, vTextureCoord);\n  vec3 new_color = min(matrix * color.rgb, 1.0);\n  gl_FragColor = vec4(new_color.rgb, color.a);\n}\n");
        String shader = sb.toString();
        return shader;
    }
}
