package com.shuyu.gsyvideoplayer.model;

/* loaded from: classes2.dex */
public class GSYVideoModel {
    private String mTitle;
    private String mUrl;

    public GSYVideoModel(String url, String title) {
        this.mUrl = url;
        this.mTitle = title;
    }

    public String getUrl() {
        return this.mUrl;
    }

    public void setUrl(String url) {
        this.mUrl = url;
    }

    public String getTitle() {
        return this.mTitle;
    }

    public void setTitle(String title) {
        this.mTitle = title;
    }
}
