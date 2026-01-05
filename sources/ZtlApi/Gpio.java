package ZtlApi;

import android.util.Log;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

/* loaded from: classes2.dex */
public class Gpio {
    private static final String TAG = "GPIO";
    String gpio_name;
    private int mPort;
    public static final String[] rk3288 = {"", "GPIO0_C2", "GPIO7_B5", "GPIO8_B0", "GPIO7_B4", "GPIO7_C5", "GPIO7_B3", "GPIO8_A2", "GPIO7_A6", "GPIO8_A1", "GPIO7_A5"};
    public static final String[] rk3126c = {"", "GPIO1_C7", "GPIO2_A2", "GPIO1_A7", "GPIO2_A0", "GPIO2_A1", "GPIO0_C7", "GPIO2_A6", "GPIO2_A3", "GPIO1_A3", "GPIO3_C5"};
    public static final String[] CQA64 = {"", "PE7", "PE4", "PE3", "PE2", "PE1"};
    public static final String[] rk3368 = {"", "GPIO1_A2", "GPIO1_B6", "GPIO1_A3", "GPIO1_B7", "GPIO1_A4", "GPIO1_C0", "GPIO1_A5", "GPIO1_C1", "GPIO1_A6", "GPIO1_A7"};
    public static final String[] rk3399 = {"", "GPIO2_B2", "GPIO2_A5", "GPIO2_A3", "GPIO2_A1", "GPIO2_A6", "GPIO2_B0", "GPIO2_A4", "GPIO2_B1", "GPIO2_B4", "GPIO2_A0", "GPIO2_A7", "GPIO2_A2"};
    public static final HashMap<String, String[]> GpioNameMap = new HashMap<String, String[]>() { // from class: ZtlApi.Gpio.1
        {
            put("rk3288", Gpio.rk3288);
            put("rk3126", Gpio.rk3126c);
            put("A64", Gpio.CQA64);
            put("rk3368", Gpio.rk3368);
            put("rk3399", Gpio.rk3399);
        }
    };
    private boolean isGpioPortPrepared = false;
    private File mGpioExport = null;
    private File mGpioUnExport = null;
    private File mGpioPort = null;
    private File mGpioPortDirection = null;
    private File mGpioPortValue = null;
    private String gpio_export = "/sys/class/gpio/export";
    private String gpio_unexport = "/sys/class/gpio/unexport";
    private String gpio_port = "/sys/class/gpio/gpio";
    String lastError = "";
    int trynCount = 0;

    public boolean open(String strPort) throws IOException {
        if (strPort == null || strPort.isEmpty()) {
            return false;
        }
        this.gpio_name = strPort;
        int nValue = ZtlManager.GetInstance().gpioStringToInt(strPort);
        if (nValue == -1) {
            return false;
        }
        this.mPort = nValue;
        this.mGpioExport = new File(this.gpio_export);
        this.mGpioUnExport = new File(this.gpio_unexport);
        boolean zPrepare_gpio_port = prepare_gpio_port(this.mPort);
        this.isGpioPortPrepared = zPrepare_gpio_port;
        return zPrepare_gpio_port;
    }

    public boolean open(int strPort) throws IOException {
        this.gpio_name = strPort + "";
        if (strPort == -1) {
            return false;
        }
        this.mPort = strPort;
        this.mGpioExport = new File(this.gpio_export);
        this.mGpioUnExport = new File(this.gpio_unexport);
        boolean zPrepare_gpio_port = prepare_gpio_port(this.mPort);
        this.isGpioPortPrepared = zPrepare_gpio_port;
        return zPrepare_gpio_port;
    }

    public String getDirection() throws IOException {
        File file;
        if (!this.isGpioPortPrepared || (file = this.mGpioPortDirection) == null || !file.exists()) {
            return "unknown";
        }
        String strDir = readGpioNode(this.mGpioPortDirection);
        return strDir;
    }

    public void setDirection(String dir) throws IOException {
        if (this.isGpioPortPrepared && this.mGpioPortDirection != null && !getDirection().equals(dir)) {
            writeGpioNode(this.mGpioPortDirection, dir);
        }
    }

