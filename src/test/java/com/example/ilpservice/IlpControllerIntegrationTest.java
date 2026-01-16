package com.example.ilpservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IlpControllerIntegrationTest {

    @Autowired
    private IlpController ilpController;

    @Autowired
    private AllService allService;

    @Autowired
    private ZoneService zoneService;

    @Autowired
    private RestaurantLocationStore restaurantLocationStore;

    private OrderModel buildValidOrder() {
        OrderModel order = new OrderModel();
        order.setOrderNo("R2VALID002");
        order.setOrderDate("2024-12-23");
        order.setPriceTotalInPence(2600);

        OrderModel.creditCard creditCardInfo = new OrderModel.creditCard();
        creditCardInfo.setCreditCardNumber("5319677963141429");
        creditCardInfo.setCreditCardExpiry("03/26");
        creditCardInfo.setCvv("964");
        order.setCreditCardInformation(creditCardInfo);

        PizzaModel pizza1 = new PizzaModel();
        pizza1.setName("R2: Meat Lover");
        pizza1.setPriceInPence(1400);

        PizzaModel pizza2 = new PizzaModel();
        pizza2.setName("R2: Vegan Delight");
        pizza2.setPriceInPence(1100);

        order.setPizzasInOrder(List.of(pizza1, pizza2));
        return order;
    }

    @Test
    void testValidateOrderIntegration() {
        OrderModel order = buildValidOrder();

        ResponseEntity<Object> response = ilpController.validateOrder(order);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        OrderValidationResponse validationResponse = (OrderValidationResponse) response.getBody();
        assertThat(validationResponse).isNotNull();
        assertThat(validationResponse.getValidationCode()).isEqualTo("NO_ERROR");
        assertThat(validationResponse.getOrderStatus()).isEqualTo("VALID");
    }

    @Test
    void testFlightPath_properties() {
        OrderModel order = buildValidOrder();

        ResponseEntity<Object> response = ilpController.calcDeliveryPath(order);
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        List<PositionPairModel.Position> path = (List<PositionPairModel.Position>) response.getBody();
        assertThat(path).isNotNull();
        assertThat(path.size()).isGreaterThan(0);

        // ----- Property 1: starts at restaurant location -----
        PositionPairModel.Position expectedStart =
                restaurantLocationStore.getLocationByPizzaName(order.getPizzasInOrder().get(0).getName());

        assertThat(expectedStart).isNotNull();
        // exact equality may fail depending on Position equals/hashCode, so compare by distance
        double startDist = allService.calculateDistance(path.get(0), expectedStart);
        assertThat(startDist).isLessThan(1e-9); // should be identical; relax to 1e-6 if needed

        // ----- Property 2: ends at (close to) Appleton Tower -----
        PositionPairModel.Position goal = new PositionPairModel.Position();
        goal.setLatitude(55.944494);
        goal.setLongitude(-3.186874);

        PositionPairModel.Position last = path.get(path.size() - 1);
        double endDist = allService.calculateDistance(last, goal);
        assertThat(endDist).isLessThanOrEqualTo(0.00015);

        // ----- Property 3: no-fly zone avoidance (points + segments) -----
        List<InRegionModel.Region> noFlyZones = zoneService.getNoFlyZones();

        boolean anyPointInNoFly = false;
        for (PositionPairModel.Position p : path) {
            for (InRegionModel.Region zone : noFlyZones) {
                if (allService.ifInPolygon(p, zone.getVertices())) {
                    anyPointInNoFly = true;
                    break;
                }
            }
            if (anyPointInNoFly) break;
        }
        assertThat(anyPointInNoFly).isFalse();

        boolean anySegmentCrossNoFly = false;
        for (int i = 0; i < path.size() - 1; i++) {
            PositionPairModel.Position a = path.get(i);
            PositionPairModel.Position b = path.get(i + 1);

            for (InRegionModel.Region zone : noFlyZones) {
                if (AllService.doesLineIntersectPolygon(a, b, zone.getVertices())) {
                    anySegmentCrossNoFly = true;
                    break;
                }
            }
            if (anySegmentCrossNoFly) break;
        }
        assertThat(anySegmentCrossNoFly).isFalse();

        // ----- Property 4: once inside central area, never leave again -----
        List<PositionPairModel.Position> centralVertices = zoneService.getCentralArea().getVertices();
        boolean enteredCentral = false;

        for (PositionPairModel.Position p : path) {
            boolean inCentral = allService.ifInPolygon(p, centralVertices);
            if (inCentral) enteredCentral = true;
            if (enteredCentral) {
                assertThat(inCentral).isTrue();
            }
        }

        // ----- Property 5: valid step lengths / hovering behaviour -----
        // Your algorithm uses step size 0.00015 and may sometimes "hover" (same position).
        final double step = 0.00015;
        final double eps = 1e-6; // tolerance for floating error

        for (int i = 0; i < path.size() - 1; i++) {
            double d = allService.calculateDistance(path.get(i), path.get(i + 1));
            boolean isHover = d < eps;
            boolean isValidMove = Math.abs(d - step) < 1e-5; // relax if needed
            assertThat(isHover || isValidMove).isTrue();
        }
    }
    @Test
    void testCalcDeliveryPathAsGeoJson_structureAndConsistency() {
        OrderModel order = buildValidOrder();

        // Call GeoJSON endpoint
        ResponseEntity<Object> geoResp = ilpController.calcDeliveryPathAsGeoJson(order);
        assertThat(geoResp).isNotNull();
        assertThat(geoResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(geoResp.getBody()).isNotNull();
        assertThat(geoResp.getBody()).isInstanceOf(Map.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> geoJson = (Map<String, Object>) geoResp.getBody();

        // ----- GeoJSON structural checks -----
        assertThat(geoJson.get("type")).isEqualTo("FeatureCollection");
        assertThat(geoJson.get("features")).isInstanceOf(List.class);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> features = (List<Map<String, Object>>) geoJson.get("features");
        assertThat(features).isNotEmpty();

        Map<String, Object> feature0 = features.get(0);
        assertThat(feature0.get("type")).isEqualTo("Feature");
        assertThat(feature0.get("geometry")).isInstanceOf(Map.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> geometry = (Map<String, Object>) feature0.get("geometry");
        assertThat(geometry.get("type")).isEqualTo("LineString");
        assertThat(geometry.get("coordinates")).isInstanceOf(List.class);

        @SuppressWarnings("unchecked")
        List<List<Object>> coords = (List<List<Object>>) geometry.get("coordinates");
        assertThat(coords).isNotEmpty();

        // Each coordinate must be [lng, lat] numeric
        for (List<Object> pair : coords) {
            assertThat(pair).hasSize(2);
            assertThat(pair.get(0)).isInstanceOf(Number.class); // lng
            assertThat(pair.get(1)).isInstanceOf(Number.class); // lat
        }

        // ----- Consistency check with calcDeliveryPath -----
        ResponseEntity<Object> pathResp = ilpController.calcDeliveryPath(order);
        assertThat(pathResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        List<PositionPairModel.Position> path = (List<PositionPairModel.Position>) pathResp.getBody();
        assertThat(path).isNotNull();
        assertThat(coords.size()).isEqualTo(path.size());

        // Compare element-by-element: GeoJSON uses [lng, lat]
        final double eps = 1e-10;
        for (int i = 0; i < path.size(); i++) {
            double lng = ((Number) coords.get(i).get(0)).doubleValue();
            double lat = ((Number) coords.get(i).get(1)).doubleValue();

            assertThat(Math.abs(lng - path.get(i).getLng())).isLessThan(eps);
            assertThat(Math.abs(lat - path.get(i).getLat())).isLessThan(eps);
        }
    }

    @Test
    void testCalcDeliveryPathAsGeoJson_invalidOrder_returnsBadRequest() {
        // Reuse your valid order then deliberately make it invalid using the easiest knob: wrong total
        OrderModel order = buildValidOrder();
        order.setPriceTotalInPence(order.getPriceTotalInPence() + 1); // breaks TOTAL_INCORRECT

        ResponseEntity<Object> geoResp = ilpController.calcDeliveryPathAsGeoJson(order);
        assertThat(geoResp).isNotNull();
        assertThat(geoResp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}