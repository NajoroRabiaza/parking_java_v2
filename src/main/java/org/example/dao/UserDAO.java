package org.example.dao;

import org.example.models.User;
import org.example.enums.UserRole;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// UserDAO herite de BaseDAO - il a deja getConnection(), logError(), logSuccess()
public class UserDAO extends BaseDAO<User> {

    @Override
    public boolean add(User user) {
        String sql = "INSERT INTO users(username, password, role) VALUES(?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole().name().toLowerCase());
            pstmt.executeUpdate();
            logSuccess("Utilisateur ajouté : " + user.getUsername());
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

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            logError("lecture utilisateur", e.getMessage());
        }
        return null;
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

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
            pstmt.setString(2, user.getPassword());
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

    // chercher par nom d'utilisateur
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            logError("recherche utilisateur", e.getMessage());
        }
        return null;
    }

    // authentification - retourne le User si ok, null si mauvais mdp
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            logError("authentification", e.getMessage());
        }
        return null;
    }

    // methode privee pour convertir un ResultSet en objet User
    // on repete pas ce code partout comme avant
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        // on convertit le string de la bdd en enum
        user.setRole(UserRole.valueOf(rs.getString("role").toUpperCase()));
        return user;
    }
}
