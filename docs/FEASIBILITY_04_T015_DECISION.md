# Faisabilité V0.4 — Décision T-015

Date : 8 décembre 2026.
Statut : arbitrage utilisateur validé ; validation différée, non bloquante pour V0.

## Scénario à conserver

Référence : FEASIBILITY_04.md, sections 2, 3 et 4 (T-012 complément, exécuté sous le numéro T-015).
Si la sonde reçoit Pause et qu'une consultation réussie des sessions actives confirme l'absence de session Spotify, convertir cette demande en Play, ouvrir Spotify, attendre une session exploitable, transmettre Play une seule fois, puis publier l'état PLAYING uniquement après observation de cet état chez Spotify. Ne pas convertir sur erreur d'accès, ambiguïté ou simple état transitoire.

## Résultat expérimental

- `test015_logcat.txt`, lignes 2–5 : `cmd media_session monitor MSDiagnostic` puis `pause` transmettent KEYCODE_MEDIA_PAUSE (ACTION_DOWN et ACTION_UP, UID shell 2000) à la sonde. Seuls des callbacks KEY_RAW/onMediaButtonEvent apparaissent. Aucun onPause ni début de tentative Spotify n'est observé.
- `test015_media_session.txt`, lignes 29–40 : une seule session dans la pile, MSDiagnostic active, PAUSED, actions=4 ; aucune session Spotify.
- Conclusion : test non concluant sur la conversion. Ce moyen de test ne déclenche pas la branche recherchée dans la configuration expérimentale. Aucune défaillance de la conversion elle-même n'est démontrée.

## Arbitrage et suite

L'utilisateur accepte explicitement le report de la validation de ce scénario, à condition de le tracer ; il ne bloque pas la V0. Conserver le mécanisme existant, sans ajout de code ou de dépendance pour provoquer ce cas à ce stade. Ultérieurement, tester le traitement par un appel ciblé autorisé à onPause/TransportControls.pause ou par un test unitaire adapté, sans attribuer artificiellement la commande à Garmin. Vérifier également l'absence de conversion en présence d'une session transitoire, en cas d'accès indisponible ou d'ambiguïté. Ne pas déclarer ces cas validés avant leur essai.

Ce document complète FEASIBILITY_04.md sans modifier SPECIFICATIONS.md ni le prototype V0.4. À intégrer au bilan de faisabilité et à transmettre à Codex avec les références de test.
