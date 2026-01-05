package com.tbtech.lynn.sell.a;

import android.content.Context;
import android.content.IntentFilter;
import com.csht.peate.libdevjni.Kaypad;
import com.tbtech.lynn.sell.broadcast.NetWorkConnectReceiver;
import en.openvem.standardv2.config.WxPayUtil;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONObject;
import tv.danmaku.ijk.media.player.IjkMediaMeta;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/* loaded from: classes2.dex */
public class d {
    private TimerTask A;
    private m C;
    public n a;
    private NetWorkConnectReceiver c;
    private Context d;
    private String g;
    private String h;
    private final String i;
    private final int l;
    private final int m;
    private String n;
    private String o;
    private int p;
    private final String q;
    private a r;
    private final int u;
    private final int v;
    private final int w;
    private final int y;
    private Timer z;
    private final String b = d.class.getName();
    private boolean e = false;
    private String f = "";
    private String j = "";
    private int k = 0;
    private String s = "";
    private int t = 1;
    private int x = 0;
    private com.tbtech.lynn.sell.broadcast.a B = new e(this);

    public d(Context context) {
        this.g = "";
        this.h = "";
        this.n = "";
        this.o = "";
        this.p = 39365;
        this.d = context;
        m();
        NetWorkConnectReceiver netWorkConnectReceiver = this.c;
        if (netWorkConnectReceiver != null) {
            this.d.unregisterReceiver(netWorkConnectReceiver);
        }
        this.c = new NetWorkConnectReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        this.d.registerReceiver(this.c, intentFilter);
        this.c.setOnNetworkListe(this.B);
        try {
            Kaypad kaypad = new Kaypad();
            this.g = kaypad.getUidData();
            kaypad.release_Kaypad();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.o = com.tbtech.lynn.sell.c.n.a(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP);
        this.p = com.tbtech.lynn.sell.c.n.b("port", this.p);
        this.h = com.tbtech.lynn.sell.c.n.b("device_id_sdk", this.h);
        this.n = "vending";
    }

    private void a(String str) {
        com.tbtech.lynn.sell.c.c.a();
        JSONObject jSONObjectA = com.tbtech.lynn.sell.c.b.a(str);
        if (jSONObjectA != null && str.contains("\"device\":\"command\"") && str.contains("enable")) {
            a(com.tbtech.lynn.sell.c.b.b(jSONObjectA, "enable"));
        }
    }

    private void a(String str, Map map) {
        com.tbtech.lynn.sell.c.f.a().a(str, map, new k(this, str));
    }

    private void b() {
        m();
        NetWorkConnectReceiver netWorkConnectReceiver = this.c;
        if (netWorkConnectReceiver != null) {
            this.d.unregisterReceiver(netWorkConnectReceiver);
        }
        this.c = new NetWorkConnectReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        this.d.registerReceiver(this.c, intentFilter);
        this.c.setOnNetworkListe(this.B);
        try {
            Kaypad kaypad = new Kaypad();
            this.g = kaypad.getUidData();
            kaypad.release_Kaypad();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.o = com.tbtech.lynn.sell.c.n.a(IjkMediaPlayer.OnNativeInvokeListener.ARG_IP);
        this.p = com.tbtech.lynn.sell.c.n.b("port", this.p);
        this.h = com.tbtech.lynn.sell.c.n.b("device_id_sdk", this.h);
        this.n = "vending";
    }

    static /* synthetic */ void b(d dVar) {
        String str;
        HashMap map = new HashMap();
        if (!c(dVar.f)) {
            map.put("mac", dVar.f);
        }
        if (!c(dVar.g)) {
            map.put("uid_data", dVar.g);
        }
        map.put(WxPayUtil.PARAMS_APPID, dVar.j);
        if (c(dVar.n)) {
            str = "http://data.tb-tech.cn/device/upload";
        } else {
            map.put(IjkMediaMeta.IJKM_KEY_TYPE, dVar.n);
            str = "http://data.tb-tech.cn/device/" + dVar.n + "/upload";
        }
        com.tbtech.lynn.sell.c.f.a().a(str, map, new f(dVar));
    }

    private void b(String str) {
        com.tbtech.lynn.sell.c.c.a();
        if (this.r == null || c(str)) {
            return;
        }
        this.r.a(str.getBytes());
    }

    private void c() {
        NetWorkConnectReceiver netWorkConnectReceiver = this.c;
        if (netWorkConnectReceiver != null) {
            this.d.unregisterReceiver(netWorkConnectReceiver);
        }
        this.c = new NetWorkConnectReceiver();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
        this.d.registerReceiver(this.c, intentFilter);
        this.c.setOnNetworkListe(this.B);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean c(String str) {
        return str == null || str.length() == 0;
    }

    private void d() {
        String str;
        HashMap map = new HashMap();
        if (!c(this.f)) {
            map.put("mac", this.f);
        }
        if (!c(this.g)) {
            map.put("uid_data", this.g);
        }
        map.put(WxPayUtil.PARAMS_APPID, this.j);
        if (c(this.n)) {
            str = "http://data.tb-tech.cn/device/upload";
        } else {
            map.put(IjkMediaMeta.IJKM_KEY_TYPE, this.n);
            str = "http://data.tb-tech.cn/device/" + this.n + "/upload";
        }
        com.tbtech.lynn.sell.c.f.a().a(str, map, new f(this));
    }

    static /* synthetic */ void d(d dVar) throws IOException {
        dVar.k();
        dVar.r = new a(dVar.o, dVar.p, new j(dVar));
    }

    private void e() {
        StringBuilder sb;
        String str;
        if (com.tbtech.lynn.sell.c.e.a(this.d)) {
            if (!c(this.n)) {
                sb = new StringBuilder("http://data.tb-tech.cn/device/");
                sb.append(this.n);
                sb.append("?uiddata=");
            } else {
                if (c(this.g)) {
                    sb = new StringBuilder("http://data.tb-tech.cn/device?mac=");
                    str = this.f;
                    sb.append(str);
                    com.tbtech.lynn.sell.c.f.a().a(sb.toString(), new g(this));
                }
                sb = new StringBuilder("http://data.tb-tech.cn/device?uiddata=");
            }
            str = this.g;
            sb.append(str);
            com.tbtech.lynn.sell.c.f.a().a(sb.toString(), new g(this));
        }
    }

    static /* synthetic */ void e(d dVar) {
        if (com.tbtech.lynn.sell.c.e.a(dVar.d)) {
            com.tbtech.lynn.sell.c.f.a().a("http://root.tb-tech.cn/server/comm/ip?token=e3bd59d9aac821f4a23f936e4e602e4a", new h(dVar));
        }
    }

    private void f() {
        if (com.tbtech.lynn.sell.c.e.a(this.d)) {
            com.tbtech.lynn.sell.c.f.a().a("http://root.tb-tech.cn/server/comm/ip?token=e3bd59d9aac821f4a23f936e4e602e4a", new h(this));
        }
    }

    static /* synthetic */ void f(d dVar, String str) {
        com.tbtech.lynn.sell.c.c.a();
        JSONObject jSONObjectA = com.tbtech.lynn.sell.c.b.a(str);
        if (jSONObjectA != null && str.contains("\"device\":\"command\"") && str.contains("enable")) {
            dVar.a(com.tbtech.lynn.sell.c.b.b(jSONObjectA, "enable"));
        }
    }

    private void g() {
        com.tbtech.lynn.sell.c.f.a().a("http://data.tb-tech.cn/device/id?uiddata=" + this.g, new i(this));
    }

    static /* synthetic */ void g(d dVar, String str) {
        com.tbtech.lynn.sell.c.c.a();
        if (dVar.r == null || c(str)) {
            return;
        }
        dVar.r.a(str.getBytes());
    }

    private void h() throws IOException {
        k();
        this.r = new a(this.o, this.p, new j(this));
    }

    private void i() {
        HashMap map = new HashMap();
        if (!c(this.f)) {
            map.put("mac", this.f);
        }
        if (!c(this.g)) {
            map.put("uid_data", this.g);
        }
        map.put("power_status", 1);
        map.put(IjkMediaMeta.IJKM_KEY_TYPE, "vending");
        new StringBuilder("uploadDeviceData JsonStrUtil.map2JsonString(map) = ").append(com.tbtech.lynn.sell.c.b.a(map));
        com.tbtech.lynn.sell.c.c.a();
        com.tbtech.lynn.sell.c.f.a().a("http://data.tb-tech.cn/device/vending/data/upload", map, new k(this, "http://data.tb-tech.cn/device/vending/data/upload"));
    }

    static /* synthetic */ void i(d dVar) {
        StringBuilder sb;
        String str;
        if (com.tbtech.lynn.sell.c.e.a(dVar.d)) {
            if (!c(dVar.n)) {
                sb = new StringBuilder("http://data.tb-tech.cn/device/");
                sb.append(dVar.n);
                sb.append("?uiddata=");
            } else {
                if (c(dVar.g)) {
                    sb = new StringBuilder("http://data.tb-tech.cn/device?mac=");
                    str = dVar.f;
                    sb.append(str);
                    com.tbtech.lynn.sell.c.f.a().a(sb.toString(), new g(dVar));
                }
                sb = new StringBuilder("http://data.tb-tech.cn/device?uiddata=");
            }
            str = dVar.g;
            sb.append(str);
            com.tbtech.lynn.sell.c.f.a().a(sb.toString(), new g(dVar));
        }
    }

    private void j() throws IOException {
        a aVar = this.r;
        if (aVar != null) {
            aVar.a();
            this.r = null;
            this.x++;
        }
        if (com.tbtech.lynn.sell.c.e.a(this.d)) {
            m();
            this.z = new Timer();
            l lVar = new l(this);
            this.A = lVar;
            this.z.schedule(lVar, 10000L);
        }
    }

    static /* synthetic */ void j(d dVar) {
        HashMap map = new HashMap();
        if (!c(dVar.f)) {
            map.put("mac", dVar.f);
        }
        if (!c(dVar.g)) {
            map.put("uid_data", dVar.g);
        }
        map.put("power_status", 1);
        map.put(IjkMediaMeta.IJKM_KEY_TYPE, "vending");
        new StringBuilder("uploadDeviceData JsonStrUtil.map2JsonString(map) = ").append(com.tbtech.lynn.sell.c.b.a(map));
        com.tbtech.lynn.sell.c.c.a();
        com.tbtech.lynn.sell.c.f.a().a("http://data.tb-tech.cn/device/vending/data/upload", map, new k(dVar, "http://data.tb-tech.cn/device/vending/data/upload"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void k() throws IOException {
        a aVar = this.r;
        if (aVar != null) {
            aVar.a();
            this.r = null;
            this.x++;
        }
        if (com.tbtech.lynn.sell.c.e.a(this.d)) {
            m();
            this.z = new Timer();
            l lVar = new l(this);
            this.A = lVar;
            this.z.schedule(lVar, 10000L);
        }
        this.s = "";
    }

    private void l() {
        if (com.tbtech.lynn.sell.c.e.a(this.d)) {
            m();
            this.z = new Timer();
            l lVar = new l(this);
            this.A = lVar;
            this.z.schedule(lVar, 10000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void m() {
        TimerTask timerTask = this.A;
        if (timerTask != null) {
            timerTask.cancel();
            this.A = null;
        }
        Timer timer = this.z;
        if (timer != null) {
            timer.cancel();
            this.z = null;
        }
    }

    public final String a() {
        return this.h;
    }

    public final void a(int i) {
        if (i == this.t) {
        }
        switch (i) {
            case 0:
                n nVar = this.a;
                if (nVar != null) {
                    nVar.a();
                }
                this.t = 0;
                break;
            case 1:
                n nVar2 = this.a;
                if (nVar2 != null) {
                    nVar2.b();
                }
                this.t = 1;
                break;
        }
    }

    public final void a(m mVar) {
        this.C = mVar;
    }

    public final void a(n nVar) {
        this.a = nVar;
    }
}
