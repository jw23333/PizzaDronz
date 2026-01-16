package com.example.ilpservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class AllowedRestaurantsUnitTest {
    @InjectMocks
    private AllowedRestaurants allowedRestaurants;
    @Mock
    private RestTemplate restTemplate;
    private RestaurantModel[] restaurants;
    private List<PizzaModel> pizzasInOrder = new ArrayList<>();//This is a place holder for pizzas that are being compared
    @BeforeEach
    public void setUp() {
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
        PizzaModel pizza2 = new PizzaModel();
        pizza2.setName("Pizza2");
        pizza2.setPriceInPence(200);
        testRestaurant.setMenu(new PizzaModel[]{pizza, pizza2});
        pizzasInOrder.add(pizza);
        pizzasInOrder.add(pizza2);
        restaurants = new RestaurantModel[]{testRestaurant};
    }
    @Test
    public void test_getRestaurantNameFromPizza(){
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        allowedRestaurants.refreshData();
        assertEquals(allowedRestaurants.getRestaurantNameFromPizza("Pizza"),"TestRestaurant");
    }
    @Test
    public void test_arePizzasFromSameRestaurant(){
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        allowedRestaurants.refreshData();
        assertTrue(allowedRestaurants.arePizzasFromSameRestaurant(pizzasInOrder));
        PizzaModel fakePizza = new PizzaModel();
        fakePizza.setName("wrong");
        fakePizza.setPriceInPence(100);
        pizzasInOrder.add(fakePizza);//This adds an extra pizza to the list
        assertFalse(allowedRestaurants.arePizzasFromSameRestaurant(pizzasInOrder));
    }
    @Test
    public void test_arePizzaNamesValid(){
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        allowedRestaurants.refreshData();
        assertTrue(allowedRestaurants.arePizzaNamesValid(pizzasInOrder));
        PizzaModel fakePizza = new PizzaModel();
        fakePizza.setName("wrong");//Adding a pizza with a non existant name
        fakePizza.setPriceInPence(100);
        pizzasInOrder.add(fakePizza);
        assertFalse(allowedRestaurants.arePizzaNamesValid(pizzasInOrder));
    }
    @Test
    public void test_arePizzaPricesValid(){
        when(restTemplate.getForObject("https://ilp-rest-2024.azurewebsites.net/restaurants",RestaurantModel[].class)).thenReturn(restaurants);
        allowedRestaurants.refreshData();
        assertTrue(allowedRestaurants.arePizzaPricesValid(pizzasInOrder));
        PizzaModel fakePizza = new PizzaModel();
        fakePizza.setName("Pizza2");
        fakePizza.setPriceInPence(100);//this is the wrong price
        pizzasInOrder.remove(1);
        pizzasInOrder.add(fakePizza);
        assertFalse(allowedRestaurants.arePizzaPricesValid(pizzasInOrder));

    }
}
