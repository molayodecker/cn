package en.openvem.standardv2.module.mysqlite.orderEn;

/* loaded from: classes3.dex */
public class OrderMainEnBean {
    public String goods_pay_price;
    public String goods_price;
    public int id;
    public int is_cart;
    public String order_detailed_time;
    public String order_no;
    public int order_number;
    public String order_time;
    public String pay_status;
    public int update_status;
    public String update_time;

    public String getOrder_detailed_time() {
        return this.order_detailed_time;
    }

    public void setOrder_detailed_time(String order_detailed_time) {
        this.order_detailed_time = order_detailed_time;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrder_no() {
        return this.order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public int getOrder_number() {
        return this.order_number;
    }

    public void setOrder_number(int order_number) {
        this.order_number = order_number;
    }

    public int getIs_cart() {
        return this.is_cart;
    }

    public void setIs_cart(int is_cart) {
        this.is_cart = is_cart;
    }

    public String getGoods_price() {
        return this.goods_price;
    }

    public void setGoods_price(String goods_price) {
        this.goods_price = goods_price;
    }

    public String getGoods_pay_price() {
        return this.goods_pay_price;
    }

    public void setGoods_pay_price(String goods_pay_price) {
        this.goods_pay_price = goods_pay_price;
    }

    public String getOrder_time() {
        return this.order_time;
    }

    public void setOrder_time(String order_time) {
        this.order_time = order_time;
    }

    public String getPay_status() {
        return this.pay_status;
    }

    public void setPay_status(String pay_status) {
        this.pay_status = pay_status;
    }

    public int getUpdate_status() {
        return this.update_status;
    }

    public void setUpdate_status(int update_status) {
        this.update_status = update_status;
    }

    public String getUpdate_time() {
        return this.update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }
}
