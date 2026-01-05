package en.openvem.standardv2.presenter;

import android.graphics.Bitmap;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.SmallPickGoodsView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SmallPickGoodsPresrenCmpl {
    private SmallPickGoodsView smallPickGoodsView;
    private String TAG = "SmallPickGoodsPresrenCmpl";
    List<GoodsDataModel> list = null;
    public boolean isScan = false;

    public SmallPickGoodsPresrenCmpl(SmallPickGoodsView smallPickGoodsView) {
        this.smallPickGoodsView = null;
        this.smallPickGoodsView = smallPickGoodsView;
    }

    public void getPickupData(final String pickup_code) {
        this.isScan = true;
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.PICKUP_CODE + pickup_code, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.SmallPickGoodsPresrenCmpl.1
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) throws JSONException {
                try {
                    int code = jsonObject.getInt("code");
                    String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                    Log.e(SmallPickGoodsPresrenCmpl.this.TAG, jsonObject.toString());
                    if (code == 1) {
                        if (SmallPickGoodsPresrenCmpl.this.list == null) {
                            SmallPickGoodsPresrenCmpl.this.list = new ArrayList();
                        } else {
                            SmallPickGoodsPresrenCmpl.this.listClear(false);
                        }
                        int order_id = jsonObject.getJSONObject("data").getJSONObject(ConfigUtil.alipay_order_type).getInt("order_id");
                        String order_no = jsonObject.getJSONObject("data").getJSONObject(ConfigUtil.alipay_order_type).getString("order_no");
                        JSONArray goods_list = jsonObject.getJSONObject("data").getJSONArray("goods_list");
                        for (int i = 0; i < goods_list.length(); i++) {
                            JSONObject temp = (JSONObject) goods_list.get(i);
                            String goodscode = temp.getString("code");
                            int goods_num = temp.getInt("goods_num");
                            int box_id = temp.getInt(GoodsData.BOX_ID);
                            SmallPickGoodsPresrenCmpl.this.smallPickGoodsView.selectGoods(goodscode, box_id, goods_num, SmallPickGoodsPresrenCmpl.this.list);
                        }
                        Log.e(SmallPickGoodsPresrenCmpl.this.TAG, "list:" + SmallPickGoodsPresrenCmpl.this.list.toString());
                        SmallPickGoodsPresrenCmpl.this.smallPickGoodsView.showPickGoods(SmallPickGoodsPresrenCmpl.this.list, order_id, order_no, pickup_code);
                        return;
                    }
                    SmallPickGoodsPresrenCmpl.this.isScan = false;
                    SmallPickGoodsPresrenCmpl.this.smallPickGoodsView.showToast(msg);
                } catch (Exception e) {
                    SmallPickGoodsPresrenCmpl.this.isScan = false;
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws IOException {
                SmallPickGoodsPresrenCmpl.this.isScan = false;
                String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                SmallPickGoodsPresrenCmpl.this.smallPickGoodsView.showToast(msg);
            }
        });
    }

    public void listClear(boolean status) {
        if (this.list != null) {
            for (int i = 0; i < this.list.size(); i++) {
                Bitmap delBitmap = this.list.get(i).getBitmap();
                if (delBitmap != null && !delBitmap.isRecycled()) {
                    delBitmap.recycle();
                    Log.e(this.TAG, "recycle()");
                }
            }
            this.list.clear();
            if (status) {
                this.list = null;
            }
        }
    }
}
