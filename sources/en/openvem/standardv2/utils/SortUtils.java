package en.openvem.standardv2.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes3.dex */
public class SortUtils {
    public static String formatUrlParam(Map<String, String> param, String encode, boolean isLower) {
        try {
            List<Map.Entry<String, String>> itmes = new ArrayList<>(param.entrySet());
            Collections.sort(itmes, new Comparator<Map.Entry<String, String>>() { // from class: en.openvem.standardv2.utils.SortUtils.1
                @Override // java.util.Comparator
                public int compare(Map.Entry<String, String> o1, Map.Entry<String, String> o2) {
                    return o1.getKey().toString().compareTo(o2.getKey());
                }
            });
            StringBuffer sb = new StringBuffer();
            for (Map.Entry<String, String> item : itmes) {
                if (StringUtil.isNotBlank(item.getKey())) {
                    String key = item.getKey();
                    String val = item.getValue();
                    if (isLower) {
                        sb.append(key.toLowerCase() + "=" + val);
                    } else {
                        sb.append(key + "=" + val);
                    }
                    sb.append("&");
                }
            }
            String params = sb.toString();
            return !params.isEmpty() ? params.substring(0, params.length() - 1) : params;
        } catch (Exception e) {
            return "";
        }
    }

    public static Map<String, String> jsonToHashMap(JSONObject jsonObject) {
        Map<String, String> map = new HashMap<>();
        Iterator it = jsonObject.keys();
        while (it.hasNext()) {
            String key = String.valueOf(it.next());
            String value = jsonObject.optString(key);
            map.put(key, value);
        }
        return map;
    }
}
