# SPECIFICATIONS — Routeur multimédia Android

- Version : 1.0 — référentiel fonctionnel V0
- Date : 7 décembre 2026
- Phase : analyse fonctionnelle clôturée ; faisabilité à établir
- Source : décisions utilisateur de la conversation d'analyse et `PROJECT_INSTRUCTIONS.md`.

## 1. Objet et conventions

Ce document définit le résultat attendu, non une architecture ou une implémentation. Les exigences et décisions ci-dessous consolident les validations successives ; les dernières décisions prévalent. Les points FAI sont ouverts, et non des garanties techniques. Les critères supplémentaires proposés pour couvrir les exigences sont explicitement distingués des classifications déjà validées.

Le projet privilégie simplicité, fiabilité, maintenabilité et absence de dépendances inutiles. Les contraintes des API doivent être vérifiées dans la documentation officielle Android. Maven est une contrainte commune du projet pour la gestion des packages ; aucun choix de mise en œuvre n'est arrêté ici. Aucun développement avant validation de la faisabilité. Toute modification d'une décision validée requiert justification et approbation utilisateur.

## 2. Contexte et objectifs

L'utilisateur commande la lecture depuis une montre Garmin ou un casque audio Bluetooth. Android peut adresser la commande à une application multimédia précédemment sollicitée (musique, VOD, YouTube…), même en arrière-plan, au lieu de Spotify. Ce comportement est le constat utilisateur ; le mécanisme exact selon l'environnement reste à vérifier. Le routeur doit rediriger les commandes prises en charge, sans interpréter leur intention ni gérer la lecture.

| ID | Objectif | Périmètre |
|---|---|---|
| OBJ-001 | Rediriger exclusivement Lecture, Pause et Lecture/Pause vers Spotify. | V0 |
| OBJ-002 | Démarrer Spotify si nécessaire à la transmission. | V0 |
| OBJ-003 | Préserver le comportement natif des autres commandes. | V0 |
| OBJ-004 | Permettre ultérieurement de configurer la cible. | Évolution |
| OBJ-005 | Rendre la décision de routage indépendante de l'historique et de l'état de lecture des applications. | V0 |

## 3. Périmètre

### 3.1 Inclus

Cible fixe Spotify ; interception et redirection exclusive des trois commandes ; transmission sans modification fonctionnelle ; fonctionnement autonome après installation/configuration ; démarrage automatique ; activation/désactivation persistante ; affichage de la cible et de l'état ; gestion des erreurs ; reprise ou alerte après interruption involontaire ; scan manuel conditionnel à sa faisabilité ; diagnostic en développement.

Environnement impératif : OxygenOS 15 sur le téléphone de référence de l'utilisateur. Montre Garmin et casque Bluetooth de référence à tester ; la compatibilité casque est soumise à arbitrage en cas d'échec. Les modèles exacts et versions applicatives seront renseignés lors des tests. Les autres sources et systèmes sont facultatifs : aucune exclusion selon la source, aucun développement spécifique pour les signaux différents non pris en charge.

### 3.2 Exclus

Sélection de cible en V0, configuration ou affichage de la liste des commandes, gestion des connexions Bluetooth, gestion ou modification de la lecture Spotify, interprétation de l'état de lecture, modification des commandes, surveillance périodique de Spotify, télémétrie, écran de journaux obligatoire, autres commandes multimédias. Les paramètres système peuvent nécessiter une intervention manuelle.

## 4. Registre des décisions

