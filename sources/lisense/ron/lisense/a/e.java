package lisense.ron.lisense.a;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes3.dex */
class e implements Callback {
    final /* synthetic */ w a;
    final /* synthetic */ a b;

    e(a aVar, w wVar) {
        this.b = aVar;
        this.a = wVar;
    }

    public void a(Call call, IOException iOException) {
    }

    public void a(Call call, Response response) {
        if (response == null || !response.isSuccessful()) {
            return;
        }
        this.b.a(response.body().bytes(), this.a);
    }
}
