package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class ShoppingWayModel {
    private int delivery_way;
    private int floor_num;
    private int template_id;
    private String drive_code = "";
    private String template_name = "";
    private String sort_type = "";
    private boolean isSelected = false;

    public void setTemplate_id(int template_id) {
        this.template_id = template_id;
    }

    public int getTemplate_id() {
        return this.template_id;
    }

    public void setDrive_code(String drive_code) {
        this.drive_code = drive_code;
    }

    public String getDrive_code() {
        return this.drive_code;
    }

    public void setTemplate_name(String template_name) {
        this.template_name = template_name;
    }

    public String getTemplate_name() {
        return this.template_name;
    }

    public void setFloor_num(int floor_num) {
        this.floor_num = floor_num;
    }

    public int getFloor_num() {
        return this.floor_num;
    }

    public void setDelivery_way(int delivery_way) {
        this.delivery_way = delivery_way;
    }

    public int getDelivery_way() {
        return this.delivery_way;
    }

    public void setSort_type(String sort_type) {
        this.sort_type = sort_type;
    }

    public String getSort_type() {
        return this.sort_type;
    }

    public boolean isSelected() {
        return this.isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }
}
