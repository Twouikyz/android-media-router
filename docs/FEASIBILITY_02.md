# MediaSessionDiagnostic V0.2 — Reprise de Spotify

Date : 7 décembre 2026. Livrable de l'étude de faisabilité à destination de Codex. Prototype expérimental uniquement, pas de développement de l'application définitive.

## 1. Références et décision fonctionnelle

Lire `PROJECT_INSTRUCTIONS.md`, `docs/SPECIFICATIONS.md`, `docs/FEASIBILITY_01.md`, `docs/FEASIBILITY_01_AUDIT.md` et `docs/FEASIBILITY_01_BUILD.md`. Les spécifications V1.0 décrivent encore le routage systématique. L'utilisateur a depuis précisé le scénario à éprouver : lorsqu'aucune vraie session n'est détectée par Garmin Connect, notre session de secours doit être sélectionnée, recevoir Play, ouvrir Spotify et déclencher la lecture ; Garmin doit ensuite piloter Spotify directement. Si une vraie session est déjà sélectionnée, ne pas interférer. La révision formelle des spécifications est différée jusqu'à la validation de la faisabilité. Ne pas modifier ces référentiels.

## 2. Résultats matériels acquis

OnePlus Nord CE 3 Lite 5G, OxygenOS 15/API 35, Garmin Fenix E. V0.1 : package `com.example.mediasessiondiagnostic`, session `MSDiagnostic`, état PAUSED, sans moteur de lecture.

- T-005 : sans aucune session, Garmin Connect a lancé Canal+ via MAIN/LAUNCHER (UID Garmin 10289). Pas une interception globale de touches.
- T-006 : ON crée une session active ; OFF la retire.
- T-007 : seule session active, la sonde est affichée par la Garmin et reçoit deux `onPlay()` directement de `com.garmin.android.apps.connectmobile`, alors que son Activity est en arrière-plan. Délais trace service/callback : 8 et 14 ms.
- T-008 : Spotify et la sonde actives, Spotify en pause après lecture. La Garmin affiche Spotify et envoie Play directement à Spotify, qui passe PLAYING.
- T-009 : après suppression expérimentale de Spotify, lecture Canal+ puis fermeture de sa vidéo, la montre revient spontanément sur la sonde, seule session active. Le dump indique toujours Canal+ comme dernier producteur audio, Media button session=null. Capture complémentaire `garmin_test009_play.txt` : à 18:04:32.527 MediaSessionService trace Garmin Connect -> sonde, reason MediaSessionRecord:play [FGS] ; à 18:04:32.542 callback onPlay, package Garmin Connect, UID 10289. Délai interne 15 ms, pas latence montre-audio. Pas de lancement Canal+ dans cette capture.

Conclusion : principe de sélection de la session de secours démontré dans ces conditions. Pas de garantie de priorité universelle, de persistance ni de reprise Spotify encore.

## 3. Périmètre du prototype V0.2 proposé

Faire évoluer le prototype existant `poc/MediaSessionDiagnostic` en conservant la possibilité de reproduire V0.1 (par exemple mode diagnostic sans redirection). Réutiliser JDK 21, API 35, script PowerShell, clé debug et package existants. Incrémenter versionCode/versionName. Pas de nouvelle dépendance, Maven/Gradle inutiles, pas de changement système ni root, API publiques uniquement. Ne pas modifier Spotify ou Garmin Connect. Ne pas ajouter de service de maintien permanent ni démarrage au boot pour cette étape. Conserver ON/OFF et journal. La session reste active sans lecture factice et demeure disponible après une reprise réussie.

Tester uniquement la chaîne `onPlay()` -> ouverture Spotify si nécessaire -> disponibilité de sa session -> `TransportControls.play()` -> lecture observée et retour au pilotage Garmin natif. Ne pas ajouter de filtre de provenance définitif. Les autres callbacks restent diagnostiques, sans prétendre préserver leur routage lorsqu'ils arrivent à la sonde. Pause, toggle, commandes successives et persistance sont des sujets distincts non validés.

## 4. Approche technique à vérifier

