# E-Bank — Parcours sécurisé de demande de crédit

**Travail complémentaire en groupe · Microservices · Pr. Mohamed YOUSSFI**

Un client dépose une demande de crédit depuis Angular ou une conversation privée Telegram. Le même microservice vérifie les données, rattache le dossier à l’identité du client et lui attribue une référence. Un conseiller accepte ou refuse la demande avec un motif. Le client retrouve ensuite la décision et sa notification dans Angular.

**Extension retenue — Journal d’audit.** Un consommateur Kafka indépendant conserve les dépôts et les décisions. Le conseiller peut consulter leur historique par référence.

[Architecture](#architecture) · [Diagramme de classes](#uml) · [Installation](#installation) · [Réalisation](#demonstration) · [Sécurité et API](#api) · [Kafka et rejeu](#kafka) · [Tests](#tests) · [33 vues commentées](docs/captures/README.md)

<a id="architecture"></a>
## 1. Architecture globale

Angular transmet les demandes à la passerelle API après authentification avec Keycloak. Le bot Telegram passe par MCP après confirmation du client. Les deux parcours convergent vers `credit-service`, qui publie les événements de dépôt et de décision sur Kafka.

![Architecture E-Bank avec Angular, Telegram, Keycloak, la passerelle, les services MCP, les bases H2 et Kafka](docs/diagrammes/Architecture-E-Bank.svg)

[Architecture modifiable](docs/diagrammes/Architecture-E-Bank.drawio) · [Diagramme UML modifiable](docs/diagrammes/Classes-E-Bank.drawio) · [Fichier Draw.io à deux onglets](docs/diagrammes/E-Bank.drawio)

<a id="uml"></a>
## 2. Diagramme de classes UML

![Entités, services, contrôleurs et événements du parcours de crédit](docs/diagrammes/Classes-E-Bank.svg)

La référence relie les informations d’un même dossier. La clé d’idempotence protège le dépôt contre une nouvelle tentative du même client. L’identifiant de l’événement permet à chaque consommateur d’ignorer les doublons.

### Services et responsabilités

| Composant | Port hôte | Responsabilité |
|---|---:|---|
| [Frontend Angular](frontend/) | [4200](http://localhost:4200/) | Dépôt, suivi, notifications et espace conseiller |
| [Keycloak](infra/keycloak/ebank-realm.json) | [8080](http://localhost:8080/admin/) | Connexion OpenID Connect, rôles et émission des JWT |
| [Gateway](gateway-service/) | [9999](http://localhost:9999/) | Routage des requêtes Angular vers les services découverts par Eureka |
| [Discovery Service](discovery-service/) | [8761](http://localhost:8761/) | Registre Eureka |
| [Customer Service](customer-service/) | 8056 | Clients et outils MCP |
| [E-Bank Service](ebank-service/) | 8057 | Comptes et consultation des clients via OpenFeign |
| [E-Bank Bot](ebank-bot/) | [8058](http://localhost:8058/swagger-ui/index.html) | Chat HTTP, bot Telegram et client MCP |
| [Credit Service](credit-service/) | 8059 | Validation commune, liaison, dépôt, décision et tableau de bord |
| [Notification Service](notification-service/) | 8060 | Notifications persistantes des décisions |
| [Audit Service](audit-service/) | 8061 | Historique indépendant consultable par référence |
| [Apache Kafka](compose.yaml) | 9092 | Transport des événements de crédit |

Les modules [bank-security](bank-security/) et [credit-events](credit-events/) regroupent respectivement les composants de sécurité partagés et les contrats d’événements. Les services crédit, notifications et audit possèdent chacun leur base H2 sur fichier et leur propre volume Docker.

### Découverte des services avec Eureka

La passerelle consulte le registre Eureka pour localiser les services de crédit, de notification et d’audit. Lors de la démonstration, les **sept applications enregistrées** affichaient chacune une instance au statut `UP`.

![Tableau de bord Eureka montrant les sept applications E-Bank au statut UP](docs/captures/01-eureka.png)

[Ouvrir Eureka en local](http://localhost:8761/) · [Agrandir la capture](docs/captures/01-eureka.png)

<a id="installation"></a>
## 3. Installation avec Docker Compose

### Prérequis

- Docker avec Compose v2 et un accès Internet pour télécharger les images et les dépendances.
- Un navigateur et deux sessions distinctes pour utiliser simultanément les comptes client et conseiller.
- Pour le parcours Telegram, un bot créé avec [BotFather](https://t.me/BotFather). La clé [Groq](https://console.groq.com/keys) sert aux questions libres.

Les commandes ci-dessous s’exécutent dans **PowerShell à la racine du dépôt**. Le lancement complet sous Docker ne nécessite ni JDK ni Node.js sur la machine hôte.

### Préparer la configuration

```powershell
docker compose version
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Ouvrir le fichier local `.env`. Conserver les clés déjà configurées. **Si le jeton Telegram n’est pas encore disponible, définir `TELEGRAM_BOT_ENABLED=false`** pour démarrer les autres parcours. Les valeurs d’exemple ne permettent pas de contacter Telegram.

| Variable | Utilisation |
|---|---|
| `KEYCLOAK_ADMIN`, `KEYCLOAK_ADMIN_PASSWORD` | Compte d’administration initial de Keycloak. Choisir un mot de passe local. |
| `KEYCLOAK_ISSUER_URI` | Émetteur attendu du JWT, `http://localhost:8080/realms/ebank`. |
| `CREDIT_MCP_SHARED_SECRET` | Secret commun à `ebank-bot` et `credit-service`. Choisir une valeur privée identique des deux côtés. |
| `TELEGRAM_BOT_USERNAME` | Nom public attribué par BotFather, sans `@`. |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_BOT_ENABLED` | Jeton du bot et activation explicite avec `true`. |
| `GROQ_API_KEY`, `GROQ_MODEL` | Chat général via Spring AI. Le modèle configuré par défaut est `qwen/qwen3.8-27b`. |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` pour les JAR exécutés sur l’hôte. Compose configure `kafka:29092` entre conteneurs. |

Ne pas versionner `.env`, les jetons d’accès, les codes de liaison ou les clés API. Utiliser exclusivement des données fictives.

### Construire et démarrer

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Le premier démarrage importe le [realm Keycloak](infra/keycloak/ebank-realm.json). Attendre que les services apparaissent dans [Eureka](http://localhost:8761/) avant de tester les API. Ouvrir ensuite [Angular](http://localhost:4200/) avec le nom d’hôte `localhost` prévu par la configuration OIDC.

| Espace | Identifiant | Mot de passe de démonstration | Rôle |
|---|---|---|---|
| Client | `client-demo` | `client-demo-password` | `CLIENT` |
| Conseiller | `advisor-demo` | `advisor-demo-password` | `ADVISOR` |

Ces comptes sont réservés à l’environnement local. Utiliser une fenêtre privée pour le second compte afin de séparer les sessions Keycloak.

<details>
<summary>Vérifier le démarrage et arrêter les services</summary>

```powershell
docker compose logs --tail 60 ebank-bot credit-service
Invoke-RestMethod http://localhost:8058/actuator/health
```

Le statut `UP` confirme la disponibilité HTTP du bot. Pour vérifier Telegram, envoyer `/start` dans le chat privé du bot configuré.

![Relevé des onze conteneurs Docker Compose](docs/captures/19-docker.png)

Pour arrêter l’application à la fin de la démonstration, exécuter `docker compose down`. Les volumes nommés de Kafka, Keycloak, du crédit, des notifications et de l’audit sont conservés. L’option `-v` les supprimerait.

</details>

<a id="demonstration"></a>
## 4. Réalisation et démonstration

Le scénario suivant permet de reproduire le parcours demandé sur une base neuve ou déjà remplie. **Noter les deux références** pour suivre les bons dossiers. Les captures proviennent d’une base de démonstration existante. Un second essai Angular de 8 400 € sur 24 mois illustre les étapes avant et après décision.

### A. Déposer une demande depuis Angular

1. Se connecter en tant que `client-demo`. Dans **Mes demandes**, noter le nombre initial de dossiers.
2. Ouvrir **Nouvelle demande** et saisir **12 500 €** sur **36 mois**.
3. Cliquer sur **Vérifier ma demande**, contrôler le montant et la durée, puis choisir **Confirmer le dépôt**.
4. Noter la référence A. La nouvelle demande doit apparaître avec le canal **E-Bank** (`ANGULAR`) et le statut **En attente** (`PENDING`).

Le montant doit être compris entre 0,01 € et 999 999 999 999,99 €, avec deux décimales au maximum. La durée est un nombre entier de mois supérieur ou égal à 1. Le simulateur divise le capital par la durée, hors intérêts, assurance et frais.

| Vérification avant envoi | Référence après dépôt |
|---|---|
| ![Récapitulatif Angular du test à 8 400 €](docs/captures/09-confirmation.png) | ![Confirmation de dépôt et référence retournée](docs/captures/21-reference.png) |

### B. Associer Telegram au même compte

1. Dans [BotFather](https://t.me/BotFather), créer un bot avec `/newbot` ou sélectionner son propre bot.
2. Renseigner `TELEGRAM_BOT_USERNAME`, `TELEGRAM_BOT_TOKEN` et `TELEGRAM_BOT_ENABLED=true` dans `.env`. Vérifier que `telegramBotUsername` dans [app-config.ts](frontend/src/app/core/app-config.ts) correspond au même bot. Le lien Angular est compilé avec cette valeur.
3. Exécuter `docker compose up -d --build --no-deps ebank-bot frontend` après avoir lancé les dépendances. Une seule instance doit recevoir les messages du bot.
4. Envoyer `/start` dans une **conversation privée**. Depuis la session Angular de `client-demo`, ouvrir **Telegram → Associer mon compte**.
5. Envoyer `/link CODE` au bot en remplaçant `CODE` par le code reçu. Attendre la confirmation de l’association.

![Écran Angular d’association Telegram avant la génération du code confidentiel](docs/captures/07-association.png)

Le code à usage unique est valable **10 minutes**. Le service conserve son empreinte et le `sub` Keycloak du client. Le bot transmet le code et l’identifiant de la conversation privée à l’outil MCP `linkTelegramAccount`. Le service refuse une association incompatible avec une liaison existante.

### C. Interrompre, puis confirmer un dépôt Telegram

| Message du client | Résultat à vérifier |
|---|---|
| `/credit` | Le bot demande le montant en euros. |
| `15000` | Le bot demande la durée. |
| `36` | Le bot récapitule 15 000 € sur 36 mois et attend une confirmation. |
| Aucun message | Actualiser Angular. La référence A reste visible et aucune nouvelle demande ne doit apparaître. |
| `ANNULER`, puis `CONFIRMER` | Le brouillon disparaît. La confirmation tardive ne crée aucun dossier. |
| `/credit`, puis `15000`, puis `36`, puis `CONFIRMER` | Le bot appelle `createTelegramCreditRequest` via MCP et renvoie la référence B. |

Le brouillon reste en mémoire pendant **15 minutes** ou jusqu’au redémarrage du bot. Seuls `CONFIRMER` et `/confirm` déclenchent le dépôt après récapitulatif. En cas de réponse incertaine, vérifier Angular avant de réessayer dans le même dialogue. La clé d’idempotence reste identique pour cette tentative. Quitter le dialogue après l’envoi ne supprime pas une demande déjà enregistrée.

![Conversation Telegram de la confirmation d’association à la référence du crédit de 15 000 €](docs/captures/07b-depot-telegram.png)

*Après association du compte, le client saisit 15 000 € sur 36 mois. Le bot attend la confirmation explicite avant de renvoyer la référence du dossier.*

Actualiser **Mes demandes**. Vérifier que A et B ont des références différentes et appartiennent au même compte. Les commandes de liaison et de dépôt appellent les outils MCP directement. Le modèle de langage ne décide ni de l’identité du client ni de la confirmation.

![Détail côté client de la demande Telegram de 15 000 € sur 36 mois](docs/captures/10-detail-telegram.png)

*La référence affichée dans Angular correspond à celle renvoyée par le bot. Le [journal d’audit](docs/captures/14-audit.png) retrace le dépôt et la décision du conseiller.*

### D. Traiter la demande Telegram comme conseiller

![Tableau de bord conseiller avec deux demandes du même client, l’une déposée sur Telegram et l’autre sur Angular](docs/captures/11-conseiller.png)

*État initial de la démonstration. Un même client a déposé 15 000 € via Telegram et 12 500 € via Angular. Les deux dossiers apparaissent dans les mêmes indicateurs.*

1. Ouvrir la seconde session avec `advisor-demo`. Filtrer sur la **période de dépôt** couvrant A et B, puis vérifier les deux canaux.
2. Noter les compteurs et rechercher la référence B. Pour démontrer la reprise Kafka, [arrêter le consommateur de notifications](#reprise) **avant** de décider.
3. Choisir **Accepter** ou **Refuser**, saisir un motif non vide de 1 000 caractères maximum et confirmer. La décision est définitive.
4. À période constante, vérifier que le nombre en attente baisse de 1 et que le compteur correspondant à la décision augmente de 1.
5. Actualiser l’espace client. Vérifier le statut et le motif sur B. Après redémarrage du consommateur, retrouver la notification portant la même référence.

Le délai moyen correspond à la moyenne de `decidedAt − createdAt` pour les seuls dossiers traités dont la date de dépôt appartient à la période sélectionnée. L’API renvoie des secondes. Les deux canaux alimentent les mêmes compteurs.

| Avant la décision du test à 8 400 € | Après la décision |
|---|---|
| ![Deux acceptées et une en attente](docs/captures/23-avant-decision.png) | ![Trois acceptées et aucune en attente](docs/captures/25-apres-decision.png) |
| ![Saisie du motif par le conseiller](docs/captures/24-motif.png) | ![Notification de décision dans Angular](docs/captures/28-notification.png) |

### E. Présenter l’extension — Journal d’audit

Depuis la ligne du dossier B, cliquer sur **Historique**. Comparer la référence, le canal, le montant, les dates, les acteurs et le motif. Le consommateur `credit-audit` enregistre les événements indépendamment du service de notifications.

![Journal d’audit de la demande Telegram avec le dépôt et la décision du conseiller](docs/captures/14-audit.png)

*Sur le dossier Telegram illustré, le dépôt a eu lieu à 00 h 11 min 45 s et la décision à 00 h 12 min 46 s, soit 61 secondes plus tard.*

<a id="api"></a>
## 5. Sécurité et API

Angular utilise le client public `ebank-angular` du realm `ebank` avec **Authorization Code et PKCE S256**. Le navigateur joint le jeton d’accès aux appels de la passerelle. Les API de crédit, de notification et d’audit valident les JWT avec Spring Security et contrôlent les rôles côté serveur. L’identité du client provient du champ `sub` du jeton ou de la liaison Telegram vérifiée.

| Connexion OpenID Connect | Rôles du realm |
|---|---|
| ![Connexion Keycloak](docs/captures/02-keycloak-connexion.png) | ![Rôles CLIENT et ADVISOR dans Keycloak](docs/captures/04-keycloak-roles.png) |

Les appels MCP au service de crédit utilisent le secret `X-MCP-Shared-Secret`. Garder ces interfaces internes et le chat HTTP dans l’environnement de démonstration. Les secrets du bot restent côté serveur.

### Routes via la passerelle

Base commune — `http://localhost:9999`. Utiliser l’en-tête `Authorization: Bearer <access_token>` sur toutes les routes ci-dessous.

| Rôle | Méthode et chemin | Résultat |
|---|---|---|
| Client | `POST /api/credit-requests` | `201 Created`, référence et statut `PENDING` |
| Client | `GET /api/credit-requests/mine` | Dossiers du client connecté, tous canaux |
| Client ou conseiller | `GET /api/credit-requests/{reference}` | Détail du dossier, limité au propriétaire pour un client |
| Client | `POST /api/telegram/link-token` | Code à usage unique et date d’expiration |
| Client | `GET /api/notifications` | Notifications du client connecté |
| Conseiller | `GET /api/advisor/credit-requests` | Dossiers filtrés par `from`, `to` et `status` |
| Conseiller | `GET /api/advisor/credit-requests/dashboard` | Compteurs et délai moyen pour `from` et `to` |
| Conseiller | `PUT /api/advisor/credit-requests/{reference}/decision` | Décision motivée et définitive |
| Conseiller | `GET /api/advisor/audit/{reference}` | Historique du dossier |

**Corps d’un dépôt** — Utiliser une nouvelle valeur `Idempotency-Key` pour chaque dossier et conserver cette valeur pour toute nouvelle tentative du même dépôt.

```json
{ "amount": 12500, "durationMonths": 36 }
```

**Corps d’une décision** — Les seules valeurs admises sont `ACCEPTED` et `REJECTED`.

```json
{ "decision": "ACCEPTED", "reason": "Dossier fictif complet, justificatifs vérifiés." }
```

Les bornes de dépôt sont inclusives. Exemple de filtre UTC pour le 27 décembre 2026 :

```text
GET /api/advisor/credit-requests/dashboard?from=2026-12-27T00:00:00Z&to=2026-12-27T23:59:59.999Z
```

### Tester les permissions dans Postman

Importer [la collection Postman](postman-collection.json). Configurer OAuth 2.0 avec le client public `ebank-postman`, le flux Authorization Code avec PKCE `S256` et le callback `https://oauth.pstmn.io/v1/callback`.

- Autorisation — `http://localhost:8080/realms/ebank/protocol/openid-connect/auth`
- Jeton — `http://localhost:8080/realms/ebank/protocol/openid-connect/token`

Obtenir un jeton distinct pour chaque rôle et renseigner localement `clientToken` et `advisorToken`. La collection mémorise la référence du dépôt dans `creditReference`. Pour tester la demande Telegram, remplacer cette variable par B. Ne jamais exporter la collection avec les jetons renseignés.

Le realm fourni contient un seul client. Pour le test d’isolation, créer dans Keycloak un second utilisateur fictif `client-demo-2` dans le realm `ebank`, lui attribuer uniquement le rôle métier `CLIENT` et définir un mot de passe local non temporaire. Ouvrir une session distincte et vérifier l’identité active avant les appels.

| Test à exécuter | Résultat attendu |
|---|---|
| Sans jeton, consulter `/api/credit-requests/mine` | `401 Unauthorized` |
| Avec `client-demo-2`, lire la référence B de `client-demo` | `404 Not Found` pour ne pas révéler le dossier |
| Avec un jeton client, appeler le tableau de bord conseiller | `403 Forbidden` |
| Avec un jeton client, envoyer une décision valide sur B | `403 Forbidden` |
| Avec un jeton client, consulter l’audit de B | `403 Forbidden` |
| Avec un conseiller, envoyer une décision sans motif | Rejet de la requête |
| Avec un conseiller, tenter de modifier une décision déjà enregistrée | `409 Conflict` et conservation du motif initial |

[La capture du refus dans Angular](docs/captures/30-acces-refuse.png) montre le contrôle de navigation. Vérifier séparément les codes HTTP dans Postman pour démontrer les droits côté serveur.

<a id="kafka"></a>
## 6. Kafka, notifications et rejeu

Le [fichier Compose](compose.yaml) définit un broker Kafka en mode KRaft avec une partition et une réplique par topic pour la démonstration locale. Le service de crédit enregistre le dossier et une entrée d’**outbox** dans la même transaction. Après validation en base, le publieur envoie le message avec la référence comme clé Kafka. Il marque ensuite l’entrée comme livrée.

| Topic | Déclencheur | Groupes consommateurs |
|---|---|---|
| `credit.created` | Dépôt confirmé depuis Angular ou Telegram | `credit-audit` |
| `credit.decided` | Acceptation ou refus par un conseiller | `credit-notifications`, `credit-audit` |

Les consommateurs dédupliquent sur `eventId`. Deux événements différents d’une même demande partagent la référence et possèdent des `eventId` distincts.

```powershell
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic 'credit\..*'
docker compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group credit-audit --group credit-notifications
```

| Avant le dépôt de 8 400 € | Après sa décision |
|---|---|
| ![Offsets Kafka à 2](docs/captures/20-kafka.png) | ![Offsets Kafka à 3](docs/captures/29-kafka-apres.png) |

*Sorties de commande mises en forme. Lors du test, les trois offsets sont passés de 2 à 3 avec un retard final nul. Ces relevés documentent la consommation normale. Les essais de reprise et de rejeu se réalisent séparément.*

<a id="reprise"></a>
### Reprise après une interruption

1. Choisir une demande **encore en attente**, idéalement B. Noter sa référence. Dans le relevé du groupe `credit-notifications`, relever `LOG-END-OFFSET` de `credit.decided` avant la décision.
2. Arrêter uniquement le service de notifications. Garder Kafka, le crédit et l’audit actifs.

   ```powershell
   docker compose stop notification-service
   ```

3. Traiter B avec le conseiller. Vérifier le nouveau statut dans **Mes demandes**. Tant que le consommateur est arrêté, la consultation des notifications peut signaler une indisponibilité.
4. Redémarrer le service et attendre qu’il soit à nouveau enregistré dans Eureka.

   ```powershell
   docker compose start notification-service
   docker compose logs --tail 40 notification-service
   ```

5. Actualiser **Notifications**. Attendre que `LAG` revienne à 0 et vérifier qu’une seule notification porte la référence B.

### Rejouer exactement le même événement

Dans l’environnement local de démonstration, utiliser la partition 0 du topic `credit.decided`. La commande suivante lit le message à l’offset noté **avant** la décision, sans modifier les offsets des groupes applicatifs. Si plusieurs décisions ont été publiées entre-temps, identifier le bon offset avant de continuer.

```powershell
$reference = Read-Host "Référence exacte du dossier B"
$offset = [long](Read-Host "Offset Kafka de la décision")
$ligne = docker compose exec -T kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic credit.decided --partition 0 --offset $offset --max-messages 1 --timeout-ms 10000 --property print.key=true --property 'key.separator=|'
if ($LASTEXITCODE -ne 0 -or -not $ligne) { throw "Événement introuvable" }
$cle, $json = $ligne -split '\|', 2
$evenement = $json | ConvertFrom-Json
if ($cle -ne $reference -or $evenement.reference -ne $reference -or -not $evenement.eventId) {
    throw "Référence ou eventId invalide. Aucun rejeu effectué."
}
$evenement | Select-Object reference, eventId, status
```

Après vérification de la référence et de l’identifiant, republier la ligne originale sans reconstruire le JSON. Exécuter ce bloc dans la même session PowerShell, avec une console configurée en UTF-8.

```powershell
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
$ligne | docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:29092 --topic credit.decided --property parse.key=true --property 'key.separator=|'
```

Contrôler à nouveau les groupes. L’offset du topic de décision avance, mais le nombre de notifications pour B doit rester égal à **1**. Le journal doit toujours contenir **un dépôt et une seule décision**.

<a id="tests"></a>
## 7. Tests et vérifications

Les tests Java utilisent le wrapper Maven du dépôt avec **JDK 21**. Vérifier `JAVA_HOME` avec `.\mvnw.cmd -version`. Pour les tests Angular, utiliser Node.js 22.14 et npm, ou une version compatible avec le [projet frontend](frontend/package.json).

```powershell
# Depuis la racine du dépôt
.\mvnw.cmd -fae -pl credit-service,notification-service,audit-service,ebank-bot -am test

# Depuis le dossier frontend
Set-Location frontend
npm ci
npm test -- --watch=false
Set-Location ..
```

### Résultats du contrôle local du 27 décembre 2026

| Vérification | Résultat observé |
|---|---|
| Bot et parcours Telegram simulé | 13 tests réussis, dont la confirmation explicite, l’annulation, l’expiration et la nouvelle tentative |
| Service de crédit et liaison | 7 tests réussis sur la validation, la décision, l’idempotence et la liaison Telegram |
| Notifications et audit | 2 tests unitaires réussis sur la réception répétée d’un même événement |
| Sécurité HTTP du crédit | 3 erreurs au démarrage de `CreditRequestSecurityTest`. Le contexte MVC ne fournit pas `HttpSecurity`. Les assertions d’autorisation n’ont pas été exécutées. |
| Interface Angular | 7 tests réussis sur la navigation, les formulaires et le tableau de bord |
| Démonstration locale | Dépôt Angular de 8 400 €, acceptation, notification, audit et progression des offsets observés |

Avant la soutenance, exécuter les [contrôles API](#api) avec deux identités client, puis les [scénarios d’interruption et de rejeu Kafka](#reprise). Les tests unitaires des consommateurs ne suffisent pas à établir la reprise réelle du service après arrêt.

### Tester le chat général

Avec une clé Groq configurée, ouvrir [Swagger UI](http://localhost:8058/swagger-ui/index.html) ou exécuter la commande suivante.

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8058/chat' -ContentType 'application/json' -Body '{"question":"Bonjour, quels services propose E-Bank ?"}'
```

![Appel HTTP du chatbot dans Swagger et réponse 200](docs/captures/17-agent-swagger.png)

Le chat libre a donné une [explication inexacte de la liaison](docs/captures/16-agent.png) lors d’un essai. Pour le dépôt, suivre les commandes du bot et vérifier la référence dans Angular. L’appel HTTP seul ne teste pas la réception des messages Telegram.

<details>
<summary>Exécution des services Java et d’Angular hors des conteneurs</summary>

Depuis la racine, lancer uniquement Kafka et Keycloak avec Docker. Libérer les ports des services applicatifs si une instance Compose complète fonctionne déjà.

```powershell
docker compose up -d kafka keycloak
.\mvnw.cmd -DskipTests package
```

Dans chaque terminal Java, définir `KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/ebank` et `KAFKA_BOOTSTRAP_SERVERS=localhost:9092` si les valeurs par défaut ne conviennent pas. Définir le même `CREDIT_MCP_SHARED_SECRET` pour le crédit et le bot. Renseigner les variables Telegram et Groq dans le processus du bot. Les JAR ne chargent pas automatiquement le fichier `.env` de Compose.

Exécuter chaque ligne dans un terminal distinct. Démarrer Eureka avant les services, puis la passerelle et le bot après les serveurs MCP.

```powershell
java -jar .\discovery-service\target\discovery-service-0.0.1-SNAPSHOT.jar
java -jar .\customer-service\target\customer-service-0.0.1-SNAPSHOT.jar
java -jar .\ebank-service\target\ebank-service-0.0.1-SNAPSHOT.jar
java -jar .\credit-service\target\credit-service-0.0.1-SNAPSHOT.jar
java -jar .\notification-service\target\notification-service-0.0.1-SNAPSHOT.jar
java -jar .\audit-service\target\audit-service-0.0.1-SNAPSHOT.jar
java -jar .\gateway-service\target\gateway-service-0.0.1-SNAPSHOT.jar
java -jar .\ebank-bot\target\ebank-bot-0.0.1-SNAPSHOT.jar
```

Dans un dernier terminal, lancer Angular.

```powershell
Set-Location frontend
npm ci
npm start
```

</details>

## 8. Livrables du projet

| Ressource | Contenu |
|---|---|
| [Configuration Docker Compose](compose.yaml) et [variables d’environnement](.env.example) | Construction et lancement des services |
| [Configuration Keycloak](infra/keycloak/ebank-realm.json) | Realm, clients OpenID Connect, rôles et utilisateurs de démonstration |
| [Collection Postman](postman-collection.json) | Requêtes HTTP à exécuter avec les jetons de chaque rôle |
| [Figures commentées](docs/README.md) et [Draw.io](docs/diagrammes/E-Bank.drawio) | Architecture globale et diagramme de classes UML |
| [33 vues commentées](docs/captures/README.md) | Captures des interfaces et relevés Docker et Kafka mis en forme |
| [Galerie HTML](docs/captures/index.html) et [archive ZIP](docs/E-Bank-demonstration.zip) | Extraire le ZIP et ouvrir `index.html` pour présenter les vues hors ligne |
