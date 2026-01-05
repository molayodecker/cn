package com.qiniu.android.storage;

import com.qiniu.android.common.Zone;
import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.common.ZonesInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.metrics.UploadTaskMetrics;
import com.qiniu.android.http.request.IUploadRegion;
import com.qiniu.android.http.serverRegion.UploadDomainRegion;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONObject;

/* loaded from: classes2.dex */
abstract class BaseUpload implements Runnable {
    protected final UpTaskCompletionHandler completionHandler;
    protected final Configuration config;
    private int currentRegionIndex;
    private UploadRegionRequestMetrics currentRegionRequestMetrics;
    protected final byte[] data;
    protected final File file;
    protected final String fileName;
    protected final String key;
    private UploadTaskMetrics metrics;
    protected final UploadOptions option;
    protected final Recorder recorder;
    protected final String recorderKey;
    private ArrayList<IUploadRegion> regions;
    protected final UpToken token;

    protected interface UpTaskCompletionHandler {
        void complete(ResponseInfo responseInfo, String str, UploadTaskMetrics uploadTaskMetrics, JSONObject jSONObject);
    }

    protected abstract void startToUpload();

    private BaseUpload(File file, byte[] data, String fileName, String key, UpToken token, UploadOptions option, Configuration config, Recorder recorder, String recorderKey, UpTaskCompletionHandler completionHandler) {
        this.metrics = new UploadTaskMetrics(null);
        this.file = file;
        this.data = data;
        this.fileName = fileName != null ? fileName : "?";
        this.key = key;
        this.token = token;
        this.option = option != null ? option : UploadOptions.defaultOptions();
        this.config = config;
        this.recorder = recorder;
        this.recorderKey = recorderKey;
        this.completionHandler = completionHandler;
        initData();
    }

    protected BaseUpload(File file, String key, UpToken token, UploadOptions option, Configuration config, Recorder recorder, String recorderKey, UpTaskCompletionHandler completionHandler) {
        this(file, null, file.getName(), key, token, option, config, recorder, recorderKey, completionHandler);
    }

    protected BaseUpload(byte[] data, String key, String fileName, UpToken token, UploadOptions option, Configuration config, UpTaskCompletionHandler completionHandler) {
        this(null, data, fileName, key, token, option, config, null, null, completionHandler);
    }

    private void initData() {
        this.currentRegionIndex = 0;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.config.zone.preQuery(this.token, new Zone.QueryHandler() { // from class: com.qiniu.android.storage.BaseUpload.1
            @Override // com.qiniu.android.common.Zone.QueryHandler
            public void complete(int code, ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics) {
                BaseUpload.this.metrics.addMetrics(requestMetrics);
                if (code == 0) {
                    int prepareCode = BaseUpload.this.prepareToUpload();
                    if (prepareCode == 0) {
                        BaseUpload.this.startToUpload();
                        return;
                    } else {
                        ResponseInfo responseInfoP = ResponseInfo.errorInfo(prepareCode, null);
                        BaseUpload.this.completeAction(responseInfoP, null);
                        return;
                    }
                }
                BaseUpload.this.completeAction(responseInfo, responseInfo.response);
            }
        });
    }

    protected int prepareToUpload() {
        if (setupRegions()) {
            return 0;
        }
        return -1;
    }

    protected boolean switchRegionAndUpload() {
        UploadRegionRequestMetrics uploadRegionRequestMetrics = this.currentRegionRequestMetrics;
        if (uploadRegionRequestMetrics != null) {
            this.metrics.addMetrics(uploadRegionRequestMetrics);
            this.currentRegionRequestMetrics = null;
        }
        boolean isSwitched = switchRegion();
        if (isSwitched) {
            startToUpload();
        }
        return isSwitched;
    }

    protected void completeAction(ResponseInfo responseInfo, JSONObject response) {
        UploadTaskMetrics uploadTaskMetrics;
        UploadRegionRequestMetrics uploadRegionRequestMetrics = this.currentRegionRequestMetrics;
        if (uploadRegionRequestMetrics != null && (uploadTaskMetrics = this.metrics) != null) {
            uploadTaskMetrics.addMetrics(uploadRegionRequestMetrics);
        }
        UpTaskCompletionHandler upTaskCompletionHandler = this.completionHandler;
        if (upTaskCompletionHandler != null) {
            upTaskCompletionHandler.complete(responseInfo, this.key, this.metrics, response);
        }
        this.metrics = null;
        this.currentRegionRequestMetrics = null;
    }

    private boolean setupRegions() {
        ZonesInfo zonesInfo;
        Configuration configuration = this.config;
        if (configuration == null || configuration.zone == null || (zonesInfo = this.config.zone.getZonesInfo(this.token)) == null || zonesInfo.zonesInfo == null || zonesInfo.zonesInfo.size() == 0) {
            return false;
        }
        ArrayList<ZoneInfo> zoneInfos = zonesInfo.zonesInfo;
        ArrayList<IUploadRegion> defaultRegions = new ArrayList<>();
        Iterator<ZoneInfo> it = zoneInfos.iterator();
        while (it.hasNext()) {
            ZoneInfo zoneInfo = it.next();
            UploadDomainRegion region = new UploadDomainRegion();
            region.setupRegionData(zoneInfo);
            if (region.isValid()) {
                defaultRegions.add(region);
            }
        }
        this.regions = defaultRegions;
        this.metrics.regions = defaultRegions;
        return defaultRegions.size() > 0;
    }

    protected void insertRegionAtFirstByZoneInfo(ZoneInfo zoneInfo) {
        if (zoneInfo == null) {
            return;
        }
        UploadDomainRegion region = new UploadDomainRegion();
        region.setupRegionData(zoneInfo);
        insertRegionAtFirst(region);
    }

    private void insertRegionAtFirst(IUploadRegion region) {
        this.regions.add(0, region);
    }

    protected boolean switchRegion() {
        if (this.regions == null) {
            return false;
        }
        boolean ret = false;
        synchronized (this) {
            int regionIndex = this.currentRegionIndex + 1;
            if (regionIndex < this.regions.size()) {
                this.currentRegionIndex = regionIndex;
                ret = true;
            }
        }
        return ret;
    }

    protected IUploadRegion getTargetRegion() {
        ArrayList<IUploadRegion> arrayList = this.regions;
        if (arrayList == null || arrayList.size() == 0) {
            return null;
        }
        return this.regions.get(0);
    }

    protected IUploadRegion getCurrentRegion() {
        if (this.regions == null) {
            return null;
        }
        IUploadRegion region = null;
        synchronized (this) {
            if (this.currentRegionIndex < this.regions.size()) {
                region = this.regions.get(this.currentRegionIndex);
            }
        }
        return region;
    }

    protected UploadRegionRequestMetrics getCurrentRegionRequestMetrics() {
        return this.currentRegionRequestMetrics;
    }

    protected void addRegionRequestMetricsOfOneFlow(UploadRegionRequestMetrics metrics) {
        if (metrics == null) {
            return;
        }
        UploadRegionRequestMetrics uploadRegionRequestMetrics = this.currentRegionRequestMetrics;
        if (uploadRegionRequestMetrics == null) {
            this.currentRegionRequestMetrics = metrics;
        } else {
            uploadRegionRequestMetrics.addMetrics(metrics);
        }
    }
}
