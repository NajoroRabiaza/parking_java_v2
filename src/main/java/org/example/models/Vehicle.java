package org.example.models;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.example.enums.VehicleType;
import java.time.LocalDateTime;

// classe abstraite - on peut pas faire new Vehicle() directement
// faut passer par Car, Moto ou Camion
@Getter
@Setter
@NoArgsConstructor
public abstract class Vehicle extends BaseEntity {

    private String plateNumber;
    private String ownerName;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private int parkingSpotId;

    public Vehicle(String plateNumber, String ownerName) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.entryTime = LocalDateTime.now();
    }

    // methode abstraite - chaque sous-classe retourne son type
    public abstract VehicleType getVehicleType();

    // methode heritee de BaseEntity
    @Override
    public String getDescription() {
        return "Vehicule [" + plateNumber + "] - " + getVehicleType() + " - " + ownerName;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}