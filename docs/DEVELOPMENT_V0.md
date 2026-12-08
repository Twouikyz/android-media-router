# Android Media Router — Développement V0

8 décembre 2026. Produit indépendant dans `app/`, applicationId `com.androidmediarouter.app`, version Android `0` (code `1`). La recette sur OnePlus/OxygenOS 15 reste distincte. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V2.0](SPECIFICATIONS.md) · [Conception V0](CONCEPTION_V0.md)

## Audit et reprise progressive

- `SessionAccessService` V0.5 possède la MediaSession, traite ses callbacks sur le thread principal et restaure deux réglages de prototype. Son écouteur AppOps rend la perte du droit de superposition observable. `MainActivity` observe le service et affiche son journal. La V0 reprend la liaison Android, AppOps et l’activation conditionnelle. Elle retire le mode diagnostic et l’écran journal, conserve les traces Logcat et persiste uniquement ON/OFF. L’écriture synchrone du POC a été déplacée sur un exécuteur dédié.
- `SpotifyRelay` V0.5 filtre Spotify, s’abonne avant consultation, sélectionne un token, borne la tentative, émet une seule commande puis conserve le lien après la fin. La V0 reprend ces mécanismes dans `PlaybackRelay` et `SpotifyAdapter`. Pour suivre la matrice V2.0, une session déjà présente mais transitoire est attendue sans lancement pour Play comme pour Pause, et une ambiguïté termine la tentative sans choix de cible. Le POC pouvait relancer sur Play transitoire et attendre la résolution d’une ambiguïté.
- Les touches brutes de la session restent des observations Logcat. Le callback retourne `false` sans déléguer à `super`. Aucune conversion heuristique ni filtre Garmin n’est ajouté. L’effet sur le comportement natif, notamment le casque et le volume, relève de la recette.
- Le manifeste V0.5 fixe compile/min/target 35, limite la visibilité à Spotify, déclare `SYSTEM_ALERT_WINDOW` et protège le service par `BIND_NOTIFICATION_LISTENER_SERVICE`. La V0 emploie la même combinaison. Le script PowerShell est repris pour javac, D8, AAPT2, zipalign et apksigner, avec ajout des assets et un certificat debug local propre au produit.
- Les rapports V0.1 à V0.5 documentent la progression de la sonde, la reprise au premier plan puis en arrière-plan, le relais et le déplacement de sa durée de vie dans le service. T-015 reste différé, le Doze forcé de T-017 reste distinct de l’usage naturel, la récupération après interruption système T-022 reste non démontrée et la restauration native après force-stop observée en T-023 reste une limite acceptée. Les traces originales de la campagne ne sont pas présentes dans ce checkout. [V0.1](FEASIBILITY_01_BUILD.md) · [V0.2](FEASIBILITY_02_BUILD.md) · [V0.3](FEASIBILITY_03_BUILD.md) · [V0.4](FEASIBILITY_04_BUILD.md) · [V0.5](FEASIBILITY_05_BUILD.md) · [T-015](FEASIBILITY_04_T015_DECISION.md) · [T-016/017](FEASIBILITY_04_T016_T017.md) · [T-023](FEASIBILITY_05_T023_DECISION.md) · [T-024](FEASIBILITY_05_T024.md)

Commits intermédiaires vérifiés par un build APK à chaque étape : `9ae4708` isole le socle POC sous `app/`, `fe57bb1` extrait les couches et la configuration V0. Le commit de livraison ajoute les tests, précise les motifs d’échec et documente les vérifications. Le POC V0.5 est conservé. Son APK a été revérifié par empreinte et correspond au rapport V0.5.

## Architecture et comportement

| Emplacement | Rôle |
|---|---|
| `exposition` | Activity native et callback multimédia, tous deux reliés directement à `application.RelayService`. |
| `application` | Coordination de l’intention, des prérequis, de la session et des tentatives. Ports de sortie et délais annulables. |
| `model` | Commande, états opérationnels, motifs, état de lecture et résultat explicite de consultation Spotify. Java pur. |
| `infra` | Listener Android, adaptateurs Spotify, session de secours, prérequis, persistance et ordonnanceur. |
| `RelayApplication` | Assemblage et lecture unique de `assets/application.properties`. |

L’état de lecture Spotify est projeté sur la sonde pendant l’association, avec uniquement les actions Play/Pause disponibles. Après disparition du token, la sonde revient à PAUSED avec Play seul. Les états de lecture usuels sont mappés explicitement et les autres états sont publiés comme inconnus. La mise à jour d’état ne génère aucune commande. Le résultat d’un lancement, un appel transport et l’observation de PLAYING/PAUSED restent distincts dans le diagnostic.

