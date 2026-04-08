package com.airline.model;

import java.util.ArrayList;
import java.util.List;

public class RouteResult {
    private boolean found;
    private List<Flight> flights;
    private List<String> cityPath;
    private double totalCost;
    private double totalDistance;
    private double totalDuration;

    public RouteResult() {
        this.found = false;
        this.flights = new ArrayList<>();
        this.cityPath = new ArrayList<>();
        this.totalCost = 0.0;
        this.totalDistance = 0.0;
        this.totalDuration = 0.0;
    }

    public boolean isFound() { return found; }
    public void setFound(boolean found) { this.found = found; }

    public List<Flight> getFlights() { return flights; }
    public void setFlights(List<Flight> flights) { this.flights = flights; }

    public List<String> getCityPath() { return cityPath; }
    public void setCityPath(List<String> cityPath) { this.cityPath = cityPath; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(double totalDistance) { this.totalDistance = totalDistance; }

    public double getTotalDuration() { return totalDuration; }
    public void setTotalDuration(double totalDuration) { this.totalDuration = totalDuration; }
}
