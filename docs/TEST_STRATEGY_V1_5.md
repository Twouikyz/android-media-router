# Media Routeur — Stratégie de tests V1.5

Révision 1.3 — 14 décembre 2026

## 1. Périmètre et références

Cette stratégie formalise les décisions de test de la V1.5. Les règles permanentes du dépôt et le workflow Git relèvent de [PROJECT_INSTRUCTIONS.md](../PROJECT_INSTRUCTIONS.md). Les spécifications V0 et V1 restent applicables. Les audits d’environnement et de tests et [la procédure de reproduction](SETUP_V1_5.md) constituent le point de départ technique. La V1.0 reste la référence de non-régression. Sa recette manuelle reste ouverte et Play/Pause demeure bloquant.

## 2. Pyramide de tests

Tester au niveau le moins coûteux offrant une preuve suffisante. Maximiser les TU et l'automatisation ; réduire le nombre, la durée et la fréquence des tests matériels sans sacrifier la couverture fonctionnelle. Les niveaux supérieurs complètent les niveaux inférieurs ; une redondance justifiée est admise pour les comportements critiques.

| Niveau | Désignation | Environnement | Déclencheur systématique | Déclencheur anticipé selon impact |
|---|---|---|---|---|
| N1 | Tests unitaires (TU) | JVM, Maven et JUnit Jupiter | Chaque modification du code, avant le rapport Codex | Toujours |
| N2 | Tests d'intégration émulés | JVM, Gradle et Robolectric avec JUnit 4 temporairement | Après validation du rapport Codex | Interaction entre composants modifiée |
| N3 | Tests d'intégration sur émulateur | Android Emulator | Fin d'évolution fonctionnelle | Interaction avec Android modifiée |
| N4 | Tests d'intégration réels | Téléphone, Garmin, périphériques physiques | Version finale | Impact matériel potentiel, notamment Play/Pause ou Garmin |

Le terme « réel » est réservé au matériel physique. N2 désigne ici les intégrations simulées sur JVM ; N3 exécute Android sur un émulateur. N4 peut aussi comporter des tests automatisés.

## 3. Cycle de travail et validation

1. Codex reçoit les instructions, réalise les modifications autorisées et exécute tous les N1 après chaque modification du code. Après correction, rejouer les N1 sur l'état résultant.
2. Codex suit le workflow Git du projet et rend compte des résultats N1 correspondant à l’état livré. Le commit et le push ne déclenchent pas les N2.
3. Le rapport est analysé et soumis à validation explicite. Un rapport refusé entraîne des corrections ; un échec N1 non résolu interdit sa validation.
4. Après validation du rapport, exécuter les N2. La validation technique de l'étape exige leur réussite. Si une correction de code est nécessaire, reprendre le cycle N1 et rapport.
5. En fin d'évolution fonctionnelle, exécuter N1 à N3 et vérifier leurs résultats avant validation de l'évolution.
6. Pour chaque version finale, exécuter exhaustivement N1 à N4 sur la version candidate à livrer. Aucun test applicable du référentiel ne peut être omis. Toute défaillance ou absence de preuve empêche la validation finale.

Les déclencheurs anticipés complètent les jalons nominaux. Ils ne dispensent pas du rapport ni de sa validation. Les niveaux sont cumulatifs ; arrêter la progression au premier niveau en échec. Hors recette finale, les résultats déjà obtenus peuvent être réutilisés si le code, les dépendances, la configuration et l'environnement concernés sont inchangés. La recette finale exige une exécution exhaustive propre à la candidate.

## 4. Rapport Codex

Pour chaque instruction, indiquer les modifications, le commit, la branche, le résultat du push, les décisions et les limites. La section N1 contient :

- commandes exécutées et périmètre testé ;
- nombre total de tests, réussites, échecs, erreurs et ignorés ;
- tests ajoutés, modifiés ou supprimés et justification ;
- couverture avant et après modification, avec périmètre et exclusions ;
- anomalies, limitations et conclusion de non-régression.

Ne jamais présenter un test non exécuté comme réussi. Si aucune modification de code n'a eu lieu, indiquer explicitement les niveaux exécutés ou non et leur justification. Si une mesure est indisponible, l’indiquer. Pour les traces versionnées, appliquer la section « Résultats de tests » de `PROJECT_INSTRUCTIONS.md`.

## 5. Conception et suivi

Privilégier les tests déterministes, isolés, reproductibles et indépendants de leur ordre. Associer si possible chaque correction de bug à un test automatisé. Rendre N1 à N3 exécutables sans intervention humaine ; automatiser N4 lorsque possible. Un test matériel ne peut être retiré du référentiel qu'après justification de la preuve de remplacement et validation explicite.

Suivre couverture lignes/branches/méthodes, couverture des exigences, scénarios automatisés, nombre de tests matériels, manipulations humaines et durées par niveau et de recette complète. Ajuster les fréquences intermédiaires selon les coûts mesurés après approbation.

