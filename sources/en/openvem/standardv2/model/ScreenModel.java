package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class ScreenModel {
    private boolean isSelected = false;
    private String name = "";
    private int screen_id;

    public boolean isSelected() {
        return this.isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setScreen_id(int screen_id) {
        this.screen_id = screen_id;
    }

    public int getScreen_id() {
        return this.screen_id;
    }
}
