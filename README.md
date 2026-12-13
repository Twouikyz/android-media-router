# Media Routeur — POC Robolectric

Ce dépôt contient le module `n2`. Il compile directement les sources, ressources, assets et manifeste de `../android-media-router/app` dans ses répertoires de build. Le dépôt produit reste la source de vérité. Les projets sont indépendants dans Git. La suite Maven de production utilise son propre classpath et ses propres résultats.

## Reproduire sur Windows

Depuis ce dépôt, avec le dépôt produit voisin et le SDK Android 35 et ses Build Tools 35.0.0 installés :

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:GRADLE_USER_HOME = "$((Get-Location).Path)\.gradle"
git -C ../android-media-router rev-parse HEAD
git -C ../android-media-router status --short -- app
.\gradlew.bat --console=plain :n2:cacheRobolectricSdk :n2:n2Coverage
.\gradlew.bat --offline --rerun-tasks -PreverseOrder :n2:testDebugUnitTest :n2:n2Coverage
```

Le wrapper Gradle vérifie la distribution par SHA-256. Le premier lancement doit pouvoir joindre Gradle, Google Maven et Maven Central. Le SDK Robolectric instrumenté et les dépendances Gradle sont distincts du SDK Android installé. `cacheRobolectricSdk` prépare la copie locale du JAR Robolectric utilisée par le second ordre de commande. Rejouer la préparation si `n2/build` a été nettoyé. Les sorties de test sont dans `n2/build/test-results/testDebugUnitTest/` et les rapports JaCoCo dans `n2/build/reports/jacoco/n2Coverage/`. Le paramètre facultatif `-PproductDir=<chemin>` désigne un autre checkout du produit.

Dans IntelliJ, ouvrir la racine comme projet Gradle, choisir le wrapper et le JDK 21 comme JVM Gradle et déléguer l’exécution des tests à Gradle. Le projet Android existant peut rester ouvert séparément. Éviter la commande JUnit native pour ces expériences qui utilisent les ressources produites par AGP.

## Instructions communes et skill

Après clonage des deux dépôts côte à côte, depuis ce dépôt :

```powershell
$source = (Resolve-Path ../android-media-router/.agents/skills/media-router-test-strategy).Path
New-Item -ItemType Directory -Force .agents/skills | Out-Null
if (!(Test-Path .agents/skills/media-router-test-strategy)) {
    New-Item -ItemType Junction -Path .agents/skills/media-router-test-strategy -Target $source
}
```

La jonction est locale et ignorée par Git. Elle laisse un unique fichier canonique maintenu dans le dépôt produit. Créer la jonction avant d’ouvrir un nouveau contexte Codex dans ce dépôt. La découverte peut être vérifiée par `skills/list` dans `codex app-server`, avec le répertoire du projet de tests dans `cwds` et `forceReload: true`. La réponse attendue contient `media-router-test-strategy` avec le chemin canonique du dépôt produit. Les instructions propres au POC figurent dans `AGENTS.md`. Tous les documents d’applicabilité sont lus dans le dépôt produit.

## Suivi

**VEILLE-JUNIT-001 — ouverte.** À chaque mise à jour envisagée de Robolectric et avant une évolution importante de l’environnement de tests, vérifier les versions stables et la prise en charge officielle de JUnit Jupiter ou d’une version supérieure. Évaluer le coût de migration, la compatibilité avec IntelliJ, Gradle et JaCoCo et la conservation des preuves actuelles. Toute migration requiert une validation.
