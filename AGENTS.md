## Convention de nommage des fichiers versionnés

**OBLIGATOIRE :** tout fichier généré faisant l'objet d'un versionnement doit respecter la convention de nommage suivante :

`<nom><XXX>[<variante>_]<type>.<extension>`

- `nom` : nom générique du fichier.
- `XXX` : numéro de version sur trois chiffres, complété par des zéros à gauche.
- `variante` : information facultative permettant de distinguer plusieurs variantes.
- `type` : nature ou fonction du contenu du fichier.
- `extension` : extension correspondant au format du fichier.

En l'absence de variante, aucun séparateur supplémentaire ne doit être ajouté.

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
6. Exécuter l'ensemble des tests automatisés V0 et V1.
7. Rejouer le test manuel ayant révélé la régression.
   Si le comportement n'est pas reproductible automatiquement, cette limitation devra être justifiée et le scénario conservé dans la recette manuelle.