package com.wooti.tech.domain;

import java.io.Serializable;

import lombok.Data;

@Data
public class CommonResponse<D> implements Serializable {

    public String resultMessage;

    public D domain;

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public D getDomain() {
        return domain;
    }

    public void setDomain(D domain) {
        this.domain = domain;
    }
}