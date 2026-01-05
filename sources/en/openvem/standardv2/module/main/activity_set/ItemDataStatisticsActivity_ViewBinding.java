package en.openvem.standardv2.module.main.activity_set;

import android.view.View;
import android.widget.LinearLayout;
import androidx.viewpager.widget.ViewPager;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemDataStatisticsActivity_ViewBinding implements Unbinder {
    private ItemDataStatisticsActivity target;

    public ItemDataStatisticsActivity_ViewBinding(ItemDataStatisticsActivity target) {
        this(target, target.getWindow().getDecorView());
    }

    public ItemDataStatisticsActivity_ViewBinding(ItemDataStatisticsActivity target, View source) {
        this.target = target;
        target.item_data_statistics_exit = (LinearLayout) Utils.findRequiredViewAsType(source, R.id.item_data_statistics_exit, "field 'item_data_statistics_exit'", LinearLayout.class);
        target.viewPager = (ViewPager) Utils.findRequiredViewAsType(source, R.id.item_data_statistics_viewPager, "field 'viewPager'", ViewPager.class);
    }

    @Override // butterknife.Unbinder
    public void unbind() {
        ItemDataStatisticsActivity target = this.target;
        if (target == null) {
            throw new IllegalStateException("Bindings already cleared.");
        }
        this.target = null;
        target.item_data_statistics_exit = null;
        target.viewPager = null;
    }
}
