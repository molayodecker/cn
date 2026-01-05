package com.facebook.imagepipeline.common;

import com.facebook.common.internal.Preconditions;
import com.facebook.common.util.HashCodeUtil;
import java.util.Locale;

/* loaded from: classes2.dex */
public class ResizeOptions {
    public final int height;
    public final int width;

    public ResizeOptions(int width, int height) {
        Preconditions.checkArgument(width > 0);
        Preconditions.checkArgument(height > 0);
        this.width = width;
        this.height = height;
    }

    public int hashCode() {
        return HashCodeUtil.hashCode(this.width, this.height);
    }

    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof ResizeOptions)) {
            return false;
        }
        ResizeOptions that = (ResizeOptions) other;
        return this.width == that.width && this.height == that.height;
    }

    public String toString() {
        return String.format((Locale) null, "%dx%d", Integer.valueOf(this.width), Integer.valueOf(this.height));
    }
}
