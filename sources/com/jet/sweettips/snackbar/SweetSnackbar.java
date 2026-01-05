package com.jet.sweettips.snackbar;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.behavior.SwipeDismissBehavior;
import com.jet.sweettips.R;
import com.jet.sweettips.snackbar.SweetSnackbarManager;
import com.jet.sweettips.util.ThemeUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes2.dex */
public final class SweetSnackbar {
    static final int ANIMATION_DURATION = 250;
    static final int ANIMATION_FADE_DURATION = 180;
    public static final int LENGTH_INDEFINITE = -2;
    public static final int LENGTH_LONG = 0;
    public static final int LENGTH_SHORT = -1;
    static final int MSG_DISMISS = 1;
    static final int MSG_SHOW = 0;
    static final Handler sHandler = new Handler(Looper.getMainLooper(), new Handler.Callback() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) throws Resources.NotFoundException {
            switch (message.what) {
                case 0:
                    ((SweetSnackbar) message.obj).showView();
                    break;
                case 1:
                    ((SweetSnackbar) message.obj).hideView(message.arg1);
                    break;
            }
            return true;
        }
    });
    private final AccessibilityManager mAccessibilityManager;
    private Callback mCallback;
    private final Context mContext;
    private int mDuration;
    private final ViewGroup mTargetParent;
    final SnackbarLayout mView;
    final SweetSnackbarManager.Callback mManagerCallback = new SweetSnackbarManager.Callback() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.3
        @Override // com.jet.sweettips.snackbar.SweetSnackbarManager.Callback
        public void show() {
            SweetSnackbar.sHandler.sendMessage(SweetSnackbar.sHandler.obtainMessage(0, SweetSnackbar.this));
        }

        @Override // com.jet.sweettips.snackbar.SweetSnackbarManager.Callback
        public void dismiss(int event) {
            SweetSnackbar.sHandler.sendMessage(SweetSnackbar.sHandler.obtainMessage(1, event, 0, SweetSnackbar.this));
        }
    };
    private int animateIn = -1;
    private int animateOut = -1;

    @Retention(RetentionPolicy.SOURCE)
    /* loaded from: classes.dex */
    public @interface Duration {
    }

    public static abstract class Callback {
        public static final int DISMISS_EVENT_ACTION = 1;
        public static final int DISMISS_EVENT_CONSECUTIVE = 4;
        public static final int DISMISS_EVENT_MANUAL = 3;
        public static final int DISMISS_EVENT_SWIPE = 0;
        public static final int DISMISS_EVENT_TIMEOUT = 2;

        @Retention(RetentionPolicy.SOURCE)
        /* loaded from: classes.dex */
        public @interface DismissEvent {
        }

        public void onDismissed(SweetSnackbar snackbar, int event) {
        }

        public void onShown(SweetSnackbar snackbar) {
        }
    }

    private SweetSnackbar(ViewGroup parent) {
        this.mTargetParent = parent;
        Context context = parent.getContext();
        this.mContext = context;
        ThemeUtils.checkAppCompatTheme(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        this.mView = (SnackbarLayout) inflater.inflate(R.layout.sweet_layout_snackbar, parent, false);
        this.mAccessibilityManager = (AccessibilityManager) context.getSystemService("accessibility");
    }

    public static SweetSnackbar make(View view, CharSequence text, int duration) {
        SweetSnackbar snackbar = new SweetSnackbar(findSuitableParent(view));
        snackbar.setText(text);
        snackbar.setDuration(duration);
        return snackbar;
    }

    public static SweetSnackbar make(View view, int resId, int duration) {
        return make(view, view.getResources().getText(resId), duration);
    }

    private static ViewGroup findSuitableParent(View view) {
        ViewGroup fallback = null;
        while (!(view instanceof CoordinatorLayout)) {
            if (view instanceof FrameLayout) {
                if (view.getId() == 16908290) {
                    return (ViewGroup) view;
                }
                fallback = (ViewGroup) view;
            }
            if (view != null) {
                Object parent = view.getParent();
                view = parent instanceof View ? (View) parent : null;
            }
            if (view == null) {
                return fallback;
            }
        }
        return (ViewGroup) view;
    }

    public SweetSnackbar setAction(int resId, View.OnClickListener listener) {
        return setAction(this.mContext.getText(resId), listener);
    }

    public SweetSnackbar setAction(CharSequence text, final View.OnClickListener listener) {
        TextView tv2 = this.mView.getActionView();
        if (TextUtils.isEmpty(text) || listener == null) {
            tv2.setVisibility(8);
            tv2.setOnClickListener(null);
        } else {
            tv2.setVisibility(0);
            tv2.setText(text);
            tv2.setOnClickListener(new View.OnClickListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    listener.onClick(view);
                    SweetSnackbar.this.dispatchDismiss(1);
                }
            });
        }
        return this;
    }

    public SweetSnackbar setActionTextColor(ColorStateList colors) {
        TextView tv2 = this.mView.getActionView();
        tv2.setTextColor(colors);
        return this;
    }

    public SweetSnackbar setActionTextColor(int color) {
        TextView tv2 = this.mView.getActionView();
        tv2.setTextColor(color);
        return this;
    }

    public SweetSnackbar setText(CharSequence message) {
        TextView tv2 = this.mView.getMessageView();
        tv2.setText(message);
        return this;
    }

    public SweetSnackbar setText(int resId) {
        return setText(this.mContext.getText(resId));
    }

    public SweetSnackbar setDuration(int duration) {
        this.mDuration = duration;
        return this;
    }

    public int getDuration() {
        return this.mDuration;
    }

    public View getView() {
        return this.mView;
    }

    public void show() {
        SweetSnackbarManager.getInstance().show(this.mDuration, this.mManagerCallback);
    }

    public void dismiss() {
        dispatchDismiss(3);
    }

    void dispatchDismiss(int event) {
        SweetSnackbarManager.getInstance().dismiss(this.mManagerCallback, event);
    }

    public SweetSnackbar setCallback(Callback callback) {
        this.mCallback = callback;
        return this;
    }

    public boolean isShown() {
        return SweetSnackbarManager.getInstance().isCurrent(this.mManagerCallback);
    }

    public boolean isShownOrQueued() {
        return SweetSnackbarManager.getInstance().isCurrentOrNext(this.mManagerCallback);
    }

    final void showView() throws Resources.NotFoundException {
        if (this.mView.getParent() == null) {
            ViewGroup.LayoutParams lp = this.mView.getLayoutParams();
            if (lp instanceof CoordinatorLayout.LayoutParams) {
                CoordinatorLayout.LayoutParams clp = (CoordinatorLayout.LayoutParams) lp;
                Behavior behavior = new Behavior();
                behavior.setStartAlphaSwipeDistance(0.1f);
                behavior.setEndAlphaSwipeDistance(0.6f);
                behavior.setSwipeDirection(0);
                behavior.setListener(new SwipeDismissBehavior.OnDismissListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.4
                    @Override // com.google.android.material.behavior.SwipeDismissBehavior.OnDismissListener
                    public void onDismiss(View view) {
                        view.setVisibility(8);
                        SweetSnackbar.this.dispatchDismiss(0);
                    }

                    @Override // com.google.android.material.behavior.SwipeDismissBehavior.OnDismissListener
                    public void onDragStateChanged(int state) {
                        switch (state) {
                            case 0:
                                SweetSnackbarManager.getInstance().restoreTimeout(SweetSnackbar.this.mManagerCallback);
                                break;
                            case 1:
                            case 2:
                                SweetSnackbarManager.getInstance().cancelTimeout(SweetSnackbar.this.mManagerCallback);
                                break;
                        }
                    }
                });
                clp.setBehavior(behavior);
                clp.insetEdge = 80;
            }
            this.mTargetParent.addView(this.mView);
        }
        this.mView.setOnAttachStateChangeListener(new SnackbarLayout.OnAttachStateChangeListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.5
            @Override // com.jet.sweettips.snackbar.SweetSnackbar.SnackbarLayout.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View v) {
            }

            @Override // com.jet.sweettips.snackbar.SweetSnackbar.SnackbarLayout.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View v) {
                if (SweetSnackbar.this.isShownOrQueued()) {
                    SweetSnackbar.sHandler.post(new Runnable() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SweetSnackbar.this.onViewHidden(3);
                        }
                    });
                }
            }
        });
        if (ViewCompat.isLaidOut(this.mView)) {
            if (shouldAnimate()) {
                animateViewIn();
                return;
            } else {
                onViewShown();
                return;
            }
        }
        this.mView.setOnLayoutChangeListener(new SnackbarLayout.OnLayoutChangeListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.6
            @Override // com.jet.sweettips.snackbar.SweetSnackbar.SnackbarLayout.OnLayoutChangeListener
            public void onLayoutChange(View view, int left, int top, int right, int bottom) throws Resources.NotFoundException {
                SweetSnackbar.this.mView.setOnLayoutChangeListener(null);
                if (SweetSnackbar.this.shouldAnimate()) {
                    SweetSnackbar.this.animateViewIn();
                } else {
                    SweetSnackbar.this.onViewShown();
                }
            }
        });
    }

    public SweetSnackbar setAnimations(int animateIn, int animateOut) {
        this.animateIn = animateIn;
        this.animateOut = animateOut;
        return this;
    }

    void animateViewIn() throws Resources.NotFoundException {
        Animation anim;
        if (this.animateIn != -1) {
            anim = AnimationUtils.loadAnimation(this.mView.getContext(), this.animateIn);
        } else {
            anim = AnimationUtils.loadAnimation(this.mView.getContext(), com.google.android.material.R.anim.design_snackbar_in);
        }
        anim.setInterpolator(com.jet.sweettips.util.AnimationUtils.FAST_OUT_SLOW_IN_INTERPOLATOR);
        anim.setDuration(250L);
        anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.7
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                SweetSnackbar.this.onViewShown();
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }
        });
        this.mView.startAnimation(anim);
    }

    private void animateViewOut(final int event) throws Resources.NotFoundException {
        Animation anim;
        if (this.animateOut != -1) {
            anim = AnimationUtils.loadAnimation(this.mView.getContext(), this.animateOut);
        } else {
            anim = AnimationUtils.loadAnimation(this.mView.getContext(), com.google.android.material.R.anim.design_snackbar_out);
        }
        anim.setInterpolator(com.jet.sweettips.util.AnimationUtils.FAST_OUT_SLOW_IN_INTERPOLATOR);
        anim.setDuration(250L);
        anim.setAnimationListener(new Animation.AnimationListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.8
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                SweetSnackbar.this.onViewHidden(event);
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }
        });
        this.mView.startAnimation(anim);
    }

    final void hideView(int event) throws Resources.NotFoundException {
        if (shouldAnimate() && this.mView.getVisibility() == 0) {
            animateViewOut(event);
        } else {
            onViewHidden(event);
        }
    }

    void onViewShown() {
        SweetSnackbarManager.getInstance().onShown(this.mManagerCallback);
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onShown(this);
        }
    }

    void onViewHidden(int event) {
        SweetSnackbarManager.getInstance().onDismissed(this.mManagerCallback);
        Callback callback = this.mCallback;
        if (callback != null) {
            callback.onDismissed(this, event);
        }
        if (Build.VERSION.SDK_INT < 11) {
            this.mView.setVisibility(8);
        }
        ViewParent parent = this.mView.getParent();
        if (parent instanceof ViewGroup) {
            ((ViewGroup) parent).removeView(this.mView);
        }
    }

    boolean shouldAnimate() {
        return !this.mAccessibilityManager.isEnabled();
    }

    public static class SnackbarLayout extends LinearLayout {
        private Button mActionView;
        private int mMaxInlineActionWidth;
        private int mMaxWidth;
        private TextView mMessageView;
        private OnAttachStateChangeListener mOnAttachStateChangeListener;
        private OnLayoutChangeListener mOnLayoutChangeListener;

        interface OnAttachStateChangeListener {
            void onViewAttachedToWindow(View view);

            void onViewDetachedFromWindow(View view);
        }

        interface OnLayoutChangeListener {
            void onLayoutChange(View view, int i, int i2, int i3, int i4);
        }

        public SnackbarLayout(Context context) {
            this(context, null);
        }

        public SnackbarLayout(Context context, AttributeSet attrs) {
            super(context, attrs);
            TypedArray a = context.obtainStyledAttributes(attrs, com.google.android.material.R.styleable.SnackbarLayout);
            this.mMaxWidth = a.getDimensionPixelSize(com.google.android.material.R.styleable.SnackbarLayout_android_maxWidth, -1);
            this.mMaxInlineActionWidth = a.getDimensionPixelSize(com.google.android.material.R.styleable.SnackbarLayout_maxActionInlineWidth, -1);
            if (a.hasValue(com.google.android.material.R.styleable.SnackbarLayout_elevation)) {
                ViewCompat.setElevation(this, a.getDimensionPixelSize(com.google.android.material.R.styleable.SnackbarLayout_elevation, 0));
            }
            a.recycle();
            setClickable(true);
            LayoutInflater.from(context).inflate(R.layout.sweet_layout_snackbar_include, this);
            ViewCompat.setAccessibilityLiveRegion(this, 1);
            ViewCompat.setImportantForAccessibility(this, 1);
            ViewCompat.setFitsSystemWindows(this, true);
            ViewCompat.setOnApplyWindowInsetsListener(this, new OnApplyWindowInsetsListener() { // from class: com.jet.sweettips.snackbar.SweetSnackbar.SnackbarLayout.1
                @Override // androidx.core.view.OnApplyWindowInsetsListener
                public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                    v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), insets.getSystemWindowInsetBottom());
                    return insets;
                }
            });
        }

        @Override // android.view.View
        protected void onFinishInflate() {
            super.onFinishInflate();
            this.mMessageView = (TextView) findViewById(com.google.android.material.R.id.snackbar_text);
            this.mActionView = (Button) findViewById(com.google.android.material.R.id.snackbar_action);
        }

        TextView getMessageView() {
            return this.mMessageView;
        }

        Button getActionView() {
            return this.mActionView;
        }

        @Override // android.widget.LinearLayout, android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) throws Resources.NotFoundException {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            if (this.mMaxWidth > 0) {
                int measuredWidth = getMeasuredWidth();
                int i = this.mMaxWidth;
                if (measuredWidth > i) {
                    widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(i, 1073741824);
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
            }
            int multiLineVPadding = getResources().getDimensionPixelSize(com.google.android.material.R.dimen.design_snackbar_padding_vertical_2lines);
            int singleLineVPadding = getResources().getDimensionPixelSize(com.google.android.material.R.dimen.design_snackbar_padding_vertical);
            boolean isMultiLine = this.mMessageView.getLayout().getLineCount() > 1;
            boolean remeasure = false;
            if (isMultiLine && this.mMaxInlineActionWidth > 0 && this.mActionView.getMeasuredWidth() > this.mMaxInlineActionWidth) {
                if (updateViewsWithinLayout(1, multiLineVPadding, multiLineVPadding - singleLineVPadding)) {
                    remeasure = true;
                }
            } else {
                int messagePadding = isMultiLine ? multiLineVPadding : singleLineVPadding;
                if (updateViewsWithinLayout(0, messagePadding, messagePadding)) {
                    remeasure = true;
                }
            }
            if (remeasure) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        }

        void animateChildrenIn(int delay, int duration) {
            ViewCompat.setAlpha(this.mMessageView, 0.0f);
            ViewCompat.animate(this.mMessageView).alpha(1.0f).setDuration(duration).setStartDelay(delay).start();
            if (this.mActionView.getVisibility() == 0) {
                ViewCompat.setAlpha(this.mActionView, 0.0f);
                ViewCompat.animate(this.mActionView).alpha(1.0f).setDuration(duration).setStartDelay(delay).start();
            }
        }

        void animateChildrenOut(int delay, int duration) {
            ViewCompat.setAlpha(this.mMessageView, 1.0f);
            ViewCompat.animate(this.mMessageView).alpha(0.0f).setDuration(duration).setStartDelay(delay).start();
            if (this.mActionView.getVisibility() == 0) {
                ViewCompat.setAlpha(this.mActionView, 1.0f);
                ViewCompat.animate(this.mActionView).alpha(0.0f).setDuration(duration).setStartDelay(delay).start();
            }
        }

        @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            OnLayoutChangeListener onLayoutChangeListener = this.mOnLayoutChangeListener;
            if (onLayoutChangeListener != null) {
                onLayoutChangeListener.onLayoutChange(this, l, t, r, b);
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            OnAttachStateChangeListener onAttachStateChangeListener = this.mOnAttachStateChangeListener;
            if (onAttachStateChangeListener != null) {
                onAttachStateChangeListener.onViewAttachedToWindow(this);
            }
            ViewCompat.requestApplyInsets(this);
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            OnAttachStateChangeListener onAttachStateChangeListener = this.mOnAttachStateChangeListener;
            if (onAttachStateChangeListener != null) {
                onAttachStateChangeListener.onViewDetachedFromWindow(this);
            }
        }

        void setOnLayoutChangeListener(OnLayoutChangeListener onLayoutChangeListener) {
            this.mOnLayoutChangeListener = onLayoutChangeListener;
        }

        void setOnAttachStateChangeListener(OnAttachStateChangeListener listener) {
            this.mOnAttachStateChangeListener = listener;
        }

        private boolean updateViewsWithinLayout(int orientation, int messagePadTop, int messagePadBottom) {
            boolean changed = false;
            if (orientation != getOrientation()) {
                setOrientation(orientation);
                changed = true;
            }
            if (this.mMessageView.getPaddingTop() != messagePadTop || this.mMessageView.getPaddingBottom() != messagePadBottom) {
                updateTopBottomPadding(this.mMessageView, messagePadTop, messagePadBottom);
                return true;
            }
            return changed;
        }

        private static void updateTopBottomPadding(View view, int topPadding, int bottomPadding) {
            if (ViewCompat.isPaddingRelative(view)) {
                ViewCompat.setPaddingRelative(view, ViewCompat.getPaddingStart(view), topPadding, ViewCompat.getPaddingEnd(view), bottomPadding);
            } else {
                view.setPadding(view.getPaddingLeft(), topPadding, view.getPaddingRight(), bottomPadding);
            }
        }
    }

    final class Behavior extends SwipeDismissBehavior<SnackbarLayout> {
        Behavior() {
        }

        @Override // com.google.android.material.behavior.SwipeDismissBehavior
        public boolean canSwipeDismissView(View child) {
            return child instanceof SnackbarLayout;
        }

        @Override // com.google.android.material.behavior.SwipeDismissBehavior, androidx.coordinatorlayout.widget.CoordinatorLayout.Behavior
        public boolean onInterceptTouchEvent(CoordinatorLayout parent, SnackbarLayout child, MotionEvent event) {
            if (parent.isPointInChildBounds(child, (int) event.getX(), (int) event.getY())) {
                switch (event.getActionMasked()) {
                    case 0:
                        SweetSnackbarManager.getInstance().cancelTimeout(SweetSnackbar.this.mManagerCallback);
                        break;
                    case 1:
                    case 3:
                        SweetSnackbarManager.getInstance().restoreTimeout(SweetSnackbar.this.mManagerCallback);
                        break;
                }
            }
            return super.onInterceptTouchEvent(parent, (CoordinatorLayout) child, event);
        }
    }
}
