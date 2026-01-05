package com.fantasy.doubledatepicker;

/* loaded from: classes2.dex */
public class NumericWheelAdapter implements WheelAdapter {
    public static final int DEFAULT_MAX_VALUE = 9;
    private static final int DEFAULT_MIN_VALUE = 0;
    private String format;
    private int maxValue;
    private int minValue;

    public NumericWheelAdapter() {
        this(0, 9);
    }

    public NumericWheelAdapter(int minValue, int maxValue) {
        this(minValue, maxValue, null);
    }

    public NumericWheelAdapter(int minValue, int maxValue, String format) {
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.format = format;
    }

    @Override // com.fantasy.doubledatepicker.WheelAdapter
    public String getItem(int index) {
        if (index >= 0 && index < getItemsCount()) {
            int value = this.minValue + index;
            String str = this.format;
            return str != null ? String.format(str, Integer.valueOf(value)) : Integer.toString(value);
        }
        return null;
    }

    @Override // com.fantasy.doubledatepicker.WheelAdapter
    public int getItemsCount() {
        return (this.maxValue - this.minValue) + 1;
    }

    @Override // com.fantasy.doubledatepicker.WheelAdapter
    public int getMaximumLength() {
        int max = Math.max(Math.abs(this.maxValue), Math.abs(this.minValue));
        int maxLen = this.format != null ? Integer.toString(max).length() + this.format.length() : Integer.toString(max).length();
        if (this.minValue < 0) {
            return maxLen + 1;
        }
        return maxLen;
    }

    public int getmaxValue() {
        return this.maxValue;
    }

    public int getMinValue() {
        return this.minValue;
    }
}
