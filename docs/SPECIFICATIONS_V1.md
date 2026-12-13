# SPECIFICATIONS V1 — Media Routeur

- Version applicative : V1
- Révision documentaire : 1.3
- Date : 8 décembre 2026
- Statut : spécifications fonctionnelles consolidées ; prototypage clos, V1.0 applicative construite et utilisée en observation ; recette formelle suspendue, validation définitive non acquise. Observations futures consignées au §12.
- Référentiel hérité : `SPECIFICATIONS.md`, révision 2.0, produit V0 (nom cible convenu : `SPECIFICATIONS_V0.md`).

## 1. Objet et conventions

Ce document spécifie les évolutions V1 et s'applique conjointement au référentiel V0. Toutes les exigences, décisions, limites acceptées et critères V0 restent applicables sauf modification explicite ci-dessous. En cas de divergence, les dispositions V1 explicitement modifiées prévalent. Les identifiants V0 ne sont pas renumérotés ; les nouveaux identifiants portent le suffixe de version `-V1-`. La version documentaire est indépendante de la version applicative.

Conserver un fichier de spécifications par version applicative. Le renommage du référentiel V0 et la mise à jour de ses références sont des opérations distinctes ; le présent document ne les réalise pas. Respecter `PROJECT_INSTRUCTIONS.md` : simplicité, maintenabilité, APIs publiques documentées, dépendances strictement nécessaires, Maven pour la gestion des packages lorsqu'elle est nécessaire, validation de faisabilité avant implémentation. Ce document n'est ni une conception détaillée ni une autorisation de développer.

## 2. Objectifs et périmètre

| ID | Évolution | Objectif |
|---|---|---|
| EVO-V1-001 | Libellé | Media Routeur |
| EVO-V1-002 | Icône | Intégrer le graphisme validé |
| EVO-V1-003 | Métadonnées | Publier titre, artiste et durée totale Spotify vers le lecteur natif Garmin |
| EVO-V1-004 | Cache | Dernier trio reçu, y compris valeurs inconnues |
| EVO-V1-005 | Suivant | Relayer la commande native Spotify |
| EVO-V1-006 | Précédent | Relayer la commande native Spotify |

Priorité absolue de produit : préserver le fonctionnement Play/Pause V0. Cette priorité n'est PAS une priorité d'exécution ou de préemption. Spotify reste la cible fixe ; environnement impératif inchangé : OnePlus Nord CE 3 Lite 5G, OxygenOS 15/API 35, Garmin Fenix E, Garmin Connect, Spotify. Casque Bluetooth pour la non-régression ; essais spécifiques Canal+ dispensés uniquement en V1, sans supprimer l’exigence générale de pilotage natif.

Hors périmètre : cible configurable, Scan, notifications de panne/relance, nouveaux mécanismes de maintien en vie, interception globale, toggle distinct, arrêt, autres commandes secondaires, gestion Bluetooth, protocole Garmin spécifique, application Connect IQ, illustrations d'album ou autres métadonnées hors trio, historique, télémétrie, refonte de l'interface et nouvelles permissions. Les évolutions ne doivent pas imposer de sélection de source à Garmin.

## 3. Exigences fonctionnelles

| ID | Exigence |
|---|---|
| EF-V1-001 | Afficher le libellé exact `Media Routeur`, sans modifier le package ni les identifiants techniques. |
| EF-V1-002 | Intégrer l'icône validée, adaptée aux formats Android sans altération graphique. |
| EF-V1-003 | Suivre titre/artiste/durée Spotify dès qu'une session active unique est disponible et que le relais est ON, indépendamment de l'utilisation du relais. |
| EF-V1-004 | Publier le dernier trio reçu, signaler chaque champ inconnu, utiliser le cache en l'absence de nouvelles données et le titre de secours en l'absence de cache. |
| EF-V1-005 | Conserver localement un seul trio, y compris entièrement inconnu, après disparition de session, OFF/ON, redémarrage du relais et mise à jour. Persistance après reboot téléphone souhaitable, non bloquante. |
| EF-V1-006 | Relayer Suivant si admissible, sans démarrer Spotify. |
| EF-V1-007 | Relayer Précédent si admissible, sans démarrer Spotify ; laisser Spotify décider du résultat. |
| EF-V1-008 | Conserver intégralement Play/Pause V0, y compris conversion Pause vers Play si absence de session confirmée. |
| EF-V1-009 | Ignorer toutes les commandes concurrentes durant une tentative, sans priorité d'exécution, file, annulation au profit d'une autre commande ou rejeu. |
| EF-V1-010 | Séparer traitement des commandes, suivi des métadonnées et association d'état de lecture V0. |

## 4. Règles de gestion consolidées

### 4.1 Libellé et icône

