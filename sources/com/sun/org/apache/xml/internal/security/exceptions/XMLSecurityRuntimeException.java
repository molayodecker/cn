package com.sun.org.apache.xml.internal.security.exceptions;

import com.sun.org.apache.xml.internal.security.utils.I18n;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.text.MessageFormat;

/* loaded from: classes2.dex */
public class XMLSecurityRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1;
    protected String msgID;
    protected Exception originalException;

    public XMLSecurityRuntimeException() {
        super("Missing message string");
        this.originalException = null;
        this.msgID = null;
        this.originalException = null;
    }

    public XMLSecurityRuntimeException(Exception exc) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Missing message ID to locate message string in resource bundle \"com/sun/org/apache/xml/internal/security/resource/xmlsecurity\". Original Exception was a ");
        stringBuffer.append(exc.getClass().getName());
        stringBuffer.append(" and message ");
        stringBuffer.append(exc.getMessage());
        super(stringBuffer.toString());
        this.originalException = null;
        this.originalException = exc;
    }

    public XMLSecurityRuntimeException(String str) {
        super(I18n.getExceptionMessage(str));
        this.originalException = null;
        this.msgID = str;
        this.originalException = null;
    }

    public XMLSecurityRuntimeException(String str, Exception exc) {
        super(I18n.getExceptionMessage(str, exc));
        this.originalException = null;
        this.msgID = str;
        this.originalException = exc;
    }

    public XMLSecurityRuntimeException(String str, Object[] objArr) {
        super(MessageFormat.format(I18n.getExceptionMessage(str), objArr));
        this.originalException = null;
        this.msgID = str;
        this.originalException = null;
    }

    public XMLSecurityRuntimeException(String str, Object[] objArr, Exception exc) {
        super(MessageFormat.format(I18n.getExceptionMessage(str), objArr));
        this.originalException = null;
        this.msgID = str;
        this.originalException = exc;
    }

    public String getMsgID() {
        String str = this.msgID;
        return str == null ? "Missing message ID" : str;
    }

    public Exception getOriginalException() {
        return this.originalException;
    }

    @Override // java.lang.Throwable
    public void printStackTrace() {
        synchronized (System.err) {
            super.printStackTrace(System.err);
            Exception exc = this.originalException;
            if (exc != null) {
                exc.printStackTrace(System.err);
            }
        }
    }

    @Override // java.lang.Throwable
    public void printStackTrace(PrintStream printStream) {
        super.printStackTrace(printStream);
        Exception exc = this.originalException;
        if (exc != null) {
            exc.printStackTrace(printStream);
        }
    }

    @Override // java.lang.Throwable
    public void printStackTrace(PrintWriter printWriter) {
        super.printStackTrace(printWriter);
        Exception exc = this.originalException;
        if (exc != null) {
            exc.printStackTrace(printWriter);
        }
    }

    @Override // java.lang.Throwable
    public String toString() {
        String name = getClass().getName();
        String localizedMessage = super.getLocalizedMessage();
        if (localizedMessage != null) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(name);
            stringBuffer.append(": ");
            stringBuffer.append(localizedMessage);
            name = stringBuffer.toString();
        }
        if (this.originalException == null) {
            return name;
        }
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(name);
        stringBuffer2.append("\nOriginal Exception was ");
        stringBuffer2.append(this.originalException.toString());
        return stringBuffer2.toString();
    }
}
