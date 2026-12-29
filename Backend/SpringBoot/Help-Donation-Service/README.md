# SOSI — Microservice Aide & Don (`aide-don-service`)

Ce microservice accompagne les personnes en situation de handicap ou de détresse avec un SOS géolocalisé et des contacts d'urgence. Il facilite aussi le don de sang et d'organes : donneurs, centres et demandes.

| | |
|---|---|
| Port | `8084` |
| Base | PostgreSQL `sosi_aide_don` (base dédiée) |
| Nom Eureka | `aide-don-service` |
| Route gateway | `/api/aide-don/**` |
| Swagger via la Gateway | http://localhost:8087/api/aide-don/swagger-ui/index.html |
| Swagger direct | http://localhost:8084/api/aide-don/swagger-ui.html |

## Stack
Spring Boot 3.3 · Java 17 · Spring Data JPA + PostgreSQL · Spring Security OAuth2 Resource Server (Keycloak / JWT) · Eureka Client · Config Client · OpenFeign + Resilience4j · RabbitMQ · Swagger (springdoc) · Docker

## Architecture du code
```
com.sosi.aidedon
├── entity/        6 entités JPA + énumérations (GroupeSanguin, StatutUrgence…)
├── repository/    Spring Data JPA (requêtes JPQL + Specifications)
├── dto/           Requêtes validées (@Valid) et réponses (records Java)
├── service/       Logique métier
├── controller/    API REST
├── client/        OpenFeign → service Médical (+ fallback SAMU 190, propagation du JWT)
├── messaging/     Producteur et consommateur RabbitMQ (files urgenceQueue / demandeDonQueue)
├── security/      Keycloak : rôles du token → ROLE_xxx, erreurs 401 / 403, utilisateur courant
├── exception/     Gestion globale des erreurs (ProblemDetail RFC 7807)
├── config/        Swagger, données de démonstration
└── util/          Distance GPS (Haversine)
```

## Lancer

**A. Seul, avec Docker** (PostgreSQL + RabbitMQ inclus, sécurité désactivée) :
```bash
docker compose up --build
```

**B. Depuis IntelliJ** : lancer `AideDonServiceApplication`. Sans réglage, le profil `mysql` est utilisé (MySQL de XAMPP, port 3308, sans Keycloak, RabbitMQ ni Eureka).
```bash
mvn spring-boot:run
# sans aucune base installée (H2 en mémoire) :
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

**C. Avec toute l'équipe** : profil `prod` (PostgreSQL, Keycloak, RabbitMQ, Eureka), avec les variables ci-dessous.

**Tests** (règles métier, sécurité 401 / 403, documentation) : `mvn test`

## Variables d'environnement (Docker)

| Variable | Rôle |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | base PostgreSQL |
| `EUREKA_URL`, `CONFIG_SERVER_URL` | annuaire et configuration |
| `JWK_SET_URI` | clés publiques Keycloak, pour vérifier les tokens |
| `RABBITMQ_HOST`, `RABBITMQ_PORT` | RabbitMQ |
| `SECURITY_ENABLED`, `MESSAGING_ENABLED` | `false` seulement pour un test local |

## Communication avec les autres services

- **Synchrone (OpenFeign)** : un SOS demande au service Médical (`medical-services-service`, trouvé via Eureka) les hôpitaux avec urgences. S'il est arrêté, le SOS est quand même enregistré et le repli donne le SAMU (190).
- **Asynchrone (RabbitMQ)** : SOS et demandes de don envoient un message après l'enregistrement. `NotificationListener` le lit et crée les notifications.
- Le service Cycle menstruel appelle nos centres (`GET /api/aide-don/centres`).

## Endpoints principaux

| Méthode | URL | Rôle |
|---|---|---|
| GET/POST/PUT/DELETE | `/api/aide-don/contacts` | gérer mes contacts d'urgence (5 au maximum) |
| POST | `/api/aide-don/urgences` | **déclencher un SOS** → RabbitMQ |
| GET | `/api/aide-don/urgences/hopitaux` | hôpitaux avec urgences (service Médical) |
| GET | `/api/aide-don/urgences/mes` | historique de mes alertes |
| GET | `/api/aide-don/urgences/actives` | alertes à traiter (admin) |
| PATCH | `/api/aide-don/urgences/{id}/statut` | annuler (utilisateur) ou prendre en charge / clôturer (admin) |
| POST/GET/PUT/DELETE | `/api/aide-don/donneurs/moi` | m'inscrire comme donneur, voir mon éligibilité |
| POST | `/api/aide-don/donneurs/moi/don` | déclarer un don (délai de 56 jours) |
| GET | `/api/aide-don/donneurs/compatibles?groupe=&region=` | donneurs compatibles |
| GET | `/api/aide-don/centres?region=` | centres (public) |
| GET | `/api/aide-don/centres/proches?lat=&lon=&rayonKm=` | **centres les plus proches** (géolocalisation) |
| POST/PUT/DELETE | `/api/aide-don/centres` | gérer les centres (admin) |
| POST | `/api/aide-don/demandes` | **demande de don** → alerte les donneurs compatibles via RabbitMQ |
| GET | `/api/aide-don/demandes?type=&statut=&region=` | recherche, les plus urgentes d'abord |
| PUT/PATCH/DELETE | `/api/aide-don/demandes/{id}` | modifier, changer le statut, supprimer (auteur ou admin) |
| GET/PATCH/DELETE | `/api/aide-don/notifications` | mes notifications |
| GET | `/api/aide-don/statistiques` | tableau de bord (admin) |

Des exemples prêts à lancer se trouvent dans `requests.http`.

## Écarts par rapport à la validation 1

| Avant | Maintenant | Pourquoi |
|---|---|---|
| Kafka | RabbitMQ | même outil que les autres services de l'équipe |
| Appel au service User | Appel au service Médical | les utilisateurs sont gérés par Keycloak ; un SOS a besoin des hôpitaux avec urgences |
| Messages envoyés seulement | Messages envoyés puis lus | les messages créent de vraies notifications |

## Autres livrables

- Front : `Frontend/Aide-Don-Frontend` (port 4203)
- Postman : `Documentation/Aide-Don.postman_collection.json`
- Diagrammes de séquence : `Documentation/Diagrams/aide-don-sequences.md`
