package en.openvem.standardv2.model;

import android.graphics.Bitmap;

/* loaded from: classes3.dex */
public class ReplenishmentModel {
    private Bitmap ad_image;
    private String name = "";
    private boolean click = false;
    private int box_id = 1;
    private String ad_path = "";
    private String ad_unit = "";

    public int getBox_id() {
        return this.box_id;
    }

    public void setBox_id(int box_id) {
        this.box_id = box_id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setClick(boolean click) {
        this.click = click;
    }

    public boolean isClick() {
        return this.click;
    }

    public void setAd_image(Bitmap ad_image) {
        this.ad_image = ad_image;
    }

    public Bitmap getAd_image() {
        return this.ad_image;
    }

    public void setAd_path(String ad_path) {
        this.ad_path = ad_path;
    }

    public String getAd_path() {
        return this.ad_path;
    }

    public void setAd_unit(String ad_unit) {
        this.ad_unit = ad_unit;
    }

    public String getAd_unit() {
        return this.ad_unit;
    }
}
