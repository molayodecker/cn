package com.qiniu.android.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Process;
import android.telephony.CellInfo;
import android.telephony.CellInfoCdma;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthCdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.TelephonyManager;
import en.openvem.standardv2.module.mysqlite.goodsdata.SystemData;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.List;

/* loaded from: classes2.dex */
public final class AndroidNetwork {
    public static boolean isNetWorkReady() {
        Context c = ContextGetter.applicationContext();
        if (c == null) {
            return true;
        }
        ConnectivityManager connMgr = (ConnectivityManager) c.getSystemService("connectivity");
        try {
            NetworkInfo info = connMgr.getActiveNetworkInfo();
            if (info != null) {
                if (info.isConnected()) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    public static String getHostIP() throws SocketException {
        String hostIp = null;
        try {
            Enumeration nis = NetworkInterface.getNetworkInterfaces();
            while (nis.hasMoreElements()) {
                NetworkInterface ni = nis.nextElement();
                Enumeration<InetAddress> ias = ni.getInetAddresses();
                while (true) {
                    if (ias.hasMoreElements()) {
                        InetAddress ia = ias.nextElement();
                        if (!ia.isLinkLocalAddress() && !ia.isLoopbackAddress()) {
                            hostIp = ia.getHostAddress();
                            break;
                        }
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return hostIp;
    }

    public static String networkType(Context context) {
        ConnectivityManager connectivity;
        NetworkInfo networkInfo;
        if (context == null || (connectivity = (ConnectivityManager) context.getSystemService("connectivity")) == null || (networkInfo = connectivity.getActiveNetworkInfo()) == null || !networkInfo.isConnected()) {
            return Constants.NETWORK_CLASS_UNKNOWN;
        }
        int netWorkType = networkInfo.getType();
        if (netWorkType == 1) {
            return Constants.NETWORK_WIFI;
        }
        if (netWorkType != 0) {
            return Constants.NETWORK_CLASS_UNKNOWN;
        }
        return getNetWorkClass(context);
    }

    private static String getNetWorkClass(Context context) {
        TelephonyManager telephonyManager;
        if (context.checkPermission("android.permission.READ_PHONE_STATE", Process.myPid(), Process.myUid()) != 0 || (telephonyManager = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE)) == null) {
            return Constants.NETWORK_CLASS_UNKNOWN;
        }
        switch (telephonyManager.getNetworkType()) {
        }
        return Constants.NETWORK_CLASS_UNKNOWN;
    }

    public static int getMobileDbm() {
        List<CellInfo> cellInfoList;
        Context context = ContextGetter.applicationContext();
        TelephonyManager tm = (TelephonyManager) context.getSystemService(SystemData.SYSTEM_PHONE);
        if (Build.VERSION.SDK_INT < 17 || context.checkPermission("android.permission.ACCESS_COARSE_LOCATION", Process.myPid(), Process.myUid()) != 0 || context.checkPermission("android.permission.ACCESS_FINE_LOCATION", Process.myPid(), Process.myUid()) != 0 || (cellInfoList = tm.getAllCellInfo()) == null) {
            return -1;
        }
        for (CellInfo cellInfo : cellInfoList) {
            if (cellInfo instanceof CellInfoGsm) {
                CellSignalStrengthGsm cellSignalStrengthGsm = ((CellInfoGsm) cellInfo).getCellSignalStrength();
                int dbm = cellSignalStrengthGsm.getDbm();
                return dbm;
            }
            if (cellInfo instanceof CellInfoCdma) {
                CellSignalStrengthCdma cellSignalStrengthCdma = ((CellInfoCdma) cellInfo).getCellSignalStrength();
                int dbm2 = cellSignalStrengthCdma.getDbm();
                return dbm2;
            }
            if (cellInfo instanceof CellInfoLte) {
                CellSignalStrengthLte cellSignalStrengthLte = ((CellInfoLte) cellInfo).getCellSignalStrength();
                int dbm3 = cellSignalStrengthLte.getDbm();
                return dbm3;
            }
            if (Build.VERSION.SDK_INT >= 18 && (cellInfo instanceof CellInfoWcdma)) {
                CellSignalStrengthWcdma cellSignalStrengthWcdma = ((CellInfoWcdma) cellInfo).getCellSignalStrength();
                int dbm4 = cellSignalStrengthWcdma.getDbm();
                return dbm4;
            }
        }
        return -1;
    }
}
