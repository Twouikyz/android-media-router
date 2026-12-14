# Media Routeur V1.5 — POC de faisabilité Robolectric N2

Ce rapport décrit l’organisation historique du POC indépendant. Pour l’organisation actuelle et les commandes de reproduction, consulter le [rapport d’intégration](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md) et la [procédure](SETUP_V1_5.md#projet-autonome-n2).

## Conclusion

Robolectric exécute des composants Android de Media Routeur dans une JVM JDK 21 avec Android 15/API 35. Cinq expériences passent, dont une exécution hors connexion dans l’ordre inverse. Les assertions portent sur le code produit et ses ressources. Les Shadows suffisent pour la découverte des sessions, les callbacks contrôlés et le temps logique. La propagation d’une commande jusqu’au callback d’une MediaSession, le nombre exact d’appels au transport et l’ordre réel des appels restent sans preuve avec les Shadows standards utilisés.

À la clôture de l’[étape 03](FEASIBILITY_V1_5_MEDIA_SIMULATION.md), l’utilisateur a confirmé Robolectric en N2 et le maintien temporaire du runner JUnit 4. La suite N2 définitive et la recette restent à valider. Play/Pause et FAI-V1-006 demeurent bloquants pour toute évolution du produit. Le registre ARCH-001 à ARCH-008 reste ouvert. [Architecture](ARCHITECTURE.md) · [Audit architectural](AUDIT_V1_5_ARCHITECTURE.md) · [Dette technique](TECHNICAL_DEBT_V1_5.md)

## Références Git et périmètre

- Produit testé, `android-media-router` à `da93fa9e09194c43027bcd319af738e20b3b2808`. Référence V1.0 de non-régression à `f1aa06a`. Le diff entre les deux sur `app/` est vide.
- Dépôt POC, `../android-media-router-tests`, commit `e550a33e8898a92a64c2bcbe1a1471152c47f92d`. Le module `n2`, son wrapper, cinq tests, les preuves et les instructions de reproduction constituent le livrable de ce dépôt.
- Le skill `media-router-test-strategy` et les instructions en vigueur dans l’arbre de travail ont été appliqués. La dérogation Gradle est limitée au POC selon DEC-V15-004. DEC-V15-001 permet de tenir l’autorisation d’accès pour acquise dans les cas fonctionnels de cette expérience.
- Les fichiers préexistants hors commit, dont le skill, `AGENTS.md`, `PROJECT_INSTRUCTIONS.md`, le référentiel de stratégie et le registre de dette ont été consultés puis préservés. Les contrôles Git portent sur `app/` et `tools/`.

[AGENTS](../AGENTS.md) · [Instructions](../PROJECT_INSTRUCTIONS.md) · [Stratégie V1.5](TEST_STRATEGY_V1_5.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1](SPECIFICATIONS_V1.md)

## Assemblage du projet de tests

Le dépôt voisin possède son propre historique Git et un seul module `n2`. Le plugin Android de ce module lit `app/src`, `app/AndroidManifest.xml`, `app/res` et `app/assets` directement dans le checkout produit. Les classes et les ressources transformées sont générées dans le dépôt de tests. Une classe de test dans le package `com.androidmediarouter.app.infra` accède à `AndroidPlayback` avec sa visibilité existante. Le smoke test N3 et le POM N1 n’entrent pas dans cet assemblage. Aucune copie des sources, publication Maven intermédiaire ou modification du graphe côté produit.

Cette option rend le manifeste et les ressources accessibles à Robolectric, et le test vérifie l’instance réelle de `RelayApplication` et le libellé `Media Routeur`. Une configuration Java seule avec les stubs Android éviterait AGP pour un test de conversion isolé, avec davantage de raccordement pour le manifeste, les ressources et les AAR AndroidX. Consommer l’APK signé impliquerait de gérer DEX et ressources et de trouver une autre source de bytecode JVM pour la couverture. Le source set externe est le mécanisme retenu pour cette expérience. Un checkout différent peut être désigné par `-PproductDir`. Enregistrer son commit et vérifier l’absence de modifications dans `app/` avant chaque preuve.

| Outil | Version et justification |
|---|---|
| JDK / SDK Android | OpenJDK 21.0.2+13-58 existant, SDK API 35 et Build Tools 35.0.0. Compilation Java 8 dans ce module pour rester alignée sur le produit. |
| Wrapper Gradle | 8.14.4, exécutable avec Java 21 et supérieur au minimum Gradle 8.13 requis par AGP. La distribution officielle et le JAR du wrapper ont été contrôlés par SHA-256. |
| Android Gradle Plugin | 8.13.2 dans le seul module N2. Fusion du manifeste, ressources Android, configuration JVM et extraction des AAR. Son niveau Android pris en charge inclut API 35. |
| Robolectric | 4.18.1, dernière publication stable vérifiée lors du POC. La table de compatibilité inclut API 35. L’artefact SDK effectivement demandé est `android-all-instrumented:15-robolectric-14663667-2-i7`. |
| JUnit | 4.13.2 pour le runner Robolectric. Les N1 restent sous Jupiter. `VEILLE-JUNIT-001` est ouverte dans le README du POC. |
| AndroidX | `android.useAndroidX=true` dans le POC. Seuls monitor 1.8.0 et espresso-idling-resource 3.7.0 sont tirés transitivement par Robolectric. Aucun runner instrumenté ou framework de mocks ajouté. |
| JaCoCo | 0.8.13 dans le module de tests, instrumentation limitée aux classes de production du package applicatif et rapport N2 séparé. |

[Robolectric 4.18.1](https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1) · [Compatibilité Robolectric](https://robolectric.org/compatibility_table/) · [Gradle et Java](https://docs.gradle.org/current/userguide/compatibility.html) · [AGP 8.13](https://developer.android.com/build/releases/agp-8-13-0-release-notes) · [Condensats Gradle](https://gradle.org/release-checksums/)

## Mutualisation des instructions et des skills

Le dépôt de production demeure la source canonique du skill et des règles communes. Dans le dépôt de tests, une jonction Windows locale `.agents/skills/media-router-test-strategy` pointe sur le répertoire canonique voisin. Le README donne la commande PowerShell de création. La jonction est ignorée dans Git. Après clonage ou déplacement des dépôts, elle doit être créée ou recréée avant ouverture d’un contexte Codex dans le dépôt de tests. Les instructions propres au POC restent dans son `AGENTS.md` et demandent de lire les instructions et les références canoniques.

Vérification effective avec le Codex de l’IDE (`codex-cli 0.177.4`). Le serveur local a reçu `skills/list` avec `cwds` contenant uniquement le projet de tests et `forceReload: true`. La réponse contient `media-router-test-strategy`, `scope: repo`, `enabled: true`, et le chemin canonique `android-media-router/.agents/skills/media-router-test-strategy/SKILL.md`. Les deux chemins donnent le même SHA-256. Une référence dans un document seul ne réalise pas cette découverte. Une copie synchronisée perdrait le lien immédiat avec l’unique source, et un lien symbolique versionné sous Git dépendrait du mode de checkout Windows. La jonction est locale, compatible avec les clones indépendants, et hors des entrées Gradle. [Découverte des skills](https://developers.openai.com/codex/skills)

## Expériences et statuts

| Point | Statut | Preuves et limites |
|---|---|---|
| F05.1 · Environnement | **Faisabilité démontrée** | Résolution et compilation via wrapper PowerShell. Le test démarre la vraie `RelayApplication`, charge une chaîne Android et vérifie `Build.VERSION.SDK_INT=35` et JVM 21. Le Tooling API Gradle a exposé le modèle `IdeaProject`, les modules `android-media-router-tests`, `n2`, ainsi que `:n2:testDebugUnitTest`. L’import et l’exécution depuis l’interface d’IntelliJ n’ont pas été exercés. |
| F05.2 · Consommation | **Faisabilité démontrée** | Manifest, ressources et assets remontent depuis les chemins externes. Le vrai `AndroidPlayback` convertit lecture, capacités Pause/Suivant, position et horodatage, puis réémet les actions. Inconnu et Buffering vérifiés, dont masquage de l’action skip quand l’état est instable. |
| F05.3 · Découverte | **Faisabilité démontrée** | Les vrais `SpotifyAdapter` et `SpotifyMetadataSource` sont exercés sur vide, autre package, une session Spotify, deux sessions, disparition et remplacement. Identités et séquence de notifications des deux abonnements vérifiées. `ShadowMediaSessionManager.addController/clearControllers` appelle les listeners de liste de manière synchrone et ignore le Handler et le composant d’autorisation dans ce chemin. Le retrait individuel n’est pas offert par l’API du Shadow évalué. Le remplacement est obtenu par effacement puis ajout. |
| F05.4 · Commandes et callbacks | **Faisabilité partiellement démontrée** | Les quatre commandes envoyées par le vrai `SpotifyAdapter` sont observées l’une après l’autre via `getLastPerformedAction()`. Cette dernière valeur ne permet d’établir ni un nombre exact d’appels, ni un historique interne d’ordre ou d’absence de doublon. Le `MediaSession.Callback` installé sur la vraie classe Android a reçu zéro commande après drainage du looper. Les notifications d’état, de métadonnées et de destruction sont déclenchées explicitement via `ShadowMediaController`, puis livrées sur le looper. Pour le callback obsolète, une ancienne référence capturée est appelée directement après désinscription. Sa garde empêche tout nouvel événement. Ce cas ne reproduit pas une course Binder. |
| F05.5 · Temps et événements | **Faisabilité démontrée** | Le vrai `AndroidScheduler` programme deux tâches pour la même échéance et en annule une troisième. Le looper PAUSED exécute la tâche prête à `idle()`, puis aucune tâche à +9 ms et les deux échéances dans l’ordre à +1 ms. Aucun `Thread.sleep`. Une liste de sessions modifiée par son Shadow appelle en ligne, alors qu’un callback de contrôleur injecté est remis après drainage. Ces modèles ne démontrent ni réentrance réelle ni latences Binder. |
| F05.6 · Couverture et isolation | **Faisabilité démontrée** | JaCoCo mesure les classes du produit chargées par le sandbox Robolectric. Cinq tests passent en ordre alphabétique et en ordre inverse avec dépendances hors connexion. Les tests de découverte et commandes commencent avec une liste vide, malgré un contrôleur laissé par l’expérience précédente dans l’ordre correspondant. Pas de nettoyage manuel du Shadow MediaSessionManager entre les cas. La mesure N2 est indépendante du POM et des rapports N1. |

Le Shadow de contrôleur requiert de définir le package, l’état ou le trio de test, puis de déclencher explicitement les callbacks pertinents. Le Shadow de MediaSession fournit le token et son association au package. Le Shadow de transport fournit la dernière action. La combinaison de ces outils sert à éprouver les frontières utilisées par le produit. Le cycle d’une MediaSession et les scénarios Play/Pause de bout en bout avec un véritable service média relèvent des preuves N3 et N4 appropriées.

[ShadowMediaSessionManager](https://github.com/robolectric/robolectric/blob/robolectric-4.18.1/shadows/framework/src/main/java/org/robolectric/shadows/ShadowMediaSessionManager.java) · [ShadowMediaController](https://github.com/robolectric/robolectric/blob/robolectric-4.18.1/shadows/framework/src/main/java/org/robolectric/shadows/ShadowMediaController.java) · [ShadowTransportControls](https://github.com/robolectric/robolectric/blob/robolectric-4.18.1/shadows/framework/src/main/java/org/robolectric/shadows/ShadowTransportControls.java)

## Exécution, durées et couverture

Depuis le dépôt de tests, avec les chemins JDK/SDK existants et le cache Gradle isolé dans ce dépôt :

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:GRADLE_USER_HOME = "$((Get-Location).Path)\.gradle"
git -C ../android-media-router rev-parse HEAD
git -C ../android-media-router diff --exit-code HEAD -- app tools
.\gradlew.bat --console=plain :n2:cacheRobolectricSdk :n2:n2Coverage
.\gradlew.bat --console=plain --offline --rerun-tasks -PreverseOrder :n2:n2Coverage
```

Le premier passage requiert les dépôts Gradle, Google et Maven Central. Le mode hors connexion empêche la résolution réseau par Gradle et demande aussi à Robolectric de charger son SDK depuis le répertoire préparé par `cacheRobolectricSdk`. Refaire cette préparation après un nettoyage de `n2/build`. Les durées incluent lancement du wrapper et génération du rapport. Pour le départ à froid, le wrapper a utilisé un `GRADLE_USER_HOME` vide et les options `--no-daemon --rerun-tasks`. Le cache Maven local du moteur Robolectric était déjà alimenté par les essais précédents. Les traces `test053_*_result.txt` ont été versionnées dans `docs/` du dépôt de tests après vérification de la disponibilité du numéro 053. Elles sont désormais dans [test-results/](../test-results/) ([à froid](../test-results/test053_cold_result.txt), [hors connexion](../test-results/test053_offline_result.txt), [en ligne](../test-results/test053_online_result.txt)).

| Exécution | Temps mural | Total / réussites / échecs / erreurs / ignorés |
|---|---:|---|
| Premier démarrage sur cache Gradle neuf, configuration finale | 67,20 s | 5 / 5 / 0 / 0 / 0 |
| En ligne, cache chaud, ordre direct | 9,67 s | 5 / 5 / 0 / 0 / 0 |
| Hors connexion, tâches rejouées, ordre inverse | 7,87 s | 5 / 5 / 0 / 0 / 0 |

La mesure N2 atteint **279/908 lignes (30,7 %)**, **93/468 branches (19,9 %)** et **70/184 méthodes (38,0 %)**. Le dénominateur englobe toutes les classes applicatives compilées, y compris les composants non exercés. Exemples : `AndroidPlayback` 20/27 lignes, `AndroidScheduler` 4/4, `SpotifyAdapter` 62/73 hors types imbriqués. Le chargement de la racine entraîne des exécutions indirectes. Les Shadows, le framework, les classes de test et les ressources générées sont hors mesure. Les rapports HTML/XML sont sous `n2/build/reports/jacoco/n2Coverage/`. Aucun seuil.

Au premier essai, la configuration par défaut de JaCoCo a produit un rapport à zéro. Le sandbox charge les classes sans localisation utilisable par le filtre par défaut. L’activation de `includeNoLocationClasses`, limitée au package de production, a permis de mesurer les classes sans incompatibilité de bytecode constatée. Le premier essai hors connexion a aussi révélé que Robolectric 4.18.1 emploie une autre révision instrumentée d’API 35 que celle d’abord mise en cache. Après épinglage du JAR demandé, les deux modes ont réussi. L’essai des callbacks a nécessité un drainage explicite du looper, confirmé par le passage de l’assertion. AGP émet les avertissements attendus sur le champ package du manifeste existant, la version de schéma SDK et le niveau source Java 8. Aucun de ces réglages n’a été changé côté produit.

**N1 non rejoués** : produits, configuration, chaîne APK, POM et tests Maven inchangés. Aucun test N1 ajouté, modifié ou retiré et aucune nouvelle mesure N1. Référence historique **50 / 50 / 0 / 0 / 0**, avec 459/500 lignes, 247/301 branches et 78/81 méthodes sur l’ancien périmètre JVM. Les chiffres N2 restent séparés. Les vérifications Git établissent la préservation des sources. Elles ne constituent pas une nouvelle recette. N3 et N4 non déclenchés. Les expériences Robolectric ont été réalisées sans ADB, émulateur, téléphone, Spotify ou Garmin Connect. [Bilan N1](AUDIT_V1_5_TESTS.md) · [Environnement](AUDIT_V1_5_ENVIRONMENT.md) · [Reproduction V1.0](SETUP_V1_5.md)

## Matrice de couverture potentielle

| Composant | N2 envisageable | N3 nécessaire pour | N4 nécessaire pour | Limites et éventuel besoin côté produit |
|---|---|---|---|---|
| `RelayApplication` | Démarrage, options, libellé, câblage et transitions de connexion simulées | Reconnexion système et recréation de processus | Reprise après interruption sous OxygenOS | Composition concrète. Examiner une couture seulement si un scénario approuvé l’exige. |
| `MainActivity` | Rendu des états, switch et lancement d’intents | Écrans de réglages et parcours complet de révocation | Ergonomie et gestion des récents OxygenOS | État obtenu via l’Application concrète. Tester l’intégration avant d’extraire. |
| `MediaCommandCallback` | Appels explicites et garde via invocation contrôlée | Distribution Android et identité réelle du contrôleur | Touches Garmin, casque et pilotage natif | Invocation directe ne prouve pas la livraison ni le comportement des touches brutes. |
| `AndroidEnvironment` | Présence de package et états simulés des prérequis, intents | Vérifications système et révocation réelle | Effets des réglages et du firmware de référence | DEC-V15-001 pour les tests fonctionnels. Autorisations simulées pour les scénarios ciblés. |
| `ActivationStore` | Préférences simulées, ordre des retours et chemins d’échec injectables | Validation disque sur Android et restauration de processus | Reprise après conditions réelles de mise à jour ou interruption si besoin | Exécuteur interne. Substitution à étudier seulement si l’injection d’un défaut le justifie. |
| `AndroidPlayback` | Conversion réelle phase/actions/position/vitesse/horodatage | Passage complet via état reçu et publié par Binder | Synchronisation perceptible et progression Garmin | Mapping pur couvert en N2 une fois entrées Android construites. |
| `AndroidScheduler` | Échéance, annulation et ordre du looper | Intégration de l’ordonnanceur avec callbacks réellement livrés | Contexte réel de verrouillage et suspensions | Horloge et réentrance simulées. Tester les ordres utiles avant toute correction. |
| `FallbackSession` | Construction, publication, déclenchement de suivi et libération selon capacités des Shadows | Session observable, callbacks, ordre de libération, interop Android | Sélection de source, titre et progression sur Garmin | Les appels contrôlés couvrent les frontières isolées. Le raccordement mérite une preuve N3. |
| `SessionAccessService` | Invocation contrôlée de connexion/déconnexion, AppOps et package | Cycle système et invalidation effective des habilitations | Reconnexion et garde du processus sur OxygenOS | Le Shadow de liste n’établit aucun octroi d’accès. |
| `SpotifyAdapter` | Sélection, état et observation de la dernière action, callbacks contrôlés | Livraison du transport, comptage et ordre observables dans une session de test indépendante | Session Spotify réelle, Play/Pause verrouillé et lancement à froid | La dernière action n’établit pas l’unicité. Fixture requise pour une preuve forte hors Spotify. |
| `SpotifyMetadataSource` | Unicité, extraction du trio et événements injectés | Notifications réellement livrées et désinscription en présence d’événements en vol | Métadonnées Spotify et affichage réel Garmin | Token de session synthétique en N2. Aucune modification du filtre produit pour le POC. |

Le codec `MetadataCacheFile` reste principalement couvert en N1. Le chemin Android `getNoBackupFilesDir()`, le stockage de l’AVD et le comportement de mise à jour peuvent recevoir une preuve N3.

## Coûts et propositions historiques du POC

- **Faible** pour conserver les montages de conversion, découverte, événement injecté et temps simulé. **Moyen** pour passer à des scénarios N2 de cycle ou d’intégration plus complets et maintenir le couple wrapper/AGP/Robolectric. L’usage d’une matrice de versions épinglées et d’un cache préchauffé limite les écarts entre postes.
- **Élevé** pour reproduire des interactions Binder, l’arbitrage natif des sessions ou la réception de touches matérielles au niveau N2. Garder des preuves N3/N4 pour ces cas est proposé. Une fixture média N3 reste une décision distincte.
- Soumettre à approbation le périmètre N2 définitif, la jonction locale et le maintien temporaire du runner JUnit 4. Le suivi `VEILLE-JUNIT-001` prévoit la vérification des versions stables et le coût de migration avant toute décision. La création du POC et son commit ne valent pas validation.
