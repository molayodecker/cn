package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.ReplenishmentModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface ItemAdView {
    void initData(List<ReplenishmentModel> data);

    void noticeAd();

    void showProgressDialog();

    void showProgressDialog(int value, int progress);
}
