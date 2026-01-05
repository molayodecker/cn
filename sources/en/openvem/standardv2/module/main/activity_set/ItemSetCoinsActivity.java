package en.openvem.standardv2.module.main.activity_set;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.model.LanguageModel;
import en.openvem.standardv2.module.adapter.order.LanguageAdapter;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv2.widget.PercentTextView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class ItemSetCoinsActivity extends AppCompatActivity implements View.OnClickListener {
    public static ItemSetCoinsActivity instance;

    @BindView(R.id.button_Bill_Settings)
    Button button_Bill_Settings;
    public Context context;

    @BindView(R.id.item_set_screen_app_exit)
    LinearLayout item_set_screen_app_exit;

    @BindView(R.id.lv_item_set_screen)
    ListView lv_item_set_screen;
    LanguageAdapter screenAdapter = null;
    private String TAG = getClass().getSimpleName();
    List<LanguageModel> CoinsModels = new ArrayList();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_coins);
        ButterKnife.bind(this);
        instance = this;
        this.context = this;
        this.screenAdapter = null;
        try {
            initView();
            initData();
        } catch (Exception e) {
            e.printStackTrace();
        }
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
        this.button_Bill_Settings.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetCoinsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ItemSetCoinsActivity.this.Confirm_changes();
            }
        });
        PercentTextView percentTextView_title = (PercentTextView) findViewById(R.id.title);
        percentTextView_title.setText("Coins Settings");
        PercentTextView textView_Bill_Settings = (PercentTextView) findViewById(R.id.textView_Bill_Settings);
        textView_Bill_Settings.setText("Coins allows currency value setting:");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        List<LanguageModel> list = this.CoinsModels;
        if (list != null) {
            list.clear();
            this.CoinsModels = null;
        }
        super.onDestroy();
    }

    public void initView() {
        this.item_set_screen_app_exit.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_screen_app_exit /* 2131296966 */:
                finish();
                break;
        }
    }

    public void Confirm_changes() {
        final Map<Integer, Boolean> coinTypes = new HashMap<>();
        for (int i = 0; i < this.screenAdapter.getCount(); i++) {
            if (this.screenAdapter.getData().get(i).isSelected()) {
                coinTypes.put(Integer.valueOf(i + 1), true);
            } else {
                coinTypes.put(Integer.valueOf(i + 1), false);
            }
        }
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetCoinsActivity.2
            @Override // java.lang.Runnable
            public void run() {
                M810xSerialPortUtil.getInstance().send_set_accepted_coin(coinTypes);
                ItemSetCoinsActivity.this.button_Bill_Settings.setEnabled(false);
            }
        }, 500L);
        ToastUtil.showToast(this.context, "wait ..");
    }

    public void Restart() {
        ToastUtil.getInstance().dismissDialog();
        finish();
        if (ItemSetActivity.instance != null) {
            ItemSetActivity.instance.start_ItemSetCoinsActivity();
        }
    }

    public void initData() {
        M810xSerialPortUtil.getInstance();
        Map<Integer, Boolean> coinTypes = M810xSerialPortUtil.coinTypes;
        M810xSerialPortUtil.getInstance();
        List<Double> accepted_coinsValues = M810xSerialPortUtil.accepted_coinsValues;
        int Max = accepted_coinsValues.size();
        List<LanguageModel> list = this.CoinsModels;
        if (list != null) {
            list.clear();
            this.CoinsModels = null;
            this.CoinsModels = new ArrayList();
        }
        LanguageAdapter languageAdapter = this.screenAdapter;
        if (languageAdapter != null && languageAdapter.getData() != null) {
            this.screenAdapter.getData().clear();
            this.screenAdapter = null;
        }
        if (this.CoinsModels != null) {
            for (int i = 0; i < Max; i++) {
                LanguageModel model = new LanguageModel();
                Double billValues = accepted_coinsValues.get(i);
                model.setLanguage(String.valueOf(billValues));
                model.setLa(i + "");
                if (coinTypes.containsKey(Integer.valueOf(i + 1)) && coinTypes.get(Integer.valueOf(i + 1)).booleanValue()) {
                    model.setSelected(true);
                }
                this.CoinsModels.add(model);
            }
        }
        setLv_Screen_data(this.CoinsModels);
    }

    public void setLv_Screen_data(final List<LanguageModel> data) {
        LanguageAdapter languageAdapter = new LanguageAdapter(this, data);
        this.screenAdapter = languageAdapter;
        this.lv_item_set_screen.setAdapter((ListAdapter) languageAdapter);
        this.lv_item_set_screen.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetCoinsActivity.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ItemSetCoinsActivity.this.screenAdapter.change(position);
            }
        });
    }
}
