package com.qiniu.android.dns;

import java.io.IOException;

/* loaded from: classes2.dex */
public class DnsException extends IOException {
    public DnsException(String domain, String message) {
        super(domain + ": " + message);
    }
}
