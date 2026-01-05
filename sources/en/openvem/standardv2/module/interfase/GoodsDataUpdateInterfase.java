package en.openvem.standardv2.module.interfase;

import org.json.JSONArray;

/* loaded from: classes3.dex */
public interface GoodsDataUpdateInterfase {
    void postTem(String tem, String hum);

    void update();

    void update(String code, int code_status);

    void updateStock(JSONArray code_stock);
}
