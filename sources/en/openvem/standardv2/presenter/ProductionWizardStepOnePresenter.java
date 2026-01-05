package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.DriverTypeModel;
import en.openvem.standardv2.model.FloorTypeModel;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.InstallData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.ProductionWizardStepOneView;
import en.openvem.standardv2.utils.MD5Util;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import lisense.ron.lisense.ApiOption;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class ProductionWizardStepOnePresenter {
    private Context context;
    private ProductionWizardStepOneView productionWizardStepOneView;
    private List<DriverTypeModel> templatedata = new ArrayList();
    private List<FloorTypeModel> floorData = new ArrayList();
    private String TAG = getClass().getSimpleName();
    private int currentPosition = 0;
    private int currentFloorPosition = 0;
    private Timer timer = null;
    private InstallModel installModel = new InstallModel();
    private Handler handler = new Handler(Looper.myLooper());

    public ProductionWizardStepOnePresenter(ProductionWizardStepOneView productionWizardStepOneView, Context context) {
        this.productionWizardStepOneView = productionWizardStepOneView;
        this.context = context;
    }

    public void getTemplateData() {
        this.productionWizardStepOneView.showDialogLoading("loading driver\ntemplate information");
        OkHttpManager.getInstance().asyncGetJsonObjectByUrl(UrlConfig.URL + UrlConfig.TEMP_LATE_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ProductionWizardStepOnePresenter.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        if (ProductionWizardStepOnePresenter.this.templatedata == null) {
                            return;
                        }
                        ProductionWizardStepOnePresenter.this.templatedata.clear();
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject temp = (JSONObject) jsonArray.get(i);
                            int template_id = temp.getInt(SystemData.template_Id);
                            String drive_code = temp.getString(SystemData.Drive_Code);
                            String template_name = temp.getString("template_name");
                            int floor_num = temp.getInt(InstallData.FLOOR_NUM);
                            int delivery_way = temp.getInt(SystemData.delivery_Way);
                            String sort_type = temp.getString(SystemData.sort_Type);
                            DriverTypeModel driverTypeModel = new DriverTypeModel();
                            driverTypeModel.setTemplate_id(template_id);
                            driverTypeModel.setDrive_code(drive_code);
                            driverTypeModel.setTemplate_name(template_name);
                            driverTypeModel.setFloor_num(floor_num);
                            driverTypeModel.setSort_type(sort_type);
                            driverTypeModel.setDelivery_way(delivery_way);
                            ProductionWizardStepOnePresenter.this.templatedata.add(driverTypeModel);
                        }
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.initGridViewData(ProductionWizardStepOnePresenter.this.templatedata);
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showTemplate(ProductionWizardStepOnePresenter.this.templatedata);
                        ProductionWizardStepOnePresenter.this.getFloorTypeList();
                        return;
                    }
                    ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading(msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ProductionWizardStepOnePresenter.this.getTemplateData();
                ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("网络超时");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getFloorTypeList() {
        this.productionWizardStepOneView.showDialogLoading("加载货道类型\n模版信息");
        OkHttpManager.getInstance().asyncGetJsonObjectByUrl(UrlConfig.URL + UrlConfig.GET_FLOOR_TYPE_LIST, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ProductionWizardStepOnePresenter.this.TAG, "getFloorTypeList:" + jsonObject.toString());
                    if (code == 1) {
                        if (ProductionWizardStepOnePresenter.this.floorData == null) {
                            return;
                        }
                        ProductionWizardStepOnePresenter.this.floorData.clear();
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject temp = (JSONObject) jsonArray.get(i);
                            String name = temp.getString("name");
                            int id = temp.getInt("id");
                            FloorTypeModel floorTypeModel = new FloorTypeModel();
                            floorTypeModel.setName(name);
                            floorTypeModel.setId(id);
                            ProductionWizardStepOnePresenter.this.floorData.add(floorTypeModel);
                        }
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.initFloorData(ProductionWizardStepOnePresenter.this.floorData);
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("加载货道类型\n模版完成");
                        ProductionWizardStepOnePresenter.this.dismissDialog(false);
                        return;
                    }
                    ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading(msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ProductionWizardStepOnePresenter.this.getFloorTypeList();
                ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("网络超时");
            }
        });
    }

    public void setTemStatus(boolean status) {
        if (status) {
            this.installModel.setTem(1);
        } else {
            this.installModel.setTem(0);
        }
    }

    public void setHumStatus(boolean status) {
        if (status) {
            this.installModel.setHum(1);
        } else {
            this.installModel.setHum(0);
        }
    }

    public void inStall() throws JSONException {
        this.productionWizardStepOneView.showDialogLoading("正在安装");
        if (this.templatedata.size() < 1 || this.floorData.size() < 1) {
            this.productionWizardStepOneView.showDialogLoading("没有获取到模版");
            dismissDialog(false);
            return;
        }
        JSONObject boot = new JSONObject();
        try {
            boot.put(SystemData.template_Id, this.templatedata.get(this.currentPosition).getTemplate_id());
            boot.put("meid", ConfigUtil.clientId);
            boot.put(SystemData.IS_TEM, this.installModel.getTem());
            boot.put(SystemData.IS_HUM, this.installModel.getHum());
            boot.put(GoodsData.FLOOR_TYPE, this.floorData.get(this.currentFloorPosition).getId());
            boot.put("lang", "en");
            String sign = MD5Util.getSign(boot);
            boot.put("sign", sign);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        Log.d(this.TAG, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.INSTALL_V2, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                String str;
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ProductionWizardStepOnePresenter.this.TAG, jsonObject.toString());
                    if (code != 1) {
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading(msg);
                        ProductionWizardStepOnePresenter.this.dismissDialog(false);
                        return;
                    }
                    JSONObject data = jsonObject.getJSONObject("data");
                    String machine_no = data.getString(InstallData.MACHINENO);
                    String phone = data.getString(SystemData.SYSTEM_PHONE);
                    int shop_id = data.getInt("shop_id");
                    String drive_uart_name = data.getString("drive_uart_name");
                    String elevator_uart_name = data.getString("elevator_uart_name");
                    boolean is_first_install = data.getBoolean("is_first_install");
                    String machine_name = data.getString("machine_name");
                    String production_time = data.getString(InstallData.PRODUCTION_TIME);
                    ConfigUtil.machine_total_name = machine_name;
                    ConfigUtil.api_machine_no = machine_no;
                    ConfigUtil.intsallId = shop_id;
                    ConfigUtil.system_phone = phone;
                    if (machine_name.length() > 8) {
                        str = machine_name.substring(0, 8) + "...";
                    } else {
                        str = machine_name;
                    }
                    ConfigUtil.machine_name = str;
                    ConfigUtil.api_key = ApiOption.getApiKey(ConfigUtil.api_machine_no + ConfigUtil.API_KEY);
                    ProductionWizardStepOnePresenter.this.installModel.setMachine_no(machine_no);
                    ProductionWizardStepOnePresenter.this.installModel.setPhone(phone);
                    ProductionWizardStepOnePresenter.this.installModel.setShop_id(shop_id);
                    ProductionWizardStepOnePresenter.this.installModel.setDrive_uart_name(drive_uart_name);
                    ProductionWizardStepOnePresenter.this.installModel.setElevator_uart_name(elevator_uart_name);
                    ProductionWizardStepOnePresenter.this.installModel.setIs_first_install(is_first_install);
                    ProductionWizardStepOnePresenter.this.installModel.setMachine_name(machine_name);
                    ProductionWizardStepOnePresenter.this.installModel.setDevice_code(((DriverTypeModel) ProductionWizardStepOnePresenter.this.templatedata.get(ProductionWizardStepOnePresenter.this.currentPosition)).getDrive_code());
                    ProductionWizardStepOnePresenter.this.installModel.setTemplate_id(((DriverTypeModel) ProductionWizardStepOnePresenter.this.templatedata.get(ProductionWizardStepOnePresenter.this.currentPosition)).getTemplate_id());
                    ((DriverTypeModel) ProductionWizardStepOnePresenter.this.templatedata.get(ProductionWizardStepOnePresenter.this.currentPosition)).getDrive_code();
                    int floor_num = ((DriverTypeModel) ProductionWizardStepOnePresenter.this.templatedata.get(ProductionWizardStepOnePresenter.this.currentPosition)).getFloor_num();
                    ProductionWizardStepOnePresenter.this.installModel.setFloor_num(floor_num);
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(InstallData.FLOOR_NUM, Integer.valueOf(floor_num));
                    contentValues.put(InstallData.INSTALLID, Integer.valueOf(shop_id));
                    contentValues.put(InstallData.INSTALLNAME, machine_name);
                    contentValues.put(InstallData.INSTALLSTATUS, (Integer) 0);
                    contentValues.put(InstallData.IS_HUM, Integer.valueOf(ProductionWizardStepOnePresenter.this.installModel.getHum()));
                    contentValues.put(InstallData.IS_TEM, Integer.valueOf(ProductionWizardStepOnePresenter.this.installModel.getTem()));
                    contentValues.put(InstallData.MACHINENO, machine_no);
                    contentValues.put(InstallData.PRODUCTION_TIME, production_time);
                    int status = ProductionWizardStepOnePresenter.this.productionWizardStepOneView.saveSql(contentValues);
                    ProductionWizardStepOnePresenter.this.saveSql();
                    if (status != 0) {
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("安装完成");
                        ProductionWizardStepOnePresenter.this.dismissDialog(true);
                    } else {
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("安装失败");
                        ProductionWizardStepOnePresenter.this.dismissDialog(false);
                    }
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ProductionWizardStepOnePresenter.this.productionWizardStepOneView.showDialogLoading("网络超时");
                ProductionWizardStepOnePresenter.this.dismissDialog(false);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSql() {
        ContentValues values = new ContentValues();
        values.put(SystemData.template_Id, Integer.valueOf(this.installModel.getTemplate_id()));
        values.put(SystemData.Drive_Code, this.templatedata.get(this.currentPosition).getDrive_code());
        values.put(SystemData.delivery_Way, Integer.valueOf(this.templatedata.get(this.currentPosition).getDelivery_way()));
        String sort_type = this.templatedata.get(this.currentPosition).getSort_type();
        values.put(SystemData.sort_Type, sort_type);
        values.put(SystemData.SYSTEM_PHONE, this.installModel.getPhone());
        SystemData.sort_type = sort_type;
        SystemData.drive_code = this.installModel.getDevice_code();
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        db.update(DataSQLiteHelper.TB_NAME_SYSTEM, values, "id=1", null);
        db.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissDialog(final boolean into_status) {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                ProductionWizardStepOnePresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ProductionWizardStepOnePresenter.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ProductionWizardStepOnePresenter.this.productionWizardStepOneView.dismissDialogLoading();
                        if (into_status) {
                            ProductionWizardStepOnePresenter.this.productionWizardStepOneView.intoStopTwoActivity();
                        }
                    }
                });
            }
        }, 1000L);
    }

    public void clear() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        List<DriverTypeModel> list = this.templatedata;
        if (list != null) {
            list.clear();
            this.templatedata = null;
        }
        List<FloorTypeModel> list2 = this.floorData;
        if (list2 != null) {
            list2.clear();
            this.floorData = null;
        }
        this.productionWizardStepOneView.dismissDialogLoading();
        this.productionWizardStepOneView = null;
        this.installModel = null;
    }

    public void onItemClick(int position, AdapterView<?> parent, View view) {
        int lastPosition = this.currentPosition;
        this.currentPosition = position;
        if (position < this.templatedata.size()) {
            this.installModel.setTemplate_id(this.templatedata.get(this.currentPosition).getTemplate_id());
        }
        this.productionWizardStepOneView.onItemClick(position, parent, view, lastPosition);
    }

    public void onItemFloorClick(int position, AdapterView<?> parent, View view) {
        int lastPosition = this.currentFloorPosition;
        this.currentFloorPosition = position;
        if (position < this.floorData.size()) {
            this.installModel.setFloor_id(this.floorData.get(this.currentFloorPosition).getId());
        }
        this.productionWizardStepOneView.onItemClick(position, parent, view, lastPosition);
    }
}
