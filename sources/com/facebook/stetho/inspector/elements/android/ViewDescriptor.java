package com.facebook.stetho.inspector.elements.android;

import android.view.View;
import android.view.ViewDebug;
import com.facebook.stetho.common.LogUtil;
import com.facebook.stetho.common.StringUtil;
import com.facebook.stetho.common.android.ResourcesUtil;
import com.facebook.stetho.inspector.elements.AbstractChainedDescriptor;
import com.facebook.stetho.inspector.elements.AttributeAccumulator;
import com.facebook.stetho.inspector.elements.StyleAccumulator;
import com.facebook.stetho.inspector.helper.IntegerFormatter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

/* loaded from: classes2.dex */
final class ViewDescriptor extends AbstractChainedDescriptor<View> implements HighlightableDescriptor {
    private static final String ID_NAME = "id";
    private static final String NONE_MAPPING = "<no mapping>";
    private static final String NONE_VALUE = "(none)";
    private final MethodInvoker mMethodInvoker;

    @Nullable
    private volatile List<ViewCSSProperty> mViewProperties;

    @Nullable
    private Pattern mWordBoundaryPattern;

    private Pattern getWordBoundaryPattern() {
        if (this.mWordBoundaryPattern == null) {
            this.mWordBoundaryPattern = Pattern.compile("(?<=\\p{Lower})(?=\\p{Upper})");
        }
        return this.mWordBoundaryPattern;
    }

    private List<ViewCSSProperty> getViewProperties() {
        if (this.mViewProperties == null) {
            synchronized (this) {
                if (this.mViewProperties == null) {
                    List<ViewCSSProperty> props = new ArrayList<>();
                    for (Method method : View.class.getDeclaredMethods()) {
                        ViewDebug.ExportedProperty annotation = (ViewDebug.ExportedProperty) method.getAnnotation(ViewDebug.ExportedProperty.class);
                        if (annotation != null) {
                            props.add(new MethodBackedCSSProperty(method, convertViewPropertyNameToCSSName(method.getName()), annotation));
                        }
                    }
                    for (Field field : View.class.getDeclaredFields()) {
                        ViewDebug.ExportedProperty annotation2 = (ViewDebug.ExportedProperty) field.getAnnotation(ViewDebug.ExportedProperty.class);
                        if (annotation2 != null) {
                            props.add(new FieldBackedCSSProperty(field, convertViewPropertyNameToCSSName(field.getName()), annotation2));
                        }
                    }
                    Collections.sort(props, new Comparator<ViewCSSProperty>() { // from class: com.facebook.stetho.inspector.elements.android.ViewDescriptor.1
                        @Override // java.util.Comparator
                        public int compare(ViewCSSProperty lhs, ViewCSSProperty rhs) {
                            return lhs.getCSSName().compareTo(rhs.getCSSName());
                        }
                    });
                    this.mViewProperties = Collections.unmodifiableList(props);
                }
            }
        }
        return this.mViewProperties;
    }

    public ViewDescriptor() {
        this(new MethodInvoker());
    }

