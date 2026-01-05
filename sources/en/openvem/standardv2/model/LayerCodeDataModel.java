package en.openvem.standardv2.model;

import java.util.List;

/* loaded from: classes3.dex */
public class LayerCodeDataModel {
    private List<GoodsCodeDataModel> goodsDataModels;
    private int layer;

    public void setGoodsDataModels(List<GoodsCodeDataModel> goodsDataModels) {
        this.goodsDataModels = goodsDataModels;
    }

    public List<GoodsCodeDataModel> getGoodsDataModels() {
        return this.goodsDataModels;
    }

    public void setLayer(int layer) {
        this.layer = layer;
    }

    public int getLayer() {
        return this.layer;
    }
}
