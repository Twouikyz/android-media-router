# MediaSessionDiagnostic V0.1 — Audit de l’environnement local

Audit du 7 décembre 2026 pour l’étape 5 de [FEASIBILITY_01.md](FEASIBILITY_01.md). Référentiels consultés : [instructions projet](../PROJECT_INSTRUCTIONS.md) et [spécifications](SPECIFICATIONS.md). Le plan vise le prototype de diagnostic Garmin Fenix E sur le OnePlus sous OxygenOS 15.

## Inventaire avant préparation du SDK

| Composant | État vérifié |
|---|---|
| Java dans PowerShell | JRE Oracle 1.8.0_431. `java.exe` et le `keytool.exe` du JRE sont sur le PATH. `javac` n’y est pas. |
| JDK du projet | Oracle OpenJDK 21.0.2, configuré dans IntelliJ sous `openjdk-21`, à `C:\Users\twink\.jdks\openjdk-21.0.2`. `java`, `javac` et `keytool` répondent par chemin absolu. |
| Runtime IntelliJ | JetBrains Runtime 25.0.5.1 avec `javac` dans `L:\IntelliJ IDEA 2026.3.1\jbr`. Le projet référence le JDK 21. |
| ADB et téléphone | `C:\Android\platform-tools\adb.exe`, version 37.0.3. `adb devices` rapporte un appareil autorisé. Le téléphone rapporte CPH2465, API 35, build `CPH2465_15.0.0.2000(EX01)`. |
| SDK Android | Variables `ANDROID_HOME` et `ANDROID_SDK_ROOT` absentes au niveau du processus, de l’utilisateur et du système. Le répertoire SDK par défaut était absent. Aucun `sdkmanager`, `platforms\android-35\android.jar`, `aapt2`, `d8`, `zipalign` ou `apksigner` trouvé dans les emplacements inspectés. Une installation dans un autre répertoire demeure possible. |
| Projet et build | Répertoires `app/` et `poc/` vides, module IntelliJ Java. Aucun POM, fichier de build Gradle ni wrapper. Maven 3.9.16 est fourni par IntelliJ. `mvn` et `gradle` sont absents du PATH. |

## Choix de compilation proposés

Utiliser le JDK 21 existant pour compiler les sources Java et lancer les outils Android. Le SDK de compilation et la cible sont fixés à 35. Un minimum de 35 est proposé pour la campagne sur le seul appareil de référence. Le compilateur produit du bytecode Java 8, puis D8 le convertit au format DEX. La compatibilité de la chaîne avec le JDK 21 reste à démontrer au premier build. Un JDK 17 portable est le repli en cas d’incompatibilité.

Un script PowerShell suffit pour un manifeste, une Activity Java et une interface construite en code. Gradle et son plugin Android automatiseraient l’assemblage, la gestion des variantes et des ressources, au prix d’une configuration supplémentaire. Maven reste l’outil prévu pour résoudre les dépendances du projet. Ce prototype utilise les API de la plateforme et ne prévoit aucune dépendance externe.

Sources officielles · [SDK Android 15](https://developer.android.com/about/versions/15/setup-sdk) · [AAPT2](https://developer.android.com/tools/aapt2) · [D8](https://developer.android.com/tools/d8) · [Compilation et signature en ligne de commande](https://developer.android.com/build/building-cmdline)

## Plan et périmètre autorisé

1. **Préparer le SDK** dans `%LOCALAPPDATA%\Android\Sdk`, emplacement validé par l’utilisateur. Vérifier l’empreinte de l’archive Windows des outils officiels et relever sa révision. Installer `platforms;android-35` et `build-tools;35.0.0`. Utiliser le JDK 21 via `JAVA_HOME` au niveau du processus et conserver l’ADB existant.
2. **Créer le prototype**, après validation. Prévoir `poc/MediaSessionDiagnostic/AndroidManifest.xml`, `src/.../MainActivity.java`, `build.ps1` et `README.md`. Implémenter les fonctionnalités de diagnostic du §4. Utiliser une clé de signature debug locale et réutilisable.
3. **Compiler et vérifier**, après validation. Exécuter `javac -source 8 -target 8 -bootclasspath <android.jar>`, puis `d8 --lib <android.jar> --min-api 35`. Générer l’APK de base via `aapt2 link` et y ajouter `classes.dex` à la racine. Enchaîner `zipalign`, `apksigner sign` puis `apksigner verify --verbose --print-certs`. Le script devra s’arrêter à la première erreur. Consigner les versions et la procédure de reproduction dans le README.
4. **Vérifier sur le téléphone**, après validation. Installer avec `& 'C:\Android\platform-tools\adb.exe' install -r <apk>`, lancer l’Activity et contrôler le journal. Appliquer ensuite le protocole du §7 pour établir si une commande réelle de la Garmin atteint la session et dans quelles conditions. La présence d’un appareil dans ADB confirme la liaison USB. La compilation, la signature, l’installation et la réception Garmin restent à vérifier.

Commandes de préparation, après extraction de l’archive vérifiée dans `cmdline-tools\<révision>` et acceptation de la licence SDK.

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$sdkmanager = "$sdk\cmdline-tools\22.0\bin\sdkmanager.bat"
& $sdkmanager "--sdk_root=$sdk" "platforms;android-35" "build-tools;35.0.0"
```

Sources officielles · [Archive Windows et empreinte](https://developer.android.com/studio/#command-line-tools-only) · [sdkmanager](https://developer.android.com/tools/sdkmanager)

## Résultat de la préparation du SDK

Installation terminée dans `C:\Users\twink\AppData\Local\Android\Sdk`. L’archive officielle `commandlinetools-win-15859902_latest.zip` a été contrôlée avec le SHA-256 publié `90ae805d20434428bffcb699c290860f19bb5f66a67e6b330067e3de801fb04a`. La licence du SDK a été acceptée pendant l’installation. `JAVA_HOME` a été défini uniquement pour les processus de préparation et de vérification.

| Chemin relatif au SDK | Vérification |
|---|---|
| `cmdline-tools\22.0\bin\sdkmanager.bat` | Version 22.0. Google signale sa dépréciation au profit de `android sdk`. |
| `platforms\android-35\android.jar` | Présent, plateforme Android 15/API 35, révision 2. |
| `build-tools\35.0.0\aapt2.exe` | Version 2.19-11948202. |
| `build-tools\35.0.0\d8.bat` | Version 8.6.2-dev, testée avec le JDK 21. |
| `build-tools\35.0.0\apksigner.bat` | Version 0.9, testée avec le JDK 21. |
| `build-tools\35.0.0\zipalign.exe` | Exécutable présent. Il affiche son aide sans argument. |

Le périmètre autorisé s’arrête à la préparation du SDK. Les points 2 à 4 restent en attente.
