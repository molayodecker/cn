package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsPcPollPayOutPara extends clsPara {
    private int restval;
    private boolean running;

    public clsPcPollPayOutPara(boolean running, int restval) {
        this.running = running;
        this.restval = restval;
    }

    public clsPcPollPayOutPara() {
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public int getRestval() {
        return this.restval;
    }

    public void setRestval(int restval) {
        this.restval = restval;
    }
}
