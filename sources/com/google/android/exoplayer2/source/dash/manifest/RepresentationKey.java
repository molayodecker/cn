package com.google.android.exoplayer2.source.dash.manifest;

/* loaded from: classes2.dex */
public final class RepresentationKey implements Comparable<RepresentationKey> {
    public final int adaptationSetIndex;
    public final int periodIndex;
    public final int representationIndex;

    public RepresentationKey(int periodIndex, int adaptationSetIndex, int representationIndex) {
        this.periodIndex = periodIndex;
        this.adaptationSetIndex = adaptationSetIndex;
        this.representationIndex = representationIndex;
    }

    public String toString() {
        return this.periodIndex + "." + this.adaptationSetIndex + "." + this.representationIndex;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RepresentationKey that = (RepresentationKey) o;
        return this.periodIndex == that.periodIndex && this.adaptationSetIndex == that.adaptationSetIndex && this.representationIndex == that.representationIndex;
    }

    public int hashCode() {
        int result = this.periodIndex;
        return (((result * 31) + this.adaptationSetIndex) * 31) + this.representationIndex;
    }

    @Override // java.lang.Comparable
    public int compareTo(RepresentationKey o) {
        int result = this.periodIndex - o.periodIndex;
        if (result == 0) {
            int result2 = this.adaptationSetIndex - o.adaptationSetIndex;
            if (result2 == 0) {
                return this.representationIndex - o.representationIndex;
            }
            return result2;
        }
        return result;
    }
}
