package com.example.ilpservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AllChecksUnitTest {
    @InjectMocks
    private AllChecks allChecks;
    private PositionPairModel testPositionPairModel;

    @BeforeEach
    public void setup(){
        MockitoAnnotations.openMocks(this);
        testPositionPairModel = new PositionPairModel();
        PositionPairModel.Position position1 = new PositionPairModel.Position();
        PositionPairModel.Position position2 = new PositionPairModel.Position();
        position1.setLatitude(45.0);
        position1.setLongitude(13.0);
        position2.setLatitude(45.0);
        position2.setLongitude(13.0);
        testPositionPairModel.setPosition1(position1);
        testPositionPairModel.setPosition2(position2);
    }

    @Test
    public void test_LngLatRange(){
        assertTrue(allChecks.checkLngLatRange(testPositionPairModel));
        PositionPairModel.Position outOfRange = new PositionPairModel.Position();
        outOfRange.setLatitude(500.0);
        outOfRange.setLongitude(200.0);
        testPositionPairModel.setPosition1(outOfRange);
        assertFalse(allChecks.checkLngLatRange(testPositionPairModel));
    }

    @Test
    public void test_null(){
        testPositionPairModel.setPosition1(new PositionPairModel.Position());
        assertFalse(allChecks.checkLngLatRange(testPositionPairModel));
    }

    @Test
    public void test_checkNextPosition(){
        NextPositionModel nextPositionModel = new NextPositionModel();
        PositionPairModel.Position startPosition = new PositionPairModel.Position();
        startPosition.setLatitude(-900.0);
        startPosition.setLongitude(-180.0);
        nextPositionModel.setStart(startPosition);
        nextPositionModel.setAngle(180.0);//This is an illegal next position
        assertFalse(allChecks.checkNextPosition(nextPositionModel));
        startPosition.setLatitude(50.0);
        startPosition.setLongitude(50.0);
        nextPositionModel.setStart(startPosition);//This is a legal next position
        nextPositionModel.setAngle(90.0);
        assertTrue(allChecks.checkNextPosition(nextPositionModel));
    }

    @Test
    public void test_checkPolygonVertices(){
        List<PositionPairModel.Position> vertices = new ArrayList<>();

        // Define the coordinates
        double[][] coordinates = {
                {45.0, 13.0}, // First coordinate
                {46.0, 14.0},
                {45.5, 15.0},
                {44.5, 14.5},
                {45.0, 13.0} // Closing the polygon (same as the first)
        };

        // Create Position objects and add them to the list
        for (double[] coord : coordinates) {
            PositionPairModel.Position position = new PositionPairModel.Position();
            position.setLatitude(coord[0]);
            position.setLongitude(coord[1]);
            vertices.add(position);
        }
        assertTrue(allChecks.checkPolygonVertices(vertices));
        //Now remove the last coordinate so the region is not closed
        vertices.remove(vertices.size()-1);
        assertFalse(allChecks.checkPolygonVertices(vertices));
    }

    @Test//this checks whether the function detects colinear points
    public void test_checkPolygonEdgesColinear(){
        List<PositionPairModel.Position> vertices = new ArrayList<>();
        List<PositionPairModel.Position> nonColinearVertices = new ArrayList<>();
        double[][] coordinates = {
                {45.0, 13.0},
                {46.0, 13.0},
                {47.0, 13.0},
                {48.0, 13.0},
                {45.0, 13.0},
        };
        for (double[] coord : coordinates) {
            PositionPairModel.Position position = new PositionPairModel.Position();
            position.setLatitude(coord[0]);
            position.setLongitude(coord[1]);
            vertices.add(position);
        }
        assertFalse(allChecks.checkPolygonVertices(vertices));
        double[][] nonColinearCoordinates = {
                {1,0},
                {10,3},
                {8,5},
                {5,19},
                {1,0},
        };//These are perfectly legal vertices that are not colienar
        for (double[] coord : nonColinearCoordinates) {
            PositionPairModel.Position position1 = new PositionPairModel.Position();
            position1.setLatitude(coord[0]);
            position1.setLongitude(coord[1]);
            nonColinearVertices.add(position1);
        }
        assertTrue(allChecks.checkPolygonVertices(nonColinearVertices));
    }

    @Test
    public void test_checkPizzaMissingFields(){
        OrderModel order = new OrderModel();
        PizzaModel pizza = new PizzaModel();
        pizza.setPriceInPence(100);
        pizza.setName(null);
        List<PizzaModel> pizzas = new ArrayList<>();
        pizzas.add(pizza);
        order.setPizzasInOrder(pizzas);
        assertFalse(allChecks.checkPizzaMissingFields(order));
    }
}
