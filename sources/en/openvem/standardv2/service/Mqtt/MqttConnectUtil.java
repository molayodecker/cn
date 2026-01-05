package en.openvem.standardv2.service.Mqtt;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import java.util.HashMap;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;

/* loaded from: classes3.dex */
public class MqttConnectUtil {
    private static boolean isAirUpdate = false;
    private static boolean isSsl = false;
    private static String TAG = "MqttConnectUtil";

    public static MqttConnectOptions getConnectOptions(long timestamp) throws Exception {
        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setMqttVersion(4);
        connOpts.setConnectionTimeout(20);
        connOpts.setAutomaticReconnect(true);
        connOpts.setCleanSession(true);
        connOpts.setKeepAliveInterval(30);
        connOpts.setMaxInflight(50);
        new HashMap();
        connOpts.setUserName(ConfigUtil.userName);
        connOpts.setPassword(ConfigUtil.passWord.toCharArray());
        Log.i(TAG, "mqttUsername:" + ConfigUtil.userName + "mqttPassword:" + ConfigUtil.passWord);
        return connOpts;
    }

    public static void setAirUpdate() {
        isAirUpdate = true;
    }

    public static boolean isAirUpdate() {
        return isAirUpdate;
    }

    public static boolean isSsl() {
        return isSsl;
    }
}
