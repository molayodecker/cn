package com.sun.org.apache.xml.internal.security.encryption;

import java.util.Iterator;

/* loaded from: classes2.dex */
public interface EncryptionProperties {
    void addEncryptionProperty(EncryptionProperty encryptionProperty);

    Iterator getEncryptionProperties();

    String getId();

    void removeEncryptionProperty(EncryptionProperty encryptionProperty);

    void setId(String str);
}
