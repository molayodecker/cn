package en.openvem.standardv2.service.Mqtt;

/* loaded from: classes3.dex */
public class ClientMqttRespond {
    private String messageContext;
    private int qos;
    private String topic;

    public String getTopic() {
        return this.topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getMessageContext() {
        return this.messageContext;
    }

    public void setMessageContext(String messageContext) {
        this.messageContext = messageContext;
    }

    public int getQos() {
        return this.qos;
    }

    public void setQos(int qos) {
        this.qos = qos;
    }
}
