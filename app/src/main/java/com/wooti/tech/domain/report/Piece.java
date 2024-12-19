package com.wooti.tech.domain.report;


import com.wooti.tech.domain.Domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
public class Piece extends Domain {

    private int reportIdx;

    private String name;

    private String value;

    public Piece(String name, String value) {
        this.name = name;
        this.value = value;
    }


    public Piece() {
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
