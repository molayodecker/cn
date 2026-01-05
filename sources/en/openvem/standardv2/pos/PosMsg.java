package en.openvem.standardv2.pos;

/* loaded from: classes3.dex */
public class PosMsg {
    public static final int ERROR_CODE_PAY_FAILED = 2001;
    private double pay_cion;
    private int posError;
    private String posMsg = "";
    private String pay_code = "";
    private boolean isNewPay = false;

    public void setIsNewPay(boolean isNewPay_) {
        this.isNewPay = isNewPay_;
    }

    public boolean getIsNewPay() {
        return this.isNewPay;
    }

    public String getPay_code() {
        return this.pay_code;
    }

    public void setPay_code(String pay_code) {
        this.pay_code = pay_code;
    }

    public double getPay_cion() {
        return this.pay_cion;
    }

    public void setPay_cion(double pay_cion) {
        this.pay_cion = pay_cion;
    }

    public String getPosMsg() {
        return this.posMsg;
    }

    public void setPosMsg(String posMsg) {
        this.posMsg = posMsg;
    }

    public int getPosError() {
        return this.posError;
    }

    public void setPosError(int posError) {
        this.posError = posError;
    }
}
