# MediaSession Diagnostic V0.5

APK expérimental pour éprouver l’autonomie du relais via le service d’accès aux sessions. Voir le [protocole matériel](../../docs/FEASIBILITY_05.md) et le [rapport de compilation](../../docs/FEASIBILITY_05_BUILD.md).

## Compilation sous Windows

Depuis la racine du dépôt, avec OpenJDK 21.0.2, la plateforme Android 35 et les Build Tools 35.0.0 installés.

```powershell
powershell.exe -NoProfile -File .\poc\MediaSessionDiagnostic\build.ps1
```

Le script accepte `-Jdk` et `-Sdk` pour des installations ailleurs que dans `%USERPROFILE%\.jdks\openjdk-21.0.2` et `%LOCALAPPDATA%\Android\Sdk`. Il vérifie la signature et l’alignement avant de publier `build/MediaSessionDiagnostic-debug.apk`. Conserver `build/debug.jks` localement pour signer les mises à jour du prototype avec la même clé. Cette clé sert uniquement au diagnostic.

## Session et journal

L’intention ON/OFF et le mode sont persistés, avec OFF et diagnostic comme valeurs initiales. ON publie le titre « MediaSession Diagnostic » et l’état de secours `STATE_PAUSED` lorsque le service est connecté et que les prérequis sont satisfaits. En mode relais, la sonde publie ensuite l’état fourni par la session Spotify liée. Fermer l’Activity laisse la session au service. OFF, déconnexion ou destruction du service la libèrent.

Le journal affiche les 200 dernières entrées du processus et les envoie à Logcat sous le tag `MSDiagnostic`. L’effacement concerne l’affichage. Les compteurs et le journal en mémoire repartent de zéro quand le processus redémarre.

- `CALLBACK` désigne un appel au callback de session. Seuls `onPlay` et `onPause` alimentent leurs compteurs respectifs.
- `KEY_RAW` désigne une livraison à `onMediaButtonEvent`. Pour l’action, `0` correspond à DOWN et `1` à UP. Un événement présent est consommé en mode diagnostic et déclaré non traité en mode relais. La méthode n’appelle pas `super` et ne synthétise aucun callback ni incrément de compteur.
- L’identité affichée provient de `getCurrentControllerInfo()` pendant le callback. Elle peut désigner un intermédiaire système. Les deux catégories décrivent les livraisons observées et peuvent correspondre à un même geste émis indépendamment par le contrôleur.

La publication de la session peut modifier la sélection Android ou Garmin. En relais, seules les actions Play et Pause sont publiées, selon les capacités de Spotify, avec Play seul en secours. Les essais sur appareil doivent établir le sort des commandes remises à la sonde.

## Relais Spotify

Accorder manuellement l’accès aux notifications à MediaSession Diagnostic, y compris pour le diagnostic. Pour tester le relais autonome, accorder aussi l’autorisation de superposition et activer les deux interrupteurs. Vérifier l’état connecté et opérationnel. Le service emploie l’accès aux notifications pour l’API des sessions multimédias.

Un `onPlay()` ou `onPause()` déclenche une tentative. Pause devient Play uniquement si la première lecture autorisée ne trouve aucune session Spotify active. Le journal `SPOTIFY` distingue le lancement, la commande, la confirmation et les états publiés. Les fenêtres de disponibilité (15 s) et de confirmation (10 s) sont définies dans `SpotifyRelay.java`. L’association à la session Spotify continue après la tentative.

Pour l’essai de lancement en arrière-plan, ouvrir « Réglages de la superposition », sélectionner MediaSession Diagnostic et accorder manuellement l’autorisation. L’écran affiche son état au retour et le journal le relève à chaque demande de lancement. La sonde ne crée aucune fenêtre de superposition.
