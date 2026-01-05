package com.qiniu.android.dns.http;

import com.qiniu.android.dns.DnsException;

/* loaded from: classes2.dex */
public class DomainNotOwn extends DnsException {
    public DomainNotOwn(String domain) {
        super(domain, "dns not own");
    }
}
