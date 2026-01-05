package com.qiniu.android.http.request;

import com.facebook.common.util.UriUtil;
import com.qiniu.android.common.ZoneInfo;
import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.UserAgent;
import com.qiniu.android.http.metrics.UploadRegionRequestMetrics;
import com.qiniu.android.http.request.HttpRegionRequest;
import com.qiniu.android.http.request.handler.RequestProgressHandler;
import com.qiniu.android.http.request.handler.RequestShouldRetryHandler;
import com.qiniu.android.http.serverRegion.UploadDomainRegion;
import com.qiniu.android.storage.Configuration;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.storage.UploadOptions;
import com.qiniu.android.utils.Crc32;
import com.qiniu.android.utils.GZipUtil;
import com.qiniu.android.utils.LogUtil;
import com.qiniu.android.utils.StringUtils;
import com.qiniu.android.utils.UrlSafeBase64;
import com.qiniu.android.utils.Utils;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.apache.http.protocol.HTTP;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class RequestTransaction {
    private final Configuration config;
    private final String key;
    private HttpRegionRequest regionRequest;
    private UploadRequestInfo requestInfo;
    private UploadRequestState requestState;
    private final UpToken token;
    private final UploadOptions uploadOption;
    private final String userAgent;

    public interface RequestCompleteHandler {
        void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics uploadRegionRequestMetrics, JSONObject jSONObject);
    }

    public RequestTransaction(List<String> hosts, UpToken token) {
        this(new Configuration.Builder().build(), UploadOptions.defaultOptions(), hosts, (String) null, (String) null, token);
    }

    public RequestTransaction(List<String> hosts, String regionId, UpToken token) {
        this(new Configuration.Builder().build(), UploadOptions.defaultOptions(), hosts, regionId, (String) null, token);
    }

    public RequestTransaction(Configuration config, UploadOptions uploadOption, List<String> hosts, String regionId, String key, UpToken token) {
        this(config, uploadOption, key, token);
        IUploadRegion region = new UploadDomainRegion();
        region.setupRegionData(ZoneInfo.buildInfo(hosts, regionId));
        initData(region, region);
    }

    public RequestTransaction(Configuration config, UploadOptions uploadOption, IUploadRegion targetRegion, IUploadRegion currentRegion, String key, UpToken token) {
        this(config, uploadOption, key, token);
        initData(targetRegion, currentRegion);
    }

    private RequestTransaction(Configuration config, UploadOptions uploadOption, String key, UpToken token) {
        this.config = config;
        this.uploadOption = uploadOption;
        this.key = key;
        this.token = token;
        this.userAgent = UserAgent.instance().getUa(token.accessKey != null ? token.accessKey : "");
    }

    private void initData(IUploadRegion targetRegion, IUploadRegion currentRegion) {
        this.requestState = new UploadRequestState();
        UploadRequestInfo uploadRequestInfo = new UploadRequestInfo();
        this.requestInfo = uploadRequestInfo;
        uploadRequestInfo.targetRegionId = targetRegion.getZoneInfo().getRegionId();
        this.requestInfo.currentRegionId = currentRegion.getZoneInfo().getRegionId();
        this.requestInfo.bucket = this.token.bucket;
        this.requestInfo.key = this.key;
        this.regionRequest = new HttpRegionRequest(this.config, this.uploadOption, this.token, currentRegion, this.requestInfo, this.requestState);
    }

    public void queryUploadHosts(boolean isAsync, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "uc_query";
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.1
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo, JSONObject response) {
                return !responseInfo.isOK();
            }
        };
        HashMap<String, String> header = new HashMap<>();
        header.put("User-Agent", this.userAgent);
        StringBuilder sb = new StringBuilder();
        sb.append("/v4/query?ak=");
        sb.append(this.token.accessKey != null ? this.token.accessKey : "");
        sb.append("&bucket=");
        sb.append(this.token.bucket != null ? this.token.bucket : "");
        String action = sb.toString();
        this.regionRequest.get(action, isAsync, header, shouldRetryHandler, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.2
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo, requestMetrics, response, completeHandler);
            }
        });
    }

    public void uploadFormData(byte[] data, String fileName, boolean isAsync, RequestProgressHandler progressHandler, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "form";
        HashMap<String, String> param = new HashMap<>();
        if (this.uploadOption.params != null) {
            param.putAll(this.uploadOption.params);
        }
        String str = this.key;
        if (str != null && str.length() > 0) {
            param.put(ConfigData.CONFIG_KEY, this.key);
        }
        param.put("token", this.token.token != null ? this.token.token : "");
        if (this.uploadOption.checkCrc) {
            param.put("crc32", String.valueOf(Crc32.bytes(data)));
        }
        StringBuilder paramPairString = new StringBuilder();
        Set<String> paramKeySet = param.keySet();
        for (String key : paramKeySet) {
            String value = param.get(key);
            paramPairString.append(String.format("--%s\r\n%s; name=\"%s\"\r\n\r\n", "werghnvt54wef654rjuhgb56trtg34tweuyrgf", "Content-Disposition: form-data", key));
            paramPairString.append(String.format("%s\r\n", value));
        }
        String filePairFrontString = String.format("--%s\r\n%s; name=\"%s\"; filename=\"%s\"\nContent-Type:%s\r\n\r\n", "werghnvt54wef654rjuhgb56trtg34tweuyrgf", "Content-Disposition: form-data", UriUtil.LOCAL_FILE_SCHEME, Utils.formEscape(fileName), this.uploadOption.mimeType);
        String filePairBehindString = String.format("\r\n--%s--\r\n", "werghnvt54wef654rjuhgb56trtg34tweuyrgf");
        byte[] paramPair = paramPairString.toString().getBytes();
        byte[] filePairFront = filePairFrontString.getBytes();
        byte[] filePairBehind = filePairBehindString.getBytes();
        byte[] body = new byte[paramPair.length + filePairFront.length + data.length + filePairBehind.length];
        System.arraycopy(paramPair, 0, body, 0, paramPair.length);
        System.arraycopy(filePairFront, 0, body, paramPair.length, filePairFront.length);
        System.arraycopy(data, 0, body, paramPair.length + filePairFront.length, data.length);
        System.arraycopy(filePairBehind, 0, body, paramPair.length + filePairFront.length + data.length, filePairBehind.length);
        HashMap<String, String> header = new HashMap<>();
        header.put("Content-Type", "multipart/form-data; boundary=werghnvt54wef654rjuhgb56trtg34tweuyrgf");
        header.put("Content-Length", String.valueOf(body.length));
        header.put("User-Agent", this.userAgent);
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.3
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo, JSONObject response) {
                return !responseInfo.isOK();
            }
        };
        this.regionRequest.post(null, isAsync, body, header, shouldRetryHandler, progressHandler, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.4
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo, requestMetrics, response, completeHandler);
            }
        });
    }

    public void makeBlock(long blockOffset, long blockSize, byte[] firstChunkData, boolean isAsync, RequestProgressHandler progressHandler, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "mkblk";
        this.requestInfo.fileOffset = new Long(blockOffset);
        Object[] objArr = new Object[1];
        objArr[0] = this.token.token != null ? this.token.token : "";
        String token = String.format("UpToken %s", objArr);
        HashMap<String, String> header = new HashMap<>();
        header.put("Authorization", token);
        header.put("Content-Type", "application/octet-stream");
        header.put("User-Agent", this.userAgent);
        String action = String.format("/mkblk/%d", Long.valueOf(blockSize));
        final String chunkCrc = String.format("%d", Long.valueOf(Crc32.bytes(firstChunkData)));
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.5
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo, JSONObject response) throws JSONException {
                if (response == null) {
                    return true;
                }
                String ctx = null;
                String crcServer = null;
                try {
                    ctx = response.getString("ctx");
                    crcServer = String.valueOf(response.getLong("crc32"));
                } catch (JSONException e) {
                }
                return !responseInfo.isOK() || ctx == null || crcServer == null || !chunkCrc.equals(crcServer);
            }
        };
        this.regionRequest.post(action, isAsync, firstChunkData, header, shouldRetryHandler, progressHandler, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.6
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo, requestMetrics, response, completeHandler);
            }
        });
    }

    public void uploadChunk(String blockContext, long blockOffset, byte[] chunkData, long chunkOffset, boolean isAsync, RequestProgressHandler progressHandler, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "bput";
        this.requestInfo.fileOffset = new Long(blockOffset + chunkOffset);
        Object[] objArr = new Object[1];
        objArr[0] = this.token.token != null ? this.token.token : "";
        String token = String.format("UpToken %s", objArr);
        HashMap<String, String> header = new HashMap<>();
        header.put("Authorization", token);
        header.put("Content-Type", "application/octet-stream");
        header.put("User-Agent", this.userAgent);
        String action = String.format("/bput/%s/%d", blockContext, Long.valueOf(chunkOffset));
        final String chunkCrc = String.format("%d", Long.valueOf(Crc32.bytes(chunkData)));
        LogUtil.i(String.format("blockOffset:%d chunkOffset:%d chunkSize:%d", Long.valueOf(blockOffset), Long.valueOf(chunkOffset), Integer.valueOf(chunkData.length)));
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.7
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo, JSONObject response) throws JSONException {
                if (response == null) {
                    return true;
                }
                String ctx = null;
                String crcServer = null;
                try {
                    ctx = response.getString("ctx");
                    crcServer = String.valueOf(response.getLong("crc32"));
                } catch (JSONException e) {
                }
                return !responseInfo.isOK() || ctx == null || crcServer == null || !chunkCrc.equals(crcServer);
            }
        };
        this.regionRequest.post(action, isAsync, chunkData, header, shouldRetryHandler, progressHandler, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.8
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo, requestMetrics, response, completeHandler);
            }
        });
    }

    public void makeFile(long fileSize, String fileName, String[] blockContexts, boolean isAsync, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "mkfile";
        if (blockContexts == null) {
            ResponseInfo responseInfo = ResponseInfo.invalidArgument("invalid blockContexts");
            completeAction(responseInfo, null, responseInfo.response, completeHandler);
            return;
        }
        Object[] objArr = new Object[1];
        objArr[0] = this.token.token != null ? this.token.token : "";
        String token = String.format("UpToken %s", objArr);
        HashMap<String, String> header = new HashMap<>();
        header.put("Authorization", token);
        header.put("Content-Type", "application/octet-stream");
        header.put("User-Agent", this.userAgent);
        String mimeType = String.format("/mimeType/%s", UrlSafeBase64.encodeToString(this.uploadOption.mimeType));
        String action = String.format("/mkfile/%d%s", Long.valueOf(fileSize), mimeType);
        String str = this.key;
        if (str != null) {
            String keyStr = String.format("/key/%s", UrlSafeBase64.encodeToString(str));
            action = action + keyStr;
        }
        if (this.uploadOption.params != null) {
            Set<String> paramKeySet = this.uploadOption.params.keySet();
            for (String paramKey : paramKeySet) {
                String value = this.uploadOption.params.get(paramKey);
                if (value != null) {
                    String param = MqttTopic.TOPIC_LEVEL_SEPARATOR + paramKey + MqttTopic.TOPIC_LEVEL_SEPARATOR + UrlSafeBase64.encodeToString(value);
                    action = action + param;
                }
            }
        }
        String fname = String.format("/fname/%s", UrlSafeBase64.encodeToString(fileName));
        byte[] body = StringUtils.join(blockContexts, ",").getBytes();
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.9
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo2, JSONObject response) {
                return !responseInfo2.isOK();
            }
        };
        this.regionRequest.post(action + fname, isAsync, body, header, shouldRetryHandler, null, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.10
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo2, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo2, requestMetrics, response, completeHandler);
            }
        });
    }

    public void reportLog(byte[] logData, String logClientId, boolean isAsync, final RequestCompleteHandler completeHandler) {
        this.requestInfo.requestType = "uplog";
        Object[] objArr = new Object[1];
        objArr[0] = this.token.token != null ? this.token.token : "";
        String token = String.format("UpToken %s", objArr);
        HashMap<String, String> header = new HashMap<>();
        header.put("Authorization", token);
        header.put("Content-Type", HTTP.PLAIN_TEXT_TYPE);
        header.put("User-Agent", this.userAgent);
        if (logClientId != null) {
            header.put("X-Log-Client-Id", logClientId);
        }
        RequestShouldRetryHandler shouldRetryHandler = new RequestShouldRetryHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.11
            @Override // com.qiniu.android.http.request.handler.RequestShouldRetryHandler
            public boolean shouldRetry(ResponseInfo responseInfo, JSONObject response) {
                return !responseInfo.isOK();
            }
        };
        this.regionRequest.post("/log/4?compressed=gzip", isAsync, GZipUtil.gZip(logData), header, shouldRetryHandler, null, new HttpRegionRequest.RequestCompleteHandler() { // from class: com.qiniu.android.http.request.RequestTransaction.12
            @Override // com.qiniu.android.http.request.HttpRegionRequest.RequestCompleteHandler
            public void complete(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response) {
                RequestTransaction.this.completeAction(responseInfo, requestMetrics, response, completeHandler);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeAction(ResponseInfo responseInfo, UploadRegionRequestMetrics requestMetrics, JSONObject response, RequestCompleteHandler completeHandler) {
        this.requestInfo = null;
        this.regionRequest = null;
        this.regionRequest = null;
        if (completeHandler != null) {
            completeHandler.complete(responseInfo, requestMetrics, response);
        }
    }
}
