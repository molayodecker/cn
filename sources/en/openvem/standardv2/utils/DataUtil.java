package en.openvem.standardv2.utils;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.SpannableStringBuilder;
import android.util.Base64;
import android.util.Log;
import android.view.WindowManager;
import android.widget.TextView;
import android_serialport_api.vendele_util.VendeleComUtil;
import com.facebook.common.util.UriUtil;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import java.io.File;
import java.io.FileFilter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.UByte;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes.dex */
public class DataUtil {
    static final String HEXES = "0123456789ABCDEF";
    private static String TAG = "DataUtil";
    public static int i;
    static Random random;

    static {
        Random random2 = new Random();
        random = random2;
        i = random2.nextInt(255);
    }

    public static int getScreenHeight(Context context) {
        WindowManager wm = (WindowManager) context.getSystemService("window");
        int height = wm.getDefaultDisplay().getHeight();
        return height;
    }

    public static String command(String command) {
        String hexlength;
        String reString = "FF00" + command;
        int length = ((reString.length() + ConfigUtil.endcode.length()) + 6) / 2;
        if (Integer.toHexString(length).length() == 1) {
            hexlength = ConfigUtil.WX_FACE_YONG_UNKNOW + Integer.toHexString(length);
        } else {
            hexlength = Integer.toHexString(length);
        }
        return getBufHexStr(getSendBuf(ConfigUtil.startcode + hexlength + "00" + command)) + ConfigUtil.endcode;
    }

    public static byte[] getSendBuf(String toSend) {
        byte[] bb = HexString2Buf(toSend);
        int ri = alex_crc16(bb, bb.length - 2);
        bb[bb.length - 2] = (byte) (ri & 255);
        bb[bb.length - 1] = (byte) ((65280 & ri) >> 8);
        return bb;
    }

    public static byte[] HexString2Buf(String src) {
        int len = src.length();
        byte[] ret = new byte[(len / 2) + 2];
        byte[] tmp = src.getBytes();
        for (int i2 = 0; i2 < len; i2 += 2) {
            ret[i2 / 2] = uniteBytes(tmp[i2], tmp[i2 + 1]);
        }
        return ret;
    }

    static int alex_crc16(byte[] buf, int len) {
        int crc = 65535;
        for (int i2 = 0; i2 < len; i2++) {
            int c = buf[i2] & UByte.MAX_VALUE;
            crc ^= c;
            for (int j = 0; j < 8; j++) {
                if ((crc & 1) != 0) {
                    crc = (crc >> 1) ^ 40961;
                } else {
                    crc >>= 1;
                }
            }
        }
        return crc;
    }

    private static byte uniteBytes(byte src0, byte src1) {
        byte _b0 = Byte.decode("0x" + new String(new byte[]{src0})).byteValue();
        byte _b1 = Byte.decode("0x" + new String(new byte[]{src1})).byteValue();
        byte ret = (byte) (((byte) (_b0 << 4)) ^ _b1);
        return ret;
    }

    public static String shipment_command(String cmd, String modle, String code) throws NumberFormatException {
        StringBuilder sb;
        String Yn_str;
        int code_int = Integer.parseInt(code);
        int Yn = 0;
        int Xn = 0;
        if (modle.equals(ConfigUtil.modleA)) {
            Xn = (code_int / 8) + 1;
            Yn = code_int % 8 == 0 ? 8 : code_int % 8;
        } else if (modle.equals(ConfigUtil.modleB)) {
            Xn = (code_int / 16) + 1;
            Yn = code_int % 16 == 0 ? 16 : code_int % 16;
        }
        if (Integer.toHexString(Xn).length() < 2) {
            sb = new StringBuilder();
            sb.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
            sb.append(Xn);
        } else {
            sb = new StringBuilder();
            sb.append(Xn);
            sb.append("");
        }
        String Xn_str = sb.toString();
        if (Integer.toHexString(Yn).length() < 2) {
            Yn_str = ConfigUtil.WX_FACE_YONG_UNKNOW + Yn;
        } else {
            Yn_str = Yn + "";
        }
        return command(cmd + modle + Yn_str + Xn_str + "0103");
    }

