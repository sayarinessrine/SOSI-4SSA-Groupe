# Community Service : communauté et groupes de soutien

Microservice de l'application SOSI. Il permet de créer ou de rejoindre des groupes de soutien,
de publier, de commenter, de réagir et de signaler un contenu.

| | |
|---|---|
| Nom dans Eureka | `COMMUNITY-SERVICE` |
| Port | 8089 |
| Base de données | MongoDB, base `communaute`, utilisée par ce service uniquement |
| Technologies | Java 21, Spring Boot 3.5.6, Spring Cloud 2025.0.0 |

## Lancer le service

Avec tout le projet, depuis le dossier `Backend` :

```
docker compose up -d --build
```

Seul, pour développer (il faut un MongoDB local) :

```
docker run -d --name mongo-dev -p 27017:27017 mongo:7
mvn spring-boot:run
```

Tests unitaires (sans Docker ni base) : `mvn test`

## Organisation du code

| Dossier | Rôle |
|---|---|
| `controller` | Reçoit la requête HTTP, valide le DTO (`@Valid`) et choisit le code de retour |
| `service` | Règles métier |
| `repository` | Accès à MongoDB (Spring Data) |
| `model` | Documents MongoDB et énumérations |
| `dto` | Objets échangés avec le client. Les documents MongoDB ne sortent jamais directement |
| `client` | Appel OpenFeign vers le service Bien-être, avec sa réponse de repli |
| `security` | Vérification du jeton JWT et identité de l'utilisateur connecté |
| `config` | Règles du Config Server, OpenAPI, relais du jeton, données de démonstration |
| `exception` | Exceptions métier et conversion en Problem Details |

## Données

| Collection | Champs |
|---|---|
| `groupes` | id, nom (unique), description, theme, statut, createurId, dateCreation |
| `membres_groupe` | id, groupeId, utilisateurId, role, dateAdhesion |
| `publications` | id, groupeId, auteurId, titre, contenu, statut, datePublication, dateModification |
| `commentaires` | id, publicationId, auteurId, contenu, dateCommentaire |
| `reactions` | id, publicationId, utilisateurId, type |
| `signalements` | id, publicationId, signaleurId, motif, statut, dateSignalement |

Des index uniques empêchent les doublons : une adhésion par groupe, une réaction et un signalement par publication,
pour chaque utilisateur.

Pourquoi MongoDB : les contenus sont des textes dont la forme peut évoluer (image, sondage) sans migration de tables,
et on les lit par identifiant de groupe ou de publication, sans jointure complexe.
Les commentaires et les réactions ont leur propre collection, car ils peuvent être nombreux et arriver en même temps.

## API (toujours par la Gateway : `http://localhost:8087`)

| Méthode | Route | Description | Codes |
|---|---|---|---|
| GET | `/api/groups?theme=` | Lister les groupes | 200 |
| GET | `/api/groups/{id}` | Voir un groupe | 200, 404 |
| POST | `/api/groups` | Créer un groupe | 201, 400, 409 |
| PUT | `/api/groups/{id}` | Modifier un groupe | 200, 400, 403, 404, 409 |
| PATCH | `/api/groups/{id}/statut` | Archiver ou réactiver | 200, 400, 403, 404 |
| DELETE | `/api/groups/{id}` | Supprimer le groupe et son contenu | 204, 403, 404 |
| POST | `/api/groups/{id}/join` | Rejoindre | 201, 404, 409 |
| GET | `/api/groups/{id}/members` | Membres | 200, 403, 404 |
| DELETE | `/api/groups/{id}/members/{utilisateurId}` | Quitter ou exclure | 204, 403, 404, 409 |
| GET | `/api/groups/{id}/posts` | Publications du groupe | 200, 403, 404 |
| GET | `/api/groups/recommandes` | Groupes conseillés (OpenFeign) | 200 |
| GET | `/api/groups/regles` | Règles fournies par le Config Server | 200 |
| POST | `/api/posts` | Publier | 201, 400, 403, 404, 409, 422 |
| GET, PUT, DELETE | `/api/posts/{id}` | Voir, modifier, supprimer | 200 ou 204, 400, 403, 404, 409, 422 |
| GET, POST | `/api/posts/{id}/comments` | Lire, commenter | 200 ou 201, 400, 403, 404, 409, 422 |
| DELETE | `/api/posts/{id}/comments/{commentaireId}` | Supprimer un commentaire | 204, 403, 404 |
| GET, PUT, DELETE | `/api/posts/{id}/reactions` | Lire, réagir, retirer sa réaction | 200 ou 204, 400, 403, 404, 409 |
| POST | `/api/reports` | Signaler une publication | 201, 400, 403, 404, 409 |
| GET | `/api/reports?statut=` | Lister les signalements (admin) | 200, 403 |
| PATCH | `/api/reports/{id}` | Accepter ou rejeter (admin) | 200, 400, 403, 404, 409 |

