# Media Routeur — Stratégie de tests V1.5

Révision 1.0 — 13 décembre 2026

## 1. Périmètre et références

Cette stratégie formalise les décisions validées pour la V1.5. Elle complète, sans les modifier, PROJECT_INSTRUCTIONS.md, SPECIFICATIONS.md et SPECIFICATIONS_V1.md. Les audits AUDIT_V1_5_ENVIRONMENT.md, AUDIT_V1_5_TESTS.md et SETUP_V1_5.md constituent le point de départ technique. La V1.0 reste la référence de non-régression ; sa recette manuelle reste ouverte. Play/Pause demeure un critère bloquant.

## 2. Pyramide de tests

Tester au niveau le moins coûteux offrant une preuve suffisante. Maximiser les TU et l'automatisation ; réduire le nombre, la durée et la fréquence des tests matériels sans sacrifier la couverture fonctionnelle. Les niveaux supérieurs complètent les niveaux inférieurs ; une redondance justifiée est admise pour les comportements critiques.

| Niveau | Désignation | Environnement | Déclencheur systématique | Déclencheur anticipé selon impact |
|---|---|---|---|---|
| N1 | Tests unitaires (TU) | JVM, JUnit | Chaque modification du code, avant le rapport Codex | Toujours |
| N2 | Tests d'intégration émulés | JVM, framework tel que Robolectric | Après validation du rapport Codex | Interaction entre composants modifiée |
| N3 | Tests d'intégration sur émulateur | Android Emulator | Fin d'évolution fonctionnelle | Interaction avec Android modifiée |
| N4 | Tests d'intégration réels | Téléphone, Garmin, périphériques physiques | Version finale | Impact matériel potentiel, notamment Play/Pause ou Garmin |

Le terme « réel » est réservé au matériel physique. N2 désigne ici les intégrations simulées sur JVM ; N3 exécute Android sur un émulateur. N4 peut aussi comporter des tests automatisés.

## 3. Cycle de travail et validation

1. Codex reçoit les instructions, réalise les modifications autorisées et exécute tous les N1 après chaque modification du code. Après correction, rejouer les N1 sur l'état résultant.
2. Codex effectue son commit et génère son rapport, qui contient les résultats N1 correspondant à l'état livré. Le commit ne déclenche pas les N2.
3. Le rapport est analysé et soumis à validation explicite. Un rapport refusé entraîne des corrections ; un échec N1 non résolu interdit sa validation.
4. Après validation du rapport, exécuter les N2. La validation technique de l'étape exige leur réussite. Si une correction de code est nécessaire, reprendre le cycle N1 et rapport.
5. En fin d'évolution fonctionnelle, exécuter N1 à N3 et vérifier leurs résultats avant validation de l'évolution.
6. Pour chaque version finale, exécuter exhaustivement N1 à N4 sur la version candidate à livrer. Aucun test applicable du référentiel ne peut être omis. Toute défaillance ou absence de preuve empêche la validation finale.

Les déclencheurs anticipés complètent les jalons nominaux. Ils ne dispensent pas du rapport ni de sa validation. Les niveaux sont cumulatifs ; arrêter la progression au premier niveau en échec. Hors recette finale, les résultats déjà obtenus peuvent être réutilisés si le code, les dépendances, la configuration et l'environnement concernés sont inchangés. La recette finale exige une exécution exhaustive propre à la candidate.

## 4. Rapport Codex

Pour chaque instruction, indiquer les modifications, le commit, les décisions et les limites. La section N1 contient :

- commandes exécutées et périmètre testé ;
- nombre total de tests, réussites, échecs, erreurs et ignorés ;
- tests ajoutés, modifiés ou supprimés et justification ;
- couverture avant et après modification, avec périmètre et exclusions ;
- anomalies, limitations et conclusion de non-régression.

Ne jamais présenter un test non exécuté comme réussi. Si aucune modification de code n'a eu lieu, indiquer explicitement le statut N1 et la raison d'une éventuelle non-exécution. Si une mesure est indisponible, l'indiquer sans inventer de résultat. Les traces de tests générées et versionnées suivent testXXX_[variante_]type.txt (variante et underscore omis si non applicables).

## 5. Conception et suivi

Privilégier les tests déterministes, isolés, reproductibles et indépendants de leur ordre. Associer si possible chaque correction de bug à un test automatisé. Rendre N1 à N3 exécutables sans intervention humaine ; automatiser N4 lorsque possible. Un test matériel ne peut être retiré du référentiel qu'après justification de la preuve de remplacement et validation explicite.

Suivre couverture lignes/branches/méthodes, couverture des exigences, scénarios automatisés, nombre de tests matériels, manipulations humaines et durées par niveau et de recette complète. Ajuster les fréquences intermédiaires selon les coûts mesurés après approbation ; aucun seuil numérique de couverture n'est fixé à ce stade.

## 6. État initial et limites

Selon les audits du 13 décembre 2026 : 50 TU réussis ; JaCoCo mesure 459/500 lignes (91,8 %), 247/301 branches (82,1 %) et 78/81 méthodes (96,3 %) sur le seul périmètre JVM compilé. Ces chiffres ne représentent pas toute l'application. N2 non implémenté ; N3 dispose d'un AVD API 35 et d'un smoke test d'instrumentation réussi, sans preuve de routage. N4 reste partiellement couvert par la recette historique et l'usage quotidien. La coexistence téléphone/AVD n'a pas été vérifiée.

Conserver Maven pour les dépendances et la chaîne APK existante tant qu'aucune évolution n'est approuvée. L'installation des outils nécessaires est autorisée ; éviter les dépendances inutiles dans l'APK de production. Les frameworks complémentaires et la fixture MediaSession restent à valider en faisabilité. L'AVD ne remplace ni OxygenOS ni la Garmin physique.

## 7. Gouvernance

Le présent document est le référentiel de stratégie ; le skill agent en applique les règles. Les propositions ne deviennent des décisions qu'après approbation explicite de l'utilisateur. Ne pas modifier une décision validée sans justification et approbation. Les objectifs chiffrés, la matrice détaillée exigences/tests et les choix techniques complémentaires restent à définir. Produire un livrable exploitable à chaque étape.
