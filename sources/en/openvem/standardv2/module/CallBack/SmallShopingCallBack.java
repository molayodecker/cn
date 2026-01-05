package en.openvem.standardv2.module.CallBack;

import android.net.Uri;
import android.view.View;
import en.openvem.standardv2.module.interfase.SmallShopingInterfase;

/* loaded from: classes3.dex */
public class SmallShopingCallBack {
    private static SmallShopingInterfase smallShopingInterfase;

    public static void setCallBack(SmallShopingInterfase callBack) {
        smallShopingInterfase = callBack;
    }

    public static void add(int pos, View view, Uri uri) {
        SmallShopingInterfase smallShopingInterfase2 = smallShopingInterfase;
        if (smallShopingInterfase2 == null) {
            return;
        }
        smallShopingInterfase2.add(pos, view, uri);
    }

    public static void addWaiMao(int pos, View view) {
        SmallShopingInterfase smallShopingInterfase2 = smallShopingInterfase;
        if (smallShopingInterfase2 == null) {
            return;
        }
        smallShopingInterfase2.addWaiMao(pos, view);
    }

    public static int gotoAccount() {
        SmallShopingInterfase smallShopingInterfase2 = smallShopingInterfase;
        if (smallShopingInterfase2 == null) {
            return -1;
        }
        return smallShopingInterfase2.gotoAccount();
    }

    public static int gotoWaiMaoAccount() {
        SmallShopingInterfase smallShopingInterfase2 = smallShopingInterfase;
        if (smallShopingInterfase2 == null) {
            return -1;
        }
        return smallShopingInterfase2.gotoWaiMaoAccount();
    }

    public static void dialogCancel() {
        SmallShopingInterfase smallShopingInterfase2 = smallShopingInterfase;
        if (smallShopingInterfase2 == null) {
            return;
        }
        smallShopingInterfase2.shoppingDialogCancel();
    }
}
