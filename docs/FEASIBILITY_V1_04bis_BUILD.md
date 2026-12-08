# Faisabilité V1 — Correctif V1-04bis de l’icône Android

8 décembre 2026. Correctif compilé, signé et vérifié localement. Le V1-04 reste disponible dans le commit `cc9d331`. Son APK conserve l’empreinte `F5207AFE48B5916D73FD82530D78C465BFBA0847A3B893A82FD873CAEBE9D55A`. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V1, révision 1.2](SPECIFICATIONS_V1.md) · [Rapport V1-04](FEASIBILITY_V1_04_BUILD.md)

## Comparaison graphique

| Élément | V1-04 | V1-04bis |
|---|---|---|
| PNG de premier plan | Copie opaque, coins noirs de l’original inclus | PNG RGBA. Fond noir contigu aux bords retiré et transition alpha sur la frange sombre. |
| Emprise centrée sur la couche de 108 dp | 50 dp, marges de 29 dp | 58 dp, marges de 25 dp, soit **+16 % en largeur**. |
| Fond adaptatif | Bleu nuit `#19224A` | Indigo uni `#4946CF`, proche du fond coloré de l’illustration. |
| Version Android | Nom `0`, code `2` | Nom `0`, code `3`. |

Le seul source est le [PNG original dans asset](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png), SHA-256 `1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE`, vérifié inchangé. Le traitement a sélectionné à partir du bord les pixels connectés dont le canal RVB maximum est inférieur ou égal à 16 sur 255. Il a réglé leur alpha à zéro et adouci la frange sombre sur deux pixels source avant redimensionnement bicubique à 256 × 256. Ce détourage local préserve les aplats et lignes sombres internes. Il conserve le fond coloré dessiné, les proportions et le cadrage de l’original.

Le PNG extrait de l’APK contient **2 974 pixels entièrement transparents** et **1 218 partiellement transparents**, sur 65 536 pixels. La comparaison visuelle avec une simulation circulaire de 72 dp montre une illustration plus grande, sans cadre noir apparent autour du panneau, et sans découpe des éléments dessinés dans cette simulation. Le rendu selon le masque du lanceur OxygenOS reste à vérifier sur l’appareil.

## Inventaire et validation

- `app/res/drawable-nodpi/prototype004_artwork.png` contient le nouveau premier plan.
- `app/res/mipmap-anydpi-v26/prototype004_launcher.xml` règle la marge à 25 dp.
- `app/res/values/prototype004_identity.xml` modifie seulement la couleur de fond.
- `app/AndroidManifest.xml` incrémente uniquement `versionCode` à 3.

Le manifeste compilé confirme **Media Routeur** et `com.androidmediarouter.app`. Les composants et autorisations sont identiques au V1-04. `classes.dex` et `application.properties` sont identiques octet pour octet, ce qui vérifie que le routage, les commandes, les métadonnées et le cache n’ont pas changé.

**50 tests Maven/JVM réussis**, zéro échec, zéro erreur et zéro ignoré. Les suites comptent 21 tests du relais, 25 de suivi des métadonnées et 4 du stockage. Le build a passé les contrôles d’alignement et de signature v3 avec le certificat debug existant. L’avertissement D8 sur l’API 35 persiste.

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype004bisv1_debug.apk
```

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype004bisv1_debug.apk`
- Taille · **168 599 octets**
- SHA-256 APK · `D7C908C2B9AFAE99889AEB27DABE43A09B81775190AA4F81BE7C274298F5258F`
- SHA-256 certificat · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

Aucun APK n’a été installé. FAI-V1-006 demeure bloquante en recette.
