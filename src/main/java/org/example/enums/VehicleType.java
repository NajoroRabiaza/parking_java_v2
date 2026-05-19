package org.example.enums;

/**
 * Types de vehicules acceptes dans le systeme de parking.
 * Chaque valeur correspond a une sous-classe concrete de Vehicle.
 *
 * VOITURE = Car.java
 * MOTO    = Moto.java
 * CAMION  = Camion.java
 * SUV     = traite comme VOITURE dans le systeme actuel
 */
public enum VehicleType {
    VOITURE,
    MOTO,
    CAMION,
    SUV;

    /**
     * Retourne un libelle lisible pour l'affichage dans l'interface.
     *
     * @return le nom du type en francais avec majuscule initiale
     */
    public String getLibelle() {
        switch (this) {
            case VOITURE: return "Voiture";
            case MOTO:    return "Moto";
            case CAMION:  return "Camion";
            case SUV:     return "SUV";
            default:      return this.name();
        }
    }
}