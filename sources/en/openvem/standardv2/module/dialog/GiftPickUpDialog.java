package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.AccountListViewAdapter;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.presenter.PickUpDialogPresentCmpl;
import en.openvem.standardv2.ui.PickUpDialogView;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONException;

/* loaded from: classes3.dex */
public class GiftPickUpDialog extends Dialog implements View.OnClickListener, PickUpDialogView {
    private Context context;
    private ImageView deliver_imageview;
    private TextView deliver_text;
    private TextView gift_time;
    private Handler handler;
    private PickUpDialogPresentCmpl pickUpDialogPresentCmpl;
    private ConstraintLayout pickuo_deliver_status;
    private String pickup_code;
    private ConstraintLayout pickup_dialog_list_show;
    private ConstraintLayout pickup_dialog_show;
    private String resultText;
    private int time;
    private Timer timer;

    /* renamed from: tv, reason: collision with root package name */
    private TextView[] f6tv;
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

    static /* synthetic */ int access$010(GiftPickUpDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public GiftPickUpDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.resultText = "";
        this.f6tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.tv_pickgoods_0, R.id.tv_pickgoods_1, R.id.tv_pickgoods_2, R.id.tv_pickgoods_3, R.id.tv_pickgoods_4, R.id.tv_pickgoods_5, R.id.tv_pickgoods_6, R.id.tv_pickgoods_7, R.id.tv_pickgoods_8, R.id.tv_pickgoods_9, R.id.tv_pickgoods_sure};
        this.pickup_code = "";
        this.context = context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).stop_standby();
        }
    }

    public GiftPickUpDialog(Context context, Map<String, Object> data) {
        super(context, R.style.loadingDialogStyle);
        this.resultText = "";
        this.f6tv = new TextView[]{this.tv_pickgoods_0, this.tv_pickgoods_1, this.tv_pickgoods_2, this.tv_pickgoods_3, this.tv_pickgoods_4, this.tv_pickgoods_5, this.tv_pickgoods_6, this.tv_pickgoods_7, this.tv_pickgoods_8, this.tv_pickgoods_9, this.tv_pickgoods_sure};
        this.tvId = new int[]{R.id.tv_pickgoods_0, R.id.tv_pickgoods_1, R.id.tv_pickgoods_2, R.id.tv_pickgoods_3, R.id.tv_pickgoods_4, R.id.tv_pickgoods_5, R.id.tv_pickgoods_6, R.id.tv_pickgoods_7, R.id.tv_pickgoods_8, R.id.tv_pickgoods_9, R.id.tv_pickgoods_sure};
        this.pickup_code = "";
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gift_pick_dialog);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        PickUpDialogPresentCmpl pickUpDialogPresentCmpl = new PickUpDialogPresentCmpl(this, this.context);
        this.pickUpDialogPresentCmpl = pickUpDialogPresentCmpl;
        pickUpDialogPresentCmpl.setCommandCallBack(true);
        ImageView gift_cancel = (ImageView) findViewById(R.id.gift_cancel);
        gift_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftPickUpDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GiftPickUpDialog.this.dismiss();
            }
        });
        initId();
        initOnclick();
        startTimer();
        Log.e("GiftPickUpDialog", "onCreate");
    }

    private void startTimer() {
        this.time = 120;
        this.gift_time.setText(this.time + "s");
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.GiftPickUpDialog.2
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftPickUpDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.GiftPickUpDialog.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (GiftPickUpDialog.this.time < 0) {
                            GiftPickUpDialog.this.dismiss();
                            if (GiftPickUpDialog.this.timer != null) {
                                GiftPickUpDialog.this.timer.cancel();
                                GiftPickUpDialog.this.timer = null;
                            }
                        }
                        GiftPickUpDialog.this.gift_time.setText(GiftPickUpDialog.this.time + "s");
                        GiftPickUpDialog.access$010(GiftPickUpDialog.this);
                    }
                });
            }
        }, 1000L, 1000L);
    }

    @Override // android.app.Dialog, android.content.DialogInterface, en.openvem.standardv2.ui.PickUpDialogView
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        this.pickUpDialogPresentCmpl.stopTimer();
        this.pickUpDialogPresentCmpl.clear();
        this.pickUpDialogPresentCmpl.listClear(true);
        this.pickUpDialogPresentCmpl.setCommandCallBack(false);
        Context context = this.context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).restart_standby();
        }
        Log.e("GiftPickUpDialog", "dismiss");
    }

    private void initId() {
        this.handler = new Handler(Looper.myLooper());
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f6tv;
            if (i < textViewArr.length) {
                textViewArr[i] = (TextView) findViewById(this.tvId[i]);
                i++;
            } else {
                this.tv_pickgoods_cancel = (LinearLayout) findViewById(R.id.tv_pickgoods_cancel);
                this.tv_pickgoods_show = (TextView) findViewById(R.id.tv_pickgoods_show);
                this.gift_time = (TextView) findViewById(R.id.gift_time);
                this.pickuo_deliver_status = (ConstraintLayout) findViewById(R.id.gift_pick_deliver_status_dialog);
                this.pickup_dialog_show = (ConstraintLayout) findViewById(R.id.gift_pickup_dialog);
                this.pickup_dialog_list_show = (ConstraintLayout) findViewById(R.id.gift_pick_up_dialog);
                this.deliver_imageview = (ImageView) this.pickuo_deliver_status.findViewById(R.id.gift_deliver_imageView);
                this.deliver_text = (TextView) this.pickuo_deliver_status.findViewById(R.id.gift_deliver_text);
                TextView pickup_dialog_sure = (TextView) findViewById(R.id.pickup_dialog_sure);
                pickup_dialog_sure.setOnClickListener(this);
                TextView pickup_dialog_cancel = (TextView) findViewById(R.id.pickup_dialog_cancel);
                pickup_dialog_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    private void initOnclick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.f6tv;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.tv_pickgoods_cancel.setOnClickListener(this);
                return;
            }
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) throws JSONException {
        switch (v.getId()) {
            case R.id.pickup_dialog_cancel /* 2131297161 */:
                dismiss();
                break;
            case R.id.pickup_dialog_sure /* 2131297162 */:
                if (!TextUtils.isEmpty(this.pickup_code)) {
                    PostUtil.postPickup(this.pickup_code);
                }
                this.pickUpDialogPresentCmpl.startTimer();
                this.pickUpDialogPresentCmpl.pickUpOrder();
                break;
            case R.id.tv_pickgoods_0 /* 2131297544 */:
                addNumber(0);
                break;
            case R.id.tv_pickgoods_1 /* 2131297545 */:
                addNumber(1);
                break;
            case R.id.tv_pickgoods_2 /* 2131297546 */:
                addNumber(2);
                break;
            case R.id.tv_pickgoods_3 /* 2131297547 */:
                addNumber(3);
                break;
            case R.id.tv_pickgoods_4 /* 2131297548 */:
                addNumber(4);
                break;
            case R.id.tv_pickgoods_5 /* 2131297549 */:
                addNumber(5);
                break;
            case R.id.tv_pickgoods_6 /* 2131297550 */:
                addNumber(6);
                break;
            case R.id.tv_pickgoods_7 /* 2131297551 */:
                addNumber(7);
                break;
            case R.id.tv_pickgoods_8 /* 2131297552 */:
                addNumber(8);
                break;
            case R.id.tv_pickgoods_9 /* 2131297553 */:
                addNumber(9);
                break;
            case R.id.tv_pickgoods_cancel /* 2131297554 */:
                backSpoace();
                break;
            case R.id.tv_pickgoods_sure /* 2131297556 */:
                String string = this.tv_pickgoods_show.getText().toString();
                this.pickup_code = string;
                Log.e("code", string);
                if (this.pickup_code.equals("") || this.pickup_code.equals("请输入取货码")) {
                    this.tv_pickgoods_show.setText("请输入取货码");
                    this.resultText = "";
                    ToastUtil.showToast(this.context, "请输入取货码");
                    break;
                } else if (this.pickup_code.length() < 6) {
                    ToastUtil.showToast(this.context, "取货码不能小于6位");
                    break;
                } else {
                    this.pickUpDialogPresentCmpl.getPickUpData(this.pickup_code);
                    break;
                }
                break;
        }
    }

    private void backSpoace() {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        if (this.resultText.length() >= 1) {
            this.tv_pickgoods_show.setText(this.resultText);
        } else {
            this.tv_pickgoods_show.setText(this.context.getResources().getText(R.string.pickgoods_pickup_goodscode));
        }
    }

    private void addNumber(int num) {
        if (this.resultText.length() < 13) {
            String str = this.resultText + num;
            this.resultText = str;
            this.tv_pickgoods_show.setText(str);
            return;
        }
        ToastUtil.showToast(this.context, "取货码不能超过12位");
    }

    @Override // en.openvem.standardv2.ui.PickUpDialogView
    public void showPickUpDialog() {
        this.pickuo_deliver_status.setVisibility(8);
        this.pickup_dialog_show.setVisibility(0);
        this.pickup_dialog_list_show.setVisibility(8);
    }

    @Override // en.openvem.standardv2.ui.PickUpDialogView
    public void showPickUpDialogList(List<GoodsDataModel> list) {
        this.pickuo_deliver_status.setVisibility(8);
        this.pickup_dialog_show.setVisibility(8);
        this.pickup_dialog_list_show.setVisibility(0);
        ListView listView = (ListView) this.pickup_dialog_list_show.findViewById(R.id.gift_pick__listView);
        listView.setAdapter((ListAdapter) new AccountListViewAdapter(this.context, list));
    }

    @Override // en.openvem.standardv2.ui.PickUpDialogView
    public void showPickuoDeliverStatus(int imageId, String msg) {
        this.pickuo_deliver_status.setVisibility(0);
        this.pickup_dialog_show.setVisibility(8);
        this.pickup_dialog_list_show.setVisibility(8);
        this.deliver_imageview.setImageResource(imageId);
        this.deliver_text.setText(msg);
    }

    @Override // en.openvem.standardv2.ui.PickUpDialogView
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }
}
