package com.transitionseverywhere;

import android.content.Context;
import android.graphics.Path;
import android.util.AttributeSet;

/* loaded from: classes2.dex */
public abstract class PathMotion {
    public static final PathMotion STRAIGHT_PATH_MOTION = new PathMotion() { // from class: com.transitionseverywhere.PathMotion.1
        @Override // com.transitionseverywhere.PathMotion
        public Path getPath(float startX, float startY, float endX, float endY) {
            Path path = new Path();
            path.moveTo(startX, startY);
            path.lineTo(endX, endY);
            return path;
        }
    };

    public abstract Path getPath(float f, float f2, float f3, float f4);

    public PathMotion() {
    }

    public PathMotion(Context context, AttributeSet attrs) {
    }
}
