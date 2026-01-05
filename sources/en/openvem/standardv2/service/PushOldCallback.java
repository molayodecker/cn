package en.openvem.standardv2.service;

import android.text.TextUtils;
import android.util.Log;
import en.openvem.standardv2.module.crash.LogToFile;
import java.util.logging.Logger;
import org.eclipse.paho.android.service.MqttServiceConstants;
import org.eclipse.paho.client.mqttv3.IMqttAsyncClient;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes3.dex */
public class PushOldCallback implements MqttCallback {
    private static final Logger logger = Logger.getLogger(PushOldCallback.class.getCanonicalName());
    private IMqttAsyncClient Client;
    private MqOldClient mqClient;
    private int reConnTimes = 0;

    public PushOldCallback(MqOldClient client) {
        this.mqClient = client;
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttCallback
    public void connectionLost(Throwable cause) throws InterruptedException {
        logger.info("connect is losted,and try to reconnect,cause = " + cause.getMessage());
        cause.printStackTrace();
        while (!this.mqClient.reConnect(null)) {
            try {
                int i = this.reConnTimes;
                this.reConnTimes = i + 1;
                if (i > 20) {
                    Thread.sleep(1000L);
                } else {
                    Thread.sleep(10000L);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttCallback
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String msg = new String(message.getPayload());
        Log.e(MqttServiceConstants.MESSAGE_ARRIVED_ACTION, "payload:" + msg + ",topic:" + topic);
        LogToFile.d(LogToFile.LOG_COM, "messageArrived:payload:" + msg + ",topic:" + topic, "mqtt");
        if (!TextUtils.isEmpty(msg)) {
            MQTTMessage data = new MQTTMessage();
            data.setMessage(msg, topic);
            EventBus.getDefault().post(data);
        }
    }

    @Override // org.eclipse.paho.client.mqttv3.MqttCallback
    public void deliveryComplete(IMqttDeliveryToken token) {
        this.Client = token.getClient();
    }
}
