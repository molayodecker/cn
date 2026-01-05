package com.nineoldandroids.animation;

import android.R;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.util.Xml;
import android.view.animation.AnimationUtils;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes2.dex */
public class AnimatorInflater {
    private static final int AnimatorSet_ordering = 0;
    private static final int Animator_duration = 1;
    private static final int Animator_interpolator = 0;
    private static final int Animator_repeatCount = 3;
    private static final int Animator_repeatMode = 4;
    private static final int Animator_startOffset = 2;
    private static final int Animator_valueFrom = 5;
    private static final int Animator_valueTo = 6;
    private static final int Animator_valueType = 7;
    private static final int PropertyAnimator_propertyName = 0;
    private static final int TOGETHER = 0;
    private static final int VALUE_TYPE_FLOAT = 0;
    private static final int[] AnimatorSet = {R.attr.ordering};
    private static final int[] PropertyAnimator = {R.attr.propertyName};
    private static final int[] Animator = {R.attr.interpolator, R.attr.duration, R.attr.startOffset, R.attr.repeatCount, R.attr.repeatMode, R.attr.valueFrom, R.attr.valueTo, R.attr.valueType};

    public static Animator loadAnimator(Context context, int id) throws Resources.NotFoundException {
        XmlResourceParser parser = null;
        try {
            try {
                parser = context.getResources().getAnimation(id);
                return createAnimatorFromXml(context, parser);
            } catch (IOException ex) {
                Resources.NotFoundException rnf = new Resources.NotFoundException("Can't load animation resource ID #0x" + Integer.toHexString(id));
                rnf.initCause(ex);
                throw rnf;
            } catch (XmlPullParserException ex2) {
                Resources.NotFoundException rnf2 = new Resources.NotFoundException("Can't load animation resource ID #0x" + Integer.toHexString(id));
                rnf2.initCause(ex2);
                throw rnf2;
            }
        } finally {
            if (parser != null) {
                parser.close();
            }
        }
    }

    private static Animator createAnimatorFromXml(Context c, XmlPullParser parser) throws XmlPullParserException, IOException {
        return createAnimatorFromXml(c, parser, Xml.asAttributeSet(parser), null, 0);
    }

    /* JADX WARN: Code restructure failed: missing block: B:31:0x0093, code lost:
    
        if (r13 == null) goto L40;
     */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x0095, code lost:
    
        if (r1 == null) goto L40;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x0097, code lost:
    
        r3 = new com.nineoldandroids.animation.Animator[r1.size()];
        r5 = 0;
        r6 = r1.iterator();
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x00a6, code lost:
    
        if (r6.hasNext() == false) goto L50;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x00a8, code lost:
    
        r3[r5] = r6.next();
        r5 = r5 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x00b4, code lost:
    
        if (r14 != 0) goto L39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:38:0x00b6, code lost:
    
        r13.playTogether(r3);
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x00ba, code lost:
    
        r13.playSequentially(r3);
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00bd, code lost:
    
