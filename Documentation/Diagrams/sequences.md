# Diagrammes de sequence

## 1. Connexion et appel protege

```mermaid
sequenceDiagram
  actor U as Utilisatrice
  participant F as Frontend
  participant K as Keycloak
  participant G as Gateway
  participant E as Eureka
  participant C as Cycle Service
  U->>F: login + mot de passe
  F->>K: POST /token (password grant)
  K-->>F: access_token (JWT)
  F->>G: GET /api/cycles + Bearer
  G->>K: verification signature JWT
  G->>E: resolution lb://cycle-service
  G->>C: GET /api/cycles (X-User-Id, X-User-Role)
  C-->>G: 200 JSON
  G-->>F: 200 JSON
```

## 2. Refus 401 / 403

```mermaid
sequenceDiagram
  participant F as Client
  participant G as Gateway
  F->>G: GET /api/cycles (sans token)
  G-->>F: 401 Unauthorized
  F->>G: POST /api/hopitaux (token role user)
  G-->>F: 403 Forbidden
```

## 3. Enregistrement d'un symptome (Feign + RabbitMQ)

```mermaid
sequenceDiagram
  participant G as Gateway
  participant C as Cycle Service
  participant R as RabbitMQ
  participant M as Medical
  G->>C: POST /api/symptomes
  C->>C: verifie que le cycle existe, enregistre
  C->>R: message symptomeQueue
  R->>M: consommation (listener)
  C-->>G: 201 Created
```

## 4. Centres d'aide (OpenFeign + panne)

```mermaid
sequenceDiagram
  participant G as Gateway
  participant C as Cycle Service
  participant A as Aide/Don
  G->>C: GET /api/symptomes/centres
  C->>A: Feign (par nom, via Eureka)
  alt Aide/Don arrete
    A--xC: indisponible
    C-->>G: 503 Service indisponible
  else disponible
    A-->>C: liste
    C-->>G: 200
  end
```

## 5. Groupes conseilles : Communaute vers Bien-etre (OpenFeign + panne)

```mermaid
sequenceDiagram
  actor U as Utilisatrice
  participant G as Gateway
  participant C as Community Service
  participant E as Eureka
  participant W as Bien-etre
  U->>G: GET /api/groups/recommandes + Bearer
  G->>C: route lb://community-service
  C->>C: verifie le jeton JWT
  C->>E: adresse de wellness-service ?
  C->>W: GET /api/bien-etre/predictions/mes/derniere (X-User-Id)
  alt Analyse disponible
    W-->>C: 200 DISTRESS
    C-->>U: 200 groupes du theme STRESS_ANXIETE
  else Aucune analyse
    W-->>C: 404
    C-->>U: 200 groupes populaires + invitation au questionnaire
  else Bien-etre arrete
    W--xC: indisponible
    C->>C: BienEtreClientFallback
    C-->>U: 200 groupes populaires (repli)
  end
```

## 6. Signalement et moderation

```mermaid
sequenceDiagram
  actor M as Membre
  actor A as Administrateur
  participant G as Gateway
  participant C as Community Service
  participant S as Config Server
  participant D as MongoDB
  S-->>C: seuil de signalements (au demarrage ou apres /actuator/refresh)
  M->>G: POST /api/reports (role user)
  G->>C: POST /api/reports
  C->>D: enregistre le signalement
  alt Seuil atteint
    C->>D: publication MASQUEE
  end
  C-->>M: 201 Created
  M->>G: GET /api/reports (role user)
  G-->>M: 403 Forbidden
  A->>G: PATCH /api/reports/{id} (role admin)
  G->>C: PATCH /api/reports/{id}
  C->>D: publication VISIBLE ou MASQUEE
  C-->>A: 200 decision enregistree
```
