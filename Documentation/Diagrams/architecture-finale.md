# Architecture finale SOSI

```mermaid
flowchart LR
  U[Navigateur] --> F[Frontend Angular + nginx :4200]
  F -->|/auth| KC[Keycloak :8180<br/>realm sosi]
  F -->|/gateway| GW[API Gateway :8087<br/>validation JWT + roles]
  GW -.-> EU[Eureka :8761]
  GW -->|lb://cycle-service| CY[Cycle Service :8091<br/>MySQL]
  GW -->|lb://medical-services-service| ME[Medical :8085<br/>PostgreSQL]
  GW -->|lb://treatments-medications-service| TR[Traitements :8086<br/>H2]
  GW -->|lb://aide-don-service| AD[Aide/Don :8084<br/>PostgreSQL]
  GW -->|lb://community-service| CO[Communaute :8089<br/>MongoDB]
  GW -->|lb://wellness-service| WE[Bien-etre Symfony :8000<br/>MySQL]
  CFG[Config Server :8888] -.-> CY
  CFG -.->|regles de moderation| CO
  CY -->|OpenFeign| AD
  CO -->|OpenFeign, repli si panne| WE
  CY -->|RabbitMQ symptomeQueue| RB[(RabbitMQ)]
  RB --> ME
  GW -->|JWT valide| KC
```

Tous les services s'enregistrent dans Eureka (le service Symfony par l'API REST d'Eureka).
La Gateway ajoute les en-tetes `X-User-Id` et `X-User-Role` apres validation du JWT.
