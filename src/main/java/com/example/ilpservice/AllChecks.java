package com.example.ilpservice;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Component
public class AllChecks {

    // Check latitude and longitude ranges
    public boolean checkLngLatRange(PositionPairModel body) {
        if (body == null || body.getPosition1() == null || body.getPosition2() == null||body.getPosition1().getLat()==null||body.getPosition2().getLat()==null||body.getPosition1().getLng()==null||body.getPosition2().getLng()==null) {

            return false; // Check if data types are valid
        }
        if (body.getPosition1().getLat() > 90 || body.getPosition1().getLat() < -90
                || body.getPosition2().getLat() > 90 || body.getPosition2().getLat() < -90
                || body.getPosition1().getLng() > 180 || body.getPosition1().getLng() < -180
                || body.getPosition2().getLng() > 180 || body.getPosition2().getLng() < -180) {
            return false;
        }
        return true;
    }
    public boolean checkNextPosition(NextPositionModel nextPosition) {
        if (nextPosition==null||nextPosition.getStart()==null||nextPosition.getStart().getLat()==null||nextPosition.getStart().getLng()==null) {
            return false;
        }
        if(nextPosition.getAngle()>360||nextPosition.getAngle()<0){
            return false;
        }
        if(nextPosition.getStart().getLat()>90||nextPosition.getStart().getLat()<-90||nextPosition.getStart().getLng()>180||nextPosition.getStart().getLng()<-180){
            return false;
        }
        return true;
    }

    public boolean checkPolygonVertices(List<PositionPairModel.Position> vertices) {
        // Check if each vertex has valid lat and lng values
        for (PositionPairModel.Position position : vertices) {
            if (position.getLng() == null || position.getLat() == null) {
                return false; // Catch null lat or lng values
            }
            if (position.getLng() > 180 || position.getLng() < -180 ||
                    position.getLat() > 90 || position.getLat() < -90) {
                return false; // Check if lat/lng values are within valid ranges
            }
        }

        // Ensure there are at least 5 vertices (including the duplicate to close the polygon)
        if (vertices.size() < 5) {
            return false; // Not enough vertices for a valid polygon
        }

        // Check if the first and last vertices are the same to ensure the polygon is closed
        PositionPairModel.Position first = vertices.get(0);
        PositionPairModel.Position last = vertices.get(vertices.size() - 1);
        if (!first.getLat().equals(last.getLat()) || !first.getLng().equals(last.getLng())) {
            return false; // First and last vertex are not the same
        }

        // Ensure no internal vertices (excluding first and last) are the same
        for (int i = 1; i < vertices.size() - 1; i++) {
            for (int j = i + 1; j < vertices.size() - 1; j++) {
                if (vertices.get(i).getLat().equals(vertices.get(j).getLat()) &&
                        vertices.get(i).getLng().equals(vertices.get(j).getLng())) {
                    return false; // Found two identical internal vertices
                }
            }
        }

        // Check for collinearity using slope: Ensure that not all points lie on the same line
        for (int i = 1; i < vertices.size() - 2; i++) {
            double x1 = vertices.get(i - 1).getLng();
            double y1 = vertices.get(i - 1).getLat();
            double x2 = vertices.get(i).getLng();
            double y2 = vertices.get(i).getLat();
            double x3 = vertices.get(i + 1).getLng();
            double y3 = vertices.get(i + 1).getLat();

            // Check if the slopes between consecutive points are the same (collinear check)
            if (areCollinear(x1, y1, x2, y2, x3, y3)) {
                return false;
            }
        }


        return true;
    }

    private boolean areCollinear(double x1, double y1, double x2, double y2, double x3, double y3) {
        // Check if the area of the triangle formed by the points is zero (collinearity condition)
        return Math.abs((y2 - y1) * (x3 - x2) - (y3 - y2) * (x2 - x1)) < 1e-6;
    }

    public boolean checkOrder(OrderModel order) {
        if(order==null || order.getOrderNo()==null || order.getOrderDate()==null || order.getPizzasInOrder()==null || order.getPriceTotalInPence()==null||(!checkPizzaMissingFields(order))
        ||order.getCreditCardInformation()==null||order.getCreditCardInformation().getCreditCardExpiry()==null||order.getCreditCardInformation().getCreditCardNumber()==null||
                order.getCreditCardInformation().getCvv()==null){
            return false;
        }
        return true;
    }
    public boolean checkPizzaMissingFields(OrderModel order) {
        List<PizzaModel> pizzas = order.getPizzasInOrder();
        for (PizzaModel pizza : pizzas) {
            if(pizza.getName()==null||pizza.getPriceInPence()==0){
                return false;
            }
        }
        return true;
    }

}