package en.openvem.standardv2.model;

import android.graphics.Bitmap;

/* loaded from: classes3.dex */
public class GoodsDataModel {
    private int box_id;
    private int category_id;
    private int floor_type;
    private int goods_id;
    private int goods_num;
    private int id;
    private boolean isHaveGone;
    private int is_drop_check;
    private int is_lift_platform;
    private int is_seckill;
    private int original_stock;
    private int replenishment_num;
    private int select;
    private int status;
    private int stock;
    private int update_stock;
    private int volume;
    private int xn;
    private int yn;
    private String sell_price = "";
    private String original_price = "";
    private String display_price = "";
    private String code = "";
    private String goods_name = "";
    private String market_price = "";
    private String image_url = "";
    private String http_image_url = "";
    private String image_name = "";
    private String goods_unit_name = "";
    private String seckill_price = "";
    private Bitmap bitmap = null;
    private boolean cart_status = true;
    private String display_code = "";
    private String limit_age = "";

    public String getLimit_age() {
        return this.limit_age;
    }

    public void setLimit_age(String limit_age) {
        this.limit_age = limit_age;
    }

    public boolean isHaveGone() {
        return this.isHaveGone;
    }

    public void setHaveGone(boolean haveGone) {
        this.isHaveGone = haveGone;
    }

    public String getDisplay_price() {
        return this.display_price;
    }

    public void setDisplay_price(String display_price) {
        this.display_price = display_price;
    }

    public int getIs_drop_check() {
        return this.is_drop_check;
    }

    public void setIs_drop_check(int is_drop_check) {
        this.is_drop_check = is_drop_check;
    }

    public int getIs_lift_platform() {
        return this.is_lift_platform;
    }

    public void setIs_lift_platform(int is_lift_platform) {
        this.is_lift_platform = is_lift_platform;
    }

    public int getBox_id() {
        return this.box_id;
    }

    public void setBox_id(int box_id) {
        this.box_id = box_id;
    }

    public int getFloor_type() {
        return this.floor_type;
    }

    public void setFloor_type(int floor_type) {
        this.floor_type = floor_type;
    }

    public void setDisplay_code(String display_code) {
        this.display_code = display_code;
    }

    public String getDisplay_code() {
        return this.display_code;
    }

    public void setCart_status(boolean cart_status) {
        this.cart_status = cart_status;
    }

    public boolean getCart_status() {
        return this.cart_status;
    }

    public void setReplenishment_num(int replenishment_num) {
        this.replenishment_num = replenishment_num;
    }

    public int getReplenishment_num() {
        return this.replenishment_num;
    }

    public void setOriginal_stock(int original_stock) {
        this.original_stock = original_stock;
    }

    public int getOriginal_stock() {
        return this.original_stock;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setGoods_id(int goods_id) {
        this.goods_id = goods_id;
    }

    public int getGoods_id() {
        return this.goods_id;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return this.status;
    }

    public void setSell_price(String sell_price) {
        this.sell_price = sell_price;
    }

    public String getSell_price() {
        return this.sell_price;
    }

    public void setOriginal_price(String original_price) {
        this.original_price = original_price;
    }

    public String getOriginal_price() {
        return this.original_price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStock() {
        return this.stock;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public int getVolume() {
        return this.volume;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public void setGoods_name(String goods_name) {
        this.goods_name = goods_name;
    }

    public String getGoods_name() {
        return this.goods_name;
    }

    public void setMarket_price(String market_price) {
        this.market_price = market_price;
    }

    public String getMarket_price() {
        return this.market_price;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public String getImage_url() {
        return this.image_url;
    }

    public void setHttp_image_url(String http_image_url) {
        this.http_image_url = http_image_url;
    }

    public String getHttp_image_url() {
        return this.http_image_url;
    }

    public void setImage_name(String image_name) {
        this.image_name = image_name;
    }

    public String getImage_name() {
        return this.image_name;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public int getCategory_id() {
        return this.category_id;
    }

    public void setGoods_unit_name(String goods_unit_name) {
        this.goods_unit_name = goods_unit_name;
    }

    public String getGoods_unit_name() {
        return this.goods_unit_name;
    }

    public void setIs_seckill(int is_seckill) {
        this.is_seckill = is_seckill;
    }

    public int getIs_seckill() {
        return this.is_seckill;
    }

    public void setSeckill_price(String seckill_price) {
        this.seckill_price = seckill_price;
    }

    public String getSeckill_price() {
        return this.seckill_price;
    }

    public void setXn(int xn) {
        this.xn = xn;
    }

    public int getXn() {
        return this.xn;
    }

    public void setYn(int yn) {
        this.yn = yn;
    }

    public int getYn() {
        return this.yn;
    }

    public void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public Bitmap getBitmap() {
        return this.bitmap;
    }

    public void setGoods_num(int goods_num) {
        this.goods_num = goods_num;
    }

    public int getGoods_num() {
        return this.goods_num;
    }

    public void setSelect(int select) {
        this.select = select;
    }

    public int getSelect() {
        return this.select;
    }

    public void setUpdate_stock(int update_stock) {
        this.update_stock = update_stock;
    }

    public int getUpdate_stock() {
        return this.update_stock;
    }
}
