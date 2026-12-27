# E-Bank — démonstration du 27 décembre 2026

[Ouvrir la galerie hors ligne](index.html)

### Services Docker

Les onze conteneurs sont en cours d’exécution. Relevé de docker compose ps mis en forme.

![Services Docker](19-docker.png)

### Registre Eureka

État des instances enregistrées auprès du service de découverte.

![Registre Eureka](01-eureka.png)

### Espaces Keycloak

Le realm ebank est distinct de master.

![Espaces Keycloak](03a-realms.png)

### Clients OpenID Connect

Configuration du client Angular dans le realm ebank.

![Clients OpenID Connect](03-keycloak-clients.png)

### Rôles du realm

Les rôles CLIENT et ADVISOR séparent les parcours.

![Rôles du realm](04-keycloak-roles.png)

### Utilisateurs de démonstration

Les deux comptes de démonstration dans Keycloak.

![Utilisateurs de démonstration](05-keycloak-users.png)

### Connexion Keycloak

Écran de connexion ouvert depuis Angular, avant toute saisie.

![Connexion Keycloak](02-keycloak-connexion.png)

### Accès conseiller refusé

Le compte client tente d’ouvrir /advisor. Cet écran vérifie la protection de la route Angular uniquement.

![Accès conseiller refusé](30-acces-refuse.png)

### Contrôleur du chatbot

Swagger UI expose GET et POST sur /chat.

![Contrôleur du chatbot](17a-swagger.png)

### Appel du chatbot

Réponse du service HTTP à la question par défaut dans Swagger UI.

![Appel du chatbot](17-agent-swagger.png)

### Test de fiabilité de l’agent

Réponse brute à une question libre. Elle contient des erreurs. La liaison exige /link suivi du code Angular. Le service utilise l’identifiant de discussion, sans numéro de téléphone. Le récapitulatif contient le montant et la durée.

![Test de fiabilité de l’agent](16-agent.png)

### Association Telegram

Écran Angular avant génération du code à usage unique.

![Association Telegram](07-association.png)

### Dépôt de crédit dans Telegram

Après association du compte, le client saisit 15 000 € sur 36 mois. Le bot attend la confirmation explicite avant de renvoyer la référence du dossier.

![Dépôt de crédit dans Telegram](07b-depot-telegram.png)

### Deux canaux, un même client

État initial du compte avec les demandes de 12 500 € depuis Angular et de 15 000 € depuis Telegram.

![Deux canaux, un même client](06-client.png)

### Consultation mobile

Tableau client dans un navigateur configuré sur une largeur de 390 pixels.

![Consultation mobile](18-mobile.png)

### Dossier Telegram

Détail de la demande de 15 000 € sur 36 mois, déjà acceptée avant le test.

![Dossier Telegram](10-detail-telegram.png)

### Tableau de bord conseiller

Les deux dossiers acceptés représentent 27 500 € au total.

![Tableau de bord conseiller](11-conseiller.png)

### Filtre de période

Le filtre du 27 décembre 2026 isole le dépôt Telegram avant le nouveau test.

![Filtre de période](12-filtre.png)

### Décision existante

Détail du dossier Telegram côté conseiller.

![Décision existante](13-decision.png)

### Journal d’audit Telegram

Le dépôt et la décision partagent la même référence. La décision est survenue 61 secondes après le dépôt.

![Journal d’audit Telegram](14-audit.png)

### Notifications initiales

Notifications visibles avant le scénario de 8 400 €.

![Notifications initiales](15-notifications.png)

### Kafka avant le test

Sortie Kafka mise en forme. Les offsets des trois abonnements valent 2 et le retard est nul.

![Kafka avant le test](20-kafka.png)

### Simulation du crédit

Saisie de 8 400 € sur 24 mois. Le capital mensuel est de 350 € hors intérêts et frais.

![Simulation du crédit](08-simulation.png)

### Confirmation du client

Récapitulatif avant la transmission du dossier.

![Confirmation du client](09-confirmation.png)

### Référence du dépôt

Le service de crédit a attribué la référence 526a756b-7731-402b-9a20-bcd47cf6e35b.

![Référence du dépôt](21-reference.png)

### Demande en attente

Le nouveau dossier apparaît dans la liste du client.

![Demande en attente](22-attente.png)

### Tableau avant décision

Deux demandes acceptées et une demande en attente.

![Tableau avant décision](23-avant-decision.png)

### Motif du conseiller

Le conseiller renseigne le motif sur le nouveau dossier fictif.

![Motif du conseiller](24-motif.png)

### Tableau après décision

Trois demandes acceptées, aucune en attente. Le montant total demandé atteint 35 900 €.

![Tableau après décision](25-apres-decision.png)

### Audit du nouveau dossier

Deux événements retracent le dépôt et la décision pour cette même référence.

![Audit du nouveau dossier](26-audit-angular.png)

### Décision côté client

La demande de 8 400 € est acceptée. Le motif est visible dans le détail.

![Décision côté client](27-statut.png)

### Notification reçue

La référence du nouveau dossier permet de retrouver sa notification.

![Notification reçue](28-notification.png)

### Kafka après le test

Sortie Kafka mise en forme. Les offsets passent de 2 à 3 pour l’audit et les notifications. Le retard reste nul. Ce relevé ne teste pas le rejeu.

![Kafka après le test](29-kafka-apres.png)

