package en.openvem.standardv2.ui;

import android.net.Uri;
import android.view.View;
import android.widget.TextView;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface HomePageInterFace {
    void addAction(View view, Uri url);

    void hideCart();

    void hideGv();

    void initData(List<GoodsDataModel> data);

    void initListData(final List<CategroyDataModel> data);

    void onClick_Category_Select(TextView lineView, TextView textView);

    void setNumAndPrice(int num, String price);

    void showCart();

    void showGv();

    void showShoppingDialog(List<GoodsDataModel> templatedata);
}
