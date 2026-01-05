package en.openvem.standardv2.presenter;

import android.content.Context;
import android.content.res.Resources;
import en.openvem.standardv2.ui.SmallVipView;
import en.openvem.standardv3.R;

/* loaded from: classes3.dex */
public class SmallVipPresentCmpl {
    private SmallVipView smallVipView;
    private String resultText = "";
    private int consor = 2;

    public SmallVipPresentCmpl(SmallVipView smallVipView) {
        this.smallVipView = smallVipView;
    }

    public void addNumber(int num) {
        switch (this.consor) {
            case 0:
                if (this.resultText.length() < 11) {
                    String str = this.resultText + num;
                    this.resultText = str;
                    this.smallVipView.setEdit_Vip_Registered_Phonenumber(str);
                    break;
                } else {
                    this.smallVipView.showToast("The cell phone number cannot exceed 11 digits");
                    break;
                }
            case 1:
                if (this.resultText.length() < 6) {
                    String str2 = this.resultText + num;
                    this.resultText = str2;
                    this.smallVipView.setEdit_Vip_Registered_Verification_Code(str2);
                    break;
                } else {
                    this.smallVipView.showToast("Captcha cannot exceed 6 digits");
                    break;
                }
            case 2:
                String str3 = this.resultText + num;
                this.resultText = str3;
                this.smallVipView.setEdit_Vip_Recharged_Phonenumber(str3);
                break;
        }
    }

    public void clearTextData() {
        this.resultText = "";
    }

    public void vip_Registered_Code_OnTouch(String msg) {
        this.resultText = msg;
        this.smallVipView.show_Edit_Vip_Registered_Verification_Code();
        this.consor = 1;
    }

    public void vip_Recharged_Phonenumber_OnTouch(String msg) {
        this.resultText = msg;
        this.smallVipView.show_Edit_Vip_Recharged_Phonenumber();
        this.consor = 2;
    }

    public void vip_Registered_Phonenumber_OnTouch(String msg) {
        this.resultText = msg;
        this.smallVipView.show_Edit_Vip_Registered_Phonenumber();
        this.consor = 0;
    }

    public void backSpoace(Context context) throws Resources.NotFoundException {
        if (this.resultText.length() > 0) {
            String str = this.resultText;
            this.resultText = str.substring(0, str.length() - 1);
        }
        switch (this.consor) {
            case 0:
                if (this.resultText.length() >= 1) {
                    this.smallVipView.setEdit_Vip_Registered_Phonenumber(this.resultText);
                    break;
                } else {
                    String msg = context.getResources().getString(R.string.phonenumber_input);
                    this.smallVipView.setEdit_Vip_Registered_Phonenumber(msg);
                    break;
                }
            case 1:
                if (this.resultText.length() >= 1) {
                    this.smallVipView.setEdit_Vip_Registered_Verification_Code(this.resultText);
                    break;
                } else {
                    String msg2 = context.getResources().getString(R.string.verification_code_input);
                    this.smallVipView.setEdit_Vip_Registered_Verification_Code(msg2);
                    break;
                }
            case 2:
                if (this.resultText.length() >= 1) {
                    this.smallVipView.setEdit_Vip_Recharged_Phonenumber(this.resultText);
                    break;
                } else {
                    String msg3 = context.getResources().getString(R.string.phonenumber_card_input);
                    this.smallVipView.setEdit_Vip_Recharged_Phonenumber(msg3);
                    break;
                }
        }
    }
}
