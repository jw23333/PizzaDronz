package com.example.ilpservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.when;

public class RestaurantLocationUnitTest {
    @InjectMocks
    private RestaurantLocationStore restaurantLocationStore;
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
        testRestaurant.setOpeningDays(new String[]{"Monday"});
        PizzaModel pizza = new PizzaModel();
        pizza.setName("Pizza");
        pizza.setPriceInPence(100);
        testRestaurant.setMenu(new PizzaModel[]{pizza});
        restaurants = new RestaurantModel[]{testRestaurant};
    }
    @Test
    public void test_getLocationByPizzaName() {
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        restaurantLocationStore.refreshData();
        PositionPairModel.Position location = restaurantLocationStore.getLocationByPizzaName("Pizza");
        assertNotNull(location);
        assertEquals(51,location.getLat());
        assertEquals(52,location.getLng());
    }
}
