package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class GetOrderModel {
    private String create_way;
    private String olay_url;
    private String order_amount;
    private int order_id;
    private String order_no;
    private String pay_host;
    private String pay_url;

    public String getOlay_url() {
        return this.olay_url;
    }

    public void setOlay_url(String olay_url) {
        this.olay_url = olay_url;
    }

    public String getCreate_way() {
        return this.create_way;
    }

    public void setCreate_way(String create_way) {
        this.create_way = create_way;
    }

    public void setPay_url(String pay_url) {
        this.pay_url = pay_url;
    }

    public String getPay_url() {
        return this.pay_url;
    }

    public int getOrder_id() {
        return this.order_id;
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }

    public String getOrder_no() {
        return this.order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getOrder_amount() {
        return this.order_amount;
    }

    public void setOrder_amount(String order_amount) {
        this.order_amount = order_amount;
    }

    public String getPay_host() {
        return this.pay_host;
    }

    public void setPay_host(String pay_host) {
        this.pay_host = pay_host;
    }
}
