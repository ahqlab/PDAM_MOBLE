package com.wooti.tech.domain;

import lombok.Data;

@Data
public class SndCount extends Domain {

    private String sndCount;

    private String currentDateTime;

    public SndCount(String sndCount) {
        this.sndCount = sndCount;
    }

    public SndCount() {

    }

    public String getSndCount() {
        return sndCount;
    }

    public void setSndCount(String sndCount) {
        this.sndCount = sndCount;
    }

    public String getCurrentDateTime() {
        return currentDateTime;
    }

    public void setCurrentDateTime(String currentDateTime) {
        this.currentDateTime = currentDateTime;
    }

    @Override
    public String toString() {
        return String.valueOf(sndCount);
    }
}