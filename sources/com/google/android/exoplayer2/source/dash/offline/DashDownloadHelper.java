package com.google.android.exoplayer2.source.dash.offline;

import android.net.Uri;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.offline.DownloadAction;
import com.google.android.exoplayer2.offline.DownloadHelper;
import com.google.android.exoplayer2.offline.TrackKey;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.source.dash.manifest.AdaptationSet;
import com.google.android.exoplayer2.source.dash.manifest.DashManifest;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.source.dash.manifest.Representation;
import com.google.android.exoplayer2.source.dash.manifest.RepresentationKey;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.ParsingLoadable;
import com.google.android.exoplayer2.util.Assertions;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

/* loaded from: classes.dex */
public final class DashDownloadHelper extends DownloadHelper {

    @MonotonicNonNull
    private DashManifest manifest;
    private final DataSource.Factory manifestDataSourceFactory;
    private final Uri uri;

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    public /* bridge */ /* synthetic */ DownloadAction getDownloadAction(byte[] bArr, List list) {
        return getDownloadAction(bArr, (List<TrackKey>) list);
    }

    public DashDownloadHelper(Uri uri, DataSource.Factory manifestDataSourceFactory) {
        this.uri = uri;
        this.manifestDataSourceFactory = manifestDataSourceFactory;
    }

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    protected void prepareInternal() throws IOException {
        this.manifest = (DashManifest) ParsingLoadable.load(this.manifestDataSourceFactory.createDataSource(), new DashManifestParser(), this.uri);
    }

    public DashManifest getManifest() {
        Assertions.checkNotNull(this.manifest);
        return this.manifest;
    }

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    public int getPeriodCount() {
        Assertions.checkNotNull(this.manifest);
        return this.manifest.getPeriodCount();
    }

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    public TrackGroupArray getTrackGroups(int periodIndex) {
        Assertions.checkNotNull(this.manifest);
        List<AdaptationSet> adaptationSets = this.manifest.getPeriod(periodIndex).adaptationSets;
        TrackGroup[] trackGroups = new TrackGroup[adaptationSets.size()];
        for (int i = 0; i < trackGroups.length; i++) {
            List<Representation> representations = adaptationSets.get(i).representations;
            Format[] formats = new Format[representations.size()];
            int representationsCount = representations.size();
            for (int j = 0; j < representationsCount; j++) {
                formats[j] = representations.get(j).format;
            }
            trackGroups[i] = new TrackGroup(formats);
        }
        return new TrackGroupArray(trackGroups);
    }

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    public DashDownloadAction getDownloadAction(byte[] data, List<TrackKey> trackKeys) {
        return new DashDownloadAction(this.uri, false, data, toRepresentationKeys(trackKeys));
    }

    @Override // com.google.android.exoplayer2.offline.DownloadHelper
    public DashDownloadAction getRemoveAction(byte[] data) {
        return new DashDownloadAction(this.uri, true, data, Collections.emptyList());
    }

    private static List<RepresentationKey> toRepresentationKeys(List<TrackKey> trackKeys) {
        List<RepresentationKey> representationKeys = new ArrayList<>(trackKeys.size());
        for (int i = 0; i < trackKeys.size(); i++) {
            TrackKey trackKey = trackKeys.get(i);
            representationKeys.add(new RepresentationKey(trackKey.periodIndex, trackKey.groupIndex, trackKey.trackIndex));
        }
        return representationKeys;
    }
}
