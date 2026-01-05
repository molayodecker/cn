package en.openvem.standardv2.module.waimaov3;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimao.WaimaoAccountPickgoods;
import en.openvem.standardv2.presenter.SmallPickGoodsPresrenCmpl;
import en.openvem.standardv2.ui.SmallPickGoodsView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;

/* loaded from: classes3.dex */
public class WaimaoV3KeyCode extends LinearLayout implements View.OnClickListener, SmallPickGoodsView {
    private String TAG;
    Context context;
    private String resultText;
    public SmallPickGoodsPresrenCmpl smallPickGoodsPresrenCmpl;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f14tv;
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
    public TextView tv_pickgoods_show;
    private TextView tv_pickgoods_sure;
    WaimaoAccountPickgoods waimaoAccountPickgoods;
    private ConstraintLayout waimao_settlement_exit;
    private TextView waimaov3_back;

    public WaimaoV3KeyCode(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public WaimaoV3KeyCode(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WaimaoV3KeyCode(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.f14tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.waimao_pick_up_goods_0, R.id.waimao_pick_up_goods_1, R.id.waimao_pick_up_goods_2, R.id.waimao_pick_up_goods_3, R.id.waimao_pick_up_goods_4, R.id.waimao_pick_up_goods_5, R.id.waimao_pick_up_goods_6, R.id.waimao_pick_up_goods_7, R.id.waimao_pick_up_goods_8, R.id.waimao_pick_up_goods_9, R.id.waimao_pick_up_goods_sure};
        this.resultText = "";
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.waimaov3_keycode, this);
        this.waimaov3_back = (TextView) findViewById(R.id.waimaov3_back);
        ConstraintLayout constraintLayout = (ConstraintLayout) findViewById(R.id.waimao_settlement_exit);
        this.waimao_settlement_exit = constraintLayout;
        constraintLayout.setOnClickListener(this);
        this.smallPickGoodsPresrenCmpl = new SmallPickGoodsPresrenCmpl(this);
        initId();
        this.waimaoAccountPickgoods = new WaimaoAccountPickgoods(this.context);
        initOnclick();
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public void showPickGoods(List<GoodsDataModel> data, int order_id, String order_no, String pickup_code) {
        this.waimaoAccountPickgoods.initData(data, order_id, order_no, pickup_code);
        ((WaimaoV3Activity) this.context).addContentView(this.waimaoAccountPickgoods);
        ((WaimaoV3Activity) this.context).hideButtomView();
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public List<GoodsDataModel> selectGoods(String code, int boxId, int goods_num, List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this.context);
        List<GoodsDataModel> list2 = installDataSql.getPickUpDat(code, boxId, goods_num, list);
        installDataSql.Close();
        return list2;
    }

    @Override // en.openvem.standardv2.ui.SmallPickGoodsView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    public void pick() {
        String code = this.tv_pickgoods_show.getText().toString();
        Log.e("code", code);
        String msg = Language.getProperties_new("enter_code_" + ConfigUtil.select_Language);
        if (code.equals("") || code.equals(msg)) {
            this.tv_pickgoods_show.setText(msg);
            this.resultText = "";
            ToastUtil.showToast(this.context, msg);
        } else {
            if (code.length() < 6) {
                String msg_error = Language.getProperties_new("pick_error_less_6_" + ConfigUtil.select_Language);
                ToastUtil.showToast(this.context, msg_error);
                return;
            }
            this.smallPickGoodsPresrenCmpl.getPickupData(code);
        }
    }

    public void initId() throws IOException {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f14tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                if (i == 10) {
                    String sure = Language.getProperties_new("sure_" + ConfigUtil.select_Language);
                    this.f14tv[i].setText(sure);
                }
                i++;
            } else {
                this.tv_pickgoods_cancel = (LinearLayout) findViewById(R.id.waimao_pick_up_goods_cancel);
                this.tv_pickgoods_show = (TextView) findViewById(R.id.waimao_pick_up_goods_input);
                return;
            }
        }
    }

    public void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f14tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.tv_pickgoods_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    public void updateView() throws IOException {
        String msg = Language.getProperties_new("pick_up_code_" + ConfigUtil.select_Language);
        this.tv_pickgoods_show.setText(msg);
        String back_one_ = Language.getProperties_new("back_one_" + ConfigUtil.select_Language);
        this.waimaov3_back.setText(back_one_);
        String sure = Language.getProperties_new("sure_" + ConfigUtil.select_Language);
        this.f14tv[10].setText(sure);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() throws IOException {
        super.onAttachedToWindow();
        updateView();
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.resultText = "";
        Log.e(this.TAG, "onDetachedFromWindow");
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
        String msg = Language.getProperties_new("pick_up_code_" + ConfigUtil.select_Language);
        this.tv_pickgoods_show.setText(msg);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) throws IOException {
        switch (view.getId()) {
            case R.id.waimao_pick_up_goods_0 /* 2131297717 */:
                addNumber(0);
                break;
            case R.id.waimao_pick_up_goods_1 /* 2131297718 */:
                addNumber(1);
                break;
            case R.id.waimao_pick_up_goods_2 /* 2131297719 */:
                addNumber(2);
                break;
            case R.id.waimao_pick_up_goods_3 /* 2131297720 */:
                addNumber(3);
                break;
            case R.id.waimao_pick_up_goods_4 /* 2131297721 */:
                addNumber(4);
                break;
            case R.id.waimao_pick_up_goods_5 /* 2131297722 */:
                addNumber(5);
                break;
            case R.id.waimao_pick_up_goods_6 /* 2131297723 */:
                addNumber(6);
                break;
            case R.id.waimao_pick_up_goods_7 /* 2131297724 */:
                addNumber(7);
                break;
            case R.id.waimao_pick_up_goods_8 /* 2131297725 */:
                addNumber(8);
                break;
            case R.id.waimao_pick_up_goods_9 /* 2131297726 */:
                addNumber(9);
                break;
            case R.id.waimao_pick_up_goods_cancel /* 2131297727 */:
                backSpoace();
                break;
            case R.id.waimao_pick_up_goods_sure /* 2131297730 */:
                pick();
                break;
            case R.id.waimao_settlement_exit /* 2131297747 */:
                Context context = this.context;
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).addContentView(((WaimaoV3Activity) context).waimaoHome);
                    break;
                }
                break;
        }
    }

    public void addNumber(int num) throws IOException {
        if (this.resultText.length() < 13) {
            String str = this.resultText + num;
            this.resultText = str;
            this.tv_pickgoods_show.setText(str);
            return;
        }
        String msg = Language.getProperties_new("pick_error_less_12_" + ConfigUtil.select_Language);
        ToastUtil.showToast(this.context, msg);
    }
}
