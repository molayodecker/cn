package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.ShoppingWayModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.ItemSetShippingWayView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ItemSetShippingWayPresenter {
    private Context context;
    private ItemSetShippingWayView itemSetShippingWayView;
    private String TAG = getClass().getSimpleName();
    private List<ShoppingWayModel> shoppingWayMoData = new ArrayList();

    public ItemSetShippingWayPresenter(Context context, ItemSetShippingWayView itemSetShippingWayView) {
        this.itemSetShippingWayView = itemSetShippingWayView;
        this.context = context;
    }

    public void getShoppingWayData() {
        DataSql dataSql = new DataSql(this.context);
        List<Map<String, Object>> systemDataSqldata = dataSql.get_System_Data();
        Log.e(this.TAG, systemDataSqldata.toString());
        SystemData.template_id = ((Integer) systemDataSqldata.get(0).get(SystemData.template_Id)).intValue();
        dataSql.Close();
        systemDataSqldata.clear();
        OkHttpManager.getInstance().asyncGetJsonObjectByUrl(UrlConfig.URL + UrlConfig.TEMP_LATE_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ItemSetShippingWayPresenter.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ItemSetShippingWayPresenter.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject temp = (JSONObject) jsonArray.get(i);
                            int template_id = temp.getInt(SystemData.template_Id);
                            String drive_code = temp.getString(SystemData.Drive_Code);
                            String template_name = temp.getString("template_name");
                            int floor_num = temp.getInt(InstallData.FLOOR_NUM);
                            int delivery_way = temp.getInt(SystemData.delivery_Way);
                            String sort_type = temp.getString(SystemData.sort_Type);
                            ShoppingWayModel shoppingWayModel = new ShoppingWayModel();
                            shoppingWayModel.setDelivery_way(delivery_way);
                            shoppingWayModel.setTemplate_id(template_id);
                            shoppingWayModel.setDrive_code(drive_code);
                            shoppingWayModel.setTemplate_name(template_name);
                            shoppingWayModel.setFloor_num(floor_num);
                            shoppingWayModel.setSort_type(sort_type);
                            if (template_id == SystemData.template_id) {
                                shoppingWayModel.setSelected(true);
                            }
                            ItemSetShippingWayPresenter.this.shoppingWayMoData.add(shoppingWayModel);
                        }
                        ItemSetShippingWayPresenter.this.itemSetShippingWayView.setLvData(ItemSetShippingWayPresenter.this.shoppingWayMoData);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
            }
        });
    }

    public int saveSql(int pos) {
        ContentValues values = new ContentValues();
        values.put(SystemData.template_Id, Integer.valueOf(this.shoppingWayMoData.get(pos).getTemplate_id()));
        values.put(SystemData.Drive_Code, this.shoppingWayMoData.get(pos).getDrive_code());
        values.put(SystemData.delivery_Way, Integer.valueOf(this.shoppingWayMoData.get(pos).getDelivery_way()));
        String sort_type = this.shoppingWayMoData.get(pos).getSort_type();
        values.put(SystemData.sort_Type, sort_type);
        SystemData.sort_type = sort_type;
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        int status = db.update(DataSQLiteHelper.TB_NAME_SYSTEM, values, "id=1", null);
        db.close();
        return status;
    }
}
