package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.dtm.DTMManager;
import com.sun.org.apache.xml.internal.security.transforms.implementations.FuncHereContext;
import com.sun.org.apache.xml.internal.utils.PrefixResolver;
import com.sun.org.apache.xml.internal.utils.PrefixResolverDefault;
import com.sun.org.apache.xpath.internal.CachedXPathAPI;
import com.sun.org.apache.xpath.internal.XPath;
import com.sun.org.apache.xpath.internal.XPathContext;
import com.sun.org.apache.xpath.internal.compiler.FunctionTable;
import com.sun.org.apache.xpath.internal.objects.XObject;
import java.util.logging.Logger;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.SourceLocator;
import javax.xml.transform.TransformerException;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.ProcessingInstruction;
import org.w3c.dom.Text;
import org.w3c.dom.traversal.NodeIterator;

/* loaded from: classes2.dex */
public class CachedXPathFuncHereAPI {
    static FunctionTable _funcTable;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$transforms$implementations$FuncHere;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$CachedXPathFuncHereAPI;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$utils$PrefixResolver;
    static /* synthetic */ Class class$com$sun$org$apache$xpath$internal$Expression;
    static /* synthetic */ Class class$com$sun$org$apache$xpath$internal$XPath;
    static /* synthetic */ Class class$com$sun$org$apache$xpath$internal$compiler$FunctionTable;
    static /* synthetic */ Class class$java$lang$Class;
    static /* synthetic */ Class class$java$lang$String;
    static /* synthetic */ Class class$javax$xml$transform$ErrorListener;
    static /* synthetic */ Class class$javax$xml$transform$SourceLocator;
    static Logger log;
    XPathContext _context;
    DTMManager _dtmManager;
    FuncHereContext _funcHereContext;
    XPath xpath;
    String xpathStr;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$CachedXPathFuncHereAPI;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.CachedXPathFuncHereAPI");
            class$com$sun$org$apache$xml$internal$security$utils$CachedXPathFuncHereAPI = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        _funcTable = null;
        fixupFunctionTable();
    }

    private CachedXPathFuncHereAPI() {
        this._funcHereContext = null;
        this._dtmManager = null;
        this._context = null;
        this.xpathStr = null;
        this.xpath = null;
    }

    public CachedXPathFuncHereAPI(CachedXPathAPI cachedXPathAPI) {
        this._funcHereContext = null;
        this._dtmManager = null;
        this._context = null;
        this.xpathStr = null;
        this.xpath = null;
        this._dtmManager = cachedXPathAPI.getXPathContext().getDTMManager();
        this._context = cachedXPathAPI.getXPathContext();
    }

    public CachedXPathFuncHereAPI(XPathContext xPathContext) {
        this._funcHereContext = null;
        this._dtmManager = null;
        this._context = null;
        this.xpathStr = null;
        this.xpath = null;
        this._dtmManager = xPathContext.getDTMManager();
        this._context = xPathContext;
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    private XPath createXPath(String str, PrefixResolver prefixResolver) throws Throwable {
        Class<?>[] clsArr = new Class[6];
        Class<?> clsClass$ = class$java$lang$String;
        if (clsClass$ == null) {
            clsClass$ = class$("java.lang.String");
            class$java$lang$String = clsClass$;
        }
        clsArr[0] = clsClass$;
        Class<?> clsClass$2 = class$javax$xml$transform$SourceLocator;
        if (clsClass$2 == null) {
            clsClass$2 = class$("javax.xml.transform.SourceLocator");
            class$javax$xml$transform$SourceLocator = clsClass$2;
        }
        clsArr[1] = clsClass$2;
        Class<?> clsClass$3 = class$com$sun$org$apache$xml$internal$utils$PrefixResolver;
        if (clsClass$3 == null) {
            clsClass$3 = class$("com.sun.org.apache.xml.internal.utils.PrefixResolver");
            class$com$sun$org$apache$xml$internal$utils$PrefixResolver = clsClass$3;
        }
        clsArr[2] = clsClass$3;
        clsArr[3] = Integer.TYPE;
        Class<?> clsClass$4 = class$javax$xml$transform$ErrorListener;
        if (clsClass$4 == null) {
            clsClass$4 = class$("javax.xml.transform.ErrorListener");
            class$javax$xml$transform$ErrorListener = clsClass$4;
        }
        clsArr[4] = clsClass$4;
        Class<?> clsClass$5 = class$com$sun$org$apache$xpath$internal$compiler$FunctionTable;
        if (clsClass$5 == null) {
            clsClass$5 = class$("com.sun.org.apache.xpath.internal.compiler.FunctionTable");
            class$com$sun$org$apache$xpath$internal$compiler$FunctionTable = clsClass$5;
        }
        clsArr[5] = clsClass$5;
        XPath xPath = null;
        Object[] objArr = {str, null, prefixResolver, new Integer(0), null, _funcTable};
        try {
            Class clsClass$6 = class$com$sun$org$apache$xpath$internal$XPath;
            if (clsClass$6 == null) {
                clsClass$6 = class$("com.sun.org.apache.xpath.internal.XPath");
                class$com$sun$org$apache$xpath$internal$XPath = clsClass$6;
            }
            xPath = (XPath) clsClass$6.getConstructor(clsArr).newInstance(objArr);
        } catch (Throwable th) {
        }
        return xPath == null ? new XPath(str, (SourceLocator) null, prefixResolver, 0, (ErrorListener) null) : xPath;
    }

    /* JADX WARN: Removed duplicated region for block: B:45:0x00d9  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static void fixupFunctionTable() throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 241
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sun.org.apache.xml.internal.security.utils.CachedXPathFuncHereAPI.fixupFunctionTable():void");
    }

    public static String getStrFromNode(Node node) {
        if (node.getNodeType() != 3) {
            if (node.getNodeType() == 2) {
                return ((Attr) node).getNodeValue();
            }
            if (node.getNodeType() == 7) {
                return ((ProcessingInstruction) node).getNodeValue();
            }
            return null;
        }
        StringBuffer stringBuffer = new StringBuffer();
        for (Node firstChild = node.getParentNode().getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeType() == 3) {
                stringBuffer.append(((Text) firstChild).getData());
            }
        }
        return stringBuffer.toString();
    }

    public XObject eval(Node node, Node node2) throws TransformerException {
        return eval(node, node2, getStrFromNode(node2), node);
    }

    public XObject eval(Node node, Node node2, String str, PrefixResolver prefixResolver) throws TransformerException {
        if (str != this.xpathStr) {
            if (str.indexOf("here()") > 0) {
                this._context.reset();
                this._dtmManager = this._context.getDTMManager();
            }
            try {
                this.xpath = createXPath(str, prefixResolver);
                this.xpathStr = str;
            } catch (TransformerException e) {
                Throwable cause = e.getCause();
                if (!(cause instanceof ClassNotFoundException) || cause.getMessage().indexOf("FuncHere") <= 0) {
                    throw e;
                }
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append(I18n.translate("endorsed.jdk1.4.0"));
                stringBuffer.append(e);
                throw new RuntimeException(stringBuffer.toString());
            }
        }
        if (this._funcHereContext == null) {
            this._funcHereContext = new FuncHereContext(node2, this._dtmManager);
        }
        return this.xpath.execute(this._funcHereContext, this._funcHereContext.getDTMHandleFromNode(node), prefixResolver);
    }

    public XObject eval(Node node, Node node2, String str, Node node3) throws TransformerException {
        if (this._funcHereContext == null) {
            this._funcHereContext = new FuncHereContext(node2, this._dtmManager);
        }
        if (node3.getNodeType() == 9) {
            node3 = ((Document) node3).getDocumentElement();
        }
        PrefixResolverDefault prefixResolverDefault = new PrefixResolverDefault(node3);
        if (str != this.xpathStr) {
            if (str.indexOf("here()") > 0) {
                this._context.reset();
                this._dtmManager = this._context.getDTMManager();
            }
            this.xpath = createXPath(str, prefixResolverDefault);
            this.xpathStr = str;
        }
        return this.xpath.execute(this._funcHereContext, this._funcHereContext.getDTMHandleFromNode(node), prefixResolverDefault);
    }

    public FuncHereContext getFuncHereContext() {
        return this._funcHereContext;
    }

    public NodeIterator selectNodeIterator(Node node, Node node2) throws TransformerException {
        return selectNodeIterator(node, node2, node);
    }

    public NodeIterator selectNodeIterator(Node node, Node node2, Node node3) throws TransformerException {
        return eval(node, node2, getStrFromNode(node2), node3).nodeset();
    }

    public NodeList selectNodeList(Node node, Node node2) throws TransformerException {
        return selectNodeList(node, node2, getStrFromNode(node2), node);
    }

    public NodeList selectNodeList(Node node, Node node2, String str, Node node3) throws TransformerException {
        return eval(node, node2, str, node3).nodelist();
    }

    public Node selectSingleNode(Node node, Node node2) throws TransformerException {
        return selectSingleNode(node, node2, node);
    }

    public Node selectSingleNode(Node node, Node node2, Node node3) throws TransformerException {
        return selectNodeIterator(node, node2, node3).nextNode();
    }
}
