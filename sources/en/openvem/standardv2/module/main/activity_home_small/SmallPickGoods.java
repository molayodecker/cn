package en.openvem.standardv2.module.main.activity_home_small;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.presenter.SmallPickGoodsPresrenCmpl;
import en.openvem.standardv2.ui.SmallPickGoodsView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;

/* loaded from: classes3.dex */
public class SmallPickGoods extends LinearLayout implements View.OnClickListener, SmallPickGoodsView {
    private String TAG;
    Context context;
    private String resultText;
    SmallAccountPickgoods smallAccountPickgoods;
    private SmallPickGoodsPresrenCmpl smallPickGoodsPresrenCmpl;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f10tv;
    private int[] tvId;
    private TextView tv_pickgoods_0;
    private TextView tv_pickgoods_1;
    private TextView tv_pickgoods_2;
    private TextView tv_pickgoods_3;
    private TextView tv_pickgoods_4;
    private TextView tv_pickgoods_5;
    private TextView tv_pickgoods_6;
    private TextView tv_pickgoods_7;
    private TextView tv_pickgoods_8;
    private TextView tv_pickgoods_9;
    private LinearLayout tv_pickgoods_cancel;
    private TextView tv_pickgoods_show;
    private TextView tv_pickgoods_sure;

    public SmallPickGoods(Context context) throws IOException {
        this(context, null);
        this.context = context;
        this.smallPickGoodsPresrenCmpl = new SmallPickGoodsPresrenCmpl(this);
        initView();
        initId();
        initOnclick();
    }

    public SmallPickGoods(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmallPickGoods(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = "SmallPickGoods";
        this.f10tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.small_pickgoods_0, R.id.small_pickgoods_1, R.id.small_pickgoods_2, R.id.small_pickgoods_3, R.id.small_pickgoods_4, R.id.small_pickgoods_5, R.id.small_pickgoods_6, R.id.small_pickgoods_7, R.id.small_pickgoods_8, R.id.small_pickgoods_9, R.id.small_pickgoods_sure};
        this.resultText = "";
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.small_content_pickupgoods, this);
        this.smallAccountPickgoods = new SmallAccountPickgoods(this.context);
        TextView small_pick_code = (TextView) findViewById(R.id.small_pick_code);
        String puck_code = Language.getProperties_3("pickup_code_" + ConfigUtil.select_Language);
        small_pick_code.setText(puck_code);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws IOException {
        switch (v.getId()) {
            case R.id.small_pickgoods_0 /* 2131297353 */:
                addNumber(0);
                break;
            case R.id.small_pickgoods_1 /* 2131297354 */:
                addNumber(1);
                break;
            case R.id.small_pickgoods_2 /* 2131297355 */:
                addNumber(2);
                break;
            case R.id.small_pickgoods_3 /* 2131297356 */:
                addNumber(3);
                break;
            case R.id.small_pickgoods_4 /* 2131297357 */:
                addNumber(4);
                break;
            case R.id.small_pickgoods_5 /* 2131297358 */:
                addNumber(5);
                break;
            case R.id.small_pickgoods_6 /* 2131297359 */:
                addNumber(6);
                break;
            case R.id.small_pickgoods_7 /* 2131297360 */:
                addNumber(7);
                break;
            case R.id.small_pickgoods_8 /* 2131297361 */:
                addNumber(8);
                break;
            case R.id.small_pickgoods_9 /* 2131297362 */:
                addNumber(9);
                break;
            case R.id.small_pickgoods_cancel /* 2131297363 */:
                backSpoace();
                break;
            case R.id.small_pickgoods_sure /* 2131297365 */:
                String code = this.tv_pickgoods_show.getText().toString();
                Log.e("code", code);
                String msg = Language.getProperties_3("enter_code_" + ConfigUtil.select_Language);
                if (code.equals("") || code.equals(msg)) {
                    this.tv_pickgoods_show.setText(msg);
                    this.resultText = "";
                    ToastUtil.showToast(this.context, msg);
                    break;
                } else if (code.length() < 6) {
                    String msg_error = Language.getProperties_3("pick_error_less_6_" + ConfigUtil.select_Language);
                    ToastUtil.showToast(this.context, msg_error);
                    break;
                } else {
                    this.smallPickGoodsPresrenCmpl.getPickupData(code);
                    break;
                }
                break;
        }
    }

    public void initId() throws IOException {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f10tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                if (i == 10) {
                    String sure = Language.getProperties_3("sure_" + ConfigUtil.select_Language);
                    this.f10tv[i].setText(sure);
                }
                i++;
            } else {
                this.tv_pickgoods_cancel = (LinearLayout) findViewById(R.id.small_pickgoods_cancel);
                this.tv_pickgoods_show = (TextView) findViewById(R.id.small_pickgoods_show);
                String enter_code = Language.getProperties_3("enter_code_" + ConfigUtil.select_Language);
                this.tv_pickgoods_show.setText(enter_code);
                return;
            }
        }
    }

    public void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f10tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.tv_pickgoods_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    public void backSpoace() throws IOException {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        if (this.resultText.length() >= 1) {
            this.tv_pickgoods_show.setText(this.resultText);
            return;
        }
        String msg = Language.getProperties_3("enter_code_" + ConfigUtil.select_Language);
        this.tv_pickgoods_show.setText(msg);
    }

    public void addNumber(int num) throws IOException {
        if (this.resultText.length() < 13) {
            String str = this.resultText + num;
            this.resultText = str;
            this.tv_pickgoods_show.setText(str);
            return;
        }
        String msg = Language.getProperties_3("pick_error_less_12_" + ConfigUtil.select_Language);
        ToastUtil.showToast(this.context, msg);
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public void showPickGoods(List<GoodsDataModel> data, int order_id, String order_no, String pickup_code) {
        this.smallAccountPickgoods.initData(data, order_id, order_no, pickup_code);
        ((HomeSmallActivity) this.context).addContentView(this.smallAccountPickgoods);
        ((HomeSmallActivity) this.context).hideButtomView();
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public List<GoodsDataModel> selectGoods(String code, int boxId, int goods_num, List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this.context);
        List<GoodsDataModel> list2 = installDataSql.getPickUpDat(code, boxId, goods_num, list);
        installDataSql.Close();
        return list2;
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() throws IOException {
        super.onAttachedToWindow();
        String msg = Language.getProperties_3("enter_code_" + ConfigUtil.select_Language);
        this.tv_pickgoods_show.setText(msg);
        this.resultText = "";
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }
}
