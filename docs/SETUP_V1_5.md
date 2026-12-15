# V1.5 — Reproduire l’environnement

Depuis la racine du dépôt sous PowerShell. Conserver OpenJDK 21.0.2, la plateforme Android 35 et les Build Tools 35.0.0. La chaîne APK reste javac → D8 → AAPT2 → signature debug. Les N1 utilisent Maven et le projet autonome N2/N3 utilise son wrapper Gradle. Aucun changement de sécurité Windows ou de firmware n’est requis sur la machine auditée.

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_HOME = $sdk
$mvn = 'L:\IntelliJ IDEA 2026.3.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
$repo = "-Dmaven.repo.local=$((Get-Location).Path)\app\build\maven-repository"
$adb = 'C:\Android\platform-tools\adb.exe'
$tools = "$sdk\cmdline-tools\22.0\bin"
& $mvn -B -ntp -f app/tests/pom.xml $repo clean org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName test052_reference.apk
```

Le rapport est sous `app/tests/target/site/jacoco/`, avec `index.html` et `jacoco.xml`. La reconstruction utilise la clé debug locale existante dans `app/build/debug.jks` pour préserver la signature. Le nom de sortie laisse l’APK V1.0 de référence intact.

## Projet autonome N2

Cloner le dépôt Git, puis ouvrir `tests/` comme projet Gradle autonome dans IntelliJ. Choisir le wrapper et le JDK 21 comme JVM Gradle. Déléguer les tests à Gradle pour que les ressources et le manifeste soient préparés par AGP. Depuis la racine du clone, sous PowerShell :

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
git rev-parse HEAD
git status --short -- app tests
Push-Location tests
try {
    $env:GRADLE_USER_HOME = "$((Get-Location).Path)\.gradle"
    .\gradlew.bat --console=plain :n2:cacheRobolectricSdk :n2:n2Coverage
    .\gradlew.bat --console=plain --offline --rerun-tasks :n2:n2Coverage
    .\gradlew.bat --console=plain --offline --rerun-tasks -PreverseOrder :n2:n2Coverage
} finally {
    Pop-Location
}
```

Le wrapper résout Gradle et ses dépendances au premier passage. La commande `cacheRobolectricSdk` prépare la copie du SDK Robolectric utilisée par `--offline`. Refaire cette préparation après un nettoyage de `tests/n2/build`. Les résultats bruts sont sous `tests/n2/build/test-results/testDebugUnitTest/`, les rapports XML et HTML JaCoCo sous `tests/n2/build/reports/jacoco/n2Coverage/`. Pour les traces versionnées dans `test-results/`, suivre [la convention commune](../PROJECT_INSTRUCTIONS.md#résultats-de-tests). Les rapports N1 restent dans leur sortie Maven. L’option `-PproductDir=<chemin>` désigne la **racine** d’un autre checkout du produit, absolue ou relative à `tests/`. Relever son commit et vérifier l’état de son répertoire `app/`.

Le skill canonique est dans `.agents/skills/` à la racine Git. Codex charge les instructions communes et complète leur portée avec `tests/AGENTS.md` lorsqu’il démarre depuis `tests/`. La configuration ne nécessite pas de jonction Windows.

Les vérifications de compatibilité Robolectric et JUnit sont consignées dans [la veille technique permanente](TECHNICAL_WATCH.md).

## AVD API 35

```powershell
$image = 'system-images;android-35;google_apis_playstore;x86_64'
& "$tools\sdkmanager.bat" "--sdk_root=$sdk" platform-tools emulator $image
& "$sdk\emulator\emulator.exe" -accel-check
$env:ANDROID_AVD_HOME = "$((Get-Location).Path)\app\build\test052_avd"
New-Item -ItemType Directory -Force $env:ANDROID_AVD_HOME | Out-Null
'no' | & "$tools\avdmanager.bat" create avd -n MediaRouteur_API35 -k $image -d pixel_6
$options = '-avd MediaRouteur_API35 -port 5556 -no-window -no-audio -no-snapshot -wipe-data -accel on -gpu swiftshader -memory 3072'
Start-Process -FilePath "$sdk\emulator\emulator.exe" -ArgumentList $options -WindowStyle Hidden
& $adb devices
& $adb -s emulator-5556 shell getprop sys.boot_completed
```

Vérifier que le port est libre avant de lancer l’AVD. Attendre la valeur `1`. Toutes les opérations d’appareil suivantes ciblent **`emulator-5556`**. La commande `devices` liste les appareils sans agir sur leur contenu. Un téléphone éventuellement connecté reste hors cible.

```powershell
powershell.exe -NoProfile -File .\tools\test052_smoke.ps1 -Serial emulator-5556
$avdName = & $adb -s emulator-5556 emu avd name
if ($avdName -contains 'MediaRouteur_API35') { & $adb -s emulator-5556 emu kill }
```

Le script de vérification génère un APK d’instrumentation séparé dans `app/build`. Il vérifie le type de cible, l’API et le démarrage avant installation, puis lance `am instrument` et vérifie le résultat et le code de T-052. Il n’accorde aucune permission. Relancer avec `-wipe-data -no-snapshot` pour repartir d’un AVD propre. Ces options effacent uniquement les données de l’AVD nommé. Après redémarrage, attendre de nouveau `sys.boot_completed=1`. Une commande `& $adb -s emulator-5556 shell pm path <package>` doit renvoyer un résultat vide pour chacun des deux paquets, `com.androidmediarouter.app` et `com.androidmediarouter.smoke`. Rejouer ensuite T-052.

L’image retenue est Google Play API 35 x86_64 révision 9, Emulator 37.3.10.0. `sdkmanager` résout la version disponible sur le canal stable. Relever les fichiers `source.properties` après installation pour détecter un changement de révision. Aucun compte n’est nécessaire au test minimal. [Options de l’émulateur](https://developer.android.com/studio/run/emulator-commandline) · [Configuration AVD](https://developer.android.com/studio/run/managing-avds)

## POC N3 T-055

Utiliser la configuration JDK, SDK, Maven et GRADLE_USER_HOME des sections précédentes. Préparer une seule fois le profil T-052 avec avdmanager si absent. Le laisser arrêté, sans compte ni application personnelle, dans son état initial propre. Ne pas lancer le smoke ni effacer les données pour le POC. Fermer toute instance du profil. Depuis la racine, dans PowerShell ou le terminal IntelliJ avec exécution des scripts locaux autorisée, après N1 et N2 réussis pour cette expérience :

```powershell
$env:GRADLE_USER_HOME = "$pwd\tests\.gradle"
powershell -NoProfile -File tests/n3/run.ps1 -Serial emulator-5556 -Refusals
powershell -NoProfile -File tests/n3/run.ps1 -Serial emulator-5556
```

Le fichier PowerShell de données `tests/n3/environments/api35.psd1` décrit la cible, le profil, les chemins relatifs à la racine et les options de lancement. Port serveur ADB dédié 5041, console 5556. Le script construit les APK, copie uniquement la définition matérielle de T-052 et démarre une instance temporaire sans snapshot, contrôle les identités, prépare le relais et lance un seul témoin par démarrage depuis le lot 3. T-055 enchaînait deux passages dans le même AVD. Pour la [qualification](TEST_PLAN.md#lot-3), après autorisation N3, exécuter deux fois le script séparément. Exiger à chaque fois un unique N3_PASS, le code d’instrumentation −1, la sortie PowerShell 0 et la libération du port avant reprise. Sur refus, vérifier le profil et les empreintes, ne jamais remplacer un paquet inconnu. Conserver les sorties brutes dans app/build et sélectionner uniquement les preuves utiles dans test-results.
