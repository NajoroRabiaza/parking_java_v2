package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.*;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection() {
        // Constructeur pour empecher d'instancer directe
    }

    public static Connection getInstance() {
        if (instance == null) {
            try {
                // creation du fichier parking.db à la racine du projet
                String url = "jdbc:sqlite:parking.db";
                instance = DriverManager.getConnection(url);
                System.out.println("Connexion à SQLite établie !");
                
                // On initialise les tables tout de suite
                createTables(instance);
                
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
        return instance;
    }

    private static void createTables(Connection conn) throws SQLException {
    String sql = "CREATE TABLE IF NOT EXISTS users ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "username TEXT NOT NULL UNIQUE,"
            + "password TEXT NOT NULL,"
            + "role TEXT NOT NULL"
            + ");";
    
    Statement stmt = conn.createStatement();
    stmt.execute(sql);
    
    // Insérer un admin par défaut si la table est vide
    insertDefaultAdmin(conn);
    }

    private static void insertDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);
        
        if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO users(username, password, role) VALUES('admin', 'admin', 'admin')";
            stmt.execute(insertSql);
            System.out.println("Utilisateur admin créé par défaut (admin/admin)");
        }
    }
}