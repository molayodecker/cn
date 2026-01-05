package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class PayStatusDataModel {
    private int cash_status;
    private int coupons_status;
    private int scan_status;
    private int vip_status;

    public void setCash_status(int cash_status) {
        this.cash_status = cash_status;
    }

    public int getCash_status() {
        return this.cash_status;
    }

    public void setVip_status(int vip_status) {
        this.vip_status = vip_status;
    }

    public int getVip_status() {
        return this.vip_status;
    }

    public void setScan_status(int scan_status) {
        this.scan_status = scan_status;
    }

    public int getScan_status() {
        return this.scan_status;
    }

    public void setCoupons_status(int coupons_status) {
        this.coupons_status = coupons_status;
    }

    public int getCoupons_status() {
        return this.coupons_status;
    }
}
