# SOSI - Application de sante et de bien-etre (4SSA7, ESPRIT)

Architecture microservices : Spring Boot, Symfony, Eureka, Config Server, API Gateway, Keycloak, RabbitMQ, Docker Compose.

## Lancer le projet

Prerequis : Docker Desktop.

```
cd Backend
docker compose up -d
```

Attendre 2 a 3 minutes (demarrage ordonne par healthchecks), puis `docker compose ps`.
Arret : `docker compose down`.

## Adresses et ports

| Element | URL |
|---|---|
| Frontend (tous les services) | http://localhost:4200 |
| API Gateway | http://localhost:8087 |
| Swagger UI via Gateway | http://localhost:8087/swagger-ui.html |
| Eureka | http://localhost:8761 |
| Keycloak (admin / admin) | http://localhost:8180 |
| Config Server | http://localhost:8888 |
| RabbitMQ (guest / guest) | http://localhost:15673 |

Services : Cycle 8091, Medical 8085, Traitements 8086, Aide/Don 8084, Communaute 8089, Bien-etre (Symfony) 8088 (8000 dans le reseau Docker).
Le frontend appelle les APIs uniquement par la Gateway.

## Comptes de test (realm `sosi`)

| Utilisateur | Mot de passe | Role |
|---|---|---|
| sara | sara123 | user (lecture, rendez-vous, bien-etre) |
| admin1 | admin123 | admin (ecriture complete) |

Token : `POST http://localhost:8180/realms/sosi/protocol/openid-connect/token` (grant_type=password, client_id=api-gateway).

## Contenu du depot

- `Backend/` : microservices, Eureka, Gateway, Config Server, `docker-compose.yml`
- `Frontend/Sosi-Frontend` : front unique (navbar vers tous les services)
- `Documentation/Diagrams` : architecture finale et diagrammes de sequence
- `Documentation/SOSI.postman_collection.json` : collection Postman
- `Documentation/sosi-realm.json` : export du realm Keycloak
- `Documentation/Presentation` : support de presentation

## Securite

Gateway : JWT valide par Keycloak. Sans token : 401. GET sur `/api/**` : roles user et admin. Ecritures : admin, sauf `/api/rendez-vous/**` et `/api/bien-etre/**` (user et admin).

## Communication entre services

OpenFeign : Cycle vers Aide/Don (par nom via Eureka, erreur 503 geree). RabbitMQ : `symptomeQueue` (Cycle vers Medical).

## Changements par rapport a la validation 1

- Service Bien-etre refait en Symfony 6.4, enregistre dans Eureka par l'API REST.
- Front unique remplacant les fronts separes.
- Swagger du Cycle Service accessible via la Gateway.
- Healthchecks et `depends_on: service_healthy` dans le compose.
- Realm Keycloak exporte sans les utilisateurs (voir comptes ci-dessus).
