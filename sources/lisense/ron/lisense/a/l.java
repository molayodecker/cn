package lisense.ron.lisense.a;

import android.graphics.Bitmap;

/* loaded from: classes3.dex */
class l implements Runnable {
    final /* synthetic */ x a;
    final /* synthetic */ Bitmap b;
    final /* synthetic */ a c;

    l(a aVar, x xVar, Bitmap bitmap) {
        this.c = aVar;
        this.a = xVar;
        this.b = bitmap;
    }

    public void a() {
        x xVar = this.a;
        if (xVar != null) {
            try {
                xVar.a(this.b);
            } catch (Exception e) {
            }
        }
    }
}
