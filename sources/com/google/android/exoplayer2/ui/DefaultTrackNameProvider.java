package com.google.android.exoplayer2.ui;

import android.content.res.Resources;
import android.text.TextUtils;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.util.Assertions;
import com.google.android.exoplayer2.util.MimeTypes;
import com.google.android.exoplayer2.util.Util;
import java.util.Locale;

/* loaded from: classes2.dex */
public class DefaultTrackNameProvider implements TrackNameProvider {
    private final Resources resources;

    public DefaultTrackNameProvider(Resources resources) {
        this.resources = (Resources) Assertions.checkNotNull(resources);
    }

    @Override // com.google.android.exoplayer2.ui.TrackNameProvider
    public String getTrackName(Format format) throws Resources.NotFoundException {
        String trackName;
        int trackType = inferPrimaryTrackType(format);
        if (trackType == 2) {
            trackName = joinWithSeparator(buildResolutionString(format), buildBitrateString(format));
        } else if (trackType == 1) {
            trackName = joinWithSeparator(buildLanguageString(format), buildAudioChannelString(format), buildBitrateString(format));
        } else {
            trackName = buildLanguageString(format);
        }
        return trackName.length() == 0 ? this.resources.getString(R.string.exo_track_unknown) : trackName;
    }

    private String buildResolutionString(Format format) {
        int width = format.width;
        int height = format.height;
        return (width == -1 || height == -1) ? "" : this.resources.getString(R.string.exo_track_resolution, Integer.valueOf(width), Integer.valueOf(height));
    }

    private String buildBitrateString(Format format) {
        int bitrate = format.bitrate;
        return bitrate == -1 ? "" : this.resources.getString(R.string.exo_track_bitrate, Float.valueOf(bitrate / 1000000.0f));
    }

    private String buildAudioChannelString(Format format) {
        int channelCount = format.channelCount;
        if (channelCount == -1 || channelCount < 1) {
            return "";
        }
        switch (channelCount) {
            case 1:
                return this.resources.getString(R.string.exo_track_mono);
            case 2:
                return this.resources.getString(R.string.exo_track_stereo);
            case 3:
            case 4:
            case 5:
            default:
                return this.resources.getString(R.string.exo_track_surround);
            case 6:
            case 7:
                return this.resources.getString(R.string.exo_track_surround_5_point_1);
            case 8:
                return this.resources.getString(R.string.exo_track_surround_7_point_1);
        }
    }

    private String buildLanguageString(Format format) {
        String language = format.language;
        if (TextUtils.isEmpty(language) || C.LANGUAGE_UNDETERMINED.equals(language)) {
            return "";
        }
        return buildLanguageString(language);
    }

    private String buildLanguageString(String language) {
        Locale locale = Util.SDK_INT >= 21 ? Locale.forLanguageTag(language) : new Locale(language);
        return locale.getDisplayLanguage();
    }

    private String joinWithSeparator(String... items) throws Resources.NotFoundException {
        String itemList = "";
        for (String item : items) {
            if (item.length() > 0) {
                if (TextUtils.isEmpty(itemList)) {
                    itemList = item;
                } else {
                    itemList = this.resources.getString(R.string.exo_item_list, itemList, item);
                }
            }
        }
        return itemList;
    }

    private static int inferPrimaryTrackType(Format format) {
        int trackType = MimeTypes.getTrackType(format.sampleMimeType);
        if (trackType != -1) {
            return trackType;
        }
        if (MimeTypes.getVideoMediaMimeType(format.codecs) != null) {
            return 2;
        }
        if (MimeTypes.getAudioMediaMimeType(format.codecs) != null) {
            return 1;
        }
        if (format.width == -1 && format.height == -1) {
            return (format.channelCount == -1 && format.sampleRate == -1) ? -1 : 1;
        }
        return 2;
    }
}
