package org.example.dao;

import org.example.models.User;
import org.example.enums.UserRole;
import org.example.utils.PasswordUtil;
import org.example.utils.Validator;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO extends BaseDAO<User> {

    @Override
    public boolean add(User user) {
        if (!Validator.validerUtilisateur(user.getUsername(), user.getPassword())) {
            return false;
        }

        // verifier que le username n'existe pas deja en BDD
        if (getUserByUsername(user.getUsername()) != null) {
            System.err.println("[ERREUR] Username deja utilise : " + user.getUsername());
            return false;
        }

        String sql = "INSERT INTO users(username, password, role) VALUES(?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, PasswordUtil.hash(user.getPassword()));
            pstmt.setString(3, user.getRole().name().toLowerCase());
            pstmt.executeUpdate();
            logSuccess("Utilisateur ajoute : " + user.getUsername());
            return true;

        } catch (SQLException e) {
            logError("ajout utilisateur", e.getMessage());
            return false;
        }
    }

    @Override
    public User getById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSetToUser(rs);

        } catch (SQLException e) {
            logError("lecture utilisateur", e.getMessage());
        }
        return null;
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) users.add(mapResultSetToUser(rs));

        } catch (SQLException e) {
            logError("lecture utilisateurs", e.getMessage());
        }
        return users;
    }

    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, role = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            // on hash aussi lors de la modification
            pstmt.setString(2, PasswordUtil.hash(user.getPassword()));
            pstmt.setString(3, user.getRole().name().toLowerCase());
            pstmt.setInt(4, user.getId());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Utilisateur modifié : " + user.getUsername());
                return true;
            }

        } catch (SQLException e) {
            logError("modification utilisateur", e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logSuccess("Utilisateur supprimé ID " + id);
                return true;
            }

        } catch (SQLException e) {
            logError("suppression utilisateur", e.getMessage());
        }
        return false;
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            logError("recherche utilisateur", e.getMessage());
        }
        return null;
    }

    // authentification avec hashage
    // on hash le mot de passe saisi et on compare avec celui en bdd
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String hashedInDb = rs.getString("password");
                    if (PasswordUtil.verify(password, hashedInDb)) {
                        return mapResultSetToUser(rs);
                    }
                }
            }

        } catch (SQLException e) {
            logError("authentification", e.getMessage());
        }
        return null;
    }

    /**
     * Retourne le nombre total d'utilisateurs en base de donnees.
     * Utilise par StatsView pour afficher le compteur sans charger
     * toute la liste en memoire.
     *
     * @return le nombre d'utilisateurs, 0 en cas d'erreur
     */
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            logError("comptage utilisateurs", e.getMessage());
        }
        return 0;
    }

    /**
     * Retourne le nombre d'utilisateurs ayant un role specifique.
     * Utilise par StatsView pour distinguer admins et utilisateurs simples.
     *
     * @param role le role a compter (ex: UserRole.ADMIN)
     * @return le nombre d'utilisateurs avec ce role, 0 en cas d'erreur
     */
    public int getUserCountByRole(UserRole role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name().toLowerCase());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            logError("comptage utilisateurs par role", e.getMessage());
        }
        return 0;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(UserRole.valueOf(rs.getString("role").toUpperCase()));
        return user;
    }
}