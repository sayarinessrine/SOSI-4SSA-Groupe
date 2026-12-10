# Liaison — Plateforme de soutien en santé mentale

## 1. Présentation du projet

Liaison est une plateforme web de soutien en santé mentale.
Elle permet à des personnes qui traversent des difficultés similaires
de se retrouver dans des groupes de soutien, d'échanger,
de se soutenir et de signaler les contenus inappropriés.

Le projet est réalisé dans le cadre du module AWD — Validation 1 :
conception et modélisation d'une architecture microservices.

Problème réel : l'isolement, la difficulté à parler de sa santé mentale
et le manque d'espaces bienveillants et modérés en ligne.

## 2. Membres de l'équipe

| Membre | Microservice | Responsabilité |
|---|---|---|
| Sa Har | Community Service | Groupes, publications, commentaires, réactions, signalements |
| [Prénom 2] | User Service | Utilisateurs, profils |
| [Prénom 3] | [Service 3] | [À compléter] |
| [Prénom 4] | [Service 4] | [À compléter] |

## 3. Fonctionnalités principales

- Créer un groupe de soutien
- Rejoindre un groupe
- Voir les membres d'un groupe
- Publier dans un groupe
- Commenter une publication
- Réagir à une publication : soutien, merci, courage
- Signaler une publication inappropriée

## 4. Architecture technique

Architecture microservices :

- **Frontend** : interface utilisateur, 1 seule entrée
- **API Gateway** : point d'entrée unique, route vers les services
- **Eureka** : annuaire des services, enregistrement dynamique
- **Config Server** : configuration centralisée
- **Keycloak** : authentification JWT via Gateway
- **Microservices** : un service par capacité métier
- **Base par service** : chaque service a sa propre base, pas de base partagée
- **Docker** : conteneurisation

### Mon microservice : Community Service

- **Responsabilité** : groupes de soutien uniquement
- **Entités** : Groupe, MembreGroupe, Publication, Commentaire, Reaction, Signalement
- **Base de données** : 【entity-MongoDB¦canonical_name=MongoDB】
    - Justification : données souples, publications / commentaires / réactions
      à schéma variable, pas de jointures, 1 base par service.
- **Port** : 8085
- **Communication** : synchrone OpenFeign vers User Service
  pour vérifier que le créateur / auteur existe.
  Fallback si User est indisponible : on journalise et on continue
  en mode dégradé.

### API REST — Community Service

| Méthode | URI | Description | Code |
|---|---|---|---|
| GET | /api/groups | Lister les groupes | 200 |
| POST | /api/groups | Créer un groupe | 201 |
| GET | /api/groups/{id} | Voir un groupe | 200 / 404 |
| POST | /api/groups/{id}/join | Rejoindre un groupe | 201 |
| GET | /api/groups/{id}/members | Membres d'un groupe | 200 |
| GET | /api/groups/{id}/posts | Publications d'un groupe | 200 |
| POST | /api/posts | Créer une publication | 201 |
| GET | /api/posts/{id} | Voir une publication | 200 / 404 |
| POST | /api/posts/{id}/comments | Ajouter un commentaire | 201 |
| GET | /api/posts/{id}/comments | Lister les commentaires | 200 |
| POST | /api/posts/{id}/reactions | Ajouter une réaction | 201 |
| GET | /api/posts/{id}/reactions | Lister les réactions | 200 |
| POST | /api/reports | Signaler une publication | 201 |
| GET | /api/reports | Lister les signalements | 200 |

Codes : 200 OK, 201 Created, 400 Bad Request, 404 Not Found, 500 Internal Server Error.

## 5. Structure du dépôt