| ID | Décision consolidée |
|---|---|
| DEC-001 | Spotify unique cible V0. |
| DEC-002 | Routage même si une autre application lit un média. |
| DEC-003 | Démarrage de Spotify si nécessaire. |
| DEC-004 | Premier plan ou arrière-plan indifférent. |
| DEC-005 | Cible configurable hors V0. |
| DEC-006 | Lecture, Pause et Lecture/Pause traitées de manière identique pour la décision de routage. |
| DEC-007 | Les trois commandes peuvent entraîner le démarrage de Spotify si nécessaire. |
| DEC-008 | Fonctionnement permanent autonome après configuration, si activé. |
| DEC-009 | Interface principale minimale : interrupteur et cible, complétés par état, erreurs et Scan conditionnel. |
| DEC-010 | OxygenOS 15 environnement de référence. |
| DEC-011 | Autorisations manuelles acceptées. |
| DEC-012 | Configuration manuelle des paramètres Android acceptée. |
| DEC-013 | Verrouillage dans les applications récentes acceptable si nécessaire à la continuité. |
| DEC-014 | Éviter les interruptions silencieuses ; priorité moyenne selon dernière validation. Limites à soumettre. |
| DEC-015 | Commande transmise sans modification de sa signification. |
| DEC-016 | Réglages manuels de batterie acceptés. |
| DEC-017 | Notification cliquable de relance privilégiée pour une interruption involontaire non résolue. |
| DEC-018 | Garmin et casque Bluetooth prioritaires ; autres sources bonus. |
| DEC-019 | Arrêt forcé volontaire : aucune relance ni alerte. |
| DEC-020 | Aucun filtre de provenance ; signaux différents non pris en charge laissés à Android. |
| DEC-021 | Interrupteur seul paramètre utilisateur V0. |
| DEC-022 | Intervention manuelle possible pour chaque paramètre système nécessaire. |
| DEC-023 | Position de l'interrupteur = volonté utilisateur ; couleur et message = état opérationnel. |
| DEC-024 | Compatibilité OxygenOS 15 impérative et non négociable. |
| DEC-025 | Diagnostic au minimum en développement ; production facultative selon impact. |
| DEC-026 | Scan manuel en état dégradé. |
| DEC-027 | Pas de seuil chiffré de performance ou ressources. |
| DEC-028 | Scan abandonnable si FAI-019 non faisable, conclusion documentée. |

## 5. Exigences fonctionnelles

| ID | Exigence |
|---|---|
| EF-001 | Activer automatiquement le routage au démarrage du téléphone si configuré ON. |
| EF-002 | Fonctionner en arrière-plan. |
| EF-003 | Fonctionner téléphone verrouillé. |
| EF-004 | Ne nécessiter aucune ouverture manuelle récurrente après configuration initiale. |
| EF-005 | Préserver la connexion, déconnexion et reconnexion natives des équipements. |
| EF-006 | Après interruption involontaire, reprendre automatiquement ou à défaut alerter pour action manuelle, selon faisabilité. |
| EF-007 | Permettre activation et désactivation manuelles. |
| EF-008 | Afficher l'activation et l'état opérationnel constaté. |
| EF-009 | Afficher Spotify comme cible non modifiable en V0. |
| EF-010 | Transmettre Lecture, Pause et Lecture/Pause sans modification de contenu fonctionnel. |
| EF-011 | Ne pas modifier le comportement de Spotify. |
| EF-012 | Ne pas filtrer les commandes par provenance. |
| EF-013 | Préserver le traitement natif des commandes non prises en charge. |
| EF-014 | Assurer la compatibilité des équipements de référence Garmin et casque Bluetooth. |
| EF-015 | Permettre une vérification manuelle des conditions de fonctionnement, conditionnelle à FAI-019. |

## 6. Cas d'utilisation

Acteurs communs : utilisateur, Android, routeur, Spotify, équipements émetteurs. Le routeur ne garantit pas les actions internes de Spotify après transmission. Les échecs suivent les règles et cas limites des sections suivantes.

