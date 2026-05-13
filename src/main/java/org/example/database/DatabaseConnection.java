package org.example.database;

import org.example.utils.PasswordUtil;
import java.sql.*;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection() {}

    public static Connection getInstance() {
        try {
            if (instance == null || instance.isClosed()) {
                String url = "jdbc:sqlite:parking.db";
                instance = DriverManager.getConnection(url);
                System.out.println("  Connexion a SQLite etablie !");
                createTables(instance);
            }
        } catch (SQLException e) {
            System.err.println("[ERREUR] Connexion BDD : " + e.getMessage());
            instance = null;
        }
        return instance;
    }

    private static void createTables(Connection conn) throws SQLException {
        String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT NOT NULL UNIQUE,"
                + "password TEXT NOT NULL,"
                + "role TEXT NOT NULL"
                + ");";

        String sqlSpots = "CREATE TABLE IF NOT EXISTS parking_spots ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "spot_number TEXT NOT NULL UNIQUE,"
                + "spot_type TEXT NOT NULL,"
                + "is_occupied INTEGER DEFAULT 0,"
                + "current_vehicle_id INTEGER DEFAULT 0"
                + ");";

        String sqlClients = "CREATE TABLE IF NOT EXISTS clients ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nom TEXT NOT NULL,"
                + "prenom TEXT NOT NULL,"
                + "telephone TEXT NOT NULL UNIQUE,"
                + "email TEXT,"
                + "type_abonnement TEXT NOT NULL,"
                + "numero_abonnement TEXT,"
                + "date_debut TEXT,"
                + "date_fin TEXT"
                + ");";

        String sqlVehicles = "CREATE TABLE IF NOT EXISTS vehicles ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "plate_number TEXT NOT NULL,"
                + "owner_name TEXT NOT NULL,"
                + "vehicle_type TEXT NOT NULL,"
                + "entry_time TEXT NOT NULL,"
                + "exit_time TEXT,"
                + "parking_spot_id INTEGER DEFAULT 0,"
                + "client_id INTEGER DEFAULT 0,"
                + "FOREIGN KEY(parking_spot_id) REFERENCES parking_spots(id),"
                + "FOREIGN KEY(client_id) REFERENCES clients(id)"
                + ");";

        Statement stmt = conn.createStatement();
        stmt.execute(sqlUsers);
        stmt.execute(sqlSpots);
        stmt.execute(sqlClients);
        stmt.execute(sqlVehicles);

        // index pour accelerer les recherches frequentes
        // plate_number est utilise dans searchByPlate et la verification de doublon
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_vehicles_plate "
                   + "ON vehicles(plate_number)");

        // client_id est utilise dans getByClientId et getPlaceActuelleByClientId
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_vehicles_client_id "
                   + "ON vehicles(client_id)");

        // exit_time est utilise dans getCurrentlyParked (WHERE exit_time IS NULL)
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_vehicles_exit_time "
                   + "ON vehicles(exit_time)");

        System.out.println("  Tables et index crees avec succes !");

        try {
            stmt.execute("ALTER TABLE vehicles ADD COLUMN client_id INTEGER DEFAULT 0");
            System.out.println("  Colonne client_id ajoutee aux vehicules existants");
        } catch (SQLException e) {
            // la colonne existe deja - c'est normal
        }

        insertDefaultAdmin(conn);
        insertDefaultParkingSpots(conn);
        insertSampleClients(conn);
    }

    private static void insertDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);
        if (rs.next() && rs.getInt(1) == 0) {
            String hashedPassword = PasswordUtil.hash("admin");
            String insertSql = "INSERT INTO users(username, password, role) VALUES('admin', '"
                    + hashedPassword + "', 'admin')";
            stmt.execute(insertSql);
            System.out.println("  Utilisateur admin cree");
        }
    }

    private static void insertDefaultParkingSpots(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM parking_spots";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);
        if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO parking_spots(spot_number, spot_type, is_occupied, current_vehicle_id) VALUES(?, ?, 0, 0)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql);
            for (int i = 1; i <= 20; i++) {
                String spotNumber = "P" + String.format("%02d", i);
                String type;
                if (i <= 2)       type = "HANDICAPE";
                else if (i <= 5)  type = "ELECTRIQUE";
                else              type = "NORMAL";
                pstmt.setString(1, spotNumber);
                pstmt.setString(2, type);
                pstmt.executeUpdate();
            }
            System.out.println("  20 places de parking creees");
        }
    }

    /**
     * Insere quelques clients de demonstration
     * Seulement si la table clients est vide
     */
    private static void insertSampleClients(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM clients";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(checkSql);
        if (rs.next() && rs.getInt(1) == 0) {
            String insertSql = "INSERT INTO clients(nom, prenom, telephone, email, type_abonnement, " +
                               "numero_abonnement, date_debut, date_fin) VALUES(?,?,?,?,?,?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql);

            Object[][] clients = {
                {"Dupont",   "Jean",   "0612345678", "jean.dupont@email.com",    "Abonne Mensuel", "ABM-12345", "2026-03-01", "2026-04-01"},
                {"Martin",   "Marie",  "0698765432", "marie.martin@email.com",   "Abonne Annuel",  "ABA-54321", "2026-01-01", "2027-01-01"},
                {"Bernard",  "Paul",   "0687654321", "",                         "Occasionnel",    "-",         "2026-03-12", null},
                {"Dubois",   "Sophie", "0656781234", "sophie@email.com",          "Abonne VIP",     "VIP-99999", "2026-01-01", "2027-01-01"},
                {"Rakoto",   "Hery",   "0345678901", "hery.rakoto@email.com",    "Abonne Mensuel", "ABM-67890", "2026-03-01", "2026-04-01"},
            };

            for (Object[] c : clients) {
                pstmt.setString(1, (String) c[0]);
                pstmt.setString(2, (String) c[1]);
                pstmt.setString(3, (String) c[2]);
                pstmt.setString(4, (String) c[3]);
                pstmt.setString(5, (String) c[4]);
                pstmt.setString(6, (String) c[5]);
                pstmt.setString(7, (String) c[6]);
                pstmt.setString(8, (String) c[7]);
                pstmt.executeUpdate();
            }
            System.out.println("  5 clients de demonstration inseres");
        }
    }

    public static void closeConnection() {
        if (instance != null) {
            try {
                instance.close();
                instance = null;
                System.out.println("  Connexion fermee");
            } catch (SQLException e) {
                System.out.println("  Erreur fermeture : " + e.getMessage());
            }
        }
    }
}
