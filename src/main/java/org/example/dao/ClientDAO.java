package org.example.dao;

import org.example.models.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des clients en BDD
 * Gere la table "clients" avec toutes les operations CRUD
 * Lien avec les vehicules via la colonne client_id dans la table vehicles
 */
public class ClientDAO extends BaseDAO<Client> {

    @Override
    public boolean add(Client client) {
        if (client.getNom() == null || client.getNom().isEmpty()
                || client.getTelephone() == null || client.getTelephone().isEmpty()) {
            System.out.println("Nom et telephone obligatoires");
            return false;
        }

        String sql = "INSERT INTO clients(nom, prenom, telephone, email, type_abonnement, " +
                     "numero_abonnement, date_debut, date_fin) VALUES(?,?,?,?,?,?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, client.getNom());
            pstmt.setString(2, client.getPrenom());
            pstmt.setString(3, client.getTelephone());
            pstmt.setString(4, client.getEmail());
            pstmt.setString(5, client.getTypeAbonnement());
            pstmt.setString(6, client.getNumeroAbonnement());
            pstmt.setString(7, client.getDateDebut());
            pstmt.setString(8, client.getDateFin());

            pstmt.executeUpdate();
            logSuccess("Client ajoute : " + client.getNomComplet());
            return true;

        } catch (SQLException e) {
            logError("ajout client", e.getMessage());
            return false;
        }
    }

    @Override
    public Client getById(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSetToClient(rs);
            }

        } catch (SQLException e) {
            logError("lecture client", e.getMessage());
        }
        return null;
    }

    @Override
    public List<Client> getAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY nom, prenom";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) clients.add(mapResultSetToClient(rs));

        } catch (SQLException e) {
            logError("lecture clients", e.getMessage());
        }
        return clients;
    }

    @Override
    public boolean update(Client client) {
        String sql = "UPDATE clients SET nom=?, prenom=?, telephone=?, email=?, " +
                     "type_abonnement=?, numero_abonnement=?, date_debut=?, date_fin=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, client.getNom());
            pstmt.setString(2, client.getPrenom());
            pstmt.setString(3, client.getTelephone());
            pstmt.setString(4, client.getEmail());
            pstmt.setString(5, client.getTypeAbonnement());
            pstmt.setString(6, client.getNumeroAbonnement());
            pstmt.setString(7, client.getDateDebut());
            pstmt.setString(8, client.getDateFin());
            pstmt.setInt(9, client.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Client modifie : " + client.getNomComplet());
                return true;
            }

        } catch (SQLException e) {
            logError("modification client", e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Client supprime ID " + id);
                return true;
            }

        } catch (SQLException e) {
            logError("suppression client", e.getMessage());
        }
        return false;
    }

    /**
     * Recherche un client par numero de telephone (unique)
     */
    public Client getByTelephone(String telephone) {
        String sql = "SELECT * FROM clients WHERE telephone = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, telephone);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSetToClient(rs);

        } catch (SQLException e) {
            logError("recherche client tel", e.getMessage());
        }
        return null;
    }

    /**
     * Recherche des clients par nom, prenom ou telephone.
     * La recherche est insensible a la casse grace au LIKE SQL.
     * Limite les resultats a 100 entrees.
     *
     * @param query la chaine recherchee
     * @return la liste des clients correspondants, vide si aucun resultat
     */
    public List<Client> searchByName(String query) {
        if (query == null || query.trim().isEmpty()) return getAll();

        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE nom LIKE ? OR prenom LIKE ? "
                   + "OR telephone LIKE ? ORDER BY nom, prenom LIMIT 100";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String like = "%" + query.trim() + "%";
            pstmt.setString(1, like);
            pstmt.setString(2, like);
            pstmt.setString(3, like);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) clients.add(mapResultSetToClient(rs));
            }

        } catch (SQLException e) {
            logError("recherche client nom", e.getMessage());
        }
        return clients;
    }

    /**
     * Recupere la place de parking actuellement occupee par un client
     * En passant par la relation : clients --> vehicles --> parking_spots
     * Retourne le numero de place (ex: "P05") ou null si le client n'est pas gare
     */
    public String getPlaceActuelleByClientId(int clientId) {
        String sql = "SELECT ps.spot_number FROM parking_spots ps " +
                     "JOIN vehicles v ON v.parking_spot_id = ps.id " +
                     "WHERE v.client_id = ? AND v.exit_time IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clientId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("spot_number");

        } catch (SQLException e) {
            logError("recherche place client", e.getMessage());
        }
        return null; // client pas gare en ce moment
    }

    /**
     * Retourne le nombre total de clients en base de donnees.
     * Plus efficace que getAll().size() car ne charge pas les objets en memoire.
     *
     * @return le nombre de clients, 0 en cas d'erreur
     */
    public int getClientCount() {
        String sql = "SELECT COUNT(*) FROM clients";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            logError("comptage clients", e.getMessage());
        }
        return 0;
    }

    /**
     * Retourne le nombre de clients actuellement gares dans le parking.
     * Passe par la relation clients → vehicles → parking_spots.
     *
     * @return le nombre de clients avec un vehicule sans exit_time, 0 en cas d'erreur
     */
    public int getClientCurrentlyParkedCount() {
        String sql = "SELECT COUNT(DISTINCT c.id) FROM clients c "
                   + "JOIN vehicles v ON v.client_id = c.id "
                   + "WHERE v.exit_time IS NULL";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            logError("comptage clients gares", e.getMessage());
        }
        return 0;
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setNom(rs.getString("nom"));
        client.setPrenom(rs.getString("prenom"));
        client.setTelephone(rs.getString("telephone"));
        client.setEmail(rs.getString("email"));
        client.setTypeAbonnement(rs.getString("type_abonnement"));
        client.setNumeroAbonnement(rs.getString("numero_abonnement"));
        client.setDateDebut(rs.getString("date_debut"));
        client.setDateFin(rs.getString("date_fin"));
        return client;
    }
}