Sans jeton valide, toutes ces routes répondent 401.

Documentation Swagger : http://localhost:8087/swagger-ui.html, puis choisir **Community Service** en haut à droite.

## Règles métier

- Le créateur d'un groupe en devient membre, avec le rôle `ADMIN` du groupe. Il ne peut pas le quitter.
- Seuls les membres voient les publications et la liste des membres, et peuvent participer.
- Seul l'auteur modifie sa publication. L'auteur ou un administrateur du groupe peut la supprimer.
- Un groupe archivé est en lecture seule.
- Une publication ou un commentaire avec un mot interdit est refusé (422).
- Quand le nombre de signalements atteint le seuil, la publication est masquée. Un administrateur décide ensuite.

## Sécurité

Le jeton JWT de Keycloak est vérifié deux fois : par la Gateway, puis par ce service.
Un appel direct sur le port 8089 sans jeton est donc refusé (401).
L'auteur d'une action est toujours lu dans le jeton (`preferred_username`), jamais dans la requête.

Deux niveaux de rôles, à ne pas confondre :

- rôles Keycloak `user` et `admin`, valables sur toute la plateforme ;
- rôles `MEMBRE` et `ADMIN` à l'intérieur d'un groupe, enregistrés dans MongoDB.

## Communication avec les autres services

`GET /api/groups/recommandes` appelle le service Bien-être (`wellness-service`) avec OpenFeign, par son nom Eureka,
pour lire la dernière analyse de stress de l'utilisateur et lui conseiller des groupes adaptés.
Si le service Bien-être est arrêté, la réponse de repli propose les groupes les plus populaires.

Le choix du synchrone est volontaire : on a besoin de l'analyse tout de suite pour construire la réponse.

## Configuration centralisée

Le fichier `Backend/SpringBoot/Config-Server/src/main/resources/config/community-service.properties` contient
le message d'accueil, le seuil de signalements et les mots interdits. Pour changer une règle sans redémarrer :

1. modifier et enregistrer ce fichier ;
2. envoyer `POST http://localhost:8089/actuator/refresh` avec le jeton d'un administrateur ;
3. vérifier avec `GET http://localhost:8087/api/groups/regles`.

`ReglesCommunaute` porte l'annotation `@RefreshScope` : c'est elle qui permet de recharger les valeurs `@Value`.

## Écarts par rapport à la validation 1

| Prévu | Réalisé | Raison |
|---|---|---|
| OpenFeign vers `user-service`, pour vérifier que l'auteur existe | OpenFeign vers le service Bien-être, pour conseiller des groupes | Les comptes sont dans Keycloak : il n'y a pas de service utilisateur, et le jeton prouve déjà l'identité |
| Identité envoyée dans la requête | Identité lue dans le jeton | Personne ne peut agir au nom d'un autre |
| Lecture et création seulement | CRUD complet, archivage, départ et exclusion | Gérer tout le cycle de vie d'un groupe |
| Signalements enregistrés, sans suite | Masquage automatique et décision d'un administrateur | Protéger les membres |
| Port 8085 | Port 8089 | 8085 est utilisé par le service Médical |
