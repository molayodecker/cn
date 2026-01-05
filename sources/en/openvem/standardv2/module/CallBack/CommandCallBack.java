package en.openvem.standardv2.module.CallBack;

import en.openvem.standardv2.module.interfase.CommandInterfase;

/* loaded from: classes3.dex */
public class CommandCallBack {
    private static CommandInterfase commandInterfase;

    public static void setCallBack(CommandInterfase callBack) {
        commandInterfase = callBack;
    }

    public static void doPostCard(String card_no) {
        CommandInterfase commandInterfase2 = commandInterfase;
        if (commandInterfase2 == null) {
            return;
        }
        commandInterfase2.postCard(card_no);
    }

    public static void doAisle_State(int status, String code) {
        CommandInterfase commandInterfase2 = commandInterfase;
        if (commandInterfase2 == null) {
            return;
        }
        commandInterfase2.aisle_State(status, code);
    }

    public static void doDelvier(int status, int code, String erro_code) {
        CommandInterfase commandInterfase2 = commandInterfase;
        if (commandInterfase2 == null) {
            return;
        }
        commandInterfase2.delvier(status, code, erro_code);
    }
}
