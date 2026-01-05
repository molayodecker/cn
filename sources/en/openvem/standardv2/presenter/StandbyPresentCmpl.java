package en.openvem.standardv2.presenter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.facebook.common.util.UriUtil;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.model.AdDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.ui.StandbyView;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class StandbyPresentCmpl {
    private AdDataModel adDataModel;
    private Context context;
    private boolean re_getAd;
    private StandbyView standbyView;
    private String TAG = getClass().getSimpleName();
    private List<AdDataModel> adData = new ArrayList();
    private int pos = 0;
    private List<Integer> videoPos = new ArrayList();
    private boolean re_video = false;
    List<GoodsDataModel> dataModels = new ArrayList();
    private Handler handler = new Handler(Looper.myLooper());

    public StandbyPresentCmpl(StandbyView standbyView, Context context) {
        this.re_getAd = false;
        this.standbyView = standbyView;
        this.context = context;
        this.re_getAd = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void get_GoodsData_Data(Handler handler, List<GoodsDataModel> list) {
        DataSql installDataSql = new DataSql(this.context);
        installDataSql.get_GoodsData_Data_hg(list);
        installDataSql.Close();
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [en.openvem.standardv2.presenter.StandbyPresentCmpl$1] */
    public void getDataList() {
        new Thread() { // from class: en.openvem.standardv2.presenter.StandbyPresentCmpl.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                StandbyPresentCmpl standbyPresentCmpl = StandbyPresentCmpl.this;
                standbyPresentCmpl.get_GoodsData_Data(standbyPresentCmpl.handler, StandbyPresentCmpl.this.dataModels);
                StandbyPresentCmpl.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.presenter.StandbyPresentCmpl.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        StandbyPresentCmpl.this.standbyView.initData(StandbyPresentCmpl.this.dataModels);
                    }
                });
            }
        }.start();
    }

    public void get_V2_Ad() {
        this.re_getAd = false;
        OkHttpManager.getInstance().asyncJsonObjectHeaderByUrl(UrlConfig.URL + UrlConfig.GET_V2_AD, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.presenter.StandbyPresentCmpl.2
            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onResponse(JSONObject jsonObject) {
                try {
                    String vide_msg = jsonObject.toString();
                    DataSql d = new DataSql(StandbyPresentCmpl.this.context);
                    d.save_video(vide_msg);
                    d.Close();
                    StandbyPresentCmpl.this.re_getAd = true;
                    StandbyPresentCmpl.this.setVideo(vide_msg);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
            public void onError() throws JSONException {
                StandbyPresentCmpl.this.get_V2_Ad();
                if (!StandbyPresentCmpl.this.re_video) {
                    DataSql d = new DataSql(StandbyPresentCmpl.this.context);
                    String vide_msg = d.get_video();
                    d.Close();
                    StandbyPresentCmpl.this.setVideo(vide_msg);
                }
                Log.e(StandbyPresentCmpl.this.TAG, "网络超时---error");
            }
        });
    }

    public void startPlay() throws JSONException {
        int i;
        int postion;
        List<Integer> list = this.videoPos;
        if (list == null) {
            return;
        }
        if (this.pos < list.size() && (postion = this.videoPos.get(this.pos).intValue()) < this.adData.size()) {
            PostUtil.playCount(this.adData.get(postion).getId());
        }
        int size = this.videoPos.size();
        int i2 = this.pos;
        if (i2 < size - 1) {
            i = i2 + 1;
            this.pos = i;
        } else {
            i = 0;
        }
        this.pos = i;
        Log.e(this.TAG, this.pos + "==第几个视频");
        if (this.pos < this.videoPos.size()) {
            int postion2 = this.videoPos.get(this.pos).intValue();
            Log.i(this.TAG, this.pos + "==videoPosvideoPos");
            if (postion2 < this.adData.size()) {
                this.standbyView.startPlay(postion2, this.adData.get(postion2).getVideo_url());
            }
        }
    }

    public void initBanner() {
        List<AdDataModel> list = this.adData;
        if (list != null && list.size() < 1) {
            if (this.context.getResources().getConfiguration().orientation == 2) {
                List<Object> data_image_center = new ArrayList<>();
                data_image_center.add(Integer.valueOf(R.mipmap.standby_center1));
                AdDataModel adDataModel = new AdDataModel();
                this.adDataModel = adDataModel;
                adDataModel.setType("image");
                this.adDataModel.setSize(2);
                this.adDataModel.setImages(data_image_center);
                this.adData.add(this.adDataModel);
                List<Object> data_image_bottom = new ArrayList<>();
                data_image_bottom.add(Integer.valueOf(R.mipmap.standby_bottom1));
                AdDataModel adDataModel2 = new AdDataModel();
                this.adDataModel = adDataModel2;
                adDataModel2.setType("image");
                this.adDataModel.setSize(1);
                this.adDataModel.setImages(data_image_bottom);
                this.adData.add(this.adDataModel);
            } else {
                List<Object> data_image = new ArrayList<>();
                data_image.add(Integer.valueOf(R.mipmap.standby_top1));
                AdDataModel adDataModel3 = new AdDataModel();
                this.adDataModel = adDataModel3;
                adDataModel3.setType("image");
                this.adDataModel.setSize(1);
                this.adDataModel.setImages(data_image);
                this.adData.add(this.adDataModel);
                List<Object> data_image_center2 = new ArrayList<>();
                data_image_center2.add(Integer.valueOf(R.mipmap.standby_center1));
                AdDataModel adDataModel4 = new AdDataModel();
                this.adDataModel = adDataModel4;
                adDataModel4.setType("image");
                this.adDataModel.setSize(1);
                this.adDataModel.setImages(data_image_center2);
                this.adData.add(this.adDataModel);
                List<Object> data_image_bottom2 = new ArrayList<>();
                data_image_bottom2.add(Integer.valueOf(R.mipmap.standby_bottom1));
                AdDataModel adDataModel5 = new AdDataModel();
                this.adDataModel = adDataModel5;
                adDataModel5.setType("image");
                this.adDataModel.setSize(1);
                this.adDataModel.setImages(data_image_bottom2);
                this.adData.add(this.adDataModel);
            }
        }
        this.standbyView.initView(this.adData);
    }

    public void mqttUpdate(String topic, String msg) throws JSONException {
        try {
            JSONObject data = new JSONObject(msg);
            data.getString(UriUtil.LOCAL_CONTENT_SCHEME);
            String method = data.getString("method");
            Log.e(this.TAG, topic);
            switch (method) {
                case "device.banner.get":
                    startTimeGetAd();
                    return;
                default:
                    return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        e.printStackTrace();
    }

    public void clearData() {
        List<AdDataModel> list = this.adData;
        if (list != null) {
            list.clear();
            this.adData = null;
        }
        List<Integer> list2 = this.videoPos;
        if (list2 != null) {
            list2.clear();
            this.videoPos = null;
        }
    }

    public void startTimeGetAd() {
        if (this.re_getAd) {
            get_V2_Ad();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:16:0x006d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void setVideo(java.lang.String r23) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 1562
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.presenter.StandbyPresentCmpl.setVideo(java.lang.String):void");
    }
}
