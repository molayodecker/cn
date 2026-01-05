package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class GoodsCodeDataModel {
    private int box_id;
    private String code = "";
    private String display_code = "";
    private int status = 0;
    private int yn;

    public int getBox_id() {
        return this.box_id;
    }

    public void setBox_id(int box_id) {
        this.box_id = box_id;
    }

    public void setDisplay_code(String display_code) {
        this.display_code = display_code;
    }

    public String getDisplay_code() {
        return this.display_code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return this.code;
    }

    public void setYn(int yn) {
        this.yn = yn;
    }

    public int getYn() {
        return this.yn;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return this.status;
    }
}
