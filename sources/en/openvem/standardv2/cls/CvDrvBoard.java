package en.openvem.standardv2.cls;

import android.util.Log;
import android_serialport_api.SerialPort;
import android_serialport_api.vendele_util.VendeleComUtil;
import android_serialport_api.vendele_util.VendeleCommandUtil;
import com.facebook.stetho.dumpapp.Framer;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.utils.DataUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import kotlin.UByte;

/* loaded from: classes3.dex */
public class CvDrvBoard {
    private static final int FIX_LENGTH = 9;
    private static final int INDEX_FRAME_ADDR = 2;
    private static final int INDEX_FRAME_CMD = 6;
    private static final int INDEX_FRAME_DATA = 8;
    private static final int INDEX_FRAME_DATA_LEN = 7;
    private static final int INDEX_FRAME_FID = 4;
    private static final int INDEX_FRAME_VER = 3;
    private static final int MAX_SLOT_COUNT = 60;
    private static final byte STRATSIGN0 = 87;
    private static final byte STRATSIGN1 = 88;
    private static final byte VER = 102;
    private static short fid = 0;
    private static CvDrvBoard instance = null;
    clsFrame current_frame = null;
    private FileInputStream mInputStream;
    private FileOutputStream mOutputStream;
    private SerialPort sp;

    private static short crc16_update(short crc, byte a) {
        int i;
        short crc2 = (short) (crc ^ a);
        for (int i2 = 0; i2 < 8; i2++) {
            if ((crc2 & 1) != 0) {
                i = ((short) (crc2 >> 1)) ^ (-24575);
            } else {
                i = crc2 >> 1;
            }
            crc2 = (short) i;
        }
        return crc2;
    }

    private static short Slot_GetChk(byte[] bufData, int buflen) {
        byte crc = 0;
        for (int i = 0; i < buflen; i++) {
            crc = (byte) (bufData[i] + crc);
        }
        return crc;
    }

    public int EF_OpenDev(String comid, int baudrate) {
        boolean isopen = false;
        try {
            SerialPort serialPort = new SerialPort(new File(comid), ConfigUtil.baudrate, 0);
            this.sp = serialPort;
            this.mOutputStream = (FileOutputStream) serialPort.getOutputStream();
            this.mInputStream = (FileInputStream) this.sp.getInputStream();
            isopen = true;
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SecurityException e2) {
            e2.printStackTrace();
        }
        if (isopen) {
            return 0;
        }
        return 252;
    }

