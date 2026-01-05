package en.openvem.standardv2.cls;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.widget.EditText;
import androidx.core.view.MotionEventCompat;
import androidx.core.view.ViewCompat;
import com.facebook.stetho.inspector.elements.Document;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.TimeZone;
import kotlin.UByte;

/* loaded from: classes3.dex */
public class clsToolBox {
    static short s(byte[] b) {
        return (short) (((b[1] & UByte.MAX_VALUE) << 8) | (b[0] & UByte.MAX_VALUE));
    }

    static short little_byte2short(byte[] b, int startindex) {
        return (short) (((b[startindex + 1] & UByte.MAX_VALUE) << 8) | (b[startindex] & UByte.MAX_VALUE));
    }

    static short big_byte2short(byte[] b) {
        return (short) (((b[0] & UByte.MAX_VALUE) << 8) | (b[1] & UByte.MAX_VALUE));
    }

    static short big_byte2short(byte[] b, int startindex) {
        return (short) (((b[startindex] & UByte.MAX_VALUE) << 8) | (b[startindex + 1] & UByte.MAX_VALUE));
    }

    public static byte[] intToByte(int number) {
        byte[] abyte = {(byte) (number & 255), (byte) ((65280 & number) >> 8), (byte) ((16711680 & number) >> 16), (byte) (((-16777216) & number) >> 24)};
        return abyte;
    }

