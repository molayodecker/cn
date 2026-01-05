package en.openvem.standardv2.model;

/* loaded from: classes3.dex */
public class OrderDataModel implements Comparable<OrderDataModel> {
    private int number;
    private String price = "";
    private String name = "";

    public void setNumber(int number) {
        this.number = number;
    }

    public int getNumber() {
        return this.number;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getPrice() {
        return this.price;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    @Override // java.lang.Comparable
    public int compareTo(OrderDataModel o) {
        return o.getNumber() - this.number;
    }
}
