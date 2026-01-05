package en.openvem.standardv2.ui;

/* loaded from: classes3.dex */
public class AgeUtil {
    public static AgeUtil instance;
    public long age_time;
    public long avd_age_time;
    public long yoti_age_time;

    public static AgeUtil getInstance() {
        if (instance == null) {
            instance = new AgeUtil();
        }
        return instance;
    }
}
