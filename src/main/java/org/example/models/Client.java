package org.example.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Modele Client - represent un client du parking
 * Un client peut posseder plusieurs vehicules
 * Relation : Client (1) ---> (N) Vehicle ---> (1) ParkingSpot
 * C'est ce lien qui permet de savoir quelle place un client occupe
 */
@Data
@NoArgsConstructor
// @AllArgsConstructor
public class Client extends BaseEntity {

    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    // type d'abonnement : Occasionnel, Mensuel, Annuel, VIP
    private String typeAbonnement;
    private String numeroAbonnement;

    // dates au format yyyy-MM-dd pour la BDD
    private String dateDebut;
    private String dateFin;

    public Client(String nom, String prenom, String telephone, String email,
                  String typeAbonnement, String numeroAbonnement,
                  String dateDebut, String dateFin) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
        this.typeAbonnement = typeAbonnement;
        this.numeroAbonnement = numeroAbonnement;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    // nom complet pratique pour l'affichage dans les ComboBox
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String getDescription() {
        return "Client [" + getNomComplet() + "] - " + typeAbonnement + " - Tel: " + telephone;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + telephone + ")";
    }
}
