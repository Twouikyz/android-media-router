# Faisabilité V1 — Prototype 01, Suivant et Précédent

8 décembre 2026. Prototype expérimental compilé, signé et vérifié localement. FAI-V1-006 reste un critère bloquant pour la recette matérielle. [Instructions projet](../PROJECT_INSTRUCTIONS.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1](SPECIFICATIONS_V1.md)

## Comportement implémenté

- Les callbacks explicites Suivant et Précédent entrent dans le même relais que Play/Pause. Toute commande concurrente est ignorée pendant une tentative, sans priorité, préemption, file ou rejeu. Les événements de touche brute conservent le chemin V0.
- Sans session Spotify active, Suivant et Précédent sont ignorés, sans lancement. Un échec d’accès ou une ambiguïté termine la tentative sans envoi. Une session transitoire est attendue par événements pendant la fenêtre de disponibilité V0, au plus 30 s. La commande reste liée au token initial et s’arrête si celui-ci disparaît ou est remplacé.
- Une session unique dans un état stable reçoit au plus un appel natif `skipToNext()` ou `skipToPrevious()` si elle annonce l’action correspondante. Une action indisponible entraîne un non-envoi. Le retour de l’API clôt la tentative, sans délai de confirmation. Spotify décide du résultat, notamment du retour éventuel au début du morceau pour Précédent.
- Les deux nouvelles actions sont annoncées uniquement sur le lien de lecture V0, quand son token correspond à l’unique session Spotify et que son état et ses actions autorisent la commande. Le secours sans association annonce toujours Play seul. Un saut reçu sans lien peut observer temporairement son token, mais ne crée aucune association durable et ne publie aucun état de lecture synthétique.
- Play/Pause conserve le lancement à froid, l’exception Pause → Play, les délais de 30 s et 20 s, la confirmation par état et le suivi de l’association. Un saut envoyé ou ignoré ne transforme pas un ancien échec Play/Pause en succès. Le prototype ne lit ni ne stocke de métadonnées supplémentaires.

Références Android · [Callbacks de session](https://developer.android.com/reference/android/media/session/MediaSession.Callback) · [Actions disponibles](https://developer.android.com/reference/android/media/session/PlaybackState) · [Commandes de transport](https://developer.android.com/reference/android/media/session/MediaController.TransportControls)

## Inventaire

| Fichier | Modification |
|---|---|
| `app/src/com/androidmediarouter/app/exposition/MediaCommandCallback.java` | Ajout des deux callbacks explicites. |
| `app/src/com/androidmediarouter/app/model/MediaCommand.java`, `PlaybackState.java` | Commandes et capacités Suivant/Précédent. |
| `app/src/com/androidmediarouter/app/application/PlaybackRelay.java` | Branche dédiée dans la tentative existante, cycle court après envoi, filtrage des actions publiées en cas d’ambiguïté. |
| `app/src/com/androidmediarouter/app/infra/AndroidPlayback.java`, `SpotifyAdapter.java` | Lecture et publication des actions natives, appels de transport correspondants. |
| `app/tests/src/com/androidmediarouter/app/application/RelayTest.java` | Neuf tests ciblés ajoutés et faux ports étendus. Les 12 tests V0 sont conservés. |
| `app/build.ps1` | Option de nom de fichier APK pour garder l’artefact V0. |
| `app/build/prototype001v1_debug.apk` | Artefact expérimental local. |

## Tests automatisés

Audit du dépôt · une suite Maven/JUnit JVM, centrée sur `application` et `model`. Aucune suite d’intégration ou d’instrumentation Android trouvée. Référence avant modification : 12 tests réussis. Suite complète après modification : **21 tests réussis, 0 échec, 0 erreur, 0 ignoré**.

| Couverture ajoutée | Résultat |
|---|---|
| Envoi unique de chaque saut en lecture et en pause, fin sans confirmation | Réussi |
| Absence et capacité manquante pour chaque direction, sans lancement | Réussi |
| Accès impossible et ambiguïté | Réussi |
| État transitoire, expiration et remplacement sans retarget | Réussi |
| 16 couples ordonnés de commandes concurrentes durant la disponibilité | Réussi |
| Suivant/Précédent pendant la confirmation de Play et de Pause | Réussi |
| Association conservée malgré un échec d’envoi, actualisation des capacités | Réussi |
| OFF et événements retardés | Réussi |
| Play concurrent pendant l’envoi de Suivant, puis Play admissible après la fin | Réussi |

Exécuter depuis la racine avec JDK 21, Maven et le SDK Android déjà configurés.

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype001v1_debug.apk
```

Le rapport Surefire est généré dans `app/tests/target/surefire-reports/`. Toute régression V0 détectée en recette doit conduire à un examen du manque de couverture, à un test de reproduction quand c’est possible, puis à la réexécution des suites et du scénario manuel.

## APK vérifié

Le manifeste compilé, la table de ressources et `application.properties` sont identiques octet pour octet à ceux de l’APK V0 de référence. Le package, le libellé, l’icône, les autorisations et la version Android restent identiques. L’identification du prototype se fait par le nom de fichier et son SHA-256. L’APK V0 d’origine a conservé son empreinte.

- Chemin · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype001v1_debug.apk`
- SHA-256 APK (33 246 octets) · `E4DE916CDBFD107DBAB39F15E42B07390AC78D3210CEA55ABC548DA12A4854A5`
- Alignement `zipalign -c 4` · réussi.
- Signature APK v3 · vérifiée. Certificat debug V0 SHA-256 `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`.

D8 signale toujours le niveau annoncé de prise en charge inférieur à `--min-api 35` et termine avec le code 0. Maven signale également le ciblage Java 8 obsolète, comme pour la V0.

## Risques et validation restante

Les tests JVM établissent les règles du relais avec des ports simulés. Ils ne valident pas la présentation des nouveaux boutons par Garmin, la disponibilité réelle des capacités Spotify ni le résultat audible. L’annonce de Suivant/Précédent sur une session liée peut affecter la présentation ou la sélection côté Garmin. La recette doit vérifier CA-V1-010 à 017 selon les scénarios applicables, notamment Précédent qui repositionne le morceau, Play/Pause à froid et sous verrouillage, ainsi que Spotify et Canal+ en pilotage direct, casque et volume. En cas de régression Play/Pause, FAI-V1-006 bloque l’intégration. Aucune installation ni commande ADB n’a été exécutée.
