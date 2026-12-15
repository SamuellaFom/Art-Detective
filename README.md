# Art Detective

Application Android ludique pour découvrir l'histoire de l'art. Le joueur incarne un détective : un tableau mystère est présenté flouté, il révèle des indices (époque, style, pays) pour deviner le peintre parmi 4 choix et gagne des points d'expérience.

Projet du module **Jetpack Compose Android** (ESGI, 2026-2027) réalisé par Samuella Fom Nenkam et Linerol Tchecounnou.

## Fonctionnalités

| Accueil | Galerie | Enquête | Fiche artiste | Favoris |
|---|---|---|---|---|
| <img src="docs/screenshots/home.png" width="160"> | <img src="docs/screenshots/gallery.png" width="160"> | <img src="docs/screenshots/investigation.png" width="160"> | <img src="docs/screenshots/artist.png" width="160"> | <img src="docs/screenshots/favorites.png" width="160"> |

- **Accueil** : niveau du joueur (rang, XP, barre de progression), statistiques (enquêtes résolues, taux de réussite, série de jours - la série augmente si on joue deux jours de suite et repart à 1 après un jour sans jouer) et **enquête du jour** : la première œuvre pas encore résolue, avec une image floutée. Quand toutes les enquêtes sont résolues, un message le dit à la place.
- **Galerie** : grille des œuvres avec recherche (titre ou artiste) et filtres par style. Les œuvres dont l'enquête n'est pas résolue sont verrouillées : ni image, ni titre, ni artiste ne sont montrés. Un clic ouvre quand même l'enquête.
- **Enquête** : le tableau est flouté. Le joueur révèle des indices (époque, style, pays) et choisit le peintre parmi 4 propositions. Une bonne réponse débloque l'œuvre et rapporte de l'XP (rejouer une enquête déjà résolue ne rapporte pas d'XP). Une mauvaise réponse compte comme un essai, sans XP ni déblocage.
- **Fiche artiste** : s'ouvre après une enquête résolue. Elle affiche une œuvre de l'artiste, son nom, ses années et son origine, une courte biographie et la liste de ses œuvres : celles déjà résolues sont visibles (avec un cœur), les autres sont verrouillées.
- **Favoris** : deux onglets, « Œuvres » (favoris dont l'enquête est résolue, avec un cœur pour les retirer) et « Enquêtes » (toutes les œuvres déjà résolues).
- **Mode hors ligne** : les œuvres déjà chargées sont mises en cache localement et restent accessibles même sans connexion Internet.
- **Thème clair / sombre** : l'application suit automatiquement le réglage du téléphone.

La progression (XP, enquêtes résolues, favoris) est enregistrée sur le téléphone et conservée d'un lancement à l'autre.

### Rangs

| Niveau | Rang | XP minimum |
|---|---|---|
| 1 | Apprenti | 0 |
| 2 | Enquêteur | 200 |
| 3 | Détective | 500 |
| 4 | Inspecteur | 1 000 |
| 5 | Commissaire | 1 500 |
| 6 | Légende | 2 500 |

## Stack

- Kotlin, Jetpack Compose, Material 3
- Navigation Compose
- Architecture MVVM : ViewModel, use cases, repositories
- Retrofit + Gson pour l'[API Art Institute of Chicago](https://api.artic.edu/docs/)
- Room pour la progression et le cache des œuvres
- Coil pour le chargement des images
- JUnit, Robolectric, kotlinx-coroutines-test, JaCoCo pour les tests

## Architecture

L'application suit le modèle **MVVM** avec trois couches. Chaque couche ne connaît que celle du dessous.

```
ui (écran Compose + ViewModel)
        ↓
domain (use cases, modèles, interfaces des repositories)
        ↓
data (Retrofit, Room, implémentations des repositories)
```

| Couche | Rôle | Exemples |
|---|---|---|
| **UI** | Affiche l'état et signale les actions de l'utilisateur. Aucune règle du jeu. | `GalleryScreen`, `HomeScreen`, `FavoritesScreen` |
| **ViewModel** | Garde l'état de l'écran (`StateFlow`), survit à la rotation, appelle les use cases. | `GalleryViewModel`, `HomeViewModel`, `FavoritesViewModel` |
| **Use case** | Une règle du jeu ou une action précise. | `GetDailyInvestigationUseCase`, `GetArtworksByIdsUseCase` |
| **Repository** | Sait où sont les données. Le reste de l'appli ne voit que son interface. | `ArtworkRepository`, `ProgressRepository` |

### Retrofit

`ArtInstituteApi` appelle l'API publique de l'Art Institute of Chicago (aucune clé n'est nécessaire) : recherche d'œuvres, œuvres par liste d'ids (`artworks?ids=`) et artistes. En cas d'absence de réseau ou d'échec de requête, les écrans exposent un état d'erreur dédié permettant de relancer le chargement.

### Room

La base `ArtDetectiveDatabase` (version 3) enregistre la progression du joueur et le cache des œuvres :

| Table | Contenu |
|---|---|
| `player_stats` | une seule ligne : XP, enquêtes résolues, essais, série de jours, dernier jour joué (`lastPlayedDay`) |
| `unlocked_artworks` | les ids des œuvres dont l'enquête est résolue |
| `favorite_artworks` | les ids des œuvres en favori |
| `artworks` | cache des œuvres déjà chargées (titre, artiste, image…) |

`ProgressDao` expose chaque table de progression sous forme de `Flow`. `RoomProgressRepository` combine les trois flux en un `StateFlow<PlayerProgress>` : les écrans se mettent à jour tout seuls dès que la progression change. Les œuvres sont aussi mises en cache : `CachedArtworkRepository` appelle l'API puis enregistre le résultat dans Room ; sans réseau, il renvoie le cache. Seuls les artistes ne sont pas mis en cache.

### AppContainer

`AppContainer` crée une seule fois les repositories (`artworkRepository`, `progressRepository`). Il est instancié dans `ArtDetectiveApplication`, et chaque `ViewModelFactory` y récupère ses dépendances. Pour changer de source de données, on modifie une ligne dans `AppContainer`.

### Navigation

`ArtDetectiveApp` contient le `NavHost` et la barre du bas. Les écrans reçoivent des fonctions (`onOpenInvestigation`, `onBack`), jamais le `NavController`. Quand une enquête est résolue, elle est retirée de la pile (`popUpTo`) : le bouton Retour de la fiche artiste ne ramène pas sur une enquête déjà résolue.

### Choix techniques

- **AppContainer plutôt que Hilt** : avec 2 repositories, l'injection manuelle suffit et reste lisible.
- **CachedArtworkRepository est un décorateur du repository réseau** : même interface, une seule ligne changée dans `AppContainer`.
- **Écrans découpés en `…Screen` (branche le ViewModel) / `…Content` (sans état)** : *state hoisting*, ce qui rend les écrans facilement testables.
- **JaCoCo (intégré au plugin Android) plutôt que Kover** : aucun plugin supplémentaire à ajouter.

## Lancer le projet

1. Ouvrir le dossier dans Android Studio.
2. Attendre la fin de la synchronisation Gradle.
3. Choisir un émulateur ou un téléphone, puis cliquer sur ▶ Run.

L'application demande **Android 9 (API 28) minimum** et une connexion Internet au premier lancement ; ensuite, les œuvres déjà vues restent disponibles hors ligne.

## Lancer les tests

```bash
./gradlew assembleDebug                      # compile l'application
./gradlew test                               # lance les tests unitaires
./gradlew createDebugUnitTestCoverageReport  # génère le rapport de couverture JaCoCo
```

Le rapport de couverture est généré dans `app/build/reports/coverage/test/debug/index.html`.

Les tests unitaires couvrent les use cases, les états des écrans et les ViewModels (avec un faux thread principal, `MainDispatcherRule`). Les tests couvrent aussi les repositories (vraie base Room en mémoire avec Robolectric) et les écrans Compose (`createComposeRule`).

### Couverture de tests

| Mesure | Couverture |
|---|---|
| Lignes | 77 % (1 563 lignes testées sur 2 028) |
| Instructions | 70 % |
| Méthodes | 75 % |
| Branches | 57 % |

## Organisation du code

```
fr.esgi.artdetective
├── data/          # accès aux données : API (Retrofit) et stockage local (Room)
├── domain/
│   ├── model/     # classes du métier : Artwork, Artist, Investigation…
│   └── usecase/   # règles du jeu : révéler un indice, valider une réponse…
├── navigation/    # liste des écrans et passage de l'un à l'autre
└── ui/            # écrans Compose et ViewModels, un package par écran
```

## Limites connues

- **Enquête du jour** : c'est la première œuvre pas encore résolue, sans limite quotidienne. Dès qu'une enquête est résolue, la suivante prend sa place. Le choix ne dépend pas de la date.
- **Migration Room destructive** : la base est en version 3 et aucune migration n'est écrite. Si le schéma change, Room recrée la base et **la progression du joueur est perdue** (XP, enquêtes résolues, favoris).
- **Fiche artiste** : l'origine et la biographie de l'artiste ne sont pas renseignées lorsqu'elles sont absentes de l'API (ou de l'entité `Artist`).
- **Floutage** : `Modifier.blur` ne fonctionne qu'à partir d'Android 12 (API 31). Sur Android 9 à 11, l'image du tableau mystère s'affiche nette.
- **Favoris** : une seule requête charge toutes les œuvres résolues, dans la limite de 100 par requête (limite de l'API).
- **Éléments de la maquette non faits** : badges « +120 XP » sur la carte de l'enquête du jour, description de l'œuvre et nombre d'indices (`Artwork` n'a pas ces champs), pointillés des œuvres verrouillées, compteur « 7 / 24 découvertes ».

## Contribuer

- Une branche par ticket, créée depuis `Principal` : `feature/<numéro>-<sujet>`, par exemple `feature/7-navigation`.
- Pas de push direct sur `Principal` : chaque changement passe par une pull request relue par l'autre membre du binôme.
- Écrire `Closes #<numéro>` dans la description de la PR pour fermer le ticket automatiquement à la fusion.
- Messages de commit : `type(sujet): description`, par exemple `feat(gallery): ajoute les filtres par mouvement`. Types courants : `feat`, `fix`, `chore`, `test`, `docs`.
- Le suivi des tâches se fait dans le tableau GitHub Projects du dépôt.