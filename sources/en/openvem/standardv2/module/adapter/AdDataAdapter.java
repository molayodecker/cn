package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import androidx.viewpager.widget.ViewPager;
import com.shuyu.gsyvideoplayer.utils.GSYVideoHelper;
import com.shuyu.gsyvideoplayer.utils.GSYVideoType;
import com.shuyu.gsyvideoplayer.utils.OrientationUtils;
import en.openvem.standardv2.model.AdDataModel;
import en.openvem.standardv2.module.banner.Banner;
import en.openvem.standardv2.module.banner.GlideImageLoader;
import en.openvem.standardv2.module.banner.Transformer;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class AdDataAdapter extends BaseAdapter {
    public static final String TAG = "TT22";
    private Context context;
    private List<AdDataModel> data;
    private GSYVideoHelper.GSYVideoHelperBuilder gsySmallVideoHelperBuilder;
    private boolean isFullVideo;
    private OrientationUtils orientationUtils;
    private ViewGroup rootView;
    private GSYVideoHelper smallVideoHelper;

    public AdDataAdapter(Context context) {
        this.context = context;
    }

    public AdDataAdapter(Context context, List<AdDataModel> data, GSYVideoHelper smallVideoHelper, GSYVideoHelper.GSYVideoHelperBuilder gsySmallVideoHelperBuilder) {
        this.context = context;
        this.data = data;
        this.smallVideoHelper = smallVideoHelper;
        this.gsySmallVideoHelperBuilder = gsySmallVideoHelperBuilder;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        try {
            return this.data.size();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        try {
            return this.data.get(i);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        int height = (viewGroup.getHeight() / 3) * this.data.get(i).getSize();
        int width = viewGroup.getWidth();
        String type = this.data.get(i).getType();
        if (view == null) {
            view = LayoutInflater.from(this.context).inflate(R.layout.listview_videoview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.list_item_container = (FrameLayout) view.findViewById(R.id.list_item_container);
            viewHolder.list_item_banner = (Banner) view.findViewById(R.id.list_item_banner);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }
        if (type.equals("video")) {
            initBanner(viewHolder.list_item_banner, this.data.get(i).getImages());
            this.smallVideoHelper.addVideoPlayer(i, viewHolder.list_item_banner, TAG, viewHolder.list_item_container, null);
            GSYVideoType.setShowType(-4);
        } else if (type.equals("image") || type.equals("")) {
            viewHolder.list_item_container.setVisibility(8);
            viewHolder.list_item_banner.setVisibility(0);
            initBanner(viewHolder.list_item_banner, this.data.get(i).getImages());
        }
        Log.e(TAG, "i:" + i);
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view.getLayoutParams();
        if (params == null) {
            view.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view;
    }

    class ViewHolder {
        Banner list_item_banner;
        FrameLayout list_item_container;

        ViewHolder() {
        }
    }

    private void initBanner(Banner banner, List<?> images) {
        banner.setImages(images).setImageLoader(new GlideImageLoader()).setDelayTime(5000).setBannerAnimation(Transformer.DepthPage).start();
        banner.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: en.openvem.standardv2.module.adapter.AdDataAdapter.1
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                Log.i(AdDataAdapter.TAG, "onPageScrollStateChanged:" + state);
            }
        });
    }

    public void setRootView(ViewGroup rootView) {
        this.rootView = rootView;
    }

    public void startPlay(int pos, String url) {
        notifyDataSetChanged();
        this.smallVideoHelper.setPlayPositionAndTag(pos, TAG);
        this.gsySmallVideoHelperBuilder.setVideoTitle("title " + pos).setUrl(url);
        this.smallVideoHelper.startPlay();
    }
}
