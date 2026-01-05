package com.google.android.exoplayer2.source.hls;

import android.net.Uri;
import android.os.SystemClock;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.source.BehindLiveWindowException;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.chunk.Chunk;
import com.google.android.exoplayer2.source.chunk.ChunkedTrackBlacklistUtil;
import com.google.android.exoplayer2.source.chunk.DataChunk;
import com.google.android.exoplayer2.source.hls.playlist.HlsMasterPlaylist;
import com.google.android.exoplayer2.source.hls.playlist.HlsMediaPlaylist;
import com.google.android.exoplayer2.source.hls.playlist.HlsPlaylistTracker;
import com.google.android.exoplayer2.trackselection.BaseTrackSelection;
import com.google.android.exoplayer2.trackselection.TrackSelection;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.util.TimestampAdjuster;
import com.google.android.exoplayer2.util.UriUtil;
import com.google.android.exoplayer2.util.Util;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes2.dex */
class HlsChunkSource {
    private final DataSource encryptionDataSource;
    private byte[] encryptionIv;
    private String encryptionIvString;
    private byte[] encryptionKey;
    private Uri encryptionKeyUri;
    private HlsMasterPlaylist.HlsUrl expectedPlaylistUrl;
    private final HlsExtractorFactory extractorFactory;
    private IOException fatalError;
    private boolean independentSegments;
    private boolean isTimestampMaster;
    private long liveEdgeInPeriodTimeUs = C.TIME_UNSET;
    private final DataSource mediaDataSource;
    private final List<Format> muxedCaptionFormats;
    private final HlsPlaylistTracker playlistTracker;
    private byte[] scratchSpace;
    private boolean seenExpectedPlaylistError;
    private final TimestampAdjusterProvider timestampAdjusterProvider;
    private final TrackGroup trackGroup;
    private TrackSelection trackSelection;
    private final HlsMasterPlaylist.HlsUrl[] variants;

    public static final class HlsChunkHolder {
        public Chunk chunk;
        public boolean endOfStream;
        public HlsMasterPlaylist.HlsUrl playlist;

        public HlsChunkHolder() {
            clear();
        }

        public void clear() {
            this.chunk = null;
            this.endOfStream = false;
            this.playlist = null;
        }
    }

    public HlsChunkSource(HlsExtractorFactory extractorFactory, HlsPlaylistTracker playlistTracker, HlsMasterPlaylist.HlsUrl[] variants, HlsDataSourceFactory dataSourceFactory, TimestampAdjusterProvider timestampAdjusterProvider, List<Format> muxedCaptionFormats) {
        this.extractorFactory = extractorFactory;
        this.playlistTracker = playlistTracker;
        this.variants = variants;
        this.timestampAdjusterProvider = timestampAdjusterProvider;
        this.muxedCaptionFormats = muxedCaptionFormats;
        Format[] variantFormats = new Format[variants.length];
        int[] initialTrackSelection = new int[variants.length];
        for (int i = 0; i < variants.length; i++) {
            variantFormats[i] = variants[i].format;
            initialTrackSelection[i] = i;
        }
        this.mediaDataSource = dataSourceFactory.createDataSource(1);
        this.encryptionDataSource = dataSourceFactory.createDataSource(3);
        TrackGroup trackGroup = new TrackGroup(variantFormats);
        this.trackGroup = trackGroup;
        this.trackSelection = new InitializationTrackSelection(trackGroup, initialTrackSelection);
    }

    public void maybeThrowError() throws IOException {
        IOException iOException = this.fatalError;
        if (iOException != null) {
            throw iOException;
        }
        HlsMasterPlaylist.HlsUrl hlsUrl = this.expectedPlaylistUrl;
        if (hlsUrl != null && this.seenExpectedPlaylistError) {
            this.playlistTracker.maybeThrowPlaylistRefreshError(hlsUrl);
        }
    }

    public TrackGroup getTrackGroup() {
        return this.trackGroup;
    }

    public void selectTracks(TrackSelection trackSelection) {
        this.trackSelection = trackSelection;
    }

    public TrackSelection getTrackSelection() {
        return this.trackSelection;
    }

    public void reset() {
        this.fatalError = null;
    }

    public void setIsTimestampMaster(boolean isTimestampMaster) {
        this.isTimestampMaster = isTimestampMaster;
    }