| ID | Règle |
|---|---|
| RG-V1-001 | Libellé exact : `Media Routeur`. |
| RG-V1-002 | Respect des deux majuscules et de l'espace. |
| RG-V1-003 | Libellé cohérent dans l'interface et les écrans Android concernés. |
| RG-V1-004 | Aucun changement de package ni d'identifiant technique. |
| RG-V1-005 | Mise à jour V0 vers V1 : conserver réglages et autorisations ; préserver l'identité de mise à jour et la signature compatible. |
| RG-V1-006 | `Media Routeur` est le titre de secours publié lorsqu'aucun trio Spotify n'a été reçu ou restauré. |
| RG-V1-007 | Les métadonnées reçues remplacent le titre de secours. Un trio entièrement inconnu constitue aussi un trio reçu. |
| RG-V1-008 | Utiliser exclusivement l'image de référence validée. |
| RG-V1-009 | Conserver le graphisme original. |
| RG-V1-010 | Autoriser les adaptations techniques nécessaires aux formats d'icône Android. |
| RG-V1-011 | Garantir la lisibilité dans le lanceur. |
| RG-V1-012 | Ne pas modifier le fichier source. |

Ressource originale : bibliothèque ChatGPT, `/Poulpette/Chibi poulpe musicienne aux cheveux turquoise.png` (PNG, 1 924 135 octets, présence vérifiée par inventaire de bibliothèque). Copie dans le dépôt de développement autorisée par l'utilisateur, mais non confirmée. Aucun chemin local Codex attesté. Récupérer l'original avant intégration ; ne pas régénérer l'image. Le choix du chemin de ressource et des formats dérivés appartient à la conception.

### 4.2 Métadonnées

| ID | Règle |
|---|---|
| RG-V1-013 | Spotify est l'unique source des métadonnées musicales. |
| RG-V1-014 | Seuls le titre, l’artiste et la durée totale sont exploités. |
| RG-V1-015 | Lire les métadonnées dès identification d'une session Spotify active unique suivie. |
| RG-V1-016 | Actualiser à chaque changement signalé par Spotify. |
| RG-V1-017 | Publier indépendamment de PLAYING/PAUSED. |
| RG-V1-018 | Ne générer aucune commande sur actualisation des métadonnées. |
| RG-V1-019 | Préserver transport, rafraîchissement et affichage natifs Garmin ; aucun traitement au réveil de l'écran. |
| RG-V1-020 | Ne pas journaliser ni transmettre à un service externe les métadonnées. La publication locale destinée à Garmin est le seul usage fonctionnel prévu avec le cache. |
| RG-V1-021 | Aucune nouvelle autorisation ni connexion Internet propre au relais. |
| RG-V1-022 | Suivre la session active unique dès que le relais est ON, même si Garmin pilote Spotify directement. |
| RG-V1-023 | Suivi indépendant du passage d'une commande par le relais. |
| RG-V1-024 | Ne modifier ni la sélection native ni les règles V0 d'association et de publication d'état de lecture. |

### 4.3 Cache

| ID | Règle |
|---|---|
| RG-V1-025 | Persister localement un seul trio titre/artiste/durée. |
| RG-V1-026 | Le dernier trio reçu remplace le précédent s'il diffère, même entièrement inconnu. |
| RG-V1-027 | Pas d'écriture persistante si le trio est inchangé. |
| RG-V1-028 | Enregistrement cohérent des trois champs ; aucun mélange entre trios. |
| RG-V1-029 | Conserver le cache lors de la disparition de session. |
| RG-V1-030 | Conservation après redémarrage de Media Routeur obligatoire ; après reboot téléphone souhaitable, non bloquante. Aucun dispositif disproportionné pour le reboot. |
| RG-V1-031 | Conserver le cache lors de OFF puis ON. |
| RG-V1-032 | Conserver le cache lors de mise à jour. |
| RG-V1-033 | Ne jamais utiliser le cache pour déterminer l'état de lecture, la cible ou une commande. |
| RG-V1-034 | Sans cache ni trio reçu, publier `Media Routeur`, artiste vide, durée absente. |
| RG-V1-035 | Aucun historique, expiration automatique ou synchronisation distante. |
| RG-V1-036 | Aucun bouton d'effacement du cache. |
| RG-V1-037 | Tout trio reçu est admissible, y compris trois champs inconnus. |
| RG-V1-038 | Signaler les champs textuels manquants (`Titre inconnu`, `Artiste inconnu`) ; omettre la durée inconnue. |
| RG-V1-039 | Ne jamais compléter avec un champ du trio précédent. |
| RG-V1-040 | Un trio entièrement inconnu remplace le précédent ; absence de session ne constitue pas un nouveau trio. |

| Données reçues de Spotify | Titre publié | Artiste publié | Durée publiée |
|---|---|---|---|
| Titre et artiste connus | Titre reçu | Artiste reçu | Durée valide reçue, sinon absente |
| Titre seul connu parmi les textes | Titre reçu | Artiste inconnu | Durée valide reçue, sinon absente |
| Artiste seul connu parmi les textes | Titre inconnu | Artiste reçu | Durée valide reçue, sinon absente |
| Titre et artiste inconnus | Titre inconnu | Artiste inconnu | Durée valide reçue, sinon absente |
| Aucun nouveau trio, cache disponible | Titre du cache | Artiste du cache | Durée du cache si valide |
| Aucun trio reçu ni cache exploitable | Media Routeur | Vide | Absente |

