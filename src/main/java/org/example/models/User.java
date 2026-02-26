package org.example.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import org.example.enums.UserRole;

// @Data genere automatiquement tous les getters, setters, toString, equals
// @NoArgsConstructor genere le constructeur vide
// @AllArgsConstructor genere le constructeur avec tous les parametres
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class User extends BaseEntity {

    private String username;
    private String password;
    private UserRole role;  // on utilise l'enum au lieu de String maintenant

    // constructeur pratique sans l'id
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        // on convertit le String en enum
        this.role = UserRole.valueOf(role.toUpperCase());
    }

    // methode heritee de BaseEntity - obligatoire
    @Override
    public String getDescription() {
        return "Utilisateur: " + username + " | Role: " + role;
    }
}