package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class CategroyDataModel {
    private int id;
    private String category_name = "";
    private int boxId = 0;
    private boolean select = false;

    public boolean isSelect() {
        return this.select;
    }

    public void setSelect(boolean select) {
        this.select = select;
    }

    public int getBoxId() {
        return this.boxId;
    }

    public void setBoxId(int boxId) {
        this.boxId = boxId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setCategory_name(String category_name) {
        this.category_name = category_name;
    }

    public String getCategory_name() {
        return this.category_name;
    }
}
