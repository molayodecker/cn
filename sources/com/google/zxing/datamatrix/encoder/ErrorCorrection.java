package com.google.zxing.datamatrix.encoder;

import en.openvem.standardv2.R2;

/* loaded from: classes2.dex */
public final class ErrorCorrection {
    private static final int MODULO_VALUE = 301;
    private static final int[] FACTOR_SETS = {5, 7, 10, 11, 12, 14, 18, 20, 24, 28, 36, 42, 48, 56, 62, 68};
    private static final int[][] FACTORS = {new int[]{R2.attr.colorControlHighlight, 48, 15, 111, 62}, new int[]{23, 68, 144, 134, 240, 92, R2.attr.contentPaddingTop}, new int[]{28, 24, R2.attr.chipEndPadding, R2.attr.buttonStyleSmall, R2.attr.color, R2.attr.contentInsetStart, 116, 255, 110, 61}, new int[]{R2.attr.cardViewStyle, 138, 205, 12, R2.attr.chipSpacingHorizontal, R2.attr.buttonTintMode, 39, R2.attr.contentInsetEndWithActions, 60, 97, 120}, new int[]{41, R2.attr.boxStrokeWidth, R2.attr.buttonBarNeutralButtonStyle, 91, 61, 42, R2.attr.bottomNavigationStyle, R2.attr.closeIconEndPadding, 97, R2.attr.checkedChip, 100, R2.attr.content}, new int[]{R2.attr.buttonBarButtonStyle, 97, 192, 252, 95, 9, R2.attr.buttonBarNegativeButtonStyle, 119, 138, 45, 18, R2.attr.chipGroupStyle, 83, R2.attr.chipEndPadding}, new int[]{83, R2.attr.chipSpacingVertical, 100, 39, R2.attr.chipIconEnabled, 75, 66, 61, R2.attr.constraints, R2.attr.closeIconEndPadding, 109, 129, 94, R2.attr.contentPaddingTop, 225, 48, 90, R2.attr.chipIconEnabled}, new int[]{15, R2.attr.chipSpacingVertical, 244, 9, R2.attr.colorSecondary, 71, R2.attr.buttonTintMode, 2, R2.attr.chipIconEnabled, R2.attr.buttonBarStyle, R2.attr.boxStrokeWidth, R2.attr.boxBackgroundColor, 253, 79, 108, 82, 27, R2.attr.cardUseCompatPadding, R2.attr.chipGroupStyle, R2.attr.cardMaxElevation}, new int[]{52, R2.attr.chipIconTint, 88, 205, 109, 39, R2.attr.chainUseRtl, 21, R2.attr.buffered_color, R2.attr.chipStartPadding, 251, R2.attr.color, R2.attr.buffered_color, 21, 5, R2.attr.cardMaxElevation, R2.attr.contentPaddingTop, 124, 12, R2.attr.checkedIconVisible, R2.attr.chipCornerRadius, 96, 50, R2.attr.chipSpacing}, new int[]{R2.attr.closeIcon, R2.attr.colorPrimary, 43, 97, 71, 96, 103, R2.attr.cardUseCompatPadding, 37, R2.attr.boxCornerRadiusTopStart, R2.attr.cardCornerRadius, 53, 75, 34, R2.attr.contentInsetStartWithNavigation, 121, 17, 138, 110, R2.attr.closeIconEndPadding, R2.attr.bottomAppBarStyle, R2.attr.behavior_skipCollapsed, 120, R2.attr.boxCornerRadiusTopStart, R2.attr.colorSecondary, R2.attr.buttonTintMode, 93, 255}, new int[]{R2.attr.contentInsetEndWithActions, 127, R2.attr.content, 218, 130, 250, R2.attr.buttonGravity, R2.attr.checkedIconVisible, 102, 120, 84, R2.attr.checkedIcon, R2.attr.collapseIcon, 251, 80, R2.attr.checkedTextViewStyle, R2.attr.colorControlNormal, 18, 2, 4, 68, 33, 101, R2.attr.borderColor, 95, 119, 115, 44, R2.attr.cardViewStyle, R2.attr.chipCornerRadius, 59, 25, 225, 98, 81, 112}, new int[]{77, R2.attr.chipSpacing, R2.attr.borderColor, 31, 19, 38, 22, R2.attr.boxStrokeWidth, R2.attr.contentInsetRight, 105, 122, 2, R2.attr.contentInsetEndWithActions, R2.attr.behavior_hideable, R2.attr.content, 8, R2.attr.cardViewStyle, 95, 100, 9, R2.attr.buttonTint, 105, R2.attr.closeIconSize, 111, 57, 121, 21, 1, 253, 57, 54, 101, R2.attr.contentInsetStart, 202, 69, 50, R2.attr.boxCornerRadiusTopEnd, R2.attr.checkboxStyle, R2.attr.colorButtonNormal, 5, 9, 5}, new int[]{R2.attr.contentInsetEndWithActions, R2.attr.behavior_fitToContents, R2.attr.cardMaxElevation, R2.attr.color, 96, 32, 117, 22, R2.attr.constraintSetStart, R2.attr.behavior_hideable, R2.attr.constraintSetStart, R2.attr.colorPrimary, 205, R2.attr.chipIconEnabled, R2.attr.constraintSetEnd, 87, R2.attr.chipIconVisible, 106, 16, R2.attr.boxCollapsedPaddingTop, 118, 23, 37, 90, R2.attr.cardCornerRadius, 205, R2.attr.behavior_autoHide, 88, 120, 100, 66, 138, R2.attr.chipGroupStyle, 240, 82, 44, R2.attr.chainUseRtl, 87, R2.attr.chipIcon, R2.attr.boxCollapsedPaddingTop, R2.attr.buttonBarStyle, R2.attr.cardViewStyle, 69, R2.attr.closeIconEndPadding, 92, 253, 225, 19}, new int[]{R2.attr.cardViewStyle, 9, R2.attr.color, R2.attr.constraintSetStart, 12, 17, R2.attr.collapseIcon, 208, 100, 29, R2.attr.cardViewStyle, R2.attr.cardCornerRadius, R2.attr.colorError, 192, 215, R2.attr.commitIcon, R2.attr.boxCornerRadiusTopEnd, R2.attr.buttonBarPositiveButtonStyle, 36, R2.attr.color, 38, 200, R2.attr.behavior_fitToContents, 54, R2.attr.colorControlHighlight, R2.attr.boxBackgroundMode, 218, R2.attr.colorSwitchThumbNormal, 117, 203, 29, R2.attr.colorPrimaryDark, 144, R2.attr.constraintSetStart, 22, R2.attr.boxCornerRadiusTopEnd, 201, 117, 62, 207, R2.attr.buttonPanelSideLayout, 13, R2.attr.borderColor, R2.attr.contentInsetEndWithActions, 127, 67, R2.attr.contentInsetRight, 28, R2.attr.buffered_color, 43, 203, 107, R2.attr.colorSecondary, 53, R2.attr.bottomSheetDialogTheme, 46}, new int[]{R2.attr.content, 93, R2.attr.cardBackgroundColor, 50, 144, R2.attr.clickAction, 39, 118, 202, R2.attr.chipIconEnabled, 201, 189, R2.attr.bottomSheetDialogTheme, 108, R2.attr.chipStandaloneStyle, 37, R2.attr.chipEndPadding, 112, 134, R2.attr.colorError, R2.attr.contentInsetEndWithActions, 63, R2.attr.chipStartPadding, R2.attr.chipIconTint, 250, 106, R2.attr.chipEndPadding, R2.attr.collapsedTitleGravity, R2.attr.cardViewStyle, 64, 114, 71, R2.attr.buttonCompat, 44, R2.attr.boxCollapsedPaddingTop, 6, 27, 218, 51, 63, 87, 10, 40, 130, R2.attr.chipIconEnabled, 17, R2.attr.buttonIconDimen, 31, R2.attr.chainUseRtl, R2.attr.cardCornerRadius, 4, 107, R2.attr.colorPrimaryDark, 7, 94, R2.attr.buttonStyleSmall, 224, 124, 86, 47, 11, 204}, new int[]{R2.attr.collapseIcon, R2.attr.colorControlHighlight, R2.attr.cardPreventCornerOverlap, 89, 251, R2.attr.boxCornerRadiusBottomStart, R2.attr.buttonBarPositiveButtonStyle, 56, 89, 33, R2.attr.boxCollapsedPaddingTop, 244, R2.attr.brightness, 36, 73, 127, R2.attr.closeIconEndPadding, R2.attr.behavior_skipCollapsed, R2.attr.contentInsetStart, 180, R2.attr.colorSwitchThumbNormal, R2.attr.chipStartPadding, R2.attr.buttonBarNeutralButtonStyle, R2.attr.checkboxStyle, 68, 122, 93, R2.attr.closeIconEndPadding, 15, R2.attr.buttonBarStyle, R2.attr.colorControlActivated, R2.attr.constraintSet, 66, R2.attr.borderWidth, R2.attr.boxStrokeWidth, R2.attr.chipEndPadding, 202, R2.attr.buttonTint, R2.attr.checkedIcon, 25, R2.attr.collapseIcon, R2.attr.colorPrimaryDark, 96, R2.attr.clickAction, R2.attr.colorPrimary, R2.attr.behavior_skipCollapsed, R2.attr.color, R2.attr.constraint_referenced_ids, R2.attr.checkedIconVisible, R2.attr.constraints, 59, 52, R2.attr.cardMaxElevation, 25, 49, R2.attr.colorPrimaryDark, R2.attr.closeIcon, 189, 64, 54, 108, R2.attr.boxStrokeWidth, R2.attr.behavior_fitToContents, 63, 96, 103, 82, R2.attr.chipGroupStyle}};
    private static final int[] LOG = new int[256];
    private static final int[] ALOG = new int[255];

