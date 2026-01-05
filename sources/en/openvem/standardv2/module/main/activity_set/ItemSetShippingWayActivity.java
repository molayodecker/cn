package en.openvem.standardv2.module.main.activity_set;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import butterknife.BindView;
import butterknife.ButterKnife;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.ShoppingWayModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.adapter.ShoppingWayAdapter;
import en.openvem.standardv2.module.dialog.ShoppingWayDialog;
import en.openvem.standardv2.module.main.MyApplication;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.presenter.ItemSetShippingWayPresenter;
import en.openvem.standardv2.ui.ItemSetShippingWayView;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.util.List;
import okhttp3.RequestBody;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ItemSetShippingWayActivity extends AppCompatActivity implements ItemSetShippingWayView, View.OnClickListener {
    private String TAG = getClass().getSimpleName();
    ItemSetShippingWayPresenter itemSetShippingWayPresenter;

    @BindView(R.id.item_set_shopping_way_app_exit)
    LinearLayout item_set_shopping_way_app_exit;

    @BindView(R.id.lv_item_set_shopping_way)
    ListView lv_item_set_shopping_way;
    ShoppingWayAdapter shoppingWayAdapter;
    private ShoppingWayDialog shoppingWayDialog;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_set_shipping_way);
        ButterKnife.bind(this);
        initView();
        MyApplication.getInstance().addActivity(this);
        Log.i(this.TAG, "onCreate");
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        ShoppingWayDialog shoppingWayDialog = this.shoppingWayDialog;
        if (shoppingWayDialog != null) {
            shoppingWayDialog.dismiss();
            this.shoppingWayDialog = null;
        }
        MyApplication.getInstance().removeActivity(this);
        Log.i(this.TAG, "onDestroy");
    }

    public void initView() {
        ItemSetShippingWayPresenter itemSetShippingWayPresenter = new ItemSetShippingWayPresenter(this, this);
        this.itemSetShippingWayPresenter = itemSetShippingWayPresenter;
        itemSetShippingWayPresenter.getShoppingWayData();
        this.item_set_shopping_way_app_exit.setOnClickListener(this);
    }

    @Override // en.openvem.standardv2.ui.ItemSetShippingWayView
    public void setLvData(final List<ShoppingWayModel> data) {
        ShoppingWayAdapter shoppingWayAdapter = new ShoppingWayAdapter(this, data);
        this.shoppingWayAdapter = shoppingWayAdapter;
        this.lv_item_set_shopping_way.setAdapter((ListAdapter) shoppingWayAdapter);
        this.lv_item_set_shopping_way.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetShippingWayActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                boolean isSelect = ((ShoppingWayModel) data.get(position)).isSelected();
                int template_id = ((ShoppingWayModel) data.get(position)).getTemplate_id();
                String name = ((ShoppingWayModel) data.get(position)).getTemplate_name();
                if (!isSelect) {
                    ItemSetShippingWayActivity itemSetShippingWayActivity = ItemSetShippingWayActivity.this;
                    itemSetShippingWayActivity.showRebootDialog(itemSetShippingWayActivity.getResources().getString(R.string.com_chopping_way_msg, name), position, template_id);
                }
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.item_set_shopping_way_app_exit /* 2131296972 */:
                finish();
                break;
        }
    }

    public void showRebootDialog(String msg, int style, int template_id) {
        if (this.shoppingWayDialog == null) {
            ShoppingWayDialog shoppingWayDialog = new ShoppingWayDialog(this, style, template_id);
            this.shoppingWayDialog = shoppingWayDialog;
            shoppingWayDialog.setCancelable(false);
        }
        this.shoppingWayDialog.setReboot_msg(msg);
        if (!this.shoppingWayDialog.isShowing()) {
            this.shoppingWayDialog.show();
        }
    }

    public void changeFloor(final int position, int template_id) {
        JSONObject boot = new JSONObject();
        try {
            boot.put(SystemData.template_Id, template_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.CHANGE_FLOOR, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.main.activity_set.ItemSetShippingWayActivity.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ItemSetShippingWayActivity.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        ItemSetShippingWayActivity.this.itemSetShippingWayPresenter.saveSql(position);
                        ItemSetShippingWayActivity.this.shoppingWayAdapter.select(position);
                        GoodsDataUpdataCallBack.doCallBackMethod();
                        if (ItemSetShippingWayActivity.this.shoppingWayDialog != null) {
                            ItemSetShippingWayActivity.this.shoppingWayDialog.dismiss();
                            ItemSetShippingWayActivity.this.shoppingWayDialog = null;
                        }
                        return;
                    }
                    ToastUtil.showToast(ItemSetShippingWayActivity.this, msg);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ToastUtil.showToast(ItemSetShippingWayActivity.this, "Please switch when the network is available");
                Log.e(ItemSetShippingWayActivity.this.TAG, "changeFloor ->网络错误");
            }
        });
    }
}