    public int getValue() {
        String string;
        if (!this.isGpioPortPrepared || this.mGpioPortDirection == null || (string = readGpioNode(this.mGpioPortValue)) == null) {
            return -1;
        }
        if (string.equals(ConfigUtil.WX_FACE_YONG_UNKNOW)) {
            return 0;
        }
        if (string.equals(ConfigUtil.WX_FACE_YONG)) {
            return 1;
        }
        try {
            int value = Integer.valueOf(string).intValue();
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public int getValue(String direction) throws IOException {
        if (!this.isGpioPortPrepared || !this.mGpioPort.exists() || !this.mGpioPortDirection.exists()) {
            return -1;
        }
        String strCurDirection = readGpioNode(this.mGpioPortDirection);
        if (strCurDirection.equals(direction)) {
            return getValue();
        }
        setDirection(direction);
        return getValue();
    }

    public void setValue(int value) throws IOException {
        if (this.isGpioPortPrepared && getValue() != value) {
            writeGpioNode(this.mGpioPortValue, Integer.toString(value));
        }
    }

    public void setValue(String direction, int value) throws IOException {
        if (!this.isGpioPortPrepared) {
            return;
        }
        if (!getDirection().equals(direction)) {
            writeGpioNode(this.mGpioPortDirection, direction);
        }
        writeGpioNode(this.mGpioPortValue, Integer.toString(value));
    }

    private void writeGpioNode(File file, String value) throws IOException {
        if (file.exists() && file.exists()) {
            try {
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(value.getBytes(), 0, value.getBytes().length);
                fos.flush();
                fos.close();
                this.trynCount = 0;
            } catch (IOException e) {
                String error = e.toString();
                if (error.contains("Permission denied")) {
                    this.trynCount++;
                    ZtlManager.GetInstance().execRootCmdSilent("chmod 777 " + file.getAbsolutePath());
                    Log.e(TAG, "正在申请权限");
                    if (this.trynCount > 2) {
                        Log.e(TAG, "权限申请不通过");
                        return;
                    } else {
                        writeGpioNode(file, value);
                        return;
                    }
                }
                this.trynCount++;
                Log.e(TAG, "writeGpioNode " + this.gpio_name + " 错误");
                e.printStackTrace();
                if (this.trynCount > 2) {
                    Log.e(TAG, "权限申请不通过");
                }
            }
        }
    }

    private boolean prepare_gpio_port(int port) throws IOException {
        File file = this.mGpioExport;
        if (file == null || !file.exists()) {
            return false;
        }
        String path = this.gpio_port + port;
        boolean bbb = ZtlManager.GetInstance().isExist(path);
        if (!bbb) {
            writeGpioNode(this.mGpioExport, Integer.toString(port));
        }
        String path_direction = path + "/direction";
        String path_value = path + "/value";
        File file2 = new File(path);
        this.mGpioPort = file2;
        if (!file2.exists()) {
            if (this.gpio_name != null) {
                Log.e(TAG, "系统没有导出" + this.gpio_name + " 请看文档或查询定昌技术支持");
            }
            this.lastError = "系统没有导出这个io口。请看文档或查询定昌技术支持" + this.mPort;
            return false;
        }
        this.mGpioPortDirection = new File(path_direction);
        this.mGpioPortValue = new File(path_value);
        return this.mGpioPort.exists() && this.mGpioPortDirection.exists() && this.mGpioPortValue.exists();
    }

    public String getLastError() {
        String ls = this.lastError;
        this.lastError = "";
        return ls;
    }

    private boolean gpio_request() {
        return this.isGpioPortPrepared;
    }

    void gpio_free() throws IOException {
        if (!this.isGpioPortPrepared) {
            return;
        }
        writeGpioNode(this.mGpioUnExport, Integer.toString(this.mPort));
    }

    private String readGpioNode(File file) throws IOException {
        String string = null;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            string = reader.readLine();
            reader.close();
            return string;
        } catch (IOException e) {
            e.printStackTrace();
            return string;
        }
    }
}
