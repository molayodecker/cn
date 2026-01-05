package org.apache.http.impl.client;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.TimeUnit;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.ConnectionReuseStrategy;
import org.apache.http.HttpEntity;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.NoHttpResponseException;
import org.apache.http.ProtocolException;
import org.apache.http.ProtocolVersion;
import org.apache.http.auth.AuthProtocolState;
import org.apache.http.auth.AuthScheme;
import org.apache.http.auth.AuthState;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.AuthenticationHandler;
import org.apache.http.client.AuthenticationStrategy;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.NonRepeatableRequestException;
import org.apache.http.client.RedirectException;
import org.apache.http.client.RedirectHandler;
import org.apache.http.client.RedirectStrategy;
import org.apache.http.client.RequestDirector;
import org.apache.http.client.UserTokenHandler;
import org.apache.http.client.methods.AbortableHttpRequest;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.client.params.HttpClientParams;
import org.apache.http.client.utils.URIUtils;
import org.apache.http.conn.BasicManagedEntity;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.ClientConnectionRequest;
import org.apache.http.conn.ConnectionKeepAliveStrategy;
import org.apache.http.conn.ManagedClientConnection;
import org.apache.http.conn.routing.BasicRouteDirector;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.conn.routing.HttpRouteDirector;
import org.apache.http.conn.routing.HttpRoutePlanner;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.entity.BufferedHttpEntity;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.conn.ConnectionShutdownException;
import org.apache.http.message.BasicHttpRequest;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;
import org.apache.http.params.HttpProtocolParams;
import org.apache.http.protocol.ExecutionContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpProcessor;
import org.apache.http.protocol.HttpRequestExecutor;
import org.apache.http.util.Args;
import org.apache.http.util.EntityUtils;

@Deprecated
/* loaded from: classes3.dex */
public class DefaultRequestDirector implements RequestDirector {
    private final HttpAuthenticator authenticator;
    protected final ClientConnectionManager connManager;
    private int execCount;
    protected final HttpProcessor httpProcessor;
    protected final ConnectionKeepAliveStrategy keepAliveStrategy;
    private final Log log;
    protected ManagedClientConnection managedConn;
    private final int maxRedirects;
    protected final HttpParams params;

    @Deprecated
    protected final AuthenticationHandler proxyAuthHandler;
    protected final AuthState proxyAuthState;
    protected final AuthenticationStrategy proxyAuthStrategy;
    private int redirectCount;

    @Deprecated
    protected final RedirectHandler redirectHandler;
    protected final RedirectStrategy redirectStrategy;
    protected final HttpRequestExecutor requestExec;
    protected final HttpRequestRetryHandler retryHandler;
    protected final ConnectionReuseStrategy reuseStrategy;
    protected final HttpRoutePlanner routePlanner;

    @Deprecated
    protected final AuthenticationHandler targetAuthHandler;
    protected final AuthState targetAuthState;
    protected final AuthenticationStrategy targetAuthStrategy;
    protected final UserTokenHandler userTokenHandler;
    private HttpHost virtualHost;

    @Deprecated
    public DefaultRequestDirector(HttpRequestExecutor requestExec, ClientConnectionManager conman, ConnectionReuseStrategy reustrat, ConnectionKeepAliveStrategy kastrat, HttpRoutePlanner rouplan, HttpProcessor httpProcessor, HttpRequestRetryHandler retryHandler, RedirectHandler redirectHandler, AuthenticationHandler targetAuthHandler, AuthenticationHandler proxyAuthHandler, UserTokenHandler userTokenHandler, HttpParams params) {
        this(LogFactory.getLog(DefaultRequestDirector.class), requestExec, conman, reustrat, kastrat, rouplan, httpProcessor, retryHandler, new DefaultRedirectStrategyAdaptor(redirectHandler), new AuthenticationStrategyAdaptor(targetAuthHandler), new AuthenticationStrategyAdaptor(proxyAuthHandler), userTokenHandler, params);
    }

