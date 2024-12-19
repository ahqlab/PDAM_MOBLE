package com.wooti.tech.domain;


import lombok.Data;

@Data
public class Ton extends Domain {

    //private int Idx;
    private String name;

    private String value;

    private int reportIdx;

    public Ton() {

    }

    public Ton(String penetrationNumber, String value) {
        this.name = penetrationNumber;
        this.value = value;
    }

    public int getReportIdx() {
        return reportIdx;
    }

    public void setReportIdx(int reportIdx) {
        this.reportIdx = reportIdx;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
