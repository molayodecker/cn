package com.qiniu.android.storage;

import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.RequestTransaction;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.storage.BaseUpload;
import com.qiniu.android.utils.AsyncRun;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class FormUpload extends BaseUpload {
    private boolean isAsync;
    private double previousPercent;
    private RequestTransaction uploadTransaction;

    protected FormUpload(byte[] data, String key, String fileName, UpToken token, UploadOptions option, Configuration config, BaseUpload.UpTaskCompletionHandler completionHandler) {
        super(data, key, fileName, token, option, config, completionHandler);
        this.isAsync = true;
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected void startToUpload() {
        this.uploadTransaction = new RequestTransaction(this.config, this.option, getTargetRegion(), getCurrentRegion(), this.key, this.token);
        RequestProgressHandler progressHandler = new RequestProgressHandler() { // from class: com.qiniu.android.storage.FormUpload.1
            @Override // com.qiniu.android.http.request.handler.RequestProgressHandler
            public void progress(long totalBytesWritten, long totalBytesExpectedToWrite) {
                if (FormUpload.this.option.progressHandler != null) {
                    double d = totalBytesWritten;
                    double d2 = totalBytesExpectedToWrite;
                    Double.isNaN(d);
                    Double.isNaN(d2);
                    double percent = d / d2;
                    if (percent > 0.95d) {
                        percent = 0.95d;
                    }
                    if (percent > FormUpload.this.previousPercent) {
                        FormUpload.this.previousPercent = percent;
                    } else {
                        percent = FormUpload.this.previousPercent;
                    }
                    FormUpload.this.option.progressHandler.progress(FormUpload.this.key, percent);
                }
            }
        };
        this.uploadTransaction.uploadFormData(this.data, this.fileName, this.isAsync, progressHandler, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.FormUpload.2
            @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                FormUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
                if (responseInfo.isOK()) {
                    AsyncRun.runInMain(new Runnable() { // from class: com.qiniu.android.storage.FormUpload.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            FormUpload.this.option.progressHandler.progress(FormUpload.this.key, 1.0d);
                        }
                    });
                    FormUpload.this.completeAction(responseInfo, response);
                } else {
                    if (responseInfo.couldRetry() && FormUpload.this.config.allowBackupHost) {
                        boolean isSwitched = FormUpload.this.switchRegionAndUpload();
                        if (!isSwitched) {
                            FormUpload.this.completeAction(responseInfo, response);
                            return;
                        }
                        return;
                    }
                    FormUpload.this.completeAction(responseInfo, response);
                }
            }
        });
    }
}
