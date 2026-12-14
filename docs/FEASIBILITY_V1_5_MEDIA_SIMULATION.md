# Media Routeur V1.5 — Faisabilité de la simulation multimédia

**Étape 03 terminée et validée par l’utilisateur le 14 décembre 2026.** La validation porte sur le périmètre démontré dans la synthèse `c0590b3`, établie sur la base de `95a6d77`.

## 1. Décision validée

**Retenir ensemble C pour les intégrations JVM et A pour les échanges entre processus sur émulateur isolé.** Le premier niveau permet de contrôler les entrées et l’horloge des adaptateurs. Le second permet de compter les commandes effectivement reçues par une session Android et de distinguer leur réception de la confirmation de lecture. Les expériences ont utilisé le produit existant. Aucun changement de production nécessaire à cette combinaison n’a été identifié.

Le point décisif est observable. Dans [F05.4](FEASIBILITY_V1_5_ROBOLECTRIC.md), la dernière action change mais le callback de session reçoit zéro commande. Dans [T-055](../test-results/test055_n3_result.txt), après remise à zéro, le journal de la cible contient Pause, Play, Suivant, Précédent, numérotés de 1 à 4, avec des temps strictement croissants. Cette différence justifie le coût du N3 pour les propriétés de livraison. Elle ne démontre ni l’équivalence avec Spotify ni la couverture complète de Play/Pause.

L’utilisateur accepte les limites de la section 6 pour clore l’étude. Elles restent à prendre en compte pendant la conception et la mise en place des suites définitives. Aucun POC supplémentaire n’est demandé. La [stratégie](TEST_STRATEGY_V1_5.md) consigne les choix validés. Les suites définitives restent à construire et à valider. La recette fonctionnelle V0/V1 demeure ouverte.

## 2. Comparaison des quatre solutions

Les coûts de mise en œuvre et d’entretien sont des estimations relatives. Pour B et D, ils reposent sur les dépendances prévisibles, sans mesure expérimentale.

| Solution et besoin | Expérience et avantage | Limites, risques et impact produit | Mise en œuvre / entretien et recommandation |
|---|---|---|---|
| **A · Simulateur `com.spotify.music`** — exercer le filtre réel et observer la destination des commandes | [T-055](FEASIBILITY_V1_5_N3.md) a exercé lancement, états, trio, commandes, ambiguïté et remplacement avec l’APK de production intact. Le journal de réception est contrôlable. | Pas d’audio ni de client Spotify réel. Conflit d’identité avec l’application authentique. Réserver le simulateur à un AVD isolé sans Spotify, refuser tout remplacement de paquet inconnu. | Moyenne à élevée pour préparer Android et synchroniser les processus / moyenne par profil, faible pour le simulateur simple. **Retenir en N3** avec ces limites. |
| **B · Package distinct et configuration de test** — dissocier les identités | Variante envisagée dans l’[audit des tests](AUDIT_V1_5_TESTS.md), sans POC. Éviterait la collision de package et faciliterait une substitution ciblée. | Le filtrage actuel exige le package Spotify. Il faudrait étudier une configuration spécifique ou un point d’injection. Risque d’écart entre le montage et l’APK livré, impact produit indéterminé. | Moyenne à élevée pour concevoir et vérifier la substitution / moyenne pour maintenir la parité. **Garder en réserve** si une limite concrète de A apparaît. |
| **C · Robolectric sur JVM** — piloter composants, ressources, états et temps logique | [T-053](FEASIBILITY_V1_5_ROBOLECTRIC.md) et [T-054](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md) ont exercé cinq expériences, y compris hors connexion et en ordre inverse. Entrées précises, sans modification du produit. | Les Shadows simplifient certaines notifications et autorisations. Dernière action observable, historique du transport absent. Risque de conclure à tort à une livraison Binder. | Faible pour réutiliser les montages / moyenne pour la compatibilité des outils et les cycles complexes. **Conserver en N2** sans y reproduire artificiellement Binder. |
| **D · Spotify réel sur émulateur** — explorer l’interopérabilité avec le client distribué | Aucun essai Spotify sur AVD. L’[image Google Play](AUDIT_V1_5_ENVIRONMENT.md) offre une piste d’installation sous réserve de disponibilité. Avantage potentiel de fidélité au client. | Disponibilité, compte, réseau, version et état de lecture à maîtriser. Peu de contrôle sur les callbacks internes. Aucun changement produit identifié a priori. Le matériel Garmin reste hors de portée. | Mise en œuvre incertaine, potentiellement élevée / entretien élevé en raison des dépendances externes. **Option exploratoire**, hors du socle reproductible. |

