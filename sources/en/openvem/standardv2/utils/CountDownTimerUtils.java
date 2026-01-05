package en.openvem.standardv2.utils;

import android.os.CountDownTimer;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class CountDownTimerUtils extends CountDownTimer {
    private TextView mTextView;

    public CountDownTimerUtils(TextView textView, long millisInFuture, long countDownInterval) {
        super(millisInFuture, countDownInterval);
        this.mTextView = textView;
    }

    @Override // android.os.CountDownTimer
    public void onTick(long millisUntilFinished) {
        this.mTextView.setClickable(false);
        this.mTextView.setText("Resend after " + (millisUntilFinished / 1000) + " seconds");
        this.mTextView.setBackgroundResource(R.drawable.vip_get_shape_one);
        SpannableString spannableString = new SpannableString(this.mTextView.getText().toString());
        ForegroundColorSpan span = new ForegroundColorSpan(SupportMenu.CATEGORY_MASK);
        spannableString.setSpan(span, 0, 2, 17);
        this.mTextView.setText(spannableString);
    }

    @Override // android.os.CountDownTimer
    public void onFinish() {
        this.mTextView.setText("Get verification code");
        this.mTextView.setClickable(true);
        this.mTextView.setBackgroundResource(R.drawable.roundcorner_2);
    }

    public void setmTextView(String text) {
        this.mTextView.setText(text);
    }
}
