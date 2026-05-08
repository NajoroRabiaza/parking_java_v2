package org.example.utils;

import org.example.models.User;
import org.example.enums.UserRole;

/**
 * Gestionnaire de session utilisateur - pattern Singleton.
 * Garde en memoire l'utilisateur connecte pendant toute la duree
 * de l'application. Une seule instance existe dans la JVM.
 *
 * Usage typique :
 *   SessionManager.getInstance().connecter(user);
 *   SessionManager.getInstance().estAdmin();
 *   SessionManager.getInstance().deconnecter();
 */
public class SessionManager {

    private static SessionManager instance = null;

    /** L'utilisateur actuellement connecte, null si personne n'est connecte. */
    private User userConnecte = null;

    private SessionManager() {}

    /**
     * Retourne l'unique instance du SessionManager.
     * Cree l'instance au premier appel (lazy initialization).
     *
     * @return l'instance unique de SessionManager
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Ouvre une session pour l'utilisateur donne.
     * A appeler apres un login reussi via UserDAO.authenticate().
     *
     * @param user l'utilisateur authentifie
     */
    public void connecter(User user) {
        this.userConnecte = user;
        System.out.println("  Session ouverte pour : "
                + user.getUsername() + " (" + user.getRole() + ")");
    }

    /**
     * Ferme la session courante.
     * A appeler quand l'utilisateur clique sur Deconnexion.
     */
    public void deconnecter() {
        if (userConnecte != null) {
            System.out.println("  Session fermee pour : " + userConnecte.getUsername());
        }
        this.userConnecte = null;
    }

    /**
     * Indique si un utilisateur est actuellement connecte.
     *
     * @return true si une session est active, false sinon
     */
    public boolean estConnecte() {
        return userConnecte != null;
    }

    /**
     * Retourne l'utilisateur actuellement connecte.
     *
     * @return le User connecte, ou null si aucune session n'est active
     */
    public User getUserConnecte() {
        return userConnecte;
    }

    /**
     * Indique si l'utilisateur connecte a le role ADMIN.
     *
     * @return true si connecte et role ADMIN, false sinon
     */
    public boolean estAdmin() {
        if (!estConnecte()) return false;
        return userConnecte.getRole() == UserRole.ADMIN;
    }

    /**
     * Retourne le nom d'utilisateur de la session courante.
     *
     * @return le username connecte, ou "Inconnu" si aucune session active
     */
    public String getNomConnecte() {
        if (!estConnecte()) return "Inconnu";
        return userConnecte.getUsername();
    }
}