Une durée est valide uniquement si elle est strictement positive, exprimée en millisecondes. Une durée absente, nulle ou négative est omise de la publication et représentée comme inconnue dans le cache. Les trois champs proviennent du même objet de métadonnées reçu. Une durée seule ajoutée, modifiée ou retirée constitue un changement du trio ; aucune durée antérieure ne doit compléter un nouvel instantané. Le cache ne contient ni position courante, ni vitesse, ni horodatage de lecture, ni état de lecture, ni association de session. La progression native exploite la durée et le PlaybackState existant, sans calcul périodique ni modification de celui-ci.

Distinguer explicitement un trio reçu vide d'un cache inexistant, d'une disparition de session ou d'un échec de lecture des métadonnées. Un cache contenant trois valeurs inconnues est exploitable. L'absence de session ou l'impossibilité d'accéder à une session ne doit pas écraser le dernier trio. La distinction technique entre absence de métadonnée (objet null), trio vide et événement de destruction doit être vérifiée en conception ; un résultat de lecture réellement reçu pour la session courante et sans champs renseignés est présenté comme inconnu, pas comme un ancien morceau. Les libellés inconnus sont des valeurs d'affichage, sans valeur de contrôle.

### 4.4 Commandes Suivant / Précédent

| ID | Règle |
|---|---|
| RG-V1-041 | Prendre en charge Suivant. |
| RG-V1-042 | Prendre en charge Précédent. |
| RG-V1-043 | Transmettre chaque commande admissible une seule fois à Spotify. |
| RG-V1-044 | Respecter le comportement natif Spotify. |
| RG-V1-045 | Ne pas imposer de changement d'état Play/Pause. |
| RG-V1-046 | Actualiser les métadonnées uniquement à partir des informations Spotify, indépendamment des commandes. |
| RG-V1-047 | Ne jamais anticiper le titre, l'artiste ou la durée du morceau suivant/précédent. |
| RG-V1-048 | Ne pas interférer avec le pilotage natif des lecteurs réels. |
| RG-V1-049 | Conserver intégralement la règle V0 de concurrence : toutes les commandes reçues pendant une tentative sont ignorées définitivement. |
| RG-V1-050 | Respecter les actions disponibles déclarées par Spotify ; ne pas annoncer Suivant/Précédent sans session admissible. |
| RG-V1-051 | Supprimée après arbitrage : aucune priorité d'exécution. |
| RG-V1-052 | Préserver Play/Pause V0 en priorité sur l'intégration de Suivant/Précédent en cas de conflit technique. |
| RG-V1-053 | Laisser Spotify interpréter Précédent, y compris retour au début du morceau ; aucun correctif ni second envoi automatique. |
| RG-V1-054 | Envoi des commandes et publication des métadonnées indépendants. |
| RG-V1-055 | Suivant/Précédent ne déclenchent jamais l'ouverture de Spotify. |
| RG-V1-056 | Ne pas prolonger une tentative Suivant/Précédent dans l'attente de confirmation par métadonnées ou changement de piste. |

## 5. Matrices de traitement

Les commandes ci-dessous sont celles reçues par le relais ON. Les règles de prérequis, de délais bornés, d'envoi unique, de confirmation Play/Pause et de gestion d'erreur V0 sont conservées. En cas d'ambiguïté ou d'accès impossible, ne jamais choisir arbitrairement une session.

| Situation | Play | Pause | Suivant | Précédent |
|---|---|---|---|---|
| Session unique exploitable, action disponible | Play | Pause | Suivant | Précédent |
| Absence de session confirmée | Démarrage + Play | Démarrage + Play (exception V0) | Ignorer | Ignorer |
| Session présente transitoire | Attendre (borné) | Attendre (borné), sans conversion | Attendre (borné) | Attendre (borné) |
| Action non disponible | Règles V0 | Règles V0 | Ignorer | Ignorer |
| Accès impossible / ambiguïté | Échec | Échec | Échec | Échec |
| Tentative en cours | Ignorer | Ignorer | Ignorer | Ignorer |
| OFF | Natif | Natif | Natif | Natif |
| Lecteur réel directement sélectionné | Natif | Natif | Natif | Natif |

La disparition d'une session pendant une tentative n'autorise aucun rejeu ni changement arbitraire de token. Pour Suivant/Précédent, aucune ouverture de Spotify même si la session disparaît. L'envoi n'est pas une preuve d'exécution ; le changement de métadonnées ne constitue pas un accusé de réception fiable. Une tentative Suivant/Précédent prend fin après envoi ou décision de non-envoi, sans attendre une modification de métadonnées. La sérialisation des traitements et la durée bornée de recherche d'une session restent des sujets de conception.

| Tentative en cours | Play reçu | Pause reçue | Suivant reçu | Précédent reçu |
|---|---|---|---|---|
| Aucune | Traiter | Traiter | Traiter | Traiter |
| Play | Ignorer | Ignorer | Ignorer | Ignorer |
| Pause | Ignorer | Ignorer | Ignorer | Ignorer |
| Suivant | Ignorer | Ignorer | Ignorer | Ignorer |
| Précédent | Ignorer | Ignorer | Ignorer | Ignorer |

