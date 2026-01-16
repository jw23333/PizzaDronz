package com.example.ilpservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.not;
import java.util.Collections;
import java.util.Map;
import java.util.ArrayList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IlpController.class)
public class IlpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AllService allService;

    @MockBean
    private AllChecks allChecks;

    @MockBean
    private RestaurantLocationStore restaurantLocationStore;

    @MockBean
    private AllowedRestaurants allowedRestaurants;

    @MockBean
    private ZoneService zoneService;

    @MockBean
    private RestaurantScheduleStore restaurantScheduleStore; // Mock added here

    private final ObjectMapper objectMapper = new ObjectMapper();

    private OrderModel testOrder;
    @Autowired
    private IlpController ilpController;

    @BeforeEach
    void setUp() {
        // Set up a test order
        testOrder = new OrderModel();
        testOrder.setOrderNo("1E1FBEAC");
        testOrder.setOrderDate("2024-12-24");
        testOrder.setPriceTotalInPence(2600);

        OrderModel.creditCard creditCardInfo = new OrderModel.creditCard();
        creditCardInfo.setCreditCardNumber("5532765406790000");
        creditCardInfo.setCreditCardExpiry("09/28");
        creditCardInfo.setCvv("265");
        testOrder.setCreditCardInformation(creditCardInfo);

        PizzaModel pizza = new PizzaModel();
        pizza.setName("R2: Meat Lover");
        pizza.setPriceInPence(1400);
        testOrder.setPizzasInOrder(Collections.singletonList(pizza));

        // Mock AllowedRestaurants behavior
        when(allowedRestaurants.arePizzasFromSameRestaurant(any())).thenReturn(true);
        when(allowedRestaurants.arePizzaPricesValid(any())).thenReturn(true);
        when(allowedRestaurants.getRestaurantNameFromPizza("R2: Meat Lover")).thenReturn("Test Restaurant");
    }
    @Test
    void test_validateOrder_valid() throws Exception {
        when(allChecks.checkOrder(any())).thenReturn(true);
        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(testOrder)))
                .andExpect(status().isOk()); // Verify the response status is 200 OK
    }

    @Test
    void test_validateOrder_invalid() throws Exception {
        when(allChecks.checkOrder(any())).thenReturn(false);
        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(testOrder)))
                .andExpect(status().isBadRequest());

    }
    @Test
    void test_calcDeliveryPath_invalid() throws Exception {
        // Mock validateOrder to return a valid response
        when(allChecks.checkOrder(any())).thenReturn(true);
        when(allowedRestaurants.arePizzasFromSameRestaurant(any())).thenReturn(false);
        when(allowedRestaurants.getRestaurantNameFromPizza(any())).thenReturn("Test Restaurant");
        when(restaurantScheduleStore.isPizzaAvailable(any(), any())).thenReturn(true);
        when(allowedRestaurants.arePizzaPricesValid(any())).thenReturn(true);
        when(allService.calculateDistance(any(), any())).thenReturn(0.0001);

        // Mock locationStore to return a start position for the pizza
        PositionPairModel.Position startPosition = new PositionPairModel.Position();
        startPosition.setLatitude(55.944); // Example start position
        startPosition.setLongitude(-3.187);
        when(restaurantLocationStore.getLocationByPizzaName(any())).thenReturn(startPosition);

        // Perform the POST request to calcDeliveryPath
        mockMvc.perform(post("/calcDeliveryPath")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(testOrder)))
                .andExpect(status().isBadRequest());// Verify the response status is 200 OK

    }
    @Test
    void test_validateOrder_rejectsMalformedJson() throws Exception {
        String malformedJson = "{ this is not valid json ";

        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_validateOrder_rejectsEmptyBody() throws Exception {
        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_calcDeliveryPath_rejectsMalformedJson() throws Exception {
        String malformedJson = "{ not json ";

        mockMvc.perform(post("/calcDeliveryPath")
                        .contentType("application/json")
                        .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_calcDeliveryPath_rejectsEmptyBody() throws Exception {
        mockMvc.perform(post("/calcDeliveryPath")
                        .contentType("application/json")
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_nextPosition_rejectsWrongTypeAngle() throws Exception {
        // Angle should be a number; here it's a string -> Jackson should fail -> 400
        String wrongTypeJson = """
            {
              "start": { "lng": -3.192473, "lat": 55.946233 },
              "angle": "forty five"
            }
            """;

        mockMvc.perform(post("/nextPosition")
                        .contentType("application/json")
                        .content(wrongTypeJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_distanceTo_rejectsMissingRequiredField() throws Exception {
        // Missing position2 -> should be treated as invalid input -> 400
        String missingFieldJson = """
            {
              "position1": { "lng": -3.192473, "lat": 55.946233 }
            }
            """;

        mockMvc.perform(post("/distanceTo")
                        .contentType("application/json")
                        .content(missingFieldJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_distanceTo_rejectsWrongTypeLat() throws Exception {
        // lat should be numeric; here it's a string -> 400
        String wrongTypeJson = """
            {
              "position1": { "lng": -3.192473, "lat": "oops" },
              "position2": { "lng": -3.192473, "lat": 55.942617 }
            }
            """;

        mockMvc.perform(post("/distanceTo")
                        .contentType("application/json")
                        .content(wrongTypeJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test_validateOrder_extraFields_doesNotCrash() throws Exception {
        // Requirement: unexpected/extra fields should not crash the service.
        // Depending on your Jackson config this may be 200 or 400, but it must not be 500.
        when(allChecks.checkOrder(any())).thenReturn(true);

        String extraFieldsJson = objectMapper.writeValueAsString(testOrder)
                .replaceFirst("\\}$", ",\"unexpectedField\":123}");

        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(extraFieldsJson))
                .andExpect(status().is(not(500)));
    }


}