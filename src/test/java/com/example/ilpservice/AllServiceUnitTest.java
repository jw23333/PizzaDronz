package com.example.ilpservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
public class AllServiceUnitTest {

    @InjectMocks
    private AllService allService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_calculateEuclideanDistance() {
        PositionPairModel positionPair = new PositionPairModel();
        PositionPairModel.Position position1 = new PositionPairModel.Position();
        PositionPairModel.Position position2 = new PositionPairModel.Position();
        position1.setLatitude(1.0);
        position1.setLongitude(2.0);
        position2.setLatitude(1.0);
        position2.setLongitude(4.0);
        positionPair.setPosition1(position1);
        positionPair.setPosition2(position2);
        assertEquals(2,allService.calculateEuclideanDistance(positionPair));
    }

    @Test
    public void test_calculateNextPosition(){
        PositionPairModel.Position start = new PositionPairModel.Position();
        double angle = 0.0;
        start.setLatitude(0.0);
        start.setLongitude(0.0);
        PositionPairModel.Position result = allService.calculateNextPosition(start,angle);
        assertEquals(result.getLat(),0.0);
        assertEquals(result.getLng(),0.00015);
    }

    @Test
    public void test_ifInPolygon(){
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
        PositionPairModel.Position position = new PositionPairModel.Position();
        position.setLatitude(45.5);
        position.setLongitude(14.0);
        assertTrue(allService.ifInPolygon(position,vertices));

        PositionPairModel.Position outsidePolygon = new PositionPairModel.Position();
        outsidePolygon.setLatitude(0.0);
        outsidePolygon.setLongitude(0.0);
        assertFalse(allService.ifInPolygon(outsidePolygon,vertices));
    }

    @Test
    public void test_isOnEdge(){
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
        PositionPairModel.Position position = new PositionPairModel.Position();
        position.setLatitude(45.5);
        position.setLongitude(13.5);
        assertTrue(allService.isOnEdge(position,vertices));
        PositionPairModel.Position notOnLine = new PositionPairModel.Position();
        notOnLine.setLatitude(40.0);
        notOnLine.setLongitude(40.0);
        assertFalse(allService.isOnEdge(notOnLine,vertices));
    }

    @Test
    public void test_pointOnLine(){
        PositionPairModel.Position point = new PositionPairModel.Position();
        PositionPairModel.Position v1 = new PositionPairModel.Position();
        PositionPairModel.Position v2 = new PositionPairModel.Position();
        point.setLatitude(45.5);
        point.setLongitude(13.5);
        v1.setLatitude(45.0);
        v1.setLongitude(13.0);
        v2.setLatitude(46.0);
        v2.setLongitude(14.0);
        assertTrue(allService.pointOnLine(point,v1,v2));
        PositionPairModel.Position notOnLine = new PositionPairModel.Position();
        notOnLine.setLatitude(40.0);
        notOnLine.setLongitude(40.0);
        assertFalse(allService.pointOnLine(notOnLine,v1,v2));
    }

    @Test
    public void test_CalculateBearing(){
        PositionPairModel.Position point = new PositionPairModel.Position();
        PositionPairModel.Position endPoint = new PositionPairModel.Position();
        point.setLatitude(0.0);
        point.setLongitude(0.0);
        endPoint.setLatitude(45.0);
        endPoint.setLongitude(45.0);
        assertEquals(45.0, allService.calculateBearing(point,endPoint));

    }

    @Test
    public void test_doesLineIntersectPolygon() {
        PositionPairModel.Position p1 = new PositionPairModel.Position();
        PositionPairModel.Position p2 = new PositionPairModel.Position();
        List<PositionPairModel.Position> vertices = new ArrayList<>();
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
        p1.setLatitude(45.25);
        p1.setLongitude(12.5);
        p2.setLatitude(45.75);
        p2.setLongitude(14.5);
        assertTrue(allService.doesLineIntersectPolygon(p1,p2,vertices));
    }

    @Test
    public void test_ReconstructPath() {
        PositionPairModel.Position point1 = new PositionPairModel.Position();
        point1.setLatitude(45.0);
        point1.setLongitude(13.0);

        PositionPairModel.Position point2 = new PositionPairModel.Position();
        point2.setLatitude(46.0);
        point2.setLongitude(14.0);

        PositionPairModel.Position point3 = new PositionPairModel.Position();
        point3.setLatitude(47.0);
        point3.setLongitude(15.0);

        IlpController.Node mother = new IlpController.Node(point1, 1.0, 1.0, null);
        IlpController.Node next1 = new IlpController.Node(point2, 1.0, 1.0, mother);
        IlpController.Node next2 = new IlpController.Node(point3, 1.0, 1.0, next1);

        List<PositionPairModel.Position> path = allService.reconstructPath(next2);

        // Assert the path size
        assertEquals(3, path.size());

        // Assert the path contents
        assertEquals(point1, path.get(0)); // Compare positions
        assertEquals(point2, path.get(1)); // Compare positions
        assertEquals(point3, path.get(2)); // Compare positions
    }

    @Test
    public void test_doLineSegmentsIntersect(){
        PositionPairModel.Position p1 = new PositionPairModel.Position();
        PositionPairModel.Position p2 = new PositionPairModel.Position();
        PositionPairModel.Position q1 = new PositionPairModel.Position();
        PositionPairModel.Position q2 = new PositionPairModel.Position();
        p1.setLatitude(2.0);
        p1.setLongitude(1.0);
        p2.setLatitude(2.0);
        p2.setLongitude(3.0);
        q1.setLatitude(3.0);
        q1.setLongitude(2.0);
        q2.setLatitude(1.0);
        q2.setLongitude(2.0);
        assertTrue(allService.doLineSegmentsIntersect(p1,p2,q1,q2));

        PositionPairModel.Position r1 = new PositionPairModel.Position();
        PositionPairModel.Position r2 = new PositionPairModel.Position();
        r1.setLatitude(10.0);
        r1.setLongitude(10.0);
        r2.setLatitude(15.0);
        r2.setLongitude(15.0);
        assertFalse(allService.doLineSegmentsIntersect(p1,p2,r1,r2));
    }

}
