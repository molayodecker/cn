package en.openvem.standardv2.service.Mqtt;

import android.util.Log;
import com.qiniu.android.common.Constants;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.ThreadPoolExecutor;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.MqttPersistenceException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/* loaded from: classes3.dex */
public class MqttMessageServiceImpl implements IMqttAsyncMessageService {
    private ThreadPoolExecutor executor;
    private MqttCallbackExtended mqttCallback;
    private IOcsMqttMessageListener ocsMqttMessageListener;
    private MqttAsyncClient mqttClient = null;
    private String TAG = getClass().getSimpleName();
    boolean isConnect = false;

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void setExecutor(ThreadPoolExecutor executor) {
        this.executor = executor;
    }

    public void sendMsg(String messageContent, Integer qos, String topic) throws IllegalStateException {
        String content = "{'content':'msg from :," + System.currentTimeMillis() + "'}";
        try {
            MqttMessage message = new MqttMessage(content.getBytes(Constants.UTF_8));
            message.setQos(1);
            this.mqttClient.publish("topic/update", message);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (MqttException e2) {
            e2.printStackTrace();
        }
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public boolean intiService() throws Exception {
        MemoryPersistence persistence = new MemoryPersistence();
        long timestamp = System.currentTimeMillis();
        Log.e(this.TAG, "serverURI:" + ConfigUtil.host);
        String clientID = ConfigUtil.api_machine_no;
        Log.e(this.TAG, "getMqttUrl:" + ConfigUtil.host);
        this.mqttClient = new MqttAsyncClient(ConfigUtil.host, clientID, persistence);
        MqttConnectOptions connOpts = MqttConnectUtil.getConnectOptions(timestamp);
        IMqttToken token = this.mqttClient.connect(connOpts, null, new IMqttActionListener() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.1
            @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
            public void onSuccess(IMqttToken asyncActionToken) {
                MqttMessageServiceImpl.this.isConnect = true;
                Log.i(MqttMessageServiceImpl.this.TAG, "mqqtt Server is connected: clientId" + asyncActionToken.getClient());
            }

            @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
            public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                Log.i(MqttMessageServiceImpl.this.TAG, "mqqtt Server isn't connected: clientId" + asyncActionToken.getClient(), exception);
            }
        });
        MqttCallbackExtended mqttCallbackExtended = new MqttCallbackExtended() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.2
            @Override // org.eclipse.paho.client.mqttv3.MqttCallback
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                Log.e(MqttMessageServiceImpl.this.TAG, "messageArrived:" + message.toString());
                MqttMessageServiceImpl.this.defaultMessageHandler(topic, message);
            }

            @Override // org.eclipse.paho.client.mqttv3.MqttCallback
            public void deliveryComplete(IMqttDeliveryToken token2) {
                Log.e(MqttMessageServiceImpl.this.TAG, "mqtt deliveryComplete");
            }

            @Override // org.eclipse.paho.client.mqttv3.MqttCallback
            public void connectionLost(Throwable cause) {
                Log.e(MqttMessageServiceImpl.this.TAG, "mqtt connectionLost 断开连接" + cause);
            }

