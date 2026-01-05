package co.intella.net;

import co.intella.crypto.AesCryptoUtil;
import co.intella.crypto.RsaCryptoUtil;
import co.intella.model.IntegratedRequest;
import co.intella.model.IntegratedRequestBody;
import co.intella.model.RequestHeader;
import com.google.gson.Gson;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/* loaded from: classes2.dex */
public class HttpRequestUtil {
    public static String httpGet(String url) throws Exception {
        return doGet(url);
    }

    public static String getEncryptRequestJson(Map<String, String> requestMap, PublicKey publicKey, SecretKey secretKey) throws Exception {
        String aesKey = Base64.encode(secretKey.getEncoded());
        IntegratedRequest request = new IntegratedRequest();
        IntegratedRequestBody body = new IntegratedRequestBody();
        String rawJson = new Gson().toJson(requestMap);
        RequestHeader header = (RequestHeader) new Gson().fromJson(rawJson, RequestHeader.class);
        Map<String, String> dataMap = new HashMap<>();
        ArrayList<String> ignoreList = new ArrayList<String>() { // from class: co.intella.net.HttpRequestUtil.1
            {
                add("Method");
                add("ServiceType");
                add("MchId");
                add("CreateTime");
                add("TradeKey");
            }
        };
        for (String key : requestMap.keySet()) {
            if (!ignoreList.contains(key)) {
                dataMap.put(key, requestMap.get(key));
            }
        }
        body.setRequestData(new Gson().toJson(dataMap));
        body.setRequestHeader(header);
        String json = new Gson().toJson(body);
        String encryptRequestBody = Base64.encode(AesCryptoUtil.encrypt(secretKey, Constant.IV, json));
        request.setRequestBody(encryptRequestBody);
        String encryptAesKey = Base64.encode(RsaCryptoUtil.encrypt(aesKey, publicKey));
        request.setApiKey(encryptAesKey);
        return new Gson().toJson(request);
    }

    public static String post(String requestUrl, Map<String, String> requestMap, PublicKey publicKey, SecretKey secretKey) throws Exception {
        String requestJson = getEncryptRequestJson(requestMap, publicKey, secretKey);
        return post(requestUrl, requestJson);
    }

    public static String httpsPost(String httpsRequestUrl, Map<String, String> requestMap) throws Exception {
        String requestJson = new Gson().toJson(requestMap);
        return httpsRequest(httpsRequestUrl, requestJson, "POST");
    }

    public static String httpsPost(String httpsRequestUrl, Map<String, String> requestMap, PublicKey publicKey, SecretKey secretKey) throws Exception {
        String requestJson = getEncryptRequestJson(requestMap, publicKey, secretKey);
        return httpsRequest(httpsRequestUrl, requestJson, "POST");
    }

    public static String httpsGet(String httpsRequestUrl) throws Exception {
        return httpsRequest(httpsRequestUrl, null, "GET");
    }

    public static String post(String requestUrl, Map<String, String> requestMap, PrivateKey privateKey) throws Exception {
        return post(requestUrl, getSignedContentJson(requestMap, privateKey));
    }

    public static String httpsPost(String requestUrl, Map<String, String> requestMap, PrivateKey privateKey) throws Exception {
        return httpsRequest(requestUrl, getSignedContentJson(requestMap, privateKey), "POST");
    }

    public static String post(String url, String data, boolean prettyPrint) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.getOutputStream().write(data.getBytes("UTF-8"));
        conn.getOutputStream().flush();
        conn.getOutputStream().close();
        BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder text = new StringBuilder();
        while (true) {
            String line = rd.readLine();
            if (line == null) {
                break;
            }
            text.append(line);
            if (line.length() < 1 && line.charAt(0) == 65279) {
                text.deleteCharAt(0);
            }
        }
        if (prettyPrint) {
            return text.toString().replaceAll("\\s", "");
        }
        return text.toString();
    }

    public static String doRequest(String url, Map<String, String> requestData, SecretKey secretKey, PublicKey publicKey, int timeout) throws Exception {
        String encryptResponse = httpsPost(url, requestData, publicKey, secretKey);
        return AesCryptoUtil.decryptResponse(secretKey, Constant.IV, encryptResponse);
    }

    public static String doRequest(String url, Map<String, String> requestData, SecretKey secretKey, PublicKey publicKey) throws Exception {
        return doRequest(url, requestData, secretKey, publicKey, ConfigUtil.age_delay_time);
    }

    public static String post(String url, String data) throws Exception {
        return post(url, data, true);
    }

    private static String getSignedContentJson(Map<String, String> requestMap, PrivateKey privateKey) throws Exception {
        String[] keySet = (String[]) requestMap.keySet().toArray(new String[0]);
        String str = getContent(requestMap, keySet);
        requestMap.put("sign", RsaCryptoUtil.sign(str, privateKey));
        return new Gson().toJson(requestMap);
    }

    private static String getContent(Map<String, String> map, String[] keyArray) {
        List<String> keys = new LinkedList<>();
        Collections.addAll(keys, keyArray);
        Collections.sort(keys);
        String preStr = "";
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            String value = map.get(key);
            preStr = i == keys.size() - 1 ? preStr + key + "=" + value : preStr + key + "=" + value + "&";
        }
        return preStr;
    }

    public static String httpsRequest(String requestUrl, String data, String method, int timeout) throws Exception {
        TrustManager[] trustAllCerts = {new X509TrustManager() { // from class: co.intella.net.HttpRequestUtil.2
            @Override // javax.net.ssl.X509TrustManager
            public X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override // javax.net.ssl.X509TrustManager
            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            @Override // javax.net.ssl.X509TrustManager
            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        }};
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, trustAllCerts, null);
        URL url = new URL(requestUrl);
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setSSLSocketFactory(context.getSocketFactory());
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setReadTimeout(timeout);
        connection.setConnectTimeout(timeout);
        connection.setDoInput(true);
        if ("GET".equals(method)) {
            connection.setRequestMethod(method);
            connection.setDoOutput(false);
        } else if ("POST".equals(method)) {
            connection.setRequestMethod(method);
            connection.setDoOutput(true);
            if (data != null) {
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), "UTF-8"));
                writer.write(data);
                writer.flush();
                writer.close();
                connection.getOutputStream().flush();
                connection.getOutputStream().close();
            }
        }
        StringBuilder text = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
        while (true) {
            String line = reader.readLine();
            if (line != null) {
                text.append(line);
            } else {
                reader.close();
                return text.toString();
            }
        }
    }

    public static String httpsRequest(String requestUrl, String data, String method) throws Exception {
        return httpsRequest(requestUrl, data, method, ConfigUtil.age_delay_time);
    }

    private static String doGet(String url) throws Exception {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("GET");
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
        StringBuilder response = new StringBuilder();
        while (true) {
            String inputLine = in.readLine();
            if (inputLine != null) {
                response.append(inputLine);
            } else {
                in.close();
                return response.toString();
            }
        }
    }
}
