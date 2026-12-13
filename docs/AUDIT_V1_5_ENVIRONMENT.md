# V1.5 — Audit et préparation de l’environnement

13 décembre 2026. Dépôt `C:\Users\twink\IdeaProjects\android-media-router`, base Git `f1aa06a`. La V1.0 utilisée au quotidien reste la référence. L’audit porte sur `app/`, les POC préservés, les rapports de faisabilité V0/V1, le plan de test, le bilan de recette et les trois classes de test existantes. L’index comportait déjà des changements sans rapport avec l’audit. [Instructions](../PROJECT_INSTRUCTIONS.md) · [V0](SPECIFICATIONS.md) · [V1](SPECIFICATIONS_V1.md) · [Build V1](BUILD_V1.md) · [Plan historique](TEST_PLAN.md) · [Bilan V0](recette000_bilan.md)

## Inventaire avant et après

| Outil ou capacité | Avant | Après et utilité |
|---|---|---|
| PowerShell et Git | PowerShell 5.1.26100.10248, Git 2.47.0.windows.2 | Exécution locale des scripts et suivi des sources. |
| Java | JRE Oracle 8u431 sur le PATH, JDK 21.0.2 sous `%USERPROFILE%\.jdks\openjdk-21.0.2`, runtime IntelliJ 25.0.5.1 | JDK 21 conservé et utilisé pour compilateur, SDK et Maven. Java 8 global conservé. |
| Maven | 3.9.16 intégré à `L:\IntelliJ IDEA 2026.3.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd` | Dépendances locales et JaCoCo dans `app/build/maven-repository`. Aucun changement du POM. |
| Gradle | Aucun wrapper ou configuration de projet, commande absente du PATH | Aucune migration. |
| SDK | `%LOCALAPPDATA%\Android\Sdk`, Command-line Tools 22.0, plateforme 35 révision 2 et Build Tools 35.0.0 | Chaîne APK existante conservée. `sdkmanager` reste opérationnel et signale sa dépréciation. |
| ADB et Platform Tools | ADB 37.0.3-16887417 sous `C:\Android\platform-tools`. Le SDK ne contenait pas son propre dossier platform-tools. | Platform Tools 37.0.3 ajoutés au SDK pour l’émulateur. Le script de test emploie l’ADB existant. |
| Émulateur | Aucun binaire ou AVD trouvé dans le SDK et les emplacements vérifiés | Emulator **37.3.10.0**, build 16970787. Image Google Play Android 15/API 35 x86_64 révision 9. Profil Pixel 6, 3 Gio, stocké sous `app/build/test052_avd`. |
| IDE | IntelliJ IDEA 2026.3.1 détecté et actif sur L:. Android Studio absent des emplacements vérifiés et des processus observés. | IntelliJ conservé. Les outils en ligne de commande suffisent à cette étape. |
| Virtualisation | Ryzen 7 5800X, virtualisation firmware active, hyperviseur Windows présent. Le champ WMI SLAT est remonté à faux. | Le contrôle pratique `emulator -accel-check` renvoie 0 et WHPX opérationnel. Le journal de démarrage confirme l’accélérateur WHPX. Aucun paramètre Windows, BIOS ou UEFI modifié. |
| Ressources | 31,9 Gio RAM physique, environ 14,5 Gio libres. C: environ 49,3 Gio libres, L: environ 1,15 Tio libres. | C: environ 43,9 Gio libres après installation et test de l’AVD. |