    public static String getBufHexStr(byte[] raw) {
        if (raw == null) {
            return null;
        }
        StringBuilder hex = new StringBuilder(raw.length * 2);
        for (byte b : raw) {
            hex.append(HEXES.charAt((b & 240) >> 4));
            hex.append(HEXES.charAt(b & 15));
        }
        return hex.toString();
    }

    public static String command(String command, int length, String text) throws NumberFormatException {
        String packno;
        String hexlength;
        if (Integer.toHexString(i).length() == 1) {
            packno = ConfigUtil.WX_FACE_YONG_UNKNOW + Integer.toHexString(i);
        } else {
            packno = Integer.toHexString(i);
        }
        if (Integer.toHexString(length).length() == 1) {
            hexlength = ConfigUtil.WX_FACE_YONG_UNKNOW + Integer.toHexString(length);
        } else {
            hexlength = Integer.toHexString(length);
        }
        String headxor = "fafb" + command + hexlength + packno + text;
        String xor = checkXor(headxor);
        String reString = headxor + xor;
        if (i == 255) {
            i = 0;
        }
        i++;
        Log.e(TAG, i + "");
        return reString;
    }

    public static String checkXor(String data) throws NumberFormatException {
        int checkData = 0;
        for (int i2 = 0; i2 < data.length(); i2 += 2) {
            int start = Integer.parseInt(data.substring(i2, i2 + 2), 16);
            checkData ^= start;
        }
        return integerToHexString(checkData);
    }

    public static String integerToHexString(int s) {
        String ss = Integer.toHexString(s);
        if (ss.length() % 2 != 0) {
            ss = ConfigUtil.WX_FACE_YONG_UNKNOW + ss;
        }
        return ss.toUpperCase();
    }

    public static String integerTo4HexString(int s) {
        String ss = integerToHexString(s);
        if (ss.length() == 1) {
            ss = "000" + ss;
        } else if (ss.length() == 2) {
            ss = "00" + ss;
        } else if (ss.length() == 3) {
            ss = ConfigUtil.WX_FACE_YONG_UNKNOW + ss;
        }
        return ss.toUpperCase();
    }

    public static String integerTo8HexString(int s) {
        String ss = integerToHexString(s);
        int l = ss.length();
        switch (l) {
            case 1:
                ss = "0000000" + ss;
                break;
            case 2:
                ss = "000000" + ss;
                break;
            case 3:
                ss = "00000" + ss;
                break;
            case 4:
                ss = "0000" + ss;
                break;
            case 5:
                ss = "000" + ss;
                break;
            case 6:
                ss = "00" + ss;
                break;
            case 7:
                ss = ConfigUtil.WX_FACE_YONG_UNKNOW + ss;
                break;
        }
        return ss.toUpperCase();
    }

    public static Bitmap getDiskBitmap(String pathString) {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH + pathString + ".png";
        try {
            File file = new File(path);
            if (!file.exists()) {
                return null;
            }
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            return bitmap;
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return null;
        }
    }

    public static void deleteDir(final String pPath) {
        File dir = new File(pPath);
        deleteDirWihtFile(dir);
    }

