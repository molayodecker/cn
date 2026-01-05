package en.openvem.standardv2.module.main.activity_set;

import ZtlApi.ZtlManager;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.SetModel;
import en.openvem.standardv2.module.adapter.SetGridViewItemAdapter;
import en.openvem.standardv2.module.adapter.ViewPageAdapter;
import en.openvem.standardv2.module.dialog.RebootDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.presenter.SetPresenter;
import en.openvem.standardv2.ui.SetView;
import en.openvem.standardv2.widget.BaseViewPager;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.paho.client.mqttv3.internal.ClientDefaults;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class SetingActivity extends AppCompatActivity implements AdapterView.OnItemClickListener, SetView, View.OnClickListener {
    GridView gridView;
    private LayoutInflater inflater;

    @BindView(R.id.ll_set_exit)
    LinearLayout ll_set_exit;

    @BindView(R.id.ll_dot)
    LinearLayout mLlDot;

    @BindView(R.id.viewpager)
    BaseViewPager mPager;
    private List<View> mPagerList;
    private int pageCount;
    private int pageSize;
    private RebootDialog rebootDialog;
    private SetPresenter setPresenter;

    @BindView(R.id.tv_top_seting_machine_no)
    TextView tv_top_seting_machine_no;
    private int curIndex = 0;
    public BaseAdapter[] adapter = null;
    private String TAG = "SetingActivity";

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) throws Resources.NotFoundException {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seting);
        ButterKnife.bind(this);
        this.inflater = LayoutInflater.from(this);
        SetPresenter setPresenter = new SetPresenter(this, this);
        this.setPresenter = setPresenter;
        setPresenter.setGridViewData();
        Log.i(this.TAG, "onCreate");
        initView();
        MyApplication.getInstance().addActivity(this);
        ZtlManager.GetInstance().unKeepActivity();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    public void initView() {
        this.ll_set_exit.setOnClickListener(this);
        this.tv_top_seting_machine_no.setText(getResources().getString(R.string.machine_no, ConfigUtil.api_machine_no));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_set_exit /* 2131297048 */:
                Log.e(this.TAG, "ll_set_exit");
                finish();
                break;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        MyApplication.getInstance().removeActivity(this);
        this.setPresenter.clearData();
        Log.i(this.TAG, "onDestroy");
    }

    public void setOvalLayout() {
        for (int i = 0; i < this.pageCount; i++) {
            this.mLlDot.addView(this.inflater.inflate(R.layout.dot, (ViewGroup) null));
            TextView tv_dot = (TextView) this.mLlDot.getChildAt(i).findViewById(R.id.tv_dot);
            String num = (i + 1) + "";
            tv_dot.setText(num);
            tv_dot.setTextColor(Color.parseColor("#666666"));
        }
        this.mPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: en.openvem.standardv2.module.main.activity_set.SetingActivity.1
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
                TextView tv_dot2 = (TextView) SetingActivity.this.mLlDot.getChildAt(SetingActivity.this.curIndex).findViewById(R.id.tv_dot);
                tv_dot2.setBackgroundResource(R.drawable.dot_normal);
                tv_dot2.setTextColor(Color.parseColor("#666666"));
                TextView tv_dot_select = (TextView) SetingActivity.this.mLlDot.getChildAt(position).findViewById(R.id.tv_dot);
                tv_dot_select.setBackgroundResource(R.drawable.dot_selected);
                tv_dot_select.setTextColor(-1);
                SetingActivity.this.curIndex = position;
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        if (this.pageCount >= 1) {
            TextView tv_dot_select = (TextView) this.mLlDot.getChildAt(0).findViewById(R.id.tv_dot);
            tv_dot_select.setBackgroundResource(R.drawable.dot_selected);
            tv_dot_select.setTextColor(-1);
        }
    }

    @Override // en.openvem.standardv2.ui.SetView
    public void OnMyGridView(List<SetModel> list, int pagSize, int numColumns) {
        this.curIndex = 0;
        this.pageSize = pagSize;
        double size = list.size();
        Double.isNaN(size);
        double d = this.pageSize;
        Double.isNaN(d);
        this.pageCount = (int) Math.ceil((size * 1.0d) / d);
        this.mPagerList = new ArrayList();
        this.adapter = new BaseAdapter[this.pageCount];
        for (int i = 0; i < this.pageCount; i++) {
            this.gridView = (GridView) this.inflater.inflate(R.layout.gridview, (ViewGroup) this.mPager, false);
            this.adapter[i] = new SetGridViewItemAdapter(this, list, i, pagSize);
            this.gridView.setAdapter((ListAdapter) this.adapter[i]);
            this.gridView.setNumColumns(numColumns);
            this.mPagerList.add(this.gridView);
            this.gridView.setOnItemClickListener(this);
        }
        this.mPager.setAdapter(new ViewPageAdapter(this.mPagerList));
        setOvalLayout();
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        int pos = (this.curIndex * this.pageSize) + position;
        switch (pos) {
            case 0:
                Intent intent_set = new Intent(this, (Class<?>) ItemSetActivity.class);
                startActivity(intent_set);
                break;
            case 1:
                Intent intent_machine_test = new Intent(this, (Class<?>) ItemMachineTestActivity.class);
                startActivity(intent_machine_test);
                break;
            case 2:
                Intent intent_replenishment = new Intent(this, (Class<?>) ItemReplenishmentActivity.class);
                startActivity(intent_replenishment);
                break;
            case 3:
                Intent intent_order = new Intent(this, (Class<?>) ItemOrderPosActivity.class);
                startActivity(intent_order);
                break;
            case 4:
                Intent intent_Ad = new Intent(this, (Class<?>) ItemAdActivity.class);
                startActivity(intent_Ad);
                break;
            case 5:
                Intent intent_data_statistics = new Intent(this, (Class<?>) ItemDataStatisticsActivity.class);
                startActivity(intent_data_statistics);
                break;
            case 6:
                Intent intent_app_update = new Intent(this, (Class<?>) ItemAppUpdateActivity.class);
                startActivity(intent_app_update);
                break;
            case 7:
                showRebootDialog(getResources().getString(R.string.turn_off_msg), 2);
                break;
            case 8:
                showRebootDialog(getResources().getString(R.string.reboot_msg), 1);
                break;
            case 9:
                this.setPresenter.inTo_System();
                break;
            case 10:
                Intent intent = getPackageManager().getLaunchIntentForPackage("com.android.rk");
                if (intent != null) {
                    intent.putExtra(IjkMediaMeta.IJKM_KEY_TYPE, "110");
                    intent.setFlags(ClientDefaults.MAX_MSG_SIZE);
                    startActivity(intent);
                    break;
                }
                break;
        }
    }

    public void showRebootDialog(String msg, int style) {
        RebootDialog rebootDialog = this.rebootDialog;
        if (rebootDialog != null) {
            rebootDialog.dismiss();
            this.rebootDialog = null;
        }
        RebootDialog rebootDialog2 = new RebootDialog(this, style);
        this.rebootDialog = rebootDialog2;
        rebootDialog2.setCancelable(false);
        this.rebootDialog.show();
        this.rebootDialog.setReboot_msg(msg);
    }

    @Override // en.openvem.standardv2.ui.SetView
    public void inTo_System() {
        Intent intent = new Intent("android.settings.SETTINGS");
        startActivity(intent);
    }
}
