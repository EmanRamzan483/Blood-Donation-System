package com.blooddonation.models;

/**
 * Location model.
 */
public class Location {
    private int locationId;
    private String city;
    private String area;

    public Location() {}

    public Location(int locationId, String city, String area) {
        this.locationId = locationId;
        this.city = city;
        this.area = area;
    }

    public int getLocationId() { return locationId; }
    public void setLocationId(int locationId) { this.locationId = locationId; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    @Override
    public String toString() { return city + " - " + area; }
}
