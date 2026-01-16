package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public class PositionPairModel {
    private Position position1;
    private Position position2;

    // No-arg constructor
    public PositionPairModel() {}

    public void setPosition1(Position position1) {
        this.position1 = position1;
    }

    public void setPosition2(Position position2) {
        this.position2 = position2;
    }

    public Position getPosition1() {
        return position1;
    }

    public Position getPosition2() {
        return position2;
    }

    public static class Position {
        @JsonProperty("lng")
        private Double lng;
        @JsonProperty("lat")
        private Double lat;

        // No-arg constructor
        public Position() {}

        public void setLatitude(double latitude) {
            this.lat = latitude;
        }

        public void setLongitude(double longitude) {
            this.lng = longitude;
        }

        public Double getLat() {
            return lat;
        }

        public Double getLng() {
            return lng;
        }
        private static final double SCALE = 1e6; // Scaling factor for 6 decimal places

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true; // Same reference
            if (obj == null || getClass() != obj.getClass()) return false; // Null or different class
            Position position = (Position) obj;

            // Compare after rounding to 6 decimal places
            return Math.round(lat * SCALE) == Math.round(position.lat * SCALE) &&
                    Math.round(lng * SCALE) == Math.round(position.lng * SCALE);
        }

        @Override
        public int hashCode() {
            // Generate hash based on rounded values
            return Objects.hash(Math.round(lat * SCALE), Math.round(lng * SCALE));
        }
    }
}