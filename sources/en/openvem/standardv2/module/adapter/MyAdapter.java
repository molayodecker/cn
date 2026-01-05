package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.shizhefei.view.indicator.Indicator;
import en.openvem.standardv2.model.ReplenishmentModel;
import en.openvem.standardv2.utils.DisplayUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MyAdapter extends Indicator.IndicatorAdapter {
    private Context context;
    private final int count;
    private List<ReplenishmentModel> data;

    public MyAdapter(Context context, List<ReplenishmentModel> data) {
        this.context = context;
        this.data = data;
        this.count = data.size();
    }

    @Override // com.shizhefei.view.indicator.Indicator.IndicatorAdapter
    public int getCount() {
        return this.count;
    }

    @Override // com.shizhefei.view.indicator.Indicator.IndicatorAdapter
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.tab_top, parent, false);
        }
        TextView textView = (TextView) convertView;
        textView.setWidth(DisplayUtil.dipToPix(this.context.getApplicationContext(), 8));
        textView.setText(this.data.get(position).getName());
        boolean click = this.data.get(position).isClick();
        if (click) {
            textView.setTextColor(-1);
        } else {
            textView.setTextColor(Color.parseColor("#666666"));
        }
        return convertView;
    }
}
