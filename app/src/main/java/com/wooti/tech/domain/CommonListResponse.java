package com.wooti.tech.domain;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class CommonListResponse<D> implements Serializable {

    public String resultMessage;

    public List<D> domain;

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public List<D> getDomain() {
        return domain;
    }

    public void setDomain(List<D> domain) {
        this.domain = domain;
    }
}