## 3. Bilan des points F01 à F10

« Démontrée » s’applique au périmètre observé. « Partiellement démontrée » indique qu’une partie du besoin reste ouverte. « Non démontrée » qualifie une propriété que les observations ne permettent pas d’établir. « Non évalué » indique l’absence d’essai dédié. Le caractère optionnel est une décision de périmètre indépendante du résultat.

| ID | Conclusion | Preuve et portée |
|---|---|---|
| F01 · Pilotage direct | Démontrée | [T-055, 01 à 03](../test-results/test055_n3_result.txt). Accès effectif sous identité shell, contrôleur unique du relais, quatre commandes ciblées. Aucun droit ordinaire d’application déduit. |
| F02 · Substitution de Spotify | Démontrée pour la session contrôlée | [04, 06 et 07](FEASIBILITY_V1_5_N3.md). Trio lu par callback et getter, deux tokens, Suivant refusé sans réception supplémentaire observée, destruction puis nouveau token. Variation des actions non exercée. |
| F03 · Lancement sans session | Démontrée sur le chemin Pause vers Play | [08 et Logcat](../test-results/test055_n3_result.txt). Lanceur au premier plan, processus et session cibles absents, un Play observé par lancement. Play initial direct non évalué. |
| F04 · Préparation automatisée | Démontrée sur le profil initial | [Orchestration](SETUP_V1_5.md#poc-n3-t-055) et [trace](../test-results/test055_n3_result.txt). Trois APK vérifiés, accès aux sessions, superposition, écran de configuration et découverte du relais. Dépendances à l’interface. |
| F05 · Robolectric | Démontrée pour les intégrations JVM, partielle pour F05.4 | [F05.1 à F05.6](FEASIBILITY_V1_5_ROBOLECTRIC.md) et [ordre inverse](../test-results/test054_reverse_result.txt). Ressources, conversions, découverte, callbacks injectés et horloge contrôlée. Livraison réelle au callback de session non démontrée. |
| F06 · Déterminisme et observabilité | Démontrée pour la séquence observée | [02, 03, 05 et 09](../test-results/test055_n3_result.txt). Deux passages réussis dans un même démarrage, confirmation manuelle dissociée de la réception. Stabilité prolongée et absence de doublons tardifs non démontrées. |
| F07 · Isolation et sécurité | Démontrée pour les contrôles exercés | [Six refus synthétiques](../test-results/test055_isolation_result.txt) et [contrôles APK et DEX](../test-results/test055_n3_result.txt). AVD temporaire ciblé, identités et empreintes vérifiées. Coexistence avec un téléphone non éprouvée. SDK et hôte locaux supposés fiables. |
| F08 · Spotify réel sur émulateur | Non évalué, optionnel | [Audit de l’environnement](AUDIT_V1_5_ENVIRONMENT.md) et [périmètre T-055](FEASIBILITY_V1_5_N3.md). Le package du simulateur ne prouve ni l’installation ni le fonctionnement du client réel. |
| F09 · Portabilité Android | Partiellement démontrée | [Profil externalisé](SETUP_V1_5.md#poc-n3-t-055) et [bilan F09](FEASIBILITY_V1_5_N3.md). Le pilote est indépendant du numéro de série. Seule l’image Android 15/API 35 a été exercée. |
| F10 · Émulation exacte du constructeur | Non démontrée, optionnelle en N3 | [Limites de l’AVD](AUDIT_V1_5_ENVIRONMENT.md) et [référence matérielle](TEST_STRATEGY_V1_5.md#référence-matérielle-et-portabilité-n3). Aucune image constructeur équivalente évaluée. L’AVD standard ne reproduit ni OxygenOS ni la montre physique. La preuve N4 reste obligatoire. |

## 4. Architecture retenue et preuves disponibles

Dans le [dépôt Git unique](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md), conserver les responsabilités de l’[architecture produit](ARCHITECTURE.md) et les chaînes indépendantes décrites dans la [procédure](SETUP_V1_5.md).

1. **N1** — Maven et JUnit Jupiter sous `app/tests/` pour le cœur JVM et le codec de cache. La chaîne APK de `app/` reste autonome.
2. **N2** — Projet Gradle autonome `tests/`, consommation en lecture seule des sources et ressources du produit, Robolectric, runner JUnit 4 temporaire. Conserver les rapports JaCoCo séparés.
3. **N3** — Android Emulator, véritable APK V1.0 construit par `app/build.ps1`, [pilote indépendant](../tests/n3/driver/src/main/java/com/androidmediarouter/testdriver/Probe.java) auto-instrumenté et [simulateur sans audio](../tests/n3/simulator/src/main/java/com/spotify/music/Fixture.java) dans des APK distincts. Aucune dépendance du produit vers ces composants. L’[orchestrateur](../tests/n3/run.ps1) utilise ADB pour cibler l’instance isolée, préparer, lancer et collecter les preuves.
4. **N4** — Sur le matériel de référence en vigueur, vérifier la chaîne physique et les comportements critiques non reproductibles sur AVD.

**Deux échanges distincts en N3.** Le pilote obtient via UiAutomation l’accès aux sessions et le vérifie effectivement. Il adresse les `TransportControls` au seul contrôleur du relais. Le produit sélectionne et commande la cible. Avant la première session, seul le produit doit lancer le simulateur. Ensuite, le pilote utilise `MediaController.sendCommand` et `ResultReceiver` pour configurer le simulateur et consulter ou vider son journal. L’acquittement de ce canal de contrôle ne prouve pas une transition de lecture. La confirmation manuelle permet d’observer cet écart.

### Résultats historiques, sans nouvelle exécution

| Étape | Traces et lecture |
|---|---|
| T-053 | Cinq expériences N2 réussies [à froid](../test-results/test053_cold_result.txt), [en ligne](../test-results/test053_online_result.txt) et [hors connexion](../test-results/test053_offline_result.txt). |
| T-054 | [50 N1 réussis](../test-results/test054_n1_result.txt), cinq N2 par passage [normal](../test-results/test054_normal_result.txt), [hors connexion](../test-results/test054_offline_result.txt), [inverse](../test-results/test054_reverse_result.txt) et [avec produit explicitement désigné](../test-results/test054_override_result.txt). [Vérification APK](../test-results/test054_apk_result.txt). |
| T-055 | [Non-régression](../test-results/test055_regression_result.txt) de 50/50 N1 et 5/5 N2 dans chacun des deux ordres. [Deux N3_PASS](../test-results/test055_n3_result.txt) et [six refus](../test-results/test055_isolation_result.txt). Les répétitions ne créent pas de nouveaux cas couverts. |

D’après le [bilan JaCoCo T-054/T-055](FEASIBILITY_V1_5_N3.md), les compteurs restent identiques entre ces deux étapes. N1 couvre 459/500 lignes et 247/301 branches sur 17 classes JVM. N2 couvre 279/908 lignes et 93/468 branches sur les classes produit hors R et BuildConfig. Les dénominateurs diffèrent et les couvertures ne s’additionnent pas. N3 préserve le binaire sans instrumentation de couverture. Aucun de ces compteurs ne mesure la couverture des exigences.

## 5. Complémentarité des niveaux

Cette matrice décrit des capacités. Les colonnes N1 à N3 rapportent les acquis de l’[audit des tests](AUDIT_V1_5_TESTS.md) et des POC [N2](FEASIBILITY_V1_5_ROBOLECTRIC.md) et [N3](FEASIBILITY_V1_5_N3.md). « À vérifier » désigne un besoin futur. La colonne N4 indique le rôle de la recette physique, sans annoncer sa réussite. Les observations [V0](recette000_bilan.md) et [V1](SPECIFICATIONS_V1.md) restent partielles.

| Propriété | N1 · JVM | N2 · Android simulé | N3 · Android sur AVD | N4 · Référence physique |
|---|---|---|---|---|
| Règles métier, concurrence | Disponibilité, gardes, quatre commandes et interactions de tentatives | Temps logique et annulation | Séquence contrôlée, concurrence complète à vérifier | Non-régression Play/Pause et FAI-V1-006 |
| États et métadonnées | Normalisation, trio, garde des rappels obsolètes | Conversion état/actions, notifications injectées | Trio publié, durée 42 000 ms, état avant et après confirmation | Lisibilité, progression et synchronisation Garmin |
| Sélection et sessions multiples | Politique sur données simulées | Vide, autre package, une ou deux sessions dans les deux adaptateurs | Deux tokens distincts et refus de Suivant | Arbitrage natif des sources avec applications réelles |
| Commandes, nombre, ordre, doublons | Appels aux doubles du métier | Dernière action uniquement | Comptage et ordre dans le journal cible, stabilité observée sur 1 s | Effet utilisateur, commandes physiques et doublons perceptibles |
| Callbacks et Binder | Événements et ordre logique | Liste synchrone, callbacks injectés sur looper, aucune course Binder prouvée | Communication interprocessus et retours observables, sans preuve de toutes les courses | Charge, veille et restrictions constructeur |
| Lancement automatique | Décision simulée | Démarrage système non établi | Pause convertie en Play sans session, Play direct à vérifier | Lancement réel de Spotify en arrière-plan |
| Destruction et remplacement | Rejet d’événements obsolètes | Effacement puis ajout, destruction injectée | Destruction observée et token neuf | Reconnexion et survie du relais |
| Persistance | Fichier de cache réel JVM, réglage simulé | Stockage Android à vérifier | Restauration et migration non établies par les deux passages | Redémarrage, mise à jour et reprise sur le système de référence |
| Autorisations et menu | Modèle d’état partiel | Ressources chargées, rendu et intents à vérifier | Configuration initiale exercée, refus, révocation et retour à vérifier | Réglages constructeur, verrouillage des récents et état affiché |
| Spotify, Garmin et Bluetooth | Hors portée physique | Hors portée physique | Cible synthétique, sans audio ni périphérique | Spotify réel, Garmin Connect, Fenix E, casque Bluetooth, sélection, verrouillage et reconnexion |

### Autorisations et comportement du menu

Pour le routage hors matériel, considérer l’accès aux MediaSession acquis conformément à DEC-V15-001. Préparer et contrôler les prérequis applicables, dont accès aux notifications pour le listener et autorisation de superposition pour le lancement en arrière-plan. L’identité shell du pilote ne démontre pas à elle seule les droits du relais. T-055 a nécessité de constater la connexion effective du listener après démarrage.

Conserver séparément les contrôles du comportement de Media Routeur prévus par [V0](SPECIFICATIONS.md) (UC-001, CL-007, CA-026 et CA-027) et [V1](SPECIFICATIONS_V1.md) (CL-V1-008). Restent à relier aux preuves le diagnostic d’absence ou de révocation, l’état dégradé, le motif et l’action proposés, la conservation de l’intention ON, l’accès aux bons réglages et l’actualisation à `onResume`. Distinguer modèle N1, rendu et intentions N2, transitions système N3 et particularités N4. Conserver l’explication du verrouillage manuel dans les récents. Aucun scénario existant n’est retiré.

## 6. Limites classées par impact

### Conditions de fiabilité avant de qualifier les suites

- **Observation et délais (DEC-V15-024 et 025).** Priorité à la fiabilité sur la durée. Pour une attente positive, observer l’événement attendu et justifier la marge pour charge, traitements asynchrones et IPC. Les [délais métier](ARCHITECTURE.md) sont de 30 s pour obtenir session/action puis, le cas échéant, de 20 s pour confirmer Play/Pause. Le plafond exploratoire de 32 s concerne la recherche. Les 3 s d’acquittement du canal de contrôle bornent une opération technique distincte. Un dépassement exige un diagnostic avant attribution au produit.
- **Absence d’événement.** Le journal stable pendant 1 s ne permet pas d’exclure un doublon tardif. Dimensionner la fenêtre négative selon la propriété et les échéances encore actives, surveiller toute cette fenêtre et limiter la conclusion à sa durée. Les Shadows ne fournissent pas l’historique requis. Une preuve insuffisante reste inconclusive.
- **Indépendance (DEC-V15-026).** Les passages N3 ont renouvelé le processus instrumenté et arrêté le simulateur, mais le relais et son cache pouvaient survivre. Établir l’état initial indépendamment de l’ordre, réinitialiser au besoin processus, sessions, journal, réglages et caches de l’AVD autorisé. Préserver les données expressément nécessaires à la restauration. Ne jamais réinitialiser le matériel physique. Deux passages dans un même démarrage ne prouvent ni isolation complète ni stabilité prolongée.
- **Préparation et diagnostic.** Texte du bouton et lanceur Google rendent l’automatisation sensible à l’image. Distinguer l’échec de préparation du défaut métier. Conserver le ciblage explicite, les contrôles d’identité et les refus. Les refus synthétiques ne démontrent pas la coexistence avec un téléphone connecté. Celle-ci reste non vérifiée, sans autorisation implicite de l’essayer.

### Lacunes de couverture avant validation fonctionnelle

La confirmation retenue temporairement ne démontre ni expiration de la recherche ni traitement de l’absence de confirmation jusqu’à échéance. Restent aussi ouverts les changements d’actions disponibles, le Play initial direct, la persistance Android, les transitions d’autorisations et les effets tardifs des changements de session. Ces lacunes limitent les conclusions de non-régression. Elles ne remettent pas en cause la capacité observée à piloter et mesurer les échanges.

### Compatibilité et conditions de livraison

L’API 35 est le premier profil expérimental. Les évolutions d’images, du SDK et du runner relèvent de la [veille permanente](TECHNICAL_WATCH.md). Une nouvelle image coûte davantage en préparation et qualification qu’une commande supplémentaire sur le profil existant. La portabilité effective reste à établir. L’absence d’émulation exacte du constructeur ne bloque pas N3.

La référence évolutive actuelle est le OnePlus sous OxygenOS 15 et les périphériques de l’utilisateur. Documenter ses changements. Sa compatibilité conditionne la livraison finale. Reporter vers N4 toute preuve critique non reproductible en N3, notamment Play/Pause, concurrence, commande native Garmin, Bluetooth et restrictions de fond. Les observations favorables T-048 et T-051 ne closent pas FAI-V1-006.

Sur les autres environnements Android, documenter toute incompatibilité sans affaiblir les assertions et la soumettre à arbitrage utilisateur. Un écart limité à un environnement optionnel ne bloque pas automatiquement la livraison. Toute correction facultative ou adaptation supplémentaire exige étude et validation préalables. Cette exception ne couvre jamais un défaut sur la référence ou une régression produit avérée. Un échec obligatoire arrête la progression au jalon concerné. Un test obligatoire en échec, manquant ou sans preuve bloque la validation finale.

## 7. Preuves à réunir avant traitement de la dette

L’[audit architectural](AUDIT_V1_5_ARCHITECTURE.md) conserve les qualifications initiales. Le [registre](TECHNICAL_DEBT_V1_5.md) reste ouvert pour les huit éléments. Les besoins ci-dessous précisent ce qui manque avant une décision de correction. Ils ne constituent pas une autorisation de refactorisation.

| Élément | Preuve attendue |
|---|---|
| ARCH-001 | Assemblage et cycle simulé N2, ordre de reconnexion du listener sur Android N3. |
| ARCH-002 | Ordre activation, publication, suivi et libération en N2/N3, y compris OFF et rappels tardifs. |
| ARCH-003 | Contrats et normalisation N1, correspondance entre faits, motifs et rendu du menu N2. |
| ARCH-004 | Cohérence des sélections et indépendance des abonnements lors des ambiguïtés, destructions et remplacements N1 à N3. |
| ARCH-005 | Ordre logique N1, réentrance simulée N2, retards et livraison des callbacks Android N3. |
| ARCH-006 | Transitions N1, exceptions et acquittements de stockage N2, cohérence mémoire/disque sur Android si nécessaire. |
| ARCH-007 | Décisions et erreurs N1, utilisation et coût des lectures d’état N2/N3 avant toute simplification. |
| ARCH-008 | Inventaire des frontières réellement couvertes, notamment assemblage, Binder et affichage, complété par les preuves physiques N4 requises. Les POC réduisent la lacune sans la clore. |

Le [séquencement validé](TEST_STRATEGY_V1_5.md#séquencement-de-la-v15) réserve le traitement de la dette à la période suivant la validation des suites définitives. Chaque intervention reste soumise à son approbation propre et à la conservation de son historique selon DEC-V15-029.

## 8. Clôture et prochaine étape

**Arbitrages validés.** A et C constituent le socle retenu. B reste en réserve et D demeure une possibilité complémentaire optionnelle. L’utilisateur confirme le pilote indépendant auto-instrumenté et le protocole hybride de la section 4. Aucun service de contrôle supplémentaire sans nécessité démontrée.

La prochaine étape portera sur la matrice exhaustive des exigences et des preuves N1 à N4. Le livrable envisagé est `docs/TEST_COVERAGE_MATRIX_V1_5.md`. Sa préparation et sa conception attendent une instruction distincte. Les choix détaillés de scénarios, d’outillage complémentaire et d’éventuels objectifs chiffrés restent à soumettre avant mise en œuvre.

La prochaine étape devra rapprocher les exigences, règles, cas d’utilisation, cas limites et critères d’acceptation classés des [spécifications V0](SPECIFICATIONS.md) et [V1](SPECIFICATIONS_V1.md) avec le [plan de tests](TEST_PLAN.md), le [bilan manuel](recette000_bilan.md), les trois audits, le registre, les rapports et les traces cités ici. Examiner les assertions de [RelayTest](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java), [MetadataTrackerTest](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java), [MetadataCacheFileTest](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java), [Robolectric053Test](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java) et du pilote N3. Distinguer les exigences applicables des observations et dispenses limitées à une version.

Pour chaque exigence, relever ultérieurement identifiant, source, criticité, comportement observable, niveau minimal suffisant, preuve existante avec version et environnement, limites, manque et preuve complémentaire nécessaire. Distinguer code exécuté et assertion vérifiée. Aucune matrice exhaustive ni suite définitive n’est créée ici.

**Périmètre de cette livraison** — Synthèse documentaire selon les [instructions permanentes](../PROJECT_INSTRUCTIONS.md), les [règles communes](../AGENTS.md), les [compléments de test](../tests/AGENTS.md) et le [skill](../.agents/skills/media-router-test-strategy/SKILL.md). Aucun N1 déclenché sans modification du code, aucun N2 anticipé sans interaction modifiée ni validation du rapport, aucun N3 sans évolution fonctionnelle ou Android, aucun N4 sans impact matériel ni candidate finale. Aucune nouvelle mesure de couverture. La publication du rapport n’autorise pas l’étape suivante.
