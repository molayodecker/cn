package org.apache.http.client.protocol;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.Header;
import org.apache.http.HttpException;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.client.CookieStore;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.config.Lookup;
import org.apache.http.conn.routing.RouteInfo;
import org.apache.http.cookie.Cookie;
import org.apache.http.cookie.CookieOrigin;
import org.apache.http.cookie.CookieSpec;
import org.apache.http.cookie.CookieSpecProvider;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.Args;
import org.apache.http.util.TextUtils;
import org.eclipse.paho.client.mqttv3.MqttTopic;

/* loaded from: classes3.dex */
public class RequestAddCookies implements HttpRequestInterceptor {
    private final Log log = LogFactory.getLog(getClass());

    @Override // org.apache.http.HttpRequestInterceptor
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        String policy;
        Header header;
        RouteInfo route;
        RequestConfig config;
        Args.notNull(request, "HTTP request");
        Args.notNull(context, "HTTP context");
        String method = request.getRequestLine().getMethod();
        if (method.equalsIgnoreCase("CONNECT")) {
            return;
        }
        HttpClientContext clientContext = HttpClientContext.adapt(context);
        CookieStore cookieStore = clientContext.getCookieStore();
        if (cookieStore == null) {
            this.log.debug("Cookie store not specified in HTTP context");
            return;
        }
        Lookup<CookieSpecProvider> registry = clientContext.getCookieSpecRegistry();
        if (registry == null) {
            this.log.debug("CookieSpec registry not specified in HTTP context");
            return;
        }
        HttpHost targetHost = clientContext.getTargetHost();
        if (targetHost == null) {
            this.log.debug("Target host not set in the context");
            return;
        }
        RouteInfo route2 = clientContext.getHttpRoute();
        if (route2 == null) {
            this.log.debug("Connection route not set in the context");
            return;
        }
        RequestConfig config2 = clientContext.getRequestConfig();
        String policy2 = config2.getCookieSpec();
        if (policy2 != null) {
            policy = policy2;
        } else {
            policy = CookieSpecs.DEFAULT;
        }
        if (this.log.isDebugEnabled()) {
            this.log.debug("CookieSpec selected: " + policy);
        }
        URI requestURI = null;
        if (request instanceof HttpUriRequest) {
            requestURI = ((HttpUriRequest) request).getURI();
        } else {
            try {
                requestURI = new URI(request.getRequestLine().getUri());
            } catch (URISyntaxException e) {
            }
        }
        String path = requestURI != null ? requestURI.getPath() : null;
        String hostName = targetHost.getHostName();
        int port = targetHost.getPort();
        if (port < 0) {
            port = route2.getTargetHost().getPort();
        }
        int i = port >= 0 ? port : 0;
        if (TextUtils.isEmpty(path)) {
            path = MqttTopic.TOPIC_LEVEL_SEPARATOR;
        }
        CookieOrigin cookieOrigin = new CookieOrigin(hostName, i, path, route2.isSecure());
        CookieSpecProvider provider = registry.lookup(policy);
        if (provider == null) {
            if (this.log.isDebugEnabled()) {
                this.log.debug("Unsupported cookie policy: " + policy);
                return;
            }
            return;
        }
        CookieSpec cookieSpec = provider.create(clientContext);
        List<Cookie> cookies = cookieStore.getCookies();
        List<Cookie> matchedCookies = new ArrayList<>();
        Date now = new Date();
        boolean expired = false;
        for (Cookie cookie : cookies) {
            CookieSpecProvider provider2 = provider;
            HttpClientContext clientContext2 = clientContext;
            Date now2 = now;
            List<Cookie> cookies2 = cookies;
            if (!cookie.isExpired(now2)) {
                if (!cookieSpec.match(cookie, cookieOrigin)) {
                    route = route2;
                    config = config2;
                } else {
                    route = route2;
                    if (!this.log.isDebugEnabled()) {
                        config = config2;
                    } else {
                        config = config2;
                        this.log.debug("Cookie " + cookie + " match " + cookieOrigin);
                    }
                    matchedCookies.add(cookie);
                }
            } else {
                route = route2;
                config = config2;
                if (this.log.isDebugEnabled()) {
                    this.log.debug("Cookie " + cookie + " expired");
                }
                expired = true;
            }
            route2 = route;
            provider = provider2;
            cookies = cookies2;
            config2 = config;
            now = now2;
            clientContext = clientContext2;
        }
        Date now3 = now;
        if (expired) {
            cookieStore.clearExpired(now3);
        }
        if (!matchedCookies.isEmpty()) {
            List<Header> headers = cookieSpec.formatCookies(matchedCookies);
            Iterator i$ = headers.iterator();
            while (i$.hasNext()) {
                request.addHeader(i$.next());
            }
        }
        int ver = cookieSpec.getVersion();
        if (ver > 0 && (header = cookieSpec.getVersionHeader()) != null) {
            request.addHeader(header);
        }
        context.setAttribute("http.cookie-spec", cookieSpec);
        context.setAttribute("http.cookie-origin", cookieOrigin);
    }
}