Aucune préemption. Si une difficulté d'intégration menace Play/Pause, privilégier la conservation des fonctions V0 et soumettre l'écart à l'utilisateur ; ne pas modifier silencieusement le périmètre validé.

## 6. Cas d'utilisation et cas limites

| ID | Situation | Résultat attendu |
|---|---|---|
| UC-V1-001 | Mise à jour V0 vers V1 | Nouveau nom et icône ; réglages, autorisations, comportement V0 conservés. |
| UC-V1-002 | ON et session Spotify déjà active | Suivi des métadonnées même sans commande relayée ; aucune commande spontanée. |
| UC-V1-003 | Changement de morceau, écran Garmin allumé ou éteint | Publication événementielle et cache du dernier trio ; rafraîchissement par Garmin natif. |
| UC-V1-004 | Pause ou reprise Spotify | Métadonnées indépendantes de l'état de lecture ; pas d'effacement sur Pause seule. |
| UC-V1-005 | Perte de session | Cache conservé et publié ; retour à l'état de secours selon V0. |
| UC-V1-006 | OFF puis ON | OFF : pas de relais ni de suivi ; cache conservé. ON : rétablir suivi et publier données reçues ou cache. |
| UC-V1-007 | Redémarrage | Cache restauré si disponible ; aucun lancement spontané. Reboot téléphone non bloquant pour le cache. |
| UC-V1-008 | Suivant/Précédent en lecture ou pause | Envoi unique si action admissible ; Spotify décide du résultat. |
| UC-V1-009 | Suivant/Précédent sans session | Ignorer ; aucune ouverture Spotify. |
| UC-V1-010 | Garmin pilote Spotify ou Canal+ directement | Chemin natif inchangé ; suivi Spotify seul autorisé si ON. |
| UC-V1-011 | Commande concurrente | Ignorer quelle que soit sa nature. |
| CL-V1-001 | Métadonnées partielles ou trois champs inconnus | Appliquer matrice §4.3 et remplacer le cache. |
| CL-V1-002 | Cache illisible, absent ou données Android effacées | Repli Media Routeur si aucune donnée actuelle ; ne pas bloquer Play/Pause. |
| CL-V1-003 | Plusieurs sessions Spotify ou accès impossible | Aucun choix arbitraire ; conserver cache ; appliquer erreurs V0. |
| CL-V1-004 | Session remplacée / callback obsolète | Ne pas écraser les données courantes avec celles d'une ancienne session ; aucun envoi spontané. |
| CL-V1-005 | Action Suivant/Précédent indisponible | Ne pas transmettre ; ne pas démarrer Spotify. |
| CL-V1-006 | Précédent repositionne la lecture ou métadonnées identiques | Respecter Spotify ; aucun deuxième envoi ni attente de changement. |
| CL-V1-007 | Échec de persistance/publication | Préserver Play/Pause ; ne pas présenter une écriture non réalisée comme acquise. Modalités de diagnostic à définir en conception. |
| CL-V1-008 | Révocation d'autorisation | Règles V0 ; arrêter suivi non autorisé ; conserver cache. |

## 7. Exigences non fonctionnelles

| ID | Exigence |
|---|---|
| ENF-V1-001 | Non-régression Play/Pause absolument bloquante ; respecter tous les critères V0 encore applicables. |
| ENF-V1-002 | Suivi événementiel uniquement ; aucun polling permanent, mécanisme de réveil Garmin ou duplication des transports natifs. |
| ENF-V1-003 | Cache minimal, local, cohérent ; aucune écriture redondante, historique, télémétrie, synchronisation ou journalisation de contenu. |
| ENF-V1-004 | Aucune nouvelle permission, dépendance inutile, service de maintien ou protocole propriétaire. |
| ENF-V1-005 | Minimiser CPU, mémoire, énergie et latence, sans seuil arbitraire ; ne pas fragiliser V0 pour les nouvelles fonctions. |
| ENF-V1-006 | Interface V0 minimaliste conservée ; seuls nom et icône changent obligatoirement. |
| ENF-V1-007 | Diagnostic local sans titre/artiste/durée ni contenu de notification ; distinguer envoi, résultat observable, échec et refus de concurrence. |
| ENF-V1-008 | Compatibilité OxygenOS 15 et fonctionnement indépendant d'Internet, dans les limites V0. |

La modification de l'exigence V0 ENF-008 autorise exclusivement l'exploitation locale et la publication standard du titre/artiste/durée vers Garmin, ainsi que leur cache minimal. Les autres interdictions de collecte et de transmission restent inchangées. Aucun mécanisme de sauvegarde distante du cache à introduire ; vérifier en conception la configuration de sauvegarde Android applicable.

## 8. Traçabilité des dispositions V0 impactées

