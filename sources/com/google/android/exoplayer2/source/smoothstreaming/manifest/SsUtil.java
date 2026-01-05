package com.google.android.exoplayer2.source.smoothstreaming.manifest;

import android.net.Uri;
import com.google.android.exoplayer2.util.Util;
import com.sun.org.apache.xml.internal.security.utils.Constants;

/* loaded from: classes2.dex */
public final class SsUtil {
    public static Uri fixManifestUri(Uri manifestUri) {
        if (Util.toLowerInvariant(manifestUri.getLastPathSegment()).matches("manifest(\\(.+\\))?")) {
            return manifestUri;
        }
        return Uri.withAppendedPath(manifestUri, Constants._TAG_MANIFEST);
    }

    private SsUtil() {
    }
}
