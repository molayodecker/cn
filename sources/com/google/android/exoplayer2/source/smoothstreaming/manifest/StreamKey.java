package com.google.android.exoplayer2.source.smoothstreaming.manifest;

/* loaded from: classes2.dex */
public final class StreamKey implements Comparable<StreamKey> {
    public final int streamElementIndex;
    public final int trackIndex;

    public StreamKey(int streamElementIndex, int trackIndex) {
        this.streamElementIndex = streamElementIndex;
        this.trackIndex = trackIndex;
    }

    public String toString() {
        return this.streamElementIndex + "." + this.trackIndex;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StreamKey that = (StreamKey) o;
        return this.streamElementIndex == that.streamElementIndex && this.trackIndex == that.trackIndex;
    }

    public int hashCode() {
        int result = this.streamElementIndex;
        return (result * 31) + this.trackIndex;
    }

    @Override // java.lang.Comparable
    public int compareTo(StreamKey o) {
        int result = this.streamElementIndex - o.streamElementIndex;
        if (result == 0) {
            return this.trackIndex - o.trackIndex;
        }
        return result;
    }
}
