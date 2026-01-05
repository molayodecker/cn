package com.sun.org.apache.xml.internal.security.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/* loaded from: classes2.dex */
public class JavaUtils {
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$JavaUtils;
    static Logger log;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$JavaUtils;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.JavaUtils");
            class$com$sun$org$apache$xml$internal$security$utils$JavaUtils = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
    }

    private JavaUtils() {
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static byte[] getBytesFromFile(String str) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(str);
        try {
            UnsyncByteArrayOutputStream unsyncByteArrayOutputStream = new UnsyncByteArrayOutputStream();
            byte[] bArr = new byte[1024];
            while (true) {
                int i = fileInputStream.read(bArr);
                if (i <= 0) {
                    return unsyncByteArrayOutputStream.toByteArray();
                }
                unsyncByteArrayOutputStream.write(bArr, 0, i);
            }
        } finally {
            fileInputStream.close();
        }
    }

    public static byte[] getBytesFromStream(InputStream inputStream) throws IOException {
        UnsyncByteArrayOutputStream unsyncByteArrayOutputStream = new UnsyncByteArrayOutputStream();
        byte[] bArr = new byte[1024];
        while (true) {
            int i = inputStream.read(bArr);
            if (i <= 0) {
                return unsyncByteArrayOutputStream.toByteArray();
            }
            unsyncByteArrayOutputStream.write(bArr, 0, i);
        }
    }

    public static void writeBytesToFilename(String str, byte[] bArr) throws IOException {
        FileOutputStream fileOutputStream = null;
        try {
            if (str == null || bArr == null) {
                log.log(Level.FINE, "writeBytesToFilename got null byte[] pointed");
            } else {
                FileOutputStream fileOutputStream2 = new FileOutputStream(new File(str));
                try {
                    fileOutputStream2.write(bArr);
                    fileOutputStream2.close();
                } catch (IOException e) {
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e2) {
                        }
                    }
                }
            }
        } catch (IOException e3) {
        }
    }
}
