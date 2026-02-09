package org.example.models;

import java.time.LocalDateTime;

public class Vehicle {
    private int id;
    private String plateNumber;      // Plaque d'immatriculation
    private String ownerName;         // Propriétaire
    private String vehicleType;       // Type: voiture, moto, camion
    private LocalDateTime entryTime;  // Heure d'entrée
    private LocalDateTime exitTime;   // Heure de sortie (null si encore garé)
    private int parkingSpotId;        // ID de la place de parking

    public Vehicle() {}

    public Vehicle(String plateNumber, String ownerName, String vehicleType) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.vehicleType = vehicleType;
        this.entryTime = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }

    public int getParkingSpotId() { return parkingSpotId; }
    public void setParkingSpotId(int parkingSpotId) { this.parkingSpotId = parkingSpotId; }

    @Override
    public String toString() {
        return "Vehicle [Plaque=" + plateNumber + ", Propriétaire=" + ownerName + 
               ", Type=" + vehicleType + "]";
    }
}