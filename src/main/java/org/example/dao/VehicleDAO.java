package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.models.Vehicle;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    
    //Ajouter un nouveau véhicule
    public boolean addVehicle(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles(plate_number, owner_name, vehicle_type, entry_time, parking_spot_id) VALUES(?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType());
            pstmt.setString(4, vehicle.getEntryTime().format(formatter));
            pstmt.setInt(5, vehicle.getParkingSpotId());
            
            pstmt.executeUpdate();
            System.out.println("✓ Véhicule ajouté : " + vehicle.getPlateNumber());
            return true;
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur ajout véhicule : " + e.getMessage());
            return false;
        }
    }

    
    // Recuperer tous les véhicules 
    public List<Vehicle> getAllVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";

        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Vehicle v = new Vehicle();
                v.setId(rs.getInt("id"));
                v.setPlateNumber(rs.getString("plate_number"));
                v.setOwnerName(rs.getString("owner_name"));
                v.setVehicleType(rs.getString("vehicle_type"));
                v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));
                
                String exitTimeStr = rs.getString("exit_time");
                if (exitTimeStr != null) {
                    v.setExitTime(LocalDateTime.parse(exitTimeStr, formatter));
                }
                
                v.setParkingSpotId(rs.getInt("parking_spot_id"));
                vehicles.add(v);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture véhicules : " + e.getMessage());
        }
        
        return vehicles;
    }

    
    //Recuperer un véhicule par ID
    public Vehicle getVehicleById(int id) {
        String sql = "SELECT * FROM vehicles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Vehicle v = new Vehicle();
                v.setId(rs.getInt("id"));
                v.setPlateNumber(rs.getString("plate_number"));
                v.setOwnerName(rs.getString("owner_name"));
                v.setVehicleType(rs.getString("vehicle_type"));
                v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));
                
                String exitTimeStr = rs.getString("exit_time");
                if (exitTimeStr != null) {
                    v.setExitTime(LocalDateTime.parse(exitTimeStr, formatter));
                }
                
                v.setParkingSpotId(rs.getInt("parking_spot_id"));
                return v;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture véhicule : " + e.getMessage());
        }
        
        return null;
    }

    
    //Rechercher des véhicule par plaque
    public List<Vehicle> searchByPlate(String platePartial) {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE plate_number LIKE ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + platePartial + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Vehicle v = new Vehicle();
                v.setId(rs.getInt("id"));
                v.setPlateNumber(rs.getString("plate_number"));
                v.setOwnerName(rs.getString("owner_name"));
                v.setVehicleType(rs.getString("vehicle_type"));
                v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));
                
                String exitTimeStr = rs.getString("exit_time");
                if (exitTimeStr != null) {
                    v.setExitTime(LocalDateTime.parse(exitTimeStr, formatter));
                }
                
                v.setParkingSpotId(rs.getInt("parking_spot_id"));
                vehicles.add(v);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur recherche : " + e.getMessage());
        }
        
        return vehicles;
    }

    //Recuperer tous les véhicules actuelement garée (pas de exit_time)
    public List<Vehicle> getCurrentlyParkedVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE exit_time IS NULL";

        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Vehicle v = new Vehicle();
                v.setId(rs.getInt("id"));
                v.setPlateNumber(rs.getString("plate_number"));
                v.setOwnerName(rs.getString("owner_name"));
                v.setVehicleType(rs.getString("vehicle_type"));
                v.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), formatter));
                v.setParkingSpotId(rs.getInt("parking_spot_id"));
                vehicles.add(v);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture véhicules garés : " + e.getMessage());
        }
        
        return vehicles;
    }

    // UPDATE - Marquer la sortie d'un véhicule
    public boolean markVehicleExit(int vehicleId) {
        String sql = "UPDATE vehicles SET exit_time = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, LocalDateTime.now().format(formatter));
            pstmt.setInt(2, vehicleId);
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("✓ Sortie enregistrée pour véhicule ID " + vehicleId);
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur sortie véhicule : " + e.getMessage());
        }
        
        return false;
    }

    
    //UPDATE - Modifier un véhicule
    public boolean updateVehicle(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET plate_number = ?, owner_name = ?, vehicle_type = ?, parking_spot_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, vehicle.getPlateNumber());
            pstmt.setString(2, vehicle.getOwnerName());
            pstmt.setString(3, vehicle.getVehicleType());
            pstmt.setInt(4, vehicle.getParkingSpotId());
            pstmt.setInt(5, vehicle.getId());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("✓ Véhicule modifié : " + vehicle.getPlateNumber());
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur modification véhicule : " + e.getMessage());
        }
        
        return false;
    }

    
    //Supprimer un véhicule
    public boolean deleteVehicle(int id) {
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            
            if (affected > 0) {
                System.out.println("✓ Véhicule supprimé ID " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur suppression véhicule : " + e.getMessage());
        }
        
        return false;
    }
}