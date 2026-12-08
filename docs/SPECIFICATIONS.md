# SPECIFICATIONS — Relais multimédia Android pour Garmin

- Version : 2.0 — référentiel fonctionnel consolidé de la V0
- Date : 8 décembre 2026
- Phase : consolidation après prototypes V0.1 à V0.5 et arbitrages ARB-01 à ARB-12 validés par l'utilisateur.
- Remplace le référentiel V1.0 du 7 décembre 2026 ; celui-ci et les documents de faisabilité restent inchangés.
- Statut : besoin fonctionnel consolidé ; fin des prototypes acceptée. La recette du produit reste à effectuer. Ce document ne constitue pas une conception détaillée ni une instruction de développement.

## 1. Objet et conventions

Définir le résultat attendu, les limites acceptées et les critères de recette du produit V0. Les décisions utilisateur les plus récentes prévalent. Les identifiants historiques sont conservés pour permettre la comparaison avec V1.0 ; les éléments retirés restent tracés. Les essais des prototypes établissent une faisabilité dans des conditions données et non la conformité d'un produit définitif.

Respecter `PROJECT_INSTRUCTIONS.md` : simplicité, fiabilité, maintenabilité, APIs Android publiques documentées, dépendances strictement nécessaires, Maven pour la gestion des packages lorsqu'elle est nécessaire. Aucun choix de langage, de découpage interne, de mécanisme de build ou de cycle de vie détaillé n'est imposé ici. Ne pas modifier une décision validée sans justification et approbation.

## 2. Contexte et objectifs

Après disparition de la session Spotify, Garmin Connect peut ne plus détecter de source musicale exploitable et ouvrir une autre application précédemment utilisée. Les essais montrent qu'une session multimédia de secours peut être sélectionnée par Garmin et recevoir ses commandes Play/Pause. Le produit complète le comportement natif, sans interception globale ni sélection forcée de Spotify.

| ID | Objectif | Périmètre |
|---|---|---|
| OBJ-001 | Quand aucune autre source n'est détectée par Garmin, fournir une source de secours qui prend systématiquement le relais si l'application est ON et opérationnelle ; traiter Play/Pause reçus par cette source. | V0 |
| OBJ-002 | Démarrer Spotify si nécessaire à la reprise de lecture sur commande reçue. | V0 |
| OBJ-003 | Préserver le fonctionnement natif Play/Pause/volume et les connexions des autres équipements ; accepter la perte de commandes secondaires sur le relais. | V0 |
| OBJ-004 | Permettre ultérieurement de configurer la cible. | Évolution |
| OBJ-005 | Respecter la sélection native de Garmin ; refléter l'état de lecture réel de Spotify lorsque le relais lui est associé. Les changements de source ultérieurs ne sont pas pilotés par le relais. | V0 |

## 3. Périmètre

### 3.1 Inclus

Cible fixe Spotify ; session de secours Garmin ; Play et Pause explicites ; démarrage Spotify sur commande reçue ; exception Pause sans session ; synchronisation de l'état réel Spotify ; autonomie après configuration ; restauration native après démarrage du téléphone et interruption si possible ; activation persistante ; interface minimale avec quatre états et motifs des erreurs détectées ; diagnostic de développement ; non-régression des autres équipements pour lecture, pause, volume et connexion automatique.

Environnement impératif : OnePlus Nord CE 3 Lite 5G, OxygenOS 15 (Android 15/API 35 ; build relevé en V0.1 : CPH2465_15.0.0.2000(EX01C10P02)), Garmin Fenix E avec Garmin Connect, Spotify. Canal+ sert de lecteur concurrent. Casque Bluetooth de référence à identifier précisément lors de la recette ; versions applicatives à consigner. Les autres équipements ne sont pas des cibles de relais obligatoires.

Configuration manuelle admise : accès aux notifications, autorisation d'affichage par-dessus les autres applications, verrouillage de l'application dans les récents pour favoriser son maintien en arrière-plan. Aucun overlay ne doit être créé. Pas de modification des connexions Bluetooth par le relais.

### 3.2 Exclus de la V0

Interception globale, imposition de la cible Spotify à Garmin lorsqu'une autre source est sélectionnée, contrôle des changements de source, toggle distinct Lecture/Pause, Suivant/Précédent/Arrêt et autres commandes secondaires, relais spécifique aux autres équipements, gestion Bluetooth, choix de cible, métadonnées titre/artiste et cache associé, Scan manuel, notifications d'erreur ou de relance, surveillance périodique de Spotify, télémétrie, écran de journaux obligatoire, mécanisme de maintien en vie disproportionné. Pas de mode diagnostic configurable en production : les modes des prototypes ne sont pas des fonctions du produit.

## 4. Registre des décisions

