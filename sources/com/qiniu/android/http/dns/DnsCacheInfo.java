package com.qiniu.android.http.dns;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class DnsCacheInfo implements Serializable {
    private String currentTime;
    private ConcurrentHashMap<String, List<IDnsNetworkAddress>> info;
    private String localIp;

    public static DnsCacheInfo createDnsCacheInfoByData(byte[] jsonData) throws JSONException {
        if (jsonData == null) {
            return null;
        }
        try {
            JSONObject cacheInfoJSONObject = new JSONObject(new String(jsonData));
            String currentTime = null;
            String localIp = null;
            ConcurrentHashMap<String, List<IDnsNetworkAddress>> info = new ConcurrentHashMap<>();
            try {
                currentTime = cacheInfoJSONObject.getString("currentTime");
            } catch (Exception e) {
            }
            try {
                localIp = cacheInfoJSONObject.getString("localIp");
            } catch (Exception e2) {
            }
            JSONObject infoMapJSONObject = null;
            try {
                infoMapJSONObject = cacheInfoJSONObject.getJSONObject("info");
            } catch (Exception e3) {
            }
            if (currentTime == null || localIp == null || infoMapJSONObject == null) {
                return null;
            }
            Iterator<String> it = infoMapJSONObject.keys();
            while (it.hasNext()) {
                String key = it.next();
                try {
                    List<IDnsNetworkAddress> addressList = new ArrayList<>();
                    JSONArray addressJSONArray = infoMapJSONObject.getJSONArray(key);
                    for (int i = 0; i < addressJSONArray.length(); i++) {
                        DnsNetworkAddress address = DnsNetworkAddress.address(addressJSONArray.getJSONObject(i));
                        addressList.add(address);
                    }
                    int i2 = addressList.size();
                    if (i2 > 0) {
                        info.put(key, addressList);
                    }
                } catch (Exception e4) {
                }
            }
            return new DnsCacheInfo(currentTime, localIp, info);
        } catch (Exception e5) {
            return null;
        }
    }

    public DnsCacheInfo() {
    }

    public DnsCacheInfo(String currentTime, String localIp, ConcurrentHashMap<String, List<IDnsNetworkAddress>> info) {
        this.currentTime = currentTime;
        this.localIp = localIp;
        this.info = info;
    }

    String getCurrentTime() {
        return this.currentTime;
    }

    String getLocalIp() {
        return this.localIp;
    }

    public ConcurrentHashMap<String, List<IDnsNetworkAddress>> getInfo() {
        return this.info;
    }

    void setCurrentTime(String currentTime) {
        this.currentTime = currentTime;
    }

    void setLocalIp(String localIp) {
        this.localIp = localIp;
    }

    public void setInfo(ConcurrentHashMap<String, List<IDnsNetworkAddress>> info) {
        this.info = info;
    }

    public String cacheKey() {
        return this.localIp;
    }

    public byte[] toJsonData() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.putOpt("currentTime", this.currentTime);
        } catch (JSONException e) {
        }
        try {
            jSONObject.putOpt("localIp", this.currentTime);
        } catch (JSONException e2) {
        }
        JSONObject infoMapJSONObject = new JSONObject();
        for (String key : this.info.keySet()) {
            List<IDnsNetworkAddress> addressList = this.info.get(key);
            JSONArray addressJSONArray = new JSONArray();
            if (addressList != null) {
                for (IDnsNetworkAddress address : addressList) {
                    if (address instanceof DnsNetworkAddress) {
                        try {
                            infoMapJSONObject.put(key, ((DnsNetworkAddress) address).toJson());
                        } catch (JSONException e3) {
                        }
                    }
                }
            }
            if (addressJSONArray.length() > 0) {
                try {
                    infoMapJSONObject.put(key, addressJSONArray);
                } catch (JSONException e4) {
                }
            }
        }
        try {
            jSONObject.putOpt("info", infoMapJSONObject);
        } catch (JSONException e5) {
        }
        return jSONObject.toString().getBytes();
    }

    public String toString() {
        return "{\"currentTime\":\"" + this.currentTime + "\", \"localIp\":\"" + this.localIp + "\"}";
    }
}
