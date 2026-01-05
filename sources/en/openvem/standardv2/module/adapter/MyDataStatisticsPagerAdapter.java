package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.shizhefei.view.indicator.IndicatorViewPager;
import en.openvem.standardv2.model.DataListModel;
import en.openvem.standardv2.model.DataStatisticsModel;
import en.openvem.standardv2.utils.DisplayUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MyDataStatisticsPagerAdapter extends IndicatorViewPager.IndicatorViewPagerAdapter {
    private Context context;
    private List<DataListModel> goods_data;
    private List<DataStatisticsModel> layer_data;
    private String[] names = {"Aisle Statistics", "Commodity Statistics"};
    private String TAG = getClass().getSimpleName();

    public MyDataStatisticsPagerAdapter(Context context) {
        this.context = context;
    }

    public MyDataStatisticsPagerAdapter(Context context, List<DataStatisticsModel> layer_data, List<DataListModel> goods_data) {
        this.context = context;
        this.layer_data = layer_data;
        this.goods_data = goods_data;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter, com.shizhefei.view.indicator.IndicatorViewPager.LoopAdapter
    public int getCount() {
        return this.names.length;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public View getViewForTab(int position, View convertView, ViewGroup container) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.tab_order_top, container, false);
        }
        TextView textView = (TextView) convertView;
        textView.setText(this.names[position]);
        int witdh = getTextWidth(textView);
        int padding = DisplayUtil.dipToPix(this.context, 8);
        textView.setWidth(((int) (witdh * 1.3f)) + padding);
        return convertView;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public View getViewForPage(int position, View convertView, ViewGroup container) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.data_statistics, container, false);
        }
        ListView listView = (ListView) convertView.findViewById(R.id.data_statistics_list_view);
        listView.setAdapter((ListAdapter) new DataStatisticsItemAdapter(this.context, this.layer_data));
        Log.i(this.TAG, "position" + position);
        return convertView;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public int getItemPosition(Object object) {
        return -1;
    }

    private int getTextWidth(TextView textView) {
        if (textView == null) {
            return 0;
        }
        Rect bounds = new Rect();
        String text = textView.getText().toString();
        Paint paint = textView.getPaint();
        paint.getTextBounds(text, 0, text.length(), bounds);
        int width = bounds.left + bounds.width();
        return width;
    }
}
