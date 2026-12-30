# SOSI — Front-end unique (Angular)

Un seul front pour tous les microservices : thème commun, barre de navigation avec un onglet par service.
Il s'authentifie avec **Keycloak** et appelle les API **uniquement par l'API Gateway**.

| Onglet | Service (Eureka) | Routes de la Gateway utilisées |
|---|---|---|
| Cycle menstruel | CYCLE-SERVICE | `/api/cycles`, `/api/symptomes`, `/api/symptomes/centres` (CRUD complet, rôle admin pour écrire) |
| Bien-être | WELLNESS-SERVICE (Symfony) | `/api/bien-etre/**` |
| Médical | MEDICAL-SERVICES-SERVICE | `/api/hopitaux`, `/api/rendez-vous`, `/api/analyses` |
| Traitements | TREATMENTS-MEDICATIONS-SERVICE | `/api/traitements`, `/api/medicaments`, `/api/rappels` |
| Aide & Don | AIDE-DON-SERVICE | `/api/aide-don/**` |
| Communauté | COMMUNITY-SERVICE | `/api/groups/**`, `/api/posts/**`, `/api/reports/**` (CRUD complet, page dans `src/app/communaute`) |

## Comment le front communique avec les microservices
- Le navigateur ne parle qu'à son serveur (nginx) : `/auth` → Keycloak, `/gateway` → API Gateway (voir `nginx.conf`, et `proxy.conf.json` en développement).
- Les adresses sont dans `src/environments/environment.ts`.
- Après la connexion, `auth.interceptor.ts` ajoute `Authorization: Bearer <token>` à chaque appel. Un 401 renvoie à la connexion.
- La liste des onglets et des routes est dans `src/app/services.ts` : ajouter un service = ajouter un bloc dans ce fichier.

## Lancer
- Docker : `docker compose up -d` (service `frontend`, http://localhost:4200)
- Développement : `npm install` puis `npm start` (Gateway sur localhost:8087 et Keycloak sur localhost:8180)

Comptes de test : voir le README à la racine du dépôt.
