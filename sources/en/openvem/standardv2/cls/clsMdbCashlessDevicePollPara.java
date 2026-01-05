package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsMdbCashlessDevicePollPara extends clsPara {
    public static final int PAY_SUCCESS = 0;
    public static final int PAY_WAITING = -1;
    private int payStatus;

    public int getPayStatus() {
        return this.payStatus;
    }

    public void setPayStatus(int payStatus) {
        this.payStatus = payStatus;
    }
}
