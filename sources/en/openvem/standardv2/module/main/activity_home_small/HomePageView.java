package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Point;
import android.net.Uri;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.HomePageRecycleAdapter;
import en.openvem.standardv2.module.adapter.ViewPageAdapter;
import en.openvem.standardv2.module.dialog.SmallShoppingDialog;
import en.openvem.standardv2.presenter.HomePagePresenter;
import en.openvem.standardv2.ui.HomePageInterFace;
import en.openvem.standardv2.widget.BaseViewPager;
import en.openvem.standardv2.widget.ShoppingCartImageView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class HomePageView extends RelativeLayout implements HomePageInterFace, AdapterView.OnItemClickListener {
    private String TAG;
    public HomePageRecycleAdapter[] adapter;

    @BindView(R.id.cart_home_total_num)
    TextView cart_home_total_num;

    @BindView(R.id.cart_img)
    ImageView cart_img;

    @BindView(R.id.cart_open)
    TextView cart_open;

    @BindView(R.id.cart_price)
    TextView cart_price;
    Context context;
    private int curIndex;
    GridView gridView;
    private HomePagePresenter homePagePresenter;

    @BindView(R.id.home_small_cart)
    ConstraintLayout home_small_cart;
    private LayoutInflater inflater;
    private LinearLayout linear1;

    @BindView(R.id.ll_home_small_dot)
    LinearLayout mLlDot;

    @BindView(R.id.home_small_viewpager)
    BaseViewPager mPager;
    private List<View> mPagerList;
    private int pageCount;
    private int pageSize;
    RecyclerView recyclerView;
    private SmallShoppingDialog smallShoppingDialog;

    public HomePageView(Context context) {
        this(context, null);
    }

    public HomePageView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public HomePageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.curIndex = 0;
        this.adapter = null;
        this.TAG = getClass().getSimpleName();
        this.context = context;
        this.homePagePresenter = new HomePagePresenter(context, this);
        initView();
        this.homePagePresenter.getSQLMachineNo(ConfigUtil.api_machine_no);
    }

    public void openShoppingCallBack(boolean status) {
        this.homePagePresenter.openShoppingCallBack(status);
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.home_small_page, this);
        ButterKnife.bind(this);
        this.inflater = LayoutInflater.from(this.context);
        this.linear1 = (LinearLayout) findViewById(R.id.ll_home_small_top);
        this.home_small_cart.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomePageView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                HomePageView.this.homePagePresenter.showCartDialog();
            }
        });
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void initData(List<GoodsDataModel> data) {
        OnMyGridView(data, 20, 5);
        showGv();
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void hideGv() {
        this.mLlDot.setVisibility(4);
        this.mPager.setVisibility(4);
    }

    public void updateCallBack(boolean status) {
        this.homePagePresenter.updateCallBack(status);
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void showGv() {
        this.mLlDot.setVisibility(0);
        this.mPager.setVisibility(0);
    }

    public void setOvalLayout() {
        LinearLayout linearLayout = this.mLlDot;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        for (int i = 0; i < this.pageCount; i++) {
            this.mLlDot.addView(this.inflater.inflate(R.layout.dot, (ViewGroup) null));
        }
        this.mPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomePageView.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
                HomePageView.this.mLlDot.getChildAt(HomePageView.this.curIndex).findViewById(R.id.tv_dot).setBackgroundResource(R.drawable.dot_normal);
                HomePageView.this.mLlDot.getChildAt(position).findViewById(R.id.tv_dot).setBackgroundResource(R.drawable.dot_selected);
                HomePageView.this.curIndex = position;
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        if (this.pageCount >= 1) {
            this.mLlDot.getChildAt(0).findViewById(R.id.tv_dot).setBackgroundResource(R.drawable.dot_selected);
        }
    }

    public void OnMyGridView(List<GoodsDataModel> list, int pagSize, int numColumns) {
        this.curIndex = 0;
        this.pageSize = pagSize;
        int size = list.size();
        double d = size;
        Double.isNaN(d);
        double d2 = this.pageSize;
        Double.isNaN(d2);
        this.pageCount = (int) Math.ceil((d * 1.0d) / d2);
        List<View> list2 = this.mPagerList;
        if (list2 == null) {
            this.mPagerList = new ArrayList();
        } else {
            list2.clear();
        }
        if (this.adapter != null) {
            this.adapter = null;
        }
        this.adapter = new HomePageRecycleAdapter[this.pageCount];
        for (int i = 0; i < this.pageCount; i++) {
            this.recyclerView = (RecyclerView) this.inflater.inflate(R.layout.home_small_recycleview, (ViewGroup) this.mPager, false);
            RecyclerView.LayoutManager layoutManager = new GridLayoutManager(this.context, 5, 1, false);
            this.recyclerView.setLayoutManager(layoutManager);
            this.adapter[i] = new HomePageRecycleAdapter(this.context, list, i, pagSize);
            this.recyclerView.setAdapter(this.adapter[i]);
            this.mPagerList.add(this.recyclerView);
            this.adapter[i].setItemClickListener(new HomePageRecycleAdapter.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomePageView.3
                @Override // en.openvem.standardv2.module.adapter.HomePageRecycleAdapter.OnItemClickListener
                public void onItemClick(int position) throws NumberFormatException {
                    HomePageView.this.homePagePresenter.showOrderCancelView(position);
                }
            });
        }
        this.mPager.setAdapter(new ViewPageAdapter(this.mPagerList));
        setOvalLayout();
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) throws NumberFormatException {
        int pos = (this.curIndex * this.pageSize) + position;
        this.homePagePresenter.showOrderCancelView(pos);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.homePagePresenter.showCart();
        Log.i(this.TAG, "onAttachedToWindow");
    }

    public void clearData() {
        this.homePagePresenter.clearData();
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Log.i(this.TAG, "onDetachedFromWindow");
    }

    public void notice() {
        this.homePagePresenter.notice();
    }

    public void notifyChanged() {
        if (this.adapter != null) {
            int i = 0;
            while (true) {
                HomePageRecycleAdapter[] homePageRecycleAdapterArr = this.adapter;
                if (i < homePageRecycleAdapterArr.length) {
                    homePageRecycleAdapterArr[i].notifyDataSetChanged();
                    i++;
                } else {
                    return;
                }
            }
        }
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void initListData(final List<CategroyDataModel> data) {
        LinearLayout linearLayout = this.linear1;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        data.size();
        int widthPixels = this.linear1.getMeasuredWidth();
        int width = widthPixels / 8;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, -1);
        for (int i = 0; i < data.size(); i++) {
            View inflate = View.inflate(this.context, R.layout.home_small_top_item, null);
            TextView linear1_textView = (TextView) inflate.findViewById(R.id.tv_home_small_top_item_name);
            TextView tv_home_small_top_item_line = (TextView) inflate.findViewById(R.id.tv_home_small_top_item_line);
            linear1_textView.setText(data.get(i).getCategory_name());
            inflate.setLayoutParams(params);
            this.linear1.addView(inflate);
            if (i == 0) {
                linear1_textView.setTextColor(Color.parseColor("#FA513A"));
                tv_home_small_top_item_line.setVisibility(0);
            }
            linear1_textView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_home_small.HomePageView.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    for (int j = 0; j < data.size(); j++) {
                        TextView lineView = (TextView) HomePageView.this.linear1.getChildAt(j).findViewById(R.id.tv_home_small_top_item_line);
                        TextView textView = (TextView) HomePageView.this.linear1.getChildAt(j).findViewById(R.id.tv_home_small_top_item_name);
                        if (v == textView) {
                            HomePageView.this.homePagePresenter.onClick_Category(j, lineView, textView);
                        } else {
                            textView.setTextColor(HomePageView.this.getResources().getColor(R.color.textColor));
                            lineView.setVisibility(8);
                        }
                    }
                }
            });
        }
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void onClick_Category_Select(TextView lineView, TextView textView) {
        textView.setTextColor(Color.parseColor("#FA513A"));
        lineView.setVisibility(0);
    }

    public void removeData() {
        SmallShoppingDialog smallShoppingDialog = this.smallShoppingDialog;
        if (smallShoppingDialog != null) {
            smallShoppingDialog.removeData();
        }
    }

    public void goToAccount() {
        ((HomeSmallActivity) this.context).addSmallAccount();
    }

    public void showOrderCancelView(List<GoodsDataModel> data, int num, String price, int is_cart) {
        ((HomeSmallActivity) this.context).showOrderCancelView(data, num, price, is_cart);
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void hideCart() {
        this.home_small_cart.setVisibility(4);
        this.mLlDot.setVisibility(0);
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void showCart() {
        this.home_small_cart.setVisibility(0);
        this.mLlDot.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void setNumAndPrice(int num, String price) {
        this.cart_home_total_num.setText(num + "");
        this.cart_price.setText("$" + price);
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void addAction(View view, Uri url) {
        ShoppingCartImageView shoppingCartAnimationView = new ShoppingCartImageView(this.context, url, this.cart_img);
        int[] position = new int[2];
        view.getLocationInWindow(position);
        shoppingCartAnimationView.setStartPosition(new Point(position[0], position[1]));
        ViewGroup rootView = (ViewGroup) ((HomeSmallActivity) this.context).getWindow().getDecorView();
        rootView.addView(shoppingCartAnimationView);
        int[] endPosition = new int[2];
        this.cart_home_total_num.getLocationInWindow(endPosition);
        shoppingCartAnimationView.setEndPosition(new Point(endPosition[0], endPosition[1]));
        shoppingCartAnimationView.startBeizerAnimation();
    }

    @Override // en.openvem.standardv2.ui.HomePageInterFace
    public void showShoppingDialog(List<GoodsDataModel> templatedata) {
        SmallShoppingDialog smallShoppingDialog = this.smallShoppingDialog;
        if (smallShoppingDialog != null) {
            smallShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
        SmallShoppingDialog smallShoppingDialog2 = new SmallShoppingDialog(this.context, templatedata);
        this.smallShoppingDialog = smallShoppingDialog2;
        smallShoppingDialog2.setCancelable(false);
        this.smallShoppingDialog.show();
    }

    public void mqttPush(String topic, String msg) {
        try {
            this.homePagePresenter.mqttUpdate(topic, msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
