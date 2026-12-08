# Faisabilité V1 — Prototype 02, titre et artiste

8 décembre 2026. Prototype expérimental compilé, signé et vérifié localement. Le V1-01, donné comme validé par les essais T-025 à T-035, est conservé dans le commit `f5fbcf1`. Son APK a conservé l’empreinte du rapport V1-01. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1](SPECIFICATIONS_V1.md) · [Rapport V1-01](FEASIBILITY_V1_01_BUILD.md)

## Suivi et isolation

- Quand la session de secours devient opérationnelle, un suivi indépendant s’abonne aux changements de sessions Android puis consulte la liste initiale. Il observe un unique token Spotify, sans dépendre d’une commande relayée ni de l’état Play/Pause. En cas d’absence ou d’ambiguïté, le suivi se détache du contrôleur. Toute perte de prérequis qui libère la session de secours arrête également le suivi.
- Le suivi lit les deux champs au premier contact et sur événement. Une notification de métadonnées déclenche une relecture de la session unique courante. L’identité de l’observation invalide les callbacks anciens. La destruction invalide également le token même si celui-ci est encore présent dans un instantané Android.
- Un objet Android `null`, une session manquante ou un accès en échec ne remplacent pas le dernier couple reçu. Un objet reçu avec des champs absents ou vides produit « Titre inconnu » ou « Artiste inconnu » selon le champ, y compris pour un couple entièrement inconnu. Les champs sont toujours pris ensemble. Le dernier couple normalisé existe uniquement en mémoire et survit à OFF/ON dans le même processus. Sans couple, la session garde son libellé de secours actuel, « Android Media Router ».
- Les données sont publiées sur la MediaSession de secours existante avec `setMetadata`. Un couple identique est ignoré sur la même session de secours. Une nouvelle session reçoit le dernier couple si disponible. OFF invalide le suivi immédiatement, puis ses abonnements sont retirés dans un événement distinct.
- L’abonnement et la publication sont séparés du chemin de commande. Les erreurs d’accès, de lecture, de publication ou de retrait sont cantonnées au suivi et journalisées sans contenu ni texte d’exception. Le suivi n’accède à aucun port de commande. Le relais Play/Pause/Suivant/Précédent, ses délais, ses règles de concurrence et son association de lecture restent ceux du V1-01.

Le prototype conserve le nom, l’icône, le package, les permissions et le service existants. Il n’ajoute ni persistance, ni polling, ni mécanisme de réveil Garmin. [Callbacks Android](https://developer.android.com/reference/android/media/session/MediaController.Callback) · [Lecture Android](https://developer.android.com/reference/android/media/session/MediaController#getMetadata()) · [Publication Android](https://developer.android.com/reference/android/media/session/MediaSession#setMetadata(android.media.MediaMetadata))

## Inventaire

| Fichier | Modification |
|---|---|
| `app/src/com/androidmediarouter/app/application/MetadataTracker.java` | Suivi indépendant, mémoire du dernier couple, invalidation et déduplication. |
| `app/src/com/androidmediarouter/app/model/TrackMetadata.java` | Couple normalisé et comparaison des valeurs. |
| `app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java` | Liste des sessions, callbacks séparés et lecture native du titre et de l’artiste. |
| `app/src/com/androidmediarouter/app/infra/FallbackSession.java` | Publication native sur la session existante et notification de son cycle de vie. |
| `app/src/com/androidmediarouter/app/RelayApplication.java` | Assemblage du suivi et affectation de ses événements au Handler principal. |
| `app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java` | Dix tests JVM additionnels. |
| `app/build/prototype002v1_debug.apk` | APK expérimental local. |

## Tests et build

La suite JVM complète passe **31 tests**, dont les **21 tests V1-01 inchangés** et **10 nouveaux tests**, avec zéro échec, erreur ou test ignoré. L’absence de tests d’intégration Android est acceptée pour cette étape.

| Couverture additionnelle | Résultat |
|---|---|
| Abonnement à l’activation avant toute commande, activation répétée | Réussi |
| Champs partiels, vides ou inconnus sans mélange | Réussi |
| Absence, ambiguïté et retour d’une session unique | Réussi |
| Remplacement, callbacks retardés et destruction avec token encore listé | Réussi |
| Couple identique ou objet nul sans republication | Réussi |
| OFF/ON, rappel tardif et arrêt avant démarrage différé | Réussi |
| Erreurs d’accès et de lecture, puis reprise par événement | Réussi |
| Échecs de publication et de retrait sans effet sur Play/Pause ou Suivant, ni journalisation du contenu | Réussi |

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype002v1_debug.apk
```

Le build réutilise JDK 21 et les Build Tools 35.0.0. L’alignement et la signature v3 ont été revérifiés sur le fichier livré. Le manifeste compilé, les ressources et `application.properties` sont identiques octet pour octet au V1-01. L’avertissement D8 sur l’API 35 et celui de javac sur la cible Java 8 des tests persistent.

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype002v1_debug.apk`
- SHA-256 APK (37 342 octets) · `C4C8FA636D9F53316DC61FF9B6718B1726F142D13164078AE3A3AB9DF2920AF7`
- Certificat debug existant, SHA-256 · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

## Risques et limites

FAI-V1-002 et FAI-V1-003 restent facultatives et leur comportement réel sur Garmin reste à observer. Vérifier l’affichage après changement de piste, la disparition de session et le rafraîchissement lors du réveil de l’écran par Garmin lui-même. Les accès Android restent exécutés sur le thread principal dans leurs propres événements. Les tests JVM vérifient l’isolation des exceptions et des chemins de commande, pas la latence des appels Android ni la sélection de source par Garmin.

FAI-V1-006 reste bloquante en recette. Vérifier Play/Pause V0 et Suivant/Précédent V1-01, notamment sous verrouillage et pendant les actualisations de métadonnées. Une régression V0 déclenche la révision de la couverture automatisée et le rejeu du scénario manuel. La dispense des essais Canal+ s’applique uniquement à la V1. Aucune installation ni commande ADB n’a été exécutée.
