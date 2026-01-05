package en.openvem.standardv2.module.waimaov3_smoke.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.ui.AgeUtil;
import en.openvem.standardv2.utils.ViewUtil;
import en.openvem.standardv3.R;
import java.util.List;
import passport.tw.com.util.PassUtil;

/* loaded from: classes3.dex */
public class SmokeAgeDialog extends Dialog {
    private String TAG;
    private boolean cart_status;
    private Context context;
    private ImageView dialog_age_image;
    private TextView dialog_age_msg1;
    private TextView dialog_age_msg2;
    private TextView dialog_age_no;
    private TextView dialog_age_title;
    private TextView dialog_age_yes;
    private int pos;
    private View view;

    public int getPos() {
        return this.pos;
    }

    public void setPos(int pos, View view, boolean cart_status) {
        this.pos = pos;
        this.cart_status = cart_status;
        this.view = view;
    }

    public SmokeAgeDialog(Context context, int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        super(context, R.style.loadingDialogStyle);
        this.TAG = getClass().getSimpleName();
        this.context = context;
        initView();
        initLanguageView();
    }

    public SmokeAgeDialog(Context context) {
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
        setContentView(R.layout.smoke_dialog_age);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.dialog_age_yes = (TextView) findViewById(R.id.dialog_age_yes);
        this.dialog_age_no = (TextView) findViewById(R.id.dialog_age_no);
        this.dialog_age_msg2 = (TextView) findViewById(R.id.dialog_age_msg2);
        this.dialog_age_msg1 = (TextView) findViewById(R.id.dialog_age_msg1);
        this.dialog_age_title = (TextView) findViewById(R.id.dialog_age_title);
        this.dialog_age_yes.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeDialog.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (SmokeAgeDialog.this.context instanceof SmokeWaimaoV3Activity) {
                    if (!SmokeAgeDialog.this.cart_status) {
                        ((SmokeWaimaoV3Activity) SmokeAgeDialog.this.context).waimaoHome.waimaoHomePresenter.showBuyDialog(SmokeAgeDialog.this.pos);
                    } else if (SmokeAgeDialog.this.pos == -1) {
                        ((SmokeWaimaoV3Activity) SmokeAgeDialog.this.context).waimaoHome.Cart_VerifyAge_callback();
                    } else {
                        ((SmokeWaimaoV3Activity) SmokeAgeDialog.this.context).waimaoHome.waimaoHomePresenter.addWaiMao(SmokeAgeDialog.this.pos, SmokeAgeDialog.this.view);
                    }
                }
                AgeUtil.getInstance().age_time = System.currentTimeMillis();
                SmokeAgeDialog.this.dismiss();
            }
        });
        this.dialog_age_image = (ImageView) findViewById(R.id.dialog_age_image);
        this.dialog_age_no.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeDialog.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SmokeAgeDialog.this.dismiss();
            }
        });
        ViewUtil.setTextViewStyles(this.dialog_age_no);
        ViewUtil.setTextViewStyles(this.dialog_age_yes);
    }

    public void initLanguageView() {
        String age_yes_ = Language.getProperties_new("age_yes_" + ConfigUtil.select_Language);
        this.dialog_age_yes.setText(age_yes_);
        String age_no_ = Language.getProperties_new("age_no_" + ConfigUtil.select_Language);
        this.dialog_age_no.setText(age_no_);
        String age_title_ = Language.getProperties_new("age_title_" + ConfigUtil.select_Language);
        this.dialog_age_title.setText(age_title_);
        String litAge = PassUtil.getInstance().litAge;
        String age21_msg1_ = "";
        String age21_msg2_ = "";
        int image_id = R.mipmap.smoke_age21;
        if (!TextUtils.isEmpty(litAge)) {
            switch (litAge) {
                case "15":
                    age21_msg1_ = Language.getProperties_new("age15_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age15_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age15;
                    break;
                case "16":
                    age21_msg1_ = Language.getProperties_new("age16_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age16_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age16;
                    break;
                case "17":
                    age21_msg1_ = Language.getProperties_new("age17_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age17_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age17;
                    break;
                case "18":
                    age21_msg1_ = Language.getProperties_new("age_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age18;
                    break;
                case "19":
                    age21_msg1_ = Language.getProperties_new("age19_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age19_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age19;
                    break;
                case "20":
                    age21_msg1_ = Language.getProperties_new("age20_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age20_msg2_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age20;
                    break;
                case "22":
                    age21_msg1_ = Language.getProperties_new("age16_msg22_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age16_msg22_" + ConfigUtil.select_Language);
                    image_id = R.mipmap.smoke_age22;
                    break;
                default:
                    age21_msg1_ = Language.getProperties_new("age21_msg1_" + ConfigUtil.select_Language);
                    age21_msg2_ = Language.getProperties_new("age21_msg2_" + ConfigUtil.select_Language);
                    break;
            }
        }
        this.dialog_age_msg1.setText(age21_msg1_);
        this.dialog_age_msg2.setText(age21_msg2_);
        this.dialog_age_image.setImageResource(image_id);
    }
}
