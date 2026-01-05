package com.csht.peate.libdevjni;

/* loaded from: classes2.dex */
public class Kaypad {
    private String m_strPropFile = "/sys/block/mmcblk0/device/cid";
    private String m_strUID = "0000000000000000000000000000";

    public Kaypad() {
        DevControl.devOpen();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Not initialized variable reg: 5, insn: 0x0098: MOVE (r3 I:??[OBJECT, ARRAY]) = (r5 I:??[OBJECT, ARRAY]), block:B:59:0x0098 */
    /* JADX WARN: Removed duplicated region for block: B:38:0x006a A[Catch: IOException -> 0x0086, TRY_ENTER, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x006f A[Catch: IOException -> 0x0086, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:42:0x0074 A[Catch: IOException -> 0x0086, TRY_LEAVE, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:49:0x0082 A[Catch: IOException -> 0x0086, TRY_ENTER, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:53:0x008a A[Catch: IOException -> 0x0086, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Removed duplicated region for block: B:55:0x008f A[Catch: IOException -> 0x0086, TRY_LEAVE, TryCatch #8 {IOException -> 0x0086, blocks: (B:38:0x006a, B:40:0x006f, B:42:0x0074, B:49:0x0082, B:53:0x008a, B:55:0x008f), top: B:76:0x001b }] */
    /* JADX WARN: Type inference failed for: r0v10 */
    /* JADX WARN: Type inference failed for: r0v15 */
    /* JADX WARN: Type inference failed for: r0v17 */
    /* JADX WARN: Type inference failed for: r0v18, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r0v19, types: [java.io.InputStreamReader] */
    /* JADX WARN: Type inference failed for: r0v20 */
    /* JADX WARN: Type inference failed for: r0v23, types: [java.io.InputStreamReader, java.io.Reader] */
    /* JADX WARN: Type inference failed for: r0v5, types: [java.io.File] */
    /* JADX WARN: Type inference failed for: r0v8, types: [java.io.InputStreamReader] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public java.lang.String getUidData() throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 206
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.csht.peate.libdevjni.Kaypad.getUidData():java.lang.String");
    }

    public void release_Kaypad() {
        DevControl.devClose();
    }
}
