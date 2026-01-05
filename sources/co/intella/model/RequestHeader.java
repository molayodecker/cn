package co.intella.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class RequestHeader {

    @SerializedName("CreateTime")
    @JsonProperty("CreateTime")
    private String createTime;

    @SerializedName("MchId")
    @JsonProperty("MchId")
    private String merchantId;

    @SerializedName("Method")
    @JsonProperty("Method")
    private String method;

    @SerializedName("ServiceType")
    @JsonProperty("ServiceType")
    private String serviceType;

    @SerializedName("TradeKey")
    @JsonProperty("TradeKey")
    private String tradeKey;

    public String getMethod() {
        return this.method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getServiceType() {
        return this.serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getMerchantId() {
        return this.merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getTradeKey() {
        return this.tradeKey;
    }

    public void setTradeKey(String tradeKey) {
        this.tradeKey = tradeKey;
    }
}
