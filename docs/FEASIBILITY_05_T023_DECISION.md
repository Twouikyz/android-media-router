# Faisabilité V0.5 — T-023 / T-023bis : arrêt forcé volontaire

Date : 8 décembre 2026. Cible : OnePlus Nord CE 3 Lite 5G, OxygenOS 15, prototype V0.5.
Statut : non-conformité constatée, risque accepté par l'utilisateur pour la faisabilité.

## Faits vérifiés

- T-023 : deux arrêts forcés depuis les paramètres Android, à 10:37:34.358 et 10:38:27.274. Android tue les PID 16974 puis 22469 et détruit les sessions 4 puis 7.
- Android redémarre SessionAccessService, PID 22469 puis 23197. Le service restaure ON/relais et les sessions 7 puis 8, actives après 444 ms puis 297 ms depuis la demande d'arrêt. Aucun lancement de l'Activity de la sonde ni commande Garmin n'est observé dans ces séquences. Pas de lancement spontané de Spotify constaté.
- À 10:38:37, destruction/reconnexion du service dans le même PID 23197 et création de la session 9. Cause précise de cette reconnexion non établie.
- T-023bis : historique des sorties : reason=10 USER REQUESTED, subreason=21 FORCE STOP pour les deux arrêts ; reason=4 APP CRASH pour T-021. Package stopped=false lors du dump ultérieur. Une session unique active PAUSED, actions=4, PID 23197 ; service lié à system, startForegroundCount=0.
- L'historique contient aussi une sortie OTHER KILLS BY SYSTEM le 7 décembre à 19:34:48 (prototype antérieur), sans preuve de récupération. Ne valide pas T-022.

## Décision utilisateur

« Après, l'utilisateur verrouille l'app... Est-ce qu'un arrêt forcé est vraiment un scénario plausible ? On note ce constat mais c'est pas bloquant »

L'arrêt forcé est possible mais considéré peu représentatif de l'usage personnel cible. Le verrouillage des récents (DEC-013) ne protège pas de l'arrêt forcé ; OFF est la désactivation normale, déjà éprouvée. La restauration après arrêt forcé reste non conforme à DEC-019 et CA-015 ; ne pas inscrire ces critères comme réussis. L'utilisateur accepte explicitement cette limite comme non bloquante. À répercuter dans la consolidation des spécifications (DEC-019, CA-015, RG-014, UC-012, FAI-014 selon pertinence), sans modifier la version de référence ici.

## Conséquences

- Conserver V0.5 sans modification. Ne pas ajouter de détection de cause de sortie, API cachée, permission ou service supplémentaire pour ce cas.
- Le diagnostic système distingue les sorties, mais l'accessibilité de la sous-cause par API publique et la fiabilité d'une décision à chaque reconnexion ne sont pas démontrées. Pas de conclusion générale sur tous les Android.
- L'état stopped=false est une observation après restauration, non une preuve du statut exact au moment du redémarrage.
- L'absence d'alerte n'est pas démontrée indépendamment ; la V0.5 ne comporte pas de mécanisme d'alerte dédié.
- Si l'utilisateur veut désactiver le relais, utiliser OFF ; si besoin de supprimer la liaison système, retirer l'accès aux notifications. Aucun contournement des réglages Android.
- T-022 reste non concluant pour la récupération après interruption système : am kill n'a pas interrompu le processus. T-021 valide le crash isolé. Aucune clôture générale de la faisabilité.

## Sources

test023_logcat.txt lignes 106–131, 213–232, 270–282 ; test023_media_session_before.txt ; test023_pid_before.txt ; test023bis_exit_info.txt ; test023bis_package.txt ; test023bis_services.txt ; test023bis_media_session.txt ; SPECIFICATIONS.md ; FEASIBILITY_05.md ; décision utilisateur du 8 décembre 2026.
