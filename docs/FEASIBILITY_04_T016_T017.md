# Faisabilité V0.4 — T-016, T-017 et risques du protocole accéléré

Date : 8 décembre 2026. Environnement : OnePlus Nord CE 3 Lite 5G, OxygenOS 15 (API 35), Garmin Fenix E, sonde V0.4. Ce document complète FEASIBILITY_04.md sans modifier SPECIFICATIONS.md ni le prototype.

## 1. T-016 — Arbitrage utilisateur

Le retrait volontaire de la sonde des applications récentes libère sa MediaSession (09:36:27.984), sans tuer son processus. Garmin Connect rouvre ensuite l'Activity par un Intent MAIN/LAUNCHER (09:36:38.589), sans callback Play ; Spotify ne démarre pas. Le dump final ne contient aucune session. Sources : test016_logcat.txt, lignes 11–17 et 28–33 ; test016_media_session.txt, lignes 29–30 ; test016_pid.txt.

L'utilisateur accepte le verrouillage manuel de la sonde dans les applications récentes et juge le scénario de balayage volontaire négligeable. T-016 est donc tracé et non bloquant pour ce scénario, conformément à DEC-013 et CA-012. Cela ne dispense pas de vérifier la continuité avec l'interface fermée lorsque la sonde est protégée, la persistance du réglage ON/OFF et la récupération après interruption involontaire. Ne pas convertir l'ouverture générique de l'Activity en commande Play. Aucun correctif spécifique au balayage volontaire n'est exigé à ce stade.

## 2. T-017 — Résultat de la simulation Doze

Protocole prévu : sonde ON, mode relais, verrouillage dans les applications récentes, Spotify arrêté par force-stop, écran verrouillé, USB connecté, `adb shell dumpsys battery unplug` puis `adb shell dumpsys deviceidle force-idle`. Le verrouillage des applications récentes n'est pas attesté indépendamment par les dumps. Le dump deviceidle final atteste `mForceIdle=true`, `mState=IDLE`, `mLightState=OVERRIDE`, `mScreenOn=false`, `mScreenLocked=true`, `mCharging=false` (état de charge simulé). Dernière entrée deep-idle 3 min 11 s avant ce dump. Garmin Connect et Spotify figurent dans les listes d'exemption ; la sonde n'y figure pas. Aucune modification volontaire de ces listes dans le protocole.

La sonde conserve le PID 23643 et la session MSDiagnostic/28 avant et après. Spotify est absent au départ ; nouvelle session Spotify/29 après le lancement autorisé par SYSTEM_ALERT_WINDOW. Quatre commandes Garmin sont reçues et relayées une seule fois chacune, avec états finaux observés PLAYING, PAUSED, PLAYING, PAUSED. Aucun blocage de la sonde constaté. Le dump final confirme les deux sessions actives et PAUSED à la même position. La trace Bluetooth supplémentaire KEYCODE_MEDIA_PAUSE après la première pause provient de com.android.bluetooth et non du relais ; périphérique et raison indéterminés.

| Tentative | Première trace Android | État observé chez Spotify | Intervalle |
|---|---|---|---|
| #1 Play à froid | 09:46:36.872 | 09:46:43.417 PLAYING | 6,545 s |
| #2 Pause | 09:46:58.643 | 09:46:59.032 PAUSED | 389 ms |
| #3 Play | 09:47:16.278 | 09:47:16.397 PLAYING | 119 ms |
| #4 Pause | 09:47:25.911 | 09:47:26.303 PAUSED | 392 ms |

Ces délais sont des intervalles dans les traces Android, pas des mesures de latence physique montre-audio. La lecture audible n'a pas été confirmée explicitement dans le message accompagnant les fichiers.

Sources : test017_deviceidle.txt, lignes 38–48, 85–124, 242–256 ; test017_media_session_before.txt, lignes 29–40 ; test017_media_session_after.txt, lignes 29–54 ; test017_pid.txt ; test017_logcat.txt, lignes 53–65, 130–132, 232–238, 245–288, 295–314.

Statut : fonctionnement sous Doze forcé validé pour le scénario observé. Persistance naturelle prolongée et récupération après mort du processus non validées. Le résultat ne démontre pas à lui seul l'inutilité d'un service dédié ni le besoin d'en ajouter un.

