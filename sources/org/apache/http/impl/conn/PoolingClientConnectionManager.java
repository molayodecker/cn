package org.apache.http.impl.conn;

import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogConfigurationException;
import org.apache.commons.logging.LogFactory;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.ClientConnectionOperator;
import org.apache.http.conn.ClientConnectionRequest;
import org.apache.http.conn.ConnectionPoolTimeoutException;
import org.apache.http.conn.DnsResolver;
import org.apache.http.conn.ManagedClientConnection;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.pool.ConnPoolControl;
import org.apache.http.pool.PoolStats;
import org.apache.http.util.Args;
import org.apache.http.util.Asserts;

@Deprecated
/* loaded from: classes3.dex */
public class PoolingClientConnectionManager implements ClientConnectionManager, ConnPoolControl<HttpRoute> {
    private final DnsResolver dnsResolver;
    private final Log log;
    private final ClientConnectionOperator operator;
    private final HttpConnPool pool;
    private final SchemeRegistry schemeRegistry;

    public PoolingClientConnectionManager(SchemeRegistry schreg) {
        this(schreg, -1L, TimeUnit.MILLISECONDS);
    }

    public PoolingClientConnectionManager(SchemeRegistry schreg, DnsResolver dnsResolver) {
        this(schreg, -1L, TimeUnit.MILLISECONDS, dnsResolver);
    }

    public PoolingClientConnectionManager() {
        this(SchemeRegistryFactory.createDefault());
    }

    public PoolingClientConnectionManager(SchemeRegistry schemeRegistry, long timeToLive, TimeUnit tunit) {
        this(schemeRegistry, timeToLive, tunit, new SystemDefaultDnsResolver());
    }

    public PoolingClientConnectionManager(SchemeRegistry schemeRegistry, long timeToLive, TimeUnit tunit, DnsResolver dnsResolver) throws LogConfigurationException {
        Log log = LogFactory.getLog(getClass());
        this.log = log;
        Args.notNull(schemeRegistry, "Scheme registry");
        Args.notNull(dnsResolver, "DNS resolver");
        this.schemeRegistry = schemeRegistry;
        this.dnsResolver = dnsResolver;
        ClientConnectionOperator clientConnectionOperatorCreateConnectionOperator = createConnectionOperator(schemeRegistry);
        this.operator = clientConnectionOperatorCreateConnectionOperator;
        this.pool = new HttpConnPool(log, clientConnectionOperatorCreateConnectionOperator, 2, 20, timeToLive, tunit);
    }

    protected void finalize() throws Throwable {
        try {
            shutdown();
        } finally {
            super.finalize();
        }
    }

