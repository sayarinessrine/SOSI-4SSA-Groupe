# SOSI Bien-être — Frontend Angular

Interface web Angular 21 qui consomme l’API Spring Boot `wellness-service`.

## Fonctionnalités

- Tableau de bord, dernière analyse et tendance du stress.
- Questionnaire de bien-être à 18 indicateurs notés de 1 à 5.
- Historique et détail des analyses.
- Messages de connexion si l’API est indisponible.

## Démarrage local

1. Démarrer MySQL dans XAMPP.
2. Lancer `Wellness-Service` avec la configuration IntelliJ **Wellness Service (XAMPP MySQL)**.
3. Dans `Frontend/`, lancer :

```powershell
npm install
npm start
```

4. Ouvrir `http://localhost:4200`.

Le serveur Angular utilise `proxy.conf.json` pour transmettre `/api` à `http://localhost:8086`. Le client envoie `X-User-Id: utilisateur-test`, accepté avec le profil local `mysql` du backend.

## Construction

```powershell
npm run build
```

En production, configurez un proxy web pour envoyer les routes `/api` vers le backend et remplacez l’identifiant de démonstration par l’identité authentifiée de l’utilisateur.