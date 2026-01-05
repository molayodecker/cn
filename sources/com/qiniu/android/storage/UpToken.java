package com.qiniu.android.storage;

import com.qiniu.android.utils.UrlSafeBase64;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class UpToken {
    public final String accessKey;
    public final String bucket;
    private String returnUrl;
    public final String token;

    private UpToken(String returnUrl, String token, String accessKey, String bucket) {
        this.returnUrl = null;
        this.returnUrl = returnUrl;
        this.token = token;
        this.accessKey = accessKey;
        this.bucket = bucket;
    }

    public static UpToken parse(String token) {
        if (token == null) {
            return null;
        }
        try {
            String[] t = token.split(":");
            if (t.length != 3) {
                return null;
            }
            byte[] dtoken = UrlSafeBase64.decode(t[2]);
            try {
                String dtokenString = new String(dtoken);
                JSONObject obj = new JSONObject(dtokenString);
                String scope = obj.optString("scope");
                String bucket = null;
                if (scope.equals("")) {
                    return null;
                }
                String[] scopeSlice = new String[2];
                try {
                    scopeSlice = scope.split(":");
                } catch (Exception e) {
                }
                if (scopeSlice.length > 0) {
                    bucket = scopeSlice[0];
                }
                int deadline = obj.optInt("deadline");
                if (deadline == 0) {
                    return null;
                }
                return new UpToken(obj.optString("returnUrl"), token, t[0], bucket);
            } catch (Exception e2) {
                return null;
            }
        } catch (Exception e3) {
            return null;
        }
    }

    public static boolean isInvalid(UpToken token) {
        return token == null || token == null;
    }

    public String toString() {
        return this.token;
    }

    public boolean hasReturnUrl() {
        return !this.returnUrl.equals("");
    }

    public String index() {
        String index = "";
        if (this.accessKey != null) {
            index = "" + this.accessKey;
        }
        if (this.bucket != null) {
            return index + this.bucket;
        }
        return index;
    }
}
