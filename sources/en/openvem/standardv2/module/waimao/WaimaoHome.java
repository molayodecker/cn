package en.openvem.standardv2.module.waimao;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import butterknife.BindView;
import butterknife.BindViews;
import butterknife.ButterKnife;
import com.facebook.drawee.view.SimpleDraweeView;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.model.CategroyDataModel;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.adapter.waimao.WaimaoHomeGridViewAdapter;
import en.openvem.standardv2.module.adapter.waimao.WaimaoHomeListViewAdapter;
import en.openvem.standardv2.module.dialog.AgeDialog;
import en.openvem.standardv2.module.dialog.AgeVerDialog;
import en.openvem.standardv2.module.dialog.SmallShoppingDialog;
import en.openvem.standardv2.module.dialog.WaimaoBuyDialog;
import en.openvem.standardv2.module.dialog.WaimaoRappelDialog;
import en.openvem.standardv2.module.main.adtivity_home_standby.StandbyActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.screensaver.Screensaver;
import en.openvem.standardv2.module.waimao.presenter.WaimaoHomePresenter;
import en.openvem.standardv2.module.waimaov3.WaimaoV3Activity;
import en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoV3Activity;
import en.openvem.standardv2.widget.ShoppingCartImageView;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.util.List;
import passport.tw.com.util.PassUtil;

/* loaded from: classes3.dex */
public class WaimaoHome extends LinearLayout implements View.OnClickListener, Screensaver.OnTimeOutListener {
    private String TAG;
    WaimaoHomeGridViewAdapter adapter;
    public AgeDialog ageDialog;
    private AgeVerDialog ageVerDialog;
    private String allGoods;

    @BindView(R.id.cart_home_total_num)
    TextView cart_home_total_num;

    @BindView(R.id.cart_img)
    ImageView cart_img;

    @BindView(R.id.cart_open)
    TextView cart_open;

    @BindView(R.id.cart_price)
    TextView cart_price;
    public boolean cart_status;
    Context context;

    @BindView(R.id.home_small_cart)
    ConstraintLayout home_small_cart;
    WaimaoHomeListViewAdapter listViewAdapter;
    private Screensaver mScreensaver;
    public boolean mScreensaverStatus;
    public WaimaoRappelDialog rappelDialog;
    private SmallShoppingDialog smallShoppingDialog;
    WaimaoBuyDialog waimaoBuyDialog;
    public WaimaoHomePresenter waimaoHomePresenter;

    @BindViews({R.id.waimao_home_1, R.id.waimao_home_2, R.id.waimao_home_3, R.id.waimao_home_4, R.id.waimao_home_5, R.id.waimao_home_6})
    TextView[] waimao_home_;

    @BindView(R.id.waimao_home_catyename_all)
    TextView waimao_home_catyename_all;

    @BindView(R.id.waimao_home_check_out)
    TextView waimao_home_check_out;

    @BindView(R.id.waimao_home_key_code)
    TextView waimao_home_key_code;

    @BindView(R.id.waimao_home_logo)
    public SimpleDraweeView waimao_home_logo;

    @BindView(R.id.waimao_home_lv_title)
    ListView waimao_home_lv_title;

    @BindView(R.id.waimao_home_small_viewpager)
    GridView waimao_home_small_viewpager;

    @BindViews({R.id.waimao_home_tab_english, R.id.waimao_home_tab_traditional, R.id.waimao_home_tab_espanol, R.id.waimao_home_tab_japanese, R.id.waimao_home_tab_french, R.id.waimao_home_tab_de})
    TextView[] waimao_home_tab;
    public String yedPayId;

