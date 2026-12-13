---
name: media-router-test-strategy
description: Appliquer la pyramide de tests Media Routeur, exécuter les TU avant les rapports Codex, gérer les jalons N2 à N4 et vérifier les preuves de non-régression. Utiliser pour toute modification, validation, recette ou livraison du projet.
---

# Stratégie de tests Media Routeur

## Références obligatoires

Lire PROJECT_INSTRUCTIONS.md et TEST_STRATEGY_V1_5.md dans le dépôt (racine ou docs/ selon leur emplacement), ainsi que les spécifications applicables. Le référentiel de stratégie prévaut sur ce résumé opérationnel. Si une référence manque ou si une contradiction existe, signaler le blocage et demander un arbitrage ; ne pas inventer de décision.

## À chaque instruction

1. Identifier le périmètre autorisé, les exigences affectées et les risques de non-régression. Vérifier la faisabilité avant toute nouvelle implémentation.
2. Après chaque modification du code, exécuter tous les N1. Corriger dans le périmètre autorisé et rejouer les N1 après correction. Ne pas masquer les échecs.
3. Effectuer le commit prévu par le workflow du projet et produire le rapport avec les résultats N1 correspondant au code livré. Un commit ne déclenche jamais à lui seul les N2.
4. Inclure dans le rapport : commit, modifications, commandes, total/réussites/échecs/erreurs/ignorés, tests ajoutés/modifiés/supprimés et justification, couverture avant/après et périmètre, anomalies, limitations et conclusion de non-régression. Si aucune modification de code ou mesure indisponible, expliciter le statut et la raison. Ne jamais fabriquer de preuve.
5. Attendre la validation explicite du rapport avant le passage nominal aux N2. Un rapport avec échec N1 non résolu n'est pas validable. Ne pas assimiler la production du rapport ou le commit à son approbation.

## Jalons

| Niveau | Déclencheur nominal | Anticipation selon impact |
|---|---|---|
| N1 — Tests unitaires | Chaque modification du code, avant rapport | Toujours |
| N2 — Tests d'intégration émulés | Après validation du rapport | Interactions entre composants |
| N3 — Tests d'intégration sur émulateur | Fin d'évolution fonctionnelle | Interactions Android |
| N4 — Tests d'intégration réels | Version finale | Impact matériel, notamment Play/Pause ou Garmin |

Signaler les besoins de déclenchement anticipé dans le rapport ; respecter les autorisations matérielles et les jalons de validation. Après réussite des N2, fournir les preuves nécessaires à la validation technique de l'étape. Si une correction est requise, reprendre le cycle. Exécuter cumulativement les niveaux inférieurs et arrêter la progression au premier échec. Hors recette finale, réutiliser les résultats seulement si le code, les dépendances, la configuration et l'environnement concernés sont inchangés.

Pour chaque version finale, exécuter tous les tests applicables N1 à N4 sur la candidate à livrer. Ne pas déclarer la version validée si un test échoue, manque ou reste sans preuve. Play/Pause est bloquant.

## Conception et exécution

- Tester au niveau le moins coûteux fournissant une preuve suffisante. Maximiser les TU, privilégier déterminisme et isolation ; automatiser N1 à N3 et N4 lorsque possible.
- Distinguer couverture du code et couverture des exigences. Ne pas fixer de seuil arbitraire. Ne retirer aucun test du référentiel sans justification et approbation explicite.
- Utiliser Maven pour les dépendances ; ne pas introduire de dépendances de test dans l'APK de production. Suivre SETUP_V1_5.md et vérifier la cible ADB avant toute opération ; ne pas agir sur le téléphone physique hors autorisation.
- Nommer les traces de tests générées et versionnées `testXXX_[variante_]type.txt`, sans variante ni underscore associé lorsqu'elle ne s'applique pas.
- Distinguer faits, hypothèses et propositions. Ne pas acter une proposition sans validation explicite. Signaler les blocages et fournir un livrable exploitable à chaque étape.
