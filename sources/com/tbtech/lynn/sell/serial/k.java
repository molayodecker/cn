package com.tbtech.lynn.sell.serial;

/* loaded from: classes2.dex */
final class k implements b {
    private /* synthetic */ SerialOperation a;

    k(SerialOperation serialOperation) {
        this.a = serialOperation;
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void a(int i, int i2) {
        if (this.a.af == null || this.a.H) {
            return;
        }
        this.a.af.onOpenningCellListener(i, i2);
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void a(int i, int i2, int i3) {
        if (this.a.af == null || this.a.H) {
            return;
        }
        this.a.af.onOpenCellFailListener(i, i2, i3);
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void a(int i, String str) {
        if (this.a.ah != null) {
            this.a.ah.onCashErrorListener(i, str);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void a(String str) {
        String unused = this.a.a;
        StringBuilder sb = new StringBuilder("onParseData strJson = ");
        sb.append(str);
        sb.append(" --- m_bLock = ");
        sb.append(this.a.H);
        com.tbtech.lynn.sell.c.c.a();
        if (this.a.af == null || this.a.H) {
            return;
        }
        this.a.af.onReceiveData(str);
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void a(byte[] bArr) {
        if (this.a.ag == null || this.a.H) {
            return;
        }
        this.a.ag.onReceiveBuffer(bArr);
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void b(int i, int i2) {
        if (this.a.af == null || this.a.H) {
            return;
        }
        this.a.af.onOpenCellSuccessListener(i, i2);
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void b(int i, int i2, int i3) {
        if (this.a.ah != null) {
            this.a.ah.onCoinStatusListener(i, i2, i3);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void c(int i, int i2) {
        if (this.a.ah != null) {
            this.a.ah.onCashStorageSuccessListener(i, i2);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void d(int i, int i2) {
        if (this.a.ah != null) {
            this.a.ah.onCashStorageFailListener(i, i2);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void e(int i, int i2) {
        if (this.a.ah != null) {
            this.a.ah.onCashReceiveListener(i, i2);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void f(int i, int i2) {
        if (this.a.ah != null) {
            this.a.ah.onCashEnableStatusListener(i, i2);
        }
    }

    @Override // com.tbtech.lynn.sell.serial.b
    public final void g(int i, int i2) {
        if (this.a.ah != null) {
            if (com.tbtech.lynn.sell.b.b.z()) {
                this.a.ah.onCoinReceiveNumListener(i, i2);
            } else {
                this.a.forbidCoin(0);
                this.a.changeCoin(0, 1);
            }
        }
    }
}
