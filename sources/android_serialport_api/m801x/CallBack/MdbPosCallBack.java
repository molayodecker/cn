package android_serialport_api.m801x.CallBack;

import android_serialport_api.m801x.M801PayModel;

/* loaded from: classes2.dex */
public class MdbPosCallBack {
    private static MdbPosInterFace mdbPosInterFace;

    public static void setCallBack(MdbPosInterFace callBack) {
        mdbPosInterFace = callBack;
    }

    public static void doPosMin(int pos, double m) {
        MdbPosInterFace mdbPosInterFace2 = mdbPosInterFace;
        if (mdbPosInterFace2 == null) {
            return;
        }
        mdbPosInterFace2.posMin(pos, m);
    }

    public static void doPosSuccess(M801PayModel m801PayModel) {
        MdbPosInterFace mdbPosInterFace2 = mdbPosInterFace;
        if (mdbPosInterFace2 == null) {
            return;
        }
        mdbPosInterFace2.posSuccess(m801PayModel);
    }
}
