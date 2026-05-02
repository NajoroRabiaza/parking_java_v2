package org.example.dao;

import java.util.List;

/**
 * Interface generique pour tous les DAOs du projet.
 * Le type T represente le modele concerne (User, Vehicle, ParkingSpot...).
 * Toutes les classes DAO doivent implementer ces cinq methodes de base.
 */
public interface IDao<T> {

    /** Insere un nouvel objet en base de donnees. */
    boolean add(T obj);

    /** Recupere un objet par son identifiant unique. */
    T getById(int id);

    /** Recupere tous les objets de la table correspondante. */
    List<T> getAll();

    /** Met a jour un objet existant en base de donnees. */
    boolean update(T obj);

    /** Supprime un objet par son identifiant unique. */
    boolean delete(int id);
}