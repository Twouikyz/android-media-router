# Conception logicielle V0 — consolidation des retours utilisateur

Date : 8 décembre 2026. Statut : conception consolidée après les retours utilisateur du 8 décembre 2026 ; propositions résiduelles à confirmer, aucune autorisation de développement. Référentiel : PROJECT_INSTRUCTIONS.md, SPECIFICATIONS.md V2.0, FEASIBILITY_01 à 05 et compléments T-015, T-016/T-017, T-023, T-024. Ne pas modifier ces documents.

## 1. Orientation

Clean Architecture pragmatique, quatre packages Java dans un seul module Android : exposition, application, model, infra. Reprendre le prototype V0.5 par extraction et déplacement progressifs, pas par réécriture du mécanisme de relais. Aucune fonctionnalité anticipée. Le code V0.5, les rapports BUILD et les traces originales ne sont pas fournis dans les sources consultées : audit local de Codex indispensable avant de fixer le découpage réel. Aucun test ni build réalisé dans cette phase.

## 2. Structure indicative

- exposition : `MainActivity` (configuration, état, ON/OFF), `MediaCommandCallback` (callbacks explicites Play/Pause).
- application : `RelayService` (classe Java, pas un service Android : intention, état, prérequis, coordination du cycle de vie), `PlaybackRelay` (tentative unique, sélection, décision Play/Pause, délais, association et synchronisation). Ports sortants `SpotifyPort`, `FallbackSessionPort`, `EnvironmentPort`, `ActivationStorePort`, `SchedulerPort` (délais annulables). Ne pas multiplier les interfaces en dehors des frontières nécessaires.
- model : `MediaCommand`, `RelayStatus`, `RelayState`, `FailureReason`, `PlaybackState`, `SessionSnapshot` ; résultat explicite de consultation de sessions (absent confirmé, unique, ambigu, échec). Ajouter seulement les petits types indispensables à ces contrats. Pas de type Android, ni de duplication exhaustive de PlaybackState Android ; identifiant de session opaque à la couche application, correspondance avec Token dans infra.
- infra : `SessionAccessService` (NotificationListenerService, cycle de vie technique), `SpotifyAdapter` (sessions, lancement, callbacks, commandes), `FallbackSession` (publication de notre session, enregistrement du callback exposition fourni à l'assemblage), `AndroidEnvironment` (prérequis et actions de réglages), `ActivationStore` (préférences), `AndroidScheduler` (délais).
- Racine `RelayApplication` : assemblage explicite, instances dans un seul processus, injection par constructeurs, partage du dernier état observable. Aucun composant externe supplémentaire. La durée de vie des ressources opérationnelles reste conditionnée à la connexion du SessionAccessService, pas au singleton Application. L'Activity peut consulter ou modifier l'intention même si le listener est déconnecté ; aucun second propriétaire de session, aucune référence durable à l'Activity. Les actions de réglages sont câblées à l'exposition à l'assemblage, sans faire entrer Context dans le métier.

Dépendances source : exposition -> application (classes concrètes, sans interface intermédiaire artificielle) -> model ; infra -> ports application et model ; exposition peut utiliser model. Assemblage seul connaît les implémentations et les branche ensemble. Un service technique reçoit aussi des événements système ; le callback d'exposition reçoit les commandes. Pas de dépendance circulaire entre exposition et infra.

## 3. Mécanismes à reprendre

API Android natives, Java, JDK 21, API compile/target 35, minSdk existant à relever, script PowerShell et outils SDK existants, pas de dépendance tierce en exécution. Maven pour les dépendances si nécessaire (p. ex. JUnit seulement en test après accord), ne pas introduire Maven comme outil de build APK ni Gradle sans justification. Conserver les deux autorisations éprouvées, la visibilité du seul package Spotify com.spotify.music, et le composant NotificationListenerService protégé par BIND_NOTIFICATION_LISTENER_SERVICE. Aucun accès Bluetooth, Internet, collecte des notifications ou métadonnées. Vérifier le manifeste réel.

Réutiliser code de recherche de session unique, listeners, contrôle ACTION_PLAY/ACTION_PAUSE, lancement Spotify via Intent public NEW_TASK, commande unique, délais de disponibilité et confirmation centralisés dans application.properties (POC : 15 s / 10 s ; proposition V0 : 30 s / 20 s, non seuils de recette), synchronisation par token, libération, journal Logcat. Conserver comportement des callbacks bruts du mode relais V0.5 après audit (pas de toggle heuristique ni double traitement). Aucun filtre Garmin nouveau ; journaliser la provenance si disponible en développement. Vérifier non-régression casque/volume et ajuster seulement sur défaut constaté et validé.

### Paramètres techniques

Exigence utilisateur : centraliser les délais dans un fichier `application.properties` embarqué dans les ressources de l’APK. Proposition :

```properties
spotify.session.timeout.ms=30000
spotify.playback.confirmation.timeout.ms=20000
```

Charger une seule fois à l’assemblage, vérifier que les deux valeurs sont présentes, numériques, positives et représentables, et injecter les durées dans PlaybackRelay (pas de lecture de fichier dans le métier). Signaler explicitement une configuration technique invalide ; pas de valeur de secours dispersée dans le code. Modification par édition du fichier et rebuild, pas de configuration dynamique ni d’interface dédiée. Les valeurs 30/20 s restent proposées ; la durée cumulée des deux fenêtres est de 50 s, hors éventuels surcoûts techniques. Fin anticipée dès observation attendue. Une attente plus longue peut augmenter la période de rejet des commandes concurrentes (DEC-041) : ne pas modifier cette règle.

## 4. Commandes et association

Recevoir exclusivement les commandes explicites admissibles de la session de secours. Vérifier ON, prérequis, absence de tentative. Si tentative active, ignorer sans file/rejeu. S'abonner aux événements avant lecture initiale. Consultation réussie sans session Spotify : Play ou Pause devient Play, lancement si nécessaire, attendre disponibilité (délai configurable, proposition 30 s). Session unique existante : conserver le sens, attendre si transitoire, ne pas lancer ni convertir Pause. Accès impossible/ambigu : échec explicite sans lancement arbitraire. Dès session exploitable, transmettre au plus une fois ; observer état demandé (délai configurable, proposition 20 s). Un état déjà conforme est un constat, pas preuve causale. Si l'ouverture a déjà déclenché une lecture, distinguer observation et envoi selon le chemin V0.5, ne pas créer un second envoi. Si disparition/remplacement après sélection, annuler sans retarget/rejeu. Le démarrage d'Activity n'est pas preuve d'ouverture ; l'appel transport n'est pas preuve de lecture audible.

Association à une session Spotify identifiée après une commande ; subsiste après fin de tentative tant que token valide, ON et accès connecté. Publier état réellement observé, sans métadonnées média, avec état de secours PAUSED sans association et uniquement actions implémentées (reprendre politique V0.5). Observer les changements sans provoquer une commande. Ne pas imposer la sélection Garmin. Nettoyer callbacks, association et délais lors de OFF, déconnexion, destruction, perte de prérequis ; invalider événements obsolètes par identifiant de tentative et génération de session. Une tentative échouée n'interdit pas la suivante si prérequis disponibles. OFF annule ce qui n'a pas déjà été transmis (pas d'annulation rétroactive côté Spotify).

Sérialiser événements UI, callbacks, transitions et délais dans un seul contexte d'exécution. Réutiliser celui du POC s'il est adapté ; pas de sleep, attente bloquante ou polling. Les opérations disque durables ne bloquent pas le thread UI ; une transition est acquise après confirmation, changements d'intention et commandes coordonnés dans le même ordre, OFF en cours bloque de nouvelles commandes. Pas de pool généraliste. Les détails de threading à confirmer à l'audit.

## 5. Cycle de vie et configuration

`onListenerConnected` : relire intention, vérifier prérequis, créer au plus une session si ON et prêt ; aucun lancement Spotify. `onListenerDisconnected` et `onDestroy` : nettoyage, intention inchangée. Android gère reconnexion, y compris au boot après premier déverrouillage lorsque possible. Ne pas détourner onBind. Pas de démarrage explicite du service, FGS, boot receiver, requestRebind répétitif, wake lock, exemption batterie, watchdog ou overlay. Aucun correctif force-stop/balayage ; OFF est la désactivation normale.

Persister une seule préférence utilisateur ON/OFF ; absence de clé = configuration initiale non terminée. Avant succès, afficher la configuration et ne pas créer de session. Après prérequis observables disponibles et validation de configuration initiale, activer ON par défaut (bouton « Terminer la configuration » validé par l’utilisateur, disponible tant que la première configuration n’est pas achevée ; verrouillage des récents expliqué). OFF explicite persistant ne doit jamais être converti automatiquement en ON. Une activation demandée après première configuration reste ON en cas d'erreur. Écriture durable avec résultat (p. ex. SharedPreferences.commit() hors UI) ; signaler un échec sans prétendre avoir persisté la valeur. Ne pas persister mode, token, tentative, état de lecture, titre, artiste, statut opérationnel. Produit distinct validé : aucune migration des préférences du POC.

Interface native unique : Spotify fixe, switch ON/OFF, couleur et motif. Normal (vert, ON et opérationnel selon dernier constat) ; Désactivé (gris, OFF) ; Erreur (rouge, ON : Spotify absent, autorisation manquante, etc.) ; Indisponible (orange, ON : liaison absente, timeout, etc.). Absence de session Spotify = normale ; état de lecture différent de l'état opérationnel. En cas d'échec de commande, garder ON et le motif tant qu'un constat pertinent ne l'a pas levé ; nouvelle tentative autorisée si possible. Actualiser à la consultation, activation, retour des réglages et événements pertinents, pas de polling. Aucune notification, scan ou écran journal obligatoire.

### Présentation de la configuration Android

Afficher pour chaque prérequis observable un libellé et un indicateur (✓ Accordé/Installé ; À configurer/Absent si nécessaire), actualisés à l’ouverture, au retour des réglages et lors des événements pertinents. Spotify installé : visibilité du package fixe ; accès aux notifications : NotificationManager.isNotificationListenerAccessGranted(ComponentName) ; affichage par-dessus les autres applications : Settings.canDrawOverlays(Context). Distinguer autorisation accordée et service réellement connecté. Proposer des actions ouvrant les réglages Android depuis l’Activity pour les droits manquants.

Verrouillage dans les récents : afficher un avertissement non bloquant « À vérifier manuellement : verrouillez l’application dans les récents pour favoriser son maintien en arrière-plan ». Aucune API publique Android documentée identifiée pour lire le verrouillage propriétaire OxygenOS ; getLockTaskModeState concerne un autre mécanisme. Ne pas afficher un check de vérification automatique sans preuve. Ne pas introduire d’API cachée ni de permission supplémentaire. Pas de préférence persistée pour ce verrouillage ; avertissement si état non vérifiable, sans assimiler à une erreur de fonctionnement. Terminer la configuration seulement avec prérequis observables satisfaits ; rappeler le verrouillage avant validation, sans exiger une détection impossible. Seul ON/OFF est persisté.

## 6. Identité et build — produit séparé validé

Application finale distincte du prototype (nouveau package définitif à convenir), conserver POC V0.5 intact pour référence ; réutiliser sa source, procédure SDK et certificat debug pour les builds de développement si utile. Désactiver/désinstaller le POC avant recette afin de ne pas fausser la sélection par deux sessions de secours. Nouveau package => autorisations et configuration à refaire. Le remplacement in-place est écarté par décision utilisateur. Nom produit, applicationId et clé de distribution à convenir ; ne pas générer une clé finale non demandée. Version produit 0 distincte de versionCode Android.

## 7. Tests et reprise progressive après accord

1. Audit local en lecture seule : cartographier V0.5 (classes, callbacks, threading, persistance, manifeste, build et avertissement D8 éventuel) ; sauvegarder la version. Identifier écarts entre implémentation et synthèses. Si besoin d'un changement d'architecture ou d'API, soumettre avant modification.
2. Extraire modèle, règles et ports ; déplacer les adaptateurs existants sans changer les comportements validés ; vérifier compilation par étapes. Ne pas conserver deux chemins de production.
3. Adapter état et configuration initiale V2.0, supprimer mode diagnostic, garder logs développement. Tests Java isolés (faux ports en mémoire, horloge contrôlée), JUnit via Maven si validé ; sans bibliothèque de mocks. Tester absence vs accès impossible/ambigu, Pause transitoire et absence (branche T-015), commandes successives/concurrentes, expiration, session remplacée, OFF et callbacks tardifs, absence de lancement spontané, quatre états, persistance et première configuration.
4. Build/signature de développement et contrôle manifeste/dépendances ; rapport Codex avec fichiers réutilisés/modifiés, résultats, écarts, APK et commandes. Pas d'installation sans autorisation.
5. Recette sur OnePlus/OxygenOS 15 : CA-002/004/006/010 scénario Garmin froid/verrouillé, CA-003/005/007/011/030 casque/volume/lecteur concurrent et connexion avec référence OFF, CA-008/012/020/026 configuration et continuité, CA-022 sans Internet, CA-031/032/033/035 confidentialité, événements et absence de lancement spontané. Tous critères B de V2.0 restent applicables. CA-009 et CA-013 récupération à examiner ; CA-014/015/024/025 indicatifs, CA-036 usage naturel. Les tests unitaires ne valent pas validation matérielle T-015 différée. Les critères A sont à examiner, pas à supprimer.

### Renforcement différé des tests

Décision utilisateur : conserver les tests unitaires ciblés en V0, puis compléter par des tests d’intégration si des instabilités apparaissent à l’usage. Tracer cette évolution conditionnelle, sans introduire dès maintenant une infrastructure de tests d’intégration. La recette matérielle V2.0 reste obligatoire ; elle n’est pas reportée. En cas d’instabilité, reproduire le défaut, renforcer la couverture unitaire et ajouter les tests d’intégration nécessaires au défaut identifié.

## 8. Limites et points d'arbitrage

- Pas d'accès aux sources Java, rapports BUILD ou traces originales ; pas de promesse de réemploi ligne à ligne, threading/minSdk/manifest à confirmer.
- T-015 non concluant, validation matérielle différée ; T-022 non concluant ; T-023 restauration après force-stop acceptée ; T-020/bis preuves détaillées non accessibles ; T-017 Doze forcé pas équivalent à usage naturel prolongé ; T-024 mesures partielles. Casque/volume et autres critères B encore à recetter. Pas de nouveau POC.
- Retours utilisateur intégrés : quatre couches acceptées ; dépendance directe exposition -> application explicitée ; délais centralisés dans des properties ; une seule préférence ON/OFF ; ON après réussite initiale ; maquette acceptée avec indicateurs de configuration ; bouton Terminer la configuration accepté ; avertissement de verrouillage si possible ; produit séparé du POC V0.5 et refactoring progressif ; renforcement des tests par intégration si instabilités ultérieures.
- Restent à confirmer : valeurs proposées 30/20 s, fichier embarqué (modification par rebuild), nom et package du produit, signature de distribution si nécessaire, choix JUnit et détails techniques à l’audit. Les autres choix de l’architecture initiale sont maintenus en proposition, sans assimiler l’absence d’objection à une autorisation explicite. Aucun développement anticipé titre/artiste, cible configurable, notifications, scan, Bluetooth, autonomie supplémentaire.

## 9. Références officielles revérifiées pour la conception

- https://developer.android.com/reference/android/service/notification/NotificationListenerService — connexion/déconnexion et thread principal.
- https://developer.android.com/reference/android/media/session/MediaSessionManager — accès aux sessions avec listener autorisé, callbacks Handler.
- https://developer.android.com/reference/android/media/session/MediaSession.Callback — comportement par défaut des boutons, éviter un double chemin.
- https://developer.android.com/guide/components/activities/secure-bal — exception SYSTEM_ALERT_WINDOW accordée par l'utilisateur, pas garantie OEM.
- https://developer.android.com/reference/android/content/SharedPreferences.Editor — commit synchrone avec résultat vs apply asynchrone.

- https://developer.android.com/reference/android/app/NotificationManager — isNotificationListenerAccessGranted.
- https://developer.android.com/reference/android/provider/Settings — canDrawOverlays et réglages.
- https://developer.android.com/reference/android/app/ActivityManager — getLockTaskModeState ne décrit pas le verrouillage des récents OxygenOS.

Les API ne garantissent pas la stratégie interne Garmin ni la permanence OxygenOS. Cette proposition ne vaut pas autorisation de développement : attendre validation explicite des choix et réexaminer les écarts découverts lors de l'audit.
