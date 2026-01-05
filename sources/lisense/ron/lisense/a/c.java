package lisense.ron.lisense.a;

import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;
import org.json.JSONObject;

/* loaded from: classes3.dex */
class c implements Callback {
    final /* synthetic */ y a;
    final /* synthetic */ a b;

    c(a aVar, y yVar) {
        this.b = aVar;
        this.a = yVar;
    }

    public void a(Call call, IOException iOException) {
        iOException.printStackTrace();
        this.b.d.post(new d(this));
    }

    public void a(Call call, Response response) {
        y yVar;
        if (response == null || !response.isSuccessful() || (yVar = this.a) == null) {
            return;
        }
        try {
            yVar.a(new JSONObject(response.body().string()));
        } catch (Exception e) {
        }
    }
}
