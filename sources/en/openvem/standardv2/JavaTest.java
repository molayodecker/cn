package en.openvem.standardv2;

import android_serialport_api.vendele_util.VendeleComUtil;
import android_serialport_api.vendele_util.VendeleCommandUtil;
import en.openvem.standardv2.config.ConfigUtil;

/* loaded from: classes3.dex */
public class JavaTest {
    public static void main(String[] args) throws NumberFormatException {
        try {
            int price_hex = (int) (Double.parseDouble(ConfigUtil.WX_FACE_YONG) * 100.0d);
            StringBuilder sb = new StringBuilder();
            sb.append(padPrice(price_hex + ""));
            sb.append(VendeleComUtil.CMD_POLL);
            String msg_price = sb.toString();
            VendeleCommandUtil.setCmdAndData(VendeleComUtil.CMD_PC_MDB_CASHLESS_ENTER_SESSION, msg_price);
            System.out.println("padPrice:" + padPrice("55") + VendeleComUtil.CMD_POLL);
            System.out.println("setCmdAndData:" + VendeleCommandUtil.command());
            double total_price = Double.parseDouble("1.5");
            Double D1 = Double.valueOf(total_price);
            int cash = D1.intValue();
            System.out.println("cash:" + cash);
            System.out.println("integerToHexString:" + integerToHexString(20));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String padPrice(String price) {
        if (price != null) {
            while (price.length() != 8) {
                price = ConfigUtil.WX_FACE_YONG_UNKNOW + price;
            }
        }
        return price;
    }

    public static String integerToHexString(int s) {
        String ss = Integer.toHexString(s);
        if (ss.length() % 2 != 0) {
            ss = ConfigUtil.WX_FACE_YONG_UNKNOW + ss;
        }
        return ss.toUpperCase();
    }
}