    @Deprecated
    public DefaultRequestDirector(Log log, HttpRequestExecutor requestExec, ClientConnectionManager conman, ConnectionReuseStrategy reustrat, ConnectionKeepAliveStrategy kastrat, HttpRoutePlanner rouplan, HttpProcessor httpProcessor, HttpRequestRetryHandler retryHandler, RedirectStrategy redirectStrategy, AuthenticationHandler targetAuthHandler, AuthenticationHandler proxyAuthHandler, UserTokenHandler userTokenHandler, HttpParams params) {
        this(LogFactory.getLog(DefaultRequestDirector.class), requestExec, conman, reustrat, kastrat, rouplan, httpProcessor, retryHandler, redirectStrategy, new AuthenticationStrategyAdaptor(targetAuthHandler), new AuthenticationStrategyAdaptor(proxyAuthHandler), userTokenHandler, params);
    }

    public DefaultRequestDirector(Log log, HttpRequestExecutor requestExec, ClientConnectionManager conman, ConnectionReuseStrategy reustrat, ConnectionKeepAliveStrategy kastrat, HttpRoutePlanner rouplan, HttpProcessor httpProcessor, HttpRequestRetryHandler retryHandler, RedirectStrategy redirectStrategy, AuthenticationStrategy targetAuthStrategy, AuthenticationStrategy proxyAuthStrategy, UserTokenHandler userTokenHandler, HttpParams params) {
        Args.notNull(log, "Log");
        Args.notNull(requestExec, "Request executor");
        Args.notNull(conman, "Client connection manager");
        Args.notNull(reustrat, "Connection reuse strategy");
        Args.notNull(kastrat, "Connection keep alive strategy");
        Args.notNull(rouplan, "Route planner");
        Args.notNull(httpProcessor, "HTTP protocol processor");
        Args.notNull(retryHandler, "HTTP request retry handler");
        Args.notNull(redirectStrategy, "Redirect strategy");
        Args.notNull(targetAuthStrategy, "Target authentication strategy");
        Args.notNull(proxyAuthStrategy, "Proxy authentication strategy");
        Args.notNull(userTokenHandler, "User token handler");
        Args.notNull(params, "HTTP parameters");
        this.log = log;
        this.authenticator = new HttpAuthenticator(log);
        this.requestExec = requestExec;
        this.connManager = conman;
        this.reuseStrategy = reustrat;
        this.keepAliveStrategy = kastrat;
        this.routePlanner = rouplan;
        this.httpProcessor = httpProcessor;
        this.retryHandler = retryHandler;
        this.redirectStrategy = redirectStrategy;
        this.targetAuthStrategy = targetAuthStrategy;
        this.proxyAuthStrategy = proxyAuthStrategy;
        this.userTokenHandler = userTokenHandler;
        this.params = params;
        if (redirectStrategy instanceof DefaultRedirectStrategyAdaptor) {
            this.redirectHandler = ((DefaultRedirectStrategyAdaptor) redirectStrategy).getHandler();
        } else {
            this.redirectHandler = null;
        }
        if (targetAuthStrategy instanceof AuthenticationStrategyAdaptor) {
            this.targetAuthHandler = ((AuthenticationStrategyAdaptor) targetAuthStrategy).getHandler();
        } else {
            this.targetAuthHandler = null;
        }
        if (proxyAuthStrategy instanceof AuthenticationStrategyAdaptor) {
            this.proxyAuthHandler = ((AuthenticationStrategyAdaptor) proxyAuthStrategy).getHandler();
        } else {
            this.proxyAuthHandler = null;
        }
        this.managedConn = null;
        this.execCount = 0;
        this.redirectCount = 0;
        this.targetAuthState = new AuthState();
        this.proxyAuthState = new AuthState();
        this.maxRedirects = params.getIntParameter(ClientPNames.MAX_REDIRECTS, 100);
    }

    private RequestWrapper wrapRequest(HttpRequest request) throws ProtocolException {
        if (request instanceof HttpEntityEnclosingRequest) {
            return new EntityEnclosingRequestWrapper((HttpEntityEnclosingRequest) request);
        }
        return new RequestWrapper(request);
    }

    protected void rewriteRequestURI(RequestWrapper request, HttpRoute route) throws ProtocolException {
        URI uri;
        try {
            URI uri2 = request.getURI();
            if (route.getProxyHost() != null && !route.isTunnelled()) {
                if (!uri2.isAbsolute()) {
                    HttpHost target = route.getTargetHost();
                    uri = URIUtils.rewriteURI(uri2, target, true);
                } else {
                    uri = URIUtils.rewriteURI(uri2);
                }
            } else if (uri2.isAbsolute()) {
                uri = URIUtils.rewriteURI(uri2, null, true);
            } else {
                uri = URIUtils.rewriteURI(uri2);
            }
            request.setURI(uri);
        } catch (URISyntaxException ex) {
            throw new ProtocolException("Invalid URI: " + request.getRequestLine().getUri(), ex);
        }
    }

