# SOSI — interface de gestion médicale

Application Angular pour utiliser le microservice Spring Boot Medical Services.

## Démarrage local

1. Démarrer le backend Spring Boot. Par défaut, son API écoute sur `http://localhost:8085`.
2. Dans ce dossier, installer les dépendances puis démarrer Angular :

```bash
npm install
npm start
```

3. Ouvrir `http://localhost:4200`.

Le serveur Angular transmet les appels `/api` au backend via `proxy.conf.json`. L’interface propose la gestion des hôpitaux, la création et l’annulation des rendez-vous, ainsi que l’enregistrement et la consultation des analyses. La documentation Swagger est accessible depuis le lien en haut de page.

## API utilisées

- `GET/POST/PUT/DELETE /api/hopitaux`
- `GET/POST /api/rendez-vous` et `PATCH /api/rendez-vous/{id}/annulation`
- `GET/POST/DELETE /api/analyses`

Angular 21, TypeScript et Node.js 24.
