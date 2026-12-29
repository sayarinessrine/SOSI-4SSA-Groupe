# SOSI - Front Aide & Don

Front Angular du service `aide-don-service`, avec la même base que le front Cycle.

## Voir les pages sur son PC (mode démo)

1. Lancer le service Aide & Don depuis IntelliJ (port 8084).
2. Dans ce dossier : `npm install` (la première fois), puis `npm run demo`.
3. Ouvrir http://localhost:4203

Sans Keycloak, sans Gateway et sans RabbitMQ : les notifications restent vides.

## Avec toute l'équipe

`npm start` : le front passe par la Gateway (8087) et se connecte avec Keycloak (8180).
Avec Docker, `nginx.conf` fait la même redirection.

## Où est quoi

| Dossier | Contenu |
|---|---|
| `src/app/api.service.ts` | tous les appels au service |
| `src/app/auth.service.ts` | connexion Keycloak et rôles |
| `src/app/auth.interceptor.ts` | ajoute le token à chaque appel |
| `src/app/sos/` | SOS, contacts, alertes à traiter (admin) |
| `src/app/demandes/` | demandes de don et profil donneur |
| `src/app/centres/` | centres et recherche par distance |
| `src/app/notifications/` | notifications |
