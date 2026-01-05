package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.shizhefei.view.indicator.IndicatorViewPager;
import en.openvem.standardv2.model.LayerDataModel;
import en.openvem.standardv2.utils.DisplayUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class MyIndicatorViewPagerAdapter extends IndicatorViewPager.IndicatorViewPagerAdapter {
    private Context context;
    private List<LayerDataModel> layer_data;
    private int mChildCount = 0;
    private int size;

    public MyIndicatorViewPagerAdapter(Context context) {
        this.context = context;
    }

    public MyIndicatorViewPagerAdapter(Context context, List<LayerDataModel> layer_data) {
        this.context = context;
        this.layer_data = layer_data;
        this.size = layer_data.size();
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter, com.shizhefei.view.indicator.IndicatorViewPager.LoopAdapter
    public int getCount() {
        return this.size;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public View getViewForTab(int position, View convertView, ViewGroup container) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.tab_top, container, false);
        }
        TextView textView = (TextView) convertView;
        int i = this.layer_data.get(position).getLayer();
        textView.setText(this.context.getString(R.string.r_layer, Integer.valueOf(i)));
        int witdh = getTextWidth(textView);
        int padding = DisplayUtil.dipToPix(this.context, 8);
        textView.setWidth(((int) (witdh * 1.3f)) + padding);
        return convertView;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public View getViewForPage(int position, View convertView, ViewGroup container) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.context).inflate(R.layout.view_pager_item, container, false);
        }
        ListView listView = (ListView) convertView.findViewById(R.id.view_pager_item_list_view);
        ViewPageListViewItemAdapter viewPageListViewItemAdapter = new ViewPageListViewItemAdapter(this.context, this.layer_data.get(position).getGoodsDataModels());
        listView.setAdapter((ListAdapter) viewPageListViewItemAdapter);
        return convertView;
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter, com.shizhefei.view.indicator.IndicatorViewPager.IndicatorPagerAdapter
    public void notifyDataSetChanged() {
        this.mChildCount = getCount();
        super.notifyDataSetChanged();
    }

    @Override // com.shizhefei.view.indicator.IndicatorViewPager.IndicatorViewPagerAdapter
    public int getItemPosition(Object object) {
        int i = this.mChildCount;
        if (i > 0) {
            this.mChildCount = i - 1;
            return -2;
        }
        return super.getItemPosition(object);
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
