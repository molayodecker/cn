package com.sun.org.apache.xml.internal.security.utils.resolver;

import com.sun.org.apache.xml.internal.security.signature.XMLSignatureInput;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.w3c.dom.Attr;

/* loaded from: classes2.dex */
public class ResourceResolver {
    static boolean _alreadyInitialized;
    static List _resolverVector;
    static boolean allThreadSafeInList;
    static /* synthetic */ Class class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolver;
    static Logger log;
    protected ResourceResolverSpi _resolverSpi;

    static {
        Class clsClass$ = class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolver;
        if (clsClass$ == null) {
            clsClass$ = class$("com.sun.org.apache.xml.internal.security.utils.resolver.ResourceResolver");
            class$com$sun$org$apache$xml$internal$security$utils$resolver$ResourceResolver = clsClass$;
        }
        log = Logger.getLogger(clsClass$.getName());
        _alreadyInitialized = false;
        _resolverVector = null;
        allThreadSafeInList = true;
    }

    public ResourceResolver(ResourceResolverSpi resourceResolverSpi) {
        this._resolverSpi = null;
        this._resolverSpi = resourceResolverSpi;
    }

    private ResourceResolver(String str) throws IllegalAccessException, InstantiationException, ClassNotFoundException {
        this._resolverSpi = null;
        this._resolverSpi = (ResourceResolverSpi) Class.forName(str).newInstance();
    }

    private boolean canResolve(Attr attr, String str) {
        return this._resolverSpi.engineCanResolve(attr, str);
    }

    static /* synthetic */ Class class$(String str) throws Throwable {
        try {
            return Class.forName(str);
        } catch (ClassNotFoundException e) {
            throw new NoClassDefFoundError().initCause(e);
        }
    }

    public static final ResourceResolver getInstance(Attr attr, String str) throws ResourceResolverException {
        int size = _resolverVector.size();
        for (int i = 0; i < size; i++) {
            ResourceResolver resourceResolver = (ResourceResolver) _resolverVector.get(i);
            try {
                ResourceResolver resourceResolver2 = (allThreadSafeInList || resourceResolver._resolverSpi.engineIsThreadSafe()) ? resourceResolver : new ResourceResolver((ResourceResolverSpi) resourceResolver._resolverSpi.getClass().newInstance());
                Logger logger = log;
                Level level = Level.FINE;
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append("check resolvability by class ");
                stringBuffer.append(resourceResolver._resolverSpi.getClass().getName());
                logger.log(level, stringBuffer.toString());
                if (resourceResolver != null && resourceResolver2.canResolve(attr, str)) {
                    if (i != 0) {
                        List list = (List) ((ArrayList) _resolverVector).clone();
                        list.remove(i);
                        list.add(0, resourceResolver);
                        _resolverVector = list;
                    }
                    return resourceResolver2;
                }
            } catch (IllegalAccessException e) {
                throw new ResourceResolverException("", e, attr, str);
            } catch (InstantiationException e2) {
                throw new ResourceResolverException("", e2, attr, str);
            }
        }
        Object[] objArr = new Object[2];
        objArr[0] = attr != null ? attr.getNodeValue() : "null";
        objArr[1] = str;
        throw new ResourceResolverException("utils.resolver.noClass", objArr, attr, str);
    }

    public static final ResourceResolver getInstance(Attr attr, String str, List list) throws ResourceResolverException {
        int size;
        Logger logger = log;
        Level level = Level.FINE;
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("I was asked to create a ResourceResolver and got ");
        stringBuffer.append(list == null ? 0 : list.size());
        logger.log(level, stringBuffer.toString());
        Logger logger2 = log;
        Level level2 = Level.FINE;
        StringBuffer stringBuffer2 = new StringBuffer();
        stringBuffer2.append(" extra resolvers to my existing ");
        stringBuffer2.append(_resolverVector.size());
        stringBuffer2.append(" system-wide resolvers");
        logger2.log(level2, stringBuffer2.toString());
        if (list != null && (size = list.size()) > 0) {
            for (int i = 0; i < size; i++) {
                ResourceResolver resourceResolver = (ResourceResolver) list.get(i);
                if (resourceResolver != null) {
                    String name = resourceResolver._resolverSpi.getClass().getName();
                    Logger logger3 = log;
                    Level level3 = Level.FINE;
                    StringBuffer stringBuffer3 = new StringBuffer();
                    stringBuffer3.append("check resolvability by class ");
                    stringBuffer3.append(name);
                    logger3.log(level3, stringBuffer3.toString());
                    if (resourceResolver.canResolve(attr, str)) {
                        return resourceResolver;
                    }
                }
            }
        }
        return getInstance(attr, str);
    }

    public static void init() {
        if (_alreadyInitialized) {
            return;
        }
        _resolverVector = new ArrayList(10);
        _alreadyInitialized = true;
    }

    public static void register(String str) {
        register(str, false);
    }

    private static void register(String str, boolean z) {
        Logger logger;
        Level level;
        StringBuffer stringBuffer;
        try {
            ResourceResolver resourceResolver = new ResourceResolver(str);
            if (z) {
                _resolverVector.add(0, resourceResolver);
                log.log(Level.FINE, "registered resolver");
            } else {
                _resolverVector.add(resourceResolver);
            }
            if (resourceResolver._resolverSpi.engineIsThreadSafe()) {
                return;
            }
            allThreadSafeInList = false;
        } catch (Exception e) {
            logger = log;
            level = Level.WARNING;
            stringBuffer = new StringBuffer();
            stringBuffer.append("Error loading resolver ");
            stringBuffer.append(str);
            stringBuffer.append(" disabling it");
            logger.log(level, stringBuffer.toString());
        } catch (NoClassDefFoundError e2) {
            logger = log;
            level = Level.WARNING;
            stringBuffer = new StringBuffer();
            stringBuffer.append("Error loading resolver ");
            stringBuffer.append(str);
            stringBuffer.append(" disabling it");
            logger.log(level, stringBuffer.toString());
        }
    }

    public static void registerAtStart(String str) {
        register(str, true);
    }

    public static XMLSignatureInput resolveStatic(Attr attr, String str) throws ResourceResolverException {
        return getInstance(attr, str).resolve(attr, str);
    }

    public void addProperties(Map map) {
        this._resolverSpi.engineAddProperies(map);
    }

    public String getProperty(String str) {
        return this._resolverSpi.engineGetProperty(str);
    }

    public String[] getPropertyKeys() {
        return this._resolverSpi.engineGetPropertyKeys();
    }

    public XMLSignatureInput resolve(Attr attr, String str) throws ResourceResolverException {
        return this._resolverSpi.engineResolve(attr, str);
    }

    public void setProperty(String str, String str2) {
        this._resolverSpi.engineSetProperty(str, str2);
    }

    public boolean understandsProperty(String str) {
        return this._resolverSpi.understandsProperty(str);
    }
}
