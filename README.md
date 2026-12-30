# SOSI - Application de sante et de bien-etre (4SSA7, ESPRIT)

Architecture microservices : Spring Boot, Symfony, Eureka, Config Server, API Gateway, Keycloak, RabbitMQ, Docker Compose.

## Lancer le projet

Prerequis : Docker Desktop.

```
cd Backend
docker compose up -d --build
```

La premiere fois, Docker compile la Gateway, le service Communaute et le front : compter plusieurs minutes.
Attendre ensuite 2 a 3 minutes (demarrage ordonne par healthchecks), puis `docker compose ps`.
Arret : `docker compose down`.

## Adresses et ports

| Element | URL |
|---|---|
| Frontend (tous les services) | http://localhost:4200 |
| API Gateway | http://localhost:8087 |
| Swagger UI via Gateway (Cycle et Communaute) | http://localhost:8087/swagger-ui.html |
| Eureka | http://localhost:8761 |
| Keycloak (admin / admin) | http://localhost:8180 |
| Config Server | http://localhost:8888 |
| RabbitMQ (guest / guest) | http://localhost:15673 |

Services : Cycle 8091, Medical 8085, Traitements 8086, Aide/Don 8084, Communaute 8089, Bien-etre (Symfony) 8088 (8000 dans le reseau Docker).
Le frontend appelle les APIs uniquement par la Gateway.

## Comptes de test (realm `sosi`)

| Utilisateur | Mot de passe | Role |
|---|---|---|
| sara | sara123 | user (lecture, rendez-vous, bien-etre, communaute) |
| ahmed | ahmed123 | user (deuxieme membre, pour montrer les regles des groupes) |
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

Gateway : JWT valide par Keycloak. Sans token : 401. GET sur `/api/**` : roles user et admin. Ecritures : admin, sauf `/api/rendez-vous/**`, `/api/bien-etre/**`, `/api/groups/**`, `/api/posts/**` et `POST /api/reports` (user et admin). La liste et le traitement des signalements (`/api/reports`) sont reserves au role admin.

Le service Communaute verifie aussi le jeton lui-meme : un appel direct sur son port sans jeton repond 401.

## Communication entre services

OpenFeign, par nom via Eureka :

- Cycle vers Aide/Don (erreur 503 geree) ;
- Communaute vers Bien-etre : groupes conseilles selon la derniere analyse de stress. Si Bien-etre est arrete, repli sur les groupes populaires.

RabbitMQ : `symptomeQueue` (Cycle vers Medical).

## Configuration centralisee

Le Config Server lit les fichiers de `Backend/SpringBoot/Config-Server/src/main/resources/config` directement dans le depot.
Exemple avec le service Communaute : modifier `community.moderation.seuil-signalements`, puis `POST http://localhost:8089/actuator/refresh` (jeton admin). La nouvelle regle s'applique sans redemarrage.

## Changements par rapport a la validation 1

- Service Bien-etre refait en Symfony 6.4, enregistre dans Eureka par l'API REST.
- Front unique remplacant les fronts separes.
- Swagger des services Cycle et Communaute accessible via la Gateway.
- Service Communaute : appel a `user-service` supprime (comptes geres par Keycloak), CRUD complet, moderation, page dediee dans le front. Detail dans `Backend/community-service/README.md`.
- Healthchecks et `depends_on: service_healthy` dans le compose.
- Realm Keycloak exporte sans les utilisateurs (voir comptes ci-dessus).
