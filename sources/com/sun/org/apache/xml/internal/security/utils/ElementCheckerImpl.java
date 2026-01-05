package com.sun.org.apache.xml.internal.security.utils;

import com.sun.org.apache.xml.internal.security.exceptions.XMLSecurityException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/* loaded from: classes2.dex */
public abstract class ElementCheckerImpl implements ElementChecker {

    public static class EmptyChecker extends ElementCheckerImpl {
        @Override // com.sun.org.apache.xml.internal.security.utils.ElementChecker
        public void guaranteeThatElementInCorrectSpace(ElementProxy elementProxy, Element element) throws XMLSecurityException {
        }
    }

    public static class FullChecker extends ElementCheckerImpl {
        @Override // com.sun.org.apache.xml.internal.security.utils.ElementChecker
        public void guaranteeThatElementInCorrectSpace(ElementProxy elementProxy, Element element) throws XMLSecurityException {
            String baseLocalName = elementProxy.getBaseLocalName();
            String baseNamespace = elementProxy.getBaseNamespace();
            String localName = element.getLocalName();
            String namespaceURI = element.getNamespaceURI();
            if (baseNamespace.equals(namespaceURI) && baseLocalName.equals(localName)) {
                return;
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(namespaceURI);
            stringBuffer.append(":");
            stringBuffer.append(localName);
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append(baseNamespace);
            stringBuffer2.append(":");
            stringBuffer2.append(baseLocalName);
            throw new XMLSecurityException("xml.WrongElement", new Object[]{stringBuffer.toString(), stringBuffer2.toString()});
        }
    }

    public static class InternedNsChecker extends ElementCheckerImpl {
        @Override // com.sun.org.apache.xml.internal.security.utils.ElementChecker
        public void guaranteeThatElementInCorrectSpace(ElementProxy elementProxy, Element element) throws XMLSecurityException {
            String baseLocalName = elementProxy.getBaseLocalName();
            String baseNamespace = elementProxy.getBaseNamespace();
            String localName = element.getLocalName();
            String namespaceURI = element.getNamespaceURI();
            if (baseNamespace == namespaceURI && baseLocalName.equals(localName)) {
                return;
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append(namespaceURI);
            stringBuffer.append(":");
            stringBuffer.append(localName);
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append(baseNamespace);
            stringBuffer2.append(":");
            stringBuffer2.append(baseLocalName);
            throw new XMLSecurityException("xml.WrongElement", new Object[]{stringBuffer.toString(), stringBuffer2.toString()});
        }
    }

    @Override // com.sun.org.apache.xml.internal.security.utils.ElementChecker
    public boolean isNamespaceElement(Node node, String str, String str2) {
        return node != null && str2 == node.getNamespaceURI() && node.getLocalName().equals(str);
    }
}
