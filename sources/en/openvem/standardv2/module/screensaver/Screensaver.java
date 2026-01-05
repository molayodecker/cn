package en.openvem.standardv2.module.screensaver;

import android.os.Handler;
import android.os.Message;

/* loaded from: classes3.dex */
public class Screensaver {
    private static final int DEFAULT_TIMEOUT = 180000;
    private static final int MINUTE = 60000;
    private static final int MSG_TIMEOUT = 0;
    private static final int SECOND = 1000;
    private Handler mHandler;
    private OnTimeOutListener mOnTimeOutListener;
    private int mScreensaverTiemout;

    /* loaded from: classes.dex */
    public interface OnTimeOutListener {
        void onTimeOut(Screensaver screensaver);
    }

    public Screensaver(int screensaverTiemout) {
        this.mScreensaverTiemout = DEFAULT_TIMEOUT;
        this.mHandler = new Handler() { // from class: en.openvem.standardv2.module.screensaver.Screensaver.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                if (msg.what == 0) {
                    if (Screensaver.this.mOnTimeOutListener != null) {
                        Screensaver.this.mOnTimeOutListener.onTimeOut(Screensaver.this);
                    }
                    Screensaver.this.start();
                }
            }
        };
        this.mScreensaverTiemout = screensaverTiemout;
    }

    public Screensaver() {
        this.mScreensaverTiemout = DEFAULT_TIMEOUT;
        this.mHandler = new Handler() { // from class: en.openvem.standardv2.module.screensaver.Screensaver.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                if (msg.what == 0) {
                    if (Screensaver.this.mOnTimeOutListener != null) {
                        Screensaver.this.mOnTimeOutListener.onTimeOut(Screensaver.this);
                    }
                    Screensaver.this.start();
                }
            }
        };
    }

    public void start() {
        Message message = this.mHandler.obtainMessage(0);
        this.mHandler.sendMessageDelayed(message, this.mScreensaverTiemout);
    }

    public void stop() {
        this.mHandler.removeMessages(0);
    }

    public void resetTime() {
        stop();
        start();
    }

    public void setScreensaverTiemout(int mScreensaverTiemout) {
        this.mScreensaverTiemout = mScreensaverTiemout;
    }

    public int getScreensaverTiemout() {
        return this.mScreensaverTiemout;
    }

    public void setOnTimeOutListener(OnTimeOutListener onTimeOutListener) {
        this.mOnTimeOutListener = onTimeOutListener;
    }
}
