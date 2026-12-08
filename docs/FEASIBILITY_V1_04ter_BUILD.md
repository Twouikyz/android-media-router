# Faisabilité V1 — Correctif V1-04ter de l’icône Android

8 décembre 2026. APK compilé, signé et vérifié localement. Le rendu rejeté du V1-04bis reste disponible dans son APK d’origine. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V1, révision 1.2](SPECIFICATIONS_V1.md) · [Rapport V1-04](FEASIBILITY_V1_04_BUILD.md) · [Rapport V1-04bis](FEASIBILITY_V1_04bis_BUILD.md)

## Composition

La couche de fond de l’icône adaptative utilise `@android:color/transparent`. L’aplat indigo a été retiré de la table des ressources. Le premier plan reprend le PNG détouré de la V1-04bis à l’identique. Ses coins transparents retirent le fond noir parasite, tandis que les contours sombres du personnage et les couleurs dessinées restent présents. Le PNG original dans `asset/` a gardé son SHA-256 `1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE`. [Image originale](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png)

| Éléments | V1-04bis | V1-04ter |
|---|---|---|
| Fond adaptatif | Indigo uni, `#4946CF` | Transparent |
| Emprise centrée sur la couche de 108 dp | 58 × 58 dp, soit 53,7 % du côté | **72 × 72 dp**, soit 66,7 % du côté et **+24,1 % en largeur** |
| Marge de la couche, par côté | 25 dp | 18 dp |
| Emprise dans la fenêtre nominale de 72 dp, avant masque | 80,6 % de la largeur | **100 % de la largeur** |
| Version Android | Nom `0`, code `3` | Nom `0`, code `4` |

Le format adaptatif Android est conservé. Le passage au plein cadre se fait par agrandissement uniforme autour du centre, sans recadrage supplémentaire du PNG ni déformation. Le contrôle visuel par cercle et carré arrondi ne montre ni cadre noir ni pastille colorée ajoutée. Le cercle de 72 dp coupe environ 17,5 % de la surface du premier plan pondérée par l’alpha dans cette simulation. Le rognage touche surtout les notes, le décor et les bords inférieurs. Le visage et le casque restent lisibles. La mise à l’échelle dépasse la zone de sécurité de 66 dp conformément à l’arbitrage. Le masque et les éventuels traitements du lanceur OxygenOS restent à vérifier. Aucune ressource legacy supplémentaire n’est nécessaire pour le SDK minimal 35. [Comparaison simulée](../app/build/prototype004terv1_comparison.png) · [Dimensions et masques Android](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive#design-adaptive-icons)

## Inventaire et validation

- `app/res/mipmap-anydpi-v26/prototype004_launcher.xml` référence le fond transparent Android et centre le dessin avec une marge de 18 dp.
- `app/res/values/prototype004_identity.xml` conserve le libellé et retire la couleur de fond.
- `app/AndroidManifest.xml` incrémente le code de version à 4.

Le PNG embarqué est identique au V1-04bis. Il contient **2 974 pixels entièrement transparents** et **1 218 partiellement transparents**, sur 65 536 pixels. AAPT2 confirme le fond transparent et le nom exact **Media Routeur**. Le package, les composants, les permissions et le certificat debug sont identiques. Les identifiants internes des ressources ont été réattribués par AAPT2 après la suppression de la couleur, sans changement du libellé ni de l’identifiant d’application. Le DEX et `application.properties` sont identiques octet pour octet au V1-04bis. Le routage, les commandes, les métadonnées et le cache n’ont pas changé.

**50 tests Maven/JVM réussis**, zéro échec, zéro erreur et zéro ignoré. Les suites comptent 21 tests du relais, 25 de suivi des métadonnées et 4 du stockage. L’alignement et la signature v3 ont été revérifiés sur les deux APK. L’avertissement D8 sur l’API 35 persiste.

```powershell
mvn -B -ntp -f app/tests/pom.xml test
powershell.exe -NoProfile -File .\app\build.ps1 -ApkName prototype004terv1_debug.apk
```

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\prototype004terv1_debug.apk`
- Taille · **168 599 octets**
- SHA-256 APK · `7D9E1D9EFD395C611CF536999DB7262632D0BF79D20B2CA54446CADCC2F19B13`
- SHA-256 certificat · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`

Aucun APK n’a été installé. FAI-V1-006 demeure bloquante en recette.
