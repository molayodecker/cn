package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv3.R;
import java.util.List;
import passport.tw.com.util.PassUtil;

/* loaded from: classes3.dex */
public class AgeReminderDialog extends Dialog {
    private String TAG;
    boolean cart_status;
    private Context context;
    private ImageView dialog_age_image;
    private TextView dialog_age_msg1;
    private TextView dialog_age_msg2;
    private TextView dialog_age_msg3;
    private TextView dialog_age_no;
    private ConstraintLayout dialog_age_no_c;
    private TextView dialog_age_title;
    private TextView dialog_age_yes;
    private ConstraintLayout dialog_age_yes_c;
    private int pos;
    private View view;

    public int getPos() {
        return this.pos;
    }

    public void setPos(int pos, View view, boolean cart_status) {
        this.pos = pos;
        this.view = view;
        this.cart_status = cart_status;
    }

    public void setPos(int pos) {
        this.pos = pos;
    }

    public AgeReminderDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
        initLanguageView();
    }

    public AgeReminderDialog(Context context) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
        initLanguageView();
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(this.TAG, "onCreate");
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        super.dismiss();
        Log.e(this.TAG, "dismiss");
    }

    public void initView() {
        setContentView(R.layout.dialog_age_reminder);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_yes = (TextView) findViewById(R.id.dialog_age_yes);
        this.dialog_age_no = (TextView) findViewById(R.id.dialog_age_no);
        this.dialog_age_yes_c = (ConstraintLayout) findViewById(R.id.dialog_age_yes_c);
        this.dialog_age_no_c = (ConstraintLayout) findViewById(R.id.dialog_age_no_c);
        this.dialog_age_msg2 = (TextView) findViewById(R.id.dialog_age_msg2);
        this.dialog_age_msg1 = (TextView) findViewById(R.id.dialog_age_msg1);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.dialog_age_msg3 = (TextView) findViewById(R.id.dialog_age_msg3);
        this.dialog_age_yes_c.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.AgeReminderDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (!(AgeReminderDialog.this.context instanceof WaimaoV3Activity)) {
                    if (AgeReminderDialog.this.context instanceof SmokeWaimaoV3Activity) {
                        if (!AgeReminderDialog.this.cart_status) {
                            ((SmokeWaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.waimaoHomePresenter.showBuyDialog(AgeReminderDialog.this.pos);
                        } else if (AgeReminderDialog.this.pos == -1) {
                            ((SmokeWaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.Cart_VerifyAge_callback();
                        } else {
                            ((SmokeWaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.waimaoHomePresenter.addWaiMao(AgeReminderDialog.this.pos, AgeReminderDialog.this.view);
                        }
                    }
                } else if (!AgeReminderDialog.this.cart_status) {
                    ((WaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.waimaoHomePresenter.showBuyDialog(AgeReminderDialog.this.pos);
                } else if (AgeReminderDialog.this.pos == -1) {
                    ((WaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.Cart_VerifyAge_callback();
                } else {
                    ((WaimaoV3Activity) AgeReminderDialog.this.context).waimaoHome.waimaoHomePresenter.addWaiMao(AgeReminderDialog.this.pos, AgeReminderDialog.this.view);
                }
                AgeReminderDialog.this.dismiss();
            }
        });
        this.dialog_age_image = (ImageView) findViewById(R.id.dialog_age_image);
        this.dialog_age_no_c.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.AgeReminderDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AgeReminderDialog.this.dismiss();
            }
        });
    }

    public void initLanguageView() {
        int imageId;
        String age_msg2_;
        String age_msg3_;
        String age_yes_;
        String age_no_;
        String age_title_ = Language.getProperties_new("age_reminder_title_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(age_title_);
        String age_msg1_ = Language.getProperties_new("age_reminder_msg1_" + ConfigUtil.select_Language);
        this.dialog_age_msg1.setText(age_msg1_);
        String litAge = PassUtil.getInstance().litAge;
        if (TextUtils.isEmpty(litAge)) {
            return;
        }
        imageId = R.mipmap.age_reminder21;
        switch (litAge) {
            case "15":
                age_msg2_ = Language.getProperties_new("age15_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age15_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age15_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age15_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder15;
                break;
            case "16":
                age_msg2_ = Language.getProperties_new("age16_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age16_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age16_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age16_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder16;
                break;
            case "17":
                age_msg2_ = Language.getProperties_new("age17_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age17_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age17_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age17_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder17;
                break;
            case "18":
                age_msg2_ = Language.getProperties_new("age_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder18;
                break;
            case "19":
                age_msg2_ = Language.getProperties_new("age19_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age19_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age19_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age19_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder19;
                break;
            case "20":
                age_msg2_ = Language.getProperties_new("age20_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age20_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age20_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age20_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder20;
                break;
            case "22":
                age_msg2_ = Language.getProperties_new("age22_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age22_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age22_reminder_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age22_reminder_no_" + ConfigUtil.select_Language);
                imageId = R.mipmap.age_reminder22;
                break;
            default:
                age_msg2_ = Language.getProperties_new("age21_reminder_msg2_" + ConfigUtil.select_Language);
                age_msg3_ = Language.getProperties_new("age21_reminder_msg3_" + ConfigUtil.select_Language);
                age_yes_ = Language.getProperties_new("age_reminder21_yes_" + ConfigUtil.select_Language);
                age_no_ = Language.getProperties_new("age_reminder21_no_" + ConfigUtil.select_Language);
                break;
        }
        this.dialog_age_msg2.setText(age_msg2_);
        this.dialog_age_image.setImageResource(imageId);
        this.dialog_age_yes.setText(age_yes_);
        this.dialog_age_no.setText(age_no_);
        this.dialog_age_msg3.setText(age_msg3_);
    }
}
