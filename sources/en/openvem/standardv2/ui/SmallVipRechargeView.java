package en.openvem.standardv2.ui;

import android.graphics.Bitmap;
import android.view.View;
import android.widget.AdapterView;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public interface SmallVipRechargeView {
    void gtToSmallAccountVip(Bitmap bitmap, String phone, String balance, String recgarge, int order_id, String card_on);

    void initView(List<Map<String, Object>> data);

    void notifyData();

    void onItemClick(int position, AdapterView<?> parent, View view, int lastPosition);

    void showToast(String msg);
}
