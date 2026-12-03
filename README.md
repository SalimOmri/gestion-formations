# Gestion des formations

Application Web de gestion des formations, développée avec **Spring Boot** (Spring MVC, Spring Data JPA, Thymeleaf) puis sécurisée avec **Spring Security** : comptes en base de données, mots de passe hachés (BCrypt), rôles USER / ADMIN, et API REST protégée par **jeton JWT**.

Projet réalisé en travaux pratiques — ISET Sfax, classe DSIR 12.

![Accueil](docs/images/accueil.png)

## Fonctionnalités

- **Thèmes** de formation : ajouter, modifier, supprimer.
- **Sessions** de formation (description, dates, thème) : ajouter, modifier, supprimer.
- **Apprenants** : ajouter, modifier, supprimer.
- **Inscriptions** des apprenants aux sessions.
- **Recherche** des sessions par thème et par période (Du / Au).
- **Règles d'intégrité** : un thème utilisé, un apprenant inscrit ou une session avec inscrits ne peuvent pas être supprimés (message d'erreur).
- **Authentification et rôles** (Spring Security) et **API REST** sous `/api`.

## Technologies

| | |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot 3.3.5 (Spring MVC) |
| Données | Spring Data JPA / Hibernate, base H2 (en mémoire) |
| Vues | Thymeleaf + `thymeleaf-extras-springsecurity6` |
| Sécurité | Spring Security 6, BCrypt, JWT (`oauth2-resource-server`) |
| Divers | Lombok, Bean Validation, Maven |

## Architecture

Le projet est organisé en couches : **entities → repository → service → controllers**, avec les packages `security` et `config` pour la sécurité.

```
src/main/java/com/example/formations
├── FormationsApplication.java
├── entities      Personne, Formateur, Apprenant, ThemeFormation,
│                 SessionFormation, Inscription, AppUser, AppRole
├── repository    Theme, Apprenant, Session, Inscription, User, Role
├── service       ThemeService, ApprenantService, SessionService,
│                 InscriptionService, CustomUserDetailsService
├── controllers   contrôleurs MVC (pages) et contrôleurs REST (/api)
├── security      SecurityConfig, JwtConfig
└── config        DataInitializer
```

## Sécurité (Spring Security)

Deux chaînes de sécurité (`SecurityConfig`) :

| | Interface Web | API REST (`/api/**`) |
|---|---|---|
| Authentification | Formulaire `/login` | Jeton JWT (`Authorization: Bearer ...`) |
| État | Session HTTP (cookie `JSESSIONID`) | Sans session (stateless) |
| CSRF | Actif | Désactivé (pas de cookie) |

- Les comptes sont stockés en base (`AppUser`, `AppRole`) et chargés par `CustomUserDetailsService`.
- Les mots de passe sont hachés avec **BCrypt**.
- Les opérations d'écriture sont réservées à **ADMIN** (règles d'URL + `@PreAuthorize("hasRole('ADMIN')")`). Les pages masquent les boutons avec `sec:authorize`.
- Un utilisateur non connecté reçoit **401** (ou est redirigé vers `/login`) ; un utilisateur connecté sans le bon rôle reçoit **403**.

### Comptes de démonstration (créés au démarrage par `DataInitializer`)

| Utilisateur | Mot de passe | Rôles | Droits |
|---|---|---|---|
| `alice` | `alice123` | USER | consulter, rechercher |
| `admin` | `admin123` | USER, ADMIN | tout gérer, `/api/admin/**`, console H2 |

> Ces comptes et la clé JWT par défaut sont réservés au **développement**. En production, utiliser une autre clé (variable d'environnement `APP_JWT_SECRET`) et d'autres mots de passe.

![Connexion](docs/images/connexion.png)

## Installation et lancement

**Prérequis** : JDK 17+, Maven, et le plugin Lombok dans l'IDE.

```bash
git clone https://github.com/SalimOmri/gestion-formations.git
cd gestion-formations
mvn spring-boot:run
```

Puis ouvrir http://localhost:8080 et se connecter avec un compte de démonstration.

### Base de données

- H2 en mémoire : `jdbc:h2:mem:formations` (utilisateur `sa`, mot de passe vide). Les données sont perdues à l'arrêt.
- Console H2 : http://localhost:8080/h2-console (réservée à ADMIN).
- Pour MySQL : voir les lignes en commentaire dans `src/main/resources/application.properties` et ajouter le connecteur MySQL au `pom.xml`.

## API REST

### Obtenir et utiliser le jeton JWT

1. `POST /api/auth/login` avec `{"username":"admin","password":"admin123"}` : la réponse contient `token` (valable 60 minutes).
2. Envoyer l'en-tête `Authorization: Bearer <token>` avec chaque requête.

![Login Postman](docs/images/postman-login.png)

| Requête | Sans jeton | alice (USER) | admin (ADMIN) |
|---|---|---|---|
| `POST /api/auth/login` | 200 | 200 | 200 |
| `GET /api/public/themes` | 200 | 200 | 200 |
| `GET /api/moi` | 401 | 200 | 200 |
| `GET /api/themes`, `/apprenants`, `/sessions` | 401 | 200 | 200 |
| `GET /api/sessions/recherche?themeId=&du=&au=` | 401 | 200 | 200 |
| `POST /api/themes`, `/apprenants`, `/sessions`, `/inscriptions` | 401 | 403 | 201 |
| `PUT /api/themes/{id}`, `/apprenants/{id}`, `/sessions/{id}` | 401 | 403 | 200 |
| `DELETE /api/themes/{id}`, `/apprenants/{id}`, `/sessions/{id}`, `/inscriptions/{id}` | 401 | 403 | 204 (409 si l'élément est utilisé) |
| `GET /api/admin/stats` | 401 | 403 | 200 |

![403 avec le jeton d'alice](docs/images/postman-403.png)

### Tester avec Postman

Importer `Formations_API.postman_collection.json` : lancer d'abord **Login admin** (le jeton est enregistré dans la variable `token`), puis les requêtes suivantes. Chaque requête vérifie le code attendu (200, 201, 204, 401, 403, 404, 409).

### Page de démonstration du jeton

http://localhost:8080/api-demo.html : la page appelle `/api/auth/login`, enregistre le jeton dans le **localStorage** (clé `jwt`) et appelle l'API avec `Authorization: Bearer`. Dans DevTools : *Application → Local Storage*.

### Tester avec curl (Windows CMD : guillemets doubles et `\"` dans le JSON)

```
curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
curl -i http://localhost:8080/api/themes -H "Authorization: Bearer COLLER_LE_JETON"
```

## Captures d'écran

| Thèmes | Sessions |
|---|---|
| ![Thèmes](docs/images/themes.png) | ![Sessions](docs/images/sessions.png) |

| Apprenants | Inscriptions |
|---|---|
| ![Apprenants](docs/images/apprenants.png) | ![Inscriptions](docs/images/inscriptions.png) |

## Auteur

**Salim Omri** — DSIR, ISET Sfax.
