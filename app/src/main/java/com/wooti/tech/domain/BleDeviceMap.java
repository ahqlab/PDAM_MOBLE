package com.wooti.tech.domain;

import java.io.Serializable;

/**
 * BLE 장비 매핑: blueNo(예 "1"~"454") ↔ BLE MAC 주소.
 * 서버 /mobile/ble/device/map 응답 항목. (JSON 키: blueNo, macAddress, createDate)
 */
public class BleDeviceMap implements Serializable {

    private String blueNo;
    private String macAddress;
    private String createDate;

    public String getBlueNo() { return blueNo; }
    public void setBlueNo(String blueNo) { this.blueNo = blueNo; }

    public String getMacAddress() { return macAddress; }
    public void setMacAddress(String macAddress) { this.macAddress = macAddress; }

    public String getCreateDate() { return createDate; }
    public void setCreateDate(String createDate) { this.createDate = createDate; }
}
