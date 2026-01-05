package en.openvem.standardv2.module.waimaov3_smoke;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import com.google.android.exoplayer2.source.chunk.ChunkedTrackBlacklistUtil;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.LanguageModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.module.adapter.waimao.WaimaoHomeListViewAdapter;
import en.openvem.standardv2.module.dialog.AgeReminderDialog;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.module.waimaov3.NoBugGridLayoutManager;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeBoxAdapter;
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeLanguageAdapter;
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeRecyAdapter;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeAgeVerDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoBuyDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoRappelDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.SmokeWaimaoV3ShoppingDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog;
import en.openvem.standardv2.module.waimaov3_smoke.presenter.SmokeWaimao3HomePresenter;
import en.openvem.standardv2.ui.AgeUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv2.widget.ShoppingCartImageView;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import passport.tw.com.util.PassUtil;

/* loaded from: classes3.dex */
public class SmokeWaimaoV3Home extends LinearLayout implements View.OnClickListener, Screensaver.OnTimeOutListener {
    boolean CanClick_goods;
    private String TAG;
    SmokeRecyAdapter adapter;
    public SmokeAgeDialog ageDialog;
    public AgeReminderDialog ageReminderDialog;
    private SmokeAgeVerDialog ageVerDialog;
    private String allGoods;
    int allNum;
    List<CategroyDataModel> box;
    SmokeBoxAdapter boxAdapter;
    int box_pos;

    @BindView(R.id.waimaov3_cart_num)
    TextView cart_home_total_num;

    @BindView(R.id.waimaov3_cart)
    ImageView cart_img;

    @BindView(R.id.waimaov3_total_price)
    TextView cart_price;
    public boolean cart_status;
    SmokeBoxAdapter catyeAdapter;
    List<CategroyDataModel> catye_;
    int catye_pos;
    Context context;

    @BindView(R.id.device166_reconnaissance)
    TextView device166_reconnaissance;
    public SmokeDrPassAgeScanDialog drPassAgeScanDialog;
    int goods_size;
    boolean isBack;
    boolean isGoodsTouch;
    public boolean is_automatic_scrolling;
    public boolean is_product_scrolling_vertical;
    List<LanguageModel> language_show;
    private NoBugGridLayoutManager layoutManager;
    WaimaoHomeListViewAdapter listViewAdapter;

    @BindView(R.id.list_box)
    ListView list_box;

    @BindView(R.id.list_catye)
    ListView list_catye;

    @BindView(R.id.list_language)
    ListView list_language;

    @BindView(R.id.list_show)
    ConstraintLayout list_show;
    private Handler mHandler;
    private Screensaver mScreensaver;
    public boolean mScreensaverStatus;
    public SmokeOcrAgeDialog ocrAgeDialog;
    private int oldItem;
    public SmokeWaimaoRappelDialog rappelDialog;
    final Runnable runnable;
    Runnable scrollRunnable;
    private SmokeWaimaoV3ShoppingDialog smallShoppingDialog;
    final int speedScroll;
    int time;
    private Timer timer;
    SmokeWaimaoBuyDialog waimaoBuyDialog;
    public SmokeWaimao3HomePresenter waimaoHomePresenter;

    @BindView(R.id.waimao_home_catyename_all)
    TextView waimao_home_catyename_all;

    @BindView(R.id.waimaov3_check_out)
    TextView waimao_home_check_out;

    @BindView(R.id.waimao_home_small_viewpager)
    RecyclerView waimao_home_small_viewpager;

    @BindView(R.id.waimao_main_contact)
    TextView waimao_main_contact;

    @BindView(R.id.waimaov3_catye)
    ConstraintLayout waimaov3_catye;

    @BindView(R.id.waimaov3_check_out_content)
    ConstraintLayout waimaov3_check_out_content;

    @BindView(R.id.waimaov3_key_code)
    TextView waimaov3_key_code;

    @BindView(R.id.waimaov3_language)
    TextView waimaov3_language;
    public String yedPayId;