    @Override // org.apache.http.client.RequestDirector
    public HttpResponse execute(HttpHost targetHost, HttpRequest request, HttpContext context) throws HttpException, IOException {
        HttpException ex;
        RuntimeException ex2;
        ConnectionShutdownException ex3;
        IOException ex4;
        HttpHost target;
        RequestWrapper origWrapper;
        HttpRoute origRoute;
        HttpRequest orig;
        HttpHost target2;
        boolean done;
        long duration;
        String s;
        Log log;
        StringBuilder sb;
        context.setAttribute("http.auth.target-scope", this.targetAuthState);
        context.setAttribute("http.auth.proxy-scope", this.proxyAuthState);
        HttpHost target3 = targetHost;
        HttpRequest orig2 = request;
        RequestWrapper origWrapper2 = wrapRequest(orig2);
        origWrapper2.setParams(this.params);
        HttpRoute origRoute2 = determineRoute(target3, origWrapper2, context);
        HttpHost httpHost = (HttpHost) origWrapper2.getParams().getParameter(ClientPNames.VIRTUAL_HOST);
        this.virtualHost = httpHost;
        if (httpHost != null && httpHost.getPort() == -1) {
            HttpHost host = target3 != null ? target3 : origRoute2.getTargetHost();
            int port = host.getPort();
            if (port != -1) {
                this.virtualHost = new HttpHost(this.virtualHost.getHostName(), port, this.virtualHost.getSchemeName());
            }
        }
        RoutedRequest roureq = new RoutedRequest(origWrapper2, origRoute2);
        boolean reuse = false;
        boolean done2 = false;
        HttpResponse response = null;
        while (!done2) {
            try {
                RequestWrapper wrapper = roureq.getRequest();
                HttpRoute route = roureq.getRoute();
                Object userToken = context.getAttribute("http.user-token");
                if (this.managedConn == null) {
                    try {
                        ClientConnectionRequest connRequest = this.connManager.requestConnection(route, userToken);
                        target = target3;
                        try {
                            if (orig2 instanceof AbortableHttpRequest) {
                                try {
                                    ((AbortableHttpRequest) orig2).setConnectionRequest(connRequest);
                                } catch (IOException e) {
                                    ex4 = e;
                                    abortConnection();
                                    throw ex4;
                                } catch (ConnectionShutdownException e2) {
                                    ex3 = e2;
                                    InterruptedIOException ioex = new InterruptedIOException("Connection has been shut down");
                                    ioex.initCause(ex3);
                                    throw ioex;
                                } catch (RuntimeException e3) {
                                    ex2 = e3;
                                    abortConnection();
                                    throw ex2;
                                } catch (HttpException e4) {
                                    ex = e4;
                                    abortConnection();
                                    throw ex;
                                }
                            }
                            long timeout = HttpClientParams.getConnectionManagerTimeout(this.params);
                            try {
                                origWrapper = origWrapper2;
                                origRoute = origRoute2;
                                try {
                                    try {
                                        this.managedConn = connRequest.getConnection(timeout, TimeUnit.MILLISECONDS);
                                        if (HttpConnectionParams.isStaleCheckingEnabled(this.params) && this.managedConn.isOpen()) {
                                            this.log.debug("Stale connection check");
                                            if (this.managedConn.isStale()) {
                                                this.log.debug("Stale connection detected");
                                                this.managedConn.close();
                                            }
                                        }
                                    } catch (InterruptedException e5) {
                                        Thread.currentThread().interrupt();
                                        throw new InterruptedIOException();
                                    }
                                } catch (IOException e6) {
                                    ex4 = e6;
                                    abortConnection();
                                    throw ex4;
                                } catch (ConnectionShutdownException e7) {
                                    ex3 = e7;
                                    InterruptedIOException ioex2 = new InterruptedIOException("Connection has been shut down");
                                    ioex2.initCause(ex3);
                                    throw ioex2;
                                } catch (RuntimeException e8) {
                                    ex2 = e8;
                                    abortConnection();
                                    throw ex2;
                                } catch (HttpException e9) {
                                    ex = e9;
                                    abortConnection();
                                    throw ex;
                                }
                            } catch (InterruptedException e10) {
                            }
                        } catch (IOException e11) {
                            ex4 = e11;
                        } catch (ConnectionShutdownException e12) {
                            ex3 = e12;
                        } catch (RuntimeException e13) {
                            ex2 = e13;
                        } catch (HttpException e14) {
                            ex = e14;
                        }
                    } catch (IOException e15) {
                        ex4 = e15;
                    } catch (ConnectionShutdownException e16) {
                        ex3 = e16;
                    } catch (RuntimeException e17) {
                        ex2 = e17;
                    } catch (HttpException e18) {
                        ex = e18;
                    }
                } else {
                    target = target3;
                    origWrapper = origWrapper2;
                    origRoute = origRoute2;
                }
                try {
                    if (orig2 instanceof AbortableHttpRequest) {
                        ((AbortableHttpRequest) orig2).setReleaseTrigger(this.managedConn);
                    }
                    try {
                        tryConnect(roureq, context);
                        String userinfo = wrapper.getURI().getUserInfo();
                        if (userinfo != null) {
                            this.targetAuthState.update(new BasicScheme(), new UsernamePasswordCredentials(userinfo));
                        }
                        HttpHost httpHost2 = this.virtualHost;
                        if (httpHost2 != null) {
                            target = httpHost2;
                        } else {
                            URI requestURI = wrapper.getURI();
                            if (requestURI.isAbsolute()) {
                                target = URIUtils.extractHost(requestURI);
                            }
                        }
                        HttpHost target4 = target == null ? route.getTargetHost() : target;
                        try {
                            wrapper.resetHeaders();
                            rewriteRequestURI(wrapper, route);
                            context.setAttribute("http.target_host", target4);
                            context.setAttribute("http.route", route);
                            context.setAttribute("http.connection", this.managedConn);
                            this.requestExec.preProcess(wrapper, this.httpProcessor, context);
                            response = tryExecute(roureq, context);
                            if (response == null) {
                                target3 = target4;
                                origWrapper2 = origWrapper;
                                origRoute2 = origRoute;
                            } else {
                                response.setParams(this.params);
                                this.requestExec.postProcess(response, this.httpProcessor, context);
                                reuse = this.reuseStrategy.keepAlive(response, context);
                                if (reuse) {
                                    long duration2 = this.keepAliveStrategy.getKeepAliveDuration(response, context);
                                    if (this.log.isDebugEnabled()) {
                                        HttpRequest orig3 = orig2;
                                        duration = duration2;
                                        if (duration > 0) {
                                            try {
                                                StringBuilder sb2 = new StringBuilder();
                                                target2 = target4;
                                                try {
                                                    sb2.append("for ");
                                                    sb2.append(duration);
                                                    sb2.append(" ");
                                                    sb2.append(TimeUnit.MILLISECONDS);
                                                    s = sb2.toString();
                                                } catch (IOException e19) {
                                                    ex4 = e19;
                                                    abortConnection();
                                                    throw ex4;
                                                } catch (RuntimeException e20) {
                                                    ex2 = e20;
                                                    abortConnection();
                                                    throw ex2;
                                                } catch (HttpException e21) {
                                                    ex = e21;
                                                    abortConnection();
                                                    throw ex;
                                                } catch (ConnectionShutdownException e22) {
                                                    ex3 = e22;
                                                    InterruptedIOException ioex22 = new InterruptedIOException("Connection has been shut down");
                                                    ioex22.initCause(ex3);
                                                    throw ioex22;
                                                }
                                            } catch (IOException e23) {
                                                ex4 = e23;
                                            } catch (ConnectionShutdownException e24) {
                                                ex3 = e24;
                                            } catch (RuntimeException e25) {
                                                ex2 = e25;
                                            } catch (HttpException e26) {
                                                ex = e26;
                                            }
                                        } else {
                                            target2 = target4;
                                            s = "indefinitely";
                                        }
                                        try {
                                            log = this.log;
                                            orig = orig3;
                                            try {
                                                sb = new StringBuilder();
                                                done = done2;
                                            } catch (IOException e27) {
                                                ex4 = e27;
                                            } catch (ConnectionShutdownException e28) {
                                                ex3 = e28;
                                            } catch (RuntimeException e29) {
                                                ex2 = e29;
                                            } catch (HttpException e30) {
                                                ex = e30;
                                            }
                                        } catch (IOException e31) {
                                            ex4 = e31;
                                        } catch (RuntimeException e32) {
                                            ex2 = e32;
                                        } catch (HttpException e33) {
                                            ex = e33;
                                        } catch (ConnectionShutdownException e34) {
                                            ex3 = e34;
                                        }
                                        try {
                                            sb.append("Connection can be kept alive ");
                                            sb.append(s);
                                            log.debug(sb.toString());
                                        } catch (IOException e35) {
                                            ex4 = e35;
                                            abortConnection();
                                            throw ex4;
                                        } catch (HttpException e36) {
                                            ex = e36;
                                            abortConnection();
                                            throw ex;
                                        } catch (ConnectionShutdownException e37) {
                                            ex3 = e37;
                                            InterruptedIOException ioex222 = new InterruptedIOException("Connection has been shut down");
                                            ioex222.initCause(ex3);
                                            throw ioex222;
                                        } catch (RuntimeException e38) {
                                            ex2 = e38;
                                            abortConnection();
                                            throw ex2;
                                        }
                                    } else {
                                        target2 = target4;
                                        orig = orig2;
                                        done = done2;
                                        duration = duration2;
                                    }
                                    this.managedConn.setIdleDuration(duration, TimeUnit.MILLISECONDS);
                                } else {
                                    orig = orig2;
                                    target2 = target4;
                                    done = done2;
                                }
                                RoutedRequest followup = handleResponse(roureq, response, context);
                                if (followup == null) {
                                    done2 = true;
                                } else {
                                    if (reuse) {
                                        HttpEntity entity = response.getEntity();
                                        EntityUtils.consume(entity);
                                        this.managedConn.markReusable();
                                    } else {
                                        this.managedConn.close();
                                        if (this.proxyAuthState.getState().compareTo(AuthProtocolState.CHALLENGED) > 0 && this.proxyAuthState.getAuthScheme() != null && this.proxyAuthState.getAuthScheme().isConnectionBased()) {
                                            this.log.debug("Resetting proxy auth state");
                                            this.proxyAuthState.reset();
                                        }
                                        if (this.targetAuthState.getState().compareTo(AuthProtocolState.CHALLENGED) > 0 && this.targetAuthState.getAuthScheme() != null && this.targetAuthState.getAuthScheme().isConnectionBased()) {
                                            this.log.debug("Resetting target auth state");
                                            this.targetAuthState.reset();
                                        }
                                    }
                                    if (!followup.getRoute().equals(roureq.getRoute())) {
                                        releaseConnection();
                                    }
                                    roureq = followup;
                                    done2 = done;
                                }
                                try {
                                    if (this.managedConn != null) {
                                        if (userToken == null) {
                                            userToken = this.userTokenHandler.getUserToken(context);
                                            context.setAttribute("http.user-token", userToken);
                                        }
                                        if (userToken != null) {
                                            this.managedConn.setState(userToken);
                                        }
                                    }
                                    target3 = target2;
                                    origWrapper2 = origWrapper;
                                    origRoute2 = origRoute;
                                    orig2 = orig;
                                } catch (IOException e39) {
                                    ex4 = e39;
                                    abortConnection();
                                    throw ex4;
                                } catch (ConnectionShutdownException e40) {
                                    ex3 = e40;
                                    InterruptedIOException ioex2222 = new InterruptedIOException("Connection has been shut down");
                                    ioex2222.initCause(ex3);
                                    throw ioex2222;
                                } catch (RuntimeException e41) {
                                    ex2 = e41;
                                    abortConnection();
                                    throw ex2;
                                } catch (HttpException e42) {
                                    ex = e42;
                                    abortConnection();
                                    throw ex;
                                }
                            }
                        } catch (IOException e43) {
                            ex4 = e43;
                        } catch (RuntimeException e44) {
                            ex2 = e44;
                        } catch (HttpException e45) {
                            ex = e45;
                        } catch (ConnectionShutdownException e46) {
                            ex3 = e46;
                        }
                    } catch (TunnelRefusedException ex5) {
                        if (this.log.isDebugEnabled()) {
                            this.log.debug(ex5.getMessage());
                        }
                        response = ex5.getResponse();
                    }
                } catch (IOException e47) {
                    ex4 = e47;
                } catch (HttpException e48) {
                    ex = e48;
                } catch (ConnectionShutdownException e49) {
                    ex3 = e49;
                } catch (RuntimeException e50) {
                    ex2 = e50;
                }
            } catch (IOException e51) {
                ex4 = e51;
            } catch (ConnectionShutdownException e52) {
                ex3 = e52;
            } catch (RuntimeException e53) {
                ex2 = e53;
            } catch (HttpException e54) {
                ex = e54;
            }
        }
        if (response == null || response.getEntity() == null || !response.getEntity().isStreaming()) {
            if (reuse) {
                this.managedConn.markReusable();
            }
            releaseConnection();
        } else {
            HttpEntity entity2 = response.getEntity();
            response.setEntity(new BasicManagedEntity(entity2, this.managedConn, reuse));
        }
        return response;
    }

