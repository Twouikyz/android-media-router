---
name: media-router-test-strategy
description: Appliquer la pyramide de tests Media Routeur, exécuter les TU avant les rapports Codex, gérer les jalons N2 à N4 et vérifier les preuves de non-régression. Utiliser pour toute modification, validation, recette ou livraison du projet.
---

# Stratégie de tests Media Routeur

## Références obligatoires

Lire `PROJECT_INSTRUCTIONS.md`, le référentiel de stratégie applicable dans `docs/` (`TEST_STRATEGY_V1_5.md` pour la V1.5) et les spécifications concernées. Le workflow Git relève de `PROJECT_INSTRUCTIONS.md` et les niveaux de test relèvent du référentiel de stratégie. Si une référence manque ou si une contradiction existe, signaler le blocage et demander un arbitrage.

## À chaque instruction

1. Identifier le périmètre autorisé, les exigences affectées et les risques de non-régression. Vérifier la faisabilité avant toute nouvelle implémentation.
2. Après chaque modification du code, exécuter tous les N1. Corriger dans le périmètre autorisé et rejouer les N1 après correction. Ne pas masquer les échecs.
3. Pour les modifications versionnées, appliquer le workflow Git après vérification : commit, push GitHub, vérification distante, rapport et attente de validation. Appliquer le jalon de publication du tag après validation de chaque version finale.
4. Indiquer dans le rapport le commit, la branche, le résultat du push, les modifications et les preuves. Donner les commandes, les totaux de tests, la couverture avant et après avec son périmètre, les tests modifiés et leur justification, les anomalies et les limites. Justifier tout niveau non exécuté ou toute mesure indisponible.
5. Attendre la validation explicite du rapport avant le passage nominal aux N2. Un échec N1 non résolu interdit la validation. Le push et le tag sont des opérations Git distinctes de la validation utilisateur.

## Jalons

Suivre les déclencheurs N1 à N4 et le calendrier du référentiel de stratégie. Signaler les besoins anticipés dans le rapport et respecter les autorisations matérielles. Après réussite des N2, fournir les preuves de validation technique. En cas de correction, reprendre le cycle. Exécuter cumulativement les niveaux inférieurs et arrêter la progression au premier échec. Hors recette finale, réutiliser les résultats seulement si le code, les dépendances, la configuration et l’environnement concernés sont inchangés.

Pour chaque version finale, exécuter tous les tests applicables N1 à N4 sur la candidate à livrer. Ne pas déclarer la version validée si un test échoue, manque ou reste sans preuve. Play/Pause est bloquant.

## Conception et exécution

- Tester au niveau le moins coûteux fournissant une preuve suffisante. Maximiser les TU, privilégier déterminisme et isolation ; automatiser N1 à N3 et N4 lorsque possible.
- Distinguer couverture du code et couverture des exigences. Ne pas fixer de seuil arbitraire. Ne retirer aucun test du référentiel sans justification et approbation explicite.
- Respecter les chaînes indépendantes et l’outillage de chaque niveau définis dans les référentiels. Garder les dépendances de test hors de l’APK de production. Suivre la procédure de reproduction applicable et vérifier la cible ADB avant toute opération autorisée.
- Appliquer la convention des traces versionnées dans `AGENTS.md`. Reporter les vérifications récurrentes dans `docs/TECHNICAL_WATCH.md`.
- Distinguer faits, hypothèses et propositions. Consigner les décisions permanentes validées dans leurs référentiels. Signaler les blocages et fournir un livrable exploitable à chaque étape.
