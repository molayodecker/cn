package en.openvem.standardv2.module.main.activity_set;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.utils.IntentUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class ItemMachineTestActivity extends AppCompatActivity implements View.OnClickListener {
    private String TAG = getClass().getSimpleName();

    @BindView(R.id.item_Machine_test_app_exit)
    LinearLayout item_Machine_test_app_exit;

    @BindView(R.id.item_internet_test)
    LinearLayout item_internet_test;

    @BindView(R.id.item_machine_code_test)
    LinearLayout item_machine_code_test;

    @BindView(R.id.item_machine_platform_test)
    LinearLayout item_machine_platform_test;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_machine_test);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    public void initView() {
        this.item_Machine_test_app_exit.setOnClickListener(this);
        this.item_machine_code_test.setOnClickListener(this);
        this.item_machine_platform_test.setOnClickListener(this);
        this.item_internet_test.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_Machine_test_app_exit /* 2131296764 */:
                finish();
                break;
            case R.id.item_internet_test /* 2131296788 */:
                IntentUtil.intent_Activity(this, ItemSetInterTestActivity.class);
                break;
            case R.id.item_machine_code_test /* 2131296792 */:
                Intent intent_machine_test = new Intent(this, (Class<?>) MachineTestActivity.class);
                startActivity(intent_machine_test);
                break;
            case R.id.item_machine_platform_test /* 2131296794 */:
                ToastUtil.showToast(this, "No lifting platform detected");
                break;
        }
    }
}
