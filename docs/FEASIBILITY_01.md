# MediaSessionDiagnostic — Prototype de faisabilité V0.1

Date : 7 décembre 2026. Statut : préparation de l'environnement, implémentation en attente de validation du plan.

## 1. Références et règles

Lire les fichiers `PROJECT_INSTRUCTIONS.md` et `SPECIFICATIONS.md` présents dans le projet (adapter les noms si leur casse ou leur dénomination locale diffère). Ils restent le référentiel fonctionnel. Ne pas les modifier. Distinguer faits, hypothèses, propositions et résultats de tests. Consulter les API Android officielles. L'utilisateur autorise un APK expérimental de diagnostic, pas le développement du routeur final. Le périmètre de cette campagne est la Garmin Fenix E uniquement. Le démarrage de Spotify est hors périmètre de cette campagne : Spotify sera normalement ouvert et verrouillé dans les récents ; sa session pourra néanmoins disparaître et cette situation doit être testée. Les exigences originales de démarrage et de compatibilité casque ne sont pas supprimées du référentiel par ce fichier.

Maven est à privilégier pour la gestion de packages et dépendances lorsqu'elle est nécessaire. Ne pas introduire artificiellement de gestionnaire de dépendances. Distinguer l'outillage de compilation Android de la gestion des dépendances ; soumettre tout choix d'outil non trivial à validation.

## 2. Environnement de référence

- OnePlus Nord CE 3 Lite 5G, OxygenOS 15, CPH2465_15.0.0.2000(EX01C10P02), Android 15/API 35 attendu.
- Garmin Fenix E, Garmin Connect (`com.garmin.android.apps.connectmobile`).
- Spotify (`com.spotify.music`), mises à jour automatiques ; Canal+ (`com.canal.android.canal`) pour les tests concurrents. YouTube non installé.
- Windows, IntelliJ IDEA, agent Codex, projet déjà créé.
- ADB installé et fonctionnel via `C:\Android\platform-tools\adb.exe` (37.0.3) ; téléphone USB déjà autorisé. ADB non reconnu dans le terminal PowerShell intégré.
- `java -version` retourne Java 8 JRE 1.8.0_431 ; `javac` non reconnu. Un JDK utilisable peut exister ailleurs : vérifier avant d'installer.
- `ANDROID_HOME` et `ANDROID_SDK_ROOT` non renseignés ; `%LOCALAPPDATA%\Android\Sdk` absent. Cela ne prouve pas l'absence de SDK ailleurs.
- Proposition : Java, JDK 17, compileSdk/targetSdk 35, API natives uniquement. Choix de compilation à valider selon l'environnement.

## 3. Résultats expérimentaux et hypothèses

- T-001 à T-003 : les traces `MediaSessionRecord:play` / `pause` identifient Garmin Connect comme appelant et Spotify comme destinataire. Les changements d'état de Spotify corroborent l'exécution. En T-002/T-003, Spotify dispose d'une session active en pause alors que `Media button session` est nulle. L'hypothèse d'appels directs à `MediaController.TransportControls` est fortement corroborée ; le code interne de Garmin Connect n'est pas inspecté. Aucun KeyEvent multimédia identifié dans les traces filtrées ; leur absence ne prouve pas qu'aucun autre chemin existe.
- T-004 : aucune session dans la pile multimédia, dernier UID audio Canal+. La montre ne reconnaît aucune application, et Lecture ouvre Canal+ sans lancer de vidéo.
- T-005 : `ActivityTaskManager: START` avec `MAIN`, `LAUNCHER`, cible Canal+, appelant UID 10289 (Garmin Connect). Le dump après ouverture indique toujours zéro session. Le lancement d'activité est donc distinct de l'appel à une session. Le détail de la règle de choix de Garmin Connect demeure inconnu.
- Observation utilisateur : en lecture vidéo Canal+, la montre affiche le titre et pilote pause/reprise ; si Canal+ est réduit et que la session Spotify reste disponible, Spotify est privilégié dans les conditions observées. Après une longue inactivité, la montre peut ne plus identifier Spotify et ouvrir une autre application. L'arrêt provoqué reproduit le symptôme, sans preuve qu'il reproduise la cause exacte de l'inactivité naturelle.
- Hypothèse à tester : Garmin Connect pourrait sélectionner une MediaSession créée par notre APK. Cela ne constitue pas une interception globale et ne garantit ni la priorité, ni l'exclusivité, ni la préservation des commandes hors périmètre. FAI-001, 002, 004 et 015 restent ouverts.

## 4. Objectif et limites du prototype

Déterminer si Garmin Connect sélectionne une session de diagnostic et lui adresse des commandes ; distinguer callbacks de transport et événements clavier. Ne pas produire de son, ne pas simuler STATE_PLAYING, ne pas transférer vers Spotify, ne pas manipuler Garmin Connect, ne pas accéder au Bluetooth, au réseau ou aux notifications des autres applications. Aucun root, Shizuku, API cachée ou modification système. Ne pas implémenter de permanence, démarrage automatique ni routage final.

