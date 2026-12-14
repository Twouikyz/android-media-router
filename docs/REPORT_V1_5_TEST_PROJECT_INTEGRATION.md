# Media Routeur V1.5 — Intégration du projet de tests

## Résultat

Le produit et les tests N1 restent dans `app/`. Le projet Gradle autonome est dans `tests/` et lit les sources, le manifeste, les ressources et les assets de `../app/`. Le chemin alternatif `-PproductDir` a été vérifié avec un second checkout. Les cinq expériences Robolectric ont réussi dans un clone neuf en mode normal, hors connexion et hors connexion dans l’ordre inverse. Les 50 N1 ont également réussi. Les mesures de couverture N1 et N2 sont identiques à leurs références respectives.

## Intégration Git et préservation

| Commit | Rôle |
|---|---|
| `abd9e4ecef6b72d5cabe5878353bf097921c3f97` | Dépôt produit avant le regroupement, rapport de faisabilité du POC |
| `e550a33e8898a92a64c2bcbe1a1471152c47f92d` | Historique original du dépôt de tests, conservé avec son identifiant |
| `edb1f953e326238fb615a4b9b667af04cb43d465` | Import de l’arbre sous `tests/`, avec le commit produit et le commit POC comme parents |
| `3e1aa349e982911449f7d78ce483b85201700bb4` | Adaptation des chemins et centralisation des traces et de la reproduction |
| `1e7189ce9e4b540f27e920eff37ce6aed88718f1` | Skill canonique et référentiel V1.5 versionnés à l’identique pour les nouveaux clones. Commit vérifié par clonage et exécution |

Le dépôt de tests était propre. L’import a utilisé `git subtree add --prefix=tests <ancien-dépôt-local> main` sans écrasement de l’historique, depuis un clone de travail du dépôt produit. La branche locale du produit a ensuite avancé avec `git merge --ff-only`. `git merge-base --is-ancestor e550a33 HEAD` confirme que le POC reste dans l’ascendance. `git ls-tree HEAD tests` renvoie un arbre Git ordinaire. Le dépôt d’origine est conservé. Aucune opération Git distante.

L’index préexistant a été conservé pendant l’import. Le skill, dont l’entrée indexée était vide, et le document de stratégie non suivi ont ensuite été versionnés avec leur contenu local exact dans un commit dédié. Ce sont les deux références nécessaires à la découverte du skill et à son application depuis un clone. Les modifications locales de `AGENTS.md` et `PROJECT_INSTRUCTIONS.md`, ainsi que le [registre de dette](TECHNICAL_DEBT_V1_5.md) alors non suivi, sont restées dans leur état initial.

## Organisation et fichiers

| Emplacement | Rôle après regroupement |
|---|---|
| `tests/` | Wrapper et configuration Gradle autonomes. Versions reprises du POC : Gradle 8.14.4, AGP 8.13.2, Robolectric 4.18.1, JUnit 4.13.2 et JaCoCo 0.8.13. Le seul changement de build est le chemin produit par défaut, désormais `..` depuis la racine Gradle. |
| `tests/n2/src/test/` | Les cinq expériences d’origine, fichier identique d’après le blob Git `88ffaf3d91ff021dc621bbe835bdbc58f6dde3a0`. Aucun test ajouté, modifié ou retiré. |
| `tests/AGENTS.md` et `tests/README.md` | Instructions complémentaires et lien vers la procédure commune. La jonction Windows de l’ancien dépôt n’est plus requise. |
| `tests/.gitignore` | Caches Gradle, métadonnées IntelliJ locales, `local.properties` et répertoires de build ignorés. `git check-ignore` a confirmé ces quatre catégories dans la nouvelle arborescence. |
| `docs/` | Les trois traces `test053_*_result.txt` ont été déplacées à l’identique. Lors du regroupement, les traces `test054_*_result.txt` et les rapports documentaires ont été centralisés ici. Les traces T-053 et T-054 sont désormais dans [test-results/](../test-results/). La procédure commune conserve `VEILLE-JUNIT-001`, ouverte. Les rapports XML/HTML générés restent dans les sorties indépendantes de Maven et Gradle. |