| ID | Préconditions | Déclencheur et déroulement | Résultat attendu | Exigences |
|---|---|---|---|---|
| UC-001 | Routeur installé | Première configuration ; utilisateur accorde les autorisations et règle Android si nécessaire ; vérification des prérequis. | Activation par défaut si configuration réussie ; erreur visible sinon. | EF-004,007,008,009 |
| UC-002 | ON ; Spotify démarré | Réception d'une commande prise en charge ; transmission exclusive inchangée. | Spotify seul destinataire, quel que soit l'état des autres applications. | EF-010–014 |
| UC-003 | ON ; Spotify non démarré | Réception d'une des trois commandes ; démarrage si nécessaire puis transmission. | Commande adressée à Spotify seul ; en cas d'échec, notification sans rejeu. | EF-010,011 |
| UC-004 | Routeur ON ou OFF | Réception d'une commande hors périmètre. | Traitement Android natif. | EF-013 |
| UC-005 | OFF | Utilisateur active l'interrupteur ; vérification des conditions. | ON et état constaté ; aucun redémarrage téléphone requis. | EF-007,008 |
| UC-006 | ON | Utilisateur désactive l'interrupteur. | OFF persistant ; retour natif ; aucune relance automatique du routage. | EF-007,008 |
| UC-007 | Configuration enregistrée | Redémarrage du téléphone. | Configuration conservée ; routage rétabli si ON, sinon reste OFF. | EF-001,004 |
| UC-008 | ON ; interruption involontaire | Plantage ou arrêt système ; tentative de reprise si possible. | Reprise ou alerte si échec détectable. | EF-006 |
| UC-009 | ON ; interruption non résolue | Signalement ; utilisateur agit sur l'alerte, idéalement notification cliquable. | Possibilité de relancer le routeur ; limites documentées. | EF-006,008 |
| UC-010 | Interface accessible | Consultation de l'interface. | Interrupteur, cible et état constaté ; erreur mise en avant si applicable. | EF-008,009 |
| UC-011 | Routeur installé, ON ou OFF | Connexion, déconnexion ou reconnexion d'un équipement, y compris coexistence Garmin/casque. | Aucun impact sur le Bluetooth natif ni changement d'activation. | EF-004,005 |
| UC-012 | Routeur installé | Arrêt forcé volontaire depuis paramètres Android. | Aucune relance ni alerte automatique en réponse à cet arrêt. | EF-006 (exception) |
| UC-013 | ON ; Erreur ou Indisponible | Utilisateur déclenche Scan ; vérification sans commande musicale. | État actualisé, ON inchangé, aucun rejeu ; conditionnel à faisabilité. | EF-015 |

## 7. Règles de gestion

| ID | Règle |
|---|---|
| RG-001 | Activation par défaut après configuration initiale réussie. |
| RG-002 | OFF : comportement natif Android. |
| RG-003 | Persistance obligatoire de la configuration après fermeture de l'application. |
| RG-004 | Persistance après redémarrage du téléphone. |
| RG-005 | Réactivation sans redémarrage du téléphone. |
| RG-006 | Intervention uniquement si ON. |
| RG-007 | Lecture, Pause et Lecture/Pause systématiquement redirigées vers Spotify. |
| RG-008 | Aucun filtrage selon la provenance. |
| RG-009 | Aucun arbitrage selon l'état de lecture des applications. |
| RG-010 | Commande inchangée dans sa signification. |
| RG-011 | Démarrage de Spotify si nécessaire pour chacune des trois commandes. |
| RG-012 | Commandes non prises en charge laissées au comportement natif. |
| RG-013 | Aucun changement du comportement de Spotify. |
| RG-014 | Arrêt forcé volontaire : ni reprise ni alerte automatique. |
| RG-015 | Exclusivité : une commande redirigée ne doit pas parvenir à une autre application par le routage natif. |
| RG-016 | Présence de Spotify nécessaire au démarrage du routage. |
| RG-017 | Absence de Spotify signalée. |
| RG-018 | Pas de gestion des erreurs internes de Spotify. |
| RG-019 | Transmission des commandes successives dans l'ordre de réception. |
| RG-020 | Pas de connexion Internet nécessaire au routeur. |
| RG-021 | Mise à jour Spotify : notification lors d'un échec constaté ; aucune action sur Spotify. |
| RG-022 | Distinguer état opérationnel et activation demandée. |
| RG-023 | Erreur/indisponibilité ne modifie pas la configuration ON. |
| RG-024 | Couleur de l'interrupteur adaptée à l'état. |
| RG-025 | Erreur ou indisponibilité mise en évidence dans l'interface. |
| RG-026 | Commande interceptée en échec : aucun destinataire alternatif. |
| RG-027 | Pas de rejeu ultérieur de la commande échouée. |
| RG-028 | Échec de transmission signalé à l'utilisateur. |
| RG-029 | En état dégradé, tenter le routage sur une nouvelle commande prise en charge ; retour Normal si réussite. |
| RG-030 | Normal vers Erreur/Indisponible lors d'une tentative échouée, hors contrôles initiaux et incidents du routeur lui-même. |
| RG-031 | Aucune surveillance proactive de Spotify exigée. |
| RG-032 | État affiché = dernier état constaté, pas état temps réel. |
| RG-033 | Bouton Scan pour vérification manuelle. |
| RG-034 | Scan disponible en Erreur ou Indisponible. |
| RG-035 | Scan réussi : retour Normal. |
| RG-036 | Scan échoué : actualiser état et message. |
| RG-037 | Scan ne change pas la position de l'interrupteur. |
| RG-038 | Scan ne déclenche pas de lecture ni de rejeu. |

