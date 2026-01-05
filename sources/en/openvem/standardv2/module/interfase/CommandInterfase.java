package en.openvem.standardv2.module.interfase;

/* loaded from: classes.dex */
public interface CommandInterfase {
    void aisle_State(int status, String code);

    void delvier(int status, int code, String erro_code);

    void postCard(String card_no);
}
