# Faisabilité V1 — Prototype 03, cache local de métadonnées

8 décembre 2026. APK compilé, signé et vérifié localement. Le code V1-02bis validé lors de T-039 est conservé dans le commit `ed056ff`. Son APK garde l’empreinte `16264A0061C39EBC77B8F942CECEB9978793B0AA88569B3B726F9EAF24567813`. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1, révision 1.1](SPECIFICATIONS_V1.md) · [Rapport V1-02bis](FEASIBILITY_V1_02bis_BUILD.md)

## Choix de stockage

Le cache est un fichier privé `spotify-track.bin` dans le répertoire Android `getNoBackupFilesDir()`. Il contient un seul trio normalisé, une marque de format et un contrôle d’intégrité CRC32. Une durée positive est conservée en millisecondes. Zéro représente une durée absente dans le fichier et ne donne lieu à aucune publication de durée. Le trio entièrement inconnu est une entrée valide. Aucun état de lecture ni token n’est enregistré. Android exclut ce répertoire des sauvegardes distantes, indépendamment de `allowBackup=false` déjà présent. [Répertoire Android sans sauvegarde](https://developer.android.com/reference/android/content/Context#getNoBackupFilesDir())

Un fichier suffit pour remplacer un trio entier. Il évite une base de données et laisse les préférences d’activation V0 intactes. L’écriture construit un fichier temporaire voisin, le synchronise avec `FileDescriptor.sync()`, puis utilise `Files.move(..., ATOMIC_MOVE)`. Le remplacement est confirmé lorsque l’appel réussit. Si le système de fichiers refuse le déplacement atomique, l’écriture échoue sans repli vers une écriture en place. Ce chemin expose les erreurs de synchronisation et de déplacement à l’appelant, contrairement à un usage direct de la méthode `finishWrite()` d’AtomicFile, dont le contrat ne retourne pas de résultat. [Déplacement atomique](https://developer.android.com/reference/java/nio/file/Files#move(java.nio.file.Path,java.nio.file.Path,java.nio.file.CopyOption...)) · [AtomicFile Android](https://developer.android.com/reference/android/util/AtomicFile)

Un exécuteur disque dédié à un seul thread traite les lectures et écritures dans l’ordre des événements. Il compare le trio au dernier état durable connu et ne le met à jour qu’après succès. Une erreur de lecture peut être retentée lors d’un prochain événement. Après un échec d’écriture, le trio Spotify reste disponible en mémoire et une observation ultérieure peut retenter l’écriture. Les logs indiquent des motifs génériques sans contenu média.

## Restauration et isolation

L’activation peut demander la lecture du cache en parallèle du suivi Spotify existant. Le résultat est appliqué uniquement si l’observation est toujours active et qu’aucun trio n’a été reçu ou restauré entre-temps. Un nouveau trio, même entièrement inconnu, prime donc sur une restauration tardive. Un fichier absent ou invalide laisse le libellé de secours actuel, « Android Media Router ». La disparition de session, les callbacks obsolètes et une lecture Spotify en échec ne provoquent aucune écriture. OFF arrête le suivi et conserve le cache.

Le cache publie uniquement des métadonnées sur la session de secours. La publication du `PlaybackState`, le lancement de Spotify, les quatre commandes, l’association de lecture et les règles de concurrence restent ceux du V1-02bis. Aucun service, droit, polling, dépendance ni traitement de l’icône n’est ajouté.

## Inventaire

| Fichier | Modification |
|---|---|
| `app/src/com/androidmediarouter/app/application/MetadataCache.java` | Sérialisation des accès, déduplication sur état durable et remontée asynchrone de la restauration. |
| `app/src/com/androidmediarouter/app/infra/MetadataCacheFile.java` | Format à un trio, contrôle d’intégrité et remplacement atomique. |
| `app/src/com/androidmediarouter/app/application/MetadataTracker.java` | Demande de restauration, priorité aux observations Spotify, envoi des seuls trios reçus au cache. |
| `app/src/com/androidmediarouter/app/RelayApplication.java` | Assemblage du stockage privé et de son exécuteur. |
| `app/tests/pom.xml`, `MetadataTrackerTest.java`, `MetadataCacheFileTest.java` | Tests JVM du suivi avec disque simulé et du stockage sur fichiers temporaires réels. |
| `app/build/prototype003v1_debug.apk` | Artefact expérimental local. |

## Résultats

**50 tests JVM réussis**, zéro échec, zéro erreur et zéro test ignoré. Les 37 cas précédents sont conservés.

| Suite | Résultats |
|---|---|
| `RelayTest` | 21 tests existants réussis. |
| `MetadataTrackerTest` | 16 tests existants et 9 nouveaux réussis. Premier enregistrement, recréation, ordre, durée seule ou supprimée, déduplication, OFF/ON, rappel tardif, erreurs, conservation et isolation des commandes. |
| `MetadataCacheFileTest` | 4 nouveaux tests réussis. Premier enregistrement et remplacement, huit combinaisons titre/artiste/durée, corruption et troncature, fichier non validé, préservation de l’enregistrement précédent lors d’un échec. |

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype003v1_debug.apk
```

Le build réutilise JDK 21 et les Build Tools 35.0.0. L’alignement et la signature v3 ont été revérifiés sur le fichier livré. Le manifeste compilé, les ressources et `application.properties` sont identiques octet pour octet au V1-02bis. Le package `com.androidmediarouter.app`, le nom, les autorisations, compile/min/target 35 et version Android 0 (code 1) sont conservés. Les avertissements D8 sur l’API 35 et javac sur la cible Java 8 des tests persistent.

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype003v1_debug.apk`
- SHA-256 APK (41 438 octets) · `CBA48AB11AB2E4EC28927A18445926A25B3E62313B515D61AB247CA1D457F658`
- SHA-256 du certificat debug existant · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

## Limites pour la recette

Le test de fichier réel exerce le système de fichiers local de développement. Vérifier sur OxygenOS la restauration après perte de session, OFF/ON, redémarrage du processus, mise à jour et reboot, ainsi que l’absence de lancement spontané. Une mort brutale peut interrompre une écriture en attente. Un temporaire non validé est ignoré lors de la restauration et remplacé à la prochaine tentative d’écriture. Le test après coupure de courant sort de cette preuve JVM. Les chaînes dépassant le format UTF borné du fichier font échouer l’écriture, avec conservation du trio précédemment validé.

**FAI-V1-006 reste absolument bloquante en recette.** Vérifier les commandes et la progression Garmin avec et sans cache. Toute régression V0 impose une révision de la couverture automatisée. La dispense Canal+ est limitée à la V1. Aucune installation ni commande ADB n’a été exécutée.