- Déclarer la visibilité du seul package Spotify (`<queries>`). Obtenir son Intent de lancement avec `PackageManager.getLaunchIntentForPackage`, sans nom d'Activity privé codé en dur. Ajouter NEW_TASK si nécessaire. Déclencher le lancement depuis le véritable callback quand aucune session Spotify exploitable n'est disponible. Si une session exploitable existe déjà, commander directement cette session. Journaliser la demande de lancement, sans confondre retour de startActivity et ouverture effective.
- Utiliser un `NotificationListenerService` minimal, autorisé manuellement par l'utilisateur dans les réglages Android, pour accéder à `MediaSessionManager.getActiveSessions(ComponentName)` et au listener de changement de sessions. Attendre la connexion effective du service ; signaler autorisation manquante ou déconnexion. Ne lire, conserver ou journaliser aucun contenu de notification. L'autorisation Spotify elle-même ne donne aucun droit à notre application.
- Pendant une tentative uniquement, enregistrer les listeners avant lancement, effectuer une lecture initiale de la liste de sessions et tenir compte des changements d'état de la session Spotify (elle peut apparaître en NONE/CONNECTING avant d'offrir ACTION_PLAY). Sélectionner exclusivement `com.spotify.music` ; si ambiguïté non résolue, signaler plutôt que choisir arbitrairement. Aucun polling permanent. Utiliser un délai borné de diagnostic (proposition : 15 s pour disponibilité, puis 10 s pour observer l'état après commande ; ajustables et documentés). Pas d'attente bloquante sur le thread principal.
- Envoyer au plus une fois `controller.getTransportControls().play()` par tentative de test. L'appel ne prouve pas l'exécution ; journaliser séparément PLAY envoyé, PLAYING observé ou absence de confirmation. Journaliser si Spotify démarre déjà la lecture à l'ouverture. Pour cette campagne à appui unique, journaliser et refuser un deuxième déclenchement simultané plutôt que superposer des tentatives ; gestion des séries à arbitrer ultérieurement. OFF, destruction, déconnexion ou timeout : annuler proprement les attentes et unregister les callbacks. Aucun rejeu automatique ou autre destinataire.
- Android 15 restreint les lancements d'Activity en arrière-plan (BAL). L'allowlist FGS observée dans T-009 ne démontre pas une autorisation BAL. Un foreground service n'est pas à lui seul une solution. Ne pas introduire overlay, accessibilité, shell privilégié, contournement de sécurité ou modification de target SDK sans discussion. Si blocage, recueillir traces et arrêter cette branche pour analyse. Autorisations normales et paramétrage utilisateur à expliciter.

Références Android officielles :
- https://developer.android.com/reference/android/media/session/MediaSessionManager
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls
- https://developer.android.com/reference/android/service/notification/NotificationListenerService
- https://developer.android.com/reference/android/content/pm/PackageManager
- https://developer.android.com/guide/components/activities/secure-bal
- https://developer.android.com/about/versions/15/behavior-changes-15

## 5. Livrables Codex

Après autorisation utilisateur, implémenter, compiler, signer, vérifier l'APK. Ne pas installer ni tester sur téléphone avant validation. Fournir `docs/FEASIBILITY_02_BUILD.md` : fichiers, choix, autorisations, cycle de vie, délais, journaux et interprétation, commandes ADB, résultat de compilation/signature, chemin APK, écarts et risques. Préserver les documents de référence V0.1. Si difficulté structurelle, décrire avant tout changement de périmètre. D8 avertissement API35 de V0.1 à consigner s'il persiste ; V0.1 a fonctionné sur appareil.

## 6. Campagne matérielle ultérieure (pilotée par ChatGPT)

T-010 : installer V0.2, vérifier OFF/ON, accès aux sessions, permissions et logs ; vérifier que la V0.1 reste reproductible. T-011 : avec Spotify sans session exploitable et seule sonde sélectionnée, écran allumé, sonde en arrière-plan, un seul appui Play ; vérifier lancement effectif, nouvelle session Spotify, émission unique de Play et lecture audible. Traces ActivityTaskManager/MediaSessionService/MSDiagnostic et dump avant/après. Distinguer absence de session alors que Spotify est encore ouvert (cas réel prioritaire) et arrêt forcé via ADB (simulation, non équivalence). Si possible reproduire les deux. T-012 : vérifier que la montre affiche Spotify, puis Pause et Play vont directement à Spotify sans callback de la sonde. T-013 : reproduire après Canal+ puis écran verrouillé ; évaluer séparément restrictions de démarrage et reprise. Les essais de durée, boot et interruptions seront traités seulement après succès de la chaîne. Aucun succès de faisabilité globale déclaré avant validation matérielle.
