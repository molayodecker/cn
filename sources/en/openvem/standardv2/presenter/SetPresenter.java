package en.openvem.standardv2.presenter;

import android.content.Context;
import android.content.res.Resources;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Log;
import en.openvem.standardv2.model.SetModel;
import en.openvem.standardv2.ui.SetView;
import en.openvem.standardv3.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes3.dex */
public class SetPresenter {
    private Context context;
    private List<SetModel> setModelList;
    private SetView setView;
    private Timer timer;
    private String TAG = getClass().getSimpleName();
    private boolean isUsb = false;
    private int[] image_Id = {R.mipmap.item_set, R.mipmap.item_test, R.mipmap.item_replenishment, R.mipmap.item_order, R.mipmap.item_ad, R.mipmap.item_data, R.mipmap.item_version, R.mipmap.item_system_close, R.mipmap.item_reboot, R.mipmap.item_reboot, R.mipmap.item_reboot, R.mipmap.item_reboot};

    public SetPresenter(Context context, SetView setView) {
        this.setView = setView;
        this.context = context;
    }

    public void setGridViewData() throws Resources.NotFoundException {
        this.setModelList = new ArrayList();
        String[] setData_Msg = this.context.getResources().getStringArray(R.array.set_data_msg);
        for (int i = 0; i < setData_Msg.length; i++) {
            SetModel setModel = new SetModel();
            setModel.setImageId(this.image_Id[i]);
            setModel.setText(setData_Msg[i]);
            this.setModelList.add(setModel);
        }
        this.setView.OnMyGridView(this.setModelList, 9, 3);
    }

    public void clearData() {
        List<SetModel> list = this.setModelList;
        if (list != null) {
            list.clear();
            this.setModelList = null;
        }
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
    }

    public boolean isUsb(Context context) {
        HashMap<String, UsbDevice> deviceList = ((UsbManager) context.getSystemService("usb")).getDeviceList();
        boolean z = false;
        if (deviceList.size() == 0) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        for (UsbDevice usbDevice : deviceList.values()) {
            sb.append("DeviceName=" + usbDevice.getDeviceName() + "\n");
            sb.append("DeviceId=" + usbDevice.getDeviceId() + "\n");
            sb.append("VendorId=" + usbDevice.getVendorId() + "\n");
            sb.append("ProductId=" + usbDevice.getProductId() + "\n");
            sb.append("DeviceClass=" + usbDevice.getDeviceClass() + "\n");
            if (usbDevice.getDeviceClass() == 0) {
                try {
                    UsbInterface usbInterface = usbDevice.getInterface(z ? 1 : 0);
                    usbInterface.getInterfaceClass();
                    sb.append("device Class 为0-------------\n");
                    sb.append("Interface.describeContents()=" + usbInterface.describeContents() + "\n");
                    sb.append("Interface.getEndpointCount()=" + usbInterface.getEndpointCount() + "\n");
                    sb.append("Interface.getId()=" + usbInterface.getId() + "\n");
                    sb.append("Interface.getInterfaceClass()=" + usbInterface.getInterfaceClass() + "\n");
                    if (usbInterface.getInterfaceClass() == 7) {
                        sb.append("此设备是打印机\n");
                    } else if (usbInterface.getInterfaceClass() == 8) {
                        sb.append("此设备是U盘\n");
                        Log.e(this.TAG, "此设备是U盘");
                        z = true;
                        return true;
                    }
                    sb.append("anInterface.getInterfaceProtocol()=" + usbInterface.getInterfaceProtocol() + "\n");
                    sb.append("anInterface.getInterfaceSubclass()=" + usbInterface.getInterfaceSubclass() + "\n");
                    sb.append("device Class 为0------end-------\n");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            sb.append("DeviceProtocol=" + usbDevice.getDeviceProtocol() + "\n");
            sb.append("DeviceSubclass=" + usbDevice.getDeviceSubclass() + "\n");
            sb.append("+++++++++++++++++++++++++++\n");
            sb.append("                           \n");
        }
        return z;
    }

    public void checkUsb() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.presenter.SetPresenter.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SetPresenter setPresenter = SetPresenter.this;
                setPresenter.isUsb = setPresenter.isUsb(setPresenter.context);
            }
        }, 1000L, 1000L);
    }

    public void inTo_System() {
        this.setView.inTo_System();
    }
}
