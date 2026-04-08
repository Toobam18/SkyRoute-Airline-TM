package com.airline.model;

public class Flight {
    private String flightId;
    private int source;
    private int destination;
    private String sourceName;
    private String destinationName;
    private String sourceIata;
    private String destinationIata;
    private double cost;
    private double distance;
    private double duration;
    private int seatsAvailable;

    public Flight() {}

    public Flight(String flightId, int source, int destination,
                  String sourceName, String destinationName,
                  String sourceIata, String destinationIata,
                  double cost, double distance, double duration, int seatsAvailable) {
        this.flightId = flightId;
        this.source = source;
        this.destination = destination;
        this.sourceName = sourceName;
        this.destinationName = destinationName;
        this.sourceIata = sourceIata;
        this.destinationIata = destinationIata;
        this.cost = cost;
        this.distance = distance;
        this.duration = duration;
        this.seatsAvailable = seatsAvailable;
    }

    public String getFlightId() { return flightId; }
    public void setFlightId(String flightId) { this.flightId = flightId; }

    public int getSource() { return source; }
    public void setSource(int source) { this.source = source; }

    public int getDestination() { return destination; }
    public void setDestination(int destination) { this.destination = destination; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getDestinationName() { return destinationName; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }

    public String getSourceIata() { return sourceIata; }
    public void setSourceIata(String sourceIata) { this.sourceIata = sourceIata; }

    public String getDestinationIata() { return destinationIata; }
    public void setDestinationIata(String destinationIata) { this.destinationIata = destinationIata; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }

    public int getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(int seatsAvailable) { this.seatsAvailable = seatsAvailable; }
}