L’émulateur a d’abord refusé de démarrer faute du dossier `platform-tools` dans le SDK, malgré l’ADB externe. L’installation officielle de ce sous-paquet a résolu le blocage de découverte. L’image a été installée avec `sdkmanager`. Pendant le téléchargement, une copie de secours issue du dépôt officiel a été vérifiée contre le SHA-1 de l’index Google. Elle n’a pas été utilisée pour l’installation. [Configuration WHPX](https://developer.android.com/studio/run/emulator-acceleration) · [Commandes de l’émulateur](https://developer.android.com/studio/run/emulator-commandline)

## Sélection des outils de test

| Candidat | Décision |
|---|---|
| JUnit Jupiter 5.11.4, Maven, PowerShell | Conservés et exercés. Les faux ports et ordonnanceurs déterministes couvrent les besoins actuels sans ajout. |
| JaCoCo 0.8.13 | Retenu pour la mesure JVM. Plugin appelé par coordonnées Maven, agent réservé au processus de test. |
| Mockito | Compatible avec une résolution Maven. Différé tant que les faux ports restent lisibles. |
| Robolectric | Option JVM simulée, documentée pour Maven et les versions récentes de Java. À évaluer pour UI et cycle local si nécessaire. Les shadows ne valident pas Binder réel ni OxygenOS. |
| AndroidX Test et AndroidJUnitRunner | Candidats au futur APK de tests dédié. Le runner AndroidX est orienté JUnit 4, la suite JVM reste JUnit 5. L’intégration des AAR Google Maven et de leurs ressources exige un assemblage de test explicite avec la chaîne actuelle. |
| Espresso et UI Automator | Candidats complémentaires sur émulateur pour l’interface interne et les écrans Android. Différés avant l’extension de la suite. |
| Instrumentation Android native, Emulator et ADB | Retenus pour le test minimal de l’environnement, sans bibliothèque supplémentaire dans l’APK applicatif. |

Sources · [AndroidX et instrumentation](https://developer.android.com/training/testing/instrumented-tests) · [Robolectric](https://robolectric.org/getting-started/) · [Mockito](https://site.mockito.org/) · [JaCoCo](https://www.jacoco.org/jacoco/trunk/doc/changes.html)

## Non-régression V1.0

La suite JaCoCo a rejoué les **50 tests**. Le script existant a reconstruit `app/build/test052_reference.apk`, 156 313 octets, SHA-256 `7D72B25BD2EF722B7501879BDC475C430C3ED6B802F7AF55F2D6AD1AFAE29A62`. La signature v3 et l’alignement sont vérifiés par le build. Le certificat correspond à l’APK V1.0 original, SHA-256 `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`. Toutes les entrées applicatives comparées hors enveloppe de signature, dont le DEX, le manifeste et les ressources, sont identiques octet pour octet. La chaîne APK ne lit aucun résultat Maven ou JaCoCo. L’avertissement historique D8 pour l’API 35 persiste.

Exécuter les vérifications avec les droits du compte permettant l’accès au SDK et au JDK installés. L’exécution sandboxée a d’abord rencontré un refus d’accès SDK et une erreur de fermeture des ressources javac. L’exécution autorisée a réussi sans changement de la chaîne. Aucun code applicatif, outil existant ou paramètre de sécurité n’a été modifié.

## Émulation et limites

T-052 a démarré `MediaRouteur_API35` sans fenêtre sur WHPX. ADB a détecté `emulator-5556` en état `device`. La V1.0 reconstruite et l’APK d’instrumentation séparé se sont installés avec succès. L’exécution via `am instrument` a renvoyé `V15_SMOKE_PASS` et le code Android `RESULT_OK` (`-1`). Le journal local est `app/build/test052_smoke.txt`.

Le second démarrage avec `-wipe-data -no-snapshot` a confirmé l’absence des deux paquets avant réinstallation. Les deux installations et l’instrumentation ont ensuite réussi de nouveau. Journaux locaux `app/build/test052_reset_result.txt` et `app/build/test052_reset_smoke.txt`.

L’image Google Play donne accès au Play Store pour une future installation distribuée de Spotify si elle est disponible pour l’AVD. Une image sans Play suffit aux tests qui utilisent des fixtures locales. Spotify et un compte Google ne sont pas requis pour l’instrumentation T-052. Un AVD Android standard ne reproduit ni OxygenOS 15 ni le fonctionnement matériel de la Garmin Fenix E. La coexistence physique ne peut être constatée que si les deux appareils sont effectivement connectés. L’ADB n’adresse les commandes de test qu’à un serial émulateur explicite, et le script contrôle le nom de l’AVD.

L’inventaire ADB a observé uniquement l’émulateur. La coexistence simultanée avec le téléphone reste à vérifier. Aucune installation ni commande ciblée sur le téléphone n’a été effectuée.

[Procédure de reproduction](SETUP_V1_5.md) · [Audit des tests](AUDIT_V1_5_TESTS.md)
