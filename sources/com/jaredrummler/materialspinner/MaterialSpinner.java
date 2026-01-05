package com.jaredrummler.materialspinner;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.interpolator.view.animation.LinearOutSlowInInterpolator;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes2.dex */
public class MaterialSpinner extends TextView {
    private MaterialSpinnerBaseAdapter adapter;
    private int arrowColor;
    private Drawable arrowDrawable;
    private int backgroundColor;
    private boolean hideArrow;
    private ListView listView;
    private boolean nothingSelected;
    private OnItemSelectedListener onItemSelectedListener;
    private OnNothingSelectedListener onNothingSelectedListener;
    private PopupWindow popupWindow;
    private int selectedIndex;
    private int textColor;

    public interface OnItemSelectedListener<T> {
        void onItemSelected(MaterialSpinner materialSpinner, int i, long j, T t);
    }

    public interface OnNothingSelectedListener {
        void onNothingSelected(MaterialSpinner materialSpinner);
    }

    private static int darker(int color, float factor) {
        return Color.argb(Color.alpha(color), Math.max((int) (Color.red(color) * factor), 0), Math.max((int) (Color.green(color) * factor), 0), Math.max((int) (Color.blue(color) * factor), 0));
    }

    public MaterialSpinner(Context context) throws Resources.NotFoundException, NoSuchMethodException, SecurityException {
        super(context);
        init(context, null);
    }

    public MaterialSpinner(Context context, AttributeSet attrs) throws Resources.NotFoundException, NoSuchMethodException, SecurityException {
        super(context, attrs);
        init(context, attrs);
    }

