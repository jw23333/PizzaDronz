package com.example.ilpservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class RestaurantLocationStore {

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://ilp-rest-2024.azurewebsites.net/restaurants";

    // Map pizza name to the location of its associated restaurant
    private Map<String, PositionPairModel.Position> pizzaLocations = new HashMap<>();

    public RestaurantLocationStore(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        fetchPizzaLocations(); // Initialize on startup
    }

    // Fetch restaurant locations and associate them with pizza names
    private void fetchPizzaLocations() {
        RestaurantModel[] restaurants = restTemplate.getForObject(API_URL, RestaurantModel[].class);
        if (restaurants != null) {
            for (RestaurantModel restaurant : restaurants) {
                if (restaurant.getMenu() != null && restaurant.getLocation() != null) {
                    // Associate each pizza with its restaurant's location
                    for (PizzaModel pizza : restaurant.getMenu()) {
                        pizzaLocations.put(pizza.getName(), restaurant.getLocation());
                    }
                }
            }
        }
    }

    // Get the restaurant location by a pizza name
    public PositionPairModel.Position getLocationByPizzaName(String pizzaName) {
        return pizzaLocations.get(pizzaName);
    }

    // Refresh data if needed
    public void refreshData() {
        fetchPizzaLocations();
    }
}