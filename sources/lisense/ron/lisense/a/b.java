package lisense.ron.lisense.a;

/* loaded from: classes3.dex */
class b implements Runnable {
    final /* synthetic */ v a;
    final /* synthetic */ String b;
    final /* synthetic */ a c;

    b(a aVar, v vVar, String str) {
        this.c = aVar;
        this.a = vVar;
        this.b = str;
    }

    public void a() {
        v vVar = this.a;
        if (vVar != null) {
            try {
                vVar.a(this.b);
            } catch (Exception e) {
            }
        }
    }
}
