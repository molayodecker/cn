package en.openvem.standardv2.service;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import java.io.IOException;
import java.net.InetAddress;

/* loaded from: classes3.dex */
public class CommonUtil {
    public static int objectToInteger(Object obj) {
        if (obj != null) {
            try {
                if (!obj.toString().trim().equals("")) {
                    return Integer.parseInt(obj.toString());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                return 0;
            }
        }
        return 0;
    }

    public static boolean pingByjava(String url) throws IOException {
        try {
            String host = getHostByUrl(url);
            boolean status = InetAddress.getByName(host).isReachable(3000);
            return status;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static final boolean pingByCmd(String url) {
        try {
            String host = getHostByUrl(url);
            Runtime runtime = Runtime.getRuntime();
            StringBuilder sb = new StringBuilder();
            sb.append("ping -c 1 ");
            sb.append(host);
            return runtime.exec(sb.toString()).waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isNetworkConnected(Context context) {
        if (context != null) {
            ConnectivityManager manager = (ConnectivityManager) context.getSystemService("connectivity");
            NetworkInfo networkInfo = manager.getActiveNetworkInfo();
            if (networkInfo != null) {
                return networkInfo.isAvailable();
            }
            return false;
        }
        return false;
    }

    public static String getHostByUrl(String url) {
        String[] arrs = url.trim().split("://");
        if (arrs.length == 1) {
            String host = arrs[0];
            return host;
        }
        String host2 = arrs[1].split(":")[0];
        return host2;
    }
}