    public void getNextChunk(HlsMediaChunk previous, long playbackPositionUs, long loadPositionUs, HlsChunkHolder out) {
        long timeToLiveEdgeUs;
        long bufferedDurationUs;
        long chunkMediaSequence;
        int selectedVariantIndex;
        HlsMasterPlaylist.HlsUrl selectedUrl;
        long startOfPlaylistInPeriodUs;
        long chunkMediaSequence2;
        HlsMediaPlaylist mediaPlaylist;
        int oldVariantIndex;
        int oldVariantIndex2 = previous == null ? -1 : this.trackGroup.indexOf(previous.trackFormat);
        long bufferedDurationUs2 = loadPositionUs - playbackPositionUs;
        long timeToLiveEdgeUs2 = resolveTimeToLiveEdgeUs(playbackPositionUs);
        if (previous != null && !this.independentSegments) {
            long subtractedDurationUs = previous.getDurationUs();
            long bufferedDurationUs3 = Math.max(0L, bufferedDurationUs2 - subtractedDurationUs);
            if (timeToLiveEdgeUs2 == C.TIME_UNSET) {
                timeToLiveEdgeUs = timeToLiveEdgeUs2;
                bufferedDurationUs = bufferedDurationUs3;
            } else {
                timeToLiveEdgeUs = Math.max(0L, timeToLiveEdgeUs2 - subtractedDurationUs);
                bufferedDurationUs = bufferedDurationUs3;
            }
        } else {
            timeToLiveEdgeUs = timeToLiveEdgeUs2;
            bufferedDurationUs = bufferedDurationUs2;
        }
        this.trackSelection.updateSelectedTrack(playbackPositionUs, bufferedDurationUs, timeToLiveEdgeUs);
        int selectedVariantIndex2 = this.trackSelection.getSelectedIndexInTrackGroup();
        boolean switchingVariant = oldVariantIndex2 != selectedVariantIndex2;
        HlsMasterPlaylist.HlsUrl selectedUrl2 = this.variants[selectedVariantIndex2];
        if (!this.playlistTracker.isSnapshotValid(selectedUrl2)) {
            out.playlist = selectedUrl2;
            this.seenExpectedPlaylistError = (this.expectedPlaylistUrl == selectedUrl2) & this.seenExpectedPlaylistError;
            this.expectedPlaylistUrl = selectedUrl2;
            return;
        }
        HlsMediaPlaylist mediaPlaylist2 = this.playlistTracker.getPlaylistSnapshot(selectedUrl2);
        this.independentSegments = mediaPlaylist2.hasIndependentSegmentsTag;
        updateLiveEdgeTimeUs(mediaPlaylist2);
        long startOfPlaylistInPeriodUs2 = mediaPlaylist2.startTimeUs - this.playlistTracker.getInitialStartTimeUs();
        if (previous == null || switchingVariant) {
            long endOfPlaylistInPeriodUs = mediaPlaylist2.durationUs + startOfPlaylistInPeriodUs2;
            long targetPositionInPeriodUs = (previous == null || this.independentSegments) ? loadPositionUs : previous.startTimeUs;
            if (!mediaPlaylist2.hasEndTag && targetPositionInPeriodUs >= endOfPlaylistInPeriodUs) {
                long j = mediaPlaylist2.mediaSequence;
                long endOfPlaylistInPeriodUs2 = mediaPlaylist2.segments.size();
                chunkMediaSequence = j + endOfPlaylistInPeriodUs2;
            } else {
                long endOfPlaylistInPeriodUs3 = targetPositionInPeriodUs - startOfPlaylistInPeriodUs2;
                long chunkMediaSequence3 = Util.binarySearchFloor((List<? extends Comparable<? super Long>>) mediaPlaylist2.segments, Long.valueOf(endOfPlaylistInPeriodUs3), true, !this.playlistTracker.isLive() || previous == null) + mediaPlaylist2.mediaSequence;
                if (chunkMediaSequence3 < mediaPlaylist2.mediaSequence && previous != null) {
                    selectedVariantIndex2 = oldVariantIndex2;
                    HlsMasterPlaylist.HlsUrl selectedUrl3 = this.variants[selectedVariantIndex2];
                    HlsMediaPlaylist mediaPlaylist3 = this.playlistTracker.getPlaylistSnapshot(selectedUrl3);
                    long startOfPlaylistInPeriodUs3 = mediaPlaylist3.startTimeUs - this.playlistTracker.getInitialStartTimeUs();
                    chunkMediaSequence = previous.getNextChunkIndex();
                    startOfPlaylistInPeriodUs2 = startOfPlaylistInPeriodUs3;
                    selectedUrl2 = selectedUrl3;
                    mediaPlaylist2 = mediaPlaylist3;
                } else {
                    selectedVariantIndex2 = selectedVariantIndex2;
                    chunkMediaSequence = chunkMediaSequence3;
                }
            }
            selectedVariantIndex = selectedVariantIndex2;
            selectedUrl = selectedUrl2;
            startOfPlaylistInPeriodUs = startOfPlaylistInPeriodUs2;
            chunkMediaSequence2 = chunkMediaSequence;
            mediaPlaylist = mediaPlaylist2;
        } else {
            selectedVariantIndex = selectedVariantIndex2;
            selectedUrl = selectedUrl2;
            startOfPlaylistInPeriodUs = startOfPlaylistInPeriodUs2;
            chunkMediaSequence2 = previous.getNextChunkIndex();
            mediaPlaylist = mediaPlaylist2;
        }
        if (chunkMediaSequence2 < mediaPlaylist.mediaSequence) {
            this.fatalError = new BehindLiveWindowException();
            return;
        }
        int chunkIndex = (int) (chunkMediaSequence2 - mediaPlaylist.mediaSequence);
        if (chunkIndex < mediaPlaylist.segments.size()) {
            this.seenExpectedPlaylistError = false;
            this.expectedPlaylistUrl = null;
            HlsMediaPlaylist.Segment segment = mediaPlaylist.segments.get(chunkIndex);
            if (segment.fullSegmentEncryptionKeyUri != null) {
                Uri keyUri = UriUtil.resolveToUri(mediaPlaylist.baseUri, segment.fullSegmentEncryptionKeyUri);
                if (keyUri.equals(this.encryptionKeyUri)) {
                    if (!Util.areEqual(segment.encryptionIV, this.encryptionIvString)) {
                        setEncryptionData(keyUri, segment.encryptionIV, this.encryptionKey);
                    }
                } else {
                    out.chunk = newEncryptionKeyChunk(keyUri, segment.encryptionIV, selectedVariantIndex, this.trackSelection.getSelectionReason(), this.trackSelection.getSelectionData());
                    return;
                }
            } else {
                clearEncryptionData();
            }
            DataSpec initDataSpec = null;
            HlsMediaPlaylist.Segment initSegment = segment.initializationSegment;
            if (initSegment == null) {
                oldVariantIndex = oldVariantIndex2;
            } else {
                Uri initSegmentUri = UriUtil.resolveToUri(mediaPlaylist.baseUri, initSegment.url);
                oldVariantIndex = oldVariantIndex2;
                initDataSpec = new DataSpec(initSegmentUri, initSegment.byterangeOffset, initSegment.byterangeLength, null);
            }
            long segmentStartTimeInPeriodUs = startOfPlaylistInPeriodUs + segment.relativeStartTimeUs;
            int discontinuitySequence = mediaPlaylist.discontinuitySequence + segment.relativeDiscontinuitySequence;
            TimestampAdjuster timestampAdjuster = this.timestampAdjusterProvider.getAdjuster(discontinuitySequence);
            Uri chunkUri = UriUtil.resolveToUri(mediaPlaylist.baseUri, segment.url);
            DataSpec dataSpec = new DataSpec(chunkUri, segment.byterangeOffset, segment.byterangeLength, null);
            out.chunk = new HlsMediaChunk(this.extractorFactory, this.mediaDataSource, dataSpec, initDataSpec, selectedUrl, this.muxedCaptionFormats, this.trackSelection.getSelectionReason(), this.trackSelection.getSelectionData(), segmentStartTimeInPeriodUs, segmentStartTimeInPeriodUs + segment.durationUs, chunkMediaSequence2, discontinuitySequence, segment.hasGapTag, this.isTimestampMaster, timestampAdjuster, previous, mediaPlaylist.drmInitData, this.encryptionKey, this.encryptionIv);
            return;
        }
        if (mediaPlaylist.hasEndTag) {
            out.endOfStream = true;
            return;
        }
        out.playlist = selectedUrl;
        this.seenExpectedPlaylistError &= this.expectedPlaylistUrl == selectedUrl;
        this.expectedPlaylistUrl = selectedUrl;
    }

