package en.openvem.standardv2.module.dialog.presenter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.dialog.view.YedPayInterface;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoMainActivity;
import en.openvem.standardv2.okhttp.YedPayOkHttpManager;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.eclipse.paho.client.mqttv3.MqttTopic;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class YedPayPresenter {
    private String YdePay_IP;
    private Timer cancelTimer;
    private Context context;
    private Timer timer;
    private YedPayInterface yedPayInterface;
    private String TAG = getClass().getSimpleName();
    private boolean isGetDetail = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    public YedPayPresenter(Context context, YedPayInterface yedPayInterface) {
        this.YdePay_IP = "";
        this.yedPayInterface = yedPayInterface;
        this.context = context;
        DataSql dataSql = new DataSql(context);
        this.YdePay_IP = "http://" + dataSql.getConfigValue(ConfigUtil.SQL_IYEDPAY_IP, "null");
        dataSql.Close();
    }

    public void getYedPayHeath(final double amount, final int code) throws IOException {
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).waimaoHome.yedPayId = "";
        }
        String yedpay_heath_select_ = Language.getProperties_new("yedpay_heath_select_" + ConfigUtil.select_Language);
        showMsg(yedpay_heath_select_);
        YedPayOkHttpManager.getInstance().getYedPay(this.YdePay_IP + UrlConfig.YEDPAY_URL_HEALTH_CHECK, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.1
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(YedPayPresenter.this.TAG, "getYedPayHeath:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "getYedPayHeath:" + jsonObject.toString(), "uri");
                    boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        String gateway_code = "";
                        switch (code) {
                            case 0:
                                gateway_code = "7_1";
                                break;
                            case 1:
                                gateway_code = "7_2";
                                break;
                            case 2:
                                gateway_code = "alipay";
                                break;
                            case 3:
                                gateway_code = "wechatpay";
                                break;
                            case 4:
                                gateway_code = "octopus";
                                break;
                            case 5:
                                gateway_code = "unionpay";
                                break;
                            case 6:
                                gateway_code = "unionqrpay";
                                break;
                        }
                        YedPayPresenter.this.postYedPayTransactions(amount, gateway_code);
                    } else {
                        String message = jsonObject.getJSONObject("error").getString("message");
                        YedPayPresenter.this.showMsg(message);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postYedPayTransactions(final double amount, final String gateway_code) throws JSONException, IOException {
        String yedpay_pay_init_ = Language.getProperties_new("yedpay_pay_init_" + ConfigUtil.select_Language);
        showMsg(yedpay_pay_init_);
        JSONObject boot = new JSONObject();
        try {
            boot.put("amount", amount);
            boot.put("gateway_code", gateway_code);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        YedPayOkHttpManager.getInstance().postYedPay(this.context, this.YdePay_IP + UrlConfig.YEDPAY_URL_TRANSACTIONS, body, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.2
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(YedPayPresenter.this.TAG, "postYedPayTransactions:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "postYedPayTransactions:" + jsonObject.toString(), "uri");
                    boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        String transaction_id = jsonObject.getJSONObject("data").getString("transaction_id");
                        YedPayPresenter.this.postYedPayPayments(amount, gateway_code, transaction_id);
                    } else {
                        String message = jsonObject.getJSONObject("error").getString("message");
                        YedPayPresenter.this.showMsg(message);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postYedPayPayments(double amount, String gateway_code, final String transaction_id) throws JSONException, IOException {
        String yedpay_pay_request_ = Language.getProperties_new("yedpay_pay_request_" + ConfigUtil.select_Language);
        showMsg(yedpay_pay_request_);
        JSONObject boot = new JSONObject();
        try {
            boot.put("amount", amount);
            boot.put("gateway_code", gateway_code);
            if (gateway_code.equals("unionpay")) {
                boot.put("pin_key", "");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        String body_msg = boot.toString();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, body_msg);
        YedPayOkHttpManager.getInstance().postYedPay(this.context, this.YdePay_IP + UrlConfig.YEDPAY_URL_TRANSACTIONS + MqttTopic.TOPIC_LEVEL_SEPARATOR + transaction_id + UrlConfig.YEDPAY_URL_PAYMENTS, body, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.3
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(YedPayPresenter.this.TAG, "postYedPayPayments:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "postYedPayPayments:" + jsonObject.toString(), "uri");
                    boolean success = jsonObject.getBoolean("success");
                    if (success) {
                        if (YedPayPresenter.this.context instanceof WaimaoMainActivity) {
                            ((WaimaoMainActivity) YedPayPresenter.this.context).waimaoHome.yedPayId = transaction_id;
                        }
                    } else {
                        String message = jsonObject.getJSONObject("error").getString("message");
                        YedPayPresenter.this.showMsg(message);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
        this.isGetDetail = true;
        startTimer(transaction_id);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getYedPayDetail(final String transaction_id) {
        YedPayOkHttpManager.getInstance().getYedPay_ApiKey(this.context, this.YdePay_IP + UrlConfig.YEDPAY_URL_TRANSACTIONS + MqttTopic.TOPIC_LEVEL_SEPARATOR + transaction_id, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.4
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
            /* JADX WARN: Removed duplicated region for block: B:7:0x001f  */
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct add '--show-bad-code' argument
            */
            public void onResponse(org.json.JSONObject r8) throws org.json.JSONException {
                /*
                    Method dump skipped, instructions count: 678
                    To view this dump add '--comments-level debug' option
                */
                throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.AnonymousClass4.onResponse(org.json.JSONObject):void");
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
    }

    public void getYedPayPaymentsCancel() {
        YedPayOkHttpManager.getInstance().getYedPay_ApiKey(this.context, this.YdePay_IP + UrlConfig.YEDPAY_URL_PAYMENTS_CANCEL, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.5
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(YedPayPresenter.this.TAG, "getYedPayPaymentsCancel:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "getYedPayPaymentsCancel:" + jsonObject.toString(), "uri");
                    boolean success = jsonObject.getBoolean("success");
                    if (!success) {
                        String message = jsonObject.getJSONObject("error").getString("message");
                        YedPayPresenter.this.showMsg(message);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
        this.isGetDetail = false;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getYedPayPrint(String transaction_id) {
        YedPayOkHttpManager.getInstance().getYedPay_ApiKey(this.context, this.YdePay_IP + UrlConfig.YEDPAY_URL_TRANSACTIONS + MqttTopic.TOPIC_LEVEL_SEPARATOR + transaction_id + UrlConfig.YEDPAY_URL_PRINT, new YedPayOkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.6
            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    Log.e(YedPayPresenter.this.TAG, "getYedPayPrint:" + jsonObject.toString());
                    LogToFile.d(LogToFile.LOG_COM, "getYedPayPrint:" + jsonObject.toString(), "uri");
                    boolean success = jsonObject.getBoolean("success");
                    if (!success) {
                        String message = jsonObject.getJSONObject("error").getString("message");
                        YedPayPresenter.this.showMsg(message);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.YedPayOkHttpManager.Fun4
            public void onError() {
                YedPayPresenter.this.showMsg("Net Error.");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMsg(final String msg) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.7
            @Override // java.lang.Runnable
            public void run() {
                YedPayPresenter.this.yedPayInterface.showCancelPay(msg);
            }
        });
    }

    private void startTimer(final String transaction_id) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.8
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (YedPayPresenter.this.isGetDetail) {
                    YedPayPresenter.this.getYedPayDetail(transaction_id);
                }
            }
        }, 1000L, 1000L);
    }

    public void startCancelTimer() {
        this.yedPayInterface.cancelTextView(8);
        Timer timer = this.cancelTimer;
        if (timer != null) {
            timer.cancel();
            this.cancelTimer = null;
        }
        Timer timer2 = new Timer();
        this.cancelTimer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.9
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                YedPayPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.presenter.YedPayPresenter.9.1
                    @Override // java.lang.Runnable
                    public void run() {
                        YedPayPresenter.this.yedPayInterface.cancelTextView(0);
                    }
                });
                if (YedPayPresenter.this.cancelTimer != null) {
                    YedPayPresenter.this.cancelTimer.cancel();
                    YedPayPresenter.this.cancelTimer = null;
                }
            }
        }, 10000L);
    }
}
