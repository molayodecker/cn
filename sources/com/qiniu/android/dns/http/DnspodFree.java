package com.qiniu.android.dns.http;

import com.qiniu.android.dns.Domain;
import com.qiniu.android.dns.IResolver;
import com.qiniu.android.dns.NetworkInfo;
import com.qiniu.android.dns.Record;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/* loaded from: classes2.dex */
public final class DnspodFree implements IResolver {
    private final String ip;
    private final int timeout;

    public DnspodFree(String ip) {
        this(ip, 10);
    }

    public DnspodFree(String ip, int timeout) {
        this.ip = ip;
        this.timeout = timeout;
    }

    public DnspodFree() {
        this("119.29.29.29");
    }

    @Override // com.qiniu.android.dns.IResolver
    public Record[] resolve(Domain domain, NetworkInfo info) throws IOException, NumberFormatException {
        int length;
        URL url = new URL("http://" + this.ip + "/d?ttl=1&dn=" + domain.domain);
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
        String[] r1 = response.split(",");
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
                records[i] = new Record(ips[i], 1, ttl, time, Record.Source.DnspodFree);
            }
            return records;
        } catch (Exception e) {
            return null;
        }
    }
}
