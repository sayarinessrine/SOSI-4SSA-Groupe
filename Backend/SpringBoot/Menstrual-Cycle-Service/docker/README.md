# SOSI - Lancer toute l'application avec Docker

Ce dossier contient le `docker-compose.yml` qui lance les **14 conteneurs** du projet SOSI
(5 microservices, Eureka, Config Server, API Gateway, Keycloak, RabbitMQ et les bases de donnees).
Les images de nos services sont sur Docker Hub (espace `nessrinesa`), donc aucun build n'est necessaire.

## Demarrer

Prerequis : Docker Desktop lance.

```
cd Backend/SpringBoot/Menstrual-Cycle-Service/docker
docker compose up -d
docker compose ps
```

Attendre 2 a 3 minutes que les services Java demarrent. Le realm Keycloak `sosi` est importe automatiquement
depuis `keycloak/sosi-realm.json`.

Arreter : `docker compose down` (les donnees des bases sont gardees dans les volumes).

## Les conteneurs

| Conteneur | Role | Port (hote) | Base de donnees |
|---|---|---|---|
| eureka | annuaire des services | 8761 | - |
| config-server | configuration centralisee (fichiers dans `Backend/SpringBoot/Config-Server`) | 8888 | - |
| api-gateway | point d'entree unique, verifie le token | 8087 | - |
| keycloak | utilisateurs, roles, tokens | 8180 | interne |
| cycle-service | cycles, prediction, symptomes | 8091 | MySQL `cycle_db` |
| medical-services | rendez-vous, hopitaux, analyses | 8085 | MySQL `medical_services_db` |
| treatments-service | traitements, medicaments, rappels | 8086 | PostgreSQL `treatments_db` |
| aide-don-service | centres d'aide et dons | 8084 | PostgreSQL `sosi_aide_don` |
| community-service | groupes de la communaute | 8089 | MongoDB `communauty` |
| rabbitmq | messages asynchrones | 5673 (interface 15673) | - |
| mysqldb, postgres, postgres-aide, mongodb | bases de donnees | MySQL 3307 | volumes |

Chaque microservice a sa propre base de donnees. Le conteneur MySQL est partage, mais chaque service y utilise
une base differente (`createDatabaseIfNotExist=true`).

## Verifier

- Eureka : http://localhost:8761 (les services doivent etre `UP`)
- Console Keycloak : http://localhost:8180 (admin / admin)
- RabbitMQ : http://localhost:15673 (guest / guest)

## Securite (Keycloak, realm `sosi`)

| Utilisateur | Mot de passe | Role |
|---|---|---|
| sara | sara123 | user |
| admin1 | admin123 | admin |

Token : `POST http://localhost:8180/realms/sosi/protocol/openid-connect/token`
avec Body `x-www-form-urlencoded` : `grant_type=password`, `client_id=api-gateway`, `username`, `password`.
Le token est valable 5 minutes. Tous les appels passent par la Gateway (`http://localhost:8087`) avec
l'en-tete `Authorization: Bearer <token>`.

Resultats attendus :

| Test | Resultat |
|---|---|
| `GET /api/cycles` sans token | 401 |
| `GET /api/cycles` avec `sara` | 200 |
| `POST /api/cycles` avec `sara` | 403 |
| `POST /api/cycles` avec `admin1` | 201 |

Exemple de corps pour `POST /api/cycles` :

```json
{ "utilisatriceId": 1, "dateDebutM": "2026-12-01", "datefinM": "2026-12-05" }
```

## Config Server

Le Config Server (port 8888, profil `native`) distribue la configuration des services depuis ses fichiers
`src/main/resources/config/<nom-du-service>.properties` (un fichier par service : `cycle-service`, `gateway`,
`aide-don-service`, `community-service`, `medical-services-service`, `treatments-medications-service`).

Chaque service le contacte au demarrage. Le service Cycle utilise
`spring.config.import=optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}` dans son
`application.properties`. Dans le compose, les autres services recoivent la meme adresse par la variable
d'environnement `SPRING_CONFIG_IMPORT`. Tous ont la dependance `spring-cloud-starter-config`.

- Voir la configuration servie : http://localhost:8888/cycle-service/default
- Preuve cote service : `docker logs cycle-service` contient `Located environment: name=cycle-service`
- Preuve cote service Cycle : http://localhost:8091/actuator/info (affiche `config-source: config-server`)

## Communication entre services

- Synchrone (OpenFeign) : `GET /api/symptomes/centres` fait appeler le service Aide/Don par le service Cycle.
- Asynchrone (RabbitMQ) : `POST /api/symptomes` avec une intensite de 9 envoie un message dans `symptomeQueue`.
  Le service Medical le recoit et ecrit `ALERTE symptome intense ...` (voir `docker logs medical`).

Corps de test : `{"cycleId":1,"type":"Douleur","intensite":9,"dateObservation":"2026-12-10"}`

## Routes de la Gateway

| Route | Service |
|---|---|
| `/api/cycles/**`, `/api/symptomes/**` | CYCLE-SERVICE |
| `/api/rendez-vous/**`, `/api/hopitaux/**`, `/api/analyses/**` | MEDICAL-SERVICES |
| `/api/aide-don/**` | AIDE-DON-SERVICE |
| `/api/groups/**` | COMMUNITY-SERVICE |
| `/api/traitements/**`, `/api/medicaments/**`, `/api/rappels/**` | TREATMENTS-SERVICE |

## Images Docker Hub

`nessrinesa/sosi-eureka`, `sosi-config-server`, `sosi-api-gateway`, `sosi-cycle-service`, `sosi-medical`, `sosi-treatments`,
`sosi-aide-don`, `sosi-community` (tag `1.0`). Chaque image est construite avec le Dockerfile du service
(build en deux etapes : Maven puis un JRE leger).

## Deploiement cloud

La meme pile a ete deployee sur une machine AWS EC2 (Ubuntu, `docker compose up -d`) a partir des images
Docker Hub, puis testee avec Postman (401, 200, 201 et alerte RabbitMQ).
