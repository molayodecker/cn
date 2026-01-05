package com.facebook.imagepipeline.animated.impl;

import com.facebook.imagepipeline.animated.util.AnimatedDrawableUtil;

/* loaded from: classes2.dex */
class WhatToKeepCachedArray {
    private final boolean[] mData;

    WhatToKeepCachedArray(int size) {
        this.mData = new boolean[size];
    }

    boolean get(int index) {
        return this.mData[index];
    }

    void setAll(boolean value) {
        int i = 0;
        while (true) {
            boolean[] zArr = this.mData;
            if (i < zArr.length) {
                zArr[i] = value;
                i++;
            } else {
                return;
            }
        }
    }

    void removeOutsideRange(int start, int end) {
        for (int i = 0; i < this.mData.length; i++) {
            if (AnimatedDrawableUtil.isOutsideRange(start, end, i)) {
                this.mData[i] = false;
            }
        }
    }

    void set(int index, boolean value) {
        this.mData[index] = value;
    }
}