| Références V0 | Disposition V1 |
|---|---|
| OBJ-003, EF-013, RG-012, UC-004, CA-007, CL-011, FAI-004 | Suivant/Précédent deviennent pris en charge ; autres commandes secondaires toujours hors périmètre. Volume natif et non-régression conservés. |
| DEC-006, DEC-020, DEC-032, EF-010/012, RG-007/008, CFG-003, CA-006, FAI-002 | Étendre les commandes Garmin prises en charge à Suivant/Précédent ; Play/Pause et exclusion du toggle inchangés. |
| DEC-007/015/033/035, RG-010/011, CA-004 | Exception Pause V0 conservée ; validation différée T-015 inchangée. |
| DEC-041, EF-018, RG-019/027, UC-018, CA-021 | Concurrence inchangée pour les quatre commandes. |
| DEC-034/039/040, EF-017, RG-031/032/043/044, CA-032/033, EVO-002 | Métadonnées et cache intégrés ; suivi indépendant, sans modifier association et état de lecture V0. |
| ENF-008/013, CA-023/031 | Exception locale strictement limitée aux métadonnées nécessaires ; pas de journalisation de leur contenu. |
| DEC-009/021, EF-008/009, CFG-001/002, CA-020/026 | Interface et configuration inchangées hors libellé/icône. |
| EVO-001/003/004/005 | Toujours hors V1. |

Cette table sert à identifier les impacts, non à réécrire les identifiants V0. Les exclusions V0 §3.2 sont levées uniquement pour titre/artiste/durée, cache, Suivant/Précédent. Les limites de persistance et les arbitrages V0 restent en vigueur.

## 9. Critères d'acceptation et recette

B = bloquant ; A = écart à examiner avec l'utilisateur ; I = indicatif. Classification actualisée selon les arbitrages utilisateur de faisabilité : FAI-V1-002 et 003 facultatives ; FAI-V1-006 absolument bloquante. En cas d'échec B, soumettre le résultat à l'utilisateur ; ne pas dégrader Play/Pause pour satisfaire une évolution. Les critères V0 sont repris selon leurs classes d'origine, hors extension explicite des commandes. Documenter matériel, versions, réglages, source Garmin sélectionnée, contexte ON/OFF et résultats observables. Les tests de V1 ne remplacent pas la recette V0 manquante.

| ID | Critère | Classe |
|---|---|---|
| CA-V1-001 | Nom exact dans lanceur et paramètres Android ; identité de mise à jour conservée, réglages et autorisations préservés. | B |
| CA-V1-002 | Icône conforme à l'original validé et lisible dans le lanceur. | B |
| CA-V1-003 | Garmin sélectionne le relais : titre/artiste/durée réellement affichés et actualisés lors du changement de piste. | A |
| CA-V1-004 | Suivi Spotify ON même sans commande relayée ; bascule vers secours après perte de session : dernier trio reçu affiché. | A |
| CA-V1-005 | Changement de morceau écran Garmin éteint puis réveil : affichage actualisé par le fonctionnement natif. | A |
| CA-V1-006 | Vérifier les quatre combinaisons titre/artiste connus ou inconnus, chacune avec durée valide ou inconnue, et le remplacement du cache sans mélange. | B |
| CA-V1-007 | Cache conservé après perte de session, OFF/ON, redémarrage du relais et mise à jour. | B |
| CA-V1-008 | Observer restauration du cache après reboot téléphone ; repli correct sinon. | I |
| CA-V1-009 | Cache absent/corrompu : repli Media Routeur, artiste vide, durée absente ; Play/Pause préservés. | B |
| CA-V1-010 | Suivant Garmin via relais, en lecture et pause : envoi unique à Spotify, comportement natif respecté. | B |
| CA-V1-011 | Précédent Garmin via relais : envoi unique, y compris retour au début de piste ; aucun second envoi. | B |
| CA-V1-012 | Suivant/Précédent sans session : aucun lancement, aucun envoi, pas d'action annoncée. | B |
| CA-V1-013 | Action indisponible, session transitoire, ambiguïté ou perte de session : aucun choix arbitraire, lancement ou rejeu ; attente bornée si applicable. | A |
| CA-V1-014 | Toutes les commandes concurrentes ignorées ; aucune file ni préemption ; commande admissible suivante traitée après fin. | B |
| CA-V1-015 | Suivant/Précédent ne restent pas bloqués en attente de changement de métadonnées ; aucune commande générée par métadonnées. | B |
| CA-V1-016 | Non-régression Play/Pause V0 : démarrage à froid, session présente, téléphone verrouillé, état associé, délais bornés, OFF/ON ; exception Pause conservée (validation différée V0). | B / D selon V0 |
| CA-V1-017 | Pilotage natif Spotify/Canal+, casque, volume et connexions inchangés par rapport à OFF ; aucun forçage de sélection. Essais spécifiques Canal+ dispensés uniquement en V1. | B |
| CA-V1-018 | Aucun polling, nouvelle permission, historique, contenu journalisé ou synchronisation distante ; vérifier cohérence et écriture sur changement seulement. | B |
| CA-V1-019 | Observation indicative CPU/mémoire/batterie et latence, comparaison V0 si possible ; aucun seuil imposé. | I |
| CA-V1-020 | Aucun lancement Spotify dû au suivi, à l'activation, à la restauration ou à l'ouverture de l'interface. | B |

