package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RestaurantModel {

    @JsonProperty("name")
    private String name;

    @JsonProperty("location")
    private PositionPairModel.Position location;

    @JsonProperty("openingDays")
    private String[] openingDays;  // Keep this as String[]

    @JsonProperty("menu")
    private PizzaModel[] menu;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PositionPairModel.Position getLocation() {
        return location;
    }

    public void setLocation(PositionPairModel.Position location) {
        this.location = location;
    }

    public String[] getOpeningDays() {
        return openingDays;
    }

    public void setOpeningDays(String[] openingDays) {
        this.openingDays = openingDays;
    }

    public PizzaModel[] getMenu() {
        return menu;
    }

    public void setMenu(PizzaModel[] menu) {
        this.menu = menu;
    }

    /**
     * Helper Method to Check if a Pizza is Served by This Restaurant
     *
     * @param pizzaName the name of the pizza
     * @return true if the pizza is in the menu, false otherwise
     */
    public boolean servesPizza(String pizzaName) {
        if (menu == null) {
            return false;
        }
        for (PizzaModel pizza : menu) {
            if (pizza.getName().equals(pizzaName)) {
                return true;
            }
        }
        return false;
    }
}