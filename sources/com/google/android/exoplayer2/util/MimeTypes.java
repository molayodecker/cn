package com.google.android.exoplayer2.util;

import android.text.TextUtils;
import en.openvem.standardv2.R2;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public final class MimeTypes {
    public static final String APPLICATION_CAMERA_MOTION = "application/x-camera-motion";
    public static final String APPLICATION_CEA608 = "application/cea-608";
    public static final String APPLICATION_CEA708 = "application/cea-708";
    public static final String APPLICATION_DVBSUBS = "application/dvbsubs";
    public static final String APPLICATION_EMSG = "application/x-emsg";
    public static final String APPLICATION_EXIF = "application/x-exif";
    public static final String APPLICATION_ID3 = "application/id3";
    public static final String APPLICATION_M3U8 = "application/x-mpegURL";
    public static final String APPLICATION_MP4 = "application/mp4";
    public static final String APPLICATION_MP4CEA608 = "application/x-mp4-cea-608";
    public static final String APPLICATION_MP4VTT = "application/x-mp4-vtt";
    public static final String APPLICATION_MPD = "application/dash+xml";
    public static final String APPLICATION_PGS = "application/pgs";
    public static final String APPLICATION_RAWCC = "application/x-rawcc";
    public static final String APPLICATION_SCTE35 = "application/x-scte35";
    public static final String APPLICATION_SS = "application/vnd.ms-sstr+xml";
    public static final String APPLICATION_SUBRIP = "application/x-subrip";
    public static final String APPLICATION_TTML = "application/ttml+xml";
    public static final String APPLICATION_TX3G = "application/x-quicktime-tx3g";
    public static final String APPLICATION_VOBSUB = "application/vobsub";
    public static final String APPLICATION_WEBM = "application/webm";
    public static final String AUDIO_AAC = "audio/mp4a-latm";
    public static final String AUDIO_AC3 = "audio/ac3";
    public static final String AUDIO_ALAC = "audio/alac";
    public static final String AUDIO_ALAW = "audio/g711-alaw";
    public static final String AUDIO_AMR_NB = "audio/3gpp";
    public static final String AUDIO_AMR_WB = "audio/amr-wb";
    public static final String AUDIO_DTS = "audio/vnd.dts";
    public static final String AUDIO_DTS_EXPRESS = "audio/vnd.dts.hd;profile=lbr";
    public static final String AUDIO_DTS_HD = "audio/vnd.dts.hd";
    public static final String AUDIO_E_AC3 = "audio/eac3";
    public static final String AUDIO_E_AC3_JOC = "audio/eac3-joc";
    public static final String AUDIO_FLAC = "audio/flac";
    public static final String AUDIO_MLAW = "audio/g711-mlaw";
    public static final String AUDIO_MP4 = "audio/mp4";
    public static final String AUDIO_MPEG = "audio/mpeg";
    public static final String AUDIO_MPEG_L1 = "audio/mpeg-L1";
    public static final String AUDIO_MPEG_L2 = "audio/mpeg-L2";
    public static final String AUDIO_MSGSM = "audio/gsm";
    public static final String AUDIO_OPUS = "audio/opus";
    public static final String AUDIO_RAW = "audio/raw";
    public static final String AUDIO_TRUEHD = "audio/true-hd";
    public static final String AUDIO_UNKNOWN = "audio/x-unknown";
    public static final String AUDIO_VORBIS = "audio/vorbis";
    public static final String AUDIO_WEBM = "audio/webm";
    public static final String BASE_TYPE_APPLICATION = "application";
    public static final String BASE_TYPE_AUDIO = "audio";
    public static final String BASE_TYPE_TEXT = "text";
    public static final String BASE_TYPE_VIDEO = "video";
    public static final String TEXT_SSA = "text/x-ssa";
    public static final String TEXT_VTT = "text/vtt";
    public static final String VIDEO_H263 = "video/3gpp";
    public static final String VIDEO_H264 = "video/avc";
    public static final String VIDEO_H265 = "video/hevc";
    public static final String VIDEO_MP4 = "video/mp4";
    public static final String VIDEO_MP4V = "video/mp4v-es";
    public static final String VIDEO_MPEG = "video/mpeg";
    public static final String VIDEO_MPEG2 = "video/mpeg2";
    public static final String VIDEO_UNKNOWN = "video/x-unknown";
    public static final String VIDEO_VC1 = "video/wvc1";
    public static final String VIDEO_VP8 = "video/x-vnd.on2.vp8";
    public static final String VIDEO_VP9 = "video/x-vnd.on2.vp9";
    public static final String VIDEO_WEBM = "video/webm";
    private static final ArrayList<CustomMimeType> customMimeTypes = new ArrayList<>();

    public static void registerCustomMimeType(String mimeType, String codecPrefix, int trackType) {
        CustomMimeType customMimeType = new CustomMimeType(mimeType, codecPrefix, trackType);
        int customMimeTypeCount = customMimeTypes.size();
        int i = 0;
        while (true) {
            if (i >= customMimeTypeCount) {
                break;
            }
            ArrayList<CustomMimeType> arrayList = customMimeTypes;
            if (!mimeType.equals(arrayList.get(i).mimeType)) {
                i++;
            } else {
                arrayList.remove(i);
                break;
            }
        }
        customMimeTypes.add(customMimeType);
    }

    public static boolean isAudio(String mimeType) {
        return "audio".equals(getTopLevelType(mimeType));
    }

    public static boolean isVideo(String mimeType) {
        return "video".equals(getTopLevelType(mimeType));
    }

    public static boolean isText(String mimeType) {
        return BASE_TYPE_TEXT.equals(getTopLevelType(mimeType));
    }

    public static boolean isApplication(String mimeType) {
        return BASE_TYPE_APPLICATION.equals(getTopLevelType(mimeType));
    }

    public static String getVideoMediaMimeType(String codecs) throws NumberFormatException {
        if (codecs == null) {
            return null;
        }
        String[] codecList = Util.split(codecs, ",");
        for (String codec : codecList) {
            String mimeType = getMediaMimeType(codec);
            if (mimeType != null && isVideo(mimeType)) {
                return mimeType;
            }
        }
        return null;
    }

    public static String getAudioMediaMimeType(String codecs) throws NumberFormatException {
        if (codecs == null) {
            return null;
        }
        String[] codecList = Util.split(codecs, ",");
        for (String codec : codecList) {
            String mimeType = getMediaMimeType(codec);
            if (mimeType != null && isAudio(mimeType)) {
                return mimeType;
            }
        }
        return null;
    }

    public static String getMediaMimeType(String codec) throws NumberFormatException {
        if (codec == null) {
            return null;
        }
        String codec2 = codec.trim();
        if (codec2.startsWith("avc1") || codec2.startsWith("avc3")) {
            return VIDEO_H264;
        }
        if (codec2.startsWith("hev1") || codec2.startsWith("hvc1")) {
            return VIDEO_H265;
        }
        if (codec2.startsWith("vp9") || codec2.startsWith("vp09")) {
            return VIDEO_VP9;
        }
        if (codec2.startsWith("vp8") || codec2.startsWith("vp08")) {
            return VIDEO_VP8;
        }
        if (codec2.startsWith("mp4a")) {
            String mimeType = null;
            if (codec2.startsWith("mp4a.")) {
                String objectTypeString = codec2.substring(5);
                if (objectTypeString.length() >= 2) {
                    try {
                        String objectTypeHexString = Util.toUpperInvariant(objectTypeString.substring(0, 2));
                        int objectTypeInt = Integer.parseInt(objectTypeHexString, 16);
                        mimeType = getMimeTypeFromMp4ObjectType(objectTypeInt);
                    } catch (NumberFormatException e) {
                    }
                }
            }
            return mimeType == null ? AUDIO_AAC : mimeType;
        }
        if (codec2.startsWith("ac-3") || codec2.startsWith("dac3")) {
            return AUDIO_AC3;
        }
        if (codec2.startsWith("ec-3") || codec2.startsWith("dec3")) {
            return AUDIO_E_AC3;
        }
        if (codec2.startsWith("ec+3")) {
            return AUDIO_E_AC3_JOC;
        }
        if (codec2.startsWith("dtsc") || codec2.startsWith("dtse")) {
            return AUDIO_DTS;
        }
        if (codec2.startsWith("dtsh") || codec2.startsWith("dtsl")) {
            return AUDIO_DTS_HD;
        }
        if (codec2.startsWith("opus")) {
            return AUDIO_OPUS;
        }
        if (codec2.startsWith("vorbis")) {
            return AUDIO_VORBIS;
        }
        return getCustomMimeTypeForCodec(codec2);
    }

    public static String getMimeTypeFromMp4ObjectType(int objectType) {
        switch (objectType) {
            case 32:
                return VIDEO_MP4V;
            case 33:
                return VIDEO_H264;
            case 35:
                return VIDEO_H265;
            case 64:
            case 102:
            case 103:
            case 104:
                return AUDIO_AAC;
            case 96:
            case 97:
            case 98:
            case 99:
            case 100:
            case 101:
                return VIDEO_MPEG2;
            case 105:
            case 107:
                return AUDIO_MPEG;
            case 106:
                return VIDEO_MPEG;
            case R2.attr.buttonIconDimen /* 163 */:
                return VIDEO_VC1;
            case R2.attr.buttonStyle /* 165 */:
                return AUDIO_AC3;
            case R2.attr.buttonStyleSmall /* 166 */:
                return AUDIO_E_AC3;
            case R2.attr.cardBackgroundColor /* 169 */:
            case R2.attr.cardMaxElevation /* 172 */:
                return AUDIO_DTS;
            case R2.attr.cardCornerRadius /* 170 */:
            case R2.attr.cardElevation /* 171 */:
                return AUDIO_DTS_HD;
            case R2.attr.cardPreventCornerOverlap /* 173 */:
                return AUDIO_OPUS;
            case R2.attr.checkboxStyle /* 177 */:
                return VIDEO_VP9;
            default:
                return null;
        }
    }

    public static int getTrackType(String mimeType) {
        if (TextUtils.isEmpty(mimeType)) {
            return -1;
        }
        if (isAudio(mimeType)) {
            return 1;
        }
        if (isVideo(mimeType)) {
            return 2;
        }
        if (isText(mimeType) || APPLICATION_CEA608.equals(mimeType) || APPLICATION_CEA708.equals(mimeType) || APPLICATION_MP4CEA608.equals(mimeType) || APPLICATION_SUBRIP.equals(mimeType) || APPLICATION_TTML.equals(mimeType) || APPLICATION_TX3G.equals(mimeType) || APPLICATION_MP4VTT.equals(mimeType) || APPLICATION_RAWCC.equals(mimeType) || APPLICATION_VOBSUB.equals(mimeType) || APPLICATION_PGS.equals(mimeType) || APPLICATION_DVBSUBS.equals(mimeType)) {
            return 3;
        }
        if (APPLICATION_ID3.equals(mimeType) || APPLICATION_EMSG.equals(mimeType) || APPLICATION_SCTE35.equals(mimeType) || APPLICATION_CAMERA_MOTION.equals(mimeType)) {
            return 4;
        }
        return getTrackTypeForCustomMimeType(mimeType);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:23:0x0046  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static int getEncoding(java.lang.String r3) {
        /*
            int r0 = r3.hashCode()
            r1 = 0
            r2 = 5
            switch(r0) {
                case -2123537834: goto L3c;
                case -1095064472: goto L32;
                case 187078296: goto L28;
                case 1504578661: goto L1e;
                case 1505942594: goto L14;
                case 1556697186: goto La;
                default: goto L9;
            }
        L9:
            goto L46
        La:
            java.lang.String r0 = "audio/true-hd"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 5
            goto L47
        L14:
            java.lang.String r0 = "audio/vnd.dts.hd"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 4
            goto L47
        L1e:
            java.lang.String r0 = "audio/eac3"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 1
            goto L47
        L28:
            java.lang.String r0 = "audio/ac3"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 0
            goto L47
        L32:
            java.lang.String r0 = "audio/vnd.dts"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 3
            goto L47
        L3c:
            java.lang.String r0 = "audio/eac3-joc"
            boolean r0 = r3.equals(r0)
            if (r0 == 0) goto L9
            r0 = 2
            goto L47
        L46:
            r0 = -1
        L47:
            switch(r0) {
                case 0: goto L55;
                case 1: goto L53;
                case 2: goto L53;
                case 3: goto L51;
                case 4: goto L4e;
                case 5: goto L4b;
                default: goto L4a;
            }
        L4a:
            return r1
        L4b:
            r0 = 14
            return r0
        L4e:
            r0 = 8
            return r0
        L51:
            r0 = 7
            return r0
        L53:
            r0 = 6
            return r0
        L55:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.util.MimeTypes.getEncoding(java.lang.String):int");
    }

    public static int getTrackTypeOfCodec(String codec) {
        return getTrackType(getMediaMimeType(codec));
    }

    private static String getTopLevelType(String mimeType) {
        if (mimeType == null) {
            return null;
        }
        int indexOfSlash = mimeType.indexOf(47);
        if (indexOfSlash == -1) {
            throw new IllegalArgumentException("Invalid mime type: " + mimeType);
        }
        return mimeType.substring(0, indexOfSlash);
    }

    private static String getCustomMimeTypeForCodec(String codec) {
        int customMimeTypeCount = customMimeTypes.size();
        for (int i = 0; i < customMimeTypeCount; i++) {
            CustomMimeType customMimeType = customMimeTypes.get(i);
            if (codec.startsWith(customMimeType.codecPrefix)) {
                return customMimeType.mimeType;
            }
        }
        return null;
    }

    private static int getTrackTypeForCustomMimeType(String mimeType) {
        int customMimeTypeCount = customMimeTypes.size();
        for (int i = 0; i < customMimeTypeCount; i++) {
            CustomMimeType customMimeType = customMimeTypes.get(i);
            if (mimeType.equals(customMimeType.mimeType)) {
                return customMimeType.trackType;
            }
        }
        return -1;
    }

    private MimeTypes() {
    }

    private static final class CustomMimeType {
        public final String codecPrefix;
        public final String mimeType;
        public final int trackType;

        public CustomMimeType(String mimeType, String codecPrefix, int trackType) {
            this.mimeType = mimeType;
            this.codecPrefix = codecPrefix;
            this.trackType = trackType;
        }
    }
}
