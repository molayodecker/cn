package lisense.ron.lisense.a;

/* loaded from: classes3.dex */
class o implements Runnable {
    final /* synthetic */ n a;

    o(n nVar) {
        this.a = nVar;
    }

    public void a() {
        if (this.a.a != null) {
            try {
                this.a.a.a();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
