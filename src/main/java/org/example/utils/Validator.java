package org.example.utils;

/**
 * Classe utilitaire pour valider les donnees avant insertion en BDD.
 * Toutes les methodes sont statiques - on appelle directement Validator.validerPlaque("1234 TCD").
 * Les erreurs sont signalees sur stderr avec le prefixe [ERREUR].
 */
public class Validator {

    private Validator() {}

    // VALIDATION UTILISATEUR

    public static boolean validerUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.err.println("[ERREUR] Username vide ou nul");
            return false;
        }
        if (username.length() < 3) {
            System.err.println("[ERREUR] Username trop court (minimum 3 caracteres) : " + username);
            return false;
        }
        if (username.contains(" ")) {
            System.err.println("[ERREUR] Username ne doit pas contenir d'espaces : " + username);
            return false;
        }
        return true;
    }

    public static boolean validerPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            System.err.println("[ERREUR] Mot de passe vide ou nul");
            return false;
        }
        if (password.length() < 4) {
            System.err.println("[ERREUR] Mot de passe trop court (minimum 4 caracteres)");
            return false;
        }
        return true;
    }

    // VALIDATION VEHICULE

    public static boolean validerPlaque(String plaque) {
        if (plaque == null || plaque.trim().isEmpty()) {
            System.err.println("[ERREUR] Plaque vide ou nulle");
            return false;
        }
        plaque = plaque.trim();
        if (plaque.length() < 4) {
            System.err.println("[ERREUR] Plaque trop courte : " + plaque);
            return false;
        }
        boolean aUnChiffre = false;
        boolean aUneLettre = false;
        for (char c : plaque.toCharArray()) {
            if (Character.isDigit(c))  aUnChiffre = true;
            if (Character.isLetter(c)) aUneLettre = true;
        }
        if (!aUnChiffre || !aUneLettre) {
            System.err.println("[ERREUR] Plaque invalide (lettres + chiffres requis) : " + plaque);
            return false;
        }
        return true;
    }

    public static boolean validerNomProprietaire(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            System.err.println("[ERREUR] Nom du proprietaire vide ou nul");
            return false;
        }
        if (nom.trim().length() < 2) {
            System.err.println("[ERREUR] Nom trop court : " + nom);
            return false;
        }
        return true;
    }

    // VALIDATION PLACE

    public static boolean validerNumeroPlace(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            System.err.println("[ERREUR] Numero de place vide ou nul");
            return false;
        }
        if (numero.trim().length() < 2) {
            System.err.println("[ERREUR] Numero de place trop court : " + numero);
            return false;
        }
        return true;
    }

    // METHODES GLOBALES

    public static boolean validerVehicule(String plaque, String proprietaire) {
        return validerPlaque(plaque) && validerNomProprietaire(proprietaire);
    }

    public static boolean validerUtilisateur(String username, String password) {
        return validerUsername(username) && validerPassword(password);
    }
}