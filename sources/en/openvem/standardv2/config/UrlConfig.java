package en.openvem.standardv2.config;

import lisense.ron.lisense.ApiOption;

/* loaded from: classes3.dex */
public class UrlConfig {
    public static final String ACTIVATE_V2 = "/v2/machine/install/activate?machine_no=";
    public static final String APP_EXCEPTION_LOG = "/v1/machine/appExceptionLog";
    public static final String APP_LASTED_VERSION = "/v2/appLastedVersion";
    public static final String APP_VERSION = "/v1/machine/appVersion";
    public static final String BATCH_ORDER = "/v1/batchOrder";
    public static final String CANCEL_ORDER = "/v1/cancelOrder";
    public static final String CANCEL_ORDER_SMARTVEND = "/api/app/v1/cancelOrder";
    public static final String CASH_RETURN = "/payment/cash_return";
    public static final String CHANGE_FLOOR = "/v1/machine/changeFloor";
    public static final String CLEAR_FLOOR_FAULT = "/v1/machine/clearFloorFault";
    public static final String CREATE_RECHARGE = "/v1/createRecharge";
    public static final String DO_FLB_PAY = "/payment/doPay";
    public static final String DO_PAY = "/payment/doPay";
    public static final String FAULT_STATUS = "/v2/faultStatus";
    public static final String GET_BACKGROUND = "/v2/getBackground";
    public static final String GET_BACK_GROUND = "/v3/getBackground";
    public static final String GET_BALANCE = "/v1/user/getBalance?mobile=";
    public static final String GET_BANNER = "/v2/getBanner";
    public static final String GET_COMMAND_LIST = "/v1/getCommandList";
    public static final String GET_CUSTOMER_SERVICE_INFO = "/v2/getCustomerServiceInfo";
    public static final String GET_FLOOR_TYPE_LIST = "/v2/machine/getFloorTypeList";
    public static final String GET_Floor_LIST = "/v2/machine/getFloorList?machine_no=";
    public static final String GET_GOODS_CATEGORY_LIST = "/v1/goods/getCategoryList";
    public static final String GET_GOODS_CATEGORY_LIST_v2 = "/v2/goods/getCategoryList";
    public static final String GET_GOODS_LIST = "/v1/goods/getGoodsList";
    public static final String GET_INFO_MACHINE_NO = "/v1/machine/getInfoByMachineNo?machine_no=";
    public static final String GET_NETWORK_SPEED_FILE = "/v2/getNetworkSpeedFile";
    public static final String GET_RECHARGE = "/v1/getRecharge";
    public static final String GET_V2_AD = "/v2/getSleepAd";
    public static final String GET_WX_PAY_FACE_ICON = "/v2/payment/getwxpayFaceIcon";
    public static final String GET_YOTI_RESULT = "/yoti/result?key=";
    public static final String GET_YOTI_STATUS = "/yoti/status";
    public static final String GET_YOTI_URL = "/yoti/url";
    public static final String GOODS_PRICE_UPDATE = "/v1/machine/updateGoodsPrice";
    public static final String GetRefundOrderStatus = "/v1/getRefundOrderStatus";
    public static final String HG_ORC = "/hg/orc";
    public static final String IMAGE_URL = getUrl();
    public static final String INSTALL = "/v1/machine/install";
    public static final String INSTALL_COMPLETE = "/v2/machine/install/complete";
    public static final String INSTALL_SURE = "/v2/machine/install/shipping";
    public static final String INSTALL_V2 = "/v2/machine/install";
    public static final String LOGIN = "/v1/auth/login";
    public static final String MACHINE_ERROR = "/v1/machine/machineError";
    public static final String MEMBER = "/v1/member";
    public static final String ONE_KEY_FULL = "/v1/machine/oneKeyFull";
    public static final String ORDER_CREATE = "/v1/createOrder";
    public static final String ORDER_PAY_STATUS = "/v1/getOrderPayStatus?order_id=";
    public static final String PAY_URL;
    public static final String PICKUP_CODE = "/v1/pickup?pickup_code=";
    public static final String PICK_UP = "/v1/pickup";
    public static final String PLAY_COUNT = "/v2/sleepAd/playCount";
    public static final String RECHARGE_PAY_STATUS = "/v1/rechargeOrderStatus?order_id=";
    public static final String REGISTER = "/v1/user/register";
    public static final String RESTORE_INSTALL = "/v2/machine/restoreInstall";
    public static final String RefundOrder = "/v1/refundOrder";
    public static final String SCAN2PAY_CONFIG = "/v2/payment/getScan2payConfig";
    public static final String SEND_SMS = "/v1/common/sendSms";
    public static final String STOCK_UPDATE = "/v1/machine/updateStock";
    public static final String TEMP_LATE_LIST = "/v1/machine/getTemplateList";
    public static final String UPDATE_FLOOR_STATUS = "/v1/machine/updateFloorStatus";
    public static final String UPDATE_INFO = "/v1/machine/updateInfo";
    public static final String UPDATE_ORDER_BLIND_DELIVER = "/v1/order/blindOrderDeliver";
    public static final String UPDATE_ORDER_DELIVER = "/v1/order/updateOrderDeliver";
    public static final String UPDATE_STOCK = "/v2/machine/updateStock";
    public static final String UPDATE_TEMPERATURE = "/v1/machine/updateTemperature";
    public static final String URL;
    public static final String USE_COUPON_CODE = "/v1/useCouponCode";
    public static final String VOLUME_UPDATE = "/v1/machine/updateVolume";
    public static final String WE_CHAT_QRCODE = "/v2/machine/wechatQrcode";
    public static final String WX_PAY_FACE = "/payment/wxpayFace";
    public static final String YEDPAY_CONFIG = "/v2/payment/getYedPayConfig";
    public static final String YEDPAY_URL_HEALTH_CHECK = "/health";
    public static final String YEDPAY_URL_PAYMENTS = "/payments";
    public static final String YEDPAY_URL_PAYMENTS_CANCEL = "/payment/cancel";
    public static final String YEDPAY_URL_PRINT = "/print?type=customer";
    public static final String YEDPAY_URL_REFUND = "https://api-staging.yedpay.com/v1/transactions/";
    public static final String YEDPAY_URL_TRANSACTIONS = "/transactions";
    public static final String YEDPAY_URL_refund = "/refund";
    public static final int imageId = 2131558523;

    public static String getUrl() {
        ApiOption.URL = "https://api.zhongdacloud.com/";
        return ApiOption.URL;
    }

    static {
        String str = getUrl() + "api";
        PAY_URL = str;
        URL = str + "/app";
    }
}
