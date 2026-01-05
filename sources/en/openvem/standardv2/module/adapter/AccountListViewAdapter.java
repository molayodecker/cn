package en.openvem.standardv2.module.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;

/* loaded from: classes3.dex */
public class AccountListViewAdapter extends BaseAdapter {
    private String TAG = getClass().getSimpleName();
    private Context context;
    private List<GoodsDataModel> data;
    private int size;

    public AccountListViewAdapter(Context context) {
        this.context = context;
    }

    public AccountListViewAdapter(Context context, List<GoodsDataModel> data) {
        this.context = context;
        this.data = data;
        this.size = data.size();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.size;
    }

    @Override // android.widget.Adapter
    public Object getItem(int i) {
        return this.data.get(i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.Adapter
    public View getView(final int i, View view, ViewGroup viewGroup) throws Resources.NotFoundException, NumberFormatException, IOException {
        Resources resources;
        int i2;
        ViewHolder viewHolder;
        View view2;
        int height = this.size < 4 ? viewGroup.getHeight() / 3 : viewGroup.getHeight() / this.size;
        if (this.size < 4) {
            resources = this.context.getResources();
            i2 = R.dimen.p7;
        } else {
            resources = this.context.getResources();
            i2 = R.dimen.p6;
        }
        float text_size = resources.getDimension(i2);
        int width = viewGroup.getWidth();
        AbsListView.LayoutParams param = new AbsListView.LayoutParams(width, height);
        if (view == null) {
            view2 = LayoutInflater.from(this.context).inflate(R.layout.account_listview_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.small_account_listview_item_image = (SimpleDraweeView) view2.findViewById(R.id.small_account_listview_item_image);
            viewHolder.small_account_listview_item_goodcode = (TextView) view2.findViewById(R.id.small_account_listview_item_goodcode);
            viewHolder.small_account_listview_item_goodsstock = (TextView) view2.findViewById(R.id.small_account_listview_item_goodsstock);
            viewHolder.small_account_listview_item_goodsnnumber = (TextView) view2.findViewById(R.id.small_account_listview_item_goodsnnumber);
            viewHolder.small_account_listview_item_goodsprice = (TextView) view2.findViewById(R.id.small_account_listview_item_goodsprice);
            viewHolder.small_account_listview_item_goodsname = (TextView) view2.findViewById(R.id.small_account_listview_item_goodsname);
            view2.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        int goods_num = this.data.get(i).getGoods_num();
        String sell_price = this.data.get(i).getSell_price();
        String goods_name = this.data.get(i).getGoods_name();
        this.data.get(i).getCode();
        String display_code = this.data.get(i).getDisplay_code();
        int stock = this.data.get(i).getStock();
        String img_url = this.data.get(i).getImage_url();
        String price = DataUtil.getTotalPrice(sell_price, goods_num);
        Uri url = Uri.parse(img_url);
        viewHolder.small_account_listview_item_image.setImageURI(url);
        String stock_en = Language.getProperties_3("stock_" + ConfigUtil.select_Language);
        viewHolder.small_account_listview_item_goodsstock.setText(stock_en + ":" + stock);
        viewHolder.small_account_listview_item_goodsstock.setTextSize(text_size);
        viewHolder.small_account_listview_item_goodsnnumber.setText("x" + goods_num);
        viewHolder.small_account_listview_item_goodsnnumber.setTextSize(text_size);
        viewHolder.small_account_listview_item_goodsprice.setText(ConfigUtil.currency + price);
        viewHolder.small_account_listview_item_goodsprice.setTextSize(text_size);
        String code_en = Language.getProperties_3("code_" + ConfigUtil.select_Language);
        viewHolder.small_account_listview_item_goodcode.setText(code_en + ":" + display_code);
        viewHolder.small_account_listview_item_goodcode.setTextSize(text_size);
        viewHolder.small_account_listview_item_goodsname.setText(goods_name);
        viewHolder.small_account_listview_item_goodsname.setTextSize(text_size);
        Log.e(this.TAG, this.data.get(i).getGoods_name());
        view2.setLayoutParams(param);
        return view2;
    }

    class ViewHolder {
        TextView small_account_listview_item_goodcode;
        TextView small_account_listview_item_goodsname;
        TextView small_account_listview_item_goodsnnumber;
        TextView small_account_listview_item_goodsprice;
        TextView small_account_listview_item_goodsstock;
        SimpleDraweeView small_account_listview_item_image;

        ViewHolder() {
        }
    }
}
