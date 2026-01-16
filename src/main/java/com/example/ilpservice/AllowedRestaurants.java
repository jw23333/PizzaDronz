package com.example.ilpservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AllowedRestaurants {

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://ilp-rest-2024.azurewebsites.net/restaurants";

    private Map<String, RestaurantModel> pizzaToRestaurantMap = new HashMap<>();

    public AllowedRestaurants(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        fetchMenusFromAPI(); // Initialize on startup
    }

    // Fetch allowed menus from the REST API
    private void fetchMenusFromAPI() {
        RestaurantModel[] restaurants = restTemplate.getForObject(API_URL, RestaurantModel[].class);
        if (restaurants != null) {
            for (RestaurantModel restaurant : restaurants) {
                if (restaurant.getMenu() != null) {
                    for (PizzaModel pizza : restaurant.getMenu()) {
                        pizzaToRestaurantMap.put(pizza.getName(), restaurant);
                    }
                }
            }
        }
    }

    // **Method to retrieve the restaurant name from a pizza name**
    public String getRestaurantNameFromPizza(String pizzaName) {
        RestaurantModel restaurant = pizzaToRestaurantMap.get(pizzaName);
        return restaurant != null ? restaurant.getName() : null;
    }

    // Validate if all pizzas in the order belong to the same restaurant
    public boolean arePizzasFromSameRestaurant(List<PizzaModel> pizzasInOrder) {
        if (pizzasInOrder.isEmpty()) {
            return false; // No pizzas in order
        }

        // Get the restaurant of the first pizza
        RestaurantModel firstPizzaRestaurant = pizzaToRestaurantMap.get(pizzasInOrder.get(0).getName());
        if (firstPizzaRestaurant == null) {
            return false; // First pizza is invalid
        }

        // Ensure all pizzas belong to the same restaurant
        for (PizzaModel pizza : pizzasInOrder) {
            RestaurantModel currentPizzaRestaurant = pizzaToRestaurantMap.get(pizza.getName());
            if (currentPizzaRestaurant == null || !currentPizzaRestaurant.equals(firstPizzaRestaurant)) {
                return false; // Pizza belongs to a different restaurant or is invalid
            }
        }

        return true; // All pizzas are from the same restaurant
    }

    // Validate if all pizza names in the order are valid
    public boolean arePizzaNamesValid(List<PizzaModel> pizzasInOrder) {
        for (PizzaModel pizza : pizzasInOrder) {
            if (!pizzaToRestaurantMap.containsKey(pizza.getName())) {
                return false; // Invalid pizza name found
            }
        }
        return true; // All names are valid
    }

    // Validate if all pizza prices in the order are correct
    public boolean arePizzaPricesValid(List<PizzaModel> pizzasInOrder) {
        for (PizzaModel pizza : pizzasInOrder) {
            // Find the restaurant corresponding to this pizza
            RestaurantModel restaurant = pizzaToRestaurantMap.get(pizza.getName());
            if (restaurant == null) {
                return false; // Invalid pizza
            }

            // Check if the price matches
            PizzaModel matchingPizza = List.of(restaurant.getMenu()).stream()
                    .filter(p -> p.getName().equals(pizza.getName()))
                    .findFirst()
                    .orElse(null);

            if (matchingPizza == null || matchingPizza.getPriceInPence() != pizza.getPriceInPence()) {
                return false; // Invalid price
            }
        }
        return true; // All prices are valid
    }

    // Optionally add a method to refresh the data if needed
    public void refreshData() {
        fetchMenusFromAPI();
    }
}