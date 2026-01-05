package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class DataStatisticsModel {
    private int goods_id;
    private String code = "";
    private String display_code = "";
    private String goods_name = "";
    private int num_today = 0;
    private int num_month = 0;
    private String price_month = "";

    public void setGoods_id(int goods_id) {
        this.goods_id = goods_id;
    }

    public int getGoods_id() {
        return this.goods_id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public void setDisplay_code(String display_code) {
        this.display_code = display_code;
    }

    public String getDisplay_code() {
        return this.display_code;
    }

    public void setGoods_name(String goods_name) {
        this.goods_name = goods_name;
    }

    public String getGoods_name() {
        return this.goods_name;
    }

    public void setNum_today(int num_today) {
        this.num_today = num_today;
    }

    public int getNum_today() {
        return this.num_today;
    }

    public void setNum_month(int num_month) {
        this.num_month = num_month;
    }

    public int getNum_month() {
        return this.num_month;
    }

    public void setPrice_month(String price_month) {
        this.price_month = price_month;
    }

    public String getPrice_month() {
        return this.price_month;
    }
}