L’interface sépare l’intention et l’état constaté, affiche Spotify comme cible fixe et présente les prérequis observables. À la première configuration, le bouton « Terminer la configuration » enregistre ON après vérification. La préférence privée contient uniquement la clé booléenne `enabled`. Son absence indique une configuration initiale inachevée. Tant qu’un OFF est en cours d’écriture, la session est libérée et toute nouvelle commande bloquée. En cas d’échec d’écriture, l’intention précédente est conservée et l’interface affiche le motif. Les événements et résultats disque sont appliqués sur le thread principal, sans écriture durable sur ce thread.

La durée de vie opérationnelle dépend du `NotificationListenerService`. La fermeture de l’Activity ne libère pas la session. Une déconnexion, OFF ou la perte d’un prérequis nettoie session, association, écouteurs et délais. Android gère la reconnexion. L’avertissement de verrouillage des récents est manuel et non bloquant. Aucun service démarré, polling, notification applicative ou mécanisme de réveil n’est ajouté. [Accès Android aux sessions](https://developer.android.com/reference/android/media/session/MediaSessionManager) · [Persistance Android](https://developer.android.com/reference/android/content/SharedPreferences.Editor) · [Lancement en arrière-plan](https://developer.android.com/guide/components/activities/secure-bal)

## Compilation et tests reproductibles

Depuis la racine, avec OpenJDK 21.0.2 dans `%USERPROFILE%\.jdks\openjdk-21.0.2`, plateforme Android 35 et Build Tools 35.0.0 dans `%LOCALAPPDATA%\Android\Sdk`. Le script accepte `-Jdk` et `-Sdk` pour d’autres chemins.

```powershell
powershell.exe -NoProfile -File .\app\build.ps1
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-21.0.2"
mvn -B -ntp -f app/tests/pom.xml test
```

Maven 3.9.16 fourni par IntelliJ a été utilisé pour résoudre JUnit Jupiter 5.11.4 et exécuter uniquement les tests JVM. Une première résolution requiert les dépôts Maven. La commande accepte un Maven équivalent sur le PATH. Il n’y a aucune dépendance tierce dans l’APK. Le script crée `app/build/debug.jks` si nécessaire et le réutilise pour les mises à jour debug. La génération n’est pas garantie identique octet pour octet entre machines.

Le fichier embarqué contient `spotify.session.timeout.ms=30000` et `spotify.playback.confirmation.timeout.ms=20000`. Toute modification se fait avant rebuild. Une valeur manquante, non numérique, non positive ou hors capacité d’un entier est signalée au démarrage.

### Résultats

- **12 tests réussis, aucun échec, aucune erreur et aucun ignoré.** Couverture ciblée : absence confirmée, ambiguïté, accès impossible, Play/Pause transitoires, commandes concurrentes et successives, expiration des deux délais, association et remplacement, OFF et callbacks tardifs, configuration initiale, persistance, échec d’écriture, quatre états et récupération après nouvel envoi. Rapport local `app/tests/target/surefire-reports/com.androidmediarouter.app.application.RelayTest.txt`.
- Build final et contrôles d’alignement et de signature réussis. APK **33 246 octets**, schéma **v3**, un signataire `CN=Android Debug`. AAPT2 et inspection ZIP confirment identité, SDK 35, manifeste attendu, `classes.dex` et fichier de propriétés embarqué.
- SHA-256 APK · `7B9306CFC17C6E4661EBFDC6BF27BEE57C009D0C3C8AC2FA018BD7B90814BC43`
- SHA-256 certificat · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`
- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\AndroidMediaRouter-debug.apk`

D8 8.6.2-dev signale toujours que `--min-api 35` dépasse son niveau annoncé de prise en charge. La chaîne validée a terminé avec succès. Javac signale le ciblage Java 8 comme obsolète pour les tests. La recette vérifiera le chargement ART, la configuration, les restrictions de lancement, le verrouillage, la coexistence casque/volume/lecteur concurrent et la récupération native.

Avant la recette, désactiver le POC pour éviter deux sessions de secours et accorder au produit ses propres autorisations. L’APK n’a pas été installé pendant le développement.

```powershell
$adb = 'C:\Android\platform-tools\adb.exe'
& $adb install -r '.\app\build\AndroidMediaRouter-debug.apk'
& $adb shell dumpsys media_session
& $adb logcat -T 1 -v threadtime 'MediaRouter:V' 'ActivityTaskManager:V' 'MediaSessionService:V' '*:S'
```
