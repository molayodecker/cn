package com.qiniu.android.common;

import com.google.android.exoplayer2.text.ttml.TtmlNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class ZoneInfo {
    private static int DOMAIN_FROZEN_SECONDS = 600;
    public static final String EmptyRegionId = "sdkEmptyRegionId";
    public static final String SDKDefaultIOHost = "sdkDefaultIOHost";
    public List<String> allHosts;
    public JSONObject detailInfo;
    public final List<String> domains;
    public final List<String> old_domains;
    public final String regionId;
    public final int ttl;

    public static ZoneInfo buildInfo(List<String> mainHosts, String regionId) {
        return buildInfo(mainHosts, null, regionId);
    }

    public static ZoneInfo buildInfo(List<String> mainHosts, List<String> oldHosts, String regionId) {
        if (mainHosts == null) {
            return null;
        }
        HashMap<String, Object> up = new HashMap<>();
        up.put("domains", mainHosts);
        if (oldHosts != null) {
            up.put("old", oldHosts);
        }
        if (regionId == null) {
            regionId = EmptyRegionId;
        }
        HashMap<String, Object> info = new HashMap<>();
        info.put("ttl", 86400000);
        info.put(TtmlNode.TAG_REGION, regionId);
        info.put("up", up);
        JSONObject object = new JSONObject(info);
        try {
            ZoneInfo zoneInfo = buildFromJson(object);
            return zoneInfo;
        } catch (JSONException e) {
            return null;
        }
    }

    private ZoneInfo(int ttl, String regionId, List<String> domains, List<String> old_domains) {
        this.ttl = ttl;
        this.regionId = regionId;
        this.domains = domains;
        this.old_domains = old_domains;
    }

    public static ZoneInfo buildFromJson(JSONObject obj) throws JSONException {
        if (obj == null) {
            return null;
        }
        int ttl = obj.optInt("ttl");
        String regionId = obj.optString(TtmlNode.TAG_REGION);
        if (regionId == null) {
            regionId = EmptyRegionId;
        }
        JSONObject up = obj.optJSONObject("up");
        if (up == null) {
            return null;
        }
        List<String> allHosts = new ArrayList<>();
        List<String> domains = new ArrayList<>();
        JSONArray domainsJson = up.optJSONArray("domains");
        if (domainsJson != null && domainsJson.length() > 0) {
            for (int i = 0; i < domainsJson.length(); i++) {
                String domain = domainsJson.optString(i);
                if (domain != null && domain.length() > 0) {
                    domains.add(domain);
                    allHosts.add(domain);
                }
            }
        }
        List<String> old_domains = new ArrayList<>();
        JSONArray old_domainsJson = up.optJSONArray("old");
        if (old_domainsJson != null && old_domainsJson.length() > 0) {
            for (int i2 = 0; i2 < old_domainsJson.length(); i2++) {
                String domain2 = old_domainsJson.optString(i2);
                if (domain2 != null && domain2.length() > 0) {
                    old_domains.add(domain2);
                    allHosts.add(domain2);
                }
            }
        }
        int i3 = domains.size();
        if (i3 == 0 && old_domains.size() == 0) {
            return null;
        }
        ZoneInfo zoneInfo = new ZoneInfo(ttl, regionId, domains, old_domains);
        zoneInfo.detailInfo = obj;
        zoneInfo.allHosts = allHosts;
        return zoneInfo;
    }

    public String getRegionId() {
        return this.regionId;
    }

    public String toString() {
        Map<String, Object> m = new HashMap<>();
        m.put("ttl", Integer.valueOf(this.ttl));
        m.put("allHost", this.allHosts);
        return new JSONObject(m).toString();
    }

    public static class UploadServerGroup {
        public final ArrayList<String> allHosts;
        public final ArrayList<String> backup;
        public final String info;
        public final ArrayList<String> main;

        public static UploadServerGroup buildInfoFromJson(JSONObject jsonObject) throws JSONException {
            if (jsonObject == null) {
                return null;
            }
            String info = null;
            ArrayList<String> main = new ArrayList<>();
            ArrayList<String> backup = new ArrayList<>();
            ArrayList<String> allHosts = new ArrayList<>();
            try {
                info = jsonObject.getString("info");
            } catch (JSONException e) {
            }
            try {
                JSONArray mainArray = jsonObject.getJSONArray("main");
                for (int i = 0; i < mainArray.length(); i++) {
                    String item = mainArray.getString(i);
                    main.add(item);
                    allHosts.add(item);
                }
            } catch (JSONException e2) {
            }
            try {
                JSONArray mainArray2 = jsonObject.getJSONArray("backup");
                for (int i2 = 0; i2 < mainArray2.length(); i2++) {
                    String item2 = mainArray2.getString(i2);
                    main.add(item2);
                    allHosts.add(item2);
                }
            } catch (JSONException e3) {
            }
            return new UploadServerGroup(info, main, backup, allHosts);
        }

        public UploadServerGroup(String info, ArrayList<String> main, ArrayList<String> backup, ArrayList<String> allHosts) {
            this.info = info;
            this.main = main;
            this.backup = backup;
            this.allHosts = allHosts;
        }
    }
}
