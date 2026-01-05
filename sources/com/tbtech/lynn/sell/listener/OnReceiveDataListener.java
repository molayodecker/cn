package com.tbtech.lynn.sell.listener;

/* loaded from: classes.dex */
public interface OnReceiveDataListener {
    void onDeviceIDListener(String str);

    void onOpenCellFailListener(int i, int i2, int i3);

    void onOpenCellSuccessListener(int i, int i2);

    void onOpenningCellListener(int i, int i2);

    void onReceiveData(String str);
}
