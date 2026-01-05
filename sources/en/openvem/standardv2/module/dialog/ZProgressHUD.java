package en.openvem.standardv2.module.dialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ZProgressHUD extends Dialog {
    public static final int FADED_ROUND_SPINNER = 0;
    public static final int GEAR_SPINNER = 1;
    public static final int SIMPLE_ROUND_SPINNER = 2;
    private static ZProgressHUD instance;
    private AnimationDrawable adProgressSpinner;
    private Context context;
    private ImageView ivFailure;
    private ImageView ivProgressSpinner;
    private ImageView ivSuccess;
    private LoginNewDialog loginDialog;
    private OnDialogDismiss onDialogDismiss;
    private TextView tvMessage;
    private View view;

    public interface OnDialogDismiss {
        void onDismiss();
    }

    public OnDialogDismiss getOnDialogDismiss() {
        return this.onDialogDismiss;
    }

    public void setOnDialogDismiss(OnDialogDismiss onDialogDismiss) {
        this.onDialogDismiss = onDialogDismiss;
    }

    public static ZProgressHUD getInstance(Context context) {
        if (instance == null) {
            instance = new ZProgressHUD(context);
        }
        return instance;
    }

    private ZProgressHUD(final Context context) {
        super(context, R.style.DialogTheme);
        requestWindowFeature(1);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        setCanceledOnTouchOutside(false);
        this.context = context;
        View viewInflate = getLayoutInflater().inflate(R.layout.dialog_progress, (ViewGroup) null);
        this.view = viewInflate;
        this.tvMessage = (TextView) viewInflate.findViewById(R.id.textview_message);
        this.ivSuccess = (ImageView) this.view.findViewById(R.id.imageview_success);
        this.ivFailure = (ImageView) this.view.findViewById(R.id.imageview_failure);
        TextView zp_login = (TextView) this.view.findViewById(R.id.zp_login);
        zp_login.setOnLongClickListener(new View.OnLongClickListener() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                ZProgressHUD.this.showLoginDialog();
                return false;
            }
        });
        this.ivProgressSpinner = (ImageView) this.view.findViewById(R.id.imageview_progress_spinner);
        setSpinnerType(0);
        setContentView(this.view);
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        getWindow().setLayout(-1, -1);
        Log.e("ZProgressHUD", "onCreate");
    }

    public void setSpinnerType(int spinnerType) {
        switch (spinnerType) {
            case 0:
                this.ivProgressSpinner.setImageResource(R.drawable.round_spinner_fade);
                break;
            case 1:
                this.ivProgressSpinner.setImageResource(R.drawable.gear_spinner);
                break;
            case 2:
                this.ivProgressSpinner.setImageResource(R.drawable.round_spinner);
                break;
            default:
                this.ivProgressSpinner.setImageResource(R.drawable.round_spinner_fade);
                break;
        }
        this.adProgressSpinner = (AnimationDrawable) this.ivProgressSpinner.getDrawable();
    }

    public void setMessage(String message) {
        this.tvMessage.setText(message);
    }

    @Override // android.app.Dialog
    public void show() {
        if (!((Activity) this.context).isFinishing()) {
            super.show();
            this.ivProgressSpinner.post(new Runnable() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.2
                @Override // java.lang.Runnable
                public void run() {
                    if (ZProgressHUD.this.adProgressSpinner != null && !ZProgressHUD.this.adProgressSpinner.isRunning()) {
                        ZProgressHUD.this.adProgressSpinner.start();
                    }
                }
            });
            Log.e("ZProgressHUD", "showLoading");
            return;
        }
        instance = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showLoginDialog() {
        LoginNewDialog loginNewDialog = this.loginDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginDialog = null;
        }
        LoginNewDialog loginNewDialog2 = new LoginNewDialog(this.context);
        this.loginDialog = loginNewDialog2;
        loginNewDialog2.setCancelable(false);
        this.loginDialog.show();
    }

    @Override // android.app.Dialog, android.content.DialogInterface
    public void dismiss() {
        if (instance != null) {
            instance = null;
            Context context = this.context;
            if (context != null && !((Activity) context).isFinishing()) {
                super.dismiss();
            }
        }
        LoginNewDialog loginNewDialog = this.loginDialog;
        if (loginNewDialog != null) {
            loginNewDialog.dismiss();
            this.loginDialog = null;
        }
    }

    public void dismissWithSuccess() {
        this.tvMessage.setText(ConfigUtil.SUCCESS_SET);
        showSuccessImage();
        if (this.onDialogDismiss != null) {
            setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.3
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    ZProgressHUD.this.onDialogDismiss.onDismiss();
                }
            });
        }
        dismissHUD();
    }

    public void dismissWithSuccess(String message) {
        showSuccessImage();
        if (message != null) {
            this.tvMessage.setText(message);
        } else {
            this.tvMessage.setText("");
        }
        if (this.onDialogDismiss != null) {
            setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.4
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    ZProgressHUD.this.onDialogDismiss.onDismiss();
                }
            });
        }
        dismissHUD();
    }

    public void dismissWithFailure() {
        showFailureImage();
        this.tvMessage.setText("Failure");
        if (this.onDialogDismiss != null) {
            setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.5
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    ZProgressHUD.this.onDialogDismiss.onDismiss();
                }
            });
        }
        dismissHUD();
    }

    public void dismissWithFailure(String message) {
        showFailureImage();
        if (message != null) {
            this.tvMessage.setText(message);
        } else {
            this.tvMessage.setText("");
        }
        if (this.onDialogDismiss != null) {
            setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.6
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    ZProgressHUD.this.onDialogDismiss.onDismiss();
                }
            });
        }
        dismissHUD();
    }

    private void showSuccessImage() {
        this.ivProgressSpinner.setVisibility(8);
        this.ivSuccess.setVisibility(0);
    }

    private void showFailureImage() {
        this.ivProgressSpinner.setVisibility(8);
        this.ivFailure.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset() {
        this.ivProgressSpinner.setVisibility(0);
        this.ivFailure.setVisibility(8);
        this.ivSuccess.setVisibility(8);
        this.tvMessage.setText("Loading ...");
    }

    private void dismissHUD() {
        AsyncTask<String, Integer, Long> task = new AsyncTask<String, Integer, Long>() { // from class: en.openvem.standardv2.module.dialog.ZProgressHUD.7
            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public Long doInBackground(String... params) {
                SystemClock.sleep(500L);
                return null;
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // android.os.AsyncTask
            public void onPostExecute(Long result) {
                super.onPostExecute((AnonymousClass7) result);
                ZProgressHUD.this.dismiss();
                ZProgressHUD.this.reset();
            }
        };
        task.execute(new String[0]);
    }

    @Override // android.app.Dialog, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
    }
}
