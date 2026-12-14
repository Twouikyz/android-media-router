# Étape 03 — POC N3 T-055

**Décision à la clôture de l’[étape 03](FEASIBILITY_V1_5_MEDIA_SIMULATION.md)** — mécanisme hybride validé par l’utilisateur, API 35 retenue comme profil initial. Deux exécutions réussies dans un même démarrage vierge.

## Cadre expérimental

14 décembre 2026, Windows, Emulator 37.3.10, ADB 37.0.3, main, référence d’entrée d9b1593. Produit V1.0 code 6 construit par app/build.ps1. OpenJDK 21.0.2, Gradle 8.14.4, AGP 8.13.2, Build Tools 35.0.0, JUnit 4.13.2 dans le pilote uniquement pour les assertions N3. Profil MediaRouteur_API35 de T-052, Pixel 6, 3072 Mio, Android 15 Google Play x86_64 révision 9, accélération matérielle et SwiftShader. [Reproduction](SETUP_V1_5.md#poc-n3-t-055) et [matrice](TEST_STRATEGY_V1_5.md#référence-matérielle-et-portabilité-n3).

Le pilote com.androidmediarouter.testdriver s’instrumente lui-même. Il demande MEDIA_CONTENT_CONTROL via [UiAutomation](https://developer.android.com/reference/android/app/UiAutomation), puis vérifie la capacité par [getActiveSessions(null)](https://developer.android.com/reference/android/media/session/MediaSessionManager#getActiveSessions(android.content.ComponentName)). Un succès prouve l’accès effectif dans ce contexte shell uniquement. Le contrôle utilise les TransportControls du seul contrôleur du package produit. Aucun lien Java avec le produit.

Le lanceur com.spotify.music est une Activity originale sans audio. Avant la première session, seul le produit doit le lancer. Ensuite sendCommand et ResultReceiver suffisent pour configurer, lire et vider le journal partagé des callbacks sur le thread principal. Pas de service de contrôle, session parasite, AIDL ou réseau. IMMEDIATE pour le démarrage, MANUAL pour dissocier réception et confirmation. DELAYED introduirait une horloge supplémentaire. NO_RESPONSE peut être approché en retenant la confirmation, sans démontrer ici le timeout produit. Un défaut d’acquittement IPC échoue après 3 s, indépendamment de la lecture.

Sondage des conditions toutes les 50 ms, plafond nominal 32 s pour laisser au produit ses 30 s de recherche. Le journal cumulatif est comparé sur 1 s par pas de 100 ms pour détecter les doublons proches sur plusieurs cycles Binder. Fenêtre exploratoire sans garantie au-delà, distincte du délai de confirmation de 20 s. Deux passages séquentiels avec arrêt forcé du seul simulateur et nouveau processus instrumenté. Le relais et son cache peuvent survivre entre passages.

## Isolation et incidents d’outillage

Le contrôle local vérifie package et signature avec aapt et apksigner. Le SHA-256 complet inclut la signature. Toute différence avant réutilisation ou après installation est bloquante. Les installations interdisent le remplacement (-R). Le contrôle DEX lit les descripteurs dans l’unique DEX décompressé, car dexdump Windows a échoué sur le mapping de l’APK. Le compilateur de production avertit que son niveau maximal conseillé est 34. Aucun outil produit remplacé.

Le premier serveur ADB a signalé unauthorized. Utilisation d’un serveur dédié. Un essai sur données existantes a refusé une empreinte différente avant installation (paquet non identifié dans la sortie). Le script reprend désormais uniquement la définition matérielle T-052 dans un répertoire temporaire, sans effacer le profil existant. Six essais de refus synthétiques sans appareil. Confiance requise dans le SDK local, les sources et les builds locaux. Aucune preuve de coexistence avec un téléphone ni de résistance à un hôte compromis.

## Non-régression et coût

[Preuve N1/N2](../test-results/test055_regression_result.txt). Commandes Maven JaCoCo et Gradle de la procédure commune, avec `-p tests` depuis la racine pour Gradle. N1 rejoués après modifications, 50/50. N2 existants 5/5 en ordre normal puis 5/5 hors ligne en ordre inverse (62 s avec assemblage du simulateur puis 8 s). Aucun test V0/V1 modifié. Seuls les modules de test N3 sont ajoutés au projet autonome. Comparaison avec test054, même périmètre et mêmes compteurs avant/après :

| JaCoCo | Lignes | Branches | Méthodes |
|---|---:|---:|---:|
| N1 JVM, 17 classes | 459/500 | 247/301 | 78/81 |
| N2 classes produit hors R et BuildConfig | 279/908 | 93/468 | 70/184 |

Pas de couverture instrumentée du code en N3 pour préserver le binaire de production. N4 exclu par mandat. La recette V1.0 reste ouverte.

L’effort principal est la préparation système (clé ADB, démarrage vierge, autorisations, premier écran), suivie de la synchronisation IPC. Le simulateur est peu coûteux tant qu’il reste sans audio. Le coût marginal de nouvelles commandes est inférieur à celui d’une nouvelle image. Conserver N1 pour les règles et N2 pour le cycle simulé. Pour la suite envisager des scénarios isolés, des diagnostics par étape, des fenêtres adaptées aux délais métier et un adaptateur de préparation par profil. L’interface de configuration dépend notamment du texte du bouton, observé en capitales, et du lanceur Google. L’état du listener est contrôlé via dumpsys après démarrage du produit, la lecture immédiate du réglage sécurisé s’étant révélée insuffisante.

## Résultats et décisions

[Traces instrumentées et Logcat](../test-results/test055_n3_result.txt) · [Refus](../test-results/test055_isolation_result.txt). Les numéros ci-dessous désignent POC-N3-01 à 10.

| Point | Statut | Observations |
|---|---|---|
| F01 | Faisabilité démontrée | 01, 02, 03. Accès shell effectif, un token relais, quatre contrôles ciblés. Logcat identifie le pilote. Listener pilote inutile ici. |
| F02 | Faisabilité démontrée | 04, 06, 07. Orbit72684 puis Orbit89674, artiste N3 et 42 000 ms via callback et getter du relais. Deux tokens distincts, NEXT refusé pour sessions multiples, journal inchangé. Désactivation puis destruction observable et token neuf. Configuration dynamique des actions disponible, variation non exercée. |
| F03 | Faisabilité démontrée | 08. Lanceur système au premier plan, processus et session simulés absents. Logcat confirme deux conversions Pause vers Play et demandes de lancement. Un Play par lancement, génération 1. Play initial direct non essayé. |
| F04 | Faisabilité démontrée | Trois APK vérifiés, listener, overlay, configuration par l’écran produit, session de secours découverte sans intervention humaine. |
| F06 | Faisabilité démontrée | 02, 03, 05, 09. Après remise à zéro, exactement Pause, Play, Suivant, Précédent vers N3-1, séquences 1 à 4 et temps strictement croissants. Lecture maintenue avant confirmation Pause puis transitions pause et lecture observées. Deux N3_PASS, codes -1. |
| F07 | Faisabilité démontrée | 10. Cible explicite, profil isolé, six refus, empreintes installées concordantes, aucune classe pilote, simulateur ou JUnit détectée dans le DEX produit. Aucun appareil physique sollicité. |
| F09 | Faisabilité partiellement démontrée | Profil externalisé, scénarios indépendants du serial. Un seul système exécuté. Aucune conclusion sur OxygenOS ou une autre image. |

Durées en secondes sur le passage final, caches Gradle chauds. Compilation 7,061, vérification 1,083, démarrage 64,717, préparation 10,064. Réinitialisation et écran 3,833 puis 2,667. Instrumentation 10,020 puis 11,391. Collecte 2,334 puis 0,206. Aucun essai de stabilité prolongé.

Le maintien du pilote auto-instrumenté et du simulateur de même package sur émulateur isolé a été validé après le POC. La portée des scénarios à industrialiser reste à arbitrer. Spotify réel, Garmin, Bluetooth et autres images hors étude. Aucun besoin de modifier le produit identifié. Toute adaptation de compatibilité supplémentaire reste soumise à étude et décision utilisateur.
