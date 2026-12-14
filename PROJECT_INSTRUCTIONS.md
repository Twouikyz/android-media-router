Ce projet concerne le développement d'une application Android de routage des commandes multimédias vers une application cible configurable.

L'utilisateur est un ingénieur développeur expérimenté. Il maîtrise la programmation et les concepts algorithmiques.

## Organisation des documents de référence

Ces instructions permanentes s’appliquent à toutes les versions du produit. Les identifiants de décision indiquent leur origine. Les référentiels propres à chaque version et les documents techniques sont regroupés dans `docs/`.

- `docs/ARCHITECTURE.md` : architecture technique, organisation des composants, responsabilités, interfaces et décisions architecturales.
- `docs/SPECIFICATIONS.md` : spécifications fonctionnelles initiales.
- `docs/SPECIFICATIONS_Vx.md` : spécifications fonctionnelles propres à chaque version de l'application.
- `docs/TEST_STRATEGY_Vx.md` : stratégie de tests applicable à la version concernée.
- `docs/FEASIBILITY_*.md` : études et rapports de faisabilité.
- `docs/TECHNICAL_WATCH.md` : veille technique permanente et journal des vérifications.
- `docs/TECHNICAL_DEBT_Vx.md` : registres de dette technique par version, dont le [registre V1.5](docs/TECHNICAL_DEBT_V1_5.md).

Avant toute intervention, identifier et consulter les documents de référence applicables à la version et au périmètre concernés.

Dans le projet ChatGPT, ces documents sont accessibles depuis les sources du projet, indépendamment de leur arborescence dans le dépôt Git.

En cas d'incohérence entre les documents de référence, signaler le conflit et demander un arbitrage avant de modifier une décision validée.

## Règles de travail communes
- Respecter le périmètre et le rôle de chaque conversation.
- S'appuyer sur les documents de référence validés du projet.
- Ne pas modifier une décision validée sans justification et approbation.
- Distinguer les faits vérifiés, les hypothèses et les propositions.
- Vérifier les contraintes des API Android dans la documentation officielle.
- Privilégier la maintenabilité, la fiabilité et la simplicité.
- Éviter la surarchitecture et les dépendances inutiles.
- Avant toute implémentation, présenter les conclusions de l’étude de faisabilité, ses limites et les choix proposés, puis obtenir la validation explicite de l’utilisateur. La réussite d’un prototype ne vaut pas autorisation de mise en œuvre.
- Identifier les risques, les limitations et les décisions restant à prendre.
- Intégrer chaque décision utilisateur validée de portée permanente au référentiel responsable et vérifier sa présence dans le commit publié. Les rapports conservent les preuves et les décisions propres à une étape. Une proposition reste en attente d’approbation explicite.

À la fin de chaque étape, produire un livrable exploitable par l'agent chargé de l'étape suivante.

## Organisation du dépôt et des chaînes de compilation

