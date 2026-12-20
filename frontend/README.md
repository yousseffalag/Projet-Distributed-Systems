# E-Bank Angular

Portail Angular des clients et conseillers. L’application utilise le client Keycloak public `ebank-angular` avec OpenID Connect et PKCE S256. Les API sont appelées via la Gateway.

## Fonctions

- Client : dépôt de crédit avec confirmation explicite, suivi des demandes, notifications et code de liaison Telegram.
- Conseiller : compteurs par statut, délai moyen de décision, filtre de période, décisions avec motif et consultation de l’audit.
- Rôles `CLIENT` et `ADVISOR` appliqués dans l’interface; les API vérifient aussi ces droits côté serveur.

## Lancement local

Depuis ce dossier :

```powershell
npm install
npm start
```

Ouvrir `http://localhost:4200`. Keycloak doit être disponible sur `http://localhost:8080` et la Gateway sur `http://localhost:9999`. Les URL sont configurées dans `src/app/core/app-config.ts`.

Pour lancer l’application avec les autres services, revenir à la racine du dépôt et utiliser :

```powershell
docker compose up --build -d
```

## Vérification

```powershell
npm run build
npm test -- --watch=false
```
