package com.airbnb.lottie.animation.keyframe;

import android.graphics.Color;
import android.graphics.Paint;
import com.airbnb.lottie.animation.keyframe.BaseKeyframeAnimation;
import com.airbnb.lottie.model.layer.BaseLayer;
import com.airbnb.lottie.parser.DropShadowEffect;
import com.airbnb.lottie.value.LottieFrameInfo;
import com.airbnb.lottie.value.LottieValueCallback;

/* loaded from: classes2.dex */
public class DropShadowKeyframeAnimation implements BaseKeyframeAnimation.AnimationListener {
    private static final double DEG_TO_RAD = 0.017453292519943295d;
    private final BaseKeyframeAnimation<Integer, Integer> color;
    private final BaseKeyframeAnimation<Float, Float> direction;
    private final BaseKeyframeAnimation<Float, Float> distance;
    private boolean isDirty = true;
    private final BaseKeyframeAnimation.AnimationListener listener;
    private final BaseKeyframeAnimation<Float, Float> opacity;
    private final BaseKeyframeAnimation<Float, Float> radius;

    public DropShadowKeyframeAnimation(BaseKeyframeAnimation.AnimationListener listener, BaseLayer layer, DropShadowEffect dropShadowEffect) {
        this.listener = listener;
        BaseKeyframeAnimation<Integer, Integer> baseKeyframeAnimationCreateAnimation = dropShadowEffect.getColor().createAnimation();
        this.color = baseKeyframeAnimationCreateAnimation;
        baseKeyframeAnimationCreateAnimation.addUpdateListener(this);
        layer.addAnimation(baseKeyframeAnimationCreateAnimation);
        BaseKeyframeAnimation<Float, Float> baseKeyframeAnimationCreateAnimation2 = dropShadowEffect.getOpacity().createAnimation();
        this.opacity = baseKeyframeAnimationCreateAnimation2;
        baseKeyframeAnimationCreateAnimation2.addUpdateListener(this);
        layer.addAnimation(baseKeyframeAnimationCreateAnimation2);
        BaseKeyframeAnimation<Float, Float> baseKeyframeAnimationCreateAnimation3 = dropShadowEffect.getDirection().createAnimation();
        this.direction = baseKeyframeAnimationCreateAnimation3;
        baseKeyframeAnimationCreateAnimation3.addUpdateListener(this);
        layer.addAnimation(baseKeyframeAnimationCreateAnimation3);
        BaseKeyframeAnimation<Float, Float> baseKeyframeAnimationCreateAnimation4 = dropShadowEffect.getDistance().createAnimation();
        this.distance = baseKeyframeAnimationCreateAnimation4;
        baseKeyframeAnimationCreateAnimation4.addUpdateListener(this);
        layer.addAnimation(baseKeyframeAnimationCreateAnimation4);
        BaseKeyframeAnimation<Float, Float> baseKeyframeAnimationCreateAnimation5 = dropShadowEffect.getRadius().createAnimation();
        this.radius = baseKeyframeAnimationCreateAnimation5;
        baseKeyframeAnimationCreateAnimation5.addUpdateListener(this);
        layer.addAnimation(baseKeyframeAnimationCreateAnimation5);
    }

    @Override // com.airbnb.lottie.animation.keyframe.BaseKeyframeAnimation.AnimationListener
    public void onValueChanged() {
        this.isDirty = true;
        this.listener.onValueChanged();
    }

    public void applyTo(Paint paint) {
        if (!this.isDirty) {
            return;
        }
        this.isDirty = false;
        double dFloatValue = this.direction.getValue().floatValue();
        Double.isNaN(dFloatValue);
        double directionRad = dFloatValue * DEG_TO_RAD;
        float distance = this.distance.getValue().floatValue();
        float x = ((float) Math.sin(directionRad)) * distance;
        float y = ((float) Math.cos(3.141592653589793d + directionRad)) * distance;
        int baseColor = this.color.getValue().intValue();
        int opacity = Math.round(this.opacity.getValue().floatValue());
        int color = Color.argb(opacity, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor));
        float radius = this.radius.getValue().floatValue();
        paint.setShadowLayer(radius, x, y, color);
    }

    public void setColorCallback(LottieValueCallback<Integer> callback) {
        this.color.setValueCallback(callback);
    }

    public void setOpacityCallback(final LottieValueCallback<Float> callback) {
        if (callback == null) {
            this.opacity.setValueCallback(null);
        } else {
            this.opacity.setValueCallback(new LottieValueCallback<Float>() { // from class: com.airbnb.lottie.animation.keyframe.DropShadowKeyframeAnimation.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.airbnb.lottie.value.LottieValueCallback
                public Float getValue(LottieFrameInfo<Float> frameInfo) {
                    Float value = (Float) callback.getValue(frameInfo);
                    if (value == null) {
                        return null;
                    }
                    return Float.valueOf(value.floatValue() * 2.55f);
                }
            });
        }
    }

    public void setDirectionCallback(LottieValueCallback<Float> callback) {
        this.direction.setValueCallback(callback);
    }

    public void setDistanceCallback(LottieValueCallback<Float> callback) {
        this.distance.setValueCallback(callback);
    }

    public void setRadiusCallback(LottieValueCallback<Float> callback) {
        this.radius.setValueCallback(callback);
    }
}
