package android_serialport_api.m801x;

/* loaded from: classes2.dex */
public class ComModel {
    private String cmd;
    private String cmdType;
    private boolean isDelete = false;
    private int time = -1;
    private boolean isSend = false;

    public boolean isSend() {
        return this.isSend;
    }

    public void setSend(boolean send) {
        this.isSend = send;
    }

    public int getTime() {
        return this.time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public String getCmdType() {
        return this.cmdType;
    }

    public void setCmdType(String cmdType) {
        this.cmdType = cmdType;
    }

    public String getCmd() {
        return this.cmd;
    }

    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    public boolean isDelete() {
        return this.isDelete;
    }

    public void setDelete(boolean delete) {
        this.isDelete = delete;
    }
}