    private void tryConnect(RoutedRequest req, HttpContext context) throws HttpException, IOException {
        HttpRoute route = req.getRoute();
        HttpRequest wrapper = req.getRequest();
        int connectCount = 0;
        while (true) {
            context.setAttribute("http.request", wrapper);
            connectCount++;
            try {
                if (!this.managedConn.isOpen()) {
                    this.managedConn.open(route, context, this.params);
                } else {
                    this.managedConn.setSocketTimeout(HttpConnectionParams.getSoTimeout(this.params));
                }
                establishRoute(route, context);
                return;
            } catch (IOException ex) {
                try {
                    this.managedConn.close();
                } catch (IOException e) {
                }
                if (!this.retryHandler.retryRequest(ex, connectCount, context)) {
                    throw ex;
                }
                if (this.log.isInfoEnabled()) {
                    this.log.info("I/O exception (" + ex.getClass().getName() + ") caught when connecting to " + route + ": " + ex.getMessage());
                    if (this.log.isDebugEnabled()) {
                        this.log.debug(ex.getMessage(), ex);
                    }
                    this.log.info("Retrying connect to " + route);
                }
            }
        }
    }

    private HttpResponse tryExecute(RoutedRequest req, HttpContext context) throws HttpException, IOException {
        RequestWrapper wrapper = req.getRequest();
        HttpRoute route = req.getRoute();
        Exception retryReason = null;
        while (true) {
            this.execCount++;
            wrapper.incrementExecCount();
            if (!wrapper.isRepeatable()) {
                this.log.debug("Cannot retry non-repeatable request");
                if (retryReason != null) {
                    throw new NonRepeatableRequestException("Cannot retry request with a non-repeatable request entity.  The cause lists the reason the original request failed.", retryReason);
                }
                throw new NonRepeatableRequestException("Cannot retry request with a non-repeatable request entity.");
            }
            try {
                if (!this.managedConn.isOpen()) {
                    if (!route.isTunnelled()) {
                        this.log.debug("Reopening the direct connection.");
                        this.managedConn.open(route, context, this.params);
                    } else {
                        this.log.debug("Proxied connection. Need to start over.");
                        return null;
                    }
                }
                if (this.log.isDebugEnabled()) {
                    this.log.debug("Attempt " + this.execCount + " to execute request");
                }
                HttpResponse response = this.requestExec.execute(wrapper, this.managedConn, context);
                return response;
            } catch (IOException ex) {
                this.log.debug("Closing the connection.");
                try {
                    this.managedConn.close();
                } catch (IOException e) {
                }
                if (this.retryHandler.retryRequest(ex, wrapper.getExecCount(), context)) {
                    if (this.log.isInfoEnabled()) {
                        this.log.info("I/O exception (" + ex.getClass().getName() + ") caught when processing request to " + route + ": " + ex.getMessage());
                    }
                    if (this.log.isDebugEnabled()) {
                        this.log.debug(ex.getMessage(), ex);
                    }
                    if (this.log.isInfoEnabled()) {
                        this.log.info("Retrying request to " + route);
                    }
                    retryReason = ex;
                } else {
                    if (!(ex instanceof NoHttpResponseException)) {
                        throw ex;
                    }
                    NoHttpResponseException updatedex = new NoHttpResponseException(route.getTargetHost().toHostString() + " failed to respond");
                    updatedex.setStackTrace(ex.getStackTrace());
                    throw updatedex;
                }
            }
        }
    }

