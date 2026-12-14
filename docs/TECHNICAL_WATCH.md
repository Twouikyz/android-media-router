# Media Routeur — Veille technique permanente

## VEILLE-JUNIT-001 — Robolectric et JUnit

**Statut : récurrent.** Examiner chaque nouvelle version stable de Robolectric identifiée, ainsi qu’avant une mise à jour envisagée ou une évolution importante de l’environnement de tests. Une migration de JUnit ne clôt pas cette veille.

Pour chaque vérification :

- Examiner la compatibilité officiellement documentée avec JUnit Jupiter ou une version supérieure, ainsi qu’avec Gradle, IntelliJ, JaCoCo, le JDK et les API Android utilisés.
- Relever les évolutions utiles au projet, les nouvelles capacités de simulation Android et les limites ou régressions signalées. Distinguer les notes de version des résultats effectivement reproduits dans Media Routeur.
- Évaluer l’intérêt et le coût d’une migration, notamment le runner, le cycle des tests, les rapports et la conservation des preuves existantes.
- Ajouter une entrée datée avec la version examinée, les sources, les conclusions et les actions proposées. Toute mise à jour ou migration de dépendances requiert une validation utilisateur.

### Journal

| Date (ISO) | Robolectric examiné | Conclusions | Actions proposées |
|---|---|---|---|
| 2026-12-13 | 4.18.1, dernière stable affichée et déjà utilisée dans le POC | Le guide officiel présente JUnit 4.13.2 avec `RobolectricTestRunner`. La compatibilité officielle avec Jupiter n’a pas été établie dans les sources consultées. Les notes de version signalent des corrections sur le temps simulé et des améliorations du simulateur, dont la liaison de services de l’application sur option. Les limites de transport média observées par le POC restent la preuve locale. [Guide Robolectric](https://robolectric.org/getting-started/) · [Notes 4.18.1](https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1) · [POC](FEASIBILITY_V1_5_ROBOLECTRIC.md) | Conserver la configuration actuelle. Réévaluer lors de la prochaine stable, en commençant par la compatibilité du runner et la conservation des preuves. Le coût d’adaptation reste à chiffrer quand une voie officiellement prise en charge sera identifiée. |

## VEILLE-ANDROID-001 — SDK et compatibilité Android

Tâche permanente à chaque version stable du SDK et avant tout changement de plateforme. Inventorier versions stables, dépréciations et évolutions des API utilisées, restrictions de lancement d’activité en arrière-plan, autorisations, prise en charge Robolectric, images système et solutions d’émulation. Évaluer les conséquences sur minSdk, targetSdk et compileSdk, les preuves N2/N3 et la recette matérielle. Consigner sources, écarts et proposition. Aucune montée automatique sans étude et validation.

14 décembre 2026 — T-055 conserve API 35 comme point de départ. Recontrôler le lancement à froid, l’accès aux sessions et la signature à chaque changement d’image. Le POC ne constitue pas un inventaire des dernières versions.
