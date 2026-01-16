package com.example.ilpservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.time.YearMonth;


@RestController
public class IlpController {

    @Autowired
    AllService service;
    @Autowired
    private AllChecks allChecks;

    @PostMapping("/distanceTo")
    public ResponseEntity<Object> distanceTo(@RequestBody PositionPairModel body) {
        if (!allChecks.checkLngLatRange(body)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        try {
            // Return the result with 200 OK if data is valid
            double result = service.calculateEuclideanDistance(body);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            // In case of any exception, return a 400 Bad Request
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/isCloseTo")
    public ResponseEntity<Object> isCloseTo(@RequestBody PositionPairModel body) {
        if (!allChecks.checkLngLatRange(body)) {
            return new ResponseEntity<>( HttpStatus.BAD_REQUEST);
        }
        try{
            double distance = service.calculateEuclideanDistance(body);
            return new ResponseEntity<>(distance<0.00015,HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/nextPosition")
    public ResponseEntity<Object> nextPosition(@RequestBody NextPositionModel body) {
        if(!allChecks.checkNextPosition(body)){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        try{
            double angle = body.getAngle();
            PositionPairModel.Position position = new PositionPairModel.Position();
            position = body.getStart();
            PositionPairModel.Position resultPosition = service.calculateNextPosition(position, angle);
            if(resultPosition.getLng()>180||resultPosition.getLng()<-180||resultPosition.getLat()>90||resultPosition.getLat()<-90){
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(resultPosition, HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/uuid")
    public ResponseEntity<Object> getUuid() {
        try {
            return new ResponseEntity<>("s2294072", HttpStatus.OK);
        }
        catch(Exception e){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/isInRegion")
    public ResponseEntity<Object> isInRegion(@RequestBody InRegionModel body) {
        // Check if the body or the region is null
        if (body == null || body.getRegion() == null || body.getRegion().getVertices() == null||body.getRegion().getName()==null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<PositionPairModel.Position> vertices = body.getRegion().getVertices();

        // Check if vertices are valid
        if (!allChecks.checkPolygonVertices(vertices)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
//
//        // Check if the position is present
        if (body.getPosition() == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        PositionPairModel.Position position = body.getPosition();

        try {
            boolean isInPolygon = service.ifInPolygon(position, vertices);
            boolean isOnEdge = service.isOnEdge(position, vertices);
            return new ResponseEntity<>((isOnEdge || isInPolygon), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    @Autowired
    private AllowedRestaurants allowedRestaurants;

    @Autowired
    private RestaurantScheduleStore restaurantScheduleStore;

    @PostMapping("validateOrder")
    public ResponseEntity<Object> validateOrder(@RequestBody OrderModel body) {
        try {
            Boolean isValid = allChecks.checkOrder(body);
            if (!isValid) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            PizzaModel[] pizzas = body.getPizzasInOrder().toArray(new PizzaModel[0]);

            // Check if the pizzas are empty
            if (pizzas.length == 0) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("EMPTY_ORDER", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Parse the order date to determine the day of the week
            LocalDate orderDate = LocalDate.parse(body.getOrderDate(), DateTimeFormatter.ISO_DATE);
            DayOfWeek orderDay = orderDate.getDayOfWeek();

            // Determine the restaurant name from the first pizza

            String restaurantName = allowedRestaurants.getRestaurantNameFromPizza(pizzas[0].getName());
            if (restaurantName == null) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("PIZZA_NOT_DEFINED", "INVALID"),
                        HttpStatus.OK
                );
            }
            // Validate pizza names
            if (!allowedRestaurants.arePizzaNamesValid(List.of(pizzas))) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("PIZZA_NOT_DEFINED", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Validate that all pizzas belong to the same restaurant
            boolean isSingleRestaurant = allowedRestaurants.arePizzasFromSameRestaurant(List.of(pizzas));

            if (!isSingleRestaurant) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("PIZZA_FROM_MULTIPLE_RESTAURANTS", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Check if the restaurant is open on the order day
            if (!restaurantScheduleStore.isPizzaAvailable(pizzas[0].getName(), orderDay)) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("RESTAURANT_CLOSED", "INVALID"),
                        HttpStatus.OK
                );
            }



            // Validate pizza prices
            if (!allowedRestaurants.arePizzaPricesValid(List.of(pizzas))) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("PRICE_FOR_PIZZA_INVALID", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Check the maximum pizza count
            if (pizzas.length > 4) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("MAX_PIZZA_COUNT_EXCEEDED", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Validate the total price
            double totalPrice = List.of(pizzas).stream().mapToDouble(PizzaModel::getPriceInPence).sum();
            if (totalPrice != body.getPriceTotalInPence() - 100) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("TOTAL_INCORRECT", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Validate CVV length
            if (body.getCreditCardInformation().getCvv().length() != 3 || !body.getCreditCardInformation().getCvv().matches("\\d+")) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("CVV_INVALID", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Validate credit card expiry
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            String expiryDate = body.getCreditCardInformation().getCreditCardExpiry();
            String[] expiryParts = expiryDate.split("/");

            int month = Integer.parseInt(expiryParts[0]);
            if (month < 1 || month > 12) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("EXPIRY_DATE_INVALID", "INVALID"),
                        HttpStatus.OK
                );
            }

            YearMonth cardExpiry = YearMonth.parse(expiryDate, formatter);

// Check if the expiry date is in the past
            if (cardExpiry.isBefore(YearMonth.now())) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("EXPIRY_DATE_INVALID", "INVALID"),
                        HttpStatus.OK
                );
            }

            // Validate credit card number length
            if (body.getCreditCardInformation().getCreditCardNumber().length() != 16 || !body.getCreditCardInformation().getCreditCardNumber().matches("\\d+")) {
                return new ResponseEntity<>(
                        new OrderValidationResponse("CARD_NUMBER_INVALID", "INVALID"),
                        HttpStatus.OK
                );
            }

            // If all validations pass, return a success response
            return new ResponseEntity<>(
                    new OrderValidationResponse("NO_ERROR", "VALID"),
                    HttpStatus.OK
            );
        } catch (Exception e) {
            e.printStackTrace(); // Log the full stack trace
            System.out.println("Error occurred: " + e.getMessage());
            return new ResponseEntity<>(
                    new OrderValidationResponse("UNDEFINED", "INVALID"),
                    HttpStatus.OK
            );
        }
    }

    static class Node {
        PositionPairModel.Position position;
        double g; // Cost from start to this node
        double h; // Heuristic cost to destination
        Node parent; // Parent node for path reconstruction

        public Node(PositionPairModel.Position position, double g, double h, Node parent) {
            this.position = position;
            this.g = g;
            this.h = h;
            this.parent = parent;
        }

        public double getF() {
            return g + 2*h; // Total cost
        }

        public PositionPairModel.Position getPosition() {
            return position;
        }
    }



    @Autowired
    private RestaurantLocationStore locationStore;
    @Autowired
    private ZoneService zoneService;

    @PostMapping("calcDeliveryPath")
    public ResponseEntity<Object> calcDeliveryPath(@RequestBody OrderModel body) {
        ResponseEntity<Object> validationResponse = validateOrder(body);

        // Extract the order validation response body
        OrderValidationResponse validationResponseBody = (OrderValidationResponse) validationResponse.getBody();

        // Check if the order status is not "VALID"
        if (validationResponseBody == null || !"VALID".equals(validationResponseBody.getOrderStatus())) {
            return new ResponseEntity<>(
                    HttpStatus.BAD_REQUEST
            );
        }

        // Initialize parameters
        List<Double> allowedAngles = List.of(
                0.0, 22.5, 45.0, 67.5, 90.0, 112.5, 135.0, 157.5,
                180.0, 202.5, 225.0, 247.5, 270.0, 292.5, 315.0, 337.5
        );

        PositionPairModel.Position start = locationStore.getLocationByPizzaName(
                body.getPizzasInOrder().get(0).getName()
        );

        PositionPairModel.Position goal = new PositionPairModel.Position();
        goal.setLatitude(55.944494); // Latitude
        goal.setLongitude(-3.186874); // Longitude

        // Open and Closed Lists
        PriorityQueue<Node> openList = new PriorityQueue<>(Comparator.comparingDouble(Node::getF));
        Set<PositionPairModel.Position> closedList = new HashSet<>();

        // Add start node
        Node startNode = new Node(start, 0, service.calculateDistance(start, goal), null);
        openList.add(startNode);

        int i = 0;
        while (!openList.isEmpty()) {
            // Get the node with the lowest f value
            Node currentNode = openList.poll();

            // If the goal is within 0.00015 distance, reconstruct the path
            if (service.calculateDistance(currentNode.position, goal) <= 0.00015) {
                List<PositionPairModel.Position> path = AllService.reconstructPath(currentNode);
                return new ResponseEntity<>(path, HttpStatus.OK);
            }

            closedList.add(currentNode.position);

            // Calculate the bearing from the current node to the goal
            double targetBearing = service.calculateBearing(currentNode.position, goal);

            // Get the 5 closest angles to the target bearing
            List<Double> selectedAngles = allowedAngles.stream()
                    .sorted(Comparator.comparingDouble(angle -> Math.abs(angle - targetBearing)))
                    .limit(16)//adjust this parameter for testing
                    .toList();

            // Generate neighbors for the selected angles
            for (double angle : selectedAngles) {
                PositionPairModel.Position neighbor = service.calculateNextPosition(currentNode.position, angle);

                // Skip if the neighbor is already processed (closedList) or is identical to the current position
                if (closedList.contains(neighbor) || neighbor.equals(currentNode.position)) {
                    continue;
                }

                // Check if the neighbor or the line to the neighbor crosses a no-fly zone
                boolean isInvalidNeighbor = zoneService.getNoFlyZones().stream().anyMatch(zone ->
                        AllService.doesLineIntersectPolygon(currentNode.position, neighbor, zone.getVertices()) ||
                                service.ifInPolygon(neighbor, zone.getVertices()));

                // Check for central area boundary rules
                if (isInvalidNeighbor ||
                        (service.ifInPolygon(currentNode.position, zoneService.getCentralArea().getVertices()) &&
                                !service.ifInPolygon(neighbor, zoneService.getCentralArea().getVertices()))) {
                    continue;
                }


                // Calculate costs
                double g = currentNode.g + 0.00015;
                double h = service.calculateDistance(neighbor, goal);

                // Check if the neighbor is already in the openList
                Node neighborNode = new Node(neighbor, g, h, currentNode);
                boolean alreadyInOpenList = openList.stream().anyMatch(node -> node.position.equals(neighbor));

                if (!alreadyInOpenList) {
                    openList.add(neighborNode);
                }
            }
            i++;
        }
        return new ResponseEntity<>("Goal not reached.", HttpStatus.BAD_REQUEST);
    }



    @PostMapping("calcDeliveryPathAsGeoJson")
    public ResponseEntity<Object> calcDeliveryPathAsGeoJson(@RequestBody OrderModel body) {
        // Validate the order
        ResponseEntity<Object> validationResponse = validateOrder(body);
        if (validationResponse.getStatusCode() != HttpStatus.OK) {
            return validationResponse;
        }

        // Generate the flight path
        ResponseEntity<Object> flightPathResponse = calcDeliveryPath(body);
        if (flightPathResponse.getStatusCode() != HttpStatus.OK) {
            return flightPathResponse;
        }

        // Extract the flight path from the response
        @SuppressWarnings("unchecked")
        List<PositionPairModel.Position> flightPath = (List<PositionPairModel.Position>) flightPathResponse.getBody();

        // Create GeoJSON structure
        Map<String, Object> geoJson = new HashMap<>();
        geoJson.put("type", "FeatureCollection");
        List<Map<String, Object>> features = new ArrayList<>();

        // Create a single LineString feature with all coordinates
        Map<String, Object> feature = new HashMap<>();
        feature.put("type", "Feature");

        Map<String, Object> geometry = new HashMap<>();
        geometry.put("type", "LineString");

        // Add all flight path coordinates
        List<List<Double>> coordinates = new ArrayList<>();
        for (PositionPairModel.Position position : flightPath) {
            coordinates.add(List.of(position.getLng(), position.getLat()));
        }
        geometry.put("coordinates", coordinates);

        feature.put("geometry", geometry);
        feature.put("properties", new HashMap<>()); // Add an empty properties field
        features.add(feature);

        geoJson.put("features", features);

        return new ResponseEntity<>(geoJson, HttpStatus.OK);
    }
}