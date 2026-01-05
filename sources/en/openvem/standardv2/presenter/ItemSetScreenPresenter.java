package en.openvem.standardv2.presenter;

import android.content.Context;
import en.openvem.standardv2.model.ScreenModel;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.ui.ItemSetScreenView;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public class ItemSetScreenPresenter {
    private Context context;
    private ItemSetScreenView itemSetScreenView;
    private String TAG = getClass().getSimpleName();
    private List<ScreenModel> data = new ArrayList();

    public ItemSetScreenPresenter(Context context, ItemSetScreenView itemSetScreenView) {
        this.itemSetScreenView = itemSetScreenView;
        this.context = context;
    }

    public void initData() {
        DataSql dataSql = new DataSql(this.context);
        int status_screen = ((Integer) dataSql.get_System_Data().get(0).get(SystemData.SHOPPING_STATUS)).intValue();
        dataSql.Close();
        if (this.data == null) {
            this.data = new ArrayList();
        }
        ScreenModel screenMsg = new ScreenModel();
        screenMsg.setName("Portrait screen(18.5/21.5/32 inches)");
        screenMsg.setScreen_id(5);
        if (status_screen == 5) {
            screenMsg.setSelected(true);
        } else {
            screenMsg.setSelected(false);
        }
        this.data.add(screenMsg);
    }

    public void getLvData() {
        this.itemSetScreenView.setLv_Screen_data(this.data);
    }

    public void clear() {
        List<ScreenModel> list = this.data;
        if (list != null) {
            list.clear();
            this.data = null;
        }
    }
}
