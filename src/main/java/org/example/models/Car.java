package org.example.models;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.example.enums.VehicleType;

// classe fille de Vehicle - represente une voiture
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class Car extends Vehicle {

    public Car(String plateNumber, String ownerName) {
        super(plateNumber, ownerName);
    }

    // polymorphisme - chaque sous-classe retourne son propre type
    @Override
    public VehicleType getVehicleType() {
        return VehicleType.VOITURE;
    }
}
    // constructeur avec client_id pour lier le vehicule a un client
    public Car(String plateNumber, String ownerName, int clientId) {
        super(plateNumber, ownerName, clientId);
    }
