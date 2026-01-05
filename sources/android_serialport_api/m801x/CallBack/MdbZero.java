package android_serialport_api.m801x.CallBack;

import en.openvem.standardv2.utils.DataUtil;

/* loaded from: classes2.dex */
public class MdbZero {
    private double cash;
    private double cashNotRefunded_amount;
    private double pay_cash;
    private int status;
    private double totalCash_amount;

    public double getCashNotRefunded_amount() {
        return this.cashNotRefunded_amount;
    }

    public void setCashNotRefunded_amount(double cashNotRefunded_amount_) {
        this.cashNotRefunded_amount = DataUtil.DoubleAccurateRounding(cashNotRefunded_amount_);
    }

    public double getTotalCash_amount() {
        return this.totalCash_amount;
    }

    public void setTotalCash_amount(double totalCash_amount) {
        this.totalCash_amount = DataUtil.DoubleAccurateRounding(totalCash_amount);
    }

    public double getPay_cash() {
        return this.pay_cash;
    }

    public void setPay_cash(double pay_cash) {
        this.pay_cash = DataUtil.DoubleAccurateRounding(pay_cash);
    }

    public double getCash() {
        return this.cash;
    }

    public void setCash(double cash) {
        this.cash = DataUtil.DoubleAccurateRounding(cash);
    }

    public int getStatus() {
        return this.status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
