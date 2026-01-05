package en.openvem.standardv2.module.main.activity_set;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.utils.NetWorkSpeedUtils;
import en.openvem.standardv2.widget.InterView;
import en.openvem.standardv3.R;
import java.lang.ref.WeakReference;

/* loaded from: classes3.dex */
public class ItemSetInterTestActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    private NoLeakHandler handler;

    @BindView(R.id.inV_inter_view)
    InterView inV_inter_view;

    @BindView(R.id.item_set_inter_test_app_exit)
    LinearLayout item_set_inter_test_app_exit;
    private NetWorkSpeedUtils netWorkSpeedUtils;

    @BindView(R.id.tv_inter_restart)
    TextView tv_inter_restart;

    private static class NoLeakHandler extends Handler {
        private InterView inV_inter_view;
        private WeakReference<ItemSetInterTestActivity> mActivity;

        private NoLeakHandler(ItemSetInterTestActivity activity, InterView inV_inter_view) {
            this.mActivity = new WeakReference<>(activity);
            this.inV_inter_view = inV_inter_view;
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws NumberFormatException {
            switch (msg.what) {
                case 100:
                    long speed = ((Long) msg.obj).longValue();
                    int sp = Integer.parseInt(speed + "");
                    this.inV_inter_view.setCreditValueWithAnim(sp, speed + "k/s");
                    break;
            }
            super.handleMessage(msg);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_inter_test_);
        ButterKnife.bind(this);
        NoLeakHandler noLeakHandler = new NoLeakHandler(this.inV_inter_view);
        this.handler = noLeakHandler;
        this.netWorkSpeedUtils = new NetWorkSpeedUtils(this, noLeakHandler);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        MyApplication.getInstance().removeActivity(this);
        this.netWorkSpeedUtils.stopShowNetSpeed();
        this.netWorkSpeedUtils = null;
        this.handler.removeCallbacksAndMessages(null);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    public void initView() {
        this.item_set_inter_test_app_exit.setOnClickListener(this);
        this.tv_inter_restart.setOnClickListener(this);
        this.inV_inter_view.setCreditValueWithAnim(0, "0k/s");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_inter_test_app_exit /* 2131296917 */:
                finish();
                break;
            case R.id.tv_inter_restart /* 2131297530 */:
                NetWorkSpeedUtils netWorkSpeedUtils = this.netWorkSpeedUtils;
                if (netWorkSpeedUtils != null) {
                    if (netWorkSpeedUtils.netTestStatus) {
                        this.tv_inter_restart.setText("start test");
                        this.netWorkSpeedUtils.stopShowNetSpeed();
                        this.inV_inter_view.setCreditValueWithAnim(0, "0k/s");
                        break;
                    } else {
                        this.tv_inter_restart.setText("stop test");
                        this.netWorkSpeedUtils.startShowNetSpeed();
                        break;
                    }
                }
                break;
        }
    }
}
