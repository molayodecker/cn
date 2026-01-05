package en.openvem.standardv2.ui;

import android.view.View;
import com.shuyu.gsyvideoplayer.model.GSYVideoModel;
import java.io.File;
import java.util.List;

/* loaded from: classes.dex */
public interface HomeSmallView {
    void addContentView(View view);

    void dismissFlipper();

    void dissLoading();

    void hideButtomView();

    void hideOrderCancelView();

    void hidePlayer();

    void initBanner(List<?> images);

    void navigation_dashboard_onClick();

    void navigation_home_onClick();

    void navigation_notifications_onClick();

    void setCancelDoing();

    void setOrderCancel(boolean status);

    void showFlipper();

    void showLoading(String msg);

    void startDetailPlayer(List<GSYVideoModel> myvideoList, File appDir);
}