RG-033 à RG-038 sont conditionnelles à FAI-019. Si le Scan ne peut pas être pertinent, son abandon est autorisé (DEC-028). Ne pas afficher un succès de transmission non vérifié : la possibilité de constater la livraison doit être étudiée.

### 7.1 Matrice de traitement

| Commande | ON, routage opérationnel | OFF |
|---|---|---|
| Lecture | Spotify seul, démarrage si nécessaire | Natif |
| Pause | Spotify seul, démarrage si nécessaire | Natif |
| Lecture/Pause | Spotify seul, démarrage si nécessaire | Natif |
| Suivant, précédent, arrêt, volume, autres signaux non pris en charge | Natif | Natif |

La classification concrète des signaux matériels, notamment les boutons multifonctions, appartient à l'étude de faisabilité. Aucune conversion Lecture/Pause n'est demandée.

## 8. Paramètres et interface

| ID | Paramètre | Valeur initiale | Modifiable |
|---|---|---|---|
| CFG-001 | Activation | ON après configuration réussie | Oui, persistant |
| CFG-002 | Cible | Spotify | Non |
| CFG-003 | Commandes | Lecture, Pause, Lecture/Pause | Non |

Paramètres externes : autorisations, optimisation batterie, arrière-plan, verrouillage des applications récentes, notifications. Une action manuelle peut être demandée pour chacun. Aucun mécanisme de configuration automatique imposé.

### 8.1 États fonctionnels

| ID | État | Position | Couleur illustrative | Message |
|---|---|---|---|---|
| ETAT-001 | Normal | ON | Vert | Routage opérationnel selon dernier constat |
| ETAT-002 | Désactivé | OFF | Gris | Routage désactivé |
| ETAT-003 | Erreur | ON | Rouge | Cause de l'erreur mise en avant |
| ETAT-004 | Indisponible | ON | Orange | Motif temporaire mis en avant |

Les teintes exactes ne sont pas contractualisées. L'état dégradé conserve ON. OFF est une décision utilisateur. Une activation peut aboutir directement à un état dégradé. La vérification initiale des prérequis reste nécessaire. Le retour Normal intervient après nouvelle commande réussie ou Scan réussi si disponible. La désactivation est possible depuis chaque état ON. La notification et la reprise après plantage du routeur restent distinctes de la surveillance de Spotify.

### 8.2 Évolution

