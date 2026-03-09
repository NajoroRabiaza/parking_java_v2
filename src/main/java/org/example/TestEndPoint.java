package org.example;

import org.example.dao.*;
import org.example.models.*;
import org.example.enums.*;
import org.example.database.DatabaseConnection;
import org.example.services.ParkingService;
import java.util.List;

public class TestEndPoint {

    public static void main(String[] args) {
        System.out.println("---------------------------------------");
        System.out.println("   TEST Des endpoint - GESTION PARKING  ");
        System.out.println("---------------------------------------\n");

        // Initialiser la connexion
        DatabaseConnection.getInstance();

        // Test 1: Authentification
        testAuth();
        
        // Test 2: Gestion des places
        testParkingSpots();
        
        // Test 3: Gestion des véhicules
        testVehicles();

        // Test 4: Polymorphisme
        testPolymorphisme();

        // Test 5: Scénario complet (entrée et sortie)
        testCompleteScenario();

        // Test 6: ParkingService
        testParkingService();

        // Fermer la connexion
        DatabaseConnection.closeConnection();

        System.out.println("\n---------------------------------------");
        System.out.println("         TESTS TERMINÉS                ");
        System.out.println("---------------------------------------");
    }

    private static void testAuth() {
        System.out.println("\n--- TEST 1: AUTHENTIFICATION ---");
        UserDAO userDAO = new UserDAO();
        
        // Test avec admin
        User admin = userDAO.authenticate("admin", "admin");
        System.out.println("Auth admin/admin: " + (admin != null ? "  SUCCÈS - Role: " + admin.getRole() : "✗ ÉCHEC"));
        
        // Test avec mauvais mot de passe
        User wrong = userDAO.authenticate("admin", "wrong");
        System.out.println("Auth admin/wrong: " + (wrong == null ? "  SUCCÈS (refusé)" : "✗ ÉCHEC"));

        // on utilise le constructeur avec String qui convertit en enum
        User newUser = new User("rakoto", "1234", "user");
        userDAO.add(newUser);

        User rakoto = userDAO.authenticate("rakoto", "1234");
        System.out.println("Auth rakoto/1234: " + (rakoto != null ? "  SUCCÈS" : "✗ ÉCHEC"));
    }

    private static void testParkingSpots() {
        System.out.println("\n--- TEST 2: GESTION DES PLACES ---");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();

        // Lister toutes les places
        List<ParkingSpot> allSpots = spotDAO.getAll();
        System.out.println("Total places: " + allSpots.size());

        // Afficher les 5 premières places
        System.out.println("\n5 premières places:");
        for (int i = 0; i < Math.min(5, allSpots.size()); i++) {
            System.out.println("  " + allSpots.get(i));
        }

        // Compter les places libres
        System.out.println("\nPlaces libres: " + spotDAO.getAvailableSpotsCount() + "/" + spotDAO.getTotalSpots());
    }

    private static void testVehicles() {
        System.out.println("\n--- TEST 3: GESTION DES VÉHICULES ---");
        VehicleDAO vehicleDAO = new VehicleDAO();

        Car car1 = new Car("1234 TAO", "Rakoto Jean");
        car1.setParkingSpotId(1);
        vehicleDAO.add(car1);

        Moto moto1 = new Moto("5678 TAN", "Rasoa Marie");
        moto1.setParkingSpotId(2);
        vehicleDAO.add(moto1);

        List<Vehicle> all = vehicleDAO.getAll();
        System.out.println("Total véhicules: " + all.size());
        for (Vehicle v : all) {
            System.out.println("  " + v + " [TYPE: " + v.getVehicleType() + "]");
        }
    }

    private static void testPolymorphisme() {
        System.out.println("\n--- TEST 4: POLYMORPHISME ---");

        List<Vehicle> flotte = new java.util.ArrayList<>();
        flotte.add(new Car("AAA 001", "Jean"));
        flotte.add(new Moto("BBB 002", "Marie"));
        flotte.add(new Camion("CCC 003", "Pierre"));

        System.out.println("Flotte de vehicules:");
        for (Vehicle v : flotte) {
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

    private static void testParkingService() {
        System.out.println("\n--- TEST 6: PARKING SERVICE ---");
        ParkingService service = new ParkingService();

        // stats avant
        service.afficherStatistiques();

        // trouver une place libre automatiquement
        ParkingSpot place = service.trouverPlaceLibre();
        if (place == null) {
            System.out.println("✗ Aucune place libre pour tester le service !");
            return;
        }
        System.out.println("1. Place trouvée auto: " + place.getSpotNumber() + " (" + place.getSpotType() + ")");

        // entrer un vehicule via le service
        Car voiture = new Car("SERVICE 01", "Test Service");
        boolean entre = service.entrerVehicule(voiture, place.getId());
        System.out.println("2. Entrée véhicule: " + (entre ? "✓ OK" : "✗ ÉCHEC"));

        // stats apres entree
        service.afficherStatistiques();

        // sortir le vehicule via le service
        List<Vehicle> tous = service.getVehicleDAO().getAll();
        Vehicle dernierVehicule = tous.get(tous.size() - 1);
        boolean sorti = service.sortirVehicule(dernierVehicule.getId());
        System.out.println("3. Sortie véhicule: " + (sorti ? "✓ OK" : "✗ ÉCHEC"));

        // stats apres sortie - doit revenir comme avant
        service.afficherStatistiques();

        // tester trouverPlaceLibreParType
        ParkingSpot placeElec = service.trouverPlaceLibreParType(SpotType.ELECTRIQUE);
        System.out.println("4. Place ELECTRIQUE trouvée: " + (placeElec != null ? "✓ " + placeElec.getSpotNumber() : "✗ Aucune"));

        ParkingSpot placeHandicap = service.trouverPlaceLibreParType(SpotType.HANDICAPE);
        System.out.println("5. Place HANDICAPE trouvée: " + (placeHandicap != null ? "✓ " + placeHandicap.getSpotNumber() : "✗ Aucune"));
    }
}