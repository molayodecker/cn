package com.qiniu.android.storage;

import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.IUploadRegion;
import com.qiniu.android.http.request.RequestTransaction;
import com.qiniu.android.http.request.UploadFileInfo;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.storage.BaseUpload;
import com.qiniu.android.utils.AsyncRun;
import com.qiniu.android.utils.GroupTaskThread;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class ConcurrentResumeUpload extends PartsUpload {
    private GroupTaskThread groupTaskThread;
    private double previousPercent;
    private JSONObject uploadBlockErrorResponse;
    private ResponseInfo uploadBlockErrorResponseInfo;
    private ArrayList<RequestTransaction> uploadTransactions;

    private interface UploadBlockCompleteHandler {
        void complete();
    }

    private interface UploadFileCompleteHandler {
        void complete(ResponseInfo responseInfo, JSONObject jSONObject);
    }

    protected ConcurrentResumeUpload(File file, String key, UpToken token, UploadOptions option, Configuration config, Recorder recorder, String recorderKey, BaseUpload.UpTaskCompletionHandler completionHandler) {
        super(file, key, token, option, config, recorder, recorderKey, completionHandler);
    }

    @Override // com.qiniu.android.storage.PartsUpload, com.qiniu.android.storage.BaseUpload
    protected int prepareToUpload() {
        this.chunkSize = Long.valueOf(blockSize);
        return super.prepareToUpload();
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected void startToUpload() {
        this.previousPercent = 0.0d;
        this.uploadTransactions = new ArrayList<>();
        this.uploadBlockErrorResponseInfo = null;
        this.uploadBlockErrorResponse = null;
        GroupTaskThread.GroupTaskCompleteHandler completeHandler = new AnonymousClass1();
        this.groupTaskThread = new GroupTaskThread(completeHandler);
        for (int i = 0; i < this.config.concurrentTaskCount; i++) {
            this.groupTaskThread.addTask(new GroupTaskThread.GroupTask() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.2
                @Override // com.qiniu.android.utils.GroupTaskThread.GroupTask
                public void run(final GroupTaskThread.GroupTask task) {
                    ConcurrentResumeUpload.this.uploadRestBlock(new UploadBlockCompleteHandler() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.2.1
                        @Override // com.qiniu.android.storage.ConcurrentResumeUpload.UploadBlockCompleteHandler
                        public void complete() {
                            task.taskComplete();
                        }
                    });
                }
            });
        }
        this.groupTaskThread.start();
    }

    /* renamed from: com.qiniu.android.storage.ConcurrentResumeUpload$1, reason: invalid class name */
    class AnonymousClass1 implements GroupTaskThread.GroupTaskCompleteHandler {
        AnonymousClass1() {
        }

        @Override // com.qiniu.android.utils.GroupTaskThread.GroupTaskCompleteHandler
        public void complete() {
            UploadFileInfo uploadFileInfo = ConcurrentResumeUpload.this.getUploadFileInfo();
            if (!uploadFileInfo.isAllUploaded()) {
                if (ConcurrentResumeUpload.this.uploadBlockErrorResponseInfo != null && ConcurrentResumeUpload.this.uploadBlockErrorResponseInfo.couldRetry() && ConcurrentResumeUpload.this.config.allowBackupHost) {
                    boolean isSwitched = ConcurrentResumeUpload.this.switchRegionAndUpload();
                    if (!isSwitched) {
                        ConcurrentResumeUpload concurrentResumeUpload = ConcurrentResumeUpload.this;
                        concurrentResumeUpload.completeAction(concurrentResumeUpload.uploadBlockErrorResponseInfo, ConcurrentResumeUpload.this.uploadBlockErrorResponse);
                        return;
                    }
                    return;
                }
                ConcurrentResumeUpload concurrentResumeUpload2 = ConcurrentResumeUpload.this;
                concurrentResumeUpload2.completeAction(concurrentResumeUpload2.uploadBlockErrorResponseInfo, ConcurrentResumeUpload.this.uploadBlockErrorResponse);
                return;
            }
            ConcurrentResumeUpload.this.makeFile(new UploadFileCompleteHandler() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.1.1
                @Override // com.qiniu.android.storage.ConcurrentResumeUpload.UploadFileCompleteHandler
                public void complete(ResponseInfo responseInfo, JSONObject response) {
                    if (responseInfo == null || !responseInfo.isOK()) {
                        boolean isSwitched2 = ConcurrentResumeUpload.this.switchRegionAndUpload();
                        if (!isSwitched2) {
                            ConcurrentResumeUpload.this.completeAction(responseInfo, response);
                            return;
                        }
                        return;
                    }
                    AsyncRun.runInMain(new Runnable() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.1.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ConcurrentResumeUpload.this.option.progressHandler.progress(ConcurrentResumeUpload.this.key, 1.0d);
                        }
                    });
                    ConcurrentResumeUpload.this.removeUploadInfoRecord();
                    ConcurrentResumeUpload.this.completeAction(responseInfo, response);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadRestBlock(UploadBlockCompleteHandler completeHandler) {
        final UploadFileInfo uploadFileInfo = getUploadFileInfo();
        if (uploadFileInfo == null) {
            setErrorResponse(ResponseInfo.invalidArgument("file error"), null);
            completeHandler.complete();
            return;
        }
        IUploadRegion currentRegion = getCurrentRegion();
        if (currentRegion == null) {
            setErrorResponse(ResponseInfo.noUsableHostError("region server error"), null);
            completeHandler.complete();
            return;
        }
        synchronized (this) {
            final UploadFileInfo.UploadData chunk = uploadFileInfo.nextUploadData();
            UploadFileInfo.UploadBlock block = chunk != null ? uploadFileInfo.blockWithIndex(chunk.blockIndex) : null;
            RequestProgressHandler progressHandler = new RequestProgressHandler() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.3
                @Override // com.qiniu.android.http.request.handler.RequestProgressHandler
                public void progress(long totalBytesWritten, long totalBytesExpectedToWrite) {
                    UploadFileInfo.UploadData uploadData = chunk;
                    double d = totalBytesWritten;
                    double d2 = totalBytesExpectedToWrite;
                    Double.isNaN(d);
                    Double.isNaN(d2);
                    uploadData.progress = d / d2;
                    double percent = uploadFileInfo.progress();
                    if (percent > 0.95d) {
                        percent = 0.95d;
                    }
                    if (percent > ConcurrentResumeUpload.this.previousPercent) {
                        ConcurrentResumeUpload.this.previousPercent = percent;
                    } else {
                        percent = ConcurrentResumeUpload.this.previousPercent;
                    }
                    ConcurrentResumeUpload.this.option.progressHandler.progress(ConcurrentResumeUpload.this.key, percent);
                }
            };
            if (chunk != null) {
                makeBlock(block, chunk, progressHandler, completeHandler);
            } else {
                completeHandler.complete();
            }
        }
    }

    private void makeBlock(final UploadFileInfo.UploadBlock block, final UploadFileInfo.UploadData chunk, RequestProgressHandler progressHandler, final UploadBlockCompleteHandler completeHandler) {
        chunk.data = getDataWithChunk(chunk, block);
        if (chunk.data == null) {
            setErrorResponse(ResponseInfo.localIOError("get chunk data error"), null);
            completeHandler.complete();
        } else {
            chunk.isUploading = true;
            chunk.isCompleted = false;
            final RequestTransaction transaction = createUploadRequestTransaction();
            transaction.makeBlock(block.offset, block.size, chunk.data, true, progressHandler, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.4
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) throws JSONException {
                    chunk.data = null;
                    ConcurrentResumeUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
                    ConcurrentResumeUpload.this.destroyUploadRequestTransaction(transaction);
                    String blockContext = null;
                    if (response != null) {
                        try {
                            blockContext = response.getString("ctx");
                        } catch (JSONException e) {
                        }
                    }
                    if (responseInfo.isOK() && blockContext != null) {
                        block.context = blockContext;
                        chunk.isUploading = false;
                        chunk.isCompleted = true;
                        ConcurrentResumeUpload.this.recordUploadInfo();
                        ConcurrentResumeUpload.this.uploadRestBlock(completeHandler);
                        return;
                    }
                    chunk.isUploading = false;
                    chunk.isCompleted = false;
                    ConcurrentResumeUpload.this.setErrorResponse(responseInfo, response);
                    completeHandler.complete();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeFile(final UploadFileCompleteHandler completeHandler) {
        UploadFileInfo uploadFileInfo = getUploadFileInfo();
        final RequestTransaction transaction = createUploadRequestTransaction();
        ArrayList<String> contextsList = uploadFileInfo.allBlocksContexts();
        String[] contexts = (String[]) contextsList.toArray(new String[contextsList.size()]);
        transaction.makeFile(uploadFileInfo.size, this.fileName, contexts, true, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.ConcurrentResumeUpload.5
            @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                ConcurrentResumeUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
                ConcurrentResumeUpload.this.destroyUploadRequestTransaction(transaction);
                completeHandler.complete(responseInfo, response);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorResponse(ResponseInfo responseInfo, JSONObject response) {
        if (this.uploadBlockErrorResponseInfo == null || (responseInfo != null && responseInfo.statusCode != -9)) {
            this.uploadBlockErrorResponseInfo = responseInfo;
            if (response == null && responseInfo != null) {
                this.uploadBlockErrorResponse = responseInfo.response;
            } else {
                this.uploadBlockErrorResponse = response;
            }
        }
    }

    private RequestTransaction createUploadRequestTransaction() {
        RequestTransaction transaction = new RequestTransaction(this.config, this.option, getTargetRegion(), getCurrentRegion(), this.key, this.token);
        this.uploadTransactions.add(transaction);
        return transaction;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destroyUploadRequestTransaction(RequestTransaction transaction) {
        if (transaction != null) {
            this.uploadTransactions.remove(transaction);
        }
    }

    private byte[] getDataWithChunk(UploadFileInfo.UploadData chunk, UploadFileInfo.UploadBlock block) throws IOException {
        RandomAccessFile randomAccessFile = getRandomAccessFile();
        if (randomAccessFile == null || chunk == null || block == null) {
            return null;
        }
        byte[] data = new byte[(int) chunk.size];
        try {
            randomAccessFile.seek(chunk.offset + block.offset);
            randomAccessFile.read(data, 0, (int) chunk.size);
            return data;
        } catch (IOException e) {
            return null;
        }
    }
}
