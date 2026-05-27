package org.example.models;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.example.enums.VehicleType;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class Moto extends Vehicle {

    public Moto(String plateNumber, String ownerName) {
        super(plateNumber, ownerName);
    }

    public Moto(String plateNumber, String ownerName, int clientId) {
        super(plateNumber, ownerName, clientId);
    }

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.MOTO;
    }
}