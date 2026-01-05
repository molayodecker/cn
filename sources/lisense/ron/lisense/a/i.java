package lisense.ron.lisense.a;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes3.dex */
class i implements Callback {
    final /* synthetic */ y a;
    final /* synthetic */ a b;

    i(a aVar, y yVar) {
        this.b = aVar;
        this.a = yVar;
    }

    public void a(Call call, IOException iOException) {
    }

    public void a(Call call, Response response) {
        if (response == null || !response.isSuccessful()) {
            return;
        }
        this.b.d(response.body().string(), this.a);
    }
}
