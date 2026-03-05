package org.example.utils;

// classe utilitaire pour valider les données avant de les mettre en bdd
// tout est static - on fait juste Validator.validerPlaque("1234 TAO")
public class Validator {

    private Validator() {}

    // ===== VALIDATION UTILISATEUR =====

    // le username doit avoir au moins 3 caracteres et pas d'espaces
    public static boolean validerUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("❌ Username vide !");
            return false;
        }
        if (username.length() < 3) {
            System.out.println("❌ Username trop court (minimum 3 caractères) !");
            return false;
        }
        if (username.contains(" ")) {
            System.out.println("❌ Username ne doit pas contenir d'espaces !");
            return false;
        }
        return true;
    }

    // le mot de passe doit avoir au moins 4 caracteres
    public static boolean validerPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            System.out.println("❌ Mot de passe vide !");
            return false;
        }
        if (password.length() < 4) {
            System.out.println("❌ Mot de passe trop court (minimum 4 caractères) !");
            return false;
        }
        return true;
    }

    // ===== VALIDATION VEHICULE =====

    // la plaque doit pas etre vide et avoir au moins 4 caracteres
    // exemple valide : "1234 TAO", "ABC 123"
    public static boolean validerPlaque(String plaque) {
        if (plaque == null || plaque.trim().isEmpty()) {
            System.out.println("❌ Plaque vide !");
            return false;
        }
        if (plaque.length() < 4) {
            System.out.println("❌ Plaque trop courte !");
            return false;
        }
        // on verifie que la plaque contient au moins un chiffre et une lettre
        boolean aUnChiffre = false;
        boolean aUneLettre = false;
        for (char c : plaque.toCharArray()) {
            if (Character.isDigit(c)) aUnChiffre = true;
            if (Character.isLetter(c)) aUneLettre = true;
        }
        if (!aUnChiffre || !aUneLettre) {
            System.out.println("❌ Plaque invalide ! Elle doit contenir des lettres et des chiffres.");
            return false;
        }
        return true;
    }

    // le nom du proprietaire doit pas etre vide
    public static boolean validerNomProprietaire(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            System.out.println("❌ Nom du propriétaire vide !");
            return false;
        }
        if (nom.length() < 2) {
            System.out.println("❌ Nom trop court !");
            return false;
        }
        return true;
    }

    // ===== VALIDATION PLACE DE PARKING =====

    // le numero de place doit pas etre vide
    // exemple valide : "P01", "A12"
    public static boolean validerNumeroPlace(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            System.out.println("❌ Numéro de place vide !");
            return false;
        }
        if (numero.length() < 2) {
            System.out.println("❌ Numéro de place trop court !");
            return false;
        }
        return true;
    }

    // ===== METHODE GLOBALE =====

    // valider un vehicule entier d'un coup
    public static boolean validerVehicule(String plaque, String proprietaire) {
        boolean plaqueOk = validerPlaque(plaque);
        boolean proprietaireOk = validerNomProprietaire(proprietaire);
        return plaqueOk && proprietaireOk;
    }

    // valider un utilisateur entier d'un coup
    public static boolean validerUtilisateur(String username, String password) {
        boolean usernameOk = validerUsername(username);
        boolean passwordOk = validerPassword(password);
        return usernameOk && passwordOk;
    }
}