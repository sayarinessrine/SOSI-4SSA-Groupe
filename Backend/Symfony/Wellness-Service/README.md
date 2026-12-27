# Backend Symfony — Service bien-être

Symfony 6.4, Doctrine ORM et MariaDB/MySQL XAMPP. Le schéma suit les entités `USERWELLBEINGDATA` et `STRESSPREDICTION` du projet SOSI.

## Configuration locale

- XAMPP MySQL/MariaDB : `localhost:3306`
- Base : `sosi_bien_etre`
- Utilisateur par défaut : `root` sans mot de passe
- API : `http://localhost:8000/api/bien-etre`

La configuration se trouve dans `.env`. En local, l’identité de démonstration arrive par l’en-tête `X-User-Id`.

## Démarrer

Depuis ce dossier, avec MySQL démarré dans XAMPP :

```powershell
php bin/console doctrine:database:create --if-not-exists
php bin/console doctrine:migrations:migrate --no-interaction
symfony server:start --no-tls --port=8000
```

## Routes

| Méthode | Route | Description |
|---|---|---|
| POST | `/questionnaires` | Valide, enregistre et analyse le questionnaire |
| GET | `/questionnaires/mes` | Réponses personnelles |
| GET | `/predictions/mes` | Historique personnel |
| GET | `/predictions/mes/derniere` | Dernière analyse |
| GET | `/predictions/mes/evolution` | Scores dans le temps et tendance |
| GET | `/predictions/{id}` | Détail personnel ou admin |
| DELETE | `/predictions/{id}` | Supprime l’analyse et son questionnaire |
| GET | `/statistiques` | Statistiques, rôle admin de démonstration requis |

Les réponses JSON gardent les mêmes noms de propriétés que le frontend Angular et le service de départ.