package com.facebook.imagepipeline.animated.impl;

import android.os.SystemClock;

/* loaded from: classes2.dex */
class RollingStat {
    private static final int WINDOWS = 60;
    private final short[] mStat = new short[60];

    void incrementStats(int toAdd) {
        int newCount;
        long nowMs = SystemClock.uptimeMillis();
        long nowSeconds = nowMs / 1000;
        int statsIndex = (int) (nowSeconds % 60);
        int marker = (int) ((nowSeconds / 60) & 255);
        short[] sArr = this.mStat;
        short bucketData = sArr[statsIndex];
        int prevCount = bucketData & 255;
        int prevMarker = (bucketData >> 8) & 255;
        if (marker != prevMarker) {
            newCount = toAdd;
        } else {
            newCount = prevCount + toAdd;
        }
        int newData = (marker << 8) | newCount;
        sArr[statsIndex] = (short) newData;
    }

    int getSum(int previousSeconds) {
        long nowMs = SystemClock.uptimeMillis();
        long nowSeconds = nowMs / 1000;
        int statsIndexStart = (int) ((nowSeconds - previousSeconds) % 60);
        int currentMarker = (int) ((nowSeconds / 60) & 255);
        int sum = 0;
        for (int i = 0; i < previousSeconds; i++) {
            short bucketData = this.mStat[(statsIndexStart + i) % 60];
            int count = bucketData & 255;
            int marker = (bucketData >> 8) & 255;
            if (marker == currentMarker) {
                sum += count;
            }
        }
        return sum;
    }
}
