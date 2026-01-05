package com.sun.org.apache.xml.internal.security.encryption;

import java.util.Iterator;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public interface EncryptionMethod {
    void addEncryptionMethodInformation(Element element);

    String getAlgorithm();

    Iterator getEncryptionMethodInformation();

    int getKeySize();

    byte[] getOAEPparams();

    void removeEncryptionMethodInformation(Element element);

    void setKeySize(int i);

    void setOAEPparams(byte[] bArr);
}
