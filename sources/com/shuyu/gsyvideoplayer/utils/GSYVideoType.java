package com.shuyu.gsyvideoplayer.utils;

/* loaded from: classes2.dex */
public class GSYVideoType {
    public static final int GLSURFACE = 2;

    @Deprecated
    public static final int IJKEXOPLAYER = 2;
    public static final int IJKEXOPLAYER2 = 2;
    public static final int IJKPLAYER = 0;
    public static final int SCREEN_MATCH_FULL = -4;
    public static final int SCREEN_TYPE_16_9 = 1;
    public static final int SCREEN_TYPE_4_3 = 2;
    public static final int SCREEN_TYPE_DEFAULT = 0;
    public static final int SCREEN_TYPE_FULL = 4;
    public static final int SUFRACE = 1;
    public static final int SYSTEMPLAYER = 4;
    public static final int TEXTURE = 0;
    private static int TYPE = 0;
    private static boolean MEDIA_CODEC_FLAG = false;
    private static int sRenderType = 0;
    private static boolean sTextureMediaPlay = false;

    public static void enableMediaCodec() {
        MEDIA_CODEC_FLAG = true;
    }

    public static void disableMediaCodec() {
        MEDIA_CODEC_FLAG = false;
    }

    public static void enableMediaCodecTexture() {
        sTextureMediaPlay = true;
    }

    public static void disableMediaCodecTexture() {
        sTextureMediaPlay = false;
    }

    public static boolean isMediaCodec() {
        return MEDIA_CODEC_FLAG;
    }

    public static boolean isMediaCodecTexture() {
        return sTextureMediaPlay;
    }

    public static int getShowType() {
        return TYPE;
    }

    public static void setShowType(int type) {
        TYPE = type;
    }

    public static int getRenderType() {
        return sRenderType;
    }

    public static void setRenderType(int renderType) {
        sRenderType = renderType;
    }
}
