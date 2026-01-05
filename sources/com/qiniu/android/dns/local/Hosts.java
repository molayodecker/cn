package com.qiniu.android.dns.local;

import com.qiniu.android.dns.Domain;
import com.qiniu.android.dns.NetworkInfo;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedList;

/* loaded from: classes2.dex */
public final class Hosts {
    private final Hashtable<String, LinkedList<Value>> hosts = new Hashtable<>();

    public synchronized String[] query(Domain domain, NetworkInfo info) {
        LinkedList<Value> values = this.hosts.get(domain.domain);
        if (values != null && !values.isEmpty()) {
            if (values.size() > 1) {
                Value first = values.get(0);
                values.remove(0);
                values.add(first);
            }
            return toIps(filter(values, info));
        }
        return null;
    }

    private LinkedList<Value> filter(LinkedList<Value> origin, NetworkInfo info) {
        LinkedList<Value> normal = new LinkedList<>();
        LinkedList<Value> special = new LinkedList<>();
        Iterator<Value> it = origin.iterator();
        while (it.hasNext()) {
            Value v = it.next();
            if (v.provider == 0) {
                normal.add(v);
            }
            if (info.provider != 0 && v.provider == info.provider) {
                special.add(v);
            }
        }
        if (special.size() != 0) {
            return special;
        }
        return normal;
    }

    public synchronized String[] toIps(LinkedList<Value> vals) {
        String[] r;
        int size = vals.size();
        r = new String[size];
        for (int i = 0; i < size; i++) {
            Value v = vals.get(i);
            r[i] = v.ip;
        }
        return r;
    }

    public synchronized Hosts put(String domain, Value val) {
        LinkedList<Value> vals = this.hosts.get(domain);
        if (vals == null) {
            vals = new LinkedList<>();
        }
        vals.add(val);
        this.hosts.put(domain, vals);
        return this;
    }

    public Hosts put(String domain, String val) {
        put(domain, new Value(val));
        return this;
    }

    public static class Value {
        public final String ip;
        public final int provider;

        public Value(String ip, int provider) {
            this.ip = ip;
            this.provider = provider;
        }

        public Value(String ip) {
            this(ip, 0);
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || !(o instanceof Value)) {
                return false;
            }
            Value another = (Value) o;
            return this.ip.equals(another.ip) && this.provider == another.provider;
        }
    }
}
