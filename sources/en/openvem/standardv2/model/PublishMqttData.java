package en.openvem.standardv2.model;

import android.content.Context;
import androidx.core.app.NotificationCompat;
import com.qiniu.android.common.Constants;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.service.MQTTMessage;
import en.openvem.standardv2.utils.UUIDS;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.apache.commons.codec.digest.MessageDigestAlgorithms;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class PublishMqttData {
    private static final String[] hexDigits = {ConfigUtil.WX_FACE_YONG_UNKNOW, ConfigUtil.WX_FACE_YONG, ConfigUtil.WX_FACE_YONG_NOT, "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
    private String card_no;
    private String error_code;
    private String error_desc;
    private String method;
    private String status;

    public String getCard_no() {
        return this.card_no;
    }

    public void setCard_no(String card_no) {
        this.card_no = card_no;
    }

    public String getMethod() {
        return this.method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getError_code() {
        return this.error_code;
    }

    public void setError_code(String error_code) {
        this.error_code = error_code;
    }

    public String getError_desc() {
        return this.error_desc;
    }

    public void setError_desc(String error_desc) {
        this.error_desc = error_desc;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public static String createCardUpload(Context context, String card_no) throws JSONException {
        JSONObject jsonObject = new JSONObject();
        try {
            int time = (int) (System.currentTimeMillis() / 1000);
            Object msgid = UUIDS.getMsgId();
            jsonObject.put("msgid", msgid);
            try {
                DataSql dataSql = new DataSql(context);
                List<InstallModel> installDataSqldata = dataSql.get_Install_Data();
                dataSql.Close();
                ConfigUtil.api_machine_no = installDataSqldata.get(0).getMachine_no();
            } catch (Exception e) {
                e.printStackTrace();
            }
            jsonObject.put("client_id", ConfigUtil.api_machine_no);
            jsonObject.put("method", MQTTMessage.DEVICE_CARD_UPLOAD);
            jsonObject.put("timestamp", time + "");
            jsonObject.put("card_no", card_no);
            SortedMap<Object, Object> parameters = new TreeMap<>();
            parameters.put("msgid", msgid);
            parameters.put("client_id", ConfigUtil.api_machine_no);
            parameters.put("method", MQTTMessage.DEVICE_CARD_UPLOAD);
            parameters.put("timestamp", time + "");
            parameters.put("card_no", card_no);
            String sn_key = "RyV" + ConfigUtil.api_machine_no + "2019A";
            String sign = createWxPaySign(sn_key, parameters);
            jsonObject.put("sign", sign);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return jsonObject.toString();
    }

    public static String createRssiUpload(Context context, String rssi) throws JSONException {
        JSONObject jsonObject = new JSONObject();
        try {
            int time = (int) (System.currentTimeMillis() / 1000);
            Object msgid = UUIDS.getMsgId();
            jsonObject.put("msgid", msgid);
            try {
                DataSql dataSql = new DataSql(context);
                List<InstallModel> installDataSqldata = dataSql.get_Install_Data();
                dataSql.Close();
                ConfigUtil.api_machine_no = installDataSqldata.get(0).getMachine_no();
            } catch (Exception e) {
                e.printStackTrace();
            }
            jsonObject.put("client_id", ConfigUtil.api_machine_no);
            jsonObject.put("method", MQTTMessage.DEVICE_RSSI_UPLOAD);
            jsonObject.put("timestamp", time + "");
            jsonObject.put("rssi", rssi);
            SortedMap<Object, Object> parameters = new TreeMap<>();
            parameters.put("msgid", msgid);
            parameters.put("client_id", ConfigUtil.api_machine_no);
            parameters.put("method", MQTTMessage.DEVICE_RSSI_UPLOAD);
            parameters.put("timestamp", time + "");
            parameters.put("rssi", rssi);
            String sn_key = "RyV" + ConfigUtil.api_machine_no + "2019A";
            String sign = createWxPaySign(sn_key, parameters);
            jsonObject.put("sign", sign);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return jsonObject.toString();
    }

    public static String createReplenishmentResult(Context context, String status, String error_code, String error_desc) throws JSONException {
        int time;
        Object msgid;
        Object obj;
        JSONObject jsonObject = new JSONObject();
        try {
            time = (int) (System.currentTimeMillis() / 1000);
            msgid = UUIDS.getMsgId();
            jsonObject.put("msgid", msgid);
            try {
                obj = "msgid";
            } catch (Exception e) {
                e = e;
                obj = "msgid";
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        try {
            DataSql dataSql = new DataSql(context);
            List<InstallModel> installDataSqldata = dataSql.get_Install_Data();
            dataSql.Close();
            ConfigUtil.api_machine_no = installDataSqldata.get(0).getMachine_no();
        } catch (Exception e3) {
            e = e3;
            e.printStackTrace();
            jsonObject.put("client_id", ConfigUtil.api_machine_no);
            jsonObject.put("method", MQTTMessage.DEVICE_TESTING_RESULT);
            jsonObject.put("timestamp", time + "");
            jsonObject.put("status", status);
            jsonObject.put("error_code", error_code);
            jsonObject.put("error_desc", error_desc);
            SortedMap<Object, Object> parameters = new TreeMap<>();
            parameters.put(obj, msgid);
            parameters.put("client_id", ConfigUtil.api_machine_no);
            parameters.put("method", MQTTMessage.DEVICE_TESTING_RESULT);
            parameters.put("timestamp", time + "");
            parameters.put("status", status);
            parameters.put("error_code", error_code);
            parameters.put("error_desc", error_desc);
            String sn_key = "RyV" + ConfigUtil.api_machine_no + "2019A";
            String sign = createWxPaySign(sn_key, parameters);
            jsonObject.put("sign", sign);
            return jsonObject.toString();
        }
        jsonObject.put("client_id", ConfigUtil.api_machine_no);
        jsonObject.put("method", MQTTMessage.DEVICE_TESTING_RESULT);
        jsonObject.put("timestamp", time + "");
        jsonObject.put("status", status);
        jsonObject.put("error_code", error_code);
        jsonObject.put("error_desc", error_desc);
        SortedMap<Object, Object> parameters2 = new TreeMap<>();
        parameters2.put(obj, msgid);
        parameters2.put("client_id", ConfigUtil.api_machine_no);
        parameters2.put("method", MQTTMessage.DEVICE_TESTING_RESULT);
        parameters2.put("timestamp", time + "");
        parameters2.put("status", status);
        parameters2.put("error_code", error_code);
        parameters2.put("error_desc", error_desc);
        String sn_key2 = "RyV" + ConfigUtil.api_machine_no + "2019A";
        String sign2 = createWxPaySign(sn_key2, parameters2);
        jsonObject.put("sign", sign2);
        return jsonObject.toString();
    }

    public static String createAppUpload(Context context, String number, String before_version, String after_version, String state, String progress, String error) throws JSONException {
        JSONObject jsonObject;
        int time;
        Object msgid;
        String str;
        JSONObject jsonObject2 = new JSONObject();
        try {
            try {
                time = (int) (System.currentTimeMillis() / 1000);
                msgid = UUIDS.getMsgId();
                try {
                    str = NotificationCompat.CATEGORY_PROGRESS;
                } catch (Exception e) {
                    e = e;
                    str = NotificationCompat.CATEGORY_PROGRESS;
                }
            } catch (Exception e2) {
                e = e2;
                jsonObject = jsonObject2;
                e.printStackTrace();
                return jsonObject.toString();
            }
            try {
                DataSql dataSql = new DataSql(context);
                List<InstallModel> installDataSqldata = dataSql.get_Install_Data();
                dataSql.Close();
                ConfigUtil.api_machine_no = installDataSqldata.get(0).getMachine_no();
            } catch (Exception e3) {
                e = e3;
                e.printStackTrace();
                jsonObject = jsonObject2;
                jsonObject.put("msgid", msgid);
                jsonObject.put("client_id", ConfigUtil.api_machine_no);
                jsonObject.put("method", MQTTMessage.APP_UPGRADE_RESULT);
                jsonObject.put("timestamp", time + "");
                jsonObject.put("number", number);
                jsonObject.put("before_version", before_version);
                jsonObject.put("after_version", after_version);
                jsonObject.put("state", state);
                String str2 = str;
                try {
                    jsonObject.put(str2, progress);
                    try {
                        jsonObject.put("error", error);
                        SortedMap<Object, Object> parameters = new TreeMap<>();
                        parameters.put("msgid", msgid);
                        parameters.put("client_id", ConfigUtil.api_machine_no);
                        parameters.put("method", MQTTMessage.DEVICE_CARD_UPLOAD);
                        parameters.put("timestamp", time + "");
                        parameters.put("number", number);
                        parameters.put("before_version", before_version);
                    } catch (Exception e4) {
                        e = e4;
                    }
                } catch (Exception e5) {
                    e = e5;
                    e.printStackTrace();
                    return jsonObject.toString();
                }
                try {
                    parameters.put("after_version", after_version);
                    try {
                        parameters.put("state", state);
                        parameters.put(str2, progress);
                        parameters.put("error", error);
                        String sn_key = "RyV" + ConfigUtil.api_machine_no + "2019A";
                        String sign = createWxPaySign(sn_key, parameters);
                        jsonObject.put("sign", sign);
                    } catch (Exception e6) {
                        e = e6;
                        e.printStackTrace();
                        return jsonObject.toString();
                    }
                } catch (Exception e7) {
                    e = e7;
                    e.printStackTrace();
                    return jsonObject.toString();
                }
                return jsonObject.toString();
            }
            jsonObject = jsonObject2;
            try {
                jsonObject.put("msgid", msgid);
                jsonObject.put("client_id", ConfigUtil.api_machine_no);
                jsonObject.put("method", MQTTMessage.APP_UPGRADE_RESULT);
                jsonObject.put("timestamp", time + "");
                jsonObject.put("number", number);
                jsonObject.put("before_version", before_version);
                jsonObject.put("after_version", after_version);
                try {
                    jsonObject.put("state", state);
                    String str22 = str;
                    jsonObject.put(str22, progress);
                    jsonObject.put("error", error);
                    SortedMap<Object, Object> parameters2 = new TreeMap<>();
                    parameters2.put("msgid", msgid);
                    parameters2.put("client_id", ConfigUtil.api_machine_no);
                    parameters2.put("method", MQTTMessage.DEVICE_CARD_UPLOAD);
                    parameters2.put("timestamp", time + "");
                    parameters2.put("number", number);
                    parameters2.put("before_version", before_version);
                    parameters2.put("after_version", after_version);
                    parameters2.put("state", state);
                    parameters2.put(str22, progress);
                    parameters2.put("error", error);
                    String sn_key2 = "RyV" + ConfigUtil.api_machine_no + "2019A";
                    String sign2 = createWxPaySign(sn_key2, parameters2);
                    jsonObject.put("sign", sign2);
                } catch (Exception e8) {
                    e = e8;
                }
            } catch (Exception e9) {
                e = e9;
            }
        } catch (Exception e10) {
            e = e10;
        }
        return jsonObject.toString();
    }

    public static String createWxPaySign(String signKey, SortedMap<Object, Object> parameters) {
        StringBuilder sb = new StringBuilder();
        Set es = parameters.keySet();
        for (Object set : es) {
            String k = set.toString();
            Object v = parameters.get(k);
            sb.append(k);
            sb.append("=");
            sb.append(v.toString());
            sb.append("&");
        }
        sb.append("key=");
        sb.append(signKey);
        System.out.println("待验签的数据:" + sb.toString());
        return str2MD5(sb.toString(), Constants.UTF_8).toUpperCase();
    }

    public static String str2MD5(String data, String encode) throws NoSuchAlgorithmException {
        String resultString = null;
        try {
            MessageDigest md = MessageDigest.getInstance(MessageDigestAlgorithms.MD5);
            if (encode == null || "".equals(encode)) {
                resultString = byteArrayToHexString(md.digest(data.getBytes()));
            } else {
                resultString = byteArrayToHexString(md.digest(data.getBytes(encode)));
            }
        } catch (Exception e) {
        }
        return resultString;
    }

    private static String byteArrayToHexString(byte[] b) {
        StringBuffer resultSb = new StringBuffer();
        for (byte b2 : b) {
            resultSb.append(byteToHexString(b2));
        }
        return resultSb.toString();
    }

    private static String byteToHexString(byte b) {
        int n = b;
        if (n < 0) {
            n += 256;
        }
        int d1 = n / 16;
        int d2 = n % 16;
        StringBuilder sb = new StringBuilder();
        String[] strArr = hexDigits;
        sb.append(strArr[d1]);
        sb.append(strArr[d2]);
        return sb.toString();
    }
}
