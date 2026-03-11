package org.example.models;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.example.enums.VehicleType;

// classe fille de Vehicle - represente un camion
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class Camion extends Vehicle {

    public Camion(String plateNumber, String ownerName) {
        super(plateNumber, ownerName);
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.CAMION;
    }
}
    // constructeur avec client_id pour lier le vehicule a un client
    public Camion(String plateNumber, String ownerName, int clientId) {
        super(plateNumber, ownerName, clientId);
    }
