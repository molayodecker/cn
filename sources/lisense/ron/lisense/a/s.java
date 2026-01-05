package lisense.ron.lisense.a;

/* loaded from: classes3.dex */
class s implements Runnable {
    final /* synthetic */ r a;

    s(r rVar) {
        this.a = rVar;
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
