package com.sun.org.apache.xml.internal.security.utils;

import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/* loaded from: classes2.dex */
public class IgnoreAllErrorHandler implements ErrorHandler {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$IgnoreAllErrorHandler;
    static Logger log;
    static final boolean throwExceptions;
    static final boolean warnOnExceptions;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$IgnoreAllErrorHandler;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.IgnoreAllErrorHandler");
            class$com$sun$org$apache$xml$internal$security$utils$IgnoreAllErrorHandler = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        warnOnExceptions = System.getProperty("com.sun.org.apache.xml.internal.security.test.warn.on.exceptions", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
        throwExceptions = System.getProperty("com.sun.org.apache.xml.internal.security.test.throw.exceptions", ConfigData.CONFIG_FALSE).equals(ConfigData.CONFIG_TRUE);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    @Override // org.xml.sax.ErrorHandler
    public void error(SAXParseException sAXParseException) throws SAXException {
        if (warnOnExceptions) {
            log.log(Level.SEVERE, "", (Throwable) sAXParseException);
        }
        if (throwExceptions) {
            throw sAXParseException;
        }
    }

    @Override // org.xml.sax.ErrorHandler
    public void fatalError(SAXParseException sAXParseException) throws SAXException {
        if (warnOnExceptions) {
            log.log(Level.WARNING, "", (Throwable) sAXParseException);
        }
        if (throwExceptions) {
            throw sAXParseException;
        }
    }

    @Override // org.xml.sax.ErrorHandler
    public void warning(SAXParseException sAXParseException) throws SAXException {
        if (warnOnExceptions) {
            log.log(Level.WARNING, "", (Throwable) sAXParseException);
        }
        if (throwExceptions) {
            throw sAXParseException;
        }
    }
}
