package com.airbnb.lottie.parser;

import com.airbnb.lottie.LottieComposition;
import com.airbnb.lottie.model.animatable.AnimatableColorValue;
import com.airbnb.lottie.model.animatable.AnimatableFloatValue;
import com.airbnb.lottie.parser.moshi.JsonReader;
import java.io.IOException;

/* loaded from: classes2.dex */
public class DropShadowEffectParser {
    private static final JsonReader.Options DROP_SHADOW_EFFECT_NAMES = JsonReader.Options.of("ef");
    private static final JsonReader.Options INNER_EFFECT_NAMES = JsonReader.Options.of("nm", "v");
    private AnimatableColorValue color;
    private AnimatableFloatValue direction;
    private AnimatableFloatValue distance;
    private AnimatableFloatValue opacity;
    private AnimatableFloatValue radius;

    DropShadowEffect parse(JsonReader reader, LottieComposition composition) throws IOException {
        AnimatableFloatValue animatableFloatValue;
        AnimatableFloatValue animatableFloatValue2;
        AnimatableFloatValue animatableFloatValue3;
        AnimatableFloatValue animatableFloatValue4;
        while (reader.hasNext()) {
            switch (reader.selectName(DROP_SHADOW_EFFECT_NAMES)) {
                case 0:
                    reader.beginArray();
                    while (reader.hasNext()) {
                        maybeParseInnerEffect(reader, composition);
                    }
                    reader.endArray();
                    break;
                default:
                    reader.skipName();
                    reader.skipValue();
                    break;
            }
        }
        AnimatableColorValue animatableColorValue = this.color;
        if (animatableColorValue != null && (animatableFloatValue = this.opacity) != null && (animatableFloatValue2 = this.direction) != null && (animatableFloatValue3 = this.distance) != null && (animatableFloatValue4 = this.radius) != null) {
            return new DropShadowEffect(animatableColorValue, animatableFloatValue, animatableFloatValue2, animatableFloatValue3, animatableFloatValue4);
        }
        return null;
    }

    private void maybeParseInnerEffect(JsonReader reader, LottieComposition composition) throws IOException {
        String currentEffectName = "";
        reader.beginObject();
        while (reader.hasNext()) {
            switch (reader.selectName(INNER_EFFECT_NAMES)) {
                case 0:
                    currentEffectName = reader.nextString();
                    break;
                case 1:
                    switch (currentEffectName) {
                        case "Shadow Color":
                            this.color = AnimatableValueParser.parseColor(reader, composition);
                            break;
                        case "Opacity":
                            this.opacity = AnimatableValueParser.parseFloat(reader, composition, false);
                            break;
                        case "Direction":
                            this.direction = AnimatableValueParser.parseFloat(reader, composition, false);
                            break;
                        case "Distance":
                            this.distance = AnimatableValueParser.parseFloat(reader, composition);
                            break;
                        case "Softness":
                            this.radius = AnimatableValueParser.parseFloat(reader, composition);
                            break;
                        default:
                            reader.skipValue();
                            break;
                    }
                default:
                    reader.skipName();
                    reader.skipValue();
                    break;
            }
        }
        reader.endObject();
    }
}
