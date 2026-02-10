package org.example.models;

public class ParkingSpot {
    private int id;
    private String spotNumber;        // Ex: A1, B2, C3
    private String spotType;          // Type: normal, handicapé, électrique
    private boolean isOccupied;       // Occupé ou libre
    private int currentVehicleId;     // ID du véhicule actuellement garé (0 si vide)

    public ParkingSpot() {}

    public ParkingSpot(String spotNumber, String spotType) {
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.isOccupied = false;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSpotNumber() { return spotNumber; }
    public void setSpotNumber(String spotNumber) { this.spotNumber = spotNumber; }

    public String getSpotType() { return spotType; }
    public void setSpotType(String spotType) { this.spotType = spotType; }

    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }

    public int getCurrentVehicleId() { return currentVehicleId; }
    public void setCurrentVehicleId(int currentVehicleId) { this.currentVehicleId = currentVehicleId; }

    @Override
    public String toString() {
        String status = isOccupied ? "OCCUPÉ" : "LIBRE";
        return "Place [" + spotNumber + "] - " + spotType + " - " + status;
    }
}