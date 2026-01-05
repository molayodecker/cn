package org.apache.commons.cli;

/* loaded from: classes3.dex */
public class MissingArgumentException extends ParseException {
    private Option option;

    public MissingArgumentException(String message) {
        super(message);
    }

    public MissingArgumentException(Option option) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("Missing argument for option: ");
        stringBuffer.append(option.getKey());
        this(stringBuffer.toString());
        this.option = option;
    }

    public Option getOption() {
        return this.option;
    }
}
