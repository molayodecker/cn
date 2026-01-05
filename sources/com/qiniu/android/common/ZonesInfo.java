package com.qiniu.android.common;

import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class ZonesInfo {
    public final ArrayList<ZoneInfo> zonesInfo;

    public ZonesInfo(ArrayList<ZoneInfo> zonesInfo) {
        this.zonesInfo = zonesInfo;
    }

    public static ZonesInfo createZonesInfo(JSONObject jsonObject) throws JSONException {
        ArrayList<ZoneInfo> zonesInfo = new ArrayList<>();
        try {
            JSONArray hosts = jsonObject.getJSONArray("hosts");
            for (int i = 0; i < hosts.length(); i++) {
                ZoneInfo zoneInfo = ZoneInfo.buildFromJson(hosts.getJSONObject(i));
                if (zoneInfo != null) {
                    zonesInfo.add(zoneInfo);
                }
            }
        } catch (JSONException e) {
        }
        return new ZonesInfo(zonesInfo);
    }
}
