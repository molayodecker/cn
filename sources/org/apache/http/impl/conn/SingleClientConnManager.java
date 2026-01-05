package org.apache.http.impl.conn;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.ClientConnectionOperator;
import org.apache.http.conn.ClientConnectionRequest;
import org.apache.http.conn.ManagedClientConnection;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.params.HttpParams;
import org.apache.http.util.Args;
import org.apache.http.util.Asserts;

@Deprecated
/* loaded from: classes3.dex */
public class SingleClientConnManager implements ClientConnectionManager {
    public static final String MISUSE_MESSAGE = "Invalid use of SingleClientConnManager: connection still allocated.\nMake sure to release the connection before allocating another one.";
    protected final boolean alwaysShutDown;
    protected final ClientConnectionOperator connOperator;
    protected volatile long connectionExpiresTime;
    protected volatile boolean isShutDown;
    protected volatile long lastReleaseTime;
    private final Log log;
    protected volatile ConnAdapter managedConn;
    protected final SchemeRegistry schemeRegistry;
    protected volatile PoolEntry uniquePoolEntry;

    @Deprecated
    public SingleClientConnManager(HttpParams params, SchemeRegistry schreg) {
        this(schreg);
    }

    public SingleClientConnManager(SchemeRegistry schreg) {
        this.log = LogFactory.getLog(getClass());
        Args.notNull(schreg, "Scheme registry");
        this.schemeRegistry = schreg;
        this.connOperator = createConnectionOperator(schreg);
        this.uniquePoolEntry = new PoolEntry();
        this.managedConn = null;
        this.lastReleaseTime = -1L;
        this.alwaysShutDown = false;
        this.isShutDown = false;
    }

    public SingleClientConnManager() {
        this(SchemeRegistryFactory.createDefault());
    }

