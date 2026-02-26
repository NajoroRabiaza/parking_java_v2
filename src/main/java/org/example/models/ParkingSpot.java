package org.example.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import org.example.enums.SpotType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ParkingSpot extends BaseEntity {

    private String spotNumber;
    private SpotType spotType;   // enum au lieu de String
    private boolean isOccupied;
    private int currentVehicleId;

    public ParkingSpot(String spotNumber, SpotType spotType) {
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.isOccupied = false;
    }

    // constructeur pratique quand on lit depuis la bdd avec un String
    public ParkingSpot(String spotNumber, String spotType) {
        this.spotNumber = spotNumber;
        this.spotType = SpotType.valueOf(spotType.toUpperCase());
        this.isOccupied = false;
    }

    @Override
    public String getDescription() {
        String status = isOccupied ? "OCCUPÉ" : "LIBRE";
        return "Place [" + spotNumber + "] - " + spotType + " - " + status;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}