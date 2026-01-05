package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class OrderModel {
    private int deliver_status;
    private int goods_number;
    private int id;
    private int is_cart;
    private int order_number;
    private int update_status;
    private String order_tag = "";
    private String goods_name = "";
    private String goods_code = "";
    private String goods_price = "";
    private String goods_pay_price = "";
    private String order_time = "";
    private String pay_status = "";
    private String update_time = "";

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setOrder_tag(String order_tag) {
        this.order_tag = order_tag;
    }

    public String getOrder_tag() {
        return this.order_tag;
    }

    public void setOrder_number(int order_number) {
        this.order_number = order_number;
    }

    public int getOrder_number() {
        return this.order_number;
    }

    public void setIs_cart(int is_cart) {
        this.is_cart = is_cart;
    }

    public int getIs_cart() {
        return this.is_cart;
    }

    public void setGoods_name(String goods_name) {
        this.goods_name = goods_name;
    }

    public String getGoods_name() {
        return this.goods_name;
    }

    public void setGoods_price(String goods_price) {
        this.goods_price = goods_price;
    }

    public String getGoods_price() {
        return this.goods_price;
    }

    public void setGoods_pay_price(String goods_pay_price) {
        this.goods_pay_price = goods_pay_price;
    }

    public String getGoods_pay_price() {
        return this.goods_pay_price;
    }

    public void setGoods_number(int goods_number) {
        this.goods_number = goods_number;
    }

    public int getGoods_number() {
        return this.goods_number;
    }

    public void setDeliver_status(int deliver_status) {
        this.deliver_status = deliver_status;
    }

    public int getDeliver_status() {
        return this.deliver_status;
    }

    public void setOrder_time(String order_time) {
        this.order_time = order_time;
    }

    public String getOrder_time() {
        return this.order_time;
    }

    public void setPay_status(String pay_status) {
        this.pay_status = pay_status;
    }

    public String getPay_status() {
        return this.pay_status;
    }

    public void setUpdate_status(int update_status) {
        this.update_status = update_status;
    }

    public int getUpdate_status() {
        return this.update_status;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    public String getUpdate_time() {
        return this.update_time;
    }

    public void setGoods_code(String goods_code) {
        this.goods_code = goods_code;
    }

    public String getGoods_code() {
        return this.goods_code;
    }
}