    static {
        int p = 1;
        for (int i = 0; i < 255; i++) {
            ALOG[i] = p;
            LOG[p] = i;
            p *= 2;
            if (p >= 256) {
                p ^= 301;
            }
        }
    }

    private ErrorCorrection() {
    }

    public static String encodeECC200(String codewords, SymbolInfo symbolInfo) {
        if (codewords.length() != symbolInfo.getDataCapacity()) {
            throw new IllegalArgumentException("The number of codewords does not match the selected symbol");
        }
        StringBuilder sb = new StringBuilder(symbolInfo.getDataCapacity() + symbolInfo.getErrorCodewords());
        sb.append(codewords);
        int blockCount = symbolInfo.getInterleavedBlockCount();
        if (blockCount == 1) {
            String ecc = createECCBlock(codewords, symbolInfo.getErrorCodewords());
            sb.append(ecc);
        } else {
            sb.setLength(sb.capacity());
            int[] dataSizes = new int[blockCount];
            int[] errorSizes = new int[blockCount];
            int[] startPos = new int[blockCount];
            for (int i = 0; i < blockCount; i++) {
                dataSizes[i] = symbolInfo.getDataLengthForInterleavedBlock(i + 1);
                errorSizes[i] = symbolInfo.getErrorLengthForInterleavedBlock(i + 1);
                startPos[i] = 0;
                if (i > 0) {
                    startPos[i] = startPos[i - 1] + dataSizes[i];
                }
            }
            for (int block = 0; block < blockCount; block++) {
                StringBuilder temp = new StringBuilder(dataSizes[block]);
                for (int d = block; d < symbolInfo.getDataCapacity(); d += blockCount) {
                    temp.append(codewords.charAt(d));
                }
                String ecc2 = createECCBlock(temp.toString(), errorSizes[block]);
                int pos = 0;
                int e = block;
                while (e < errorSizes[block] * blockCount) {
                    sb.setCharAt(symbolInfo.getDataCapacity() + e, ecc2.charAt(pos));
                    e += blockCount;
                    pos++;
                }
            }
        }
        return sb.toString();
    }