    protected void releaseConnection() {
        try {
            this.managedConn.releaseConnection();
        } catch (IOException ignored) {
            this.log.debug("IOException releasing connection", ignored);
        }
        this.managedConn = null;
    }

    protected HttpRoute determineRoute(HttpHost targetHost, HttpRequest request, HttpContext context) throws HttpException {
        return this.routePlanner.determineRoute(targetHost != null ? targetHost : (HttpHost) request.getParams().getParameter(ClientPNames.DEFAULT_HOST), request, context);
    }

    protected void establishRoute(HttpRoute route, HttpContext context) throws HttpException, IOException {
        int step;
        HttpRouteDirector rowdy = new BasicRouteDirector();
        do {
            HttpRoute fact = this.managedConn.getRoute();
            step = rowdy.nextStep(route, fact);
            switch (step) {
                case -1:
                    throw new HttpException("Unable to establish route: planned = " + route + "; current = " + fact);
                case 0:
                    break;
                case 1:
                case 2:
                    this.managedConn.open(route, context, this.params);
                    break;
                case 3:
                    boolean secure = createTunnelToTarget(route, context);
                    this.log.debug("Tunnel to target created.");
                    this.managedConn.tunnelTarget(secure, this.params);
                    break;
                case 4:
                    int hop = fact.getHopCount() - 1;
                    boolean secure2 = createTunnelToProxy(route, hop, context);
                    this.log.debug("Tunnel to proxy created.");
                    this.managedConn.tunnelProxy(route.getHopTarget(hop), secure2, this.params);
                    break;
                case 5:
                    this.managedConn.layerProtocol(context, this.params);
                    break;
                default:
                    throw new IllegalStateException("Unknown step indicator " + step + " from RouteDirector.");
            }
        } while (step > 0);
    }