| ID historique | Décision applicable en V2.0 |
|---|---|
| DEC-001 | Spotify unique cible V0. |
| DEC-002 | Révisée : ne pas détourner les commandes adressées directement à un autre lecteur. |
| DEC-003 | Démarrage de Spotify si nécessaire sur commande admissible reçue. |
| DEC-004 | Fonctionnement premier plan/arrière-plan, y compris téléphone verrouillé. |
| DEC-005 | Cible configurable hors V0. |
| DEC-006 | Révisée : Play et Pause explicites utilisés par Garmin ; toggle distinct hors V0. |
| DEC-007 | Révisée : Play sans session et Pause sans session confirmée suivent le parcours de démarrage et Play. |
| DEC-008 | Autonomie native raisonnable ; risques de persistance résiduels acceptés. |
| DEC-009 | Interface minimale : interrupteur, cible fixe, état et erreur constatée ; aucun Scan en V0. |
| DEC-010 | OxygenOS 15 environnement de référence. |
| DEC-011 | Autorisations manuelles acceptées, notamment accès notifications et affichage par-dessus les autres applications. |
| DEC-012 | Configuration manuelle des paramètres Android acceptée. |
| DEC-013 | Verrouillage manuel du relais dans les applications récentes à intégrer à la configuration. Balayage volontaire négligeable, non bloquant. |
| DEC-014 | Risque de panne silencieuse accepté pour V0 ; alertes reportées. |
| DEC-015 | Conserver le sens de Play/Pause sauf exception explicite Pause sans session confirmée. |
| DEC-016 | Réglages manuels batterie acceptables si un besoin réel est établi ; aucune exemption nouvelle exigée. |
| DEC-017 | Notification cliquable de relance reportée en évolution éventuelle. |
| DEC-018 | Garmin prioritaire et seul périmètre de relais obligatoire ; non-régression des autres matériels pour Play/Pause/volume et connexion automatique. |
| DEC-019 | Révisée : OFF est la désactivation normale ; restauration native constatée après force-stop acceptée comme limite non bloquante. Aucun traitement spécifique exigé. |
| DEC-020 | Commandes Garmin seules dans le périmètre fonctionnel ; aucune compatibilité supplémentaire à développer. Le filtrage technique par provenance n'est pas prescrit ; non-régression obligatoire. Perte de commandes secondaires acceptée. |
| DEC-021 | Interrupteur seul paramètre utilisateur V0. |
| DEC-022 | Intervention manuelle possible pour chaque paramètre système nécessaire. |
| DEC-023 | Position = intention utilisateur ; couleur et message = état opérationnel constaté. |
| DEC-024 | Compatibilité OxygenOS 15 impérative. |
| DEC-025 | Diagnostic au minimum en développement ; production facultative selon impact. |
| DEC-026 | Scan retiré, conservé comme idée d'évolution de faible priorité. |
| DEC-027 | Aucun seuil chiffré de performance ou ressources. |
| DEC-028 | Sans objet pour V0 : abandon du Scan pour utilité insuffisante, pas pour impossibilité démontrée. |

### 4.1 Décisions nouvelles et traçabilité

| ID | Décision | Origine |
|---|---|---|
| DEC-029 | Session de secours plutôt qu'interception globale ; prise de relais attendue en absence de source détectée par Garmin. | V0.2, ARB-01 |
| DEC-030 | Ne pas interférer avec le pilotage direct d'un lecteur réel ; changement de source par Garmin accepté. | V0.2/V0.4, ARB-01 |
| DEC-031 | Pilotage Spotify direct ou via relais accepté. | V0.4 |
| DEC-032 | Play et Pause Garmin constituent le périmètre obligatoire. | V0.4, ARB-02/03 |
| DEC-033 | Exception Pause vers Play uniquement si absence de session Spotify confirmée par consultation réussie. | V0.4 |
| DEC-034 | Spotify source de vérité de l'état de lecture. | V0.4 |
| DEC-035 | Validation de l'exception Pause sans session différée, non bloquante. | T-015 |
| DEC-036 | Aucun correctif du balayage volontaire des récents exigé. | T-016 |
| DEC-037 | Privilégier la récupération native et accepter les risques résiduels ; réévaluation après usage en production. | V0.5, ARB-06 |
| DEC-038 | Écart force-stop T-023 accepté non bloquant. | T-023 |
| DEC-039 | Préserver les traitements natifs Garmin (transport/affichage), pas de duplication ni de protocole spécifique. | V0.4 |
| DEC-040 | Titre/artiste et dernier couple connu reportés ; ne pas fermer la possibilité de les intégrer, sans développer d'infrastructure anticipée. | V0.4, ARB-11 |
| DEC-041 | Toute commande concurrente pendant une tentative en cours est ignorée. | ARB-05 |
| DEC-042 | Notifications d'erreur et de relance reportées ; état et motif dans l'interface conservés. | ARB-07 |
| DEC-043 | Fin des prototypes ; vérifications restantes en recette/usage naturel, sans nouvelle campagne de POC. | ARB-12 |

## 5. Exigences fonctionnelles

