package org.example.dao;

import java.util.List;

// interface generique pour tous les DAOs
// le T c'est le type de l'objet (User, Vehicle, ParkingSpot...)
// comme ca tous les DAOs ont les memes methodes de base
public interface IDao<T> {

    boolean add(T obj);

    T getById(int id);

    List<T> getAll();

    boolean update(T obj);

    boolean delete(int id);
}