package com.transitionseverywhere.utils;

import android.graphics.PointF;
import android.transition.ChangeBounds;
import android.util.Property;
import android.view.View;

/* loaded from: classes2.dex */
class ViewUtilsLollipopMr1 extends ViewUtilsLollipop {
    private static final PointF TEMP_POINT_F = new PointF();
    private static final Property<View, PointF> POSITION_PROPERTY = getChangeBoundsProperty("POSITION_PROPERTY");
    private static final Property<View, PointF> BOTTOM_RIGHT_PROPERTY = getChangeBoundsProperty("BOTTOM_RIGHT_ONLY_PROPERTY");

    ViewUtilsLollipopMr1() {
    }

    private static Property<View, PointF> getChangeBoundsProperty(String fieldName) {
        Object fieldValue = ReflectionUtils.getFieldValue(null, null, ReflectionUtils.getPrivateField(ChangeBounds.class, fieldName));
        if (!(fieldValue instanceof Property)) {
            return null;
        }
        Property<View, PointF> property = (Property) fieldValue;
        try {
            property.set(null, new PointF());
            return property;
        } catch (NullPointerException e) {
            return property;
        } catch (Exception e2) {
            return null;
        }
    }

    @Override // com.transitionseverywhere.utils.ViewUtils.BaseViewUtils
    public void setLeftTopRightBottom(View v, int left, int top, int right, int bottom) {
        Property<View, PointF> property;
        Property<View, PointF> property2 = POSITION_PROPERTY;
        if (property2 != null && (property = BOTTOM_RIGHT_PROPERTY) != null) {
            PointF pointF = TEMP_POINT_F;
            pointF.set(left, top);
            property2.set(v, pointF);
            pointF.set(right, bottom);
            property.set(v, pointF);
            return;
        }
        super.setLeftTopRightBottom(v, left, top, right, bottom);
    }
}
