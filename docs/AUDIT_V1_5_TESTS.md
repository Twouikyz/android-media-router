# V1.5 — Audit initial des tests

13 décembre 2026. La V1.0, commit `f1aa06a`, est la référence. L’usage quotidien sans anomalie est un retour utilisateur. La recette manuelle reste ouverte. [Build V1](BUILD_V1.md) · [Bilan de recette V0](recette000_bilan.md) · [Spécifications V0](SPECIFICATIONS.md) · [Spécifications V1](SPECIFICATIONS_V1.md)

## Suite existante

La recompilation Maven et l’exécution instrumentée par JaCoCo ont donné **50 réussites, 0 échec, 0 erreur, 0 ignoré**. JUnit Jupiter 5.11.4 et Surefire 3.5.2. Les sorties Surefire XML et texte sont sous `app/tests/target/surefire-reports/`.

| Classe | Tests | Assertions et simulations |
|---|---:|---|
| `RelayTest` | 21 | Faux ports Spotify, session de secours, environnement et stockage, plus ordonnanceur manuel. Contrôle les commandes et leur nombre, les tentatives de lancement, échéances, publications et quatre états. Couvre configuration, persistance d’intention simulée, OFF, callbacks tardifs, absence/ambiguïté/transitoire, sélection et remplacement, échecs, Play/Pause, Suivant/Précédent et 16 paires de concurrence. |
| `MetadataTrackerTest` | 25 | Sources, sessions et stockage simulés, files disque et événements pilotées. Compare trios et séquences de publications, abonnements, lectures et écritures. Couvre null, champs inconnus, durée valide/invalide, changement, déduplication, OFF/ON, erreurs, cache et restauration tardive. Un port de commande vérifie l’isolation. |
| `MetadataCacheFileTest` | 4 | Fichiers temporaires réels sous Windows, sans Android. Vérifie remplacement d’un seul trio, huit combinaisons de champs, troncature/corruption et conservation de l’ancien enregistrement sur échec. |

La suite n’utilise ni Mockito ni classe Android en exécution. Le POM compile `application`, `model` et `infra/MetadataCacheFile.java`. L’assemblage, l’Activity, la session de secours, les adaptateurs Spotify/métadonnées, les permissions, le stockage ON/OFF Android et le `NotificationListenerService` sont hors mesure JVM. T-052 vérifie séparément le démarrage de l’instrumentation Android et l’identité de l’APK cible sur API 35. Il ne couvre aucun scénario de routage.

## Couverture initiale

JaCoCo 0.8.13 mesure **459/500 lignes (91,8 %)**, **247/301 branches (82,1 %)** et **78/81 méthodes (96,3 %)**. Le rapport HTML contient les classes et les lignes manquées, et le XML donne les compteurs lisibles automatiquement. Ce dénominateur ne représente que les classes JVM compilées. Aucun seuil n’est fixé.

| Classe principale | Lignes | Branches | Méthodes |
|---|---:|---:|---:|
| PlaybackRelay | 146/166 | 79/94 | 14/14 |
| RelayService | 91/100 | 68/90 | 14/15 |
| MetadataTracker et classes internes exécutables | 84/88 | 45/48 | 15/15 |
| MetadataCache | 31/33 | 7/8 | 8/8 |
| MetadataCacheFile | 32/34 | 5/8 | 3/3 |

Rapports locaux · [HTML](../app/tests/target/site/jacoco/index.html) · [XML](../app/tests/target/site/jacoco/jacoco.xml). Les tests de stockage n’établissent pas les propriétés du stockage OxygenOS. Les taux de couverture ne valent pas une couverture des critères de recette.

## Matrice exigences et stratégie

| Besoin | Preuve actuelle | Extension envisageable après validation |
|---|---|---|
| Play/Pause V0, T-015, pas de lancement spontané | JVM, y compris absence confirmée avec Pause → Play unique. T-015 matériel reste différé. | Contrôleur Android autorisé et source de test, vérifier callback explicite, absence de lancement spontané et commandes natives. |
| Suivant/Précédent, accès, capacités, concurrence, délais | JVM, quatre commandes, 16 paires pendant disponibilité et interactions avec la confirmation Play/Pause. | Étendre les frontières temporelles et refus pendant envoi/confirmation. Instrumenter callbacks et actions déclarées avec une session contrôlée. |
| Métadonnées, rappels obsolètes, durée, cache | JVM pour publication simulée et fichier réel. | Session Android contrôlée pour les champs publiés, cycle Binder et perte de session. Progression et rendu Garmin en recette physique. |
| ON/OFF, service, autorisations, cycle et réinstallation | JVM partiel sur états et stockage simulé. | API 35 instrumentée pour persistance réelle, connexion/déconnexion, révocation, reprise et `install -r` même package/signature. Tester OxygenOS séparément. |
| États, couleurs, lisibilité, écran de réglages | États du modèle seulement. | Espresso pour l’Activity et UI Automator pour transitions avec les réglages système. Tester couleur, libellé et motif séparément. |
| FAI-V1-006, pilotage natif, verrouillage et reconnexion Garmin | Tests de politique et preuves historiques distinctes. | Rejouer les scénarios matériels de non-régression. Toute régression V0 déclenche une révision de la couverture et le rejeu manuel. |

| Critères | Périmètre couvert par les preuves actuelles |
|---|---|
| V0 CA-004, 006, 021, 032 à 035 | Logique JVM de routage, concurrence, association et isolation des événements. T-015 et le comportement de la plateforme restent à constater en recette. |
| V0 CA-008, 009, 013, 016 à 018, 020, 026 à 029 | Modèle d’état, rétablissement et réglage simulé pour les chemins exercés. Persistance du réglage, permissions, service, couleurs et interactions réelles non couverts. |
| V0 CA-001 à 003, 005, 007, 010 à 012, 014, 015, 022 à 025 et 030, 036 | Pas de preuve automatisée de bout en bout. Couverture historique et limitations dans le bilan V0. CA-019 est retiré. CA-031 relève pour cette étape de la comparaison des APK. |
| V1 CA-V1-001 et 002 | Identité de l’APK vérifiée à la compilation et au test minimal. Affichage du nom et de l’icône dans les écrans Android et migration des données en recette. |
| V1 CA-V1-003 à 009 | CA-V1-006 couvert par les combinaisons JVM et fichier. CA-V1-004, 007 et 009 couverts partiellement par le modèle, le stockage et la restauration. Affichage Garmin, reboot et montée de version hors de cette mesure. |
| V1 CA-V1-010 à 018 et 020 | Logique JVM de commande unique, capacités, disponibilité, concurrence et indépendance des métadonnées. Le manifeste contrôle les permissions. Vérifications Android et matérielles restantes, dont le pilotage natif et la concurrence en recette. |
| V1 CA-V1-019 | Observations de ressources historiques. Aucune mesure comparative de performance pour cette étape. |

Une future application de test pourrait exposer des sessions Android contrôlables et générer capacités, erreurs et événements sans Spotify. Le filtrage actuel exige `com.spotify.music`. Sur un AVD dédié sans Spotify, une fixture isolée portant cette identité permettrait d’exercer ce filtrage, sans prétendre reproduire Spotify. Pour des tests d’adaptateur isolés, une configuration de test explicite est une autre possibilité à concevoir. Aucune fixture de ce type ni extension de suite n’est réalisée ici.
