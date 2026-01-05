package com.sun.org.apache.xml.internal.security.c14n.implementations;

import com.facebook.stetho.dumpapp.Framer;
import com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException;
import com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi;
import com.sun.org.apache.xml.internal.security.c14n.helper.AttrCompare;
import com.sun.org.apache.xml.internal.security.signature.NodeFilter;
import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import com.sun.org.apache.xml.internal.security.utils.UnsyncByteArrayOutputStream;
import com.sun.org.apache.xml.internal.security.utils.XMLUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import okio.Utf8;
import org.w3c.dom.Attr;
import org.w3c.dom.Comment;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.ProcessingInstruction;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public abstract class CanonicalizerBase extends CanonicalizerSpi {
    static final int NODE_AFTER_DOCUMENT_ELEMENT = 1;
    static final int NODE_BEFORE_DOCUMENT_ELEMENT = -1;
    static final int NODE_NOT_BEFORE_OR_AFTER_DOCUMENT_ELEMENT = 0;
    static final String XML = "xml";
    static final String XMLNS = "xmlns";
    protected static final Attr nullNode;
    boolean _includeComments;
    List nodeFilter;
    private static final byte[] _END_PI = {Utf8.REPLACEMENT_BYTE, 62};
    private static final byte[] _BEGIN_PI = {60, Utf8.REPLACEMENT_BYTE};
    private static final byte[] _END_COMM = {Framer.STDIN_FRAME_PREFIX, Framer.STDIN_FRAME_PREFIX, 62};
    private static final byte[] _BEGIN_COMM = {60, Framer.ENTER_FRAME_PREFIX, Framer.STDIN_FRAME_PREFIX, Framer.STDIN_FRAME_PREFIX};
    private static final byte[] __XA_ = {38, 35, Framer.EXIT_FRAME_PREFIX, 65, 59};
    private static final byte[] __X9_ = {38, 35, Framer.EXIT_FRAME_PREFIX, 57, 59};
    private static final byte[] _QUOT_ = {38, 113, 117, 111, 116, 59};
    private static final byte[] __XD_ = {38, 35, Framer.EXIT_FRAME_PREFIX, 68, 59};
    private static final byte[] _GT_ = {38, 103, 116, 59};
    private static final byte[] _LT_ = {38, 108, 116, 59};
    private static final byte[] _END_TAG = {60, 47};
    private static final byte[] _AMP_ = {38, 97, 109, 112, 59};
    static final AttrCompare COMPARE = new AttrCompare();
    static final byte[] equalsStr = {61, 34};
    Set _xpathNodeSet = null;
    Node _excludeNode = null;
    OutputStream _writer = new UnsyncByteArrayOutputStream();

    static {
        try {
            Attr attrCreateAttributeNS = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument().createAttributeNS(Constants.NamespaceSpecNS, XMLNS);
            nullNode = attrCreateAttributeNS;
            attrCreateAttributeNS.setValue("");
        } catch (Exception e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Unable to create nullNode");
            stringBuffer.append(e);
            throw new RuntimeException(stringBuffer.toString());
        }
    }

    public CanonicalizerBase(boolean z) {
        this._includeComments = z;
    }

    private byte[] engineCanonicalizeXPathNodeSetInternal(Node node) throws CanonicalizationException, IOException {
        try {
            canonicalizeXPathNodeSet(node, node);
            this._writer.close();
            OutputStream outputStream = this._writer;
            if (outputStream instanceof ByteArrayOutputStream) {
                byte[] byteArray = ((ByteArrayOutputStream) outputStream).toByteArray();
                if (this.reset) {
                    ((ByteArrayOutputStream) this._writer).reset();
                }
                return byteArray;
            }
            if (!(outputStream instanceof UnsyncByteArrayOutputStream)) {
                return null;
            }
            byte[] byteArray2 = ((UnsyncByteArrayOutputStream) outputStream).toByteArray();
            if (this.reset) {
                ((UnsyncByteArrayOutputStream) this._writer).reset();
            }
            return byteArray2;
        } catch (UnsupportedEncodingException e) {
            throw new CanonicalizationException("empty", e);
        } catch (IOException e2) {
            throw new CanonicalizationException("empty", e2);
        }
    }

    static final void outputAttrToWriter(String str, String str2, OutputStream outputStream, Map map) throws IOException {
        byte[] bArr;
        outputStream.write(32);
        UtfHelpper.writeByte(str, outputStream, map);
        outputStream.write(equalsStr);
        int length = str2.length();
        int i = 0;
        while (i < length) {
            int i2 = i + 1;
            char cCharAt = str2.charAt(i);
            switch (cCharAt) {
                case '\t':
                    bArr = __X9_;
                    break;
                case '\n':
                    bArr = __XA_;
                    break;
                case '\r':
                    bArr = __XD_;
                    break;
                case '\"':
                    bArr = _QUOT_;
                    break;
                case '&':
                    bArr = _AMP_;
                    break;
                case '<':
                    bArr = _LT_;
                    break;
                default:
                    if (cCharAt < 128) {
                        outputStream.write(cCharAt);
                    } else {
                        UtfHelpper.writeCharToUtf8(cCharAt, outputStream);
                        continue;
                    }
                    i = i2;
            }
            outputStream.write(bArr);
            i = i2;
        }
        outputStream.write(34);
    }

    static final void outputCommentToWriter(Comment comment, OutputStream outputStream, int i) throws IOException {
        if (i == 1) {
            outputStream.write(10);
        }
        outputStream.write(_BEGIN_COMM);
        String data = comment.getData();
        int length = data.length();
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = data.charAt(i2);
            if (cCharAt == '\r') {
                outputStream.write(__XD_);
            } else if (cCharAt < 128) {
                outputStream.write(cCharAt);
            } else {
                UtfHelpper.writeCharToUtf8(cCharAt, outputStream);
            }
        }
        outputStream.write(_END_COMM);
        if (i == -1) {
            outputStream.write(10);
        }
    }

    static final void outputPItoWriter(ProcessingInstruction processingInstruction, OutputStream outputStream, int i) throws IOException {
        if (i == 1) {
            outputStream.write(10);
        }
        outputStream.write(_BEGIN_PI);
        String target = processingInstruction.getTarget();
        int length = target.length();
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = target.charAt(i2);
            if (cCharAt == '\r') {
                outputStream.write(__XD_);
            } else if (cCharAt < 128) {
                outputStream.write(cCharAt);
            } else {
                UtfHelpper.writeCharToUtf8(cCharAt, outputStream);
            }
        }
        String data = processingInstruction.getData();
        int length2 = data.length();
        if (length2 > 0) {
            outputStream.write(32);
            for (int i3 = 0; i3 < length2; i3++) {
                char cCharAt2 = data.charAt(i3);
                if (cCharAt2 == '\r') {
                    outputStream.write(__XD_);
                } else {
                    UtfHelpper.writeCharToUtf8(cCharAt2, outputStream);
                }
            }
        }
        outputStream.write(_END_PI);
        if (i == -1) {
            outputStream.write(10);
        }
    }

    static final void outputTextToWriter(String str, OutputStream outputStream) throws IOException {
        byte[] bArr;
        int length = str.length();
        for (int i = 0; i < length; i++) {
            char cCharAt = str.charAt(i);
            switch (cCharAt) {
                case '\r':
                    bArr = __XD_;
                    break;
                case '&':
                    bArr = _AMP_;
                    break;
                case '<':
                    bArr = _LT_;
                    break;
                case '>':
                    bArr = _GT_;
                    break;
                default:
                    if (cCharAt < 128) {
                        outputStream.write(cCharAt);
                    } else {
                        UtfHelpper.writeCharToUtf8(cCharAt, outputStream);
                        continue;
                    }
            }
            outputStream.write(bArr);
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Not found exit edge by exit block: B:32:0x00a9
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.checkLoopExits(LoopRegionMaker.java:225)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeLoopRegion(LoopRegionMaker.java:195)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:62)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:89)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.processFallThroughCases(SwitchRegionMaker.java:105)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.process(SwitchRegionMaker.java:64)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:112)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeEndlessLoop(LoopRegionMaker.java:281)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:64)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:89)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:101)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeMthRegion(RegionMaker.java:48)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:25)
        */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    final void canonicalizeSubTree(org.w3c.dom.Node r17, com.sun.org.apache.xml.internal.security.c14n.implementations.NameSpaceSymbTable r18, org.w3c.dom.Node r19, int r20) throws com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException, java.io.IOException {
        /*
            r16 = this;
            r0 = r16
            int r1 = r16.isVisibleInt(r17)
            r2 = -1
            if (r1 != r2) goto La
            return
        La:
            java.io.OutputStream r1 = r0._writer
            org.w3c.dom.Node r2 = r0._excludeNode
            boolean r3 = r0._includeComments
            java.util.HashMap r4 = new java.util.HashMap
            r4.<init>()
            r5 = 0
            r6 = r17
            r7 = r20
            r8 = r5
            r9 = r8
        L1c:
            short r10 = r6.getNodeType()
            r11 = 62
            switch(r10) {
                case 1: goto L4f;
                case 2: goto L47;
                case 3: goto L3f;
                case 4: goto L3f;
                case 5: goto L25;
                case 6: goto L47;
                case 7: goto L39;
                case 8: goto L31;
                case 9: goto L26;
                case 10: goto L25;
                case 11: goto L26;
                case 12: goto L47;
                default: goto L25;
            }
        L25:
            goto L52
        L26:
            r18.outputNodePush()
            org.w3c.dom.Node r6 = r6.getFirstChild()
            r12 = r18
            goto La9
        L31:
            if (r3 == 0) goto L52
            org.w3c.dom.Comment r6 = (org.w3c.dom.Comment) r6
            outputCommentToWriter(r6, r1, r7)
            goto L52
        L39:
            org.w3c.dom.ProcessingInstruction r6 = (org.w3c.dom.ProcessingInstruction) r6
            outputPItoWriter(r6, r1, r7)
            goto L52
        L3f:
            java.lang.String r6 = r6.getNodeValue()
            outputTextToWriter(r6, r1)
            goto L52
        L47:
            com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException r1 = new com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException
            java.lang.String r2 = "empty"
            r1.<init>(r2)
            throw r1
        L4f:
            r7 = 0
            if (r6 != r2) goto L55
        L52:
            r12 = r18
            goto La8
        L55:
            r9 = r6
            org.w3c.dom.Element r9 = (org.w3c.dom.Element) r9
            r18.outputNodePush()
            r10 = 60
            r1.write(r10)
            java.lang.String r10 = r9.getTagName()
            com.sun.org.apache.xml.internal.security.c14n.implementations.UtfHelpper.writeByte(r10, r1, r4)
            r12 = r18
            java.util.Iterator r13 = r0.handleAttributesSubtree(r9, r12)
            if (r13 == 0) goto L87
        L6f:
            boolean r14 = r13.hasNext()
            if (r14 == 0) goto L87
            java.lang.Object r14 = r13.next()
            org.w3c.dom.Attr r14 = (org.w3c.dom.Attr) r14
            java.lang.String r15 = r14.getNodeName()
            java.lang.String r14 = r14.getNodeValue()
            outputAttrToWriter(r15, r14, r1, r4)
            goto L6f
        L87:
            r1.write(r11)
            org.w3c.dom.Node r13 = r6.getFirstChild()
            if (r13 != 0) goto La5
            byte[] r9 = com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase._END_TAG
            r1.write(r9)
            com.sun.org.apache.xml.internal.security.c14n.implementations.UtfHelpper.writeStringToUtf8(r10, r1)
            r1.write(r11)
            r18.outputNodePop()
            if (r8 == 0) goto La6
            org.w3c.dom.Node r6 = r6.getNextSibling()
            goto La9
        La5:
            r8 = r9
        La6:
            r6 = r13
            goto La9
        La8:
            r6 = r9
        La9:
            if (r6 != 0) goto Ld6
            if (r8 == 0) goto Ld6
            byte[] r6 = com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase._END_TAG
            r1.write(r6)
            r6 = r8
            org.w3c.dom.Element r6 = (org.w3c.dom.Element) r6
            java.lang.String r6 = r6.getTagName()
            com.sun.org.apache.xml.internal.security.c14n.implementations.UtfHelpper.writeByte(r6, r1, r4)
            r1.write(r11)
            r18.outputNodePop()
            r9 = r19
            if (r8 != r9) goto Lc7
            return
        Lc7:
            org.w3c.dom.Node r6 = r8.getNextSibling()
            org.w3c.dom.Node r8 = r8.getParentNode()
            boolean r10 = r8 instanceof org.w3c.dom.Element
            if (r10 != 0) goto La9
            r7 = 1
            r8 = r5
            goto La9
        Ld6:
            r9 = r19
            if (r6 != 0) goto Ldb
            return
        Ldb:
            org.w3c.dom.Node r10 = r6.getNextSibling()
            r9 = r10
            goto L1c
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase.canonicalizeSubTree(org.w3c.dom.Node, com.sun.org.apache.xml.internal.security.c14n.implementations.NameSpaceSymbTable, org.w3c.dom.Node, int):void");
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Not found exit edge by exit block: B:60:0x0109
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.checkLoopExits(LoopRegionMaker.java:225)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeLoopRegion(LoopRegionMaker.java:195)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:62)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:89)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.processFallThroughCases(SwitchRegionMaker.java:105)
        	at jadx.core.dex.visitors.regions.maker.SwitchRegionMaker.process(SwitchRegionMaker.java:64)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:112)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeEndlessLoop(LoopRegionMaker.java:281)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:64)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:89)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:101)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:106)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:66)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeMthRegion(RegionMaker.java:48)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:25)
        */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00a0  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    final void canonicalizeXPathNodeSet(org.w3c.dom.Node r17, org.w3c.dom.Node r18) throws com.sun.org.apache.xml.internal.security.c14n.CanonicalizationException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 360
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.c14n.implementations.CanonicalizerBase.canonicalizeXPathNodeSet(org.w3c.dom.Node, org.w3c.dom.Node):void");
    }

    abstract void circumventBugIfNeeded(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException, ParserConfigurationException, SAXException, IOException;

    public byte[] engineCanonicalize(XMLSignatureInput xMLSignatureInput) throws CanonicalizationException {
        try {
            if (xMLSignatureInput.isExcludeComments()) {
                this._includeComments = false;
            }
            if (xMLSignatureInput.isOctetStream()) {
                return engineCanonicalize(xMLSignatureInput.getBytes());
            }
            if (xMLSignatureInput.isElement()) {
                return engineCanonicalizeSubTree(xMLSignatureInput.getSubNode(), xMLSignatureInput.getExcludeNode());
            }
            if (!xMLSignatureInput.isNodeSet()) {
                return null;
            }
            this.nodeFilter = xMLSignatureInput.getNodeFilters();
            circumventBugIfNeeded(xMLSignatureInput);
            return xMLSignatureInput.getSubNode() != null ? engineCanonicalizeXPathNodeSetInternal(xMLSignatureInput.getSubNode()) : engineCanonicalizeXPathNodeSet(xMLSignatureInput.getNodeSet());
        } catch (CanonicalizationException e) {
            throw new CanonicalizationException("empty", e);
        } catch (IOException e2) {
            throw new CanonicalizationException("empty", e2);
        } catch (ParserConfigurationException e3) {
            throw new CanonicalizationException("empty", e3);
        } catch (SAXException e4) {
            throw new CanonicalizationException("empty", e4);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeSubTree(Node node) throws CanonicalizationException {
        return engineCanonicalizeSubTree(node, (Node) null);
    }

    byte[] engineCanonicalizeSubTree(Node node, Node node2) throws CanonicalizationException, IOException {
        this._excludeNode = node2;
        try {
            NameSpaceSymbTable nameSpaceSymbTable = new NameSpaceSymbTable();
            int i = -1;
            if (node instanceof Element) {
                getParentNameSpaces((Element) node, nameSpaceSymbTable);
                i = 0;
            }
            canonicalizeSubTree(node, nameSpaceSymbTable, node, i);
            this._writer.close();
            OutputStream outputStream = this._writer;
            if (outputStream instanceof ByteArrayOutputStream) {
                byte[] byteArray = ((ByteArrayOutputStream) outputStream).toByteArray();
                if (this.reset) {
                    ((ByteArrayOutputStream) this._writer).reset();
                }
                return byteArray;
            }
            if (!(outputStream instanceof UnsyncByteArrayOutputStream)) {
                return null;
            }
            byte[] byteArray2 = ((UnsyncByteArrayOutputStream) outputStream).toByteArray();
            if (this.reset) {
                ((UnsyncByteArrayOutputStream) this._writer).reset();
            }
            return byteArray2;
        } catch (UnsupportedEncodingException e) {
            throw new CanonicalizationException("empty", e);
        } catch (IOException e2) {
            throw new CanonicalizationException("empty", e2);
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public byte[] engineCanonicalizeXPathNodeSet(Set set) throws CanonicalizationException {
        this._xpathNodeSet = set;
        return engineCanonicalizeXPathNodeSetInternal(XMLUtils.getOwnerDocument(set));
    }

    final void getParentNameSpaces(Element element, NameSpaceSymbTable nameSpaceSymbTable) {
        ArrayList arrayList = new ArrayList(10);
        Node parentNode = element.getParentNode();
        if (parentNode instanceof Element) {
            do {
                Element element2 = (Element) parentNode;
                if (element2 == null) {
                    break;
                }
                arrayList.add(element2);
                parentNode = element2.getParentNode();
            } while (parentNode instanceof Element);
            ListIterator listIterator = arrayList.listIterator(arrayList.size());
            while (listIterator.hasPrevious()) {
                handleParent((Element) listIterator.previous(), nameSpaceSymbTable);
            }
            Attr mappingWithoutRendered = nameSpaceSymbTable.getMappingWithoutRendered(XMLNS);
            if (mappingWithoutRendered == null || !"".equals(mappingWithoutRendered.getValue())) {
                return;
            }
            nameSpaceSymbTable.addMappingAndRender(XMLNS, "", nullNode);
        }
    }

    abstract Iterator handleAttributes(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException;

    abstract Iterator handleAttributesSubtree(Element element, NameSpaceSymbTable nameSpaceSymbTable) throws CanonicalizationException;

    void handleParent(Element element, NameSpaceSymbTable nameSpaceSymbTable) {
        if (element.hasAttributes()) {
            NamedNodeMap attributes = element.getAttributes();
            int length = attributes.getLength();
            for (int i = 0; i < length; i++) {
                Attr attr = (Attr) attributes.item(i);
                if (Constants.NamespaceSpecNS == attr.getNamespaceURI()) {
                    String localName = attr.getLocalName();
                    String nodeValue = attr.getNodeValue();
                    if (!XML.equals(localName) || !Constants.XML_LANG_SPACE_SpecNS.equals(nodeValue)) {
                        nameSpaceSymbTable.addMapping(localName, nodeValue, attr);
                    }
                }
            }
        }
    }

    boolean isVisible(Node node) {
        List list = this.nodeFilter;
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                if (((NodeFilter) it.next()).isNodeInclude(node) != 1) {
                    return false;
                }
            }
        }
        Set set = this._xpathNodeSet;
        return set == null || set.contains(node);
    }

    int isVisibleDO(Node node, int i) {
        List list = this.nodeFilter;
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                int iIsNodeIncludeDO = ((NodeFilter) it.next()).isNodeIncludeDO(node, i);
                if (iIsNodeIncludeDO != 1) {
                    return iIsNodeIncludeDO;
                }
            }
        }
        Set set = this._xpathNodeSet;
        return (set == null || set.contains(node)) ? 1 : 0;
    }

    int isVisibleInt(Node node) {
        List list = this.nodeFilter;
        if (list != null) {
            Iterator it = list.iterator();
            while (it.hasNext()) {
                int iIsNodeInclude = ((NodeFilter) it.next()).isNodeInclude(node);
                if (iIsNodeInclude != 1) {
                    return iIsNodeInclude;
                }
            }
        }
        Set set = this._xpathNodeSet;
        return (set == null || set.contains(node)) ? 1 : 0;
    }

    @Override // com.sun.org.apache.xml.internal.security.c14n.CanonicalizerSpi
    public void setWriter(OutputStream outputStream) {
        this._writer = outputStream;
    }
}
