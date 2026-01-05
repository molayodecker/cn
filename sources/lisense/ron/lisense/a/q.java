package lisense.ron.lisense.a;

/* loaded from: classes3.dex */
class q implements Runnable {
    final /* synthetic */ p a;

    q(p pVar) {
        this.a = pVar;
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
