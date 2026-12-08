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