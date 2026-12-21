# E-Bank — Architecture et modèle de classes

Le [fichier Draw.io complet](diagrammes/E-Bank.drawio) contient les deux figures dans des onglets séparés. Chaque figure est aussi disponible en SVG et en fichier Draw.io individuel.

## Figure 1 — Architecture globale

Les demandes déposées depuis Angular passent par la passerelle API. Le bot Telegram appelle le même service de crédit via MCP après confirmation du client. Kafka diffuse les événements de dépôt et de décision aux consommateurs concernés.

![Architecture E-Bank avec les parcours Angular et Telegram, Keycloak, les microservices et Kafka](diagrammes/Architecture-E-Bank.svg)

[Agrandir la figure 1](diagrammes/Architecture-E-Bank.svg) · [Modifier dans Draw.io](diagrammes/Architecture-E-Bank.drawio)

## Figure 2 — Diagramme de classes UML

`CreditRequest` conserve le montant, la durée, le canal et la décision. La référence de la demande permet de retrouver les événements associés dans le journal d’audit. L’identifiant de chaque événement sert à éviter les doublons.

![Classes Java du parcours de crédit, de la liaison Telegram aux notifications et à l’audit](diagrammes/Classes-E-Bank.svg)

[Agrandir la figure 2](diagrammes/Classes-E-Bank.svg) · [Modifier dans Draw.io](diagrammes/Classes-E-Bank.drawio)

## Démonstration

[Parcourir les captures commentées](captures/README.md) · [Consulter le guide de lancement](../README.md)
