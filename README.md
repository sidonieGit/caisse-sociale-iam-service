# 🛡️ Security Microservice (OAuth2 & Keycloak)

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green)
![Keycloak](https://img.shields.io/badge/Auth-Keycloak-blue)
![MongoDB](https://img.shields.io/badge/Database-MongoDB-forestgreen)
![Docker](https://img.shields.io/badge/DevOps-Docker-blue)

Ce projet est le module central de sécurité d'une architecture microservices pour une **Projet Sociale**. Il gère l'identité, l'authentification (OAuth2/OIDC) et la gestion des rôles via **Keycloak**, tout en synchronisant les profils utilisateurs étendus dans **MongoDB**.

##  Fonctionnalités Clés

*   **Authentification Sécurisée :** Implémentation du flux OAuth2 avec JWT (JSON Web Tokens).
*   **Gestion des Utilisateurs :**
    *   Inscription avec validation des données (Spring Validation).
    *   Synchronisation temps réel entre Keycloak (Auth) et MongoDB (Data métier).
    *   Mise à jour de profil et suppression de compte (GDPR compliance).
*   **Gestion des Rôles (RBAC) :**
    *   Attribution et retrait dynamique de rôles (ADMIN, CGC, SE, etc.).
    *   Sécurisation des endpoints par rôle (PreAuthorize).
*   **Sécurité Avancée :**
    *   Refresh Token Flow pour maintenir la session.
    *   Gestion du statut "Fiché" pour les règles métier bancaires.

## 🛠️ Stack Technique

*   **Langage :** Java 21
*   **Framework :** Spring Boot 3 (Security, Web, Data MongoDB, Validation, OAuth2 Resource Server)
*   **IAM :** Keycloak 26 (via Docker)
*   **Base de données :** MongoDB
*   **Outils :** MapStruct (Mapping DTO), Lombok, Docker Compose.
*   **Tests :** JUnit 5, Mockito (Tests Unitaires & Intégration).

## 🏗️ Architecture

Le service agit comme un pont entre l'utilisateur, la base de données métier et le serveur d'identité (IdP).

`Client (Postman/Angular)` <--> `Security Service (Spring Boot)` <--> `Keycloak (IdP)`
|
v
`MongoDB (Database)`

## ⚙️ Installation et Démarrage

### Pré-requis
*   Docker & Docker Compose
*   Java 21 SDK
*   Maven

### 1. Lancer l'infrastructure (Keycloak & Mongo)
À la racine du projet, lancez les conteneurs :
```bash
docker-compose up -d

2. Configuration de l'environnement

Créez un fichier .env à la racine (non versionné pour la sécurité) avec les variables suivantes :

MONGO_DB_USER=admin
MONGO_DB_PASSWORD=votre_password
KEYCLOAK_ADMIN_USER=admin
KEYCLOAK_ADMIN_PASSWORD=votre_password

3. Démarrer l'application
mvn spring-boot:run

L'API sera accessible sur http://localhost:8081.
🧪 Tests des Endpoints (Postman)
Une collection Postman complète est disponible pour tester le flux.

1. Inscription & Login
![alt login postman screenshot](docs/screenshots/login.PNG)

![register postman screenshot](docs/screenshots/register.PNG)


L'utilisateur s'inscrit et récupère un Token JWT via le login.

2. Gestion des Rôles (Admin)
![alt role postman screenshot](docs/screenshots/assign-role.PNG)

L'administrateur peut promouvoir un utilisateur ou le ficher.
![alt fichage postman screenshot](docs/screenshots/fichage.PNG)

🛡️ Sécurité & Bonnes Pratiques
Zero Trust : Aucun mot de passe stocké dans le code (utilisation de Variables d'Environnement).
Validation : DTOs (Records) avec validation stricte des entrées.

Testing : Couverture des services critiques avec Mockito.

Auteur : [Sidonie DJUISSI]
https://www.linkedin.com/in/sidonie-djuissi-fohouo/  