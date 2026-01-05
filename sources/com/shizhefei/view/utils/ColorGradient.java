package com.shizhefei.view.utils;

import android.graphics.Color;

/* loaded from: classes2.dex */
public class ColorGradient {
    private int color1;
    private int[] color1Values;
    private int color2;
    private int[] color2Values;
    private int count;

    public ColorGradient(int color1, int color2, int count) {
        this.color1 = color1;
        this.color2 = color2;
        this.count = count;
        this.color1Values = toColorValue(color1);
        this.color2Values = toColorValue(color2);
    }

    public int getColor(int i) {
        int[] result = new int[4];
        int j = 0;
        while (true) {
            int[] iArr = this.color2Values;
            if (j < iArr.length) {
                int[] iArr2 = this.color1Values;
                double d = iArr2[j];
                double d2 = iArr[j] - iArr2[j];
                Double.isNaN(d2);
                double d3 = this.count;
                Double.isNaN(d3);
                double d4 = (d2 * 1.0d) / d3;
                double d5 = i;
                Double.isNaN(d5);
                Double.isNaN(d);
                result[j] = (int) (d + (d4 * d5));
                j++;
            } else {
                return Color.argb(result[0], result[1], result[2], result[3]);
            }
        }
    }

    private int[] toColorValue(int color) {
        int[] values = {Color.alpha(color), Color.red(color), Color.green(color), Color.blue(color)};
        return values;
    }

    public int getColor1() {
        return this.color1;
    }

    public int getColor2() {
        return this.color2;
    }

    public int getCount() {
        return this.count;
    }
}