| ID | Exigence |
|---|---|
| EF-001 | Restaurer automatiquement le relais après redémarrage, au plus tôt lorsque les prérequis sont disponibles après le premier déverrouillage, si l'intention est ON. Pas d'exigence Direct Boot ; risque de récupération native accepté. |
| EF-002 | Fonctionner en arrière-plan. |
| EF-003 | Fonctionner téléphone verrouillé. |
| EF-004 | Ne nécessiter aucune ouverture manuelle récurrente en usage normal après configuration et verrouillage dans les récents ; limites exceptionnelles acceptées. |
| EF-005 | Préserver connexion, déconnexion, reconnexion et connexion automatique natives des équipements, seuls ou ensemble. |
| EF-006 | Après interruption involontaire, privilégier la récupération automatique native ; si non récupéré, relance manuelle possible. Pas de garantie d'alerte ni de permanence absolue en V0. |
| EF-007 | Permettre activation et désactivation manuelles, persistantes. |
| EF-008 | Afficher intention ON/OFF et état opérationnel constaté, avec motif visible en état dégradé. |
| EF-009 | Afficher Spotify comme cible non modifiable. |
| EF-010 | Traiter les commandes explicites Play/Pause Garmin reçues par le relais selon §7 ; exception Pause sans session confirmée. |
| EF-011 | Ne pas modifier les traitements internes de Spotify. |
| EF-012 | Limiter le périmètre de prise en charge obligatoire aux événements Play/Pause Garmin ; ne pas imposer de prise en charge d'autres sources. |
| EF-013 | Préserver le pilotage natif des lecteurs réels et accepter l'indisponibilité des commandes secondaires lorsque le relais est sélectionné. Préserver le volume natif. |
| EF-014 | Assurer le relais Garmin Fenix E et la non-régression Play/Pause/volume/connexion automatique des autres équipements de référence. |
| EF-015 | Retirée de V0 : Scan, évolution éventuelle. |
| EF-016 | Fournir une session de secours sélectionnée par Garmin en absence d'autre source détectée dans le scénario de référence ; ne pas forcer une sélection si une autre source est détectée. |
| EF-017 | Lorsque le relais est associé à Spotify, présenter son état réel de lecture à Garmin ; revenir à un état de secours prêt à recevoir Play en l'absence de session associée. |
| EF-018 | Ignorer les commandes concurrentes durant une tentative en cours, sans mise en attente ni rejeu. |

## 6. Cas d'utilisation

Acteurs : utilisateur, Android, Garmin Connect, Garmin, relais, Spotify et autres équipements/lecteurs. La sélection native reste externe au relais. L'envoi d'une commande n'est pas une preuve de réception ni d'exécution audible.

| ID | Situation et déclencheur | Résultat attendu |
|---|---|---|
| UC-001 | Première configuration | Expliquer les autorisations et le verrouillage des récents ; vérifier les prérequis observables ; ON par défaut après succès. Aucun déclenchement de lecture. |
| UC-002 | ON ; commande Play/Pause reçue ; session Spotify exploitable | Transmettre une fois à Spotify, conserver le sens explicite et suivre l'état réel. |
| UC-003 | ON ; commande Play/Pause reçue ; absence de session Spotify confirmée | Ouvrir Spotify si nécessaire, attendre disponibilité, envoyer Play une fois ; en cas d'échec, état dégradé, ni autre cible ni rejeu. |
| UC-004 | Commande secondaire | Aucun traitement obligatoire par le relais ; perte acceptable lorsqu'il est sélectionné. Ne pas intervenir sur le chemin natif ; volume préservé. |
| UC-005 | Activation depuis OFF | Vérifier les conditions, rétablir la source de secours si possible ; aucun redémarrage téléphone ni lancement Spotify spontané. |
| UC-006 | Désactivation depuis ON | OFF persistant, disparition du relais, annulation des tentatives non terminées sans rejeu ; retour natif. |
| UC-007 | Redémarrage téléphone | Restaurer l'intention ; disponibilité automatique si ON et Android permet la récupération après premier déverrouillage ; OFF reste OFF. Aucun lancement Spotify spontané. |
| UC-008 | Crash ou interruption involontaire | Récupération native si possible, état opérationnel actualisé lorsqu'observable ; relance manuelle sinon. |
| UC-009 | Interruption non résolue | Réouverture manuelle : constater état et prérequis, restaurer si possible. Notification de relance hors V0. |
| UC-010 | Consultation de l'interface | Interrupteur, cible, état et motif dégradé ; aucune commande de lecture déclenchée par l'ouverture. |
| UC-011 | Connexion/déconnexion/reconnexion d'un équipement, coexistence | Comportement Bluetooth natif préservé ; activation inchangée. |
| UC-012 | Arrêt forcé volontaire | Aucun mécanisme spécifique de relance/alerte ; éventuelle restauration Android acceptée. OFF est le moyen normal de désactiver. |
| UC-013 | Scan | Retiré de V0. |
| UC-014 | Spotify change d'état pendant association | Présenter l'état constaté sans commande supplémentaire. |
| UC-015 | Session Spotify associée disparaît | Revenir à l'état de secours ; aucune commande sur un nouveau lecteur sans demande. |
| UC-016 | Garmin ne détecte aucune autre source | La session de secours opérationnelle devient la source de Garmin dans le scénario de référence. |
| UC-017 | Garmin sélectionne Spotify ou un autre lecteur | Laisser le pilotage natif ; ne pas corriger le changement de source. |
| UC-018 | Commande reçue pendant une tentative en cours | Ignorer la commande concurrente ; ni file, ni rejeu, ni changement de cible. |