    private static void deleteDirWihtFile(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return;
        }
        for (File file : dir.listFiles()) {
            Log.e(TAG, "deleteDirWihtFile");
            if (file.isFile()) {
                file.delete();
            } else if (file.isDirectory()) {
                deleteDirWihtFile(file);
            }
        }
        dir.delete();
    }

    public static void recycleBitmap(Bitmap delBitmap) {
        if (delBitmap != null && !delBitmap.isRecycled()) {
            delBitmap.recycle();
            Log.e(TAG, "recycle()");
        }
    }

    public static void saveImage(Bitmap bmp, String fileName) throws IOException {
        String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
        File appDir = new File(sqlname);
        if (!appDir.exists()) {
            appDir.mkdir();
        }
        File file = new File(sqlname, fileName + ".png");
        try {
            FileOutputStream fos = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            Log.e("save", "success");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            Log.e("save", e.toString());
        } catch (IOException e2) {
            e2.printStackTrace();
            Log.e("save", e2.toString());
        }
    }

    public static String getBase64encodeData(String strBase64) {
        return Base64.encodeToString(strBase64.getBytes(), 0);
    }

    public static String getOrder(String pay_host, String order_no, String order_type) {
        ConfigUtil.order_satus = "alipay_wechat";
        return pay_host + "?order_no=" + order_no + "&pay_code=alipay_wechat&order_type=" + order_type;
    }

    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (byte b : src) {
            int v = b & UByte.MAX_VALUE;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    public static String bytesToHexString(byte[] src, int size) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || size <= 0) {
            return null;
        }
        for (int i2 = 0; i2 < size; i2++) {
            int v = src[i2] & UByte.MAX_VALUE;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString();
    }

    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        String hexString2 = hexString.toUpperCase();
        int length = hexString2.length() / 2;
        char[] hexChars = hexString2.toCharArray();
        byte[] d = new byte[length];
        for (int i2 = 0; i2 < length; i2++) {
            int pos = i2 * 2;
            d[i2] = (byte) ((charToByte(hexChars[pos]) << 4) | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    private static byte charToByte(char c) {
        return (byte) HEXES.indexOf(c);
    }

    public static long parseString16ToLong(String str16) {
        if (str16 == null) {
            throw new NumberFormatException("null");
        }
        String str162 = str16.toLowerCase();
        String str163 = str162.startsWith("0x") ? str162.substring(2) : str162;
        if (str163.length() > 16) {
            throw new NumberFormatException("For input string '" + str163 + "' is to long");
        }
        return parseMd5L16ToLong(str163);
    }

    private static long parseMd5L16ToLong(String md5L16) {
        if (md5L16 == null) {
            throw new NumberFormatException("null");
        }
        String md5L162 = md5L16.toLowerCase();
        byte[] bA = md5L162.getBytes();
        long re = 0;
        for (byte b : bA) {
            long re2 = re << 4;
            byte b2 = (byte) (b - 48);
            if (b2 > 9) {
                b2 = (byte) (b2 - 39);
            }
            if (b2 > 15 || b2 < 0) {
                throw new NumberFormatException("For input string '" + md5L162);
            }
            re = re2 + b2;
        }
        return re;
    }

    public static String hex2String(String hex) throws Exception {
        String r = bytes2String(hexString2Bytes(hex));
        return r;
    }

    public static String bytes2String(byte[] b) throws Exception {
        String r = new String(b, "UTF-8");
        return r;
    }

    public static byte[] hexString2Bytes(String hex) {
        if (hex == null || hex.equals("") || hex.length() % 2 != 0) {
            return null;
        }
        String hex2 = hex.toUpperCase();
        int len = hex2.length() / 2;
        byte[] b = new byte[len];
        char[] hc = hex2.toCharArray();
        for (int i2 = 0; i2 < len; i2++) {
            int p = i2 * 2;
            b[i2] = (byte) ((charToByte(hc[p]) << 4) | charToByte(hc[p + 1]));
        }
        return b;
    }

    public static String intTo4ByteHex(String code) throws NumberFormatException {
        int data = Integer.parseInt(code);
        String shopCodeHex = Integer.toHexString(data);
        if (shopCodeHex.length() == 1) {
            return "000" + shopCodeHex;
        }
        if (shopCodeHex.length() == 2) {
            return "00" + shopCodeHex;
        }
        if (shopCodeHex.length() == 3) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + shopCodeHex;
        }
        return shopCodeHex;
    }

    public static String intTo3String(int code) {
        if (code < 10) {
            return "00" + code;
        }
        if (code >= 10 && code < 100) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + code;
        }
        return code + "";
    }

    public static String intTo2Byte(int data) {
        StringBuilder sb;
        if (data < 10) {
            sb = new StringBuilder();
            sb.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
            sb.append(data);
        } else {
            sb = new StringBuilder();
            sb.append(data);
            sb.append("");
        }
        return sb.toString();
    }

    public static String strTo2Byte(String data) {
        StringBuilder sb;
        if (data.length() < 2) {
            sb = new StringBuilder();
            sb.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
            sb.append(data);
        } else {
            sb = new StringBuilder();
            sb.append(data);
            sb.append("");
        }
        return sb.toString();
    }

    public static String intTo2ByteHex(int data) {
        String shopCodeHex = Integer.toHexString(data);
        if (shopCodeHex.length() == 1) {
            return ConfigUtil.WX_FACE_YONG_UNKNOW + shopCodeHex;
        }
        return shopCodeHex;
    }

    public static String hexString2binaryString(String hexString) {
        if (hexString == null || hexString.length() % 2 != 0) {
            return null;
        }
        String bString = "";
        for (int i2 = 0; i2 < hexString.length(); i2++) {
            String tmp = "0000" + Integer.toBinaryString(Integer.parseInt(hexString.substring(i2, i2 + 1), 16));
            bString = bString + tmp.substring(tmp.length() - 4);
        }
        return bString;
    }

    public static int toNum(String str) throws NumberFormatException {
        int sum = 0;
        for (int i2 = 0; i2 < str.length(); i2++) {
            int it = Integer.parseInt(String.valueOf(str.charAt(i2)));
            sum += ((int) Math.pow(2.0d, (str.length() - 1) - i2)) * it;
        }
        return sum;
    }

    public static String XM2018004A_Command_Charge() throws NumberFormatException {
        String endCheckOr = checkXor("1234");
        return "f626021234" + endCheckOr;
    }

    public static double PowX(double x, int m) {
        if (m == 0) {
            return 1.0d;
        }
        if (m == 1) {
            return x;
        }
        if (m == 2) {
            return x * x;
        }
        int n = m >> 1;
        double x1 = PowX(x, n);
        if ((n << 1) == m) {
            return x1 * x1;
        }
        return x1 * x1 * x;
    }

    public static String XM2018004A_command(String code, boolean status) throws NumberFormatException {
        StringBuilder sb;
        String str;
        int length = code.length();
        String hexString = ConfigUtil.WX_FACE_YONG_UNKNOW;
        String data_high = length >= 3 ? Integer.toHexString(Integer.parseInt(code.substring(0, 1))) : ConfigUtil.WX_FACE_YONG_UNKNOW;
        if (code.length() >= 3) {
            hexString = Integer.toHexString(Integer.parseInt(code.substring(1, 3)));
        }
        String data_low = hexString;
        String data_column = data_high + data_low;
        Log.i(TAG, data_column);
        if (status) {
            sb = new StringBuilder();
            sb.append(data_column);
            str = VendeleComUtil.CMD_POLL;
        } else {
            sb = new StringBuilder();
            sb.append(data_column);
            str = "00";
        }
        sb.append(str);
        String data = sb.toString();
        String endCheckOr = checkXor(data);
        String command = "f6b702" + data + endCheckOr;
        return command;
    }

    public static void updateCode(Context context1, int boxId, String code, int code_status) {
        ContentValues values = new ContentValues();
        values.put("status", Integer.valueOf(code_status));
        SQLiteDatabase db = context1.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "code=? and box_id=?", new String[]{code, boxId + ""});
        db.close();
        if (status != 0) {
            Log.e(TAG, "updateCode success");
        } else {
            Log.e(TAG, "updateCode failed");
        }
    }

    public static String getTotalPrice(List<GoodsDataModel> data) throws NumberFormatException {
        double totalprice = 0.0d;
        if (data == null) {
            return "";
        }
        for (int i2 = 0; i2 < data.size(); i2++) {
            try {
                String price_CNY = data.get(i2).getSell_price();
                int num = data.get(i2).getGoods_num();
                double d = Double.parseDouble(price_CNY);
                double d2 = num;
                Double.isNaN(d2);
                Double cny = Double.valueOf(d * d2);
                totalprice += cny.doubleValue();
            } catch (Exception e) {
                e.printStackTrace();
                return "";
            }
        }
        Log.e("setTotalPrice", "totalprice:" + totalprice);
        DecimalFormat df = new DecimalFormat("0.00");
        String CNY = df.format(totalprice).replaceAll(",", ".");
        if (totalprice > 500.0d) {
            CNY = ((int) totalprice) + "";
        }
        Log.e("setTotalPrice", CNY);
        return CNY;
    }

    public static String getTotalSelectPrice(List<GoodsDataModel> data) throws NumberFormatException {
        double totalprice = 0.0d;
        if (data == null) {
            return "";
        }
        for (int i2 = 0; i2 < data.size(); i2++) {
            try {
                int select = data.get(i2).getSelect();
                if (select == 1) {
                    String price_CNY = data.get(i2).getSell_price();
                    int num = data.get(i2).getGoods_num();
                    double d = Double.parseDouble(price_CNY);
                    double d2 = num;
                    Double.isNaN(d2);
                    Double cny = Double.valueOf(d * d2);
                    totalprice += cny.doubleValue();
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "";
            }
        }
        Log.e("setTotalPrice", "totalprice:" + totalprice);
        DecimalFormat df = new DecimalFormat("0.00");
        String CNY = df.format(totalprice).replaceAll(",", ".");
        Log.e("setTotalPrice", CNY);
        return CNY;
    }

    public static String getTotalPrice(Context context, List<GoodsDataModel> data) throws NumberFormatException {
        double totalprice = 0.0d;
        if (data == null) {
            return "";
        }
        for (int i2 = 0; i2 < data.size(); i2++) {
            try {
                String price_CNY = data.get(i2).getSell_price();
                int num = data.get(i2).getGoods_num();
                double d = Double.parseDouble(price_CNY);
                double d2 = num;
                Double.isNaN(d2);
                Double cny = Double.valueOf(d * d2);
                totalprice += cny.doubleValue();
            } catch (Exception e) {
                e.printStackTrace();
                return "";
            }
        }
        DecimalFormat df = new DecimalFormat("0.00");
        try {
            DataSql dataSql = new DataSql(context);
            String member_discount = dataSql.getConfigValue(ConfigUtil.MEMBER_DISCOUNT, "100");
            dataSql.Close();
            double d3 = Integer.parseInt(member_discount);
            Double.isNaN(d3);
            totalprice *= d3 * 0.01d;
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        Log.e("setTotalPrice", "totalprice:" + totalprice);
        String CNY = df.format(totalprice).replaceAll(",", ".");
        if (totalprice > 500.0d) {
            CNY = ((int) totalprice) + "";
        }
        Log.e("setTotalPrice", CNY);
        return CNY;
    }

    public static int getTotalNum(List<GoodsDataModel> data) {
        int totalnum = 0;
        if (data != null) {
            for (int i2 = 0; i2 < data.size(); i2++) {
                int num = data.get(i2).getGoods_num();
                int select = data.get(i2).getSelect();
                if (select == 1) {
                    totalnum += num;
                }
            }
        }
        return totalnum;
    }

    public static int getTotalAllNum(List<GoodsDataModel> data) {
        int totalnum = 0;
        if (data != null) {
            for (int i2 = 0; i2 < data.size(); i2++) {
                int num = data.get(i2).getGoods_num();
                totalnum += num;
            }
        }
        return totalnum;
    }

    public static String getTotalPrice(String price, int total_num) throws NumberFormatException {
        double totalprice = 0.0d;
        for (int i2 = 0; i2 < total_num; i2++) {
            double d = Double.parseDouble(price);
            double d2 = total_num;
            Double.isNaN(d2);
            totalprice = d * d2;
        }
        Log.e("getTotalPrice", "totalprice:" + totalprice);
        DecimalFormat df = new DecimalFormat("0.00");
        String CNY = df.format(totalprice).replaceAll(",", ".");
        if (totalprice > 500.0d) {
            CNY = ((int) totalprice) + "";
        }
        Log.e("getTotalPrice", CNY);
        return CNY;
    }

    public static boolean isMobileNO(String mobiles) {
        Pattern p = Pattern.compile("^(13[0-9]|14[57]|15[0-35-9]|17[6-8]|18[0-9])[0-9]{8}$");
        Matcher m = p.matcher(mobiles);
        return m.matches();
    }

    public static void setTextView(TextView view, SpannableStringBuilder msg) {
        if (view != null) {
            view.setText(msg);
        }
    }

    public static void setTextView(TextView view, String msg) {
        if (view != null) {
            view.setText(msg);
        }
    }

    public static List<GSYVideoModel> getGSYVideoFile(final List<GSYVideoModel> list, File file) {
        file.listFiles(new FileFilter() { // from class: en.openvem.standardv2.utils.DataUtil.1
            @Override // java.io.FileFilter
            public boolean accept(File file2) {
                String name = file2.getName();
                int i2 = name.indexOf(46);
                if (i2 != -1) {
                    String name2 = name.substring(i2);
                    if (name2.equalsIgnoreCase(".mp4") || name2.equalsIgnoreCase(".3gp") || name2.equalsIgnoreCase(".wmv") || name2.equalsIgnoreCase(".ts") || name2.equalsIgnoreCase(".rmvb") || name2.equalsIgnoreCase(".mov") || name2.equalsIgnoreCase(".m4v") || name2.equalsIgnoreCase(".avi") || name2.equalsIgnoreCase(".m3u8") || name2.equalsIgnoreCase(".3gpp") || name2.equalsIgnoreCase(".3gpp2") || name2.equalsIgnoreCase(".mkv") || name2.equalsIgnoreCase(".flv") || name2.equalsIgnoreCase(".divx") || name2.equalsIgnoreCase(".f4v") || name2.equalsIgnoreCase(".rm") || name2.equalsIgnoreCase(".asf") || name2.equalsIgnoreCase(".ram") || name2.equalsIgnoreCase(".mpg") || name2.equalsIgnoreCase(".v8") || name2.equalsIgnoreCase(".swf") || name2.equalsIgnoreCase(".m2v") || name2.equalsIgnoreCase(".asx") || name2.equalsIgnoreCase(".ra") || name2.equalsIgnoreCase(".ndivx") || name2.equalsIgnoreCase(".xvid")) {
                        file2.getUsableSpace();
                        Log.e("CJT", "ScannerAnsyTask---视频名称--name--" + file2.getName());
                        list.add(new GSYVideoModel(Environment.getExternalStorageDirectory().getPath() + ConfigUtil.MOVE + file2.getName(), ""));
                        return true;
                    }
                    return false;
                }
                if (file2.isDirectory()) {
                    DataUtil.getGSYVideoFile(list, file2);
                    return false;
                }
                return false;
            }
        });
        return list;
    }

    public static String getBase64Data(String strBase64) {
        return new String(Base64.decode(strBase64.getBytes(), 0));
    }

    public static String getEncode64Data(byte[] strBase64) {
        return Base64.encodeToString(strBase64, 0);
    }

    public static void saveSql(Context context, ContentValues values, int box_id, String code) {
        SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        String[] selectionArgs = {code, box_id + ""};
        Cursor cur = db.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=? and box_id=?", selectionArgs, null, null, null, null);
        if (cur == null || cur.getCount() != 0) {
            db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "code = ? and box_id=?", new String[]{code, box_id + ""});
        } else {
            db.insert(DataSQLiteHelper.TB_NAME_GOODSDATA, null, values);
        }
        db.close();
    }

    public static void updateStock(Context context1, int boxId, String code, int code_stock) {
        ContentValues values = new ContentValues();
        values.put(GoodsData.STOCK, Integer.valueOf(code_stock));
        SQLiteDatabase db = context1.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "code=? and box_id=?", new String[]{code, boxId + ""});
        db.close();
        if (status != 0) {
            Log.e(TAG, "updateCode success");
        } else {
            Log.e(TAG, "updateCode failed");
        }
    }

    public static void updateStock(Context context1, int yn, int code_stock) {
        ContentValues values = new ContentValues();
        values.put(GoodsData.STOCK, Integer.valueOf(code_stock));
        SQLiteDatabase db = context1.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        try {
            int status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "yn=?", new String[]{yn + ""});
            if (status != 0) {
                Log.e(TAG, "updateCode success");
            } else {
                Log.e(TAG, "updateCode failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        db.close();
    }

    public static String getFileName(String pathandname) {
        int start = pathandname.lastIndexOf(MqttTopic.TOPIC_LEVEL_SEPARATOR);
        if (start != -1) {
            return pathandname.substring(start + 1, pathandname.length());
        }
        return null;
    }

    public static String getPath(final Context context, final Uri uri) {
        boolean isKitKat = Build.VERSION.SDK_INT >= 19;
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            if (isExternalStorageDocument(uri)) {
                String docId = DocumentsContract.getDocumentId(uri);
                String[] split = docId.split(":");
                if ("primary".equalsIgnoreCase(split[0])) {
                    return Environment.getExternalStorageDirectory() + MqttTopic.TOPIC_LEVEL_SEPARATOR + split[1];
                }
            } else {
                if (isDownloadsDocument(uri)) {
                    String id = DocumentsContract.getDocumentId(uri);
                    Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.valueOf(id).longValue());
                    return getDataColumn(context, contentUri, null, null);
                }
                if (isMediaDocument(uri)) {
                    String docId2 = DocumentsContract.getDocumentId(uri);
                    String[] split2 = docId2.split(":");
                    String type = split2[0];
                    Uri contentUri2 = null;
                    if ("image".equals(type)) {
                        contentUri2 = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    } else if ("video".equals(type)) {
                        contentUri2 = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    } else if ("audio".equals(type)) {
                        contentUri2 = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    }
                    String[] selectionArgs = {split2[1]};
                    return getDataColumn(context, contentUri2, "_id=?", selectionArgs);
                }
            }
        } else {
            if (UriUtil.LOCAL_CONTENT_SCHEME.equalsIgnoreCase(uri.getScheme())) {
                return getDataColumn(context, uri, null, null);
            }
            if (UriUtil.LOCAL_FILE_SCHEME.equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
        }
        return null;
    }

    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        String[] projection = {"_data"};
        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                int column_index = cursor.getColumnIndexOrThrow("_data");
                return cursor.getString(column_index);
            }
            if (cursor != null) {
                cursor.close();
                return null;
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public static int compareVersion(String version1, String version2) {
        if (version1.equals(version2)) {
            return 0;
        }
        String[] version1Array = version1.split("\\.");
        String[] version2Array = version2.split("\\.");
        Log.d(TAG, "version1Array==" + version1Array.length);
        Log.d(TAG, "version2Array==" + version2Array.length);
        int index = 0;
        int minLen = Math.min(version1Array.length, version2Array.length);
        int diff = 0;
        Log.d(TAG, "verTag2=2222=" + version1Array[0]);
        while (index < minLen) {
            int i2 = Integer.parseInt(version1Array[index]) - Integer.parseInt(version2Array[index]);
            diff = i2;
            if (i2 != 0) {
                break;
            }
            index++;
        }
        if (diff != 0) {
            return diff > 0 ? 1 : -1;
        }
        for (int i3 = index; i3 < version1Array.length; i3++) {
            if (Integer.parseInt(version1Array[i3]) > 0) {
                return 1;
            }
        }
        for (int i4 = index; i4 < version2Array.length; i4++) {
            if (Integer.parseInt(version2Array[i4]) > 0) {
                return -1;
            }
        }
        return 0;
    }

    public static int updateCodeOnKey(Context context1, String oldstatus, int code_status) {
        ContentValues values = new ContentValues();
        values.put("status", Integer.valueOf(code_status));
        SQLiteDatabase db = context1.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "status=?", new String[]{oldstatus});
        db.close();
        if (status != 0) {
            Log.e(TAG, "updateCode success");
        } else {
            Log.e(TAG, "updateCode failed");
        }
        return status;
    }

    public static int getCodeStatus(Context context, String code) {
        String[] selectionArgs = {code};
        int status = 0;
        try {
            SQLiteDatabase db = context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
            Cursor cur = db.query(DataSQLiteHelper.TB_NAME_GOODSDATA, null, "code=?", selectionArgs, null, null, null, null);
            if (cur != null) {
                while (cur.moveToNext()) {
                    status = cur.getInt(cur.getColumnIndex("status"));
                }
            }
            cur.close();
            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    public static double DoubleAccurateRounding(double Cash) {
        BigDecimal bd = new BigDecimal(String.valueOf(Cash));
        return bd.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static Bitmap base64ToBitmap(String base64String) {
        try {
            if (base64String.startsWith("data:image/png;base64,")) {
                base64String = base64String.replace("data:image/png;base64,", "");
            }
            byte[] decodedBytes = Base64.decode(base64String, 0);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void Log(String TAG2, boolean log_error, String msg, boolean isLogToFile) {
        if (log_error) {
            Log.i(TAG2, msg);
        } else {
            Log.e(TAG2, msg);
        }
        if (isLogToFile) {
            LogToFile.d(LogToFile.LOG_COM, msg, "M810");
        }
    }
}
