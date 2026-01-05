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
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemSetProductArrangementActivity extends AppCompatActivity implements View.OnClickListener {
    private ItemSetScreenPresenter itemSetScreenPresenter;

    @BindView(R.id.item_set_product_arrangement_app_exit)
    LinearLayout item_set_ProductArrangement_app_exit;

    @BindView(R.id.lv_item_set_product_arrangement)
    ListView lv_item_set_ProductArrangement;
    LanguageAdapter screenAdapter;
    private String TAG = getClass().getSimpleName();
    private ComDialog comDialog = null;
    List<LanguageModel> languageModels = new ArrayList();

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_product_arrangement);
        ButterKnife.bind(this);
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
        this.item_set_ProductArrangement_app_exit.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_product_arrangement_app_exit /* 2131296945 */:
                finish();
                break;
        }
    }

    public void initData() throws Resources.NotFoundException {
        Resources res = getResources();
        String[] languages = res.getStringArray(R.array.ProductArrangement);
        String[] language_msg = res.getStringArray(R.array.ProductArrangement_msg);
        if (getResources().getConfiguration().orientation == 2) {
            languages = res.getStringArray(R.array.ProductArrangement_LANDSCAPE);
            language_msg = res.getStringArray(R.array.ProductArrangement_msg_LANDSCAPE);
        }
        if (this.languageModels != null) {
            for (int i = 0; i < languages.length; i++) {
                LanguageModel model = new LanguageModel();
                model.setLanguage(language_msg[i]);
                model.setLa(languages[i]);
                if (languages[i].equals(ConfigUtil.select_ProductArrangement)) {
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
        this.lv_item_set_ProductArrangement.setAdapter((ListAdapter) languageAdapter);
        this.lv_item_set_ProductArrangement.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetProductArrangementActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ItemSetProductArrangementActivity.this.screenAdapter.select(position);
                String la = ((LanguageModel) data.get(position)).getLa();
                ItemSetProductArrangementActivity.this.saveSql(la);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSql(String value) {
        ConfigUtil.select_ProductArrangement = value;
        DataSql dataSql = new DataSql(this);
        dataSql.saveConfigValue(ConfigUtil.SQL_ProductArrangement, value);
        dataSql.Close();
        ConfigUtil.isRecreateHome = true;
    }
}
