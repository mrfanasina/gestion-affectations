# Gestion des affectations des employés

Application 2 tiers :
- **Backend** : API REST Spring Boot 3 / Java 17 / Spring Data JPA / MySQL
- **Client** : Application desktop Java Swing (JDK standard uniquement, aucune dépendance externe)

## I. Modèle de données

| Classe | Attributs | Type retenu |
|---|---|---|
| **EMPLOYE** | `codeemp` (PK), `nom`, `prenom`, `poste` | `codeemp` VARCHAR(10), les autres VARCHAR(50) |
| **LIEU** | `codelieu` (PK), `designation`, `province` | `codelieu` VARCHAR(10), `designation` VARCHAR(100), `province` VARCHAR(50) |
| **AFFECTER** | `codeemp` (FK), `codelieu` (FK), `date` | clé primaire **composite** `(codeemp, codelieu, date)` — DATE |

> **Choix de conception** : `AFFECTER` est une association porteuse de données (la date), donc modélisée comme une table à clé primaire composite (`@EmbeddedId`) plutôt qu'une relation ManyToMany simple. Cela permet à un même employé d'être affecté plusieurs fois au même lieu à des dates différentes, tout en empêchant les doublons exacts (même employé + même lieu + même date).

Les codes sont en `String` (ex. `E001`, `L001`) plutôt qu'en entier auto-incrémenté, car un "code" métier est généralement une référence lisible, pas un simple identifiant technique — modifiable facilement si votre énoncé attend un entier auto-généré (voir section Adaptations).

## II. Architecture du backend (Spring Boot)

```
backend/src/main/java/com/gestion/affectation/
├── GestionAffectationApplication.java   (point d'entrée)
├── entity/        Employe, Lieu, Affecter, AffecterId (JPA @Entity)
├── repository/     EmployeRepository, LieuRepository, AffecterRepository (Spring Data JPA)
├── service/        EmployeService, LieuService, AffecterService (logique métier + transactions)
├── controller/      EmployeController, LieuController, AffecterController (API REST)
├── dto/            AffecterDTO (échange simplifié côté association)
└── exception/       ResourceNotFoundException, GlobalExceptionHandler
```

### Endpoints REST

**Employés** (`/api/employes`)
| Méthode | URL | Description |
|---|---|---|
| GET | `/api/employes` | Liste tous les employés |
| GET | `/api/employes?q=terme` | **Recherche par code OU nom/prénom** (contient, insensible à la casse) |
| GET | `/api/employes/{codeemp}` | Détail d'un employé |
| POST | `/api/employes` | Créer un employé |
| PUT | `/api/employes/{codeemp}` | Modifier un employé |
| DELETE | `/api/employes/{codeemp}` | Supprimer un employé |

**Lieux** (`/api/lieux`) : mêmes verbes CRUD (GET liste, GET/{code}, POST, PUT/{code}, DELETE/{code})

**Affectations** (`/api/affectations`)
| Méthode | URL | Description |
|---|---|---|
| GET | `/api/affectations` | Liste toutes les affectations |
| GET | `/api/affectations?codeemp=E001` | Affectations d'un employé |
| GET | `/api/affectations?codelieu=L001` | Affectations sur un lieu |
| GET | `/api/affectations/{codeemp}/{codelieu}/{date}` | Détail (date au format `AAAA-MM-JJ`) |
| POST | `/api/affectations` | Créer une affectation (`{codeemp, codelieu, date}`) |
| DELETE | `/api/affectations/{codeemp}/{codelieu}/{date}` | Supprimer une affectation |

## III. Client desktop Java (Swing)

Fenêtre à onglets (`Employés` / `Lieux` / `Affectations`), chaque onglet propose un formulaire + un tableau + les boutons CRUD. L'onglet Employés contient en plus un champ de **recherche par code ou par nom**.

Le client communique avec l'API via `java.net.http.HttpClient` (inclus dans le JDK depuis Java 11) et un petit parseur JSON "maison" (`JsonUtil`) — **aucune librairie externe requise**, donc compilable même sans accès Internet/Maven Central.

```
client-desktop/src/main/java/com/gestion/client/
├── MainApp.java                (point d'entrée)
├── api/ApiClient.java          (appels HTTP GET/POST/PUT/DELETE)
├── api/JsonUtil.java           (mini parseur/writer JSON)
├── model/                      (POJO Employe, Lieu, Affectation — optionnels, non utilisés directement par l'UI qui manipule des Map)
└── ui/
    ├── MainFrame.java          (fenêtre principale à onglets)
    ├── EmployePanel.java       (CRUD + recherche)
    ├── LieuPanel.java          (CRUD)
    └── AffectationPanel.java   (CRUD avec listes déroulantes employé/lieu)
```

## IV. Installation et lancement

### Pré-requis
- JDK 17+
- Maven 3.8+
- MySQL 8 (serveur démarré, ex. via XAMPP/WAMP/service local)

### 1) Base de données
Rien à faire manuellement : `spring.jpa.hibernate.ddl-auto=update` crée la base et les tables au premier démarrage. Adaptez si besoin les identifiants dans `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gestion_affectations?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

(Le fichier `database/schema.sql` est fourni à titre documentaire/optionnel, avec quelques données d'exemple, si vous préférez créer le schéma vous-même.)

### 2) Démarrer le backend

```bash
cd backend
mvn spring-boot:run
```

L'API est alors disponible sur `http://localhost:8080/api`. Test rapide :
```bash
curl http://localhost:8080/api/employes
```

### 3) Compiler et lancer le client desktop

**Sans Maven (JDK seul)** :
```bash
cd client-desktop
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.gestion.client.MainApp
```

**Avec un IDE (IntelliJ / Eclipse / NetBeans)** : ouvrir le dossier `client-desktop` comme projet Java, définir `com.gestion.client.MainApp` comme classe principale, puis exécuter.

> Le backend doit être démarré **avant** le client (l'URL par défaut est `http://localhost:8080/api`, modifiable dans `ApiClient` si besoin).

## V. Adaptations possibles selon votre énoncé exact

- **Codes en entier auto-généré** : remplacer `String codeemp`/`codelieu` par `Long` avec `@GeneratedValue(strategy = GenerationType.IDENTITY)` dans `Employe`/`Lieu`, et adapter `AffecterId` en conséquence.
- **Client en JavaFX** au lieu de Swing : la couche `api/` (HttpClient + JsonUtil) est réutilisable telle quelle, seule la couche `ui/` change.
- **Authentification** : non demandée dans l'énoncé, donc non implémentée ; à ajouter avec Spring Security si nécessaire.
