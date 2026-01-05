package com.google.android.exoplayer2.audio;

import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.drm.DrmInitData;
import com.google.android.exoplayer2.util.MimeTypes;
import com.google.android.exoplayer2.util.ParsableBitArray;
import en.openvem.standardv2.R2;
import java.nio.ByteBuffer;
import java.util.Arrays;

/* loaded from: classes2.dex */
public final class DtsUtil {
    private static final byte FIRST_BYTE_14B_BE = 31;
    private static final byte FIRST_BYTE_14B_LE = -1;
    private static final byte FIRST_BYTE_BE = 127;
    private static final byte FIRST_BYTE_LE = -2;
    private static final int SYNC_VALUE_14B_BE = 536864768;
    private static final int SYNC_VALUE_14B_LE = -14745368;
    private static final int SYNC_VALUE_BE = 2147385345;
    private static final int SYNC_VALUE_LE = -25230976;
    private static final int[] CHANNELS_BY_AMODE = {1, 2, 2, 2, 2, 3, 3, 4, 4, 5, 6, 6, 6, 7, 8, 8};
    private static final int[] SAMPLE_RATE_BY_SFREQ = {-1, 8000, 16000, 32000, -1, -1, 11025, 22050, 44100, -1, -1, 12000, 24000, 48000, -1, -1};
    private static final int[] TWICE_BITRATE_KBPS_BY_RATE = {64, 112, 128, 192, 224, 256, 384, R2.attr.itemTextAppearanceActive, 512, R2.attr.passwordToggleEnabled, R2.attr.slideEdge, R2.attr.toScene, 1024, R2.color.mtrl_btn_text_btn_ripple_color, R2.dimen.abc_button_padding_horizontal_material, R2.dimen.s4, R2.drawable.smoke_ic_bottom, 2048, R2.id.dialog_login_new_5, R2.id.item_internet_test_top, R2.id.item_set_inter_test_app_exit, R2.id.ll_home_small_top, R2.id.loading_dot1, R2.id.pos_retime_right, R2.id.search_src_text, R2.layout.small_top_shopping_cart, 4096, R2.styleable.SearchView_queryBackground, 7680};

    public static boolean isSyncWord(int word) {
        return word == SYNC_VALUE_BE || word == SYNC_VALUE_LE || word == SYNC_VALUE_14B_BE || word == SYNC_VALUE_14B_LE;
    }

    public static Format parseDtsFormat(byte[] frame, String trackId, String language, DrmInitData drmInitData) {
        ParsableBitArray frameBits = getNormalizedFrameHeader(frame);
        frameBits.skipBits(60);
        int amode = frameBits.readBits(6);
        int channelCount = CHANNELS_BY_AMODE[amode];
        int sfreq = frameBits.readBits(4);
        int sampleRate = SAMPLE_RATE_BY_SFREQ[sfreq];
        int rate = frameBits.readBits(5);
        int[] iArr = TWICE_BITRATE_KBPS_BY_RATE;
        int bitrate = rate >= iArr.length ? -1 : (iArr[rate] * 1000) / 2;
        frameBits.skipBits(10);
        return Format.createAudioSampleFormat(trackId, MimeTypes.AUDIO_DTS, null, bitrate, -1, channelCount + (frameBits.readBits(2) > 0 ? 1 : 0), sampleRate, null, drmInitData, 0, language);
    }

    public static int parseDtsAudioSampleCount(byte[] data) {
        int nblks;
        switch (data[0]) {
            case -2:
                int nblks2 = data[5];
                nblks = ((nblks2 & 1) << 6) | ((data[4] & 252) >> 2);
                break;
            case -1:
                int nblks3 = data[4];
                nblks = ((nblks3 & 7) << 4) | ((data[7] & 60) >> 2);
                break;
            case 31:
                int nblks4 = data[5];
                nblks = ((nblks4 & 7) << 4) | ((data[6] & 60) >> 2);
                break;
            default:
                nblks = ((data[4] & 1) << 6) | ((data[5] & 252) >> 2);
                break;
        }
        return (nblks + 1) * 32;
    }

    public static int parseDtsAudioSampleCount(ByteBuffer buffer) {
        int nblks;
        int position = buffer.position();
        switch (buffer.get(position)) {
            case -2:
                int nblks2 = position + 5;
                nblks = ((buffer.get(nblks2) & 1) << 6) | ((buffer.get(position + 4) & 252) >> 2);
                break;
            case -1:
                int nblks3 = position + 4;
                nblks = ((buffer.get(nblks3) & 7) << 4) | ((buffer.get(position + 7) & 60) >> 2);
                break;
            case 31:
                int nblks4 = position + 5;
                nblks = ((buffer.get(nblks4) & 7) << 4) | ((buffer.get(position + 6) & 60) >> 2);
                break;
            default:
                nblks = ((buffer.get(position + 4) & 1) << 6) | ((buffer.get(position + 5) & 252) >> 2);
                break;
        }
        return (nblks + 1) * 32;
    }

    public static int getDtsFrameSize(byte[] data) {
        int fsize;
        boolean uses14BitPerWord = false;
        switch (data[0]) {
            case -2:
                int fsize2 = data[4];
                fsize = (((fsize2 & 3) << 12) | ((data[7] & 255) << 4) | ((data[6] & 240) >> 4)) + 1;
                break;
            case -1:
                int fsize3 = data[7];
                fsize = (((fsize3 & 3) << 12) | ((data[6] & 255) << 4) | ((data[9] & 60) >> 2)) + 1;
                uses14BitPerWord = true;
                break;
            case 31:
                int fsize4 = data[6];
                fsize = (((fsize4 & 3) << 12) | ((data[7] & 255) << 4) | ((data[8] & 60) >> 2)) + 1;
                uses14BitPerWord = true;
                break;
            default:
                fsize = (((data[5] & 3) << 12) | ((data[6] & 255) << 4) | ((data[7] & 240) >> 4)) + 1;
                break;
        }
        return uses14BitPerWord ? (fsize * 16) / 14 : fsize;
    }

    private static ParsableBitArray getNormalizedFrameHeader(byte[] frameHeader) {
        if (frameHeader[0] == 127) {
            return new ParsableBitArray(frameHeader);
        }
        byte[] frameHeader2 = Arrays.copyOf(frameHeader, frameHeader.length);
        if (isLittleEndianFrameHeader(frameHeader2)) {
            for (int i = 0; i < frameHeader2.length - 1; i += 2) {
                byte temp = frameHeader2[i];
                frameHeader2[i] = frameHeader2[i + 1];
                frameHeader2[i + 1] = temp;
            }
        }
        ParsableBitArray frameBits = new ParsableBitArray(frameHeader2);
        if (frameHeader2[0] == 31) {
            ParsableBitArray scratchBits = new ParsableBitArray(frameHeader2);
            while (scratchBits.bitsLeft() >= 16) {
                scratchBits.skipBits(2);
                frameBits.putInt(scratchBits.readBits(14), 14);
            }
        }
        frameBits.reset(frameHeader2);
        return frameBits;
    }

    private static boolean isLittleEndianFrameHeader(byte[] frameHeader) {
        return frameHeader[0] == -2 || frameHeader[0] == -1;
    }

    private DtsUtil() {
    }
}
