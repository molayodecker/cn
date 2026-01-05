package lisense.ron.lisense.a;

import java.io.IOException;

/* loaded from: classes3.dex */
class g implements Runnable {
    final /* synthetic */ IOException a;
    final /* synthetic */ f b;

    g(f fVar, IOException iOException) {
        this.b = fVar;
        this.a = iOException;
    }

    public void a() {
        if (this.b.a != null) {
            try {
                this.b.a.a(this.a);
            } catch (Exception e) {
            }
        }
    }
}
