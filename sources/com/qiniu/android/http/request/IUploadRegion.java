package com.qiniu.android.http.request;

import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.ResponseInfo;

/* loaded from: classes2.dex */
public interface IUploadRegion {
    IUploadServer getNextServer(boolean z, ResponseInfo responseInfo, IUploadServer iUploadServer);

    ZoneInfo getZoneInfo();

    boolean isValid();

    void setupRegionData(ZoneInfo zoneInfo);
}