## 7. Règles de gestion

| ID | Règle |
|---|---|
| RG-001 | ON par défaut après configuration initiale réussie. |
| RG-002 | OFF : comportement natif, aucune session de relais opérationnelle. |
| RG-003 | Persister l'intention après fermeture de l'interface. |
| RG-004 | Persister l'intention après redémarrage. |
| RG-005 | Réactivation sans redémarrage téléphone. |
| RG-006 | Intervention uniquement si ON et prérequis applicables réunis. |
| RG-007 | Traiter les Play/Pause Garmin reçus par le relais. |
| RG-008 | Périmètre Garmin uniquement ; pas de traitement spécifique aux autres matériels. Aucun filtre de provenance prescrit à ce stade. |
| RG-009 | Ne pas modifier la sélection native ; l'état Spotify sert à la présentation fidèle et à la disponibilité, non à imposer une cible. |
| RG-010 | Conserver le sens explicite de Play/Pause sauf RG-011. |
| RG-011 | Absence de session Spotify confirmée : Play ou Pause reçu conduit au parcours de démarrage/reprise et envoi de Play. Ne pas convertir Pause si session présente mais transitoire, accès impossible ou ambiguïté. |
| RG-012 | Commandes secondaires hors V0 ; leur perte est acceptable sur le relais, volume natif préservé. |
| RG-013 | Aucun changement des traitements internes Spotify. |
| RG-014 | Aucun mécanisme spécifique de réaction au force-stop ; restauration native éventuelle acceptée. |
| RG-015 | Une commande traitée par le relais est adressée uniquement à Spotify, au plus une fois ; aucune garantie d'exclusivité globale Android. |
| RG-016 | Présence de Spotify nécessaire au fonctionnement du relais. |
| RG-017 | Signaler l'absence constatée de Spotify dans l'interface. |
| RG-018 | Pas de gestion corrective des erreurs internes de Spotify. |
| RG-019 | Traiter les commandes successives admissibles hors tentative en cours ; ignorer toutes les commandes concurrentes pendant une tentative, sans file ni rejeu. |
| RG-020 | Le relais ne nécessite pas Internet. |
| RG-021 | Mise à jour Spotify : aucune action spécifique ; afficher un échec détecté, sans notification. |
| RG-022 | Distinguer état opérationnel et activation demandée. |
| RG-023 | Une erreur ou indisponibilité ne modifie pas ON. |
| RG-024 | Adapter la couleur de l'interrupteur à l'état. |
| RG-025 | Mettre en évidence le motif d'erreur/indisponibilité dans l'interface. |
| RG-026 | Échec de commande : aucun autre destinataire choisi par le relais. |
| RG-027 | Aucun rejeu automatique de commande échouée ou ignorée. |
| RG-028 | Échec constaté : signalement dans l'interface ; notifications reportées. |
| RG-029 | Nouvelle commande admissible en état dégradé : nouvelle tentative si possible ; Normal si conditions opérationnelles constatées. |
| RG-030 | État actualisé sur contrôles de configuration/activation/consultation, commandes et événements pertinents observables. |
| RG-031 | Pas de polling permanent ; suivi événementiel de l'état Spotify associé autorisé. |
| RG-032 | État opérationnel = dernier constat, non garantie future ; état de lecture publié fondé sur Spotify, sans succès supposé. |
| RG-033 à RG-038 | Retirées de V0 : règles Scan. |
| RG-039 | En absence d'autre source détectée par Garmin, la source de secours opérationnelle doit être sélectionnée dans le scénario de référence. Aucun forçage de priorité ni contournement de Garmin. |
| RG-040 | En cas de sélection directe d'un lecteur réel, ne pas détourner les commandes ; accepter les changements de source Garmin ultérieurs. |
| RG-041 | En cas d'état Spotify transitoire, attendre une session exploitable dans une durée bornée ; ne pas assimiler à l'absence de session. Accès impossible ou ambiguïté : échec sans choix arbitraire. |
| RG-042 | Une tentative s'achève dans un délai borné. Distinguer demande de lancement, disponibilité de la session, envoi et état observé ; aucun succès de réception/exécution fictif. |
| RG-043 | Publier l'état réel de Spotify quand associé ; sans session associée, état de secours PAUSED prêt à recevoir Play. Pas de lecture artificielle ni de génération de commande lors d'un changement d'état. |
| RG-044 | Disparition/remplacement de session : ne pas envoyer sur une nouvelle session sans nouvelle demande ; état de secours si association perdue. |
| RG-045 | Ouverture d'interface, restauration, activation ou simple changement d'état ne déclenche jamais Play. |

