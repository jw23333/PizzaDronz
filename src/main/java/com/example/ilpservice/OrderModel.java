package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class OrderModel {
    @JsonProperty("orderNo")
    private String orderNo;
    @JsonProperty("orderDate")
    private String orderDate;
    @JsonProperty("priceTotalInPence")
    private Double priceTotalInPence;
    @JsonProperty("pizzasInOrder")
    private List<PizzaModel> pizzasInOrder;
    @JsonProperty("creditCardInformation")
    private creditCard creditCardInformation;
    public String getOrderNo() {
        return orderNo;
    }
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
    public String getOrderDate() {
        return orderDate;
    }
    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }
    public Double getPriceTotalInPence() {
        return priceTotalInPence;
    }
    public void setPriceTotalInPence(double priceTotalInPence) {
        this.priceTotalInPence = priceTotalInPence;
    }
    public List<PizzaModel> getPizzasInOrder() {
        return pizzasInOrder;
    }
    public void setPizzasInOrder(List<PizzaModel> pizzasInOrder) {
        this.pizzasInOrder = pizzasInOrder;
    }
    public creditCard getCreditCardInformation() {
        return creditCardInformation;
    }
    public void setCreditCardInformation(creditCard creditCardInformation) {
        this.creditCardInformation = creditCardInformation;
    }

    public static class creditCard{
        @JsonProperty("creditCardNumber")
        private String creditCardNumber;
        @JsonProperty("creditCardExpiry")
        private String creditCardExpiry;
        @JsonProperty("cvv")
        private String cvv;
        public String getCreditCardNumber() {
            return creditCardNumber;
        }
        public void setCreditCardNumber(String creditCardNumber) {
            this.creditCardNumber = creditCardNumber;
        }
        public String getCreditCardExpiry() {
            return creditCardExpiry;
        }
        public void setCreditCardExpiry(String creditCardExpiry) {
            this.creditCardExpiry = creditCardExpiry;
        }
        public String getCvv() {
            return cvv;
        }
        public void setCvv(String cvv) {
            this.cvv = cvv;
        }
    }

}
