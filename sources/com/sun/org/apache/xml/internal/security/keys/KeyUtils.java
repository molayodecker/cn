package com.sun.org.apache.xml.internal.security.keys;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import com.sun.org.apache.xml.internal.security.keys.content.KeyName;
import com.sun.org.apache.xml.internal.security.keys.content.MgmtData;
import com.sun.org.apache.xml.internal.security.keys.content.X509Data;
import java.io.PrintStream;
import java.security.PublicKey;

/* loaded from: classes2.dex */
public class KeyUtils {
    private KeyUtils() {
    }

    public static void prinoutKeyInfo(KeyInfo keyInfo, PrintStream printStream) throws XMLSecurityException {
        for (int i = 0; i < keyInfo.lengthKeyName(); i++) {
            KeyName keyNameItemKeyName = keyInfo.itemKeyName(i);
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("KeyName(");
            stringBuffer.append(i);
            stringBuffer.append(")=\"");
            stringBuffer.append(keyNameItemKeyName.getKeyName());
            stringBuffer.append("\"");
            printStream.println(stringBuffer.toString());
        }
        for (int i2 = 0; i2 < keyInfo.lengthKeyValue(); i2++) {
            PublicKey publicKey = keyInfo.itemKeyValue(i2).getPublicKey();
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("KeyValue Nr. ");
            stringBuffer2.append(i2);
            printStream.println(stringBuffer2.toString());
            printStream.println(publicKey);
        }
        for (int i3 = 0; i3 < keyInfo.lengthMgmtData(); i3++) {
            MgmtData mgmtDataItemMgmtData = keyInfo.itemMgmtData(i3);
            StringBuffer stringBuffer3 = new StringBuffer();
            stringBuffer3.append("MgmtData(");
            stringBuffer3.append(i3);
            stringBuffer3.append(")=\"");
            stringBuffer3.append(mgmtDataItemMgmtData.getMgmtData());
            stringBuffer3.append("\"");
            printStream.println(stringBuffer3.toString());
        }
        for (int i4 = 0; i4 < keyInfo.lengthX509Data(); i4++) {
            X509Data x509DataItemX509Data = keyInfo.itemX509Data(i4);
            StringBuffer stringBuffer4 = new StringBuffer();
            stringBuffer4.append("X509Data(");
            stringBuffer4.append(i4);
            stringBuffer4.append(")=\"");
            String str = "";
            stringBuffer4.append(x509DataItemX509Data.containsCertificate() ? "Certificate " : "");
            if (x509DataItemX509Data.containsIssuerSerial()) {
                str = "IssuerSerial ";
            }
            stringBuffer4.append(str);
            stringBuffer4.append("\"");
            printStream.println(stringBuffer4.toString());
        }
    }
}
