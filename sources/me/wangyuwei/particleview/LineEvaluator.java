package me.wangyuwei.particleview;

import android.animation.TypeEvaluator;

/* loaded from: classes3.dex */
public class LineEvaluator implements TypeEvaluator<Particle> {
    @Override // android.animation.TypeEvaluator
    public Particle evaluate(float fraction, Particle startValue, Particle endValue) {
        Particle particle = new Particle();
        particle.x = startValue.x + ((endValue.x - startValue.x) * fraction);
        particle.y = startValue.y + ((endValue.y - startValue.y) * fraction);
        particle.radius = startValue.radius + ((endValue.radius - startValue.radius) * fraction);
        return particle;
    }
}
