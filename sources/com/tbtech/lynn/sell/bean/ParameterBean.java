package com.tbtech.lynn.sell.bean;

import java.io.Serializable;
import java.util.List;

/* loaded from: classes2.dex */
public class ParameterBean implements Serializable {
    private static final long serialVersionUID = 1;
    public List data;

    public List getData() {
        return this.data;
    }

    public void setData(List list) {
        this.data = list;
    }

    public String toString() {
        return "ParameterBean [data=" + this.data + "]";
    }
}