EVO-001 : cible modifiable parmi les applications multimédias installées, à défaut toutes les applications installées. Hors V0 ; FAI-016 à FAI-018. Aucune autre évolution demandée pour l'activation ou les commandes.

## 9. Cas limites

| ID | Situation | Comportement attendu |
|---|---|---|
| CL-001 | Spotify absent | Erreur ; ne pas démarrer le routage. |
| CL-002 | Spotify désinstallé | Erreur constatée ; routage non opérationnel. Pas de surveillance temps réel exigée. |
| CL-003 | Spotify non démarré | Démarrer si nécessaire et transmettre. |
| CL-004 | Démarrage impossible | Signaler échec ; pas de destinataire alternatif ni rejeu. |
| CL-005 | Transmission impossible | Notification, pas de destinataire alternatif ni rejeu ; ON conservé. |
| CL-006 | Spotify reçoit mais n'exécute pas correctement | Aucune intervention sur Spotify. |
| CL-007 | Autorisation manquante/révoquée | Demander une action utilisateur. |
| CL-008 | Plantage routeur | Reprise automatique ou alerte. |
| CL-009 | Interruption involontaire par Android | Reprise automatique ou alerte. |
| CL-010 | Arrêt forcé volontaire | Aucune action automatique. |
| CL-011 | Commande non prise en charge | Natif. |
| CL-012 | Commandes successives | Transmission inchangée dans l'ordre, sans perte ni duplication imputable au routeur en nominal. |
| CL-013 | Internet absent | Aucun traitement spécifique du routeur. |
| CL-014 | Mise à jour Spotify | Aucune action sur Spotify ; notification à la tentative échouée. |

En cas d'échec intercepté, la commande est abandonnée, pas rejouée. La prochaine commande constitue une nouvelle tentative. Lorsque le routage ne démarre pas faute de Spotify, la capacité à empêcher le routage natif sans routeur opérationnel n'a pas été spécifiée : ne pas confondre ce cas avec RG-026 (commande effectivement interceptée). À soumettre si nécessaire.

## 10. Exigences non fonctionnelles

| ID | Exigence | Priorité |
|---|---|---|
| ENF-001 | Fonctionnement permanent autonome après configuration. | Haute |
| ENF-002 | Reprise automatique après interruption involontaire lorsque possible. | Haute |
| ENF-003 | Éviter une panne silencieuse ; alerte à défaut de reprise si possible. | Moyenne |
| ENF-004 | Éviter les délais inutiles, sans seuil de latence. | Basse |
| ENF-005 | Minimiser consommation énergétique. | Haute |
| ENF-006 | Minimiser CPU et mémoire. | Haute |
| ENF-007 | Compatibilité OxygenOS 15. | Impérative |
| ENF-008 | Aucune collecte ni transmission de données personnelles par le routeur. | Haute |
| ENF-009 | Routage indépendant d'Internet. | Haute |
| ENF-010 | Interface minimaliste et compréhensible. | Haute |
| ENF-011 | Simplicité, maintenabilité, dépendances strictement utiles. | Haute |
| ENF-012 | Préserver possibilité d'évolution de la cible sans surarchitecture. | Moyenne |
| ENF-013 | Journalisation locale au minimum en développement. | Haute |
| ENF-014 | Préserver le fonctionnement natif hors périmètre. | Haute |
| ENF-015 | Demander uniquement les autorisations nécessaires. | Haute |

Aucun seuil quantitatif de latence, batterie, CPU ou mémoire. Mesurer et évaluer sans seuil éliminatoire ; ne pas complexifier pour un gain marginal. Diagnostic développement : démarrage/arrêt observables, réception/type de commande, tentative de transmission et résultat observable, changement d'état, autorisation manquante, tentative de reprise. Production : journalisation détaillée non obligatoire ; messages d'erreur et notifications restent exigés indépendamment du profil. Pas de télémétrie ni écran de journaux obligatoire.

## 11. Critères d'acceptation

