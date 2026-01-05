package com.facebook.common.util;

import javax.annotation.Nullable;

/* loaded from: classes2.dex */
public class HashCodeUtil {
    private static final int X = 31;

    public static int hashCode(@Nullable Object o1) {
        return hashCode(o1 == null ? 0 : o1.hashCode());
    }

    public static int hashCode(@Nullable Object o1, @Nullable Object o2) {
        int iHashCode = 0;
        int iHashCode2 = o1 == null ? 0 : o1.hashCode();
        if (o2 != null) {
            iHashCode = o2.hashCode();
        }
        return hashCode(iHashCode2, iHashCode);
    }

    public static int hashCode(@Nullable Object o1, @Nullable Object o2, @Nullable Object o3) {
        int iHashCode = 0;
        int iHashCode2 = o1 == null ? 0 : o1.hashCode();
        int iHashCode3 = o2 == null ? 0 : o2.hashCode();
        if (o3 != null) {
            iHashCode = o3.hashCode();
        }
        return hashCode(iHashCode2, iHashCode3, iHashCode);
    }

    public static int hashCode(@Nullable Object o1, @Nullable Object o2, @Nullable Object o3, @Nullable Object o4) {
        int iHashCode = 0;
        int iHashCode2 = o1 == null ? 0 : o1.hashCode();
        int iHashCode3 = o2 == null ? 0 : o2.hashCode();
        int iHashCode4 = o3 == null ? 0 : o3.hashCode();
        if (o4 != null) {
            iHashCode = o4.hashCode();
        }
        return hashCode(iHashCode2, iHashCode3, iHashCode4, iHashCode);
    }

    public static int hashCode(@Nullable Object o1, @Nullable Object o2, @Nullable Object o3, @Nullable Object o4, @Nullable Object o5) {
        int iHashCode = 0;
        int iHashCode2 = o1 == null ? 0 : o1.hashCode();
        int iHashCode3 = o2 == null ? 0 : o2.hashCode();
        int iHashCode4 = o3 == null ? 0 : o3.hashCode();
        int iHashCode5 = o4 == null ? 0 : o4.hashCode();
        if (o5 != null) {
            iHashCode = o5.hashCode();
        }
        return hashCode(iHashCode2, iHashCode3, iHashCode4, iHashCode5, iHashCode);
    }

    public static int hashCode(@Nullable Object o1, @Nullable Object o2, @Nullable Object o3, @Nullable Object o4, @Nullable Object o5, @Nullable Object o6) {
        return hashCode(o1 == null ? 0 : o1.hashCode(), o2 == null ? 0 : o2.hashCode(), o3 == null ? 0 : o3.hashCode(), o4 == null ? 0 : o4.hashCode(), o5 == null ? 0 : o5.hashCode(), o6 == null ? 0 : o6.hashCode());
    }

    public static int hashCode(int i1) {
        int acc = i1 + 31;
        return acc;
    }

    public static int hashCode(int i1, int i2) {
        int acc = i1 + 31;
        return (acc * 31) + i2;
    }

    public static int hashCode(int i1, int i2, int i3) {
        int acc = i1 + 31;
        return (((acc * 31) + i2) * 31) + i3;
    }

    public static int hashCode(int i1, int i2, int i3, int i4) {
        int acc = i1 + 31;
        return (((((acc * 31) + i2) * 31) + i3) * 31) + i4;
    }

    public static int hashCode(int i1, int i2, int i3, int i4, int i5) {
        int acc = i1 + 31;
        return (((((((acc * 31) + i2) * 31) + i3) * 31) + i4) * 31) + i5;
    }

    public static int hashCode(int i1, int i2, int i3, int i4, int i5, int i6) {
        int acc = i1 + 31;
        return (((((((((acc * 31) + i2) * 31) + i3) * 31) + i4) * 31) + i5) * 31) + i6;
    }
}
