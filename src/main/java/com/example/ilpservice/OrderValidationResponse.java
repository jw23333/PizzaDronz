package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderValidationResponse {

    @JsonProperty("orderValidationCode")
    private String validationCode;

    @JsonProperty("orderStatus")
    private String orderStatus;

    public OrderValidationResponse(String validationCode, String orderStatus) {
        this.validationCode = validationCode;
        this.orderStatus = orderStatus;
    }

    public String getValidationCode() {
        return validationCode;
    }

    public void setValidationCode(String validationCode) {
        this.validationCode = validationCode;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }


}