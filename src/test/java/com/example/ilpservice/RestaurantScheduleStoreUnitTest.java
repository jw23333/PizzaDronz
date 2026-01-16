package com.example.ilpservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class RestaurantScheduleStoreUnitTest {
    @InjectMocks
    private RestaurantScheduleStore restaurantScheduleStore;
    @Mock
    private RestTemplate restTemplate;
    private RestaurantModel[] restaurants;
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        RestaurantModel testRestaurant = new RestaurantModel();
        testRestaurant.setName("TestRestaurant");
        PositionPairModel.Position location = new PositionPairModel.Position();
        location.setLatitude(51);
        location.setLongitude(52);
        testRestaurant.setLocation(location);
        testRestaurant.setOpeningDays(new String[]{"MONDAY"});
        PizzaModel pizza = new PizzaModel();
        pizza.setName("Pizza");
        pizza.setPriceInPence(100);
        testRestaurant.setMenu(new PizzaModel[]{pizza});
        restaurants = new RestaurantModel[]{testRestaurant};
    }

    @Test
    public void test_isPizzaAvailable() {
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        restaurantScheduleStore.refreshData();
        assertTrue(restaurantScheduleStore.isPizzaAvailable("Pizza", DayOfWeek.MONDAY));//This is when the restaurant is open
        assertFalse(restaurantScheduleStore.isPizzaAvailable("Pizza", DayOfWeek.TUESDAY));//This is when the restaurant is closed
    }
}
