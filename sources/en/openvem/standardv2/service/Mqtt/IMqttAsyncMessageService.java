package en.openvem.standardv2.service.Mqtt;

import java.util.concurrent.ThreadPoolExecutor;

/* loaded from: classes3.dex */
public interface IMqttAsyncMessageService {
    void disconnect();

    boolean intiService() throws Throwable;

    void publish(ByteMqttMessage message, IMqttAsynActionCallback callback);

    void publish(ClientMqttMessage message, IMqttAsynActionCallback callback);

    void setCallbak(IOcsMqttMessageListener listener);

    void setExecutor(ThreadPoolExecutor executor);

    void subscribe(String topic, int qos, IMqttAsynActionCallback callback, IOcsMqttMessageListener listener);
}