    public static String getTimeLongString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        TimeZone timezone = TimeZone.getTimeZone("Asia/Shanghai");
        sdf.setTimeZone(timezone);
        String TemString = sdf.format(date);
        return TemString;
    }

    public static int intToByte(int number, byte[] abyte, int index) {
        int index2 = index + 1;
        abyte[index] = (byte) (number & 255);
        int index3 = index2 + 1;
        abyte[index2] = (byte) ((65280 & number) >> 8);
        int index4 = index3 + 1;
        abyte[index3] = (byte) ((16711680 & number) >> 16);
        int index5 = index4 + 1;
        abyte[index4] = (byte) (((-16777216) & number) >> 24);
        return index5;
    }

    public static int shortToByte(short number, byte[] abyte, int index) {
        int index2 = index + 1;
        abyte[index] = (byte) (number & 255);
        int index3 = index2 + 1;
        abyte[index2] = (byte) ((65280 & number) >> 8);
        return index3;
    }

    public static int little_byte2int(byte[] bytes) {
        int number = bytes[0] & UByte.MAX_VALUE;
        return number | ((bytes[1] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((bytes[2] << 16) & 16711680) | ((bytes[3] << 24) & ViewCompat.MEASURED_STATE_MASK);
    }

    public static int little_byte2int(byte[] bytes, int index) {
        int number = bytes[index + 0] & UByte.MAX_VALUE;
        return number | ((bytes[index + 1] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((bytes[index + 2] << 16) & 16711680) | ((bytes[index + 3] << 24) & ViewCompat.MEASURED_STATE_MASK);
    }

    public static Calendar ParseDateString(String datestring) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        Calendar c = Calendar.getInstance();
        try {
            Date date = sdf.parse(datestring);
            c.setTimeInMillis(date.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return c;
    }

    public static int big_byte2int(byte[] bytes) {
        int number = bytes[3] & UByte.MAX_VALUE;
        return number | ((bytes[2] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | ((bytes[1] << 16) & 16711680) | ((bytes[0] << 24) & ViewCompat.MEASURED_STATE_MASK);
    }

    public static int ParseInt(String str_sid) {
        try {
            return Integer.parseInt(str_sid);
        } catch (Exception e) {
            return 0;
        }
    }

    public static int ParseInt(String str_sid, int radix) {
        try {
            return Integer.parseInt(str_sid, radix);
        } catch (Exception e) {
            return 0;
        }
    }

    public static String AscByte2StringTerminalByNull(byte[] b, int start_index) {
        if (b == null) {
            return "";
        }
        int end_index = start_index;
        while (end_index < b.length && b[end_index] != 0) {
            end_index++;
        }
        try {
            return new String(b, start_index, end_index - start_index, "GBK");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String AscByte2StringByEndIndex(byte[] b, int start_index, int end_index) {
        if (b == null) {
            return "";
        }
        try {
            return new String(b, start_index, end_index - start_index, "GBK");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String BytesToHexString(byte[] b, int len) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < len; i++) {
            out.append(String.format("%02X,", Byte.valueOf(b[i])));
        }
        return out.toString();
    }

    public static void printX(byte x) {
        System.out.print(String.format("%02X,", Byte.valueOf(x)));
    }

    public static void printX(byte[] b, int len) {
        for (int i = 0; i < len; i++) {
            printX(b[i]);
        }
        System.out.println();
    }

    public static String getDateTimeString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String TemString = sdf.format(new Date(System.currentTimeMillis()));
        return TemString;
    }

    public static String MakeRPID() {
        String TemStr = String.format("%04d", Integer.valueOf((int) (Math.random() * 10000.0d)));
        return getTimeString() + TemStr;
    }

    public static String getTimeString() {
        return getTimeString(new Date());
    }

    public static String getTimeString(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        TimeZone timezone = TimeZone.getTimeZone("Asia/Shanghai");
        sdf.setTimeZone(timezone);
        String TemString = sdf.format(date);
        return TemString;
    }

    public static ArrayList<String> getExtSDCardPath() throws IOException {
        ArrayList<String> lResult = new ArrayList<>();
        try {
            Runtime rt = Runtime.getRuntime();
            Process proc = rt.exec("mount");
            InputStream is = proc.getInputStream();
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(isr);
            while (true) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                if (line.contains("external_sd")) {
                    String[] arr = line.split(" ");
                    String path = arr[1];
                    File file = new File(path);
                    if (file.isDirectory()) {
                        lResult.add(path);
                    }
                }
            }
            isr.close();
        } catch (Exception e) {
        }
        return lResult;
    }

    public static String getAppVersionName(Context context) throws PackageManager.NameNotFoundException {
        String versionName = "";
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), 0);
            versionName = pi.versionName;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (versionName == null) {
            return "";
        }
        if (versionName.length() <= 0) {
            return "";
        }
        return versionName;
    }

    public static int getnumber(EditText txt, int def) {
        if (txt != null) {
            return ParseInt(txt.getText().toString());
        }
        return def;
    }

    public static int getnumber(EditText txt, int def, int radix) {
        if (txt != null) {
            return ParseInt(txt.getText().toString(), radix);
        }
        return def;
    }

    private String GetImeiId(Context context) {
        String Imei = ((TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE)).getDeviceId();
        return Imei;
    }

    public static Bitmap getLoacalBitmap(File file) {
        try {
            FileInputStream fis = new FileInputStream(file);
            return BitmapFactory.decodeStream(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        } catch (Exception e1) {
            e1.printStackTrace();
            return null;
        }
    }

    public static long ParseLong(String str_sid) {
        try {
            return Long.parseLong(str_sid);
        } catch (Exception e) {
            return 0L;
        }
    }

    public static double ParseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0d;
        }
    }

    public static void copyFile(String oldPath, String newPath) throws IOException {
        int bytesum = 0;
        try {
            File oldfile = new File(oldPath);
            if (oldfile.exists()) {
                InputStream inStream = new FileInputStream(oldPath);
                FileOutputStream fs = new FileOutputStream(newPath);
                byte[] buffer = new byte[R2.dimen.mtrl_bottomappbar_fab_cradle_rounded_corner_radius];
                while (true) {
                    int byteread = inStream.read(buffer);
                    if (byteread != -1) {
                        bytesum += byteread;
                        fs.write(buffer, 0, byteread);
                    } else {
                        inStream.close();
                        return;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void DeleteFile(String f1) {
        try {
            File file = new File(f1);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e1) {
            e1.printStackTrace();
        }
    }

    public static boolean isNetworkAvailable(Context context) {
        NetworkInfo[] info;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService("connectivity");
        if (cm != null && (info = cm.getAllNetworkInfo()) != null) {
            for (NetworkInfo networkInfo : info) {
                if (networkInfo.getState() == NetworkInfo.State.CONNECTED) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public static void println(String str) {
        if (str != null) {
            System.out.println(str);
        } else {
            System.out.println("NULL");
        }
    }

    public static <T> ArrayList<T> jsonToArrayList(String str, Class<T> cls) {
        ArrayList arrayList = (ArrayList) new Gson().fromJson(str, new TypeToken<ArrayList<JsonObject>>() { // from class: en.openvem.standardv2.cls.clsToolBox.1
        }.getType());
        Document.ChildEventingList childEventingList = (ArrayList<T>) new ArrayList();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            childEventingList.add(new Gson().fromJson((JsonElement) it.next(), (Class) cls));
        }
        return childEventingList;
    }

    public static ArrayList<String> ReadStringFromFile(String url) throws IOException {
        if (!new File(url).exists()) {
            return null;
        }
        ArrayList<String> lst = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream(url);
            InputStreamReader isp = new InputStreamReader(fis, "GBK");
            BufferedReader br = new BufferedReader(isp);
            while (true) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                lst.add(line);
            }
            br.close();
            isp.close();
            fis.close();
        } catch (FileNotFoundException e1) {
            e1.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e2) {
            e2.printStackTrace();
        }
        return lst;
    }

    public static void SaveStringToFile(String str, String url, boolean append) throws IOException {
        try {
            FileOutputStream fos = new FileOutputStream(url, append);
            fos.write(str.getBytes("GBK"));
            fos.close();
        } catch (FileNotFoundException e1) {
            e1.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e2) {
            e2.printStackTrace();
        }
    }
}
