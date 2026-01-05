package passport.tw.com.drpassporttest.util;

import android.util.Log;
import java.io.DataOutputStream;

/* loaded from: classes3.dex */
public class SystemManager {
    public static boolean RootCommand(String command) {
        Process process = null;
        DataOutputStream os = null;
        try {
            try {
                process = Runtime.getRuntime().exec("su");
                os = new DataOutputStream(process.getOutputStream());
                os.writeBytes(command + "\n");
                os.writeBytes("exit\n");
                os.flush();
                process.waitFor();
                try {
                    os.close();
                    process.destroy();
                } catch (Exception e) {
                }
                Log.d("*** DEBUG ***", "Root SUC ");
                return true;
            } catch (Exception e2) {
                Log.d("*** DEBUG ***", "ROOT REE" + e2.getMessage());
                if (os != null) {
                    try {
                        os.close();
                    } catch (Exception e3) {
                        return false;
                    }
                }
                process.destroy();
                return false;
            }
        } catch (Throwable th) {
            if (os != null) {
                try {
                    os.close();
                } catch (Exception e4) {
                    throw th;
                }
            }
            process.destroy();
            throw th;
        }
    }

    public static String hexStringToString(String s) {
        if (s == null || s.equals("")) {
            return null;
        }
        String s2 = s.replace(" ", "");
        byte[] baKeyword = new byte[s2.length() / 2];
        for (int i = 0; i < baKeyword.length; i++) {
            try {
                baKeyword[i] = (byte) (Integer.parseInt(s2.substring(i * 2, (i * 2) + 2), 16) & 255);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        try {
            s2 = new String(baKeyword, "UTF-8");
            new String();
            return s2;
        } catch (Exception e1) {
            e1.printStackTrace();
            return s2;
        }
    }
}