    public int EF_CloseDev() {
        boolean isclose = false;
        try {
            SerialPort serialPort = this.sp;
            if (serialPort != null) {
                serialPort.close();
                isclose = true;
                this.mOutputStream = null;
                this.mInputStream = null;
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
        if (isclose) {
            return 0;
        }
        return 253;
    }

    private int SendFrame(byte cmd, byte[] data, short len, byte addr) throws InterruptedException {
        this.current_frame = new clsFrame();
        byte[] buf = new byte[4096];
        int i = 0 + 1;
        buf[0] = STRATSIGN0;
        int i2 = i + 1;
        buf[i] = STRATSIGN1;
        int i3 = i2 + 1;
        buf[i2] = addr;
        int i4 = i3 + 1;
        buf[i3] = VER;
        short s = (short) (fid + 1);
        fid = s;
        int i5 = i4 + 1;
        buf[i4] = (byte) (s & 255);
        int i6 = i5 + 1;
        buf[i5] = (byte) ((s >> 8) & 255);
        int i7 = i6 + 1;
        buf[i6] = cmd;
        int i8 = i7 + 1;
        buf[i7] = (byte) len;
        if (len != 0) {
            System.arraycopy(data, 0, buf, i8, len);
            i8 += len;
        }
        short chk = Slot_GetChk(buf, i8);
        buf[i8] = (byte) chk;
        this.current_frame.setData(buf);
        this.current_frame.setLen((short) (i8 + 1));
        this.current_frame.setAddr(addr);
        this.current_frame.setCmd(cmd);
        this.current_frame.setFid(fid);
        try {
            Thread.sleep(200L);
        } catch (InterruptedException e1) {
            e1.printStackTrace();
        }
        String hex_command = DataUtil.bytesToHexString(data, len);
        if (cmd == 40) {
            VendeleCommandUtil.setCmdAndData(VendeleComUtil.CMD_PC_MDB_CASHLESS_ENTER_SESSION, hex_command);
            Log.e("测试非现金", "current_frame:" + DataUtil.bytesToHexString(this.current_frame.getData(), len + 9));
        } else if (cmd == 41) {
            VendeleCommandUtil.setCmdAndData("29", hex_command);
            Log.i("测试非现金", "退出非现金交易状态");
        }
        return 0;
    }

    private void SendData(clsFrame frame2) throws InterruptedException, IOException {
        if (frame2 != null) {
            try {
                this.mInputStream.skip(r0.available());
                this.mOutputStream.write(frame2.getData(), 0, frame2.getLen());
                try {
                    Thread.sleep(frame2.getLen());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(clsToolBox.getTimeLongString(new Date()) + " SEND:");
                clsToolBox.printX(frame2.getData(), frame2.getLen());
            } catch (IOException e2) {
                e2.printStackTrace();
            }
        }
    }

    private void delayTime(int max_time, int need_len, FileInputStream is) throws InterruptedException, IOException {
        int over_time = 0;
        while (is.available() < need_len) {
            try {
                Thread.sleep(50L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            over_time += 50;
            if (max_time < over_time) {
                System.out.println("overtime");
                return;
            }
        }
    }

    private int ReceFrame(clsFrame r_data) throws InterruptedException, IOException {
        byte[] b = new byte[2048];
        int err = 0;
        int rlen = 0;
        while (r_data.getTtl() > 0) {
            try {
                r_data.subTtl();
                rlen = 0;
                err = 0;
                int _max_wait_time = r_data.getWaitTime();
                delayTime(_max_wait_time, 9, this.mInputStream);
                int current_len = this.mInputStream.available();
                if (current_len == 0) {
                    err = 47;
                }
                if (err == 0) {
                    rlen = this.mInputStream.read(b, 0, 9);
                    System.out.print("接收的数据头:");
                    clsToolBox.printX(b, rlen);
                    if (b[0] != 87 || b[1] != 88) {
                        err = 50;
                    } else if (b[2] != this.current_frame.getAddr()) {
                        err = 52;
                    } else if (b[3] != 102 || clsToolBox.little_byte2short(b, 4) != ((short) this.current_frame.getFid())) {
                        err = 54;
                    } else {
                        int len = b[7] & UByte.MAX_VALUE;
                        if (len >= 256) {
                            err = 51;
                        } else {
                            long end_tick = System.currentTimeMillis() + 2000;
                            int need_len = (len + 9) - rlen;
                            while (true) {
                                if (need_len <= 0) {
                                    break;
                                }
                                int i = 50;
                                if (need_len >= 50) {
                                    i = need_len;
                                }
                                int i2 = 500;
                                if (need_len <= 500) {
                                    i2 = need_len;
                                }
                                delayTime(i, i2, this.mInputStream);
                                if (this.mInputStream.available() > 0) {
                                    rlen += this.mInputStream.read(b, rlen, need_len);
                                } else if (end_tick < System.currentTimeMillis()) {
                                    err = 47;
                                    break;
                                }
                                need_len = (len + 9) - rlen;
                            }
                        }
                        if (err == 0 && r_data.getCmd() != b[6]) {
                            err = 48;
                        }
                        if (err == 0 && ((byte) Slot_GetChk(b, rlen - 1)) != b[rlen - 1]) {
                            err = 49;
                        }
                    }
                    if (b[6] == 255) {
                        err = 250;
                    }
                }
                if (err == 0) {
                    break;
                }
                try {
                    Thread.sleep(200L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println("Resend:" + err);
                SendData(this.current_frame);
            } catch (IOException e2) {
                e2.printStackTrace();
                return 251;
            }
        }
        if (err == 0) {
            r_data.setLen((byte) rlen);
            r_data.setData(b);
            System.out.println(clsToolBox.getTimeLongString(new Date()) + " RECE:");
            clsToolBox.printX(r_data.getData(), r_data.getLen());
            return err;
        }
        return err;
    }

    public static CvDrvBoard getInstance() {
        if (instance == null) {
            instance = new CvDrvBoard();
        }
        return instance;
    }

    public int EF_HandShake(clsHandShakePara para) throws InterruptedException, IOException {
        byte[] s_data = new byte[20];
        int i = 0 + 1;
        s_data[0] = 0;
        SendFrame((byte) 0, s_data, (short) i, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 0);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            int j = 8 + 1;
            int j2 = j + 1;
            para.setVer(data[j]);
            int j3 = j2 + 1;
            para.setRowCount(data[j2]);
            int i2 = j3 + 1;
            para.setColCount(data[j3]);
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_PcPoll(clsPcPollPara para) throws InterruptedException, IOException {
        SendFrame((byte) 1, null, (short) 0, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 1);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setCurrent_credit(clsToolBox.little_byte2int(data, 8));
            int i = 8 + 4;
            para.setCoin_state(data[i]);
            int i2 = i + 1;
            para.setBill_state(data[i2]);
            int i3 = i2 + 1;
            para.setCurrent_coin_at_tube(clsToolBox.little_byte2int(data, i3));
            int i4 = i3 + 4;
            int i5 = i4 + 1;
            int mdbCoinFlg = data[i4];
            int i6 = i5 + 1;
            int mdbBillFlg = data[i5];
            int i7 = i6 + 1;
            int payoutreq = data[i6];
            int i8 = i7 + 1;
            para.setPayoutrequest(payoutreq != 0);
            para.setCoin_state(para.getCoin_state() | (mdbCoinFlg << 8));
            para.setBill_state(para.getBill_state() | (mdbBillFlg << 8));
            para.setTemp(clsToolBox.little_byte2short(data, i8));
            int i9 = i8 + 2;
            para.setEvent(clsToolBox.little_byte2int(data, i9));
            int i10 = i9 + 4;
            para.setBaoliu(clsToolBox.little_byte2int(data, i10));
            int i11 = i10 + 4;
            para.setEscrowmony(clsToolBox.little_byte2int(data, i11));
            int mdbCoinFlg2 = i11 + 4;
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_PcSubCredit(clsPcSubCreditPara para) throws InterruptedException, IOException {
        byte[] s = clsToolBox.intToByte(para.getSubCredit());
        int i = s.length;
        SendFrame((byte) 26, s, (short) i, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 26);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setSuccess(data[8] != 0);
            int j = 8 + 1;
            para.setCredit(clsToolBox.little_byte2int(data, j));
            int j2 = j + 4;
            para.setRestCredit(clsToolBox.little_byte2int(data, j2));
            int j3 = j2 + 4;
            para.setPutcoins(clsToolBox.little_byte2int(data, j3));
            para.setPutbills(clsToolBox.little_byte2int(data, j3 + 4));
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_PcAddCredit(clsPcAddCreditPara para) throws InterruptedException, IOException {
        byte[] s = clsToolBox.intToByte(para.getAddCredit());
        int i = s.length;
        SendFrame((byte) 27, s, (short) i, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 27);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setCredit(clsToolBox.little_byte2int(data, 8));
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_PcStartPayOut(clsPcStartPayOutPara para) throws InterruptedException, IOException {
        byte[] s = clsToolBox.intToByte(para.getBaoliu());
        int i = s.length;
        SendFrame((byte) 28, s, (short) i, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 28);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setBaoliu2(data[8]);
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_PcStartPayOutPoll(clsPcPollPayOutPara para) throws InterruptedException, IOException {
        SendFrame((byte) 29, null, (short) 0, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 29);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setRunning(data[8] == 1);
            int j = 8 + 1;
            para.setRestval(clsToolBox.little_byte2int(data, j));
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_mdbStack(clsMdbStackPara clsmdbstackpara) throws InterruptedException, IOException {
        SendFrame((byte) 31, new byte[]{clsmdbstackpara.isDoStack() ? (byte) 1 : (byte) 0}, (short) (0 + 1), (byte) clsmdbstackpara.getAddr());
        clsFrame clsframe = new clsFrame();
        clsframe.setCmd((byte) 31);
        clsframe.setTtl(5);
        int iReceFrame = ReceFrame(clsframe);
        if (iReceFrame == 0) {
            clsframe.getData();
        } else if (iReceFrame == 47) {
        }
        return iReceFrame;
    }

    public int EF_SetCashType(clsSetCashTypePara para) throws InterruptedException, IOException {
        byte[] s = new byte[6];
        int i = clsToolBox.shortToByte((short) para.getCoins(), s, 0);
        SendFrame((byte) 34, s, (short) clsToolBox.shortToByte((short) para.getEscrow(), s, clsToolBox.shortToByte((short) para.getBills(), s, i)), (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 34);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e != 0 && e == 47) {
        }
        return e;
    }

    public int EF_getAmountOfEachCoin(clsMdbGetAmountOfEachTypeCoinPara para) throws InterruptedException, IOException {
        SendFrame((byte) 35, null, (short) 0, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 35);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            int j = 8;
            int[] coin_amount = new int[16];
            for (int n = 0; n < coin_amount.length; n++) {
                coin_amount[n] = clsToolBox.little_byte2int(data, j);
                j += 4;
            }
            para.setCoin_amount(coin_amount);
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_CashlessEnterSession(clsMdbCashlessDeviceEnterSessionPara para) throws InterruptedException {
        byte[] s = new byte[5];
        int i = clsToolBox.intToByte(para.getPrice(), s, 0);
        s[i] = para.getItemid();
        SendFrame((byte) 40, s, (short) (i + 1), (byte) para.getAddr());
        return 0;
    }

    public int EF_CashlessExitSession(clsMdbCashlessDeviceExitSessionPara para) throws InterruptedException {
        SendFrame((byte) 41, null, (short) 0, (byte) para.getAddr());
        return 0;
    }

    public int EF_CashlessPollPaidStatus(clsMdbCashlessDevicePollPara para) throws InterruptedException, IOException {
        SendFrame((byte) 42, null, (short) 0, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 42);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            para.setPayStatus(data[8]);
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_CashlessTellTransforStatus(clsMdbTellCashlessDeviceTransforStatusPara clsmdbtellcashlessdevicetransforstatuspara) throws InterruptedException, IOException {
        byte[] bArr = new byte[2];
        int i = 0 + 1;
        bArr[0] = clsmdbtellcashlessdevicetransforstatuspara.isSuccess() ? (byte) 1 : (byte) 0;
        bArr[i] = clsmdbtellcashlessdevicetransforstatuspara.getItemid();
        SendFrame((byte) 43, bArr, (short) (i + 1), (byte) clsmdbtellcashlessdevicetransforstatuspara.getAddr());
        clsFrame clsframe = new clsFrame();
        clsframe.setCmd((byte) 43);
        clsframe.setTtl(5);
        int iReceFrame = ReceFrame(clsframe);
        if (iReceFrame == 0) {
            clsframe.getData();
        } else if (iReceFrame == 47) {
        }
        return iReceFrame;
    }

    public int EF_CashlessTellCashSales(clsMdbTellCashlessCashSalesCompletePara para) throws InterruptedException, IOException {
        byte[] s = new byte[5];
        int i = clsToolBox.intToByte(para.getPrice(), s, 0);
        s[i] = para.getItemid();
        SendFrame((byte) 44, s, (short) (i + 1), (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd((byte) 44);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            r_data.getData();
        } else if (e == 47) {
        }
        return e;
    }

    public int EF_getEachCashTypeCredit(clsMdbGetEachCashTypeCompletePara para) throws InterruptedException, IOException {
        SendFrame(Framer.STDIN_FRAME_PREFIX, null, (short) 0, (byte) para.getAddr());
        clsFrame r_data = new clsFrame();
        r_data.setCmd(Framer.STDIN_FRAME_PREFIX);
        r_data.setTtl(5);
        int e = ReceFrame(r_data);
        if (e == 0) {
            byte[] data = r_data.getData();
            int j = 8;
            int[] coins = new int[16];
            int[] bills = new int[16];
            int n = 0;
            while (n < coins.length) {
                coins[n] = data[j];
                n++;
                j++;
            }
            int n2 = clsToolBox.little_byte2short(data, j);
            para.setCoin_decimal(n2);
            int j2 = j + 2;
            para.setBill_contrycode(clsToolBox.little_byte2short(data, j2));
            int j3 = j2 + 2;
            int coinscale = clsToolBox.little_byte2short(data, j3);
            int j4 = j3 + 2;
            int n3 = 0;
            while (n3 < bills.length) {
                bills[n3] = data[j4];
                n3++;
                j4++;
            }
            int n4 = clsToolBox.little_byte2short(data, j4);
            para.setBill_decimal(n4);
            int j5 = j4 + 2;
            para.setBill_contrycode(clsToolBox.little_byte2short(data, j5));
            int j6 = j5 + 2;
            int billscale = clsToolBox.little_byte2short(data, j6);
            int i = j6 + 2;
            for (int n5 = 0; n5 < bills.length; n5++) {
                coins[n5] = coins[n5] * coinscale;
                bills[n5] = bills[n5] * billscale;
            }
            para.setBills(bills);
            para.setCoins(coins);
        } else if (e == 47) {
        }
        return e;
    }
}
