# Faisabilité V1 — Prototype 02bis, durée de la piste

8 décembre 2026. APK expérimental compilé, signé et vérifié. L’affichage natif de la progression sur la Garmin Fenix E reste à observer. Le code V1-02 est conservé dans le commit `096ee68` et son APK conserve l’empreinte du rapport précédent. [Rapport V1-02](FEASIBILITY_V1_02_BUILD.md)

## Modification

La lecture s’appuie sur un seul objet `MediaMetadata` de la session Spotify observée. La source vérifie la présence de `METADATA_KEY_DURATION` et extrait le titre, l’artiste et la durée de cet objet. Seule une durée strictement positive est retenue. La session du relais publie ce triplet dans un objet neuf avec `Builder.putLong()`, en millisecondes. Une durée absente, égale à zéro ou négative est omise. [Clé Android de durée](https://developer.android.com/reference/android/media/MediaMetadata#METADATA_KEY_DURATION) · [Construction des métadonnées](https://developer.android.com/reference/android/media/MediaMetadata.Builder#putLong(java.lang.String,long))

La déduplication compare le triplet normalisé. Si la durée devient disponible, change ou disparaît pour le même titre et artiste, le relais actualise la publication. Un nouvel objet de piste sans durée remplace intégralement le précédent. Le repli en l’absence d’un nouvel objet conserve le dernier triplet en mémoire comme dans V1-02.

| Fichier | Modification |
|---|---|
| `app/src/com/androidmediarouter/app/model/TrackMetadata.java` | Durée facultative, validation et égalité du triplet. |
| `app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java` | Lecture de la durée dans le même instantané. |
| `app/src/com/androidmediarouter/app/infra/FallbackSession.java` | Ajout conditionnel de la clé de durée à la publication. |
| `app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java` | Six tests additionnels. |
| `app/build/prototype002bisv1_debug.apk` | APK expérimental local. |

Le code de publication du `PlaybackState`, le routage, l’association et la concurrence restent inchangés. Le prototype ne calcule pas la progression et n’ajoute ni minuterie, polling, Seek, persistance, permission ni dépendance.

## Résultats

**37 tests JVM réussis**, zéro échec, zéro erreur et zéro test ignoré. Les 31 tests précédents sont conservés.

| Couverture additionnelle | Résultat |
|---|---|
| Durée positive publiée sans conversion | Réussi |
| Durées absente, nulle et négative traitées comme inconnues | Réussi |
| Changement de piste avec sa propre durée | Réussi |
| Changement de piste sans durée, sans héritage | Réussi |
| Durée seule ajoutée, corrigée ou retirée et égalité dédupliquée | Réussi |
| Actualisation sans modification de l’état publié par le relais ni du verrou de concurrence | Réussi |

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype002bisv1_debug.apk
```

Le build utilise JDK 21 et les Build Tools 35.0.0. L’alignement et la signature v3 ont été revérifiés sur le fichier livré. Le manifeste compilé, les ressources et `application.properties` sont identiques octet pour octet à ceux du V1-02. Les avertissements D8 sur l’API 35 et javac sur la cible Java 8 des tests persistent.

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype002bisv1_debug.apk`
- SHA-256 APK (37 342 octets) · `16264A0061C39EBC77B8F942CECEB9978793B0AA88569B3B726F9EAF24567813`
- SHA-256 du certificat debug existant · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

## Recette restante

Lorsque Garmin sélectionne le relais, vérifier si la progression s’affiche et évolue nativement en lecture, s’arrête en pause et évolue correctement au changement de piste, y compris si la durée est absente. La cohérence publiée dépend de l’instantané fourni par Spotify et l’affichage dépend de Garmin. Les tests JVM couvrent le modèle et le suivi, tandis que le rendu sur la montre reste une vérification matérielle. **FAI-V1-006 reste bloquante** pour toute régression du routage V0 ou V1-01. Aucune installation ni commande ADB n’a été exécutée.