Pour les scénarios difficiles à provoquer naturellement (métadonnées partielles, concurrence, actions absentes), prévoir des tests ciblés adaptés à la conception en complément de la recette matérielle ; ne pas les présenter comme des commandes réelles Garmin. Les traces nouvellement générées suivent `testXXX_[variante_]type.txt` (ex. `test025_logcat.txt`, `test025_bis_logcat.txt`) ; les traces historiques restent inchangées. Numérotation des essais à fixer lors de la préparation de recette.

La progression native (temps écoulé et cercle) est un complément facultatif validé sur T-039 selon le retour utilisateur. Aucun seuil de latence supplémentaire n’est imposé. La valeur brute de durée n’est pas visible dans le dump ; les durées inconnues sont couvertes par les tests JVM, non par un essai matériel spécifique.

## 10. Faisabilité et risques

| ID | Sujet | État / vérification restante |
|---|---|---|
| FAI-V1-001 | Libellé et icône | Nom et identité de mise à jour éprouvés sur T-049/T-050ter ; original retrouvé et préservé. Icône V1.0 acceptée provisoirement pour usage, rognage excessif à réexaminer ; CA-V1-002 à confirmer en recette. |
| FAI-V1-002 | Métadonnées Android | API publiques disponibles : lecture, callback et publication. Facultative ; affichage et progression natifs observés sur T-039 avec V1-02bis ; recette complète restante. |
| FAI-V1-003 | Suivi dès session unique ON | Facultative ; suivi indépendant démontré sur T-046, cycle de vie observé sur T-041 à T-045 ; recette complète restante. |
| FAI-V1-004 | Cache minimal | Faisabilité démontrée sur T-040 à T-046 : création, actualisation et restauration après perte de session, OFF/ON, arrêt du processus, réinstallation identique et reboot. Cas limites couverts par tests JVM selon le rapport V1-03 ; véritable montée de version V1-03 vers V1-04 démontrée sur T-049 (SHA-256 du cache identique) ; mise à jour vers V1.0 à documenter en recette. |
| FAI-V1-005 | Suivant/Précédent | Faisabilité démontrée sur le périmètre testé (T-025 à T-035, T-038 et T-039) ; recette finale restante. |
| FAI-V1-006 | Non-régression et concurrence | Absolument bloquante ; résultats favorables des prototypes, notamment T-048 (six commandes via le relais) ; T-051 également favorable (six commandes via le relais V1-04ter) ; concurrence non rééprouvée matériellement sur V1-03 et suivants, recette finale restante. Vérifier intégration sans modifier chemins Play/Pause ni état associé ; aucun couplage aux métadonnées. |
| FAI-V1-007 | Ressources | T-047 : mémoire observée, CPU partiellement documenté (même fenêtre pour les deux captures), énergie non mesurée ; indicatif, voir §12. |

Les API ne garantissent pas la stratégie interne de Garmin Connect, le rafraîchissement de la montre ou la disponibilité des actions Spotify. La faisabilité V0 est issue de prototypes ; les essais V1 jusqu’à T-048 démontrent une faisabilité partielle, sans constituer une recette finale. Les modalités de tests et de conception doivent être proportionnées ; les prototypes V1-04 à V1-05 sont terminés ; l’expérience Garmin est négative sur le périmètre observé et retirée de la V1.0. La recette de la V1.0 reste ouverte.

### Sources officielles Android vérifiées

- https://developer.android.com/reference/android/media/session/MediaController — accès contrôleur et métadonnées.
- https://developer.android.com/reference/android/media/session/MediaController.Callback — `onMetadataChanged`.
- https://developer.android.com/reference/android/media/session/MediaSession — `setMetadata`.
- https://developer.android.com/reference/android/media/session/MediaSession.Callback — réception Suivant/Précédent.
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls — envoi `skipToNext` / `skipToPrevious`.
- https://developer.android.com/reference/android/media/session/PlaybackState — actions disponibles, position, vitesse et horodatage.
- https://developer.android.com/reference/android/media/MediaMetadata#METADATA_KEY_DURATION — durée totale en millisecondes (référence du rapport V1-02bis).

Références déjà recensées en V0 : `FEASIBILITY_04.md` §5 (métadonnées et traitements Garmin), `SPECIFICATIONS.md` §8.2 et §12.1. Ces mécanismes constituent des pistes de conception, pas une prescription d'architecture détaillée.

## 11. Passage à l'étape suivante

