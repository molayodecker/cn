package com.qiniu.android.dns.http;

import com.qiniu.android.common.Constants;
import com.qiniu.android.dns.Domain;
import com.qiniu.android.dns.IResolver;
import com.qiniu.android.dns.NetworkInfo;
import com.qiniu.android.dns.Record;
import com.qiniu.android.dns.util.Hex;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes2.dex */
public final class DnspodEnterprise implements IResolver {
    private final String id;
    private final String ip;
    private final SecretKeySpec key;
    private final int timeout;

    public DnspodEnterprise(String id, String key, String ip) {
        this(id, key, ip, 10);
    }

    public DnspodEnterprise(String id, String key, String ip, int timeout) throws UnsupportedEncodingException {
        this.id = id;
        this.ip = ip;
        this.timeout = timeout;
        try {
            byte[] k = key.getBytes(Constants.UTF_8);
            this.key = new SecretKeySpec(k, "DES");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }

    public DnspodEnterprise(String id, String key) {
        this(id, key, "119.29.29.29");
    }

    @Override // com.qiniu.android.dns.IResolver
    public Record[] resolve(Domain domain, NetworkInfo info) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, IOException, InvalidKeyException, NumberFormatException {
        int length;
        URL url = new URL("http://" + this.ip + "/d?ttl=1&dn=" + encrypt(domain.domain) + "&id=" + this.id);
        HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
        httpConn.setConnectTimeout(3000);
        httpConn.setReadTimeout(this.timeout * 1000);
        int responseCode = httpConn.getResponseCode();
        if (responseCode != 200 || (length = httpConn.getContentLength()) <= 0 || length > 1024) {
            return null;
        }
        InputStream is = httpConn.getInputStream();
        byte[] data = new byte[length];
        int read = is.read(data);
        is.close();
        if (read <= 0) {
            return null;
        }
        String response = new String(data, 0, read);
        String result = decrypt(response);
        String[] r1 = result.split(",");
        if (r1.length != 2) {
            return null;
        }
        try {
            int ttl = Integer.parseInt(r1[1]);
            String[] ips = r1[0].split(";");
            if (ips.length == 0) {
                return null;
            }
            Record[] records = new Record[ips.length];
            long time = System.currentTimeMillis() / 1000;
            for (int i = 0; i < ips.length; i++) {
                records[i] = new Record(ips[i], 1, ttl, time, Record.Source.DnspodEnterprise);
            }
            return records;
        } catch (Exception e) {
            return null;
        }
    }

    private String encrypt(String domain) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        try {
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
            cipher.init(1, this.key);
            byte[] encryptedString = cipher.doFinal(domain.getBytes(Constants.UTF_8));
            return Hex.encodeHexString(encryptedString) + "&id=" + this.id;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private String decrypt(String data) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        try {
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
            cipher.init(2, this.key);
            byte[] decrypted = cipher.doFinal(Hex.decodeHex(data.toCharArray()));
            return new String(decrypted);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
