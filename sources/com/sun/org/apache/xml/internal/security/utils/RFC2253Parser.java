package com.sun.org.apache.xml.internal.security.utils;

import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import org.apache.http.message.TokenParser;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes2.dex */
public class RFC2253Parser {
    static boolean _TOXML = true;
    static int counter = 0;

    static String changeLess32toRFC(String str) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        StringReader stringReader = new StringReader(str);
        while (true) {
            int i = stringReader.read();
            if (i <= -1) {
                return stringBuffer.toString();
            }
            char c = (char) i;
            stringBuffer.append(c);
            if (c == '\\') {
                char c2 = (char) stringReader.read();
                char c3 = (char) stringReader.read();
                if (((c2 < '0' || c2 > '9') && ((c2 < 'A' || c2 > 'F') && (c2 < 'a' || c2 > 'f'))) || ((c3 < '0' || c3 > '9') && ((c3 < 'A' || c3 > 'F') && (c3 < 'a' || c3 > 'f')))) {
                    stringBuffer.append(c2);
                    stringBuffer.append(c3);
                } else {
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append("");
                    stringBuffer2.append(c2);
                    stringBuffer2.append(c3);
                    stringBuffer.append((char) Byte.parseByte(stringBuffer2.toString(), 16));
                }
            }
        }
    }

    static String changeLess32toXML(String str) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        StringReader stringReader = new StringReader(str);
        while (true) {
            int i = stringReader.read();
            if (i <= -1) {
                return stringBuffer.toString();
            }
            if (i < 32) {
                stringBuffer.append(TokenParser.ESCAPE);
                stringBuffer.append(Integer.toHexString(i));
            } else {
                stringBuffer.append((char) i);
            }
        }
    }

    static String changeWStoRFC(String str) {
        StringBuffer stringBuffer = new StringBuffer();
        int i = 0;
        int i2 = 0;
        while (true) {
            int iIndexOf = str.indexOf("\\20", i);
            if (iIndexOf < 0) {
                stringBuffer.append(str.substring(i2));
                return stringBuffer.toString();
            }
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append(trim(str.substring(i2, iIndexOf)));
            stringBuffer2.append("\\ ");
            stringBuffer.append(stringBuffer2.toString());
            i2 = iIndexOf + 3;
            i = i2;
        }
    }

    static String changeWStoXML(String str) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        StringReader stringReader = new StringReader(str);
        while (true) {
            int i = stringReader.read();
            if (i <= -1) {
                return stringBuffer.toString();
            }
            char c = (char) i;
            if (c == '\\') {
                c = (char) stringReader.read();
                stringBuffer.append(TokenParser.ESCAPE);
                if (c == ' ') {
                    stringBuffer.append("20");
                }
            }
            stringBuffer.append(c);
        }
    }

    private static int countQuotes(String str, int i, int i2) {
        int i3 = 0;
        while (i < i2) {
            if (str.charAt(i) == '\"') {
                i3++;
            }
            i++;
        }
        return i3;
    }

    public static void main(String[] strArr) throws Exception {
        testToXML("CN=\"Steve, Kille\",  O=Isode Limited, C=GB");
        testToXML("CN=Steve Kille    ,   O=Isode Limited,C=GB");
        testToXML("\\ OU=Sales+CN=J. Smith,O=Widget Inc.,C=US\\ \\ ");
        testToXML("CN=L. Eagle,O=Sue\\, Grabbit and Runn,C=GB");
        testToXML("CN=Before\\0DAfter,O=Test,C=GB");
        testToXML("CN=\"L. Eagle,O=Sue, = + < > # ;Grabbit and Runn\",C=GB");
        testToXML("1.3.6.1.4.1.1466.0=#04024869,O=Test,C=GB");
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append('L');
        stringBuffer.append('u');
        stringBuffer.append((char) 50317);
        stringBuffer.append('i');
        stringBuffer.append((char) 50311);
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("SN=");
        stringBuffer2.append(stringBuffer.toString());
        testToXML(stringBuffer2.toString());
        testToRFC("CN=\"Steve, Kille\",  O=Isode Limited, C=GB");
        testToRFC("CN=Steve Kille    ,   O=Isode Limited,C=GB");
        testToRFC("\\20OU=Sales+CN=J. Smith,O=Widget Inc.,C=US\\20\\20 ");
        testToRFC("CN=L. Eagle,O=Sue\\, Grabbit and Runn,C=GB");
        testToRFC("CN=Before\\12After,O=Test,C=GB");
        testToRFC("CN=\"L. Eagle,O=Sue, = + < > # ;Grabbit and Runn\",C=GB");
        testToRFC("1.3.6.1.4.1.1466.0=\\#04024869,O=Test,C=GB");
        StringBuffer stringBuffer3 = new StringBuffer();
        stringBuffer3.append('L');
        stringBuffer3.append('u');
        stringBuffer3.append((char) 50317);
        stringBuffer3.append('i');
        stringBuffer3.append((char) 50311);
        StringBuffer stringBuffer4 = new StringBuffer();
        stringBuffer4.append("SN=");
        stringBuffer4.append(stringBuffer3.toString());
        testToRFC(stringBuffer4.toString());
    }

    public static String normalize(String str) {
        if (str == null || str.equals("")) {
            return "";
        }
        try {
            String strSemicolonToComma = semicolonToComma(str);
            StringBuffer stringBuffer = new StringBuffer();
            int i = 0;
            int i2 = 0;
            int iCountQuotes = 0;
            while (true) {
                int iIndexOf = strSemicolonToComma.indexOf(",", i);
                if (iIndexOf < 0) {
                    stringBuffer.append(parseRDN(trim(strSemicolonToComma.substring(i2))));
                    return stringBuffer.toString();
                }
                iCountQuotes += countQuotes(strSemicolonToComma, i, iIndexOf);
                if (iIndexOf > 0 && strSemicolonToComma.charAt(iIndexOf - 1) != '\\' && iCountQuotes % 2 != 1) {
                    StringBuffer stringBuffer2 = new StringBuffer();
                    stringBuffer2.append(parseRDN(strSemicolonToComma.substring(i2, iIndexOf).trim()));
                    stringBuffer2.append(",");
                    stringBuffer.append(stringBuffer2.toString());
                    i2 = iIndexOf + 1;
                    iCountQuotes = 0;
                }
                i = iIndexOf + 1;
            }
        } catch (IOException e) {
            return str;
        }
    }

    static String normalizeAT(String str) {
        String strTrim = str.toUpperCase().trim();
        return strTrim.startsWith("OID") ? strTrim.substring(3) : strTrim;
    }

    static String normalizeV(String str) throws IOException {
        String strTrim = trim(str);
        if (strTrim.startsWith("\"")) {
            StringBuffer stringBuffer = new StringBuffer();
            StringReader stringReader = new StringReader(strTrim.substring(1, strTrim.length() - 1));
            while (true) {
                int i = stringReader.read();
                if (i <= -1) {
                    break;
                }
                char c = (char) i;
                if (c == ',' || c == '=' || c == '+' || c == '<' || c == '>' || c == '#' || c == ';') {
                    stringBuffer.append(TokenParser.ESCAPE);
                }
                stringBuffer.append(c);
            }
            strTrim = trim(stringBuffer.toString());
        }
        if (!_TOXML) {
            return strTrim.startsWith("\\#") ? strTrim.substring(1) : strTrim;
        }
        if (!strTrim.startsWith(MqttTopic.MULTI_LEVEL_WILDCARD)) {
            return strTrim;
        }
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(TokenParser.ESCAPE);
        stringBuffer2.append(strTrim);
        return stringBuffer2.toString();
    }

    static String parseATAV(String str) throws IOException {
        int iIndexOf = str.indexOf("=");
        if (iIndexOf == -1) {
            return str;
        }
        if (iIndexOf > 0 && str.charAt(iIndexOf - 1) == '\\') {
            return str;
        }
        String strNormalizeAT = normalizeAT(str.substring(0, iIndexOf));
        String strNormalizeV = (strNormalizeAT.charAt(0) < '0' || strNormalizeAT.charAt(0) > '9') ? normalizeV(str.substring(iIndexOf + 1)) : str.substring(iIndexOf + 1);
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(strNormalizeAT);
        stringBuffer.append("=");
        stringBuffer.append(strNormalizeV);
        return stringBuffer.toString();
    }

    static String parseRDN(String str) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        int i = 0;
        int i2 = 0;
        int iCountQuotes = 0;
        while (true) {
            int iIndexOf = str.indexOf(MqttTopic.SINGLE_LEVEL_WILDCARD, i);
            if (iIndexOf < 0) {
                stringBuffer.append(parseATAV(trim(str.substring(i2))));
                return stringBuffer.toString();
            }
            iCountQuotes += countQuotes(str, i, iIndexOf);
            if (iIndexOf > 0 && str.charAt(iIndexOf - 1) != '\\' && iCountQuotes % 2 != 1) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append(parseATAV(trim(str.substring(i2, iIndexOf))));
                stringBuffer2.append(MqttTopic.SINGLE_LEVEL_WILDCARD);
                stringBuffer.append(stringBuffer2.toString());
                i2 = iIndexOf + 1;
                iCountQuotes = 0;
            }
            i = iIndexOf + 1;
        }
    }

    static String removeWSandReplace(String str, String str2, String str3) {
        StringBuffer stringBuffer = new StringBuffer();
        int i = 0;
        int i2 = 0;
        int iCountQuotes = 0;
        while (true) {
            int iIndexOf = str.indexOf(str2, i);
            if (iIndexOf < 0) {
                stringBuffer.append(trim(str.substring(i2)));
                return stringBuffer.toString();
            }
            iCountQuotes += countQuotes(str, i, iIndexOf);
            if (iIndexOf > 0 && str.charAt(iIndexOf - 1) != '\\' && iCountQuotes % 2 != 1) {
                StringBuffer stringBuffer2 = new StringBuffer();
                stringBuffer2.append(trim(str.substring(i2, iIndexOf)));
                stringBuffer2.append(str3);
                stringBuffer.append(stringBuffer2.toString());
                i2 = iIndexOf + 1;
                iCountQuotes = 0;
            }
            i = iIndexOf + 1;
        }
    }

    static String removeWhiteSpace(String str, String str2) {
        return removeWSandReplace(str, str2, str2);
    }

    public static String rfc2253toXMLdsig(String str) {
        _TOXML = true;
        return rfctoXML(normalize(str));
    }

    static String rfctoXML(String str) {
        try {
            return changeWStoXML(changeLess32toXML(str));
        } catch (Exception e) {
            return str;
        }
    }

    static String semicolonToComma(String str) {
        return removeWSandReplace(str, ";", ",");
    }

    static void testToRFC(String str) {
        PrintStream printStream = System.out;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("start ");
        int i = counter;
        counter = i + 1;
        stringBuffer.append(i);
        stringBuffer.append(": ");
        stringBuffer.append(str);
        printStream.println(stringBuffer.toString());
        PrintStream printStream2 = System.out;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("         ");
        stringBuffer2.append(xmldsigtoRFC2253(str));
        printStream2.println(stringBuffer2.toString());
        System.out.println("");
    }

    static void testToXML(String str) {
        PrintStream printStream = System.out;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("start ");
        int i = counter;
        counter = i + 1;
        stringBuffer.append(i);
        stringBuffer.append(": ");
        stringBuffer.append(str);
        printStream.println(stringBuffer.toString());
        PrintStream printStream2 = System.out;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append("         ");
        stringBuffer2.append(rfc2253toXMLdsig(str));
        printStream2.println(stringBuffer2.toString());
        System.out.println("");
    }

    static String trim(String str) {
        String strTrim = str.trim();
        int iIndexOf = str.indexOf(strTrim) + strTrim.length();
        if (str.length() <= iIndexOf || !strTrim.endsWith("\\") || strTrim.endsWith("\\\\") || str.charAt(iIndexOf) != ' ') {
            return strTrim;
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(strTrim);
        stringBuffer.append(" ");
        return stringBuffer.toString();
    }

    public static String xmldsigtoRFC2253(String str) {
        _TOXML = false;
        return xmltoRFC(normalize(str));
    }

    static String xmltoRFC(String str) {
        try {
            return changeWStoRFC(changeLess32toRFC(str));
        } catch (Exception e) {
            return str;
        }
    }
}
