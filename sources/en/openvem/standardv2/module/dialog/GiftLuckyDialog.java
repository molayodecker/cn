package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.main.activity_home_big.HomeBigActivity;
import en.openvem.standardv2.module.main.activity_home_gift.GiftActivity;
import en.openvem.standardv3.R;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class GiftLuckyDialog extends Dialog {
    private String TAG;
    private Context context;
    private List<GoodsDataModel> data;
    private TextView gift_time;
    private List<String> goods_data;
    private Handler handler;
    private int pos;
    private Random random;
    private int time;
    private Timer timer;

    static /* synthetic */ int access$310(GiftLuckyDialog x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public GiftLuckyDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.random = new Random();
        this.TAG = getClass().getSimpleName();
        this.pos = 0;
        this.context = context;
    }

    public GiftLuckyDialog(Context context, List<String> goods_data, List<GoodsDataModel> data) {
        super(context, R.style.loadingDialogStyle);
        this.random = new Random();
        this.TAG = getClass().getSimpleName();
        this.pos = 0;
        this.context = context;
        this.data = data;
        this.goods_data = goods_data;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).stop_standby();
        }
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gift_lucky_dialog);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.handler = new Handler(Looper.myLooper());
        ImageView textView = (ImageView) findViewById(R.id.gift_lucky_cancel);
        SimpleDraweeView gift_lucky_image = (SimpleDraweeView) findViewById(R.id.gift_lucky_image);
        TextView gift_lucky_code = (TextView) findViewById(R.id.gift_lucky_code);
        TextView gift_lucky_name = (TextView) findViewById(R.id.gift_lucky_name);
        int j = this.random.nextInt(this.goods_data.size());
        for (int i = 0; i < this.data.size(); i++) {
            String code = this.goods_data.get(j);
            String data_code = this.data.get(i).getCode();
            if (code.equals(data_code)) {
                this.pos = i;
            }
        }
        Uri uri = Uri.parse(this.data.get(this.pos).getImage_url());
        gift_lucky_image.setImageURI(uri);
        gift_lucky_name.setText(this.data.get(this.pos).getGoods_name());
        String code2 = this.context.getString(R.string.gift_lucky_code);
        gift_lucky_code.setText(code2);
        this.gift_time = (TextView) findViewById(R.id.gift_lucky_time);
        textView.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftLuckyDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GiftLuckyDialog.this.dismiss();
            }
        });
        TextView gift_lucky_buy = (TextView) findViewById(R.id.gift_lucky_buy);
        gift_lucky_buy.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.GiftLuckyDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                GiftLuckyDialog.this.dismiss();
                if (GiftLuckyDialog.this.context instanceof HomeBigActivity) {
                    ((HomeBigActivity) GiftLuckyDialog.this.context).showPayDialog(GiftLuckyDialog.this.data, GiftLuckyDialog.this.pos);
                } else if (GiftLuckyDialog.this.context instanceof GiftActivity) {
                    ((GiftActivity) GiftLuckyDialog.this.context).showPayDialog(GiftLuckyDialog.this.data, GiftLuckyDialog.this.pos);
                }
            }
        });
        startTimer();
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Context context = this.context;
        if (context instanceof HomeBigActivity) {
            ((HomeBigActivity) context).restart_standby();
        }
        Log.e(this.TAG, "dismiss");
    }

    private void startTimer() {
        this.time = 120;
        this.gift_time.setText(this.time + "秒");
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.dialog.GiftLuckyDialog.3
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                GiftLuckyDialog.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.GiftLuckyDialog.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (GiftLuckyDialog.this.time < 0) {
                            GiftLuckyDialog.this.dismiss();
                            if (GiftLuckyDialog.this.timer != null) {
                                GiftLuckyDialog.this.timer.cancel();
                                GiftLuckyDialog.this.timer = null;
                            }
                        }
                        GiftLuckyDialog.this.gift_time.setText(GiftLuckyDialog.this.time + "秒");
                        GiftLuckyDialog.access$310(GiftLuckyDialog.this);
                    }
                });
            }
        }, 1000L, 1000L);
    }
}
