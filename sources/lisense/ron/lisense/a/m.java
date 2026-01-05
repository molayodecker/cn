package lisense.ron.lisense.a;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

/* loaded from: classes3.dex */
class m implements Callback {
    final /* synthetic */ v a;
    final /* synthetic */ a b;

    m(a aVar, v vVar) {
        this.b = aVar;
        this.a = vVar;
    }

    public void a(Call call, IOException iOException) {
        iOException.printStackTrace();
    }

    public void a(Call call, Response response) {
        if (response == null || !response.isSuccessful()) {
            return;
        }
        this.b.b(response.body().string(), this.a);
    }
}
