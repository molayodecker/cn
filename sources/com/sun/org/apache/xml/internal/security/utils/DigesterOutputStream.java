package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.algorithms.MessageDigestAlgorithm;
import java.io.ByteArrayOutputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/* loaded from: classes2.dex */
public class DigesterOutputStream extends ByteArrayOutputStream {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$DigesterOutputStream;
    static Logger log;
    static final byte[] none = "error".getBytes();
    final MessageDigestAlgorithm mda;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$DigesterOutputStream;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.DigesterOutputStream");
            class$com$sun$org$apache$xml$internal$security$utils$DigesterOutputStream = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    public DigesterOutputStream(MessageDigestAlgorithm messageDigestAlgorithm) {
        this.mda = messageDigestAlgorithm;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public byte[] getDigestValue() {
        return this.mda.digest();
    }

    @Override // java.io.ByteArrayOutputStream
    public byte[] toByteArray() {
        return none;
    }

    @Override // java.io.ByteArrayOutputStream, java.io.OutputStream
    public void write(int i) {
        this.mda.update((byte) i);
    }

    @Override // java.io.OutputStream
    public void write(byte[] bArr) {
        write(bArr, 0, bArr.length);
    }

    @Override // java.io.ByteArrayOutputStream, java.io.OutputStream
    public void write(byte[] bArr, int i, int i2) {
        log.log(Level.FINE, "Pre-digested input:");
        StringBuffer stringBuffer = new StringBuffer(i2);
        for (int i3 = i; i3 < i + i2; i3++) {
            stringBuffer.append((char) bArr[i3]);
        }
        log.log(Level.FINE, stringBuffer.toString());
        this.mda.update(bArr, i, i2);
    }
}
