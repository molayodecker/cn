package com.qiniu.android.http;

import com.qiniu.android.common.Constants;
import com.qiniu.android.http.request.Request;
import java.util.Locale;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class ResponseInfo {
    public static final int Cancelled = -2;
    public static final int CannotConnectToHost = -1004;
    public static final int Crc32NotMatch = -406;
    public static final int InvalidArgument = -4;
    public static final int InvalidFile = -3;
    public static final int InvalidToken = -5;
    public static final int LocalIOError = -7;
    public static final int MaliciousResponseError = -8;
    public static final int NetworkConnectionLost = -1005;
    public static final int NetworkError = -1;
    public static final int NetworkProtocolError = 100;
    public static final int NetworkSSLError = -1200;
    public static final int NetworkSlow = -1009;
    public static final int NoUsableHostError = -9;
    public static final int ParseError = -1015;

    @Deprecated
    public static final int PasrseError = -1015;
    public static final int RequestSuccess = 200;

    @Deprecated
    public static final int ResquestSuccess = 200;
    public static final int TimedOut = -1001;
    public static final int UnexpectedSysCallError = -10;
    public static final int UnknownError = 10000;
    public static final int UnknownHost = -1003;
    public static final int ZeroSizeFile = -6;
    public final String error;
    public final String host;
    public final String id;
    public String message;
    public final String reqId;
    public final JSONObject response;
    public final Map<String, String> responseHeader;
    public final int statusCode;
    public final long timeStamp;
    public final String xlog;
    public final String xvia;

    private ResponseInfo(JSONObject json, Map<String, String> responseHeader, int statusCode, String reqId, String xlog, String xvia, String host, String error) throws JSONException {
        this.response = json;
        this.responseHeader = responseHeader;
        this.statusCode = statusCode;
        this.reqId = reqId != null ? reqId : "";
        this.xlog = xlog;
        this.xvia = xvia;
        this.host = host;
        this.id = UserAgent.instance().id;
        this.timeStamp = System.currentTimeMillis() / 1000;
        if (error == null && !isOK()) {
            String errorP = null;
            if (json != null) {
                try {
                    errorP = json.getString("error");
                } catch (JSONException e) {
                }
            }
            this.error = errorP;
            return;
        }
        this.error = error;
    }

    public static ResponseInfo zeroSize(String desc) {
        return errorInfo(-6, desc != null ? desc : "data size is 0");
    }

    public static ResponseInfo cancelled() {
        return errorInfo(-2, "cancelled by user");
    }

    public static ResponseInfo invalidArgument(String desc) {
        return errorInfo(-4, desc);
    }

    public static ResponseInfo invalidToken(String desc) {
        return errorInfo(-5, desc);
    }

    public static ResponseInfo fileError(Exception e) {
        return errorInfo(-3, e != null ? e.getMessage() : null);
    }

    public static ResponseInfo networkError(String desc) {
        return errorInfo(-1, desc);
    }

    public static ResponseInfo localIOError(String desc) {
        return errorInfo(-7, desc);
    }

    public static ResponseInfo maliciousResponseError(String desc) {
        return errorInfo(-8, desc);
    }

    public static ResponseInfo noUsableHostError(String desc) {
        return errorInfo(-9, desc);
    }

    public static ResponseInfo unexpectedSysCallError(String desc) {
        return errorInfo(-10, desc);
    }

    public static ResponseInfo errorInfo(int statusCode, String error) {
        ResponseInfo responseInfo = new ResponseInfo(null, null, statusCode, null, null, null, null, error);
        return responseInfo;
    }

    public static ResponseInfo create(Request request, int responseCode, Map<String, String> responseHeader, JSONObject response, String errorMessage) {
        String reqId;
        String xlog;
        String xvia;
        int responseCode2;
        JSONObject response2;
        String errorMessage2;
        String host = request != null ? request.host : null;
        if (responseHeader == null) {
            reqId = null;
            xlog = null;
            xvia = null;
        } else {
            String reqId2 = responseHeader.get("x-reqid");
            String reqId3 = reqId2;
            String xlog2 = responseHeader.get("x-log");
            String xlog3 = xlog2;
            if (responseHeader.get("x-via") != null) {
                String xvia2 = responseHeader.get("x-via");
                reqId = reqId3;
                xlog = xlog3;
                xvia = xvia2;
            } else if (responseHeader.get("x-px") != null) {
                String xvia3 = responseHeader.get("x-px");
                reqId = reqId3;
                xlog = xlog3;
                xvia = xvia3;
            } else if (responseHeader.get("fw-via") == null) {
                reqId = reqId3;
                xlog = xlog3;
                xvia = null;
            } else {
                String xvia4 = responseHeader.get("fw-via");
                reqId = reqId3;
                xlog = xlog3;
                xvia = xvia4;
            }
        }
        if (response != null && (reqId == null || xlog == null)) {
            responseCode2 = -8;
            errorMessage2 = "this is a malicious response";
            response2 = null;
        } else {
            responseCode2 = responseCode;
            response2 = response;
            errorMessage2 = errorMessage;
        }
        ResponseInfo responseInfo = new ResponseInfo(response2, responseHeader, responseCode2, reqId, xlog, xvia, host, errorMessage2);
        return responseInfo;
    }

    public static boolean isStatusCodeForBrokenNetwork(int code) {
        return code == -1 || code == -1003 || code == -1004 || code == -1001 || code == -1005;
    }

    public boolean isCancelled() {
        return this.statusCode == -2;
    }

    public boolean isOK() {
        return this.statusCode == 200 && this.error == null && (hasReqId() || this.response != null);
    }

    public boolean couldRetry() {
        if (isCancelled()) {
            return false;
        }
        int i = this.statusCode;
        if (i > 300 && i < 400) {
            return false;
        }
        if ((i > 400 && i < 500) || i == 501 || i == 573 || i == 608 || i == 612 || i == 614 || i == 616 || i == 619 || i == 630 || i == 631 || i == 640 || i == 701) {
            return false;
        }
        if (i < -1 && i > -1000) {
            return false;
        }
        return true;
    }

    public boolean couldRegionRetry() {
        int i;
        if (!couldRetry() || (i = this.statusCode) == 400 || i == 579) {
            return false;
        }
        return true;
    }

    public boolean couldHostRetry() {
        int i;
        if (!couldRegionRetry() || (i = this.statusCode) == 502 || i == 503 || i == 571 || i == 599) {
            return false;
        }
        return true;
    }

    public boolean isTlsError() {
        if (this.statusCode == -1200) {
            return true;
        }
        return false;
    }

    public boolean canConnectToHost() {
        if (this.statusCode > 99 || isCancelled()) {
            return true;
        }
        return false;
    }

    public boolean isHostUnavailable() {
        int i;
        if (isTlsError() || (i = this.statusCode) == 502 || i == 503 || i == 504 || i == 599) {
            return true;
        }
        return false;
    }

    public boolean isNetworkBroken() {
        return this.statusCode == -1;
    }

    public boolean isServerError() {
        int i = this.statusCode;
        return (i >= 500 && i < 600 && i != 579) || i == 996;
    }

    public boolean needSwitchServer() {
        return isNetworkBroken() || isServerError();
    }

    public boolean needRetry() {
        int i;
        return !isCancelled() && (needSwitchServer() || (i = this.statusCode) == 406 || ((i == 200 && this.error != null) || isNotQiniu()));
    }

    public boolean isNotQiniu() {
        int i = this.statusCode;
        return i < 500 && i >= 200 && !hasReqId() && this.response == null;
    }

    public String toString() {
        return String.format(Locale.ENGLISH, "{ver:%s,ResponseInfo:%s,status:%d, reqId:%s, xlog:%s, xvia:%s, host:%s, time:%d,error:%s}", Constants.VERSION, this.id, Integer.valueOf(this.statusCode), this.reqId, this.xlog, this.xvia, this.host, Long.valueOf(this.timeStamp), this.error);
    }

    public boolean hasReqId() {
        return this.reqId != null;
    }
}
