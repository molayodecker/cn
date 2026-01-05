package en.openvem.standardv2.module.waimaov3;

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
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.YanLongMDBUtil;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.ButterKnife;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.model.LanguageModel;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.CallBack.SmallShopingCallBack;
import en.openvem.standardv2.module.adapter.waimao.WaimaoHomeListViewAdapter;
import en.openvem.standardv2.module.dialog.AgeDialog;
import en.openvem.standardv2.module.dialog.AgeReminderDialog;
import en.openvem.standardv2.module.dialog.AgeVerDialog;
import en.openvem.standardv2.module.dialog.WaimaoBuyDialog;
import en.openvem.standardv2.module.dialog.WaimaoRappelDialog;
import en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.module.waimaov3.adapter.BoxAdapter;
import en.openvem.standardv2.module.waimaov3.adapter.LanguageAdapter;
import en.openvem.standardv2.module.waimaov3.adapter.RecyAdapter;
import en.openvem.standardv2.module.waimaov3.dialog.WaimaoV3ShoppingDialog;
import en.openvem.standardv2.module.waimaov3.presenter.Waimao3HomePresenter;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.age_ocr.SmokeOcrAgeDialog;
import en.openvem.standardv2.module.waimaov3_smoke.dialog.drpass.SmokeDrPassAgeScanDialog;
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
public class WaimaoV3Home extends LinearLayout implements View.OnClickListener, Screensaver.OnTimeOutListener {
    boolean CanClick_goods;
    private String TAG;
    RecyAdapter adapter;
    public AgeDialog ageDialog;
    public AgeReminderDialog ageReminderDialog;
    private AgeVerDialog ageVerDialog;
    private String allGoods;
    int allNum;
    List<CategroyDataModel> box;
    BoxAdapter boxAdapter;
    int box_pos;

    @BindView(R.id.waimaov3_cart_num)
    TextView cart_home_total_num;

    @BindView(R.id.waimaov3_cart)
    ImageView cart_img;

    @BindView(R.id.waimaov3_total_price)
    TextView cart_price;
    public boolean cart_status;
    BoxAdapter catyeAdapter;
    List<CategroyDataModel> catye_;
    int catye_pos;
    Context context;

    @BindView(R.id.device166_reconnaissance)
    TextView device166_reconnaissance;
    private boolean dialogShowing;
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
    private EditText monitoredEditText;
    public EditText numberKeypad;
    public SmokeOcrAgeDialog ocrAgeDialog;
    private int oldItem;
    public WaimaoRappelDialog rappelDialog;
    Runnable scrollRunnable;
    private WaimaoV3ShoppingDialog smallShoppingDialog;
    int time;
    private Timer timer;
    WaimaoBuyDialog waimaoBuyDialog;
    public Waimao3HomePresenter waimaoHomePresenter;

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
            AgeDialog ageDialog = new AgeDialog(this.context);
            this.ageDialog = ageDialog;
            ageDialog.setCancelable(false);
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
            AgeVerDialog ageVerDialog = new AgeVerDialog(this.context);
            this.ageVerDialog = ageVerDialog;
            ageVerDialog.setCancelable(false);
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

    public void showDialogAgeOcr(int pos, View view) {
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
        this.ocrAgeDialog.setPos_View(pos, view);
        if (!this.ocrAgeDialog.isShowing()) {
            this.ocrAgeDialog.show();
        }
    }

    public void showDialogAgeDrPass(int pos, View view) {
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
        this.drPassAgeScanDialog.setPos_View(pos, view);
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
        WaimaoRappelDialog waimaoRappelDialog = new WaimaoRappelDialog(this.context);
        this.rappelDialog = waimaoRappelDialog;
        waimaoRappelDialog.setCancelable(false);
        this.rappelDialog.initLanguageView();
        if (!this.rappelDialog.isShowing()) {
            this.rappelDialog.show();
        }
        this.rappelDialog.setPos(pos, isOldAge, view, cart_status);
    }