    public void showDialogAge(int pos, View view, boolean cart_status) {
        if (!PassUtil.getInstance().isAgePass()) {
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                return;
            } else {
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                    return;
                }
                return;
            }
        }
        if (this.ageDialog == null) {
            SmokeAgeDialog smokeAgeDialog = new SmokeAgeDialog(this.context);
            this.ageDialog = smokeAgeDialog;
            smokeAgeDialog.setCancelable(false);
        }
        this.ageDialog.setPos(pos, view, cart_status);
        this.ageDialog.initLanguageView();
        if (!this.ageDialog.isShowing()) {
            this.ageDialog.show();
        }
    }

    public void showDialogAgeReminder(int pos, View view, boolean cart_status) {
        if (!PassUtil.getInstance().isAgePass()) {
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                return;
            } else {
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                    return;
                }
                return;
            }
        }
        if (this.ageReminderDialog == null) {
            AgeReminderDialog ageReminderDialog = new AgeReminderDialog(this.context);
            this.ageReminderDialog = ageReminderDialog;
            ageReminderDialog.setCancelable(false);
        }
        this.ageReminderDialog.setPos(pos, view, cart_status);
        this.ageReminderDialog.initLanguageView();
        if (!this.ageReminderDialog.isShowing()) {
            this.ageReminderDialog.show();
        }
    }

    public void showDialogAgeVer(int pos, View view) {
        if (this.ageVerDialog == null) {
            SmokeAgeVerDialog smokeAgeVerDialog = new SmokeAgeVerDialog(this.context);
            this.ageVerDialog = smokeAgeVerDialog;
            smokeAgeVerDialog.setCancelable(false);
        }
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        this.ageVerDialog.setData(pos, view);
        this.ageVerDialog.initLanguageView();
        this.ageVerDialog.createUrl();
        if (!this.ageVerDialog.isShowing()) {
            this.ageVerDialog.show();
        }
    }

    public void showDialogAgeOcr(final int i, final View view) {
        if (!PassUtil.getInstance().isAgePass()) {
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.goToBuy(i, view);
                return;
            } else {
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoHome.goToBuy(i, view);
                    return;
                }
                return;
            }
        }
        if (this.ocrAgeDialog == null) {
            SmokeOcrAgeDialog smokeOcrAgeDialog = new SmokeOcrAgeDialog(this.context);
            this.ocrAgeDialog = smokeOcrAgeDialog;
            smokeOcrAgeDialog.setCancelable(false);
        }
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        this.ocrAgeDialog.initLanguageView();
        this.ocrAgeDialog.setPos_View(i, view);
        if (!this.ocrAgeDialog.isShowing()) {
            this.ocrAgeDialog.show();
        }
    }

    public void showDialogAgeDrPass(final int i, final View view) {
        if (!PassUtil.getInstance().isAgePass()) {
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.goToBuy(i, view);
                return;
            } else {
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoHome.goToBuy(i, view);
                    return;
                }
                return;
            }
        }
        if (this.drPassAgeScanDialog == null) {
            SmokeDrPassAgeScanDialog smokeDrPassAgeScanDialog = new SmokeDrPassAgeScanDialog(this.context);
            this.drPassAgeScanDialog = smokeDrPassAgeScanDialog;
            smokeDrPassAgeScanDialog.setCancelable(false);
        }
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        this.drPassAgeScanDialog.initLanguageView();
        this.drPassAgeScanDialog.setPos_View(i, view);
        if (!this.drPassAgeScanDialog.isShowing()) {
            this.drPassAgeScanDialog.show();
        }
    }

    public void showWaimaoRappelDialog(int pos, boolean isOldAge, View view, boolean cart_status) {
        dismissWaimaoRappelDialog();
        if (!PassUtil.getInstance().isAgePass()) {
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                return;
            } else {
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).waimaoHome.goToBuy(pos, view);
                    return;
                }
                return;
            }
        }
        SmokeWaimaoRappelDialog smokeWaimaoRappelDialog = new SmokeWaimaoRappelDialog(this.context);
        this.rappelDialog = smokeWaimaoRappelDialog;
        smokeWaimaoRappelDialog.setCancelable(false);
        this.rappelDialog.initLanguageView();
        if (!this.rappelDialog.isShowing()) {
            this.rappelDialog.show();
        }
        this.rappelDialog.setPos(pos, isOldAge, view, cart_status);
    }

    public void dismissWaimaoRappelDialog() {
        SmokeWaimaoRappelDialog smokeWaimaoRappelDialog = this.rappelDialog;
        if (smokeWaimaoRappelDialog != null) {
            smokeWaimaoRappelDialog.dismiss();
            this.rappelDialog = null;
        }
        SmokeAgeVerDialog smokeAgeVerDialog = this.ageVerDialog;
        if (smokeAgeVerDialog != null) {
            smokeAgeVerDialog.dismiss();
            this.ageVerDialog = null;
        }
        SmokeOcrAgeDialog smokeOcrAgeDialog = this.ocrAgeDialog;
        if (smokeOcrAgeDialog != null) {
            smokeOcrAgeDialog.dismiss();
            this.ocrAgeDialog = null;
        }
        SmokeDrPassAgeScanDialog smokeDrPassAgeScanDialog = this.drPassAgeScanDialog;
        if (smokeDrPassAgeScanDialog != null) {
            smokeDrPassAgeScanDialog.dismiss();
            this.drPassAgeScanDialog = null;
        }
    }

    public void removeData() {
        SmokeWaimaoV3ShoppingDialog smokeWaimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (smokeWaimaoV3ShoppingDialog != null) {
            smokeWaimaoV3ShoppingDialog.removeData();
        }
    }

    public void goToBuy(int i, View view) {
        if (!this.cart_status) {
            this.waimaoHomePresenter.showBuyDialog(i);
        } else {
            this.waimaoHomePresenter.addWaiMao(i, view);
        }
    }

    public void showShoppingDialog(List<GoodsDataModel> templatedata) {
        SmokeWaimaoV3ShoppingDialog smokeWaimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (smokeWaimaoV3ShoppingDialog != null) {
            smokeWaimaoV3ShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
        SmokeWaimaoV3ShoppingDialog smokeWaimaoV3ShoppingDialog2 = new SmokeWaimaoV3ShoppingDialog(this.context, templatedata);
        this.smallShoppingDialog = smokeWaimaoV3ShoppingDialog2;
        smokeWaimaoV3ShoppingDialog2.setCancelable(false);
        this.smallShoppingDialog.show();
    }

    public void dismissShoppingDialog() {
        SmokeWaimaoV3ShoppingDialog smokeWaimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (smokeWaimaoV3ShoppingDialog != null) {
            smokeWaimaoV3ShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
    }

    public SmokeWaimaoV3Home(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmokeWaimaoV3Home(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmokeWaimaoV3Home(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.allGoods = "";
        this.mScreensaverStatus = false;
        this.yedPayId = "";
        this.language_show = new ArrayList();
        this.allNum = 0;
        this.catye_ = new ArrayList();
        this.box = new ArrayList();
        this.box_pos = 0;
        this.catye_pos = 0;
        this.oldItem = 0;
        this.isBack = false;
        this.mHandler = new Handler();
        this.isGoodsTouch = false;
        this.timer = null;
        this.time = 0;
        this.scrollRunnable = new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (SmokeWaimaoV3Home.this.layoutManager != null && !SmokeWaimaoV3Home.this.isGoodsTouch && SmokeWaimaoV3Home.this.waimao_home_small_viewpager.getVisibility() == 0 && SmokeWaimaoV3Home.this.is_automatic_scrolling) {
                        int firstItem = SmokeWaimaoV3Home.this.layoutManager.findFirstVisibleItemPosition();
                        int lastCompleteItem = SmokeWaimaoV3Home.this.layoutManager.findLastCompletelyVisibleItemPosition();
                        SmokeWaimaoV3Home.this.layoutManager.findLastVisibleItemPosition();
                        int count = SmokeWaimaoV3Home.this.layoutManager.getItemCount();
                        int maxtime = SmokeWaimaoV3Home.this.is_product_scrolling_vertical ? 600 : 300;
                        if (firstItem == 0) {
                            if (lastCompleteItem == count - 1) {
                                if (maxtime < SmokeWaimaoV3Home.this.time) {
                                    SmokeWaimaoV3Home.this.isBack = true;
                                    SmokeWaimaoV3Home.this.time = 0;
                                }
                            } else if (maxtime < SmokeWaimaoV3Home.this.time) {
                                SmokeWaimaoV3Home.this.isBack = false;
                                SmokeWaimaoV3Home.this.time = 0;
                            }
                        } else if (maxtime < SmokeWaimaoV3Home.this.time) {
                            SmokeWaimaoV3Home.this.isBack = true;
                            SmokeWaimaoV3Home.this.time = 0;
                        }
                        if (!SmokeWaimaoV3Home.this.isBack) {
                            if (SmokeWaimaoV3Home.this.is_product_scrolling_vertical) {
                                SmokeWaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(0, 2);
                            } else {
                                SmokeWaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(2, 0);
                            }
                        } else if (SmokeWaimaoV3Home.this.is_product_scrolling_vertical) {
                            SmokeWaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(0, -2);
                        } else {
                            SmokeWaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(-2, 0);
                        }
                        if (firstItem != SmokeWaimaoV3Home.this.oldItem) {
                            SmokeWaimaoV3Home.this.oldItem = firstItem;
                            SmokeWaimaoV3Home.this.time = 0;
                        } else {
                            SmokeWaimaoV3Home.this.time++;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                SmokeWaimaoV3Home.this.mHandler.postDelayed(SmokeWaimaoV3Home.this.scrollRunnable, 16L);
            }
        };
        this.speedScroll = R2.color.primary_text_disabled_material_dark;
        this.runnable = new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.5
            int count = 0;
            boolean flag = true;

            @Override // java.lang.Runnable
            public void run() {
                if (SmokeWaimaoV3Home.this.adapter != null && this.count < SmokeWaimaoV3Home.this.adapter.getItemCount()) {
                    if (this.count == SmokeWaimaoV3Home.this.adapter.getItemCount() - 1) {
                        this.flag = false;
                    } else if (this.count == 0) {
                        this.flag = true;
                    }
                    if (this.flag) {
                        this.count++;
                    } else {
                        this.count--;
                    }
                    SmokeWaimaoV3Home.this.waimao_home_small_viewpager.smoothScrollToPosition(this.count);
                }
            }
        };
        this.CanClick_goods = true;
        this.goods_size = 0;
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.waimaov3_smoke_home, this);
        ButterKnife.bind(this);
        this.adapter = null;
        Screensaver screensaver = new Screensaver(180000);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        initOnClick();
        SmokeWaimao3HomePresenter smokeWaimao3HomePresenter = new SmokeWaimao3HomePresenter(this.context, this);
        this.waimaoHomePresenter = smokeWaimao3HomePresenter;
        smokeWaimao3HomePresenter.getSQLMachineNo(ConfigUtil.api_machine_no);
        this.allGoods = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
        String key_code = Language.getProperties_new("key_code_" + ConfigUtil.select_Language);
        this.waimaov3_key_code.setText(key_code);
        updateView();
        String contact = Language.getProperties_new("contact_" + ConfigUtil.select_Language);
        this.waimao_main_contact.setText(contact);
        initLanguage();
    }

    public void goBuy(int i, View view) {
        if (!this.cart_status) {
            DataSql dataSql = new DataSql(this.context);
            String close_age = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE, ConfigData.CONFIG_FALSE);
            String close_adult_ver = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER, ConfigData.CONFIG_FALSE);
            String close_age_reminder = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE_REMINDER, ConfigData.CONFIG_FALSE);
            dataSql.Close();
            boolean isOldAge = close_age.equals(ConfigData.CONFIG_TRUE);
            boolean isAgeReminder = close_age_reminder.equals(ConfigData.CONFIG_TRUE);
            long cur_time = System.currentTimeMillis();
            boolean adult_verOk = cur_time - AgeUtil.getInstance().avd_age_time < ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS;
            if (!adult_verOk && close_adult_ver.equals(ConfigData.CONFIG_TRUE)) {
                showWaimaoRappelDialog(i, isOldAge, view, this.cart_status);
                return;
            }
            boolean oldAgeOk = cur_time - AgeUtil.getInstance().age_time < ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS;
            if (!oldAgeOk && isOldAge) {
                showDialogAge(i, view, this.cart_status);
                return;
            }
            if (isAgeReminder) {
                showDialogAgeReminder(i, view, this.cart_status);
                return;
            } else if (!this.cart_status) {
                this.waimaoHomePresenter.showBuyDialog(i);
                return;
            } else {
                this.waimaoHomePresenter.addWaiMao(i, view);
                return;
            }
        }
        this.waimaoHomePresenter.addWaiMao(i, view);
    }

    public void Cart_VerifyAge(int i, View view) {
        DataSql dataSql = new DataSql(this.context);
        String close_age = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE, ConfigData.CONFIG_FALSE);
        String close_age_reminder = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE_REMINDER, ConfigData.CONFIG_FALSE);
        String close_adult_ver = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER, ConfigData.CONFIG_FALSE);
        dataSql.Close();
        boolean isOldAge = close_age.equals(ConfigData.CONFIG_TRUE);
        boolean isAgeReminder = close_age_reminder.equals(ConfigData.CONFIG_TRUE);
        System.currentTimeMillis();
        if (close_adult_ver.equals(ConfigData.CONFIG_TRUE)) {
            showWaimaoRappelDialog(i, isOldAge, view, this.cart_status);
            return;
        }
        if (isOldAge) {
            showDialogAge(i, view, this.cart_status);
        } else if (isAgeReminder) {
            showDialogAgeReminder(i, view, this.cart_status);
        } else {
            Cart_VerifyAge_callback();
        }
    }

    public void Cart_VerifyAge_callback() {
        dismissShoppingDialog();
        SmallShopingCallBack.gotoAccount();
    }

    public void updateView() {
        if (ConfigUtil.isRecreateHome) {
            this.adapter = null;
            GoodsDataUpdataCallBack.doCallBackMethod();
            Context context = this.context;
            if (context instanceof SmokeWaimaoV3Activity) {
                ((SmokeWaimaoV3Activity) context).addContentView(((SmokeWaimaoV3Activity) context).waimaoHome);
            }
            ConfigUtil.isRecreateHome = false;
            ConfigUtil.isRecreateHome2 = true;
            return;
        }
        DataSql installDataSql = new DataSql(this.context);
        ConfigUtil.select_Language = installDataSql.getConfigValue("language", "");
        ConfigUtil.select_Language = TextUtils.isEmpty(ConfigUtil.select_Language) ? "en" : ConfigUtil.select_Language;
        String showLanguage = installDataSql.getConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, "");
        String str_ShoppingCartMaxNum = installDataSql.getConfigValue(ConfigUtil.SQL_ShoppingCartMaxNum);
        if (TextUtils.isEmpty(str_ShoppingCartMaxNum)) {
            str_ShoppingCartMaxNum = "3";
        }
        ConfigUtil.select_ShoppingCartMaxNum = Integer.parseInt(str_ShoppingCartMaxNum);
        String automatic_scrolling = installDataSql.getConfigValue(ConfigUtil.IS_automatic_scrolling, ConfigData.CONFIG_TRUE);
        String product_scrolling_vertical = installDataSql.getConfigValue(ConfigUtil.IS_product_scrolling_vertical, ConfigData.CONFIG_FALSE);
        this.is_automatic_scrolling = automatic_scrolling.equals(ConfigData.CONFIG_TRUE);
        this.is_product_scrolling_vertical = product_scrolling_vertical.equals(ConfigData.CONFIG_TRUE);
        installDataSql.Close();
        update_product_interface();
        String contact = Language.getProperties_new("contact_" + ConfigUtil.select_Language);
        this.waimao_main_contact.setText(contact);
        if (!TextUtils.isEmpty(showLanguage)) {
            if (showLanguage.contains("en")) {
            }
            int i = showLanguage.contains(ConfigUtil.LANGUAGE_FONT) ? 0 : 8;
            int i2 = showLanguage.contains(ConfigUtil.LANGUAGE_ES) ? 0 : 8;
            int i3 = showLanguage.contains(ConfigUtil.LANGUAGE_JP) ? 0 : 8;
            int i4 = showLanguage.contains(ConfigUtil.LANGUAGE_FR) ? 0 : 8;
            int i5 = showLanguage.contains(ConfigUtil.LANGUAGE_DE) ? 0 : 8;
            int i6 = showLanguage.contains(ConfigUtil.LANGUAGE_RO) ? 0 : 8;
            int i7 = showLanguage.contains(ConfigUtil.LANGUAGE_HE) ? 0 : 8;
            int i8 = showLanguage.contains(ConfigUtil.LANGUAGE_CAM) ? 0 : 8;
            int i9 = showLanguage.contains(ConfigUtil.LANGUAGE_BP) ? 0 : 8;
            if (!showLanguage.contains(ConfigUtil.LANGUAGE_EL)) {
            }
            showLanguage.contains(ConfigUtil.LANGUAGE_PL);
            showLanguage.contains(ConfigUtil.LANGUAGE_HY);
        }
        Iterator<LanguageModel> it = this.language_show.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            LanguageModel m = it.next();
            if (ConfigUtil.select_Language.equals(m.getLa())) {
                this.waimaov3_language.setText(m.getLanguage());
                break;
            }
        }
        Context context2 = this.context;
        if (context2 instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context2).updateLanguageView(ConfigUtil.select_Language);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        notice();
        this.mScreensaverStatus = false;
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).waimaoPickUpGoods.smallPickGoodsPresrenCmpl.isScan = true;
        }
        resetTime();
        M810xSerialPortUtil.getInstance().pay_post_success();
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        this.cart_status = userSettings.getBoolean("cart_status", false);
        boolean catye_status = userSettings.getBoolean("catye_status", false);
        this.waimaov3_catye.setVisibility(catye_status ? 0 : 8);
        this.waimaoHomePresenter.clearAccountData();
        DataSql dataSql = new DataSql(this.context);
        String automatic_scrolling = dataSql.getConfigValue(ConfigUtil.IS_automatic_scrolling, ConfigData.CONFIG_TRUE);
        String product_scrolling_vertical = dataSql.getConfigValue(ConfigUtil.IS_product_scrolling_vertical, ConfigData.CONFIG_FALSE);
        dataSql.Close();
        this.is_automatic_scrolling = automatic_scrolling.equals(ConfigData.CONFIG_TRUE);
        this.is_product_scrolling_vertical = product_scrolling_vertical.equals(ConfigData.CONFIG_TRUE);
        update_product_interface();
        startTimer();
        if (this.cart_status && this.waimaov3_check_out_content.getVisibility() != 0) {
            this.waimaov3_check_out_content.setVisibility(0);
        } else if (!this.cart_status && 4 != this.waimaov3_check_out_content.getVisibility()) {
            this.waimaov3_check_out_content.setVisibility(4);
        }
        Log.e(this.TAG, "onAttachedToWindow,cart_status:" + this.cart_status);
    }

    public void startScroll() {
        stopScroll();
        this.mHandler.postDelayed(this.scrollRunnable, 2000L);
    }

    public void stopScroll() {
        this.mHandler.removeCallbacks(this.scrollRunnable);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mScreensaverStatus = true;
        stopScroll();
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    public void resetTime() {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver == null || this.mScreensaverStatus) {
            return;
        }
        screensaver.resetTime();
    }

    public void stopTime() {
        Screensaver screensaver = this.mScreensaver;
        if (screensaver != null) {
            screensaver.stop();
        }
    }

    private void languageShow(int pos) {
    }

    private void initOnClick() {
        this.waimaov3_key_code.setOnClickListener(this);
        this.waimao_main_contact.setOnClickListener(this);
        this.cart_img.setOnClickListener(this);
        this.waimao_home_check_out.setOnClickListener(this);
        this.waimaov3_language.setOnClickListener(this);
        this.device166_reconnaissance.setOnClickListener(this);
        this.waimao_home_catyename_all.setOnClickListener(this);
        this.list_box.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                SmokeWaimaoV3Home.this.box_pos = i;
                if (i < SmokeWaimaoV3Home.this.box.size()) {
                    SmokeWaimaoV3Home.this.waimaoHomePresenter.onClick_Category(SmokeWaimaoV3Home.this.allNum, i, SmokeWaimaoV3Home.this.catye_pos);
                    SmokeWaimaoV3Home.this.list_box.setVisibility(8);
                    SmokeWaimaoV3Home.this.list_show.setVisibility(8);
                    SmokeWaimaoV3Home.this.device166_reconnaissance.setText(SmokeWaimaoV3Home.this.box.get(i).getCategory_name());
                }
            }
        });
        this.list_catye.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                SmokeWaimaoV3Home.this.catye_pos = i;
                if (i < SmokeWaimaoV3Home.this.catye_.size()) {
                    SmokeWaimaoV3Home.this.waimaoHomePresenter.onClick_Category(SmokeWaimaoV3Home.this.allNum, SmokeWaimaoV3Home.this.box_pos, i);
                    SmokeWaimaoV3Home.this.list_catye.setVisibility(8);
                    SmokeWaimaoV3Home.this.list_show.setVisibility(8);
                    SmokeWaimaoV3Home.this.waimao_home_catyename_all.setText(SmokeWaimaoV3Home.this.catye_.get(i).getCategory_name());
                }
            }
        });
    }

    public void updateLanguageView() {
        String key_code = Language.getProperties_new("key_code_" + ConfigUtil.select_Language);
        this.allGoods = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
        String machine_ = Language.getProperties_new("machine_" + ConfigUtil.select_Language);
        String category_ = Language.getProperties_new("category_" + ConfigUtil.select_Language);
        setCatyename(this.allGoods);
        this.waimaov3_key_code.setText(key_code);
        this.waimaoHomePresenter.updateCateyAllGoods(this.allGoods);
        if (this.box.size() > 0 && this.boxAdapter != null) {
            this.box.get(0).setCategory_name(machine_);
            this.boxAdapter.notifyDataSetChanged();
        }
        if (this.box_pos == 0) {
            this.device166_reconnaissance.setText(machine_);
        }
        if (this.catye_.size() > 0 && this.catyeAdapter != null) {
            this.catye_.get(0).setCategory_name(category_);
            this.catyeAdapter.notifyDataSetChanged();
        }
        if (this.catye_pos == 0) {
            this.waimao_home_catyename_all.setText(category_);
        }
        String check_out = Language.getProperties_new("yoti_check_out_" + ConfigUtil.select_Language);
        this.waimao_home_check_out.setText(check_out);
        String contact = Language.getProperties_new("contact_" + ConfigUtil.select_Language);
        this.waimao_main_contact.setText(contact);
        listViewNotifyChanged();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.device166_reconnaissance /* 2131296473 */:
                if (this.list_box.getVisibility() != 0) {
                    this.list_box.setVisibility(0);
                }
                if (8 != this.list_catye.getVisibility()) {
                    this.list_catye.setVisibility(8);
                }
                if (8 != this.list_language.getVisibility()) {
                    this.list_language.setVisibility(8);
                }
                if (this.list_show.getVisibility() != 0) {
                    this.list_show.setVisibility(0);
                    break;
                }
                break;
            case R.id.list_show /* 2131297037 */:
                if (8 != this.list_box.getVisibility()) {
                    this.list_box.setVisibility(8);
                }
                if (8 != this.list_catye.getVisibility()) {
                    this.list_catye.setVisibility(8);
                }
                if (8 != this.list_language.getVisibility()) {
                    this.list_language.setVisibility(8);
                }
                if (8 != this.list_show.getVisibility()) {
                    this.list_show.setVisibility(8);
                    break;
                }
                break;
            case R.id.waimao_home_catyename_all /* 2131297684 */:
                if (this.list_catye.getVisibility() != 0) {
                    this.list_catye.setVisibility(0);
                }
                if (8 != this.list_language.getVisibility()) {
                    this.list_language.setVisibility(8);
                }
                if (8 != this.list_box.getVisibility()) {
                    this.list_box.setVisibility(8);
                }
                if (this.list_show.getVisibility() != 0) {
                    this.list_show.setVisibility(0);
                    break;
                }
                break;
            case R.id.waimao_main_contact /* 2131297714 */:
                Context context = this.context;
                if (context instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) context).showCustomerDialog();
                    break;
                }
                break;
            case R.id.waimaov3_cart /* 2131297802 */:
            case R.id.waimaov3_check_out /* 2131297806 */:
                this.waimaoHomePresenter.showCartDialog();
                break;
            case R.id.waimaov3_key_code /* 2131297808 */:
                Context context2 = this.context;
                if (context2 instanceof SmokeWaimaoV3Activity) {
                    ((SmokeWaimaoV3Activity) context2).addContentView(((SmokeWaimaoV3Activity) context2).waimaoPickUpGoods);
                    break;
                }
                break;
            case R.id.waimaov3_language /* 2131297809 */:
                if (this.list_show.getVisibility() != 0) {
                    this.list_show.setVisibility(0);
                }
                if (this.list_language.getVisibility() != 0) {
                    this.list_language.setVisibility(0);
                    break;
                }
                break;
        }
    }

    public void touchHideLanguage() {
        if (8 != this.list_language.getVisibility()) {
            this.list_language.setVisibility(8);
        }
    }

    private void addLanguage(String showLanguage, String language_name, String isHaveLanguage) {
        boolean isAdd = TextUtils.isEmpty(showLanguage) || showLanguage.contains(isHaveLanguage);
        if (isAdd) {
            LanguageModel model = new LanguageModel();
            model.setLanguage(language_name);
            model.setLa(isHaveLanguage);
            this.language_show.add(model);
        }
    }

    public void initLanguage() {
        DataSql dataSql = new DataSql(this.context);
        String showLanguage = dataSql.getConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, "");
        dataSql.Close();
        Log.d(this.TAG, "showLanguage:" + showLanguage);
        if (this.language_show.size() < 1) {
            addLanguage(showLanguage, "繁体", ConfigUtil.LANGUAGE_FONT);
            addLanguage(showLanguage, "日本語", ConfigUtil.LANGUAGE_JP);
            addLanguage(showLanguage, "Espanol", ConfigUtil.LANGUAGE_ES);
            addLanguage(showLanguage, "French", ConfigUtil.LANGUAGE_FR);
            addLanguage(showLanguage, "English", "en");
            addLanguage(showLanguage, "Deutsch", ConfigUtil.LANGUAGE_DE);
            addLanguage(showLanguage, "Româna", ConfigUtil.LANGUAGE_RO);
            addLanguage(showLanguage, "שפה עברית", ConfigUtil.LANGUAGE_HE);
            addLanguage(showLanguage, "ภาษาไทย", ConfigUtil.LANGUAGE_TH);
            addLanguage(showLanguage, "Čeština", ConfigUtil.LANGUAGE_CSY);
            addLanguage(showLanguage, "한국어", ConfigUtil.LANGUAGE_KOR);
            addLanguage(showLanguage, "Русский язык", ConfigUtil.LANGUAGE_RUS);
            addLanguage(showLanguage, "ភាសាខ្មែរ", ConfigUtil.LANGUAGE_CAM);
            addLanguage(showLanguage, "Pt-BR", ConfigUtil.LANGUAGE_BP);
            addLanguage(showLanguage, "Ελληνικά", ConfigUtil.LANGUAGE_EL);
            addLanguage(showLanguage, "język polsk", ConfigUtil.LANGUAGE_PL);
            addLanguage(showLanguage, "Հայերեն", ConfigUtil.LANGUAGE_HY);
        }
        ViewGroup.LayoutParams layoutParams = this.list_language.getLayoutParams();
        double screenHeight = DataUtil.getScreenHeight(this.context);
        Double.isNaN(screenHeight);
        double size = this.language_show.size();
        Double.isNaN(size);
        layoutParams.height = (int) (screenHeight * 0.03375d * size);
        if (getResources().getConfiguration().orientation == 2) {
            double screenHeight2 = DataUtil.getScreenHeight(this.context);
            Double.isNaN(screenHeight2);
            double size2 = this.language_show.size();
            Double.isNaN(size2);
            layoutParams.height = (int) (screenHeight2 * 0.05d * size2);
        }
        this.list_language.setLayoutParams(layoutParams);
        SmokeLanguageAdapter adapter = new SmokeLanguageAdapter(this.context, this.language_show);
        this.list_language.setAdapter((ListAdapter) adapter);
        this.list_language.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                try {
                    String language = SmokeWaimaoV3Home.this.language_show.get(i).getLa();
                    if (SmokeWaimaoV3Home.this.context instanceof SmokeWaimaoV3Activity) {
                        ((SmokeWaimaoV3Activity) SmokeWaimaoV3Home.this.context).updateLanguageView(language);
                    }
                    SmokeWaimaoV3Home.this.waimaov3_language.setText(SmokeWaimaoV3Home.this.language_show.get(i).getLanguage());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                SmokeWaimaoV3Home.this.list_language.setVisibility(8);
                SmokeWaimaoV3Home.this.list_show.setVisibility(8);
            }
        });
        this.list_show.setOnClickListener(this);
    }

    public void setCatyename(String text) {
    }

    public void updateCallBack(boolean status) {
        this.waimaoHomePresenter.updateCallBack(status);
    }

    public void openShoppingCallBack(boolean status) {
        this.waimaoHomePresenter.openShoppingCallBack(status);
    }

    public void notice() {
        this.waimaoHomePresenter.notice();
        setCatyename(this.allGoods);
    }

    public void mqttPush(String topic, String msg) {
        try {
            this.waimaoHomePresenter.mqttUpdate(topic, msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clearData() {
        this.waimaoHomePresenter.clearData();
    }

    public void hideGv() {
        this.waimao_home_small_viewpager.setVisibility(4);
    }

    public synchronized void initListData(final List<CategroyDataModel> data) {
        WaimaoHomeListViewAdapter waimaoHomeListViewAdapter = this.listViewAdapter;
        if (waimaoHomeListViewAdapter == null) {
            this.listViewAdapter = new WaimaoHomeListViewAdapter(this.context, data);
        } else {
            waimaoHomeListViewAdapter.notifyDataSetChanged();
        }
        this.catye_.clear();
        this.box.clear();
        for (CategroyDataModel d : data) {
            if (d.getId() == 0 || d.getId() == -1) {
                this.box.add(d);
            } else {
                this.catye_.add(d);
            }
        }
        int size = this.box.size();
        this.allNum = size;
        this.box_pos = 0;
        this.catye_pos = 0;
        if (1 != size && size > 0) {
            SmokeBoxAdapter smokeBoxAdapter = this.boxAdapter;
            if (smokeBoxAdapter == null) {
                SmokeBoxAdapter smokeBoxAdapter2 = new SmokeBoxAdapter(this.context, this.box);
                this.boxAdapter = smokeBoxAdapter2;
                this.list_box.setAdapter((ListAdapter) smokeBoxAdapter2);
                ViewGroup.LayoutParams layoutParams = this.list_box.getLayoutParams();
                double screenHeight = DataUtil.getScreenHeight(this.context);
                Double.isNaN(screenHeight);
                double d2 = screenHeight * 0.04d;
                double size2 = this.box.size();
                Double.isNaN(size2);
                layoutParams.height = (int) (d2 * size2);
                this.list_box.setLayoutParams(layoutParams);
            } else {
                smokeBoxAdapter.notifyDataSetChanged();
            }
            this.device166_reconnaissance.setText(this.box.get(this.box_pos).getCategory_name());
        }
        if (1 != this.catye_.size() && this.catye_.size() > 0) {
            SmokeBoxAdapter smokeBoxAdapter3 = this.catyeAdapter;
            if (smokeBoxAdapter3 == null) {
                SmokeBoxAdapter smokeBoxAdapter4 = new SmokeBoxAdapter(this.context, this.catye_);
                this.catyeAdapter = smokeBoxAdapter4;
                this.list_catye.setAdapter((ListAdapter) smokeBoxAdapter4);
            } else {
                smokeBoxAdapter3.notifyDataSetChanged();
            }
        }
        startScroll();
    }

    public void listViewNotifyChanged() {
        WaimaoHomeListViewAdapter waimaoHomeListViewAdapter = this.listViewAdapter;
        if (waimaoHomeListViewAdapter != null) {
            waimaoHomeListViewAdapter.notifyDataSetChanged();
        }
    }

    public void notifyChanged() {
        SmokeRecyAdapter smokeRecyAdapter = this.adapter;
        if (smokeRecyAdapter != null) {
            smokeRecyAdapter.notifyDataSetChanged();
        }
    }

    public void showGv() {
        this.waimao_home_small_viewpager.setVisibility(0);
    }

    public void startTimer() {
        this.isGoodsTouch = true;
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = new Timer();
        this.timer = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.6
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeWaimaoV3Home.this.isGoodsTouch = false;
            }
        }, DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
    }

    public void update_product_interface() {
        if (this.context instanceof SmokeWaimaoV3Activity) {
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                ((SmokeWaimaoV3Activity) this.context).include_home_small_video.setVisibility(8);
            } else {
                ((SmokeWaimaoV3Activity) this.context).include_home_small_video.setVisibility(0);
            }
            if (getResources().getConfiguration().orientation == 2) {
                ((SmokeWaimaoV3Activity) this.context).include_home_small_video.setVisibility(8);
            }
        }
        if (this.is_product_scrolling_vertical) {
            int spanCount = 2;
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_3)) {
                spanCount = 3;
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_4_5) || ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                spanCount = 5;
            }
            if (getResources().getConfiguration().orientation == 2 && ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_5)) {
                spanCount = 5;
            }
            NoBugGridLayoutManager noBugGridLayoutManager = new NoBugGridLayoutManager(this.context, spanCount);
            this.layoutManager = noBugGridLayoutManager;
            noBugGridLayoutManager.setOrientation(1);
        } else {
            int spanCount2 = 2;
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_3)) {
                spanCount2 = 2;
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_4_5)) {
                spanCount2 = 4;
            } else if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                spanCount2 = 5;
            }
            if (getResources().getConfiguration().orientation == 2 && ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_2_5)) {
                spanCount2 = 2;
            }
            NoBugGridLayoutManager noBugGridLayoutManager2 = new NoBugGridLayoutManager(this.context, spanCount2);
            this.layoutManager = noBugGridLayoutManager2;
            noBugGridLayoutManager2.setOrientation(0);
        }
        this.layoutManager.setReverseLayout(false);
        this.waimao_home_small_viewpager.setLayoutManager(this.layoutManager);
        if (ConfigUtil.isRecreateHome2) {
            GoodsDataUpdataCallBack.doCallBackMethod();
            ConfigUtil.isRecreateHome2 = false;
        }
    }

    public void initData(List<GoodsDataModel> data) {
        this.goods_size = data.size();
        if (this.adapter == null) {
            this.adapter = new SmokeRecyAdapter(this.context, data);
            update_product_interface();
            this.waimao_home_small_viewpager.setLayoutManager(this.layoutManager);
            this.waimao_home_small_viewpager.setAdapter(this.adapter);
            this.waimao_home_small_viewpager.addOnScrollListener(new RecyclerView.OnScrollListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.7
                @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
                public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);
                }

                @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                }
            });
            this.adapter.setOnItemClickListener(new SmokeRecyAdapter.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.8
                @Override // en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeRecyAdapter.OnItemClickListener
                public void onItemClick(View view, int tag) {
                    Log.i("test", "onItemClick tagi:" + tag);
                    if (!SmokeWaimaoV3Home.this.CanClick_goods) {
                        Log.i("test", "onItemClick CanClick_goods == false return");
                        return;
                    }
                    SmokeWaimaoV3Home.this.CanClick_goods = false;
                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Home.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SmokeWaimaoV3Home.this.CanClick_goods = true;
                        }
                    }, 500L);
                    try {
                        M810xSerialPortUtil.getInstance().isHgOrc = "";
                        if (!SmokeWaimaoV3Home.this.waimaoHomePresenter.isGoodsBuy(tag)) {
                            String goods_err_ = Language.getProperties_new("goods_err_" + ConfigUtil.select_Language);
                            ToastUtil.showToast(SmokeWaimaoV3Home.this.context, goods_err_);
                            return;
                        }
                        DataSql dataSql = new DataSql(SmokeWaimaoV3Home.this.context);
                        String yoti_age = dataSql.getConfigValue(ConfigUtil.CLOSE_YOTI_AGE, ConfigData.CONFIG_FALSE);
                        String ocr_age = dataSql.getConfigValue(ConfigUtil.CLOSE_OCR_AGE, ConfigData.CONFIG_FALSE);
                        String drpass_age = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE, ConfigData.CONFIG_FALSE);
                        dataSql.Close();
                        long time = System.currentTimeMillis();
                        boolean ok = time - AgeUtil.getInstance().yoti_age_time < ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS;
                        if (!ok && yoti_age.equals(ConfigData.CONFIG_TRUE)) {
                            SmokeWaimaoV3Home.this.waimaoHomePresenter.getYotiStatus(tag, view);
                            return;
                        }
                        if (ocr_age.equals(ConfigData.CONFIG_TRUE)) {
                            SmokeWaimaoV3Home.this.showDialogAgeOcr(tag, view);
                        } else if (drpass_age.equals(ConfigData.CONFIG_TRUE)) {
                            SmokeWaimaoV3Home.this.showDialogAgeDrPass(tag, view);
                        } else {
                            SmokeWaimaoV3Home.this.goBuy(tag, view);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        ToastUtil.showToast(SmokeWaimaoV3Home.this.context, e.getMessage());
                    }
                }
            });
        }
        notifyChanged();
        showGv();
    }

    public void onClick_Category_Select(TextView lineView, TextView textView) {
    }

    public void showOrderCancelView(List<GoodsDataModel> data, int num, String price, int is_cart) throws NumberFormatException, IOException {
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).addContentView(((SmokeWaimaoV3Activity) context).waimaoSettlement);
            ((SmokeWaimaoV3Activity) this.context).waimaoSettlement.initData(data, 1);
        }
    }

    public void goToAccount() {
    }

    public void hideCart() {
    }

    public void showCart() {
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        userSettings.getBoolean("cart_status", false);
    }

    public void setNumAndPrice(int num, String price) {
        this.cart_home_total_num.setText(num + "");
        this.cart_price.setText(ConfigUtil.currency + price);
    }

    public void addAction(View view, Uri url) {
        ShoppingCartImageView shoppingCartAnimationView = new ShoppingCartImageView(this.context, url, this.cart_img);
        int[] position = new int[2];
        view.getLocationInWindow(position);
        shoppingCartAnimationView.setStartPosition(new Point(position[0], position[1]));
        ViewGroup rootView = (ViewGroup) ((SmokeWaimaoV3Activity) this.context).getWindow().getDecorView();
        rootView.addView(shoppingCartAnimationView);
        int[] endPosition = new int[2];
        this.cart_home_total_num.getLocationInWindow(endPosition);
        shoppingCartAnimationView.setEndPosition(new Point(endPosition[0], endPosition[1]));
        shoppingCartAnimationView.startBeizerAnimation();
    }

    public void showWaimaoBuyDialog(int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        if (this.waimaoBuyDialog == null) {
            this.waimaoBuyDialog = new SmokeWaimaoBuyDialog(this.context);
        }
        this.waimaoBuyDialog.setData(pos, goods_data, account_data);
        this.waimaoBuyDialog.initData();
        this.waimaoBuyDialog.initLanguageView();
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.-$$Lambda$SmokeWaimaoV3Home$Ee_MsprMWOkMEbWDp8uiIKDnsmU
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showWaimaoBuyDialog$0$SmokeWaimaoV3Home();
            }
        });
    }

    public /* synthetic */ void lambda$showWaimaoBuyDialog$0$SmokeWaimaoV3Home() {
        if (!this.waimaoBuyDialog.isShowing()) {
            this.waimaoBuyDialog.show();
        }
    }

    @Override // en.openvem.standardv2.module.screensaver.Screensaver.OnTimeOutListener
    public void onTimeOut(Screensaver screensaver) {
        Log.e(this.TAG, "时间到了");
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        boolean standby_status = userSettings.getBoolean("standby_status", true);
        if (!standby_status) {
            Log.e(this.TAG, "onTimeOut  standby_status == false  不显示待机画面");
            return;
        }
        Intent intent = new Intent(this.context, (Class<?>) SmokeStandbyActivity.class);
        this.context.startActivity(intent);
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).addContentView(((SmokeWaimaoV3Activity) context).waimaoHome);
        }
    }

    public void setWaimaoHomeLogo(String url) {
        if (TextUtils.isEmpty(url)) {
            return;
        }
        Context context = this.context;
        if (context instanceof SmokeWaimaoV3Activity) {
            ((SmokeWaimaoV3Activity) context).setLog(Uri.parse(url));
        }
    }
}
