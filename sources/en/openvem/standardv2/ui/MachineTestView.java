package en.openvem.standardv2.ui;

import en.openvem.standardv2.model.LayerCodeDataModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface MachineTestView {
    void notifyDataSetChanged();

    void setMachineCodeData(List<LayerCodeDataModel> data);

    void setMachineTestTime(String msg);
}
