# Dashboard Produits (`exercice_2`)

Application JavaFX et MySQL permettant d'importer par lots des fichiers JSON de produits depuis le dossier `input/`, de valider leurs champs (`Nom`, `Prix`, `Description`), d'enregistrer les produits valides dans MySQL, de déplacer les fichiers traités vers `output/` et d'isoler les fichiers invalides dans `error/` tout en journalisant les erreurs dans `errors.log`.

## Comment exécuter le projet

### Prérequis
- Java et Maven
- Docker (pour la base de données MySQL)

### 1. Démarrer la base de données MySQL
```bash
docker compose up -d
```
Cette commande lance MySQL 8.0 sur `localhost:3306` (base `base`, identifiants `root` / `root`) et initialise la table `Produits` via `init.sql`.

### 2. Lancer l'application
```bash
mvn javafx:run
```
Déposez des fichiers `.json` dans le dossier `input/` (voir `tests/exercice_2/` pour des exemples), puis cliquez sur **Traiter input** ou **Actualiser** dans le tableau de bord.

### 3. Exécuter les tests
```bash
mvn test
```
*(Nécessite que le conteneur MySQL soit démarré.)*

---

> Projet académique réalisé dans le cadre d'une évaluation pour le **Module de POO avec Java**
