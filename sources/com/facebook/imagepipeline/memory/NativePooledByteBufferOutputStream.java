package com.facebook.imagepipeline.memory;

import com.facebook.common.internal.Preconditions;
import com.facebook.common.references.CloseableReference;
import java.io.IOException;

/* loaded from: classes2.dex */
public class NativePooledByteBufferOutputStream extends PooledByteBufferOutputStream {
    private CloseableReference<NativeMemoryChunk> mBufRef;
    private int mCount;
    private final NativeMemoryChunkPool mPool;

    public NativePooledByteBufferOutputStream(NativeMemoryChunkPool pool) {
        this(pool, pool.getMinBufferSize());
    }

    public NativePooledByteBufferOutputStream(NativeMemoryChunkPool pool, int initialCapacity) {
        Preconditions.checkArgument(initialCapacity > 0);
        NativeMemoryChunkPool nativeMemoryChunkPool = (NativeMemoryChunkPool) Preconditions.checkNotNull(pool);
        this.mPool = nativeMemoryChunkPool;
        this.mCount = 0;
        this.mBufRef = CloseableReference.of(nativeMemoryChunkPool.get(initialCapacity), nativeMemoryChunkPool);
    }

    @Override // com.facebook.imagepipeline.memory.PooledByteBufferOutputStream
    public NativePooledByteBuffer toByteBuffer() {
        ensureValid();
        return new NativePooledByteBuffer(this.mBufRef, this.mCount);
    }

    @Override // com.facebook.imagepipeline.memory.PooledByteBufferOutputStream
    public int size() {
        return this.mCount;
    }

    @Override // java.io.OutputStream
    public void write(int oneByte) throws IOException {
        byte[] buf = {(byte) oneByte};
        write(buf);
    }

    @Override // java.io.OutputStream
    public void write(byte[] buffer, int offset, int count) throws IOException {
        if (offset < 0 || count < 0 || offset + count > buffer.length) {
            throw new ArrayIndexOutOfBoundsException("length=" + buffer.length + "; regionStart=" + offset + "; regionLength=" + count);
        }
        ensureValid();
        realloc(this.mCount + count);
        this.mBufRef.get().write(this.mCount, buffer, offset, count);
        this.mCount += count;
    }

    @Override // com.facebook.imagepipeline.memory.PooledByteBufferOutputStream, java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws Throwable {
        CloseableReference.closeSafely(this.mBufRef);
        this.mBufRef = null;
        this.mCount = -1;
        super.close();
    }

    void realloc(int newLength) {
        ensureValid();
        if (newLength <= this.mBufRef.get().getSize()) {
            return;
        }
        NativeMemoryChunk newbuf = this.mPool.get(newLength);
        this.mBufRef.get().copy(0, newbuf, 0, this.mCount);
        this.mBufRef.close();
        this.mBufRef = CloseableReference.of(newbuf, this.mPool);
    }

    private void ensureValid() {
        if (!CloseableReference.isValid(this.mBufRef)) {
            throw new InvalidStreamException();
        }
    }

    public static class InvalidStreamException extends RuntimeException {
        public InvalidStreamException() {
            super("OutputStream no longer valid");
        }
    }
}
