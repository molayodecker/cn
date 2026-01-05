package org.jcp.xml.dsig.internal.dom;

import com.sun.org.apache.xml.internal.security.exceptions.Base64DecodingException;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import com.sun.org.apache.xml.internal.security.utils.Constants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.XMLStructure;
import javax.xml.crypto.dom.DOMCryptoContext;
import javax.xml.crypto.dsig.keyinfo.PGPData;
import kotlin.jvm.internal.ByteCompanionObject;
import org.eclipse.paho.client.mqttv3.internal.wire.MqttWireMessage;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes3.dex */
public final class DOMPGPData extends DOMStructure implements PGPData {
    private final List externalElements;
    private final byte[] keyId;
    private final byte[] keyPacket;

    /* JADX INFO: Thrown type has an unknown type hierarchy: javax.xml.crypto.MarshalException */
    public DOMPGPData(Element element) throws MarshalException {
        NodeList childNodes = element.getChildNodes();
        int length = childNodes.getLength();
        ArrayList arrayList = new ArrayList(length);
        byte[] bArrDecode = null;
        byte[] bArrDecode2 = null;
        for (int i = 0; i < length; i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                Element element2 = (Element) nodeItem;
                String localName = element2.getLocalName();
                try {
                    if (localName.equals(Constants._TAG_PGPKEYID)) {
                        bArrDecode = Base64.decode(element2);
                    } else if (localName.equals(Constants._TAG_PGPKEYPACKET)) {
                        bArrDecode2 = Base64.decode(element2);
                    } else {
                        arrayList.add(new javax.xml.crypto.dom.DOMStructure(element2));
                    }
                } catch (Base64DecodingException e) {
                    throw new MarshalException(e);
                }
            }
        }
        this.keyId = bArrDecode;
        this.keyPacket = bArrDecode2;
        this.externalElements = Collections.unmodifiableList(arrayList);
    }

    public DOMPGPData(byte[] bArr, List list) {
        List listUnmodifiableList;
        if (bArr == null) {
            throw new NullPointerException("keyPacket cannot be null");
        }
        if (list == null || list.isEmpty()) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof XMLStructure)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("other[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not a valid PGPData type");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.externalElements = listUnmodifiableList;
        this.keyPacket = (byte[]) bArr.clone();
        checkKeyPacket(bArr);
        this.keyId = null;
    }

    public DOMPGPData(byte[] bArr, byte[] bArr2, List list) {
        List listUnmodifiableList;
        if (bArr == null) {
            throw new NullPointerException("keyId cannot be null");
        }
        if (bArr.length != 8) {
            throw new IllegalArgumentException("keyId must be 8 bytes long");
        }
        if (list == null || list.isEmpty()) {
            listUnmodifiableList = Collections.EMPTY_LIST;
        } else {
            ArrayList arrayList = new ArrayList(list);
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                if (!(arrayList.get(i) instanceof XMLStructure)) {
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append("other[");
                    stringBuffer.append(i);
                    stringBuffer.append("] is not a valid PGPData type");
                    throw new ClassCastException(stringBuffer.toString());
                }
            }
            listUnmodifiableList = Collections.unmodifiableList(arrayList);
        }
        this.externalElements = listUnmodifiableList;
        this.keyId = (byte[]) bArr.clone();
        this.keyPacket = bArr2 == null ? null : (byte[]) bArr2.clone();
        if (bArr2 != null) {
            checkKeyPacket(bArr2);
        }
    }

    private void checkKeyPacket(byte[] bArr) {
        if (bArr.length < 3) {
            throw new IllegalArgumentException("keypacket must be at least 3 bytes long");
        }
        byte b = bArr[0];
        if ((b & ByteCompanionObject.MIN_VALUE) != 128) {
            throw new IllegalArgumentException("keypacket tag is invalid: bit 7 is not set");
        }
        if ((b & 64) != 64) {
            throw new IllegalArgumentException("old keypacket tag format is unsupported");
        }
        if ((b & 6) != 6 && (b & MqttWireMessage.MESSAGE_TYPE_DISCONNECT) != 14 && (b & 5) != 5 && (b & 7) != 7) {
            throw new IllegalArgumentException("keypacket tag is invalid: must be 6, 14, 5, or 7");
        }
    }

    public List getExternalElements() {
        return this.externalElements;
    }

    public byte[] getKeyId() {
        byte[] bArr = this.keyId;
        if (bArr == null) {
            return null;
        }
        return (byte[]) bArr.clone();
    }

    public byte[] getKeyPacket() {
        byte[] bArr = this.keyPacket;
        if (bArr == null) {
            return null;
        }
        return (byte[]) bArr.clone();
    }

    @Override // org.jcp.xml.dsig.internal.dom.DOMStructure
    public void marshal(Node node, String str, DOMCryptoContext dOMCryptoContext) throws MarshalException, DOMException {
        Document ownerDocument = DOMUtils.getOwnerDocument(node);
        Element elementCreateElement = DOMUtils.createElement(ownerDocument, Constants._TAG_PGPDATA, "http://www.w3.org/2000/09/xmldsig#", str);
        if (this.keyId != null) {
            Element elementCreateElement2 = DOMUtils.createElement(ownerDocument, Constants._TAG_PGPKEYID, "http://www.w3.org/2000/09/xmldsig#", str);
            elementCreateElement2.appendChild(ownerDocument.createTextNode(Base64.encode(this.keyId)));
            elementCreateElement.appendChild(elementCreateElement2);
        }
        if (this.keyPacket != null) {
            Element elementCreateElement3 = DOMUtils.createElement(ownerDocument, Constants._TAG_PGPKEYPACKET, "http://www.w3.org/2000/09/xmldsig#", str);
            elementCreateElement3.appendChild(ownerDocument.createTextNode(Base64.encode(this.keyPacket)));
            elementCreateElement.appendChild(elementCreateElement3);
        }
        int size = this.externalElements.size();
        for (int i = 0; i < size; i++) {
            DOMUtils.appendChild(elementCreateElement, ((javax.xml.crypto.dom.DOMStructure) this.externalElements.get(i)).getNode());
        }
        node.appendChild(elementCreateElement);
    }
}
