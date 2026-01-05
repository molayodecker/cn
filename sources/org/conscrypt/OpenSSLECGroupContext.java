package org.conscrypt;

import java.math.BigInteger;
import java.security.spec.ECField;
import java.security.spec.ECFieldFp;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.EllipticCurve;
import org.conscrypt.NativeRef;

/* loaded from: classes3.dex */
final class OpenSSLECGroupContext {
    private final NativeRef.EC_GROUP groupCtx;

    OpenSSLECGroupContext(NativeRef.EC_GROUP groupCtx) {
        this.groupCtx = groupCtx;
    }

    static OpenSSLECGroupContext getCurveByName(String curveName) {
        if ("secp256r1".equals(curveName)) {
            curveName = "prime256v1";
        }
        long ctx = NativeCrypto.EC_GROUP_new_by_curve_name(curveName);
        if (ctx == 0) {
            return null;
        }
        NativeRef.EC_GROUP groupRef = new NativeRef.EC_GROUP(ctx);
        return new OpenSSLECGroupContext(groupRef);
    }

    public boolean equals(Object o) {
        throw new IllegalArgumentException("OpenSSLECGroupContext.equals is not defined");
    }

    public int hashCode() {
        return super.hashCode();
    }

    NativeRef.EC_GROUP getNativeRef() {
        return this.groupCtx;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:47:0x010a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static org.conscrypt.OpenSSLECGroupContext getInstance(java.security.spec.ECParameterSpec r19) throws java.security.InvalidAlgorithmParameterException {
        /*
            Method dump skipped, instructions count: 402
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: org.conscrypt.OpenSSLECGroupContext.getInstance(java.security.spec.ECParameterSpec):org.conscrypt.OpenSSLECGroupContext");
    }

    ECParameterSpec getECParameterSpec() {
        String curveName = NativeCrypto.EC_GROUP_get_curve_name(this.groupCtx);
        byte[][] curveParams = NativeCrypto.EC_GROUP_get_curve(this.groupCtx);
        BigInteger p = new BigInteger(curveParams[0]);
        BigInteger a = new BigInteger(curveParams[1]);
        BigInteger b = new BigInteger(curveParams[2]);
        ECField field = new ECFieldFp(p);
        EllipticCurve curve = new EllipticCurve(field, a, b);
        OpenSSLECPointContext generatorCtx = new OpenSSLECPointContext(this, new NativeRef.EC_POINT(NativeCrypto.EC_GROUP_get_generator(this.groupCtx)));
        ECPoint generator = generatorCtx.getECPoint();
        BigInteger order = new BigInteger(NativeCrypto.EC_GROUP_get_order(this.groupCtx));
        BigInteger cofactor = new BigInteger(NativeCrypto.EC_GROUP_get_cofactor(this.groupCtx));
        ECParameterSpec spec = new ECParameterSpec(curve, generator, order, cofactor.intValue());
        Platform.setCurveName(spec, curveName);
        return spec;
    }
}
