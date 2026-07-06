package com.wooti.tech.domain;


import lombok.Data;

@Data
public class Ton extends Domain {

    //private int Idx;

    private String value;

    public Ton(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}

