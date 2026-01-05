package com.qiniu.android.http.metrics;

import com.qiniu.android.http.request.IUploadRegion;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes2.dex */
public class UploadRegionRequestMetrics {
    private ArrayList<UploadSingleRequestMetrics> metricsList = new ArrayList<>();
    public final IUploadRegion region;

    public UploadRegionRequestMetrics(IUploadRegion region) {
        this.region = region;
    }

    public long totalElapsedTime() {
        if (this.metricsList.size() == 0) {
            return 0L;
        }
        long time = 0;
        Iterator<UploadSingleRequestMetrics> it = this.metricsList.iterator();
        while (it.hasNext()) {
            UploadSingleRequestMetrics metrics = it.next();
            if (metrics != null) {
                time += metrics.totalElapsedTime();
            }
        }
        return time;
    }

    public Integer requestCount() {
        return Integer.valueOf(this.metricsList.size());
    }

    public Long bytesSend() {
        if (this.metricsList.size() == 0) {
            return 0L;
        }
        long bytes = 0;
        Iterator<UploadSingleRequestMetrics> it = this.metricsList.iterator();
        while (it.hasNext()) {
            UploadSingleRequestMetrics metrics = it.next();
            if (metrics != null) {
                bytes += metrics.bytesSend().longValue();
            }
        }
        return Long.valueOf(bytes);
    }

    public void addMetricsList(ArrayList<UploadSingleRequestMetrics> metricsList) {
        if (metricsList == null || metricsList.size() == 0) {
            return;
        }
        Iterator<UploadSingleRequestMetrics> it = metricsList.iterator();
        while (it.hasNext()) {
            UploadSingleRequestMetrics metrics = it.next();
            if (metrics != null) {
                this.metricsList.add(metrics);
            }
        }
    }

    public void addMetrics(UploadRegionRequestMetrics metrics) {
        IUploadRegion iUploadRegion;
        IUploadRegion iUploadRegion2;
        ArrayList<UploadSingleRequestMetrics> arrayList;
        if (metrics == null || (iUploadRegion = metrics.region) == null || iUploadRegion.getZoneInfo() == null || metrics.region.getZoneInfo().regionId == null || (iUploadRegion2 = this.region) == null || iUploadRegion2.getZoneInfo() == null || this.region.getZoneInfo().regionId == null || (arrayList = metrics.metricsList) == null || arrayList.size() == 0) {
            return;
        }
        String thisRegionId = metrics.region.getZoneInfo().getRegionId();
        String metricsRegionId = metrics.region.getZoneInfo().getRegionId();
        if (thisRegionId.equals(metricsRegionId)) {
            addMetricsList(metrics.metricsList);
        }
    }
}
