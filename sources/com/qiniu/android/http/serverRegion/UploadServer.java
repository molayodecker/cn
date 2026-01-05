package com.qiniu.android.http.serverRegion;

import com.qiniu.android.http.request.IUploadServer;

/* loaded from: classes2.dex */
public class UploadServer implements IUploadServer {
    private final String host;
    private final String ip;
    private final Long ipPrefetchedTime;
    private final String serverId;
    private final String source;

    public UploadServer(String serverId, String host, String ip, String source, Long ipPrefetchedTime) {
        this.serverId = serverId;
        this.host = host;
        this.ip = ip;
        this.source = source;
        this.ipPrefetchedTime = ipPrefetchedTime;
    }

    @Override // com.qiniu.android.http.request.IUploadServer
    public String getServerId() {
        return this.serverId;
    }

    @Override // com.qiniu.android.http.request.IUploadServer
    public String getIp() {
        return this.ip;
    }

    @Override // com.qiniu.android.http.request.IUploadServer
    public String getSource() {
        return this.source;
    }

    @Override // com.qiniu.android.http.request.IUploadServer
    public Long getIpPrefetchedTime() {
        return this.ipPrefetchedTime;
    }

    @Override // com.qiniu.android.http.request.IUploadServer
    public String getHost() {
        return this.host;
    }
}
