package org.eclipse.paho.client.mqttv3.internal.security;

import android_serialport_api.VD606.VD606SerialPortUtil;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import kotlin.jvm.internal.ByteCompanionObject;
import org.eclipse.paho.client.mqttv3.MqttSecurityException;
import org.eclipse.paho.client.mqttv3.logging.Logger;

/* loaded from: classes3.dex */
public class SSLSocketFactoryFactory {
    private static final String CLASS_NAME = "org.eclipse.paho.client.mqttv3.internal.security.SSLSocketFactoryFactory";
    public static final String DEFAULT_PROTOCOL = "TLS";
    public static final String SYSKEYMGRALGO = "ssl.KeyManagerFactory.algorithm";
    public static final String SYSKEYSTORE = "javax.net.ssl.keyStore";
    public static final String SYSKEYSTOREPWD = "javax.net.ssl.keyStorePassword";
    public static final String SYSKEYSTORETYPE = "javax.net.ssl.keyStoreType";
    public static final String SYSTRUSTMGRALGO = "ssl.TrustManagerFactory.algorithm";
    public static final String SYSTRUSTSTORE = "javax.net.ssl.trustStore";
    public static final String SYSTRUSTSTOREPWD = "javax.net.ssl.trustStorePassword";
    public static final String SYSTRUSTSTORETYPE = "javax.net.ssl.trustStoreType";
    private static final String xorTag = "{xor}";
    private Hashtable configs;
    private Properties defaultProperties;
    private Logger logger;
    public static final String SSLPROTOCOL = "com.ibm.ssl.protocol";
    public static final String JSSEPROVIDER = "com.ibm.ssl.contextProvider";
    public static final String KEYSTORE = "com.ibm.ssl.keyStore";
    public static final String KEYSTOREPWD = "com.ibm.ssl.keyStorePassword";
    public static final String KEYSTORETYPE = "com.ibm.ssl.keyStoreType";
    public static final String KEYSTOREPROVIDER = "com.ibm.ssl.keyStoreProvider";
    public static final String KEYSTOREMGR = "com.ibm.ssl.keyManager";
    public static final String TRUSTSTORE = "com.ibm.ssl.trustStore";
    public static final String TRUSTSTOREPWD = "com.ibm.ssl.trustStorePassword";
    public static final String TRUSTSTORETYPE = "com.ibm.ssl.trustStoreType";
    public static final String TRUSTSTOREPROVIDER = "com.ibm.ssl.trustStoreProvider";
    public static final String TRUSTSTOREMGR = "com.ibm.ssl.trustManager";
    public static final String CIPHERSUITES = "com.ibm.ssl.enabledCipherSuites";
    public static final String CLIENTAUTH = "com.ibm.ssl.clientAuthentication";
    private static final String[] propertyKeys = {SSLPROTOCOL, JSSEPROVIDER, KEYSTORE, KEYSTOREPWD, KEYSTORETYPE, KEYSTOREPROVIDER, KEYSTOREMGR, TRUSTSTORE, TRUSTSTOREPWD, TRUSTSTORETYPE, TRUSTSTOREPROVIDER, TRUSTSTOREMGR, CIPHERSUITES, CLIENTAUTH};
    private static final byte[] key = {-99, VD606SerialPortUtil.RESP_SCAN_ALL_LOCK_STATUS, -39, ByteCompanionObject.MIN_VALUE, 5, -72, -119, -100};

