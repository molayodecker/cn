package org.apache.http.conn.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes3.dex */
public final class PublicSuffixListParser {
    public PublicSuffixList parse(Reader reader) throws IOException {
        List<String> rules = new ArrayList<>();
        List<String> exceptions = new ArrayList<>();
        BufferedReader r = new BufferedReader(reader);
        while (true) {
            String line = r.readLine();
            String line2 = line;
            if (line != null) {
                if (!line2.isEmpty() && !line2.startsWith("//")) {
                    if (line2.startsWith(".")) {
                        line2 = line2.substring(1);
                    }
                    boolean isException = line2.startsWith("!");
                    if (isException) {
                        line2 = line2.substring(1);
                    }
                    if (isException) {
                        exceptions.add(line2);
                    } else {
                        rules.add(line2);
                    }
                }
            } else {
                return new PublicSuffixList(DomainType.UNKNOWN, rules, exceptions);
            }
        }
    }

    public List<PublicSuffixList> parseByType(Reader reader) throws IOException {
        List<PublicSuffixList> result = new ArrayList<>(2);
        BufferedReader r = new BufferedReader(reader);
        new StringBuilder(256);
        DomainType domainType = null;
        List<String> rules = null;
        List<String> exceptions = null;
        while (true) {
            String line = r.readLine();
            String line2 = line;
            if (line != null) {
                if (!line2.isEmpty()) {
                    if (line2.startsWith("//")) {
                        if (domainType == null) {
                            if (line2.contains("===BEGIN ICANN DOMAINS===")) {
                                domainType = DomainType.ICANN;
                            } else if (line2.contains("===BEGIN PRIVATE DOMAINS===")) {
                                domainType = DomainType.PRIVATE;
                            }
                        } else if (line2.contains("===END ICANN DOMAINS===") || line2.contains("===END PRIVATE DOMAINS===")) {
                            if (rules != null) {
                                result.add(new PublicSuffixList(domainType, rules, exceptions));
                            }
                            domainType = null;
                            rules = null;
                            exceptions = null;
                        }
                    } else if (domainType != null) {
                        if (line2.startsWith(".")) {
                            line2 = line2.substring(1);
                        }
                        boolean isException = line2.startsWith("!");
                        if (isException) {
                            line2 = line2.substring(1);
                        }
                        if (isException) {
                            if (exceptions == null) {
                                exceptions = new ArrayList<>();
                            }
                            exceptions.add(line2);
                        } else {
                            if (rules == null) {
                                rules = new ArrayList<>();
                            }
                            rules.add(line2);
                        }
                    }
                }
            } else {
                return result;
            }
        }
    }
}
