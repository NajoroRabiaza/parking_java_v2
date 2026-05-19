package org.example.enums;

/**
 * Roles disponibles pour les utilisateurs du systeme.
 * Controle les droits d'acces dans l'interface graphique.
 *
 * ADMIN → acces complet, peut gerer les utilisateurs
 * USER  → acces lecture, peut consulter mais pas administrer
 */
public enum UserRole {
    ADMIN,
    USER;

    /**
     * Retourne un libelle lisible pour l'affichage dans l'interface.
     *
     * @return le nom du role en francais
     */
    public String getLibelle() {
        switch (this) {
            case ADMIN: return "Administrateur";
            case USER:  return "Utilisateur";
            default:    return this.name();
        }
    }
}