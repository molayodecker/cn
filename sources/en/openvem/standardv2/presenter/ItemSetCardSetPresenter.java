package en.openvem.standardv2.presenter;

import android.content.Context;
import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.model.ScreenModel;
import en.openvem.standardv2.module.main.activity_set.ItemSetAgeComActivity;
import en.openvem.standardv2.module.main.activity_set.ItemSetCardSetActivity;
import en.openvem.standardv2.module.main.activity_set.ItemSetDriverSerialActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.ui.ItemSetCardSetView;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/* loaded from: classes3.dex */
public class ItemSetCardSetPresenter {
    private Context context;
    private ItemSetCardSetView itemSetCardSetView;
    private String TAG = getClass().getSimpleName();
    private List<ScreenModel> data = new ArrayList();
    private Vector<File> mDevices = null;

    public ItemSetCardSetPresenter(Context context, ItemSetCardSetView itemSetCardSetView) {
        this.itemSetCardSetView = itemSetCardSetView;
        this.context = context;
    }

    public void getLvData() {
        getDevices();
        DataSql dataSql = new DataSql(this.context);
        List<Map<String, Object>> systemDataSqldata = dataSql.get_System_Data();
        String core_com = (String) systemDataSqldata.get(0).get(SystemData.CORE_COM);
        String iccard_com = (String) systemDataSqldata.get(0).get("iccard_com");
        String age_com = dataSql.getConfigValue(SystemData.AGE_COM, SystemData.age_com);
        dataSql.Close();
        systemDataSqldata.clear();
        ScreenModel screenModel = new ScreenModel();
        screenModel.setName("NONE");
        Context context = this.context;
        if (context instanceof ItemSetCardSetActivity) {
            if ("NONE".equals(iccard_com)) {
                screenModel.setSelected(true);
            }
        } else if (context instanceof ItemSetDriverSerialActivity) {
            if ("NONE".equals(core_com)) {
                screenModel.setSelected(true);
            }
        } else if ((context instanceof ItemSetAgeComActivity) && "NONE".equals(age_com)) {
            screenModel.setSelected(true);
        }
        this.data.add(screenModel);
        for (int i = 0; i < this.mDevices.size(); i++) {
            String name = this.mDevices.get(i).toString();
            if (!name.equals(ConfigUtil.pathname2)) {
                ScreenModel screenModel2 = new ScreenModel();
                screenModel2.setName(name);
                Context context2 = this.context;
                if (context2 instanceof ItemSetCardSetActivity) {
                    if (name.equals(iccard_com)) {
                        screenModel2.setSelected(true);
                    }
                } else if (context2 instanceof ItemSetDriverSerialActivity) {
                    if (name.equals(core_com)) {
                        screenModel2.setSelected(true);
                    }
                } else if ((context2 instanceof ItemSetAgeComActivity) && name.equals(age_com)) {
                    screenModel2.setSelected(true);
                }
                this.data.add(screenModel2);
            }
        }
        this.itemSetCardSetView.setLv_Screen_data(this.data);
    }

    private Vector<File> getDevices() {
        if (this.mDevices == null) {
            this.mDevices = new Vector<>();
            File dev = new File("/dev");
            File[] files = dev.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getPath().startsWith("/dev/tty")) {
                        this.mDevices.add(file);
                        Log.e(this.TAG, "Found new com device:" + file);
                    }
                }
            } else {
                Log.e(this.TAG, "Found not device: ");
            }
        }
        return this.mDevices;
    }

    public void clear() {
        List<ScreenModel> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
    }
}
