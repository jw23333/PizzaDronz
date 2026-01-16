package com.example.ilpservice;

import java.util.ArrayList;
import java.util.List;

@org.springframework.stereotype.Service
public class AllService {
    public double calculateEuclideanDistance(PositionPairModel p) {
        double lat1 = p.getPosition1().getLat();
        double lng1 = p.getPosition1().getLng();
        double lat2 = p.getPosition2().getLat();
        double lng2 = p.getPosition2().getLng();
        double lngDifference = lng1 - lng2;
        double latDifference = lat1 - lat2;

        return Math.sqrt(Math.pow(latDifference, 2) + Math.pow(lngDifference, 2));
    }
    public String returnID(){
        return "s2294072";
    }
    public double calculateDistance(PositionPairModel.Position p1, PositionPairModel.Position p2) {
        double lat1 = p1.getLat();
        double lng1 = p1.getLng();
        double lat2 = p2.getLat();
        double lng2 = p2.getLng();
        double lngDifference = lng1 - lng2;
        double latDifference = lat1 - lat2;
        return Math.sqrt(Math.pow(latDifference, 2) + Math.pow(lngDifference, 2));
    }

    public PositionPairModel.Position calculateNextPosition(PositionPairModel.Position startPosition, double angle) {
        double startLng = startPosition.getLng();
        double startLat = startPosition.getLat();
        double endLng = startLng+Math.cos(Math.toRadians(angle))*0.00015;
        double endLat = startLat+Math.sin(Math.toRadians(angle))*0.00015;
        PositionPairModel.Position nextPosition = new PositionPairModel.Position();
        nextPosition.setLongitude(endLng);
        nextPosition.setLatitude(endLat);
        return nextPosition;
    }

    public boolean ifInPolygon(PositionPairModel.Position position, List<PositionPairModel.Position> vertices) {
        // Check if the point matches any vertex
        for (PositionPairModel.Position vertex : vertices) {
            if (Math.abs(position.getLat() - vertex.getLat()) < 1e-6 &&
                    Math.abs(position.getLng() - vertex.getLng()) < 1e-6) {
                return true; // Point is exactly on a vertex
            }
        }

        int n = vertices.size();
        int numOfIntersections = 0;

        // Iterate through each edge of the polygon, ignoring the last duplicate vertex
        for (int i = 1, j = 0; i < n ; j++,i++) {
            double xi = vertices.get(i).getLng(), yi = vertices.get(i).getLat();
            double xj = vertices.get(j).getLng(), yj = vertices.get(j).getLat();

            // Check if the ray intersects with the edge
            boolean intersect = ((yi > position.getLat()) != (yj > position.getLat())) &&
                    (position.getLng() < (xj - xi) * (position.getLat() - yi) / (yj - yi) + xi);

            if (intersect) {
                numOfIntersections++;
            }
        }

        // Return true if the number of intersections is odd (inside), false if even (outside)
        return numOfIntersections % 2 != 0;
    }

    public boolean isOnEdge(PositionPairModel.Position position, List<PositionPairModel.Position> vertices) {
        int n = vertices.size()-1; // Ignore the last duplicate vertex
        for (int i = 0; i < n; i++) {
            PositionPairModel.Position v1 = vertices.get(i);
            PositionPairModel.Position v2 = vertices.get(i + 1);
            if (pointOnLine(position, v1, v2)) {
                return true;
            }
        }
        return false;
    }
    public boolean pointOnLine(PositionPairModel.Position point, PositionPairModel.Position v1, PositionPairModel.Position v2) {
        double crossProduct = (point.getLat() - v1.getLat()) * (v2.getLng() - v1.getLng())
                - (point.getLng() - v1.getLng()) * (v2.getLat() - v1.getLat());
        if (Math.abs(crossProduct) > 1e-6) {
            return false;
        }
        double dotProduct = (point.getLng() - v1.getLng()) * (v2.getLng() - v1.getLng())
                + (point.getLat() - v1.getLat()) * (v2.getLat() - v1.getLat());
        if (dotProduct < 0) {
            return false;
        }
        return true;
    }
    public double calculateBearing(PositionPairModel.Position position, PositionPairModel.Position endPosition) {
        double deltaX = endPosition.getLng() - position.getLng();
        double deltaY = endPosition.getLat() - position.getLat();
        double bearing = Math.toDegrees(Math.atan2(deltaY, deltaX));
        return (bearing + 360) % 360; // Normalize to 0-360
    }

    public static List<PositionPairModel.Position> reconstructPath(IlpController.Node node) {
        List<PositionPairModel.Position> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node.position); // Add to the start of the list
            node = node.parent;
        }

        return path;
    }
    public static boolean doesLineIntersectPolygon(PositionPairModel.Position p1, PositionPairModel.Position p2, List<PositionPairModel.Position> polygonVertices) {
        for (int i = 0; i < polygonVertices.size(); i++) {
            PositionPairModel.Position v1 = polygonVertices.get(i);
            PositionPairModel.Position v2 = polygonVertices.get((i + 1) % polygonVertices.size()); // Next vertex (wrap around)

            if (doLineSegmentsIntersect(p1, p2, v1, v2)) {
                return true; // Line intersects this edge
            }
        }
        return false; // No intersections
    }
    //This function works by if 2 line segments intersect, it means the points are all on different sides of the line, determined by orientation
    public static boolean doLineSegmentsIntersect(PositionPairModel.Position p1, PositionPairModel.Position p2,
                                                  PositionPairModel.Position q1, PositionPairModel.Position q2) {
        return (orientation(p1, p2, q1) != orientation(p1, p2, q2)) &&
                (orientation(q1, q2, p1) != orientation(q1, q2, p2));
    }

    // Calculate orientation of three points
    public static int orientation(PositionPairModel.Position p, PositionPairModel.Position q, PositionPairModel.Position r) {
        double val = (q.getLng() - p.getLng()) * (r.getLat() - q.getLat()) -
                (q.getLat() - p.getLat()) * (r.getLng() - q.getLng());
        if (val == 0) return 0; // Collinear
        return (val > 0) ? 1 : 2; // Clockwise or Counterclockwise
    }
}
