package android_serialport_api.m801x.CallBack;

import android_serialport_api.m801x.M801PayModel;

/* loaded from: classes.dex */
public interface MdbPosInterFace {
    void posMin(int p, double m);

    void posSuccess(M801PayModel m801PayModel);
}