Sources internes complémentaires : rapport `FEASIBILITY_V1_02bis_BUILD.md`, traces `test039_logcat.txt` et `test039_media_session.txt`, arbitrages utilisateur pendant la faisabilité V1. Sources internes initiales : `PROJECT_INSTRUCTIONS.md`, `SPECIFICATIONS.md` révision 2.0, `FEASIBILITY_04.md` §5 et arbitrages utilisateur de la conversation de spécification V1 (8 décembre 2026, reprise de la synthèse de la conversation 07 fournie par l'utilisateur). Le contenu intégral de la conversation 07 n'était pas accessible ; seules les décisions retransmises et validées ici font foi.

Arbitrage du 8 décembre 2026 : trio titre/artiste/durée validé ; latence de synchronisation Garmin observée sur T-039 acceptée. V1-02bis a constitué la référence expérimentale stable ; V1-03 lui succède après T-048, avec 50 tests JVM réussis selon le rapport de build. La couverture matérielle reste partielle et l’absence de tests d’intégration Android est temporairement acceptée. Toute régression V0 détectée manuellement impose de revoir la couverture unitaire ou d’intégration. Points d'exécution actualisés : image originale retrouvée ; T-049 confirme la conservation du cache lors d'une montée de version ; V1.0 construite (BUILD_V1.md, versionCode 6, 50 tests JVM réussis selon Codex), recette formelle suspendue sur décision utilisateur pendant quelques jours d’usage quotidien ; validation finale non acquise. Les libellés d'information inconnue, la distinction technique des retours de métadonnées et la classification des nouveaux critères sont des conventions de consolidation à vérifier, pas des choix d'architecture imposés. Aucun changement de code ni de référentiel V0 autorisé par ce seul document.


## 12. Observations et évolutions futures

Registre non normatif, destiné à préparer les versions ultérieures et à tracer les limites observées. Les entrées ci-dessous ne créent aucune exigence V1, ne modifient aucun critère d’acceptation et ne constituent pas une autorisation d’implémentation. Les identifiants `OBS-V1-xxx` sont propres à ce registre ; aucune version cible ultérieure n’est imposée. Toute évolution nécessite un arbitrage utilisateur, une étude de faisabilité et une recette adaptée.

| ID | Observation / origine | Suite envisagée | Disposition |
|---|---|---|---|
| OBS-V1-001 | T-041 : après disparition de Spotify, titre/artiste/durée conservés, mais position de secours inconnue (`-1` au lieu de 5 693 ms). L’utilisateur accepte ce comportement pour V1 et demande de le tracer pour un correctif futur. | Étudier la conservation de la dernière position connue et la restauration visuelle de la progression. | Évolution future, hors V1, non bloquante. |
| OBS-V1-002 | T-039 : léger délai de synchronisation Garmin lors des changements d’état, notamment au lancement Spotify ; délai accepté par l’utilisateur. T-048 : démarrage à froid mesuré à 5 428 ms contre 9 763 ms sur T-039, sans comparaison contrôlée. | Réexaminer la latence uniquement si l’usage le justifie ; distinguer délai Spotify, relais et affichage Garmin. | Observation acceptée ; aucune optimisation V1 demandée. |
| OBS-V1-003 | T-047 : PSS 15 761 / 19 996 Kio en lecture / après arrêt Spotify ; mêmes fenêtres CPU de 23,77 s dans les deux captures, relais non reporté. Consommation énergétique non mesurée. | Si nécessaire, mesurer CPU sur fenêtres distinctes, mémoire et énergie sur durée représentative, avec référence comparable. | Limite de mesure indicative ; aucune optimisation préventive. |
| OBS-V1-004 | T-042 : avertissement système `error unlinking to binder death` lors de la destruction de session ; aucun effet fonctionnel constaté. | Surveiller une éventuelle répétition associée à un défaut réel ; investiguer seulement si justifié. | Observation technique, pas de régression démontrée. |
| OBS-V1-005 | T-050 à T-054 et retour V1.0 : emprises 50, 58, 72 puis 108 dp ; bordures ou taille insuffisante sur les prototypes ; V1.0 sans retrait dans la couche, recadrage source 1024 px, rognage excessif selon l’utilisateur mais meilleur résultat obtenu. | Rechercher un juste milieu entre 72 et 108 dp, par exemple 84, 90 ou 96 dp ; comparer sur le lanceur réel, sans bordure noire ni fond ajouté, privilégier la taille du personnage sans sacrifier excessivement le casque et le décor. | V1.0 conservée en usage ; ajustement différé, CA-V1-002 à confirmer lors de la reprise de recette. |
| OBS-V1-006 | T-055 : DISPLAY_ICON (bitmap statique 128 px) n’a pas changé l’icône visible de la Fenix E. Expérience retirée de V1.0 ; aucun dump T-055 fourni pour confirmer la publication effective côté Android. | Pistes documentaires §12.4, à étudier seulement sur décision ultérieure. | Résultat visuel négatif, non bloquant ; aucune impossibilité générale démontrée. |
| OBS-V1-007 | Utilisateur décide d’utiliser V1.0 quelques jours en conditions réelles avant de reprendre la recette. | Relever uniquement les anomalies et contextes utiles, puis reprendre les critères restants ; revoir les tests automatisés si une régression V0 apparaît. | Recette suspendue, pas de validation définitive ni de nouveau prototype demandé. |

### 12.1 Progression mémorisée : limites à préserver

La position de lecture demeure exclue du cache V1 (§4.3). Une évolution ultérieure devra définir la cohérence entre position et morceau, les événements justifiant une écriture et la gestion des valeurs périmées, inconnues ou hors durée. La restauration visuelle ne devra pas être assimilée à une reprise effective de Spotify : aucun repositionnement automatique, lancement, commande ou réassociation de session n’est demandé. Ces pistes restent à étudier, sans choix de stockage ni mécanisme de rafraîchissement imposé. La non-régression demeure absolument bloquante.

### 12.2 Points restant dans le parcours V1 (à ne pas confondre avec les évolutions futures)

- T-049 : montée de version V1-03 vers V1-04, cache identique avant/après, ON restauré, listener reconnecté. Autorisation de superposition non directement attestée par les dumps ; démarrage à froid réussi sur T-051.
- T-050, T-050bis, T-050ter et T-054 : itérations graphiques ; nom accepté, taille et/ou bordure insatisfaisantes selon les itérations. V1.0 préférée mais excessivement rognée ; voir OBS-V1-005.
- T-051 : six commandes via le relais V1-04ter (Play à froid, Pause, Suivant depuis Pause, Pause, Play, Précédent), sans régression observée ; état et métadonnées cohérents. Concurrence non retestée lors de cet essai.
- T-055 : résultat visuel négatif ; expérimentation Garmin retirée en V1.0. T-056 spécifique au maintien de cette icône sans objet après abandon.
- T-052, T-053, T-057 et T-058 : vérifications restantes à intégrer à la recette V1.0, non réputées acquises. T-059 : retour visuel uniquement (meilleur rendu malgré rognage excessif) ; empreintes, dump et autres contrôles non transmis. Ne pas déduire une validation complète de ce retour.
- Recette finale V0/V1 suspendue pendant quelques jours d’usage quotidien. Couverture matérielle partielle ; absence de tests d’intégration Android temporairement acceptée ; toute régression V0 détectée manuellement impose de revoir la couverture automatisée. Dispense Canal+ limitée exclusivement à V1. FAI-V1-006 demeure absolument bloquante.

### 12.3 Sources et historique documentaire

- Révision 1.1 : intégration du trio titre/artiste/durée et des arbitrages de faisabilité jusqu’à T-039.
- Révision 1.2 (8 décembre 2026) : registre des observations, actualisation du statut de faisabilité V1-03 ; aucune modification normative. Sources : `FEASIBILITY_V1_03_BUILD.md`, `test041_media_session.txt`, `test042_logcat.txt`, `test043_media_session.txt`, `test044_media_session.txt`, `test045_media_session.txt`, `test046_media_session.txt`, `test047_playing_meminfo.txt`, `test047_idle_meminfo.txt`, `test047_playing_cpuinfo.txt`, `test047_idle_cpuinfo.txt`, `test048_logcat.txt`, `test048_media_session.txt`, et retours utilisateur T-039/T-041 à T-048. Les observations matérielles et les résultats JVM ne constituent pas une recette exhaustive.

- Révision 1.3 (8 décembre 2026) : observations OBS-V1-005 à 007, clôture du prototypage et de l’expérience Garmin, construction V1.0 et suspension de recette ; aucune modification normative. Sources : rapports FEASIBILITY_V1_04_BUILD.md, FEASIBILITY_V1_04bis_BUILD.md, FEASIBILITY_V1_04ter_BUILD.md, FEASIBILITY_V1_05_BUILD.md, BUILD_V1.md, test049_logcat.txt, test049_media_session.txt, test051_logcat.txt, test051_media_session.txt et retours utilisateur.

### 12.4 Pistes documentaires pour l’icône Garmin (non validées, hors V1)

Le mode natif « Control Phone » est distinct des fournisseurs audio Connect IQ. Le manuel Garmin ne documente pas de mécanisme de personnalisation de son pictogramme de source. L’icône générique pourrait être un élément fixe du lecteur : hypothèse, non preuve.

- Priorité : si le sujet est rouvert, vérifier le firmware et la version de Garmin Connect, comparer avec un lecteur natif publiant déjà des images, et confirmer la présence du bitmap dans la session de secours avant toute conclusion sur le transport.
- Android expose DISPLAY_ICON_URI, ART, ALBUM_ART et leurs variantes URI pour des usages graphiques de métadonnées. Des essais isolés seraient envisageables, mais aucun support par Garmin ni remplacement du pictogramme de source n’est établi ; une image d’album n’est pas une icône d’application. Ne pas introduire de fournisseur de contenu, permission ou cache graphique sans étude et arbitrage.
- Garmin Connect IQ expose getProviderIconInfo pour un fournisseur audio ; cela ne personnalise pas nécessairement le mode natif Control Phone et impliquerait une architecture différente, hors périmètre actuel.
- Un éventuel changement de firmware relatif aux illustrations ne prouve pas la possibilité de modifier le pictogramme de source. Ne pas engager d’ingénierie inverse ni de protocole propriétaire.

Sources publiques consultées le 8 décembre 2026 :
- https://developer.android.com/reference/android/media/MediaMetadata
- https://developer.android.com/develop/ui/compose/system/icon_design_adaptive
- https://www8.garmin.com/manuals/webhelp/GUID-A315BE5B-E191-4238-9712-D9C368997ADB/EN-US/GUID-DF018310-524F-4B2C-AD10-94D4CA28253B.html
- https://developer.garmin.com/connect-iq/api-docs/Toybox/Application/AudioContentProviderApp.html
