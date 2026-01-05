package com.google.android.exoplayer2.metadata;

import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.util.MimeTypes;

/* loaded from: classes2.dex */
public interface MetadataDecoderFactory {
    public static final MetadataDecoderFactory DEFAULT = new MetadataDecoderFactory() { // from class: com.google.android.exoplayer2.metadata.MetadataDecoderFactory.1
        @Override // com.google.android.exoplayer2.metadata.MetadataDecoderFactory
        public boolean supportsFormat(Format format) {
            String mimeType = format.sampleMimeType;
            return MimeTypes.APPLICATION_ID3.equals(mimeType) || MimeTypes.APPLICATION_EMSG.equals(mimeType) || MimeTypes.APPLICATION_SCTE35.equals(mimeType);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Removed duplicated region for block: B:14:0x0028  */
        @Override // com.google.android.exoplayer2.metadata.MetadataDecoderFactory
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        public com.google.android.exoplayer2.metadata.MetadataDecoder createDecoder(com.google.android.exoplayer2.Format r3) {
            /*
                r2 = this;
                java.lang.String r0 = r3.sampleMimeType
                int r1 = r0.hashCode()
                switch(r1) {
                    case -1248341703: goto L1e;
                    case 1154383568: goto L14;
                    case 1652648887: goto La;
                    default: goto L9;
                }
            L9:
                goto L28
            La:
                java.lang.String r1 = "application/x-scte35"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L9
                r0 = 2
                goto L29
            L14:
                java.lang.String r1 = "application/x-emsg"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L9
                r0 = 1
                goto L29
            L1e:
                java.lang.String r1 = "application/id3"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L9
                r0 = 0
                goto L29
            L28:
                r0 = -1
            L29:
                switch(r0) {
                    case 0: goto L40;
                    case 1: goto L3a;
                    case 2: goto L34;
                    default: goto L2c;
                }
            L2c:
                java.lang.IllegalArgumentException r0 = new java.lang.IllegalArgumentException
                java.lang.String r1 = "Attempted to create decoder for unsupported format"
                r0.<init>(r1)
                throw r0
            L34:
                com.google.android.exoplayer2.metadata.scte35.SpliceInfoDecoder r0 = new com.google.android.exoplayer2.metadata.scte35.SpliceInfoDecoder
                r0.<init>()
                return r0
            L3a:
                com.google.android.exoplayer2.metadata.emsg.EventMessageDecoder r0 = new com.google.android.exoplayer2.metadata.emsg.EventMessageDecoder
                r0.<init>()
                return r0
            L40:
                com.google.android.exoplayer2.metadata.id3.Id3Decoder r0 = new com.google.android.exoplayer2.metadata.id3.Id3Decoder
                r0.<init>()
                return r0
            */
            throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.metadata.MetadataDecoderFactory.AnonymousClass1.createDecoder(com.google.android.exoplayer2.Format):com.google.android.exoplayer2.metadata.MetadataDecoder");
        }
    };

    MetadataDecoder createDecoder(Format format);

    boolean supportsFormat(Format format);
}
