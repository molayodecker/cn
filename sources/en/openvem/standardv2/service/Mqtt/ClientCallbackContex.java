package en.openvem.standardv2.service.Mqtt;

/* loaded from: classes3.dex */
public class ClientCallbackContex {
    private Object mqttToken;
    private Object userContext;

    public Object getUserContext() {
        return this.userContext;
    }

    public void setUserContext(Object userContext) {
        this.userContext = userContext;
    }

    public Object getMqttToken() {
        return this.mqttToken;
    }

    public void setMqttToken(Object mqttToken) {
        this.mqttToken = mqttToken;
    }
}
