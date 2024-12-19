package com.wooti.tech.domain.report;


import com.wooti.tech.domain.Domain;

import lombok.Data;

@Data
public class SqlPiece extends Domain {

    private String reportIdx;

    private String name;

    private String value;

    public SqlPiece(String name, String value) {
        this.name = name;
        this.value = value;
    }


    public SqlPiece(Piece piece, String reportIdx) {
        this.name = piece.getName();
        this.value = piece.getValue();
        this.reportIdx = reportIdx;
    }

    public String getReportIdx() {
        return reportIdx;
    }

    public void setReportIdx(String reportIdx) {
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
