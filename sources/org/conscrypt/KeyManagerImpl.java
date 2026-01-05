package org.conscrypt;

import java.net.Socket;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.UnrecoverableEntryException;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.security.auth.x500.X500Principal;

/* loaded from: classes3.dex */
class KeyManagerImpl extends X509ExtendedKeyManager {
    private final HashMap<String, KeyStore.PrivateKeyEntry> hash = new HashMap<>();

    KeyManagerImpl(KeyStore keyStore, char[] pwd) throws KeyStoreException {
        KeyStore.PrivateKeyEntry entry;
        try {
            Enumeration<String> aliases = keyStore.aliases();
            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                try {
                    if (keyStore.entryInstanceOf(alias, KeyStore.PrivateKeyEntry.class)) {
                        try {
                            entry = (KeyStore.PrivateKeyEntry) keyStore.getEntry(alias, new KeyStore.PasswordProtection(pwd));
                        } catch (UnsupportedOperationException e) {
                            PrivateKey key = (PrivateKey) keyStore.getKey(alias, pwd);
                            Certificate[] certs = keyStore.getCertificateChain(alias);
                            entry = new KeyStore.PrivateKeyEntry(key, certs);
                        }
                        this.hash.put(alias, entry);
                    }
                } catch (KeyStoreException e2) {
                } catch (NoSuchAlgorithmException e3) {
                } catch (UnrecoverableEntryException e4) {
                }
            }
        } catch (KeyStoreException e5) {
        }
    }

    @Override // javax.net.ssl.X509KeyManager
    public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
        String[] al = chooseAlias(keyTypes, issuers);
        if (al == null) {
            return null;
        }
        return al[0];
    }

    @Override // javax.net.ssl.X509KeyManager
    public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
        String[] al = chooseAlias(new String[]{keyType}, issuers);
        if (al == null) {
            return null;
        }
        return al[0];
    }

    @Override // javax.net.ssl.X509KeyManager
    public X509Certificate[] getCertificateChain(String alias) {
        if (alias != null && this.hash.containsKey(alias)) {
            Certificate[] certs = this.hash.get(alias).getCertificateChain();
            if (certs[0] instanceof X509Certificate) {
                X509Certificate[] xcerts = new X509Certificate[certs.length];
                for (int i = 0; i < certs.length; i++) {
                    xcerts[i] = (X509Certificate) certs[i];
                }
                return xcerts;
            }
        }
        return null;
    }

    @Override // javax.net.ssl.X509KeyManager
    public String[] getClientAliases(String keyType, Principal[] issuers) {
        return chooseAlias(new String[]{keyType}, issuers);
    }

    @Override // javax.net.ssl.X509KeyManager
    public String[] getServerAliases(String keyType, Principal[] issuers) {
        return chooseAlias(new String[]{keyType}, issuers);
    }

    @Override // javax.net.ssl.X509KeyManager
    public PrivateKey getPrivateKey(String alias) {
        if (alias == null || !this.hash.containsKey(alias)) {
            return null;
        }
        return this.hash.get(alias).getPrivateKey();
    }

    @Override // javax.net.ssl.X509ExtendedKeyManager
    public String chooseEngineClientAlias(String[] keyTypes, Principal[] issuers, SSLEngine engine) {
        String[] al = chooseAlias(keyTypes, issuers);
        if (al == null) {
            return null;
        }
        return al[0];
    }

    @Override // javax.net.ssl.X509ExtendedKeyManager
    public String chooseEngineServerAlias(String keyType, Principal[] issuers, SSLEngine engine) {
        String[] al = chooseAlias(new String[]{keyType}, issuers);
        if (al == null) {
            return null;
        }
        return al[0];
    }

    private String[] chooseAlias(String[] keyTypes, Principal[] issuers) {
        String certSigAlg;
        String keyAlgorithm;
        String keyAlgorithm2;
        String[] strArr = keyTypes;
        Principal[] principalArr = issuers;
        if (strArr != null && strArr.length != 0) {
            List<Principal> issuersList = principalArr == null ? null : Arrays.asList(issuers);
            ArrayList<String> found = new ArrayList<>();
            for (Map.Entry<String, KeyStore.PrivateKeyEntry> entry : this.hash.entrySet()) {
                String alias = entry.getKey();
                Certificate[] chain = entry.getValue().getCertificateChain();
                Certificate cert = chain[0];
                String certKeyAlg = cert.getPublicKey().getAlgorithm();
                if (cert instanceof X509Certificate) {
                    certSigAlg = ((X509Certificate) cert).getSigAlgName().toUpperCase(Locale.US);
                } else {
                    certSigAlg = null;
                }
                int length = strArr.length;
                int i = 0;
                while (i < length) {
                    String keyAlgorithm3 = strArr[i];
                    if (keyAlgorithm3 != null) {
                        int index = keyAlgorithm3.indexOf(95);
                        if (index == -1) {
                            keyAlgorithm2 = null;
                            keyAlgorithm = keyAlgorithm3;
                        } else {
                            String sigAlgorithm = keyAlgorithm3.substring(index + 1);
                            keyAlgorithm = keyAlgorithm3.substring(0, index);
                            keyAlgorithm2 = sigAlgorithm;
                        }
                        if (certKeyAlg.equals(keyAlgorithm) && (keyAlgorithm2 == null || certSigAlg == null || certSigAlg.contains(keyAlgorithm2))) {
                            if (principalArr == null || principalArr.length == 0) {
                                found.add(alias);
                            } else {
                                int length2 = chain.length;
                                int i2 = 0;
                                while (i2 < length2) {
                                    int i3 = length2;
                                    Certificate certFromChain = chain[i2];
                                    String sigAlgorithm2 = keyAlgorithm2;
                                    if (certFromChain instanceof X509Certificate) {
                                        X509Certificate xcertFromChain = (X509Certificate) certFromChain;
                                        X500Principal issuerFromChain = xcertFromChain.getIssuerX500Principal();
                                        if (issuersList.contains(issuerFromChain)) {
                                            found.add(alias);
                                        }
                                    }
                                    i2++;
                                    length2 = i3;
                                    keyAlgorithm2 = sigAlgorithm2;
                                }
                            }
                        }
                    }
                    i++;
                    strArr = keyTypes;
                    principalArr = issuers;
                }
                strArr = keyTypes;
                principalArr = issuers;
            }
            if (!found.isEmpty()) {
                return (String[]) found.toArray(new String[found.size()]);
            }
            return null;
        }
        return null;
    }
}
