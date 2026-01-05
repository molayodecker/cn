package passport.tw.com.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.module.crash.LogToFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.greenrobot.eventbus.EventBus;
import passport.tw.com.drpassporttest.DocData;
import passport.tw.com.drpassporttest.util.IO;
import passport.tw.com.drpassporttest.util.RequiringTessDataException;
import passport.tw.com.nativeclass.PassPort;

/* loaded from: classes3.dex */
public class PassUtil {
    public static final String ASSETS = "tessdata";
    private static PassUtil instance;
    public String imagePath;
    private ImageView imagePhoto;
    PassPort passPort;
    private ImageView takeImage;
    boolean bAuto = false;
    public int devType = 6;
    private String TAG = getClass().getSimpleName();
    ExecutorService fixedThreadPool = Executors.newFixedThreadPool(2);
    private Bitmap bitmap = null;
    public String litAge = "";
    private String curAge = "";
    public byte[] bycolor = null;
    public boolean bProgramExit = false;
    private final Object lock = new Object();
    PassData passData = new PassData();

    public static PassUtil getInstance() {
        if (instance == null) {
            instance = new PassUtil();
        }
        return instance;
    }

    public PassUtil() {
        this.passPort = null;
        this.passPort = new PassPort();
    }

    public void onExit() {
        this.bProgramExit = true;
        PassPort passPort = this.passPort;
        if (passPort != null) {
            passPort.OnExit();
        }
        this.imagePhoto = null;
        this.takeImage = null;
    }

    public boolean isAgePass() {
        if (!TextUtils.isEmpty(this.litAge) && !this.litAge.equals("15") && !this.litAge.equals("16") && !this.litAge.equals("17") && !this.litAge.equals("18") && !this.litAge.equals("19") && !this.litAge.equals("20") && !this.litAge.equals("21") && !this.litAge.equals("22")) {
            return false;
        }
        return true;
    }

    public boolean isAgePass_(String litAge_) {
        if (!TextUtils.isEmpty(litAge_) && !litAge_.equals("15") && !litAge_.equals("16") && !litAge_.equals("17") && !litAge_.equals("18") && !litAge_.equals("19") && !litAge_.equals("20") && !litAge_.equals("21") && !litAge_.equals("22")) {
            return false;
        }
        return true;
    }

    public void setImagePhoto(ImageView imagePhoto) {
        this.imagePhoto = imagePhoto;
    }

    public int calculateAge(String birthDateStr) throws Exception {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(1);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        Date birthDate = dateFormat.parse(birthDateStr);
        calendar.setTime(birthDate);
        int birthYear = calendar.get(1);
        int age = currentYear - birthYear;
        Log.e(this.TAG, "cur_age：" + age + ",birthYear:" + birthYear + ",currentYear:" + currentYear);
        return age;
    }

    public void setTakeImage(ImageView takeImage) {
        this.takeImage = takeImage;
    }

