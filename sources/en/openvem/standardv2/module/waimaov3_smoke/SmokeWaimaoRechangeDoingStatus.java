package en.openvem.standardv2.module.waimaov3_smoke;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android_serialport_api.SerialPortUtil;
import android_serialport_api.VD606.VD606SerialPortUtil;
import android_serialport_api.m801x.CallBack.MdbZero;
import android_serialport_api.m801x.M810xSerialPortUtil;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.internal.view.SupportMenu;
import co.intella.scan2pay.Utility;
import com.facebook.common.util.UriUtil;
import com.facebook.drawee.view.SimpleDraweeView;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ChangFengCamdUtil;
import en.openvem.standardv2.config.CommandUtil;
import en.openvem.standardv2.config.ConfigUtil;
import en.openvem.standardv2.config.IntellaConfig;
import en.openvem.standardv2.config.Language;
import en.openvem.standardv2.config.UrlConfig;
import en.openvem.standardv2.config.XMCommandUtil;
import en.openvem.standardv2.model.GoodsDataModel;
import en.openvem.standardv2.module.CallBack.CommandCallBack;
import en.openvem.standardv2.module.CallBack.GoodsDataUpdataCallBack;
import en.openvem.standardv2.module.crash.LogToFile;
import en.openvem.standardv2.module.interfase.CommandInterfase;
import en.openvem.standardv2.module.main.activity_home_small.HomeSmallActivity;
import en.openvem.standardv2.module.main.activity_pickup.PickUpGoodsActivity;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;
import en.openvem.standardv2.module.mysqlite.goodsdata.GoodsData;
import en.openvem.standardv2.module.mysqlite.installdata.DataSql;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderMainEnBean;
import en.openvem.standardv2.module.mysqlite.orderEn.OrderSqlEnUtil;
import en.openvem.standardv2.module.waimaov3.DecelerateAccelerateInterpolator;
import en.openvem.standardv2.module.waimaov3_smoke.adapter.SmokeWaimaoDeliverListViewAdapter;
import en.openvem.standardv2.okhttp.OkHttpManager;
import en.openvem.standardv2.utils.CommandSendUtil;
import en.openvem.standardv2.utils.DataUtil;
import en.openvem.standardv2.utils.DeliverUtil;
import en.openvem.standardv2.utils.PostUtil;
import en.openvem.standardv2.utils.TimeUtil;
import en.openvem.standardv2.utils.ToastUtil;
import en.openvem.standardv3.R;
import java.io.IOException;
import java.io.InputStream;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SmokeWaimaoRechangeDoingStatus extends LinearLayout implements View.OnClickListener, CommandInterfase {
    private String TAG;
    private SmokeWaimaoDeliverListViewAdapter adapter;
    private String close_blind_box_status;
    Context context;
    float curTranslationY;
    TextView decor_doing_amount;
    TextView decor_doing_amount_price;
    private SimpleDraweeView decor_doing_image;
    private TextView decor_doing_text;
    private Timer deliver_dismss;
    private TextView deliver_goto;
    private int goods_deliver;
    private Handler handler;
    private ConstraintLayout include_waimao_account_deliver_success;
    private LinearLayout include_waimao_account_recharge_success;
    private Map<String, Object> map;
    private List<Map<String, Object>> order_data;
    private int order_id;
    private String order_no;
    private boolean select_status;
    private int sendCode;
    private int time;
    private Timer timer;
    private Timer timerError;
    private String totalprice;
    String uri;
    private ListView waimao_account_lv_data;
    TextView waimao_account_top;
    TextView waimao_contact_customer_service;
    TextView waimao_shipment_fails;

    static /* synthetic */ int access$208(SmokeWaimaoRechangeDoingStatus x0) {
        int i = x0.goods_deliver;
        x0.goods_deliver = i + 1;
        return i;
    }

    static /* synthetic */ int access$910(SmokeWaimaoRechangeDoingStatus x0) {
        int i = x0.time;
        x0.time = i - 1;
        return i;
    }

    public SmokeWaimaoRechangeDoingStatus(Context context) {
        this(context, null);
        this.context = context;
        initView();
    }

    public SmokeWaimaoRechangeDoingStatus(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SmokeWaimaoRechangeDoingStatus(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.TAG = getClass().getSimpleName();
        this.timer = null;
        this.timerError = null;
        this.deliver_dismss = null;
        this.goods_deliver = 0;
        this.select_status = false;
        this.close_blind_box_status = ConfigData.CONFIG_FALSE;
        this.curTranslationY = 1000.0f;
    }

    public void initView() {
        LayoutInflater.from(this.context).inflate(R.layout.smoke_waimao_account_pay, this);
        this.decor_doing_image = (SimpleDraweeView) findViewById(R.id.decor_doing_image);
        this.decor_doing_text = (TextView) findViewById(R.id.decor_doing_text);
        this.include_waimao_account_recharge_success = (LinearLayout) findViewById(R.id.include_waimao_account_recharge_success);
        this.include_waimao_account_deliver_success = (ConstraintLayout) findViewById(R.id.include_waimao_account_deliver_success);
        this.waimao_account_lv_data = (ListView) findViewById(R.id.waimao_account_lv_data);
        this.deliver_goto = (TextView) findViewById(R.id.deliver_goto);
        this.decor_doing_amount_price = (TextView) findViewById(R.id.decor_doing_amount_price);
        this.decor_doing_amount = (TextView) findViewById(R.id.decor_doing_amount);
        this.waimao_account_top = (TextView) findViewById(R.id.waimao_account_top);
        this.waimao_shipment_fails = (TextView) findViewById(R.id.waimao_shipment_fails);
        this.waimao_contact_customer_service = (TextView) findViewById(R.id.waimao_contact_customer_service);
        this.handler = new Handler(Looper.getMainLooper());
        this.decor_doing_text.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!TextUtils.isEmpty(SmokeWaimaoRechangeDoingStatus.this.uri)) {
                    SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus = SmokeWaimaoRechangeDoingStatus.this;
                    smokeWaimaoRechangeDoingStatus.startImageGoto(smokeWaimaoRechangeDoingStatus.uri);
                }
            }
        });
    }

    private void updateData() {
        SmokeWaimaoDeliverListViewAdapter smokeWaimaoDeliverListViewAdapter = this.adapter;
        if (smokeWaimaoDeliverListViewAdapter == null) {
            SmokeWaimaoDeliverListViewAdapter smokeWaimaoDeliverListViewAdapter2 = new SmokeWaimaoDeliverListViewAdapter(this.context, this.order_data);
            this.adapter = smokeWaimaoDeliverListViewAdapter2;
            this.waimao_account_lv_data.setAdapter((ListAdapter) smokeWaimaoDeliverListViewAdapter2);
            return;
        }
        smokeWaimaoDeliverListViewAdapter.notifyDataSetChanged();
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void aisle_State(final int status, final String code) {
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.2
            @Override // java.lang.Runnable
            public void run() throws JSONException, NumberFormatException {
                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "aisle_State:" + status + "code:" + code);
                int i = status;
                if (i == 1) {
                    SmokeWaimaoRechangeDoingStatus.this.startTimeOut();
                    SmokeWaimaoRechangeDoingStatus.this.select_status = false;
                    CommandSendUtil.sendDeliver(SmokeWaimaoRechangeDoingStatus.this.context, 2, code);
                    return;
                }
                if (i == 2) {
                    SmokeWaimaoRechangeDoingStatus.this.startTimeOut();
                    SmokeWaimaoRechangeDoingStatus.this.select_status = false;
                    CommandSendUtil.sendDeliver(SmokeWaimaoRechangeDoingStatus.this.context, 2, code);
                    return;
                }
                if (i == 5) {
                    SmokeWaimaoRechangeDoingStatus.this.startTimeErrorOut("There's something on the lift", code);
                    return;
                }
                if (i == 6) {
                    SmokeWaimaoRechangeDoingStatus.this.startTimeErrorOut("The pickup door was open", code);
                    return;
                }
                if (i == 3) {
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 0);
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "The channel does not exist");
                    int box_id = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id, code, 0);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 0);
                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "The channel does not exist");
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                            SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                            SmokeWaimaoRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus = SmokeWaimaoRechangeDoingStatus.this;
                    smokeWaimaoRechangeDoingStatus.updateOrderDeliver(smokeWaimaoRechangeDoingStatus.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                    return;
                }
                if (i == 7) {
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 7);
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift fault");
                    int box_id2 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id2, code, 7);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 7);
                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "Lift fault");
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                            SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                            SmokeWaimaoRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus2 = SmokeWaimaoRechangeDoingStatus.this;
                    smokeWaimaoRechangeDoingStatus2.updateOrderDeliver(smokeWaimaoRechangeDoingStatus2.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                    return;
                }
                if (i == 8) {
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 8);
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Lift self check error");
                    int box_id3 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id3, code, 8);
                    GoodsDataUpdataCallBack.doCallBackMethod(code, 8);
                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "Lift self check error");
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                        if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                            SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                            SmokeWaimaoRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus3 = SmokeWaimaoRechangeDoingStatus.this;
                    smokeWaimaoRechangeDoingStatus3.updateOrderDeliver(smokeWaimaoRechangeDoingStatus3.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                    return;
                }
                ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Cargo way suspended");
                int box_id4 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id4, code, 2);
                GoodsDataUpdataCallBack.doCallBackMethod(code, 2);
                SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "Cargo way suspended");
                if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                        SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                        SmokeWaimaoRechangeDoingStatus.this.startTimer();
                        return;
                    }
                    return;
                }
                SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus4 = SmokeWaimaoRechangeDoingStatus.this;
                smokeWaimaoRechangeDoingStatus4.updateOrderDeliver(smokeWaimaoRechangeDoingStatus4.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void delvier(final int status, final int code, final String erro_code) {
        Log.e(this.TAG, "delvier:" + status + "code:" + code);
        if (this.select_status) {
            if (status == 51) {
                aisle_State(5, code + "");
                return;
            }
            if (status == 1) {
                aisle_State(1, code + "");
                return;
            }
            aisle_State(4, code + "");
            return;
        }
        this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.3
            @Override // java.lang.Runnable
            public void run() throws JSONException, IOException, NumberFormatException {
                int size = SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1;
                if (status == 1) {
                    int order_number = SmokeWaimaoRechangeDoingStatus.this.goods_deliver + 1;
                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(SmokeWaimaoRechangeDoingStatus.this.context, SmokeWaimaoRechangeDoingStatus.this.order_no, order_number + "", 1);
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 1);
                    String content = TextUtils.isEmpty(erro_code) ? "Delivery success" : erro_code;
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content);
                    int box_id = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id, DataUtil.intTo3String(code), 1);
                    GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 1);
                    String delivery_success = Language.getProperties_new("delivery_success_" + ConfigUtil.select_Language);
                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_done, delivery_success);
                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("deliver_status", 1);
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != size) {
                        if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < size) {
                            SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                            SmokeWaimaoRechangeDoingStatus.this.startTimer();
                            return;
                        }
                        return;
                    }
                    SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus = SmokeWaimaoRechangeDoingStatus.this;
                    smokeWaimaoRechangeDoingStatus.updateOrderDeliver(smokeWaimaoRechangeDoingStatus.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                    return;
                }
                ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                String content2 = TextUtils.isEmpty(erro_code) ? "Delivery failure" : erro_code;
                ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, content2);
                int box_id2 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id2, DataUtil.intTo3String(code), 2);
                GoodsDataUpdataCallBack.doCallBackMethod(DataUtil.intTo3String(code), 2);
                String delivery_failure = Language.getProperties_new("delivery_failure_" + ConfigUtil.select_Language);
                SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, delivery_failure);
                if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver != size) {
                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < size) {
                        SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                        SmokeWaimaoRechangeDoingStatus.this.startTimer();
                        return;
                    }
                    return;
                }
                SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus2 = SmokeWaimaoRechangeDoingStatus.this;
                smokeWaimaoRechangeDoingStatus2.updateOrderDeliver(smokeWaimaoRechangeDoingStatus2.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
            }
        });
    }

    @Override // en.openvem.standardv2.module.interfase.CommandInterfase
    public void postCard(String card_no) {
    }

    public void initData(int id, String text) {
        this.decor_doing_text.setText(text);
        if (this.decor_doing_text.getVisibility() != 0) {
            this.decor_doing_text.setVisibility(0);
        }
    }

    public void startImageGoto(String uri) {
        this.uri = uri;
        Uri uri_image = Uri.parse(uri);
        this.decor_doing_image.setImageURI(uri_image);
        if (this.decor_doing_image.getVisibility() != 0) {
            this.decor_doing_image.setVisibility(0);
        }
        Log.d(this.TAG, "startImageGoto");
        ObjectAnimator animator = ObjectAnimator.ofFloat(this.decor_doing_image, "scaleX", 0.0f, 1.0f);
        animator.setDuration(1000L);
        animator.start();
        ObjectAnimator animator1 = ObjectAnimator.ofFloat(this.decor_doing_image, "scaleY", 0.0f, 1.0f);
        animator1.setDuration(1000L);
        animator1.start();
        animator1.addListener(new Animator.AnimatorListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.4
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator2) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator2) {
                SmokeWaimaoRechangeDoingStatus.this.goodsDrap();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator2) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator2) {
            }
        });
    }

    public void goodsDrap() {
        ObjectAnimator move = ObjectAnimator.ofFloat(this.decor_doing_image, "translationY", this.curTranslationY);
        ObjectAnimator rotate1 = ObjectAnimator.ofFloat(this.decor_doing_image, "rotation", 0.0f, 40.0f);
        move.setDuration(3000L);
        move.setInterpolator(new DecelerateAccelerateInterpolator());
        move.start();
        rotate1.setDuration(2000L);
        rotate1.setInterpolator(new DecelerateAccelerateInterpolator());
        rotate1.start();
        rotate1.addListener(new Animator.AnimatorListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                ObjectAnimator rotate12 = ObjectAnimator.ofFloat(SmokeWaimaoRechangeDoingStatus.this.decor_doing_image, "rotation", 40.0f, -40.0f);
                rotate12.setDuration(1000L);
                rotate12.setInterpolator(new DecelerateAccelerateInterpolator());
                rotate12.start();
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }
        });
        move.addListener(new Animator.AnimatorListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.6
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "onAnimationStart");
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "onAnimationEnd");
                ObjectAnimator move2 = ObjectAnimator.ofFloat(SmokeWaimaoRechangeDoingStatus.this.decor_doing_image, "translationY", 0.0f);
                move2.setDuration(500L);
                move2.setInterpolator(new DecelerateAccelerateInterpolator());
                move2.start();
                ObjectAnimator rotate2 = ObjectAnimator.ofFloat(SmokeWaimaoRechangeDoingStatus.this.decor_doing_image, "rotation", 0.0f);
                rotate2.setDuration(500L);
                rotate2.setInterpolator(new DecelerateAccelerateInterpolator());
                rotate2.start();
                SmokeWaimaoRechangeDoingStatus.this.decor_doing_image.setVisibility(4);
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "onAnimationCancel");
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "onAnimationRepeat");
            }
        });
    }

    public void initOrder_id(int order_id, String order_no, String totalprice) {
        this.order_id = order_id;
        this.order_no = order_no;
        this.totalprice = totalprice;
        this.decor_doing_amount_price.setText(ConfigUtil.currency + totalprice);
        String amount_ = Language.getProperties_new("balance_s_" + ConfigUtil.select_Language);
        this.decor_doing_amount.setText(amount_);
        String delivery_list_ = Language.getProperties_new("delivery_list_" + ConfigUtil.select_Language);
        this.waimao_account_top.setText(delivery_list_);
        String contact_customer_ = Language.getProperties_new("contact_customer_" + ConfigUtil.select_Language);
        this.waimao_contact_customer_service.setText(contact_customer_);
        String shipment_fails_ = Language.getProperties_new("shipment_fails_" + ConfigUtil.select_Language);
        this.waimao_shipment_fails.setText(shipment_fails_);
        Log.e(this.TAG, order_id + ":initOrder_id,order_no:" + order_no);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        getData();
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).hideButtomView();
        }
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        CommandCallBack.setCallBack(this);
        this.include_waimao_account_recharge_success.setVisibility(0);
        this.include_waimao_account_deliver_success.setVisibility(8);
        Log.e(this.TAG, "onAttachedToWindow");
    }

    public synchronized void getData(List<GoodsDataModel> data) {
        List<Map<String, Object>> list = this.order_data;
        if (list == null) {
            this.order_data = new ArrayList();
        } else {
            list.clear();
        }
        if (data == null) {
            return;
        }
        for (int i = 0; i < data.size(); i++) {
            int goods_num = data.get(i).getGoods_num();
            String sell_price = data.get(i).getSell_price();
            String goods_name = data.get(i).getGoods_name();
            String url = data.get(i).getImage_url();
            int goods_id = data.get(i).getGoods_id();
            int xn = data.get(i).getXn();
            int yn = data.get(i).getYn();
            for (int j = 0; j < goods_num; j++) {
                HashMap map = new HashMap();
                this.map = map;
                map.put("code", data.get(i).getCode());
                this.map.put("deliver_status", 2);
                this.map.put("floor_status", Integer.valueOf(data.get(i).getStatus()));
                this.map.put(UriUtil.LOCAL_CONTENT_SCHEME, "Shipment timeout");
                this.map.put(GoodsData.SHELLPRICE, sell_price);
                this.map.put("goods_name", goods_name);
                this.map.put(GoodsData.IMAGEURL, url);
                this.map.put(GoodsData.Xn, Integer.valueOf(xn));
                this.map.put(GoodsData.Yn, Integer.valueOf(yn));
                this.map.put("goods_id", Integer.valueOf(goods_id));
                this.map.put(GoodsData.BOX_ID, Integer.valueOf(data.get(i).getBox_id()));
                this.map.put("display_code", data.get(i).getDisplay_code());
                this.order_data.add(this.map);
            }
        }
        updateData();
        Log.e(this.TAG, "order_data:" + this.order_data.toString());
    }

    public void pickUpOrder() {
        ConfigUtil.order_satus = "pickup";
        if (this.order_data == null) {
            return;
        }
        OrderMainEnBean orderMainEnBean = new OrderMainEnBean();
        orderMainEnBean.setIs_cart(0);
        orderMainEnBean.setOrder_no(this.order_no);
        orderMainEnBean.setOrder_number(1);
        orderMainEnBean.setOrder_time(TimeUtil.getDateString());
        orderMainEnBean.setOrder_detailed_time(TimeUtil.getTimeString());
        orderMainEnBean.setPay_status(ConfigUtil.order_satus);
        orderMainEnBean.setUpdate_status(1);
        OrderSqlEnUtil.getInstance().insertPickSql(this.context, this.order_data, orderMainEnBean);
    }

    public void startTimer() {
        stopTimer();
        if (4 != this.decor_doing_image.getVisibility()) {
            this.decor_doing_image.setVisibility(4);
        }
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.7
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws IOException {
                final String the = Language.getProperties_new("the_" + ConfigUtil.select_Language);
                final String goods = Language.getProperties_new("goods_" + ConfigUtil.select_Language);
                SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.7.1
                    @Override // java.lang.Runnable
                    public void run() throws NumberFormatException {
                        if ((SmokeWaimaoRechangeDoingStatus.this.context instanceof SmokeWaimaoV3Activity) && !((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoSettlement.smallRechangeDoingStatus.isAttachedToWindow()) {
                            ((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoSettlement.smallRechangeDoingStatus);
                            ((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoSettlement.dissmissPaySuccessDialog();
                        }
                        LogToFile.d(LogToFile.LOG_COM, "开始驱动出货", "M810");
                        if (SmokeWaimaoRechangeDoingStatus.this.order_data == null) {
                            return;
                        }
                        if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size()) {
                            String code = (String) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get("code");
                            int box_id = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                            String image_uri = (String) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.IMAGEURL);
                            SmokeWaimaoRechangeDoingStatus.this.startImageGoto(image_uri);
                            Log.i(SmokeWaimaoRechangeDoingStatus.this.TAG, "SystemData.delivery_way:" + image_uri);
                            SmokeWaimaoRechangeDoingStatus.this.select_status = false;
                            VD606SerialPortUtil.com_addr = ConfigUtil.WX_FACE_YONG_UNKNOW + box_id;
                            DataSql dataSql = new DataSql(SmokeWaimaoRechangeDoingStatus.this.context);
                            try {
                                SmokeWaimaoRechangeDoingStatus.this.close_blind_box_status = dataSql.getConfigValue(ConfigUtil.CLOSE_BLIND_BOX, ConfigData.CONFIG_FALSE);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            dataSql.Close();
                            if (SmokeWaimaoRechangeDoingStatus.this.close_blind_box_status.equals(ConfigData.CONFIG_TRUE)) {
                                DeliverUtil.getInstance(SmokeWaimaoRechangeDoingStatus.this.context).times = 16;
                                DeliverUtil.getInstance(SmokeWaimaoRechangeDoingStatus.this.context).deliver(SmokeWaimaoRechangeDoingStatus.this.context, SmokeWaimaoRechangeDoingStatus.this.order_data, SmokeWaimaoRechangeDoingStatus.this.goods_deliver);
                            } else {
                                CommandSendUtil.sendDeliver(SmokeWaimaoRechangeDoingStatus.this.context, 2, code);
                                LogToFile.d(LogToFile.LOG_COM, "下发出货:box_id" + box_id + ",code" + code, "M810");
                                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "下发出货:box_id" + box_id + ",code:" + code + ",blind_status:" + SmokeWaimaoRechangeDoingStatus.this.close_blind_box_status);
                            }
                            if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_ES)) {
                                SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, goods);
                            } else {
                                SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, the + goods);
                            }
                            SmokeWaimaoRechangeDoingStatus.this.startTimeOut();
                        }
                        LogToFile.d(LogToFile.LOG_COM, "正在出货", "M810");
                    }
                });
            }
        }, 2000L);
    }

    public void startTimeOut() {
        this.time = 120;
        stopTimer();
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.8
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() throws IOException {
                final String the = Language.getProperties_new("the_" + ConfigUtil.select_Language);
                final String remaining_time = Language.getProperties_new("remaining_time_" + ConfigUtil.select_Language);
                final String second = Language.getProperties_new("second_" + ConfigUtil.select_Language);
                final String goods = Language.getProperties_new("goods_" + ConfigUtil.select_Language);
                SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.8.1
                    @Override // java.lang.Runnable
                    public void run() throws JSONException, NumberFormatException {
                        int timeout = SmokeWaimaoRechangeDoingStatus.this.time + 1;
                        if (ConfigUtil.select_Language.equals(ConfigUtil.LANGUAGE_ES)) {
                            SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, goods);
                        } else {
                            SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, the + remaining_time + timeout + second);
                        }
                        if (SmokeWaimaoRechangeDoingStatus.this.context instanceof HomeSmallActivity) {
                            ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).resetTime();
                        }
                        if (SmokeWaimaoRechangeDoingStatus.this.time <= 0) {
                            SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                            if (SmokeWaimaoRechangeDoingStatus.this.timer != null) {
                                SmokeWaimaoRechangeDoingStatus.this.timer.cancel();
                                SmokeWaimaoRechangeDoingStatus.this.timer = null;
                            }
                        }
                    }
                });
                SmokeWaimaoRechangeDoingStatus.access$910(SmokeWaimaoRechangeDoingStatus.this);
            }
        }, 1000L, 1000L);
    }

    public void startTimeErrorOut(final String msg, final String code) {
        this.select_status = true;
        CommandSendUtil.selectDeliver(code);
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.deliver_dismss;
        if (timer2 != null) {
            timer2.cancel();
            this.deliver_dismss = null;
        }
        if (this.timerError == null) {
            this.time = 120;
            Timer timer3 = new Timer();
            this.timerError = timer3;
            timer3.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.9
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.9.1
                        @Override // java.lang.Runnable
                        public void run() throws JSONException, NumberFormatException {
                            int timeout = SmokeWaimaoRechangeDoingStatus.this.time + 1;
                            SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, msg + "For the rest of:" + timeout + "s");
                            if (SmokeWaimaoRechangeDoingStatus.this.time <= 0) {
                                SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                if (SmokeWaimaoRechangeDoingStatus.this.timerError != null) {
                                    SmokeWaimaoRechangeDoingStatus.this.timerError.cancel();
                                    SmokeWaimaoRechangeDoingStatus.this.timerError = null;
                                }
                            }
                        }
                    });
                    SmokeWaimaoRechangeDoingStatus.access$910(SmokeWaimaoRechangeDoingStatus.this);
                }
            }, 1000L, 1000L);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        this.goods_deliver = 0;
        stopTimer();
        Context context = this.context;
        if (context instanceof HomeSmallActivity) {
            ((HomeSmallActivity) context).hideOrderCancelView();
        }
        CommandCallBack.setCallBack(null);
        Log.e(this.TAG, "onDetachedFromWindow");
    }

    public void stopTimer() {
        Timer timer = this.timer;
        if (timer != null) {
            timer.cancel();
            this.timer = null;
        }
        Timer timer2 = this.deliver_dismss;
        if (timer2 != null) {
            timer2.cancel();
            this.deliver_dismss = null;
        }
        Timer timer3 = this.timerError;
        if (timer3 != null) {
            timer3.cancel();
            this.timerError = null;
        }
    }

    public void deliver_dismss() throws IOException {
        M810xSerialPortUtil.getInstance().send_get_Coin_dispenser_balance();
        M810xSerialPortUtil.getInstance().send_get_papermoney_dispenser_balance();
        stopTimer();
        this.deliver_dismss = new Timer();
        updateData();
        this.include_waimao_account_recharge_success.setVisibility(8);
        this.include_waimao_account_deliver_success.setVisibility(0);
        if (ConfigUtil.IsShow_FiservRefund && ConfigUtil.order_satus == ConfigUtil.pay_Fiserv) {
            deliver_dismss_Fiserv();
        } else {
            this.deliver_dismss.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.10
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SmokeWaimaoRechangeDoingStatus.this.context instanceof HomeSmallActivity) {
                                ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).hideOrderCancelView();
                                ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).setOrderCancel(true);
                                if (ConfigUtil.ORDERCANCEL == 0) {
                                    ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).homePageView);
                                    return;
                                } else if (ConfigUtil.ORDERCANCEL == 1) {
                                    ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).smallPickGoods);
                                    return;
                                } else {
                                    ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).smallVip);
                                    return;
                                }
                            }
                            if (SmokeWaimaoRechangeDoingStatus.this.context instanceof PickUpGoodsActivity) {
                                ((PickUpGoodsActivity) SmokeWaimaoRechangeDoingStatus.this.context).finish();
                            } else if (SmokeWaimaoRechangeDoingStatus.this.context instanceof SmokeWaimaoV3Activity) {
                                ((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoHome);
                            }
                        }
                    });
                }
            }, DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS);
        }
    }

    public void deliver_dismss_Fiserv() throws IOException {
        this.time = 240;
        String Please_swipe_card_refund_ = Language.getProperties_new("Please_swipe_card_refund_" + ConfigUtil.select_Language);
        this.waimao_contact_customer_service.setText(Please_swipe_card_refund_);
        this.waimao_contact_customer_service.setTextColor(SupportMenu.CATEGORY_MASK);
        Timer timer = this.deliver_dismss;
        if (timer != null) {
            timer.cancel();
            this.deliver_dismss = null;
        }
        Timer timer2 = new Timer();
        this.deliver_dismss = timer2;
        timer2.schedule(new AnonymousClass11(Please_swipe_card_refund_), 1000L, 1000L);
    }

    /* renamed from: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus$11, reason: invalid class name */
    /* loaded from: classes3.dex */
    class AnonymousClass11 extends TimerTask {
        final /* synthetic */ String val$Please_swipe_card_refund_;

        AnonymousClass11(final String val$Please_swipe_card_refund_) {
            this.val$Please_swipe_card_refund_ = val$Please_swipe_card_refund_;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() throws IOException {
            Language.getProperties_new("remaining_time_" + ConfigUtil.select_Language);
            final String second = Language.getProperties_new("second_" + ConfigUtil.select_Language);
            SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.11.1
                @Override // java.lang.Runnable
                public void run() throws IOException {
                    int timeout = SmokeWaimaoRechangeDoingStatus.this.time + 1;
                    SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setText(AnonymousClass11.this.val$Please_swipe_card_refund_ + "\n" + timeout + second);
                    if (SmokeWaimaoRechangeDoingStatus.this.time <= 0) {
                        SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                        return;
                    }
                    String header = "?order_id=" + SmokeWaimaoRechangeDoingStatus.this.order_id;
                    OkHttpManager.getInstance().asyncGetJsonObjectByUrl_Header(UrlConfig.URL + UrlConfig.GetRefundOrderStatus + header, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.11.1.1
                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onResponse(JSONObject jsonObject) throws JSONException {
                            try {
                                int code = jsonObject.getInt("code");
                                JSONObject data = jsonObject.getJSONObject("data");
                                String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, jsonObject.toString());
                                if (SmokeWaimaoV3Activity.instance != null) {
                                    SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                                }
                                if (code == 1) {
                                    if (data.getInt("refund_status") == 1) {
                                        String Refund_successful_ = Language.getProperties_new("Refund_successful_" + ConfigUtil.select_Language);
                                        SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setText(Refund_successful_);
                                        SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setTextColor(-16776961);
                                        SmokeWaimaoRechangeDoingStatus.this.deliver_dismss_Fiserv_end(5);
                                        LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus 返回msg：" + msg, SmokeWaimaoRechangeDoingStatus.this.TAG);
                                        return;
                                    }
                                    if (data.getInt("refund_status") == 2) {
                                        LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus refund_status == 2 ", SmokeWaimaoRechangeDoingStatus.this.TAG);
                                        SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                                        return;
                                    }
                                    String transaction_status = data.getString("transaction_status");
                                    if (transaction_status.equals(XMCommandUtil.delive_success_new)) {
                                        SmokeWaimaoRechangeDoingStatus.this.tip_Processing_In_progress();
                                    } else if (transaction_status.equals("11")) {
                                        SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                                    }
                                    return;
                                }
                                ToastUtil.showToast(SmokeWaimaoRechangeDoingStatus.this.context, msg);
                                LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus 返回msg：" + msg, SmokeWaimaoRechangeDoingStatus.this.TAG);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onError() throws IOException {
                            String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                            ToastUtil.showToast(SmokeWaimaoRechangeDoingStatus.this.context, msg);
                        }
                    });
                }
            });
            SmokeWaimaoRechangeDoingStatus.access$910(SmokeWaimaoRechangeDoingStatus.this);
        }
    }

    public void tip_Processing_In_progress() throws IOException {
        this.time = R2.attr.boxCornerRadiusTopEnd;
        this.waimao_contact_customer_service.setText("");
        this.waimao_contact_customer_service.setTextColor(SupportMenu.CATEGORY_MASK);
        Timer timer = this.deliver_dismss;
        if (timer != null) {
            timer.cancel();
            this.deliver_dismss = null;
        }
        this.deliver_dismss = new Timer();
        ConstraintLayout layout_tip_RefundOrder = (ConstraintLayout) findViewById(R.id.layout_tip_RefundOrder);
        layout_tip_RefundOrder.setVisibility(8);
        String Processing_in_progress_ = Language.getProperties_new("Processing_in_progress_" + ConfigUtil.select_Language);
        if (SmokeWaimaoV3Activity.instance != null) {
            SmokeWaimaoV3Activity.instance.showDialogLoading(Processing_in_progress_);
        }
        this.deliver_dismss.schedule(new AnonymousClass12(Processing_in_progress_), 1000L, 1000L);
    }

    /* renamed from: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus$12, reason: invalid class name */
    /* loaded from: classes3.dex */
    class AnonymousClass12 extends TimerTask {
        final /* synthetic */ String val$Processing_in_progress_;

        AnonymousClass12(final String val$Processing_in_progress_) {
            this.val$Processing_in_progress_ = val$Processing_in_progress_;
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() throws IOException {
            Language.getProperties_new("remaining_time_" + ConfigUtil.select_Language);
            final String second = Language.getProperties_new("second_" + ConfigUtil.select_Language);
            SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.12.1
                @Override // java.lang.Runnable
                public void run() throws IOException {
                    int timeout = SmokeWaimaoRechangeDoingStatus.this.time + 1;
                    SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setText(AnonymousClass12.this.val$Processing_in_progress_ + "\n" + timeout + second);
                    if (SmokeWaimaoRechangeDoingStatus.this.time <= 0) {
                        if (SmokeWaimaoV3Activity.instance != null) {
                            SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                        }
                        SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                        return;
                    }
                    String header = "?order_id=" + SmokeWaimaoRechangeDoingStatus.this.order_id;
                    OkHttpManager.getInstance().asyncGetJsonObjectByUrl_Header(UrlConfig.URL + UrlConfig.GetRefundOrderStatus + header, new OkHttpManager.Fun4() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.12.1.1
                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onResponse(JSONObject jsonObject) throws JSONException {
                            try {
                                int code = jsonObject.getInt("code");
                                JSONObject data = jsonObject.getJSONObject("data");
                                String msg = jsonObject.getString(NotificationCompat.CATEGORY_MESSAGE);
                                Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, jsonObject.toString());
                                if (SmokeWaimaoV3Activity.instance != null) {
                                    SmokeWaimaoV3Activity.instance.dismissDialogLoading();
                                }
                                if (code == 1) {
                                    if (data.getInt("refund_status") == 1) {
                                        String Refund_successful_ = Language.getProperties_new("Refund_successful_" + ConfigUtil.select_Language);
                                        SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setText(Refund_successful_);
                                        SmokeWaimaoRechangeDoingStatus.this.waimao_contact_customer_service.setTextColor(-16776961);
                                        SmokeWaimaoRechangeDoingStatus.this.deliver_dismss_Fiserv_end(5);
                                        LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus 返回msg：" + msg, SmokeWaimaoRechangeDoingStatus.this.TAG);
                                        return;
                                    }
                                    if (data.getInt("refund_status") == 2) {
                                        LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus refund_status == 2 ", SmokeWaimaoRechangeDoingStatus.this.TAG);
                                        SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                                        return;
                                    } else {
                                        String transaction_status = data.getString("transaction_status");
                                        if (transaction_status.equals("11")) {
                                            SmokeWaimaoRechangeDoingStatus.this.tip_RefundOrder_confirm();
                                        }
                                        return;
                                    }
                                }
                                ToastUtil.showToast(SmokeWaimaoRechangeDoingStatus.this.context, msg);
                                LogToFile.d(LogToFile.LOG_COM, "GetRefundOrderStatus 返回msg：" + msg, SmokeWaimaoRechangeDoingStatus.this.TAG);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override // en.openvem.standardv2.okhttp.OkHttpManager.Fun4
                        public void onError() throws IOException {
                            String msg = Language.getProperties_new("network_error_" + ConfigUtil.select_Language);
                            ToastUtil.showToast(SmokeWaimaoRechangeDoingStatus.this.context, msg);
                        }
                    });
                }
            });
            SmokeWaimaoRechangeDoingStatus.access$910(SmokeWaimaoRechangeDoingStatus.this);
        }
    }

    public void tip_RefundOrder_confirm() throws IOException {
        if (SmokeWaimaoV3Activity.instance != null) {
            SmokeWaimaoV3Activity.instance.dismissDialogLoading();
        }
        this.time = 30;
        Timer timer = this.deliver_dismss;
        if (timer != null) {
            timer.cancel();
            this.deliver_dismss = null;
        }
        this.deliver_dismss = new Timer();
        this.waimao_contact_customer_service.setText("");
        String tip_RefundOrder_ = Language.getProperties_new("tip_RefundOrder_" + ConfigUtil.select_Language);
        TextView textView_tip_RefundOrder = (TextView) findViewById(R.id.textView_tip_RefundOrder);
        textView_tip_RefundOrder.setText(tip_RefundOrder_);
        final ConstraintLayout layout_tip_RefundOrder = (ConstraintLayout) findViewById(R.id.layout_tip_RefundOrder);
        layout_tip_RefundOrder.setVisibility(0);
        final TextView confirm_time = (TextView) findViewById(R.id.confirm_time);
        confirm_time.setText(this.time + "");
        TextView confirmButton = (TextView) findViewById(R.id.RefundOrder_confirm);
        String yedpay_pay_confirm_ = Language.getProperties_new("yedpay_pay_confirm_" + ConfigUtil.select_Language);
        confirmButton.setText(yedpay_pay_confirm_);
        confirmButton.setOnClickListener(null);
        confirmButton.setOnClickListener(new View.OnClickListener() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) throws JSONException, NumberFormatException {
                if (SmokeWaimaoRechangeDoingStatus.this.deliver_dismss != null) {
                    SmokeWaimaoRechangeDoingStatus.this.deliver_dismss.cancel();
                    SmokeWaimaoRechangeDoingStatus.this.deliver_dismss = null;
                }
                layout_tip_RefundOrder.setVisibility(8);
                SmokeWaimaoRechangeDoingStatus smokeWaimaoRechangeDoingStatus = SmokeWaimaoRechangeDoingStatus.this;
                smokeWaimaoRechangeDoingStatus.RefundOrder(smokeWaimaoRechangeDoingStatus.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
            }
        });
        this.deliver_dismss.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.14
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.14.1
                    @Override // java.lang.Runnable
                    public void run() throws JSONException {
                        int timeout = SmokeWaimaoRechangeDoingStatus.this.time;
                        confirm_time.setText(timeout + "");
                        if (SmokeWaimaoRechangeDoingStatus.this.time <= 0) {
                            layout_tip_RefundOrder.setVisibility(8);
                            if (SmokeWaimaoRechangeDoingStatus.this.context instanceof SmokeWaimaoV3Activity) {
                                ((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoSettlement.smallAccountPresentCmpl.fiserv_cancelOrder(true);
                            }
                            SmokeWaimaoRechangeDoingStatus.this.deliver_dismss_Fiserv_end(0);
                        }
                    }
                });
                SmokeWaimaoRechangeDoingStatus.access$910(SmokeWaimaoRechangeDoingStatus.this);
            }
        }, 1000L, 1000L);
    }

    public void deliver_dismss_Fiserv_end(int delay_time) {
        if (SmokeWaimaoV3Activity.instance != null) {
            SmokeWaimaoV3Activity.instance.dismissDialogLoading();
        }
        Timer timer = this.deliver_dismss;
        if (timer != null) {
            timer.cancel();
            this.deliver_dismss = null;
        }
        Timer timer2 = new Timer();
        this.deliver_dismss = timer2;
        timer2.schedule(new TimerTask() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.15
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.15.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (SmokeWaimaoRechangeDoingStatus.this.context instanceof HomeSmallActivity) {
                            ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).hideOrderCancelView();
                            ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).setOrderCancel(true);
                            if (ConfigUtil.ORDERCANCEL == 0) {
                                ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).homePageView);
                                return;
                            } else if (ConfigUtil.ORDERCANCEL == 1) {
                                ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).smallPickGoods);
                                return;
                            } else {
                                ((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((HomeSmallActivity) SmokeWaimaoRechangeDoingStatus.this.context).smallVip);
                                return;
                            }
                        }
                        if (SmokeWaimaoRechangeDoingStatus.this.context instanceof PickUpGoodsActivity) {
                            ((PickUpGoodsActivity) SmokeWaimaoRechangeDoingStatus.this.context).finish();
                        } else if (SmokeWaimaoRechangeDoingStatus.this.context instanceof SmokeWaimaoV3Activity) {
                            ((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).addContentView(((SmokeWaimaoV3Activity) SmokeWaimaoRechangeDoingStatus.this.context).waimaoHome);
                        }
                    }
                });
            }
        }, delay_time * 1000);
    }

    /* JADX WARN: Removed duplicated region for block: B:24:0x014f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void RefundOrder(int r21, final java.util.List<java.util.Map<java.lang.String, java.lang.Object>> r22) throws org.json.JSONException, java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 355
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.RefundOrder(int, java.util.List):void");
    }

    public void getData() {
        SerialPortUtil.getInstance().setOnSetMachineInfo(new SerialPortUtil.OnRecData() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.17
            @Override // android_serialport_api.SerialPortUtil.OnRecData
            public void getData(String data) {
                String cmd = data.substring(6, 8);
                if (cmd.equals(CommandUtil.COM_A3) && data.length() > 22) {
                    final String spring_status = data.substring(18, 20);
                    final String deliver_status = data.substring(20, 22);
                    SmokeWaimaoRechangeDoingStatus.this.handler.post(new Runnable() { // from class: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.17.1
                        @Override // java.lang.Runnable
                        public void run() throws JSONException, NumberFormatException, IOException {
                            String code;
                            Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "模式:" + deliver_status);
                            if (SmokeWaimaoRechangeDoingStatus.this.timer != null) {
                                SmokeWaimaoRechangeDoingStatus.this.timer.cancel();
                                SmokeWaimaoRechangeDoingStatus.this.timer = null;
                            }
                            code = (String) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get("code");
                            switch (deliver_status) {
                                case "0f":
                                    int status_code = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code = 3;
                                    }
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code));
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Stuck the goods");
                                    int box_id = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id, code, status_code);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code);
                                    String delivery_failure = Language.getProperties_new("delivery_failure_" + ConfigUtil.select_Language);
                                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, delivery_failure);
                                    Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, SmokeWaimaoRechangeDoingStatus.this.order_data.toString());
                                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver == SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                                        SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                        break;
                                    } else if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                                        SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                                        SmokeWaimaoRechangeDoingStatus.this.startTimer();
                                        break;
                                    }
                                    break;
                                case "a0":
                                    int order_number = SmokeWaimaoRechangeDoingStatus.this.goods_deliver + 1;
                                    OrderSqlEnUtil.getInstance().updateDeliverSuccess(SmokeWaimaoRechangeDoingStatus.this.context, SmokeWaimaoRechangeDoingStatus.this.order_no, order_number + "", 1);
                                    int status_code2 = 1;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code2 = 3;
                                    }
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code2));
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Successful delivery");
                                    int box_id2 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id2, code, status_code2);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code2);
                                    String delivery_success = Language.getProperties_new("delivery_success_" + ConfigUtil.select_Language);
                                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_done, delivery_success);
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("deliver_status", 1);
                                    if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver == SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                                        SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                        break;
                                    } else if (SmokeWaimaoRechangeDoingStatus.this.goods_deliver < SmokeWaimaoRechangeDoingStatus.this.order_data.size() - 1) {
                                        SmokeWaimaoRechangeDoingStatus.access$208(SmokeWaimaoRechangeDoingStatus.this);
                                        SmokeWaimaoRechangeDoingStatus.this.startTimer();
                                        break;
                                    }
                                    break;
                                case "0c":
                                    int status_code3 = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code3 = 3;
                                    }
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code3));
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "overtemperature");
                                    int box_id3 = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, box_id3, code, status_code3);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code3);
                                    SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "overtemperature");
                                    break;
                                case "0e":
                                    int status_code4 = 2;
                                    if (spring_status.equals(ChangFengCamdUtil.Camd_0F)) {
                                        status_code4 = 3;
                                    }
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", Integer.valueOf(status_code4));
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Drop test closed");
                                    int boxId = ((Integer) ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).get(GoodsData.BOX_ID)).intValue();
                                    DataUtil.updateCode(SmokeWaimaoRechangeDoingStatus.this.context, boxId, code, status_code4);
                                    GoodsDataUpdataCallBack.doCallBackMethod(code, status_code4);
                                    SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "Drop test closed");
                                    break;
                                default:
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put("floor_status", 2);
                                    ((Map) SmokeWaimaoRechangeDoingStatus.this.order_data.get(SmokeWaimaoRechangeDoingStatus.this.goods_deliver)).put(UriUtil.LOCAL_CONTENT_SCHEME, "Card goods");
                                    SmokeWaimaoRechangeDoingStatus.this.updateOrderDeliver(SmokeWaimaoRechangeDoingStatus.this.order_id, SmokeWaimaoRechangeDoingStatus.this.order_data);
                                    SmokeWaimaoRechangeDoingStatus.this.initData(R.mipmap.pic_prepare, "Shipment anomalies");
                                    break;
                            }
                        }
                    });
                }
            }
        });
    }

    /* JADX WARN: Can't wrap try/catch for region: R(33:0|2|(1:4)|5|152|6|7|(3:167|8|9)|(22:10|(15:159|12|13|155|14|15|161|16|17|(5:165|19|20|169|21)(1:27)|150|28|29|147|30)(1:173)|65|66|67|72|171|73|(5:77|78|163|79|(1:81))|88|(1:90)(1:91)|92|(4:94|(3:96|(1:178)(2:102|175)|103)|174|104)|105|(1:110)(1:109)|111|154|149|112|(3:114|(1:127)(1:126)|(3:129|(1:134)(1:133)|135)(0))(1:136)|142|143)|40|(1:42)|43|44|157|45|(4:49|(2:51|(1:53)(2:54|(1:56)))|57|(1:61))|171|73|(6:75|77|78|163|79|(0))|88|(0)(0)|92|(0)|105|(2:107|110)(0)|111|154|149|112|(0)(0)|142|143|(2:(0)|(1:172))) */
    /* JADX WARN: Can't wrap try/catch for region: R(35:0|2|(1:4)|5|152|6|7|167|8|9|(22:10|(15:159|12|13|155|14|15|161|16|17|(5:165|19|20|169|21)(1:27)|150|28|29|147|30)(1:173)|65|66|67|72|171|73|(5:77|78|163|79|(1:81))|88|(1:90)(1:91)|92|(4:94|(3:96|(1:178)(2:102|175)|103)|174|104)|105|(1:110)(1:109)|111|154|149|112|(3:114|(1:127)(1:126)|(3:129|(1:134)(1:133)|135)(0))(1:136)|142|143)|40|(1:42)|43|44|157|45|(4:49|(2:51|(1:53)(2:54|(1:56)))|57|(1:61))|171|73|(6:75|77|78|163|79|(0))|88|(0)(0)|92|(0)|105|(2:107|110)(0)|111|154|149|112|(0)(0)|142|143|(2:(0)|(1:172))) */
    /* JADX WARN: Can't wrap try/catch for region: R(7:(22:10|(15:159|12|13|155|14|15|161|16|17|(5:165|19|20|169|21)(1:27)|150|28|29|147|30)(1:173)|65|66|67|72|171|73|(5:77|78|163|79|(1:81))|88|(1:90)(1:91)|92|(4:94|(3:96|(1:178)(2:102|175)|103)|174|104)|105|(1:110)(1:109)|111|154|149|112|(3:114|(1:127)(1:126)|(3:129|(1:134)(1:133)|135)(0))(1:136)|142|143)|154|149|112|(0)(0)|142|143) */
    /* JADX WARN: Code restructure failed: missing block: B:140:0x040e, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:141:0x040f, code lost:
    
        r0.printStackTrace();
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:0x01a0, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Code restructure failed: missing block: B:86:0x0202, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:87:0x0203, code lost:
    
        r0.printStackTrace();
     */
    /* JADX WARN: Removed duplicated region for block: B:107:0x0293  */
    /* JADX WARN: Removed duplicated region for block: B:110:0x029b  */
    /* JADX WARN: Removed duplicated region for block: B:114:0x0314 A[Catch: all -> 0x040c, Exception -> 0x040e, TryCatch #1 {Exception -> 0x040e, blocks: (B:112:0x0308, B:114:0x0314, B:116:0x0339, B:118:0x0343, B:120:0x034d, B:122:0x0357, B:124:0x0361, B:129:0x036f, B:131:0x0375, B:133:0x037f, B:134:0x0400, B:136:0x0407), top: B:149:0x0308, outer: #4 }] */
    /* JADX WARN: Removed duplicated region for block: B:134:0x0400 A[Catch: all -> 0x040c, Exception -> 0x040e, TryCatch #1 {Exception -> 0x040e, blocks: (B:112:0x0308, B:114:0x0314, B:116:0x0339, B:118:0x0343, B:120:0x034d, B:122:0x0357, B:124:0x0361, B:129:0x036f, B:131:0x0375, B:133:0x037f, B:134:0x0400, B:136:0x0407), top: B:149:0x0308, outer: #4 }] */
    /* JADX WARN: Removed duplicated region for block: B:136:0x0407 A[Catch: all -> 0x040c, Exception -> 0x040e, TRY_LEAVE, TryCatch #1 {Exception -> 0x040e, blocks: (B:112:0x0308, B:114:0x0314, B:116:0x0339, B:118:0x0343, B:120:0x034d, B:122:0x0357, B:124:0x0361, B:129:0x036f, B:131:0x0375, B:133:0x037f, B:134:0x0400, B:136:0x0407), top: B:149:0x0308, outer: #4 }] */
    /* JADX WARN: Removed duplicated region for block: B:75:0x01d6  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x01f3 A[Catch: Exception -> 0x01fd, TRY_LEAVE, TryCatch #9 {Exception -> 0x01fd, blocks: (B:79:0x01e1, B:81:0x01f3), top: B:163:0x01e1, outer: #13 }] */
    /* JADX WARN: Removed duplicated region for block: B:90:0x022b  */
    /* JADX WARN: Removed duplicated region for block: B:91:0x0240  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x0247  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void updateOrderDeliver(int r26, final java.util.List<java.util.Map<java.lang.String, java.lang.Object>> r27) throws org.json.JSONException, java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 1053
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: en.openvem.standardv2.module.waimaov3_smoke.SmokeWaimaoRechangeDoingStatus.updateOrderDeliver(int, java.util.List):void");
    }

    /* loaded from: classes3.dex */
    public class RefundSignOn extends AsyncTask<Void, Void, String> {
        final String order_n;

        public RefundSignOn() {
            this.order_n = SmokeWaimaoRechangeDoingStatus.this.order_no;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... voids) throws Resources.NotFoundException, NoSuchAlgorithmException, IOException {
            StringBuilder sb;
            String strSubstring;
            Map<String, String> requestMap = new HashMap<>();
            String dateString = DateFormat.format("yyyyMMddhhmmss", new Date()).toString();
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", "Refund");
            DataSql dataSql = new DataSql(SmokeWaimaoRechangeDoingStatus.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String deal_password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_REFUND_PASSWORD, IntellaConfig.INTELLA_REFUND_PASSWORD);
            dataSql.Close();
            requestMap.put("MchId", account);
            String trade_key = IntellaConfig.getSHA256(deal_password);
            String refundKey = IntellaConfig.getSHA256(password);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("CreateTime", dateString);
            if (this.order_n.length() >= 18) {
                sb = new StringBuilder();
                sb.append("RF");
                strSubstring = this.order_n.substring(0, 18);
            } else {
                sb = new StringBuilder();
                sb.append("RF");
                strSubstring = this.order_n;
            }
            sb.append(strSubstring);
            String storeRefundNo = sb.toString();
            requestMap.put("StoreRefundNo", storeRefundNo);
            requestMap.put("StoreOrderNo", this.order_n);
            requestMap.put("DeviceInfo", "skb0001");
            requestMap.put("RefundKey", refundKey);
            int price = (int) Double.parseDouble(SmokeWaimaoRechangeDoingStatus.this.totalprice);
            requestMap.put("RefundFee", price + "");
            requestMap.put("RefundedMsg", "出货失败");
            Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "RefundSignOn:" + requestMap.toString());
            LogToFile.d(LogToFile.LOG_COM, "RefundSignOn :" + requestMap.toString(), "uri");
            try {
                InputStream rsaPubKeyStream = SmokeWaimaoRechangeDoingStatus.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    String strDoRequest = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                    if (rsaPubKeyStream != null) {
                        rsaPubKeyStream.close();
                    }
                    return strDoRequest;
                } finally {
                }
            } catch (Exception e) {
                return "";
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String s) {
            Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "RefundSignOn:" + s);
        }
    }

    /* loaded from: classes3.dex */
    public class RefundDeviceId extends AsyncTask<Void, Void, String> {
        final String order_n;

        public RefundDeviceId() {
            this.order_n = SmokeWaimaoRechangeDoingStatus.this.order_no;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Void... voids) throws Resources.NotFoundException, NoSuchAlgorithmException, IOException {
            Map<String, String> requestMap = new HashMap<>();
            String dateString = DateFormat.format("yyyyMMddhhmmss", new Date()).toString();
            requestMap.put("Method", "00000");
            requestMap.put("ServiceType", "Refund");
            DataSql dataSql = new DataSql(SmokeWaimaoRechangeDoingStatus.this.context);
            String account = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_ACCOUNT, IntellaConfig.INTELLA_ACCOUNT);
            String deal_password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_DEAL_PASSWORD, IntellaConfig.INTELLA_DEAL_PASSWORD);
            String password = dataSql.getConfigValue(IntellaConfig.SQL_INTELLA_REFUND_PASSWORD, IntellaConfig.INTELLA_REFUND_PASSWORD);
            String deviceId = IntellaConfig.INTELLA_DEVICE_ID;
            String deviceId2 = dataSql.getConfigValue(ConfigUtil.SQL_INTELLA_MACHINE_NO, IntellaConfig.INTELLA_DEVICE_ID);
            dataSql.Close();
            requestMap.put("MchId", account);
            String trade_key = IntellaConfig.getSHA256(deal_password);
            String refundKey = IntellaConfig.getSHA256(password);
            requestMap.put("TradeKey", trade_key);
            requestMap.put("CreateTime", dateString);
            requestMap.put("StoreOrderNo", this.order_n);
            if (!TextUtils.isEmpty(deviceId2)) {
                deviceId = deviceId2;
            }
            requestMap.put("DeviceId", deviceId);
            requestMap.put("RefundKey", refundKey);
            requestMap.put("Retry", ConfigUtil.WX_FACE_YONG_UNKNOW);
            int price = (int) Double.parseDouble(SmokeWaimaoRechangeDoingStatus.this.totalprice);
            requestMap.put("Amount", price + "");
            Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "RefundDeviceId:" + requestMap.toString());
            LogToFile.d(LogToFile.LOG_COM, "RefundDeviceId :" + requestMap.toString(), "uri");
            try {
                InputStream rsaPubKeyStream = SmokeWaimaoRechangeDoingStatus.this.context.getResources().openRawResource(R.raw.stage_pub);
                try {
                    String strDoRequest = Utility.doRequest(IntellaConfig.INTELLA_URL, rsaPubKeyStream, requestMap);
                    if (rsaPubKeyStream != null) {
                        rsaPubKeyStream.close();
                    }
                    return strDoRequest;
                } finally {
                }
            } catch (Exception e) {
                return "";
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String s) {
            Log.e(SmokeWaimaoRechangeDoingStatus.this.TAG, "RefundSignOn:" + s);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MdbZero m) {
        try {
            PostUtil.cash_return(this.order_no, m.getTotalCash_amount(), m.getPay_cash(), m.getCash());
            deliver_dismss();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
