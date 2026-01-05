package co.intella.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class IntegratedRequest {

    @SerializedName("ApiKey")
    @JsonProperty("ApiKey")
    private String apiKey;

    @SerializedName("Request")
    @JsonProperty("Request")
    private String requestBody;

    public String getRequestBody() {
        return this.requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getApiKey() {
        return this.apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
