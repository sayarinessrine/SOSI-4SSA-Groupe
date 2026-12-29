# Mental Health — Projet AWD — Validation 1

Projet académique — ESPRIT — Applications Web Distribuées — 2026/2027
Mini-projet : Validation 1 — Présentation du projet et modélisation microservices

## Sujet
Application de santé mentale et de bien-être : aide à l'écoute, groupes de soutien,
suivi, et mise en relation. Ce dépôt contient la conception validée avant développement.

## Structure imposée par la grille
```
MentalHealth/
├── Backend/
│   └── community-service/      <- Mon microservice (Sa Har)
├── Frontend/
│   └── index.html
├── Documentation/
│   ├── Presentation/
│   └── Diagrams/
└── README.md
```

## Mon microservice — Community Service
Communauté et groupes de soutien : groupes, membres, publications, commentaires,
réactions, signalements. Base MongoDB `communauty`, port 8085, nom Eureka `community-service`.

## Équipe
Voir Documentation/Presentation — chaque membre présente son microservice (10 min équipe + 10 min questions).

## Lancement (Validation 1 : projet créé, il démarre)
```bash
cd Backend/community-service
./mvnw spring-boot:run
# ou lancer CommunityServiceApplication depuis l'IDE
```
MongoDB : `mongodb://localhost:27018/communauty`
Eureka commun : `http://localhost:8761/eureka/`
Gateway commune : `http://localhost:8080`
