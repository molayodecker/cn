package androidx.core.graphics;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.graphics.fonts.FontStyle;
import androidx.core.content.res.FontResourcesParserCompat;
import androidx.core.provider.FontsContractCompat;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes2.dex */
public class TypefaceCompatApi29Impl extends TypefaceCompatBaseImpl {
    @Override // androidx.core.graphics.TypefaceCompatBaseImpl
    protected FontsContractCompat.FontInfo findBestInfo(FontsContractCompat.FontInfo[] fonts, int style) {
        throw new RuntimeException("Do not use this function in API 29 or later.");
    }

    @Override // androidx.core.graphics.TypefaceCompatBaseImpl
    protected Typeface createFromInputStream(Context context, InputStream is) {
        throw new RuntimeException("Do not use this function in API 29 or later.");
    }

    /* JADX WARN: Code restructure failed: missing block: B:32:0x0068, code lost:
    
        if (r0 != null) goto L34;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x006a, code lost:
    
        return null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:35:0x006f, code lost:
    
        if ((r15 & 1) == 0) goto L37;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x0071, code lost:
    
        r5 = 700;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x0074, code lost:
    
        r5 = 400;
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x0078, code lost:
    
        if ((r15 & 2) == 0) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x007a, code lost:
    
        r4 = 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x007d, code lost:
    
        r3 = new android.graphics.fonts.FontStyle(r5, r4);
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x0091, code lost:
    
        return new android.graphics.Typeface.CustomFallbackBuilder(r0.build()).setStyle(r3).build();
     */
    @Override // androidx.core.graphics.TypefaceCompatBaseImpl
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public android.graphics.Typeface createFromFontInfo(android.content.Context r12, android.os.CancellationSignal r13, androidx.core.provider.FontsContractCompat.FontInfo[] r14, int r15) throws java.io.IOException {
        /*
            r11 = this;
            r0 = 0
            android.content.ContentResolver r1 = r12.getContentResolver()
            r2 = 0
            int r3 = r14.length     // Catch: java.lang.Exception -> L92
            r4 = 0
            r5 = 0
        L9:
            r6 = 1
            if (r5 >= r3) goto L68
            r7 = r14[r5]     // Catch: java.lang.Exception -> L92
            android.net.Uri r8 = r7.getUri()     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
            java.lang.String r9 = "r"
            android.os.ParcelFileDescriptor r8 = r1.openFileDescriptor(r8, r9, r13)     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
            if (r8 != 0) goto L21
            if (r8 == 0) goto L20
            r8.close()     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
        L20:
            goto L65
        L21:
            android.graphics.fonts.Font$Builder r9 = new android.graphics.fonts.Font$Builder     // Catch: java.lang.Throwable -> L58
            r9.<init>(r8)     // Catch: java.lang.Throwable -> L58
            int r10 = r7.getWeight()     // Catch: java.lang.Throwable -> L58
            android.graphics.fonts.Font$Builder r9 = r9.setWeight(r10)     // Catch: java.lang.Throwable -> L58
            boolean r10 = r7.isItalic()     // Catch: java.lang.Throwable -> L58
            if (r10 == 0) goto L35
            goto L36
        L35:
            r6 = 0
        L36:
            android.graphics.fonts.Font$Builder r6 = r9.setSlant(r6)     // Catch: java.lang.Throwable -> L58
            int r9 = r7.getTtcIndex()     // Catch: java.lang.Throwable -> L58
            android.graphics.fonts.Font$Builder r6 = r6.setTtcIndex(r9)     // Catch: java.lang.Throwable -> L58
            android.graphics.fonts.Font r6 = r6.build()     // Catch: java.lang.Throwable -> L58
            if (r0 != 0) goto L4f
            android.graphics.fonts.FontFamily$Builder r9 = new android.graphics.fonts.FontFamily$Builder     // Catch: java.lang.Throwable -> L58
            r9.<init>(r6)     // Catch: java.lang.Throwable -> L58
            r0 = r9
            goto L52
        L4f:
            r0.addFont(r6)     // Catch: java.lang.Throwable -> L58
        L52:
            if (r8 == 0) goto L57
            r8.close()     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
        L57:
            goto L65
        L58:
            r6 = move-exception
            if (r8 == 0) goto L63
            r8.close()     // Catch: java.lang.Throwable -> L5f
            goto L63
        L5f:
            r9 = move-exception
            r6.addSuppressed(r9)     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
        L63:
            throw r6     // Catch: java.io.IOException -> L64 java.lang.Exception -> L92
        L64:
            r6 = move-exception
        L65:
            int r5 = r5 + 1
            goto L9
        L68:
            if (r0 != 0) goto L6b
            return r2
        L6b:
            android.graphics.fonts.FontStyle r3 = new android.graphics.fonts.FontStyle     // Catch: java.lang.Exception -> L92
            r5 = r15 & 1
            if (r5 == 0) goto L74
            r5 = 700(0x2bc, float:9.81E-43)
            goto L76
        L74:
            r5 = 400(0x190, float:5.6E-43)
        L76:
            r7 = r15 & 2
            if (r7 == 0) goto L7c
            r4 = 1
            goto L7d
        L7c:
        L7d:
            r3.<init>(r5, r4)     // Catch: java.lang.Exception -> L92
            android.graphics.Typeface$CustomFallbackBuilder r4 = new android.graphics.Typeface$CustomFallbackBuilder     // Catch: java.lang.Exception -> L92
            android.graphics.fonts.FontFamily r5 = r0.build()     // Catch: java.lang.Exception -> L92
            r4.<init>(r5)     // Catch: java.lang.Exception -> L92
            android.graphics.Typeface$CustomFallbackBuilder r4 = r4.setStyle(r3)     // Catch: java.lang.Exception -> L92
            android.graphics.Typeface r2 = r4.build()     // Catch: java.lang.Exception -> L92
            return r2
        L92:
            r3 = move-exception
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: androidx.core.graphics.TypefaceCompatApi29Impl.createFromFontInfo(android.content.Context, android.os.CancellationSignal, androidx.core.provider.FontsContractCompat$FontInfo[], int):android.graphics.Typeface");
    }

    @Override // androidx.core.graphics.TypefaceCompatBaseImpl
    public Typeface createFromFontFamilyFilesResourceEntry(Context context, FontResourcesParserCompat.FontFamilyFilesResourceEntry familyEntry, Resources resources, int style) throws IOException {
        FontFamily.Builder familyBuilder = null;
        try {
            FontResourcesParserCompat.FontFileResourceEntry[] entries = familyEntry.getEntries();
            int length = entries.length;
            int i = 0;
            while (true) {
                int i2 = 1;
                if (i >= length) {
                    break;
                }
                FontResourcesParserCompat.FontFileResourceEntry entry = entries[i];
                try {
                    Font.Builder weight = new Font.Builder(resources, entry.getResourceId()).setWeight(entry.getWeight());
                    if (!entry.isItalic()) {
                        i2 = 0;
                    }
                    Font platformFont = weight.setSlant(i2).setTtcIndex(entry.getTtcIndex()).setFontVariationSettings(entry.getVariationSettings()).build();
                    if (familyBuilder == null) {
                        familyBuilder = new FontFamily.Builder(platformFont);
                    } else {
                        familyBuilder.addFont(platformFont);
                    }
                } catch (IOException e) {
                }
                i++;
            }
            if (familyBuilder == null) {
                return null;
            }
            FontStyle defaultStyle = new FontStyle((style & 1) != 0 ? 700 : 400, (style & 2) != 0 ? 1 : 0);
            return new Typeface.CustomFallbackBuilder(familyBuilder.build()).setStyle(defaultStyle).build();
        } catch (Exception e2) {
            return null;
        }
    }

    @Override // androidx.core.graphics.TypefaceCompatBaseImpl
    public Typeface createFromResourcesFontFile(Context context, Resources resources, int id, String path, int style) throws IOException {
        try {
            Font font = new Font.Builder(resources, id).build();
            FontFamily family = new FontFamily.Builder(font).build();
            return new Typeface.CustomFallbackBuilder(family).setStyle(font.getStyle()).build();
        } catch (Exception e) {
            return null;
        }
    }
}
