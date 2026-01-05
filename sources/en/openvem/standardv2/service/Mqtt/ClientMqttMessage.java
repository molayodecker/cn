package en.openvem.standardv2.service.Mqtt;

/* loaded from: classes3.dex */
public class ClientMqttMessage {
    private Object UserContext;
    private String messageContent;
    private int qos;
    private String topic;

    public Object getUserContext() {
        return this.UserContext;
    }

    public void setUserContext(Object userContext) {
        this.UserContext = userContext;
    }

    public ClientMqttMessage(String messageContent, String topic, int qos) {
        this.qos = 1;
        this.messageContent = messageContent;
        this.topic = topic;
        this.qos = qos;
    }

    public String getMessageContent() {
        return this.messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public int getQos() {
        return this.qos;
    }

    public void setQos(int qos) {
        this.qos = qos;
    }

    public String getTopic() {
        return this.topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }
}
