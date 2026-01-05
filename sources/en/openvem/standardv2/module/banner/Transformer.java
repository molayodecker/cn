package en.openvem.standardv2.module.banner;

import androidx.viewpager.widget.ViewPager;
import en.openvem.standardv2.module.banner.transformer.AccordionTransformer;
import en.openvem.standardv2.module.banner.transformer.BackgroundToForegroundTransformer;
import en.openvem.standardv2.module.banner.transformer.CubeInTransformer;
import en.openvem.standardv2.module.banner.transformer.CubeOutTransformer;
import en.openvem.standardv2.module.banner.transformer.DefaultTransformer;
import en.openvem.standardv2.module.banner.transformer.DepthPageTransformer;
import en.openvem.standardv2.module.banner.transformer.FlipHorizontalTransformer;
import en.openvem.standardv2.module.banner.transformer.FlipVerticalTransformer;
import en.openvem.standardv2.module.banner.transformer.ForegroundToBackgroundTransformer;
import en.openvem.standardv2.module.banner.transformer.RotateDownTransformer;
import en.openvem.standardv2.module.banner.transformer.RotateUpTransformer;
import en.openvem.standardv2.module.banner.transformer.ScaleInOutTransformer;
import en.openvem.standardv2.module.banner.transformer.StackTransformer;
import en.openvem.standardv2.module.banner.transformer.TabletTransformer;
import en.openvem.standardv2.module.banner.transformer.ZoomInTransformer;
import en.openvem.standardv2.module.banner.transformer.ZoomOutSlideTransformer;
import en.openvem.standardv2.module.banner.transformer.ZoomOutTranformer;

/* loaded from: classes3.dex */
public class Transformer {
    public static Class<? extends ViewPager.PageTransformer> Default = DefaultTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> Accordion = AccordionTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> BackgroundToForeground = BackgroundToForegroundTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> ForegroundToBackground = ForegroundToBackgroundTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> CubeIn = CubeInTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> CubeOut = CubeOutTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> DepthPage = DepthPageTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> FlipHorizontal = FlipHorizontalTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> FlipVertical = FlipVerticalTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> RotateDown = RotateDownTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> RotateUp = RotateUpTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> ScaleInOut = ScaleInOutTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> Stack = StackTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> Tablet = TabletTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> ZoomIn = ZoomInTransformer.class;
    public static Class<? extends ViewPager.PageTransformer> ZoomOut = ZoomOutTranformer.class;
    public static Class<? extends ViewPager.PageTransformer> ZoomOutSlide = ZoomOutSlideTransformer.class;
}
