# Media Routeur — Architecture implémentée

Produit V1.0, package `com.androidmediarouter.app`, versionCode 6. Sources de référence au commit `436ffba`, identiques à celles du commit de consolidation V1.0 `f1aa06a`. Le produit est dans `app/`. Les POC dans `poc/` et les APK de prototypes archivés dans `app/build/` documentent l’historique. `tools/test052_smoke.ps1` est un outil d’instrumentation séparé. [Audit architectural](AUDIT_V1_5_ARCHITECTURE.md) · [Build V1](BUILD_V1.md)

## Couches et dépendances

`model` contient les valeurs indépendantes d’Android. La décision sur une commande, la machine de tentative, l’activation et le suivi se trouvent dans `application`. La présentation visuelle réside dans `MainActivity`. Le callback média du même package `exposition` est un adaptateur Android entrant. Dans `infra`, `SessionAccessService` est aussi un adaptateur entrant. Les autres adaptateurs isolent Android et le stockage. La racine `RelayApplication` assemble le graphe et sert aussi de point d’accès au relais et de pont de cycle de vie.

```mermaid
flowchart TD
    P["Presentation · MainActivity"]
    I["Infrastructure · entrées média et listener Android, adaptateurs sortants"]
    C["Composition · RelayApplication"]
    A["Application · cas d’utilisation et ports"]
    D["Domain · valeurs et règles pures"]
    P --> A
    P --> D
    I --> A
    I --> D
    C --> A
    C --> I
    A --> D
    P -. recherche du relais et réglages .-> C
    I -. entrée SessionAccessService via Application .-> C
```

Le diagramme agrège les dépendances de compilation. Chaque port de sortie appartient au consommateur dans `application`, et la dépendance vers son implémentation est assemblée à l’exécution. Le modèle dépend du JDK uniquement. En transit, des valeurs représentent des capacités, une position et un horodatage venant de la plateforme, ainsi que l’état des prérequis. Les dépendances pointillées correspondent à un aller-retour entre la racine et les adaptateurs Android. Le cœur `application → model` ne participe à aucun cycle.

## Composition et composants

