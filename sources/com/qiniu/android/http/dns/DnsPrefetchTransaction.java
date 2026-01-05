package com.qiniu.android.http.dns;

import com.qiniu.android.common.Zone;
import com.qiniu.android.storage.UpToken;
import com.qiniu.android.transaction.TransactionManager;
import java.io.IOException;
import org.json.JSONException;

/* loaded from: classes2.dex */
public class DnsPrefetchTransaction {
    private static boolean isDnsLoaded = false;

    public static synchronized boolean addDnsLocalLoadTransaction() {
        if (isDnsLoaded) {
            return false;
        }
        isDnsLoaded = true;
        TransactionManager.Transaction loadDns = new TransactionManager.Transaction("loadDns", 0, new Runnable() { // from class: com.qiniu.android.http.dns.DnsPrefetchTransaction.1
            @Override // java.lang.Runnable
            public void run() throws JSONException, IOException {
                DnsPrefetcher.getInstance().recoverCache();
                DnsPrefetcher.getInstance().localFetch();
            }
        });
        TransactionManager.getInstance().addTransaction(loadDns);
        return true;
    }

    public static synchronized boolean addDnsCheckAndPrefetchTransaction(final Zone currentZone, final UpToken token) {
        if (token != null) {
            if (token.token != null && token.token.length() != 0) {
                TransactionManager manager = TransactionManager.getInstance();
                if (manager.existTransactionsForName(token.token)) {
                    return false;
                }
                TransactionManager.Transaction loadDns = new TransactionManager.Transaction(token.token, 0, new Runnable() { // from class: com.qiniu.android.http.dns.DnsPrefetchTransaction.2
                    @Override // java.lang.Runnable
                    public void run() throws JSONException, IOException {
                        DnsPrefetcher.getInstance().checkAndPrefetchDnsIfNeed(currentZone, token);
                    }
                });
                manager.addTransaction(loadDns);
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean setDnsCheckWhetherCachedValidTransactionAction() {
        if (!DnsPrefetcher.getInstance().isDnsOpen()) {
            return false;
        }
        TransactionManager manager = TransactionManager.getInstance();
        if (manager.existTransactionsForName("dnsCheckWhetherCachedValidTransaction")) {
            return false;
        }
        TransactionManager.Transaction check = new TransactionManager.Transaction("dnsCheckWhetherCachedValidTransaction", 10, 120, new Runnable() { // from class: com.qiniu.android.http.dns.DnsPrefetchTransaction.3
            @Override // java.lang.Runnable
            public void run() throws JSONException, IOException {
                DnsPrefetcher.getInstance().checkWhetherCachedDnsValid();
            }
        });
        manager.addTransaction(check);
        return true;
    }
}