    private static String createECCBlock(CharSequence codewords, int numECWords) {
        return createECCBlock(codewords, 0, codewords.length(), numECWords);
    }

    private static String createECCBlock(CharSequence codewords, int start, int len, int numECWords) {
        int table = -1;
        int i = 0;
        while (true) {
            int[] iArr = FACTOR_SETS;
            if (i >= iArr.length) {
                break;
            }
            if (iArr[i] != numECWords) {
                i++;
            } else {
                table = i;
                break;
            }
        }
        if (table < 0) {
            throw new IllegalArgumentException("Illegal number of error correction codewords specified: " + numECWords);
        }
        int[] poly = FACTORS[table];
        char[] ecc = new char[numECWords];
        for (int i2 = 0; i2 < numECWords; i2++) {
            ecc[i2] = 0;
        }
        for (int i3 = start; i3 < start + len; i3++) {
            int m = ecc[numECWords - 1] ^ codewords.charAt(i3);
            for (int k = numECWords - 1; k > 0; k--) {
                if (m != 0 && poly[k] != 0) {
                    char c = ecc[k - 1];
                    int[] iArr2 = ALOG;
                    int[] iArr3 = LOG;
                    ecc[k] = (char) (c ^ iArr2[(iArr3[m] + iArr3[poly[k]]) % 255]);
                } else {
                    ecc[k] = ecc[k - 1];
                }
            }
            if (m != 0 && poly[0] != 0) {
                int[] iArr4 = ALOG;
                int[] iArr5 = LOG;
                ecc[0] = (char) iArr4[(iArr5[m] + iArr5[poly[0]]) % 255];
            } else {
                ecc[0] = 0;
            }
        }
        char[] eccReversed = new char[numECWords];
        for (int i4 = 0; i4 < numECWords; i4++) {
            eccReversed[i4] = ecc[(numECWords - i4) - 1];
        }
        return String.valueOf(eccReversed);
    }
}
