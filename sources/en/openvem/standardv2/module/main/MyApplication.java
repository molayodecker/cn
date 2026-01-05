package en.openvem.standardv2.module.main;

import ZtlApi.ZtlManager;
import android.app.Activity;
import android.app.Application;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.multidex.MultiDex;
import com.epton.sdk.callback.DevicesStateListener;
import com.epton.sdk.port.PortController;
import com.facebook.drawee.backends.pipeline.Fresco;
import com.squareup.leakcanary.LeakCanary;
import com.tbtech.lynn.sell.listener.OnReceiveDataListener;
import com.tbtech.lynn.sell.serial.SerialOperation;
import com.tencent.wxpayface.IWxPayfaceCallback;
import com.tencent.wxpayface.WxPayFace;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.TbSdkUtil;
import en.openvem.standardv2.model.InstallModel;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.MotorTestCallBack;
import en.openvem.standardv2.module.crash.CrashHandler;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.UUIDS;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import lisense.ron.lisense.ApiOption;

/* loaded from: classes.dex */
public class MyApplication extends Application {
    public static final String RETURN_CODE = "return_code";
    public static final String RETURN_MSG = "return_msg";
    public static final String RETURN_SUCCESS = "SUCCESS";
    private static String TAG = "MyApplication";
    private static MyApplication instance;
    public boolean myServiceThreadStatus = true;
    private List<Activity> mList = new LinkedList();
    CrashHandler handler = null;

