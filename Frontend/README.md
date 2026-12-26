# Frontend SOSI Bien-être

Interface web développée avec Symfony 6.4 et Twig. Elle consomme le microservice Spring Boot `wellness-service` via HTTP côté serveur PHP.

## Fonctionnalités

- Tableau de bord avec dernière analyse, score et tendance.
- Questionnaire de bien-être à 18 indicateurs notés de 1 à 5.
- Historique et détail des analyses.
- Messages d’erreur si le backend est arrêté ou inaccessible.

## Démarrer en local

1. Démarrer MySQL dans XAMPP.
2. Lancer `Wellness-Service` dans IntelliJ avec la configuration **Wellness Service (XAMPP MySQL)**.
3. Dans `Frontend/`, lancer :

```powershell
symfony server:start
```

4. Ouvrir l’URL indiquée par Symfony CLI (habituellement `https://127.0.0.1:8000`).

Le frontend utilise les variables suivantes dans `.env` :

```dotenv
WELLNESS_API_URL=http://localhost:8086
WELLNESS_API_USER_ID=utilisateur-test
```

En environnement local, le profil MySQL désactive Keycloak et le backend accepte `X-User-Id`. Pour tester un autre utilisateur, changer `WELLNESS_API_USER_ID` dans `.env.local`.

## API utilisée

Le frontend appelle les routes `/api/bien-etre` du microservice : analyses personnelles, évolution, questionnaire et détail d’analyse. Il n’accède pas directement à MySQL.