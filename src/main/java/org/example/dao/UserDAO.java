package org.example.dao;

import com.parking.database.DatabaseConnection;
import com.parking.models.User;
import java.sql.*;

public class UserDAO {

    public void addUser(User user) {
        String sql = "INSERT INTO users(username, password, role) VALUES(?,?,?)";

        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole());
            pstmt.executeUpdate();
            System.out.println("Utilisateur ajouté avec succès !");
            
        } catch (SQLException e) {
            System.out.println("Erreur insertion : " + e.getMessage());
        }
    }

    public boolean authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next(); // Retourne true si un utilisateur correspond
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}