package com.google.zxing.datamatrix.encoder;

import en.openvem.standardv2.R2;

/* loaded from: classes2.dex */
final class DataMatrixSymbolInfo144 extends SymbolInfo {
    DataMatrixSymbolInfo144() {
        super(false, R2.dimen.video_progress_dialog_margin_top, R2.attr.numericModifiers, 22, 22, 36, -1, 62);
    }

    @Override // com.google.zxing.datamatrix.encoder.SymbolInfo
    public int getInterleavedBlockCount() {
        return 10;
    }

    @Override // com.google.zxing.datamatrix.encoder.SymbolInfo
    public int getDataLengthForInterleavedBlock(int index) {
        return index <= 8 ? R2.attr.buttonBarButtonStyle : R2.attr.buffered_color;
    }
}
