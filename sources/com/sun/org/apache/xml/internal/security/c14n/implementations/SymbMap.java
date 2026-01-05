package com.sun.org.apache.xml.internal.security.c14n.implementations;

import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
class SymbMap implements Cloneable {
    int free = 23;
    NameSpaceSymbEntry[] entries = new NameSpaceSymbEntry[23];
    String[] keys = new String[23];

    SymbMap() {
    }

    protected Object clone() {
        try {
            SymbMap symbMap = (SymbMap) super.clone();
            NameSpaceSymbEntry[] nameSpaceSymbEntryArr = new NameSpaceSymbEntry[this.entries.length];
            symbMap.entries = nameSpaceSymbEntryArr;
            NameSpaceSymbEntry[] nameSpaceSymbEntryArr2 = this.entries;
            System.arraycopy(nameSpaceSymbEntryArr2, 0, nameSpaceSymbEntryArr, 0, nameSpaceSymbEntryArr2.length);
            String[] strArr = new String[this.keys.length];
            symbMap.keys = strArr;
            String[] strArr2 = this.keys;
            System.arraycopy(strArr2, 0, strArr, 0, strArr2.length);
            return symbMap;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }

    List entrySet() {
        ArrayList arrayList = new ArrayList();
        int i = 0;
        while (true) {
            NameSpaceSymbEntry[] nameSpaceSymbEntryArr = this.entries;
            if (i >= nameSpaceSymbEntryArr.length) {
                return arrayList;
            }
            if (nameSpaceSymbEntryArr[i] != null && !"".equals(nameSpaceSymbEntryArr[i].uri)) {
                arrayList.add(this.entries[i]);
            }
            i++;
        }
    }

    NameSpaceSymbEntry get(String str) {
        return this.entries[index(str)];
    }

    protected int index(Object obj) {
        String str;
        String[] strArr = this.keys;
        int length = strArr.length;
        int iHashCode = (obj.hashCode() & Integer.MAX_VALUE) % length;
        String str2 = strArr[iHashCode];
        if (str2 != null && !str2.equals(obj)) {
            int i = length - 1;
            do {
                iHashCode = iHashCode == i ? 0 : iHashCode + 1;
                str = strArr[iHashCode];
                if (str == null) {
                    break;
                }
            } while (!str.equals(obj));
        }
        return iHashCode;
    }

    void put(String str, NameSpaceSymbEntry nameSpaceSymbEntry) {
        int iIndex = index(str);
        String[] strArr = this.keys;
        String str2 = strArr[iIndex];
        strArr[iIndex] = str;
        this.entries[iIndex] = nameSpaceSymbEntry;
        if (str2 == null || !str2.equals(str)) {
            int i = this.free - 1;
            this.free = i;
            if (i == 0) {
                int length = this.entries.length;
                this.free = length;
                rehash(length << 2);
            }
        }
    }

    protected void rehash(int i) {
        String[] strArr = this.keys;
        int length = strArr.length;
        NameSpaceSymbEntry[] nameSpaceSymbEntryArr = this.entries;
        this.keys = new String[i];
        this.entries = new NameSpaceSymbEntry[i];
        while (true) {
            int i2 = length - 1;
            if (length <= 0) {
                return;
            }
            if (strArr[i2] != null) {
                String str = strArr[i2];
                int iIndex = index(str);
                this.keys[iIndex] = str;
                this.entries[iIndex] = nameSpaceSymbEntryArr[i2];
            }
            length = i2;
        }
    }
}
