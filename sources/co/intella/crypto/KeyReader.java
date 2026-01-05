package co.intella.crypto;

import co.intella.net.Constant;
import com.sun.org.apache.xml.internal.security.utils.Base64;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/* loaded from: classes2.dex */
public class KeyReader {
    public static PublicKey loadPublicKeyFromString(String publicKeyPEM) throws Exception {
        byte[] publicKeyDER = Base64.decode(publicKeyPEM.replace(Constant.PUBLIC_KEY_PREFIX, "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", ""));
        KeyFactory keyFactory = KeyFactory.getInstance(Constant.RSA);
        return keyFactory.generatePublic(new X509EncodedKeySpec(publicKeyDER));
    }

    public static PrivateKey loadPrivateKeyFromString(String privateKeyPEM) throws Exception {
        byte[] privateKeyDER = Base64.decode(privateKeyPEM.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s", ""));
        KeyFactory keyFactory = KeyFactory.getInstance(Constant.RSA);
        return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateKeyDER));
    }

    public static PrivateKey loadPrivateKeyFromPEM(String path) throws Exception {
        String privateKeyPEM = readFile(path);
        return loadPrivateKeyFromString(privateKeyPEM);
    }

    public static PrivateKey loadPrivateKeyFromPEM(InputStreamReader inputStreamReader) throws Exception {
        String privateKeyPEM = readFile(inputStreamReader);
        return loadPrivateKeyFromString(privateKeyPEM);
    }

    public static PublicKey loadPublicKeyFromPEM(String path) throws Exception {
        String publicKeyPEM = readFile(path);
        return loadPublicKeyFromString(publicKeyPEM);
    }

    public static PublicKey loadPublicKeyFromPEM(InputStreamReader inputStreamReader) throws Exception {
        String publicKeyPEM = readFile(inputStreamReader);
        return loadPublicKeyFromString(publicKeyPEM);
    }

    public static PublicKey loadPublicKeyFromDER(InputStream in) throws Exception {
        DataInputStream dis = new DataInputStream(in);
        byte[] keyBytes = new byte[in.available()];
        dis.readFully(keyBytes);
        dis.close();
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(Constant.RSA);
        return kf.generatePublic(spec);
    }

    public static PublicKey loadPublicKeyFromDER(File f) throws Exception {
        FileInputStream fis = new FileInputStream(f);
        DataInputStream dis = new DataInputStream(fis);
        byte[] keyBytes = new byte[(int) f.length()];
        dis.readFully(keyBytes);
        dis.close();
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(Constant.RSA);
        return kf.generatePublic(spec);
    }

    public static PublicKey loadPublicKeyFromDER(String path) throws Exception {
        File f = new File(path);
        FileInputStream fis = new FileInputStream(f);
        DataInputStream dis = new DataInputStream(fis);
        byte[] keyBytes = new byte[(int) f.length()];
        dis.readFully(keyBytes);
        dis.close();
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(Constant.RSA);
        return kf.generatePublic(spec);
    }

    public static PrivateKey loadPrivateKeyFromDER(File f) throws Exception {
        FileInputStream fis = new FileInputStream(f);
        DataInputStream dis = new DataInputStream(fis);
        byte[] keyBytes = new byte[(int) f.length()];
        dis.readFully(keyBytes);
        dis.close();
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(Constant.RSA);
        return kf.generatePrivate(spec);
    }

    public static PrivateKey loadPrivateKeyFromDER(String path) throws Exception {
        File f = new File(path);
        FileInputStream fis = new FileInputStream(f);
        DataInputStream dis = new DataInputStream(fis);
        byte[] keyBytes = new byte[(int) f.length()];
        dis.readFully(keyBytes);
        dis.close();
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(Constant.RSA);
        return kf.generatePrivate(spec);
    }

    private static String readFile(String fileName) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(fileName));
        return readFile(br);
    }

    private static String readFile(InputStreamReader reader) throws IOException {
        BufferedReader br = new BufferedReader(reader);
        return readFile(br);
    }

    private static String readFile(BufferedReader br) throws IOException {
        try {
            StringBuilder sb = new StringBuilder();
            String line = br.readLine();
            while (line != null) {
                sb.append(line);
                sb.append("\n");
                line = br.readLine();
            }
            return sb.toString();
        } finally {
            br.close();
        }
    }
}
