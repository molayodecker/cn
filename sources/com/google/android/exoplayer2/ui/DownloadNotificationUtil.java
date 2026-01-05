package com.google.android.exoplayer2.ui;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import androidx.core.app.NotificationCompat;

/* loaded from: classes2.dex */
public final class DownloadNotificationUtil {
    private static final int NULL_STRING_ID = 0;

    private DownloadNotificationUtil() {
    }

    /* JADX WARN: Removed duplicated region for block: B:31:0x0057  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x005c  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x0066  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static android.app.Notification buildProgressNotification(android.content.Context r15, int r16, java.lang.String r17, android.app.PendingIntent r18, java.lang.String r19, com.google.android.exoplayer2.offline.DownloadManager.TaskState[] r20) {
        /*
            r0 = r20
            r1 = 0
            r2 = 0
            r3 = 1
            r4 = 0
            int r5 = r0.length
            r6 = 0
            r7 = 0
        L9:
            r8 = 1
            if (r7 >= r5) goto L35
            r9 = r0[r7]
            com.google.android.exoplayer2.offline.DownloadAction r10 = r9.action
            boolean r10 = r10.isRemoveAction
            if (r10 != 0) goto L32
            int r10 = r9.state
            if (r10 == r8) goto L19
            goto L32
        L19:
            float r10 = r9.downloadPercentage
            r11 = -1082130432(0xffffffffbf800000, float:-1.0)
            int r10 = (r10 > r11 ? 1 : (r10 == r11 ? 0 : -1))
            if (r10 == 0) goto L25
            r3 = 0
            float r10 = r9.downloadPercentage
            float r1 = r1 + r10
        L25:
            long r10 = r9.downloadedBytes
            r12 = 0
            int r14 = (r10 > r12 ? 1 : (r10 == r12 ? 0 : -1))
            if (r14 <= 0) goto L2e
            goto L2f
        L2e:
            r8 = 0
        L2f:
            r4 = r4 | r8
            int r2 = r2 + 1
        L32:
            int r7 = r7 + 1
            goto L9
        L35:
            if (r2 <= 0) goto L39
            r5 = 1
            goto L3a
        L39:
            r5 = 0
        L3a:
            if (r5 == 0) goto L40
            int r7 = com.google.android.exoplayer2.ui.R.string.exo_download_downloading
        L3e:
            r14 = r7
            goto L47
        L40:
            int r7 = r0.length
            if (r7 <= 0) goto L46
            int r7 = com.google.android.exoplayer2.ui.R.string.exo_download_removing
            goto L3e
        L46:
            r14 = 0
        L47:
            r9 = r15
            r10 = r16
            r11 = r17
            r12 = r18
            r13 = r19
            androidx.core.app.NotificationCompat$Builder r7 = newNotificationBuilder(r9, r10, r11, r12, r13, r14)
            if (r5 == 0) goto L5c
            float r9 = (float) r2
            float r9 = r1 / r9
            int r9 = (int) r9
            goto L5d
        L5c:
            r9 = 0
        L5d:
            if (r5 == 0) goto L66
            if (r3 == 0) goto L64
            if (r4 == 0) goto L64
            goto L66
        L64:
            r10 = 0
            goto L67
        L66:
            r10 = 1
        L67:
            r11 = 100
            r7.setProgress(r11, r9, r10)
            r7.setOngoing(r8)
            r7.setShowWhen(r6)
            android.app.Notification r6 = r7.build()
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.ui.DownloadNotificationUtil.buildProgressNotification(android.content.Context, int, java.lang.String, android.app.PendingIntent, java.lang.String, com.google.android.exoplayer2.offline.DownloadManager$TaskState[]):android.app.Notification");
    }

    public static Notification buildDownloadCompletedNotification(Context context, int smallIcon, String channelId, PendingIntent contentIntent, String message) {
        int titleStringId = R.string.exo_download_completed;
        return newNotificationBuilder(context, smallIcon, channelId, contentIntent, message, titleStringId).build();
    }

    public static Notification buildDownloadFailedNotification(Context context, int smallIcon, String channelId, PendingIntent contentIntent, String message) {
        int titleStringId = R.string.exo_download_failed;
        return newNotificationBuilder(context, smallIcon, channelId, contentIntent, message, titleStringId).build();
    }

    private static NotificationCompat.Builder newNotificationBuilder(Context context, int smallIcon, String channelId, PendingIntent contentIntent, String message, int titleStringId) {
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, channelId).setSmallIcon(smallIcon);
        if (titleStringId != 0) {
            notificationBuilder.setContentTitle(context.getResources().getString(titleStringId));
        }
        if (contentIntent != null) {
            notificationBuilder.setContentIntent(contentIntent);
        }
        if (message != null) {
            notificationBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
        }
        return notificationBuilder;
    }
}