    public void dismissWaimaoRappelDialog() {
        WaimaoRappelDialog waimaoRappelDialog = this.rappelDialog;
        if (waimaoRappelDialog != null) {
            waimaoRappelDialog.dismiss();
            this.rappelDialog = null;
        }
        AgeVerDialog ageVerDialog = this.ageVerDialog;
        if (ageVerDialog != null) {
            ageVerDialog.dismiss();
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
        WaimaoV3ShoppingDialog waimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (waimaoV3ShoppingDialog != null) {
            waimaoV3ShoppingDialog.removeData();
        }
    }

    public void showShoppingDialog(List<GoodsDataModel> templatedata) {
        WaimaoV3ShoppingDialog waimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (waimaoV3ShoppingDialog != null) {
            waimaoV3ShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
        WaimaoV3ShoppingDialog waimaoV3ShoppingDialog2 = new WaimaoV3ShoppingDialog(this.context, templatedata);
        this.smallShoppingDialog = waimaoV3ShoppingDialog2;
        waimaoV3ShoppingDialog2.setCancelable(false);
        this.smallShoppingDialog.show();
    }

    public void dismissShoppingDialog() {
        WaimaoV3ShoppingDialog waimaoV3ShoppingDialog = this.smallShoppingDialog;
        if (waimaoV3ShoppingDialog != null) {
            waimaoV3ShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
    }

    public WaimaoV3Home(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public WaimaoV3Home(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WaimaoV3Home(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.allGoods = "";
        this.yedPayId = "";
        this.mScreensaverStatus = false;
        this.dialogShowing = false;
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
        this.scrollRunnable = new Runnable() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (WaimaoV3Home.this.layoutManager != null && !WaimaoV3Home.this.isGoodsTouch && WaimaoV3Home.this.waimao_home_small_viewpager.getVisibility() == 0 && WaimaoV3Home.this.is_automatic_scrolling) {
                        int firstItem = WaimaoV3Home.this.layoutManager.findFirstVisibleItemPosition();
                        int lastCompleteItem = WaimaoV3Home.this.layoutManager.findLastCompletelyVisibleItemPosition();
                        WaimaoV3Home.this.layoutManager.findLastVisibleItemPosition();
                        int count = WaimaoV3Home.this.layoutManager.getItemCount();
                        int maxtime = WaimaoV3Home.this.is_product_scrolling_vertical ? 600 : 300;
                        if (firstItem == 0) {
                            if (lastCompleteItem == count - 1) {
                                if (maxtime < WaimaoV3Home.this.time) {
                                    WaimaoV3Home.this.isBack = true;
                                    WaimaoV3Home.this.time = 0;
                                }
                            } else if (maxtime < WaimaoV3Home.this.time) {
                                WaimaoV3Home.this.isBack = false;
                                WaimaoV3Home.this.time = 0;
                            }
                        } else if (maxtime < WaimaoV3Home.this.time) {
                            WaimaoV3Home.this.isBack = true;
                            WaimaoV3Home.this.time = 0;
                        }
                        if (!WaimaoV3Home.this.isBack) {
                            if (WaimaoV3Home.this.is_product_scrolling_vertical) {
                                WaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(0, 2);
                            } else {
                                WaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(2, 0);
                            }
                        } else if (WaimaoV3Home.this.is_product_scrolling_vertical) {
                            WaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(0, -2);
                        } else {
                            WaimaoV3Home.this.waimao_home_small_viewpager.scrollBy(-2, 0);
                        }
                        if (firstItem != WaimaoV3Home.this.oldItem) {
                            WaimaoV3Home.this.oldItem = firstItem;
                            WaimaoV3Home.this.time = 0;
                        } else {
                            WaimaoV3Home.this.time++;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                WaimaoV3Home.this.mHandler.postDelayed(WaimaoV3Home.this.scrollRunnable, 16L);
            }
        };
        this.CanClick_goods = true;
        this.goods_size = 0;
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.waimaov3_home, this);
        ButterKnife.bind(this);
        this.adapter = null;
        Screensaver screensaver = new Screensaver(180000);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        initOnClick();
        Waimao3HomePresenter waimao3HomePresenter = new Waimao3HomePresenter(this.context, this);
        this.waimaoHomePresenter = waimao3HomePresenter;
        waimao3HomePresenter.getSQLMachineNo(ConfigUtil.api_machine_no);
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
            String close_age_reminder = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE_REMINDER, ConfigData.CONFIG_FALSE);
            String close_adult_ver = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER, ConfigData.CONFIG_FALSE);
            dataSql.Close();
            boolean isOldAge = close_age.equals(ConfigData.CONFIG_TRUE);
            boolean isAgeReminder = close_age_reminder.equals(ConfigData.CONFIG_TRUE);
            if (close_adult_ver.equals(ConfigData.CONFIG_TRUE)) {
                showWaimaoRappelDialog(i, isOldAge, view, this.cart_status);
                return;
            }
            if (isOldAge) {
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

    public void goToBuy(int i, View view) {
        if (!this.cart_status) {
            this.waimaoHomePresenter.showBuyDialog(i);
        } else {
            this.waimaoHomePresenter.addWaiMao(i, view);
        }
    }

    public void updateView() {
        if (ConfigUtil.isRecreateHome) {
            this.adapter = null;
            GoodsDataUpdataCallBack.doCallBackMethod();
            Context context = this.context;
            if (context instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context).addContentView(((WaimaoV3Activity) context).waimaoHome);
            }
            ConfigUtil.isRecreateHome = false;
            ConfigUtil.isRecreateHome2 = true;
            return;
        }
        DataSql installDataSql = new DataSql(this.context);
        ConfigUtil.select_Language = installDataSql.getConfigValue("language", "");
        ConfigUtil.select_Language = TextUtils.isEmpty(ConfigUtil.select_Language) ? "en" : ConfigUtil.select_Language;
        installDataSql.getConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, "");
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
        if (context2 instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context2).updateLanguageView(ConfigUtil.select_Language);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        notice();
        this.mScreensaverStatus = false;
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).waimaoPickUpGoods.smallPickGoodsPresrenCmpl.isScan = true;
        }
        resetTime();
        YanLongMDBUtil.getInstance().pay_post_success();
        YanLongMDBUtil.getInstance().retryCount = 0;
        YanLongMDBUtil.getInstance().statusResponseReceived = false;
        YanLongMDBUtil.getInstance().send_QUERY_COIN_AMOUNT_AUTH(false, YanLongMDBUtil.Query_Type.KEEP_CONNECTION);
        YanLongMDBUtil.getInstance().send_ENABLE_DISABLE_FUNCTION(false, false, true, false);
        YanLongMDBUtil.getInstance().pay_post_status = false;
        YanLongMDBUtil.getInstance().isCpm_Pay_Post = false;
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
        Boolean isInitScanner = Boolean.valueOf(userSettings.getBoolean("numeric_keypad_status", true));
        if (isInitScanner.booleanValue()) {
            Context context2 = this.context;
            if (context2 instanceof WaimaoV3Activity) {
                ((WaimaoV3Activity) context2).requestCardBindFocus();
            }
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
        this.list_box.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                WaimaoV3Home.this.box_pos = i;
                if (i < WaimaoV3Home.this.box.size()) {
                    WaimaoV3Home.this.waimaoHomePresenter.onClick_Category(WaimaoV3Home.this.allNum, i, WaimaoV3Home.this.catye_pos);
                    WaimaoV3Home.this.list_box.setVisibility(8);
                    WaimaoV3Home.this.list_show.setVisibility(8);
                    WaimaoV3Home.this.device166_reconnaissance.setText(WaimaoV3Home.this.box.get(i).getCategory_name());
                }
            }
        });
        this.list_catye.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                WaimaoV3Home.this.catye_pos = i;
                if (i < WaimaoV3Home.this.catye_.size()) {
                    WaimaoV3Home.this.waimaoHomePresenter.onClick_Category(WaimaoV3Home.this.allNum, WaimaoV3Home.this.box_pos, i);
                    WaimaoV3Home.this.list_catye.setVisibility(8);
                    WaimaoV3Home.this.list_show.setVisibility(8);
                    WaimaoV3Home.this.waimao_home_catyename_all.setText(WaimaoV3Home.this.catye_.get(i).getCategory_name());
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
                if (context instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context).showCustomerDialog();
                    break;
                }
                break;
            case R.id.waimaov3_cart /* 2131297802 */:
            case R.id.waimaov3_check_out /* 2131297806 */:
                this.waimaoHomePresenter.showCartDialog();
                break;
            case R.id.waimaov3_key_code /* 2131297808 */:
                Context context2 = this.context;
                if (context2 instanceof WaimaoV3Activity) {
                    ((WaimaoV3Activity) context2).addContentView(((WaimaoV3Activity) context2).waimaoPickUpGoods);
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
        LanguageAdapter adapter = new LanguageAdapter(this.context, this.language_show);
        this.list_language.setAdapter((ListAdapter) adapter);
        this.list_language.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                try {
                    String language = WaimaoV3Home.this.language_show.get(i).getLa();
                    if (WaimaoV3Home.this.context instanceof WaimaoV3Activity) {
                        ((WaimaoV3Activity) WaimaoV3Home.this.context).updateLanguageView(language);
                    }
                    WaimaoV3Home.this.waimaov3_language.setText(WaimaoV3Home.this.language_show.get(i).getLanguage());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                WaimaoV3Home.this.list_language.setVisibility(8);
                WaimaoV3Home.this.list_show.setVisibility(8);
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
            BoxAdapter boxAdapter = this.boxAdapter;
            if (boxAdapter == null) {
                BoxAdapter boxAdapter2 = new BoxAdapter(this.context, this.box);
                this.boxAdapter = boxAdapter2;
                this.list_box.setAdapter((ListAdapter) boxAdapter2);
                ViewGroup.LayoutParams layoutParams = this.list_box.getLayoutParams();
                double screenHeight = DataUtil.getScreenHeight(this.context);
                Double.isNaN(screenHeight);
                double d2 = screenHeight * 0.04d;
                double size2 = this.box.size();
                Double.isNaN(size2);
                layoutParams.height = (int) (d2 * size2);
                this.list_box.setLayoutParams(layoutParams);
            } else {
                boxAdapter.notifyDataSetChanged();
            }
            this.device166_reconnaissance.setText(this.box.get(this.box_pos).getCategory_name());
        }
        if (1 != this.catye_.size() && this.catye_.size() > 0) {
            BoxAdapter boxAdapter3 = this.catyeAdapter;
            if (boxAdapter3 == null) {
                BoxAdapter boxAdapter4 = new BoxAdapter(this.context, this.catye_);
                this.catyeAdapter = boxAdapter4;
                this.list_catye.setAdapter((ListAdapter) boxAdapter4);
            } else {
                boxAdapter3.notifyDataSetChanged();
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
        RecyAdapter recyAdapter = this.adapter;
        if (recyAdapter != null) {
            recyAdapter.notifyDataSetChanged();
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
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.5
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                WaimaoV3Home.this.isGoodsTouch = false;
            }
        }, DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
    }

    public void update_product_interface() {
        if (this.context instanceof WaimaoV3Activity) {
            if (ConfigUtil.select_ProductArrangement.equals(ConfigUtil.ProductArrangement_5_5)) {
                ((WaimaoV3Activity) this.context).include_home_small_video.setVisibility(8);
            } else {
                ((WaimaoV3Activity) this.context).include_home_small_video.setVisibility(0);
            }
            if (getResources().getConfiguration().orientation == 2) {
                ((WaimaoV3Activity) this.context).include_home_small_video.setVisibility(8);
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
            this.adapter = new RecyAdapter(this.context, data);
            update_product_interface();
            this.waimao_home_small_viewpager.setAdapter(this.adapter);
            this.waimao_home_small_viewpager.setOnTouchListener(new View.OnTouchListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.6
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    WaimaoV3Home.this.startTimer();
                    return false;
                }
            });
            this.adapter.setOnItemClickListener(new RecyAdapter.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.7
                @Override // en.openvem.standardv2.module.waimaov3.adapter.RecyAdapter.OnItemClickListener
                public void onItemClick(View view, int tag) {
                    Log.i("test", "onItemClick tagi:" + tag);
                    if (!WaimaoV3Home.this.CanClick_goods) {
                        Log.i("test", "onItemClick CanClick_goods == false return");
                        return;
                    }
                    WaimaoV3Home.this.CanClick_goods = false;
                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.postDelayed(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3.WaimaoV3Home.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            WaimaoV3Home.this.CanClick_goods = true;
                        }
                    }, 500L);
                    try {
                        M810xSerialPortUtil.getInstance().isHgOrc = "";
                        if (!WaimaoV3Home.this.waimaoHomePresenter.isGoodsBuy(tag)) {
                            String goods_err_ = Language.getProperties_new("goods_err_" + ConfigUtil.select_Language);
                            ToastUtil.showToast(WaimaoV3Home.this.context, goods_err_);
                            return;
                        }
                        DataSql dataSql = new DataSql(WaimaoV3Home.this.context);
                        String yoti_age = dataSql.getConfigValue(ConfigUtil.CLOSE_YOTI_AGE, ConfigData.CONFIG_FALSE);
                        String ocr_age = dataSql.getConfigValue(ConfigUtil.CLOSE_OCR_AGE, ConfigData.CONFIG_FALSE);
                        String dapass_age = dataSql.getConfigValue(ConfigUtil.CLOSE_DRPASS_AGE, ConfigData.CONFIG_FALSE);
                        dataSql.Close();
                        if (yoti_age.equals(ConfigData.CONFIG_TRUE)) {
                            WaimaoV3Home.this.waimaoHomePresenter.getYotiStatus(tag, view);
                            return;
                        }
                        if (ocr_age.equals(ConfigData.CONFIG_TRUE)) {
                            WaimaoV3Home.this.showDialogAgeOcr(tag, view);
                        } else if (dapass_age.equals(ConfigData.CONFIG_TRUE)) {
                            WaimaoV3Home.this.showDialogAgeDrPass(tag, view);
                        } else {
                            WaimaoV3Home.this.goBuy(tag, view);
                        }
                    } catch (Exception e) {
                        ToastUtil.showToast(WaimaoV3Home.this.context, e.getMessage());
                        e.printStackTrace();
                    }
                }
            });
        }
        notifyChanged();
        showGv();
    }

    public void onClick_Category_Select(TextView lineView, TextView textView) {
    }

    public void showOrderCancelView(List<GoodsDataModel> data, int num, String price, int is_cart) {
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).addContentView(((WaimaoV3Activity) context).waimaoSettlement);
            ((WaimaoV3Activity) this.context).waimaoSettlement.initData(data, 1);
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
        ViewGroup rootView = (ViewGroup) ((WaimaoV3Activity) this.context).getWindow().getDecorView();
        rootView.addView(shoppingCartAnimationView);
        int[] endPosition = new int[2];
        this.cart_home_total_num.getLocationInWindow(endPosition);
        shoppingCartAnimationView.setEndPosition(new Point(endPosition[0], endPosition[1]));
        shoppingCartAnimationView.startBeizerAnimation();
    }

    public void showWaimaoBuyDialog(int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        if (this.waimaoBuyDialog == null) {
            this.waimaoBuyDialog = new WaimaoBuyDialog(this.context);
        }
        this.waimaoBuyDialog.setData(pos, goods_data, account_data);
        this.waimaoBuyDialog.initData();
        this.waimaoBuyDialog.initLanguageView();
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3.-$$Lambda$WaimaoV3Home$4Fl9IWrmLDLxlz6a5w2divkxvC4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.lambda$showWaimaoBuyDialog$0$WaimaoV3Home();
            }
        });
    }

    public /* synthetic */ void lambda$showWaimaoBuyDialog$0$WaimaoV3Home() {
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
        Intent intent = new Intent(this.context, (Class<?>) StandbyActivity.class);
        this.context.startActivity(intent);
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).addContentView(((WaimaoV3Activity) context).waimaoHome);
        }
    }

    public void setWaimaoHomeLogo(String url) {
        if (TextUtils.isEmpty(url)) {
            return;
        }
        Context context = this.context;
        if (context instanceof WaimaoV3Activity) {
            ((WaimaoV3Activity) context).setLog(Uri.parse(url));
        }
    }
}