        return r0;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static com.nineoldandroids.animation.Animator createAnimatorFromXml(android.content.Context r10, org.xmlpull.v1.XmlPullParser r11, android.util.AttributeSet r12, com.nineoldandroids.animation.AnimatorSet r13, int r14) throws org.xmlpull.v1.XmlPullParserException, android.content.res.Resources.NotFoundException, java.io.IOException {
        /*
            r0 = 0
            r1 = 0
            int r2 = r11.getDepth()
        L6:
            int r3 = r11.next()
            r4 = r3
            r5 = 3
            if (r3 != r5) goto L14
            int r3 = r11.getDepth()
            if (r3 <= r2) goto L93
        L14:
            r3 = 1
            if (r4 == r3) goto L93
            r3 = 2
            if (r4 == r3) goto L1b
            goto L6
        L1b:
            java.lang.String r3 = r11.getName()
            java.lang.String r5 = "objectAnimator"
            boolean r5 = r3.equals(r5)
            if (r5 == 0) goto L2c
            com.nineoldandroids.animation.ObjectAnimator r0 = loadObjectAnimator(r10, r12)
            goto L6a
        L2c:
            java.lang.String r5 = "animator"
            boolean r5 = r3.equals(r5)
            if (r5 == 0) goto L3a
            r5 = 0
            com.nineoldandroids.animation.ValueAnimator r0 = loadAnimator(r10, r12, r5)
            goto L6a
        L3a:
            java.lang.String r5 = "set"
            boolean r5 = r3.equals(r5)
            if (r5 == 0) goto L78
            com.nineoldandroids.animation.AnimatorSet r5 = new com.nineoldandroids.animation.AnimatorSet
            r5.<init>()
            r0 = r5
            int[] r5 = com.nineoldandroids.animation.AnimatorInflater.AnimatorSet
            android.content.res.TypedArray r5 = r10.obtainStyledAttributes(r12, r5)
            android.util.TypedValue r6 = new android.util.TypedValue
            r6.<init>()
            r7 = 0
            r5.getValue(r7, r6)
            int r8 = r6.type
            r9 = 16
            if (r8 != r9) goto L60
            int r7 = r6.data
        L60:
            r8 = r0
            com.nineoldandroids.animation.AnimatorSet r8 = (com.nineoldandroids.animation.AnimatorSet) r8
            createAnimatorFromXml(r10, r11, r12, r8, r7)
            r5.recycle()
        L6a:
            if (r13 == 0) goto L77
            if (r1 != 0) goto L74
            java.util.ArrayList r5 = new java.util.ArrayList
            r5.<init>()
            r1 = r5
        L74:
            r1.add(r0)
        L77:
            goto L6
        L78:
            java.lang.RuntimeException r5 = new java.lang.RuntimeException
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>()
            java.lang.String r7 = "Unknown animator name: "
            r6.append(r7)
            java.lang.String r7 = r11.getName()
            r6.append(r7)
            java.lang.String r6 = r6.toString()
            r5.<init>(r6)
            throw r5
        L93:
            if (r13 == 0) goto Lbd
            if (r1 == 0) goto Lbd
            int r3 = r1.size()
            com.nineoldandroids.animation.Animator[] r3 = new com.nineoldandroids.animation.Animator[r3]
            r5 = 0
            java.util.Iterator r6 = r1.iterator()
        La2:
            boolean r7 = r6.hasNext()
            if (r7 == 0) goto Lb4
            java.lang.Object r7 = r6.next()
            com.nineoldandroids.animation.Animator r7 = (com.nineoldandroids.animation.Animator) r7
            int r8 = r5 + 1
            r3[r5] = r7
            r5 = r8
            goto La2
        Lb4:
            if (r14 != 0) goto Lba
            r13.playTogether(r3)
            goto Lbd
        Lba:
            r13.playSequentially(r3)
        Lbd:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.nineoldandroids.animation.AnimatorInflater.createAnimatorFromXml(android.content.Context, org.xmlpull.v1.XmlPullParser, android.util.AttributeSet, com.nineoldandroids.animation.AnimatorSet, int):com.nineoldandroids.animation.Animator");
    }

    private static ObjectAnimator loadObjectAnimator(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        ObjectAnimator anim = new ObjectAnimator();
        loadAnimator(context, attrs, anim);
        TypedArray a = context.obtainStyledAttributes(attrs, PropertyAnimator);
        String propertyName = a.getString(0);
        anim.setPropertyName(propertyName);
        a.recycle();
        return anim;
    }

    private static ValueAnimator loadAnimator(Context context, AttributeSet attrs, ValueAnimator anim) throws Resources.NotFoundException {
        ValueAnimator anim2;
        char c;
        int valueTo;
        int valueFrom;
        char c2;
        int valueTo2;
        TypedArray a = context.obtainStyledAttributes(attrs, Animator);
        long duration = a.getInt(1, 0);
        long startDelay = a.getInt(2, 0);
        int valueType = a.getInt(7, 0);
        if (anim != null) {
            anim2 = anim;
        } else {
            anim2 = new ValueAnimator();
        }
        boolean getFloats = valueType == 0;
        TypedValue tvFrom = a.peekValue(5);
        boolean hasFrom = tvFrom != null;
        int fromType = hasFrom ? tvFrom.type : 0;
        TypedValue tvTo = a.peekValue(6);
        boolean hasTo = tvTo != null;
        int toType = hasTo ? tvTo.type : 0;
        if ((hasFrom && fromType >= 28 && fromType <= 31) || (hasTo && toType >= 28 && toType <= 31)) {
            getFloats = false;
            anim2.setEvaluator(new ArgbEvaluator());
        }
        if (getFloats) {
            if (!hasFrom) {
                float valueTo3 = toType == 5 ? a.getDimension(6, 0.0f) : a.getFloat(6, 0.0f);
                anim2.setFloatValues(valueTo3);
            } else {
                float valueFrom2 = fromType == 5 ? a.getDimension(5, 0.0f) : a.getFloat(5, 0.0f);
                if (hasTo) {
                    float valueTo4 = toType == 5 ? a.getDimension(6, 0.0f) : a.getFloat(6, 0.0f);
                    anim2.setFloatValues(valueFrom2, valueTo4);
                } else {
                    anim2.setFloatValues(valueFrom2);
                }
            }
        } else if (hasFrom) {
            if (fromType == 5) {
                valueFrom = (int) a.getDimension(5, 0.0f);
            } else {
                valueFrom = (fromType < 28 || fromType > 31) ? a.getInt(5, 0) : a.getColor(5, 0);
            }
            if (hasTo) {
                if (toType == 5) {
                    valueTo2 = (int) a.getDimension(6, 0.0f);
                    c2 = 0;
                } else if (toType < 28 || toType > 31) {
                    c2 = 0;
                    valueTo2 = a.getInt(6, 0);
                } else {
                    c2 = 0;
                    valueTo2 = a.getColor(6, 0);
                }
                int[] iArr = new int[2];
                iArr[c2] = valueFrom;
                iArr[1] = valueTo2;
                anim2.setIntValues(iArr);
            } else {
                anim2.setIntValues(valueFrom);
            }
        } else if (hasTo) {
            if (toType == 5) {
                valueTo = (int) a.getDimension(6, 0.0f);
                c = 0;
            } else if (toType < 28 || toType > 31) {
                c = 0;
                valueTo = a.getInt(6, 0);
            } else {
                c = 0;
                valueTo = a.getColor(6, 0);
            }
            int[] iArr2 = new int[1];
            iArr2[c] = valueTo;
            anim2.setIntValues(iArr2);
        }
        anim2.setDuration(duration);
        anim2.setStartDelay(startDelay);
        if (a.hasValue(3)) {
            anim2.setRepeatCount(a.getInt(3, 0));
        }
        if (a.hasValue(4)) {
            anim2.setRepeatMode(a.getInt(4, 1));
        }
        int resID = a.getResourceId(0, 0);
        if (resID > 0) {
            anim2.setInterpolator(AnimationUtils.loadInterpolator(context, resID));
        }
        a.recycle();
        return anim2;
    }
}
