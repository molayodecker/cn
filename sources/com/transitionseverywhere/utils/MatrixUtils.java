package com.transitionseverywhere.utils;

import android.animation.TypeEvaluator;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import java.lang.reflect.Field;

/* loaded from: classes2.dex */
public class MatrixUtils {
    public static Matrix IDENTITY_MATRIX = new Matrix() { // from class: com.transitionseverywhere.utils.MatrixUtils.1
        void oops() {
            throw new IllegalStateException("Matrix can not be modified");
        }

        @Override // android.graphics.Matrix
        public void set(Matrix src) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void reset() {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setTranslate(float dx, float dy) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setScale(float sx, float sy, float px, float py) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setScale(float sx, float sy) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setRotate(float degrees, float px, float py) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setRotate(float degrees) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setSinCos(float sinValue, float cosValue, float px, float py) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setSinCos(float sinValue, float cosValue) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setSkew(float kx, float ky, float px, float py) {
            oops();
        }

        @Override // android.graphics.Matrix
        public void setSkew(float kx, float ky) {
            oops();
        }

        @Override // android.graphics.Matrix
        public boolean setConcat(Matrix a, Matrix b) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preTranslate(float dx, float dy) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preScale(float sx, float sy, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preScale(float sx, float sy) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preRotate(float degrees, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preRotate(float degrees) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preSkew(float kx, float ky, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preSkew(float kx, float ky) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean preConcat(Matrix other) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postTranslate(float dx, float dy) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postScale(float sx, float sy, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postScale(float sx, float sy) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postRotate(float degrees, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postRotate(float degrees) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postSkew(float kx, float ky, float px, float py) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postSkew(float kx, float ky) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean postConcat(Matrix other) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean setRectToRect(RectF src, RectF dst, Matrix.ScaleToFit stf) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public boolean setPolyToPoly(float[] src, int srcIndex, float[] dst, int dstIndex, int pointCount) {
            oops();
            return false;
        }

        @Override // android.graphics.Matrix
        public void setValues(float[] values) {
            oops();
        }
    };
    private static final Field FIELD_DRAW_MATRIX = ReflectionUtils.getPrivateField(ImageView.class, "mDrawMatrix");

    public static void animateTransform(ImageView imageView, Matrix matrix) throws IllegalAccessException, IllegalArgumentException {
        Drawable drawable = imageView.getDrawable();
        if (matrix == null || drawable.getIntrinsicWidth() == -1 || drawable.getIntrinsicHeight() == -1) {
            drawable.setBounds(0, 0, imageView.getWidth(), imageView.getHeight());
        } else {
            drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
            Matrix drawMatrix = imageView.getImageMatrix();
            if (drawMatrix.isIdentity()) {
                drawMatrix = new Matrix();
                ReflectionUtils.setFieldValue(imageView, FIELD_DRAW_MATRIX, drawMatrix);
            }
            drawMatrix.set(matrix);
        }
        imageView.invalidate();
    }

    public static class MatrixEvaluator implements TypeEvaluator<Matrix> {
        float[] mTempStartValues = new float[9];
        float[] mTempEndValues = new float[9];
        Matrix mTempMatrix = new Matrix();

        @Override // android.animation.TypeEvaluator
        public Matrix evaluate(float fraction, Matrix startValue, Matrix endValue) {
            startValue.getValues(this.mTempStartValues);
            endValue.getValues(this.mTempEndValues);
            for (int i = 0; i < 9; i++) {
                float[] fArr = this.mTempEndValues;
                float f = fArr[i];
                float[] fArr2 = this.mTempStartValues;
                float diff = f - fArr2[i];
                fArr[i] = fArr2[i] + (fraction * diff);
            }
            this.mTempMatrix.setValues(this.mTempEndValues);
            return this.mTempMatrix;
        }
    }

    public static class NullMatrixEvaluator implements TypeEvaluator<Matrix> {
        @Override // android.animation.TypeEvaluator
        public Matrix evaluate(float fraction, Matrix startValue, Matrix endValue) {
            return null;
        }
    }
}
