Ce projet concerne le développement d'une application Android de routage des commandes multimédias vers une application cible configurable.

L'utilisateur est un ingénieur développeur expérimenté. Il maîtrise la programmation et les concepts algorithmiques.

## Organisation des documents de référence

Dans le dépôt Git, les documents de référence du projet sont stockés dans le répertoire `docs/`, situé à la racine du dépôt.

- `docs/ARCHITECTURE.md` : architecture technique, organisation des composants, responsabilités, interfaces et décisions architecturales.
- `docs/SPECIFICATIONS.md` : spécifications fonctionnelles initiales.
- `docs/SPECIFICATIONS_Vx.md` : spécifications fonctionnelles propres à chaque version de l'application.
- `docs/TEST_STRATEGY_Vx.md` : stratégie de tests applicable à la version concernée.
- `docs/FEASIBILITY_*.md` : études et rapports de faisabilité.
- `docs/TECHNICAL_WATCH.md` : veille technique permanente et journal des vérifications.

Avant toute intervention, identifier et consulter les documents de référence applicables à la version et au périmètre concernés.

Dans le projet ChatGPT, ces documents sont accessibles depuis les sources du projet, indépendamment de leur arborescence dans le dépôt Git.

En cas d'incohérence entre les documents de référence, signaler le conflit et demander un arbitrage avant de modifier une décision validée.

Règles de travail communes :
- Respecter le périmètre et le rôle de chaque conversation.
- S'appuyer sur les documents de référence validés du projet.
- Ne pas modifier une décision validée sans justification et approbation.
- Distinguer les faits vérifiés, les hypothèses et les propositions.
- Vérifier les contraintes des API Android dans la documentation officielle.
- Privilégier la maintenabilité, la fiabilité et la simplicité.
- Éviter la surarchitecture et les dépendances inutiles.
- Ne pas commencer une implémentation sans validation de sa faisabilité.
- Identifier les risques, les limitations et les décisions restant à prendre.
- Consigner toute décision utilisateur de portée permanente dans le référentiel qui en a la responsabilité. Les rapports conservent les preuves et les décisions propres à une étape. Une proposition reste en attente d’approbation explicite.

À la fin de chaque étape, produire un livrable exploitable par l'agent chargé de l'étape suivante.

## Organisation du dépôt et des chaînes de compilation

- `app/` contient le produit, sa chaîne de compilation APK et les N1 actuels sous Maven et JUnit Jupiter.
- `tests/` est un projet Gradle autonome autorisé pour les intégrations N2 et l’accueil futur des N3. Il consomme le produit en lecture seule. La chaîne APK et les N1 restent indépendants de Gradle et des dépendances de test de ce projet. L’autorisation d’outillage ne déclenche aucun nouveau chantier.
- Les instructions communes sont à la racine, les compléments de test dans `tests/AGENTS.md` et les skills communs dans `.agents/skills/`. Les références et rapports sont regroupés dans `docs/`. Les résultats bruts générés restent dans leurs sorties de build respectives, séparés par niveau.

## Workflow Git et validation

Pour chaque instruction qui entraîne des modifications versionnées, suivre cet ordre :

1. Réaliser les modifications autorisées et préserver les changements préexistants hors périmètre.
2. Exécuter les vérifications et les tests requis par la stratégie applicable.
3. Créer le commit sur la branche de travail.
4. Pousser le commit vers le dépôt GitHub configuré, puis vérifier que la branche distante contient le commit livré.
5. Présenter le rapport avec le commit, la branche, le résultat du push et les preuves disponibles. En cas d’échec du push, signaler le blocage et son motif. Tout push forcé ou toute réécriture de l’historique distant exige une autorisation explicite.
6. Attendre la validation explicite de l’utilisateur avant de franchir le jalon suivant.

Pour chaque version finale, après validation explicite de l’utilisateur, créer le tag Git correspondant sur le commit validé, pousser ce tag vers GitHub et vérifier la référence distante. Un commit, un push ou un tag ne vaut pas validation utilisateur.

Les nouvelles preuves versionnées vont exclusivement dans `test-results/` à la racine. Conserver les traces historiques dans leur emplacement initial.
