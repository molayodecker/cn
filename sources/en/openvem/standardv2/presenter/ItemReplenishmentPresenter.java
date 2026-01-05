package en.openvem.standardv2.presenter;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.LayerDataModel;
import en.openvem.standardv2.module.CallBack.ReishmentCallBack;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.ItemReplenishmentView;
import en.openvem.standardv2.utils.ToastUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import okhttp3.RequestBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class ItemReplenishmentPresenter {
    private int box;
    private Context context;
    private Handler handler;
    private ItemReplenishmentView itemReplenishmentView;
    private Timer timer;
    private String TAG = getClass().getSimpleName();
    private List<GoodsDataModel> goods_data = new ArrayList();
    private List<LayerDataModel> layer_data = new ArrayList();
    private Thread thread = null;

    public ItemReplenishmentPresenter(Context context, ItemReplenishmentView itemReplenishmentView) {
        this.handler = null;
        this.itemReplenishmentView = itemReplenishmentView;
        this.context = context;
        this.handler = new Handler(Looper.myLooper());
    }

    public void setViewPagerData(final int box_id) {
        this.box = box_id;
        this.itemReplenishmentView.hideDataView();
        Thread thread = new Thread(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.1
            @Override // java.lang.Runnable
            public void run() {
                if (ItemReplenishmentPresenter.this.layer_data == null) {
                    return;
                }
                ItemReplenishmentPresenter.this.layer_data.clear();
                DataSql dataSql = new DataSql(ItemReplenishmentPresenter.this.context);
                ItemReplenishmentPresenter itemReplenishmentPresenter = ItemReplenishmentPresenter.this;
                itemReplenishmentPresenter.goods_data = dataSql.get_GoodsData_Data(itemReplenishmentPresenter.goods_data);
                dataSql.Close();
                for (int i = 0; i < ItemReplenishmentPresenter.this.goods_data.size(); i++) {
                    int yn = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i)).getYn();
                    int boxId = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i)).getBox_id();
                    Log.i("goods_data:", "xn:" + yn + ",boxId:" + box_id);
                    if (ItemReplenishmentPresenter.this.layer_data != null && boxId == box_id) {
                        boolean layer_status = false;
                        if (ItemReplenishmentPresenter.this.layer_data.size() > 0) {
                            for (int j = 0; j < ItemReplenishmentPresenter.this.layer_data.size(); j++) {
                                int layer = ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(j)).getLayer();
                                if (yn == layer) {
                                    ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(j)).getGoodsDataModels().add((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i));
                                    layer_status = true;
                                }
                            }
                        }
                        if (!layer_status) {
                            LayerDataModel layerDataModel = new LayerDataModel();
                            layerDataModel.setLayer(yn);
                            layerDataModel.setBoxId(boxId);
                            List<GoodsDataModel> goodsDataModels = new ArrayList<>();
                            goodsDataModels.add((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i));
                            layerDataModel.setGoodsDataModels(goodsDataModels);
                            ItemReplenishmentPresenter.this.layer_data.add(layerDataModel);
                        }
                    }
                }
                Log.i("layer_data:", "layer_data:" + ItemReplenishmentPresenter.this.layer_data.size());
                ItemReplenishmentPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemReplenishmentPresenter.this.itemReplenishmentView.setIndicatorViewPagerData(ItemReplenishmentPresenter.this.layer_data);
                        ItemReplenishmentPresenter.this.itemReplenishmentView.showDataView();
                    }
                });
            }
        });
        this.thread = thread;
        thread.start();
    }

    public void setViewPagerData() {
        this.itemReplenishmentView.hideDataView();
        Thread thread = new Thread(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.2
            @Override // java.lang.Runnable
            public void run() {
                if (ItemReplenishmentPresenter.this.layer_data == null) {
                    return;
                }
                ItemReplenishmentPresenter.this.layer_data.clear();
                DataSql dataSql = new DataSql(ItemReplenishmentPresenter.this.context);
                ItemReplenishmentPresenter itemReplenishmentPresenter = ItemReplenishmentPresenter.this;
                itemReplenishmentPresenter.goods_data = dataSql.get_GoodsData_Data(itemReplenishmentPresenter.goods_data);
                dataSql.Close();
                for (int i = 0; i < ItemReplenishmentPresenter.this.goods_data.size(); i++) {
                    int yn = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i)).getYn();
                    Log.i("goods_data:", "xn:" + yn);
                    if (ItemReplenishmentPresenter.this.layer_data != null) {
                        boolean layer_status = false;
                        if (ItemReplenishmentPresenter.this.layer_data.size() > 0) {
                            for (int j = 0; j < ItemReplenishmentPresenter.this.layer_data.size(); j++) {
                                int layer = ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(j)).getLayer();
                                if (yn == layer) {
                                    ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(j)).getGoodsDataModels().add((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i));
                                    layer_status = true;
                                }
                            }
                        }
                        if (!layer_status) {
                            LayerDataModel layerDataModel = new LayerDataModel();
                            layerDataModel.setLayer(yn);
                            List<GoodsDataModel> goodsDataModels = new ArrayList<>();
                            goodsDataModels.add((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i));
                            layerDataModel.setGoodsDataModels(goodsDataModels);
                            ItemReplenishmentPresenter.this.layer_data.add(layerDataModel);
                        }
                    }
                }
                Log.i("layer_data:", "layer_data:" + ItemReplenishmentPresenter.this.layer_data.size());
                ItemReplenishmentPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemReplenishmentPresenter.this.itemReplenishmentView.setIndicatorViewPagerData(ItemReplenishmentPresenter.this.layer_data);
                        ItemReplenishmentPresenter.this.itemReplenishmentView.showDataView();
                    }
                });
            }
        });
        this.thread = thread;
        thread.start();
    }

    public void clear() {
        if (this.goods_data != null) {
            for (int i = 0; i < this.goods_data.size(); i++) {
                Bitmap delBitmap = this.goods_data.get(i).getBitmap();
                if (delBitmap != null && !delBitmap.isRecycled()) {
                    delBitmap.recycle();
                    Log.e(this.TAG, "goods_data===recycle()");
                }
            }
            this.goods_data.clear();
            this.goods_data = null;
        }
        if (this.layer_data != null) {
            for (int i2 = 0; i2 < this.layer_data.size(); i2++) {
                for (int j = 0; j < this.layer_data.get(i2).getGoodsDataModels().size(); j++) {
                    Bitmap delBitmap2 = this.layer_data.get(i2).getGoodsDataModels().get(j).getBitmap();
                    if (delBitmap2 != null && !delBitmap2.isRecycled()) {
                        delBitmap2.recycle();
                        Log.e(this.TAG, "layer_data===recycle()");
                    }
                }
                this.layer_data.get(i2).getGoodsDataModels().clear();
            }
            this.layer_data.clear();
            this.goods_data = null;
        }
    }

    public void onKeyFull() {
        this.itemReplenishmentView.showDialogLoading("replenishmenting");
        JSONObject boot = new JSONObject();
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.ONE_KEY_FULL, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.3
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(ItemReplenishmentPresenter.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        boolean status = ItemReplenishmentPresenter.this.onKeyFullSql();
                        if (status) {
                            if (ItemReplenishmentPresenter.this.layer_data != null) {
                                for (int i = 0; i < ItemReplenishmentPresenter.this.layer_data.size(); i++) {
                                    for (int j = 0; j < ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(i)).getGoodsDataModels().size(); j++) {
                                        int volume = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(i)).getVolume();
                                        ((LayerDataModel) ItemReplenishmentPresenter.this.layer_data.get(i)).getGoodsDataModels().get(j).setStock(volume);
                                    }
                                }
                            }
                            ReishmentCallBack.notice();
                            ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading("Replenishment finished");
                            ItemReplenishmentPresenter.this.dismissDialog();
                        } else {
                            ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading("Replenishment failure");
                            ItemReplenishmentPresenter.this.dismissDialog();
                        }
                        return;
                    }
                    ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading(msg);
                    ItemReplenishmentPresenter.this.dismissDialog();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading("network timeout");
                ItemReplenishmentPresenter.this.dismissDialog();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissDialog() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.4
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                ItemReplenishmentPresenter.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ItemReplenishmentPresenter.this.itemReplenishmentView.dismissDialogLoading();
                    }
                });
            }
        }, 1000L);
    }

    public void notice() {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.5
            @Override // java.lang.Runnable
            public void run() {
                ItemReplenishmentPresenter.this.itemReplenishmentView.notifyChanged();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean onKeyFullSql() {
        DataSql dataSql = new DataSql(this.context);
        boolean status = dataSql.onKeyFull();
        dataSql.Close();
        return status;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showToast(String msg) {
        ToastUtil.showToast(this.context, msg);
    }

    public void updateBatch() {
        try {
            List<GoodsDataModel> list = this.goods_data;
            if (list == null) {
                return;
            }
            int size = list.size();
            if (size < 1) {
                showToast("There is no goods");
                return;
            }
            this.itemReplenishmentView.showDialogLoading("replenishmenting");
            JSONObject jSONObject = new JSONObject();
            JSONArray code_list = new JSONArray();
            jSONObject.put(IjkMediaMeta.IJKM_KEY_TYPE, ConfigUtil.UPDATE_BATCH);
            for (int i = 0; i < size; i++) {
                JSONObject code_data = new JSONObject();
                code_data.put("code", this.goods_data.get(i).getCode());
                code_data.put(GoodsData.STOCK, this.goods_data.get(i).getUpdate_stock());
                code_data.put(GoodsData.BOX_ID, this.goods_data.get(i).getBox_id());
                code_list.put(code_data);
            }
            jSONObject.put("code_list", code_list);
            updateStock(jSONObject, ConfigUtil.UPDATE_BATCH);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateLayer() {
        int pos;
        try {
            if (this.layer_data != null && (pos = getItem()) >= 0 && pos < this.layer_data.size()) {
                this.itemReplenishmentView.showDialogLoading("replenishmenting");
                JSONObject data = new JSONObject();
                new JSONArray();
                data.put(IjkMediaMeta.IJKM_KEY_TYPE, "layer");
                data.put(GoodsData.Yn, this.layer_data.get(pos).getLayer());
                data.put(GoodsData.BOX_ID, this.box);
                updateStock(data, "layer");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateBox() {
        try {
            List<GoodsDataModel> list = this.goods_data;
            if (list == null) {
                return;
            }
            int size = list.size();
            if (size < 1) {
                showToast("There is no goods");
                return;
            }
            this.itemReplenishmentView.showDialogLoading("replenishmenting");
            JSONObject data = new JSONObject();
            new JSONArray();
            data.put(IjkMediaMeta.IJKM_KEY_TYPE, ConfigUtil.UPDATE_BOX);
            data.put(GoodsData.BOX_ID, this.box);
            updateStock(data, ConfigUtil.UPDATE_BOX);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateStock(final JSONObject boot, final String type) {
        Log.i(this.TAG, boot.toString());
        RequestBody body = RequestBody.create(ConfigUtil.JSON, boot.toString());
        OkHttpManager.getInstance().asyncPostJsonObjectByUrl(UrlConfig.URL + UrlConfig.UPDATE_STOCK, body, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.ItemReplenishmentPresenter.6
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                String str;
                String str2 = GoodsData.STOCK;
                try {
                    int json_code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    JSONArray data = jsonObject.getJSONArray("data");
                    Log.e(ItemReplenishmentPresenter.this.TAG, jsonObject.toString());
                    if (json_code != 1) {
                        ItemReplenishmentPresenter.this.showToast(msg);
                        ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading(msg);
                        ItemReplenishmentPresenter.this.dismissDialog();
                        return;
                    }
                    int i = 0;
                    while (i < data.length()) {
                        JSONObject temp = (JSONObject) data.get(i);
                        String code = temp.getString("code");
                        int stock = temp.getInt(str2);
                        int box_id = temp.getInt(GoodsData.BOX_ID);
                        ContentValues values = new ContentValues();
                        values.put(str2, Integer.valueOf(stock));
                        ItemReplenishmentPresenter.this.updateGoodsData(values, code, box_id, ConfigUtil.SINGLE);
                        if (ItemReplenishmentPresenter.this.goods_data == null) {
                            str = str2;
                        } else {
                            int k = 0;
                            while (k < ItemReplenishmentPresenter.this.goods_data.size()) {
                                String goods_code = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(k)).getCode();
                                String str3 = str2;
                                int boxId = ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(k)).getBox_id();
                                if (box_id == boxId && code.equals(goods_code)) {
                                    if (type.equals(ConfigUtil.UPDATE_BATCH)) {
                                        ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(k)).setUpdate_stock(0);
                                    }
                                    ((GoodsDataModel) ItemReplenishmentPresenter.this.goods_data.get(k)).setStock(stock);
                                }
                                k++;
                                str2 = str3;
                            }
                            str = str2;
                        }
                        i++;
                        str2 = str;
                    }
                    ItemReplenishmentPresenter.this.notice();
                    ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading(ConfigUtil.SUCCESS_SET);
                    ItemReplenishmentPresenter.this.dismissDialog();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() {
                ItemReplenishmentPresenter.this.itemReplenishmentView.showDialogLoading("network timeout");
                ItemReplenishmentPresenter.this.dismissDialog();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int updateGoodsData(ContentValues values, String code, int box_id, String type) {
        int status;
        SQLiteDatabase db = this.context.openOrCreateDatabase(DataSql.DB_NAME, 0, null);
        if (type.equals(ConfigUtil.MACHINE)) {
            status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, null, null);
        } else {
            status = db.update(DataSQLiteHelper.TB_NAME_GOODSDATA, values, "code = ? and box_id = ?", new String[]{code, box_id + ""});
        }
        db.close();
        return status;
    }

    public int getItem() {
        return this.itemReplenishmentView.getSelect();
    }
}