    protected boolean createTunnelToTarget(HttpRoute route, HttpContext context) throws HttpException, IOException {
        HttpResponse response;
        HttpHost proxy = route.getProxyHost();
        HttpHost target = route.getTargetHost();
        while (true) {
            if (!this.managedConn.isOpen()) {
                this.managedConn.open(route, context, this.params);
            }
            HttpRequest connect = createConnectRequest(route, context);
            connect.setParams(this.params);
            context.setAttribute("http.target_host", target);
            context.setAttribute("http.route", route);
            context.setAttribute(ExecutionContext.HTTP_PROXY_HOST, proxy);
            context.setAttribute("http.connection", this.managedConn);
            context.setAttribute("http.request", connect);
            this.requestExec.preProcess(connect, this.httpProcessor, context);
            response = this.requestExec.execute(connect, this.managedConn, context);
            response.setParams(this.params);
            this.requestExec.postProcess(response, this.httpProcessor, context);
            int status = response.getStatusLine().getStatusCode();
            if (status < 200) {
                throw new HttpException("Unexpected response to CONNECT request: " + response.getStatusLine());
            }
            if (HttpClientParams.isAuthenticating(this.params)) {
                if (!this.authenticator.isAuthenticationRequested(proxy, response, this.proxyAuthStrategy, this.proxyAuthState, context) || !this.authenticator.authenticate(proxy, response, this.proxyAuthStrategy, this.proxyAuthState, context)) {
                    break;
                }
                if (this.reuseStrategy.keepAlive(response, context)) {
                    this.log.debug("Connection kept alive");
                    EntityUtils.consume(response.getEntity());
                } else {
                    this.managedConn.close();
                }
            }
        }
        int status2 = response.getStatusLine().getStatusCode();
        if (status2 > 299) {
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                response.setEntity(new BufferedHttpEntity(entity));
            }
            this.managedConn.close();
            throw new TunnelRefusedException("CONNECT refused by proxy: " + response.getStatusLine(), response);
        }
        this.managedConn.markReusable();
        return false;
    }

    protected boolean createTunnelToProxy(HttpRoute route, int hop, HttpContext context) throws HttpException, IOException {
        throw new HttpException("Proxy chains are not supported.");
    }

    protected HttpRequest createConnectRequest(HttpRoute route, HttpContext context) {
        HttpHost target = route.getTargetHost();
        String host = target.getHostName();
        int port = target.getPort();
        if (port < 0) {
            Scheme scheme = this.connManager.getSchemeRegistry().getScheme(target.getSchemeName());
            port = scheme.getDefaultPort();
        }
        StringBuilder buffer = new StringBuilder(host.length() + 6);
        buffer.append(host);
        buffer.append(':');
        buffer.append(Integer.toString(port));
        String authority = buffer.toString();
        ProtocolVersion ver = HttpProtocolParams.getVersion(this.params);
        HttpRequest req = new BasicHttpRequest("CONNECT", authority, ver);
        return req;
    }

    protected RoutedRequest handleResponse(RoutedRequest roureq, HttpResponse response, HttpContext context) throws HttpException, NumberFormatException, IOException {
        HttpHost target;
        HttpHost proxy;
        HttpRoute route = roureq.getRoute();
        RequestWrapper request = roureq.getRequest();
        HttpParams params = request.getParams();
        if (HttpClientParams.isAuthenticating(params)) {
            HttpHost target2 = (HttpHost) context.getAttribute("http.target_host");
            if (target2 == null) {
                target2 = route.getTargetHost();
            }
            if (target2.getPort() >= 0) {
                target = target2;
            } else {
                Scheme scheme = this.connManager.getSchemeRegistry().getScheme(target2);
                target = new HttpHost(target2.getHostName(), scheme.getDefaultPort(), target2.getSchemeName());
            }
            boolean targetAuthRequested = this.authenticator.isAuthenticationRequested(target, response, this.targetAuthStrategy, this.targetAuthState, context);
            HttpHost proxy2 = route.getProxyHost();
            if (proxy2 != null) {
                proxy = proxy2;
            } else {
                proxy = route.getTargetHost();
            }
            boolean proxyAuthRequested = this.authenticator.isAuthenticationRequested(proxy, response, this.proxyAuthStrategy, this.proxyAuthState, context);
            if (targetAuthRequested) {
                if (this.authenticator.authenticate(target, response, this.targetAuthStrategy, this.targetAuthState, context)) {
                    return roureq;
                }
            }
            if (proxyAuthRequested) {
                if (this.authenticator.authenticate(proxy, response, this.proxyAuthStrategy, this.proxyAuthState, context)) {
                    return roureq;
                }
            }
        }
        if (!HttpClientParams.isRedirecting(params) || !this.redirectStrategy.isRedirected(request, response, context)) {
            return null;
        }
        int i = this.redirectCount;
        if (i < this.maxRedirects) {
            this.redirectCount = i + 1;
            this.virtualHost = null;
            HttpUriRequest redirect = this.redirectStrategy.getRedirect(request, response, context);
            HttpRequest orig = request.getOriginal();
            redirect.setHeaders(orig.getAllHeaders());
            URI uri = redirect.getURI();
            HttpHost newTarget = URIUtils.extractHost(uri);
            if (newTarget == null) {
                throw new ProtocolException("Redirect URI does not specify a valid host name: " + uri);
            }
            if (!route.getTargetHost().equals(newTarget)) {
                this.log.debug("Resetting target auth state");
                this.targetAuthState.reset();
                AuthScheme authScheme = this.proxyAuthState.getAuthScheme();
                if (authScheme != null && authScheme.isConnectionBased()) {
                    this.log.debug("Resetting proxy auth state");
                    this.proxyAuthState.reset();
                }
            }
            RequestWrapper wrapper = wrapRequest(redirect);
            wrapper.setParams(params);
            HttpRoute newRoute = determineRoute(newTarget, wrapper, context);
            RoutedRequest newRequest = new RoutedRequest(wrapper, newRoute);
            if (this.log.isDebugEnabled()) {
                this.log.debug("Redirecting to '" + uri + "' via " + newRoute);
            }
            return newRequest;
        }
        throw new RedirectException("Maximum redirects (" + this.maxRedirects + ") exceeded");
    }

    private void abortConnection() {
        ManagedClientConnection mcc = this.managedConn;
        if (mcc != null) {
            this.managedConn = null;
            try {
                mcc.abortConnection();
            } catch (IOException ex) {
                if (this.log.isDebugEnabled()) {
                    this.log.debug(ex.getMessage(), ex);
                }
            }
            try {
                mcc.releaseConnection();
            } catch (IOException ignored) {
                this.log.debug("Error releasing connection", ignored);
            }
        }
    }
}
