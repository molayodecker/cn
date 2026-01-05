package en.openvem.standardv2.module.waimaov3_smoke.pay;

/* loaded from: classes3.dex */
public class SmokePayBean {
    private int cash_amount;
    private String order_no = "";
    private String pay_code = "";
    private String order_type = "";
    private String card_no = "";
    private String face_code = "";
    private String openid = "";

    public String getFace_code() {
        return this.face_code;
    }

    public void setFace_code(String face_code) {
        this.face_code = face_code;
    }

    public String getOpenid() {
        return this.openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getOrder_no() {
        return this.order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getPay_code() {
        return this.pay_code;
    }

    public void setPay_code(String pay_code) {
        this.pay_code = pay_code;
    }

    public String getOrder_type() {
        return this.order_type;
    }

    public void setOrder_type(String order_type) {
        this.order_type = order_type;
    }

    public String getCard_no() {
        return this.card_no;
    }

    public void setCard_no(String card_no) {
        this.card_no = card_no;
    }

    public int getCash_amount() {
        return this.cash_amount;
    }

    public void setCash_amount(int cash_amount) {
        this.cash_amount = cash_amount;
    }
}
