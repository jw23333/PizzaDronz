package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PizzaModel {
    @JsonProperty("name")
    private String name;
    @JsonProperty("priceInPence")
    private double priceInPence;
    public PizzaModel(String name, int priceInPence) {
        this.name = name;
        this.priceInPence = priceInPence;
    }
    public PizzaModel(){

    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public double getPriceInPence() {
        return priceInPence;
    }
    public void setPriceInPence(double priceTotalInPence) {
        this.priceInPence = priceTotalInPence;
    }
}
