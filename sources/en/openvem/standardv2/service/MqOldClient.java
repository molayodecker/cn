package en.openvem.standardv2.service;

import android.content.Context;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/* loaded from: classes3.dex */
public class MqOldClient {
    private MqttClient client;
    private MqttConnectOptions options = new MqttConnectOptions();
    private String TAG = getClass().getSimpleName();

    public synchronized boolean connect(Context context) {
        Log.e(this.TAG, "serverURI:" + ConfigUtil.host);
        String clientID = ConfigUtil.api_machine_no;
        try {
            if (this.client == null) {
                this.client = new MqttClient(ConfigUtil.host, clientID, new MemoryPersistence());
            }
            resetOptions(context);
            try {
                this.client.connect(this.options);
            } catch (MqttException e) {
                e.printStackTrace();
            }
            this.client.setCallback(new PushOldCallback(this));
            try {
                String topic_shop = ConfigUtil.myTopicShops + ConfigUtil.intsallId;
                String topic_machines = ConfigUtil.myTopicMachines + ConfigUtil.api_machine_no;
                this.client.subscribe(topic_shop, 1);
                this.client.subscribe(topic_machines, 1);
                System.out.println("sub success:" + topic_shop + "," + topic_machines);
            } catch (MqttException e2) {
                e2.printStackTrace();
                return false;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
            return false;
        }
        return true;
    }

    public void publish(String msg) throws IllegalStateException {
        MqttMessage mqttMessage = new MqttMessage();
        mqttMessage.setPayload(msg.getBytes());
        try {
            this.client.publish(ConfigUtil.SERVICE_TOPIC, mqttMessage);
            Log.e(this.TAG, "push:" + msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isConnect() {
        try {
            MqttClient mqttClient = this.client;
            if (mqttClient != null) {
                return mqttClient.isConnected();
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void resetOptions(Context context) throws IllegalArgumentException {
        if (context == null) {
            return;
        }
        this.options.setUserName(ConfigUtil.userName);
        this.options.setPassword(ConfigUtil.passWord.toCharArray());
        Log.e(this.TAG, "name:device_02,password:6a36a3cf1efeeef14c4af");
        this.options.setCleanSession(true);
        this.options.setConnectionTimeout(20);
        this.options.setKeepAliveInterval(30);
        this.options.setMqttVersion(4);
    }

    public boolean reConnect(Context context) {
        MqttClient mqttClient = this.client;
        if (mqttClient != null) {
            try {
                if (!mqttClient.isConnected()) {
                    resetOptions(context);
                    this.client.connect(this.options);
                }
                this.client.subscribe(ConfigUtil.myTopicMachines + ConfigUtil.api_machine_no, 1);
                this.client.subscribe(ConfigUtil.myTopicShops + ConfigUtil.intsallId, 1);
                System.out.println("reconncet and sub ok");
                return true;
            } catch (Exception e) {
                System.out.println("reconnect failed");
                e.printStackTrace();
                return false;
            }
        }
        return connect(context);
    }

    public void disConnect() {
        try {
            MqttClient mqttClient = this.client;
            if (mqttClient != null) {
                mqttClient.disconnect();
                this.client = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
    }
}