    public void onChunkLoadCompleted(Chunk chunk) {
        if (chunk instanceof EncryptionKeyChunk) {
            EncryptionKeyChunk encryptionKeyChunk = (EncryptionKeyChunk) chunk;
            this.scratchSpace = encryptionKeyChunk.getDataHolder();
            setEncryptionData(encryptionKeyChunk.dataSpec.uri, encryptionKeyChunk.iv, encryptionKeyChunk.getResult());
        }
    }

    public boolean onChunkLoadError(Chunk chunk, boolean cancelable, IOException error) {
        if (cancelable) {
            TrackSelection trackSelection = this.trackSelection;
            if (ChunkedTrackBlacklistUtil.maybeBlacklistTrack(trackSelection, trackSelection.indexOf(this.trackGroup.indexOf(chunk.trackFormat)), error)) {
                return true;
            }
        }
        return false;
    }

    public boolean onPlaylistError(HlsMasterPlaylist.HlsUrl url, boolean shouldBlacklist) {
        int trackSelectionIndex;
        int trackGroupIndex = this.trackGroup.indexOf(url.format);
        if (trackGroupIndex == -1 || (trackSelectionIndex = this.trackSelection.indexOf(trackGroupIndex)) == -1) {
            return true;
        }
        this.seenExpectedPlaylistError |= this.expectedPlaylistUrl == url;
        return !shouldBlacklist || this.trackSelection.blacklist(trackSelectionIndex, ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS);
    }