    public String takeImage() {
        this.bAuto = false;
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "takeImage,bAuto：" + this.bAuto, "uri");
        return this.curAge;
    }

    public void reScan() {
        RunCam();
        this.curAge = "";
        this.bAuto = true;
        LogToFile.d(LogToFile.LOG_COM, this.TAG + "reScan,bAuto：" + this.bAuto, "uri");
    }

    public void start(final View button) {
        runOnWorkThread(new Runnable() { // from class: passport.tw.com.util.PassUtil.1
            @Override // java.lang.Runnable
            public void run() throws IOException {
                PassUtil.this.OpenCam(button);
            }
        });
    }

    private void runOnWorkThread(Runnable task) {
        new Thread(task).start();
    }

    /* JADX WARN: Removed duplicated region for block: B:42:0x00b2 A[Catch: IOException -> 0x00ae, TryCatch #5 {IOException -> 0x00ae, blocks: (B:38:0x00aa, B:42:0x00b2, B:44:0x00b7, B:46:0x00bc), top: B:56:0x00aa }] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00b7 A[Catch: IOException -> 0x00ae, TryCatch #5 {IOException -> 0x00ae, blocks: (B:38:0x00aa, B:42:0x00b2, B:44:0x00b7, B:46:0x00bc), top: B:56:0x00aa }] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x00bc A[Catch: IOException -> 0x00ae, TRY_LEAVE, TryCatch #5 {IOException -> 0x00ae, blocks: (B:38:0x00aa, B:42:0x00b2, B:44:0x00b7, B:46:0x00bc), top: B:56:0x00aa }] */
    /* JADX WARN: Removed duplicated region for block: B:56:0x00aa A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:61:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.lang.String exec(android.view.View r10, java.lang.String r11) throws java.io.IOException {
        /*
            r0 = 0
            r1 = 0
            r2 = 0
            r3 = 0
            java.lang.Runtime r4 = java.lang.Runtime.getRuntime()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.lang.String r5 = "su"
            java.lang.Process r4 = r4.exec(r5)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r0 = r4
            java.io.InputStreamReader r4 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.io.InputStream r5 = r0.getInputStream()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4.<init>(r5)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r2 = r4
            java.io.BufferedReader r4 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4.<init>(r2)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r1 = r4
            java.io.DataOutputStream r4 = new java.io.DataOutputStream     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.io.OutputStream r5 = r0.getOutputStream()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4.<init>(r5)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r3 = r4
            java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4.<init>()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4.append(r11)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.lang.String r5 = "\n"
            r4.append(r5)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.lang.String r4 = r4.toString()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r3.writeBytes(r4)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.lang.String r4 = "exit\n"
            r3.writeBytes(r4)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r3.flush()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r4 = 4096(0x1000, float:5.74E-42)
            char[] r4 = new char[r4]     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r5.<init>()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
        L4e:
            int r6 = r1.read(r4)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r7 = r6
            if (r6 <= 0) goto L5a
            r6 = 0
            r5.append(r4, r6, r7)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            goto L4e
        L5a:
            int r6 = android.os.Build.VERSION.SDK_INT     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r8 = 26
            if (r6 < r8) goto L68
            r8 = 1000(0x3e8, double:4.94E-321)
            java.util.concurrent.TimeUnit r6 = java.util.concurrent.TimeUnit.MILLISECONDS     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r0.waitFor(r8, r6)     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            goto L6b
        L68:
            r0.waitFor()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
        L6b:
            java.lang.String r6 = r5.toString()     // Catch: java.lang.Throwable -> L86 java.lang.InterruptedException -> La5 java.io.IOException -> La7
            r3.close()     // Catch: java.io.IOException -> L81
            r1.close()     // Catch: java.io.IOException -> L81
            r2.close()     // Catch: java.io.IOException -> L81
            if (r0 == 0) goto L80
            r0.destroy()     // Catch: java.io.IOException -> L81
        L80:
            goto L85
        L81:
            r8 = move-exception
            r8.printStackTrace()
        L85:
            return r6
        L86:
            r4 = move-exception
            if (r3 == 0) goto L8f
            r3.close()     // Catch: java.io.IOException -> L8d
            goto L8f
        L8d:
            r5 = move-exception
            goto L9f
        L8f:
            if (r1 == 0) goto L94
            r1.close()     // Catch: java.io.IOException -> L8d
        L94:
            if (r2 == 0) goto L99
            r2.close()     // Catch: java.io.IOException -> L8d
        L99:
            if (r0 == 0) goto La3
            r0.destroy()     // Catch: java.io.IOException -> L8d
            goto La3
        L9f:
            r5.printStackTrace()
            goto La4
        La3:
        La4:
            throw r4
        La5:
            r4 = move-exception
            goto La8
        La7:
            r4 = move-exception
        La8:
            if (r3 == 0) goto Lb0
            r3.close()     // Catch: java.io.IOException -> Lae
            goto Lb0
        Lae:
            r4 = move-exception
            goto Lc0
        Lb0:
            if (r1 == 0) goto Lb5
            r1.close()     // Catch: java.io.IOException -> Lae
        Lb5:
            if (r2 == 0) goto Lba
            r2.close()     // Catch: java.io.IOException -> Lae
        Lba:
            if (r0 == 0) goto Lc4
            r0.destroy()     // Catch: java.io.IOException -> Lae
            goto Lc4
        Lc0:
            r4.printStackTrace()
            goto Lc5
        Lc4:
        Lc5:
            java.lang.String r4 = ""
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: passport.tw.com.util.PassUtil.exec(android.view.View, java.lang.String):java.lang.String");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void OpenCam(final View view) throws IOException {
        this.passData.setSuccess(false);
        this.curAge = "";
        exec(view, "chmod -R 777 /dev/bus/usb");
        File file = Environment.getExternalStorageDirectory();
        this.imagePath = file.getPath();
        String msg = this.TAG + "OpenCam: " + this.imagePath;
        Log.i(this.TAG, msg);
        LogToFile.d(LogToFile.LOG_COM, msg, "uri");
        try {
            File assets = new File(file, ASSETS);
            if (!assets.exists()) {
                setupAssets(view.getContext(), assets);
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
        boolean br = this.passPort.InitCam(this.imagePath, this.devType);
        if (!br) {
            String msg2 = this.TAG + "IInitialization of the camera failed!";
            Log.i(this.TAG, msg2);
            LogToFile.d(LogToFile.LOG_COM, msg2, "uri");
        } else {
            br = this.passPort.initCard(this.imagePath);
            if (!br) {
                String msg3 = this.TAG + "Initialization of the camera sucessfully!Initialization of the reader failed!";
                Log.i(this.TAG, msg3);
                LogToFile.d(LogToFile.LOG_COM, msg3, "uri");
            } else {
                String msg4 = this.TAG + "Initialize the device successfully!";
                LogToFile.d(LogToFile.LOG_COM, msg4, "uri");
                Log.i(this.TAG, msg4);
            }
        }
        boolean fbr = br;
        if (fbr) {
            String msg5 = this.TAG + "Initialize the device successfully ";
            Log.d(this.TAG, msg5);
            LogToFile.d(LogToFile.LOG_COM, msg5, "uri");
            return;
        }
        Log.d(this.TAG, this.TAG + "Initialize the device failed ");
        LogToFile.d(LogToFile.LOG_COM, "PASS Initialize the device failed ", "uri");
    }

    public void init() {
        this.fixedThreadPool.execute(new Runnable() { // from class: passport.tw.com.util.PassUtil.2
            @Override // java.lang.Runnable
            public void run() throws InterruptedException {
                Log.i(PassUtil.this.TAG, "bAuto ：" + PassUtil.this.bAuto);
                while (!PassUtil.this.bProgramExit) {
                    if (PassUtil.this.bAuto) {
                        boolean br = PassUtil.this.passPort.MonitoringDoc();
                        LogToFile.d(LogToFile.LOG_COM, PassUtil.this.TAG + "，MonitoringDoc：" + br, "uri");
                        if (br) {
                            Log.i("JNI", "===Auto trigger mode start!");
                            PassUtil.this.MyCapture();
                        }
                    } else {
                        try {
                            Thread.sleep(2000L);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });
    }

    public void RunCam() {
        boolean br = this.passPort.RunCam();
        this.passPort.SetFunction(3, true);
        this.passPort.SetCaptureMode(true);
        Log.d(this.TAG, this.TAG + ",RunCam->" + br);
        LogToFile.d(LogToFile.LOG_COM, this.TAG + ",RunCam->" + br, "uri");
    }

    String tostr(byte[] buffer) {
        int length = 0;
        int i = 0;
        while (true) {
            try {
                if (i >= buffer.length) {
                    break;
                }
                if (buffer[i] != 0) {
                    i++;
                } else {
                    length = i;
                    break;
                }
            } catch (Exception e) {
                return "";
            }
        }
        return new String(buffer, 0, length, "UTF-8");
    }

    public synchronized void MyCapture() {
        DocData mDocData;
        String str;
        String str2;
        String str3;
        if (this.bProgramExit) {
            LogToFile.d(LogToFile.LOG_COM, this.TAG + "，MyCapture bProgramExit：" + this.bProgramExit, "uri");
            return;
        }
        synchronized (this.lock) {
            try {
                this.bycolor = null;
                mDocData = (DocData) this.passPort.CaptureM();
            } catch (Exception e) {
                e.printStackTrace();
                Log.i("test", "韩龄验证 SMyCapture e.getMessage():" + e.getMessage());
                LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture e.getMessage():" + e.getMessage(), "M810");
            }
            if (mDocData == null) {
                Log.i("test", "韩龄验证 SMyCapture  mDocData == null");
                LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture  mDocData == null", "M810");
                return;
            }
            this.bycolor = mDocData.BufferColor;
            Log.i("test", "韩龄验证 SMyCapture  1");
            LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture 1", "M810");
            if (this.bProgramExit) {
                LogToFile.d(LogToFile.LOG_COM, this.TAG + "，MyCapture bProgramExit：" + this.bProgramExit, "uri");
                return;
            }
            if (mDocData.bID2) {
                String age = tostr(mDocData.mIDCardInfo.Born);
                if (age.length() == 5) {
                    str3 = ConfigUtil.WX_FACE_YONG_UNKNOW + age;
                } else {
                    str3 = age;
                }
                this.curAge = str3;
                Log.d(this.TAG, this.TAG + ",mDocData.Bid2：" + mDocData.bID2 + ",读取到的出生日期->" + age);
                Log.i("test", "韩龄验证 SMyCapture  2" + this.TAG + ",mDocData.Bid2：" + mDocData.bID2 + ",读取到的出生日期->" + age);
                LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture 2" + this.TAG + ",mDocData.Bid2：" + mDocData.bID2 + ",读取到的出生日期->" + age, "M810");
                this.passData.setSuccess(this.curAge.length() == 6);
                EventBus.getDefault().post(this.passData);
                LogToFile.d(LogToFile.LOG_COM, this.TAG + ",mDocData.Bid2：" + mDocData.bID2 + ",读取到的出生日期->" + age, "uri");
            } else if (mDocData.iType == 6) {
                String age2 = tostr(mDocData.tPasInfo.BirthDate);
                if (age2.length() == 5) {
                    str2 = ConfigUtil.WX_FACE_YONG_UNKNOW + age2;
                } else {
                    str2 = age2;
                }
                this.curAge = str2;
                this.passData.setSuccess(str2.length() == 6);
                Log.i("test", "韩龄验证 SMyCapture  2" + this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age2);
                LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture 2" + this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age2, "M810");
                EventBus.getDefault().post(this.passData);
                Log.d(this.TAG, this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age2);
                LogToFile.d(LogToFile.LOG_COM, this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age2, "uri");
            } else if (mDocData.iType == 32 || mDocData.iType == 45) {
                String strTmp = "Code: " + tostr(mDocData.BufferReserve);
                String str4 = "" + strTmp;
            } else {
                String age3 = tostr(mDocData.tPasInfo.BirthDate);
                if (age3.length() == 5) {
                    str = ConfigUtil.WX_FACE_YONG_UNKNOW + age3;
                } else {
                    str = age3;
                }
                this.curAge = str;
                this.passData.setSuccess(str.length() == 6);
                Log.i("test", "韩龄验证 SMyCapture  2" + this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age3);
                LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture 2" + this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age3, "M810");
                EventBus.getDefault().post(this.passData);
                Log.d(this.TAG, this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age3);
                LogToFile.d(LogToFile.LOG_COM, this.TAG + ",mDocData.Bid2：" + mDocData.iType + ",读取到的出生日期->" + age3, "uri");
            }
            Log.i("test", "韩龄验证 SMyCapture  5");
            LogToFile.d(LogToFile.LOG_COM, "韩龄验证 SMyCapture 5", "M810");
            if (mDocData.iType == 6 && mDocData.iReserve1 == 1) {
                this.imagePhoto.post(new Runnable() { // from class: passport.tw.com.util.PassUtil.3
                    @Override // java.lang.Runnable
                    public void run() {
                        PassUtil.this.imagePhoto.setImageBitmap(null);
                        PassUtil.this.imagePhoto.setBackgroundColor(-7829368);
                    }
                });
            } else {
                this.imagePhoto.post(new Runnable() { // from class: passport.tw.com.util.PassUtil.4
                    @Override // java.lang.Runnable
                    public void run() {
                        String strlen = "===len=" + PassUtil.this.bycolor.length;
                        Log.i("JNI", strlen);
                        PassUtil.this.imagePhoto.setImageBitmap(BitmapFactory.decodeByteArray(PassUtil.this.bycolor, 0, PassUtil.this.bycolor.length));
                    }
                });
            }
        }
    }

    private void setupAssets(Context context, File dir) throws IOException {
        AssetManager assetManager = context.getAssets();
        if (dir.mkdirs()) {
            String[] list = assetManager.list(ASSETS);
            if (list == null || list.length == 0) {
                throw new RequiringTessDataException();
            }
            for (String file : list) {
                IO.copy(assetManager.open("tessdata/" + file), new FileOutputStream(new File(dir, file)));
            }
        }
    }
}
