package org.example.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Classe utilitaire pour le hashage et la verification des mots de passe.
 * Utilise SHA-256 avec un sel aleatoire pour renforcer la securite.
 * Toutes les methodes sont statiques - pas d'instanciation possible.
 *
 * Format du hash stocke en BDD : BASE64(sel):SHA256(sel+password)
 * Ce format permet de retrouver le sel lors de la verification.
 */
public class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH  = 16;

    private PasswordUtil() {}

    /**
     * Genere un sel aleatoire encode en Base64.
     *
     * @return une chaine Base64 representant 16 octets aleatoires
     */
    private static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Calcule le hash SHA-256 d'une chaine donnee.
     *
     * @param input la chaine a hasher
     * @return la representation hexadecimale du hash, ou null en cas d'erreur
     */
    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            byte[] hashedBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("[ERREUR] Algorithme de hashage indisponible : " + e.getMessage());
            return null;
        }
    }

    /**
     * Hashe un mot de passe avec un sel aleatoire.
     * Le sel est stocke avec le hash pour permettre la verification.
     *
     * @param password le mot de passe en clair
     * @return la chaine "sel:hash" a stocker en BDD, ou null en cas d'erreur
     */
    public static String hash(String password) {
        if (password == null || password.isEmpty()) return null;
        String salt   = generateSalt();
        String hashed = sha256(salt + password);
        if (hashed == null) return null;
        return salt + ":" + hashed;
    }

    /**
     * Verifie qu'un mot de passe en clair correspond au hash stocke en BDD.
     * Extrait le sel depuis le hash stocke, recalcule et compare.
     *
     * @param password  le mot de passe saisi par l'utilisateur
     * @param storedHash  la valeur "sel:hash" stockee en BDD
     * @return true si le mot de passe correspond, false sinon
     */
    public static boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) return false;
        String[] parts = storedHash.split(":");
        if (parts.length != 2) {
            // ancien format sans sel - comparaison directe pour compatibilite
            return storedHash.equals(sha256(password));
        }
        String salt        = parts[0];
        String expectedHash = parts[1];
        String actualHash  = sha256(salt + password);
        return actualHash != null && actualHash.equals(expectedHash);
    }
}