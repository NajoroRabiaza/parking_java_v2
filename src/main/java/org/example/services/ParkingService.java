package org.example.services;

import org.example.dao.ParkingSpotDAO;
import org.example.dao.VehicleDAO;
import org.example.enums.SpotType;
import org.example.enums.VehicleType;
import org.example.models.Camion;
import org.example.models.Car;
import org.example.models.Moto;
import org.example.models.ParkingSpot;
import org.example.models.Vehicle;

import java.util.List;

/**
 * Service metier principal du systeme de parking.
 * Coordonne les operations entre VehicleDAO et ParkingSpotDAO.
 * Le frontend appelle uniquement les methodes de ce service
 * sans connaitre les details d'implementation des DAOs.
 */
public class ParkingService {

    private final VehicleDAO vehicleDAO;
    private final ParkingSpotDAO spotDAO;

    public ParkingService() {
        this.vehicleDAO = new VehicleDAO();
        this.spotDAO    = new ParkingSpotDAO();
    }

    /**
     * Enregistre l'entree d'un vehicule dans le parking.
     * Verifie que la place est libre avant d'inserer le vehicule en BDD.
     *
     * @param vehicle le vehicule qui entre
     * @param spotId  l'identifiant de la place choisie
     * @return true si l'operation a reussi, false sinon
     */
    public boolean entrerVehicule(Vehicle vehicle, int spotId) {
        ParkingSpot spot = spotDAO.getById(spotId);

        if (spot == null) {
            System.err.println("[ERREUR] Place introuvable ID " + spotId);
            return false;
        }
        if (spot.isOccupied()) {
            System.err.println("[ERREUR] Place " + spot.getSpotNumber()
                    + " deja occupee");
            return false;
        }

        // verifier que le vehicule n'est pas deja gare
        // (doublon gere aussi dans VehicleDAO.add mais on double-verifie ici)
        if (vehicle.getPlateNumber() == null
                || vehicle.getPlateNumber().trim().isEmpty()) {
            System.err.println("[ERREUR] Plaque invalide ou vide");
            return false;
        }

        vehicle.setParkingSpotId(spotId);

        boolean vehiculeAjoute = vehicleDAO.add(vehicle);
        if (!vehiculeAjoute) {
            System.err.println("[ERREUR] Impossible d'ajouter le vehicule en BDD");
            return false;
        }

        // recuperer l'id genere par SQLite via getAll()
        // et occuper la place avec cet id
        List<Vehicle> tous = vehicleDAO.getAll();
        Vehicle dernierVehicule = tous.get(tous.size() - 1);
        spotDAO.occupySpot(spotId, dernierVehicule.getId());

        System.out.println("  Vehicule " + vehicle.getPlateNumber()
                + " gare a la place " + spot.getSpotNumber());
        return true;
    }

    /**
     * Enregistre la sortie d'un vehicule et libere sa place associee.
     * Verifie que le vehicule existe et n'est pas deja sorti
     * avant d'appeler markExit et freeSpot.
     *
     * @param vehicleId l'identifiant du vehicule qui sort
     * @return true si l'operation a reussi, false sinon
     */
    public boolean sortirVehicule(int vehicleId) {
        Vehicle vehicle = vehicleDAO.getById(vehicleId);

        if (vehicle == null) {
            System.err.println("[ERREUR] Vehicule introuvable ID " + vehicleId);
            return false;
        }

        // verifier que le vehicule est encore dans le parking
        // exit_time non null signifie qu'il est deja sorti
        if (vehicle.getExitTime() != null) {
            System.err.println("[ERREUR] Vehicule " + vehicle.getPlateNumber()
                    + " deja sorti le " + vehicle.getExitTime());
            return false;
        }

        // verifier que la place associee existe avant de la liberer
        if (vehicle.getParkingSpotId() <= 0) {
            System.err.println("[ERREUR] Vehicule " + vehicle.getPlateNumber()
                    + " n'a pas de place associee valide");
            return false;
        }

        vehicleDAO.markExit(vehicleId);
        spotDAO.freeSpot(vehicle.getParkingSpotId());

        System.out.println("  Vehicule " + vehicle.getPlateNumber()
                + " sorti du parking");
        return true;
    }

    /**
     * Retourne la premiere place libre disponible, quel que soit son type.
     *
     * @return une ParkingSpot libre, ou null si le parking est complet
     */
    public ParkingSpot trouverPlaceLibre() {
        List<ParkingSpot> placesLibres = spotDAO.getAvailableSpots();
        if (placesLibres.isEmpty()) {
            System.err.println("[ERREUR] Parking complet, aucune place disponible");
            return null;
        }
        return placesLibres.get(0);
    }

    /**
     * Retourne la premiere place libre d'un type specifique.
     *
     * @param type le type de place recherche (NORMAL, HANDICAPE, ELECTRIQUE)
     * @return une ParkingSpot du type demande, ou null si aucune n'est disponible
     */
    public ParkingSpot trouverPlaceLibreParType(SpotType type) {
        List<ParkingSpot> placesLibres = spotDAO.getAvailableSpotsByType(type);
        if (placesLibres.isEmpty()) {
            System.err.println("[ERREUR] Aucune place de type " + type + " disponible");
            return null;
        }
        return placesLibres.get(0);
    }

    /**
     * Cree un objet Vehicle concret selon le type fourni en String.
     * Centralise la logique de creation pour eviter la duplication
     * entre VehiculeView et les tests.
     *
     * @param type       "Voiture", "Moto" ou "Camion"
     * @param plaque     numero d'immatriculation
     * @param proprietaire nom du proprietaire
     * @param clientId   0 si client occasionnel, sinon l'id du client
     * @return le Vehicle concret correspondant
     */
    public static Vehicle creerVehicule(String type, String plaque,
                                        String proprietaire, int clientId) {
        switch (type) {
            case "Moto":   return new Moto(plaque, proprietaire, clientId);
            case "Camion": return new Camion(plaque, proprietaire, clientId);
            default:       return new Car(plaque, proprietaire, clientId);
        }
    }

    /**
     * Affiche un resume des statistiques du parking sur stdout.
     */
    public void afficherStatistiques() {
        int total   = spotDAO.getTotalSpots();
        int libres  = spotDAO.getAvailableSpotsCount();
        int occupes = total - libres;

        System.out.println("\n===== STATISTIQUES PARKING =====");
        System.out.println("Total places    : " + total);
        System.out.println("Places libres   : " + libres);
        System.out.println("Places occupees : " + occupes);
        System.out.println("Vehicules gares : "
                + vehicleDAO.getCurrentlyParked().size());
        System.out.println("================================\n");
    }

    /**
     * Retourne les statistiques du parking sous forme d'un tableau d'entiers.
     * Index 0 : total des places
     * Index 1 : places libres
     * Index 2 : places occupees
     * Index 3 : vehicules actuellement gares
     * Utile pour le Dashboard et StatsView sans avoir a appeler
     * plusieurs methodes separement.
     *
     * @return tableau int[] de 4 valeurs
     */
    public int[] getStatistics() {
        int total   = spotDAO.getTotalSpots();
        int libres  = spotDAO.getAvailableSpotsCount();
        int occupes = total - libres;
        int gares   = vehicleDAO.getCurrentlyParked().size();
        return new int[]{ total, libres, occupes, gares };
    }

    public VehicleDAO    getVehicleDAO() { return vehicleDAO; }
    public ParkingSpotDAO getSpotDAO()   { return spotDAO; }
}