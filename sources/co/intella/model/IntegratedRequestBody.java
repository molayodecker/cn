package co.intella.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class IntegratedRequestBody {

    @SerializedName("Data")
    @JsonProperty("Data")
    private String requestData;

    @SerializedName("Header")
    @JsonProperty("Header")
    private RequestHeader requestHeader;

    public RequestHeader getRequestHeader() {
        return this.requestHeader;
    }

    public void setRequestHeader(RequestHeader requestHeader) {
        this.requestHeader = requestHeader;
    }

    public String getRequestData() {
        return this.requestData;
    }

    public void setRequestData(String requestData) {
        this.requestData = requestData;
    }
}
