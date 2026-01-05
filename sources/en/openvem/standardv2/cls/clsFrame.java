package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsFrame {
    private byte addr;
    private byte cmd;
    private byte[] data;
    private int fid;
    private short len;
    private int ttl;
    private int waitTime = 100;

    public byte[] getData() {
        return this.data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public short getLen() {
        return this.len;
    }

    public void setLen(short len) {
        this.len = len;
    }

    public int getTtl() {
        return this.ttl;
    }

    public void setTtl(int ttl) {
        this.ttl = ttl;
    }

    public byte getCmd() {
        return this.cmd;
    }

    public void setCmd(byte cmd) {
        this.cmd = cmd;
    }

    public void subTtl() {
        this.ttl--;
    }

    public int getWaitTime() {
        return this.waitTime;
    }

    public void setWaitTime(int waitTime) {
        this.waitTime = waitTime;
    }

    public byte getAddr() {
        return this.addr;
    }

    public void setAddr(byte addr) {
        this.addr = addr;
    }

    public int getFid() {
        return this.fid;
    }

    public void setFid(int fid) {
        this.fid = fid;
    }
}