### 11.1 Principes

- **B** : bloquant ; la V0 ne peut être acceptée en l'état. Soumettre l'écart à l'utilisateur pour étude et décision.
- **A** : soumis à arbitrage ; documenter l'écart et obtenir une décision explicite.
- **I** : indicatif ; mesurer ou évaluer sans seuil éliminatoire.

Aucun agent ne décide seul de l'abandon du projet ni de la suppression d'une exigence validée. La compatibilité OxygenOS 15 est impérative. Les tests doivent distinguer un échec du routeur d'un échec interne de Spotify. Une tentative d'envoi ne vaut pas preuve de réception ; documenter les moyens de vérification et leurs limites. Consigner versions, modèles, configuration système, conditions, résultats et écarts.

### 11.2 Matrice validée

Sauf indication contraire, les tests sont réalisés sur OxygenOS 15, Spotify installé et configuré, routeur configuré et ON. Utiliser les commandes réellement émises par les équipements de référence ; ne pas supposer que chaque équipement émet les trois variantes. Tester les variantes prises en charge lorsqu'elles sont disponibles. Comparer les comportements natifs à une référence routeur OFF.

| ID | Préconditions et action | Résultat attendu | Classe | Références |
|---|---|---|---|---|
| CA-001 | Installer/configurer sur le téléphone OxygenOS 15 ; exécuter les scénarios nominaux. | Routage opérationnel sur cet environnement. | B | ENF-007, EF-014 |
| CA-002 | Émettre les commandes prises en charge depuis la Garmin. | Spotify seul reçoit les commandes. | B | EF-010, EF-014, RG-015 |
| CA-003 | Répéter depuis le casque Bluetooth. | Spotify seul reçoit les commandes. | A | EF-010, EF-014, RG-015 |
| CA-004 | Spotify non démarré ; émettre une commande prise en charge. | Spotify démarre si nécessaire et reçoit la commande inchangée. | A | RG-011, UC-003 |
| CA-005 | Autre application active, puis en pause ; émettre une commande prise en charge. | Spotify seul reçoit la commande ; pas de décision fondée sur l'état de lecture. | A | RG-009, RG-015 |
| CA-006 | Émettre Lecture, Pause, Lecture/Pause séparément. | Chaque commande conserve son sens, sans conversion. | B | RG-007, RG-010, EF-011 |
| CA-007 | Émettre Suivant, Précédent, Arrêt, Volume ou autre commande hors périmètre disponible. | Comportement identique à la référence native. | B | EF-013, RG-012 |
| CA-008 | Passer OFF, puis émettre une commande ; repasser ON. | Routage natif en OFF ; réactivation sans redémarrage. | B | RG-002, RG-005, RG-006 |
| CA-009 | Redémarrer avec ON, puis répéter avec OFF. | Position conservée ; routage rétabli automatiquement uniquement avec ON et prérequis réunis. | A | EF-001, RG-004 |
| CA-010 | Verrouiller le téléphone ; envoyer une commande. | Routage opérationnel. | B | EF-003 |
| CA-011 | Connecter, déconnecter et reconnecter casque et montre, seuls puis ensemble, ON puis OFF. | Connexions natives préservées, configuration inchangée ; routage disponible après reconnexion si ON. | B | EF-005, UC-011 |
| CA-012 | Fermer l'interface ; envoyer une commande ; rouvrir ; répéter avec OFF. | Configuration conservée ; routage maintenu si ON ; verrouillage manuel des applications récentes admis si nécessaire. | B | EF-002, EF-004, RG-003 |
| CA-013 | Provoquer un plantage contrôlé du routeur ON. | Reprise automatique ou alerte demandant une action ; notification cliquable privilégiée. | A | EF-006, ENF-002, ENF-003 |
| CA-014 | Provoquer une interruption involontaire par le système. | Reprise ou alerte ; documenter les interruptions non détectables. | A | EF-006, ENF-003 |
| CA-015 | Arrêter volontairement le processus via les paramètres Android. | Ni relance automatique ni alerte liée à cet arrêt. | B | RG-014, UC-012 |
| CA-016 | Tester Spotify absent au démarrage puis désinstallé après configuration. | Erreur signalée lors de la vérification applicable ; routage non opérationnel, ON conservé. | A | CL-001, CL-002, RG-016, RG-017 |
| CA-017 | Provoquer un échec de démarrage ou de transmission d'une commande interceptée. | Notification ; aucune autre cible ; aucun rejeu ; ON conservé. | A | CL-004, CL-005, RG-026 à RG-028 |
| CA-018 | Après un échec, rétablir Spotify puis envoyer une nouvelle commande. | Pas de vérification périodique ni rejeu ; nouvelle commande traitée et retour Normal si succès. | A | RG-029 à RG-032 |
| CA-019 | En Erreur ou Indisponible, lancer Scan avec conditions rétablies puis non rétablies. | État/message actualisés selon résultat ; ON conservé ; aucune lecture ni rejeu. Si FAI-019 négatif, abandon documenté autorisé. | A | EF-015, RG-033 à RG-038 |
| CA-020 | Provoquer chacun des quatre états et observer l'interface. | OFF uniquement sur désactivation ; ON pour les trois autres ; couleur adaptée et cause mise en évidence en état dégradé. | B | ETAT-001 à ETAT-004, RG-022 à RG-025 |
| CA-021 | Envoyer une série de commandes distinctes en fonctionnement nominal. | Aucun doublon, perte ou inversion imputable au routeur. | A | CL-012, RG-019 |
| CA-022 | Couper Internet sans couper Bluetooth ; envoyer une commande. | Routage indépendant d'Internet, sans exiger la lecture d'un contenu distant. | B | ENF-009, CL-013 |
| CA-023 | En profil développement, exercer démarrage, commandes, erreurs et reprise. | Événements observables journalisés localement ; pas de fausse confirmation de réception. | A | ENF-013 |
| CA-024 | Mesurer CPU, mémoire et batterie au repos et en usage représentatif. | Résultats documentés ; optimisation raisonnable sans seuil imposé. | I | ENF-005, ENF-006 |
| CA-025 | Mesurer le délai de routage et distinguer le démarrage de Spotify. | Résultats documentés sans seuil éliminatoire. | I | ENF-004 |