    @Override // android.app.Application
    public void onCreate() throws IOException {
        super.onCreate();
        MultiDex.install(this);
        Fresco.initialize(this);
        CrashHandler crashHandler = CrashHandler.getInstance();
        this.handler = crashHandler;
        crashHandler.init(getApplicationContext());
        ConfigUtil.clientId = UUIDS.getUUID();
        if (ConfigUtil.clientId.equals("unknown")) {
            String DeviceID = ZtlManager.GetInstance().getDeviceID();
            ConfigUtil.clientId = DeviceID;
            if (ConfigUtil.clientId.equals("unknown")) {
                DataUtil.Log(TAG, true, "系统序列号获取失败 unknown", true);
            }
        }
        String DeviceID2 = TAG;
        Log.i(DeviceID2, " UUID:" + UUIDS.getUUID());
        getSqlData();
        try {
            ZtlManager.GetInstance().setContext(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            Map<String, String> m1 = new HashMap<>();
            WxPayFace.getInstance().initWxpayface(this, m1, new IWxPayfaceCallback() { // from class: en.openvem.standardv2.module.main.MyApplication.1
                @Override // com.tencent.wxpayface.IWxPayFaceCallbackAIDL
                public void response(Map info) throws RemoteException {
                    if (!MyApplication.this.isSuccessInfo(info)) {
                    }
                }
            });
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSuccessInfo(Map info) {
        if (info == null) {
            new RuntimeException("调用返回为空").printStackTrace();
            return false;
        }
        String code = (String) info.get("return_code");
        String msg = (String) info.get("return_msg");
        Log.d(TAG, "response | getWxpayfaceRawdata " + code + " | " + msg);
        if (code == null || !code.equals("SUCCESS")) {
            new RuntimeException("调用返回非成功信息: " + msg).printStackTrace();
            return false;
        }
        Log.d(TAG, "调用返回成功");
        return true;
    }

    public void getSqlData() {
        String str;
        String str2;
        DataSql installDataSql = new DataSql(this);
        try {
            installDataSql.creatTb();
            List<InstallModel> installDataSqldata = installDataSql.get_Install_Data();
            Log.e(TAG, installDataSqldata.toString());
            List<Map<String, Object>> systemDataSqldata = installDataSql.get_System_Data();
            Log.e(TAG, systemDataSqldata.toString());
            ConfigUtil.system_phone = (String) systemDataSqldata.get(0).get(SystemData.SYSTEM_PHONE);
            SystemData.shopping_way = ((Integer) systemDataSqldata.get(0).get(SystemData.SHOPPING_WAY)).intValue();
            SystemData.template_id = ((Integer) systemDataSqldata.get(0).get(SystemData.template_Id)).intValue();
            SystemData.core_com = (String) systemDataSqldata.get(0).get(SystemData.CORE_COM);
            SystemData.age_com = installDataSql.getConfigValue(SystemData.AGE_COM, SystemData.age_com);
            SystemData.iccard_com = (String) systemDataSqldata.get(0).get("iccard_com");
            SystemData.plat_form_com = (String) systemDataSqldata.get(0).get(SystemData.PLAT_FORM_COM);
            SystemData.sort_type = (String) systemDataSqldata.get(0).get(SystemData.sort_Type);
            String drive_code = (String) systemDataSqldata.get(0).get(SystemData.Drive_Code);
            SystemData.drive_code = TextUtils.isEmpty(drive_code) ? "" : drive_code;
            SystemData.delivery_way = ((Integer) systemDataSqldata.get(0).get(SystemData.delivery_Way)).intValue();
            SystemData.is_shipment = ((Integer) systemDataSqldata.get(0).get(SystemData.IS_SHIPMENT)).intValue();
            String currency = installDataSql.getConfigValue("currency", "");
            ConfigUtil.select_Language = installDataSql.getConfigValue("language");
            ConfigUtil.select_Language = TextUtils.isEmpty(ConfigUtil.select_Language) ? "en" : ConfigUtil.select_Language;
            Log.d(TAG, "currency" + currency + ",select_Language:" + ConfigUtil.select_Language);
            String str_ShoppingCartMaxNum = installDataSql.getConfigValue(ConfigUtil.SQL_ShoppingCartMaxNum);
            if (TextUtils.isEmpty(str_ShoppingCartMaxNum)) {
                str_ShoppingCartMaxNum = "3";
            }
            ConfigUtil.select_ShoppingCartMaxNum = Integer.parseInt(str_ShoppingCartMaxNum);
            ConfigUtil.select_ProductArrangement = installDataSql.getConfigValue(ConfigUtil.SQL_ProductArrangement);
            if (TextUtils.isEmpty(ConfigUtil.select_ProductArrangement)) {
                if (getResources().getConfiguration().orientation == 2) {
                    installDataSql.saveConfigValue(ConfigUtil.SQL_ProductArrangement, ConfigUtil.ProductArrangement_2_5);
                    ConfigUtil.select_ProductArrangement = installDataSql.getConfigValue(ConfigUtil.SQL_ProductArrangement);
                } else {
                    installDataSql.saveConfigValue(ConfigUtil.SQL_ProductArrangement, ConfigUtil.ProductArrangement_2_3);
                    ConfigUtil.select_ProductArrangement = installDataSql.getConfigValue(ConfigUtil.SQL_ProductArrangement);
                }
            }
            installDataSql.saveConfigValue(ConfigUtil.CLOSE_POS, ConfigData.CONFIG_FALSE);
            installDataSql.saveConfigValue(ConfigUtil.CLOSE_COINRESTRICTION, ConfigData.CONFIG_FALSE);
            if (TextUtils.isEmpty(currency)) {
                str = "＄ ";
            } else {
                str = currency + " ";
            }
            ConfigUtil.currency = str;
            Log.d(TAG, "ConfigUtil.currency" + ConfigUtil.currency);
            ConfigUtil.install_status = installDataSqldata.get(0).getInstall_status();
            ConfigUtil.api_machine_no = installDataSqldata.get(0).getMachine_no();
            ConfigUtil.intsallId = installDataSqldata.get(0).getShop_id();
            String machine_name = installDataSqldata.get(0).getMachine_name();
            ConfigUtil.machine_total_name = machine_name;
            ConfigUtil.machine_logo = installDataSql.getConfigValue(ConfigUtil.SQL_LOGO, "");
            if (machine_name.length() > 8) {
                str2 = machine_name.substring(0, 8) + "...";
            } else {
                str2 = machine_name;
            }
            ConfigUtil.machine_name = str2;
            ConfigUtil.api_key = ApiOption.getApiKey(ConfigUtil.api_machine_no + ConfigUtil.API_KEY);
            M810xSerialPortUtil.getInstance().minPos = Double.parseDouble(installDataSql.getConfigValue("M801_S", "-1"));
            Log.e(TAG, "ConfigUtil.api_key" + ConfigUtil.api_key + "ConfigUtil.api_machine_no:" + ConfigUtil.api_machine_no + ",ConfigUtil.intsallId:" + ConfigUtil.intsallId);
            installDataSql.Close();
            installDataSqldata.clear();
            systemDataSqldata.clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:3:0x0003. Please report as an issue. */
    @Override // android.app.Application, android.content.ComponentCallbacks2
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        switch (level) {
        }
        System.gc();
    }

    public void setActivThreadStatus(Boolean myServiceThreadStatus) {
        this.myServiceThreadStatus = myServiceThreadStatus.booleanValue();
    }

    public boolean getActivThreadStatus() {
        return this.myServiceThreadStatus;
    }

    public static synchronized MyApplication getInstance() {
        if (instance == null) {
            instance = new MyApplication();
        }
        return instance;
    }

    public void addActivity(Activity activity) {
        this.mList.add(activity);
    }

    public void removeActivity(Activity activity) {
        this.mList.remove(activity);
    }

    public void exit() {
        try {
            for (Activity activity : this.mList) {
                if (activity != null) {
                    activity.finish();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initLeakCanary() {
        if (LeakCanary.isInAnalyzerProcess(this)) {
            return;
        }
        LeakCanary.install(this);
    }

    public void finishSingleActivity(Activity activity) {
        if (activity != null) {
            if (this.mList.contains(activity)) {
                this.mList.remove(activity);
            }
            activity.finish();
        }
    }

    @Override // android.app.Application, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
        System.gc();
    }

    @Override // android.app.Application
    public void onTerminate() {
        Log.e(TAG, "onTerminate");
        super.onTerminate();
    }

    public String getVersion() throws PackageManager.NameNotFoundException {
        try {
            PackageManager manager = getPackageManager();
            PackageInfo info = manager.getPackageInfo(getPackageName(), 0);
            String version = info.versionName;
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public void initTbSdk(int machineType, int baudRate, int inquireTime) {
        SerialOperation.getInstanceof().initSerial(this, TbSdkUtil.KEY, machineType, baudRate, inquireTime, new OnReceiveDataListener() { // from class: en.openvem.standardv2.module.main.MyApplication.2
            @Override // com.tbtech.lynn.sell.listener.OnReceiveDataListener
            public void onReceiveData(String jsonStr) {
                Log.i(MyApplication.TAG, "onReceiveData 回调 ==== " + jsonStr);
            }

            @Override // com.tbtech.lynn.sell.listener.OnReceiveDataListener
            public void onDeviceIDListener(String deviceID) {
                Log.i(MyApplication.TAG, "onDeviceIDListener  回调 ==== " + deviceID);
            }

            @Override // com.tbtech.lynn.sell.listener.OnReceiveDataListener
            public void onOpenningCellListener(int cabinetID, int cellID) {
                Log.i(MyApplication.TAG, "onOpenningCellListener 回调  ==== cabinetID:" + cabinetID + "cellID:" + cellID);
            }

            @Override // com.tbtech.lynn.sell.listener.OnReceiveDataListener
            public void onOpenCellSuccessListener(int cabinetID, int cellID) {
                MotorTestCallBack.doMotorStatus(true);
                CommandCallBack.doDelvier(1, cellID, "出货成功");
                Log.i(MyApplication.TAG, "onOpenCellSuccessListener  ==== 出货成功cabinetID:" + cabinetID + "cellID:" + cellID);
            }

            @Override // com.tbtech.lynn.sell.listener.OnReceiveDataListener
            public void onOpenCellFailListener(int cabinetID, int cellID, int errCode) {
                MotorTestCallBack.doMotorStatus(false);
                CommandCallBack.doDelvier(2, cellID, "出货失败:" + errCode);
                Log.i(MyApplication.TAG, "onOpenCellFailListener  ==== 出货失败cabinetID:" + cabinetID + "cellID:" + cellID + "errCode：" + errCode);
            }
        });
        SerialOperation.getInstanceof().setCabinetNum(1);
    }

    public void initADH815Port() {
        PortController.init(this, "ttyS", 1, ConfigUtil.baudrate_38400);
        PortController.enableLog(true);
        PortController.setStateListener(new DevicesStateListener() { // from class: en.openvem.standardv2.module.main.MyApplication.3
            @Override // com.epton.sdk.callback.DevicesStateListener
            public void onStateChanged(int[] ints, byte[] bytes) {
            }

            @Override // com.epton.sdk.callback.DevicesStateListener
            public void onModeChanged() {
            }

            @Override // com.epton.sdk.callback.DevicesStateListener
            public void onDisconnected(int i) {
            }
        });
        PortController.setTemperature(0, 26);
        if (SystemData.is_shipment == 0) {
            PortController.set815Mode(1, "00");
        } else {
            PortController.set815Mode(1, "80");
        }
    }

    public static String bytes2HexStr(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        char[] chHex = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (int i = 0; i < bytes.length; i++) {
            sb.append(chHex[(bytes[i] & 240) >>> 4]);
            sb.append(chHex[bytes[i] & 15]);
            sb.append(" ");
        }
        return sb.toString();
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:8:0x0012 -> B:23:0x0020). Please report as a decompilation issue!!! */
    public String getConfig(String key) {
        DataSql dataSql = new DataSql(this);
        String close_mdb = null;
        try {
            try {
                try {
                    close_mdb = dataSql.getConfigValue(key, ConfigData.CONFIG_TRUE);
                    dataSql.Close();
                } catch (Exception e) {
                    e.printStackTrace();
                    dataSql.Close();
                }
            } catch (Throwable th) {
                try {
                    dataSql.Close();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                throw th;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        return close_mdb;
    }

    public String getConfig(String key, String value) {
        DataSql dataSql = new DataSql(getApplicationContext());
        String close_mdb = null;
        try {
            try {
                try {
                    close_mdb = dataSql.getConfigValue(key, value);
                    dataSql.Close();
                } catch (Exception e) {
                    e.printStackTrace();
                    dataSql.Close();
                }
            } catch (Throwable th) {
                try {
                    dataSql.Close();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                throw th;
            }
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        return close_mdb;
    }

    public void saveConfig(String key, String value) {
        DataSql dataSql = new DataSql(getApplicationContext());
        try {
            try {
                try {
                    dataSql.saveConfigValue(key, value);
                    dataSql.Close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                dataSql.Close();
            }
        } catch (Throwable th) {
            try {
                dataSql.Close();
            } catch (Exception e3) {
                e3.printStackTrace();
            }
            throw th;
        }
    }
}