**ARB-MAT-012 — Décision utilisateur confirmée à la clôture du lot 2.** La couverture de code sert à l’analyse. Aucun seuil numérique n’est imposé. Ne pas rechercher artificiellement 100 %. Chaque test supplémentaire doit améliorer la couverture fonctionnelle, réduire un risque, prévenir une régression ou vérifier un contrat utile. Privilégier la pertinence des assertions, la simplicité, la fiabilité et la maintenabilité. Les portions N1 non couvertes ne justifient pas à elles seules une campagne supplémentaire.

### DEC-V15-024 — Fiabilité avant performance

La durée est secondaire. Ne raccourcir ni préparation, ni vérifications, ni délais ou observations pour gagner du temps au risque de faux positifs, faux négatifs, intermittences, preuves incomplètes ou dépendances entre scénarios. Vérifier que toute optimisation conserve la qualité de preuve.

### DEC-V15-025 — Délais et diagnostic

Dimensionner chaque durée selon la propriété vérifiée, les spécifications et délais métier, les traitements asynchrones, les communications interprocessus et les variations raisonnables de charge. Favoriser les événements et les conditions observables.

| Mécanisme | Règle de conclusion |
|---|---|
| Attente positive | Attendre l’événement attendu jusqu’à son échéance justifiée. |
| Fenêtre négative | Surveiller pendant toute la période où l’événement interdit pourrait survenir. Ne jamais l’abréger arbitrairement. Une seconde sans doublon dans T-055 ne prouve rien au-delà. |
| Plafond de sécurité | Borner une opération bloquée. Un dépassement impose un diagnostic du banc, des prérequis et du produit avant attribution. |

Distinguer échec fonctionnel, incident technique et preuve insuffisante. Une absence d’événement sur une fenêtre insuffisante reste inconclusive.

### DEC-V15-026 — État initial

Établir et vérifier les préconditions de chaque scénario. Selon les besoins, réinitialiser les états applicatifs ou sessions, vider les caches, effacer les données applicatives de test, redémarrer les applications ou processus, ou réinitialiser l’émulateur. Limiter ces opérations aux ressources de test autorisées, après contrôle de la cible. Aucune opération N3 sur matériel physique.

Ne pas partager d’état par gain de temps. Préserver les données utiles pendant un scénario de persistance, cache ou restauration. Rendre les scénarios indépendants de leur ordre autant que possible et documenter les dépendances résiduelles.

## 6. État des preuves et limites

La preuve de référence N1 comprend 50 TU réussis et la mesure JaCoCo du périmètre JVM. Pour N2, cinq expériences de faisabilité ont été rejouées après regroupement. La suite N2 définitive reste à définir et à autoriser. Avant T-055, N3 disposait d’un AVD API 35 et d’un smoke test d’instrumentation réussi sans preuve de routage. T-055 a ensuite démontré le routage sur deux passages dans un même démarrage API 35. Ces résultats complètent les simulations Robolectric sans valider une suite définitive ni la compatibilité constructeur. N4 reste partiellement couvert par la recette historique et l’usage quotidien. La coexistence téléphone/AVD reste à vérifier. [Audit des tests](AUDIT_V1_5_TESTS.md) · [Regroupement et résultats](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md)

L’installation des outils de développement et de test nécessaires est autorisée dans les limites fixées par l’utilisateur. Les dépendances de test restent hors de l’APK de production. Les choix relatifs à la fixture MediaSession, au simulateur N3 et aux frameworks complémentaires restent à valider. OxygenOS et la Garmin nécessitent des preuves matérielles pour les comportements qui en dépendent.

## 7. Gouvernance

Le skill applique ce référentiel et les règles permanentes du projet. Les décisions suivantes consolident les arbitrages intervenus depuis le début de la V1.5 :

