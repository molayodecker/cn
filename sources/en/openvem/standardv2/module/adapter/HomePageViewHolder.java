package en.openvem.standardv2.module.adapter;

import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.widget.PercentSlantedTextView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class HomePageViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
    public ConstraintLayout home_page_code_status;
    public ImageView home_page_sale_status;
    public PercentSlantedTextView home_small_slantedTextView;
    public ImageView imV_home_small_goods_add;
    public SimpleDraweeView imV_home_small_goods_image;
    public View itemView;
    private int position;
    public TextView tv_home_small_goods_code;
    public TextView tv_home_small_goods_name;
    public TextView tv_home_small_goods_price;
    public TextView tv_home_small_goods_unit;
    private Uri uri;

    public HomePageViewHolder(View itemView) {
        super(itemView);
        this.itemView = itemView;
        this.imV_home_small_goods_image = (SimpleDraweeView) itemView.findViewById(R.id.imV_home_small_goods_image);
        this.tv_home_small_goods_code = (TextView) itemView.findViewById(R.id.tv_home_small_goods_code);
        this.tv_home_small_goods_name = (TextView) itemView.findViewById(R.id.tv_home_small_goods_name);
        this.tv_home_small_goods_price = (TextView) itemView.findViewById(R.id.tv_home_small_goods_price);
        this.imV_home_small_goods_add = (ImageView) itemView.findViewById(R.id.imV_home_small_goods_add);
        this.home_small_slantedTextView = (PercentSlantedTextView) itemView.findViewById(R.id.home_small_slantedTextView);
        this.home_page_code_status = (ConstraintLayout) itemView.findViewById(R.id.home_page_code_status);
        this.home_page_sale_status = (ImageView) itemView.findViewById(R.id.home_page_sale_status);
        this.tv_home_small_goods_unit = (TextView) itemView.findViewById(R.id.tv_home_small_goods_unit);
        this.imV_home_small_goods_add.setOnClickListener(this);
    }

    public void setPosition(int position, Uri uri) {
        this.position = position;
        this.uri = uri;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.imV_home_small_goods_add /* 2131296733 */:
                SmallShopingCallBack.add(this.position, v, this.uri);
                break;
        }
    }
}
