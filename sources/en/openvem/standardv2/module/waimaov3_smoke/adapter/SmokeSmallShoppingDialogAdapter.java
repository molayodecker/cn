package en.openvem.standardv2.module.waimaov3_smoke.adapter;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoV3ShoppingDialog;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class SmokeSmallShoppingDialogAdapter extends BaseAdapter {
    private String TAG;
    private String code;
    private Context context;
    private List<GoodsDataModel> data;
    private String stock_;

    public SmokeSmallShoppingDialogAdapter(Context context) {
        this.TAG = "SmallShoppingDialogAdapter";
        this.code = "";
        this.stock_ = "";
        this.context = context;
    }

    public SmokeSmallShoppingDialogAdapter(Context context, List<GoodsDataModel> data, String selectNum, String total) {
        this.TAG = "SmallShoppingDialogAdapter";
        this.code = "";
        this.stock_ = "";
        this.context = context;
        this.data = data;
        StringBuilder sb = new StringBuilder();
        sb.append(Language.getProperties_new("code_" + ConfigUtil.select_Language));
        sb.append(":");
        this.code = sb.toString();
        StringBuilder sb2 = new StringBuilder();
        sb2.append(Language.getProperties_new("stock_" + ConfigUtil.select_Language));
        sb2.append(":");
        this.stock_ = sb2.toString();
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.data.size();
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
    public View getView(final int i, View view, ViewGroup viewGroup) throws NumberFormatException {
        final ViewHolder viewHolder;
        View view2;
        if (view == null) {
            view2 = LayoutInflater.from(this.context).inflate(R.layout.smoke_small_shopping_cart_item, (ViewGroup) null);
            viewHolder = new ViewHolder();
            viewHolder.shopping_cart_image = (SimpleDraweeView) view2.findViewById(R.id.shopping_cart_image);
            viewHolder.shopping_cart_goodsname = (TextView) view2.findViewById(R.id.shopping_cart_goodsname);
            viewHolder.shopping_cart_goodsprice = (TextView) view2.findViewById(R.id.shopping_cart_goodsprice);
            viewHolder.shopping_cart_goodscode = (TextView) view2.findViewById(R.id.shopping_cart_goodscode);
            viewHolder.shopping_cart_goodsstock = (TextView) view2.findViewById(R.id.shopping_cart_goodsstock);
            viewHolder.shopping_cart_goodsnum = (TextView) view2.findViewById(R.id.shopping_cart_goodsnum);
            viewHolder.shopping_cart_add = (ImageView) view2.findViewById(R.id.shopping_cart_add);
            viewHolder.shopping_cart_sub = (ImageView) view2.findViewById(R.id.shopping_cart_sub);
            viewHolder.shopping_select = (ImageView) view2.findViewById(R.id.shopping_select);
            view2.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            view2 = view;
        }
        String goods_name = this.data.get(i).getGoods_name();
        int stock = this.data.get(i).getStock();
        viewHolder.shopping_cart_goodsname.setText(goods_name);
        int num = this.data.get(i).getGoods_num();
        this.data.get(i).getCode();
        String display_code = this.data.get(i).getDisplay_code();
        final String sell_price = this.data.get(i).getSell_price();
        String price = DataUtil.getTotalPrice(sell_price, num);
        String image_url = this.data.get(i).getImage_url();
        Uri uri = Uri.parse(image_url);
        viewHolder.shopping_cart_image.setImageURI(uri);
        int select = this.data.get(i).getSelect();
        if (select == 1) {
            viewHolder.shopping_select.setImageResource(R.drawable.smoke_ic_select);
        } else {
            viewHolder.shopping_select.setImageResource(R.drawable.smoke_ic_unselect);
        }
        TextView textView = viewHolder.shopping_cart_goodsprice;
        StringBuilder sb = new StringBuilder();
        String goods_name2 = ConfigUtil.currency;
        sb.append(goods_name2);
        sb.append(price);
        textView.setText(sb.toString());
        viewHolder.shopping_cart_goodsstock.setText(this.stock_ + stock);
        viewHolder.shopping_cart_goodsnum.setText(num + "");
        viewHolder.shopping_cart_goodscode.setText(this.code + display_code);
        viewHolder.shopping_select.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeSmallShoppingDialogAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws NumberFormatException {
                int select2 = ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).getSelect();
                if (select2 == 1) {
                    viewHolder.shopping_select.setImageResource(R.drawable.smoke_ic_unselect);
                    ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).setSelect(0);
                } else {
                    viewHolder.shopping_select.setImageResource(R.drawable.smoke_ic_select);
                    ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).setSelect(1);
                }
                int num2 = DataUtil.getTotalNum(SmokeSmallShoppingDialogAdapter.this.data);
                String price2 = DataUtil.getTotalSelectPrice(SmokeSmallShoppingDialogAdapter.this.data);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.shopping_cart_total_show, ConfigUtil.currency + price2);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.small_top_five, num2 + "");
            }
        });
        viewHolder.shopping_cart_sub.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeSmallShoppingDialogAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws NumberFormatException {
                int goods_num = ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).getGoods_num();
                if (goods_num <= 1) {
                    ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).setGoods_num(goods_num - 1);
                    int num2 = DataUtil.getTotalNum(SmokeSmallShoppingDialogAdapter.this.data);
                    if (num2 > 0) {
                        SmokeSmallShoppingDialogAdapter.this.data.remove(i);
                        SmokeSmallShoppingDialogAdapter.this.notifyDataSetChanged();
                        String text = ConfigUtil.currency + DataUtil.getTotalPrice(SmokeSmallShoppingDialogAdapter.this.data);
                        DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.shopping_cart_total_show, text);
                        DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.small_top_five, num2 + "");
                        return;
                    }
                    if (SmokeSmallShoppingDialogAdapter.this.context instanceof SmokeWaimaoV3Activity) {
                        ((SmokeWaimaoV3Activity) SmokeSmallShoppingDialogAdapter.this.context).waimaoHome.dismissShoppingDialog();
                        DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.small_top_five, ConfigUtil.WX_FACE_YONG_UNKNOW);
                    }
                    if (SmokeSmallShoppingDialogAdapter.this.data != null) {
                        SmokeSmallShoppingDialogAdapter.this.data.clear();
                    }
                    SmokeSmallShoppingDialogAdapter.this.notifyDataSetChanged();
                    return;
                }
                int goods_num2 = goods_num - 1;
                ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).setGoods_num(goods_num2);
                viewHolder.shopping_cart_goodsnum.setText(goods_num2 + "");
                String text2 = ConfigUtil.currency + DataUtil.getTotalPrice(SmokeSmallShoppingDialogAdapter.this.data);
                int num3 = DataUtil.getTotalNum(SmokeSmallShoppingDialogAdapter.this.data);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.shopping_cart_total_show, text2);
                String price2 = DataUtil.getTotalPrice(sell_price, goods_num2);
                viewHolder.shopping_cart_goodsprice.setText(ConfigUtil.currency + price2);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.small_top_five, num3 + "");
            }
        });
        viewHolder.shopping_cart_add.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeSmallShoppingDialogAdapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws NumberFormatException {
                int goods_num = ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).getGoods_num();
                int stock2 = ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).getStock();
                int total_num = DataUtil.getTotalNum(SmokeSmallShoppingDialogAdapter.this.data);
                if (total_num >= ConfigUtil.select_ShoppingCartMaxNum) {
                    ToastUtil.showToast(SmokeSmallShoppingDialogAdapter.this.context, "The quantity of goods cannot exceed " + ConfigUtil.select_ShoppingCartMaxNum);
                    return;
                }
                Log.e(SmokeSmallShoppingDialogAdapter.this.TAG, total_num + "购物车数量");
                if (goods_num >= stock2) {
                    ToastUtil.showToast(SmokeSmallShoppingDialogAdapter.this.context, "Cannot exceed stock quantity");
                    return;
                }
                int goods_num2 = goods_num + 1;
                ((GoodsDataModel) SmokeSmallShoppingDialogAdapter.this.data.get(i)).setGoods_num(goods_num2);
                viewHolder.shopping_cart_goodsnum.setText(goods_num2 + "");
                String text = ConfigUtil.currency + DataUtil.getTotalPrice(SmokeSmallShoppingDialogAdapter.this.data);
                int num2 = DataUtil.getTotalNum(SmokeSmallShoppingDialogAdapter.this.data);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.shopping_cart_total_show, text);
                String total_price = DataUtil.getTotalPrice(sell_price, goods_num2);
                viewHolder.shopping_cart_goodsprice.setText(ConfigUtil.currency + total_price);
                DataUtil.setTextView(SmokeWaimaoV3ShoppingDialog.small_top_five, num2 + "");
            }
        });
        int height = this.data.size() > 3 ? viewGroup.getHeight() / this.data.size() : viewGroup.getHeight() / 3;
        int width = viewGroup.getWidth();
        AbsListView.LayoutParams params = (AbsListView.LayoutParams) view2.getLayoutParams();
        if (params == null) {
            view2.setLayoutParams(new AbsListView.LayoutParams(width, height));
        } else {
            params.height = height;
            params.width = width;
        }
        return view2;
    }

    class ViewHolder {
        ImageView shopping_cart_add;
        TextView shopping_cart_goodscode;
        TextView shopping_cart_goodsname;
        TextView shopping_cart_goodsnum;
        TextView shopping_cart_goodsprice;
        TextView shopping_cart_goodsstock;
        SimpleDraweeView shopping_cart_image;
        ImageView shopping_cart_sub;
        ImageView shopping_select;

        ViewHolder() {
        }
    }
}
