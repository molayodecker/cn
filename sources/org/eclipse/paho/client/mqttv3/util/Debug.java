package org.eclipse.paho.client.mqttv3.util;

import java.util.Enumeration;
import java.util.Properties;
import org.apache.http.message.TokenParser;
import org.eclipse.paho.client.mqttv3.internal.ClientComms;
import org.eclipse.paho.client.mqttv3.logging.Logger;
import org.eclipse.paho.client.mqttv3.logging.LoggerFactory;

/* loaded from: classes3.dex */
public class Debug {
    private static final String CLASS_NAME;
    static /* synthetic */ Class class$0 = null;
    private static final String lineSep;
    private static final Logger log;
    private static final String separator = "==============";
    private String clientID;
    private ClientComms comms;

    static {
        Class<?> cls = class$0;
        if (cls == null) {
            try {
                cls = Class.forName("org.eclipse.paho.client.mqttv3.internal.ClientComms");
                class$0 = cls;
            } catch (ClassNotFoundException e) {
                throw new NoClassDefFoundError(e.getMessage());
            }
        }
        String name = cls.getName();
        CLASS_NAME = name;
        log = LoggerFactory.getLogger(LoggerFactory.MQTT_CLIENT_MSG_CAT, name);
        lineSep = System.getProperty("line.separator", "\n");
    }

    public Debug(String clientID, ClientComms comms) {
        this.clientID = clientID;
        this.comms = comms;
        log.setResourceName(clientID);
    }

    public void dumpClientDebug() {
        dumpClientComms();
        dumpConOptions();
        dumpClientState();
        dumpBaseDebug();
    }

    public void dumpBaseDebug() {
        dumpVersion();
        dumpSystemProperties();
        dumpMemoryTrace();
    }

    protected void dumpMemoryTrace() {
        log.dumpTrace();
    }

    protected void dumpVersion() {
        StringBuffer vInfo = new StringBuffer();
        String str = lineSep;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(str));
        stringBuffer.append(separator);
        stringBuffer.append(" Version Info ");
        stringBuffer.append(separator);
        stringBuffer.append(str);
        vInfo.append(stringBuffer.toString());
        StringBuffer stringBuffer2 = new StringBuffer(String.valueOf(left("Version", 20, TokenParser.SP)));
        stringBuffer2.append(":  ");
        stringBuffer2.append(ClientComms.VERSION);
        stringBuffer2.append(str);
        vInfo.append(stringBuffer2.toString());
        StringBuffer stringBuffer3 = new StringBuffer(String.valueOf(left("Build Level", 20, TokenParser.SP)));
        stringBuffer3.append(":  ");
        stringBuffer3.append(ClientComms.BUILD_LEVEL);
        stringBuffer3.append(str);
        vInfo.append(stringBuffer3.toString());
        StringBuffer stringBuffer4 = new StringBuffer("==========================================");
        stringBuffer4.append(str);
        vInfo.append(stringBuffer4.toString());
        log.fine(CLASS_NAME, "dumpVersion", vInfo.toString());
    }

    public void dumpSystemProperties() {
        Properties sysProps = System.getProperties();
        log.fine(CLASS_NAME, "dumpSystemProperties", dumpProperties(sysProps, "SystemProperties").toString());
    }

    public void dumpClientState() {
        ClientComms clientComms = this.comms;
        if (clientComms != null && clientComms.getClientState() != null) {
            Properties props = this.comms.getClientState().getDebug();
            Logger logger = log;
            String str = CLASS_NAME;
            StringBuffer stringBuffer = new StringBuffer(String.valueOf(this.clientID));
            stringBuffer.append(" : ClientState");
            logger.fine(str, "dumpClientState", dumpProperties(props, stringBuffer.toString()).toString());
        }
    }

    public void dumpClientComms() {
        ClientComms clientComms = this.comms;
        if (clientComms != null) {
            Properties props = clientComms.getDebug();
            Logger logger = log;
            String str = CLASS_NAME;
            StringBuffer stringBuffer = new StringBuffer(String.valueOf(this.clientID));
            stringBuffer.append(" : ClientComms");
            logger.fine(str, "dumpClientComms", dumpProperties(props, stringBuffer.toString()).toString());
        }
    }

    public void dumpConOptions() {
        ClientComms clientComms = this.comms;
        if (clientComms != null) {
            Properties props = clientComms.getConOptions().getDebug();
            Logger logger = log;
            String str = CLASS_NAME;
            StringBuffer stringBuffer = new StringBuffer(String.valueOf(this.clientID));
            stringBuffer.append(" : Connect Options");
            logger.fine(str, "dumpConOptions", dumpProperties(props, stringBuffer.toString()).toString());
        }
    }

    public static String dumpProperties(Properties props, String name) {
        StringBuffer propStr = new StringBuffer();
        Enumeration propsE = props.propertyNames();
        String str = lineSep;
        StringBuffer stringBuffer = new StringBuffer(String.valueOf(str));
        stringBuffer.append(separator);
        stringBuffer.append(" ");
        stringBuffer.append(name);
        stringBuffer.append(" ");
        stringBuffer.append(separator);
        stringBuffer.append(str);
        propStr.append(stringBuffer.toString());
        while (propsE.hasMoreElements()) {
            String key = (String) propsE.nextElement();
            StringBuffer stringBuffer2 = new StringBuffer(String.valueOf(left(key, 28, TokenParser.SP)));
            stringBuffer2.append(":  ");
            stringBuffer2.append(props.get(key));
            stringBuffer2.append(lineSep);
            propStr.append(stringBuffer2.toString());
        }
        StringBuffer stringBuffer3 = new StringBuffer("==========================================");
        stringBuffer3.append(lineSep);
        propStr.append(stringBuffer3.toString());
        return propStr.toString();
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
