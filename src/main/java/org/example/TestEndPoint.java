package org.example;

import org.example.dao.*;
import org.example.models.*;
import org.example.database.DatabaseConnection;
import java.util.List;

//Classe de test pour tester le backend (sans UI)

public class TestEndPoint {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   TEST Des endpoint - GESTION PARKING   ");
        System.out.println("========================================\n");

        // Initialiser la connexion
        DatabaseConnection.getInstance();
        
        // Test 1: Authentification
        testAuth();
        
        // Test 2: Gestion des places
        testParkingSpots();
        
        // Test 3: Gestion des véhicules
        testVehicles();
        
        // Test 4: Scénario complet (entrée et sortie)
        testCompleteScenario();
        
        // Fermer la connexion
        DatabaseConnection.closeConnection();
        
        System.out.println("\n========================================");
        System.out.println("         TESTS TERMINÉS                ");
        System.out.println("========================================");
    }

    private static void testAuth() {
        System.out.println("\n--- TEST 1: AUTHENTIFICATION ---");
        UserDAO userDAO = new UserDAO();
        
        // Test avec admin
        boolean auth1 = userDAO.authenticate("admin", "admin");
        System.out.println("Auth admin/admin: " + (auth1 ? "✓ SUCCÈS" : "✗ ÉCHEC"));
        
        // Test avec mauvais mot de passe
        boolean auth2 = userDAO.authenticate("admin", "wrong");
        System.out.println("Auth admin/wrong: " + (!auth2 ? "✓ SUCCÈS (refusé)" : "✗ ÉCHEC"));
        
        // Ajouter un nouvel utilisateur
        User newUser = new User("rakoto", "1234", "user");
        userDAO.addUser(newUser);
        
        boolean auth3 = userDAO.authenticate("rakoto", "1234");
        System.out.println("Auth rakoto/1234: " + (auth3 ? "✓ SUCCÈS" : "✗ ÉCHEC"));
    }

    private static void testParkingSpots() {
        System.out.println("\n--- TEST 2: GESTION DES PLACES ---");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();
        
        // Lister toutes les places
        List<ParkingSpot> allSpots = spotDAO.getAllSpots();
        System.out.println("Total places: " + allSpots.size());
        
        // Afficher les 5 premières places
        System.out.println("\n5 premières places:");
        for (int i = 0; i < Math.min(5, allSpots.size()); i++) {
            System.out.println("  " + allSpots.get(i));
        }
        
        // Compter places libres
        int available = spotDAO.getAvailableSpotsCount();
        System.out.println("\nPlaces libres: " + available + "/" + spotDAO.getTotalSpots());
    }

    private static void testVehicles() {
        System.out.println("\n--- TEST 3: GESTION DES VÉHICULES ---");
        VehicleDAO vehicleDAO = new VehicleDAO();
        
        // Ajouter un véhicule
        Vehicle car1 = new Vehicle("1234 TAO", "Rakoto Jean", "Voiture");
        car1.setParkingSpotId(1);
        vehicleDAO.addVehicle(car1);
        
        Vehicle moto1 = new Vehicle("5678 TAN", "Rasoa Marie", "Moto");
        moto1.setParkingSpotId(2);
        vehicleDAO.addVehicle(moto1);
        
        // Lister tous les véhicules
        List<Vehicle> allVehicles = vehicleDAO.getAllVehicles();
        System.out.println("\nTotal véhicules: " + allVehicles.size());
        
        for (Vehicle v : allVehicles) {
            System.out.println("  " + v);
        }
        
        // Recherche par plaque
        System.out.println("\nRecherche '1234':");
        List<Vehicle> found = vehicleDAO.searchByPlate("1234");
        for (Vehicle v : found) {
            System.out.println("  Trouvé: " + v);
        }
    }

    private static void testCompleteScenario() {
        System.out.println("\n--- TEST 4: SCÉNARIO COMPLET ---");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();
        VehicleDAO vehicleDAO = new VehicleDAO();
        
        // 1. Trouver une place libre
        List<ParkingSpot> freeSpots = spotDAO.getAvailableSpots();
        if (freeSpots.isEmpty()) {
            System.out.println("✗ Aucune place libre !");
            return;
        }
        
        ParkingSpot spot = freeSpots.get(0);
        System.out.println("1. Place libre trouvée: " + spot.getSpotNumber());
        
        // 2. Créer un véhicule
        Vehicle newCar = new Vehicle("9999 TAO", "Test User", "SUV");
        newCar.setParkingSpotId(spot.getId());
        vehicleDAO.addVehicle(newCar);
        
        // Recuperer l'ID généré (on récupère le dernier véhicule)
        List<Vehicle> all = vehicleDAO.getAllVehicles();
        Vehicle addedCar = all.get(all.size() - 1);
        System.out.println("2. Véhicule créé ID: " + addedCar.getId());
        
        // 3. Occuper la place
        spotDAO.occupySpot(spot.getId(), addedCar.getId());
        System.out.println("3. Place occupée: " + spot.getSpotNumber());
        
        // 4. Vérifier l'occupation
        System.out.println("4. Places libres: " + spotDAO.getAvailableSpotsCount());
        
        // 5. Simuler une sortie
        System.out.println("\n--- SORTIE DU VÉHICULE ---");
        vehicleDAO.markVehicleExit(addedCar.getId());
        spotDAO.freeSpot(spot.getId());
        System.out.println("5. Véhicule sorti et place libérée");
        
        // 6. Vérification finale
        System.out.println("6. Places libres après sortie: " + spotDAO.getAvailableSpotsCount());
    }
}