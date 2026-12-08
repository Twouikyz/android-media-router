# Faisabilité V1 — Prototype 04, identité visuelle Android

8 décembre 2026. APK compilé, signé et vérifié localement. Le code V1-03 est conservé dans `6d7f4dd`. Son APK original a été versionné avant modification dans `ee84d5a` et garde le SHA-256 `CBA48AB11AB2E4EC28927A18445926A25B3E62313B515D61AB247CA1D457F658`. [Instructions](../PROJECT_INSTRUCTIONS.md) · [V0](SPECIFICATIONS.md) · [V1, révision 1.2](SPECIFICATIONS_V1.md) · [Rapport V1-03](FEASIBILITY_V1_03_BUILD.md)

## Libellé et icône

Le manifeste référence la ressource `app_name` de valeur exacte **Media Routeur**. L’écran principal reprend son titre d’Activity. La session de secours résout le libellé de l’application depuis le même manifeste. Le titre reste ainsi cohérent dans l’interface et les surfaces Android, avec priorité aux métadonnées reçues ou restaurées selon le parcours existant. [Libellés et icônes du manifeste](https://developer.android.com/guide/topics/manifest/manifest-intro/#iconlabel)

L’original déclaré dans la bibliothèque ChatGPT, dossier `/Poulpette/`, était présent dans `asset/Chibi poulpe musicienne aux cheveux turquoise.png`. Le fichier local correspond au nom et à la taille de référence, **1 924 135 octets**, et mesure **1 254 × 1 254 px**. Le SHA-256 relevé avant et après est `1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE`. [PNG original](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png)

Le premier plan est une copie PNG de **256 × 256 px**, obtenue par redimensionnement bicubique de l’image entière, sans recadrage, déformation ni recoloration. L’icône adaptative centre le dessin dans une zone de 50 dp avec des marges de 29 dp par côté sur la couche de 108 dp. Le fond bleu nuit `#19224A` remplit la surface masquée par le lanceur. Dans le contrôle local par cercle de rayon 33 dp, les seuls pixels du premier plan hors du cercle sont les coins noirs de l’original, dont aucun canal RGB ne dépasse 1 sur 255. Le niveau de détail à petite taille et le rendu du masque OxygenOS restent à vérifier sur l’appareil. [Icônes adaptatives Android](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive)

## Inventaire

| Fichier | Modification |
|---|---|
| `app/AndroidManifest.xml` | `versionCode` à 2, référence au libellé et à l’icône. |
| `app/res/values/prototype004_identity.xml` | Libellé et couleur de fond. |
| `app/res/mipmap-anydpi-v26/prototype004_launcher.xml` | Icône adaptative de lanceur. |
| `app/res/drawable-nodpi/prototype004_artwork.png` | Bitmap dérivé de l’original. |
| `app/src/com/androidmediarouter/app/exposition/MainActivity.java` | Titre de l’écran issu de l’identité Android. |
| `app/src/com/androidmediarouter/app/infra/FallbackSession.java` | Titre de secours issu du libellé Android. |
| `app/build.ps1` | Compilation des ressources avec AAPT2 avant l’assemblage. |
| `app/build/prototype004v1_debug.apk` | APK expérimental local. |

Le routage, la concurrence, le suivi des métadonnées, l’association de lecture, la persistance et les préférences ON/OFF sont inchangés. L’expérience d’icône Garmin reste réservée au V1-05.

## Vérifications

**50 tests JVM réussis**, zéro échec, zéro erreur et zéro test ignoré. Les 21 tests du relais, les 25 tests du suivi et les 4 tests du fichier de cache sont conservés sans changement. Les cas existants vérifient que l’absence de cache ou sa corruption n’entraîne aucune publication de remplacement et que le trio restauré ou reçu reste prioritaire, y compris face à une restauration tardive. Le contrôle complémentaire du titre vérifie la valeur `Media Routeur` dans les ressources compilées et sa lecture par le chemin d’activation de la session. Cette vérification locale ne remplace pas l’observation sur Android.

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype004v1_debug.apk
```

Le build réutilise JDK 21 et les Build Tools 35.0.0. L’avertissement D8 sur l’API 35 persiste. AAPT2 confirme la chaîne de ressources de l’icône, du manifeste à la copie PNG. La comparaison des manifestes compilés donne uniquement les trois changements attendus : code de version, libellé et icône.

| Contrôle | V1-03 | V1-04 |
|---|---|---|
| Package | `com.androidmediarouter.app` | Identique |
| Application, Activity et service | `.RelayApplication`, `.exposition.MainActivity`, `.infra.SessionAccessService` | Identiques |
| Autorisation et protection du service | `SYSTEM_ALERT_WINDOW`, `BIND_NOTIFICATION_LISTENER_SERVICE` | Identiques |
| Compile/min/target SDK | 35 / 35 / 35 | Identiques |
| Version Android | Nom `0`, code `1` | Nom `0`, code `2` |
| Signature vérifiée | v3, certificat debug existant | v3, même certificat |
| Alignement | Réussi | Réussi |

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype004v1_debug.apk`
- Taille · **168 599 octets**
- SHA-256 APK · `F5207AFE48B5916D73FD82530D78C465BFBA0847A3B893A82FD873CAEBE9D55A`
- SHA-256 certificat · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

Package, signature et code de version sont compatibles avec une mise à jour depuis V1-03 selon les contrôles locaux. La conservation effective de l’accès aux notifications, de l’autorisation de superposition, de l’intention ON/OFF et du cache sera vérifiée pendant cette montée de version. **FAI-V1-006 reste bloquante en recette.** Aucune installation ni commande ADB n’a été exécutée.