    public static boolean isSupportedOnJVM() throws LinkageError, ClassNotFoundException {
        try {
            Class.forName("javax.net.ssl.SSLServerSocketFactory");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public SSLSocketFactoryFactory() {
        this.logger = null;
        this.configs = new Hashtable();
    }

    public SSLSocketFactoryFactory(Logger logger) {
        this();
        this.logger = logger;
    }

    private boolean keyValid(String key2) {
        String[] strArr;
        int i = 0;
        while (true) {
            strArr = propertyKeys;
            if (i >= strArr.length || strArr[i].equals(key2)) {
                break;
            }
            i++;
        }
        return i < strArr.length;
    }

    private void checkPropertyKeys(Properties properties) throws IllegalArgumentException {
        Set<String> keys = properties.keySet();
        for (String k : keys) {
            if (!keyValid(k)) {
                StringBuffer stringBuffer = new StringBuffer(String.valueOf(k));
                stringBuffer.append(" is not a valid IBM SSL property key.");
                throw new IllegalArgumentException(stringBuffer.toString());
            }
        }
    }

    public static char[] toChar(byte[] b) {
        if (b == null) {
            return null;
        }
        char[] c = new char[b.length / 2];
        int i = 0;
        int j = 0;
        while (i < b.length) {
            int i2 = i + 1;
            c[j] = (char) ((b[i] & 255) + ((b[i2] & 255) << 8));
            j++;
            i = i2 + 1;
        }
        return c;
    }

    public static byte[] toByte(char[] c) {
        if (c == null) {
            return null;
        }
        byte[] b = new byte[c.length * 2];
        int i = 0;
        for (int j = 0; j < c.length; j++) {
            int i2 = i + 1;
            b[i] = (byte) (c[j] & 255);
            i = i2 + 1;
            b[i2] = (byte) ((c[j] >> '\b') & 255);
        }
        return b;
    }

    public static String obfuscate(char[] password) {
        if (password == null) {
            return null;
        }
        byte[] bytes = toByte(password);
        for (int i = 0; i < bytes.length; i++) {
            byte b = bytes[i];
            byte[] bArr = key;
            bytes[i] = (byte) ((b ^ bArr[i % bArr.length]) & 255);
        }
        StringBuffer stringBuffer = new StringBuffer(xorTag);
        stringBuffer.append(new String(SimpleBase64Encoder.encode(bytes)));
        String encryptedValue = stringBuffer.toString();
        return encryptedValue;
    }

    public static char[] deObfuscate(String ePassword) {
        if (ePassword == null) {
            return null;
        }
        try {
            byte[] bytes = SimpleBase64Encoder.decode(ePassword.substring(xorTag.length()));
            for (int i = 0; i < bytes.length; i++) {
                byte b = bytes[i];
                byte[] bArr = key;
                bytes[i] = (byte) ((b ^ bArr[i % bArr.length]) & 255);
            }
            return toChar(bytes);
        } catch (Exception e) {
            return null;
        }
    }

    public static String packCipherSuites(String[] ciphers) {
        if (ciphers == null) {
            return null;
        }
        StringBuffer buf = new StringBuffer();
        for (int i = 0; i < ciphers.length; i++) {
            buf.append(ciphers[i]);
            if (i < ciphers.length - 1) {
                buf.append(',');
            }
        }
        String cipherSet = buf.toString();
        return cipherSet;
    }

    public static String[] unpackCipherSuites(String ciphers) {
        if (ciphers == null) {
            return null;
        }
        Vector c = new Vector();
        int i = ciphers.indexOf(44);
        int j = 0;
        while (i > -1) {
            c.add(ciphers.substring(j, i));
            j = i + 1;
            i = ciphers.indexOf(44, j);
        }
        c.add(ciphers.substring(j));
        String[] s = new String[c.size()];
        c.toArray(s);
        return s;
    }

    private void convertPassword(Properties p) {
        String pw = p.getProperty(KEYSTOREPWD);
        if (pw != null && !pw.startsWith(xorTag)) {
            String epw = obfuscate(pw.toCharArray());
            p.put(KEYSTOREPWD, epw);
        }
        String pw2 = p.getProperty(TRUSTSTOREPWD);
        if (pw2 != null && !pw2.startsWith(xorTag)) {
            String epw2 = obfuscate(pw2.toCharArray());
            p.put(TRUSTSTOREPWD, epw2);
        }
    }

    public void initialize(Properties props, String configID) throws IllegalArgumentException {
        checkPropertyKeys(props);
        Properties p = new Properties();
        p.putAll(props);
        convertPassword(p);
        if (configID != null) {
            this.configs.put(configID, p);
        } else {
            this.defaultProperties = p;
        }
    }

    public void merge(Properties props, String configID) throws IllegalArgumentException {
        checkPropertyKeys(props);
        Properties p = this.defaultProperties;
        if (configID != null) {
            p = (Properties) this.configs.get(configID);
        }
        if (p == null) {
            p = new Properties();
        }
        convertPassword(props);
        p.putAll(props);
        if (configID != null) {
            this.configs.put(configID, p);
        } else {
            this.defaultProperties = p;
        }
    }

    public boolean remove(String configID) {
        if (configID != null) {
            boolean res = this.configs.remove(configID) != null;
            return res;
        }
        if (this.defaultProperties == null) {
            return false;
        }
        this.defaultProperties = null;
        return true;
    }

    public Properties getConfiguration(String configID) {
        return (Properties) (configID == null ? this.defaultProperties : this.configs.get(configID));
    }

    private String getProperty(String configID, String ibmKey, String sysProperty) {
        String res = getPropertyFromConfig(configID, ibmKey);
        if (res == null && sysProperty != null) {
            return System.getProperty(sysProperty);
        }
        return res;
    }

    private String getPropertyFromConfig(String configID, String ibmKey) {
        String res = null;
        Properties p = null;
        if (configID != null) {
            p = (Properties) this.configs.get(configID);
        }
        if (p != null && (res = p.getProperty(ibmKey)) != null) {
            return res;
        }
        Properties p2 = this.defaultProperties;
        if (p2 != null && (res = p2.getProperty(ibmKey)) != null) {
            return res;
        }
        return res;
    }

    public String getSSLProtocol(String configID) {
        return getProperty(configID, SSLPROTOCOL, null);
    }

    public String getJSSEProvider(String configID) {
        return getProperty(configID, JSSEPROVIDER, null);
    }

    public String getKeyStore(String configID) {
        String res = getPropertyFromConfig(configID, KEYSTORE);
        if (res != null) {
            return res;
        }
        return System.getProperty(SYSKEYSTORE);
    }

    public char[] getKeyStorePassword(String configID) {
        String pw = getProperty(configID, KEYSTOREPWD, SYSKEYSTOREPWD);
        if (pw == null) {
            return null;
        }
        if (pw.startsWith(xorTag)) {
            char[] r = deObfuscate(pw);
            return r;
        }
        char[] r2 = pw.toCharArray();
        return r2;
    }

    public String getKeyStoreType(String configID) {
        return getProperty(configID, KEYSTORETYPE, SYSKEYSTORETYPE);
    }

    public String getKeyStoreProvider(String configID) {
        return getProperty(configID, KEYSTOREPROVIDER, null);
    }

    public String getKeyManager(String configID) {
        return getProperty(configID, KEYSTOREMGR, SYSKEYMGRALGO);
    }

    public String getTrustStore(String configID) {
        return getProperty(configID, TRUSTSTORE, SYSTRUSTSTORE);
    }

    public char[] getTrustStorePassword(String configID) {
        String pw = getProperty(configID, TRUSTSTOREPWD, SYSTRUSTSTOREPWD);
        if (pw == null) {
            return null;
        }
        if (pw.startsWith(xorTag)) {
            char[] r = deObfuscate(pw);
            return r;
        }
        char[] r2 = pw.toCharArray();
        return r2;
    }

    public String getTrustStoreType(String configID) {
        return getProperty(configID, TRUSTSTORETYPE, null);
    }

    public String getTrustStoreProvider(String configID) {
        return getProperty(configID, TRUSTSTOREPROVIDER, null);
    }

    public String getTrustManager(String configID) {
        return getProperty(configID, TRUSTSTOREMGR, SYSTRUSTMGRALGO);
    }

    public String[] getEnabledCipherSuites(String configID) {
        String ciphers = getProperty(configID, CIPHERSUITES, null);
        String[] res = unpackCipherSuites(ciphers);
        return res;
    }

    public boolean getClientAuthentication(String configID) {
        String auth = getProperty(configID, CLIENTAUTH, null);
        if (auth == null) {
            return false;
        }
        boolean res = Boolean.valueOf(auth).booleanValue();
        return res;
    }

    /* JADX WARN: Unreachable blocks removed: 2, instructions: 4 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 5 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 7 */
    private SSLContext getSSLContext(String configID) throws NoSuchAlgorithmException, UnrecoverableKeyException, IOException, KeyStoreException, CertificateException, KeyManagementException, NoSuchProviderException, MqttSecurityException {
        SSLContext ctx;
        NoSuchProviderException e;
        NoSuchAlgorithmException e2;
        KeyManagementException e3;
        String str;
        KeyManager[] keyMgr;
        KeyStore trustStore;
        TrustManager[] trustMgr;
        TrustManager[] trustMgr2;
        CertificateException e4;
        KeyStoreException e5;
        IOException e6;
        FileNotFoundException e7;
        TrustManagerFactory trustMgrFact;
        CertificateException e8;
        UnrecoverableKeyException e9;
        KeyStoreException e10;
        IOException e11;
        FileNotFoundException e12;
        KeyManagerFactory keyMgrFact;
        String protocol = getSSLProtocol(configID);
        if (protocol == null) {
            protocol = "TLS";
        }
        Logger logger = this.logger;
        if (logger != null) {
            Object[] objArr = new Object[2];
            objArr[0] = configID != null ? configID : "null (broker defaults)";
            objArr[1] = protocol;
            logger.fine(CLASS_NAME, "getSSLContext", "12000", objArr);
        }
        String provider = getJSSEProvider(configID);
        if (provider == null) {
            try {
                ctx = SSLContext.getInstance(protocol);
            } catch (KeyManagementException e13) {
                e3 = e13;
                throw new MqttSecurityException(e3);
            } catch (NoSuchAlgorithmException e14) {
                e2 = e14;
                throw new MqttSecurityException(e2);
            } catch (NoSuchProviderException e15) {
                e = e15;
                throw new MqttSecurityException(e);
            }
        } else {
            try {
                ctx = SSLContext.getInstance(protocol, provider);
            } catch (KeyManagementException e16) {
                e3 = e16;
                throw new MqttSecurityException(e3);
            } catch (NoSuchAlgorithmException e17) {
                e2 = e17;
                throw new MqttSecurityException(e2);
            } catch (NoSuchProviderException e18) {
                e = e18;
                throw new MqttSecurityException(e);
            }
        }
        Logger logger2 = this.logger;
        if (logger2 != null) {
            Object[] objArr2 = new Object[2];
            objArr2[0] = configID != null ? configID : "null (broker defaults)";
            objArr2[1] = ctx.getProvider().getName();
            logger2.fine(CLASS_NAME, "getSSLContext", "12001", objArr2);
        }
        String keyStoreName = getProperty(configID, KEYSTORE, null);
        try {
            if (0 == 0) {
                if (keyStoreName == null) {
                    keyStoreName = getProperty(configID, KEYSTORE, SYSKEYSTORE);
                }
                Logger logger3 = this.logger;
                if (logger3 != null) {
                    Object[] objArr3 = new Object[2];
                    objArr3[0] = configID != null ? configID : "null (broker defaults)";
                    objArr3[1] = keyStoreName != null ? keyStoreName : "null";
                    logger3.fine(CLASS_NAME, "getSSLContext", "12004", objArr3);
                }
                char[] keyStorePwd = getKeyStorePassword(configID);
                Logger logger4 = this.logger;
                if (logger4 != null) {
                    Object[] objArr4 = new Object[2];
                    objArr4[0] = configID != null ? configID : "null (broker defaults)";
                    objArr4[1] = keyStorePwd != null ? obfuscate(keyStorePwd) : "null";
                    logger4.fine(CLASS_NAME, "getSSLContext", "12005", objArr4);
                }
                String keyStoreType = getKeyStoreType(configID);
                if (keyStoreType == null) {
                    keyStoreType = KeyStore.getDefaultType();
                }
                Logger logger5 = this.logger;
                if (logger5 != null) {
                    try {
                        Object[] objArr5 = new Object[2];
                        objArr5[0] = configID != null ? configID : "null (broker defaults)";
                        objArr5[1] = keyStoreType != null ? keyStoreType : "null";
                        logger5.fine(CLASS_NAME, "getSSLContext", "12006", objArr5);
                    } catch (KeyManagementException e19) {
                        e3 = e19;
                        throw new MqttSecurityException(e3);
                    } catch (NoSuchAlgorithmException e20) {
                        e2 = e20;
                        throw new MqttSecurityException(e2);
                    } catch (NoSuchProviderException e21) {
                        e = e21;
                        throw new MqttSecurityException(e);
                    }
                }
                try {
                    String keyMgrAlgo = KeyManagerFactory.getDefaultAlgorithm();
                    String keyMgrProvider = getKeyStoreProvider(configID);
                    String keyManager = getKeyManager(configID);
                    if (keyManager != null) {
                        keyMgrAlgo = keyManager;
                    }
                    if (keyStoreName == null || keyStoreType == null || keyMgrAlgo == null) {
                        str = "null (broker defaults)";
                        keyMgr = null;
                    } else {
                        try {
                            KeyStore keyStore = KeyStore.getInstance(keyStoreType);
                            keyStore.load(new FileInputStream(keyStoreName), keyStorePwd);
                            if (keyMgrProvider != null) {
                                try {
                                    keyMgrFact = KeyManagerFactory.getInstance(keyMgrAlgo, keyMgrProvider);
                                } catch (FileNotFoundException e22) {
                                    e12 = e22;
                                    throw new MqttSecurityException(e12);
                                } catch (IOException e23) {
                                    e11 = e23;
                                    throw new MqttSecurityException(e11);
                                } catch (KeyStoreException e24) {
                                    e10 = e24;
                                    throw new MqttSecurityException(e10);
                                } catch (UnrecoverableKeyException e25) {
                                    e9 = e25;
                                    throw new MqttSecurityException(e9);
                                } catch (CertificateException e26) {
                                    e8 = e26;
                                    throw new MqttSecurityException(e8);
                                }
                            } else {
                                keyMgrFact = KeyManagerFactory.getInstance(keyMgrAlgo);
                            }
                            try {
                                Logger logger6 = this.logger;
                                if (logger6 != null) {
                                    str = "null (broker defaults)";
                                    try {
                                        Object[] objArr6 = new Object[2];
                                        objArr6[0] = configID != null ? configID : str;
                                        objArr6[1] = keyMgrAlgo != null ? keyMgrAlgo : "null";
                                        logger6.fine(CLASS_NAME, "getSSLContext", "12010", objArr6);
                                        Logger logger7 = this.logger;
                                        Object[] objArr7 = new Object[2];
                                        objArr7[0] = configID != null ? configID : str;
                                        objArr7[1] = keyMgrFact.getProvider().getName();
                                        logger7.fine(CLASS_NAME, "getSSLContext", "12009", objArr7);
                                    } catch (FileNotFoundException e27) {
                                        e12 = e27;
                                        throw new MqttSecurityException(e12);
                                    } catch (IOException e28) {
                                        e11 = e28;
                                        throw new MqttSecurityException(e11);
                                    } catch (KeyStoreException e29) {
                                        e10 = e29;
                                        throw new MqttSecurityException(e10);
                                    } catch (UnrecoverableKeyException e30) {
                                        e9 = e30;
                                        throw new MqttSecurityException(e9);
                                    } catch (CertificateException e31) {
                                        e8 = e31;
                                        throw new MqttSecurityException(e8);
                                    }
                                } else {
                                    str = "null (broker defaults)";
                                }
                                keyMgrFact.init(keyStore, keyStorePwd);
                                KeyManager[] keyMgr2 = keyMgrFact.getKeyManagers();
                                keyMgr = keyMgr2;
                            } catch (FileNotFoundException e32) {
                                e12 = e32;
                                throw new MqttSecurityException(e12);
                            } catch (IOException e33) {
                                e11 = e33;
                                throw new MqttSecurityException(e11);
                            } catch (KeyStoreException e34) {
                                e10 = e34;
                            } catch (UnrecoverableKeyException e35) {
                                e9 = e35;
                            } catch (CertificateException e36) {
                                e8 = e36;
                            }
                        } catch (FileNotFoundException e37) {
                            e12 = e37;
                            throw new MqttSecurityException(e12);
                        } catch (IOException e38) {
                            e11 = e38;
                            throw new MqttSecurityException(e11);
                        } catch (KeyStoreException e39) {
                            e10 = e39;
                        } catch (UnrecoverableKeyException e40) {
                            e9 = e40;
                        } catch (CertificateException e41) {
                            e8 = e41;
                        }
                    }
                } catch (KeyManagementException e42) {
                    e3 = e42;
                    throw new MqttSecurityException(e3);
                } catch (NoSuchAlgorithmException e43) {
                    e2 = e43;
                    throw new MqttSecurityException(e2);
                } catch (NoSuchProviderException e44) {
                    e = e44;
                    throw new MqttSecurityException(e);
                }
            } else {
                str = "null (broker defaults)";
                keyMgr = null;
            }
            String trustStoreName = getTrustStore(configID);
            Logger logger8 = this.logger;
            if (logger8 != null) {
                Object[] objArr8 = new Object[2];
                objArr8[0] = configID != null ? configID : str;
                objArr8[1] = trustStoreName != null ? trustStoreName : "null";
                logger8.fine(CLASS_NAME, "getSSLContext", "12011", objArr8);
            }
            char[] trustStorePwd = getTrustStorePassword(configID);
            Logger logger9 = this.logger;
            if (logger9 != null) {
                trustStore = null;
                Object[] objArr9 = new Object[2];
                objArr9[0] = configID != null ? configID : str;
                objArr9[1] = trustStorePwd != null ? obfuscate(trustStorePwd) : "null";
                logger9.fine(CLASS_NAME, "getSSLContext", "12012", objArr9);
            } else {
                trustStore = null;
            }
            String trustStoreType = getTrustStoreType(configID);
            if (trustStoreType == null) {
                trustStoreType = KeyStore.getDefaultType();
            }
            Logger logger10 = this.logger;
            if (logger10 != null) {
                trustMgr = null;
                Object[] objArr10 = new Object[2];
                objArr10[0] = configID != null ? configID : str;
                objArr10[1] = trustStoreType != null ? trustStoreType : "null";
                logger10.fine(CLASS_NAME, "getSSLContext", "12013", objArr10);
            } else {
                trustMgr = null;
            }
            String trustMgrAlgo = TrustManagerFactory.getDefaultAlgorithm();
            String trustMgrProvider = getTrustStoreProvider(configID);
            String trustManager = getTrustManager(configID);
            if (trustManager != null) {
                trustMgrAlgo = trustManager;
            }
            if (trustStoreName == null || trustStoreType == null || trustMgrAlgo == null) {
                trustMgr2 = trustMgr;
            } else {
                try {
                    KeyStore trustStore2 = KeyStore.getInstance(trustStoreType);
                    try {
                        trustStore2.load(new FileInputStream(trustStoreName), trustStorePwd);
                        if (trustMgrProvider != null) {
                            try {
                                trustMgrFact = TrustManagerFactory.getInstance(trustMgrAlgo, trustMgrProvider);
                            } catch (FileNotFoundException e45) {
                                e7 = e45;
                                throw new MqttSecurityException(e7);
                            } catch (IOException e46) {
                                e6 = e46;
                                throw new MqttSecurityException(e6);
                            } catch (KeyStoreException e47) {
                                e5 = e47;
                                throw new MqttSecurityException(e5);
                            } catch (CertificateException e48) {
                                e4 = e48;
                                throw new MqttSecurityException(e4);
                            }
                        } else {
                            trustMgrFact = TrustManagerFactory.getInstance(trustMgrAlgo);
                        }
                        try {
                            Logger logger11 = this.logger;
                            if (logger11 != null) {
                                try {
                                    Object[] objArr11 = new Object[2];
                                    objArr11[0] = configID != null ? configID : str;
                                    objArr11[1] = trustMgrAlgo != null ? trustMgrAlgo : "null";
                                    logger11.fine(CLASS_NAME, "getSSLContext", "12017", objArr11);
                                    Logger logger12 = this.logger;
                                    Object[] objArr12 = new Object[2];
                                    if (configID != null) {
                                        str = configID;
                                    }
                                    objArr12[0] = str;
                                    objArr12[1] = trustMgrFact.getProvider().getName();
                                    logger12.fine(CLASS_NAME, "getSSLContext", "12016", objArr12);
                                } catch (FileNotFoundException e49) {
                                    e7 = e49;
                                    throw new MqttSecurityException(e7);
                                } catch (IOException e50) {
                                    e6 = e50;
                                    throw new MqttSecurityException(e6);
                                } catch (KeyStoreException e51) {
                                    e5 = e51;
                                    throw new MqttSecurityException(e5);
                                } catch (CertificateException e52) {
                                    e4 = e52;
                                    throw new MqttSecurityException(e4);
                                }
                            }
                            trustMgrFact.init(trustStore2);
                            trustMgr2 = trustMgrFact.getTrustManagers();
                        } catch (FileNotFoundException e53) {
                            e7 = e53;
                        } catch (IOException e54) {
                            e6 = e54;
                        } catch (KeyStoreException e55) {
                            e5 = e55;
                        } catch (CertificateException e56) {
                            e4 = e56;
                        }
                    } catch (FileNotFoundException e57) {
                        e7 = e57;
                    } catch (IOException e58) {
                        e6 = e58;
                    } catch (KeyStoreException e59) {
                        e5 = e59;
                    } catch (CertificateException e60) {
                        e4 = e60;
                    }
                } catch (FileNotFoundException e61) {
                    e7 = e61;
                } catch (IOException e62) {
                    e6 = e62;
                } catch (KeyStoreException e63) {
                    e5 = e63;
                } catch (CertificateException e64) {
                    e4 = e64;
                }
            }
            ctx.init(keyMgr, trustMgr2, null);
            return ctx;
        } catch (KeyManagementException e65) {
            e3 = e65;
        } catch (NoSuchAlgorithmException e66) {
            e2 = e66;
        } catch (NoSuchProviderException e67) {
            e = e67;
        }
    }

    public SSLSocketFactory createSocketFactory(String configID) throws NoSuchAlgorithmException, UnrecoverableKeyException, IOException, KeyStoreException, CertificateException, KeyManagementException, NoSuchProviderException, MqttSecurityException {
        SSLContext ctx = getSSLContext(configID);
        Logger logger = this.logger;
        if (logger != null) {
            Object[] objArr = new Object[2];
            objArr[0] = configID != null ? configID : "null (broker defaults)";
            objArr[1] = getEnabledCipherSuites(configID) != null ? getProperty(configID, CIPHERSUITES, null) : "null (using platform-enabled cipher suites)";
            logger.fine(CLASS_NAME, "createSocketFactory", "12020", objArr);
        }
        return ctx.getSocketFactory();
    }
}
