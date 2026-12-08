# FEASIBILITY_05 — T-024 : observation des ressources

Date : 8 décembre 2026  
Périmètre : prototype V0.5, OnePlus / OxygenOS 15 ; CA-024 (indicatif), ENF-005 et ENF-006.  
Statut : observation réalisée, mémoire exploitable, CPU et batterie partiellement exploitables ; aucune anomalie manifeste dans les relevés. Pas de validation chiffrée de l'autonomie réelle.

## Sources

- `test024_meminfo_idle.txt` et `test024_meminfo_active.txt`
- `test024_cpuinfo_idle.txt` et `test024_cpuinfo_active.txt`
- `test024_batterystats_idle.txt` et `test024_batterystats_active.txt`

## Résultats

Même processus (PID 23197) dans les deux dumps mémoire. Une Activity dans chaque relevé.

| Indicateur | Repos | Activité |
|---|---:|---:|
| PSS total (KiB) | 39 696 | 42 020 |
| RSS total (KiB) | 147 928 | 156 384 |
| Heap alloué (KiB) | 15 223 | 15 748 |
| Swap PSS (KiB) | 203 | 110 |
| Proxy Binders | 69 | 81 |

PSS : +2 324 KiB, soit +2,27 Mio (+5,85 %). Les relevés ponctuels ne prouvent pas l'absence de fuite mémoire. Uptime des dumps mémoire : 1 631 210 ms et 1 665 610 ms, soit 34,4 s d'écart ; la durée d'une minute en lecture prévue au protocole n'est donc pas démontrée entre les deux mesures.

CPU : les deux dumps donnent la même fenêtre 10:44:24.580–10:48:59.425 (274,845 s), et 5,7 % TOTAL pour le téléphone. Le package de la sonde n'apparaît pas dans les listes CPU. Cette absence n'est pas une mesure de 0 % et il n'existe pas de fenêtre distincte d'activité dans ces captures. Dans batterystats, UID u0a39 (10039, confirmé par les dumps antérieurs) : CPU cumulé u=1,635 s et s=0,438 s ; compteur par processus distinct de 2,490 s utilisateur et 0,700 s noyau. Tous ces compteurs sont inchangés entre les captures. Ne pas les additionner ni les attribuer à la seule V0.5.

Batterie : estimation Android pour u0a39 = 0,0688 mAh (CPU) dans les deux captures. Statistiques depuis le 7 décembre à 18:05:05, trois démarrages système et 3 h 34 min 45,944 s sur batterie, identiques dans les deux dumps ; `currently on battery: false` dans les deux. Les statistiques englobent des essais antérieurs et ne permettent pas d'isoler la V0.5 ni son surcoût au repos/en activité. Les wakelocks *launch* et Icing sont listés sans durée chiffrée dans le bloc UID ; pas de preuve d'une absence absolue de wakelocks. L'absence de polling ne peut pas être démontrée par ces seuls dumps.

## Limites / risques méthodologiques

- R-T024-01 : mesures mémoire ponctuelles, sans référence OFF ni suivi de longue durée.
- R-T024-02 : réutilisation de la même fenêtre CPU ; une activité courte peut être omise ou arrondie.
- R-T024-03 : compteurs de batterie cumulatifs, alimentation USB, absence de delta sur batterie ; aucune extrapolation en mAh/jour ou en pourcentage d'autonomie.
- R-T024-04 : intervalle entre captures mémoire inférieur à la durée d'activité prévue ; pas de journal fonctionnel associé pour confirmer la durée exacte.
- Aucun seuil arbitraire ; aucun reset global de batterystats demandé.

## Conclusion et proposition

T-024 est documenté. CA-024 : observation indicative partielle, pas de mesure différentielle CPU/batterie exploitable. Aucun besoin d'optimisation ou de nouvelle version mis en évidence. Conserver V0.5 inchangée est proposé ; compléter, si nécessaire, avec des relevés espacés pendant l'usage naturel sans USB, notamment lors de l'observation d'inactivité prolongée déjà prévue, plutôt que multiplier les essais artificiels. Pas de garantie de consommation négligeable sur la durée.

La campagne d'autonomie planifiée T-019bis à T-024 a été exécutée ; la récupération après interruption système réelle (T-022) reste non démontrée, l'écart force-stop (T-023/bis) est accepté non bloquant par l'utilisateur, et l'inactivité naturelle prolongée reste à observer. La clôture globale de faisabilité nécessite la consolidation de SPECIFICATIONS.md et les arbitrages des exigences restantes. Ce document ne modifie aucune décision validée et ne vaut pas autorisation de développement définitif.
