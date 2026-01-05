package en.openvem.standardv2.ui;

import android.content.ContentValues;
import android.view.View;
import android.widget.AdapterView;
import en.openvem.standardv2.model.DriverTypeModel;
import en.openvem.standardv2.model.FloorTypeModel;
import java.util.List;

/* loaded from: classes3.dex */
public interface ProductionWizardStepOneView {
    void dismissDialogLoading();

    void initFloorData(List<FloorTypeModel> data);

    void initGridViewData(List<DriverTypeModel> data);

    void intoStopTwoActivity();

    void onItemClick(int position, AdapterView<?> parent, View view, int lastPosition);

    int saveSql(ContentValues values);

    void setError(String msg);

    void setFloorHeight(List<FloorTypeModel> data);

    void setHeight(List<DriverTypeModel> data);

    void showDialogLoading(String text);

    void showTemplate(List<DriverTypeModel> data);
}
