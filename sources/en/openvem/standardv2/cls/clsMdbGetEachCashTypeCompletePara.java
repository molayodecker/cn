package en.openvem.standardv2.cls;

/* loaded from: classes3.dex */
public class clsMdbGetEachCashTypeCompletePara extends clsPara {
    private int bill_contrycode;
    private int bill_decimal;
    private int[] bills;
    private int coin_contrycode;
    private int coin_decimal;
    private int[] coins;

    public int[] getCoins() {
        return this.coins;
    }

    public void setCoins(int[] coins) {
        this.coins = coins;
    }

    public int[] getBills() {
        return this.bills;
    }

    public void setBills(int[] bills) {
        this.bills = bills;
    }

    public int getBill_decimal() {
        return this.bill_decimal;
    }

    public void setBill_decimal(int bill_decimal) {
        this.bill_decimal = bill_decimal;
    }

    public int getCoin_decimal() {
        return this.coin_decimal;
    }

    public void setCoin_decimal(int coin_decimal) {
        this.coin_decimal = coin_decimal;
    }

    public int getBill_contrycode() {
        return this.bill_contrycode;
    }

    public void setBill_contrycode(int bill_contrycode) {
        this.bill_contrycode = bill_contrycode;
    }

    public int getCoin_contrycode() {
        return this.coin_contrycode;
    }

    public void setCoin_contrycode(int coin_contrycode) {
        this.coin_contrycode = coin_contrycode;
    }
}