            @Override // org.eclipse.paho.client.mqttv3.MqttCallbackExtended
            public void connectComplete(boolean reconnect, String serverURI) {
                Log.i(MqttMessageServiceImpl.this.TAG, "mqtt connectComplete 连接成功,reconnect:" + reconnect + ".serverURI:" + serverURI);
            }
        };
        this.mqttCallback = mqttCallbackExtended;
        this.mqttClient.setCallback(mqttCallbackExtended);
        token.waitForCompletion();
        Log.i(this.TAG, "connected");
        return this.isConnect;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void defaultMessageHandler(final String topic, final MqttMessage message) throws Exception {
        IOcsMqttMessageListener iOcsMqttMessageListener = this.ocsMqttMessageListener;
        if (iOcsMqttMessageListener != null) {
            ThreadPoolExecutor threadPoolExecutor = this.executor;
            if (threadPoolExecutor != null) {
                threadPoolExecutor.execute(new Runnable() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.3
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            String msg = new String(message.getPayload());
                            Log.e(MqttMessageServiceImpl.this.TAG, "全局消息监听器处理消息！" + msg);
                            MqttMessageServiceImpl.this.ocsMqttMessageListener.messageArrived(topic, msg, message.getPayload());
                        } catch (Throwable e) {
                            Log.e(MqttMessageServiceImpl.this.TAG, "全局消息监听器处理消息！", e);
                        }
                    }
                });
                return;
            } else {
                iOcsMqttMessageListener.messageArrived(topic, new String(message.getPayload()), message.getPayload());
                return;
            }
        }
        Log.e(this.TAG, "全局消息监听器没有设置！");
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void publish(final ByteMqttMessage message, final IMqttAsynActionCallback callback) {
        try {
            this.mqttClient.publish(message.getTopic(), message.getPayload(), message.getQos(), message.isRetained(), message.getUserContext(), new IMqttActionListener() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.4
                @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                public void onSuccess(IMqttToken asyncActionToken) {
                    if (callback == null) {
                        return;
                    }
                    ClientCallbackContex context = new ClientCallbackContex();
                    context.setMqttToken(asyncActionToken);
                    context.setUserContext(message.getUserContext());
                    callback.onSuccess(context);
                }

                @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    if (callback == null) {
                        return;
                    }
                    ClientCallbackContex context = new ClientCallbackContex();
                    context.setMqttToken(asyncActionToken);
                    context.setUserContext(message.getUserContext());
                    callback.onFailure(context, exception);
                }
            });
        } catch (MqttPersistenceException e) {
            Log.e(this.TAG, "publish error:", e);
        } catch (MqttException e2) {
            Log.e(this.TAG, "publish error:", e2);
        }
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void publish(final ClientMqttMessage message, final IMqttAsynActionCallback callback) throws IllegalStateException {
        MqttMessage mqttMsg = new MqttMessage(message.getMessageContent().getBytes());
        mqttMsg.setQos(message.getQos());
        try {
            this.mqttClient.publish(message.getTopic(), mqttMsg, message, new IMqttActionListener() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.5
                @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                public void onSuccess(IMqttToken asyncActionToken) {
                    if (callback == null) {
                        return;
                    }
                    ClientCallbackContex context = new ClientCallbackContex();
                    context.setMqttToken(asyncActionToken);
                    context.setUserContext(message.getUserContext());
                    callback.onSuccess(context);
                }

                @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    if (callback == null) {
                        return;
                    }
                    ClientCallbackContex context = new ClientCallbackContex();
                    context.setMqttToken(asyncActionToken);
                    context.setUserContext(message.getUserContext());
                    callback.onFailure(context, exception);
                }
            });
        } catch (MqttPersistenceException e) {
            Log.e(this.TAG, "publish error:" + e);
        } catch (MqttException e2) {
            Log.e(this.TAG, "publish error:" + e2);
        }
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void subscribe(String topic, int qos, final IMqttAsynActionCallback callback, final IOcsMqttMessageListener listener) {
        if (this.mqttClient.isConnected()) {
            try {
                this.mqttClient.subscribe(topic, qos, "some context", new IMqttActionListener() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.6
                    @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                    public void onSuccess(IMqttToken asyncActionToken) {
                        ClientCallbackContex context = new ClientCallbackContex();
                        context.setMqttToken(asyncActionToken);
                        ClientMqttRespond clientMqttRespond = new ClientMqttRespond();
                        try {
                            clientMqttRespond.setMessageContext(new String(asyncActionToken.getResponse().getPayload()));
                        } catch (MqttException e) {
                            Log.i(MqttMessageServiceImpl.this.TAG, e.toString());
                        }
                        clientMqttRespond.setTopic(asyncActionToken.getTopics()[0]);
                        clientMqttRespond.setQos(asyncActionToken.getGrantedQos()[0]);
                        context.setUserContext(clientMqttRespond);
                        callback.onSuccess(context);
                    }

                    @Override // org.eclipse.paho.client.mqttv3.IMqttActionListener
                    public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                        ClientCallbackContex context = new ClientCallbackContex();
                        context.setMqttToken(asyncActionToken);
                        callback.onFailure(context, exception);
                    }
                }, new IMqttMessageListener() { // from class: en.openvem.standardv2.service.Mqtt.MqttMessageServiceImpl.7
                    @Override // org.eclipse.paho.client.mqttv3.IMqttMessageListener
                    public void messageArrived(String topic2, MqttMessage message) throws Exception {
                        IOcsMqttMessageListener iOcsMqttMessageListener = listener;
                        if (iOcsMqttMessageListener == null) {
                            MqttMessageServiceImpl.this.defaultMessageHandler(topic2, message);
                        } else {
                            iOcsMqttMessageListener.messageArrived(topic2, new String(message.getPayload()), message.getPayload());
                        }
                    }
                });
                return;
            } catch (MqttException e) {
                Log.e(this.TAG, "subscribe error: connection is closed" + e);
                return;
            }
        }
        Log.e(this.TAG, "subscribe error: connection is closed");
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void setCallbak(IOcsMqttMessageListener listener) {
        this.ocsMqttMessageListener = listener;
    }

    @Override // en.openvem.standardv2.service.Mqtt.IMqttAsyncMessageService
    public void disconnect() {
        try {
            if (this.mqttClient.isConnected()) {
                this.mqttClient.disconnect();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
