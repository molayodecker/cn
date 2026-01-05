package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.SQLException;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android_serialport_api.VD606.VD606SerialPortUtil;
import android_serialport_api.vendele_util.VendeleComUtil;
import android_serialport_api.vendele_util.VendeleCommandUtil;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsCodeDataModel;
import en.openvem.standardv2.model.LayerCodeDataModel;
import en.openvem.standardv2.model.MachineTestModel;
import en.openvem.standardv2.module.CallBack.MotorTestCallBack;
import en.openvem.standardv2.module.dialog.LoadingDialog;
import en.openvem.standardv2.module.interfase.MotorTestInterfase;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.MachineTestView;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ModelUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class MachineTestPresenter implements MotorTestInterfase {
    private Context context;
    private MachineTestView machineTestView;
    private List<GoodsCodeDataModel> goods_data = new ArrayList();
    private List<LayerCodeDataModel> layer_data = new ArrayList();
    private Timer codeTimer = null;
    private String TAG = getClass().getSimpleName();
    private int pos = 0;
    private boolean oneKey = true;
    private LoadingDialog loadingDialog = null;
    private boolean test_status = false;
    Integer ShowBoxGood = null;
    private MachineTestModel machineTestModel = new MachineTestModel();
    private Handler handler = new Handler(Looper.myLooper());

    static /* synthetic */ int access$1008(MachineTestPresenter x0) {
        int i = x0.pos;
        x0.pos = i + 1;
        return i;
    }

    public MachineTestPresenter(MachineTestView machineTestView, Context context) {
        this.context = context;
        this.machineTestView = machineTestView;
    }

    public void codeTimeAdd() {
        int time = this.machineTestModel.getCode_time() + 1;
        this.machineTestModel.setCode_time(time);
        this.machineTestView.setMachineTestTime(String.valueOf(time));
    }

    public void codeTimeSub() {
        int time = this.machineTestModel.getCode_time();
        if (time > 1) {
            time--;
            this.machineTestModel.setCode_time(time);
        }
        this.machineTestView.setMachineTestTime(String.valueOf(time));
    }

    public void getGoodCode(int box_id) {
        DataSql dataSql = new DataSql(this.context);
        this.layer_data.clear();
        this.goods_data.clear();
        this.goods_data = dataSql.getGoodsCode(box_id, this.goods_data);
        dataSql.Close();
        for (int i = 0; i < this.goods_data.size(); i++) {
            int yn = this.goods_data.get(i).getYn();
            String display_code = this.goods_data.get(i).getDisplay_code();
            int boxId = this.goods_data.get(i).getBox_id();
            Log.i("goods_data:", "xn:" + yn + ",box_id:" + boxId + ",code:" + display_code);
            List<LayerCodeDataModel> list = this.layer_data;
            if (list != null) {
                boolean layer_status = false;
                if (list.size() > 0) {
                    for (int j = 0; j < this.layer_data.size(); j++) {
                        int layer = this.layer_data.get(j).getLayer();
                        if (yn == layer) {
                            this.layer_data.get(j).getGoodsDataModels().add(this.goods_data.get(i));
                            layer_status = true;
                        }
                    }
                }
                if (!layer_status) {
                    LayerCodeDataModel layerCodeDataModel = new LayerCodeDataModel();
                    layerCodeDataModel.setLayer(yn);
                    List<GoodsCodeDataModel> goodsDataModels = new ArrayList<>();
                    goodsDataModels.add(this.goods_data.get(i));
                    layerCodeDataModel.setGoodsDataModels(goodsDataModels);
                    this.layer_data.add(layerCodeDataModel);
                }
            }
        }
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.1
            @Override // java.lang.Runnable
            public void run() {
                MachineTestPresenter.this.machineTestView.setMachineCodeData(MachineTestPresenter.this.layer_data);
            }
        });
    }

    public void setShowBoxGoods(int box_id) {
        this.ShowBoxGood = Integer.valueOf(box_id);
    }

    public void getGoodCode() {
        DataSql dataSql = new DataSql(this.context);
        this.goods_data = dataSql.getGoodsCode(this.goods_data);
        dataSql.Close();
        for (int i = 0; i < this.goods_data.size(); i++) {
            int yn = this.goods_data.get(i).getYn();
            Log.i("goods_data:", "xn:" + yn);
            List<LayerCodeDataModel> list = this.layer_data;
            if (list != null) {
                boolean layer_status = false;
                if (list.size() > 0) {
                    for (int j = 0; j < this.layer_data.size(); j++) {
                        int layer = this.layer_data.get(j).getLayer();
                        if (yn == layer) {
                            this.layer_data.get(j).getGoodsDataModels().add(this.goods_data.get(i));
                            layer_status = true;
                        }
                    }
                }
                if (!layer_status) {
                    LayerCodeDataModel layerCodeDataModel = new LayerCodeDataModel();
                    layerCodeDataModel.setLayer(yn);
                    List<GoodsCodeDataModel> goodsDataModels = new ArrayList<>();
                    goodsDataModels.add(this.goods_data.get(i));
                    layerCodeDataModel.setGoodsDataModels(goodsDataModels);
                    this.layer_data.add(layerCodeDataModel);
                }
            }
        }
        this.machineTestView.setMachineCodeData(this.layer_data);
    }

    public void getGoodsData() {
        showDialogLoading("loading");
        OkHttpManager.getInstance().asyncJsonObjectThreadHeaderByUrl(UrlConfig.URL + UrlConfig.GET_Floor_LIST + ConfigUtil.api_machine_no, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                String str = "display_code";
                try {
                    int json_code = jsonObject.getInt("code");
                    final String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(MachineTestPresenter.this.TAG, jsonObject.toString());
                    String sqlname = Environment.getExternalStorageDirectory().getAbsolutePath() + ConfigUtil.IMAGE_PATH;
                    DataUtil.deleteDir(sqlname);
                    if (json_code != 1) {
                        MachineTestPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.2.2
                            @Override // java.lang.Runnable
                            public void run() {
                                MachineTestPresenter.this.showDialogLoading(msg);
                            }
                        });
                        return;
                    }
                    JSONArray jsonArray = jsonObject.getJSONObject("data").getJSONArray("floor_list");
                    MachineTestPresenter.this.clearSql();
                    MachineTestPresenter.this.clear();
                    int i = 0;
                    while (i < jsonArray.length()) {
                        JSONObject temp = (JSONObject) jsonArray.get(i);
                        String code = temp.getString("code");
                        String display_code = temp.getString(str);
                        int xn = temp.getInt(GoodsData.Xn);
                        int yn = temp.getInt(GoodsData.Yn);
                        int box_id = temp.getInt(GoodsData.BOX_ID);
                        ContentValues values = new ContentValues();
                        values.put("code", code);
                        values.put(str, display_code);
                        values.put(GoodsData.Xn, Integer.valueOf(xn));
                        values.put(GoodsData.BOX_ID, Integer.valueOf(box_id));
                        values.put(GoodsData.Yn, Integer.valueOf(yn));
                        MachineTestPresenter.this.insertSql(values);
                        i++;
                        str = str;
                    }
                    MachineTestPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (MachineTestPresenter.this.ShowBoxGood != null) {
                                MachineTestPresenter.this.getGoodCode(MachineTestPresenter.this.ShowBoxGood.intValue());
                            } else {
                                MachineTestPresenter.this.getGoodCode();
                            }
                            MachineTestPresenter.this.dismissDialogLoading();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                MachineTestPresenter.this.showDialogLoading("network timeout");
                MachineTestPresenter.this.getGoodsData();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDialogLoading(String text) {
        if (this.loadingDialog == null) {
            LoadingDialog loadingDialog = new LoadingDialog(this.context);
            this.loadingDialog = loadingDialog;
            loadingDialog.setCancelable(false);
        }
        this.loadingDialog.setText(text);
        if (!this.loadingDialog.isShowing()) {
            this.loadingDialog.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearSql() throws SQLException {
        DataSql dataSql = new DataSql(this.context);
        dataSql.clearGoodsSql();
        dataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void insertSql(ContentValues values) {
        DataSql dataSql = new DataSql(this.context);
        dataSql.insertGoodsSql(values);
        dataSql.Close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissDialogLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog != null) {
            loadingDialog.dismiss();
            this.loadingDialog = null;
        }
    }

    public void setMotorTestCallBack(boolean status) {
        if (status) {
            MotorTestCallBack.setCallBack(this);
        } else {
            MotorTestCallBack.setCallBack(null);
        }
    }

    public void clear() {
        List<GoodsCodeDataModel> list = this.goods_data;
        if (list != null) {
            list.clear();
        }
        if (this.layer_data != null) {
            for (int i = 0; i < this.layer_data.size(); i++) {
                this.layer_data.get(i).getGoodsDataModels().clear();
            }
            this.layer_data.clear();
        }
    }

    public void clearData() {
        clear();
        this.goods_data = null;
        this.layer_data = null;
        Timer timer = this.codeTimer;
        if (timer != null) {
            timer.cancel();
            this.codeTimer.purge();
            this.codeTimer = null;
        }
        if (SystemData.drive_code.equals(ModelUtil.CV138191) || SystemData.drive_code.equals(ModelUtil.CV138191_42)) {
            VendeleCommandUtil.setCmdAndData(VendeleComUtil.CMD_PC_GET_TEMPERATURE, "");
        }
        dismissDialogLoading();
        this.machineTestView = null;
        this.context = null;
    }

    public void onKeyClick() {
        this.pos = 0;
        this.oneKey = true;
        for (int i = 0; i < this.goods_data.size(); i++) {
            this.goods_data.get(i).setStatus(0);
        }
        startCodeTimer();
    }

    public void stopMotorTest() {
        this.test_status = true;
        Timer timer = this.codeTimer;
        if (timer != null) {
            timer.cancel();
            this.codeTimer.purge();
            this.codeTimer = null;
        }
        for (int i = 0; i < this.goods_data.size(); i++) {
            this.goods_data.get(i).setStatus(0);
        }
        this.machineTestView.notifyDataSetChanged();
    }

    @Override // en.openvem.standardv2.module.interfase.MotorTestInterfase
    public void motorStatus(final boolean status) {
        if (this.test_status) {
            return;
        }
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.3
            @Override // java.lang.Runnable
            public void run() {
                if (MachineTestPresenter.this.codeTimer != null) {
                    MachineTestPresenter.this.codeTimer.cancel();
                    MachineTestPresenter.this.codeTimer.purge();
                    MachineTestPresenter.this.codeTimer = null;
                }
                if (MachineTestPresenter.this.goods_data != null && MachineTestPresenter.this.pos < MachineTestPresenter.this.goods_data.size()) {
                    if (status) {
                        ((GoodsCodeDataModel) MachineTestPresenter.this.goods_data.get(MachineTestPresenter.this.pos)).setStatus(3);
                        MachineTestPresenter.this.machineTestView.notifyDataSetChanged();
                    } else {
                        ((GoodsCodeDataModel) MachineTestPresenter.this.goods_data.get(MachineTestPresenter.this.pos)).setStatus(4);
                        MachineTestPresenter.this.machineTestView.notifyDataSetChanged();
                    }
                }
                if (MachineTestPresenter.this.oneKey && MachineTestPresenter.this.goods_data != null) {
                    MachineTestPresenter.access$1008(MachineTestPresenter.this);
                    if (MachineTestPresenter.this.pos >= MachineTestPresenter.this.goods_data.size()) {
                        MachineTestPresenter.this.pos = 0;
                    }
                    MachineTestPresenter.this.startCodeTimer();
                }
            }
        });
        Log.i(this.TAG, "motorStatus");
    }

    public void startTimer(String code) {
        for (int i = 0; i < this.goods_data.size(); i++) {
            this.goods_data.get(i).setStatus(0);
            String code_str = this.goods_data.get(i).getCode();
            if (code.equals(code_str)) {
                this.pos = i;
            }
        }
        startCodeTimer();
        this.oneKey = false;
        Log.i(this.TAG, "单个电机测试:" + this.pos + "货道号:" + this.goods_data.get(this.pos).getCode());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCodeTimer() {
        this.test_status = false;
        if (this.pos >= this.goods_data.size()) {
            return;
        }
        this.goods_data.get(this.pos).setStatus(0);
        this.machineTestView.notifyDataSetChanged();
        Timer timer = this.codeTimer;
        if (timer != null) {
            timer.cancel();
            this.codeTimer.purge();
            this.codeTimer = null;
        }
        Timer timer2 = new Timer();
        this.codeTimer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                String code = ((GoodsCodeDataModel) MachineTestPresenter.this.goods_data.get(MachineTestPresenter.this.pos)).getCode();
                int box_id = ((GoodsCodeDataModel) MachineTestPresenter.this.goods_data.get(MachineTestPresenter.this.pos)).getBox_id();
                Log.e(MachineTestPresenter.this.TAG, "测试开始" + MachineTestPresenter.this.pos + "code:" + code);
                ((GoodsCodeDataModel) MachineTestPresenter.this.goods_data.get(MachineTestPresenter.this.pos)).setStatus(1);
                StringBuilder sb = new StringBuilder();
                sb.append(ConfigUtil.WX_FACE_YONG_UNKNOW);
                sb.append(box_id);
                VD606SerialPortUtil.com_addr = sb.toString();
                CommandSendUtil.sendDeliver(MachineTestPresenter.this.context, 1, code);
                MachineTestPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.MachineTestPresenter.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MachineTestPresenter.this.machineTestView.notifyDataSetChanged();
                    }
                });
                if (MachineTestPresenter.this.codeTimer != null) {
                    MachineTestPresenter.this.codeTimer.cancel();
                    MachineTestPresenter.this.codeTimer = null;
                }
            }
        }, this.machineTestModel.getCode_time() * 1000);
    }
}
