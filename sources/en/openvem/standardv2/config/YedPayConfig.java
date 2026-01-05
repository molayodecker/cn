package en.openvem.standardv2.config;

/* loaded from: classes3.dex */
public class YedPayConfig {
    public static final String PAY_MANT_STATUS_APPROVED = "approved";
    public static final String PAY_MANT_STATUS_APPROVED_MSG = "Transaction is authorized, merchant can perform subsequent capture or reverse.";
    public static final String PAY_MANT_STATUS_CANCELLED = "cancelled";
    public static final String PAY_MANT_STATUS_CANCELLED_MSG = "The transaction is canceled by gateway or is timeout.";
    public static final String PAY_MANT_STATUS_CANCELLED_SETTLEMENT = "cancelled_settlement";
    public static final String PAY_MANT_STATUS_CANCELLED_SETTLEMENT_MSG = "The settlement request is rejected.";
    public static final String PAY_MANT_STATUS_CAPTURED = "captured";
    public static final String PAY_MANT_STATUS_CAPTURED_MSG = "Transaction is captured.";
    public static final String PAY_MANT_STATUS_CARD_DECISION = "pending_card_decision";
    public static final String PAY_MANT_STATUS_CARD_DECISION_MSG = "Transaction was created successfully, and the system is waiting the final decision from terminal.";
    public static final String PAY_MANT_STATUS_FAILED = "failed";
    public static final String PAY_MANT_STATUS_FAILED_MSG = "Transaction cannot be processed.";
    public static final String PAY_MANT_STATUS_PAID = "paid";
    public static final String PAY_MANT_STATUS_PAID_MSG = "The transaction is paid.";
    public static final String PAY_MANT_STATUS_PENDING = "pending";
    public static final String PAY_MANT_STATUS_PENDING_MSG = "The transaction is created and await response from gateway.";
    public static final String PAY_MANT_STATUS_PENDING_REFUNDED = "pending_refund";
    public static final String PAY_MANT_STATUS_PENDING_REFUNDED_MSG = "A refund request has been sent to gateway and await the response from gateway.";
    public static final String PAY_MANT_STATUS_PENDING_SETTLEMENT = "pending_settlement";
    public static final String PAY_MANT_STATUS_PENDING_SETTLEMENT_MSG = "The settlement request is pending.";
    public static final String PAY_MANT_STATUS_PRECREATED = "precreated";
    public static final String PAY_MANT_STATUS_PRECREATED_MSG = "Transaction is pre-created and await for payment.";
    public static final String PAY_MANT_STATUS_PROCESSING = "processing";
    public static final String PAY_MANT_STATUS_PROCESSING_MSG = "Not currently in use.";
    public static final String PAY_MANT_STATUS_REFUNDED = "refunded";
    public static final String PAY_MANT_STATUS_REFUNDED_MSG = "The transaction is refunded by merchant.";
    public static final String PAY_MANT_STATUS_REQUESTED = "settlement_requested";
    public static final String PAY_MANT_STATUS_REQUESTED_MSG = "The settlement request is generated.";
    public static final String PAY_MANT_STATUS_REVERSAL = "reversal";
    public static final String PAY_MANT_STATUS_REVERSAL_MSG = "Transaction is reversed.";
    public static final String PAY_MANT_STATUS_REVERSE_SETTLEMENT = "reverse_settlement";
    public static final String PAY_MANT_STATUS_REVERSE_SETTLEMENT_MSG = "The settlement request is generated but reversed by merchant.";
    public static final String PAY_MANT_STATUS_SETTLED = "settled";
    public static final String PAY_MANT_STATUS_SETTLED_MSG = "The settlement request is completed.";
    public static final String PAY_MANT_STATUS_SETTLEMENT = "in_progress_settlement";
    public static final String PAY_MANT_STATUS_SETTLEMENT_MSG = "The settlement is being processed.";
    public static final String PAY_MANT_STATUS_VOID = "void";
    public static final String PAY_MANT_STATUS_VOIDING = "voiding";
    public static final String PAY_MANT_STATUS_VOIDING_MSG = "A request was sent to gateway, but no response was received. The transaction will be voided as soon as possible.";
    public static final String PAY_MANT_STATUS_VOID_MSG = "Transaction is voided.";
    public static final String SQL_YedPay_Api_Key = "yedpay_api_key";
}