[Procédure de reproduction](SETUP_V1_5.md#projet-autonome-n2) · [Rapport historique du POC](FEASIBILITY_V1_5_ROBOLECTRIC.md) · [Stratégie de tests](TEST_STRATEGY_V1_5.md)

## Skills, instructions et IntelliJ

Avec Codex 0.177.4, `skills/list` (`forceReload: true`) a renvoyé un seul `media-router-test-strategy` activé de portée `repo` pour chacun des répertoires courants, racine et `tests/`. Le chemin était dans les deux cas `.agents/skills/media-router-test-strategy/SKILL.md` à la racine du dépôt. Le contenu rendu par `codex debug prompt-input` comporte les instructions communes à la racine, puis les instructions communes et celles de `tests/AGENTS.md` depuis `tests/`. Depuis `tests/` dans le clone neuf, le rendu confirme également la présence des deux portées et du skill. `PROJECT_INSTRUCTIONS.md` et les références sont lus à la demande du skill et des instructions du projet. [Chargement des AGENTS.md dans Codex](https://developers.openai.com/api/docs/guides/latest-model?model=gpt-5.3-codex)

Depuis `tests/` dans le clone neuf, le Tooling API Gradle a produit le modèle `IdeaProject` avec les modules `android-media-router-tests` et `n2`, et exposé `:n2:testDebugUnitTest`. Cela établit que Gradle fournit le modèle d’import autonome. L’import et l’exécution dans l’interface IntelliJ restent à vérifier.

## Vérifications N1, N2 et APK

Les N1 ont été **rejoués** pour vérifier la non-régression du regroupement, bien qu’aucun code ni test du produit n’ait changé. La commande Maven de la [procédure](SETUP_V1_5.md) a exécuté **50 tests, 50 réussites, 0 échec, 0 erreur, 0 ignoré**. Les trois classes et le POM sont inchangés. La couverture JVM avant et après est identique : **459/500 lignes**, **247/301 branches**, **78/81 méthodes**. Le périmètre JaCoCo N1 est celui du POM, sans les adaptateurs Android. [Trace Maven](../test-results/test054_n1_result.txt)

Le clone local de `1e7189c` a utilisé le wrapper et un cache Gradle initialement vide. Les trois commandes du mode normal, hors connexion et ordre inverse figurent dans la [procédure N2](SETUP_V1_5.md#projet-autonome-n2). Un quatrième lancement hors connexion avec `-PproductDir=<racine-absolue-du-checkout-initial> :n2:testDebugUnitTest` a vérifié la dérogation de chemin. Le Git du clone est resté propre après ces exécutions.

| Exécution N2 | Total / réussites / échecs / erreurs / ignorés | Temps mural | Preuve |
|---|---|---:|---|
| Normale, cache Gradle neuf, avec JaCoCo | 5 / 5 / 0 / 0 / 0 | 55,60 s | [Trace](../test-results/test054_normal_result.txt) |
| Hors connexion, tâches rejouées, avec JaCoCo | 5 / 5 / 0 / 0 / 0 | 7,72 s | [Trace](../test-results/test054_offline_result.txt) |
| Hors connexion, ordre inverse, tâches rejouées, avec JaCoCo | 5 / 5 / 0 / 0 / 0 | 7,52 s | [Trace](../test-results/test054_reverse_result.txt) |
| Checkout produit explicitement désigné, hors connexion | 5 / 5 / 0 / 0 / 0 | 6,38 s | [Trace](../test-results/test054_override_result.txt) |

Les trois rapports JaCoCo N2 donnent **279/908 lignes**, **93/468 branches** et **70/184 méthodes**, comme le POC initial. Le périmètre couvre les classes compilées du produit et exclut le framework, les Shadows et les classes de test. L’ordre inverse est observable dans la trace. Les limites du POC restent les mêmes, dont zéro livraison au `MediaSession.Callback` dans le scénario de transport. Les suites N1 et N2 conservent leurs couvertures indépendantes.

Le diff de `app/` par rapport à `f1aa06a` est vide. Le diff de `app/` et `tools/` depuis `abd9e4e` est aussi vide. La chaîne de production existante a reconstruit `app/build/test054_reference.apk`, signé en v3 avec le même certificat que l’APK V1.0. Les entrées applicatives, dont le DEX, sont identiques octet pour octet. L’inspection des 93 descripteurs de classes DEX n’a relevé aucune classe de test ni de framework de test. La dépendance reste unidirectionnelle, de `tests/` vers `app/`. [Trace APK](../test-results/test054_apk_result.txt)

Les avertissements existants sur le niveau Java 8, AGP et D8 subsistent. Les niveaux N3 et N4 restent hors périmètre. Aucun déploiement sur appareil. Le résultat est soumis à validation explicite avant la poursuite de la V1.5.