## 3. Registre des risques et limites de la procédure

- R-T017-01 — Représentativité : le Doze forcé accélère l'entrée en veille, pas le passage du temps. Il ne reproduit pas nécessairement les cycles prolongés, App Standby, le gel ou les arrêts propriétaires OxygenOS, ni la pression mémoire réelle. Risque de faux positif. Compléter lors d'un usage naturel de plusieurs heures sans USB, écran verrouillé et sans réouverture manuelle de la sonde. Consigner durée et réglages. Ne pas clôturer la persistance longue sur T-017 seul.
- R-T017-02 — Perturbation du téléphone : les commandes de simulation ont une portée système. Doze peut différer réseau, synchronisations, notifications dépendantes du réseau, tâches et alarmes d'autres applications. Le câble reste physiquement connecté malgré l'état de charge simulé ; cela peut différer des conditions réelles. Un oubli de restauration peut fausser les essais suivants ou le fonctionnement quotidien. Restaurer même après un échec et vérifier les états, voir section 4. Aucune dégradation persistante n'est démontrée.
- R-T017-03 — État artificiel de Spotify : le force-stop provoque la disparition de sa session mais n'est pas équivalent à une disparition naturelle après inactivité. Le comportement Garmin ou Spotify peut différer ; conserver ce biais dans les conclusions.
- R-T017-04 — Anomalies système observées : plusieurs avertissements DeviceIdleController `Tried to add unknown package to power save whitelist` à 09:44:46.584–585 ; décès de processus tiers à différents moments (dont lignes 50–51 et 160–174), et refus de permission OPLUS_COMPONENT_SAFE pour Spotify. Leur cause exacte et un lien causal avec la simulation ne sont pas établis. La lecture Spotify a néanmoins atteint PLAYING. Ne pas modifier les listes d'exemption ni les permissions pour corriger ces messages sans diagnostic. Conserver les traces pour comparaison si un problème apparaît après le test.
- R-T017-05 — Observabilité : un dump est un instantané. Le Doze forcé est attesté à la fin, sans échantillonnage continu de tous les états internes. Le PID et la session identiques établissent leur maintien dans cet essai, pas une garantie de survie illimitée. La restauration n'est pas attestée par les fichiers fournis, capturés avant les commandes de retour à la normale.

## 4. Restauration et contrôle avant tout nouvel essai

Commandes documentées officiellement par Android :

```powershell
adb shell dumpsys deviceidle unforce
adb shell dumpsys battery reset
adb shell dumpsys deviceidle > C:\Android\test017_deviceidle_restored.txt
adb shell dumpsys battery > C:\Android\test017_battery_restored.txt
```

Contrôler `mForceIdle=false` et la cohérence de l'état de charge avec la connexion physique ; vérifier que la batterie n'est plus en mode de simulation (absence de message indiquant que les mises à jour sont arrêtées, si affiché). Le mode IDLE peut être normal en veille naturelle ; ne pas exiger ACTIVE en toutes circonstances. Les deux commandes de restauration sont à exécuter même après un échec. La vérification est à effectuer par l'utilisateur : aucune exécution sur le téléphone ni preuve de restauration n'est fournie à ce stade. Si un problème apparaît, contrôler ces états en premier, puis comparer en conditions naturelles avant attribution au prototype.

Source officielle : https://developer.android.com/training/monitoring-device-state/doze-standby (section Test with Doze and App Standby). App Standby est un mécanisme distinct, non simulé dans T-017. Si testé séparément, relever l'état initial, prévoir une restauration et ne pas assimiler cet essai à une inactivité naturelle.

## 5. Suite de faisabilité

Maintenir la V0.4 sans modification pour l'instant. Intégrer ces risques et l'arbitrage T-016 au bilan final. Validation longue naturelle à compléter pendant l'usage habituel ; pas besoin de bloquer les autres essais pendant ce temps. Les essais Bluetooth, démarrage automatique, interruption involontaire et respect de l'arrêt volontaire restent à traiter ; les choix de cycle de vie seront arbitrés à partir des résultats. Aucune nouvelle permission, modification de code ou spécification autorisée par le présent document.

Convention des nouveaux fichiers : `testXXX[variante]_type.txt` (ex. `test017bis_logcat.txt`). Les anciennes traces restent inchangées.
