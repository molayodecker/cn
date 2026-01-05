package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xpath.internal.CachedXPathAPI;
import org.w3c.dom.Document;

/* loaded from: classes2.dex */
public class CachedXPathAPIHolder {
    static ThreadLocal local = new ThreadLocal();
    static ThreadLocal localDoc = new ThreadLocal();

    public static CachedXPathAPI getCachedXPathAPI() {
        CachedXPathAPI cachedXPathAPI = (CachedXPathAPI) local.get();
        if (cachedXPathAPI != null) {
            return cachedXPathAPI;
        }
        CachedXPathAPI cachedXPathAPI2 = new CachedXPathAPI();
        local.set(cachedXPathAPI2);
        localDoc.set(null);
        return cachedXPathAPI2;
    }

    public static void setDoc(Document document) {
        if (localDoc.get() != document) {
            CachedXPathAPI cachedXPathAPI = (CachedXPathAPI) local.get();
            if (cachedXPathAPI != null) {
                cachedXPathAPI.getXPathContext().reset();
                localDoc.set(document);
            } else {
                local.set(new CachedXPathAPI());
                localDoc.set(document);
            }
        }
    }
}
