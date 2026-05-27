# Parking Master — Système de Gestion de Parking

Application desktop Java/JavaFX connectée à une base de données SQLite.
Permet de gérer les entrées et sorties de véhicules, les places de parking,
les clients et leurs abonnements.

---

## Stack technique

- Java 17
- JavaFX (interface graphique)
- SQLite (base de données locale via JDBC)
- Lombok (réduction du boilerplate)
- Maven (gestion des dépendances et build)

---

## Architecture

```
src/main/java/org/example/
├── Main.java
├── TestEndPoint.java
├── dao/
│   ├── IDao.java
│   ├── BaseDAO.java
│   ├── UserDAO.java
│   ├── VehicleDAO.java
│   ├── ParkingSpotDAO.java
│   └── ClientDAO.java
├── database/
│   └── DatabaseConnection.java
├── enums/
│   ├── SpotType.java
│   ├── UserRole.java
│   └── VehicleType.java
├── models/
│   ├── BaseEntity.java
│   ├── User.java
│   ├── Vehicle.java
│   ├── Car.java / Moto.java / Camion.java
│   ├── ParkingSpot.java
│   └── Client.java
├── services/
│   └── ParkingService.java
├── utils/
│   ├── PasswordUtil.java
│   ├── SessionManager.java
│   └── Validator.java
└── views/
    ├── LoginView.java
    ├── DashboardView.java
    ├── VehiculeView.java
    ├── PlaceView.java
    ├── ClientView.java
    └── StatsView.java
```

---

## Lancer le projet

```bash
# Compiler et lancer l'interface JavaFX
mvn clean javafx:run

# Lancer les tests manuels en ligne de commande
mvn exec:java -Dexec.mainClass="org.example.TestEndPoint"
```

---

## Identifiants par défaut

| Champ        | Valeur  |
|--------------|---------|
| Utilisateur  | admin   |
| Mot de passe | admin   |

---

## Fonctionnalités

**Gestion des véhicules**
- Enregistrement des entrées avec assignation automatique de place
- Enregistrement des sorties avec libération de la place
- Recherche par plaque d'immatriculation
- Calcul de la durée de stationnement en temps réel

**Gestion des places**
- Trois types de places : Normal, Handicapé, Électrique
- Ajout et suppression de places
- Filtrage par statut (libre / occupé)

**Gestion des clients**
- Quatre types d'abonnement : Occasionnel, Mensuel, Annuel, VIP
- Génération automatique du numéro d'abonnement
- Suivi de la place actuelle via la relation Client → Véhicule → Place
- Renouvellement d'abonnement en un clic

**Statistiques**
- Taux d'occupation en temps réel
- Répartition des véhicules par type
- Comptage des utilisateurs par rôle

---

## Modèle de données

```
users
  id, username, password (SHA-256 + sel), role

parking_spots
  id, spot_number, spot_type, is_occupied, current_vehicle_id

clients
  id, nom, prenom, telephone, email,
  type_abonnement, numero_abonnement, date_debut, date_fin

vehicles
  id, plate_number, owner_name, vehicle_type,
  entry_time, exit_time,
  parking_spot_id (FK → parking_spots),
  client_id      (FK → clients)
```

---

## Workflow Git

| Branche    | Usage                     |
|------------|---------------------------|
| main       | Version stable            |
| develop    | Développement en cours    |
| feat/xxx   | Nouvelles fonctionnalités |
```