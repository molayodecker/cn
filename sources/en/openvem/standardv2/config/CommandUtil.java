package en.openvem.standardv2.config;

import en.openvem.standardv2.utils.DataUtil;

/* loaded from: classes3.dex */
public class CommandUtil {
    public static final String ACK = "fafb420043";
    public static final String COM_A3 = "a3";
    public static final String COM_A4 = "a4";
    public static final String COM_A5 = "a5";
    public static final String COM_B9 = "b9";
    public static final String POLL = "fafb410040";
    public static final String RECDATA_02 = "02";
    public static final String RECDATA_04 = "04";
    public static final String RECDATA_29 = "29";
    public static final String RECDATA_52 = "52";
    public static final String COM_TEM = DataUtil.command("b901");
    public static final String COM_MACINE = DataUtil.command("b800");
    public static final String COM_GRATING_BOARD = DataUtil.command("b70a");
    public static final String COM_HANDSHAKE = DataUtil.command("faa1");
    public static final String COM_INIT = DataUtil.command("d0");
    public static final String COM_GRATING_PLATFORM = DataUtil.command("d7");
    public static final String COM_FAULT_TOLONG = DataUtil.command("fbd5");
    public static final String COM_FAULT_ELECTRICITY = DataUtil.command("fbd7");
    public static final String COM_FAULT_DOOROPEN = DataUtil.command("fbd8");
}
