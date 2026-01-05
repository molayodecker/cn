package en.openvem.standardv2.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class LogcatService extends Service {
    private String TAG = "MyLogcat";
    private Intent intent;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        Calendar calendar = Calendar.getInstance();
        calendar.set(11, 23);
        Random rand = new Random();
        int minute = rand.nextInt(59);
        calendar.set(12, minute);
        int second = rand.nextInt(59);
        calendar.set(13, second);
        Date date = calendar.getTime();
        Timer timer = new Timer();
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.service.LogcatService.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.e(LogcatService.this.TAG, "--------->doCallBackMethod: ");
                GoodsDataUpdataCallBack.doCallBackMethod();
            }
        }, date, 86400000L);
        Log.e(this.TAG, "--------->onCreate: ");
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.e(this.TAG, "--------->onStartCommand: " + startId + "+startId:");
        this.intent = intent;
        return super.onStartCommand(intent, flags, startId);
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
    }
}
