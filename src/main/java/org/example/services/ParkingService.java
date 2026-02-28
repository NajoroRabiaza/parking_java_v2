package org.example.services;

import org.example.dao.ParkingSpotDAO;
import org.example.dao.VehicleDAO;
import org.example.models.ParkingSpot;
import org.example.models.Vehicle;
import org.example.enums.SpotType;

import java.util.List;

// ce service regroupe la logique metier complexe
// on utilise plusieurs DAOs ensemble
// le frontend va juste appeler les methodes de cette classe
// c'est une couche entre les DAOs et l'interface graphique. 
// Au lieu que le frontend appelle 3 méthodes différentes pour faire entrer un véhicule,
// il appelle juste parkingService.entrerVehicule() et le service s'occupe du reste.

// avant dans TestEndPoint pour faire entrer un véhicule on faisait : 
// vehicleDAO.add(car);          // étape 1
// spotDAO.occupySpot(spotId);   // étape 2
// Maintenant le frontend fait juste : parkingService.entrerVehicule(car, spotId); // tout en une seule ligne
public class ParkingService {

    // on a besoin des deux DAOs
    private VehicleDAO vehicleDAO;
    private ParkingSpotDAO spotDAO;

    public ParkingService() {
        this.vehicleDAO = new VehicleDAO();
        this.spotDAO = new ParkingSpotDAO();
    }

    // ENTREE D'UN VEHICULE
    // avant il fallait appeler vehicleDAO.add() + spotDAO.occupySpot() separement
    // maintenant on fait tout en une seule methode
    public boolean entrerVehicule(Vehicle vehicle, int spotId) {
        // - verifier que la place existe et est libre
        ParkingSpot spot = spotDAO.getById(spotId);

        if (spot == null) {
            System.out.println("La place n'existe pas !");
            return false;
        }

        if (spot.isOccupied()) {
            System.out.println("La place " + spot.getSpotNumber() + " est déjà occupée !");
            return false;
        }

        // - associer le vehicule a la place
        vehicle.setParkingSpotId(spotId);

        // - ajouter le vehicule dans la bdd
        boolean vehiculeAjoute = vehicleDAO.add(vehicle);
        if (!vehiculeAjoute) {
            System.out.println("Impossible d'ajouter le véhicule !");
            return false;
        }

        // - recuperer l'id du vehicule qu'on vient d'ajouter
        List<Vehicle> tous = vehicleDAO.getAll();
        Vehicle vehiculeAjoute2 = tous.get(tous.size() - 1);

        // — occuper la place
        spotDAO.occupySpot(spotId, vehiculeAjoute2.getId());

        System.out.println("Véhicule " + vehicle.getPlateNumber() + " garé à la place " + spot.getSpotNumber());
        return true;
    }

    // SORTIE D'UN VEHICULE
    // avant il fallait appeler vehicleDAO.markExit() + spotDAO.freeSpot() separement
    public boolean sortirVehicule(int vehicleId) {
        // - verifier que le vehicule existe
        Vehicle vehicle = vehicleDAO.getById(vehicleId);

        if (vehicle == null) {
            System.out.println("Véhicule introuvable ID " + vehicleId);
            return false;
        }

        // - enregistrer la sortie du vehicule
        vehicleDAO.markExit(vehicleId);

        // - liberer la place
        spotDAO.freeSpot(vehicle.getParkingSpotId());

        System.out.println("Véhicule " + vehicle.getPlateNumber() + " sorti du parking");
        return true;
    }

    // TROUVER UNE PLACE LIBRE AUTOMATIQUEMENT
    // cherche la premiere place libre disponible
    public ParkingSpot trouverPlaceLibre() {
        List<ParkingSpot> placesLibres = spotDAO.getAvailableSpots();

        if (placesLibres.isEmpty()) {
            System.out.println("Parking complet ! Aucune place disponible.");
            return null;
        }

        return placesLibres.get(0);
    }

    // TROUVER UNE PLACE LIBRE PAR TYPE
    // utile si on veut une place handicapé ou electrique specifiquement
    public ParkingSpot trouverPlaceLibreParType(SpotType type) {
        List<ParkingSpot> placesLibres = spotDAO.getAvailableSpots();

        for (ParkingSpot place : placesLibres) {
            if (place.getSpotType() == type) {
                return place;
            }
        }

        System.out.println("Aucune place de type " + type + " disponible !");
        return null;
    }

    // STATISTIQUES DU PARKING
    // retourne un resume de l'etat du parking
    public void afficherStatistiques() {
        int total = spotDAO.getTotalSpots();
        int libres = spotDAO.getAvailableSpotsCount();
        int occupes = total - libres;
        List<Vehicle> vehiculesGares = vehicleDAO.getCurrentlyParked();

        System.out.println("\n===== STATISTIQUES PARKING =====");
        System.out.println("Total places    : " + total);
        System.out.println("Places libres   : " + libres);
        System.out.println("Places occupées : " + occupes);
        System.out.println("Véhicules garés : " + vehiculesGares.size());
        System.out.println("================================\n");
    }

    // GETTERS pour que le frontend puisse acceder aux DAOs si besoin
    public VehicleDAO getVehicleDAO() { return vehicleDAO; }
    public ParkingSpotDAO getSpotDAO() { return spotDAO; }
}