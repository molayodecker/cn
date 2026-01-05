package passport.tw.com.nativeclass;

import android.util.Log;
import passport.tw.com.drpassporttest.DocData;

/* loaded from: classes3.dex */
public class PassPort {
    public static String TAG = "DCPassPort";

    public native Object CaptureM();

    public native boolean GetDeviceStatus();

    public native float GetTemperature();

    public native boolean InitCam(String strpath, int iType);

    public native boolean MonitoringDoc();

    public native boolean OnExit();

    public native boolean Openttys(String strttys);

    public native boolean RunCam();

    public native boolean SetCaptureMode(boolean bauto);

    public native boolean SetFunction(int iType, boolean bFlag);

    public native boolean Snapshot();

    public native String getDocType(int iType, int mode);

    public native boolean initCard(String strpath);

    public native String stringFromJNI();

    static {
        System.loadLibrary("native-lib");
    }

    public void onCallbackResultData(DocData mDocData) {
        Log.i(TAG, "iType: " + mDocData.iType + ",    FaceWidth: " + mDocData.FaceWidth);
        String str = TAG;
        StringBuilder sb = new StringBuilder();
        sb.append("Name_CH: ");
        sb.append(new String(mDocData.tPasInfo.Name_CH));
        Log.i(str, sb.toString());
    }
}
