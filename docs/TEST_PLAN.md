# Media Routeur — Plan de tests V1.5

**Plan validé par l’utilisateur · 14 décembre 2026 · Base Git `4600ed1`.** La [matrice validée](TEST_COVERAGE_MATRIX_V1_5.md) fixe le périmètre et les niveaux. Lot 1 clos après validation de T-060, de T-061 et des corrections R36 à R40. Lot 2 clos après validation de T-062 et T-063. Lot 3 au jalon N3 après validation de T-064 et T-065. T-066 accepté avec réserves. T-067 au jalon N1. Aucune candidate désignée.

[Préparation](#préparation) · [Lot 1](#lot-1) · [Lot 2](#lot-2) · [Lot 3](#lot-3) · [Lot 4](#lot-4) · [Lot 5](#lot-5) · [Livraison](#livraison)

## Préparation

1. Identifier la demande, le lot, les familles SC et les lignes du [§6 de la matrice](TEST_COVERAGE_MATRIX_V1_5.md#6-matrice-des-dispositions-identifiées) qui les citent. Lire les variantes du §7 et les appuis du §3 avant de choisir les données. Utiliser les tables [V0](SPECIFICATIONS.md) et [V1](SPECIFICATIONS_V1.md) comme oracles indépendants du code. Pour chaque branche noter état initial, événement, sortie attendue et effet interdit. Garder les inspections et les classes historiques.
2. Depuis la racine, relever `git status -sb`, `git rev-parse HEAD`, versions, configuration et SHA-256 des APK. Garder V1.0 code 6 comme témoin distinct de la candidate. Identifier aussi le commit des tests si différent. Appliquer [SETUP](SETUP_V1_5.md) pour les variables PowerShell, le JDK 21, le SDK et les caches. Préserver la clé et l’APK de référence.
3. Exécuter uniquement les niveaux autorisés au [jalon courant](TEST_STRATEGY_V1_5.md). Chaque lot ajoute des contrôles à la suite cumulative. Une exécution filtrée sert au diagnostic. Pour la validation, rapprocher la liste découverte des cas attendus, expliquer les absences, capturer les sorties avant tout nettoyage et appliquer les règles de [livraison](#livraison).

### Points de départ exécutables

| Niveau | Procédure actuelle | Contrôle immédiat |
|---|---|---|
| N1 | À la racine après initialisation SETUP, `& $mvn -B -ntp -f app/tests/pom.xml $repo clean org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report` | Vérifier le code de retour, les rapports Surefire dans `app/tests/target/surefire-reports/` et JaCoCo dans `app/tests/target/site/jacoco/`. |
| N2 | Depuis `tests/`, `.\gradlew.bat --console=plain :n2:cacheRobolectricSdk :n2:n2Coverage`, puis `.\gradlew.bat --offline --rerun-tasks :n2:n2Coverage` et la même commande avec `-PreverseOrder`. | Vérifier chaque sortie avant de poursuivre, archiver séparément `n2/build/test-results/testDebugUnitTest/` et `n2/build/reports/jacoco/n2Coverage/`. Confirmer dans les traces l’ordre réellement varié. Le mécanisme actuel concerne les expériences du POC. |
| N3 | [Reproduction T-055](SETUP_V1_5.md#poc-n3-t-055) après autorisation et contrôles du lot 3. | Deux passages du POC établissent un témoin technique. Le script ne lance pas encore les variantes proposées. |
| N4 | Feuille d’observation par passage du lot 5, sur matériel expressément autorisé. | Rattacher chaque geste aux seules propriétés observables et consigner les interruptions. |

### Réemploi et unités

Conserver les **86 N1** et les **10 N2**. Les lignes ci-dessous indiquent les appuis initiaux, le §4 de la matrice recense les extensions. Les clés ci-dessous renvoient aux méthodes, assertions et traces exactes de l’[index inverse](TEST_COVERAGE_MATRIX_V1_5.md#4-index-inverse-des-tests-et-preuves). Compléter par variantes indépendantes, sans remplacer un cas historique par une version moins exigeante.

| Support | Traitement proposé |
|---|---|
| [RelayTest](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java) | R1–R8 et R12–R21 pour le lot 1, R9–R12 et R20 pour la durabilité et le cycle. Réutiliser ports, file et compteurs. |
| [MetadataTrackerTest](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java) | M1–M10 pour abonnements et erreurs, M11–M16 pour durée et indépendance, M17–M25 pour stockage et courses. Piloter séparément les files métier et disque. |
| [MetadataCacheFileTest](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java) | F1–F4, conserver le contrat de lecture/écriture et compléter les entrées invalides sur fichiers temporaires. |
| [Robolectric053Test](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java) | Q1 ressources, Q2 conversion, Q3 découverte, Q4 commandes et rappels à étendre. Q5 ordonnanceur à garder. Runner JUnit 4 temporaire, hors chaîne Maven et APK. |
| [Smoke T-052](../tools/test052_smoke.ps1) et [T-055](FEASIBILITY_V1_5_N3.md) | Garder P52 comme diagnostic historique de version et d’instrumentation, distinct du banc isolé. Son attente du code 6 ne valide pas une nouvelle candidate. Réutiliser P00–P10 selon le lot 3. |
| [Recette V0](recette000_bilan.md) et observations V1 | Conserver les appuis H et V. Transférer les interdictions observables selon le §3 de la matrice et garder les effets physiques au lot 5. |

Sur 42 familles, **2 à conserver** ([SC-41](TEST_COVERAGE_MATRIX_V1_5.md#sc-41), [SC-42](TEST_COVERAGE_MATRIX_V1_5.md#sc-42)), **3 à créer** ([SC-01](TEST_COVERAGE_MATRIX_V1_5.md#sc-01), [SC-32](TEST_COVERAGE_MATRIX_V1_5.md#sc-32), [SC-40](TEST_COVERAGE_MATRIX_V1_5.md#sc-40)) et **37 à compléter**, dont SC-39. Ces nombres comptent les familles une seule fois indépendamment des méthodes et des passages. Les intitulés SC ci-dessous renvoient au contrat détaillé. Les lots répartissent les travaux, les niveaux complémentaires restent cumulatifs.

## Lot 1

**Protéger Play/Pause et les décisions métier.** Pour chaque ligne, recréer les ports et l’horloge, vider abonnements, résultats et compteurs, puis capturer le journal ordonné des appels, les échéances et l’état publié. Tester les deux ordres des événements simultanés sans imposer une priorité nouvelle.

| Familles | Opération N1 ou inspection | Vérifications à ajouter ou maintenir |
|---|---|---|
| [SC-01](TEST_COVERAGE_MATRIX_V1_5.md#sc-01) [SC-02](TEST_COVERAGE_MATRIX_V1_5.md#sc-02) [SC-03](TEST_COVERAGE_MATRIX_V1_5.md#sc-03) | À partir de R1, R5, R6, R12, séparer Play direct à froid et T-015 Pause sur liste accessible vide. Faire apparaître la cible transitoire puis prête. Refaire sur session présente puis changer son état nativement. | À froid un lancement, un Play, aucune Pause. À chaud garder le sens, sans lancement ni écho. Comparer association et publication avant et après confirmation. |
| [SC-04](TEST_COVERAGE_MATRIX_V1_5.md#sc-04) [SC-05](TEST_COVERAGE_MATRIX_V1_5.md#sc-05) [SC-06](TEST_COVERAGE_MATRIX_V1_5.md#sc-06) | R2–R4, R6, R12, R16, R18. Faire varier connexion, refus, perte d’accès et silence après envoi. Avancer juste avant, à et après chaque échéance, puis livrer un ancien rappel. | Distinguer refus immédiat, recherche et confirmation. Motif exact, ON maintenu, aucune conversion indue, libération sans renvoi puis nouvelle demande acceptée. |
| [SC-07](TEST_COVERAGE_MATRIX_V1_5.md#sc-07) [SC-08](TEST_COVERAGE_MATRIX_V1_5.md#sc-08) | R2, R7, R8, R15, R16, M3–M5. Introduire autre package, deux tokens, lecture impossible, destruction A puis B, notifier A après remplacement ou OFF. | Aucun choix sur ambiguïté ou erreur, aucun transfert. Vérifier désabonnement, secours PAUSED si association perdue, B accessible par nouvelle demande seulement. |
| [SC-09](TEST_COVERAGE_MATRIX_V1_5.md#sc-09) [SC-10](TEST_COVERAGE_MATRIX_V1_5.md#sc-10) [SC-11](TEST_COVERAGE_MATRIX_V1_5.md#sc-11) | R13–R21, R5, R8, M16, M25. Croiser les deux bits de saut avec lecture/pause, les changer avant envoi. Reprendre les 16 couples en disponibilité, injecter à la réentrée de chaque envoi puis pendant les deux confirmations × quatre concurrentes. | Compter 0 ou 1 selon capacité. Aucun saut ne lance ni n’attend un titre. Vérifier conservation de l’association, première échéance inchangée, aucune file, aucun doublon après vidage des rappels, y compris exception et annulation. |
| [SC-22](TEST_COVERAGE_MATRIX_V1_5.md#sc-22) [SC-27](TEST_COVERAGE_MATRIX_V1_5.md#sc-27) [SC-28](TEST_COVERAGE_MATRIX_V1_5.md#sc-28) | Déclencher activation et restauration sans commande. Examiner manifeste, stockage, diagnostics, imports, dépendances et contenu DEX de l’APK construit séparément. | Zéro lancement implicite. Rattacher chaque permission à son usage, rechercher exposition de média, réseau, sondage périodique, dépendances Android du cœur ou de test dans l’APK. Conserver références fichier/ligne et empreinte, compléter en N2/N3. |
| [SC-41](TEST_COVERAGE_MATRIX_V1_5.md#sc-41) [SC-42](TEST_COVERAGE_MATRIX_V1_5.md#sc-42) | Garder F2, ses huit combinaisons par réouverture, et Q5 au jalon N2 avec Looper suspendu. | Comparer les trios exacts, l’ordre à échéance égale et l’absence de tâche annulée. |

**Sortie.** Tous les N1 passent, les journaux distinguent demande, envoi et fin, et chaque case des tables de commande a un cas ou un complément de niveau explicitement tracé. Vérifier l’inspection et Q5 au jalon applicable avant validation technique.

## Lot 2

**Compléter le métier et les frontières JVM.** Pour N2 recréer Activity, sessions, doubles et Looper par cas. Détacher les callbacks, libérer les sessions et vérifier les files en sortie. Archiver états avant/après, événements et valeurs des vues.

| Familles | Manipulation | Oracle et limite |
|---|---|---|
| [SC-03](TEST_COVERAGE_MATRIX_V1_5.md#sc-03) [SC-04](TEST_COVERAGE_MATRIX_V1_5.md#sc-04) [SC-05](TEST_COVERAGE_MATRIX_V1_5.md#sc-05) [SC-07](TEST_COVERAGE_MATRIX_V1_5.md#sc-07) [SC-08](TEST_COVERAGE_MATRIX_V1_5.md#sc-08) [SC-09](TEST_COVERAGE_MATRIX_V1_5.md#sc-09) | Q2–Q5. Injecter états nul, transitoire, lecture et pause, masques variables, listes vide, unique, multiple puis remplacement. Avancer le Looper et annuler l’ancienne tâche. | Comparer phases, position, actions, token des deux adaptateurs et ordre des notifications. La dernière action du Shadow ne prouve ni livraison ni nombre de réceptions. |
| [SC-12](TEST_COVERAGE_MATRIX_V1_5.md#sc-12) [SC-13](TEST_COVERAGE_MATRIX_V1_5.md#sc-13) [SC-14](TEST_COVERAGE_MATRIX_V1_5.md#sc-14) | M1–M6, M9–M18, M20–M21, M24, F1–F2, Q3–Q4. Activer sans commande, changer chaque champ du même instantané, croiser textes absents/blancs ou présents et durée positive, absente, nulle ou négative. Répéter puis perdre la session. | Vérifier les libellés de V1 §4.3 et les clés Android, durée en ms ou omise. Distinguer objet nul et trio tout inconnu. Relire le dernier trio, compter publications et écritures, aucune valeur empruntée, commande ou confirmation induite. |
| [SC-15](TEST_COVERAGE_MATRIX_V1_5.md#sc-15) [SC-16](TEST_COVERAGE_MATRIX_V1_5.md#sc-16) [SC-17](TEST_COVERAGE_MATRIX_V1_5.md#sc-17) | F3–F4, M7, M9–M10, M16–M25. Corrompre une copie temporaire, laisser un fichier intermédiaire, inverser restauration et données neuves, injecter échec puis reprise entre OFF et ON. | Contrôler repli sans cache, ancienne valeur durable après écriture ratée, nouvel essai possible, aucune publication obsolète ni fuite. Rejouer Play/Pause pendant erreurs et vérifier la garde. |
| [SC-18](TEST_COVERAGE_MATRIX_V1_5.md#sc-18) [SC-19](TEST_COVERAGE_MATRIX_V1_5.md#sc-19) [SC-20](TEST_COVERAGE_MATRIX_V1_5.md#sc-20) [SC-21](TEST_COVERAGE_MATRIX_V1_5.md#sc-21) [SC-26](TEST_COVERAGE_MATRIX_V1_5.md#sc-26) [SC-39](TEST_COVERAGE_MATRIX_V1_5.md#sc-39) | R9–R12, R20, M7–M8 et Q1. Retenir puis accepter/refuser la sauvegarde, recréer le contrôleur. Simuler droit absent, retour de réglages, perte de liaison puis reprise. Vérifier aussi libellé et ressources. | OFF bloque pendant la transition, conserver l’intention durable sur erreur. Contrôler position, couleur et motif des [quatre états](SPECIFICATIONS.md#L215), Intent et actualisation au retour. Aucune activation double, ancien listener inopérant. |
| [SC-23](TEST_COVERAGE_MATRIX_V1_5.md#sc-23) [SC-27](TEST_COVERAGE_MATRIX_V1_5.md#sc-27) [SC-28](TEST_COVERAGE_MATRIX_V1_5.md#sc-28) | Simuler paquet absent puis disponible. Lire l’état et les diagnostics avec valeurs témoins, vérifier construction autonome et ressources d’origine. | Motif puis rétablissement au constat suivant, aucune autre cible, aucun contenu témoin dans les logs produit. |

**Sortie.** N1 puis N2 conformes aux jalons, mêmes verdicts en ordre inversé, vues et exceptions vérifiées par assertion. Lister les effets restant à prouver sur Android et les pannes non injectables.

### Préparation Robolectric du lot 2

Exécution du 15 décembre 2026 documentée dans [T-063](../test-results/test063_n2_result.txt). Garder Q1 à Q10 dans la même classe avec inversion par nom. Réutiliser les contrôleurs et le nettoyage de [Robolectric053Test](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java). Relever le niveau de chaque assertion dans la matrice avant de compléter l’index.

| Point de départ | Préparation et stimulus | Comparaisons à effectuer |
|---|---|---|
| Q2, Q3, Q4, Q5 | Préparer deux tokens et un paquet tiers. Modifier les masques de saut avant et après stabilisation, passer de A à A+B puis B. Notifier A après détachement. Piloter le Looper avant, à et après échéance. | Comparer les deux adaptateurs, les actions exposées et l’ordre des rappels. Conserver la distinction entre dernière action observée et livraison. Les 10 ms de Q5 ne qualifient pas les délais métier. |
| Q3, Q4 et M26 | Injecter un objet nul, un objet vide puis les combinaisons de M26 dans le contrôleur. Lire via [SpotifyMetadataSource](../app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java) et observer séparément [FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java) avant tout trio puis après remplacement. | Comparer titre, artiste, présence de la clé de durée et valeur positive en ms. Exiger le titre de secours avant données. Vérifier la disparition de l’ancienne durée sans altération de l’état de lecture. Si la sortie du Shadow est inaccessible, identifier la frontière non prouvée. |
| Q1 et R41 à R46 | Créer [MainActivity](../app/src/com/androidmediarouter/app/exposition/MainActivity.java) avec prérequis contrôlés. Retirer un droit à la fois, cliquer sur le bouton correspondant, modifier le prérequis puis reprendre l’Activity. Refaire avec paquet absent puis présent et liaison indisponible puis rétablie. | Comparer le texte, la position, les teintes et les boutons aux quatre états V0. Contrôler les actions ACTION_NOTIFICATION_LISTENER_SETTINGS et ACTION_MANAGE_OVERLAY_PERMISSION de [AndroidEnvironment](../app/src/com/androidmediarouter/app/infra/AndroidEnvironment.java). Après arrêt puis recréation, vérifier l’absence de mise à jour de l’ancienne vue et de motif périmé. |
| M30 à M34 et inspection | Utiliser des champs synthétiques identifiables, provoquer une erreur accessible et isoler les diagnostics produit des logs du banc. | Rechercher chaque témoin dans les messages, vérifier la reprise et consigner les erreurs impossibles à injecter. La lecture des logs JVM ne qualifie pas les journaux d’un appareil. |

Isoler préférences, droits simulés, sessions et files par cas. Conserver l’état utile à une recréation dans le seul scénario concerné. Vérifier la liste et l’ordre effectifs des méthodes dans les XML des deux passages forcés. Si une nouvelle classe est nécessaire, vérifier que le mécanisme d’inversion la couvre aussi. Documenter toute limite avant de proposer une dépendance ou une adaptation du produit.

### Rejeu et limites du lot 2

Après les N1 et au jalon N2 autorisé, appliquer les trois commandes de préparation et de rejeu indiquées en tête du plan. Capturer les XML avant le passage suivant. Vérifier dix noms distincts, mêmes verdicts et inversion exacte des deux listes forcées. Conserver le nettoyage par cas des sessions, de l’Activity et des réglages simulés.

- Q6 et Q7 complètent les changements de capacités et l’annulation aux frontières logiques. Le Shadow impose de vider puis repeupler la liste pour isoler B.
- Q8 traverse les 36 combinaisons de M26 et neuf variantes avec clé de durée absente. Q9 injecte une erreur de cycle du suivi. Le Shadow local relève les arguments de publication, sans client distant. La confidentialité des autres chemins d’erreur reste à vérifier.
- Q10 remplace temporairement le service de l’application par un RelayService utilisant AndroidEnvironment et une intention en mémoire. Rejouer les quatre états, le retrait puis le retour de chaque droit, la disparition du paquet et la recréation de la vue. Ne pas en déduire une preuve de reprise système ou de durabilité sur téléphone.

T-063 validé par l’utilisateur. Conserver les 86 N1 et 10 N2.

## Lot 3

**Qualifier le banc avant de créditer une preuve métier.** Réutiliser [run.ps1](../tests/n3/run.ps1), le [profil](../tests/n3/environments/api35.psd1), [Probe](../tests/n3/driver/src/main/java/com/androidmediarouter/testdriver/Probe.java) et [Fixture](../tests/n3/simulator/src/main/java/com/spotify/music/Fixture.java). Garder ADB pour l’orchestration, le pilote auto-instrumenté pour les TransportControls du relais, et `MediaController.sendCommand` avec `ResultReceiver` pour la cible synthétique. APK produit non instrumenté. Aucun moteur audio.

### Qualification de [SC-38](TEST_COVERAGE_MATRIX_V1_5.md#sc-38) et [SC-11](TEST_COVERAGE_MATRIX_V1_5.md#sc-11)

1. **Refus avant installation.** Sur hôte autorisé sans téléphone connecté, depuis la racine configurée, exécuter `powershell -NoProfile -File tests/n3/run.ps1 -Serial emulator-5556 -Refusals`. Exiger les témoins valides et 13 refus synthétiques (six de T-055, autre série émulateur, trois inventaires dangereux et trois résultats d’instrumentation invalides) et sortie 0. Une acceptation inattendue arrête le lot. Aucun essai de refus sur matériel.
2. **Témoin.** Profil MediaRouteur_API35 arrêté, ports 5041 et 5556 disponibles, Android 15/API 35 initial, image révision 9, sans compte ni Spotify réel. Après les validations N1 puis N2 et autorisation de la cible, lancer deux fois séparément la commande sans `-Refusals`, en arrêtant au premier échec. Contrôler inventaire, utilisateur 0, démarrage, AVD temporaire sans snapshot, packages, signatures, DEX et SHA-256 locaux/installés des trois APK. Refuser toute cible ambiguë ou tout paquet inconnu sans remplacement. Réserver `com.spotify.music` synthétique à cet AVD. Pour chaque invocation, exiger un seul N3_PASS et un seul code d’instrumentation −1 (contrôlés par le script), sortie PowerShell 0 et arrêt de l’instance. Comparer aux [refus](../test-results/test055_isolation_result.txt) et au [témoin](../test-results/test055_n3_result.txt).
3. **Isolation à qualifier.** Un seul témoin intégré par profil temporaire neuf. Les phases liées de T-055 constituent un seul cas. Vérifier l’absence de reprise des données du passage précédent. Rejouer chaque cas seul depuis un démarrage indépendant puis en ordre inversé. Vérifier droits, listener connecté, superposition, bouton réellement activé et HOME, PID, intention, sessions, tokens, cache et journal avant stimulus. Recréer le profil temporaire en cas de doute. Conserver seulement les données témoins du scénario de restauration. Refaire le contrôle de cible avant toute réinitialisation. Capturer l’état en échec avant nettoyage. Après interruption vérifier libération du port et reprise propre.
4. **Éprouver les observateurs.** Sur séquences synthétiques connues, vérifier qu’un ajout interdit dès le stimulus, un second ajout immédiat ou tardif, un mauvais token, un rejeu, une purge ou une rupture IPC empêchent tous un verdict OK. Passer aussi une séquence vide valide et un envoi unique. Rapprocher chronologie attendue et diagnostic obtenu. Cette qualification et la répétabilité sur démarrages distincts conditionnent l’utilisation des résultats.

[T-064](../test-results/test064_n1_result.txt) détaille les commandes hôte et les verdicts de [JournalCheck](../tests/n3/JournalCheck.java). T-064 validé. [T-065](../test-results/test065_n2_result.txt) consigne les trois passages N2 réussis. T-065 validé. Les deux démarrages indépendants autorisés ont été exécutés. Bilan accepté avec réserves avant extension du routage.

**[T-066 · qualification du 15 décembre 2026](../test-results/test066_n3_result.txt).** Les deux témoins ont abouti. Profils et identifiants de démarrage distincts, installations contrôlées, cinq réceptions par journal, aucune entrée supplémentaire sur les quatre fenêtres et nettoyage vérifié. Les SHA-256 du produit reconstruit diffèrent entre passages. Chacun correspond à l’APK installé lors de son passage. Les chronologies ActivityManager encadrent les stimuli à froid et concordent avec les PID observés. Elles ne garantissent pas la détection de tout processus éphémère.

**Réserves acceptées.** La première capture Binder auxiliaire est vide. Seul le second passage fournit les cadences et les latences par échange. Le contenu initial du cache du premier profil n’a pas été relevé. Pour toute reprise autorisée, vérifier séparément le démarrage effectif de la capture avant instrumentation et relever la présence de `no_backup/spotify-track.bin` avant stimulus. Conserver l’empreinte du DEX par construction si une comparaison binaire est requise. Aucun troisième passage automatique.

### T-067 · SC-01 et SC-02 à froid

Bilan T-066 accepté avec ses réserves. Aucun troisième témoin. [Contrôles hôte T-067](../test-results/test067_n1_result.txt). Après validation N1, N2 puis autorisation de la cible isolée, employer `powershell -NoProfile -File tests/n3/run.ps1 -Serial emulator-5556 -Cold`. Refaire les refus hôte avant la campagne (17 refus). Conserver la sortie complète et les journaux identifiés par scénario.

Construire une fois les trois APK. Comparer les empreintes installées à chaque démarrage. Exiger deux profils et boot_id distincts, cache absent, HOME, aucun processus ni session cible et J0 conditionnel vide pour chaque entrée. SC-01 envoie Play, SC-02 envoie Pause. Exiger un lancement suivi du seul Play N3-1 et les deux états PLAYING. Ne transférer aucun état entre les deux cas.

Le marqueur unique doit parvenir au fichier avant instrumentation. Les mesures IPC du pilote encadrent chaque appel jusqu’au retour et incluent son traitement local. Vérifier la séquence complète et rapprocher le PID du journal du démarrage puis de la disparition après arrêt contrôlé, avec inventaires indépendants. Ce contrôle positif utilise le lancement attendu du scénario. Une trace lacunaire, un arrêt non observé ou une chronologie indécidable interdit de créditer la preuve. Ce contrôle ne garantit pas la détection de tout processus éphémère.

**Bornes proposées pour validation avant exécution.** Recherche de 30 s, plafond technique de 32 s pour l’apparition de la session (2 s de marge de diagnostic). Après réception, surveiller le préfixe pendant 20 s de confirmation plus 3 s pour un échange en transit. La recherche a déjà abouti. Dernière lecture amorcée après la borne. Sondage à 100 ms pour limiter la charge, IPC plafonné à 3 s (maximum auxiliaire T-066 de 460 ms environ, mesure différente à confronter). Le plafond du pilote de 32 s au-delà du minimum protège contre un blocage. Les 10 s de lecture des marqueurs et de l’arrêt bornent uniquement la collecte hôte. Aucune conclusion au-delà de la fenêtre.

Après examen des preuves, poursuivre SC-03/06, SC-10/11 puis SC-04/05/07/08/09.

### Journal et fenêtres

**Paramètres validés par l’utilisateur pour le témoin N3 uniquement.** Ces valeurs ne fixent aucun seuil produit et ne se généralisent pas aux futurs scénarios. Le pilote lit toutes les 100 ms environ pendant les attentes, avec une dernière lecture amorcée après la borne négative. Chaque réception attendue est suivie par conservation du préfixe entre phases, y compris les confirmations MANUAL. Une entrée inattendue entre deux actions fait échouer la référence suivante. Après NEXT ambigu puis après remplacement, observer chaque fois 33 s depuis l’action pour éprouver le contrôle au-delà des 30 s de recherche potentielle et des 20 s de confirmation des envois déjà reçus. Les 3 s supplémentaires représentent un aller-retour maximal du banc, à confronter aux latences mesurées. Ce choix ne qualifie ni une recherche suivie d’un nouvel envoi ni tous les effets tardifs. Un IPC sans réponse en 3 s ou le dépassement du plafond de sondage de 32 s au-delà du minimum invalide la mesure. Pour chacun des deux démarrages, relever les latences effectives des appels Binder, les intervalles entre lectures et les durées des fenêtres à partir de l’horloge monotone. Signaler toute mesure indisponible. Confronter les marges aux observations avant de conclure.

Conserver séparément pour chaque passage l’identité du profil temporaire, les contrôles avant installation, la chronologie des processus à froid, J0 et les changements du journal, le résultat de l’instrumentation, la libération du port et la disparition du profil. Vérifier la continuité de la capture avant de conclure à une absence. Ne pas répéter ou prolonger le témoin sans motif documenté.

- Abonner les observateurs avant toute action. Noter temps monotone, PID, tokens et générations, états courants et journal cumulatif J0 par lecture `read` juste avant le stimulus. Vérifier le retour vide de `clear` si utilisé avant le cas. Le journal est commun aux sessions du processus. Contrôler indice, commande, génération N3 et temps de chaque entrée. Conserver les préfixes entre les phases.
- Pour une interdiction, toutes les lectures doivent égaler J0. Pour une livraison, attendre exactement J0 suivi de l’unique entrée attendue et conserver ce résultat jusqu’au terme. Aucun ajout sur une autre génération. Distinguer doublon pendant la tentative et rejeu après fin, annulation ou remplacement. Vérifier aussi les changements spontanés sans stimulus. Le pilote remplace le `quiet()` historique de T-055 par un contrôle cumulatif sans purge. Le PID, un identifiant aléatoire du processus et un compteur de purges identifient le flux. À froid, J0 vide est une hypothèse conditionnée par les contrôles ci-dessous.
- À froid, établir avant l’action l’absence de processus et de session. Suivre démarrages et disparitions sur toute la fenêtre avec une trace système continue à qualifier, puis récupérer le premier journal accessible. Deux sondages ne peuvent exclure un lancement bref. Toute lacune, purge ou perte du journal non compensée rend la propriété inconclusive.
- Relever les [délais actifs](../app/assets/application.properties). Pour [SC-05](TEST_COVERAGE_MATRIX_V1_5.md#sc-05), repérer le début de recherche et encadrer les 30 s. Pour [SC-06](TEST_COVERAGE_MATRIX_V1_5.md#sc-06), compter les 20 s depuis l’envoi, en bornant son instant entre stimulus et réception si nécessaire. En N1/N2 vérifier les frontières logiques. En N3 horodater l’événement positif et conserver une marge IPC/charge justifiée par les décalages mesurés. Une marge d’observation ne prolonge pas le délai produit.
- Pour chaque absence, surveiller depuis J0 jusqu’à la dernière échéance pertinente de l’ancienne tentative, puis couvrir les rappels en transit et la reprise. Après confirmation tardive, ouvrir une observation supplémentaire de ses effets. Sans borne métier, faire valider l’horizon par propriété avant exécution. Fixer un plafond technique distinct au-delà des opérations et observations prévues. Consigner les bornes effectives et diagnostiquer tout dépassement. Ni les 3 s IPC ni les 32 s de sondage du POC ne suffisent comme règle générale.

### Confirmation MANUAL

Pour [SC-03](TEST_COVERAGE_MATRIX_V1_5.md#sc-03) [SC-06](TEST_COVERAGE_MATRIX_V1_5.md#sc-06) [SC-10](TEST_COVERAGE_MATRIX_V1_5.md#sc-10) [SC-11](TEST_COVERAGE_MATRIX_V1_5.md#sc-11), partir d’une session unique associée et d’un relais synchronisé. Tester Pause depuis PLAYING puis, dans un cas indépendant, Play depuis PAUSED. Installer les callbacks d’état du relais, vérifier les états par lecture directe, appeler `manual` et relever J0.

| Phase | Stimulus | Preuve requise |
|---|---|---|
| Réception | Commander le relais une fois, retenir `confirm`. | Une seule entrée du bon sens. Cible et relais restent dans l’état initial, y compris dans les callbacks intermédiaires. L’acquittement IPC seul est insuffisant. |
| Protection | Après réception et avant confirmation, injecter séparément chacune des quatre commandes et une variation de métadonnées. | Ni nouvel envoi, ni publication anticipée, ni décalage d’échéance, ni ordre différé à la libération. |
| Succès | Dans une variante neuve, appeler `confirm` avec l’état attendu avant échéance. | Tracer réception, publication cible, mise à jour du relais puis commande suivante admissible reçue une fois. |
| Silence et retard | Sans confirmation, attendre le constat d’échec et la libération. Refaire avec confirmation après expiration, puis pendant une tentative distincte dont le résultat attendu est opposé. | ON et motif cohérents, aucun faux succès, rejeu ou acquittement de la nouvelle tentative. Distinguer actualisation native et résultat passé. Confirmer la nouvelle commande et vérifier le retour normal. |

P05 démontre la dissociation sur la cible et les états finaux. La surveillance continue du relais, la concurrence et les expirations restent à qualifier. Si l’ordre des observations est indécidable, conserver INC et compléter la chronologie par N1.

### Campagne de routage après qualification

| Familles | Variantes à isoler | Preuves complémentaires |
|---|---|---|
| [SC-01](TEST_COVERAGE_MATRIX_V1_5.md#sc-01) [SC-02](TEST_COVERAGE_MATRIX_V1_5.md#sc-02) | Depuis HOME sans cible, Play direct, puis T-015 Pause dans un autre démarrage. | Un lancement et un Play en première génération, aucun second ordre ni Pause, relais PLAYING. P08 ne couvre que la seconde entrée. |
| [SC-04](TEST_COVERAGE_MATRIX_V1_5.md#sc-04) [SC-05](TEST_COVERAGE_MATRIX_V1_5.md#sc-05) [SC-07](TEST_COVERAGE_MATRIX_V1_5.md#sc-07) | Maintenir une session transitoire puis stabiliser avant ou après expiration. Séparer refus d’accès, absence confirmée et ambiguïté par `add`. Exercer les quatre entrées. | Encadrer par deux inventaires, vérifier sens, motif, silence sur les deux tokens en ambiguïté, aucune conversion sur erreur. Après `disable`, seule une nouvelle demande peut repartir après échec. |
| [SC-08](TEST_COVERAGE_MATRIX_V1_5.md#sc-08) [SC-09](TEST_COVERAGE_MATRIX_V1_5.md#sc-09) | Sur session unique, varier `actions`, puis changer les capacités pendant attente. Préparer `add` puis `disable` avant `replace` qui libère les deux objets. Reprendre le contrôleur du successeur. | Vérifier le masque, les sauts autorisés une seule fois sans attente de titre, destruction de A, secours, rejet des événements obsolètes et commande neuve adressée à B. |
| [SC-10](TEST_COVERAGE_MATRIX_V1_5.md#sc-10) [SC-11](TEST_COVERAGE_MATRIX_V1_5.md#sc-11) | Rejouer les couples du lot 1 avec une barrière observable, y compris OFF et perte de session pendant tentative. | Conserver J0 et la fin de fenêtre sur chaque génération. Sans preuve de chevauchement, ne pas créditer la concurrence. La réentrée synchrone reste vérifiée en N1. |

**Sortie.** Refus, isolation, témoins positifs et négatifs, MANUAL et cas métier reproductibles avec chronologies exploitables. Examiner toute divergence selon l’ordre ou la charge. Deux passages du POC ne démontrent pas la stabilité prolongée.

## Lot 4

**Étendre les frontières Android.** Reprendre les préconditions du lot 3 par variante. Appliquer le journal et les fenêtres à chaque interdiction, y compris pendant préparation, interruption et reprise.

| Familles | Opération | Preuve de sortie |
|---|---|---|
| [SC-12](TEST_COVERAGE_MATRIX_V1_5.md#sc-12) [SC-13](TEST_COVERAGE_MATRIX_V1_5.md#sc-13) [SC-14](TEST_COVERAGE_MATRIX_V1_5.md#sc-14) [SC-15](TEST_COVERAGE_MATRIX_V1_5.md#sc-15) [SC-16](TEST_COVERAGE_MATRIX_V1_5.md#sc-16) [SC-17](TEST_COVERAGE_MATRIX_V1_5.md#sc-17) | Activer avec session préexistante sans commande, varier le trio en lecture puis pause. Rejouer les données du lot 2, perdre la session, basculer OFF/ON puis recréer le processus. | Comparer callback et getter du relais, contenu synthétique restauré et empreinte du cache si accessible. Aucune commande en retour, durée non héritée, ancien rappel sans effet. Une empreinte identique ne prouve pas l’absence d’écriture, utiliser le compteur N1. |
| [SC-18](TEST_COVERAGE_MATRIX_V1_5.md#sc-18) [SC-19](TEST_COVERAGE_MATRIX_V1_5.md#sc-19) [SC-20](TEST_COVERAGE_MATRIX_V1_5.md#sc-20) [SC-21](TEST_COVERAGE_MATRIX_V1_5.md#sc-21) [SC-39](TEST_COVERAGE_MATRIX_V1_5.md#sc-39) | Partir non configuré, terminer la configuration, couper depuis chaque état ON. Refuser puis révoquer séparément chaque accès, ouvrir les réglages, revenir, reconnecter le listener et notifier l’ancienne instance si possible. | Capturer vue et motif, intention après recréation, service et tokens. Au plus un relais, suivi arrêté sans accès, reprise sans doublon. Tester la réaction du produit séparément du routage avec droits acquis. |
| [SC-22](TEST_COVERAGE_MATRIX_V1_5.md#sc-22) [SC-23](TEST_COVERAGE_MATRIX_V1_5.md#sc-23) [SC-24](TEST_COVERAGE_MATRIX_V1_5.md#sc-24) [SC-25](TEST_COVERAGE_MATRIX_V1_5.md#sc-25) | Sans commande, ouvrir, restaurer, changer l’état natif, simuler absence/retrait puis retour du paquet. Distinguer interruption, crash autorisé, arrêt forcé et balayage. Redémarrer en ON puis OFF, observer avant ouverture et après déverrouillage. | Journal des processus, session et intention, aucun démarrage indu ni rejeu. Distinguer reprise système et reprise utilisateur. Ne pas exiger une récupération spéciale après arrêt forcé. |
| [SC-26](TEST_COVERAGE_MATRIX_V1_5.md#sc-26) [SC-27](TEST_COVERAGE_MATRIX_V1_5.md#sc-27) | Sur profils séparés, comparer installation propre et migration signée autorisée avec droits et cache témoins. Examiner manifeste, stockage, traces au repos et en activité. | Identité, réglages et dernier trio préservés en migration, aucune fuite de données. Le refus des APK inconnus reste actif. |

**Sortie et difficultés à arbitrer.** Confronter les constats à N1/N2 et conserver les cas non prouvés ouverts. La commande `metadata` actuelle fournit un trio complet fixe hors titre. Proposer d’abord des variantes du simulateur et du pilote pour données incomplètes, lancement retardé et rappels contrôlés. Pour un cache privé, une panne d’envoi, un refus d’écriture ou une migration incompatible avec l’installation sans remplacement, privilégier doubles existants et lecture publique. Étudier un protocole isolé pour les APK connus avant toute migration. Ne pas contourner les contrôles. Si une frontière reste inaccessible, présenter l’écart, les alternatives et leur coût avant décision sur tout outil, dépendance ou changement produit.

## Lot 5

**Préparer la recette physique.** Avant exécution obtenir l’autorisation matérielle et préciser les actions permises. Relever OnePlus Nord CE 3 Lite 5G, OxygenOS 15, versions de Garmin Connect, Fenix E, Spotify, Canal+ et casque de référence, APK, droits, récents, réseau, alimentation et volume initial. Ne jamais utiliser le simulateur sur téléphone. Aucun effacement implicite.

Ordre pratique proposé selon l’état disponible. Préserver une installation à migrer avant tout autre changement (MAT-C), puis enchaîner MAT-B et MAT-A avec la montre seule. Réutiliser la perte de session de MAT-A pour le contrôle de restauration compatible. Programmer MAT-D pendant une veille naturelle, MAT-E lors du changement de réseau, MAT-F en dernier. Regrouper les observations compatibles, rétablir les préconditions avant chaque branche et restaurer les réglages convenus en fin de passage.

Pour chaque geste noter heure, OFF/ON, source réellement choisie avant et après, effet sonore, état du lecteur, montre, délai perçu et incident. Attendre la stabilisation observable avant le geste suivant sauf concurrence explicite. Pour une absence, noter début et fin selon les règles du lot 3. Un trajet non obtenu ou non observable reste identifié comme tel. Distinguer une perception humaine d’un comptage Binder.

### MAT-A — Spotify et relais

[SC-01](TEST_COVERAGE_MATRIX_V1_5.md#sc-01) [SC-02](TEST_COVERAGE_MATRIX_V1_5.md#sc-02) [SC-03](TEST_COVERAGE_MATRIX_V1_5.md#sc-03) [SC-10](TEST_COVERAGE_MATRIX_V1_5.md#sc-10) [SC-17](TEST_COVERAGE_MATRIX_V1_5.md#sc-17) [SC-22](TEST_COVERAGE_MATRIX_V1_5.md#sc-22) [SC-29](TEST_COVERAGE_MATRIX_V1_5.md#sc-29) [SC-35](TEST_COVERAGE_MATRIX_V1_5.md#sc-35) [SC-36](TEST_COVERAGE_MATRIX_V1_5.md#sc-36)

1. Reprendre le témoin OFF sans autre lecteur actif. Passer ON sans ordre, vérifier le silence et relever si Garmin choisit le relais. Sans session Spotify, demander Play depuis la montre. Vérifier démarrage, son et état associé. Si une vraie Pause initiale survient, consigner T-015 séparément sans provoquer de campagne. Sa validation repose sur N1 et N3.
2. Repérer le trio, essayer Suivant puis Précédent en lecture et en pause si proposés. Comparer piste, son et montre après réveil, puis effectuer un changement natif écran éteint. Accepter le retour au début décidé par Spotify. Aucune répétition sur titre inchangé. Comparer Pause et reprise audibles.
3. Pendant une attente attestée, émettre une seconde commande. Relever l’absence d’interruption ou d’ordre différé et vérifier la prochaine commande après libération. Si la garde est impossible à observer, consigner la limite pour FAI-V1-006 et croiser les preuves N1/N3.
4. Après perte confirmée de session, contrôler secours, maintien du trio, OFF/ON sans lecture spontanée puis reprise explicite. Ne pas répéter les combinaisons synthétiques du lot 2.

### MAT-B — Sources natives

[SC-29](TEST_COVERAGE_MATRIX_V1_5.md#sc-29) [SC-30](TEST_COVERAGE_MATRIX_V1_5.md#sc-30)

Avec Garmin seule, relever en OFF puis ON Play/Pause, volume et destinataire sur Spotify natif puis Canal+. Comparer à source identique. Noter distinctement sélection Garmin et éventuelle interférence du relais. Ne pas forcer Canal+. Si une autre source est choisie, documenter le trajet direct inconclusif et les effets observables. Vérifier le retour au secours lorsque les sources disparaissent.

### MAT-C — Configuration et cycle de vie

[SC-17](TEST_COVERAGE_MATRIX_V1_5.md#sc-17) [SC-19](TEST_COVERAGE_MATRIX_V1_5.md#sc-19) [SC-20](TEST_COVERAGE_MATRIX_V1_5.md#sc-20) [SC-22](TEST_COVERAGE_MATRIX_V1_5.md#sc-22) [SC-23](TEST_COVERAGE_MATRIX_V1_5.md#sc-23) [SC-24](TEST_COVERAGE_MATRIX_V1_5.md#sc-24) [SC-25](TEST_COVERAGE_MATRIX_V1_5.md#sc-25) [SC-26](TEST_COVERAGE_MATRIX_V1_5.md#sc-26)

1. Sur état existant autorisé, relever version, droits, intention et trio avant mise à jour compatible. Comparer après installation, ouvrir le lanceur, contrôler simplement nom et lisibilité de l’icône par rapport au témoin validé. Noter toute régression visible pour CA-V1-002. Garder l’installation propre dans un contexte distinct autorisé, sans sacrifier les données du témoin.
2. Sur configuration initiale vérifier explications et fin de configuration. Observer absence de Spotify si disponible, refus ou révocation autorisée des droits un par un, motif, accès aux réglages et retour. Vérifier les quatre rendus, la désactivation, la reprise et l’absence de lancement spontané. Restaurer chaque droit avant le suivant.
3. Distinguer fermeture, perte du service, interruption et arrêt forcé autorisé. Relever état avant réouverture et reprise manuelle si nécessaire. Pour chaque intention ON puis OFF, redémarrer et déverrouiller, relever disponibilité et silence avant ouverture, puis intention et cache. Distinguer persistance indicative du trio après reboot et obligations de restauration du relais.

### MAT-D — Veille et ressources

[SC-01](TEST_COVERAGE_MATRIX_V1_5.md#sc-01) [SC-03](TEST_COVERAGE_MATRIX_V1_5.md#sc-03) [SC-31](TEST_COVERAGE_MATRIX_V1_5.md#sc-31) [SC-37](TEST_COVERAGE_MATRIX_V1_5.md#sc-37)

Protéger les récents selon la configuration de référence. Fermer l’interface, débrancher l’USB, verrouiller et noter la durée de veille naturelle convenue. Commander à froid puis à chaud, vérifier Play/Pause, reprise, son et absence d’ouverture récurrente. Consigner les interruptions OEM et le délai geste–effet. Séparer les mesures autorisées de CPU, mémoire et énergie sur périodes comparables de repos, lecture et arrêt. Noter charge, durée et mesures indisponibles. Aucune extrapolation d’un Doze forcé.

### MAT-E — Hors connexion et incidents

[SC-23](TEST_COVERAGE_MATRIX_V1_5.md#sc-23) [SC-34](TEST_COVERAGE_MATRIX_V1_5.md#sc-34) [SC-40](TEST_COVERAGE_MATRIX_V1_5.md#sc-40)

Vérifier en ligne un titre téléchargé. Couper le réseau avec accord en gardant Bluetooth, contrôler lecture locale à chaud puis à froid et Pause. Rétablir la connexion, confirmer reprise. Lors d’une mise à jour Spotify autorisée, relever version et redécouverte. Si une erreur interne identifiable survient, noter message du client, commande, résultat et retour à la normale sans redirection ni réparation par le relais. Sans incident, laisser cette branche non évaluée. La coupure réseau seule ne simule pas cette erreur.

### MAT-F — Bluetooth

[SC-32](TEST_COVERAGE_MATRIX_V1_5.md#sc-32) [SC-33](TEST_COVERAGE_MATRIX_V1_5.md#sc-33)

Un seul parcours court, de priorité basse. Comparer OFF puis ON dans les mêmes conditions. Observer la montre seule avec et sans Spotify, le casque Shokz seul puis leur coexistence. Mutualiser Play/Pause, variation de volume et déconnexion suivie de reconnexion automatique. Contrôler son, destinataire, maintien de l’intention et absence de lancement spontané. Relever les écarts par famille. Approfondir uniquement en cas d’anomalie. CA-003 reste bloquant.

**Sortie du lot.** Pour la construction des suites, vérifier les fiches et moyens d’observation des 22 familles matérielles sans anticiper la recette. Lors de l’exécution, rapprocher chaque verdict de la configuration réelle et signaler toute branche manquante. Aucun retrait de contrôle sans justification et validation explicite.

## Livraison

### Jalons et arrêts

- Après chaque changement de code, exécuter tous les N1 avant rapport. Vérifier, committer, pousser et comparer le SHA distant selon le [workflow](../PROJECT_INSTRUCTIONS.md). Attendre la validation explicite du rapport avant les N2 nominaux. Leur réussite conditionne la validation technique. Après correction reprendre le cycle.
- Cumuler N1 à N3 en fin d’évolution fonctionnelle. Signaler les déclencheurs anticipés pour interaction entre composants (N2), Android (N3), Play/Pause ou matériel (N4). Les autorisations matérielles restent distinctes. Hors recette finale, réutiliser seulement à code, dépendances, configuration et environnement inchangés.
- Au premier échec obligatoire, arrêter la progression, préserver les preuves et appliquer [AGENTS](../AGENTS.md). Une interruption du banc demande diagnostic et reprise depuis un état indépendant. Documenter les incompatibilités propres aux environnements Android optionnels pour arbitrage sans masquer une régression produit ou de référence.
- Après construction et validation des suites seulement, ouvrir le traitement autorisé de la [dette](TECHNICAL_DEBT_V1_5.md) selon les preuves du §8 de la matrice. Ensuite rejouer intégralement N1 à N4 sur la candidate finale. Vérifier séparément les 33 CA bloquants ou mixtes, ENF-V1-001 et FAI-V1-006. Toute preuve obligatoire manquante, inconclusive ou en échec bloque la validation finale. Soumettre les écarts de classe A et consigner les constats indicatifs. Attendre la validation utilisateur avant création et publication du tag final.

### Dossier de preuve

1. Conserver les sorties brutes par niveau, dont les sorties N3 dans `app/build/`. Avant toute attribution vérifier le numéro à trois chiffres dans [test-results](../test-results/), les scripts, les rapports et l’historique Git, variantes comprises. Distinguer les homonymes par campagne et version. En cas de doute suspendre l’attribution. Déposer les preuves versionnées exclusivement dans ce dossier sous `testXXX_[variante_]type.txt` ou `testXXX_type.txt`. Vérifier absence de collision, suivi Git et contenu utile, sans écrasement ni renommage.
2. Pour chaque variante consigner campagne, date, niveau, lot, SC, IDs concernés, méthode ou geste, version, SHA, empreintes, environnement, préconditions, commande exacte, attendu et interdit, chronologie réelle, fenêtres justifiées, résultat, limite et lien. Préserver la première défaillance et référencer séparément la reprise. Retirer les données privées de la sélection destinée au dépôt.
3. Mettre à jour l’index de la matrice dans les deux sens. Réévaluer F par disposition après qualification de toutes ses propriétés. Pour C conserver NE avant exécution, puis OK, KO, INC, MP ou NA selon le §2. Réinitialiser C pour chaque candidate en conservant l’historique. Une preuve partagée garde plusieurs renvois et un seul fichier.
4. Rapporter totaux découverts, réussis, échecs, erreurs, ignorés, tests modifiés et motifs, durées et manipulations. Comparer avant/après lignes, branches et méthodes à périmètre et exclusions explicites. Garder JaCoCo N1 et N2 séparés sans seuil numérique. Expliquer les valeurs indisponibles.

**À convenir avant les exécutions concernées.** Étalonner les marges et horizons sans borne métier, le nombre de répétitions et la collecte de processus. Qualifier l’injection d’erreurs et la migration isolée du lot 4. Convenir des droits matériels, du témoin de mise à jour et des observations de veille. Les regroupements et la répartition des niveaux sont acquis. Justifier tout ajustement avant mise en œuvre.
