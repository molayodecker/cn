package en.openvem.standardv2.presenter;

import android.text.TextUtils;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.SmallVipRegistereView;
import en.openvem.standardv2.utils.DataUtil;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmallVipRegisterePresentCmpl {
    private String TAG = "SmallVipRegisterePresentCmpl";
    private SmallVipRegistereView smallVipRegistereView;

    public SmallVipRegisterePresentCmpl(SmallVipRegistereView smallVipRegistereView) {
        this.smallVipRegistereView = smallVipRegistereView;
    }

    public void sendMs(String mobile) throws JSONException {
        JSONObject boot = new JSONObject();
        try {
            boot.put("mobile", mobile);
            boot.put("id", 1);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.SEND_SMS, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallVipRegisterePresentCmpl.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    SmallVipRegisterePresentCmpl.this.smallVipRegistereView.showToast(msg);
                    Log.e(SmallVipRegisterePresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                SmallVipRegisterePresentCmpl.this.smallVipRegistereView.showToast("newwork timeout");
            }
        });
    }

    public void showVipScanDialog(String mobile, String sms_code) {
        if (!DataUtil.isMobileNO(mobile)) {
            this.smallVipRegistereView.showToast("Mobile phone number format error, please check the input mobile phone number");
        } else if (TextUtils.isEmpty(sms_code)) {
            this.smallVipRegistereView.showToast("The captcha cannot be empty");
        } else {
            this.smallVipRegistereView.showVipScanDialog(mobile, sms_code);
        }
    }

    public void register(String mobile, String sms_code, String card_no) throws JSONException {
        if (!DataUtil.isMobileNO(mobile)) {
            this.smallVipRegistereView.showToast("Mobile phone number format error, please check the input mobile phone number");
            return;
        }
        if (TextUtils.isEmpty(sms_code)) {
            this.smallVipRegistereView.showToast("The captcha cannot be empty");
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put("mobile", mobile);
            boot.put("sms_code", sms_code);
            boot.put("card_no", card_no);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.REGISTER, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallVipRegisterePresentCmpl.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallVipRegisterePresentCmpl.this.TAG, jsonObject.toString());
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                SmallVipRegisterePresentCmpl.this.smallVipRegistereView.showToast("network timeout");
            }
        });
    }
}
