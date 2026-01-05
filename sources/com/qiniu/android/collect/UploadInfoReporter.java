package com.qiniu.android.collect;

import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.RequestTransaction;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.utils.AsyncRun;
import com.qiniu.android.utils.LogUtil;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Date;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class UploadInfoReporter {
    private static UploadInfoReporter instance = new UploadInfoReporter();
    private String X_Log_Client_Id;
    private RequestTransaction transaction;
    private ReportConfig config = ReportConfig.getInstance();
    private long lastReportTime = 0;
    private File recordDirectory = new File(this.config.recordDirectory);
    private File recorderFile = new File(this.config.recordDirectory + "/qiniu.log");
    private File recorderTempFile = new File(this.config.recordDirectory + "/qiniuTemp.log");
    private boolean isReporting = false;

    private UploadInfoReporter() {
    }

    public static UploadInfoReporter getInstance() {
        return instance;
    }

    public synchronized void report(ReportItem reportItem, final String tokenString) {
        if (reportItem == null) {
            return;
        }
        final String jsonString = reportItem.toJson();
        if (checkReportAvailable() && jsonString != null) {
            AsyncRun.runInBack(new Runnable() { // from class: com.qiniu.android.collect.UploadInfoReporter.1
                @Override // java.lang.Runnable
                public void run() {
                    synchronized (this) {
                        UploadInfoReporter.this.saveReportJsonString(jsonString);
                        UploadInfoReporter.this.reportToServerIfNeeded(tokenString);
                    }
                }
            });
        }
    }

    public void clean() {
        cleanRecorderFile();
        cleanTempLogFile();
    }

    private void cleanRecorderFile() {
        if (this.recorderFile.exists()) {
            this.recorderFile.delete();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cleanTempLogFile() {
        if (this.recorderTempFile.exists()) {
            this.recorderTempFile.delete();
        }
    }

    private boolean checkReportAvailable() {
        if (!this.config.isReportEnable) {
            return false;
        }
        if (this.config.maxRecordFileSize <= this.config.uploadThreshold) {
            LogUtil.e("maxRecordFileSize must be larger than uploadThreshold");
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:27:0x0070 -> B:48:0x008a). Please report as a decompilation issue!!! */
    public void saveReportJsonString(String jsonString) throws IOException {
        if (this.recordDirectory.exists() || this.recordDirectory.mkdirs()) {
            if (!this.recordDirectory.isDirectory()) {
                LogUtil.e("recordDirectory is not a directory");
                return;
            }
            if (!this.recorderFile.exists()) {
                try {
                    boolean isSuccess = this.recorderFile.createNewFile();
                    if (!isSuccess) {
                        return;
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    return;
                }
            }
            if (this.recorderFile.length() > this.config.maxRecordFileSize) {
                return;
            }
            FileOutputStream fos = null;
            try {
                try {
                    try {
                        fos = new FileOutputStream(this.recorderFile, true);
                        fos.write((jsonString + "\n").getBytes());
                        fos.flush();
                        fos.close();
                    } catch (IOException e2) {
                        if (fos == null) {
                        } else {
                            fos.close();
                        }
                    }
                } catch (FileNotFoundException e3) {
                    if (fos == null) {
                    } else {
                        fos.close();
                    }
                } catch (Throwable th) {
                    if (fos != null) {
                        try {
                            fos.close();
                        } catch (IOException e4) {
                        }
                    }
                    throw th;
                }
            } catch (IOException e5) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:14:0x003d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void reportToServerIfNeeded(java.lang.String r10) {
        /*
            r9 = this;
            boolean r0 = r9.isReporting
            if (r0 == 0) goto L5
            return
        L5:
            r0 = 0
            java.util.Date r1 = new java.util.Date
            r1.<init>()
            long r1 = r1.getTime()
            java.io.File r3 = r9.recorderTempFile
            boolean r3 = r3.exists()
            if (r3 == 0) goto L19
            r0 = 1
            goto L48
        L19:
            java.io.File r3 = r9.recorderFile
            long r3 = r3.length()
            com.qiniu.android.collect.ReportConfig r5 = r9.config
            long r5 = r5.uploadThreshold
            int r7 = (r3 > r5 ? 1 : (r3 == r5 ? 0 : -1))
            if (r7 > 0) goto L3d
            long r3 = r9.lastReportTime
            r5 = 0
            int r7 = (r3 > r5 ? 1 : (r3 == r5 ? 0 : -1))
            if (r7 == 0) goto L3d
            long r3 = r1 - r3
            com.qiniu.android.collect.ReportConfig r5 = r9.config
            long r5 = r5.interval
            r7 = 60
            long r5 = r5 * r7
            int r7 = (r3 > r5 ? 1 : (r3 == r5 ? 0 : -1))
            if (r7 <= 0) goto L48
        L3d:
            java.io.File r3 = r9.recorderFile
            java.io.File r4 = r9.recorderTempFile
            boolean r3 = r3.renameTo(r4)
            if (r3 == 0) goto L48
            r0 = 1
        L48:
            if (r0 == 0) goto L51
            boolean r3 = r9.isReporting
            if (r3 != 0) goto L51
            r9.reportToServer(r10)
        L51:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.qiniu.android.collect.UploadInfoReporter.reportToServerIfNeeded(java.lang.String):void");
    }

    private void reportToServer(String tokenString) {
        byte[] logData;
        this.isReporting = true;
        RequestTransaction transaction = createUploadRequestTransaction(tokenString);
        if (transaction != null && (logData = getLogData()) != null && logData.length != 0) {
            transaction.reportLog(logData, this.X_Log_Client_Id, true, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.collect.UploadInfoReporter.2
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                    if (responseInfo.isOK()) {
                        UploadInfoReporter.this.lastReportTime = new Date().getTime();
                        if (UploadInfoReporter.this.X_Log_Client_Id == null && responseInfo.responseHeader != null && responseInfo.responseHeader.get("x-log-client-id") != null) {
                            UploadInfoReporter.this.X_Log_Client_Id = responseInfo.responseHeader.get("x-log-client-id");
                        }
                        UploadInfoReporter.this.cleanTempLogFile();
                    }
                    UploadInfoReporter.this.isReporting = false;
                    UploadInfoReporter.this.destroyTransactionResource();
                }
            });
        }
    }

    private byte[] getLogData() throws IOException {
        File file = this.recorderTempFile;
        if (file == null || file.length() == 0) {
            return null;
        }
        int fileSize = (int) this.recorderTempFile.length();
        RandomAccessFile randomAccessFile = null;
        byte[] data = null;
        try {
            try {
                try {
                    randomAccessFile = new RandomAccessFile(this.recorderTempFile, "r");
                    ByteArrayOutputStream out = new ByteArrayOutputStream(fileSize);
                    byte[] buff = new byte[fileSize];
                    while (true) {
                        int len = randomAccessFile.read(buff);
                        if (len < 0) {
                            break;
                        }
                        out.write(buff, 0, len);
                    }
                    data = out.toByteArray();
                    randomAccessFile.close();
                } catch (IOException e) {
                    data = null;
                    if (randomAccessFile != null) {
                        randomAccessFile.close();
                    }
                }
            } catch (FileNotFoundException e2) {
                if (randomAccessFile != null) {
                    randomAccessFile.close();
                }
            } catch (Throwable th) {
                if (randomAccessFile != null) {
                    try {
                        randomAccessFile.close();
                    } catch (IOException e3) {
                    }
                }
                throw th;
            }
        } catch (IOException e4) {
        }
        return data;
    }

    private RequestTransaction createUploadRequestTransaction(String tokenString) {
        UpToken token;
        if (this.config == null || (token = UpToken.parse(tokenString)) == null) {
            return null;
        }
        ArrayList<String> hosts = new ArrayList<>();
        hosts.add(this.config.serverURL);
        RequestTransaction requestTransaction = new RequestTransaction(hosts, ZoneInfo.EmptyRegionId, token);
        this.transaction = requestTransaction;
        return requestTransaction;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destroyTransactionResource() {
        this.transaction = null;
    }
}
