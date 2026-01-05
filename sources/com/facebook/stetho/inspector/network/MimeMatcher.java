package com.facebook.stetho.inspector.network;

import java.util.ArrayList;
import javax.annotation.Nullable;

/* loaded from: classes2.dex */
public class MimeMatcher<T> {
    private final ArrayList<MimeMatcher<T>.MimeMatcherRule> mRuleMap = new ArrayList<>();

    public void addRule(String ruleExpression, T resultIfMatched) {
        this.mRuleMap.add(new MimeMatcherRule(ruleExpression, resultIfMatched));
    }

    public void clear() {
        this.mRuleMap.clear();
    }

    @Nullable
    public T match(String mimeT) {
        int ruleMapN = this.mRuleMap.size();
        for (int i = 0; i < ruleMapN; i++) {
            MimeMatcher<T>.MimeMatcherRule rule = this.mRuleMap.get(i);
            if (rule.match(mimeT)) {
                return rule.getResultIfMatched();
            }
        }
        return null;
    }

    private class MimeMatcherRule {
        private final boolean mHasWildcard;
        private final String mMatchPrefix;
        private final T mResultIfMatched;

        public MimeMatcherRule(String ruleExpression, T resultIfMatched) {
            if (ruleExpression.endsWith("*")) {
                this.mHasWildcard = true;
                this.mMatchPrefix = ruleExpression.substring(0, ruleExpression.length() - 1);
            } else {
                this.mHasWildcard = false;
                this.mMatchPrefix = ruleExpression;
            }
            if (this.mMatchPrefix.contains("*")) {
                throw new IllegalArgumentException("Multiple wildcards present in rule expression " + ruleExpression);
            }
            this.mResultIfMatched = resultIfMatched;
        }

        public boolean match(String mimeType) {
            if (mimeType.startsWith(this.mMatchPrefix)) {
                return this.mHasWildcard || mimeType.length() == this.mMatchPrefix.length();
            }
            return false;
        }

        public T getResultIfMatched() {
            return this.mResultIfMatched;
        }
    }
}
