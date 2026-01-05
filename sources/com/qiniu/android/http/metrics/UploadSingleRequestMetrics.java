package com.qiniu.android.http.metrics;

import com.qiniu.android.http.ResponseInfo;
import com.qiniu.android.http.request.Request;
import java.util.Date;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class UploadSingleRequestMetrics {
    public Date connectEndDate;
    public Date connectStartDate;
    public Date domainLookupEndDate;
    public Date domainLookupStartDate;
    public Date endDate;
    public String localAddress;
    public Integer localPort;
    public String remoteAddress;
    public Integer remotePort;
    public Request request;
    public Date requestEndDate;
    public Date requestStartDate;
    public ResponseInfo response;
    public Date responseEndDate;
    public Date responseStartDate;
    public Date secureConnectionEndDate;
    public Date secureConnectionStartDate;
    public Date startDate;
    public long countOfRequestHeaderBytesSent = 0;
    public long countOfRequestBodyBytesSent = 0;
    public long countOfResponseHeaderBytesReceived = 0;
    public long countOfResponseBodyBytesReceived = 0;

    public long totalElapsedTime() {
        return time(this.startDate, this.endDate);
    }

    public long totalDnsTime() {
        return time(this.domainLookupStartDate, this.domainLookupEndDate);
    }

    public long totalConnectTime() {
        return time(this.connectStartDate, this.connectEndDate);
    }

    public long totalSecureConnectTime() {
        return time(this.secureConnectionStartDate, this.secureConnectionEndDate);
    }

    public long totalRequestTime() {
        return time(this.requestStartDate, this.requestEndDate);
    }

    public long totalWaitTime() {
        return time(this.requestEndDate, this.responseStartDate);
    }

    public long totalResponseTime() {
        return time(this.responseStartDate, this.responseEndDate);
    }

    public void setRequest(Request request) {
        if (request != null) {
            this.request = new Request(request.urlString, request.httpMethod, request.allHeaders, null, request.timeout);
        }
    }

    public long totalBytes() {
        Request request = this.request;
        if (request == null) {
            return 0L;
        }
        long headerLength = 0;
        long bodyLength = 0;
        if (request.allHeaders != null) {
            headerLength = new JSONObject(this.request.allHeaders).toString().length();
        }
        if (this.request.httpBody != null) {
            bodyLength = this.request.httpBody.length;
        }
        return headerLength + bodyLength;
    }

    public Long bytesSend() {
        long totalBytes = totalBytes();
        long bytesSend = this.countOfRequestHeaderBytesSent + this.countOfRequestBodyBytesSent;
        if (bytesSend > totalBytes) {
            bytesSend = totalBytes;
        }
        return Long.valueOf(bytesSend);
    }

    private long time(Date startDate, Date endDate) {
        if (startDate != null && endDate != null) {
            return endDate.getTime() - startDate.getTime();
        }
        return 0L;
    }
}
