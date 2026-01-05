package com.sun.org.apache.xml.internal.security.c14n.implementations;

import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
class NameSpaceSymbEntry implements Cloneable {
    Attr n;
    String prefix;
    boolean rendered;
    String uri;
    int level = 0;
    String lastrendered = null;

    NameSpaceSymbEntry(String str, Attr attr, boolean z, String str2) {
        this.rendered = false;
        this.uri = str;
        this.rendered = z;
        this.n = attr;
        this.prefix = str2;
    }

    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }
}
