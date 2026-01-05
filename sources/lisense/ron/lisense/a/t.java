package lisense.ron.lisense.a;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes3.dex */
class t implements Callback {
    final /* synthetic */ y a;
    final /* synthetic */ a b;

    t(a aVar, y yVar) {
        this.b = aVar;
        this.a = yVar;
    }

    public void a(Call call, IOException iOException) {
        iOException.printStackTrace();
        this.b.d.post(new u(this));
    }

    public void a(Call call, Response response) {
        if (response == null || !response.isSuccessful()) {
            return;
        }
        this.b.d(response.body().string(), this.a);
    }
}
