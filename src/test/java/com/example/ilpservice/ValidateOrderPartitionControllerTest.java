package com.example.ilpservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IlpController.class)
public class ValidateOrderPartitionControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private AllService service; // not used by validateOrder, but required by controller wiring
    @MockBean private AllChecks allChecks;
    @MockBean private AllowedRestaurants allowedRestaurants;
    @MockBean private RestaurantScheduleStore restaurantScheduleStore;
    @MockBean private RestaurantLocationStore locationStore; // required by controller wiring
    @MockBean private ZoneService zoneService;               // required by controller wiring

    private final ObjectMapper objectMapper = new ObjectMapper();
    private OrderModel baseValidOrder;

    @BeforeEach
    void setUp() {
        baseValidOrder = buildValidOrder();

        // Base assumption for these partition tests: request parses and "basic checks" pass
        when(allChecks.checkOrder(any())).thenReturn(true);

        // Base restaurant/pizza assumptions (valid baseline)
        when(allowedRestaurants.getRestaurantNameFromPizza(any())).thenReturn("Test Restaurant");
        when(allowedRestaurants.arePizzaNamesValid(any())).thenReturn(true);
        when(allowedRestaurants.arePizzasFromSameRestaurant(any())).thenReturn(true);
        when(allowedRestaurants.arePizzaPricesValid(any())).thenReturn(true);

        // Restaurant open baseline (based on order date)
        DayOfWeek dow = LocalDate.parse(baseValidOrder.getOrderDate()).getDayOfWeek();
        when(restaurantScheduleStore.isPizzaAvailable(any(), eq(dow))).thenReturn(true);
    }

    // ---------- Helper builders ----------
    private OrderModel buildValidOrder() {
        OrderModel o = new OrderModel();
        o.setOrderNo("1E1FBEAC");
        o.setOrderDate("2024-12-24"); // Tuesday
        o.setPriceTotalInPence(1500); // 1400 + 100 delivery

        OrderModel.creditCard cc = new OrderModel.creditCard();
        cc.setCreditCardNumber("5532765406790000");
        cc.setCreditCardExpiry("09/28");
        cc.setCvv("265");
        o.setCreditCardInformation(cc);

        PizzaModel p = new PizzaModel();
        p.setName("R2: Meat Lover");
        p.setPriceInPence(1400);
        o.setPizzasInOrder(Collections.singletonList(p));
        return o;
    }

    private void expectCodeAndStatus(OrderModel order, String expectedCode, String expectedStatus) throws Exception {
        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderValidationCode").value(expectedCode))
                .andExpect(jsonPath("$.orderStatus").value(expectedStatus));
    }

    // ---------- Baseline + partitions ----------

    @Test
    void validateOrder_validOrder_returnsNoErrorValid() throws Exception {
        expectCodeAndStatus(baseValidOrder, "NO_ERROR", "VALID");
    }

    @Test
    void validateOrder_emptyOrder_returnsEmptyOrderInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.setPizzasInOrder(Collections.emptyList());
        expectCodeAndStatus(o, "EMPTY_ORDER", "INVALID");
    }

    @Test
    void validateOrder_pizzaNotDefined_whenRestaurantNameNull() throws Exception {
        when(allowedRestaurants.getRestaurantNameFromPizza(any())).thenReturn(null);
        expectCodeAndStatus(baseValidOrder, "PIZZA_NOT_DEFINED", "INVALID");
    }

    @Test
    void validateOrder_pizzaNotDefined_whenPizzaNamesInvalid() throws Exception {
        when(allowedRestaurants.arePizzaNamesValid(any())).thenReturn(false);
        expectCodeAndStatus(baseValidOrder, "PIZZA_NOT_DEFINED", "INVALID");
    }

    @Test
    void validateOrder_multipleRestaurants_returnsPizzaFromMultipleRestaurantsInvalid() throws Exception {
        when(allowedRestaurants.arePizzasFromSameRestaurant(any())).thenReturn(false);
        expectCodeAndStatus(baseValidOrder, "PIZZA_FROM_MULTIPLE_RESTAURANTS", "INVALID");
    }

    @Test
    void validateOrder_restaurantClosed_returnsRestaurantClosedInvalid() throws Exception {
        DayOfWeek dow = LocalDate.parse(baseValidOrder.getOrderDate()).getDayOfWeek();
        when(restaurantScheduleStore.isPizzaAvailable(any(), eq(dow))).thenReturn(false);
        expectCodeAndStatus(baseValidOrder, "RESTAURANT_CLOSED", "INVALID");
    }

    @Test
    void validateOrder_pizzaPriceInvalid_returnsPriceForPizzaInvalid() throws Exception {
        when(allowedRestaurants.arePizzaPricesValid(any())).thenReturn(false);
        expectCodeAndStatus(baseValidOrder, "PRICE_FOR_PIZZA_INVALID", "INVALID");
    }

    @Test
    void validateOrder_maxPizzaCountExceeded_returnsMaxPizzaCountExceededInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        List<PizzaModel> pizzas = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PizzaModel p = new PizzaModel();
            p.setName("R2: Meat Lover");
            p.setPriceInPence(1400);
            pizzas.add(p);
        }
        o.setPizzasInOrder(pizzas);
        // total doesn't matter because it will fail earlier at max count
        o.setPriceTotalInPence(5 * 1400 + 100);
        expectCodeAndStatus(o, "MAX_PIZZA_COUNT_EXCEEDED", "INVALID");
    }

    @Test
    void validateOrder_totalIncorrect_returnsTotalIncorrectInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.setPriceTotalInPence(9999); // definitely not sum+100
        expectCodeAndStatus(o, "TOTAL_INCORRECT", "INVALID");
    }

    @Test
    void validateOrder_cvvInvalid_returnsCvvInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.getCreditCardInformation().setCvv("2a5"); // non-digit
        expectCodeAndStatus(o, "CVV_INVALID", "INVALID");
    }

    @Test
    void validateOrder_expiryMonthOutOfRange_returnsExpiryDateInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.getCreditCardInformation().setCreditCardExpiry("13/28"); // month 13
        expectCodeAndStatus(o, "EXPIRY_DATE_INVALID", "INVALID");
    }

    @Test
    void validateOrder_expiryInPast_returnsExpiryDateInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.getCreditCardInformation().setCreditCardExpiry("01/20"); // in the past (relative to now)
        expectCodeAndStatus(o, "EXPIRY_DATE_INVALID", "INVALID");
    }

    @Test
    void validateOrder_cardNumberInvalid_returnsCardNumberInvalid() throws Exception {
        OrderModel o = buildValidOrder();
        o.getCreditCardInformation().setCreditCardNumber("123"); // wrong length
        expectCodeAndStatus(o, "CARD_NUMBER_INVALID", "INVALID");
    }

    // Optional: matches your current implementation behaviour (allChecks.checkOrder false => 400)
    @Test
    void validateOrder_basicCheckFails_returnsBadRequest() throws Exception {
        when(allChecks.checkOrder(any())).thenReturn(false);

        mockMvc.perform(post("/validateOrder")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(baseValidOrder)))
                .andExpect(status().isBadRequest());
    }
}