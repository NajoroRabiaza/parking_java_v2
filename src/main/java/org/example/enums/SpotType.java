package org.example.enums;

/**
 * Types de places de parking disponibles dans le systeme.
 * Correspond aux valeurs stockees dans la colonne spot_type de la table parking_spots.
 */
public enum SpotType {
    NORMAL,
    HANDICAPE,
    ELECTRIQUE;

    /**
     * Retourne un libelle lisible pour l'affichage dans l'interface.
     *
     * @return le nom du type formate pour l'affichage
     */
    public String getLibelle() {
        switch (this) {
            case NORMAL:     return "Normal";
            case HANDICAPE:  return "Handicape";
            case ELECTRIQUE: return "Electrique";
            default:         return this.name();
        }
    }
}