package com.qiniu.android.http.dns;

import java.io.Serializable;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
class DnsNetworkAddress implements IDnsNetworkAddress, Serializable {
    private final String hostValue;
    private final String ipValue;
    private final String sourceValue;
    private final Long timestampValue;
    private final Long ttlValue;

    static DnsNetworkAddress address(JSONObject jsonObject) throws JSONException {
        String hostValue = null;
        String ipValue = null;
        Long ttlValue = null;
        String sourceValue = null;
        Long timestampValue = null;
        try {
            hostValue = jsonObject.getString("hostValue");
        } catch (JSONException e) {
        }
        try {
            ipValue = jsonObject.getString("ipValue");
        } catch (JSONException e2) {
        }
        try {
            ttlValue = Long.valueOf(jsonObject.getLong("ttlValue"));
        } catch (JSONException e3) {
        }
        try {
            timestampValue = Long.valueOf(jsonObject.getLong("timestampValue"));
        } catch (JSONException e4) {
        }
        try {
            sourceValue = jsonObject.getString("sourceValue");
        } catch (JSONException e5) {
        }
        DnsNetworkAddress networkAddress = new DnsNetworkAddress(hostValue, ipValue, ttlValue, sourceValue, timestampValue);
        return networkAddress;
    }

    DnsNetworkAddress(String hostValue, String ipValue, Long ttlValue, String sourceValue, Long timestampValue) {
        this.hostValue = hostValue;
        this.ipValue = ipValue;
        this.ttlValue = ttlValue;
        this.sourceValue = sourceValue;
        this.timestampValue = timestampValue;
    }

    JSONObject toJson() throws JSONException {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("hostValue", this.hostValue);
        } catch (JSONException e) {
        }
        try {
            jsonObject.put("ipValue", this.ipValue);
        } catch (JSONException e2) {
        }
        try {
            jsonObject.put("ttlValue", this.ttlValue);
        } catch (JSONException e3) {
        }
        try {
            jsonObject.put("timestampValue", this.timestampValue);
        } catch (JSONException e4) {
        }
        try {
            jsonObject.put("sourceValue", this.sourceValue);
        } catch (JSONException e5) {
        }
        return jsonObject;
    }

    @Override // com.qiniu.android.http.dns.IDnsNetworkAddress
    public String getHostValue() {
        return this.hostValue;
    }

    @Override // com.qiniu.android.http.dns.IDnsNetworkAddress
    public String getIpValue() {
        return this.ipValue;
    }

    @Override // com.qiniu.android.http.dns.IDnsNetworkAddress
    public Long getTtlValue() {
        return this.ttlValue;
    }

    @Override // com.qiniu.android.http.dns.IDnsNetworkAddress
    public String getSourceValue() {
        return this.sourceValue;
    }

    @Override // com.qiniu.android.http.dns.IDnsNetworkAddress
    public Long getTimestampValue() {
        return this.timestampValue;
    }
}