| Décision | Portée actuelle |
|---|---|
| DEC-V15-001 | Pour les scénarios fonctionnels hors matériel physique, considérer l’accès aux MediaSession comme acquis. Les essais spécifiques aux autorisations gardent leurs propres preuves. |
| DEC-V15-002 | Le projet de tests consomme le produit de façon indépendante. L’organisation en dépôt voisin a servi au POC. Le regroupement réalisé conserve cette indépendance de compilation et place les deux projets dans un dépôt Git unique. |
| DEC-V15-003 | JUnit 4 est accepté temporairement pour Robolectric. Les N1 restent sous Maven et JUnit Jupiter. La [veille permanente](TECHNICAL_WATCH.md) suit les possibilités de migration. |
| DEC-V15-004 | Gradle est autorisé dans le projet de tests. La chaîne APK et les N1 restent en place. Robolectric est retenu pour les N2 dans le cadre de la pyramide définie ci-dessus. |
| DEC-V15-005 | Les instructions et les skills communs ont une source unique à la racine Git. Les compléments de test restent propres à `tests/`. |
| DEC-V15-006 | L’exécution du POC Robolectric a été autorisée pour établir la faisabilité. Cette autorisation ne déclenche pas la mise en œuvre de la suite N2 définitive. |
| Dette V1.5 | Conserver les [constats de l’audit](AUDIT_V1_5_ARCHITECTURE.md#registre-des-écarts-et-observations) et les huit éléments ouverts du [registre](TECHNICAL_DEBT_V1_5.md). Chaque correction requiert son approbation propre. |

### Simulation multimédia validée

Le 14 décembre 2026, l’utilisateur a validé la [synthèse de l’étape 03](FEASIBILITY_V1_5_MEDIA_SIMULATION.md) sur le périmètre démontré. Les décisions suivantes complètent DEC-V15-002 à 006.

- **C en N2.** Conserver Robolectric, le runner JUnit 4 temporaire et le suivi VEILLE-JUNIT-001 dans la [veille technique](TECHNICAL_WATCH.md). Réserver les preuves de livraison effective des commandes aux niveaux capables de les observer.
- **A en N3.** Réserver le simulateur `com.spotify.music` à un émulateur isolé sans Spotify réel. Utiliser le véritable APK de production non instrumenté. Seul le pilote indépendant s’auto-instrumente. Conserver ADB pour l’orchestration et le couple `MediaController.sendCommand` et `ResultReceiver` pour le contrôle du simulateur. Tout service de contrôle supplémentaire exige une nécessité démontrée.
- **Alternatives.** B (package distinct) reste en réserve. D (Spotify réel sur émulateur) est un complément facultatif hors du socle obligatoire. Les preuves physiques N4 restent requises.
- **Environnement et produit.** Android 15/API 35 constitue le profil N3 initial, révisable selon la veille et les validations applicables. Préserver l’indépendance des chaînes APK, Maven N1 et Gradle N2/N3. Toute modification du produit destinée à faciliter les tests exige une nécessité démontrée, une étude préalable et la validation de l’utilisateur.

Les [limites de l’étude](FEASIBILITY_V1_5_MEDIA_SIMULATION.md#6-limites-classées-par-impact) sont acceptées pour la clôture uniquement. Appliquer DEC-V15-024 à 026 lors de la conception des suites, en particulier pour les délais, l’isolation des états et caches et la stabilité des répétitions. La fiabilité prime sur la durée. Préserver le matériel physique sans présumer la coexistence téléphone/AVD. Les lacunes fonctionnelles, la portabilité et les preuves N4 restent à couvrir selon leur périmètre.

### Séquencement de la V1.5

1. Étude de faisabilité de la simulation multimédia terminée et validée par l’utilisateur.
2. Construire la matrice exhaustive des exigences V0/V1 et des preuves N1 à N4. Attendre une instruction distincte avant toute préparation ou conception de `docs/TEST_COVERAGE_MATRIX_V1_5.md`.
3. Mettre en place et valider les suites définitives. Le détail des scénarios, les éventuels objectifs chiffrés et les choix complémentaires restent à arbitrer.
4. Traiter la dette technique V1.5.
5. Exécuter la recette finale exhaustive N1 à N4 sur la candidate.
6. Obtenir la validation explicite de l’utilisateur pour la version finale.
7. Créer le tag Git final sur le commit validé, le publier et vérifier la référence distante.

## Référence matérielle et portabilité N3

Le OnePlus sous OxygenOS 15 et les périphériques de l’utilisateur constituent la référence actuelle, révisable en cas de changement de matériel. Sa compatibilité bloque la livraison finale. L’émulation exacte reste facultative. L’automatisation réduit la recette manuelle et N4 conserve tout comportement critique insuffisamment reproduit. Aucun scénario supprimé.

Découpler les scénarios N3 du profil Android pour faire apparaître les incompatibilités. Hors référence, documenter chaque écart sans affaiblir les assertions. Compatibilité et correction facultatives, étude et arbitrage utilisateur avant toute adaptation ou refactorisation de compatibilité.

| Preuve à maintenir ou compléter | Niveau privilégié | Limite |
|---|---|---|
| Règles V0/V1, conversion Pause, états dégradés, délais, cache | N1 | Ports simulés |
| Menu, détection et signalement des prérequis manquants, état opérationnel, Intent de réglages, actualisation onResume et reprise | N1 logique, N2 interface et cycle | Compléter par N3 pour connexion effective du listener et reprise système |
| Découverte, Binder, commandes, trio, lancement en arrière-plan, changement de token | N3, [T-055](FEASIBILITY_V1_5_N3.md) | POC distinct de la suite définitive |
| Sélection native Garmin Connect, Fenix E, casque Bluetooth, Spotify réel, Play/Pause, affichage, veille, restrictions OEM et survie du relais | N4 sur référence en vigueur | Bloquant même si AVD vert |

Accès sessions, notifications du relais et SYSTEM_ALERT_WINDOW sont des prérequis du routage. Tester les réactions du produit, sans requalifier le mécanisme des permissions Android. L’autorisation ponctuelle T-055 ne change aucun jalon.
