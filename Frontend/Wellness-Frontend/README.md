# Frontend Angular — SOSI Bien-être

Application Angular 21 reprenant le tableau de bord, le questionnaire de 18 indicateurs, l’historique et les détails d’analyse du projet bien-être.

## Lancer

Le backend Symfony doit tourner sur `http://localhost:8000`. Depuis ce dossier :

```powershell
npm install
npm start
```

Ouvrir `http://localhost:4200`. Le proxy de développement transmet les appels `/api` à Symfony. En mode local, les requêtes envoient `X-User-Id: utilisateur-test`.