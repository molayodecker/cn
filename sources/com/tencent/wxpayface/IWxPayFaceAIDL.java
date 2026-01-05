package com.tencent.wxpayface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import com.tencent.wxpayface.IWxPayFaceCallbackAIDL;
import java.util.Map;

/* loaded from: classes2.dex */
public interface IWxPayFaceAIDL extends IInterface {
    void getWxpayfaceCode(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void getWxpayfaceRawdata(IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void getWxpayfaceUserInfo(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void initWxpayface(IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void releaseWxpayface() throws RemoteException;

    void reportInfo(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void reportOrder(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void stopWxpayface(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void updateWxpayfaceBannerState(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    void updateWxpayfacePayResult(Map map, IWxPayFaceCallbackAIDL iWxPayFaceCallbackAIDL) throws RemoteException;

    public static abstract class Stub extends Binder implements IWxPayFaceAIDL {
        private static final String DESCRIPTOR = "com.tencent.wxpayface.IWxPayFaceAIDL";
        static final int TRANSACTION_getWxpayfaceCode = 3;
        static final int TRANSACTION_getWxpayfaceRawdata = 2;
        static final int TRANSACTION_getWxpayfaceUserInfo = 8;
        static final int TRANSACTION_initWxpayface = 1;
        static final int TRANSACTION_releaseWxpayface = 7;
        static final int TRANSACTION_reportInfo = 5;
        static final int TRANSACTION_reportOrder = 6;
        static final int TRANSACTION_stopWxpayface = 9;
        static final int TRANSACTION_updateWxpayfaceBannerState = 10;
        static final int TRANSACTION_updateWxpayfacePayResult = 4;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IWxPayFaceAIDL asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IWxPayFaceAIDL)) {
                return (IWxPayFaceAIDL) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            switch (code) {
                case 1:
                    data.enforceInterface(DESCRIPTOR);
                    IWxPayFaceCallbackAIDL _arg0 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    initWxpayface(_arg0);
                    reply.writeNoException();
                    return true;
                case 2:
                    data.enforceInterface(DESCRIPTOR);
                    IWxPayFaceCallbackAIDL _arg02 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    getWxpayfaceRawdata(_arg02);
                    reply.writeNoException();
                    return true;
                case 3:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl = getClass().getClassLoader();
                    Map _arg03 = data.readHashMap(cl);
                    IWxPayFaceCallbackAIDL _arg1 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    getWxpayfaceCode(_arg03, _arg1);
                    reply.writeNoException();
                    return true;
                case 4:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl2 = getClass().getClassLoader();
                    Map _arg04 = data.readHashMap(cl2);
                    IWxPayFaceCallbackAIDL _arg12 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    updateWxpayfacePayResult(_arg04, _arg12);
                    reply.writeNoException();
                    return true;
                case 5:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl3 = getClass().getClassLoader();
                    Map _arg05 = data.readHashMap(cl3);
                    IWxPayFaceCallbackAIDL _arg13 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    reportInfo(_arg05, _arg13);
                    reply.writeNoException();
                    return true;
                case 6:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl4 = getClass().getClassLoader();
                    Map _arg06 = data.readHashMap(cl4);
                    IWxPayFaceCallbackAIDL _arg14 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    reportOrder(_arg06, _arg14);
                    reply.writeNoException();
                    return true;
                case 7:
                    data.enforceInterface(DESCRIPTOR);
                    releaseWxpayface();
                    reply.writeNoException();
                    return true;
                case 8:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl5 = getClass().getClassLoader();
                    Map _arg07 = data.readHashMap(cl5);
                    IWxPayFaceCallbackAIDL _arg15 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    getWxpayfaceUserInfo(_arg07, _arg15);
                    reply.writeNoException();
                    return true;
                case 9:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl6 = getClass().getClassLoader();
                    Map _arg08 = data.readHashMap(cl6);
                    IWxPayFaceCallbackAIDL _arg16 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    stopWxpayface(_arg08, _arg16);
                    reply.writeNoException();
                    return true;
                case 10:
                    data.enforceInterface(DESCRIPTOR);
                    ClassLoader cl7 = getClass().getClassLoader();
                    Map _arg09 = data.readHashMap(cl7);
                    IWxPayFaceCallbackAIDL _arg17 = IWxPayFaceCallbackAIDL.Stub.asInterface(data.readStrongBinder());
                    updateWxpayfaceBannerState(_arg09, _arg17);
                    reply.writeNoException();
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        private static class Proxy implements IWxPayFaceAIDL {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void initWxpayface(IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void getWxpayfaceRawdata(IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void getWxpayfaceCode(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void updateWxpayfacePayResult(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void reportInfo(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void reportOrder(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void releaseWxpayface() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void getWxpayfaceUserInfo(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void stopWxpayface(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // com.tencent.wxpayface.IWxPayFaceAIDL
            public void updateWxpayfaceBannerState(Map info, IWxPayFaceCallbackAIDL cb) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeMap(info);
                    _data.writeStrongBinder(cb != null ? cb.asBinder() : null);
                    this.mRemote.transact(10, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
