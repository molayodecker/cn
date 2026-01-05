package com.epton.sdk;

import android.util.Log;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.Iterator;
import java.util.Vector;

/* loaded from: classes2.dex */
public class a {
    private static final String a = "SerialPort";
    private Vector<C0005a> b = null;

    /* renamed from: com.epton.sdk.a$a, reason: collision with other inner class name */
    public class C0005a {
        Vector<File> a = null;
        private String c;
        private String d;

        public C0005a(String str, String str2) {
            this.c = str;
            this.d = str2;
        }

        public Vector<File> a() {
            if (this.a == null) {
                this.a = new Vector<>();
                File[] fileArrListFiles = new File("/dev").listFiles();
                for (int i = 0; i < fileArrListFiles.length; i++) {
                    if (fileArrListFiles[i].getAbsolutePath().startsWith(this.d)) {
                        Log.d(a.a, "Found new device: " + fileArrListFiles[i]);
                        this.a.add(fileArrListFiles[i]);
                    }
                }
            }
            return this.a;
        }

        public String b() {
            return this.c;
        }
    }

    Vector<C0005a> a() throws IOException {
        if (this.b == null) {
            this.b = new Vector<>();
            LineNumberReader lineNumberReader = new LineNumberReader(new FileReader("/proc/tty/drivers"));
            while (true) {
                String line = lineNumberReader.readLine();
                if (line == null) {
                    break;
                }
                String strTrim = line.substring(0, 21).trim();
                String[] strArrSplit = line.split(" +");
                if (strArrSplit.length >= 5 && strArrSplit[strArrSplit.length - 1].equals("serial")) {
                    Log.d(a, "Found new driver " + strTrim + " on " + strArrSplit[strArrSplit.length - 4]);
                    this.b.add(new C0005a(strTrim, strArrSplit[strArrSplit.length + (-4)]));
                }
            }
            lineNumberReader.close();
        }
        return this.b;
    }

    public String[] b() {
        Vector vector = new Vector();
        try {
            Iterator<C0005a> it = a().iterator();
            while (it.hasNext()) {
                C0005a next = it.next();
                Iterator<File> it2 = next.a().iterator();
                while (it2.hasNext()) {
                    vector.add(String.format("%s (%s)", it2.next().getName(), next.b()));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return (String[]) vector.toArray(new String[vector.size()]);
    }

    public String[] c() {
        Vector vector = new Vector();
        try {
            Iterator<C0005a> it = a().iterator();
            while (it.hasNext()) {
                Iterator<File> it2 = it.next().a().iterator();
                while (it2.hasNext()) {
                    vector.add(it2.next().getAbsolutePath());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return (String[]) vector.toArray(new String[vector.size()]);
    }
}
