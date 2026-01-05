package en.openvem.standardv2.service.Mqtt;

/* loaded from: classes3.dex */
public interface IOcsMqttMessageListener {
    void messageArrived(String topic, String message, byte[] bytes) throws Exception;
}
