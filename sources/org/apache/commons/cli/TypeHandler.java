package org.apache.commons.cli;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;

/* loaded from: classes3.dex */
public class TypeHandler {
    public static Object createValue(String str, Object obj) throws ParseException {
        return createValue(str, (Class) obj);
    }

    public static Object createValue(String str, Class clazz) throws ParseException {
        if (PatternOptionBuilder.STRING_VALUE == clazz) {
            return str;
        }
        if (PatternOptionBuilder.OBJECT_VALUE == clazz) {
            return createObject(str);
        }
        if (PatternOptionBuilder.NUMBER_VALUE == clazz) {
            return createNumber(str);
        }
        if (PatternOptionBuilder.DATE_VALUE == clazz) {
            return createDate(str);
        }
        if (PatternOptionBuilder.CLASS_VALUE == clazz) {
            return createClass(str);
        }
        if (PatternOptionBuilder.FILE_VALUE == clazz) {
            return createFile(str);
        }
        if (PatternOptionBuilder.EXISTING_FILE_VALUE == clazz) {
            return createFile(str);
        }
        if (PatternOptionBuilder.FILES_VALUE == clazz) {
            return createFiles(str);
        }
        if (PatternOptionBuilder.URL_VALUE == clazz) {
            return createURL(str);
        }
        return null;
    }

    public static Object createObject(String classname) throws IllegalAccessException, ParseException, InstantiationException, ClassNotFoundException {
        try {
            Class cl = Class.forName(classname);
            try {
                Object instance = cl.newInstance();
                return instance;
            } catch (Exception e) {
                StringBuffer stringBuffer = new StringBuffer();
                stringBuffer.append(e.getClass().getName());
                stringBuffer.append("; Unable to create an instance of: ");
                stringBuffer.append(classname);
                throw new ParseException(stringBuffer.toString());
            }
        } catch (ClassNotFoundException e2) {
            StringBuffer stringBuffer2 = new StringBuffer();
            stringBuffer2.append("Unable to find the class: ");
            stringBuffer2.append(classname);
            throw new ParseException(stringBuffer2.toString());
        }
    }

    public static Number createNumber(String str) throws ParseException {
        try {
            if (str.indexOf(46) != -1) {
                return Double.valueOf(str);
            }
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            throw new ParseException(e.getMessage());
        }
    }

    public static Class createClass(String classname) throws ParseException {
        try {
            return Class.forName(classname);
        } catch (ClassNotFoundException e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Unable to find the class: ");
            stringBuffer.append(classname);
            throw new ParseException(stringBuffer.toString());
        }
    }

    public static Date createDate(String str) throws ParseException {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static URL createURL(String str) throws ParseException {
        try {
            return new URL(str);
        } catch (MalformedURLException e) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("Unable to parse the URL: ");
            stringBuffer.append(str);
            throw new ParseException(stringBuffer.toString());
        }
    }

    public static File createFile(String str) throws ParseException {
        return new File(str);
    }

    public static File[] createFiles(String str) throws ParseException {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
