package com.qiniu.android.http.metrics;

import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.request.IUploadRegion;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes2.dex */
public class UploadTaskMetrics {
    private HashMap<String, UploadRegionRequestMetrics> metricsInfo = new HashMap<>();
    public ArrayList<IUploadRegion> regions;

    public UploadTaskMetrics(ArrayList<IUploadRegion> regions) {
        this.regions = regions;
    }

    public long totalElapsedTime() {
        long time = 0;
        for (String key : this.metricsInfo.keySet()) {
            UploadRegionRequestMetrics metrics = this.metricsInfo.get(key);
            if (metrics != null) {
                time += metrics.totalElapsedTime();
            }
        }
        return time;
    }

    public Long requestCount() {
        long count = 0;
        for (String key : this.metricsInfo.keySet()) {
            UploadRegionRequestMetrics metrics = this.metricsInfo.get(key);
            if (metrics != null) {
                count += metrics.requestCount().intValue();
            }
        }
        return Long.valueOf(count);
    }

    public Long bytesSend() {
        long bytesSend = 0;
        for (String key : this.metricsInfo.keySet()) {
            UploadRegionRequestMetrics metrics = this.metricsInfo.get(key);
            if (metrics != null) {
                bytesSend += metrics.bytesSend().longValue();
            }
        }
        return Long.valueOf(bytesSend);
    }

    public Long regionCount() {
        long count = 0;
        for (String key : this.metricsInfo.keySet()) {
            UploadRegionRequestMetrics metrics = this.metricsInfo.get(key);
            if (metrics != null && metrics.region != null && metrics.region.getZoneInfo() != null && !metrics.region.getZoneInfo().regionId.equals(ZoneInfo.EmptyRegionId)) {
                count++;
            }
        }
        return Long.valueOf(count);
    }

    public void addMetrics(UploadRegionRequestMetrics metrics) {
        if (metrics == null || metrics.region == null || metrics.region.getZoneInfo() == null || metrics.region.getZoneInfo().regionId == null) {
            return;
        }
        String regionId = metrics.region.getZoneInfo().regionId;
        UploadRegionRequestMetrics metricsOld = this.metricsInfo.get(regionId);
        if (metricsOld != null) {
            metricsOld.addMetrics(metrics);
        } else {
            this.metricsInfo.put(regionId, metrics);
        }
    }
}
