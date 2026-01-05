package com.danikula.videocache.headers;

import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class EmptyHeadersInjector implements HeaderInjector {
    @Override // com.danikula.videocache.headers.HeaderInjector
    public Map<String, String> addHeaders(String url) {
        return new HashMap();
    }
}
