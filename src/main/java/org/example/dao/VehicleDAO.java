package org.example.dao;

import org.example.models.*;
import org.example.enums.VehicleType;
import org.example.utils.Validator;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO extends BaseDAO<Vehicle> {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public boolean add(Vehicle vehicle) {
        if (!Validator.validerVehicule(vehicle.getPlateNumber(), vehicle.getOwnerName())) {
            return false;
        }
        String sql = "INSERT INTO vehicles(plate_number, owner_name, vehicle_type, entry_time, parking_spot_id) VALUES(?,?,?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType().name());
            pstmt.setString(4, vehicle.getEntryTime().format(formatter));
            pstmt.setInt(5, vehicle.getParkingSpotId());

            pstmt.executeUpdate();
            logSuccess("Véhicule ajouté : " + vehicle.getPlateNumber());
            return true;

        } catch (SQLException e) {
            logError("ajout véhicule", e.getMessage());
            return false;
        }
    }

    @Override
    public Vehicle getById(int id) {
        String sql = "SELECT * FROM vehicles WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToVehicle(rs);
            }

        } catch (SQLException e) {
            logError("lecture véhicule", e.getMessage());
        }
        return null;
    }

    @Override
    public List<Vehicle> getAll() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException e) {
            logError("lecture véhicules", e.getMessage());
        }
        return vehicles;
    }

    @Override
    public boolean update(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET plate_number = ?, owner_name = ?, vehicle_type = ?, parking_spot_id = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType().name());
            pstmt.setInt(4, vehicle.getParkingSpotId());
            pstmt.setInt(5, vehicle.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Véhicule modifié : " + vehicle.getPlateNumber());
                return true;
            }

        } catch (SQLException e) {
            logError("modification véhicule", e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Véhicule supprimé ID " + id);
                return true;
            }

        } catch (SQLException e) {
            logError("suppression véhicule", e.getMessage());
        }
        return false;
    }

    // recuperer les vehicules encore gares (pas de exit_time)
    public List<Vehicle> getCurrentlyParked() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE exit_time IS NULL";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException e) {
            logError("lecture véhicules garés", e.getMessage());
        }
        return vehicles;
    }

    // recherche par plaque
    public List<Vehicle> searchByPlate(String plate) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE plate_number LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + plate + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException e) {
            logError("recherche véhicule", e.getMessage());
        }
        return vehicles;
    }

    // marquer la sortie d'un vehicule
    public boolean markExit(int vehicleId) {
        String sql = "UPDATE vehicles SET exit_time = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, LocalDateTime.now().format(formatter));
            pstmt.setInt(2, vehicleId);

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Sortie enregistrée pour véhicule ID " + vehicleId);
                return true;
            }

        } catch (SQLException e) {
            logError("sortie véhicule", e.getMessage());
        }
        return false;
    }

    // convertir ResultSet en objet Vehicle
    // on utilise le polymorphisme ici - on cree la bonne sous-classe selon le type
    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        String typeStr = rs.getString("vehicle_type");
        VehicleType type = VehicleType.valueOf(typeStr.toUpperCase());

        // polymorphisme - on cree la bonne classe selon le type
        Vehicle v;
        switch (type) {
            case MOTO:
                v = new Moto();
                break;
            case CAMION:
                v = new Camion();
                break;
            default:
                v = new Car();
                break;
        }

        v.setId(rs.getInt("id"));
        v.setPlateNumber(rs.getString("plate_number"));
        v.setOwnerName(rs.getString("owner_name"));
        v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));

        String exitTimeStr = rs.getString("exit_time");
        if (exitTimeStr != null) {
            v.setExitTime(LocalDateTime.parse(exitTimeStr, formatter));
        }

        v.setParkingSpotId(rs.getInt("parking_spot_id"));
        return v;
    }
}
