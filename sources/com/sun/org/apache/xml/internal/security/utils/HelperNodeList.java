package com.sun.org.apache.xml.internal.security.utils;

import java.util.ArrayList;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class HelperNodeList implements NodeList {
    boolean _allNodesMustHaveSameParent;
    ArrayList nodes;

    public HelperNodeList() {
        this(false);
    }

    public HelperNodeList(boolean z) {
        this.nodes = new ArrayList(20);
        this._allNodesMustHaveSameParent = false;
        this._allNodesMustHaveSameParent = z;
    }

    public void appendChild(Node node) throws IllegalArgumentException {
        if (this._allNodesMustHaveSameParent && getLength() > 0 && item(0).getParentNode() != node.getParentNode()) {
            throw new IllegalArgumentException("Nodes have not the same Parent");
        }
        this.nodes.add(node);
    }

    @Override // org.w3c.dom.NodeList
    public int getLength() {
        return this.nodes.size();
    }

    public Document getOwnerDocument() {
        if (getLength() == 0) {
            return null;
        }
        return XMLUtils.getOwnerDocument(item(0));
    }

    @Override // org.w3c.dom.NodeList
    public Node item(int i) {
        return (Node) this.nodes.get(i);
    }
}
