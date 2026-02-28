package org.example.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// classe utilitaire pour hasher les mots de passe
// on peut pas instancier cette classe car tout est static
public class PasswordUtil {

    // on peut pas faire new PasswordUtil()
    private PasswordUtil() {}

    // hasher un mot de passe en SHA-256
    // SHA-256 c'est mieux que MD5 car plus de securite
    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());

            // convertir les bytes en string hexadecimal
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            System.out.println("  Erreur hashage : " + e.getMessage());
            return null;
        }
    }

    // verifier si un mot de passe correspond a son hash
    // on hash le mot de passe saisi et on compare avec celui en bdd
    public static boolean verify(String password, String hashedPassword) {
        String hashedInput = hash(password);
        return hashedInput != null && hashedInput.equals(hashedPassword);
    }
}