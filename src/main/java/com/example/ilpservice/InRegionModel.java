package com.example.ilpservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InRegionModel {
    @JsonProperty("position")
    private PositionPairModel.Position position;
    @JsonProperty("region")
    private Region region;
    public PositionPairModel.Position getPosition() {
        return position;
    }
    public void setPosition(PositionPairModel.Position position) {
        this.position = position;
    }
    public Region getRegion() {
        return region;
    }
    public void setRegion(Region region) {
        this.region = region;
    }


    public static class Region{
        @JsonProperty("name")
        private String name;
        @JsonProperty("vertices")
        private List<PositionPairModel.Position> vertices;
        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public List<PositionPairModel.Position> getVertices() {
            return vertices;
        }
        public void setVertices(List<PositionPairModel.Position> vertices) {
            this.vertices = vertices;
        }
    }
}
