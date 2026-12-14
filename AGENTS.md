## Convention de nommage des fichiers versionnés

**OBLIGATOIRE :** tout fichier généré faisant l'objet d'un versionnement doit respecter la convention de nommage suivante :

`<nom><XXX>_[<variante>_]<type>.<extension>`

- `nom` : nom générique du fichier.
- `XXX` : numéro de version sur trois chiffres, complété par des zéros à gauche.
- `variante` : information facultative permettant de distinguer plusieurs variantes.
- `type` : nature ou fonction du contenu du fichier.
- `extension` : extension correspondant au format du fichier.

Sans variante, conserver un seul underscore entre le numéro et le type. Pour les résultats de tests, appliquer la section « Résultats de tests » de `PROJECT_INSTRUCTIONS.md`.

Exemples conformes :
- `test001_result.txt`
- `test002_result.txt`
- `test002_spotify_result.txt`
- `test002_spotify_log.txt`

Cette convention doit être systématiquement respectée lors de la génération de fichiers versionnés, sauf dérogation explicitement demandée par l'utilisateur.

Règle de traitement des régressions
Pour chaque régression détectée :
1. Identifier précisément le scénario et la cause de la régression.
2. Examiner pourquoi les tests automatisés existants ne l'ont pas détectée.
3. Ajouter ou adapter un test unitaire ou d'intégration reproduisant le défaut.
4. Vérifier que ce test échoue avant correction.
5. Corriger la régression.
6. Exécuter l'ensemble des tests automatisés de non-régression applicables, conformément aux jalons de la stratégie de tests en vigueur.
7. Rejouer le test manuel ayant révélé la régression.
   Si le comportement n'est pas reproductible automatiquement, cette limitation devra être justifiée et le scénario conservé dans la recette manuelle.

## Stratégie de tests obligatoire

Utiliser obligatoirement le skill `$media-router-test-strategy` pour toute tâche de développement, de modification du code, de test, de validation, de recette ou de livraison.

Le skill est disponible dans :

`.agents/skills/media-router-test-strategy/SKILL.md`

Appliquer la stratégie et les jalons N1 à N4 de la version concernée (`docs/TEST_STRATEGY_V1_5.md` pour la V1.5).

## Workflow projet

Appliquer le workflow Git, les règles de validation et la pérennisation des décisions définis dans `PROJECT_INSTRUCTIONS.md`. Exécuter les vérifications requises avant le commit, vérifier le push GitHub avant le rapport et attendre la validation explicite de l’utilisateur. Publier le tag d’une version finale uniquement après cette validation.

Consigner les vérifications récurrentes dans `docs/TECHNICAL_WATCH.md`. À chaque montée de version, vérifier la validation et la publication du tag final précédent. Avant les choix techniques et le début du développement, exécuter toutes les tâches de `docs/TECHNICAL_WATCH.md`, actualiser leur journal et soumettre le bilan à l’utilisateur (DEC-V15-027 et DEC-V15-028). Ne lancer aucune migration sans validation.

### Création de fichiers

Ne jamais créer de fichier vide ou de fichier d'attente destiné à être complété ultérieurement.

La création d'un fichier est autorisée uniquement si son contenu utile est rédigé immédiatement dans le cadre de la tâche en cours.

Lorsqu'un document ou un fichier relève d'une étape future, mentionner son chemin dans le document de planification correspondant, sans créer physiquement le fichier.

Ne pas versionner de fichier vide, de fichier de réservation ou de document constitué uniquement d'un titre ou de marqueurs TODO.
