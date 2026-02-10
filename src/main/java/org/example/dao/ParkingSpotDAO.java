package org.example.dao;

import org.example.database.DatabaseConnection;
import org.example.models.ParkingSpot;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingSpotDAO {

    //C - Ajouter une nouvelle place
    public boolean addParkingSpot(ParkingSpot spot) {
        String sql = "INSERT INTO parking_spots(spot_number, spot_type, is_occupied, current_vehicle_id) VALUES(?,?,?,?)";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, spot.getSpotNumber());
            pstmt.setString(2, spot.getSpotType());
            pstmt.setInt(3, spot.isOccupied() ? 1 : 0);
            pstmt.setInt(4, spot.getCurrentVehicleId());
            
            pstmt.executeUpdate();
            System.out.println("✓ Place ajoutée : " + spot.getSpotNumber());
            return true;
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur ajout place : " + e.getMessage());
            return false;
        }
    }


    //R - Recuperer toutes les places
    public List<ParkingSpot> getAllSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots ORDER BY spot_number";

        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setId(rs.getInt("id"));
                spot.setSpotNumber(rs.getString("spot_number"));
                spot.setSpotType(rs.getString("spot_type"));
                spot.setOccupied(rs.getInt("is_occupied") == 1);
                spot.setCurrentVehicleId(rs.getInt("current_vehicle_id"));
                spots.add(spot);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture places : " + e.getMessage());
        }
        
        return spots;
    }


    //R - Recuperer une place par ID
    public ParkingSpot getSpotById(int id) {
        String sql = "SELECT * FROM parking_spots WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setId(rs.getInt("id"));
                spot.setSpotNumber(rs.getString("spot_number"));
                spot.setSpotType(rs.getString("spot_type"));
                spot.setOccupied(rs.getInt("is_occupied") == 1);
                spot.setCurrentVehicleId(rs.getInt("current_vehicle_id"));
                return spot;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture place : " + e.getMessage());
        }
        
        return null;
    }

    //R - Recuperer toutes les places libres
    public List<ParkingSpot> getAvailableSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots WHERE is_occupied = 0 ORDER BY spot_number";

        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setId(rs.getInt("id"));
                spot.setSpotNumber(rs.getString("spot_number"));
                spot.setSpotType(rs.getString("spot_type"));
                spot.setOccupied(false);
                spot.setCurrentVehicleId(0);
                spots.add(spot);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture places libres : " + e.getMessage());
        }
        
        return spots;
    }

    // R - Recuperer toutes les places occupées
    public List<ParkingSpot> getOccupiedSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots WHERE is_occupied = 1 ORDER BY spot_number";

        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ParkingSpot spot = new ParkingSpot();
                spot.setId(rs.getInt("id"));
                spot.setSpotNumber(rs.getString("spot_number"));
                spot.setSpotType(rs.getString("spot_type"));
                spot.setOccupied(true);
                spot.setCurrentVehicleId(rs.getInt("current_vehicle_id"));
                spots.add(spot);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur lecture places occupées : " + e.getMessage());
        }
        
        return spots;
    }

    //U - Occuper une place
    public boolean occupySpot(int spotId, int vehicleId) {
        String sql = "UPDATE parking_spots SET is_occupied = 1, current_vehicle_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, vehicleId);
            pstmt.setInt(2, spotId);
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("✓ Place occupée ID " + spotId);
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur occupation place : " + e.getMessage());
        }
        
        return false;
    }

    //U - Liberer une place
    public boolean freeSpot(int spotId) {
        String sql = "UPDATE parking_spots SET is_occupied = 0, current_vehicle_id = 0 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, spotId);
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("✓ Place libérée ID " + spotId);
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur libération place : " + e.getMessage());
        }
        
        return false;
    }


    //U - Modifier une place
    public boolean updateSpot(ParkingSpot spot) {
        String sql = "UPDATE parking_spots SET spot_number = ?, spot_type = ?, is_occupied = ?, current_vehicle_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, spot.getSpotNumber());
            pstmt.setString(2, spot.getSpotType());
            pstmt.setInt(3, spot.isOccupied() ? 1 : 0);
            pstmt.setInt(4, spot.getCurrentVehicleId());
            pstmt.setInt(5, spot.getId());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                System.out.println("✓ Place modifiée : " + spot.getSpotNumber());
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur modification place : " + e.getMessage());
        }
        
        return false;
    }

    
    // D - Supprimer une place
    public boolean deleteSpot(int id) {
        String sql = "DELETE FROM parking_spots WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            
            if (affected > 0) {
                System.out.println("✓ Place supprimée ID " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur suppression place : " + e.getMessage());
        }
        
        return false;
    }

    
    //Compter le nombre total de places
    public int getTotalSpots() {
        String sql = "SELECT COUNT(*) FROM parking_spots";
        
        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur comptage places : " + e.getMessage());
        }
        
        return 0;
    }

    //Compter le nombre de places libres
    public int getAvailableSpotsCount() {
        String sql = "SELECT COUNT(*) FROM parking_spots WHERE is_occupied = 0";
        
        try (Connection conn = DatabaseConnection.getInstance();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erreur comptage places libres : " + e.getMessage());
        }
        
        return 0;
    }
}