    private long resolveTimeToLiveEdgeUs(long playbackPositionUs) {
        long j = this.liveEdgeInPeriodTimeUs;
        boolean resolveTimeToLiveEdgePossible = j != C.TIME_UNSET;
        return resolveTimeToLiveEdgePossible ? j - playbackPositionUs : C.TIME_UNSET;
    }

    private void updateLiveEdgeTimeUs(HlsMediaPlaylist mediaPlaylist) {
        this.liveEdgeInPeriodTimeUs = mediaPlaylist.hasEndTag ? C.TIME_UNSET : mediaPlaylist.getEndTimeUs() - this.playlistTracker.getInitialStartTimeUs();
    }

    private EncryptionKeyChunk newEncryptionKeyChunk(Uri keyUri, String iv, int variantIndex, int trackSelectionReason, Object trackSelectionData) {
        DataSpec dataSpec = new DataSpec(keyUri, 0L, -1L, null, 1);
        return new EncryptionKeyChunk(this.encryptionDataSource, dataSpec, this.variants[variantIndex].format, trackSelectionReason, trackSelectionData, this.scratchSpace, iv);
    }

    private void setEncryptionData(Uri keyUri, String iv, byte[] secretKey) {
        String trimmedIv;
        if (Util.toLowerInvariant(iv).startsWith("0x")) {
            trimmedIv = iv.substring(2);
        } else {
            trimmedIv = iv;
        }
        byte[] ivData = new BigInteger(trimmedIv, 16).toByteArray();
        byte[] ivDataWithPadding = new byte[16];
        int offset = ivData.length > 16 ? ivData.length - 16 : 0;
        System.arraycopy(ivData, offset, ivDataWithPadding, (ivDataWithPadding.length - ivData.length) + offset, ivData.length - offset);
        this.encryptionKeyUri = keyUri;
        this.encryptionKey = secretKey;
        this.encryptionIvString = iv;
        this.encryptionIv = ivDataWithPadding;
    }

    private void clearEncryptionData() {
        this.encryptionKeyUri = null;
        this.encryptionKey = null;
        this.encryptionIvString = null;
        this.encryptionIv = null;
    }

    private static final class InitializationTrackSelection extends BaseTrackSelection {
        private int selectedIndex;

        public InitializationTrackSelection(TrackGroup group, int[] tracks) {
            super(group, tracks);
            this.selectedIndex = indexOf(group.getFormat(0));
        }

        @Override // com.google.android.exoplayer2.trackselection.TrackSelection
        public void updateSelectedTrack(long playbackPositionUs, long bufferedDurationUs, long availableDurationUs) {
            long nowMs = SystemClock.elapsedRealtime();
            if (!isBlacklisted(this.selectedIndex, nowMs)) {
                return;
            }
            for (int i = this.length - 1; i >= 0; i--) {
                if (!isBlacklisted(i, nowMs)) {
                    this.selectedIndex = i;
                    return;
                }
            }
            throw new IllegalStateException();
        }

        @Override // com.google.android.exoplayer2.trackselection.TrackSelection
        public int getSelectedIndex() {
            return this.selectedIndex;
        }

        @Override // com.google.android.exoplayer2.trackselection.TrackSelection
        public int getSelectionReason() {
            return 0;
        }

        @Override // com.google.android.exoplayer2.trackselection.TrackSelection
        public Object getSelectionData() {
            return null;
        }
    }

    private static final class EncryptionKeyChunk extends DataChunk {
        public final String iv;
        private byte[] result;

        public EncryptionKeyChunk(DataSource dataSource, DataSpec dataSpec, Format trackFormat, int trackSelectionReason, Object trackSelectionData, byte[] scratchSpace, String iv) {
            super(dataSource, dataSpec, 3, trackFormat, trackSelectionReason, trackSelectionData, scratchSpace);
            this.iv = iv;
        }

        @Override // com.google.android.exoplayer2.source.chunk.DataChunk
        protected void consume(byte[] data, int limit) throws IOException {
            this.result = Arrays.copyOf(data, limit);
        }

        public byte[] getResult() {
            return this.result;
        }
    }
}