    protected ClientConnectionOperator createConnectionOperator(SchemeRegistry schreg) {
        return new DefaultClientConnectionOperator(schreg, this.dnsResolver);
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public SchemeRegistry getSchemeRegistry() {
        return this.schemeRegistry;
    }

    private String format(HttpRoute route, Object state) {
        StringBuilder buf = new StringBuilder();
        buf.append("[route: ");
        buf.append(route);
        buf.append("]");
        if (state != null) {
            buf.append("[state: ");
            buf.append(state);
            buf.append("]");
        }
        return buf.toString();
    }

    private String formatStats(HttpRoute route) {
        StringBuilder buf = new StringBuilder();
        PoolStats totals = this.pool.getTotalStats();
        PoolStats stats = this.pool.getStats(route);
        buf.append("[total kept alive: ");
        buf.append(totals.getAvailable());
        buf.append("; ");
        buf.append("route allocated: ");
        buf.append(stats.getLeased() + stats.getAvailable());
        buf.append(" of ");
        buf.append(stats.getMax());
        buf.append("; ");
        buf.append("total allocated: ");
        buf.append(totals.getLeased() + totals.getAvailable());
        buf.append(" of ");
        buf.append(totals.getMax());
        buf.append("]");
        return buf.toString();
    }

    private String format(HttpPoolEntry entry) {
        StringBuilder buf = new StringBuilder();
        buf.append("[id: ");
        buf.append(entry.getId());
        buf.append("]");
        buf.append("[route: ");
        buf.append(entry.getRoute());
        buf.append("]");
        Object state = entry.getState();
        if (state != null) {
            buf.append("[state: ");
            buf.append(state);
            buf.append("]");
        }
        return buf.toString();
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public ClientConnectionRequest requestConnection(HttpRoute route, Object state) {
        Args.notNull(route, "HTTP route");
        if (this.log.isDebugEnabled()) {
            this.log.debug("Connection request: " + format(route, state) + formatStats(route));
        }
        final Future<HttpPoolEntry> future = this.pool.lease(route, state);
        return new ClientConnectionRequest() { // from class: org.apache.http.impl.conn.PoolingClientConnectionManager.1
            @Override // org.apache.http.conn.ClientConnectionRequest
            public void abortRequest() {
                future.cancel(true);
            }

            @Override // org.apache.http.conn.ClientConnectionRequest
            public ManagedClientConnection getConnection(long timeout, TimeUnit tunit) throws InterruptedException, ConnectionPoolTimeoutException {
                return PoolingClientConnectionManager.this.leaseConnection(future, timeout, tunit);
            }
        };
    }

    ManagedClientConnection leaseConnection(Future<HttpPoolEntry> future, long timeout, TimeUnit tunit) throws ExecutionException, InterruptedException, ConnectionPoolTimeoutException, TimeoutException {
        try {
            HttpPoolEntry entry = future.get(timeout, tunit);
            if (entry != null) {
                try {
                    if (!future.isCancelled()) {
                        Asserts.check(entry.getConnection() != null, "Pool entry with no connection");
                        if (this.log.isDebugEnabled()) {
                            this.log.debug("Connection leased: " + format(entry) + formatStats(entry.getRoute()));
                        }
                        return new ManagedClientConnectionImpl(this, this.operator, entry);
                    }
                } catch (ExecutionException e) {
                    ex = e;
                    Throwable cause = ex.getCause();
                    if (cause == null) {
                        cause = ex;
                    }
                    this.log.error("Unexpected exception leasing connection from pool", cause);
                    throw new InterruptedException();
                } catch (TimeoutException e2) {
                    throw new ConnectionPoolTimeoutException("Timeout waiting for connection from pool");
                }
            }
            throw new InterruptedException();
        } catch (ExecutionException e3) {
            ex = e3;
        } catch (TimeoutException e4) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:24:0x0047  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00ae A[Catch: all -> 0x00e2, TryCatch #0 {, blocks: (B:8:0x0019, B:10:0x001f, B:34:0x009c, B:36:0x00ae, B:37:0x00d5, B:40:0x00d8, B:41:0x00e1, B:12:0x0021, B:14:0x0027, B:16:0x002d, B:19:0x0032, B:21:0x003a, B:22:0x0041, B:27:0x004d, B:31:0x005e, B:33:0x007a, B:26:0x004b), top: B:45:0x0019, inners: #1 }] */
    @Override // org.apache.http.conn.ClientConnectionManager
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void releaseConnection(org.apache.http.conn.ManagedClientConnection r7, long r8, java.util.concurrent.TimeUnit r10) {
        /*
            r6 = this;
            boolean r0 = r7 instanceof org.apache.http.impl.conn.ManagedClientConnectionImpl
            java.lang.String r1 = "Connection class mismatch, connection not obtained from this manager"
            org.apache.http.util.Args.check(r0, r1)
            r0 = r7
            org.apache.http.impl.conn.ManagedClientConnectionImpl r0 = (org.apache.http.impl.conn.ManagedClientConnectionImpl) r0
            org.apache.http.conn.ClientConnectionManager r1 = r0.getManager()
            if (r1 != r6) goto L12
            r1 = 1
            goto L13
        L12:
            r1 = 0
        L13:
            java.lang.String r2 = "Connection not obtained from this manager"
            org.apache.http.util.Asserts.check(r1, r2)
            monitor-enter(r0)
            org.apache.http.impl.conn.HttpPoolEntry r1 = r0.detach()     // Catch: java.lang.Throwable -> Le2
            if (r1 != 0) goto L21
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Le2
            return
        L21:
            boolean r2 = r0.isOpen()     // Catch: java.lang.Throwable -> Ld7
            if (r2 == 0) goto L41
            boolean r2 = r0.isMarkedReusable()     // Catch: java.lang.Throwable -> Ld7
            if (r2 != 0) goto L41
            r0.shutdown()     // Catch: java.io.IOException -> L31 java.lang.Throwable -> Ld7
            goto L41
        L31:
            r2 = move-exception
            org.apache.commons.logging.Log r3 = r6.log     // Catch: java.lang.Throwable -> Ld7
            boolean r3 = r3.isDebugEnabled()     // Catch: java.lang.Throwable -> Ld7
            if (r3 == 0) goto L41
            org.apache.commons.logging.Log r3 = r6.log     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r4 = "I/O exception shutting down released connection"
            r3.debug(r4, r2)     // Catch: java.lang.Throwable -> Ld7
        L41:
            boolean r2 = r0.isMarkedReusable()     // Catch: java.lang.Throwable -> Ld7
            if (r2 == 0) goto L9c
            if (r10 == 0) goto L4b
            r2 = r10
            goto L4d
        L4b:
            java.util.concurrent.TimeUnit r2 = java.util.concurrent.TimeUnit.MILLISECONDS     // Catch: java.lang.Throwable -> Ld7
        L4d:
            r1.updateExpiry(r8, r2)     // Catch: java.lang.Throwable -> Ld7
            org.apache.commons.logging.Log r2 = r6.log     // Catch: java.lang.Throwable -> Ld7
            boolean r2 = r2.isDebugEnabled()     // Catch: java.lang.Throwable -> Ld7
            if (r2 == 0) goto L9c
            r2 = 0
            int r4 = (r8 > r2 ? 1 : (r8 == r2 ? 0 : -1))
            if (r4 <= 0) goto L78
            java.lang.StringBuilder r2 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Ld7
            r2.<init>()     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r3 = "for "
            r2.append(r3)     // Catch: java.lang.Throwable -> Ld7
            r2.append(r8)     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r3 = " "
            r2.append(r3)     // Catch: java.lang.Throwable -> Ld7
            r2.append(r10)     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r2 = r2.toString()     // Catch: java.lang.Throwable -> Ld7
            goto L7a
        L78:
            java.lang.String r2 = "indefinitely"
        L7a:
            org.apache.commons.logging.Log r3 = r6.log     // Catch: java.lang.Throwable -> Ld7
            java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Ld7
            r4.<init>()     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r5 = "Connection "
            r4.append(r5)     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r5 = r6.format(r1)     // Catch: java.lang.Throwable -> Ld7
            r4.append(r5)     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r5 = " can be kept alive "
            r4.append(r5)     // Catch: java.lang.Throwable -> Ld7
            r4.append(r2)     // Catch: java.lang.Throwable -> Ld7
            java.lang.String r4 = r4.toString()     // Catch: java.lang.Throwable -> Ld7
            r3.debug(r4)     // Catch: java.lang.Throwable -> Ld7
        L9c:
            org.apache.http.impl.conn.HttpConnPool r2 = r6.pool     // Catch: java.lang.Throwable -> Le2
            boolean r3 = r0.isMarkedReusable()     // Catch: java.lang.Throwable -> Le2
            r2.release(r1, r3)     // Catch: java.lang.Throwable -> Le2
            org.apache.commons.logging.Log r2 = r6.log     // Catch: java.lang.Throwable -> Le2
            boolean r2 = r2.isDebugEnabled()     // Catch: java.lang.Throwable -> Le2
            if (r2 == 0) goto Ld5
            org.apache.commons.logging.Log r2 = r6.log     // Catch: java.lang.Throwable -> Le2
            java.lang.StringBuilder r3 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Le2
            r3.<init>()     // Catch: java.lang.Throwable -> Le2
            java.lang.String r4 = "Connection released: "
            r3.append(r4)     // Catch: java.lang.Throwable -> Le2
            java.lang.String r4 = r6.format(r1)     // Catch: java.lang.Throwable -> Le2
            r3.append(r4)     // Catch: java.lang.Throwable -> Le2
            java.lang.Object r4 = r1.getRoute()     // Catch: java.lang.Throwable -> Le2
            org.apache.http.conn.routing.HttpRoute r4 = (org.apache.http.conn.routing.HttpRoute) r4     // Catch: java.lang.Throwable -> Le2
            java.lang.String r4 = r6.formatStats(r4)     // Catch: java.lang.Throwable -> Le2
            r3.append(r4)     // Catch: java.lang.Throwable -> Le2
            java.lang.String r3 = r3.toString()     // Catch: java.lang.Throwable -> Le2
            r2.debug(r3)     // Catch: java.lang.Throwable -> Le2
        Ld5:
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Le2
            return
        Ld7:
            r2 = move-exception
            org.apache.http.impl.conn.HttpConnPool r3 = r6.pool     // Catch: java.lang.Throwable -> Le2
            boolean r4 = r0.isMarkedReusable()     // Catch: java.lang.Throwable -> Le2
            r3.release(r1, r4)     // Catch: java.lang.Throwable -> Le2
            throw r2     // Catch: java.lang.Throwable -> Le2
        Le2:
            r1 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Le2
            throw r1
        */
        throw new UnsupportedOperationException("Method not decompiled: org.apache.http.impl.conn.PoolingClientConnectionManager.releaseConnection(org.apache.http.conn.ManagedClientConnection, long, java.util.concurrent.TimeUnit):void");
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void shutdown() {
        this.log.debug("Connection manager is shutting down");
        try {
            this.pool.shutdown();
        } catch (IOException ex) {
            this.log.debug("I/O exception shutting down connection manager", ex);
        }
        this.log.debug("Connection manager shut down");
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void closeIdleConnections(long idleTimeout, TimeUnit tunit) {
        if (this.log.isDebugEnabled()) {
            this.log.debug("Closing connections idle longer than " + idleTimeout + " " + tunit);
        }
        this.pool.closeIdle(idleTimeout, tunit);
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void closeExpiredConnections() {
        this.log.debug("Closing expired connections");
        this.pool.closeExpired();
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public int getMaxTotal() {
        return this.pool.getMaxTotal();
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public void setMaxTotal(int max) {
        this.pool.setMaxTotal(max);
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public int getDefaultMaxPerRoute() {
        return this.pool.getDefaultMaxPerRoute();
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public void setDefaultMaxPerRoute(int max) {
        this.pool.setDefaultMaxPerRoute(max);
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public int getMaxPerRoute(HttpRoute route) {
        return this.pool.getMaxPerRoute(route);
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public void setMaxPerRoute(HttpRoute route, int max) {
        this.pool.setMaxPerRoute(route, max);
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public PoolStats getTotalStats() {
        return this.pool.getTotalStats();
    }

    @Override // org.apache.http.pool.ConnPoolControl
    public PoolStats getStats(HttpRoute route) {
        return this.pool.getStats(route);
    }
}
