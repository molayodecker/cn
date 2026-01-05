package com.qiniu.android.dns.http;

import com.qiniu.android.dns.DnsException;
import com.qiniu.android.dns.Domain;
import com.qiniu.android.dns.IResolver;
import com.qiniu.android.dns.NetworkInfo;
import com.qiniu.android.dns.Record;
import com.qiniu.android.dns.util.DES;
import com.qiniu.android.dns.util.MD5;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.apache.commons.cli.HelpFormatter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class QiniuDns implements IResolver {
    private static final String ENDPOINT = "http://httpdns.qnydns.net:18302/";
    private static final String ENDPOINT_SSL = "https://httpdns.qnydns.net:18443/";
    private static String mAccountId;
    private static String mEncryptKey;
    private static int mExpireTimeSecond = 0;
    private static boolean mIsEncrypted = true;
    private static boolean mIsHttps = true;

    public QiniuDns(String accountId, String encryptKey, int expireTimeSecond) {
        mAccountId = accountId;
        mEncryptKey = encryptKey;
        mExpireTimeSecond = expireTimeSecond;
    }

    public void setEncrypted(boolean encrypted) {
        mIsEncrypted = encrypted;
    }

    public void setHttps(boolean https) {
        mIsHttps = https;
    }

    @Override // com.qiniu.android.dns.IResolver
    public Record[] resolve(Domain domain, NetworkInfo info) throws IOException {
        String string;
        JSONArray result;
        if (mAccountId == null || mEncryptKey == null) {
            throw new DnsException(domain.domain, "Invalid account id or encrypt key");
        }
        if (mIsHttps) {
            string = ENDPOINT_SSL;
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(ENDPOINT);
            sb.append(mAccountId);
            sb.append("/d?dn=");
            sb.append(mIsEncrypted ? DES.encrypt(domain.domain, mEncryptKey) : domain.domain);
            sb.append("&e=");
            sb.append(Integer.toString(mExpireTimeSecond));
            sb.append("&s=");
            sb.append(MD5.encrypt(domain.domain + HelpFormatter.DEFAULT_OPT_PREFIX + mEncryptKey + HelpFormatter.DEFAULT_OPT_PREFIX + mExpireTimeSecond));
            sb.append("&ttl=1&echo=1");
            string = sb.toString();
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(string).openConnection();
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(10000);
        if (connection.getResponseCode() != 200) {
            return null;
        }
        StringBuilder sb2 = new StringBuilder();
        BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        while (true) {
            String line = br.readLine();
            if (line != null) {
                sb2.append(line);
            } else {
                try {
                    break;
                } catch (JSONException e) {
                    e.printStackTrace();
                    return null;
                }
            }
        }
        if (mIsEncrypted) {
            result = new JSONArray(DES.decrypt(new JSONObject(sb2.toString()).optString("data"), mEncryptKey)).optJSONArray(0);
        } else {
            result = new JSONObject(sb2.toString()).optJSONArray("data").optJSONArray(0);
        }
        if (result.length() <= 0) {
            return null;
        }
        Record[] records = new Record[result.length()];
        for (int i = 0; i < records.length; i++) {
            JSONObject item = result.optJSONObject(i);
            records[i] = new Record(item.optString("data"), 1, item.optInt("TTL"), System.currentTimeMillis() / 1000, Record.Source.DnspodFree);
        }
        return records;
    }
}
