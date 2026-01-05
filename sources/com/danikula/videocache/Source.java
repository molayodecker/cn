package com.danikula.videocache;

/* loaded from: classes2.dex */
public interface Source {
    void close() throws ProxyCacheException;

    long length() throws ProxyCacheException;

    void open(long offset) throws ProxyCacheException;

    int read(byte[] buffer) throws ProxyCacheException;
}
