package com.sun.org.apache.xml.internal.security.c14n.implementations;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public class NameSpaceSymbTable {
    static final String XMLNS = "xmlns";
    static final SymbMap initialMap;
    int nameSpaces = 0;
    boolean cloned = true;
    List level = new ArrayList(10);
    SymbMap symb = (SymbMap) initialMap.clone();

    static {
        SymbMap symbMap = new SymbMap();
        initialMap = symbMap;
        NameSpaceSymbEntry nameSpaceSymbEntry = new NameSpaceSymbEntry("", null, true, XMLNS);
        nameSpaceSymbEntry.lastrendered = "";
        symbMap.put(XMLNS, nameSpaceSymbEntry);
    }

    public boolean addMapping(String str, String str2, Attr attr) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry != null && str2.equals(nameSpaceSymbEntry.uri)) {
            return false;
        }
        NameSpaceSymbEntry nameSpaceSymbEntry2 = new NameSpaceSymbEntry(str2, attr, false, str);
        needsClone();
        this.symb.put(str, nameSpaceSymbEntry2);
        if (nameSpaceSymbEntry != null) {
            nameSpaceSymbEntry2.lastrendered = nameSpaceSymbEntry.lastrendered;
            if (nameSpaceSymbEntry.lastrendered != null && nameSpaceSymbEntry.lastrendered.equals(str2)) {
                nameSpaceSymbEntry2.rendered = true;
            }
        }
        return true;
    }

    public Node addMappingAndRender(String str, String str2, Attr attr) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry != null && str2.equals(nameSpaceSymbEntry.uri)) {
            if (nameSpaceSymbEntry.rendered) {
                return null;
            }
            NameSpaceSymbEntry nameSpaceSymbEntry2 = (NameSpaceSymbEntry) nameSpaceSymbEntry.clone();
            needsClone();
            this.symb.put(str, nameSpaceSymbEntry2);
            nameSpaceSymbEntry2.lastrendered = str2;
            nameSpaceSymbEntry2.rendered = true;
            return nameSpaceSymbEntry2.n;
        }
        NameSpaceSymbEntry nameSpaceSymbEntry3 = new NameSpaceSymbEntry(str2, attr, true, str);
        nameSpaceSymbEntry3.lastrendered = str2;
        needsClone();
        this.symb.put(str, nameSpaceSymbEntry3);
        if (nameSpaceSymbEntry == null || nameSpaceSymbEntry.lastrendered == null || !nameSpaceSymbEntry.lastrendered.equals(str2)) {
            return nameSpaceSymbEntry3.n;
        }
        nameSpaceSymbEntry3.rendered = true;
        return null;
    }

    public int getLevel() {
        return this.level.size();
    }

    public Attr getMapping(String str) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry == null || nameSpaceSymbEntry.rendered) {
            return null;
        }
        NameSpaceSymbEntry nameSpaceSymbEntry2 = (NameSpaceSymbEntry) nameSpaceSymbEntry.clone();
        needsClone();
        this.symb.put(str, nameSpaceSymbEntry2);
        nameSpaceSymbEntry2.rendered = true;
        nameSpaceSymbEntry2.level = this.nameSpaces;
        nameSpaceSymbEntry2.lastrendered = nameSpaceSymbEntry2.uri;
        return nameSpaceSymbEntry2.n;
    }

    public Attr getMappingWithoutRendered(String str) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry == null || nameSpaceSymbEntry.rendered) {
            return null;
        }
        return nameSpaceSymbEntry.n;
    }

    public void getUnrenderedNodes(Collection collection) {
        for (NameSpaceSymbEntry nameSpaceSymbEntry : this.symb.entrySet()) {
            if (!nameSpaceSymbEntry.rendered && nameSpaceSymbEntry.n != null) {
                NameSpaceSymbEntry nameSpaceSymbEntry2 = (NameSpaceSymbEntry) nameSpaceSymbEntry.clone();
                needsClone();
                this.symb.put(nameSpaceSymbEntry2.prefix, nameSpaceSymbEntry2);
                nameSpaceSymbEntry2.lastrendered = nameSpaceSymbEntry2.uri;
                nameSpaceSymbEntry2.rendered = true;
                collection.add(nameSpaceSymbEntry2.n);
            }
        }
    }

    final void needsClone() {
        if (this.cloned) {
            return;
        }
        List list = this.level;
        list.set(list.size() - 1, this.symb);
        this.symb = (SymbMap) this.symb.clone();
        this.cloned = true;
    }

    public void outputNodePop() {
        this.nameSpaces--;
        pop();
    }

    public void outputNodePush() {
        this.nameSpaces++;
        push();
    }

    public void pop() {
        int size = this.level.size() - 1;
        Object objRemove = this.level.remove(size);
        if (objRemove != null) {
            this.symb = (SymbMap) objRemove;
            if (size != 0) {
                this.cloned = this.level.get(size - 1) != this.symb;
                return;
            }
        }
        this.cloned = false;
    }

    public void push() {
        this.level.add(null);
        this.cloned = false;
    }

    public void removeMapping(String str) {
        if (this.symb.get(str) != null) {
            needsClone();
            this.symb.put(str, null);
        }
    }

    public void removeMappingIfNotRender(String str) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry == null || nameSpaceSymbEntry.rendered) {
            return;
        }
        needsClone();
        this.symb.put(str, null);
    }

    public boolean removeMappingIfRender(String str) {
        NameSpaceSymbEntry nameSpaceSymbEntry = this.symb.get(str);
        if (nameSpaceSymbEntry == null || !nameSpaceSymbEntry.rendered) {
            return false;
        }
        needsClone();
        this.symb.put(str, null);
        return false;
    }
}
