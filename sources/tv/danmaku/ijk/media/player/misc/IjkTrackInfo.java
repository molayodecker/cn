package tv.danmaku.ijk.media.player.misc;

import android.text.TextUtils;
import com.google.android.exoplayer2.C;
import tv.danmaku.ijk.media.player.IjkMediaMeta;

/* loaded from: classes3.dex */
public class IjkTrackInfo implements ITrackInfo {
    private IjkMediaMeta.IjkStreamMeta mStreamMeta;
    private int mTrackType = 0;

    public IjkTrackInfo(IjkMediaMeta.IjkStreamMeta streamMeta) {
        this.mStreamMeta = streamMeta;
    }

    public void setMediaMeta(IjkMediaMeta.IjkStreamMeta streamMeta) {
        this.mStreamMeta = streamMeta;
    }

    @Override // tv.danmaku.ijk.media.player.misc.ITrackInfo
    public IMediaFormat getFormat() {
        return new IjkMediaFormat(this.mStreamMeta);
    }

    @Override // tv.danmaku.ijk.media.player.misc.ITrackInfo
    public String getLanguage() {
        IjkMediaMeta.IjkStreamMeta ijkStreamMeta = this.mStreamMeta;
        if (ijkStreamMeta == null || TextUtils.isEmpty(ijkStreamMeta.mLanguage)) {
            return C.LANGUAGE_UNDETERMINED;
        }
        return this.mStreamMeta.mLanguage;
    }

    @Override // tv.danmaku.ijk.media.player.misc.ITrackInfo
    public int getTrackType() {
        return this.mTrackType;
    }

    public void setTrackType(int trackType) {
        this.mTrackType = trackType;
    }

    public String toString() {
        return getClass().getSimpleName() + '{' + getInfoInline() + "}";
    }

    @Override // tv.danmaku.ijk.media.player.misc.ITrackInfo
    public String getInfoInline() {
        StringBuilder out = new StringBuilder(128);
        switch (this.mTrackType) {
            case 1:
                out.append("VIDEO");
                out.append(", ");
                out.append(this.mStreamMeta.getCodecShortNameInline());
                out.append(", ");
                out.append(this.mStreamMeta.getBitrateInline());
                out.append(", ");
                out.append(this.mStreamMeta.getResolutionInline());
                break;
            case 2:
                out.append("AUDIO");
                out.append(", ");
                out.append(this.mStreamMeta.getCodecShortNameInline());
                out.append(", ");
                out.append(this.mStreamMeta.getBitrateInline());
                out.append(", ");
                out.append(this.mStreamMeta.getSampleRateInline());
                break;
            case 3:
                out.append("TIMEDTEXT");
                out.append(", ");
                out.append(this.mStreamMeta.mLanguage);
                break;
            case 4:
                out.append("SUBTITLE");
                break;
            default:
                out.append("UNKNOWN");
                break;
        }
        return out.toString();
    }
}
