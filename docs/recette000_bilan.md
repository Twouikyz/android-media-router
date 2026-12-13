# Recette V0 — Android Media Router

**Date :** 8 décembre 2026  
**Statut :** bilan de la campagne fonctionnelle et de la revue technique ; scénario principal validé, recette globale non prononcée (couverture résiduelle et arbitrages explicites nécessaires).  
**Référentiel :** SPECIFICATIONS.md V2.0, PROJECT_INSTRUCTIONS.md, décisions de faisabilité V0.1–V0.5. Les résultats du POC ne sont pas assimilés à ceux du produit.

## 1. Livrable et environnement

- Produit : `com.androidmediarouter.app`, versionName 0, versionCode 1, min/target SDK 35.
- Archive auditée : `recette017_sources.zip`, commit Git indiqué dans le commentaire ZIP : `2e278dd1338eea06f86e7b242d15e6ada6e47db0`.
- SHA-256 de l'archive auditée : `e20a5d40d5bcc71e81cc1bd763ba69135aa7180c34853bd432d4cdceb9d3bd82`.
- APK debug testé : `app/build/AndroidMediaRouter-debug.apk`, 33 246 octets, horodatage relevé 08/12/2026 12:58:20.
- SHA-256 déclaré par `docs/DEVELOPMENT_V0.md` : `7B9306CFC17C6E4661EBFDC6BF27BEE57C009D0C3C8AC2FA018BD7B90814BC43`. Taille concordante ; empreinte de l'APK effectivement installé non contrôlée.
- OnePlus Nord CE 3 Lite 5G CPH2465, OxygenOS 15, build `CPH2465_15.0.0.2000(EX01)`, Android 15/API 35.
- Garmin Fenix E ; Garmin Connect 5.31.1 ; Spotify 9.2.4.2659 ; Canal+ 5.73.0-42749669.
- Casque Shokz OpenRun Pro 2 : identifié, essais spécifiques différés sur demande utilisateur.
- Sonde `com.example.mediasessiondiagnostic` absente après installation du produit ; simulation batterie/Doze antérieure neutralisée (R-001).
- Deux autorisations manuelles accordées ; verrouillage des récents confirmé lors de la configuration.

## 2. Bilan des essais

Les validations ci-dessous sont limitées aux scénarios réellement exercés, sur le téléphone de référence. Les observations utilisateur établissent l'exécution audible, le volume, les états visuels et les gestes non traçables. Les fichiers ADB établissent les callbacks, états et sessions observés ; ils ne constituent pas une mesure physique montre-audio.

