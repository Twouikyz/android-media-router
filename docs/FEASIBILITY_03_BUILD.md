# MediaSessionDiagnostic V0.3 — Rapport de build

8 décembre 2026. T-011 bis a validé la reprise de Spotify avec la sonde au premier plan. La V0.3 permet de tester l’exception de lancement d’Activity en arrière-plan associée à l’autorisation `SYSTEM_ALERT_WINDOW`. [Protocole V0.3 et résultats antérieurs](FEASIBILITY_03.md)

## Modifications

- `AndroidManifest.xml` passe à la version 0.3 (code 3) et déclare `android.permission.SYSTEM_ALERT_WINDOW`.
- `src/com/example/mediasessiondiagnostic/MainActivity.java` ajoute le bouton « Réglages de la superposition ». Il ouvre `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` à la demande de l’utilisateur. Si la page est indisponible, l’Activity affiche le chemin de configuration manuelle. L’état affiché est relu via `Settings.canDrawOverlays()` à chaque retour au premier plan.
- `src/com/example/mediasessiondiagnostic/SpotifyAttempt.java` journalise `SYSTEM_ALERT_WINDOW=accordée` ou `non accordée` juste avant chaque demande de lancement de Spotify. Cette valeur n’est pas une condition d’envoi. Le chemin V0.2 permet ainsi de reproduire T-011 et T-011 bis sans accorder l’autorisation.
- `README.md` décrit la configuration V0.3. L’APK a été régénéré sous `build/`. Le package, le script, le JDK, les délais de 15 s et 10 s et la limite d’un Play par tentative sont ceux de la V0.2. Les documents de référence ont été préservés.

L’autorisation est accordée ou retirée manuellement depuis les réglages Android. Sur Android 11 et ultérieur, l’action peut ouvrir la liste des applications. La sonde ne crée aucune fenêtre de superposition. Le grant est utilisé pour l’expérience de lancement d’Activity uniquement. L’exigence distincte de fenêtre visible pour certaines exemptions de démarrage de foreground service ne s’applique pas à ce parcours. [Référence Settings](https://developer.android.com/reference/android/provider/Settings) · [Android 11](https://developer.android.com/about/versions/11/privacy/permissions) · [Exceptions BAL](https://developer.android.com/guide/components/activities/secure-bal) · [Restrictions FGS Android 15](https://developer.android.com/about/versions/15/behavior-changes-15)

## Build et vérifications

Le script `powershell.exe -NoProfile -File .\poc\MediaSessionDiagnostic\build.ps1` a terminé avec un code 0 sous OpenJDK 21.0.2 et Build Tools 35.0.0. `zipalign -c 4` a réussi. `apksigner verify --verbose --print-certs` indique `Verifies`, schéma **v3** et un seul signataire `CN=Android Debug`, identique à la V0.2. AAPT2 confirme le package `com.example.mediasessiondiagnostic`, la version **0.3**, le code **3**, les SDK compile/min/target **35**, `SYSTEM_ALERT_WINDOW` et le composant notification-listener.

- SHA-256 APK (20 883 octets) · `8A1D41F94A3D45BA231668C498200B1145799C449BD8578A3C41E8D66A872238`
- SHA-256 certificat · `2826c709db75079408e181c4d1a322a6d1c1bf65719f010b5e626c26f1701110`
- APK · `C:\Users\twink\IdeaProjects\android-media-router\poc\MediaSessionDiagnostic\build\MediaSessionDiagnostic-debug.apk`

D8 8.6.2-dev émet à nouveau l’avertissement selon lequel le compilateur ne prend pas en charge `--min-api 35`. La compilation et les contrôles de l’APK ont abouti avec la chaîne prévue.

## Procédure pour la campagne matérielle

```powershell
$adb = 'C:\Android\platform-tools\adb.exe'
& $adb install -r 'C:\Users\twink\IdeaProjects\android-media-router\poc\MediaSessionDiagnostic\build\MediaSessionDiagnostic-debug.apk'
& $adb shell am start -n 'com.example.mediasessiondiagnostic/.MainActivity'
& $adb shell dumpsys media_session
& $adb logcat -T 1 -v threadtime 'MSDiagnostic:V' 'ActivityTaskManager:V' 'MediaSessionService:V' 'MediaSessionRecord:V' '*:S'
```

Pour T-011 ter, vérifier que l’accès aux sessions est connecté, accorder manuellement la superposition à MediaSession Diagnostic, puis activer la session et la reprise sur Play. Avec la sonde sélectionnée, aucune session Spotify et l’écran déverrouillé, placer la sonde en arrière-plan et effectuer un seul appui. Corréler l’état d’autorisation journalisé, la décision BAL dans ActivityTaskManager, la nouvelle session, le Play unique, `PLAYING` et l’audio audible. Capturer un dump avant et après. Le retour de `startActivity` confirme seulement le retour de l’appel. Si BAL refuse le lancement, conserver les traces et arrêter cette branche. T-012 vérifie le retour au pilotage direct, T-013 la reprise après Canal+ puis sous verrouillage séparément. [Protocole détaillé](FEASIBILITY_03.md#5-essais-matériels-après-build-pilotés-par-chatgpt)

L’effet de l’autorisation sur OxygenOS 15 et sous verrouillage reste à mesurer. Aucune commande ADB n’a été exécutée pendant ce build.