    public ViewDescriptor(MethodInvoker methodInvoker) {
        this.mMethodInvoker = methodInvoker;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.facebook.stetho.inspector.elements.AbstractChainedDescriptor
    public String onGetNodeName(View element) {
        String className = element.getClass().getName();
        return StringUtil.removePrefix(className, "android.view.", StringUtil.removePrefix(className, "android.widget."));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.facebook.stetho.inspector.elements.AbstractChainedDescriptor
    public void onGetAttributes(View element, AttributeAccumulator attributes) {
        String id = getIdAttribute(element);
        if (id != null) {
            attributes.store("id", id);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.facebook.stetho.inspector.elements.AbstractChainedDescriptor
    public void onSetAttributesAsText(View element, String text) {
        Map<String, String> attributeToValueMap = parseSetAttributesAsTextArg(text);
        for (Map.Entry<String, String> entry : attributeToValueMap.entrySet()) {
            String methodName = "set" + capitalize(entry.getKey());
            String propertyValue = entry.getValue();
            this.mMethodInvoker.invoke(element, methodName, propertyValue);
        }
    }

    @Nullable
    private static String getIdAttribute(View element) {
        int id = element.getId();
        if (id == -1) {
            return null;
        }
        return ResourcesUtil.getIdStringQuietly(element, element.getResources(), id);
    }

    @Override // com.facebook.stetho.inspector.elements.android.HighlightableDescriptor
    public View getViewForHighlighting(Object element) {
        return (View) element;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.facebook.stetho.inspector.elements.AbstractChainedDescriptor
    public void onGetStyles(View element, StyleAccumulator styles) {
        List<ViewCSSProperty> properties = getViewProperties();
        int size = properties.size();
        for (int i = 0; i < size; i++) {
            ViewCSSProperty property = properties.get(i);
            try {
                getStyleFromValue(element, property.getCSSName(), property.getValue(element), property.getAnnotation(), styles);
            } catch (IllegalAccessException | InvocationTargetException e) {
                LogUtil.e(e, "failed to get style property " + property.getCSSName() + " of element= " + element.toString());
            }
        }
    }

    private static boolean canIntBeMappedToString(@Nullable ViewDebug.ExportedProperty annotation) {
        return (annotation == null || annotation.mapping() == null || annotation.mapping().length <= 0) ? false : true;
    }

    private static String mapIntToStringUsingAnnotation(int value, @Nullable ViewDebug.ExportedProperty annotation) {
        if (!canIntBeMappedToString(annotation)) {
            throw new IllegalStateException("Cannot map using this annotation");
        }
        for (ViewDebug.IntToString map : annotation.mapping()) {
            if (map.from() == value) {
                return map.to();
            }
        }
        return NONE_MAPPING;
    }

    private static boolean canFlagsBeMappedToString(@Nullable ViewDebug.ExportedProperty annotation) {
        return (annotation == null || annotation.flagMapping() == null || annotation.flagMapping().length <= 0) ? false : true;
    }

    private static String mapFlagsToStringUsingAnnotation(int value, @Nullable ViewDebug.ExportedProperty annotation) {
        if (!canFlagsBeMappedToString(annotation)) {
            throw new IllegalStateException("Cannot map using this annotation");
        }
        StringBuilder stringBuilder = null;
        boolean atLeastOneFlag = false;
        for (ViewDebug.FlagToString flagToString : annotation.flagMapping()) {
            if (flagToString.outputIf() == ((flagToString.mask() & value) == flagToString.equals())) {
                if (stringBuilder == null) {
                    stringBuilder = new StringBuilder();
                }
                if (atLeastOneFlag) {
                    stringBuilder.append(" | ");
                }
                stringBuilder.append(flagToString.name());
                atLeastOneFlag = true;
            }
        }
        if (atLeastOneFlag) {
            return stringBuilder.toString();
        }
        return NONE_MAPPING;
    }

    private static boolean isDefaultValue(Float value) {
        return value.floatValue() == 0.0f;
    }

    private static boolean isDefaultValue(Integer value, @Nullable ViewDebug.ExportedProperty annotation) {
        return (canFlagsBeMappedToString(annotation) || canIntBeMappedToString(annotation) || value.intValue() != 0) ? false : true;
    }

    private String convertViewPropertyNameToCSSName(String getterName) {
        String[] words = getWordBoundaryPattern().split(getterName);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (!words[i].equals("get") && !words[i].equals("m")) {
                result.append(words[i].toLowerCase());
                if (i < words.length - 1) {
                    result.append('-');
                }
            }
        }
        return result.toString();
    }

    private void getStyleFromValue(View element, String name, Object value, @Nullable ViewDebug.ExportedProperty annotation, StyleAccumulator styles) throws IllegalAccessException, SecurityException, IllegalArgumentException {
        if (name.equals("id")) {
            getIdStyle(element, styles);
            return;
        }
        if (value instanceof Integer) {
            getStyleFromInteger(name, (Integer) value, annotation, styles);
        } else if (value instanceof Float) {
            getStyleFromFloat(name, (Float) value, annotation, styles);
        } else {
            getStylesFromObject(element, name, value, annotation, styles);
        }
    }

    private void getIdStyle(View element, StyleAccumulator styles) {
        String id = getIdAttribute(element);
        if (id == null) {
            styles.store("id", NONE_VALUE, false);
        } else {
            styles.store("id", id, false);
        }
    }

    private void getStyleFromInteger(String name, Integer value, @Nullable ViewDebug.ExportedProperty annotation, StyleAccumulator styles) {
        String intValueStr = IntegerFormatter.getInstance().format(value, annotation);
        if (canIntBeMappedToString(annotation)) {
            styles.store(name, intValueStr + " (" + mapIntToStringUsingAnnotation(value.intValue(), annotation) + ")", false);
            return;
        }
        if (canFlagsBeMappedToString(annotation)) {
            styles.store(name, intValueStr + " (" + mapFlagsToStringUsingAnnotation(value.intValue(), annotation) + ")", false);
            return;
        }
        styles.store(name, intValueStr, isDefaultValue(value, annotation));
    }

    private void getStyleFromFloat(String name, Float value, @Nullable ViewDebug.ExportedProperty annotation, StyleAccumulator styles) {
        styles.store(name, String.valueOf(value), isDefaultValue(value));
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    /* JADX WARN: Removed duplicated region for block: B:30:0x006e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void getStylesFromObject(android.view.View r17, java.lang.String r18, java.lang.Object r19, @javax.annotation.Nullable android.view.ViewDebug.ExportedProperty r20, com.facebook.stetho.inspector.elements.StyleAccumulator r21) throws java.lang.IllegalAccessException, java.lang.SecurityException, java.lang.IllegalArgumentException {
        /*
            Method dump skipped, instructions count: 266
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.facebook.stetho.inspector.elements.android.ViewDescriptor.getStylesFromObject(android.view.View, java.lang.String, java.lang.Object, android.view.ViewDebug$ExportedProperty, com.facebook.stetho.inspector.elements.StyleAccumulator):void");
    }

    private static String capitalize(String str) {
        if (str == null || str.length() == 0 || Character.isTitleCase(str.charAt(0))) {
            return str;
        }
        StringBuilder buffer = new StringBuilder(str);
        buffer.setCharAt(0, Character.toTitleCase(buffer.charAt(0)));
        return buffer.toString();
    }

    private final class FieldBackedCSSProperty extends ViewCSSProperty {
        private final Field mField;

        public FieldBackedCSSProperty(Field field, String cssName, @Nullable ViewDebug.ExportedProperty annotation) {
            super(cssName, annotation);
            this.mField = field;
            field.setAccessible(true);
        }

        @Override // com.facebook.stetho.inspector.elements.android.ViewDescriptor.ViewCSSProperty
        public Object getValue(View view) throws IllegalAccessException, InvocationTargetException {
            return this.mField.get(view);
        }
    }

    private final class MethodBackedCSSProperty extends ViewCSSProperty {
        private final Method mMethod;

        public MethodBackedCSSProperty(Method method, String cssName, @Nullable ViewDebug.ExportedProperty annotation) {
            super(cssName, annotation);
            this.mMethod = method;
            method.setAccessible(true);
        }

        @Override // com.facebook.stetho.inspector.elements.android.ViewDescriptor.ViewCSSProperty
        public Object getValue(View view) throws IllegalAccessException, InvocationTargetException {
            return this.mMethod.invoke(view, new Object[0]);
        }
    }

    private abstract class ViewCSSProperty {
        private final ViewDebug.ExportedProperty mAnnotation;
        private final String mCSSName;

        public abstract Object getValue(View view) throws IllegalAccessException, InvocationTargetException;

        public ViewCSSProperty(String cssName, @Nullable ViewDebug.ExportedProperty annotation) {
            this.mCSSName = cssName;
            this.mAnnotation = annotation;
        }

        public final String getCSSName() {
            return this.mCSSName;
        }

        @Nullable
        public final ViewDebug.ExportedProperty getAnnotation() {
            return this.mAnnotation;
        }
    }
}
