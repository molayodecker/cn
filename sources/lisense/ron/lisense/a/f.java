package lisense.ron.lisense.a;

import android.graphics.BitmapFactory;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes3.dex */
class f implements Callback {
    final /* synthetic */ x a;
    final /* synthetic */ a b;

    f(a aVar, x xVar) {
        this.b = aVar;
        this.a = xVar;
    }

    public void a(Call call, IOException iOException) {
        this.b.d.post(new g(this, iOException));
        iOException.printStackTrace();
    }

    public void a(Call call, Response response) throws IOException {
        if (response == null || !response.isSuccessful()) {
            return;
        }
        byte[] bArrBytes = response.body().bytes();
        this.b.a(BitmapFactory.decodeByteArray(bArrBytes, 0, bArrBytes.length), this.a);
        System.out.println(bArrBytes.length);
    }
}
