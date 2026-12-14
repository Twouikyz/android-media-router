# Media Routeur — Dette technique V1.5

- Création le 13 décembre 2026
- Révision 1.3 du 14 décembre 2026
- Statut : registre ouvert ; traitement différé au sein de la V1.5.
- Référence de non-régression : V1.0, commit `f1aa06a`.
- Base de l'audit architectural : `436ffbaf16323ff1b995c0dcea9cdd7e466989d5`.

## 1. Décision utilisateur

La dette technique identifiée lors de l'audit architectural sera traitée dans la V1.5, **après** l'étude de faisabilité et la mise en place de la stratégie de tests. Elle n'est ni abandonnée ni reportée à une version ultérieure.

Ordre retenu :

1. [Étude de faisabilité](FEASIBILITY_V1_5_MEDIA_SIMULATION.md) terminée et validée par l’utilisateur sur le périmètre démontré.
2. Suivre le [séquencement de la stratégie V1.5](TEST_STRATEGY_V1_5.md#séquencement-de-la-v15) en construisant, sur instruction distincte, la matrice de couverture avant la mise en place et la validation des suites définitives.
3. Reprendre le présent registre et traiter la dette technique identifiée, toujours dans la V1.5, en s'appuyant sur les nouvelles preuves automatisées.
4. Effectuer la recette finale exhaustive N1 à N4 de la candidate V1.5.
5. Obtenir la validation explicite de l'utilisateur, puis créer le tag final sur le commit validé, le publier sur GitHub et vérifier la référence distante.

Aucune correction architecturale préalable à la faisabilité n'est engagée. Cette décision de séquencement n'autorise pas par elle-même une implémentation ou un refactoring particulier. Les modalités de correction restent à étudier et à soumettre à approbation.

## 2. Références et état initial

- [Instructions du projet](../PROJECT_INSTRUCTIONS.md), [règles communes](../AGENTS.md), [compléments de test](../tests/AGENTS.md) et [skill de stratégie de tests](../.agents/skills/media-router-test-strategy/SKILL.md).
- [Architecture](ARCHITECTURE.md) et [audit architectural](AUDIT_V1_5_ARCHITECTURE.md).
- [Stratégie V1.5](TEST_STRATEGY_V1_5.md), audits [des tests](AUDIT_V1_5_TESTS.md) et [de l'environnement](AUDIT_V1_5_ENVIRONMENT.md), [procédure de reproduction](SETUP_V1_5.md).
- Spécifications [initiales](SPECIFICATIONS.md) et [V1](SPECIFICATIONS_V1.md).

L'audit conclut à une Clean Architecture à quatre couches globalement conforme avec écarts localisés. Le cœur JVM est indépendant d'Android ; les ports sont définis côté application. Aucun nouveau défaut en usage ou régression n'a été démontré lors de l'audit. Les constats ci-dessous reprennent les qualifications de l'audit ; les pistes de traitement ne constituent pas des choix de conception validés.

## 3. Registre de dette et risques associés

Tous les éléments restent ouverts. La gravité et les coûts relatifs sont ceux estimés dans l'audit ; ils seront réévalués sur les preuves obtenues. ARCH-008 est une lacune de tests à traiter principalement pendant la mise en place de la stratégie, et non une dette de code à refactorer ensuite.

| ID | Nature / gravité | Constat et conséquence | Traitement envisagé, à valider | Coût / risque de non-régression |
|---|---|---|---|---|
| ARCH-001 | Écart effectif / mineure | Cycles de dépendances périphériques ; `RelayApplication` assemble mais porte aussi les intents et l'identité du listener. `MainActivity` et `SessionAccessService` accèdent à la racine concrète. | Clarifier les responsabilités et réduire les dépendances périphériques si justifié ; préserver le cœur et l'ordre de reconnexion. | Faible à moyen / faible à moyen, plus élevé si cycle modifié. |
| ARCH-002 | Écart effectif / mineure | `FallbackSession` déclenche le suivi via `metadataLifecycle` ; la publication du trio est câblée concrètement à la racine. Orchestration répartie entre infrastructure et composition. | Tester le raccordement puis étudier le transfert de la coordination vers Application, sans coupler commandes et métadonnées ni modifier l'ordre utile du cycle. | Moyen / élevé. |
| ARCH-003 | Écart effectif / mineure | `RelayState`, `FailureReason`, `RelayService` et `TrackMetadata` mélangent certains contrats et motifs d'affichage. | Séparer les motifs UI des faits opérationnels et examiner le placement des contrats ; préserver les marqueurs du trio qui font partie du contrat fonctionnel et durable. | Faible à moyen / faible pour UI, moyen pour normalisation ou cache. |
| ARCH-004 | Risque / majeure | `SpotifyAdapter` et `SpotifyMetadataSource` sélectionnent les sessions indépendamment, avec des règles et représentations de destruction différentes. Divergence possible en transition. | Caractériser les sessions multiples, destructions et remplacements ; corriger les divergences démontrées et étudier une factorisation minimale si justifiée. Préserver les abonnements indépendants. | Moyen à élevé / élevé. |
| ARCH-005 | Risque / majeure | Sérialisation implicite sur le looper principal ; accès synchrones Android et publications de métadonnées partagent le thread des commandes et délais. | Expliciter les contrats de sérialisation, tester ordre, réentrance et retards ; corriger les fragilités démontrées sans introduire de concurrence ou changer les threads par principe. | Moyen à élevé / élevé. |
| ARCH-006 | Risque / majeure | Une exception de `ActivationStore` avant retour du callback peut laisser `RelayService` en loading/saving ; résultat du commit de restauration ignoré. | Reproduire les erreurs de stockage et absences d'acquittement ; étudier une terminaison fiable des opérations et la cohérence mémoire/disque. Préserver la sémantique ON/OFF. | Moyen / élevé. |
| ARCH-007 | Observation / mineure | `SessionSnapshot.unique` transporte un état que le routage relit via `activeState` ; lecture potentiellement redondante. | Vérifier l'usage, la latence et les chemins d'erreur ; simplifier si la preuve justifie la suppression, sans changer les décisions. | Faible pour édition, moyen pour preuve / moyen. |
| ARCH-008 | Observation / majeure pour les preuves V1.5 | Frontières Android, assemblage, Binder et affichage sans couverture automatisée fonctionnelle suffisante ; T-052 est un smoke test d'environnement. | Combler les lacunes par les niveaux N1 à N4 appropriés lors de la mise en place de la stratégie ; vérifier la couverture utile avant traitement de la dette de code. | Moyen pour premiers scénarios / faible pour artefacts séparés, moyen si couture de production modifiée. |

L'[audit architectural](AUDIT_V1_5_ARCHITECTURE.md#registre-des-écarts-et-observations) conserve les preuves détaillées par fichier et par ligne. Les identifiants sont repris sans renumérotation.

## 4. Préparation des preuves avant correction

### Portée des expériences déjà réalisées

- **N2** — Les cinq expériences [Robolectric T-053](FEASIBILITY_V1_5_ROBOLECTRIC.md) ont été [rejouées après regroupement T-054](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md). Elles couvrent notamment la découverte des sessions, des callbacks contrôlés et le temps logique. Les Shadows utilisés ne prouvent ni la propagation jusqu'au callback de la session, ni le nombre exact ou l'ordre réel des appels au transport.
- **N3** — Le [POC hybride T-055](FEASIBILITY_V1_5_N3.md) a démontré le routage vers une cible simulée sur deux passages dans un même démarrage d'émulateur API 35. Il a notamment exercé Play/Pause, la publication du trio, le refus de Suivant en présence de plusieurs sessions et le renouvellement du token. La portabilité reste partiellement démontrée. Spotify réel, OxygenOS et les périphériques physiques restent hors de cette preuve.

Ces observations réduisent la lacune de preuve ARCH-008. Elles ne suffisent pas à établir la couverture des cycles, transitions et délais dans tous les cas du registre. La clôture de la faisabilité ne valide aucune suite définitive et ne clôt aucun élément ARCH.

### Répartition proposée, à confirmer lors de la validation de la stratégie

| ID | Preuves ciblées envisagées |
|---|---|
| ARCH-001 | N2 : assemblage et cycle simulable ; N3 : reconnexion réelle du listener sur Android. |
| ARCH-002 | N2 : orchestration et ordre des événements ; N3 : activation, publication, OFF, callbacks tardifs et libération de session. |
| ARCH-003 | N1 : contrats et normalisation ; N2 : traduction et rendu des motifs UI. |
| ARCH-004 | N1 : règles de sélection et gardes ; N2/N3 : sessions multiples, destruction, remplacement, événements obsolètes et indépendance du suivi. |
| ARCH-005 | N1 : temps logique et concurrence ; N2 : ordre et réentrance simulables ; N3 : livraison de callbacks Android et délais observés. |
| ARCH-006 | N1 : résultats et transitions ; N2 : exceptions et acquittements de l'adaptateur ; N3 : persistance Android si nécessaire. |
| ARCH-007 | N1 : décisions et erreurs ; N2/N3 : interactions et lectures Android si nécessaires. |
| ARCH-008 | N2/N3 : couverture des frontières selon faisabilité ; N4 : preuves spécifiques Garmin, OxygenOS et équipements physiques. |

La fiabilité des preuves prime sur la durée d'exécution (DEC-V15-024 à 026). Préserver la préparation, les assertions et l'indépendance des scénarios. Vérifier l'état initial et justifier séparément les attentes positives, les fenêtres négatives et les plafonds de sécurité. Limiter les conclusions d'absence à la période observée.

Utiliser le niveau le moins coûteux offrant une preuve suffisante. Ne pas imposer de doublon N3 lorsque N1/N2 suffisent. Aucun seuil chiffré nouveau ni retrait de test matériel n'est décidé.

## 5. Reprise et clôture des éléments

Après clôture de la faisabilité, mise en place et validation de la stratégie de tests, ouvrir une étape dédiée au traitement de la dette technique V1.5. Pour chaque ARCH-XXX :

1. Relire le code alors en vigueur et les preuves nouvelles. Consigner toute réévaluation datée de la qualification et de l’impact dans l’historique, en conservant la qualification initiale de la section 3.
2. Définir la correction minimale, son périmètre, les exigences affectées et les tests nécessaires ; obtenir l'approbation avant modification.
3. En cas de défaut reproduit, appliquer AGENTS.md : test échouant avant correction, correction, rejeu des suites et du scénario manuel applicable.
4. Exécuter tous les N1 après chaque modification du code. Après les vérifications requises, créer le commit, le pousser sur GitHub et vérifier sa présence sur la branche distante. Présenter le rapport avec le SHA, la branche, le résultat du push et les preuves. Attendre la validation explicite du rapport avant le passage nominal aux N2. Appliquer les jalons N3 et N4 selon la stratégie et les impacts. Arrêter au premier niveau en échec.
5. Actualiser le référentiel d'architecture, consigner le commit, les preuves, le résultat et les risques résiduels.
6. Soumettre la clôture à validation utilisateur. Si une correction s'avère inutile, non justifiée ou disproportionnée, documenter les preuves et demander un arbitrage ; ne pas écarter silencieusement l'élément.

Priorisation proposée à réexaminer : traiter d'abord les risques fonctionnels et de testabilité ARCH-004/005/006 et le raccordement ARCH-002, puis les écarts ARCH-001/003 et l'observation ARCH-007 selon les preuves. ARCH-008 suit le chantier de stratégie de tests. Aucun ordre détaillé de refactoring n'est validé à ce stade.

Play/Pause et FAI-V1-006 restent absolument bloquants. Préserver la Clean Architecture à quatre couches, la simplicité et les dépendances minimales. La chaîne APK et les N1 sous Maven et JUnit Jupiter restent indépendants du projet Gradle autonome `tests/`. Celui-ci consomme le produit en lecture seule pour les N2 Robolectric et les composants N3 autorisés. Pas de modularisation physique ni de changement de threading imposés par ce registre.

## 6. Statut du registre

Appliquer [DEC-V15-029](../PROJECT_INSTRUCTIONS.md#historique-de-la-dette-technique) à chaque fiche. Conserver les huit lignes après clôture. Mettre à jour le statut et compléter la dernière colonne avec un renvoi aux entrées correspondantes de la section 7.

| Élément | Statut actuel | Historique du traitement et de la clôture |
|---|---|---|
| ARCH-001 | Ouvert — après stratégie de tests | À renseigner |
| ARCH-002 | Ouvert — après stratégie de tests | À renseigner |
| ARCH-003 | Ouvert — après stratégie de tests | À renseigner |
| ARCH-004 | Ouvert — caractérisation puis traitement | À renseigner |
| ARCH-005 | Ouvert — caractérisation puis traitement | À renseigner |
| ARCH-006 | Ouvert — caractérisation puis traitement | À renseigner |
| ARCH-007 | Ouvert — justification puis traitement | À renseigner |
| ARCH-008 | Ouvert — chantier stratégie de tests | À renseigner |

La révision 1.1 versionne le registre et précise la portée des preuves historiques. Aucun traitement de dette n'est engagé. Les huit éléments restent ouverts jusqu'à examen des preuves et validation explicite de chaque clôture par l'utilisateur.

## 7. Historique par élément

La révision 1.2 introduit le suivi permanent des décisions. Ajouter une entrée datée par décision ou étape de traitement, sous l’identifiant concerné. Conserver les entrées précédentes et les constats de la section 3, y compris en cas de décision de ne pas corriger.

| Date et identifiant | Décision et justification | Solution ou motif d’absence de correction | Commit éventuel | Preuves de validation | Risques résiduels | Décision explicite de l’utilisateur et date de clôture |
|---|---|---|---|---|---|---|
