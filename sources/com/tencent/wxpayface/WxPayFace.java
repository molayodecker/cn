package com.tencent.wxpayface;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.IBinder;
import android.util.Log;
import com.tencent.wxpayface.IWxPayFaceAIDL;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class WxPayFace {
    public static final String KEY_PROXY = "proxy";
    public static final String TAG = "WxPayFace";
    private Context mContext;
    private IWxPayFaceCallbackAIDL mInitCallback;
    private IWxPayFaceAIDL service;
    private static WxPayFace instance = null;
    private static Map PROXY_MAP = null;
    private boolean mIsServiceConnected = false;
    private boolean mIsServiceConnecting = false;
    private ServiceConnection conn = new ServiceConnection() { // from class: com.tencent.wxpayface.WxPayFace.1
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName arg0) {
            WxPayFace.this.mIsServiceConnected = false;
            WxPayFace.this.mIsServiceConnecting = false;
            Log.d(WxPayFace.TAG, "onServiceDisconnected");
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder binder) {
            WxPayFace.this.mIsServiceConnected = true;
            WxPayFace.this.mIsServiceConnecting = false;
            Log.d(WxPayFace.TAG, "onServiceConnected");
            WxPayFace.this.service = IWxPayFaceAIDL.Stub.asInterface(binder);
            try {
                WxPayFace.this.service.initWxpayface(WxPayFace.this.mInitCallback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    public static WxPayFace getInstance() {
        synchronized (WxPayFace.class) {
            if (instance == null) {
                instance = new WxPayFace();
            }
        }
        return instance;
    }

    public void initWxpayface(Context cxt, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        PROXY_MAP = null;
        Intent intent = new Intent("com.tencent.faceservice");
        Intent eintent = new Intent(createExplicitFromImplicitIntent(cxt, intent));
        cxt.bindService(eintent, this.conn, 1);
        this.mInitCallback = wxpayfaceCallBack;
        this.mContext = cxt;
        this.mIsServiceConnecting = true;
    }

    public void initWxpayface(Context cxt, Map info, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        PROXY_MAP = info;
        Intent intent = new Intent("com.tencent.faceservice");
        Intent eintent = new Intent(createExplicitFromImplicitIntent(cxt, intent));
        eintent.putExtra(KEY_PROXY, (Serializable) info);
        cxt.bindService(eintent, this.conn, 1);
        this.mInitCallback = wxpayfaceCallBack;
        this.mContext = cxt;
        this.mIsServiceConnecting = true;
    }

    public void getWxpayfaceRawdata(IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            if (!this.mIsServiceConnected) {
                tryReconnectService(wxpayfaceCallBack);
            } else {
                this.service.getWxpayfaceRawdata(wxpayfaceCallBack);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getWxpayfaceCode(Map bean, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        Log.d(TAG, "client| getWxpayfaceCode");
        try {
            if (!this.mIsServiceConnected) {
                tryReconnectService(wxpayfaceCallBack);
            } else {
                this.service.getWxpayfaceCode(bean, wxpayfaceCallBack);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateWxpayfacePayResult(Map bean, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        Log.d(TAG, "client| speed | updateWxpayfacePayResult");
        try {
            if (!this.mIsServiceConnected) {
                tryReconnectService(wxpayfaceCallBack);
            } else {
                this.service.updateWxpayfacePayResult(bean, wxpayfaceCallBack);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reportInfo(Map info, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            this.service.reportInfo(info, wxpayfaceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reportOrder(Map info, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            this.service.reportOrder(info, wxpayfaceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void getWxpayfaceUserInfo(Map bean, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            this.service.getWxpayfaceUserInfo(bean, wxpayfaceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopWxpayface(Map bean, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            this.service.stopWxpayface(bean, wxpayfaceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateWxpayfaceBannerState(Map bean, IWxPayFaceCallbackAIDL wxpayfaceCallBack) {
        try {
            this.service.updateWxpayfaceBannerState(bean, wxpayfaceCallBack);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void releaseWxpayface(Context cxt) {
        Log.d(TAG, "releaseWxpayface");
        try {
            cxt.unbindService(this.conn);
            this.mIsServiceConnected = false;
            this.mIsServiceConnecting = false;
            this.mInitCallback = null;
            this.mContext = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void tryReconnectService(IWxPayFaceCallbackAIDL callbackAIDL) {
        try {
            HashMap map = new HashMap();
            map.put("return_code", "FAIL");
            map.put("return_msg", "Service Unconnected");
            callbackAIDL.response(map);
            if (this.mIsServiceConnecting) {
                return;
            }
            this.mIsServiceConnecting = true;
            Map map2 = PROXY_MAP;
            if (map2 != null) {
                initWxpayface(this.mContext, map2, this.mInitCallback);
            } else {
                initWxpayface(this.mContext, this.mInitCallback);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Intent createExplicitFromImplicitIntent(Context context, Intent implicitIntent) {
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfo = pm.queryIntentServices(implicitIntent, 0);
        if (resolveInfo == null || resolveInfo.size() != 1) {
            return null;
        }
        ResolveInfo serviceInfo = resolveInfo.get(0);
        String packageName = serviceInfo.serviceInfo.packageName;
        String className = serviceInfo.serviceInfo.name;
        ComponentName component = new ComponentName(packageName, className);
        Intent explicitIntent = new Intent(implicitIntent);
        explicitIntent.setComponent(component);
        return explicitIntent;
    }
}
