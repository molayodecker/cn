package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.ProgressInterfase;

/* loaded from: classes3.dex */
public class ProgressCallBack {
    private static ProgressInterfase progressInterfase;

    public static void setCallBack(ProgressInterfase callBack) {
        progressInterfase = callBack;
    }

    public static void progress(int value, int progress) {
        ProgressInterfase progressInterfase2 = progressInterfase;
        if (progressInterfase2 == null) {
            return;
        }
        progressInterfase2.progress(value, progress);
    }
}
