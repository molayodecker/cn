package en.openvem.standardv2.service.Mqtt;

/* loaded from: classes3.dex */
public interface IMqttAsynActionCallback {
    void onFailure(ClientCallbackContex context, Throwable exception);

    void onSuccess(ClientCallbackContex context);
}
