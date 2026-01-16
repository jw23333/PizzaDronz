package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NextPositionModel {
    @JsonProperty("start")
    private PositionPairModel.Position start;

    @JsonProperty("angle")
    private double angle;

    // Getters and setters
    public PositionPairModel.Position getStart() {
        return start;
    }

    public void setStart(PositionPairModel.Position start) {
        this.start = start;
    }

    public double getAngle() {
        return angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }
}