package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.widget.PercentSlantedTextView;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class HomePageAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private int curIndex;
    private List<GoodsDataModel> data;
    private int numColumns;
    private int pageSize;
    private int position;

    public HomePageAdapter(Context context) {
        this.context = context;
    }

    public HomePageAdapter(Context context, List<GoodsDataModel> data, int curIndex, int pageSize, int numColumns) {
        this.context = context;
        this.data = data;
        this.curIndex = curIndex;
        this.pageSize = pageSize;
        this.numColumns = numColumns;
        this.position = curIndex * pageSize;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        int size = this.data.size();
        int i = this.curIndex + 1;
        int i2 = this.pageSize;
        return size > i * i2 ? i2 : this.data.size() - (this.curIndex * this.pageSize);
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.data.get((this.curIndex * this.pageSize) + i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return (this.curIndex * this.pageSize) + i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        View view2;
        int width;
        int i2;
        int width2 = viewGroup.getWidth() / 5;
        int height = viewGroup.getHeight() / 4;
        if (view == null) {
            Log.i(this.TAG, "iiii:" + i);
            view2 = LayoutInflater.from(this.context).inflate(R.layout.home_small_page_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.imV_home_small_goods_image = (SimpleDraweeView) view2.findViewById(R.id.imV_home_small_goods_image);
            viewHolder.tv_home_small_goods_code = (TextView) view2.findViewById(R.id.tv_home_small_goods_code);
            viewHolder.tv_home_small_goods_name = (TextView) view2.findViewById(R.id.tv_home_small_goods_name);
            viewHolder.tv_home_small_goods_price = (TextView) view2.findViewById(R.id.tv_home_small_goods_price);
            viewHolder.imV_home_small_goods_add = (ImageView) view2.findViewById(R.id.imV_home_small_goods_add);
            viewHolder.home_small_slantedTextView = (PercentSlantedTextView) view2.findViewById(R.id.home_small_slantedTextView);
            viewHolder.home_page_code_status = (ConstraintLayout) view2.findViewById(R.id.home_page_code_status);
            viewHolder.home_page_sale_status = (ImageView) view2.findViewById(R.id.home_page_sale_status);
            viewHolder.tv_home_small_goods_unit = (TextView) view2.findViewById(R.id.tv_home_small_goods_unit);
            viewHolder.imV_home_small_goods_add.setOnClickListener(viewHolder);
            view2.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        int pos = this.position + i;
        String http_image_url = this.data.get(pos).getImage_url();
        boolean cart_status = this.data.get(pos).getCart_status();
        Log.i(this.TAG, "http_image_url:" + http_image_url + "pos " + pos);
        this.data.get(pos).getCode();
        String display_code = this.data.get(pos).getDisplay_code();
        String goods_name = this.data.get(pos).getGoods_name();
        String sell_price = this.data.get(pos).getSell_price();
        int is_skill = this.data.get(pos).getIs_seckill();
        int stock = this.data.get(pos).getStock();
        int status = this.data.get(pos).getStatus();
        String unit = this.data.get(pos).getGoods_unit_name();
        Uri uri = Uri.parse(http_image_url);
        viewHolder.imV_home_small_goods_image.setImageURI(uri);
        viewHolder.tv_home_small_goods_code.setText(display_code);
        viewHolder.tv_home_small_goods_name.setText(goods_name);
        if (TextUtils.isEmpty(unit)) {
            width = width2;
        } else {
            width = width2;
            viewHolder.tv_home_small_goods_unit.setText(this.context.getResources().getString(R.string.goods_unit, unit));
        }
        Log.d(this.TAG, "ConfigUtil.currency" + ConfigUtil.currency);
        viewHolder.tv_home_small_goods_price.setText(ConfigUtil.currency + sell_price);
        if (is_skill != 1) {
            viewHolder.home_small_slantedTextView.setVisibility(8);
        } else {
            viewHolder.home_small_slantedTextView.setVisibility(0);
            viewHolder.home_small_slantedTextView.setText("flash sale");
        }
        if (status == 1) {
            if (stock >= 1) {
                viewHolder.home_page_code_status.setVisibility(8);
                i2 = 0;
            } else {
                viewHolder.home_page_code_status.setVisibility(0);
                viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_gone);
                i2 = 0;
            }
        } else {
            i2 = 0;
            viewHolder.home_page_code_status.setVisibility(0);
            viewHolder.home_page_sale_status.setImageResource(R.mipmap.sale_error);
        }
        if (!cart_status) {
            viewHolder.imV_home_small_goods_add.setVisibility(8);
        } else {
            viewHolder.imV_home_small_goods_add.setVisibility(i2);
        }
        viewHolder.setPosition(pos, uri);
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view2.getLayoutParams();
        if (params == null) {
            view2.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view2;
    }

    class ViewHolder implements View.OnClickListener {
        ConstraintLayout home_page_code_status;
        ImageView home_page_sale_status;
        PercentSlantedTextView home_small_slantedTextView;
        ImageView imV_home_small_goods_add;
        SimpleDraweeView imV_home_small_goods_image;
        private int position;
        TextView tv_home_small_goods_code;
        TextView tv_home_small_goods_name;
        TextView tv_home_small_goods_price;
        TextView tv_home_small_goods_unit;
        private Uri uri;

        ViewHolder() {
        }

        public void setPosition(int position, Uri uri) {
            this.position = position;
            this.uri = uri;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.imV_home_small_goods_add /* 2131296733 */:
                    Log.i(HomePageAdapter.this.TAG, "商品购物车点击");
                    SmallShopingCallBack.add(this.position, v, this.uri);
                    break;
            }
        }
    }
}