### 7.1 Matrice de traitement

| Situation | Play Garmin reçu par relais | Pause Garmin reçu par relais |
|---|---|---|
| ON, session Spotify exploitable | Play une fois | Pause une fois |
| ON, absence de session confirmée | Ouvrir Spotify si nécessaire, attendre, Play une fois | Même parcours, exception validée |
| ON, session présente transitoire | Attendre disponibilité pour Play | Attendre disponibilité pour Pause, sans conversion |
| Accès impossible / ambiguïté | Aucun choix arbitraire ; échec constaté | Idem, sans conversion |
| Tentative en cours | Ignorer | Ignorer |
| OFF | Natif, pas de relais | Natif, pas de relais |
| Lecteur réel sélectionné directement | Natif | Natif |

Toggle distinct et autres commandes secondaires : aucun traitement exigé par le relais. Volume : conserver le natif. Autres matériels : pas de mécanisme de secours exigé, mais aucune régression Play/Pause/volume/connexion automatique imputable au produit.

## 8. Configuration et interface

| ID | Paramètre | Valeur | Modifiable |
|---|---|---|---|
| CFG-001 | Activation | ON après première configuration réussie ; intention persistante | Oui |
| CFG-002 | Cible | Spotify | Non |
| CFG-003 | Commandes | Play/Pause Garmin ; aucun réglage ou affichage de liste | Non |

Prérequis de configuration : Spotify installé ; accès aux notifications accordé manuellement (uniquement utilisé pour accès aux sessions, aucun contenu de notification exploité) ; autorisation d'affichage par-dessus les autres applications accordée manuellement (pour lancement en arrière-plan, aucune fenêtre créée) ; verrouillage du relais dans les récents à effectuer et expliquer. Ne pas confondre ce dernier avec verrouillage de l'écran ni protection absolue contre arrêt forcé. Aucune exemption batterie supplémentaire ni permission de notification de relance imposée pour V0. La vérification automatique du verrouillage des récents n'est pas exigée.

### 8.1 États fonctionnels

| ID | État | Position | Couleur illustrative | Message |
|---|---|---|---|---|
| ETAT-001 | Normal | ON | Vert | Relais disponible selon dernier constat |
| ETAT-002 | Désactivé | OFF | Gris | Relais désactivé |
| ETAT-003 | Erreur | ON | Rouge | Cause constatée (ex. autorisation manquante, Spotify absent) |
| ETAT-004 | Indisponible | ON | Orange | Motif temporaire constaté (ex. liaison indisponible, délai expiré) |

Teintes exactes non imposées. Le switch représente la volonté de l'utilisateur, pas la disponibilité. Absence de session Spotify seule = situation normale du secours, non une erreur. Ne pas afficher PLAYING/PAUSED comme état opérationnel de l'application. Normal ne garantit ni une session Spotify présente ni la sélection future de Garmin. OFF est une décision utilisateur ; possible depuis tout état ON. Vérifier les prérequis observables à l'ouverture et à l'activation ; actualiser lors des événements pertinents. Aucun bouton Scan, aucune notification d'erreur ou de relance en V0. Ne pas promettre un signalement depuis un processus mort.

### 8.2 Évolutions hors V0

| ID | Évolution | Conditions |
|---|---|---|
| EVO-001 | Cible configurable parmi applications multimédias, à défaut applications installées | FAI-016 à 018 ; aucune implémentation anticipée. |
| EVO-002 | Titre/artiste sur le lecteur natif Garmin et cache persistant minimal du dernier couple connu | Spotify source de vérité ; distinguer dernier connu et lecture actuelle ; pas d'historique, télémétrie, polling ni duplication des traitements Garmin. Préserver la possibilité d'intégrer, sans créer de structure dédiée prématurée. |
| EVO-003 | Notification d'erreur détectée ou de relance après interruption détectable | À réexaminer selon usage réel ; faisabilité distincte pour processus mort. |
| EVO-004 | Scan manuel | Faible priorité, utilité à démontrer. |
| EVO-005 | Amélioration ciblée de l'autonomie | Uniquement si défaut récurrent en production ; aucun mécanisme supplémentaire exigé aujourd'hui. |

## 9. Cas limites

