package com.example.ilpservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RestaurantScheduleStore {

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://ilp-rest-2024.azurewebsites.net/restaurants";

    // Map pizza name to opening days of its associated restaurant
    private Map<String, List<DayOfWeek>> pizzaOpeningDays = new HashMap<>();

    public RestaurantScheduleStore(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        fetchOpeningDaysFromAPI(); // Initialize on startup
    }

    // Fetch opening days from the REST API
    private void fetchOpeningDaysFromAPI() {
        RestaurantModel[] restaurants = restTemplate.getForObject(API_URL, RestaurantModel[].class);
        if (restaurants != null) {
            for (RestaurantModel restaurant : restaurants) {
                if (restaurant.getMenu() != null && restaurant.getOpeningDays() != null) {
                    // Convert opening days from strings to DayOfWeek enums
                    List<DayOfWeek> openingDays = List.of(restaurant.getOpeningDays()).stream()
                            .map(String::toUpperCase)
                            .map(DayOfWeek::valueOf)
                            .collect(Collectors.toList());

                    // Associate each pizza with the restaurant's opening days
                    for (PizzaModel pizza : restaurant.getMenu()) {
                        pizzaOpeningDays.put(pizza.getName(), openingDays);
                    }
                }
            }
        }
    }

    // Check if a pizza's associated restaurant is open on a specific day
    public boolean isPizzaAvailable(String pizzaName, DayOfWeek day) {
        List<DayOfWeek> openingDays = pizzaOpeningDays.get(pizzaName);
        return openingDays != null && openingDays.contains(day);
    }

    // Refresh data if needed for testing
    public void refreshData() {
        fetchOpeningDaysFromAPI();
    }
}