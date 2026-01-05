package com.google.zxing.oned;

import com.google.zxing.client.result.ExpandedProductParsedResult;
import en.openvem.standardv2.R2;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
final class EANManufacturerOrgSupport {
    private final List<int[]> ranges = new ArrayList();
    private final List<String> countryIdentifiers = new ArrayList();

    EANManufacturerOrgSupport() {
    }

    String lookupCountryIdentifier(String productCode) throws NumberFormatException {
        int[] range;
        int start;
        initIfNeeded();
        int prefix = Integer.parseInt(productCode.substring(0, 3));
        int max = this.ranges.size();
        for (int i = 0; i < max && prefix >= (start = (range = this.ranges.get(i))[0]); i++) {
            int end = range.length == 1 ? start : range[1];
            if (prefix <= end) {
                return this.countryIdentifiers.get(i);
            }
        }
        return null;
    }

    private void add(int[] range, String id) {
        this.ranges.add(range);
        this.countryIdentifiers.add(id);
    }

    private synchronized void initIfNeeded() {
        if (this.ranges.isEmpty()) {
            add(new int[]{0, 19}, "US/CA");
            add(new int[]{30, 39}, "US");
            add(new int[]{60, R2.attr.borderWidth}, "US/CA");
            add(new int[]{300, R2.attr.font}, "FR");
            add(new int[]{R2.attr.fontFamily}, "BG");
            add(new int[]{R2.attr.fontProviderFetchStrategy}, "SI");
            add(new int[]{R2.attr.fontProviderPackage}, "HR");
            add(new int[]{R2.attr.fontProviderSystemFontFamily}, "BA");
            add(new int[]{400, R2.attr.itemHorizontalPadding}, "DE");
            add(new int[]{R2.attr.itemTextColor, R2.attr.layoutDuringTransition}, "JP");
            add(new int[]{R2.attr.layoutManager, R2.attr.layout_constraintBaseline_creator}, "RU");
            add(new int[]{R2.attr.layout_constraintBottom_creator}, "TW");
            add(new int[]{R2.attr.layout_constraintCircle}, "EE");
            add(new int[]{R2.attr.layout_constraintCircleAngle}, "LV");
            add(new int[]{R2.attr.layout_constraintCircleRadius}, "AZ");
            add(new int[]{R2.attr.layout_constraintDimensionRatio}, "LT");
            add(new int[]{R2.attr.layout_constraintEnd_toEndOf}, "UZ");
            add(new int[]{R2.attr.layout_constraintEnd_toStartOf}, "LK");
            add(new int[]{R2.attr.layout_constraintGuide_begin}, "PH");
            add(new int[]{R2.attr.layout_constraintGuide_end}, "BY");
            add(new int[]{R2.attr.layout_constraintGuide_percent}, "UA");
            add(new int[]{R2.attr.layout_constraintHeight_max}, "MD");
            add(new int[]{R2.attr.layout_constraintHeight_min}, "AM");
            add(new int[]{R2.attr.layout_constraintHeight_percent}, "GE");
            add(new int[]{R2.attr.layout_constraintHorizontal_bias}, "KZ");
            add(new int[]{R2.attr.layout_constraintHorizontal_weight}, "HK");
            add(new int[]{R2.attr.layout_constraintLeft_creator, R2.attr.layout_constraintTop_creator}, "JP");
            add(new int[]{500, R2.attr.layout_dodgeInsetEdges}, "GB");
            add(new int[]{R2.attr.layout_goneMarginTop}, "GR");
            add(new int[]{R2.attr.layout_order}, ExpandedProductParsedResult.POUND);
            add(new int[]{R2.attr.layout_scrollFlags}, "CY");
            add(new int[]{R2.attr.layout_wrapBefore}, "MK");
            add(new int[]{R2.attr.left_tv_visible}, "MT");
            add(new int[]{R2.attr.lineSpacing}, "IE");
            add(new int[]{R2.attr.listChoiceBackgroundIndicator, R2.attr.listPreferredItemHeightLarge}, "BE/LU");
            add(new int[]{R2.attr.lottie_clipToCompositionBounds}, "PT");
            add(new int[]{R2.attr.lottie_rawRes}, "IS");
            add(new int[]{R2.attr.lottie_renderMode, R2.attr.maxActionInlineWidth}, "DK");
            add(new int[]{R2.attr.minWidth}, "PL");
            add(new int[]{R2.attr.mk_type}, "RO");
            add(new int[]{R2.attr.mock_showDiagonals}, "HU");
            add(new int[]{600, R2.attr.motionDebug}, "ZA");
            add(new int[]{R2.attr.motionPathRotate}, "GH");
            add(new int[]{R2.attr.motion_triggerOnCollision}, "BH");
            add(new int[]{R2.attr.moveWhenScrollAtTop}, "MU");
            add(new int[]{R2.attr.ms_background_color}, "MA");
            add(new int[]{R2.attr.ms_text_color}, "DZ");
            add(new int[]{R2.attr.navigationIcon}, "KE");
            add(new int[]{R2.attr.navigationViewStyle}, "CI");
            add(new int[]{R2.attr.nestedScrollFlags}, "TN");
            add(new int[]{R2.attr.onCross}, "SY");
            add(new int[]{R2.attr.onHide}, "EG");
            add(new int[]{R2.attr.onPositiveCross}, "LY");
            add(new int[]{R2.attr.onShow}, "JO");
            add(new int[]{R2.attr.onTouchUp}, "IR");
            add(new int[]{R2.attr.outerStrokeWidth}, "KW");
            add(new int[]{R2.attr.overlapAnchor}, "SA");
            add(new int[]{R2.attr.overlay}, "AE");
            add(new int[]{R2.attr.passwordToggleEnabled, R2.attr.percentY}, "FI");
            add(new int[]{R2.attr.pv_text_anim_time, R2.attr.ratingBarStyle}, "CN");
            add(new int[]{700, R2.attr.reverseLayout}, "NO");
            add(new int[]{R2.attr.scrimAnimationDuration}, "IL");
            add(new int[]{R2.attr.scrimBackground, R2.attr.searchIcon}, "SE");
            add(new int[]{R2.attr.searchViewStyle}, "GT");
            add(new int[]{R2.attr.seekBarStyle}, "SV");
            add(new int[]{R2.attr.selectableItemBackground}, "HN");
            add(new int[]{R2.attr.selectableItemBackgroundBorderless}, "NI");
            add(new int[]{R2.attr.shadowSpace}, "CR");
            add(new int[]{R2.attr.showAsAction}, "PA");
            add(new int[]{R2.attr.showDivider}, "DO");
            add(new int[]{R2.attr.showMotionSpec}, "MX");
            add(new int[]{R2.attr.show_buffering, R2.attr.show_shuffle_button}, "CA");
            add(new int[]{R2.attr.singleLine}, "VE");
            add(new int[]{R2.attr.singleSelection, R2.attr.snackbarButtonStyle}, "CH");
            add(new int[]{R2.attr.snackbarStyle}, "CO");
            add(new int[]{R2.attr.spinnerDropDownItemStyle}, "UY");
            add(new int[]{R2.attr.splitTrack}, "PE");
            add(new int[]{R2.attr.stackFromEnd}, "BO");
            add(new int[]{R2.attr.startDelay}, "AR");
            add(new int[]{R2.attr.state_above_anchor}, "CL");
            add(new int[]{R2.attr.state_lifted}, "PY");
            add(new int[]{R2.attr.statusBarBackground}, "PE");
            add(new int[]{R2.attr.statusBarScrim}, "EC");
            add(new int[]{R2.attr.subMenuArrow, R2.attr.submitBackground}, "BR");
            add(new int[]{800, R2.attr.telltales_velocityMode}, "IT");
            add(new int[]{R2.attr.textAllCaps, R2.attr.textAppearanceHeadline5}, "ES");
            add(new int[]{R2.attr.textAppearanceHeadline6}, "CU");
            add(new int[]{R2.attr.textAppearanceSearchResultTitle}, "SK");
            add(new int[]{R2.attr.textAppearanceSmallPopupMenu}, "CZ");
            add(new int[]{R2.attr.textAppearanceSubtitle1}, "YU");
            add(new int[]{R2.attr.textInputStyle}, "MN");
            add(new int[]{R2.attr.textStartPadding}, "KP");
            add(new int[]{R2.attr.theme, R2.attr.thickness}, "TR");
            add(new int[]{R2.attr.thumbTextPadding, R2.attr.title}, "NL");
            add(new int[]{R2.attr.titleEnabled}, "KR");
            add(new int[]{R2.attr.titleMarginTop}, "TH");
            add(new int[]{R2.attr.titleTextColor}, "SG");
            add(new int[]{R2.attr.title_background}, "IN");
            add(new int[]{R2.attr.title_textcolor}, "VN");
            add(new int[]{R2.attr.toScene}, "PK");
            add(new int[]{R2.attr.toolbarStyle}, "ID");
            add(new int[]{900, R2.attr.triggerSlack}, "AT");
            add(new int[]{R2.attr.warmth, R2.attr.windowFixedHeightMajor}, "AU");
            add(new int[]{R2.attr.windowFixedHeightMinor, R2.color.abc_background_cache_hint_selector_material_dark}, "AZ");
            add(new int[]{R2.color.abc_decor_view_status_guard_light}, "MY");
            add(new int[]{R2.color.abc_primary_text_disable_only_material_dark}, "MO");
        }
    }
}
