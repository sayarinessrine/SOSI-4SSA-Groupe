# Diagramme d'architecture — E4
```mermaid
flowchart LR
    FE[Frontend] -->|port 8080| GW[API Gateway - commun]
    GW -->|lb://community-service| CO[Community Service :8085]
    CO --- DB[(MongoDB communauty :27018)]
    CO -. enregistrement .-> EU[Eureka :8761 - commun]
    CO -->|Feign synchrone| US[User Service]
    KC[(Keycloak :8180)] -. JWT .-> GW
    CS[(Config Server)] -. config .-> CO
```
Stack imposée respectée : Front-end, API Gateway, Eureka, Config Server, Keycloak, microservices.
