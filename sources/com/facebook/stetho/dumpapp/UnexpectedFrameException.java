package com.facebook.stetho.dumpapp;

/* loaded from: classes2.dex */
class UnexpectedFrameException extends DumpappFramingException {
    public UnexpectedFrameException(byte expected, byte got) {
        super("Expected '" + ((int) expected) + "', got: '" + ((int) got) + "'");
    }
}