### 11.3 Compléments de couverture (propositions de tests, classification à confirmer si nécessaire)

| ID | Action | Résultat attendu | Références |
|---|---|---|---|
| CA-026 | Installer puis configurer pour la première fois. | Actions système manuelles guidées si nécessaires ; ON par défaut après configuration réussie ; interface minimale et cible fixe. | UC-001, RG-001, EF-009, CFG-001 à CFG-003 |
| CA-027 | Refuser ou révoquer une autorisation requise puis tenter le routage. | Erreur et demande d'action utilisateur ; absence de modification silencieuse du switch. | CL-007, ENF-015 |
| CA-028 | Tenter une commande pendant une mise à jour de Spotify. | Notification d'indisponibilité ; aucune action sur Spotify ni rejeu. | CL-014, RG-021 |
| CA-029 | Simuler une erreur interne Spotify après réception. | Le routeur ne modifie pas le comportement de Spotify. | CL-006, RG-018 |
| CA-030 | Si disponible, émettre une commande identique depuis une autre source puis un signal non pris en charge. | Même routage pour le signal pris en charge ; natif pour l'autre ; aucune obligation de développer la compatibilité spécifique à cette source. | EF-012, EF-013, DEC-020 |
| CA-031 | Examiner les permissions, flux de données et dépendances. | Autorisations justifiées, aucune collecte/transmission de données personnelles, aucune dépendance superflue. | ENF-008, ENF-011, ENF-015 |
| CA-032 | Laisser Spotify changer de disponibilité sans commande ni Scan. | Aucune surveillance périodique ni actualisation proactive exigée ; dernier état constaté conservé. | RG-030 à RG-032 |

