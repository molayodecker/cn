package en.openvem.standardv2.service;

/* loaded from: classes3.dex */
public class MQTTMessage {
    public static final String APP_UPGRADE_RESULT = "app.upgrade.result";
    public static final String DEVICE_CARD_UPLOAD = "device.card.upload";
    public static final String DEVICE_RSSI_UPLOAD = "device.rssi.upload";
    public static final String DEVICE_TESTING_RESULT = "device.testing.result";
    private String message;
    private String myTopic;

    public String getMessage() {
        return this.message;
    }

    public String getMyTopic() {
        return this.myTopic;
    }

    public void setMessage(String message, String myTopic) {
        this.message = message;
        this.myTopic = myTopic;
    }
}
