package org.example.database;

import java.sql.*;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection() {
        // Constructeur privé pour empêcher l'instance directe
    }

    public static Connection getInstance() {
        try {
            // si la connexion existe pas ou elle est fermée on en recrée une
            if (instance == null || instance.isClosed()) {
                String url = "jdbc:sqlite:parking.db";
                instance = DriverManager.getConnection(url);
                System.out.println("✓ Connexion à SQLite établie !");
                createTables(instance);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur connexion : " + e.getMessage());
        }
        return instance;
    }

    private static void createTables(Connection conn) throws SQLException {
        // Table users
        String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT NOT NULL UNIQUE,"
                + "password TEXT NOT NULL,"
                + "role TEXT NOT NULL"
                + ");";

        // Table parking_spots
        String sqlSpots = "CREATE TABLE IF NOT EXISTS parking_spots ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "spot_number TEXT NOT NULL UNIQUE,"
                + "spot_type TEXT NOT NULL,"
                + "is_occupied INTEGER DEFAULT 0,"
                + "current_vehicle_id INTEGER DEFAULT 0"
                + ");";

        // Table vehicles
        String sqlVehicles = "CREATE TABLE IF NOT EXISTS vehicles ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "plate_number TEXT NOT NULL,"
                + "owner_name TEXT NOT NULL,"
                + "vehicle_type TEXT NOT NULL,"
                + "entry_time TEXT NOT NULL,"
                + "exit_time TEXT,"
                + "parking_spot_id INTEGER DEFAULT 0,"
                + "FOREIGN KEY(parking_spot_id) REFERENCES parking_spots(id)"
                + ");";

        Statement stmt = conn.createStatement();
        stmt.execute(sqlUsers);
        stmt.execute(sqlSpots);
        stmt.execute(sqlVehicles);

        System.out.println("✓ Tables créées avec succès !");

        insertDefaultAdmin(conn);
        insertDefaultParkingSpots(conn);
    }

    private static void insertDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);

        if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO users(username, password, role) VALUES('admin', 'admin', 'admin')";
            stmt.execute(insertSql);
            System.out.println("✓ Utilisateur admin créé (admin/admin)");
        }
    }

    // créer auto 20 places de parking dans la bdd la 1er fois que l'application démarre. 
    // pour eviter d'avoir un parking vide au debut.
    private static void insertDefaultParkingSpots(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM parking_spots";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);

        if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO parking_spots(spot_number, spot_type, is_occupied, current_vehicle_id) VALUES(?, ?, 0, 0)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql);

            // Créer 20 places de parking
            for (int i = 1; i <= 20; i++) {
                String spotNumber = "P" + String.format("%02d", i);
                // maintenant on utilise les valeurs de l'enum SpotType
                String type;
                if (i <= 2) type = "HANDICAPE";
                else if (i <= 5) type = "ELECTRIQUE";
                else type = "NORMAL";

                pstmt.setString(1, spotNumber);
                pstmt.setString(2, type);
                pstmt.executeUpdate();
            }
            System.out.println("✓ 20 places de parking créées");
        }
    }

    
    //Fermer proprement la connexion
    public static void closeConnection() {
        if (instance != null) {
            try {
                instance.close();
                instance = null;
                System.out.println("✓ Connexion fermée");
            } catch (SQLException e) {
                System.out.println("❌ Erreur fermeture : " + e.getMessage());
            }
        }
    }
}
