package org.eclipse.paho.client.mqttv3.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import org.apache.http.message.TokenParser;

/* loaded from: classes3.dex */
public class SimpleLogFormatter extends Formatter {
    private static final String LS = System.getProperty("line.separator");

    @Override // java.util.logging.Formatter
    public String format(LogRecord r) {
        StringBuffer sb = new StringBuffer();
        sb.append(r.getLevel().getName());
        sb.append("\t");
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(MessageFormat.format("{0, date, yy-MM-dd} {0, time, kk:mm:ss.SSSS} ", new Date(r.getMillis()))));
        stringBuffer.append("\t");
        sb.append(stringBuffer.toString());
        String cnm = r.getSourceClassName();
        String cn = "";
        if (cnm != null) {
            int cnl = cnm.length();
            if (cnl > 20) {
                cn = r.getSourceClassName().substring(cnl - 19);
            } else {
                char[] sp = {TokenParser.SP};
                StringBuffer sb1 = new StringBuffer().append(cnm);
                sb1.append(sp, 0, 1);
                cn = sb1.toString();
            }
        }
        sb.append(cn);
        sb.append("\t");
        sb.append(" ");
        sb.append(left(r.getSourceMethodName(), 23, TokenParser.SP));
        sb.append("\t");
        sb.append(r.getThreadID());
        sb.append("\t");
        sb.append(formatMessage(r));
        sb.append(LS);
        if (r.getThrown() != null) {
            sb.append("Throwable occurred: ");
            Throwable t = r.getThrown();
            PrintWriter pw = null;
            try {
                StringWriter sw = new StringWriter();
                pw = new PrintWriter(sw);
                t.printStackTrace(pw);
                sb.append(sw.toString());
                try {
                    pw.close();
                } catch (Exception e) {
                }
            } catch (Throwable th) {
                if (pw != null) {
                    try {
                        pw.close();
                    } catch (Exception e2) {
                    }
                }
                throw th;
            }
        }
        return sb.toString();
    }

    public static String left(String s, int width, char fillChar) {
        if (s.length() >= width) {
            return s;
        }
        StringBuffer sb = new StringBuffer(width);
        sb.append(s);
        int i = width - s.length();
        while (true) {
            i--;
            if (i >= 0) {
                sb.append(fillChar);
            } else {
                return sb.toString();
            }
        }
    }
}
