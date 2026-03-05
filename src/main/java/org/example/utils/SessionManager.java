package org.example.utils;

import org.example.models.User;
import org.example.enums.UserRole;

// classe qui garde en memoire l'utilisateur connecte
// c'est un Singleton - une seule instance dans toute l'application
// le frontend peut appeler SessionManager.getInstance().getUserConnecte()
// pour savoir qui est connecte et quel est son role
public class SessionManager {

    // l'unique instance du SessionManager
    private static SessionManager instance = null;

    // l'utilisateur actuellement connecte (null si personne est connecte)
    private User userConnecte = null;

    // constructeur prive - on peut pas faire new SessionManager()
    private SessionManager() {}

    // recuperer l'unique instance - comme DatabaseConnection
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    // appeler cette methode apres un login reussi
    public void connecter(User user) {
        this.userConnecte = user;
        System.out.println("✓ Session ouverte pour : " + user.getUsername() + " (" + user.getRole() + ")");
    }

    // appeler cette methode quand l'utilisateur clique sur deconnexion
    public void deconnecter() {
        if (userConnecte != null) {
            System.out.println("✓ Session fermée pour : " + userConnecte.getUsername());
        }
        this.userConnecte = null;
    }

    // verifier si quelqu'un est connecte
    public boolean estConnecte() {
        return userConnecte != null;
    }

    // recuperer l'utilisateur connecte
    // le frontend appelle ca pour savoir qui est la
    public User getUserConnecte() {
        return userConnecte;
    }

    // verifier si l'utilisateur connecte est un admin
    // utile pour afficher ou cacher certains boutons dans le dashboard
    public boolean estAdmin() {
        if (!estConnecte()) return false;
        return userConnecte.getRole() == UserRole.ADMIN;
    }

    // recuperer juste le nom de l'utilisateur connecte
    // pratique pour afficher "Bienvenue, Rakoto !" dans le dashboard
    public String getNomConnecte() {
        if (!estConnecte()) return "Inconnu";
        return userConnecte.getUsername();
    }
}