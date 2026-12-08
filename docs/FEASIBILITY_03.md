# MediaSessionDiagnostic V0.3 — Autorisation de lancement en arrière-plan

Date : 8 décembre 2026. Proposition de prototype expérimental, à exécuter après validation utilisateur (transmission de ce document à Codex avec autorisation explicite). Pas de développement définitif.

## 1. Références et périmètre

Lire PROJECT_INSTRUCTIONS.md, docs/SPECIFICATIONS.md, docs/FEASIBILITY_02.md et docs/FEASIBILITY_02_BUILD.md. Conserver les référentiels inchangés. Le scénario expérimental est la session de secours Garmin : recevoir Play quand la sonde est sélectionnée, ouvrir Spotify si nécessaire, commander Play puis laisser Garmin piloter Spotify directement. Ne pas modifier le routage des autres sessions. La sélection de secours est démontrée dans T-006 à T-009, pas garantie universellement.

## 2. Bilan V0.2 vérifié

- T-010 : APK installé, session active, accès aux sessions connecté (confirmation utilisateur).
- T-011 : sonde en arrière-plan, Play Garmin reçu à 08:11:34.752 ; aucune session Spotify ; lancement demandé. ActivityTaskManager indique `Background activity launch blocked!`, `BAL_BLOCK`, result code=102. Expiration du délai de session. Voir garmin_test011.txt. Le retour de startActivity n'est pas une preuve d'ouverture.
- T-011 bis : sonde visible, Play reçu à 08:15:17.041 ; lancement autorisé à 08:15:17.094 (`BAL_ALLOW_VISIBLE_WINDOW`, result code=0) ; nouvelle session Spotify détectée à 08:15:17.999, exploitable à 08:15:21.888 ; appel TransportControls.play() à 08:15:21.939, trace système sonde -> Spotify à 08:15:21.970 ; PLAYING à 08:15:25.140 et confirmation audible par l'utilisateur. Voir garmin_test011_bis.txt. Une seule commande Play observée. Intervalle trace Android initiale -> PLAYING : 8,115 s. Retour du pilotage direct Garmin après cette reprise non encore vérifié.

Le blocage identifié est BAL (lancement d'Activity en arrière-plan), distinct du démarrage d'un foreground service. L'autorisation SYSTEM_ALERT_WINDOW accordée explicitement par l'utilisateur est une exception BAL documentée ; son effet réel sous OxygenOS 15 et écran verrouillé doit être testé. Ne pas confondre avec l'exigence de fenêtre de superposition visible pour certaines exceptions de démarrage de foreground service sous Android 15.

## 3. Modification minimale proposée

- Réutiliser le code, le package, le certificat, les outils de build et le mode diagnostic V0.2. Incrémenter versionName 0.3 et versionCode 3.
- Déclarer android.permission.SYSTEM_ALERT_WINDOW dans le manifeste. Ajouter un bouton explicite de configuration qui ouvre Settings.ACTION_MANAGE_OVERLAY_PERMISSION depuis l'Activity visible, et une indication d'état fondée sur Settings.canDrawOverlays(context), relue au retour des réglages et journalisée avant chaque demande de lancement Spotify. Sur Android 11+, les réglages peuvent afficher la liste des applications. Gérer l'absence de résolution de l'Intent par un message de configuration manuelle.
- Expliquer que cette autorisation permet potentiellement le lancement de Spotify à la suite d'une commande utilisateur reçue par la sonde. L'utilisateur la donne ou la retire manuellement. Ne créer aucune fenêtre overlay, visible ou invisible. Ne pas demander automatiquement l'autorisation à la réception de Play. Aucun changement ADB des permissions.
- Conserver le chemin de lancement Spotify V0.2 et sa logique de sessions/attentes/commande unique. Conserver aussi le comportement sans autorisation pour reproduire T-011 et T-011 bis ; journaliser explicitement l'état de l'autorisation sans assimiler absence d'autorisation à un blocage certain (premier plan autorisé notamment).
- Aucun autre changement fonctionnel : pas de nouvelle dépendance, FGS, boot, accessibilité, API cachée, root, changement de target/min/compile SDK, modification Spotify ou Garmin Connect, nouvelle stratégie de filtrage ou de rejeu. Ne pas introduire d'overlay ni élargir les opérations déclenchées. La portée du prototype reste expérimentale ; sécurité de déclenchement et autorisations définitives à arbitrer avant production.

Sources officielles :
- https://developer.android.com/guide/components/activities/secure-bal
- https://developer.android.com/reference/android/provider/Settings
- https://developer.android.com/about/versions/11/privacy/permissions
- https://developer.android.com/about/versions/15/behavior-changes-15

## 4. Livrables Codex

Compiler, signer, vérifier ; produire docs/FEASIBILITY_03_BUILD.md (fichiers, modifications, autorisation, procédure, résultats, chemin APK, écarts, risques). Ne pas installer sur le téléphone. Consigner l'avertissement D8 si présent sans changer la chaîne de compilation. Préserver tous les documents de référence.

## 5. Essais matériels après build (pilotés par ChatGPT)

- T-011 ter : reprise V0.3 en arrière-plan, écran allumé et déverrouillé, accès sessions connecté, autorisation overlay accordée manuellement, aucune session Spotify, sonde sélectionnée, un appui Play. Capturer Logcat et dumps avant/après ; vérifier lancement effectif, état de permission, commande unique, PLAYING et audio. Si refus BAL, recueillir traces et arrêter cette branche sans ajouter de fenêtre overlay.
- T-012 : vérifier que Garmin affiche Spotify, puis Pause et Play directement Garmin -> Spotify, sans callback de la sonde. Ce test peut également être réalisé dès la V0.2 après T-011 bis.
- T-013 : reproduire après Canal+ puis tester écran verrouillé séparément ; aucune interaction avec le téléphone après le déclenchement. Distinguer arrêt forcé expérimental de Spotify et disparition naturelle de sa session.
- La persistance, le redémarrage, la gestion des interruptions et la préservation des commandes hors périmètre restent hors de cette étape. Aucune validation globale avant ces essais et révision des spécifications.
