package com.wooti.tech.domain;

import com.wooti.tech.domain.report.Penetration;
import com.wooti.tech.domain.report.Piece;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class Report implements Serializable {

    private int id;

    private String reportIdx; //SQL Light 때문에 추가

    private int deviceIdx;
    //시공일자
    private String currentDateTime;
    //파일종류 2020-05-13 new
    private String pileType;
    //공법 2020-05-13 new
    private String method;
    //파일규격
    private String pileStandard;
    //위치
    private String location;
    //헤머무게
    private String hammaT;
    //낙하높이
    private String fallMeter;
    //관리기준
    private String managedStandard;
    //잔량
    private float balance;
    //파일넘버
    private String pileNo;
    //천공깊이
    private String drillingDepth;
    //관잎깊이
    private String intrusionDepth;
    //조각
    private List<com.wooti.tech.domain.report.Piece> piece;
    //용접개소
    private String connectLength;
    //합계
    private String totalConnectWidth;
    //비고
    private String bigo;
    //메모
    private String sprCol1;

    private List<com.wooti.tech.domain.report.Penetration> penetrations;

    private List<com.wooti.tech.domain.Ton> tons;

    //평균관입량
    private String avgPenetrationValue;
    //최종관입량
    private String totalPenetrationValue;

    private String createDate;
    //극한지지력
    private String ultimateBearingCapacity;
    //단면적
    private String crossSection;
    //함마 효율
    private String hammaEfficiency;
    //탄성 계수
    private String modulusElasticity;

    private int isUpload;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReportIdx() {
        return reportIdx;
    }

    public void setReportIdx(String reportIdx) {
        this.reportIdx = reportIdx;
    }

    public int getDeviceIdx() {
        return deviceIdx;
    }

    public void setDeviceIdx(int deviceIdx) {
        this.deviceIdx = deviceIdx;
    }

    public String getCurrentDateTime() {
        return currentDateTime;
    }

    public void setCurrentDateTime(String currentDateTime) {
        this.currentDateTime = currentDateTime;
    }

    public String getPileType() {
        return pileType;
    }

    public void setPileType(String pileType) {
        this.pileType = pileType;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getPileStandard() {
        return pileStandard;
    }

    public void setPileStandard(String pileStandard) {
        this.pileStandard = pileStandard;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getHammaT() {
        return hammaT;
    }

    public void setHammaT(String hammaT) {
        this.hammaT = hammaT;
    }

    public String getFallMeter() {
        return fallMeter;
    }

    public void setFallMeter(String fallMeter) {
        this.fallMeter = fallMeter;
    }

    public String getManagedStandard() {
        return managedStandard;
    }

    public void setManagedStandard(String managedStandard) {
        this.managedStandard = managedStandard;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    public String getPileNo() {
        return pileNo;
    }

    public void setPileNo(String pileNo) {
        this.pileNo = pileNo;
    }

    public String getDrillingDepth() {
        return drillingDepth;
    }

    public void setDrillingDepth(String drillingDepth) {
        this.drillingDepth = drillingDepth;
    }

    public String getIntrusionDepth() {
        return intrusionDepth;
    }

    public void setIntrusionDepth(String intrusionDepth) {
        this.intrusionDepth = intrusionDepth;
    }

    public List<Piece> getPiece() {
        return piece;
    }

    public void setPiece(List<Piece> piece) {
        this.piece = piece;
    }

    public String getConnectLength() {
        return connectLength;
    }

    public void setConnectLength(String connectLength) {
        this.connectLength = connectLength;
    }

    public String getTotalConnectWidth() {
        return totalConnectWidth;
    }

    public void setTotalConnectWidth(String totalConnectWidth) {
        this.totalConnectWidth = totalConnectWidth;
    }

    public String getBigo() {
        return bigo;
    }

    public void setBigo(String bigo) {
        this.bigo = bigo;
    }

    public List<Penetration> getPenetrations() {
        return penetrations;
    }

    public void setPenetrations(List<Penetration> penetrations) {
        this.penetrations = penetrations;
    }

    public String getAvgPenetrationValue() {
        return avgPenetrationValue;
    }

    public void setAvgPenetrationValue(String avgPenetrationValue) {
        this.avgPenetrationValue = avgPenetrationValue;
    }

    public String getTotalPenetrationValue() {
        return totalPenetrationValue;
    }

    public void setTotalPenetrationValue(String totalPenetrationValue) {
        this.totalPenetrationValue = totalPenetrationValue;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getUltimateBearingCapacity() {
        return ultimateBearingCapacity;
    }

    public void setUltimateBearingCapacity(String ultimateBearingCapacity) {
        this.ultimateBearingCapacity = ultimateBearingCapacity;
    }

    public String getCrossSection() {
        return crossSection;
    }

    public void setCrossSection(String crossSection) {
        this.crossSection = crossSection;
    }

    public String getHammaEfficiency() {
        return hammaEfficiency;
    }

    public void setHammaEfficiency(String hammaEfficiency) {
        this.hammaEfficiency = hammaEfficiency;
    }

    public String getModulusElasticity() {
        return modulusElasticity;
    }

    public void setModulusElasticity(String modulusElasticity) {
        this.modulusElasticity = modulusElasticity;
    }

    public int getIsUpload() {
        return isUpload;
    }

    public void setIsUpload(int isUpload) {
        this.isUpload = isUpload;
    }

    public List<Ton> getTons() {
        return tons;
    }

    public void setTons(List<Ton> tons) {
        this.tons = tons;
    }

    public String getSprCol1() {
        return sprCol1;
    }

    public void setSprCol1(String sprCol1) {
        this.sprCol1 = sprCol1;
    }
}