    public void showDialogAge(int pos, View view) {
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
        this.ageDialog.setPos(pos);
        this.ageDialog.initLanguageView();
        if (!this.ageDialog.isShowing()) {
            this.ageDialog.show();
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

    public void showWaimaoRappelDialog(int pos, boolean isOldAge, View view) {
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
        this.rappelDialog.setPos(pos, isOldAge);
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
    }

    public void removeData() {
        SmallShoppingDialog smallShoppingDialog = this.smallShoppingDialog;
        if (smallShoppingDialog != null) {
            smallShoppingDialog.removeData();
        }
    }

    public void showShoppingDialog(List<GoodsDataModel> templatedata) {
        SmallShoppingDialog smallShoppingDialog = this.smallShoppingDialog;
        if (smallShoppingDialog != null) {
            smallShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
        SmallShoppingDialog smallShoppingDialog2 = new SmallShoppingDialog(this.context, templatedata);
        this.smallShoppingDialog = smallShoppingDialog2;
        smallShoppingDialog2.setCancelable(false);
        this.smallShoppingDialog.show();
    }

    public void dismissShoppingDialog() {
        SmallShoppingDialog smallShoppingDialog = this.smallShoppingDialog;
        if (smallShoppingDialog != null) {
            smallShoppingDialog.dismiss();
            this.smallShoppingDialog = null;
        }
    }

    public WaimaoHome(Context context) throws IOException {
        this(context, null);
        this.context = context;
        initView();
    }

    public WaimaoHome(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WaimaoHome(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.allGoods = "";
        this.yedPayId = "";
        this.mScreensaverStatus = false;
    }

    public void initView() throws IOException {
        LayoutInflater.from(this.context).inflate(R.layout.waimao_home, this);
        ButterKnife.bind(this);
        Screensaver screensaver = new Screensaver(180000);
        this.mScreensaver = screensaver;
        screensaver.setOnTimeOutListener(this);
        initOnClick();
        this.waimao_home_key_code.setOnClickListener(this);
        this.waimao_home_small_viewpager.setSelector(new ColorDrawable(0));
        this.waimao_home_lv_title.setSelector(new ColorDrawable(0));
        WaimaoHomePresenter waimaoHomePresenter = new WaimaoHomePresenter(this.context, this);
        this.waimaoHomePresenter = waimaoHomePresenter;
        waimaoHomePresenter.getSQLMachineNo(ConfigUtil.api_machine_no);
        this.waimao_home_lv_title.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoHome.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                WaimaoHome.this.waimaoHomePresenter.onClick_Category(i, null, null);
            }
        });
        this.waimao_home_small_viewpager.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoHome.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                try {
                    DataSql dataSql = new DataSql(WaimaoHome.this.context);
                    String yoti_age = dataSql.getConfigValue(ConfigUtil.CLOSE_YOTI_AGE, ConfigData.CONFIG_FALSE);
                    dataSql.Close();
                    if (yoti_age.equals(ConfigData.CONFIG_TRUE)) {
                        WaimaoHome.this.waimaoHomePresenter.getYotiStatus(i, view);
                    } else {
                        ((WaimaoMainActivity) WaimaoHome.this.context).waimaoHome.goBuy(i, view);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        this.allGoods = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
        String key_code = Language.getProperties_new("key_code_" + ConfigUtil.select_Language);
        this.waimao_home_key_code.setText(key_code);
        updateView();
        this.waimao_home_logo.setImageURI(Uri.parse(ConfigUtil.machine_logo));
        this.home_small_cart.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimao.WaimaoHome.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WaimaoHome.this.waimaoHomePresenter.showCartDialog();
            }
        });
    }

    public void goBuy(int i, View view) {
        if (!this.cart_status) {
            DataSql dataSql = new DataSql(this.context);
            String close_age = dataSql.getConfigValue(ConfigUtil.CLOSE_AGE, ConfigData.CONFIG_FALSE);
            String close_adult_ver = dataSql.getConfigValue(ConfigUtil.CLOSE_ADULT_VER, ConfigData.CONFIG_FALSE);
            dataSql.Close();
            boolean isOldAge = close_age.equals(ConfigData.CONFIG_TRUE);
            if (close_adult_ver.equals(ConfigData.CONFIG_TRUE)) {
                showWaimaoRappelDialog(i, isOldAge, view);
                return;
            } else if (isOldAge) {
                showDialogAge(i, view);
                return;
            } else {
                this.waimaoHomePresenter.showBuyDialog(i);
                return;
            }
        }
        this.waimaoHomePresenter.addWaiMao(i, view);
    }

