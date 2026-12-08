# Media Routeur — Build applicatif V1.0

8 décembre 2026. APK compilé, signé et vérifié pour la recette applicative. Le prototype V1-05 clôt la phase expérimentale. Le présent build est la V1.0 applicative. [Instructions](../PROJECT_INSTRUCTIONS.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1, révision 1.2](SPECIFICATIONS_V1.md)

## Conservation des prototypes

Les APK V1 d’origine restent dans `app/build/` et sont versionnés en Git. Leurs empreintes correspondent aux rapports de build. L’archive `3c4d1d5` complète les archives antérieures `ee84d5a` et `fa14e70`. Le build intermédiaire V1-05 Android seul est également archivé. Le POC V0 et son APK local sont préservés.

| État | Sources | APK archivé et rapport |
|---|---|---|
| V1-01 | `f5fbcf1` | [APK](../app/build/prototype001v1_debug.apk) · [Rapport](FEASIBILITY_V1_01_BUILD.md) |
| V1-02 | `096ee68` | [APK](../app/build/prototype002v1_debug.apk) · [Rapport](FEASIBILITY_V1_02_BUILD.md) |
| V1-02bis | `ed056ff` | [APK](../app/build/prototype002bisv1_debug.apk) · [Rapport](FEASIBILITY_V1_02bis_BUILD.md) |
| V1-03 | `6d7f4dd` | [APK](../app/build/prototype003v1_debug.apk) · [Rapport](FEASIBILITY_V1_03_BUILD.md) |
| V1-04 | `cc9d331` | [APK](../app/build/prototype004v1_debug.apk) · [Rapport](FEASIBILITY_V1_04_BUILD.md) |
| V1-04bis | `fa14e70` avec le [patch de reconstitution](../app/build/prototype004bisv1_source.patch), vérifié contre cet arbre | [APK](../app/build/prototype004bisv1_debug.apk) · [Rapport](FEASIBILITY_V1_04bis_BUILD.md) |
| V1-04ter | `fa14e70` | [APK](../app/build/prototype004terv1_debug.apk) · [Rapport](FEASIBILITY_V1_04ter_BUILD.md) |
| V1-05 | `0407c5e` pour Android seul, `d799050` pour le prototype complet | [APK complet](../app/build/prototype005v1_debug.apk) · [APK intermédiaire](../app/build/prototype005v1_android.apk) · [Rapport](FEASIBILITY_V1_05_BUILD.md) |

## Icône finale

L’image a été produite à partir du PNG original de **1 254 × 1 254 px**, gauche/haut **115 px**, rectangle **1 024 × 1 024 px**, redimensionné uniformément à **256 × 256 px**. Le recadrage retire le bord noir de la source. Le PNG original est inchangé, SHA-256 `1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE`.

Les emprises **84, 96 et 108 dp** ont été simulées sur une fenêtre nominale de 72 dp, sous un cercle et un carré arrondi, avec le V1-05 à 72 dp comme référence. Le choix final de **108 dp sur 108**, sans retrait dans la couche, place le dessin jusque dans le milieu des arêtes. Le masque rogne le haut, les côtés et les coins. Le cadrage est centré sur le visage, avec le décor et une partie du casque hors champ. Le fond adaptatif est transparent. Aucun cadre noir, passe-partout ou aplat ajouté n’apparaît dans les simulations. Le masque et les traitements propres à OxygenOS restent à vérifier. [Aperçu comparatif](../app/build/MediaRouteur_V1.0_icon.png)

## Inventaire applicatif

- `app/AndroidManifest.xml` fixe `versionName=1.0` et `versionCode=6` et référence l’icône finale.
- Les trois anciennes ressources d’identité deviennent `res/mipmap-anydpi-v26/media_routeur_launcher.xml`, `res/drawable-nodpi/media_routeur_artwork.png` et `res/values/strings.xml`. Le libellé reste **Media Routeur**.
- `FallbackSession.java` retrouve la publication sans enrichissement de `0407c5e`. `OptionalDisplayIcon.java`, le bitmap expérimental, son test et son inclusion Maven sont retirés de la V1.0. Ils restent consultables dans l’historique V1-05. L’utilisateur a constaté que `DISPLAY_ICON` n’avait pas changé l’icône sur la montre. L’expérience est close.
- `app/build.ps1` génère par défaut `MediaRouteur_V1.0.apk`. Le DEX et `application.properties` sont identiques octet pour octet au build V1-05 Android seul.

## Conformité et couverture

| Exigences | Vérification locale et recette restante |
|---|---|
| Play/Pause V0, Suivant/Précédent, concurrence et association | DEX fonctionnel conservé. Tests sur absence, ambiguïté, action non disponible, session transitoire, remplacement, délais, OFF et les 16 paires de concurrence. Recette des commandes natives et relayées, à froid et sous verrouillage. |
| Suivi indépendant, titre/artiste/durée et progression | Tests sur session unique, événements, rappels obsolètes, normalisation et mises à jour de durée. Le couple état-position déjà éprouvé reste inchangé. Le rendu et la progression sur la Fenix E relèvent de la recette. |
| Cache persistant et activation ON/OFF | Tests sur déduplication, corruption, restauration tardive, ordre d’écriture et isolation. Format, emplacement et exclusion des sauvegardes distantes conservés. Vérifier la mise à jour Android, la restauration après redémarrage et la reprise sur OxygenOS. |
| Identité et compatibilité | AAPT2 confirme le nom et l’icône. Comparé au V1-05, le manifeste compilé ne diffère que par les versions. Package, composants, permissions et certificat sont identiques. |

**50 tests Maven/JVM réussis**, zéro échec, zéro erreur et zéro ignoré après `clean test`. La suite comprend 21 tests du relais, 25 du suivi et 4 du stockage. Les cinq tests retirés appartenaient exclusivement à l’expérience Garmin abandonnée. La couverture JVM ne remplace pas l’intégration Android. Toute régression V0 décelée en recette impose de revoir la couverture automatisée. **FAI-V1-006 demeure absolument bloquante.**

## APK vérifié

```powershell
mvn -B -ntp -f app/tests/pom.xml clean test
powershell.exe -NoProfile -File .\app\build.ps1
```

- APK · `C:\Users\twink\IdeaProjects\android-media-router\app\build\MediaRouteur_V1.0.apk`
- Versions · **1.0**, code **6**, compile/min/target 35.
- Taille · **156 313 octets**.
- SHA-256 APK · `5C8A3B06E6D68266EB7DBC3D12AB358A8EA2930D38F1736653811A000C005C99`.
- Signature APK v3 et alignement vérifiés. SHA-256 du certificat debug · `190124652CBC0EBD9BE51F7856B0704FE9EB0F4CB3B96548BD252F1175D20EA0`.

L’avertissement D8 sur l’API 35 et celui de javac sur la cible Java 8 des tests persistent. Aucun APK n’a été installé. La conservation des autorisations, des réglages et du cache sur le téléphone lors de la mise à jour ainsi que le cadrage OxygenOS restent à confirmer en recette.
