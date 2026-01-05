package com.tbtech.lynn.sell.bean;

import java.io.Serializable;

/* loaded from: classes2.dex */
public class CabinetData implements Serializable {
    private static final long serialVersionUID = 1;
    private int compressorStatus;
    private int defogTime;
    private int idleCurrent;
    private int ligthLevel;
    private int stallCurrent;
    private int temperature;
    private int workCurrent;

    public static long getSerialversionuid() {
        return 1L;
    }

    public int getCompressorStatus() {
        return this.compressorStatus;
    }

    public int getDefogTime() {
        return this.defogTime;
    }

    public int getIdleCurrent() {
        return this.idleCurrent;
    }

    public int getLigthLevel() {
        return this.ligthLevel;
    }

    public int getStallCurrent() {
        return this.stallCurrent;
    }

    public int getTemperature() {
        return this.temperature;
    }

    public int getWorkCurrent() {
        return this.workCurrent;
    }

    public void setCompressorStatus(int i) {
        this.compressorStatus = i;
    }

    public void setDefogTime(int i) {
        this.defogTime = i;
    }

    public void setIdleCurrent(int i) {
        this.idleCurrent = i;
    }

    public void setLigthLevel(int i) {
        this.ligthLevel = i;
    }

    public void setStallCurrent(int i) {
        this.stallCurrent = i;
    }

    public void setTemperature(int i) {
        this.temperature = i;
    }

    public void setWorkCurrent(int i) {
        this.workCurrent = i;
    }

    public String toString() {
        return "CabinetData [temperature=" + this.temperature + ", defogTime=" + this.defogTime + ", ligthLevel=" + this.ligthLevel + ", idleCurrent=" + this.idleCurrent + ", workCurrent=" + this.workCurrent + ", stallCurrent=" + this.stallCurrent + ", compressorStatus=" + this.compressorStatus + "]";
    }
}
