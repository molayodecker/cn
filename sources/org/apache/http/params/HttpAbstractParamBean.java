package org.apache.http.params;

import org.apache.http.util.Args;

@Deprecated
/* loaded from: classes3.dex */
public abstract class HttpAbstractParamBean {
    protected final HttpParams params;

    public HttpAbstractParamBean(HttpParams params) {
        this.params = (HttpParams) Args.notNull(params, "HTTP parameters");
    }
}
