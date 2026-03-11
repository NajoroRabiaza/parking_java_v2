package org.example.models;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.example.enums.VehicleType;

// classe fille de Vehicle - represente une moto
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class Moto extends Vehicle {

    public Moto(String plateNumber, String ownerName) {
        super(plateNumber, ownerName);
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.MOTO;
    }
}
    // constructeur avec client_id pour lier le vehicule a un client
    public Moto(String plateNumber, String ownerName, int clientId) {
        super(plateNumber, ownerName, clientId);
    }
