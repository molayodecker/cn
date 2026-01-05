package en.openvem.standardv2.module.interfase;

import android.net.Uri;
import android.view.View;

/* loaded from: classes3.dex */
public interface SmallShopingInterfase {
    void add(int pos, View view, Uri uri);

    void addWaiMao(int pos, View view);

    int gotoAccount();

    int gotoWaiMaoAccount();

    void shoppingDialogCancel();
}
