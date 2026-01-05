package en.openvem.standardv2.module.main.activity_set;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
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
import en.openvem.standardv2.model.ScreenModel;
import en.openvem.standardv2.module.adapter.ScreenAdapter;
import en.openvem.standardv2.module.dialog.ComDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.presenter.ItemSetCardSetPresenter;
import en.openvem.standardv2.ui.ItemSetCardSetView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemSetDriverSerialActivity extends AppCompatActivity implements View.OnClickListener, ItemSetCardSetView {
    private String TAG = getClass().getSimpleName();
    private ComDialog comDialog = null;
    private ItemSetCardSetPresenter itemSetCardSetPresenter;

    @BindView(R.id.item_set_driver_serial_app_exit)
    LinearLayout item_set_card_set_app_exit;

    @BindView(R.id.lv_item_driver_serial)
    ListView lv_item_card_set_screen;
    private ScreenAdapter screenAdapter;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_driver_serial);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        this.itemSetCardSetPresenter.clear();
        ComDialog comDialog = this.comDialog;
        if (comDialog != null) {
            comDialog.dismiss();
            this.comDialog = null;
        }
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
        super.onDestroy();
    }

    public void initView() {
        this.item_set_card_set_app_exit.setOnClickListener(this);
        ItemSetCardSetPresenter itemSetCardSetPresenter = new ItemSetCardSetPresenter(this, this);
        this.itemSetCardSetPresenter = itemSetCardSetPresenter;
        itemSetCardSetPresenter.getLvData();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_driver_serial_app_exit /* 2131296895 */:
                finish();
                break;
        }
    }

    @Override // en.openvem.standardv2.ui.ItemSetCardSetView
    public void setLv_Screen_data(final List<ScreenModel> data) {
        ScreenAdapter screenAdapter = new ScreenAdapter(this, data);
        this.screenAdapter = screenAdapter;
        this.lv_item_card_set_screen.setAdapter((ListAdapter) screenAdapter);
        this.lv_item_card_set_screen.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetDriverSerialActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                boolean select = ((ScreenModel) data.get(position)).isSelected();
                String name = ((ScreenModel) data.get(position)).getName();
                if (!select) {
                    ItemSetDriverSerialActivity itemSetDriverSerialActivity = ItemSetDriverSerialActivity.this;
                    itemSetDriverSerialActivity.showComLoading(itemSetDriverSerialActivity.getResources().getString(R.string.com_dr_msg, name), position, name);
                }
            }
        });
    }

    public void showComLoading(String text, int pos, String com_name) {
        if (this.comDialog == null) {
            ComDialog comDialog = new ComDialog(this, pos, com_name);
            this.comDialog = comDialog;
            comDialog.setCancelable(false);
        }
        this.comDialog.setReboot_msg(text);
        if (!this.comDialog.isShowing()) {
            this.comDialog.show();
        }
    }

    public void select(int position, String name) {
        int status = saveSql(name);
        if (status != 0) {
            ScreenAdapter screenAdapter = this.screenAdapter;
            if (screenAdapter != null) {
                screenAdapter.select(position);
                ComDialog comDialog = this.comDialog;
                if (comDialog != null) {
                    comDialog.dismiss();
                    this.comDialog = null;
                    return;
                }
                return;
            }
            return;
        }
        ToastUtil.showToast(this, "Setup failed, please check the local database");
    }

    private int saveSql(String data) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(SystemData.CORE_COM, data);
        SQLiteDatabase db = openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_SYSTEM, contentValues, "id=1", null);
        db.close();
        return status;
    }
}
