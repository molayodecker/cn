package en.openvem.standardv2.module.main.activity_set;

import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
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
public class ItemSetLanguageShowActivity extends AppCompatActivity implements View.OnClickListener {
    private ItemSetScreenPresenter itemSetScreenPresenter;

    @BindView(R.id.item_set_screen_app_exit)
    LinearLayout item_set_screen_app_exit;

    @BindView(R.id.lv_item_set_screen)
    ListView lv_item_set_screen;
    LanguageAdapter screenAdapter;

    @BindView(R.id.title)
    TextView title;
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
        this.title.setText("Language Show");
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
        saveSql();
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
        String[] languages = res.getStringArray(R.array.language);
        String[] language_msg = res.getStringArray(R.array.language_msg);
        DataSql dataSql = new DataSql(this);
        String la = dataSql.getConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, "");
        dataSql.Close();
        if (this.languageModels != null) {
            for (int i = 0; i < languages.length; i++) {
                LanguageModel model = new LanguageModel();
                model.setLanguage(language_msg[i]);
                model.setLa(languages[i]);
                if (la.contains(languages[i])) {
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
        this.lv_item_set_screen.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetLanguageShowActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ItemSetLanguageShowActivity.this.screenAdapter.change(position);
            }
        });
    }

    private void saveSql() {
        String save = "";
        for (LanguageModel model : this.languageModels) {
            if (model.isSelected()) {
                save = save + model.getLa();
            }
        }
        DataSql dataSql = new DataSql(this);
        dataSql.saveConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, save);
        dataSql.Close();
    }
}
