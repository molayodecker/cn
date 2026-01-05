package en.openvem.standardv2.config;

import android.os.RemoteException;
import android.util.Log;
import com.tencent.wxpayface.IWxPayfaceCallback;
import com.tencent.wxpayface.WxPayFace;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes3.dex */
public class WxPayUtil {
    public static final String PARAMS_APPID = "appid";
    public static final String PARAMS_AUTHINFO = "authinfo";
    public static final String PARAMS_BANNER_STATE = "banner_state";
    public static final String PARAMS_FACE_AUTHTYPE = "face_authtype";
    public static final String PARAMS_MCH_ID = "mch_id";
    public static final String PARAMS_MCH_NAME = "mch_name";
    public static final String PARAMS_OUT_TRADE_NO = "out_trade_no";
    public static final String PARAMS_REPORT_ITEM = "item";
    public static final String PARAMS_REPORT_ITEMVALUE = "item_value";
    public static final String PARAMS_REPORT_MCH_ID = "mch_id";
    public static final String PARAMS_REPORT_OUT_TRADE_NO = "out_trade_no";
    public static final String PARAMS_REPORT_SUT_MCH_ID = "sub_mch_id";
    public static final String PARAMS_STORE_ID = "store_id";
    public static final String PARAMS_SUB_APPID = "sub_appid";
    public static final String PARAMS_SUB_MCH_ID = "sub_mch_id";
    public static final String PARAMS_TELEPHONE = "telephone";
    public static final String PARAMS_TOTAL_FEE = "total_fee";
    public static final String RETURN_CODE = "return_code";
    public static final String RETURN_MSG = "return_msg";
    public static final String RETURN_SUCCESS = "SUCCESS";

    public static void reportOrder(String mch_id, String sub_mch_id, String out_trade_no) {
        Map<String, String> m1 = new HashMap<>();
        m1.put("mch_id", mch_id);
        m1.put("sub_mch_id", sub_mch_id);
        m1.put("out_trade_no", out_trade_no);
        Log.e("reportOrder", m1.toString());
        WxPayFace.getInstance().reportOrder(m1, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.config.WxPayUtil.1
            @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
            public void response(Map info) throws RemoteException {
                if (WxPayUtil.isSuccessInfo(info)) {
                    Log.e("reportOrder", "reportOrder---调用成功");
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isSuccessInfo(Map info) {
        if (info == null) {
            new RuntimeException("调用返回为空").printStackTrace();
            return false;
        }
        String code = (String) info.get("return_code");
        String msg = (String) info.get("return_msg");
        Log.d("reportOrder", "response | getWxpayfaceRawdata " + code + " | " + msg);
        if (code == null || !code.equals("SUCCESS")) {
            new RuntimeException("调用返回非成功信息: " + msg).printStackTrace();
            return false;
        }
        Log.d("reportOrder", "调用返回成功");
        return true;
    }
}