| ID | Situation | Comportement attendu |
|---|---|---|
| CL-001 | Spotify absent | Erreur constatée ; relais non opérationnel, ON conservé si déjà demandé. |
| CL-002 | Spotify désinstallé | Erreur lors d'un constat applicable ; pas de surveillance périodique. |
| CL-003 | Spotify sans session | Cas normal ; parcours RG-011 sur commande reçue. |
| CL-004 | Lancement impossible | État dégradé et motif ; aucune autre cible ni rejeu. |
| CL-005 | Transmission impossible / confirmation absente | État dégradé et motif ; ON conservé, pas de succès fictif, ni rejeu ni notification. |
| CL-006 | Erreur interne Spotify | Aucune action corrective interne. |
| CL-007 | Autorisation manquante/révoquée | État dégradé ; action utilisateur indiquée dans l'interface. |
| CL-008 | Crash relais | Récupération native si possible ; sinon relance manuelle. |
| CL-009 | Interruption système | Même principe, risques résiduels acceptés. |
| CL-010 | Arrêt forcé | Restauration native possible et acceptée ; OFF est la désactivation normale. |
| CL-011 | Commande secondaire reçue par relais | Perte acceptable ; ne pas annoncer un traitement non disponible. |
| CL-012 | Commandes successives ou concurrentes | Hors tentative, traitement normal ; durant tentative, concurrentes ignorées définitivement. |
| CL-013 | Internet absent | Aucun traitement spécifique du relais ; lecture de contenu distant non garantie. |
| CL-014 | Mise à jour Spotify | Aucun traitement spécifique ; motif d'échec constaté dans l'interface. |
| CL-015 | Session présente mais transitoire | Attendre dans une durée bornée ; pas de conversion Pause. |
| CL-016 | Accès sessions indisponible / ambiguïté | Ne pas conclure à l'absence de session ni déclencher arbitrairement une lecture. |
| CL-017 | Session associée détruite/remplacée | Retour secours ; aucune commande sans nouvelle demande. |
| CL-018 | État de lecture inconnu | Ne pas annoncer une lecture confirmée fictive. |
| CL-019 | Balayage volontaire des récents | Risque accepté non bloquant ; aucun correctif spécifique. |
| CL-020 | Garmin ouvre seulement l'interface | Aucune commande Play implicite. |

## 10. Exigences non fonctionnelles

| ID | Exigence | Priorité |
|---|---|---|
| ENF-001 | Autonomie durable en usage normal, risques exceptionnels acceptés. | Haute |
| ENF-002 | Récupération native lorsque possible, sans persistance maximale. | Haute |
| ENF-003 | Alertes de panne reportées ; motif visible si erreur observable. | Évolution pour alertes |
| ENF-004 | Éviter délais inutiles, sans seuil de latence. | Basse |
| ENF-005 | Minimiser consommation énergétique. | Haute |
| ENF-006 | Minimiser CPU/mémoire. | Haute |
| ENF-007 | OxygenOS 15. | Impérative |
| ENF-008 | Aucune collecte/transmission de données personnelles ; aucun contenu de notification ou de média exploité/journalisé en V0. | Haute |
| ENF-009 | Relais indépendant d'Internet. | Haute |
| ENF-010 | Interface minimaliste et lisible. | Haute |
| ENF-011 | Simplicité, maintenabilité, dépendances strictement utiles. | Haute |
| ENF-012 | Ne pas fermer les évolutions cible et métadonnées, sans infrastructure anticipée. | Moyenne |
| ENF-013 | Diagnostic local en développement : cycle de vie, commandes, tentative/résultat observable, état, autorisations, reprise. Aucun contenu de notification ou titre/artiste. | Haute |
| ENF-014 | Non-régression native Play/Pause/volume et connexions des autres équipements ; perte des commandes secondaires acceptée sur le relais. | Haute |
| ENF-015 | Autorisations strictement nécessaires. | Haute |

Pas de seuil chiffré latence/CPU/mémoire/batterie ; mesures indicatives, pas d'optimisation prématurée. Pas de télémétrie ni écran de journaux obligatoire. Aucun nouveau watchdog, service de maintien, polling, contournement d'Android ou permission supplémentaire justifié à ce stade. Les choix détaillés relèvent d'une phase distincte, sur la base de la V0.5.

## 11. Critères d'acceptation et recette

B = bloquant pour la recette ; A = écart à examiner avec l'utilisateur ; I = indicatif ; D = validation différée explicitement acceptée ; R = retiré de V0. Les classes nouvelles ci-dessous traduisent les arbitrages, sans prétendre qu'un test du POC vaut recette du produit. En cas d'écart sur un critère B, soumettre le résultat à l'utilisateur. Ne pas modifier seul le périmètre. Relever versions, matériel, réglages, conditions et résultats. Comparer les comportements natifs avec une référence OFF. Distinguer envoi, état Spotify observé et exécution audible.

