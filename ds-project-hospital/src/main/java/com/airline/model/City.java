package com.airline.model;

public class City {
    private int id;
    private String name;
    private String iataCode;
    private double latitude;
    private double longitude;

    public City() {}

    public City(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public City(int id, String name, String iataCode, double latitude, double longitude) {
        this.id = id;
        this.name = name;
        this.iataCode = iataCode;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIataCode() { return iataCode; }
    public void setIataCode(String iataCode) { this.iataCode = iataCode; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    @Override
    public String toString() {
        return "[" + id + "] " + name + (iataCode == null ? "" : " (" + iataCode + ")");
    }
}
