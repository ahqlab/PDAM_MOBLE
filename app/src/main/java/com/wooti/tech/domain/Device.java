package com.wooti.tech.domain;

import java.io.Serializable;

import lombok.Data;


@Data
public class Device implements Serializable {

    private int id;

    private int constructionIdx;

    private String lavelNo;

    private String bluetoothNo;

    private String tabletNo;

    private String password;

    private String tabletManager;

    private String startDate;

    private String endDate;

    public Device(String password) {
        this.password = password;
    }

    public Device() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getConstructionIdx() {
        return constructionIdx;
    }

    public void setConstructionIdx(int constructionIdx) {
        this.constructionIdx = constructionIdx;
    }

    public String getLavelNo() {
        return lavelNo;
    }

    public void setLavelNo(String lavelNo) {
        this.lavelNo = lavelNo;
    }

    public String getBluetoothNo() {
        return bluetoothNo;
    }

    public void setBluetoothNo(String bluetoothNo) {
        this.bluetoothNo = bluetoothNo;
    }

    public String getTabletNo() {
        return tabletNo;
    }

    public void setTabletNo(String tabletNo) {
        this.tabletNo = tabletNo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTabletManager() {
        return tabletManager;
    }

    public void setTabletManager(String tabletManager) {
        this.tabletManager = tabletManager;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
