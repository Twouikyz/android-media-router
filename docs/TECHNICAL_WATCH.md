# Media Routeur — Veille technique permanente

## Protocole permanent — DEC-V15-027 et DEC-V15-028

Toutes les tâches sont récurrentes et indépendantes des versions produit. Dès qu’une nouvelle stable pertinente est identifiée, avant une mise à jour envisagée ou un changement technique important, exécuter les vérifications concernées. Tenir ce journal manuellement avec des constats datés, même si la recommandation est de ne rien changer.

Pour **chaque montée de version** du produit, après validation utilisateur et publication vérifiée du tag final précédent, effectuer une revue complète avant les choix techniques et toute implémentation. Recenser toutes les tâches, y compris les futures entrées. Pour chacune, rechercher les stables et évolutions, consulter les sources officielles, comparer au projet, relever possibilités, incompatibilités, dépréciations et risques, peser bénéfices et coûts, recommander une option motivée puis actualiser son journal.

Consigner ici un bilan global par revue avec tag précédent, version envisagée, date, tâches exécutées, conclusions, évolutions proposées et décisions soumises à validation. Le présenter à l’utilisateur avant d’engager les évolutions techniques. Aucune migration automatique. La revue est obligatoire même en cas de maintien de tous les outils.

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

**Statut récurrent.** Appliquer le protocole commun à chaque stable pertinente du SDK ou de l’émulateur et avant tout changement de plateforme.

1. Inventorier versions Android, niveaux majeurs et mineurs, plateformes SDK, Emulator et images par architecture, canal et profil. Vérifier les possibilités constructeur.
2. Comparer les API et permissions du manifeste et des adaptateurs aux références et changements de comportement, tous APK puis selon cible. Vérifier notamment MediaSession, listener, overlay et lancement en arrière-plan.
3. Distinguer disponibilité, compatibilité annoncée, essais locaux et recommandation. Examiner Robolectric, AGP, chaîne APK, minSdk, targetSdk, compileSdk et preuves N2 à N4 requises.
4. Dater et sourcer écarts, risques, bénéfices, coûts, recommandation et actions à arbitrer. Une nouvelle stable ne change pas la référence sans validation.

### Journal Android

14 décembre 2026 — T-055 conserve API 35 comme point de départ. Recontrôler le lancement à froid, l’accès aux sessions et la signature à chaque changement d’image. Le POC ne constitue pas un inventaire des dernières versions.

### 2026-12-14 — Première comparaison documentaire Android

Périmètre des stables pertinentes au 14 décembre, à partir du minimum produit. Les versions mineures étendent le SDK d’un même niveau majeur. Sources évolutives consultées pour cette date. Aucun téléchargement de plateforme, essai supplémentaire ou changement de dépendance. Cette vérification ciblée ne constitue pas un bilan de montée de version.

| Android et plateformes SDK disponibles | Compatibilité documentaire | Preuve locale et recommandation |
|---|---|---|
| [15, API 35](https://developer.android.com/tools/releases/platforms) | Niveau du manifeste et du SDK de compilation actuel | [T-055](FEASIBILITY_V1_5_N3.md) sur AVD, N2 sur SDK simulé 35, recette matérielle distincte. Maintenir comme référence initiale. |
| [16, API 36](https://developer.android.com/about/versions/16/setup-sdk) et [QPR2, SDK 36.1](https://developer.android.com/about/versions/16/qpr2/setup-sdk) | AGP 8.13.2 du projet de tests satisfait le minimum 8.13.0 de 36.1 | Non testés ici. Option intermédiaire pour isoler un changement de comportement. |
| [17, API 37](https://developer.android.com/blog/posts/android-17-is-here), QPR1 37.1 et [QPR2 37.2 publié le 3 décembre](https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp) | [Minimums AGP](https://developer.android.com/build/releases/about-agp) pour compiler respectivement 9.1.1, 9.3.1 et 9.4.0, au-delà de 8.13.2 | Non testés. Étudier en priorité l’exécution du binaire actuel sur 37.2 pour détecter les écarts sans coupler cette évaluation à une migration. |

**Émulation.** [Emulator 37.3.10 stable du 19 novembre](https://developer.android.com/studio/releases/emulator) correspond à T-055 (Pixel 6, Google Play x86_64 révision 9, API 35). Maintenir cette base reproductible. Les [images 64 bits QPR2](https://developer.android.com/about/versions/17/qpr2/get) offrent notamment des profils téléphone, tablette et pliable. Vérifier l’ABI et la révision exacte avant tout futur ajout. Le [profil matériel AVD](https://developer.android.com/studio/run/managing-avds) est distinct de l’image système. Aucune image officielle OxygenOS 15 pour cet AVD identifiée dans les sources examinées. Une image générique ne reproduit pas les politiques OnePlus. N4 reste nécessaire.

**Sessions et autorisations.** Les adaptateurs utilisent [getActiveSessions](https://developer.android.com/reference/android/media/session/MediaSessionManager), avec le composant du listener autorisé. L’accès privilégié du pilote ne remplace pas ce prérequis. L’API 37 ajoute la recherche par package, qui renvoie des tokens et ne dispense pas de contrôler les droits interapplications. La dépréciation des API Session2 ne concerne pas directement la MediaSession classique utilisée. Aucun besoin établi de remplacer les contrôleurs actuels. [Android 15](https://developer.android.com/about/versions/15/behavior-changes-all) masque certains codes à usage unique aux listeners non approuvés. Le routage ne dépend pas de leur lecture. Les [restrictions de profil professionnel](https://developer.android.com/reference/android/service/notification/NotificationListenerService) peuvent empêcher la connexion. Revalider séparément accès accordé, service connecté, [SYSTEM_ALERT_WINDOW](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW) et retour des réglages.

**Lancement.** SpotifyAdapter appelle directement startActivity avec NEW_TASK. Les [règles de lancement en arrière-plan](https://developer.android.com/guide/components/activities/secure-bal) recensent l’autorisation de superposition accordée parmi les exceptions. Le durcissement des envois via IntentSender sur 17 ne décrit pas cet appel direct. Android 16 propose un [diagnostic StrictMode](https://developer.android.com/reference/android/os/StrictMode.VmPolicy.Builder#detectBlockedBackgroundActivityLaunch()). Rejouer le lancement à froid en arrière-plan et vérifier la réception effective, y compris sur référence physique avant livraison.

**Outillage et décision proposée.** [Robolectric](https://github.com/robolectric/robolectric/releases/) annonce le SDK 37 dès 4.17. Le projet utilise 4.18.1 avec une image JVM 35. Aucune preuve locale pour 36/37 ni de fidélité aux versions mineures 37.1/37.2. Le POC N2 ne remplace pas Binder en N3.

Conserver minSdk 35 pour ne pas exclure le OnePlus, targetSdk 35 en attendant l’analyse des changements conditionnés par la cible, et compileSdk 35 faute de besoin d’API nouvelle. La chaîne APK indépendante utilise android.jar 35, avec avertissement D8 historique à réexaminer avant évolution. Une hausse de compileSdk côté tests demanderait de vérifier séparément AGP, wrapper, JDK et Robolectric. Une nouvelle image implique profil, protections et validation de la préparation. Soumettre cette étude avant adaptation. L’API 35 reste révisable.
