package com.qiniu.android.bigdata;

import com.qiniu.android.http.ProxyConfiguration;

/* loaded from: classes2.dex */
public final class Configuration implements Cloneable {
    public ProxyConfiguration proxy;
    public String pipelineHost = "https://pipeline.qiniu.com";
    public int connectTimeout = 3;
    public int responseTimeout = 10;

    public static Configuration copy(Configuration config) {
        if (config == null) {
            return new Configuration();
        }
        try {
            return config.m17clone();
        } catch (CloneNotSupportedException e) {
            return new Configuration();
        }
    }

    /* renamed from: clone, reason: merged with bridge method [inline-methods] */
    public Configuration m17clone() throws CloneNotSupportedException {
        return (Configuration) super.clone();
    }
}
