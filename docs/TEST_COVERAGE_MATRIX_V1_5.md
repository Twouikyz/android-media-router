# Media Routeur V1.5 — Matrice de couverture des exigences

**Matrice validée par l’utilisateur · 14 décembre 2026** · Proposition initiale `1383c74` · Base de l’audit `822fd32` · Produit examiné V1.0, code 6.

**Décisions validées.** Protéger Play/Pause en premier, consolider les tests métier et les frontières Android, puis qualifier le banc N3 avant son extension. Transférer les contrôles négatifs observables vers N3 et mutualiser les parcours physiques. Le §2 sépare couverture fonctionnelle et validation de la candidate. Les arbitrages du §8 fixent le périmètre du [plan opérationnel](TEST_PLAN.md). Le [plan](TEST_PLAN.md) est validé. Le lot 1 est clos. Le lot 2 est clos après validation utilisateur de T-062 et T-063. Le lot 3 commence par SC-38 et SC-11.

[Bilan](#2-bilan-quantitatif) · [Catalogue](#3-catalogue-validé) · [Tests et preuves](#4-index-inverse-des-tests-et-preuves) · [Lacunes](#5-lecture-critique-des-acquis-et-des-lacunes) · [Matrice](#6-matrice-des-dispositions-identifiées) · [Tables de décision](#7-tables-sans-identifiant-et-contraintes-de-prose) · [Plan et dette](#8-ordre-validé-et-arbitrages)

## 1. Lecture et périmètre

- **Depuis une exigence** — chercher son identifiant au §6. La ligne donne le texte source, le statut et les clés SC. Pour une règle V0 modifiée, appliquer d’abord les substitutions du §6 et les matrices du §7. Suivre chaque clé au §3 pour les niveaux, conditions, assertions requises et limites, puis au §4 pour l’assertion réellement vérifiée et sa preuve. Exemple, CA-V1-014 → SC-10 et SC-11 → R17, R18, R21 et H14. Les seize paires vérifiées en disponibilité ne démontrent pas toutes les phases.
- **Depuis un test** — chercher le nom exact au §4. Le renvoi donne une disposition témoin pour chaque méthode JVM puis ses familles. Chaque famille énumère en retour les dispositions auxquelles elle contribue. Un appui partiel ne crédite pas les autres propriétés de la famille. Les codes SC, R sans tiret, M, F, Q, P, H et V sont locaux à cette matrice. R1 désigne une méthode JVM, H1 l’essai R-001. Les préfixes des méthodes R, M, F et Q désignent respectivement RelayTest, MetadataTrackerTest, MetadataCacheFileTest et Robolectric053Test. Ne pas les utiliser comme numéros de traces.
- **Dénominateur** — une ligne par ID fonctionnel historique, y compris les intervalles RG-033 à RG-038 et FAI-016 à FAI-018 développés. Les lignes sans ID et les compléments de prose sont rattachés au §7, sans addition aux identifiants. Les objectifs, règles et critères se recouvrent. Leur somme décrit l’inventaire et ne mesure pas un pourcentage fonctionnel. Les décisions de stratégie DEC-V15, F01 à F10 et ARCH restent des références distinctes.
- **Portée** — A applicable, V héritée et précisée ou modifiée par V1, R retirée, H hors périmètre, O observation, L limite ou risque accepté, D validation historiquement différée. Les reports historiques résolus restent visibles dans les constats et classes sources. La colonne classe reprend la priorité ou la classe initiale si elle existe. Le tiret n’attribue aucune criticité. Pour les CA, B bloque, A impose examen, I est indicatif, R est retiré.
- **État historique de preuve**, distinct de la classe — E démontré uniquement dans le périmètre indiqué, P partiel (y compris tranche historique, inspection limitée ou prototype), S test identifié sans preuve exploitable, Ø pas de preuve du comportement distinctif, I inconclusif, NC écart constaté sur la version citée, D validation différée acceptée, X sans test applicable. Un écart historique accepté garde sa qualification. Les deux NC documentent le même événement T-023, sans diagnostic de régression actuelle. Une exigence composée reste partielle si un seul volet manque. S peut qualifier une expérience alors que sa disposition bénéficie d’une autre preuve.
- **Limite temporelle** — les succès d’exécution, l’observation sur prototype et l’inspection de code ont chacun leur périmètre. Même E n’exonère jamais de la recette sur la candidate. Aucune extrapolation entre version de sonde, V0, V1 et V1.5. Le diff Git sur `app/` entre `f1aa06a` et la base est vide. Cela ne garantit ni un même environnement ni une identité des APK signés.

### Responsabilités documentaires validées

La stratégie porte les règles et la gouvernance. Cette matrice relie exigences, familles, tests et preuves. Le plan de tests décrit les procédures, l’orchestration et les parcours opérationnels. Le registre conserve la dette et son historique. Les preuves versionnées résident dans [test-results/](../test-results/).

### Corpus contrôlé

Les 19 chemins demandés sont présents. TEST_PLAN.md était vide lors de l’audit initial. Sa rédaction ultérieure ne fournit aucune preuve historique. R-001 à R-018 proviennent du bilan. Les sorties historiques absentes du dépôt sont citées à travers leurs rapports, jamais comme des traces directement relues. Les liens de lignes désignent la base auditée, à ouvrir en affichage source pour les Markdown.

- **Instructions** — [PROJECT_INSTRUCTIONS.md](../PROJECT_INSTRUCTIONS.md) · [AGENTS.md](../AGENTS.md) · [tests/AGENTS.md](../tests/AGENTS.md) · [SKILL.md](../.agents/skills/media-router-test-strategy/SKILL.md)
- **Fonctionnel** — [SPECIFICATIONS.md](SPECIFICATIONS.md) · [SPECIFICATIONS_V1.md](SPECIFICATIONS_V1.md) · [TEST_PLAN.md](TEST_PLAN.md) · [recette000_bilan.md](recette000_bilan.md)
- **Stratégie, architecture, dette et reproduction** — [TEST_STRATEGY_V1_5.md](TEST_STRATEGY_V1_5.md) · [ARCHITECTURE.md](ARCHITECTURE.md) · [TECHNICAL_DEBT_V1_5.md](TECHNICAL_DEBT_V1_5.md) · [SETUP_V1_5.md](SETUP_V1_5.md)
- **Audits** — [AUDIT_V1_5_ENVIRONMENT.md](AUDIT_V1_5_ENVIRONMENT.md) · [AUDIT_V1_5_TESTS.md](AUDIT_V1_5_TESTS.md) · [AUDIT_V1_5_ARCHITECTURE.md](AUDIT_V1_5_ARCHITECTURE.md)
- **Faisabilité et intégration** — [FEASIBILITY_V1_5_MEDIA_SIMULATION.md](FEASIBILITY_V1_5_MEDIA_SIMULATION.md) · [FEASIBILITY_V1_5_ROBOLECTRIC.md](FEASIBILITY_V1_5_ROBOLECTRIC.md) · [FEASIBILITY_V1_5_N3.md](FEASIBILITY_V1_5_N3.md) · [REPORT_V1_5_TEST_PROJECT_INTEGRATION.md](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md)

## 2. Bilan quantitatif

### Deux axes indépendants

**Décision validée.** Chaque disposition du §6 a deux états indépendants. La colonne « Hist. » conserve le constat du premier audit, la version, les sources et les réserves du §4. Elle ne sert pas à calculer les deux axes. La répartition initiale suivante est un état documentaire initial, sans réexécution ni nouvelle qualification générale.

**Axe F · Couverture fonctionnelle.** Un contrôle est suffisant si les tests ou inspections reproductibles existent et vérifient toutes les propriétés de la disposition au niveau requis, y compris les interdictions et préconditions. Une proposition de scénario seule ne suffit pas. Une famille peut être suffisante pour une règle précise et incomplète pour une autre. Compter une fois chaque ligne, quelle que soit la quantité de tests.

**Axe C · Validation de la candidate.** Aucune candidate V1.5 désignée. NE signifie non évalué, OK réussite avec preuve, KO échec, INC résultat inconclusif, MP test obligatoire manquant ou preuve manquante, NA hors périmètre. Pour chaque future candidate, enregistrer version, SHA, environnement, date, résultats par famille et liens vers les traces. Réinitialiser C à NE au changement de candidate et conserver les résultats précédents. Une réussite ne vaut que pour la candidate identifiée et toutes les propriétés requises. Un échec obligatoire ou un manque de preuve obligatoire bloque la validation finale. Un écart hors référence suit la stratégie applicable.

**Affectation par identifiant.** Pour éviter de dupliquer 364 lignes, appliquer les groupes exclusifs ci-dessous dans l’ordre. Les changements ultérieurs seront consignés par identifiant dans ce tableau, avec justification et renvoi au contrôle. Une exécution en échec peut révéler un défaut avec un test suffisant. À l’inverse, un succès de POC ne suffit pas à rendre F suffisant.

| Périmètre du §6 | F initial | C initial | Nombre |
|---|---|---|---:|
| Portées R, H ou O | Hors périmètre | NA | 32 |
| DEC-027, DEC-043 | Contrôle documentaire seul, sans test de candidate | NA | 2 |
| DEC-001, DEC-021, CFG-002, RG-V1-001, RG-V1-002, RG-V1-004, RG-V1-010, RG-V1-012, RG-V1-014, RG-V1-036 | Suffisant sur la propriété statique ou de ressource, voir les inspections et Q1 | NE | 10 |
| CA-003, RG-021, CL-014, ENF-005, CA-028, CA-V1-005 | Contrôles à construire, dont le volet casque au sein de MAT-F | NE | 6 |
| Toutes les autres dispositions applicables | À compléter ou à qualifier, sans présumer la suffisance de l’existant | NE | 314 |

**Bilan initial.** Sur 332 dispositions applicables, 330 relèvent des contrôles de candidate. F compte 10 suffisantes, 314 à compléter ou qualifier et 6 à construire. Les deux contrôles documentaires sont suivis séparément. C compte 330 NE, zéro OK, KO, INC ou MP et 34 NA sur l’inventaire complet. Pour les 33 CA bloquants ou mixtes, F compte 32 à compléter ou qualifier et CA-003 à construire. C compte 33 NE. Le report V0 et la priorité basse ne dispensent pas de preuve.

Exemples de mise à jour indépendante — SC-41 peut couvrir son contrat JVM sans solder CA-V1-006 sur Android. Quand les assertions manquantes de SC-10 et SC-11 seront qualifiées pour toutes les phases de CA-V1-014, réexaminer F même en l’absence de candidate. Seule l’exécution applicable renseignera C. Suivre la progression par les effectifs F à périmètre constant, sans seuil implicite.

### Lot 1 — jalon N1 du 14 décembre 2026

[T-060 · exécutions, compteurs et inspection](../test-results/test060_n1_result.txt) sur la base `f147c1c`. Les 50 N1 initiaux restent en place. R22 à R40 complètent les décisions sur ports avec horloge logique. Deux passages de 69 méthodes réussis, dont un en ordre aléatoire (graine 601). Les boucles de variantes ne majorent pas les comptes.

| Portée | Preuve obtenue | Limite maintenue |
|---|---|---|
| SC-01 à SC-05 | Play froid R22, refus R23, exclusions R24–R25, recherche R26/R34/R36. T-015 couvert au niveau décisionnel par R1 et R36. | SC-01 reste à créer au niveau pilote N3. Le démarrage Android et la réception ne sont pas prouvés par le port. |
| SC-06 à SC-09 | R27–R28, R31–R32, R34–R35 et R37–R40 distinguent échéances, capacités, perte avant ou pendant envoi, secours et ancienne génération. | La liste est déjà filtrée côté port. Q3 et Q4 vérifient les adaptateurs sur JVM. Les interactions interprocessus restent à démontrer. |
| SC-10 et SC-11 | R17 en disponibilité, R29 à la réentrée des envois (16 couples avec et sans exception), R30 pendant confirmation (8 couples). R32–R33 et R38 contrôlent le non-rejeu sur les événements injectés. | Ni concurrence matérielle ni comptage de livraison Binder. Les délais simulés ne qualifient pas les fenêtres N3. |
| SC-22, SC-27, SC-28 | R33 et R39 pour le silence sur ports. Inspection du manifeste, stockage, diagnostics, imports, compilation et DEX dans T-060. | L’ouverture de l’interface, les logs effectifs et le repos sur Android restent à vérifier. |
| SC-41 et SC-42 | F2 rejoué avec succès sur fichiers temporaires. | Q5 rejoué dans T-061, sur horloge Robolectric uniquement. |

JaCoCo global N1 à périmètre constant de 17 classes JVM, avant → après : lignes 459 → 473 sur 500, branches 247 → 261 sur 301, méthodes 78 → 79 sur 81. Le catalogue conserve les actions initiales par niveau pilote. Les compléments de niveau requis empêchent de solder une disposition supplémentaire sur ces seules preuves. F reste à 10 suffisantes, 314 à compléter ou qualifier et 6 à construire. C reste à 330 NE et 34 NA. Aucun critère bloquant validé sur candidate.

### Lot 1 — jalon N2 du 14 décembre 2026

**Contrôle préalable.** Après acceptation de T-060, les descriptions, dispositions témoins et renvois SC décalés de R36 à R40 ont été réalignés sur les méthodes Java. Les 50 associations des 19 méthodes R22 à R40 ont été vérifiées dans les deux sens. Aucun changement de test ni de produit. Les 69 succès N1 de T-060 sont réutilisés pour ce jalon hors recette finale.

**[T-061 · commandes, résultats et compteurs](../test-results/test061_n2_result.txt).** Sur la base `44781f9`, les cinq méthodes Q1 à Q5 réussissent à la préparation puis lors des deux réexécutions forcées hors ligne. Console et XML concordent sur les ordres Q4 → Q1 → Q2 → Q5 → Q3 puis Q3 → Q5 → Q2 → Q1 → Q4. Aucun échec, erreur ou test ignoré. Aucune dépendance observée entre ces deux ordres. Les autres permutations et la stabilité prolongée ne sont pas établies.

**Portée.** Q5 corrobore SC-42 (ordre à échéance égale et annulation sur Looper contrôlé). Q1 à Q4 confirment uniquement les assertions du §4. La liste de réceptions de Q4 demeure vide. Aucun comptage de livraison réelle ni preuve de délai Android. JaCoCo N2 reste au niveau de T-055 sur les trois passages, soit 279/908 lignes, 93/468 branches et 70/184 méthodes hors R et BuildConfig. Les axes F et C restent inchangés. Les bilans T-060 et T-061 et la correction des renvois R36 à R40 sont validés par l’utilisateur. Lot 1 clos.

### Lot 2 — jalon N1 du 14 décembre 2026

**[T-062 · résultats et inventaire Surefire](../test-results/test062_n1_result.txt)** sur la base `aa5f236`. Référence 69/69. Les 17 nouvelles méthodes portent la suite à 86/86 en ordre courant puis aléatoire (graine 602), sans échec, erreur ni test ignoré. JaCoCo N1 sur 17 classes, avant → après, lignes 473 → 488 sur 500, branches 261 → 282 sur 301, méthodes 79 → 80 sur 81.

| Appuis du lot | Preuve obtenue | Reste à vérifier |
|---|---|---|
| M26, M29, M33–M34, F5–F6 | 36 combinaisons de champs sur stockage simulé, écritures et publications ordonnées, recréation, rejet de fichiers invalides et restauration d’un trio inconnu sur fichier JVM. | Clés et repli Android, persistance sur appareil et mise à jour. F2 complète le codec réel. |
| M27–M28, M30–M32 | Play et Pause restent protégés malgré les métadonnées et une panne d’écriture. Expiration de Pause déclenchée manuellement. Reprise après refus de publication, de travail disque ou d’abonnement. | Ports distincts. Aucune conclusion sur la livraison Binder, les échéances physiques ou la confidentialité de tous les diagnostics. |
| R41–R46 | Décisions du modèle pendant chargement, sauvegarde, perte des prérequis, reconnexion et erreur d’activation. Les motifs et intentions sont observés sans interface. | Vues, couleurs, Intent, retour des réglages et listener Android. SC-39 était à construire au jalon N1. |

Le §4 indexe les assertions par méthode. Aucune propriété Android supplémentaire créditée. F reste à 10 suffisantes, 314 à compléter ou qualifier et 6 à construire. C reste à 330 NE et 34 NA. [Préparation du prochain jalon](TEST_PLAN.md#préparation-robolectric-du-lot-2). Le bilan T-062 et le passage N2 ont été validés par l’utilisateur.

### Lot 2 — jalon N2 du 15 décembre 2026

**[T-063 · commandes, résultats et écarts N1](../test-results/test063_n2_result.txt)** sur la base `a7eeb7f`. Une erreur de typage dans le nouveau test d’interface a interrompu la première compilation N2. Après correction du test, reprise depuis N1. Les 86 N1 et les cinq N2 historiques sont conservés. Une seule classe N2, cinq ajouts Q6 à Q10. Aucun changement de produit ni de dépendance.

| Passage | Résultat et ordre constaté dans la console et les XML |
|---|---|
| N1 | 86/86 comme T-062. Lignes 488/500, branches 282/301, méthodes 80/81. |
| N2 préparation puis hors ligne forcé | 10/10 à chaque passage. Q7, Q6, Q4, Q1, Q10, Q9, Q2, Q8, Q5, Q3. |
| N2 hors ligne forcé inversé | 10/10. Q3, Q5, Q8, Q2, Q9, Q10, Q1, Q4, Q6, Q7. |

Aucun écart observé entre ces deux ordres. JaCoCo N2 hors R et BuildConfig, T-061 → T-063 sur les mêmes classes produit, lignes 279 → 459 sur 908, branches 93 → 193 sur 468, méthodes 70 → 106 sur 184. Les trois mesures T-063 concordent. Les 12 lignes N1 restantes touchent les exceptions, cas par défaut et TrackMetadata.hashCode (seule méthode non exercée). Les 19 branches concernent surtout les gardes de RelayService, les états, l’accès et le cache.

Q8 et Q9 enregistrent les arguments des setters de MediaSession. Q10 exerce la vue et le retour des réglages sur JVM avec les droits simulés. Les observations ne couvrent ni Binder, ni la persistance Android, ni les écrans système réels, ni la totalité des diagnostics. SC-39 passe à compléter. Aucune disposition composée supplémentaire soldée, axes F et C inchangés. T-063 accepté par l’utilisateur.

### Lot 3 · Préqualification sur hôte

[T-064](../test-results/test064_n1_result.txt) · 86/86 N1 inchangés. [Procédure et limites](TEST_PLAN.md#lot-3). Les entrées P01 à P09 restent les preuves historiques de T-055.

- **SC-38** — [Orchestrateur](../tests/n3/run.ps1). Témoins synthétiques valides et 13 refus attendus. À ce stade, les contrôles sur émulateur restaient à établir. Voir T-066 ci-dessous.
- **SC-11** — [JournalCheck](../tests/n3/JournalCheck.java) exerce le [même observateur](../tests/n3/driver/src/main/java/com/androidmediarouter/testdriver/Journal.java) que le pilote. 18 contrôles déterministes dont réception dès la première lecture, doublon immédiat et différé, mauvaise génération, rejeu après clôture simulée et rupture de preuve. Aucune livraison Binder, annulation réelle ou absence de commande du produit démontrée ici.

T-064 validé par l’utilisateur. Les [paramètres du témoin](TEST_PLAN.md#journal-et-fenêtres) et les deux démarrages indépendants sont acceptés pour cette seule qualification.

### Lot 3 · Jalon N2

[T-065](../test-results/test065_n2_result.txt) · Q1 à Q10 réussis aux trois passages sur la base `607464d`. Les XML confirment l’inversion exacte des deux ordres forcés. Mêmes compteurs JaCoCo N2 que T-063. Aucun écart observé entre ces ordres. Les contrôles JVM ne vérifient ni l’isolation des démarrages ni la continuité du journal via Binder. T-065 validé par l’utilisateur.

### Lot 3 · Qualification Android du témoin

[T-066](../test-results/test066_n3_result.txt) · Base `1d55df6`, Android 15/API 35. Deux exécutions du même cas intégré sur deux démarrages indépendants. Deux N3_PASS, codes −1, sorties 0. [Procédure et limites](TEST_PLAN.md#lot-3).

| Famille | Preuve obtenue | Limite |
|---|---|---|
| [SC-38](#sc-38) | 13 refus synthétiques, inventaires initiaux sans les trois paquets, profils et boot_id distincts, signatures vérifiées, SHA-256 locaux/installés concordants par passage, profils supprimés et ports libérés. | Pas de comparaison binaire des deux reconstructions produit. Cache initial du premier profil non inventorié directement. Un seul cas lié, aucun ordre entre scénarios distincts éprouvé. |
| [SC-11](#sc-11) | Chaque flux conserve ses cinq entrées et ses préfixes sur 13 phases. Aucun ajout après NEXT ambigu (33,048 et 33,082 s) ni remplacement (33,058 et 33,128 s). Retours du simulateur observés sur Android. | Trace Binder détaillée disponible au seul second passage, 624 échanges corrélés. Pas d’injection de défauts Binder. Les diagnostics synthétiques relèvent de T-064. L’absence d’effet au-delà des fenêtres et les autres variantes de rejeu restent à démontrer. |

Qualification partielle soumise à validation. Aucun changement des axes F et C, aucun critère de recette soldé.

### Historique des preuves au premier audit

| Population | Total | E | P | S | Ø | I | NC | D | X |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| V0 | 231 | 5 | 191 | 0 | 4 | 3 | 2 | 2 | 24 |
| V1 | 133 | 7 | 115 | 0 | 1 | 2 | 0 | 0 | 8 |
| Tous identifiants | 364 | 12 | 306 | 0 | 5 | 5 | 2 | 2 | 32 |
| Applicables, reports inclus | 332 | 12 | 306 | 0 | 5 | 5 | 2 | 2 | 0 |
| EF et ENF seules | 51 | 0 | 49 | 0 | 1 | 0 | 0 | 0 | 1 |
| CA toutes classes | 56 | 0 | 49 | 0 | 2 | 3 | 0 | 1 | 1 |
| CA V0 bloquants ou mixtes | 19 | 0 | 18 | 0 | 0 | 0 | 0 | 1 | 0 |
| CA V1 bloquants ou mixtes | 14 | 0 | 13 | 0 | 0 | 1 | 0 | 0 | 0 |
| CA bloquants ou mixtes | 33 | 0 | 31 | 0 | 0 | 1 | 0 | 1 | 0 |

Applicabilité par code exclusif — A **265**, V **53**, H **11**, L **14**, R **14**, O **7**. Les reports V0 de CA-003 et T-015 et la réserve sur l’icône restent historiques. ARB-MAT-007, 008 et 010 fixent les contrôles V1.5. Les deux critères mixtes comptent chacun une seule fois dans B. Le caractère bloquant de FAI-V1-006 et ENF-V1-001 demeure indépendant de ce décompte de CA. Aucun critère B n’est soldé pour la candidate.

**CA bloquants ou mixtes** — CA-001 (P), CA-002 (P), CA-003 (D), CA-004 (P), CA-005 (P), CA-006 (P), CA-007 (P), CA-008 (P), CA-010 (P), CA-011 (P), CA-012 (P), CA-020 (P), CA-022 (P), CA-026 (P), CA-030 (P), CA-031 (P), CA-032 (P), CA-033 (P), CA-035 (P), CA-V1-001 (P), CA-V1-002 (I), CA-V1-006 (P), CA-V1-007 (P), CA-V1-009 (P), CA-V1-010 (P), CA-V1-011 (P), CA-V1-012 (P), CA-V1-014 (P), CA-V1-015 (P), CA-V1-016 (P), CA-V1-017 (P), CA-V1-018 (P), CA-V1-020 (P).

Le catalogue validé comprend 42 familles mutualisées. Le niveau pilote sert au décompte exclusif, les compléments sont cumulables. Une famille peut nécessiter plusieurs jeux de données ou méthodes.

| Pilote | Conserver | Compléter | Créer | Total |
|---|---:|---:|---:|---:|
| N1 | 1 | 15 | 0 | 16 |
| N2 | 1 | 4 | 0 | 5 |
| N3 | 0 | 8 | 1 | 9 |
| N4 | 0 | 8 | 2 | 10 |
| Inspection | 0 | 2 | 0 | 2 |
| Total | 2 | 37 | 3 | 42 |

Sur ces familles, 39 ont un support existant à garder ou étendre. 22 impliquent N4, y compris les compléments (SC-01, SC-02, SC-03, SC-10, SC-17, SC-19, SC-20, SC-22, SC-23, SC-24, SC-25, SC-26, SC-29, SC-30, SC-31, SC-32, SC-33, SC-34, SC-35, SC-36, SC-37, SC-40). Tous les besoins matériels restent inscrits. Le §8 répartit ces 22 familles entre les six parcours validés MAT-A à MAT-F. Le nombre de parcours ne mesure ni les familles ni le nombre de sessions physiques. Les 55 méthodes JVM du premier audit, les expériences groupées T-055 et les 18 numéros R-001 à R-018 sont des unités différentes, sans addition.

## 3. Catalogue validé

Le premier niveau porte l’observable principal. Une propriété purement statique (libellé de ressource, paquet, empreinte, absence de bouton) peut être soldée par inspection seule, même quand sa famille couvre aussi une interface dynamique. Les autres complètent les propriétés qui franchissent une frontière. Le signe + indique ce complément, sans inverser l’ordre obligatoire N1 → N4. Pour une simple inspection, aucune exécution autonome n’est requise. Conserver signifie réutiliser le test existant, compléter signifie étendre un appui concret, créer signifie qu’une vérification dédiée au niveau cible manque, même si un essai analogue existe ailleurs.

### Conditions communes à chaque fiche

- **N1** — Maven et JUnit Jupiter. Nouvelle instance des ports et ordonnanceur manuel par cas. Vider les files et compteurs, créer un fichier temporaire distinct si nécessaire. Déclencher explicitement disponibilité, confirmation, annulation et rappels tardifs. Distinguer commande remise au port et action du lecteur.
- **N2** — Gradle indépendant, Robolectric et JUnit 4 temporaire. Repartir avec liste de sessions et files connues, drainer les callbacks, détacher les abonnements et contrôler l’ordre inverse. Les notifications synchrones de liste, l’injection d’un événement et la dernière action du Shadow ne prouvent ni les droits, ni le nombre d’envois, ni la remise Binder.
- **N3** — SC-38 préalable à chaque famille. APK de production inchangé, pilote auto-instrumenté et simulateur sans audio exclusivement sur AVD isolé sans compte ni Spotify réel. Profil initial Android 15/API 35. ADB pour la préparation, TransportControls vers le relais, MediaController.sendCommand et ResultReceiver pour configurer et lire la cible. Recréer l’état initial sans dépendre de l’ordre, vérifier PID, tokens, intention, droits, journal et cache. Restaurer uniquement les données témoins des cas de persistance et migration. Un journal vidé doit être vérifié vide avant le stimulus. Cibler exclusivement l’émulateur autorisé. Aucun reset physique.
- **N4** — autorisation matérielle distincte, référence actuelle OnePlus Nord CE 3 Lite 5G sous OxygenOS 15, Garmin Connect et Fenix E, client Spotify réel, casque et autres équipements convenus. Relever versions, source native, écran, alimentation et état initial. Refaire le témoin OFF puis ON lorsque pertinent, revenir aux réglages convenus, sans effacement. Distinguer geste, callback, état, audio et affichage. Un autre profil Android ne remplace jamais la référence bloquante.
- **Fiabilité** — observer l’événement positif et conserver ses horodatages. Pour une absence, couvrir la totalité de la période où l’effet est possible, y compris traitement en attente et IPC. Justifier séparément la marge de charge et le plafond technique. Les [valeurs actuelles](../app/assets/application.properties) de recherche (30 s) et confirmation Play/Pause (20 s après envoi) sont deux horloges distinctes. Les 3 s d’IPC, 32 s de sondage maximal et 1 s de stabilité de T-055 ne définissent pas des seuils produit. Ne pas imposer arbitrairement 50 s à chaque cas. Une observation interrompue est inconclusive. Pour les scénarios sans borne métier, définir et faire valider l’horizon avant exécution puis limiter la conclusion à cet horizon.
- **Preuves** — conserver par cas version, SHA, profil, préconditions, action, événements attendus et interdits, résultat, fenêtre, incidents et référence de trace. Diagnostiquer séparément banc, droits et produit. Les clés des appuis renvoient à des contrôles existants, sans supposer que toutes les assertions proposées ont déjà été exécutées.

### Qualification des assertions négatives N3

**Décision validée.** Transférer à N3 chaque vérification négative manuelle V0/V1 observable par le pilote et le simulateur. La qualification de SC-38 et des assertions de SC-11 conditionne celle des suites N3. Les rapprochements ci-dessous sont proposés pour réaliser ce transfert. Une preuve matérielle distincte reste requise si l’effet dépend du lecteur réel, du constructeur, du son ou du périphérique.

| Origine dans l’index du §4 | Familles et propriété transférée | Comparaison attendue sur AVD |
|---|---|---|
| V0 R-003, R-009, R-011, R-012, T-016 et T-023 | SC-18, 21, 22, 24, 25. Ouverture, restauration, activation et reconnexion sans demande utilisateur | Ni démarrage de la cible ni commande spontanée. Distinguer une Activity du relais ouverte par Garmin et un ordre de transport. Les causes Bluetooth et OEM restent physiques. |
| V0 R-005, R-006, R-010, R-015 et V1 T-048, T-051 | SC-01 à 03, 09, 11. Unicité à froid et à chaud, sauts sans relance | Une seule réception du bon ordre sur le bon token. Distinguer doublon immédiat et doublon tardif, y compris si le titre ne change pas. Verrouillage réel, réseau et audio restent en N4. |
| V0 T-015, R-013-A/B et R-014 | SC-02, 04, 07, 10, 20. Conversion exclue quand absence non confirmée, accès révoqué ou session ambiguë, commande concurrente interdite | Aucun Play de substitution indu. Zéro réception sur chaque cible interdite et aucune mise en file. Pour la branche positive T-015, appliquer ARB-MAT-007. |
| V0 R-013-C/D, R-014 et V1 FAI-V1-006 | SC-05, 06, 10, 11. Expiration, rétablissement et confirmation tardive | Aucun rejeu automatique après libération. Seule une nouvelle demande explicite peut produire un nouvel envoi. Le blocage Android de R-013 ne prouve pas une expiration de confirmation. |
| V0 R-006, R-011, R-013-A/B et V1 T-040 à T-046, T-049 | SC-08, 12, 16 à 18, 21, 22. OFF, perte, remplacement, rappel obsolète, retour du cache | Après annulation, aucune transmission à l’ancien token ni report sur son successeur. Ni lancement ni commande dus à la restauration ou au trio. |
| V1 T-025 à T-035, T-038, T-039 et T-051, CA-V1-012 à 015 | SC-07 à 11. Action indisponible, ambiguïté, disparition ou saut concurrent | Aucun saut interdit, démarrage ou second envoi. Varier les capacités et observer les deux sessions. Ces extensions ne sont pas réputées exécutées pendant les essais historiques. |
| V0 R-002, R-007, R-011, R-015 et V1 UC-V1-010 | SC-12, 21, 22 et 30. Distinguer action native et intervention du relais | En N3, un changement d’état natif injecté ne doit pas engendrer de commande en retour. En OFF, aucune session du relais ne doit rester active. La sélection Garmin, le comportement de Canal+, le réseau coupé et l’audio restent à observer en N4. |

**Critère de qualification proposé.** Juste avant chaque stimulus, enregistrer le journal cumulatif J0, les générations et tokens, la commande attendue, les états cible et relais et les processus présents. Pour une interdiction, chaque lecture doit conserver J0. Pour un envoi unique, exiger exactement J0 suivi de l’unique entrée attendue, puis garder ce même témoin jusqu’à la fin de la fenêtre. Un ajout identique pendant la tentative est un doublon, un renvoi après échec ou annulation sans nouvelle demande est un rejeu. Dater l’ajout pour distinguer doublon immédiat et tardif. Ne jamais reprendre comme référence le premier état lu après l’action. Contrôler aussi les commandes d’une autre nature et les générations non ciblées.

Sans session initiale, aucun journal distant n’est lisible. Capturer avant le stimulus l’absence de processus et de session, observer en continu les indices de démarrage et le premier journal accessible. Un processus peut démarrer puis disparaître entre deux sondages. Une perte de suivi, une remise à zéro inexpliquée ou la disparition du seul canal d’observation rend l’absence inconclusive. Si une propriété n’est pas observable avec les moyens actuels, consigner le manque et maintenir le contrôle manuel jusqu’à validation d’une solution. Ne pas supposer que le simulateur expose un journal durable entre processus.

Pour SC-05, encadrer la fin de recherche de 30 s. Pour SC-06, partir de l’envoi et couvrir les 20 s de confirmation, la libération, puis la notification tardive et ses effets possibles. Pour SC-08 et SC-11, couvrir la fin de l’ancienne tentative, les callbacks en transit et la reprise sur la nouvelle génération. Justifier séparément la marge IPC et la charge, sans raccourcir la fenêtre au premier succès. La stabilité exploratoire d’une seconde de T-055 ne suffit pas.

### Confirmation en mode MANUAL

**Décision validée pour SC-03, SC-06, SC-10 et SC-11.** Utiliser le mode MANUAL de la cible synthétique, sans moteur audio ni dépendance envers Spotify réel. Conserver en N4 la vérification de la lecture audible. Les variantes ci-dessous sont des assertions à qualifier, sans changement du produit.

| Phase | Déjà observé dans T-055 | Complément proposé |
|---|---|---|
| Réception | P02/P03 comptent la séquence après remise à zéro. P05 maintient la cible en lecture avant confirmation de Pause. | Partir d’un état initial opposé au résultat attendu, instrumenter l’observation du relais avant le stimulus. Pour Pause et Play séparément, vérifier le delta exact sur J0. L’acquittement IPC ne confirme pas la lecture. |
| Attente | Le pilote lit l’état de la cible avant confirmation. | Observer callbacks et état courant du relais pendant toute l’attente. Aucune transition prématurée, même transitoire. Injecter les quatre concurrentes séparément, sans émission supplémentaire, déplacement d’échéance ni commande différée. |
| Confirmation à temps | P05 observe le relais PAUSED puis PLAYING après publication explicite. | Corréler réception, publication cible et état du relais dans cet ordre. Après libération, vérifier qu’une nouvelle demande admissible passe exactement une fois. |
| Expiration et retard | T-055 n’a pas exercé l’expiration de confirmation. | Retenir la publication jusqu’au-delà de l’échéance. Vérifier l’échec observable et la libération, puis confirmer tardivement. Une mise à jour native légitime ne doit pas transformer l’échec passé en succès, rejouer l’ordre ou acquitter une autre tentative. Vérifier séparément la reprise sans confirmation tardive et avec celle-ci, en distinguant les demandes par chronologie et journal. |

### SC-01

**Play froid** · **N3 + N1, N4 · Créer** — ON, aucun processus ni session cible, HOME → Play explicite.

Un lancement utile puis un Play sur la première session admissible. Aucun second envoi après confirmation. Processus, token, journal puis audio. R-005 ne prouve pas le trajet Binder actuel. Refaire directement sans passer par Pause.

- Appuis — R6 H5 H10 V51 V11 R22 R23.
- Dispositions — OBJ-002, DEC-003, EF-010, UC-003, RG-011, CL-003, CA-002, CA-004, FAI-003, EF-V1-008, CA-V1-016, FAI-V1-006.

### SC-02

**Exception Pause** · **N1 + N3, N4 · Compléter** — Liste accessible vide → Pause, puis session transitoire et disponible.

Un lancement, Play seul, attendre PLAYING. Aucune Pause envoyée. Lancements, états et journal. T-015 à automatiser en N1 et N3. N4 opportuniste uniquement dans MAT-A (ARB-MAT-007).

- Appuis — R1 P08 V15 R23 R36.
- Dispositions — DEC-003, DEC-007, DEC-015, DEC-033, DEC-035, EF-010, UC-003, RG-011, CL-003, CA-004, EF-V1-008, CA-V1-016.

### SC-03

**Sens et association** · **N1 + N2, N3, N4 · Compléter** — Session unique prête → alterner Play et Pause, utiliser MANUAL en N3, confirmer puis changer nativement.

Une commande du bon sens par demande. Publier état constaté, jamais anticipé, aucun écho. Comparer port, cible et publication avant/après. Compter aussi les appels tardifs. Audio et verrouillage en 31.

- Appuis — R5 R12 Q2 Q4 P02 P03 P05 H6 V48 V51 R22 R25 R27 R30 R35 R38 R39 M27 Q6.
- Dispositions — OBJ-001, OBJ-005, DEC-006, DEC-015, DEC-032, DEC-034, EF-010, EF-017, UC-002, UC-014, RG-007, RG-009, RG-010, RG-015, RG-029, RG-032, RG-043, CL-018, CA-002, CA-006, CA-018, CA-033, FAI-002, EF-V1-008, RG-V1-024, RG-V1-052, ENF-V1-001, CA-V1-016, FAI-V1-006.

### SC-04

**Exclusions** · **N1 + N2, N3 · Compléter** — Session en connexion ou buffering → chaque commande, puis stabilisation ou accès perdu.

Attente bornée sans lancement ni conversion abusive. Conserver sens et token, pas de fausse lecture. Horloge et transitions Android, croiser les quatre actions et la perte d’accès.

- Appuis — R2 R3 R4 R16 Q2 Q5 R24 R25 R26 R31 Q6 Q7.
- Dispositions — DEC-007, DEC-015, DEC-033, RG-010, RG-011, RG-041, CL-015, CL-018, CA-006, CA-034, EF-V1-008, CA-V1-013.

### SC-05

**Recherche expirée** · **N1 + N2, N3 · Compléter** — Session qui ne devient pas disponible ou lancement refusé → laisser expirer puis rétablir.

Échec signalé, aucune autre cible, aucun rejeu, nouvelle commande seule recevable. Vérifier raison et bornes avant/à/après 30 s, journal et motif. Suspension V0 distincte du refus immédiat.

- Appuis — R6 R12 R16 Q5 H13b H14 R23 R26 R34 R36 Q7.
- Dispositions — UC-003, RG-026, RG-028, RG-029, RG-041, RG-042, ETAT-004, CL-004, CL-005, CA-017, CA-018.

### SC-06

**Confirmation absente en mode MANUAL** · **N1 + N3 · Compléter** — Envoi accepté sans transition → laisser expirer puis confirmer tardivement.

Échec à échéance, libération, aucun renvoi ni faux succès. Nouvelle demande possible. Distinguer échéance 20 s et réponse IPC. Contrôler résultat, commandes puis ancienne notification.

- Appuis — R6 R18 P05 R27 R28 R30 R34 R40 M27 M28.
- Dispositions — RG-042, CL-005, CA-017, CA-V1-016.

### SC-07

**Sélection refusée** · **N1 + N2, N3 · Compléter** — Accès impossible, autre package ou deux tokens Spotify → interroger puis demander les quatre actions.

Pas de sélection arbitraire, conversion ou émission sur erreur ou ambiguïté. Autre package seul non admissible, distinguer absence confirmée. Inventaire, raison et journaux par token. Encadrer la commande par deux lectures. P06 seul insuffisant.

- Appuis — R2 R15 M3 Q3 P06 FIL R24 R35 R40 Q6.
- Dispositions — DEC-001, DEC-007, DEC-033, RG-011, RG-015, RG-026, RG-041, CL-016, CA-034, FAI-015, RG-V1-013, CL-V1-003, CA-V1-013.

### SC-08

**Perte et remplacement** · **N1 + N2, N3 · Compléter** — Token A suivi ou en attente → détruire, remplacer par B, rappeler A.

Secours PAUSED après perte d’association, pas de transfert ni écrasement par A. Nouvelle demande requise. Comparer tokens, abonnements, états et trios. P07 prouve le remplacement côté cible, pas la réaction complète.

- Appuis — R7 R8 R16 M4 M5 Q3 Q4 P07 H6 R32 R33 R37 R38 R39 R40 Q6.
- Dispositions — EF-017, UC-015, RG-043, RG-044, CL-017, CA-033, RG-V1-055, UC-V1-005, CL-V1-004, CA-V1-013.

### SC-09

**Capacités et sauts** · **N1 + N2, N3 · Compléter** — Lecture et pause, session absente puis présente → varier les deux drapeaux et demander chaque saut.

Aucun démarrage, action annoncée seulement si admissible, zéro ou un envoi selon capacité. Fin sans attendre le titre, aucune bascule imposée. Observer masque du relais, port et journal. Varier les capacités pendant le cycle, y compris erreur et remise en état.

- Appuis — R13 R14 R16 R19 R20 Q2 Q4 P03 R29 R31 R35 R37 Q6.
- Dispositions — UC-004, RG-012, CL-011, EVO-V1-005, EVO-V1-006, EF-V1-006, EF-V1-007, RG-V1-041, RG-V1-042, RG-V1-043, RG-V1-045, RG-V1-050, RG-V1-055, RG-V1-056, UC-V1-008, UC-V1-009, CL-V1-005, CL-V1-006, CA-V1-010, CA-V1-011, CA-V1-012, CA-V1-013, CA-V1-015, FAI-V1-005.

### SC-10

**Concurrence** · **N1 + N3, N4 · Compléter** — Chacune des quatre tentatives → injecter chacune des quatre commandes en disponibilité, envoi réentrant et confirmation applicable.

Conserver tentative et échéance, aucune préemption, file ou répétition. Accepter une nouvelle demande après fin. Journal et barrière de phase. Ne pas confondre deux arrivées successives avec un chevauchement. Refaire physiquement les cas reproductibles.

- Appuis — R17 R18 R21 R5 M16 M25 H14 R29 R30 M27.
- Dispositions — DEC-041, EF-018, UC-018, RG-019, CL-012, CA-021, EF-V1-009, EF-V1-010, RG-V1-049, RG-V1-052, UC-V1-011, ENF-V1-001, CA-V1-014, FAI-V1-006.

### SC-11

**Doublons immédiats, tardifs et rejeu** · **N3 + N1 · Compléter** — Référence antérieure au stimulus → succès, refus ou échec puis callbacks tardifs et reprise.

Séquence exacte à chaque génération, silence jusqu’au terme justifié, pas de rejeu sur autre token. Conserver historique cumulatif même après erreur. Couvrir tout l’intervalle avant purge, pas seulement 1 s.

- Appuis — P03 P06 P09 R8 H14 R22 R26 R27 R29 R32 R33 R36 R38 et [T-066](../test-results/test066_n3_result.txt).
- Dispositions — RG-015, RG-019, RG-027, CL-005, CA-017, CA-021, FAI-015, RG-V1-043, CA-V1-014.

### SC-12

**Suivi indépendant** · **N1 + N2, N3 · Compléter** — ON sans commande et session existante → modifier les données en lecture et pause, perdre puis retrouver l’accès.

Suivre la seule session Spotify, publier sur changement, sans modifier l’association ni produire de commande. Comparer abonnements, données et commandes en parallèle. P04 suit déjà un lancement.

- Appuis — M1 M3 M5 M6 M9 M15 M10 M16 Q3 Q4 P04 V46 V39 M27 M28 M29 M32 Q8.
- Dispositions — DEC-040, EF-017, RG-031, EVO-002, CA-032, EVO-V1-003, EF-V1-003, EF-V1-010, RG-V1-013, RG-V1-015, RG-V1-016, RG-V1-017, RG-V1-018, RG-V1-022, RG-V1-023, RG-V1-024, RG-V1-046, RG-V1-047, RG-V1-054, UC-V1-002, UC-V1-003, UC-V1-004, CL-V1-003, ENF-V1-002, CA-V1-004, CA-V1-015, FAI-V1-002, FAI-V1-003.

### SC-13

**Trio indivisible** · **N1 + N2, N3 · Compléter** — Ancien trio connu → quatre couples de textes × durée valide ou inconnue, puis blanc, zéro, négatif, durée seule et objet nul.

Marqueurs exacts, durée positive en ms ou omise, aucun emprunt. Distinguer objet nul et trio tout inconnu. Vérifier chaque sortie publiée puis relue du cache. Les huit allers-retours JVM ne valident pas la construction Android des champs.

- Appuis — M2 M6 M11 M12 M13 M14 M15 F2 Q4 P04 M26 M33 Q8.
- Dispositions — DEC-040, EVO-V1-003, EF-V1-004, RG-V1-007, RG-V1-014, RG-V1-016, RG-V1-026, RG-V1-028, RG-V1-037, RG-V1-038, RG-V1-039, RG-V1-040, RG-V1-047, CL-V1-001, CA-V1-006.

### SC-14

**Écritures** · **N1 + N3 · Compléter** — Fichier nouveau puis existant → répéter, changer uniquement la durée, la retirer puis perdre la session.

Un seul trio durable, remplacement cohérent, aucune réécriture à valeur identique ni effacement sur perte. Compteur et ordre des écritures, réouverture et contenu. Vérifier stockage Android en plus des doubles.

- Appuis — F1 F2 M5 M17 M18 M20 M21 M24 V40 M26 M29 M30 M31 M34.
- Dispositions — DEC-040, EVO-002, EVO-V1-004, EF-V1-005, RG-V1-025, RG-V1-026, RG-V1-027, RG-V1-028, RG-V1-029, RG-V1-035, RG-V1-040, ENF-V1-003, CA-V1-018, FAI-V1-004.

### SC-15

**Repli et corruption** · **N1 + N2, N3 · Compléter** — Fichier absent, tronqué, altéré, temporaire seul ou données effacées → restaurer sans session.

Titre Media Routeur, artiste vide et durée absente sans cache. Pas de crash ni impact sur Play/Pause. Un trio inconnu valide reste distinct. Lire fichier et métadonnées publiques, puis tester commande et remplacement. Absence de publication JVM ne prouve pas le titre du relais.

- Appuis — REPLI F3 F4 M3 M22 M25 M33 F5 F6 Q8.
- Dispositions — EF-V1-005, RG-V1-006, RG-V1-007, RG-V1-034, CL-V1-002, CA-V1-009.

### SC-16

**Échecs et ordre disque** · **N1 + N3 · Compléter** — Retarder restauration, alterner OFF/ON, injecter erreurs de lecture, publication, nettoyage et écriture.

Ancien résultat rejeté, dernière valeur durable préservée, nouvelle écriture possible. Ni fuite du contenu ni effet sur commande. Files pilotées, diagnostics, journal. Vérifier erreurs Android accessibles sans altérer le produit.

- Appuis — M9 M10 M16 M18 M19 M22 M23 M24 M25 F4 M27 M29 M30 M31 M32 M34 Q9.
- Dispositions — EF-V1-010, RG-V1-033, RG-V1-054, CL-V1-003, CL-V1-004, CL-V1-007, CA-V1-015.

### SC-17

**Cache à travers les cycles** · **N3 + N1, N4 · Compléter** — Trio témoin → perte, OFF/ON, recréation de processus, installation compatible puis reboot.

Restaurer le dernier trio sans lancer Spotify ni déduire une lecture. Reboot du téléphone indicatif avec repli. Préserver seulement le cache et l’intention du cas, comparer empreinte et publication à chaque frontière. Distinguer réinstallation et montée de version.

- Appuis — M7 M17 M19 M20 V40 V49 H12 M26 M29 M32 M33 M34.
- Dispositions — EVO-V1-004, EF-V1-005, RG-V1-029, RG-V1-030, RG-V1-031, RG-V1-032, UC-V1-005, UC-V1-006, UC-V1-007, CL-V1-008, CA-V1-004, CA-V1-007, CA-V1-008, FAI-V1-004.

### SC-18

**Intention durable** · **N1 + N2, N3 · Compléter** — Non configuré puis ON/OFF → sauvegarde en cours, refus, succès et recréation.

Attendre durabilité, garder intention antérieure sur erreur, bloquer commandes pendant OFF. Aucun doublon à la reprise. Comparer modèle, disque et session. Compléter par exception, absence de rappel et restauration échouée si accessibles.

- Appuis — R9 R10 R11 R12 R20 H11 H12 R41 R42 R43 R45.
- Dispositions — DEC-019, EF-007, UC-005, UC-006, RG-002, RG-003, RG-005, RG-006, RG-023, CFG-001, ETAT-002, CA-008, RG-V1-005, CA-V1-016.

### SC-19

**Configuration et menu** · **N2 + N3, N4 · Compléter** — Installation propre, prérequis variés → ouvrir, terminer, consulter, désactiver depuis chaque état ON.

Explications, cible fixe, ON initial après succès seulement, quatre positions/couleurs/motifs cohérents. Aucun réglage de commande, Scan ou effacement. Vue et ressources, UI réelle, lisibilité physique. Modèle JVM et bouton du POC insuffisants.

- Appuis — R9 R11 R12 Q1 P00 H3 H4 UI R43 R44 R45 R46 Q10.
- Dispositions — DEC-001, DEC-009, DEC-012, DEC-013, DEC-021, DEC-022, DEC-023, EF-008, EF-009, UC-001, UC-010, RG-001, RG-022, RG-024, RG-030, CFG-001, CFG-002, CFG-003, ETAT-001, ETAT-002, ETAT-003, ETAT-004, ENF-010, CA-020, CA-026, FAI-008, RG-V1-036, ENF-V1-006.

### SC-20

**Autorisations** · **N2 + N3, N4 · Compléter** — Refus initial puis révocation séparée de chaque droit → réglages et retour.

Détection et motif actionnable, intention préservée, arrêt du suivi non autorisé, cache conservé. Relecture à la reprise sans session double. Intent, onResume, état de service et UI système. Séparer listener et superposition, restaurer uniquement sur AVD autorisé.

- Appuis — R11 H13a P00 R43 Q10.
- Dispositions — DEC-011, DEC-022, RG-006, ETAT-003, CL-007, CA-018, CA-027, FAI-010, CL-V1-008.

### SC-21

**Listener et assemblage** · **N3 + N1, N2 · Compléter** — ON puis OFF → déconnecter, reconnecter, notifier une ancienne instance et couper pendant le démarrage.

Une session au plus, ordre activation, publication, suivi puis libération. Aucune réactivation en OFF, aucun callback tardif opérant. Vérifier service connecté, tokens et abonnements. Une ligne dumpsys seule ne prouve pas la reconnexion.

- Appuis — R11 R8 M7 M8 P01 H11 H13a R41 R42 R43 R44 R46 Q10.
- Dispositions — UC-005, UC-006, RG-002, ETAT-004, CA-008, UC-V1-006.

### SC-22

**Silence spontané** · **N3 + N1, N4 · Compléter** — Cible arrêtée → ouverture, activation, reprise, restauration, événements de métadonnées ou changements natifs sans commande.

Ni lancement ni commande fabriquée, état conforme, aucun Play implicite. État initial et final, historique continu des processus et callbacks. Une photo du processus ne suffit pas.

- Appuis — R9 R11 M10 M25 P00 V16 H3 H9 H11 H12 R33 R34 R39 R41 R42 R44 R45 R46.
- Dispositions — UC-001, RG-043, RG-045, CL-020, CA-009, CA-032, CA-033, CA-035, RG-V1-018, RG-V1-033, UC-V1-007, CA-V1-020.

### SC-23

**Présence de Spotify** · **N3 + N2, N4 · Compléter** — Paquet absent puis retiré et mis à jour sur environnement autorisé → consulter et réactiver.

Erreur si absence constatée, ON conservé, aucune correction interne ni autre cible. Rétablissement sur nouveau constat. Vue, événement package, inventaire et raison. Suspension seulement analogue. Mise à jour du client réel à documenter séparément.

- Appuis — H17 H13b UI R43 Q10.
- Dispositions — RG-016, RG-017, RG-021, ETAT-003, CL-001, CL-002, CL-014, CA-016, CA-028.

### SC-24

**Interruption** · **N3 + N4 · Compléter** — ON puis OFF → interruption du processus, crash isolé, arrêt forcé et balayage distingués.

Constater récupération native si possible, sinon reprise manuelle. Ni doublon ni rejeu ni mécanisme spécial exigé. PID, état durable, listener et session. Séparer panne système naturelle et arrêt provoqué. Risques T-016 et T-023 acceptés.

- Appuis — V19 V23 V16 V21 V22.
- Dispositions — DEC-008, DEC-014, DEC-019, DEC-036, DEC-037, DEC-038, EF-006, UC-008, UC-009, UC-012, RG-014, CL-008, CL-009, CL-010, CL-019, ENF-002, CA-013, CA-014, CA-015, FAI-009, FAI-014.

### SC-25

**Redémarrage** · **N3 + N4 · Compléter** — Intention ON puis OFF → redémarrer, déverrouiller sans ouvrir l’application.

Restaurer intention et disponibilité native si possible. OFF sans session, jamais de lecture spontanée. Dumps avant ouverture et après déverrouillage. Conserver stockage témoin. Refaire sur OEM.

- Appuis — H12 V40 V20.
- Dispositions — EF-001, EF-007, UC-007, RG-004, ENF-002, CA-009, FAI-006, RG-V1-030, UC-V1-007, CA-V1-008.

### SC-26

**Identité et mise à jour** · **N2 + N3, N4 · Compléter** — Ancienne version signée et configurée → mise à jour puis ouvrir lanceur, paramètres et menu.

Nom exact, même package et signature compatible, droits et réglages préservés. Icône issue de l’original, lisible. Comparer manifeste, ressources et empreinte de l’original. En N4, simple contrôle visuel de non-régression sur le lanceur (ARB-MAT-010). T-049 ne couvre pas toute migration.

- Appuis — Q1 P52 V49 V50 V59 Vbuild PNG.
- Dispositions — EVO-V1-001, EVO-V1-002, EF-V1-001, EF-V1-002, RG-V1-001, RG-V1-002, RG-V1-003, RG-V1-004, RG-V1-005, RG-V1-008, RG-V1-009, RG-V1-010, RG-V1-011, RG-V1-012, RG-V1-032, UC-V1-001, ENF-V1-006, CA-V1-001, CA-V1-002, FAI-V1-001.

### SC-27

**Vie privée et architecture** · **Inspection + N2, N3 · Compléter** — APK et sources identifiés → inspecter manifeste, dépendances, sauvegarde, stockage, diagnostics et activité au repos.

Permissions utiles seules, cache local unique, aucun réseau propre, polling, export ou donnée média dans les logs produit. Revue statique puis collecte bornée et données témoins. Distinguer traces synthétiques du pilote et produit. Vérifier aussi absence de fausse confirmation.

- Appuis — H17 P10 M10 Vbuild APK M30 M31 M32 M34 Q9.
- Dispositions — DEC-025, RG-020, RG-031, ENF-008, ENF-009, ENF-013, ENF-015, CA-023, CA-031, CA-032, RG-V1-014, RG-V1-020, RG-V1-021, RG-V1-035, ENF-V1-002, ENF-V1-003, ENF-V1-004, ENF-V1-007, CA-V1-018.

### SC-28

**Maintenabilité** · **Inspection + N1, N2 · Compléter** — Comparer graphe de dépendances, évolutions prévues et séparation des modules.

Cœur indépendant et simple, aucune dépendance de test produit ou infrastructure anticipée injustifiée. Revue architecture, construction séparée et inspection DEX. Absence de quelques descripteurs insuffisante pour tout le graphe.

- Appuis — Vbuild P10 H17.
- Dispositions — ENF-011, ENF-012, CA-031, ENF-V1-004.

### SC-29

**Secours Garmin** · **N4 · Compléter** — OnePlus et Fenix E, ON sans autre source → sélectionner naturellement puis Play, Pause, reprise et volume.

Secours disponible, lecture audible et commandes fidèles sans sélection imposée. Pas de doublon. Relever source Garmin effective, son, session et journal. Comparer OFF puis ON.

- Appuis — H2 H5 H6 H10 V07 V48 V51 V01.
- Dispositions — OBJ-001, DEC-010, DEC-018, DEC-020, DEC-024, DEC-029, DEC-031, DEC-032, EF-012, EF-014, EF-016, UC-016, RG-008, RG-039, ENF-007, CA-001, CA-002, CA-006, FAI-001, FAI-012, ENF-V1-008.

### SC-30

**Chemin natif** · **N4 · Compléter** — Lecteur réel sélectionné directement, Spotify puis Canal+ → comparer commandes et volume OFF/ON.

Aucun détournement ni gestion Bluetooth. Accepter changement ultérieur de source. Si relais sélectionné, essai direct inconclusif. Noter source avant chaque geste, son et effet. ARB-MAT-009 maintient le contrôle d’effet de bord. La sélection de Canal+ par Garmin ne constitue pas un résultat exigé du relais.

- Appuis — H2 H6 H7 H11 V08 V01.
- Dispositions — OBJ-003, OBJ-005, DEC-002, DEC-020, DEC-030, DEC-031, DEC-039, EF-011, EF-013, UC-017, RG-002, RG-009, RG-040, ENF-014, CA-005, CA-007, CA-008, CA-030, FAI-004, RG-V1-024, RG-V1-048, UC-V1-010, CA-V1-017.

### SC-31

**Verrouillage et durée** · **N4 · Compléter** — Récents protégés, sans USB et UI fermée → verrouiller, laisser en veille puis commander à froid et à chaud.

Fonctionnement en fond, sans ouverture récurrente ni perte native. Noter interruptions et délais sans seuil. Journal utilisateur, source, son et horodatages. Doze forcé distinct de durée naturelle.

- Appuis — H10 H12 Vusage V17.
- Dispositions — DEC-004, DEC-008, DEC-013, DEC-016, DEC-024, DEC-037, EF-002, EF-003, EF-004, ENF-001, ENF-007, CA-001, CA-010, CA-012, CA-036, FAI-003, FAI-007, EF-V1-008, RG-V1-052, ENF-V1-001, CA-V1-016, FAI-V1-006.

### SC-32

**Casque et coexistence** · **N4 · Créer** — Shokz et autres équipements de référence seuls puis avec montre → commandes, volume et reconnexions automatiques OFF/ON.

Préserver Play/Pause, volume et connexion native sans exiger de relais casque. Observer audio et appareils réellement associés. Le report de R-008 en V0 ne vaut pas dispense. Vérifier la coexistence avec Garmin dans MAT-F, en commun avec SC-33.

- Appuis — H8 H9 V18.
- Dispositions — OBJ-003, DEC-018, DEC-020, EF-005, EF-014, UC-011, RG-008, ENF-014, CA-003, CA-007, CA-011, CA-030, FAI-004, CA-V1-017.

### SC-33

**Bluetooth montre** · **N4 · Compléter** — Garmin seule avec et sans Spotify → déconnexion puis reconnexion automatique.

Intention stable, commandes et volume fonctionnels, aucune ouverture spontanée. Dans MAT-F, comparer OFF et ON côté Android et montre, puis partager le contrôle de coexistence avec SC-32.

- Appuis — H9.
- Dispositions — OBJ-003, DEC-018, EF-005, EF-014, UC-011, ENF-014, CA-011, CA-030, CA-V1-017.

### SC-34

**Hors connexion** · **N4 · Compléter** — Contenu téléchargé et client réel → couper réseau sur cible autorisée puis commander à chaud et à froid.

Lecture locale possible sans réseau du relais. Aucune promesse sur contenu distant. Vérifier connectivité, son et journaux, restaurer réglages convenus.

- Appuis — H15.
- Dispositions — RG-020, CL-013, ENF-009, CA-022, ENF-V1-008.

### SC-35

**Sauts natifs** · **N4 · Compléter** — Garmin via relais et Spotify en lecture puis pause → Suivant et Précédent avec retour au début possible.

Un ordre par geste, Spotify décide du résultat. Aucune répétition sur titre inchangé ni dégradation Play/Pause. Source, piste, son et journal. Compléter par 09 pour comptage exact côté cible synthétique.

- Appuis — V25 V48 V51.
- Dispositions — OBJ-003, DEC-006, DEC-032, EF-010, EF-012, UC-004, RG-007, RG-008, RG-012, CFG-003, CL-011, ENF-014, CA-007, FAI-002, FAI-004, EVO-V1-005, EVO-V1-006, EF-V1-006, EF-V1-007, RG-V1-041, RG-V1-042, RG-V1-044, RG-V1-045, RG-V1-053, UC-V1-008, CL-V1-006, CA-V1-010, CA-V1-011, FAI-V1-005, FAI-V1-006.

### SC-36

**Affichage Garmin** · **N4 · Compléter** — Piste réelle avec ou sans commande relayée → changer pendant écran allumé puis éteint, réveiller et perdre session.

Dernier trio et rafraîchissement natif si sélection du relais. Aucune obligation de progression mémorisée. Comparer Spotify, publication et montre. Durée brute à corroborer côté Android, ne pas déduire du seul cercle.

- Appuis — V39 V40 V46.
- Dispositions — DEC-039, EVO-002, EVO-V1-003, EF-V1-004, RG-V1-017, RG-V1-019, UC-V1-003, CA-V1-003, CA-V1-004, CA-V1-005, FAI-V1-002.

### SC-37

**Ressources** · **N4 · Compléter** — Versions et charge consignées → repos, lecture, arrêt et lancement à froid comparables.

Documenter mémoire, CPU, énergie, latences et limites. Pas de seuil éliminatoire. Fenêtres indépendantes, mêmes conditions, distinguer délai Android et perception. Données batterie manquantes.

- Appuis — H10 H16 V24 V47 V48.
- Dispositions — ENF-004, ENF-005, ENF-006, CA-024, CA-025, ENF-V1-005, CA-V1-019, FAI-V1-007.

### SC-38

**Banc isolé** · **N3 · Compléter** — Profil vierge et identités connues → refus synthétiques puis démarrages indépendants et ordres variés.

Refuser cible ou APK inattendu, aucune action physique. Répétitions indépendantes et diagnostic par étape. Contrôler empreintes, état préalable, journaux et code final. Pas d’extrapolation à un téléphone connecté.

- Appuis — P00 P01 P10 P52 H1 H18 et [T-066](../test-results/test066_n3_result.txt).
- Dispositions — Contrôle transversal de tous les N3, F04 et F07 de la synthèse, ARCH-008. Aucun critère fonctionnel ajouté.

### SC-39

**Menu après erreur** · **N2 + N3 · Compléter** — Reprise de l’Activity après retour des réglages ou disparition d’une erreur → contrôler chaque transition.

Cible et intention distinctes du dernier constat, motif lisible, aucun état de lecture confondu avec disponibilité. Q10 couvre texte, couleur, position et Intent sur JVM. Confirmer les transitions système au niveau requis. R-004 donne uniquement des instantanés.

- Appuis — H4 H13a R43 R44 R46 Q10.
- Dispositions — DEC-023, DEC-042, EF-008, UC-009, UC-010, RG-017, RG-022, RG-023, RG-025, RG-028, RG-030, RG-032, ETAT-001, ENF-003, CA-017, CA-020, FAI-011.

### SC-40

**Erreurs internes client** · **N4 · Créer** — Client réel en erreur documentée → observer une demande admissible puis retour à la normale.

Aucune tentative de réparer Spotify, aucune redirection, diagnostic limité aux faits visibles. Recouper journal et comportement client. Si erreur interne non observable, conserver la revue de code et déclarer la limite.

- Appuis — H17.
- Dispositions — EF-011, RG-013, RG-018, CL-006, CA-029.

### SC-41

**Contrat du codec** · **N1 · Conserver** — Répertoire temporaire → écrire puis relire chaque combinaison connue/inconnue avec et sans durée.

Un seul enregistrement restitué exactement. Ni confusion entre trio inconnu et fichier absent ni restauration de staging. Objets relus et nombre de fichiers, hors stockage Android.

- Appuis — F1 F2 F3 F4 F5 F6.
- Dispositions — RG-V1-025, RG-V1-028, RG-V1-037, CL-V1-007, CA-V1-006.

### SC-42

**Ordonnancement logique** · **N2 · Conserver** — Looper suspendu → programmer deux échéances identiques et une annulée, avancer par pas.

Tâche immédiate puis paire dans l’ordre et jamais l’annulée. Liste des rappels avant et après échéance. Ne mesure ni charge ni Binder.

- Appuis — Q5 Q7.
- Dispositions — RG-041, RG-042.

## 4. Index inverse des tests et preuves

### Comment affecter une preuve à une ligne

Chaque ligne d’une même série hérite de l’environnement, de la dernière trace disponible et des limites ci-dessous. Le nom de méthode renvoie à son annotation dans le fichier effectif. Les ID indiqués avant SC sont les dispositions témoins de l’assertion, pas une déclaration de couverture complète. Pour les preuves composites, lire le sous-cas vérifié et les renvois vers les fiches du §3.

| Série | Dernière preuve repérée et représentativité |
|---|---|
| R, M, F | [T-062](../test-results/test062_n1_result.txt) · 46 R, 34 M, 6 F, réussis deux fois. [T-060](../test-results/test060_n1_result.txt) · 40 R, 25 M, 4 F, tous réussis deux fois. Historique antérieur sous Windows, JDK 21, Maven/Jupiter, V1.0. [T-055 régression](../test-results/test055_regression_result.txt), 50 succès, 0 échec, erreur ou ignoré. Preuve agrégée, [T-054](../test-results/test054_n1_result.txt) et [audit](AUDIT_V1_5_TESTS.md) corroborent les groupes. Les 50 noms des XML Surefire locaux hors Git correspondent aux 21 + 25 + 4 méthodes, sans attribution certaine de leur date à T-055. R simule environnement, service, port et horloge. M pilote sources et files, sans véritable raccordement du relais Android. F vérifie des fichiers temporaires réels, hors cycle de processus Android. |
| Q | [T-065](../test-results/test065_n2_result.txt) · Lot 3, Q1 à Q10 réussis aux trois passages. [T-063](../test-results/test063_n2_result.txt) · Q1 à Q10 réussis trois fois. [T-061](../test-results/test061_n2_result.txt) · 5/5 aux trois passages sur la base du lot 1. Historique sous Windows, JDK 21, Gradle/Robolectric 4.18.1 API 35. Cinq méthodes nommées réussies deux fois dans T-055, en ordre normal puis inverse hors connexion. Antécédents T-053 sur produit `da93fa9`, POC `e550a33` selon rapport, [froid](../test-results/test053_cold_result.txt), [en ligne](../test-results/test053_online_result.txt), [hors ligne](../test-results/test053_offline_result.txt). T-054 après intégration, [normal](../test-results/test054_normal_result.txt), [hors ligne](../test-results/test054_offline_result.txt), [inverse](../test-results/test054_reverse_result.txt), [autre checkout](../test-results/test054_override_result.txt). Les rapports historiques citent leurs propres SHA. Les traces actuelles ont été centralisées par `a61a883`. |
| P52 | [Script T-052](../tools/test052_smoke.ps1) sur Windows, WHPX et MediaRouteur_API35, V1.0 reconstruite. Conclusion de l’audit d’environnement uniquement pour le smoke. |
| P00 à P10 | T-055 du 14 décembre 2026, base annoncée `d9b1593`, preuves publiées par `5a3c355`. Windows, AVD Pixel 6 Android 15 Google Play x86_64 révision 9, V1.0 code 6. [Trace et Logcat](../test-results/test055_n3_result.txt) et [six refus](../test-results/test055_isolation_result.txt). P00 désigne la préparation. P01 à P10 reprennent les points du rapport, regroupés dans un parcours, sans dix résultats indépendants. |
| H | [Bilan du 8 décembre](recette000_bilan.md), V0 code 1, archive de sources déclarée `2e278dd`, identité APK sous réserve. OnePlus CPH2465 OxygenOS 15, Fenix E, Garmin Connect 5.31.1, Spotify 9.2.4.2659 et Canal+ 5.73.0-42749. Les fichiers recette cités dans le bilan ne sont pas versionnés ici. H13a et H13b séparent les deux paires du même essai. |
| V | Sources historiques par campagne, V0 puis [V1 §§10 à 12](SPECIFICATIONS_V1.md). Voir [table de correspondance des builds](BUILD_V1.md) pour V1-02bis `ed056ff`, V1-03 `6d7f4dd`, V1-04 `cc9d331`, V1-04ter `fa14e70`. SHA de sources rapportés, sans preuve individuelle d’installation sauf indication spécifique. Ne pas attribuer à un essai la configuration précise d’un autre. |

**Lecture de T-055.** L’[orchestrateur](../tests/n3/run.ps1) utilise le [profil](../tests/n3/environments/api35.psd1), une copie temporaire de définition AVD et un serveur ADB dédié. Il contrôle série, virtualisation, identité, API, démarrage, utilisateur et ABI. L’installation interdit le remplacement. Il arrête le simulateur entre passages. Le [pilote Probe](../tests/n3/driver/src/main/java/com/androidmediarouter/testdriver/Probe.java) observe le relais et cible séparément. La [Fixture](../tests/n3/simulator/src/main/java/com/spotify/music/Fixture.java) journalise ordre, commande, génération et temps monotone avant publication. Elle peut modifier les actions, ajouter, désactiver et remplacer des sessions. Ce sont des capacités du banc. Le mode actions n’est pas exercé et les sauts simulés conservent l’état sans jouer de piste. La fixture ne contient pas d’assertion autonome.

**Mesure du code.** T-054 et T-055 rapportent les mêmes compteurs JaCoCo. N1, 17 classes JVM, 459/500 lignes, 247/301 branches, 78/81 méthodes. N2, classes produit hors R et BuildConfig, 279/908 lignes, 93/468 branches, 70/184 méthodes. Périmètres différents, aucun cumul. Mesure N1 actualisée au §2 pour T-060. Aucune instrumentation de couverture du produit N3.

### N1 · RelayTest

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| REPLI | Inspection · [FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java) | activate construit le titre avec le label seul. publishMetadata remplace titre et artiste et inclut la durée seulement si présente. Confirmer le résultat public sur cache illisible. | SC-15 |
| R1 | [confirmedAbsenceConvertsPauseAndOnlySendsOnePlay](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L140) | Absence puis connexion et pause → un lancement, 30 s puis 20 s, PLAY seul, états PAUSED puis PLAYING et fin. | RG-011 · SC-02 |
| R2 | [failedOrAmbiguousReadCannotStartSpotify](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L158) | Lecture impossible ou ambiguë + Pause → ni envoi ni ouverture, erreur sans timer. | RG-041 · SC-04 SC-07 |
| R3 | [transientPauseRetainsMeaningAndDoesNotLaunch](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L171) | Buffering puis lecture → Pause seule après stabilisation, sans ouverture. | RG-010 · SC-04 |
| R4 | [transientPlayWaitsWithoutLaunchingAgain](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L183) | Connexion puis pause → Play seul sans lancement. | RG-041 · SC-04 |
| R5 | [concurrentIgnoredThenSuccessiveAcceptedAndNativeUpdateOnlyPublishes](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L192) | Play en cours, Pause puis états natifs → une émission avant nouvelle Pause, état publié et timer libéré. | RG-019 · SC-03 SC-10 |
| R6 | [availabilityAndConfirmationExpiryAllowNewAttempts](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L207) | Play sans session puis Play sans confirmation → erreurs en déclenchant les deux timers, deux envois au total après nouvel essai. Aucun temps réel mesuré. | RG-042 · SC-01 SC-05 SC-06 |
| R7 | [replacementDoesNotRetargetAndFallbackReturns](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L221) | Pause sur A transitoire remplacé par B → secours, erreur, rien vers B avant nouvelle Pause. | RG-044 · SC-08 |
| R8 | [stopCancelsAndLateCallbacksCannotReplay](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L234) | Arrêt pendant Play puis listener et timer capturés → ni commande ni résultat. | RG-027 · SC-08 SC-11 SC-21 |
| R9 | [configurationChecksReadinessAndWaitsForDurableOn](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L248) | Configuration incomplète puis écriture différée → activation seulement après ON durable, Normal sans lancement. | RG-001 · SC-18 SC-19 SC-22 |
| R10 | [failedWriteKeepsPreviousIntentionAndOffBlocksPendingCommand](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L265) | OFF en sauvegarde puis rejet → libération, zéro lancement, ON conservé et motif d’enregistrement. | RG-023 · SC-18 |
| R11 | [persistedOffStaysOffAcrossReconnectAndStatesReflectPrerequisites](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L279) | OFF relu, superposition absente puis restaurée et déconnexion → Disabled, Error, Normal, Unavailable, une libération. | RG-022 · SC-18 SC-19 SC-20 SC-21 SC-22 |
| R12 | [commandFailureRetainsOnAndLaterObservedSuccessRestoresNormal](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L300) | Accès en erreur puis refresh et nouveau Play confirmé → ON et erreur maintenus puis Normal, PLAY seul. | RG-029 · SC-03 SC-05 SC-18 SC-19 |
| R13 | [eachSkipSendsOnceInPlayAndPauseAndEndsWithoutConfirmation](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L323) | En lecture et pause avec actions → PREVIOUS puis NEXT une fois chacun, sans timer, écoute supplémentaire ou confirmation fictive. | RG-V1-056 · SC-09 |
| R14 | [eachSkipIgnoresAbsenceAndChecksItsOwnActionFlag](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L340) | Vide puis action opposée seule → aucun saut, lancement, timer ni résultat. | RG-V1-055 · SC-09 |
| R15 | [skipAmbiguityAndAccessFailureFailWithoutLaunchOrSend](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L356) | Ambiguïté ou accès impossible → motif différencié, ni saut ni lancement. | CL-V1-003 · SC-07 |
| R16 | [skipWaitsForTransientSessionButTimesOutOrRejectsReplacement](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L370) | Précédent en connexion → 30 s programmées, LOST ou SESSION_TIMEOUT sans envoi et observation libérée. | CA-V1-013 · SC-04 SC-05 SC-08 SC-09 |
| R17 | [allSixteenConcurrentPairsAreIgnoredDuringAvailability](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L388) | 4 × 4 pendant disponibilité → même échéance, première commande seule, aucun lancement. | RG-V1-049 · SC-10 |
| R18 | [skipsDoNotInterruptPlayOrPauseConfirmation](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L407) | Sauts pendant confirmation Play ou Pause → même timer de 20 s, seul ordre initial, succès après confirmation. | CA-V1-014 · SC-06 SC-10 |
| R19 | [skipKeepsExistingAssociationEvenOnSendError](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L425) | Association existante puis échec NEXT → SEND, même listener et token, mise à jour des capacités sans nouvelle commande. | RG-V1-050 · SC-09 |
| R20 | [offCancelsSkipAndRejectsLateEvents](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L446) | OFF en attente de saut puis événements tardifs → aucun envoi ou lancement, actions de secours absentes. | RG-002 · SC-09 SC-18 |
| R21 | [commandDuringSkipSendIsNotQueuedAndLaterPlayCanProceed](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L467) | Play réentrant pendant NEXT → NEXT seul, puis nouveau Play possible et 20 s programmées. | RG-019 · SC-10 |
| R22 | [coldPlayWaitsForFirstUsableSessionAndNeverReplays](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L484) | Play direct à froid, session prête à 29 999 ms, confirmation après le terme initial. Un seul envoi, mise à jour native sans écho. | RG-011 · SC-01 SC-03 SC-11 |
| R23 | [refusedLaunchEndsImmediatelyWithoutImplicitRetry](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L508) | Lancement refusé pour Play et Pause, LAUNCH immédiat, aucune relance automatique, demande suivante admise. | RG-042 · SC-01 SC-02 SC-05 |
| R24 | [allCommandsRejectFailedOrAmbiguousDiscoveryBeforeAndDuringSearch](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L525) | Quatre commandes sur accès impossible ou ambiguïté au départ et pendant attente. ACCESS ou AMBIGUOUS sans lancement ni émission. | RG-041 · SC-04 SC-07 |
| R25 | [unavailableTransportActionWaitsWithoutChangingDirection](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L551) | Action Play ou Pause absente puis disponible juste avant échéance, sens et état conservés. | RG-010 · SC-03 SC-04 |
| R26 | [searchExpiryReleasesEveryCommandWithoutRetargeting](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L570) | Recherche transitoire, quatre commandes, SESSION_TIMEOUT à 30 s. Retour sans rejeu et Play explicite admis. | RG-042 · SC-04 SC-05 SC-11 |
| R27 | [lateConfirmationCannotReviveFailureOrAcknowledgeOppositeRequest](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L589) | Deux sens, CONFIRMATION_TIMEOUT à 20 s, état tardif publié sans transformer l’échec ni acquitter la demande opposée. | CL-005 · SC-03 SC-06 SC-11 |
| R28 | [deadlineAndStateAtSameInstantRespectDispatchOrder](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L616) | Confirmation et expiration au même instant logique, deux ordres de traitement, un seul résultat. | RG-042 · SC-06 |
| R29 | [allReentrantPairsAreDiscardedEvenWhenSendFails](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L632) | 16 paires pendant send avec et sans exception. Une tentative, pas de file, saut suivant accepté. | RG-V1-049 · SC-09 SC-10 SC-11 |
| R30 | [everyConcurrentCommandLeavesConfirmationAndPublicationIntact](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L662) | Deux confirmations × quatre concurrentes à 19 999 ms. Aucune anticipation dans les publications, échéance inchangée. | RG-019 · SC-03 SC-06 SC-10 |
| R31 | [skipsUseLatestIndependentCapabilitiesWithoutWaitingForTrack](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L687) | Deux sauts × quatre masques × deux états stables après buffering. Dernière capacité seule, sans attente de titre. | RG-V1-050 · SC-04 SC-09 |
| R32 | [replacementDuringConfirmationRequiresFreshDemandAndRejectsOldCallbacks](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L710) | Remplacement pendant confirmation Play/Pause, secours puis nouvelle demande sur B. Échéance et listener périmés sans effet. | RG-044 · SC-08 SC-11 |
| R33 | [activationRestorationAndOffNeverGenerateOrReplayCommands](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L734) | Restauration ON, OFF en recherche ou confirmation, quatre commandes OFF, réactivation et rappels tardifs sans ordre indu. | RG-045 · SC-08 SC-11 SC-22 |
| R34 | [serviceKeepsOnAndReportsDistinctTimeoutReasonsUntilSuccess](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L763) | Motifs distincts dans RelayService, ON conservé et indisponibilité jusqu’au succès suivant. | CL-005 · SC-05 SC-06 SC-22 |
| R35 | [ambiguityMasksSkipsOnStillLinkedSessionWithoutLosingPlayback](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L786) | A toujours actif en ambiguïté, état conservé, sauts masqués et NEXT refusé. Retour au masque courant. | RG-V1-050 · SC-03 SC-07 SC-09 |
| R36 | [searchAtDeadlineCannotReplayAfterTimeoutWins](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L807) | T-015 à 30 s. Disponibilité en premier → Play unique confirmé. Expiration en premier → SESSION_TIMEOUT sans envoi tardif. Un lancement et aucun timer résiduel dans les deux cas. | RG-011 · SC-02 SC-05 SC-11 |
| R37 | [disappearingTokenBetweenDiscoveryAndSendNeverReceivesAnOrder](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L825) | Pour les quatre commandes, disparition de A entre découverte et relecture après observation. LOST sans lancement ni envoi, timer et observation libérés. | RG-044 · SC-08 SC-09 |
| R38 | [disappearanceDuringSendDoesNotRetryOrConfirm](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L839) | Disparition pendant send pour Play et Pause. Un appel sur A, LOST et secours, sans transfert sur B ni rejeu après 30 001 ms. | RG-044 · SC-03 SC-08 SC-11 |
| R39 | [nativeLossAfterSuccessRestoresFallbackWithoutRelinking](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L854) | Play confirmé par relecture au retour de send. Remplacement natif par B → secours PAUSED, Play disponible et Pause indisponible, écoute détachée, aucun nouvel envoi. | RG-043 · SC-03 SC-08 SC-22 |
| R40 | [accessLossDuringConfirmationCancelsObservationAndRejectsLateSuccess](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L871) | Perte d’accès pendant confirmation Pause. ACCESS et secours, écoute libérée, aucune relance ni succès après rappel périmé et 20 001 ms. | RG-041 · SC-06 SC-07 SC-08 |
| R41 | [activationOnlyBecomesEffectiveAfterSuccessfulSaveAndSurvivesRecreation](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L888) | Activation retenue puis acceptée ou refusée. Intention durable et nombre de sessions actives vérifiés après recréation du service sur le même double, sans lancement. | RG-005 · SC-18 SC-21 SC-22 |
| R42 | [pendingOffBlocksDeliveryAndFailedSaveRestoresOnlyPriorIntention](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L914) | OFF en attente, quatre commandes bloquées, reconnexion puis sauvegarde acceptée ou refusée. Ancien rappel sans rejeu et une session au plus après décision. | RG-002 · SC-18 SC-21 SC-22 |
| R43 | [missingPrerequisitesBlockConfigurationAndRevocationCancelsPendingCommand](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L942) | Paquet, notifications ou superposition manquants séparément. Configuration bloquée, retrait pendant attente, motif et intention, reprise sans doublon puis Pause explicite. Modèle uniquement. | RG-006 · SC-18 SC-19 SC-20 SC-21 SC-23 SC-39 |
| R44 | [reconnectRejectsOldCallbacksAndDetachedViewStopsReceivingUpdates](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L986) | Déconnexion pendant Play puis double reconnexion. Ancien observateur détaché, indisponibilité puis retour normal, secours sans rejeu. | ETAT-004 · SC-19 SC-21 SC-22 SC-39 |
| R45 | [delayedInitialLoadBlocksConfigurationAndCommandsUntilRestored](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L1016) | Chargement initial différé, configuration et commandes bloquées, ON restauré sans lancement et une activation. | CFG-001 · SC-18 SC-19 SC-22 |
| R46 | [failedActivationKeepsIntentionAndRecoversWithoutImplicitPlay](../app/tests/src/com/androidmediarouter/app/application/RelayTest.java#L1037) | Échec d’activation puis deux rafraîchissements. Motif d’erreur, ON maintenu, une seule activation réussie, sans Play implicite. | RG-045 · SC-19 SC-21 SC-22 SC-39 |

### N1 · MetadataTrackerTest

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| M1 | [followsAnExistingSessionAtActivationWithoutAnyCommand](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L25) | Session préexistante à ON → publication différée de FIRST et un abonnement par niveau. | RG-V1-015 · SC-12 |
| M2 | [normalizesEachMissingFieldWithoutBorrowingFromPreviousTrack](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L38) | Après FIRST, titre seul, artiste seul, les deux manquants → liste exacte avec marqueurs, aucun emprunt. | RG-V1-039 · SC-13 |
| M3 | [absenceAndAmbiguityLeaveFallbackOrLatestAndAllowRecovery](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L50) | Vide et ambiguïté → pas de nouveau trio, désabonnement puis reprise avec SECOND. | CL-V1-003 · SC-07 SC-12 SC-15 |
| M4 | [staleCallbackCannotPublishOldDataEvenBeforeTheListEventArrives](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L69) | Ancien callback avant événement de liste → seulement FIRST puis SECOND, abonnements vérifiés. | CL-V1-004 · SC-08 |
| M5 | [destroyedSessionIsIgnoredEvenIfSystemStillListsItsToken](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L87) | Destruction avec token encore listé → désabonnement, pas de réutilisation, nouvelle session admise. | RG-V1-029 · SC-08 SC-12 SC-14 |
| M6 | [identicalPairsAndNullDataDoNotRepublish](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L101) | Même paire puis donnée nulle → une seule publication. | RG-V1-016 · SC-12 SC-13 |
| M7 | [offDetachesAndOnRepublishesLatestToTheNewFallbackSession](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L113) | OFF puis ON → désabonnements et republication du dernier trio. | UC-V1-006 · SC-17 SC-21 |
| M8 | [rapidOffBeforeDeferredStartNeverSubscribes](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L133) | OFF avant démarrage différé → aucun abonnement ni publication. | UC-V1-006 · SC-21 |
| M9 | [accessAndMetadataReadErrorsRetainLatestAndRecoverOnEvents](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L142) | Erreurs d’accès et de lecture → dernier trio gardé puis reprise, deux diagnostics. | CL-V1-003 · SC-12 SC-16 |
| M10 | [publicationAndCleanupFailuresDoNotInterruptCommandsOrExposePayload](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L160) | Publication et nettoyage échouent → PLAY, NEXT, PAUSE dans cet ordre sur port séparé, quatre diagnostics sans payload-secret. | CL-V1-007 · SC-12 SC-16 SC-22 SC-27 |
| M11 | [positiveDurationIsPublishedInMillisecondsWithoutConversion](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L188) | Durée positive → 245678 ms publiées. | RG-V1-014 · SC-13 |
| M12 | [missingZeroAndNegativeDurationsAreAbsentAndEquivalent](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L195) | Absente, nulle ou négative → même trio sans durée publié une fois. | RG-V1-038 · SC-13 |
| M13 | [changedTrackCarriesItsOwnDurationInTheSamePublication](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L205) | Morceau suivant → seconde publication avec sa durée propre. | RG-V1-028 · SC-13 |
| M14 | [changedTrackWithoutDurationCannotInheritPreviousDuration](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L216) | Morceau suivant sans durée → pas de durée héritée. | RG-V1-039 · SC-13 |
| M15 | [durationAloneTriggersPublicationButIdenticalTripletDoesNot](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L226) | Durée seule varie puis disparaît → liste exacte sans doublon. | RG-V1-016 · SC-12 SC-13 |
| M16 | [durationUpdatesNeitherConfirmPlayNorReleaseTheConcurrencyGuard](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L239) | Durée pendant Play → aucune confirmation, garde maintenue puis NEXT après confirmation. | RG-V1-054 · SC-10 SC-12 SC-16 |
| M17 | [cacheRestoresIntoARecreatedTrackerWithoutAnActiveSession](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L259) | Recréation sans session → restauration différée, une seule écriture. | RG-V1-030 · SC-14 SC-17 |
| M18 | [lateRestoreCannotReplaceNewSpotifyDataOrAffectItsPersistence](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L276) | Lecture tardive après nouveau trio → SECOND seul publié et durable. | RG-V1-026 · SC-14 SC-16 |
| M19 | [lateRestoreFromAStoppedWatchCannotPublishIntoNewSession](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L290) | Ancienne restauration après arrêt → aucune publication parasite dans la nouvelle session. | RG-V1-031 · SC-16 SC-17 |
| M20 | [offOnAndSessionLossKeepPersistedTrioAndIgnoreLateEvent](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L304) | OFF/ON et perte → FIRST republié, une écriture malgré événement tardif. | RG-V1-031 · SC-14 SC-17 |
| M21 | [orderedWritesIncludeDurationOnlyAndItsRemovalAndDeduplicatePersistedValue](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L326) | Files différées → historique FIRST, durée, FIRST sans doublon durable. | RG-V1-027 · SC-14 |
| M22 | [unreadableCacheKeepsFallbackAndWriteFailureCanBeRetried](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L342) | Lecture et première écriture en erreur → aucune restauration invalide, nouvelle écriture possible et diagnostics. | CL-V1-007 · SC-15 SC-16 |
| M23 | [failedWriteDoesNotChangeTheLastActuallyPersistedValue](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L367) | Échec de remplacement → ancienne valeur durable conservée, déduplication sur valeur réellement écrite. | CL-V1-007 · SC-16 |
| M24 | [metadataAccessFailureCannotOverwriteTheCache](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L386) | Accès en échec → aucun écrasement du cache. | CL-V1-003 · SC-14 SC-16 |
| M25 | [cacheRestoreAndPersistenceFailureDoNotAlterCommandConcurrency](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L403) | Restauration et panne de stockage pendant Play → état et garde conservés, PREVIOUS après confirmation seulement. | RG-V1-033 · SC-10 SC-15 SC-16 SC-22 |
| M26 | [eachSnapshotIsPublishedAndRestoredWithoutBorrowingFields](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L573) | 36 combinaisons de textes et durées après un trio connu. Doublon, objet nul et perte de session, deux publications et deux écritures, relecture après recréation sans réécriture. | RG-V1-028 · SC-13 SC-14 SC-17 |
| M27 | [delayedRestoreAndFailedWriteCannotConfirmOrReleasePlayOrPause](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L610) | Play et Pause séparément. Restauration tardive, échec puis reprise d’écriture, quatre concurrentes ignorées. État inchangé, délai de confirmation maintenu, NEXT seulement après confirmation explicite. | RG-V1-054 · SC-03 SC-06 SC-10 SC-12 SC-16 |
| M28 | [metadataCannotPreventConfirmationTimeout](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L657) | Pendant Pause, changement de trio puis destruction de session de métadonnées. Même rappel de délai, aucune confirmation, CONFIRMATION_TIMEOUT au déclenchement manuel. | RG-V1-024 · SC-06 SC-12 |
| M29 | [staleWatchCannotOverwriteNewTrioWhileDiskIsBehind](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L681) | OFF/ON entre lecture et écritures différées. Ancienne liste, changement et destruction tardifs sans publication ni écriture obsolète. Ordre A puis B. | RG-V1-031 · SC-12 SC-14 SC-16 SC-17 |
| M30 | [failedPublicationRetriesWithoutRewritingDurableTrio](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L708) | Échec de publication puis reprise au signal suivant, une seule écriture durable et diagnostic sans la chaîne témoin de l’exception. | CL-V1-007 · SC-14 SC-16 SC-27 |
| M31 | [rejectedDiskWorkLeavesDurableValueAndAllowsRetry](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L727) | Exécuteur refusant lecture et écriture puis disponible. Valeur antérieure intacte, reprise du même cache, une écriture et deux diagnostics sans la chaîne témoin. | CL-V1-007 · SC-14 SC-16 SC-27 |
| M32 | [failedSubscriptionStillAllowsCacheAndCleanReactivation](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L753) | Abonnement refusé, restauration depuis le cache puis OFF/ON et suivi réussi, diagnostic sans le contenu de l’exception. | CL-V1-003 · SC-12 SC-16 SC-17 SC-27 |
| M33 | [corruptFileFallsBackThenUnknownTrioSurvivesRecreation](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L773) | Fichier tronqué et objet nul sans publication du suivi. Trio entièrement inconnu ensuite relu du fichier temporaire par un nouveau suivi. Libellé de secours Android hors preuve. | CA-V1-009 · SC-13 SC-15 SC-17 |
| M34 | [storageFailureAcrossOffOnDoesNotLeakOrReplaceDurableData](../app/tests/src/com/androidmediarouter/app/application/MetadataTrackerTest.java#L797) | Écriture refusée puis OFF/ON. Dernier trio en mémoire, valeur durable précédente intacte, réessai sans republier. Diagnostic sans titre, artiste, durée ou charge témoin. | ENF-V1-003 · SC-14 SC-16 SC-17 SC-27 |

### N1 · MetadataCacheFileTest

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| F1 | [firstWriteAndReplacementRestoreExactlyOneTrioAcrossInstances](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L17) | Fichier absent puis deux écritures → lecture exacte par nouvelles instances, un fichier. | RG-V1-025 · SC-14 SC-41 |
| F2 | [allTextCombinationsRoundTripWithAndWithoutDuration](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L32) | 2 × 2 textes × 2 durées → égalité des huit trios relus et marqueurs exacts, inconnu distinct de null. | CA-V1-006 · SC-13 SC-14 SC-41 |
| F3 | [corruptedOrTruncatedDataIsIgnoredAndCanBeReplaced](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L52) | Troncature puis corruption intégrale → lecture nulle puis remplacement possible. | CL-V1-002 · SC-15 SC-41 |
| F4 | [uncommittedStagingFileIsIgnoredAndWriteFailurePreservesPreviousRecord](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L67) | Staging seul ignoré, écriture trop longue → IOException, précédent toujours lisible. | CL-V1-007 · SC-15 SC-16 SC-41 |
| F5 | [unknownFormatAndTrailingBytesInvalidateTheWholeRecord](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L83) | En-tête modifié ou octet surnuméraire, rejet du fichier entier puis remplacement lisible. | CL-V1-002 · SC-15 SC-41 |
| F6 | [negativeStoredDurationIsRejectedEvenWithMatchingChecksum](../app/tests/src/com/androidmediarouter/app/application/MetadataCacheFileTest.java#L99) | Durée négative encodée avec CRC recalculé. Enregistrement MDT1 refusé malgré une somme cohérente. | CL-V1-002 · SC-15 SC-41 |

### N2 · Robolectric053Test

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| Q1 | [frameworkAndProductResources](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L96) | Démarrage → SDK 35, JVM 21, RelayApplication et ressource Media Routeur exacte. Pas de rendu écran. | RG-V1-001 · SC-19 SC-26 |
| Q2 | [productionStateConversion](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L106) | PLAYING et actions, null puis buffering → phase, masques, position, horodatage et actions réémises, aucune action transitoire. | RG-V1-050 · SC-03 SC-04 SC-09 |
| Q3 | [sessionDiscoveryThroughBothProductionAdapters](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L126) | Autre package, une, deux, zéro puis remplacement → deux listes d’événements et tokens comparés. Notifications synchrones simplifiées. | RG-V1-013 · SC-07 SC-08 SC-12 |
| Q4 | [commandsAndControlledCallbacks](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L158) | Quatre dernières actions successives, injection état, titre, durée et destruction → événements attendus, ancien callback neutralisé. Aucun historique de transport. | CL-V1-004 · SC-03 SC-08 SC-09 SC-12 SC-13 |
| Q5 | [schedulerUsesControlledClockAndCancellation](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L221) | Looper arrêté puis drain, +9 et +1 ms → immédiat puis deux tâches ordonnées, tâche annulée absente. | RG-042 · SC-04 SC-05 SC-42 |
| Q6 | [changingCapabilitiesAndReplacementDetachOldController](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L239) | Paquet tiers puis A, 16 couples état/masque, A+B, liste vidée puis B. Actions exposées après conversion et rejet des anciens rappels de A. La liste vide intermédiaire vient du Shadow. | RG-V1-050 · SC-03 SC-04 SC-07 SC-08 SC-09 |
| Q7 | [cancellationAtBoundaryLeavesNoLateTask](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L291) | Annulation à 29 ms pour une échéance à 30 ms, nouvelle tâche seule à 30 et 60 ms logiques. | RG-042 · SC-04 SC-05 SC-42 |
| Q8 | [publicTrioReplacesFallbackWithoutChangingPlayback](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L323) | Source sans objet, titre Media Routeur avec artiste et durée absents au secours, puis 45 objets dont un vide. Lecture SpotifyMetadataSource et arguments de FallbackSession, durée omise ou positive et état PAUSED inchangé. | CA-V1-006 · SC-12 SC-13 SC-15 |
| Q9 | [metadataLifecycleFailureLogsNoPayloadAndAllowsRelease](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L374) | Exception du rappel de démarrage du suivi, avertissement MediaRouter sans charge témoin, publication de titre encore possible et libération. | RG-V1-020 · SC-16 SC-27 |
| Q10 | [menuRefreshesOnReturnFromSettingsAndDetachesOldView](../tests/n2/src/test/java/com/androidmediarouter/app/infra/Robolectric053Test.java#L439) | MainActivity et RelayService, OFF puis ON, déconnexion, retour, deux autorisations et Intent, paquet absent puis réinstallé. Position, teintes, libellé et motif, boutons et ancienne vue après recréation. Stockage en mémoire. | CA-020 · SC-19 SC-20 SC-21 SC-23 SC-39 |

### N3 · smoke, pilote et orchestrateur

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| P52 | T-052 · test052_smoke.ps1 | AVD démarré, API 35, package et versionCode 6 vérifiés par instrumentation générée, V15_SMOKE_PASS et code -1. Ni routage ni UI. [Audit](AUDIT_V1_5_ENVIRONMENT.md), journal local hors Git. | SC-26 SC-38 |
| P00 | T-055 · run.ps1 | Trois APK, listener repéré dans dumpsys et superposition autorisée, bouton activé puis HOME, aucun processus cible avant chaque passage. Le second réutilise le relais. Pas de preuve des refus de droits. | SC-19 SC-20 SC-22 SC-38 |
| P01 | POC-N3-01 | Identité shell, un token relais et aucune session simulée avant demande. Ne prouve pas l’accès d’un client ordinaire. | SC-21 SC-38 |
| P02 | POC-N3-02 | Après clear puis manual, Pause et Play observés côté cible dans cet ordre. Le pilote commande le relais, pas une Garmin. | SC-03 |
| P03 | POC-N3-03 | NEXT puis PREVIOUS complètent la séquence de quatre, taille exacte à chaque contrôle, préfixes N3-1 et horodatages croissants. Pas de piste réelle. | SC-03 SC-09 SC-11 |
| P04 | POC-N3-04 | Après lancement, titre Orbit variable, artiste N3, 42 000 ms exigés par callback et getter du relais. Aucun champ manquant. | SC-12 SC-13 |
| P05 | POC-N3-05 | Après Pause la cible reste PLAYING avant confirmation. Relais PAUSED puis PLAYING après confirmations explicites. Pas d’assertion du relais juste avant la première confirmation. | SC-03 SC-06 |
| P06 | POC-N3-06 | Deux tokens distincts, NEXT puis journal stable, retrait du second et premier token retrouvé. Une émission antérieure à la première lecture de quiet reste possible. | SC-07 SC-11 |
| P07 | POC-N3-07 | Ancienne session détruite et nouveau token unique. Aucune commande adressée au successeur pour contrôler la sélection ultérieure. | SC-08 |
| P08 | POC-N3-08 | Pause seule à froid → journal [play] de génération 1 et relais PLAYING. Ne couvre pas Play initial. | SC-02 |
| P09 | POC-N3-09 | Deux N3_PASS, code -1 dans les traces. quiet compare toutes les 100 ms sur 1 s. Un seul démarrage, aucune garantie après la fenêtre. | SC-11 |
| P10 | POC-N3-10 | Assert-Target et Assert-Identity rejettent série physique, non virtuel, nom, API, boot et SHA incohérents. Signature vérifiée, DEX unique contrôlé, comparaison des APK locaux et installés, installation sans remplacement. Hôte de confiance, pas de coexistence démontrée. | SC-27 SC-28 SC-38 |
| PNG | Inspection · [original](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png) | SHA-256 local 1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE égal au [build](BUILD_V1.md). Aucun jugement de lisibilité. | SC-26 |

### Inspections

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| UI | Inspection · [MainActivity](../app/src/com/androidmediarouter/app/exposition/MainActivity.java) | Cible Spotify en texte fixe, switch d’intention et boutons de configuration, pas de commande d’effacement. Ni couleurs réelles ni intents exécutés par cette lecture. | SC-19 SC-23 |
| FIL | Inspection · [SpotifyAdapter](../app/src/com/androidmediarouter/app/infra/SpotifyAdapter.java) | Filtrage com.spotify.music corroboré par Q3, pas de sélection Garmin observée ici. | SC-07 |
| APK | Inspection · [manifeste](../app/AndroidManifest.xml) | Package com.androidmediarouter.app, code 6, seule permission demandée SYSTEM_ALERT_WINDOW, listener protégé, allowBackup=false. Aucune preuve dynamique de confidentialité par cette seule inspection. | SC-27 |
| PNG | Inspection · [original](../asset/Chibi%20poulpe%20musicienne%20aux%20cheveux%20turquoise.png) | SHA-256 local 1AE99E233829031A4336C231AB2E6D4893D31CB86256370B359D5A3EEF59E7EE égal au [build](BUILD_V1.md). Aucun jugement de lisibilité. | SC-26 |
| REPLI | Inspection · [FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java) | activate construit le titre avec le label seul. publishMetadata remplace titre et artiste et inclut la durée seulement si présente. Confirmer le résultat public sur cache illisible. | SC-15 |

### N4 · bilan V0 et revues associées

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| H1 | [R-001](recette000_bilan.md#L26) | Environnement et APK identifiés ; empreinte binaire restant à contrôler. | SC-38 |
| H2 | [R-002](recette000_bilan.md#L27) | Référence native avant installation : Spotify 7/7 (lecture, pause, reprise, suivant/précédent, volume), Canal+ 5/5 (reconnaissance, pause, reprise, volume). | SC-29 SC-30 |
| H3 | [R-003](recette000_bilan.md#L28) | Installation et configuration guidée ; ON après finalisation ; session de secours unique PAUSED/Play ; aucun lancement spontané. Interface minimaliste acceptée par l'utilisateur. | SC-19 SC-22 |
| H4 | [R-004](recette000_bilan.md#L29) | Quatre états validés au fil des essais R-003/011/013 : vert ON, gris OFF, rouge ON, orange ON, avec libellés. | SC-19 SC-39 |
| H5 | [R-005](recette000_bilan.md#L30) | Garmin → relais → lancement Spotify → Play unique ; session Spotify initialement absente ; audio confirmé. `recette005a_*.txt`. | SC-01 SC-29 |
| H6 | [R-006](recette000_bilan.md#L31) | Deux cycles Pause/Play relayés ; volume confirmé ; suivi des commandes natives Spotify ; après force-stop Spotify, retour PAUSED/Play du relais sans rejeu. `recette006a_*.txt`, `recette006b_*.txt`. | SC-03 SC-08 SC-29 SC-30 |
| H7 | [R-007](recette000_bilan.md#L32) | Garmin conserve le relais au-dessus de Canal+ ; limitation observée et acceptée sans nouvelle version par l'utilisateur. Pas de capture établissant la stratégie de sélection. Le scénario de pilotage direct de Canal+ avec relais ON reste non démontré. | SC-30 |
| H8 | [R-008](recette000_bilan.md#L33) | Casque : différé à la demande utilisateur ; non-régression non validée. | SC-32 |
| H9 | [R-009](recette000_bilan.md#L34) | Bluetooth Garmin seule : déconnexion, reconnexion automatique avec/sans Spotify, Play/Pause/volume, aucun démarrage spontané ; OK. `recette009_logcat.txt`. | SC-22 SC-32 SC-33 |
| H10 | [R-010](recette000_bilan.md#L35) | Téléphone verrouillé, démarrage Spotify à froid puis Pause/Play et volume ; OK. `recette010_logcat.txt`. | SC-01 SC-29 SC-31 SC-37 |
| H11 | [R-011](recette000_bilan.md#L36) | OFF supprime la session, Spotify continue, retour natif ; ON recrée une session unique, aucun lancement spontané ; OK. `recette011_*.txt`. Dernier Play confirmé par l'utilisateur, pas capturé. | SC-18 SC-21 SC-22 SC-30 |
| H12 | [R-012](recette000_bilan.md#L37) | Redémarrage ON/OFF : intention conservée, restauration ON avant ouverture manuelle après déverrouillage, aucune session en OFF, reprise sur demande ; OK. `recette012a_*.txt`, `recette012b_*.txt`. Logcat partiel (buffer système), dumps et observations suffisants pour ces scénarios. | SC-17 SC-18 SC-22 SC-25 SC-31 |
| H13a | [R-013-A/B](recette000_bilan.md#L38) | Révocation puis restauration des deux autorisations ; ON rouge puis vert, suppression/recréation session sans doublon ; OK. `recette013a_*.txt`, `recette013b_*.txt`. | SC-20 SC-21 SC-39 |
| H13b | [R-013-C/D](recette000_bilan.md#L39) | Suspension Spotify : popup Android, timeout de session après 30,021 s puis orange avec motif ; après unsuspend, nouveau Play, lecture confirmée, retour vert, aucune relance automatique ; OK. `recette013c_logcat.txt`, `recette013d_logcat.txt`. | SC-05 SC-23 |
| H14 | [R-014](recette000_bilan.md#L40) | Tentative #7 : cinq Play reçus, quatre ignorés explicitement, un timeout à 30,007 s, aucun rejeu ; #8 réussit après nouvelle commande. Capture commence en fin d'une tentative #6, #7 intégrale. `recette014_logcat.txt`. | SC-05 SC-10 SC-11 |
| H15 | [R-015](recette000_bilan.md#L41) | Wi-Fi et données mobiles coupés, playlist Spotify téléchargée au préalable (usage réel utilisateur) ; sept tentatives #10–16 réussies dont redémarrage après force-stop, volume OK. `recette015_logcat.txt`. | SC-34 |
| H16 | [R-016](recette000_bilan.md#L42) | Observations ressources indicatives ; voir §4. `recette016a_*.txt`, `recette016b_*.txt`. | SC-37 |
| H17 | [R-017](recette000_bilan.md#L43) | Revue statique des sources favorable ; compilation indépendante du Java métier réussie ; voir §3. | SC-23 SC-27 SC-28 SC-40 |
| H18 | [R-018](recette000_bilan.md#L44) | Présent bilan, avec réserves. | SC-38 |

### Autres expériences et sources historiques

| Clé | Source ou méthode | Précondition, contrôle et borne de preuve | Renvois |
|---|---|---|---|
| V07 | V0 · T-006/007/009 | [Sonde et source de secours](FEASIBILITY_02.md), activation et sélection dans les conditions observées. Pas une garantie de sélection. | SC-29 |
| V08 | V0 · T-008/013/018 | [Coexistence](FEASIBILITY_02.md) et bilan CA-005/011. Ne prouve pas le parcours direct avec toutes les sources ni le casque. | SC-30 |
| V11 | V0 · T-010/011 et T-012 | [Blocage en fond puis premier plan](FEASIBILITY_03.md), [T-011ter après adaptation et chemins associés](FEASIBILITY_04.md). Prototypes successifs. | SC-01 |
| V15 | V0 · T-015 | [Inconclusif](FEASIBILITY_04_T015_DECISION.md), événements bruts sans onPause. Report explicite, conserver le cas. | SC-02 |
| V16 | V0 · T-016 | [Balayage volontaire](FEASIBILITY_04_T016_T017.md), session libérée, réouverture sans Play. Limite acceptée. | SC-22 SC-24 |
| V17 | V0 · T-017 | [Doze forcé](FEASIBILITY_04_T016_T017.md), pas de durée naturelle démontrée. | SC-31 |
| V20 | V0 · T-019bis et 020/bis | [Protocole V0.5](FEASIBILITY_05.md). Exécution rapportée, détails insuffisants (statut S), distinguer R-012. | SC-25 |
| V21 | V0 · T-021 | Crash isolé favorable selon FAI-009 et historique de sortie [T-023bis](FEASIBILITY_05_T023_DECISION.md), hors produit actuel. | SC-24 |
| V22 | V0 · T-022 | Interruption système non concluante selon V0 §12.1. Pas d’assimilation au crash. | SC-24 |
| V23 | V0 · T-023/bis | [Écart historique accepté](FEASIBILITY_05_T023_DECISION.md), restauration après force-stop volontaire, pas de lecture spontanée observée. Le contrat révisé admet la restauration native. | SC-24 |
| V24 | V0 · T-024 | [Ressources](FEASIBILITY_05_T024.md), données partielles sans comparaison énergie exploitable. | SC-37 |
| V25 | V1 · T-025 à 035 et 038 | FAI-V1-005 rapporte la faisabilité des sauts. Ni détail par geste ni comptage individuel déduit de cette synthèse. | SC-35 |
| V39 | V1 · T-039 | V1-02bis, retour utilisateur sur trio et progression Garmin. Durée brute non lisible dans le dump, synchronisation acceptée. | SC-12 SC-36 |
| V40 | V1 · T-040 à 046 | FAI-V1-004, cache après perte, OFF/ON, processus, même installation et reboot. T-041 position perdue acceptée. Pas de correspondance individuelle inventée. | SC-14 SC-17 SC-25 SC-36 |
| V46 | V1 · T-046 | FAI-V1-003, suivi indépendant signalé, sans preuve de toutes les transitions. | SC-12 SC-36 |
| V47 | V1 · T-047 | PSS relevé, fenêtres CPU non indépendantes, énergie absente. | SC-37 |
| V48 | V1 · T-048 | V1-03, six commandes rapportées et démarrage à froid, pas de concurrence rejouée ni comparaison contrôlée de durée. | SC-03 SC-29 SC-35 SC-37 |
| V49 | V1 · T-049 | V1-03 vers V1-04, cache identique, ON restauré, listener reconnecté, superposition non attestée directement. | SC-17 SC-26 |
| V50 | V1 · T-050/bis/ter, 054 et 055 | Nom accepté, problèmes de taille et bordure selon itération. Essai DISPLAY_ICON négatif retiré, T-056 sans objet. Aucun impact normatif ajouté. | SC-26 |
| V51 | V1 · T-051 | V1-04ter, Play froid, Pause, Suivant depuis Pause, Pause, Play, Précédent via relais. États et trio cohérents, concurrence non retestée. | SC-01 SC-03 SC-29 SC-35 |
| V59 | V1 · T-059 | Retour visuel V1.0, meilleur rendu et rognage excessif. Sans dump ni empreinte transmise, acceptation provisoire. | SC-26 |
| Vbuild | V1.0 et T-054 | [Build](BUILD_V1.md), [signature](../test-results/test054_apk_result.txt) et [intégration](REPORT_V1_5_TEST_PROJECT_INTEGRATION.md). Contenu applicatif comparé, pas de preuve du rendu physique. | SC-26 SC-27 SC-28 |
| Vusage | V1.0 · usage | [Audit initial](AUDIT_V1_5_TESTS.md), retour d’usage sans anomalie, aucune recette formelle ni durée attestée. | SC-31 |
| V01 | V0 · T-001 à 005 | [Analyse initiale](FEASIBILITY_01.md), commandes natives Spotify puis ouverture Canal+ sans session. Aucune hypothèse de sélection universelle. | SC-29 SC-30 |
| V18 | V0 · T-018 | [Reconnexion](FEASIBILITY_05.md), démarrage et Pause native observés, casque reconnecté selon retour utilisateur, commandes du casque non validées. | SC-32 |
| V19 | V0 · T-019 | [Observation de service](FEASIBILITY_05.md), lien système et PID à un instant donné, aucune garantie de survie. | SC-24 |

## 5. Lecture critique des acquis et des lacunes

### Portée des arbitrages de l’étape 03

Ces points de faisabilité qualifient les moyens d’observation. Ils ne créent pas dix exigences produit supplémentaires.

| Point | Acquis | Réemploi proposé et limite |
|---|---|---|
| F01 | P01 à P03, pilotage sous identité shell | SC-03, SC-38. La provenance Garmin exige SC-29. |
| F02 | P04, P06, P07, substitution de session | SC-07 à 09, SC-12 et 13. Le simulateur A reste réservé à l’AVD isolé, B en réserve. |
| F03 | P08, lancement après Pause sans session | SC-02. Le trajet Play initial de SC-01 reste distinct. |
| F04 | P00, préparation sur un profil | SC-19 à 21 et SC-38. L’automatisation dépend du bouton de configuration et du lanceur. |
| F05 | Q1 à Q5, Robolectric C retenu | SC-04, 07, 09, 13, 26, 42. Ne pas utiliser la dernière action comme compteur. |
| F06 | P02, P03, P05, P09, journal et confirmation dissociés | SC-06, 10, 11. Allonger ou adapter les observations selon la propriété avant de conclure. |
| F07 | P10, six contrôles négatifs | SC-38. Les refus simulés ne prouvent pas la coexistence avec un appareil physique. |
| F08 | D, Spotify réel sur AVD non évalué et facultatif | Aucune dépendance du socle envers D. Maintenir SC-29 à 36 selon les propriétés physiques. |
| F09 | Portabilité partielle, un seul profil exécuté | SC-38. Consigner les différences sans rendre une deuxième image obligatoire. |
| F10 | Émulation exacte du constructeur non démontrée et optionnelle | SC-24, 25, 29 à 37. Le contrôle N4 de la référence reste bloquant. |

### Limites des assertions

**Déjà documenté** — le [bilan initial](AUDIT_V1_5_TESTS.md) isole le manque de preuve sur le cycle réel, le rendu et la persistance. La [synthèse validée](FEASIBILITY_V1_5_MEDIA_SIMULATION.md) ajoute la livraison via Binder mais laisse ouverts le Play initial direct, les expirations réelles, les variations d’actions, les doublons tardifs, l’indépendance d’ordre, la stabilité prolongée, la coexistence téléphone/AVD et le changement de profil. Les essais N4 ne permettent pas de lever globalement ces limites.

**Constats avant le lot 1** (voir les compléments T-060 au §2) — lacunes de preuve, sans défaut produit établi.

1. P06 appelle `quiet()` **après** Suivant. Une réception déjà inscrite dans le premier instantané pourrait satisfaire les comparaisons suivantes. Les deux tokens sont bien distincts. L’absence totale d’envoi reste à prouver en comparant avec un instantané antérieur au stimulus, sur toutes les générations. Même risque entre `check()` et `quiet()` pour un doublon rapide. P09 ne couvre pas un doublon tardif.
2. P05 vérifie l’état de la cible pendant l’attente et celui du relais après confirmation. Il manque le contrôle continu du relais avant confirmation. P07 prouve destruction et changement de token côté cible, sans démontrer seul le retour du relais au secours ni le rejet des anciens callbacks.
3. R6 provoque les deux fins par appel du timer et contrôle des erreurs non nulles. Il ne prouve ni le temps écoulé ni la cause exacte. R17 parcourt les seize paires pendant la disponibilité, R18 cible les sauts pendant confirmation et R21 une réentrance pendant NEXT. Ne pas créditer toutes les phases par transitivité. Le Play de R6 sans session expire, il ne montre pas un lancement froid réussi.
4. F2 contrôle huit relectures du codec et M2 les textes publiés. Le parcours des huit combinaisons jusqu’à la publication Android et au remplacement sans mélange reste à contrôler. [SpotifyMetadataSource.read](../app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java) distingue objet nul et instantané sans champs. [TrackMetadata](../app/src/com/androidmediarouter/app/model/TrackMetadata.java) traite les marqueurs et la durée. M10 et M25 utilisent des ports séparés, sans preuve complète du raccordement de production.
5. Le script attend le marqueur N3_PASS. Les codes -1 sont visibles dans les traces. Vérifier distinctement marqueur, code d’instrumentation et résultat du processus dans la future qualification. Les six refus sont synthétiques. Aucune autorisation de connecter un téléphone n’est déduite du POC.

## 6. Matrice des dispositions identifiées

La colonne de droite donne un premier appui ou une réserve. Les liens SC ouvrent les fiches du §3. Après la clé de preuve, les niveaux suivent l’ordre des fiches, sauf réserve rédigée. Ainsi 1+23 signifie N1 au minimum, complété par N2 et N3. Le symbole I dans une combinaison de niveaux désigne une inspection. Le dernier niveau matériel applicable reste nécessaire pour la propriété physique. Un appui peut documenter une limite. Le constat historique reste attaché à la ligne. Pour lire les deux états actuels par identifiant, appliquer les groupes du [bilan](#deux-axes-indépendants). Les CA V0 reprennent aussi la conclusion datée de R-018. Les textes de la première version restent lisibles pour audit. Les corrections suivantes s’appliquent à toutes les lignes V conformément à [V1 §8](SPECIFICATIONS_V1.md#L204).

- Étendre Play/Pause aux deux sauts Garmin. Les formulations historiques de perte de commandes secondaires ne s’appliquent plus à Suivant/Précédent. Conserver volume natif, exclusion du toggle, cible Spotify fixe, non-interception et comparaison OFF/ON. La priorité de protection de Play/Pause ne crée aucune préemption.
- Préserver l’exception Pause uniquement après consultation réussie et absence confirmée. L’accès impossible, plusieurs sessions et un état transitoire sont distincts. Aucune priorité entre commandes, même pendant la confirmation. RG-V1-051 est supprimée.
- DEC-040 et EVO-002 sont repris par le trio V1. Le suivi indépendant ne modifie pas l’association de lecture. L’exception à ENF-008 se limite au trio local, à sa publication standard et au cache minimal. Les diagnostics ne doivent en exposer aucun champ. Le menu garde ses fonctions, seuls nom et icône évoluent.
- CA-003 reste B malgré le report matériel V0. T-015 concerne seulement la branche Pause. La dispense Canal+ était limitée à V1. Appliquer ARB-MAT-009 dans SC-30 et ARB-MAT-008 dans SC-32 et SC-33. Les observations OBS ne deviennent ni obligations ni réussites.


### OBJ · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [OBJ-001](SPECIFICATIONS.md#L21) | Quand aucune autre source n'est détectée par Garmin, fournir une source de secours qui prend systématiquement le relais si l'application est ON et opérationnelle ; traiter Play/Pause reçus par cette source. | A | — | P | [SC-29](#sc-29) [SC-03](#sc-03) | H5 · 4 / 1+234 |
| [OBJ-002](SPECIFICATIONS.md#L22) | Démarrer Spotify si nécessaire à la reprise de lecture sur commande reçue. | A | — | P | [SC-01](#sc-01) | H5 · 3+14 |
| [OBJ-003](SPECIFICATIONS.md#L23) | Préserver le fonctionnement natif Play/Pause/volume et les connexions des autres équipements ; accepter la perte de commandes secondaires sur le relais. | V | — | P | [SC-30](#sc-30) [SC-32](#sc-32) [SC-33](#sc-33) [SC-35](#sc-35) | H9 · 4 / 4 / 4 / 4 |
| [OBJ-004](SPECIFICATIONS.md#L24) | Permettre ultérieurement de configurer la cible. | H | — | X | — | Aucun test autonome. |
| [OBJ-005](SPECIFICATIONS.md#L25) | Respecter la sélection native de Garmin ; refléter l'état de lecture réel de Spotify lorsque le relais lui est associé. Les changements de source ultérieurs ne sont pas pilotés par le relais. | A | — | P | [SC-30](#sc-30) [SC-03](#sc-03) | V08 · 4 / 1+234 |

### DEC · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [DEC-001](SPECIFICATIONS.md#L45) | Spotify unique cible V0. | A | — | E | [SC-19](#sc-19) [SC-07](#sc-07) | FIL · Inspection UI et filtre. |
| [DEC-002](SPECIFICATIONS.md#L46) | Révisée : ne pas détourner les commandes adressées directement à un autre lecteur. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [DEC-003](SPECIFICATIONS.md#L47) | Démarrage de Spotify si nécessaire sur commande admissible reçue. | A | — | P | [SC-01](#sc-01) [SC-02](#sc-02) | H5 · 3+14 / 1+34 |
| [DEC-004](SPECIFICATIONS.md#L48) | Fonctionnement premier plan/arrière-plan, y compris téléphone verrouillé. | A | — | P | [SC-31](#sc-31) | H10 · 4 |
| [DEC-005](SPECIFICATIONS.md#L49) | Cible configurable hors V0. | H | — | X | — | Aucun test autonome. |
| [DEC-006](SPECIFICATIONS.md#L50) | Révisée : Play et Pause explicites utilisés par Garmin ; toggle distinct hors V0. | V | — | P | [SC-03](#sc-03) [SC-35](#sc-35) | H6 · 1+234 / 4 |
| [DEC-007](SPECIFICATIONS.md#L51) | Révisée : Play sans session et Pause sans session confirmée suivent le parcours de démarrage et Play. | V | — | P | [SC-02](#sc-02) [SC-04](#sc-04) [SC-07](#sc-07) | R1 · 1+34 / 1+23 / 1+23 |
| [DEC-008](SPECIFICATIONS.md#L52) | Autonomie native raisonnable ; risques de persistance résiduels acceptés. | L | — | P | [SC-31](#sc-31) [SC-24](#sc-24) | H12 · 4 / 3+4 |
| [DEC-009](SPECIFICATIONS.md#L53) | Interface minimale : interrupteur, cible fixe, état et erreur constatée ; aucun Scan en V0. | V | — | P | [SC-19](#sc-19) | H4 · 2+34 |
| [DEC-010](SPECIFICATIONS.md#L54) | OxygenOS 15 environnement de référence. | A | — | P | [SC-29](#sc-29) | H10 · 4 |
| [DEC-011](SPECIFICATIONS.md#L55) | Autorisations manuelles acceptées, notamment accès notifications et affichage par-dessus les autres applications. | A | — | P | [SC-20](#sc-20) | H13a · 2+34 |
| [DEC-012](SPECIFICATIONS.md#L56) | Configuration manuelle des paramètres Android acceptée. | A | — | P | [SC-19](#sc-19) | H3 · 2+34 |
| [DEC-013](SPECIFICATIONS.md#L57) | Verrouillage manuel du relais dans les applications récentes à intégrer à la configuration. Balayage volontaire négligeable, non bloquant. | L | — | P | [SC-19](#sc-19) [SC-31](#sc-31) | H3 · 2+34 / 4 |
| [DEC-014](SPECIFICATIONS.md#L58) | Risque de panne silencieuse accepté pour V0 ; alertes reportées. | L | — | P | [SC-24](#sc-24) | V22 · 3+4 |
| [DEC-015](SPECIFICATIONS.md#L59) | Conserver le sens de Play/Pause sauf exception explicite Pause sans session confirmée. | V | — | P | [SC-02](#sc-02) [SC-03](#sc-03) [SC-04](#sc-04) | R3 · 1+34 / 1+234 / 1+23 |
| [DEC-016](SPECIFICATIONS.md#L60) | Réglages manuels batterie acceptables si un besoin réel est établi ; aucune exemption nouvelle exigée. | A | — | P | [SC-31](#sc-31) | V17 · 4 |
| [DEC-017](SPECIFICATIONS.md#L61) | Notification cliquable de relance reportée en évolution éventuelle. | H | — | X | — | Aucun test autonome. |
| [DEC-018](SPECIFICATIONS.md#L62) | Garmin prioritaire et seul périmètre de relais obligatoire ; non-régression des autres matériels pour Play/Pause/volume et connexion automatique. | A | — | P | [SC-29](#sc-29) [SC-32](#sc-32) [SC-33](#sc-33) | H9 · 4 / 4 / 4 |
| [DEC-019](SPECIFICATIONS.md#L63) | Révisée : OFF est la désactivation normale ; restauration native constatée après force-stop acceptée comme limite non bloquante. Aucun traitement spécifique exigé. | L | — | P | [SC-18](#sc-18) [SC-24](#sc-24) | V23 · 1+23 / 3+4 |
| [DEC-020](SPECIFICATIONS.md#L64) | Commandes Garmin seules dans le périmètre fonctionnel ; aucune compatibilité supplémentaire à développer. Le filtrage technique par provenance n'est pas prescrit ; non-régression obligatoire. Perte de commandes secondaires acceptée. | V | — | P | [SC-29](#sc-29) [SC-30](#sc-30) [SC-32](#sc-32) | H2 · 4 / 4 / 4 |
| [DEC-021](SPECIFICATIONS.md#L65) | Interrupteur seul paramètre utilisateur V0. | V | — | E | [SC-19](#sc-19) | UI · Inspection UI et filtre. |
| [DEC-022](SPECIFICATIONS.md#L66) | Intervention manuelle possible pour chaque paramètre système nécessaire. | A | — | P | [SC-19](#sc-19) [SC-20](#sc-20) | H3 · 2+34 / 2+34 |
| [DEC-023](SPECIFICATIONS.md#L67) | Position = intention utilisateur ; couleur et message = état opérationnel constaté. | A | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | H4 · 2+34 / 2+3 |
| [DEC-024](SPECIFICATIONS.md#L68) | Compatibilité OxygenOS 15 impérative. | A | — | P | [SC-29](#sc-29) [SC-31](#sc-31) | H10 · 4 / 4 |
| [DEC-025](SPECIFICATIONS.md#L69) | Diagnostic au minimum en développement ; production facultative selon impact. | A | — | P | [SC-27](#sc-27) | H17 · I+23 |
| [DEC-026](SPECIFICATIONS.md#L70) | Scan retiré, conservé comme idée d'évolution de faible priorité. | R | — | X | — | Aucun test autonome. |
| [DEC-027](SPECIFICATIONS.md#L71) | Aucun seuil chiffré de performance ou ressources. | A | — | E | — | §10 · Inspection §10 V0 et stratégie, aucun seuil. |
| [DEC-028](SPECIFICATIONS.md#L72) | Sans objet pour V0 : abandon du Scan pour utilité insuffisante, pas pour impossibilité démontrée. | R | — | X | — | Aucun test autonome. |
| [DEC-029](SPECIFICATIONS.md#L78) | Session de secours plutôt qu'interception globale ; prise de relais attendue en absence de source détectée par Garmin. | A | — | P | [SC-29](#sc-29) | H5 · 4 |
| [DEC-030](SPECIFICATIONS.md#L79) | Ne pas interférer avec le pilotage direct d'un lecteur réel ; changement de source par Garmin accepté. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [DEC-031](SPECIFICATIONS.md#L80) | Pilotage Spotify direct ou via relais accepté. | A | — | P | [SC-29](#sc-29) [SC-30](#sc-30) | H6 · 4 / 4 |
| [DEC-032](SPECIFICATIONS.md#L81) | Play et Pause Garmin constituent le périmètre obligatoire. | V | — | P | [SC-03](#sc-03) [SC-29](#sc-29) [SC-35](#sc-35) | H6 · 1+234 / 4 / 4 |
| [DEC-033](SPECIFICATIONS.md#L82) | Exception Pause vers Play uniquement si absence de session Spotify confirmée par consultation réussie. | V | — | P | [SC-02](#sc-02) [SC-04](#sc-04) [SC-07](#sc-07) | R1 · 1+34 / 1+23 / 1+23 |
| [DEC-034](SPECIFICATIONS.md#L83) | Spotify source de vérité de l'état de lecture. | V | — | P | [SC-03](#sc-03) | P05 · 1+234 |
| [DEC-035](SPECIFICATIONS.md#L84) | Validation de l'exception Pause sans session différée, non bloquante. | A | — | D | [SC-02](#sc-02) | V15 · T-015 sans callback Pause, branche reprise dans CA-V1-016. |
| [DEC-036](SPECIFICATIONS.md#L85) | Aucun correctif du balayage volontaire des récents exigé. | L | — | P | [SC-24](#sc-24) | V16 · 3+4 |
| [DEC-037](SPECIFICATIONS.md#L86) | Privilégier la récupération native et accepter les risques résiduels ; réévaluation après usage en production. | L | — | P | [SC-24](#sc-24) [SC-31](#sc-31) | V21 · 3+4 / 4 |
| [DEC-038](SPECIFICATIONS.md#L87) | Écart force-stop T-023 accepté non bloquant. | L | — | NC | [SC-24](#sc-24) | V23 · NC du prototype acceptée, pas de défaut établi de la candidate. |
| [DEC-039](SPECIFICATIONS.md#L88) | Préserver les traitements natifs Garmin (transport/affichage), pas de duplication ni de protocole spécifique. | V | — | P | [SC-30](#sc-30) [SC-36](#sc-36) | V39 · 4 / 4 |
| [DEC-040](SPECIFICATIONS.md#L89) | Titre/artiste et dernier couple connu reportés ; ne pas fermer la possibilité de les intégrer, sans développer d'infrastructure anticipée. | V | — | P | [SC-12](#sc-12) [SC-13](#sc-13) [SC-14](#sc-14) | P04 · 1+23 / 1+23 / 1+3 |
| [DEC-041](SPECIFICATIONS.md#L90) | Toute commande concurrente pendant une tentative en cours est ignorée. | V | — | P | [SC-10](#sc-10) | R17 · 1+34 |
| [DEC-042](SPECIFICATIONS.md#L91) | Notifications d'erreur et de relance reportées ; état et motif dans l'interface conservés. | A | — | P | [SC-39](#sc-39) | H4 · 2+3 |
| [DEC-043](SPECIFICATIONS.md#L92) | Fin des prototypes ; vérifications restantes en recette/usage naturel, sans nouvelle campagne de POC. | A | — | E | — | §13 · Inspection de la décision de clôture des prototypes V0, sans test autonome. |

### EF · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [EF-001](SPECIFICATIONS.md#L98) | Restaurer automatiquement le relais après redémarrage, au plus tôt lorsque les prérequis sont disponibles après le premier déverrouillage, si l'intention est ON. Pas d'exigence Direct Boot ; risque de récupération native accepté. | A | — | P | [SC-25](#sc-25) | H12 · 3+4 |
| [EF-002](SPECIFICATIONS.md#L99) | Fonctionner en arrière-plan. | A | — | P | [SC-31](#sc-31) | H10 · 4 |
| [EF-003](SPECIFICATIONS.md#L100) | Fonctionner téléphone verrouillé. | A | — | P | [SC-31](#sc-31) | H10 · 4 |
| [EF-004](SPECIFICATIONS.md#L101) | Ne nécessiter aucune ouverture manuelle récurrente en usage normal après configuration et verrouillage dans les récents ; limites exceptionnelles acceptées. | A | — | P | [SC-31](#sc-31) | H12 · 4 |
| [EF-005](SPECIFICATIONS.md#L102) | Préserver connexion, déconnexion, reconnexion et connexion automatique natives des équipements, seuls ou ensemble. | A | — | P | [SC-32](#sc-32) [SC-33](#sc-33) | H9 · 4 / 4 |
| [EF-006](SPECIFICATIONS.md#L103) | Après interruption involontaire, privilégier la récupération automatique native ; si non récupéré, relance manuelle possible. Pas de garantie d'alerte ni de permanence absolue en V0. | A | — | P | [SC-24](#sc-24) | V21 · 3+4 |
| [EF-007](SPECIFICATIONS.md#L104) | Permettre activation et désactivation manuelles, persistantes. | A | — | P | [SC-18](#sc-18) [SC-25](#sc-25) | R10 · 1+23 / 3+4 |
| [EF-008](SPECIFICATIONS.md#L105) | Afficher intention ON/OFF et état opérationnel constaté, avec motif visible en état dégradé. | V | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | H4 · 2+34 / 2+3 |
| [EF-009](SPECIFICATIONS.md#L106) | Afficher Spotify comme cible non modifiable. | V | — | P | [SC-19](#sc-19) | UI · 2+34 |
| [EF-010](SPECIFICATIONS.md#L107) | Traiter les commandes explicites Play/Pause Garmin reçues par le relais selon §7 ; exception Pause sans session confirmée. | V | — | P | [SC-01](#sc-01) [SC-02](#sc-02) [SC-03](#sc-03) [SC-35](#sc-35) | P03 · 3+14 / 1+34 / 1+234 / 4 |
| [EF-011](SPECIFICATIONS.md#L108) | Ne pas modifier les traitements internes de Spotify. | A | — | P | [SC-40](#sc-40) [SC-30](#sc-30) | H17 · 4 / 4 |
| [EF-012](SPECIFICATIONS.md#L109) | Limiter le périmètre de prise en charge obligatoire aux événements Play/Pause Garmin ; ne pas imposer de prise en charge d'autres sources. | V | — | P | [SC-29](#sc-29) [SC-35](#sc-35) | H6 · 4 / 4 |
| [EF-013](SPECIFICATIONS.md#L110) | Préserver le pilotage natif des lecteurs réels et accepter l'indisponibilité des commandes secondaires lorsque le relais est sélectionné. Préserver le volume natif. | V | — | P | [SC-30](#sc-30) | H2 · 4 |
| [EF-014](SPECIFICATIONS.md#L111) | Assurer le relais Garmin Fenix E et la non-régression Play/Pause/volume/connexion automatique des autres équipements de référence. | A | — | P | [SC-29](#sc-29) [SC-32](#sc-32) [SC-33](#sc-33) | H9 · 4 / 4 / 4 |
| [EF-015](SPECIFICATIONS.md#L112) | Retirée de V0 : Scan, évolution éventuelle. | R | — | X | — | Aucun test autonome. |
| [EF-016](SPECIFICATIONS.md#L113) | Fournir une session de secours sélectionnée par Garmin en absence d'autre source détectée dans le scénario de référence ; ne pas forcer une sélection si une autre source est détectée. | A | — | P | [SC-29](#sc-29) | H5 · 4 |
| [EF-017](SPECIFICATIONS.md#L114) | Lorsque le relais est associé à Spotify, présenter son état réel de lecture à Garmin ; revenir à un état de secours prêt à recevoir Play en l'absence de session associée. | V | — | P | [SC-03](#sc-03) [SC-08](#sc-08) [SC-12](#sc-12) | R5 · 1+234 / 1+23 / 1+23 |
| [EF-018](SPECIFICATIONS.md#L115) | Ignorer les commandes concurrentes durant une tentative en cours, sans mise en attente ni rejeu. | V | — | P | [SC-10](#sc-10) | R17 · 1+34 |

### UC · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [UC-001](SPECIFICATIONS.md#L123) | Première configuration → Expliquer les autorisations et le verrouillage des récents ; vérifier les prérequis observables ; ON par défaut après succès. Aucun déclenchement de lecture. | A | — | P | [SC-19](#sc-19) [SC-22](#sc-22) | H3 · 2+34 / 3+14 |
| [UC-002](SPECIFICATIONS.md#L124) | ON ; commande Play/Pause reçue ; session Spotify exploitable → Transmettre une fois à Spotify, conserver le sens explicite et suivre l'état réel. | A | — | P | [SC-03](#sc-03) | P02 · 1+234 |
| [UC-003](SPECIFICATIONS.md#L125) | ON ; commande Play/Pause reçue ; absence de session Spotify confirmée → Ouvrir Spotify si nécessaire, attendre disponibilité, envoyer Play une fois ; en cas d'échec, état dégradé, ni autre cible ni rejeu. | A | — | P | [SC-01](#sc-01) [SC-02](#sc-02) [SC-05](#sc-05) | R1 · 3+14 / 1+34 / 1+23 |
| [UC-004](SPECIFICATIONS.md#L126) | Commande secondaire → Aucun traitement obligatoire par le relais ; perte acceptable lorsqu'il est sélectionné. Ne pas intervenir sur le chemin natif ; volume préservé. | V | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [UC-005](SPECIFICATIONS.md#L127) | Activation depuis OFF → Vérifier les conditions, rétablir la source de secours si possible ; aucun redémarrage téléphone ni lancement Spotify spontané. | A | — | P | [SC-18](#sc-18) [SC-21](#sc-21) | H11 · 1+23 / 3+12 |
| [UC-006](SPECIFICATIONS.md#L128) | Désactivation depuis ON → OFF persistant, disparition du relais, annulation des tentatives non terminées sans rejeu ; retour natif. | A | — | P | [SC-18](#sc-18) [SC-21](#sc-21) | H11 · 1+23 / 3+12 |
| [UC-007](SPECIFICATIONS.md#L129) | Redémarrage téléphone → Restaurer l'intention ; disponibilité automatique si ON et Android permet la récupération après premier déverrouillage ; OFF reste OFF. Aucun lancement Spotify spontané. | A | — | P | [SC-25](#sc-25) | H12 · 3+4 |
| [UC-008](SPECIFICATIONS.md#L130) | Crash ou interruption involontaire → Récupération native si possible, état opérationnel actualisé lorsqu'observable ; relance manuelle sinon. | A | — | P | [SC-24](#sc-24) | V21 · 3+4 |
| [UC-009](SPECIFICATIONS.md#L131) | Interruption non résolue → Réouverture manuelle : constater état et prérequis, restaurer si possible. Notification de relance hors V0. | A | — | P | [SC-24](#sc-24) [SC-39](#sc-39) | H13a · 3+4 / 2+3 |
| [UC-010](SPECIFICATIONS.md#L132) | Consultation de l'interface → Interrupteur, cible, état et motif dégradé ; aucune commande de lecture déclenchée par l'ouverture. | A | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | H4 · 2+34 / 2+3 |
| [UC-011](SPECIFICATIONS.md#L133) | Connexion/déconnexion/reconnexion d'un équipement, coexistence → Comportement Bluetooth natif préservé ; activation inchangée. | A | — | P | [SC-32](#sc-32) [SC-33](#sc-33) | H9 · 4 / 4 |
| [UC-012](SPECIFICATIONS.md#L134) | Arrêt forcé volontaire → Aucun mécanisme spécifique de relance/alerte ; éventuelle restauration Android acceptée. OFF est le moyen normal de désactiver. | A | — | P | [SC-24](#sc-24) | V23 · 3+4 |
| [UC-013](SPECIFICATIONS.md#L135) | Scan → Retiré de V0. | R | — | X | — | Aucun test autonome. |
| [UC-014](SPECIFICATIONS.md#L136) | Spotify change d'état pendant association → Présenter l'état constaté sans commande supplémentaire. | A | — | P | [SC-03](#sc-03) | R5 · 1+234 |
| [UC-015](SPECIFICATIONS.md#L137) | Session Spotify associée disparaît → Revenir à l'état de secours ; aucune commande sur un nouveau lecteur sans demande. | A | — | P | [SC-08](#sc-08) | R7 · 1+23 |
| [UC-016](SPECIFICATIONS.md#L138) | Garmin ne détecte aucune autre source → La session de secours opérationnelle devient la source de Garmin dans le scénario de référence. | A | — | P | [SC-29](#sc-29) | H5 · 4 |
| [UC-017](SPECIFICATIONS.md#L139) | Garmin sélectionne Spotify ou un autre lecteur → Laisser le pilotage natif ; ne pas corriger le changement de source. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [UC-018](SPECIFICATIONS.md#L140) | Commande reçue pendant une tentative en cours → Ignorer la commande concurrente ; ni file, ni rejeu, ni changement de cible. | V | — | P | [SC-10](#sc-10) | R17 · 1+34 |

### RG · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [RG-001](SPECIFICATIONS.md#L146) | ON par défaut après configuration initiale réussie. | A | — | P | [SC-19](#sc-19) | R9 · 2+34 |
| [RG-002](SPECIFICATIONS.md#L147) | OFF : comportement natif, aucune session de relais opérationnelle. | A | — | P | [SC-18](#sc-18) [SC-21](#sc-21) [SC-30](#sc-30) | R11 · 1+23 / 3+12 / 4 |
| [RG-003](SPECIFICATIONS.md#L148) | Persister l'intention après fermeture de l'interface. | A | — | P | [SC-18](#sc-18) | H11 · 1+23 |
| [RG-004](SPECIFICATIONS.md#L149) | Persister l'intention après redémarrage. | A | — | P | [SC-25](#sc-25) | H12 · 3+4 |
| [RG-005](SPECIFICATIONS.md#L150) | Réactivation sans redémarrage téléphone. | A | — | P | [SC-18](#sc-18) | H11 · 1+23 |
| [RG-006](SPECIFICATIONS.md#L151) | Intervention uniquement si ON et prérequis applicables réunis. | A | — | P | [SC-18](#sc-18) [SC-20](#sc-20) | R9 · 1+23 / 2+34 |
| [RG-007](SPECIFICATIONS.md#L152) | Traiter les Play/Pause Garmin reçus par le relais. | V | — | P | [SC-03](#sc-03) [SC-35](#sc-35) | P02 · 1+234 / 4 |
| [RG-008](SPECIFICATIONS.md#L153) | Périmètre Garmin uniquement ; pas de traitement spécifique aux autres matériels. Aucun filtre de provenance prescrit à ce stade. | V | — | P | [SC-29](#sc-29) [SC-32](#sc-32) [SC-35](#sc-35) | H9 · 4 / 4 / 4 |
| [RG-009](SPECIFICATIONS.md#L154) | Ne pas modifier la sélection native ; l'état Spotify sert à la présentation fidèle et à la disponibilité, non à imposer une cible. | A | — | P | [SC-03](#sc-03) [SC-30](#sc-30) | R5 · 1+234 / 4 |
| [RG-010](SPECIFICATIONS.md#L155) | Conserver le sens explicite de Play/Pause sauf RG-011. | V | — | P | [SC-03](#sc-03) [SC-04](#sc-04) | R3 · 1+234 / 1+23 |
| [RG-011](SPECIFICATIONS.md#L156) | Absence de session Spotify confirmée : Play ou Pause reçu conduit au parcours de démarrage/reprise et envoi de Play. Ne pas convertir Pause si session présente mais transitoire, accès impossible ou ambiguïté. | V | — | P | [SC-01](#sc-01) [SC-02](#sc-02) [SC-04](#sc-04) [SC-07](#sc-07) | R1 · 3+14 / 1+34 / 1+23 / 1+23 |
| [RG-012](SPECIFICATIONS.md#L157) | Commandes secondaires hors V0 ; leur perte est acceptable sur le relais, volume natif préservé. | V | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R14 · 1+23 / 4 |
| [RG-013](SPECIFICATIONS.md#L158) | Aucun changement des traitements internes Spotify. | A | — | P | [SC-40](#sc-40) | H17 · 4 |
| [RG-014](SPECIFICATIONS.md#L159) | Aucun mécanisme spécifique de réaction au force-stop ; restauration native éventuelle acceptée. | L | — | P | [SC-24](#sc-24) | V23 · 3+4 |
| [RG-015](SPECIFICATIONS.md#L160) | Une commande traitée par le relais est adressée uniquement à Spotify, au plus une fois ; aucune garantie d'exclusivité globale Android. | A | — | P | [SC-03](#sc-03) [SC-07](#sc-07) [SC-11](#sc-11) | P03 · 1+234 / 1+23 / 3+1 |
| [RG-016](SPECIFICATIONS.md#L161) | Présence de Spotify nécessaire au fonctionnement du relais. | A | — | P | [SC-23](#sc-23) | UI · 3+24 |
| [RG-017](SPECIFICATIONS.md#L162) | Signaler l'absence constatée de Spotify dans l'interface. | A | — | P | [SC-23](#sc-23) [SC-39](#sc-39) | UI · 3+24 / 2+3 |
| [RG-018](SPECIFICATIONS.md#L163) | Pas de gestion corrective des erreurs internes de Spotify. | A | — | P | [SC-40](#sc-40) | H17 · 4 |
| [RG-019](SPECIFICATIONS.md#L164) | Traiter les commandes successives admissibles hors tentative en cours ; ignorer toutes les commandes concurrentes pendant une tentative, sans file ni rejeu. | V | — | P | [SC-10](#sc-10) [SC-11](#sc-11) | R17 · 1+34 / 3+1 |
| [RG-020](SPECIFICATIONS.md#L165) | Le relais ne nécessite pas Internet. | A | — | P | [SC-27](#sc-27) [SC-34](#sc-34) | H15 · I+23 / 4 |
| [RG-021](SPECIFICATIONS.md#L166) | Mise à jour Spotify : aucune action spécifique ; afficher un échec détecté, sans notification. | A | — | Ø | [SC-23](#sc-23) | Revue V0 seule. Suspension ≠ mise à jour. |
| [RG-022](SPECIFICATIONS.md#L167) | Distinguer état opérationnel et activation demandée. | A | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | R11 · 2+34 / 2+3 |
| [RG-023](SPECIFICATIONS.md#L168) | Une erreur ou indisponibilité ne modifie pas ON. | A | — | P | [SC-18](#sc-18) [SC-39](#sc-39) | R12 · 1+23 / 2+3 |
| [RG-024](SPECIFICATIONS.md#L169) | Adapter la couleur de l'interrupteur à l'état. | A | — | P | [SC-19](#sc-19) | H4 · 2+34 |
| [RG-025](SPECIFICATIONS.md#L170) | Mettre en évidence le motif d'erreur/indisponibilité dans l'interface. | A | — | P | [SC-39](#sc-39) | H4 · 2+3 |
| [RG-026](SPECIFICATIONS.md#L171) | Échec de commande : aucun autre destinataire choisi par le relais. | A | — | P | [SC-05](#sc-05) [SC-07](#sc-07) | R2 · 1+23 / 1+23 |
| [RG-027](SPECIFICATIONS.md#L172) | Aucun rejeu automatique de commande échouée ou ignorée. | V | — | P | [SC-11](#sc-11) | R8 · 3+1 |
| [RG-028](SPECIFICATIONS.md#L173) | Échec constaté : signalement dans l'interface ; notifications reportées. | A | — | P | [SC-39](#sc-39) [SC-05](#sc-05) | H13b · 2+3 / 1+23 |
| [RG-029](SPECIFICATIONS.md#L174) | Nouvelle commande admissible en état dégradé : nouvelle tentative si possible ; Normal si conditions opérationnelles constatées. | A | — | P | [SC-05](#sc-05) [SC-03](#sc-03) | R12 · 1+23 / 1+234 |
| [RG-030](SPECIFICATIONS.md#L175) | État actualisé sur contrôles de configuration/activation/consultation, commandes et événements pertinents observables. | A | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | R11 · 2+34 / 2+3 |
| [RG-031](SPECIFICATIONS.md#L176) | Pas de polling permanent ; suivi événementiel de l'état Spotify associé autorisé. | V | — | P | [SC-12](#sc-12) [SC-27](#sc-27) | M1 · 1+23 / I+23 |
| [RG-032](SPECIFICATIONS.md#L177) | État opérationnel = dernier constat, non garantie future ; état de lecture publié fondé sur Spotify, sans succès supposé. | V | — | P | [SC-03](#sc-03) [SC-39](#sc-39) | R5 · 1+234 / 2+3 |
| [RG-033](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-034](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-035](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-036](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-037](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-038](SPECIFICATIONS.md#L178) | Retirées de V0 : règles Scan. | R | — | X | — | Aucun test autonome. |
| [RG-039](SPECIFICATIONS.md#L179) | En absence d'autre source détectée par Garmin, la source de secours opérationnelle doit être sélectionnée dans le scénario de référence. Aucun forçage de priorité ni contournement de Garmin. | A | — | P | [SC-29](#sc-29) | H5 · 4 |
| [RG-040](SPECIFICATIONS.md#L180) | En cas de sélection directe d'un lecteur réel, ne pas détourner les commandes ; accepter les changements de source Garmin ultérieurs. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [RG-041](SPECIFICATIONS.md#L181) | En cas d'état Spotify transitoire, attendre une session exploitable dans une durée bornée ; ne pas assimiler à l'absence de session. Accès impossible ou ambiguïté : échec sans choix arbitraire. | A | — | P | [SC-04](#sc-04) [SC-05](#sc-05) [SC-07](#sc-07) [SC-42](#sc-42) | R3 · 1+23 / 1+23 / 1+23 / 2 |
| [RG-042](SPECIFICATIONS.md#L182) | Une tentative s'achève dans un délai borné. Distinguer demande de lancement, disponibilité de la session, envoi et état observé ; aucun succès de réception/exécution fictif. | A | — | P | [SC-05](#sc-05) [SC-06](#sc-06) [SC-42](#sc-42) | R6 · 1+23 / 1+3 / 2 |
| [RG-043](SPECIFICATIONS.md#L183) | Publier l'état réel de Spotify quand associé ; sans session associée, état de secours PAUSED prêt à recevoir Play. Pas de lecture artificielle ni de génération de commande lors d'un changement d'état. | V | — | P | [SC-03](#sc-03) [SC-08](#sc-08) [SC-22](#sc-22) | R5 · 1+234 / 1+23 / 3+14 |
| [RG-044](SPECIFICATIONS.md#L184) | Disparition/remplacement de session : ne pas envoyer sur une nouvelle session sans nouvelle demande ; état de secours si association perdue. | V | — | P | [SC-08](#sc-08) | R7 · 1+23 |
| [RG-045](SPECIFICATIONS.md#L185) | Ouverture d'interface, restauration, activation ou simple changement d'état ne déclenche jamais Play. | A | — | P | [SC-22](#sc-22) | R9 · 3+14 |

### CFG · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [CFG-001](SPECIFICATIONS.md#L205) | Activation → ON après première configuration réussie ; intention persistante → Oui | V | — | P | [SC-18](#sc-18) [SC-19](#sc-19) | R9 · 1+23 / 2+34 |
| [CFG-002](SPECIFICATIONS.md#L206) | Cible → Spotify → Non | V | — | E | [SC-19](#sc-19) | UI · Inspection UI et filtre. |
| [CFG-003](SPECIFICATIONS.md#L207) | Commandes → Play/Pause Garmin ; aucun réglage ou affichage de liste → Non | V | — | P | [SC-19](#sc-19) [SC-35](#sc-35) | UI · 2+34 / 4 |

### ETAT · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [ETAT-001](SPECIFICATIONS.md#L215) | Normal → ON → Vert → Relais disponible selon dernier constat | A | — | P | [SC-19](#sc-19) [SC-39](#sc-39) | H4 · 2+34 / 2+3 |
| [ETAT-002](SPECIFICATIONS.md#L216) | Désactivé → OFF → Gris → Relais désactivé | A | — | P | [SC-19](#sc-19) [SC-18](#sc-18) | H4 · 2+34 / 1+23 |
| [ETAT-003](SPECIFICATIONS.md#L217) | Erreur → ON → Rouge → Cause constatée (ex. autorisation manquante, Spotify absent) | A | — | P | [SC-19](#sc-19) [SC-20](#sc-20) [SC-23](#sc-23) | H13a · 2+34 / 2+34 / 3+24 |
| [ETAT-004](SPECIFICATIONS.md#L218) | Indisponible → ON → Orange → Motif temporaire constaté (ex. liaison indisponible, délai expiré) | A | — | P | [SC-19](#sc-19) [SC-21](#sc-21) [SC-05](#sc-05) | H13b · 2+34 / 3+12 / 1+23 |

### EVO · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [EVO-001](SPECIFICATIONS.md#L226) | Cible configurable parmi applications multimédias, à défaut applications installées → FAI-016 à 018 ; aucune implémentation anticipée. | H | — | X | — | Aucun test autonome. |
| [EVO-002](SPECIFICATIONS.md#L227) | Titre/artiste sur le lecteur natif Garmin et cache persistant minimal du dernier couple connu → Spotify source de vérité ; distinguer dernier connu et lecture actuelle ; pas d'historique, télémétrie, polling ni duplication des traitements Garmin. Préserver la possibilité d'intégrer, sans créer de structure dédiée prématurée. | V | — | P | [SC-12](#sc-12) [SC-14](#sc-14) [SC-36](#sc-36) | P04 · 1+23 / 1+3 / 4 |
| [EVO-003](SPECIFICATIONS.md#L228) | Notification d'erreur détectée ou de relance après interruption détectable → À réexaminer selon usage réel ; faisabilité distincte pour processus mort. | H | — | X | — | Aucun test autonome. |
| [EVO-004](SPECIFICATIONS.md#L229) | Scan manuel → Faible priorité, utilité à démontrer. | H | — | X | — | Aucun test autonome. |
| [EVO-005](SPECIFICATIONS.md#L230) | Amélioration ciblée de l'autonomie → Uniquement si défaut récurrent en production ; aucun mécanisme supplémentaire exigé aujourd'hui. | H | — | X | — | Aucun test autonome. |

### CL · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [CL-001](SPECIFICATIONS.md#L236) | Spotify absent → Erreur constatée ; relais non opérationnel, ON conservé si déjà demandé. | A | — | P | [SC-23](#sc-23) | UI · 3+24 |
| [CL-002](SPECIFICATIONS.md#L237) | Spotify désinstallé → Erreur lors d'un constat applicable ; pas de surveillance périodique. | A | — | P | [SC-23](#sc-23) | UI · 3+24 |
| [CL-003](SPECIFICATIONS.md#L238) | Spotify sans session → Cas normal ; parcours RG-011 sur commande reçue. | A | — | P | [SC-01](#sc-01) [SC-02](#sc-02) | R1 · 3+14 / 1+34 |
| [CL-004](SPECIFICATIONS.md#L239) | Lancement impossible → État dégradé et motif ; aucune autre cible ni rejeu. | A | — | P | [SC-05](#sc-05) | H13b · 1+23 |
| [CL-005](SPECIFICATIONS.md#L240) | Transmission impossible / confirmation absente → État dégradé et motif ; ON conservé, pas de succès fictif, ni rejeu ni notification. | A | — | P | [SC-05](#sc-05) [SC-06](#sc-06) [SC-11](#sc-11) | R6 · 1+23 / 1+3 / 3+1 |
| [CL-006](SPECIFICATIONS.md#L241) | Erreur interne Spotify → Aucune action corrective interne. | A | — | P | [SC-40](#sc-40) | H17 · 4 |
| [CL-007](SPECIFICATIONS.md#L242) | Autorisation manquante/révoquée → État dégradé ; action utilisateur indiquée dans l'interface. | A | — | P | [SC-20](#sc-20) | H13a · 2+34 |
| [CL-008](SPECIFICATIONS.md#L243) | Crash relais → Récupération native si possible ; sinon relance manuelle. | A | — | P | [SC-24](#sc-24) | V21 · 3+4 |
| [CL-009](SPECIFICATIONS.md#L244) | Interruption système → Même principe, risques résiduels acceptés. | L | — | I | [SC-24](#sc-24) | V22 · 3+4 |
| [CL-010](SPECIFICATIONS.md#L245) | Arrêt forcé → Restauration native possible et acceptée ; OFF est la désactivation normale. | L | — | P | [SC-24](#sc-24) | V23 · 3+4 |
| [CL-011](SPECIFICATIONS.md#L246) | Commande secondaire reçue par relais → Perte acceptable ; ne pas annoncer un traitement non disponible. | V | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R14 · 1+23 / 4 |
| [CL-012](SPECIFICATIONS.md#L247) | Commandes successives ou concurrentes → Hors tentative, traitement normal ; durant tentative, concurrentes ignorées définitivement. | A | — | P | [SC-10](#sc-10) | R17 · 1+34 |
| [CL-013](SPECIFICATIONS.md#L248) | Internet absent → Aucun traitement spécifique du relais ; lecture de contenu distant non garantie. | A | — | P | [SC-34](#sc-34) | H15 · 4 |
| [CL-014](SPECIFICATIONS.md#L249) | Mise à jour Spotify → Aucun traitement spécifique ; motif d'échec constaté dans l'interface. | A | — | Ø | [SC-23](#sc-23) | Revue V0 seule. Suspension ≠ mise à jour. |
| [CL-015](SPECIFICATIONS.md#L250) | Session présente mais transitoire → Attendre dans une durée bornée ; pas de conversion Pause. | A | — | P | [SC-04](#sc-04) | R3 · 1+23 |
| [CL-016](SPECIFICATIONS.md#L251) | Accès sessions indisponible / ambiguïté → Ne pas conclure à l'absence de session ni déclencher arbitrairement une lecture. | A | — | P | [SC-07](#sc-07) | R2 · 1+23 |
| [CL-017](SPECIFICATIONS.md#L252) | Session associée détruite/remplacée → Retour secours ; aucune commande sans nouvelle demande. | A | — | P | [SC-08](#sc-08) | R7 · 1+23 |
| [CL-018](SPECIFICATIONS.md#L253) | État de lecture inconnu → Ne pas annoncer une lecture confirmée fictive. | A | — | P | [SC-03](#sc-03) [SC-04](#sc-04) | Q2 · 1+234 / 1+23 |
| [CL-019](SPECIFICATIONS.md#L254) | Balayage volontaire des récents → Risque accepté non bloquant ; aucun correctif spécifique. | L | — | P | [SC-24](#sc-24) | V16 · 3+4 |
| [CL-020](SPECIFICATIONS.md#L255) | Garmin ouvre seulement l'interface → Aucune commande Play implicite. | A | — | P | [SC-22](#sc-22) | V16 · 3+14 |

### ENF · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [ENF-001](SPECIFICATIONS.md#L261) | Autonomie durable en usage normal, risques exceptionnels acceptés. | A | Haute | P | [SC-31](#sc-31) | H12 · 4 |
| [ENF-002](SPECIFICATIONS.md#L262) | Récupération native lorsque possible, sans persistance maximale. | A | Haute | P | [SC-24](#sc-24) [SC-25](#sc-25) | V21 · 3+4 / 3+4 |
| [ENF-003](SPECIFICATIONS.md#L263) | Alertes de panne reportées ; motif visible si erreur observable. | A | Évolution pour alertes | P | [SC-39](#sc-39) | H4 · 2+3 |
| [ENF-004](SPECIFICATIONS.md#L264) | Éviter délais inutiles, sans seuil de latence. | A | Basse | P | [SC-37](#sc-37) | H16 · 4 |
| [ENF-005](SPECIFICATIONS.md#L265) | Minimiser consommation énergétique. | A | Haute | Ø | [SC-37](#sc-37) | Aucune mesure énergétique exploitable. |
| [ENF-006](SPECIFICATIONS.md#L266) | Minimiser CPU/mémoire. | A | Haute | P | [SC-37](#sc-37) | H16 · 4 |
| [ENF-007](SPECIFICATIONS.md#L267) | OxygenOS 15. | A | Impérative | P | [SC-29](#sc-29) [SC-31](#sc-31) | H10 · 4 / 4 |
| [ENF-008](SPECIFICATIONS.md#L268) | Aucune collecte/transmission de données personnelles ; aucun contenu de notification ou de média exploité/journalisé en V0. | V | Haute | P | [SC-27](#sc-27) | APK · I+23 |
| [ENF-009](SPECIFICATIONS.md#L269) | Relais indépendant d'Internet. | A | Haute | P | [SC-27](#sc-27) [SC-34](#sc-34) | H15 · I+23 / 4 |
| [ENF-010](SPECIFICATIONS.md#L270) | Interface minimaliste et lisible. | A | Haute | P | [SC-19](#sc-19) | H3 · 2+34 |
| [ENF-011](SPECIFICATIONS.md#L271) | Simplicité, maintenabilité, dépendances strictement utiles. | A | Haute | P | [SC-28](#sc-28) | Vbuild · I+12 |
| [ENF-012](SPECIFICATIONS.md#L272) | Ne pas fermer les évolutions cible et métadonnées, sans infrastructure anticipée. | A | Moyenne | P | [SC-28](#sc-28) | Vbuild · I+12 |
| [ENF-013](SPECIFICATIONS.md#L273) | Diagnostic local en développement : cycle de vie, commandes, tentative/résultat observable, état, autorisations, reprise. Aucun contenu de notification ou titre/artiste. | V | Haute | P | [SC-27](#sc-27) | H17 · I+23 |
| [ENF-014](SPECIFICATIONS.md#L274) | Non-régression native Play/Pause/volume et connexions des autres équipements ; perte des commandes secondaires acceptée sur le relais. | V | Haute | P | [SC-32](#sc-32) [SC-33](#sc-33) [SC-30](#sc-30) [SC-35](#sc-35) | H9 · 4 / 4 / 4 / 4 |
| [ENF-015](SPECIFICATIONS.md#L275) | Autorisations strictement nécessaires. | A | Haute | P | [SC-27](#sc-27) | APK · I+23 |

### CA · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [CA-001](SPECIFICATIONS.md#L285) | Fonctionnement du scénario principal sur OxygenOS 15 de référence. | A | B | P | [SC-29](#sc-29) [SC-31](#sc-31) | H5 · V0 · Validé fonctionnel · R-001–015, environnement de référence ; identité APK à vérifier. |
| [CA-002](SPECIFICATIONS.md#L286) | Garmin sans autre source détectée sélectionne le relais opérationnel ; Play déclenche Spotify ; Pause/Play fonctionnent ensuite directement ou via relais. | A | B | P | [SC-29](#sc-29) [SC-01](#sc-01) [SC-03](#sc-03) | H5 · V0 · Validé · R-005/006, secours Garmin. |
| [CA-003](SPECIFICATIONS.md#L287) | Casque et autres matériels de référence : aucune régression Play/Pause/volume par rapport à OFF. Pas d'obligation de relais spécifique. | A | B | D | [SC-32](#sc-32) | H8 · R-008 différé à la demande utilisateur en V0, preuve N4 obligatoire dans MAT-F en V1.5 (ARB-MAT-008). |
| [CA-004](SPECIFICATIONS.md#L288) | Play reçu sans session Spotify : démarrage si nécessaire puis Play unique ; exception Pause sans session conservée (validation différée). | V | B / D | P | [SC-01](#sc-01) [SC-02](#sc-02) | V15 · V0 · Play validé / Pause différée · R-005/010/015, exception Pause couverte par code et test unitaire déclaré ; T-015 maintenu. En V1.5, appliquer ARB-MAT-007. |
| [CA-005](SPECIFICATIONS.md#L289) | Garmin pilotant directement un lecteur réel : aucun détournement ; changements de source ultérieurs acceptés. | A | B | P | [SC-30](#sc-30) | V08 · V0 · Partiel · R-002 natif avant produit, R-011 natif OFF ; R-007 limitation Canal+ ON acceptée, sélection directe d'un lecteur réel en ON non démontrée ; pas d'interception globale au code. |
| [CA-006](SPECIFICATIONS.md#L290) | Play/Pause explicites traités fidèlement hors exception RG-011 ; toggle distinct hors V0. | V | B | P | [SC-03](#sc-03) [SC-04](#sc-04) [SC-29](#sc-29) | H6 · V0 · Validé · R-006, Play/Pause explicites. |
| [CA-007](SPECIFICATIONS.md#L291) | Volume et commandes natives des lecteurs réels préservés ; perte des commandes secondaires sur relais acceptée. | V | B | P | [SC-30](#sc-30) [SC-32](#sc-32) [SC-35](#sc-35) | H6 · V0 · Partiel · Volume Garmin validé ; commandes des lecteurs réels en ON à compléter, casque différé. |
| [CA-008](SPECIFICATIONS.md#L292) | OFF persistant, disparition du relais et retour natif ; ON sans redémarrage ni doublon. | A | B | P | [SC-18](#sc-18) [SC-21](#sc-21) [SC-30](#sc-30) | H11 · V0 · Validé · R-011/012. |
| [CA-009](SPECIFICATIONS.md#L293) | Redémarrage ON/OFF : intention conservée, restauration native attendue après premier déverrouillage si possible ; aucune lecture spontanée. | A | A | P | [SC-25](#sc-25) [SC-22](#sc-22) | H12 · V0 · Validé · R-012 après premier déverrouillage. |
| [CA-010](SPECIFICATIONS.md#L294) | Commandes depuis Garmin avec téléphone verrouillé. | A | B | P | [SC-31](#sc-31) | H10 · V0 · Validé · R-010. |
| [CA-011](SPECIFICATIONS.md#L295) | Connexion, déconnexion, reconnexion et connexion automatique des équipements, seuls puis ensemble ; aucune régression imputable au relais. | A | B | P | [SC-32](#sc-32) [SC-33](#sc-33) | H9 · V0 · Partiel · R-009 Garmin seule, multi-équipement différé. |
| [CA-012](SPECIFICATIONS.md#L296) | Interface fermée, application protégée dans les récents : continuité en usage normal, intention persistante, pas de réouverture récurrente. | A | B | P | [SC-31](#sc-31) | H10 · V0 · Partiel · Arrière-plan/verrouillage/récents et démarrage sans ouverture démontrés à court terme ; continuité naturelle prolongée à observer. |
| [CA-013](SPECIFICATIONS.md#L297) | Crash isolé : vérifier récupération native et absence de doublon/rejeu. | A | A | P | [SC-24](#sc-24) | V21 · V0 · Non exécuté produit · Crash isolé et récupération native ; risques résiduels antérieurs acceptés. |
| [CA-014](SPECIFICATIONS.md#L298) | Interruption involontaire : observer récupération native si possible ; absence d'alerte acceptée. | A | I | I | [SC-24](#sc-24) | V22 · V0 · Non observé produit · Pas de nouvelle simulation imposée. T-022 non concluant. |
| [CA-015](SPECIFICATIONS.md#L299) | Arrêt forcé : documenter le comportement natif, sans mécanisme spécifique ni lancement Spotify spontané. OFF reste la désactivation normale. | A | I | P | [SC-24](#sc-24) | V23 · V0 · Non exécuté produit · Force-stop du relais distinct de force-stop Spotify ; arbitrage T-023 maintenu. |
| [CA-016](SPECIFICATIONS.md#L300) | Spotify absent/désinstallé : état Erreur lors d'un constat applicable ; ON conservé. | A | A | P | [SC-23](#sc-23) | UI · V0 · Revue favorable, non testé sur appareil · Détection absence Spotify, ON conservé ; pas de désinstallation requise sans besoin. |
| [CA-017](SPECIFICATIONS.md#L301) | Échec de démarrage/envoi : état et motif dans interface ; pas d'autre cible ni rejeu ; pas de notification exigée. | A | A | P | [SC-05](#sc-05) [SC-06](#sc-06) [SC-11](#sc-11) [SC-39](#sc-39) | H13b · V0 · Partiel · Timeout lancement R-013-C validé ; exception d'envoi et timeout confirmation revus, pas provoqués sur appareil. |
| [CA-018](SPECIFICATIONS.md#L302) | Après échec et rétablissement des prérequis, nouvelle commande admissible traitée ; pas de rejeu ; Normal si succès constaté. | A | A | P | [SC-03](#sc-03) [SC-05](#sc-05) [SC-20](#sc-20) | R12 · V0 · Validé scénarios testés · R-013-D/014 ; révocation/restauration. |
| [CA-019](SPECIFICATIONS.md#L303) | Scan retiré. | R | R | X | — | ARB-08. |
| [CA-020](SPECIFICATIONS.md#L304) | Quatre états et couleurs cohérentes ; OFF seulement sur décision utilisateur ; motif dégradé visible. | V | B | P | [SC-19](#sc-19) [SC-39](#sc-39) | H4 · V0 · Validé · R-004/011/013, quatre états. |
| [CA-021](SPECIFICATIONS.md#L305) | Commandes successives hors tentative correctement traitées ; toute concurrente ignorée sans attente, doublon ou rejeu. | V | A | P | [SC-10](#sc-10) [SC-11](#sc-11) | R17 · V0 · Validé · R-006/014, 4 Play concurrents ignorés ; commande suivante traitée. |
| [CA-022](SPECIFICATIONS.md#L306) | Relais indépendant d'Internet, sans exiger lecture d'un contenu distant. | A | B | P | [SC-34](#sc-34) | H15 · V0 · Validé · R-015, playlist téléchargée. |
| [CA-023](SPECIFICATIONS.md#L307) | Diagnostic développement local : événements et résultats observables, sans fausse confirmation ni données média/notifications. | V | A | P | [SC-27](#sc-27) | H17 · V0 · Revue favorable et traces · Diagnostic local et états observables, pas de contenu média/notification dans logs propres examinés. |
| [CA-024](SPECIFICATIONS.md#L308) | Observation CPU/mémoire/batterie sans seuil éliminatoire. | A | I | P | [SC-37](#sc-37) | H16 · V0 · Observation réalisée · R-016 ; CPU et batterie différentiels non exploitables. |
| [CA-025](SPECIFICATIONS.md#L309) | Observer délais de relais et démarrage à froid, sans seuil éliminatoire. | A | I | P | [SC-37](#sc-37) | H10 · V0 · Observation réalisée · R-005/006/010/013/015. |
| [CA-026](SPECIFICATIONS.md#L310) | Configuration initiale guidée, deux autorisations et verrouillage des récents expliqués ; ON après réussite ; cible fixe. | V | B | P | [SC-19](#sc-19) | H3 · V0 · Validé · R-003, interface acceptée. |
| [CA-027](SPECIFICATIONS.md#L311) | Refus/révocation d'autorisation : état dégradé, action utilisateur indiquée, ON non modifié silencieusement. | A | A | P | [SC-20](#sc-20) | H13a · V0 · Validé révocation/restauration · R-013-A/B ; refus initial non exercé séparément, branche visible au code. |
| [CA-028](SPECIFICATIONS.md#L312) | Mise à jour Spotify : aucune intervention spécifique ; échec constaté visible, sans rejeu. | A | A | Ø | [SC-23](#sc-23) | Revue V0 seule. Suspension ≠ mise à jour. |
| [CA-029](SPECIFICATIONS.md#L313) | Erreur interne Spotify : aucun traitement correctif par le relais. | A | A | P | [SC-40](#sc-40) | H17 · V0 · Revue favorable, non testé · Pas de correctif interne Spotify. |
| [CA-030](SPECIFICATIONS.md#L314) | Autres sources : pas de relais spécifique exigé ; non-régression selon CA-003/011. | A | B | P | [SC-30](#sc-30) [SC-32](#sc-32) [SC-33](#sc-33) | H9 · V0 · Partiel · R-007 limitation acceptée ; casque et coexistence multi-équipements non validés. |
| [CA-031](SPECIFICATIONS.md#L315) | Contrôler autorisations, absence de collecte/transmission de données personnelles et dépendances utiles seulement. | V | B | P | [SC-27](#sc-27) [SC-28](#sc-28) | APK · V0 · Revue favorable · Manifeste, code, chaîne de build ; identité du binaire à confirmer. |
| [CA-032](SPECIFICATIONS.md#L316) | Aucun polling permanent ; suivi événementiel Spotify associé sans commande générée. | V | B | P | [SC-12](#sc-12) [SC-22](#sc-22) [SC-27](#sc-27) | M1 · V0 · Revue favorable · Callbacks et délais ponctuels, pas de polling permanent. |
| [CA-033](SPECIFICATIONS.md#L317) | Session associée : état Spotify constaté reflété ; disparition de session : retour secours sans commande spontanée. | V | B | P | [SC-03](#sc-03) [SC-08](#sc-08) [SC-22](#sc-22) | R7 · V0 · Validé scénarios testés · R-006/015, états et perte de session, disparition naturelle prolongée à observer. |
| [CA-034](SPECIFICATIONS.md#L318) | Session transitoire, ambiguïté ou accès impossible : aucune conversion Pause abusive, aucun choix arbitraire. | A | A | P | [SC-04](#sc-04) [SC-07](#sc-07) | R2 · V0 · Partiel · Attente transitoire Play observée ; code et tests unitaires déclarés favorables pour ambiguïté, accès impossible et Pause ; pas de validation exhaustive sur appareil. |
| [CA-035](SPECIFICATIONS.md#L319) | Ouverture interface, restauration ON, simple événement d'état : aucun lancement spontané de Spotify. | A | B | P | [SC-22](#sc-22) | R9 · V0 · Validé scénarios testés · R-003/006/009/011/012/013/014. |
| [CA-036](SPECIFICATIONS.md#L320) | Usage naturel prolongé sans USB ni réouverture manuelle : observer continuité et disparition naturelle de Spotify. | A | A | I | [SC-31](#sc-31) | Vusage · V0 · À observer · Usage naturel prolongé sans USB. |

### FAI · V0

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [FAI-001](SPECIFICATIONS.md#L326) | Interception globale remplacée par secours Garmin ; sélection démontrée dans conditions observées, exigence de recette CA-002. | A | — | P | [SC-29](#sc-29) | H5 · 4 |
| [FAI-002](SPECIFICATIONS.md#L327) | Play/Pause explicites faisables via session sélectionnée ; toggle hors V0. | V | — | P | [SC-03](#sc-03) [SC-35](#sc-35) | H6 · 1+234 / 4 |
| [FAI-003](SPECIFICATIONS.md#L328) | Démarrage Spotify en arrière-plan démontré avec autorisation d'affichage par-dessus les autres applications. | A | — | P | [SC-01](#sc-01) [SC-31](#sc-31) | H5 · 3+14 / 4 |
| [FAI-004](SPECIFICATIONS.md#L329) | Préservation intégrale des commandes secondaires abandonnée ; non-régression Play/Pause/volume maintenue. | V | — | P | [SC-30](#sc-30) [SC-32](#sc-32) [SC-35](#sc-35) | H6 · 4 / 4 / 4 |
| [FAI-005](SPECIFICATIONS.md#L330) | Reste retirée : pas d'inférence d'intention ni de toggle heuristique. | R | — | X | — | Aucun test autonome. |
| [FAI-006](SPECIFICATIONS.md#L331) | Restauration au boot : campagne exécutée, preuves détaillées T-020/bis non accessibles ; risque résiduel accepté. | L | — | P | [SC-25](#sc-25) | V20 · S pour T-020/bis, R-012 distinct. |
| [FAI-007](SPECIFICATIONS.md#L332) | Arrière-plan, écran verrouillé et Doze forcé démontrés ; durée naturelle à observer. | A | — | P | [SC-31](#sc-31) | V17 · 4 |
| [FAI-008](SPECIFICATIONS.md#L333) | Réglages manuels acceptés, verrouillage des récents retenu ; aucune exemption batterie supplémentaire justifiée. | A | — | P | [SC-19](#sc-19) | H3 · 2+34 |
| [FAI-009](SPECIFICATIONS.md#L334) | Crash isolé validé ; interruption réelle système non démontrée ; risque accepté. | L | — | P | [SC-24](#sc-24) | V21 · 3+4 |
| [FAI-010](SPECIFICATIONS.md#L335) | Deux autorisations acceptées ; traitement des révocations à vérifier en recette. | A | — | P | [SC-20](#sc-20) | H13a · 2+34 |
| [FAI-011](SPECIFICATIONS.md#L336) | Détection limitée aux événements observables ; alertes reportées. | A | — | P | [SC-39](#sc-39) | H4 · 2+3 |
| [FAI-012](SPECIFICATIONS.md#L337) | OxygenOS 15 démontré pour scénario central ; recette complète obligatoire. | A | — | P | [SC-29](#sc-29) | H10 · 4 |
| [FAI-013](SPECIFICATIONS.md#L338) | Notification de relance reportée (EVO-003). | H | — | X | — | Aucun test autonome. |
| [FAI-014](SPECIFICATIONS.md#L339) | Force-stop T-023 : restauration native constatée et acceptée ; pas de correction dédiée. | L | — | NC | [SC-24](#sc-24) | V23 · NC du prototype acceptée, pas de défaut établi de la candidate. |
| [FAI-015](SPECIFICATIONS.md#L340) | Exclusivité globale sans objet ; seul Spotify destinataire des commandes relayées. | A | — | P | [SC-07](#sc-07) [SC-11](#sc-11) | P03 · 1+23 / 3+1 |
| [FAI-016](SPECIFICATIONS.md#L341) | Évolution de cible différée. | H | — | X | — | Aucun test autonome. |
| [FAI-017](SPECIFICATIONS.md#L341) | Évolution de cible différée. | H | — | X | — | Aucun test autonome. |
| [FAI-018](SPECIFICATIONS.md#L341) | Évolution de cible différée. | H | — | X | — | Aucun test autonome. |
| [FAI-019](SPECIFICATIONS.md#L342) | Scan retiré pour manque d'utilité après POC, non pour impossibilité démontrée (EVO-004). | R | — | X | — | Aucun test autonome. |

### EVO-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [EVO-V1-001](SPECIFICATIONS_V1.md#L19) | Libellé → Media Routeur | A | — | P | [SC-26](#sc-26) | Q1 · 2+34 |
| [EVO-V1-002](SPECIFICATIONS_V1.md#L20) | Icône → Intégrer le graphisme validé | A | — | P | [SC-26](#sc-26) | V59 · 2+34 |
| [EVO-V1-003](SPECIFICATIONS_V1.md#L21) | Métadonnées → Publier titre, artiste et durée totale Spotify vers le lecteur natif Garmin | A | — | P | [SC-12](#sc-12) [SC-13](#sc-13) [SC-36](#sc-36) | P04 · 1+23 / 1+23 / 4 |
| [EVO-V1-004](SPECIFICATIONS_V1.md#L22) | Cache → Dernier trio reçu, y compris valeurs inconnues | A | — | P | [SC-14](#sc-14) [SC-17](#sc-17) | F2 · 1+3 / 3+14 |
| [EVO-V1-005](SPECIFICATIONS_V1.md#L23) | Suivant → Relayer la commande native Spotify | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | P03 · 1+23 / 4 |
| [EVO-V1-006](SPECIFICATIONS_V1.md#L24) | Précédent → Relayer la commande native Spotify | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | P03 · 1+23 / 4 |

### EF-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [EF-V1-001](SPECIFICATIONS_V1.md#L34) | Afficher le libellé exact `Media Routeur`, sans modifier le package ni les identifiants techniques. | A | — | P | [SC-26](#sc-26) | Q1 · 2+34 |
| [EF-V1-002](SPECIFICATIONS_V1.md#L35) | Intégrer l'icône validée, adaptée aux formats Android sans altération graphique. | A | — | P | [SC-26](#sc-26) | PNG · 2+34 |
| [EF-V1-003](SPECIFICATIONS_V1.md#L36) | Suivre titre/artiste/durée Spotify dès qu'une session active unique est disponible et que le relais est ON, indépendamment de l'utilisation du relais. | A | — | P | [SC-12](#sc-12) | V46 · 1+23 |
| [EF-V1-004](SPECIFICATIONS_V1.md#L37) | Publier le dernier trio reçu, signaler chaque champ inconnu, utiliser le cache en l'absence de nouvelles données et le titre de secours en l'absence de cache. | A | — | P | [SC-13](#sc-13) [SC-36](#sc-36) | M2 · 1+23 / 4 |
| [EF-V1-005](SPECIFICATIONS_V1.md#L38) | Conserver localement un seul trio, y compris entièrement inconnu, après disparition de session, OFF/ON, redémarrage du relais et mise à jour. Persistance après reboot téléphone souhaitable, non bloquante. | A | — | P | [SC-14](#sc-14) [SC-15](#sc-15) [SC-17](#sc-17) | F2 · 1+3 / 1+23 / 3+14 |
| [EF-V1-006](SPECIFICATIONS_V1.md#L39) | Relayer Suivant si admissible, sans démarrer Spotify. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [EF-V1-007](SPECIFICATIONS_V1.md#L40) | Relayer Précédent si admissible, sans démarrer Spotify ; laisser Spotify décider du résultat. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [EF-V1-008](SPECIFICATIONS_V1.md#L41) | Conserver intégralement Play/Pause V0, y compris conversion Pause vers Play si absence de session confirmée. | A | — | P | [SC-01](#sc-01) [SC-02](#sc-02) [SC-03](#sc-03) [SC-04](#sc-04) [SC-31](#sc-31) | R1 · 3+14 / 1+34 / 1+234 / 1+23 / 4 |
| [EF-V1-009](SPECIFICATIONS_V1.md#L42) | Ignorer toutes les commandes concurrentes durant une tentative, sans priorité d'exécution, file, annulation au profit d'une autre commande ou rejeu. | A | — | P | [SC-10](#sc-10) | R17 · 1+34 |
| [EF-V1-010](SPECIFICATIONS_V1.md#L43) | Séparer traitement des commandes, suivi des métadonnées et association d'état de lecture V0. | A | — | P | [SC-12](#sc-12) [SC-16](#sc-16) [SC-10](#sc-10) | M10 · 1+23 / 1+3 / 1+34 |

### RG-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [RG-V1-001](SPECIFICATIONS_V1.md#L51) | Libellé exact : `Media Routeur`. | A | — | E | [SC-26](#sc-26) | Q1 · Q1 et ressource. |
| [RG-V1-002](SPECIFICATIONS_V1.md#L52) | Respect des deux majuscules et de l'espace. | A | — | E | [SC-26](#sc-26) | Q1 · Q1 et ressource. |
| [RG-V1-003](SPECIFICATIONS_V1.md#L53) | Libellé cohérent dans l'interface et les écrans Android concernés. | A | — | P | [SC-26](#sc-26) | Q1 · 2+34 |
| [RG-V1-004](SPECIFICATIONS_V1.md#L54) | Aucun changement de package ni d'identifiant technique. | A | — | E | [SC-26](#sc-26) | P52 · Manifeste, R-001 et P52. |
| [RG-V1-005](SPECIFICATIONS_V1.md#L55) | Mise à jour V0 vers V1 : conserver réglages et autorisations ; préserver l'identité de mise à jour et la signature compatible. | A | — | P | [SC-26](#sc-26) [SC-18](#sc-18) | V49 · 2+34 / 1+23 |
| [RG-V1-006](SPECIFICATIONS_V1.md#L56) | `Media Routeur` est le titre de secours publié lorsqu'aucun trio Spotify n'a été reçu ou restauré. | A | — | P | [SC-15](#sc-15) | REPLI · 1+23 |
| [RG-V1-007](SPECIFICATIONS_V1.md#L57) | Les métadonnées reçues remplacent le titre de secours. Un trio entièrement inconnu constitue aussi un trio reçu. | A | — | P | [SC-13](#sc-13) [SC-15](#sc-15) | M2 · 1+23 / 1+23 |
| [RG-V1-008](SPECIFICATIONS_V1.md#L58) | Utiliser exclusivement l'image de référence validée. | A | — | P | [SC-26](#sc-26) | PNG · 2+34 |
| [RG-V1-009](SPECIFICATIONS_V1.md#L59) | Conserver le graphisme original. | A | — | P | [SC-26](#sc-26) | V50 · 2+34 |
| [RG-V1-010](SPECIFICATIONS_V1.md#L60) | Autoriser les adaptations techniques nécessaires aux formats d'icône Android. | A | — | E | [SC-26](#sc-26) | Vbuild · Adaptation documentée dans BUILD_V1, sans conclure sur la lisibilité. |
| [RG-V1-011](SPECIFICATIONS_V1.md#L61) | Garantir la lisibilité dans le lanceur. | A | — | I | [SC-26](#sc-26) | V59 · 2+34 |
| [RG-V1-012](SPECIFICATIONS_V1.md#L62) | Ne pas modifier le fichier source. | A | — | E | [SC-26](#sc-26) | PNG · SHA original identique. |
| [RG-V1-013](SPECIFICATIONS_V1.md#L70) | Spotify est l'unique source des métadonnées musicales. | A | — | P | [SC-12](#sc-12) [SC-07](#sc-07) | Q3 · 1+23 / 1+23 |
| [RG-V1-014](SPECIFICATIONS_V1.md#L71) | Seuls le titre, l’artiste et la durée totale sont exploités. | A | — | E | [SC-13](#sc-13) [SC-27](#sc-27) | M11 · Inspection SpotifyMetadataSource.read pour les champs musicaux. |
| [RG-V1-015](SPECIFICATIONS_V1.md#L72) | Lire les métadonnées dès identification d'une session Spotify active unique suivie. | A | — | P | [SC-12](#sc-12) | M1 · 1+23 |
| [RG-V1-016](SPECIFICATIONS_V1.md#L73) | Actualiser à chaque changement signalé par Spotify. | A | — | P | [SC-12](#sc-12) [SC-13](#sc-13) | P04 · 1+23 / 1+23 |
| [RG-V1-017](SPECIFICATIONS_V1.md#L74) | Publier indépendamment de PLAYING/PAUSED. | A | — | P | [SC-12](#sc-12) [SC-36](#sc-36) | V39 · 1+23 / 4 |
| [RG-V1-018](SPECIFICATIONS_V1.md#L75) | Ne générer aucune commande sur actualisation des métadonnées. | A | — | P | [SC-12](#sc-12) [SC-22](#sc-22) | M10 · 1+23 / 3+14 |
| [RG-V1-019](SPECIFICATIONS_V1.md#L76) | Préserver transport, rafraîchissement et affichage natifs Garmin ; aucun traitement au réveil de l'écran. | A | — | P | [SC-36](#sc-36) | V39 · 4 |
| [RG-V1-020](SPECIFICATIONS_V1.md#L77) | Ne pas journaliser ni transmettre à un service externe les métadonnées. La publication locale destinée à Garmin est le seul usage fonctionnel prévu avec le cache. | A | — | P | [SC-27](#sc-27) | M10 · I+23 |
| [RG-V1-021](SPECIFICATIONS_V1.md#L78) | Aucune nouvelle autorisation ni connexion Internet propre au relais. | A | — | P | [SC-27](#sc-27) | APK · I+23 |
| [RG-V1-022](SPECIFICATIONS_V1.md#L79) | Suivre la session active unique dès que le relais est ON, même si Garmin pilote Spotify directement. | A | — | P | [SC-12](#sc-12) | M1 · 1+23 |
| [RG-V1-023](SPECIFICATIONS_V1.md#L80) | Suivi indépendant du passage d'une commande par le relais. | A | — | P | [SC-12](#sc-12) | V46 · 1+23 |
| [RG-V1-024](SPECIFICATIONS_V1.md#L81) | Ne modifier ni la sélection native ni les règles V0 d'association et de publication d'état de lecture. | A | — | P | [SC-03](#sc-03) [SC-12](#sc-12) [SC-30](#sc-30) | H6 · 1+234 / 1+23 / 4 |
| [RG-V1-025](SPECIFICATIONS_V1.md#L87) | Persister localement un seul trio titre/artiste/durée. | A | — | P | [SC-14](#sc-14) [SC-41](#sc-41) | F1 · 1+3 / 1 |
| [RG-V1-026](SPECIFICATIONS_V1.md#L88) | Le dernier trio reçu remplace le précédent s'il diffère, même entièrement inconnu. | A | — | P | [SC-14](#sc-14) [SC-13](#sc-13) | M18 · 1+3 / 1+23 |
| [RG-V1-027](SPECIFICATIONS_V1.md#L89) | Pas d'écriture persistante si le trio est inchangé. | A | — | P | [SC-14](#sc-14) | M21 · M21 et M23 sur double de stockage, compter les écritures Android. |
| [RG-V1-028](SPECIFICATIONS_V1.md#L90) | Enregistrement cohérent des trois champs ; aucun mélange entre trios. | A | — | P | [SC-13](#sc-13) [SC-14](#sc-14) [SC-41](#sc-41) | F2 · 1+23 / 1+3 / 1 |
| [RG-V1-029](SPECIFICATIONS_V1.md#L91) | Conserver le cache lors de la disparition de session. | A | — | P | [SC-14](#sc-14) [SC-17](#sc-17) | M20 · 1+3 / 3+14 |
| [RG-V1-030](SPECIFICATIONS_V1.md#L92) | Conservation après redémarrage de Media Routeur obligatoire ; après reboot téléphone souhaitable, non bloquante. Aucun dispositif disproportionné pour le reboot. | A | — | P | [SC-17](#sc-17) [SC-25](#sc-25) | M17 · 3+14 / 3+4 |
| [RG-V1-031](SPECIFICATIONS_V1.md#L93) | Conserver le cache lors de OFF puis ON. | A | — | P | [SC-17](#sc-17) | M20 · 3+14 |
| [RG-V1-032](SPECIFICATIONS_V1.md#L94) | Conserver le cache lors de mise à jour. | A | — | P | [SC-17](#sc-17) [SC-26](#sc-26) | V49 · 3+14 / 2+34 |
| [RG-V1-033](SPECIFICATIONS_V1.md#L95) | Ne jamais utiliser le cache pour déterminer l'état de lecture, la cible ou une commande. | A | — | P | [SC-16](#sc-16) [SC-22](#sc-22) | M25 · 1+3 / 3+14 |
| [RG-V1-034](SPECIFICATIONS_V1.md#L96) | Sans cache ni trio reçu, publier `Media Routeur`, artiste vide, durée absente. | A | — | P | [SC-15](#sc-15) | REPLI · 1+23 |
| [RG-V1-035](SPECIFICATIONS_V1.md#L97) | Aucun historique, expiration automatique ou synchronisation distante. | A | — | P | [SC-27](#sc-27) [SC-14](#sc-14) | F1 · allowBackup=false et F1, contrôler les autres chemins. |
| [RG-V1-036](SPECIFICATIONS_V1.md#L98) | Aucun bouton d'effacement du cache. | A | — | E | [SC-19](#sc-19) | UI · Inspection UI et filtre. |
| [RG-V1-037](SPECIFICATIONS_V1.md#L99) | Tout trio reçu est admissible, y compris trois champs inconnus. | A | — | P | [SC-13](#sc-13) [SC-41](#sc-41) | F2 · 1+23 / 1 |
| [RG-V1-038](SPECIFICATIONS_V1.md#L100) | Signaler les champs textuels manquants (`Titre inconnu`, `Artiste inconnu`) ; omettre la durée inconnue. | A | — | P | [SC-13](#sc-13) | M2 · 1+23 |
| [RG-V1-039](SPECIFICATIONS_V1.md#L101) | Ne jamais compléter avec un champ du trio précédent. | A | — | P | [SC-13](#sc-13) | M14 · 1+23 |
| [RG-V1-040](SPECIFICATIONS_V1.md#L102) | Un trio entièrement inconnu remplace le précédent ; absence de session ne constitue pas un nouveau trio. | A | — | P | [SC-13](#sc-13) [SC-14](#sc-14) | M2 · 1+23 / 1+3 |
| [RG-V1-041](SPECIFICATIONS_V1.md#L121) | Prendre en charge Suivant. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [RG-V1-042](SPECIFICATIONS_V1.md#L122) | Prendre en charge Précédent. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [RG-V1-043](SPECIFICATIONS_V1.md#L123) | Transmettre chaque commande admissible une seule fois à Spotify. | A | — | P | [SC-09](#sc-09) [SC-11](#sc-11) | P03 · 1+23 / 3+1 |
| [RG-V1-044](SPECIFICATIONS_V1.md#L124) | Respecter le comportement natif Spotify. | A | — | P | [SC-35](#sc-35) | V51 · 4 |
| [RG-V1-045](SPECIFICATIONS_V1.md#L125) | Ne pas imposer de changement d'état Play/Pause. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [RG-V1-046](SPECIFICATIONS_V1.md#L126) | Actualiser les métadonnées uniquement à partir des informations Spotify, indépendamment des commandes. | A | — | P | [SC-12](#sc-12) | M6 · 1+23 |
| [RG-V1-047](SPECIFICATIONS_V1.md#L127) | Ne jamais anticiper le titre, l'artiste ou la durée du morceau suivant/précédent. | A | — | P | [SC-12](#sc-12) [SC-13](#sc-13) | M6 · 1+23 / 1+23 |
| [RG-V1-048](SPECIFICATIONS_V1.md#L128) | Ne pas interférer avec le pilotage natif des lecteurs réels. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [RG-V1-049](SPECIFICATIONS_V1.md#L129) | Conserver intégralement la règle V0 de concurrence : toutes les commandes reçues pendant une tentative sont ignorées définitivement. | A | — | P | [SC-10](#sc-10) | R17 · 1+34 |
| [RG-V1-050](SPECIFICATIONS_V1.md#L130) | Respecter les actions disponibles déclarées par Spotify ; ne pas annoncer Suivant/Précédent sans session admissible. | A | — | P | [SC-09](#sc-09) | R19 · 1+23 |
| [RG-V1-051](SPECIFICATIONS_V1.md#L131) | Supprimée après arbitrage : aucune priorité d'exécution. | R | — | X | — | Aucun test autonome. |
| [RG-V1-052](SPECIFICATIONS_V1.md#L132) | Préserver Play/Pause V0 en priorité sur l'intégration de Suivant/Précédent en cas de conflit technique. | A | — | P | [SC-03](#sc-03) [SC-10](#sc-10) [SC-31](#sc-31) | V51 · 1+234 / 1+34 / 4 |
| [RG-V1-053](SPECIFICATIONS_V1.md#L133) | Laisser Spotify interpréter Précédent, y compris retour au début du morceau ; aucun correctif ni second envoi automatique. | A | — | P | [SC-35](#sc-35) | V51 · 4 |
| [RG-V1-054](SPECIFICATIONS_V1.md#L134) | Envoi des commandes et publication des métadonnées indépendants. | A | — | P | [SC-12](#sc-12) [SC-16](#sc-16) | M16 · 1+23 / 1+3 |
| [RG-V1-055](SPECIFICATIONS_V1.md#L135) | Suivant/Précédent ne déclenchent jamais l'ouverture de Spotify. | A | — | P | [SC-09](#sc-09) [SC-08](#sc-08) | R14 · 1+23 / 1+23 |
| [RG-V1-056](SPECIFICATIONS_V1.md#L136) | Ne pas prolonger une tentative Suivant/Précédent dans l'attente de confirmation par métadonnées ou changement de piste. | A | — | P | [SC-09](#sc-09) | R13 · 1+23 |

### UC-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [UC-V1-001](SPECIFICATIONS_V1.md#L169) | Mise à jour V0 vers V1 → Nouveau nom et icône ; réglages, autorisations, comportement V0 conservés. | A | — | P | [SC-26](#sc-26) | V49 · 2+34 |
| [UC-V1-002](SPECIFICATIONS_V1.md#L170) | ON et session Spotify déjà active → Suivi des métadonnées même sans commande relayée ; aucune commande spontanée. | A | — | P | [SC-12](#sc-12) | M1 · 1+23 |
| [UC-V1-003](SPECIFICATIONS_V1.md#L171) | Changement de morceau, écran Garmin allumé ou éteint → Publication événementielle et cache du dernier trio ; rafraîchissement par Garmin natif. | A | — | P | [SC-12](#sc-12) [SC-36](#sc-36) | V39 · 1+23 / 4 |
| [UC-V1-004](SPECIFICATIONS_V1.md#L172) | Pause ou reprise Spotify → Métadonnées indépendantes de l'état de lecture ; pas d'effacement sur Pause seule. | A | — | P | [SC-12](#sc-12) | V39 · 1+23 |
| [UC-V1-005](SPECIFICATIONS_V1.md#L173) | Perte de session → Cache conservé et publié ; retour à l'état de secours selon V0. | A | — | P | [SC-08](#sc-08) [SC-17](#sc-17) | M20 · 1+23 / 3+14 |
| [UC-V1-006](SPECIFICATIONS_V1.md#L174) | OFF puis ON → OFF : pas de relais ni de suivi ; cache conservé. ON : rétablir suivi et publier données reçues ou cache. | A | — | P | [SC-17](#sc-17) [SC-21](#sc-21) | M7 · 3+14 / 3+12 |
| [UC-V1-007](SPECIFICATIONS_V1.md#L175) | Redémarrage → Cache restauré si disponible ; aucun lancement spontané. Reboot téléphone non bloquant pour le cache. | A | — | P | [SC-17](#sc-17) [SC-22](#sc-22) [SC-25](#sc-25) | M17 · 3+14 / 3+14 / 3+4 |
| [UC-V1-008](SPECIFICATIONS_V1.md#L176) | Suivant/Précédent en lecture ou pause → Envoi unique si action admissible ; Spotify décide du résultat. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [UC-V1-009](SPECIFICATIONS_V1.md#L177) | Suivant/Précédent sans session → Ignorer ; aucune ouverture Spotify. | A | — | P | [SC-09](#sc-09) | R14 · 1+23 |
| [UC-V1-010](SPECIFICATIONS_V1.md#L178) | Garmin pilote Spotify ou Canal+ directement → Chemin natif inchangé ; suivi Spotify seul autorisé si ON. | A | — | P | [SC-30](#sc-30) | V08 · 4 |
| [UC-V1-011](SPECIFICATIONS_V1.md#L179) | Commande concurrente → Ignorer quelle que soit sa nature. | A | — | P | [SC-10](#sc-10) | R17 · 1+34 |

### CL-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [CL-V1-001](SPECIFICATIONS_V1.md#L180) | Métadonnées partielles ou trois champs inconnus → Appliquer matrice §4.3 et remplacer le cache. | A | — | P | [SC-13](#sc-13) | M2 · 1+23 |
| [CL-V1-002](SPECIFICATIONS_V1.md#L181) | Cache illisible, absent ou données Android effacées → Repli Media Routeur si aucune donnée actuelle ; ne pas bloquer Play/Pause. | A | — | P | [SC-15](#sc-15) | F3 · 1+23 |
| [CL-V1-003](SPECIFICATIONS_V1.md#L182) | Plusieurs sessions Spotify ou accès impossible → Aucun choix arbitraire ; conserver cache ; appliquer erreurs V0. | A | — | P | [SC-07](#sc-07) [SC-12](#sc-12) [SC-16](#sc-16) | M3 · 1+23 / 1+23 / 1+3 |
| [CL-V1-004](SPECIFICATIONS_V1.md#L183) | Session remplacée / callback obsolète → Ne pas écraser les données courantes avec celles d'une ancienne session ; aucun envoi spontané. | A | — | P | [SC-08](#sc-08) [SC-16](#sc-16) | M4 · 1+23 / 1+3 |
| [CL-V1-005](SPECIFICATIONS_V1.md#L184) | Action Suivant/Précédent indisponible → Ne pas transmettre ; ne pas démarrer Spotify. | A | — | P | [SC-09](#sc-09) | R14 · 1+23 |
| [CL-V1-006](SPECIFICATIONS_V1.md#L185) | Précédent repositionne la lecture ou métadonnées identiques → Respecter Spotify ; aucun deuxième envoi ni attente de changement. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | R13 · 1+23 / 4 |
| [CL-V1-007](SPECIFICATIONS_V1.md#L186) | Échec de persistance/publication → Préserver Play/Pause ; ne pas présenter une écriture non réalisée comme acquise. Modalités de diagnostic à définir en conception. | A | — | P | [SC-16](#sc-16) [SC-41](#sc-41) | M10 · 1+3 / 1 |
| [CL-V1-008](SPECIFICATIONS_V1.md#L187) | Révocation d'autorisation → Règles V0 ; arrêter suivi non autorisé ; conserver cache. | A | — | P | [SC-20](#sc-20) [SC-17](#sc-17) | H13a · 2+34 / 3+14 |

### ENF-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [ENF-V1-001](SPECIFICATIONS_V1.md#L193) | Non-régression Play/Pause absolument bloquante ; respecter tous les critères V0 encore applicables. | A | Absolument bloquante | P | [SC-03](#sc-03) [SC-10](#sc-10) [SC-31](#sc-31) | V51 · 1+234 / 1+34 / 4 |
| [ENF-V1-002](SPECIFICATIONS_V1.md#L194) | Suivi événementiel uniquement ; aucun polling permanent, mécanisme de réveil Garmin ou duplication des transports natifs. | A | — | P | [SC-12](#sc-12) [SC-27](#sc-27) | M1 · 1+23 / I+23 |
| [ENF-V1-003](SPECIFICATIONS_V1.md#L195) | Cache minimal, local, cohérent ; aucune écriture redondante, historique, télémétrie, synchronisation ou journalisation de contenu. | A | — | P | [SC-14](#sc-14) [SC-27](#sc-27) | M21 · 1+3 / I+23 |
| [ENF-V1-004](SPECIFICATIONS_V1.md#L196) | Aucune nouvelle permission, dépendance inutile, service de maintien ou protocole propriétaire. | A | — | P | [SC-27](#sc-27) [SC-28](#sc-28) | APK · I+23 / I+12 |
| [ENF-V1-005](SPECIFICATIONS_V1.md#L197) | Minimiser CPU, mémoire, énergie et latence, sans seuil arbitraire ; ne pas fragiliser V0 pour les nouvelles fonctions. | A | — | P | [SC-37](#sc-37) | V47 · 4 |
| [ENF-V1-006](SPECIFICATIONS_V1.md#L198) | Interface V0 minimaliste conservée ; seuls nom et icône changent obligatoirement. | A | — | P | [SC-19](#sc-19) [SC-26](#sc-26) | H3 · 2+34 / 2+34 |
| [ENF-V1-007](SPECIFICATIONS_V1.md#L199) | Diagnostic local sans titre/artiste/durée ni contenu de notification ; distinguer envoi, résultat observable, échec et refus de concurrence. | A | — | P | [SC-27](#sc-27) | M10 · I+23 |
| [ENF-V1-008](SPECIFICATIONS_V1.md#L200) | Compatibilité OxygenOS 15 et fonctionnement indépendant d'Internet, dans les limites V0. | A | — | P | [SC-29](#sc-29) [SC-34](#sc-34) | H15 · 4 / 4 |

### CA-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [CA-V1-001](SPECIFICATIONS_V1.md#L225) | Nom exact dans lanceur et paramètres Android ; identité de mise à jour conservée, réglages et autorisations préservés. | A | B | P | [SC-26](#sc-26) | V49 · 2+34 |
| [CA-V1-002](SPECIFICATIONS_V1.md#L226) | Icône conforme à l'original validé et lisible dans le lanceur. | A | B | I | [SC-26](#sc-26) | V59 · 2+34 |
| [CA-V1-003](SPECIFICATIONS_V1.md#L227) | Garmin sélectionne le relais : titre/artiste/durée réellement affichés et actualisés lors du changement de piste. | A | A | P | [SC-36](#sc-36) | V39 · 4 |
| [CA-V1-004](SPECIFICATIONS_V1.md#L228) | Suivi Spotify ON même sans commande relayée ; bascule vers secours après perte de session : dernier trio reçu affiché. | A | A | P | [SC-12](#sc-12) [SC-36](#sc-36) [SC-17](#sc-17) | V46 · T-046 et T-041, à réunir sur la même chaîne. |
| [CA-V1-005](SPECIFICATIONS_V1.md#L229) | Changement de morceau écran Garmin éteint puis réveil : affichage actualisé par le fonctionnement natif. | A | A | Ø | [SC-36](#sc-36) | Pas de trace dédiée écran éteint → réveil. |
| [CA-V1-006](SPECIFICATIONS_V1.md#L230) | Vérifier les quatre combinaisons titre/artiste connus ou inconnus, chacune avec durée valide ou inconnue, et le remplacement du cache sans mélange. | A | B | P | [SC-13](#sc-13) [SC-41](#sc-41) | F2 · F2 couvre 8 relectures, M2 les textes, pas les 8 publications Android. |
| [CA-V1-007](SPECIFICATIONS_V1.md#L231) | Cache conservé après perte de session, OFF/ON, redémarrage du relais et mise à jour. | A | B | P | [SC-17](#sc-17) | V49 · T-040 à 046 et T-049, mise à jour candidate à prouver. |
| [CA-V1-008](SPECIFICATIONS_V1.md#L232) | Observer restauration du cache après reboot téléphone ; repli correct sinon. | A | I | P | [SC-17](#sc-17) [SC-25](#sc-25) | V40 · 3+14 / 3+4 |
| [CA-V1-009](SPECIFICATIONS_V1.md#L233) | Cache absent/corrompu : repli Media Routeur, artiste vide, durée absente ; Play/Pause préservés. | A | B | P | [SC-15](#sc-15) | F3 · 1+23 |
| [CA-V1-010](SPECIFICATIONS_V1.md#L234) | Suivant Garmin via relais, en lecture et pause : envoi unique à Spotify, comportement natif respecté. | A | B | P | [SC-09](#sc-09) [SC-35](#sc-35) | V51 · 1+23 / 4 |
| [CA-V1-011](SPECIFICATIONS_V1.md#L235) | Précédent Garmin via relais : envoi unique, y compris retour au début de piste ; aucun second envoi. | A | B | P | [SC-09](#sc-09) [SC-35](#sc-35) | V51 · Précédent réel et comptage exact à rapprocher. |
| [CA-V1-012](SPECIFICATIONS_V1.md#L236) | Suivant/Précédent sans session : aucun lancement, aucun envoi, pas d'action annoncée. | A | B | P | [SC-09](#sc-09) | R14 · 1+23 |
| [CA-V1-013](SPECIFICATIONS_V1.md#L237) | Action indisponible, session transitoire, ambiguïté ou perte de session : aucun choix arbitraire, lancement ou rejeu ; attente bornée si applicable. | A | A | P | [SC-04](#sc-04) [SC-07](#sc-07) [SC-08](#sc-08) [SC-09](#sc-09) | R16 · 1+23 / 1+23 / 1+23 / 1+23 |
| [CA-V1-014](SPECIFICATIONS_V1.md#L238) | Toutes les commandes concurrentes ignorées ; aucune file ni préemption ; commande admissible suivante traitée après fin. | A | B | P | [SC-10](#sc-10) [SC-11](#sc-11) | R17 · R17 limité à la disponibilité, R18 et R21 partiels. |
| [CA-V1-015](SPECIFICATIONS_V1.md#L239) | Suivant/Précédent ne restent pas bloqués en attente de changement de métadonnées ; aucune commande générée par métadonnées. | A | B | P | [SC-09](#sc-09) [SC-12](#sc-12) [SC-16](#sc-16) | R13 · 1+23 / 1+23 / 1+3 |
| [CA-V1-016](SPECIFICATIONS_V1.md#L240) | Non-régression Play/Pause V0 : démarrage à froid, session présente, téléphone verrouillé, état associé, délais bornés, OFF/ON ; exception Pause conservée (validation différée V0). | A | B / D selon V0 | P | [SC-01](#sc-01) [SC-02](#sc-02) [SC-03](#sc-03) [SC-06](#sc-06) [SC-18](#sc-18) [SC-31](#sc-31) | V51 · D uniquement pour la validation historique T-015. |
| [CA-V1-017](SPECIFICATIONS_V1.md#L241) | Pilotage natif Spotify/Canal+, casque, volume et connexions inchangés par rapport à OFF ; aucun forçage de sélection. Essais spécifiques Canal+ dispensés uniquement en V1. | A | B | P | [SC-30](#sc-30) [SC-32](#sc-32) [SC-33](#sc-33) | H7 · Canal+ à conserver en V1.5. |
| [CA-V1-018](SPECIFICATIONS_V1.md#L242) | Aucun polling, nouvelle permission, historique, contenu journalisé ou synchronisation distante ; vérifier cohérence et écriture sur changement seulement. | A | B | P | [SC-14](#sc-14) [SC-27](#sc-27) | M21 · 1+3 / I+23 |
| [CA-V1-019](SPECIFICATIONS_V1.md#L243) | Observation indicative CPU/mémoire/batterie et latence, comparaison V0 si possible ; aucun seuil imposé. | A | I | P | [SC-37](#sc-37) | V47 · 4 |
| [CA-V1-020](SPECIFICATIONS_V1.md#L244) | Aucun lancement Spotify dû au suivi, à l'activation, à la restauration ou à l'ouverture de l'interface. | A | B | P | [SC-22](#sc-22) | R9 · 3+14 |

### FAI-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [FAI-V1-001](SPECIFICATIONS_V1.md#L254) | Libellé et icône → Nom et identité de mise à jour éprouvés sur T-049/T-050ter ; original retrouvé et préservé. Icône V1.0 acceptée provisoirement pour usage, rognage excessif à réexaminer ; CA-V1-002 à confirmer en recette. | A | — | P | [SC-26](#sc-26) | V59 · 2+34 |
| [FAI-V1-002](SPECIFICATIONS_V1.md#L255) | Métadonnées Android → API publiques disponibles : lecture, callback et publication. Facultative ; affichage et progression natifs observés sur T-039 avec V1-02bis ; recette complète restante. | A | Facultative | P | [SC-12](#sc-12) [SC-36](#sc-36) | V39 · 1+23 / 4 |
| [FAI-V1-003](SPECIFICATIONS_V1.md#L256) | Suivi dès session unique ON → Facultative ; suivi indépendant démontré sur T-046, cycle de vie observé sur T-041 à T-045 ; recette complète restante. | A | Facultative | P | [SC-12](#sc-12) | V46 · 1+23 |
| [FAI-V1-004](SPECIFICATIONS_V1.md#L257) | Cache minimal → Faisabilité démontrée sur T-040 à T-046 : création, actualisation et restauration après perte de session, OFF/ON, arrêt du processus, réinstallation identique et reboot. Cas limites couverts par tests JVM selon le rapport V1-03 ; véritable montée de version V1-03 vers V1-04 démontrée sur T-049 (SHA-256 du cache identique) ; mise à jour vers V1.0 à documenter en recette. | A | — | P | [SC-14](#sc-14) [SC-17](#sc-17) | V40 · 1+3 / 3+14 |
| [FAI-V1-005](SPECIFICATIONS_V1.md#L258) | Suivant/Précédent → Faisabilité démontrée sur le périmètre testé (T-025 à T-035, T-038 et T-039) ; recette finale restante. | A | — | P | [SC-09](#sc-09) [SC-35](#sc-35) | V25 · 1+23 / 4 |
| [FAI-V1-006](SPECIFICATIONS_V1.md#L259) | Non-régression et concurrence → Absolument bloquante ; résultats favorables des prototypes, notamment T-048 (six commandes via le relais) ; T-051 également favorable (six commandes via le relais V1-04ter) ; concurrence non rééprouvée matériellement sur V1-03 et suivants, recette finale restante. Vérifier intégration sans modifier chemins Play/Pause ni état associé ; aucun couplage aux métadonnées. | A | Absolument bloquante | P | [SC-01](#sc-01) [SC-03](#sc-03) [SC-10](#sc-10) [SC-31](#sc-31) [SC-35](#sc-35) | V51 · 3+14 / 1+234 / 1+34 / 4 / 4 |
| [FAI-V1-007](SPECIFICATIONS_V1.md#L260) | Ressources → T-047 : mémoire observée, CPU partiellement documenté (même fenêtre pour les deux captures), énergie non mesurée ; indicatif, voir §12. | A | Indicatif | P | [SC-37](#sc-37) | V47 · 4 |

### OBS-V1 · V1

| Source | Disposition et résultat attendu | Portée | Classe | Hist. | Scénarios | Appui · niveaux ou réserve |
|---|---|---|---|---|---|---|
| [OBS-V1-001](SPECIFICATIONS_V1.md#L289) | T-041 : après disparition de Spotify, titre/artiste/durée conservés, mais position de secours inconnue (`-1` au lieu de 5 693 ms). L’utilisateur accepte ce comportement pour V1 et demande de le tracer pour un correctif futur. → Étudier la conservation de la dernière position connue et la restauration visuelle de la progression. → Évolution future, hors V1, non bloquante. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-002](SPECIFICATIONS_V1.md#L290) | T-039 : léger délai de synchronisation Garmin lors des changements d’état, notamment au lancement Spotify ; délai accepté par l’utilisateur. T-048 : démarrage à froid mesuré à 5 428 ms contre 9 763 ms sur T-039, sans comparaison contrôlée. → Réexaminer la latence uniquement si l’usage le justifie ; distinguer délai Spotify, relais et affichage Garmin. → Observation acceptée ; aucune optimisation V1 demandée. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-003](SPECIFICATIONS_V1.md#L291) | T-047 : PSS 15 761 / 19 996 Kio en lecture / après arrêt Spotify ; mêmes fenêtres CPU de 23,77 s dans les deux captures, relais non reporté. Consommation énergétique non mesurée. → Si nécessaire, mesurer CPU sur fenêtres distinctes, mémoire et énergie sur durée représentative, avec référence comparable. → Limite de mesure indicative ; aucune optimisation préventive. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-004](SPECIFICATIONS_V1.md#L292) | T-042 : avertissement système `error unlinking to binder death` lors de la destruction de session ; aucun effet fonctionnel constaté. → Surveiller une éventuelle répétition associée à un défaut réel ; investiguer seulement si justifié. → Observation technique, pas de régression démontrée. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-005](SPECIFICATIONS_V1.md#L293) | T-050 à T-054 et retour V1.0 : emprises 50, 58, 72 puis 108 dp ; bordures ou taille insuffisante sur les prototypes ; V1.0 sans retrait dans la couche, recadrage source 1024 px, rognage excessif selon l’utilisateur mais meilleur résultat obtenu. → Rechercher un juste milieu entre 72 et 108 dp, par exemple 84, 90 ou 96 dp ; comparer sur le lanceur réel, sans bordure noire ni fond ajouté, privilégier la taille du personnage sans sacrifier excessivement le casque et le décor. → V1.0 conservée en usage ; ajustement différé, CA-V1-002 à confirmer lors de la reprise de recette. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-006](SPECIFICATIONS_V1.md#L294) | T-055 : DISPLAY_ICON (bitmap statique 128 px) n’a pas changé l’icône visible de la Fenix E. Expérience retirée de V1.0 ; aucun dump T-055 fourni pour confirmer la publication effective côté Android. → Pistes documentaires §12.4, à étudier seulement sur décision ultérieure. → Résultat visuel négatif, non bloquant ; aucune impossibilité générale démontrée. | O | — | X | — | Aucun test autonome. |
| [OBS-V1-007](SPECIFICATIONS_V1.md#L295) | Utilisateur décide d’utiliser V1.0 quelques jours en conditions réelles avant de reprendre la recette. → Relever uniquement les anomalies et contextes utiles, puis reprendre les critères restants ; revoir les tests automatisés si une régression V0 apparaît. → Recette suspendue, pas de validation définitive ni de nouveau prototype demandé. | O | — | X | — | Aucun test autonome. |

## 7. Tables sans identifiant et contraintes de prose

Les quatre tables et leurs 26 lignes suivantes détaillent les mêmes dispositions. La référence V0/V1 et le numéro de ligne servent de localisateurs, sans nouvel identifiant normatif. Les lignes sont applicables avec preuve partielle sur l’ensemble de leurs cellules. Pour une branche en particulier, respecter le statut de la disposition au §6. La V1 étend la table V0. Pour les commandes concurrentes, SC-10 décompose les phases où une tentative est réellement active. La ligne « Aucune » suppose les prérequis et capacités réunis.

| Sources et rattachements | Contraintes à interpréter avec la matrice |
|---|---|
| V0 §§2–3, 7.1, 8 et 8.1 · SC-19 à 22, 29 à 33 | Laisser la sélection à Garmin. Pas d’interception globale, aucune exigence de filtrage technique par origine. Spotify installé, accès notifications réservé aux sessions, superposition autorisée sans fenêtre créée, verrouillage des récents expliqué manuellement. Aucun contrôle automatique de ce verrouillage exigé. L’absence de session seule est normale. OFF possible depuis tout état ON. Couleurs illustratives, pas de teinte imposée. |
| V0 §§8.2, 10, 11 et V1 §§2, 7 · SC-19, 27, 28, 37 | Cible configurable, Scan, arrêt, autres commandes hors quatre, alertes et écran de logs obligatoire hors périmètre. Aucun nouveau watchdog, pilotage Bluetooth, transport Garmin propriétaire, Connect IQ, maintien en vie disproportionné, collecte, permission supplémentaire ou polling. Pas de seuil arbitraire. |
| V1 §§4.1–4.3 et 12 · SC-12 à 17, 26, 36, 41 | Le constat initial d’original non confirmé est dépassé par V1 §11 et le build. Respecter l’original, distinguer lisibilité et conformité. Durée strictement positive en ms, instantané unique, pas de position, vitesse, état ou token persisté. Aucun calcul périodique ni repositionnement. Progression native facultative, hors cache. Aucune obligation d’illustration ni d’icône Garmin. |
| V1 §§4.4, 5, 9 · SC-03 à 11 et 35 | Disparition pendant une tentative sans transfert ni rejeu. Aucun lancement dû aux sauts, pas d’attente d’un titre, Précédent peut revenir au début. Envoi, exécution et confirmation sont distincts. Aucune déduction d’exécution à partir du seul changement de titre. |
| V0 §12 et V1 §§10–12 · SC-24, 31, 35 à 38 | Les premiers POC motivent les décisions. T-019bis et T-020/bis ne sont pas déclarés réussis. T-052, T-053, T-057 et T-058 du parcours V1 restent non acquis. Les homonymes T-052 à T-055 de V1.5 désignent le smoke, Robolectric, l’intégration et le POC N3, jamais les essais visuels ou matériels V1. Les pistes de V1 §12.4 restent hors périmètre. |

### V0 §7.1 · Play / Pause

| Source | Situation | Sorties dans l’ordre des colonnes source | Familles |
|---|---|---|---|
| [V0 L191](SPECIFICATIONS.md#L191) | ON, session Spotify exploitable | Play une fois / Pause une fois | SC-03 |
| [V0 L192](SPECIFICATIONS.md#L192) | ON, absence de session confirmée | Ouvrir Spotify si nécessaire, attendre, Play une fois / Même parcours, exception validée | SC-01 SC-02 |
| [V0 L193](SPECIFICATIONS.md#L193) | ON, session présente transitoire | Attendre disponibilité pour Play / Attendre disponibilité pour Pause, sans conversion | SC-04 |
| [V0 L194](SPECIFICATIONS.md#L194) | Accès impossible / ambiguïté | Aucun choix arbitraire ; échec constaté / Idem, sans conversion | SC-07 |
| [V0 L195](SPECIFICATIONS.md#L195) | Tentative en cours | Ignorer / Ignorer | SC-10 |
| [V0 L196](SPECIFICATIONS.md#L196) | OFF | Natif, pas de relais / Natif, pas de relais | SC-18 SC-30 |
| [V0 L197](SPECIFICATIONS.md#L197) | Lecteur réel sélectionné directement | Natif / Natif | SC-30 |

### V1 §4.3 · Titre / artiste / durée

| Source | Situation | Sorties dans l’ordre des colonnes source | Familles |
|---|---|---|---|
| [V1 L106](SPECIFICATIONS_V1.md#L106) | Titre et artiste connus | Titre reçu / Artiste reçu / Durée valide reçue, sinon absente | SC-13 SC-41 |
| [V1 L107](SPECIFICATIONS_V1.md#L107) | Titre seul connu parmi les textes | Titre reçu / Artiste inconnu / Durée valide reçue, sinon absente | SC-13 SC-41 |
| [V1 L108](SPECIFICATIONS_V1.md#L108) | Artiste seul connu parmi les textes | Titre inconnu / Artiste reçu / Durée valide reçue, sinon absente | SC-13 SC-41 |
| [V1 L109](SPECIFICATIONS_V1.md#L109) | Titre et artiste inconnus | Titre inconnu / Artiste inconnu / Durée valide reçue, sinon absente | SC-13 SC-41 |
| [V1 L110](SPECIFICATIONS_V1.md#L110) | Aucun nouveau trio, cache disponible | Titre du cache / Artiste du cache / Durée du cache si valide | SC-14 SC-17 |
| [V1 L111](SPECIFICATIONS_V1.md#L111) | Aucun trio reçu ni cache exploitable | Media Routeur / Vide / Absente | SC-15 |

### V1 §5 · Play / Pause / Suivant / Précédent

| Source | Situation | Sorties dans l’ordre des colonnes source | Familles |
|---|---|---|---|
| [V1 L144](SPECIFICATIONS_V1.md#L144) | Session unique exploitable, action disponible | Play / Pause / Suivant / Précédent | SC-03 SC-09 |
| [V1 L145](SPECIFICATIONS_V1.md#L145) | Absence de session confirmée | Démarrage + Play / Démarrage + Play (exception V0) / Ignorer / Ignorer | SC-01 SC-02 SC-09 |
| [V1 L146](SPECIFICATIONS_V1.md#L146) | Session présente transitoire | Attendre (borné) / Attendre (borné), sans conversion / Attendre (borné) / Attendre (borné) | SC-04 SC-09 |
| [V1 L147](SPECIFICATIONS_V1.md#L147) | Action non disponible | Règles V0 / Règles V0 / Ignorer / Ignorer | SC-04 SC-09 |
| [V1 L148](SPECIFICATIONS_V1.md#L148) | Accès impossible / ambiguïté | Échec / Échec / Échec / Échec | SC-07 |
| [V1 L149](SPECIFICATIONS_V1.md#L149) | Tentative en cours | Ignorer / Ignorer / Ignorer / Ignorer | SC-10 |
| [V1 L150](SPECIFICATIONS_V1.md#L150) | OFF | Natif / Natif / Natif / Natif | SC-18 SC-30 |
| [V1 L151](SPECIFICATIONS_V1.md#L151) | Lecteur réel directement sélectionné | Natif / Natif / Natif / Natif | SC-30 |

### V1 §5 · Commande entrante Play / Pause / Suivant / Précédent

| Source | Situation | Sorties dans l’ordre des colonnes source | Familles |
|---|---|---|---|
| [V1 L157](SPECIFICATIONS_V1.md#L157) | Aucune | Traiter / Traiter / Traiter / Traiter | SC-03 SC-09 |
| [V1 L158](SPECIFICATIONS_V1.md#L158) | Play | Ignorer / Ignorer / Ignorer / Ignorer | SC-10 |
| [V1 L159](SPECIFICATIONS_V1.md#L159) | Pause | Ignorer / Ignorer / Ignorer / Ignorer | SC-10 |
| [V1 L160](SPECIFICATIONS_V1.md#L160) | Suivant | Ignorer / Ignorer / Ignorer / Ignorer | SC-10 |
| [V1 L161](SPECIFICATIONS_V1.md#L161) | Précédent | Ignorer / Ignorer / Ignorer / Ignorer | SC-10 |

## 8. Ordre validé et arbitrages

**Décisions utilisateur applicables au [plan de tests](TEST_PLAN.md).**

| Arbitrage | Décision validée |
|---|---|
| ARB-MAT-001 | Inventaire des 364 dispositions (§6) et compléments du §7. |
| ARB-MAT-002 | Catalogue des 42 familles SC (§3). |
| ARB-MAT-003 | Répartition N1 à N4 et inspections validée. Justifier tout ajustement par la propriété et le niveau de preuve requis. |
| ARB-MAT-007 | T-015 automatisé à prévoir en N1 et N3. Observation physique opportuniste dans MAT-A, sans campagne dédiée. |
| ARB-MAT-010 | Simple contrôle visuel de non-régression de l’icône dans MAT-C. CA-V1-002 demeure bloquant. |
| ARB-MAT-012 | Suivre la couverture du code sans imposer de seuil numérique. |

### Ordre de construction validé dans son principe

| Ordre et coût relatif | Prérequis et familles | Preuve recherchée avant de poursuivre |
|---|---|---|
| 1 · Faible à moyen | Figer le témoin V1.0, conserver SC-41 et 42, compléter SC-01 à 11 en N1 et SC-27/28 par inspection. | Protéger Play/Pause, exclusivité d’une tentative et motifs de fin. Distinguer action non proposée et refus. Aucun changement de thread ou d’API décidé. |
| 2 · Moyen | Avec les doubles déterministes, compléter SC-12 à 16, 18 à 21, 26 et 39 en N1/N2 selon la propriété. | Garantir le trio, l’état ON/OFF et le rendu. Séparer assertions d’interface, intentions de réglage et transitions système. Limiter les Shadows à leurs observations réelles. |
| 3 · Élevé | Avant toute preuve métier N3, qualifier SC-38 et le journal SC-11 sur banc isolé. Puis SC-01 à 10. | Vérifier indépendance par ordre et démarrages distincts, reprise après incident, comptage avant/après, expirations et silence tardif. Conserver la séparation des processus et la vérification d’identité. |
| 4 · Moyen à élevé | Étendre aux frontières restantes SC-12 à 26 et 39 selon le niveau requis, en particulier persistance, révocations et reprise. | Diagnostiquer les écarts entre modèle, service, stockage et état publié. Prioriser les B, sans supprimer A ou I. Une injection fiable des erreurs de stockage ou d’envoi peut exiger une étude de testabilité. |
| 5 · Élevé en temps humain | Préparer les parcours N4 et les compléments des autres familles. Appliquer les regroupements MAT-A à MAT-F. Autorisation matérielle distincte avant exécution. | Préserver le témoin OFF, la sélection native et l’effet perceptible. Établir la non-régression physique Play/Pause et FAI-V1-006. L’intégration technique ne dispense pas de la recette finale. |

Le détail des lots reste proposé et leur exécution demande une instruction distincte. Suivre les jalons cumulatifs de la stratégie, corriger dans le périmètre approuvé et arrêter la progression au premier échec obligatoire. Aucune dépendance ou modification produit n’est justifiée à ce stade. Si l’observation publique est insuffisante, documenter d’abord le cas inaccessible et le coût d’une alternative. Soumettre toute modification du produit, tout nouvel outil ou dépendance et toute adaptation de compatibilité à étude et validation.

### Parcours physiques mutualisés

**ARB-MAT-008 définitivement validé.** MAT-F réunit SC-32 et SC-33 dans un seul parcours manuel N4 court et représentatif. La priorité d’exécution basse et l’effort limité laissent intactes les exigences de non-régression Bluetooth. CA-003 reste bloquant. Une preuve absente ou non concluante empêche la validation finale. Chaque famille conserve son verdict et ses preuves.

**MAT-A à MAT-F sont validés.** La mutualisation et le maintien des obligations N4 sont validés. ARB-MAT-009 conserve Canal+ comme contrôle d’effet de bord.

| Parcours | Familles N4 | Propriétés à corroborer ensemble |
|---|---|---|
| MAT-A · Spotify, relais et Fenix E | SC-01, SC-02, SC-03, SC-10, SC-17, SC-22, SC-29, SC-35, SC-36 | Parcours court de référence détaillé ci-dessous. Conserver une concurrence représentative et identifier à part la branche T-015 si une vraie Pause sans session est obtenue. |
| MAT-B · Sources natives | SC-29, SC-30 | Même configuration Garmin seule, référence OFF puis ON, commandes natives et volume. Comparer Spotify et Canal+ selon ARB-MAT-009. |
| MAT-C · Configuration et cycle de vie | SC-17, SC-19, SC-20, SC-22, SC-23, SC-24, SC-25, SC-26 | Regrouper identité, icône, réglages, droits, perte de service, reprise, redémarrage ON/OFF et migration autorisée. Réutiliser le témoin de cache quand compatible. Conserver des états de départ distincts pour installation propre et mise à jour. |
| MAT-D · Usage réel et ressources | SC-01, SC-03, SC-31, SC-37 | Mutualiser lancement, latence, veille naturelle, verrouillage et usage prolongé. Séparer la période sans USB des mesures instrumentées pour ne pas altérer l’observation. |
| MAT-E · Client hors connexion et incidents | SC-23, SC-34, SC-40 | Avec contenu local, regrouper les observations réseau et client. Distinguer une erreur interne effective, la mise à jour du client et le fonctionnement hors connexion. Un incident absent reste non évalué. |
| MAT-F · Casque et coexistence (validé) | SC-32, SC-33 | À conditions comparables, établir le témoin OFF puis répéter en ON. Contrôler Play/Pause et le volume par leur effet audible, la reconnexion automatique après déconnexion et la coexistence casque–Garmin sans interférence. |

**MAT-A, seul parcours court dédié au trio.** Avec Spotify réel et le relais sélectionné, lancer la lecture, identifier le trio témoin, changer de piste, observer la mise à jour sur la montre après réveil, puis mettre en pause. Corroborer le son et l’état à chaque transition utile. Après perte confirmée de session, contrôler la conservation du dernier trio et le retour au secours. Regrouper OFF, ON et reprise explicite, sans lancement spontané. Si la session ne disparaît pas ou si Garmin change de source, indiquer les propriétés non observées. Ne pas forcer une sélection ni transformer une attente indéterminée en condition du parcours court.

Les transitions physiques complémentaires de MAT-C restent nécessaires pour le redémarrage et la migration. Les combinaisons de textes et durées, erreurs, cache corrompu, événements tardifs et frontières Android accessibles restent à couvrir exhaustivement en N1 à N3 (SC-12 à 17 et SC-41). Ne pas répéter à la main les variantes déjà suffisamment démontrées. Même principe pour les capacités SC-09 et les couples de concurrence SC-10. Aucun retrait d’obligation physique sans justification et validation explicite.

**MAT-B, deux constats séparés.** Relever le lecteur choisi par Garmin avant chaque geste. Si Canal+ est choisi, comparer le comportement natif, les destinataires et l’effet audible ou visible entre OFF et ON. Si Garmin choisit une autre source, consigner ce choix et laisser le trajet direct Canal+ inconclusif. Rechercher un détournement ou un effet de bord attribuable au relais à conditions comparables. L’absence de sélection de Canal+ seule ne constitue pas un échec produit.

**MAT-F, limite des vérifications.** Réutiliser les observations de la montre seule et du casque seul lors de leur mise en service commune. Consigner les écarts OFF/ON par famille. Aucune campagne exhaustive dédiée au casque. Approfondir uniquement en cas d’anomalie.

### Preuves préalables à la dette

| Registre | Familles et preuves à réunir avant arbitrage |
|---|---|
| ARCH-001 | SC-19, 20, 21, 25. Assemblage, reprise de l’écran, ordre de reconnexion et rejet d’une ancienne instance. |
| ARCH-002 | SC-08, 12, 17, 21, 22. Ordre activation, publication, suivi et libération sans événement parasite. |
| ARCH-003 | SC-13, 15, 19, 39. Distinguer motif UI, fait opérationnel et marqueur persistant, y compris au retour des réglages. |
| ARCH-004 | SC-04, 07, 08, 12. Sélection des deux adaptateurs et indépendance des flux pendant ambiguïté et remplacement. |
| ARCH-005 | SC-05, 06, 10, 11, 42. Comparer ordre logique, réentrance et retards Android sans changer le modèle d’exécution. |
| ARCH-006 | SC-18, 21, 25. Échecs et absence d’acquittement, cohérence mémoire/disque et reprise sans ON fictif. |
| ARCH-007 | SC-03, 04, 08, 09. Caractériser les deux lectures, variations entre lectures, coût et chemins d’erreur avant toute suppression. |
| ARCH-008 | SC-01 à 40 selon la frontière. Croiser preuves de composition, Binder, rendu, isolation et matériel avec les lacunes restantes. Aucun POC ne clôt cette observation. |

**Modalités techniques à préciser dans le plan.** Préciser les possibilités de provoquer des pannes sans toucher au produit, les fenêtres par propriété, les répétitions et la collecte à conserver. Ne pas présumer d’un accord pour connecter le téléphone. La compatibilité de la référence évolutive reste bloquante. Les écarts limités à un autre environnement Android sont documentés et soumis à arbitrage sans masquer une régression démontrée.

**Traçabilité des campagnes.** Conserver chaque identifiant avec sa campagne, sa version, son environnement et son commit lorsqu’il est connu. Avant toute attribution, rechercher le numéro dans les traces, rapports, scripts et historiques de campagnes, y compris les variantes. En cas de doute, réserver la décision et ne créer aucun fichier. Appliquer [la convention commune](../PROJECT_INSTRUCTIONS.md#résultats-de-tests) `testXXX_[variante_]type.txt`, soit `testXXX_type.txt` sans variante. Ne jamais renommer ni écraser les preuves historiques. Aucun numéro attribué ici.

**Maintenance.** Conserver les clés SC même si une famille est scindée. Ajouter les nouveaux tests et leurs assertions dans l’index, reporter les clés dans chaque sens, dater les preuves et recalculer les effectifs par ID unique. En cas de régression, conserver la preuve d’échec avant correction et appliquer la procédure AGENTS. Les huit éléments ARCH demeurent ouverts. Après construction et validation des suites définitives seulement, traiter la dette sur approbation, puis rejouer exhaustivement N1 à N4 sur la candidate. La validation utilisateur précède tout tag final.

**Historique de validation de la matrice avant le lot 1.** Révision documentaire ciblée. Aucun changement de code pour N1, aucune interaction modifiée ni passage de jalon N2, aucune évolution fonctionnelle ou Android pour N3, aucune candidate ni intervention autorisée sur matériel pour N4. Zéro test ajouté, modifié ou exécuté. Couverture de code non remesurée. La validation ultérieure du plan ouvre le seul lot 1. Les bilans des jalons N1 et N2 figurent au §2.