    public void updateView() {
        DataSql installDataSql = new DataSql(this.context);
        ConfigUtil.select_Language = installDataSql.getConfigValue("language", "");
        ConfigUtil.select_Language = TextUtils.isEmpty(ConfigUtil.select_Language) ? "en" : ConfigUtil.select_Language;
        String showLanguage = installDataSql.getConfigValue(ConfigUtil.SQL_LANGUAGE_SHOW, "");
        installDataSql.Close();
        if (!TextUtils.isEmpty(showLanguage)) {
            this.waimao_home_tab[0].setVisibility(showLanguage.contains("en") ? 0 : 8);
            int v = showLanguage.contains(ConfigUtil.LANGUAGE_FONT) ? 0 : 8;
            this.waimao_home_tab[1].setVisibility(v);
            this.waimao_home_[1].setVisibility(v);
            int v2 = showLanguage.contains(ConfigUtil.LANGUAGE_ES) ? 0 : 8;
            this.waimao_home_tab[2].setVisibility(v2);
            this.waimao_home_[2].setVisibility(v2);
            int v3 = showLanguage.contains(ConfigUtil.LANGUAGE_JP) ? 0 : 8;
            this.waimao_home_tab[3].setVisibility(v3);
            this.waimao_home_[3].setVisibility(v3);
            int v4 = showLanguage.contains(ConfigUtil.LANGUAGE_FR) ? 0 : 8;
            this.waimao_home_tab[4].setVisibility(v4);
            this.waimao_home_[4].setVisibility(v4);
            int v5 = showLanguage.contains(ConfigUtil.LANGUAGE_DE) ? 0 : 8;
            this.waimao_home_tab[5].setVisibility(v5);
            this.waimao_home_[5].setVisibility(v5);
            int v6 = showLanguage.contains(ConfigUtil.LANGUAGE_CAM) ? 0 : 8;
            this.waimao_home_tab[6].setVisibility(v6);
            this.waimao_home_[6].setVisibility(v6);
            int v7 = showLanguage.contains(ConfigUtil.LANGUAGE_BP) ? 0 : 8;
            this.waimao_home_tab[7].setVisibility(v7);
            this.waimao_home_[7].setVisibility(v7);
            int v8 = showLanguage.contains(ConfigUtil.LANGUAGE_EL) ? 0 : 8;
            this.waimao_home_tab[8].setVisibility(v8);
            this.waimao_home_[8].setVisibility(v8);
            int v9 = showLanguage.contains(ConfigUtil.LANGUAGE_PL) ? 0 : 8;
            this.waimao_home_tab[9].setVisibility(v9);
            this.waimao_home_[9].setVisibility(v9);
            int v10 = showLanguage.contains(ConfigUtil.LANGUAGE_HY) ? 0 : 8;
            this.waimao_home_tab[10].setVisibility(v10);
            this.waimao_home_[10].setVisibility(v10);
        }
        switch (ConfigUtil.select_Language) {
            case "en":
                languageShow(0);
                Context context = this.context;
                if (context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context).updateLanguageView(0);
                    return;
                }
                return;
            case "es":
                languageShow(2);
                Context context2 = this.context;
                if (context2 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context2).updateLanguageView(2);
                    return;
                }
                return;
            case "font":
                languageShow(1);
                Context context3 = this.context;
                if (context3 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context3).updateLanguageView(1);
                    return;
                }
                return;
            case "jp":
                languageShow(3);
                Context context4 = this.context;
                if (context4 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context4).updateLanguageView(3);
                    return;
                }
                return;
            case "fr":
                languageShow(4);
                Context context5 = this.context;
                if (context5 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context5).updateLanguageView(4);
                    return;
                }
                return;
            case "de":
                languageShow(5);
                Context context6 = this.context;
                if (context6 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context6).updateLanguageView(5);
                    return;
                }
                return;
            case "cam":
                languageShow(6);
                Context context7 = this.context;
                if (context7 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context7).updateLanguageView(6);
                    return;
                }
                return;
            case "bp":
                languageShow(7);
                Context context8 = this.context;
                if (context8 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context8).updateLanguageView(7);
                    return;
                }
                return;
            case "el":
                languageShow(8);
                Context context9 = this.context;
                if (context9 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context9).updateLanguageView(8);
                    return;
                }
                return;
            case "pl":
                languageShow(9);
                Context context10 = this.context;
                if (context10 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context10).updateLanguageView(9);
                    break;
                }
                break;
            case "hy":
                break;
            default:
                return;
        }
        languageShow(10);
        Context context11 = this.context;
        if (context11 instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context11).updateLanguageView(10);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        notice();
        this.mScreensaverStatus = false;
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).waimaoPickUpGoods.smallPickGoodsPresrenCmpl.isScan = true;
        }
        resetTime();
        M810xSerialPortUtil.getInstance().pay_post_success();
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        boolean z = userSettings.getBoolean("cart_status", false);
        this.cart_status = z;
        this.home_small_cart.setVisibility(z ? 0 : 4);
        this.waimaoHomePresenter.clearAccountData();
        Log.e(this.TAG, "onAttachedToWindow");
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.mScreensaverStatus = true;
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
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.waimao_home_tab;
            if (i < textViewArr.length) {
                if (pos == i) {
                    textViewArr[i].setBackground(this.context.getResources().getDrawable(R.drawable.waimao_daybule_r6));
                    this.waimao_home_tab[i].setTextColor(this.context.getResources().getColor(R.color.w_textColor_blue));
                } else {
                    textViewArr[i].setBackground(this.context.getResources().getDrawable(R.drawable.waimao_white_r6));
                    this.waimao_home_tab[i].setTextColor(this.context.getResources().getColor(R.color.w_textColor));
                }
                i++;
            } else {
                return;
            }
        }
    }

    private void initOnClick() {
        int i = 0;
        while (true) {
            TextView[] textViewArr = this.waimao_home_tab;
            if (i < textViewArr.length) {
                textViewArr[i].setOnClickListener(this);
                i++;
            } else {
                this.waimao_home_check_out.setOnClickListener(this);
                return;
            }
        }
    }

    public void updateLanguageView() throws IOException {
        String key_code = Language.getProperties_new("key_code_" + ConfigUtil.select_Language);
        this.waimao_home_key_code.setText(key_code);
        String properties_new = Language.getProperties_new("all_goods_" + ConfigUtil.select_Language);
        this.allGoods = properties_new;
        setCatyename(properties_new);
        this.waimaoHomePresenter.updateCateyAllGoods(this.allGoods);
        String check_out = Language.getProperties_new("yoti_check_out_" + ConfigUtil.select_Language);
        this.waimao_home_check_out.setText(check_out);
        listViewNotifyChanged();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.waimao_home_check_out /* 2131297685 */:
                this.waimaoHomePresenter.showCartDialog();
                break;
            case R.id.waimao_home_key_code /* 2131297690 */:
                Context context = this.context;
                if (context instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context).addContentView(((WaimaoMainActivity) context).waimaoPickUpGoods);
                    ((WaimaoMainActivity) this.context).waimaoPickUpGoods.updateView();
                    break;
                }
                break;
            case R.id.waimao_home_tab_de /* 2131297704 */:
                languageShow(5);
                Context context2 = this.context;
                if (context2 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context2).updateLanguageView(5);
                    break;
                }
                break;
            case R.id.waimao_home_tab_english /* 2131297705 */:
                languageShow(0);
                Context context3 = this.context;
                if (context3 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context3).updateLanguageView(0);
                    break;
                }
                break;
            case R.id.waimao_home_tab_espanol /* 2131297706 */:
                languageShow(2);
                Context context4 = this.context;
                if (context4 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context4).updateLanguageView(2);
                    break;
                }
                break;
            case R.id.waimao_home_tab_french /* 2131297707 */:
                languageShow(4);
                Context context5 = this.context;
                if (context5 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context5).updateLanguageView(4);
                    break;
                }
                break;
            case R.id.waimao_home_tab_japanese /* 2131297708 */:
                languageShow(3);
                Context context6 = this.context;
                if (context6 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context6).updateLanguageView(3);
                    break;
                }
                break;
            case R.id.waimao_home_tab_traditional /* 2131297709 */:
                languageShow(1);
                Context context7 = this.context;
                if (context7 instanceof WaimaoMainActivity) {
                    ((WaimaoMainActivity) context7).updateLanguageView(1);
                    break;
                }
                break;
        }
    }

    public void setCatyename(String text) {
        this.waimao_home_catyename_all.setText(text);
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

    public void initListData(final List<CategroyDataModel> data) {
        WaimaoHomeListViewAdapter waimaoHomeListViewAdapter = this.listViewAdapter;
        if (waimaoHomeListViewAdapter == null) {
            WaimaoHomeListViewAdapter waimaoHomeListViewAdapter2 = new WaimaoHomeListViewAdapter(this.context, data);
            this.listViewAdapter = waimaoHomeListViewAdapter2;
            this.waimao_home_lv_title.setAdapter((ListAdapter) waimaoHomeListViewAdapter2);
            return;
        }
        waimaoHomeListViewAdapter.notifyDataSetChanged();
    }

    public void listViewNotifyChanged() {
        WaimaoHomeListViewAdapter waimaoHomeListViewAdapter = this.listViewAdapter;
        if (waimaoHomeListViewAdapter != null) {
            waimaoHomeListViewAdapter.notifyDataSetChanged();
        }
    }

    public void notifyChanged() {
        WaimaoHomeGridViewAdapter waimaoHomeGridViewAdapter = this.adapter;
        if (waimaoHomeGridViewAdapter != null) {
            waimaoHomeGridViewAdapter.notifyDataSetChanged();
        }
    }

    public void showGv() {
        this.waimao_home_small_viewpager.setVisibility(0);
    }

    public void initData(List<GoodsDataModel> data) {
        if (this.adapter == null) {
            WaimaoHomeGridViewAdapter waimaoHomeGridViewAdapter = new WaimaoHomeGridViewAdapter(this.context, data);
            this.adapter = waimaoHomeGridViewAdapter;
            this.waimao_home_small_viewpager.setAdapter((ListAdapter) waimaoHomeGridViewAdapter);
        }
        notifyChanged();
        showGv();
    }

    public void onClick_Category_Select(TextView lineView, TextView textView) {
    }

    public void showOrderCancelView(List<GoodsDataModel> data, int num, String price, int is_cart) {
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).addContentView(((WaimaoMainActivity) context).waimaoSettlement);
            ((WaimaoMainActivity) this.context).waimaoSettlement.initData(data, 1);
        }
    }

    public void goToAccount() {
    }

    public void hideCart() {
    }

    public void showCart() {
        SharedPreferences userSettings = this.context.getSharedPreferences("setting", 0);
        boolean cart_status = userSettings.getBoolean("cart_status", false);
        this.home_small_cart.setVisibility(cart_status ? 0 : 4);
    }

    public void setNumAndPrice(int num, String price) {
        this.cart_home_total_num.setText(num + "");
        this.cart_price.setText(price);
    }

    public void addAction(View view, Uri url) {
        ShoppingCartImageView shoppingCartAnimationView = new ShoppingCartImageView(this.context, url, this.cart_img);
        int[] position = new int[2];
        view.getLocationInWindow(position);
        shoppingCartAnimationView.setStartPosition(new Point(position[0], position[1]));
        ViewGroup rootView = (ViewGroup) ((WaimaoMainActivity) this.context).getWindow().getDecorView();
        rootView.addView(shoppingCartAnimationView);
        int[] endPosition = new int[2];
        this.cart_home_total_num.getLocationInWindow(endPosition);
        shoppingCartAnimationView.setEndPosition(new Point(endPosition[0], endPosition[1]));
        shoppingCartAnimationView.startBeizerAnimation();
    }

    public void showWaimaoBuyDialog(int pos, List<GoodsDataModel> goods_data, List<GoodsDataModel> account_data) {
        WaimaoBuyDialog waimaoBuyDialog = this.waimaoBuyDialog;
        if (waimaoBuyDialog != null) {
            waimaoBuyDialog.dismiss();
            this.waimaoBuyDialog = null;
        }
        WaimaoBuyDialog waimaoBuyDialog2 = new WaimaoBuyDialog(this.context);
        this.waimaoBuyDialog = waimaoBuyDialog2;
        waimaoBuyDialog2.setData(pos, goods_data, account_data);
        this.waimaoBuyDialog.initData();
        this.waimaoBuyDialog.initLanguageView();
        if (!this.waimaoBuyDialog.isShowing()) {
            this.waimaoBuyDialog.show();
        }
    }

    @Override // en.openvem.standardv2.module.screensaver.Screensaver.OnTimeOutListener
    public void onTimeOut(Screensaver screensaver) {
        Log.e(this.TAG, "时间到了");
        Intent intent = new Intent(this.context, (Class<?>) StandbyActivity.class);
        this.context.startActivity(intent);
        Context context = this.context;
        if (context instanceof WaimaoMainActivity) {
            ((WaimaoMainActivity) context).addContentView(((WaimaoMainActivity) context).waimaoHome);
        }
    }

    public void setWaimaoHomeLogo(String url) {
        if (TextUtils.isEmpty(url)) {
            return;
        }
        this.waimao_home_logo.setImageURI(Uri.parse(url));
    }
}
