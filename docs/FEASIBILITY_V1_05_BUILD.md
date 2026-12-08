# Faisabilité V1 — Prototype 05

8 décembre 2026. APK compilé, signé et vérifié localement. T-051 a transmis six commandes via le relais V1-04ter sans régression signalée. Le code et l’APK original V1-04ter sont archivés dans `fa14e70`. L’empreinte de cet APK reste `7D9E1D9EFD395C611CF536999DB7262632D0BF79D20B2CA54446CADCC2F19B13`. [Instructions](../PROJECT_INSTRUCTIONS.md) · [V0](SPECIFICATIONS.md) · [V1, révision 1.2](SPECIFICATIONS_V1.md) · [Rapport V1-04ter](FEASIBILITY_V1_04ter_BUILD.md)

## Icône Android

Le PNG original validé dans `asset/` mesure **1 254 × 1 254 px**. Son SHA-256 est resté `1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE`. Le nouveau premier plan prend le rectangle **x=115, y=115, largeur=1 024, hauteur=1 024 px**, depuis le coin supérieur gauche, soit 115 px de rognage sur les quatre côtés. Cette découpe retire physiquement les coins noirs de l’original. Redimensionnement bicubique uniforme à **256 × 256 px**, sans détourage ni déformation. Le dessin est présenté dans la même emprise de **72 × 72 dp** que le V1-04ter et remplit la fenêtre nominale. Le fond adaptatif reste transparent. [PNG original](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png)

Contrôle du composite à partir du recadrage avec le même centrage que l’APK. Les masques circulaire et carré arrondi ne montrent aucune bordure noire parasite ni marge entre leur contour et l’image. Les quatre coins du bitmap sont colorés et opaques. Le cercle rogne une partie du décor périphérique, tandis que le visage et le casque restent lisibles. Le rendu exact du lanceur OxygenOS reste à vérifier. [Aperçu comparatif du rendu](../app/build/prototype005v1_comparison.png)

Le commit **`0407c5e`** contient exclusivement le recadrage Android et le code de version 5. Son build intermédiaire a produit un DEX identique octet pour octet à celui du V1-04ter. Le commit suivant contient l’expérience Garmin, ses tests et ce rapport. Il peut être retiré indépendamment du correctif Android.

## Expérience Garmin

La session de secours ajoute le bitmap statique uniquement dans `MediaMetadata.METADATA_KEY_DISPLAY_ICON` via `MediaMetadata.Builder.putBitmap()`. Le bitmap est créé à partir du même rectangle de l’original et embarqué en PNG **128 × 128 px**, **43 175 octets** dans l’APK. En mémoire, le format demandé est ARGB_8888, soit **65 536 octets de pixels** hors en-têtes et éventuels coûts de transport. [Clé Android DISPLAY_ICON](https://developer.android.com/reference/android/media/MediaMetadata#METADATA_KEY_DISPLAY_ICON) · [Builder Android](https://developer.android.com/reference/android/media/MediaMetadata.Builder#putBitmap(java.lang.String,android.graphics.Bitmap))

Le chargement est paresseux, avec au plus une tentative par processus. La première publication intervient à l’activation de la session sur le libellé de secours. Les publications reçues ou restaurées reprennent la même icône sur une copie de leurs métadonnées déjà construites. Le titre, l’artiste et la durée restent ceux du trio fourni, sans modification de Spotify ni du cache. Un échec de décodage, d’ajout ou de publication de l’icône désactive l’enrichissement pour le reste du processus et laisse la publication de base se poursuivre. Ce repli couvre les exceptions visibles côté application. Il ne prouve pas qu’un client accepte ou affiche le bitmap.

Aucun code Connect IQ, protocole Garmin ou autre clé graphique n’est employé. La documentation Garmin consultée décrit un type d’icône pour les fournisseurs Connect IQ. Elle n’établit pas que le lecteur natif Fenix E consomme cette clé Android. [ProviderIconInfo Garmin](https://developer.garmin.com/connect-iq/api-docs/Toybox/Media/ProviderIconInfo.html)

## Inventaire

| Fichier | Modification |
|---|---|
| `app/AndroidManifest.xml` | `versionCode` à 5. |
| `app/res/drawable-nodpi/prototype004_artwork.png` | Premier plan Android recadré. |
| `app/assets/prototype005v1_display.png` | Bitmap expérimental statique de 128 px. |
| `app/src/com/androidmediarouter/app/infra/FallbackSession.java` | Ajout optionnel à la publication initiale et aux mises à jour des métadonnées. |
| `app/src/com/androidmediarouter/app/infra/OptionalDisplayIcon.java` | Chargement unique, réutilisation et repli en cas d’échec. |
| `app/tests/pom.xml`, `OptionalDisplayIconTest.java` | Cinq tests JVM du comportement optionnel. |
| `app/build/prototype005v1_debug.apk`, `prototype005v1_comparison.png` | Artefacts locaux de build et de comparaison. |

## Tests et vérifications

**55 tests Maven/JVM réussis**, zéro échec, zéro erreur et zéro ignoré. Les 50 tests existants sont conservés sans changement. Les cinq nouveaux vérifient la réutilisation de la même icône, la préservation des champs du trio lors du passage du secours à un trio restauré puis reçu, le décodage nul ou en échec, l’échec d’enrichissement et le repli si l’envoi enrichi est refusé. Les sources de suivi et de stockage du trio sont identiques au V1-04ter, et les tests de persistance et de concurrence ont été rejoués.

Le manifeste compilé ne diffère du V1-04ter que par le **code 4 → 5**. Le nom **Media Routeur**, le package `com.androidmediarouter.app`, les composants, les permissions, le nom de version `0` et les SDK 35 sont inchangés. La configuration embarquée est identique. Alignement et signature v3 vérifiés localement sur les deux APK avec le même certificat. L’avertissement D8 sur l’API 35 persiste.

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype005v1_debug.apk
```

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype005v1_debug.apk`
- Taille · **201 446 octets**
- SHA-256 APK · `E191F45C9716BFB45A073D9D9C63661A556228BBD44C4D6F181C0B3F2655ED2E`
- SHA-256 du certificat debug · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

Le rendu du lanceur et la présence éventuelle de l’icône sur la Fenix E demandent une validation matérielle. **FAI-V1-006 reste absolument bloquante.** Toute régression V0 constatée en recette impose une révision de la couverture automatisée. Aucune installation ni commande ADB n’a été exécutée.
