package com.qiniu.android.storage;

import com.qiniu.android.collect.ReportItem;
import com.qiniu.android.collect.UploadInfoReporter;
import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.IUploadRegion;
import com.qiniu.android.http.request.UploadFileInfo;
import com.qiniu.android.storage.BaseUpload;
import com.qiniu.android.utils.Utils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
abstract class PartsUpload extends BaseUpload {
    protected static long blockSize = 4194304;
    private static final String kRecordFileInfoKey = "recordFileInfo";
    private static final String kRecordZoneInfoKey = "recordZoneInfo";
    protected Long chunkSize;
    private RandomAccessFile randomAccessFile;
    private Long recoveredFrom;
    private UploadFileInfo uploadFileInfo;

    protected PartsUpload(File file, String key, UpToken token, UploadOptions option, Configuration config, Recorder recorder, String recorderKey, BaseUpload.UpTaskCompletionHandler completionHandler) {
        super(file, key, token, option, config, recorder, recorderKey, completionHandler);
        RandomAccessFile randomAccessFile = null;
        if (file != null) {
            try {
                randomAccessFile = new RandomAccessFile(file, "r");
            } catch (FileNotFoundException e) {
            }
        }
        this.randomAccessFile = randomAccessFile;
    }

    protected UploadFileInfo getUploadFileInfo() {
        return this.uploadFileInfo;
    }

    private void closeUploadFileInfo() throws IOException {
        RandomAccessFile randomAccessFile = this.randomAccessFile;
        if (randomAccessFile != null) {
            try {
                randomAccessFile.close();
            } catch (IOException e) {
            }
        }
    }

    protected RandomAccessFile getRandomAccessFile() {
        return this.randomAccessFile;
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected int prepareToUpload() {
        int code = super.prepareToUpload();
        if (code != 0) {
            return code;
        }
        recoverUploadInfoFromRecord();
        if (this.uploadFileInfo == null) {
            this.uploadFileInfo = new UploadFileInfo(this.file.length(), blockSize, getUploadChunkSize(), this.file.lastModified());
        }
        if (this.randomAccessFile == null) {
            return -7;
        }
        return code;
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected boolean switchRegionAndUpload() {
        reportBlock();
        UploadFileInfo uploadFileInfo = this.uploadFileInfo;
        if (uploadFileInfo != null) {
            uploadFileInfo.clearUploadState();
        }
        boolean isSwitched = super.switchRegionAndUpload();
        if (isSwitched) {
            removeUploadInfoRecord();
        }
        return isSwitched;
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected void completeAction(ResponseInfo responseInfo, JSONObject response) throws IOException {
        reportBlock();
        closeUploadFileInfo();
        super.completeAction(responseInfo, response);
        this.uploadFileInfo = null;
    }

    protected void recordUploadInfo() throws JSONException {
        String key = this.recorderKey;
        if (this.recorder == null || key == null || key.length() == 0) {
            return;
        }
        JSONObject zoneInfo = null;
        JSONObject fileInfo = null;
        IUploadRegion currentRegion = getCurrentRegion();
        if (currentRegion != null && currentRegion.getZoneInfo() != null) {
            zoneInfo = currentRegion.getZoneInfo().detailInfo;
        }
        UploadFileInfo uploadFileInfo = this.uploadFileInfo;
        if (uploadFileInfo != null) {
            fileInfo = uploadFileInfo.toJsonObject();
        }
        if (zoneInfo != null && fileInfo != null) {
            JSONObject info = new JSONObject();
            try {
                info.put(kRecordZoneInfoKey, zoneInfo);
                info.put(kRecordFileInfoKey, fileInfo);
            } catch (JSONException e) {
            }
            this.recorder.set(key, info.toString().getBytes());
        }
    }

    protected void removeUploadInfoRecord() {
        this.recoveredFrom = null;
        UploadFileInfo uploadFileInfo = this.uploadFileInfo;
        if (uploadFileInfo != null) {
            uploadFileInfo.clearUploadState();
        }
        if (this.recorder != null && this.recorderKey != null) {
            this.recorder.del(this.recorderKey);
        }
    }

    private void recoverUploadInfoFromRecord() {
        byte[] data;
        String key = this.recorderKey;
        if (this.recorder == null || key == null || key.length() == 0 || (data = this.recorder.get(key)) == null) {
            return;
        }
        try {
            JSONObject info = new JSONObject(new String(data));
            ZoneInfo zoneInfo = ZoneInfo.buildFromJson(info.getJSONObject(kRecordZoneInfoKey));
            UploadFileInfo fileInfo = UploadFileInfo.fileFromJson(info.getJSONObject(kRecordFileInfoKey));
            if (zoneInfo != null && fileInfo != null && fileInfo.size == this.file.length() && fileInfo.modifyTime == this.file.lastModified() && fileInfo.uploadBlocks != null && fileInfo.uploadBlocks.size() > 0 && fileInfo.uploadBlocks.get(0).uploadDataList != null && fileInfo.uploadBlocks.get(0).uploadDataList.size() > 0 && fileInfo.uploadBlocks.get(0).uploadDataList.get(0).size == getUploadChunkSize()) {
                insertRegionAtFirstByZoneInfo(zoneInfo);
                this.uploadFileInfo = fileInfo;
                double dProgress = fileInfo.progress();
                double d = fileInfo.size;
                Double.isNaN(d);
                this.recoveredFrom = Long.valueOf((long) (dProgress * d));
            } else {
                this.recorder.del(key);
            }
        } catch (Exception e) {
            this.recorder.del(key);
        }
    }

    private long getUploadChunkSize() {
        Long l = this.chunkSize;
        if (l != null) {
            return l.longValue();
        }
        return this.config.chunkSize;
    }

    private void reportBlock() {
        UploadRegionRequestMetrics metrics = getCurrentRegionRequestMetrics();
        if (metrics == null) {
            metrics = new UploadRegionRequestMetrics(null);
        }
        String currentZoneRegionId = null;
        if (getCurrentRegion() != null && getCurrentRegion().getZoneInfo() != null && getCurrentRegion().getZoneInfo().regionId != null) {
            currentZoneRegionId = getCurrentRegion().getZoneInfo().regionId;
        }
        String targetZoneRegionId = null;
        if (getTargetRegion() != null && getTargetRegion().getZoneInfo() != null && getTargetRegion().getZoneInfo().regionId != null) {
            targetZoneRegionId = getTargetRegion().getZoneInfo().regionId;
        }
        ReportItem item = new ReportItem();
        item.setReport(ReportItem.LogTypeBlock, "log_type");
        item.setReport(Long.valueOf(Utils.currentTimestamp() / 1000), "up_time");
        item.setReport(currentZoneRegionId, "target_region_id");
        item.setReport(targetZoneRegionId, "current_region_id");
        item.setReport(Long.valueOf(metrics.totalElapsedTime()), "total_elapsed_time");
        item.setReport(metrics.bytesSend(), "bytes_sent");
        item.setReport(this.recoveredFrom, ReportItem.BlockKeyRecoveredFrom);
        item.setReport(Long.valueOf(this.file.length()), ReportItem.BlockKeyFileSize);
        item.setReport(Utils.getCurrentProcessID(), "pid");
        item.setReport(Utils.getCurrentThreadID(), "tid");
        item.setReport(1, ReportItem.BlockKeyUpApiVersion);
        item.setReport(Long.valueOf(Utils.currentTimestamp()), "client_time");
        UploadInfoReporter.getInstance().report(item, this.token.token);
    }
}
