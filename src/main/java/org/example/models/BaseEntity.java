package org.example.models;

import lombok.Getter;
import lombok.Setter;

// classe abstraite de base - tous les modeles vont heriter d'elle
// comme ca on repete pas le champ id dans chaque classe
public abstract class BaseEntity {

    @Getter @Setter
    private int id;

    // methode abstraite - chaque classe enfant doit expliquer ce qu'elle est
    public abstract String getDescription();
}