Le manifeste désigne `RelayApplication`, `MainActivity` et `SessionAccessService`. `RelayApplication.onCreate` lit et valide deux entiers positifs dans `application.properties` (30 s pour obtenir une session/action, 20 s pour observer la confirmation Play/Pause). Une configuration illisible ou invalide fait échouer l’initialisation. La racine construit l’environnement, la session de secours, les deux adaptateurs Spotify, le cache et ses exécuteurs, le stockage ON/OFF et l’ordonnanceur. Le constructeur de `RelayService` compose ensuite son `PlaybackRelay`, publie un état initial et sollicite le stockage. Les lambdas de cycle de métadonnées et de création du callback sont invoquées lorsque la session de secours s’active. La racine garde l’instance de service Android connectée, ignore une déconnexion d’une ancienne instance et transmet une transition déconnectée avant d’en accepter une nouvelle. [Manifeste](../app/AndroidManifest.xml) · [RelayApplication](../app/src/com/androidmediarouter/app/RelayApplication.java#L33) · [RelayService](../app/src/com/androidmediarouter/app/application/RelayService.java#L29)

```mermaid
flowchart LR
    OS["Android / contrôleurs médias"]
    UI["MainActivity"]
    L["SessionAccessService"]
    B["MediaCommandCallback"]
    R["RelayService"]
    P["PlaybackRelay"]
    E["AndroidEnvironment + ActivationStore"]
    S["SpotifyAdapter"]
    F["FallbackSession"]
    T["MetadataTracker"]
    M["SpotifyMetadataSource"]
    C["MetadataCache + MetadataCacheFile"]
    OS --> L
    OS --> B
    L -->|via RelayApplication| R
    B --> R
    UI <-->|intentions et état| R
    R -->|ports| E
    R --> P
    P <-->|état, événements, commandes| S
    R -->|activation et libération| F
    P -->|état publié| F
    F -->|signal ON/OFF à travers le câblage| T
    T <-->|session et trio| M
    T <-->|lecture/écriture asynchrones| C
    T -->|trio publié| F
    F -->|MediaSession| OS
```

### Cartographie de la production

Les noms sont qualifiés en préfixant la première colonne par `com.androidmediarouter.app.`. Les liens indiquent le fichier source. Les types imbriqués conservent le même fichier que leur propriétaire. JDK seul signifie qu’aucun type Android n’entre dans les signatures ni dans l’implémentation. RT = `RelayTest`, MT = `MetadataTrackerTest`, FT = `MetadataCacheFileTest`.

| Type relatif et source | Couche effective, responsabilité et cycle de vie | Collaborateurs, contrats, Android | Tests et frontière discutable |
|---|---|---|---|
| [RelayApplication](../app/src/com/androidmediarouter/app/RelayApplication.java) | Composition et jonction de cycle Android, une instance par processus | Étend `Application`. Instancie les adaptateurs, lance les exécuteurs, fournit le relais et les intents, arbitre l’identité du listener | Hors N1. T-052 apporte une preuve de démarrage de l’instrumentation, sans assertion du graphe |
| [exposition.MainActivity](../app/src/com/androidmediarouter/app/exposition/MainActivity.java) | Presentation. Construit les vues, rend les quatre états, observe sur Start/Stop, rafraîchit sur Resume | Étend `Activity`. Utilise `RelayApplication`, `RelayService`, `RelayState`, widgets, insets et intents | État interne en RT, rendu hors N1. Récupération du relais par l’Application concrète |
| [exposition.MediaCommandCallback](../app/src/com/androidmediarouter/app/exposition/MediaCommandCallback.java) | Infrastructure entrante. Traduit quatre callbacks et diagnostique la touche brute et l’appelant | Étend `MediaSession.Callback`. `MediaSession`, `KeyEvent`, `RelayService`, garde d’identité | Hors N1. Rattaché à `exposition` pour son rôle de point d’entrée |
| [application.RelayService](../app/src/com/androidmediarouter/app/application/RelayService.java) | Application. Configuration, réglage, état opérationnel et coordination du secours. Durée du processus | Ports environnement, préférences et secours. Compose `PlaybackRelay`, fournit des callbacks et observe via `Consumer`. JDK seul | RT. Contient aussi des motifs français destinés à l’affichage |
| [application.PlaybackRelay](../app/src/com/androidmediarouter/app/application/PlaybackRelay.java), `.Attempt` | Application. Transmission, association, confirmation et exclusion mutuelle. Un `Attempt` par commande acceptée, supprimé ou annulé en fin de parcours | Porte l’état mutable de tentative et d’association. Ports Spotify et ordonnanceur, publication, résultat, journal. JDK seul | RT et interactions MT. Règles métier et coordination temporelle dans la même classe |
| [application.MetadataTracker](../app/src/com/androidmediarouter/app/application/MetadataTracker.java), `.Watch`, `.Observation` | Application. Suivi indépendant, priorités et déduplication. Watch par activation, Observation par session | Ports `Source` et `Session`, exécuteur, éditeur par `Consumer`, `MetadataCache`. JDK seul | MT. La garde et le cache mémoire dépendent de la discipline de sérialisation des appels |
| [application.MetadataTracker.Source](../app/src/com/androidmediarouter/app/application/MetadataTracker.java#L9), `.Session` | Ports de suivi. Source par processus, abonnement par activation, lecture et callbacks par session | Implementés par `SpotifyMetadataSource` et sa classe `Session`. Identité opaque `Object`, annulations `Runnable`. JDK seul | Faux MT. Le contrat transporte l’identité sans imposer de type Android |
| [application.MetadataCache](../app/src/com/androidmediarouter/app/application/MetadataCache.java), `.Storage` | Application et port de stockage. Restauration et déduplication du dernier trio durable | Exécuteurs disque et événements injectés, `Storage` implémenté par `MetadataCacheFile`, `IOException`. JDK seul | MT avec stockage mémoire. L’ordre repose sur l’exécuteur disque sériel |
| [application.Ports](../app/src/com/androidmediarouter/app/application/Ports.java) | Déclarations de contrats, classe non instanciable | Modèle et `Consumer`, JDK seul | Exercé via les doubles RT et MT, déclarations sans logique propre |
| [application.Ports.SpotifyPort](../app/src/com/androidmediarouter/app/application/Ports.java#L11) | Port sortant. Abonnement, recherche, observation, envoi et lancement | `SpotifyAdapter`. Vue JDK de Spotify | Doubles RT/MT. Contrat large mais correspondant à un seul consommateur de production |
| [application.Ports.FallbackSessionPort](../app/src/com/androidmediarouter/app/application/Ports.java#L21) | Port sortant. Cycle du secours et publication d’état | `FallbackSession`. JDK seul | Double RT. Publication des métadonnées câblée séparément |
| [application.Ports.EnvironmentPort](../app/src/com/androidmediarouter/app/application/Ports.java#L27) | Port sortant. État de présence et d’autorisations | `AndroidEnvironment`. JDK seul | Double RT |
| [application.Ports.ActivationStorePort](../app/src/com/androidmediarouter/app/application/Ports.java#L33) | Port sortant. Intention nullable et résultat d’écriture asynchrone | `ActivationStore`. JDK seul | Double RT. Le retour callback fait partie de la vivacité du relais |
| [application.Ports.SchedulerPort](../app/src/com/androidmediarouter/app/application/Ports.java#L38) | Port sortant. Échéance annulable | `AndroidScheduler`. JDK seul | Faux temps RT/MT |
| [infra.ActivationStore](../app/src/com/androidmediarouter/app/infra/ActivationStore.java) | Infrastructure. Lit une fois et garde l’intention en mémoire, écrit hors thread principal | Implémente `ActivationStorePort`. `Context`, `SharedPreferences`, exécuteur privé, résultat sur main | Hors N1. Échecs d’accès Android non représentés par le faux de persistance |
| [infra.AndroidEnvironment](../app/src/com/androidmediarouter/app/infra/AndroidEnvironment.java) | Infrastructure et navigation système. Vérifie les prérequis et fabrique les intents de réglage | Implémente `EnvironmentPort`. `PackageManager`, `NotificationManager`, `Settings`, composant listener | Hors N1. Regroupe deux usages de la même frontière système |
| [infra.AndroidPlayback](../app/src/com/androidmediarouter/app/infra/AndroidPlayback.java) | Infrastructure. Traduction statique bidirectionnelle des phases, actions et données temporelles | `android.media.session.PlaybackState` ↔ `model.PlaybackState` | Hors N1. Modèle pur couvert indirectement |
| [infra.AndroidScheduler](../app/src/com/androidmediarouter/app/infra/AndroidScheduler.java) | Infrastructure. Délais annulables traités par le looper principal | Implémente `SchedulerPort`. `Handler.postDelayed/removeCallbacks` | Hors N1. L’ordonnanceur métier est substituable |
| [infra.FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java) | Infrastructure. Possède la MediaSession, publie état et trio, signale son cycle de vie | Implémente `FallbackSessionPort`. `MediaSession`, `MediaMetadata`, `AndroidPlayback`, factory de callback | Hors N1. L’adaptateur sortant déclenche aussi le suivi via une lambda |
| [infra.MetadataCacheFile](../app/src/com/androidmediarouter/app/infra/MetadataCacheFile.java) | Infrastructure fichier. Codec MDT1, CRC32 et substitution atomique | Implémente `MetadataCache.Storage`. `Supplier<Path>`, flux et `Files`, JDK seul. Chemin Android résolu à la composition | FT direct sur disque hôte. Sémantique du stockage Android restant à éprouver |
| [infra.SessionAccessService](../app/src/com/androidmediarouter/app/infra/SessionAccessService.java) | Infrastructure entrante. Événements Android de connexion et prérequis, de connexion à destruction | Étend `NotificationListenerService`. `AppOpsManager.OnOpChangedListener`, receiver Spotify, `RelayApplication` | Hors N1. Accès concret à la racine, pas d’injection autonome |
| [infra.SpotifyAdapter](../app/src/com/androidmediarouter/app/infra/SpotifyAdapter.java) | Infrastructure. Vue Spotify pour le routage, registre de tokens, observation et appels Android | Implémente `SpotifyPort`. `MediaSessionManager`, `MediaController`, intent Android, `AndroidPlayback`. Abonnement lié aux tentatives ou à l’association | Hors N1. Combine découverte, lancement et transport pour un même port |
| [infra.SpotifyMetadataSource](../app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java), `.Session` | Infrastructure. Vue Spotify du suivi, sélection unique et conversion du trio. Abonnements liés à Watch et Observation | Implémente `MetadataTracker.Source`, objet interne `MetadataTracker.Session`. Manager, contrôleur, métadonnées et token Android | Hors N1. Deuxième sélection de sessions et autre représentation d’identité |
| [model.MediaCommand](../app/src/com/androidmediarouter/app/model/MediaCommand.java) | Domain. Quatre commandes, distinction skip | Enum, JDK seul | RT/MT |
| [model.PlaybackState](../app/src/com/androidmediarouter/app/model/PlaybackState.java), `.Phase` | Domain. Stabilité, capacités, confirmation et états de secours/inconnu. Valeur immuable | `MediaCommand`, JDK seul | RT/MT, hors mapping Android |
| [model.SessionSnapshot](../app/src/com/androidmediarouter/app/model/SessionSnapshot.java), `.Result` | Contrat de scène de l’application logé dans le modèle. Absence, unicité, ambiguïté ou accès impossible | `PlaybackState`, ID texte opaque, JDK seul | RT. Le champ `state` est construit dans l’adaptateur mais le routage relit l’état |
| [model.TrackMetadata](../app/src/com/androidmediarouter/app/model/TrackMetadata.java) | Domain. Trio immuable, durée positive facultative, égalité et normalisation | JDK seul | MT/FT. Les marqueurs français participent au contrat de publication et de persistance |
| [model.RelayState](../app/src/com/androidmediarouter/app/model/RelayState.java), `.Status` | Contrat de sortie Application. Projection des prérequis, motif et état opérationnel | Valeur immuable, JDK seul. Consommée par l’Activity | RT pour l’état et les prérequis, rendu hors N1 |
| [model.FailureReason](../app/src/com/androidmediarouter/app/model/FailureReason.java) | Résultat Application dans le modèle. Associe un incident à un statut et au motif affiché | `RelayState.Status`, JDK seul | RT indirect. Combine classification et présentation du motif |

Les classes anonymes sont rattachées à leur propriétaire dans la carte : receiver de `SessionAccessService`, écouteur de liste et callback d’état/destruction de `SpotifyAdapter`, callback de métadonnées/destruction de `SpotifyMetadataSource.Session`. Les autres listeners et services sont câblés par références de méthodes ou lambdas.

## Cycle d’activation, configuration et état UI

1. Android construit l’Application au démarrage du processus. `RelayService` charge l’intention tri-état depuis `SharedPreferences` privées `relay`, clé `enabled`. La première valeur peut être absente. La lecture appelée lors d’une reconnexion republie la valeur tenue par l’adaptateur pour ce processus.
2. L’Activity observe le dernier `RelayState` entre `onStart` et `onStop`. Au retour des réglages, `onResume` relit l’environnement. Elle ouvre les intents de réglage du listener et de superposition, affiche le conseil de verrouillage dans les récents et demande `configure()` ou `setEnabled()`. Le verrouillage est une action manuelle.
3. Le système connecte `SessionAccessService`. Il observe l’AppOp de superposition et les ajouts, suppressions et modifications du package Spotify. La connexion et ces signaux demandent au relais de recalculer l’état. Le service ne traite aucun contenu de notification.
4. La configuration initiale persiste ON si Spotify, les deux autorisations et le listener connecté sont constatés. Un ON actif requiert ces mêmes prérequis ainsi qu’une intention effectivement chargée ou écrite. OFF désactive immédiatement avant écriture. Si l’écriture échoue, l’intention précédente est conservée et le recalcul peut réactiver le relais si elle valait ON.
5. `FallbackSession.activate` installe le callback de la session `MediaRouter`, publie le titre issu du libellé Android `Media Routeur`, publie l’état initial (Pause et action Play), active la session et démarre le suivi du trio. Le suivi des métadonnées et le routage ont des abonnements distincts.
6. La désactivation annule la tentative, délie la session Spotify, arrête les abonnements de routage, invalide immédiatement la session de secours, arrête le suivi, retire le callback et libère la MediaSession. L’arrêt ou la destruction de l’Activity retire son observation. La session dépend du processus, du listener et des prérequis, sans dépendance au maintien de l’écran.
7. Le résultat d’une commande Play/Pause met à jour `commandFailure`, puis l’état opérationnel. L’UI dessine le statut, le motif, la couleur, le réglage voulu et les prérequis. `RelayService` livre les changements aux observateurs via un instantané de leur liste. Les skips ignorés ou envoyés avec succès clôturent la tentative sans publier un succès de confirmation Play/Pause.

[MainActivity](../app/src/com/androidmediarouter/app/exposition/MainActivity.java#L35) · [SessionAccessService](../app/src/com/androidmediarouter/app/infra/SessionAccessService.java#L21) · [ActivationStore](../app/src/com/androidmediarouter/app/infra/ActivationStore.java#L19) · [RelayService](../app/src/com/androidmediarouter/app/application/RelayService.java#L69) · [FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java#L27)

## Commandes, association et progression

```mermaid
sequenceDiagram
    participant A as Android / contrôleur
    participant C as MediaCommandCallback
    participant R as RelayService
    participant P as PlaybackRelay
    participant S as SpotifyAdapter
    participant F as FallbackSession
    A->>C: onPlay / onPause / onSkip…
    C->>R: command si MediaSession courante
    R->>P: request si actif et réglage disponible
    P->>P: réserve une tentative si libre, arme 30 s
    P->>S: abonnement de liste si nécessaire, snapshot
    alt Absence confirmée au premier Play/Pause
        P->>P: conversion Pause en Play si applicable
        P->>S: launch
        S->>A: startActivity Spotify
        A-->>S: liste des sessions modifiée
        S-->>P: refresh
    else Skip et session absente
        P->>P: termine sans envoyer ni lancer
    end
    opt Session unique admissible
        P->>S: observe si nécessaire, relit activeState
        alt Play/Pause, état stable et action disponible
            P->>F: publie l’état associé
            P->>S: send une fois
            opt État demandé non constaté avant envoi
                P->>P: remplace l’échéance par 20 s
                S-->>P: relecture immédiate ou callback
                P->>F: synchronise l’état constaté
            end
        else Skip, état stable et action disponible
            P->>S: send une fois sans nouvelle association
            P->>P: termine au retour de send
        end
    end
```

- `onMediaButtonEvent` journalise seulement le `KeyEvent` brut et retourne `false`. Les callbacks explicites entrent dans le relais. L’identité de l’appelant est lue pendant le callback et journalisée sans filtrage sur cette identité. Les commandes destinées nativement à un autre lecteur ne traversent pas ce callback. [MediaCommandCallback](../app/src/com/androidmediarouter/app/exposition/MediaCommandCallback.java#L22)
- Le port de routage filtre les contrôleurs sur `com.spotify.music`, regroupe les tokens, écarte les destructions constatées encore présentes dans la liste et produit une vue absente, unique, ambiguë ou inaccessible. Une disparition de la cible associée interrompt la tentative qui l’utilise. Play/Pause ouvre ou remplace l’association sur sélection unique, puis relit l’état après observation. Seuls une phase stable et le drapeau d’action correspondant permettent un envoi. Un échec d’accès, une ambiguïté, un échec de lancement ou d’envoi, une perte et une expiration ont chacun leur chemin de résultat. [SpotifyAdapter](../app/src/com/androidmediarouter/app/infra/SpotifyAdapter.java#L43) · [PlaybackRelay](../app/src/com/androidmediarouter/app/application/PlaybackRelay.java#L35)
- La conversion Pause → Play n’est déclenchée qu’à la première lecture **absente** du parcours Play/Pause. La demande de lancement peut retourner sans que Spotify soit effectivement lancé. Le relais attend un événement et le délai de disponibilité reste borné. Play/Pause confirme un état constaté, y compris si cet état existait déjà avant l’envoi. Suivant/Précédent respecte son propre drapeau, peut attendre la stabilité dans le délai de disponibilité, cesse au retour de l’envoi et laisse Spotify déterminer le résultat. Aucun changement de métadonnées ne confirme une commande. [PlaybackRelay](../app/src/com/androidmediarouter/app/application/PlaybackRelay.java#L90) · [Launch Android](https://developer.android.com/guide/components/activities/secure-bal)
- La variable `attempt` réalise l’exclusion logique entre les quatre commandes. Un concurrent est ignoré sans file, priorité, préemption ou rejeu. L’échéance est annulable et son callback vérifie l’identité de l’Attempt. La génération de souscription, l’identité du callback observé et la garde de session de secours neutralisent les callbacks dépassés. Les abonnements de routage sont libérés quand il n’y a plus d’association ni de tentative. [PlaybackRelay](../app/src/com/androidmediarouter/app/application/PlaybackRelay.java#L204) · [SpotifyAdapter](../app/src/com/androidmediarouter/app/infra/SpotifyAdapter.java#L81)
- Tant que l’association est valide, l’état Spotify est converti en phase, actions, position, vitesse et horodatage de la dernière mise à jour. Les actions skip sont masquées lorsque la vue unique ne correspond pas à l’association, et à la publication lorsque l’état est instable. En cas de perte, publication du secours. `FallbackSession` déduplique l’état Android publié. Aucun calcul périodique de progression. [AndroidPlayback](../app/src/com/androidmediarouter/app/infra/AndroidPlayback.java#L9) · [FallbackSession](../app/src/com/androidmediarouter/app/infra/FallbackSession.java#L67)

## Métadonnées, cache et reprise

```mermaid
sequenceDiagram
    participant F as FallbackSession
    participant T as MetadataTracker
    participant S as SpotifyMetadataSource
    participant C as MetadataCache
    participant D as MetadataCacheFile / disque
    F->>T: activation via la composition
    T->>T: programme Watch.start sur main
    opt Aucun trio en mémoire
        T->>C: restore
        C->>D: charge sur l’exécuteur disque
    end
    T->>S: observe liste et cherche une session unique
    S-->>T: session unique, absente ou ambiguë
    opt Session unique
        T->>S: observe le token et relit le trio
        S-->>T: trio valide ou absence de données
        T->>C: remember si trio reçu
        C->>D: écrit si différent du dernier durable
        T->>F: publie si différent dans ce Watch
    end
    opt Restauration démarrée
        D-->>C: résultat de lecture
        C-->>T: publication du résultat sur main
        T->>F: restaure si Watch courant et aucun trio connu
    end
    F->>T: OFF ou perte de prérequis
    T->>T: invalide le Watch et retire les abonnements
```

Les événements de liste, de métadonnées et de destruction entraînent une relecture. Le suivi démarre sans commande. Une disparition ou une ambiguïté ne remplace pas le dernier trio. Un objet Android `MediaMetadata` absent ne crée pas de trio. Un objet présent avec des champs manquants produit des marqueurs de texte et une durée omise si elle est non positive ou absente. La déduplication compare le trio entier, durée incluse. Le suivi rejette un Watch obsolète, une ancienne Observation et le token détruit encore visible enregistré par ce Watch. `latest` survit à OFF/ON dans le processus. Un nouveau Watch republie le dernier trio connu dans la nouvelle MediaSession. La restauration disque ne remplace jamais un trio reçu entre-temps. Les erreurs sont diagnostiquées sans contenu du trio. [MetadataTracker](../app/src/com/androidmediarouter/app/application/MetadataTracker.java#L37) · [SpotifyMetadataSource](../app/src/com/androidmediarouter/app/infra/SpotifyMetadataSource.java#L23)

Le fichier `spotify-track.bin` est résolu dans `getNoBackupFilesDir()`. Le format MDT1 contient titre, artiste, durée (zéro sur disque si absente) et CRC32. L’écriture se fait dans un fichier frère `.new`, synchronise le descripteur et tente un déplacement atomique. Un échec est propagé, le temporaire nettoyé au mieux et la valeur durable mémorisée reste la dernière écriture réussie. Le lecteur assimile absence, troncature et format invalide à aucun cache. Le cache ne contient ni position, ni association, ni état de lecture. [MetadataCache](../app/src/com/androidmediarouter/app/application/MetadataCache.java#L29) · [MetadataCacheFile](../app/src/com/androidmediarouter/app/infra/MetadataCacheFile.java#L20)

Sur déconnexion du listener ou perte de prérequis détectée, le relais se désactive et l’intention enregistrée est conservée. Quand Android reconnecte le listener, le relais relit l’intention via le port, recalcule les prérequis et peut recréer le secours. Après mort du processus, la composition et les caches mémoire sont recréés. Aucune tentative, association ou commande n’est restaurée. L’exécution dépend du rappel natif du listener, et un arrêt forcé n’a aucun mécanisme de reprise spécifique. Les écritures de trio déjà confiées à l’exécuteur disque ne sont pas annulées par OFF. [RelayApplication](../app/src/com/androidmediarouter/app/RelayApplication.java#L79) · [RelayService](../app/src/com/androidmediarouter/app/application/RelayService.java#L46)

## Frontières Android et sérialisation

| Frontière | Accès et isolation |
|---|---|
| Sessions actives | `SpotifyAdapter` et `SpotifyMetadataSource` utilisent `getActiveSessions` et `OnActiveSessionsChangedListener` avec le `ComponentName` du listener autorisé. Le premier expose les résultats et ID de routage via `SpotifyPort`. Le second expose une session unique ou aucune via `MetadataTracker.Source` et utilise le token Android comme identité opaque. |
| Contrôleurs Spotify | Les callbacks `onPlaybackStateChanged` et `onSessionDestroyed` du routage déclenchent un rafraîchissement. Les callbacks `onMetadataChanged` et `onSessionDestroyed` du suivi passent par le port Session. Les contrôles `play/pause/skipToNext/skipToPrevious` et la lecture réelle se trouvent dans les adaptateurs. |
| Session de secours | Création, `setActive`, état, métadonnées, callback et libération dans `FallbackSession`. Le callback entrant traduit les commandes et la garde `owns` l’invalide lors de la libération. L’état traverse `FallbackSessionPort`, le trio passe par le câblage concret de la racine. |
| Package et lancement | Le littéral `com.spotify.music` est déclaré dans `SpotifyAdapter.PACKAGE` et dans les `queries` du manifeste. La constante sert aussi à l’environnement, au listener de changements de package et aux métadonnées. Lancement par `getLaunchIntentForPackage` et `startActivity(FLAG_ACTIVITY_NEW_TASK)` derrière `SpotifyPort`. |
| Habilitations et cycle | `AndroidEnvironment` lit `isNotificationListenerAccessGranted` et `canDrawOverlays`, puis expose des booléens par port. `SYSTEM_ALERT_WINDOW` est déclarée, `BIND_NOTIFICATION_LISTENER_SERVICE` protège le service déclaré non exporté. Les callbacks du listener et le receiver/app-op sont traités à la périphérie. Les restrictions de lancement restent celles d’Android. |
| Stockage | `ActivationStore` utilise `SharedPreferences` derrière son port. `getNoBackupFilesDir` est utilisé uniquement dans la composition. Le codec de fichier est JVM. Le manifeste désactive la sauvegarde. |
| Temps et threads | Délai de tentative via `AndroidScheduler` et `Handler` principal. Listener de liste, controller callbacks et exécuteur du suivi utilisent des handlers du looper principal. `setCallback(callback)` est appelé sur ce looper pendant la création du secours. Le listener système et l’Activity interviennent sur main, et le callback AppOps reposte explicitement sur main. Le disque ON/OFF et le disque du trio utilisent deux exécuteurs mono-thread séparés et rendent leurs résultats sur main. Les gardes métier reposent sur cette sérialisation, sans verrou interne. Le chemin des métadonnées n’appelle aucun port de commande, mais ses accès Android partagent main avec le routage. |

[MediaSession et callback](https://developer.android.com/reference/android/media/session/MediaSession) · [MediaSessionManager](https://developer.android.com/reference/android/media/session/MediaSessionManager) · [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)

## Construction et testabilité

- L’APK compile `app/src` avec JDK 21, niveau Java 8 et stubs Android 35. D8 produit le DEX, AAPT2 assemble manifeste, ressources et assets, puis le script aligne, signe en debug et vérifie. Le manifeste fixe min/target 35. Le nom, le libellé de secours et l’icône adaptative sont des ressources Android. Les dépendances de test Maven ne participent pas à la construction APK. [Script APK](../app/build.ps1) · [Manifeste](../app/AndroidManifest.xml) · [Ressources](../app/res/values/strings.xml)
- **N1** : `RelayTest` (21) teste service, tentative, temps et états avec faux ports. `MetadataTrackerTest` (25) teste suivi, cache et indépendance avec faux ports et exécuteurs contrôlés. `MetadataCacheFileTest` (4) utilise le disque hôte. L’injection par constructeur suffit à ces suites. Le POM exclut la composition et tous les adaptateurs Android de la compilation N1. [POM](../app/tests/pom.xml) · [Mesure et matrice des tests](AUDIT_V1_5_TESTS.md)
- **N2** : le mapping Android, l’Activity et les interfaces de cycle/stockage peuvent être éprouvés avec un framework JVM simulé si ses APIs et ses shadows le permettent. L’accès à l’Application concrète, le singleton de plateforme `getSystemService`, le listener Android et la création directe des handlers ou de `MediaSession` sont des points de substitution moins directs. Aucune suite N2 n’est en place.
- **N3** : l’émulateur API 35 permet de tester les callbacks, le contrôle d’accès, les réglages, le stockage et Binder sur Android. T-052 contrôle API 35, package et version de l’APK instrumenté. Une fixture future pourrait fournir une ou plusieurs sessions avec capacités contrôlées. Le filtre actuel demande l’identité Spotify, ce qui impose un choix de configuration et un environnement isolé. [Installation et smoke test](SETUP_V1_5.md)
- **N4** : OxygenOS, verrouillage, conditions réelles de lancement Spotify, sélection de source, commandes et rendu Garmin exigent une preuve matérielle. L’émulateur standard ne couvre pas ces comportements. [Pyramide et jalons](TEST_STRATEGY_V1_5.md)
