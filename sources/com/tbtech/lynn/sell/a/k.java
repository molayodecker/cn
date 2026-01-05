package com.tbtech.lynn.sell.a;

/* loaded from: classes2.dex */
final class k implements com.tbtech.lynn.sell.c.m {
    private /* synthetic */ d a;
    private final /* synthetic */ String b;

    k(d dVar, String str) {
        this.a = dVar;
        this.b = str;
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a() {
    }

    @Override // com.tbtech.lynn.sell.c.m
    public final void a(String str) {
        StringBuilder sb = new StringBuilder("url = ");
        sb.append(this.b);
        sb.append("  uploadPostJson onReqSucceed result = ");
        sb.append(str);
        com.tbtech.lynn.sell.c.c.a();
    }
}
