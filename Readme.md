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
├── Main.java                  # Point d'entrée JavaFX
├── TestEndPoint.java          # Tests manuels en ligne de commande
├── dao/                       # Couche d'accès aux données
│   ├── IDao.java              # Interface générique CRUD
│   ├── BaseDAO.java           # Classe abstraite partagée
│   ├── UserDAO.java
│   ├── VehicleDAO.java
│   ├── ParkingSpotDAO.java
│   └── ClientDAO.java
├── database/
│   └── DatabaseConnection.java  # Singleton SQLite
├── enums/
│   ├── SpotType.java          # NORMAL, HANDICAPE, ELECTRIQUE
│   ├── UserRole.java          # ADMIN, USER
│   └── VehicleType.java       # VOITURE, MOTO, CAMION, SUV
├── models/                    # Entités métier
│   ├── BaseEntity.java
│   ├── User.java
│   ├── Vehicle.java
│   ├── Car.java / Moto.java / Camion.java
│   ├── ParkingSpot.java
│   └── Client.java
├── services/
│   └── ParkingService.java    # Logique métier principale
├── utils/
│   ├── PasswordUtil.java      # Hashage SHA-256 avec sel
│   ├── SessionManager.java    # Singleton session utilisateur
│   └── Validator.java         # Validation des saisies
└── views/                     # Interface JavaFX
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
mvn clean javafx:run
```

## Identifiants par défaut

| Champ      | Valeur  |
|------------|---------|
| Utilisateur | admin  |
| Mot de passe | admin |

---

## Workflow Git

| Branche       | Usage                        |
|---------------|------------------------------|
| `main`        | Version stable présentée     |
| `develop`     | Développement en cours       |
| `feat/xxx`    | Nouvelles fonctionnalités    |

---

## Modèle de données

```
users
  id, username, password (SHA-256+sel), role

parking_spots
  id, spot_number, spot_type, is_occupied, current_vehicle_id

clients
  id, nom, prenom, telephone, email,
  type_abonnement, numero_abonnement, date_debut, date_fin

vehicles
  id, plate_number, owner_name, vehicle_type,
  entry_time, exit_time, parking_spot_id (FK), client_id (FK)