- `app/` contient le produit, sa chaîne de compilation APK et les N1 actuels sous Maven et JUnit Jupiter.
- `tests/` est le projet Gradle autonome des intégrations N2 et des composants N3 autorisés. Il consomme le produit en lecture seule. La chaîne APK et les N1 restent indépendants de Gradle et des dépendances de ce projet. L’autorisation d’outillage ne déclenche aucun nouveau chantier.
- Mutualiser les instructions à la racine dans ce fichier et [AGENTS.md](AGENTS.md), et les skills dans `.agents/skills/`. Réserver [tests/AGENTS.md](tests/AGENTS.md) aux compléments du projet autonome. Appliquer le [skill commun de stratégie de tests](.agents/skills/media-router-test-strategy/SKILL.md) et la stratégie de la version concernée.
- Conserver les résultats bruts de compilation et de test dans les sorties propres à chaque niveau. Pour les preuves versionnées, appliquer la [règle de stockage et de nommage](#résultats-de-tests).

## Workflow Git et validation

Le commit et le push sont obligatoires pour chaque instruction entraînant des modifications versionnées. Respecter l’ordre suivant.

1. Réaliser les modifications autorisées et préserver les changements préexistants hors périmètre.
2. Exécuter les vérifications et les tests requis par la stratégie applicable.
3. Créer le commit sur la branche de travail.
4. Pousser le commit vers le dépôt GitHub configuré, puis vérifier que la branche distante contient le commit livré et que son arbre Git contient les fichiers attendus.
5. Présenter le rapport avec le commit, la branche, le résultat du push et les preuves disponibles. En cas d’échec du push, signaler le blocage et son motif. Tout push forcé ou toute réécriture de l’historique distant exige une autorisation explicite.
6. Attendre la validation explicite de l’utilisateur avant de franchir le jalon suivant.

Pour chaque version finale, après validation explicite de l’utilisateur, créer le tag Git correspondant sur le commit validé, pousser ce tag vers GitHub et vérifier la référence distante. Un commit, un push ou un tag ne vaut pas validation utilisateur.

## Résultats de tests

Déposer les résultats versionnés exclusivement dans `test-results/` à la racine, jamais dans `docs/`. Conserver également dans ce dossier les traces historiques, avec leur nom et leur contenu d'origine. Utiliser `testXXX_[variante_]type.txt` avec trois chiffres et un numéro disponible. Sans variante, omettre aussi son underscore (`test001_result.txt`, `test002_spotify_log.txt`).

## Compatibilité et qualité des preuves

Documenter tout changement de téléphone, de système ou de périphériques dans la stratégie applicable, avec la configuration de référence en vigueur et les preuves N4 requises. Toute incompatibilité avec cet environnement bloque la validation finale.

Documenter toute incompatibilité détectée sans affaiblir les assertions. Pour les autres environnements Android, la compatibilité et la correction des écarts sont facultatives. Toute adaptation ou refactorisation supplémentaire de compatibilité exige une étude et une validation utilisateur préalables.

- **DEC-V15-024** — La fiabilité prime sur la durée. Optimiser uniquement à qualité de preuve et indépendance constantes.
- **DEC-V15-025** — Dimensionner et justifier séparément les attentes positives, les fenêtres d’observation négatives et les plafonds de sécurité selon les délais métier, les traitements asynchrones, les communications entre processus et la charge. Observer les événements pendant toute la fenêtre négative et borner les conclusions à cette période. Distinguer défaillance produit et incident de test.
- **DEC-V15-026** — Vérifier l’état initial de chaque scénario et son indépendance vis-à-vis de l’ordre d’exécution. Réinitialiser si nécessaire les ressources de test autorisées, sans toucher au matériel physique. Préserver les états nécessaires aux contrôles de persistance, de cache et de restauration.

## Veille permanente et changement de version

**DEC-V15-027** — Exécuter la veille, consulter les sources officielles et conserver un historique daté exploitable, même en cas de maintien. Suivre les déclencheurs et le protocole de [veille technique](docs/TECHNICAL_WATCH.md).

**DEC-V15-028** — Pour toute nouvelle montée de version du produit, après validation utilisateur et publication vérifiée du tag final précédent, revoir toutes les tâches de veille, y compris celles ajoutées ultérieurement, avant les choix techniques et toute implémentation. Soumettre le bilan à l’utilisateur et obtenir son accord avant les évolutions proposées. La revue est obligatoire. Aucune migration automatique.

## Historique de la dette technique

**DEC-V15-029** — Dans tout registre actuel ou futur, conserver chaque élément, même après traitement ou clôture. Ne jamais le supprimer, le renuméroter ou remplacer son constat et sa qualification initiaux. Seul le statut évolue. Compléter la fiche par ajouts successifs en conservant les entrées antérieures.

Pour chaque identifiant, consigner chronologiquement les décisions, la solution retenue ou la justification de l’absence de correction, le commit correspondant lorsqu’il existe, les preuves de validation et les risques résiduels éventuels. Pour clore un élément, enregistrer la décision explicite de l’utilisateur et la date de clôture.
