package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.shizhefei.view.indicator.IndicatorViewPager;
import en.openvem.standardv2.utils.DisplayUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class MyOrderIndicatorViewPagerAdapter extends IndicatorViewPager.IndicatorViewPagerAdapter {
    private Context context;
    private String[] names;

    public MyOrderIndicatorViewPagerAdapter(Context context) {
        this.context = context;
    }

    public MyOrderIndicatorViewPagerAdapter(Context context, String[] names) {
        this.context = context;
        this.names = names;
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
            return LayoutInflater.from(this.context).inflate(R.layout.view_pager_item, container, false);
        }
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
