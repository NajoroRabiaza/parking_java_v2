package org.example;

import org.example.dao.*;
import org.example.models.*;
import org.example.enums.*;
import org.example.database.DatabaseConnection;
import java.util.List;

public class TestEndPoint {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   TEST Des endpoint - GESTION PARKING  ");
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
        User admin = userDAO.authenticate("admin", "admin");
        System.out.println("Auth admin/admin: " + (admin != null ? "✓ SUCCÈS - Role: " + admin.getRole() : "✗ ÉCHEC"));
        
        // Test avec mauvais mote de passe
        User wrong = userDAO.authenticate("admin", "wrong");
        System.out.println("Auth admin/wrong: " + (wrong == null ? "✓ SUCCÈS (refusé)" : "✗ ÉCHEC"));

        // on utilise le constructeur avec String qui convertit en enum
        User newUser = new User("rakoto", "1234", "user");
        userDAO.add(newUser);

        User rakoto = userDAO.authenticate("rakoto", "1234");
        System.out.println("Auth rakoto/1234: " + (rakoto != null ? "✓ SUCCÈS" : "✗ ÉCHEC"));
    }

    private static void testParkingSpots() {
        System.out.println("\n--- TEST 2: GESTION DES PLACES ---");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();

        // Lister tout les places
        List<ParkingSpot> allSpots = spotDAO.getAll();
        System.out.println("Total places: " + allSpots.size());

        // Afficher les 5 premiere places
        System.out.println("\n5 premières places:");
        for (int i = 0; i < Math.min(5, allSpots.size()); i++) {
            System.out.println("  " + allSpots.get(i));
        }

        //Compter les places libres
        System.out.println("\nPlaces libres: " + spotDAO.getAvailableSpotsCount() + "/" + spotDAO.getTotalSpots());
    }

    private static void testVehicles() {
        System.out.println("\n--- TEST 3: GESTION DES VÉHICULES ---");
        VehicleDAO vehicleDAO = new VehicleDAO();

        // on utilise les sous-classes maintenant - polymorphisme !
        Car car1 = new Car("1234 TAO", "Rakoto Jean");
        car1.setParkingSpotId(1);
        vehicleDAO.add(car1);

        Moto moto1 = new Moto("5678 TAN", "Rasoa Marie");
        moto1.setParkingSpotId(2);
        vehicleDAO.add(moto1);

        List<Vehicle> all = vehicleDAO.getAll();
        System.out.println("Total véhicules: " + all.size());
        for (Vehicle v : all) {
            // polymorphisme - chaque objet affiche son propre type
            System.out.println("  " + v + " [TYPE: " + v.getVehicleType() + "]");
        }
    }

    private static void testPolymorphisme() {
        System.out.println("\n--- TEST 4: POLYMORPHISME ---");

        // on peut mettre Car, Moto, Camion dans une liste de Vehicle
        List<Vehicle> flotte = new java.util.ArrayList<>();
        flotte.add(new Car("AAA 001", "Jean"));
        flotte.add(new Moto("BBB 002", "Marie"));
        flotte.add(new Camion("CCC 003", "Pierre"));

        System.out.println("Flotte de vehicules:");
        for (Vehicle v : flotte) {
            // polymorphisme - getVehicleType() retourne pas la meme chose selon la classe
            System.out.println("  " + v.getDescription() + " → Type: " + v.getVehicleType());
        }
    }

    private static void testCompleteScenario() {
        System.out.println("\n--- TEST 5: SCÉNARIO COMPLET ---");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();
        VehicleDAO vehicleDAO = new VehicleDAO();

        List<ParkingSpot> freeSpots = spotDAO.getAvailableSpots();
        if (freeSpots.isEmpty()) {
            System.out.println("✗ Aucune place libre !");
            return;
        }

        ParkingSpot spot = freeSpots.get(0);
        System.out.println("1. Place libre: " + spot.getSpotNumber() + " (" + spot.getSpotType() + ")");

        Car newCar = new Car("9999 TAO", "Test User");
        newCar.setParkingSpotId(spot.getId());
        vehicleDAO.add(newCar);

        List<Vehicle> all = vehicleDAO.getAll();
        Vehicle addedCar = all.get(all.size() - 1);
        System.out.println("2. Véhicule créé ID: " + addedCar.getId());

        spotDAO.occupySpot(spot.getId(), addedCar.getId());
        System.out.println("3. Place occupée: " + spot.getSpotNumber());
        System.out.println("4. Places libres: " + spotDAO.getAvailableSpotsCount());

        System.out.println("\n--- SORTIE ---");
        vehicleDAO.markExit(addedCar.getId());
        spotDAO.freeSpot(spot.getId());
        System.out.println("5. Véhicule sorti et place libérée");
        System.out.println("6. Places libres après: " + spotDAO.getAvailableSpotsCount());
    }
}
