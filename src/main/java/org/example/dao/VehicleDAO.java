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

        // verifier qu'aucun vehicule avec la meme plaque n'est deja gare
        // un vehicule avec exit_time NULL signifie qu'il est encore dans le parking
        String checkSql = "SELECT COUNT(*) FROM vehicles WHERE plate_number = ? AND exit_time IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, vehicle.getPlateNumber());

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.err.println("[ERREUR] Vehicule deja gare avec la plaque : "
                            + vehicle.getPlateNumber());
                    return false;
                }
            }

        } catch (SQLException e) {
            logError("verification doublon vehicule", e.getMessage());
            return false;
        }

        String sql = "INSERT INTO vehicles(plate_number, owner_name, vehicle_type, "
                   + "entry_time, parking_spot_id, client_id) VALUES(?,?,?,?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType().name());
            pstmt.setString(4, vehicle.getEntryTime().format(formatter));
            pstmt.setInt(5, vehicle.getParkingSpotId());
            pstmt.setInt(6, vehicle.getClientId());

            pstmt.executeUpdate();
            logSuccess("Vehicule ajoute : " + vehicle.getPlateNumber());
            return true;

        } catch (SQLException e) {
            logError("ajout vehicule", e.getMessage());
            return false;
        }
    }

    @Override
    public Vehicle getById(int id) {
        String sql = "SELECT * FROM vehicles WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSetToVehicle(rs);
            }

        } catch (SQLException e) {
            logError("lecture vehicule", e.getMessage());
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

            while (rs.next()) vehicles.add(mapResultSetToVehicle(rs));

        } catch (SQLException e) {
            logError("lecture vehicules", e.getMessage());
        }
        return vehicles;
    }

    @Override
    public boolean update(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET plate_number=?, owner_name=?, vehicle_type=?, parking_spot_id=?, client_id=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType().name());
            pstmt.setInt(4, vehicle.getParkingSpotId());
            pstmt.setInt(5, vehicle.getClientId());
            pstmt.setInt(6, vehicle.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Vehicule modifie : " + vehicle.getPlateNumber());
                return true;
            }

        } catch (SQLException e) {
            logError("modification vehicule", e.getMessage());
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
                logSuccess("Vehicule supprime ID " + id);
                return true;
            }

        } catch (SQLException e) {
            logError("suppression vehicule", e.getMessage());
        }
        return false;
    }

    // vehicules encore gares (pas de exit_time)
    public List<Vehicle> getCurrentlyParked() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE exit_time IS NULL";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) vehicles.add(mapResultSetToVehicle(rs));

        } catch (SQLException e) {
            logError("lecture vehicules gares", e.getMessage());
        }
        return vehicles;
    }

    /**
     * Recherche des vehicules par numero de plaque (recherche partielle).
     * Limite les resultats a 50 entrees pour eviter les surcharges memoire
     * sur un historique important.
     *
     * @param plate la chaine a rechercher dans le numero de plaque
     * @return la liste des vehicules dont la plaque contient la chaine
     */
    public List<Vehicle> searchByPlate(String plate) {
        if (plate == null || plate.trim().isEmpty()) return new ArrayList<>();

        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE plate_number LIKE ? LIMIT 50";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + plate.trim() + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) vehicles.add(mapResultSetToVehicle(rs));
            }

        } catch (SQLException e) {
            logError("recherche vehicule par plaque", e.getMessage());
        }
        return vehicles;
    }

    /**
     * Recupere tous les vehicules d'un client specifique
     * Utilise la relation client_id pour retrouver l'historique du client
     */
    public List<Vehicle> getByClientId(int clientId) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE client_id = ? ORDER BY entry_time DESC";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clientId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) vehicles.add(mapResultSetToVehicle(rs));

        } catch (SQLException e) {
            logError("vehicules par client", e.getMessage());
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
                logSuccess("Sortie enregistree pour vehicule ID " + vehicleId);
                return true;
            }

        } catch (SQLException e) {
            logError("sortie vehicule", e.getMessage());
        }
        return false;
    }

    /**
     * Retourne le nombre de vehicules par type dans l'historique complet.
     * Utilise par StatsView pour afficher la repartition par type.
     *
     * @param type le type de vehicule a compter
     * @return le nombre de vehicules de ce type, 0 en cas d'erreur
     */
    public int getVehicleCountByType(VehicleType type) {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE vehicle_type = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            logError("comptage vehicules par type", e.getMessage());
        }
        return 0;
    }

    /**
     * Retourne le nombre de vehicules actuellement gares par type.
     * Ne compte que les vehicules sans exit_time (encore dans le parking).
     *
     * @param type le type de vehicule a compter
     * @return le nombre de vehicules de ce type actuellement gares, 0 en cas d'erreur
     */
    public int getCurrentlyParkedCountByType(VehicleType type) {
        String sql = "SELECT COUNT(*) FROM vehicles "
                   + "WHERE vehicle_type = ? AND exit_time IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            logError("comptage vehicules gares par type", e.getMessage());
        }
        return 0;
    }

    // convertir ResultSet en objet Vehicle
    private Vehicle mapResultSetToVehicle(ResultSet rs) throws SQLException {
        String typeStr = rs.getString("vehicle_type");
        VehicleType type = VehicleType.valueOf(typeStr.toUpperCase());

        Vehicle v;
        switch (type) {
            case MOTO:   v = new Moto();   break;
            case CAMION: v = new Camion(); break;
            default:     v = new Car();    break;
        }

        v.setId(rs.getInt("id"));
        v.setPlateNumber(rs.getString("plate_number"));
        v.setOwnerName(rs.getString("owner_name"));
        v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));

        String exitTimeStr = rs.getString("exit_time");
        if (exitTimeStr != null) v.setExitTime(LocalDateTime.parse(exitTimeStr, formatter));

        v.setParkingSpotId(rs.getInt("parking_spot_id"));

        // on recupere aussi client_id - 0 si la colonne n'existe pas encore (ancien DB)
        try {
            v.setClientId(rs.getInt("client_id"));
        } catch (SQLException e) {
            v.setClientId(0);
        }

        return v;
    }
}
