package com.shuyu.gsyvideoplayer.model;

/* loaded from: classes2.dex */
public class VideoOptionModel {
    public static final int VALUE_TYPE_INT = 0;
    public static final int VALUE_TYPE_STRING = 1;
    int category;
    String name;
    int valueInt;
    String valueString;
    int valueType;

    public VideoOptionModel(int category, String name, int value) {
        this.valueType = 0;
        this.category = category;
        this.name = name;
        this.valueInt = value;
        this.valueType = 0;
    }

    public VideoOptionModel(int category, String name, String value) {
        this.valueType = 0;
        this.category = category;
        this.name = name;
        this.valueString = value;
        this.valueType = 1;
    }

    public int getValueType() {
        return this.valueType;
    }

    public void setValueType(int valueType) {
        this.valueType = valueType;
    }

    public int getCategory() {
        return this.category;
    }

    public void setCategory(int category) {
        this.category = category;
    }

    public int getValueInt() {
        return this.valueInt;
    }

    public void setValueInt(int valueInt) {
        this.valueInt = valueInt;
        this.valueType = 0;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValueString() {
        return this.valueString;
    }

    public void setValueString(String valueString) {
        this.valueString = valueString;
        this.valueType = 1;
    }
}
