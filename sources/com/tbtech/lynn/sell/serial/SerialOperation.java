package com.tbtech.lynn.sell.serial;

import android.content.Context;
import android.os.Build;
import androidex.serialport.SerialPort;
import com.tbtech.lynn.sell.bean.CabinetData;
import com.tbtech.lynn.sell.bean.ParameterBean;
import com.tbtech.lynn.sell.c.n;
import com.tbtech.lynn.sell.c.o;
import com.tbtech.lynn.sell.c.p;
import com.tbtech.lynn.sell.listener.BanknoteMachineListener;
import com.tbtech.lynn.sell.listener.OnFactoryMonitorListener;
import com.tbtech.lynn.sell.listener.OnReceiveDataListener;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class SerialOperation {
    private static SerialOperation b = new SerialOperation();
    private final int A;
    private final int B;
    private final int C;
    private final int D;
    private final int E;
    private final int F;
    private ParameterBean G;
    private final String I;
    private final int J;
    private final int K;
    private final int L;
    private final int M;
    private final String N;
    private final String O;
    private final String P;
    private Timer Q;
    private TimerTask R;
    private final int T;
    private final int U;
    private final int V;
    private final int W;
    private final int X;
    private final int Y;
    private final int Z;
    private final int aa;
    private final int ab;
    private final int ac;
    private final int ad;
    private final int ae;
    private OnReceiveDataListener af;
    private OnFactoryMonitorListener ag;
    private BanknoteMachineListener ah;
    private final String c;
    private Context d;
    private a f;
    private d g;
    private final int h;
    private final int i;
    private final int j;
    private final int k;
    private final int l;
    private final int m;
    private final int n;
    private final byte o;
    private final byte p;
    private final byte q;
    private final byte r;
    private final byte s;
    private final byte t;
    private final byte u;
    private final byte v;
    private final byte w;
    private final byte x;
    private final String y;
    private final String z;
    private final String a = SerialOperation.class.getName();
    private String e = "";
    private boolean H = false;
    private int S = 0;

    private SerialOperation() {
    }

    private static Object a(String str) throws ClassNotFoundException, IOException {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(URLDecoder.decode(str, "UTF-8").getBytes("ISO-8859-1"));
        ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream);
        Object object = objectInputStream.readObject();
        objectInputStream.close();
        byteArrayInputStream.close();
        return object;
    }

    private static String a(Object obj) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
        objectOutputStream.writeObject(obj);
        String strEncode = URLEncoder.encode(byteArrayOutputStream.toString("ISO-8859-1"), "UTF-8");
        objectOutputStream.close();
        byteArrayOutputStream.close();
        return strEncode;
    }

    private void a() {
        Timer timer = new Timer();
        timer.schedule(new g(this, timer), 6000L);
    }

    private void a(int i) {
        com.tbtech.lynn.sell.a.d dVar = new com.tbtech.lynn.sell.a.d(this.d);
        dVar.a = new h(this);
        dVar.a(new i(this));
        String strA = dVar.a();
        if (this.af == null || this.H || strA == null || strA.length() <= 0) {
            return;
        }
        this.af.onDeviceIDListener(strA);
    }

    private void a(int i, byte b2) {
        byte[] bArrE = e();
        bArrE[2] = -29;
        bArrE[3] = (byte) i;
        bArrE[5] = b2;
        bArrE[13] = p.a(bArrE);
        a(bArrE);
    }

    private void a(int i, int i2) {
        new SerialPort().a(i, new j(this, i2));
        this.f.a(new k(this));
        this.g.a(new l(this));
    }

    private void a(byte[] bArr) {
        StringBuilder sb = new StringBuilder("sendSerialData m_bLock = ");
        sb.append(this.H);
        sb.append(" ---  content = ");
        sb.append(o.a(bArr));
        com.tbtech.lynn.sell.c.c.a();
        d dVar = this.g;
        if (dVar == null || bArr == null || this.H) {
            return;
        }
        dVar.a(bArr);
    }

    private void b() throws ClassNotFoundException, IOException {
        n.a(this.d);
        this.H = n.b("machine_lock_status", this.H);
        com.tbtech.lynn.sell.b.b.o(n.b("cabinet_num", com.tbtech.lynn.sell.b.b.o()));
        String strA = n.a("parameterCabinet");
        com.tbtech.lynn.sell.c.c.a();
        if (strA.length() <= 0) {
            this.G = new ParameterBean();
            ArrayList arrayList = new ArrayList();
            for (int i = 0; i < com.tbtech.lynn.sell.b.b.o(); i++) {
                CabinetData cabinetData = new CabinetData();
                cabinetData.setTemperature(20);
                cabinetData.setDefogTime(0);
                cabinetData.setLigthLevel(3);
                cabinetData.setIdleCurrent(10);
                cabinetData.setWorkCurrent(60);
                cabinetData.setStallCurrent(250);
                arrayList.add(cabinetData);
            }
            this.G.setData(arrayList);
            try {
                String strA2 = a(this.G);
                com.tbtech.lynn.sell.c.c.a();
                n.a("parameterCabinet", strA2);
                return;
            } catch (Exception e) {
                n.a("parameterCabinet", "");
                e.printStackTrace();
                return;
            }
        }
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(URLDecoder.decode(strA, "UTF-8").getBytes("ISO-8859-1"));
            ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream);
            Object object = objectInputStream.readObject();
            objectInputStream.close();
            byteArrayInputStream.close();
            this.G = (ParameterBean) object;
            new StringBuilder("initData m_ParameterBean toString = ").append(this.G.toString());
            com.tbtech.lynn.sell.c.c.a();
            ParameterBean parameterBean = this.G;
            if (parameterBean == null || parameterBean.getData() == null) {
                return;
            }
            for (int i2 = 0; i2 < this.G.getData().size() && i2 < com.tbtech.lynn.sell.b.b.o(); i2++) {
                d(i2);
            }
        } catch (IOException e2) {
            com.tbtech.lynn.sell.c.c.a();
            n.a("parameterCabinet", "");
            e2.printStackTrace();
        } catch (ClassNotFoundException e3) {
            com.tbtech.lynn.sell.c.c.a();
            n.a("parameterCabinet", "");
            e3.printStackTrace();
        }
    }

    private void b(int i) {
        c();
        this.Q = new Timer();
        m mVar = new m(this, i);
        this.R = mVar;
        this.Q.schedule(mVar, 200L, 200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void c() {
        TimerTask timerTask = this.R;
        if (timerTask != null) {
            timerTask.cancel();
            this.R = null;
        }
        Timer timer = this.Q;
        if (timer != null) {
            timer.cancel();
            this.Q = null;
        }
        this.S = 0;
    }

    private void c(int i) {
        byte[] bArrE = e();
        bArrE[2] = -29;
        bArrE[3] = (byte) i;
        bArrE[4] = 1;
        bArrE[5] = com.tbtech.lynn.sell.b.b.z();
        bArrE[13] = p.a(bArrE);
        a(bArrE);
    }

    private void d() {
        a aVar = this.f;
        if (aVar != null) {
            aVar.a();
        }
    }

    private void d(int i) {
        int temperature;
        int stallCurrent;
        int ligthLevel;
        int defogTime;
        int idleCurrent;
        int workCurrent;
        int compressorStatus;
        if (e(i)) {
            temperature = ((CabinetData) this.G.getData().get(i)).getTemperature();
            ligthLevel = ((CabinetData) this.G.getData().get(i)).getLigthLevel();
            defogTime = ((CabinetData) this.G.getData().get(i)).getDefogTime();
            idleCurrent = ((CabinetData) this.G.getData().get(i)).getIdleCurrent();
            workCurrent = ((CabinetData) this.G.getData().get(i)).getWorkCurrent();
            stallCurrent = ((CabinetData) this.G.getData().get(i)).getStallCurrent();
            compressorStatus = ((CabinetData) this.G.getData().get(i)).getCompressorStatus();
        } else {
            temperature = 20;
            stallCurrent = 250;
            ligthLevel = 3;
            defogTime = 0;
            idleCurrent = 10;
            workCurrent = 60;
            compressorStatus = 0;
        }
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[2] = -30;
        bArr[3] = (byte) i;
        bArr[4] = (byte) temperature;
        bArr[5] = (byte) defogTime;
        bArr[6] = (byte) ligthLevel;
        bArr[9] = (byte) compressorStatus;
        bArr[10] = (byte) idleCurrent;
        bArr[11] = (byte) workCurrent;
        bArr[12] = (byte) stallCurrent;
        bArr[13] = p.a(bArr);
        bArr[14] = -61;
        bArr[15] = 60;
        a(bArr);
        ParameterBean parameterBean = this.G;
        if (parameterBean == null || i >= parameterBean.getData().size()) {
            return;
        }
        ((CabinetData) this.G.getData().get(i)).setTemperature(temperature);
        ((CabinetData) this.G.getData().get(i)).setDefogTime(defogTime);
        ((CabinetData) this.G.getData().get(i)).setLigthLevel(ligthLevel);
        ((CabinetData) this.G.getData().get(i)).setCompressorStatus(compressorStatus);
        ((CabinetData) this.G.getData().get(i)).setIdleCurrent(idleCurrent);
        ((CabinetData) this.G.getData().get(i)).setWorkCurrent(workCurrent);
        ((CabinetData) this.G.getData().get(i)).setStallCurrent(stallCurrent);
        try {
            n.a("parameterCabinet", a(this.G));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean e(int i) {
        ParameterBean parameterBean = this.G;
        return (parameterBean == null || parameterBean.getData().size() <= i || this.G.getData() == null) ? false : true;
    }

    private static byte[] e() {
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[14] = -61;
        bArr[15] = 60;
        return bArr;
    }

    public static SerialOperation getInstanceof() {
        return b;
    }

    public int cabinetCompressorClose(int i) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (((CabinetData) this.G.getData().get(i)).getCompressorStatus() != 1) {
            ((CabinetData) this.G.getData().get(i)).setCompressorStatus(1);
            d(i);
        }
        return i;
    }

    public int cabinetCompressorWork(int i) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (((CabinetData) this.G.getData().get(i)).getCompressorStatus() != 0) {
            ((CabinetData) this.G.getData().get(i)).setCompressorStatus(0);
            d(i);
        }
        return i;
    }

    public int cabinetDefog(int i) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (((CabinetData) this.G.getData().get(i)).getDefogTime() != 1) {
            ((CabinetData) this.G.getData().get(i)).setDefogTime(1);
            d(i);
        }
        return i;
    }

    public int cabinetDefogClose(int i) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (((CabinetData) this.G.getData().get(i)).getDefogTime() != 0) {
            ((CabinetData) this.G.getData().get(i)).setDefogTime(0);
            d(i);
        }
        return i;
    }

    public void changeCoin(int i, int i2) {
        if (i2 <= 0) {
            return;
        }
        byte[] bArrE = e();
        bArrE[2] = -29;
        bArrE[3] = (byte) i;
        bArrE[5] = 1;
        bArrE[6] = (byte) i2;
        bArrE[13] = p.a(bArrE);
        a(bArrE);
    }

    public void forbidCash(int i) {
        com.tbtech.lynn.sell.b.b.c(false);
        c(i);
    }

    public void forbidCoin(int i) {
        com.tbtech.lynn.sell.b.b.b(false);
        a(i, (byte) 0);
        d();
    }

    public void forceRotateCell(int i, int i2, int i3) {
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[2] = -31;
        bArr[3] = (byte) i;
        bArr[4] = (byte) i2;
        bArr[7] = (byte) i3;
        bArr[8] = 1;
        bArr[13] = p.a(bArr);
        bArr[14] = -61;
        bArr[15] = 60;
        a(bArr);
    }

    public String getSdkVersion() {
        return "1.7";
    }

    public boolean hasCashMachine() {
        return com.tbtech.lynn.sell.b.b.B();
    }

    public void initSerial(Context context, String str, int i, int i2, int i3, OnReceiveDataListener onReceiveDataListener) {
        if (!"fsta".equals(Build.USER)) {
            throw new RuntimeException("Please contact factory!!!");
        }
        if (this.d != null) {
            return;
        }
        this.af = onReceiveDataListener;
        this.d = context;
        this.e = str;
        new SerialPort().a(i2, new j(this, i3));
        this.f.a(new k(this));
        this.g.a(new l(this));
        b();
        com.tbtech.lynn.sell.a.d dVar = new com.tbtech.lynn.sell.a.d(this.d);
        dVar.a = new h(this);
        dVar.a(new i(this));
        String strA = dVar.a();
        if (this.af != null && !this.H && strA != null && strA.length() > 0) {
            this.af.onDeviceIDListener(strA);
        }
        Timer timer = new Timer();
        timer.schedule(new g(this, timer), 6000L);
    }

    public void inquireCabinetStatus(int i) throws IOException {
        d dVar = this.g;
        if (dVar == null || i >= 4) {
            return;
        }
        dVar.a();
    }

    public int openCell(int i, int i2, int i3, int i4, int i5) {
        if (com.tbtech.lynn.sell.b.b.t()) {
            return 2;
        }
        if (com.tbtech.lynn.sell.b.b.A() || com.tbtech.lynn.sell.b.b.z()) {
            stopCashCoin(i);
        }
        com.tbtech.lynn.sell.b.b.a(true);
        com.tbtech.lynn.sell.b.b.r(i);
        com.tbtech.lynn.sell.b.b.s(i2);
        c();
        this.Q = new Timer();
        m mVar = new m(this, i4);
        this.R = mVar;
        this.Q.schedule(mVar, 200L, 200L);
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[2] = -31;
        bArr[3] = (byte) i;
        bArr[4] = (byte) i2;
        bArr[5] = (byte) i3;
        bArr[6] = (byte) i4;
        bArr[7] = (byte) i5;
        bArr[13] = p.a(bArr);
        bArr[14] = -61;
        bArr[15] = 60;
        a(bArr);
        return 1;
    }

    public void receiveCash(int i) {
        c(i);
    }

    public void rejectCash(int i) {
        c(i);
    }

    public void reset4G_Module() {
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[2] = -32;
        bArr[4] = (byte) com.tbtech.lynn.sell.b.b.p();
        bArr[5] = (byte) com.tbtech.lynn.sell.b.b.q();
        bArr[8] = (byte) com.tbtech.lynn.sell.b.b.r();
        bArr[9] = 1;
        bArr[13] = p.a(bArr);
        bArr[14] = -61;
        bArr[15] = 60;
        a(bArr);
    }

    public int setAllCabinetParameter(int i, int i2, int i3) {
        if (i3 > 10 || i3 < 0 || i > 127 || i3 < -128 || i2 != 1 || i2 != 0) {
            return -2;
        }
        if (e(3)) {
            try {
                for (CabinetData cabinetData : this.G.getData()) {
                    cabinetData.setTemperature(i);
                    cabinetData.setDefogTime(i2);
                    cabinetData.setLigthLevel(i3);
                }
                n.a("parameterCabinet", a(this.G));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        byte[] bArrE = e();
        bArrE[2] = -30;
        bArrE[3] = -1;
        bArrE[4] = (byte) i;
        bArrE[5] = (byte) i2;
        bArrE[4] = (byte) i3;
        bArrE[13] = p.a(bArrE);
        a(bArrE);
        return 0;
    }

    public void setCabinetNum(int i) {
        if (i <= 0 || i == com.tbtech.lynn.sell.b.b.o()) {
            return;
        }
        com.tbtech.lynn.sell.b.b.o(i);
        n.a("cabinet_num", i);
    }

    public int setCabinetTemp(int i, int i2) {
        if (i >= 4) {
            return -1;
        }
        if (i2 > 127 || i2 < -128) {
            return -2;
        }
        if (!e(i)) {
            return -3;
        }
        if (i2 != ((CabinetData) this.G.getData().get(i)).getTemperature()) {
            ((CabinetData) this.G.getData().get(i)).setTemperature(i2);
            d(i);
        }
        return i;
    }

    public void setConnCheckTime(int i) {
        if (i >= 0) {
            com.tbtech.lynn.sell.b.b.p(i);
            n.a("conn_check_time", i);
            byte[] bArr = new byte[16];
            bArr[0] = -86;
            bArr[1] = 85;
            bArr[2] = -32;
            bArr[4] = (byte) com.tbtech.lynn.sell.b.b.p();
            bArr[5] = (byte) com.tbtech.lynn.sell.b.b.q();
            bArr[8] = (byte) i;
            bArr[13] = p.a(bArr);
            bArr[14] = -61;
            bArr[15] = 60;
            a(bArr);
        }
    }

    public int setLightLevel(int i, int i2) {
        if (i >= 4) {
            return -1;
        }
        if (i2 > 10 || i2 < 0) {
            return -2;
        }
        if (!e(i)) {
            return -3;
        }
        if (i2 != ((CabinetData) this.G.getData().get(i)).getLigthLevel()) {
            ((CabinetData) this.G.getData().get(i)).setLigthLevel(i2);
            d(i);
        }
        return i;
    }

    public int setMotorIdleCurrent(int i, int i2) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (i2 != ((CabinetData) this.G.getData().get(i)).getIdleCurrent()) {
            ((CabinetData) this.G.getData().get(i)).setIdleCurrent(i2);
            d(i);
        }
        return i;
    }

    public int setMotorStallCurrent(int i, int i2) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (i2 != ((CabinetData) this.G.getData().get(i)).getStallCurrent()) {
            ((CabinetData) this.G.getData().get(i)).setWorkCurrent(i2);
            d(i);
        }
        return i;
    }

    public int setMotorWorkCurrent(int i, int i2) {
        if (i >= 4) {
            return -1;
        }
        if (!e(i)) {
            return -3;
        }
        if (i2 != ((CabinetData) this.G.getData().get(i)).getWorkCurrent()) {
            ((CabinetData) this.G.getData().get(i)).setWorkCurrent(i2);
            d(i);
        }
        return i;
    }

    public void setOnBanknoteMachineListener(BanknoteMachineListener banknoteMachineListener) {
        this.ah = banknoteMachineListener;
    }

    public void setOnFactoryListener(int i, OnFactoryMonitorListener onFactoryMonitorListener) {
        if (-94 == i) {
            this.ag = onFactoryMonitorListener;
        }
    }

    public void shutdownMachine(int i) {
        if (i >= 0) {
            byte[] bArr = new byte[16];
            bArr[0] = -86;
            bArr[1] = 85;
            bArr[2] = -32;
            bArr[4] = (byte) com.tbtech.lynn.sell.b.b.p();
            bArr[5] = (byte) com.tbtech.lynn.sell.b.b.q();
            bArr[6] = 1;
            bArr[7] = (byte) i;
            bArr[8] = (byte) com.tbtech.lynn.sell.b.b.r();
            bArr[13] = p.a(bArr);
            bArr[14] = -61;
            bArr[15] = 60;
            a(bArr);
        }
    }

    public void startCash(int i) {
        com.tbtech.lynn.sell.b.b.c(true);
        c(i);
        d();
    }

    public void startCashCoin(int i) {
        com.tbtech.lynn.sell.b.b.b(true);
        com.tbtech.lynn.sell.b.b.c(true);
        byte[] bArrE = e();
        bArrE[2] = -29;
        bArrE[3] = (byte) i;
        bArrE[4] = 5;
        bArrE[5] = 1;
        bArrE[13] = p.a(bArrE);
        a(bArrE);
        d();
    }

    public void startCoin(int i) {
        com.tbtech.lynn.sell.b.b.b(true);
        a(i, (byte) 1);
        d();
    }

    public void stopCashCoin(int i) {
        com.tbtech.lynn.sell.b.b.b(false);
        com.tbtech.lynn.sell.b.b.c(false);
        byte[] bArrE = e();
        bArrE[2] = -29;
        bArrE[3] = (byte) i;
        bArrE[4] = 4;
        bArrE[5] = 0;
        bArrE[13] = p.a(bArrE);
        a(bArrE);
    }

    public void stopRotateCell(int i, int i2) {
        byte[] bArr = new byte[16];
        bArr[0] = -86;
        bArr[1] = 85;
        bArr[2] = -31;
        bArr[3] = (byte) i;
        bArr[4] = (byte) i2;
        bArr[8] = 2;
        bArr[13] = p.a(bArr);
        bArr[14] = -61;
        bArr[15] = 60;
        a(bArr);
    }

    public void tempStorageCash(int i) {
        c(i);
    }
}
