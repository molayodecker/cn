package lisense.ron.lisense.a;

import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes3.dex */
class j implements Runnable {
    final /* synthetic */ y a;
    final /* synthetic */ String b;
    final /* synthetic */ a c;

    j(a aVar, y yVar, String str) {
        this.c = aVar;
        this.a = yVar;
        this.b = str;
    }

    public void a() {
        y yVar = this.a;
        if (yVar != null) {
            try {
                yVar.a(new JSONObject(this.b));
            } catch (JSONException e) {
            }
        }
    }
}
