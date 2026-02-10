🅿️ ParkingMaster - Gestion de Parking Desktop

Une application de bureau robuste développée en Java dédiée à la gestion automatisée d'un parking. 
Ce projet met l'accent sur une interface utilisateur intuitive, la sécurité des données et une architecture de code rigoureuse.

## Git Flow

Pour garantir la qualité du code on utilise une stratégie de branches structurée :

### 1. Les Branches principales
- **`main`** : Contient uniquement le code stable et final. C'est la version qui sera présentée. Aucun commit direct n'est autorisé sur cette branche.
- **`develop`** : Branche principale de travail. C'est ici que nous fusionnons nos fonctionnalités terminées pour tester l'intégration globale.

### 2. Les Branches de fonctionnalités (`feat/`)
Chaque nouvelle tâche (UI, Base de données, Authentification) doit être développée dans sa propre branche :
- Format : `feat/nom-de-la-fonctionnalite`
- Exemple : `feat/structure-initiale` ou `feat/ecran-login`

### 3. Workflow
1. **Récuperation** : Dans la branche `develop` :
   ```bash
   git checkout develop
   git pull origin develop
   ```

2. **Création** : Toujours à partir de develop :
```bash
   git checkout develop
   git checkout -b feat/ma-tache
```
### 🚀 Comment travailler ensemble ?

Chaque fois que tu veux ajouter une fonctionnalité (ex: créer l'interface de login) :

1. **Prépare ton dossier** : Va sur `develop` et récupère les nouveautés.
   `git checkout develop` puis `git pull`
   
2. **Crée ton espace de travail** : 
   `git checkout -b feat/nom-de-ta-tache`
   
3. **Travaille et sauvegarde** : Fais ton code, puis :
   `git add .`
   `git commit -m "Explication de ce que j'ai fait"`
   
4. **Envoie sur GitHub** : 
   `git push -u origin feat/nom-de-ta-tache`
   
5. **Demande d'avis** : Va sur GitHub.com et clique sur "New Pull Request" pour fusionner ton travail dans `develop`.

# Options d'UI Recommandées


## 1. AtlantaFX (Le choix n°1 - Modernisme & CSS)
C'est la bibliothèque la plus actuelle. Elle transforme JavaFX pour lui donner un look proche de GitHub ou des IDE JetBrains.
- **Style** : Flat Design, très propre, avec un support natif du Mode Sombre (Dark Mode).
- **Pourquoi le choisir ?** : Elle est basée sur le CSS. avec des bases en Web, c'est l'option la plus intuitive.
- **Mise en œuvre** : On importe une feuille de style `.css` fournie par la bibliothèque et on l'applique à la `Scene`.

## 2. JFoenix (L'alternative Material Design)
Si nous voulons que l'application ressemble à une interface Google ou une application Android moderne.
- **Style** : Material Design (ombres portées, boutons avec effets d'ondes/ripple, composants animés).
- **Pourquoi le choisir ?** : Très impressionnant visuellement pour une présentation de projet.
- **Mise en œuvre** : Utilise des composants spécifiques (ex: `JFXButton` au lieu de `Button`).

## 3. FlatLaf (L'option de secours / Swing)
À utiliser uniquement si nous décidions de basculer sur Swing plutôt que JavaFX.
- **Style** : Sobre, plat et très léger. C'est le style utilisé par IntelliJ IDEA.
- **Pourquoi le choisir ?** : C'est l'option la plus stable et la plus simple à configurer pour une exécution multi-plateforme (Windows/Linux/Mac).

---

# 🛠️ Outils & Standards de conception

Pour garantir un code propre (critère d'examen), nous devons suivre ces règles :

1. **Scene Builder** : Utilisation obligatoire pour créer les fichiers `.fxml`. Cela permet de "dessiner" l'interface graphiquement sans coder chaque bouton à la main.
2. **Séparation des styles** : 
   - La structure est dans le `.fxml`.
   - Le design est dans un fichier `.css` séparé (ne pas mettre de style "inline" dans Scene Builder).
3. **Responsivité** : Utiliser les conteneurs JavaFX (`BorderPane`, `GridPane`, `HBox/VBox`) pour que l'interface de gestion du parking s'adapte à la taille de la fenêtre.
4. **Validation Visuelle** : Les champs de saisie (CRUD) doivent changer de couleur ou afficher un message en cas d'erreur (ex: bordure rouge si une plaque d'immatriculation est mal formatée).

## Comment tester les endpoints ?
- **Compiler**
```bash
mvn clean compile
```
- **Exécuter le test**
```bash
mvn exec:java -Dexec.mainClass="org.example.TestEndPoint"
```

## Si on veut du java pur simple :
``` bash
cd src/main/java
javac org/example/**/*.java
java org.example.TestBackend
```