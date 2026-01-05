package en.openvem.standardv2.module.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.crash.CrashHandler;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class NummericeKeypadDialog extends Dialog {
    private Context context;
    private TextView dialog_reboot_cancel;
    private TextView dialog_reboot_sure;
    private Runnable dismissRunnable;
    private Handler handler;
    private StringBuilder inputBuffer;
    public TextView inputTextView;
    private boolean isSelectData;
    private List<GoodsDataModel> list;
    private TextView text;

    public NummericeKeypadDialog(Context context) {
        super(context);
        this.inputBuffer = new StringBuilder();
        this.handler = new Handler();
        this.isSelectData = false;
        this.context = context;
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) throws IOException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_numeric_keypad);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        this.inputTextView = (TextView) findViewById(R.id.inputTextView);
        this.dialog_reboot_sure = (TextView) findViewById(R.id.dialog_reboot_sure);
        this.dialog_reboot_cancel = (TextView) findViewById(R.id.dialog_reboot_cancel);
        this.text = (TextView) findViewById(R.id.text);
        String productnumber_ = Language.getProperties_new("productnumber_" + ConfigUtil.select_Language);
        this.text.setText(productnumber_ + " : ");
        this.dialog_reboot_cancel.setText(Language.getProperties_new("yedpay_pay_cancel_yes_" + ConfigUtil.select_Language));
        this.dialog_reboot_sure.setText(Language.getProperties_new("yedpay_pay_confirm_" + ConfigUtil.select_Language));
        this.inputTextView.setFocusable(true);
        this.inputTextView.setFocusableInTouchMode(true);
        this.inputTextView.requestFocus();
        this.inputTextView.setOnKeyListener(new View.OnKeyListener() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$NummericeKeypadDialog$_JT9bu5pdInhE7AkIBG5NVyGbLQ
            @Override // android.view.View.OnKeyListener
            public final boolean onKey(View view, int i, KeyEvent keyEvent) {
                return this.f$0.lambda$onCreate$0$NummericeKeypadDialog(view, i, keyEvent);
            }
        });
        this.dialog_reboot_sure.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$NummericeKeypadDialog$Y1asVElhGezYeuoGvkYRRxpkicA
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$1$NummericeKeypadDialog(view);
            }
        });
        this.dialog_reboot_cancel.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$NummericeKeypadDialog$Xt-dDhxF0IhOBX6lWb-PLMS1uSc
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$onCreate$2$NummericeKeypadDialog(view);
            }
        });
        this.dismissRunnable = new Runnable() { // from class: en.openvem.standardv2.module.dialog.-$$Lambda$TK0nrWrDp3HwK5gPqE5BqtSrT1c
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.confirmInput();
            }
        };
        resetDismissTimer();
    }

    public /* synthetic */ boolean lambda$onCreate$0$NummericeKeypadDialog(View v, int keyCode, KeyEvent event) {
        if (event.getAction() == 0) {
            if (keyCode >= 7 && keyCode <= 16) {
                if (this.inputBuffer.length() < 3) {
                    char number = (char) ((keyCode + 48) - 7);
                    this.inputBuffer.append(number);
                    updateInputView();
                    resetDismissTimer();
                }
                return true;
            }
            if (keyCode == 21 || keyCode == 67) {
                if (this.inputBuffer.length() > 0) {
                    StringBuilder sb = this.inputBuffer;
                    sb.deleteCharAt(sb.length() - 1);
                    updateInputView();
                    resetDismissTimer();
                }
                return true;
            }
            if (keyCode == 66 || keyCode == 160) {
                this.dialog_reboot_sure.performClick();
                return true;
            }
            if (keyCode == 111) {
                this.dialog_reboot_cancel.performClick();
                return true;
            }
            return false;
        }
        return false;
    }

    public /* synthetic */ void lambda$onCreate$1$NummericeKeypadDialog(View v) {
        EnterKeypad();
    }

    public /* synthetic */ void lambda$onCreate$2$NummericeKeypadDialog(View v) {
        confirmInput();
    }

    private void updateInputView() {
        this.inputTextView.setText(this.inputBuffer.toString());
    }

    private void resetDismissTimer() {
        this.handler.removeCallbacks(this.dismissRunnable);
        this.handler.postDelayed(this.dismissRunnable, 10000L);
    }

    public void confirmInput() {
        Log.i("NummericeKeypadDialog", "confirmInput called");
        this.inputBuffer.setLength(0);
        updateInputView();
        dismiss();
    }

    public void EnterKeypad() {
        String code = this.inputBuffer.toString();
        if (this.list == null) {
            this.list = new ArrayList();
        } else {
            listClear(false);
        }
        this.list = selectGoods(code, this.list);
        if (this.isSelectData && (this.context instanceof WaimaoV3Activity)) {
            this.inputTextView.clearFocus();
            Context context = this.context;
            ((WaimaoV3Activity) context).addContentView(((WaimaoV3Activity) context).waimaoSettlement);
            ((WaimaoV3Activity) this.context).waimaoSettlement.initData(this.list, 0);
        }
        confirmInput();
    }

    public List<GoodsDataModel> selectGoods(String code, List<GoodsDataModel> list) throws NumberFormatException {
        this.isSelectData = false;
        DataSql installDataSql = new DataSql(this.context);
        GoodsDataModel goodsDataModel = installDataSql.getDisplayCodeGoods(code);
        String show_price = goodsDataModel.getSell_price();
        if (show_price != null && !show_price.isEmpty()) {
            this.isSelectData = true;
        }
        goodsDataModel.setSell_price(show_price);
        try {
            double price = Double.parseDouble(show_price);
            if (price > 500.0d) {
                show_price = ((int) price) + "";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        goodsDataModel.setDisplay_price(show_price);
        goodsDataModel.setGoods_num(1);
        goodsDataModel.setSelect(1);
        list.add(goodsDataModel);
        installDataSql.Close();
        return list;
    }

    public void listClear(boolean status) {
        List<GoodsDataModel> list = this.list;
        if (list != null) {
            for (GoodsDataModel item : list) {
                Bitmap delBitmap = item.getBitmap();
                if (delBitmap != null && !delBitmap.isRecycled()) {
                    delBitmap.recycle();
                    Log.e(CrashHandler.TAG, "recycle()");
                }
            }
            this.list.clear();
            if (status) {
                this.list = null;
            }
        }
    }

    @Override // android.app.Dialog
    public void show() {
        super.show();
        resetDismissTimer();
        updateLanguageView();
    }

    public void updateLanguageView() throws IOException {
        if (this.text != null && this.dialog_reboot_cancel != null && this.dialog_reboot_sure != null) {
            String productnumber_ = Language.getProperties_new("productnumber_" + ConfigUtil.select_Language);
            this.text.setText(productnumber_ + " : ");
            this.dialog_reboot_cancel.setText(Language.getProperties_new("yedpay_pay_cancel_yes_" + ConfigUtil.select_Language));
            this.dialog_reboot_sure.setText(Language.getProperties_new("yedpay_pay_confirm_" + ConfigUtil.select_Language));
        }
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        this.handler.removeCallbacks(this.dismissRunnable);
        super.dismiss();
        TextView textView = this.inputTextView;
        if (textView != null) {
            textView.clearFocus();
        }
    }

    public void appendNumber(char number) {
        if (this.inputBuffer.length() < 3) {
            this.inputBuffer.setLength(0);
            this.inputBuffer.append(number);
            updateInputView();
            resetDismissTimer();
        }
    }
}