    public MaterialSpinner(Context context, AttributeSet attrs, int defStyleAttr) throws Resources.NotFoundException, NoSuchMethodException, SecurityException {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) throws Resources.NotFoundException, NoSuchMethodException, SecurityException {
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.MaterialSpinner);
        int defaultColor = getTextColors().getDefaultColor();
        this.backgroundColor = typedArray.getColor(R.styleable.MaterialSpinner_ms_background_color, -1);
        this.textColor = typedArray.getColor(R.styleable.MaterialSpinner_ms_text_color, defaultColor);
        this.arrowColor = typedArray.getColor(R.styleable.MaterialSpinner_ms_arrow_tint, this.textColor);
        this.hideArrow = typedArray.getBoolean(R.styleable.MaterialSpinner_ms_hide_arrow, false);
        typedArray.recycle();
        setGravity(8388627);
        boolean rtl = false;
        if (Build.VERSION.SDK_INT >= 17) {
            Configuration config = getResources().getConfiguration();
            rtl = config.getLayoutDirection() == 1;
            if (rtl) {
                setLayoutDirection(1);
                setTextDirection(4);
            }
        }
        Resources resources = getResources();
        int left = resources.getDimensionPixelSize(R.dimen.ms__padding_top);
        int right = left;
        if (rtl) {
            right = resources.getDimensionPixelSize(R.dimen.ms__padding_left);
        } else {
            left = resources.getDimensionPixelSize(R.dimen.ms__padding_left);
        }
        setClickable(true);
        setPadding(left, left, right, left);
        setBackgroundResource(R.drawable.ms__selector);
        if (!this.hideArrow) {
            Drawable drawableWrap = DrawableCompat.wrap(ContextCompat.getDrawable(context, R.drawable.ms__arrow));
            this.arrowDrawable = drawableWrap;
            DrawableCompat.setTint(drawableWrap, this.arrowColor);
            if (rtl) {
                setCompoundDrawablesWithIntrinsicBounds(this.arrowDrawable, (Drawable) null, (Drawable) null, (Drawable) null);
            } else {
                setCompoundDrawablesWithIntrinsicBounds((Drawable) null, (Drawable) null, this.arrowDrawable, (Drawable) null);
            }
        }
        ListView listView = new ListView(context);
        this.listView = listView;
        listView.setId(getId());
        this.listView.setDivider(null);
        this.listView.setItemsCanFocus(true);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jaredrummler.materialspinner.MaterialSpinner.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= MaterialSpinner.this.selectedIndex && position < MaterialSpinner.this.adapter.getCount()) {
                    position++;
                }
                MaterialSpinner.this.selectedIndex = position;
                MaterialSpinner.this.nothingSelected = false;
                Object item = MaterialSpinner.this.adapter.get(position);
                MaterialSpinner.this.adapter.notifyItemSelected(position);
                MaterialSpinner.this.setText(item.toString());
                MaterialSpinner.this.collapse();
                if (MaterialSpinner.this.onItemSelectedListener != null) {
                    MaterialSpinner.this.onItemSelectedListener.onItemSelected(MaterialSpinner.this, position, id, item);
                }
            }
        });
        PopupWindow popupWindow = new PopupWindow(context);
        this.popupWindow = popupWindow;
        popupWindow.setContentView(this.listView);
        this.popupWindow.setOutsideTouchable(true);
        this.popupWindow.setFocusable(true);
        if (Build.VERSION.SDK_INT >= 21) {
            this.popupWindow.setElevation(16.0f);
            this.popupWindow.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.ms__drawable));
        } else {
            this.popupWindow.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.ms__drop_down_shadow));
        }
        int i = this.backgroundColor;
        if (i != -1) {
            setBackgroundColor(i);
        }
        int i2 = this.textColor;
        if (i2 != defaultColor) {
            setTextColor(i2);
        }
        this.popupWindow.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.jaredrummler.materialspinner.MaterialSpinner.2
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                if (MaterialSpinner.this.nothingSelected && MaterialSpinner.this.onNothingSelectedListener != null) {
                    MaterialSpinner.this.onNothingSelectedListener.onNothingSelected(MaterialSpinner.this);
                }
                if (!MaterialSpinner.this.hideArrow) {
                    MaterialSpinner.this.animateArrow(false);
                }
            }
        });
    }

    @Override // android.widget.TextView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        this.popupWindow.setWidth(View.MeasureSpec.getSize(widthMeasureSpec));
        this.popupWindow.setHeight(-2);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override // android.widget.TextView, android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == 1) {
            if (!this.popupWindow.isShowing()) {
                expand();
            } else {
                collapse();
            }
        }
        return super.onTouchEvent(event);
    }

    @Override // android.view.View
    public void setBackgroundColor(int color) throws NoSuchMethodException, SecurityException {
        this.backgroundColor = color;
        Drawable background = getBackground();
        if (background instanceof StateListDrawable) {
            try {
                Method getStateDrawable = StateListDrawable.class.getDeclaredMethod("getStateDrawable", Integer.TYPE);
                if (!getStateDrawable.isAccessible()) {
                    getStateDrawable.setAccessible(true);
                }
                int[] colors = {darker(color, 0.85f), color};
                for (int i = 0; i < colors.length; i++) {
                    ColorDrawable drawable = (ColorDrawable) getStateDrawable.invoke(background, Integer.valueOf(i));
                    drawable.setColor(colors[i]);
                }
            } catch (Exception e) {
                Log.e("MaterialSpinner", "Error setting background color", e);
            }
        } else if (background != null) {
            background.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        }
        this.popupWindow.getBackground().setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }

    @Override // android.widget.TextView
    public void setTextColor(int color) {
        this.textColor = color;
        super.setTextColor(color);
    }

    @Override // android.widget.TextView, android.view.View
    public Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("state", super.onSaveInstanceState());
        bundle.putInt("selected_index", this.selectedIndex);
        PopupWindow popupWindow = this.popupWindow;
        if (popupWindow != null) {
            bundle.putBoolean("is_popup_showing", popupWindow.isShowing());
            collapse();
        } else {
            bundle.putBoolean("is_popup_showing", false);
        }
        return bundle;
    }

    @Override // android.widget.TextView, android.view.View
    public void onRestoreInstanceState(Parcelable savedState) {
        if (savedState instanceof Bundle) {
            Bundle bundle = (Bundle) savedState;
            int i = bundle.getInt("selected_index");
            this.selectedIndex = i;
            MaterialSpinnerBaseAdapter materialSpinnerBaseAdapter = this.adapter;
            if (materialSpinnerBaseAdapter != null) {
                setText(materialSpinnerBaseAdapter.get(i).toString());
                this.adapter.notifyItemSelected(this.selectedIndex);
            }
            if (bundle.getBoolean("is_popup_showing") && this.popupWindow != null) {
                post(new Runnable() { // from class: com.jaredrummler.materialspinner.MaterialSpinner.3
                    @Override // java.lang.Runnable
                    public void run() {
                        MaterialSpinner.this.expand();
                    }
                });
            }
            savedState = bundle.getParcelable("state");
        }
        super.onRestoreInstanceState(savedState);
    }

    public int getSelectedIndex() {
        return this.selectedIndex;
    }

    public void setSelectedIndex(int position) {
        MaterialSpinnerBaseAdapter materialSpinnerBaseAdapter = this.adapter;
        if (materialSpinnerBaseAdapter != null) {
            if (position >= 0 && position <= materialSpinnerBaseAdapter.getCount()) {
                this.adapter.notifyItemSelected(position);
                this.selectedIndex = position;
                setText(this.adapter.get(position).toString());
                return;
            }
            throw new IllegalArgumentException("Position must be lower than adapter count!");
        }
    }

    public void setOnItemSelectedListener(OnItemSelectedListener onItemSelectedListener) {
        this.onItemSelectedListener = onItemSelectedListener;
    }

    public void setOnNothingSelectedListener(OnNothingSelectedListener onNothingSelectedListener) {
        this.onNothingSelectedListener = onNothingSelectedListener;
    }

    public <T> void setItems(List<T> items) {
        MaterialSpinnerBaseAdapter<T> textColor = new MaterialSpinnerAdapter(getContext(), items).setTextColor(this.textColor);
        this.adapter = textColor;
        setAdapterInternal(textColor);
    }

    public <T> void setItems(T... items) {
        setItems(Arrays.asList(items));
    }

    public void setAdapter(ListAdapter adapter) {
        MaterialSpinnerAdapterWrapper materialSpinnerAdapterWrapper = new MaterialSpinnerAdapterWrapper(getContext(), adapter);
        this.adapter = materialSpinnerAdapterWrapper;
        setAdapterInternal(materialSpinnerAdapterWrapper);
    }

    private void setAdapterInternal(MaterialSpinnerBaseAdapter adapter) {
        this.listView.setAdapter((ListAdapter) adapter);
        setText(adapter.get(this.selectedIndex).toString());
    }

    public void expand() {
        if (!this.hideArrow) {
            animateArrow(true);
        }
        this.nothingSelected = true;
        if (Build.VERSION.SDK_INT >= 23) {
            this.popupWindow.setOverlapAnchor(false);
            this.popupWindow.showAsDropDown(this);
            return;
        }
        int[] location = new int[2];
        getLocationOnScreen(location);
        int x = location[0];
        int y = getHeight() + location[1];
        this.popupWindow.showAtLocation(this, 8388659, x, y);
    }

    public void collapse() {
        if (!this.hideArrow) {
            animateArrow(false);
        }
        this.popupWindow.dismiss();
    }

    public void setArrowColor(int color) {
        this.arrowColor = color;
        Drawable drawable = this.arrowDrawable;
        if (drawable != null) {
            DrawableCompat.setTint(drawable, color);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateArrow(boolean shouldRotateUp) {
        int start = shouldRotateUp ? 0 : 10000;
        int end = shouldRotateUp ? 10000 : 0;
        ObjectAnimator animator = ObjectAnimator.ofInt(this.arrowDrawable, "level", start, end);
        animator.setInterpolator(new LinearOutSlowInInterpolator());
        animator.start();
    }
}
