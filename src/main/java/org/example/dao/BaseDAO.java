package org.example.dao;

import org.example.database.DatabaseConnection;
import java.sql.Connection;

/**
 * Classe abstraite partagee par tous les DAOs.
 * Fournit l'acces a la connexion BDD et deux methodes utilitaires de log.
 * Les classes filles implementent les methodes concretes de IDao.
 *
 * @param <T> le type du modele gere par le DAO
 */
public abstract class BaseDAO<T> implements IDao<T> {

    /**
     * Retourne la connexion SQLite active.
     * Accessible uniquement par les classes filles (protected).
     */
    protected Connection getConnection() {
        return DatabaseConnection.getInstance();
    }

    /**
     * Affiche un message d'erreur sur stderr avec le contexte de l'action.
     *
     * @param action  description de l'operation qui a echoue
     * @param message message de l'exception SQLException
     */
    protected void logError(String action, String message) {
        System.err.println("[ERREUR] " + action + " : " + message);
    }

    /**
     * Affiche un message de succes sur stdout.
     *
     * @param message description de l'operation reussie
     */
    protected void logSuccess(String message) {
        System.out.println("  " + message);
    }
}