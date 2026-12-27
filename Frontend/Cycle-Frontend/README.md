# SOSI - Front Angular du service Cycle menstruel

Petit front Angular (lecture seule : requetes **GET**) qui montre comment un front communique avec les microservices.

## Comment le front communique avec les microservices

1. Le front ne connait qu'**un seul serveur** : le sien. Les liens sont dans **`src/environments/environment.ts`** :
   - `gatewayUrl: '/gateway'` -> API Gateway (point d'entree de tous les microservices)
   - `keycloakUrl: '/auth'` -> Keycloak (connexion)
2. Ce serveur redirige (proxy) vers la bonne cible :
   - en developpement : **`proxy.conf.json`** (`/gateway` -> `localhost:8087`, `/auth` -> `localhost:8180`)
   - dans Docker : **`nginx.conf`** (`/gateway` -> `api-gateway:8087`, `/auth` -> `keycloak:8180`)
3. **Connexion** : `AuthService` envoie l'utilisateur et le mot de passe a Keycloak (`/auth/realms/sosi/protocol/openid-connect/token`) et recoit un **token JWT**.
4. **Appels** : `ApiService` fait `GET /gateway/api/...`. L'intercepteur (`auth.interceptor.ts`) ajoute `Authorization: Bearer <token>`.
5. La **Gateway** verifie le token, trouve le microservice grace a **Eureka** et lui transmet la requete.
6. Les routes appelees sont listees dans **`src/app/endpoints.ts`** :

| Carte | Route (GET) | Microservice |
|---|---|---|
| Mes cycles | `/api/cycles` | CYCLE-SERVICE |
| Centres d'aide | `/api/symptomes/centres` | CYCLE-SERVICE puis AIDE-DON-SERVICE (OpenFeign) |
| Traitements | `/api/traitements` | TREATMENTS-MEDICATIONS-SERVICE |
| Medicaments | `/api/medicaments` | TREATMENTS-MEDICATIONS-SERVICE |
| Groupes de soutien | `/api/groups` | COMMUNITY-SERVICE |

Pourquoi un proxy ? Le navigateur appelle toujours la meme adresse : pas de probleme de CORS.

## Lancer avec Docker (recommande)

Dans le dossier du `docker-compose.yml` :

```
docker compose up -d
```

Ouvrir http://localhost:4200 puis se connecter (utilisateurs du realm `sosi`, voir le README du compose).

## Lancer en developpement

Prerequis : Node 22, et les microservices lances avec Docker (Gateway sur 8087, Keycloak sur 8180).

```
npm install
npm start
```

Ouvrir http://localhost:4200 (le proxy est actif grace a `proxy.conf.json`).
