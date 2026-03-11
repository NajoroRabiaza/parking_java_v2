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

    // lien avec le client proprietaire du vehicule
    // client_id = 0 signifie "client non identifie" (client occasionnel sans compte)
    private int clientId;

    public Vehicle(String plateNumber, String ownerName) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.entryTime = LocalDateTime.now();
        this.clientId = 0; // pas de client lie par defaut
    }

    // constructeur avec client - pour lier le vehicule a un client existant
    public Vehicle(String plateNumber, String ownerName, int clientId) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.entryTime = LocalDateTime.now();
        this.clientId = clientId;
    }

    // methode abstraite - chaque sous-classe retourne son type
    public abstract VehicleType getVehicleType();

    @Override
    public String getDescription() {
        return "Vehicule [" + plateNumber + "] - " + getVehicleType() + " - " + ownerName;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
