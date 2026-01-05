package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsPcSubCreditPara extends clsPara {
    private int Credit;
    private int putbills;
    private int putcoins;
    private int restCredit;
    private int subCredit;
    private boolean success;

    public boolean isSuccess() {
        return this.success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getSubCredit() {
        return this.subCredit;
    }

    public void setSubCredit(int subCredit) {
        this.subCredit = subCredit;
    }

    public int getCredit() {
        return this.Credit;
    }

    public void setCredit(int credit) {
        this.Credit = credit;
    }

    public int getPutbills() {
        return this.putbills;
    }

    public void setPutbills(int putbills) {
        this.putbills = putbills;
    }

    public int getPutcoins() {
        return this.putcoins;
    }

    public void setPutcoins(int putcoins) {
        this.putcoins = putcoins;
    }

    public int getRestCredit() {
        return this.restCredit;
    }

    public void setRestCredit(int restCredit) {
        this.restCredit = restCredit;
    }
}
