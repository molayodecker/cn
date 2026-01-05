package org.apache.commons.cli;

import org.apache.http.message.TokenParser;

/* loaded from: classes3.dex */
public class PatternOptionBuilder {
    public static final Class CLASS_VALUE;
    public static final Class DATE_VALUE;
    public static final Class EXISTING_FILE_VALUE;
    public static final Class FILES_VALUE;
    public static final Class FILE_VALUE;
    public static final Class NUMBER_VALUE;
    public static final Class OBJECT_VALUE;
    public static final Class STRING_VALUE;
    public static final Class URL_VALUE;
    static /* synthetic */ Class array$Ljava$io$File;
    static /* synthetic */ Class class$java$io$File;
    static /* synthetic */ Class class$java$io$FileInputStream;
    static /* synthetic */ Class class$java$lang$Class;
    static /* synthetic */ Class class$java$lang$Number;
    static /* synthetic */ Class class$java$lang$Object;
    static /* synthetic */ Class class$java$lang$String;
    static /* synthetic */ Class class$java$net$URL;
    static /* synthetic */ Class class$java$util$Date;

    static {
        Class clsClass$ = class$java$lang$String;
        if (clsClass$ == null) {
            clsClass$ = class$("java.lang.String");
            class$java$lang$String = clsClass$;
        }
        STRING_VALUE = clsClass$;
        Class clsClass$2 = class$java$lang$Object;
        if (clsClass$2 == null) {
            clsClass$2 = class$("java.lang.Object");
            class$java$lang$Object = clsClass$2;
        }
        OBJECT_VALUE = clsClass$2;
        Class clsClass$3 = class$java$lang$Number;
        if (clsClass$3 == null) {
            clsClass$3 = class$("java.lang.Number");
            class$java$lang$Number = clsClass$3;
        }
        NUMBER_VALUE = clsClass$3;
        Class clsClass$4 = class$java$util$Date;
        if (clsClass$4 == null) {
            clsClass$4 = class$("java.util.Date");
            class$java$util$Date = clsClass$4;
        }
        DATE_VALUE = clsClass$4;
        Class clsClass$5 = class$java$lang$Class;
        if (clsClass$5 == null) {
            clsClass$5 = class$("java.lang.Class");
            class$java$lang$Class = clsClass$5;
        }
        CLASS_VALUE = clsClass$5;
        Class clsClass$6 = class$java$io$FileInputStream;
        if (clsClass$6 == null) {
            clsClass$6 = class$("java.io.FileInputStream");
            class$java$io$FileInputStream = clsClass$6;
        }
        EXISTING_FILE_VALUE = clsClass$6;
        Class clsClass$7 = class$java$io$File;
        if (clsClass$7 == null) {
            clsClass$7 = class$("java.io.File");
            class$java$io$File = clsClass$7;
        }
        FILE_VALUE = clsClass$7;
        Class clsClass$8 = array$Ljava$io$File;
        if (clsClass$8 == null) {
            clsClass$8 = class$("[Ljava.io.File;");
            array$Ljava$io$File = clsClass$8;
        }
        FILES_VALUE = clsClass$8;
        Class clsClass$9 = class$java$net$URL;
        if (clsClass$9 == null) {
            clsClass$9 = class$("java.net.URL");
            class$java$net$URL = clsClass$9;
        }
        URL_VALUE = clsClass$9;
    }

    static /* synthetic */ Class class$(String x0) throws Throwable {
        try {
            return Class.forName(x0);
        } catch (ClassNotFoundException x1) {
            throw new NoClassDefFoundError().initCause(x1);
        }
    }

    public static Object getValueClass(char ch) {
        switch (ch) {
            case '#':
                return DATE_VALUE;
            case '%':
                return NUMBER_VALUE;
            case '*':
                return FILES_VALUE;
            case '+':
                return CLASS_VALUE;
            case '/':
                return URL_VALUE;
            case ':':
                return STRING_VALUE;
            case '<':
                return EXISTING_FILE_VALUE;
            case '>':
                return FILE_VALUE;
            case '@':
                return OBJECT_VALUE;
            default:
                return null;
        }
    }

    public static boolean isValueCode(char ch) {
        return ch == '@' || ch == ':' || ch == '%' || ch == '+' || ch == '#' || ch == '<' || ch == '>' || ch == '*' || ch == '/' || ch == '!';
    }

    public static Options parsePattern(String pattern) {
        char opt = TokenParser.SP;
        boolean required = false;
        Object type = null;
        Options options = new Options();
        int i = 0;
        while (true) {
            if (i >= pattern.length()) {
                break;
            }
            char ch = pattern.charAt(i);
            if (!isValueCode(ch)) {
                if (opt != ' ') {
                    OptionBuilder.hasArg(type != null);
                    OptionBuilder.isRequired(required);
                    OptionBuilder.withType(type);
                    options.addOption(OptionBuilder.create(opt));
                    required = false;
                    type = null;
                }
                opt = ch;
            } else if (ch == '!') {
                required = true;
            } else {
                type = getValueClass(ch);
            }
            i++;
        }
        if (opt != ' ') {
            OptionBuilder.hasArg(type != null);
            OptionBuilder.isRequired(required);
            OptionBuilder.withType(type);
            options.addOption(OptionBuilder.create(opt));
        }
        return options;
    }
}
