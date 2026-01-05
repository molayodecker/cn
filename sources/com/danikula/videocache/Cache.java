package com.danikula.videocache;

/* loaded from: classes2.dex */
public interface Cache {
    void append(byte[] data, int length) throws ProxyCacheException;

    long available() throws ProxyCacheException;

    void close() throws ProxyCacheException;

    void complete() throws ProxyCacheException;

    boolean isCompleted();

    int read(byte[] buffer, long offset, int length) throws ProxyCacheException;
}