| ID | Critère de recette consolidé | Classe | Acquis / limite du POC |
|---|---|:---:|---|
| CA-001 | Fonctionnement du scénario principal sur OxygenOS 15 de référence. | B | Démontré dans les conditions testées. |
| CA-002 | Garmin sans autre source détectée sélectionne le relais opérationnel ; Play déclenche Spotify ; Pause/Play fonctionnent ensuite directement ou via relais. | B | T-007/009/011ter/017/018 favorables ; disparition naturelle prolongée à observer. |
| CA-003 | Casque et autres matériels de référence : aucune régression Play/Pause/volume par rapport à OFF. Pas d'obligation de relais spécifique. | B | Commandes casque non validées. |
| CA-004 | Play reçu sans session Spotify : démarrage si nécessaire puis Play unique ; exception Pause sans session conservée (validation différée). | B / D | Play démontré ; T-015 non concluant, report accepté pour Pause. |
| CA-005 | Garmin pilotant directement un lecteur réel : aucun détournement ; changements de source ultérieurs acceptés. | B | T-008, T-013 accepté, T-018. |
| CA-006 | Play/Pause explicites traités fidèlement hors exception RG-011 ; toggle distinct hors V0. | B | T-017 favorable. |
| CA-007 | Volume et commandes natives des lecteurs réels préservés ; perte des commandes secondaires sur relais acceptée. | B | Couverture volume à compléter. |
| CA-008 | OFF persistant, disparition du relais et retour natif ; ON sans redémarrage ni doublon. | B | OFF/ON éprouvé. |
| CA-009 | Redémarrage ON/OFF : intention conservée, restauration native attendue après premier déverrouillage si possible ; aucune lecture spontanée. | A | T-020/bis exécutés selon bilan, résultats détaillés non disponibles ; risque accepté. |
| CA-010 | Commandes depuis Garmin avec téléphone verrouillé. | B | T-017 notamment. |
| CA-011 | Connexion, déconnexion, reconnexion et connexion automatique des équipements, seuls puis ensemble ; aucune régression imputable au relais. | B | T-018 favorable ; couverture complète à vérifier. |
| CA-012 | Interface fermée, application protégée dans les récents : continuité en usage normal, intention persistante, pas de réouverture récurrente. | B | Arrière-plan démontré ; V0.5 conçue pour découplage ; balayage volontaire exclu. |
| CA-013 | Crash isolé : vérifier récupération native et absence de doublon/rejeu. | A | T-021 validé selon bilan. Risques résiduels acceptés. |
| CA-014 | Interruption involontaire : observer récupération native si possible ; absence d'alerte acceptée. | I | T-022 non concluant. Pas de nouvelle simulation imposée. |
| CA-015 | Arrêt forcé : documenter le comportement natif, sans mécanisme spécifique ni lancement Spotify spontané. OFF reste la désactivation normale. | I | T-023/bis non conforme à V1.0, écart accepté. |
| CA-016 | Spotify absent/désinstallé : état Erreur lors d'un constat applicable ; ON conservé. | A | Non démontré. |
| CA-017 | Échec de démarrage/envoi : état et motif dans interface ; pas d'autre cible ni rejeu ; pas de notification exigée. | A | Blocage BAL observé en V0.2 ; interface finale à vérifier. |
| CA-018 | Après échec et rétablissement des prérequis, nouvelle commande admissible traitée ; pas de rejeu ; Normal si succès constaté. | A | Couverture insuffisante. |
| CA-019 | Scan retiré. | R | ARB-08. |
| CA-020 | Quatre états et couleurs cohérentes ; OFF seulement sur décision utilisateur ; motif dégradé visible. | B | Recette de l'interface à effectuer. |
| CA-021 | Commandes successives hors tentative correctement traitées ; toute concurrente ignorée sans attente, doublon ou rejeu. | A | Commandes espacées validées ; concurrence à vérifier. |
| CA-022 | Relais indépendant d'Internet, sans exiger lecture d'un contenu distant. | B | Essai non documenté. |
| CA-023 | Diagnostic développement local : événements et résultats observables, sans fausse confirmation ni données média/notifications. | A | Largement démontré par traces POC. |
| CA-024 | Observation CPU/mémoire/batterie sans seuil éliminatoire. | I | T-024 partiel ; aucune anomalie manifeste, pas de mesure différentielle CPU/batterie exploitable. |
| CA-025 | Observer délais de relais et démarrage à froid, sans seuil éliminatoire. | I | T-017/018 documentés ; pas de mesure physique montre-audio. |
| CA-026 | Configuration initiale guidée, deux autorisations et verrouillage des récents expliqués ; ON après réussite ; cible fixe. | B | Recette produit. |
| CA-027 | Refus/révocation d'autorisation : état dégradé, action utilisateur indiquée, ON non modifié silencieusement. | A | Recette produit. |
| CA-028 | Mise à jour Spotify : aucune intervention spécifique ; échec constaté visible, sans rejeu. | A | Non documenté. |
| CA-029 | Erreur interne Spotify : aucun traitement correctif par le relais. | A | Recette produit. |
| CA-030 | Autres sources : pas de relais spécifique exigé ; non-régression selon CA-003/011. | B | Couverture à compléter. |
| CA-031 | Contrôler autorisations, absence de collecte/transmission de données personnelles et dépendances utiles seulement. | B | Recette/revue produit. |
| CA-032 | Aucun polling permanent ; suivi événementiel Spotify associé sans commande générée. | B | Orientation expérimentale ; à vérifier sur produit. |
| CA-033 | Session associée : état Spotify constaté reflété ; disparition de session : retour secours sans commande spontanée. | B | T-017/018 favorables. |
| CA-034 | Session transitoire, ambiguïté ou accès impossible : aucune conversion Pause abusive, aucun choix arbitraire. | A | Validation détaillée différée pour branche Pause (T-015). |
| CA-035 | Ouverture interface, restauration ON, simple événement d'état : aucun lancement spontané de Spotify. | B | T-016 et T-023 favorables sur ce point. |
| CA-036 | Usage naturel prolongé sans USB ni réouverture manuelle : observer continuité et disparition naturelle de Spotify. | A | Observation en usage réel, pas de nouvelle campagne POC. |

