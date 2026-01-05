package en.openvem.standardv2.service;

import android.app.Service;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.IBinder;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes3.dex */
public class MQTTService extends Service {
    public static final String TAG = MQTTService.class.getSimpleName();
    private static MqttAndroidClient client;
    private MqttConnectOptions conOpt;
    private IMqttActionListener iMqttActionListener = new IMqttActionListener() { // from class: en.openvem.standardv2.service.MQTTService.1
        @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
        public void onSuccess(IMqttToken arg0) {
            Log.e(MQTTService.TAG, "连接成功 ");
            try {
                if (ConfigUtil.api_machine_no != null) {
                    MQTTService.client.subscribe(ConfigUtil.myTopicMachines + ConfigUtil.api_machine_no, 1);
                    MQTTService.client.subscribe(ConfigUtil.myTopicShops + ConfigUtil.intsallId, 1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
        public void onFailure(IMqttToken arg0, Throwable arg1) {
            arg1.printStackTrace();
            Log.e(MQTTService.TAG, "连接失败 " + arg1.toString());
            MQTTService.this.doClientConnection();
        }
    };
    private MqttCallback mqttCallback = new MqttCallback() { // from class: en.openvem.standardv2.service.MQTTService.2
        @Override // org.eclipse.paho.client.mqttv3.MqttCallback
        public void messageArrived(String topic, MqttMessage message) throws Exception {
            String str1 = new String(message.getPayload());
            MQTTMessage msg = new MQTTMessage();
            msg.setMessage(str1, topic);
            EventBus.getDefault().post(msg);
            String str2 = topic + ";qos:" + message.getQos() + ";retained:" + message.isRetained();
            Log.e(MQTTService.TAG, "messageArrived:" + str1);
            Log.e(MQTTService.TAG, str2);
        }

        @Override // org.eclipse.paho.client.mqttv3.MqttCallback
        public void deliveryComplete(IMqttDeliveryToken arg0) {
        }

        @Override // org.eclipse.paho.client.mqttv3.MqttCallback
        public void connectionLost(Throwable arg0) {
            MQTTService.this.doClientConnection();
        }
    };

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) throws IllegalArgumentException {
        init();
        return super.onStartCommand(intent, flags, startId);
    }

    public static void publish(String msg) {
        String topic = ConfigUtil.myTopicShops + ConfigUtil.intsallId;
        Integer qos = 0;
        Boolean retained = false;
        try {
            client.publish(topic, msg.getBytes(), qos.intValue(), retained.booleanValue());
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    private void init() throws IllegalArgumentException {
        MqttAndroidClient mqttAndroidClient = new MqttAndroidClient(this, ConfigUtil.host, ConfigUtil.api_machine_no);
        client = mqttAndroidClient;
        mqttAndroidClient.setCallback(this.mqttCallback);
        MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
        this.conOpt = mqttConnectOptions;
        mqttConnectOptions.setCleanSession(true);
        this.conOpt.setAutomaticReconnect(true);
        this.conOpt.setConnectionTimeout(10);
        this.conOpt.setKeepAliveInterval(20);
        this.conOpt.setUserName(ConfigUtil.userName);
        this.conOpt.setPassword(ConfigUtil.passWord.toCharArray());
        boolean doConnect = true;
        String message = "{\"terminal_uid\":\"" + ConfigUtil.api_machine_no + "\"}";
        String topic = ConfigUtil.myTopicShops + ConfigUtil.intsallId;
        Integer qos = 0;
        Boolean retained = false;
        if (!message.equals("") || !topic.equals("")) {
            try {
                this.conOpt.setWill(topic, message.getBytes(), qos.intValue(), retained.booleanValue());
            } catch (Exception e) {
                Log.i(TAG, "Exception Occured", e);
                doConnect = false;
                this.iMqttActionListener.onFailure(null, e);
            }
        }
        if (doConnect) {
            doClientConnection();
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        MqttAndroidClient mqttAndroidClient = client;
        if (mqttAndroidClient != null && mqttAndroidClient.isConnected()) {
            try {
                client.disconnect();
                client.unregisterResources();
                client = null;
                this.conOpt = null;
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doClientConnection() {
        MqttAndroidClient mqttAndroidClient = client;
        if (mqttAndroidClient != null && !mqttAndroidClient.isConnected()) {
            try {
                client.connect(this.conOpt, null, this.iMqttActionListener);
                Log.e(TAG, "doClientConnection");
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean isConnectIsNomarl() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getApplicationContext().getSystemService("connectivity");
        NetworkInfo info = connectivityManager.getActiveNetworkInfo();
        if (info != null && info.isAvailable()) {
            String name = info.getTypeName();
            Log.i(TAG, "MQTT当前网络名称：" + name);
            return true;
        }
        String name2 = TAG;
        Log.i(name2, "MQTT 没有可用网络");
        return false;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
