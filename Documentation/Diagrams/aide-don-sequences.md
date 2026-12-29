# Aide & Don : diagrammes de séquence

## 1. Déclencher un SOS

```mermaid
sequenceDiagram
    actor U as Utilisateur
    participant K as Keycloak
    participant G as API Gateway
    participant A as aide-don-service
    participant E as Eureka
    participant M as medical-services-service
    participant R as RabbitMQ
    U->>K: login + mot de passe
    K-->>U: token JWT
    U->>G: POST /api/aide-don/urgences (Bearer token)
    G->>G: vérifie le token et le rôle
    G->>A: lb://aide-don-service (adresse donnée par Eureka)
    A->>A: vérifie le token, enregistre le SOS
    A->>E: où est medical-services-service ?
    E-->>A: adresse
    alt service Médical disponible
        A->>M: GET /api/hopitaux (OpenFeign)
        M-->>A: hôpitaux avec urgences
    else service Médical arrêté
        A->>A: repli : SAMU 190
    end
    A->>R: message dans urgenceQueue
    A-->>U: 201 + hôpitaux
    R-->>A: NotificationListener lit le message
    A->>A: enregistre la notification
```

## 2. Demande de don

```mermaid
sequenceDiagram
    actor U as Demandeur
    actor D as Donneur compatible
    participant G as API Gateway
    participant A as aide-don-service
    participant R as RabbitMQ
    U->>G: POST /api/aide-don/demandes (Bearer token)
    G->>A: requête
    A->>A: valide, enregistre, cherche les donneurs compatibles
    A->>R: message dans demandeDonQueue
    A-->>U: 201 (sans attendre les notifications)
    R-->>A: NotificationListener lit le message
    A->>A: une notification par donneur
    D->>G: GET /api/aide-don/notifications
    G->>A: requête
    A-->>D: "Vous pouvez aider : demande de don à Tunis"
```