## 12. Bilan du registre de faisabilité

| ID | Conclusion consolidée |
|---|---|
| FAI-001 | Interception globale remplacée par secours Garmin ; sélection démontrée dans conditions observées, exigence de recette CA-002. |
| FAI-002 | Play/Pause explicites faisables via session sélectionnée ; toggle hors V0. |
| FAI-003 | Démarrage Spotify en arrière-plan démontré avec autorisation d'affichage par-dessus les autres applications. |
| FAI-004 | Préservation intégrale des commandes secondaires abandonnée ; non-régression Play/Pause/volume maintenue. |
| FAI-005 | Reste retirée : pas d'inférence d'intention ni de toggle heuristique. |
| FAI-006 | Restauration au boot : campagne exécutée, preuves détaillées T-020/bis non accessibles ; risque résiduel accepté. |
| FAI-007 | Arrière-plan, écran verrouillé et Doze forcé démontrés ; durée naturelle à observer. |
| FAI-008 | Réglages manuels acceptés, verrouillage des récents retenu ; aucune exemption batterie supplémentaire justifiée. |
| FAI-009 | Crash isolé validé ; interruption réelle système non démontrée ; risque accepté. |
| FAI-010 | Deux autorisations acceptées ; traitement des révocations à vérifier en recette. |
| FAI-011 | Détection limitée aux événements observables ; alertes reportées. |
| FAI-012 | OxygenOS 15 démontré pour scénario central ; recette complète obligatoire. |
| FAI-013 | Notification de relance reportée (EVO-003). |
| FAI-014 | Force-stop T-023 : restauration native constatée et acceptée ; pas de correction dédiée. |
| FAI-015 | Exclusivité globale sans objet ; seul Spotify destinataire des commandes relayées. |
| FAI-016 à FAI-018 | Évolution de cible différée. |
| FAI-019 | Scan retiré pour manque d'utilité après POC, non pour impossibilité démontrée (EVO-004). |

### 12.1 Sources et limites

Sources projet : PROJECT_INSTRUCTIONS.md, SPECIFICATIONS.md V1.0, FEASIBILITY_01.md à FEASIBILITY_05.md, FEASIBILITY_04_T015_DECISION.md, FEASIBILITY_04_T016_T017.md, FEASIBILITY_05_T023_DECISION.md, FEASIBILITY_05_T024.md ; arbitrages utilisateur ARB-01 à ARB-12. Les rapports BUILD, traces ADB originales et conversation « 02 - Étude de faisabilité » ne sont pas directement accessibles dans cette consolidation ; les conclusions s'appuient sur les synthèses disponibles. Ne pas présenter T-019bis, T-020/bis comme réussis sans preuve détaillée. T-022 non concluant ; T-015 différé ; T-023 écart accepté. T-017 Doze forcé ne démontre pas plusieurs heures de veille naturelle ; restauration des paramètres simulés non attestée par les sources. T-024 mesures partielles. Les risques restants sont acceptés pour arrêter les POC, pas effacés de la recette.

Références Android officielles déjà recensées pendant la faisabilité :
- https://developer.android.com/reference/android/media/session/MediaSessionManager
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls
- https://developer.android.com/reference/android/media/session/MediaController.Callback
- https://developer.android.com/reference/android/service/notification/NotificationListenerService
- https://developer.android.com/guide/components/activities/secure-bal
- https://developer.android.com/guide/components/activities/process-lifecycle
- https://developer.android.com/training/monitoring-device-state/doze-standby
- https://developer.android.com/about/versions/15/behavior-changes-all

Ces références ne garantissent pas la stratégie interne de Garmin Connect ni un comportement uniforme d'OxygenOS. Les contraintes précises seront revérifiées si nécessaire lors de la conception.

## 13. Passage à l'étape suivante

Arbitrages fonctionnels validés, campagne de prototypes close par décision utilisateur. Le présent référentiel V2.0 est le livrable de consolidation ; conserver V1.0 en historique. La phase suivante est la conception minimale du produit V0, en capitalisant sur V0.5, à engager explicitement par l'utilisateur. Ne pas anticiper les évolutions, ni ajouter un mécanisme de robustesse sans besoin établi. La recette du produit et l'observation naturelle restent nécessaires avant de déclarer la V0 opérationnelle. Aucun développement définitif autorisé par le seul présent document.
