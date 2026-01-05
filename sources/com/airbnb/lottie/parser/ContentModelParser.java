package com.airbnb.lottie.parser;

import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.model.content.ContentModel;
import com.airbnb.lottie.parser.moshi.JsonReader;
import com.airbnb.lottie.utils.Logger;
import en.openvem.standardv2.R2;
import en.openvem.standardv2.config.ConfigUtil;
import java.io.IOException;
import org.apache.http.message.TokenParser;

/* loaded from: classes2.dex */
class ContentModelParser {
    private static final JsonReader.Options NAMES = JsonReader.Options.of("ty", "d");

    private ContentModelParser() {
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    static ContentModel parse(JsonReader reader, LottieComposition composition) throws IOException {
        String type = null;
        reader.beginObject();
        int d = 2;
        while (true) {
            if (reader.hasNext()) {
                switch (reader.selectName(NAMES)) {
                    case 0:
                        type = reader.nextString();
                        break;
                    case 1:
                        d = reader.nextInt();
                        continue;
                    default:
                        reader.skipName();
                        reader.skipValue();
                        continue;
                }
            }
        }
        if (type == null) {
            return null;
        }
        ContentModel model = null;
        char c = 65535;
        switch (type.hashCode()) {
            case R2.id.top_shopping /* 3239 */:
                if (type.equals(ConfigUtil.LANGUAGE_EL)) {
                    c = 7;
                    break;
                }
                break;
            case R2.id.tv_1 /* 3270 */:
                if (type.equals("fl")) {
                    c = 3;
                    break;
                }
                break;
            case R2.id.tv_home_small_goods_name /* 3295 */:
                if (type.equals("gf")) {
                    c = 4;
                    break;
                }
                break;
            case R2.id.tv_null_home_buttom_top /* 3307 */:
                if (type.equals("gr")) {
                    c = 0;
                    break;
                }
                break;
            case R2.id.tv_null_left /* 3308 */:
                if (type.equals("gs")) {
                    c = 2;
                    break;
                }
                break;
            case R2.id.waimao_pick_up_goods_0 /* 3488 */:
                if (type.equals("mm")) {
                    c = 11;
                    break;
                }
                break;
            case R2.integer.app_bar_elevation_anim_duration /* 3633 */:
                if (type.equals("rc")) {
                    c = '\b';
                    break;
                }
                break;
            case R2.integer.bottom_sheet_slide_duration /* 3634 */:
                if (type.equals("rd")) {
                    c = TokenParser.CR;
                    break;
                }
                break;
            case R2.layout.abc_action_bar_title_item /* 3646 */:
                if (type.equals("rp")) {
                    c = '\f';
                    break;
                }
                break;
            case R2.layout.abc_screen_toolbar /* 3669 */:
                if (type.equals("sh")) {
                    c = 6;
                    break;
                }
                break;
            case R2.layout.account_vip_recharge /* 3679 */:
                if (type.equals("sr")) {
                    c = '\n';
                    break;
                }
                break;
            case R2.layout.account_warn_one /* 3681 */:
                if (type.equals("st")) {
                    c = 1;
                    break;
                }
                break;
            case R2.layout.activity_item_set_pay /* 3705 */:
                if (type.equals("tm")) {
                    c = '\t';
                    break;
                }
                break;
            case R2.layout.activity_machine_test /* 3710 */:
                if (type.equals("tr")) {
                    c = 5;
                    break;
                }
                break;
        }
        switch (c) {
            case 0:
                model = ShapeGroupParser.parse(reader, composition);
                break;
            case 1:
                model = ShapeStrokeParser.parse(reader, composition);
                break;
            case 2:
                model = GradientStrokeParser.parse(reader, composition);
                break;
            case 3:
                model = ShapeFillParser.parse(reader, composition);
                break;
            case 4:
                model = GradientFillParser.parse(reader, composition);
                break;
            case 5:
                model = AnimatableTransformParser.parse(reader, composition);
                break;
            case 6:
                model = ShapePathParser.parse(reader, composition);
                break;
            case 7:
                model = CircleShapeParser.parse(reader, composition, d);
                break;
            case '\b':
                model = RectangleShapeParser.parse(reader, composition);
                break;
            case '\t':
                model = ShapeTrimPathParser.parse(reader, composition);
                break;
            case '\n':
                model = PolystarShapeParser.parse(reader, composition, d);
                break;
            case 11:
                model = MergePathsParser.parse(reader);
                composition.addWarning("Animation contains merge paths. Merge paths are only supported on KitKat+ and must be manually enabled by calling enableMergePathsForKitKatAndAbove().");
                break;
            case '\f':
                model = RepeaterParser.parse(reader, composition);
                break;
            case '\r':
                model = RoundedCornersParser.parse(reader, composition);
                break;
            default:
                Logger.warning("Unknown shape type " + type);
                break;
        }
        while (reader.hasNext()) {
            reader.skipValue();
        }
        reader.endObject();
        return model;
    }
}
