package org.example.dao;

import org.example.models.ParkingSpot;
import org.example.enums.SpotType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingSpotDAO extends BaseDAO<ParkingSpot> {

    @Override
    public boolean add(ParkingSpot spot) {
        if (spot.getSpotNumber() == null || spot.getSpotNumber().trim().isEmpty()) {
            System.err.println("[ERREUR] Numero de place vide ou nul");
            return false;
        }
        if (spot.getSpotType() == null) {
            System.err.println("[ERREUR] Type de place nul - NORMAL applique par defaut");
            spot.setSpotType(SpotType.NORMAL);
        }

        String sql = "INSERT INTO parking_spots(spot_number, spot_type, "
                   + "is_occupied, current_vehicle_id) VALUES(?,?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, spot.getSpotNumber().trim().toUpperCase());
            pstmt.setString(2, spot.getSpotType().name());
            pstmt.setInt(3, spot.isOccupied() ? 1 : 0);
            pstmt.setInt(4, spot.getCurrentVehicleId());

            pstmt.executeUpdate();
            logSuccess("Place ajoutee : " + spot.getSpotNumber());
            return true;

        } catch (SQLException e) {
            logError("ajout place", e.getMessage());
            return false;
        }
    }

    @Override
    public ParkingSpot getById(int id) {
        String sql = "SELECT * FROM parking_spots WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSetToSpot(rs);
            }

        } catch (SQLException e) {
            logError("lecture place", e.getMessage());
        }
        return null;
    }

    @Override
    public List<ParkingSpot> getAll() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots ORDER BY spot_number";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                spots.add(mapResultSetToSpot(rs));
            }

        } catch (SQLException e) {
            logError("lecture places", e.getMessage());
        }
        return spots;
    }

    @Override
    public boolean update(ParkingSpot spot) {
        String sql = "UPDATE parking_spots SET spot_number = ?, spot_type = ?, is_occupied = ?, current_vehicle_id = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, spot.getSpotNumber());
            pstmt.setString(2, spot.getSpotType().name());
            pstmt.setInt(3, spot.isOccupied() ? 1 : 0);
            pstmt.setInt(4, spot.getCurrentVehicleId());
            pstmt.setInt(5, spot.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Place modifiée : " + spot.getSpotNumber());
                return true;
            }

        } catch (SQLException e) {
            logError("modification place", e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM parking_spots WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Place supprimée ID " + id);
                return true;
            }

        } catch (SQLException e) {
            logError("suppression place", e.getMessage());
        }
        return false;
    }

    // places libres seulement
    public List<ParkingSpot> getAvailableSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots WHERE is_occupied = 0 ORDER BY spot_number";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                spots.add(mapResultSetToSpot(rs));
            }

        } catch (SQLException e) {
            logError("lecture places libres", e.getMessage());
        }
        return spots;
    }

    /**
     * Retourne les places libres d'un type specifique.
     * Plus efficace que filtrer getAvailableSpots() cote Java
     * car le filtre est applique directement en SQL.
     *
     * @param type le type de place recherche
     * @return la liste des places libres de ce type, vide si aucune
     */
    public List<ParkingSpot> getAvailableSpotsByType(SpotType type) {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots "
                   + "WHERE is_occupied = 0 AND spot_type = ? "
                   + "ORDER BY spot_number";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) spots.add(mapResultSetToSpot(rs));
            }

        } catch (SQLException e) {
            logError("lecture places libres par type", e.getMessage());
        }
        return spots;
    }

    // occuper une place
    public boolean occupySpot(int spotId, int vehicleId) {
        String sql = "UPDATE parking_spots SET is_occupied = 1, current_vehicle_id = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehicleId);
            pstmt.setInt(2, spotId);

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Place occupée ID " + spotId);
                return true;
            }

        } catch (SQLException e) {
            logError("occupation place", e.getMessage());
        }
        return false;
    }

    // liberer une place
    public boolean freeSpot(int spotId) {
        String sql = "UPDATE parking_spots SET is_occupied = 0, current_vehicle_id = 0 WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, spotId);

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Place libérée ID " + spotId);
                return true;
            }

        } catch (SQLException e) {
            logError("libération place", e.getMessage());
        }
        return false;
    }

    public int getTotalSpots() {
        String sql = "SELECT COUNT(*) FROM parking_spots";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logError("comptage places", e.getMessage());
        }
        return 0;
    }

    public int getAvailableSpotsCount() {
        String sql = "SELECT COUNT(*) FROM parking_spots WHERE is_occupied = 0";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logError("comptage places libres", e.getMessage());
        }
        return 0;
    }

    /**
     * Verifie si une place est actuellement occupee.
     * Plus explicite que getById(id).isOccupied() car evite
     * de charger tout l'objet ParkingSpot juste pour lire un boolean.
     *
     * @param spotId l'identifiant de la place a verifier
     * @return true si la place est occupee, false si libre ou introuvable
     */
    public boolean isOccupied(int spotId) {
        String sql = "SELECT is_occupied FROM parking_spots WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, spotId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("is_occupied") == 1;
            }

        } catch (SQLException e) {
            logError("verification occupation place", e.getMessage());
        }
        return false;
    }

    /**
     * Retourne le nombre de places occupees par type.
     * Utilise par StatsView pour afficher la repartition par type de place.
     *
     * @param type le type de place a compter
     * @return le nombre de places occupees de ce type, 0 en cas d'erreur
     */
    public int getOccupiedCountByType(SpotType type) {
        String sql = "SELECT COUNT(*) FROM parking_spots "
                   + "WHERE spot_type = ? AND is_occupied = 1";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            logError("comptage places occupees par type", e.getMessage());
        }
        return 0;
    }


    /**
     * Convertit un ResultSet en objet ParkingSpot.
     * Gere le cas ou spot_type est null ou invalide en BDD
     * en appliquant NORMAL comme valeur par defaut.
     *
     * @param rs le ResultSet positionne sur la ligne a lire
     * @return un ParkingSpot hydrate avec les donnees de la ligne
     * @throws SQLException si une colonne est inaccessible
     */
    private ParkingSpot mapResultSetToSpot(ResultSet rs) throws SQLException {
        ParkingSpot spot = new ParkingSpot();
        spot.setId(rs.getInt("id"));
        spot.setSpotNumber(rs.getString("spot_number"));

        // protection contre les valeurs nulles ou inconnues dans spot_type
        String spotTypeStr = rs.getString("spot_type");
        if (spotTypeStr == null || spotTypeStr.trim().isEmpty()) {
            spot.setSpotType(SpotType.NORMAL);
        } else {
            try {
                spot.setSpotType(SpotType.valueOf(spotTypeStr.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.err.println("[ERREUR] Type de place inconnu en BDD : '"
                        + spotTypeStr + "' -> valeur par defaut NORMAL appliquee");
                spot.setSpotType(SpotType.NORMAL);
            }
        }

        spot.setOccupied(rs.getInt("is_occupied") == 1);
        spot.setCurrentVehicleId(rs.getInt("current_vehicle_id"));
        return spot;
    }
}
