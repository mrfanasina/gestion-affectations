# Projet 6 - Gestion des Affectations des Employes

Application de gestion des affectations des employees construite avec Spring Boot (backend) et Java/JavaFX (client desktop).

## Architecture du projet

```
gestion-affectations/
  backend/                  -- API REST Spring Boot + MySQL
  client-javafx/            -- Client desktop JavaFX (principal)
  client-desktop/           -- Client desktop Swing (alternatif)
  database/
    schema.sql              -- Script de creation de la base MySQL
  run.sh                    -- Lance backend + client JavaFX
  runSwingClient.sh         -- Lance backend + client Swing
```

## Classes d'objet

| Classe     | Attributs                                  | CLE PRIMAIRE          |
|------------|--------------------------------------------|-----------------------|
| EMPLOYE    | codeemp, nom, prenom, poste                | codeemp               |
| LIEU       | codelieu, designation, province            | codelieu              |
| AFFECTER   | codeemp, codelieu, date_affectation        | (codeemp, codelieu, date_affectation) |

## Technologies

- **Backend** : Java 17, Spring Boot 3.3.4, Spring Data JPA, Hibernate, MySQL
- **Client JavaFX** : Java 17, JavaFX 21, Ikonli (icones Material Design)
- **Client Swing** : Java 17, Swing (sans dependance externe)
- **Base de donnees** : MySQL 8.x

## Prerequis

- Java 17 ou superieur
- Maven 3.8+
- MySQL 8.x avec un utilisateur `gestion_app` (mot de passe `password123`)

## Installation de la base de donnees

```sql
-- Creer l'utilisateur MySQL
CREATE USER IF NOT EXISTS 'gestion_app'@'localhost' IDENTIFIED BY 'password123';
GRANT ALL PRIVILEGES ON gestion_affectations.* TO 'gestion_app'@'localhost';
FLUSH PRIVILEGES;
```

La base `gestion_affectations` est creee automatiquement au demarrage du backend (`spring.jpa.hibernate.ddl-auto=update`).

## Demarrage

### Option 1 : Script automatique (recommande)

```bash
# Lance le backend puis le client JavaFX
./run.sh

# Ou lance le backend puis le client Swing
./runSwingClient.sh
```

### Option 2 : Manuel

**Backend :**
```bash
cd backend
mvn spring-boot:run
```

**Client JavaFX :**
```bash
cd client-javafx
mvn javafx:run
```

**Client Swing :**
```bash
cd client-desktop
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.gestion.client.MainApp
```

## API REST

Base URL : `http://localhost:8080/api`

### Employes

| Methode | Endpoint                    | Description                       |
|---------|-----------------------------|-----------------------------------|
| GET     | /api/employes               | Liste tous les employes           |
| GET     | /api/employes?q=terme       | Recherche par code ou nom         |
| GET     | /api/employes/{codeemp}     | Obtenir un employe par code       |
| POST    | /api/employes               | Creer un employe                  |
| PUT     | /api/employes/{codeemp}     | Modifier un employe               |
| DELETE  | /api/employes/{codeemp}     | Supprimer un employe              |

### Lieux

| Methode | Endpoint                    | Description                       |
|---------|-----------------------------|-----------------------------------|
| GET     | /api/lieux                  | Liste tous les lieux              |
| GET     | /api/lieux/{codelieu}       | Obtenir un lieu par code          |
| POST    | /api/lieux                  | Creer un lieu                     |
| PUT     | /api/lieux/{codelieu}       | Modifier un lieu                  |
| DELETE  | /api/lieux/{codelieu}       | Supprimer un lieu                 |

### Affectations

| Methode | Endpoint                                    | Description                            |
|---------|---------------------------------------------|----------------------------------------|
| GET     | /api/affectations                           | Toutes les affectations                |
| GET     | /api/affectations?codeemp=E001              | Affectations d'un employe              |
| GET     | /api/affectations?codelieu=L001             | Affectations d'un lieu                 |
| GET     | /api/affectations/{emp}/{lieu}/{date}       | Affectation precise                    |
| POST    | /api/affectations                           | Creer une affectation                  |
| PUT     | /api/affectations/{emp}/{lieu}/{date}       | Modifier une affectation               |
| DELETE  | /api/affectations/{emp}/{lieu}/{date}       | Supprimer une affectation              |

## Fonctionnalites client

### Cote client (JavaFX)

- Application desktop moderne avec sidebar de navigation
- CRUD complet sur les 3 tables (Employe, Lieu, Affectation)
- Recherche des employes par code ou par nom
- Validation des champs obligatoires avec feedback visuel (bordure rouge)
- Mode sombre / mode clair
- Appels API asynchrones (pas de blocage de l'interface)

### Cote client (Swing)

- Application desktop avec onglets
- CRUD complet sur les 3 tables
- Recherche en temps reel
- Export CSV
- Validation avec retours visuels

## Structure du backend

```
backend/src/main/java/com/gestion/affectation/
  entity/
    Employe.java          -- Entite JPA Employe
    Lieu.java             -- Entite JPA Lieu
    Affecter.java         -- Entite JPA Affecter (cle composite)
    AffecterId.java       -- Cle primaire composite embeddable
  repository/
    EmployeRepository.java
    LieuRepository.java
    AffecterRepository.java
  service/
    EmployeService.java
    LieuService.java
    AffecterService.java
  controller/
    EmployeController.java
    LieuController.java
    AffecterController.java
  dto/
    AffecterDTO.java      -- DTO pour les transferts d'affectation
  exception/
    ResourceNotFoundException.java
    GlobalExceptionHandler.java
  GestionAffectationApplication.java
```

## Auteurs

Projet realise dans le cadre du cours de developpement.
