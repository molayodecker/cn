package com.tbtech.lynn.sell.listener;

/* loaded from: classes2.dex */
public interface BanknoteMachineListener {
    void onCashEnableStatusListener(int i, int i2);

    void onCashErrorListener(int i, String str);

    void onCashReceiveListener(int i, int i2);

    void onCashStorageFailListener(int i, int i2);

    void onCashStorageSuccessListener(int i, int i2);

    void onCoinReceiveNumListener(int i, int i2);

    void onCoinStatusListener(int i, int i2, int i3);
}
