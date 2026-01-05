package lisense.ron.lisense.a;

/* loaded from: classes3.dex */
class k implements Runnable {
    final /* synthetic */ w a;
    final /* synthetic */ byte[] b;
    final /* synthetic */ a c;

    k(a aVar, w wVar, byte[] bArr) {
        this.c = aVar;
        this.a = wVar;
        this.b = bArr;
    }

    public void a() {
        w wVar = this.a;
        if (wVar != null) {
            try {
                wVar.a(this.b);
            } catch (Exception e) {
            }
        }
    }
}