| Essai | Résultat et preuve |
|---|---|
| R-001 | Environnement et APK identifiés ; empreinte binaire restant à contrôler. |
| R-002 | Référence native avant installation : Spotify 7/7 (lecture, pause, reprise, suivant/précédent, volume), Canal+ 5/5 (reconnaissance, pause, reprise, volume). |
| R-003 | Installation et configuration guidée ; ON après finalisation ; session de secours unique PAUSED/Play ; aucun lancement spontané. Interface minimaliste acceptée par l'utilisateur. |
| R-004 | Quatre états validés au fil des essais R-003/011/013 : vert ON, gris OFF, rouge ON, orange ON, avec libellés. |
| R-005 | Garmin → relais → lancement Spotify → Play unique ; session Spotify initialement absente ; audio confirmé. \`recette005a_*.txt\`. |
| R-006 | Deux cycles Pause/Play relayés ; volume confirmé ; suivi des commandes natives Spotify ; après force-stop Spotify, retour PAUSED/Play du relais sans rejeu. \`recette006a_*.txt\`, \`recette006b_*.txt\`. |
| R-007 | Garmin conserve le relais au-dessus de Canal+ ; limitation observée et acceptée sans nouvelle version par l'utilisateur. Pas de capture établissant la stratégie de sélection. Le scénario de pilotage direct de Canal+ avec relais ON reste non démontré. |
| R-008 | Casque : différé à la demande utilisateur ; non-régression non validée. |
| R-009 | Bluetooth Garmin seule : déconnexion, reconnexion automatique avec/sans Spotify, Play/Pause/volume, aucun démarrage spontané ; OK. \`recette009_logcat.txt\`. |
| R-010 | Téléphone verrouillé, démarrage Spotify à froid puis Pause/Play et volume ; OK. \`recette010_logcat.txt\`. |
| R-011 | OFF supprime la session, Spotify continue, retour natif ; ON recrée une session unique, aucun lancement spontané ; OK. \`recette011_*.txt\`. Dernier Play confirmé par l'utilisateur, pas capturé. |
| R-012 | Redémarrage ON/OFF : intention conservée, restauration ON avant ouverture manuelle après déverrouillage, aucune session en OFF, reprise sur demande ; OK. \`recette012a_*.txt\`, \`recette012b_*.txt\`. Logcat partiel (buffer système), dumps et observations suffisants pour ces scénarios. |
| R-013-A/B | Révocation puis restauration des deux autorisations ; ON rouge puis vert, suppression/recréation session sans doublon ; OK. \`recette013a_*.txt\`, \`recette013b_*.txt\`. |
| R-013-C/D | Suspension Spotify : popup Android, timeout de session après 30,021 s puis orange avec motif ; après unsuspend, nouveau Play, lecture confirmée, retour vert, aucune relance automatique ; OK. \`recette013c_logcat.txt\`, \`recette013d_logcat.txt\`. |
| R-014 | Tentative #7 : cinq Play reçus, quatre ignorés explicitement, un timeout à 30,007 s, aucun rejeu ; #8 réussit après nouvelle commande. Capture commence en fin d'une tentative #6, #7 intégrale. \`recette014_logcat.txt\`. |
| R-015 | Wi-Fi et données mobiles coupés, playlist Spotify téléchargée au préalable (usage réel utilisateur) ; sept tentatives #10–16 réussies dont redémarrage après force-stop, volume OK. \`recette015_logcat.txt\`. |
| R-016 | Observations ressources indicatives ; voir §4. \`recette016a_*.txt\`, \`recette016b_*.txt\`. |
| R-017 | Revue statique des sources favorable ; compilation indépendante du Java métier réussie ; voir §3. |
| R-018 | Présent bilan, avec réserves. |

## 3. Revue technique

### Points vérifiés

- `AndroidManifest.xml` : seule permission demandée `SYSTEM_ALERT_WINDOW` ; service protégé par `BIND_NOTIFICATION_LISTENER_SERVICE`, visibilité Spotify via `queries`, pas de permission INTERNET, Bluetooth, WAKE_LOCK, FGS, boot ni exemption batterie. `allowBackup=false`. APK debug (`debuggable=true`), pas une livraison release.
- `SessionAccessService` : liaison native NotificationListenerService, AppOps et changements du package Spotify ; pas de lecture du contenu des notifications, pas de traitement onNotificationPosted, pas de notification propre. Révocation, déconnexion et OFF libèrent les ressources concernées.
- `SpotifyAdapter` : filtre strictement `com.spotify.music` ; états ABSENT, UNIQUE, AMBIGUOUS, FAILED distingués ; identifiants locaux de session ; callbacks actifs et lecture, pas de polling. Aucune lecture des titres/artistes ou du contenu média.
- `PlaybackRelay` : une tentative active, commandes concurrentes ignorées ; conversion Pause→Play uniquement si absence confirmée au constat initial ; pas de lancement sur état transitoire, erreur d'accès ou ambiguïté ; délai session 30 s, confirmation 20 s, timers ponctuels annulables ; un seul envoi, pas de rejeu, pas de cible de substitution. Une session déjà associée est suivie après tentative ; destruction de la cible termine la tentative si nécessaire ; retour PAUSED/Play. Si état déjà conforme avant envoi, le log le précise : ne pas interpréter comme preuve d'exécution de la commande.
- `FallbackSession` : session Android standard active si ON et prérequis, métadonnée générique « Android Media Router » uniquement, actions explicites Play/Pause et projection des états ; pas d'audio artificiel, de priorité forcée, de volume spécifique ou de contrôleur global. Déduplication des états strictement identiques.
- `MediaCommandCallback` : callbacks explicites ; touches brutes journalisées puis false, sans déléguer à super. Pas de filtrage par Garmin, conformément à DEC-020. **Ce choix neutralise le traitement par défaut de la session sur les touches brutes ; la non-régression casque reste impérativement à vérifier ou à arbitrer.** Ne pas déduire que false garantit une redirection vers un autre lecteur.
- `RelayService` / `ActivationStore` : intention séparée de disponibilité, booléen privé unique, écriture synchrone sur exécuteur dédié et retour au thread principal, nettoyage OFF ; pas de lancement sur restauration/activation.
- `MainActivity` : interface native minimale ; cible fixe ; deux autorisations, récents, quatre états ; aucune configuration de cible, Scan ni mode diagnostic.
- Aucun client réseau, SDK externe, collecte/transmission de données personnelles, stockage de métadonnées ni télémétrie identifié. Logs locaux : état, action, package contrôleur, ID synthétique, résultat, exceptions. Les exceptions sont journalisées textuellement : éviter d'y ajouter des données sensibles à l'avenir. Les traces système ADB peuvent contenir des informations étrangères au relais ; ne pas assimiler ces traces à des logs émis par le produit.
- `app/build.ps1` : javac/D8/AAPT2/zipalign/apksigner, sans dépendance d'exécution tierce ajoutée. `app/tests/pom.xml` : Maven pour JUnit Jupiter 5.11.4 (test uniquement). Pas de nécessité d'ajouter un framework.
- Architecture : exposition/application/model/infra, assemblage dans RelayApplication ; 18 sources Java, logique métier Java pur, ports explicites ; maintenabilité favorable pour V0.
- L'archive contient `docs/DEVELOPMENT_V0.md` avec rapport de build et 12 tests unitaires déclarés réussis. Les 12 méthodes @Test ont été examinées : absence confirmée, échecs/ambiguïté, transitions, concurrence, temporisations, remplacement, callbacks tardifs, configuration, persistance, erreur et récupération. Compilation indépendante des packages application/model avec javac --release 8 réussie. Les tests JUnit, le build APK Android et la signature n'ont pas été rejoués dans cet environnement (Maven/JUnit et chaîne Android non disponibles pour la vérification). Pas de preuve indépendante des 12 résultats d'exécution.
- Documentation : README.md, docs/ARCHITECTURE.md, BACKLOG.md, DECISIONS.md, TEST_PLAN.md sont vides ; CONCEPTION_V0.md référencé par DEVELOPMENT_V0.md absent. Le rapport de développement et les spécifications sont néanmoins exploitables. Lacune documentaire non bloquante proposée, sans demande de refonte.

### Références API

- https://developer.android.com/reference/android/media/session/MediaSessionManager — accès aux sessions avec listener notifications autorisé.
- https://developer.android.com/reference/android/media/session/MediaSession.Callback — traitement par défaut des touches brutes ; absence de garantie de routage vers une autre session.
- https://developer.android.com/reference/android/service/notification/NotificationListenerService — connexion/déconnexion.
- https://developer.android.com/guide/components/activities/secure-bal — lancement d'activité en arrière-plan, validé ici sur l'environnement de référence.

### Conclusion technique

CA-023, CA-031, CA-032 favorables sur le code inspecté, sous réserve d'identité du binaire testé. Aucun correctif fonctionnel ou architectural immédiatement nécessaire identifié dans le périmètre validé. Les cas limites non exercés restent distincts des tests sur appareil.

## 4. Ressources et délais

| Indicateur | A | B |
|---|---:|---:|
| PSS total | 75 893 KiB (74,1 Mio) | 39 303 KiB (38,4 Mio) |
| Graphique | 43 492 KiB | 1 624 KiB |
| Java Heap résumé | 4 664 KiB | 5 760 KiB |
| Native Heap résumé | 4 204 KiB | 4 316 KiB |
| PID | 7951 | 7951 |

Relevés espacés de 36,215 s ; différence liée surtout à la mémoire graphique. CPU relais 0,6 % sur même fenêtre (16:01:52.780–16:06:27.291), pas de comparaison différentielle. Batterystats UID 10288/u0a288 : 0,204 mAh estimé cumulé, aucune durée de wakelock attribuée dans ces relevés, alimentation externe, statistiques identiques sur batterie. Ne pas extrapoler à l'autonomie journalière. Aucune anomalie manifeste, aucune optimisation proposée sans besoin réel.

Délais indicatifs Android première trace commande → état Spotify :
- R-005 : démarrage à froid 5,814 s.
- R-006-A : deux Play 76/77 ms, deux Pause 370/326 ms.
- R-010 : verrouillé, lancement 4,754 s, Pause 343 ms, Play 98 ms.
- R-013-D : récupération après suspension 8,217 s.
- R-015 : Play à session existante 70–218 ms, Pause 301–359 ms, démarrage à froid 4,361 s.
Aucun seuil éliminatoire. Pas de mesure montre-audio.

## 5. Matrice d'acceptation V2.0

B = bloquant ; A = à examiner ; I = indicatif ; D = différé accepté ; R = retiré. « Revue » ne signifie pas exécution sur appareil. Les critères non démontrés ne deviennent pas conformes par défaut.

| CA | Classe | Statut | Justification |
|---|---|---|---|
| 001 | B | Validé fonctionnel | R-001–015, environnement de référence ; identité APK à vérifier. |
| 002 | B | Validé | R-005/006, secours Garmin. |
| 003 | B | Non couvert, différé utilisateur | R-008, casque/autres matériels. Arbitrage requis pour clôture globale. |
| 004 | B/D | Play validé / Pause différée | R-005/010/015, exception Pause couverte par code et test unitaire déclaré ; T-015 maintenu. |
| 005 | B | Partiel | R-002 natif avant produit, R-011 natif OFF ; R-007 limitation Canal+ ON acceptée, sélection directe d'un lecteur réel en ON non démontrée ; pas d'interception globale au code. |
| 006 | B | Validé | R-006, Play/Pause explicites. |
| 007 | B | Partiel | Volume Garmin validé ; commandes des lecteurs réels en ON à compléter, casque différé. |
| 008 | B | Validé | R-011/012. |
| 009 | A | Validé | R-012 après premier déverrouillage. |
| 010 | B | Validé | R-010. |
| 011 | B | Partiel | R-009 Garmin seule, multi-équipement différé. |
| 012 | B | Partiel | Arrière-plan/verrouillage/récents et démarrage sans ouverture démontrés à court terme ; continuité naturelle prolongée à observer. |
| 013 | A | Non exécuté produit | Crash isolé et récupération native ; risques résiduels antérieurs acceptés. |
| 014 | I | Non observé produit | Pas de nouvelle simulation imposée. |
| 015 | I | Non exécuté produit | Force-stop du relais distinct de force-stop Spotify ; arbitrage T-023 maintenu. |
| 016 | A | Revue favorable, non testé sur appareil | Détection absence Spotify, ON conservé ; pas de désinstallation requise sans besoin. |
| 017 | A | Partiel | Timeout lancement R-013-C validé ; exception d'envoi et timeout confirmation revus, pas provoqués sur appareil. |
| 018 | A | Validé scénarios testés | R-013-D/014 ; révocation/restauration. |
| 019 | R | Retiré | Scan absent du produit. |
| 020 | B | Validé | R-004/011/013, quatre états. |
| 021 | A | Validé | R-006/014, 4 Play concurrents ignorés ; commande suivante traitée. |
| 022 | B | Validé | R-015, playlist téléchargée. |
| 023 | A | Revue favorable et traces | Diagnostic local et états observables, pas de contenu média/notification dans logs propres examinés. |
| 024 | I | Observation réalisée | R-016 ; CPU et batterie différentiels non exploitables. |
| 025 | I | Observation réalisée | R-005/006/010/013/015. |
| 026 | B | Validé | R-003, interface acceptée. |
| 027 | A | Validé révocation/restauration | R-013-A/B ; refus initial non exercé séparément, branche visible au code. |
| 028 | A | Revue favorable, non testé | Pas de traitement spécifique mise à jour Spotify, événements package et vérification des prérequis. |
| 029 | A | Revue favorable, non testé | Pas de correctif interne Spotify. |
| 030 | B | Partiel | R-007 limitation acceptée ; casque et coexistence multi-équipements non validés. |
| 031 | B | Revue favorable | Manifeste, code, chaîne de build ; identité du binaire à confirmer. |
| 032 | B | Revue favorable | Callbacks et délais ponctuels, pas de polling permanent. |
| 033 | B | Validé scénarios testés | R-006/015, états et perte de session, disparition naturelle prolongée à observer. |
| 034 | A | Partiel | Attente transitoire Play observée ; code et tests unitaires déclarés favorables pour ambiguïté, accès impossible et Pause ; pas de validation exhaustive sur appareil. |
| 035 | B | Validé scénarios testés | R-003/006/009/011/012/013/014. |
| 036 | A | À observer | Usage naturel prolongé sans USB. |

## 6. Réserves et décision à prendre

**Scénario d'usage principal Garmin/Spotify validé sur OxygenOS 15**, y compris téléphone verrouillé et playlist hors connexion. Aucun correctif demandé par l'utilisateur à ce stade. La limitation Canal+ est acceptée ; elle ne prouve ni priorité forcée ni absence de régression dans tous les cas.

Ne pas prononcer une recette sans réserve : les critères B CA-003, CA-005, CA-007, CA-011, CA-012, CA-030 comportent une couverture résiduelle (dont casque/multi-équipements explicitement différés). La décision de maintien en observation ou de dérogation à la clôture appartient à l'utilisateur. Ne pas convertir ces critères en A/D sans son accord.

Proposition : conserver l'APK actuel pour usage naturel sans USB, protégé dans les récents ; relever les éventuels incidents, autonomie et disparition naturelle de Spotify. Ne pas relancer une campagne POC ni engager une nouvelle version sans défaut établi. Pour consolider la traçabilité, vérifier l'empreinte de l'APK local :
\`\`\`powershell
Get-FileHash .\app\build\AndroidMediaRouter-debug.apk -Algorithm SHA256
\`\`\`
Si nécessaire, récupérer le binaire installé via \`adb shell pm path com.androidmediarouter.app\` puis \`adb pull\` et comparer les empreintes.

Ce document est un livrable de recette, pas une modification du référentiel V2.0 ni un ordre de développement. La convention de nommage de l'archive AGENTS.md est suivie pour le présent fichier.