### Fonctionnalités proposées

- Activity Java minimale : interrupteur OFF initial, état réel de session, compteurs Play/Pause, journal chronologique, effacement du journal.
- À ON : créer `android.media.session.MediaSession`, enregistrer `MediaSession.Callback`, publier `PlaybackState.STATE_PAUSED`, déclarer les actions de test appropriées et un titre distinct `MediaSession Diagnostic` ; `setActive(true)`. Décrire les actions annoncées et leur effet potentiel sur les tests.
- À OFF : désactiver et libérer la session. Nettoyer également à la destruction de l'Activity. Préciser le cycle de vie retenu pour permettre un test bref en arrière-plan après retour à l'accueil, sans promesse de survie à une destruction du processus.
- Journaliser `onPlay`, `onPause`, `onMediaButtonEvent`, `onSkipToNext`, `onSkipToPrevious`, `onStop` et les autres callbacks pertinents. Horodatage, callback, package/UID/PID du contrôleur via `getCurrentControllerInfo()` appelé pendant le callback (valeurs indisponibles signalées), KeyEvent brut, action DOWN/UP, répétitions et source si disponibles. Tag Logcat `MSDiagnostic`.
- Distinguer événements bruts et callbacks éventuellement dérivés ; ne pas compter deux fois une même commande sans justification. Documenter la valeur de retour de `onMediaButtonEvent()` et le choix d'appeler ou non `super`.
- Pas de contrôle d'autres sessions ni d'accès aux informations multimédias d'autres applications dans cette V0.1. Aucune permission inutile. Ne pas prétendre que le journal est un observateur passif global : publier une session peut influencer la sélection native.

## 5. Étape actuelle — audit local seulement

Avant toute modification du code, installation, téléchargement ou changement de variables persistantes :

1. Lire les deux références et examiner la structure du projet existant, ses fichiers de build éventuels, le JDK configuré et les JDK locaux (dont ceux gérés par IntelliJ, sans confondre son runtime avec un JDK de compilation).
2. Vérifier Java, javac, keytool, les emplacements du SDK et les outils Android (`sdkmanager`, `android.jar` API 35, `aapt2`, `d8`, `zipalign`, `apksigner`), versions et chemins. Tester ADB par chemin absolu : `& 'C:\Android\platform-tools\adb.exe' devices`.
3. Proposer le chemin minimal pour disposer d'un JDK et du SDK requis, sans écraser Java 8 ni désinstaller l'ADB existant. Préférer des versions explicites, une configuration locale et des sources officielles.
4. Comparer la compilation directe via outils SDK et l'outillage déjà présent dans le projet, si pertinent ; distinguer compilation/signature et résolution des dépendances. Proposer une méthode reproductible, justifier le choix et signaler les limites. Aucun ajout de Gradle ou Maven sans justification et validation.
5. Retourner un rapport d'audit (présent/manquant/non vérifié, chemins et versions), les commandes proposées, les prérequis, le plan d'implémentation, les fichiers prévus et les risques. **Attendre la validation explicite de l'utilisateur avant toute installation ou implémentation.** Ne pas modifier les fichiers de référence.

## 6. Livrables après validation (pas à réaliser maintenant)

Sources Java et manifeste, APK debug signé installable, script ou procédure de compilation reproductible, README, inventaire des fichiers créés/modifiés et des limitations. Aucun résultat de compilation ou de test ne doit être déclaré sans preuve.

## 7. Tests ultérieurs sur le téléphone

- Vérifier l'apparition et la disparition de la session de diagnostic via `adb shell dumpsys media_session` lors des changements ON/OFF.
- Capturer `adb logcat -T 1 -v threadtime MSDiagnostic:V MediaSessionService:V MediaSessionRecord:V *:S` (depuis CMD ou avec les arguments filtres entre guillemets dans PowerShell).
- Tester d'abord sans session Spotify ni autre session active, en partant du scénario T-004/T-005. Vérifier que Garmin affiche ou non la métadonnée de diagnostic, qu'une commande réelle atteint ou non le callback, et si Canal+ s'ouvre encore.
- Tester ensuite avec Spotify en pause, puis avec Canal+ en lecture ou réduit. Vérifier les cibles et les callbacks ; noter si la session modifie la sélection des autres commandes.
- Tester OFF et vérifier le retour au comportement natif. Distinguer commandes physiques Garmin et commandes synthétiques de contrôle.
- Critère de succès de cette étape : preuve de réception d'au moins une commande réelle de Garmin Connect dans notre session et conditions précises de sélection. Un échec est un résultat utile ; ne pas conclure à l'impossibilité globale ni retirer une exigence sans arbitrage.
