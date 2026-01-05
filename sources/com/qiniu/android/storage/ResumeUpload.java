package com.qiniu.android.storage;

import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.IUploadRegion;
import com.qiniu.android.http.request.RequestTransaction;
import com.qiniu.android.http.request.UploadFileInfo;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.storage.BaseUpload;
import com.qiniu.android.utils.AsyncRun;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class ResumeUpload extends PartsUpload {
    private double previousPercent;
    private JSONObject uploadChunkErrorResponse;
    private ResponseInfo uploadChunkErrorResponseInfo;
    private RequestTransaction uploadTransaction;

    private interface UploadChunkCompleteHandler {
        void complete();
    }

    private interface UploadFileCompleteHandler {
        void complete(ResponseInfo responseInfo, JSONObject jSONObject);
    }

    protected ResumeUpload(File file, String key, UpToken token, UploadOptions option, Configuration config, Recorder recorder, String recorderKey, BaseUpload.UpTaskCompletionHandler completionHandler) {
        super(file, key, token, option, config, recorder, recorderKey, completionHandler);
    }

    @Override // com.qiniu.android.storage.BaseUpload
    protected void startToUpload() {
        this.previousPercent = 0.0d;
        this.uploadChunkErrorResponseInfo = null;
        this.uploadChunkErrorResponse = null;
        uploadRestChunk(new AnonymousClass1());
    }

    /* renamed from: com.qiniu.android.storage.ResumeUpload$1, reason: invalid class name */
    class AnonymousClass1 implements UploadChunkCompleteHandler {
        AnonymousClass1() {
        }

        @Override // com.qiniu.android.storage.ResumeUpload.UploadChunkCompleteHandler
        public void complete() {
            UploadFileInfo uploadFileInfo = ResumeUpload.this.getUploadFileInfo();
            if (!uploadFileInfo.isAllUploaded()) {
                if (ResumeUpload.this.uploadChunkErrorResponseInfo != null && ResumeUpload.this.uploadChunkErrorResponseInfo.couldRetry() && ResumeUpload.this.config.allowBackupHost) {
                    boolean isSwitched = ResumeUpload.this.switchRegionAndUpload();
                    if (!isSwitched) {
                        ResumeUpload resumeUpload = ResumeUpload.this;
                        resumeUpload.completeAction(resumeUpload.uploadChunkErrorResponseInfo, ResumeUpload.this.uploadChunkErrorResponse);
                        return;
                    }
                    return;
                }
                ResumeUpload resumeUpload2 = ResumeUpload.this;
                resumeUpload2.completeAction(resumeUpload2.uploadChunkErrorResponseInfo, ResumeUpload.this.uploadChunkErrorResponse);
                return;
            }
            ResumeUpload.this.makeFile(new UploadFileCompleteHandler() { // from class: com.qiniu.android.storage.ResumeUpload.1.1
                @Override // com.qiniu.android.storage.ResumeUpload.UploadFileCompleteHandler
                public void complete(ResponseInfo responseInfo, JSONObject response) {
                    if (responseInfo == null || !responseInfo.isOK()) {
                        boolean isSwitched2 = ResumeUpload.this.switchRegionAndUpload();
                        if (!isSwitched2) {
                            ResumeUpload.this.completeAction(responseInfo, response);
                            return;
                        }
                        return;
                    }
                    AsyncRun.runInMain(new Runnable() { // from class: com.qiniu.android.storage.ResumeUpload.1.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ResumeUpload.this.option.progressHandler.progress(ResumeUpload.this.key, 1.0d);
                        }
                    });
                    ResumeUpload.this.removeUploadInfoRecord();
                    ResumeUpload.this.completeAction(responseInfo, response);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadRestChunk(UploadChunkCompleteHandler completeHandler) {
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
        final UploadFileInfo.UploadData chunk = uploadFileInfo.nextUploadData();
        UploadFileInfo.UploadBlock block = chunk != null ? uploadFileInfo.blockWithIndex(chunk.blockIndex) : null;
        RequestProgressHandler progressHandler = new RequestProgressHandler() { // from class: com.qiniu.android.storage.ResumeUpload.2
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
                if (percent > ResumeUpload.this.previousPercent) {
                    ResumeUpload.this.previousPercent = percent;
                } else {
                    percent = ResumeUpload.this.previousPercent;
                }
                ResumeUpload.this.option.progressHandler.progress(ResumeUpload.this.key, percent);
            }
        };
        if (chunk == null) {
            completeHandler.complete();
        } else if (chunk.isFirstData()) {
            makeBlock(block, chunk, progressHandler, completeHandler);
        } else {
            uploadChunk(block, chunk, progressHandler, completeHandler);
        }
    }

    private void makeBlock(final UploadFileInfo.UploadBlock block, final UploadFileInfo.UploadData chunk, RequestProgressHandler progressHandler, final UploadChunkCompleteHandler completeHandler) {
        chunk.data = getDataWithChunk(chunk, block);
        if (chunk.data == null) {
            setErrorResponse(ResponseInfo.localIOError("get chunk data error"), null);
            completeHandler.complete();
        } else {
            chunk.isUploading = true;
            chunk.isCompleted = false;
            RequestTransaction transaction = createUploadRequestTransaction();
            transaction.makeBlock(block.offset, block.size, chunk.data, true, progressHandler, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.ResumeUpload.3
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) throws JSONException {
                    chunk.data = null;
                    ResumeUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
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
                        ResumeUpload.this.recordUploadInfo();
                        ResumeUpload.this.uploadRestChunk(completeHandler);
                        return;
                    }
                    chunk.isUploading = false;
                    chunk.isCompleted = false;
                    ResumeUpload.this.setErrorResponse(responseInfo, response);
                    completeHandler.complete();
                }
            });
        }
    }

    private void uploadChunk(final UploadFileInfo.UploadBlock block, final UploadFileInfo.UploadData chunk, RequestProgressHandler progressHandler, final UploadChunkCompleteHandler completeHandler) {
        chunk.data = getDataWithChunk(chunk, block);
        if (chunk.data == null) {
            setErrorResponse(ResponseInfo.localIOError("get chunk data error"), null);
            completeHandler.complete();
        } else {
            chunk.isUploading = true;
            chunk.isCompleted = false;
            RequestTransaction transaction = createUploadRequestTransaction();
            transaction.uploadChunk(block.context, block.offset, chunk.data, chunk.offset, true, progressHandler, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.ResumeUpload.4
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) throws JSONException {
                    chunk.data = null;
                    ResumeUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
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
                        ResumeUpload.this.recordUploadInfo();
                        ResumeUpload.this.uploadRestChunk(completeHandler);
                        return;
                    }
                    chunk.isUploading = false;
                    chunk.isCompleted = false;
                    ResumeUpload.this.setErrorResponse(responseInfo, response);
                    completeHandler.complete();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeFile(final UploadFileCompleteHandler completeHandler) {
        UploadFileInfo uploadFileInfo = getUploadFileInfo();
        RequestTransaction transaction = createUploadRequestTransaction();
        ArrayList<String> contextsList = uploadFileInfo.allBlocksContexts();
        if (contextsList == null || contextsList.size() == 0) {
            ResponseInfo responseInfo = ResponseInfo.invalidArgument("block ctx invalid");
            completeHandler.complete(responseInfo, responseInfo.response);
        } else {
            String[] contexts = (String[]) contextsList.toArray(new String[contextsList.size()]);
            transaction.makeFile(uploadFileInfo.size, this.fileName, contexts, true, new RequestTransaction.RequestCompleteHandler() { // from class: com.qiniu.android.storage.ResumeUpload.5
                @Override // com.qiniu.android.http.request.RequestTransaction.RequestCompleteHandler
                public void complete(ResponseInfo responseInfo2, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                    ResumeUpload.this.addRegionRequestMetricsOfOneFlow(requestMetrics);
                    completeHandler.complete(responseInfo2, response);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorResponse(ResponseInfo responseInfo, JSONObject response) {
        if (this.uploadChunkErrorResponseInfo == null || (responseInfo != null && responseInfo.statusCode != -9)) {
            this.uploadChunkErrorResponseInfo = responseInfo;
            if (response == null && responseInfo != null) {
                this.uploadChunkErrorResponse = responseInfo.response;
            } else {
                this.uploadChunkErrorResponse = response;
            }
        }
    }

    private RequestTransaction createUploadRequestTransaction() {
        RequestTransaction transaction = new RequestTransaction(this.config, this.option, getTargetRegion(), getCurrentRegion(), this.key, this.token);
        this.uploadTransaction = transaction;
        return transaction;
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