    protected void finalize() throws Throwable {
        try {
            shutdown();
        } finally {
            super.finalize();
        }
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public SchemeRegistry getSchemeRegistry() {
        return this.schemeRegistry;
    }

    protected ClientConnectionOperator createConnectionOperator(SchemeRegistry schreg) {
        return new DefaultClientConnectionOperator(schreg);
    }

    protected final void assertStillUp() throws IllegalStateException {
        Asserts.check(!this.isShutDown, "Manager is shut down");
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public final ClientConnectionRequest requestConnection(final HttpRoute route, final Object state) {
        return new ClientConnectionRequest() { // from class: org.apache.http.impl.conn.SingleClientConnManager.1
            @Override // org.apache.http.conn.ClientConnectionRequest
            public void abortRequest() {
            }

            @Override // org.apache.http.conn.ClientConnectionRequest
            public ManagedClientConnection getConnection(long timeout, TimeUnit tunit) {
                return SingleClientConnManager.this.getConnection(route, state);
            }
        };
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x006c A[Catch: all -> 0x0080, TryCatch #0 {, blocks: (B:6:0x0027, B:10:0x0030, B:12:0x0044, B:14:0x004a, B:22:0x005c, B:25:0x0063, B:27:0x006c, B:28:0x0073, B:29:0x007e), top: B:34:0x0027, inners: #1 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public org.apache.http.conn.ManagedClientConnection getConnection(org.apache.http.conn.routing.HttpRoute r7, java.lang.Object r8) throws java.lang.IllegalStateException {
        /*
            r6 = this;
            java.lang.String r0 = "Route"
            org.apache.http.util.Args.notNull(r7, r0)
            r6.assertStillUp()
            org.apache.commons.logging.Log r0 = r6.log
            boolean r0 = r0.isDebugEnabled()
            if (r0 == 0) goto L26
            org.apache.commons.logging.Log r0 = r6.log
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r1.<init>()
            java.lang.String r2 = "Get connection for route "
            r1.append(r2)
            r1.append(r7)
            java.lang.String r1 = r1.toString()
            r0.debug(r1)
        L26:
            monitor-enter(r6)
            org.apache.http.impl.conn.SingleClientConnManager$ConnAdapter r0 = r6.managedConn     // Catch: java.lang.Throwable -> L80
            r1 = 1
            r2 = 0
            if (r0 != 0) goto L2f
            r0 = 1
            goto L30
        L2f:
            r0 = 0
        L30:
            java.lang.String r3 = "Invalid use of SingleClientConnManager: connection still allocated.\nMake sure to release the connection before allocating another one."
            org.apache.http.util.Asserts.check(r0, r3)     // Catch: java.lang.Throwable -> L80
            r0 = 0
            r3 = 0
            r6.closeExpiredConnections()     // Catch: java.lang.Throwable -> L80
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r4 = r6.uniquePoolEntry     // Catch: java.lang.Throwable -> L80
            org.apache.http.conn.OperatedClientConnection r4 = r4.connection     // Catch: java.lang.Throwable -> L80
            boolean r4 = r4.isOpen()     // Catch: java.lang.Throwable -> L80
            if (r4 == 0) goto L58
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r4 = r6.uniquePoolEntry     // Catch: java.lang.Throwable -> L80
            org.apache.http.conn.routing.RouteTracker r4 = r4.tracker     // Catch: java.lang.Throwable -> L80
            if (r4 == 0) goto L56
            org.apache.http.conn.routing.HttpRoute r5 = r4.toRoute()     // Catch: java.lang.Throwable -> L80
            boolean r5 = r5.equals(r7)     // Catch: java.lang.Throwable -> L80
            if (r5 != 0) goto L55
            goto L56
        L55:
            r1 = 0
        L56:
            r3 = r1
            goto L59
        L58:
            r0 = 1
        L59:
            if (r3 == 0) goto L6a
            r0 = 1
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r1 = r6.uniquePoolEntry     // Catch: java.io.IOException -> L62 java.lang.Throwable -> L80
            r1.shutdown()     // Catch: java.io.IOException -> L62 java.lang.Throwable -> L80
            goto L6a
        L62:
            r1 = move-exception
            org.apache.commons.logging.Log r2 = r6.log     // Catch: java.lang.Throwable -> L80
            java.lang.String r4 = "Problem shutting down connection."
            r2.debug(r4, r1)     // Catch: java.lang.Throwable -> L80
        L6a:
            if (r0 == 0) goto L73
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r1 = new org.apache.http.impl.conn.SingleClientConnManager$PoolEntry     // Catch: java.lang.Throwable -> L80
            r1.<init>()     // Catch: java.lang.Throwable -> L80
            r6.uniquePoolEntry = r1     // Catch: java.lang.Throwable -> L80
        L73:
            org.apache.http.impl.conn.SingleClientConnManager$ConnAdapter r1 = new org.apache.http.impl.conn.SingleClientConnManager$ConnAdapter     // Catch: java.lang.Throwable -> L80
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r2 = r6.uniquePoolEntry     // Catch: java.lang.Throwable -> L80
            r1.<init>(r2, r7)     // Catch: java.lang.Throwable -> L80
            r6.managedConn = r1     // Catch: java.lang.Throwable -> L80
            org.apache.http.impl.conn.SingleClientConnManager$ConnAdapter r1 = r6.managedConn     // Catch: java.lang.Throwable -> L80
            monitor-exit(r6)     // Catch: java.lang.Throwable -> L80
            return r1
        L80:
            r0 = move-exception
            monitor-exit(r6)     // Catch: java.lang.Throwable -> L80
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: org.apache.http.impl.conn.SingleClientConnManager.getConnection(org.apache.http.conn.routing.HttpRoute, java.lang.Object):org.apache.http.conn.ManagedClientConnection");
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void releaseConnection(ManagedClientConnection conn, long validDuration, TimeUnit timeUnit) throws IllegalStateException {
        Args.check(conn instanceof ConnAdapter, "Connection class mismatch, connection not obtained from this manager");
        assertStillUp();
        if (this.log.isDebugEnabled()) {
            this.log.debug("Releasing connection " + conn);
        }
        ConnAdapter sca = (ConnAdapter) conn;
        synchronized (sca) {
            if (sca.poolEntry == null) {
                return;
            }
            ClientConnectionManager manager = sca.getManager();
            Asserts.check(manager == this, "Connection not obtained from this manager");
            try {
                try {
                    if (sca.isOpen() && (this.alwaysShutDown || !sca.isMarkedReusable())) {
                        if (this.log.isDebugEnabled()) {
                            this.log.debug("Released connection open but not reusable.");
                        }
                        sca.shutdown();
                    }
                    sca.detach();
                    synchronized (this) {
                        try {
                            this.managedConn = null;
                            this.lastReleaseTime = System.currentTimeMillis();
                            if (validDuration > 0) {
                                this.connectionExpiresTime = timeUnit.toMillis(validDuration) + this.lastReleaseTime;
                            } else {
                                this.connectionExpiresTime = Long.MAX_VALUE;
                            }
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                } catch (Throwable th2) {
                    sca.detach();
                    synchronized (this) {
                        this.managedConn = null;
                        this.lastReleaseTime = System.currentTimeMillis();
                        if (validDuration > 0) {
                            this.connectionExpiresTime = timeUnit.toMillis(validDuration) + this.lastReleaseTime;
                        } else {
                            this.connectionExpiresTime = Long.MAX_VALUE;
                        }
                        throw th2;
                    }
                }
            } catch (IOException iox) {
                if (this.log.isDebugEnabled()) {
                    this.log.debug("Exception shutting down released connection.", iox);
                }
                sca.detach();
                synchronized (this) {
                    this.managedConn = null;
                    this.lastReleaseTime = System.currentTimeMillis();
                    if (validDuration > 0) {
                        this.connectionExpiresTime = timeUnit.toMillis(validDuration) + this.lastReleaseTime;
                    } else {
                        this.connectionExpiresTime = Long.MAX_VALUE;
                    }
                }
            }
        }
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void closeExpiredConnections() throws IllegalStateException {
        long time = this.connectionExpiresTime;
        if (System.currentTimeMillis() >= time) {
            closeIdleConnections(0L, TimeUnit.MILLISECONDS);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x0034 A[Catch: all -> 0x0036, DONT_GENERATE, TryCatch #0 {, blocks: (B:4:0x0009, B:6:0x000d, B:8:0x0017, B:11:0x0026, B:14:0x002d, B:15:0x0034), top: B:20:0x0009, inners: #1 }] */
    @Override // org.apache.http.conn.ClientConnectionManager
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void closeIdleConnections(long r6, java.util.concurrent.TimeUnit r8) throws java.lang.IllegalStateException {
        /*
            r5 = this;
            r5.assertStillUp()
            java.lang.String r0 = "Time unit"
            org.apache.http.util.Args.notNull(r8, r0)
            monitor-enter(r5)
            org.apache.http.impl.conn.SingleClientConnManager$ConnAdapter r0 = r5.managedConn     // Catch: java.lang.Throwable -> L36
            if (r0 != 0) goto L34
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r0 = r5.uniquePoolEntry     // Catch: java.lang.Throwable -> L36
            org.apache.http.conn.OperatedClientConnection r0 = r0.connection     // Catch: java.lang.Throwable -> L36
            boolean r0 = r0.isOpen()     // Catch: java.lang.Throwable -> L36
            if (r0 == 0) goto L34
            long r0 = java.lang.System.currentTimeMillis()     // Catch: java.lang.Throwable -> L36
            long r2 = r8.toMillis(r6)     // Catch: java.lang.Throwable -> L36
            long r0 = r0 - r2
            long r2 = r5.lastReleaseTime     // Catch: java.lang.Throwable -> L36
            int r4 = (r2 > r0 ? 1 : (r2 == r0 ? 0 : -1))
            if (r4 > 0) goto L34
            org.apache.http.impl.conn.SingleClientConnManager$PoolEntry r2 = r5.uniquePoolEntry     // Catch: java.io.IOException -> L2c java.lang.Throwable -> L36
            r2.close()     // Catch: java.io.IOException -> L2c java.lang.Throwable -> L36
            goto L34
        L2c:
            r2 = move-exception
            org.apache.commons.logging.Log r3 = r5.log     // Catch: java.lang.Throwable -> L36
            java.lang.String r4 = "Problem closing idle connection."
            r3.debug(r4, r2)     // Catch: java.lang.Throwable -> L36
        L34:
            monitor-exit(r5)     // Catch: java.lang.Throwable -> L36
            return
        L36:
            r0 = move-exception
            monitor-exit(r5)     // Catch: java.lang.Throwable -> L36
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: org.apache.http.impl.conn.SingleClientConnManager.closeIdleConnections(long, java.util.concurrent.TimeUnit):void");
    }

    @Override // org.apache.http.conn.ClientConnectionManager
    public void shutdown() {
        this.isShutDown = true;
        synchronized (this) {
            try {
                try {
                    if (this.uniquePoolEntry != null) {
                        this.uniquePoolEntry.shutdown();
                    }
                    this.uniquePoolEntry = null;
                } catch (IOException iox) {
                    this.log.debug("Problem while shutting down manager.", iox);
                    this.uniquePoolEntry = null;
                }
                this.managedConn = null;
            } catch (Throwable th) {
                this.uniquePoolEntry = null;
                this.managedConn = null;
                throw th;
            }
        }
    }

    protected void revokeConnection() {
        ConnAdapter conn = this.managedConn;
        if (conn == null) {
            return;
        }
        conn.detach();
        synchronized (this) {
            try {
                this.uniquePoolEntry.shutdown();
            } catch (IOException iox) {
                this.log.debug("Problem while shutting down connection.", iox);
            }
        }
    }

    protected class PoolEntry extends AbstractPoolEntry {
        protected PoolEntry() {
            super(SingleClientConnManager.this.connOperator, null);
        }

        protected void close() throws IOException {
            shutdownEntry();
            if (this.connection.isOpen()) {
                this.connection.close();
            }
        }

        protected void shutdown() throws IOException {
            shutdownEntry();
            if (this.connection.isOpen()) {
                this.connection.shutdown();
            }
        }
    }

    protected class ConnAdapter extends AbstractPooledConnAdapter {
        protected ConnAdapter(PoolEntry entry, HttpRoute route) {
            super(SingleClientConnManager.this, entry);
            markReusable();
            entry.route = route;
        }
    }
}
