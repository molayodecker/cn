package en.openvem.standardv2.model;

import java.util.List;

/* loaded from: classes3.dex */
public class LayerDataModel {
    private int boxId;
    private List<GoodsDataModel> goodsDataModels;
    private int layer;

    public int getBoxId() {
        return this.boxId;
    }

    public void setBoxId(int boxId) {
        this.boxId = boxId;
    }

    public void setGoodsDataModels(List<GoodsDataModel> goodsDataModels) {
        this.goodsDataModels = goodsDataModels;
    }

    public List<GoodsDataModel> getGoodsDataModels() {
        return this.goodsDataModels;
    }

    public void setLayer(int layer) {
        this.layer = layer;
    }

    public int getLayer() {
        return this.layer;
    }
}
