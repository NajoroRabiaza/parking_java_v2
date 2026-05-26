package org.example;

import org.example.dao.*;
import org.example.models.*;
import org.example.enums.*;
import org.example.database.DatabaseConnection;
import org.example.services.ParkingService;
import java.util.List;

/**
 * Classe de tests manuels en ligne de commande.
 * Permet de verifier le bon fonctionnement de toutes les couches
 * sans lancer l'interface JavaFX.
 *
 * Lancer avec : mvn exec:java -Dexec.mainClass="org.example.TestEndPoint"
 */
public class TestEndPoint {

    private static final String SEPARATOR =
            "---------------------------------------";

    public static void main(String[] args) {
        printHeader("TEST DES ENDPOINTS - GESTION PARKING");

        DatabaseConnection.getInstance();

        testAuth();
        testParkingSpots();
        testVehicles();
        testPolymorphisme();
        testCompleteScenario();
        testParkingService();

        DatabaseConnection.closeConnection();

        printHeader("TESTS TERMINES");
    }

    private static void printHeader(String title) {
        System.out.println(SEPARATOR);
        System.out.println("  " + title);
        System.out.println(SEPARATOR);
    }

    private static void printSection(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    private static void ok(String message) {
        System.out.println("  [OK] " + message);
    }

    private static void ko(String message) {
        System.out.println("  [KO] " + message);
    }

    private static void testAuth() {
        printSection("TEST 1 : AUTHENTIFICATION");
        UserDAO userDAO = new UserDAO();

        User admin = userDAO.authenticate("admin", "admin");
        if (admin != null) ok("Auth admin/admin -> Role : " + admin.getRole());
        else               ko("Auth admin/admin echouee");

        User wrong = userDAO.authenticate("admin", "wrong");
        if (wrong == null) ok("Auth admin/wrong correctement rejetee");
        else               ko("Auth admin/wrong aurait du echouer");

        User newUser = new User("rakoto", "1234", "user");
        userDAO.add(newUser);
        User rakoto = userDAO.authenticate("rakoto", "1234");
        if (rakoto != null) ok("Auth rakoto/1234 -> succes");
        else                ko("Auth rakoto/1234 echouee");
    }

    private static void testParkingSpots() {
        printSection("TEST 2 : GESTION DES PLACES");
        ParkingSpotDAO spotDAO = new ParkingSpotDAO();

        List<ParkingSpot> allSpots = spotDAO.getAll();
        ok("Total places : " + allSpots.size());

        System.out.println("  5 premieres places :");
        for (int i = 0; i < Math.min(5, allSpots.size()); i++) {
            System.out.println("    " + allSpots.get(i));
        }

        ok("Places libres : "
                + spotDAO.getAvailableSpotsCount()
                + " / " + spotDAO.getTotalSpots());
    }

    private static void testVehicles() {
        printSection("TEST 3 : GESTION DES VEHICULES");
        VehicleDAO vehicleDAO = new VehicleDAO();

        Car car1 = new Car("1234 TAO", "Rakoto Jean");
        car1.setParkingSpotId(1);
        vehicleDAO.add(car1);

        Moto moto1 = new Moto("5678 TAN", "Rasoa Marie");
        moto1.setParkingSpotId(2);
        vehicleDAO.add(moto1);

        List<Vehicle> all = vehicleDAO.getAll();
        ok("Total vehicules en historique : " + all.size());
        for (Vehicle v : all) {
            System.out.println("    " + v + " [TYPE: " + v.getVehicleType() + "]");
        }
    }

    private static void testPolymorphisme() {
        printSection("TEST 4 : POLYMORPHISME");

        List<Vehicle> flotte = new java.util.ArrayList<>();
        flotte.add(new Car("AAA 001", "Jean"));
        flotte.add(new Moto("BBB 002", "Marie"));
        flotte.add(new Camion("CCC 003", "Pierre"));

        ok("Flotte de " + flotte.size() + " vehicules :");
        for (Vehicle v : flotte) {
            System.out.println("    " + v.getDescription()
                    + " -> Type : " + v.getVehicleType());
        }
    }

    private static void testCompleteScenario() {
        printSection("TEST 5 : SCENARIO COMPLET ENTREE/SORTIE");
        ParkingSpotDAO spotDAO   = new ParkingSpotDAO();
        VehicleDAO vehicleDAO    = new VehicleDAO();

        List<ParkingSpot> freeSpots = spotDAO.getAvailableSpots();
        if (freeSpots.isEmpty()) {
            ko("Aucune place libre pour ce test");
            return;
        }

        ParkingSpot spot = freeSpots.get(0);
        ok("Place libre trouvee : " + spot.getSpotNumber()
                + " (" + spot.getSpotType() + ")");

        Car newCar = new Car("9999 TAO", "Test User");
        newCar.setParkingSpotId(spot.getId());
        vehicleDAO.add(newCar);

        List<Vehicle> all = vehicleDAO.getAll();
        Vehicle addedCar = all.get(all.size() - 1);
        ok("Vehicule cree ID : " + addedCar.getId());

        spotDAO.occupySpot(spot.getId(), addedCar.getId());
        ok("Place occupee : " + spot.getSpotNumber());
        ok("Places libres apres entree : " + spotDAO.getAvailableSpotsCount());

        vehicleDAO.markExit(addedCar.getId());
        spotDAO.freeSpot(spot.getId());
        ok("Vehicule sorti et place liberee");
        ok("Places libres apres sortie : " + spotDAO.getAvailableSpotsCount());
    }

    private static void testParkingService() {
        printSection("TEST 6 : PARKING SERVICE");
        ParkingService service = new ParkingService();

        int[] stats = service.getStatistics();
        ok("Stats avant : total=" + stats[0]
                + " libres=" + stats[1]
                + " occupes=" + stats[2]
                + " gares=" + stats[3]);

        ParkingSpot place = service.trouverPlaceLibre();
        if (place == null) {
            ko("Aucune place libre pour tester le service");
            return;
        }
        ok("Place libre trouvee : " + place.getSpotNumber());

        Vehicle voiture = ParkingService.creerVehicule(
                "Voiture", "SERVICE 01", "Test Service", 0);
        boolean entre = service.entrerVehicule(voiture, place.getId());
        if (entre) ok("Entree vehicule reussie");
        else       ko("Entree vehicule echouee");

        List<Vehicle> tous = service.getVehicleDAO().getAll();
        Vehicle dernier = tous.get(tous.size() - 1);
        boolean sorti = service.sortirVehicule(dernier.getId());
        if (sorti) ok("Sortie vehicule reussie");
        else       ko("Sortie vehicule echouee");

        ParkingSpot placeElec = service.trouverPlaceLibreParType(SpotType.ELECTRIQUE);
        if (placeElec != null) ok("Place ELECTRIQUE : " + placeElec.getSpotNumber());
        else                   ko("Aucune place ELECTRIQUE disponible");
    }
}