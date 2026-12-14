# Conformité documentaire après T-055 — 14 décembre 2026

Comparaison avec main à 4ccbb27. Ce rapport indexe les règles permanentes. Les sept fichiers ci-dessous portent les décisions. Le rapport de livraison fournit le SHA publié et la vérification distante.

## Matrice de conformité

P = [PROJECT_INSTRUCTIONS.md](../PROJECT_INSTRUCTIONS.md), A = [AGENTS.md](../AGENTS.md), T = [tests/AGENTS.md](../tests/AGENTS.md), S = [skill commun](../.agents/skills/media-router-test-strategy/SKILL.md), R = [TEST_STRATEGY_V1_5.md](TEST_STRATEGY_V1_5.md), V = [TECHNICAL_WATCH.md](TECHNICAL_WATCH.md), E = [SETUP_V1_5.md](SETUP_V1_5.md).

| Règle | Fichier et section | Avant | Après |
|---|---|---|---|
| Simplicité, maintenabilité et fiabilité | P, Règles de travail communes | Présentes | Conservées, section identifiée |
| Pérennisation des décisions validées | P, Règles communes et S, Conception | Présente | Maintenue, portée toutes versions |
| Maven N1, Gradle N2/N3 | P, Organisation du dépôt et E, introduction | Gradle déjà autorisé, N3 décrit comme futur | Périmètres explicites et POC reconnu |
| Indépendance APK, N1 et projet autonome | P, Organisation du dépôt et T, Projet de tests | Présente | Maintenue, procédure N3 reliée |
| Commit, push par instruction versionnée et vérification distante | P, Workflow Git et validation | Complet | Conservé |
| Validation explicite, tag final publié et vérifié | P, Workflow Git et validation et A, Workflow projet | Présent | Relié au jalon de veille |
| Destination exclusive des résultats | P, Résultats de tests et E, Projet autonome N2 | Présente en fin de workflow | Section dédiée, historique préservé |
| Numérotation et variante facultative | P, Résultats de tests et A, Convention | Gabarit divergent des exemples | Séparateur unique sans variante |
| Référence matérielle évolutive et bloquante | P, Compatibilité et R, Référence matérielle | Dans R seulement | Politique permanente et matériel courant séparés |
| Portabilité et compatibilité facultative ailleurs | P, Compatibilité et R, Référence matérielle | Dans R seulement | Écarts consignés, assertions préservées, correction facultative |
| Étude et validation des adaptations supplémentaires | P, Compatibilité et R, Référence matérielle | Refactoring seul explicite | Toute adaptation couverte |
| DEC-V15-024, priorité de la preuve | P, Compatibilité, R § 5 et S, Contrôle des preuves | Implicite face aux objectifs de coût | Priorité et risques explicites |
| DEC-V15-025, délais | Mêmes sections | Fenêtres propres au POC | Trois usages distingués et diagnostic exigé |
| DEC-V15-026, isolation | Mêmes sections et T, Projet de tests | Principe général | Réinitialisations, protections et exceptions de persistance précisées |
| Veille JUnit indépendante des versions | V, VEILLE-JUNIT-001 et Protocole permanent | Récurrente | Texte et journal du 13 décembre conservés |
| Veille Android | V, VEILLE-ANDROID-001 | Repère T-055 uniquement | Procédure et comparaison sourcée du 14 décembre |
| DEC-V15-027, vérification effective | P, Veille permanente et V, Protocole permanent | Journalisation partielle | Analyse et historique même en cas de maintien |
| DEC-V15-028, revue complète | P, Veille permanente, A, Workflow, S, Conception et V, Protocole | Jalon absent | Après tag précédent, toutes tâches avant choix et réalisation, bilan soumis |
| Pyramide, validation, réduction des essais manuels | R §§ 2–3, 5–6 et S, Jalons | Présentes, état N3 incomplet | Jalons préservés, preuve T-055 distinguée de N4 |
| Autorisations et reprise | R § 7 et Référence matérielle, S, Contrôle des preuves | Distinction présente dans R | Prérequis et réactions produit distingués dans le skill |
| Procédure de reproduction | E, POC N3 T-055 et T, Projet de tests | Copie du profil implicite | Instance temporaire et orchestrateur précisés |

## Écarts, limites et suite

Le relevé initial ne montre aucune exclusivité Maven encore en vigueur dans ces fichiers. La correction porte sur la portée de Gradle et le statut du POC. Lors de cette revue, les traces historiques sont restées à leur emplacement. Elles sont désormais regroupées dans [test-results/](../test-results/). Le gabarit de nommage a été aligné sur les exemples. Le gain de temps ne justifie ni partage d’état ni raccourcissement d’une observation nécessaire.

La [première veille Android](TECHNICAL_WATCH.md#journal-android) recommande de conserver API 35. L’évaluation éventuelle d’une image 37.2 avec le binaire actuel et une migration de compilation sont deux décisions distinctes à soumettre. Aucun arbitrage technique nécessaire pour cette correction. Aucune montée de version ouverte.

## Vérification

Contrôle documentaire par comparaison Git, présence des décisions et des sections, vérification des liens locaux et conservation du journal JUnit. N1 non déclenché en l’absence de modification du code. N2 sans interaction modifiée ni passage de jalon. N3 sans évolution fonctionnelle ni changement Android. N4 exclu par instruction. Aucun test ajouté, modifié, supprimé ou exécuté. Couverture non remesurée, les valeurs T-055 restent historiques. Le [registre de dette](TECHNICAL_DEBT_V1_5.md), alors non suivi, a été versionné séparément après cette livraison.
