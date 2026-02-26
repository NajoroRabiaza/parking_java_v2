package org.example.dao;

import org.example.database.DatabaseConnection;
import java.sql.Connection;

// classe abstraite - les 3 DAO vont heriter d'elle
// elle implemente l'interface IDao mais laisse les methodes aux classes filles
public abstract class BaseDAO<T> implements IDao<T> {

    // methode commune a tous les DAOs pour avoir la connexion
    // protected = accessible par les classes filles seulement
    protected Connection getConnection() {
        return DatabaseConnection.getInstance();
    }

    // petite methode utile pour afficher les erreurs
    protected void logError(String action, String message) {
        System.out.println("❌ Erreur " + action + " : " + message);
    }

    protected void logSuccess(String message) {
        System.out.println("✓ " + message);
    }
}