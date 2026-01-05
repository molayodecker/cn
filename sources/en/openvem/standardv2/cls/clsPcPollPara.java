package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsPcPollPara extends clsPara {
    private int baoliu;
    private int bill_state;
    private int coin_state;
    private int current_coin_at_tube;
    private int current_credit;
    private int escrowmony;
    private int event;
    private boolean payoutrequest;
    private int temp;

    public int getBill_state() {
        return this.bill_state;
    }

    public void setBill_state(int bill_state) {
        this.bill_state = bill_state;
    }

    public int getCoin_state() {
        return this.coin_state;
    }

    public void setCoin_state(int coin_state) {
        this.coin_state = coin_state;
    }

    public int getCurrent_coin_at_tube() {
        return this.current_coin_at_tube;
    }

    public void setCurrent_coin_at_tube(int current_coin_at_tube) {
        this.current_coin_at_tube = current_coin_at_tube;
    }

    public int getTemp() {
        return this.temp;
    }

    public void setTemp(int temp) {
        this.temp = temp;
    }

    public int getEvent() {
        return this.event;
    }

    public void setEvent(int event) {
        this.event = event;
    }

    public int getBaoliu() {
        return this.baoliu;
    }

    public void setBaoliu(int baoliu) {
        this.baoliu = baoliu;
    }

    public int getCurrent_credit() {
        return this.current_credit;
    }

    public void setCurrent_credit(int current_credit) {
        this.current_credit = current_credit;
    }

    public int getEscrowmony() {
        return this.escrowmony;
    }

    public void setEscrowmony(int escrowmony) {
        this.escrowmony = escrowmony;
    }

    public boolean isPayoutrequest() {
        return this.payoutrequest;
    }

    public void setPayoutrequest(boolean payoutrequest) {
        this.payoutrequest = payoutrequest;
    }
}