## 12. Registre des études de faisabilité

Tous les points sont ouverts. Vérifier les contraintes dans la documentation officielle Android, puis confronter les résultats à OxygenOS 15 et aux équipements réels. Ne pas considérer une API documentée comme une preuve de compatibilité effective.

| ID | Étude attendue |
|---|---|
| FAI-001 | Interception des commandes indépendamment de la cible native. |
| FAI-002 | Redirection sélective des trois commandes vers Spotify. |
| FAI-003 | Transmission à Spotify inactive, y compris démarrage si nécessaire. |
| FAI-004 | Préservation du traitement natif des commandes non prises en charge. |
| FAI-005 | Ancien besoin de distinguer l'intention Lecture/Pause : retiré. Ne pas réintroduire cette distinction. |
| FAI-006 | Activation automatique au démarrage du téléphone. |
| FAI-007 | Fonctionnement en arrière-plan et écran verrouillé. |
| FAI-008 | Paramètres batterie et autres réglages nécessaires. |
| FAI-009 | Reprise après interruption involontaire. |
| FAI-010 | Autorisations initiales nécessaires et gestion des révocations. |
| FAI-011 | Détection et signalement des interruptions involontaires. |
| FAI-012 | Validation réelle sous OxygenOS 15, efficacité du verrouillage manuel et des réglages système. |
| FAI-013 | Notification de reprise cliquable en cas d'interruption involontaire. |
| FAI-014 | Situations sans possibilité d'alerte ; distinguer interruptions volontaires et involontaires dans la mesure possible. |
| FAI-015 | Exclusivité : empêcher la livraison native à une autre application des commandes interceptées. |
| FAI-016 | Évolution : identifier les applications multimédias installées. |
| FAI-017 | Évolution : liste des applications installées à défaut de classification exploitable. |
| FAI-018 | Évolution : compatibilité avec d'autres cibles. |
| FAI-019 | Scan pertinent sans commande multimédia ; abandon autorisé si non faisable. |

Points transversaux à étudier : correspondance réelle des signaux Garmin/casque avec les trois commandes ; conservation du sens et de l'ordre ; détection des erreurs de livraison et distinction entre envoi et réception ; détection à la demande de l'absence ou de la mise à jour de Spotify ; reprise lors d'une nouvelle commande après indisponibilité ; absence d'interférence avec Bluetooth. Aucun filtrage de provenance demandé.

### 12.1 Sources officielles à consulter lors de la faisabilité

- Gestion des boutons multimédias : https://developer.android.com/media/legacy/media-buttons
- Référence KeyEvent : https://developer.android.com/reference/android/view/KeyEvent
- Cycle de vie des processus : https://developer.android.com/guide/components/activities/process-lifecycle
- Optimisations Doze et App Standby : https://developer.android.com/training/monitoring-device-state/doze-standby
- Changements de comportement Android 15 (dont arrêt forcé) : https://developer.android.com/about/versions/15/behavior-changes-all

Ces liens sont des pistes documentaires, non une nouvelle validation technique dans ce livrable.

## 13. Passage à l'étape suivante

L'analyse fonctionnelle est clôturée après validation utilisateur du 7 décembre 2026. L'agent de faisabilité doit produire un bilan argumenté par exigence et point FAI, avec les preuves documentaires, limites, risques, paramètres manuels nécessaires et arbitrages éventuels. Les critères complémentaires CA-026 à CA-032 constituent une proposition de couverture, pas de nouvelles décisions fonctionnelles ni de nouvelles classifications bloquantes. Les modèles et versions exacts des appareils et applications de référence restent à relever. La faisabilité n'est pas démontrée ; aucune architecture ni implémentation n'est prescrite. Ne pas commencer le développement avant validation de la faisabilité.
