package en.openvem.standardv2.module.main.activity_set;

import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.LanguageModel;
import en.openvem.standardv2.module.adapter.order.LanguageAdapter;
import en.openvem.standardv2.module.dialog.ComDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.presenter.ItemSetScreenPresenter;
import en.openvem.standardv2.widget.PercentTextView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemSetShoppingCartMaxNumActivity extends AppCompatActivity implements View.OnClickListener {
    private ItemSetScreenPresenter itemSetScreenPresenter;

    @BindView(R.id.item_set_screen_app_exit)
    LinearLayout item_set_screen_app_exit;

    @BindView(R.id.lv_item_set_screen)
    ListView lv_item_set_screen;
    LanguageAdapter screenAdapter;
    private String TAG = getClass().getSimpleName();
    private ComDialog comDialog = null;
    List<LanguageModel> languageModels = new ArrayList();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_screen);
        ButterKnife.bind(this);
        try {
            initView();
            initData();
        } catch (Exception e) {
            e.printStackTrace();
        }
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
        PercentTextView percentTextView_title = (PercentTextView) findViewById(R.id.title);
        percentTextView_title.setText(R.string.shopping_cart_max_num);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        ComDialog comDialog = this.comDialog;
        if (comDialog != null) {
            comDialog.dismiss();
            this.comDialog = null;
        }
        List<LanguageModel> list = this.languageModels;
        if (list != null) {
            list.clear();
            this.languageModels = null;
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

    public void initData() throws Resources.NotFoundException {
        Resources res = getResources();
        String[] languages = res.getStringArray(R.array.ShoppingCartMaxNum);
        String[] language_msg = res.getStringArray(R.array.ShoppingCartMaxNum);
        if (this.languageModels != null) {
            for (int i = 0; i < languages.length; i++) {
                LanguageModel model = new LanguageModel();
                model.setLanguage(language_msg[i]);
                model.setLa(languages[i]);
                if (languages[i].equals(ConfigUtil.select_ShoppingCartMaxNum + "")) {
                    model.setSelected(true);
                }
                this.languageModels.add(model);
            }
        }
        setLv_Screen_data(this.languageModels);
    }

    public void setLv_Screen_data(final List<LanguageModel> data) {
        LanguageAdapter languageAdapter = new LanguageAdapter(this, data);
        this.screenAdapter = languageAdapter;
        this.lv_item_set_screen.setAdapter((ListAdapter) languageAdapter);
        this.lv_item_set_screen.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetShoppingCartMaxNumActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ItemSetShoppingCartMaxNumActivity.this.screenAdapter.select(position);
                String la = ((LanguageModel) data.get(position)).getLa();
                ItemSetShoppingCartMaxNumActivity.this.saveSql(la);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSql(String value) {
        DataSql dataSql = new DataSql(this);
        dataSql.saveConfigValue(ConfigUtil.SQL_ShoppingCartMaxNum, value);
        dataSql.Close();
    }
}
