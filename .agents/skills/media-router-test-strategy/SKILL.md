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

Suivre les déclencheurs N1 à N4 et le calendrier du référentiel de stratégie. Signaler les besoins anticipés dans le rapport et respecter les autorisations matérielles. Après réussite des N2, fournir les preuves de validation technique. En cas de correction, reprendre le cycle. Exécuter cumulativement les niveaux inférieurs. Dès le premier échec d’un test obligatoire au jalon en cours, arrêter la progression vers les niveaux suivants selon la stratégie en vigueur. Hors recette finale, réutiliser les résultats seulement si le code, les dépendances, la configuration et l’environnement concernés sont inchangés.

Pour chaque version finale, exécuter tous les tests applicables N1 à N4 sur la candidate à livrer. Tout test obligatoire en échec, manquant ou dépourvu de preuve bloque la validation finale. Play/Pause est bloquant.

## Conception et exécution

- Tester au niveau le moins coûteux fournissant une preuve suffisante. Maximiser les TU, privilégier déterminisme et isolation ; automatiser N1 à N3 et N4 lorsque possible.
- Distinguer couverture du code et couverture des exigences. Appliquer ARB-MAT-012 de la stratégie. Utiliser JaCoCo pour l’analyse, sans seuil numérique ni recherche artificielle de 100 %. Justifier chaque ajout par une propriété fonctionnelle, un risque réduit, une régression prévenue ou un contrat utile. Privilégier les assertions pertinentes et les tests simples, fiables et maintenables. Ne retirer aucun test du référentiel sans justification et approbation explicite.
- Respecter les chaînes indépendantes et l’outillage de chaque niveau définis dans les référentiels. Garder les dépendances de test hors de l’APK de production. Suivre la procédure de reproduction applicable et vérifier la cible ADB avant toute opération autorisée.
- Appliquer la section « Résultats de tests » de `PROJECT_INSTRUCTIONS.md`. Pour toute montée de version, après validation et publication du tag précédent, exécuter et dater toute la veille selon `docs/TECHNICAL_WATCH.md`. Soumettre le bilan avant les choix techniques et l’implémentation (DEC-V15-027 et DEC-V15-028).
- Distinguer faits, hypothèses et propositions. Consigner les décisions permanentes validées dans leurs référentiels. Signaler les blocages et fournir un livrable exploitable à chaque étape.

## Contrôle des preuves

- DEC-V15-024 — Faire primer la fiabilité sur la vitesse. Refuser toute optimisation qui fragilise préparation, vérifications, indépendance ou détection des erreurs.
- DEC-V15-025 — Justifier séparément attentes positives, fenêtres négatives et plafonds de sécurité selon les spécifications, délais métier, traitements asynchrones, IPC, charge et propriété visée. Observer les événements. Borner les conclusions négatives et distinguer incident technique et échec fonctionnel.
- DEC-V15-026 — Vérifier l’état initial et l’indépendance d’ordre. Réinitialiser les ressources de test autorisées si nécessaire, sans toucher au matériel physique. Conserver seulement les états requis par le scénario, notamment cache et restauration.
- Séparer prérequis du routage et tests de réaction aux autorisations manquantes. Conserver les preuves critiques sur le matériel de référence évolutif. Documenter sans affaiblir les assertions toute incompatibilité constatée exclusivement sur des environnements Android optionnels et la soumettre à l’arbitrage de l’utilisateur. Elle ne bloque pas automatiquement la livraison. Cette exception ne couvre jamais un défaut affectant le matériel de référence ni une régression fonctionnelle avérée du produit. Toute adaptation de compatibilité supplémentaire exige une étude et une validation préalable de l’utilisateur.
