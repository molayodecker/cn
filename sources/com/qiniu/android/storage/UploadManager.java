package com.qiniu.android.storage;

import com.qiniu.android.collect.ReportItem;
import com.qiniu.android.collect.UploadInfoReporter;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.dns.DnsPrefetchTransaction;
import com.qiniu.android.http.metrics.UploadTaskMetrics;
import com.qiniu.android.storage.BaseUpload;
import com.qiniu.android.storage.Configuration;
import com.qiniu.android.utils.AsyncRun;
import com.qiniu.android.utils.Utils;
import com.qiniu.android.utils.Wait;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class UploadManager {
    private final Configuration config;

    public UploadManager(Recorder recorder) {
        this(recorder, null);
    }

    public UploadManager(Recorder recorder, KeyGenerator keyGen) {
        this(new Configuration.Builder().recorder(recorder, keyGen).build());
    }

    public UploadManager() {
        this(new Configuration.Builder().build());
    }

    public UploadManager(Configuration config) {
        this.config = config;
        DnsPrefetchTransaction.addDnsLocalLoadTransaction();
        DnsPrefetchTransaction.setDnsCheckWhetherCachedValidTransactionAction();
    }

    public void put(byte[] data, String key, String token, UpCompletionHandler complete, UploadOptions options) throws InterruptedException {
        if (checkAndNotifyError(key, token, data, complete)) {
            return;
        }
        putData(data, null, key, token, options, complete);
    }

    public void put(String filePath, String key, String token, UpCompletionHandler completionHandler, UploadOptions options) {
        if (checkAndNotifyError(key, token, filePath, completionHandler)) {
            return;
        }
        put(new File(filePath), key, token, completionHandler, options);
    }

    public void put(File file, String key, String token, UpCompletionHandler completionHandler, UploadOptions options) throws InterruptedException, IOException {
        if (checkAndNotifyError(key, token, file, completionHandler)) {
            return;
        }
        putFile(file, key, token, options, completionHandler);
    }

    public ResponseInfo syncPut(byte[] data, String key, String token, UploadOptions options) throws InterruptedException {
        final Wait wait = new Wait();
        final ArrayList<ResponseInfo> responseInfos = new ArrayList<>();
        UpCompletionHandler completionHandler = new UpCompletionHandler() { // from class: com.qiniu.android.storage.UploadManager.1
            @Override // com.qiniu.android.storage.UpCompletionHandler
            public void complete(String key2, ResponseInfo info, JSONObject response) {
                if (info != null) {
                    responseInfos.add(info);
                }
                wait.stopWait();
            }
        };
        if (!checkAndNotifyError(key, token, data, completionHandler)) {
            putData(data, null, key, token, options, completionHandler);
        }
        wait.startWait();
        if (responseInfos.size() > 0) {
            return responseInfos.get(0);
        }
        return null;
    }

    public ResponseInfo syncPut(File file, String key, String token, UploadOptions options) throws InterruptedException, IOException {
        final Wait wait = new Wait();
        final ArrayList<ResponseInfo> responseInfos = new ArrayList<>();
        UpCompletionHandler completionHandler = new UpCompletionHandler() { // from class: com.qiniu.android.storage.UploadManager.2
            @Override // com.qiniu.android.storage.UpCompletionHandler
            public void complete(String key2, ResponseInfo info, JSONObject response) {
                if (info != null) {
                    responseInfos.add(info);
                }
                wait.stopWait();
            }
        };
        if (!checkAndNotifyError(key, token, file, completionHandler)) {
            putFile(file, key, token, options, completionHandler);
        }
        wait.startWait();
        if (responseInfos.size() > 0) {
            return responseInfos.get(0);
        }
        return null;
    }

    public ResponseInfo syncPut(String file, String key, String token, UploadOptions options) {
        return syncPut(new File(file), key, token, options);
    }

    private void putData(byte[] data, String fileName, String key, final String token, UploadOptions option, final UpCompletionHandler completionHandler) throws InterruptedException {
        UpToken t = UpToken.parse(token);
        if (t == null) {
            ResponseInfo info = ResponseInfo.invalidToken("invalid token");
            completeAction(token, key, info, null, null, completionHandler);
        } else {
            DnsPrefetchTransaction.addDnsCheckAndPrefetchTransaction(this.config.zone, t);
            BaseUpload.UpTaskCompletionHandler completionHandlerP = new BaseUpload.UpTaskCompletionHandler() { // from class: com.qiniu.android.storage.UploadManager.3
                @Override // com.qiniu.android.storage.BaseUpload.UpTaskCompletionHandler
                public void complete(ResponseInfo responseInfo, String key2, UploadTaskMetrics requestMetrics, JSONObject response) throws InterruptedException {
                    UploadManager.this.completeAction(token, key2, responseInfo, response, requestMetrics, completionHandler);
                }
            };
            FormUpload up = new FormUpload(data, key, fileName, t, option, this.config, completionHandlerP);
            AsyncRun.runInBack(up);
        }
    }

    private void putFile(File file, String key, final String token, UploadOptions option, final UpCompletionHandler completionHandler) throws InterruptedException, IOException {
        UpToken t = UpToken.parse(token);
        if (t == null) {
            ResponseInfo info = ResponseInfo.invalidToken("invalid token");
            completeAction(token, key, info, null, null, completionHandler);
            return;
        }
        DnsPrefetchTransaction.addDnsCheckAndPrefetchTransaction(this.config.zone, t);
        if (file.length() > this.config.putThreshold) {
            String recorderKey = key;
            if (this.config.recorder != null && this.config.keyGen != null) {
                recorderKey = this.config.keyGen.gen(key, file);
            }
            BaseUpload.UpTaskCompletionHandler completionHandlerP = new BaseUpload.UpTaskCompletionHandler() { // from class: com.qiniu.android.storage.UploadManager.4
                @Override // com.qiniu.android.storage.BaseUpload.UpTaskCompletionHandler
                public void complete(ResponseInfo responseInfo, String key2, UploadTaskMetrics requestMetrics, JSONObject response) throws InterruptedException {
                    UploadManager.this.completeAction(token, key2, responseInfo, response, requestMetrics, completionHandler);
                }
            };
            if (!this.config.useConcurrentResumeUpload) {
                Configuration configuration = this.config;
                ResumeUpload up = new ResumeUpload(file, key, t, option, configuration, configuration.recorder, recorderKey, completionHandlerP);
                AsyncRun.runInBack(up);
                return;
            } else {
                Configuration configuration2 = this.config;
                ConcurrentResumeUpload up2 = new ConcurrentResumeUpload(file, recorderKey, t, option, configuration2, configuration2.recorder, key, completionHandlerP);
                AsyncRun.runInBack(up2);
                return;
            }
        }
        ResponseInfo errorInfo = null;
        byte[] data = new byte[(int) file.length()];
        RandomAccessFile randomAccessFile = null;
        try {
            try {
                try {
                    randomAccessFile = new RandomAccessFile(file, "r");
                    randomAccessFile.read(data);
                    try {
                        randomAccessFile.close();
                    } catch (IOException e) {
                    }
                } catch (FileNotFoundException e2) {
                    errorInfo = ResponseInfo.localIOError("get upload file data error");
                    if (randomAccessFile != null) {
                        try {
                            randomAccessFile.close();
                        } catch (IOException e3) {
                        }
                    }
                }
            } catch (IOException e4) {
                errorInfo = ResponseInfo.localIOError("get upload file data error");
                if (randomAccessFile != null) {
                    try {
                        randomAccessFile.close();
                    } catch (IOException e5) {
                    }
                }
            }
            ResponseInfo errorInfo2 = errorInfo;
            if (errorInfo2 == null) {
                putData(data, file.getName(), key, token, option, completionHandler);
            } else {
                completeAction(token, key, errorInfo2, null, null, completionHandler);
            }
        } catch (Throwable th) {
            if (randomAccessFile == null) {
                throw th;
            }
            try {
                randomAccessFile.close();
                throw th;
            } catch (IOException e6) {
                throw th;
            }
        }
    }

    private boolean checkAndNotifyError(String key, String token, Object input, UpCompletionHandler completionHandler) throws InterruptedException {
        if (completionHandler == null) {
            throw new NullPointerException("complete handler is null");
        }
        ResponseInfo responseInfo = null;
        if (input == null) {
            responseInfo = ResponseInfo.zeroSize("no input data");
        } else if ((input instanceof byte[]) && ((byte[]) input).length == 0) {
            responseInfo = ResponseInfo.zeroSize("no input data");
        } else if ((input instanceof File) && ((File) input).length() == 0) {
            responseInfo = ResponseInfo.zeroSize("file is empty");
        } else if (token == null || token.length() == 0) {
            responseInfo = ResponseInfo.invalidToken("no token");
        }
        if (responseInfo != null) {
            completeAction(token, key, responseInfo, responseInfo.response, null, completionHandler);
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeAction(String token, final String key, final ResponseInfo responseInfo, final JSONObject response, UploadTaskMetrics taskMetrics, final UpCompletionHandler completionHandler) throws InterruptedException {
        reportQuality(key, responseInfo, taskMetrics, token);
        if (completionHandler != null) {
            final Wait wait = new Wait();
            AsyncRun.runInMain(new Runnable() { // from class: com.qiniu.android.storage.UploadManager.5
                @Override // java.lang.Runnable
                public void run() {
                    completionHandler.complete(key, responseInfo, response);
                    wait.stopWait();
                }
            });
            wait.startWait();
        }
    }

    private void reportQuality(String key, ResponseInfo responseInfo, UploadTaskMetrics taskMetrics, String token) {
        UpToken upToken = UpToken.parse(token);
        UploadTaskMetrics taskMetricsP = taskMetrics != null ? taskMetrics : new UploadTaskMetrics(null);
        ReportItem item = new ReportItem();
        item.setReport(ReportItem.LogTypeQuality, "log_type");
        item.setReport(Long.valueOf(Utils.currentTimestamp() / 1000), "up_time");
        item.setReport(ReportItem.qualityResult(responseInfo), ReportItem.QualityKeyResult);
        item.setReport(key, "target_key");
        item.setReport(upToken != null ? upToken.bucket : null, "target_bucket");
        item.setReport(Long.valueOf(taskMetricsP.totalElapsedTime()), "total_elapsed_time");
        item.setReport(taskMetricsP.requestCount(), ReportItem.QualityKeyRequestsCount);
        item.setReport(taskMetricsP.regionCount(), ReportItem.QualityKeyRegionsCount);
        item.setReport(taskMetricsP.bytesSend(), "bytes_sent");
        UploadInfoReporter.getInstance().report(item, token);
    }
}
