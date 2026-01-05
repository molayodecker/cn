package en.openvem.standardv2.module.main.activity_set;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/* loaded from: classes3.dex */
public class ItemCoinsBalanceActivity extends AppCompatActivity implements View.OnClickListener {
    public static ItemCoinsBalanceActivity instance;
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
        setContentView(R.layout.activity_item_set_coins_balance);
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

    public void initData() throws NumberFormatException {
        String itemText;
        List<Double> accepted_billValues;
        double total_value_p;
        List<String> items = new ArrayList<>();
        M810xSerialPortUtil.getInstance();
        Map<Integer, Integer> papermoney_Counts = M810xSerialPortUtil.papermoney_Counts;
        M810xSerialPortUtil.getInstance();
        List<Double> accepted_billValues2 = M810xSerialPortUtil.accepted_billValues;
        double total_value_p2 = 0.0d;
        int ip = 0;
        for (Double value : accepted_billValues2) {
            Integer pipeNumber = Integer.valueOf(ip + 1);
            Integer count = papermoney_Counts.get(Integer.valueOf(ip));
            if (pipeNumber != null && count != null) {
                double dDoubleValue = value.doubleValue();
                double dIntValue = count.intValue();
                Double.isNaN(dIntValue);
                Double Par_value = Double.valueOf(dDoubleValue * dIntValue);
                String formattedValue = String.format("%.2f", Par_value);
                double roundedValue = Double.parseDouble(formattedValue);
                total_value_p2 += roundedValue;
            }
            ip++;
        }
        String itemText_p = String.format("  --- Papermoney Total Value: %.2f", Double.valueOf(total_value_p2));
        items.add(itemText_p);
        M810xSerialPortUtil.getInstance();
        Map<Integer, Integer> coinCounts = M810xSerialPortUtil.coinCounts;
        M810xSerialPortUtil.getInstance();
        List<Double> accepted_coinsValues = M810xSerialPortUtil.accepted_coinsValues;
        ListView listView = (ListView) findViewById(R.id.lv_item_set_screen);
        int total_number = 0;
        double total_value = 0.0d;
        int i = 0;
        for (Double value2 : accepted_coinsValues) {
            Integer pipeNumber2 = Integer.valueOf(i + 1);
            Map<Integer, Integer> papermoney_Counts2 = papermoney_Counts;
            Integer count2 = coinCounts.get(Integer.valueOf(i));
            if (pipeNumber2 == null || count2 == null) {
                accepted_billValues = accepted_billValues2;
                total_value_p = total_value_p2;
            } else {
                double dDoubleValue2 = value2.doubleValue();
                accepted_billValues = accepted_billValues2;
                total_value_p = total_value_p2;
                double dIntValue2 = count2.intValue();
                Double.isNaN(dIntValue2);
                Double Par_value2 = Double.valueOf(dDoubleValue2 * dIntValue2);
                String formattedValue2 = String.format("%.2f", Par_value2);
                double roundedValue2 = Double.parseDouble(formattedValue2);
                total_value += roundedValue2;
                total_number += count2.intValue();
            }
            i++;
            papermoney_Counts = papermoney_Counts2;
            accepted_billValues2 = accepted_billValues;
            total_value_p2 = total_value_p;
        }
        String itemText2 = String.format("  --- Coins Total Value: %.2f,  Total Number: %d", Double.valueOf(total_value), Integer.valueOf(total_number));
        items.add(itemText2);
        int i2 = 0;
        for (Double value3 : accepted_coinsValues) {
            Integer pipeNumber3 = Integer.valueOf(i2 + 1);
            Integer count3 = coinCounts.get(Integer.valueOf(i2));
            if (pipeNumber3 == null || count3 == null) {
                itemText = itemText2;
            } else {
                itemText = itemText2;
                String itemText22 = String.format("Coins Pipe number: %d,   Par value: %.2f, Number of coins: %d", pipeNumber3, value3, count3);
                items.add(itemText22);
            }
            i2++;
            itemText2 = itemText;
        }
        CustomArrayAdapter_CoinsBalance adapter = new CustomArrayAdapter_CoinsBalance(this, items);
        listView.setAdapter((ListAdapter) adapter);
    }

    public void setLv_Screen_data(final List<LanguageModel> data) {
    }
}
