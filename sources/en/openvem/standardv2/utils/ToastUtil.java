package en.openvem.standardv2.utils;

import android.app.Activity;
import android.content.Context;
import androidx.core.view.ViewCompat;
import com.jet.sweettips.toast.SweetToast;
import en.openvem.standardv2.module.dialog.MyToastDialog;

/* loaded from: classes3.dex */
public class ToastUtil {
    public static ToastUtil instance;
    private static String oldMsg;
    private static long oneTime = 0;
    private static long twoTime = 0;
    private MyToastDialog myToastDialog = null;

    public static void showToast(Context context, String message) {
        getInstance().showNewToast(context, message);
    }

    public static void showOldToast(Context context, String message) {
        SweetToast.makeText(context.getApplicationContext(), message).setWindowAnimations(SweetToast.SweetToastWindowAnimations.AnimationDialog).center().colors(-16711936, ViewCompat.MEASURED_STATE_MASK).showImmediate();
    }

    public static ToastUtil getInstance() {
        if (instance == null) {
            instance = new ToastUtil();
        }
        return instance;
    }

    private void showNewToast(Context context, String msg) {
        if (this.myToastDialog == null) {
            MyToastDialog myToastDialog = new MyToastDialog(context);
            this.myToastDialog = myToastDialog;
            myToastDialog.setCancelable(false);
        }
        this.myToastDialog.setCash_dialog_msg(msg);
        if (!((Activity) context).isFinishing() && !this.myToastDialog.isShowing()) {
            this.myToastDialog.show();
        }
    }

    public void dismissDialog() {
        MyToastDialog myToastDialog = this.myToastDialog;
        if (myToastDialog != null) {
            if (myToastDialog.isShowing()) {
                this.myToastDialog.dismiss();
            }
            this.myToastDialog = null;
        }
    }
}
