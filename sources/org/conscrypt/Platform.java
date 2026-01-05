package org.conscrypt;

import android.os.Build;
import android.util.Log;
import dalvik.system.BlockGuard;
import dalvik.system.CloseGuard;
import java.io.FileDescriptor;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketImpl;
import java.security.AlgorithmParameters;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.InvalidParameterSpecException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SNIServerName;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.X509TrustManager;
import org.conscrypt.ct.CTLogStore;
import org.conscrypt.ct.CTPolicy;
import tv.danmaku.ijk.media.player.IjkMediaPlayer;

/* loaded from: classes3.dex */
final class Platform {
    private static final String TAG = "Conscrypt";
    private static Method m_getCurveName;

    static {
        try {
            Method declaredMethod = ECParameterSpec.class.getDeclaredMethod("getCurveName", new Class[0]);
            m_getCurveName = declaredMethod;
            declaredMethod.setAccessible(true);
        } catch (Exception e) {
        }
    }

    private Platform() {
    }

    public static void setup() {
    }

    public static String getDefaultProviderName() {
        return TAG;
    }

    static boolean provideTrustManagerByDefault() {
        return false;
    }

    public static FileDescriptor getFileDescriptor(Socket s) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        try {
            Field f_impl = Socket.class.getDeclaredField("impl");
            f_impl.setAccessible(true);
            Object socketImpl = f_impl.get(s);
            Field f_fd = SocketImpl.class.getDeclaredField(IjkMediaPlayer.OnNativeInvokeListener.ARG_FD);
            f_fd.setAccessible(true);
            return (FileDescriptor) f_fd.get(socketImpl);
        } catch (Exception e) {
            throw new RuntimeException("Can't get FileDescriptor from socket", e);
        }
    }

    public static FileDescriptor getFileDescriptorFromSSLSocket(AbstractConscryptSocket socket) {
        return getFileDescriptor(socket);
    }

    public static String getCurveName(ECParameterSpec spec) {
        Method method = m_getCurveName;
        if (method == null) {
            return null;
        }
        try {
            return (String) method.invoke(spec, new Object[0]);
        } catch (Exception e) {
            return null;
        }
    }

    public static void setCurveName(ECParameterSpec spec, String curveName) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Method setCurveName = spec.getClass().getDeclaredMethod("setCurveName", String.class);
            setCurveName.invoke(spec, curveName);
        } catch (Exception e) {
        }
    }

    public static void setSocketWriteTimeout(Socket s, long timeoutMillis) throws IllegalAccessException, SocketException, NoSuchFieldException, NoSuchMethodException, SecurityException, ClassNotFoundException, IllegalArgumentException, InvocationTargetException {
        try {
            FileDescriptor fd = getFileDescriptor(s);
            if (fd == null || !fd.valid()) {
                throw new SocketException("Socket closed");
            }
            Class<?> c_structTimeval = getClass("android.system.StructTimeval", "libcore.io.StructTimeval");
            if (c_structTimeval == null) {
                Log.w(TAG, "StructTimeval == null; not setting socket write timeout");
                return;
            }
            Method m_fromMillis = c_structTimeval.getDeclaredMethod("fromMillis", Long.TYPE);
            if (m_fromMillis == null) {
                Log.w(TAG, "fromMillis == null; not setting socket write timeout");
                return;
            }
            Object timeval = m_fromMillis.invoke(null, Long.valueOf(timeoutMillis));
            Class<?> c_Libcore = Class.forName("libcore.io.Libcore");
            if (c_Libcore == null) {
                Log.w(TAG, "Libcore == null; not setting socket write timeout");
                return;
            }
            Field f_os = c_Libcore.getField("os");
            if (f_os == null) {
                Log.w(TAG, "os == null; not setting socket write timeout");
                return;
            }
            Object instance_os = f_os.get(null);
            if (instance_os == null) {
                Log.w(TAG, "instance_os == null; not setting socket write timeout");
                return;
            }
            Class<?> c_osConstants = getClass("android.system.OsConstants", "libcore.io.OsConstants");
            if (c_osConstants == null) {
                Log.w(TAG, "OsConstants == null; not setting socket write timeout");
                return;
            }
            Field f_SOL_SOCKET = c_osConstants.getField("SOL_SOCKET");
            if (f_SOL_SOCKET == null) {
                Log.w(TAG, "SOL_SOCKET == null; not setting socket write timeout");
                return;
            }
            Field f_SO_SNDTIMEO = c_osConstants.getField("SO_SNDTIMEO");
            if (f_SO_SNDTIMEO == null) {
                Log.w(TAG, "SO_SNDTIMEO == null; not setting socket write timeout");
                return;
            }
            Method m_setsockoptTimeval = instance_os.getClass().getMethod("setsockoptTimeval", FileDescriptor.class, Integer.TYPE, Integer.TYPE, c_structTimeval);
            if (m_setsockoptTimeval == null) {
                Log.w(TAG, "setsockoptTimeval == null; not setting socket write timeout");
            } else {
                m_setsockoptTimeval.invoke(instance_os, fd, f_SOL_SOCKET.get(null), f_SO_SNDTIMEO.get(null), timeval);
            }
        } catch (Exception e) {
            logStackTraceSnippet("Could not set socket write timeout: " + e, e);
            for (Throwable cause = e.getCause(); cause != null; cause = cause.getCause()) {
                logStackTraceSnippet("Caused by: " + cause, cause);
            }
        }
    }

    private static void logStackTraceSnippet(String summary, Throwable throwable) {
        Log.w(TAG, summary);
        StackTraceElement[] elements = throwable.getStackTrace();
        for (int i = 0; i < 2 && i < elements.length; i++) {
            Log.w(TAG, "\tat " + elements[i].toString());
        }
    }

    private static void setSSLParametersOnImpl(SSLParameters params, SSLParametersImpl impl) throws IllegalAccessException, NoSuchMethodException, SecurityException, InvocationTargetException {
        Method m_getEndpointIdentificationAlgorithm = params.getClass().getMethod("getEndpointIdentificationAlgorithm", new Class[0]);
        impl.setEndpointIdentificationAlgorithm((String) m_getEndpointIdentificationAlgorithm.invoke(params, new Object[0]));
        Method m_getUseCipherSuitesOrder = params.getClass().getMethod("getUseCipherSuitesOrder", new Class[0]);
        impl.setUseCipherSuitesOrder(((Boolean) m_getUseCipherSuitesOrder.invoke(params, new Object[0])).booleanValue());
    }

    public static void setSSLParameters(SSLParameters params, SSLParametersImpl impl, AbstractConscryptSocket socket) throws SecurityException {
        String sniHostname;
        try {
            setSSLParametersOnImpl(params, impl);
            if (Build.VERSION.SDK_INT >= 24 && (sniHostname = getSniHostnameFromParams(params)) != null) {
                socket.setHostname(sniHostname);
            }
        } catch (IllegalAccessException e) {
        } catch (NoSuchMethodException e2) {
        } catch (InvocationTargetException e3) {
            throw new RuntimeException(e3.getCause());
        }
    }

    public static void setSSLParameters(SSLParameters params, SSLParametersImpl impl, ConscryptEngine engine) throws SecurityException {
        String sniHostname;
        try {
            setSSLParametersOnImpl(params, impl);
            if (Build.VERSION.SDK_INT >= 24 && (sniHostname = getSniHostnameFromParams(params)) != null) {
                engine.setHostname(sniHostname);
            }
        } catch (IllegalAccessException e) {
        } catch (NoSuchMethodException e2) {
        } catch (InvocationTargetException e3) {
            throw new RuntimeException(e3.getCause());
        }
    }

    private static String getSniHostnameFromParams(SSLParameters params) throws IllegalAccessException, NoSuchMethodException, SecurityException, InvocationTargetException {
        Method m_getServerNames = params.getClass().getMethod("getServerNames", new Class[0]);
        List<SNIServerName> serverNames = (List) m_getServerNames.invoke(params, new Object[0]);
        if (serverNames != null) {
            for (SNIServerName serverName : serverNames) {
                if (serverName.getType() == 0) {
                    return ((SNIHostName) serverName).getAsciiName();
                }
            }
            return null;
        }
        return null;
    }

    private static void getSSLParametersFromImpl(SSLParameters params, SSLParametersImpl impl) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method m_setEndpointIdentificationAlgorithm = params.getClass().getMethod("setEndpointIdentificationAlgorithm", String.class);
        m_setEndpointIdentificationAlgorithm.invoke(params, impl.getEndpointIdentificationAlgorithm());
        Method m_setUseCipherSuitesOrder = params.getClass().getMethod("setUseCipherSuitesOrder", Boolean.TYPE);
        m_setUseCipherSuitesOrder.invoke(params, Boolean.valueOf(impl.getUseCipherSuitesOrder()));
    }

    public static void getSSLParameters(SSLParameters params, SSLParametersImpl impl, AbstractConscryptSocket socket) throws SecurityException, IllegalArgumentException {
        try {
            getSSLParametersFromImpl(params, impl);
            if (Build.VERSION.SDK_INT >= 24) {
                setParametersSniHostname(params, impl, socket);
            }
        } catch (IllegalAccessException e) {
        } catch (NoSuchMethodException e2) {
        } catch (InvocationTargetException e3) {
            throw new RuntimeException(e3.getCause());
        }
    }

    private static void setParametersSniHostname(SSLParameters params, SSLParametersImpl impl, AbstractConscryptSocket socket) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (impl.getUseSni() && AddressUtils.isValidSniHostname(socket.getHostname())) {
            Method m_setServerNames = params.getClass().getMethod("setServerNames", List.class);
            m_setServerNames.invoke(params, Collections.singletonList(new SNIHostName(socket.getHostname())));
        }
    }

    public static void getSSLParameters(SSLParameters params, SSLParametersImpl impl, ConscryptEngine engine) throws SecurityException, IllegalArgumentException {
        try {
            getSSLParametersFromImpl(params, impl);
            if (Build.VERSION.SDK_INT >= 24) {
                setParametersSniHostname(params, impl, engine);
            }
        } catch (IllegalAccessException e) {
        } catch (NoSuchMethodException e2) {
        } catch (InvocationTargetException e3) {
            throw new RuntimeException(e3.getCause());
        }
    }

    private static void setParametersSniHostname(SSLParameters params, SSLParametersImpl impl, ConscryptEngine engine) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        if (impl.getUseSni() && AddressUtils.isValidSniHostname(engine.getHostname())) {
            Method m_setServerNames = params.getClass().getMethod("setServerNames", List.class);
            m_setServerNames.invoke(params, Collections.singletonList(new SNIHostName(engine.getHostname())));
        }
    }

    private static Class<?> getClass(String... klasses) {
        int length = klasses.length;
        for (int i = 0; i < length; i++) {
            String klass = klasses[i];
            try {
                return Class.forName(klass);
            } catch (Exception e) {
            }
        }
        return null;
    }

    public static void setEndpointIdentificationAlgorithm(SSLParameters params, String endpointIdentificationAlgorithm) {
    }

    public static String getEndpointIdentificationAlgorithm(SSLParameters params) {
        return null;
    }

    private static boolean checkTrusted(String methodName, X509TrustManager tm, X509Certificate[] chain, String authType, Class<?> argumentClass, Object argumentInstance) throws IllegalAccessException, NoSuchMethodException, SecurityException, CertificateException, IllegalArgumentException, InvocationTargetException {
        try {
            Method method = tm.getClass().getMethod(methodName, X509Certificate[].class, String.class, argumentClass);
            method.invoke(tm, chain, authType, argumentInstance);
            return true;
        } catch (IllegalAccessException e) {
            return false;
        } catch (NoSuchMethodException e2) {
            return false;
        } catch (InvocationTargetException e3) {
            if (e3.getCause() instanceof CertificateException) {
                throw ((CertificateException) e3.getCause());
            }
            throw new RuntimeException(e3.getCause());
        }
    }

    public static void checkClientTrusted(X509TrustManager tm, X509Certificate[] chain, String authType, AbstractConscryptSocket socket) throws CertificateException {
        if (!checkTrusted("checkClientTrusted", tm, chain, authType, Socket.class, socket) && !checkTrusted("checkClientTrusted", tm, chain, authType, String.class, socket.getHandshakeSession().getPeerHost())) {
            tm.checkClientTrusted(chain, authType);
        }
    }

    public static void checkServerTrusted(X509TrustManager tm, X509Certificate[] chain, String authType, AbstractConscryptSocket socket) throws CertificateException {
        if (!checkTrusted("checkServerTrusted", tm, chain, authType, Socket.class, socket) && !checkTrusted("checkServerTrusted", tm, chain, authType, String.class, socket.getHandshakeSession().getPeerHost())) {
            tm.checkServerTrusted(chain, authType);
        }
    }

    public static void checkClientTrusted(X509TrustManager tm, X509Certificate[] chain, String authType, ConscryptEngine engine) throws CertificateException {
        if (!checkTrusted("checkClientTrusted", tm, chain, authType, SSLEngine.class, engine) && !checkTrusted("checkClientTrusted", tm, chain, authType, String.class, engine.getHandshakeSession().getPeerHost())) {
            tm.checkClientTrusted(chain, authType);
        }
    }

    public static void checkServerTrusted(X509TrustManager tm, X509Certificate[] chain, String authType, ConscryptEngine engine) throws CertificateException {
        if (!checkTrusted("checkServerTrusted", tm, chain, authType, SSLEngine.class, engine) && !checkTrusted("checkServerTrusted", tm, chain, authType, String.class, engine.getHandshakeSession().getPeerHost())) {
            tm.checkServerTrusted(chain, authType);
        }
    }

    public static OpenSSLKey wrapRsaKey(PrivateKey javaKey) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        if (Build.VERSION.SDK_INT >= 17) {
            return null;
        }
        try {
            Class<?> superClass = Class.forName("org.apache.harmony.xnet.provider.jsse.OpenSSLRSAPrivateKey");
            if (!superClass.isInstance(javaKey)) {
                Log.e(TAG, "Private key is not an OpenSSLRSAPrivateKey instance, its class name is:" + javaKey.getClass().getCanonicalName());
                return null;
            }
            try {
                Method getPkeyContext = superClass.getDeclaredMethod("getOpenSSLKey", new Class[0]);
                getPkeyContext.setAccessible(true);
                try {
                    Object opensslKey = getPkeyContext.invoke(javaKey, new Object[0]);
                    if (opensslKey == null) {
                        Log.e(TAG, "Could not getOpenSSLKey on instance: " + javaKey.toString());
                        return null;
                    }
                    try {
                        getPkeyContext = opensslKey.getClass().getDeclaredMethod("getPkeyContext", new Class[0]);
                        getPkeyContext.setAccessible(true);
                        try {
                            long evp_pkey = ((Number) getPkeyContext.invoke(opensslKey, new Object[0])).longValue();
                            getPkeyContext.setAccessible(false);
                            if (evp_pkey == 0) {
                                Log.e(TAG, "getPkeyContext() returned null");
                                return null;
                            }
                            return new OpenSSLKey(evp_pkey);
                        } finally {
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "No getPkeyContext() method on OpenSSLKey member:" + e);
                        return null;
                    }
                } finally {
                }
            } catch (Exception e2) {
                Log.e(TAG, "Error during conversion of privatekey instance: " + javaKey.toString(), e2);
                return null;
            }
        } catch (Exception e3) {
            Log.e(TAG, "Cannot find system OpenSSLRSAPrivateKey class: " + e3);
            return null;
        }
    }

    public static void logEvent(String message) throws IllegalAccessException, NoSuchMethodException, InstantiationException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class<?> processClass = Class.forName("android.os.Process");
            Object processInstance = processClass.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            Method myUidMethod = processClass.getMethod("myUid", (Class[]) null);
            int uid = ((Integer) myUidMethod.invoke(processInstance, new Object[0])).intValue();
            Class<?> eventLogClass = Class.forName("android.util.EventLog");
            Object eventLogInstance = eventLogClass.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            Method writeEventMethod = eventLogClass.getMethod("writeEvent", Integer.TYPE, Object[].class);
            writeEventMethod.invoke(eventLogInstance, 1397638484, new Object[]{"conscrypt", Integer.valueOf(uid), message});
        } catch (Exception e) {
        }
    }

    static SSLEngine wrapEngine(ConscryptEngine engine) {
        return engine;
    }

    static SSLEngine unwrapEngine(SSLEngine engine) {
        return engine;
    }

    static ConscryptEngineSocket createEngineSocket(SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(sslParameters);
        }
        return new ConscryptEngineSocket(sslParameters);
    }

    static ConscryptEngineSocket createEngineSocket(String hostname, int port, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(hostname, port, sslParameters);
        }
        return new ConscryptEngineSocket(hostname, port, sslParameters);
    }

    static ConscryptEngineSocket createEngineSocket(InetAddress address, int port, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(address, port, sslParameters);
        }
        return new ConscryptEngineSocket(address, port, sslParameters);
    }

    static ConscryptEngineSocket createEngineSocket(String hostname, int port, InetAddress clientAddress, int clientPort, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(hostname, port, clientAddress, clientPort, sslParameters);
        }
        return new ConscryptEngineSocket(hostname, port, clientAddress, clientPort, sslParameters);
    }

    static ConscryptEngineSocket createEngineSocket(InetAddress address, int port, InetAddress clientAddress, int clientPort, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(address, port, clientAddress, clientPort, sslParameters);
        }
        return new ConscryptEngineSocket(address, port, clientAddress, clientPort, sslParameters);
    }

    static ConscryptEngineSocket createEngineSocket(Socket socket, String hostname, int port, boolean autoClose, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8EngineSocket(socket, hostname, port, autoClose, sslParameters);
        }
        return new ConscryptEngineSocket(socket, hostname, port, autoClose, sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(sslParameters);
        }
        return new ConscryptFileDescriptorSocket(sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(String hostname, int port, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(hostname, port, sslParameters);
        }
        return new ConscryptFileDescriptorSocket(hostname, port, sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(InetAddress address, int port, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(address, port, sslParameters);
        }
        return new ConscryptFileDescriptorSocket(address, port, sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(String hostname, int port, InetAddress clientAddress, int clientPort, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(hostname, port, clientAddress, clientPort, sslParameters);
        }
        return new ConscryptFileDescriptorSocket(hostname, port, clientAddress, clientPort, sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(InetAddress address, int port, InetAddress clientAddress, int clientPort, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(address, port, clientAddress, clientPort, sslParameters);
        }
        return new ConscryptFileDescriptorSocket(address, port, clientAddress, clientPort, sslParameters);
    }

    static ConscryptFileDescriptorSocket createFileDescriptorSocket(Socket socket, String hostname, int port, boolean autoClose, SSLParametersImpl sslParameters) throws IOException {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8FileDescriptorSocket(socket, hostname, port, autoClose, sslParameters);
        }
        return new ConscryptFileDescriptorSocket(socket, hostname, port, autoClose, sslParameters);
    }

    public static SSLSocketFactory wrapSocketFactoryIfNeeded(OpenSSLSocketFactoryImpl factory) {
        if (Build.VERSION.SDK_INT < 19) {
            return new PreKitKatPlatformOpenSSLSocketAdapterFactory(factory);
        }
        if (Build.VERSION.SDK_INT < 22) {
            return new KitKatPlatformOpenSSLSocketAdapterFactory(factory);
        }
        return factory;
    }

    public static GCMParameters fromGCMParameterSpec(AlgorithmParameterSpec params) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        Class<?> gcmSpecClass;
        try {
            gcmSpecClass = Class.forName("javax.crypto.spec.GCMParameterSpec");
        } catch (ClassNotFoundException e) {
            gcmSpecClass = null;
        }
        if (gcmSpecClass != null && gcmSpecClass.isAssignableFrom(params.getClass())) {
            try {
                Method getTLenMethod = gcmSpecClass.getMethod("getTLen", new Class[0]);
                Method getIVMethod = gcmSpecClass.getMethod("getIV", new Class[0]);
                int tLen = ((Integer) getTLenMethod.invoke(params, new Object[0])).intValue();
                byte[] iv = (byte[]) getIVMethod.invoke(params, new Object[0]);
                return new GCMParameters(tLen, iv);
            } catch (IllegalAccessException e2) {
                throw new RuntimeException("GCMParameterSpec lacks expected methods", e2);
            } catch (NoSuchMethodException e3) {
                throw new RuntimeException("GCMParameterSpec lacks expected methods", e3);
            } catch (InvocationTargetException e4) {
                throw new RuntimeException("Could not fetch GCM parameters", e4.getTargetException());
            }
        }
        return null;
    }

    static AlgorithmParameterSpec fromGCMParameters(AlgorithmParameters params) throws ClassNotFoundException {
        Class<?> gcmSpecClass;
        try {
            gcmSpecClass = Class.forName("javax.crypto.spec.GCMParameterSpec");
        } catch (ClassNotFoundException e) {
            gcmSpecClass = null;
        }
        if (gcmSpecClass == null) {
            return null;
        }
        try {
            return params.getParameterSpec(gcmSpecClass);
        } catch (InvalidParameterSpecException e2) {
            return null;
        }
    }

    public static AlgorithmParameterSpec toGCMParameterSpec(int tagLenInBits, byte[] iv) throws NoSuchMethodException, ClassNotFoundException, SecurityException {
        Class<?> gcmSpecClass;
        try {
            gcmSpecClass = Class.forName("javax.crypto.spec.GCMParameterSpec");
        } catch (ClassNotFoundException e) {
            gcmSpecClass = null;
        }
        if (gcmSpecClass != null) {
            try {
                Constructor<?> constructor = gcmSpecClass.getConstructor(Integer.TYPE, byte[].class);
                return (AlgorithmParameterSpec) constructor.newInstance(Integer.valueOf(tagLenInBits), iv);
            } catch (IllegalAccessException e2) {
                e = e2;
                e.printStackTrace();
                return null;
            } catch (IllegalArgumentException e3) {
                e = e3;
                e.printStackTrace();
                return null;
            } catch (InstantiationException e4) {
                e = e4;
                e.printStackTrace();
                return null;
            } catch (NoSuchMethodException e5) {
                e = e5;
                e.printStackTrace();
                return null;
            } catch (InvocationTargetException e6) {
                e6.getCause().printStackTrace();
                return null;
            }
        }
        return null;
    }

    public static CloseGuard closeGuardGet() {
        if (Build.VERSION.SDK_INT < 14) {
            return null;
        }
        return CloseGuard.get();
    }

    public static void closeGuardOpen(Object guardObj, String message) {
        if (Build.VERSION.SDK_INT < 14) {
            return;
        }
        CloseGuard guard = (CloseGuard) guardObj;
        guard.open(message);
    }

    public static void closeGuardClose(Object guardObj) {
        if (Build.VERSION.SDK_INT < 14) {
            return;
        }
        CloseGuard guard = (CloseGuard) guardObj;
        guard.close();
    }

    public static void closeGuardWarnIfOpen(Object guardObj) {
        if (Build.VERSION.SDK_INT < 14) {
            return;
        }
        CloseGuard guard = (CloseGuard) guardObj;
        guard.warnIfOpen();
    }

    public static void blockGuardOnNetwork() {
        BlockGuard.getThreadPolicy().onNetwork();
    }

    public static String oidToAlgorithmName(String oid) throws IllegalAccessException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        try {
            Class<?> algNameMapperClass = Class.forName("org.apache.harmony.security.utils.AlgNameMapper");
            Method map2AlgNameMethod = algNameMapperClass.getDeclaredMethod("map2AlgName", String.class);
            map2AlgNameMethod.setAccessible(true);
            return (String) map2AlgNameMethod.invoke(null, oid);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw ((RuntimeException) cause);
            }
            if (cause instanceof Error) {
                throw ((Error) cause);
            }
            throw new RuntimeException(e);
        } catch (Exception e2) {
            try {
                Class<?> algorithmIdClass = Class.forName("sun.security.x509.AlgorithmId");
                Method getMethod = algorithmIdClass.getDeclaredMethod("get", String.class);
                getMethod.setAccessible(true);
                Method getNameMethod = algorithmIdClass.getDeclaredMethod("getName", new Class[0]);
                getNameMethod.setAccessible(true);
                Object algIdObj = getMethod.invoke(null, oid);
                return (String) getNameMethod.invoke(algIdObj, new Object[0]);
            } catch (InvocationTargetException e3) {
                Throwable cause2 = e3.getCause();
                if (cause2 instanceof RuntimeException) {
                    throw ((RuntimeException) cause2);
                }
                if (cause2 instanceof Error) {
                    throw ((Error) cause2);
                }
                throw new RuntimeException(e3);
            } catch (Exception e4) {
                return oid;
            }
        }
    }

    public static SSLSession wrapSSLSession(ExternalSession sslSession) {
        if (Build.VERSION.SDK_INT >= 24) {
            return new Java8ExtendedSSLSession(sslSession);
        }
        return sslSession;
    }

    public static String getOriginalHostNameFromInetAddress(InetAddress addr) throws NoSuchMethodException, SecurityException {
        if (Build.VERSION.SDK_INT > 27) {
            try {
                Method getHolder = InetAddress.class.getDeclaredMethod("holder", new Class[0]);
                getHolder.setAccessible(true);
                Method getOriginalHostName = Class.forName("java.net.InetAddress$InetAddressHolder").getDeclaredMethod("getOriginalHostName", new Class[0]);
                getOriginalHostName.setAccessible(true);
                String originalHostName = (String) getOriginalHostName.invoke(getHolder.invoke(addr, new Object[0]), new Object[0]);
                if (originalHostName == null) {
                    return addr.getHostAddress();
                }
                return originalHostName;
            } catch (ClassNotFoundException e) {
            } catch (IllegalAccessException e2) {
            } catch (NoSuchMethodException e3) {
            } catch (InvocationTargetException e4) {
                throw new RuntimeException("Failed to get originalHostName", e4);
            }
        }
        return addr.getHostAddress();
    }

    public static String getHostStringFromInetSocketAddress(InetSocketAddress addr) throws NoSuchMethodException, SecurityException {
        if (Build.VERSION.SDK_INT > 23) {
            try {
                Method m_getHostString = InetSocketAddress.class.getDeclaredMethod("getHostString", new Class[0]);
                return (String) m_getHostString.invoke(addr, new Object[0]);
            } catch (InvocationTargetException e) {
                throw new RuntimeException(e);
            } catch (Exception e2) {
                return null;
            }
        }
        return null;
    }

    static boolean supportsX509ExtendedTrustManager() {
        return Build.VERSION.SDK_INT > 23;
    }

    public static boolean isCTVerificationRequired(String hostname) {
        String property;
        if (hostname == null || (property = Security.getProperty("conscrypt.ct.enable")) == null || !Boolean.valueOf(property).booleanValue()) {
            return false;
        }
        List<String> parts = Arrays.asList(hostname.split("\\."));
        Collections.reverse(parts);
        boolean enable = false;
        String propertyName = "conscrypt.ct.enforce";
        for (String part : parts) {
            String property2 = Security.getProperty(propertyName + ".*");
            if (property2 != null) {
                enable = Boolean.valueOf(property2).booleanValue();
            }
            propertyName = propertyName + "." + part;
        }
        String property3 = Security.getProperty(propertyName);
        if (property3 != null) {
            boolean enable2 = Boolean.valueOf(property3).booleanValue();
            return enable2;
        }
        return enable;
    }

    static boolean supportsConscryptCertStore() {
        return false;
    }

    static KeyStore getDefaultCertKeyStore() throws NoSuchAlgorithmException, IOException, KeyStoreException, CertificateException {
        KeyStore keyStore = KeyStore.getInstance("AndroidCAStore");
        try {
            keyStore.load(null, null);
            return keyStore;
        } catch (IOException e) {
            throw new KeyStoreException(e);
        } catch (NoSuchAlgorithmException e2) {
            throw new KeyStoreException(e2);
        } catch (CertificateException e3) {
            throw new KeyStoreException(e3);
        }
    }

    static ConscryptCertStore newDefaultCertStore() {
        return null;
    }

    static CertBlacklist newDefaultBlacklist() {
        return null;
    }

    static CTLogStore newDefaultLogStore() {
        return null;
    }

    static CTPolicy newDefaultPolicy(CTLogStore logStore) {
        return null;
    }
}
