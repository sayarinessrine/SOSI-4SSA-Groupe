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
