package ZtlApi;

import en.openvem.standardv2.module.mysqlite.installdata.DataSQLiteHelper;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class CpuInfo {
    public int cpuTemp;
    public int gpuFreq;
    public int gpuMaxFreq;
    public String gpuName;
    public int gpuTemp;
    public int gpu_utilisation;
    public int memFree;
    public int memTotal;
    public float usage;
    public List<SubCore> mCores = new ArrayList();
    DevType devType = DevType.dt_3288_5_1;
    BaseDev curDev = null;
    Eventhandler eventhandler = null;
    boolean bexit = false;

    enum DevType {
        dt_3288_5_1,
        dt_3288_7_1,
        dt_3399,
        dt_3328,
        dt_3128,
        dt_3368,
        dt_A33,
        dt_A64,
        dt_3568
    }

    public interface Eventhandler {
        void OnInitOK(CpuInfo cpuInfo);

        void OnUpdate();
    }

    public static class SubCore {
        public int cur_freq;
        public String governor;
        public int max_freq;
        DevType mdevType;
        public int min_freq;
        public String name;
        public Object tag;

        public String formatFreq() {
            int cfMhz = this.cur_freq / 1000;
            int mfMhz = this.max_freq / 1000;
            int minfMhz = this.min_freq / 1000;
            return (cfMhz == 0 && (this.mdevType == DevType.dt_A33 || this.mdevType == DevType.dt_A64)) ? "休眠" : String.format("%d/(%d-%d)Mhz", Integer.valueOf(cfMhz), Integer.valueOf(minfMhz), Integer.valueOf(mfMhz));
        }

        public void Init(DevType devType) throws IOException {
            this.mdevType = devType;
            String strVaule = CpuInfo.getOnelinevalue(String.format("/sys/devices/system/cpu/%s/cpufreq/cpuinfo_max_freq", this.name));
            if (strVaule != null) {
                this.max_freq = Integer.valueOf(strVaule).intValue();
            } else {
                this.max_freq = 0;
            }
            String strVaule2 = CpuInfo.getOnelinevalue(String.format("/sys/devices/system/cpu/%s/cpufreq/cpuinfo_min_freq", this.name));
            if (strVaule2 != null) {
                this.min_freq = Integer.valueOf(strVaule2).intValue();
            } else {
                this.min_freq = 0;
            }
            if (devType == DevType.dt_A33 || devType == DevType.dt_A64) {
                ZtlManager.GetInstance().execRootCmdSilent("chmod 777 " + String.format("/sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name));
            }
            this.governor = CpuInfo.getOnelinevalue(String.format("/sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name));
        }

        public void Speedup() {
            String fmt = String.format("echo \"performance\" > /sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name);
            ZtlManager.GetInstance().execRootCmdSilent(fmt);
        }

        public static String[] getFreq() {
            try {
                String oneLine = CpuInfo.getOnelinevalue("/sys/devices/system/cpu/cpu0/cpufreq/scaling_available_frequencies");
                return oneLine.split(" ");
            } catch (Exception e) {
                e.printStackTrace();
                return new String[0];
            }
        }

        public void SetFreq(String freq) {
            String fmt = String.format("echo \"userspace\" > /sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name);
            ZtlManager.GetInstance().execRootCmdSilent(fmt);
            String fmt1 = String.format("echo %s > /sys/devices/system/cpu/%s/cpufreq/scaling_setspeed", freq, this.name);
            ZtlManager.GetInstance().execRootCmdSilent(fmt1);
        }

        public void Restore() {
            String fmt = String.format("echo \"interactive\" > /sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name);
            ZtlManager.GetInstance().execRootCmdSilent(fmt);
        }

        public static boolean isExist(String string) {
            File mFile = new File(string);
            return mFile.exists();
        }

        public void Update(boolean updateGover) {
            String strVaule;
            if (isExist(String.format("/sys/devices/system/cpu/%s/cpufreq/scaling_cur_freq", this.name)) && (strVaule = CpuInfo.getOnelinevalue(String.format("/sys/devices/system/cpu/%s/cpufreq/scaling_cur_freq", this.name))) != null) {
                this.cur_freq = Integer.valueOf(strVaule).intValue();
            } else {
                this.cur_freq = 0;
            }
            if (updateGover) {
                this.governor = CpuInfo.getOnelinevalue(String.format("/sys/devices/system/cpu/%s/cpufreq/scaling_governor", this.name));
            }
        }
    }

    abstract class BaseDev {
        public String gpu_base_path = "";
        public String temp_base_path = "";

        abstract int getCPUTemp();

        abstract int getGPUCurfreq();

        abstract int getGPUMaxFreq();

        abstract String getGPUName();

        abstract int getGPUTemp();

        abstract int getGPUUtilisation();

        abstract void speedUp();

        BaseDev() {
        }
    }

    class BD3288_51 extends BaseDev {
        int gpuFreq0;

        BD3288_51() {
            super();
            this.gpuFreq0 = 0;
            this.gpu_base_path = "/sys/bus/platform/devices/ffa30000.gpu/";
            this.temp_base_path = "/sys/bus/platform/drivers/tsadc/ff280000.tsadc/";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return CpuInfo.getOnelinevalue(this.gpu_base_path + "gpuinfo");
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            List<String> lines = CpuInfo.getLines(this.gpu_base_path + "clock", 2);
            if (lines != null && lines.size() >= 2) {
                String gpu_max_freq = lines.get(1);
                String[] gpufreqs = gpu_max_freq.split(",");
                String lastFreq = gpufreqs[gpufreqs.length - 1];
                if (lastFreq.contains("KHz")) {
                    String[] freqs = lastFreq.replace("possible_freqs :", "").trim().split(" ");
                    return Integer.valueOf(freqs[0]).intValue();
                }
            }
            return 0;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getCPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.temp_base_path + "temp1_input");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.temp_base_path + "temp2_input");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() throws IOException {
            int gpu_utilisation0 = 0;
            List<String> lines = CpuInfo.getLines(this.gpu_base_path + "dvfs", 3);
            if (lines.size() >= 3) {
                String utilisation = lines.get(1);
                if (utilisation.contains("gpu_utilisation")) {
                    gpu_utilisation0 = Integer.valueOf(utilisation.replace("gpu_utilisation :", "").trim()).intValue();
                }
                String cur_freq = lines.get(2);
                if (cur_freq.contains("current_gpu_clk_freq")) {
                    this.gpuFreq0 = Integer.valueOf(cur_freq.replace("current_gpu_clk_freq : ", "").replace("MHz", "").trim()).intValue();
                }
            } else if (lines.size() >= 2) {
                String cur_freq2 = lines.get(1);
                if (cur_freq2.contains("current_gpu_clk_freq")) {
                    this.gpuFreq0 = Integer.valueOf(cur_freq2.replace("current_gpu_clk_freq : ", "").replace("MHz", "").trim()).intValue();
                }
            }
            return gpu_utilisation0;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() {
            return this.gpuFreq0;
        }
    }

    class BD3288_71 extends BaseDev {
        int gpuFreq0;

        BD3288_71() {
            super();
            this.gpuFreq0 = 0;
            this.gpu_base_path = "/sys/bus/platform/devices/ffa30000.gpu/";
            this.temp_base_path = "/sys/bus/platform/drivers/tsadc/ff280000.tsadc/";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return CpuInfo.getOnelinevalue(this.gpu_base_path + "gpuinfo");
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String oneLine = CpuInfo.getOnelinevalue(this.gpu_base_path + "devfreq/ffa30000.gpu/available_frequencies");
            String[] gpufreqs = oneLine.split(" ");
            long aaa = Long.valueOf(gpufreqs[gpufreqs.length + (-1)]).longValue();
            return (int) (aaa / 1000);
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone0/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue() / 1000;
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone1/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue() / 1000;
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "utilisation");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "devfreq/ffa30000.gpu/cur_freq");
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l / 1000000);
            }
            return -1;
        }
    }

    class BD3399 extends BaseDev {
        BD3399() {
            super();
            this.gpu_base_path = "/sys/bus/platform/devices/ff9a0000.gpu/";
            this.temp_base_path = "/sys/class/thermal/thermal_zone0/temp/";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
            String fmt = String.format("echo \"performance\" > /sys/bus/platform/devices/ff9a0000.gpu/devfreq/ff9a0000.gpu/governor", new Object[0]);
            ZtlManager.GetInstance().execRootCmdSilent(fmt);
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return CpuInfo.getOnelinevalue(this.gpu_base_path + "gpuinfo");
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String oneLine = CpuInfo.getOnelinevalue(this.gpu_base_path + "devfreq/ff9a0000.gpu/available_frequencies");
            String[] gpufreqs = oneLine.split(" ");
            long aaa = Long.valueOf(gpufreqs[gpufreqs.length + (-1)]).longValue();
            return (int) (aaa / 1000);
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getCPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "utilisation");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "devfreq/ff9a0000.gpu/cur_freq");
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l / 1000000);
            }
            return -1;
        }
    }

    class BD3328 extends BD3399 {
        BD3328() {
            super();
            this.gpu_base_path = "/sys/bus/platform/devices/ff300000.gpu/";
            this.temp_base_path = "/sys/class/thermal/thermal_zone0/temp/";
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "";
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() {
            int temp = super.getCPUTemp();
            return temp / 1000;
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() {
            return (super.getGPUUtilisation() / 256) * 100;
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            List<String> lines = CpuInfo.getLines(this.gpu_base_path + "available_frequencies", 10);
            String strMaxFreq = lines.get(lines.size() + (-1));
            long aaa = Long.valueOf(strMaxFreq).longValue();
            return (int) (aaa / 1000);
        }

        @Override // ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "clock");
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l / 1000000);
            }
            return -1;
        }
    }

    class BD3128 extends BD3328 {
        BD3128() {
            super();
            this.gpu_base_path = "/sys/bus/platform/devices/10091000.gpu/";
        }

        @Override // ZtlApi.CpuInfo.BD3328, ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BD3328, ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "Mali-400MP2";
        }

        @Override // ZtlApi.CpuInfo.BD3328, ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BD3328, ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BD3328, ZtlApi.CpuInfo.BD3399, ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            ZtlManager.GetInstance().execRootCmdSilent("chmod 777 " + this.gpu_base_path + "available_frequencies");
            ZtlManager.GetInstance().execRootCmdSilent("chmod 777 " + this.gpu_base_path + "clock");
            StringBuilder sb = new StringBuilder();
            sb.append(this.gpu_base_path);
            sb.append("available_frequencies");
            List<String> lines = CpuInfo.getLines(sb.toString(), 10);
            String strMaxFreq = lines.get(lines.size() - 1);
            long aaa = Long.valueOf(strMaxFreq).longValue();
            return (int) (aaa / 1000);
        }
    }

    class BD3368 extends BaseDev {
        BD3368() {
            super();
            this.gpu_base_path = "/sys/devices/platform/ffa30000.rogue-g6110/devfreq/ffa30000.rogue-g6110/";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "PowerVR G6110";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone0/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue() / 1000;
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone1/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue() / 1000;
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String oneLine = CpuInfo.getOnelinevalue(this.gpu_base_path + "available_frequencies");
            String[] gpufreqs = oneLine.split(" ");
            long aaa = Long.valueOf(gpufreqs[gpufreqs.length + (-1)]).longValue();
            return (int) (aaa / 1000);
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "load");
            if (value != null) {
                int nLaod = value.indexOf(64);
                return Integer.valueOf(value.substring(0, nLaod)).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() throws IOException {
            String value = CpuInfo.getOnelinevalue(this.gpu_base_path + "cur_freq");
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l / 1000000);
            }
            return -1;
        }
    }

    class BDA33 extends BaseDev {
        BDA33() {
            super();
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "Mali-400 MP2";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/kernel/debug/clk/hosc/pll_gpu/gpu/clk_rate");
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l / 1000);
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() {
            return -1;
        }
    }

    class BDA64 extends BaseDev {
        BDA64() {
            super();
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "Mali-400 MP2";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone0/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/bus/platform/drivers/mali-utgard/1c40000.gpu/dvfs/tempctrl");
            String value2 = value.substring(value.indexOf("temperature:")).replace("temperature: ", "").trim();
            if (value2 != null) {
                int l = Integer.valueOf(value2).intValue();
                return l;
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/bus/platform/drivers/mali-utgard/1c40000.gpu/dvfs/android").replace("MHz", "").trim();
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l * 1000);
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() {
            return -1;
        }
    }

    class BD3568 extends BaseDev {
        BD3568() {
            super();
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        void speedUp() {
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        String getGPUName() {
            return "Mali-G52";
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        public int getCPUTemp() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/class/thermal/thermal_zone0/temp");
            if (value != null) {
                return Integer.valueOf(value).intValue();
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUTemp() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUMaxFreq() throws IOException {
            String value = CpuInfo.getOnelinevalue("/sys/bus/platform/drivers/mali/fde60000.gpu/devfreq/fde60000.gpu/max_freq").replace("MHz", "").trim();
            if (value != null) {
                long l = Long.valueOf(value).longValue();
                return (int) (l * 1000);
            }
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUUtilisation() {
            return -1;
        }

        @Override // ZtlApi.CpuInfo.BaseDev
        int getGPUCurfreq() {
            return -1;
        }
    }

    public void setCPUFreq(String freq) {
        for (int i = 0; i < this.mCores.size(); i++) {
            this.mCores.get(i).SetFreq(freq);
        }
    }

    public void Init(Eventhandler evt) throws IOException {
        this.eventhandler = evt;
        String[] cpu_names = getCpuCount();
        ZtlManager.GetInstance();
        String devTypeStr = ZtlManager.getDeviceVersion();
        if (devTypeStr.contains("3399")) {
            this.devType = DevType.dt_3399;
            this.curDev = new BD3399();
        } else if (devTypeStr.contains("3288")) {
            ZtlManager.GetInstance();
            String sys_v = ZtlManager.getAndroidVersion();
            if (sys_v.contains("5.1")) {
                this.devType = DevType.dt_3288_5_1;
                this.curDev = new BD3288_51();
            } else if (sys_v.contains("7.1")) {
                this.devType = DevType.dt_3288_7_1;
                this.curDev = new BD3288_71();
            }
        } else if (devTypeStr.contains("3328")) {
            this.devType = DevType.dt_3328;
            this.curDev = new BD3328();
        } else if (devTypeStr.contains("3126c") || devTypeStr.contains("3128")) {
            this.devType = DevType.dt_3128;
            this.curDev = new BD3128();
        } else if (devTypeStr.contains("3368")) {
            this.devType = DevType.dt_3368;
            this.curDev = new BD3368();
        } else if (devTypeStr.contains("A33")) {
            this.devType = DevType.dt_A33;
            this.curDev = new BDA33();
        } else if (devTypeStr.contains("A64")) {
            this.devType = DevType.dt_A64;
            this.curDev = new BDA64();
        } else if (devTypeStr.contains("3568") || devTypeStr.contains("3566")) {
            this.devType = DevType.dt_3568;
            this.curDev = new BD3568();
        }
        if (this.curDev == null) {
            this.curDev = new BD3288_51();
        }
        for (int i = 0; i < cpu_names.length; i++) {
            SubCore soc = new SubCore();
            soc.name = cpu_names[i];
            soc.Init(this.devType);
            if ((this.devType == DevType.dt_A33 || this.devType == DevType.dt_A64) && i >= 1) {
                soc.min_freq = this.mCores.get(0).min_freq;
                soc.max_freq = this.mCores.get(0).max_freq;
                soc.governor = this.mCores.get(0).governor;
            }
            this.mCores.add(soc);
        }
        this.gpuName = this.curDev.getGPUName();
        this.gpuMaxFreq = this.curDev.getGPUMaxFreq();
        String strMemTotal = getOnelinevalue("/proc/meminfo");
        if (strMemTotal.contains("MemTotal")) {
            String[] memtos = strMemTotal.replace("MemTotal:", "").trim().split(" ");
            this.memTotal = Integer.valueOf(memtos[0]).intValue();
        }
        Eventhandler eventhandler = this.eventhandler;
        if (eventhandler != null) {
            eventhandler.OnInitOK(this);
        }
    }

    public void SpeedUp() {
        for (int i = 0; i < this.mCores.size(); i++) {
            this.mCores.get(i).Speedup();
        }
        BaseDev baseDev = this.curDev;
        if (baseDev != null) {
            baseDev.speedUp();
        }
    }

    public void Restore() {
        for (int i = 0; i < this.mCores.size(); i++) {
            this.mCores.get(i).Restore();
        }
    }

    public void close() {
        this.bexit = true;
    }

    float getRate() throws InterruptedException, IOException, NumberFormatException {
        Map<String, String> map1 = getCPUUsageSnap();
        long totalTime1 = Long.parseLong(map1.get("user")) + Long.parseLong(map1.get("nice")) + Long.parseLong(map1.get(DataSQLiteHelper.TB_NAME_SYSTEM)) + Long.parseLong(map1.get("idle")) + Long.parseLong(map1.get("iowait")) + Long.parseLong(map1.get("irq")) + Long.parseLong(map1.get("softirq"));
        long idleTime1 = Long.parseLong(map1.get("idle"));
        try {
            Thread.sleep(360L);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map<String, String> map2 = getCPUUsageSnap();
        long totalTime2 = Long.parseLong(map2.get("user")) + Long.parseLong(map2.get("nice")) + Long.parseLong(map2.get(DataSQLiteHelper.TB_NAME_SYSTEM)) + Long.parseLong(map2.get("idle")) + Long.parseLong(map2.get("iowait")) + Long.parseLong(map2.get("irq")) + Long.parseLong(map2.get("softirq"));
        long idleTime2 = Long.parseLong(map2.get("idle"));
        float cpuRate = (((totalTime2 - totalTime1) - (idleTime2 - idleTime1)) * 100) / (totalTime2 - totalTime1);
        return cpuRate;
    }

    static Map<String, String> getCPUUsageSnap() throws IOException {
        String[] cpuInfos = null;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/stat")));
            String load = br.readLine();
            br.close();
            cpuInfos = load.split(" ");
        } catch (IOException e) {
            e.printStackTrace();
        }
        Map<String, String> map = new HashMap<>();
        map.put("user", cpuInfos[2]);
        map.put("nice", cpuInfos[3]);
        map.put(DataSQLiteHelper.TB_NAME_SYSTEM, cpuInfos[4]);
        map.put("idle", cpuInfos[5]);
        map.put("iowait", cpuInfos[6]);
        map.put("irq", cpuInfos[7]);
        map.put("softirq", cpuInfos[8]);
        return map;
    }

    public static String[] getCpuCount() {
        char c;
        List<String> cpu_count = new ArrayList<>();
        File file = new File("/sys/devices/system/cpu");
        File[] fs = file.listFiles();
        for (File f : fs) {
            if (f.getName().contains("cpu") && (c = f.getName().charAt(3)) >= '0' && c <= '9') {
                cpu_count.add(f.getName());
            }
        }
        String[] strs1 = (String[]) cpu_count.toArray(new String[cpu_count.size()]);
        return strs1;
    }

    static String getOnelinevalue(String path) throws IOException {
        List<String> astring = getLines(path, 1);
        if (astring != null) {
            return astring.get(0);
        }
        return null;
    }

    static List<String> getLines(String path, int lineCount) throws IOException {
        List<String> lines = new ArrayList<>();
        try {
            FileReader fr = new FileReader(path);
            BufferedReader br = new BufferedReader(fr);
            int curLine = 0;
            while (curLine < lineCount) {
                String text = br.readLine();
                if (text == null) {
                    break;
                }
                curLine++;
                lines.add(text);
            }
            fr.close();
            return lines;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        } catch (IOException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    static String getSpecail(String path, String key) throws IOException {
        try {
            FileReader fr = new FileReader(path);
            BufferedReader br = new BufferedReader(fr);
            String text = br.readLine();
            while (text != null) {
                if (text.contains(key)) {
                    return text;
                }
                text = br.readLine();
                if (text == null) {
                    break;
                }
            }
            fr.close();
            return null;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return null;
        } catch (IOException e2) {
            e2.printStackTrace();
            return null;
        }
    }
}
