# TABLEAU DE TRAVAIL INDIVIDUEL — Pour avoir 8/8 — Sa Har — Community Service

| Code | Critère | Barème | Ce que je dis / je montre pour avoir le max | Preuve dans le dépôt |
|---|---|---|---|---|
| I1 | Conception de son microservice | 3 pts | Responsabilités : groupes de soutien uniquement. Entités : Groupe, MembreGroupe, Publication, Commentaire, Reaction, Signalement — 6 entités, que des IDs vers les autres services. Base MongoDB justifiée : données souples, publications / commentaires / réactions sans schéma fixe, pas de jointures. API REST complète : GET/POST /api/groups, POST /api/groups/{id}/join, GET /api/groups/{id}/members, GET /api/groups/{id}/posts, POST/GET /api/posts, POST/GET /api/posts/{id}/comments, POST/GET /api/posts/{id}/reactions, POST/GET /api/reports. Codes : 200, 201, 400, 404. | Backend/community-service/src/main/java/.../model/, controller/, service/, README.md §4-5 |
| I2 | Interactions de son microservice | 2 pts | Appelant : Community → User via OpenFeign GET /api/users/{id} pour vérifier que le créateur / auteur existe. Donnée échangée : id utilisateur. Mode : synchrone OpenFeign, timeouts 2s connexion / 5s lecture, nom Eureka configurable clients.user.name=user-service. Appelé par : Frontend via Gateway (jamais en direct), et autres services peuvent appeler GET /api/groups/{id}. Cas de panne : si User tombe → Fallback UserClientFallback, on journalise et on continue en mode dégradé, la requête aboutit quand même. Si MongoDB tombe → 500 via GlobalExceptionHandler. | client/UserClient.java, client/UserClientFallback.java, service/GroupeService.java |
| I3 | Projet créé et contribution Git | 1 pt | Projet créé dans Backend/community-service/, il démarre (./mvnw spring-boot:run, port 8085, Started CommunityServiceApplication). Commits personnels réguliers, pas 1 seul commit. À montrer : git log --author="Sa Har", arborescence Backend/, historique. | Backend/community-service/pom.xml, CommunityServiceApplication.java, git log |
| I4 | Réponses aux questions | 2 pts | Maîtrise : Gateway = point d'entrée unique, il route lb://community-service. Eureka = annuaire, le service s'enregistre, Gateway demande où il est. Config Server = config centralisée. Keycloak = JWT via Gateway, pas dans mon service. Synchrone = Feign, j'attends la réponse. Asynchrone = RabbitMQ, je n'envoie pas, je ne reçois pas, je ne bloque pas — choix justifié pour V1. Base par service = chaque service a sa propre base, pas de base partagée, pas de jointure inter-services, que des IDs. | Documentation/Diagrams/architecture.md, README.md §2-6 |

## Checklist avant la soutenance — 8/8
- [ ] I1 : Je peux citer mes 6 entités + leurs champs + pourquoi MongoDB, sans lire
- [ ] I1 : Je peux citer toutes mes routes + codes 200/201/404 sans lire
- [ ] I2 : Je peux expliquer Feign + Fallback + timeouts + cas User indisponible
- [ ] I2 : Je peux expliquer qui m'appelle et qui j'appelle, avec les données échangées
- [ ] I3 : Mon projet démarre, git log montre MES commits
- [ ] I4 : Je sais définir Gateway, Eureka, Config Server, Keycloak, synchrone vs asynchrone en 1 phrase chacun
- [ ] E5 : Dépôt public, structure Backend/ Frontend/ Documentation/Presentation, Documentation/Diagrams, README.md

## Questions probables I4 — réponses en 1 phrase
- Pourquoi MongoDB et pas MySQL ? → Données de communauté souples, sans jointures, publications/commentaires/réactions à schéma variable, 1 base par service.
- Pourquoi Feign et pas RabbitMQ ? → J'ai besoin de la réponse tout de suite : l'utilisateur existe ou pas, avant de créer. RabbitMQ serait asynchrone, je ne pourrais pas bloquer la création.
- Que se passe-t-il si User tombe ? → Fallback : je journalise, je continue en mode dégradé, la requête aboutit, je ne fais pas planter Community à cause de User.
- Pourquoi Gateway ? → 1 seule entrée, le Front ne connaît que 8080, Gateway route vers le bon service via Eureka.
- Pourquoi Eureka ? → Annuaire dynamique : Community s'enregistre, Gateway le retrouve même si son port / IP change.
- Pourquoi 1 base par service ? → Propriété des données claire, pas de couplage, chaque service évolue seul.
