package com.sun.org.apache.xml.internal.security.transforms.implementations;

import com.sun.org.apache.xml.internal.security.signature.NodeFilter;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.util.Iterator;
import java.util.Set;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
class XPath2NodeFilter implements NodeFilter {
    boolean hasIntersectNodes;
    boolean hasSubstractNodes;
    boolean hasUnionNodes;
    Set intersectNodes;
    Set substractNodes;
    Set unionNodes;
    int inSubstract = -1;
    int inIntersect = -1;
    int inUnion = -1;

    XPath2NodeFilter(Set set, Set set2, Set set3) {
        this.unionNodes = set;
        this.hasUnionNodes = !set.isEmpty();
        this.substractNodes = set2;
        this.hasSubstractNodes = !set2.isEmpty();
        this.intersectNodes = set3;
        this.hasIntersectNodes = !set3.isEmpty();
    }

    static boolean inList(Node node, Set set) {
        return set.contains(node);
    }

    static boolean rooted(Node node, Set set) {
        if (set.contains(node)) {
            return true;
        }
        Iterator it = set.iterator();
        while (it.hasNext()) {
            if (XMLUtils.isDescendantOrSelf((Node) it.next(), node)) {
                return true;
            }
        }
        return false;
    }

    @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
    public int isNodeInclude(Node node) {
        int i = (this.hasSubstractNodes && rooted(node, this.substractNodes)) ? -1 : (!this.hasIntersectNodes || rooted(node, this.intersectNodes)) ? 1 : 0;
        if (i == 1) {
            return 1;
        }
        return this.hasUnionNodes ? rooted(node, this.unionNodes) ? 1 : 0 : i;
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x001f  */
    @Override // com.sun.org.apache.xml.internal.security.signature.NodeFilter
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public int isNodeIncludeDO(org.w3c.dom.Node r6, int r7) {
        /*
            r5 = this;
            boolean r0 = r5.hasSubstractNodes
            r1 = 1
            r2 = -1
            if (r0 == 0) goto L1f
            int r0 = r5.inSubstract
            if (r0 == r2) goto Lc
            if (r7 > r0) goto L19
        Lc:
            java.util.Set r0 = r5.substractNodes
            boolean r0 = inList(r6, r0)
            if (r0 == 0) goto L17
            r5.inSubstract = r7
            goto L19
        L17:
            r5.inSubstract = r2
        L19:
            int r0 = r5.inSubstract
            if (r0 == r2) goto L1f
            r0 = -1
            goto L20
        L1f:
            r0 = 1
        L20:
            r3 = 0
            if (r0 == r2) goto L3b
            boolean r4 = r5.hasIntersectNodes
            if (r4 == 0) goto L3b
            int r4 = r5.inIntersect
            if (r4 == r2) goto L2d
            if (r7 > r4) goto L3b
        L2d:
            java.util.Set r4 = r5.intersectNodes
            boolean r4 = inList(r6, r4)
            if (r4 != 0) goto L39
            r5.inIntersect = r2
            r0 = 0
            goto L3b
        L39:
            r5.inIntersect = r7
        L3b:
            int r4 = r5.inUnion
            if (r7 > r4) goto L41
            r5.inUnion = r2
        L41:
            if (r0 != r1) goto L44
            return r1
        L44:
            boolean r4 = r5.hasUnionNodes
            if (r4 == 0) goto L5b
            int r0 = r5.inUnion
            if (r0 != r2) goto L56
            java.util.Set r0 = r5.unionNodes
            boolean r6 = inList(r6, r0)
            if (r6 == 0) goto L56
            r5.inUnion = r7
        L56:
            int r6 = r5.inUnion
            if (r6 == r2) goto L5c
            return r1
        L5b:
            r3 = r0
        L5c:
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.transforms.implementations.XPath2NodeFilter.isNodeIncludeDO(org.w3c.dom.Node, int):int");
    }
}
