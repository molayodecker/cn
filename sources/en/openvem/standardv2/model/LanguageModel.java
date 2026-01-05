package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class LanguageModel {
    private boolean isSelected = false;
    private String la;
    private String language;

    public boolean isSelected() {
        return this.isSelected;
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }

    public String getLanguage() {
        return this.language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getLa() {
        return this.la;
    }

    public void setLa(String la) {
        this.la = la;
    }
}
